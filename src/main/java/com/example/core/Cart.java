package com.example.core;

import java.util.*;

/**
 * Shopping cart containing multiple cart lines.
 * Mutable; clients add items to it.
 */
public class Cart {
    private final List<CartLine> lines = new ArrayList<>();

    public void addLine(CartLine line) {
        lines.add(Objects.requireNonNull(line));
    }

    public void addLine(Product product, int quantity) {
        addLine(new CartLine(product, quantity));
    }

    public List<CartLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public Money getSubtotal() {
        return lines.stream()
                .map(CartLine::getLineTotal)
                .reduce(new Money(0), Money::add);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    @Override
    public String toString() {
        return "Cart{" +
                "lines=" + lines +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}
