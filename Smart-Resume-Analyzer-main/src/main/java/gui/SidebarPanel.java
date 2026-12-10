package gui;

import database.DatabaseManager;
import gui.components.RoundedPanel;
import gui.components.Theme;
import gui.components.VectorIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Left navigation sidebar with SmartHire branding, active indicator pill, and workspace status card.
 */
public class SidebarPanel extends JPanel {

    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private String activeKey = AppContext.PAGE_DASHBOARD;

    public SidebarPanel(Consumer<String> onSelect) {
        setPreferredSize(new Dimension(224, 700));
        setBackground(Theme.BG_CARD);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Logo header at top-left
        JPanel logoPanel = new JPanel(new BorderLayout(10, 0));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(20, 18, 22, 16));

        JLabel logoIcon = new JLabel(new VectorIcon(VectorIcon.Type.LOGO, 30, Theme.PRIMARY));

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 1));
        brandText.setOpaque(false);
        JLabel logoText = new JLabel("SmartHire");
        logoText.setFont(Theme.fontBold(18));
        logoText.setForeground(Theme.TEXT_MAIN);
        JLabel subText = new JLabel("Talent Intelligence");
        subText.setFont(Theme.font(11));
        subText.setForeground(Theme.TEXT_SECONDARY);
        brandText.add(logoText);
        brandText.add(subText);

        logoPanel.add(logoIcon, BorderLayout.WEST);
        logoPanel.add(brandText, BorderLayout.CENTER);

        // Navigation items stack
        JPanel itemsPanel = new JPanel();
        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(new EmptyBorder(0, 12, 12, 12));

        addNavItem(itemsPanel, AppContext.PAGE_DASHBOARD, "Dashboard", VectorIcon.Type.DASHBOARD, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_CANDIDATES, "Candidates", VectorIcon.Type.USERS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_JOBS, "Job Listings", VectorIcon.Type.JOBS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_UPLOAD, "Resume Upload", VectorIcon.Type.UPLOAD, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_ANALYSIS, "Resume Analysis", VectorIcon.Type.ANALYSIS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_RECOMMENDATIONS, "Recommendations", VectorIcon.Type.RECOMMENDATIONS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_RANKING, "Candidate Ranking", VectorIcon.Type.RANKING, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_REPORTS, "Reports", VectorIcon.Type.REPORTS, onSelect);
        addNavItem(itemsPanel, AppContext.PAGE_SETTINGS, "Settings", VectorIcon.Type.SETTINGS, onSelect);

        // Bottom workspace status card
        JPanel footerWrap = new JPanel(new BorderLayout());
        footerWrap.setOpaque(false);
        footerWrap.setBorder(new EmptyBorder(8, 12, 16, 12));

        RoundedPanel statusCard = new RoundedPanel(12, Theme.BG_MAIN, Theme.BORDER);
        statusCard.setShadowEnabled(false);
        statusCard.setLayout(new BorderLayout(8, 3));
        statusCard.setBorder(new EmptyBorder(10, 12, 10, 12));

        boolean sqlite = DatabaseManager.isSqliteDriverLoaded();
        JPanel statusTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        statusTop.setOpaque(false);
        JComponent dot = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SUCCESS);
                g2.fill(new Ellipse2D.Float(0, 2, 7, 7));
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(8, 11));
        JLabel dbLabel = new JLabel(sqlite ? "SQLite Connected" : "Local File Store");
        dbLabel.setFont(Theme.fontBold(11));
        dbLabel.setForeground(Theme.TEXT_MAIN);
        statusTop.add(dot);
        statusTop.add(dbLabel);

        JLabel metaLabel = new JLabel("Java 17 • 25CSE0202");
        metaLabel.setFont(Theme.font(10));
        metaLabel.setForeground(Theme.TEXT_SECONDARY);
        metaLabel.setBorder(new EmptyBorder(0, 2, 0, 0));

        statusCard.add(statusTop, BorderLayout.NORTH);
        statusCard.add(metaLabel, BorderLayout.SOUTH);
        footerWrap.add(statusCard, BorderLayout.CENTER);

        add(logoPanel, BorderLayout.NORTH);
        add(itemsPanel, BorderLayout.CENTER);
        add(footerWrap, BorderLayout.SOUTH);
        setActive(AppContext.PAGE_DASHBOARD);
    }

    private void addNavItem(JPanel container, String key, String label, VectorIcon.Type iconType, Consumer<String> onSelect) {
        NavItem item = new NavItem(label, iconType, () -> {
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

        NavItem(String label, VectorIcon.Type iconType, Runnable onClick) {
            this.iconType = iconType;
            setOpaque(false);
            setLayout(new BorderLayout(11, 0));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(196, 40));
            setBorder(new EmptyBorder(8, 14, 8, 12));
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
            textLabel.setForeground(selected ? Theme.PRIMARY : Theme.TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (selected || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(selected ? Theme.LAVENDER : Theme.BG_MAIN);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                if (selected) {
                    g2.setColor(Theme.PRIMARY);
                    g2.fill(new RoundRectangle2D.Float(0, 8, 3.5f, getHeight() - 16, 3, 3));
                }
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
