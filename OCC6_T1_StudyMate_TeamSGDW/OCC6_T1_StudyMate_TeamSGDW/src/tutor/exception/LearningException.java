package tutor.exception;

/** Base class for every checked exception raised by the study tutor backend. */
public class LearningException extends Exception {

    private static final long serialVersionUID = 1L;

    public LearningException(String message) {
        super(message);
    }

    public LearningException(String message, Throwable cause) {
        super(message, cause);
    }
}
