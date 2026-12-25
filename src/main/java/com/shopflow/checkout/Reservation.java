package com.shopflow.checkout;

import java.time.Instant;

/** Stock held for one customer until {@code expiresAt}. */
public record Reservation(String customerId, String sku, int quantity, Instant expiresAt) {

    public boolean isActive(Instant now) {
        return now.isBefore(expiresAt);
    }
}
