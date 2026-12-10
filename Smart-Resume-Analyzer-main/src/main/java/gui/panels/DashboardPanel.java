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
import java.util.*;
import java.util.List;

/**
 * Dashboard screen replicating the reference screenshot:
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

    public DashboardPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // 1. Top 4 KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiRow.setOpaque(false);

        totalCandidatesCard = new StatCard("Total candidates", "0", "In database", VectorIcon.Type.USERS);
        activeJobsCard = new StatCard("Active jobs", "0", "Open positions", VectorIcon.Type.JOBS);
        resumesParsedCard = new StatCard("Resumes parsed", "0", "All saved", VectorIcon.Type.REPORTS);
        shortlistedCard = new StatCard("Shortlisted", "0", "Score 70+", VectorIcon.Type.CHECK_CIRCLE);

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
        chartCard.add(Theme.sectionTitle("Average match score by job"), BorderLayout.NORTH);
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
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 16);
        middleRow.add(chartCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        middleRow.add(activityCard, gbc);

        // 3. Bottom Row: Recently Added Candidates Table
        RoundedPanel recentCard = new RoundedPanel(14);
        recentCard.setLayout(new BorderLayout(0, 10));
        recentCard.add(Theme.sectionTitle("Recently added candidates"), BorderLayout.NORTH);

        recentTableModel = new DefaultTableModel(new String[]{"Name", "Experience", "Top skills", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        StyledTable recentTable = new StyledTable(recentTableModel);
        recentTable.getColumnModel().getColumn(2).setCellRenderer(new StyledTable.SkillChipsRenderer(3));
        recentTable.getColumnModel().getColumn(3).setCellRenderer(new StyledTable.StatusBadgeRenderer());
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(130);

        JScrollPane tableScroll = new JScrollPane(recentTable);
        Theme.styleBorderlessScrollPane(tableScroll);
        tableScroll.setPreferredSize(new Dimension(600, 185));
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
        resumesParsedCard.setMetric(
                String.valueOf(parsedCount),
                "All saved"
        );
        shortlistedCard.setMetric(
                String.valueOf(shortlistedIds.size()),
                "Score 70+"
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
            if (shortTitle.length() > 12) {
                shortTitle = shortTitle.substring(0, 12);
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
        JPanel row = new JPanel(new BorderLayout(10, 2));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                showDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(10, 2, 10, 2)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel iconLabel = new JLabel(new VectorIcon(item.icon, 16, Theme.PRIMARY));
        iconLabel.setVerticalAlignment(SwingConstants.TOP);
        iconLabel.setBorder(new EmptyBorder(2, 0, 0, 0));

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

        row.add(iconLabel, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);
        return row;
    }
}
