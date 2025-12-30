package ui;

import db.ProjectDAO;
import db.SubjectDAO;
import db.UserDAO;
import models.Project;
import models.Student;
import models.Subject;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JPanel {
    private Student student;
    private MainApp mainApp;
    private JTabbedPane tabbedPane;

    public StudentDashboard(User user, MainApp mainApp) {
        this.student = (Student) user;
        this.mainApp = mainApp;
        setLayout(new BorderLayout());
        setBackground(StyleHelper.BG_COLOR);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleHelper.PRIMARY_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel(student.getFullName());
        title.setFont(StyleHelper.HEADER_FONT);
        title.setForeground(StyleHelper.TEXT_COLOR);
        header.add(title, BorderLayout.WEST);
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtons.setOpaque(false);

        JButton passwordBtn = new JButton("Password");
        styleHeaderButton(passwordBtn);
        passwordBtn.addActionListener(e -> showChangePasswordDialog());
        headerButtons.add(passwordBtn);

        JButton logoutBtn = new JButton("Logout");
        styleHeaderButton(logoutBtn);
        logoutBtn.addActionListener(e -> mainApp.logout());
        headerButtons.add(logoutBtn);

        header.add(headerButtons, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // TabbedPane with iOS-like transparency
        tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);
        tabbedPane.setBackground(StyleHelper.BG_COLOR);
        tabbedPane.setFont(StyleHelper.SUBHEADER_FONT);

        // 1. My Project Tab
        tabbedPane.addTab("My Project", createProjectPanel());

        // 2. My Subjects Tab
        tabbedPane.addTab("My Subjects", createSubjectsPanel());

        // 3. Chat Tab
        tabbedPane.addTab("Chat", createChatSelectionPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void styleHeaderButton(JButton btn) {
        btn.setBackground(StyleHelper.CARD_BG);
        btn.setForeground(StyleHelper.TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setFont(StyleHelper.NORMAL_FONT);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleHelper.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private JPanel createProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ProjectDAO projectDAO = new ProjectDAO();
        List<Project> projects = projectDAO.getProjectsByStudentId(student.getId());

        if (!projects.isEmpty()) {
            JPanel listPanel = new JPanel();
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            listPanel.setBackground(StyleHelper.BG_COLOR);

            for (Project project : projects) {
                listPanel.add(createProjectCard(project));
                listPanel.add(Box.createVerticalStrut(20));
            }

            JScrollPane scrollPane = new JScrollPane(listPanel);
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            panel.add(scrollPane, BorderLayout.CENTER);
        } else {
            JLabel noProj = new JLabel("No projects assigned yet.", SwingConstants.CENTER);
            noProj.setFont(StyleHelper.HEADER_FONT);
            noProj.setForeground(StyleHelper.SECONDARY_TEXT);
            panel.add(noProj, BorderLayout.CENTER);
        }
        return panel;
    }

    private JPanel createProjectCard(Project project) {
        JPanel card = StyleHelper.createGlassPanel();
        card.setLayout(new GridBagLayout());
        card.setMaximumSize(new Dimension(850, 450));
        card.setBackground(StyleHelper.CARD_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;

        // Subject Name if available
        String subjectName = "Independent Project";
        if (project.getSubjectId() > 0) {
            models.Subject s = new db.SubjectDAO().getSubjectsByStudentId(student.getId()).stream()
                    .filter(sub -> sub.getId() == project.getSubjectId()).findFirst().orElse(null);
            if (s != null)
                subjectName = s.getName();
        }

        JLabel subLabel = new JLabel(subjectName);
        subLabel.setFont(StyleHelper.SUBHEADER_FONT);
        subLabel.setForeground(StyleHelper.SECONDARY_TEXT);
        card.add(subLabel, gbc);

        gbc.gridy++;
        JLabel tLabel = new JLabel(project.getTitle());
        tLabel.setFont(StyleHelper.HEADER_FONT);
        tLabel.setForeground(StyleHelper.PRIMARY_COLOR);
        card.add(tLabel, gbc);

        gbc.gridy++;
        JTextArea descArea = new JTextArea(project.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(StyleHelper.NORMAL_FONT);
        descArea.setOpaque(false);
        descArea.setBorder(null);
        card.add(descArea, gbc);

        // Progress Section
        gbc.gridy++;
        JPanel progressPanel = new JPanel(new BorderLayout(10, 5));
        progressPanel.setOpaque(false);
        JLabel progLabel = new JLabel("Progress: " + project.getProgress() + "%");
        progLabel.setFont(StyleHelper.SUBHEADER_FONT);

        JSlider slider = new JSlider(0, 100, project.getProgress());
        slider.setOpaque(false);
        slider.addChangeListener(e -> progLabel.setText("Progress: " + slider.getValue() + "%"));

        progressPanel.add(progLabel, BorderLayout.NORTH);
        progressPanel.add(slider, BorderLayout.CENTER);
        card.add(progressPanel, gbc);

        // Status Section
        gbc.gridy++;
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        statusPanel.setOpaque(false);
        statusPanel.add(new JLabel("Status: "));
        String[] statuses = { "In Progress", "Review Required", "Completed", "On Hold" };
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(project.getStatus());
        statusPanel.add(statusCombo);
        card.add(statusPanel, gbc);

        // Actions
        gbc.gridy++;
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 15));
        actions.setOpaque(false);

        JButton saveBtn = new JButton("Update Status/Progress");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            project.setProgress(slider.getValue());
            project.setStatus((String) statusCombo.getSelectedItem());
            new ProjectDAO().updateProject(project);
            JOptionPane.showMessageDialog(this, "Project updated!");
        });
        actions.add(saveBtn);

        JButton uploadBtn = new JButton("Upload New File");
        StyleHelper.applymodernStyle(uploadBtn);
        uploadBtn.addActionListener(e -> uploadFile(project.getId()));
        actions.add(Box.createHorizontalStrut(10));
        actions.add(uploadBtn);

        card.add(actions, gbc);

        gbc.gridy++;
        JLabel fileLabel = new JLabel("Current File: "
                + (project.getFilePath() == null ? "None" : new java.io.File(project.getFilePath()).getName()));
        fileLabel.setFont(StyleHelper.NORMAL_FONT);
        fileLabel.setForeground(StyleHelper.SECONDARY_TEXT);
        card.add(fileLabel, gbc);

        if (project.getGrade() != null) {
            gbc.gridy++;
            JLabel gradeLabel = new JLabel("Final Grade: " + project.getGrade());
            gradeLabel.setFont(StyleHelper.HEADER_FONT);
            gradeLabel.setForeground(new Color(46, 125, 50)); // Reverting to Dark Green for light theme
            card.add(gradeLabel, gbc);
        }

        return card;
    }

    private void uploadFile(int projectId) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = chooser.getSelectedFile();
            java.io.File uploadsDir = new java.io.File("uploads");
            if (!uploadsDir.exists())
                uploadsDir.mkdir();

            String newName = System.currentTimeMillis() + "_" + selectedFile.getName();
            java.io.File destFile = new java.io.File(uploadsDir, newName);

            try {
                java.nio.file.Files.copy(selectedFile.toPath(), destFile.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                new ProjectDAO().updateProjectFile(projectId, destFile.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "File uploaded successfully!");
                tabbedPane.setComponentAt(0, createProjectPanel());
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error uploading file: " + ex.getMessage());
            }
        }
    }

    private JPanel createSubjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        List<Subject> subjects = new SubjectDAO().getSubjectsByStudentId(student.getId());
        String[] columns = { "ID", "Subject Name", "Professor ID" };
        String[][] data = new String[subjects.size()][3];
        for (int i = 0; i < subjects.size(); i++) {
            Subject s = subjects.get(i);
            data[i][0] = String.valueOf(s.getId());
            data[i][1] = s.getName();
            data[i][2] = String.valueOf(s.getProfessorId());
        }
        JTable table = new JTable(data, columns);
        table.setRowHeight(25);
        table.setFont(StyleHelper.NORMAL_FONT);
        table.getTableHeader().setFont(StyleHelper.SUBHEADER_FONT);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createChatSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        UserDAO userDAO = new UserDAO();
        DefaultListModel<User> contactModel = new DefaultListModel<>();

        ProjectDAO projectDAO = new ProjectDAO();
        List<Project> projects = projectDAO.getProjectsByStudentId(student.getId());
        for (Project project : projects) {
            User supervisor = userDAO.getUserById(project.getSupervisorId());
            if (supervisor != null && !containsUser(contactModel, supervisor.getId()))
                contactModel.addElement(supervisor);
        }

        List<Subject> subjects = new SubjectDAO().getSubjectsByStudentId(student.getId());
        for (Subject s : subjects) {
            User prof = userDAO.getUserById(s.getProfessorId());
            if (prof != null && !containsUser(contactModel, prof.getId())) {
                contactModel.addElement(prof);
            }
        }

        JList<User> contactList = new JList<>(contactModel);
        contactList.setFont(StyleHelper.NORMAL_FONT);
        contactList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User) {
                    User u = (User) value;
                    setText(u.getFullName() + " (" + u.getRole() + ")");
                }
                return this;
            }
        });

        panel.add(new JScrollPane(contactList), BorderLayout.WEST);
        JPanel chatContainer = new JPanel(new BorderLayout());
        chatContainer.setBackground(StyleHelper.BG_COLOR);
        JLabel selectLabel = new JLabel("Select a contact to chat", SwingConstants.CENTER);
        selectLabel.setForeground(StyleHelper.SECONDARY_TEXT);
        chatContainer.add(selectLabel, BorderLayout.CENTER);
        panel.add(chatContainer, BorderLayout.CENTER);

        contactList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                User selectedUser = contactList.getSelectedValue();
                if (selectedUser != null) {
                    chatContainer.removeAll();
                    chatContainer.add(new ChatPanel(student, selectedUser), BorderLayout.CENTER);
                    chatContainer.revalidate();
                    chatContainer.repaint();
                }
            }
        });
        return panel;
    }

    private boolean containsUser(DefaultListModel<User> model, int id) {
        for (int i = 0; i < model.getSize(); i++) {
            if (model.get(i).getId() == id)
                return true;
        }
        return false;
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(mainApp, "Change Password", true);
        dialog.setSize(300, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPasswordField newPass = new JPasswordField(15);
        JPasswordField confirmPass = new JPasswordField(15);
        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("New Password:"), gbc);
        gbc.gridy++;
        dialog.add(newPass, gbc);
        gbc.gridy++;
        dialog.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridy++;
        dialog.add(confirmPass, gbc);
        JButton saveBtn = new JButton("Update Password");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            String p1 = new String(newPass.getPassword());
            String p2 = new String(confirmPass.getPassword());
            if (p1.isEmpty() || !p1.equals(p2)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match or are empty.");
                return;
            }
            if (new UserDAO().updatePassword(student.getId(), p1)) {
                JOptionPane.showMessageDialog(dialog, "Password updated successfully!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error updating password.");
            }
        });
        gbc.gridy++;
        dialog.add(saveBtn, gbc);
        dialog.setVisible(true);
    }
}
