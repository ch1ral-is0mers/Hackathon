package tutor.model;

/** Four-option single-choice question with per-option misconception feedback. */
public class MultipleChoiceQuestion extends Question {

    private final String[] options;
    private final String[] misconception;
    private final int correctIndex;

    public MultipleChoiceQuestion(String questionId, String topicId, Difficulty difficulty,
            String prompt, String conceptId, String explanation, String[] options,
            String[] misconception, char correctLetter) {
        super(questionId, topicId, difficulty, prompt, conceptId, explanation);
        this.options = options;
        this.misconception = misconception;
        this.correctIndex = Character.toUpperCase(correctLetter) - 'A';
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    @Override
    public String typeCode() {
        return "MCQ";
    }

    @Override
    public String typeLabel() {
        return "Multiple choice";
    }

    @Override
    public String[] choices() {
        return options;
    }

    @Override
    public String correctAnswerText() {
        return (char) ('A' + correctIndex) + ". " + options[correctIndex];
    }

    @Override
    public boolean isCorrect(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            return false;
        }
        String value = answer.trim().toUpperCase();
        if (value.length() == 1) {
            return value.charAt(0) - 'A' == correctIndex;
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(answer.trim())) {
                return i == correctIndex;
            }
        }
        return false;
    }

    @Override
    public String misconceptionFor(String answer) {
        if (answer == null) {
            return "";
        }
        String value = answer.trim().toUpperCase();
        if (value.length() == 1) {
            int index = value.charAt(0) - 'A';
            if (index >= 0 && index < misconception.length) {
                return misconception[index];
            }
        }
        return "";
    }

    @Override
    public String detailRecord() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            if (i > 0) {
                text.append('~');
            }
            text.append(options[i]);
        }
        for (int i = 0; i < 4; i++) {
            text.append('~').append(misconception[i]);
        }
        text.append('~').append((char) ('A' + correctIndex));
        return text.toString();
    }
}
