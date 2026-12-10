package gui;

import database.DatabaseManager;
import gui.components.VectorIcon;
import model.Candidate;
import model.Job;
import model.MatchResult;
import service.*;

import javax.swing.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Shared application context connecting all GUI panels to the existing backend services.
 */
public class AppContext {

    public static final String PAGE_DASHBOARD = "Dashboard";
    public static final String PAGE_CANDIDATES = "Candidates";
    public static final String PAGE_JOBS = "Job Listings";
    public static final String PAGE_UPLOAD = "Resume Upload";
    public static final String PAGE_ANALYSIS = "Resume Analysis";
    public static final String PAGE_RECOMMENDATIONS = "Recommendations";
    public static final String PAGE_RANKING = "Candidate Ranking";
    public static final String PAGE_REPORTS = "Reports";
    public static final String PAGE_SETTINGS = "Settings";

    public static class ActivityItem {
        public final VectorIcon.Type icon;
        public final String title;
        public final String timeLabel;

        public ActivityItem(VectorIcon.Type icon, String title, String timeLabel) {
            this.icon = icon;
            this.title = title;
            this.timeLabel = timeLabel;
        }
    }

    public interface NavigationHandler {
        void openPage(String pageKey);
        void openBulkProcessing();
        void openCsvManagement();
        void openAnalysis(int candidateId, int jobId);
        void openRecommendations(int candidateId, int jobId);
        void openCandidatesWithSearch(String query);
        void openJobsWithSearch(String query);
    }

    private final CandidateManager candidateManager;
    private final JobManager jobManager;
    private final RecommendationService recommendationService;
    private final MatchingService matchingService;
    private final RankingService rankingService;
    private final ResumeParser resumeParser;

    private final List<ActivityItem> activityLog = Collections.synchronizedList(new ArrayList<>());
    private final List<Runnable> dataChangeListeners = new CopyOnWriteArrayList<>();
    private NavigationHandler navigationHandler;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public AppContext() {
        DatabaseManager.initializeDatabase();
        this.candidateManager = new CandidateManager();
        this.jobManager = new JobManager();
        this.recommendationService = new RecommendationService();
        this.matchingService = new MatchingService(recommendationService);
        this.rankingService = new RankingService(matchingService);
        this.resumeParser = new TxtResumeParser();
        seedInitialActivities();
    }

    private void seedInitialActivities() {
        List<Candidate> cands = candidateManager.getAllCandidates();
        List<Job> jobs = jobManager.getAllJobs();
        List<MatchResult> matches = DatabaseManager.getAllMatchResults();

        if (!matches.isEmpty()) {
            MatchResult latest = matches.get(matches.size() - 1);
            if (latest.getCandidate() != null && latest.getJob() != null) {
                activityLog.add(new ActivityItem(
                        VectorIcon.Type.ANALYSIS,
                        latest.getCandidate().getName() + " analysed for " + latest.getJob().getJobTitle(),
                        "Saved match"
                ));
            }
        }
        if (!cands.isEmpty()) {
            activityLog.add(new ActivityItem(
                    VectorIcon.Type.UPLOAD,
                    cands.size() + " candidate profile(s) loaded",
                    "Ready"
            ));
        }
        if (!jobs.isEmpty()) {
            Job latestJob = jobs.get(jobs.size() - 1);
            activityLog.add(new ActivityItem(
                    VectorIcon.Type.PLUS,
                    "Active job: " + latestJob.getJobTitle() + " (" + latestJob.getCompanyName() + ")",
                    "Database"
            ));
        }
        if (activityLog.isEmpty()) {
            activityLog.add(new ActivityItem(
                    VectorIcon.Type.DASHBOARD,
                    "SmartHire workspace initialized",
                    "Just now"
            ));
        }
    }

    public CandidateManager getCandidateManager() {
        return candidateManager;
    }

    public JobManager getJobManager() {
        return jobManager;
    }

    public RecommendationService getRecommendationService() {
        return recommendationService;
    }

    public MatchingService getMatchingService() {
        return matchingService;
    }

    public RankingService getRankingService() {
        return rankingService;
    }

    public ResumeParser getResumeParser() {
        return resumeParser;
    }

    public void setNavigationHandler(NavigationHandler handler) {
        this.navigationHandler = handler;
    }

    public NavigationHandler getNavigationHandler() {
        return navigationHandler;
    }

    public void addDataChangeListener(Runnable listener) {
        if (listener != null) {
            dataChangeListeners.add(listener);
        }
    }

    public void recordActivity(VectorIcon.Type icon, String title) {
        String now = LocalTime.now().format(TIME_FMT);
        synchronized (activityLog) {
            activityLog.add(0, new ActivityItem(icon, title, now));
            if (activityLog.size() > 15) {
                activityLog.remove(activityLog.size() - 1);
            }
        }
    }

    public List<ActivityItem> getRecentActivities(int max) {
        synchronized (activityLog) {
            int limit = Math.min(max, activityLog.size());
            return new ArrayList<>(activityLog.subList(0, limit));
        }
    }

    public void refreshAll() {
        candidateManager.refreshFromDatabase();
        jobManager.refreshFromDatabase();
        notifyDataChanged();
    }

    public void notifyDataChanged() {
        Runnable fire = () -> {
            for (Runnable r : dataChangeListeners) {
                r.run();
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            fire.run();
        } else {
            SwingUtilities.invokeLater(fire);
        }
    }
}
