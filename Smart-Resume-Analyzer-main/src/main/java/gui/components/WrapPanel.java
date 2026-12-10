package gui.components;

import javax.swing.*;
import java.awt.*;

/**
 * FlowLayout panel that wraps child components onto multiple lines inside a JScrollPane
 * instead of expanding horizontally.
 */
public class WrapPanel extends JPanel implements Scrollable {

    public WrapPanel(int hgap, int vgap) {
        super(new FlowLayout(FlowLayout.LEFT, hgap, vgap));
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getParent() != null ? getParent().getWidth() : 0;
        if (width <= 0) {
            return super.getPreferredSize();
        }
        FlowLayout layout = (FlowLayout) getLayout();
        int hgap = layout.getHgap();
        int vgap = layout.getVgap();
        Insets insets = getInsets();
        int maxW = Math.max(100, width - insets.left - insets.right);

        int x = hgap;
        int y = vgap;
        int rowHeight = 0;

        for (Component c : getComponents()) {
            if (!c.isVisible()) continue;
            Dimension d = c.getPreferredSize();
            if (x > hgap && x + d.width + hgap > maxW) {
                x = hgap;
                y += rowHeight + vgap;
                rowHeight = 0;
            }
            x += d.width + hgap;
            rowHeight = Math.max(rowHeight, d.height);
        }
        y += rowHeight + vgap;
        return new Dimension(width, y + insets.top + insets.bottom);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 48;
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
