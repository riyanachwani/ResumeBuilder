import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/**
 * A stack of cards, one per entry such as a job or a school. Each card has
 * four fields laid out as: one wide field, two side by side, then one wide
 * field (a text box when {@code lastIsArea} is set). Cards can be added,
 * removed and moved up or down.
 */
class EntryList extends JPanel {

    private final String noun;
    private final String[] captions;
    private final String[] hints;
    private final boolean lastIsArea;
    private final Runnable onChange;
    private final List<JTextComponent[]> cards = new ArrayList<>();
    private final JPanel stack = new JPanel();
    private boolean loading;

    EntryList(String noun, String[] captions, String[] hints, boolean lastIsArea, Runnable onChange) {
        super(new BorderLayout());
        this.noun = noun;
        this.captions = captions;
        this.hints = hints;
        this.lastIsArea = lastIsArea;
        this.onChange = onChange;
        setOpaque(false);
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        add(stack, BorderLayout.CENTER);
    }

    /** Replaces every card with the given entries. */
    void setEntries(List<String[]> entries) {
        loading = true;
        cards.clear();
        for (String[] values : entries) {
            cards.add(newFields(values));
        }
        loading = false;
        rebuild();
    }

    /** The entries as typed, in card order. */
    List<String[]> entries() {
        List<String[]> out = new ArrayList<>();
        for (JTextComponent[] fields : cards) {
            String[] values = new String[fields.length];
            for (int i = 0; i < fields.length; i++) {
                values[i] = fields[i].getText();
            }
            out.add(values);
        }
        return out;
    }

    int count() {
        return cards.size();
    }

    void addEmpty() {
        JTextComponent[] fields = newFields(new String[4]);
        cards.add(fields);
        rebuild();
        onChange.run();
        SwingUtilities.invokeLater(() -> {
            fields[0].requestFocusInWindow();
            fields[0].scrollRectToVisible(fields[0].getBounds());
            stack.scrollRectToVisible(new java.awt.Rectangle(0, stack.getHeight() - 1, 1, 1));
        });
    }

    private JTextComponent[] newFields(String[] values) {
        JTextComponent[] fields = new JTextComponent[4];
        for (int i = 0; i < 4; i++) {
            fields[i] = (i == 3 && lastIsArea) ? HintField.area(hints[i], 3) : HintField.field(hints[i]);
            fields[i].setText(values[i] == null ? "" : values[i]);
            HintField.onChange(fields[i], () -> {
                if (!loading) {
                    onChange.run();
                }
            });
        }
        return fields;
    }

    private void rebuild() {
        stack.removeAll();
        for (int i = 0; i < cards.size(); i++) {
            stack.add(card(i, cards.get(i)));
            stack.add(Box.createVerticalStrut(12));
        }
        StudioButton add = new StudioButton("+  Add " + (cards.isEmpty() ? "a " : "another ") + noun,
                StudioButton.Kind.SECONDARY);
        add.addActionListener(e -> addEmpty());
        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setOpaque(false);
        addRow.add(add, BorderLayout.CENTER);
        addRow.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(addRow);
        stack.revalidate();
        stack.repaint();
    }

    private JPanel card(int index, JTextComponent[] fields) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Studio.CARD);
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Studio.LINE, 1, true),
                Studio.padding(12, 14, 0, 14)));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(Studio.padding(0, 0, 10, 0));
        String label = fields[0].getText().isBlank()
                ? capitalised(noun) + " " + (index + 1) : fields[0].getText().strip();
        JLabel name = Studio.label(label, Font.BOLD, 13f, Studio.INK);
        head.add(name, BorderLayout.WEST);
        HintField.onChange(fields[0], () -> name.setText(fields[0].getText().isBlank()
                ? capitalised(noun) + " " + (index + 1) : fields[0].getText().strip()));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        actions.setOpaque(false);
        if (index > 0) {
            actions.add(link("↑ Up", () -> moveEntry(index, -1)));
        }
        if (index < cards.size() - 1) {
            actions.add(link("↓ Down", () -> moveEntry(index, 1)));
        }
        StudioButton remove = link("Remove", () -> removeEntry(index));
        remove.setForeground(Studio.DANGER);
        actions.add(remove);
        head.add(actions, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        Form form = new Form()
                .full(captions[0], fields[0])
                .pair(captions[1], fields[1], captions[2], fields[2])
                .full(captions[3], fields[3]);
        card.add(form.panel(), BorderLayout.CENTER);
        card.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private StudioButton link(String text, Runnable action) {
        StudioButton b = new StudioButton(text, StudioButton.Kind.LINK);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void moveEntry(int index, int delta) {
        JTextComponent[] fields = cards.remove(index);
        cards.add(index + delta, fields);
        rebuild();
        onChange.run();
    }

    private void removeEntry(int index) {
        cards.remove(index);
        rebuild();
        onChange.run();
    }

    private static String capitalised(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
