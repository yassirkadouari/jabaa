package db;

import models.Professor;
import models.Student;
import models.Supervisor;
import models.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Student> getStudentsForSupervisor(int supervisorId) {
        // Find students who have a project supervised by this supervisor
        List<Student> students = new ArrayList<>();
        String sql = "SELECT u.* FROM users u " +
                "JOIN projects p ON u.id = p.student_id " +
                "WHERE p.supervisor_id = ? AND u.role = 'STUDENT'";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, supervisorId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                students.add((Student) mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'STUDENT'";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                students.add((Student) mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    // For Professor: Get students in subjects they teach
    public List<Student> getStudentsForProfessor(int professorId) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT DISTINCT u.* FROM users u " +
                "JOIN student_subjects ss ON u.id = ss.student_id " +
                "JOIN subjects s ON ss.subject_id = s.id " +
                "WHERE s.professor_id = ? AND u.role = 'STUDENT'";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, professorId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                students.add((Student) mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String uname = rs.getString("username");
        String pass = rs.getString("password");
        String fullName = rs.getString("full_name");
        String role = rs.getString("role");

        switch (role) {
            case "STUDENT":
                return new Student(id, uname, pass, fullName);
            case "SUPERVISOR":
                return new Supervisor(id, uname, pass, fullName);
            case "PROFESSOR":
                return new Professor(id, uname, pass, fullName);
            default:
                return null;
        }
    }

 
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users(username, password, role, full_name) VALUES(?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole());
            pstmt.setString(4, user.getFullName());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
