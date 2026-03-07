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
import javax.swing.JComponent;

/**
 * A rounded tag. A filled chip is a skill on the resume and has an "x" to
 * remove it; an outlined chip is a suggestion that adds itself when clicked.
 */
class Chip extends JComponent {

    private static final Font FONT = Studio.font(Font.PLAIN, 12.5f);
    private final String text;
    private final boolean suggestion;
    private boolean hover;

    Chip(String text, boolean suggestion, Runnable onClick) {
        this.text = text;
        this.suggestion = suggestion;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(suggestion ? "Add " + text : "Remove " + text);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    String text() {
        return text;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(FONT);
        return new Dimension(fm.stringWidth(label()) + 26 + (suggestion ? 0 : 14), 28);
    }

    private String label() {
        return suggestion ? "+ " + text : text;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        if (suggestion) {
            g2.setColor(hover ? Studio.CYAN_SOFT : Studio.CARD);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(hover ? Studio.CYAN : Studio.LINE);
            g2.drawRoundRect(0, 0, w, h, h, h);
        } else {
            g2.setColor(hover ? new Color(0xC9F0F6) : Studio.CYAN_SOFT);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(new Color(0xA6E3EC));
            g2.drawRoundRect(0, 0, w, h, h, h);
        }
        g2.setFont(FONT);
        FontMetrics fm = g2.getFontMetrics();
        int baseline = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.setColor(suggestion ? Studio.MUTED : new Color(0x0B4F59));
        g2.drawString(label(), 13, baseline);
        if (!suggestion) {
            int x = 13 + fm.stringWidth(text) + 8;
            g2.setColor(hover ? Studio.DANGER : new Color(0x5E9AA3));
            g2.drawLine(x, baseline - 7, x + 6, baseline - 1);
            g2.drawLine(x + 6, baseline - 7, x, baseline - 1);
        }
        g2.dispose();
    }
}
