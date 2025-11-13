package com.example.principle4_isp.violation;

import com.example.core.*;

/**
 * ❌ Fake implementation for testing the violation.
 * 
 * To test just the payment part, you still have to implement:
 * - Inventory methods (even though you don't use them in this test)
 * - Order methods (even though you don't use them)
 * - Receipt methods (even though you don't use them)
 * - Notification methods (even though you don't use them)
 * 
 * This is a NIGHTMARE! The test doubles are huge and hard to maintain.
 */
public class FakeCheckoutGateway implements CheckoutGateway {
    
    @Override
    public PaymentResult processPayment(Order order, Money amount) {
        return new PaymentResult(true, "FAKE-TXN", null);
    }
    
    // All these methods are forced on us even though we don't need them for this test!
    
    @Override
    public void reserveInventory(Order order) throws Exception {
        // Not used in this test
    }
    
    @Override
    public void releaseInventory(Order order) {
        // Not used in this test
    }
    
    @Override
    public boolean hasInventory(CartLine line) {
        // Not used in this test
        return true;
    }
    
    @Override
    public void saveOrder(Order order) {
        // Not used in this test
    }
    
    @Override
    public java.util.Optional<Order> findOrder(String id) {
        // Not used in this test
        return java.util.Optional.empty();
    }
    
    @Override
    public void deleteOrder(String id) {
        // Not used in this test
    }
    
    @Override
    public void sendEmailReceipt(Order order) {
        // Not used in this test
    }
    
    @Override
    public void sendSmsReceipt(Order order) {
        // Not used in this test
    }
    
    @Override
    public void sendReceiptToPrinter(Order order) {
        // Not used in this test
    }
    
    @Override
    public void notifyWarehouse(Order order) {
        // Not used in this test
    }
    
    @Override
    public void notifyCustomer(Order order) {
        // Not used in this test
    }
    
    @Override
    public void notifyAnalytics(Order order) {
        // Not used in this test
    }
}
