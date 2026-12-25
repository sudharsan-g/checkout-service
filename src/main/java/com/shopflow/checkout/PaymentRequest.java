package com.shopflow.checkout;

import java.math.BigDecimal;

/** The order as payment-service's POST /payments expects it. */
public record PaymentRequest(String id, String customerId, BigDecimal amount, boolean cardVerified, boolean managerApproved) {
}
