import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Timeline: experience and education run down a vertical line, each entry
 * marked with a dot and its dates set to the left of the line, so the
 * story of a career reads from top to bottom. Skills show as tags.
 */
public class TimelineTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x1B1C20);
    private static final Color MUTED = new Color(0x6E7178);
    private static final Color LINE = new Color(0xDADCE0);
    private static final float MARGIN = 46f;
    private static final float DATE_COL = 74f;

    @Override
    public String id() {
        return "timeline";
    }

    @Override
    public String displayName() {
        return "Timeline";
    }

    @Override
    public String description() {
        return "Jobs and studies down a dated line.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0x7C3AED);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        float right = Typesetter.PAGE_WIDTH - MARGIN;
        float width = right - MARGIN;
        float y = 46f;

        // Initials badge and name
        String initials = initials(r.name());
        float badge = 52f;
        g.setColor(accent);
        g.fill(new Ellipse2D.Float(MARGIN, y, badge, badge));
        Font bf = Typesetter.sans(Font.BOLD, 18f);
        t.center(initials, bf, ResumeTemplate.textOn(accent), MARGIN + badge / 2, y + badge / 2 - t.lineHeight(bf) / 2);
        float nx = MARGIN + badge + 16;
        float ny = y + 2;
        ny = t.line(t.fit(r.name().isEmpty() ? "Your Name" : r.name(), Typesetter.sans(Font.BOLD, 24f), width - badge - 16),
                Typesetter.sans(Font.BOLD, 24f), INK, nx, ny);
        if (!r.headline().isEmpty()) {
            t.line(r.headline(), Typesetter.sans(Font.PLAIN, 11f), accent, nx, ny);
        }
        y += badge + 14;
        if (!r.contactLine().isEmpty()) {
            Font cf = Typesetter.sans(Font.PLAIN, 8.8f);
            y = t.line(t.fit(String.join("     ", r.contactLine()), cf, width), cf, MUTED, MARGIN, y) + 10;
        }
        if (!r.summary().isEmpty()) {
            y = t.paragraph(r.summary(), Typesetter.sans(Font.PLAIN, 9.8f), INK, MARGIN, y, width, 1.3f) + 14;
        }

        float lineX = MARGIN + DATE_COL + 10;
        float textX = lineX + 16;
        float textW = right - textX;
        if (!r.jobs().isEmpty()) {
            y = heading(t, "Experience", accent, y);
            float top = y;
            for (Resume.Job job : r.jobs()) {
                y = point(t, job.period(), job.role(), job.organisation(), job.details(), accent, lineX, textX, textW, y);
            }
            drawLine(g, lineX, top, y - 8);
            y += 6;
        }
        if (!r.schools().isEmpty()) {
            y = heading(t, "Education", accent, y);
            float top = y;
            for (Resume.School s : r.schools()) {
                String title = s.course().isEmpty() ? s.institution() : s.course();
                String place = s.course().isEmpty() ? "" : s.institution();
                y = point(t, s.period(), title, place, s.result(), accent, lineX, textX, textW, y);
            }
            drawLine(g, lineX, top, y - 8);
            y += 6;
        }
        if (!r.skills().isEmpty()) {
            y = heading(t, "Skills", accent, y);
            y = tags(t, r.skills(), accent, MARGIN, y, width) + 12;
        }
        if (!r.certificates().isEmpty()) {
            y = heading(t, "Certificates", accent, y);
            Font f = Typesetter.sans(Font.PLAIN, 9.6f);
            for (String c : r.certificates()) {
                g.setColor(accent);
                g.fill(new Ellipse2D.Float(MARGIN, y + t.lineHeight(f) / 2 - 2, 4, 4));
                y = t.paragraph(c, f, INK, MARGIN + 12, y, width - 12) + 2;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 28;
    }

    static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String part : name.trim().split("\\s+")) {
            if (!part.isEmpty() && out.length() < 2) {
                out.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return out.length() == 0 ? "CV" : out.toString();
    }

    private float heading(Typesetter t, String text, Color accent, float y) {
        Font f = Typesetter.sans(Font.BOLD, 12.5f);
        t.line(text, f, INK, MARGIN, y);
        Graphics2D g = t.graphics();
        g.setColor(accent);
        g.setStroke(new BasicStroke(2f));
        float w = t.width(text, f);
        g.draw(new Line2D.Float(MARGIN + w + 8, y + t.lineHeight(f) / 2, MARGIN + w + 30, y + t.lineHeight(f) / 2));
        return y + t.lineHeight(f) + 8;
    }

    private float point(Typesetter t, String period, String title, String place, String details, Color accent,
            float lineX, float textX, float textW, float y) {
        Graphics2D g = t.graphics();
        Font small = Typesetter.sans(Font.BOLD, 8.6f);
        if (!period.isEmpty()) {
            t.right(t.fit(period, small, DATE_COL), small, MUTED, lineX - 12, y + 1);
        }
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Float(lineX - 5, y + 2, 10, 10));
        g.setColor(accent);
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Float(lineX - 4, y + 3, 8, 8));
        Font bold = Typesetter.sans(Font.BOLD, 10.4f);
        y = t.line(t.fit(title, bold, textW), bold, INK, textX, y);
        if (!place.isEmpty()) {
            y = t.line(t.fit(place, Typesetter.sans(Font.PLAIN, 9.4f), textW), Typesetter.sans(Font.PLAIN, 9.4f),
                    accent, textX, y);
        }
        if (!details.isEmpty()) {
            y = t.paragraph(details, Typesetter.sans(Font.PLAIN, 9.3f), MUTED, textX, y + 1, textW, 1.25f);
        }
        return y + 12;
    }

    private void drawLine(Graphics2D g, float x, float top, float bottom) {
        // Drawn behind the dots by painting the dots again would be costly,
        // so the line is drawn in the gaps: dots are filled white first.
        java.awt.Composite old = g.getComposite();
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.DST_OVER));
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Line2D.Float(x, top + 6, x, bottom));
        g.setComposite(old);
    }

    private float tags(Typesetter t, java.util.List<String> items, Color accent, float x, float y, float width) {
        Font f = Typesetter.sans(Font.PLAIN, 9f);
        Graphics2D g = t.graphics();
        Color fill = ResumeTemplate.tint(accent, 0.88f);
        float cursor = x;
        float h = t.lineHeight(f) + 7;
        for (String item : items) {
            String label = t.fit(item, f, width - 16);
            float w = t.width(label, f) + 16;
            if (cursor > x && cursor + w > x + width) {
                cursor = x;
                y += h + 6;
            }
            g.setColor(fill);
            g.fill(new RoundRectangle2D.Float(cursor, y, w, h, 6, 6));
            t.line(label, f, accent.darker(), cursor + 8, y + 3.5f);
            cursor += w + 6;
        }
        return y + h;
    }
}
