(ns sicm.start
  "在本机启动 Clerk 与 nREPL."
  (:require ;; Finish loading Emmy before Clerk inspects its transitive namespaces.
            [emmy.env]
            [nextjournal.clerk :as clerk]
            [nrepl.server :as nrepl]
            [sicm.emmy-course :as course]))

(defn -main
  "传入 emmy 以教程为首页. 其后可选 Clerk 和 nREPL 端口."
  [& args]
  (let [course? (= "emmy" (first args))
        [http-port repl-port] (if course? (rest args) args)
        index (if course? course/home "notebooks/sicm_book.clj")
        http (parse-long (or http-port (if course? "7781" "7780")))
        port (parse-long (or repl-port (if course? "7881" "7880")))]
    (clerk/serve! {:host "127.0.0.1" :port http :browse? false
                   :index index :paths (into ["notebooks/sicm_book.clj"] course/paths)
                   :watch-paths ["notebooks" "src" "resources/emmy"]})
    (clerk/show! index)
    (nrepl/start-server :bind "127.0.0.1" :port port)
    (println (str (if course? "Emmy" "SICM") "  http://127.0.0.1:" http "  ·  nREPL  127.0.0.1:" port))
    @(promise)))
