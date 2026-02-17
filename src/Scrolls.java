import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

/** Borderless scroll panes that blend into the editing panel. */
final class Scrolls {

    private Scrolls() {
    }

    /** Scrolls back to the top once pending layout has finished. */
    static void toTop(JScrollPane pane) {
        javax.swing.SwingUtilities.invokeLater(() -> pane.getViewport().setViewPosition(new java.awt.Point(0, 0)));
    }

    static JScrollPane plain(Component view) {
        JScrollPane pane = new JScrollPane(view, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        ThinScrollBar.apply(pane.getVerticalScrollBar(), new java.awt.Color(0xC4C8CE));
        return pane;
    }
}
