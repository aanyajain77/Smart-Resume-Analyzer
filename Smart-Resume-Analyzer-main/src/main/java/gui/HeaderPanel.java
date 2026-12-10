package gui;

import gui.components.SearchField;
import gui.components.Theme;
import gui.components.VectorIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.List;

/**
 * Top header inside the main content area: current page title, search bar,
 * notification bell popover, and Admin (AD) profile menu.
 */
public class HeaderPanel extends JPanel {

    private final AppContext context;
    private final JLabel pageTitleLabel;
    private final SearchField globalSearchField;
    private final JButton bellButton;

    public HeaderPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(16, 24, 10, 24));

        pageTitleLabel = new JLabel(AppContext.PAGE_DASHBOARD);
        pageTitleLabel.setFont(Theme.fontBold(21));
        pageTitleLabel.setForeground(Theme.TEXT_MAIN);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightGroup.setOpaque(false);

        globalSearchField = new SearchField("Search candidates or jobs...");
        globalSearchField.setPreferredSize(new Dimension(280, 34));
        globalSearchField.getTextField().addActionListener(e -> triggerGlobalSearch());

        bellButton = new JButton(new VectorIcon(VectorIcon.Type.BELL, 18, Theme.TEXT_SECONDARY)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!context.getRecentActivities(1).isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.PRIMARY);
                    g2.fill(new Ellipse2D.Float(getWidth() - 11, 7, 6, 6));
                    g2.dispose();
                }
            }
        };
        bellButton.setPreferredSize(new Dimension(34, 34));
        bellButton.setContentAreaFilled(false);
        bellButton.setBorderPainted(false);
        bellButton.setFocusPainted(false);
        bellButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bellButton.setToolTipText("Recent Notifications");
        bellButton.addActionListener(e -> showNotificationsMenu());

        JButton avatarBtn = createAvatarButton();

        rightGroup.add(globalSearchField);
        rightGroup.add(bellButton);
        rightGroup.add(avatarBtn);

        add(pageTitleLabel, BorderLayout.WEST);
        add(rightGroup, BorderLayout.EAST);
    }

    public void setPageTitle(String title) {
        pageTitleLabel.setText(title);
    }

    private void triggerGlobalSearch() {
        String q = globalSearchField.getText().trim();
        if (q.isEmpty() || context.getNavigationHandler() == null) {
            return;
        }
        boolean hasCandMatches = !context.getCandidateManager().searchByName(q).isEmpty()
                || context.getCandidateManager().searchByEmail(q) != null;
        boolean hasJobMatches = !context.getJobManager().searchByTitle(q).isEmpty();

        if (!hasCandMatches && hasJobMatches) {
            context.getNavigationHandler().openJobsWithSearch(q);
        } else {
            context.getNavigationHandler().openCandidatesWithSearch(q);
        }
    }

    private void showNotificationsMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Theme.BG_CARD);
        menu.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));

        JMenuItem header = new JMenuItem("Recent Activity");
        header.setFont(Theme.fontBold(12));
        header.setEnabled(false);
        menu.add(header);
        menu.addSeparator();

        List<AppContext.ActivityItem> items = context.getRecentActivities(6);
        for (AppContext.ActivityItem item : items) {
            JMenuItem mi = new JMenuItem(item.title + "  (" + item.timeLabel + ")",
                    new VectorIcon(item.icon, 14, Theme.PRIMARY));
            mi.setFont(Theme.font(12));
            mi.setBackground(Theme.BG_CARD);
            mi.setForeground(Theme.TEXT_MAIN);
            menu.add(mi);
        }
        menu.show(bellButton, -200, bellButton.getHeight() + 4);
    }

    private JButton createAvatarButton() {
        JButton btn = new JButton("AD") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.LAVENDER);
                g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.fontBold(12));
        btn.setForeground(Theme.PRIMARY);
        btn.setPreferredSize(new Dimension(34, 34));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Admin Menu");

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                JPopupMenu menu = new JPopupMenu();
                menu.setBackground(Theme.BG_CARD);
                menu.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));

                JMenuItem roleItem = new JMenuItem("Admin (Recruiter Workspace)");
                roleItem.setFont(Theme.fontBold(12));
                roleItem.setEnabled(false);
                menu.add(roleItem);
                menu.addSeparator();

                JMenuItem refreshItem = new JMenuItem("Refresh All Data");
                refreshItem.setFont(Theme.font(12));
                refreshItem.addActionListener(ev -> {
                    context.refreshAll();
                    context.recordActivity(VectorIcon.Type.DASHBOARD, "Workspace refreshed from storage");
                });
                menu.add(refreshItem);

                JMenuItem uploadItem = new JMenuItem("Bulk Resume Processing");
                uploadItem.setFont(Theme.font(12));
                uploadItem.addActionListener(ev -> {
                    if (context.getNavigationHandler() != null) {
                        context.getNavigationHandler().openBulkProcessing();
                    }
                });
                menu.add(uploadItem);

                JMenuItem reportsItem = new JMenuItem("CSV Import & Export");
                reportsItem.setFont(Theme.font(12));
                reportsItem.addActionListener(ev -> {
                    if (context.getNavigationHandler() != null) {
                        context.getNavigationHandler().openCsvManagement();
                    }
                });
                menu.add(reportsItem);

                JMenuItem settingsItem = new JMenuItem("Settings");
                settingsItem.setFont(Theme.font(12));
                settingsItem.addActionListener(ev -> {
                    if (context.getNavigationHandler() != null) {
                        context.getNavigationHandler().openPage(AppContext.PAGE_SETTINGS);
                    }
                });
                menu.add(settingsItem);

                menu.addSeparator();
                JMenuItem exitItem = new JMenuItem("Exit SmartHire");
                exitItem.setFont(Theme.font(12));
                exitItem.setForeground(Theme.ERROR);
                exitItem.addActionListener(ev -> {
                    Window w = SwingUtilities.getWindowAncestor(HeaderPanel.this);
                    if (w != null) w.dispose();
                    System.exit(0);
                });
                menu.add(exitItem);

                menu.show(btn, -150, btn.getHeight() + 6);
            }
        });
        return btn;
    }
}
