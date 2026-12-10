package tutor.model;

/** A student who practises quizzes and asks the tutor for explanations. */
public class Student extends User {

    private final String programme;
    private final int yearOfStudy;

    public Student(String matricNo, String fullName, String email, String programme,
            int yearOfStudy) {
        super(matricNo, fullName, email);
        this.programme = programme;
        this.yearOfStudy = yearOfStudy;
    }

    public String getMatricNo() {
        return getUserId();
    }

    public String getProgramme() {
        return programme;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    @Override
    public String roleLabel() {
        return "Student";
    }

    @Override
    public boolean canManageQuestions() {
        return false;
    }

    @Override
    public String displayTitle() {
        return getFullName() + " | " + getMatricNo() + " | Year " + yearOfStudy;
    }
}
