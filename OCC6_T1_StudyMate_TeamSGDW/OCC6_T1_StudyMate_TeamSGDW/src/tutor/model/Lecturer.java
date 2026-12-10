package tutor.model;

/** A lecturer who maintains the question bank and reviews class results. */
public class Lecturer extends User {

    private final String department;
    private final String office;

    public Lecturer(String staffId, String fullName, String email, String department,
            String office) {
        super(staffId, fullName, email);
        this.department = department;
        this.office = office;
    }

    public String getStaffId() {
        return getUserId();
    }

    public String getDepartment() {
        return department;
    }

    public String getOffice() {
        return office;
    }

    @Override
    public String roleLabel() {
        return "Lecturer";
    }

    @Override
    public boolean canManageQuestions() {
        return true;
    }

    @Override
    public String displayTitle() {
        return getFullName() + " | " + department;
    }
}
