package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * ✅ COMPLIANT WITH SRP: Single Responsibility Principle
 * 
 * This service has ONE reason to change: The need to price a cart.
 * 
 * All other concerns (tax, discount, etc.) are delegated to specialized services.
 * Changes to tax logic don't touch this class.
 * Changes to discount logic don't touch this class.
 * 
 * Real-world analogy: A teacher focuses on teaching. The janitor handles cleaning.
 * The principal handles administration. Each person has one job.
 */
public class QuoteService {
    
    private final TaxCalculator taxCalculator;
    private final DiscountPolicies discountPolicies;
    
    public QuoteService(TaxCalculator taxCalculator, DiscountPolicies discountPolicies) {
        this.taxCalculator = taxCalculator;
        this.discountPolicies = discountPolicies;
    }
    
    /**
     * Single responsibility: Calculate and return a price breakdown.
     * That's it. Nothing else.
     */
    public PriceBreakdown quote(Cart cart) {
        Money subtotal = cart.getSubtotal();
        Money taxes = taxCalculator.calculateTaxFor(cart);
        Money discount = discountPolicies.calculateTotalDiscount(cart);
        Money total = subtotal.add(taxes).subtract(discount);
        
        return new PriceBreakdown(subtotal, taxes, discount, total);
    }
    
    public static class PriceBreakdown {
        public final Money subtotal;
        public final Money taxes;
        public final Money discount;
        public final Money total;
        
        public PriceBreakdown(Money subtotal, Money taxes, Money discount, Money total) {
            this.subtotal = subtotal;
            this.taxes = taxes;
            this.discount = discount;
            this.total = total;
        }
        
        @Override
        public String toString() {
            return "Price: subtotal=" + subtotal + 
                   ", taxes=" + taxes + 
                   ", discount=" + discount + 
                   ", total=" + total;
        }
    }
}
