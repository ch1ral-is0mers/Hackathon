package tutor.service;

/** Numbers shown on the student dashboard. */
public class DashboardStats {

    private final int attempts;
    private final int questionsAnswered;
    private final int correctAnswers;
    private final double accuracy;
    private final String bestTopic;
    private final String weakestTopic;
    private final int bankSize;
    private final int noteCount;

    public DashboardStats(int attempts, int questionsAnswered, int correctAnswers, double accuracy,
            String bestTopic, String weakestTopic, int bankSize, int noteCount) {
        this.attempts = attempts;
        this.questionsAnswered = questionsAnswered;
        this.correctAnswers = correctAnswers;
        this.accuracy = accuracy;
        this.bestTopic = bestTopic;
        this.weakestTopic = weakestTopic;
        this.bankSize = bankSize;
        this.noteCount = noteCount;
    }

    public int getAttempts() {
        return attempts;
    }

    public int getQuestionsAnswered() {
        return questionsAnswered;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public String getBestTopic() {
        return bestTopic;
    }

    public String getWeakestTopic() {
        return weakestTopic;
    }

    public int getBankSize() {
        return bankSize;
    }

    public int getNoteCount() {
        return noteCount;
    }
}
