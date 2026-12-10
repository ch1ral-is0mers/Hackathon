package tutor.ai;

import tutor.data.TutorData;
import tutor.exception.InvalidInputException;
import tutor.model.KnowledgeNote;
import tutor.model.Question;
import tutor.model.QuizAttempt;
import tutor.model.Topic;

/**
 * The AI feature: an explanation engine for wrong answers.
 *
 * 1. A wrong answer is explained with the misconception attached to that
 *    option, the correct answer and the concept note linked to the question.
 * 2. Free questions are answered by retrieving the best matching concept note
 *    with a keyword score and a confidence threshold.
 * 3. A finished attempt can be summarised: every wrong answer is explained in
 *    one reply.
 */
public class TutorEngine {

    private static final String[] STOP_WORDS = {
        "a", "an", "the", "is", "are", "am", "was", "were", "do", "does", "did", "can", "could",
        "i", "my", "me", "we", "you", "your", "it", "its", "to", "for", "of", "and", "or", "at",
        "on", "in", "into", "with", "about", "any", "there", "here", "how", "what", "when",
        "where", "which", "who", "why", "this", "that", "these", "those", "please", "explain",
        "need", "want", "get", "have", "has", "from", "be", "if", "so", "not"
    };

    private static final double MIN_CONFIDENCE = 0.50;

    private final TutorData data;

    public TutorEngine(TutorData data) {
        this.data = data;
    }

    /** Explains a single answer (correct or wrong) with the concept note. */
    public TutorReply explain(Question question, String given) {
        KnowledgeNote note = data.findNote(question.getConceptId());
        String keyIdea = note == null ? "" : " Key idea (" + note.getTitle() + "): "
                + note.getBody();
        String noteTitle = note == null ? "" : note.getTitle();
        if (question.isCorrect(given)) {
            return new TutorReply("Correct. " + question.getExplanation() + keyIdea, 0.95,
                    new String[0], noteTitle, false, question.getQuestionId());
        }
        String misconception = question.misconceptionFor(given);
        StringBuilder text = new StringBuilder();
        text.append("Your answer \"").append(shorten(given, 60)).append("\" is not correct. ");
        if (misconception != null && !misconception.isEmpty()) {
            text.append(misconception).append(' ');
        }
        text.append("The correct answer is ").append(question.correctAnswerText()).append(". ")
                .append(question.getExplanation()).append(keyIdea);
        return new TutorReply(text.toString(), 0.90, new String[0], noteTitle, false,
                question.getQuestionId());
    }

    /** Free-text question: retrieves a concept note or asks for a rephrase. */
    public TutorReply ask(String question) throws InvalidInputException {
        if (question == null || question.trim().isEmpty()) {
            throw new InvalidInputException("question", "Please type a question first.");
        }
        String raw = question.trim();
        if (raw.length() < 3) {
            throw new InvalidInputException("question", "The question is too short to understand.");
        }
        String[] tokens = tokenize(raw);
        if (tokens.length == 0) {
            throw new InvalidInputException("question",
                    "No usable words found. Try: \"What does final do?\"");
        }
        if (isGreeting(tokens)) {
            return new TutorReply("Hi! Ask me about Java basics, loops, arrays, inheritance or "
                    + "exceptions, or type \"explain Q003\" to review a question.", 0.99,
                    new String[0], "", false, "");
        }

        int bestIndex = -1;
        int bestScore = 0;
        double bestConfidence = 0.0;
        String bestMatches = "";
        for (int i = 0; i < data.noteCount(); i++) {
            KnowledgeNote note = data.noteAt(i);
            matchResult match = score(note, tokens);
            if (match.score > bestScore) {
                bestIndex = i;
                bestScore = match.score;
                bestConfidence = match.confidence;
                bestMatches = match.keywords;
            }
        }
        if (bestIndex < 0 || bestConfidence < MIN_CONFIDENCE) {
            return fallback(raw, bestIndex);
        }
        KnowledgeNote note = data.noteAt(bestIndex);
        String[] matched = bestMatches.isEmpty() ? new String[0] : bestMatches.split(", ");
        return new TutorReply(note.getTitle() + ": " + note.getBody(), bestConfidence, matched,
                note.getTitle(), false, "");
    }

    /** Explains every wrong answer in one attempt. */
    public TutorReply explainAttempt(QuizAttempt attempt, Question[] questions,
            String[] givenAnswers) {
        StringBuilder text = new StringBuilder();
        text.append("You scored ").append(attempt.getCorrect()).append(" out of ")
                .append(attempt.getTotal()).append(" (")
                .append(Math.round(attempt.getScorePercent())).append("%). ");
        int wrong = 0;
        StringBuilder details = new StringBuilder();
        for (int i = 0; i < questions.length; i++) {
            Question question = questions[i];
            String given = i < givenAnswers.length ? givenAnswers[i] : "";
            if (!question.isCorrect(given)) {
                wrong++;
                if (wrong <= 3) {
                    details.append("\n\n").append(question.getQuestionId()).append(": ")
                            .append(question.shortPrompt(90)).append("\nYou answered \"")
                            .append(shorten(given, 40)).append("\". ");
                    String misconception = question.misconceptionFor(given);
                    if (!misconception.isEmpty()) {
                        details.append(misconception).append(' ');
                    }
                    details.append("Correct answer: ").append(question.correctAnswerText())
                            .append(". ").append(question.getExplanation());
                }
            }
        }
        if (wrong == 0) {
            text.append("Everything is correct - try a harder difficulty or another topic.");
            return new TutorReply(text.toString(), 0.95, new String[0], "", false, "");
        }
        text.append(wrong).append(" question(s) need review:");
        text.append(details);
        if (wrong > 3) {
            text.append("\n\n... and ").append(wrong - 3).append(" more; open the attempt in "
                    + "the question bank to see them.");
        }
        return new TutorReply(text.toString(), 0.92, new String[0], "Wrong answers", false, "");
    }

    /** Explains a question by id, for the chat command "explain Q003". */
    public TutorReply explainQuestion(Question question) {
        KnowledgeNote note = data.findNote(question.getConceptId());
        String keyIdea = note == null ? "" : " Key idea (" + note.getTitle() + "): "
                + note.getBody();
        String text = question.getQuestionId() + ": " + question.getPrompt() + " Correct answer: "
                + question.correctAnswerText() + ". " + question.getExplanation() + keyIdea;
        return new TutorReply(text, 0.93, new String[0],
                note == null ? "" : note.getTitle(), false, question.getQuestionId());
    }

    private TutorReply fallback(String question, int bestIndex) {
        StringBuilder text = new StringBuilder("I could not match that to a concept note. ");
        text.append("I can explain Java basics, loops and arrays, inheritance, exceptions and "
                + "file I/O. ");
        if (bestIndex >= 0) {
            text.append("Did you mean \"").append(data.noteAt(bestIndex).getTitle())
                    .append("\"?");
        } else {
            text.append("Try \"What is the difference between overriding and overloading?\"");
        }
        return new TutorReply(text.toString(), 0.25, new String[0], "", true, "");
    }

    private matchResult score(KnowledgeNote note, String[] tokens) {
        String[] keywords = note.getKeywords();
        int matched = 0;
        StringBuilder hits = new StringBuilder();
        for (int k = 0; k < keywords.length; k++) {
            String keyword = normalize(keywords[k]);
            if (keyword.isEmpty()) {
                continue;
            }
            if (contains(tokens, keyword)) {
                matched++;
                if (hits.length() > 0) {
                    hits.append(", ");
                }
                hits.append(keyword);
            }
        }
        if (matched == 0) {
            return new matchResult(0, 0.0, "");
        }
        double coverage = (double) matched / (double) keywords.length;
        double confidence = 0.30 + 0.20 * matched + 0.10 * coverage;
        if (confidence > 0.96) {
            confidence = 0.96;
        }
        return new matchResult(matched, confidence, hits.toString());
    }

    private static boolean contains(String[] tokens, String keyword) {
        for (int i = 0; i < tokens.length; i++) {
            if (tokens[i].equals(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static String[] tokenize(String question) {
        String normalised = question.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        String[] raw = normalised.split("\\s+");
        String[] tokens = new String[raw.length];
        int count = 0;
        for (int i = 0; i < raw.length; i++) {
            String token = stem(raw[i]);
            if (token.isEmpty() || isStopWord(token)) {
                continue;
            }
            boolean duplicate = false;
            for (int j = 0; j < count; j++) {
                if (tokens[j].equals(token)) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                tokens[count] = token;
                count++;
            }
        }
        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = tokens[i];
        }
        return result;
    }

    private static String normalize(String word) {
        return stem(word.toLowerCase().replaceAll("[^a-z0-9]", ""));
    }

    private static String stem(String word) {
        if (word.length() > 3 && word.endsWith("s") && !word.endsWith("ss")) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    private static boolean isStopWord(String token) {
        for (int i = 0; i < STOP_WORDS.length; i++) {
            if (STOP_WORDS[i].equals(token)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGreeting(String[] tokens) {
        for (int i = 0; i < tokens.length; i++) {
            if ("hello".equals(tokens[i]) || "hi".equals(tokens[i]) || "hey".equals(tokens[i])) {
                return true;
            }
        }
        return false;
    }

    private static String shorten(String text, int max) {
        String cleaned = text == null ? "" : text.replace('\n', ' ').trim();
        return cleaned.length() <= max ? cleaned : cleaned.substring(0, max - 3) + "...";
    }

    public String[] exampleQuestions() {
        return new String[] {
            "What does the final keyword do?",
            "Difference between overriding and overloading?",
            "Why is a while loop different from do-while?",
            "How do I write a string to a file?"
        };
    }

    public String[] topicNames() {
        String[] names = new String[data.topicCount()];
        for (int i = 0; i < names.length; i++) {
            Topic topic = data.topicAt(i);
            names[i] = topic.getName();
        }
        return names;
    }

    private static final class matchResult {
        private final int score;
        private final double confidence;
        private final String keywords;

        private matchResult(int score, double confidence, String keywords) {
            this.score = score;
            this.confidence = confidence;
            this.keywords = keywords;
        }
    }
}
