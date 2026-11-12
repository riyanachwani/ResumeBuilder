import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Small helper for laying out text on the resume page: wrapping paragraphs
 * to a width, aligning text left, right or centre, and choosing fonts that
 * exist on the computer. All positions are in points on an A4 page.
 */
public final class Typesetter {

    public static final float PAGE_WIDTH = 595f;
    public static final float PAGE_HEIGHT = 842f;

    public static final String SERIF = pick("Georgia", "Cambria", "Charter", "Caladea", "DejaVu Serif", Font.SERIF);
    public static final String MONO = pick("JetBrains Mono", "Cascadia Code", "Consolas", "Menlo",
            "DejaVu Sans Mono", "Liberation Mono", Font.MONOSPACED);
    public static final String SANS = pick("Segoe UI", "Helvetica Neue", "Inter", "Arial", "Liberation Sans", Font.SANS_SERIF);

    private final Graphics2D g;
    private float lowestY;

    public Typesetter(Graphics2D g) {
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public Graphics2D graphics() {
        return g;
    }

    public static Font serif(int style, float size) {
        return new Font(SERIF, style, 1).deriveFont(size);
    }

    public static Font mono(int style, float size) {
        return new Font(MONO, style, 1).deriveFont(size);
    }

    public static Font sans(int style, float size) {
        return new Font(SANS, style, 1).deriveFont(size);
    }

    /** Returns the font with extra space between letters, for small headings. */
    public static Font tracked(Font font, float tracking) {
        return font.deriveFont(Map.of(TextAttribute.TRACKING, tracking));
    }

    /** Height of one line of the font, including its normal line gap. */
    public float lineHeight(Font font) {
        FontMetrics fm = g.getFontMetrics(font);
        return fm.getAscent() + fm.getDescent() + fm.getLeading();
    }

    public float width(String text, Font font) {
        return (float) g.getFontMetrics(font).getStringBounds(text, g).getWidth();
    }

    /** Draws one line with its top at y and returns the y just below it. */
    public float line(String text, Font font, Color color, float x, float y) {
        FontMetrics fm = g.getFontMetrics(font);
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, x, y + fm.getAscent());
        return track(y + lineHeight(font));
    }

    public float right(String text, Font font, Color color, float rightX, float y) {
        return line(text, font, color, rightX - width(text, font), y);
    }

    public float center(String text, Font font, Color color, float centerX, float y) {
        return line(text, font, color, centerX - width(text, font) / 2, y);
    }

    /** Draws wrapped text inside the width and returns the y below it. */
    public float paragraph(String text, Font font, Color color, float x, float y, float width) {
        return paragraph(text, font, color, x, y, width, 1.2f);
    }

    public float paragraph(String text, Font font, Color color, float x, float y, float width, float spacing) {
        float step = lineHeight(font) * spacing;
        for (String row : wrap(text, font, width)) {
            line(row, font, color, x, y);
            y += step;
        }
        return track(y);
    }

    /** Draws a list of items separated by a dot, wrapping between items. */
    public float inlineList(List<String> items, String separator, Font font, Color color, Color separatorColor,
            float x, float y, float width) {
        float cursor = x;
        float step = lineHeight(font) * 1.35f;
        float sepWidth = width(separator, font);
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i);
            float itemWidth = width(item, font);
            if (cursor > x && cursor + itemWidth > x + width) {
                cursor = x;
                y += step;
            }
            line(item, font, color, cursor, y);
            cursor += itemWidth;
            if (i < items.size() - 1) {
                line(separator, font, separatorColor, cursor, y);
                cursor += sepWidth;
            }
        }
        return track(items.isEmpty() ? y : y + step);
    }

    /** Splits text into lines that fit the width, keeping its own line breaks. */
    public List<String> wrap(String text, Font font, float width) {
        List<String> rows = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return rows;
        }
        for (String para : text.replace("\r\n", "\n").split("\n")) {
            StringBuilder row = new StringBuilder();
            for (String word : para.trim().split("\\s+")) {
                if (word.isEmpty()) {
                    continue;
                }
                String candidate = row.length() == 0 ? word : row + " " + word;
                if (width(candidate, font) <= width || row.length() == 0) {
                    row.setLength(0);
                    row.append(candidate);
                } else {
                    rows.add(row.toString());
                    row.setLength(0);
                    row.append(word);
                }
            }
            rows.add(row.toString());
        }
        return rows;
    }

    /** Shortens text with an ellipsis so it fits the width. */
    public String fit(String text, Font font, float width) {
        if (width(text, font) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty() && width(cut + "…", font) > width) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut.strip() + "…";
    }

    /** The lowest point any text has reached, used to spot overflow. */
    public float lowestY() {
        return lowestY;
    }

    private float track(float y) {
        lowestY = Math.max(lowestY, y);
        return y;
    }

    static String pick(String... candidates) {
        Set<String> installed = new HashSet<>();
        try {
            installed.addAll(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames()));
        } catch (Throwable ignored) {
            // Fall back to the logical font below.
        }
        for (String name : candidates) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return candidates[candidates.length - 1];
    }
}
