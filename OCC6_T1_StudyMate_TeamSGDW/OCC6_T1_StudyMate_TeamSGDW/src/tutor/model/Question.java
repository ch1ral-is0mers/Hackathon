package tutor.model;

import tutor.exception.DataFileException;

/**
 * Abstract parent of every question type. Subclasses decide how an answer is
 * checked and how the correct answer is shown, which is the polymorphism the
 * project requires.
 */
public abstract class Question {

    private final String questionId;
    private final String topicId;
    private final Difficulty difficulty;
    private final String prompt;
    private final String conceptId;
    private final String explanation;

    protected Question(String questionId, String topicId, Difficulty difficulty, String prompt,
            String conceptId, String explanation) {
        this.questionId = questionId;
        this.topicId = topicId;
        this.difficulty = difficulty;
        this.prompt = prompt;
        this.conceptId = conceptId;
        this.explanation = explanation;
    }

    public String getQuestionId() {
        return questionId;
    }

    public String getTopicId() {
        return topicId;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getConceptId() {
        return conceptId;
    }

    public String getExplanation() {
        return explanation;
    }

    public abstract String typeCode();

    public abstract String typeLabel();

    /** Selectable answers; empty for short-answer questions. */
    public abstract String[] choices();

    public abstract String correctAnswerText();

    public abstract boolean isCorrect(String answer);

    /** Feedback for the specific wrong answer the student gave (may be empty). */
    public abstract String misconceptionFor(String answer);

    public abstract String detailRecord();

    public String record() {
        return "QUESTION|" + typeCode() + "|" + questionId + "|" + topicId + "|"
                + difficulty.name() + "|" + prompt + "|" + conceptId + "|" + explanation + "|"
                + detailRecord();
    }

    public String shortPrompt(int max) {
        return prompt.length() <= max ? prompt : prompt.substring(0, max - 3) + "...";
    }

    public static Question parse(String line) throws DataFileException {
        String[] f = line.split("\\|", -1);
        if (f.length < 9) {
            throw new DataFileException("Question line has too few fields: " + line);
        }
        try {
            String type = f[1];
            String id = f[2];
            String topicId = f[3];
            Difficulty difficulty = Difficulty.parse(f[4]);
            String prompt = f[5];
            String conceptId = f[6];
            String explanation = f[7];
            String[] detail = f[8].split("~", -1);
            if ("MCQ".equals(type)) {
                if (detail.length != 9) {
                    throw new IllegalArgumentException("MCQ needs 4 options, 4 notes and a letter "
                            + "without extra '~' characters");
                }
                String[] options = {detail[0], detail[1], detail[2], detail[3]};
                String[] notes = {detail[4], detail[5], detail[6], detail[7]};
                char letter = detail[8].trim().toUpperCase().charAt(0);
                if (letter < 'A' || letter > 'D') {
                    throw new IllegalArgumentException("MCQ correct answer must be A-D, was "
                            + detail[8]);
                }
                return new MultipleChoiceQuestion(id, topicId, difficulty, prompt, conceptId,
                        explanation, options, notes, letter);
            }
            if ("TF".equals(type)) {
                if (detail.length < 3) {
                    throw new IllegalArgumentException("TF needs the answer and two reasons");
                }
                return new TrueFalseQuestion(id, topicId, difficulty, prompt, conceptId,
                        explanation, "TRUE".equalsIgnoreCase(detail[0]), detail[1], detail[2]);
            }
            if ("SHORT".equals(type)) {
                if (detail.length < 2) {
                    throw new IllegalArgumentException("Short answer needs keywords and a hint");
                }
                String[] accepted = detail[0].split(",");
                return new ShortAnswerQuestion(id, topicId, difficulty, prompt, conceptId,
                        explanation, accepted, detail[1]);
            }
            throw new IllegalArgumentException("Unknown question type " + type);
        } catch (RuntimeException ex) {
            throw new DataFileException("Malformed question line: " + line, ex);
        }
    }
}
