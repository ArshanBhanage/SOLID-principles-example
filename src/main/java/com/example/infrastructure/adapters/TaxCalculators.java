package com.example.infrastructure.adapters;

import com.example.principle1_srp.compliant.*;
import com.example.principle2_ocp.compliant.*;
import com.example.principle2_ocp.compliant.policies.*;
import com.example.principle3_lsp.compliant.*;
import com.example.principle4_isp.compliant.*;

/**
 * Tax calculator implementations.
 */
public class TaxCalculators {
    
    /**
     * Flat 10% tax
     */
    public static class FlatTaxCalculator implements TaxCalculator {
        private final double taxRate;
        
        public FlatTaxCalculator(double taxRate) {
            this.taxRate = taxRate;
        }
        
        @Override
        public Money calculateTaxFor(Cart cart) {
            return cart.getSubtotal().multiply(taxRate);
        }
    }
    
    /**
     * No tax
     */
    public static class NoTaxCalculator implements TaxCalculator {
        @Override
        public Money calculateTaxFor(Cart cart) {
            return new Money(0);
        }
    }
}
