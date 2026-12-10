package gui.panels;

import database.DatabaseManager;
import gui.AppContext;
import gui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

/**
 * Settings and System Diagnostics screen.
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

        addRow(infoCard, gbc, 0, "Storage Engine", storageModeValue);
        addRow(infoCard, gbc, 1, "Database Directory", dbDirLabel);
        addRow(infoCard, gbc, 2, "Reports Directory", reportsDirLabel);
        addRow(infoCard, gbc, 3, "Loaded Records", countsValue);

        RoundedPanel actionsCard = new RoundedPanel(14);
        actionsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        StyledButton reloadBtn = new StyledButton("Reload Data from Storage", StyledButton.Variant.PRIMARY);
        StyledButton openBulkBtn = new StyledButton("Open Bulk Resume Processing", StyledButton.Variant.LAVENDER);
        StyledButton openCsvBtn = new StyledButton("Open CSV Import & Export", StyledButton.Variant.SECONDARY);

        reloadBtn.addActionListener(e -> {
            context.refreshAll();
            Theme.showInfo(this, "Reloaded", "All candidates, jobs, and match history reloaded from storage.");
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

        actionsCard.add(reloadBtn);
        actionsCard.add(openBulkBtn);
        actionsCard.add(openCsvBtn);

        JPanel stack = new JPanel(new BorderLayout(0, 16));
        stack.setOpaque(false);
        stack.add(infoCard, BorderLayout.NORTH);
        stack.add(actionsCard, BorderLayout.CENTER);

        add(stack, BorderLayout.NORTH);

        context.addDataChangeListener(this::refresh);
        refresh();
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
