package com.example.principle2_ocp.compliant.policies;

import com.example.core.*;
import com.example.principle2_ocp.compliant.DiscountPolicy;

/**
 * ✅ COMPLIANT IMPLEMENTATION: Buy 2, get the cheapest one free.
 * 
 * This is a NEW discount type added WITHOUT modifying:
 * - CompositeDiscountCalculator (still works!)
 * - QuoteService (still works!)
 * - DiscountPolicy interface (didn't need changes)
 * 
 * This exemplifies "Open for extension, closed for modification".
 */
public class Buy2Get1Cheapest implements DiscountPolicy {
    
    @Override
    public Money apply(Cart cart) {
        if (cart.getLines().size() < 2) {
            return new Money(0); // Not enough items
        }
        
        // Find the cheapest item in the cart
        Money cheapestPrice = cart.getLines().stream()
            .map(line -> line.getProduct().getPrice())
            .min(Money::compareTo)
            .orElse(new Money(0));
        
        // Discount is: cheapest item * quantity of the cheapest product
        long countOfCheapest = cart.getLines().stream()
            .filter(line -> line.getProduct().getPrice().equals(cheapestPrice))
            .mapToInt(CartLine::getQuantity)
            .sum();
        
        // Give away every 2nd of the cheapest item for free
        // (e.g., if you have 4 of the cheapest, you get 2 free)
        long freeItems = countOfCheapest / 2;
        
        return cheapestPrice.multiply(freeItems);
    }
}
