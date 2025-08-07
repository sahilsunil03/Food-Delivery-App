package service;

import util.DatabaseConnection;
import java.sql.Connection;

public class DatabaseService {
    
    public static void testConnection() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("Database connected successfully!");
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            throw new RuntimeException("Cannot connect to database", e);
        }
    }
}