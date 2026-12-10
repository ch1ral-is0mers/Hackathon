package tutor.exception;

/** Thrown when a data file is missing, unreadable or has a malformed line. */
public class DataFileException extends LearningException {

    private static final long serialVersionUID = 1L;

    public DataFileException(String message) {
        super(message);
    }

    public DataFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
