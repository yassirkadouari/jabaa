package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:student_project.db";
    private static Connection connection;

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Ensure driver is loaded
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                // For modern Java/JDBC, explicit loading might not be needed if jar is in
                // classpath,
                // but good for compatibility.
                System.err.println("SQLite JDBC Driver not found: " + e.getMessage());
            }
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {

            // Users Table
            String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "role TEXT NOT NULL," + // STUDENT, SUPERVISOR, PROFESSOR
                    "full_name TEXT NOT NULL" +
                    ");";
            stmt.execute(createUsers);

            // Projects Table
            String createProjects = "CREATE TABLE IF NOT EXISTS projects (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "file_path TEXT," + // Added file_path
                    "student_id INTEGER," +
                    "supervisor_id INTEGER," +
                    "status TEXT DEFAULT 'In Progress'," +
                    "progress INTEGER DEFAULT 0," +
                    "grade TEXT DEFAULT NULL," +
                    "subject_id INTEGER DEFAULT 0," +
                    "FOREIGN KEY(student_id) REFERENCES users(id)," +
                    "FOREIGN KEY(supervisor_id) REFERENCES users(id)," +
                    "FOREIGN KEY(subject_id) REFERENCES subjects(id)" +
                    ");";
            stmt.execute(createProjects);

            // Simple migration: check if column exists, if not add it (catch exception if
            // exists or use PRAGMA)
            // For simplicity in this prototype, we'll try to add it and ignore error if it
            // exists
            try {
                stmt.execute("ALTER TABLE projects ADD COLUMN file_path TEXT");
            } catch (SQLException e) {
            }
            try {
                stmt.execute("ALTER TABLE projects ADD COLUMN status TEXT DEFAULT 'In Progress'");
            } catch (SQLException e) {
            }
            try {
                stmt.execute("ALTER TABLE projects ADD COLUMN progress INTEGER DEFAULT 0");
            } catch (SQLException e) {
            }
            try {
                stmt.execute("ALTER TABLE projects ADD COLUMN grade TEXT DEFAULT NULL");
            } catch (SQLException e) {
            }
            try {
                stmt.execute("ALTER TABLE projects ADD COLUMN subject_id INTEGER DEFAULT 0");
            } catch (SQLException e) {
            }

            // Subjects Table
            String createSubjects = "CREATE TABLE IF NOT EXISTS subjects (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "professor_id INTEGER," +
                    "FOREIGN KEY(professor_id) REFERENCES users(id)" +
                    ");";
            stmt.execute(createSubjects);

            // Student_Subjects Table (Many-to-Many)
            String createStudentSubjects = "CREATE TABLE IF NOT EXISTS student_subjects (" +
                    "student_id INTEGER," +
                    "subject_id INTEGER," +
                    "PRIMARY KEY (student_id, subject_id)," +
                    "FOREIGN KEY(student_id) REFERENCES users(id)," +
                    "FOREIGN KEY(subject_id) REFERENCES subjects(id)" +
                    ");";
            stmt.execute(createStudentSubjects);

            // Messages Table
            String createMessages = "CREATE TABLE IF NOT EXISTS messages (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "sender_id INTEGER," +
                    "receiver_id INTEGER," +
                    "content TEXT NOT NULL," +
                    "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(sender_id) REFERENCES users(id)," +
                    "FOREIGN KEY(receiver_id) REFERENCES users(id)" +
                    ");";
            stmt.execute(createMessages);

            // Groups Table
            String createGroups = "CREATE TABLE IF NOT EXISTS groups (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT UNIQUE NOT NULL" +
                    ");";
            stmt.execute(createGroups);

            // Group Members (Students)
            String createGroupStudents = "CREATE TABLE IF NOT EXISTS group_students (" +
                    "group_id INTEGER," +
                    "student_id INTEGER," +
                    "PRIMARY KEY (group_id, student_id)," +
                    "FOREIGN KEY(group_id) REFERENCES groups(id) ON DELETE CASCADE," +
                    "FOREIGN KEY(student_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ");";
            stmt.execute(createGroupStudents);

            // Group Members (Professors)
            String createGroupProfessors = "CREATE TABLE IF NOT EXISTS group_professors (" +
                    "group_id INTEGER," +
                    "professor_id INTEGER," +
                    "PRIMARY KEY (group_id, professor_id)," +
                    "FOREIGN KEY(group_id) REFERENCES groups(id) ON DELETE CASCADE," +
                    "FOREIGN KEY(professor_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ");";
            stmt.execute(createGroupProfessors);

            // Seed Admin User
            String checkAdmin = "SELECT count(*) FROM users WHERE username = 'admin@gmail.com'";
            boolean adminExists = false;
            try (java.sql.ResultSet rs = stmt.executeQuery(checkAdmin)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    adminExists = true;
                }
            }

            if (!adminExists) {
                String insertAdmin = "INSERT INTO users(username, password, role, full_name) " +
                        "VALUES('admin@gmail.com', 'admin521', 'SUPERVISOR', 'Administrator')";
                stmt.execute(insertAdmin);
                System.out.println("Admin user created.");
            }

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
