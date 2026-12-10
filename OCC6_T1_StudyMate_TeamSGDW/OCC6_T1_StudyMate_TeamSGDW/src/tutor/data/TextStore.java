package tutor.data;

import tutor.exception.DataFileException;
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
import java.nio.file.StandardCopyOption;

/**
 * Plain-text persistence: one record per line, '|' between fields, '#' starts a
 * comment. Loading validates every line and reports the file and line number.
 */
public class TextStore {

    public static final String STUDENTS_FILE = "students.txt";
    public static final String LECTURERS_FILE = "lecturers.txt";
    public static final String TOPICS_FILE = "topics.txt";
    public static final String QUESTIONS_FILE = "questions.txt";
    public static final String NOTES_FILE = "notes.txt";
    public static final String ATTEMPTS_FILE = "attempts.txt";
    public static final String ACTIVITY_FILE = "activity.txt";

    private static final String[] FILE_NAMES = {
        STUDENTS_FILE, LECTURERS_FILE, TOPICS_FILE, QUESTIONS_FILE, NOTES_FILE, ATTEMPTS_FILE,
        ACTIVITY_FILE
    };

    private final Path dataDir;

    public TextStore(Path dataDir) {
        this.dataDir = dataDir;
    }

    public Path getDataDir() {
        return dataDir;
    }

    public String[] getFileNames() {
        String[] copy = new String[FILE_NAMES.length];
        for (int i = 0; i < FILE_NAMES.length; i++) {
            copy[i] = FILE_NAMES[i];
        }
        return copy;
    }

    public boolean hasSavedData() {
        return Files.exists(dataDir.resolve(STUDENTS_FILE))
                || Files.exists(dataDir.resolve(QUESTIONS_FILE));
    }

    public boolean load(TutorData data) throws DataFileException {
        if (!hasSavedData()) {
            return false;
        }
        data.reset();
        loadStudents(data);
        loadLecturers(data);
        loadTopics(data);
        loadQuestions(data);
        loadNotes(data);
        loadAttempts(data);
        loadActivity(data);
        return true;
    }

    private void loadStudents(TutorData data) throws DataFileException {
        String[] lines = readLines(STUDENTS_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            try {
                if (!"STUDENT".equals(f[0]) || f.length < 6) {
                    throw new IllegalArgumentException("expected STUDENT and 6 fields");
                }
                data.addStudent(new Student(f[1], f[2], f[3], f[4], Integer.parseInt(f[5])));
            } catch (RuntimeException ex) {
                throw new DataFileException(STUDENTS_FILE + " line " + (i + 1) + ": "
                        + ex.getMessage(), ex);
            }
        }
    }

    private void loadLecturers(TutorData data) throws DataFileException {
        String[] lines = readLines(LECTURERS_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            try {
                if (!"LECTURER".equals(f[0]) || f.length < 6) {
                    throw new IllegalArgumentException("expected LECTURER and 6 fields");
                }
                data.addLecturer(new Lecturer(f[1], f[2], f[3], f[4], f[5]));
            } catch (RuntimeException ex) {
                throw new DataFileException(LECTURERS_FILE + " line " + (i + 1) + ": "
                        + ex.getMessage(), ex);
            }
        }
    }

    private void loadTopics(TutorData data) throws DataFileException {
        String[] lines = readLines(TOPICS_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            try {
                if (!"TOPIC".equals(f[0]) || f.length < 4) {
                    throw new IllegalArgumentException("expected TOPIC and 4 fields");
                }
                data.addTopic(new Topic(f[1], f[2], f[3]));
            } catch (RuntimeException ex) {
                throw new DataFileException(TOPICS_FILE + " line " + (i + 1) + ": "
                        + ex.getMessage(), ex);
            }
        }
    }

    private void loadQuestions(TutorData data) throws DataFileException {
        String[] lines = readLines(QUESTIONS_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                data.addQuestion(Question.parse(line));
            } catch (DataFileException ex) {
                throw new DataFileException(QUESTIONS_FILE + " line " + (i + 1) + ": "
                        + ex.getMessage(), ex);
            }
        }
    }

    private void loadNotes(TutorData data) throws DataFileException {
        String[] lines = readLines(NOTES_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            try {
                if (!"NOTE".equals(f[0]) || f.length < 6) {
                    throw new IllegalArgumentException("expected NOTE and 6 fields");
                }
                String[] keywords = f[4].split(",");
                for (int k = 0; k < keywords.length; k++) {
                    keywords[k] = keywords[k].trim();
                }
                data.addNote(new KnowledgeNote(f[1], f[2], f[3], keywords, f[5]));
            } catch (RuntimeException ex) {
                throw new DataFileException(NOTES_FILE + " line " + (i + 1) + ": "
                        + ex.getMessage(), ex);
            }
        }
    }

    private void loadAttempts(TutorData data) throws DataFileException {
        String[] lines = readLines(ATTEMPTS_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                data.addAttempt(QuizAttempt.parse(line));
            } catch (DataFileException ex) {
                throw new DataFileException(ATTEMPTS_FILE + " line " + (i + 1) + ": "
                        + ex.getMessage(), ex);
            }
        }
    }

    private void loadActivity(TutorData data) throws DataFileException {
        String[] lines = readLines(ACTIVITY_FILE);
        for (int i = 0; i < lines.length; i++) {
            String line = clean(lines[i]);
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split("\\|", 3);
            if (f.length < 3 || !"LOG".equals(f[0])) {
                throw new DataFileException(ACTIVITY_FILE + " line " + (i + 1)
                        + ": malformed log entry");
            }
            data.addLog(f[1] + "|" + f[2]);
        }
    }

    public void save(TutorData data) throws DataFileException {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException ex) {
            throw new DataFileException("Cannot create data folder " + dataDir, ex);
        }

        StringBuilder students = new StringBuilder();
        students.append("# FOP Study Tutor - student accounts\n");
        students.append("# STUDENT|matric|name|email|programme|year\n");
        for (int i = 0; i < data.studentCount(); i++) {
            Student s = data.studentAt(i);
            students.append("STUDENT|").append(s.getMatricNo()).append('|')
                    .append(s.getFullName()).append('|').append(s.getEmail()).append('|')
                    .append(s.getProgramme()).append('|').append(s.getYearOfStudy()).append('\n');
        }
        writeAtomic(STUDENTS_FILE, students.toString());

        StringBuilder lecturers = new StringBuilder();
        lecturers.append("# Lecturer accounts that maintain the question bank\n");
        lecturers.append("# LECTURER|id|name|email|department|office\n");
        for (int i = 0; i < data.lecturerCount(); i++) {
            Lecturer l = data.lecturerAt(i);
            lecturers.append("LECTURER|").append(l.getStaffId()).append('|')
                    .append(l.getFullName()).append('|').append(l.getEmail()).append('|')
                    .append(l.getDepartment()).append('|').append(l.getOffice()).append('\n');
        }
        writeAtomic(LECTURERS_FILE, lecturers.toString());

        StringBuilder topics = new StringBuilder();
        topics.append("# Study topics\n");
        topics.append("# TOPIC|id|name|description\n");
        for (int i = 0; i < data.topicCount(); i++) {
            topics.append(data.topicAt(i).record()).append('\n');
        }
        writeAtomic(TOPICS_FILE, topics.toString());

        StringBuilder questions = new StringBuilder();
        questions.append("# One question per line. Detail fields depend on the type.\n");
        questions.append("# QUESTION|type|id|topicId|difficulty|prompt|conceptId|explanation|detail\n");
        for (int i = 0; i < data.questionCount(); i++) {
            questions.append(data.questionAt(i).record()).append('\n');
        }
        writeAtomic(QUESTIONS_FILE, questions.toString());

        StringBuilder notes = new StringBuilder();
        notes.append("# Concept notes quoted by the AI tutor\n");
        notes.append("# NOTE|id|topicId|title|keywords|body\n");
        for (int i = 0; i < data.noteCount(); i++) {
            notes.append(data.noteAt(i).record()).append('\n');
        }
        writeAtomic(NOTES_FILE, notes.toString());

        StringBuilder attempts = new StringBuilder();
        attempts.append("# Finished quiz attempts\n");
        attempts.append("# ATTEMPT|id|matric|topicId|date|time|correct|total|answers\n");
        for (int i = 0; i < data.attemptCount(); i++) {
            attempts.append(data.attemptAt(i).record()).append('\n');
        }
        writeAtomic(ATTEMPTS_FILE, attempts.toString());

        StringBuilder activity = new StringBuilder();
        activity.append("# Runtime activity log\n");
        String[] logs = data.allLogs();
        for (int i = 0; i < logs.length; i++) {
            activity.append("LOG|").append(logs[i]).append('\n');
        }
        writeAtomic(ACTIVITY_FILE, activity.toString());
    }

    private void writeAtomic(String fileName, String content) throws DataFileException {
        Path target = dataDir.resolve(fileName);
        Path temp = dataDir.resolve(fileName + ".tmp");
        try {
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailed) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new DataFileException("Cannot write " + target, ex);
        }
    }

    private String[] readLines(String fileName) throws DataFileException {
        Path file = dataDir.resolve(fileName);
        if (!Files.exists(file)) {
            throw new DataFileException("Missing data file: " + file);
        }
        try {
            return Files.readString(file, StandardCharsets.UTF_8).split("\n", -1);
        } catch (IOException ex) {
            throw new DataFileException("Cannot read " + file, ex);
        }
    }

    private static String clean(String raw) {
        return raw.replace("\uFEFF", "").trim();
    }

    public String readRaw(String fileName) throws DataFileException {
        Path file = dataDir.resolve(fileName);
        if (!Files.exists(file)) {
            return "(file not created yet)";
        }
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new DataFileException("Cannot read " + file, ex);
        }
    }

    public String describeSize(String fileName) {
        try {
            return Files.size(dataDir.resolve(fileName)) + " bytes";
        } catch (IOException ex) {
            return "n/a";
        }
    }

    public String countRecords(String fileName) throws DataFileException {
        String[] lines = readRaw(fileName).split("\n");
        int records = 0;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                records++;
            }
        }
        return String.valueOf(records);
    }
}
