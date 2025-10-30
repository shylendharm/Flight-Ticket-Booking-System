package com.airline;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.nio.file.Path;

public class DBConnection {

    // DB file path using a path relative to the project directory
    private static final String DB_FILE = "db/airline_db.db";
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
                
                System.out.println("Database tables initialized successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


