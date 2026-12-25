package com.shopflow.checkout;

/** The status payment-service returns from POST /payments. */
public enum PaymentStatus {
    PAID,
    PAYMENT_FAILED,
    VERIFICATION_REQUIRED,
    AWAITING_APPROVAL
}
