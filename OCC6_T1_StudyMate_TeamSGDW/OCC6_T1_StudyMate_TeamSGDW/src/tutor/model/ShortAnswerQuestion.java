package tutor.model;

/** Short-answer question accepted when the answer contains a keyword. */
public class ShortAnswerQuestion extends Question {

    private final String[] accepted;
    private final String hint;

    public ShortAnswerQuestion(String questionId, String topicId, Difficulty difficulty,
            String prompt, String conceptId, String explanation, String[] accepted, String hint) {
        super(questionId, topicId, difficulty, prompt, conceptId, explanation);
        this.accepted = accepted;
        this.hint = hint;
    }

    public String[] getAccepted() {
        return accepted;
    }

    public String getHint() {
        return hint;
    }

    @Override
    public String typeCode() {
        return "SHORT";
    }

    @Override
    public String typeLabel() {
        return "Short answer";
    }

    @Override
    public String[] choices() {
        return new String[0];
    }

    @Override
    public String correctAnswerText() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < accepted.length; i++) {
            if (i > 0) {
                text.append(" / ");
            }
            text.append(accepted[i]);
        }
        return text.toString();
    }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null) {
            return false;
        }
        String value = normalize(answer);
        for (int i = 0; i < accepted.length; i++) {
            if (value.contains(normalize(accepted[i]))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String misconceptionFor(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            return "No answer was given.";
        }
        return "Your answer \"" + answer.trim() + "\" does not contain any of the accepted words.";
    }

    @Override
    public String detailRecord() {
        StringBuilder words = new StringBuilder();
        for (int i = 0; i < accepted.length; i++) {
            if (i > 0) {
                words.append(',');
            }
            words.append(accepted[i]);
        }
        return words + "~" + hint;
    }

    private static String normalize(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }
}
