import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;

/**
 * Executive: a solid header band across the top with the name in a large
 * serif, then two columns: experience and profile on the wide left, and
 * education, skills and certificates in a tinted panel on the right.
 * A confident look for senior and client-facing roles.
 */
public class ExecutiveTemplate implements ResumeTemplate {

    private static final Color INK = new Color(0x1C1D21);
    private static final Color MUTED = new Color(0x696C73);
    private static final float BAND = 128f;
    private static final float MARGIN = 40f;
    private static final float SPLIT = 372f;

    @Override
    public String id() {
        return "executive";
    }

    @Override
    public String displayName() {
        return "Executive";
    }

    @Override
    public String description() {
        return "Bold header band and a two-column body.";
    }

    @Override
    public Color defaultAccent() {
        return new Color(0x2B2D42);
    }

    @Override
    public boolean paint(Graphics2D g, Resume r, Color accent) {
        Typesetter t = new Typesetter(g);
        Color onAccent = ResumeTemplate.textOn(accent);
        Color soft = onAccent.equals(Color.WHITE) ? new Color(255, 255, 255, 185) : MUTED;
        float right = Typesetter.PAGE_WIDTH - MARGIN;

        g.setColor(accent);
        g.fill(new Rectangle2D.Float(0, 0, Typesetter.PAGE_WIDTH, BAND));
        float y = 34f;
        y = t.line(t.fit(r.name().isEmpty() ? "Your Name" : r.name(), Typesetter.serif(Font.BOLD, 28f), 330),
                Typesetter.serif(Font.BOLD, 28f), onAccent, MARGIN, y);
        if (!r.headline().isEmpty()) {
            t.line(t.fit(r.headline().toUpperCase(), Typesetter.tracked(Typesetter.sans(Font.PLAIN, 9.5f), 0.2f), 330),
                    Typesetter.tracked(Typesetter.sans(Font.PLAIN, 9.5f), 0.2f), soft, MARGIN, y + 4);
        }
        float cy = 34f;
        Font cf = Typesetter.sans(Font.PLAIN, 8.8f);
        for (String item : r.contactLine()) {
            cy = t.right(t.fit(item, cf, 170), cf, onAccent, right, cy) + 2;
        }

        // Right panel
        Color panel = ResumeTemplate.tint(accent, 0.92f);
        g.setColor(panel);
        g.fill(new Rectangle2D.Float(SPLIT, BAND, Typesetter.PAGE_WIDTH - SPLIT, Typesetter.PAGE_HEIGHT - BAND));
        float px = SPLIT + 22f;
        float pw = Typesetter.PAGE_WIDTH - px - 26f;
        float py = BAND + 28f;
        if (!r.schools().isEmpty()) {
            py = heading(t, "Education", accent, px, py, pw);
            for (Resume.School s : r.schools()) {
                Font bold = Typesetter.sans(Font.BOLD, 9.8f);
                py = t.paragraph(s.course().isEmpty() ? s.institution() : s.course(), bold, INK, px, py, pw, 1.1f);
                if (!s.course().isEmpty() && !s.institution().isEmpty()) {
                    py = t.paragraph(s.institution(), Typesetter.sans(Font.PLAIN, 9f), MUTED, px, py, pw, 1.1f);
                }
                String meta = String.join("  ·  ", java.util.stream.Stream.of(s.period(), s.result())
                        .filter(v -> !v.isEmpty()).toList());
                if (!meta.isEmpty()) {
                    py = t.line(meta, Typesetter.sans(Font.BOLD, 8.6f), accent, px, py + 1);
                }
                py += 9;
            }
            py += 4;
        }
        if (!r.skills().isEmpty()) {
            py = heading(t, "Skills", accent, px, py, pw);
            Font sf = Typesetter.sans(Font.PLAIN, 9.4f);
            for (String skill : r.skills()) {
                g.setColor(accent);
                g.fill(new Rectangle2D.Float(px, py + t.lineHeight(sf) / 2 - 1.5f, 3, 3));
                py = t.paragraph(skill, sf, INK, px + 10, py, pw - 10, 1.15f) + 2;
            }
            py += 10;
        }
        if (!r.certificates().isEmpty()) {
            py = heading(t, "Certificates", accent, px, py, pw);
            for (String c : r.certificates()) {
                py = t.paragraph(c, Typesetter.sans(Font.PLAIN, 9f), INK, px, py, pw, 1.15f) + 5;
            }
        }

        // Main column
        float mx = MARGIN;
        float mw = SPLIT - MARGIN - 26f;
        float my = BAND + 28f;
        if (!r.summary().isEmpty()) {
            my = heading(t, "Profile", accent, mx, my, mw);
            my = t.paragraph(r.summary(), Typesetter.serif(Font.PLAIN, 10f), INK, mx, my, mw, 1.3f) + 14;
        }
        if (!r.jobs().isEmpty()) {
            my = heading(t, "Experience", accent, mx, my, mw);
            for (Resume.Job job : r.jobs()) {
                Font bold = Typesetter.sans(Font.BOLD, 10.6f);
                Font small = Typesetter.sans(Font.BOLD, 8.6f);
                float pwid = job.period().isEmpty() ? 0 : t.width(job.period(), small) + 10;
                t.line(t.fit(job.role(), bold, mw - pwid), bold, INK, mx, my);
                if (!job.period().isEmpty()) {
                    t.right(job.period(), small, accent, mx + mw, my + 1);
                }
                my += t.lineHeight(bold);
                if (!job.organisation().isEmpty()) {
                    my = t.line(t.fit(job.organisation(), Typesetter.serif(Font.ITALIC, 9.8f), mw),
                            Typesetter.serif(Font.ITALIC, 9.8f), MUTED, mx, my);
                }
                if (!job.details().isEmpty()) {
                    my = t.paragraph(job.details(), Typesetter.serif(Font.PLAIN, 9.6f), INK, mx, my + 2, mw, 1.25f);
                }
                my += 10;
            }
        }
        return t.lowestY() > Typesetter.PAGE_HEIGHT - 28;
    }

    private float heading(Typesetter t, String text, Color accent, float x, float y, float width) {
        Font f = Typesetter.tracked(Typesetter.sans(Font.BOLD, 9.2f), 0.18f);
        y = t.line(text.toUpperCase(), f, accent, x, y);
        Graphics2D g = t.graphics();
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new Line2D.Float(x, y + 2, x + 26, y + 2));
        return y + 11;
    }
}
