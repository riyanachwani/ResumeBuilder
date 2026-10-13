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

    final Draft draft;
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
    private final StudioButton back = new StudioButton("Back", StudioButton.Kind.SECONDARY);
    private final StudioButton next = new StudioButton("Next", StudioButton.Kind.PRIMARY);
    private int current;

    public ResumeStudio(Resume resume) {
        super("Resume Builder");
        this.draft = Draft.of(resume);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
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
            editor.onChange = this::refresh;
            deck.add(editor, editor.section.name());
        }
        rail.onSelect(this::open);
        strip.onPick(this::useTemplate);
        accents.onPick(color -> {
            accent = color;
            refresh();
        });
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
        page.show(resume, template, accent);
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
        bar.add(brand, BorderLayout.WEST);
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
        SwingUtilities.invokeLater(() -> new ResumeStudio(Resume.sample()).setVisible(true));
    }
}
