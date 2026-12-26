^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e06
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 6)

;; # 6. 用级数逼近函数
;;
;; `e/taylor-series` 返回惰性幂级数. 先取有限个系数, 再指定离展开点的位移, 最后决定累加到哪一阶. 用 `take` 限定输出, 避免在 REPL 里打印整个无穷序列.

(clerk/code "(require '[emmy.env :as e])")

;; ## 6.1  从零阶开始数系数
;;
;; 正弦在原点展开. 第 n 项系数等于 n 阶导数除以 n!, 取到第 n 项一共需要 n+1 个位置.

^{::clerk/visibility {:code :show :result :hide}}
(defn coefficient [n]
  (let [s (e/taylor-series e/sin 0)
        a (nth s n)
        factorial (reduce * 1 (range 1 (inc n)))]
    [a (e/* factorial a)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !coefficient (atom [3]))

(v/controls #'!coefficient
            [["阶数 n" 0 9 1 3 5]])

^{::clerk/visibility {:code :hide :result :hide}}
(def coefficient-result (apply coefficient @!coefficient))

(v/math ["a_n" "n!a_n"] coefficient-result)

(v/inspect 'coefficient @!coefficient coefficient-result)

;; 观察 3、5、7 阶的符号. 偶次项都为零, 因此从 5 阶升到 6 阶不会改进近似.

;; ## 6.2  把一条曲线逐项拼起来
;;
;; 级数作用到 x 后得到各项的值. `series:sum` 的上限包含 n 本身. 先看原点附近, 再看右端的误差.

^{::clerk/visibility {:code :show :result :hide}}
(defn truncate-sin [n x]
  (let [s (e/taylor-series e/sin 0)
        p (e/series:sum (s x) n)]
    [p (e/sin x) (abs (- p (e/sin x)))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !truncate-sin (atom [3 2]))

(v/controls #'!truncate-sin
            [["最高阶 n" 1 11 1 3 9]
             ["位置 x" -3 3 0.1 2 3]])

^{::clerk/visibility {:code :hide :result :hide}}
(def truncate-sin-result (apply truncate-sin @!truncate-sin))

(v/math ["P_n(x)" "\\sin x" "|P_n-\\sin x|"] truncate-sin-result)

(v/inspect 'truncate-sin @!truncate-sin truncate-sin-result)

(let [[n x] @!truncate-sin]
  (let [s (e/taylor-series e/sin 0)
        coeffs (vec (take (inc n) s))
        poly (fn [z] (reduce (fn [a c] (+ c (* z a))) 0.0 (rseq coeffs)))]
    (v/plot "同一展开点, 不同阶数" ["x" "y"]
            [["sin x" (v/sample e/sin -3 3)] ["截断式" (v/sample poly -3 3)]
             ["近似值" [[x (first truncate-sin-result)]]]])))

;; 把最高阶设为 1, 只剩原点的切线. 展开点附近即使低阶也很准, 远处通常需要更多项.

;; ## 6.3  别把位置当成位移
;;
;; 在 a 处展开指数函数, 用三阶多项式预测 x 处的值. 分别输入 x−a 和 x, 看两个答案各自接近什么.

^{::clerk/visibility {:code :show :result :hide}}
(defn center [a x]
  (let [s (e/taylor-series e/exp a)]
    [(e/series:sum (s (- x a)) 3)
     (e/exp x)
     (e/series:sum (s x) 3)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !center (atom [1 1.2]))

(v/controls #'!center
            [["中心 a" -2 2 1 1 0]
             ["位置 x" -2 2 0.1 1.2 1.2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def center-result (apply center @!center))

(v/math ["P_a(x-a)" "e^x" "P_a(x)"] center-result)

(v/inspect 'center @!center center-result)

;; 若 a=0, 两个输入恰好一样. 其他情况下直接输入 x, 估计的目标是 exp(a+x).

;; ## 动手检验

(v/quiz "sin 在零点的七阶系数要用哪个下标?"
        ["6" "7" "8"] 1
        "常数是第 0 项. 用 nth 取 7, 或先 take 8 再取最后一项.")

(course/footer 6)
