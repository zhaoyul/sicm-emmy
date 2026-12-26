(ns microworlds.models-test
  (:require [clojure.test :refer [deftest is run-tests]]
            [emmy.env :as e]
            [microworlds.models :as m]))

(defn close? [x y]
  (< (Math/abs (- (double x) (double y))) 1e-8))

(deftest differentiation
  (is (every? true? (map close? (m/jet-at-zero) (cycle [0 1 0 -1]))))
  (is (= 13 (count (m/jet-at-zero))))
  (is (close? 0.5 ((e/D e/sin) (/ Math/PI 3)))))

(deftest mechanics
  (is (e/= 0 ((m/pendulum 1 10) [0 0 0])))
  (is (e/= 4 ((m/potential 1/4 2 4) 0)))
  (is (e/= 0 ((m/potential 1/4 2 4) 2)))
  (is (e/= 2 ((m/well 1 1/4 2 4) [0 2 2])))
  (is (e/= -3 ((e/D (m/potential 1/4 2 4)) 1)))
  (is (e/= (e/up -1 0) ((m/central-field 1) (e/up 1 0))))
  (is (some? (m/motion (m/pendulum 'l 'g))))
  (is (some? (m/motion (m/well 'm 'alpha 'beta 'gamma)))))

(deftest geometry
  (is (e/= 0 ((m/constraint 3 2 1) (e/up 0 2 0))))
  (is (e/= 8 ((m/torus-L 3 1) [0 [0 0] [1 0]])))
  (is (every? true? (map close? (m/klein 2.3 0 -0.4) (m/klein 2.3 (* 2 Math/PI) 0.4))))
  (let [k (m/knot 3 1 2 3)]
    (is (every? true? (map close? (k 0) (k (* 2 Math/PI)))))))

(deftest automaton
  (is (= [0 1 1 1 0] (m/next-row 30 [0 0 1 0 0])))
  (is (= [1 1 0 0 1] (m/next-row 30 [0 1 1 1 0]))))

(defn check! []
  (let [{:keys [fail error] :as result} (run-tests 'microworlds.models-test)]
    (when (pos? (+ fail error))
      (throw (ex-info "Model checks failed" result)))))
