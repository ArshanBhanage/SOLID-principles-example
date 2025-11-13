package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * ✅ COMPLIANT WITH SRP
 * 
 * This service has ONE reason to change: 
 * The orchestration steps of a checkout process change.
 * 
 * Note: It doesn't know HOW to calculate taxes, HOW to process payment, etc.
 * It just orchestrates the steps using interfaces (ports).
 */
public class CheckoutService {
    
    private final QuoteService quoteService;
    private final OrderFactory orderFactory;
    private final PaymentProcessor paymentProcessor;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    private final ReceiptSender receiptSender;
    
    public CheckoutService(
            QuoteService quoteService,
            OrderFactory orderFactory,
            PaymentProcessor paymentProcessor,
            InventoryService inventoryService,
            OrderRepository orderRepository,
            ReceiptSender receiptSender) {
        this.quoteService = quoteService;
        this.orderFactory = orderFactory;
        this.paymentProcessor = paymentProcessor;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
        this.receiptSender = receiptSender;
    }
    
    /**
     * Single responsibility: Orchestrate the checkout process.
     * Don't know HOW each step works, just call the right service.
     */
    public Order checkout(Cart cart) throws CheckoutException {
        // Step 1: Get pricing
        QuoteService.PriceBreakdown priceBreakdown = quoteService.quote(cart);
        
        // Step 2: Create order
        Order order = orderFactory.createOrder(cart, priceBreakdown);
        
        // Step 3: Process payment
        PaymentResult paymentResult = paymentProcessor.charge(order, order.getTotal());
        if (!paymentResult.isSuccess()) {
            throw new CheckoutException("Payment failed: " + paymentResult.getReason());
        }
        
        // Step 4: Reserve inventory
        try {
            inventoryService.reserve(order);
        } catch (Exception e) {
            // Payment succeeded but inventory failed - need compensation (rollback)
            // This would be transactional saga pattern in real world
            throw new CheckoutException("Inventory reservation failed", e);
        }
        
        // Step 5: Save order
        orderRepository.save(order);
        
        // Step 6: Send receipt
        receiptSender.send(order);
        
        return order;
    }
    
    public static class CheckoutException extends Exception {
        public CheckoutException(String message) {
            super(message);
        }
        
        public CheckoutException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
