(ns sicm.book
  "导读、算式与本地单页, 与离线界面共用同一份数据."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [sicm.models :as m]))

(defn- records
  "以竖线读取无外部依赖的课程表."
  [file]
  (mapv #(str/split % #"\|") (str/split-lines (slurp (io/resource file)))))

(def topics
  (mapv (fn [[header key question note]]
          (let [[id title] (str/split header #" " 2)]
            {:id id :title title :key key :question question :note note}))
        (records "guide.txt")))

(def cells
  (into {} (for [[key title source] (records "cells.txt")]
             [key {:title title :source source :expr (edn/read-string source)}])))

(def parameters
  (into {} (for [[header _ a b _ c] (records "models.txt")]
             [(first (str/split header #" "))
              (mapv (fn [line] (Double/parseDouble (last (str/split line #" "))))
                    (remove nil? [a b c]))])))

(def ^:private ops
  {'+ + '- - '* * '/ / 'sq m/sq 'Math/sin #(Math/sin %) 'Math/cos #(Math/cos %)
   'Math/exp #(Math/exp %) 'Math/sqrt #(Math/sqrt %) 'Math/abs #(Math/abs (double %))
   'Math/pow #(Math/pow %1 %2) 'Math/log #(Math/log %) 'Math/tan #(Math/tan %)})

(defn- arithmetic
  "仅解释白名单中的数字表达式. 不执行来自页面或译稿的代码."
  [env x]
  (cond (number? x) (double x)
        (contains? env x) (get env x)
        (and (list? x) (contains? ops (first x)))
        (apply (ops (first x)) (map #(arithmetic env %) (rest x)))
        :else (throw (ex-info "未知算式" {:expr x}))))

(defn scene
  "由译稿节号构造实验状态, 附带初始参数."
  [id]
  (let [topic (some #(when (= id (:id %)) %) topics)]
    (when-not topic (throw (ex-info "未登记的章节" {:id id})))
    (assoc (select-keys topic [:id :key]) :params (parameters (:key topic)))))

(defn evaluate
  "按给定实验的参数在 JVM 上重算当前卡片."
  [{:keys [key params]}]
  (let [{:keys [title source expr]} (cells key)
        env (merge {'pi Math/PI 'rad (/ Math/PI 180.0)} (zipmap '[a b c] params))]
    {:title title :code source :value (arithmetic env expr)}))
