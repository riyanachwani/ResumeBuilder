import java.util.List;

/**
 * Writes the resume as plain text with simple headings. Many job sites
 * read resumes with automated systems that handle plain text best, and a
 * text copy is handy for pasting into application forms.
 */
public final class PlainTextResume {

    private PlainTextResume() {
    }

    public static String of(Resume r) {
        StringBuilder out = new StringBuilder();
        if (!r.name().isEmpty()) {
            out.append(r.name().toUpperCase()).append('\n');
        }
        if (!r.headline().isEmpty()) {
            out.append(r.headline()).append('\n');
        }
        List<String> contact = r.contactLine();
        if (!contact.isEmpty()) {
            out.append(String.join(" | ", contact)).append('\n');
        }
        if (!r.summary().isEmpty()) {
            section(out, "Summary");
            out.append(r.summary().strip()).append('\n');
        }
        if (!r.jobs().isEmpty()) {
            section(out, "Experience");
            for (Resume.Job job : r.jobs()) {
                out.append(join(job.role(), job.organisation(), job.period())).append('\n');
                if (!job.details().isEmpty()) {
                    for (String line : job.details().split("\\R")) {
                        if (!line.isBlank()) {
                            out.append("- ").append(line.strip()).append('\n');
                        }
                    }
                }
                out.append('\n');
            }
            trimBlank(out);
        }
        if (!r.schools().isEmpty()) {
            section(out, "Education");
            for (Resume.School s : r.schools()) {
                out.append(join(s.course(), s.institution(), s.period())).append('\n');
                if (!s.result().isEmpty()) {
                    out.append(s.result()).append('\n');
                }
            }
        }
        if (!r.skills().isEmpty()) {
            section(out, "Skills");
            out.append(String.join(", ", r.skills())).append('\n');
        }
        if (!r.certificates().isEmpty()) {
            section(out, "Certificates");
            for (String c : r.certificates()) {
                out.append("- ").append(c).append('\n');
            }
        }
        return out.toString();
    }

    private static void section(StringBuilder out, String title) {
        trimBlank(out);
        if (out.length() > 0) {
            out.append('\n');
        }
        out.append(title.toUpperCase()).append('\n');
    }

    private static String join(String... parts) {
        StringBuilder line = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (line.length() > 0) {
                    line.append(", ");
                }
                line.append(part);
            }
        }
        return line.toString();
    }

    private static void trimBlank(StringBuilder out) {
        while (out.length() > 1 && out.charAt(out.length() - 1) == '\n' && out.charAt(out.length() - 2) == '\n') {
            out.setLength(out.length() - 1);
        }
    }
}
