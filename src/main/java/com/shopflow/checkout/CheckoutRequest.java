package com.shopflow.checkout;

import java.math.BigDecimal;

/**
 * A checkout. A guest has no {@code customerId} and gives an {@code email} instead; a signed-in
 * customer may leave the email out.
 */
public record CheckoutRequest(String customerId, String email, String phone, BigDecimal subtotal,
                              boolean loyaltyMember, boolean cardVerified) {

    public CheckoutRequest(String customerId, String phone, BigDecimal subtotal, boolean loyaltyMember, boolean cardVerified) {
        this(customerId, null, phone, subtotal, loyaltyMember, cardVerified);
    }

    public CheckoutRequest(String customerId, String phone, BigDecimal subtotal, boolean loyaltyMember) {
        this(customerId, null, phone, subtotal, loyaltyMember, true);
    }

    public CheckoutRequest(String customerId, String phone, BigDecimal subtotal) {
        this(customerId, null, phone, subtotal, false, true);
    }

    /** A guest who gives only an email. */
    public static CheckoutRequest guest(String email, BigDecimal subtotal) {
        return guest(email, null, subtotal);
    }

    public static CheckoutRequest guest(String email, String phone, BigDecimal subtotal) {
        return new CheckoutRequest(null, email, phone, subtotal, false, true);
    }

    public boolean isGuest() {
        return customerId == null || customerId.isBlank();
    }

    public boolean hasPhone() {
        return phone != null && !phone.isBlank();
    }
}
