package com.example.principle5_dip.violation;

import com.example.core.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ❌ VIOLATION OF DIP: Dependency Inversion Principle
 * 
 * "High-level modules should not depend on low-level modules.
 *  Both should depend on abstractions."
 * 
 * This CheckoutService depends DIRECTLY on concrete implementations:
 * - InMemoryInventory (concrete)
 * - StripePaymentProcessor (concrete)
 * - InMemoryOrderRepository (concrete)
 * 
 * Problems:
 * 1. Can't swap to a different payment processor without editing CheckoutService
 * 2. Can't swap to file-based order repository without editing CheckoutService
 * 3. Hard to test - can't inject test doubles
 * 4. Couples the service to specific implementations
 * 
 * Real-world analogy: A car engine is hard-wired directly to the gas pump.
 * You can't use a different fuel source without rebuilding the engine!
 */
public class TightlyCoupledCheckoutService {
    
    // PROBLEM: Depends on CONCRETE classes, not interfaces!
    private final InMemoryInventory inventory = new InMemoryInventory();
    private final StripePaymentProcessor paymentProcessor = new StripePaymentProcessor();
    private final InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();
    
    public void checkout(Cart cart) throws Exception {
        // Can only use Stripe, can't swap to PayPal
        // Can only use in-memory, can't swap to file-based
        // Hard to test because we can't inject test doubles
        
        Money total = cart.getSubtotal();
        
        // Tightly coupled to StripePaymentProcessor
        if (!paymentProcessor.chargeViaStripe(total)) {
            throw new Exception("Payment failed");
        }
        
        // Tightly coupled to InMemoryInventory
        inventory.reserve(cart);
        
        // Tightly coupled to InMemoryOrderRepository
        Order order = new Order(
            "ORD-123",
            cart.getLines(),
            total,
            new Money(0),
            new Money(0),
            total,
            Order.OrderStatus.COMPLETED
        );
        orderRepository.storeInMemory(order);
    }
}

// Concrete implementation #1
class InMemoryInventory {
    private final Map<String, Integer> stock = new HashMap<>();
    
    public void reserve(Cart cart) {
        // Hard-coded inventory logic
    }
}

// Concrete implementation #2
class StripePaymentProcessor {
    public boolean chargeViaStripe(Money amount) {
        // Hard-coded Stripe API call
        System.out.println("Charging via Stripe: " + amount);
        return true;
    }
}

// Concrete implementation #3
class InMemoryOrderRepository {
    private final Map<String, Order> orders = new HashMap<>();
    
    public void storeInMemory(Order order) {
        orders.put(order.getId(), order);
    }
}
