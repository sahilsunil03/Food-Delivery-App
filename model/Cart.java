package model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class Cart {
    private Map<FoodItem, Integer> cartItems;
    
    public Cart() {
        this.cartItems = new HashMap<>();
    }
    
    public void addItem(FoodItem foodItem, int quantity) {
        cartItems.merge(foodItem, quantity, Integer::sum);
    }
    
    public void removeItem(FoodItem foodItem) {
        cartItems.remove(foodItem);
    }
    
    public Map<FoodItem, Integer> getCartItems() {
        return new HashMap<>(cartItems);
    }
    
    public BigDecimal calculateTotal() {
        return cartItems.entrySet().stream()
                .map(entry -> entry.getKey().getItemPrice()
                        .multiply(BigDecimal.valueOf(entry.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
    
    public void clear() {
        cartItems.clear();
    }
    
    public int getTotalItems() {
        return cartItems.values().stream().mapToInt(Integer::intValue).sum();
    }
}