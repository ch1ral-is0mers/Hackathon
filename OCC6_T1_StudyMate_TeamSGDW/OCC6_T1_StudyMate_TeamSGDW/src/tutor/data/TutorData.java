package tutor.data;

import tutor.model.Difficulty;
import tutor.model.KnowledgeNote;
import tutor.model.Lecturer;
import tutor.model.Question;
import tutor.model.QuizAttempt;
import tutor.model.Student;
import tutor.model.Topic;

/**
 * In-memory database of the study tutor.
 *
 * Every table is a plain array plus an integer counter; the FOP rules forbid
 * the Java Collections Framework, so arrays grow by being copied.
 */
public class TutorData {

    private Student[] students = new Student[4];
    private int studentCount;

    private Lecturer[] lecturers = new Lecturer[2];
    private int lecturerCount;

    private Topic[] topics = new Topic[2];
    private int topicCount;

    private Question[] questions = new Question[8];
    private int questionCount;

    private KnowledgeNote[] notes = new KnowledgeNote[4];
    private int noteCount;

    private QuizAttempt[] attempts = new QuizAttempt[8];
    private int attemptCount;

    private String[] activityLog = new String[20];
    private int logCount;

    private int nextAttemptNo = 1001;

    // ---- students -----------------------------------------------------
    public int studentCount() {
        return studentCount;
    }

    public Student studentAt(int index) {
        return students[index];
    }

    public Student findStudent(String matricNo) {
        if (matricNo == null) {
            return null;
        }
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getMatricNo().equalsIgnoreCase(matricNo.trim())) {
                return students[i];
            }
        }
        return null;
    }

    public Student[] allStudents() {
        Student[] copy = new Student[studentCount];
        for (int i = 0; i < studentCount; i++) {
            copy[i] = students[i];
        }
        return copy;
    }

    public void addStudent(Student student) {
        if (studentCount == students.length) {
            Student[] bigger = new Student[students.length * 2];
            for (int i = 0; i < students.length; i++) {
                bigger[i] = students[i];
            }
            students = bigger;
        }
        students[studentCount] = student;
        studentCount++;
    }

    // ---- lecturers ----------------------------------------------------
    public int lecturerCount() {
        return lecturerCount;
    }

    public Lecturer lecturerAt(int index) {
        return lecturers[index];
    }

    public Lecturer firstLecturer() {
        return lecturerCount == 0 ? null : lecturers[0];
    }

    public void addLecturer(Lecturer lecturer) {
        if (lecturerCount == lecturers.length) {
            Lecturer[] bigger = new Lecturer[lecturers.length * 2];
            for (int i = 0; i < lecturers.length; i++) {
                bigger[i] = lecturers[i];
            }
            lecturers = bigger;
        }
        lecturers[lecturerCount] = lecturer;
        lecturerCount++;
    }

    // ---- topics -------------------------------------------------------
    public int topicCount() {
        return topicCount;
    }

    public Topic topicAt(int index) {
        return topics[index];
    }

    public Topic findTopic(String topicId) {
        for (int i = 0; i < topicCount; i++) {
            if (topics[i].getTopicId().equalsIgnoreCase(topicId)) {
                return topics[i];
            }
        }
        return null;
    }

    public Topic[] allTopics() {
        Topic[] copy = new Topic[topicCount];
        for (int i = 0; i < topicCount; i++) {
            copy[i] = topics[i];
        }
        return copy;
    }

    public void addTopic(Topic topic) {
        if (topicCount == topics.length) {
            Topic[] bigger = new Topic[topics.length * 2];
            for (int i = 0; i < topics.length; i++) {
                bigger[i] = topics[i];
            }
            topics = bigger;
        }
        topics[topicCount] = topic;
        topicCount++;
    }

    // ---- questions ----------------------------------------------------
    public int questionCount() {
        return questionCount;
    }

    public Question questionAt(int index) {
        return questions[index];
    }

    public Question findQuestion(String questionId) {
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getQuestionId().equalsIgnoreCase(questionId)) {
                return questions[i];
            }
        }
        return null;
    }

    public Question[] allQuestions() {
        Question[] copy = new Question[questionCount];
        for (int i = 0; i < questionCount; i++) {
            copy[i] = questions[i];
        }
        return copy;
    }

    public void addQuestion(Question question) {
        if (questionCount == questions.length) {
            Question[] bigger = new Question[questions.length * 2];
            for (int i = 0; i < questions.length; i++) {
                bigger[i] = questions[i];
            }
            questions = bigger;
        }
        questions[questionCount] = question;
        questionCount++;
    }

    /** Questions of a topic, optionally narrowed to one difficulty. */
    public Question[] questionsFor(String topicId, Difficulty difficulty) {
        Question[] hits = new Question[questionCount];
        int found = 0;
        for (int i = 0; i < questionCount; i++) {
            Question question = questions[i];
            if (!question.getTopicId().equalsIgnoreCase(topicId)) {
                continue;
            }
            if (difficulty != null && question.getDifficulty() != difficulty) {
                continue;
            }
            hits[found] = question;
            found++;
        }
        Question[] result = new Question[found];
        for (int i = 0; i < found; i++) {
            result[i] = hits[i];
        }
        return result;
    }

    public int countQuestions(String topicId, Difficulty difficulty) {
        return questionsFor(topicId, difficulty).length;
    }

    // ---- notes --------------------------------------------------------
    public int noteCount() {
        return noteCount;
    }

    public KnowledgeNote noteAt(int index) {
        return notes[index];
    }

    public KnowledgeNote findNote(String noteId) {
        for (int i = 0; i < noteCount; i++) {
            if (notes[i].getNoteId().equalsIgnoreCase(noteId)) {
                return notes[i];
            }
        }
        return null;
    }

    public KnowledgeNote[] allNotes() {
        KnowledgeNote[] copy = new KnowledgeNote[noteCount];
        for (int i = 0; i < noteCount; i++) {
            copy[i] = notes[i];
        }
        return copy;
    }

    public void addNote(KnowledgeNote note) {
        if (noteCount == notes.length) {
            KnowledgeNote[] bigger = new KnowledgeNote[notes.length * 2];
            for (int i = 0; i < notes.length; i++) {
                bigger[i] = notes[i];
            }
            notes = bigger;
        }
        notes[noteCount] = note;
        noteCount++;
    }

    // ---- attempts -----------------------------------------------------
    public int attemptCount() {
        return attemptCount;
    }

    public QuizAttempt attemptAt(int index) {
        return attempts[index];
    }

    public String nextAttemptId() {
        String id = "A-" + nextAttemptNo;
        nextAttemptNo++;
        return id;
    }

    public void addAttempt(QuizAttempt attempt) {
        if (attemptCount == attempts.length) {
            QuizAttempt[] bigger = new QuizAttempt[attempts.length * 2];
            for (int i = 0; i < attempts.length; i++) {
                bigger[i] = attempts[i];
            }
            attempts = bigger;
        }
        attempts[attemptCount] = attempt;
        attemptCount++;
        int number = Integer.parseInt(attempt.getAttemptId().substring(2));
        if (number >= nextAttemptNo) {
            nextAttemptNo = number + 1;
        }
    }

    public QuizAttempt[] allAttempts() {
        QuizAttempt[] copy = new QuizAttempt[attemptCount];
        for (int i = 0; i < attemptCount; i++) {
            copy[i] = attempts[i];
        }
        return copy;
    }

    public QuizAttempt[] attemptsFor(String matricNo) {
        QuizAttempt[] hits = new QuizAttempt[attemptCount];
        int found = 0;
        for (int i = 0; i < attemptCount; i++) {
            if (attempts[i].getStudentMatric().equalsIgnoreCase(matricNo)) {
                hits[found] = attempts[i];
                found++;
            }
        }
        QuizAttempt[] result = new QuizAttempt[found];
        for (int i = 0; i < found; i++) {
            result[i] = hits[i];
        }
        return result;
    }

    /** Newest first, for the dashboard and progress lists. */
    public QuizAttempt[] recentAttempts(int limit) {
        QuizAttempt[] sorted = allAttempts();
        for (int i = 1; i < sorted.length; i++) {
            QuizAttempt key = sorted[i];
            int j = i - 1;
            while (j >= 0 && stamp(sorted[j]).compareTo(stamp(key)) < 0) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = key;
        }
        int size = Math.min(limit, sorted.length);
        QuizAttempt[] result = new QuizAttempt[size];
        for (int i = 0; i < size; i++) {
            result[i] = sorted[i];
        }
        return result;
    }

    private static String stamp(QuizAttempt attempt) {
        return attempt.getDate() + " " + attempt.getTime();
    }

    // ---- activity log --------------------------------------------------
    public int logCount() {
        return logCount;
    }

    /** Index 0 is the newest line. */
    public String logAt(int newestFirst) {
        return activityLog[logCount - 1 - newestFirst];
    }

    public void addLog(String line) {
        if (logCount == activityLog.length) {
            String[] bigger = new String[activityLog.length * 2];
            for (int i = 0; i < activityLog.length; i++) {
                bigger[i] = activityLog[i];
            }
            activityLog = bigger;
        }
        activityLog[logCount] = line;
        logCount++;
    }

    public String[] allLogs() {
        String[] copy = new String[logCount];
        for (int i = 0; i < logCount; i++) {
            copy[i] = activityLog[i];
        }
        return copy;
    }

    public void reset() {
        students = new Student[4];
        studentCount = 0;
        lecturers = new Lecturer[2];
        lecturerCount = 0;
        topics = new Topic[2];
        topicCount = 0;
        questions = new Question[8];
        questionCount = 0;
        notes = new KnowledgeNote[4];
        noteCount = 0;
        attempts = new QuizAttempt[8];
        attemptCount = 0;
        activityLog = new String[20];
        logCount = 0;
        nextAttemptNo = 1001;
    }
}
