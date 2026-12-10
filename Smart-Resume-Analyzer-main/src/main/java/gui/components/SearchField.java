package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Rounded search input with leading search icon and placeholder text.
 */
public class SearchField extends JPanel {

    private final JTextField textField;

    public SearchField(String placeholder) {
        setOpaque(false);
        setLayout(new BorderLayout(8, 0));
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setPreferredSize(new Dimension(260, 34));

        JLabel icon = new JLabel(new VectorIcon(VectorIcon.Type.SEARCH, 15, Theme.TEXT_SECONDARY));

        textField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setFont(Theme.font(12));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, 2, y);
                    g2.dispose();
                }
            }
        };
        textField.setFont(Theme.font(13));
        textField.setForeground(Theme.TEXT_MAIN);
        textField.setCaretColor(Theme.PRIMARY);
        textField.setOpaque(false);
        textField.setBorder(BorderFactory.createEmptyBorder());

        add(icon, BorderLayout.WEST);
        add(textField, BorderLayout.CENTER);
    }

    public JTextField getTextField() {
        return textField;
    }

    public String getText() {
        return textField.getText();
    }

    public void setText(String text) {
        textField.setText(text);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape s = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10);
        g2.setColor(Theme.BG_CARD);
        g2.fill(s);
        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(s);
        g2.dispose();
        super.paintComponent(g);
    }
}
