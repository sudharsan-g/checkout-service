package com.shopflow.checkout;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CheckoutService {

    /** Orders above this subtotal get the big-order discount. */
    static final BigDecimal BIG_ORDER = new BigDecimal("5000");
    static final BigDecimal BIG_ORDER_RATE = new BigDecimal("0.10");
    /** Extra rate for loyalty members, on top of the big-order discount. */
    static final BigDecimal LOYALTY_RATE = new BigDecimal("0.05");
    /** No order gets more than this much discount in total. */
    static final BigDecimal MAX_DISCOUNT = new BigDecimal("2000.00");
    /** Same threshold payment-service uses for manager approval. */
    static final BigDecimal APPROVAL_THRESHOLD = new BigDecimal("50000");

    public CheckoutResult checkout(CheckoutRequest req) {
        if (!PhoneValidator.isValid(req.phone())) {
            return new CheckoutResult(OrderStatus.REJECTED_INVALID_PHONE, BigDecimal.ZERO, req.subtotal());
        }
        BigDecimal discount = discount(req);
        BigDecimal total = req.subtotal().subtract(discount);
        OrderStatus status = total.compareTo(APPROVAL_THRESHOLD) > 0 ? OrderStatus.AWAITING_APPROVAL : OrderStatus.CONFIRMED;
        return new CheckoutResult(status, discount, total);
    }

    BigDecimal discount(CheckoutRequest req) {
        BigDecimal rate = BigDecimal.ZERO;
        if (req.subtotal().compareTo(BIG_ORDER) > 0) {
            rate = rate.add(BIG_ORDER_RATE);
        }
        if (!req.loyaltyMember()) {
            return req.subtotal().multiply(rate).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal discount = req.subtotal().multiply(rate.add(LOYALTY_RATE)).setScale(2, RoundingMode.HALF_UP);
        return discount.min(MAX_DISCOUNT);
    }
}
