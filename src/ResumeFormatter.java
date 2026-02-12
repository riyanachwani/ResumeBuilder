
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

    /** Escapes a multi-line block of text and keeps its line breaks. */
    public static String paragraph(String text) {
        String body = escape(text == null ? "" : text.strip())
                .replace("\r\n", "\n")
                .replace("\n", "<br>");
        return "<html>" + body + "</html>";
    }

    /** Builds a bulleted list from the given entries. */
    public static String bulletList(String... entries) {
        StringBuilder out = new StringBuilder("<html><ul>");
        for (String entry : entries) {
            out.append("<li>").append(escape(entry)).append("</li>");
        }
        return out.append("</ul></html>").toString();
    }
}
