package gui.panels;

import gui.AppContext;
import gui.components.*;
import model.Candidate;
import multithreading.ResumeProcessor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bulk Resume Processing screen backed by the Producer-Consumer ResumeProcessor
 * running inside a SwingWorker so the GUI stays responsive.
 */
public class BulkProcessingPanel extends JPanel {

    private final AppContext context;
    private final List<File> selectedFiles = new ArrayList<>();

    private final JLabel selectedSummaryLabel;
    private final JProgressBar progressBar;
    private final JLabel statusLabel;
    private final DefaultListModel<String> successListModel = new DefaultListModel<>();
    private final DefaultListModel<String> failedListModel = new DefaultListModel<>();
    private final DefaultTableModel extractedTableModel;
    private final JTextArea logArea;
    private final StyledButton startBtn;
    private final StyledButton selectFilesBtn;
    private final StyledButton selectFolderBtn;

    public BulkProcessingPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        // Top Control Card
        RoundedPanel topCard = new RoundedPanel(14);
        topCard.setLayout(new BorderLayout(12, 10));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        selectFilesBtn = new StyledButton("Select Resume Files", StyledButton.Variant.SECONDARY);
        selectFolderBtn = new StyledButton("Select Folder (e.g. resumes)", StyledButton.Variant.SECONDARY);
        startBtn = new StyledButton("Process Multiple Resumes", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.UPLOAD, 14, Color.WHITE));

        selectedSummaryLabel = Theme.mutedLabel("No files selected yet.");

        selectFilesBtn.addActionListener(e -> chooseFiles());
        selectFolderBtn.addActionListener(e -> chooseFolder());
        startBtn.addActionListener(e -> startProcessing());

        btnRow.add(selectFilesBtn);
        btnRow.add(selectFolderBtn);
        btnRow.add(startBtn);
        btnRow.add(selectedSummaryLabel);

        JPanel progressPanel = new JPanel(new BorderLayout(10, 6));
        progressPanel.setOpaque(false);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(Theme.PRIMARY);
        progressBar.setBackground(Theme.LAVENDER);
        progressBar.setPreferredSize(new Dimension(400, 20));

        statusLabel = Theme.mutedLabel("Ready for multithreaded Producer-Consumer batch processing.");
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(statusLabel, BorderLayout.SOUTH);

        topCard.add(btnRow, BorderLayout.NORTH);
        topCard.add(progressPanel, BorderLayout.CENTER);

        // Middle Split: Success & Failed Lists + Live Thread Log
        JPanel listsGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        listsGrid.setOpaque(false);

        JList<String> successList = new JList<>(successListModel);
        successList.setFont(Theme.font(12));
        successList.setForeground(Theme.SUCCESS);
        RoundedPanel successCard = wrapListCard("Successful Files", successList);

        JList<String> failedList = new JList<>(failedListModel);
        failedList.setFont(Theme.font(12));
        failedList.setForeground(Theme.ERROR);
        RoundedPanel failedCard = wrapListCard("Skipped / Failed Files", failedList);

        logArea = new JTextArea();
        logArea.setEditable(false);
        Theme.styleTextArea(logArea);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        RoundedPanel logCard = new RoundedPanel(14);
        logCard.setLayout(new BorderLayout(0, 8));
        logCard.add(Theme.sectionTitle("Pipeline Thread Log"), BorderLayout.NORTH);
        JScrollPane logScroll = new JScrollPane(logArea);
        Theme.styleScrollPane(logScroll);
        logCard.add(logScroll, BorderLayout.CENTER);

        listsGrid.add(successCard);
        listsGrid.add(failedCard);
        listsGrid.add(logCard);
        listsGrid.setPreferredSize(new Dimension(700, 190));

        // Bottom Card: Extracted Candidates Table
        RoundedPanel extractedCard = new RoundedPanel(14);
        extractedCard.setLayout(new BorderLayout(0, 8));
        extractedCard.add(Theme.sectionTitle("Extracted & Saved Candidates"), BorderLayout.NORTH);

        extractedTableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Experience", "Education", "Skills"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        StyledTable extractedTable = new StyledTable(extractedTableModel);
        extractedTable.getColumnModel().getColumn(5).setCellRenderer(new StyledTable.SkillChipsRenderer(3));
        JScrollPane tableScroll = new JScrollPane(extractedTable);
        Theme.styleBorderlessScrollPane(tableScroll);
        extractedCard.add(tableScroll, BorderLayout.CENTER);

        JPanel centerStack = new JPanel(new BorderLayout(0, 14));
        centerStack.setOpaque(false);
        centerStack.add(listsGrid, BorderLayout.NORTH);
        centerStack.add(extractedCard, BorderLayout.CENTER);

        add(topCard, BorderLayout.NORTH);
        add(centerStack, BorderLayout.CENTER);
    }

    private RoundedPanel wrapListCard(String title, JList<String> list) {
        RoundedPanel card = new RoundedPanel(14);
        card.setLayout(new BorderLayout(0, 8));
        card.add(Theme.sectionTitle(title), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(list);
        Theme.styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void chooseFiles() {
        File initial = new File("resumes").exists() ? new File("resumes")
                : (new File("Smart-Resume-Analyzer-main/resumes").exists() ? new File("Smart-Resume-Analyzer-main/resumes") : new File("."));
        JFileChooser fc = new JFileChooser(initial);
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new FileNameExtensionFilter("Resume Files (*.txt, *.pdf)", "txt", "pdf"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFiles.clear();
            Collections.addAll(selectedFiles, fc.getSelectedFiles());
            selectedSummaryLabel.setText(selectedFiles.size() + " file(s) selected.");
        }
    }

    private void chooseFolder() {
        File initial = new File("resumes").exists() ? new File("resumes")
                : (new File("Smart-Resume-Analyzer-main/resumes").exists() ? new File("Smart-Resume-Analyzer-main/resumes") : new File("."));
        JFileChooser fc = new JFileChooser(initial);
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dir = fc.getSelectedFile();
            File[] found = dir.listFiles((d, name) -> {
                String n = name.toLowerCase();
                return n.endsWith(".txt") || n.endsWith(".pdf");
            });
            selectedFiles.clear();
            if (found != null) {
                Collections.addAll(selectedFiles, found);
            }
            selectedSummaryLabel.setText(selectedFiles.size() + " resume file(s) found in " + dir.getName());
        }
    }

    private void startProcessing() {
        if (selectedFiles.isEmpty()) {
            Theme.showInfo(this, "No Files Selected", "Please select resume files or a folder first.");
            return;
        }

        successListModel.clear();
        failedListModel.clear();
        extractedTableModel.setRowCount(0);
        logArea.setText("");
        progressBar.setValue(0);
        setControlsEnabled(false);

        List<File> batch = new ArrayList<>(selectedFiles);
        int total = batch.size();
        AtomicInteger completed = new AtomicInteger(0);
        statusLabel.setText("Processing " + total + " file(s) across Producer + 2 Consumer threads...");

        SwingWorker<List<Candidate>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Candidate> doInBackground() {
                ResumeProcessor processor = new ResumeProcessor(5);
                return processor.processBatch(batch, new ResumeProcessor.BatchProgressListener() {
                    @Override
                    public void onFileStarted(File file, int consumerId) {
                        SwingUtilities.invokeLater(() ->
                                statusLabel.setText("Consumer-" + consumerId + " processing " + file.getName() + "..."));
                    }

                    @Override
                    public void onFileSucceeded(File file, Candidate candidate) {
                        int done = completed.incrementAndGet();
                        SwingUtilities.invokeLater(() -> {
                            successListModel.addElement(file.getName() + " -> " + candidate.getName());
                            extractedTableModel.addRow(new Object[]{
                                    candidate.getCandidateId(),
                                    candidate.getName(),
                                    candidate.getEmail(),
                                    String.format("%.1f yrs", candidate.getExperienceYears()),
                                    candidate.getEducation(),
                                    candidate.getSkillsCommaSeparated()
                            });
                            progressBar.setValue((int) Math.round((done * 100.0) / total));
                        });
                    }

                    @Override
                    public void onFileSkippedOrFailed(File file, String reason, boolean isDuplicate) {
                        int done = completed.incrementAndGet();
                        SwingUtilities.invokeLater(() -> {
                            String prefix = isDuplicate ? "[SKIP] " : "[FAIL] ";
                            failedListModel.addElement(prefix + file.getName() + " (" + reason + ")");
                            progressBar.setValue((int) Math.round((done * 100.0) / total));
                        });
                    }

                    @Override
                    public void onLog(String message) {
                        SwingUtilities.invokeLater(() -> {
                            logArea.append(message + "\n");
                            logArea.setCaretPosition(logArea.getDocument().getLength());
                        });
                    }
                });
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    List<Candidate> saved = get();
                    progressBar.setValue(100);
                    statusLabel.setText("Completed: " + saved.size() + " new candidate(s) saved, "
                            + failedListModel.getSize() + " skipped/failed.");
                    context.recordActivity(VectorIcon.Type.UPLOAD,
                            batch.size() + " resumes processed (" + saved.size() + " added)");
                    context.refreshAll();
                } catch (Exception ex) {
                    statusLabel.setText("Bulk processing error: " + ex.getMessage());
                    Theme.showError(BulkProcessingPanel.this, "Processing Error", ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        startBtn.setEnabled(enabled);
        selectFilesBtn.setEnabled(enabled);
        selectFolderBtn.setEnabled(enabled);
    }
}
