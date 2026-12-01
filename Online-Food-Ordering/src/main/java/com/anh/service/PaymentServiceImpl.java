package com.anh.service;

import com.anh.model.Order;
import com.anh.repository.OrderRepository;
import com.anh.response.PaymentResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Value("${stripe.api.key:}")
    private String stripeSecretKey;

    @Value("${stripe.webhook.secret:}")
    private String stripeWebhookSecret;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public PaymentResponse createPaymentLink(Order order) throws StripeException {
        Stripe.apiKey = stripeSecretKey;

        Long amount = order.getTotalPrice() != null && order.getTotalPrice() > 0 ? order.getTotalPrice() : order.getTotalAmount();
        if (amount == null) {
            amount = 0L;
        }

        if (amount <= 0) {
            PaymentResponse res = new PaymentResponse();
            res.setPayment_url(frontendUrl + "/payment/success/" + order.getId());
            return res;
        }

        SessionCreateParams params = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .putMetadata("orderId", String.valueOf(order.getId()))
                .setSuccessUrl(frontendUrl + "/payment/success/" + order.getId())
                .setCancelUrl(frontendUrl + "/payment/fail")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("vnd")
                                .setUnitAmount(amount)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Thanh toan don hang #" + order.getId())
                                        .build())
                                .build())
                        .build())
                .build();

        Session session = Session.create(params);
        order.setStripeSessionId(session.getId());
        orderRepository.save(order);

        PaymentResponse res = new PaymentResponse();
        res.setPayment_url(session.getUrl());

        return res;
    }

    @Override
    public boolean verifyStripeSessionPaid(Order order) throws StripeException {
        if (order == null) {
            return false;
        }
        Long amount = order.getTotalPrice() != null ? order.getTotalPrice() : order.getTotalAmount();
        if (amount != null && amount <= 0) {
            return true;
        }
        if (order.getStripeSessionId() == null || order.getStripeSessionId().trim().isEmpty()) {
            return false;
        }
        Stripe.apiKey = stripeSecretKey;
        Session session = Session.retrieve(order.getStripeSessionId());
        return session != null && "paid".equalsIgnoreCase(session.getPaymentStatus());
    }

    @Override
    public Event constructWebhookEvent(String payload, String sigHeader) throws Exception {
        if (stripeWebhookSecret == null || stripeWebhookSecret.trim().isEmpty()) {
            throw new IllegalStateException("Stripe webhook secret is not configured");
        }
        if (sigHeader == null || sigHeader.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing Stripe-Signature header");
        }
        return Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret.trim());
    }
}
