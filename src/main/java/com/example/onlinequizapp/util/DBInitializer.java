package com.example.onlinequizapp.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.stream.Collectors;

public class DBInitializer {

    public static void initDatabase() {
        try {
            // Try to obtain a connection to the configured database
            DatabaseConnection.getConnection();
            // DB exists — try to seed sample data if needed
            seedSampleDataIfNeeded();
            System.out.println("Database already initialized.");
            return;
        } catch (RuntimeException e) {
            System.out.println("Database not ready — attempting to create it from schema.sql");
            try (Connection serverConn = DatabaseConnection.getServerConnection()) {
                // Read schema.sql from classpath (src/main/resources/schema.sql)
                try (InputStream in = DBInitializer.class.getResourceAsStream("/schema.sql")) {
                    if (in == null) {
                        System.err.println("schema.sql not found on classpath. Please add it under src/main/resources.");
                        return;
                    }

                    String sql = new BufferedReader(new InputStreamReader(in)).lines().collect(Collectors.joining("\n"));

                    // Split statements by semicolon and execute them one by one
                    String[] statements = sql.split(";\\s*\n");
                    try (Statement stmt = serverConn.createStatement()) {
                        for (String s : statements) {
                            String trimmed = s.trim();
                            if (trimmed.isEmpty()) continue;
                            // Skip comments
                            if (trimmed.startsWith("--")) continue;
                            stmt.execute(trimmed);
                        }
                    }
                } catch (Exception fileEx) {
                    System.err.println("Error while reading or executing schema.sql: " + fileEx.getMessage());
                    fileEx.printStackTrace();
                }
                // After executing schema statements, try to connect to the DB again to ensure it's there
                DatabaseConnection.getConnection();
                // Seed the database with a sample quiz if none exist
                seedSampleDataIfNeeded();
                System.out.println("Database initialized from schema.sql successfully.");
            } catch (SQLException ex) {
                System.err.println("Failed to initialize database: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private static void seedSampleDataIfNeeded() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) AS cnt FROM quizzes")) {
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    int count = rs.getInt("cnt");
                    if (count > 0) {
                        System.out.println("Quizzes already exist - skipping sample data seeding.");
                        return;
                    }
                }
            }

            // Get admin user id
            int adminId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM users WHERE username = 'admin' LIMIT 1")) {
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    adminId = rs.getInt("id");
                }
            }

            if (adminId == -1) {
                System.out.println("Admin user not present — skipping quiz seeding.");
                return;
            }

            // Create a sample quiz
            String insertQuizSql = "INSERT INTO quizzes (title, description, created_by) VALUES (?, ?, ?)";
            int quizId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuizSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, "Java Basics");
                pstmt.setString(2, "Introductory quiz to basic Java concepts.");
                pstmt.setInt(3, adminId);
                pstmt.executeUpdate();
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        quizId = rs.getInt(1);
                    }
                }
            }

            if (quizId == -1) {
                System.err.println("Failed to create sample quiz.");
                return;
            }

            // Insert questions and options
            String insertQuestionSql = "INSERT INTO questions (quiz_id, question_text) VALUES (?, ?)";
            String insertOptionSql = "INSERT INTO options (question_id, option_text, is_correct) VALUES (?, ?, ?)";

            // Question 1
            int q1Id = -1;
            try (PreparedStatement qPstmt = conn.prepareStatement(insertQuestionSql, Statement.RETURN_GENERATED_KEYS)) {
                qPstmt.setInt(1, quizId);
                qPstmt.setString(2, "What keyword is used to define a class in Java?");
                qPstmt.executeUpdate();
                try (ResultSet rs = qPstmt.getGeneratedKeys()) {
                    if (rs.next()) q1Id = rs.getInt(1);
                }
            }
            if (q1Id != -1) {
                try (PreparedStatement oPstmt = conn.prepareStatement(insertOptionSql)) {
                    oPstmt.setInt(1, q1Id);
                    oPstmt.setString(2, "class");
                    oPstmt.setBoolean(3, true);
                    oPstmt.addBatch();
                    oPstmt.setInt(1, q1Id);
                    oPstmt.setString(2, "def");
                    oPstmt.setBoolean(3, false);
                    oPstmt.addBatch();
                    oPstmt.setInt(1, q1Id);
                    oPstmt.setString(2, "struct");
                    oPstmt.setBoolean(3, false);
                    oPstmt.addBatch();
                    oPstmt.executeBatch();
                }
            }

            // Question 2
            int q2Id = -1;
            try (PreparedStatement qPstmt = conn.prepareStatement(insertQuestionSql, Statement.RETURN_GENERATED_KEYS)) {
                qPstmt.setInt(1, quizId);
                qPstmt.setString(2, "Which method is the standard entry point in a Java application?");
                qPstmt.executeUpdate();
                try (ResultSet rs = qPstmt.getGeneratedKeys()) {
                    if (rs.next()) q2Id = rs.getInt(1);
                }
            }
            if (q2Id != -1) {
                try (PreparedStatement oPstmt = conn.prepareStatement(insertOptionSql)) {
                    oPstmt.setInt(1, q2Id);
                    oPstmt.setString(2, "main");
                    oPstmt.setBoolean(3, true);
                    oPstmt.addBatch();
                    oPstmt.setInt(1, q2Id);
                    oPstmt.setString(2, "start");
                    oPstmt.setBoolean(3, false);
                    oPstmt.addBatch();
                    oPstmt.setInt(1, q2Id);
                    oPstmt.setString(2, "run");
                    oPstmt.setBoolean(3, false);
                    oPstmt.addBatch();
                    oPstmt.executeBatch();
                }
            }

            // Question 3
            int q3Id = -1;
            try (PreparedStatement qPstmt = conn.prepareStatement(insertQuestionSql, Statement.RETURN_GENERATED_KEYS)) {
                qPstmt.setInt(1, quizId);
                qPstmt.setString(2, "Which operator is used for string concatenation in Java?");
                qPstmt.executeUpdate();
                try (ResultSet rs = qPstmt.getGeneratedKeys()) {
                    if (rs.next()) q3Id = rs.getInt(1);
                }
            }
            if (q3Id != -1) {
                try (PreparedStatement oPstmt = conn.prepareStatement(insertOptionSql)) {
                    oPstmt.setInt(1, q3Id);
                    oPstmt.setString(2, "+");
                    oPstmt.setBoolean(3, true);
                    oPstmt.addBatch();
                    oPstmt.setInt(1, q3Id);
                    oPstmt.setString(2, "&");
                    oPstmt.setBoolean(3, false);
                    oPstmt.addBatch();
                    oPstmt.setInt(1, q3Id);
                    oPstmt.setString(2, "concat");
                    oPstmt.setBoolean(3, false);
                    oPstmt.addBatch();
                    oPstmt.executeBatch();
                }
            }

            System.out.println("Sample quiz seeded (ID: " + quizId + ").");
        } catch (SQLException e) {
            System.err.println("Failed to seed sample quiz data: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
