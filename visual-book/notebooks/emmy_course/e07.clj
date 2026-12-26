^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e07
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 7)

;; # 7. 数值积分
;;
;; 积分返回一个数, 但判断这个数是否可信还需要第二条计算路径. 下面先检查有符号的面积, 再用可以手算的离散近似和原函数端点做对照.

(clerk/code "(require '[emmy.env :as e])")

;; ## 7.1  正负区域如何相消
;;
;; 上限 b 用 π 的倍数给出. 正弦在前半周为正, 后半周为负. 使用 `definite-integral` 做数值求积, 再与原函数 −cos 的端点差比较.

^{::clerk/visibility {:code :show :result :hide}}
(defn signed-area [u]
  (let [b (* u Math/PI)
        I (e/definite-integral e/sin 0 b)
        exact (- 1 (e/cos b))]
    [I exact (abs (- I exact))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !signed-area (atom [1]))

(v/controls #'!signed-area
            [["上限 b / π" 0.25 2 0.25 1 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def signed-area-result (apply signed-area @!signed-area))

(v/math ["I" "1-\\cos b" "|\\Delta|"] signed-area-result)

(v/inspect 'signed-area @!signed-area signed-area-result)

(let [[u] @!signed-area]
  (v/plot "上限右移, 累积量先升后降" ["x" "y"]
          [["sin x" (v/sample e/sin 0 (* u Math/PI))]
           ["累积积分" (v/sample #(- 1 (e/cos %)) 0 (* u Math/PI))]]))

;; 取整周期后, 结果接近 0. 若要得到所有区域的几何面积, 需要对绝对值积分.

;; ## 7.2  把区间平分做中点求积
;;
;; 在 [0,1] 上积分 x². 每个小区间只看中点, 乘以宽度 1/n 后相加. 这里用有理数保留近似公式自身的精确误差.

^{::clerk/visibility {:code :show :result :hide}}
(defn midpoint [n]
  (let [h (/ 1 n)
        terms (for [i (range n)] (e/square (* h (+ i 1/2))))
        S (* h (reduce + terms))]
    [S (- 1/3 S) (* n n (- 1/3 S))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !midpoint (atom [4]))

(v/controls #'!midpoint
            [["分段数 n" 1 32 1 4 8]])

^{::clerk/visibility {:code :hide :result :hide}}
(def midpoint-result (apply midpoint @!midpoint))

(v/math ["S_n" "1/3-S_n" "n^2(1/3-S_n)"] midpoint-result)

(v/inspect 'midpoint @!midpoint midpoint-result)

;; 第三行恒为 1/12. 把 n 加倍会使误差缩小到四分之一. 这个常数属于当前的二次函数和区间.

;; ## 7.3  把导数积回来
;;
;; 从 f(x)=exp(−kx) 生成导函数, 再积分. 先猜结果的正负, 然后检查它和端点增量是否一致.

^{::clerk/visibility {:code :show :result :hide}}
(defn integrate-derivative [k b]
  (let [f (fn [x] (e/exp (e/* (- k) x)))
        area (e/definite-integral (e/D f) 0 b)
        change (- (f b) (f 0))]
    [area change (abs (- area change))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !integrate-derivative (atom [2 1]))

(v/controls #'!integrate-derivative
            [["衰减 k" 1 5 1 2 4]
             ["上界 b" 0.1 3 0.1 1 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def integrate-derivative-result (apply integrate-derivative @!integrate-derivative))

(v/math ["\\int_0^b Df" "f(b)-f(0)" "|\\Delta|"] integrate-derivative-result)

(v/inspect 'integrate-derivative @!integrate-derivative integrate-derivative-result)

;; 函数始终为正, 导数却始终为负, 所以端点增量为负. 浮点计算留下的小误差用绝对值比较.

;; ## 动手检验

(v/quiz "将中点实验从 8 段改为 16 段, 误差变为多少?"
        ["原来的一半" "原来的四分之一" "原来的两倍"] 1
        "此处误差为 1/(12n²).")

(course/footer 7)
