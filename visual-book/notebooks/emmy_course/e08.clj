^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns emmy-course.e08
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

(course/header 8)

;; # 8. 坐标变换
;;
;; 极坐标中的一个位置是 (r,θ), 而速度需要同时考虑两条坐标线的尺度. 本课从位置函数出发, 让 Emmy 自动给出对应的线性映射.

(clerk/code "(require '[emmy.env :as e])")

;; ## 8.1  先看一个坐标网格的两条边
;;
;; 角度以度输入, 进入函数前换成弧度. 雅可比的两列分别描述只改半径和只改角度时, 笛卡尔坐标怎样变.

^{::clerk/visibility {:code :show :result :hide}}
(defn polar-map [r a]
  (let [F (fn [[s t]] (e/up (e/* s (e/cos t)) (e/* s (e/sin t))))
        p (e/up r (Math/toRadians a))
        J ((e/D-as-matrix F) p)]
    [(F p) J (e/determinant J)]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !polar-map (atom [2 30]))

(v/controls #'!polar-map
            [["半径 r" 0 4 0.5 2 0]
             ["角度 °" -180 180 15 30 90]])

^{::clerk/visibility {:code :hide :result :hide}}
(def polar-map-result (apply polar-map @!polar-map))

(v/math ["F" "J" "\\det J"] polar-map-result)

(v/inspect 'polar-map @!polar-map polar-map-result)

(let [[r a] @!polar-map]
  (let [[x y] (first polar-map-result)]
    (v/plot "位置与单位角速度产生的切向量" ["x" "y"]
            [["半径为 r 的圆" (mapv (fn [i] [(* r (Math/cos (* i (/ Math/PI 60)))) (* r (Math/sin (* i (/ Math/PI 60))))]) (range 121))]
             ["位置" [[0 0] [x y]]] ["切向量" [[x y] [(- x y) (+ y x)]]]] true)))

;; 在原点角度失去唯一性, 此时行列式也归零. 角度以弧度计量时, 面积的局部放大倍数是 r.

;; ## 8.2  角速度不等于切向速率
;;
;; 在 θ=0 处让径向速度为 u、角速度为 ω. 用坐标映射的导数乘以这个速度结构, 得到平面上的速度.

^{::clerk/visibility {:code :show :result :hide}}
(defn push-velocity [r u w]
  (let [F (fn [[s t]] (e/up (e/* s (e/cos t)) (e/* s (e/sin t))))
        J ((e/D F) (e/up r 0))
        v (e/* J (e/up u w))]
    [v (e/square v) (+ (* u u) (* r r w w))]))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !push-velocity (atom [2 1 3]))

(v/controls #'!push-velocity
            [["半径 r" 1 5 1 2 4]
             ["径向速度 u" -3 3 1 1 0]
             ["角速度 ω" -3 3 1 3 3]])

^{::clerk/visibility {:code :hide :result :hide}}
(def push-velocity-result (apply push-velocity @!push-velocity))

(v/math ["v" "|v|^2" "u^2+r^2\\omega^2"] push-velocity-result)

(v/inspect 'push-velocity @!push-velocity push-velocity-result)

;; 径向和切向互相垂直, 因而速率平方没有交叉项. 把 r 翻倍, 第二项会变成四倍.

;; ## 8.3  用外微分恢复带方向的面积
;;
;; `e/d` 是外微分. 用 `let-coordinates` 引入坐标、基向量场与基 1-形式. 令两个向量分别为 (a,1) 和 (1,b), 比较 d(x dy) 与 dx∧dy.

^{::clerk/visibility {:code :show :result :hide}}
(defn area-form [a b]
  (e/let-coordinates [[x y] e/R2-rect]
    (let [p ((e/point e/R2-rect) (e/up 2 3))
          u (e/+ (e/* a d:dx) d:dy)
          v (e/+ d:dx (e/* b d:dy))
          A (e/wedge dx dy)]
      [(((e/d (e/* x (e/d y))) u v) p)
       ((A u v) p) ((A v u) p)])))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !area-form (atom [2 3]))

(v/controls #'!area-form
            [["第一个系数 a" -3 3 1 2 1]
             ["第二个系数 b" -3 3 1 3 1]])

^{::clerk/visibility {:code :hide :result :hide}}
(def area-form-result (apply area-form @!area-form))

(v/math ["d(x\\,dy)(u,v)" "A(u,v)" "A(v,u)"] area-form-result)

(v/inspect 'area-form @!area-form area-form-result)

;; 有向面积是 ab−1. 交换两个输入就改变符号, 当向量共线时三行都为零.

;; ## 动手检验

(v/quiz "固定角速度, 半径从 2 变成 6, 切向速率怎样变化?"
        ["变成 3 倍" "变成 9 倍" "保持不变"] 0
        "切向速率为 r|ω|. 速率平方中的对应项才变成 9 倍.")

(course/footer 8)
