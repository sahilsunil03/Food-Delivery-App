package service;

import model.*;
import util.InputHelper;
import util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;

public class CustomerService {
    private final MenuService menuService = new MenuService();
    private final OrderService orderService = new OrderService();
    private final PaymentService paymentService = new PaymentService();
    
    public void showCustomerMenu() {
        Customer currentCustomer = customerLogin();
        if (currentCustomer == null) {
            System.out.println("Login failed. Returning to main menu.");
            return;
        }
        
        Cart customerCart = new Cart();
        
        while (true) {
            System.out.println("\n========== CUSTOMER MENU ==========");
            System.out.println("1. View Food Menu");
            System.out.println("2. Add Item to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Place Order");
            System.out.println("5. Clear Cart");
            System.out.println("6. Logout");
            System.out.println("===================================");
            
            int choice = InputHelper.getValidChoice(1, 6);
            
            switch (choice) {
                case 1 : menuService.displayMenu();
                case 2 : addItemToCart(customerCart);
                case 3 : viewCart(customerCart);
                case 4 : placeOrder(currentCustomer, customerCart);
                case 5 : { customerCart.clear(); System.out.println("Cart cleared!"); }
                case 6 : { return; }
            }
        }
    }
    
    private Customer customerLogin() {
        System.out.println("\n========== CUSTOMER LOGIN ==========");
        System.out.print("Enter your name: ");
        String name = InputHelper.getStringInput();
        
        System.out.print("Enter your phone number: ");
        String phone = InputHelper.getStringInput();
        
        System.out.print("Enter your address: ");
        String address = InputHelper.getStringInput();
        
        
        try {
            String query = "INSERT INTO customers (customer_name, phone_number, address) VALUES (?, ?, ?)";
            
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                
                statement.setString(1, name);
                statement.setString(2, phone);
                statement.setString(3, address);
                
                statement.executeUpdate();
                
                ResultSet generatedKeys = statement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    Customer customer = new Customer();
                    customer.setCustomerId(generatedKeys.getInt(1));
                    customer.setCustomerName(name);
                    customer.setPhoneNumber(phone);
                    customer.setAddress(address);
                    return customer;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving customer: " + e.getMessage());
        }
        
        return null;
    }
    
    private void addItemToCart(Cart cart) {
        try {
            menuService.displayMenu();
            System.out.print("Enter food item ID: ");
            int itemId = InputHelper.getValidChoice(1, Integer.MAX_VALUE);
            
            FoodItem selectedItem = menuService.getMenuItemById(itemId);
            if (selectedItem == null) {
                System.out.println("❌ Invalid item ID!");
                return;
            }
            
            System.out.print("Enter quantity: ");
            int quantity = InputHelper.getValidChoice(1, 50);
            
            cart.addItem(selectedItem, quantity);
            System.out.println(" Item added to cart!");
            
        } catch (Exception e) {
            System.err.println("Error adding item to cart: " + e.getMessage());
        }
    }
    
    private void viewCart(Cart cart) {
        if (cart.isEmpty()) {
            System.out.println(" Your cart is empty");
            return;
        }
        
        System.out.println("\n========== YOUR CART ==========");
        cart.getCartItems().forEach((item, quantity) -> {
            BigDecimal itemTotal = item.getItemPrice().multiply(BigDecimal.valueOf(quantity));
            System.out.printf("%-25s x%d = ₹%.2f%n", item.getItemName(), quantity, itemTotal);
        });
        
        System.out.println("-------------------------------");
        System.out.printf("Cart Total: ₹%.2f%n", cart.calculateTotal());
        
        BigDecimal discount = orderService.calculateDiscount(cart.calculateTotal());
        if (discount.compareTo(BigDecimal.ZERO) > 0) {
            System.out.printf("Discount: ₹%.2f%n", discount);
            System.out.printf("Final Amount: ₹%.2f%n", cart.calculateTotal().subtract(discount));
        }
        System.out.println("===============================");
    }
    
    private void placeOrder(Customer customer, Cart cart) {
        if (cart.isEmpty()) {
            System.out.println("Cannot place order. Your cart is empty.");
            return;
        }
        
        try {
            viewCart(cart);
            
            String paymentMethod = paymentService.selectPaymentMethod();
            
            Order placedOrder = orderService.processOrder(customer, cart, paymentMethod);
            orderService.printInvoice(placedOrder, cart.getCartItems());
            
            cart.clear();
            System.out.println("\n Order placed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error placing order: " + e.getMessage());
        }
    }
}
