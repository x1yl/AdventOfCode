package aoc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Runs one puzzle: load input, execute parts, optionally submit, report. */
public final class Runner {

    public record Options(boolean submit, boolean force, Integer onlyPart, boolean quiet, Path inputFile) {

        public static Options defaults() {
            return new Options(false, false, null, false, null);
        }
    }

    private final AocService service;

    public Runner(AocService service) {
        this.service = service;
    }

    public void run(Puzzle puzzle, Options options) {
        Day day = DayRegistry.load(puzzle);
        DayState state = service.state(puzzle);
        requireSessionIfNeeded(state, options);
        String input = loadInput(puzzle, options);

        if (!options.quiet()) {
            Console.heading("Advent of Code " + puzzle.year() + " - Day " + puzzle.day());
        }

        if (options.onlyPart() == null || options.onlyPart() == 1) {
            runPart(puzzle, day, input, 1, options);
        }
        if (options.onlyPart() == null || options.onlyPart() == 2) {
            runPart(puzzle, day, input, 2, options);
        }
    }

    private void requireSessionIfNeeded(DayState state, Options options) {
        if (!options.submit() || service.hasSession()) {
            return;
        }
        boolean needsSubmission = options.onlyPart() == null
                ? !state.part(1).solved() || !state.part(2).solved()
                : !state.part(options.onlyPart()).solved();
        if (needsSubmission) {
            service.requireSession();
        }
    }

    private String loadInput(Puzzle puzzle, Options options) {
        if (options.inputFile() == null) {
            return service.input(puzzle);
        }
        Path path = options.inputFile();
        if (!Files.isRegularFile(path)) {
            throw new AocException("Input file not found: " + path);
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            return raw.replace("\r\n", "\n").replace('\r', '\n');
        } catch (IOException e) {
            throw new AocException("Could not read input file " + path + ": " + e.getMessage(), e);
        }
    }

    private void runPart(Puzzle puzzle, Day day, String input, int part, Options options) {
        DayState.Part partState = service.state(puzzle).part(part);

        if (partState.solved() && !options.force()) {
            if (options.quiet()) {
                System.out.println(partState.correct());
            } else {
                Console.info("Part " + part + " (cached): " + partState.correct());
            }
            return;
        }

        long start = System.nanoTime();
        String answer;
        try {
            answer = part == 1 ? day.part1(input) : day.part2(input);
        } catch (Exception e) {
            throw new AocException("Part " + part + " failed: " + describe(e), e);
        }
        long elapsed = System.nanoTime() - start;
        answer = answer == null ? "" : answer.trim();

        if (options.quiet()) {
            System.out.println(answer);
        } else {
            Console.answer(part, answer);
            Console.timing(elapsed);
        }

        if (!options.submit()) {
            return;
        }
        if (part == 2 && !options.quiet() && !service.state(puzzle).part1Solved()) {
            Console.warn("Note: part 1 is not marked solved locally; submitting part 2 anyway.");
        }

        report(service.submit(puzzle, part, answer), options);
    }

    private static void report(Submission submission, Options options) {
        if (options.quiet()) {
            boolean noteworthy = submission.wrong()
                    || submission.status() == Submission.Status.COOLDOWN
                    || submission.status() == Submission.Status.LEVEL_LOCKED
                    || submission.status() == Submission.Status.UNKNOWN
                    || submission.status() == Submission.Status.SKIPPED_BOUNDS
                    || submission.status() == Submission.Status.SKIPPED_COOLDOWN
                    || submission.status() == Submission.Status.SKIPPED_EMPTY;
            if (noteworthy) {
                String detail = submission.detail();
                Console.error("Submission " + submission.status()
                        + (detail == null || detail.isBlank() ? "" : ": " + detail));
            }
            return;
        }
        switch (submission.status()) {
            case CORRECT -> Console.success("  Correct - saved to day.json");
            case WRONG_TOO_LOW -> Console.warn("  Too low - cooldown started");
            case WRONG_TOO_HIGH -> Console.warn("  Too high - cooldown started");
            case WRONG -> Console.warn("  Incorrect - cooldown started");
            case COOLDOWN -> Console.warn("  Server cooldown - try again later");
            case ALREADY_SOLVED -> Console.info("  Already solved on adventofcode.com");
            case LEVEL_LOCKED -> Console.warn("  Session invalid or level locked");
            case UNKNOWN -> Console.warn("  Unrecognised server response");
            case SKIPPED_ALREADY_SOLVED -> Console.info("  Submission skipped: already solved locally");
            case SKIPPED_DUPLICATE -> Console.info("  Submission skipped: duplicate answer");
            case SKIPPED_COOLDOWN -> Console.warn("  Submission skipped: " + submission.detail());
            case SKIPPED_BOUNDS -> Console.warn("  Submission skipped: " + submission.detail());
            case SKIPPED_EMPTY -> Console.warn("  Submission skipped: answer is empty");
        }
        if (submission.wrong() && submission.detail() != null && !submission.detail().isBlank()) {
            Console.dim("  " + submission.detail());
        }
    }

    private static String describe(Exception e) {
        String message = e.getMessage();
        String base = e.getClass().getSimpleName() + (message == null || message.isBlank() ? "" : ": " + message);
        StackTraceElement loc = location(e);
        if (loc == null) {
            return base;
        }
        String where = loc.getClassName() + "." + loc.getMethodName();
        if (loc.getFileName() != null && loc.getLineNumber() > 0) {
            where += "(" + loc.getFileName() + ":" + loc.getLineNumber() + ")";
        } else if (loc.getFileName() != null) {
            where += "(" + loc.getFileName() + ")";
        }
        return base + " at " + where;
    }

    private static StackTraceElement location(Throwable e) {
        StackTraceElement[] trace = e.getStackTrace();
        if (trace == null || trace.length == 0) {
            return null;
        }
        StackTraceElement firstNonJava = null;
        for (StackTraceElement el : trace) {
            String cls = el.getClassName();
            if (cls.startsWith("year")) {
                return el;
            }
            if (firstNonJava == null
                    && !cls.startsWith("java.")
                    && !cls.startsWith("javax.")
                    && !cls.startsWith("jdk.")
                    && !cls.startsWith("sun.")
                    && !cls.startsWith("aoc.")) {
                firstNonJava = el;
            }
        }
        if (firstNonJava != null) {
            return firstNonJava;
        }
        for (StackTraceElement el : trace) {
            if (!el.getClassName().startsWith("aoc.")) {
                return el;
            }
        }
        return trace[0];
    }
}
