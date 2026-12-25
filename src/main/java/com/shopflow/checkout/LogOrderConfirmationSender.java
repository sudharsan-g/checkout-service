package com.shopflow.checkout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Sends the order confirmation email. Logs it for now; the email sender plugs in here. */
@Component
public class LogOrderConfirmationSender implements OrderConfirmationSender {
    private static final Logger log = LoggerFactory.getLogger(LogOrderConfirmationSender.class);

    @Override
    public void send(String email, CheckoutResult order) {
        // Like every order confirmation, it shows the discount and the total (CHK-4).
        log.info("Email {}: order {} is {}, discount {}, total {}", email, order.orderId(), order.status(),
                order.discount(), order.total());
    }
}
