package com.shopflow.checkout;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls payment-service: POST /payments with the order, reads back the payment status. */
@Component
public class HttpPaymentClient implements PaymentClient {

    private final RestClient http;

    public HttpPaymentClient(@Value("${payment.base-url:http://localhost:8081}") String baseUrl) {
        this.http = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public PaymentStatus pay(PaymentRequest order) {
        return http.post().uri("/payments").body(order).retrieve().body(PaymentStatus.class);
    }
}
