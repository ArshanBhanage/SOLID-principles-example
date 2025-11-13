package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * Port (interface): Tax calculation strategy.
 * 
 * Any class implementing this can provide tax calculations.
 * We don't care about the implementation details.
 */
public interface TaxCalculator {
    Money calculateTaxFor(Cart cart);
}
