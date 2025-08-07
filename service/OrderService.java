package service;

import model.*;
import util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Map;

public class OrderService {
    private static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("500");
    private static final BigDecimal DISCOUNT_AMOUNT = new BigDecimal("50");
    
    public BigDecimal calculateDiscount(BigDecimal orderTotal) {
        if (orderTotal.compareTo(DISCOUNT_THRESHOLD) > 0) {
            return DISCOUNT_AMOUNT;
        }
        return BigDecimal.ZERO;
    }
    
    public Order processOrder(Customer customer, Cart cart, String paymentMethod) throws SQLException {
        BigDecimal orderTotal = cart.calculateTotal();
        BigDecimal discountAmount = calculateDiscount(orderTotal);
        BigDecimal finalAmount = orderTotal.subtract(discountAmount);
        
        
        DeliveryPartner partner = getRandomDeliveryPartner();
        
        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderTotal(orderTotal);
        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);
        order.setPaymentMethod(paymentMethod);
        order.setDeliveryPartner(partner);
        
       
        int orderId = saveOrderToDatabase(order, cart.getCartItems());
        order.setOrderId(orderId);
        
        return order;
    }
    
    private DeliveryPartner getRandomDeliveryPartner() throws SQLException {
        String query = "SELECT * FROM delivery_partners WHERE is_active = TRUE ORDER BY RAND() LIMIT 1";
        
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            
            if (resultSet.next()) {
                DeliveryPartner partner = new DeliveryPartner();
                partner.setPartnerId(resultSet.getInt("partner_id"));
                partner.setPartnerName(resultSet.getString("partner_name"));
                partner.setPhoneNumber(resultSet.getString("phone_number"));
                return partner;
            }
        }
        
        throw new SQLException("No delivery partners available");
    }
    
    private int saveOrderToDatabase(Order order, Map<FoodItem, Integer> cartItems) throws SQLException {
        Connection connection = DatabaseConnection.getConnection();
        connection.setAutoCommit(false);
        
        try {
          
            String orderQuery = "INSERT INTO orders (customer_id, partner_id, order_total, discount_amount, final_amount, payment_method) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement orderStatement = connection.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);
            
            orderStatement.setInt(1, order.getCustomer().getCustomerId());
            orderStatement.setInt(2, order.getDeliveryPartner().getPartnerId());
            orderStatement.setBigDecimal(3, order.getOrderTotal());
            orderStatement.setBigDecimal(4, order.getDiscountAmount());
            orderStatement.setBigDecimal(5, order.getFinalAmount());
            orderStatement.setString(6, order.getPaymentMethod());
            
            orderStatement.executeUpdate();
            
          
            ResultSet generatedKeys = orderStatement.getGeneratedKeys();
            int orderId = 0;
            if (generatedKeys.next()) {
                orderId = generatedKeys.getInt(1);
            }
            
           
            String itemQuery = "INSERT INTO order_items (order_id, item_id, quantity, unit_price, total_price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement itemStatement = connection.prepareStatement(itemQuery);
            
            for (Map.Entry<FoodItem, Integer> entry : cartItems.entrySet()) {
                FoodItem item = entry.getKey();
                int quantity = entry.getValue();
                BigDecimal totalPrice = item.getItemPrice().multiply(BigDecimal.valueOf(quantity));
                
                itemStatement.setInt(1, orderId);
                itemStatement.setInt(2, item.getItemId());
                itemStatement.setInt(3, quantity);
                itemStatement.setBigDecimal(4, item.getItemPrice());
                itemStatement.setBigDecimal(5, totalPrice);
                itemStatement.addBatch();
            }
            
            itemStatement.executeBatch();
            connection.commit();
            return orderId;
            
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.close();
        }
    }
    
    public void printInvoice(Order order, Map<FoodItem, Integer> orderItems) {
        System.out.println("-----------------------------------------");
        System.out.println("                 INVOICE                 ");
        System.out.println("-----------------------------------------");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Customer: " + order.getCustomer().getCustomerName());
        System.out.println("Phone: " + order.getCustomer().getPhoneNumber());
        System.out.println("-----------------------------------------");
        System.out.println("ITEMS ORDERED:");
        
        for (Map.Entry<FoodItem, Integer> entry : orderItems.entrySet()) {
            FoodItem item = entry.getKey();
            int quantity = entry.getValue();
            BigDecimal itemTotal = item.getItemPrice().multiply(BigDecimal.valueOf(quantity));
            
            System.out.printf("%-25s x%d  ₹%.2f%n", 
                            item.getItemName(), quantity, itemTotal);
        }
        
        System.out.println("-------------------------");
        System.out.printf("Subtotal:          ₹%.2f%n", order.getOrderTotal());
        System.out.printf("Discount:          ₹%.2f%n", order.getDiscountAmount());
        System.out.printf("TOTAL AMOUNT:      ₹%.2f%n", order.getFinalAmount());
        System.out.println("-------------------------");
        System.out.println("Payment Method: " + order.getPaymentMethod());
        System.out.println("Delivery Partner: " + order.getDeliveryPartner().getPartnerName());
        System.out.println("Partner Contact: " + order.getDeliveryPartner().getPhoneNumber());
        System.out.println("-------------------------");
        System.out.println("Thank you for your order!");
        System.out.println("-------------------------");
    }
}