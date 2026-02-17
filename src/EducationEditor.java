import java.util.ArrayList;
import java.util.List;

/** Step 4: degrees, school and courses. */
class EducationEditor extends SectionEditor {

    private final EntryList list;

    EducationEditor() {
        super(ResumeValidator.Section.EDUCATION, "Education",
                "Degrees and school, with years and your result.");
        list = new EntryList("school",
                new String[]{"Course or degree", "School or university", "Years", "Result"},
                new String[]{"Bachelor of Computer Applications", "Medicaps University", "2019-22", "CGPA 9.86"},
                false, this::write);
        setBody(new Form().block(list).end());
    }

    private void write() {
        draft.schools.clear();
        for (String[] v : list.entries()) {
            draft.schools.add(new Resume.School(v[0], v[1], v[2], v[3]));
        }
        changed();
    }

    @Override
    void fill() {
        List<String[]> entries = new ArrayList<>();
        for (Resume.School s : draft.schools) {
            entries.add(new String[]{s.course(), s.institution(), s.period(), s.result()});
        }
        list.setEntries(entries);
    }

    @Override
    String summary() {
        long n = draft.schools.stream().filter(s -> !s.isBlank()).count();
        return n == 0 ? "No schools yet" : n + (n == 1 ? " entry" : " entries");
    }
}
