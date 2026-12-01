package aoc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Credentials and identity for adventofcode.com.
 *
 * <p>Values come from the environment first, then from files under the data
 * root. Neither is required until a network call is actually made, so cached
 * inputs and solutions can be run offline.
 */
public final class AocConfig {

    public static final String DEFAULT_USER_AGENT =
            "github.com/x1yl/AdventOfCode (AoC Java framework)";

    private final String session;
    private final String userAgent;
    private final Path root;

    private AocConfig(String session, String userAgent, Path root) {
        this.session = session;
        this.userAgent = userAgent;
        this.root = root;
    }

    public static AocConfig load(Path root) {
        String session = firstNonBlank(
                System.getenv("AOC_SESSION"),
                readIfPresent(root.resolve("AocSession")));
        String userAgent = firstNonBlank(
                System.getenv("AOC_USER_AGENT"),
                readIfPresent(root.resolve("UserAgent")),
                DEFAULT_USER_AGENT);
        return new AocConfig(session, userAgent, root);
    }

    public boolean hasSession() {
        return session != null && !session.isBlank();
    }

    public String requireSession() {
        if (!hasSession()) {
            throw new AocException("""
                    No Advent of Code session cookie found.
                    Set the AOC_SESSION environment variable, or put your cookie in %s.
                    Get it from your browser: DevTools -> Application -> Cookies -> adventofcode.com -> session."""
                    .formatted(root.resolve("AocSession")));
        }
        return session;
    }

    public String userAgent() {
        return userAgent;
    }

    private static String readIfPresent(Path path) {
        if (!Files.isRegularFile(path)) {
            return null;
        }
        try {
            byte[] bytes = Files.readAllBytes(path);
            String text = new String(bytes, StandardCharsets.UTF_8);
            if (text.contains("\uFFFD")) {
                // Malformed bytes: treat as missing rather than crashing.
                return null;
            }
            return text.trim();
        } catch (IOException e) {
            throw new AocException("Could not read " + path + ": " + e.getMessage(), e);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}
