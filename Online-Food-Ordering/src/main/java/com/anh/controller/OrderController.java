package com.anh.controller;

import com.anh.model.Order;
import com.anh.model.User;
import com.anh.request.CreateOrderRequest;
import com.anh.response.PaymentResponse;
import com.anh.service.OrderService;
import com.anh.service.PaymentService;
import com.anh.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private PaymentService paymentService; // Tiêm Service thanh toán vào đây

    @PostMapping("/order")
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest req,
                                         @RequestHeader("Authorization") String jwt) {
        try {
            User user = userService.findUserByJwtToken(jwt);
            Order order = orderService.createOrder(req, user);

            PaymentResponse res = new PaymentResponse();
            if (req.getPaymentMethod() != null && "COD".equalsIgnoreCase(req.getPaymentMethod().trim())) {
                res.setPayment_url(null);
            } else {
                // Mặc định hoặc chọn thanh toán trực tuyến: gọi Stripe để lấy link thanh toán
                res = paymentService.createPaymentLink(order);
            }

            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        } catch (com.anh.exception.ApiException ex) {
            return ResponseEntity.status(ex.getStatus()).body(ex.getMessage());
        } catch (Exception e) {
            log.warn("Không thể tạo đơn hàng: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage() != null ? e.getMessage() : "Không thể tạo đơn hàng.");
        }
    }

    @PutMapping("/order/{orderId}/complete-payment")
    public ResponseEntity<?> completePayment(@PathVariable Long orderId,
                                             @RequestHeader("Authorization") String jwt) {
        try {
            User user = userService.findUserByJwtToken(jwt);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Phiên đăng nhập không hợp lệ."));
            }

            Order order = orderService.findOrderById(orderId);
            if (order.getCustomer() == null || !order.getCustomer().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Bạn không có quyền xác nhận thanh toán cho đơn hàng này."));
            }

            if (!"STRIPE".equalsIgnoreCase(order.getPaymentMethod())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Chỉ đơn hàng thanh toán Stripe mới được xác nhận tại endpoint này."));
            }

            // Idempotent: nếu đơn đã PAID trước đó thì trả về thành công mà không cập nhật lặp lại
            if ("PAID".equalsIgnoreCase(order.getOrderStatus())) {
                return ResponseEntity.ok(order);
            }

            if (!"PENDING".equalsIgnoreCase(order.getOrderStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Đơn hàng không ở trạng thái PENDING để hoàn tất thanh toán."));
            }

            if (!paymentService.verifyStripeSessionPaid(order)) {
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                        .body(Map.of("message", "Giao dịch chưa được xác nhận đã thanh toán trên Stripe."));
            }

            Order updatedOrder = orderService.updateOrder(orderId, "PAID");
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            log.error("Lỗi hoàn tất thanh toán đơn hàng #{}", orderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Đã xảy ra lỗi hệ thống khi xác nhận thanh toán."));
        }
    }

    @GetMapping("/order/user")
    public ResponseEntity<?> getUsersOrder(
            @RequestHeader("Authorization") String jwt) {
        try {
            User user = userService.findUserByJwtToken(jwt);
            List<Order> orders = orderService.getUsersOrder(user.getId());
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Lỗi lấy danh sách đơn hàng của người dùng", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Không thể tải danh sách đơn hàng.");
        }
    }

    @PostMapping("/order/{orderId}/payment-link")
    public ResponseEntity<?> createPaymentLink(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String jwt) {
        try {
            User user = userService.findUserByJwtToken(jwt);
            Order order = orderService.findOrderById(orderId);

            if (order.getCustomer() == null) {
                return new ResponseEntity<>("Order customer is null", HttpStatus.BAD_REQUEST);
            }
            if (!order.getCustomer().getId().equals(user.getId())) {
                return new ResponseEntity<>("You do not have permission to access this order.", HttpStatus.FORBIDDEN);
            }

            // Nếu totalAmount bị null nhưng totalPrice có giá trị, đồng bộ lại để tránh crash Stripe
            if (order.getTotalAmount() == null && order.getTotalPrice() != null) {
                order.setTotalAmount(order.getTotalPrice());
            }

            PaymentResponse res = paymentService.createPaymentLink(order);
            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Lỗi tạo liên kết thanh toán cho đơn hàng #{}", orderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Không thể khởi tạo phiên thanh toán.");
        }
    }

    @DeleteMapping("/order/{orderId}")
    public ResponseEntity<?> cancelOrder(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String jwt) {
        try {
            User user = userService.findUserByJwtToken(jwt);
            Order order = orderService.findOrderById(orderId);
            if (order.getCustomer() == null || !order.getCustomer().getId().equals(user.getId())) {
                return new ResponseEntity<>("You do not have permission to cancel this order.", HttpStatus.FORBIDDEN);
            }
            orderService.cancelOrder(orderId);
            return new ResponseEntity<>("Đã hủy đơn hàng thành công", HttpStatus.OK);
        } catch (Exception e) {
            log.warn("Không thể hủy đơn hàng #{}: {}", orderId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage() != null ? e.getMessage() : "Không thể hủy đơn hàng.");
        }
    }
}