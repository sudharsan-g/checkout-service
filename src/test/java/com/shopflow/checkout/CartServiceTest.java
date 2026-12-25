package com.shopflow.checkout;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CartServiceTest {

    private final MutableClock clock = new MutableClock();
    private final StockService stock = new StockService(clock);
    private final CartService cart = new CartService(stock, clock);

    @Test
    void adding_to_cart_keeps_the_item_for_15_minutes() {
        CartResult r = cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));

        assertEquals(CartStatus.ADDED, r.status());
        assertEquals(clock.instant().plus(Duration.ofMinutes(15)), r.reservedUntil());
        assertEquals(1, r.items().size());
    }

    @Test
    void out_of_stock_products_cannot_be_added() {
        stock.setOnHand("LAMP-01", 0);

        assertEquals(CartStatus.OUT_OF_STOCK, cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1)).status());
    }

    @Test
    void stock_is_taken_when_the_customer_buys() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));

        assertEquals(CartStatus.PURCHASED, cart.purchase("c-1").status());
        assertEquals(0, stock.onHand("LAMP-01"));
    }

    @Test
    void cart_items_expire_after_15_minutes() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));
        clock.advance(Duration.ofMinutes(15));

        assertEquals(CartStatus.NOTHING_RESERVED, cart.purchase("c-1").status());
    }

    @Test
    void removing_an_item_empties_the_cart() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));
        cart.removeItem("c-1", "LAMP-01");

        assertEquals(0, cart.contents("c-1").items().size());
    }
}
