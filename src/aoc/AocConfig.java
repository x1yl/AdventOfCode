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
            if (bytes.length == 0) {
                return null;
            }
            String text = decodeText(bytes);
            if (text == null) {
                return null;
            }
            // Strip BOM/zero-width chars and common accidental wrapping characters.
            text = stripInvisible(text).trim();
            if (text.length() >= 2 && ((text.startsWith("\"") && text.endsWith("\""))
                    || (text.startsWith("'") && text.endsWith("'")))) {
                text = stripInvisible(text.substring(1, text.length() - 1)).trim();
            }
            // Session cookies should be a single token; drop any accidental extra lines.
            int lineEnd = indexOfLineEnd(text);
            if (lineEnd >= 0) {
                text = text.substring(0, lineEnd).trim();
            }
            if (text.toLowerCase(java.util.Locale.ROOT).startsWith("session=")) {
                text = text.substring("session=".length()).trim();
            }
            return text.isEmpty() ? null : text;
        } catch (IOException e) {
            throw new AocException("Could not read " + path + ": " + e.getMessage(), e);
        }
    }

    private static String stripInvisible(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            // Remove BOM/ZW* and other non-printing control chars except whitespace handled by trim().
            if (c == '\uFEFF' || c == '\u200B' || c == '\u200C' || c == '\u200D' || c == '\u2060') {
                continue;
            }
            if (Character.isISOControl(c) && c != '\n' && c != '\r' && c != '\t') {
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    private static int indexOfLineEnd(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n' || c == '\r') {
                return i;
            }
        }
        return -1;
    }

    private static String decodeText(byte[] bytes) {
        // BOM detection first.
        if (bytes.length >= 3 && bytes[0] == (byte) 0xEF && bytes[1] == (byte) 0xBB && bytes[2] == (byte) 0xBF) {
            return new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8).trim();
        }
        if (bytes.length >= 2 && bytes[0] == (byte) 0xFF && bytes[1] == (byte) 0xFE) {
            return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16LE).trim();
        }
        if (bytes.length >= 2 && bytes[0] == (byte) 0xFE && bytes[1] == (byte) 0xFF) {
            return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16BE).trim();
        }

        // Try UTF-8; if it decodes cleanly, use it.
        String utf8 = new String(bytes, StandardCharsets.UTF_8);
        if (!utf8.contains("\uFFFD")) {
            return utf8;
        }

        // Fallback: Windows default encoding can produce UTF-16LE-like files without BOM in some cases,
        // but more commonly the file is just ANSI. Try the platform default as a last resort.
        String fallback = new String(bytes, java.nio.charset.Charset.defaultCharset());
        if (!fallback.contains("\uFFFD")) {
            return fallback;
        }
        return null;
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
