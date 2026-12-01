package com.anh;

import com.anh.config.AppConfig;
import com.anh.config.JwtProvider;
import com.anh.controller.AuthController;
import com.anh.controller.OrderController;
import com.anh.controller.StripeWebhookController;
import com.anh.exception.GlobalExceptionHandler;
import com.anh.model.Cart;
import com.anh.model.Order;
import com.anh.model.USER_ROLE;
import com.anh.model.User;
import com.anh.repository.CartRepository;
import com.anh.repository.UserRepository;
import com.anh.service.CustomUserDetailsService;
import com.anh.service.OrderService;
import com.anh.service.PaymentService;
import com.anh.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {OrderController.class, StripeWebhookController.class, AuthController.class})
@Import({AppConfig.class, GlobalExceptionHandler.class, JwtProvider.class})
class CoreSecurityAndPaymentTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProvider jwtProvider;

    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private PasswordEncoder passwordEncoder;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;
    @MockitoBean
    private CartRepository cartRepository;

    private String makeJwt(String email, String role) {
        var auth = new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority(role)));
        return "Bearer " + jwtProvider.generateToken(auth);
    }

    @Test
    void completePayment_unauthenticated_isRejected() throws Exception {
        mockMvc.perform(put("/api/order/1/complete-payment"))
                .andExpect(status().isForbidden());
    }

    @Test
    void completePayment_wrongOwner_returns403() throws Exception {
        User owner = new User(); owner.setId(10L); owner.setEmail("owner@test.com");
        User attacker = new User(); attacker.setId(99L); attacker.setEmail("attacker@test.com");
        Order order = new Order(); order.setId(1L); order.setCustomer(owner); order.setPaymentMethod("STRIPE"); order.setOrderStatus("PENDING");

        when(userService.findUserByJwtToken(anyString())).thenReturn(attacker);
        when(orderService.findOrderById(1L)).thenReturn(order);

        mockMvc.perform(put("/api/order/1/complete-payment")
                        .header("Authorization", makeJwt("attacker@test.com", "ROLE_CUSTOMER")))
                .andExpect(status().isForbidden());
        verify(orderService, never()).updateOrder(anyLong(), anyString());
    }

    @Test
    void completePayment_codOrder_returns400() throws Exception {
        User user = new User(); user.setId(10L); user.setEmail("c@test.com");
        Order order = new Order(); order.setId(1L); order.setCustomer(user); order.setPaymentMethod("COD"); order.setOrderStatus("PENDING");

        when(userService.findUserByJwtToken(anyString())).thenReturn(user);
        when(orderService.findOrderById(1L)).thenReturn(order);

        mockMvc.perform(put("/api/order/1/complete-payment")
                        .header("Authorization", makeJwt("c@test.com", "ROLE_CUSTOMER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void completePayment_unpaidStripeSession_returns402() throws Exception {
        User user = new User(); user.setId(10L); user.setEmail("c@test.com");
        Order order = new Order(); order.setId(1L); order.setCustomer(user); order.setPaymentMethod("STRIPE"); order.setOrderStatus("PENDING");

        when(userService.findUserByJwtToken(anyString())).thenReturn(user);
        when(orderService.findOrderById(1L)).thenReturn(order);
        when(paymentService.verifyStripeSessionPaid(order)).thenReturn(false);

        mockMvc.perform(put("/api/order/1/complete-payment")
                        .header("Authorization", makeJwt("c@test.com", "ROLE_CUSTOMER")))
                .andExpect(status().isPaymentRequired());
        verify(orderService, never()).updateOrder(anyLong(), anyString());
    }

    @Test
    void completePayment_paidStripe_updatesAndIsIdempotent() throws Exception {
        User user = new User(); user.setId(10L); user.setEmail("c@test.com");
        Order pending = new Order(); pending.setId(1L); pending.setCustomer(user); pending.setPaymentMethod("STRIPE"); pending.setOrderStatus("PENDING");
        Order paid = new Order(); paid.setId(1L); paid.setCustomer(user); paid.setPaymentMethod("STRIPE"); paid.setOrderStatus("PAID");

        when(userService.findUserByJwtToken(anyString())).thenReturn(user);
        when(orderService.findOrderById(1L)).thenReturn(pending).thenReturn(paid);
        when(paymentService.verifyStripeSessionPaid(pending)).thenReturn(true);
        when(orderService.updateOrder(1L, "PAID")).thenReturn(paid);

        String jwt = makeJwt("c@test.com", "ROLE_CUSTOMER");
        mockMvc.perform(put("/api/order/1/complete-payment").header("Authorization", jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("PAID"));

        // Gọi lần 2 (idempotent): không gọi updateOrder nữa
        mockMvc.perform(put("/api/order/1/complete-payment").header("Authorization", jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("PAID"));
        verify(orderService, times(1)).updateOrder(1L, "PAID");
    }

    @Test
    void completePayment_internalException_doesNotLeakExceptionMessage() throws Exception {
        when(userService.findUserByJwtToken(anyString())).thenThrow(new RuntimeException("SECRET_SQL_STACK_DETAIL"));

        mockMvc.perform(put("/api/order/1/complete-payment")
                        .header("Authorization", makeJwt("c@test.com", "ROLE_CUSTOMER")))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("SECRET_SQL_STACK_DETAIL"))));
    }

    @Test
    void stripeWebhook_invalidSignature_returns400() throws Exception {
        when(paymentService.constructWebhookEvent(anyString(), isNull()))
                .thenThrow(new IllegalArgumentException("Missing Stripe-Signature header"));

        mockMvc.perform(post("/api/stripe/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"evt_1\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void signup_validationAndRoleWhitelistAndConflict_enforced() throws Exception {
        // 1. Sai định dạng email & mật khẩu ngắn -> 400
        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Anh\",\"email\":\"bad-email\",\"password\":\"123\",\"role\":\"ROLE_CUSTOMER\"}"))
                .andExpect(status().isBadRequest());

        // 2. Cố đăng ký ROLE_ADMIN -> 403
        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Hacker\",\"email\":\"h@test.com\",\"password\":\"123456\",\"role\":\"ROLE_ADMIN\"}"))
                .andExpect(status().isForbidden());

        // 3. Email trùng -> 409 Conflict
        when(userRepository.findByEmail("dup@test.com")).thenReturn(new User());
        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Dup\",\"email\":\"dup@test.com\",\"password\":\"123456\",\"role\":\"ROLE_CUSTOMER\"}"))
                .andExpect(status().isConflict());

        // 4. Đăng ký hợp lệ ROLE_RESTAURANT_OWNER -> 201 Created
        User saved = new User(); saved.setId(5L); saved.setEmail("owner@test.com"); saved.setRole(USER_ROLE.ROLE_RESTAURANT_OWNER);
        UserDetails ud = new org.springframework.security.core.userdetails.User("owner@test.com", "enc", List.of(new SimpleGrantedAuthority("ROLE_RESTAURANT_OWNER")));
        when(userRepository.findByEmail("owner@test.com")).thenReturn(null);
        when(passwordEncoder.encode("123456")).thenReturn("enc");
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(cartRepository.save(any(Cart.class))).thenReturn(new Cart());
        when(customUserDetailsService.loadUserByUsername("owner@test.com")).thenReturn(ud);

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Owner\",\"email\":\"owner@test.com\",\"password\":\"123456\",\"role\":\"ROLE_RESTAURANT_OWNER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_RESTAURANT_OWNER"));
    }
}
