import java.util.ArrayList;
import java.util.List;

/** Step 3: jobs, internships and projects, newest first. */
class ExperienceEditor extends SectionEditor {

    private final EntryList list;

    ExperienceEditor() {
        super(ResumeValidator.Section.EXPERIENCE, "Experience",
                "Jobs, internships and projects. Put the newest first.");
        list = new EntryList("role",
                new String[]{"Role", "Company or project", "When", "What you did"},
                new String[]{"Java Intern", "CodeClause", "2023 or 2022-23", "One or two lines on what you built or improved."},
                true, this::write);
        setBody(new Form().block(list).end());
    }

    private void write() {
        draft.jobs.clear();
        for (String[] v : list.entries()) {
            draft.jobs.add(new Resume.Job(v[0], v[1], v[2], v[3]));
        }
        changed();
    }

    @Override
    void fill() {
        List<String[]> entries = new ArrayList<>();
        for (Resume.Job job : draft.jobs) {
            entries.add(new String[]{job.role(), job.organisation(), job.period(), job.details()});
        }
        list.setEntries(entries);
    }

    @Override
    String summary() {
        long n = draft.jobs.stream().filter(j -> !j.isBlank()).count();
        return n == 0 ? "No roles yet" : n + (n == 1 ? " role" : " roles");
    }
}
