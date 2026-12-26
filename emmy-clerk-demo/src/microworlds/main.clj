(ns microworlds.main
  (:require [nextjournal.clerk :as clerk]))

(def notebook "notebooks/emmy_clerk_demo/microworlds.clj")

(defn -main [& [action port]]
  (case (or action "serve")
    "serve" (let [port (Integer/parseInt (or port "7777"))]
              (clerk/serve! {:host "127.0.0.1" :port port
                             :watch-paths ["notebooks"] :browse? false})
              (clerk/show! notebook)
              (println (str "Emmy lab at http://127.0.0.1:" port))
              @(promise))
    "build" (do
              (clerk/build! {:paths [notebook] :index notebook
                             :out-path "public/microworlds" :browse? false})
              (shutdown-agents))
    "check" (do
              ((requiring-resolve 'microworlds.models-test/check!))
              (load-file notebook)
              (clerk/show! notebook)
              (println "Notebook evaluated.")
              (shutdown-agents))
    (throw (ex-info "Use serve [port], build or check" {:action action}))))
