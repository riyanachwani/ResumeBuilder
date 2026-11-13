import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.List;

/**
 * Elegant: a centred, serif resume in the style of a printed letterhead.
 * The name is spaced out in capitals between two fine rules, section
 * names sit centred between small diamonds, and skills run in two columns.
 */
public class ElegantTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x231F1C);
    private static final Color MUTED = new Color(0x6F6862);
    private static final float MARGIN = 58f;

    @Override
    public String id() {
        return "elegant";
    }

    @Override
    public String displayName() {
        return "Elegant";
    }

    @Override
    public String description() {
        return "Centred serif letterhead, for formal roles.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0x7A4E2D);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        float right = Typesetter.PAGE_WIDTH - MARGIN;
        float width = right - MARGIN;
        float mid = Typesetter.PAGE_WIDTH / 2;
        float y = 46f;

        g.setColor(accent);
        g.setStroke(new BasicStroke(0.6f));
        g.draw(new Line2D.Float(MARGIN, y, right, y));
        g.draw(new Line2D.Float(MARGIN, y + 2.5f, right, y + 2.5f));
        y += 16;

        Font nameFont = Typesetter.tracked(Typesetter.serif(Font.PLAIN, 23f), 0.16f);
        String name = r.name().isEmpty() ? "YOUR NAME" : r.name().toUpperCase();
        y = t.center(t.fit(name, nameFont, width), nameFont, INK, mid, y);
        if (!r.headline().isEmpty()) {
            Font hf = Typesetter.serif(Font.ITALIC, 11.5f);
            y = t.center(t.fit(r.headline(), hf, width), hf, accent, mid, y + 3);
        }
        y += 8;
        if (!r.contactLine().isEmpty()) {
            Font cf = Typesetter.serif(Font.PLAIN, 8.8f);
            y = t.center(t.fit(String.join("   •   ", r.contactLine()), cf, width), cf, MUTED, mid, y);
        }
        y += 8;
        g.setColor(accent);
        g.setStroke(new BasicStroke(0.6f));
        g.draw(new Line2D.Float(MARGIN, y, right, y));
        g.draw(new Line2D.Float(MARGIN, y + 2.5f, right, y + 2.5f));
        y += 18;

        if (!r.summary().isEmpty()) {
            Font sf = Typesetter.serif(Font.ITALIC, 10.2f);
            for (String row : t.wrap(r.summary(), sf, width - 40)) {
                t.center(row, sf, INK, mid, y);
                y += t.lineHeight(sf) * 1.3f;
            }
            y += 12;
        }
        if (!r.jobs().isEmpty()) {
            y = heading(t, "Experience", accent, y, mid);
            for (Resume.Job job : r.jobs()) {
                y = entry(t, job.role(), job.organisation(), job.period(), job.details(), accent, y, right);
            }
            y += 4;
        }
        if (!r.schools().isEmpty()) {
            y = heading(t, "Education", accent, y, mid);
            for (Resume.School s : r.schools()) {
                String title = s.course().isEmpty() ? s.institution() : s.course();
                String place = s.course().isEmpty() ? "" : s.institution();
                y = entry(t, title, place, s.period(), s.result(), accent, y, right);
            }
            y += 4;
        }
        if (!r.skills().isEmpty()) {
            y = heading(t, "Skills", accent, y, mid);
            y = columns(t, r.skills(), accent, y, width) + 12;
        }
        if (!r.certificates().isEmpty()) {
            y = heading(t, "Certificates", accent, y, mid);
            Font f = Typesetter.serif(Font.PLAIN, 9.8f);
            for (String c : r.certificates()) {
                y = t.center(t.fit(c, f, width), f, INK, mid, y) + 2;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 28;
    }

    private float heading(Typesetter t, String text, Color accent, float y, float mid) {
        Font f = Typesetter.tracked(Typesetter.serif(Font.PLAIN, 10.5f), 0.22f);
        String label = text.toUpperCase();
        float w = t.width(label, f);
        t.center(label, f, accent, mid, y);
        float cy = y + t.lineHeight(f) / 2;
        diamond(t.graphics(), mid - w / 2 - 14, cy, accent);
        diamond(t.graphics(), mid + w / 2 + 14, cy, accent);
        Graphics2D g = t.graphics();
        g.setStroke(new BasicStroke(0.5f));
        g.draw(new Line2D.Float(MARGIN, cy, mid - w / 2 - 22, cy));
        g.draw(new Line2D.Float(mid + w / 2 + 22, cy, Typesetter.PAGE_WIDTH - MARGIN, cy));
        return y + t.lineHeight(f) + 9;
    }

    private static void diamond(Graphics2D g, float x, float y, Color accent) {
        Path2D.Float d = new Path2D.Float();
        d.moveTo(x, y - 3);
        d.lineTo(x + 3, y);
        d.lineTo(x, y + 3);
        d.lineTo(x - 3, y);
        d.closePath();
        g.setColor(accent);
        g.fill(d);
    }

    private float entry(Typesetter t, String title, String place, String period, String details, Color accent,
            float y, float right) {
        Font bold = Typesetter.serif(Font.BOLD, 10.8f);
        Font date = Typesetter.serif(Font.ITALIC, 9.4f);
        float dateW = period.isEmpty() ? 0 : t.width(period, date) + 12;
        t.line(t.fit(title, bold, right - MARGIN - dateW), bold, INK, MARGIN, y);
        if (!period.isEmpty()) {
            t.right(period, date, MUTED, right, y + 1);
        }
        y += t.lineHeight(bold);
        if (!place.isEmpty()) {
            Font pf = Typesetter.tracked(Typesetter.serif(Font.PLAIN, 8.8f), 0.08f);
            y = t.line(t.fit(place.toUpperCase(), pf, right - MARGIN), pf, accent, MARGIN, y);
        }
        if (!details.isEmpty()) {
            y = t.paragraph(details, Typesetter.serif(Font.PLAIN, 9.6f), MUTED, MARGIN, y + 1, right - MARGIN, 1.25f);
        }
        return y + 9;
    }

    private float columns(Typesetter t, List<String> items, Color accent, float y, float width) {
        Font f = Typesetter.serif(Font.PLAIN, 9.8f);
        float colW = width / 2;
        float rowH = t.lineHeight(f) + 3;
        int rows = (items.size() + 1) / 2;
        for (int i = 0; i < items.size(); i++) {
            float x = MARGIN + 30 + (i / rows) * colW;
            float row = y + (i % rows) * rowH;
            diamond(t.graphics(), x - 10, row + t.lineHeight(f) / 2, accent);
            t.line(t.fit(items.get(i), f, colW - 40), f, INK, x, row);
        }
        return y + rows * rowH;
    }
}
