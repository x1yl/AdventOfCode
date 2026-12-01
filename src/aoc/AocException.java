package aoc;

/** A user-facing error. The CLI prints the message without a stack trace. */
public class AocException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AocException(String message) {
        super(message);
    }

    public AocException(String message, Throwable cause) {
        super(message, cause);
    }
}
