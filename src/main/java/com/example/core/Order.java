package com.example.core;

import java.util.*;

/**
 * An order created from a cart after checkout.
 * Represents the committed state of a purchase.
 */
public class Order {
    private final String id;
    private final List<CartLine> lines;
    private final Money subtotal;
    private final Money taxes;
    private final Money discount;
    private final Money total;
    private final OrderStatus status;

    public enum OrderStatus {
        PENDING,
        PAYMENT_PROCESSING,
        PAYMENT_CONFIRMED,
        INVENTORY_RESERVED,
        COMPLETED,
        FAILED,
        CANCELLED
    }

    public Order(String id, List<CartLine> lines, Money subtotal, Money taxes, 
                 Money discount, Money total, OrderStatus status) {
        this.id = Objects.requireNonNull(id);
        this.lines = Collections.unmodifiableList(Objects.requireNonNull(lines));
        this.subtotal = Objects.requireNonNull(subtotal);
        this.taxes = Objects.requireNonNull(taxes);
        this.discount = Objects.requireNonNull(discount);
        this.total = Objects.requireNonNull(total);
        this.status = Objects.requireNonNull(status);
    }

    public String getId() {
        return id;
    }

    public List<CartLine> getLines() {
        return lines;
    }

    public Money getSubtotal() {
        return subtotal;
    }

    public Money getTaxes() {
        return taxes;
    }

    public Money getDiscount() {
        return discount;
    }

    public Money getTotal() {
        return total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", lines=" + lines +
                ", subtotal=" + subtotal +
                ", taxes=" + taxes +
                ", discount=" + discount +
                ", total=" + total +
                ", status=" + status +
                '}';
    }
}
