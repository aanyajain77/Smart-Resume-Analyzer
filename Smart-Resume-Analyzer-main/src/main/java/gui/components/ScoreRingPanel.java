package gui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

/**
 * Circular Java2D progress ring displaying the candidate's overall weighted match percentage.
 */
public class ScoreRingPanel extends JPanel {

    private double score = 0.0;
    private boolean hasResult = false;

    public ScoreRingPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(96, 96));
        setMinimumSize(new Dimension(96, 96));
    }

    public void setScore(double score) {
        this.score = Math.max(0.0, Math.min(100.0, score));
        this.hasResult = true;
        repaint();
    }

    public void clearScore() {
        this.score = 0.0;
        this.hasResult = false;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 14;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        float strokeW = 9f;

        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.LAVENDER);
        g2.draw(new Arc2D.Float(x, y, size, size, 0, 360, Arc2D.OPEN));

        Color activeColor = Theme.PRIMARY;
        if (hasResult) {
            if (score >= 70.0) activeColor = Theme.SUCCESS;
            else if (score >= 50.0) activeColor = Theme.WARNING;
            else activeColor = Theme.ERROR;

            g2.setColor(activeColor);
            double extent = -(score / 100.0) * 360.0;
            g2.draw(new Arc2D.Double(x, y, size, size, 90, extent, Arc2D.OPEN));
        }

        String text = hasResult ? String.format("%.0f%%", score) : "--%";
        g2.setFont(Theme.fontBold(22));
        g2.setColor(hasResult ? activeColor : Theme.TEXT_SECONDARY);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(text)) / 2;
        int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - 3;
        g2.drawString(text, tx, ty);

        g2.setFont(Theme.font(10));
        g2.setColor(Theme.TEXT_SECONDARY);
        String sub = "MATCH";
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(sub, (getWidth() - fmSub.stringWidth(sub)) / 2, ty + 14);

        g2.dispose();
    }
}
