#!/bin/bash

# build-check.sh - Verify shadow-cljs release build integrity
# Usage: bash scripts/build-check.sh

set -o errexit

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

echo "🔨 Building release artifact with shadow-cljs..."

# Check if node_modules exists
if [ ! -d "$PROJECT_ROOT/node_modules" ]; then
  echo "❌ node_modules not found. Run 'npm install' first."
  exit 1
fi

# Change to project root
cd "$PROJECT_ROOT"

# Run shadow-cljs release build
if npx shadow-cljs release app 2>&1; then
  echo "✅ Build successful!"
  echo "📦 Release artifact: $PROJECT_ROOT/public/js/main.js"
  exit 0
else
  echo "❌ Build failed! Check the errors above."
  exit 1
fi
