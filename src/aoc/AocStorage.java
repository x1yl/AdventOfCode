package aoc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * File layout for cached inputs and progress.
 *
 * <pre>
 * src/year2025/Day01/input     cached puzzle input
 * src/year2025/Day01/day.json  attempts and answers
 * </pre>
 *
 * <p>The root defaults to {@code src} when it exists (run from the repo root)
 * or the current directory otherwise (run from {@code src}). Override with
 * {@code -Daoc.root=/some/path}.
 */
public final class AocStorage {

    private final Path root;

    public AocStorage() {
        this(defaultRoot());
    }

    public AocStorage(Path root) {
        this.root = root;
    }

    public static Path defaultRoot() {
        String configured = System.getProperty("aoc.root");
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured);
        }
        Path src = Path.of("src");
        return Files.isDirectory(src) ? src : Path.of(".");
    }

    public Path root() {
        return root;
    }

    public Path dayDir(Puzzle puzzle) {
        return root.resolve("year" + puzzle.year()).resolve(puzzle.dayFolder());
    }

    public Path inputPath(Puzzle puzzle) {
        return dayDir(puzzle).resolve("input");
    }

    public Path statePath(Puzzle puzzle) {
        return dayDir(puzzle).resolve("day.json");
    }

    public boolean hasInput(Puzzle puzzle) {
        return Files.isRegularFile(inputPath(puzzle));
    }

    public String readInput(Puzzle puzzle) {
        try {
            String raw = Files.readString(inputPath(puzzle), StandardCharsets.UTF_8);
            return raw.replace("\r\n", "\n").replace('\r', '\n');
        } catch (IOException e) {
            throw new AocException("Could not read " + inputPath(puzzle) + ": " + e.getMessage(), e);
        }
    }

    public void writeInput(Puzzle puzzle, String input) {
        try {
            String normalized = input == null ? "" : input.replace("\r\n", "\n").replace('\r', '\n');
            writeAtomically(inputPath(puzzle), normalized);
        } catch (IOException e) {
            throw new AocException("Could not write " + inputPath(puzzle) + ": " + e.getMessage(), e);
        }
    }

    public DayState loadState(Puzzle puzzle) {
        Path path = statePath(puzzle);
        if (!Files.isRegularFile(path)) {
            return new DayState();
        }
        try {
            return DayState.fromJson(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            throw new AocException("Could not read " + path + ": " + e.getMessage(), e);
        }
    }

    public void saveState(Puzzle puzzle, DayState state) {
        try {
            writeAtomically(statePath(puzzle), state.toJson());
        } catch (IOException e) {
            throw new AocException("Could not write " + statePath(puzzle) + ": " + e.getMessage(), e);
        }
    }

    private static void writeAtomically(Path target, String content) throws IOException {
        Path directory = target.getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, target.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
