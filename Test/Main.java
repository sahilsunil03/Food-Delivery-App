package Test;



import service.AdminService;
import service.CustomerService;
import service.DatabaseService;
import util.InputHelper;

public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to Mini Food Ordering System");
        
        try {
            
            DatabaseService.testConnection();
            
            while (true) {
                showMainMenu();
                int choice = InputHelper.getValidChoice(1, 3);
                
                switch (choice) {
                    case 1 : new AdminService().showAdminMenu();
                    break;
                    case 2 : new CustomerService().showCustomerMenu();
                    break;
                    case 3 : {
                        System.out.println("Thank you for using our system!");
                        System.exit(0);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
        }
    }
    
    private static void showMainMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Admin Panel");
        System.out.println("2. Customer Panel");
        System.out.println("3. Exit");
        System.out.println("===============================");
    }
}
