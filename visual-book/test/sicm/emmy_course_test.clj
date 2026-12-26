(ns sicm.emmy-course-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [nextjournal.clerk.viewer :as cv]
            [nextjournal.clerk.webserver :as ws]
            [sicm.emmy-course :as c]))

(defn- call [id f & args]
  (apply (find-var (symbol (str "emmy-course." id) (name f))) args))

(defn- near [a b] (< (abs (- (double a) (double b))) 1e-6))

(deftest teaching-notebooks
  (is (= 13 (count c/paths) (count (set c/paths))))
  (doseq [p c/paths]
    (testing p
      (is (.isFile (io/file p)))
      (clerk/show! p)
      (let [doc @ws/!doc
            states (vec (cv/extract-sync-atom-vars doc))
            values (keep #(get-in % [:result :nextjournal/value :nextjournal/value]) (:blocks doc))
            controls (filter #(and (vector? %) (vector? (first %))
                                   (string? (ffirst %)) (= 6 (count (first %)))) values)
            exercises (filter #(and (map? %) (contains? % :answers)) values)]
        (is (nil? (:error doc)))
        (is (= (if (= p c/home) 1 3) (count states) (count controls)))
        (is (= (if (= p c/home) 0 1) (count exercises)))
        (is (some #(and (map? %) (seq (:lines %))) values))
        (doseq [{:keys [answers correct why]} exercises]
          (is (get answers correct))
          (is (not (str/blank? why))))
        (doseq [rows controls [label lo hi step x y] rows]
          (is (and (seq label) (pos? step) (<= lo x hi) (<= lo y hi))))
        (when (and (= 3 (count controls)) (= 3 (count states)))
          ;; Exercise the actual Clerk dependency graph; always restore the page state.
          (let [id (subs (.getName (io/file p)) 0 3)
                names (map second (re-seq #"\(defonce (![\w-]+)" (slurp p)))
                atoms (mapv #(var-get (find-var (symbol (str "emmy-course." id) %))) names)
                before (mapv deref atoms)]
            (is (= 3 (count (set atoms))))
            (doseq [[i rows] (map-indexed vector controls)]
              (let [a (nth atoms i) defaults (nth before i)]
                (is (= defaults (mapv #(nth % 4) rows)))
                (try
                  (doseq [j [5 1 2]]
                    (reset! a (mapv #(nth % j) rows))
                    (is (nil? (:error @ws/!doc)))
                    (is (= (assoc before i @a) (mapv deref atoms))))
                  (finally (reset! a defaults))))))))))
  (testing "Independent reference cases"
    (is (= 1/3 (first (call "e01" :fraction 1 3))))
    (is (= [12 5 9] (call "e02" :combine 1 2)))
    (is (zero? (last (call "e03" :work-done 5 -2))))
    (is (zero? (last (call "e04" :slope 1))))
    (is (= [12 10] (vec (rest (call "e05" :partials 2 3)))))
    (is (= [-1 2] (vec (last (call "e05" :jacobian 1 -2)))))
    (is (= [1/120 1] (call "e06" :coefficient 5)))
    (is (near 2 (first (call "e07" :signed-area 1))))
    (is (= 1/12 (last (call "e07" :midpoint 8))))
    (is (= [5 5 -5] (call "e08" :area-form 2 3)))
    (is (= 0 (e/freeze (first (call "e09" :residual 1 4 2)))))
    (is (= [1 -1 4] (call "e10" :bracket 2 1)))
    (is (near -1 (second (call "e11" :advance 1 (/ Math/PI 2)))))
    (let [period (first (call "e12" :pendulum-period 120))
          [q _ drift] (call "e12" :release 120 period)]
      (is (< 8.62 period 8.64))
      (is (near (Math/toRadians 120) q))
      (is (< drift 1e-6)))))
