package tutor.service;

/** Accuracy of one student in one topic. */
public class TopicMastery {

    private final String topicId;
    private final String topicName;
    private final int attempts;
    private final int correct;
    private final int total;

    public TopicMastery(String topicId, String topicName, int attempts, int correct, int total) {
        this.topicId = topicId;
        this.topicName = topicName;
        this.attempts = attempts;
        this.correct = correct;
        this.total = total;
    }

    public String getTopicId() {
        return topicId;
    }

    public String getTopicName() {
        return topicName;
    }

    public int getAttempts() {
        return attempts;
    }

    public int getCorrect() {
        return correct;
    }

    public int getTotal() {
        return total;
    }

    public double getPercent() {
        return total == 0 ? 0 : correct * 100.0 / total;
    }
}
