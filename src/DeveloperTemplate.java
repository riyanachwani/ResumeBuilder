import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Developer: a resume that reads a little like a well-kept README. Section
 * names and dates are set in a monospaced font, contact details sit in a
 * key and value table, and skills look like code tags.
 */
public class DeveloperTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x16181D);
    private static final Color MUTED = new Color(0x5F646D);
    private static final Color RULE = new Color(0xD9DCE1);
    private static final Color CODE_BG = new Color(0xF3F4F6);
    private static final float MARGIN = 48f;

    @Override
    public String id() {
        return "developer";
    }

    @Override
    public String displayName() {
        return "Developer";
    }

    @Override
    public String description() {
        return "Code-style headings and skill tags, for engineers.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0x15803D);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        float right = Typesetter.PAGE_WIDTH - MARGIN;
        float width = right - MARGIN;
        float y = 44f;

        Font prompt = Typesetter.mono(Font.PLAIN, 8.6f);
        t.line("$ cat resume.md", prompt, accent, MARGIN, y);
        y += t.lineHeight(prompt) + 4;
        Font nameFont = Typesetter.sans(Font.BOLD, 25f);
        y = t.line(t.fit(r.name().isEmpty() ? "Your Name" : r.name(), nameFont, width), nameFont, INK, MARGIN, y);
        if (!r.headline().isEmpty()) {
            Font hf = Typesetter.mono(Font.PLAIN, 10.5f);
            y = t.line(t.fit("// " + r.headline(), hf, width), hf, MUTED, MARGIN, y + 1);
        }
        y += 10;

        List<String[]> contact = new ArrayList<>();
        add(contact, "email", r.email());
        add(contact, "phone", r.phone());
        add(contact, "web", r.website());
        add(contact, "based", r.location());
        if (!contact.isEmpty()) {
            Font key = Typesetter.mono(Font.PLAIN, 8.4f);
            Font value = Typesetter.mono(Font.PLAIN, 8.6f);
            float colW = width / 2;
            float rowH = t.lineHeight(value) + 3;
            for (int i = 0; i < contact.size(); i++) {
                float cx = MARGIN + (i % 2) * colW;
                float cy = y + (i / 2) * rowH;
                t.line(contact.get(i)[0], key, accent, cx, cy);
                t.line(t.fit(contact.get(i)[1], value, colW - 54), value, INK, cx + 44, cy);
            }
            y += ((contact.size() + 1) / 2) * rowH + 8;
        }
        rule(g, y, right);
        y += 12;

        if (!r.summary().isEmpty()) {
            y = heading(t, "about", accent, y, right);
            y = t.paragraph(r.summary(), Typesetter.sans(Font.PLAIN, 9.6f), INK, MARGIN, y, width, 1.3f) + 12;
        }
        if (!r.jobs().isEmpty()) {
            y = heading(t, "experience", accent, y, right);
            for (Resume.Job job : r.jobs()) {
                y = entry(t, job.role(), job.organisation(), job.period(), job.details(), accent, y, right);
            }
            y += 4;
        }
        if (!r.schools().isEmpty()) {
            y = heading(t, "education", accent, y, right);
            for (Resume.School s : r.schools()) {
                String title = s.course().isEmpty() ? s.institution() : s.course();
                String place = s.course().isEmpty() ? "" : s.institution();
                y = entry(t, title, place, s.period(), s.result(), accent, y, right);
            }
            y += 4;
        }
        if (!r.skills().isEmpty()) {
            y = heading(t, "skills", accent, y, right);
            y = codeTags(t, r.skills(), accent, y, width) + 14;
        }
        if (!r.certificates().isEmpty()) {
            y = heading(t, "certificates", accent, y, right);
            Font mark = Typesetter.mono(Font.PLAIN, 9f);
            Font f = Typesetter.sans(Font.PLAIN, 9.5f);
            for (String c : r.certificates()) {
                t.line("-", mark, accent, MARGIN, y);
                y = t.paragraph(c, f, INK, MARGIN + 12, y, width - 12) + 2;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 28;
    }

    private static void add(List<String[]> rows, String key, String value) {
        if (!value.isEmpty()) {
            rows.add(new String[]{key, value});
        }
    }

    private static void rule(Graphics2D g, float y, float right) {
        g.setColor(RULE);
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Line2D.Float(MARGIN, y, right, y));
    }

    private float heading(Typesetter t, String text, Color accent, float y, float right) {
        Font f = Typesetter.mono(Font.BOLD, 10.5f);
        String label = "## " + text;
        t.line(label, f, accent, MARGIN, y);
        Graphics2D g = t.graphics();
        g.setColor(RULE);
        g.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{2, 3}, 0));
        float mid = y + t.lineHeight(f) / 2;
        g.draw(new Line2D.Float(MARGIN + t.width(label, f) + 10, mid, right, mid));
        return y + t.lineHeight(f) + 6;
    }

    private float entry(Typesetter t, String title, String place, String period, String details, Color accent,
            float y, float right) {
        Font date = Typesetter.mono(Font.PLAIN, 8.6f);
        float dateW = period.isEmpty() ? 0 : t.width(period, date) + 12;
        Font bold = Typesetter.sans(Font.BOLD, 10.4f);
        Font at = Typesetter.sans(Font.PLAIN, 10f);
        float x = MARGIN;
        String head = t.fit(title, bold, right - MARGIN - dateW);
        t.line(head, bold, INK, x, y);
        float used = t.width(head, bold);
        if (!place.isEmpty()) {
            String where = t.fit("  @ " + place, at, right - MARGIN - dateW - used);
            t.line(where, at, accent, x + used, y + 0.4f);
        }
        if (!period.isEmpty()) {
            t.right(period, date, MUTED, right, y + 1);
        }
        y += t.lineHeight(bold);
        if (!details.isEmpty()) {
            y = t.paragraph(details, Typesetter.sans(Font.PLAIN, 9.3f), MUTED, MARGIN, y + 1, right - MARGIN, 1.25f);
        }
        return y + 9;
    }

    private float codeTags(Typesetter t, List<String> items, Color accent, float y, float width) {
        Font f = Typesetter.mono(Font.PLAIN, 8.8f);
        Graphics2D g = t.graphics();
        float cursor = MARGIN;
        float h = t.lineHeight(f) + 6;
        for (String item : items) {
            String label = t.fit(item, f, width - 14);
            float w = t.width(label, f) + 14;
            if (cursor > MARGIN && cursor + w > MARGIN + width) {
                cursor = MARGIN;
                y += h + 6;
            }
            g.setColor(CODE_BG);
            g.fill(new RoundRectangle2D.Float(cursor, y, w, h, 4, 4));
            g.setColor(ResumeTemplate.tint(accent, 0.55f));
            g.setStroke(new BasicStroke(0.7f));
            g.draw(new RoundRectangle2D.Float(cursor, y, w, h, 4, 4));
            t.line(label, f, accent.darker(), cursor + 7, y + 3);
            cursor += w + 6;
        }
        return y + h;
    }
}
