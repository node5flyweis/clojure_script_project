(ns kanban.core
  (:require [reagent.core :as reagent]
            [re-frame.core :as re-frame]
            [kanban.events]
            [kanban.subs]
            [kanban.views :refer [board]]))

;; App initialization

(defn root-component
  "Root component that mounts the board"
  []
  [board])

(defn ^:dev/before-load stop
  "Cleanup before hot reload"
  []
  (js/console.log "App stopping..."))

(defn ^:dev/after-load start
  "Initialize app after hot reload or first load"
  []
  (re-frame/dispatch-sync [:app/initialize])
  (reagent/render [root-component]
                  (.getElementById js/document "app"))
  (js/console.log "App started!"))

;; Initial load
(start)
