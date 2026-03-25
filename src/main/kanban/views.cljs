(ns kanban.views
  (:require [reagent.core :as reagent]
            [re-frame.core :as re-frame]))

(defn task-card
  "Individual task card component with HTML5 drag support"
  [task]
  [:div.task-card
   {:draggable true
    :on-drag-start (fn [e]
                     (re-frame/dispatch [:ui/select-task (:id task)])
                     (set! (.. e -dataTransfer -effectAllowed) "move")
                     (.. e -dataTransfer (setData "text/plain" (:id task))))
    :on-drag-end (fn [_]
                   (re-frame/dispatch [:ui/deselect-task]))}
   [:h4 {:style {:margin "0 0 8px 0"
                 :font-size "14px"
                 :color "#333"
                 :font-weight "600"}}
    (:title task)]
   (when (seq (:description task))
     [:p {:style {:margin "0"
                  :font-size "12px"
                  :color "#666"
                  :line-height "1.4"}}
      (:description task)])])

(defn column
  "Column component containing tasks and accepting drops"
  [{:keys [id title tasks]}]
  [:div.column
   {:on-drag-over (fn [e]
                    (.preventDefault e))
    :on-drop (fn [e]
               (.preventDefault e)
               (let [task-id (.. e -dataTransfer (getData "text/plain"))]
                 (when task-id
                   (re-frame/dispatch [:task/move task-id id]))))}
   [:h2 {:style {:margin "0 0 16px 0"
                 :font-size "16px"
                 :color "#333"}}
    (str title " (" (count tasks) ")")]
   [:div
    (for [[_ task] tasks]
      ^{:key (:id task)}
      [task-card task])]])

(defn add-task-form
  "Form to add new task"
  []
  (let [title (reagent/atom "")
        description (reagent/atom "")
        col-id (reagent/atom "todo")
        submit! (fn []
                  (when (seq @title)
                    (re-frame/dispatch [:task/add @col-id
                                        {:title @title
                                         :description @description}])
                    (reset! title "")
                    (reset! description "")))]
    (fn []
      [:form.add-task-form
       {:on-submit (fn [e]
                     (.preventDefault e)
                     (submit!))
        :style {:margin "16px 0"
                :padding "16px"
                :background "#fff"
                :border "1px solid #ddd"
                :border-radius "4px"
                :max-width "520px"}}
       [:h3 {:style {:margin "0 0 12px 0"}} "Add New Task"]
       [:input
        {:type "text"
         :placeholder "Task title (required)"
         :value @title
         :on-change #(reset! title (-> % .-target .-value))
         :style {:display "block"
                 :width "100%"
                 :padding "8px"
                 :margin "8px 0"
                 :border "1px solid #ccc"
                 :border-radius "4px"}}]
       [:textarea
        {:placeholder "Task description (optional)"
         :value @description
         :on-change #(reset! description (-> % .-target .-value))
         :style {:display "block"
                 :width "100%"
                 :padding "8px"
                 :margin "8px 0"
                 :border "1px solid #ccc"
                 :border-radius "4px"
                 :min-height "60px"}}]
       [:select
        {:value @col-id
         :on-change #(reset! col-id (-> % .-target .-value))
         :style {:display "block"
                 :width "100%"
                 :padding "8px"
                 :margin "8px 0"
                 :border "1px solid #ccc"
                 :border-radius "4px"}}
        [:option {:value "todo"} "To Do"]
        [:option {:value "in-progress"} "In Progress"]
        [:option {:value "done"} "Done"]]
       [:button
        {:type "submit"
         :style {:display "block"
                 :padding "10px 16px"
                 :background "#007bff"
                 :color "white"
                 :border "none"
                 :border-radius "4px"
                 :cursor "pointer"
                 :font-size "14px"
                 :margin-top "8px"}}
        "Add Task"]])))

(defn board
  "Main Kanban board component"
  []
  (let [columns-data @(re-frame/subscribe [:tasks-by-column])]
    [:div.board
     {:style {:background "white"
              :padding "20px"
              :min-height "100vh"}}
     [:h1 {:style {:margin "0 0 20px 0"
                   :font-size "28px"
                   :color "#333"}}
      "Kanban Board"]
     [add-task-form]
     [:div.columns
      {:style {:display "flex"
               :overflow-x "auto"
               :margin-top "20px"
               :gap "16px"}}
      (for [col columns-data]
        ^{:key (:id col)}
        [column col])]]))
