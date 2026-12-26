^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e12
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 12)

;; # 12. 单摆的非线性
;;
;; 把摆长和重力加速度选成使 g/ℓ=1 的单位, 以弧度量角. 从能量表达式出发, 亲手判断小角近似什么时候值得信任. 三次实验分别检验方程、轨迹和周期.

(clerk/code "(require '[emmy.env :as e])")

;; ## 12.1  由拉格朗日量推出非线性项
;;
;; 最低点的势能取为零, 则 V=1−cos q. 用一个尚未写出公式的函数 q 表示摆角, 再用同一角度比较线性与非线性恢复力.

^{::clerk/visibility {:code :show :result :hide}}
(defn pendulum-eq [a]
  (let [L (fn [[_ q v]]
            (e/- (e// (e/square v) 2) (e/- 1 (e/cos q))))
        q (e/literal-function 'q)
        theta (Math/toRadians a)]
    [(e/simplify (((e/Lagrange-equations L) q) 't))
     (- (e/sin theta)) (- theta)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !pendulum-eq (atom [15]))

(v/controls #'!pendulum-eq
            [["初始角 °" 5 165 5 15 120]])

^{::clerk/visibility {:code :hide :result :hide}}
(def pendulum-eq-result (apply pendulum-eq @!pendulum-eq))

(v/math ["R(t)" "\\ddot q(0)" "\\ddot q_{lin}(0)"] pendulum-eq-result)

(v/inspect 'pendulum-eq @!pendulum-eq pendulum-eq-result)

(let [[a] @!pendulum-eq]
  (let [x (Math/toRadians a)]
    (v/plot "恢复加速度的差距" ["q" "加速度"]
            [["原方程" (v/sample #(- (e/sin %)) 0 Math/PI)]
             ["小角近似" (v/sample - 0 Math/PI)]
             ["当前角度" [[x (second pendulum-eq-result)] [x (- x)]]]])))

;; 令第一行等于零, 就得到 q″=−sin q. 线性化把 sin q 换成 q. 大角度时, 线性模型高估了恢复力.

;; ## 12.2  从静止释放, 比较同一时刻的位置
;;
;; 在静止点 q(0)=A, v(0)=0 释放摆球. 用第 11 课的状态推进器算非线性解, 同时记录能量误差. 线性模型的预测是 A cos t.

^{::clerk/visibility {:code :show :result :hide}}
(defn release [a t]
  (let [A (Math/toRadians a)
        field (fn [] (fn [[_ q v]] (e/up 1 v (e/- (e/sin q)))))
        [_ q v] ((e/state-advancer field) (e/up 0.0 A 0.0) t
                 {:compile? false :epsilon 1e-9})
        drift (+ (* 0.5 v v) (- (e/cos A) (e/cos q)))]
    [q (* A (e/cos t)) (abs drift)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !release (atom [15 6.3]))

(v/controls #'!release
            [["初始角 °" 5 165 5 15 120]
             ["时间 t" 0.1 20 0.01 6.3 6.3]])

^{::clerk/visibility {:code :hide :result :hide}}
(def release-result (apply release @!release))

(v/math ["q(t)" "q_{lin}(t)" "|E(t)-E(0)|"] release-result)

(v/inspect 'release @!release release-result)

;; 当能量漂移很小、两个角度却明显不同时, 先检查近似模型本身. 数值求解的误差与小角近似的误差有不同来源.

;; ## 12.3  从能量守恒独立算出周期
;;
;; 由 v²/2=cos q−cos A 得到四分之一周期的时间积分. 在转折点速度为零, 用 sin(q/2)=sin(A/2) sin u 换元, 把上限统一成 π/2, 再乘以 4.

^{::clerk/visibility {:code :show :result :hide}}
(defn pendulum-period [a]
  (let [A (Math/toRadians a)
        k (e/sin (/ A 2))
        f (fn [u] (/ 1 (e/sqrt (- 1 (e/square (* k (e/sin u)))))))
        T (* 4 (e/definite-integral f 0 (/ Math/PI 2)))
        T0 (* 2 Math/PI)]
    [T T0 (* 100 (- (/ T T0) 1))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !pendulum-period (atom [15]))

(v/controls #'!pendulum-period
            [["初始角 °" 5 165 5 15 120]])

^{::clerk/visibility {:code :hide :result :hide}}
(def pendulum-period-result (apply pendulum-period @!pendulum-period))

(v/math ["T" "T_0" "100(T/T_0-1)"] pendulum-period-result)

(v/inspect 'pendulum-period @!pendulum-period pendulum-period-result)

;; 从 15° 换成 120°, 看周期相对 2π 增加了百分之几. 把得到的 T 带回上一节, 取相同初始角, 到一个周期后摆球应回到释放点.

;; ## 动手检验

(v/quiz "把摆角增大到 120°, 为什么一个小角周期后还没有回到释放点?"
        ["非线性摆的周期更长" "能量一定耗散了" "求解器只能取整数时间"] 0
        "大角度使恢复力比线性预测弱. 用第三个实验的周期再做一次第二个实验, 就能独立核对.")

(course/footer 12)
