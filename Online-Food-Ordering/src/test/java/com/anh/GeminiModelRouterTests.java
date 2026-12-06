package com.anh;

import com.anh.service.GeminiModelRouter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Flow;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class GeminiModelRouterTests {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void selectModel_respectsCooldownAndAllowFallbackFlag() {
        GeminiModelRouter router = new GeminiModelRouter("gemini-2.5-flash", "gemini-3.5-flash-lite");
        long t0 = 1_000_000L;

        assertEquals("gemini-2.5-flash", router.selectModel(true, t0));
        assertFalse(router.isPrimaryInCooldown(t0));

        router.recordRateLimit("gemini-2.5-flash", 60L, t0);
        assertTrue(router.isPrimaryInCooldown(t0 + 10_000L));
        assertEquals("gemini-3.5-flash-lite", router.selectModel(true, t0 + 10_000L));
        assertEquals("gemini-2.5-flash", router.selectModel(false, t0 + 10_000L));

        assertFalse(router.isPrimaryInCooldown(t0 + 60_000L));
        assertEquals("gemini-2.5-flash", router.selectModel(true, t0 + 60_000L));
    }

    @Test
    void parseRetryAfterSeconds_prefersHeaderThenRetryInfoThenDefault60() {
        GeminiModelRouter router = new GeminiModelRouter("gemini-2.5-flash", "gemini-3.5-flash-lite");

        HttpResponse<String> withHeader = stubResponse(429, "{}", Map.of("Retry-After", List.of("45")));
        assertEquals(45L, router.parseRetryAfterSeconds(withHeader, "{}"));

        String retryInfoBody = "{\"error\":{\"details\":[{\"@type\":\"type.googleapis.com/google.rpc.RetryInfo\",\"retryDelay\":\"37s\"}]}}";
        assertEquals(37L, router.parseRetryAfterSeconds(null, retryInfoBody));
        assertEquals(60L, router.parseRetryAfterSeconds(null, "{}"));
    }

    @Test
    void invokeGenerateContent_switchesToFallbackOn429Or503_andStripsThinkingConfigOnce() {
        GeminiModelRouter router = new GeminiModelRouter("gemini-2.5-flash", "gemini-3.5-flash-lite");
        List<String> requestedUrls = new ArrayList<>();
        List<String> requestBodies = new ArrayList<>();

        HttpClient fakeClient = new StubHttpClient((req, body) -> {
            requestedUrls.add(req.uri().toString());
            requestBodies.add(body);
            if (req.uri().toString().contains("gemini-2.5-flash")) {
                return stubResponse(429, "{\"error\":{\"message\":\"You exceeded your current quota\"}}", Map.of());
            }
            if (body.contains("thinkingConfig")) {
                return stubResponse(400, "{\"error\":{\"message\":\"Unknown name thinkingConfig\"}}", Map.of());
            }
            return stubResponse(200,
                    "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Xin chao tu lite\"}]}}]}",
                    Map.of());
        });

        Map<String, Object> genConfig = new LinkedHashMap<>();
        genConfig.put("temperature", 0.2);
        genConfig.put("thinkingConfig", Map.of("thinkingBudget", 0));

        GeminiModelRouter.GeminiCallResult res1 = router.invokeGenerateContent(
                fakeClient, objectMapper, "test-key", "hello", genConfig, Duration.ofSeconds(5), true);

        assertTrue(res1.isSuccess());
        assertEquals("gemini-3.5-flash-lite", res1.modelUsed);
        assertEquals("GEMINI_FALLBACK_LITE", router.toEngineSource(res1.modelUsed));
        assertEquals("Xin chao tu lite", res1.rawText);
        assertFalse(router.isThinkingSupported("gemini-3.5-flash-lite"));
        assertTrue(router.isPrimaryInCooldown(System.currentTimeMillis()));
        assertEquals(3, requestedUrls.size()); // primary 429 -> fallback 400 (thinkingConfig) -> fallback 200

        // Lần gọi thứ 2 trong cooldown: đi thẳng tới fallback và không gửi thinkingConfig ngay từ đầu
        GeminiModelRouter.GeminiCallResult res2 = router.invokeGenerateContent(
                fakeClient, objectMapper, "test-key", "hello 2", genConfig, Duration.ofSeconds(5), true);
        assertTrue(res2.isSuccess());
        assertEquals(4, requestedUrls.size());
        assertFalse(requestBodies.get(3).contains("thinkingConfig"));
    }

    @Test
    void invokeGenerateContent_doesNotFallbackOn400Or401_andRespectsAllowFallbackFalse() {
        GeminiModelRouter router = new GeminiModelRouter("gemini-2.5-flash", "gemini-3.5-flash-lite");
        AtomicInteger callCount = new AtomicInteger();

        HttpClient fakeClient = new StubHttpClient((req, body) -> {
            callCount.incrementAndGet();
            return stubResponse(401, "{\"error\":{\"message\":\"API key invalid\"}}", Map.of());
        });

        GeminiModelRouter.GeminiCallResult res401 = router.invokeGenerateContent(
                fakeClient, objectMapper, "bad-key", "hello", Map.of("temperature", 0.0), Duration.ofSeconds(5), true);

        assertFalse(res401.isSuccess());
        assertEquals(401, res401.statusCode);
        assertEquals(1, callCount.get());
        assertFalse(router.isPrimaryInCooldown(System.currentTimeMillis()));

        // Benchmark mode (allowFallback=false): 429 không được chuyển sang fallback
        HttpClient client429 = new StubHttpClient((req, body) ->
                stubResponse(429, "{\"error\":{\"message\":\"rate limited\"}}", Map.of()));
        GeminiModelRouter.GeminiCallResult res429 = router.invokeGenerateContent(
                client429, objectMapper, "test-key", "hello", Map.of("temperature", 0.0), Duration.ofSeconds(5), false);
        assertFalse(res429.isSuccess());
        assertEquals(429, res429.statusCode);
        assertEquals("gemini-2.5-flash", res429.modelUsed);
    }

    @FunctionalInterface
    interface StubHandler {
        HttpResponse<String> handle(HttpRequest request, String body);
    }

    private static HttpResponse<String> stubResponse(int statusCode, String body, Map<String, List<String>> headers) {
        HttpHeaders httpHeaders = HttpHeaders.of(headers, (k, v) -> true);
        return new HttpResponse<>() {
            @Override
            public int statusCode() {
                return statusCode;
            }

            @Override
            public HttpRequest request() {
                return null;
            }

            @Override
            public Optional<HttpResponse<String>> previousResponse() {
                return Optional.empty();
            }

            @Override
            public HttpHeaders headers() {
                return httpHeaders;
            }

            @Override
            public String body() {
                return body;
            }

            @Override
            public Optional<SSLSession> sslSession() {
                return Optional.empty();
            }

            @Override
            public URI uri() {
                return URI.create("https://generativelanguage.googleapis.com/");
            }

            @Override
            public HttpClient.Version version() {
                return HttpClient.Version.HTTP_1_1;
            }
        };
    }

    private static class StubHttpClient extends HttpClient {
        private final StubHandler handler;

        StubHttpClient(StubHandler handler) {
            this.handler = handler;
        }

        @Override
        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> responseBodyHandler) {
            String reqBody = extractBody(request);
            @SuppressWarnings("unchecked")
            HttpResponse<T> resp = (HttpResponse<T>) handler.handle(request, reqBody);
            return resp;
        }

        private String extractBody(HttpRequest request) {
            if (request.bodyPublisher().isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            request.bodyPublisher().get().subscribe(new Flow.Subscriber<>() {
                @Override
                public void onSubscribe(Flow.Subscription subscription) {
                    subscription.request(Long.MAX_VALUE);
                }

                @Override
                public void onNext(ByteBuffer item) {
                    sb.append(StandardCharsets.UTF_8.decode(item));
                }

                @Override
                public void onError(Throwable throwable) {
                }

                @Override
                public void onComplete() {
                }
            });
            return sb.toString();
        }

        @Override
        public Optional<CookieHandler> cookieHandler() { return Optional.empty(); }
        @Override
        public Optional<Duration> connectTimeout() { return Optional.of(Duration.ofSeconds(5)); }
        @Override
        public Redirect followRedirects() { return Redirect.NEVER; }
        @Override
        public Optional<ProxySelector> proxy() { return Optional.empty(); }
        @Override
        public SSLContext sslContext() { return null; }
        @Override
        public SSLParameters sslParameters() { return new SSLParameters(); }
        @Override
        public Optional<Authenticator> authenticator() { return Optional.empty(); }
        @Override
        public Version version() { return Version.HTTP_1_1; }
        @Override
        public Optional<Executor> executor() { return Optional.empty(); }
        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request, HttpResponse.BodyHandler<T> responseBodyHandler) {
            return CompletableFuture.completedFuture(send(request, responseBodyHandler));
        }
        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request, HttpResponse.BodyHandler<T> responseBodyHandler, HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
            return sendAsync(request, responseBodyHandler);
        }
    }
}
