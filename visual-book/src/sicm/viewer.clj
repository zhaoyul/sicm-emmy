(ns sicm.viewer
  "Clerk 同步桥. 只在页面和 Clojure 之间交换节号、模型名与有限数值."
  (:require [nextjournal.clerk :as clerk]
            [sicm.build :as build]))

(defn viewer
  "使用稳定的 srcDoc. 改参数不会重载画布, 组件卸载时注销监听."
  [state-var]
  {:transform-fn
   (fn [wrapped]
     (-> wrapped
         (assoc :nextjournal/value (build/public-page) :nextjournal/width :full)
         clerk/mark-presented))
   :render-fn
   (list 'fn '[page]
         (list
          '(fn [state html]
             (let [scene @state
                   dispose (atom nil)
                   apply! (fn [frame]
                            (.postMessage (.-contentWindow frame)
                                          (clj->js {:type "sicm.apply" :id (:id scene)
                                                    :values (:params scene)}) "*"))]
               [:iframe
                {:title "SICM 可视化实验"
                 :style {:width "100%" :height "86vh" :min-height "640px" :border "0"}
                 :sandbox "allow-scripts allow-downloads allow-modals"
                 :srcDoc html
                 :on-load (fn [event] (apply! (.-target event)))
                 :ref
                 (fn [frame]
                   (when-let [remove! @dispose] (remove!) (reset! dispose nil))
                   (when frame
                     (let [listen (fn [e]
                                    (when (and (= (.-source e) (.-contentWindow frame))
                                               (= "sicm.scene" (some-> e .-data .-type)))
                                      (let [d (.-data e)
                                            args (js->clj (.-params d))
                                            next {:id (.-id d) :key (.-key d) :params args}]
                                        (when (and (string? (:id next)) (string? (:key next))
                                                   (vector? args) (<= 2 (count args) 3)
                                                   (every? js/Number.isFinite args)
                                                   (not= next @state))
                                          (reset! state next)))))]
                       (.addEventListener js/window "message" listen)
                       (reset! dispose (fn [] (.removeEventListener js/window "message" listen)))
                       (apply! frame))))}]))
          (symbol state-var) 'page))})
