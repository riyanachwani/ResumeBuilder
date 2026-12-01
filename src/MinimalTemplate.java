import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

/**
 * Minimal: a large left-aligned name, and section labels set in a narrow
 * left margin with the content beside them. Lots of white space and a
 * single accent colour, in the style of Swiss print design.
 */
public class MinimalTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x17181B);
    private static final Color MUTED = new Color(0x74777E);
    private static final Color RULE = new Color(0xE4E5E8);
    private static final float LEFT = 48f;
    private static final float GUTTER = 118f;

    @Override
    public String id() {
        return "minimal";
    }

    @Override
    public String displayName() {
        return "Minimal";
    }

    @Override
    public String description() {
        return "Labels in the margin, lots of white space.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0xC2410C);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        float right = Typesetter.PAGE_WIDTH - LEFT;
        float cx = LEFT + GUTTER;
        float cw = right - cx;
        float y = 52f;

        Font nameFont = Typesetter.sans(Font.PLAIN, 34f);
        y = t.paragraph(r.name().isEmpty() ? "Your Name" : r.name(), nameFont, INK, LEFT, y, right - LEFT - 150, 1.0f);
        if (!r.headline().isEmpty()) {
            y = t.line(r.headline(), Typesetter.sans(Font.BOLD, 11f), accent, LEFT, y + 2);
        }
        // Contact details stacked on the right of the name.
        float cy = 56f;
        Font contactFont = Typesetter.sans(Font.PLAIN, 8.8f);
        for (String item : r.contactLine()) {
            cy = t.right(t.fit(item, contactFont, 160), contactFont, MUTED, right, cy) + 1;
        }
        y = Math.max(y, cy) + 22;

        if (!r.summary().isEmpty()) {
            y = section(t, "About", accent, y);
            y = t.paragraph(r.summary(), Typesetter.sans(Font.PLAIN, 10f), INK, cx, y, cw, 1.35f) + 14;
        }
        if (!r.jobs().isEmpty()) {
            y = section(t, "Experience", accent, y);
            for (Resume.Job job : r.jobs()) {
                y = entry(t, job.role(), job.organisation(), job.period(), job.details(), cx, y, cw) + 9;
            }
            y += 5;
        }
        if (!r.schools().isEmpty()) {
            y = section(t, "Education", accent, y);
            for (Resume.School s : r.schools()) {
                String title = s.course().isEmpty() ? s.institution() : s.course();
                String place = s.course().isEmpty() ? "" : s.institution();
                y = entry(t, title, place, s.period(), s.result(), cx, y, cw) + 9;
            }
            y += 5;
        }
        if (!r.skills().isEmpty()) {
            y = section(t, "Skills", accent, y);
            y = t.inlineList(r.skills(), "  /  ", Typesetter.sans(Font.PLAIN, 10f), INK, RULE.darker(),
                    cx, y, cw) + 10;
        }
        if (!r.certificates().isEmpty()) {
            y = section(t, "Certificates", accent, y);
            for (String c : r.certificates()) {
                y = t.paragraph(c, Typesetter.sans(Font.PLAIN, 9.6f), INK, cx, y, cw) + 3;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 30;
    }

    /** Draws a rule across the page and the label in the margin; returns where content starts. */
    private float section(Typesetter t, String label, Color accent, float y) {
        Graphics2D g = t.graphics();
        g.setColor(RULE);
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Line2D.Float(LEFT, y, Typesetter.PAGE_WIDTH - LEFT, y));
        y += 10;
        t.line(label, Typesetter.sans(Font.BOLD, 9.5f), accent, LEFT, y);
        return y;
    }

    private float entry(Typesetter t, String title, String place, String period, String details,
            float x, float y, float width) {
        Font bold = Typesetter.sans(Font.BOLD, 10.4f);
        Font small = Typesetter.sans(Font.PLAIN, 8.8f);
        float pw = period.isEmpty() ? 0 : t.width(period, small) + 10;
        t.line(t.fit(title, bold, width - pw), bold, INK, x, y);
        if (!period.isEmpty()) {
            t.right(period, small, MUTED, x + width, y + 1);
        }
        y += t.lineHeight(bold);
        if (!place.isEmpty()) {
            y = t.line(t.fit(place, Typesetter.sans(Font.PLAIN, 9.5f), width), Typesetter.sans(Font.PLAIN, 9.5f),
                    MUTED, x, y);
        }
        if (!details.isEmpty()) {
            y = t.paragraph(details, Typesetter.sans(Font.PLAIN, 9.5f), INK, x, y + 2, width, 1.25f);
        }
        return y;
    }
}
