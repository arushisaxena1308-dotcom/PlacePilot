package placement;

/** Simple data holders (Java records) used to carry rows from the database to the HTML pages. */
public final class Models {
    private Models() {}

    public record Student(int id, String name, String email, String branch, double cgpa, int year) {}

    public record Company(int id, String name, String role, double packageLpa, double minCgpa) {}

    public record Application(int id, String studentName, String companyName, String status, String appliedOn) {}

    public record Interview(int id, String studentName, String companyName, String round, String date, String remarks) {}

    public record Summary(int students, int companies, int applications, int placed) {}

    public record CompanyStat(String company, int applicants, int selected) {}

    public record BranchStat(String branch, int total, int placed) {}

    public record Placement(String student, String branch, String company, String role, double packageLpa) {}
}
