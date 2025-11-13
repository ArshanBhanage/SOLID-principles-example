package com.example.principle4_isp.violation;

import com.example.core.*;
import java.util.Optional;

/**
 * ❌ VIOLATION OF ISP: Interface Segregation Principle
 * 
 * "Clients should not be forced to depend on interfaces they don't use."
 * 
 * This is a FAT INTERFACE. It has methods that not all implementations need.
 * 
 * Problems:
 * 1. Test doubles (mocks) must implement ALL methods, even if they don't use them
 * 2. Clients of one method must depend on the entire interface
 * 3. A simple test double becomes bloated
 * 4. Hard to understand what a service actually does
 * 
 * Real-world analogy: A "vehicle" interface with methods for flying and swimming.
 * A car doesn't need flying, but it must implement it!
 */
public interface CheckoutGateway {
    // Payment stuff
    PaymentResult processPayment(Order order, Money amount);
    
    // Inventory stuff
    void reserveInventory(Order order) throws Exception;
    void releaseInventory(Order order);
    boolean hasInventory(CartLine line);
    
    // Order stuff
    void saveOrder(Order order);
    Optional<Order> findOrder(String id);
    void deleteOrder(String id);
    
    // Receipt stuff
    void sendEmailReceipt(Order order);
    void sendSmsReceipt(Order order);
    void sendReceiptToPrinter(Order order);
    
    // Notifications
    void notifyWarehouse(Order order);
    void notifyCustomer(Order order);
    void notifyAnalytics(Order order);
    
    // And more stuff that keeps growing...
    // void logCheckout(Order order);
    // void trackMetrics(Order order);
    // etc.
}
