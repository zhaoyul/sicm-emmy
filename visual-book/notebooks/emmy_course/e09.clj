^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e09
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 9)

;; # 9. 从路径到运动方程
;;
;; 一条路径 q 只接收时间. 拉格朗日量 L 却同时需要时间、位置与速度. 先用 `Gamma` 把两种输入接起来, 再从 L 生成方程, 检查给定的路径能否满足它.

(clerk/code "(require '[emmy.env :as e])")

;; ## 9.1  从路径提取局部状态
;;
;; 试一条二次路径 q(t)=a t². `Gamma` 产生新函数, 在指定时刻给出时间、位置和一阶导数.

^{::clerk/visibility {:code :show :result :hide}}
(defn lift-path [a t]
  (let [q (fn [s] (e/* a (e/square s)))
        local (e/Gamma q)]
    [(local t) ((e/D (e/D q)) t)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !lift-path (atom [2 1]))

(v/controls #'!lift-path
            [["系数 a" -3 3 1 2 -1]
             ["时间 t" 0 4 0.25 1 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def lift-path-result (apply lift-path @!lift-path))

(v/math ["\\Gamma[q](t)" "q''(t)"] lift-path-result)

(v/inspect 'lift-path @!lift-path lift-path-result)

;; 把时间调为零. 位置和速度同时为零, 加速度仍是 2a. 局部状态的三个分量不包含加速度.

;; ## 9.2  动能减势能与动能加势能
;;
;; 取试探路径 cos(t), 质量为 m, 劲度为 k. 将局部状态送入两个不同的函数. 观察 L 与总能量 E 在一个周期内的变化.

^{::clerk/visibility {:code :show :result :hide}}
(defn oscillator-L [m k t]
  (let [[_ q v] ((e/Gamma e/cos) t)
        T (* 1/2 m v v)
        V (* 1/2 k q q)]
    [(- T V) (+ T V)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !oscillator-L (atom [2 2 1]))

(v/controls #'!oscillator-L
            [["质量 m" 1 4 1 2 1]
             ["劲度 k" 1 5 1 2 4]
             ["时间 t" 0 6 0.1 1 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def oscillator-L-result (apply oscillator-L @!oscillator-L))

(v/math ["L=T-V" "E=T+V"] oscillator-L-result)

(v/inspect 'oscillator-L @!oscillator-L oscillator-L-result)

(let [[m k t] @!oscillator-L]
  (let [obj (fn [i] (v/sample #(nth (oscillator-L m k %) i) 0 (* 2 Math/PI)))]
    (v/plot "在同一条路径上计算" ["t" "数值"]
            [["L" (obj 0)] ["E" (obj 1)] ["当前时刻" [[t (first oscillator-L-result)]]]])))

;; 当 m=k 时, 试探路径的角频率正好合适. 能量保持不变, L 仍会振荡. 把 k 单独改大后, 这条路径就不再是解.

;; ## 9.3  检验一条路径是否满足运动方程
;;
;; 先定义 L(t,q,v)=(mv²−kq²)/2. `Lagrange-equations` 接受 L, 返回一个作用于路径的算子. 把候选路径 cos(ωt) 送进去.

^{::clerk/visibility {:code :show :result :hide}}
(defn residual [m k w]
  (let [L (fn [[_ q v]]
            (e// (e/- (e/* m (e/square v))
                       (e/* k (e/square q))) 2))
        q (fn [t] (e/cos (e/* w t)))
        R ((e/Lagrange-equations L) q)]
    [(e/simplify (R 't)) (- k (* m w w))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !residual (atom [1 4 1]))

(v/controls #'!residual
            [["质量 m" 1 4 1 1 1]
             ["劲度 k" 1 9 1 4 4]
             ["角频率 ω" 1 3 1 1 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def residual-result (apply residual @!residual))

(v/math ["R(t)" "k-m\\omega^2"] residual-result)

(v/inspect 'residual @!residual residual-result)

;; 残差是 (k−mω²)cos(ωt). 要使它对所有 t 消失, 需要 k=mω². 只测试余弦的零点会遗漏不合格的路径. 在 REPL 里用 `(e/freeze (first (residual 1 4 2)))` 取出数值零. 化简后的符号表达式可能仍是 Emmy 的 Literal 对象, 直接拿给 Clojure 的 `zero?` 会报类型错误.

;; ## 动手检验

(v/quiz "m=2, k=8 时, 哪条路径使残差恒为零?"
        ["cos(t)" "cos(2t)" "cos(4t)"] 1
        "需要 ω²=k/m=4.")

(course/footer 9)
