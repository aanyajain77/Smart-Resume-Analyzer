package gui.panels;

import database.DatabaseManager;
import gui.AppContext;
import gui.components.*;
import model.Candidate;
import model.Job;
import model.MatchResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/**
 * Dashboard screen:
 * 4 KPI StatCards, Average match score by job bar chart, Recent activity feed,
 * and Recently added candidates table.
 */
public class DashboardPanel extends JPanel {

    private final AppContext context;

    private final StatCard totalCandidatesCard;
    private final StatCard activeJobsCard;
    private final StatCard resumesParsedCard;
    private final StatCard shortlistedCard;
    private final BarChartPanel barChartPanel;
    private final JPanel activityListPanel;
    private final DefaultTableModel recentTableModel;
    private final StyledTable recentTable;

    public DashboardPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // 1. Top 4 KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiRow.setOpaque(false);

        totalCandidatesCard = new StatCard("Total candidates", "0", "In database",
                VectorIcon.Type.USERS, Theme.PRIMARY, Theme.LAVENDER);
        activeJobsCard = new StatCard("Active jobs", "0", "Open positions",
                VectorIcon.Type.JOBS, Theme.INFO, Theme.INFO_BG);
        resumesParsedCard = new StatCard("Resumes parsed", "0", "All saved",
                VectorIcon.Type.REPORTS, Theme.WARNING, Theme.WARNING_BG);
        shortlistedCard = new StatCard("Shortlisted", "0", "Score 70+",
                VectorIcon.Type.CHECK_CIRCLE, Theme.SUCCESS, Theme.SUCCESS_BG);

        kpiRow.add(totalCandidatesCard);
        kpiRow.add(activeJobsCard);
        kpiRow.add(resumesParsedCard);
        kpiRow.add(shortlistedCard);

        // 2. Middle Row: Chart (~62%) + Recent Activity (~38%)
        JPanel middleRow = new JPanel(new GridBagLayout());
        middleRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        RoundedPanel chartCard = new RoundedPanel(14);
        chartCard.setLayout(new BorderLayout(0, 10));
        JPanel chartHeader = new JPanel(new BorderLayout());
        chartHeader.setOpaque(false);
        chartHeader.add(Theme.sectionTitle("Average match score by job"), BorderLayout.WEST);
        chartHeader.add(createNavLink("Open rankings ->", () -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openPage(AppContext.PAGE_RANKING);
            }
        }), BorderLayout.EAST);
        chartCard.add(chartHeader, BorderLayout.NORTH);
        barChartPanel = new BarChartPanel();
        chartCard.add(barChartPanel, BorderLayout.CENTER);

        RoundedPanel activityCard = new RoundedPanel(14);
        activityCard.setLayout(new BorderLayout(0, 10));
        activityCard.add(Theme.sectionTitle("Recent activity"), BorderLayout.NORTH);
        activityListPanel = new JPanel();
        activityListPanel.setOpaque(false);
        activityListPanel.setLayout(new BoxLayout(activityListPanel, BoxLayout.Y_AXIS));
        activityCard.add(activityListPanel, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 0, 0, 16);
        middleRow.add(chartCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 0);
        middleRow.add(activityCard, gbc);

        // 3. Bottom Row: Recently Added Candidates Table
        RoundedPanel recentCard = new RoundedPanel(14);
        recentCard.setLayout(new BorderLayout(0, 10));
        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        recentHeader.add(Theme.sectionTitle("Recently added candidates"), BorderLayout.WEST);
        recentHeader.add(createNavLink("View all ->", () -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openPage(AppContext.PAGE_CANDIDATES);
            }
        }), BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        recentTableModel = new DefaultTableModel(new String[]{"Name", "Experience", "Top skills", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTable = new StyledTable(recentTableModel);
        recentTable.getColumnModel().getColumn(2).setCellRenderer(new StyledTable.SkillChipsRenderer(3));
        recentTable.getColumnModel().getColumn(3).setCellRenderer(new StyledTable.StatusBadgeRenderer());
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(320);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        recentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && recentTable.getSelectedRow() >= 0) {
                    String name = String.valueOf(recentTableModel.getValueAt(recentTable.getSelectedRow(), 0));
                    if (context.getNavigationHandler() != null) {
                        context.getNavigationHandler().openCandidatesWithSearch(name);
                    }
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(recentTable);
        Theme.styleBorderlessScrollPane(tableScroll);
        tableScroll.setPreferredSize(new Dimension(600, 224));
        recentCard.add(tableScroll, BorderLayout.CENTER);

        // Vertical stack
        JPanel mainStack = new JPanel(new BorderLayout(0, 16));
        mainStack.setOpaque(false);
        mainStack.add(kpiRow, BorderLayout.NORTH);
        mainStack.add(middleRow, BorderLayout.CENTER);
        mainStack.add(recentCard, BorderLayout.SOUTH);

        add(mainStack, BorderLayout.CENTER);

        context.addDataChangeListener(this::refresh);
        refresh();
    }

    private JLabel createNavLink(String text, Runnable onClick) {
        JLabel link = new JLabel(text);
        link.setFont(Theme.fontBold(12));
        link.setForeground(Theme.PRIMARY);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                link.setForeground(Theme.PRIMARY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setForeground(Theme.PRIMARY);
            }
        });
        return link;
    }

    public void refresh() {
        List<Candidate> candidates = context.getCandidateManager().getCandidatesSortedById();
        List<Job> jobs = context.getJobManager().getAllJobs();
        List<MatchResult> savedMatches = DatabaseManager.getAllMatchResults();

        long parsedCount = candidates.stream()
                .filter(c -> c.getResumePath() != null && !c.getResumePath().trim().isEmpty())
                .count();

        Set<Integer> shortlistedIds = new HashSet<>();
        for (Candidate c : candidates) {
            if ("Shortlisted".equalsIgnoreCase(c.getStatus())) {
                shortlistedIds.add(c.getCandidateId());
            }
        }
        for (MatchResult mr : savedMatches) {
            if (mr.getCandidate() != null && mr.getFinalScore() >= 70.0) {
                shortlistedIds.add(mr.getCandidate().getCandidateId());
            }
        }

        totalCandidatesCard.setMetric(
                String.valueOf(candidates.size()),
                candidates.isEmpty() ? "No candidates yet" : candidates.size() + " profiles saved"
        );
        activeJobsCard.setMetric(
                String.valueOf(jobs.size()),
                jobs.isEmpty() ? "Add a job role" : jobs.size() + " open roles"
        );
        activeJobsCard.setSubtitleColor(Theme.INFO);
        resumesParsedCard.setMetric(
                String.valueOf(parsedCount),
                parsedCount + " linked resumes"
        );
        resumesParsedCard.setSubtitleColor(Theme.TEXT_SECONDARY);
        shortlistedCard.setMetric(
                String.valueOf(shortlistedIds.size()),
                "Score 70+ or shortlisted"
        );

        // Build Average match score by job chart using real candidate & job data
        List<BarChartPanel.BarItem> chartItems = new ArrayList<>();
        for (Job job : jobs) {
            double avg = 0.0;
            if (!candidates.isEmpty()) {
                double sum = 0.0;
                for (Candidate c : candidates) {
                    sum += context.getMatchingService().evaluateWithoutPersisting(c, job).getFinalScore();
                }
                avg = sum / candidates.size();
            }
            String shortTitle = job.getJobTitle();
            if (shortTitle.length() > 14) {
                shortTitle = shortTitle.substring(0, 14);
            }
            chartItems.add(new BarChartPanel.BarItem(
                    shortTitle,
                    job.getJobTitle() + " (" + job.getCompanyName() + ")",
                    avg
            ));
        }
        barChartPanel.setData(chartItems);

        // Recent Activity list
        activityListPanel.removeAll();
        List<AppContext.ActivityItem> activities = context.getRecentActivities(4);
        for (int i = 0; i < activities.size(); i++) {
            AppContext.ActivityItem item = activities.get(i);
            activityListPanel.add(createActivityRow(item, i < activities.size() - 1));
        }
        activityListPanel.revalidate();
        activityListPanel.repaint();

        // Recently added candidates (most recent first)
        recentTableModel.setRowCount(0);
        List<Candidate> reversed = new ArrayList<>(candidates);
        Collections.reverse(reversed);
        int limit = Math.min(5, reversed.size());
        for (int i = 0; i < limit; i++) {
            Candidate c = reversed.get(i);
            recentTableModel.addRow(new Object[]{
                    c.getName(),
                    String.format("%.1f yrs", c.getExperienceYears()),
                    c.getSkillsCommaSeparated(),
                    c.getStatus()
            });
        }
    }

    private JPanel createActivityRow(AppContext.ActivityItem item, boolean showDivider) {
        JPanel row = new JPanel(new BorderLayout(12, 2));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                showDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(9, 2, 9, 2)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel iconBadge = new JLabel(new VectorIcon(item.icon, 14, Theme.PRIMARY)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.LAVENDER);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 9, 9));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBadge.setPreferredSize(new Dimension(30, 30));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);
        iconBadge.setVerticalAlignment(SwingConstants.CENTER);

        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        iconWrap.setOpaque(false);
        iconWrap.add(iconBadge);

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 2));
        textCol.setOpaque(false);

        JLabel title = new JLabel(item.title);
        title.setFont(Theme.fontBold(12));
        title.setForeground(Theme.TEXT_MAIN);

        JLabel time = new JLabel(item.timeLabel);
        time.setFont(Theme.font(11));
        time.setForeground(Theme.TEXT_SECONDARY);

        textCol.add(title);
        textCol.add(time);

        row.add(iconWrap, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);
        return row;
    }
}
