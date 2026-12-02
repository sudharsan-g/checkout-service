package com.shopflow.checkout;

import java.math.BigDecimal;

public record CheckoutResult(OrderStatus status, BigDecimal discount, BigDecimal total) {
}
