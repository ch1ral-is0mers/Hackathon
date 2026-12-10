package tutor.service;

import tutor.ai.TutorEngine;
import tutor.ai.TutorReply;
import tutor.data.SeedData;
import tutor.data.TextStore;
import tutor.data.TutorData;
import tutor.exception.AttemptClosedException;
import tutor.exception.DataFileException;
import tutor.exception.InvalidInputException;
import tutor.exception.LearningException;
import tutor.exception.NotEnoughQuestionsException;
import tutor.exception.PermissionDeniedException;
import tutor.exception.RecordNotFoundException;
import tutor.model.Difficulty;
import tutor.model.KnowledgeNote;
import tutor.model.Lecturer;
import tutor.model.Question;
import tutor.model.QuizAttempt;
import tutor.model.Student;
import tutor.model.Topic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * The only entry point the GUI is allowed to use. It owns the quiz rules, the
 * score calculation, the AI calls and the text-file persistence.
 */
public class TutorFacade {

    public static final int MAX_QUIZ_SIZE = 15;
    public static final int MIN_QUIZ_SIZE = 1;

    private static final DateTimeFormatter LOG_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    private final TextStore store;
    private TutorData data;
    private TutorEngine engine;

    public TutorFacade(TextStore store) {
        this.store = store;
    }

    public void initialize() throws LearningException {
        TutorData loaded = new TutorData();
        if (!store.load(loaded)) {
            SeedData.populate(loaded);
            store.save(loaded);
        }
        this.data = loaded;
        this.engine = new TutorEngine(loaded);
        data.addLog(LocalDateTime.now().format(LOG_STAMP) + "|System started: loaded "
                + data.studentCount() + " students, " + data.questionCount() + " questions, "
                + data.noteCount() + " concept notes, " + data.attemptCount()
                + " attempts from " + store.getDataDir());
        store.save(data);
    }

    public TextStore getStore() {
        return store;
    }

    public TutorData getData() {
        return data;
    }

    // ------------------------------------------------------------------
    // reads
    // ------------------------------------------------------------------
    public Student[] students() {
        return data.allStudents();
    }

    public Student defaultStudent() {
        return data.studentCount() == 0 ? null : data.studentAt(0);
    }

    public Lecturer defaultLecturer() {
        return data.firstLecturer();
    }

    public Topic[] topics() {
        return data.allTopics();
    }

    public Topic findTopic(String topicId) {
        return data.findTopic(topicId);
    }

    public Question[] questions() {
        return data.allQuestions();
    }

    public Question findQuestion(String questionId) {
        return data.findQuestion(questionId);
    }

    public Question[] questionsFor(String topicId, Difficulty difficulty) {
        return data.questionsFor(topicId, difficulty);
    }

    public KnowledgeNote[] notes() {
        return data.allNotes();
    }

    public KnowledgeNote findNote(String noteId) {
        return data.findNote(noteId);
    }

    public QuizAttempt[] attemptsFor(String matricNo) {
        return data.attemptsFor(matricNo);
    }

    public QuizAttempt[] recentAttempts(int limit) {
        return data.recentAttempts(limit);
    }

    public QuizAttempt findAttempt(String attemptId) {
        QuizAttempt[] all = data.allAttempts();
        for (int i = 0; i < all.length; i++) {
            if (all[i].getAttemptId().equalsIgnoreCase(attemptId)) {
                return all[i];
            }
        }
        return null;
    }

    public String[] recentActivity(int limit) {        int size = Math.min(limit, data.logCount());
        String[] lines = new String[size];
        for (int i = 0; i < size; i++) {
            lines[i] = data.logAt(i);
        }
        return lines;
    }

    public String[] exampleQuestions() {
        return engine.exampleQuestions();
    }

    public String topicName(String topicId) {
        Topic topic = data.findTopic(topicId);
        return topic == null ? topicId : topic.getName();
    }

    // ------------------------------------------------------------------
    // quiz flow
    // ------------------------------------------------------------------
    public QuizSession startQuiz(Student student, String topicId, int count, Difficulty difficulty)
            throws LearningException {
        if (student == null) {
            throw new InvalidInputException("student", "Choose a student before starting a quiz.");
        }
        Topic topic = data.findTopic(topicId);
        if (topic == null) {
            throw new RecordNotFoundException("Topic " + topicId + " was not found.");
        }
        if (count < MIN_QUIZ_SIZE || count > MAX_QUIZ_SIZE) {
            throw new InvalidInputException("count",
                    "A quiz must have " + MIN_QUIZ_SIZE + " to " + MAX_QUIZ_SIZE + " questions.");
        }
        Question[] pool = data.questionsFor(topicId, difficulty);
        if (pool.length < count) {
            throw new NotEnoughQuestionsException(topic.getName(), pool.length, count);
        }
        Question[] chosen = new Question[count];
        int offset = data.attemptCount() % pool.length;
        for (int i = 0; i < count; i++) {
            chosen[i] = pool[(offset + i) % pool.length];
        }
        data.addLog(LocalDateTime.now().format(LOG_STAMP) + "|" + student.getMatricNo()
                + " started a " + count + "-question quiz on " + topic.getName());
        store.save(data);
        return new QuizSession("S-" + (data.attemptCount() + 1), student, topic, chosen,
                difficulty == null ? "All levels" : difficulty.label());
    }

    public AnswerResult answer(QuizSession session, String questionId, String given)
            throws LearningException {
        if (session == null) {
            throw new InvalidInputException("session", "Start a quiz first.");
        }
        if (session.isClosed()) {
            throw new AttemptClosedException(session.getSessionId(),
                    "This quiz has already been submitted.");
        }
        Question question = findInSession(session, questionId);
        if (session.isAnswered(questionId)) {
            throw new InvalidInputException("answer",
                    "You already answered this question. Use Next to continue.");
        }
        String cleaned = given == null ? "" : given.trim();
        if (cleaned.isEmpty()) {
            throw new InvalidInputException("answer", "Choose or type an answer first.");
        }
        cleaned = cleaned.replace(';', ' ');
        session.record(questionId, cleaned);
        boolean correct = question.isCorrect(cleaned);
        TutorReply reply = engine.explain(question, cleaned);
        return new AnswerResult(question, cleaned, correct, reply);
    }

    public QuizAttempt finish(QuizSession session) throws LearningException {
        if (session == null) {
            throw new InvalidInputException("session", "Start a quiz first.");
        }
        if (session.isClosed()) {
            throw new AttemptClosedException(session.getSessionId(),
                    "This quiz has already been submitted.");
        }
        if (session.answeredCount() < session.size()) {
            throw new InvalidInputException("answer", "Answer all " + session.size()
                    + " questions before finishing (" + session.answeredCount()
                    + " answered).");
        }
        int correct = 0;
        for (int i = 0; i < session.size(); i++) {
            Question question = session.getQuestions()[i];
            if (question.isCorrect(session.answerFor(i))) {
                correct++;
            }
        }
        String id = data.nextAttemptId();
        QuizAttempt attempt = new QuizAttempt(id, session.getStudent().getMatricNo(),
                session.getTopic().getTopicId(), LocalDate.now().toString(),
                LocalDateTime.now().format(CLOCK), correct, session.size(),
                session.answersCopy());
        data.addAttempt(attempt);
        session.close();
        commit(session.getStudent().getMatricNo() + " finished " + id + " (" + correct + "/"
                + session.size() + ", " + Math.round(attempt.getScorePercent()) + "%)");
        return attempt;
    }

    private Question findInSession(QuizSession session, String questionId)
            throws RecordNotFoundException {
        Question[] questions = session.getQuestions();
        for (int i = 0; i < questions.length; i++) {
            if (questions[i].getQuestionId().equalsIgnoreCase(questionId)) {
                return questions[i];
            }
        }
        throw new RecordNotFoundException("Question " + questionId + " is not part of this quiz.");
    }

    // ------------------------------------------------------------------
    // lecturer actions
    // ------------------------------------------------------------------
    public void addQuestion(Lecturer lecturer, Question question) throws LearningException {
        if (lecturer == null || !lecturer.canManageQuestions()) {
            throw new PermissionDeniedException(
                    "Only lecturers can add questions to the bank.");
        }
        if (question == null) {
            throw new InvalidInputException("question", "The question is empty.");
        }
        requireSafe(question.getPrompt(), "prompt");
        requireSafe(question.getExplanation(), "explanation");
        String[] choices = question.choices();
        for (int i = 0; i < choices.length; i++) {
            requireSafe(choices[i], "option " + (char) ('A' + i));
        }
        if (data.findQuestion(question.getQuestionId()) != null) {
            throw new InvalidInputException("id",
                    "Question id " + question.getQuestionId() + " already exists.");
        }
        if (data.findTopic(question.getTopicId()) == null) {
            throw new RecordNotFoundException("Topic " + question.getTopicId() + " was not found.");
        }
        data.addQuestion(question);
        commit(lecturer.getStaffId() + " added question " + question.getQuestionId() + " to "
                + topicName(question.getTopicId()));
    }

    /** Next free question id, for the lecturer's add dialog. */
    public String nextQuestionId() {
        int highest = 0;
        Question[] all = data.allQuestions();
        for (int i = 0; i < all.length; i++) {
            String id = all[i].getQuestionId();
            if (id.length() > 1) {
                try {
                    int number = Integer.parseInt(id.substring(1));
                    if (number > highest) {
                        highest = number;
                    }
                } catch (NumberFormatException ignored) {
                    // keep scanning
                }
            }
        }
        return String.format("Q%03d", highest + 1);
    }

    private static void requireSafe(String value, String field) throws InvalidInputException {
        String cleaned = value == null ? "" : value.trim();
        if (cleaned.isEmpty()) {
            throw new InvalidInputException(field, "This field cannot be empty.");
        }
        if (cleaned.indexOf('|') >= 0 || cleaned.indexOf('~') >= 0
                || cleaned.contains("\n") || cleaned.contains("\r")) {
            throw new InvalidInputException(field,
                    "The characters '|' and '~' are reserved for the data file.");
        }
    }

    // ------------------------------------------------------------------
    // AI
    // ------------------------------------------------------------------
    public TutorReply askTutor(Student student, String question) throws LearningException {
        String asked = question == null ? "" : question.trim();
        Question referenced = findQuestionMention(asked);
        TutorReply reply;
        if (referenced != null && looksLikeExplainCommand(asked)) {
            reply = engine.explainQuestion(referenced);
        } else {
            reply = engine.ask(asked);
        }
        data.addLog(LocalDateTime.now().format(LOG_STAMP) + "|AI answer for "
                + (student == null ? "guest" : student.getMatricNo()) + ": " + shorten(asked, 60)
                + " (" + reply.getConfidencePercent() + "%)");
        store.save(data);
        return reply;
    }

    public TutorReply explainAttempt(Student student, String attemptId) throws LearningException {
        if (student == null) {
            throw new InvalidInputException("student", "Choose a student first.");
        }
        QuizAttempt attempt = findAttempt(attemptId);
        if (attempt == null) {
            throw new RecordNotFoundException("Attempt " + attemptId + " was not found.");
        }
        if (!attempt.getStudentMatric().equalsIgnoreCase(student.getMatricNo())) {
            throw new PermissionDeniedException("This attempt belongs to another student.");
        }
        String[] answers = attempt.getAnswers();
        Question[] questions = new Question[answers.length];
        String[] givens = new String[answers.length];
        int found = 0;
        for (int i = 0; i < answers.length; i++) {
            int colon = answers[i].indexOf(':');
            if (colon <= 0) {
                continue;
            }
            Question question = data.findQuestion(answers[i].substring(0, colon));
            if (question == null) {
                continue;
            }
            questions[found] = question;
            givens[found] = answers[i].substring(colon + 1);
            found++;
        }
        Question[] compactQuestions = new Question[found];
        String[] compactGivens = new String[found];
        for (int i = 0; i < found; i++) {
            compactQuestions[i] = questions[i];
            compactGivens[i] = givens[i];
        }
        TutorReply reply = engine.explainAttempt(attempt, compactQuestions, compactGivens);
        data.addLog(LocalDateTime.now().format(LOG_STAMP) + "|Tutor explained " + attemptId
                + " for " + student.getMatricNo());
        store.save(data);
        return reply;
    }

    // ------------------------------------------------------------------
    // statistics and reports
    // ------------------------------------------------------------------
    public DashboardStats stats(Student student) {
        QuizAttempt[] attempts = student == null ? new QuizAttempt[0]
                : data.attemptsFor(student.getMatricNo());
        int questions = 0;
        int correct = 0;
        for (int i = 0; i < attempts.length; i++) {
            questions += attempts[i].getTotal();
            correct += attempts[i].getCorrect();
        }
        double accuracy = questions == 0 ? 0 : correct * 100.0 / questions;
        TopicMastery[] mastery = student == null ? new TopicMastery[0] : mastery(student);
        String best = "-";
        String weakest = "-";
        double bestPercent = -1;
        double weakestPercent = 101;
        for (int i = 0; i < mastery.length; i++) {
            if (mastery[i].getTotal() == 0) {
                continue;
            }
            if (mastery[i].getPercent() > bestPercent) {
                bestPercent = mastery[i].getPercent();
                best = mastery[i].getTopicName();
            }
            if (mastery[i].getPercent() < weakestPercent) {
                weakestPercent = mastery[i].getPercent();
                weakest = mastery[i].getTopicName();
            }
        }
        return new DashboardStats(attempts.length, questions, correct, accuracy, best, weakest,
                data.questionCount(), data.noteCount());
    }

    public TopicMastery[] mastery(Student student) {
        Topic[] topics = data.allTopics();
        TopicMastery[] rows = new TopicMastery[topics.length];
        for (int i = 0; i < topics.length; i++) {
            Topic topic = topics[i];
            int correct = 0;
            int total = 0;
            int attempts = 0;
            QuizAttempt[] all = student == null ? new QuizAttempt[0]
                    : data.attemptsFor(student.getMatricNo());
            for (int k = 0; k < all.length; k++) {
                if (!all[k].getTopicId().equalsIgnoreCase(topic.getTopicId())) {
                    continue;
                }
                attempts++;
                correct += all[k].getCorrect();
                total += all[k].getTotal();
            }
            rows[i] = new TopicMastery(topic.getTopicId(), topic.getName(), attempts, correct,
                    total);
        }
        return rows;
    }

    public Path exportSummary(Student student) throws LearningException {
        if (student == null) {
            throw new InvalidInputException("student", "Choose a student first.");
        }
        DashboardStats stats = stats(student);
        StringBuilder text = new StringBuilder();
        text.append("FOP STUDY TUTOR - STUDY SUMMARY\n");
        text.append("Student : ").append(student.getFullName()).append(" (")
                .append(student.getMatricNo()).append(")\n");
        text.append("Programme: ").append(student.getProgramme()).append("\n");
        text.append("Generated: ").append(LocalDateTime.now().format(LOG_STAMP)).append("\n\n");
        text.append("Attempts            : ").append(stats.getAttempts()).append("\n");
        text.append("Questions answered  : ").append(stats.getQuestionsAnswered()).append("\n");
        text.append("Correct answers     : ").append(stats.getCorrectAnswers()).append("\n");
        text.append("Accuracy            : ").append(String.format("%.1f", stats.getAccuracy()))
                .append("%\n");
        text.append("Best topic          : ").append(stats.getBestTopic()).append("\n");
        text.append("Needs review        : ").append(stats.getWeakestTopic()).append("\n\n");

        text.append("MASTERY BY TOPIC\n");
        TopicMastery[] mastery = mastery(student);
        for (int i = 0; i < mastery.length; i++) {
            text.append("  ").append(mastery[i].getTopicName()).append(" : ")
                    .append(mastery[i].getCorrect()).append("/").append(mastery[i].getTotal())
                    .append(" (").append(Math.round(mastery[i].getPercent()))
                    .append("%) in ").append(mastery[i].getAttempts())
                    .append(" attempt(s)\n");
        }

        text.append("\nATTEMPT HISTORY\n");
        QuizAttempt[] attempts = data.attemptsFor(student.getMatricNo());
        for (int i = 0; i < attempts.length; i++) {
            QuizAttempt attempt = attempts[i];
            text.append("  ").append(attempt.getAttemptId()).append(" | ")
                    .append(topicName(attempt.getTopicId())).append(" | ")
                    .append(attempt.getDate()).append(' ').append(attempt.getTime())
                    .append(" | ").append(attempt.getCorrect()).append("/")
                    .append(attempt.getTotal()).append(" (")
                    .append(Math.round(attempt.getScorePercent())).append("%)\n");
        }

        Path target = store.getDataDir().resolve("study-summary.txt");
        try {
            Files.createDirectories(target.getParent());
            Files.writeString(target, text.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new DataFileException("Cannot write " + target, ex);
        }
        commit(student.getMatricNo() + " exported study-summary.txt");
        return target;
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------
    public void resetDemoData() throws LearningException {
        data.reset();
        SeedData.populate(data);
        data.addLog(LocalDateTime.now().format(LOG_STAMP) + "|Demo data reset to the seed set");
        store.save(data);
    }

    public void saveNow() throws LearningException {
        store.save(data);
    }

    private void commit(String event) throws DataFileException {
        data.addLog(LocalDateTime.now().format(LOG_STAMP) + "|" + event);
        store.save(data);
    }

    private Question findQuestionMention(String text) {
        String upper = text.toUpperCase();
        int index = upper.indexOf('Q');
        while (index >= 0 && index + 4 <= upper.length()) {
            String candidate = upper.substring(index, index + 4);
            if (candidate.matches("Q\\d{3}")) {
                Question question = data.findQuestion(candidate);
                if (question != null) {
                    return question;
                }
            }
            index = upper.indexOf('Q', index + 1);
        }
        return null;
    }

    private static boolean looksLikeExplainCommand(String text) {
        String lower = text.toLowerCase();
        return lower.contains("explain") || lower.contains("why") || lower.contains("review")
                || lower.contains("wrong") || lower.contains("answer");
    }

    private static String shorten(String text, int max) {
        String cleaned = text == null ? "" : text.replace('\n', ' ').trim();
        return cleaned.length() <= max ? cleaned : cleaned.substring(0, max - 3) + "...";
    }
}
