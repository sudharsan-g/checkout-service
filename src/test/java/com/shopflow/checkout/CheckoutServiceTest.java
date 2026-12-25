package com.shopflow.checkout;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckoutServiceTest {

    private final List<PaymentRequest> charged = new ArrayList<>();
    private PaymentStatus paymentAnswer = PaymentStatus.PAID;
    private final List<String> emailed = new ArrayList<>();
    private final CheckoutService service = new CheckoutService(order -> {
        charged.add(order);
        return paymentAnswer;
    }, (email, order) -> emailed.add(email + " " + order.status()));

    @Test
    void big_orders_get_ten_percent_off() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("6000")));
        assertEquals(new BigDecimal("600.00"), r.discount());
        assertEquals(OrderStatus.CONFIRMED, r.status());
    }

    @Test
    void loyalty_members_get_an_extra_five_percent() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("6000"), true));
        assertEquals(new BigDecimal("900.00"), r.discount());
    }

    @Test
    void loyalty_discount_is_capped_at_2000() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("40000"), true));
        assertEquals(new BigDecimal("2000.00"), r.discount());
    }

    @Test
    void orders_over_50000_show_awaiting_approval() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("60000")));
        assertEquals(OrderStatus.AWAITING_APPROVAL, r.status());
    }

    @Test
    void the_order_is_charged_through_payment_service() {
        CheckoutResult r = service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("6000")));

        assertEquals(OrderStatus.CONFIRMED, r.status());
        assertEquals(1, charged.size());
        assertEquals(new BigDecimal("5400.00"), charged.get(0).amount());
        assertEquals(r.orderId(), charged.get(0).id());
    }

    @Test
    void the_order_is_confirmed_only_when_payment_says_paid() {
        paymentAnswer = PaymentStatus.VERIFICATION_REQUIRED;
        assertEquals(OrderStatus.VERIFICATION_REQUIRED,
                service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("900"))).status());

        paymentAnswer = PaymentStatus.PAYMENT_FAILED;
        assertEquals(OrderStatus.PAYMENT_FAILED,
                service.checkout(new CheckoutRequest("c-1", "9876543210", new BigDecimal("900"))).status());
    }

    @Test
    void invalid_phone_is_rejected_before_any_payment() {
        service.checkout(new CheckoutRequest("c-1", "12345", new BigDecimal("900")));
        assertEquals(0, charged.size());
    }

    @Test
    void a_guest_can_order_with_just_an_email() {
        CheckoutResult r = service.checkout(CheckoutRequest.guest("asha@example.com", new BigDecimal("900")));

        assertEquals(OrderStatus.CONFIRMED, r.status());
        assertEquals("asha@example.com", r.email());
        assertEquals(null, charged.get(0).customerId());
        assertEquals(List.of("asha@example.com CONFIRMED"), emailed);
    }

    @Test
    void a_phone_a_guest_gives_must_still_be_valid() {
        CheckoutResult r = service.checkout(CheckoutRequest.guest("asha@example.com", "12345", new BigDecimal("900")));

        assertEquals(OrderStatus.REJECTED_INVALID_PHONE, r.status());
        assertEquals(0, charged.size());
        assertEquals(List.of(), emailed, "no confirmation for a rejected order");
    }

    @Test
    void guest_orders_get_the_same_discounts() {
        CheckoutResult r = service.checkout(CheckoutRequest.guest("asha@example.com", "9876543210", new BigDecimal("6000")));
        assertEquals(new BigDecimal("600.00"), r.discount());
    }

    @Test
    void a_guest_without_an_email_is_rejected() {
        CheckoutResult r = service.checkout(CheckoutRequest.guest(" ", "9876543210", new BigDecimal("900")));

        assertEquals(OrderStatus.REJECTED_MISSING_EMAIL, r.status());
        assertEquals(0, charged.size());
    }
}
