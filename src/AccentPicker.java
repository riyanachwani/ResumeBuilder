import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JColorChooser;
import javax.swing.JComponent;

/**
 * Round colour swatches for the resume's accent: the template's own colour
 * first, a few tested alternatives, and a last swatch that opens a colour
 * picker for anything else.
 */
class AccentPicker extends JComponent {

    static final List<Color> PRESETS = List.of(
            new Color(0x1F3A5F), new Color(0x0E5E6F), new Color(0x2F6B3F),
            new Color(0x9B2C2C), new Color(0xC2410C), new Color(0x7C3AED), new Color(0x2B2D42));

    private static final int SIZE = 22;
    private static final int GAP = 8;

    private Color templateColor = PRESETS.get(0);
    private Color selected = PRESETS.get(0);
    private int hover = -1;
    private Consumer<Color> onPick = c -> { };

    AccentPicker() {
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i < 0) {
                    return;
                }
                if (i == count() - 1) {
                    Color chosen = JColorChooser.showDialog(AccentPicker.this, "Accent colour", selected);
                    if (chosen != null) {
                        onPick.accept(chosen);
                    }
                } else {
                    onPick.accept(colorAt(i));
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i != hover) {
                    hover = i;
                    setToolTipText(i < 0 ? null : i == 0 ? "Template colour"
                            : i == count() - 1 ? "Pick any colour" : Studio.hex(colorAt(i)));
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

    void show(Color templateColor, Color selected) {
        this.templateColor = templateColor;
        this.selected = selected;
        repaint();
    }

    void onPick(Consumer<Color> listener) {
        onPick = listener;
    }

    /** The template's colour followed by the presets that differ from it. */
    private List<Color> swatches() {
        List<Color> list = new java.util.ArrayList<>();
        list.add(templateColor);
        for (Color c : PRESETS) {
            if (!c.equals(templateColor)) {
                list.add(c);
            }
        }
        return list;
    }

    private int count() {
        return swatches().size() + 1;
    }

    private Color colorAt(int i) {
        return swatches().get(i);
    }

    private int indexAt(int x) {
        int i = (x - 4) / (SIZE + GAP);
        return x >= 4 && i < count() ? i : -1;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(8 + count() * (SIZE + GAP), SIZE + 10);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int y = (getHeight() - SIZE) / 2;
        boolean matched = false;
        for (int i = 0; i < count(); i++) {
            int x = 4 + i * (SIZE + GAP);
            if (i == count() - 1) {
                g2.setColor(Studio.CHROME_RAISED);
                g2.fillOval(x, y, SIZE, SIZE);
                g2.setColor(Studio.ON_DARK);
                g2.setFont(Studio.font(Font.BOLD, 14f));
                g2.drawString("+", x + 7, y + 16);
                if (!matched) {
                    ring(g2, x, y, true);
                    g2.setColor(selected);
                    g2.fillOval(x + 6, y + 6, SIZE - 12, SIZE - 12);
                }
                continue;
            }
            Color c = colorAt(i);
            g2.setColor(c);
            g2.fillOval(x, y, SIZE, SIZE);
            boolean isSelected = !matched && c.equals(selected);
            if (isSelected) {
                matched = true;
            }
            if (isSelected || i == hover) {
                ring(g2, x, y, isSelected);
            }
        }
        g2.dispose();
    }

    private static void ring(Graphics2D g2, int x, int y, boolean strong) {
        g2.setColor(strong ? Studio.ON_DARK : Studio.ON_DARK_MUTED);
        g2.setStroke(new BasicStroke(strong ? 2f : 1.2f));
        g2.drawOval(x - 3, y - 3, SIZE + 6, SIZE + 6);
    }
}
