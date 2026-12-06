package com.anh;

import com.anh.config.JwtProvider;
import com.anh.config.OrderWebSocketHandler;
import com.anh.dto.OrderNotificationDTO;
import com.anh.model.IngredientsItem;
import com.anh.model.Restaurant;
import com.anh.repository.IngredientItemRepository;
import com.anh.repository.RestaurantRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.File;
import java.net.URI;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfSystemProperty(named = "runPerfBenchmark", matches = "true")
class SystemLatencyAndConcurrencyBenchmarkTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private IngredientItemRepository ingredientItemRepository;

    @Autowired
    private OrderWebSocketHandler orderWebSocketHandler;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void measureRealHttpWebSocketAndMySqlInnoDbConcurrency() throws Exception {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        assertFalse(restaurants.isEmpty(), "Cần có ít nhất 1 nhà hàng trong MySQL để chạy benchmark tích hợp");
        Restaurant targetRest = restaurants.get(0);
        Long restId = targetRest.getId();
        String ownerEmail = (targetRest.getOwner() != null && targetRest.getOwner().getEmail() != null)
                ? targetRest.getOwner().getEmail()
                : "admin";

        String adminJwt = "Bearer " + jwtProvider.generateToken(
                new UsernamePasswordAuthenticationToken("admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        String ownerJwtRaw = jwtProvider.generateToken(
                new UsernamePasswordAuthenticationToken(ownerEmail, null, List.of(new SimpleGrantedAuthority("ROLE_RESTAURANT_OWNER"))));

        // 1. Đo độ trễ HTTP API thật (p50 / p95) qua embedded Tomcat + MySQL
        Map<String, Object> httpBench = new LinkedHashMap<>();
        httpBench.put("GET /api/restaurants", benchmarkGet("/api/restaurants", null, 20));
        httpBench.put("GET /api/food/restaurant/" + restId, benchmarkGet("/api/food/restaurant/" + restId, null, 20));
        httpBench.put("POST /api/chat/concierge", benchmarkPost("/api/chat/concierge", Map.of("message", "gợi ý phở bò"), null, 10));
        httpBench.put("GET /api/admin/ai/copilot/quick-insights/" + restId + " (cached)",
                benchmarkGet("/api/admin/ai/copilot/quick-insights/" + restId, adminJwt, 10));

        // 2. Đo độ trễ WebSocket thật (JWT Handshake + Subscribe + 10 lượt broadcastToRestaurant)
        Map<String, Object> wsBench = benchmarkWebSocket(restId, ownerJwtRaw);

        // 3. Đo tranh chấp 100 luồng / 50 đơn vị tồn kho trực tiếp trên MySQL InnoDB thật
        Map<String, Object> mysqlConcurrencyBench = benchmarkMySqlInnoDb100Threads(targetRest);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("database", "MySQL InnoDB (localhost:3307/anh_food_yt)");
        summary.put("http_api_latency_ms", httpBench);
        summary.put("websocket_push_latency_ms", wsBench);
        summary.put("mysql_innodb_100threads_50stock", mysqlConcurrencyBench);

        File benchmarkDir = new File("../ai-benchmark");
        if (!benchmarkDir.exists()) benchmarkDir = new File("ai-benchmark");
        File outFile = new File(benchmarkDir, "system_latency_results.json");
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(outFile, summary);
        System.out.println("Wrote system latency results to: " + outFile.getAbsolutePath());
    }

    private Map<String, Object> benchmarkGet(String path, String authHeader, int iterations) {
        HttpHeaders headers = new HttpHeaders();
        if (authHeader != null) headers.set("Authorization", authHeader);
        HttpEntity<Void> req = new HttpEntity<>(headers);
        // Warmup 3 lần
        for (int i = 0; i < 3; i++) {
            restTemplate.exchange(path, HttpMethod.GET, req, String.class);
        }
        List<Double> latencies = new ArrayList<>(iterations);
        for (int i = 0; i < iterations; i++) {
            long t0 = System.nanoTime();
            ResponseEntity<String> resp = restTemplate.exchange(path, HttpMethod.GET, req, String.class);
            assertTrue(resp.getStatusCode().is2xxSuccessful(), "HTTP fail on " + path + ": " + resp.getStatusCode());
            latencies.add((System.nanoTime() - t0) / 1_000_000.0);
        }
        return stats(latencies);
    }

    private Map<String, Object> benchmarkPost(String path, Object body, String authHeader, int iterations) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (authHeader != null) headers.set("Authorization", authHeader);
        HttpEntity<Object> req = new HttpEntity<>(body, headers);
        for (int i = 0; i < 2; i++) {
            restTemplate.exchange(path, HttpMethod.POST, req, String.class);
        }
        List<Double> latencies = new ArrayList<>(iterations);
        for (int i = 0; i < iterations; i++) {
            long t0 = System.nanoTime();
            ResponseEntity<String> resp = restTemplate.exchange(path, HttpMethod.POST, req, String.class);
            assertTrue(resp.getStatusCode().is2xxSuccessful(), "HTTP fail on " + path + ": " + resp.getStatusCode());
            latencies.add((System.nanoTime() - t0) / 1_000_000.0);
        }
        return stats(latencies);
    }

    private Map<String, Object> benchmarkWebSocket(Long restId, String jwtToken) throws Exception {
        CountDownLatch ackLatch = new CountDownLatch(1);
        AtomicReference<CountDownLatch> pushLatch = new AtomicReference<>(new CountDownLatch(1));
        List<Double> pushLatencies = new ArrayList<>();

        long connectStart = System.nanoTime();
        StandardWebSocketClient client = new StandardWebSocketClient();
        URI uri = URI.create("ws://localhost:" + port + "/ws/orders?token=" + jwtToken);

        WebSocketSession session = client.execute(new TextWebSocketHandler() {
            @Override
            protected void handleTextMessage(WebSocketSession sess, TextMessage message) {
                String payload = message.getPayload();
                if (payload.contains("SUBSCRIBE_ACK")) {
                    ackLatch.countDown();
                } else if (payload.contains("NEW_ORDER")) {
                    pushLatch.get().countDown();
                }
            }
        }, new WebSocketHttpHeaders(), uri).get(5, TimeUnit.SECONDS);

        double handshakeMs = (System.nanoTime() - connectStart) / 1_000_000.0;
        session.sendMessage(new TextMessage("{\"type\":\"SUBSCRIBE_RESTAURANT\",\"restaurantId\":" + restId + "}"));
        assertTrue(ackLatch.await(5, TimeUnit.SECONDS), "Không nhận được SUBSCRIBE_ACK từ WebSocket server");

        for (int i = 0; i < 10; i++) {
            CountDownLatch latch = new CountDownLatch(1);
            pushLatch.set(latch);
            long t0 = System.nanoTime();
            OrderNotificationDTO dto = new OrderNotificationDTO();
            dto.setType("NEW_ORDER");
            dto.setOrderId(99000L + i);
            dto.setRestaurantId(restId);
            dto.setCustomerName("Benchmark User");
            dto.setTotalAmount(100000L);
            dto.setOrderStatus("PENDING");
            orderWebSocketHandler.broadcastToRestaurant(restId, dto);
            assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout nhận broadcast WebSocket");
            pushLatencies.add((System.nanoTime() - t0) / 1_000_000.0);
        }

        session.close();
        Map<String, Object> res = stats(pushLatencies);
        res.put("handshake_ms", round2(handshakeMs));
        return res;
    }

    private Map<String, Object> benchmarkMySqlInnoDb100Threads(Restaurant rest) throws Exception {
        IngredientsItem tempIng = new IngredientsItem();
        tempIng.setName("__BENCH_TEMP_STOCK_" + System.currentTimeMillis());
        tempIng.setRestaurant(rest);
        tempIng.setQuantity(50.0);
        tempIng.setMinThreshold(10.0);
        tempIng.setUnit("phần");
        tempIng.setInStock(true);
        tempIng = ingredientItemRepository.save(tempIng);
        final Long tempId = tempIng.getId();

        try {
            int threads = 100;
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            CountDownLatch ready = new CountDownLatch(threads);
            CountDownLatch start = new CountDownLatch(1);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger rejectedCount = new AtomicInteger(0);
            List<Future<?>> futures = new ArrayList<>(threads);

            long t0 = System.nanoTime();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    try {
                        start.await();
                        Integer rows = transactionTemplate.execute(
                                status -> ingredientItemRepository.atomicDepleteStock(tempId, 1.0));
                        if (rows != null && rows == 1) successCount.incrementAndGet();
                        else rejectedCount.incrementAndGet();
                    } catch (Exception e) {
                        rejectedCount.incrementAndGet();
                    }
                }));
            }
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();
            for (Future<?> f : futures) f.get(15, TimeUnit.SECONDS);
            double totalMs = (System.nanoTime() - t0) / 1_000_000.0;
            pool.shutdown();

            IngredientsItem after = ingredientItemRepository.findById(tempId).orElseThrow();
            assertEquals(50, successCount.get(), "Phải có đúng 50 luồng trừ kho thành công trên MySQL InnoDB");
            assertEquals(50, rejectedCount.get());
            assertEquals(0.0, after.getQuantity(), 1e-6);

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("threads", threads);
            out.put("initial_stock", 50);
            out.put("succeeded", successCount.get());
            out.put("rejected", rejectedCount.get());
            out.put("final_db_quantity", after.getQuantity());
            out.put("total_wall_ms", round2(totalMs));
            return out;
        } finally {
            ingredientItemRepository.deleteById(tempId);
        }
    }

    private static Map<String, Object> stats(List<Double> values) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        double sum = 0.0;
        for (double v : sorted) sum += v;
        double mean = sorted.isEmpty() ? 0.0 : sum / sorted.size();
        double p50 = percentile(sorted, 50.0);
        double p95 = percentile(sorted, 95.0);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("n", sorted.size());
        m.put("mean_ms", round2(mean));
        m.put("p50_ms", round2(p50));
        m.put("p95_ms", round2(p95));
        m.put("max_ms", round2(sorted.get(sorted.size() - 1)));
        return m;
    }

    private static double percentile(List<Double> sorted, double p) {
        if (sorted.isEmpty()) return 0.0;
        int idx = (int) Math.ceil((p / 100.0) * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(idx, sorted.size() - 1)));
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
