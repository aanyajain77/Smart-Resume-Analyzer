package gui.panels;

import exceptions.CandidateNotFoundException;
import gui.AppContext;
import gui.components.*;
import model.Candidate;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Candidate Management screen covering Console Options 1B, 2, 3, 4, and 5.
 */
public class CandidatePanel extends JPanel {

    private final AppContext context;
    private final SearchField searchField;
    private final JComboBox<String> searchModeCombo;
    private final JComboBox<String> sortCombo;
    private final DefaultTableModel tableModel;
    private final StyledTable table;

    public CandidatePanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // Toolbar Card
        RoundedPanel toolbar = new RoundedPanel(14);
        toolbar.setLayout(new BorderLayout(12, 10));
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);

        searchField = new SearchField("Search by name, email, or ID...");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.getTextField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        searchModeCombo = new JComboBox<>(new String[]{"All Fields", "By Name (Iterator)", "By Email (HashMap)", "By ID (HashMap)"});
        Theme.styleCombo(searchModeCombo);
        searchModeCombo.setPreferredSize(new Dimension(150, 34));
        searchModeCombo.addActionListener(e -> reloadTable());

        sortCombo = new JComboBox<>(new String[]{"Sort: ID Order", "Sort: Experience (High-Low)", "Sort: Name (A-Z)"});
        Theme.styleCombo(sortCombo);
        sortCombo.setPreferredSize(new Dimension(180, 34));
        sortCombo.addActionListener(e -> reloadTable());

        leftControls.add(searchField);
        leftControls.add(searchModeCombo);
        leftControls.add(sortCombo);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        StyledButton addBtn = new StyledButton("Add Candidate", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.PLUS, 14, Color.WHITE));
        StyledButton uploadBtn = new StyledButton("Upload Resume", StyledButton.Variant.LAVENDER,
                new VectorIcon(VectorIcon.Type.UPLOAD, 14, Theme.PRIMARY));
        StyledButton viewBtn = new StyledButton("Details", StyledButton.Variant.SECONDARY);
        StyledButton editBtn = new StyledButton("Edit", StyledButton.Variant.SECONDARY);
        StyledButton deleteBtn = new StyledButton("Delete", StyledButton.Variant.DANGER);

        addBtn.addActionListener(e -> openCandidateDialog(null));
        uploadBtn.addActionListener(e -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openPage(AppContext.PAGE_UPLOAD);
            }
        });
        viewBtn.addActionListener(e -> viewSelectedCandidate());
        editBtn.addActionListener(e -> editSelectedCandidate());
        deleteBtn.addActionListener(e -> deleteSelectedCandidate());

        rightActions.add(addBtn);
        rightActions.add(uploadBtn);
        rightActions.add(viewBtn);
        rightActions.add(editBtn);
        rightActions.add(deleteBtn);

        toolbar.add(leftControls, BorderLayout.WEST);
        toolbar.add(rightActions, BorderLayout.EAST);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(14);
        tableCard.setLayout(new BorderLayout(0, 8));

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone", "Experience", "Education", "Skills", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setPreferredWidth(85);
        table.getColumnModel().getColumn(5).setPreferredWidth(170);
        table.getColumnModel().getColumn(6).setPreferredWidth(230);
        table.getColumnModel().getColumn(7).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setCellRenderer(new StyledTable.SkillChipsRenderer(3));
        table.getColumnModel().getColumn(7).setCellRenderer(new StyledTable.StatusBadgeRenderer());

        JScrollPane scroll = new JScrollPane(table);
        Theme.styleBorderlessScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(toolbar, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        context.addDataChangeListener(this::reloadTable);
        reloadTable();
    }

    public void setSearchQuery(String query) {
        searchModeCombo.setSelectedIndex(0);
        searchField.setText(query != null ? query : "");
        reloadTable();
    }

    private void reloadTable() {
        List<Candidate> baseList = switch (sortCombo.getSelectedIndex()) {
            case 1 -> context.getCandidateManager().getCandidatesSortedByExperience();
            case 2 -> context.getCandidateManager().getCandidatesSortedByName();
            default -> context.getCandidateManager().getCandidatesSortedById();
        };

        String query = searchField.getText().trim();
        List<Candidate> filtered;
        if (query.isEmpty()) {
            filtered = baseList;
        } else {
            int mode = searchModeCombo.getSelectedIndex();
            if (mode == 1) {
                filtered = context.getCandidateManager().searchByName(query);
            } else if (mode == 2) {
                Candidate match = context.getCandidateManager().searchByEmail(query);
                filtered = match != null ? List.of(match) : List.of();
            } else if (mode == 3) {
                try {
                    int id = Integer.parseInt(query);
                    Candidate match = context.getCandidateManager().searchById(id);
                    filtered = List.of(match);
                } catch (Exception ex) {
                    filtered = List.of();
                }
            } else {
                String lower = query.toLowerCase();
                filtered = baseList.stream().filter(c ->
                        String.valueOf(c.getCandidateId()).equals(lower)
                                || c.getName().toLowerCase().contains(lower)
                                || c.getEmail().toLowerCase().contains(lower)
                                || c.getSkillsCommaSeparated().toLowerCase().contains(lower)
                                || c.getEducation().toLowerCase().contains(lower)
                                || c.getStatus().toLowerCase().contains(lower)
                ).toList();
            }
        }

        tableModel.setRowCount(0);
        for (Candidate c : filtered) {
            tableModel.addRow(new Object[]{
                    c.getCandidateId(),
                    c.getName(),
                    c.getEmail(),
                    c.getPhone().isEmpty() ? "-" : c.getPhone(),
                    String.format("%.1f yrs", c.getExperienceYears()),
                    c.getEducation(),
                    c.getSkillsCommaSeparated(),
                    c.getStatus()
            });
        }
    }

    private Candidate getSelectedCandidate() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.showInfo(this, "No Selection", "Please select a candidate row from the table first.");
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            return context.getCandidateManager().searchById(id);
        } catch (CandidateNotFoundException ex) {
            Theme.showError(this, "Not Found", ex.getMessage());
            return null;
        }
    }

    private void viewSelectedCandidate() {
        Candidate c = getSelectedCandidate();
        if (c == null) return;

        JTextArea area = new JTextArea(
                "Candidate ID   : #" + c.getCandidateId() + "\n" +
                "Name           : " + c.getName() + "\n" +
                "Email          : " + c.getEmail() + "\n" +
                "Phone          : " + (c.getPhone().isEmpty() ? "N/A" : c.getPhone()) + "\n" +
                "Status         : " + c.getStatus() + "\n" +
                "Experience     : " + String.format("%.1f years", c.getExperienceYears()) + "\n" +
                "Education      : " + c.getEducation() + "\n" +
                "Skills         : " + c.getSkillsCommaSeparated() + "\n" +
                "Projects       : " + (c.getProjects().isEmpty() ? "None" : c.getProjectsJoined()) + "\n" +
                "Certifications : " + (c.getCertifications().isEmpty() ? "None" : c.getCertificationsJoined()) + "\n" +
                "Resume File    : " + (c.getResumePath().isEmpty() ? "None" : c.getResumePath())
        );
        area.setEditable(false);
        Theme.styleTextArea(area);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(540, 300));
        Theme.styleScrollPane(sp);
        JOptionPane.showMessageDialog(this, sp, "Candidate Profile - " + c.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    private void editSelectedCandidate() {
        Candidate c = getSelectedCandidate();
        if (c != null) {
            openCandidateDialog(c);
        }
    }

    private void deleteSelectedCandidate() {
        Candidate c = getSelectedCandidate();
        if (c == null) return;
        if (!Theme.confirm(this, "Confirm Delete",
                "Are you sure you want to permanently delete '" + c.getName() + "' (ID #" + c.getCandidateId() + ")?")) {
            return;
        }
        try {
            context.getCandidateManager().deleteCandidate(c.getCandidateId());
            context.recordActivity(VectorIcon.Type.USERS, "Deleted candidate: " + c.getName());
            context.notifyDataChanged();
        } catch (Exception ex) {
            Theme.showError(this, "Delete Failed", ex.getMessage());
        }
    }

    private void openCandidateDialog(Candidate existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Update Candidate #" + existing.getCandidateId() : "Add New Candidate", true);
        dialog.setSize(520, 560);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Theme.BG_CARD);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_CARD);
        form.setBorder(new EmptyBorder(18, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        JTextField nameField = new JTextField(isEdit ? existing.getName() : "");
        JTextField emailField = new JTextField(isEdit ? existing.getEmail() : "");
        JTextField phoneField = new JTextField(isEdit ? existing.getPhone() : "");
        JTextField eduField = new JTextField(isEdit ? existing.getEducation() : "");
        JTextField expField = new JTextField(isEdit ? String.valueOf(existing.getExperienceYears()) : "0.0");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"New", "Reviewed", "Shortlisted", "Rejected"});
        if (isEdit) statusBox.setSelectedItem(existing.getStatus());
        JTextField skillsField = new JTextField(isEdit ? existing.getSkillsCommaSeparated() : "");
        JTextField projectsField = new JTextField(isEdit ? existing.getProjectsJoined() : "");
        JTextField certsField = new JTextField(isEdit ? existing.getCertificationsJoined() : "");

        for (JTextField f : new JTextField[]{nameField, emailField, phoneField, eduField, expField, skillsField, projectsField, certsField}) {
            Theme.styleInput(f);
        }
        Theme.styleCombo(statusBox);

        addRow(form, gbc, 0, "Full Name *", nameField);
        addRow(form, gbc, 1, "Email *", emailField);
        addRow(form, gbc, 2, "Phone", phoneField);
        addRow(form, gbc, 3, "Education *", eduField);
        addRow(form, gbc, 4, "Experience (years) *", expField);
        addRow(form, gbc, 5, "Status", statusBox);
        addRow(form, gbc, 6, "Skills (comma-separated) *", skillsField);
        addRow(form, gbc, 7, "Projects (| separated)", projectsField);
        addRow(form, gbc, 8, "Certifications (| separated)", certsField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        actions.setBackground(Theme.BG_MAIN);
        actions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        StyledButton cancelBtn = new StyledButton("Cancel", StyledButton.Variant.SECONDARY);
        StyledButton saveBtn = new StyledButton(isEdit ? "Save Changes" : "Add Candidate", StyledButton.Variant.PRIMARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String name = InputValidator.validateNonEmpty(nameField.getText(), "Name");
                String email = InputValidator.validateEmail(emailField.getText());
                String phone = InputValidator.validatePhone(phoneField.getText());
                String edu = InputValidator.validateNonEmpty(eduField.getText(), "Education");
                double exp;
                try {
                    exp = Double.parseDouble(expField.getText().trim());
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Experience must be a valid decimal number.");
                }
                InputValidator.validateExperience(exp);
                String skills = InputValidator.validateNonEmpty(skillsField.getText(), "Technical Skills");
                String status = String.valueOf(statusBox.getSelectedItem());

                if (isEdit) {
                    existing.setName(name);
                    existing.setEmail(email);
                    existing.setPhone(phone);
                    existing.setEducation(edu);
                    existing.setExperienceYears(exp);
                    existing.setStatus(status);
                    existing.setSkillsFromCommaSeparated(skills);
                    existing.setProjectsFromJoined(projectsField.getText());
                    existing.setCertificationsFromJoined(certsField.getText());
                    context.getCandidateManager().updateCandidate(existing);
                    context.recordActivity(VectorIcon.Type.USERS, "Updated candidate: " + name);
                } else {
                    Candidate c = new Candidate(name, email, phone, edu, exp, null, null, null, "Manual Entry");
                    c.setStatus(status);
                    c.setSkillsFromCommaSeparated(skills);
                    c.setProjectsFromJoined(projectsField.getText());
                    c.setCertificationsFromJoined(certsField.getText());
                    context.getCandidateManager().addCandidate(c);
                    context.recordActivity(VectorIcon.Type.PLUS, "Added candidate: " + name);
                }
                context.notifyDataChanged();
                dialog.dispose();
            } catch (Exception ex) {
                Theme.showError(dialog, "Validation Error", ex.getMessage());
            }
        });

        actions.add(cancelBtn);
        actions.add(saveBtn);

        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        form.add(Theme.fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        form.add(field, gbc);
    }
}
