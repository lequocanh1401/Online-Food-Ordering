package com.anh.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.crypto.SecretKey;
import java.util.Map;

@Component
public class WebSocketJwtHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketJwtHandshakeInterceptor.class);

    public static final String ATTR_WS_EMAIL = "wsEmail";
    public static final String ATTR_WS_AUTHORITIES = "wsAuthorities";

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = extractToken(request);
        if (token == null || token.isEmpty() || "null".equals(token) || "undefined".equals(token)) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        try {
            SecretKey key = Keys.hmacShaKeyFor(JwtConstant.getSecretKey().getBytes());
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
            String email = claims.get("email") != null ? String.valueOf(claims.get("email")) : null;
            String authorities = claims.get("authorities") != null ? String.valueOf(claims.get("authorities")) : "";
            if (email == null || email.trim().isEmpty()) {
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }
            attributes.put(ATTR_WS_EMAIL, email.trim());
            attributes.put(ATTR_WS_AUTHORITIES, authorities);
            return true;
        } catch (Exception e) {
            log.warn("Từ chối WebSocket handshake do JWT không hợp lệ: {}", e.getMessage());
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }

    private String extractToken(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst(JwtConstant.JWT_HEADER);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        if (request instanceof ServletServerHttpRequest servletRequest) {
            String queryToken = servletRequest.getServletRequest().getParameter("token");
            if (queryToken != null && !queryToken.trim().isEmpty()) {
                String t = queryToken.trim();
                return t.startsWith("Bearer ") ? t.substring(7).trim() : t;
            }
        }
        return null;
    }
}
