package db;

import models.Project;
import java.sql.*;
import java.util.List;

public class ProjectDAO {

    public java.util.List<Project> getProjectsByStudentId(int studentId) {
        java.util.List<Project> projects = new java.util.ArrayList<>();
        String sql = "SELECT * FROM projects WHERE student_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                projects.add(mapProject(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }

    public Project getProjectByStudentAndSupervisor(int studentId, int supervisorId) {
        String sql = "SELECT * FROM projects WHERE student_id = ? AND supervisor_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, supervisorId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapProject(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Project getProjectByStudentId(int studentId) {
        List<Project> projs = getProjectsByStudentId(studentId);
        return projs.isEmpty() ? null : projs.get(0);
    }

    public boolean createProject(Project project) {
        String sql = "INSERT INTO projects(title, description, student_id, supervisor_id, file_path, status, progress, grade, subject_id) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, project.getTitle());
            pstmt.setString(2, project.getDescription());
            pstmt.setInt(3, project.getStudentId());
            pstmt.setInt(4, project.getSupervisorId());
            pstmt.setString(5, project.getFilePath());
            pstmt.setString(6, project.getStatus());
            pstmt.setInt(7, project.getProgress());
            pstmt.setString(8, project.getGrade());
            pstmt.setInt(9, project.getSubjectId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProject(Project project) {
        String sql = "UPDATE projects SET title = ?, description = ?, supervisor_id = ?, file_path = ?, status = ?, progress = ?, grade = ?, subject_id = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, project.getTitle());
            pstmt.setString(2, project.getDescription());
            pstmt.setInt(3, project.getSupervisorId());
            pstmt.setString(4, project.getFilePath());
            pstmt.setString(5, project.getStatus());
            pstmt.setInt(6, project.getProgress());
            pstmt.setString(7, project.getGrade());
            pstmt.setInt(8, project.getSubjectId());
            pstmt.setInt(9, project.getId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateProjectFile(int projectId, String filePath) {
        String sql = "UPDATE projects SET file_path = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, filePath);
            pstmt.setInt(2, projectId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Project mapProject(ResultSet rs) throws SQLException {
        return new Project(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getInt("student_id"),
                rs.getInt("supervisor_id"),
                rs.getString("file_path"),
                rs.getString("status"),
                rs.getInt("progress"),
                rs.getString("grade"),
                rs.getInt("subject_id"));
    }
}
