package com.shopflow.checkout;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductServiceTest {

    private final MutableClock clock = new MutableClock();
    private final StockService stock = new StockService(clock);
    private final ProductService products = new ProductService(stock);

    @Test
    void five_or_fewer_shows_only_n_left() {
        stock.setOnHand("TEE-RED-M", 5);
        assertEquals("Only 5 left", products.view("TEE-RED-M").lowStockHint());
    }

    @Test
    void more_than_five_shows_no_hint() {
        stock.setOnHand("TEE-RED-M", 6);
        assertNull(products.view("TEE-RED-M").lowStockHint());
    }

    @Test
    void reserved_stock_is_not_counted_as_left() {
        stock.setOnHand("TEE-RED-M", 6);
        stock.reserve("c-1", "TEE-RED-M", 2, Instant.parse("2026-12-14T10:15:00Z"));

        ProductView view = products.view("TEE-RED-M");
        assertEquals(4, view.available());
        assertEquals("Only 4 left", view.lowStockHint());
    }

    @Test
    void sold_out_shows_no_hint() {
        stock.setOnHand("TEE-RED-M", 0);
        assertNull(products.view("TEE-RED-M").lowStockHint());
    }
}
