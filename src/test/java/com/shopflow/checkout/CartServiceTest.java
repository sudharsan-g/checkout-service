package com.shopflow.checkout;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CartServiceTest {

    private final MutableClock clock = new MutableClock();
    private final StockService stock = new StockService(clock);
    private final CartService cart = new CartService(stock, clock);

    @Test
    void adding_to_cart_reserves_the_stock_for_15_minutes() {
        CartResult r = cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));

        assertEquals(CartStatus.ADDED, r.status());
        assertEquals(clock.instant().plus(Duration.ofMinutes(15)), r.reservedUntil());
        assertEquals(0, stock.available("LAMP-01"));
        assertEquals("LAMP-01", r.items().get(0).sku());
    }

    @Test
    void reserved_stock_cannot_go_into_another_cart() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));

        assertEquals(CartStatus.OUT_OF_STOCK, cart.addItem("c-2", new AddToCartRequest("LAMP-01", 1)).status());
    }

    @Test
    void the_last_item_is_sold_only_once() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));
        cart.addItem("c-2", new AddToCartRequest("LAMP-01", 1));

        assertEquals(CartStatus.PURCHASED, cart.purchase("c-1").status());
        assertEquals(CartStatus.NOTHING_RESERVED, cart.purchase("c-2").status());
        assertEquals(0, stock.onHand("LAMP-01"));
    }

    @Test
    void stock_is_released_after_15_minutes() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));
        clock.advance(Duration.ofMinutes(15));

        assertEquals(1, stock.available("LAMP-01"));
        assertEquals(CartStatus.ADDED, cart.addItem("c-2", new AddToCartRequest("LAMP-01", 1)).status());
        assertEquals(CartStatus.NOTHING_RESERVED, cart.purchase("c-1").status());
    }

    @Test
    void removing_an_item_releases_its_stock() {
        cart.addItem("c-1", new AddToCartRequest("LAMP-01", 1));
        cart.removeItem("c-1", "LAMP-01");

        assertEquals(1, stock.available("LAMP-01"));
    }
}
