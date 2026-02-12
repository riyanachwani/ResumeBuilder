
/**
 * Turns the plain text typed into the form into the small HTML snippets that
 * the resume preview labels render.
 *
 * Swing labels interpret anything starting with {@code <html>} as markup, so
 * every value typed by the user is escaped first. Without this, a skill such
 * as {@code C++ & <Java>} would break the layout or disappear from the resume.
 */
public final class ResumeFormatter {

    private ResumeFormatter() {
    }

    /** Escapes the characters that have a meaning in HTML. */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&#39;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * Returns a single-line value for a label. Labels only treat text as HTML
     * when it starts with {@code <html>}, so plain text is returned as it is
     * and only that case is escaped.
     */
    public static String plain(String text) {
        String value = text == null ? "" : text.strip();
        if (value.regionMatches(true, 0, "<html", 0, 5)) {
            return "<html>" + escape(value) + "</html>";
        }
        return value;
    }

    /** Escapes a multi-line block of text and keeps its line breaks. */
    public static String paragraph(String text) {
        String body = escape(text == null ? "" : text.strip())
                .replace("\r\n", "\n")
                .replace("\n", "<br>");
        return "<html>" + body + "</html>";
    }

    /**
     * Builds a bulleted list from the given entries. Blank entries are left
     * out, so a section with only two skills does not show two empty bullets.
     * Returns an empty string when every entry is blank.
     */
    public static String bulletList(String... entries) {
        StringBuilder items = new StringBuilder();
        if (entries != null) {
            for (String entry : entries) {
                if (entry != null && !entry.isBlank()) {
                    items.append("<li>").append(escape(entry.strip())).append("</li>");
                }
            }
        }
        if (items.length() == 0) {
            return "";
        }
        return "<html><ul>" + items + "</ul></html>";
    }
}
