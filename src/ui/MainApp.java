package ui;

import db.DatabaseManager;
import models.User;

import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LoginPanel loginPanel;
    private StudentDashboard studentDashboard;
    private SupervisorDashboard supervisorDashboard;

    public MainApp() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Panel.background", StyleHelper.BG_COLOR);
            UIManager.put("Label.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("Label.font", StyleHelper.NORMAL_FONT);
            UIManager.put("Button.background", StyleHelper.CARD_BG);
            UIManager.put("Button.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("Button.font", StyleHelper.NORMAL_FONT);
            UIManager.put("TabbedPane.background", StyleHelper.BG_COLOR);
            UIManager.put("TabbedPane.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("TabbedPane.selected", StyleHelper.CARD_BG);
            UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
            UIManager.put("TabbedPane.borderHighlightColor", StyleHelper.BORDER_COLOR);
            UIManager.put("TabbedPane.darkShadow", StyleHelper.BG_COLOR);
            UIManager.put("TabbedPane.focus", StyleHelper.PRIMARY_COLOR);
            UIManager.put("TabbedPane.tabAreaBackground", StyleHelper.BG_COLOR);
            UIManager.put("TabbedPane.unselectedBackground", StyleHelper.BG_COLOR);

            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("Table.gridColor", StyleHelper.BORDER_COLOR);
            UIManager.put("Table.selectionBackground", StyleHelper.PRIMARY_COLOR);
            UIManager.put("Table.selectionForeground", Color.WHITE);

            UIManager.put("TableHeader.background", StyleHelper.BG_COLOR);
            UIManager.put("TableHeader.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("TableHeader.font", StyleHelper.SUBHEADER_FONT);
            UIManager.put("TableHeader.opaque", true);
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("TextField.caretForeground", Color.BLACK);
            UIManager.put("PasswordField.background", Color.WHITE);
            UIManager.put("PasswordField.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("TextArea.background", Color.WHITE);
            UIManager.put("TextArea.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("ScrollPane.background", StyleHelper.BG_COLOR);
            UIManager.put("Viewport.background", StyleHelper.BG_COLOR);
            UIManager.put("List.background", Color.WHITE);
            UIManager.put("List.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("List.selectionBackground", StyleHelper.PRIMARY_COLOR);
            UIManager.put("List.selectionForeground", Color.WHITE);
            UIManager.put("ComboBox.background", StyleHelper.CARD_BG);
            UIManager.put("ComboBox.foreground", StyleHelper.TEXT_COLOR);
            UIManager.put("ComboBox.selectionBackground", StyleHelper.PRIMARY_COLOR);
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            UIManager.put("ProgressBar.background", StyleHelper.CARD_BG);
            UIManager.put("ProgressBar.foreground", StyleHelper.PRIMARY_COLOR);
            UIManager.put("ProgressBar.selectionBackground", Color.WHITE);
            UIManager.put("ProgressBar.selectionForeground", StyleHelper.TEXT_COLOR);
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Student Project Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700); // Larger size
        setLocationRelativeTo(null);

        // Initialize Database
        DatabaseManager.initializeDatabase();

        // Setup CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(StyleHelper.BG_COLOR);

        // Create Panels
        loginPanel = new LoginPanel(this);
        mainPanel.add(loginPanel, "LOGIN");

        add(mainPanel);
    }

    public void showLogin() {
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void loginSuccess(User user) {
        if (user.getRole().equals("STUDENT")) {
            studentDashboard = new StudentDashboard(user, this);
            mainPanel.add(studentDashboard, "STUDENT_DASH");
            cardLayout.show(mainPanel, "STUDENT_DASH");
        } else if (user.getRole().equals("PROFESSOR")) {
            ProfessorDashboard profDash = new ProfessorDashboard(user, this);
            mainPanel.add(profDash, "PROFESSOR_DASH");
            cardLayout.show(mainPanel, "PROFESSOR_DASH");
        } else {
            // Supervisor (Admin)
            supervisorDashboard = new SupervisorDashboard(user, this);
            mainPanel.add(supervisorDashboard, "SUPERVISOR_DASH");
            cardLayout.show(mainPanel, "SUPERVISOR_DASH");
        }
    }

    public void logout() {
  
        if (studentDashboard != null)
            mainPanel.remove(studentDashboard);
        if (supervisorDashboard != null)
            mainPanel.remove(supervisorDashboard);

        studentDashboard = null;
        supervisorDashboard = null;

        showLogin();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainApp().setVisible(true);
        });
    }
}
