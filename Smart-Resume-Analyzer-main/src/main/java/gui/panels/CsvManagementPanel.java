package gui.panels;

import database.DatabaseManager;
import exceptions.DuplicateCandidateException;
import gui.AppContext;
import gui.components.*;
import model.Candidate;
import model.MatchResult;
import report.ReportGenerator;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV Import and Export management screen backed by ReportGenerator and InputValidator.
 */
public class CsvManagementPanel extends JPanel {

    private final AppContext context;
    private final JTextField csvPathField;
    private final DefaultTableModel previewModel;
    private final JTextArea importLogArea;
    private final StyledButton importBtn;
    private File selectedCsv;
    private List<Candidate> parsedCandidates = new ArrayList<>();

    public CsvManagementPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        // Import Card
        RoundedPanel importCard = new RoundedPanel(14);
        importCard.setLayout(new BorderLayout(10, 10));
        importCard.add(Theme.sectionTitle("Import Candidates from CSV"), BorderLayout.NORTH);

        JPanel fileRow = new JPanel(new BorderLayout(10, 0));
        fileRow.setOpaque(false);

        csvPathField = new JTextField();
        Theme.styleInput(csvPathField);
        csvPathField.setEditable(false);

        JPanel fileBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fileBtns.setOpaque(false);
        StyledButton browseBtn = new StyledButton("Browse CSV", StyledButton.Variant.SECONDARY);
        importBtn = new StyledButton("Validate & Import", StyledButton.Variant.PRIMARY);
        importBtn.setEnabled(false);

        browseBtn.addActionListener(e -> browseCsv());
        importBtn.addActionListener(e -> importParsedCandidates());

        fileBtns.add(browseBtn);
        fileBtns.add(importBtn);

        fileRow.add(Theme.fieldLabel("CSV File:"), BorderLayout.WEST);
        fileRow.add(csvPathField, BorderLayout.CENTER);
        fileRow.add(fileBtns, BorderLayout.EAST);
        importCard.add(fileRow, BorderLayout.CENTER);

        // Export Card
        RoundedPanel exportCard = new RoundedPanel(14);
        exportCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
        exportCard.add(Theme.sectionTitle("Export Data to CSV:"));

        StyledButton exportCandBtn = new StyledButton("Export Candidates CSV", StyledButton.Variant.LAVENDER);
        StyledButton exportMatchBtn = new StyledButton("Export Matching Reports CSV", StyledButton.Variant.LAVENDER);
        StyledButton exportBothBtn = new StyledButton("Export Both", StyledButton.Variant.PRIMARY);

        exportCandBtn.addActionListener(e -> exportCandidates());
        exportMatchBtn.addActionListener(e -> exportMatches());
        exportBothBtn.addActionListener(e -> exportBoth());

        exportCard.add(exportCandBtn);
        exportCard.add(exportMatchBtn);
        exportCard.add(exportBothBtn);

        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setOpaque(false);
        topStack.add(importCard, BorderLayout.NORTH);
        topStack.add(exportCard, BorderLayout.CENTER);

        // Preview & Results Split
        JPanel bottomSplit = new JPanel(new GridBagLayout());
        bottomSplit.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        RoundedPanel previewCard = new RoundedPanel(14);
        previewCard.setLayout(new BorderLayout(0, 8));
        previewCard.add(Theme.sectionTitle("CSV Preview & Validation"), BorderLayout.NORTH);
        previewModel = new DefaultTableModel(new String[]{"Name", "Email", "Exp (yrs)", "Education", "Skills", "Validation"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        StyledTable previewTable = new StyledTable(previewModel);
        previewTable.getColumnModel().getColumn(5).setCellRenderer(new StyledTable.StatusBadgeRenderer());
        JScrollPane tableScroll = new JScrollPane(previewTable);
        Theme.styleBorderlessScrollPane(tableScroll);
        previewCard.add(tableScroll, BorderLayout.CENTER);

        RoundedPanel logCard = new RoundedPanel(14);
        logCard.setLayout(new BorderLayout(0, 8));
        logCard.add(Theme.sectionTitle("Import / Export Results"), BorderLayout.NORTH);
        importLogArea = new JTextArea();
        importLogArea.setEditable(false);
        Theme.styleTextArea(importLogArea);
        JScrollPane logScroll = new JScrollPane(importLogArea);
        Theme.styleScrollPane(logScroll);
        logCard.add(logScroll, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, 0, 0, 14);
        bottomSplit.add(previewCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 0, 0);
        bottomSplit.add(logCard, gbc);

        add(topStack, BorderLayout.NORTH);
        add(bottomSplit, BorderLayout.CENTER);
    }

    private void browseCsv() {
        File initial = new File("reports").exists() ? new File("reports")
                : (new File("Smart-Resume-Analyzer-main/reports").exists() ? new File("Smart-Resume-Analyzer-main/reports") : new File("."));
        JFileChooser fc = new JFileChooser(initial);
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedCsv = fc.getSelectedFile();
            csvPathField.setText(selectedCsv.getAbsolutePath());
            loadCsvPreview();
        }
    }

    private void loadCsvPreview() {
        previewModel.setRowCount(0);
        importLogArea.setText("");
        try {
            parsedCandidates = ReportGenerator.importCandidatesFromCsv(selectedCsv);
            for (Candidate c : parsedCandidates) {
                String validationStatus = validateCandidateRow(c);
                previewModel.addRow(new Object[]{
                        c.getName(),
                        c.getEmail(),
                        String.format("%.1f", c.getExperienceYears()),
                        c.getEducation(),
                        c.getSkillsCommaSeparated(),
                        validationStatus
                });
            }
            importBtn.setEnabled(!parsedCandidates.isEmpty());
            importLogArea.append("Loaded " + parsedCandidates.size() + " candidate row(s) from " + selectedCsv.getName() + "\n");
        } catch (Exception ex) {
            importBtn.setEnabled(false);
            Theme.showError(this, "CSV Read Error", ex.getMessage());
        }
    }

    private String validateCandidateRow(Candidate c) {
        try {
            InputValidator.validateNonEmpty(c.getName(), "Name");
            InputValidator.validateEmail(c.getEmail());
            InputValidator.validateExperience(c.getExperienceYears());
            if (DatabaseManager.candidateExistsByEmail(c.getEmail())) {
                return "Duplicate";
            }
            return "Valid";
        } catch (Exception ex) {
            return "Invalid: " + ex.getMessage();
        }
    }

    private void importParsedCandidates() {
        if (parsedCandidates.isEmpty()) return;

        int importedCount = 0;
        int skippedCount = 0;
        int errorCount = 0;

        for (Candidate c : parsedCandidates) {
            try {
                InputValidator.validateNonEmpty(c.getName(), "Name");
                InputValidator.validateEmail(c.getEmail());
                InputValidator.validateExperience(c.getExperienceYears());
                context.getCandidateManager().addCandidate(c);
                importedCount++;
                importLogArea.append("[OK] Imported: " + c.getName() + " (" + c.getEmail() + ")\n");
            } catch (DuplicateCandidateException dup) {
                skippedCount++;
                importLogArea.append("[SKIP] Duplicate: " + c.getName() + " (" + c.getEmail() + ")\n");
            } catch (Exception ex) {
                errorCount++;
                importLogArea.append("[ERROR] " + c.getName() + ": " + ex.getMessage() + "\n");
            }
        }

        importLogArea.append(String.format("\nSummary: %d imported, %d duplicate(s) skipped, %d invalid.\n",
                importedCount, skippedCount, errorCount));
        context.recordActivity(VectorIcon.Type.REPORTS,
                "CSV import: " + importedCount + " imported, " + skippedCount + " skipped");
        context.refreshAll();
        loadCsvPreview();
    }

    private void exportCandidates() {
        String target = chooseSavePath("candidates_export.csv");
        if (target == null) return;
        try {
            List<Candidate> candidates = context.getCandidateManager().getAllCandidates();
            String path = ReportGenerator.exportCandidatesToCsv(candidates, target);
            String abs = new File(path).getAbsolutePath();
            importLogArea.append("[EXPORTED] Candidates CSV -> " + abs + "\n");
            context.recordActivity(VectorIcon.Type.REPORTS, "Exported candidates CSV");
            Theme.showInfo(this, "Export Successful", "Candidates exported to:\n" + abs);
        } catch (Exception ex) {
            Theme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private void exportMatches() {
        String target = chooseSavePath("matching_results_export.csv");
        if (target == null) return;
        try {
            List<MatchResult> matches = DatabaseManager.getAllMatchResults();
            String path = ReportGenerator.exportMatchResultsToCsv(matches, target);
            String abs = new File(path).getAbsolutePath();
            importLogArea.append("[EXPORTED] Matching Results CSV -> " + abs + "\n");
            context.recordActivity(VectorIcon.Type.REPORTS, "Exported matching results CSV");
            Theme.showInfo(this, "Export Successful", "Matching reports exported to:\n" + abs);
        } catch (Exception ex) {
            Theme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private void exportBoth() {
        try {
            String f1 = ReportGenerator.exportCandidatesToCsv(context.getCandidateManager().getAllCandidates(), null);
            String f2 = ReportGenerator.exportMatchResultsToCsv(DatabaseManager.getAllMatchResults(), null);
            String abs1 = new File(f1).getAbsolutePath();
            String abs2 = new File(f2).getAbsolutePath();
            importLogArea.append("[EXPORTED] " + abs1 + "\n[EXPORTED] " + abs2 + "\n");
            context.recordActivity(VectorIcon.Type.REPORTS, "Exported candidates & reports CSV");
            Theme.showInfo(this, "Export Successful", "Files saved:\n- " + abs1 + "\n- " + abs2);
        } catch (Exception ex) {
            Theme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private String chooseSavePath(String defaultName) {
        File initial = new File("reports").exists() ? new File("reports")
                : (new File("Smart-Resume-Analyzer-main/reports").exists() ? new File("Smart-Resume-Analyzer-main/reports") : new File("."));
        JFileChooser fc = new JFileChooser(initial);
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile().getAbsolutePath();
        }
        return null;
    }
}
