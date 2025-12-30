package ui;

import db.UserDAO;
import db.GroupDAO;
import models.User;
import models.Student;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupervisorDashboard extends JPanel {
    private User currentUser;
    private MainApp mainApp;
    private JTabbedPane tabbedPane;

    public SupervisorDashboard(User user, MainApp mainApp) {
        this.currentUser = user;
        this.mainApp = mainApp;
        setLayout(new BorderLayout());
        setBackground(StyleHelper.BG_COLOR);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleHelper.BG_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel(currentUser.getRole() + ": " + currentUser.getFullName());
        title.setFont(StyleHelper.HEADER_FONT);
        title.setForeground(StyleHelper.TEXT_COLOR);
        header.add(title, BorderLayout.WEST);
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtons.setOpaque(false);

        System.out.println("DEBUG: Current User Role = " + currentUser.getRole()); // Debug role

        if ("SUPERVISOR".equals(currentUser.getRole()) || "PROFESSOR".equals(currentUser.getRole())) {
            JButton addStudentBtn = new JButton("+ Add User");
            styleHeaderButton(addStudentBtn);
            addStudentBtn.addActionListener(e -> showAddStudentDialog());
            headerButtons.add(addStudentBtn);
        }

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

        // 1. My Students Tab
        tabbedPane.addTab("My Students & Projects", createStudentsPanel());

        // 2. Chat Tab
        tabbedPane.addTab("Chat", createChatSelectionPanel());

        // 3. Subject Management (ADMIN ONLY)
        if ("Administrator".equalsIgnoreCase(currentUser.getFullName()) || "SUPERVISOR".equals(currentUser.getRole())) {
            tabbedPane.addTab("Subjects", createSubjectsManagementPanel());
            tabbedPane.addTab("Groups", createGroupsManagementPanel());
        }

        add(tabbedPane, BorderLayout.CENTER);

        // Custom Table Renderer for Progress Bar
        UIManager.put("ProgressBar.selectionForeground", Color.BLACK);
        UIManager.put("ProgressBar.selectionBackground", Color.WHITE);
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

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BG_COLOR);

        UserDAO userDAO = new UserDAO();
        List<Student> students;

        if ("SUPERVISOR".equals(currentUser.getRole())) {
            students = userDAO.getStudentsForSupervisor(currentUser.getId());
        } else {
            students = userDAO.getStudentsForProfessor(currentUser.getId());
        }

        String[] columns = { "ID", "Name", "Project Title", "Status", "Progress", "File" };
        db.ProjectDAO projectDAO = new db.ProjectDAO();

        Object[][] data = new Object[students.size()][6];

        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            data[i][0] = String.valueOf(s.getId());
            data[i][1] = s.getFullName();

            models.Project p = projectDAO.getProjectByStudentId(s.getId());
            if (p != null) {
                data[i][2] = p.getTitle();
                data[i][3] = p.getStatus();
                data[i][4] = p.getProgress(); // Store as Integer for Progress Bar
                data[i][5] = (p.getFilePath() != null && !p.getFilePath().isEmpty()) ? "View File" : "No File";
            } else {
                data[i][2] = "-";
                data[i][3] = "-";
                data[i][4] = 0;
                data[i][5] = "-";
            }
        }

        JTable table = new JTable(new javax.swing.table.DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 4)
                    return Integer.class;
                return String.class;
            }
        });

        table.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JProgressBar bar = new JProgressBar(0, 100);
                bar.setValue((Integer) value);
                bar.setStringPainted(true);
                bar.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
                return bar;
            }
        });

        table.setRowHeight(35);
        table.setFont(StyleHelper.NORMAL_FONT);
        table.getTableHeader().setFont(StyleHelper.SUBHEADER_FONT);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search Student: "));
        JTextField searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, 30));
        searchPanel.add(searchField);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filter() {
                String text = searchField.getText().toLowerCase();
                javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter = new javax.swing.table.TableRowSorter<>(
                        table.getModel());
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                table.setRowSorter(sorter);
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filter();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filter();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filter();
            }
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Action Panel
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(StyleHelper.BG_COLOR);

        JButton assignProjBtn = new JButton("Assign Project");
        StyleHelper.applymodernStyle(assignProjBtn);
        assignProjBtn.addActionListener(e -> showAssignProjectDialog());
        actions.add(assignProjBtn);

        JButton downloadBtn = new JButton("Download Project File");
        StyleHelper.applymodernStyle(downloadBtn);

        downloadBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String fileStatus = (String) table.getValueAt(row, 5);
                if ("View File".equals(fileStatus)) {
                    int studentId = Integer.parseInt((String) table.getValueAt(row, 0));
                    models.Project p = projectDAO.getProjectByStudentId(studentId);
                    downloadFile(p.getFilePath());
                } else {
                    JOptionPane.showMessageDialog(this, "No file uploaded for this student.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a student.");
            }
        });

        actions.add(downloadBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void showAssignProjectDialog() {
        JDialog dialog = new JDialog(mainApp, "Assign Project", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(StyleHelper.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Student Selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Select Student:"), gbc);

        UserDAO userDAO = new UserDAO();
       
        java.util.List<Student> students = ("SUPERVISOR".equals(currentUser.getRole()))
                ? userDAO.getStudentsForSupervisor(currentUser.getId())
                : userDAO.getStudentsForProfessor(currentUser.getId());

       

        JComboBox<Student> studentCombo = new JComboBox<>();
        for (Student s : students) {
            studentCombo.addItem(s);
        }
        studentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    Student s = (Student) value;
                    setText(s.getFullName() + " (" + s.getUsername() + ")");
                }
                return this;
            }
        });

        gbc.gridx = 1;
        dialog.add(studentCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Project Title:"), gbc);
        JTextField titleField = new JTextField(20);
        gbc.gridx = 1;
        dialog.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Description:"), gbc);
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        dialog.add(new JScrollPane(descArea), gbc);

        // Subject Selection
        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Subject:"), gbc);

        db.SubjectDAO subjectDAO = new db.SubjectDAO();
        List<models.Subject> subjects = subjectDAO.getAllSubjects();
        JComboBox<models.Subject> subjectCombo = new JComboBox<>(subjects.toArray(new models.Subject[0]));
        if (subjects.isEmpty()) {
            subjectCombo.addItem(new models.Subject(0, "No subjects available!", 0));
            subjectCombo.setEnabled(false);
        }
        gbc.gridx = 1;
        dialog.add(subjectCombo, gbc);

        JButton saveBtn = new JButton("Assign");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            Student s = (Student) studentCombo.getSelectedItem();
            if (s == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a student.");
                return;
            }
            String title = titleField.getText();
            String desc = descArea.getText();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title required.");
                return;
            }

            models.Subject selectedSubject = (models.Subject) subjectCombo.getSelectedItem();
            int subjectId = (selectedSubject != null && subjectCombo.isEnabled()) ? selectedSubject.getId() : 0;

            db.ProjectDAO dao = new db.ProjectDAO();
            // Check if student already has project?
            models.Project existing = dao.getProjectByStudentId(s.getId());
            if (existing != null) {
                int conf = JOptionPane.showConfirmDialog(dialog, "Student already has a project. Overwrite?",
                        "Confirm Overwrite", JOptionPane.YES_NO_OPTION);
                if (conf != JOptionPane.YES_OPTION)
                    return;
                existing.setTitle(title);
                existing.setDescription(desc);
                existing.setSupervisorId(currentUser.getId());
                existing.setSubjectId(subjectId);
                dao.updateProject(existing);
                JOptionPane.showMessageDialog(dialog, "Project updated successfully!");
            } else {
                models.Project newP = new models.Project(0, title, desc, s.getId(), currentUser.getId(), null,
                        subjectId);
                dao.createProject(newP);
                JOptionPane.showMessageDialog(dialog, "Project assigned successfully!");
            }

            dialog.dispose();
            tabbedPane.setComponentAt(0, createStudentsPanel());
        });

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        dialog.add(saveBtn, gbc);

        // Populate Students
        List<Student> allStudents = userDAO.getAllStudents();
        for (Student s : allStudents) {
            studentCombo.addItem(s);
        }
        // Custom renderer for cleaner name
        studentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    Student s = (Student) value;
                    setText(s.getFullName() + " (" + s.getUsername() + ")");
                }
                return this;
            }
        });

        dialog.setVisible(true);
    }

    // Download logic
    private void downloadFile(String path) {
        try {
            java.io.File source = new java.io.File(path);
            if (!source.exists()) {
                JOptionPane.showMessageDialog(this, "File not found on server:\n" + path);
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File(source.getName()));
            int result = chooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File dest = chooser.getSelectedFile();
                java.nio.file.Files.copy(source.toPath(), dest.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "File saved successfully.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error downloading file: " + ex.getMessage());
        }
    }

    // Add User Dialog (Generic)
    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(mainApp, "Add New User", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(StyleHelper.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField passField = new JTextField(20);

        String[] roles = { "STUDENT", "PROFESSOR", "SUPERVISOR" };
        JComboBox<String> roleCombo = new JComboBox<>(roles);

        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Email (Username):"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(passField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(roleCombo, gbc);

        JButton saveBtn = new JButton("Create User");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pass = passField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.");
                return;
            }

            User user = null;
            if ("STUDENT".equals(role))
                user = new Student(0, email, pass, name);
            if ("SUPERVISOR".equals(role))
                user = new models.Supervisor(0, email, pass, name);
            if ("PROFESSOR".equals(role))
                user = new models.Professor(0, email, pass, name);

            UserDAO dao = new UserDAO();
            boolean success = dao.registerUser(user);
            if (success) {
                JOptionPane.showMessageDialog(dialog, role + " created successfully!");
                dialog.dispose();
                tabbedPane.setComponentAt(0, createStudentsPanel());
                // Note: If you add a Professor, they won't appear in 'My Students' but exist in
                // DB.
            } else {
                JOptionPane.showMessageDialog(dialog, "Error creating user. Username might exist.");
            }
        });

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        dialog.add(saveBtn, gbc);

        dialog.setVisible(true);
    }

    private JPanel createChatSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BG_COLOR);

        UserDAO userDAO = new UserDAO();
        DefaultListModel<Student> studentModel = new DefaultListModel<>();

        List<Student> students;
        if ("SUPERVISOR".equals(currentUser.getRole())) {
            students = userDAO.getStudentsForSupervisor(currentUser.getId());
        } else {
            students = userDAO.getStudentsForProfessor(currentUser.getId());
        }

        for (Student s : students) {
            studentModel.addElement(s);
        }

        JList<Student> contactList = new JList<>(studentModel);
        contactList.setFont(StyleHelper.NORMAL_FONT);
        contactList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    Student s = (Student) value;
                    setText(s.getFullName() + " (" + s.getUsername() + ")");
                    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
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
                Student selectedStudent = contactList.getSelectedValue();
                if (selectedStudent != null) {
                    chatContainer.removeAll();
                    ChatPanel chatPanel = new ChatPanel(currentUser, selectedStudent);
                    chatContainer.add(chatPanel, BorderLayout.CENTER);
                    chatContainer.revalidate();
                    chatContainer.repaint();
                }
            }
        });

        return panel;
    }

    private JPanel createGroupsManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BG_COLOR);

        db.GroupDAO groupDAO = new db.GroupDAO();
        DefaultListModel<models.Group> groupModel = new DefaultListModel<>();
        List<models.Group> groups = groupDAO.getAllGroups();
        for (models.Group g : groups)
            groupModel.addElement(g);

        JList<models.Group> groupList = new JList<>(groupModel);
        groupList.setFont(StyleHelper.NORMAL_FONT);
        groupList.setFixedCellWidth(150);

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBackground(StyleHelper.BG_COLOR);
        detailsPanel.add(new JLabel("Select a group to manage members", SwingConstants.CENTER), BorderLayout.CENTER);

        groupList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                models.Group selected = groupList.getSelectedValue();
                if (selected != null) {
                    detailsPanel.removeAll();
                    detailsPanel.add(createGroupControlPanel(selected), BorderLayout.CENTER);
                    detailsPanel.revalidate();
                    detailsPanel.repaint();
                }
            }
        });

        panel.add(new JScrollPane(groupList), BorderLayout.WEST);
        panel.add(detailsPanel, BorderLayout.CENTER);

        // Add Group Button
        JButton addGroupBtn = new JButton("New Group");
        StyleHelper.applymodernStyle(addGroupBtn);
        addGroupBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter Group Name:");
            if (name != null && !name.trim().isEmpty()) {
                if (groupDAO.createGroup(name.trim())) {
                    models.Group newG = groupDAO.getAllGroups().stream().filter(g -> g.getName().equals(name.trim()))
                            .findFirst().orElse(null);
                    if (newG != null)
                        groupModel.addElement(newG);
                }
            }
        });
        panel.add(addGroupBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createGroupControlPanel(models.Group group) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        // Members List
        GroupDAO groupDAO = new GroupDAO();
        List<User> members = groupDAO.getGroupMembers(group.getId());
        DefaultListModel<String> memberModel = new DefaultListModel<>();
        for (User u : members)
            memberModel.addElement(u.getFullName() + " (" + u.getRole() + ")");
        JList<String> memberList = new JList<>(memberModel);

        panel.add(new JScrollPane(memberList), BorderLayout.CENTER);

        // Assignment Panel
        JPanel assignmentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // Since we don't have getAllProfessors yet, let's assume we can get all
        // non-students for simplicity or add a method.
        // For now, let's stay with students and maybe filter users.

        JButton assignMemberBtn = new JButton("Assign Member");
        StyleHelper.applymodernStyle(assignMemberBtn);
        assignMemberBtn.addActionListener(e -> showAssignMemberDialog(group, memberModel));

        assignmentPanel.add(assignMemberBtn);
        panel.add(assignmentPanel, BorderLayout.NORTH);

        return panel;
    }

    private void showAssignMemberDialog(models.Group group, DefaultListModel<String> memberModel) {
        JDialog dialog = new JDialog(mainApp, "Assign Member to " + group.getName(), true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Just for simplicity, fetch all non-admin users
        List<User> users = new ArrayList<>();
        // In a real app we'd have better filtering.
        // Let's use getStudentsForSupervisor as a proxy or just query all for now.
        try (Connection conn = db.DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE role IN ('STUDENT', 'PROFESSOR')")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String uname = rs.getString("username");
                String pass = rs.getString("password");
                String fullName = rs.getString("full_name");
                String role = rs.getString("role");
                if ("STUDENT".equals(role))
                    users.add(new Student(id, uname, pass, fullName));
                else
                    users.add(new models.Professor(id, uname, pass, fullName));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        JComboBox<User> userCombo = new JComboBox<>();
        for (User u : users)
            userCombo.addItem(u);
        userCombo.setRenderer(new DefaultListCellRenderer() {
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

        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Select User:"), gbc);
        gbc.gridy++;
        dialog.add(userCombo, gbc);

        JButton assignBtn = new JButton("Assign");
        StyleHelper.applymodernStyle(assignBtn);
        assignBtn.addActionListener(evt -> {
            User u = (User) userCombo.getSelectedItem();
            if (u != null) {
                db.GroupDAO dao = new db.GroupDAO();
                boolean success = false;
                if ("STUDENT".equals(u.getRole())) {
                    success = dao.assignStudentToGroup(group.getId(), u.getId());
                } else if ("PROFESSOR".equals(u.getRole())) {
                    success = dao.assignProfessorToGroup(group.getId(), u.getId());
                }

                if (success) {
                    memberModel.addElement(u.getFullName() + " (" + u.getRole() + ")");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Error assigning user.");
                }
            }
        });

        gbc.gridy++;
        dialog.add(assignBtn, gbc);
        dialog.setVisible(true);
    }

    private JPanel createSubjectsManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BG_COLOR);

        db.SubjectDAO subjectDAO = new db.SubjectDAO();
        DefaultListModel<models.Subject> subjectModel = new DefaultListModel<>();
        List<models.Subject> subjects = subjectDAO.getAllSubjects();
        for (models.Subject s : subjects)
            subjectModel.addElement(s);

        JList<models.Subject> subjectList = new JList<>(subjectModel);
        subjectList.setFont(StyleHelper.NORMAL_FONT);
        subjectList.setFixedCellWidth(150);

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.add(new JLabel("Select a subject to manage enrollments", SwingConstants.CENTER),
                BorderLayout.CENTER);

        subjectList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                models.Subject selected = subjectList.getSelectedValue();
                if (selected != null) {
                    detailsPanel.removeAll();
                    detailsPanel.add(createSubjectControlPanel(selected), BorderLayout.CENTER);
                    detailsPanel.setBackground(StyleHelper.BG_COLOR);
                    detailsPanel.revalidate();
                    detailsPanel.repaint();
                }
            }
        });

        panel.add(new JScrollPane(subjectList), BorderLayout.WEST);
        panel.add(detailsPanel, BorderLayout.CENTER);

        JButton addSubjectBtn = new JButton("New Subject");
        StyleHelper.applymodernStyle(addSubjectBtn);
        addSubjectBtn.addActionListener(e -> showCreateSubjectDialog(subjectModel));
        panel.add(addSubjectBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createSubjectControlPanel(models.Subject subject) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        db.SubjectDAO subjectDAO = new db.SubjectDAO();
        List<User> enrolled = subjectDAO.getEnrolledStudents(subject.getId());
        DefaultListModel<String> enrollmentModel = new DefaultListModel<>();
        for (User u : enrolled)
            enrollmentModel.addElement(u.getFullName() + " (" + u.getUsername() + ")");
        JList<String> enrolledList = new JList<>(enrollmentModel);

        panel.add(new JScrollPane(enrolledList), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton enrollBtn = new JButton("Enroll Student");
        StyleHelper.applymodernStyle(enrollBtn);
        enrollBtn.addActionListener(e -> showEnrollStudentDialog(subject, enrollmentModel));
        actionPanel.add(enrollBtn);
        panel.add(actionPanel, BorderLayout.NORTH);

        return panel;
    }

    private void showCreateSubjectDialog(DefaultListModel<models.Subject> subjectModel) {
        JDialog dialog = new JDialog(mainApp, "Create New Subject", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        List<User> professors = new ArrayList<>();
        try (Connection conn = db.DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE role = 'PROFESSOR'")) {
            while (rs.next()) {
                professors.add(new models.Professor(rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                        rs.getString("full_name")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        JComboBox<User> profCombo = new JComboBox<>(professors.toArray(new User[0]));
        profCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User)
                    setText(((User) value).getFullName());
                return this;
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Subject Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);
        gbc.gridx = 0;
        gbc.gridy++;
        dialog.add(new JLabel("Professor:"), gbc);
        gbc.gridx = 1;
        dialog.add(profCombo, gbc);

        JButton saveBtn = new JButton("Create");
        StyleHelper.applymodernStyle(saveBtn);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            User prof = (User) profCombo.getSelectedItem();
            if (!name.isEmpty() && prof != null) {
                if (new db.SubjectDAO().createSubject(name, prof.getId())) {
                    models.Subject newS = new db.SubjectDAO().getAllSubjects().stream()
                            .filter(s -> s.getName().equals(name)).findFirst().orElse(null);
                    if (newS != null)
                        subjectModel.addElement(newS);
                    dialog.dispose();
                }
            }
        });

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        dialog.add(saveBtn, gbc);
        dialog.setVisible(true);
    }

    private void showEnrollStudentDialog(models.Subject subject, DefaultListModel<String> enrollmentModel) {
        JDialog dialog = new JDialog(mainApp, "Enroll Student to " + subject.getName(), true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UserDAO userDAO = new UserDAO();
        List<Student> students = userDAO.getAllStudents();
        JComboBox<Student> studentCombo = new JComboBox<>(students.toArray(new Student[0]));
        studentCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student)
                    setText(((Student) value).getFullName());
                return this;
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Select Student:"), gbc);
        gbc.gridx = 1;
        dialog.add(studentCombo, gbc);

        JButton enrollBtn = new JButton("Enroll");
        StyleHelper.applymodernStyle(enrollBtn);
        enrollBtn.addActionListener(e -> {
            Student s = (Student) studentCombo.getSelectedItem();
            if (s != null) {
                if (new db.SubjectDAO().enrollStudent(s.getId(), subject.getId())) {
                    enrollmentModel.addElement(s.getFullName() + " (" + s.getUsername() + ")");
                    dialog.dispose();
                }
            }
        });

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        dialog.add(enrollBtn, gbc);
        dialog.setVisible(true);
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
