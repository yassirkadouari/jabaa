package db;

import models.Group;
import models.User;
import models.Student;
import models.Professor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GroupDAO {

    public List<Group> getAllGroups() {
        List<Group> groups = new ArrayList<>();
        String sql = "SELECT * FROM groups";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                groups.add(new Group(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groups;
    }

    public boolean createGroup(String name) {
        String sql = "INSERT INTO groups(name) VALUES(?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignStudentToGroup(int groupId, int studentId) {
        String sql = "INSERT OR IGNORE INTO group_students(group_id, student_id) VALUES(?,?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, groupId);
            pstmt.setInt(2, studentId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignProfessorToGroup(int groupId, int professorId) {
        String sql = "INSERT OR IGNORE INTO group_professors(group_id, professor_id) VALUES(?,?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, groupId);
            pstmt.setInt(2, professorId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> getGroupMembers(int groupId) {
        List<User> members = new ArrayList<>();
        // Students
        String sqlStudents = "SELECT u.* FROM users u JOIN group_students gs ON u.id = gs.student_id WHERE gs.group_id = ?";
        // Professors
        String sqlProfs = "SELECT u.* FROM users u JOIN group_professors gp ON u.id = gp.professor_id WHERE gp.group_id = ?";

        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement(sqlStudents)) {
                pstmt.setInt(1, groupId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next())
                    members.add(mapUser(rs));
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlProfs)) {
                pstmt.setInt(1, groupId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next())
                    members.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return members;
    }

    public List<Group> getGroupsForProfessor(int professorId) {
        List<Group> groups = new ArrayList<>();
        String sql = "SELECT g.* FROM groups g JOIN group_professors gp ON g.id = gp.group_id WHERE gp.professor_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, professorId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                groups.add(new Group(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groups;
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
                return new models.Supervisor(id, uname, pass, fullName);
            case "PROFESSOR":
                return new Professor(id, uname, pass, fullName);
            default:
                return null;
        }
    }
}
