import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Step 5: skills as tags. Type a skill and press Enter (commas add several
 * at once), click a tag to remove it, or pick from the suggestions.
 */
class SkillsEditor extends SectionEditor {

    static final List<String> SUGGESTIONS = List.of(
            "Java", "Python", "SQL", "Git", "REST APIs", "Spring Boot", "JavaScript", "React",
            "Android", "Flutter", "Data structures", "Problem solving", "Teamwork", "Communication");

    private final JTextField input = HintField.field("Type a skill and press Enter");
    private final JPanel chips = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 6));
    private final JPanel suggestions = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 6));
    private final JLabel empty = Studio.label("No skills yet. Add the ones you'd be happy to be asked about.",
            Font.PLAIN, 12.5f, Studio.MUTED);

    SkillsEditor() {
        super(ResumeValidator.Section.SKILLS, "Skills",
                "Tools, languages and strengths. Six to twelve reads well.");
        chips.setOpaque(false);
        suggestions.setOpaque(false);
        input.addActionListener(e -> {
            addAll(input.getText());
            input.setText("");
        });
        StudioButton add = new StudioButton("Add", StudioButton.Kind.SECONDARY);
        add.addActionListener(e -> {
            addAll(input.getText());
            input.setText("");
            input.requestFocusInWindow();
        });
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(input, BorderLayout.CENTER);
        row.add(add, BorderLayout.EAST);

        setBody(new Form()
                .full("Add a skill", row)
                .full("On your resume", chips)
                .full("Suggestions", suggestions)
                .end());
    }

    private void addAll(String text) {
        boolean added = false;
        for (String part : text.split(",")) {
            String skill = part.strip();
            if (!skill.isEmpty() && !contains(skill)) {
                draft.skills.add(skill);
                added = true;
            }
        }
        if (added) {
            fill();
            changed();
        }
    }

    private boolean contains(String skill) {
        String key = skill.toLowerCase(Locale.ROOT);
        return draft.skills.stream().anyMatch(s -> s.strip().toLowerCase(Locale.ROOT).equals(key));
    }

    @Override
    void fill() {
        chips.removeAll();
        if (draft.skills.isEmpty()) {
            chips.add(empty);
        }
        for (String skill : draft.skills) {
            chips.add(new Chip(skill, false, () -> {
                draft.skills.remove(skill);
                fill();
                changed();
            }));
        }
        suggestions.removeAll();
        for (String s : SUGGESTIONS) {
            if (!contains(s)) {
                suggestions.add(new Chip(s, true, () -> addAll(s)));
            }
        }
        revalidate();
        repaint();
    }

    @Override
    String summary() {
        int n = draft.skills.size();
        return n == 0 ? "No skills yet" : n + (n == 1 ? " skill" : " skills");
    }
}
