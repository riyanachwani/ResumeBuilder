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
        JScrollPane pane = new JScrollPane(new FitWidth(view), ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        ThinScrollBar.apply(pane.getVerticalScrollBar(), new java.awt.Color(0xC4C8CE));
        return pane;
    }

    /** Keeps the content as wide as the visible area, so rows can wrap. */
    private static final class FitWidth extends javax.swing.JPanel implements javax.swing.Scrollable {
        FitWidth(Component view) {
            super(new java.awt.BorderLayout());
            setOpaque(false);
            add(view, java.awt.BorderLayout.CENTER);
        }

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientation, int direction) {
            return r.height - 32;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
