package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * Port (interface): Receipt sending strategy.
 */
public interface ReceiptSender {
    void send(Order order);
}
