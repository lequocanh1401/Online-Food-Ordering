package com.anh.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bộ điều tuyến model Gemini dùng chung cho Copilot, RAG Chatbot và Kiểm duyệt Tầng 2.
 * Hỗ trợ cooldown khi gặp 429/503, tự động hạ sang model dự phòng khi được phép,
 * và tự bỏ thinkingConfig nếu model dự phòng không hỗ trợ (HTTP 400).
 */
@Component
public class GeminiModelRouter {

    private static final Logger log = LoggerFactory.getLogger(GeminiModelRouter.class);
    private static final Pattern RETRY_DELAY_PATTERN = Pattern.compile("\"retryDelay\"\\s*:\\s*\"(\\d+)s\"");

    @Value("${gemini.model.primary:gemini-2.5-flash}")
    private String primaryModel = "gemini-2.5-flash";

    @Value("${gemini.model.fallback:gemini-3.5-flash-lite}")
    private String fallbackModel = "gemini-3.5-flash-lite";

    private final AtomicLong primaryCooldownUntilMs = new AtomicLong(0L);
    private final Map<String, Boolean> thinkingSupportedCache = new ConcurrentHashMap<>();

    public GeminiModelRouter() {
    }

    public GeminiModelRouter(String primaryModel, String fallbackModel) {
        this.primaryModel = primaryModel;
        this.fallbackModel = fallbackModel;
    }

    public static class GeminiCallResult {
        public final int statusCode;
        public final String rawText;
        public final String modelUsed;
        public final String errorBody;
        public final boolean rateLimited;
        public final boolean dailyQuotaExhausted;

        public GeminiCallResult(int statusCode, String rawText, String modelUsed, String errorBody,
                boolean rateLimited, boolean dailyQuotaExhausted) {
            this.statusCode = statusCode;
            this.rawText = rawText;
            this.modelUsed = modelUsed;
            this.errorBody = errorBody;
            this.rateLimited = rateLimited;
            this.dailyQuotaExhausted = dailyQuotaExhausted;
        }

        public boolean isSuccess() {
            return statusCode == 200 && rawText != null;
        }
    }

    public String getPrimaryModel() {
        return primaryModel;
    }

    public String getFallbackModel() {
        return fallbackModel;
    }

    /**
     * Hàm thuần xác định model sẽ gọi tại thời điểm hiện tại.
     */
    public String selectModel(boolean allowFallback, long nowMs) {
        if (allowFallback && hasDistinctFallback() && nowMs < primaryCooldownUntilMs.get()) {
            return fallbackModel;
        }
        return primaryModel;
    }

    public boolean isPrimaryInCooldown(long nowMs) {
        return nowMs < primaryCooldownUntilMs.get();
    }

    public void recordRateLimit(String model, long retryAfterSeconds, long nowMs) {
        if (model != null && model.equals(primaryModel)) {
            long delaySec = Math.max(10L, retryAfterSeconds > 0 ? retryAfterSeconds : 60L);
            primaryCooldownUntilMs.set(nowMs + (delaySec * 1000L));
        }
    }

    public void clearCooldown() {
        primaryCooldownUntilMs.set(0L);
    }

    public boolean isThinkingSupported(String model) {
        return thinkingSupportedCache.getOrDefault(model, Boolean.TRUE);
    }

    public void markThinkingUnsupported(String model) {
        if (model != null) {
            thinkingSupportedCache.put(model, Boolean.FALSE);
        }
    }

    private boolean hasDistinctFallback() {
        return fallbackModel != null && !fallbackModel.trim().isEmpty() && !fallbackModel.equals(primaryModel);
    }

    public long parseRetryAfterSeconds(HttpResponse<?> response, String body) {
        if (response != null) {
            Optional<String> header = response.headers().firstValue("Retry-After");
            if (header.isPresent()) {
                try {
                    return Long.parseLong(header.get().trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (body != null) {
            Matcher m = RETRY_DELAY_PATTERN.matcher(body);
            if (m.find()) {
                try {
                    return Long.parseLong(m.group(1));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 60L;
    }

    public boolean isDailyQuotaExhausted(int statusCode, String body) {
        if (statusCode != 429 || body == null) {
            return false;
        }
        String lower = body.toLowerCase();
        return lower.contains("exceeded your current quota")
                || lower.contains("generate_content_free_tier_requests");
    }

    public String toEngineSource(String modelUsed) {
        if (modelUsed == null || modelUsed.equals(primaryModel)) {
            return "GEMINI_2_5_FLASH";
        }
        return "GEMINI_FALLBACK_LITE";
    }

    public GeminiCallResult invokeGenerateContent(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            String apiKey,
            String promptText,
            Map<String, Object> baseGenerationConfig,
            Duration timeout,
            boolean allowFallback) {
        if (apiKey == null || apiKey.trim().isEmpty() || "none".equalsIgnoreCase(apiKey.trim())) {
            return new GeminiCallResult(0, null, primaryModel, "API key not configured", false, false);
        }

        long nowMs = System.currentTimeMillis();
        String chosenModel = selectModel(allowFallback, nowMs);
        GeminiCallResult first = executeSingleModelCall(
                httpClient, objectMapper, apiKey, chosenModel, promptText, baseGenerationConfig, timeout);

        if (first.isSuccess()) {
            return first;
        }

        // Chỉ chuyển sang fallback khi primary gặp 429 hoặc 503 (không chuyển với 400/401/403/404)
        boolean canSwitchToFallback = allowFallback
                && hasDistinctFallback()
                && chosenModel.equals(primaryModel)
                && (first.statusCode == 429 || first.statusCode == 503);

        if (canSwitchToFallback) {
            long retryAfterSec = first.rateLimited ? 60L : 30L;
            recordRateLimit(primaryModel, retryAfterSec, System.currentTimeMillis());
            log.warn("[GeminiModelRouter] Model chính {} gặp HTTP {} -> kích hoạt cooldown {}s và chuyển sang {}",
                    primaryModel, first.statusCode, retryAfterSec, fallbackModel);
            return executeSingleModelCall(
                    httpClient, objectMapper, apiKey, fallbackModel, promptText, baseGenerationConfig, timeout);
        }

        return first;
    }

    private GeminiCallResult executeSingleModelCall(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            String apiKey,
            String model,
            String promptText,
            Map<String, Object> baseGenerationConfig,
            Duration timeout) {
        boolean includeThinking = isThinkingSupported(model);
        GeminiCallResult res = sendOnce(
                httpClient, objectMapper, apiKey, model, promptText, baseGenerationConfig, timeout, includeThinking);

        // Nếu model không hỗ trợ thinkingConfig (HTTP 400), lưu vào cache và thử bỏ thinkingConfig đúng 1 lần
        if (res.statusCode == 400 && includeThinking) {
            markThinkingUnsupported(model);
            log.info("[GeminiModelRouter] Model {} trả HTTP 400 với thinkingConfig -> thử lại 1 lần không có thinkingConfig", model);
            return sendOnce(
                    httpClient, objectMapper, apiKey, model, promptText, baseGenerationConfig, timeout, false);
        }
        return res;
    }

    private GeminiCallResult sendOnce(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            String apiKey,
            String model,
            String promptText,
            Map<String, Object> baseGenerationConfig,
            Duration timeout,
            boolean includeThinking) {
        try {
            Map<String, Object> genConfig = new LinkedHashMap<>(baseGenerationConfig);
            if (includeThinking) {
                genConfig.putIfAbsent("thinkingConfig", Map.of("thinkingBudget", 0));
            } else {
                genConfig.remove("thinkingConfig");
            }
            Map<String, Object> reqMap = Map.of(
                    "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", promptText)))),
                    "generationConfig", genConfig);

            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(reqMap)))
                    .timeout(timeout)
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            String body = response.body() != null ? response.body() : "";

            if (code == 200) {
                JsonNode root = objectMapper.readTree(body);
                JsonNode candidates = root.path("candidates");
                if (candidates.isArray() && candidates.size() > 0) {
                    JsonNode parts = candidates.get(0).path("content").path("parts");
                    StringBuilder sb = new StringBuilder();
                    if (parts.isArray()) {
                        for (JsonNode part : parts) {
                            if (!part.path("thought").asBoolean(false)) {
                                sb.append(part.path("text").asText(""));
                            }
                        }
                    }
                    return new GeminiCallResult(200, sb.toString(), model, null, false, false);
                }
                return new GeminiCallResult(200, "", model, null, false, false);
            }

            boolean rateLimited = (code == 429 || code == 503);
            boolean dailyExhausted = isDailyQuotaExhausted(code, body);
            if (code == 429) {
                long retrySec = parseRetryAfterSeconds(response, body);
                recordRateLimit(model, retrySec, System.currentTimeMillis());
            }
            return new GeminiCallResult(code, null, model, body, rateLimited, dailyExhausted);
        } catch (Exception e) {
            log.warn("[GeminiModelRouter] Lỗi gọi model {}: {}", model, e.getMessage());
            return new GeminiCallResult(0, null, model, e.getMessage(), false, false);
        }
    }
}
