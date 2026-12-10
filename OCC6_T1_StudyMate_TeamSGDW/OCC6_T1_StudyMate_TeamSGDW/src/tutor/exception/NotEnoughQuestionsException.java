package tutor.exception;

/** Thrown when a topic does not have enough questions for the requested quiz. */
public class NotEnoughQuestionsException extends LearningException {

    private static final long serialVersionUID = 1L;

    private final int available;
    private final int requested;

    public NotEnoughQuestionsException(String topicName, int available, int requested) {
        super("Only " + available + " question(s) available in " + topicName
                + " but " + requested + " requested. Reduce the quiz size or pick another topic.");
        this.available = available;
        this.requested = requested;
    }

    public int getAvailable() {
        return available;
    }

    public int getRequested() {
        return requested;
    }
}
