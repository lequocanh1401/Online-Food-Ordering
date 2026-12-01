package com.anh.service;

import com.anh.model.Order;
import com.anh.response.PaymentResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;

public interface PaymentService {
    PaymentResponse createPaymentLink(Order order) throws StripeException;

    boolean verifyStripeSessionPaid(Order order) throws StripeException;

    Event constructWebhookEvent(String payload, String sigHeader) throws Exception;
}