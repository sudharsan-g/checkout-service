package com.shopflow.checkout;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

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

    private final PaymentClient payments;
    private final OrderConfirmationSender confirmations;

    public CheckoutService(PaymentClient payments, OrderConfirmationSender confirmations) {
        this.payments = payments;
        this.confirmations = confirmations;
    }

    public CheckoutResult checkout(CheckoutRequest req) {
        if (req.isGuest() && (req.email() == null || req.email().isBlank())) {
            return new CheckoutResult(OrderStatus.REJECTED_MISSING_EMAIL, BigDecimal.ZERO, req.subtotal(), null, req.email());
        }
        CheckoutResult result = placeOrder(req);
        // Only a confirmed order gets a confirmation email.
        if (req.isGuest() && result.status() == OrderStatus.CONFIRMED) {
            confirmations.send(req.email(), result);
        }
        return result;
    }

    private CheckoutResult placeOrder(CheckoutRequest req) {
        // A guest needs only an email; a phone that is given must still be valid.
        boolean phoneNeeded = !req.isGuest() || req.hasPhone();
        if (phoneNeeded && !PhoneValidator.isValid(req.phone())) {
            return new CheckoutResult(OrderStatus.REJECTED_INVALID_PHONE, BigDecimal.ZERO, req.subtotal(), null, req.email());
        }
        BigDecimal discount = discount(req);
        BigDecimal total = req.subtotal().subtract(discount);
        String orderId = UUID.randomUUID().toString();
        if (total.compareTo(APPROVAL_THRESHOLD) > 0) {
            return new CheckoutResult(OrderStatus.AWAITING_APPROVAL, discount, total, orderId, req.email());
        }
        // payment-service takes the money; the order is CONFIRMED only when it says PAID.
        PaymentStatus paid = payments.pay(new PaymentRequest(orderId, req.customerId(), total, req.cardVerified(), false));
        return new CheckoutResult(orderStatus(paid), discount, total, orderId, req.email());
    }

    static OrderStatus orderStatus(PaymentStatus payment) {
        return switch (payment) {
            case PAID -> OrderStatus.CONFIRMED;
            case AWAITING_APPROVAL -> OrderStatus.AWAITING_APPROVAL;
            case VERIFICATION_REQUIRED -> OrderStatus.VERIFICATION_REQUIRED;
            case PAYMENT_FAILED -> OrderStatus.PAYMENT_FAILED;
        };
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
