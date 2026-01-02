import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/**
 * A FlowLayout that wraps onto new rows and reports the height it really
 * needs, so a row of tags grows downwards inside a scroll pane instead of
 * running off the side.
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return size(target);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension d = size(target);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension size(Container target) {
        synchronized (target.getTreeLock()) {
            int width = target.getSize().width;
            if (width == 0 && target.getParent() != null) {
                width = target.getParent().getSize().width;
            }
            if (width == 0) {
                width = Integer.MAX_VALUE;
            }
            Insets in = target.getInsets();
            int maxWidth = width - in.left - in.right - getHgap() * 2;
            int rowWidth = 0;
            int rowHeight = 0;
            int height = in.top + in.bottom + getVgap() * 2;
            int widest = 0;
            for (int i = 0; i < target.getComponentCount(); i++) {
                java.awt.Component c = target.getComponent(i);
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = c.getPreferredSize();
                if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                    height += rowHeight + getVgap();
                    widest = Math.max(widest, rowWidth);
                    rowWidth = 0;
                    rowHeight = 0;
                }
                rowWidth += d.width + getHgap();
                rowHeight = Math.max(rowHeight, d.height);
            }
            height += rowHeight;
            widest = Math.max(widest, rowWidth);
            return new Dimension(Math.min(widest + in.left + in.right + getHgap() * 2, width), height);
        }
    }
}
