package tutor.service;

import tutor.model.Question;
import tutor.model.Student;
import tutor.model.Topic;

/** State of one quiz in progress: the chosen questions and the answers given. */
public class QuizSession {

    private final String sessionId;
    private final Student student;
    private final Topic topic;
    private final Question[] questions;
    private final String[] answers;
    private final String difficultyLabel;
    private int index;
    private boolean closed;

    public QuizSession(String sessionId, Student student, Topic topic, Question[] questions,
            String difficultyLabel) {
        this.sessionId = sessionId;
        this.student = student;
        this.topic = topic;
        this.questions = questions;
        this.answers = new String[questions.length];
        this.difficultyLabel = difficultyLabel;
    }

    public String getSessionId() {
        return sessionId;
    }

    public Student getStudent() {
        return student;
    }

    public Topic getTopic() {
        return topic;
    }

    public Question[] getQuestions() {
        return questions;
    }

    public String getDifficultyLabel() {
        return difficultyLabel;
    }

    public int size() {
        return questions.length;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public Question current() {
        return questions[index];
    }

    public boolean isClosed() {
        return closed;
    }

    public void close() {
        closed = true;
    }

    public boolean isAnswered(String questionId) {
        for (int i = 0; i < questions.length; i++) {
            if (questions[i].getQuestionId().equalsIgnoreCase(questionId)) {
                return answers[i] != null;
            }
        }
        return false;
    }

    public void record(String questionId, String answer) {
        for (int i = 0; i < questions.length; i++) {
            if (questions[i].getQuestionId().equalsIgnoreCase(questionId)) {
                answers[i] = answer;
                return;
            }
        }
    }

    public String answerFor(int questionIndex) {
        return answers[questionIndex];
    }

    public int answeredCount() {
        int total = 0;
        for (int i = 0; i < answers.length; i++) {
            if (answers[i] != null && !answers[i].isEmpty()) {
                total++;
            }
        }
        return total;
    }

    public String[] answersCopy() {
        String[] copy = new String[questions.length];
        for (int i = 0; i < questions.length; i++) {
            copy[i] = questions[i].getQuestionId() + ":"
                    + (answers[i] == null ? "" : answers[i]);
        }
        return copy;
    }
}
