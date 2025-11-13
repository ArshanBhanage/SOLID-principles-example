package com.example.principle2_ocp.compliant;

import com.example.core.*;

/**
 * Port (interface): A discount policy.
 * 
 * New discount types extend this interface without modifying existing code.
 * This is "Open for extension".
 */
public interface DiscountPolicy {
    /**
     * Calculate the discount amount for a cart.
     * @param cart the shopping cart
     * @return the discount amount (>= 0)
     */
    Money apply(Cart cart);
}
