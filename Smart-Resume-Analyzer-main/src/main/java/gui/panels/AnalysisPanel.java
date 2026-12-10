package gui.panels;

import gui.AppContext;
import gui.components.*;
import model.Candidate;
import model.Job;
import model.MatchResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Resume Analysis screen preserving the 4-pillar weighted matching algorithm
 * (Skills 40%, Experience 25%, Education 20%, Projects & Certifications 15%).
 */
public class AnalysisPanel extends JPanel {

    private final AppContext context;

    private final JComboBox<CandidateItem> candidateCombo;
    private final JComboBox<JobItem> jobCombo;
    private final StyledButton analyzeBtn;
    private final StyledButton shortlistBtn;
    private final StyledButton viewRecsBtn;

    private final ScoreRingPanel scoreRing;
    private final JLabel finalScoreLabel;
    private final JLabel matchTierLabel;
    private final ScoreBarPanel skillsBar;
    private final ScoreBarPanel expBar;
    private final ScoreBarPanel eduBar;
    private final ScoreBarPanel projBar;

    private final WrapPanel matchedChipsPanel;
    private final WrapPanel missingChipsPanel;
    private final JLabel expCompareLabel;
    private final JLabel eduCompareLabel;
    private final JLabel projCompareLabel;

    private MatchResult lastResult;

    public AnalysisPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // Selector Toolbar (2 clean rows so controls never overflow)
        RoundedPanel topCard = new RoundedPanel(14);
        topCard.setLayout(new BorderLayout(12, 0));

        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        selectorRow.setOpaque(false);

        candidateCombo = new JComboBox<>();
        candidateCombo.setPreferredSize(new Dimension(210, 34));
        Theme.styleCombo(candidateCombo);

        jobCombo = new JComboBox<>();
        jobCombo.setPreferredSize(new Dimension(235, 34));
        Theme.styleCombo(jobCombo);

        selectorRow.add(Theme.fieldLabel("Candidate:"));
        selectorRow.add(candidateCombo);
        selectorRow.add(Theme.fieldLabel("Target Job:"));
        selectorRow.add(jobCombo);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actionRow.setOpaque(false);

        analyzeBtn = new StyledButton("Analyze & Save", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.ANALYSIS, 14, Color.WHITE));
        shortlistBtn = new StyledButton("Shortlist", StyledButton.Variant.LAVENDER);
        viewRecsBtn = new StyledButton("Skill Roadmap", StyledButton.Variant.SECONDARY);
        shortlistBtn.setEnabled(false);
        viewRecsBtn.setEnabled(false);

        analyzeBtn.addActionListener(e -> runAnalysis());
        shortlistBtn.addActionListener(e -> markSelectedShortlisted());
        viewRecsBtn.addActionListener(e -> {
            CandidateItem ci = (CandidateItem) candidateCombo.getSelectedItem();
            JobItem ji = (JobItem) jobCombo.getSelectedItem();
            if (ci != null && ji != null && context.getNavigationHandler() != null) {
                context.getNavigationHandler().openRecommendations(ci.candidate.getCandidateId(), ji.job.getJobId());
            }
        });

        actionRow.add(analyzeBtn);
        actionRow.add(shortlistBtn);
        actionRow.add(viewRecsBtn);

        topCard.add(selectorRow, BorderLayout.WEST);
        topCard.add(actionRow, BorderLayout.EAST);

        // Main Split: Left Score Breakdown, Right Skills & Comparison
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Left Card: Score Summary + Ring Gauge + 4 Weighted Bars
        RoundedPanel scoreCard = new RoundedPanel(14);
        scoreCard.setLayout(new BorderLayout(0, 16));

        JPanel scoreHeader = new JPanel(new BorderLayout(0, 10));
        scoreHeader.setOpaque(false);
        scoreHeader.add(Theme.sectionTitle("Weighted Matching Score"), BorderLayout.NORTH);

        JPanel bigScoreBox = new JPanel(new BorderLayout(14, 0));
        bigScoreBox.setOpaque(false);

        scoreRing = new ScoreRingPanel();

        JPanel scoreMeta = new JPanel();
        scoreMeta.setOpaque(false);
        scoreMeta.setLayout(new BoxLayout(scoreMeta, BoxLayout.Y_AXIS));
        scoreMeta.setBorder(new EmptyBorder(14, 0, 0, 0));
        finalScoreLabel = new JLabel("--%");
        finalScoreLabel.setFont(Theme.fontBold(28));
        finalScoreLabel.setForeground(Theme.PRIMARY);
        matchTierLabel = new JLabel("Select a candidate and job");
        matchTierLabel.setFont(Theme.fontBold(12));
        matchTierLabel.setForeground(Theme.TEXT_SECONDARY);
        scoreMeta.add(finalScoreLabel);
        scoreMeta.add(Box.createVerticalStrut(4));
        scoreMeta.add(matchTierLabel);

        bigScoreBox.add(scoreRing, BorderLayout.WEST);
        bigScoreBox.add(scoreMeta, BorderLayout.CENTER);
        scoreHeader.add(bigScoreBox, BorderLayout.CENTER);

        JPanel barsStack = new JPanel();
        barsStack.setOpaque(false);
        barsStack.setLayout(new BoxLayout(barsStack, BoxLayout.Y_AXIS));
        skillsBar = new ScoreBarPanel("1. Technical Skills (40%)", 40.0);
        expBar = new ScoreBarPanel("2. Work Experience (25%)", 25.0);
        eduBar = new ScoreBarPanel("3. Education (20%)", 20.0);
        projBar = new ScoreBarPanel("4. Projects & Certs (15%)", 15.0);
        barsStack.add(skillsBar);
        barsStack.add(Box.createVerticalStrut(14));
        barsStack.add(expBar);
        barsStack.add(Box.createVerticalStrut(14));
        barsStack.add(eduBar);
        barsStack.add(Box.createVerticalStrut(14));
        barsStack.add(projBar);
        barsStack.add(Box.createVerticalGlue());

        scoreCard.add(scoreHeader, BorderLayout.NORTH);
        scoreCard.add(barsStack, BorderLayout.CENTER);

        // Right Column: Skills Alignment + Comparisons
        JPanel rightCol = new JPanel(new BorderLayout(0, 14));
        rightCol.setOpaque(false);

        RoundedPanel skillsCard = new RoundedPanel(14);
        skillsCard.setLayout(new GridLayout(2, 1, 0, 12));

        JPanel matchedWrap = new JPanel(new BorderLayout(0, 6));
        matchedWrap.setOpaque(false);
        matchedWrap.add(Theme.sectionTitle("Matched Skills"), BorderLayout.NORTH);
        matchedChipsPanel = new WrapPanel(6, 6);
        JScrollPane matchedScroll = new JScrollPane(matchedChipsPanel);
        matchedScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleBorderlessScrollPane(matchedScroll);
        matchedWrap.add(matchedScroll, BorderLayout.CENTER);

        JPanel missingWrap = new JPanel(new BorderLayout(0, 6));
        missingWrap.setOpaque(false);
        missingWrap.add(Theme.sectionTitle("Missing Required Skills"), BorderLayout.NORTH);
        missingChipsPanel = new WrapPanel(6, 6);
        JScrollPane missingScroll = new JScrollPane(missingChipsPanel);
        missingScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleBorderlessScrollPane(missingScroll);
        missingWrap.add(missingScroll, BorderLayout.CENTER);

        skillsCard.add(matchedWrap);
        skillsCard.add(missingWrap);

        RoundedPanel compareCard = new RoundedPanel(14);
        compareCard.setLayout(new GridLayout(4, 1, 0, 8));
        compareCard.add(Theme.sectionTitle("Criteria Comparison"));

        expCompareLabel = Theme.mutedLabel("Experience: -");
        eduCompareLabel = Theme.mutedLabel("Education: -");
        projCompareLabel = Theme.mutedLabel("Projects & Certifications: -");
        expCompareLabel.setFont(Theme.font(13));
        eduCompareLabel.setFont(Theme.font(13));
        projCompareLabel.setFont(Theme.font(13));

        compareCard.add(expCompareLabel);
        compareCard.add(eduCompareLabel);
        compareCard.add(projCompareLabel);

        rightCol.add(skillsCard, BorderLayout.CENTER);
        rightCol.add(compareCard, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(0, 0, 0, 16);
        grid.add(scoreCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.55;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(rightCol, gbc);

        add(topCard, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);

        context.addDataChangeListener(this::reloadSelectors);
        reloadSelectors();
        previewInitialSelection();
    }

    private void previewInitialSelection() {
        CandidateItem ci = (CandidateItem) candidateCombo.getSelectedItem();
        JobItem ji = (JobItem) jobCombo.getSelectedItem();
        if (ci != null && ji != null) {
            lastResult = context.getMatchingService().evaluateWithoutPersisting(ci.candidate, ji.job);
            renderResult(lastResult);
        }
    }

    public void reloadSelectors() {
        CandidateItem prevCand = (CandidateItem) candidateCombo.getSelectedItem();
        JobItem prevJob = (JobItem) jobCombo.getSelectedItem();

        candidateCombo.removeAllItems();
        for (Candidate c : context.getCandidateManager().getCandidatesSortedById()) {
            candidateCombo.addItem(new CandidateItem(c));
        }

        jobCombo.removeAllItems();
        for (Job j : context.getJobManager().getAllJobs()) {
            jobCombo.addItem(new JobItem(j));
        }

        if (prevCand != null) {
            selectCandidateById(prevCand.candidate.getCandidateId());
        }
        if (prevJob != null) {
            selectJobById(prevJob.job.getJobId());
        }
    }

    public void selectCandidateAndJob(int candidateId, int jobId) {
        reloadSelectors();
        selectCandidateById(candidateId);
        selectJobById(jobId);
        runAnalysis();
    }

    private void selectCandidateById(int id) {
        for (int i = 0; i < candidateCombo.getItemCount(); i++) {
            if (candidateCombo.getItemAt(i).candidate.getCandidateId() == id) {
                candidateCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectJobById(int id) {
        for (int i = 0; i < jobCombo.getItemCount(); i++) {
            if (jobCombo.getItemAt(i).job.getJobId() == id) {
                jobCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void runAnalysis() {
        CandidateItem ci = (CandidateItem) candidateCombo.getSelectedItem();
        JobItem ji = (JobItem) jobCombo.getSelectedItem();
        if (ci == null || ji == null) {
            Theme.showInfo(this, "Missing Data", "Both a candidate and a job description are required.");
            return;
        }

        analyzeBtn.setEnabled(false);
        SwingWorker<MatchResult, Void> worker = new SwingWorker<>() {
            @Override
            protected MatchResult doInBackground() {
                return context.getMatchingService().analyze(ci.candidate, ji.job);
            }

            @Override
            protected void done() {
                analyzeBtn.setEnabled(true);
                try {
                    lastResult = get();
                    renderResult(lastResult);
                    context.recordActivity(VectorIcon.Type.ANALYSIS,
                            ci.candidate.getName() + " analysed for " + ji.job.getJobTitle()
                                    + " (" + String.format("%.0f%%", lastResult.getFinalScore()) + ")");
                    context.notifyDataChanged();
                } catch (Exception ex) {
                    Theme.showError(AnalysisPanel.this, "Analysis Error", ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void renderResult(MatchResult r) {
        scoreRing.setScore(r.getFinalScore());
        finalScoreLabel.setText(String.format("%.2f%%", r.getFinalScore()));
        if (r.getFinalScore() >= 70.0) {
            finalScoreLabel.setForeground(Theme.SUCCESS);
            matchTierLabel.setForeground(Theme.SUCCESS);
        } else if (r.getFinalScore() >= 50.0) {
            finalScoreLabel.setForeground(Theme.WARNING.darker());
            matchTierLabel.setForeground(Theme.WARNING.darker());
        } else {
            finalScoreLabel.setForeground(Theme.ERROR);
            matchTierLabel.setForeground(Theme.ERROR);
        }
        matchTierLabel.setText(r.getMatchTier());

        skillsBar.setScore(r.getSkillsScore(), 40.0);
        expBar.setScore(r.getExperienceScore(), 25.0);
        eduBar.setScore(r.getEducationScore(), 20.0);
        projBar.setScore(r.getProjectsScore(), 15.0);

        populateChips(matchedChipsPanel, r.getMatchedSkills(), Theme.SUCCESS_BG, Theme.SUCCESS, "No matched skills");
        populateChips(missingChipsPanel, r.getMissingSkills(), Theme.ERROR_BG, Theme.ERROR, "None! All required skills matched");

        Candidate c = r.getCandidate();
        Job j = r.getJob();

        expCompareLabel.setText(String.format("Experience: %.1f yrs vs Required %.1f yrs (%.1f / 25 pts)",
                c.getExperienceYears(), j.getMinimumExperience(), r.getExperienceScore()));
        expCompareLabel.setForeground(Theme.TEXT_MAIN);

        eduCompareLabel.setText(String.format("Education: %s vs %s (%.1f / 20 pts)",
                c.getEducation(), j.getRequiredEducation(), r.getEducationScore()));
        eduCompareLabel.setForeground(Theme.TEXT_MAIN);

        String jobProjReq = j.getRequiredProjectsOrCertifications().isEmpty() ? "General portfolio" : j.getRequiredProjectsOrCertifications();
        projCompareLabel.setText(String.format("Projects & Certs: %d project(s), %d cert(s) vs %s (%.1f / 15 pts)",
                c.getProjects().size(), c.getCertifications().size(), jobProjReq, r.getProjectsScore()));
        projCompareLabel.setForeground(Theme.TEXT_MAIN);

        shortlistBtn.setEnabled(true);
        viewRecsBtn.setEnabled(true);
    }

    private void markSelectedShortlisted() {
        if (lastResult == null || lastResult.getCandidate() == null) return;
        try {
            Candidate c = lastResult.getCandidate();
            c.setStatus("Shortlisted");
            context.getCandidateManager().updateCandidate(c);
            context.recordActivity(VectorIcon.Type.CHECK_CIRCLE, "Shortlisted " + c.getName());
            context.notifyDataChanged();
            Theme.showInfo(this, "Shortlisted", c.getName() + " has been marked as Shortlisted.");
        } catch (Exception ex) {
            Theme.showError(this, "Update Failed", ex.getMessage());
        }
    }

    private void populateChips(JPanel container, List<String> items, Color bg, Color fg, String emptyMsg) {
        container.removeAll();
        if (items == null || items.isEmpty()) {
            container.add(Theme.mutedLabel(emptyMsg));
        } else {
            for (String item : items) {
                JLabel chip = new JLabel(item) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(bg);
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                chip.setFont(Theme.fontBold(12));
                chip.setForeground(fg);
                chip.setOpaque(false);
                chip.setBorder(new EmptyBorder(4, 10, 4, 10));
                container.add(chip);
            }
        }
        container.revalidate();
        container.repaint();
    }

    public static class CandidateItem {
        public final Candidate candidate;
        public CandidateItem(Candidate candidate) { this.candidate = candidate; }
        @Override public String toString() {
            return "#" + candidate.getCandidateId() + " - " + candidate.getName();
        }
    }

    public static class JobItem {
        public final Job job;
        public JobItem(Job job) { this.job = job; }
        @Override public String toString() {
            return "#" + job.getJobId() + " - " + job.getJobTitle() + " (" + job.getCompanyName() + ")";
        }
    }
}
