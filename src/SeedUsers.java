 import db.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SeedUsers {
    public static void main(String[] args) {
        System.out.println("Starting Database Seeding...");

        // Ensure tables exist
        DatabaseManager.initializeDatabase();

        try (Connection conn = DatabaseManager.getConnection()) {
            // Seed Admin
            if (addUser(conn, "admin@gmail.com", "admin521", "SUPERVISOR", "System Admin")) {
                System.out.println("Admin user created: admin@gmail.com / admin521");
            } else {
                System.out.println("Admin user already exists or error.");
            }

            // Seed Sample Student
            if (addUser(conn, "student@gmail.com", "student123", "STUDENT", "John Doe")) {
                System.out.println("Student user created: student@gmail.com");
            } else {
                System.out.println("Student user already exists.");
            }

            // Seed Another Student
            if (addUser(conn, "student2@gmail.com", "student123", "STUDENT", "Jane Smith")) {
                System.out.println("Student user created: student2@gmail.com");
            } else {
                System.out.println("Student 2 already exists.");
            }

            // Seed Professor
            if (addUser(conn, "prof@gmail.com", "prof123", "PROFESSOR", "Dr. Alan Turing")) {
                System.out.println("Professor user created: prof@gmail.com / prof123");
            } else {
                System.out.println("Professor user already exists.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Seeding completed.");
    }

    private static boolean addUser(Connection conn, String username, String password, String role, String fullName) {
        String sql = "INSERT INTO users(username, password, role, full_name) VALUES(?,?,?,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            pstmt.setString(4, fullName);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            
            return false;
        }
    }
}
