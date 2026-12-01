package aoc;

import java.util.Locale;

/** Console output with optional ANSI colors. */
public final class Console {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";

    private static boolean color = detectColor();

    private Console() {
    }

    public static void setColor(boolean enabled) {
        color = enabled;
    }

    public static void heading(String text) {
        System.out.println(style(BOLD + CYAN, text));
    }

    public static void info(String text) {
        System.out.println(text);
    }

    public static void success(String text) {
        System.out.println(style(GREEN, text));
    }

    public static void warn(String text) {
        System.out.println(style(YELLOW, text));
    }

    public static void error(String text) {
        System.err.println(style(RED, text));
    }

    public static void dim(String text) {
        System.out.println(style(DIM, text));
    }

    public static void answer(int part, String value) {
        System.out.println(style(BOLD, "Part " + part) + ": " + style(GREEN, value));
    }

    public static void timing(long nanos) {
        System.out.println(style(DIM, "  " + formatDuration(nanos)));
    }

    public static String formatDuration(long nanos) {
        double millis = nanos / 1_000_000.0;
        if (millis < 1.0) {
            return String.format(Locale.ROOT, "%.3f ms", millis);
        }
        if (millis < 1_000.0) {
            return String.format(Locale.ROOT, "%.2f ms", millis);
        }
        return String.format(Locale.ROOT, "%.3f s", millis / 1_000.0);
    }

    /** Human-readable cooldown, e.g. {@code 4m 12s}. */
    public static String formatCooldown(long millis) {
        long totalSeconds = Math.max(0, (millis + 999) / 1000);
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }

    private static String style(String codes, String text) {
        return color ? codes + text + RESET : text;
    }

    private static boolean detectColor() {
        if (System.getenv("NO_COLOR") != null) {
            return false;
        }
        if (System.getenv("TERM") != null && !"dumb".equals(System.getenv("TERM"))) {
            return true;
        }
        if (System.getenv("WT_SESSION") != null) {
            return true;
        }
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        return System.console() != null && !windows;
    }
}
