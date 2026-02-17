import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** A slim scroll bar with no arrow buttons, in place of the default chunky one. */
class ThinScrollBar extends BasicScrollBarUI {

    private final Color thumb;

    ThinScrollBar(Color thumb) {
        this.thumb = thumb;
    }

    static void apply(JScrollBar bar, Color thumb) {
        bar.setUI(new ThinScrollBar(thumb));
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(10, 10));
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    private static JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        // No track, just the thumb.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isThumbRollover() ? thumb.darker() : thumb);
        g2.fillRoundRect(r.x + 3, r.y + 2, r.width - 5, r.height - 4, 6, 6);
        g2.dispose();
    }
}
