package service;

import model.FoodItem;
import util.DatabaseConnection;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MenuService {
    
    public void displayMenu() {
        try {
            List<FoodItem> menuItems = getAllMenuItems();
            
            if (menuItems.isEmpty()) {
                System.out.println("No menu items available.");
                return;
            }
            
            System.out.println("\n========== FOOD MENU ==========");
            for (FoodItem item : menuItems) {
                System.out.printf("%d. %s - ₹%.2f%n", 
                                item.getItemId(), item.getItemName(), item.getItemPrice());
                System.out.printf("   %s%n%n", item.getItemDescription());
            }
            System.out.println("===============================");
            
        } catch (Exception e) {
            System.err.println("Error displaying menu: " + e.getMessage());
        }
    }
    
    public List<FoodItem> getAllMenuItems() throws SQLException {
        List<FoodItem> foodItems = new ArrayList<>();
        String query = "SELECT * FROM food_items WHERE is_available = TRUE ORDER BY item_name";
        
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                FoodItem item = new FoodItem();
                item.setItemId(resultSet.getInt("item_id"));
                item.setItemName(resultSet.getString("item_name"));
                item.setItemPrice(resultSet.getBigDecimal("item_price"));
                item.setItemDescription(resultSet.getString("item_description"));
                item.setAvailable(resultSet.getBoolean("is_available"));
                foodItems.add(item);
            }
        }
        
        return foodItems;
    }
    
    public FoodItem getMenuItemById(int itemId) throws SQLException {
        String query = "SELECT * FROM food_items WHERE item_id = ? AND is_available = TRUE";
        
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            
            statement.setInt(1, itemId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    FoodItem item = new FoodItem();
                    item.setItemId(resultSet.getInt("item_id"));
                    item.setItemName(resultSet.getString("item_name"));
                    item.setItemPrice(resultSet.getBigDecimal("item_price"));
                    item.setItemDescription(resultSet.getString("item_description"));
                    item.setAvailable(resultSet.getBoolean("is_available"));
                    return item;
                }
            }
        }
        return null;
    }
    
    public void addMenuItem(FoodItem foodItem) throws SQLException {
        String query = "INSERT INTO food_items (item_name, item_price, item_description) VALUES (?, ?, ?)";
        
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            
            statement.setString(1, foodItem.getItemName());
            statement.setBigDecimal(2, foodItem.getItemPrice());
            statement.setString(3, foodItem.getItemDescription());
            
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Menu item added successfully!");
            }
        }
    }
}
