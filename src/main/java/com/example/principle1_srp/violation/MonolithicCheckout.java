package com.example.principle1_srp.violation;

import com.example.core.*;

/**
 * ❌ VIOLATION OF SRP: Single Responsibility Principle
 * 
 * This class has TOO MANY REASONS TO CHANGE:
 * 1. Tax calculation logic changes
 * 2. Discount policy changes
 * 3. Payment processing logic changes
 * 4. Inventory reservation changes
 * 5. Receipt sending logic changes
 * 6. Order persistence logic changes
 * 7. Checkout orchestration changes
 * 
 * Result: Changing tax logic could break payment, changing payment could break inventory, etc.
 * HARD TO TEST: Need to mock everything. Hard to understand what ONE method does.
 * 
 * Real-world analogy: A teacher who is also the janitor, principal, accountant, and cook.
 * If you change how the teacher teaches, you might accidentally change how the janitor cleans.
 */
public class MonolithicCheckout {
    
    // These should NOT all be in the same class!
    
    public OrderSummary checkout(Cart cart) {
        // Reason to change #1: Tax calculation logic
        Money tax = calculateTax(cart);
        
        // Reason to change #2: Discount policy
        Money discount = calculateDiscount(cart);
        
        Money subtotal = cart.getSubtotal();
        Money total = subtotal.add(tax).subtract(discount);
        
        // Reason to change #3: Order creation
        String orderId = generateOrderId();
        Order order = new Order(
            orderId,
            cart.getLines(),
            subtotal,
            tax,
            discount,
            total,
            Order.OrderStatus.PENDING
        );
        
        // Reason to change #4: Payment processing
        if (!processPayment(order)) {
            throw new RuntimeException("Payment failed");
        }
        order = updateOrderStatus(order, Order.OrderStatus.PAYMENT_CONFIRMED);
        
        // Reason to change #5: Inventory reservation
        if (!reserveInventory(order)) {
            throw new RuntimeException("Inventory reservation failed");
        }
        order = updateOrderStatus(order, Order.OrderStatus.INVENTORY_RESERVED);
        
        // Reason to change #6: Order persistence
        saveOrder(order);
        
        // Reason to change #7: Receipt sending
        sendReceipt(order);
        
        return new OrderSummary(order);
    }
    
    private Money calculateTax(Cart cart) {
        // Reason to change: Tax rules change
        // Hard-coded, no way to swap tax strategies
        return cart.getSubtotal().multiply(0.1); // 10% tax
    }
    
    private Money calculateDiscount(Cart cart) {
        // Reason to change: Discount rules change
        // Hard-coded, no way to add new discount types
        return new Money(0); // No discount
    }
    
    private boolean processPayment(Order order) {
        // Reason to change: Payment processor logic
        // Hard-coded Stripe, can't swap to PayPal
        System.out.println("Processing payment via Stripe: " + order.getTotal());
        return true; // Fake success
    }
    
    private boolean reserveInventory(Order order) {
        // Reason to change: Inventory logic
        System.out.println("Reserving inventory...");
        return true; // Fake success
    }
    
    private void saveOrder(Order order) {
        // Reason to change: Persistence strategy
        System.out.println("Saving order to in-memory DB: " + order.getId());
    }
    
    private void sendReceipt(Order order) {
        // Reason to change: Receipt sending logic
        System.out.println("Sending email receipt to customer for order: " + order.getId());
    }
    
    private String generateOrderId() {
        return "ORD-" + System.currentTimeMillis();
    }
    
    private Order updateOrderStatus(Order order, Order.OrderStatus status) {
        // Can't update order status (order is immutable), so we create new one
        return new Order(
            order.getId(),
            order.getLines(),
            order.getSubtotal(),
            order.getTaxes(),
            order.getDiscount(),
            order.getTotal(),
            status
        );
    }
    
    public static class OrderSummary {
        private final Order order;
        
        public OrderSummary(Order order) {
            this.order = order;
        }
        
        public Order getOrder() {
            return order;
        }
    }
}
