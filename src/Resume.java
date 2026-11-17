import java.util.List;

/**
 * A complete resume: personal details, a summary, and any number of jobs,
 * schools, skills and certificates. Values are trimmed and blank entries are
 * dropped when the record is created, so every reader sees clean data.
 */
public record Resume(
        String name,
        String headline,
        String email,
        String phone,
        String location,
        String website,
        String summary,
        List<Job> jobs,
        List<School> schools,
        List<String> skills,
        List<String> certificates) {

    /** One job, internship or project. */
    public record Job(String role, String organisation, String period, String details) {

        public Job {
            role = clean(role);
            organisation = clean(organisation);
            period = clean(period);
            details = clean(details);
        }

        public boolean isBlank() {
            return role.isEmpty() && organisation.isEmpty() && period.isEmpty() && details.isEmpty();
        }
    }

    /** One school, college or course. */
    public record School(String course, String institution, String period, String result) {

        public School {
            course = clean(course);
            institution = clean(institution);
            period = clean(period);
            result = clean(result);
        }

        public boolean isBlank() {
            return course.isEmpty() && institution.isEmpty() && period.isEmpty() && result.isEmpty();
        }
    }

    public Resume {
        name = clean(name);
        headline = clean(headline);
        email = clean(email);
        phone = clean(phone);
        location = clean(location);
        website = clean(website);
        summary = clean(summary);
        jobs = jobs == null ? List.of() : jobs.stream().filter(j -> j != null && !j.isBlank()).toList();
        schools = schools == null ? List.of() : schools.stream().filter(s -> s != null && !s.isBlank()).toList();
        skills = cleanList(skills);
        certificates = cleanList(certificates);
    }

    /** An empty resume to start from. */
    public static Resume empty() {
        return new Resume("", "", "", "", "", "", "", List.of(), List.of(), List.of(), List.of());
    }

    /** A filled-in example that shows what a finished resume looks like. */
    public static Resume sample() {
        return new Resume(
                "Riya Nachwani",
                "Software Engineer",
                "riya@example.com",
                "+91 98765 43210",
                "Indore, India",
                "github.com/riyanachwani",
                "Software engineer who builds mobile apps, SDKs and AI agents. I enjoy turning rough ideas "
                + "into tidy, well-tested products and care about clean code and good user experience.",
                List.of(
                        new Job("Java Intern", "CodeClause", "2023", "Built small desktop tools in Java and Swing."),
                        new Job("Java Intern", "LetsGrowMore", "2023", "Worked on console and GUI exercises in Java."),
                        new Job("Full Stack Web Intern", "Bharat Intern", "2023", "Made responsive pages with HTML, CSS and JavaScript."),
                        new Job("Java Intern", "TechnoHacks", "2023", "Wrote Java programs around data handling and files.")),
                List.of(
                        new School("Bachelor of Computer Applications", "Medicaps University, Indore", "2019-22", "CGPA 9.86"),
                        new School("Higher Secondary (10+2)", "St. Mary's Higher Secondary School, Mhow", "2018-19", "90.6%")),
                List.of("Java", "MySQL", "HTML", "CSS", "Flutter", "Python"),
                List.of("Java Programming, GreatLearning", "Principles of Secure Coding, Coursera",
                        "MySQL Basics, GreatLearning", "Introduction to HTML, Coursera"));
    }

    /** The contact details that are filled in, in display order. */
    public List<String> contactLine() {
        return java.util.stream.Stream.of(email, phone, location, website)
                .filter(v -> !v.isEmpty())
                .toList();
    }

    static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static List<String> cleanList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream().map(Resume::clean).filter(v -> !v.isEmpty()).toList();
    }
}
