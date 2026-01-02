import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/**
 * Text inputs for the studio that show a grey hint while empty. The hint
 * is only painted, never stored in the field, so it can't end up on the
 * resume. Fields get a cyan outline while they have focus.
 */
public final class HintField {

    private static final Color HINT = new Color(0xA2A7AE);

    private HintField() {
    }

    public static JTextField field(String hint) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintHint(this, g, hint);
            }
        };
        style(field);
        return field;
    }

    public static JTextArea area(String hint, int rows) {
        JTextArea area = new JTextArea(rows, 20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintHint(this, g, hint);
            }
        };
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        style(area);
        return area;
    }

    /** Calls the action whenever the text changes. */
    public static void onChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    private static void style(JTextComponent field) {
        field.setFont(Studio.font(java.awt.Font.PLAIN, 13.5f));
        field.setForeground(Studio.INK);
        field.setBackground(Studio.CARD);
        field.setCaretColor(Studio.CYAN_DEEP);
        field.setSelectionColor(new Color(0xBFEFF6));
        field.setSelectedTextColor(Studio.INK);
        field.setBorder(border(Studio.LINE));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(border(Studio.CYAN));
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(border(Studio.LINE));
                field.repaint();
            }
        });
    }

    private static Border border(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9));
    }

    private static void paintHint(JTextComponent field, Graphics g, String hint) {
        if (!field.getText().isEmpty() || hint == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(HINT);
        g2.setFont(field.getFont());
        Insets in = field.getInsets();
        g2.drawString(hint, in.left + 1, in.top + g2.getFontMetrics().getAscent());
        g2.dispose();
    }
}
