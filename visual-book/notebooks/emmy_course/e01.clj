^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e01
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 1)

;; # 1. 数与符号
;;
;; 先把 `emmy.env` 起名为 `e`. `e/+` 和 `e/*` 会根据输入选择运算. 先把函数复制进 REPL, 再展开每个结果下的复算区, 运行当前的调用式.

(clerk/code "(require '[emmy.env :as e])")

;; ## 1.1  保留一个精确的分数
;;
;; 读 `e//` 时把第一个斜线看作命名空间分隔符, 后面的 `/` 才是除法函数. 让同一个商分别经过整数和浮点两条路径.

^{::clerk/visibility {:code :show :result :hide}}
(defn fraction [p q]
  (let [r (e// p q)]
    [r (double r) (e/* q r)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !fraction (atom [1 3]))

(v/controls #'!fraction
            [["分子 p" 1 12 1 1 7]
             ["分母 q" 2 16 1 3 8]])

^{::clerk/visibility {:code :hide :result :hide}}
(def fraction-result (apply fraction @!fraction))

(v/math ["r" "r_{float}" "qr"] fraction-result)

(v/inspect 'fraction @!fraction fraction-result)

;; 先试 1/3, 再看 7/8. 分母只含 2 的幂时, 这里的二进制浮点数可以精确表示它. 显示的小数只保留有限位数.

;; ## 1.2  一个定义, 两种输入
;;
;; 单引号让 `'x` 作为符号传入. 去掉引号, `x` 就是滑块提供的值. 调节平移量, 同时检查多项式的系数和曲线的最低点.

^{::clerk/visibility {:code :show :result :hide}}
(defn square-shift [a x]
  (let [f (fn [z] (e/square (e/- z a)))]
    [(e/simplify (f 'x)) (f x)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !square-shift (atom [2 1]))

(v/controls #'!square-shift
            [["平移量 a" -3 3 1 2 -1]
             ["取值 x" -4 4 1 1 -1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def square-shift-result (apply square-shift @!square-shift))

(v/math ["f(x)" "f(x_0)"] square-shift-result)

(v/inspect 'square-shift @!square-shift square-shift-result)

(let [[a x] @!square-shift]
  (v/plot "平移后的抛物线" ["x" "f"]
          [["f(x)" (v/sample #(e/square (e/- % a)) -4 4)]
           ["当前取值" [[x (second square-shift-result)]]]]))

;; 令 x 等于 a. 第一行仍是含 x 的式子, 第二行变成 0. 展开后的一次项系数是 −2a.

;; ## 1.3  化简前先判断哪一项会消失
;;
;; 把两个平方项的权重设成一样, 再让其中一个增加 1. `e/simplify` 会尝试把三角恒等式用于符号表达式.

^{::clerk/visibility {:code :show :result :hide}}
(defn identity-check [a b]
  (let [s (e/square (e/sin 'x))
        c (e/square (e/cos 'x))
        f (e/+ (e/* a s) (e/* b c))]
    [f (e/simplify f) (e/simplify (e/- f b))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !identity-check (atom [2 2]))

(v/controls #'!identity-check
            [["sin² 权重" 1 6 1 2 3]
             ["cos² 权重" 1 6 1 2 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def identity-check-result (apply identity-check @!identity-check))

(v/math ["f" "S(f)" "S(f-b)"] identity-check-result)

(v/inspect 'identity-check @!identity-check identity-check-result)

;; 把 cos²x 换成 1−sin²x, 余项就是 (a−b)sin²x. 数学上等价的式子可能有不同的排版.

;; ## 动手检验

(v/quiz "把 (f 'x) 改成 (f x) 后, x 的含义是什么?"
        ["符号 x" "当前参数值" "一个函数"] 1
        "引号阻止 Clojure 查找绑定, 去掉它就会读取局部变量.")

(course/footer 1)
