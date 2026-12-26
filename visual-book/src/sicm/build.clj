(ns sicm.build
  "只将公开的导读、独立算式和数值实验构建为单文件 HTML."
  (:require [clojure.data.json :as json]
            [clojure.java.io :as io]
            [clojure.string :as str]))

(defn- read-text
  "统一读取 UTF-8 资源."
  [name] (str/trimr (slurp (io/resource name) :encoding "UTF-8")))

(defn public-page
  "把数据和脚本嵌入模板, 禁止扫描用户目录."
  []
  (let [data (into (sorted-map) (for [k ["guide" "models" "cells" "exercises"]]
                                  [k (read-text (str k ".txt"))]))
        payload (-> (json/write-str data :escape-unicode false :escape-slash false)
                    (str/replace "<" "\\u003c"))
        script (-> (str/join "\n;\n" (map #(read-text (str "web/" % ".js"))
                                          ["physics" "plate" "space" "phase" "content" "cells" "app" "navigation"]))
                   (str/replace "</script" "<\\/script"))]
    (-> (read-text "web/layout.html")
        (str/replace "/*STYLE*/" (read-text "web/book.css"))
        (str/replace "__DATA__" payload)
        (str/replace "/*APP*/" script))))

(defn -main
  "默认生成 index.html, 接受一个可选输出路径."
  [& [path]]
  (spit (or path "index.html") (str (public-page) "\n") :encoding "UTF-8"))
