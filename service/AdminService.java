package service;

import model.FoodItem;
import model.DeliveryPartner;
import util.InputHelper;
import util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;

public class AdminService {
    private final MenuService menuService = new MenuService();
    
    public void showAdminMenu() {
        while (true) {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. View Food Menu");
            System.out.println("2. Add Food Item");
            System.out.println("3. View Delivery Partners");
            System.out.println("4. Add Delivery Partner");
            System.out.println("5. Back to Main Menu");
            System.out.println("================================");
            
            int choice = InputHelper.getValidChoice(1, 5);
            
            switch (choice) {
                case 1 : menuService.displayMenu();
                break;
                case 2 : addFoodItem();
                break;
                case 3 : viewDeliveryPartners();
                break;
                case 4 : addDeliveryPartner();
                break;
                case 5 : { 
                	return;
                	}
            }
        }
    }
    
    private void addFoodItem() {
        try {
            System.out.print("Enter item name: ");
            String name = InputHelper.getStringInput();
            
            System.out.print("Enter item price: ");
            double price = InputHelper.getValidDouble();
            
            System.out.print("Enter item description: ");
            String description = InputHelper.getStringInput();
            
            FoodItem foodItem = new FoodItem();
            foodItem.setItemName(name);
            foodItem.setItemPrice(BigDecimal.valueOf(price));
            foodItem.setItemDescription(description);
            
            menuService.addMenuItem(foodItem);
            
        } catch (Exception e) {
            System.err.println("Error adding food item: " + e.getMessage());
        }
    }
    
    private void viewDeliveryPartners() {
        try {
            String query = "SELECT * FROM delivery_partners WHERE is_active = TRUE";
            
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(query);
                 ResultSet resultSet = statement.executeQuery()) {
                
                System.out.println("\n========== DELIVERY PARTNERS ==========");
                while (resultSet.next()) {
                    System.out.printf("%d. %s - %s%n", 
                                    resultSet.getInt("partner_id"),
                                    resultSet.getString("partner_name"),
                                    resultSet.getString("phone_number"));
                }
                System.out.println("=======================================");
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching delivery partners: " + e.getMessage());
        }
    }
    
    private void addDeliveryPartner() {
        try {
            System.out.print("Enter partner name: ");
            String name = InputHelper.getStringInput();
            
            System.out.print("Enter partner phone: ");
            String phone = InputHelper.getStringInput();
            
            String query = "INSERT INTO delivery_partners (partner_name, phone_number) VALUES (?, ?)";
            
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(query)) {
                
                statement.setString(1, name);
                statement.setString(2, phone);
                
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("  Delivery partner added successfully!");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding delivery partner: " + e.getMessage());
        }
    }
}
