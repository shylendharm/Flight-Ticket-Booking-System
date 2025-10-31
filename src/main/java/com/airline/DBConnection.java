package com.airline;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.nio.file.Path;

public class DBConnection {

    // DB file path using a path relative to the web application directory
    private static final String DB_FILE = "./db/airline_db.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;
    
    // Static block to initialize database tables when the class is loaded
    static {
        initializeDatabase();
    }

    // Load the SQLite driver and return connection
    public static Connection getConnection() {
        try {
            // Create database directory if it doesn't exist
            Path dbPath = Paths.get(DB_FILE);
            Path dbDir = dbPath.getParent();
            if (dbDir != null && !Files.exists(dbDir)) {
                Files.createDirectories(dbDir);
            }

            // Load SQLite JDBC driver (optional in modern Java, but safe)
            Class.forName("org.sqlite.JDBC");

            // Create connection
            Connection conn = DriverManager.getConnection(URL);

            if (conn != null) {
                System.out.println("Connected to SQLite database at: " + URL);
            }

            return conn;
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found.");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("Failed to connect to SQLite database.");
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.err.println("Failed to create database directory.");
            e.printStackTrace();
            return null;
        }
    }
    
    // Initialize database tables
    private static void initializeDatabase() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                // Create users table for authentication
                String createUsersTable = "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password TEXT NOT NULL, email TEXT, created_at DATETIME DEFAULT CURRENT_TIMESTAMP)";
                try (PreparedStatement stmt = conn.prepareStatement(createUsersTable)) {
                    stmt.execute();
                }
                
                // Create flights table with capacity
                String createFlightsTable = "CREATE TABLE IF NOT EXISTS flights (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, fromCity TEXT NOT NULL, toCity TEXT NOT NULL, capacity INTEGER DEFAULT 100)";
                try (PreparedStatement stmt = conn.prepareStatement(createFlightsTable)) {
                    stmt.execute();
                }
                
                // Create passengers table with foreign key reference to flights and seat number
                String createPassengersTable = "CREATE TABLE IF NOT EXISTS passengers (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT NOT NULL, flight_id INTEGER, seat_number INTEGER, FOREIGN KEY(flight_id) REFERENCES flights(id))";
                try (PreparedStatement stmt = conn.prepareStatement(createPassengersTable)) {
                    stmt.execute();
                }
                
                // Add capacity column to flights table if it doesn't exist (for existing databases)
                try {
                    String addCapacityColumn = "ALTER TABLE flights ADD COLUMN capacity INTEGER DEFAULT 100";
                    PreparedStatement stmt = conn.prepareStatement(addCapacityColumn);
                    stmt.execute();
                } catch (SQLException e) {
                    // Column may already exist, ignore error
                }
                
                // Add seat_number column to passengers table if it doesn't exist (for existing databases)
                try {
                    String addSeatNumberColumn = "ALTER TABLE passengers ADD COLUMN seat_number INTEGER";
                    PreparedStatement stmt = conn.prepareStatement(addSeatNumberColumn);
                    stmt.execute();
                } catch (SQLException e) {
                    // Column may already exist, ignore error
                }
                
                // Add a default admin user if no users exist
                addDefaultUser(conn);
                
                System.out.println("Database tables initialized successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Add a default admin user if no users exist
    private static void addDefaultUser(Connection conn) {
        try {
            // Check if any users exist
            String checkUsersQuery = "SELECT COUNT(*) FROM users";
            try (PreparedStatement stmt = conn.prepareStatement(checkUsersQuery)) {
                java.sql.ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    // No users exist, add default admin user
                    String insertUserQuery = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertUserQuery)) {
                        insertStmt.setString(1, "admin");
                        insertStmt.setString(2, hashPassword("password")); // Hash the default password
                        insertStmt.setString(3, "admin@airlines.com");
                        insertStmt.executeUpdate();
                        System.out.println("Default admin user created with username 'admin' and default password.");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding default user: " + e.getMessage());
        }
    }
    
    // Method to hash password using SHA-256
    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            System.err.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }
    
    // Method to verify user credentials
    public static boolean verifyUser(String username, String password) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                String query = "SELECT password FROM users WHERE username = ?";
                try (PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setString(1, username);
                    java.sql.ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        String storedHash = rs.getString("password");
                        String inputHash = hashPassword(password);
                        return storedHash != null && storedHash.equals(inputHash);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error verifying user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // Method to create a new user
    public static boolean createUser(String username, String password, String email) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                // Check if user already exists
                String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                    checkStmt.setString(1, username);
                    java.sql.ResultSet rs = checkStmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        return false; // User already exists
                    }
                }
                
                // Insert new user
                String insertQuery = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                    insertStmt.setString(1, username);
                    insertStmt.setString(2, hashPassword(password));
                    insertStmt.setString(3, email);
                    insertStmt.executeUpdate();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}


