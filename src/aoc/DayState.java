package aoc;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persisted progress for one puzzle: attempts, the correct answer, and the
 * narrowing bounds learned from "too low"/"too high" responses.
 *
 * <p>Bounds are exclusive: if the server says 100 is too low, then any answer
 * {@code <= 100} is definitely wrong and is never submitted.
 */
public final class DayState {

    /** Advent of Code's cooldown after an incorrect answer. */
    public static final long COOLDOWN_MS = 5 * 60 * 1000L;

    public static final class Part {

        private final List<String> attempts = new ArrayList<>();
        private String correct;
        private BigInteger lowerBound;
        private BigInteger upperBound;

        public List<String> attempts() {
            return List.copyOf(attempts);
        }

        public String correct() {
            return correct;
        }

        public boolean solved() {
            return correct != null;
        }

        public BigInteger lowerBound() {
            return lowerBound;
        }

        public BigInteger upperBound() {
            return upperBound;
        }
    }

    private final Part part1 = new Part();
    private final Part part2 = new Part();
    private long cooldownUntilEpochMs;

    public Part part(int level) {
        return switch (level) {
            case 1 -> part1;
            case 2 -> part2;
            default -> throw new IllegalArgumentException("Part must be 1 or 2, got " + level);
        };
    }

    public boolean solved(int level) {
        return part(level).solved();
    }

    public boolean part1Solved() {
        return part1.solved();
    }

    public long cooldownRemainingMs(long now) {
        return Math.max(0, cooldownUntilEpochMs - now);
    }

    public boolean isDefinitelyWrong(int level, String answer) {
        BigInteger value = asBigInteger(answer);
        if (value == null) {
            return false;
        }
        Part part = part(level);
        if (part.lowerBound != null && value.compareTo(part.lowerBound) <= 0) {
            return true;
        }
        return part.upperBound != null && value.compareTo(part.upperBound) >= 0;
    }

    public String boundsDescription(int level) {
        Part part = part(level);
        if (part.lowerBound == null && part.upperBound == null) {
            return "";
        }
        String low = part.lowerBound == null ? "?" : part.lowerBound.toString();
        String high = part.upperBound == null ? "?" : part.upperBound.toString();
        return "(known range: " + low + " < answer < " + high + ")";
    }

    boolean attempted(int level, String answer) {
        return part(level).attempts.contains(answer);
    }

    void recordAttempt(int level, String answer) {
        Part part = part(level);
        if (!part.attempts.contains(answer)) {
            part.attempts.add(answer);
        }
    }

    void markCorrect(int level, String answer) {
        part(level).correct = answer;
        cooldownUntilEpochMs = 0;
    }

    void applyWrongDirection(int level, Submission.Status status, String answer) {
        BigInteger value = asBigInteger(answer);
        if (value == null) {
            return;
        }
        Part part = part(level);
        if (status == Submission.Status.WRONG_TOO_LOW) {
            part.lowerBound = part.lowerBound == null ? value : part.lowerBound.max(value);
        } else if (status == Submission.Status.WRONG_TOO_HIGH) {
            part.upperBound = part.upperBound == null ? value : part.upperBound.min(value);
        }
    }

    void startCooldown(long now) {
        cooldownUntilEpochMs = now + COOLDOWN_MS;
    }

    String toJson() {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("part1", partToMap(part1));
        root.put("part2", partToMap(part2));
        root.put("cooldownUntilEpochMs", cooldownUntilEpochMs);
        return Json.write(root) + System.lineSeparator();
    }

    static DayState fromJson(String json) {
        Object parsed;
        try {
            parsed = Json.parse(json);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("invalid JSON: " + e.getMessage(), e);
        }
        if (!(parsed instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("expected a JSON object");
        }

        DayState state = new DayState();
        state.readLegacy(map);
        readPart(map.get("part1"), state.part1);
        readPart(map.get("part2"), state.part2);
        if (map.get("cooldownUntilEpochMs") instanceof Number cooldown) {
            state.cooldownUntilEpochMs = cooldown.longValue();
        }
        return state;
    }

    private void readLegacy(Map<?, ?> map) {
        addAttempts(part1, map.get("attempts1"));
        addAttempts(part2, map.get("attempts2"));
        part1.correct = asString(map.get("correct1"));
        part2.correct = asString(map.get("correct2"));
    }

    private static void readPart(Object value, Part part) {
        if (!(value instanceof Map<?, ?> map)) {
            return;
        }
        addAttempts(part, map.get("attempts"));
        String correct = asString(map.get("correct"));
        if (correct != null) {
            part.correct = correct;
        }
        part.lowerBound = asBigInteger(map.get("lowerBound"));
        part.upperBound = asBigInteger(map.get("upperBound"));
    }

    private static void addAttempts(Part part, Object value) {
        if (!(value instanceof List<?> list)) {
            return;
        }
        for (Object item : list) {
            if (item instanceof String attempt && !attempt.isBlank() && !part.attempts.contains(attempt)) {
                part.attempts.add(attempt);
            }
        }
    }

    private static Map<String, Object> partToMap(Part part) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("attempts", new ArrayList<>(part.attempts));
        map.put("correct", part.correct);
        map.put("lowerBound", part.lowerBound == null ? null : part.lowerBound.toString());
        map.put("upperBound", part.upperBound == null ? null : part.upperBound.toString());
        return map;
    }

    private static String asString(Object value) {
        return value instanceof String text && !text.isBlank() ? text : null;
    }

    private static BigInteger asBigInteger(Object value) {
        if (value instanceof String text) {
            return asBigInteger(text);
        }
        if (value instanceof Number number) {
            return BigInteger.valueOf(number.longValue());
        }
        return null;
    }

    private static BigInteger asBigInteger(String value) {
        if (value == null) {
            return null;
        }
        String text = value.trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return new BigInteger(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
