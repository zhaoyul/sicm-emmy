^{:nextjournal.clerk/visibility {:code :hide :result :show}}
(ns sicm-book
  "可交互的 SICM 阅读笔记."
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.book :as book]
            [sicm.models :as m]
            [sicm.viewer :as view]))

;; # 经典力学的结构与解释
;;
;; 先在实验里调参数. 画布下方的结果由当前 JVM 重新计算.
;; 如果已连接 nREPL, 在 sicm-book 命名空间执行
;; `(reset! !scene (book/scene "2.9.1"))` 进入刚体实验.
^{::clerk/sync true ::clerk/visibility {:code :show :result :hide}}
(defonce !scene (atom (book/scene "0")))

^{::clerk/width :full}
(clerk/with-viewer (view/viewer #'!scene) nil)

;; ## 当前实验的 Clojure 计算
;;
;; 这里重算原始算式. 在离线页面中自行编辑的表达式只留在浏览器中.
^{::clerk/visibility {:code :show :result :show}}
(merge @!scene (book/evaluate @!scene))

;; ## 从拉格朗日量求运动方程
;;
;; 考虑一个质量为 m, 刚度为 k 的线性弹簧. Emmy 把路径当作函数,
;; 分别对位置和速度求偏导, 再对广义动量取时间导数.
^{::clerk/visibility {:code :show :result :hide}}
(defn oscillator-L
  "谐振子的动能减势能."
  [[_ q v]]
  (e/- (e/* 1/2 'm (e/square v)) (e/* 1/2 'k (e/square q))))

^{::clerk/visibility {:code :show :result :show}}
(clerk/tex
 (str (e/->TeX (e/simplify (((e/Lagrange-equations oscillator-L)
                              (e/literal-function 'q)) 't))) "=0"))

;; ## 用守恒量检查数值解
;;
;; 返回前言或 1.12 节, 下面的初角跟随双摆的两根滑块. 步长和画布相同.
;; 改变扰动只影响轨迹分离, 数值解的能量漂移另行计算.
^{::clerk/visibility {:code :show :result :show}}
(let [[a b] (if (= "double" (:key @!scene)) (:params @!scene) [2.18 1.82])
      evolve (fn [x] (nth (m/trajectory m/double-rate (/ 16.0 7200) [x b 0.0 0.0]) 7200))
      base (evolve a)
      changed (evolve (+ a 0.001))]
  {:initial [a b] :time 16 :angles (subvec base 0 2)
   :tip-separation
   (let [tip (fn [[x y]] [(+ (Math/sin x) (Math/sin y))
                          (- (+ (Math/cos x) (Math/cos y)))])]
     (Math/sqrt (reduce + (map m/sq (map - (tip base) (tip changed))))))
   :energy-drift (- (m/double-energy base) (m/double-energy [a b 0 0]))})

;; ## 从连续流到截面
;;
;; 与 3.6.3 节相同, 仅在 x 由负变正的穿越位置留下两个坐标.
^{::clerk/visibility {:code :show :result :show}}
(let [energy (if (= "henon" (:key @!scene)) (first (:params @!scene)) 0.126)
      seed [0.0 0.0 (Math/sqrt (* 2.0 energy)) 0.0]]
  (->> (m/trajectory m/henon-rate 0.01 seed)
       (take 6000) m/section (take 5) vec))

;; ## 先踢后移, 再逆序撤销
;;
;; 在 3.9 节选择 K. 比较原点集与正反各迭代一步后的结果.
^{::clerk/visibility {:code :show :result :show}}
(let [k (if (= "map" (:key @!scene)) (first (:params @!scene)) 1.1)
      x [0.37 -0.6] y (m/standard-map k x)]
  {:K k :start x :forward y :back (m/inverse-map k y)})
