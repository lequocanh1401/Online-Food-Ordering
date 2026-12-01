package com.anh.service;

import com.anh.model.Order;
import com.anh.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * Job định kỳ tự động hủy các đơn STRIPE bỏ dở ở trạng thái PENDING quá N phút để hoàn tồn kho.
 */
@Component
public class OrderExpirationJob {

    private static final Logger log = LoggerFactory.getLogger(OrderExpirationJob.class);

    @Value("${order.stripe.expiration-minutes:15}")
    private long expirationMinutes;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Scheduled(fixedDelayString = "${order.stripe.cleanup-interval-ms:60000}")
    public void expireUnpaidStripeOrders() {
        long cutoffMillis = System.currentTimeMillis() - (expirationMinutes * 60_000L);
        Date cutoff = new Date(cutoffMillis);
        List<Order> expiredOrders = orderRepository.findByPaymentMethodIgnoreCaseAndOrderStatusIgnoreCaseAndCreatedAtBefore(
                "STRIPE", "PENDING", cutoff);

        for (Order order : expiredOrders) {
            try {
                orderService.updateOrder(order.getId(), "CANCELLED");
                log.info("Đã tự động hủy đơn STRIPE quá hạn #{} (quá {} phút) và hoàn tồn kho", order.getId(), expirationMinutes);
            } catch (Exception e) {
                log.warn("Không thể tự hủy đơn STRIPE quá hạn #{}: {}", order.getId(), e.getMessage());
            }
        }
    }
}
