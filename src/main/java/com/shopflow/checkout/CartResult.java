package com.shopflow.checkout;

import java.time.Instant;
import java.util.List;

public record CartResult(CartStatus status, List<Reservation> items, Instant reservedUntil) {
}
