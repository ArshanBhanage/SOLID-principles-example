package com.example.infrastructure.adapters;

import com.example.core.*;
import com.example.principle3_lsp.compliant.*;
import java.util.HashMap;
import java.util.Map;

/**
 * PayPal payment processor implementation.
 * 
 * Can be swapped with Stripe, GiftCard, or other implementations.
 * Respects LSP contract: idempotent, returns immediately, transaction ID available on success.
 */
public class PayPalPaymentProcessorImpl implements PaymentProcessor {
    
    private final Map<String, String> processedTransactions = new HashMap<>();
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        // Idempotency: same order ID always returns same result
        if (processedTransactions.containsKey(order.getId())) {
            String txId = processedTransactions.get(order.getId());
            System.out.println("💳 PayPal (cached): Charged " + amount + 
                             " for order " + order.getId());
            return new PaymentResult(true, txId, null);
        }
        
        try {
            // Simulate PayPal API call
            String transactionId = "paypal-" + order.getId() + "-" + System.nanoTime();
            processedTransactions.put(order.getId(), transactionId);
            
            System.out.println("💳 PayPal: Charged " + amount + " for order " + 
                             order.getId() + " (TXN: " + transactionId + ")");
            return new PaymentResult(true, transactionId, null);
        } catch (Exception e) {
            return new PaymentResult(false, null, "PayPal error: " + e.getMessage());
        }
    }
}
