package gui.panels;

import gui.AppContext;
import gui.components.*;
import model.Candidate;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/**
 * Resume Upload and Parsing screen with Single Resume Upload & Edit
 * plus an integrated tab for Multithreaded Bulk Resume Processing.
 */
public class ResumeUploadPanel extends JPanel {

    private final AppContext context;

    private final JTextField filePathField;
    private final JTextField nameField;
    private final JTextField emailField;
    private final JTextField phoneField;
    private final JTextField eduField;
    private final JTextField expField;
    private final JComboBox<String> statusBox;
    private final JTextField skillsField;
    private final JTextField projectsField;
    private final JTextField certsField;
    private final JTextArea rawTextArea;

    private final StyledButton processBtn;
    private final StyledButton saveBtn;
    private File selectedFile;
    private CardLayout subCards;
    private JPanel subContainer;
    private StyledButton singleTabBtn;
    private StyledButton bulkTabBtn;

    public ResumeUploadPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // Top Mode Switcher (Single Upload vs Bulk Processing)
        JPanel modeHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        modeHeader.setOpaque(false);

        subCards = new CardLayout();
        subContainer = new JPanel(subCards);
        subContainer.setOpaque(false);

        singleTabBtn = new StyledButton("Single Resume Upload & Parse", StyledButton.Variant.PRIMARY);
        bulkTabBtn = new StyledButton("Bulk Resume Processing (Multithreaded)", StyledButton.Variant.SECONDARY);

        singleTabBtn.addActionListener(e -> showSingleTab());
        bulkTabBtn.addActionListener(e -> showBulkTab());

        modeHeader.add(singleTabBtn);
        modeHeader.add(bulkTabBtn);

        // SINGLE UPLOAD VIEW
        JPanel singleView = new JPanel(new BorderLayout(0, 14));
        singleView.setOpaque(false);

        // File Picker Card
        RoundedPanel fileCard = new RoundedPanel(14);
        fileCard.setLayout(new BorderLayout(10, 0));

        filePathField = new JTextField();
        Theme.styleInput(filePathField);
        filePathField.setEditable(false);

        JPanel fileBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fileBtns.setOpaque(false);
        StyledButton browseBtn = new StyledButton("Browse Files", StyledButton.Variant.SECONDARY);
        processBtn = new StyledButton("Process Resume", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.UPLOAD, 14, Color.WHITE));
        processBtn.setEnabled(false);

        browseBtn.addActionListener(e -> browseResume());
        processBtn.addActionListener(e -> parseSelectedResume());

        fileBtns.add(browseBtn);
        fileBtns.add(processBtn);

        fileCard.add(Theme.fieldLabel("Resume File (TXT / PDF):"), BorderLayout.WEST);
        fileCard.add(filePathField, BorderLayout.CENTER);
        fileCard.add(fileBtns, BorderLayout.EAST);

        // Split: Left Editable Extracted Details, Right Raw Text Preview
        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        RoundedPanel formCard = new RoundedPanel(14);
        formCard.setLayout(new BorderLayout(0, 10));
        formCard.add(Theme.sectionTitle("Extracted Candidate Details (Editable)"), BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints fg = new GridBagConstraints();
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.insets = new Insets(5, 4, 5, 4);

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        eduField = new JTextField();
        expField = new JTextField("0.0");
        statusBox = new JComboBox<>(new String[]{"New", "Reviewed", "Shortlisted"});
        skillsField = new JTextField();
        projectsField = new JTextField();
        certsField = new JTextField();

        for (JTextField f : new JTextField[]{nameField, emailField, phoneField, eduField, expField, skillsField, projectsField, certsField}) {
            Theme.styleInput(f);
        }
        Theme.styleCombo(statusBox);

        addFormRow(formGrid, fg, 0, "Name *", nameField);
        addFormRow(formGrid, fg, 1, "Email *", emailField);
        addFormRow(formGrid, fg, 2, "Phone", phoneField);
        addFormRow(formGrid, fg, 3, "Education *", eduField);
        addFormRow(formGrid, fg, 4, "Experience (yrs) *", expField);
        addFormRow(formGrid, fg, 5, "Status", statusBox);
        addFormRow(formGrid, fg, 6, "Skills (comma-sep) *", skillsField);
        addFormRow(formGrid, fg, 7, "Projects (| sep)", projectsField);
        addFormRow(formGrid, fg, 8, "Certifications (| sep)", certsField);

        JPanel formFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        formFooter.setOpaque(false);
        StyledButton clearBtn = new StyledButton("Clear", StyledButton.Variant.SECONDARY);
        saveBtn = new StyledButton("Save Candidate", StyledButton.Variant.PRIMARY);
        clearBtn.addActionListener(e -> clearForm());
        saveBtn.addActionListener(e -> saveCandidate());
        formFooter.add(clearBtn);
        formFooter.add(saveBtn);

        formCard.add(new JScrollPane(formGrid) {{
            Theme.styleBorderlessScrollPane(this);
        }}, BorderLayout.CENTER);
        formCard.add(formFooter, BorderLayout.SOUTH);

        RoundedPanel previewCard = new RoundedPanel(14);
        previewCard.setLayout(new BorderLayout(0, 10));
        previewCard.add(Theme.sectionTitle("Raw Resume Text Preview"), BorderLayout.NORTH);
        rawTextArea = new JTextArea();
        rawTextArea.setEditable(false);
        Theme.styleTextArea(rawTextArea);
        JScrollPane previewScroll = new JScrollPane(rawTextArea);
        Theme.styleScrollPane(previewScroll);
        previewCard.add(previewScroll, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 16);
        split.add(formCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 0);
        split.add(previewCard, gbc);

        singleView.add(fileCard, BorderLayout.NORTH);
        singleView.add(split, BorderLayout.CENTER);

        BulkProcessingPanel bulkView = new BulkProcessingPanel(context);

        subContainer.add(singleView, "SINGLE");
        subContainer.add(bulkView, "BULK");

        add(modeHeader, BorderLayout.NORTH);
        add(subContainer, BorderLayout.CENTER);
    }

    public void showSingleTab() {
        singleTabBtn.setVariant(StyledButton.Variant.PRIMARY);
        bulkTabBtn.setVariant(StyledButton.Variant.SECONDARY);
        subCards.show(subContainer, "SINGLE");
    }

    public void showBulkTab() {
        singleTabBtn.setVariant(StyledButton.Variant.SECONDARY);
        bulkTabBtn.setVariant(StyledButton.Variant.PRIMARY);
        subCards.show(subContainer, "BULK");
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        panel.add(Theme.fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        panel.add(field, gbc);
    }

    private void browseResume() {
        File initial = new File("resumes").exists() ? new File("resumes")
                : (new File("Smart-Resume-Analyzer-main/resumes").exists() ? new File("Smart-Resume-Analyzer-main/resumes") : new File("."));
        JFileChooser fc = new JFileChooser(initial);
        fc.setFileFilter(new FileNameExtensionFilter("Resume Files (*.txt, *.pdf)", "txt", "pdf"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            filePathField.setText(selectedFile.getAbsolutePath());
            processBtn.setEnabled(true);
            parseSelectedResume();
        }
    }

    private void parseSelectedResume() {
        if (selectedFile == null || !selectedFile.exists()) {
            Theme.showError(this, "Invalid File", "Please choose an existing resume file.");
            return;
        }
        processBtn.setEnabled(false);

        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                Candidate c = context.getResumeParser().parse(selectedFile);
                String raw = context.getResumeParser().extractRawText(selectedFile);
                return new Object[]{c, raw};
            }

            @Override
            protected void done() {
                processBtn.setEnabled(true);
                try {
                    Object[] res = get();
                    Candidate c = (Candidate) res[0];
                    String raw = (String) res[1];

                    nameField.setText(c.getName());
                    emailField.setText(c.getEmail());
                    phoneField.setText(c.getPhone());
                    eduField.setText(c.getEducation());
                    expField.setText(String.valueOf(c.getExperienceYears()));
                    skillsField.setText(c.getSkillsCommaSeparated());
                    projectsField.setText(c.getProjectsJoined());
                    certsField.setText(c.getCertificationsJoined());
                    rawTextArea.setText(raw);
                    rawTextArea.setCaretPosition(0);
                } catch (Exception ex) {
                    Theme.showError(ResumeUploadPanel.this, "Parse Error", ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void saveCandidate() {
        try {
            String name = InputValidator.validateNonEmpty(nameField.getText(), "Name");
            String email = InputValidator.validateEmail(emailField.getText());
            String phone = InputValidator.validatePhone(phoneField.getText());
            String edu = InputValidator.validateNonEmpty(eduField.getText(), "Education");
            double exp;
            try {
                exp = Double.parseDouble(expField.getText().trim());
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException("Experience must be a valid decimal.");
            }
            InputValidator.validateExperience(exp);
            String skills = InputValidator.validateNonEmpty(skillsField.getText(), "Skills");

            Candidate c = new Candidate(
                    name, email, phone, edu, exp,
                    null, null, null,
                    selectedFile != null ? selectedFile.getAbsolutePath() : "Uploaded Resume"
            );
            c.setStatus(String.valueOf(statusBox.getSelectedItem()));
            c.setSkillsFromCommaSeparated(skills);
            c.setProjectsFromJoined(projectsField.getText());
            c.setCertificationsFromJoined(certsField.getText());

            int id = context.getCandidateManager().addCandidate(c);
            context.recordActivity(VectorIcon.Type.UPLOAD, "Parsed & saved resume: " + name);
            context.notifyDataChanged();
            Theme.showInfo(this, "Candidate Saved", "Candidate '" + name + "' saved with ID #" + id + ".");
        } catch (Exception ex) {
            Theme.showError(this, "Save Failed", ex.getMessage());
        }
    }

    private void clearForm() {
        selectedFile = null;
        filePathField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        eduField.setText("");
        expField.setText("0.0");
        skillsField.setText("");
        projectsField.setText("");
        certsField.setText("");
        rawTextArea.setText("");
        processBtn.setEnabled(false);
    }
}
