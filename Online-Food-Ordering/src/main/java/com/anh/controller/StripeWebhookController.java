package com.anh.controller;

import com.anh.model.Order;
import com.anh.service.OrderService;
import com.anh.service.PaymentService;
import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/stripe")
public class StripeWebhookController {

    private static final Logger log = LoggerFactory.getLogger(StripeWebhookController.class);

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/webhook")
    public ResponseEntity<?> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "Stripe-Signature", required = false) String sigHeader) {
        Event event;
        try {
            event = paymentService.constructWebhookEvent(payload, sigHeader);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.warn("Từ chối Stripe webhook không hợp lệ: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid Stripe webhook signature"));
        } catch (Exception e) {
            log.warn("Xác thực chữ ký Stripe webhook thất bại: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Webhook verification failed"));
        }

        if ("checkout.session.completed".equals(event.getType())) {
            try {
                Optional<StripeObject> dataObj = event.getDataObjectDeserializer().getObject();
                if (dataObj.isPresent() && dataObj.get() instanceof Session session) {
                    if ("paid".equalsIgnoreCase(session.getPaymentStatus())) {
                        String orderIdStr = session.getMetadata() != null ? session.getMetadata().get("orderId") : null;
                        if (orderIdStr != null) {
                            Long orderId = Long.parseLong(orderIdStr);
                            Order order = orderService.findOrderById(orderId);
                            if ("STRIPE".equalsIgnoreCase(order.getPaymentMethod()) && "PENDING".equalsIgnoreCase(order.getOrderStatus())) {
                                orderService.updateOrder(orderId, "PAID");
                                log.info("Đã xác nhận thanh toán đơn #{} qua Stripe Webhook", orderId);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Lỗi xử lý sự kiện Stripe webhook", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Webhook processing error"));
            }
        }

        return ResponseEntity.ok(Map.of("received", true));
    }
}
