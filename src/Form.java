import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Lays out an editor form: a caption above each field, fields either full
 * width or two side by side, top to bottom.
 */
final class Form {

    private final JPanel panel = new JPanel(new GridBagLayout());
    private int row;

    Form() {
        panel.setOpaque(false);
    }

    JPanel panel() {
        return panel;
    }

    /** One field across the whole width. */
    Form full(String caption, JComponent field) {
        add(cell(caption, field), 0, 2, 0);
        row++;
        return this;
    }

    /** Two fields side by side. */
    Form pair(String leftCaption, JComponent left, String rightCaption, JComponent right) {
        add(cell(leftCaption, left), 0, 1, 6);
        add(cell(rightCaption, right), 1, 1, 0);
        row++;
        return this;
    }

    /** Any component across the whole width, such as a list of cards. */
    Form block(Component component) {
        GridBagConstraints c = constraints(0, 2, 0);
        panel.add(component, c);
        row++;
        return this;
    }

    /** Pushes everything above it to the top. */
    JPanel end() {
        GridBagConstraints c = constraints(0, 2, 0);
        c.weighty = 1;
        panel.add(new JLabel(), c);
        return panel;
    }

    private void add(Component cell, int column, int width, int gapRight) {
        panel.add(cell, constraints(column, width, gapRight));
    }

    private GridBagConstraints constraints(int column, int width, int gapRight) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.gridwidth = width;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 14, gapRight);
        return c;
    }

    static JPanel cell(String caption, JComponent field) {
        JPanel cell = new JPanel(new java.awt.BorderLayout());
        cell.setOpaque(false);
        if (caption != null) {
            cell.add(Studio.caption(caption), java.awt.BorderLayout.NORTH);
        }
        cell.add(field, java.awt.BorderLayout.CENTER);
        return cell;
    }
}
