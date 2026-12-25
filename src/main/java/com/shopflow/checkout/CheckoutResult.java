package com.shopflow.checkout;

import java.math.BigDecimal;

/** The placed order. {@code email} is where a guest's order confirmation goes; null for signed-in customers. */
public record CheckoutResult(OrderStatus status, BigDecimal discount, BigDecimal total, String orderId, String email) {

    public CheckoutResult(OrderStatus status, BigDecimal discount, BigDecimal total, String orderId) {
        this(status, discount, total, orderId, null);
    }

    public CheckoutResult(OrderStatus status, BigDecimal discount, BigDecimal total) {
        this(status, discount, total, null, null);
    }
}
