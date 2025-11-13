package com.example.principle1_srp.compliant;

import com.example.core.*;

/**
 * Port (interface): Inventory reservation strategy.
 */
public interface InventoryService {
    void reserve(Order order) throws InventoryException;
    
    class InventoryException extends Exception {
        public InventoryException(String message) {
            super(message);
        }
    }
}
