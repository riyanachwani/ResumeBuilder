import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.text.JTextComponent;

/**
 * Shows a grey hint inside an empty text field and removes it while the field
 * has focus. Unlike clearing the field on every mouse click, text that the
 * user has already typed is never thrown away.
 */
public final class PlaceholderSupport {

    private static final String HINT_KEY = "resumebuilder.placeholder.hint";
    private static final String ACTIVE_KEY = "resumebuilder.placeholder.active";
    private static final String TEXT_COLOR_KEY = "resumebuilder.placeholder.textColor";

    private static final Color HINT_COLOR = new Color(150, 142, 136);

    private PlaceholderSupport() {
    }

    /**
     * Adds a hint to the field. Whatever the field currently holds is treated
     * as the hint, so the sample text set by the form designer is replaced.
     */
    public static void install(JTextComponent field, String hint, Color textColor) {
        field.putClientProperty(HINT_KEY, hint);
        field.putClientProperty(TEXT_COLOR_KEY, textColor);
        field.setToolTipText(hint);
        showHint(field);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (isShowingHint(field)) {
                    field.putClientProperty(ACTIVE_KEY, Boolean.FALSE);
                    field.setText("");
                    field.setForeground(textColorOf(field));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isBlank()) {
                    showHint(field);
                }
            }
        });
    }

    /** Returns what the user typed, or an empty string while the hint shows. */
    public static String valueOf(JTextComponent field) {
        return isShowingHint(field) ? "" : field.getText().strip();
    }

    /** Puts a value into the field, showing the hint again if it is blank. */
    public static void setValue(JTextComponent field, String value) {
        if (value == null || value.isBlank()) {
            showHint(field);
        } else {
            field.putClientProperty(ACTIVE_KEY, Boolean.FALSE);
            field.setForeground(textColorOf(field));
            field.setText(value);
        }
    }

    public static boolean isShowingHint(JTextComponent field) {
        return Boolean.TRUE.equals(field.getClientProperty(ACTIVE_KEY));
    }

    private static void showHint(JTextComponent field) {
        Object hint = field.getClientProperty(HINT_KEY);
        field.putClientProperty(ACTIVE_KEY, Boolean.TRUE);
        field.setForeground(HINT_COLOR);
        field.setText(hint == null ? "" : hint.toString());
    }

    private static Color textColorOf(JTextComponent field) {
        Object color = field.getClientProperty(TEXT_COLOR_KEY);
        return color instanceof Color c ? c : Color.BLACK;
    }
}
