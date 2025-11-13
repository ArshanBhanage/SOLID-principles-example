package com.example.principle2_ocp.violation;

import com.example.core.*;
import java.util.List;

/**
 * ❌ VIOLATION OF OCP: Open/Closed Principle
 * 
 * "Open for extension, closed for modification"
 * 
 * This class is CLOSED FOR EXTENSION and OPEN FOR MODIFICATION.
 * You must edit this class to add a new discount type!
 * 
 * Every time you add a new discount, you must:
 * 1. Add a new field
 * 2. Modify the constructor
 * 3. Modify the calculateDiscount method
 * 4. Update the tests
 * 
 * This violates OCP because the class is not open to extension - you MUST modify it.
 */
public class MonolithicDiscountCalculator {
    
    private final boolean hasPercentageOff;
    private final double percentageOffAmount;
    
    private final boolean hasBuyOneGetOne;
    
    private final boolean hasBuyThreeGetOneOff;
    
    // And you keep adding more fields and checks...
    // This is a nightmare to maintain!
    
    public MonolithicDiscountCalculator(boolean hasPercentageOff, double percentageOffAmount,
                                       boolean hasBuyOneGetOne, boolean hasBuyThreeGetOneOff) {
        this.hasPercentageOff = hasPercentageOff;
        this.percentageOffAmount = percentageOffAmount;
        this.hasBuyOneGetOne = hasBuyOneGetOne;
        this.hasBuyThreeGetOneOff = hasBuyThreeGetOneOff;
    }
    
    public Money calculateDiscount(Cart cart) {
        Money totalDiscount = new Money(0);
        
        // Reason to change #1: Percentage off logic changes
        if (hasPercentageOff) {
            totalDiscount = totalDiscount.add(
                cart.getSubtotal().multiply(percentageOffAmount / 100.0)
            );
        }
        
        // Reason to change #2: Buy-one-get-one logic changes
        if (hasBuyOneGetOne) {
            totalDiscount = totalDiscount.add(
                calculateBuyOneGetOne(cart)
            );
        }
        
        // Reason to change #3: Buy-three-get-one logic changes
        if (hasBuyThreeGetOneOff) {
            totalDiscount = totalDiscount.add(
                calculateBuyThreeGetOne(cart)
            );
        }
        
        // And you keep adding more if statements... Smell!
        
        return totalDiscount;
    }
    
    private Money calculateBuyOneGetOne(Cart cart) {
        // Hard to understand, buried in this class
        return new Money(0);
    }
    
    private Money calculateBuyThreeGetOne(Cart cart) {
        // Hard to understand, buried in this class
        return new Money(0);
    }
}
