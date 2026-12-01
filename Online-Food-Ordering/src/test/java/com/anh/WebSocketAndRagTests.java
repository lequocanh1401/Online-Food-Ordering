package com.anh.config;

import com.anh.model.Food;
import com.anh.model.Restaurant;
import com.anh.model.User;
import com.anh.repository.RestaurantRepository;
import com.anh.response.ChatRagResponse;
import com.anh.service.CustomerChatServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WebSocketAndRagTests {

    @Test
    void webSocketHandshake_rejectsMissingOrInvalidJwtAndAcceptsValidJwt() {
        WebSocketJwtHandshakeInterceptor interceptor = new WebSocketJwtHandshakeInterceptor();
        JwtProvider jwtProvider = new JwtProvider();

        // 1. Không có token -> chặn 401
        MockHttpServletRequest reqNoTok = new MockHttpServletRequest();
        MockHttpServletResponse resNoTok = new MockHttpServletResponse();
        assertFalse(interceptor.beforeHandshake(
                new ServletServerHttpRequest(reqNoTok),
                new ServletServerHttpResponse(resNoTok),
                null, new HashMap<>()
        ));
        assertEquals(401, resNoTok.getStatus());

        // 2. Token giả -> chặn 401
        MockHttpServletRequest reqBad = new MockHttpServletRequest();
        reqBad.setParameter("token", "invalid.jwt.token");
        MockHttpServletResponse resBad = new MockHttpServletResponse();
        assertFalse(interceptor.beforeHandshake(
                new ServletServerHttpRequest(reqBad),
                new ServletServerHttpResponse(resBad),
                null, new HashMap<>()
        ));
        assertEquals(401, resBad.getStatus());

        // 3. Token hợp lệ -> cho phép và gắn wsEmail
        var auth = new UsernamePasswordAuthenticationToken("owner@rest.com", null, List.of(new SimpleGrantedAuthority("ROLE_RESTAURANT_OWNER")));
        String validToken = jwtProvider.generateToken(auth);
        MockHttpServletRequest reqOk = new MockHttpServletRequest();
        reqOk.setParameter("token", validToken);
        MockHttpServletResponse resOk = new MockHttpServletResponse();
        Map<String, Object> attrs = new HashMap<>();
        assertTrue(interceptor.beforeHandshake(
                new ServletServerHttpRequest(reqOk),
                new ServletServerHttpResponse(resOk),
                null, attrs
        ));
        assertEquals("owner@rest.com", attrs.get(WebSocketJwtHandshakeInterceptor.ATTR_WS_EMAIL));
    }

    @Test
    void webSocketHandler_enforcesRestaurantOwnershipAndCleansUpSessions() throws Exception {
        RestaurantRepository restRepo = mock(RestaurantRepository.class);
        User owner = new User(); owner.setEmail("owner@rest.com");
        Restaurant rest = new Restaurant(); rest.setId(5L); rest.setOwner(owner);
        when(restRepo.findById(5L)).thenReturn(Optional.of(rest));

        OrderWebSocketHandler handler = new OrderWebSocketHandler();
        handler.setRestaurantRepository(restRepo);

        // Session 1: Kẻ lạ (không phải chủ quán 5)
        WebSocketSession intruder = mock(WebSocketSession.class);
        when(intruder.getId()).thenReturn("s-intruder");
        when(intruder.isOpen()).thenReturn(true);
        when(intruder.getAttributes()).thenReturn(Map.of(
                WebSocketJwtHandshakeInterceptor.ATTR_WS_EMAIL, "other@rest.com",
                WebSocketJwtHandshakeInterceptor.ATTR_WS_AUTHORITIES, "ROLE_RESTAURANT_OWNER"
        ));
        handler.afterConnectionEstablished(intruder);
        handler.handleTextMessage(intruder, new TextMessage("{\"type\":\"SUBSCRIBE_RESTAURANT\",\"restaurantId\":5}"));
        verify(intruder).close(CloseStatus.POLICY_VIOLATION);
        assertEquals(0, handler.getActiveRestaurantSessionCount(5L));

        // Session 2: Chủ quán hợp lệ -> đăng ký thành công -> transport error dọn sạch session
        WebSocketSession ownerSess = mock(WebSocketSession.class);
        when(ownerSess.getId()).thenReturn("s-owner");
        when(ownerSess.isOpen()).thenReturn(true);
        when(ownerSess.getAttributes()).thenReturn(Map.of(
                WebSocketJwtHandshakeInterceptor.ATTR_WS_EMAIL, "owner@rest.com",
                WebSocketJwtHandshakeInterceptor.ATTR_WS_AUTHORITIES, "ROLE_RESTAURANT_OWNER"
        ));
        handler.afterConnectionEstablished(ownerSess);
        handler.handleTextMessage(ownerSess, new TextMessage("{\"type\":\"SUBSCRIBE_RESTAURANT\",\"restaurantId\":5}"));
        assertEquals(1, handler.getActiveRestaurantSessionCount(5L));

        handler.handleTransportError(ownerSess, new RuntimeException("Network reset"));
        assertEquals(0, handler.getActiveRestaurantSessionCount(5L));
    }

    @Test
    void ragService_strictDishGroundingAndAccentStrippedTokenizer() {
        CustomerChatServiceTestHelper helper = new CustomerChatServiceTestHelper();
        Food validFood = new Food(); validFood.setId(302L); validFood.setName("Phở Bò Tái");
        Map<Long, Food> topK = Map.of(302L, validFood);

        // 1. dishId nằm trong Top-K -> chấp nhận
        ChatRagResponse ok = helper.parse("{\"reply\":\"Mời bạn thử Phở Bò Tái\",\"dishId\":302}", topK);
        assertNotNull(ok.getDish());
        assertEquals(302L, ok.getDish().getId());

        // 2. dishId bịa (999) không nằm trong Top-K -> ép về null
        ChatRagResponse hallucinated = helper.parse("{\"reply\":\"Thử món lạ\",\"dishId\":999}", topK);
        assertNull(hallucinated.getDish());

        // 3. Tokenizer sinh cả bản có dấu và không dấu ("com suon" khớp "Cơm Sườn")
        List<String> tokens = helper.tokenize("Cơm Sườn Nướng");
        assertTrue(tokens.contains("cơm"));
        assertTrue(tokens.contains("com"));
        assertTrue(tokens.contains("sườn"));
        assertTrue(tokens.contains("suon"));
    }

    private static class CustomerChatServiceTestHelper extends CustomerChatServiceImpl {
        ChatRagResponse parse(String raw, Map<Long, Food> topK) {
            return super.parseAndGroundGenerationOutput(raw, topK);
        }
    }
}
