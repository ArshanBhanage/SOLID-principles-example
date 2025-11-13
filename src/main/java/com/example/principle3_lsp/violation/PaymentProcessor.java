package com.example.principle3_lsp.violation;

import com.example.core.*;

/**
 * This is needed to compile the violation example.
 */
public interface PaymentProcessor {
    PaymentResult charge(Order order, Money amount);
}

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
