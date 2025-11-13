package com.example.principle3_lsp.compliant;

import com.example.core.*;

/**
 * Result of a payment attempt.
 * 
 * The contract is:
 * - If isSuccess() is true, getTransactionId() is always non-null
 * - If isSuccess() is false, getReason() explains why
 */
public class PaymentResult {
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
    
    @Override
    public String toString() {
        if (success) {
            return "PaymentResult{success, transactionId='" + transactionId + "'}";
        } else {
            return "PaymentResult{failed, reason='" + reason + "'}";
        }
    }
}
