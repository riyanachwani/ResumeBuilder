import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

/**
 * The Resume Builder studio. Sections run down the left, the section being
 * edited sits in the middle, and the real page, in the chosen template,
 * updates on the right with every keystroke.
 */
public class ResumeStudio extends JFrame {

    Draft draft;
    java.nio.file.Path file;
    boolean dirty;
    private final JLabel docName = Studio.label("", Font.PLAIN, 13f, Studio.ON_DARK_MUTED);
    final List<SectionEditor> editors = new ArrayList<>();
    final SectionRail rail = new SectionRail();
    final LivePage page = new LivePage();
    final TemplateStrip strip = new TemplateStrip();
    final AccentPicker accents = new AccentPicker();
    ResumeTemplate template = Templates.all().get(0);
    Color accent = template.defaultAccent();

    private final CardLayout cards = new CardLayout();
    private final JPanel deck = new JPanel(cards);
    private final JLabel step = Studio.label("", Font.BOLD, 11f, Studio.CYAN_DEEP);
    private final JLabel title = Studio.label("", Font.BOLD, 22f, Studio.INK);
    private final JLabel hint = Studio.label("", Font.PLAIN, 13f, Studio.MUTED);
    private final JLabel issues = new JLabel();
    private final StudioButton back = new StudioButton("Back", StudioButton.Kind.SECONDARY);
    private final StudioButton next = new StudioButton("Next", StudioButton.Kind.PRIMARY);
    private int current;
    private final javax.swing.Timer autosave = new javax.swing.Timer(1500, e -> writeAutosave());

    /** Where work in progress is kept between runs. */
    static final java.nio.file.Path AUTOSAVE = java.nio.file.Path.of(System.getProperty("user.home"),
            ".resumebuilder", "autosave." + ResumeStore.EXTENSION);
    private static final java.util.prefs.Preferences PREFS =
            java.util.prefs.Preferences.userNodeForPackage(ResumeStudio.class);

    public ResumeStudio(Resume resume) {
        super("Resume Builder");
        this.draft = Draft.of(resume);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (confirmDiscard()) {
                    writeAutosave();
                    dispose();
                    System.exit(0);
                }
            }
        });
        setMinimumSize(new Dimension(1180, 760));

        editors.add(new PersonalEditor());
        editors.add(new SummaryEditor());
        editors.add(new ExperienceEditor());
        editors.add(new EducationEditor());
        editors.add(new SkillsEditor());
        editors.add(new CertificatesEditor());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Studio.DESK);
        root.add(topBar(), BorderLayout.NORTH);
        root.add(rail, BorderLayout.WEST);
        JPanel work = new JPanel(new BorderLayout());
        work.add(editorPanel(), BorderLayout.WEST);
        work.add(canvas(), BorderLayout.CENTER);
        root.add(work, BorderLayout.CENTER);
        setContentPane(root);

        for (SectionEditor editor : editors) {
            editor.load(draft);
            editor.onChange = () -> {
                dirty = true;
                refresh();
                autosave.restart();
            };
            deck.add(editor, editor.section.name());
        }
        shortcuts();
        rail.onSelect(this::open);
        strip.onPick(t -> {
            useTemplate(t);
            dirty = true;
            refresh();
            autosave.restart();
        });
        accents.onPick(color -> {
            accent = color;
            dirty = true;
            refresh();
            autosave.restart();
        });
        autosave.setRepeats(false);
        back.addActionListener(e -> open(current - 1));
        next.addActionListener(e -> open(current + 1));
        open(0);
        refresh();
        setSize(1320, 860);
        setLocationRelativeTo(null);
    }

    /** Shows one section in the editor. */
    void open(int index) {
        if (index < 0 || index >= editors.size()) {
            return;
        }
        current = index;
        SectionEditor editor = editors.get(index);
        cards.show(deck, editor.section.name());
        editor.scrollToTop();
        step.setText("STEP " + (index + 1) + " OF " + editors.size());
        title.setText(editor.title);
        hint.setText(editor.hint);
        back.setVisible(index > 0);
        next.setVisible(index < editors.size() - 1);
        if (index < editors.size() - 1) {
            next.setText("Next: " + editors.get(index + 1).title);
        }
        rail.setSelected(index);
        showIssues(ResumeValidator.check(draft.toResume()));
    }

    /** Lists what needs fixing in the open section, under its title. */
    private void showIssues(List<ResumeValidator.Problem> problems) {
        if (editors.isEmpty()) {
            return;
        }
        ResumeValidator.Section section = editors.get(current).section;
        boolean filled = hasContent(draft.toResume(), section);
        StringBuilder html = new StringBuilder();
        for (ResumeValidator.Problem p : problems) {
            if (p.section() == section) {
                html.append("<div style='margin-top:2px'>\u2022 ")
                        .append(Studio.escape(p.message())).append("</div>");
            }
        }
        issues.setVisible(filled && html.length() > 0);
        issues.setText("<html><div style='width:300px'><b>To fix</b>" + html + "</div></html>");
    }

    /** Redraws the page and the rail after any change. */
    void refresh() {
        Resume resume = draft.toResume();
        List<ResumeValidator.Problem> problems = ResumeValidator.check(resume);
        List<SectionRail.Item> items = new ArrayList<>();
        for (SectionEditor editor : editors) {
            int count = (int) problems.stream().filter(p -> p.section() == editor.section).count();
            boolean filled = hasContent(resume, editor.section);
            SectionRail.State state = !filled ? SectionRail.State.EMPTY
                    : count > 0 ? SectionRail.State.NEEDS_WORK : SectionRail.State.DONE;
            items.add(new SectionRail.Item(editor.title, editor.summary(), state, count));
        }
        rail.setItems(items);
        rail.setScore(ResumeScore.of(resume));
        showIssues(problems);
        page.show(resume, template, accent);
        String name = file == null ? "Untitled resume" : file.getFileName().toString();
        docName.setText((dirty ? "\u2022 " : "") + name);
        setTitle(name + " \u2013 Resume Builder");
        strip.show(resume, template);
        accents.show(template.defaultAccent(), accent);
    }

    /** Switches template, moving to its own colour unless a custom one was picked. */
    void useTemplate(ResumeTemplate next) {
        if (accent.equals(template.defaultAccent())) {
            accent = next.defaultAccent();
        }
        template = next;
        refresh();
    }

    private JComponent canvas() {
        JPanel canvas = new JPanel(new BorderLayout());
        canvas.setBackground(Studio.DESK);
        JPanel tools = new JPanel(new BorderLayout());
        tools.setOpaque(false);
        tools.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Studio.CHROME_LINE));
        JLabel tl = Studio.label("TEMPLATE", Font.BOLD, 10.5f, Studio.ON_DARK_MUTED);
        tl.setBorder(Studio.padding(14, 22, 0, 0));
        tools.add(tl, BorderLayout.NORTH);
        tools.add(strip, BorderLayout.CENTER);
        JPanel colourRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        colourRow.setOpaque(false);
        colourRow.setBorder(Studio.padding(0, 16, 12, 16));
        colourRow.add(Studio.label("ACCENT", Font.BOLD, 10.5f, Studio.ON_DARK_MUTED));
        colourRow.add(accents);
        tools.add(colourRow, BorderLayout.SOUTH);
        canvas.add(tools, BorderLayout.NORTH);
        canvas.add(page, BorderLayout.CENTER);
        return canvas;
    }

    static boolean hasContent(Resume r, ResumeValidator.Section section) {
        return switch (section) {
            case PERSONAL -> !(r.name() + r.headline() + r.email() + r.phone() + r.location() + r.website()).isBlank();
            case SUMMARY -> !r.summary().isBlank();
            case EXPERIENCE -> !r.jobs().isEmpty();
            case EDUCATION -> !r.schools().isEmpty();
            case SKILLS -> !r.skills().isEmpty();
            case CERTIFICATES -> !r.certificates().isEmpty();
        };
    }

    private JComponent topBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Studio.CHROME);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Studio.CHROME_LINE),
                Studio.padding(10, 18, 10, 18)));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.add(new Monogram());
        brand.add(Studio.label("Resume Builder", Font.BOLD, 15f, Studio.ON_DARK));
        JLabel divider = Studio.label("/", Font.PLAIN, 13f, Studio.CHROME_LINE);
        brand.add(divider);
        brand.add(docName);
        bar.add(brand, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(action("New", StudioButton.Kind.ON_DARK, this::newResume));
        actions.add(action("Open", StudioButton.Kind.ON_DARK, this::openFile));
        actions.add(action("Save", StudioButton.Kind.ON_DARK, this::save));
        actions.add(javax.swing.Box.createHorizontalStrut(6));
        StudioButton export = new StudioButton("Export", StudioButton.Kind.PRIMARY);
        export.addActionListener(e -> exportMenu().show(export, 0, export.getHeight() + 4));
        actions.add(export);
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private JComponent editorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Studio.PANEL);
        panel.setPreferredSize(new Dimension(430, 600));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Studio.LINE));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setBorder(Studio.padding(26, 28, 18, 28));
        for (JLabel label : new JLabel[]{step, title, hint}) {
            label.setAlignmentX(LEFT_ALIGNMENT);
            head.add(label);
            head.add(Box.createVerticalStrut(label == step ? 6 : 4));
        }
        issues.setFont(Studio.font(Font.PLAIN, 12.5f));
        issues.setForeground(new Color(0x6B4A00));
        issues.setOpaque(true);
        issues.setBackground(new Color(0xFFF4D6));
        issues.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, Studio.WARN), Studio.padding(8, 10, 8, 10)));
        issues.setAlignmentX(LEFT_ALIGNMENT);
        issues.setVisible(false);
        head.add(Box.createVerticalStrut(8));
        head.add(issues);
        panel.add(head, BorderLayout.NORTH);

        deck.setOpaque(false);
        deck.setBorder(Studio.padding(4, 28, 0, 24));
        panel.add(deck, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Studio.LINE),
                Studio.padding(14, 28, 16, 28)));
        foot.add(back, BorderLayout.WEST);
        foot.add(next, BorderLayout.EAST);
        panel.add(foot, BorderLayout.SOUTH);
        return panel;
    }

    private StudioButton action(String text, StudioButton.Kind kind, Runnable run) {
        StudioButton b = new StudioButton(text, kind);
        b.addActionListener(e -> run.run());
        return b;
    }

    private void shortcuts() {
        int mod = java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        bind(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S, mod), "save", this::save);
        bind(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_O, mod), "open", this::openFile);
        bind(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, mod), "new", this::newResume);
        bind(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_P, mod), "print", this::print);
    }

    void bind(javax.swing.KeyStroke key, String name, Runnable run) {
        javax.swing.JComponent root = getRootPane();
        root.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, name);
        root.getActionMap().put(name, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                run.run();
            }
        });
    }

    private javax.swing.JPopupMenu exportMenu() {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem pdf = new javax.swing.JMenuItem("Print or save as PDF\u2026");
        pdf.addActionListener(e -> print());
        javax.swing.JMenuItem png = new javax.swing.JMenuItem("Save as PNG image\u2026");
        png.addActionListener(e -> exportImage());
        javax.swing.JMenuItem txt = new javax.swing.JMenuItem("Save as plain text\u2026");
        txt.addActionListener(e -> exportText());
        javax.swing.JMenuItem copy = new javax.swing.JMenuItem("Copy as plain text");
        copy.addActionListener(e -> java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                new java.awt.datatransfer.StringSelection(PlainTextResume.of(draft.toResume())), null));
        for (javax.swing.JMenuItem item : new javax.swing.JMenuItem[]{pdf, png, txt, copy}) {
            item.setFont(Studio.font(Font.PLAIN, 13f));
            item.setBorder(Studio.padding(8, 12, 8, 16));
            menu.add(item);
        }
        return menu;
    }

    /** Warns about problems first, then returns true if the person wants to go ahead. */
    private boolean readyToExport() {
        List<ResumeValidator.Problem> problems = ResumeValidator.check(draft.toResume());
        if (problems.isEmpty() && !page.overflows()) {
            return true;
        }
        StringBuilder text = new StringBuilder();
        for (ResumeValidator.Problem p : problems) {
            text.append("\u2022 ").append(p.message()).append('\n');
        }
        if (page.overflows()) {
            text.append("\u2022 The resume runs past one page, so the end will be cut off.\n");
        }
        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "A few things need a look before this goes out:\n\n" + text + "\nExport anyway?",
                "Check your resume", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        return answer == javax.swing.JOptionPane.YES_OPTION;
    }

    void print() {
        if (!readyToExport()) {
            return;
        }
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setJobName(draft.name.isBlank() ? "Resume" : draft.name.strip() + " resume");
        job.setPrintable(new TemplatePrintable(draft.toResume(), template, accent),
                TemplatePrintable.a4(job.defaultPage()));
        if (!job.printDialog()) {
            return;
        }
        try {
            job.print();
        } catch (java.awt.print.PrinterException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "The resume couldn't be printed.\n" + ex.getMessage(),
                    "Couldn't print", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    void exportImage() {
        if (!readyToExport()) {
            return;
        }
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG image (*.png)", "png"));
        String base = draft.name.isBlank() ? "resume" : draft.name.strip().replaceAll("[^A-Za-z0-9 _-]", "");
        chooser.setSelectedFile(new java.io.File(base + ".png"));
        if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".png")) {
            target = new java.io.File(target.getParentFile(), target.getName() + ".png");
        }
        try {
            javax.imageio.ImageIO.write(new TemplatePrintable(draft.toResume(), template, accent).toImage(3),
                    "png", target);
        } catch (java.io.IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "The image couldn't be saved.\n" + ex.getMessage(),
                    "Couldn't save image", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Saves a plain-text copy for job sites that read resumes automatically. */
    void exportText() {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text file (*.txt)", "txt"));
        String base = draft.name.isBlank() ? "resume" : draft.name.strip().replaceAll("[^A-Za-z0-9 _-]", "");
        chooser.setSelectedFile(new java.io.File(base + ".txt"));
        if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            target = new java.io.File(target.getParentFile(), target.getName() + ".txt");
        }
        try {
            java.nio.file.Files.writeString(target.toPath(), PlainTextResume.of(draft.toResume()));
        } catch (java.io.IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "The text file couldn't be saved.\n" + ex.getMessage(),
                    "Couldn't save text", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Keeps a copy of the work in progress in the home folder, so closing
     * the app or a crash never loses it. The next start picks it up again.
     */
    void writeAutosave() {
        autosave.stop();
        try {
            java.nio.file.Files.createDirectories(AUTOSAVE.getParent());
            ResumeStore.save(new ResumeStore.Saved(draft.toResume(), template.id(), Studio.hex(accent)), AUTOSAVE);
            PREFS.put("file", file == null ? "" : file.toString());
            PREFS.putBoolean("dirty", dirty);
        } catch (java.io.IOException | RuntimeException ex) {
            // Autosave is a safety net; a failure here shouldn't interrupt editing.
        }
    }

    /** Opens the studio on the last work in progress, or on the sample the first time. */
    static ResumeStudio restore() {
        ResumeStudio studio = new ResumeStudio(Resume.sample());
        if (java.nio.file.Files.isRegularFile(AUTOSAVE)) {
            try {
                ResumeStore.Saved saved = ResumeStore.load(AUTOSAVE);
                ResumeTemplate t = Templates.byId(saved.templateId());
                String last = PREFS.get("file", "");
                studio.loadResume(saved.resume(), t, Studio.parse(saved.accentHex(), t.defaultAccent()),
                        last.isEmpty() ? null : java.nio.file.Path.of(last));
                studio.dirty = PREFS.getBoolean("dirty", false);
                studio.refresh();
            } catch (java.io.IOException | RuntimeException ex) {
                // A damaged autosave just means starting from the sample.
            }
        }
        return studio;
    }

    /** Puts a whole resume into the editors, for New, Open and the sample. */
    void loadResume(Resume resume, ResumeTemplate useTemplate, Color useAccent, java.nio.file.Path from) {
        draft = Draft.of(resume);
        template = useTemplate;
        accent = useAccent;
        file = from;
        for (SectionEditor editor : editors) {
            editor.load(draft);
        }
        dirty = false;
        open(0);
        refresh();
    }

    private void newResume() {
        if (!confirmDiscard()) {
            return;
        }
        Object[] choices = {"Start blank", "Start from the sample", "Cancel"};
        int pick = javax.swing.JOptionPane.showOptionDialog(this,
                "Start with an empty resume, or with a filled-in example you can edit?",
                "New resume", javax.swing.JOptionPane.DEFAULT_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE,
                null, choices, choices[0]);
        if (pick == 0 || pick == 1) {
            loadResume(pick == 0 ? Resume.empty() : Resume.sample(), template, accent, null);
        }
    }

    private javax.swing.JFileChooser chooser() {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser(
                file != null && file.getParent() != null ? file.getParent().toFile() : null);
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Resume files (*." + ResumeStore.EXTENSION + ")", ResumeStore.EXTENSION));
        return chooser;
    }

    private void openFile() {
        if (!confirmDiscard()) {
            return;
        }
        javax.swing.JFileChooser chooser = chooser();
        if (chooser.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.nio.file.Path path = chooser.getSelectedFile().toPath();
        try {
            ResumeStore.Saved saved = ResumeStore.load(path);
            ResumeTemplate t = Templates.byId(saved.templateId());
            loadResume(saved.resume(), t, Studio.parse(saved.accentHex(), t.defaultAccent()), path);
        } catch (java.io.IOException | RuntimeException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "That file couldn't be opened as a resume.\n" + ex.getMessage(),
                    "Couldn't open", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Saves to the current file, asking for a name the first time. Returns true when saved. */
    boolean save() {
        java.nio.file.Path target = file;
        if (target == null) {
            javax.swing.JFileChooser chooser = chooser();
            String suggested = draft.name.isBlank() ? "resume" : draft.name.strip().replaceAll("[^A-Za-z0-9 _-]", "");
            chooser.setSelectedFile(new java.io.File(suggested + "." + ResumeStore.EXTENSION));
            if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
                return false;
            }
            target = ResumeStore.withExtension(chooser.getSelectedFile().toPath());
        }
        try {
            ResumeStore.save(new ResumeStore.Saved(draft.toResume(), template.id(), Studio.hex(accent)), target);
            file = target;
            dirty = false;
            refresh();
            return true;
        } catch (java.io.IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "The resume couldn't be saved.\n" + ex.getMessage(),
                    "Couldn't save", javax.swing.JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Asks about unsaved changes. Returns true when it's fine to carry on. */
    boolean confirmDiscard() {
        if (!dirty) {
            return true;
        }
        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "Save the changes to this resume first?", "Unsaved changes",
                javax.swing.JOptionPane.YES_NO_CANCEL_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (answer == javax.swing.JOptionPane.YES_OPTION) {
            return save();
        }
        return answer == javax.swing.JOptionPane.NO_OPTION;
    }

    /** The app's mark: a little page with a folded corner. */
    static class Monogram extends JComponent {
        Monogram() {
            setPreferredSize(new Dimension(28, 28));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Studio.CYAN);
            g2.fillRoundRect(3, 1, 22, 26, 5, 5);
            g2.setColor(Studio.CHROME);
            g2.fillPolygon(new int[]{17, 25, 25}, new int[]{1, 1, 9}, 3);
            g2.setColor(new Color(0x0F8A9C));
            g2.fillPolygon(new int[]{17, 17, 25}, new int[]{1, 9, 9}, 3);
            g2.setColor(new Color(0x06262B));
            g2.fillRect(8, 11, 9, 2);
            g2.fillRect(8, 16, 12, 2);
            g2.fillRect(8, 21, 10, 2);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // The default look is fine.
        }
        SwingUtilities.invokeLater(() -> restore().setVisible(true));
    }
}
