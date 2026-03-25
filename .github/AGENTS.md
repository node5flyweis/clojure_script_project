# Available Agents & Skills

This document lists custom agents and skills available for this ClojureScript Kanban project.

## Built-In Agents

### Explore Agent

**Purpose:** Fast read-only codebase exploration and Q&A  
**Usage:** Run `runSubagent` with name "Explore" for quick searches, file content analysis, or architecture questions  
**Throughness Options:**

- `quick` — Search within 1-2 files, surface-level analysis
- `medium` — Search across multiple files, moderate analysis depth
- `thorough` — Complete codebase exploration, deep analysis

**Example:**

```
User: "Are there any event handlers that modify task state?"
Agent: "Explore: quick — Find event handlers in events.cljs that update :tasks"
```

## Custom Scripts & Tools

### lint.sh

**Purpose:** Run `clj-kondo` static analysis on source code  
**Command:** `bash scripts/lint.sh`  
**Outputs:** Errors/warnings with line numbers  
**When to Use:** Before committing, after merging PRs, or when code quality is in question

### build-check.sh

**Purpose:** Verify shadow-cljs release build integrity without starting watch  
**Command:** `bash scripts/build-check.sh`  
**Outputs:** Build success/failure, artifact path  
**When to Use:** Before tagging releases, after major refactors

### repl-start.sh

**Purpose:** Start shadow-cljs watch + browser REPL  
**Command:** `bash scripts/repl-start.sh`  
**Outputs:** Watch server startup logs, REPL connection URL  
**When to Use:** Daily development workflow

## Re-frame Architecture Patterns

### Event Dispatch Pattern

**File:** `src/main/kanban/events.cljs`  
**Pattern:**

```clojure
(re-frame/reg-event-db
  :task/move
  (fn [db [_ ...args]]
    ;; Pure function: db -> db'
    ))
```

**Skills:** Use when adding new state mutations

### Subscription Derivation Pattern

**File:** `src/main/kanban/subs.cljs`  
**Pattern:**

```clojure
(re-frame/reg-sub
  :tasks-by-column
  :<- [:all-tasks]
  :<- [:all-columns]
  (fn [[tasks columns] _]
    ;; Compute derived state
    ))
```

**Skills:** Use when adding new data views

### Reagent Component Pattern

**File:** `src/main/kanban/views.cljs`  
**Pattern:**

```clojure
(defn component-name
  "Docstring explaining component."
  []
  [:div
   [:h1 "Hiccup syntax"]])
```

**Skills:** Use when adding new UI elements

## Debugging & Troubleshooting

### Browser REPL Access

1. Run `npm run dev` to start watch server
2. Open <http://localhost:8020> in browser
3. Open browser DevTools console (F12)
4. You should see a connection message
5. Evaluate ClojureScript directly: `(re-frame.core/subscribe [:all-tasks])`

### Common Issues

- **"Cannot find module 'react'"** → Run `npm install` first, ensure node_modules/ populated
- **Build errors** → Run `bash scripts/lint.sh` to identify arity or undefined symbol issues
- **Component not rendering** → Check `:display-name` in `create-class`, verify subscription is wired

## Future Enhancements

- [ ] Add clj-test configuration file
- [ ] Create Figwheel REPL setup guide
- [ ] Implement localStorage persistence layer
- [ ] Add WebSocket multiplayer sync

---

**Last Updated:** March 25, 2026
