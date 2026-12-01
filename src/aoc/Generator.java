package aoc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Creates the source files and input cache for a new day. */
public final class Generator {

    private final AocStorage storage;
    private final AocService service;

    public Generator(AocStorage storage, AocService service) {
        this.storage = storage;
        this.service = service;
    }

    public void generate(Puzzle puzzle) {
        Path dir = storage.dayDir(puzzle);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new AocException("Could not create " + dir + ": " + e.getMessage(), e);
        }

        String day = puzzle.dayFolder();
        writeIfAbsent(dir.resolve(day + "Part1.java"), partTemplate(puzzle, 1));
        writeIfAbsent(dir.resolve(day + "Part2.java"), partTemplate(puzzle, 2));
        writeIfAbsent(dir.resolve(day + ".java"), dayTemplate(puzzle));

        if (!storage.hasInput(puzzle)) {
            try {
                String input = service.input(puzzle);
                Console.success("Downloaded input (" + input.length() + " characters).");
            } catch (AocException e) {
                Console.warn("Could not download input: " + firstLine(e.getMessage()));
                Console.warn("Set " + storage.root().resolve("AocSession")
                        + " or AOC_SESSION, then run: java aoc.Aoc run "
                        + puzzle.year() + " " + puzzle.day());
            }
        }

        Console.info("Ready: java aoc.Aoc run " + puzzle.year() + " " + puzzle.day());
    }

    private static String firstLine(String text) {
        if (text == null || text.isBlank()) {
            return "unknown error";
        }
        int newline = text.indexOf('\n');
        return (newline < 0 ? text : text.substring(0, newline)).trim();
    }

    private static void writeIfAbsent(Path path, String content) {
        if (Files.exists(path)) {
            Console.dim("Exists: " + path);
            return;
        }
        try {
            Files.writeString(path, content, StandardCharsets.UTF_8);
            Console.success("Created: " + path);
        } catch (IOException e) {
            throw new AocException("Could not write " + path + ": " + e.getMessage(), e);
        }
    }

    private static String partTemplate(Puzzle puzzle, int part) {
        return """
                package %s;

                public class %sPart%d {
                    public static String solve(String input) {
                        // TODO: implement part %d
                        return "";
                    }
                }
                """.formatted(puzzle.packageName(), puzzle.dayFolder(), part, part);
    }

    private static String dayTemplate(Puzzle puzzle) {
        String packageName = puzzle.packageName();
        String day = puzzle.dayFolder();
        return """
                package %s;

                import aoc.Day;

                public class %s implements Day {
                    @Override
                    public String part1(String input) {
                        return %sPart1.solve(input);
                    }

                    @Override
                    public String part2(String input) {
                        return %sPart2.solve(input);
                    }
                }
                """.formatted(packageName, day, day, day);
    }
}
