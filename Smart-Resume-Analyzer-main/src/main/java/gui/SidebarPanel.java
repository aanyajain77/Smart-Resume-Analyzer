package gui;

import gui.components.Theme;
import gui.components.VectorIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Left navigation sidebar matching the SmartHire reference screenshot.
 */
public class SidebarPanel extends JPanel {

    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private String activeKey = AppContext.PAGE_DASHBOARD;

    public SidebarPanel(Consumer<String> onSelect) {
        setPreferredSize(new Dimension(216, 700));
        setBackground(Theme.BG_CARD);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Logo header at top-left
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(20, 18, 22, 16));

        JLabel logoIcon = new JLabel(new VectorIcon(VectorIcon.Type.LOGO, 28, Theme.PRIMARY));
        JLabel logoText = new JLabel("SmartHire");
        logoText.setFont(Theme.fontBold(18));
        logoText.setForeground(Theme.TEXT_MAIN);
        logoPanel.add(logoIcon);
        logoPanel.add(logoText);

        // Navigation items stack
        JPanel itemsPanel = new JPanel();
        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(new EmptyBorder(0, 12, 16, 12));

        addNavItem(itemsPanel, AppContext.PAGE_DASHBOARD, "Dashboard", VectorIcon.Type.DASHBOARD, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_CANDIDATES, "Candidates", VectorIcon.Type.USERS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_JOBS, "Job Listings", VectorIcon.Type.JOBS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_UPLOAD, "Resume Upload", VectorIcon.Type.UPLOAD, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_ANALYSIS, "Resume Analysis", VectorIcon.Type.ANALYSIS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_RECOMMENDATIONS, "Recommendations", VectorIcon.Type.RECOMMENDATIONS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_RANKING, "Candidate Ranking", VectorIcon.Type.RANKING, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_REPORTS, "Reports", VectorIcon.Type.REPORTS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_SETTINGS, "Settings", VectorIcon.Type.SETTINGS, onSelect);

        add(logoPanel, BorderLayout.NORTH);
        add(itemsPanel, BorderLayout.CENTER);
        setActive(AppContext.PAGE_DASHBOARD);
    }

    private void addNavItem(JPanel container, String key, String label, VectorIcon.Type iconType, Consumer<String> onSelect) {
        NavItem item = new NavItem(key, label, iconType, () -> {
            setActive(key);
            onSelect.accept(key);
        });
        navItems.put(key, item);
        container.add(item);
        container.add(Box.createVerticalStrut(4));
    }

    public void setActive(String key) {
        this.activeKey = key;
        navItems.forEach((k, item) -> item.setSelected(k.equals(activeKey)));
    }

    private static class NavItem extends JPanel {
        private final JLabel iconLabel;
        private final JLabel textLabel;
        private final VectorIcon.Type iconType;
        private boolean selected = false;
        private boolean hovered = false;

        NavItem(String key, String label, VectorIcon.Type iconType, Runnable onClick) {
            this.iconType = iconType;
            setOpaque(false);
            setLayout(new BorderLayout(11, 0));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(190, 40));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            iconLabel = new JLabel(new VectorIcon(iconType, 17, Theme.TEXT_SECONDARY));
            textLabel = new JLabel(label);
            textLabel.setFont(Theme.font(13));
            textLabel.setForeground(Theme.TEXT_SECONDARY);

            add(iconLabel, BorderLayout.WEST);
            add(textLabel, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }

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

        void setSelected(boolean selected) {
            this.selected = selected;
            iconLabel.setIcon(new VectorIcon(iconType, 17, selected ? Theme.PRIMARY : Theme.TEXT_SECONDARY));
            textLabel.setFont(selected ? Theme.fontBold(13) : Theme.font(13));
            textLabel.setForeground(selected ? Theme.TEXT_MAIN : Theme.TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (selected || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(selected ? Theme.LAVENDER : Theme.BG_MAIN);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
