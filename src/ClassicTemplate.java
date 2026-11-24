import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

/**
 * Classic: a centred serif name over a single column, with small spaced-out
 * section headings and a hairline rule. Suits formal applications and
 * places that still print resumes.
 */
public class ClassicTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x1D1F23);
    private static final Color MUTED = new Color(0x6B6F76);
    private static final Color RULE = new Color(0xD9DBDF);
    private static final float MARGIN = 54f;

    @Override
    public String id() {
        return "classic";
    }

    @Override
    public String displayName() {
        return "Classic";
    }

    @Override
    public String description() {
        return "Centred serif, one column. Formal and easy to scan.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0x1F3A5F);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        float width = Typesetter.PAGE_WIDTH - 2 * MARGIN;
        float center = Typesetter.PAGE_WIDTH / 2;
        float y = 50f;

        y = t.center(r.name().isEmpty() ? "Your Name" : r.name(), Typesetter.serif(Font.PLAIN, 30f), INK, center, y);
        if (!r.headline().isEmpty()) {
            y = t.center(r.headline().toUpperCase(), Typesetter.tracked(Typesetter.sans(Font.BOLD, 9.5f), 0.18f),
                    accent, center, y + 2);
        }
        if (!r.contactLine().isEmpty()) {
            y = t.center(t.fit(String.join("   ·   ", r.contactLine()), Typesetter.sans(Font.PLAIN, 8.8f), width),
                    Typesetter.sans(Font.PLAIN, 8.8f), MUTED, center, y + 6);
        }
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Line2D.Float(MARGIN, y + 10, MARGIN + width, y + 10));
        y += 22;

        if (!r.summary().isEmpty()) {
            y = heading(t, "Profile", accent, y, width);
            y = t.paragraph(r.summary(), Typesetter.serif(Font.PLAIN, 10f), INK, MARGIN, y, width, 1.25f) + 6;
        }
        if (!r.jobs().isEmpty()) {
            y = heading(t, "Experience", accent, y, width);
            for (Resume.Job job : r.jobs()) {
                y = entry(t, job.role(), job.organisation(), job.period(), job.details(), y, width) + 6;
            }
        }
        if (!r.schools().isEmpty()) {
            y = heading(t, "Education", accent, y, width);
            for (Resume.School school : r.schools()) {
                String title = school.course().isEmpty() ? school.institution() : school.course();
                String place = school.course().isEmpty() ? "" : school.institution();
                y = entry(t, title, place, school.period(), school.result(), y, width) + 6;
            }
        }
        if (!r.skills().isEmpty()) {
            y = heading(t, "Skills", accent, y, width);
            y = t.inlineList(r.skills(), "   ·   ", Typesetter.serif(Font.PLAIN, 10f), INK, accent,
                    MARGIN, y, width) + 4;
        }
        if (!r.certificates().isEmpty()) {
            y = heading(t, "Certificates", accent, y, width);
            Font f = Typesetter.serif(Font.PLAIN, 10f);
            for (String c : r.certificates()) {
                t.line("•", f, accent, MARGIN, y);
                y = t.paragraph(c, f, INK, MARGIN + 12, y, width - 12) + 1;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 30;
    }

    private float heading(Typesetter t, String text, Color accent, float y, float width) {
        Font f = Typesetter.tracked(Typesetter.sans(Font.BOLD, 9f), 0.2f);
        String label = text.toUpperCase();
        t.line(label, f, accent, MARGIN, y);
        float textWidth = t.width(label, f);
        Graphics2D g = t.graphics();
        g.setColor(RULE);
        g.setStroke(new BasicStroke(0.7f));
        float mid = y + t.lineHeight(f) / 2;
        g.draw(new Line2D.Float(MARGIN + textWidth + 10, mid, MARGIN + width, mid));
        return y + t.lineHeight(f) + 5;
    }

    private float entry(Typesetter t, String title, String place, String period, String details, float y, float width) {
        Font bold = Typesetter.sans(Font.BOLD, 10.2f);
        Font plain = Typesetter.sans(Font.PLAIN, 10.2f);
        Font small = Typesetter.sans(Font.PLAIN, 8.8f);
        float periodWidth = period.isEmpty() ? 0 : t.width(period, small) + 12;
        String head = t.fit(title, bold, width - periodWidth);
        t.line(head, bold, INK, MARGIN, y);
        if (!place.isEmpty()) {
            float x = MARGIN + t.width(head, bold);
            t.line(t.fit(", " + place, plain, width - periodWidth - t.width(head, bold)), plain, MUTED, x, y);
        }
        if (!period.isEmpty()) {
            t.right(period, small, MUTED, MARGIN + width, y + 1);
        }
        y += t.lineHeight(bold);
        if (!details.isEmpty()) {
            y = t.paragraph(details, Typesetter.serif(Font.PLAIN, 9.6f), INK, MARGIN, y + 1, width);
        }
        return y;
    }
}
