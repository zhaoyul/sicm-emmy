^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e11
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 11)

;; # 11. 从微分方程到轨道
;;
;; 把高阶方程改写成一阶系统, 让状态按照自己的导数前进. 我们有意保留一条精确解作参照, 用它识别积分误差.

(clerk/code "(require '[emmy.env :as e])")

;; ## 11.1  三维状态的第一个导数为何是 1
;;
;; 独立变量就是时间, 从而 dt/dt=1. 将质量设为 1, 把频率参数与状态分开传给导数函数.

^{::clerk/visibility {:code :show :result :hide}}
(defn rate-field [q p w]
  (let [field (fn [omega]
                (fn [[_ x v]] (e/up 1 v (e/* -1 omega omega x))))]
    [((field w) (e/up 0 q p))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !rate-field (atom [1 0 2]))

(v/controls #'!rate-field
            [["位置 q" -3 3 1 1 -1]
             ["速度 p" -3 3 1 0 2]
             ["角频率 ω" 1 3 1 2 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def rate-field-result (apply rate-field @!rate-field))

(v/math ["\\dot z"] rate-field-result)

(v/inspect 'rate-field @!rate-field rate-field-result)

;; 改变速度只会直接改变位置的变化率. 频率翻倍时, 同一位置的加速度变成四倍.

;; ## 11.2  让 Emmy 负责选步长
;;
;; 从位置 1、速度 0 出发. `state-advancer` 接受由参数产生导数函数的构造器. 最后传入的 t 是推进时长, 求解器会在内部选择更短的步长.

^{::clerk/visibility {:code :show :result :hide}}
(defn advance [w t]
  (let [field (fn [k] (fn [[_ x v]] (e/up 1 v (e/* -1 k k x))))
        step (e/state-advancer field w)
        [_ q v] (step (e/up 0.0 1.0 0.0) t
                      {:epsilon 1e-9 :compile? false})
        exact (e/cos (* w t))]
    [q v exact (abs (- q exact))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !advance (atom [1 1.5]))

(v/controls #'!advance
            [["角频率 ω" 1 3 1 1 2]
             ["推进时间 t" 0.1 12 0.1 1.5 6.3]])

^{::clerk/visibility {:code :hide :result :hide}}
(def advance-result (apply advance @!advance))

(v/math ["q_{num}" "v_{num}" "\\cos(\\omega t)" "|\\Delta q|"] advance-result)

(v/inspect 'advance @!advance advance-result)

(let [[w t] @!advance]
  (v/plot "精确轨迹与数值落点" ["t" "q"]
          [["解析解" (v/sample #(Math/cos (* w %)) 0 12 240)]
           ["数值结果" [[t (first advance-result)]]]]))

;; 末点位置可以用解析解独立核对. epsilon 控制求解精度, 不保证所有时刻的绝对误差都严格小于这个数字.

;; ## 11.3  只换一行更新顺序
;;
;; 再取单位频率. 显式 Euler 同时使用旧位置与旧速度. 辛 Euler 先更新速度, 再用新速度更新位置. 两者从相同初态走 n 步.

^{::clerk/visibility {:code :show :result :hide}}
(defn step-energy [h n]
  (let [energy (fn [[q p]] (* 0.5 (+ (* q q) (* p p))))
        run (fn [symplectic?]
              (let [step (fn [[q p]]
                           (let [v (- p (* h q))]
                             [(+ q (* h (if symplectic? v p))) v]))]
                (energy (nth (iterate step [1.0 0.0]) n))))]
    [(* n h) (run false) (run true)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !step-energy (atom [0.1 100]))

(v/controls #'!step-energy
            [["步长 h" 0.02 0.2 0.01 0.1 0.05]
             ["步数 n" 20 200 10 100 200]])

^{::clerk/visibility {:code :hide :result :hide}}
(def step-energy-result (apply step-energy @!step-energy))

(v/math ["t" "E_{explicit}" "E_{symplectic}"] step-energy-result)

(v/inspect 'step-energy @!step-energy step-energy-result)

(let [[h n] @!step-energy]
  (let [curve (fn [i] (mapv (fn [j] [(* j h) (nth (step-energy h j) i)])
                             (range (inc n))))]
    (v/plot "每步之后的能量" ["t" "E"]
            [["显式 Euler" (curve 1)] ["辛 Euler" (curve 2)] ["初始能量" [[0 0.5] [(* n h) 0.5]]]])))

;; 点对照后步长减半、步数翻倍, 总时长不变. 辛 Euler 的能量仍有波动, 在这里的稳定步长下不会像显式 Euler 那样逐步放大.

;; ## 动手检验

(v/quiz "想在同一时间比较两种步长, 将 h 减半时 n 应怎样改?"
        ["保持原值" "也减半" "加倍"] 2
        "总时长为 nh. 如果时长也变了, 就混入了演化时间的影响.")

(course/footer 11)
