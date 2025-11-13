package com.example.principle4_isp.compliant;

import com.example.core.*;
import java.util.Optional;

/**
 * ✅ COMPLIANT WITH ISP
 * 
 * Lean, focused interface.
 * Clients that need order persistence only depend on this, nothing else.
 */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> find(String id);
}
