package com.anh.config;

import com.anh.dto.OrderNotificationDTO;
import com.anh.model.Restaurant;
import com.anh.repository.RestaurantRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(OrderWebSocketHandler.class);
    private static final int SEND_TIME_LIMIT_MS = 10_000;
    private static final int BUFFER_SIZE_LIMIT_BYTES = 512 * 1024;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired(required = false)
    private RestaurantRepository restaurantRepository;

    // sessionId -> thread-safe decorated session
    private final Map<String, WebSocketSession> safeSessions = new ConcurrentHashMap<>();

    // Map: restaurantId -> Set of active decorated WebSocket sessions
    private final Map<Long, Set<WebSocketSession>> restaurantSessions = new ConcurrentHashMap<>();

    // Map: sessionId -> restaurantId for fast cleanup
    private final Map<String, Long> sessionRestaurantMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT_BYTES);
        safeSessions.put(session.getId(), safe);
        log.debug("[WebSocket] Client connected: {}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        WebSocketSession safeSession = safeSessions.computeIfAbsent(
                session.getId(),
                id -> new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT_BYTES)
        );
        String payload = message.getPayload();
        try {
            JsonNode root = objectMapper.readTree(payload);
            String type = root.has("type") ? root.get("type").asText() : "";

            if ("SUBSCRIBE_RESTAURANT".equalsIgnoreCase(type) && root.has("restaurantId")) {
                Long restaurantId = root.get("restaurantId").asLong();
                if (!isAuthorizedForRestaurant(session, restaurantId)) {
                    Map<String, Object> err = Map.of(
                            "type", "ERROR",
                            "message", "Không có quyền đăng ký nhận thông báo cho nhà hàng ID=" + restaurantId
                    );
                    safeSend(safeSession, objectMapper.writeValueAsString(err));
                    session.close(CloseStatus.POLICY_VIOLATION);
                    cleanupSession(session);
                    return;
                }

                // Hủy đăng ký quán cũ nếu session chuyển quán
                Long oldRestaurantId = sessionRestaurantMap.put(session.getId(), restaurantId);
                if (oldRestaurantId != null && !oldRestaurantId.equals(restaurantId)) {
                    Set<WebSocketSession> oldSet = restaurantSessions.get(oldRestaurantId);
                    if (oldSet != null) oldSet.remove(safeSession);
                }

                restaurantSessions.computeIfAbsent(restaurantId, k -> ConcurrentHashMap.newKeySet()).add(safeSession);
                log.info("[WebSocket] Session {} subscribed to Restaurant ID: {}", session.getId(), restaurantId);

                Map<String, Object> ack = Map.of(
                        "type", "SUBSCRIBE_ACK",
                        "restaurantId", restaurantId,
                        "status", "CONNECTED",
                        "message", "Kết nối nhận thông báo đơn hàng thời gian thực thành công!"
                );
                safeSend(safeSession, objectMapper.writeValueAsString(ack));
            } else if ("PING".equalsIgnoreCase(type)) {
                safeSend(safeSession, "{\"type\":\"PONG\"}");
            }
        } catch (Exception e) {
            log.warn("[WebSocket] Error handling message from {}: {}", session.getId(), e.getMessage());
        }
    }

    private boolean isAuthorizedForRestaurant(WebSocketSession session, Long restaurantId) {
        Object emailObj = session.getAttributes().get(WebSocketJwtHandshakeInterceptor.ATTR_WS_EMAIL);
        Object authObj = session.getAttributes().get(WebSocketJwtHandshakeInterceptor.ATTR_WS_AUTHORITIES);
        if (emailObj == null) {
            return false;
        }
        String email = String.valueOf(emailObj);
        String authorities = authObj != null ? String.valueOf(authObj) : "";
        if (authorities.contains("ROLE_ADMIN")) {
            return true;
        }
        if (restaurantRepository == null || restaurantId == null) {
            return false;
        }
        Optional<Restaurant> restOpt = restaurantRepository.findById(restaurantId);
        if (restOpt.isEmpty() || restOpt.get().getOwner() == null || restOpt.get().getOwner().getEmail() == null) {
            return false;
        }
        return restOpt.get().getOwner().getEmail().equalsIgnoreCase(email);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("[WebSocket] Transport error for session {}: {}", session.getId(), exception.getMessage());
        cleanupSession(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        cleanupSession(session);
        log.debug("[WebSocket] Client disconnected: {} (Status: {})", session.getId(), status);
    }

    private void cleanupSession(WebSocketSession session) {
        if (session == null) return;
        String sessionId = session.getId();
        WebSocketSession safe = safeSessions.remove(sessionId);
        Long restaurantId = sessionRestaurantMap.remove(sessionId);
        if (restaurantId != null) {
            Set<WebSocketSession> sessions = restaurantSessions.get(restaurantId);
            if (sessions != null) {
                if (safe != null) sessions.remove(safe);
                sessions.removeIf(s -> s.getId().equals(sessionId));
                if (sessions.isEmpty()) {
                    restaurantSessions.remove(restaurantId);
                }
            }
        }
    }

    private void safeSend(WebSocketSession safeSession, String payload) {
        if (safeSession == null || !safeSession.isOpen()) return;
        try {
            safeSession.sendMessage(new TextMessage(payload));
        } catch (IOException e) {
            log.warn("[WebSocket] Failed to send message to session {}: {}", safeSession.getId(), e.getMessage());
            cleanupSession(safeSession);
        }
    }

    /**
     * Gửi thông báo đơn hàng mới tới tất cả các màn hình admin của nhà hàng tương ứng (an toàn đa luồng)
     */
    public void broadcastToRestaurant(Long restaurantId, OrderNotificationDTO notification) {
        if (restaurantId == null || notification == null) return;

        Set<WebSocketSession> sessions = restaurantSessions.get(restaurantId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        try {
            String jsonPayload = objectMapper.writeValueAsString(notification);
            for (WebSocketSession s : sessions) {
                if (s.isOpen()) {
                    safeSend(s, jsonPayload);
                } else {
                    cleanupSession(s);
                }
            }
        } catch (Exception e) {
            log.error("[WebSocket] Error serializing order notification: {}", e.getMessage());
        }
    }

    // Cho phép test kiểm tra trạng thái cleanup
    int getActiveRestaurantSessionCount(Long restaurantId) {
        Set<WebSocketSession> set = restaurantSessions.get(restaurantId);
        return set != null ? set.size() : 0;
    }

    void setRestaurantRepository(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }
}
