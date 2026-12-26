;; # 可计算的微世界
;;
;; 先看单摆, 再切到四次势阱. 把初速度往上调, 观察能量跨过势垒的那一刻.
;; 下面的实验窗口可以独立运行. 在 Clerk 里, 泰勒实验使用 Emmy 在零点算出的导数.

^{:nextjournal.clerk/visibility {:code :hide :result :hide}
  :nextjournal.clerk/toc true}
(ns emmy-clerk-demo.microworlds
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [emmy.env :as e]
            [microworlds.models :as m]
            [nextjournal.clerk :as clerk]))

^{:nextjournal.clerk/no-cache true
  :nextjournal.clerk/width :full
  :nextjournal.clerk/visibility {:code :hide}}
(let [source (slurp (io/resource "microworlds/lab.html") :encoding "UTF-8")
      jet (str "[" (str/join "," (m/jet-at-zero)) "]")
      page (str/replace source "/*EMMY_JET*/null" jet)
      encoded (.encodeToString (java.util.Base64/getEncoder)
                               (.getBytes ^String page "UTF-8"))]
  (clerk/html
   [:iframe {:title "Emmy 数学与物理实验"
             :sandbox "allow-scripts allow-popups allow-popups-to-escape-sandbox"
             :style {:width "100%" :height "900px" :border "0"}
             :src (str "data:text/html;charset=utf-8;base64," encoded)}]))

;; ## 01 / 单摆的相轨迹
;;
;; 质量取 1. 转动和摆动的分界能量为 2gℓ. 从最低点释放时, 临界角速度是 2√(g/ℓ).
;; 用 Emmy 从拉格朗日量推导运动方程, 下面的表达式应等于零.

(clerk/tex (e/->TeX (m/motion (m/pendulum 'l 'g))))

;; ## 02 / 从一个势阱跃入另一个
;;
;; 将能量零点整体平移 γ, 再看力的表达式. γ 消失了, 说明它不影响实际轨迹.

(clerk/tex (e/->TeX (e/simplify (e/- ((e/D (m/potential 'alpha 'beta 'gamma)) 'x)))))

(clerk/tex (e/->TeX (m/motion (m/well 'm 'alpha 'beta 'gamma))))

;; ## 03 / 通过初速度发射轨道
;;
;; 这里用一个固定引力中心模拟桌面引力实验. 单位距离处, 初始径向速度为零时,
;; 圆轨道速度是 √μ. 把下式的坐标换成 (0, 1), 看引力方向如何变化.

((m/central-field 1) (e/up 1 0))

;; ## 04 / 对偶数里的方向导数
;;
;; 因为 ε² = 0, sin(x + εd) 的一次项就是 d cos x.

(clerk/tex (e/->TeX (e/* 'd ((e/D e/sin) 'x))))

;; ## 05 / 泰勒展开
;;
;; 这些是各阶导数在零点的值. 第 k 个系数还要除以 k!, 取样横坐标与展开点是两个不同的量.

(m/jet-at-zero)

;; ## 06 / 环面结
;;
;; 改变 p 和 q 时比较位置和切向量. 下式用自动微分求 (2,3) 环面结的切向量.

(clerk/tex (e/->TeX ((e/D (m/knot 3 1 2 3)) 't)))

;; ## 07 / 环面上的自由运动
;;
;; 只给初值, 沿切平面做自由运动. u 是环绕 z 轴的经度, v 是截面角.
;; 拉格朗日量中不显含 u, 因此相应的广义动量守恒.

(clerk/tex
 (e/->TeX ((m/torus-L 'R 'r) (e/up 't (e/up 'u 'v) (e/up 'du 'dv)))))

;; ## 08 / 克莱因瓶
;;
;; 沿经度走一周后截面方向翻转. 可以比较下面两个三维点, 差异来自浮点舍入.

[(m/klein 2.3 0 0.7) (m/klein 2.3 (* 2 Math/PI) -0.7)]

;; ## 09 / 椭球约束
;;
;; 约束函数值为零才在曲面上. 用它的导数得到法向协向量. 数值实验在每一步后
;; 同时校正位置与切向速度, 避免小球逐渐离开曲面.

(clerk/tex (e/->TeX ((e/D (m/constraint 'a 'b 'c)) (e/up 'x 'y 'z))))

;; ## 10 / Rule 30
;;
;; 以中央种子开始, 左右边界固定为 0. 三个邻居编码为二进制下标, 在规则编号中查相应的位.

(vec (take 6 (iterate (partial m/next-row 30) [0 0 0 0 0 1 0 0 0 0 0])))

;; ## 参考演讲
;;
;; - [Sam Ritchie 在 Clojure/Conj 2023 的演讲](https://www.youtube.com/watch?v=B9kqD8vBuwU)
;; - [Sam Ritchie 在 Strange Loop 2023 的演讲](https://www.youtube.com/watch?v=Jv2JgzAl5yU)
;; - [Tovieye Ozi 在 re:Clojure 2021 的自动微分演讲](https://www.youtube.com/watch?v=kp-4WuyDGww)
