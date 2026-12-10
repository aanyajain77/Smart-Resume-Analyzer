package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable rounded button with Primary, Secondary, Lavender, and Danger variants.
 */
public class StyledButton extends JButton {

    public enum Variant {
        PRIMARY,
        SECONDARY,
        LAVENDER,
        DANGER
    }

    private Variant variant;
    private boolean hovered = false;

    public StyledButton(String text, Variant variant) {
        this(text, variant, null);
    }

    public StyledButton(String text, Variant variant, Icon icon) {
        super(text, icon);
        this.variant = variant;
        setFont(Theme.fontBold(12));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(8, 14, 8, 14));
        setIconTextGap(7);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setVariant(Variant variant) {
        this.variant = variant;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Shape bgShape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 8, 8);

        Color fill;
        Color fg;
        Color border = null;

        switch (variant) {
            case PRIMARY -> {
                fill = !isEnabled() ? Theme.BORDER : (hovered ? Theme.PRIMARY_HOVER : Theme.PRIMARY);
                fg = Color.WHITE;
            }
            case LAVENDER -> {
                fill = hovered ? Theme.BAR_MUTED : Theme.LAVENDER;
                fg = Theme.PRIMARY;
            }
            case DANGER -> {
                fill = !isEnabled() ? Theme.BORDER : (hovered ? Theme.ERROR.darker() : Theme.ERROR);
                fg = Color.WHITE;
            }
            default -> {
                fill = hovered ? Theme.BG_MAIN : Theme.BG_CARD;
                fg = Theme.TEXT_MAIN;
                border = Theme.BORDER;
            }
        }

        g2.setColor(fill);
        g2.fill(bgShape);

        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(bgShape);
        }

        setForeground(fg);
        g2.dispose();
        super.paintComponent(g);
    }
}
