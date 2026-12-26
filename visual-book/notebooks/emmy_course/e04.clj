^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e04
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 4)

;; # 4. 把导数当作函数
;;
;; `e/D` 接受一个函数, 返回它的导函数. 这个过程依赖 Emmy 对各个基础运算的求导规则. 在要参与微分的函数里使用 `e/*`、`e/sin` 等泛型运算, 让微分信息沿表达式传播.

(clerk/code "(require '[emmy.env :as e])")

;; ## 4.1  在选定的点画切线
;;
;; 令 f(x)=x³−3x. 先求导函数, 再给它符号或数值. 直线经过 (a,f(a)), 沿水平方向每增加一单位, 高度改变 f′(a).

^{::clerk/visibility {:code :show :result :hide}}
(defn slope [a]
  (let [f (fn [x] (e/- (e/expt x 3) (e/* 3 x)))
        df (e/D f)]
    [(e/simplify (df 'x)) (f a) (df a)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !slope (atom [0]))

(v/controls #'!slope
            [["切点 a" -2 2 0.1 0 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def slope-result (apply slope @!slope))

(v/math ["f'(x)" "f(a)" "f'(a)"] slope-result)

(v/inspect 'slope @!slope slope-result)

(let [[a] @!slope]
  (let [[_ y m] slope-result]
    (v/plot "曲线与切线" ["x" "y"]
            [["三次函数" (v/sample #(- (* % % %) (* 3 %)) -2.25 2.25)]
             ["局部切线" (v/sample #(+ y (* m (- % a))) (- a 0.65) (+ a 0.65))]
             ["切点" [[a y]]]])))

;; 找出两个水平切点. 斜率在 −1 和 1 都为零, 但一处极大, 另一处极小.

;; ## 4.2  用差商检验自动微分
;;
;; 中心差商取左右各 h 的两个值. 让 n 增加 1, 步长就缩小十倍. 看误差在哪个量级开始回升.

^{::clerk/visibility {:code :show :result :hide}}
(defn secant [x n]
  (let [h (Math/pow 10.0 (- n))
        f e/sin
        d ((e/D f) x)
        approx (/ (- (f (+ x h)) (f (- x h))) (* 2 h))]
    [h d approx (abs (- d approx))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !secant (atom [1 3]))

(v/controls #'!secant
            [["位置 x" 0.5 2 0.1 1 1]
             ["指数 n" 1 16 1 3 15]])

^{::clerk/visibility {:code :hide :result :hide}}
(def secant-result (apply secant @!secant))

(v/math ["h" "Df" "\\delta_h f" "|Df-\\delta_h f|"] secant-result)

(v/inspect 'secant @!secant secant-result)

;; 步长较大时截断误差明显. 当两个正弦值几乎相同, 浮点减法会损失有效数字. `D` 本身无需选这个步长.

;; ## 4.3  二次求导读出加速度
;;
;; 设位置为 cos(kt). 在同一时刻把加速度与位置乘以 k² 后相加, 得到运动方程的残差.

^{::clerk/visibility {:code :show :result :hide}}
(defn acceleration [k t]
  (let [q (fn [s] (e/cos (e/* k s)))
        v (e/D q)
        a (e/D v)]
    [(e/simplify (a 't)) (v t) (a t) (+ (a t) (* k k (q t)))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !acceleration (atom [2 1]))

(v/controls #'!acceleration
            [["角频率 k" 1 5 1 2 4]
             ["时间 t" 0 6 0.1 1 0]])

^{::clerk/visibility {:code :hide :result :hide}}
(def acceleration-result (apply acceleration @!acceleration))

(v/math ["q''(t)" "v" "a" "a+k^2 q"] acceleration-result)

(v/inspect 'acceleration @!acceleration acceleration-result)

;; 把 k 翻倍, 在 t=0 检查加速度的大小. 每次微分都会带出一个 k.

;; ## 动手检验

(v/quiz "对于 f(x)=x³−3x, 如何取得 x=1 处的二阶导数?"
        ["((e/D f) 1)" "((e/D (e/D f)) 1)" "(e/D (f 1))"] 1
        "先把 D 用在函数上两次, 最后代入 1 得 6.")

(course/footer 4)
