package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * ✅ COMPLIANT WITH SRP
 * 
 * This factory has ONE reason to change:
 * The algorithm for creating an Order object changes.
 * 
 * Separated from checkout orchestration and pricing.
 */
public class OrderFactory {
    
    /**
     * Single responsibility: Create an Order from a cart and pricing.
     */
    public Order createOrder(Cart cart, QuoteService.PriceBreakdown priceBreakdown) {
        String orderId = generateUniqueId();
        
        return new Order(
            orderId,
            cart.getLines(),
            priceBreakdown.subtotal,
            priceBreakdown.taxes,
            priceBreakdown.discount,
            priceBreakdown.total,
            Order.OrderStatus.PENDING
        );
    }
    
    private String generateUniqueId() {
        return "ORD-" + System.currentTimeMillis();
    }
}
