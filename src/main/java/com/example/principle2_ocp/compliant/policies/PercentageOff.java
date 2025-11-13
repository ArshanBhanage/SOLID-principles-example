package com.example.principle2_ocp.compliant.policies;

import com.example.core.*;
import com.example.principle2_ocp.compliant.DiscountPolicy;

/**
 * ✅ COMPLIANT IMPLEMENTATION: X% off the total.
 * Can be extended by creating new DiscountPolicy implementations.
 */
public class PercentageOff implements DiscountPolicy {
    
    private final double percentage;
    
    public PercentageOff(double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        this.percentage = percentage;
    }
    
    @Override
    public Money apply(Cart cart) {
        return cart.getSubtotal().multiply(percentage / 100.0);
    }
}
