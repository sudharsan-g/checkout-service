package com.shopflow.checkout;

public interface OrderConfirmationSender {
    void send(String email, CheckoutResult order);
}
