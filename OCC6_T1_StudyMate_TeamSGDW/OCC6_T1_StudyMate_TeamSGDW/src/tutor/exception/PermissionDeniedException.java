package tutor.exception;

/** Thrown when a student edits the question bank or a lecturer starts a quiz. */
public class PermissionDeniedException extends LearningException {

    private static final long serialVersionUID = 1L;

    public PermissionDeniedException(String message) {
        super(message);
    }
}
