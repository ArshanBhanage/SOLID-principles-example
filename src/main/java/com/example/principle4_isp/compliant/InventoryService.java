package com.example.principle4_isp.compliant;

import com.example.core.*;

/**
 * ✅ COMPLIANT WITH ISP
 * 
 * Lean, focused interface.
 * Clients that need inventory only depend on this, nothing else.
 */
public interface InventoryService {
    void reserve(Order order) throws InventoryException;
    
    class InventoryException extends Exception {
        public InventoryException(String message) {
            super(message);
        }
    }
}
