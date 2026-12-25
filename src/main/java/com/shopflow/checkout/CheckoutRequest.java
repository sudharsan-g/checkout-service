package com.shopflow.checkout;

import java.math.BigDecimal;

public record CheckoutRequest(String customerId, String phone, BigDecimal subtotal, boolean loyaltyMember, boolean cardVerified) {

    public CheckoutRequest(String customerId, String phone, BigDecimal subtotal, boolean loyaltyMember) {
        this(customerId, phone, subtotal, loyaltyMember, true);
    }

    public CheckoutRequest(String customerId, String phone, BigDecimal subtotal) {
        this(customerId, phone, subtotal, false, true);
    }
}
