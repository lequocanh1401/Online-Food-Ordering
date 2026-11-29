package com.anh.service;

import com.anh.model.Coupon;
import com.anh.model.Food;
import com.anh.repository.CouponRepository;
import com.anh.repository.FoodRepository;
import com.anh.request.ChatRagRequest;
import com.anh.response.ChatRagResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Triển khai kiến trúc Hybrid RAG (BM25 + Dense Vector RRF + Gemini 2.5 Flash Generation)
 * theo đúng phương pháp luận nghiên cứu trong Khóa luận tốt nghiệp.
 */
@Service
public class CustomerChatServiceImpl implements CustomerChatService {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private static final Pattern DISH_ID_PATTERN = Pattern.compile("<<<RECOMMENDED_DISH_ID:\\s*\\{\\s*\"dishId\"\\s*:\\s*(\\d+|null)\\s*\\}>>>");

    // Bộ nhớ RAM lưu trữ vector embedding của các món ăn (Tránh gọi API lặp lại)
    private final Map<Long, float[]> foodEmbeddingCache = new ConcurrentHashMap<>();
    private volatile boolean isWarmingUp = false;

    /**
     * Tự động làm nóng (warm-up) bộ nhớ đệm vector embedding của các món ăn ngay sau khi Spring Boot khởi động xong.
     * Chạy bất đồng bộ trên luồng nền riêng, tuyệt đối không chặn luồng khởi động chính của ứng dụng.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty() || "none".equalsIgnoreCase(geminiApiKey.trim())) {
            System.out.println("[AI Concierge RAG] Gemini API Key chưa được cấu hình - bỏ qua khởi động cache vector.");
            return;
        }

        List<Food> availableFoods = foodRepository.findAll().stream()
                .filter(f -> f.isAvailable() && f.getRestaurant() != null)
                .collect(Collectors.toList());

        if (availableFoods.isEmpty()) {
            return;
        }

        System.out.println("[AI Concierge RAG] Khởi động tiến trình làm nóng Vector Cache cho " + availableFoods.size() + " món ăn...");
        triggerAsyncEmbeddingWarmup(availableFoods);
    }

    @Override
    public ChatRagResponse chat(ChatRagRequest request) {
        String userQuery = (request != null && request.getMessage() != null) ? request.getMessage().trim() : "";
        List<Long> dislikedIds = (request != null && request.getDislikedFoodIds() != null) ? request.getDislikedFoodIds() : Collections.emptyList();

        if (userQuery.isEmpty()) {
            return new ChatRagResponse("Xin chào! Tôi có thể giúp gì cho bạn hôm nay?", null, "HEURISTIC_MCDM_FALLBACK");
        }

        // 1. Kiểm tra API Key của Gemini. Nếu chưa có, kích hoạt Fallback ngay
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty() || "none".equalsIgnoreCase(geminiApiKey.trim())) {
            return new ChatRagResponse(null, null, "FALLBACK_TO_CLIENT_HEURISTIC");
        }

        try {
            // 2. GIAI ĐOẠN 1: RETRIEVAL (Truy xuất từ MySQL + Lọc món khả dụng)
            List<Food> allFoods = foodRepository.findAll();
            List<Food> availableFoods = allFoods.stream()
                    .filter(f -> f.isAvailable() && f.getRestaurant() != null && !dislikedIds.contains(f.getId()))
                    .collect(Collectors.toList());

            if (availableFoods.isEmpty()) {
                return new ChatRagResponse(null, null, "FALLBACK_TO_CLIENT_HEURISTIC");
            }

            // Kích hoạt tiến trình chạy ngầm làm nóng Cache Vector nếu Cache đang trống
            triggerAsyncEmbeddingWarmup(availableFoods);

            // 3. THỰC THI HYBRID RETRIEVAL (BM25 + DENSE RRF) ĐỂ LẤY TOP 12 MÓN PHÙ HỢP NHẤT
            List<Food> topRelevantFoods = retrieveTopFoodsHybridRRF(userQuery, availableFoods, 12);

            // Xây dựng tóm tắt thực đơn từ Top món ăn đã được xếp hạng tối ưu
            StringBuilder menuContext = new StringBuilder();
            for (Food f : topRelevantFoods) {
                String restName = f.getRestaurant() != null ? f.getRestaurant().getName() : "Nhà Hàng";
                String catName = f.getFoodCategory() != null ? f.getFoodCategory().getName() : "Món";
                menuContext.append(String.format("- [ID: %d] %s | Giá: %,d đ | Quán: %s | Danh mục: %s | Chay: %s\n",
                        f.getId(), f.getName(), f.getPrice(), restName, catName, f.isVegetarian() ? "Có" : "Không"));
            }

            // Lấy danh sách mã giảm giá đang hoạt động
            List<Coupon> coupons = couponRepository.findAll();
            StringBuilder couponContext = new StringBuilder();
            for (Coupon c : coupons) {
                if (c.isActive()) {
                    couponContext.append(String.format("- Mã: %s (Giảm %,d đ, đơn từ %,d đ)\n",
                            c.getCode(), c.getDiscountValue(), c.getMinimumOrderValue()));
                }
            }

            // 4. GIAI ĐOẠN 2: AUGMENTATION (Đóng gói In-Context Prompt cho Gemini)
            String promptContext = buildRagPrompt(userQuery, menuContext.toString(), couponContext.toString());

            Map<String, Object> part = Map.of("text", promptContext);
            Map<String, Object> contentObj = Map.of("role", "user", "parts", List.of(part));
            Map<String, Object> requestBodyMap = Map.of(
                    "contents", List.of(contentObj),
                    "generationConfig", Map.of(
                            "temperature", 0.4, // Nhiệt độ thấp đảm bảo bám sát dữ liệu thật (Grounding)
                            "topK", 30,
                            "topP", 0.9,
                            "maxOutputTokens", 1500,
                            "thinkingConfig", Map.of("thinkingBudget", 0)
                    )
            );

            String jsonPayload = objectMapper.writeValueAsString(requestBodyMap);
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + geminiApiKey.trim();

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .timeout(Duration.ofSeconds(8)) // Timeout 8s đảm bảo phản hồi đầy đủ
                    .build();

            // 5. GIAI ĐOẠN 3: GENERATION (Gọi Google Gemini 2.5 Flash)
            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(httpResponse.body());
                JsonNode candidates = root.path("candidates");
                if (candidates.isArray() && candidates.size() > 0) {
                    JsonNode textNode = candidates.get(0).path("content").path("parts").get(0).path("text");
                    if (!textNode.isMissingNode()) {
                        String rawReply = textNode.asText();

                        // Bóc tách dishId từ câu trả lời của Gemini
                        Long recommendedDishId = null;
                        Matcher matcher = DISH_ID_PATTERN.matcher(rawReply);
                        if (matcher.find()) {
                            String idStr = matcher.group(1);
                            if (idStr != null && !idStr.equalsIgnoreCase("null")) {
                                try {
                                    recommendedDishId = Long.parseLong(idStr);
                                } catch (NumberFormatException ignored) {}
                            }
                            rawReply = matcher.replaceAll("").trim();
                        }

                        Food recommendedFood = null;
                        if (recommendedDishId != null) {
                            recommendedFood = foodRepository.findById(recommendedDishId).orElse(null);
                        }

                        return new ChatRagResponse(rawReply, recommendedFood, "GEMINI_2_5_FLASH");
                    }
                }
            } else {
                System.err.println("Gemini RAG API returned error status " + httpResponse.statusCode() + ": " + httpResponse.body());
            }

        } catch (Exception e) {
            System.err.println("Gemini RAG API call failed: " + e.getMessage());
        }

        // Nếu Gemini lỗi, timeout hoặc vượt hạn ngạch: Kích hoạt Heuristic Fallback
        return new ChatRagResponse(null, null, "FALLBACK_TO_CLIENT_HEURISTIC");
    }

    // =========================================================================================
    // THUẬT TOÁN HYBRID RETRIEVAL (BM25 + DENSE VECTOR COSINE + RECIPROCAL RANK FUSION - RRF)
    // =========================================================================================

    /**
     * Truy xuất Top-K món ăn kết hợp cả so khớp từ khóa (BM25) và ngữ nghĩa tiềm ẩn (Dense Vector) qua RRF.
     */
    private List<Food> retrieveTopFoodsHybridRRF(String userQuery, List<Food> foods, int topK) {
        if (foods.size() <= topK) {
            return foods;
        }

        // BƯỚC 1: XẾP HẠNG BM25 (Sparse Keyword Retrieval)
        Map<Long, Integer> bm25Ranks = computeBM25Ranks(userQuery, foods);

        // BƯỚC 2: XẾP HẠNG DENSE (Semantic Vector Retrieval)
        Map<Long, Integer> denseRanks = new HashMap<>();
        try {
            // Nhúng câu query của khách hàng (Timeout 2 giây để không ảnh hưởng luồng chat)
            float[] queryVector = fetchEmbedding(userQuery, Duration.ofSeconds(2));
            if (queryVector != null && !foodEmbeddingCache.isEmpty()) {
                List<Map.Entry<Long, Double>> denseScores = new ArrayList<>();
                for (Food f : foods) {
                    float[] foodVec = foodEmbeddingCache.get(f.getId());
                    if (foodVec != null) {
                        double sim = computeCosineSimilarity(queryVector, foodVec);
                        denseScores.add(new AbstractMap.SimpleEntry<>(f.getId(), sim));
                    }
                }
                denseScores.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
                for (int i = 0; i < denseScores.size(); i++) {
                    denseRanks.put(denseScores.get(i).getKey(), i + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Dense Vector Retrieval failed, falling back to pure BM25: " + e.getMessage());
        }

        // BƯỚC 3: HỢP NHẤT THỨ HẠNG QUA THUẬT TOÁN RECIPROCAL RANK FUSION (RRF)
        // RRF(d) = 1 / (k_rrf + rank_bm25) + 1 / (k_rrf + rank_dense), với k_rrf = 60
        final double k_rrf = 60.0;
        final boolean hasDense = !denseRanks.isEmpty();

        Map<Food, Double> rrfScores = new HashMap<>();
        for (Food f : foods) {
            int rBm25 = bm25Ranks.getOrDefault(f.getId(), foods.size() + 1);
            double score = 1.0 / (k_rrf + rBm25);

            if (hasDense && denseRanks.containsKey(f.getId())) {
                int rDense = denseRanks.get(f.getId());
                score += 1.0 / (k_rrf + rDense);
            }
            rrfScores.put(f, score);
        }

        // Sắp xếp các món ăn theo điểm RRF giảm dần và lấy Top-K
        return rrfScores.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Tính toán thứ hạng BM25 (Okapi BM25: k1 = 1.5, b = 0.75) cho toàn bộ thực đơn
     */
    private Map<Long, Integer> computeBM25Ranks(String query, List<Food> foods) {
        List<String> queryTokens = tokenize(query);
        if (queryTokens.isEmpty()) {
            Map<Long, Integer> defaultRanks = new HashMap<>();
            for (int i = 0; i < foods.size(); i++) defaultRanks.put(foods.get(i).getId(), i + 1);
            return defaultRanks;
        }

        // 1. Phân tích độ dài tài liệu
        Map<Long, List<String>> docTokensMap = new HashMap<>();
        double totalLen = 0.0;
        for (Food f : foods) {
            String text = buildFoodChunkText(f);
            List<String> tokens = tokenize(text);
            docTokensMap.put(f.getId(), tokens);
            totalLen += tokens.size();
        }
        double avgDocLen = totalLen / Math.max(1, foods.size());

        // 2. Tính Document Frequency (DF)
        Map<String, Integer> dfMap = new HashMap<>();
        for (List<String> tokens : docTokensMap.values()) {
            Set<String> unique = new HashSet<>(tokens);
            for (String w : unique) {
                dfMap.put(w, dfMap.getOrDefault(w, 0) + 1);
            }
        }

        // 3. Tính điểm BM25 cho từng món
        final double k1 = 1.5;
        final double b = 0.75;
        final int N = foods.size();

        List<Map.Entry<Long, Double>> scores = new ArrayList<>();
        for (Food f : foods) {
            List<String> docTokens = docTokensMap.get(f.getId());
            int docLen = docTokens.size();
            Map<String, Integer> tfMap = new HashMap<>();
            for (String t : docTokens) tfMap.put(t, tfMap.getOrDefault(t, 0) + 1);

            double score = 0.0;
            for (String qTerm : queryTokens) {
                int tf = tfMap.getOrDefault(qTerm, 0);
                if (tf > 0) {
                    int df = dfMap.getOrDefault(qTerm, 0);
                    double idf = Math.log(1.0 + (N - df + 0.5) / (df + 0.5));
                    double num = tf * (k1 + 1.0);
                    double den = tf + k1 * (1.0 - b + b * (docLen / avgDocLen));
                    score += idf * (num / den);
                }
            }
            scores.add(new AbstractMap.SimpleEntry<>(f.getId(), score));
        }

        // 4. Sắp xếp thứ hạng BM25 (1, 2, 3...)
        scores.sort((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()));
        Map<Long, Integer> ranks = new HashMap<>();
        for (int i = 0; i < scores.size(); i++) {
            ranks.put(scores.get(i).getKey(), i + 1);
        }
        return ranks;
    }

    /**
     * Tính Cosine Similarity giữa 2 vector trong không gian đa chiều
     */
    private double computeCosineSimilarity(float[] vecA, float[] vecB) {
        if (vecA == null || vecB == null || vecA.length != vecB.length) return 0.0;
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vecA.length; i++) {
            dotProduct += vecA[i] * vecB[i];
            normA += vecA[i] * vecA[i];
            normB += vecB[i] * vecB[i];
        }
        if (normA <= 0.0 || normB <= 0.0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * Gọi Google Gemini Embedding API (sử dụng mô hình chuẩn chủ lực gemini-embedding-001)
     * Đảm bảo tính đồng nhất 100% của không gian vector (tránh Vector Space Mismatch giữa lúc warm-up và lúc query).
     */
    private float[] fetchEmbedding(String text, Duration timeout) {
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty() || text == null || text.trim().isEmpty()) {
            return null;
        }

        final String modelName = "gemini-embedding-001";
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":embedContent?key=" + geminiApiKey.trim();
            Map<String, Object> reqMap = Map.of(
                    "model", "models/" + modelName,
                    "content", Map.of("parts", List.of(Map.of("text", text)))
            );

            String payload = objectMapper.writeValueAsString(reqMap);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .timeout(timeout)
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode valuesNode = root.path("embedding").path("values");
                if (valuesNode.isArray() && valuesNode.size() > 0) {
                    float[] vector = new float[valuesNode.size()];
                    for (int i = 0; i < valuesNode.size(); i++) {
                        vector[i] = (float) valuesNode.get(i).asDouble();
                    }
                    return vector;
                }
            } else {
                System.err.println("Gemini Embedding API returned status " + response.statusCode() + ": " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Gemini Embedding API call failed: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tiến trình chạy ngầm làm nóng Cache Vector của các món ăn vào RAM (ConcurrentHashMap).
     * Tuyệt đối không chặn luồng chính của người dùng.
     */
    private void triggerAsyncEmbeddingWarmup(List<Food> foods) {
        if (isWarmingUp || foodEmbeddingCache.size() >= foods.size()) {
            return;
        }
        isWarmingUp = true;
        new Thread(() -> {
            try {
                int initialCount = foodEmbeddingCache.size();
                for (Food f : foods) {
                    if (!foodEmbeddingCache.containsKey(f.getId())) {
                        String chunkText = buildFoodChunkText(f);
                        float[] vec = fetchEmbedding(chunkText, Duration.ofSeconds(3));
                        if (vec != null) {
                            foodEmbeddingCache.put(f.getId(), vec);
                        }
                        Thread.sleep(80); // Nhịp nghỉ tránh chạm giới hạn Rate Limit của Google
                    }
                }
                int finalCount = foodEmbeddingCache.size();
                if (finalCount > initialCount) {
                    System.out.println("[AI Concierge RAG] Đã hoàn tất nạp Vector Cache: " + finalCount + " vector sẵn sàng trong RAM.");
                }
            } catch (Exception e) {
                System.err.println("Embedding cache warmup error: " + e.getMessage());
            } finally {
                isWarmingUp = false;
            }
        }, "FoodEmbeddingWarmupThread").start();
    }

    private String buildFoodChunkText(Food f) {
        String restName = f.getRestaurant() != null ? f.getRestaurant().getName() : "";
        String catName = f.getFoodCategory() != null ? f.getFoodCategory().getName() : "";
        String desc = f.getDescription() != null ? f.getDescription() : "";
        return String.format("Món: %s | Quán: %s | Danh mục: %s | Giá: %d | Chay: %s | Mô tả: %s",
                f.getName(), restName, catName, f.getPrice(), f.isVegetarian() ? "chay" : "mặn", desc);
    }

    private List<String> tokenize(String text) {
        if (text == null) return Collections.emptyList();
        return Arrays.stream(text.toLowerCase().split("[\\s,;:.!?\\(\\)\\[\\]\\-_/]+"))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String buildRagPrompt(String userQuery, String menuContext, String couponContext) {
        return "Bạn là Trợ lý Ẩm thực AI Concierge của sàn đặt đồ ăn trực tuyến Online Food Ordering.\n" +
                "Dưới đây là TOP THỰC ĐƠN LIÊN QUAN NHẤT được hệ thống Hybrid Retrieval (BM25 + Dense RRF) truy xuất trực tiếp từ Database:\n" +
                "=== DANH SÁCH THỰC ĐƠN ĐƯỢC CHỌN LỌC TỐI ƯU ===\n" +
                menuContext +
                "===============================================\n" +
                "=== MÃ GIẢM GIÁ ĐANG ÁP DỤNG ===\n" +
                couponContext +
                "==================================\n\n" +
                "QUY TẮC RAG NGHIÊM NGẶT (STRICT GROUNDING):\n" +
                "1. Bạn CHỈ ĐƯỢC gợi ý các món ăn có trong danh sách trên. TUYỆT ĐỐI KHÔNG tự bịa ra món ăn hay giá tiền ngoài danh sách.\n" +
                "2. PHÂN BIỆT RÕ: Nếu khách hỏi đồ uống -> CHỈ gợi ý đồ uống (trà, cà phê, ô long, sinh tố); Nếu khách hỏi đồ ăn -> KHÔNG gợi ý đồ uống; Nếu khách hỏi món chay -> CHỈ gợi ý món chay thực thụ.\n" +
                "3. Nếu khách hỏi món quán chưa có (bún đậu mắm tôm, tacos, bánh xèo, cháo lòng...) HOẶC câu hỏi ngoài lề (làm thơ, thời tiết, chứng khoán, khen chê vu vơ...) -> Lịch sự phản hồi: Hiện tại chưa tìm thấy món ăn hoặc đồ uống hoàn toàn khớp trong thực đơn và nhiệt tình gợi ý 1 món Best-Seller nổi tiếng từ danh sách thực đơn trên (như Cơm Sườn Bì Chả Sài Gòn, Phở Bò Tái Lăn Bát Đàn, Pizza 4 Cheeses, Trà Ô Long Phê La) để khách tham khảo!\n" +
                "5. Giọng điệu: Thân thiện, hào hứng, tự nhiên, súc tích (1-3 câu ngắn gọn).\n" +
                "6. BẮT BUỘC Ở CUỐI CÂU TRẢ LỜI: Hãy đính kèm mã định danh món được gợi ý theo cú pháp chính xác: <<<RECOMMENDED_DISH_ID:{\"dishId\": <id số nguyên hoặc null>}>>>\n\n" +
                "Câu hỏi của khách hàng: \"" + userQuery + "\"";
    }
}
