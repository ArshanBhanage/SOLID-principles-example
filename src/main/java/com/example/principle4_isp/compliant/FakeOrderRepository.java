package com.example.principle4_isp.compliant;

import com.example.core.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ✅ Test double for OrderRepository
 * 
 * Small, focused fake.
 */
public class FakeOrderRepository implements OrderRepository {
    
    private final Map<String, Order> orders = new HashMap<>();
    
    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
    }
    
    @Override
    public Optional<Order> find(String id) {
        return Optional.ofNullable(orders.get(id));
    }
}
