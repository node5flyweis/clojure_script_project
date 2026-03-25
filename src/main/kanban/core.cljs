(ns kanban.core
  (:require [reagent.dom :as rdom]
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
  [])

(defn ^:dev/after-load start
  "Initialize app after hot reload or first load"
  []
  (re-frame/dispatch-sync [:app/initialize])
  (rdom/render [root-component]
               (.getElementById js/document "app"))
  (js/console.log "App started!"))

;; Initial load
(start)
