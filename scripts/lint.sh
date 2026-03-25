#!/bin/bash

# lint.sh - Run clj-kondo linting on ClojureScript source files
# Usage: bash scripts/lint.sh

set -o errexit

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
SRC_DIR="$PROJECT_ROOT/src"

echo "🔍 Running clj-kondo linting on $SRC_DIR..."

# Check if clj-kondo is available
if ! command -v clj-kondo &> /dev/null; then
  echo "❌ clj-kondo not found. Install with:"
  echo "   On macOS: brew install clj-kondo"
  echo "   On Linux: https://github.com/clj-kondo/clj-kondo/releases"
  echo "   On Windows: https://github.com/clj-kondo/clj-kondo/releases"
  exit 1
fi

# Run linting
OUTPUT=$(clj-kondo --lint "$SRC_DIR" 2>&1 || true)

if [ -z "$OUTPUT" ]; then
  echo "✅ Linting passed! No issues found."
  exit 0
else
  echo "⚠️  Linting issues detected:"
  echo "$OUTPUT"
  exit 1
fi
