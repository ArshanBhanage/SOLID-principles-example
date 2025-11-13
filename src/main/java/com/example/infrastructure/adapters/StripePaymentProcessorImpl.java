package com.example.infrastructure.adapters;

import com.example.core.*;
import com.example.principle3_lsp.compliant.*;

/**
 * Stripe payment processor implementation.
 * 
 * Can be swapped with PayPal, GiftCard, or other implementations.
 * Respects LSP contract: idempotent, returns immediately, transaction ID available on success.
 */
public class StripePaymentProcessorImpl implements PaymentProcessor {
    
    private java.util.Map<String, String> processedTransactions = new java.util.HashMap<>();
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        // Idempotency: same order ID always returns same result
        if (processedTransactions.containsKey(order.getId())) {
            String txId = processedTransactions.get(order.getId());
            System.out.println("💳 Stripe (cached): Charged " + amount + 
                             " for order " + order.getId());
            return new PaymentResult(true, txId, null);
        }
        
        try {
            // Simulate Stripe API call
            String transactionId = "stripe-" + order.getId() + "-" + System.nanoTime();
            processedTransactions.put(order.getId(), transactionId);
            
            System.out.println("💳 Stripe: Charged " + amount + " for order " + 
                             order.getId() + " (TXN: " + transactionId + ")");
            return new PaymentResult(true, transactionId, null);
        } catch (Exception e) {
            return new PaymentResult(false, null, "Stripe error: " + e.getMessage());
        }
    }
}
