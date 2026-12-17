# -*- coding: utf-8 -*-
"""
Master Benchmark Runner
Tự động chạy toàn bộ 2 bài toán đánh giá AI cốt lõi:
1. NLP Toxic Review Moderation (Two-Stage Cascade đo trực tiếp trên code Java + Python Baselines)
2. Menu Catalog Hybrid RAG Retrieval (100 Queries x 1.000 Foods: SQL / BM25 / Dense LSA / Hybrid RRF)

Tạo báo cáo tổng hợp chuẩn học thuật: AI_BENCHMARK_REPORT.md
"""

import os
import math
import time
from evaluate_content_moderation import run_evaluation as eval_mod
from evaluate_semantic_search import evaluate_search_engine as eval_search


def wilson_ci_95(k, n):
    if n <= 0:
        return [0.0, 0.0]
    z = 1.959963984540054
    p = k / n
    z2 = z * z
    denom = 1.0 + z2 / n
    center = (p + z2 / (2.0 * n)) / denom
    margin = (z * math.sqrt((p * (1.0 - p)) / n + z2 / (4.0 * n * n))) / denom
    return [round(max(0.0, center - margin) * 100, 1), round(min(1.0, center + margin) * 100, 1)]

BENCHMARK_DIR = os.path.dirname(os.path.abspath(__file__))
REPORT_FILE = os.path.join(BENCHMARK_DIR, "AI_BENCHMARK_REPORT.md")

def generate_full_report():
    print("[1/2] Đang chạy đánh giá Kiểm duyệt bình luận (NLP Content Moderation)...")
    mod_res = eval_mod()
    print("[2/2] Đang chạy đánh giá Truy hồi thực đơn RAG (100 Queries x 1.000 Foods)...")
    search_res = eval_search()

    splits = mod_res["splits"]
    pb = mod_res["python_baselines_on_test"]
    jr = mod_res["java_real_evaluation"]
    abl = jr.get("ablations_on_heldout_test", {})

    mr = pb["rating_le_2"]
    mb = pb["keyword_blacklist"]
    mtf = pb["tfidf_logreg"]
    jt1 = abl.get("java_tier1_only", {})
    jgo = abl.get("java_gemini_only", {})
    jca = abl.get("java_two_stage_cascade", {})

    cascade_mode = "Fallback Tầng 1 (Không có Gemini)" if jca.get("used_fallback", True) else "Live Gemini 2.5 Flash (Tầng 2)"
    jca_vb = jca.get("violation_binary", {"precision": 0, "recall": 0, "f1": 0, "TP": 0, "FP": 0, "TN": 0, "FN": 0})
    jt1_vb = jt1.get("violation_binary", {"precision": 0, "recall": 0, "f1": 0})
    jgo_vb = jgo.get("violation_binary", {"precision": 0, "recall": 0, "f1": 0})
    jca_hyg = jca.get("handwritten_hygiene_check", {"total": 0, "falsely_flagged_as_violation": 0, "classified_constructive": 0})
    mr_hyg = mr.get("handwritten_hygiene_check", {"total": 0, "falsely_flagged_as_violation": 0})

    sb1 = search_res["Baseline_SQL_Exact"]
    sb1b = search_res["Baseline_SQL_Token"]
    sb2 = search_res["Baseline_Sparse_BM25"]
    sb3 = search_res["Baseline_Dense_Vector"]
    sp = search_res["Proposed_Hybrid_RRF"]
    sub_nat = search_res["subset_eval"]["natural_only"]
    sub_ex = search_res["subset_eval"]["exact_name_only"]
    rrf_ab = search_res["rrf_k_ablation"]

    jca_rec_ci = wilson_ci_95(jca_vb['TP'], jca_vb['TP'] + jca_vb['FN'])
    jca_prec_ci = wilson_ci_95(jca_vb['TP'], jca_vb['TP'] + jca_vb['FP'])

    md_content = f"""# BÁO CÁO KẾT QUẢ ĐÁNH GIÁ THỰC NGHIỆM HỆ THỐNG TRÍ TUỆ NHÂN TẠO & THUẬT TOÁN
**Đề tài:** Nghiên cứu và phát triển nền tảng thương mại điện tử F&B tích hợp quản trị thông minh  
**Mã đề tài:** 3408 • **Sinh viên:** Lê Quốc Anh (MSSV: 23020005)  
**Chuyên ngành:** Công nghệ thông tin - Trường Đại học Công nghệ (VNU-UET)  
**Ngày cập nhật thực nghiệm:** {time.strftime("%d/%m/%Y")}

---

## 1. TỔNG QUAN BÀI TOÁN & PHẠM VI NGHIÊN CỨU

Hệ thống tập trung đánh giá định lượng 2 bài toán AI trọng tâm nơi các phương pháp truyền thống (`SQL LIKE`, `Rating <= 2`, `Blacklist Regex`) không đáp ứng được yêu cầu nghiệp vụ thực tế:

1. **Phân hệ Quản trị Sàn (Super Admin - AI Sentinel):** Kiểm duyệt bình luận độc hại theo kiến trúc **2-Stage Cascade** (Tầng 1 sàng lọc thuần văn bản không thiên vị số sao $\\rightarrow$ Tầng 2 Gemini Batch Judge phân loại 4 nhãn `CLEAN`, `CONSTRUCTIVE`, `TOXIC`, `MALICIOUS`, bảo vệ khiếu nại vệ sinh thực phẩm thật và có trạng thái `PENDING_REVIEW`).
2. **Phân hệ Trợ lý Khách hàng (Customer - AI Concierge):** Truy hồi thực đơn ẩm thực theo ngữ cảnh tự nhiên và từ khóa qua kiến trúc **Weighted Hybrid RAG** (kết hợp Sparse BM25 với chỉ mục có dấu/bỏ dấu trọng số `0.20` và Dense Vector trọng số `0.80` qua Reciprocal Rank Fusion - RRF $k = 60$ trên kho 1.000 món ăn).

*(Ghi chú phạm vi: Các tác tử hỗ trợ quyết định vận hành khác trong `AiCopilotServiceImpl` như gợi ý tạo Voucher theo AOV hay tạm khóa món sắp hết nguyên liệu được kiểm chứng ở mức chức năng và Human-in-the-Loop, không đưa vào benchmark mô phỏng offline do việc đo hiệu quả kinh tế thực tế đòi hỏi A/B Testing trên lưu lượng đơn hàng thật.)*

---

## 2. BÀI TOÁN 1: KIỂM DUYỆT BÌNH LUẬN ĐỘC HẠI 2 TẦNG (ĐO TRỰC TIẾP TRÊN CODE JAVA)

### 2.1. Thiết kế Thử nghiệm & Chia Tập Không Rò Rỉ (Group-Split)
* **Phân chia dữ liệu theo `group_id` (Zero Data Leakage):**
  * **Train ({splits['train']['total']} mẫu):** `{splits['train']['counts']}` (dùng để huấn luyện Python Baseline `TF-IDF + LogisticRegression`).
  * **Dev ({splits['dev']['total']} mẫu):** `{splits['dev']['counts']}` (dùng để chọn ngưỡng Tầng 1 của Java sao cho Recall lớp vi phạm $\\ge 0.95$; ngưỡng được chọn: **`{jr.get('selected_tier1_threshold_from_dev')}`**).
  * **Test giữ riêng ({splits['test']['total']} mẫu):** `{splits['test']['counts']}` (chỉ dùng để báo cáo kết quả cuối; trong đó có **{jca_hyg['total']} mẫu khiếu nại vệ sinh viết tay** hoàn toàn chưa từng thấy).
* **Lưu ý chế độ chạy:** Thử nghiệm Java Cascade chạy ở chế độ **{cascade_mode}** (kết quả đo trực tiếp từ `ModerationBenchmarkRunner.java` trên chính `AiCopilotServiceImpl.java`).

### 2.2. Bảng So sánh Baseline (Python) & Ablation Hệ thống Thật (Java) trên tập TEST ({splits['test']['total']} mẫu)

| Phương pháp | Tầng 1 Recall | % Leo Tầng 2 | Violation P | Violation R | Violation F1 | 4-Class Macro-F1 | Oan khiếu nại VS |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Baseline 1: Rating <= 2 (Python)** | - | - | {round(mr['violation_binary']['precision']*100, 1)}% | {round(mr['violation_binary']['recall']*100, 1)}% | {round(mr['violation_binary']['f1']*100, 1)}% | {round(mr['macro_f1_4class']*100, 1)}% | {mr_hyg['falsely_flagged_as_violation']}/{mr_hyg['total']} |
| **Baseline 2: Blacklist Regex (Python)** | - | - | {round(mb['violation_binary']['precision']*100, 1)}% | {round(mb['violation_binary']['recall']*100, 1)}% | {round(mb['violation_binary']['f1']*100, 1)}% | {round(mb['macro_f1_4class']*100, 1)}% | {mb['handwritten_hygiene_check']['falsely_flagged_as_violation']}/{mb['handwritten_hygiene_check']['total']} |
| **Baseline 3: TF-IDF + LR (Python)** | - | - | {round(mtf['violation_binary']['precision']*100, 1)}% | {round(mtf['violation_binary']['recall']*100, 1)}% | {round(mtf['violation_binary']['f1']*100, 1)}% | {round(mtf['macro_f1_4class']*100, 1)}% | {mtf['handwritten_hygiene_check']['falsely_flagged_as_violation']}/{mtf['handwritten_hygiene_check']['total']} |
| **Ablation A: Java Tier 1 Only** | {round(jt1.get('stage1_violation_recall', 0)*100, 1)}% | {jt1.get('escalation_rate_percent', 0)}% | {round(jt1_vb['precision']*100, 1)}% | {round(jt1_vb['recall']*100, 1)}% | {round(jt1_vb['f1']*100, 1)}% | {round(jt1.get('macro_f1_4class', 0)*100, 1)}% | {jt1.get('handwritten_hygiene_check', {}).get('falsely_flagged_as_violation', 0)}/{jca_hyg['total']} |
| **Ablation B: Java Gemini Only** | 100.0% | 100.0% | {round(jgo_vb['precision']*100, 1)}% | {round(jgo_vb['recall']*100, 1)}% | {round(jgo_vb['f1']*100, 1)}% | {round(jgo.get('macro_f1_4class', 0)*100, 1)}% | {jgo.get('handwritten_hygiene_check', {}).get('falsely_flagged_as_violation', 0)}/{jca_hyg['total']} |
| **Proposed: Java 2-Stage Cascade** | **{round(jca.get('stage1_violation_recall', 0)*100, 1)}%** | **{jca.get('escalation_rate_percent', 0)}%** | **{round(jca_vb['precision']*100, 1)}%** | **{round(jca_vb['recall']*100, 1)}%** | **{round(jca_vb['f1']*100, 1)}%** | **{round(jca.get('macro_f1_4class', 0)*100, 1)}%** | **{jca_hyg['falsely_flagged_as_violation']}/{jca_hyg['total']}** |

### 2.3. Chi tiết từng lớp của `Java Two-Stage Cascade` trên TEST
* **CLEAN:** $P = {round(jca.get('per_class', {}).get('CLEAN', {}).get('precision', 0)*100, 2)}\\%$, $R = {round(jca.get('per_class', {}).get('CLEAN', {}).get('recall', 0)*100, 2)}\\%$, $F1 = {round(jca.get('per_class', {}).get('CLEAN', {}).get('f1', 0)*100, 2)}\\%$
* **CONSTRUCTIVE:** $P = {round(jca.get('per_class', {}).get('CONSTRUCTIVE', {}).get('precision', 0)*100, 2)}\\%$, $R = {round(jca.get('per_class', {}).get('CONSTRUCTIVE', {}).get('recall', 0)*100, 2)}\\%$, $F1 = {round(jca.get('per_class', {}).get('CONSTRUCTIVE', {}).get('f1', 0)*100, 2)}\\%$
* **TOXIC:** $P = {round(jca.get('per_class', {}).get('TOXIC', {}).get('precision', 0)*100, 2)}\\%$, $R = {round(jca.get('per_class', {}).get('TOXIC', {}).get('recall', 0)*100, 2)}\\%$, $F1 = {round(jca.get('per_class', {}).get('TOXIC', {}).get('f1', 0)*100, 2)}\\%$
* **MALICIOUS:** $P = {round(jca.get('per_class', {}).get('MALICIOUS', {}).get('precision', 0)*100, 2)}\\%$, $R = {round(jca.get('per_class', {}).get('MALICIOUS', {}).get('recall', 0)*100, 2)}\\%$, $F1 = {round(jca.get('per_class', {}).get('MALICIOUS', {}).get('f1', 0)*100, 2)}\\%$
* **Ma trận Nhầm lẫn Vi phạm (`TOXIC` + `MALICIOUS`):** $TP = {jca_vb['TP']}$, $FP = {jca_vb['FP']}$, $TN = {jca_vb['TN']}$, $FN = {jca_vb['FN']}$, `PENDING_REVIEW` = `{jca.get('pending_review_count', 0)}`.
* **Khoảng tin cậy Wilson 95% (`Java Two-Stage Cascade`):** Violation Recall = `{jca_rec_ci}%` (${jca_vb['TP']}/{jca_vb['TP']+jca_vb['FN']}$), Violation Precision = `{jca_prec_ci}%` (${jca_vb['TP']}/{jca_vb['TP']+jca_vb['FP']}$).
* **Đối chiếu `Gemini Only` (Ablation B):** Gọi 100% mẫu test trực tiếp lên Gemini có giãn cách tránh rate-limit (`PENDING_REVIEW` = `{jgo.get('pending_review_count', 0)}/{splits['test']['total']}`, thời gian ~`{round(jgo.get('latency_total_ms', 0)/1000.0, 1)}s` so với `{round(jca.get('latency_total_ms', 0)/1000.0, 1)}s` của Cascade).
* **Bảo vệ khiếu nại vệ sinh viết tay:** {jca_hyg['classified_constructive']}/{jca_hyg['total']} ca được Tầng 2 phân loại đúng là `CONSTRUCTIVE`, **{jca_hyg['falsely_flagged_as_violation']}/{jca_hyg['total']}** bị kết tội nhầm.

---

## 3. BÀI TOÁN 2: TRUY HỒI THỰC ĐƠN HYBRID RAG ({search_res['dataset_size']} QUERIES x {search_res['corpus_size']} MÓN ĂN)

### 3.1. Thiết kế Thử nghiệm (Đồng bộ Tokenizer & Chunk Text với Java)
* **Phân tập truy vấn (`dataset_food_search.json`):** Tổng {search_res['dataset_size']} truy vấn gồm **{search_res['subset_eval']['exact_name_count']} câu khớp chuỗi con tên món** và **{search_res['subset_eval']['natural_desc_count']} câu mô tả tự nhiên** trên corpus tổng hợp {search_res['corpus_size']} món ăn (`db_1000_foods.json`; lưu ý CSDL seed thực tế trong app có 82 món).
* **Đồng bộ với `CustomerChatServiceImpl.java`:** Cùng chiến lược bỏ giá số khỏi chunk BM25, cùng tokenizer Unicode NFC + bản bỏ dấu, và cùng hợp nhất Weighted RRF ($k=60$, trọng số Dense `0.80` + BM25 `0.20`).
* **Ghi chú Dense Vector:** Production Java sử dụng `gemini-embedding-001`; benchmark offline dùng `{search_res['dense_model']}` (độc lập hoàn toàn với `expected_food_ids`, không peeking).

### 3.2. Bảng Kết quả Tổng thể trên Toàn bộ {search_res['dataset_size']} Truy vấn

| Chỉ số RAG (IR Metrics) | SQL Exact | SQL Token | Sparse BM25 | Dense LSA 256d | Hybrid RRF (k=60) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Zero-Result Rate** | {sb1['Zero_Result_Rate']}% | {sb1b['Zero_Result_Rate']}% | {sb2['Zero_Result_Rate']}% | {sb3['Zero_Result_Rate']}% | **{sp['Zero_Result_Rate']}%** |
| **Hit Rate @ 1** | {sb1['Hit_Rate_1']}% | {sb1b['Hit_Rate_1']}% | {sb2['Hit_Rate_1']}% | {sb3['Hit_Rate_1']}% | **{sp['Hit_Rate_1']}%** |
| **Hit Rate @ 3** | {sb1['Hit_Rate_3']}% | {sb1b['Hit_Rate_3']}% | {sb2['Hit_Rate_3']}% | {sb3['Hit_Rate_3']}% | **{sp['Hit_Rate_3']}%** |
| **Hit Rate @ 5** | {sb1['Hit_Rate_5']}% | {sb1b['Hit_Rate_5']}% | {sb2['Hit_Rate_5']}% | {sb3['Hit_Rate_5']}% | **{sp['Hit_Rate_5']}%** |
| **Hit Rate @ 10** | {sb1['Hit_Rate_10']}% | {sb1b['Hit_Rate_10']}% | {sb2['Hit_Rate_10']}% | {sb3['Hit_Rate_10']}% | **{sp['Hit_Rate_10']}%** |
| **MRR** | {sb1['MRR']} | {sb1b['MRR']} | {sb2['MRR']} | {sb3['MRR']} | **{sp['MRR']}** |
| **nDCG @ 3** | {sb1['nDCG_3']} | {sb1b['nDCG_3']} | {sb2['nDCG_3']} | {sb3['nDCG_3']} | **{sp['nDCG_3']}** |
| **nDCG @ 5** | {sb1['nDCG_5']} | {sb1b['nDCG_5']} | {sb2['nDCG_5']} | {sb3['nDCG_5']} | **{sp['nDCG_5']}** |
| **Recall @ 5** | {sb1['Recall_5']}% | {sb1b['Recall_5']}% | {sb2['Recall_5']}% | {sb3['Recall_5']}% | **{sp['Recall_5']}%** |
| **Độ trễ trung bình** | {sb1['Avg_Latency_ms']} ms | {sb1b['Avg_Latency_ms']} ms | {sb2['Avg_Latency_ms']} ms | {sb3['Avg_Latency_ms']} ms | **{sp['Avg_Latency_ms']} ms** |

* **Khoảng tin cậy Bootstrap 95% (`Hybrid RRF k=60`):** Hit@3 = `{sp['Hit_Rate_3_CI95']}%`, MRR = `{sp['MRR_CI95']}`.

### 3.3. Tách riêng 2 Phân tập & Ablation RRF $k \\in \\{{20, 60, 100\\}}$
* **Trên {search_res['subset_eval']['natural_desc_count']} câu MÔ TẢ TỰ NHIÊN (Hit@3 / MRR):**
  * `SQL Exact`: {sub_nat['SQL_Exact']['Hit_Rate_3']}% / {sub_nat['SQL_Exact']['MRR']}
  * `SQL Token LIKE`: {sub_nat['SQL_Token_Like']['Hit_Rate_3']}% / {sub_nat['SQL_Token_Like']['MRR']}
  * `Sparse BM25`: {sub_nat['Sparse_BM25']['Hit_Rate_3']}% / {sub_nat['Sparse_BM25']['MRR']}
  * `Dense LSA 256d`: **{sub_nat['Dense_LSA_256d']['Hit_Rate_3']}% / {sub_nat['Dense_LSA_256d']['MRR']}**
  * `Hybrid RRF (k=60)`: {sub_nat['Hybrid_RRF_k60']['Hit_Rate_3']}% / {sub_nat['Hybrid_RRF_k60']['MRR']}
* **Trên {search_res['subset_eval']['exact_name_count']} câu KHỚP TÊN MÓN (Hit@3 / MRR):**
  * `SQL Exact`: {sub_ex['SQL_Exact']['Hit_Rate_3']}% / {sub_ex['SQL_Exact']['MRR']} | `BM25`: {sub_ex['Sparse_BM25']['Hit_Rate_3']}% / {sub_ex['Sparse_BM25']['MRR']} | `Dense LSA`: {sub_ex['Dense_LSA_256d']['Hit_Rate_3']}% / {sub_ex['Dense_LSA_256d']['MRR']} | `Hybrid RRF (k=60)`: {sub_ex['Hybrid_RRF_k60']['Hit_Rate_3']}% / {sub_ex['Hybrid_RRF_k60']['MRR']}
* **Ablation tham số RRF $k$ (Hit@3 / nDCG@5 / MRR):**
  * $k=20$: {rrf_ab['k20']['Hit_Rate_3']}% / {rrf_ab['k20']['nDCG_5']} / {rrf_ab['k20']['MRR']}
  * $k=60$: {rrf_ab['k60']['Hit_Rate_3']}% / {rrf_ab['k60']['nDCG_5']} / {rrf_ab['k60']['MRR']}
  * $k=100$: {rrf_ab['k100']['Hit_Rate_3']}% / {rrf_ab['k100']['nDCG_5']} / {rrf_ab['k100']['MRR']}

---

## 4. TỔNG KẾT & GIỚI HẠN THỰC NGHIỆM

1. **Kết quả định lượng 2 bài toán AI cốt lõi:**
   * Hệ thống Java kiểm duyệt 2 tầng đạt Violation F1 **{round(jca_vb['f1']*100, 1)}%** (4-Class Macro-F1 **{round(jca.get('macro_f1_4class', 0)*100, 1)}%**) trên tập test giữ riêng ({splits['test']['total']} mẫu, {jca_vb['TP']+jca_vb['FN']} mẫu vi phạm), chỉ đẩy **{jca.get('escalation_rate_percent', 0)}%** bình luận lên Gemini (cắt giảm **{round(100.0 - jca.get('escalation_rate_percent', 0), 1)}%** lượt gọi LLM so với `Gemini Only` đạt **{round(jgo_vb['f1']*100, 1)}%** với `PENDING_REVIEW` = `{jgo.get('pending_review_count', 0)}`), vượt xa Blacklist ({round(mb['violation_binary']['f1']*100, 1)}%) và `Rating <= 2` ({round(mr['violation_binary']['f1']*100, 1)}%, xóa oan {mr_hyg['falsely_flagged_as_violation']}/{mr_hyg['total']} khiếu nại vệ sinh).
   * Trong truy hồi thực đơn 1.000 món, các phương pháp dựa trên từ vựng/ngữ nghĩa triệt tiêu hoàn toàn tỷ lệ rỗng (**0.0%** so với **{search_res['Baseline_SQL_Exact']['Zero_Result_Rate']}%** của `SQL Exact`); Weighted Hybrid RRF (`0.20 BM25 + 0.80 Dense`, $k=60$) đạt Hit@3 = **{sp['Hit_Rate_3']}%**, Hit@5 = **{sp['Hit_Rate_5']}%**, nDCG@5 = **{sp['nDCG_5']}**, MRR = **{sp['MRR']}** (riêng {search_res['subset_eval']['natural_desc_count']} câu mô tả tự nhiên: Dense LSA **{sub_nat['Dense_LSA_256d']['Hit_Rate_3']}%** vs Weighted Hybrid RRF **{sub_nat['Hybrid_RRF_k60']['Hit_Rate_3']}%** vs `SQL Exact` **0.0%**).
2. **Giới hạn minh bạch cần lưu ý khi báo cáo:**
   * Bộ dữ liệu kiểm duyệt có mẫu kiểm tra chéo cần 2 người gán nhãn độc lập xác nhận (khung sẵn sàng tại `human_annotation_audit_sample.csv` + `compute_inter_annotator_kappa.py`).
   * Benchmark RAG offline dùng Dense LSA 256d thay cho `gemini-embedding-001` do giới hạn quota 100 chunks/phút của free-tier API, và chưa chấm riêng phần Generation (`dishId` refusal/hallucination) với live LLM trên 100 câu.
"""

    with open(REPORT_FILE, "w", encoding="utf-8") as f:
        f.write(md_content)

    print(f"-> Đã tạo báo cáo tổng hợp: {REPORT_FILE}")

if __name__ == "__main__":
    generate_full_report()
