package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Rounded white card panel with subtle ambient elevation shadow and crisp 1px border.
 */
public class RoundedPanel extends JPanel {

    private final int radius;
    private Color cardColor;
    private Color borderColor;
    private boolean shadowEnabled = true;

    public RoundedPanel() {
        this(14, Theme.BG_CARD, Theme.BORDER);
    }

    public RoundedPanel(int radius) {
        this(radius, Theme.BG_CARD, Theme.BORDER);
    }

    public RoundedPanel(int radius, Color cardColor, Color borderColor) {
        this.radius = radius;
        this.cardColor = cardColor;
        this.borderColor = borderColor;
        setOpaque(false);
        setBorder(new EmptyBorder(16, 18, 16, 18));
    }

    public void setCardColor(Color cardColor) {
        this.cardColor = cardColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setShadowEnabled(boolean shadowEnabled) {
        this.shadowEnabled = shadowEnabled;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (shadowEnabled) {
            g2.setColor(new Color(15, 23, 42, 10));
            g2.fill(new RoundRectangle2D.Float(1f, 2.5f, w - 2f, h - 2.5f, radius + 1, radius + 1));
        }

        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 3f, radius, radius);
        g2.setColor(cardColor);
        g2.fill(shape);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
