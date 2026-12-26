^{:nextjournal.clerk/visibility {:code :hide :result :show}}
(ns emmy-index
  (:require [emmy.env :as e]
            [nextjournal.clerk :as clerk]
            [sicm.emmy-course :as course]
            [sicm.emmy-view :as v]))

;; # 用 Clojure 学 Emmy
;;
;; 让一个函数既能对符号求导, 又能用数字画图. 12 课从精确运算开始, 最后检验单摆的周期. 熟悉微积分可以直接从第 4 课开始.

(clerk/html [:div.em-course (course/style)])

;; ## 先试一次微分
;;
;; 改变频率 k. 在正弦曲线的最高点, 导数恰好穿过零. 注意频率改变后导数的峰值.

^{::clerk/visibility {:code :show :result :hide}}
(defn wave [k]
  (fn [t] (e/sin (e/* k t))))

^{::clerk/sync true ::clerk/visibility {:code :hide :result :hide}}
(defonce !frequency (atom [2]))

(v/controls #'!frequency [["频率 k" 1 5 1 2 4]])

^{::clerk/visibility {:code :show :result :show}}
(let [f (wave (first @!frequency))]
  (clerk/tex (e/->TeX (e/simplify ((e/D f) 't)))))

(let [f (wave (first @!frequency))]
  (v/plot "函数及其导数" ["t" "y"]
          [["位置 f" (v/sample f 0 (* 2 Math/PI) 180)]
           ["斜率 Df" (v/sample (e/D f) 0 (* 2 Math/PI) 180)]]))

;; ## 课程目录
;;
;; 每课可单独打开. 在图上移动指针或轻触, 读取最近的样本. 每组参数都有自己的对照和复位按钮.

(course/contents)

;; ## 在 REPL 继续
;;
;; 连接启动时显示的 nREPL 端口. 在独立命名空间中执行下面的代码, 再换一个函数试试.

(clerk/code "(require '[emmy.env :as e])\n(defn f [x] (e/sin (e/* 2 x)))\n((e/D f) 0)\n(e/freeze (e/simplify ((e/D f) 'x)))")
