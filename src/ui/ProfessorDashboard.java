package ui;

import db.GroupDAO;
import db.ProjectDAO;
import db.UserDAO;
import models.User;
import models.Group;
import models.Project;
import models.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class ProfessorDashboard extends JPanel {
    private User currentUser;
    private MainApp mainApp;
    private JTabbedPane tabbedPane;

    public ProfessorDashboard(User user, MainApp mainApp) {
        this.currentUser = user;
        this.mainApp = mainApp;
        setLayout(new BorderLayout());
        setBackground(StyleHelper.BG_COLOR);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleHelper.BG_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("Professor: " + currentUser.getFullName());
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

        tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);
        tabbedPane.setBackground(StyleHelper.BG_COLOR);
        tabbedPane.setFont(StyleHelper.SUBHEADER_FONT);

        // 1. My Groups Tab
        tabbedPane.addTab("My Groups", createGroupsPanel());

        // 2. Chat Tab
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

    private JPanel createGroupsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BG_COLOR);

        GroupDAO groupDAO = new GroupDAO();
        List<Group> groups = groupDAO.getGroupsForProfessor(currentUser.getId());

        DefaultListModel<Group> groupModel = new DefaultListModel<>();
        for (Group g : groups)
            groupModel.addElement(g);

        JList<Group> groupList = new JList<>(groupModel);
        groupList.setFont(StyleHelper.NORMAL_FONT);
        groupList.setPreferredSize(new Dimension(200, 0));

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.add(new JLabel("Select a group to see students and projects", SwingConstants.CENTER),
                BorderLayout.CENTER);
        detailsPanel.setBackground(StyleHelper.BG_COLOR);

        groupList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Group selected = groupList.getSelectedValue();
                if (selected != null) {
                    detailsPanel.removeAll();
                    detailsPanel.add(createStudentProjectPanel(selected), BorderLayout.CENTER);
                    detailsPanel.revalidate();
                    detailsPanel.repaint();
                }
            }
        });

        panel.add(new JScrollPane(groupList), BorderLayout.WEST);
        detailsPanel.setBackground(StyleHelper.BG_COLOR);
        panel.add(detailsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStudentProjectPanel(Group group) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        GroupDAO groupDAO = new GroupDAO();
        ProjectDAO projectDAO = new ProjectDAO();
        List<User> members = groupDAO.getGroupMembers(group.getId());

        // Filter students only
        List<User> students = members.stream().filter(u -> "STUDENT".equals(u.getRole())).toList();

        String[] columns = { "ID", "Student Name", "Project Title", "Status", "Progress", "Grade", "File", "Actions" };
        Object[][] data = new Object[students.size()][8];

        for (int i = 0; i < students.size(); i++) {
            User s = students.get(i);
            Project p = projectDAO.getProjectByStudentAndSupervisor(s.getId(), currentUser.getId());
            data[i][0] = s.getId();
            data[i][1] = s.getFullName();
            data[i][2] = (p == null) ? "No Project" : p.getTitle();
            data[i][3] = (p == null) ? "N/A" : p.getStatus();
            data[i][4] = (p == null) ? 0 : p.getProgress();
            data[i][5] = (p == null || p.getGrade() == null) ? "No Grade" : p.getGrade();
            data[i][6] = (p != null && p.getFilePath() != null) ? "Download" : "None";
            data[i][7] = (p == null) ? "Assign" : "Grade";
        }

        JTable table = new JTable(data, columns);
        table.setRowHeight(35);
        table.setFont(StyleHelper.NORMAL_FONT);
        table.getTableHeader().setFont(StyleHelper.SUBHEADER_FONT);

        // Progress Bar Renderer (Column 4)
        table.getColumnModel().getColumn(4).setCellRenderer((table1, value, isSelected, hasFocus, row, column) -> {
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue((Integer) value);
            bar.setStringPainted(true);
            return bar;
        });

        // Download Button Renderer (Column 6)
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                if ("Download".equals(value)) {
                    JButton btn = new JButton("Download");
                    StyleHelper.applymodernStyle(btn);
                    btn.setMargin(new Insets(2, 5, 2, 5));
                    return btn;
                }
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        });

        // Action Button Renderer & Editor (Column 7)
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JButton btn = new JButton(value.toString());
                StyleHelper.applymodernStyle(btn);
                btn.setMargin(new Insets(2, 5, 2, 5));
                return btn;
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (col == 6) {
                    if ("Download".equals(table.getValueAt(row, 6))) {
                        int studentId = (Integer) table.getValueAt(row, 0);
                        downloadStudentFile(studentId);
                    }
                } else if (col == 7) {
                    int studentId = (Integer) table.getValueAt(row, 0);
                    String action = table.getValueAt(row, 7).toString();
                    if ("Assign".equals(action)) {
                        showAssignProjectDialog(studentId, group);
                    } else if ("Grade".equals(action)) {
                        showGradeDialog(studentId, group);
                    }
                }
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void showAssignProjectDialog(int studentId, Group group) {
        JDialog dialog = new JDialog(mainApp, "Assign Project", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleField = new JTextField(20);
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);

        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Project Title:"), gbc);
        gbc.gridy++;
        dialog.add(titleField, gbc);
        gbc.gridy++;
        dialog.add(new JLabel("Description:"), gbc);
        gbc.gridy++;
        dialog.add(new JScrollPane(descArea), gbc);

        gbc.gridy++;
        dialog.add(new JLabel("Select Subject:"), gbc);

        db.SubjectDAO subjectDAO = new db.SubjectDAO();
        List<Subject> subjects = subjectDAO.getSubjectsByProfessorId(currentUser.getId());

       
        if (subjects.isEmpty()) {
            subjects = subjectDAO.getAllSubjects();
        }

        JComboBox<Subject> subjectComboBox = new JComboBox<>(subjects.toArray(new Subject[0]));
        if (subjects.isEmpty()) {
            subjectComboBox.addItem(new Subject(0, "No subjects available!", 0));
            subjectComboBox.setEnabled(false);
        }

        gbc.gridy++;
        dialog.add(subjectComboBox, gbc);

        JButton saveBtn = new JButton("Assign Project");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            if (titleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title cannot be empty.");
                return;
            }
            Subject selectedSubject = (Subject) subjectComboBox.getSelectedItem();
            if (selectedSubject == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a subject.");
                return;
            }
            Project p = new Project(0, titleField.getText().trim(), descArea.getText().trim(), studentId,
                    currentUser.getId(), null, "In Progress", 0, null, selectedSubject.getId());
            if (new ProjectDAO().createProject(p)) {
                JOptionPane.showMessageDialog(dialog, "Project assigned successfully!");
                dialog.dispose();
                tabbedPane.setComponentAt(0, createGroupsPanel()); // Refresh
            } else {
                JOptionPane.showMessageDialog(dialog, "Error assigning project.");
            }
        });
        gbc.gridy++;
        dialog.add(saveBtn, gbc);
        dialog.setVisible(true);
    }

    private void showGradeDialog(int studentId, Group group) {
        Project p = new ProjectDAO().getProjectByStudentId(studentId);
        if (p == null)
            return;

        JDialog dialog = new JDialog(mainApp, "Grade Project: " + p.getTitle(), true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField gradeField = new JTextField(p.getGrade() == null ? "" : p.getGrade(), 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Enter Grade (e.g., A, B, 18/20):"), gbc);
        gbc.gridy++;
        dialog.add(gradeField, gbc);

        JButton saveBtn = new JButton("Save Grade");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            p.setGrade(gradeField.getText().trim());
            if (new ProjectDAO().updateProject(p)) {
                JOptionPane.showMessageDialog(dialog, "Grade saved!");
                dialog.dispose();
                tabbedPane.setComponentAt(0, createGroupsPanel()); // Refresh
            } else {
                JOptionPane.showMessageDialog(dialog, "Error saving grade.");
            }
        });
        gbc.gridy++;
        dialog.add(saveBtn, gbc);
        dialog.setVisible(true);
    }

    private void downloadStudentFile(int studentId) {
        Project p = new ProjectDAO().getProjectByStudentAndSupervisor(studentId, currentUser.getId());
        if (p == null || p.getFilePath() == null) {
            JOptionPane.showMessageDialog(this, "No file available.");
            return;
        }

        java.io.File sourceFile = new java.io.File(p.getFilePath());
        if (!sourceFile.exists()) {
            JOptionPane.showMessageDialog(this, "File not found on server.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(sourceFile.getName()));
        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File destFile = chooser.getSelectedFile();
            try {
                java.nio.file.Files.copy(sourceFile.toPath(), destFile.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "File downloaded successfully!");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error downloading file: " + ex.getMessage());
            }
        }
    }

    private JPanel createChatSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<User> contactModel = new DefaultListModel<>();
        GroupDAO groupDAO = new GroupDAO();
        List<Group> myGroups = groupDAO.getGroupsForProfessor(currentUser.getId());
        for (Group g : myGroups) {
            List<User> members = groupDAO.getGroupMembers(g.getId());
            for (User m : members) {
                if (m.getId() != currentUser.getId() && !containsUser(contactModel, m.getId())) {
                    contactModel.addElement(m);
                }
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
                User selected = contactList.getSelectedValue();
                if (selected != null) {
                    chatContainer.removeAll();
                    chatContainer.add(new ChatPanel(currentUser, selected), BorderLayout.CENTER);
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
            if (new UserDAO().updatePassword(currentUser.getId(), p1)) {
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
