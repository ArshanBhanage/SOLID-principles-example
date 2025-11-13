package com.example.infrastructure.adapters;

import com.example.core.*;
import com.example.principle4_isp.compliant.*;
import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of InventoryService.
 * 
 * Easy to swap with file-based or database implementation.
 * CheckoutService doesn't know or care about this implementation.
 */
public class InMemoryInventoryService implements InventoryService {
    
    private final Map<String, Integer> stock = new HashMap<>();
    
    public InMemoryInventoryService() {
        // Pre-populate with some stock
        stock.put("ITEM-001", 100);
        stock.put("ITEM-002", 50);
        stock.put("ITEM-003", 200);
    }
    
    @Override
    public void reserve(Order order) throws InventoryException {
        for (CartLine line : order.getLines()) {
            String productId = line.getProduct().getId();
            int quantity = line.getQuantity();
            
            int available = stock.getOrDefault(productId, 0);
            if (available < quantity) {
                throw new InventoryException(
                    "Not enough stock for " + productId + 
                    ". Available: " + available + ", Requested: " + quantity
                );
            }
            
            stock.put(productId, available - quantity);
        }
    }
    
    public int getStockFor(String productId) {
        return stock.getOrDefault(productId, 0);
    }
}
