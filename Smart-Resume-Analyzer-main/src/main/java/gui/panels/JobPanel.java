package gui.panels;

import exceptions.JobNotFoundException;
import gui.AppContext;
import gui.components.*;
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
import java.util.List;

/**
 * Job Listings Management screen covering Console Options 6 and 7.
 */
public class JobPanel extends JPanel {

    private final AppContext context;
    private final SearchField searchField;
    private final DefaultTableModel tableModel;
    private final StyledTable table;

    public JobPanel(AppContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(6, 24, 20, 24));

        // Toolbar
        RoundedPanel toolbar = new RoundedPanel(14);
        toolbar.setLayout(new BorderLayout(12, 10));
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        searchField = new SearchField("Search jobs by title, company, or skills...");
        searchField.setPreferredSize(new Dimension(280, 34));
        searchField.getTextField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        StyledButton addBtn = new StyledButton("Add Job Description", StyledButton.Variant.PRIMARY,
                new VectorIcon(VectorIcon.Type.PLUS, 14, Color.WHITE));
        StyledButton rankBtn = new StyledButton("Rank Candidates", StyledButton.Variant.LAVENDER,
                new VectorIcon(VectorIcon.Type.RANKING, 14, Theme.PRIMARY));
        StyledButton viewBtn = new StyledButton("Details", StyledButton.Variant.SECONDARY);
        StyledButton editBtn = new StyledButton("Edit", StyledButton.Variant.SECONDARY);
        StyledButton deleteBtn = new StyledButton("Delete", StyledButton.Variant.DANGER);

        addBtn.addActionListener(e -> openJobDialog(null));
        rankBtn.addActionListener(e -> {
            if (context.getNavigationHandler() != null) {
                context.getNavigationHandler().openPage(AppContext.PAGE_RANKING);
            }
        });
        viewBtn.addActionListener(e -> viewSelectedJob());
        editBtn.addActionListener(e -> editSelectedJob());
        deleteBtn.addActionListener(e -> deleteSelectedJob());

        actions.add(addBtn);
        actions.add(rankBtn);
        actions.add(viewBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        toolbar.add(searchField, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(14);
        tableCard.setLayout(new BorderLayout());

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Job Title", "Company", "Min Exp", "Education", "Required Skills", "Preferred Skills"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(165);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(75);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(230);
        table.getColumnModel().getColumn(6).setPreferredWidth(180);
        table.getColumnModel().getColumn(5).setCellRenderer(new StyledTable.SkillChipsRenderer(3));
        table.getColumnModel().getColumn(6).setCellRenderer(new StyledTable.SkillChipsRenderer(2));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewSelectedJob();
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
        searchField.setText(query != null ? query : "");
        reloadTable();
    }

    private void reloadTable() {
        List<Job> jobs = context.getJobManager().getAllJobs();
        String query = searchField.getText().trim().toLowerCase();

        List<Job> filtered = query.isEmpty() ? jobs : jobs.stream().filter(j ->
                j.getJobTitle().toLowerCase().contains(query)
                        || j.getCompanyName().toLowerCase().contains(query)
                        || j.getRequiredSkillsCommaSeparated().toLowerCase().contains(query)
                        || j.getPreferredSkillsCommaSeparated().toLowerCase().contains(query)
        ).toList();

        tableModel.setRowCount(0);
        for (Job j : filtered) {
            tableModel.addRow(new Object[]{
                    j.getJobId(),
                    j.getJobTitle(),
                    j.getCompanyName(),
                    String.format("%.1f yrs", j.getMinimumExperience()),
                    j.getRequiredEducation(),
                    j.getRequiredSkillsCommaSeparated(),
                    j.getPreferredSkillsCommaSeparated()
            });
        }
    }

    private Job getSelectedJob() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.showInfo(this, "No Selection", "Please select a job row first.");
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            return context.getJobManager().searchById(id);
        } catch (JobNotFoundException ex) {
            Theme.showError(this, "Not Found", ex.getMessage());
            return null;
        }
    }

    private void viewSelectedJob() {
        Job j = getSelectedJob();
        if (j == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Job Description — " + j.getJobTitle(), true);
        dialog.setSize(580, 470);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Theme.BG_MAIN);
        dialog.setLayout(new BorderLayout(0, 12));

        RoundedPanel hero = new RoundedPanel(14);
        hero.setLayout(new BorderLayout(12, 6));
        hero.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel titleLbl = new JLabel(j.getJobTitle() + "  (#" + j.getJobId() + ")");
        titleLbl.setFont(Theme.fontBold(18));
        titleLbl.setForeground(Theme.TEXT_MAIN);

        JLabel metaLbl = new JLabel(j.getCompanyName()
                + "   •   Min Exp: " + String.format("%.1f yrs", j.getMinimumExperience())
                + "   •   " + j.getRequiredEducation());
        metaLbl.setFont(Theme.font(12));
        metaLbl.setForeground(Theme.TEXT_SECONDARY);

        hero.add(titleLbl, BorderLayout.NORTH);
        hero.add(metaLbl, BorderLayout.SOUTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(14, 16, 8, 16));

        RoundedPanel reqCard = new RoundedPanel(14);
        reqCard.setLayout(new BorderLayout(0, 8));
        reqCard.add(Theme.sectionTitle("Required Skills"), BorderLayout.NORTH);
        JPanel reqChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        reqChips.setOpaque(false);
        for (String s : j.getRequiredSkills()) {
            reqChips.add(Theme.pillBadge(s, Theme.LAVENDER, Theme.PRIMARY));
        }
        reqCard.add(reqChips, BorderLayout.CENTER);

        RoundedPanel prefCard = new RoundedPanel(14);
        prefCard.setLayout(new BorderLayout(0, 8));
        prefCard.add(Theme.sectionTitle("Preferred Skills & Portfolio"), BorderLayout.NORTH);
        JPanel prefChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        prefChips.setOpaque(false);
        if (j.getPreferredSkills().isEmpty()) {
            prefChips.add(Theme.mutedLabel("None specified"));
        } else {
            for (String s : j.getPreferredSkills()) {
                prefChips.add(Theme.pillBadge(s, Theme.SUCCESS_BG, Theme.SUCCESS));
            }
        }
        JLabel projLbl = new JLabel("Projects / Certifications: "
                + (j.getRequiredProjectsOrCertifications().isEmpty() ? "General portfolio" : j.getRequiredProjectsOrCertifications()));
        projLbl.setFont(Theme.font(12));
        projLbl.setForeground(Theme.TEXT_SECONDARY);
        prefCard.add(prefChips, BorderLayout.CENTER);
        prefCard.add(projLbl, BorderLayout.SOUTH);

        body.add(hero);
        body.add(Box.createVerticalStrut(12));
        body.add(reqCard);
        body.add(Box.createVerticalStrut(12));
        body.add(prefCard);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(Theme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        StyledButton editBtn = new StyledButton("Edit Job", StyledButton.Variant.SECONDARY);
        StyledButton closeBtn = new StyledButton("Close", StyledButton.Variant.PRIMARY);
        editBtn.addActionListener(e -> {
            dialog.dispose();
            openJobDialog(j);
        });
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(editBtn);
        footer.add(closeBtn);

        JScrollPane sp = new JScrollPane(body);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.BG_MAIN);
        Theme.applySlimScrollBars(sp);

        dialog.add(sp, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void editSelectedJob() {
        Job j = getSelectedJob();
        if (j != null) {
            openJobDialog(j);
        }
    }

    private void deleteSelectedJob() {
        Job j = getSelectedJob();
        if (j == null) return;
        if (!Theme.confirm(this, "Confirm Delete",
                "Delete Job #" + j.getJobId() + " (" + j.getJobTitle() + " at " + j.getCompanyName() + ")?")) {
            return;
        }
        try {
            context.getJobManager().deleteJob(j.getJobId());
            context.recordActivity(VectorIcon.Type.JOBS, "Deleted job: " + j.getJobTitle());
            context.notifyDataChanged();
        } catch (Exception ex) {
            Theme.showError(this, "Delete Failed", ex.getMessage());
        }
    }

    private void openJobDialog(Job existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Job #" + existing.getJobId() : "Add Job Description", true);
        dialog.setSize(520, 470);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Theme.BG_CARD);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_CARD);
        form.setBorder(new EmptyBorder(18, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField titleField = new JTextField(isEdit ? existing.getJobTitle() : "");
        JTextField companyField = new JTextField(isEdit ? existing.getCompanyName() : "");
        JTextField reqSkillsField = new JTextField(isEdit ? existing.getRequiredSkillsCommaSeparated() : "");
        JTextField prefSkillsField = new JTextField(isEdit ? existing.getPreferredSkillsCommaSeparated() : "");
        JTextField minExpField = new JTextField(isEdit ? String.valueOf(existing.getMinimumExperience()) : "2.0");
        JTextField eduField = new JTextField(isEdit ? existing.getRequiredEducation() : "Bachelor's Degree");
        JTextField projCertsField = new JTextField(isEdit ? existing.getRequiredProjectsOrCertifications() : "");

        for (JTextField f : new JTextField[]{titleField, companyField, reqSkillsField, prefSkillsField, minExpField, eduField, projCertsField}) {
            Theme.styleInput(f);
        }

        addRow(form, gbc, 0, "Job Title *", titleField);
        addRow(form, gbc, 1, "Company Name *", companyField);
        addRow(form, gbc, 2, "Required Skills (comma-sep) *", reqSkillsField);
        addRow(form, gbc, 3, "Preferred Skills (comma-sep)", prefSkillsField);
        addRow(form, gbc, 4, "Min Experience (years) *", minExpField);
        addRow(form, gbc, 5, "Required Education *", eduField);
        addRow(form, gbc, 6, "Projects / Certifications", projCertsField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        actions.setBackground(Theme.BG_MAIN);
        actions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        StyledButton cancelBtn = new StyledButton("Cancel", StyledButton.Variant.SECONDARY);
        StyledButton saveBtn = new StyledButton(isEdit ? "Save Changes" : "Create Job", StyledButton.Variant.PRIMARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String title = InputValidator.validateNonEmpty(titleField.getText(), "Job Title");
                String company = InputValidator.validateNonEmpty(companyField.getText(), "Company Name");
                String reqSkills = InputValidator.validateNonEmpty(reqSkillsField.getText(), "Required Skills");
                String prefSkills = prefSkillsField.getText().trim();
                double minExp;
                try {
                    minExp = Double.parseDouble(minExpField.getText().trim());
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Minimum experience must be a valid decimal number.");
                }
                InputValidator.validateExperience(minExp);
                String edu = InputValidator.validateNonEmpty(eduField.getText(), "Required Education");
                String projCerts = projCertsField.getText().trim();

                if (isEdit) {
                    existing.setJobTitle(title);
                    existing.setCompanyName(company);
                    existing.setRequiredSkillsFromCommaSeparated(reqSkills);
                    existing.setPreferredSkillsFromCommaSeparated(prefSkills);
                    existing.setMinimumExperience(minExp);
                    existing.setRequiredEducation(edu);
                    existing.setRequiredProjectsOrCertifications(projCerts);
                    context.getJobManager().updateJob(existing);
                    context.recordActivity(VectorIcon.Type.JOBS, "Updated job: " + title);
                } else {
                    Job j = new Job(title, company, null, null, minExp, edu, projCerts);
                    j.setRequiredSkillsFromCommaSeparated(reqSkills);
                    j.setPreferredSkillsFromCommaSeparated(prefSkills);
                    context.getJobManager().addJob(j);
                    context.recordActivity(VectorIcon.Type.PLUS, "New job added: " + title + " (" + company + ")");
                }
                context.notifyDataChanged();
                dialog.dispose();
            } catch (Exception ex) {
                Theme.showError(dialog, "Validation Error", ex.getMessage());
            }
        });

        actions.add(cancelBtn);
        actions.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.36;
        form.add(Theme.fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.64;
        form.add(field, gbc);
    }
}
