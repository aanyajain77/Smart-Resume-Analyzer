package gui.panels;

import exceptions.CandidateNotFoundException;
import gui.AppContext;
import gui.components.*;
import model.Candidate;
import model.Job;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Candidate Management screen covering Console Options 1B, 2, 3, 4, and 5.
 */
public class CandidatePanel extends JPanel {

    private final AppContext context;
    private final SearchField searchField;
    private final JComboBox<String> searchModeCombo;
    private final JComboBox<String> statusFilterCombo;
    private final JComboBox<String> sortCombo;
    private final DefaultTableModel tableModel;
    private final StyledTable table;
    private final JLabel countLabel;

    public CandidatePanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // 2-row Toolbar Card so controls never overflow on 1120px+ screens
        RoundedPanel toolbar = new RoundedPanel(14);
        toolbar.setLayout(new BorderLayout(0, 10));
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);

        searchField = new SearchField("Search by name, email, skills, or ID...");
        searchField.setPreferredSize(new Dimension(250, 34));
        searchField.getTextField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        searchModeCombo = new JComboBox<>(new String[]{"All Fields", "By Name (Iterator)", "By Email (HashMap)", "By ID (HashMap)"});
        Theme.styleCombo(searchModeCombo);
        searchModeCombo.setPreferredSize(new Dimension(155, 34));
        searchModeCombo.addActionListener(e -> reloadTable());

        statusFilterCombo = new JComboBox<>(new String[]{"All Statuses", "Shortlisted", "Reviewed", "New", "Rejected"});
        Theme.styleCombo(statusFilterCombo);
        statusFilterCombo.setPreferredSize(new Dimension(130, 34));
        statusFilterCombo.addActionListener(e -> reloadTable());

        sortCombo = new JComboBox<>(new String[]{"Sort: ID Order", "Sort: Experience (High-Low)", "Sort: Name (A-Z)"});
        Theme.styleCombo(sortCombo);
        sortCombo.setPreferredSize(new Dimension(190, 34));
        sortCombo.addActionListener(e -> reloadTable());

        filterRow.add(searchField);
        filterRow.add(searchModeCombo);
        filterRow.add(statusFilterCombo);
        filterRow.add(sortCombo);

        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setOpaque(false);

        countLabel = Theme.mutedLabel("0 candidates");
        countLabel.setBorder(new EmptyBorder(0, 4, 0, 0));

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        StyledButton addBtn = new StyledButton("Add Candidate", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.PLUS, 14, Color.WHITE));
        StyledButton uploadBtn = new StyledButton("Upload Resume", StyledButton.Variant.LAVENDER,
                new VectorIcon(VectorIcon.Type.UPLOAD, 14, Theme.PRIMARY));
        StyledButton analyzeBtn = new StyledButton("Analyze", StyledButton.Variant.LAVENDER,
                new VectorIcon(VectorIcon.Type.ANALYSIS, 14, Theme.PRIMARY));
        StyledButton viewBtn = new StyledButton("Details", StyledButton.Variant.SECONDARY);
        StyledButton editBtn = new StyledButton("Edit", StyledButton.Variant.SECONDARY);
        StyledButton deleteBtn = new StyledButton("Delete", StyledButton.Variant.DANGER);

        addBtn.addActionListener(e -> openCandidateDialog(null));
        uploadBtn.addActionListener(e -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openPage(AppContext.PAGE_UPLOAD);
            }
        });
        analyzeBtn.addActionListener(e -> analyzeSelectedCandidate());
        viewBtn.addActionListener(e -> viewSelectedCandidate());
        editBtn.addActionListener(e -> editSelectedCandidate());
        deleteBtn.addActionListener(e -> deleteSelectedCandidate());

        rightActions.add(addBtn);
        rightActions.add(uploadBtn);
        rightActions.add(analyzeBtn);
        rightActions.add(viewBtn);
        rightActions.add(editBtn);
        rightActions.add(deleteBtn);

        actionRow.add(countLabel, BorderLayout.WEST);
        actionRow.add(rightActions, BorderLayout.EAST);

        toolbar.add(filterRow, BorderLayout.NORTH);
        toolbar.add(actionRow, BorderLayout.SOUTH);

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
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(2).setPreferredWidth(185);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(85);
        table.getColumnModel().getColumn(5).setPreferredWidth(175);
        table.getColumnModel().getColumn(6).setPreferredWidth(235);
        table.getColumnModel().getColumn(7).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setCellRenderer(new StyledTable.SkillChipsRenderer(3));
        table.getColumnModel().getColumn(7).setCellRenderer(new StyledTable.StatusBadgeRenderer());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewSelectedCandidate();
                }
            }
        });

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
        statusFilterCombo.setSelectedIndex(0);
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

        String statusFilter = String.valueOf(statusFilterCombo.getSelectedItem());
        if (!"All Statuses".equals(statusFilter)) {
            filtered = filtered.stream()
                    .filter(c -> statusFilter.equalsIgnoreCase(c.getStatus()))
                    .toList();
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
        countLabel.setText("Showing " + filtered.size() + " candidate(s) • Double-click a row for full profile");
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

    private void analyzeSelectedCandidate() {
        Candidate c = getSelectedCandidate();
        if (c == null) return;
        List<Job> jobs = context.getJobManager().getAllJobs();
        if (jobs.isEmpty()) {
            Theme.showInfo(this, "No Jobs", "Please add a job description first to run analysis.");
            return;
        }
        if (context.getNavigationHandler() != null) {
            context.getNavigationHandler().openAnalysis(c.getCandidateId(), jobs.get(0).getJobId());
        }
    }

    private void viewSelectedCandidate() {
        Candidate c = getSelectedCandidate();
        if (c == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Candidate Profile — " + c.getName(), true);
        dialog.setSize(620, 560);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Theme.BG_MAIN);
        dialog.setLayout(new BorderLayout(0, 12));

        // Profile Hero Header
        RoundedPanel hero = new RoundedPanel(14);
        hero.setLayout(new BorderLayout(14, 0));
        hero.setBorder(new EmptyBorder(16, 18, 16, 18));

        String initials = getInitials(c.getName());
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY_LIGHT, getWidth(), getHeight(), Theme.PRIMARY));
                g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(Theme.fontBold(18));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(52, 52));

        JPanel heroInfo = new JPanel(new GridLayout(3, 1, 0, 2));
        heroInfo.setOpaque(false);
        JLabel nameLbl = new JLabel(c.getName() + "  (#" + c.getCandidateId() + ")");
        nameLbl.setFont(Theme.fontBold(17));
        nameLbl.setForeground(Theme.TEXT_MAIN);
        JLabel contactLbl = new JLabel(c.getEmail() + (c.getPhone().isEmpty() ? "" : "   •   " + c.getPhone()));
        contactLbl.setFont(Theme.font(12));
        contactLbl.setForeground(Theme.TEXT_SECONDARY);
        JLabel eduExpLbl = new JLabel(String.format("%.1f yrs experience   •   %s", c.getExperienceYears(), c.getEducation()));
        eduExpLbl.setFont(Theme.font(12));
        eduExpLbl.setForeground(Theme.TEXT_MAIN);
        heroInfo.add(nameLbl);
        heroInfo.add(contactLbl);
        heroInfo.add(eduExpLbl);

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(createStatusBadge(c.getStatus()));

        hero.add(avatar, BorderLayout.WEST);
        hero.add(heroInfo, BorderLayout.CENTER);
        hero.add(badgeWrap, BorderLayout.EAST);

        // Body Stack
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // Skills card
        RoundedPanel skillsCard = new RoundedPanel(14);
        skillsCard.setLayout(new BorderLayout(0, 8));
        skillsCard.add(Theme.sectionTitle("Technical Skills (" + c.getSkills().size() + ")"), BorderLayout.NORTH);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        chips.setOpaque(false);
        if (c.getSkills().isEmpty()) {
            chips.add(Theme.mutedLabel("No skills listed."));
        } else {
            for (String s : c.getSkills()) {
                chips.add(Theme.pillBadge(s, Theme.LAVENDER, Theme.PRIMARY));
            }
        }
        skillsCard.add(chips, BorderLayout.CENTER);

        // Projects & Certifications card
        RoundedPanel detailsCard = new RoundedPanel(14);
        detailsCard.setLayout(new BorderLayout(0, 8));
        detailsCard.add(Theme.sectionTitle("Projects, Certifications & Resume"), BorderLayout.NORTH);
        JTextArea extraArea = new JTextArea(
                "Projects:\n" + (c.getProjects().isEmpty() ? "  None listed\n" : "  • " + String.join("\n  • ", c.getProjects()) + "\n")
                + "\nCertifications:\n" + (c.getCertifications().isEmpty() ? "  None listed\n" : "  • " + String.join("\n  • ", c.getCertifications()) + "\n")
                + "\nResume File: " + (c.getResumePath().isEmpty() ? "None" : c.getResumePath())
        );
        extraArea.setEditable(false);
        Theme.styleTextArea(extraArea);
        extraArea.setBackground(Theme.BG_MAIN);
        JScrollPane extraScroll = new JScrollPane(extraArea);
        extraScroll.setPreferredSize(new Dimension(540, 160));
        Theme.styleScrollPane(extraScroll);
        detailsCard.add(extraScroll, BorderLayout.CENTER);

        body.add(hero);
        body.add(Box.createVerticalStrut(12));
        body.add(skillsCard);
        body.add(Box.createVerticalStrut(12));
        body.add(detailsCard);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(new EmptyBorder(14, 16, 4, 16));
        bodyScroll.getViewport().setBackground(Theme.BG_MAIN);
        Theme.applySlimScrollBars(bodyScroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(Theme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        StyledButton analyzeBtn = new StyledButton("Analyze Against Job", StyledButton.Variant.LAVENDER);
        StyledButton editBtn = new StyledButton("Edit Profile", StyledButton.Variant.SECONDARY);
        StyledButton closeBtn = new StyledButton("Close", StyledButton.Variant.PRIMARY);

        analyzeBtn.addActionListener(e -> {
            dialog.dispose();
            List<Job> jobs = context.getJobManager().getAllJobs();
            if (!jobs.isEmpty() && context.getNavigationHandler() != null) {
                context.getNavigationHandler().openAnalysis(c.getCandidateId(), jobs.get(0).getJobId());
            }
        });
        editBtn.addActionListener(e -> {
            dialog.dispose();
            openCandidateDialog(c);
        });
        closeBtn.addActionListener(e -> dialog.dispose());

        footer.add(analyzeBtn);
        footer.add(editBtn);
        footer.add(closeBtn);

        dialog.add(bodyScroll, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JLabel createStatusBadge(String status) {
        String lower = status == null ? "new" : status.toLowerCase();
        Color bg = Theme.LAVENDER;
        Color fg = Theme.PRIMARY;
        if (lower.contains("shortlisted")) {
            bg = Theme.SUCCESS_BG;
            fg = Theme.SUCCESS;
        } else if (lower.contains("review")) {
            bg = Theme.WARNING_BG;
            fg = Theme.WARNING.darker();
        } else if (lower.contains("reject")) {
            bg = Theme.ERROR_BG;
            fg = Theme.ERROR;
        }
        return Theme.pillBadge(status != null ? status : "New", bg, fg);
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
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

        JScrollPane formScroll = new JScrollPane(form);
        Theme.styleBorderlessScrollPane(formScroll);
        dialog.add(formScroll, BorderLayout.CENTER);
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
