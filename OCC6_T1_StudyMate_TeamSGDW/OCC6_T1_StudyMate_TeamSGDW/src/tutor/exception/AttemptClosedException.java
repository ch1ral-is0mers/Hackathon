package tutor.exception;

/** Thrown when a finished quiz is used again (second submit, late answer). */
public class AttemptClosedException extends LearningException {

    private static final long serialVersionUID = 1L;

    private final String attemptId;

    public AttemptClosedException(String attemptId, String message) {
        super(message);
        this.attemptId = attemptId;
    }

    public String getAttemptId() {
        return attemptId;
    }
}
