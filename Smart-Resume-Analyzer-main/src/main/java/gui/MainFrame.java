package gui;

import database.DatabaseManager;
import gui.components.Theme;
import gui.panels.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main Swing JFrame hosting the sidebar, top header, and CardLayout screens.
 */
public class MainFrame extends JFrame implements AppContext.NavigationHandler {

    private final AppContext context;
    private final SidebarPanel sidebarPanel;
    private final HeaderPanel headerPanel;
    private final CardLayout cardLayout;
    private final JPanel contentContainer;

    private final DashboardPanel dashboardPanel;
    private final CandidatePanel candidatePanel;
    private final JobPanel jobPanel;
    private final ResumeUploadPanel resumeUploadPanel;
    private final AnalysisPanel analysisPanel;
    private final RecommendationPanel recommendationPanel;
    private final RankingPanel rankingPanel;
    private final ReportsPanel reportsPanel;
    private final SettingsPanel settingsPanel;

    public MainFrame(AppContext context) {
        this.context = context;
        this.context.setNavigationHandler(this);

        setTitle("SmartHire: Resume Analyzer and Job Matching System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseManager.closeConnection();
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_MAIN);

        sidebarPanel = new SidebarPanel(this::openPage);
        headerPanel = new HeaderPanel(context);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setOpaque(false);

        dashboardPanel = new DashboardPanel(context);
        candidatePanel = new CandidatePanel(context);
        jobPanel = new JobPanel(context);
        resumeUploadPanel = new ResumeUploadPanel(context);
        analysisPanel = new AnalysisPanel(context);
        recommendationPanel = new RecommendationPanel(context);
        rankingPanel = new RankingPanel(context);
        reportsPanel = new ReportsPanel(context);
        settingsPanel = new SettingsPanel(context);

        contentContainer.add(dashboardPanel, AppContext.PAGE_DASHBOARD);
        contentContainer.add(candidatePanel, AppContext.PAGE_CANDIDATES);
        contentContainer.add(jobPanel, AppContext.PAGE_JOBS);
        contentContainer.add(resumeUploadPanel, AppContext.PAGE_UPLOAD);
        contentContainer.add(analysisPanel, AppContext.PAGE_ANALYSIS);
        contentContainer.add(recommendationPanel, AppContext.PAGE_RECOMMENDATIONS);
        contentContainer.add(rankingPanel, AppContext.PAGE_RANKING);
        contentContainer.add(reportsPanel, AppContext.PAGE_REPORTS);
        contentContainer.add(settingsPanel, AppContext.PAGE_SETTINGS);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(Theme.BG_MAIN);
        rightArea.add(headerPanel, BorderLayout.NORTH);
        rightArea.add(contentContainer, BorderLayout.CENTER);

        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(rightArea, BorderLayout.CENTER);
        setContentPane(root);

        openPage(AppContext.PAGE_DASHBOARD);
    }

    @Override
    public void openPage(String pageKey) {
        sidebarPanel.setActive(pageKey);
        headerPanel.setPageTitle(pageKey);
        cardLayout.show(contentContainer, pageKey);
    }

    @Override
    public void openBulkProcessing() {
        resumeUploadPanel.showBulkTab();
        openPage(AppContext.PAGE_UPLOAD);
    }

    @Override
    public void openCsvManagement() {
        reportsPanel.showCsvTab();
        openPage(AppContext.PAGE_REPORTS);
    }

    @Override
    public void openAnalysis(int candidateId, int jobId) {
        analysisPanel.selectCandidateAndJob(candidateId, jobId);
        openPage(AppContext.PAGE_ANALYSIS);
    }

    @Override
    public void openRecommendations(int candidateId, int jobId) {
        recommendationPanel.selectCandidateAndJob(candidateId, jobId);
        openPage(AppContext.PAGE_RECOMMENDATIONS);
    }

    @Override
    public void openCandidatesWithSearch(String query) {
        candidatePanel.setSearchQuery(query);
        openPage(AppContext.PAGE_CANDIDATES);
    }

    @Override
    public void openJobsWithSearch(String query) {
        jobPanel.setSearchQuery(query);
        openPage(AppContext.PAGE_JOBS);
    }
}
