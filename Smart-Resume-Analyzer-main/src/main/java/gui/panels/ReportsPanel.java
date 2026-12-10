package gui.panels;

import database.DatabaseManager;
import gui.AppContext;
import gui.components.*;
import model.Candidate;
import model.Job;
import model.MatchResult;
import report.ReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.Collections;
import java.util.List;

/**
 * Reports screen covering Evaluation Reports (generate, preview, export TXT/CSV)
 * plus an integrated tab for CSV Import & Export.
 */
public class ReportsPanel extends JPanel {

    private final AppContext context;

    private final JComboBox<AnalysisPanel.CandidateItem> candidateCombo;
    private final JComboBox<AnalysisPanel.JobItem> jobCombo;
    private final DefaultTableModel historyModel;
    private final StyledTable historyTable;
    private final JTextArea reportPreviewArea;
    private final JLabel scoresSummaryLabel;
    private CardLayout subCards;
    private JPanel subContainer;
    private StyledButton reportsTabBtn;
    private StyledButton csvTabBtn;

    private MatchResult currentResult;

    public ReportsPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // Top Mode Tabs
        JPanel tabHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tabHeader.setOpaque(false);

        subCards = new CardLayout();
        subContainer = new JPanel(subCards);
        subContainer.setOpaque(false);

        reportsTabBtn = new StyledButton("Evaluation Reports", StyledButton.Variant.PRIMARY);
        csvTabBtn = new StyledButton("CSV Import & Export", StyledButton.Variant.SECONDARY);
        reportsTabBtn.addActionListener(e -> showReportsTab());
        csvTabBtn.addActionListener(e -> showCsvTab());

        tabHeader.add(reportsTabBtn);
        tabHeader.add(csvTabBtn);

        // REPORTS VIEW
        JPanel reportsView = new JPanel(new BorderLayout(0, 14));
        reportsView.setOpaque(false);

        RoundedPanel topCard = new RoundedPanel(14);
        topCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));

        candidateCombo = new JComboBox<>();
        candidateCombo.setPreferredSize(new Dimension(210, 34));
        Theme.styleCombo(candidateCombo);

        jobCombo = new JComboBox<>();
        jobCombo.setPreferredSize(new Dimension(210, 34));
        Theme.styleCombo(jobCombo);

        StyledButton generateBtn = new StyledButton("Generate Report", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.REPORTS, 14, Color.WHITE));
        StyledButton exportTxtBtn = new StyledButton("Export TXT", StyledButton.Variant.LAVENDER);
        StyledButton exportCsvBtn = new StyledButton("Export Reports CSV", StyledButton.Variant.SECONDARY);

        generateBtn.addActionListener(e -> generateReport());
        exportTxtBtn.addActionListener(e -> exportTxt());
        exportCsvBtn.addActionListener(e -> exportAllCsv());

        topCard.add(Theme.fieldLabel("Candidate:"));
        topCard.add(candidateCombo);
        topCard.add(Theme.fieldLabel("Job:"));
        topCard.add(jobCombo);
        topCard.add(generateBtn);
        topCard.add(exportTxtBtn);
        topCard.add(exportCsvBtn);

        // Split: Left Saved Reports Table, Right Detailed Report Preview
        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        RoundedPanel historyCard = new RoundedPanel(14);
        historyCard.setLayout(new BorderLayout(0, 8));
        historyCard.add(Theme.sectionTitle("Saved Match Reports"), BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"ID", "Candidate", "Job", "Score %", "Tier"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new StyledTable(historyModel);
        historyTable.getColumnModel().getColumn(4).setCellRenderer(new StyledTable.StatusBadgeRenderer());
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedHistoryReport();
            }
        });

        JScrollPane histScroll = new JScrollPane(historyTable);
        Theme.styleBorderlessScrollPane(histScroll);
        historyCard.add(histScroll, BorderLayout.CENTER);

        RoundedPanel previewCard = new RoundedPanel(14);
        previewCard.setLayout(new BorderLayout(0, 8));

        JPanel previewTop = new JPanel(new BorderLayout());
        previewTop.setOpaque(false);
        previewTop.add(Theme.sectionTitle("Report Details"), BorderLayout.WEST);
        scoresSummaryLabel = Theme.mutedLabel("Select a saved report or click Generate Report");
        previewTop.add(scoresSummaryLabel, BorderLayout.EAST);

        reportPreviewArea = new JTextArea();
        reportPreviewArea.setEditable(false);
        reportPreviewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        reportPreviewArea.setForeground(Theme.TEXT_MAIN);
        reportPreviewArea.setBackground(Theme.BG_MAIN);
        reportPreviewArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane prevScroll = new JScrollPane(reportPreviewArea);
        Theme.styleScrollPane(prevScroll);

        previewCard.add(previewTop, BorderLayout.NORTH);
        previewCard.add(prevScroll, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.44;
        gbc.insets = new Insets(0, 0, 0, 14);
        split.add(historyCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.56;
        gbc.insets = new Insets(0, 0, 0, 0);
        split.add(previewCard, gbc);

        reportsView.add(topCard, BorderLayout.NORTH);
        reportsView.add(split, BorderLayout.CENTER);

        CsvManagementPanel csvView = new CsvManagementPanel(context);

        subContainer.add(reportsView, "REPORTS");
        subContainer.add(csvView, "CSV");

        add(tabHeader, BorderLayout.NORTH);
        add(subContainer, BorderLayout.CENTER);

        context.addDataChangeListener(this::reload);
        reload();
        if (historyModel.getRowCount() > 0) {
            historyTable.setRowSelectionInterval(0, 0);
        }
    }

    public void showReportsTab() {
        reportsTabBtn.setVariant(StyledButton.Variant.PRIMARY);
        csvTabBtn.setVariant(StyledButton.Variant.SECONDARY);
        subCards.show(subContainer, "REPORTS");
    }

    public void showCsvTab() {
        reportsTabBtn.setVariant(StyledButton.Variant.SECONDARY);
        csvTabBtn.setVariant(StyledButton.Variant.PRIMARY);
        subCards.show(subContainer, "CSV");
    }

    private void reload() {
        AnalysisPanel.CandidateItem prevCand = (AnalysisPanel.CandidateItem) candidateCombo.getSelectedItem();
        AnalysisPanel.JobItem prevJob = (AnalysisPanel.JobItem) jobCombo.getSelectedItem();

        candidateCombo.removeAllItems();
        for (Candidate c : context.getCandidateManager().getCandidatesSortedById()) {
            candidateCombo.addItem(new AnalysisPanel.CandidateItem(c));
        }

        jobCombo.removeAllItems();
        for (Job j : context.getJobManager().getAllJobs()) {
            jobCombo.addItem(new AnalysisPanel.JobItem(j));
        }

        if (prevCand != null) {
            for (int i = 0; i < candidateCombo.getItemCount(); i++) {
                if (candidateCombo.getItemAt(i).candidate.getCandidateId() == prevCand.candidate.getCandidateId()) {
                    candidateCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (prevJob != null) {
            for (int i = 0; i < jobCombo.getItemCount(); i++) {
                if (jobCombo.getItemAt(i).job.getJobId() == prevJob.job.getJobId()) {
                    jobCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        historyModel.setRowCount(0);
        List<MatchResult> matches = DatabaseManager.getAllMatchResults();
        Collections.reverse(matches);
        for (MatchResult mr : matches) {
            if (mr.getCandidate() == null || mr.getJob() == null) continue;
            historyModel.addRow(new Object[]{
                    mr.getMatchId(),
                    mr.getCandidate().getName(),
                    mr.getJob().getJobTitle(),
                    String.format("%.2f%%", mr.getFinalScore()),
                    mr.getMatchTier()
            });
        }
    }

    private void generateReport() {
        AnalysisPanel.CandidateItem ci = (AnalysisPanel.CandidateItem) candidateCombo.getSelectedItem();
        AnalysisPanel.JobItem ji = (AnalysisPanel.JobItem) jobCombo.getSelectedItem();
        if (ci == null || ji == null) {
            Theme.showInfo(this, "Missing Data", "Select both a candidate and a job.");
            return;
        }

        SwingWorker<MatchResult, Void> worker = new SwingWorker<>() {
            @Override
            protected MatchResult doInBackground() {
                return context.getMatchingService().analyze(ci.candidate, ji.job);
            }

            @Override
            protected void done() {
                try {
                    currentResult = get();
                    displayResult(currentResult);
                    context.recordActivity(VectorIcon.Type.REPORTS,
                            "Generated report: " + ci.candidate.getName() + " / " + ji.job.getJobTitle());
                    context.notifyDataChanged();
                } catch (Exception ex) {
                    Theme.showError(ReportsPanel.this, "Report Error", ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void loadSelectedHistoryReport() {
        int row = historyTable.getSelectedRow();
        if (row < 0) return;
        int matchId = (int) historyModel.getValueAt(row, 0);
        List<MatchResult> all = DatabaseManager.getAllMatchResults();
        for (MatchResult mr : all) {
            if (mr.getMatchId() == matchId && mr.getCandidate() != null && mr.getJob() != null) {
                // Re-hydrate matched skills & recommendations dynamically without inserting a duplicate DB row
                currentResult = context.getMatchingService().evaluateWithoutPersisting(mr.getCandidate(), mr.getJob());
                currentResult.setMatchId(mr.getMatchId());
                displayResult(currentResult);
                break;
            }
        }
    }

    private void displayResult(MatchResult r) {
        scoresSummaryLabel.setText(String.format("Final: %.2f%% | Skills %.1f/40 | Exp %.1f/25 | Edu %.1f/20 | Proj %.1f/15",
                r.getFinalScore(), r.getSkillsScore(), r.getExperienceScore(), r.getEducationScore(), r.getProjectsScore()));
        reportPreviewArea.setText(ReportGenerator.generateReportText(r));
        reportPreviewArea.setCaretPosition(0);
    }

    private void exportTxt() {
        if (currentResult == null) {
            Theme.showInfo(this, "No Report", "Generate or select a report before exporting.");
            return;
        }
        try {
            String path = ReportGenerator.saveReportAsTxt(currentResult);
            String abs = new File(path).getAbsolutePath();
            context.recordActivity(VectorIcon.Type.REPORTS, "Saved TXT report");
            Theme.showInfo(this, "TXT Report Saved", "Report saved to:\n" + abs);
        } catch (Exception ex) {
            Theme.showError(this, "Export Error", ex.getMessage());
        }
    }

    private void exportAllCsv() {
        try {
            List<MatchResult> matches = DatabaseManager.getAllMatchResults();
            String path = ReportGenerator.exportMatchResultsToCsv(matches, null);
            String abs = new File(path).getAbsolutePath();
            context.recordActivity(VectorIcon.Type.REPORTS, "Exported matching reports CSV");
            Theme.showInfo(this, "CSV Exported", "Matching reports exported to:\n" + abs);
        } catch (Exception ex) {
            Theme.showError(this, "Export Error", ex.getMessage());
        }
    }
}
