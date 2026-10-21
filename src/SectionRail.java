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
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JComponent;

/**
 * The numbered list of resume sections down the left of the studio. Each
 * row shows how far that section has got, and marks it green when it is
 * complete or amber when something in it needs fixing.
 */
class SectionRail extends JComponent {

    /** One row of the rail. */
    record Item(String title, String summary, State state, int problems) {
    }

    /** How a section stands. */
    enum State { EMPTY, DONE, NEEDS_WORK }

    private static final int TOP = 22;
    private static final int ROW = 58;

    private List<Item> items = new ArrayList<>();
    private int selected;
    private int hover = -1;
    private IntConsumer onSelect = i -> { };
    private ResumeScore.Result score;

    SectionRail() {
        setOpaque(true);
        setBackground(Studio.CHROME);
        setPreferredSize(new Dimension(216, 400));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = rowAt(e.getY());
                if (row >= 0) {
                    onSelect.accept(row);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int row = rowAt(e.getY());
                if (row != hover) {
                    hover = row;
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

    void setItems(List<Item> items) {
        this.items = List.copyOf(items);
        repaint();
    }

    void setSelected(int index) {
        selected = index;
        repaint();
    }

    void setScore(ResumeScore.Result score) {
        this.score = score;
        repaint();
    }

    void onSelect(IntConsumer listener) {
        onSelect = listener;
    }

    /** Where the rows end, so a subclass or overlay can draw below them. */
    int rowsBottom() {
        return TOP + 24 + items.size() * ROW;
    }

    private int rowAt(int y) {
        int row = (y - TOP - 24) / ROW;
        return y >= TOP + 24 && row < items.size() ? row : -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(Studio.CHROME_LINE);
        g2.fillRect(getWidth() - 1, 0, 1, getHeight());

        g2.setFont(Studio.font(Font.BOLD, 10.5f));
        g2.setColor(Studio.ON_DARK_MUTED);
        g2.drawString("SECTIONS", 22, TOP + 10);

        for (int i = 0; i < items.size(); i++) {
            paintRow(g2, i, items.get(i), TOP + 24 + i * ROW);
        }
        if (score != null) {
            paintScore(g2);
        }
        g2.dispose();
    }

    private void paintRow(Graphics2D g2, int index, Item item, int y) {
        boolean isSelected = index == selected;
        if (isSelected || index == hover) {
            g2.setColor(isSelected ? Studio.CHROME_RAISED : new Color(0x22262C));
            g2.fill(new RoundRectangle2D.Float(10, y + 4, getWidth() - 21, ROW - 8, 10, 10));
        }
        if (isSelected) {
            g2.setColor(Studio.CYAN);
            g2.fillRoundRect(10, y + 14, 3, ROW - 28, 3, 3);
        }

        // Step marker: a number, a tick when done, or "!" when it needs work.
        int cx = 26;
        int cy = y + 12;
        Color ring = switch (item.state()) {
            case DONE -> Studio.OK;
            case NEEDS_WORK -> Studio.WARN;
            case EMPTY -> isSelected ? Studio.CYAN : Studio.CHROME_LINE;
        };
        if (item.state() == State.EMPTY) {
            g2.setColor(ring);
            g2.drawOval(cx, cy, 24, 24);
        } else {
            g2.setColor(ring);
            g2.fillOval(cx, cy, 24, 24);
        }
        String mark = switch (item.state()) {
            case DONE -> "✓";
            case NEEDS_WORK -> "!";
            case EMPTY -> String.valueOf(index + 1);
        };
        g2.setFont(Studio.font(Font.BOLD, 12f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(item.state() == State.EMPTY ? (isSelected ? Studio.CYAN : Studio.ON_DARK_MUTED)
                : new Color(0x0F1A14));
        g2.drawString(mark, cx + 12 - fm.stringWidth(mark) / 2f, cy + 12 + fm.getAscent() / 2f - 2);

        int tx = cx + 36;
        g2.setFont(Studio.font(Font.BOLD, 13.5f));
        g2.setColor(isSelected ? Studio.ON_DARK : new Color(0xC9CDD3));
        g2.drawString(item.title(), tx, y + 25);
        g2.setFont(Studio.font(Font.PLAIN, 11.5f));
        g2.setColor(item.state() == State.NEEDS_WORK ? Studio.WARN : Studio.ON_DARK_MUTED);
        String sub = item.state() == State.NEEDS_WORK
                ? item.problems() + (item.problems() == 1 ? " thing to fix" : " things to fix")
                : item.summary();
        g2.drawString(fit(g2.getFontMetrics(), sub, getWidth() - tx - 18), tx, y + 42);
    }

    /** The strength card at the foot of the rail. */
    private void paintScore(Graphics2D g2) {
        int pad = 14;
        int w = getWidth() - pad * 2 - 1;
        int h = 132;
        int x = pad;
        int y = Math.max(rowsBottom() + 16, getHeight() - h - pad);
        g2.setColor(Studio.CHROME_RAISED);
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, 12, 12));

        g2.setFont(Studio.font(Font.BOLD, 10.5f));
        g2.setColor(Studio.ON_DARK_MUTED);
        g2.drawString("RESUME STRENGTH", x + 14, y + 22);

        int value = score.score();
        Color tone = value >= 85 ? Studio.OK : value >= 50 ? Studio.CYAN : Studio.WARN;
        g2.setFont(Studio.font(Font.BOLD, 26f));
        g2.setColor(Studio.ON_DARK);
        String number = String.valueOf(value);
        g2.drawString(number, x + 14, y + 54);
        int nw = g2.getFontMetrics().stringWidth(number);
        g2.setFont(Studio.font(Font.PLAIN, 13f));
        g2.setColor(Studio.ON_DARK_MUTED);
        g2.drawString("/ 100", x + 18 + nw, y + 54);

        int barY = y + 64;
        g2.setColor(Studio.CHROME_LINE);
        g2.fillRoundRect(x + 14, barY, w - 28, 6, 6, 6);
        g2.setColor(tone);
        g2.fillRoundRect(x + 14, barY, Math.max(6, (w - 28) * value / 100), 6, 6, 6);

        g2.setFont(Studio.font(Font.PLAIN, 11.5f));
        g2.setColor(new Color(0xC9CDD3));
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = wrap(fm, score.nextTip(), w - 28);
        int ty = barY + 26;
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            g2.drawString(lines.get(i), x + 14, ty + i * (fm.getHeight()));
        }
    }

    private static List<String> wrap(FontMetrics fm, String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String trial = line.isEmpty() ? word : line + " " + word;
            if (fm.stringWidth(trial) > width && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(trial);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    private static String fit(FontMetrics fm, String text, int width) {
        if (fm.stringWidth(text) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty() && fm.stringWidth(cut + "…") > width) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut.strip() + "…";
    }
}
