package aoc;

import java.util.List;

/** Minimal input helpers. */
public final class Inputs {

    private Inputs() {
    }

    /** Splits input into lines. Returns an empty list for null or empty input. */
    public static List<String> lines(String input) {
        if (input == null || input.isEmpty()) {
            return List.of();
        }
        return input.lines().toList();
    }
}
