package tutor.service;

import tutor.ai.TutorReply;
import tutor.model.Question;

/** Result of submitting one answer: correctness plus the AI explanation. */
public class AnswerResult {

    private final Question question;
    private final String given;
    private final boolean correct;
    private final TutorReply reply;

    public AnswerResult(Question question, String given, boolean correct, TutorReply reply) {
        this.question = question;
        this.given = given;
        this.correct = correct;
        this.reply = reply;
    }

    public Question getQuestion() {
        return question;
    }

    public String getGiven() {
        return given;
    }

    public boolean isCorrect() {
        return correct;
    }

    public TutorReply getReply() {
        return reply;
    }
}
