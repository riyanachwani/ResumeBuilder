import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Sidebar: a full-height coloured column on the left holds the name,
 * contact details, skills and certificates, and the main column on the
 * right holds the profile, experience and education. A modern look that
 * keeps the key facts visible at a glance.
 */
public class SidebarTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x1D1F23);
    private static final Color MUTED = new Color(0x666A72);
    private static final float SIDE = 196f;
    private static final float PAD = 24f;

    @Override
    public String id() {
        return "sidebar";
    }

    @Override
    public String displayName() {
        return "Sidebar";
    }

    @Override
    public String description() {
        return "Coloured side column with contact and skills.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0x0E5E6F);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        Color onAccent = ResumeTemplate.textOn(accent);
        Color softOnAccent = onAccent.equals(Color.WHITE) ? new Color(255, 255, 255, 190) : MUTED;

        g.setColor(accent);
        g.fill(new Rectangle2D.Float(0, 0, SIDE, Typesetter.PAGE_HEIGHT));

        // Side column
        float sx = PAD;
        float sw = SIDE - 2 * PAD;
        float sy = 44f;
        sy = t.paragraph(r.name().isEmpty() ? "Your Name" : r.name(), Typesetter.sans(Font.BOLD, 21f), onAccent,
                sx, sy, sw, 1.0f);
        if (!r.headline().isEmpty()) {
            sy = t.paragraph(r.headline(), Typesetter.sans(Font.PLAIN, 10.5f), softOnAccent, sx, sy + 4, sw);
        }
        sy += 18;
        if (!r.contactLine().isEmpty()) {
            sy = sideHeading(t, "Contact", onAccent, sx, sy, sw);
            sy = contact(t, "Email", r.email(), onAccent, softOnAccent, sx, sy, sw);
            sy = contact(t, "Phone", r.phone(), onAccent, softOnAccent, sx, sy, sw);
            sy = contact(t, "Location", r.location(), onAccent, softOnAccent, sx, sy, sw);
            sy = contact(t, "Website", r.website(), onAccent, softOnAccent, sx, sy, sw);
            sy += 8;
        }
        if (!r.skills().isEmpty()) {
            sy = sideHeading(t, "Skills", onAccent, sx, sy, sw);
            sy = pills(t, r, accent, onAccent, sx, sy, sw) + 10;
        }
        if (!r.certificates().isEmpty()) {
            sy = sideHeading(t, "Certificates", onAccent, sx, sy, sw);
            for (String c : r.certificates()) {
                sy = t.paragraph(c, Typesetter.sans(Font.PLAIN, 8.8f), onAccent, sx, sy, sw, 1.15f) + 5;
            }
        }

        // Main column
        float mx = SIDE + 30f;
        float mw = Typesetter.PAGE_WIDTH - mx - 36f;
        float y = 44f;
        if (!r.summary().isEmpty()) {
            y = heading(t, "Profile", accent, mx, y, mw);
            y = t.paragraph(r.summary(), Typesetter.sans(Font.PLAIN, 9.8f), INK, mx, y, mw, 1.3f) + 12;
        }
        if (!r.jobs().isEmpty()) {
            y = heading(t, "Experience", accent, mx, y, mw);
            for (Resume.Job job : r.jobs()) {
                y = entry(t, job.role(), job.organisation(), job.period(), job.details(), accent, mx, y, mw) + 8;
            }
            y += 4;
        }
        if (!r.schools().isEmpty()) {
            y = heading(t, "Education", accent, mx, y, mw);
            for (Resume.School s : r.schools()) {
                String title = s.course().isEmpty() ? s.institution() : s.course();
                String place = s.course().isEmpty() ? "" : s.institution();
                y = entry(t, title, place, s.period(), s.result(), accent, mx, y, mw) + 8;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 28;
    }

    private float sideHeading(Typesetter t, String text, Color color, float x, float y, float width) {
        Font f = Typesetter.tracked(Typesetter.sans(Font.BOLD, 8.5f), 0.22f);
        y = t.line(text.toUpperCase(), f, color, x, y);
        Graphics2D g = t.graphics();
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Line2D.Float(x, y + 2, x + width, y + 2));
        return y + 9;
    }

    private float contact(Typesetter t, String label, String value, Color strong, Color soft,
            float x, float y, float width) {
        if (value.isEmpty()) {
            return y;
        }
        y = t.line(label, Typesetter.sans(Font.PLAIN, 7.8f), soft, x, y);
        return t.paragraph(value, Typesetter.sans(Font.BOLD, 8.8f), strong, x, y, width, 1.1f) + 6;
    }

    private float pills(Typesetter t, Resume r, Color accent, Color onAccent, float x, float y, float width) {
        Font f = Typesetter.sans(Font.PLAIN, 8.6f);
        Graphics2D g = t.graphics();
        float cursor = x;
        float h = t.lineHeight(f) + 6;
        Color pill = onAccent.equals(Color.WHITE) ? new Color(255, 255, 255, 46) : new Color(0, 0, 0, 22);
        for (String skill : r.skills()) {
            String label = t.fit(skill, f, width - 14);
            float w = t.width(label, f) + 14;
            if (cursor > x && cursor + w > x + width) {
                cursor = x;
                y += h + 5;
            }
            g.setColor(pill);
            g.fill(new RoundRectangle2D.Float(cursor, y, w, h, h, h));
            t.line(label, f, onAccent, cursor + 7, y + 3);
            cursor += w + 5;
        }
        return y + h;
    }

    private float heading(Typesetter t, String text, Color accent, float x, float y, float width) {
        Font f = Typesetter.sans(Font.BOLD, 13f);
        Graphics2D g = t.graphics();
        g.setColor(accent);
        g.fill(new Rectangle2D.Float(x, y + 3, 4, t.lineHeight(f) - 6));
        t.line(text, f, INK, x + 11, y);
        return y + t.lineHeight(f) + 6;
    }

    private float entry(Typesetter t, String title, String place, String period, String details, Color accent,
            float x, float y, float width) {
        Font bold = Typesetter.sans(Font.BOLD, 10.4f);
        Font small = Typesetter.sans(Font.PLAIN, 8.6f);
        float periodWidth = period.isEmpty() ? 0 : t.width(period, small) + 10;
        y = t.line(t.fit(title, bold, width - periodWidth), bold, INK, x, y);
        if (!period.isEmpty()) {
            t.right(period, small, MUTED, x + width, y - t.lineHeight(bold) + 1);
        }
        if (!place.isEmpty()) {
            y = t.line(t.fit(place, Typesetter.sans(Font.PLAIN, 9.4f), width), Typesetter.sans(Font.PLAIN, 9.4f),
                    accent, x, y);
        }
        if (!details.isEmpty()) {
            y = t.paragraph(details, Typesetter.sans(Font.PLAIN, 9.3f), MUTED, x, y + 2, width, 1.25f);
        }
        return y;
    }
}
