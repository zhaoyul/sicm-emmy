^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e02
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 2)

;; # 2. 函数也能参加运算
;;
;; 函数可以作为输入, 也可以作为返回值. 先用相同的两个函数做三种组合, 再把具体公式换成一个只有名字的函数.

(clerk/code "(require '[emmy.env :as e])")

;; ## 2.1  相乘和复合的执行顺序
;;
;; 定义 f(x)=x+a 和 g(x)=x². 右侧的函数先执行. `e/*` 作用于两个函数时, 会把相同输入分别送给它们.

^{::clerk/visibility {:code :show :result :hide}}
(defn combine [a x]
  (let [f (fn [z] (e/+ z a))
        g e/square]
    [((e/* f g) x) ((comp f g) x) ((comp g f) x)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !combine (atom [1 2]))

(v/controls #'!combine
            [["增量 a" -3 3 1 1 2]
             ["输入 x" -3 3 1 2 -2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def combine-result (apply combine @!combine))

(v/math ["fg" "f\\circ g" "g\\circ f"] combine-result)

(v/inspect 'combine @!combine combine-result)

(let [[a x] @!combine]
  (v/plot "交换复合顺序" ["x" "y"]
          [["f ∘ g" (v/sample #(+ (* % %) a) -3 3)]
           ["g ∘ f" (v/sample #(e/square (+ % a)) -3 3)]
           ["当前输入" [[x (second combine-result)] [x (last combine-result)]]]]))

;; 取 a=1, x=2. 三种算法依次得到 12、5、9. 去掉平移再看哪两条曲线重合.

;; ## 2.2  让函数返回一个新函数
;;
;; 先选频率 k, 再传位置 x. 给整个函数乘以 2, Emmy 产生的依然是一个可以调用的函数.

^{::clerk/visibility {:code :show :result :hide}}
(defn make-wave [k x]
  (let [wave (fn [n] (fn [t] (e/sin (e/* n t))))
        f (wave k)
        g (e/* 2 f)]
    [(f x) (g x) (e/simplify (g 't))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !make-wave (atom [2 1]))

(v/controls #'!make-wave
            [["频率 k" 1 5 1 2 4]
             ["位置 x" 0 6 0.1 1 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def make-wave-result (apply make-wave @!make-wave))

(v/math ["f(x)" "g(x)" "g(t)"] make-wave-result)

(v/inspect 'make-wave @!make-wave make-wave-result)

;; 把 k 翻倍会让零点更密. 乘在函数外面的 2 只改变振幅.

;; ## 2.3  函数的具体公式可以暂时留空
;;
;; `literal-function` 给未知的实函数命名. 把同一个线性函数放在 h 的里侧和外侧, 比较最终的调用结构.

^{::clerk/visibility {:code :show :result :hide}}
(defn unknown [a b]
  (let [h (e/literal-function 'h)
        g (fn [t] (e/+ (e/* a t) b))]
    [((e/compose h g) 'x)
     ((e/compose g h) 'x)
     (e/simplify ((e/D (e/compose h g)) 'x))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !unknown (atom [2 1]))

(v/controls #'!unknown
            [["斜率 a" 1 4 1 2 1]
             ["常数 b" -3 3 1 1 0]])

^{::clerk/visibility {:code :hide :result :hide}}
(def unknown-result (apply unknown @!unknown))

(v/math ["h\\circ g" "g\\circ h" "D(h\\circ g)"] unknown-result)

(v/inspect 'unknown @!unknown unknown-result)

;; 最后一行出现 D h. 即使没有 h 的实现, Emmy 也能保留它在 g(x) 处的导数, 并乘上线性函数的斜率.

;; ## 动手检验

(v/quiz "若 f(x)=x+1, g(x)=x², 哪个式子在 x=3 时得到 16?"
        ["((comp f g) 3)" "((e/* f g) 3)" "((comp g f) 3)"] 2
        "先加 1 得到 4, 然后平方.")

(course/footer 2)
