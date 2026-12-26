(ns sicm.viewer
  "可独立求值的 Clerk 小单元. 只共享绘图函数, 操作状态归各实验所有."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [nextjournal.clerk :as clerk]
            [sicm.book :as book]
            [sicm.reading :as reading]))

(defn- resource-text [name]
  (slurp (io/resource name) :encoding "UTF-8"))

(defn- fields [spec]
  (let [parts (str/split spec #" ")]
    (into [(str/join " " (drop-last 4 parts))] (map parse-double (take-last 4 parts)))))

(defn- model-data [row]
  (let [[header _ a b alt c] (str/split row #"\|")
        [key title] (str/split header #" " 2)
        controls (mapv fields (remove nil? [a b c]))
        compare-values (mapv parse-double (str/split alt #" "))]
    [key {:title title :fields controls
          :defaults (book/parameters key)
          :contrast (into compare-values (drop (count compare-values) (book/parameters key)))}]))

(def models (into {} (map model-data (str/split-lines (resource-text "models.txt")))))
(def equations (edn/read-string (resource-text "equations.edn")))
(def topics (into {} (map (juxt :id identity) book/topics)))
(def hints (group-by second (map #(str/split % #"\|" 4)
                                (str/split-lines (resource-text "exercises.txt")))))

(defn interval
  "按书中实际顺序取闭区间. 节号不能按小数或字符串排序."
  [from to]
  (let [ids (mapv :id book/topics) a (.indexOf ids from) b (.indexOf ids to)]
    (when-not (<= 0 a b)
      (throw (ex-info "章节区间无效" {:from from :to to})))
    (subvec ids a (inc b))))

(defn- render [form data]
  (clerk/with-viewer {:transform-fn clerk/mark-presented :render-fn form} data))

(defn- bound-view
  "SCI 直接解引用 Clerk 同步的 atom. 每个 viewer 只依赖传入的 Var."
  [state-var form value]
  (render (list 'fn '[data] (list form (symbol state-var) 'data)) value))

(defn- client []
  (str "(() => { 'use strict';\n"
       (str/join "\n;\n"
                 (for [name ["physics" "plate" "space" "phase" "clerk-plot"]]
                   (resource-text (str "web/" name ".js"))))
       "\nwindow.sicmMountPlot = mountPlot;\n})();"))

(defn setup
  "在笔记开头执行一次. 注入的内容仅为仓库自带的数值和绘图代码."
  []
  (let [js (client)]
    (render
     '(fn [{:keys [source revision css links]}]
        [:div.sicm-index
         {:ref (fn [node]
                 (when (and node (not= revision (aget js/window "sicmPlotVersion")))
                   (let [script (.createElement js/document "script")]
                     (set! (.-textContent script) source)
                     (.appendChild node script)
                     (.remove script)
                     (aset js/window "sicmPlotVersion" revision))))}
         [:style css]
         (into [:nav {:aria-label "跳转到实验组"}]
               (for [[id label] links]
                 [:button {:type "button"
                           :on-click (fn [_]
                                       (when-let [el (.getElementById js/document id)]
                                         (.scrollIntoView el (clj->js {:block "start"}))))}
                  label]))])
     {:source js :revision (hash js) :css (resource-text "web/clerk.css")
      :links [["sicm-scene" "导读"] ["sicm-action" "1 作用量"] ["sicm-axes" "2 刚体"]
              ["sicm-hamilton" "3 相流"] ["sicm-chaos" "4 混沌"]
              ["sicm-canonical" "5 正则变换"] ["sicm-perturb" "6 微扰"]
              ["sicm-notation" "附录"] ["sicm-extra" "第二版"]]})))

(defn- cell-name [v]
  (str "sicm-" (str/replace-first (name (:name (meta v))) #"^!" "")))

(defn selector
  "本组的节号与问题. 只在换节时重置本组参数."
  ([state-var] (selector state-var "0" "S10"))
  ([state-var from to]
   (bound-view
    state-var
    '(fn [state {:keys [anchor choices]}]
       (let [{:keys [id]} @state
             i (first (keep-indexed (fn [i row] (when (= id (:id row)) i)) choices))
             change (fn [k]
                      (when-let [entry (get choices k)]
                        (reset! state (select-keys entry [:id :key :params]))))]
         [:div.sicm-select {:id anchor}
          [:div.sicm-picker
           (into [:select {:aria-label "切换本组小节" :value (str i)
                           :on-change (fn [e] (change (js/parseInt (.. e -target -value) 10)))}]
                 (map-indexed (fn [n row] [:option {:value (str n)} (:label row)]) choices))
           [:button {:disabled (or (nil? i) (zero? i)) :aria-label "上一节"
                     :on-click (fn [_] (change (dec i)))} "←"]
           [:button {:disabled (or (nil? i) (= (inc i) (count choices))) :aria-label "下一节"
                     :on-click (fn [_] (change (inc i)))} "→"]]
          [:div.sicm-question (get-in choices [i :question])]]))
    {:anchor (cell-name state-var)
     :choices (mapv (fn [id]
                      (let [{:keys [title key question]} (topics id)]
                        (assoc (book/scene id) :label (str id "　" title "   /   " (:title (models key)))
                               :question question)))
                    (interval from to))})))

(defn equation
  "单独的 KaTeX 公式输出."
  [{:keys [key]}]
  (clerk/tex (get-in equations [key :tex])))

(defn controls
  "参数单元. 拖动时直接更新本组图像, 稍停后只同步一组数值到 JVM."
  [state-var]
  (bound-view
   state-var
   '(fn [state {:keys [specs anchor]}]
      (let [{:keys [key params id]} @state
            {:keys [fields defaults contrast]} (get specs key)
            cancel (fn []
                     (when-let [host (.getElementById js/document (str anchor "-controls"))]
                       (js/clearTimeout (aget host "sicmTimer"))))
            commit (fn [values] (cancel) (swap! state assoc :params values))]
        [:div.sicm-knobs {:id (str anchor "-controls") :data-sicm-controls anchor}
         (into [:div.sicm-sliders]
               (map-indexed
                (fn [n [label lo hi step]]
                  [:label
                   [:span label [:output (str (nth params n))]]
                   [:input
                    {:type "range" :aria-label label :min lo :max hi :step step
                     :default-value (nth params n)
                     :ref (fn [node]
                            (when node
                              (set! (.-value node) (str (nth params n)))
                              (set! (.-textContent (.querySelector (.-parentNode node) "output"))
                                    (str (nth params n)))) nil)
                     :on-input
                     (fn [event]
                       (let [target (.-target event)
                             panel (.closest target ".sicm-knobs")
                             sliders (.querySelectorAll panel "input")
                             next (mapv (fn [i] (js/parseFloat (.-value (aget sliders i))))
                                        (range (.-length sliders)))
                             graph (.getElementById js/document (str anchor "-plot"))]
                         (set! (.-textContent (.querySelector (.-parentNode target) "output"))
                               (.-value target))
                         (when graph ((aget js/window "sicmMountPlot") graph key (clj->js next)))
                         (cancel)
                         (aset panel "sicmTimer"
                               (js/setTimeout
                                (fn [] (when (= id (:id @state)) (commit next))) 110))))}]])
                fields))
         [:div.sicm-actions
          [:button {:type "button" :on-click (fn [_] (commit defaults))} "恢复初值"]
          [:button {:type "button" :on-click (fn [_] (commit contrast))} "用对照参数"]]]))
   {:specs models :anchor (cell-name state-var)}))

(defn plot
  "一张图一个 DOM 宿主. 不在时间轴播放时反复触发服务器求值."
  [state-var]
  (bound-view
   state-var
   '(fn [state anchor]
      (let [{:keys [key params]} @state]
        [:div {:id (str anchor "-plot")
               :ref (fn [host]
                      (when host
                        (let [mount (fn []
                                      (when (.-isConnected host)
                                        ((aget js/window "sicmMountPlot") host key (clj->js params))))]
                          (if (aget js/window "sicmMountPlot")
                            (mount)
                            (js/requestAnimationFrame mount))))
                      nil)}]))
   (cell-name state-var)))

(defn observation
  "让学生先看现象, 再阅读下面的算式."
  [{:keys [id key]}]
  (clerk/html
   [:div.sicm-notes
    [:div (get-in topics [id :note])]
    [:div [:b "试一试　"] (get-in equations [key :observe])]]))

(defn expression
  "展示可在 Clojure REPL 直接执行的算式, 与数值单元使用同一条表达式."
  [{:keys [params key]}]
  (let [code (:source (book/cells key))
        bindings (concat (map #(str %1 " " (double %2)) ["a" "b" "c"] params)
                         (when (str/includes? code "pi") ["pi Math/PI"])
                         (when (str/includes? code "rad") ["rad (/ Math/PI 180.0)"])
                         (when (str/includes? code "(sq ") ["sq (fn [x] (* x x))"]))]
    (clerk/code (str "(let [" (str/join "  " bindings) "]\n  " code ")"))))

(defn- fmt [n] (String/format java.util.Locale/ROOT "%.7g" (to-array [(double n)])))

(defn result
  "独立的 JVM 求值结果, 同时展示本节的另一组参数."
  [{:keys [key] :as scene}]
  (let [{:keys [title value]} (book/evaluate scene)
        other (:value (book/evaluate (assoc scene :params (:contrast (models key)))))]
    (clerk/html
     [:div.sicm-eval {:data-sicm-result key}
      [:span.sicm-jvm "JVM"]
      [:span title]
      [:strong (fmt value)]
      [:span.sicm-alt (str "对照 " (fmt other))]])))

(defn exercises
  "每题独立折叠, 只显示本节题号."
  [{:keys [id]}]
  (clerk/html
   (into [:div.sicm-hints]
         (for [[num _ title hint] (hints id)]
           [:details [:summary (str "练习 " num "　" title)] [:p hint]]))))

(defn reading-toggle
  "仅在本机开启译稿时显示. 不把全本资料传给浏览器."
  [state-var]
  (if-not (reading/available?)
    (clerk/fragment)
    (bound-view
     state-var
     '(fn [state _]
        (let [{:keys [id read?]} @state]
          (when-not (.startsWith id "S")
            [:button.sicm-read {:type "button" :aria-expanded (boolean read?)
                                :on-click (fn [_] (swap! state update :read? not))}
             (str (if read? "收起译文" "阅读本节译文") "  ·  " id)])))
     {})))

(defn reading
  "显式打开后才从本地载入本节. 不让阅读位置影响实验运算."
  [{:keys [read? id]}]
  (if-let [doc (when read? (reading/section id))]
    (assoc-in doc [:nextjournal/value 1 :open] true)
    (clerk/fragment)))
