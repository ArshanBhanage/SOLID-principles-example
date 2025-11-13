package com.example.principle3_lsp.compliant;

import com.example.core.*;
import java.util.HashMap;
import java.util.Map;

/**
 * ✅ COMPLIANT WITH LSP
 * 
 * A gift card processor. Different implementation, same contract.
 * Can be substituted for any PaymentProcessor.
 */
public class GiftCardPaymentProcessor implements PaymentProcessor {
    
    private final Map<String, String> processedTransactions = new HashMap<>();
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        // Idempotency check
        if (processedTransactions.containsKey(order.getId())) {
            String txId = processedTransactions.get(order.getId());
            return new PaymentResult(true, txId, null);
        }
        
        try {
            // Simulate gift card deduction
            if (amount.getAmount().signum() > 0) {
                String transactionId = "giftcard-" + order.getId() + "-" + System.nanoTime();
                processedTransactions.put(order.getId(), transactionId);
                return new PaymentResult(true, transactionId, null);
            } else {
                return new PaymentResult(false, null, "Invalid amount");
            }
        } catch (Exception e) {
            return new PaymentResult(false, null, "Gift card error: " + e.getMessage());
        }
    }
}
