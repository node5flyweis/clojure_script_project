# Kanban Board - Local Setup & Development Guide

## Overview

This is a **Real-Time Collaborative Kanban Board** built with:

- **ClojureScript** — Functional programming for JavaScript
- **Reagent** — Elegant React wrapper leveraging Clojure
- **Re-frame** — Event-driven state management (Redux-like)
- **Shadow-cljs** — Modern ClojureScript build tool with hot reload
- **react-beautiful-dnd** — Drag-and-drop task management

This guide covers setup, local development, and REPL usage targeted at **React/Redux developers transitioning to ClojureScript**.

---

## Prerequisites

Before you proceed, ensure your system has:

1. **Node.js** (v14+) and **npm** (v6+)
   - Check: `node --version` and `npm --version`
2. **Java** (v8+) for Clojure runtime
   - Check: `java -version`
3. **Git Bash** or **WSL** (Windows users)
   - macOS/Linux: Use native terminal

---

## Installation

### 1. Install Dependencies

```bash
npm install
```

This installs:

- `shadow-cljs` — Build tool
- `react`, `react-dom` — React libraries
- `react-beautiful-dnd` — Drag-and-drop library

### 2. Verify Installation

```bash
npx shadow-cljs --version
```

Expected output: `shadow-cljs 2.29.x` or later

---

## Development Workflow

### Start Development Server

```bash
npm run dev
```

Or use the provided script:

```bash
bash scripts/repl-start.sh
```

This will:

1. Start a file watcher for ClojureScript files
2. Compile changes in real-time (hot reload)
3. Start a web server on **<http://localhost:8020>**
4. Enable browser REPL for live code evaluation

### Access the Application

1. Open your browser to **<http://localhost:8020>**
2. You should see the **Kanban Board** with:
   - Three columns: "To Do", "In Progress", "Done"
   - Four example tasks
   - A form to add new tasks

### Using the Browser REPL

The browser REPL allows you to evaluate ClojureScript directly:

1. Open **DevTools** (`F12` or `Cmd+Opt+I`)
2. Go to the **Console** tab
3. You should see a message: `shadow-cljs: WebSocket connected`
4. Evaluate ClojureScript expressions:

```clojure
;; View all tasks
(re-frame.core/subscribe [:all-tasks])

;; Add a new task
(re-frame.core/dispatch [:task/add "todo" {:title "Learn ClojureScript" :description "Get comfortable with Clojure syntax"}])

;; Get selected task
(re-frame.core/subscribe [:selected-task])

;; Change app state directly (advanced)
(re-frame.core/dispatch [:ui/select-task "task-1"])
```

---

## Code Organization

### Directory Structure

```
src/main/kanban/
├── core.cljs          # App entry point & initialization
├── events.cljs        # Re-frame event handlers (dispatching state updates)
├── subs.cljs          # Re-frame subscriptions (reading state)
└── views.cljs         # Reagent components (UI rendering)

public/
├── index.html         # DOM root
└── style.css          # Styling

scripts/
├── lint.sh            # Run linting (catch arity/syntax errors)
├── build-check.sh     # Verify release build
└── repl-start.sh      # Start watch + REPL

docs/
├── ARCHITECTURE.md    # Design patterns & state flow
└── STATE_SHAPE.md     # App database structure

.github/
├── copilot-instructions.md    # Code style rules for Copilot
└── AGENTS.md                  # Available custom agents
```

### Key Files

#### `core.cljs` — Entry Point

- Initializes re-frame with `:app/initialize` event
- Mounts root component to DOM `#app`
- Handles hot reload lifecycle

#### `events.cljs` — State Management

Contains re-frame event handlers:

- `:app/initialize` — Setup initial app-db
- `:task/add` — Add new task to column
- `:task/move` — Move task between columns
- `:ui/select-task` — Track selected task for drag

#### `subs.cljs` — Subscriptions

Computed state views:

- `:all-columns` — List of column definitions
- `:all-tasks` — All tasks by ID
- `:tasks-by-column` — Tasks grouped by column (derived)
- `:task-by-id` — Single task lookup
- `:selected-task` — Currently selected task

#### `views.cljs` — UI Components

- `board` — Top-level component mixing columns
- `column` — Column container with task cards
- `task-card` — Individual task display
- `add-task-form` — Form to add new tasks
- JS interop helpers for react-beautiful-dnd

#### `public/index.html` — DOM Root

Entry point HTML with:

- `<div id="app">` — Root element for React/Reagent
- `<script src="/js/main.js">` — Compiled ClojureScript bundle

---

## Running Scripts

### Linting

Catch arity errors, undefined symbols, unused variables:

```bash
bash scripts/lint.sh
```

**Output:** List of issues or "✅ Linting passed!"

**When to use:** Before committing, after merging PRs

### Build Verification

Verify release build compiles without errors/warnings:

```bash
bash scripts/build-check.sh
```

**Output:** Success or build errors

**When to use:** Before tagging releases, after major refactors

### Browser REPL

Start watch + REPL connection setup:

```bash
bash scripts/repl-start.sh
```

**When to use:** Daily development workflow

---

## Common Workflows

### Adding a New Task Type

1. **Add event handler** in `src/main/kanban/events.cljs`:

   ```clojure
   (re-frame/reg-event-db
     :task/update
     (fn [db [_ task-id new-data]]
       (update-in db [:tasks task-id] merge new-data)))
   ```

2. **Add subscription** in `src/main/kanban/subs.cljs` if needed

3. **Update UI** in `src/main/kanban/views.cljs`

4. **Test in REPL**:

   ```clojure
   (re-frame.core/dispatch [:task/update "task-1" {:title "Updated"}])
   ```

### Adding a New Component

1. Define in `src/main/kanban/views.cljs` using **Hiccup syntax**:

   ```clojure
   (defn my-component
     "Docstring explaining component."
     []
     [:div.my-component
      [:h2 "Hello ClojureScript"]])
   ```

2. Add to parent component:

   ```clojure
   (defn board []
     [:div
      [my-component]  ;; Use square brackets to invoke components
      ...])
   ```

3. Hot reload automatically applies changes!

### Debugging

**Browser REPL:**

```clojure
;; Check if event dispatched correctly
(re-frame.core/subscribe [:all-tasks]) ; should show updated tasks

;; Inspect app-db directly
(re-frame.core/subscribe [])  ; View entire app state

;; Check what a subscription returns
@(re-frame.core/subscribe [:tasks-by-column])
```

**Console Logging:**

```clojure
(js/console.log "Debug message: " some-var)
```

---

## ClojureScript for React/Redux Developers

### Key Concepts

| React/Redux | ClojureScript | Notes |
|---|---|---|
| `useState` | Re-frame subscriptions | Immutable state subscriptions |
| `useDispatch` | `re-frame/dispatch` | Dispatch actions (events) |
| `useSelector` | `re-frame/subscribe` | Select state slices |
| JSX | Hiccup | `[:div {:class "foo"} "text"]` |
| Functional components | Reagent functions | Return Hiccup vectors |
| `const App = () => <div>...</div>` | `(defn app [] [:div ...])` | Return Hiccup, not JSX |

### Syntax Highlights

```clojure
;; Variables
(def my-var 42)               ; Immutable variable
(let [x 10 y 20] (+ x y))     ; Local binding

;; Functions
(defn add [a b] (+ a b))      ; Named function
(fn [x] (* x 2))              ; Anonymous function

;; Collections
[1 2 3]                        ; Vector (array-like)
{:key "value" :id 1}          ; Map (object-like)
#{1 2 3}                       ; Set (unique values)

;; Immutable updates
(assoc map :key "new")        ; Merge/update map keys
(conj vec 4)                  ; Add to collection
(update-in db [:a :b] inc)    ; Nested update + function

;; Hiccup syntax
[:div                          ; Tag
 {:class "container"           ; Attributes map
  :on-click #(js/alert "hi")} ; Event handler
 "Content here"]              ; Children
```

### Re-frame Pattern vs Redux

**Redux (JavaScript):**

```javascript
// Action
export const addTask = (title) => ({
  type: 'TASK_ADD',
  payload: title
});

// Reducer
function tasksReducer(state = [], action) {
  switch (action.type) {
    case 'TASK_ADD':
      return [...state, {id: Date.now(), title: action.payload}];
    default:
      return state;
  }
}

// Component
function Board() {
  const tasks = useSelector(state => state.tasks);
  const dispatch = useDispatch();
  return (
    <div>
      {tasks.map(t => <TaskCard key={t.id} task={t} />)}
      <button onClick={() => dispatch(addTask("New Task"))}>Add</button>
    </div>
  );
}
```

**Re-frame (ClojureScript):**

```clojure
;; Event handler (replaces action + reducer)
(re-frame/reg-event-db
  :task/add
  (fn [db [_ title]]
    (assoc-in db [:tasks (str "task-" (js/Date.now))]
              {:id (str "task-" (js/Date.now)) :title title})))

;; Subscription (replaces useSelector)
(re-frame/reg-sub
  :all-tasks
  (fn [db _]
    (:tasks db)))

;; Component (replaces React hook component)
(defn board []
  (let [tasks @(re-frame/subscribe [:all-tasks])]
    [:div
     (for [[_ task] tasks]
       ^{:key (:id task)}
       [task-card task])
     [:button {:on-click #(re-frame/dispatch [:task/add "New Task"])}
      "Add Task"]]))
```

---

## Troubleshooting

### Issue: "Cannot find module 'react'"

**Cause:** Dependencies not installed  
**Fix:**

```bash
npm install
```

### Issue: Build errors in watch mode

**Cause:** ClojureScript syntax issue  
**Fix:**

```bash
bash scripts/lint.sh  # Find the specific error
```

Check the file mentioned in the error and refer to `copilot-instructions.md` for syntax rules.

### Issue: Component not rendering

**Cause:** Missing `:display-name` or subscription not wired  
**Fix:**

1. Check that you have `reagent/create-class` components labeled with `:display-name`
2. Verify subscription is being used: `@(re-frame/subscribe [...])`
3. Check browser console for errors

### Issue: REPL not connecting

**Cause:** Watch server not running or browser not reloaded  
**Fix:**

1. Check that `npm run dev` is running (watch mode active)
2. Refresh browser page (`Cmd+R` or `Ctrl+R`)
3. Check browser console for "WebSocket connected" message

---

## IDE Setup (VS Code)

1. Install **Clojure** extension (by Thheller or Borkdude)
2. VS Code will auto-detect shadow-cljs and provide syntax highlighting
3. Optional: Install **Calva** for richer Clojure editing

---

## Next Steps

- [ ] Read [ARCHITECTURE.md](../docs/ARCHITECTURE.md) for state flow diagrams
- [ ] Read [STATE_SHAPE.md](../docs/STATE_SHAPE.md) for app-db structure
- [ ] Review [.github/copilot-instructions.md](../.github/copilot-instructions.md) for code style
- [ ] Implement multi-column drag-and-drop (react-beautiful-dnd integration)
- [ ] Add localStorage persistence layer
- [ ] Setup unit tests (cljs.test + Jest)
- [ ] Add WebSocket for real-time multiplayer sync

---

## Resources

- **Official Docs:**
  - [ClojureScript Guide](https://clojurescript.org/)
  - [Re-frame Documentation](https://github.com/day8/re-frame)
  - [Reagent Documentation](https://reagent-project.github.io/)

- **Learning:**
  - [Clojure for the Brave and True](https://www.braveclojure.com/) (Book, free online)
  - [Re-frame Tutorial](https://github.com/day8/re-frame/blob/master/docs/Introduction.md)
  - [Reagent Examples](https://reagent-project.github.io/)

- **Community:**
  - [ClojureScript Slack](http://clojurians.slack.com/messages/clojurescript)
  - [Stack Overflow**: Tag [clojurescript]

---

**Last Updated:** March 25, 2026  
**For Questions:** See `.github/AGENTS.md` for debugging tips
