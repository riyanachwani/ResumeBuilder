import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;

/**
 * Prints a Swing component on a single page, scaled evenly so it fits the
 * printable area without being stretched, and centred across the page.
 *
 * The component is drawn straight onto the printer graphics, so text stays
 * sharp at any printer resolution and "Save as PDF" printers produce real,
 * selectable text instead of a picture.
 */
public class ResumePrintable implements Printable {

    private final Component component;

    public ResumePrintable(Component component) {
        this.component = component;
    }

    /** Works out the scale that fits a width and height inside a page area. */
    public static double fitScale(double contentWidth, double contentHeight,
            double pageWidth, double pageHeight) {
        if (contentWidth <= 0 || contentHeight <= 0) {
            return 1.0;
        }
        return Math.min(pageWidth / contentWidth, pageHeight / contentHeight);
    }

    @Override
    public int print(Graphics g, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            double scale = fitScale(component.getWidth(), component.getHeight(),
                    pageFormat.getImageableWidth(), pageFormat.getImageableHeight());
            double offsetX = (pageFormat.getImageableWidth() - component.getWidth() * scale) / 2;
            g2d.translate(pageFormat.getImageableX() + offsetX, pageFormat.getImageableY());
            g2d.scale(scale, scale);
            component.printAll(g2d);
        } finally {
            g2d.dispose();
        }
        return PAGE_EXISTS;
    }
}
