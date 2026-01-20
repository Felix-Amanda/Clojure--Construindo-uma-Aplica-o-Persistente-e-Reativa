(ns todo.backend.core
  (:require [ring.adapter.jetty :as jetty]
            [reitit.ring :as ring]
            [ring.middleware.json :refer [wrap-json-response wrap-json-body]]
            [ring.middleware.keyword-params :refer [wrap-keyword-params]]
            [ring.middleware.params :refer [wrap-params]]
            [todo.backend.handler :as handler])
  (:gen-class))

(def app-routes
  (ring/router
   ["/api"
    ["/hello" {:get {:handler handler/hello-handler}}]
    
    ["/todos"
     {:get {:handler handler/list-todos-handler}   ;; GET chama 'list'
      :post {:handler handler/create-todo-handler}}]] ;; POST chama 'create'
   ))

(def app
  (ring/ring-handler
   app-routes ;; Nossas rotas
   (ring/create-default-handler) ;; Um handler padrão para 404 (Not Found)
   
   ;; --- ADICIONE ESTE MAPA DE OPÇÕES ---
   {:middleware [;; 1. Converte a *resposta* (nosso mapa) em JSON
                 wrap-json-response
                 
                 ;; 2. Converte o *corpo* da requisição (JSON) 
                 ;;    e o coloca em :body
                 [wrap-json-body {:keywords? true}]
                 
                 ;; 3. Converte chaves de string "foo" para :keywords :foo
                 ;;    (Necessário para o wrap-json-body)
                 wrap-keyword-params
                 
                 ;; 4. Habilita a leitura de parâmetros de URL (ex: /user?id=1)
                 wrap-params
                ]}))
                
(defn start-server [port]
  (println (str "Servidor iniciado na porta " port))
  (jetty/run-jetty #'app {:port port :join? false}))

(defn -main [& args]
  (let [port (Integer/parseInt (or (first args) "3000"))]
    (start-server port)))