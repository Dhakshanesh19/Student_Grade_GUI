package com.wipro.studentgrade.dao;

import com.wipro.studentgrade.bean.StudentBean;
import java.sql.*;

/**
 * Data Access Object for Student operations
 */
public class StudentDAO {

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/studentgrade";
    private static final String DB_USER = "Dhax"; // Change as per your MySQL setup
    private static final String DB_PASSWORD = "root"; // Change as per your MySQL setup

    // Database connection
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }

    /**
     * Generates student ID using name initials and sequence
     */
    public String generateId(String name) {
        StringBuilder id = new StringBuilder();

        // Extract initials from name
        String[] nameParts = name.trim().split("\\s+");
        for (String part : nameParts) {
            if (!part.isEmpty()) {
                id.append(part.charAt(0));
            }
        }

        // Add sequence number
        try (Connection conn = getConnection()) {
            String query = "SELECT COUNT(*) + 1 as next_id FROM students WHERE student_id LIKE ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, id.toString().toUpperCase() + "%");

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int nextId = rs.getInt("next_id");
                id.append(String.format("%03d", nextId));
            }
        } catch (SQLException e) {
            System.err.println("Error generating ID: " + e.getMessage());
            // Fallback - use timestamp
            id.append(System.currentTimeMillis() % 1000);
        }

        return id.toString().toUpperCase();
    }

    /**
     * Inserts student record and returns result message
     */
    public String insertStudent(StudentBean bean) {
        String insertQuery = "INSERT INTO students (student_id, name, mark1, mark2, mark3, mark4, mark5, total, average_marks, grade) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {

            pstmt.setString(1, bean.getStudentId());
            pstmt.setString(2, bean.getName());
            pstmt.setInt(3, bean.getMark1());
            pstmt.setInt(4, bean.getMark2());
            pstmt.setInt(5, bean.getMark3());
            pstmt.setInt(6, bean.getMark4());
            pstmt.setInt(7, bean.getMark5());
            pstmt.setInt(8, bean.getTotal());
            pstmt.setInt(9, bean.getAverage());
            pstmt.setString(10, bean.getGrade());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                return "Student record inserted successfully! Student ID: " + bean.getStudentId();
            } else {
                return "Failed to insert student record.";
            }

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Initialize database and create table if not exists
     */
    public void initializeDatabase() {
        String createTableQuery = "CREATE TABLE IF NOT EXISTS students (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id VARCHAR(10) UNIQUE NOT NULL, " +
                "name VARCHAR(100) NOT NULL, " +
                "mark1 INT NOT NULL, " +
                "mark2 INT NOT NULL, " +
                "mark3 INT NOT NULL, " +
                "mark4 INT NOT NULL, " +
                "mark5 INT NOT NULL, " +
                "total INT NOT NULL, " +
                "average_marks INT NOT NULL, " +
                "grade VARCHAR(1) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(createTableQuery);
            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
}