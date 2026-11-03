import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.border.Border;

/**
 * Colours and fonts of the Resume Builder studio. The app is laid out like
 * a document editor: a charcoal "desk" with the resume page lit in the
 * middle, a dark section rail on the left, a light editing panel, and cyan
 * for anything you can act on. The resume itself uses the colours of the
 * chosen template, so the app chrome never competes with it.
 */
public final class Studio {

    // Dark chrome
    public static final Color DESK = new Color(0x15171B);
    public static final Color CHROME = new Color(0x1D2025);
    public static final Color CHROME_RAISED = new Color(0x262A31);
    public static final Color CHROME_LINE = new Color(0x30353D);
    public static final Color ON_DARK = new Color(0xE9EBEE);
    public static final Color ON_DARK_MUTED = new Color(0x8C929B);

    // Action colour
    public static final Color CYAN = new Color(0x22B8CF);
    public static final Color CYAN_DEEP = new Color(0x0F8A9C);
    public static final Color CYAN_SOFT = new Color(0xE3F7FA);

    // Light editing panel
    public static final Color PANEL = new Color(0xF4F5F7);
    public static final Color CARD = Color.WHITE;
    public static final Color INK = new Color(0x1B1D21);
    public static final Color MUTED = new Color(0x6A7079);
    public static final Color LINE = new Color(0xDFE2E6);

    // States
    public static final Color OK = new Color(0x2FA36B);
    public static final Color WARN = new Color(0xE0A100);
    public static final Color DANGER = new Color(0xD64545);

    private static final String UI_FONT = Typesetter.pick("Segoe UI", "Inter", "Helvetica Neue", "Arial",
            "Liberation Sans", Font.SANS_SERIF);

    private Studio() {
    }

    public static Font font(int style, float size) {
        return new Font(UI_FONT, style, 1).deriveFont(size);
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    /** Small grey caption above a field. */
    public static JLabel caption(String text) {
        JLabel label = label(text, Font.BOLD, 11.5f, MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 1, 4, 0));
        return label;
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** Parses a #rrggbb colour, or returns the fallback when it can't. */
    public static Color parse(String hex, Color fallback) {
        if (hex == null || !hex.matches("#[0-9a-fA-F]{6}")) {
            return fallback;
        }
        return new Color(Integer.parseInt(hex.substring(1), 16));
    }

    /** Makes text safe to show inside a Swing HTML label. */
    public static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }
}
