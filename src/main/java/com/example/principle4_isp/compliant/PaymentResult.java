package com.example.principle4_isp.compliant;

import com.example.core.*;

/**
 * ✅ COMPLIANT WITH ISP
 * 
 * Lean, focused interface.
 * Clients that need payment only depend on this, nothing else.
 */
public interface PaymentResult {
    boolean isSuccess();
    String getTransactionId();
    String getReason();
}
