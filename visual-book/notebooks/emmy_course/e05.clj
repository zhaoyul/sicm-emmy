^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e05
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 5)

;; # 5. 多元微分与方向
;;
;; 偏导选择一个输入槽, 全导数则保留一次近似所需的全部信息. 先对两个参数分别求导, 再把它们装进一个 up 结构.

(clerk/code "(require '[emmy.env :as e])")

;; ## 5.1  从零开始数参数
;;
;; 固定 y 沿 x 方向切一刀, 或固定 x 沿 y 方向切一刀. `e/partial` 后的整数选中函数的参数槽.

^{::clerk/visibility {:code :show :result :hide}}
(defn partials [x y]
  (let [f (fn [a b] (e/+ (e/* (e/square a) b) (e/square b)))]
    [(f x y) (((e/partial 0) f) x y) (((e/partial 1) f) x y)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !partials (atom [2 3]))

(v/controls #'!partials
            [["横坐标 x" -3 3 1 2 0]
             ["纵坐标 y" -3 3 1 3 -2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def partials-result (apply partials @!partials))

(v/math ["f" "\\partial_x f" "\\partial_y f"] partials-result)

(v/inspect 'partials @!partials partials-result)

;; 第一项偏导是 2xy. 第二项是 x²+2y, 因为求 y 的偏导时 x² 是系数.

;; ## 5.2  全导数吃进一个方向
;;
;; 在 (2,3) 处考察同一函数. 取速度 (u,v), 比较导数的收缩与沿直线路径的导数. 这里没有将速度归一化.

^{::clerk/visibility {:code :show :result :hide}}
(defn direction [u v]
  (let [f (fn [[x y]] (e/+ (e/* (e/square x) y) (e/square y)))
        p (e/up 2 3)
        w (e/up u v)
        df ((e/D f) p)
        path (fn [t] (e/+ p (e/* t w)))]
    [df (e/* df w) ((e/D (comp f path)) 0)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !direction (atom [1 0]))

(v/controls #'!direction
            [["速度 u" -6 6 1 1 2]
             ["速度 v" -6 6 1 0 -1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def direction-result (apply direction @!direction))

(v/math ["Df" "Df\\,w" "(f\\circ p)'(0)"] direction-result)

(v/inspect 'direction @!direction direction-result)

;; 最后两行相等. 把速度翻倍, 每单位时间的变化率也会翻倍. 这正是线性映射的性质.

;; ## 5.3  把导数写成矩阵
;;
;; 把点 (2,3) 输入二维映射 F(x,y)=(xy,x²+y). `D` 记住输入和输出的嵌套结构, `D-as-matrix` 把它排成习惯的行列形式.

^{::clerk/visibility {:code :show :result :hide}}
(defn jacobian [u v]
  (let [F (fn [[x y]] (e/up (e/* x y) (e/+ (e/square x) y)))
        p (e/up 2 3)
        w (e/up u v)]
    [((e/D-as-matrix F) p) (e/* ((e/D F) p) w)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !jacobian (atom [1 -2]))

(v/controls #'!jacobian
            [["向量 u" -3 3 1 1 0]
             ["向量 v" -3 3 1 -2 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def jacobian-result (apply jacobian @!jacobian))

(v/math ["J_F" "J_F w"] jacobian-result)

(v/inspect 'jacobian @!jacobian jacobian-result)

(let [[u v] @!jacobian]
  (v/plot "同一增量经过线性映射" ["第一分量" "第二分量"]
          [["输入" [[0 0] [u v]]] ["输出" [[0 0] (vec (second jacobian-result))]]] true))

;; 把输入依次改成 (1,0) 和 (0,1), 结果正好取出雅可比矩阵的第一列与第二列.

;; ## 动手检验

(v/quiz "在 (2,3) 处, 哪个速度使第二个实验的一阶变化为零?"
        ["(1,1)" "(0,1)" "(5,−6)"] 2
        "把导数 (12,10) 与 (5,−6) 配对, 得 60−60=0.")

(course/footer 5)
