package tutor.exception;

/** Thrown when a field fails a rule (empty prompt, bad option count, ...). */
public class InvalidInputException extends LearningException {

    private static final long serialVersionUID = 1L;

    private final String field;

    public InvalidInputException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
