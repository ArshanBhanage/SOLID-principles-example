package com.example.principle4_isp.compliant;

import com.example.core.*;

/**
 * ✅ Test double for PaymentProcessor
 * 
 * Look how SMALL this is! It only implements PaymentProcessor because that's
 * all the test needs. No bloated interface full of methods we don't use.
 * 
 * Compare with FakeCheckoutGateway in the violation package - that has 11 methods!
 * This has 1 method.
 */
public class FakePaymentProcessor implements PaymentProcessor {
    
    private boolean shouldFail = false;
    
    public void setShouldFail(boolean fail) {
        this.shouldFail = fail;
    }
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        if (shouldFail) {
            return new FakePaymentResult(false, null, "Fake payment failed");
        }
        return new FakePaymentResult(true, "FAKE-" + order.getId(), null);
    }
    
    private static class FakePaymentResult implements PaymentResult {
        private final boolean success;
        private final String txId;
        private final String reason;
        
        FakePaymentResult(boolean success, String txId, String reason) {
            this.success = success;
            this.txId = txId;
            this.reason = reason;
        }
        
        @Override
        public boolean isSuccess() {
            return success;
        }
        
        @Override
        public String getTransactionId() {
            return txId;
        }
        
        @Override
        public String getReason() {
            return reason;
        }
    }
}
