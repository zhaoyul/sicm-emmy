^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e03
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 3)

;; # 3. 向量、对偶与矩阵
;;
;; 同样是两个数, 它们可以表示位移, 也可以表示用来测量位移的线性函数. 用结构的方向表达这种区别.

(clerk/code "(require '[emmy.env :as e])")

;; ## 3.1  位移与力的配对
;;
;; 取位移 u=(x,y) 和恒力 F=(2,5). `up` 放位移分量, `down` 放作用在位移上的两个系数. 乘法得到做功的标量.

^{::clerk/visibility {:code :show :result :hide}}
(defn work-done [x y]
  (let [u (e/up x y)
        force (e/down 2 5)]
    [u force (e/* force u)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !work-done (atom [3 -2]))

(v/controls #'!work-done
            [["位移 x" -6 6 1 3 5]
             ["位移 y" -5 5 1 -2 -2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def work-done-result (apply work-done @!work-done))

(v/math ["u" "F" "F u"] work-done-result)

(v/inspect 'work-done @!work-done work-done-result)

(let [[x y] @!work-done]
  (v/plot "两个分量如何抵消" ["x" "y"]
          [["位移" [[0 0] [x y]]] ["力" [[0 0] [2 5]]]
           ["零功方向" [[-6 2.4] [6 -2.4]]]] true))

;; 点击对照. 位移并不为零, 但两个方向贡献的功正好抵消. 图中使用正交单位基, 将力画成对应的向量.

;; ## 3.2  两列向量围成的有向面积
;;
;; 用 `matrix-by-rows` 按行造矩阵. 两列分别是两个基向量的像. 改动第一列, 观察平行四边形何时退化成线段.

^{::clerk/visibility {:code :show :result :hide}}
(defn area-map [a b]
  (let [M (e/matrix-by-rows [a 1] [b 2])]
    [M (e/determinant M) (e/* M (e/up 1 1))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !area-map (atom [2 1]))

(v/controls #'!area-map
            [["第一列 x" -3 3 1 2 1]
             ["第一列 y" -3 3 1 1 2]])

^{::clerk/visibility {:code :hide :result :hide}}
(def area-map-result (apply area-map @!area-map))

(v/math ["M" "\\det M" "M(1,1)"] area-map-result)

(v/inspect 'area-map @!area-map area-map-result)

(let [[a b] @!area-map]
  (v/plot "单位正方形与它的像" ["x" "y"]
          [["原图形" [[0 0] [1 0] [1 1] [0 1] [0 0]]]
           ["变换后" [[0 0] [a b] [(+ a 1) (+ b 2)] [1 2] [0 0]]]] true))

;; 行列式 2a−b 是带符号的面积. 当第一列与第二列共线时, 不同输入可以映到同一个点.

;; ## 3.3  用逆变换还原一个点
;;
;; 剪切矩阵把横坐标改为 x+ky, 纵坐标保持不变. 先手算应该减去哪一项, 再让 Emmy 求逆.

^{::clerk/visibility {:code :show :result :hide}}
(defn undo-shear [k y]
  (let [M (e/matrix-by-rows [1 k] [0 1])
        w (e/* M (e/up 1 y))
        N (e/invert M)]
    [w N (e/* N w)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !undo-shear (atom [2 2]))

(v/controls #'!undo-shear
            [["剪切 k" -4 4 1 2 -2]
             ["高度 y" -3 3 1 2 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def undo-shear-result (apply undo-shear @!undo-shear))

(v/math ["w" "M^{-1}" "M^{-1}w"] undo-shear-result)

(v/inspect 'undo-shear @!undo-shear undo-shear-result)

;; 把 k 调到 −2, 逆矩阵右上角随之变成 2. 这个矩阵的行列式恒为 1, 因此每次都可逆.

;; ## 动手检验

(v/quiz "矩阵 [[1,1],[2,2]] 把单位方形变成什么?"
        ["线段" "面积为 1 的图形" "一个点"] 0
        "两个基向量都映为 (1,2), 仍保留一个独立方向.")

(course/footer 3)
