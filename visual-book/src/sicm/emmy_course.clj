(ns sicm.emmy-course
  "Emmy 教学目录和 Clerk 路由. 课程与力学读本共用一个 JVM."
  (:require [nextjournal.clerk :as clerk]
            [clojure.java.io :as io]))

(def lessons
  [["e01" "数与符号" "同一段代码如何同时计算分数和多项式?" "e/+  ·  e//  ·  simplify"]
   ["e02" "函数也能参加运算" "先弄清楚两个函数相乘和复合各表示什么." "comp  ·  e/*  ·  literal-function"]
   ["e03" "向量、对偶与矩阵" "从力做功出发, 看乘法的结果由什么决定." "up  ·  down  ·  matrix-by-rows"]
   ["e04" "把导数当作函数" "从一条切线走到复合函数和二阶导数." "D  ·  自动微分  ·  差分"]
   ["e05" "多元微分与方向" "如何从一个点的导数预测沿任意方向的变化?" "partial  ·  D-as-matrix"]
   ["e06" "用级数逼近函数" "逐项取出系数, 看有限多项式在哪里可靠." "taylor-series  ·  series:sum"]
   ["e07" "数值积分" "用面积、原函数和步长三种办法核对一个积分." "definite-integral  ·  求积误差"]
   ["e08" "坐标变换" "极坐标下的速度为什么多了一个半径因子?" "D  ·  坐标映射  ·  线元"]
   ["e09" "从路径到运动方程" "把路径装进拉格朗日量, 用方程残差检验它." "Gamma  ·  Lagrange-equations"]
   ["e10" "相空间与守恒量" "给出一份能量函数, 直接算出它生成的运动." "Poisson-bracket  ·  Hamiltonian"]
   ["e11" "从微分方程到轨道" "给定同一初态, 比较数值轨迹、精确解与能量漂移." "state-advancer  ·  辛积分"]
   ["e12" "单摆的非线性" "把符号推导、数值求解和独立周期检验连成一次实验." "综合实验  ·  连接 SICM"]])

(def home "notebooks/emmy_index.clj")
(def url "/notebooks/emmy_index")
(defn path [id] (str "notebooks/emmy_course/" id ".clj"))
(defn href [id] (str "/notebooks/emmy_course/" id))
(def paths (into [home] (map (comp path first) lessons)))

(defn link []
  (clerk/html [:a {:href url :style {:font-weight 600 :color "#098474"}}
               "先学 Emmy   →   12 课交互教程"]))

(defn style []
  [:style (slurp (io/resource "emmy/course.css") :encoding "UTF-8")])

(defn header [n]
  (let [[id title _ api] (nth lessons (dec n))]
    (clerk/html
     [:div.em-course (style)
      [:div.em-line [:a {:href url} "←  Emmy 课程"] [:span (str n " / " (count lessons))]
       [:a {:href "/notebooks/sicm_book"} "SICM 读本 ↗"]]
      [:div.em-tag api]])))

(defn footer [n]
  (let [item (fn [i arrow] (when-let [[id t] (get lessons i)]
                             [:a {:href (href id)} (str arrow t)]))]
    (clerk/html
     [:nav.em-course.em-line
      (or (item (- n 2) "←  ") [:a {:href url} "←  课程目录"])
      (or (item n "下一课  ·  ") [:a {:href "/notebooks/sicm_book"} "进入 SICM 读本 →"])])))

(defn contents []
  (clerk/html
   [:div.em-course (style)
    [:nav.em-line [:a {:href (href "e01")} "从第 1 课开始  →"]
     [:a {:href "/notebooks/sicm_book"} "SICM 读本 ↗"]]
    (into [:div.em-syllabus]
          (for [[i group] (map-indexed vector (partition 3 lessons))]
            (into [:section [:h3 (nth ["表达式与数据" "微分与局部近似" "积分与力学" "动力系统"] i)]]
                  (for [[id title lead api] group]
                    [:a.em-topic {:href (href id)}
                     [:span.em-no (subs id 1)]
                     [:div [:strong title] [:p lead] [:small api]]
                     [:span.em-arrow "→"]]))))]))
