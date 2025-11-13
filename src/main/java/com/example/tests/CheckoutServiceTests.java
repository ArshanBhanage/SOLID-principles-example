package com.example.tests;

import com.example.core.*;
import com.example.principle1_srp.compliant.*;
import com.example.principle2_ocp.compliant.*;
import com.example.principle2_ocp.compliant.policies.*;
import com.example.principle4_isp.compliant.*;
import com.example.infrastructure.config.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

/**
 * Tests demonstrating SOLID principles.
 * 
 * Notice how tests are SIMPLE because:
 * 1. We can inject test doubles (ISP - lean interfaces)
 * 2. Each service has ONE responsibility (SRP)
 * 3. We compose behavior without modifying code (OCP)
 */
public class CheckoutServiceTests {
    
    private Cart cart;
    private Product product1;
    private Product product2;
    
    @BeforeEach
    public void setUp() {
        product1 = new Product("P1", "Widget", new Money(100));
        product2 = new Product("P2", "Gadget", new Money(50));
        
        cart = new Cart();
        cart.addLine(product1, 1);
        cart.addLine(product2, 2);
    }
    
    @Test
    public void testCheckoutSuccessful() throws CheckoutService.CheckoutException {
        // Arrange: Create service with test doubles (ISP - small interfaces!)
        FakePaymentProcessor paymentProcessor = new FakePaymentProcessor();
        FakeInventoryService inventoryService = new FakeInventoryService();
        FakeOrderRepository orderRepository = new FakeOrderRepository();
        FakeReceiptSender receiptSender = new FakeReceiptSender();
        
        CheckoutService service = AppConfig.createCheckoutServiceForTesting(
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
        
        // Act
        Order order = service.checkout(cart);
        
        // Assert
        assertThat(order).isNotNull();
        assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
        assertThat(orderRepository.find(order.getId())).isPresent();
    }
    
    @Test
    public void testCheckoutFailsWhenPaymentFails() {
        // Arrange
        FakePaymentProcessor paymentProcessor = new FakePaymentProcessor();
        paymentProcessor.setShouldFail(true);
        
        FakeInventoryService inventoryService = new FakeInventoryService();
        FakeOrderRepository orderRepository = new FakeOrderRepository();
        FakeReceiptSender receiptSender = new FakeReceiptSender();
        
        CheckoutService service = AppConfig.createCheckoutServiceForTesting(
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
        
        // Act & Assert
        assertThatThrownBy(() -> service.checkout(cart))
            .isInstanceOf(CheckoutService.CheckoutException.class)
            .hasMessageContaining("Payment failed");
    }
    
    @Test
    public void testCheckoutFailsWhenInventoryUnavailable() {
        // Arrange
        FakePaymentProcessor paymentProcessor = new FakePaymentProcessor();
        FakeInventoryService inventoryService = new FakeInventoryService();
        inventoryService.setShouldFail(true);
        
        FakeOrderRepository orderRepository = new FakeOrderRepository();
        FakeReceiptSender receiptSender = new FakeReceiptSender();
        
        CheckoutService service = AppConfig.createCheckoutServiceForTesting(
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
        
        // Act & Assert
        assertThatThrownBy(() -> service.checkout(cart))
            .isInstanceOf(CheckoutService.CheckoutException.class);
    }
    
    /**
     * Test demonstrating OCP:
     * We added Buy2Get1Cheapest without modifying QuoteService!
     */
    @Test
    public void testDiscountCompositionWithNewPolicy() {
        // Create discount policies (OCP - composition without modification!)
        List<DiscountPolicy> policies = new ArrayList<>();
        policies.add(new PercentageOff(10.0));      // 10% off
        policies.add(new Buy2Get1Cheapest());       // New policy added!
        
        DiscountPolicies compositeDiscounts = cart_arg -> 
            policies.stream()
                .map(p -> p.apply(cart_arg))
                .reduce(new Money(0), Money::add);
        
        TaxCalculator noTax = cart_arg -> new Money(0);
        QuoteService quoteService = new QuoteService(noTax, compositeDiscounts);
        
        // Cart with multiple items
        Cart testCart = new Cart();
        testCart.addLine(new Product("P1", "Item A", new Money(100)), 2);
        testCart.addLine(new Product("P2", "Item B", new Money(100)), 2);
        
        // Quote should apply both discounts
        QuoteService.PriceBreakdown quote = quoteService.quote(testCart);
        
        assertThat(quote.discount).isGreaterThan(new Money(0));
    }
}
