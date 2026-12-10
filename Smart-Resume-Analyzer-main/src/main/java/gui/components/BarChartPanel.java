package gui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom Java2D rounded-top vertical bar chart matching the "Average match score by job"
 * chart in the SmartHire reference screenshot.
 */
public class BarChartPanel extends JPanel {

    public static class BarItem {
        public final String label;
        public final String fullLabel;
        public final double value; // 0..100

        public BarItem(String label, String fullLabel, double value) {
            this.label = label;
            this.fullLabel = fullLabel;
            this.value = value;
        }
    }

    private final List<BarItem> items = new ArrayList<>();
    private final List<Rectangle> barBounds = new ArrayList<>();
    private int selectedIndex = -1;
    private int hoveredIndex = -1;

    public BarChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 195));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = findBarAt(e.getPoint());
                if (idx != hoveredIndex) {
                    hoveredIndex = idx;
                    if (idx >= 0) {
                        BarItem b = items.get(idx);
                        setToolTipText(String.format("%s: %.1f%% avg score", b.fullLabel, b.value));
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    } else {
                        setToolTipText(null);
                        setCursor(Cursor.getDefaultCursor());
                    }
                    repaint();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = findBarAt(e.getPoint());
                if (idx >= 0) {
                    selectedIndex = idx;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoveredIndex = -1;
                repaint();
            }
        });
    }

    public void setData(List<BarItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        // Highlight the highest-scoring job by default (just like the highlighted bar in reference)
        selectedIndex = -1;
        double best = -1;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).value > best) {
                best = items.get(i).value;
                selectedIndex = i;
            }
        }
        repaint();
    }

    private int findBarAt(Point p) {
        for (int i = 0; i < barBounds.size(); i++) {
            if (barBounds.get(i).contains(p)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        barBounds.clear();
        int w = getWidth();
        int h = getHeight();

        if (items.isEmpty()) {
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.setFont(Theme.font(13));
            String msg = "Add jobs and candidates to view average match scores.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int leftPad = 12;
        int rightPad = 12;
        int topPad = 24;
        int bottomPad = 30;
        int plotW = Math.max(40, w - leftPad - rightPad);
        int plotH = Math.max(40, h - topPad - bottomPad);

        int count = items.size();
        int slotW = plotW / count;
        int barW = Math.min(54, Math.max(22, (int) (slotW * 0.64)));

        for (int i = 0; i < count; i++) {
            BarItem item = items.get(i);
            double clamped = Math.max(6.0, Math.min(100.0, item.value));
            int barH = (int) Math.round((clamped / 100.0) * plotH);
            int x = leftPad + i * slotW + (slotW - barW) / 2;
            int y = topPad + (plotH - barH);

            barBounds.add(new Rectangle(x, y, barW, barH));

            boolean active = (i == selectedIndex) || (i == hoveredIndex);
            g2.setColor(active ? Theme.PRIMARY : Theme.BAR_MUTED);

            // Rounded top corners (with flat bottom), matching screenshot
            int arc = 10;
            Shape barShape = new RoundRectangle2D.Float(x, y, barW, barH + arc, arc, arc);
            Shape prevClip = g2.getClip();
            g2.clipRect(x, y, barW, barH);
            g2.fill(barShape);
            g2.setClip(prevClip);

            // Show percentage above bar when highlighted/hovered
            if (active) {
                g2.setFont(Theme.fontBold(11));
                g2.setColor(Theme.PRIMARY);
                String pct = String.format("%.0f%%", item.value);
                FontMetrics fmPct = g2.getFontMetrics();
                g2.drawString(pct, x + (barW - fmPct.stringWidth(pct)) / 2, Math.max(12, y - 6));
            }

            // Label underneath
            g2.setFont(Theme.font(12));
            g2.setColor(Theme.TEXT_SECONDARY);
            FontMetrics fmLbl = g2.getFontMetrics();
            String lbl = item.label;
            int maxLblW = Math.max(30, slotW - 6);
            if (fmLbl.stringWidth(lbl) > maxLblW && lbl.length() > 3) {
                while (lbl.length() > 3 && fmLbl.stringWidth(lbl + "...") > maxLblW) {
                    lbl = lbl.substring(0, lbl.length() - 1);
                }
                lbl = lbl + "...";
            }
            int lblX = leftPad + i * slotW + (slotW - fmLbl.stringWidth(lbl)) / 2;
            g2.drawString(lbl, lblX, topPad + plotH + 20);
        }

        g2.dispose();
    }
}
