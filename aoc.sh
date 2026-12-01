#!/usr/bin/env bash
# Run the AoC CLI, rebuilding when sources or the JDK changed.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
stamp="$root/out/aoc/Aoc.class"
needs_build=0

if [ ! -f "$stamp" ] ||
   [ -n "$(find "$root/src" -name '*.java' -newer "$stamp" -print -quit)" ]; then
    needs_build=1
else
    # Built by a newer JDK than the one about to run it (an IDE compile, typically).
    class_major="$(od -An -tu1 -j6 -N2 "$stamp" | awk '{print $1 * 256 + $2}')" || class_major=""
    java_major="$(java -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p' | head -n 1)" || java_major=""
    if [ -n "$class_major" ] && [ -n "$java_major" ] && [ "$class_major" -gt $((java_major + 44)) ]; then
        needs_build=1
    fi
fi

if [ "$needs_build" -eq 1 ]; then
    "$root/build.sh"
fi

exec java "-Daoc.root=$root/src" -cp "$root/out" aoc.Aoc "$@"
