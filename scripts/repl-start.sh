#!/bin/bash

# repl-start.sh - Start shadow-cljs watch mode with browser REPL
# Usage: bash scripts/repl-start.sh

set -o errexit

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

echo "🚀 Starting shadow-cljs watch mode..."
echo ""
echo "📋 Setup Instructions:"
echo "  1. Keep this terminal running"
echo "  2. Open http://localhost:8020 in your browser"
echo "  3. Open DevTools (F12) and go to Console tab"
echo "  4. You should see a connection message confirming REPL is connected"
echo ""
echo "💡 Example REPL Commands:"
echo "  (re-frame.core/subscribe [:all-tasks])"
echo "  (re-frame.core/dispatch [:task/add \"todo\" {:title \"New task\"}])"
echo ""
echo "📡 Server Details:"
echo "  Host: localhost"
echo "  Port: 8020"
echo "  REPL: WebSocket (auto-connected via browser)"
echo ""
echo "———————————————————————————————————————————————"
echo ""

# Check if node_modules exists
if [ ! -d "$PROJECT_ROOT/node_modules" ]; then
  echo "❌ node_modules not found. Run 'npm install' first."
  exit 1
fi

# Change to project root
cd "$PROJECT_ROOT"

# Run shadow-cljs watch
npx shadow-cljs watch app

