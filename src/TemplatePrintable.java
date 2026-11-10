import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;

/**
 * Prints the resume with its template straight onto the printer's page.
 * The template draws in vector shapes and text, so prints are sharp and a
 * "Save as PDF" printer gives a PDF with real, selectable text.
 */
public class TemplatePrintable implements Printable {

    private final Resume resume;
    private final ResumeTemplate template;
    private final Color accent;

    public TemplatePrintable(Resume resume, ResumeTemplate template, Color accent) {
        this.resume = resume;
        this.template = template;
        this.accent = accent;
    }

    /** Works out the scale that fits a width and height inside a page area. */
    public static double fitScale(double contentWidth, double contentHeight,
            double pageWidth, double pageHeight) {
        if (contentWidth <= 0 || contentHeight <= 0) {
            return 1.0;
        }
        return Math.min(pageWidth / contentWidth, pageHeight / contentHeight);
    }

    /** An A4 page format with small margins, for the print dialog to start from. */
    public static PageFormat a4(PageFormat base) {
        PageFormat format = (PageFormat) base.clone();
        Paper paper = new Paper();
        double w = Typesetter.PAGE_WIDTH;
        double h = Typesetter.PAGE_HEIGHT;
        paper.setSize(w, h);
        paper.setImageableArea(0, 0, w, h);
        format.setPaper(paper);
        format.setOrientation(PageFormat.PORTRAIT);
        return format;
    }

    @Override
    public int print(Graphics g, PageFormat format, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            double scale = fitScale(Typesetter.PAGE_WIDTH, Typesetter.PAGE_HEIGHT,
                    format.getImageableWidth(), format.getImageableHeight());
            double offsetX = (format.getImageableWidth() - Typesetter.PAGE_WIDTH * scale) / 2;
            g2.translate(format.getImageableX() + offsetX, format.getImageableY());
            g2.scale(scale, scale);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.clipRect(0, 0, Math.round(Typesetter.PAGE_WIDTH), Math.round(Typesetter.PAGE_HEIGHT));
            template.paint(g2, resume, accent);
        } finally {
            g2.dispose();
        }
        return PAGE_EXISTS;
    }

    /** Draws the page into an image, for example to save it as a PNG. */
    public BufferedImage toImage(double scale) {
        int w = (int) Math.round(Typesetter.PAGE_WIDTH * scale);
        int h = (int) Math.round(Typesetter.PAGE_HEIGHT * scale);
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.scale(scale, scale);
        template.paint(g2, resume, accent);
        g2.dispose();
        return image;
    }
}
