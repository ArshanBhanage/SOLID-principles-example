package com.example.demo;

import com.example.core.*;
import com.example.principle1_srp.compliant.*;
import com.example.infrastructure.config.*;

/**
 * Main demo showing all SOLID principles in action.
 */
public class CheckoutDemo {
    
    public static void main(String[] args) throws CheckoutService.CheckoutException {
        System.out.println("========================================");
        System.out.println("SOLID PRINCIPLES - CHECKOUT KATA DEMO");
        System.out.println("========================================\n");
        
        // Create some products
        Product laptop = new Product("ITEM-001", "Laptop", new Money(1000));
        Product mouse = new Product("ITEM-002", "Mouse", new Money(50));
        Product keyboard = new Product("ITEM-003", "Keyboard", new Money(100));
        
        // Create a cart
        Cart cart = new Cart();
        cart.addLine(laptop, 1);
        cart.addLine(mouse, 2);
        cart.addLine(keyboard, 1);
        
        System.out.println("📦 " + cart);
        System.out.println();
        
        // DEMO 1: Stripe payment with 10% tax, no discount
        System.out.println("--- DEMO 1: Stripe + 10% Tax + No Discount ---");
        CheckoutService checkoutService1 = AppConfig.createCheckoutServiceWithStripe();
        Order order1 = checkoutService1.checkout(cart);
        System.out.println("\n✓ Order completed: " + order1.getId());
        System.out.println("  Total: " + order1.getTotal() + "\n");
        
        // DEMO 2: PayPal payment with 8% tax, 10% + Buy2Get1 discounts
        System.out.println("--- DEMO 2: PayPal + 8% Tax + 10% Discount + Buy2Get1 ---");
        Cart cart2 = new Cart();
        cart2.addLine(new Product("ITEM-004", "Monitor", new Money(300)), 3);
        cart2.addLine(new Product("ITEM-005", "Headphones", new Money(80)), 2);
        
        System.out.println("📦 " + cart2);
        System.out.println();
        
        CheckoutService checkoutService2 = AppConfig.createCheckoutServiceWithPayPal();
        Order order2 = checkoutService2.checkout(cart2);
        System.out.println("\n✓ Order completed: " + order2.getId());
        System.out.println("  Total: " + order2.getTotal() + "\n");
        
        System.out.println("========================================");
        System.out.println("DEMO COMPLETED - See how easy it is to:");
        System.out.println("✓ Swap payment processors (Stripe ↔ PayPal)");
        System.out.println("✓ Add discount policies (Buy2Get1Cheapest)");
        System.out.println("✓ Change tax rates");
        System.out.println("✓ All WITHOUT modifying core logic!");
        System.out.println("========================================");
    }
}
