package com.example.infrastructure.config;

import com.example.core.*;
import com.example.principle1_srp.compliant.*;
import com.example.principle2_ocp.compliant.*;
import com.example.principle2_ocp.compliant.policies.*;
import com.example.principle3_lsp.compliant.*;
import com.example.principle4_isp.compliant.*;
import com.example.infrastructure.adapters.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ✅ COMPOSITION ROOT
 * 
 * This is the ONE place where we wire everything together.
 * All dependencies are created and injected here.
 * 
 * Benefits of this approach:
 * 1. All dependencies in one place - easy to understand the architecture
 * 2. Easy to swap implementations (e.g., Stripe → PayPal)
 * 3. CheckoutService is pure - no dependency creation logic
 * 4. Adding new implementations doesn't require changes elsewhere
 * 
 * This is where DIP shines: High-level code (CheckoutService) is decoupled
 * from low-level code (implementations).
 */
public class AppConfig {
    
    /**
     * Create a checkout service with Stripe payment, 10% flat tax, no discounts.
     */
    public static CheckoutService createCheckoutServiceWithStripe() {
        // Low-level implementations
        PaymentProcessor paymentProcessor = new StripePaymentProcessorImpl();
        InventoryService inventoryService = new InMemoryInventoryService();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        ReceiptSender receiptSender = new EmailReceiptSender();
        
        // Tax calculator
        TaxCalculator taxCalculator = new TaxCalculators.FlatTaxCalculator(0.10);
        
        // Discount policies
        List<DiscountPolicy> discountPolicies = new ArrayList<>();
        discountPolicies.add(new NoDiscount());
        // Add more discount policies here as needed
        
        DiscountPolicies compositeDiscounts = 
            cart -> discountPolicies.stream()
                .map(p -> p.apply(cart))
                .reduce(new Money(0), Money::add);
        
        // High-level services
        QuoteService quoteService = new QuoteService(taxCalculator, compositeDiscounts);
        OrderFactory orderFactory = new OrderFactory();
        
        return new CheckoutService(
            quoteService,
            orderFactory,
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
    }
    
    /**
     * Create a checkout service with PayPal payment, 8% tax, 10% discount.
     */
    public static CheckoutService createCheckoutServiceWithPayPal() {
        // Low-level implementations
        PaymentProcessor paymentProcessor = new PayPalPaymentProcessorImpl();
        InventoryService inventoryService = new InMemoryInventoryService();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        ReceiptSender receiptSender = new EmailReceiptSender();
        
        // Tax calculator
        TaxCalculator taxCalculator = new TaxCalculators.FlatTaxCalculator(0.08);
        
        // Discount policies
        List<DiscountPolicy> discountPolicies = new ArrayList<>();
        discountPolicies.add(new PercentageOff(10.0));
        discountPolicies.add(new Buy2Get1Cheapest());
        
        DiscountPolicies compositeDiscounts = 
            cart -> discountPolicies.stream()
                .map(p -> p.apply(cart))
                .reduce(new Money(0), Money::add);
        
        // High-level services
        QuoteService quoteService = new QuoteService(taxCalculator, compositeDiscounts);
        OrderFactory orderFactory = new OrderFactory();
        
        return new CheckoutService(
            quoteService,
            orderFactory,
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
    }
    
    /**
     * Create a checkout service for testing.
     * Uses test doubles that are easy to configure.
     */
    public static CheckoutService createCheckoutServiceForTesting(
            PaymentProcessor paymentProcessor,
            InventoryService inventoryService,
            OrderRepository orderRepository,
            ReceiptSender receiptSender) {
        
        TaxCalculator taxCalculator = new TaxCalculators.NoTaxCalculator();
        
        List<DiscountPolicy> discountPolicies = new ArrayList<>();
        discountPolicies.add(new NoDiscount());
        
        DiscountPolicies compositeDiscounts = 
            cart -> discountPolicies.stream()
                .map(p -> p.apply(cart))
                .reduce(new Money(0), Money::add);
        
        QuoteService quoteService = new QuoteService(taxCalculator, compositeDiscounts);
        OrderFactory orderFactory = new OrderFactory();
        
        return new CheckoutService(
            quoteService,
            orderFactory,
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
    }
}
