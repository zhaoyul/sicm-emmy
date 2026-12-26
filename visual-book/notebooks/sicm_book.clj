^{:nextjournal.clerk/visibility {:code :hide :result :show}
  :nextjournal.clerk/toc true}
(ns sicm-book
  "分节实验笔记. 每个同步变量可在 nREPL 中独立操作."
  {:nextjournal.clerk/visibility {:code :hide :result :show}
   :nextjournal.clerk/toc true}
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.book :as book]
            [sicm.emmy-course :as course]
            [sicm.models :as m]
            [sicm.viewer :as v]))

;; # 经典力学的结构与解释
;;
;; 用下拉菜单定位全书. 每组独立调参, 图下可查看 Clojure 算式和 JVM 结果.

(course/link)

(v/setup)

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !scene (atom (book/scene "0")))

(v/selector #'!scene)

(v/plot #'!scene)

(v/controls #'!scene)

^{::clerk/width :wide}
(v/equation @!scene)

(v/observation @!scene)

(v/expression @!scene)

(v/result @!scene)

;; **数值检验 · 双摆能量**
;;
;; 比较 16 秒前后的能量. 选择其他模型时, 这个双摆检验使用初始示例的角度.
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

(v/exercises @!scene)

^{::clerk/no-cache true}
(v/reading-toggle #'!scene)

^{::clerk/no-cache true}
(v/reading @!scene)

;; ## 01   拉格朗日力学
;;
;; 固定起点和终点, 从一族候选路径中挑出使作用量平稳的那一条.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !action (atom (book/scene "1.1")))

(v/selector #'!action "1" "1.5.2")

^{::clerk/width :wide}
(v/equation @!action)

(v/controls #'!action)

^{::clerk/width :wide}
(v/plot #'!action)

(v/observation @!action)

(v/expression @!action)

(v/result @!action)

;; **Emmy · 从拉格朗日量求谐振子方程**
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

(v/exercises @!action)

^{::clerk/no-cache true}
(v/reading-toggle #'!action)

^{::clerk/no-cache true}
(v/reading @!action)

;; ### 从约束到运动
;;
;; 把几何约束写进坐标, 再看速度中的交叉项如何改变运动.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !motion (atom (book/scene "1.6")))

(v/selector #'!motion "1.6" "1.7")

^{::clerk/width :wide}
(v/equation @!motion)

(v/controls #'!motion)

^{::clerk/width :wide}
(v/plot #'!motion)

(v/observation @!motion)

(v/expression @!motion)

(v/result @!motion)

(v/exercises @!motion)

^{::clerk/no-cache true}
(v/reading-toggle #'!motion)

^{::clerk/no-cache true}
(v/reading @!motion)

;; ### 守恒量与轨道
;;
;; 比较相等时间间隔内的扫过面积, 再观察角动量在不同坐标下的分量.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !orbit (atom (book/scene "1.8")))

(v/selector #'!orbit "1.8" "1.9")

^{::clerk/width :wide}
(v/equation @!orbit)

(v/controls #'!orbit)

^{::clerk/width :wide}
(v/plot #'!orbit)

(v/observation @!orbit)

(v/expression @!orbit)

(v/result @!orbit)

(v/exercises @!orbit)

^{::clerk/no-cache true}
(v/reading-toggle #'!orbit)

^{::clerk/no-cache true}
(v/reading @!orbit)

;; ### 非完整约束
;;
;; 让球心沿正方形回到原点. 仅知道终点, 能还原球的朝向吗?

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !rolling (atom (book/scene "1.10.3")))

(v/selector #'!rolling "1.10" "1.12")

^{::clerk/width :wide}
(v/equation @!rolling)

(v/controls #'!rolling)

^{::clerk/width :wide}
(v/plot #'!rolling)

(v/observation @!rolling)

(v/expression @!rolling)

(v/result @!rolling)

(v/exercises @!rolling)

^{::clerk/no-cache true}
(v/reading-toggle #'!rolling)

^{::clerk/no-cache true}
(v/reading @!rolling)

;; ## 02   刚体
;;
;; 分别绕两根轴转动, 保持角度不变, 只交换次序.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !axes (atom (book/scene "2.2")))

(v/selector #'!axes "2" "2.8")

^{::clerk/width :wide}
(v/equation @!axes)

(v/controls #'!axes)

^{::clerk/width :wide}
(v/plot #'!axes)

(v/observation @!axes)

(v/expression @!axes)

(v/result @!axes)

(v/exercises @!axes)

^{::clerk/no-cache true}
(v/reading-toggle #'!axes)

^{::clerk/no-cache true}
(v/reading @!axes)

;; ### 中间轴翻转
;;
;; 看清体坐标系与空间坐标系的区别, 再检查数值积分的守恒量.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !rigid (atom (book/scene "2.9.1")))

(v/selector #'!rigid "2.9" "2.15")

^{::clerk/width :wide}
(v/equation @!rigid)

(v/controls #'!rigid)

^{::clerk/width :wide}
(v/plot #'!rigid)

(v/observation @!rigid)

(v/expression @!rigid)

(v/result @!rigid)

;; **数值检验 · 刚体不变量**
;;
;; 取主惯量 1, 1.6, 2.2. 按顺序返回转动动能、角动量平方和四元数模长平方.
^{::clerk/visibility {:code :show :result :show}}
(let [[axis d] (if (#{"rigid" "polhode"} (:key @!rigid))
                 (:params @!rigid) [2 0.055])
      init (assoc [d (* 0.5 d) (* 0.8 d) 1 0 0 0] (dec (int axis)) 3.0)
      final (nth (m/trajectory m/rigid-rate 0.005 init) 4400)]
  (mapv - (m/rigid-invariants final) (m/rigid-invariants init)))

(v/exercises @!rigid)

^{::clerk/no-cache true}
(v/reading-toggle #'!rigid)

^{::clerk/no-cache true}
(v/reading @!rigid)

;; ## 03   哈密顿力学
;;
;; 从位置与速度走向位置与共轭动量. 先找切点, 再比较相流.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !hamilton (atom (book/scene "3.1.1")))

(v/selector #'!hamilton "3" "3.5.1")

^{::clerk/width :wide}
(v/equation @!hamilton)

(v/controls #'!hamilton)

^{::clerk/width :wide}
(v/plot #'!hamilton)

(v/observation @!hamilton)

(v/expression @!hamilton)

(v/result @!hamilton)

(v/exercises @!hamilton)

^{::clerk/no-cache true}
(v/reading-toggle #'!hamilton)

^{::clerk/no-cache true}
(v/reading @!hamilton)

;; ### 截面与轨迹分离
;;
;; 先固定抽样条件, 再改变能量. 观察规则曲线如何变成散点.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !section (atom (book/scene "3.6.3")))

(v/selector #'!section "3.6" "3.8")

^{::clerk/width :wide}
(v/equation @!section)

(v/controls #'!section)

^{::clerk/width :wide}
(v/plot #'!section)

(v/observation @!section)

(v/expression @!section)

(v/result @!section)

;; **过零插值 · Hénon-Heiles**
;;
;; 仅在 x 由负转正时记录 y 和它的共轭动量. 这里取一条轨道的前五次穿越.
^{::clerk/visibility {:code :show :result :show}}
(let [energy (if (= "henon" (:key @!section)) (first (:params @!section)) 0.126)
      seed [0.0 0.0 (Math/sqrt (* 2.0 energy)) 0.0]]
  (->> (m/trajectory m/henon-rate 0.01 seed)
       (take 6000) m/section (take 5) vec))

(v/exercises @!section)

^{::clerk/no-cache true}
(v/reading-toggle #'!section)

^{::clerk/no-cache true}
(v/reading @!section)

;; ### 标准映射
;;
;; 先改变冲量强度 K, 再检查能否逆序还原起点.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !mapping (atom (book/scene "3.9")))

(v/selector #'!mapping "3.9" "3.11")

^{::clerk/width :wide}
(v/equation @!mapping)

(v/controls #'!mapping)

^{::clerk/width :wide}
(v/plot #'!mapping)

(v/observation @!mapping)

(v/expression @!mapping)

(v/result @!mapping)

;; **可逆性检验 · 一次正映射和一次逆映射**
^{::clerk/visibility {:code :show :result :show}}
(let [k (if (= "map" (:key @!mapping)) (first (:params @!mapping)) 1.1)
      x [0.37 -0.6] y (m/standard-map k x)]
  {:K k :start x :forward y :back (m/inverse-map k y)})

(v/exercises @!mapping)

^{::clerk/no-cache true}
(v/reading-toggle #'!mapping)

^{::clerk/no-cache true}
(v/reading @!mapping)

;; ## 04   相空间结构
;;
;; 同一个双曲不动点, 两个时间方向. 沿稳定和不稳定流形分别延拓.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !chaos (atom (book/scene "4.3")))

(v/selector #'!chaos "4" "4.3.1")

^{::clerk/width :wide}
(v/equation @!chaos)

(v/controls #'!chaos)

^{::clerk/width :wide}
(v/plot #'!chaos)

(v/observation @!chaos)

(v/expression @!chaos)

(v/result @!chaos)

(v/exercises @!chaos)

^{::clerk/no-cache true}
(v/reading-toggle #'!chaos)

^{::clerk/no-cache true}
(v/reading @!chaos)

;; ### 准周期与共振岛
;;
;; 把频率比换成简单的有理数, 与无理数的近似值比较.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !islands (atom (book/scene "4.5")))

(v/selector #'!islands "4.4" "4.6.2")

^{::clerk/width :wide}
(v/equation @!islands)

(v/controls #'!islands)

^{::clerk/width :wide}
(v/plot #'!islands)

(v/observation @!islands)

(v/expression @!islands)

(v/result @!islands)

(v/exercises @!islands)

^{::clerk/no-cache true}
(v/reading-toggle #'!islands)

^{::clerk/no-cache true}
(v/reading @!islands)

;; ## 05   正则变换
;;
;; 把正方形剪切成平行四边形, 检查面积与边长的变化.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !canonical (atom (book/scene "5.2.2")))

(v/selector #'!canonical "5" "5.5")

^{::clerk/width :wide}
(v/equation @!canonical)

(v/controls #'!canonical)

^{::clerk/width :wide}
(v/plot #'!canonical)

(v/observation @!canonical)

(v/expression @!canonical)

(v/result @!canonical)

;; **有向面积 · 两根基向量的行列式**
^{::clerk/visibility {:code :show :result :show}}
(let [[a b] (if (= "canonical" (:key @!canonical))
              (:params @!canonical) [1.38 0.55])
      [q1 p1] (m/symplectic-grid a b [1.0 0.0])
      [q2 p2] (m/symplectic-grid a b [0.0 1.0])]
  (- (* q1 p2) (* q2 p1)))

(v/exercises @!canonical)

^{::clerk/no-cache true}
(v/reading-toggle #'!canonical)

^{::clerk/no-cache true}
(v/reading @!canonical)

;; ### 生成函数与正则演化
;;
;; 对比一步演化和分裂演化. 检验先推进再退回的结果.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !evolution (atom (book/scene "5.11")))

(v/selector #'!evolution "5.6" "5.12")

^{::clerk/width :wide}
(v/equation @!evolution)

(v/controls #'!evolution)

^{::clerk/width :wide}
(v/plot #'!evolution)

(v/observation @!evolution)

(v/expression @!evolution)

(v/result @!evolution)

;; **时间反演 · 对称分裂**
^{::clerk/visibility {:code :show :result :show}}
(let [[h q] (if (= "split" (:key @!evolution))
              (:params @!evolution) [0.7 1.0])
      initial [q 0.0]
      forward (m/verlet h initial)]
  {:before initial :after forward :back (m/verlet (- h) forward)})

(v/exercises @!evolution)

^{::clerk/no-cache true}
(v/reading-toggle #'!evolution)

^{::clerk/no-cache true}
(v/reading @!evolution)

;; ## 06   正则微扰理论
;;
;; 两种接近的频率叠加, 快振荡上会出现缓慢变化的包络.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !perturb (atom (book/scene "6.3")))

(v/selector #'!perturb "6" "6.3.1")

^{::clerk/width :wide}
(v/equation @!perturb)

(v/controls #'!perturb)

^{::clerk/width :wide}
(v/plot #'!perturb)

(v/observation @!perturb)

(v/expression @!perturb)

(v/result @!perturb)

(v/exercises @!perturb)

^{::clerk/no-cache true}
(v/reading-toggle #'!perturb)

^{::clerk/no-cache true}
(v/reading @!perturb)

;; ### 共振与动态稳定性
;;
;; 比较快振动的真实方程与平均有效势给出的稳定条件.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !resonance (atom (book/scene "6.4.5")))

(v/selector #'!resonance "6.4" "6.5")

^{::clerk/width :wide}
(v/equation @!resonance)

(v/controls #'!resonance)

^{::clerk/width :wide}
(v/plot #'!resonance)

(v/observation @!resonance)

(v/expression @!resonance)

(v/result @!resonance)

(v/exercises @!resonance)

^{::clerk/no-cache true}
(v/reading-toggle #'!resonance)

^{::clerk/no-cache true}
(v/reading @!resonance)

;; ## 附录   函数、记号与程序
;;
;; 同样的两个函数, 先复合与逐点相乘给出不同结果.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !notation (atom (book/scene "8")))

(v/selector #'!notation "7" "9")

^{::clerk/width :wide}
(v/equation @!notation)

(v/controls #'!notation)

^{::clerk/width :wide}
(v/plot #'!notation)

(v/observation @!notation)

(v/expression @!notation)

(v/result @!notation)

(v/exercises @!notation)

^{::clerk/no-cache true}
(v/reading-toggle #'!notation)

^{::clerk/no-cache true}
(v/reading @!notation)

;; ## 第二版   补充实验
;;
;; 从限制性三体问题开始, 可切换到自旋、四元数、非线性截面和微扰等专题.

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !extra (atom (book/scene "S1")))

(v/selector #'!extra "S1" "S10")

^{::clerk/width :wide}
(v/equation @!extra)

(v/controls #'!extra)

^{::clerk/width :wide}
(v/plot #'!extra)

(v/observation @!extra)

(v/expression @!extra)

(v/result @!extra)

(v/exercises @!extra)
