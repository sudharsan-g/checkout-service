package com.shopflow.checkout;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * The cart. Adding a product reserves its stock for the customer for 15 minutes, so nobody else
 * can buy it meanwhile. Reservations that are not bought in time are released.
 */
@Service
public class CartService {

    static final Duration RESERVATION_TIME = Duration.ofMinutes(15);

    private final StockService stock;
    private final Clock clock;

    public CartService(StockService stock, Clock clock) {
        this.stock = stock;
        this.clock = clock;
    }

    public CartResult addItem(String customerId, AddToCartRequest item) {
        Instant until = clock.instant().plus(RESERVATION_TIME);
        if (!stock.reserve(customerId, item.sku(), item.quantity(), until)) {
            return new CartResult(CartStatus.OUT_OF_STOCK, stock.activeReservations(customerId), null);
        }
        return new CartResult(CartStatus.ADDED, stock.activeReservations(customerId), until);
    }

    public CartResult removeItem(String customerId, String sku) {
        stock.release(customerId, sku);
        return new CartResult(CartStatus.ADDED, stock.activeReservations(customerId), null);
    }

    public CartResult contents(String customerId) {
        return new CartResult(CartStatus.ADDED, stock.activeReservations(customerId), null);
    }

    /** Buys what the customer still holds; expired reservations are gone and cannot be bought. */
    public CartResult purchase(String customerId) {
        List<Reservation> sold = stock.sell(customerId);
        if (sold.isEmpty()) {
            return new CartResult(CartStatus.NOTHING_RESERVED, List.of(), null);
        }
        return new CartResult(CartStatus.PURCHASED, sold, null);
    }
}
