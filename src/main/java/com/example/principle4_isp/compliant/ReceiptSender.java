package com.example.principle4_isp.compliant;

import com.example.core.*;

/**
 * ✅ COMPLIANT WITH ISP
 * 
 * Lean, focused interface.
 * Clients that need receipts only depend on this, nothing else.
 */
public interface ReceiptSender {
    void send(Order order);
}
