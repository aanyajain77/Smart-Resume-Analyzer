package gui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Weighted horizontal progress bar indicator for Resume Analysis breakdown.
 */
public class ScoreBarPanel extends JPanel {

    private final JLabel titleLabel;
    private final JLabel scoreLabel;
    private double value;
    private double maxValue;
    private Color fillColor = Theme.PRIMARY;

    public ScoreBarPanel(String title, double maxValue) {
        this.maxValue = maxValue;
        setOpaque(false);
        setLayout(new BorderLayout(0, 6));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.fontBold(13));
        titleLabel.setForeground(Theme.TEXT_MAIN);

        scoreLabel = new JLabel(String.format("0.0 / %.1f pts (0%%)", maxValue));
        scoreLabel.setFont(Theme.font(12));
        scoreLabel.setForeground(Theme.TEXT_SECONDARY);

        top.add(titleLabel, BorderLayout.WEST);
        top.add(scoreLabel, BorderLayout.EAST);

        JComponent bar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Theme.LAVENDER);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));

                double ratio = maxValue > 0 ? Math.max(0.0, Math.min(1.0, value / maxValue)) : 0.0;
                int fillW = (int) Math.round(w * ratio);
                if (fillW > 0) {
                    g2.setColor(fillColor);
                    g2.fill(new RoundRectangle2D.Float(0, 0, Math.max(fillW, h), h, h, h));
                }
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(200, 10));

        add(top, BorderLayout.NORTH);
        add(bar, BorderLayout.CENTER);
    }

    public void setScore(double value, double maxValue) {
        this.value = value;
        this.maxValue = maxValue;
        double pct = maxValue > 0 ? (value / maxValue) * 100.0 : 0.0;
        if (pct >= 75.0) {
            fillColor = Theme.SUCCESS;
        } else if (pct >= 50.0) {
            fillColor = Theme.PRIMARY;
        } else if (pct >= 30.0) {
            fillColor = Theme.WARNING;
        } else {
            fillColor = Theme.ERROR;
        }
        scoreLabel.setText(String.format("%.1f / %.1f pts (%.0f%%)", value, maxValue, pct));
        repaint();
    }
}
