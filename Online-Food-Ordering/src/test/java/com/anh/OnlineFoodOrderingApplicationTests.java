package com.anh;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class OnlineFoodOrderingApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Value("${stripe.api.key:}")
    private String stripeSecretKey;

    @Test
    void contextLoadsAndOptionalStripeCheck() throws Exception {
        assertNotNull(applicationContext);
        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            return;
        }
        Stripe.apiKey = stripeSecretKey;
        SessionCreateParams params = SessionCreateParams.builder()
            .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
            .setMode(SessionCreateParams.Mode.PAYMENT)
            .setSuccessUrl("http://localhost:5173/success")
            .setCancelUrl("http://localhost:5173/fail")
            .addLineItem(SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency("usd")
                    .setUnitAmount(1000L)
                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName("Test Product")
                        .build())
                    .build())
                .build())
            .build();
        Session session = Session.create(params);
        assertNotNull(session.getUrl());
    }
}
