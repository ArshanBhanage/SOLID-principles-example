package com.example.principle3_lsp.violation;

import com.example.core.*;

/**
 * ❌ VIOLATION OF LSP: Liskov Substitution Principle
 * 
 * "Objects of a supertype should be replaceable with objects of a subtype
 *  without breaking the application."
 * 
 * This class is a PaymentProcessor, but it violates the contract!
 * It doesn't charge immediately - it delays the charge.
 * 
 * Problem: Code that expects a PaymentProcessor will fail with this implementation
 * because:
 * 1. Callers expect to know immediately if payment succeeded
 * 2. Callers can't check the transaction ID (it's null until later)
 * 3. Calling charge() twice might not be idempotent
 * 
 * This violates LSP because you CAN'T substitute this for PaymentProcessor.
 */
public class DelayedPaymentProcessor implements PaymentProcessor {
    
    private final PaymentProcessor realProcessor;
    private final long delayMillis;
    
    public DelayedPaymentProcessor(PaymentProcessor realProcessor, long delayMillis) {
        this.realProcessor = realProcessor;
        this.delayMillis = delayMillis;
    }
    
    @Override
    public PaymentResult charge(Order order, Money amount) {
        // PROBLEM: We don't actually charge right now!
        // We just delay it
        // This breaks the contract of PaymentProcessor
        
        // Pretend to charge but delay the real charge
        new Thread(() -> {
            try {
                Thread.sleep(delayMillis);
                realProcessor.charge(order, amount);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
        
        // Return success immediately, but real charge happens later
        // This is WRONG! If we return success, order proceeds, but payment might fail later!
        return new PaymentResult(true, "PENDING-" + order.getId(), null);
    }
}
