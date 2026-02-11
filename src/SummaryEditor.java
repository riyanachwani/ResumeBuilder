import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/** Step 2: a short summary, with a live count against the limit. */
class SummaryEditor extends SectionEditor {

    private final JTextArea summary = HintField.area(
            "Two or three sentences on what you do and what you're looking for.", 8);
    private final JLabel counter = Studio.label("", Font.PLAIN, 11.5f, Studio.MUTED);
    private boolean loading;

    SummaryEditor() {
        super(ResumeValidator.Section.SUMMARY, "Summary",
                "A short pitch under your name. Keep it to a few lines.");
        HintField.onChange(summary, () -> {
            draft.summary = summary.getText();
            updateCounter();
            if (!loading) {
                changed();
            }
        });
        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(Studio.padding(6, 0, 0, 0));
        foot.add(Studio.label("Tip: start with your role and strongest skill.", Font.PLAIN, 11.5f, Studio.MUTED),
                BorderLayout.WEST);
        foot.add(counter, BorderLayout.EAST);
        JPanel area = new JPanel(new BorderLayout());
        area.setOpaque(false);
        area.add(summary, BorderLayout.CENTER);
        area.add(foot, BorderLayout.SOUTH);
        add(Scrolls.plain(new Form().full("Professional summary", area).end()));
        updateCounter();
    }

    private void updateCounter() {
        int length = summary.getText().strip().length();
        int max = ResumeValidator.MAX_PROFILE_LENGTH;
        counter.setText(length + " / " + max);
        counter.setForeground(length > max ? Studio.DANGER : length > max * 0.85 ? Studio.WARN : Studio.MUTED);
    }

    @Override
    void fill() {
        loading = true;
        summary.setText(draft.summary);
        summary.setCaretPosition(0);
        loading = false;
        updateCounter();
    }

    @Override
    String summary() {
        int words = draft.summary.isBlank() ? 0 : draft.summary.strip().split("\\s+").length;
        return words == 0 ? "Not written yet" : words + " words";
    }
}
