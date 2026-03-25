(ns kanban.views
  (:require [reagent.core :as reagent]
            [re-frame.core :as re-frame]))

;; JS Interop helpers for react-beautiful-dnd

(defn drag-drop-context
  "Wrapper for DragDropContext from react-beautiful-dnd"
  [on-drag-end & children]
  (reagent/create-class
    {:display-name "drag-drop-context"
     :component-did-mount
     (fn [this]
       (let [props {:on-drag-end on-drag-end}]
         (reagent/set-state this props)))
     :render
     (fn [this]
       (let [on-drag-end (-> this reagent/state :on-drag-end)]
         (into [:div
                {:react-key "ddc"}]
               children)))}))

(defn droppable-column
  "Renders a Droppable column from react-beautiful-dnd"
  [column-id & children]
  (reagent/create-class
    {:display-name "droppable-column"
     :render
     (fn [this]
       [:div
        {:style {:flex 1
                 :background "#f5f5f5"
                 :margin "8px"
                 :border-radius "4px"
                 :padding "8px"
                 :min-height "400px"}}
        (into [:div] children)])}))

(defn draggable-task
  "Renders a Draggable task card from react-beautiful-dnd"
  [task-id task-title & children]
  (reagent/create-class
    {:display-name "draggable-task"
     :render
     (fn [this]
       [:div
        {:style {:background "white"
                 :border "1px solid #ddd"
                 :border-radius "4px"
                 :padding "12px"
                 :margin "8px 0"
                 :cursor "move"
                 :box-shadow "0 1px 3px rgba(0,0,0,0.1)"
                 :transition "all 0.2s ease"}
         :on-mouse-over #(set! (-> % .-target .-style .-boxShadow)
                                "0 4px 8px rgba(0,0,0,0.15)")
         :on-mouse-out #(set! (-> % .-target .-style .-boxShadow)
                               "0 1px 3px rgba(0,0,0,0.1)")}
        task-title])}))

;; UI Components

(defn task-card
  "Individual task card component"
  [task]
  [:div.task-card
   {:style {:background "white"
            :border "1px solid #ddd"
            :border-radius "4px"
            :padding "12px"
            :margin "8px 0"
            :cursor "move"
            :box-shadow "0 1px 3px rgba(0,0,0,0.1)"}}
   [:h4 {:style {:margin "0 0 8px 0"
                  :font-size "14px"
                  :color "#333"}}
    (:title task)]
   [:p {:style {:margin "0"
                :font-size "12px"
                :color "#666"}}
    (:description task)]])

(defn column
  "Column component containing tasks"
  [{:keys [id title tasks]}]
  (reagent/create-class
    {:display-name "column"
     :render
     (fn [this]
       [:div.column
        {:style {:flex "0 0 300px"
                 :background "#f5f5f5"
                 :margin "8px"
                 :border-radius "4px"
                 :padding "12px"
                 :min-height "400px"
                 :overflow-y "auto"}}
        [:h2 {:style {:margin "0 0 16px 0"
                      :font-size "16px"
                      :color "#333"}}
         (str title " (" (count tasks) ")")]
        [:div
         (for [[_ task] tasks]
           ^{:key (:id task)}
           [task-card task])]])}))

(defn add-task-form
  "Form to add new task"
  []
  (let [title (reagent/atom "")
        description (reagent/atom "")
        col-id (reagent/atom "todo")]
    (fn []
      [:div.add-task-form
       {:style {:margin "16px 0"
                :padding "16px"
                :background "#fff"
                :border "1px solid #ddd"
                :border-radius "4px"}}
       [:h3 {:style {:margin "0 0 12px 0"}} "Add New Task"]
       [:input
        {:type "text"
         :placeholder "Task title"
         :value @title
         :on-change #(reset! title (-> % .-target .-value))
         :style {:display "block"
                 :width "100%"
                 :padding "8px"
                 :margin "8px 0"
                 :border "1px solid #ccc"
                 :border-radius "4px"
                 :box-sizing "border-box"}}]
       [:textarea
        {:placeholder "Task description"
         :value @description
         :on-change #(reset! description (-> % .-target .-value))
         :style {:display "block"
                 :width "100%"
                 :padding "8px"
                 :margin "8px 0"
                 :border "1px solid #ccc"
                 :border-radius "4px"
                 :box-sizing "border-box"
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
        {:on-click (fn []
                     (when (and (not-empty @title) (not-empty @col-id))
                       (re-frame/dispatch [:task/add @col-id
                                          {:title @title
                                           :description @description}])
                       (reset! title "")
                       (reset! description "")))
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
    (reagent/create-class
      {:display-name "board"
       :render
       (fn [this]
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
                    :margin-top "20px"}}
           (for [col columns-data]
             ^{:key (:id col)}
             [column col])]])})))
