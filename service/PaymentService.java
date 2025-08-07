package service;

import util.InputHelper;
import java.math.BigDecimal;

public class PaymentService {
    
    public String selectPaymentMethod() {
        System.out.println("\nSelect Payment Method:");
        System.out.println("1. Cash on Delivery");
        System.out.println("2. UPI Payment");
        
        int choice = InputHelper.getValidChoice(1, 2);
        
        if (choice == 1) {
            processCashPayment();
            return "CASH";
        } else {
            processUPIPayment();
            return "UPI";
        }
    }
    
    private void processCashPayment() {
        System.out.println("\n Cash on Delivery Selected");
        System.out.println("Please keep exact change ready for the delivery partner.");
    }
    
    private void processUPIPayment() {
        System.out.println("\n UPI Payment Selected");
        System.out.print("Enter your UPI ID: ");
        String upiId = InputHelper.getStringInput();
        
        System.out.print("Enter your UPI PIN: ");
        String pin = InputHelper.getStringInput();
        
        
        System.out.println("Processing payment...");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println(" Payment successful!");
        System.out.println("Transaction ID: TXN" + System.currentTimeMillis());
    }
}