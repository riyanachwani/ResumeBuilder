import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Saves a resume, with the template and accent colour it uses, to a small
 * text file (".resume") and reads it back. The file is a plain properties
 * file, so it needs no extra libraries and can be opened in any editor.
 */
public final class ResumeStore {

    public static final String EXTENSION = "resume";
    private static final int FORMAT_VERSION = 1;

    /** What a saved file holds. */
    public record Saved(Resume resume, String templateId, String accentHex) {
    }

    private ResumeStore() {
    }

    public static void save(Saved saved, Path file) throws IOException {
        Properties p = toProperties(saved);
        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            p.store(out, "Resume Builder file");
        }
    }

    public static Saved load(Path file) throws IOException {
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(in);
        }
        if (!p.containsKey("version")) {
            throw new IOException("This isn't a Resume Builder file.");
        }
        return fromProperties(p);
    }

    /** Adds the .resume extension when the chosen file name has none. */
    public static Path withExtension(Path file) {
        String name = file.getFileName().toString();
        return name.toLowerCase().endsWith("." + EXTENSION) ? file : file.resolveSibling(name + "." + EXTENSION);
    }

    static Properties toProperties(Saved saved) {
        Resume r = saved.resume();
        Properties p = new Properties();
        p.setProperty("version", String.valueOf(FORMAT_VERSION));
        p.setProperty("template", nonNull(saved.templateId()));
        p.setProperty("accent", nonNull(saved.accentHex()));
        p.setProperty("name", r.name());
        p.setProperty("headline", r.headline());
        p.setProperty("email", r.email());
        p.setProperty("phone", r.phone());
        p.setProperty("location", r.location());
        p.setProperty("website", r.website());
        p.setProperty("summary", r.summary());
        for (int i = 0; i < r.jobs().size(); i++) {
            Resume.Job j = r.jobs().get(i);
            p.setProperty("job." + i + ".role", j.role());
            p.setProperty("job." + i + ".organisation", j.organisation());
            p.setProperty("job." + i + ".period", j.period());
            p.setProperty("job." + i + ".details", j.details());
        }
        for (int i = 0; i < r.schools().size(); i++) {
            Resume.School s = r.schools().get(i);
            p.setProperty("school." + i + ".course", s.course());
            p.setProperty("school." + i + ".institution", s.institution());
            p.setProperty("school." + i + ".period", s.period());
            p.setProperty("school." + i + ".result", s.result());
        }
        list(p, "skill", r.skills());
        list(p, "certificate", r.certificates());
        return p;
    }

    static Saved fromProperties(Properties p) {
        List<Resume.Job> jobs = new ArrayList<>();
        for (int i = 0; p.containsKey("job." + i + ".role"); i++) {
            jobs.add(new Resume.Job(p.getProperty("job." + i + ".role"),
                    p.getProperty("job." + i + ".organisation"),
                    p.getProperty("job." + i + ".period"),
                    p.getProperty("job." + i + ".details")));
        }
        List<Resume.School> schools = new ArrayList<>();
        for (int i = 0; p.containsKey("school." + i + ".course"); i++) {
            schools.add(new Resume.School(p.getProperty("school." + i + ".course"),
                    p.getProperty("school." + i + ".institution"),
                    p.getProperty("school." + i + ".period"),
                    p.getProperty("school." + i + ".result")));
        }
        Resume resume = new Resume(p.getProperty("name"), p.getProperty("headline"), p.getProperty("email"),
                p.getProperty("phone"), p.getProperty("location"), p.getProperty("website"),
                p.getProperty("summary"), jobs, schools, readList(p, "skill"), readList(p, "certificate"));
        return new Saved(resume, p.getProperty("template", ""), p.getProperty("accent", ""));
    }

    private static void list(Properties p, String key, List<String> values) {
        for (int i = 0; i < values.size(); i++) {
            p.setProperty(key + "." + i, values.get(i));
        }
    }

    private static List<String> readList(Properties p, String key) {
        List<String> out = new ArrayList<>();
        for (int i = 0; p.containsKey(key + "." + i); i++) {
            out.add(p.getProperty(key + "." + i));
        }
        return out;
    }

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }
}
