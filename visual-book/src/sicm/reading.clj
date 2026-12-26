(ns sicm.reading
  "按需加载本机六章版 Org. 只处理已知排版标记, 任何源代码均作为文本."
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [nextjournal.clerk :as clerk])
  (:import [java.util Base64]))

(defonce !enabled (atom (Boolean/getBoolean "sicm.book.local")))

(defn- local-file
  "只读取显式开启的本机 classpath 文件, 不请求 URL."
  [path]
  (when @!enabled
    (when-let [url (io/resource (str "book/" path))]
      (when (= "file" (.getProtocol url))
        (let [f (io/file url)]
          (when (.isFile f) f))))))

(defn available?
  "检查本地阅读是否开启并且译稿存在."
  [] (boolean (local-file "sicm.org")))

(def ^:private supplements
  {"1.10.2" ["1_10"] "3.6.1" ["3_13" "3_14"] "3.7" ["3_24"]
   "5.3" ["5_02"] "6.4.1" ["6_11"]})

(defn- index-lines
  "按章首顺序及编号小节建立索引. 仅补入未链接的已知图号."
  [raw]
  (let [lines (-> raw
                  (str/replace "\r" "")
                  (str/replace #"(?is)#\+BEGIN_SRC latex[ \t]*\n(.*?)#\+END_SRC" "\n$1\n")
                  (str/replace #"(?m)^(.*\S.*?)#\+BEGIN_SRC scheme (.+?)#\+END_SRC(.*)$"
                               "$1\n#+BEGIN_SRC scheme\n$2\n#+END_SRC\n$3")
                  str/split-lines)]
    (loop [[s & more] lines, chapter -1, current nil, out {}]
      (if s
        (let [id (second (re-find #"^\*+\s+(\d+\.\d+(?:\.\d+)?)\s" s))]
          (cond
            id (recur more chapter id (assoc out id []))
            (str/starts-with? s "* ")
            (recur more (inc chapter) (str (inc chapter)) (assoc out (str (inc chapter)) []))
            current (recur more chapter current (update out current conj s))
            :else (recur more chapter current out)))
        (reduce (fn [m [id file]] (update m id conj (str "[[" file "]]")))
                out
                (for [[id nums] supplements, num nums
                      :let [file (str "sicm_images/Figure_" num ".png")]
                      :when (and (contains? out id) (not (str/includes? raw file)))]
                  [id file]))))))

(defonce ^:private !index (atom nil))

(defn- read-lines
  "只缓存原始文本索引. 图片仅在当前节请求时读取."
  [file id]
  (let [key [(.getAbsolutePath file) (.lastModified file) (.length file)]
        cache @!index
        lines (if (= key (:key cache))
                (:lines cache)
                (let [lines (index-lines (slurp file :encoding "UTF-8"))]
                  (reset! !index {:key key :lines lines}) lines))]
    (get lines id)))

(def ^:private math-pattern
  #"(?s)\\\[(.*?)\\\]|\\\((.*?)\\\)|\$\$(.*?)\$\$|\$([^$\n]+)\$|(\\begin\{(?:align\*|multline\*|pmatrix|bmatrix)\}.*?\\end\{(?:align\*|multline\*|pmatrix|bmatrix)\})")

(defn- typeset
  "复用 Clerk 自带的 KaTeX viewer. 对重复下限的线积分修正排版."
  [[_ display inline block dollar env]]
  (let [tex (-> (or display inline block dollar env)
                str/trim
                (str/replace "multline*" "aligned")
                (str/replace #"\\int_(\{(?:[^{}]|\{[^{}]*\})*\})_(?=\{)" "\\\\int^$1_"))]
    (if (or inline dollar)
      (clerk/tex {::clerk/render-opts {:inline? true}} tex)
      [:span {:style {:display "block" :overflow-x "auto" :margin "0.65em 0"}}
       (clerk/tex tex)])))

(defn- text-block
  "文字由 Hiccup 直接转义, 公式作为独立的 Clerk 值传入."
  [tag text]
  (let [m (re-matcher math-pattern text)]
    (loop [p 0, out [tag]]
      (if (.find m)
        (recur (.end m) (conj out (subs text p (.start m)) (typeset (re-groups m))))
        (conj out (subs text p))))))

(defn- figure
  "图片名仅接受数字形式的图号, 缺图时保留图注."
  [num caption]
  (let [file (local-file (str "sicm_images/Figure_" num ".png"))
        title (str "图 " (str/replace num #"_0?" "."))]
    [:figure {:style {:margin "1.25em 0"}}
     (if file
       [:img {:alt title :loading "lazy" :style {:margin "auto" :max-width "100%"}
              :src (str "data:image/png;base64,"
                        (.encodeToString (Base64/getEncoder)
                                         (java.nio.file.Files/readAllBytes (.toPath file))))}]
       [:span (str title " · 本地图片缺失")])
     (text-block :figcaption.text-sm.text-center (or caption title))]))

(defn- continuation?
  "普通段落在块标记或空行之前结束."
  [s]
  (not (or (str/blank? s) (re-find #"^(?:#\+|\*\*|\[fn:|\[\[|: )" (str/trim s)))))

(defn- blocks
  "按原顺序输出段落、公式、习题、引文、图和代码块."
  [lines]
  (loop [[line & more] lines, out [], caption nil, quote? false]
    (if-not line
      out
      (let [s (str/trim line)
            fig (second (re-find #"^\[\[(?:file:)?(?:\./)?sicm_images/Figure_(\d+_\d+)\.png\]\]" s))]
        (cond
          (str/blank? s) (recur more out caption quote?)
          (re-find #"(?i)^#\+begin_src\b" s)
          (let [[code tail] (split-with #(not (re-find #"(?i)^\s*#\+end_src" %)) more)
                lang (second (re-find #"(?i)^#\+begin_src\s+(\S+)" s))]
            (recur (next tail)
                   (conj out [:details.my-3
                              [:summary.cursor-pointer (if (= "scheme" lang) "Scheme" (or lang "代码"))]
                              [:pre.overflow-x-auto [:code (str/join "\n" code)]]])
                   caption quote?))
          (re-find #"(?i)^#\+caption:" s)
          (recur more out (str/replace s #"(?i)^#\+caption:\s*" "") quote?)
          fig (recur more (conj out (figure fig caption)) nil quote?)
          (re-find #"(?i)^#\+(?:begin|end)_quote" s)
          (recur more out caption (str/starts-with? (str/lower-case s) "#+begin"))
          (str/starts-with? s "#+") (recur more out caption quote?)
          (str/starts-with? s "**")
          (recur more (conj out (text-block :h4.font-semibold (str/replace s #"^\*+\s*" ""))) caption quote?)
          (str/starts-with? s ": ")
          (let [[result tail] (split-with #(str/starts-with? % ": ") more)]
            (recur tail (conj out [:pre.overflow-x-auto
                                   (str/join "\n" (map #(subs % 2) (cons s result)))]) caption quote?))
          :else
          (let [[rest-lines tail] (split-with continuation? more)
                tag (cond quote? :blockquote (str/starts-with? s "[fn:") :aside.text-sm :else :p)]
            (recur tail (conj out (text-block tag (str/join "\n" (cons s rest-lines)))) caption quote?)))))))

(defn section
  "返回本节可展开的正文. 默认关闭, 不存在的节号或第二版补充专题返回 nil."
  [id]
  (when-let [file (local-file "sicm.org")]
    (when-let [lines (read-lines file id)]
      (clerk/html
       [:details {:data-sicm-reading id :key id
                  :style {:border-top "1px solid #b8cac7" :padding "0.65em 0"}}
        [:summary.cursor-pointer.font-medium (str "阅读本节译文 · " id)]
        (into [:article {:style {:line-height "1.9" :overflow-wrap "anywhere"
                                :font-size "1rem" :padding-top "0.5em"}}]
              (blocks lines))]))))

