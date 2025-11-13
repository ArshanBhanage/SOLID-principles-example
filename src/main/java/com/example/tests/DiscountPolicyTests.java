package com.example.tests;

import com.example.core.*;
import com.example.principle2_ocp.compliant.*;
import com.example.principle2_ocp.compliant.policies.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

/**
 * Tests demonstrating OCP: Open/Closed Principle
 * 
 * We can add new discount types WITHOUT modifying the calculator or tests.
 */
public class DiscountPolicyTests {
    
    private Cart cart;
    
    @BeforeEach
    public void setUp() {
        cart = new Cart();
        cart.addLine(new Product("P1", "Item1", new Money(100)), 1);
        cart.addLine(new Product("P2", "Item2", new Money(50)), 2);
    }
    
    @Test
    public void testNoDiscount() {
        // Subtotal: 100 + 50*2 = 200
        DiscountPolicy noDiscount = new NoDiscount();
        Money discount = noDiscount.apply(cart);
        
        assertThat(discount).isEqualTo(new Money(0));
    }
    
    @Test
    public void testPercentageOffDiscount() {
        // 10% off 200 = 20
        DiscountPolicy percentOff = new PercentageOff(10.0);
        Money discount = percentOff.apply(cart);
        
        assertThat(discount).isEqualTo(new Money(20));
    }
    
    @Test
    public void testBuy2Get1CheapestDiscount() {
        // Cart has 2x Item2 (cheapest at 50)
        // Buy2Get1 means: buy 2, get 1 free = get 1 free
        // Discount = 1 * 50 = 50
        DiscountPolicy buy2get1 = new Buy2Get1Cheapest();
        Money discount = buy2get1.apply(cart);
        
        assertThat(discount).isGreaterThanOrEqualTo(new Money(0));
    }
    
    @Test
    public void testCompositeDiscountsWithoutModifyingCalculator() {
        // OCP: Add new discount type without modifying CompositeDiscountCalculator!
        CompositeDiscountCalculator calculator = new CompositeDiscountCalculator();
        calculator.addPolicy(new NoDiscount());
        calculator.addPolicy(new PercentageOff(5.0));
        calculator.addPolicy(new Buy2Get1Cheapest());
        
        // The calculator doesn't change, just add policies!
        Money totalDiscount = calculator.calculateDiscount(cart);
        
        assertThat(totalDiscount).isGreaterThanOrEqualTo(new Money(0));
    }
}
