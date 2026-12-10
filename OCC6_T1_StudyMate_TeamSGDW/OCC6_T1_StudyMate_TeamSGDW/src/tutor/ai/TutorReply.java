package tutor.ai;

/**
 * One answer from the AI tutor: the explanation, how confident it is, the
 * keywords that matched and the concept note it quoted.
 */
public class TutorReply {

    private final String text;
    private final double confidence;
    private final String[] matchedKeywords;
    private final String noteTitle;
    private final boolean fallback;
    private final String questionId;

    public TutorReply(String text, double confidence, String[] matchedKeywords, String noteTitle,
            boolean fallback, String questionId) {
        this.text = text;
        this.confidence = confidence;
        this.matchedKeywords = matchedKeywords;
        this.noteTitle = noteTitle;
        this.fallback = fallback;
        this.questionId = questionId;
    }

    public String getText() {
        return text;
    }

    public double getConfidence() {
        return confidence;
    }

    public int getConfidencePercent() {
        return (int) Math.round(confidence * 100);
    }

    public String[] getMatchedKeywords() {
        return matchedKeywords;
    }

    public String getNoteTitle() {
        return noteTitle;
    }

    public boolean isFallback() {
        return fallback;
    }

    public String getQuestionId() {
        return questionId;
    }

    public String explanationOfMatch() {
        if (matchedKeywords.length == 0) {
            return "No keyword match; the tutor asked a clarifying question.";
        }
        StringBuilder text = new StringBuilder("Matched ");
        for (int i = 0; i < matchedKeywords.length; i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(matchedKeywords[i]);
        }
        return text.toString();
    }
}
