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
import java.util.*;
import java.util.List;

/**
 * Skill Recommendations screen backed by RecommendationService
 * (LinkedHashSet matched, TreeSet alphabetical missing skills, and career roadmap).
 */
public class RecommendationPanel extends JPanel {

    private final AppContext context;
    private final JComboBox<AnalysisPanel.CandidateItem> candidateCombo;
    private final JComboBox<AnalysisPanel.JobItem> jobCombo;
    private final WrapPanel matchedPanel;
    private final WrapPanel missingPanel;
    private final JPanel roadmapPanel;

    public RecommendationPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        RoundedPanel topCard = new RoundedPanel(14);
        topCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));

        candidateCombo = new JComboBox<>();
        candidateCombo.setPreferredSize(new Dimension(250, 34));
        Theme.styleCombo(candidateCombo);

        jobCombo = new JComboBox<>();
        jobCombo.setPreferredSize(new Dimension(250, 34));
        Theme.styleCombo(jobCombo);

        StyledButton analyzeBtn = new StyledButton("Generate Skill Roadmap", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.RECOMMENDATIONS, 14, Color.WHITE));
        analyzeBtn.addActionListener(e -> generateRecommendations());

        topCard.add(Theme.fieldLabel("Candidate:"));
        topCard.add(candidateCombo);
        topCard.add(Theme.fieldLabel("Target Job:"));
        topCard.add(jobCombo);
        topCard.add(analyzeBtn);

        // Top Grid: Matched Skills vs Missing Skills
        JPanel skillsGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        skillsGrid.setOpaque(false);
        skillsGrid.setPreferredSize(new Dimension(600, 190));

        RoundedPanel matchedCard = new RoundedPanel(14);
        matchedCard.setLayout(new BorderLayout(0, 8));
        matchedCard.add(Theme.sectionTitle("Matched Skills (LinkedHashSet)"), BorderLayout.NORTH);
        matchedPanel = new WrapPanel(6, 6);
        JScrollPane matchedScroll = new JScrollPane(matchedPanel);
        matchedScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleBorderlessScrollPane(matchedScroll);
        matchedCard.add(matchedScroll, BorderLayout.CENTER);

        RoundedPanel missingCard = new RoundedPanel(14);
        missingCard.setLayout(new BorderLayout(0, 8));
        missingCard.add(Theme.sectionTitle("Missing Skills & Score Impact (TreeSet A-Z)"), BorderLayout.NORTH);
        missingPanel = new WrapPanel(6, 6);
        JScrollPane missingScroll = new JScrollPane(missingPanel);
        missingScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleBorderlessScrollPane(missingScroll);
        missingCard.add(missingScroll, BorderLayout.CENTER);

        skillsGrid.add(matchedCard);
        skillsGrid.add(missingCard);

        // Bottom Card: Actionable Roadmap
        RoundedPanel roadmapCard = new RoundedPanel(14);
        roadmapCard.setLayout(new BorderLayout(0, 10));
        roadmapCard.add(Theme.sectionTitle("Recommended Learning Path"), BorderLayout.NORTH);

        roadmapPanel = new JPanel();
        roadmapPanel.setOpaque(false);
        roadmapPanel.setLayout(new BoxLayout(roadmapPanel, BoxLayout.Y_AXIS));
        JScrollPane roadScroll = new JScrollPane(roadmapPanel);
        Theme.styleBorderlessScrollPane(roadScroll);
        roadmapCard.add(roadScroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(skillsGrid, BorderLayout.NORTH);
        center.add(roadmapCard, BorderLayout.CENTER);

        add(topCard, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        context.addDataChangeListener(this::reloadSelectors);
        reloadSelectors();
        if (candidateCombo.getItemCount() > 0 && jobCombo.getItemCount() > 0) {
            generateRecommendations();
        }
    }

    private void reloadSelectors() {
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

        if (prevCand != null) selectCandidateById(prevCand.candidate.getCandidateId());
        if (prevJob != null) selectJobById(prevJob.job.getJobId());
    }

    public void selectCandidateAndJob(int candidateId, int jobId) {
        reloadSelectors();
        selectCandidateById(candidateId);
        selectJobById(jobId);
        generateRecommendations();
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

    private void generateRecommendations() {
        AnalysisPanel.CandidateItem ci = (AnalysisPanel.CandidateItem) candidateCombo.getSelectedItem();
        AnalysisPanel.JobItem ji = (AnalysisPanel.JobItem) jobCombo.getSelectedItem();
        if (ci == null || ji == null) {
            Theme.showInfo(this, "Missing Data", "Select both a candidate and a job.");
            return;
        }

        SwingWorker<MatchResult, Void> worker = new SwingWorker<>() {
            @Override
            protected MatchResult doInBackground() {
                return context.getMatchingService().evaluateWithoutPersisting(ci.candidate, ji.job);
            }

            @Override
            protected void done() {
                try {
                    MatchResult result = get();
                    render(ci.candidate, ji.job, result);
                } catch (Exception ex) {
                    Theme.showError(RecommendationPanel.this, "Error", ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void render(Candidate candidate, Job job, MatchResult result) {
        matchedPanel.removeAll();
        Set<String> orderedMatched = new LinkedHashSet<>(result.getMatchedSkills());
        if (orderedMatched.isEmpty()) {
            matchedPanel.add(Theme.mutedLabel("No matched skills identified."));
        } else {
            for (String s : orderedMatched) {
                matchedPanel.add(createChip(s, Theme.SUCCESS_BG, Theme.SUCCESS));
            }
        }
        matchedPanel.revalidate();
        matchedPanel.repaint();

        missingPanel.removeAll();
        Set<String> sortedMissing = new TreeSet<>(result.getMissingSkills());
        if (sortedMissing.isEmpty()) {
            missingPanel.add(createChip("All required skills satisfied!", Theme.SUCCESS_BG, Theme.SUCCESS));
        } else {
            double boostPerSkill = 40.0 / Math.max(1, job.getRequiredSkills().size());
            for (String s : sortedMissing) {
                missingPanel.add(createChip(String.format("%s (+%.1f%%)", s, boostPerSkill), Theme.ERROR_BG, Theme.ERROR));
            }
        }
        missingPanel.revalidate();
        missingPanel.repaint();

        roadmapPanel.removeAll();
        List<String> recs = result.getRecommendations();
        int idx = 1;
        for (String rec : recs) {
            RoundedPanel itemCard = new RoundedPanel(10, Theme.BG_MAIN, Theme.BORDER);
            itemCard.setLayout(new BorderLayout(10, 0));
            itemCard.setBorder(new EmptyBorder(10, 14, 10, 14));
            itemCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

            JLabel num = new JLabel(String.valueOf(idx++));
            num.setFont(Theme.fontBold(13));
            num.setForeground(Theme.PRIMARY);
            num.setPreferredSize(new Dimension(24, 24));

            JLabel body = new JLabel("<html><body style='width: 680px'>" + escapeHtml(rec) + "</body></html>");
            body.setFont(Theme.font(13));
            body.setForeground(Theme.TEXT_MAIN);

            itemCard.add(num, BorderLayout.WEST);
            itemCard.add(body, BorderLayout.CENTER);
            roadmapPanel.add(itemCard);
            roadmapPanel.add(Box.createVerticalStrut(8));
        }
        roadmapPanel.revalidate();
        roadmapPanel.repaint();
    }

    private JLabel createChip(String text, Color bg, Color fg) {
        JLabel chip = new JLabel(text) {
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
        chip.setBorder(new EmptyBorder(5, 11, 5, 11));
        return chip;
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
