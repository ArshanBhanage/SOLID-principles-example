package com.example.principle3_lsp.compliant;

import com.example.core.*;
import java.util.HashMap;
import java.util.Map;

/**
 * ✅ COMPLIANT WITH LSP: Liskov Substitution Principle
 * 
 * "Objects of a supertype should be replaceable with objects of a subtype
 *  without breaking the application."
 * 
 * This payment processor:
 * 1. Respects the PaymentProcessor contract
 * 2. Returns success/failure immediately
 * 3. Is idempotent - calling charge() twice with same orderId returns same result
 * 4. Can be substituted for any other PaymentProcessor without breaking code
 */
public class StripePaymentProcessor implements PaymentProcessor {
    
    // Fake Stripe API - in reality, call actual Stripe
    private final Map<String, String> processedTransactions = new HashMap<>();
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        // Idempotency: If we already processed this order, return the same result
        if (processedTransactions.containsKey(order.getId())) {
            String txId = processedTransactions.get(order.getId());
            return new PaymentResult(true, txId, null);
        }
        
        // First time: process the charge
        try {
            // Simulating Stripe API call
            String transactionId = "stripe-" + order.getId() + "-" + System.nanoTime();
            processedTransactions.put(order.getId(), transactionId);
            
            return new PaymentResult(true, transactionId, null);
        } catch (Exception e) {
            return new PaymentResult(false, null, "Stripe error: " + e.getMessage());
        }
    }
}
