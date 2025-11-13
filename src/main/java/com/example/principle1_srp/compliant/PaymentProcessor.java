package com.example.principle1_srp.compliant;

import com.example.core.*;
import java.util.Optional;

/**
 * Port (interface): Payment processing strategy.
 * 
 * Implementations handle different payment providers.
 */
public interface PaymentProcessor {
    PaymentResult charge(Order order, Money amount);
}

/**
 * Result of a payment attempt.
 */
class PaymentResult {
    private final boolean success;
    private final String transactionId;
    private final String reason;
    
    public PaymentResult(boolean success, String transactionId, String reason) {
        this.success = success;
        this.transactionId = transactionId;
        this.reason = reason;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public String getReason() {
        return reason;
    }
}
