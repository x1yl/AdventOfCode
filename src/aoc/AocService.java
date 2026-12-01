package aoc;

/**
 * High-level access to inputs, state, and submissions.
 *
 * <p>Submission policy lives here so the runner stays small: never resubmit a
 * solved part, never repeat an answer, respect the server cooldown, and skip
 * answers that the known bounds already rule out.
 */
public final class AocService {

    private final AocConfig config;
    private final AocStorage storage;
    private AocClient client;

    public AocService(AocConfig config, AocStorage storage) {
        this.config = config;
        this.storage = storage;
    }

    public AocStorage storage() {
        return storage;
    }

    public boolean hasSession() {
        return config.hasSession();
    }

    /** Throws a helpful error if no session cookie is configured. */
    public void requireSession() {
        config.requireSession();
    }

    public DayState state(Puzzle puzzle) {
        return storage.loadState(puzzle);
    }

    /** Returns the cached input, downloading and caching it on first use. */
    public String input(Puzzle puzzle) {
        if (storage.hasInput(puzzle)) {
            return storage.readInput(puzzle);
        }
        String fetched = client().fetchInput(puzzle);
        storage.writeInput(puzzle, fetched);
        return fetched;
    }

    public Submission submit(Puzzle puzzle, int level, String rawAnswer) {
        String answer = rawAnswer == null ? "" : rawAnswer.trim();
        if (answer.isEmpty()) {
            return Submission.skipped(Submission.Status.SKIPPED_EMPTY, answer, "answer is empty");
        }

        DayState state = storage.loadState(puzzle);
        if (state.solved(level)) {
            return Submission.skipped(Submission.Status.SKIPPED_ALREADY_SOLVED, answer,
                    "part " + level + " is already solved with " + state.part(level).correct());
        }
        if (state.attempted(level, answer)) {
            return Submission.skipped(Submission.Status.SKIPPED_DUPLICATE, answer,
                    "this answer was already submitted for part " + level);
        }

        long now = System.currentTimeMillis();
        long remaining = state.cooldownRemainingMs(now);
        if (remaining > 0) {
            return Submission.skipped(Submission.Status.SKIPPED_COOLDOWN, answer,
                    "wait " + Console.formatCooldown(remaining) + " before submitting again");
        }
        if (state.isDefinitelyWrong(level, answer)) {
            return Submission.skipped(Submission.Status.SKIPPED_BOUNDS, answer,
                    "answer is outside the known range " + state.boundsDescription(level));
        }

        Submission submission = client().submit(puzzle, level, answer);

        if (submission.correct()) {
            state.recordAttempt(level, answer);
            state.markCorrect(level, answer);
        } else if (submission.wrong()) {
            state.recordAttempt(level, answer);
            state.applyWrongDirection(level, submission.status(), answer);
            state.startCooldown(now);
        } else if (submission.status() == Submission.Status.COOLDOWN) {
            // The server refused to evaluate the answer, so it is not an attempt.
            state.startCooldown(now);
        }

        storage.saveState(puzzle, state);
        return submission;
    }

    private AocClient client() {
        if (client == null) {
            client = new AocClient(config);
        }
        return client;
    }
}
