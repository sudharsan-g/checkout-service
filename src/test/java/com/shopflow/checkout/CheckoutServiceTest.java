package com.shopflow.checkout;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckoutServiceTest {

    private final CheckoutService service = new CheckoutService();

    @Test
    void big_orders_get_ten_percent_off() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("6000")));
        assertEquals(new BigDecimal("600.00"), r.discount());
        assertEquals(OrderStatus.CONFIRMED, r.status());
    }

    @Test
    void orders_over_50000_show_awaiting_approval() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("60000")));
        assertEquals(OrderStatus.AWAITING_APPROVAL, r.status());
    }
}
