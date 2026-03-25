# Real-Time Collaborative Kanban Board

A production-ready ClojureScript + Reagent + Re-frame kanban board with drag-and-drop task management.

## Quick Start

```bash
# 1. Install dependencies
npm install

# 2. Start development server with hot reload
npm run dev

# 3. Open browser to http://localhost:8020
```

The app will automatically reload when you save files in `src/`.

## Using the Browser REPL

While `npm run dev` is running:

1. Open DevTools (`F12`)
2. Go to **Console** tab
3. You should see: `shadow-cljs: WebSocket connected`
4. Evaluate ClojureScript:

   ```clojure
   (re-frame.core/subscribe [:all-tasks])
   (re-frame.core/dispatch [:task/add "todo" {:title "New task"}])
   ```

## Project Structure

```
src/main/kanban/
├── core.cljs      # App entry point
├── events.cljs    # Re-frame event handlers
├── subs.cljs      # Re-frame subscriptions
└── views.cljs     # Reagent UI components

public/
├── index.html     # DOM root
└── style.css      # Styling

docs/
├── ARCHITECTURE.md  # Design patterns
└── STATE_SHAPE.md   # App-db structure

instructions/
└── README.md      # Detailed setup guide (React/Redux devs)

scripts/
├── lint.sh        # Run clj-kondo linting
├── build-check.sh # Verify release build
└── repl-start.sh  # Start watch + REPL

.github/
├── copilot-instructions.md  # Code style for Copilot
└── AGENTS.md                # Available custom agents
```

## Commands

### Development

```bash
npm run dev                    # Start watch mode + dev server
bash scripts/repl-start.sh     # Alternative: start watch + REPL
```

### Building

```bash
npm run release                # Build optimized release
bash scripts/build-check.sh    # Verify release build compiles
```

### Quality Assurance

```bash
bash scripts/lint.sh           # Run clj-kondo linting
```

## Documentation

- **[Setup Guide](instructions/README.md)** — Detailed setup for React/Redux developers
- **[Architecture](docs/ARCHITECTURE.md)** — Re-frame event-driven patterns
- **[State Shape](docs/STATE_SHAPE.md)** — App-db structure reference
- **[Code Style](​.github/copilot-instructions.md)** — Copilot & team conventions
- **[Agents & Skills](.github/AGENTS.md)** — Available custom agents

## Key Features

✅ **Working Kanban Board**

- Three columns: To Do, In Progress, Done
- Drag-and-drop task management (react-beautiful-dnd)
- Add new tasks via form
- Real-time re-rendering

✅ **ClojureScript Patterns**

- Unidirectional data flow (Re-frame)
- Immutable state management
- Reagent components with Hiccup syntax
- Hot reload with browser REPL

✅ **Developer Experience**

- Shadow-cljs watch mode with live reload
- Browser REPL for interactive development
- Linting via clj-kondo (catch errors early)
- Copilot instructions for consistent code style

## Technologies

- **ClojureScript** — Functional programming for JavaScript
- **Reagent** — React wrapper leveraging Clojure
- **Re-frame** — Event-driven state management
- **Shadow-cljs** — Modern build tool with hot reload
- **react-beautiful-dnd** — Drag-and-drop library

## Next Steps

1. Run `npm install && npm run dev`
2. Open <http://localhost:8020>
3. Drag tasks between columns
4. Add new tasks via form
5. Read [ARCHITECTURE.md](docs/ARCHITECTURE.md) to understand the event flow
6. Explore Browser REPL to experiment with state

## Troubleshooting

**Issue:** Build errors in watch mode

```bash
bash scripts/lint.sh  # Check for syntax errors
```

**Issue:** Browser not connecting to REPL

1. Ensure `npm run dev` is running
2. Refresh browser page (`Ctrl+R`)
3. Check browser console for "WebSocket connected"

For detailed troubleshooting, see [instructions/README.md](instructions/README.md#troubleshooting).

## Resources

- [ClojureScript Guide](https://clojurescript.org/)
- [Re-frame Documentation](https://github.com/day8/re-frame)
- [Reagent Tutorials](https://reagent-project.github.io/)
- [Clojure for the Brave and True](https://www.braveclojure.com/)

---

**Built with ❤️ using ClojureScript**  
**Last Updated:** March 25, 2026
