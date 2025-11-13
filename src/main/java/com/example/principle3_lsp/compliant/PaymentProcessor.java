package com.example.principle3_lsp.compliant;

import com.example.core.*;

/**
 * Port (interface): Payment processing with LSP-compliant contract.
 * 
 * Contract requirements:
 * 1. charge() returns immediately with success or failure
 * 2. Transaction ID is available immediately on success
 * 3. charge() is idempotent: calling twice with same orderId gives same result
 * 4. Any implementation can be substituted for any other without breaking code
 */
public interface PaymentProcessor {
    PaymentResult charge(Order order, Money amount);
}
