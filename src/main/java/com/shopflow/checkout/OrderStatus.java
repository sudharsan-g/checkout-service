package com.shopflow.checkout;

public enum OrderStatus {
    CONFIRMED,
    AWAITING_APPROVAL,
    VERIFICATION_REQUIRED,
    PAYMENT_FAILED,
    REJECTED_INVALID_PHONE,
    REJECTED_MISSING_EMAIL
}
