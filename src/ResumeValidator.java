import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Checks a {@link ResumeData} before the preview is built and returns a
 * readable message for each problem found. An empty list means the resume is
 * ready.
 */
public final class ResumeValidator {

    public static final int MAX_NAME_LENGTH = 60;
    public static final int MAX_PROFILE_LENGTH = 600;

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_CHARS = Pattern.compile("^\\+?[0-9 ()\\-.]+$");
    private static final Pattern YEARS = Pattern.compile(
            "^(\\d{4})(?:\\s*[-–]\\s*(\\d{2}|\\d{4}|present|Present|PRESENT))?$");

    private ResumeValidator() {
    }

    public static List<String> validate(ResumeData data) {
        List<String> problems = new ArrayList<>();

        if (data.name().isEmpty()) {
            problems.add("Enter your name.");
        } else if (data.name().length() > MAX_NAME_LENGTH) {
            problems.add("Keep your name under " + MAX_NAME_LENGTH + " characters so it fits the header.");
        }

        if (data.email().isEmpty()) {
            problems.add("Enter your email address.");
        } else if (!isValidEmail(data.email())) {
            problems.add("The email address \"" + data.email() + "\" doesn't look right.");
        }

        if (!data.phone().isEmpty() && !isValidPhone(data.phone())) {
            problems.add("The phone number should have 7 to 15 digits, and may start with +.");
        }

        if (!data.url().isEmpty() && !isValidUrl(data.url())) {
            problems.add("The GitHub or portfolio link should be a web address, for example github.com/yourname.");
        }

        if (data.profile().length() > MAX_PROFILE_LENGTH) {
            problems.add("Shorten the profile to " + MAX_PROFILE_LENGTH + " characters so it fits on the page.");
        }

        checkYears("school", data.schoolYears(), problems);
        checkYears("degree", data.degreeYears(), problems);

        if (data.skills().isEmpty()) {
            problems.add("Add at least one skill.");
        }
        return problems;
    }

    /**
     * Checks a resume from the studio. Each problem names the section it
     * belongs to, so the editor can point the user straight to it.
     */
    public static List<Problem> check(Resume resume) {
        List<Problem> problems = new ArrayList<>();
        if (resume.name().isEmpty()) {
            problems.add(new Problem(Section.PERSONAL, "Enter your name."));
        } else if (resume.name().length() > MAX_NAME_LENGTH) {
            problems.add(new Problem(Section.PERSONAL, "Keep your name under " + MAX_NAME_LENGTH + " characters."));
        }
        if (resume.email().isEmpty()) {
            problems.add(new Problem(Section.PERSONAL, "Enter your email address."));
        } else if (!isValidEmail(resume.email())) {
            problems.add(new Problem(Section.PERSONAL, "The email address doesn't look right."));
        }
        if (!resume.phone().isEmpty() && !isValidPhone(resume.phone())) {
            problems.add(new Problem(Section.PERSONAL, "The phone number should have 7 to 15 digits."));
        }
        if (!resume.website().isEmpty() && !isValidUrl(resume.website())) {
            problems.add(new Problem(Section.PERSONAL, "The website should be a web address, like github.com/you."));
        }
        if (resume.summary().length() > MAX_PROFILE_LENGTH) {
            problems.add(new Problem(Section.SUMMARY, "Shorten the summary to " + MAX_PROFILE_LENGTH + " characters."));
        }
        for (Resume.Job job : resume.jobs()) {
            if (job.role().isEmpty()) {
                problems.add(new Problem(Section.EXPERIENCE, "Every experience entry needs a role."));
                break;
            }
        }
        for (Resume.School school : resume.schools()) {
            if (school.course().isEmpty() && school.institution().isEmpty()) {
                problems.add(new Problem(Section.EDUCATION, "Every education entry needs a course or an institution."));
                break;
            }
            if (!school.period().isEmpty() && !isValidYearRange(school.period())) {
                problems.add(new Problem(Section.EDUCATION,
                        "The years \"" + school.period() + "\" should look like 2019-22 or 2019-2022."));
            }
        }
        if (resume.skills().isEmpty()) {
            problems.add(new Problem(Section.SKILLS, "Add at least one skill."));
        }
        return problems;
    }

    /** The parts of the resume, in the order the studio shows them. */
    public enum Section {
        PERSONAL, SUMMARY, EXPERIENCE, EDUCATION, SKILLS, CERTIFICATES
    }

    /** A problem found in one section of the resume. */
    public record Problem(Section section, String message) {
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.strip()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || !PHONE_CHARS.matcher(phone.strip()).matches()) {
            return false;
        }
        long digits = phone.chars().filter(Character::isDigit).count();
        return digits >= 7 && digits <= 15;
    }

    public static boolean isValidUrl(String url) {
        if (url == null || url.isBlank() || url.contains(" ")) {
            return false;
        }
        String value = url.strip();
        if (!value.matches("(?i)^https?://.*")) {
            value = "https://" + value;
        }
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            return host != null && host.contains(".") && !host.startsWith(".") && !host.endsWith(".");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Accepts a single year (2022), a short range (2019-22), a full range
     * (2019-2022) or an open range (2023-present). The end year can't come
     * before the start year.
     */
    public static boolean isValidYearRange(String years) {
        if (years == null) {
            return false;
        }
        Matcher m = YEARS.matcher(years.strip());
        if (!m.matches()) {
            return false;
        }
        int start = Integer.parseInt(m.group(1));
        String end = m.group(2);
        if (end == null || end.equalsIgnoreCase("present")) {
            return true;
        }
        int endYear = end.length() == 2
                ? (start / 100) * 100 + Integer.parseInt(end)
                : Integer.parseInt(end);
        if (end.length() == 2 && endYear < start) {
            endYear += 100;
        }
        return endYear >= start && endYear - start <= 20;
    }

    private static void checkYears(String label, String years, List<String> problems) {
        if (!years.isEmpty() && !isValidYearRange(years)) {
            problems.add("The " + label + " years \"" + years + "\" should look like 2019-22 or 2019-2022.");
        }
    }
}
