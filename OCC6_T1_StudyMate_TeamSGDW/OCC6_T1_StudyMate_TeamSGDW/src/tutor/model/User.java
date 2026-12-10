package tutor.model;

/** Shared identity of every account. Student and Lecturer extend it. */
public abstract class User {

    private final String userId;
    private final String fullName;
    private final String email;

    protected User(String userId, String fullName, String email) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public abstract String roleLabel();

    /** Only lecturers may add or edit questions. */
    public abstract boolean canManageQuestions();

    public String displayTitle() {
        return fullName + " (" + roleLabel() + ")";
    }

    @Override
    public String toString() {
        return displayTitle();
    }
}
