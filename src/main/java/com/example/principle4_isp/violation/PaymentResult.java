package com.example.principle4_isp.violation;

import com.example.core.*;

/**
 * Helper class for the violation example.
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
}
