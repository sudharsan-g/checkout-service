package com.shopflow.checkout;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CheckoutService {

    /** Orders above this subtotal get the big-order discount. */
    static final BigDecimal BIG_ORDER = new BigDecimal("5000");
    static final BigDecimal BIG_ORDER_RATE = new BigDecimal("0.10");

    public CheckoutResult checkout(CheckoutRequest req) {
        if (req.phone() == null || req.phone().isBlank()) {
            return new CheckoutResult(OrderStatus.REJECTED_INVALID_PHONE, BigDecimal.ZERO, req.subtotal());
        }
        BigDecimal discount = discount(req);
        BigDecimal total = req.subtotal().subtract(discount);
        return new CheckoutResult(OrderStatus.CONFIRMED, discount, total);
    }

    BigDecimal discount(CheckoutRequest req) {
        if (req.subtotal().compareTo(BIG_ORDER) > 0) {
            return req.subtotal().multiply(BIG_ORDER_RATE).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2);
    }
}
