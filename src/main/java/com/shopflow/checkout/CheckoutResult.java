package com.shopflow.checkout;

import java.math.BigDecimal;

public record CheckoutResult(OrderStatus status, BigDecimal discount, BigDecimal total, String orderId) {

    public CheckoutResult(OrderStatus status, BigDecimal discount, BigDecimal total) {
        this(status, discount, total, null);
    }
}
