
package com.example.onlinequizapp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // --- IMPORTANT ---
    // Update these values with your actual MySQL database credentials.
    private static final String DB_NAME = "quiz_app";
    private static final String URL = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root"; // <-- Your DB username
    private static final String PASSWORD = "Swayang@1234"; // <-- Your DB password

    // No singleton connection — return a new Connection per request so callers can close them safely.

    private DatabaseConnection() {
        // Private constructor to prevent instantiation
    }

    public static Connection getConnection() {
        try {
            // Ensure the MySQL JDBC driver is loaded
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to the database. Please check your MySQL server and credentials.", e);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
            throw new RuntimeException("MySQL JDBC Driver not found. Please ensure it's in your classpath.", e);
        }
    }

    /**
     * Returns a connection to the MySQL server (without selecting a specific database).
     * Useful for creating the database itself if it doesn't exist yet.
     */
    public static Connection getServerConnection() {
        String serverUrl = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(serverUrl, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Server-level database connection failed!");
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to the MySQL server.", e);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
            throw new RuntimeException("MySQL JDBC Driver not found. Please ensure it's in your classpath.", e);
        }
    }

    public static String getDbName() {
        return DB_NAME;
    }

    public static void closeConnection() {
        // No-op when connections aren't pooled or stored. Individual DAO methods close connections they open.
    }
}
