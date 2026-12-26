(ns sicm.start
  "在本机启动 Clerk 与 nREPL."
  (:require [nextjournal.clerk :as clerk]
            [nrepl.server :as nrepl]))

(defn -main
  "可选两个参数依次为 Clerk 端口与 nREPL 端口."
  [& [http-port repl-port]]
  (let [http (parse-long (or http-port "7780"))
        port (parse-long (or repl-port "7880"))]
    (clerk/serve! {:host "127.0.0.1" :port http :browse? false
                   :watch-paths ["notebooks" "src"]})
    (clerk/show! "notebooks/sicm_book.clj")
    (nrepl/start-server :bind "127.0.0.1" :port port)
    (println (str "SICM  http://127.0.0.1:" http "  ·  nREPL  127.0.0.1:" port))
    @(promise)))
