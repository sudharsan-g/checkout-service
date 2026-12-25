package com.shopflow.checkout;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Stock on hand per product, and the reservations customers hold on it. */
@Service
public class StockService {

    private final Clock clock;
    private final Map<String, Integer> onHand = new HashMap<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public StockService(Clock clock) {
        this.clock = clock;
        // Demo catalogue: LAMP-01 is the "last item" product.
        onHand.put("LAMP-01", 1);
        onHand.put("TEE-RED-M", 4);
        onHand.put("MUG-WHITE", 20);
    }

    public synchronized void setOnHand(String sku, int quantity) {
        onHand.put(sku, quantity);
    }

    public synchronized int onHand(String sku) {
        return onHand.getOrDefault(sku, 0);
    }

    /** Stock nobody else holds right now: on hand minus every active reservation. */
    public synchronized int available(String sku) {
        Instant now = clock.instant();
        int held = reservations.stream()
                .filter(r -> r.sku().equals(sku) && r.isActive(now))
                .mapToInt(Reservation::quantity)
                .sum();
        return onHand(sku) - held;
    }

    /** Holds the stock for the customer, or returns false when not enough is free. */
    public synchronized boolean reserve(String customerId, String sku, int quantity, Instant until) {
        if (available(sku) < quantity) {
            return false;
        }
        reservations.add(new Reservation(customerId, sku, quantity, until));
        return true;
    }

    public synchronized void release(String customerId, String sku) {
        reservations.removeIf(r -> r.customerId().equals(customerId) && r.sku().equals(sku));
    }

    /** The customer's reservations that have not expired. */
    public synchronized List<Reservation> activeReservations(String customerId) {
        Instant now = clock.instant();
        return reservations.stream().filter(r -> r.customerId().equals(customerId) && r.isActive(now)).toList();
    }

    /** Takes sold items off the shelf. */
    public synchronized void take(String sku, int quantity) {
        onHand.merge(sku, -quantity, Integer::sum);
    }

    /** Turns the customer's active reservations into sold stock. */
    public synchronized List<Reservation> sell(String customerId) {
        List<Reservation> sold = activeReservations(customerId);
        for (Reservation r : sold) {
            onHand.merge(r.sku(), -r.quantity(), Integer::sum);
        }
        reservations.removeIf(r -> r.customerId().equals(customerId));
        return sold;
    }
}
