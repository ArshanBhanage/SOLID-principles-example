package com.example.principle4_isp.compliant;

import com.example.core.*;

/**
 * ✅ Test double for InventoryService
 * 
 * Small, focused fake that only implements what's needed.
 */
public class FakeInventoryService implements InventoryService {
    
    private boolean shouldFail = false;
    
    public void setShouldFail(boolean fail) {
        this.shouldFail = fail;
    }
    
    @Override
    public void reserve(Order order) throws InventoryException {
        if (shouldFail) {
            throw new InventoryException("Fake inventory failure");
        }
        // Fake success
    }
}
