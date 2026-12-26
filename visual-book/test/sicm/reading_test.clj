(ns sicm.reading-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [nextjournal.clerk.viewer :as viewer]
            [sicm.reading :as reading]))

(deftest local-opt-in
  (with-redefs [reading/!enabled (atom false)
                io/resource (fn [& _] (throw (ex-info "不应查找本地译稿" {})))]
    (is (false? (reading/available?)))
    (is (nil? (reading/section "1.1")))))

(deftest section-boundaries
  (let [source (java.io.File/createTempFile "sicm-reading-" ".org")
        lookup io/resource]
    (try
      (spit source (str "* 前言\n* 第一章\n** 1.1 轨迹\n内联 \\(x\\) 和独立公式 \\[x^2\\]\n"
                        "#+BEGIN_SRC scheme\n<script>not-a-program</script>\n#+END_SRC\n"
                        "[[file:sicm_images/Figure_1_02.png]]\n** 1.2 下一节\n独立段落")
            :encoding "UTF-8")
      (with-redefs [reading/!enabled (atom true)
                    io/resource (fn [s & more]
                                  (cond (= s "book/sicm.org") (.toURL (.toURI source))
                                        (str/starts-with? s "book/") nil
                                        :else (apply lookup s more)))]
        (let [section (reading/section "1.1")
              nodes (tree-seq coll? seq (:nextjournal/value section))
              tex (filter #(and (map? %) (= 'nextjournal.clerk.viewer/katex-viewer
                                             (:nextjournal/viewer %))) nodes)]
          (is (= :details (first (:nextjournal/value section))))
          (is (= ["x" "x^2"] (map :nextjournal/value tex)))
          (is (true? (get-in (first tex) [:nextjournal/render-opts :inline?])))
          (is (some #{[:code "<script>not-a-program</script>"]} nodes))
          (is (not-any? #{:script :iframe "独立段落"} nodes))
          (is (some #{"图 1.2 · 本地图片缺失"} nodes))
          (is (nil? (reading/section "S1")))
          (is (some? (viewer/present section)))))
      (finally (.delete source)))))

