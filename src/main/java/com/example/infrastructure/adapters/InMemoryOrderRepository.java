package com.example.infrastructure.adapters;

import com.example.core.*;
import com.example.principle4_isp.compliant.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of OrderRepository.
 * 
 * Easy to swap with file-based or database implementation.
 * CheckoutService doesn't know or care about this implementation.
 */
public class InMemoryOrderRepository implements OrderRepository {
    
    private final Map<String, Order> orders = new HashMap<>();
    
    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
        System.out.println("✓ Order saved: " + order.getId());
    }
    
    @Override
    public Optional<Order> find(String id) {
        return Optional.ofNullable(orders.get(id));
    }
    
    public void printAllOrders() {
        System.out.println("\n=== All Orders ===");
        orders.values().forEach(System.out::println);
    }
}
