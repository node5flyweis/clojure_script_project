# App-db State Shape Reference

This document provides a complete visual reference of the Kanban Board's application state structure (`app-db`).

---

## Root State Map

```clojure
{
  :columns [...]  ;; Vector of column definitions
  :tasks {...}    ;; Map of task-id → task-data
  :ui {...}       ;; UI/transient state
}
```

---

## Structure: `:columns`

**Type:** Vector of maps  
**Purpose:** Define available kanban columns  
**Immutable:** Yes (rarely changes after init)  
**Size:** O(n) where n = number of columns

### Example
```clojure
:columns [
  {:id "todo"
   :title "To Do"}
  
  {:id "in-progress"
   :title "In Progress"}
  
  {:id "done"
   :title "Done"}
]
```

### Schema
```clojure
{:id string        ;; Unique column identifier (lowercase, kebab-case)
 :title string}    ;; Display name for column
```

### Access Pattern
```clojure
;; Retrieve all columns
(re-frame/subscribe [:all-columns])

;; Find specific column (in event handler)
(first (filter #(= (:id %) "todo") (:columns db)))
```

---

## Structure: `:tasks`

**Type:** Map (task-id → task-data)  
**Purpose:** Store all tasks, indexed by ID for O(1) lookup  
**Mutable:** Yes (tasks added, moved, updated constantly)  
**Size:** O(n) where n = number of tasks

### Example
```clojure
:tasks {
  "task-1" {
    :id "task-1"
    :title "Fix login bug"
    :description "Users unable to reset password"
    :column "todo"
    :created-at 1711353200000  ;; Optional: timestamp
    :assignee nil              ;; Optional: user ID
  }
  
  "task-2" {
    :id "task-2"
    :title "Add dashboard metrics"
    :description "Display real-time analytics on dashboard"
    :column "todo"
    :created-at 1711353300000
    :assignee "user-42"
  }
  
  "task-3" {
    :id "task-3"
    :title "Implement drag-drop"
    :description "Integrate react-beautiful-dnd for task dragging"
    :column "in-progress"
    :created-at 1711353400000
    :assignee nil
  }
  
  "task-4" {
    :id "task-4"
    :title "Setup testing framework"
    :description "Configure Jest and cljs.test for unit tests"
    :column "done"
    :created-at 1711353500000
    :assignee "user-12"
  }
}
```

### Schema
```clojure
{:id string              ;; Unique task identifier
 :title string           ;; Task name
 :description string     ;; Detailed task description
 :column string          ;; Foreign key to column :id
 :created-at integer     ;; Optional: UNIX timestamp
 :assignee string|nil}   ;; Optional: user ID or nil
```

### Access Patterns
```clojure
;; Get all tasks
@(re-frame/subscribe [:all-tasks])

;; Get specific task
@(re-frame/subscribe [:task-by-id "task-1"])
;; Returns: {:id "task-1" :title "Fix login bug" ...}

;; Get tasks for column (via derived subscription)
(let [cols @(re-frame/subscribe [:tasks-by-column])]
  (first cols))  ;; First column with nested :tasks
;; Returns: {:id "todo" :title "To Do" :tasks [{...} {...}]}
```

### Mutation Examples
```clojure
;; Add task
(assoc-in db [:tasks "task-5"] 
          {:id "task-5" :title "..." :column "todo"})

;; Move task to different column
(assoc-in db [:tasks "task-1" :column] "in-progress")

;; Update task title
(update-in db [:tasks "task-1" :title] 
           (constantly "New Title"))

;; Remove task
(update db :tasks #(dissoc % "task-1"))
```

---

## Structure: `:ui`

**Type:** Map (UI-specific state)  
**Purpose:** Track transient UI state (forms, selections, modals)  
**Mutable:** Yes (changes on user interactions)  
**Scope:** Local to app, not persisted

### Example
```clojure
:ui {
  :selected-task nil           ;; Currently selected task ID for drag
  :show-add-form? false        ;; Optional: modal state
  :form-input {:title ""       ;; Optional: form data
               :description ""}
  :active-column nil           ;; Optional: hover state
}
```

### Schema
```clojure
{:selected-task string|nil         ;; Task ID or nil
 :show-add-form? boolean           ;; Optional
 :form-input {:title string        ;; Optional
              :description string}
 :active-column string|nil         ;; Optional
}
```

### Current Implementation
```clojure
:ui {
  :selected-task nil  ;; Only field currently used
}
```

### Access Patterns
```clojure
;; Get selected task
@(re-frame/subscribe [:selected-task])

;; Check if any task selected
(if (nil? @(re-frame/subscribe [:selected-task]))
  "Nothing selected"
  "Task selected")
```

### Mutation Examples
```clojure
;; Select task
(assoc-in db [:ui :selected-task] "task-1")

;; Deselect task
(assoc-in db [:ui :selected-task] nil)

;; Update form input (if adding this feature)
(assoc-in db [:ui :form-input :title] "New Title")
```

---

## Full Example: Initial app-db

```clojure
{
  :columns [
    {:id "todo" :title "To Do"}
    {:id "in-progress" :title "In Progress"}
    {:id "done" :title "Done"}
  ]
  
  :tasks {
    "task-1" {:id "task-1"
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
              :column "done"}
  }
  
  :ui {
    :selected-task nil
  }
}
```

---

## Subscription Derivations

### `:tasks-by-column` (Derived)

**Input Dependencies:**
- `:all-tasks` (raw tasks map)
- `:all-columns` (column definitions)

**Computation:**
```clojure
(mapv (fn [col]
        (assoc col :tasks
               (filterv (fn [[_ task]]
                          (= (:column task) (:id col)))
                        tasks)))
      columns)
```

**Output Example:**
```clojure
[
  {
    :id "todo"
    :title "To Do"
    :tasks [
      ["task-1" {:id "task-1" :title "Fix login bug" :column "todo"}]
      ["task-2" {:id "task-2" :title "Add dashboard metrics" :column "todo"}]
    ]
  }
  {
    :id "in-progress"
    :title "In Progress"
    :tasks [
      ["task-3" {:id "task-3" :title "Implement drag-drop" :column "in-progress"}]
    ]
  }
  {
    :id "done"
    :title "Done"
    :tasks [
      ["task-4" {:id "task-4" :title "Setup testing framework" :column "done"}]
    ]
  }
]
```

**When Re-computed:** Whenever `:all-tasks` or `:all-columns` changes  
**Caching:** Memoized by Re-frame, re-computed only on dependency change

---

## Event to State Mutations

### `:app/initialize` Event

**Input:**
```clojure
[:app/initialize]
```

**Mutation:** Sets entire app-db to initial state

**Before:**
```clojure
{} ;; Empty or undefined
```

**After:**
```clojure
{:columns [...]
 :tasks {...}
 :ui {:selected-task nil}}
```

---

### `:task/add` Event

**Input:**
```clojure
[:task/add "todo" {:title "New Task" :description "..."}]
```

**Mutation:** Adds new task to `:tasks` map

**Before:**
```clojure
{:tasks {"task-1" {...} "task-2" {...}}
 ...}
```

**After:**
```clojure
{:tasks {"task-1" {...}
         "task-2" {...}
         "task-3" {:id "task-3"
                   :title "New Task"
                   :description "..."
                   :column "todo"}}
 ...}
```

**Code:**
```clojure
(re-frame/reg-event-db
  :task/add
  (fn [db [_ column-id task-data]]
    (let [task-id (str "task-" (System/currentTimeMillis))
          new-task (assoc task-data :id task-id :column column-id)]
      (assoc-in db [:tasks task-id] new-task))))
```

---

### `:task/move` Event

**Input:**
```clojure
[:task/move "todo" "in-progress" 0 1 "task-1"]
```

**Mutation:** Updates task's `:column` field

**Before:**
```clojure
{:tasks {"task-1" {:column "todo" ...}
         ...}
 ...}
```

**After:**
```clojure
{:tasks {"task-1" {:column "in-progress" ...}
         ...}
 ...}
```

**Code:**
```clojure
(re-frame/reg-event-db
  :task/move
  (fn [db [_ source-col-id dest-col-id source-index dest-index task-id]]
    (assoc-in db [:tasks task-id :column] dest-col-id)))
```

---

### `:ui/select-task` Event

**Input:**
```clojure
[:ui/select-task "task-1"]
```

**Mutation:** Sets `:ui :selected-task`

**Before:**
```clojure
{:ui {:selected-task nil}
 ...}
```

**After:**
```clojure
{:ui {:selected-task "task-1"}
 ...}
```

**Code:**
```clojure
(re-frame/reg-event-db
  :ui/select-task
  (fn [db [_ task-id]]
    (assoc-in db [:ui :selected-task] task-id)))
```

---

## Size & Performance

### Memory Footprint (Typical)

| Entity | Size | Count | Total |
|--------|------|-------|-------|
| Column (map) | ~50 bytes | 3 | ~150 bytes |
| Task (map) | ~200 bytes | 100 | ~20 KB |
| UI (map) | ~50 bytes | 1 | ~50 bytes |
| **Total app-db** | — | — | **~20 KB** |

**Notes:**
- Sizes are rough estimates (varies by JS engine)
- Even 1000 tasks only ~200 KB (negligible)
- Browser REPL/DevTools inspect overhead larger than state

### Lookup Performance

| Operation | Time | Notes |
|-----------|------|-------|
| Get task by ID | O(1) | Hash map lookup |
| Get tasks for column | O(n) | Filtered in subscription |
| Get all tasks | O(1) | Direct map access |
| Get all columns | O(1) | Direct vector access |

---

## Extension Points

### Adding Task Properties
To store additional task metadata (e.g., priority, assignee, due-date):

1. **Update event handler:**
```clojure
(re-frame/reg-event-db
  :task/add
  (fn [db [_ column-id task-data]]
    ;; task-data now includes :priority, :assignee, :due-date
    (let [task-id (str "task-" ...)
          new-task (merge task-data {:id task-id :column column-id})]
      (assoc-in db [:tasks task-id] new-task))))
```

2. **Update components** to display new fields

3. **Add subscriptions** if filtering by property:
```clojure
(re-frame/reg-sub
  :high-priority-tasks
  :<- [:all-tasks]
  (fn [tasks _]
    (filter #(= (:priority %) "high") (vals tasks))))
```

### Adding UI State (Modals, Forms)
Extend `:ui` map:

```clojure
:ui {
  :selected-task nil
  :show-edit-modal? false      ;; Add modal state
  :edit-form {:title "" ...}   ;; Add form data
  :filter-column "all"         ;; Add filter state
}
```

Then add events and subscriptions to manage these fields.

---

**Last Updated:** March 25, 2026  
**Reference Type:** State & Subscription Guide
