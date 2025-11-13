package com.example.principle2_ocp.compliant.policies;

import com.example.core.*;
import com.example.principle2_ocp.compliant.DiscountPolicy;

/**
 * ✅ COMPLIANT IMPLEMENTATION: No discount at all.
 * Can be extended by creating new DiscountPolicy implementations.
 */
public class NoDiscount implements DiscountPolicy {
    
    @Override
    public Money apply(Cart cart) {
        return new Money(0);
    }
}
