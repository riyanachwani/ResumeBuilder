import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * The resume as it will print: a white A4 sheet lit on the dark desk,
 * scaled to fit and redrawn every time the resume changes. Below the sheet
 * it says whether everything fits on one page.
 */
public class LivePage extends JComponent {

    private static final int MARGIN = 36;
    private static final int FOOTER = 34;

    private Resume resume = Resume.empty();
    private ResumeTemplate template = Templates.all().get(0);
    private Color accent = template.defaultAccent();
    private boolean overflow;

    public LivePage() {
        setOpaque(true);
        setBackground(Studio.DESK);
        setPreferredSize(new Dimension(560, 760));
    }

    public void show(Resume resume, ResumeTemplate template, Color accent) {
        this.resume = resume;
        this.template = template;
        this.accent = accent;
        repaint();
    }

    /** True when the last drawing ran past the bottom of the page. */
    public boolean overflows() {
        return overflow;
    }

    /** The scale at which the page is drawn in the current size. */
    double scale() {
        double w = getWidth() - MARGIN * 2.0;
        double h = getHeight() - MARGIN * 2.0 - FOOTER;
        return Math.max(0.1, Math.min(w / Typesetter.PAGE_WIDTH, h / Typesetter.PAGE_HEIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        double s = scale();
        double pw = Typesetter.PAGE_WIDTH * s;
        double ph = Typesetter.PAGE_HEIGHT * s;
        double x = Math.round((getWidth() - pw) / 2);
        double y = Math.round((getHeight() - FOOTER - ph) / 2);

        // A soft shadow under the sheet.
        for (int i = 12; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, 7));
            g2.fill(new RoundRectangle2D.Double(x - i + 4, y - i + 10, pw + i * 2 - 8, ph + i * 2 - 8, i * 2, i * 2));
        }
        g2.setColor(Color.WHITE);
        g2.fill(new Rectangle2D.Double(x, y, pw, ph));

        Graphics2D page = (Graphics2D) g2.create();
        page.clip(new Rectangle2D.Double(x, y, pw, ph));
        AffineTransform at = page.getTransform();
        at.translate(x, y);
        at.scale(s, s);
        page.setTransform(at);
        overflow = template.paint(page, resume, accent);
        page.dispose();

        paintFooter(g2, x, y + ph, pw);
        g2.dispose();
    }

    private void paintFooter(Graphics2D g2, double x, double bottom, double width) {
        g2.setFont(Studio.font(Font.PLAIN, 11.5f));
        double baseline = bottom + 24;
        g2.setColor(Studio.ON_DARK_MUTED);
        g2.drawString("A4  ·  " + template.displayName(), (float) x, (float) baseline);
        String status = overflow ? "Runs past one page" : "Fits on one page";
        Color dot = overflow ? Studio.WARN : Studio.OK;
        int sw = g2.getFontMetrics().stringWidth(status);
        float sx = (float) (x + width - sw);
        g2.setColor(dot);
        g2.fillOval(Math.round(sx) - 13, (int) baseline - 8, 7, 7);
        g2.setColor(overflow ? Studio.WARN : Studio.ON_DARK_MUTED);
        g2.drawString(status, sx, (float) baseline);
    }
}
