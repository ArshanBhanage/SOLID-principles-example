package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * Port (interface): Discount application strategy.
 * 
 * Multiple discount policies can be composed together.
 */
public interface DiscountPolicies {
    Money calculateTotalDiscount(Cart cart);
}
