package com.example.principle1_srp.compliant;

import com.example.core.*;
import java.util.Optional;

/**
 * Port (interface): Order persistence strategy.
 */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> find(String id);
}
