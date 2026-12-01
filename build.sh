#!/usr/bin/env bash
# Compile every Java source under src/ into out/.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$root"

count="$(find src -name '*.java' -type f | wc -l | tr -d ' ')"
if [ "$count" -eq 0 ]; then
    echo "No Java sources found under src/." >&2
    exit 1
fi

rm -rf out
mkdir -p out
find src -name '*.java' -type f -print0 | xargs -0 javac -encoding UTF-8 --release 21 -d out
echo "Compiled $count source file(s) to out"
