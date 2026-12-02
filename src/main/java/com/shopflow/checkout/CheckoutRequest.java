package com.shopflow.checkout;

import java.math.BigDecimal;

public record CheckoutRequest(String customerId, String phone, BigDecimal subtotal, boolean loyaltyMember) {

    public CheckoutRequest(String customerId, String phone, BigDecimal subtotal) {
        this(customerId, phone, subtotal, false);
    }
}
