package com.shopflow.checkout;

public interface PaymentClient {
    PaymentStatus pay(PaymentRequest order);
}
