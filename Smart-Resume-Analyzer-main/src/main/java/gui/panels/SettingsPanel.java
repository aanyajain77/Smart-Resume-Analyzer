package gui.panels;

import database.DatabaseManager;
import database.SampleDataSeeder;
import gui.AppContext;
import gui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

/**
 * Settings, Sample Data Controls, and System Diagnostics screen.
 */
public class SettingsPanel extends JPanel {

    private final AppContext context;
    private final JLabel storageModeValue;
    private final JLabel countsValue;

    public SettingsPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        RoundedPanel infoCard = new RoundedPanel(14);
        infoCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 6, 8, 6);

        storageModeValue = Theme.mutedLabel("");
        storageModeValue.setFont(Theme.font(13));
        storageModeValue.setForeground(Theme.TEXT_MAIN);

        countsValue = Theme.mutedLabel("");
        countsValue.setFont(Theme.font(13));
        countsValue.setForeground(Theme.TEXT_MAIN);

        JLabel dbDirLabel = new JLabel(DatabaseManager.getDatabaseDirectory());
        dbDirLabel.setFont(Theme.font(13));
        dbDirLabel.setForeground(Theme.TEXT_MAIN);

        JLabel reportsDirLabel = new JLabel(new File("reports").getAbsolutePath());
        reportsDirLabel.setFont(Theme.font(13));
        reportsDirLabel.setForeground(Theme.TEXT_MAIN);

        JLabel resumesDirLabel = new JLabel(resolveResumesDirectory());
        resumesDirLabel.setFont(Theme.font(13));
        resumesDirLabel.setForeground(Theme.TEXT_MAIN);

        addRow(infoCard, gbc, 0, "Storage Engine", storageModeValue);
        addRow(infoCard, gbc, 1, "Database Directory", dbDirLabel);
        addRow(infoCard, gbc, 2, "Reports Directory", reportsDirLabel);
        addRow(infoCard, gbc, 3, "Sample Resumes", resumesDirLabel);
        addRow(infoCard, gbc, 4, "Loaded Records", countsValue);

        RoundedPanel actionsCard = new RoundedPanel(14);
        actionsCard.setLayout(new BorderLayout(0, 12));
        actionsCard.add(Theme.sectionTitle("Workspace & Sample Data Controls"), BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        btnRow.setOpaque(false);

        StyledButton reloadBtn = new StyledButton("Reload Data from Storage", StyledButton.Variant.PRIMARY);
        StyledButton resetSampleBtn = new StyledButton("Reset & Load Sample Data", StyledButton.Variant.LAVENDER);
        StyledButton openBulkBtn = new StyledButton("Bulk Resume Processing", StyledButton.Variant.SECONDARY);
        StyledButton openCsvBtn = new StyledButton("CSV Import & Export", StyledButton.Variant.SECONDARY);

        reloadBtn.addActionListener(e -> {
            context.refreshAll();
            Theme.showInfo(this, "Reloaded", "All candidates, jobs, and match history reloaded from storage.");
        });
        resetSampleBtn.addActionListener(e -> {
            if (!Theme.confirm(this, "Reset & Load Sample Data",
                    "Replace current candidates, jobs, and match history with the default sample dataset (8 candidates, 5 jobs, 10 match reports)?")) {
                return;
            }
            SampleDataSeeder.resetAndSeedSampleData();
            context.refreshAll();
            context.recordActivity(VectorIcon.Type.SETTINGS, "Sample dataset loaded (8 candidates, 5 jobs)");
            Theme.showInfo(this, "Sample Data Loaded", "Database reset with 8 candidates, 5 job listings, and 10 match reports.\nTip: Try uploading resume9_maya.txt or resume10_liam.txt from resumes/!");
        });
        openBulkBtn.addActionListener(e -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openBulkProcessing();
            }
        });
        openCsvBtn.addActionListener(e -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openCsvManagement();
            }
        });

        btnRow.add(reloadBtn);
        btnRow.add(resetSampleBtn);
        btnRow.add(openBulkBtn);
        btnRow.add(openCsvBtn);
        actionsCard.add(btnRow, BorderLayout.CENTER);

        JLabel tipLabel = Theme.mutedLabel("Sample resumes in resumes/ include 8 pre-loaded profiles plus 2 extra files (resume9_maya.txt, resume10_liam.txt) for testing Single & Bulk Upload.");
        actionsCard.add(tipLabel, BorderLayout.SOUTH);

        JPanel stack = new JPanel(new BorderLayout(0, 16));
        stack.setOpaque(false);
        stack.add(infoCard, BorderLayout.NORTH);
        stack.add(actionsCard, BorderLayout.CENTER);

        add(stack, BorderLayout.NORTH);

        context.addDataChangeListener(this::refresh);
        refresh();
    }

    private String resolveResumesDirectory() {
        File direct = new File("resumes");
        if (direct.exists()) return direct.getAbsolutePath();
        File nested = new File("Smart-Resume-Analyzer-main/resumes");
        if (nested.exists()) return nested.getAbsolutePath();
        return direct.getAbsolutePath();
    }

    private void refresh() {
        boolean sqlite = DatabaseManager.isSqliteDriverLoaded();
        storageModeValue.setText(sqlite
                ? "SQLite JDBC (database/smarthire.db)"
                : "Standalone Persistent File Store (database/*.txt)");
        countsValue.setText(String.format("%d candidate(s), %d job(s), %d saved match report(s)",
                context.getCandidateManager().getAllCandidates().size(),
                context.getJobManager().getAllJobs().size(),
                DatabaseManager.getAllMatchResults().size()));
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent value) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.25;
        panel.add(Theme.fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        panel.add(value, gbc);
    }
}
