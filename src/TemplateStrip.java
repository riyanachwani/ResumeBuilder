import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;

/**
 * A row of small pages above the live page, one for each template, drawn
 * with the person's own resume so they can compare designs at a glance.
 * Clicking one switches the template.
 */
class TemplateStrip extends JComponent {

    private static final int THUMB_W = 52;
    private static final int THUMB_H = Math.round(THUMB_W * Typesetter.PAGE_HEIGHT / Typesetter.PAGE_WIDTH);
    private static final int GAP = 18;
    private static final int LEFT = 22;
    private static final int TOP = 14;

    private final List<ResumeTemplate> templates = Templates.all();
    private Resume resume = Resume.empty();
    private ResumeTemplate selected = templates.get(0);
    private int hover = -1;
    private Consumer<ResumeTemplate> onPick = t -> { };

    TemplateStrip() {
        setOpaque(true);
        setBackground(Studio.DESK);
        setPreferredSize(new Dimension(600, TOP + THUMB_H + 32));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = indexAt(e.getX(), e.getY());
                if (i >= 0) {
                    onPick.accept(templates.get(i));
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX(), e.getY());
                if (i != hover) {
                    hover = i;
                    setToolTipText(i >= 0 ? templates.get(i).description() : null);
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    void show(Resume resume, ResumeTemplate selected) {
        this.resume = resume;
        this.selected = selected;
        repaint();
    }

    void onPick(Consumer<ResumeTemplate> listener) {
        onPick = listener;
    }

    private int indexAt(int x, int y) {
        if (y < TOP || y > TOP + THUMB_H + 24) {
            return -1;
        }
        int i = (x - LEFT) / (THUMB_W + GAP);
        int within = (x - LEFT) % (THUMB_W + GAP);
        return x >= LEFT && i < templates.size() && within <= THUMB_W ? i : -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        double scale = THUMB_W / Typesetter.PAGE_WIDTH;
        for (int i = 0; i < templates.size(); i++) {
            ResumeTemplate t = templates.get(i);
            int x = LEFT + i * (THUMB_W + GAP);
            boolean isSelected = t == selected;
            g2.setColor(Color.WHITE);
            g2.fillRect(x, TOP, THUMB_W, THUMB_H);

            Graphics2D page = (Graphics2D) g2.create();
            page.clipRect(x, TOP, THUMB_W, THUMB_H);
            AffineTransform at = page.getTransform();
            at.translate(x, TOP);
            at.scale(scale, scale);
            page.setTransform(at);
            t.paint(page, resume, t.defaultAccent());
            page.dispose();

            if (isSelected || i == hover) {
                g2.setColor(isSelected ? Studio.CYAN : Studio.ON_DARK_MUTED);
                g2.setStroke(new BasicStroke(isSelected ? 2.5f : 1.5f));
                g2.drawRoundRect(x - 4, TOP - 4, THUMB_W + 8, THUMB_H + 8, 6, 6);
            }
            g2.setFont(Studio.font(isSelected ? Font.BOLD : Font.PLAIN, 11.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(isSelected ? Studio.ON_DARK : Studio.ON_DARK_MUTED);
            String name = t.displayName();
            g2.drawString(name, x + (THUMB_W - fm.stringWidth(name)) / 2f, TOP + THUMB_H + 20);
        }
        g2.dispose();
    }
}
