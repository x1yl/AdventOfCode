#!/usr/bin/env bash
# Run the AoC CLI, building first if needed.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [ ! -f "$root/out/aoc/Aoc.class" ] ||
   [ -n "$(find "$root/src" -name '*.java' -newer "$root/out/aoc/Aoc.class" -print -quit)" ]; then
    "$root/build.sh"
fi

exec java "-Daoc.root=$root/src" -cp "$root/out" aoc.Aoc "$@"
