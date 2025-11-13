package com.example.core;

import java.util.Objects;

/**
 * A single line in a cart: a product and its quantity.
 */
public class CartLine {
    private final Product product;
    private final int quantity;

    public CartLine(Product product, int quantity) {
        this.product = Objects.requireNonNull(product);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getLineTotal() {
        return product.getPrice().multiply(quantity);
    }

    @Override
    public String toString() {
        return quantity + "x " + product.getName() + " = " + getLineTotal();
    }
}
