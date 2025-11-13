package com.example.principle3_lsp.compliant;

import com.example.core.*;
import java.util.HashMap;
import java.util.Map;

/**
 * ✅ COMPLIANT WITH LSP
 * 
 * This is a different implementation of PaymentProcessor.
 * It has the same contract: charge immediately, be idempotent, return result.
 * 
 * The key: Any code using PaymentProcessor can use this without changes.
 */
public class PayPalPaymentProcessor implements PaymentProcessor {
    
    private final Map<String, String> processedTransactions = new HashMap<>();
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        // Idempotency: Same order ID always returns same result
        if (processedTransactions.containsKey(order.getId())) {
            String txId = processedTransactions.get(order.getId());
            return new PaymentResult(true, txId, null);
        }
        
        try {
            // Simulating PayPal API call
            String transactionId = "paypal-" + order.getId() + "-" + System.nanoTime();
            processedTransactions.put(order.getId(), transactionId);
            
            return new PaymentResult(true, transactionId, null);
        } catch (Exception e) {
            return new PaymentResult(false, null, "PayPal error: " + e.getMessage());
        }
    }
}
