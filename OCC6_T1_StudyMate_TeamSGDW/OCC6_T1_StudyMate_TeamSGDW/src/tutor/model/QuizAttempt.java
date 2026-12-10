package tutor.model;

import tutor.exception.DataFileException;

/**
 * One finished quiz: which answers the student gave, how many were correct and
 * when the attempt happened.
 */
public class QuizAttempt {

    private final String attemptId;
    private final String studentMatric;
    private final String topicId;
    private final String date;
    private final String time;
    private final int correct;
    private final int total;
    private final String[] answers;

    public QuizAttempt(String attemptId, String studentMatric, String topicId, String date,
            String time, int correct, int total, String[] answers) {
        this.attemptId = attemptId;
        this.studentMatric = studentMatric;
        this.topicId = topicId;
        this.date = date;
        this.time = time;
        this.correct = correct;
        this.total = total;
        this.answers = answers;
    }

    public String getAttemptId() {
        return attemptId;
    }

    public String getStudentMatric() {
        return studentMatric;
    }

    public String getTopicId() {
        return topicId;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public int getCorrect() {
        return correct;
    }

    public int getTotal() {
        return total;
    }

    public String[] getAnswers() {
        return answers;
    }

    public double getScorePercent() {
        return total == 0 ? 0 : correct * 100.0 / total;
    }

    public String answerFor(String questionId) {
        for (int i = 0; i < answers.length; i++) {
            int colon = answers[i].indexOf(':');
            if (colon > 0 && answers[i].substring(0, colon).equalsIgnoreCase(questionId)) {
                return answers[i].substring(colon + 1);
            }
        }
        return "";
    }

    public String record() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < answers.length; i++) {
            if (i > 0) {
                text.append(';');
            }
            text.append(answers[i]);
        }
        return "ATTEMPT|" + attemptId + "|" + studentMatric + "|" + topicId + "|" + date + "|"
                + time + "|" + correct + "|" + total + "|" + text;
    }

    public static QuizAttempt parse(String line) throws DataFileException {
        String[] f = line.split("\\|", -1);
        if (f.length < 9) {
            throw new DataFileException("Attempt line has too few fields: " + line);
        }
        try {
            String[] answers = f[8].isEmpty() ? new String[0] : f[8].split(";");
            return new QuizAttempt(f[1], f[2], f[3], f[4], f[5], Integer.parseInt(f[6]),
                    Integer.parseInt(f[7]), answers);
        } catch (RuntimeException ex) {
            throw new DataFileException("Malformed attempt line: " + line, ex);
        }
    }
}
