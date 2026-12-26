(ns sicm.emmy-view
  "单元级 Viewer. 浏览器只传数值参数, Emmy 计算和 TeX 转换都在 JVM 进行."
  (:require [nextjournal.clerk :as clerk]
            [clojure.string :as str]
            [emmy.env :as e]))

(defn- show [form data]
  (clerk/with-viewer {:transform-fn clerk/mark-presented :render-fn form} data))

(defn controls
  "每行依次为标签、下限、上限、步长、初值及对照值."
  [v rows]
  (show (list 'fn '[rows]
              (list
               '(fn [state rows]
                  (let [xs @state
                        preset (fn [k] (reset! state (mapv #(nth % k) rows)))]
                    [:section.em-course.em-controls
                     [:header [:strong "实验参数"]
                      [:div.em-actions
                       [:button {:type "button" :on-click (fn [_] (preset 5))} "对照"]
                       [:button {:type "button" :on-click (fn [_] (preset 4))} "复位"]]]
                     (into [:div]
                           (map-indexed
                            (fn [i [label lo hi step]]
                              [:label.em-range [:span label]
                               [:input {:type "range" :min lo :max hi :step step :value (nth xs i)
                                        :aria-label label
                                        :on-change (fn [event]
                                                     (let [x (js/parseFloat (.. event -target -value))]
                                                       (swap! state assoc i x)))}]
                               [:output (str (nth xs i))]])
                            rows))]))
               (symbol v) 'rows))
        rows))

(defn- display [x]
  (cond
    (float? x) (let [s (String/format java.util.Locale/ROOT "%.8g" (object-array [(double x)]))
                     [mant power] (str/split s #"e")]
                 (str (-> mant (str/replace #"(\.\d*?)0+$" "$1") (str/replace #"\.$" ""))
                      (when power (str "\\times 10^{" (parse-long power) "}"))))
    :else (e/->TeX x)))

(defn math [labels xs]
  (assert (= (count labels) (count xs)))
  (clerk/tex
   (str "\\begin{aligned}"
        (str/join "\\\\[3pt]" (map #(str %1 "&=" (display %2)) labels xs))
        "\\end{aligned}")))

(defn inspect [f params results]
  (clerk/html
   [:div.em-course
    [:details [:summary "在 REPL 复算 · 查看原始表达式"]
     [:pre (pr-str (apply list f params))]
     [:pre (str/join "\n" (map #(pr-str (e/freeze %)) results))]]]))

(defn quiz [q answers correct why]
  (show
   '(fn [{:keys [q answers correct why]}]
      (reagent.core/with-let [pick (reagent.core/atom nil)]
        [:div.em-course.em-quiz
         [:strong q]
         (into [:div.em-actions]
               (map-indexed (fn [i a]
                              [:button {:type "button" :aria-pressed (= i @pick)
                                        :on-click (fn [_] (reset! pick i))} a])
                            answers))
         (when (some? @pick)
           (if (= correct @pick)
             [:p.em-ok {:role "status"} (str "答对了. " why)]
             [:p.em-retry {:role "status"} "再试一次. 改变上面的参数, 看哪一项始终成立."]))]))
   {:q q :answers answers :correct correct :why why}))

(defn sample
  "在闭区间取含端点的 n+1 个样本."
  ([f lo hi] (sample f lo hi 100))
  ([f lo hi n]
   (mapv (fn [i] (let [x (+ lo (* (- hi lo) (/ i (double n))))]
                   [x (double (f x))])) (range (inc n)))))

(defn plot
  "折线、相图和向量共用同一个坐标系. 等比例选项保留几何形状."
  ([title axes lines] (plot title axes lines false))
  ([title [xname yname] lines equal?]
   (let [lines (mapv (fn [[label pts]] [label (mapv #(mapv double %) pts)]) lines)
         points (mapcat second lines)
         _ (assert (and (seq points) (every? #(Double/isFinite (double %)) (mapcat identity points))))
         bounds (fn [f] (let [vs (map f points) a (apply min vs) b (apply max vs)
                              margin (if (= a b) 1.0 (* 0.08 (- b a)))]
                          [(- a margin) (+ b margin)]))
         [x0 x1] (bounds first) [y0 y1] (bounds second)
         scale (max (/ (- x1 x0) 520) (/ (- y1 y0) 222))
         dx (if equal? (* scale 520) (- x1 x0))
         dy (if equal? (* scale 222) (- y1 y0))]
     (show
      '(fn [{:keys [title lines xname yname x0 y0 dx dy]}]
         (reagent.core/with-let [cursor (reagent.core/atom nil)]
           (let [x (fn [u] (+ 58 (* 520 (/ (- u x0) dx))))
                 y (fn [u] (- 243 (* 222 (/ (- u y0) dy))))
                 fmt (fn [u] (str (js/parseFloat (.toPrecision u 4))))
                 colors ["#07968c" "#e57c3c" "#7985db" "#be5083"]
                 hover (fn [event]
                         (let [r (.getBoundingClientRect (.-currentTarget event))
                               u (* 600 (/ (- (.-clientX event) (.-left r)) (.-width r)))
                               v (* 284 (/ (- (.-clientY event) (.-top r)) (.-height r)))
                               sq (fn [a] (* a a))]
                           (reset! cursor
                                   (apply min-key
                                          (fn [[i a b]] (+ (sq (- u (x a))) (sq (- v (y b)))))
                                          (mapcat (fn [i [_ pts]] (map (fn [[a b]] [i a b]) pts))
                                                  (range) lines)))))]
             [:div.em-course.em-chart
              [:div.em-caption [:span title]
               (if-let [[i a b] @cursor]
                 [:span.em-code (str xname " " (fmt a) "  ·  " yname " " (fmt b))]
                 [:span.em-code (str yname " / " xname)])]
              [:svg {:viewBox "0 0 600 284" :role "img" :aria-label title
                     :on-pointer-move hover :on-pointer-down hover
                     :on-pointer-leave (fn [_] (reset! cursor nil))}
               (into [:g {:fill "currentColor" :font-size 12}]
                     (for [i (range 5)]
                       (let [a (+ x0 (* dx (/ i 4))) b (+ y0 (* dy (/ i 4)))]
                         [:g
                          [:path {:d (str "M" (x a) " 21V243 M58 " (y b) "H578")
                                  :stroke "currentColor" :opacity 0.12}]
                          [:text {:x (x a) :y 264 :text-anchor "middle"} (fmt a)]
                          [:text {:x 50 :y (+ 4 (y b)) :text-anchor "end"} (fmt b)]])))
               (when (<= x0 0 (+ x0 dx))
                 [:line {:x1 (x 0) :x2 (x 0) :y1 21 :y2 243 :stroke "currentColor" :opacity 0.35}])
               (when (<= y0 0 (+ y0 dy))
                 [:line {:y1 (y 0) :y2 (y 0) :x1 58 :x2 578 :stroke "currentColor" :opacity 0.35}])
               (into [:g {:fill "none" :stroke-width 2.6 :stroke-linejoin "round" :stroke-linecap "round"}]
                     (map-indexed
                      (fn [i [_ pts]]
                        [:g {:stroke (nth colors i)}
                         [:polyline {:points (apply str (map (fn [[a b]] (str (x a) "," (y b) " ")) pts))}]
                         (when (<= (count pts) 18)
                           (into [:g] (map (fn [[a b]] [:circle {:cx (x a) :cy (y b) :r 2.4
                                                                  :fill (nth colors i)}]) pts)))])
                      lines))
               (when-let [[i a b] @cursor]
                 [:circle {:cx (x a) :cy (y b) :r 5 :fill (nth colors i) :stroke "white" :stroke-width 2}])]
              (into [:div.em-key]
                    (map-indexed (fn [i [label _]]
                                   [:span [:i {:style {:border-color (nth colors i)}}] label]) lines))])))
      {:title title :xname xname :yname yname :lines lines
       :x0 (* 0.5 (- (+ x0 x1) dx)) :y0 (* 0.5 (- (+ y0 y1) dy)) :dx dx :dy dy}))))
