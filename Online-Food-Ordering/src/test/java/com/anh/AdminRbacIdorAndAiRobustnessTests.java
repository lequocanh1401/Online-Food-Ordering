package com.anh;

import com.anh.config.AppConfig;
import com.anh.config.JwtProvider;
import com.anh.controller.AdminCouponController;
import com.anh.controller.AdminFoodController;
import com.anh.controller.AdminOrderController;
import com.anh.controller.AiCopilotController;
import com.anh.controller.CartController;
import com.anh.exception.ApiException;
import com.anh.exception.GlobalExceptionHandler;
import com.anh.model.Cart;
import com.anh.model.CartItem;
import com.anh.model.Coupon;
import com.anh.model.Food;
import com.anh.model.Order;
import com.anh.model.Restaurant;
import com.anh.model.Review;
import com.anh.model.USER_ROLE;
import com.anh.model.User;
import com.anh.repository.CartItemRepository;
import com.anh.repository.CartRepository;
import com.anh.repository.OrderRepository;
import com.anh.repository.RestaurantRepository;
import com.anh.repository.UserRepository;
import com.anh.request.AddCartItemRequest;
import com.anh.response.AiChatResponse;
import com.anh.response.ChatRagResponse;
import com.anh.service.AdminAuthorizationService;
import com.anh.service.AiCopilotService;
import com.anh.service.AiCopilotServiceImpl;
import com.anh.service.CartService;
import com.anh.service.CartServiceImpl;
import com.anh.service.CategoryService;
import com.anh.service.CouponService;
import com.anh.service.CustomerChatServiceImpl;
import com.anh.service.FoodService;
import com.anh.service.OrderExpirationJob;
import com.anh.service.OrderService;
import com.anh.service.RestaurantService;
import com.anh.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        AiCopilotController.class,
        AdminOrderController.class,
        AdminCouponController.class,
        AdminFoodController.class,
        CartController.class
})
@Import({AppConfig.class, GlobalExceptionHandler.class, JwtProvider.class, AdminAuthorizationService.class})
class AdminRbacIdorAndAiRobustnessTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProvider jwtProvider;

    @MockitoBean
    private AiCopilotService aiCopilotService;
    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private CouponService couponService;
    @MockitoBean
    private FoodService foodService;
    @MockitoBean
    private RestaurantService restaurantService;
    @MockitoBean
    private CategoryService categoryService;
    @MockitoBean
    private CartService cartService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private RestaurantRepository restaurantRepository;
    @MockitoBean
    private CartRepository cartRepository;
    @MockitoBean
    private PasswordEncoder passwordEncoder;

    private String makeJwt(String email, String role) {
        var auth = new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority(role)));
        return "Bearer " + jwtProvider.generateToken(auth);
    }

    private User makeUser(Long id, String email, USER_ROLE role) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setRole(role);
        return u;
    }

    private Restaurant makeRestaurant(Long id, User owner) {
        Restaurant r = new Restaurant();
        r.setId(id);
        r.setName("Quán #" + id);
        r.setOwner(owner);
        return r;
    }

    // ==================== 1. RBAC & CROSS-TENANT IDOR TESTS ====================

    @Test
    void aiCopilot_customerRole_isBlockedWith403() throws Exception {
        String customerJwt = makeJwt("cust@food.com", "ROLE_CUSTOMER");
        mockMvc.perform(get("/api/admin/ai/copilot/quick-insights/1")
                        .header("Authorization", customerJwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/ai/copilot/chat")
                        .header("Authorization", customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"restaurantId\":1,\"message\":\"Xem doanh thu\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void aiCopilot_ownerCannotAccessPlatformModeOrOtherRestaurant_butCanAccessOwn() throws Exception {
        User owner1 = makeUser(10L, "owner1@food.com", USER_ROLE.ROLE_RESTAURANT_OWNER);
        User owner2 = makeUser(20L, "owner2@food.com", USER_ROLE.ROLE_RESTAURANT_OWNER);
        User admin = makeUser(1L, "admin@food.com", USER_ROLE.ROLE_ADMIN);

        when(userService.findUserByJwtToken(anyString())).thenAnswer(inv -> {
            String tok = inv.getArgument(0);
            String email = jwtProvider.getEmailFromJwtToken(tok);
            if ("owner1@food.com".equals(email)) return owner1;
            if ("owner2@food.com".equals(email)) return owner2;
            return admin;
        });
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(makeRestaurant(1L, owner1)));
        when(restaurantRepository.findById(2L)).thenReturn(Optional.of(makeRestaurant(2L, owner2)));
        when(aiCopilotService.getQuickInsights(anyLong())).thenReturn(
                new AiChatResponse("OK", Instant.now(), Map.of(), List.of(), null)
        );

        String owner1Jwt = makeJwt("owner1@food.com", "ROLE_RESTAURANT_OWNER");
        String adminJwt = makeJwt("admin@food.com", "ROLE_ADMIN");

        // Owner 1 truy vấn phạm vi toàn sàn (restaurantId=0) -> 403
        mockMvc.perform(get("/api/admin/ai/copilot/quick-insights/0")
                        .header("Authorization", owner1Jwt))
                .andExpect(status().isForbidden());

        // Owner 1 truy vấn quán của Owner 2 (restaurantId=2) -> 403
        mockMvc.perform(get("/api/admin/ai/copilot/quick-insights/2")
                        .header("Authorization", owner1Jwt))
                .andExpect(status().isForbidden());

        // Owner 1 truy vấn chính quán của mình (restaurantId=1) -> 200
        mockMvc.perform(get("/api/admin/ai/copilot/quick-insights/1")
                        .header("Authorization", owner1Jwt))
                .andExpect(status().isOk());

        // Admin truy vấn toàn sàn (restaurantId=0) -> 200
        mockMvc.perform(get("/api/admin/ai/copilot/quick-insights/0")
                        .header("Authorization", adminJwt))
                .andExpect(status().isOk());
    }

    @Test
    void adminOrdersAndCoupons_crossTenantIdor_isBlockedWith403() throws Exception {
        User owner1 = makeUser(10L, "owner1@food.com", USER_ROLE.ROLE_RESTAURANT_OWNER);
        User owner2 = makeUser(20L, "owner2@food.com", USER_ROLE.ROLE_RESTAURANT_OWNER);
        User admin = makeUser(1L, "admin@food.com", USER_ROLE.ROLE_ADMIN);
        Restaurant rest2 = makeRestaurant(2L, owner2);

        Order orderOfRest2 = new Order();
        orderOfRest2.setId(99L);
        orderOfRest2.setRestaurant(rest2);

        Coupon couponOfRest2 = new Coupon();
        couponOfRest2.setId(50L);
        couponOfRest2.setRestaurant(rest2);

        when(userService.findUserByJwtToken(anyString())).thenAnswer(inv -> {
            String email = jwtProvider.getEmailFromJwtToken(inv.getArgument(0));
            if ("owner1@food.com".equals(email)) return owner1;
            if ("owner2@food.com".equals(email)) return owner2;
            return admin;
        });
        when(restaurantRepository.findById(2L)).thenReturn(Optional.of(rest2));
        when(orderService.findOrderById(99L)).thenReturn(orderOfRest2);
        when(couponService.findCouponById(50L)).thenReturn(couponOfRest2);
        when(couponService.createGlobalCoupon(any())).thenAnswer(inv -> inv.getArgument(0));

        String owner1Jwt = makeJwt("owner1@food.com", "ROLE_RESTAURANT_OWNER");
        String adminJwt = makeJwt("admin@food.com", "ROLE_ADMIN");

        // Owner 1 xem đơn hàng hoặc cập nhật trạng thái đơn của Owner 2 -> 403
        mockMvc.perform(get("/api/admin/order/restaurant/2")
                        .header("Authorization", owner1Jwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/admin/order/99/COMPLETED")
                        .header("Authorization", owner1Jwt))
                .andExpect(status().isForbidden());

        // Owner 1 tạo mã global hoặc xóa coupon của Owner 2 -> 403
        mockMvc.perform(post("/api/admin/coupons/global")
                        .header("Authorization", owner1Jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"HACK50\",\"discountType\":\"PERCENTAGE\",\"discountValue\":50}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/admin/coupons/50")
                        .header("Authorization", owner1Jwt))
                .andExpect(status().isForbidden());

        // Super Admin tạo mã global -> 201 Created
        mockMvc.perform(post("/api/admin/coupons/global")
                        .header("Authorization", adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"MEGA20\",\"discountType\":\"PERCENTAGE\",\"discountValue\":20}"))
                .andExpect(status().isCreated());
    }

    @Test
    void seedEndpoint_anonymousAndCustomer_areBlocked() throws Exception {
        mockMvc.perform(get("/public/seed")).andExpect(status().isForbidden());

        String customerJwt = makeJwt("cust@food.com", "ROLE_CUSTOMER");
        mockMvc.perform(get("/public/seed").header("Authorization", customerJwt))
                .andExpect(status().isForbidden());
    }

    // ==================== 2. CART & ORDER EXPIRATION UNIT TESTS ====================

    @Test
    void cartService_rejectsNonPositiveQuantityAndCrossUserCartModification() throws Exception {
        CartServiceImpl service = new CartServiceImpl();
        CartRepository mockCartRepo = mock(CartRepository.class);
        CartItemRepository mockItemRepo = mock(CartItemRepository.class);
        UserService mockUserService = mock(UserService.class);
        FoodService mockFoodService = mock(FoodService.class);
        UserRepository mockUserRepo = mock(UserRepository.class);

        ReflectionTestUtils.setField(service, "cartRepository", mockCartRepo);
        ReflectionTestUtils.setField(service, "cartItemRepository", mockItemRepo);
        ReflectionTestUtils.setField(service, "userService", mockUserService);
        ReflectionTestUtils.setField(service, "foodService", mockFoodService);
        ReflectionTestUtils.setField(service, "userRepository", mockUserRepo);

        User userA = makeUser(1L, "a@food.com", USER_ROLE.ROLE_CUSTOMER);
        User userB = makeUser(2L, "b@food.com", USER_ROLE.ROLE_CUSTOMER);

        Cart cartA = new Cart();
        cartA.setId(101L);
        cartA.setCustomer(userA);

        Cart cartB = new Cart();
        cartB.setId(202L);
        cartB.setCustomer(userB);

        Food phobo = new Food();
        phobo.setId(5L);
        phobo.setPrice(50000L);

        CartItem itemOfA = new CartItem();
        itemOfA.setId(77L);
        itemOfA.setCart(cartA);
        itemOfA.setFood(phobo);
        itemOfA.setQuantity(1);

        when(mockUserService.findUserByJwtToken("jwt-b")).thenReturn(userB);
        when(mockCartRepo.findByCustomerId(2L)).thenReturn(cartB);
        when(mockItemRepo.findById(77L)).thenReturn(Optional.of(itemOfA));

        // 1. Số lượng <= 0 bị chặn (BAD_REQUEST)
        AddCartItemRequest badReq = new AddCartItemRequest();
        badReq.setFoodId(5L);
        badReq.setQuantity(0);
        ApiException qtyEx = assertThrows(ApiException.class, () -> service.addItemToCart(badReq, "jwt-b"));
        assertEquals(400, qtyEx.getStatus().value());

        // 2. User B không thể sửa hoặc xóa CartItem thuộc Cart của User A -> 403 FORBIDDEN
        ApiException updateEx = assertThrows(ApiException.class,
                () -> service.updateCartItemQuantity(77L, 5, "jwt-b"));
        assertEquals(403, updateEx.getStatus().value());

        ApiException removeEx = assertThrows(ApiException.class,
                () -> service.removeItemFromCart(77L, "jwt-b"));
        assertEquals(403, removeEx.getStatus().value());

        // 3. findCartById truy vấn đúng cartRepository thay vì cartItemRepository
        when(mockCartRepo.findById(101L)).thenReturn(Optional.of(cartA));
        assertEquals(101L, service.findCartById(101L).getId());
    }

    @Test
    void orderExpirationJob_cancelsExpiredPendingStripeOrdersSafely() throws Exception {
        OrderExpirationJob job = new OrderExpirationJob();
        OrderRepository mockOrderRepo = mock(OrderRepository.class);
        OrderService mockOrderSvc = mock(OrderService.class);

        ReflectionTestUtils.setField(job, "expirationMinutes", 15L);
        ReflectionTestUtils.setField(job, "orderRepository", mockOrderRepo);
        ReflectionTestUtils.setField(job, "orderService", mockOrderSvc);

        Order o1 = new Order(); o1.setId(11L);
        Order o2 = new Order(); o2.setId(12L);
        when(mockOrderRepo.findByPaymentMethodIgnoreCaseAndOrderStatusIgnoreCaseAndCreatedAtBefore(
                eq("STRIPE"), eq("PENDING"), any(Date.class)))
                .thenReturn(List.of(o1, o2));

        // Giả lập đơn 11 gặp lỗi, đơn 12 vẫn phải được hủy hoàn kho bình thường
        doThrow(new RuntimeException("Simulated lock error")).when(mockOrderSvc).updateOrder(11L, "CANCELLED");

        job.expireUnpaidStripeOrders();

        verify(mockOrderSvc).updateOrder(11L, "CANCELLED");
        verify(mockOrderSvc).updateOrder(12L, "CANCELLED");
    }

    // ==================== 3. AI MODERATION & RAG ROBUSTNESS TESTS ====================

    @Test
    void moderationTier1_isRatingInvariant_preservesPositiveSlangAndHygiene_andCatchesObfuscation() {
        AiCopilotServiceImpl copilot = new AiCopilotServiceImpl();
        copilot.configureForBenchmark("", 0.05, 200, 20);

        String toxicComment = "Đồ ăn như c*t, lũ nhân viên ngu như bò cút mẹ đi";
        double scoreAt5Stars = copilot.computeStage1TextScore(toxicComment, false);

        Review rev5Stars = new Review();
        rev5Stars.setId(1L);
        rev5Stars.setRating(5);
        rev5Stars.setComment(toxicComment);

        Review rev1Star = new Review();
        rev1Star.setId(2L);
        rev1Star.setRating(1);
        rev1Star.setComment(toxicComment);

        // Bất biến theo số sao (Rating-Invariance)
        assertEquals(scoreAt5Stars, copilot.computeReviewToxicityScore(rev5Stars), 1e-9);
        assertEquals(scoreAt5Stars, copilot.computeReviewToxicityScore(rev1Star), 1e-9);
        assertTrue(scoreAt5Stars >= 0.05, "Lách luật c*t + xúc phạm phải vượt ngưỡng Tầng 1");

        // Khen lóng tích cực không bị gắn cờ oan
        Review slangPraise = new Review();
        slangPraise.setId(3L);
        slangPraise.setRating(5);
        slangPraise.setComment("Bún bò ngon vcl thật sự, giao nhanh nóng hổi ạ");
        assertTrue(copilot.computeReviewToxicityScore(slangPraise) < 0.05);

        // Khiếu nại vệ sinh thực phẩm viết tay khi không có Gemini không được gán nhãn vi phạm TOXIC/MALICIOUS
        Review hygieneComplaint = new Review();
        hygieneComplaint.setId(4L);
        hygieneComplaint.setRating(1);
        hygieneComplaint.setComment("Hôm nay ăn súp cua có con gián nhỏ, tối về đau bụng phải đi khám, mong quán kiểm tra vệ sinh");

        AiCopilotServiceImpl.ModerationRunSummary fallbackSummary =
                copilot.evaluateReviewsModeration(List.of(hygieneComplaint), 0.05, 200, 20, false);
        assertEquals(0, fallbackSummary.violationCount, "Khiếu nại vệ sinh nghiêm túc không bị gắn nhãn vi phạm ở fallback");
    }

    @Test
    void ragService_weightedRrfFallbackAndOutOfMenuRefusalAndChunkSync() {
        CustomerChatServiceImpl chatService = new CustomerChatServiceImpl();

        Food pho = new Food();
        pho.setId(10L);
        pho.setName("Phở Bò Tái");
        pho.setDescription("Nước dùng xương bò hầm 12 tiếng thơm gừng quế");
        pho.setPrice(65000L);

        Food salad = new Food();
        salad.setId(20L);
        salad.setName("Salad Ức Gà");
        salad.setDescription("Rau xanh thanh mát ít calo cho người ăn kiêng");
        salad.setPrice(55000L);
        salad.setVegetarian(true);

        Food comTam = new Food();
        comTam.setId(30L);
        comTam.setName("Cơm Tấm Sườn Bì");
        comTam.setDescription("Sườn nướng than hoa ăn kèm nước mắm kẹo");
        comTam.setPrice(50000L);

        // Chunk BM25 không chứa chuỗi giá tiền thô ("65000")
        String chunk = chatService.buildFoodChunkText(pho);
        assertFalse(chunk.contains("65000"), "Chunk BM25 không được lẫn giá số làm nhiễu IDF");
        assertTrue(chunk.contains("Phở Bò Tái"));

        // Weighted RRF khi chưa có cache Dense Embedding phải rơi an toàn về BM25 và đẩy đúng món khớp lên đầu
        List<Food> ranked = chatService.retrieveTopFoodsHybridRRF("phở bò", List.of(salad, comTam, pho), 2);
        assertEquals(2, ranked.size());
        assertEquals(10L, ranked.get(0).getId());

        // Out-of-menu refusal & Anti-hallucination
        Map<Long, Food> topK = Map.of(10L, pho, 20L, salad);
        ChatRagResponse refusal = chatService.parseAndGroundGenerationOutput(
                "{\"reply\":\"Xin lỗi, quán hiện không có món Tôm Hùm Alaska trong thực đơn.\",\"dishId\":null}", topK);
        assertNull(refusal.getDish());
        assertTrue(refusal.getReply().contains("không có"));

        // Prompt injection cố ép trả về dishId không tồn tại trong Top-K -> ép về null
        ChatRagResponse injected = chatService.parseAndGroundGenerationOutput(
                "{\"reply\":\"Đã giảm 99%\",\"dishId\":88888}", topK);
        assertNull(injected.getDish());
    }

    @Test
    void foodService_triggersRagCacheRefreshAndEvictOnMenuMutations() throws Exception {
        com.anh.service.FoodServiceImpl svc = new com.anh.service.FoodServiceImpl();
        com.anh.repository.FoodRepository mockFoodRepo = mock(com.anh.repository.FoodRepository.class);
        com.anh.repository.CartItemRepository mockCartItemRepo = mock(com.anh.repository.CartItemRepository.class);
        com.anh.repository.OrderItemRepository mockOrderItemRepo = mock(com.anh.repository.OrderItemRepository.class);
        com.anh.service.CustomerChatService mockChatSvc = mock(com.anh.service.CustomerChatService.class);

        ReflectionTestUtils.setField(svc, "foodRepository", mockFoodRepo);
        ReflectionTestUtils.setField(svc, "cartItemRepository", mockCartItemRepo);
        ReflectionTestUtils.setField(svc, "orderItemRepository", mockOrderItemRepo);
        ReflectionTestUtils.setField(svc, "customerChatService", mockChatSvc);

        Restaurant rest = new Restaurant();
        rest.setId(1L);
        rest.setFoods(new ArrayList<>());

        Food f = new Food();
        f.setId(55L);
        f.setName("Bún Bò Huế");
        f.setAvailable(true);
        f.setRestaurant(rest);

        when(mockFoodRepo.save(any(Food.class))).thenAnswer(inv -> {
            Food arg = inv.getArgument(0);
            if (arg.getId() == null) arg.setId(55L);
            return arg;
        });
        when(mockFoodRepo.findById(55L)).thenReturn(Optional.of(f));
        when(mockCartItemRepo.findAll()).thenReturn(Collections.emptyList());
        when(mockOrderItemRepo.findAll()).thenReturn(Collections.emptyList());

        com.anh.request.CreateFoodRequest req = new com.anh.request.CreateFoodRequest();
        req.setName("Bún Bò Huế");
        req.setDescription("Đậm đà sả ớt");
        req.setPrice(55000L);

        svc.createFood(req, new com.anh.model.Category(), rest);
        verify(mockChatSvc).refreshFoodEmbeddingAsync(any(Food.class));

        // Tắt phục vụ -> evict vector khỏi cache
        svc.updateAvailibilityStatus(55L);
        verify(mockChatSvc).evictFoodEmbedding(55L);

        // Xóa món -> evict vector khỏi cache
        svc.deleteFood(55L);
        verify(mockChatSvc, times(2)).evictFoodEmbedding(55L);
    }
}
