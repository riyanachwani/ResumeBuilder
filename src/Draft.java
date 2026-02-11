import java.util.ArrayList;
import java.util.List;

/**
 * The resume while it is being edited. The editors change these fields
 * freely, and {@link #toResume()} turns them into a clean {@link Resume}
 * for the page, the checks and saving.
 */
final class Draft {

    String name = "";
    String headline = "";
    String email = "";
    String phone = "";
    String location = "";
    String website = "";
    String summary = "";
    final List<Resume.Job> jobs = new ArrayList<>();
    final List<Resume.School> schools = new ArrayList<>();
    final List<String> skills = new ArrayList<>();
    final List<String> certificates = new ArrayList<>();

    static Draft of(Resume resume) {
        Draft d = new Draft();
        d.name = resume.name();
        d.headline = resume.headline();
        d.email = resume.email();
        d.phone = resume.phone();
        d.location = resume.location();
        d.website = resume.website();
        d.summary = resume.summary();
        d.jobs.addAll(resume.jobs());
        d.schools.addAll(resume.schools());
        d.skills.addAll(resume.skills());
        d.certificates.addAll(resume.certificates());
        return d;
    }

    Resume toResume() {
        return new Resume(name, headline, email, phone, location, website, summary,
                jobs, schools, skills, certificates);
    }
}
