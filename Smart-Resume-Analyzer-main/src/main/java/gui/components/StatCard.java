package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable KPI statistic card with a soft tinted icon badge and hover highlight.
 */
public class StatCard extends RoundedPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public StatCard(String title, String value, String subtitle, VectorIcon.Type iconType) {
        this(title, value, subtitle, iconType, Theme.PRIMARY, Theme.LAVENDER);
    }

    public StatCard(String title, String value, String subtitle, VectorIcon.Type iconType,
                    Color iconFg, Color iconBg) {
        super(14, Theme.BG_CARD, Theme.BORDER);
        setLayout(new BorderLayout(0, 6));
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(13));
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        JLabel iconBadge = new JLabel(new VectorIcon(iconType, 17, iconFg)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBadge.setPreferredSize(new Dimension(32, 32));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);
        iconBadge.setVerticalAlignment(SwingConstants.CENTER);

        topRow.add(titleLabel, BorderLayout.CENTER);
        topRow.add(iconBadge, BorderLayout.EAST);

        valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.fontBold(27));
        valueLabel.setForeground(Theme.TEXT_MAIN);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(12));
        subtitleLabel.setForeground(Theme.SUCCESS);

        add(topRow, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorderColor(Theme.BORDER_FOCUS);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorderColor(Theme.BORDER);
            }
        });
    }

    public void setMetric(String value, String subtitle) {
        valueLabel.setText(value);
        subtitleLabel.setText(subtitle);
    }

    public void setSubtitleColor(Color color) {
        subtitleLabel.setForeground(color);
    }
}
