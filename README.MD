# Advent of Code: Java Framework

A small Java 21 harness for Advent of Code. A single command-line tool fetches
and caches puzzle input, runs your solution and submits the answer on request.
No external dependencies are required beyond a JDK.

## Requirements

JDK 21 or newer.

## Setup

Two optional files are read from `src/`. Both are gitignored, so credentials are
never committed.

```bash
echo "your_session_cookie_here" > src/AocSession
echo "github.com/you/repo by you@example.com" > src/UserAgent
```

`AocSession` holds the `session` cookie value for
[adventofcode.com](https://adventofcode.com). Sign in and copy the cookie from
the browser developer tools (Application → Cookies). It is only required to
download input and to submit answers; a day whose input is already cached runs
without it.

`UserAgent` identifies your client, as requested by the Advent of Code
automation guidelines.

Alternatively, set the `AOC_SESSION` and `AOC_USER_AGENT` environment variables.

## Solving a puzzle

The example below uses 2026 Day 1.

### 1. Generate the day

```bash
./aoc.ps1 generate 2026 1      # ./aoc.sh on macOS / Linux
```

This creates the day's source files and downloads the puzzle input.

```
src/year2026/Day01/
├── Day01.java         ← wiring; no changes required
├── Day01Part1.java    ← part 1
├── Day01Part2.java    ← part 2
├── input              ← cached puzzle input
└── day.json           ← created on first run
```

### 2. Implement `solve`

Each part is a single static method, `String solve(String input)`. It receives
the puzzle input and returns the answer; output formatting, timing and
submission are handled by the framework.

```java
package year2026.Day01;

import aoc.Inputs;

public class Day01Part1 {
    public static String solve(String input) {
        long total = 0;
        for (String line : Inputs.lines(input)) {
            if (!line.isBlank()) {
                total += Long.parseLong(line.trim());
            }
        }
        return String.valueOf(total);
    }
}
```

`Day01.java` already delegates `part1` and `part2` to these classes, so no
further wiring is necessary. A part that is not yet implemented must return an
empty string; blank answers are never submitted.

### 3. Run the day

```bash
./aoc.ps1 run 2026 1
```

```
Advent of Code 2026 - Day 1
Part 1: 236505828
  3.72 ms
Part 2:
```

There is no separate build step. The launcher compiles the sources when they are
newer than the compiled output, or when the output was produced by a newer JDK
than the one used to execute it, as happens after an IDE build.

### Verify against the sample input

The example input from the puzzle page is the quickest way to confirm the
implementation. Save it beside the day and pass it with `--input`:

```bash
./aoc.ps1 run 2026 1 --input src/year2026/Day01/sample
```

`--input` recomputes from scratch, ignores any cached answer and never submits.

### Submit the answer

```bash
./aoc.ps1 run 2026 1 --submit
```

Submission is opt-in. An answer is skipped when the part is already solved,
already submitted, inside an active cooldown, or outside the "too low"/"too
high" bounds recorded from earlier attempts. An incorrect answer starts the
five-minute cooldown; a correct one is stored, so part 2 can be submitted
immediately.

## Commands

| Command | Description |
| --- | --- |
| `generate <year> <day>` | Create the source files and download the input |
| `run <year> <day>` | Run one day |
| `run <year>` | Run every day that exists |
| `today` | Run today's puzzle (December only, US Eastern) |
| `status <year> [day]` | Show solved and attempted state |
| `help` | Show usage |

## Options

| Option | Effect |
| --- | --- |
| `--submit` | Send answers to adventofcode.com (off by default) |
| `--input <file>` | Use another input file; implies `--force` and disables `--submit` |
| `--part <1\|2>` | Run only one part |
| `--force` | Recompute even when the answer is cached |
| `--quiet` | Print only the answers |
| `--no-color` | Disable ANSI colours |

The `--part=2` and `--input=file` forms are also accepted.

## Behaviour

- `day.json` records attempts, the correct answer and any bounds for each day,
  so solved days are neither recomputed nor resubmitted.
- Inputs are cached in `input` and reused. Delete the file to download a fresh
  copy.
- No network request is made until one is required, so cached days run offline.
- Days are discovered by convention: a public class `yearYYYY.DayDD.DayDD` with
  a public no-argument constructor implementing `aoc.Day`. It may be created
  manually instead of using `generate`.
- Data is stored under `src/` by default; override with `-Daoc.root=<path>`.

## Included examples

Solutions for 2025 Days 1–5 are included as reference. `./aoc.ps1 run 2025`
runs all of them.

## License

MIT. See [LICENSE](LICENSE).
