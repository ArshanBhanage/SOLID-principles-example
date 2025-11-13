package com.example.principle4_isp.compliant;

import com.example.core.*;
import java.util.Optional;

/**
 * ✅ COMPLIANT WITH ISP: Interface Segregation Principle
 * 
 * "Clients should not be forced to depend on interfaces they don't use."
 * 
 * Instead of one fat interface, we have MANY lean interfaces.
 * Each interface has ONE responsibility.
 * 
 * Benefits:
 * 1. Test doubles are TINY (only implement what you use)
 * 2. Clients depend only on what they need
 * 3. Easy to understand what each interface does
 * 4. Easy to swap implementations
 * 
 * Real-world analogy: A car needs wheels, an engine, and steering.
 * It doesn't need to be a plane OR boat. Each interface is specific.
 */
public interface PaymentProcessor {
    PaymentResult charge(Order order, Money amount);
}
