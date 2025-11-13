package com.example.principle2_ocp.compliant;

import com.example.core.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ✅ COMPLIANT WITH OCP: Open/Closed Principle
 * 
 * "Open for extension, closed for modification"
 * 
 * This class is CLOSED for modification and OPEN for extension.
 * You can add a new discount type WITHOUT editing this class!
 * 
 * How? By creating new implementations of DiscountPolicy.
 * Add as many discount types as you want. This class never changes.
 * 
 * Real-world analogy: A power outlet is "open" for new appliances.
 * You don't modify the outlet to plug in a new device—devices conform to the outlet.
 */
public class CompositeDiscountCalculator {
    
    private final List<DiscountPolicy> policies;
    
    public CompositeDiscountCalculator(List<DiscountPolicy> policies) {
        this.policies = new ArrayList<>(policies);
    }
    
    public CompositeDiscountCalculator() {
        this(new ArrayList<>());
    }
    
    public void addPolicy(DiscountPolicy policy) {
        policies.add(policy);
    }
    
    /**
     * Calculate discount by composing all policies.
     * This method NEVER changes. New discount types? Just add a new policy!
     */
    public Money calculateDiscount(Cart cart) {
        return policies.stream()
            .map(policy -> policy.apply(cart))
            .reduce(new Money(0), Money::add);
    }
}
