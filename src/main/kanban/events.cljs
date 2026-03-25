(ns kanban.events
  (:require [re-frame.core :as re-frame]))

;; Event Handlers

(re-frame/reg-event-db
  :app/initialize
  (fn [_ _]
    {:columns [{:id "todo" :title "To Do"}
               {:id "in-progress" :title "In Progress"}
               {:id "done" :title "Done"}]
     :tasks {"task-1" {:id "task-1"
                       :title "Fix login bug"
                       :description "Users unable to reset password"
                       :column "todo"}
             "task-2" {:id "task-2"
                       :title "Add dashboard metrics"
                       :description "Display real-time analytics"
                       :column "todo"}
             "task-3" {:id "task-3"
                       :title "Implement drag-drop"
                       :description "Integrate react-beautiful-dnd"
                       :column "in-progress"}
             "task-4" {:id "task-4"
                       :title "Setup testing framework"
                       :description "Configure Jest and cljs.test"
                       :column "done"}}
     :ui {:selected-task nil}}))

(re-frame/reg-event-db
  :task/add
  (fn [db [_ column-id task-data]]
    (let [task-id (str "task-" (js/Date.now))
          new-task (assoc task-data :id task-id :column column-id)]
      (assoc-in db [:tasks task-id] new-task))))

(re-frame/reg-event-db
  :task/move
  (fn [db [_ & args]]
    (let [[task-id dest-col-id] (if (= 2 (count args))
                                  args
                                  [(last args) (second args)])]
      (if (and task-id dest-col-id)
        (assoc-in db [:tasks task-id :column] dest-col-id)
        db))))

(re-frame/reg-event-db
  :ui/select-task
  (fn [db [_ task-id]]
    (assoc-in db [:ui :selected-task] task-id)))

(re-frame/reg-event-db
  :ui/deselect-task
  (fn [db _]
    (assoc-in db [:ui :selected-task] nil)))
