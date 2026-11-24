import java.awt.Color;
import java.awt.Graphics2D;

/**
 * A resume design. Each template draws the whole resume onto an A4 page
 * (595 by 842 points) with the given accent colour. The same drawing is used
 * for the live page in the editor and for printing, so what you see is
 * exactly what prints.
 */
public interface ResumeTemplate {

    /** Short id stored in saved files. */
    String id();

    /** Name shown in the template picker. */
    String displayName();

    /** One line describing who the template suits. */
    String description();

    /** The accent colour the template looks best with. */
    Color defaultAccent();

    /**
     * Draws the resume and returns true when the content runs past the
     * bottom of the page.
     */
    boolean paint(Graphics2D g, Resume resume, Color accent);

    /** Mixes a colour with white; amount 0 keeps the colour, 1 gives white. */
    static Color tint(Color color, float amount) {
        int r = Math.round(color.getRed() + (255 - color.getRed()) * amount);
        int gr = Math.round(color.getGreen() + (255 - color.getGreen()) * amount);
        int b = Math.round(color.getBlue() + (255 - color.getBlue()) * amount);
        return new Color(r, gr, b);
    }

    /** Picks dark or white text, whichever reads better on the background. */
    static Color textOn(Color background) {
        double luminance = (0.299 * background.getRed() + 0.587 * background.getGreen()
                + 0.114 * background.getBlue()) / 255;
        return luminance > 0.6 ? new Color(0x1D1F23) : Color.WHITE;
    }
}
