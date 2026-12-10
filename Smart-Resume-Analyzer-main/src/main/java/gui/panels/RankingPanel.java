package gui.panels;

import gui.AppContext;
import gui.components.*;
import model.Candidate;
import model.Job;
import model.MatchResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.TreeMap;

/**
 * Candidate Ranking screen supporting all 5 RankingService / Matrix modes:
 * Standard Leaderboard, Stream API Filter, Top-N PriorityQueue, TreeMap Score Grouping,
 * and Candidate x Job double[][] Matrix.
 */
public class RankingPanel extends JPanel {

    private final AppContext context;
    private final JComboBox<AnalysisPanel.JobItem> jobCombo;
    private final JComboBox<String> modeCombo;

    private final JPanel filterBar;
    private final JTextField minScoreField;
    private final JTextField minExpField;
    private final JTextField reqSkillField;
    private final JTextField reqEduField;
    private final JSpinner topNSpinner;

    private final DefaultTableModel tableModel;
    private final StyledTable table;
    private final JLabel summaryLabel;

    public RankingPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // Top Controls Card
        RoundedPanel topCard = new RoundedPanel(14);
        topCard.setLayout(new BorderLayout(0, 10));

        JPanel primaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        primaryRow.setOpaque(false);

        jobCombo = new JComboBox<>();
        jobCombo.setPreferredSize(new Dimension(240, 34));
        Theme.styleCombo(jobCombo);

        modeCombo = new JComboBox<>(new String[]{
                "Standard Leaderboard (All)",
                "Filter Candidates (Stream API)",
                "Top N Candidates (PriorityQueue)",
                "Group by Score (TreeMap)",
                "Candidate x Job Matrix (double[][])"
        });
        modeCombo.setPreferredSize(new Dimension(240, 34));
        Theme.styleCombo(modeCombo);

        StyledButton rankBtn = new StyledButton("Rank Candidates", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.RANKING, 14, Color.WHITE));
        StyledButton analyzeSelectedBtn = new StyledButton("View Individual Analysis", StyledButton.Variant.LAVENDER);

        rankBtn.addActionListener(e -> executeRanking());
        analyzeSelectedBtn.addActionListener(e -> openSelectedInAnalysis());

        primaryRow.add(Theme.fieldLabel("Job:"));
        primaryRow.add(jobCombo);
        primaryRow.add(Theme.fieldLabel("Mode:"));
        primaryRow.add(modeCombo);
        primaryRow.add(rankBtn);
        primaryRow.add(analyzeSelectedBtn);

        // Secondary filter row (shown for Filter / Top N modes)
        filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        minScoreField = new JTextField("50.0", 5);
        minExpField = new JTextField("0.0", 5);
        reqSkillField = new JTextField("", 10);
        reqEduField = new JTextField("", 10);
        topNSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 100, 1));

        Theme.styleInput(minScoreField);
        Theme.styleInput(minExpField);
        Theme.styleInput(reqSkillField);
        Theme.styleInput(reqEduField);
        topNSpinner.setPreferredSize(new Dimension(65, 30));

        filterBar.add(Theme.mutedLabel("Min Score %:"));
        filterBar.add(minScoreField);
        filterBar.add(Theme.mutedLabel("Min Exp (yrs):"));
        filterBar.add(minExpField);
        filterBar.add(Theme.mutedLabel("Skill:"));
        filterBar.add(reqSkillField);
        filterBar.add(Theme.mutedLabel("Education:"));
        filterBar.add(reqEduField);
        filterBar.add(Theme.mutedLabel("Top N:"));
        filterBar.add(topNSpinner);
        filterBar.setVisible(false);

        modeCombo.addActionListener(e -> {
            int idx = modeCombo.getSelectedIndex();
            filterBar.setVisible(idx == 1 || idx == 2);
            topCard.revalidate();
        });

        topCard.add(primaryRow, BorderLayout.NORTH);
        topCard.add(filterBar, BorderLayout.SOUTH);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(14);
        tableCard.setLayout(new BorderLayout(0, 8));

        summaryLabel = Theme.mutedLabel("Select a job and click 'Rank Candidates' to view rankings.");
        tableModel = new DefaultTableModel(new String[]{"Rank", "ID", "Candidate Name", "Experience", "Education", "Score %", "Tier"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new StyledTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        Theme.styleBorderlessScrollPane(scroll);

        tableCard.add(summaryLabel, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(topCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        context.addDataChangeListener(this::reloadJobs);
        reloadJobs();
        if (jobCombo.getItemCount() > 0 && !context.getCandidateManager().getAllCandidates().isEmpty()) {
            executeRanking();
        }
    }

    private void reloadJobs() {
        AnalysisPanel.JobItem prev = (AnalysisPanel.JobItem) jobCombo.getSelectedItem();
        jobCombo.removeAllItems();
        for (Job j : context.getJobManager().getAllJobs()) {
            jobCombo.addItem(new AnalysisPanel.JobItem(j));
        }
        if (prev != null) {
            for (int i = 0; i < jobCombo.getItemCount(); i++) {
                if (jobCombo.getItemAt(i).job.getJobId() == prev.job.getJobId()) {
                    jobCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void executeRanking() {
        int mode = modeCombo.getSelectedIndex();
        AnalysisPanel.JobItem ji = (AnalysisPanel.JobItem) jobCombo.getSelectedItem();
        if (mode != 4 && ji == null) {
            Theme.showInfo(this, "No Job Selected", "Please create or select a job first.");
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<MatchResult> results;
            TreeMap<Double, List<Candidate>> grouped;
            List<Candidate> allCands;
            List<Job> allJobs;
            double[][] matrix;
            double avgScore = 0.0;
            Exception error;

            @Override
            protected Void doInBackground() {
                try {
                    if (mode == 0) {
                        results = context.getRankingService().rankCandidatesForJob(ji.job);
                        avgScore = context.getRankingService().calculateAverageScore(ji.job);
                    } else if (mode == 1) {
                        double minScore = Double.parseDouble(minScoreField.getText().trim());
                        double minExp = Double.parseDouble(minExpField.getText().trim());
                        results = context.getRankingService().filterCandidates(
                                ji.job, minScore, minExp, reqSkillField.getText().trim(), reqEduField.getText().trim());
                        avgScore = results.stream().mapToDouble(MatchResult::getFinalScore).average().orElse(0.0);
                    } else if (mode == 2) {
                        int n = (int) topNSpinner.getValue();
                        results = context.getRankingService().getTopNCandidates(ji.job, n);
                        avgScore = results.stream().mapToDouble(MatchResult::getFinalScore).average().orElse(0.0);
                    } else if (mode == 3) {
                        grouped = context.getRankingService().groupCandidatesByScore(ji.job);
                    } else if (mode == 4) {
                        allCands = context.getCandidateManager().getAllCandidates();
                        allJobs = context.getJobManager().getAllJobs();
                        matrix = context.getMatchingService().calculateMatchingMatrix(allCands, allJobs);
                    }
                } catch (Exception ex) {
                    error = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    Theme.showError(RankingPanel.this, "Ranking Error", error.getMessage());
                    return;
                }
                if (mode <= 2) {
                    renderLeaderboard(ji.job, results, avgScore);
                } else if (mode == 3) {
                    renderGrouped(ji.job, grouped);
                } else {
                    renderMatrix(allCands, allJobs, matrix);
                }
            }
        };
        worker.execute();
    }

    private void renderLeaderboard(Job job, List<MatchResult> list, double avgScore) {
        tableModel.setDataVector(new Object[0][0],
                new String[]{"Rank", "ID", "Candidate Name", "Experience", "Education", "Score %", "Tier"});
        int rank = 1;
        for (MatchResult mr : list) {
            Candidate c = mr.getCandidate();
            tableModel.addRow(new Object[]{
                    "#" + (rank++),
                    c.getCandidateId(),
                    c.getName(),
                    String.format("%.1f yrs", c.getExperienceYears()),
                    c.getEducation(),
                    String.format("%.2f%%", mr.getFinalScore()),
                    mr.getMatchTier()
            });
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(0).setCellRenderer(new StyledTable.RankBadgeRenderer());
        table.getColumnModel().getColumn(1).setPreferredWidth(45);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(180);
        table.getColumnModel().getColumn(6).setCellRenderer(new StyledTable.StatusBadgeRenderer());
        summaryLabel.setText(String.format("Job: %s (%s) | Candidates Evaluated: %d | Average Score: %.2f%%",
                job.getJobTitle(), job.getCompanyName(), list.size(), avgScore));
    }

    private void renderGrouped(Job job, TreeMap<Double, List<Candidate>> grouped) {
        tableModel.setDataVector(new Object[0][0],
                new String[]{"Score %", "Count", "Candidate IDs", "Candidates"});
        grouped.forEach((score, cands) -> {
            String ids = cands.stream().map(c -> "#" + c.getCandidateId()).reduce((a, b) -> a + ", " + b).orElse("");
            String names = cands.stream().map(Candidate::getName).reduce((a, b) -> a + ", " + b).orElse("");
            tableModel.addRow(new Object[]{String.format("%.2f%%", score), cands.size(), ids, names});
        });
        summaryLabel.setText("TreeMap Score Distribution (Descending) for " + job.getJobTitle());
    }

    private void renderMatrix(List<Candidate> cands, List<Job> jobs, double[][] matrix) {
        String[] cols = new String[jobs.size() + 2];
        cols[0] = "ID";
        cols[1] = "Candidate";
        for (int j = 0; j < jobs.size(); j++) {
            cols[j + 2] = jobs.get(j).getJobTitle();
        }
        tableModel.setDataVector(new Object[0][0], cols);
        for (int i = 0; i < cands.size(); i++) {
            Object[] row = new Object[cols.length];
            row[0] = cands.get(i).getCandidateId();
            row[1] = cands.get(i).getName();
            for (int j = 0; j < jobs.size(); j++) {
                row[j + 2] = String.format("%.2f%%", matrix[i][j]);
            }
            tableModel.addRow(row);
        }
        summaryLabel.setText(String.format("Candidate x Job Matching Matrix (%d candidates x %d jobs)",
                cands.size(), jobs.size()));
    }

    private void openSelectedInAnalysis() {
        int row = table.getSelectedRow();
        AnalysisPanel.JobItem ji = (AnalysisPanel.JobItem) jobCombo.getSelectedItem();
        if (row < 0 || ji == null || modeCombo.getSelectedIndex() > 2) {
            Theme.showInfo(this, "Select Candidate", "Select a candidate row in a leaderboard view first.");
            return;
        }
        int candId = (int) tableModel.getValueAt(row, 1);
        if (context.getNavigationHandler() != null) {
            context.getNavigationHandler().openAnalysis(candId, ji.job.getJobId());
        }
    }
}
