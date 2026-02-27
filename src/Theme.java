import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;

/**
 * The "Oxblood and Brass" look of Resume Builder: deep oxblood for the
 * header and headings, brass for accents and rules, on a warm parchment
 * background. Fonts fall back to ones present on every system.
 */
public final class Theme {

    public static final Color OXBLOOD = new Color(0x6E1F2B);
    public static final Color OXBLOOD_DARK = new Color(0x4A141D);
    public static final Color BRASS = new Color(0xB8892B);
    public static final Color BRASS_LIGHT = new Color(0xF3E6C8);
    public static final Color PARCHMENT = new Color(0xFAF6EE);
    public static final Color CARD = Color.WHITE;
    public static final Color INK = new Color(0x2A2324);
    public static final Color MUTED = new Color(0x7A6E68);
    public static final Color LINE = new Color(0xE3D7C3);

    /** Default accent used on the resume until the user picks another. */
    public static final Color DEFAULT_ACCENT = OXBLOOD;

    private static final String SERIF = pick("Georgia", "Cambria", "Charter", "Bitstream Charter", "DejaVu Serif", Font.SERIF);
    private static final String SANS = pick("Segoe UI", "Helvetica Neue", "Inter", "Arial", "Liberation Sans", Font.SANS_SERIF);

    private Theme() {
    }

    public static Font serif(int style, int size) {
        return new Font(SERIF, style, size);
    }

    public static Font sans(int style, int size) {
        return new Font(SANS, style, size);
    }

    /** Returns the colour as a #rrggbb string for use in label HTML. */
    public static String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    /** Picks black or white text, whichever reads better on the background. */
    public static Color textOn(Color background) {
        double luminance = (0.299 * background.getRed() + 0.587 * background.getGreen()
                + 0.114 * background.getBlue()) / 255;
        return luminance > 0.6 ? INK : Color.WHITE;
    }

    public static void header(JPanel panel, JLabel title) {
        panel.setBackground(OXBLOOD);
        title.setForeground(PARCHMENT);
        title.setFont(serif(Font.BOLD, 30));
    }

    public static void section(JPanel panel, String title) {
        panel.setBackground(CARD);
        Border line = BorderFactory.createMatteBorder(3, 0, 0, 0, BRASS);
        TitledBorder titled = BorderFactory.createTitledBorder(line, title,
                TitledBorder.LEADING, TitledBorder.BELOW_TOP, sans(Font.BOLD, 13), OXBLOOD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), titled));
    }

    public static void field(JTextComponent field, int size) {
        field.setFont(sans(Font.PLAIN, size));
        field.setForeground(INK);
        field.setBackground(CARD);
        field.setCaretColor(OXBLOOD);
        field.setSelectionColor(BRASS_LIGHT);
        field.setSelectedTextColor(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
    }

    public static void scroll(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(CARD);
    }

    public static void primaryButton(JButton button) {
        button(button, BRASS, OXBLOOD_DARK);
    }

    public static void secondaryButton(JButton button) {
        button(button, PARCHMENT, OXBLOOD);
    }

    public static void plain(JComponent component, Color background) {
        component.setBackground(background);
        component.setOpaque(true);
    }

    private static void button(JButton button, Color background, Color foreground) {
        button.setFont(sans(Font.BOLD, 15));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.darker()),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private static String pick(String... candidates) {
        Set<String> installed = new HashSet<>();
        try {
            installed.addAll(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames()));
        } catch (Throwable ignored) {
            // No font list available, fall through to the logical font.
        }
        for (String name : candidates) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return candidates[candidates.length - 1];
    }
}
