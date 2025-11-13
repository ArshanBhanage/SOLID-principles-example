package com.example.principle4_isp.compliant;

import com.example.core.*;

/**
 * ✅ Test double for ReceiptSender
 * 
 * Tiny fake - just one method!
 */
public class FakeReceiptSender implements ReceiptSender {
    
    private Order lastReceiptSent;
    
    @Override
    public void send(Order order) {
        this.lastReceiptSent = order;
    }
    
    public Order getLastReceiptSent() {
        return lastReceiptSent;
    }
}
