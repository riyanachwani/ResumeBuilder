import java.util.List;

/**
 * Plain Java checks for the parts of Resume Builder that don't need a
 * window. Run with "ant selftest", or compile src and test together and run
 * this class. Exits with a non-zero status when any check fails.
 */
public class ResumeTests {

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        formatterEscapesHtml();
        formatterKeepsLineBreaks();
        formatterSkipsBlankBullets();
        formatterGuardsPlainHtml();
        dataTrimsAndDropsBlanks();
        validatorAcceptsCompleteResume();
        validatorFlagsMissingNameAndEmail();
        validatorChecksEmail();
        validatorChecksPhone();
        validatorChecksUrl();
        validatorChecksYears();
        validatorChecksLengthsAndSkills();
        printableFitsPage();
        themeHelpers();
        resumeCleansEntries();
        resumeChecksPointToSections();
        storeRoundTrips();
        typesetterWraps();
        templatesDraw();
        printablePrintsOnePage();
        scoreRewardsCompleteness();

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void formatterEscapesHtml() {
        check("escape special characters", "C++ &amp; &lt;Java&gt; &quot;x&quot; &#39;y&#39;",
                ResumeFormatter.escape("C++ & <Java> \"x\" 'y'"));
        check("escape null", "", ResumeFormatter.escape(null));
    }

    static void formatterKeepsLineBreaks() {
        check("paragraph line breaks", "<html>a<br>b<br>c</html>", ResumeFormatter.paragraph(" a\nb\r\nc \n"));
        check("paragraph null", "<html></html>", ResumeFormatter.paragraph(null));
    }

    static void formatterSkipsBlankBullets() {
        check("bullets skip blanks", "<html><ul><li>Java</li><li>A &amp; B</li></ul></html>",
                ResumeFormatter.bulletList("Java", " ", null, " A & B "));
        check("bullets all blank", "", ResumeFormatter.bulletList("", "  "));
    }

    static void formatterGuardsPlainHtml() {
        check("plain text unchanged", "Riya & Co", ResumeFormatter.plain(" Riya & Co "));
        check("plain html escaped", "<html>&lt;html&gt;&lt;b&gt;x</html>", ResumeFormatter.plain("<html><b>x"));
    }

    static void dataTrimsAndDropsBlanks() {
        ResumeData d = new ResumeData(" Riya ", null, "", "", "", "", "", "", "",
                List.of(" Java ", "", "  "), null, List.of("Intern"));
        check("name trimmed", "Riya", d.name());
        check("null becomes empty", "", d.profile());
        check("skills cleaned", List.of("Java"), d.skills());
        check("null list empty", List.of(), d.certificates());
    }

    static void validatorAcceptsCompleteResume() {
        check("complete resume valid", List.of(), ResumeValidator.validate(sample()));
    }

    static void validatorFlagsMissingNameAndEmail() {
        ResumeData d = new ResumeData("", "", "", "", "", "", "", "", "", List.of("Java"), List.of(), List.of());
        List<String> problems = ResumeValidator.validate(d);
        check("missing name and email", 2, problems.size());
    }

    static void validatorChecksEmail() {
        check("email ok", true, ResumeValidator.isValidEmail("riya.n+cv@example.co.in"));
        check("email no at", false, ResumeValidator.isValidEmail("riya.example.com"));
        check("email no tld", false, ResumeValidator.isValidEmail("riya@example"));
        check("email space", false, ResumeValidator.isValidEmail("ri ya@example.com"));
    }

    static void validatorChecksPhone() {
        check("phone intl", true, ResumeValidator.isValidPhone("+91 98765 43210"));
        check("phone dashes", true, ResumeValidator.isValidPhone("(0731) 555-0101"));
        check("phone too short", false, ResumeValidator.isValidPhone("12345"));
        check("phone letters", false, ResumeValidator.isValidPhone("98765abc12"));
        check("phone too long", false, ResumeValidator.isValidPhone("1234567890123456"));
    }

    static void validatorChecksUrl() {
        check("url https", true, ResumeValidator.isValidUrl("https://github.com/riyanachwani"));
        check("url no scheme", true, ResumeValidator.isValidUrl("github.com/riyanachwani"));
        check("url no dot", false, ResumeValidator.isValidUrl("localhost"));
        check("url space", false, ResumeValidator.isValidUrl("github com/x"));
    }

    static void validatorChecksYears() {
        check("years short", true, ResumeValidator.isValidYearRange("2019-22"));
        check("years full", true, ResumeValidator.isValidYearRange("2019 - 2022"));
        check("years single", true, ResumeValidator.isValidYearRange("2022"));
        check("years present", true, ResumeValidator.isValidYearRange("2023-present"));
        check("years century", true, ResumeValidator.isValidYearRange("1998-02"));
        check("years backwards", false, ResumeValidator.isValidYearRange("2022-2019"));
        check("years text", false, ResumeValidator.isValidYearRange("last year"));
    }

    static void validatorChecksLengthsAndSkills() {
        ResumeData d = new ResumeData("x".repeat(61), "y".repeat(601), "", "a@b.co", "", "", "", "", "",
                List.of(), List.of(), List.of());
        check("long name, long profile, no skills", 3, ResumeValidator.validate(d).size());
    }

    static void printableFitsPage() {
        check("scale keeps ratio", 0.5, ResumePrintable.fitScale(1000, 800, 500, 600));
        check("scale zero size", 1.0, ResumePrintable.fitScale(0, 800, 500, 600));
    }

    static void themeHelpers() {
        check("hex", "#6e1f2b", Theme.hex(Theme.OXBLOOD));
        check("text on dark", java.awt.Color.WHITE, Theme.textOn(Theme.OXBLOOD));
        check("text on light", Theme.INK, Theme.textOn(Theme.PARCHMENT));
    }

    static void resumeCleansEntries() {
        Resume r = new Resume(" Riya ", "", "", "", "", "", "",
                java.util.Arrays.asList(new Resume.Job(" ", "", "", ""), new Resume.Job("Intern", " ACME ", "", ""), null),
                List.of(new Resume.School("", "", "", "")),
                List.of(" Java ", " "), null);
        check("resume name trimmed", "Riya", r.name());
        check("blank jobs dropped", 1, r.jobs().size());
        check("job trimmed", "ACME", r.jobs().get(0).organisation());
        check("blank schools dropped", 0, r.schools().size());
        check("skills cleaned", List.of("Java"), r.skills());
        check("contact line", List.of("riya@example.com", "+91 98765 43210", "Indore, India", "github.com/riyanachwani"),
                Resume.sample().contactLine());
    }

    static void resumeChecksPointToSections() {
        check("sample passes", List.of(), ResumeValidator.check(Resume.sample()));
        List<ResumeValidator.Problem> problems = ResumeValidator.check(Resume.empty());
        check("empty resume problems", 3, problems.size());
        check("first problem section", ResumeValidator.Section.PERSONAL, problems.get(0).section());
        check("last problem section", ResumeValidator.Section.SKILLS, problems.get(2).section());
        Resume badYears = new Resume("A", "", "a@b.co", "", "", "", "", List.of(new Resume.Job("", "Org", "", "")),
                List.of(new Resume.School("BCA", "", "2022-2019", "")), List.of("Java"), List.of());
        List<ResumeValidator.Problem> found = ResumeValidator.check(badYears);
        check("job without role and bad years", 2, found.size());
        check("job problem section", ResumeValidator.Section.EXPERIENCE, found.get(0).section());
    }

    static void storeRoundTrips() {
        try {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("resume-test");
            java.nio.file.Path file = ResumeStore.withExtension(dir.resolve("mine"));
            check("extension added", "mine.resume", file.getFileName().toString());
            check("extension kept", "a.resume", ResumeStore.withExtension(dir.resolve("a.resume")).getFileName().toString());
            Resume original = Resume.sample();
            ResumeStore.save(new ResumeStore.Saved(original, "sidebar", "#123456"), file);
            ResumeStore.Saved back = ResumeStore.load(file);
            check("round trip resume", original, back.resume());
            check("round trip template", "sidebar", back.templateId());
            check("round trip accent", "#123456", back.accentHex());
            java.nio.file.Path other = dir.resolve("other.txt");
            java.nio.file.Files.writeString(other, "hello=world");
            boolean refused = false;
            try {
                ResumeStore.load(other);
            } catch (java.io.IOException expected) {
                refused = true;
            }
            check("foreign file refused", true, refused);
        } catch (java.io.IOException e) {
            check("store io", "no error", e.toString());
        }
    }

    static void typesetterWraps() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(10, 10, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Typesetter t = new Typesetter(img.createGraphics());
        java.awt.Font f = Typesetter.sans(java.awt.Font.PLAIN, 10f);
        List<String> rows = t.wrap("one two three four five six seven eight nine ten", f, 60);
        check("wrap makes several rows", true, rows.size() > 2);
        boolean allFit = rows.stream().allMatch(row -> t.width(row, f) <= 60 || !row.contains(" "));
        check("wrapped rows fit", true, allFit);
        check("wrap keeps line breaks", 2, t.wrap("a\nb", f, 500).size());
        check("wrap empty", 0, t.wrap("", f, 100).size());
        check("fit shortens", true, t.fit("a very long line of text that will not fit", f, 50).endsWith("\u2026"));
        check("fit keeps short", "ok", t.fit("ok", f, 50));
    }

    static void templatesDraw() {
        check("unknown id falls back", Templates.all().get(0), Templates.byId("nope"));
        for (ResumeTemplate template : Templates.all()) {
            check("template found " + template.id(), template, Templates.byId(template.id()));
            boolean sampleOverflow = drawn(template, Resume.sample());
            check(template.id() + " sample fits one page", false, sampleOverflow);
            drawn(template, Resume.empty());
            List<Resume.Job> many = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                many.add(new Resume.Job("Role " + i, "Org", "2020", "Did a lot of things over a long time."));
            }
            Resume big = new Resume("A", "B", "a@b.co", "", "", "", "", many, List.of(), List.of("Java"), List.of());
            check(template.id() + " notices overflow", true, drawn(template, big));
        }
    }

    static void printablePrintsOnePage() {
        TemplatePrintable printable = new TemplatePrintable(Resume.sample(), Templates.all().get(0),
                Templates.all().get(0).defaultAccent());
        java.awt.print.PageFormat format = TemplatePrintable.a4(new java.awt.print.PageFormat());
        check("a4 width", 595.0, Math.rint(format.getWidth()));
        check("a4 height", 842.0, Math.rint(format.getHeight()));
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(595, 842,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        check("first page prints", java.awt.print.Printable.PAGE_EXISTS, printable.print(g, format, 0));
        check("no second page", java.awt.print.Printable.NO_SUCH_PAGE, printable.print(g, format, 1));
        g.dispose();
        java.awt.image.BufferedImage png = printable.toImage(2);
        check("image is twice the page", 1190, png.getWidth());
        check("image corner is white", 0xFFFFFF, png.getRGB(2, 2) & 0xFFFFFF);
    }

    static void scoreRewardsCompleteness() {
        ResumeScore.Result full = ResumeScore.of(Resume.sample());
        check("sample scores 100", 100, full.score());
        check("sample has no tips", true, full.tips().isEmpty());
        ResumeScore.Result empty = ResumeScore.of(Resume.empty());
        check("empty scores 0", 0, empty.score());
        check("empty first tip is to fix problems", "Fix the sections marked in amber.", empty.nextTip());
        Resume partial = new Resume("Riya", "", "riya@example.com", "", "", "", "", List.of(), List.of(),
                List.of("Java"), List.of());
        ResumeScore.Result p = ResumeScore.of(partial);
        check("partial score", 30, p.score());
        check("partial suggests a headline", true, p.tips().contains("Add a headline, like the role you want."));
    }

    private static boolean drawn(ResumeTemplate template, Resume resume) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(595, 842, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        try {
            return template.paint(g, resume, template.defaultAccent());
        } finally {
            g.dispose();
        }
    }

    private static ResumeData sample() {
        return new ResumeData("Riya Nachwani", "Software engineer.", "+91 98765 43210",
                "riya@example.com", "github.com/riyanachwani", "2018-19", "School", "2019-22", "BCA",
                List.of("Java", "MySQL"), List.of("Java certificate"), List.of("Java Intern"));
    }

    private static void check(String name, Object expected, Object actual) {
        if (java.util.Objects.equals(expected, actual)) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL " + name + ": expected <" + expected + "> but got <" + actual + ">");
        }
    }
}
