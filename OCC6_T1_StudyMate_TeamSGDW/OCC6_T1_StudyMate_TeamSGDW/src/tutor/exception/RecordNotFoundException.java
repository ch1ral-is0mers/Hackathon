package tutor.exception;

/** Thrown when a lookup finds no matching student, question, topic or attempt. */
public class RecordNotFoundException extends LearningException {

    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(message);
    }
}
