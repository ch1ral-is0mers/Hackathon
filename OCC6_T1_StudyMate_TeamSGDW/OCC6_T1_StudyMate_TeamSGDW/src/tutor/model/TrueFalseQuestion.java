package tutor.model;

/** True/false question with a separate explanation for each wrong direction. */
public class TrueFalseQuestion extends Question {

    private final boolean correct;
    private final String trueReason;
    private final String falseReason;

    public TrueFalseQuestion(String questionId, String topicId, Difficulty difficulty,
            String prompt, String conceptId, String explanation, boolean correct,
            String trueReason, String falseReason) {
        super(questionId, topicId, difficulty, prompt, conceptId, explanation);
        this.correct = correct;
        this.trueReason = trueReason;
        this.falseReason = falseReason;
    }

    public boolean isTrueAnswer() {
        return correct;
    }

    @Override
    public String typeCode() {
        return "TF";
    }

    @Override
    public String typeLabel() {
        return "True / false";
    }

    @Override
    public String[] choices() {
        return new String[] {"True", "False"};
    }

    @Override
    public String correctAnswerText() {
        return correct ? "True" : "False";
    }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null) {
            return false;
        }
        String value = answer.trim().toUpperCase();
        boolean given = value.startsWith("T") || value.startsWith("Y");
        return given == correct;
    }

    @Override
    public String misconceptionFor(String answer) {
        if (answer == null) {
            return "";
        }
        String value = answer.trim().toUpperCase();
        boolean given = value.startsWith("T") || value.startsWith("Y");
        if (given == correct) {
            return "";
        }
        return correct ? falseReason : trueReason;
    }

    @Override
    public String detailRecord() {
        return (correct ? "TRUE" : "FALSE") + "~" + trueReason + "~" + falseReason;
    }
}
