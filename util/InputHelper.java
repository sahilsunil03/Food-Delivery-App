package util;

import java.util.Scanner;

public class InputHelper {
    private static final Scanner scanner = new Scanner(System.in);
    
    public static String getStringInput() {
        return scanner.nextLine().trim();
    }
    
    public static int getValidChoice(int min, int max) {
        while (true) {
            try {
                System.out.print("Enter your choice (" + min + "-" + max + "): ");
                String input = getStringInput();
                int choice = Integer.parseInt(input);
                
                if (choice < min || choice > max) {
                    System.out.println("❌ Please enter a number between " + min + " and " + max);
                    continue;
                }
                
                return choice;
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number");
            }
        }
    }
    
    public static double getValidDouble() {
        while (true) {
            try {
                String input = getStringInput();
                double value = Double.parseDouble(input);
                
                if (value < 0) {
                    System.out.println("  Please enter a positive number");
                    continue;
                }
                
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number");
            }
        }
    }
}