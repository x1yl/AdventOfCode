package aoc;

import java.util.Locale;

/** Outcome of a submission, whether it reached the network or was skipped locally. */
public record Submission(String answer, Status status, String detail) {

    public enum Status {
        CORRECT,
        WRONG_TOO_LOW,
        WRONG_TOO_HIGH,
        WRONG,
        COOLDOWN,
        ALREADY_SOLVED,
        LEVEL_LOCKED,
        UNKNOWN,
        SKIPPED_ALREADY_SOLVED,
        SKIPPED_DUPLICATE,
        SKIPPED_COOLDOWN,
        SKIPPED_BOUNDS,
        SKIPPED_EMPTY
    }

    public static Submission skipped(Status status, String answer, String detail) {
        return new Submission(answer, status, detail);
    }

    static Submission parse(String answer, String html) {
        String message = Html.text(html);
        return new Submission(answer, classify(message), message);
    }

    public boolean correct() {
        return status == Status.CORRECT;
    }

    public boolean wrong() {
        return status == Status.WRONG
                || status == Status.WRONG_TOO_LOW
                || status == Status.WRONG_TOO_HIGH;
    }

    private static Status classify(String message) {
        String text = message.toLowerCase(Locale.ROOT).replace('\u2019', '\'');
        if (text.contains("that's the right answer")) {
            return Status.CORRECT;
        }
        if (text.contains("that's not the right answer") || text.contains("not the right answer")) {
            if (text.contains("too low")) {
                return Status.WRONG_TOO_LOW;
            }
            if (text.contains("too high")) {
                return Status.WRONG_TOO_HIGH;
            }
            return Status.WRONG;
        }
        if (text.contains("too recently") || text.contains("have to wait")) {
            return Status.COOLDOWN;
        }
        if (text.contains("don't seem to be solving the right level") || text.contains("already complete")) {
            return Status.ALREADY_SOLVED;
        }
        if (text.contains("please log in") || text.contains("log in to advent of code")) {
            return Status.LEVEL_LOCKED;
        }
        return Status.UNKNOWN;
    }
}
