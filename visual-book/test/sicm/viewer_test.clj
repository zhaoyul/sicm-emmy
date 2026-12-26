(ns sicm.viewer-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [nextjournal.clerk :as clerk]
            [nextjournal.clerk.viewer :as cv]
            [nextjournal.clerk.webserver :as ws]
            [sicm.book :as book]
            [sicm.reading :as reading]
            [sicm.viewer :as v]))

(deftest model-view-data
  (is (= (set (keys book/cells)) (set (keys v/models)) (set (keys v/equations))))
  (is (= (mapv :id book/topics) (v/interval "0" "S10")))
  (is (= ["1.9" "1.10" "1.10.1"] (v/interval "1.9" "1.10.1")))
  (is (thrown? clojure.lang.ExceptionInfo (v/interval "2" "1")))
  (doseq [[k {:keys [fields defaults contrast]}] v/models]
    (is (= (count fields) (count defaults) (count contrast)) k)
    (is (= defaults (book/parameters k)) k)
    (is (every? (fn [[[label lo hi step] val alt]]
                  (and (seq label) (pos? step) (<= lo val hi) (<= lo alt hi)))
                (map vector fields defaults contrast)) k)
    (is (every? seq ((juxt :tex :observe) (v/equations k))) k)
    (let [s {:key k :params defaults}]
      (is (string? (:nextjournal/value (v/equation s))))
      (is (str/starts-with? (:nextjournal/value (v/expression s)) "(let ["))
      (is (some? (cv/present (v/result s)))))))

(defn- rendered []
  (pr-str (meta @ws/!doc)))

(deftest standalone-cells
  ;; Use Clerk's own evaluator, without starting a server or reading local book files.
  (with-redefs [reading/!enabled (atom false)]
    (clerk/show! "notebooks/sicm_book.clj")
    (let [doc @ws/!doc
          body (rendered)
          atoms (cv/extract-sync-atom-vars doc)
          blocks (keep #(get-in % [:result :nextjournal/value :nextjournal/value])
                       (:blocks doc))
          choices (filter :choices (filter map? blocks))
          labels (mapcat #(map :id (:choices %)) choices)
          lookup #(var-get (find-var (symbol "sicm-book" %)))
          rigid (lookup "!rigid") action (lookup "!action")
          before @action untouched @rigid]
      (is (nil? (:error doc)))
      (is (= 18 (count atoms) (count (set (map deref atoms)))))
      (is (= 18 (count choices)))
      (is (= (set (map :id book/topics)) (set labels)))
      (is (not-any? #(str/includes? body %) [":iframe" ":srcDoc" "/sicm-local.html"
                                               "data:image/png;base64," "sicm.scene"]))
      (is (str/includes? body "sicmMountPlot"))
      (is (str/includes? body "sicm-rigid"))
      (try
        (swap! action assoc :params [0.0 1.0])
        (is (= untouched @rigid))
        (is (not= body (rendered)))
        (is (true? (str/includes? (rendered) "(let [a 0.0  b 1.0  pi Math/PI]")))
        (is (= 0.5 (:value (book/evaluate @action))))
        (is (nil? (:error @ws/!doc)))
        (finally (reset! action before))))))
