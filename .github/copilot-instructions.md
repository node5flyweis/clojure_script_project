# Kanban Board - GitHub Copilot Instructions

## Code Style Guidelines

### Formatting & Indentation
- **Indentation:** Always use 2 spaces for indentation in ClojureScript files (.cljs). Never use tabs.
- **Line Length:** Keep lines under 100 characters where reasonable.
- **Trailing Whitespace:** Remove trailing whitespace from all lines.

### ClojureScript & Reagent Conventions
- **Use Hiccup Syntax:** When writing UI elements, always use Hiccup (vector-based) syntax instead of JSX or React.createElement calls.
  - ✅ Correct: `[:div {:class "container"} "Content"]`
  - ❌ Avoid: `React.createElement('div', {className: 'container'}, 'Content')`

- **Function Definitions:** Always use `defn` for named functions. Avoid anonymous functions (`fn`) in top-level definitions; use them only for internal lambda expressions or closures.
  - ✅ Correct: `(defn handle-click [event] ...)`
  - ❌ Avoid: `(def handle-click (fn [event] ...))`

- **Namespace Imports:** Use full namespace qualification where beneficial for clarity. Prefer `(:require [namespace :as alias])` over `(:require [namespace :refer [name1 name2]])` for large namespaces without star imports.
  - ✅ Correct: `(:require [re-frame.core :as re-frame])` then `(re-frame/dispatch [...])`
  - ❌ Avoid: `(:require [re-frame.core :refer :all])`

- **Component Lifecycle:** When using `reagent/create-class`, always include `:display-name` for debugging support and follow the standard lifecycle pattern: `:component-did-mount`, `:render`, `:component-will-unmount`.

### Re-frame Architecture Rules
- **Unidirectional Data Flow:** All state changes follow the pattern:
  1. **Dispatch:** User action triggers `(re-frame/dispatch [event-key ...data])`
  2. **Event Handler:** `:event-id` handler updates `app-db` (pure function)
  3. **Subscription:** Components subscribe to derived data via `(re-frame/subscribe [:sub-key])`
  4. **Re-render:** Subscription update triggers component re-render

- **Event Naming:** Use kebab-case with domain prefix: `:domain/action` (e.g., `:task/move`, `:ui/select-task`).

- **Subscription Naming:** Use kebab-case, colon-prefix (e.g., `:all-tasks`, `:tasks-by-column`).

- **Pure Handlers:** Event handlers must be pure functions with no side effects (IO, timers, etc.). Use `reg-event-fx` for side effects only.

### JavaScript Interop
- **NPM Packages:** Require JavaScript libraries at the top of the namespace block.
  - ✅ Correct: `(:require ["react-beautiful-dnd" :as dnd])`
  
- **JS Property Access:** Convert camelCase JS properties to kebab-case Clojure style where safe, or use `.-fieldName` accessor syntax for direct properties.
  - ✅ Correct: `(.-value (.-target event))`
  - ❌ Avoid: Unsafe or inconsistent property access patterns

### Commenting & Documentation
- **Docstrings:** Use docstrings for all public functions and components.
  - ✅ Correct:
    ```clojure
    (defn add-task
      "Adds a new task to a column. Returns updated db."
      [db [_ col-id task-data]]
      ...)
    ```

- **Inline Comments:** Use `;` for inline comments explaining non-obvious logic.

## Code Quality

### Linting & Build Verification
- **Pre-commit:** Always run `bash scripts/lint.sh` before committing to catch arity errors, undefined symbols, and unused variables.
- **Build Verification:** Use `bash scripts/build-check.sh` to verify the release build compiles without warnings.
- **Shadow-cljs Watch:** During development, maintain `npm run dev` in a terminal to catch compilation errors in real-time.

### State Management Best Practices
- **Immutability:** Treat `app-db` as immutable. Use `assoc`, `assoc-in`, `update`, `conj` for modifications, never `reset!` individual keys.
- **Derived Data:** Compute expensive transformations in subscriptions (using `:<-` dependencies), not in event handlers.
- **Subscription Layering:** Layer subscriptions to avoid duplicate logic:
  - Low-level: `:all-tasks` (raw db query)
  - Mid-level: `:tasks-by-column` (derived, uses `:<-` on `:all-tasks`)
  - High-level: `:column-stats` (uses `:tasks-by-column`)

### Testing & Validation
- **Clj-kondo Configuration:** This project uses `clj-kondo` for static analysis. Ensure no `clj-kondo` warnings are introduced.
- **REPL Testing:** Use the browser REPL (via `npm run dev` then connect in browser console) to test subscriptions and events:
  ```clojure
  (re-frame.core/subscribe [:all-tasks])
  (re-frame.core/dispatch [:task/add "todo" {:title "Test"}])
  ```

## File Organization

### Directory Structure
- `src/main/kanban/`
  - `core.cljs` — App entry point and initialization
  - `events.cljs` — Re-frame event handlers
  - `subs.cljs` — Re-frame subscriptions
  - `views.cljs` — Reagent components and UI
- `public/` — Static HTML, CSS, JS output
- `docs/` — Architecture, state shape documentation
- `scripts/` — Automation and verification (lint, build, REPL)

## Common Pitfalls to Avoid

1. **Mixing Side Effects in Event Handlers:** Use `reg-event-db` only for pure state updates. Moving logic to `reg-event-fx` when IO/timers are needed.
2. **Overly Complex Subscriptions:** Keep subscriptions focused. Use layering instead of monolithic transforms.
3. **Missing Docstrings:** Document all public functions and components.
4. **Forgetting `:display-name` in Components:** Always include this in `reagent/create-class` for easier debugging.
5. **Hardcoding Magic Values:** Extract configuration to top-level constants or config namespace.

---

**Last Updated:** March 25, 2026  
**Maintained By:** ClojureScript Team
