package com.example.infrastructure.adapters;

import com.example.core.*;
import com.example.principle4_isp.compliant.*;

/**
 * Fake email receipt sender.
 * 
 * In a real application, this would send emails via SMTP.
 * For now, it just prints to console.
 * Easy to swap with SMS, printer, or other implementations.
 */
public class EmailReceiptSender implements ReceiptSender {
    
    @Override
    public void send(Order order) {
        System.out.println("📧 Sending email receipt for order " + order.getId() + 
                         " (customer@example.com)");
        System.out.println("   Total: " + order.getTotal());
    }
}
