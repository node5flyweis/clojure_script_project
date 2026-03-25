(ns kanban.subs
  (:require [re-frame.core :as re-frame]))

;; Subscriptions to app-db

(re-frame/reg-sub
  :all-columns
  (fn [db _]
    (:columns db)))

(re-frame/reg-sub
  :all-tasks
  (fn [db _]
    (:tasks db)))

(re-frame/reg-sub
  :tasks-by-column
  :<- [:all-tasks]
  :<- [:all-columns]
  (fn [[tasks columns] _]
    (mapv (fn [col]
            (assoc col :tasks
                   (filterv (fn [[_ task]]
                              (= (:column task) (:id col)))
                            tasks)))
          columns)))

(re-frame/reg-sub
  :task-by-id
  :<- [:all-tasks]
  (fn [tasks [_ task-id]]
    (get tasks task-id)))

(re-frame/reg-sub
  :selected-task
  (fn [db _]
    (get-in db [:ui :selected-task])))
