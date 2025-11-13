package com.example.principle5_dip.compliant;

import com.example.core.*;
import com.example.principle4_isp.compliant.*;

/**
 * ✅ COMPLIANT WITH DIP: Dependency Inversion Principle
 * 
 * "High-level modules should not depend on low-level modules.
 *  Both should depend on abstractions."
 * 
 * This CheckoutService depends ONLY on interfaces (abstractions):
 * - PaymentProcessor (interface)
 * - InventoryService (interface)
 * - OrderRepository (interface)
 * - ReceiptSender (interface)
 * 
 * Benefits:
 * 1. Can swap to any PaymentProcessor implementation without touching this code
 * 2. Can swap to any OrderRepository implementation without touching this code
 * 3. Easy to test - just inject test doubles
 * 4. Loosely coupled from specific implementations
 * 
 * Real-world analogy: A car has a fuel inlet. The car doesn't care if it's
 * gas, diesel, or electric. Just plug in the right fuel source!
 */
public class LooselySharedCheckoutService {
    
    // SOLUTION: Depend on INTERFACES, not concrete classes!
    private final PaymentProcessor paymentProcessor;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    private final ReceiptSender receiptSender;
    
    /**
     * Constructor injection: All dependencies are provided.
     * This service doesn't create them, it receives them.
     */
    public LooselySharedCheckoutService(
            PaymentProcessor paymentProcessor,
            InventoryService inventoryService,
            OrderRepository orderRepository,
            ReceiptSender receiptSender) {
        this.paymentProcessor = paymentProcessor;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
        this.receiptSender = receiptSender;
    }
    
    /**
     * This method works with ANY implementation of PaymentProcessor.
     * Could be Stripe, PayPal, GiftCard, test double, whatever!
     * 
     * This is the power of DIP.
     */
    public Order checkout(Cart cart) throws Exception {
        Money total = cart.getSubtotal();
        
        // Create order
        Order order = new Order(
            "ORD-" + System.currentTimeMillis(),
            cart.getLines(),
            total,
            new Money(0),
            new Money(0),
            total,
            Order.OrderStatus.PENDING
        );
        
        // Process payment - works with ANY PaymentProcessor!
        com.example.principle3_lsp.compliant.PaymentResult result = 
            paymentProcessor.charge(order, total);
        if (!result.isSuccess()) {
            throw new Exception("Payment failed: " + result.getReason());
        }
        
        // Reserve inventory - works with ANY InventoryService!
        inventoryService.reserve(order);
        
        // Save order - works with ANY OrderRepository!
        orderRepository.save(order);
        
        // Send receipt - works with ANY ReceiptSender!
        receiptSender.send(order);
        
        return order;
    }
}
