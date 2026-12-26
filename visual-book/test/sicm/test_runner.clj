(ns sicm.test-runner
  "检查目录、公开构建边界与数值不变量."
  (:require [clojure.data.json :as json]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is run-tests]]
            [sicm.book :as book]
            [sicm.build :as build]
            [sicm.models :as m]
            [sicm.emmy-course-test]
            [sicm.viewer-test]
            [sicm.reading-test]))

(defn- close?
  "绝对误差界."
  [a b tolerance]
  (< (Math/abs (double (- a b))) tolerance))

(deftest contents
  (let [topics book/topics ids (set (map :id topics))
        hints (map #(str/split % #"\|")
                   (str/split-lines (slurp (io/resource "exercises.txt") :encoding "UTF-8")))]
    (is (= 138 (count ids) (count topics)))
    (is (= 118 (count (filter #(str/includes? % ".") ids))))
    (is (= 63 (count book/cells)))
    (is (= (set (keys book/cells)) (set (keys book/parameters)) (set (map :key topics))))
    (is (= 123 (count hints) (count (set (map first hints)))))
    (is (every? #(contains? ids (second %)) hints))
    (doseq [id ids]
      (let [scene (book/scene id)]
        (is (Double/isFinite (double (:value (book/evaluate scene)))) id)))))

(deftest reproducible-public-page
  (let [html (str (build/public-page) "\n")]
    (is (= html (slurp "index.html" :encoding "UTF-8")) "请先运行 clojure -M:build")
    (doseq [s ["data:image/png;base64," "\"org\":" "\"images\":" "#+TITLE:"
               "\"katexLicense\":" "/Users/" "/*APP*/" "__DATA__"]]
      (is (not (str/includes? html s)) s))))

(deftest invariants
  (let [init [2.18 1.82 0.0 0.0] final (nth (m/trajectory m/double-rate (/ 16.0 7200) init) 7200)]
    (is (close? (m/double-energy init) (m/double-energy final) 1e-5)))
  (let [init [0.055 3.0 0.044 1 0 0 0] final (nth (m/trajectory m/rigid-rate 0.005 init) 4400)]
    (doseq [[a b] (map vector (m/rigid-invariants init) (m/rigid-invariants final))]
      (is (close? a b 1e-7))))
  (let [start [0.0 0.0 (Math/sqrt 0.252) 0.0]
        states (take 6001 (m/trajectory m/henon-rate 0.01 start))]
    (is (close? 0.126 (m/henon-energy (last states)) 1e-7))
    (is (> (count (m/section states)) 4))))

(deftest exact-structure
  (let [x [0.7 -0.6]]
    (doseq [y [(m/inverse-map 1.1 (m/standard-map 1.1 x))
               (m/verlet -0.1 (m/verlet 0.1 x))]]
      (is (every? true? (map #(close? %1 %2 1e-13) x y)))))
  (doseq [f [#(m/symplectic-grid 1.8 0.6 %) #(m/standard-map 1.1 %) #(m/verlet 0.12 %)]]
    (let [h 1e-6, d (fn [x y] (mapv #(/ (- %1 %2) (* 2 h)) (f [x y]) (f [(- x) (- y)])))
          [a c] (d h 0.0) [b d] (d 0.0 h)]
      (is (close? 1.0 (- (* a d) (* b c)) 1e-8)))))

(defn -main
  "非零状态表示至少一条断言失败."
  [& _]
  (let [result (run-tests 'sicm.test-runner 'sicm.viewer-test 'sicm.reading-test 'sicm.emmy-course-test)]
    (when (zero? (+ (:fail result) (:error result)))
      (io/make-parents "build/values.json")
      (spit "build/values.json"
            (json/write-str
             (into {} (for [[k params] book/parameters]
                        [k (:value (book/evaluate {:key k :params params}))])))))
    (shutdown-agents)
    (when (pos? (+ (:fail result) (:error result))) (System/exit 1))))
