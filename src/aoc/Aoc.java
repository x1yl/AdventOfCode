package aoc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Command-line entry point. */
public final class Aoc {

    public static void main(String[] args) {
        int exitCode;
        try {
            exitCode = new Aoc().execute(args);
        } catch (AocException e) {
            Console.error(e.getMessage());
            exitCode = 1;
        } catch (Exception e) {
            Console.error("Unexpected error: " + e);
            e.printStackTrace();
            exitCode = 1;
        }
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private AocStorage storage;
    private AocService service;

    int execute(String[] args) {
        if (args.length == 0) {
            printHelp();
            return 0;
        }

        String command = args[0];
        List<String> rest = new ArrayList<>(List.of(args).subList(1, args.length));

        return switch (command) {
            case "help", "-h", "--help" -> {
                printHelp();
                yield 0;
            }
            case "today" -> {
                Parsed parsed = parse(rest);
                requireNoPositionals(parsed, "today");
                new Runner(service()).run(Puzzle.today(), parsed.options().toRunner());
                yield 0;
            }
            case "run" -> run(rest);
            case "generate" -> generate(rest);
            case "status" -> status(rest);
            default -> throw new AocException("Unknown command: " + command + ". Run 'java aoc.Aoc help'.");
        };
    }

    private int run(List<String> args) {
        Parsed parsed = parse(args);
        List<String> positionals = parsed.positionals();

        if (positionals.size() == 2) {
            Puzzle puzzle = new Puzzle(parseInt(positionals.get(0), "year"), parseInt(positionals.get(1), "day"));
            new Runner(service()).run(puzzle, parsed.options().toRunner());
            return 0;
        }
        if (positionals.size() == 1) {
            if (parsed.options().inputFile() != null) {
                throw new AocException("--input can only be used with a single day.");
            }
            if (parsed.options().quiet()) {
                throw new AocException("--quiet can only be used with a single day.");
            }
            return runYear(parseInt(positionals.get(0), "year"), parsed.options());
        }
        throw new AocException("Usage: java aoc.Aoc run <year> <day> [options]");
    }

    private int runYear(int year, Options options) {
        int found = 0;
        int failed = 0;
        for (int day = 1; day <= Puzzle.LAST_DAY; day++) {
            Puzzle puzzle = new Puzzle(year, day);
            if (!DayRegistry.exists(puzzle)) {
                continue;
            }
            found++;
            try {
                new Runner(service()).run(puzzle, options.toRunner());
            } catch (AocException e) {
                Console.error(puzzle + ": " + e.getMessage());
                failed++;
            }
        }

        if (found == 0) {
            throw new AocException("No solutions found for year " + year + ".");
        }
        if (!options.quiet()) {
            Console.info("");
            Console.info("Ran " + found + " day(s)" + (failed == 0 ? "." : ", " + failed + " failed."));
        }
        return failed == 0 ? 0 : 1;
    }

    private int generate(List<String> args) {
        Parsed parsed = parse(args);
        requirePositionals(parsed, 2, "generate <year> <day>");
        Puzzle puzzle = new Puzzle(
                parseInt(parsed.positionals().get(0), "year"),
                parseInt(parsed.positionals().get(1), "day"));
        new Generator(storage(), service()).generate(puzzle);
        return 0;
    }

    private int status(List<String> args) {
        Parsed parsed = parse(args);
        List<String> positionals = parsed.positionals();

        if (positionals.size() == 1) {
            printYearStatus(parseInt(positionals.get(0), "year"));
            return 0;
        }
        if (positionals.size() == 2) {
            Puzzle puzzle = new Puzzle(parseInt(positionals.get(0), "year"), parseInt(positionals.get(1), "day"));
            printStatus(puzzle);
            return 0;
        }
        throw new AocException("Usage: java aoc.Aoc status <year> [day]");
    }

    private void printYearStatus(int year) {
        boolean found = false;
        for (int day = 1; day <= Puzzle.LAST_DAY; day++) {
            Puzzle puzzle = new Puzzle(year, day);
            if (!Files.isDirectory(storage().dayDir(puzzle))) {
                continue;
            }
            found = true;
            printStatus(puzzle);
        }
        if (!found) {
            throw new AocException("No day folders found for year " + year + ".");
        }
    }

    private void printStatus(Puzzle puzzle) {
        DayState state = service().state(puzzle);
        System.out.printf("%d Day %02d   part 1: %-26s part 2: %s%n",
                puzzle.year(),
                puzzle.day(),
                describePart(state.part(1)),
                describePart(state.part(2)));
    }

    private static String describePart(DayState.Part part) {
        if (part.solved()) {
            return "solved " + part.correct();
        }
        if (part.attempts().isEmpty()) {
            return "pending";
        }
        int attempts = part.attempts().size();
        return attempts + " attempt" + (attempts == 1 ? "" : "s");
    }

    private AocStorage storage() {
        if (storage == null) {
            storage = new AocStorage();
        }
        return storage;
    }

    private AocService service() {
        if (service == null) {
            service = new AocService(AocConfig.load(storage().root()), storage());
        }
        return service;
    }

    private record Options(boolean submit, boolean force, Integer part, boolean quiet, Path inputFile) {

        Runner.Options toRunner() {
            return new Runner.Options(submit, force, part, quiet, inputFile);
        }
    }

    private record Parsed(List<String> positionals, Options options) {
    }

    private static Parsed parse(List<String> args) {
        boolean submit = false;
        boolean force = false;
        boolean quiet = false;
        Integer part = null;
        Path inputFile = null;
        List<String> positionals = new ArrayList<>();

        for (int i = 0; i < args.size(); i++) {
            String arg = args.get(i);
            switch (arg) {
                case "--submit" -> submit = true;
                case "--force" -> force = true;
                case "--quiet" -> quiet = true;
                case "--no-color" -> Console.setColor(false);
                case "--part" -> part = parsePart(requireValue(args, ++i, "--part"));
                case "--input" -> inputFile = Path.of(requireValue(args, ++i, "--input"));
                default -> {
                    if (arg.startsWith("--part=")) {
                        part = parsePart(arg.substring("--part=".length()));
                    } else if (arg.startsWith("--input=")) {
                        inputFile = Path.of(arg.substring("--input=".length()));
                    } else if (arg.startsWith("-")) {
                        throw new AocException("Unknown option: " + arg);
                    } else {
                        positionals.add(arg);
                    }
                }
            }
        }

        // A custom input is almost always a sample: never submit it, and always recompute.
        if (inputFile != null) {
            submit = false;
            force = true;
        }

        return new Parsed(List.copyOf(positionals), new Options(submit, force, part, quiet, inputFile));
    }

    private static String requireValue(List<String> args, int index, String option) {
        if (index >= args.size()) {
            throw new AocException("Missing value for " + option);
        }
        return args.get(index);
    }

    private static int parsePart(String value) {
        int part = parseInt(value, "part");
        if (part != 1 && part != 2) {
            throw new AocException("--part must be 1 or 2, got " + value);
        }
        return part;
    }

    private static int parseInt(String value, String label) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new AocException("Invalid " + label + ": " + value);
        }
    }

    private static void requireNoPositionals(Parsed parsed, String command) {
        if (!parsed.positionals().isEmpty()) {
            throw new AocException(command + " does not take positional arguments.");
        }
    }

    private static void requirePositionals(Parsed parsed, int count, String usage) {
        if (parsed.positionals().size() != count) {
            throw new AocException("Usage: java aoc.Aoc " + usage);
        }
    }

    private static void printHelp() {
        System.out.println("""
                Advent of Code runner

                Usage:
                  java aoc.Aoc today [options]
                  java aoc.Aoc run <year> <day> [options]
                  java aoc.Aoc run <year> [options]
                  java aoc.Aoc generate <year> <day>
                  java aoc.Aoc status <year> [day]
                  java aoc.Aoc help

                Options:
                  --submit         Submit answers to adventofcode.com (off by default)
                  --force          Recompute even when an answer is cached
                  --part <1|2>     Run only one part
                  --input <file>   Use a different input file (implies --force, disables --submit)
                  --quiet          Print only answers
                  --no-color       Disable ANSI colors

                Examples:
                  java aoc.Aoc today
                  java aoc.Aoc run 2025 5
                  java aoc.Aoc run 2025 5 --submit
                  java aoc.Aoc run 2025 1 --input sample.txt
                """);
    }
}
