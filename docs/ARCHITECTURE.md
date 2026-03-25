# Kanban Board Architecture

## Overview

This document outlines the **Re-frame Event-Driven Architecture** used in the Kanban Board application. It provides a deep dive into the unidirectional data flow, component hierarchy, and state management patterns.

---

## Re-Frame Three-Loop Architecture

Re-frame follows a unidirectional data flow known as the **Three-Loop Pattern**:

```
┌─────────────────────────────────────────────────────────────────┐
│  LOOP 1: Dispatch Event                                         │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ User Action (click, form submission, timer)              │   │
│  │ ↓                                                        │   │
│  │ (re-frame/dispatch [:event-id arg1 arg2])              │   │
│  └──────────────────────────────────────────────────────────┘   │
│                           ↓                                      │
├─────────────────────────────────────────────────────────────────┤
│  LOOP 2: Handle Event & Update State                           │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ Event Handler (pure function)                           │   │
│  │ (db, event-args) → db'                                  │   │
│  │ ↓                                                        │   │
│  │ Update app-db (immutably via assoc, conj, etc.)        │   │
│  └──────────────────────────────────────────────────────────┘   │
│                           ↓                                      │
├─────────────────────────────────────────────────────────────────┤
│  LOOP 3: Render via Subscriptions                              │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ Components subscribe to state slices                    │   │
│  │ @(re-frame/subscribe [:sub-key])                        │   │
│  │ ↓                                                        │   │
│  │ Subscription re-computes (via :<- dependencies)        │   │
│  │ ↓                                                        │   │
│  │ Component re-renders (Reagent/ React reconciliation)   │   │
│  │ ↓                                                        │   │
│  │ UI Updates in browser                                   │   │
│  └──────────────────────────────────────────────────────────┘   │
│                           ↓                                      │
│                    Loop back to 1                               │
└─────────────────────────────────────────────────────────────────┘
```

---

## Event Flow Example: Adding a Task

### Scenario

User fills in task form and clicks "Add Task" button.

### Step-by-Step Execution

**1. User Action (LOOP 1)**

```clojure
;; View layer: views.cljs
[:button
 {:on-click #(re-frame/dispatch [:task/add @col-id
                                  {:title @title
                                   :description @description}])}
 "Add Task"]
```

User clicks button → `:task/add` event dispatched with:

- `col-id` = "todo"
- `title` = "Fix login"
- `description` = "Users can't reset password"

**2. Event Handler Executes (LOOP 2)**

```clojure
;; Event handler: events.cljs
(re-frame/reg-event-db
  :task/add
  (fn [db [_ column-id task-data]]
    (let [task-id (str "task-" (System/currentTimeMillis))
          new-task (assoc task-data :id task-id :column column-id)]
      (assoc-in db [:tasks task-id] new-task))))
```

- Receives current `db` (app-db) and event vector `[:task/add "todo" {...}]`
- Generates unique `task-id` using timestamp
- Merges `:id` and `:column` into `task-data`
- **Returns updated `db`** with new task added to `:tasks`

**Before:**

```clojure
{:tasks {"task-1" {...} "task-2" {...}}
 :columns [...]
 :ui {...}}
```

**After:**

```clojure
{:tasks {"task-1" {...} 
         "task-2" {...}
         "task-3" {:id "task-3" :title "Fix login" :column "todo" ...}}
 :columns [...]
 :ui {...}}
```

**3. Subscriptions Re-compute (LOOP 3)**

```clojure
;; Subscription: subs.cljs
(re-frame/reg-sub
  :tasks-by-column
  :<- [:all-tasks]        ;; Dependency 1
  :<- [:all-columns]      ;; Dependency 2
  (fn [[tasks columns] _]
    (mapv (fn [col]
            (assoc col :tasks
                   (filterv (fn [[_ task]]
                              (= (:column task) (:id col)))
                            tasks)))
          columns)))
```

- When `:all-tasks` or `:all-columns` change, this subscription re-computes
- Filters tasks by column ID
- Returns list of columns with their tasks nested

**Returns:**

```clojure
[{:id "todo" 
  :title "To Do"
  :tasks [{"task-1" {...}} {"task-3" {...}}]}
 {:id "in-progress"
  :title "In Progress"
  :tasks [{"task-2" {...}}]}
 ...]
```

**4. Component Re-renders**

```clojure
;; Board component: views.cljs
(defn board []
  (let [columns-data @(re-frame/subscribe [:tasks-by-column])]
    (for [col columns-data]
      [column col])))

;; Column component
(defn column [{:keys [id title tasks]}]
  [:div
   [:h2 (str title " (" (count tasks) ")")]  ;; Count updated!
   (for [[_ task] tasks]
     [task-card task])])                      ;; New task rendered!
```

- Component reads subscription with `@(re-frame/subscribe [...])`
- `column` now contains "task-3" in its `:tasks`
- Re-render shows +1 in column count
- New task card appears in DOM

**Result:** User sees new task appear instantly in correct column! ✅

---

## State Shape (app-db)

The root application state is a single ClojureScript map called `app-db`:

```clojure
{
  ;; Columns: list of column definitions
  :columns [{:id "todo" :title "To Do"}
            {:id "in-progress" :title "In Progress"}
            {:id "done" :title "Done"}]

  ;; Tasks: map of task-id → task-data
  :tasks {
    "task-1" {:id "task-1"
              :title "Fix login bug"
              :description "Users unable to reset password"
              :column "todo"}    ;; Foreign key to column
    "task-2" {:id "task-2"
              :title "Add dashboard metrics"
              :description "Display real-time analytics"
              :column "todo"}
    "task-3" {:id "task-3"
              :title "Implement drag-drop"
              :description "Integrate react-beautiful-dnd"
              :column "in-progress"}
  }

  ;; UI state: transient state (selected items, modals, etc.)
  :ui {
    :selected-task nil  ;; Currently selected task for drag
  }
}
```

### Design Principles

1. **Single Source of Truth:** All app state in one `app-db` map
2. **Normalized Data:** Tasks stored by ID, not in column arrays (avoids duplication)
3. **Separation of Concerns:**
   - `:columns` — Static metadata
   - `:tasks` — Mutable domain data
   - `:ui` — Transient UI state (modals, selections, forms)

---

## Component Hierarchy

```
Board (subscribes to :tasks-by-column)
├── AddTaskForm (local state: title, description, column)
│   └── [input, textarea, select, button]
│
└── Columns (loops over :tasks-by-column)
    ├── Column "To Do" (subscribes to tasks for this column)
    │   ├── TaskCard "task-1"
    │   └── TaskCard "task-2"
    │
    ├── Column "In Progress"
    │   └── TaskCard "task-3"
    │
    └── Column "Done"
        └── TaskCard "task-4"
```

### Component Types

#### Smart Components (Connected)

- `board` — Subscribes to `:tasks-by-column`
- `add-task-form` — Uses local Reagent atom for form state, dispatches events

#### Dumb Components (Presentational)

- `column` — Receives `columns-data` as prop
- `task-card` — Receives `task` as prop, just displays it

---

## Event Catalog

### `:app/initialize`

**Purpose:** Set up initial app-db on app startup  
**Dispatch:** Called from `core.cljs` during app initialization  
**Handler:**

```clojure
(re-frame/reg-event-db
  :app/initialize
  (fn [_ _]
    {:columns [...] :tasks {...} :ui {...}}))
```

**Side Effects:** None (pure state init)

### `:task/add`

**Purpose:** Add new task to column  
**Dispatch:**

```clojure
(re-frame/dispatch [:task/add "todo" {:title "..." :description "..."}])
```

**Handler:** Adds to `:tasks` map with generated ID  
**Side Effects:** None (pure state update)

### `:task/move`

**Purpose:** Move task from one column to another  
**Dispatch:**

```clojure
(re-frame/dispatch [:task/move source-col dest-col source-idx dest-idx task-id])
```

**Handler:** Updates task's `:column` field  
**Side Effects:** None (pure state update)

### `:ui/select-task`

**Purpose:** Track which task is being dragged (UI state)  
**Dispatch:**

```clojure
(re-frame/dispatch [:ui/select-task "task-1"])
```

**Handler:** Sets `:ui :selected-task`  
**Side Effects:** None (tracks UI state only)

---

## Subscription Catalog

### `:all-columns`

**Returns:** Vector of column definitions  
**Usage:** Get metadata for columns  
**Derivation:** None (raw query)

### `:all-tasks`

**Returns:** Map of task-id → task-data  
**Usage:** Raw task access  
**Derivation:** None (raw query)

### `:tasks-by-column` ⭐

**Returns:** Vector of columns with nested `:tasks`  
**Usage:** Primary subscription for board rendering  
**Derivation:**

```clojure
:<- [:all-tasks]      ;; Depends on tasks changing
:<- [:all-columns]    ;; Depends on columns changing
(fn [[tasks columns] _]
  ;; Combine and filter to organize tasks by column
  ...)
```

### `:task-by-id`

**Returns:** Single task by ID  
**Usage:** Get specific task details  
**Derivation:**

```clojure
:<- [:all-tasks]
(fn [tasks [_ task-id]]
  (get tasks task-id))
```

### `:selected-task`

**Returns:** Currently selected task ID or `nil`  
**Usage:** Track UI state during drag  
**Derivation:** None (raw UI state query)

---

## Hot Reload & Development Strategy

### File Watching

Shadow-cljs watches `src/` directory. When you save a file:

1. **ClojureScript recompiles** (incremental, fast)
2. **Asset served to browser** via dev server
3. **Browser reloads** (or hot-swaps, depending on changes)
4. **REPL reconnects** automatically

### Code Change Scenarios

**Scenario A: Update event handler**

```clojure
;; Modify events.cljs, save
;; Result: New event handler compiled, existing app-db preserved
;; ✅ Can test new behavior in REPL without restart
```

**Scenario B: Update component**

```clojure
;; Modify views.cljs, save
;; Result: Component re-compiles, Reagent re-renders
;; ✅ Hot reload seamless, component state preserved if using Atom
```

**Scenario C: Add new namespace**

```clojure
;; Create new file, import in core.cljs
;; Result: Full page reload (required for new namespace)
;; ✅ Data in app-db persists (unless using localStorage)
```

---

## Performance Considerations

### Subscription Memoization

Re-frame caches subscription results. They only re-compute if their dependencies change:

```clojure
(re-frame/reg-sub
  :tasks-by-column
  :<- [:all-tasks]       ;; Re-compute only if this changes
  :<- [:all-columns]     ;; Re-compute only if this changes
  (fn [[tasks columns] _]
    ...))  ;; Expensive computation cached
```

### Immutable Updates

All state updates use immutable operations (`assoc`, `conj`, etc.). This ensures:

- No accidental mutations
- Efficient React reconciliation (reference equality checking)
- Undo/redo capabilities (state history tracking)

### Component Re-rendering

Only components whose subscriptions changed will re-render:

```clojure
;; If only task-1 changes, only components reading it re-render
;; Other columns still in DOM unmodified
```

---

## Future Enhancements

### Persistence Layer

**Current:** State lost on page reload  
**Enhancement:** Add `reg-event-fx` with localStorage side effects

```clojure
(re-frame/reg-event-fx
  :task/add
  (fn [{db :db} [_ column-id task-data]]
    {:db (assoc-in db [...] new-task)
     :fx [[:localStorage/save db]]}))  ;; Side effect
```

### WebSocket Multiplayer Sync

**Current:** Single-user  
**Enhancement:** Broadcast `:task/move` events to other clients via WebSocket

```clojure
(server/on-message :task/move
  (fn [msg from-client]
    (broadcast msg (except [from-client]))))  ;; Re-frame applies to all clients
```

### Undo/Redo

**Current:** State is immutable but no history  
**Enhancement:** Keep array of app-db snapshots, allow time-travel

```clojure
{:past [db-0 db-1 db-2 ...]
 :present db-3
 :future []}
```

---

## Debugging Tips

### Browser REPL Inspection

```clojure
;; Check if event was dispatched
@(re-frame.core/subscribe [:all-tasks])

;; Manually trigger event
(re-frame.core/dispatch [:task/add "todo" {:title "Test Task"}])

;; Check subscription computation
(def sub-data (re-frame.core/subscribe [:tasks-by-column]))
@sub-data  ;; Dereference to get current value

;; Inspect raw app-db
(re-frame.core/subscribe [])  ;; Subscribes to entire db
```

### Logging Events

```clojure
;; Add console logging in event handler
(re-frame/reg-event-db
  :task/add
  (fn [db [_ column-id task-data]]
    (js/console.log "Adding task:" task-data)
    ;; ... handler code
    ))
```

---

## References

- **Re-frame Docs:** <https://github.com/day8/re-frame/blob/master/docs/Introduction.md>
- **Ratom (Reagent Atom):** <https://reagent-project.github.io/>
- **ClojureScript Cheatsheet:** <https://cljs.info/cheatsheet/>

---

**Last Updated:** March 25, 2026  
**Architecture Pattern:** Event-Driven Unidirectional Data Flow (Re-frame)
