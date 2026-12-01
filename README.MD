# Advent of Code — Java Framework

A small, dependency-free Java 21 framework for solving Advent of Code puzzles.
One CLI fetches and caches inputs, runs your solutions, tracks attempts, and
submits answers only when you explicitly ask it to.

The 2025 solutions for Days 1–5 are included as working examples.

## Highlights

- **One entry point** — `java aoc.Aoc run 2025 5`; no per-day `main` boilerplate
- **Convention-based discovery** — a day is just `year2025.Day05.Day05 implements aoc.Day`
- **Offline-friendly** — inputs are cached, so solutions run without a network connection
- **Opt-in submission** — nothing is sent to adventofcode.com unless you pass `--submit`
- **Correct cooldowns** — the 5-minute wait is applied after *wrong* answers, not after correct ones
- **Submission guard rails** — skips solved parts, duplicate answers, active cooldowns, and answers already ruled out by known bounds
- **Legacy-friendly** — existing `day.json` files are read and migrated automatically
- **Dependency-free internals** — a small JSON codec and atomic state writes, no Maven/Gradle downloads
- **Sample testing** — `--input path/to/sample.txt` runs a different input without submitting
- **Build scripts** — PowerShell and Bash wrappers with JDK discovery

## Requirements

- JDK 21 or newer

## Quick start

```bash
# Compile everything
./build.ps1          # Windows PowerShell
./build.sh           # macOS / Linux

# Run a day
./aoc.ps1 run 2025 5
./aoc.sh  run 2025 5
```

Or invoke Java directly:

```bash
java -cp out aoc.Aoc run 2025 5
```

> If PowerShell blocks local scripts, run them with
> `powershell -ExecutionPolicy Bypass -File .\aoc.ps1 run 2025 5`.

## Setup

Inputs and submissions need your Advent of Code session cookie.

1. **Session cookie** — create `src/AocSession` containing only the cookie value:

   ```bash
   echo "your_session_cookie_here" > src/AocSession
   ```

   Or set the `AOC_SESSION` environment variable. To find the cookie, log in to
   [adventofcode.com](https://adventofcode.com), open DevTools (F12) →
   Application/Storage → Cookies → `adventofcode.com` → copy `session`.

2. **User agent** — create `src/UserAgent` with a description of you and this project:

   ```bash
   echo "github.com/username/project by you@example.com" > src/UserAgent
   ```

   Or set `AOC_USER_AGENT`. Advent of Code asks automated clients to identify
   themselves, so please keep this accurate.

Neither value is required until a network call is actually made. Cached inputs
and already-downloaded days work offline.

## Commands

| Command | Description |
| --- | --- |
| `java aoc.Aoc today` | Run today's puzzle (December only, US Eastern time) |
| `java aoc.Aoc run <year> <day>` | Run one day |
| `java aoc.Aoc run <year>` | Run every day that has a solution class |
| `java aoc.Aoc generate <year> <day>` | Create templates and download the input |
| `java aoc.Aoc status <year> [day]` | Show solved/attempted state |
| `java aoc.Aoc help` | Show usage |

### Options

| Option | Effect |
| --- | --- |
| `--submit` | Send answers to adventofcode.com (off by default) |
| `--force` | Recompute even if a correct answer is cached |
| `--part <1\|2>` | Run only one part |
| `--input <file>` | Use another input file (implies `--force`, disables `--submit`) |
| `--quiet` | Print only answers (useful for scripting one day) |
| `--no-color` | Disable ANSI colors |

### Examples

```bash
# Solve and print both parts, no submission
java aoc.Aoc run 2025 3

# Solve and submit
java aoc.Aoc run 2025 3 --submit

# Try a sample input without touching cached state or the network
java aoc.Aoc run 2025 3 --input samples/day03.txt

# Only part 2
java aoc.Aoc run 2025 3 --part 2

# Recompute a day that is already solved
java aoc.Aoc run 2025 3 --force

# Progress for a whole year
java aoc.Aoc status 2025
```

## Project structure

```
src/
├── aoc/                          # Framework
│   ├── Aoc.java                  # CLI entry point
│   ├── Day.java                  # Solution interface
│   ├── DayRegistry.java          # Loads yearYYYY.DayDD.DayDD by convention
│   ├── Puzzle.java               # Year/day value type
│   ├── Runner.java               # Run + report + submit orchestration
│   ├── Generator.java            # Template/input generator
│   ├── AocClient.java            # HTTP client
│   ├── AocService.java           # Input, state, and submission policy
│   ├── AocStorage.java           # File layout, atomic writes
│   ├── AocConfig.java            # Session and user agent
│   ├── DayState.java             # Attempts, answers, bounds, cooldown
│   ├── Submission.java           # Parsed submission outcome
│   ├── Json.java                 # Minimal JSON reader/writer
│   ├── Html.java                 # Response text extraction
│   ├── Inputs.java               # Shared parsing helpers
│   └── Console.java              # Colored output and timing
├── AocSession                    # Your cookie (gitignored)
├── UserAgent                     # Your user agent
└── year2025/
    └── Day01/
        ├── Day01.java            # implements aoc.Day
        ├── Day01Part1.java       # static solve(String)
        ├── Day01Part2.java       # static solve(String)
        ├── input                 # cached input (gitignored)
        └── day.json              # progress (gitignored)
```

## Adding a day

```bash
java aoc.Aoc generate 2025 6
```

This creates:

- `year2025/Day06/Day06Part1.java`
- `year2025/Day06/Day06Part2.java`
- `year2025/Day06/Day06.java` (the `aoc.Day` adapter)
- `year2025/Day06/input` if a session is configured

Implement `solve` in the part files, then run:

```bash
java aoc.Aoc run 2025 6 --submit
```

If you prefer to create files manually, the only requirement is a public class
named `yearYYYY.DayDD.DayDD` with a public no-argument constructor that
implements `aoc.Day`.

## How submissions work

Submission is deliberately explicit. With `--submit`, the framework:

1. Skips a part that already has a correct answer in `day.json`
2. Skips an answer that was already submitted for that part
3. Skips while a cooldown from a previous wrong answer is active
4. Skips numeric answers outside the bounds learned from "too low"/"too high"
5. Sends the answer, then records the outcome

After a **wrong** answer, the framework starts a 5-minute cooldown. After a
**correct** answer, it records the answer and clears the cooldown, so part 2 can
be submitted immediately.

The server is always authoritative: if a part was solved on the website but not
locally, submitting part 2 is still attempted.

`day.json` looks like this:

```json
{
  "part1": {
    "attempts": ["42"],
    "correct": "42",
    "lowerBound": null,
    "upperBound": null
  },
  "part2": {
    "attempts": [],
    "correct": null,
    "lowerBound": "100",
    "upperBound": "200"
  },
  "cooldownUntilEpochMs": 0
}
```

Older files containing `attempts1`, `attempts2`, `correct1`, and `correct2` are
still read correctly.

## Offline use and data location

By default, data lives next to the solutions under `src/`. If you run the CLI
from inside `src/`, it uses the current directory instead. Override the root
explicitly with:

```bash
java -Daoc.root=/path/to/data -cp out aoc.Aoc run 2025 5
```

Inputs are cached in `yearYYYY/DayDD/input` and reused forever. Delete that file
to force a fresh download.

## Building manually

```bash
mkdir -p out
find src -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out
java -cp out aoc.Aoc help
```

The provided scripts are thin wrappers around the same command. The PowerShell
scripts locate a JDK via `JAVA_HOME`, `PATH`, or common install locations.

## Automation compliance

This framework follows the [Advent of Code automation guidelines](https://www.reddit.com/r/adventofcode/wiki/faqs/automation):

- Inputs are downloaded once and cached locally
- Submissions are opt-in and never retried automatically
- A 5-minute cooldown is enforced after incorrect answers
- Duplicate answers are not resubmitted
- A descriptive `User-Agent` is sent

## Included solutions

- 2025 Day 1 — Secret Entrance
- 2025 Day 2 — Gift Shop
- 2025 Day 3 — Lobby
- 2025 Day 4 — Printing Department
- 2025 Day 5 — Cafeteria

## License

MIT — see [LICENSE](LICENSE).
