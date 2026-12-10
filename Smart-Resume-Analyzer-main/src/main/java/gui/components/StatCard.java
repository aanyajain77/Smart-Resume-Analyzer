package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Reusable KPI statistic card matching the 4-card top row in the reference screenshot.
 */
public class StatCard extends RoundedPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public StatCard(String title, String value, String subtitle, VectorIcon.Type iconType) {
        super(14, Theme.BG_CARD, Theme.BORDER);
        setLayout(new BorderLayout(0, 6));
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(13));
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        JLabel iconLabel = new JLabel(new VectorIcon(iconType, 18, Theme.PRIMARY));

        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(iconLabel, BorderLayout.EAST);

        valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.fontBold(26));
        valueLabel.setForeground(Theme.TEXT_MAIN);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(12));
        subtitleLabel.setForeground(Theme.SUCCESS);

        add(topRow, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);
    }

    public void setMetric(String value, String subtitle) {
        valueLabel.setText(value);
        subtitleLabel.setText(subtitle);
    }

    public void setSubtitleColor(Color color) {
        subtitleLabel.setForeground(color);
    }
}
