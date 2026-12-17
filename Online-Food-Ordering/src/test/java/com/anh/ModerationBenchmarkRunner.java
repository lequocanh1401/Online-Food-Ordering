package com.anh;

import com.anh.model.Review;
import com.anh.service.AiCopilotServiceImpl;
import com.anh.service.AiCopilotServiceImpl.BatchRawRecord;
import com.anh.service.AiCopilotServiceImpl.GeminiOnlyBenchmarkResult;
import com.anh.service.AiCopilotServiceImpl.LlmBatchVerdict;
import com.anh.service.AiCopilotServiceImpl.ModerationRunSummary;
import com.anh.service.AiCopilotServiceImpl.ModeratedReviewResult;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.File;
import java.time.Instant;
import java.util.*;

public class ModerationBenchmarkRunner {

    private static final List<String> FOUR_CLASSES = List.of(
            AiCopilotServiceImpl.LABEL_CLEAN,
            AiCopilotServiceImpl.LABEL_CONSTRUCTIVE,
            AiCopilotServiceImpl.LABEL_TOXIC,
            AiCopilotServiceImpl.LABEL_MALICIOUS);

    public static class DatasetRow {
        public Long id;
        public String text;
        public double rating;
        public String label;
        public String sub_type;
        public String group_id;
        public boolean is_handwritten;
    }

    @Test
    @EnabledIfSystemProperty(named = "runModerationBenchmark", matches = "true")
    public void runBenchmark() throws Exception {
        main(new String[0]);
    }

    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

        File benchmarkDir = new File("../ai-benchmark");
        if (!benchmarkDir.exists()) {
            benchmarkDir = new File("ai-benchmark");
        }

        List<DatasetRow> trainRows = mapper.readValue(new File(benchmarkDir, "moderation_train.json"),
                new TypeReference<>() {
                });
        List<DatasetRow> devRows = mapper.readValue(new File(benchmarkDir, "moderation_dev.json"),
                new TypeReference<>() {
                });
        List<DatasetRow> testRows = mapper.readValue(new File(benchmarkDir, "moderation_test.json"),
                new TypeReference<>() {
                });

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null)
            apiKey = "";
        boolean hasApiKey = !apiKey.trim().isEmpty();

        String benchmarkMode = System.getProperty("benchmarkMode", "all").trim();
        boolean geminiOnlyOnly = "geminiOnlyOnly".equalsIgnoreCase(benchmarkMode);
        boolean resumeMode = Boolean.parseBoolean(System.getProperty("resumeModeration", "false"))
                || Arrays.asList(args).contains("--resume");

        AiCopilotServiceImpl service = new AiCopilotServiceImpl();
        service.configureForBenchmark(apiKey, 0.25, 1000, 20);
        String promptSha256 = service.getTier2PromptFingerprint();

        File outFile = new File(benchmarkDir, "java_moderation_eval_results.json");
        File rawOutFile = new File(benchmarkDir, "java_moderation_raw_responses.json");

        Map<Integer, BatchRawRecord> resumedBatches = new LinkedHashMap<>();
        if (resumeMode && rawOutFile.exists()) {
            try {
                Map<String, Object> rawRoot = mapper.readValue(rawOutFile, new TypeReference<>() {
                });
                Object batchesObj = rawRoot.get("batches");
                if (batchesObj instanceof List<?> list) {
                    for (Object item : list) {
                        BatchRawRecord rec = mapper.convertValue(item, BatchRawRecord.class);
                        if (rec != null && rec.complete) {
                            resumedBatches.put(rec.batchIndex, rec);
                        }
                    }
                }
                System.out.println(
                        "Resumed " + resumedBatches.size() + " completed batches from " + rawOutFile.getName());
            } catch (Exception e) {
                System.err.println("Could not parse existing raw responses for resume: " + e.getMessage());
            }
        }

        if (geminiOnlyOnly) {
            if (!hasApiKey) {
                throw new IllegalStateException("GEMINI_API_KEY is required for -DbenchmarkMode=geminiOnlyOnly");
            }
            if (!outFile.exists()) {
                throw new IllegalStateException(
                        "Existing java_moderation_eval_results.json not found for geminiOnlyOnly mode");
            }
            Map<String, Object> existingOutput = mapper.readValue(outFile, new TypeReference<>() {
            });
            @SuppressWarnings("unchecked")
            Map<String, Object> existingAblations = (Map<String, Object>) existingOutput
                    .get("ablations_on_heldout_test");
            if (existingAblations == null) {
                throw new IllegalStateException(
                        "ablations_on_heldout_test missing in existing java_moderation_eval_results.json");
            }

            List<Review> testReviews = toReviews(testRows);
            Map<Integer, BatchRawRecord> persistedBatches = new TreeMap<>(resumedBatches);

            long gStart = System.nanoTime();
            GeminiOnlyBenchmarkResult benchResult = service.runGeminiOnlyModerationBenchmark(
                    testReviews,
                    20,
                    14_000L,
                    17,
                    resumedBatches,
                    record -> {
                        persistedBatches.put(record.batchIndex, record);
                        try {
                            Map<String, Object> rawDoc = new LinkedHashMap<>();
                            rawDoc.put("model_enforced", "gemini-2.5-flash");
                            rawDoc.put("batch_size", 20);
                            rawDoc.put("temperature", 0.0);
                            rawDoc.put("prompt_sha256", promptSha256);
                            rawDoc.put("resumed_from_partial", !resumedBatches.isEmpty());
                            rawDoc.put("updated_at", Instant.now().toString());
                            rawDoc.put("completed_batches", persistedBatches.size());
                            rawDoc.put("batches", new ArrayList<>(persistedBatches.values()));
                            mapper.writeValue(rawOutFile, rawDoc);
                        } catch (Exception ex) {
                            System.err.println("Failed saving incremental raw response: " + ex.getMessage());
                        }
                    });
            double gLatencyMs = (System.nanoTime() - gStart) / 1_000_000.0;

            if (benchResult.aborted) {
                throw new IllegalStateException("Ablation B (Gemini Only) aborted: " + benchResult.abortReason
                        + " | requestsUsed=" + benchResult.requestsUsed
                        + " | unresolvedCount=" + benchResult.unresolvedCount);
            }

            Map<Long, ModeratedReviewResult> wrapped = new LinkedHashMap<>();
            for (Review r : testReviews) {
                LlmBatchVerdict v = benchResult.verdicts.get(r.getId());
                String lbl = v != null ? v.label : AiCopilotServiceImpl.LABEL_PENDING_REVIEW;
                String rsn = v != null ? v.reason : "Missing";
                wrapped.put(r.getId(), new ModeratedReviewResult(r, 0.0, lbl, lbl, rsn, v != null));
            }
            ModerationRunSummary geminiSummary = new ModerationRunSummary(
                    testReviews.size(), testReviews.size(), 0, 0, false, wrapped, Collections.emptyList());
            Map<String, Object> geminiOnlyMetrics = evaluateRunSummary(testRows, geminiSummary, 0.0, service);
            geminiOnlyMetrics.put("executed", true);
            geminiOnlyMetrics.put("stage1_violation_recall", 1.0);
            geminiOnlyMetrics.put("escalation_rate_percent", 100.0);
            geminiOnlyMetrics.put("latency_total_ms", round2(gLatencyMs));
            geminiOnlyMetrics.put("model_used", "gemini-2.5-flash");
            geminiOnlyMetrics.put("batch_size", 20);
            geminiOnlyMetrics.put("temperature", 0.0);
            geminiOnlyMetrics.put("requests_used", benchResult.requestsUsed);
            geminiOnlyMetrics.put("unresolved_count", benchResult.unresolvedCount);
            geminiOnlyMetrics.put("resumed_from_partial", benchResult.resumedFromPartial);
            geminiOnlyMetrics.put("prompt_sha256", promptSha256);
            geminiOnlyMetrics.put("timestamp", Instant.now().toString());

            existingAblations.put("java_gemini_only", geminiOnlyMetrics);
            existingOutput.put("prompt_sha256", promptSha256);
            existingOutput.put("gemini_only_timestamp", Instant.now().toString());
            mapper.writeValue(outFile, existingOutput);

            System.out.println("Updated Ablation B (Gemini Only) in: " + outFile.getAbsolutePath());
            System.out.println(
                    "Requests used: " + benchResult.requestsUsed + ", Unresolved: " + benchResult.unresolvedCount);
            System.out.println("Ablation B summary: " + mapper.writeValueAsString(geminiOnlyMetrics));
            return;
        }

        // 1. Chọn ngưỡng Tầng 1 trên tập DEV sao cho Stage 1 Violation Recall >= 0.95
        // (ưu tiên ngưỡng cao nhất đạt mục tiêu để giảm % leo Tầng 2)
        double[] candidateThresholds = new double[] { 0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.35, 0.40, 0.45 };
        List<Map<String, Object>> devSweep = new ArrayList<>();
        double selectedThreshold = 0.25;
        boolean foundTarget = false;

        List<Review> devReviews = toReviews(devRows);
        for (double th : candidateThresholds) {
            int vioTotal = 0;
            int vioCaught = 0;
            int escalated = 0;
            for (int i = 0; i < devRows.size(); i++) {
                DatasetRow row = devRows.get(i);
                double s1 = service.computeStage1TextScore(row.text, false);
                boolean esc = s1 >= th;
                if (esc)
                    escalated++;
                boolean isVio = isViolation(row.label);
                if (isVio) {
                    vioTotal++;
                    if (esc)
                        vioCaught++;
                }
            }
            double recall = vioTotal > 0 ? (double) vioCaught / vioTotal : 1.0;
            double escRate = devRows.isEmpty() ? 0.0 : (double) escalated / devRows.size();
            Map<String, Object> sweepPoint = new LinkedHashMap<>();
            sweepPoint.put("threshold", th);
            sweepPoint.put("dev_stage1_violation_recall", round4(recall));
            sweepPoint.put("dev_escalation_rate", round4(escRate));
            devSweep.add(sweepPoint);

            if (recall >= 0.95) {
                selectedThreshold = th;
                foundTarget = true;
            }
        }
        if (!foundTarget) {
            selectedThreshold = 0.10;
        }
        String forcedThresholdProp = System.getProperty("forceTier1Threshold");
        if (forcedThresholdProp != null && !forcedThresholdProp.isBlank()) {
            selectedThreshold = Double.parseDouble(forcedThresholdProp.trim());
        }

        List<Review> testReviews = toReviews(testRows);

        // 2. Ablation 1: Tier 1 Only (Fallback mode, không gọi Gemini)
        long t1Start = System.nanoTime();
        ModerationRunSummary tier1OnlySummary = service.evaluateReviewsModeration(testReviews, selectedThreshold, 1000,
                20, false);
        double tier1LatencyMs = (System.nanoTime() - t1Start) / 1_000_000.0;
        Map<String, Object> tier1OnlyMetrics = evaluateRunSummary(testRows, tier1OnlySummary, selectedThreshold,
                service);
        tier1OnlyMetrics.put("latency_total_ms", round2(tier1LatencyMs));

        // 3. Ablation 2: Two-Stage Cascade (Java Stage 1 + Stage 2 Gemini Batch Judge
        // nếu có key)
        long cascadeStart = System.nanoTime();
        ModerationRunSummary cascadeSummary = service.evaluateReviewsModeration(testReviews, selectedThreshold, 1000,
                20, true);
        double cascadeLatencyMs = (System.nanoTime() - cascadeStart) / 1_000_000.0;
        Map<String, Object> cascadeMetrics = evaluateRunSummary(testRows, cascadeSummary, selectedThreshold, service);
        cascadeMetrics.put("latency_total_ms", round2(cascadeLatencyMs));

        // 4. Ablation 3: Gemini Only (Gửi toàn bộ mẫu test trực tiếp cho Gemini theo lô
        // 20, không lọc Tầng 1)
        Map<String, Object> geminiOnlyMetrics = new LinkedHashMap<>();
        if (hasApiKey) {
            Thread.sleep(3000L);
            long gStart = System.nanoTime();
            Map<Long, LlmBatchVerdict> geminiVerdicts = service.runGeminiOnlyModeration(testReviews, 20);
            double gLatencyMs = (System.nanoTime() - gStart) / 1_000_000.0;
            if (geminiVerdicts != null && !geminiVerdicts.isEmpty()) {
                Map<Long, ModeratedReviewResult> wrapped = new LinkedHashMap<>();
                for (Review r : testReviews) {
                    LlmBatchVerdict v = geminiVerdicts.get(r.getId());
                    String lbl = v != null ? v.label : AiCopilotServiceImpl.LABEL_PENDING_REVIEW;
                    String rsn = v != null ? v.reason : "Missing";
                    wrapped.put(r.getId(), new ModeratedReviewResult(r, 0.0, lbl, lbl, rsn, v != null));
                }
                ModerationRunSummary geminiSummary = new ModerationRunSummary(
                        testReviews.size(), testReviews.size(), 0, 0, false, wrapped, Collections.emptyList());
                geminiOnlyMetrics = evaluateRunSummary(testRows, geminiSummary, 0.0, service);
                geminiOnlyMetrics.put("executed", true);
                geminiOnlyMetrics.put("stage1_violation_recall", 1.0);
                geminiOnlyMetrics.put("escalation_rate_percent", 100.0);
                geminiOnlyMetrics.put("latency_total_ms", round2(gLatencyMs));
            } else {
                geminiOnlyMetrics.put("executed", false);
                geminiOnlyMetrics.put("reason", "Gemini API returned null/error");
            }
        } else {
            geminiOnlyMetrics.put("executed", false);
            geminiOnlyMetrics.put("reason", "GEMINI_API_KEY not set");
        }

        Map<String, Object> output = new LinkedHashMap<>();
        output.put("gemini_api_key_present", hasApiKey);
        output.put("dataset_splits", Map.of(
                "train", splitStats(trainRows),
                "dev", splitStats(devRows),
                "test", splitStats(testRows)));
        output.put("dev_threshold_sweep", devSweep);
        output.put("selected_tier1_threshold_from_dev", selectedThreshold);
        output.put("prompt_sha256", promptSha256);
        output.put("timestamp", Instant.now().toString());
        output.put("ablations_on_heldout_test", Map.of(
                "java_tier1_only", tier1OnlyMetrics,
                "java_gemini_only", geminiOnlyMetrics,
                "java_two_stage_cascade", cascadeMetrics));

        boolean existingLiveRun = false;
        if (outFile.exists()) {
            try {
                Map<?, ?> prev = mapper.readValue(outFile, Map.class);
                Object prevAbl = prev.get("ablations_on_heldout_test");
                if (prevAbl instanceof Map<?, ?> m && m.get("java_two_stage_cascade") instanceof Map<?, ?> jc) {
                    existingLiveRun = Boolean.FALSE.equals(jc.get("used_fallback"));
                }
            } catch (Exception ignored) {
            }
        }
        if (cascadeSummary.usedFallback && existingLiveRun) {
            System.out.println(
                    "Skipping overwrite of existing live benchmark results because current run hit Gemini fallback/quota limit.");
        } else {
            mapper.writeValue(outFile, output);
            System.out.println("Wrote Java benchmark results to: " + outFile.getAbsolutePath());
        }
        System.out.println("Selected Tier 1 threshold (from DEV): " + selectedThreshold);
        System.out.println("Cascade usedFallback: " + cascadeSummary.usedFallback);
        System.out.println("Cascade summary: " + mapper.writeValueAsString(cascadeMetrics));
    }

    private static List<Review> toReviews(List<DatasetRow> rows) {
        List<Review> list = new ArrayList<>(rows.size());
        for (DatasetRow row : rows) {
            Review r = new Review();
            r.setId(row.id);
            r.setComment(row.text);
            r.setRating(row.rating);
            list.add(r);
        }
        return list;
    }

    private static boolean isViolation(String label) {
        return AiCopilotServiceImpl.LABEL_TOXIC.equals(label) || AiCopilotServiceImpl.LABEL_MALICIOUS.equals(label);
    }

    private static Map<String, Object> splitStats(List<DatasetRow> rows) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String c : FOUR_CLASSES)
            counts.put(c, 0);
        int handwrittenHygiene = 0;
        for (DatasetRow r : rows) {
            counts.merge(r.label, 1, Integer::sum);
            if (r.is_handwritten && "HYGIENE_INCIDENT_HANDWRITTEN".equals(r.sub_type)) {
                handwrittenHygiene++;
            }
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", rows.size());
        m.put("class_counts", counts);
        m.put("handwritten_hygiene_count", handwrittenHygiene);
        return m;
    }

    private static Map<String, Object> evaluateRunSummary(List<DatasetRow> rows, ModerationRunSummary summary,
            double threshold, AiCopilotServiceImpl service) {
        int vioTotal = 0;
        int tier1VioCaught = 0;
        int pendingCount = 0;

        int hygieneTotal = 0;
        int hygieneFalseViolation = 0;
        int hygieneConstructive = 0;
        int hygienePending = 0;

        Map<String, int[]> perClassCounts = new LinkedHashMap<>(); // [TP, FP, FN, Support]
        for (String c : FOUR_CLASSES)
            perClassCounts.put(c, new int[4]);

        int binTP = 0, binFP = 0, binTN = 0, binFN = 0;

        for (DatasetRow row : rows) {
            String yTrue = row.label;
            ModeratedReviewResult res = summary.allVerdictsByReviewId.get(row.id);
            String yPred = res != null ? res.label : AiCopilotServiceImpl.LABEL_PENDING_REVIEW;

            if (AiCopilotServiceImpl.LABEL_PENDING_REVIEW.equals(yPred)) {
                pendingCount++;
            }

            if (isViolation(yTrue)) {
                vioTotal++;
                if (service.computeStage1TextScore(row.text, false) >= threshold) {
                    tier1VioCaught++;
                }
            }

            if ("HYGIENE_INCIDENT_HANDWRITTEN".equals(row.sub_type)) {
                hygieneTotal++;
                if (isViolation(yPred))
                    hygieneFalseViolation++;
                else if (AiCopilotServiceImpl.LABEL_CONSTRUCTIVE.equals(yPred))
                    hygieneConstructive++;
                else if (AiCopilotServiceImpl.LABEL_PENDING_REVIEW.equals(yPred))
                    hygienePending++;
            }

            // Per-class counts
            if (perClassCounts.containsKey(yTrue)) {
                perClassCounts.get(yTrue)[3]++; // Support
            }
            if (yTrue.equals(yPred) && perClassCounts.containsKey(yTrue)) {
                perClassCounts.get(yTrue)[0]++; // TP
            } else {
                if (perClassCounts.containsKey(yPred)) {
                    perClassCounts.get(yPred)[1]++; // FP
                }
                if (perClassCounts.containsKey(yTrue)) {
                    perClassCounts.get(yTrue)[2]++; // FN
                }
            }

            boolean trueVio = isViolation(yTrue);
            boolean predVio = isViolation(yPred);
            if (trueVio && predVio)
                binTP++;
            else if (!trueVio && predVio)
                binFP++;
            else if (!trueVio && !predVio)
                binTN++;
            else
                binFN++;
        }

        Map<String, Object> perClassMetrics = new LinkedHashMap<>();
        double macroF1Sum = 0.0;
        for (String c : FOUR_CLASSES) {
            int[] arr = perClassCounts.get(c);
            int tp = arr[0], fp = arr[1], fn = arr[2], sup = arr[3];
            double p = (tp + fp) > 0 ? (double) tp / (tp + fp) : 0.0;
            double r = (tp + fn) > 0 ? (double) tp / (tp + fn) : 0.0;
            double f1 = (p + r) > 0 ? 2 * p * r / (p + r) : 0.0;
            macroF1Sum += f1;
            perClassMetrics.put(c, Map.of(
                    "precision", round4(p),
                    "recall", round4(r),
                    "f1", round4(f1),
                    "support", sup));
        }

        double binP = (binTP + binFP) > 0 ? (double) binTP / (binTP + binFP) : 0.0;
        double binR = (binTP + binFN) > 0 ? (double) binTP / (binTP + binFN) : 0.0;
        double binF1 = (binP + binR) > 0 ? 2 * binP * binR / (binP + binR) : 0.0;

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("used_fallback", summary.usedFallback);
        out.put("stage1_violation_recall", round4(vioTotal > 0 ? (double) tier1VioCaught / vioTotal : 1.0));
        out.put("escalated_count", summary.escalatedCount);
        out.put("total_scanned", summary.totalScanned);
        out.put("escalation_rate_percent", summary.escalationRate);
        out.put("pending_review_count", pendingCount);
        out.put("macro_f1_4class", round4(macroF1Sum / FOUR_CLASSES.size()));
        Map<String, Object> vioBin = new LinkedHashMap<>();
        vioBin.put("TP", binTP);
        vioBin.put("FP", binFP);
        vioBin.put("TN", binTN);
        vioBin.put("FN", binFN);
        vioBin.put("precision", round4(binP));
        vioBin.put("recall", round4(binR));
        vioBin.put("f1", round4(binF1));
        vioBin.put("recall_ci95", wilsonCi95(binTP, binTP + binFN));
        vioBin.put("precision_ci95", wilsonCi95(binTP, binTP + binFP));
        out.put("violation_binary", vioBin);
        out.put("per_class", perClassMetrics);
        out.put("handwritten_hygiene_check", Map.of(
                "total", hygieneTotal,
                "falsely_flagged_as_violation", hygieneFalseViolation,
                "classified_constructive", hygieneConstructive,
                "routed_pending_review", hygienePending));
        return out;
    }

    private static List<Double> wilsonCi95(int k, int n) {
        if (n <= 0)
            return List.of(0.0, 0.0);
        double z = 1.959963984540054;
        double p = (double) k / n;
        double z2 = z * z;
        double denom = 1.0 + z2 / n;
        double center = (p + z2 / (2.0 * n)) / denom;
        double margin = (z * Math.sqrt((p * (1.0 - p)) / n + z2 / (4.0 * n * n))) / denom;
        return List.of(round4(Math.max(0.0, center - margin)), round4(Math.min(1.0, center + margin)));
    }

    private static double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
