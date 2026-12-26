(ns microworlds.models
  "Executable reference models for the video lab. Coordinate order matches lab.html."
  (:require [emmy.env :as e]))

(defn jet-at-zero []
  ;; Sine has a four-derivative cycle. Use Emmy AD for one cycle.
  (let [values (mapv (fn [f] (double (e/freeze (f 0.0))))
                     (take 4 (iterate e/D e/sin)))]
    (vec (take 13 (cycle values)))))

(defn pendulum [length gravity]
  (fn [[_ q velocity]]
    (e/- (e/* 1/2 (e/square (e/* length velocity)))
         (e/* gravity length (e/- 1 (e/cos q))))))

(defn potential [alpha beta gamma]
  (fn [x]
    (e/+ (e/* alpha (e/expt x 4))
         (e/- (e/* beta (e/square x)))
         gamma)))

(defn well [mass alpha beta gamma]
  (let [V (potential alpha beta gamma)]
    (fn [[_ q velocity]]
      (e/- (e/* 1/2 mass (e/square velocity)) (V q)))))

(defn motion [L]
  (let [q (e/literal-function 'q)]
    (e/simplify (((e/Lagrange-equations L) q) 't))))

(defn torus [R r u v]
  (let [rho (e/+ R (e/* r (e/cos v)))]
    (e/up (e/* rho (e/cos u)) (e/* rho (e/sin u)) (e/* r (e/sin v)))))

(defn knot [R r p q]
  (fn [t] (torus R r (e/* p t) (e/* q t))))

(defn torus-L [R r]
  (fn [[_ [_ v] [du dv]]]
    (e/* 1/2
         (e/+ (e/square (e/* (e/+ R (e/* r (e/cos v))) du))
              (e/square (e/* r dv))))))

(defn klein [R u v]
  (let [s (e/sin (e// u 2))
        c (e/cos (e// u 2))
        a (e/sin v)
        b (e/sin (e/* 2 v))
        rho (e/+ R (e/- (e/* c a) (e/* s b)))]
    (e/up (e/* rho (e/cos u)) (e/* rho (e/sin u)) (e/+ (e/* s a) (e/* c b)))))

(defn constraint [a b c]
  (fn [[x y z]]
    (e/- (e/+ (e/square (e// x a)) (e/square (e// y b)) (e/square (e// z c))) 1)))

(defn central-field [mu]
  (fn [[x y]]
    (let [radius (e/sqrt (e/+ (e/square x) (e/square y)))]
      (e/* (e// (e/- mu) (e/cube radius)) (e/up x y)))))

(defn next-row [rule row]
  (let [padded (concat [0] row [0])]
    (mapv (fn [[l c r]] (if (bit-test rule (+ (* 4 l) (* 2 c) r)) 1 0))
          (partition 3 1 padded))))
