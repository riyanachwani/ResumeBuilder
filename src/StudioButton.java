import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/** A flat, rounded button drawn in the studio colours. */
public class StudioButton extends JButton {

    /** How the button looks. */
    public enum Kind {
        /** Cyan, for the main action on screen. */
        PRIMARY,
        /** Outlined, for use on the dark chrome. */
        ON_DARK,
        /** White with a border, for use on the light panel. */
        SECONDARY,
        /** Text only, for small actions like Remove. */
        LINK
    }

    private final Kind kind;

    public StudioButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Studio.font(kind == Kind.LINK ? Font.PLAIN : Font.BOLD, kind == Kind.LINK ? 12f : 13f));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(kind == Kind.LINK ? Studio.padding(2, 4, 2, 4) : Studio.padding(8, 16, 8, 16));
        setForeground(switch (kind) {
            case PRIMARY -> new Color(0x06262B);
            case ON_DARK -> Studio.ON_DARK;
            case SECONDARY -> Studio.INK;
            case LINK -> Studio.CYAN_DEEP;
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return kind == Kind.LINK ? d : new Dimension(d.width, Math.max(d.height, 34));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean hover = getModel().isRollover();
        boolean pressed = getModel().isPressed();
        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10);
        switch (kind) {
            case PRIMARY -> {
                g2.setColor(pressed ? Studio.CYAN_DEEP : hover ? new Color(0x3CCBE0) : Studio.CYAN);
                g2.fill(shape);
            }
            case ON_DARK -> {
                g2.setColor(hover ? Studio.CHROME_RAISED : Studio.CHROME);
                g2.fill(shape);
                g2.setColor(Studio.CHROME_LINE);
                g2.draw(shape);
            }
            case SECONDARY -> {
                g2.setColor(hover ? Studio.CYAN_SOFT : Studio.CARD);
                g2.fill(shape);
                g2.setColor(hover ? Studio.CYAN : Studio.LINE);
                g2.draw(shape);
            }
            case LINK -> {
                if (hover) {
                    g2.setColor(Studio.CYAN_SOFT);
                    g2.fill(shape);
                }
            }
        }
        if (!isEnabled()) {
            setForeground(Studio.ON_DARK_MUTED);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
