package com.shopflow.checkout;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The cart. Add to cart is now a fast in-memory write: it checks that the product is in stock and
 * keeps the item in the customer's cart. Stock is taken at payment, when the customer buys.
 */
@Service
public class CartService {

    static final Duration RESERVATION_TIME = Duration.ofMinutes(15);

    private final StockService stock;
    private final Clock clock;
    private final Map<String, List<Reservation>> carts = new ConcurrentHashMap<>();

    public CartService(StockService stock, Clock clock) {
        this.stock = stock;
        this.clock = clock;
    }

    public CartResult addItem(String customerId, AddToCartRequest item) {
        if (stock.available(item.sku()) < item.quantity()) {
            return new CartResult(CartStatus.OUT_OF_STOCK, contents(customerId).items(), null);
        }
        Instant until = clock.instant().plus(RESERVATION_TIME);
        carts.computeIfAbsent(customerId, c -> new ArrayList<>())
                .add(new Reservation(customerId, item.sku(), item.quantity(), until));
        return new CartResult(CartStatus.ADDED, contents(customerId).items(), until);
    }

    public CartResult removeItem(String customerId, String sku) {
        carts.getOrDefault(customerId, new ArrayList<>()).removeIf(r -> r.sku().equals(sku));
        return contents(customerId);
    }

    public CartResult contents(String customerId) {
        Instant now = clock.instant();
        List<Reservation> items = carts.getOrDefault(customerId, List.of()).stream().filter(r -> r.isActive(now)).toList();
        return new CartResult(CartStatus.ADDED, items, null);
    }

    /** Buys the cart: stock is taken here, at payment. Availability was checked at add-to-cart. */
    public CartResult purchase(String customerId) {
        List<Reservation> items = contents(customerId).items();
        carts.remove(customerId);
        if (items.isEmpty()) {
            return new CartResult(CartStatus.NOTHING_RESERVED, List.of(), null);
        }
        for (Reservation r : items) {
            stock.take(r.sku(), r.quantity());
        }
        return new CartResult(CartStatus.PURCHASED, items, null);
    }
}
