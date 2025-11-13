package com.example.tests;

import com.example.core.*;
import com.example.principle3_lsp.compliant.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

/**
 * Tests demonstrating LSP: Liskov Substitution Principle
 * 
 * All PaymentProcessor implementations can be used interchangeably.
 * Each respects the contract: idempotent, immediate result, transaction ID.
 */
public class PaymentProcessorSubstitutabilityTests {
    
    private Order order;
    private Money amount;
    
    @BeforeEach
    public void setUp() {
        order = new Order(
            "ORD-123",
            List.of(new CartLine(
                new Product("P1", "Item", new Money(100)), 
                1
            )),
            new Money(100),
            new Money(10),
            new Money(0),
            new Money(110),
            Order.OrderStatus.PENDING
        );
        amount = new Money(110);
    }
    
    @Test
    public void testStripeProcessor() {
        PaymentProcessor processor = new StripePaymentProcessor();
        PaymentResult result = processor.charge(order, amount);
        
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTransactionId()).isNotNull();
    }
    
    @Test
    public void testPayPalProcessor() {
        PaymentProcessor processor = new PayPalPaymentProcessor();
        PaymentResult result = processor.charge(order, amount);
        
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTransactionId()).isNotNull();
    }
    
    @Test
    public void testGiftCardProcessor() {
        PaymentProcessor processor = new GiftCardPaymentProcessor();
        PaymentResult result = processor.charge(order, amount);
        
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTransactionId()).isNotNull();
    }
    
    @Test
    public void testIdempotencyOfStripe() {
        PaymentProcessor processor = new StripePaymentProcessor();
        
        // First charge
        PaymentResult result1 = processor.charge(order, amount);
        String txn1 = result1.getTransactionId();
        
        // Second charge with same order ID
        PaymentResult result2 = processor.charge(order, amount);
        String txn2 = result2.getTransactionId();
        
        // Should get same transaction ID (idempotent!)
        assertThat(txn1).isEqualTo(txn2);
    }
    
    @Test
    public void testSubstitutability(PaymentProcessor processor) {
        // This test can work with ANY PaymentProcessor!
        // That's LSP: all implementations are substitutable
        PaymentResult result = processor.charge(order, amount);
        
        // All implementations respect the contract
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTransactionId()).isNotEmpty();
    }
}
