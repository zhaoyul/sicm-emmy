^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e10
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 10)

;; # 10. 相空间与守恒量
;;
;; 把速度 v 换成动量 p 后, 描述状态的三个槽变成 (t,q,p). 本课取质量与劲度均为 1 的振子, 用同一个泊松括号算位置、动量和能量的变化.

(clerk/code "(require '[emmy.env :as e])")

;; ## 10.1  先用正则坐标校准符号
;;
;; 坐标函数 `e/coordinate` 和动量函数 `e/momentum` 都从完整状态取值. 先比较两个输入的顺序, 再把坐标换成坐标的平方.

^{::clerk/visibility {:code :show :result :hide}}
(defn bracket [q p]
  (let [Q e/coordinate P e/momentum
        z (e/up 0 q p)
        pb e/Poisson-bracket]
    [((pb Q P) z) ((pb P Q) z)
     ((pb (fn [s] (e/square (Q s))) P) z)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !bracket (atom [2 1]))

(v/controls #'!bracket
            [["位置 q" -3 3 1 2 -1]
             ["动量 p" -3 3 1 1 3]])

^{::clerk/visibility {:code :hide :result :hide}}
(def bracket-result (apply bracket @!bracket))

(v/math ["\\{q,p\\}" "\\{p,q\\}" "\\{q^2,p\\}"] bracket-result)

(v/inspect 'bracket @!bracket bracket-result)

;; 前两行与位置、动量的数值无关. 最后一行是 2q, 这里与 p 取括号的作用等同于对 q 求偏导.

;; ## 10.2  从一份 H 计算两个变化率
;;
;; 设 H=(q²+p²)/2. 对没有显式时间依赖的量 A, 沿轨道的变化率为 {A,H}. 看当前向量是否垂直于从原点出发的半径.

^{::clerk/visibility {:code :show :result :hide}}
(defn phase-flow [q p]
  (let [H (fn [[_ x y]] (e// (e/+ (e/square x) (e/square y)) 2))
        z (e/up 0 q p)
        rate (fn [f] ((e/Poisson-bracket f H) z))]
    [(H z) (rate e/coordinate) (rate e/momentum)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !phase-flow (atom [2 0]))

(v/controls #'!phase-flow
            [["位置 q" -3 3 0.5 2 0]
             ["动量 p" -3 3 0.5 0 -2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def phase-flow-result (apply phase-flow @!phase-flow))

(v/math ["H" "\\dot q" "\\dot p"] phase-flow-result)

(v/inspect 'phase-flow @!phase-flow phase-flow-result)

(let [[q p] @!phase-flow]
  (let [[energy u w] phase-flow-result
        r (Math/sqrt (* 2 energy))]
    (v/plot "等能线与局部流向" ["q" "p"]
            [["等能线" (mapv (fn [i] (let [t (* i (/ Math/PI 60))]
                                          [(* r (Math/cos t)) (* r (Math/sin t))])) (range 121))]
             ["局部流" [[q p] [(+ q (* 0.4 u)) (+ p (* 0.4 w))]]]
             ["当前点" [[q p]]]] true)))

;; 起点 (2,0) 的流向下. 速度方向是 (p,−q), 同半径 (q,p) 的内积为零. 图中线段长度按 0.4 个时间单位缩放.

;; ## 10.3  一个看似相似的量也守恒吗
;;
;; 保持真实能量 H 不变, 另取候选量 A=(a q²+p²)/2. 同时计算符号括号和当前状态下的数值, 区分某一点为零与恒等为零.

^{::clerk/visibility {:code :show :result :hide}}
(defn invariant [a q p]
  (let [energy (fn [k] (fn [[_ x y]]
                         (e// (e/+ (e/* k (e/square x)) (e/square y)) 2)))
        change (e/Poisson-bracket (energy a) (energy 1))]
    [(e/simplify (change (e/up 0 'q 'p))) (change (e/up 0 q p))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !invariant (atom [2 2 1]))

(v/controls #'!invariant
            [["系数 a" 1 5 1 2 1]
             ["位置 q" -3 3 1 2 2]
             ["动量 p" -3 3 1 1 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def invariant-result (apply invariant @!invariant))

(v/math ["\\{A,H\\}" "\\dot A"] invariant-result)

(v/inspect 'invariant @!invariant invariant-result)

;; 将动量设为 0 可以让瞬时变化率为零. 只有 a=1 才能让该括号在整个相平面都为零.

;; ## 动手检验

(v/quiz "从 (q,p)=(0,2) 出发, 初始运动方向是什么?"
        ["向右" "向下" "向上"] 0
        "(q̇,ṗ)=(p,−q)=(2,0), 横轴是位置 q.")

(course/footer 10)
