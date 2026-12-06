# BÁO CÁO KẾT QUẢ ĐÁNH GIÁ THỰC NGHIỆM HỆ THỐNG TRÍ TUỆ NHÂN TẠO & THUẬT TOÁN
**Đề tài:** Nghiên cứu và phát triển nền tảng thương mại điện tử F&B tích hợp quản trị thông minh  
**Mã đề tài:** 3408 • **Sinh viên:** Lê Quốc Anh (MSSV: 23020005)  
**Chuyên ngành:** Công nghệ thông tin - Trường Đại học Công nghệ (VNU-UET)  
**Ngày cập nhật thực nghiệm:** 04/12/2026

---

## 1. TỔNG QUAN BÀI TOÁN & PHẠM VI NGHIÊN CỨU

Hệ thống tập trung đánh giá định lượng 2 bài toán AI trọng tâm nơi các phương pháp truyền thống (`SQL LIKE`, `Rating <= 2`, `Blacklist Regex`) không đáp ứng được yêu cầu nghiệp vụ thực tế:

1. **Phân hệ Quản trị Sàn (Super Admin - AI Sentinel):** Kiểm duyệt bình luận độc hại theo kiến trúc **2-Stage Cascade** (Tầng 1 sàng lọc thuần văn bản không thiên vị số sao $\rightarrow$ Tầng 2 Gemini Batch Judge phân loại 4 nhãn `CLEAN`, `CONSTRUCTIVE`, `TOXIC`, `MALICIOUS`, bảo vệ khiếu nại vệ sinh thực phẩm thật và có trạng thái `PENDING_REVIEW`).
2. **Phân hệ Trợ lý Khách hàng (Customer - AI Concierge):** Truy hồi thực đơn ẩm thực theo ngữ cảnh tự nhiên và từ khóa qua kiến trúc **Weighted Hybrid RAG** (kết hợp Sparse BM25 với chỉ mục có dấu/bỏ dấu trọng số `0.20` và Dense Vector trọng số `0.80` qua Reciprocal Rank Fusion - RRF $k = 60$ trên kho 1.000 món ăn).

*(Ghi chú phạm vi: Các tác tử hỗ trợ quyết định vận hành khác trong `AiCopilotServiceImpl` như gợi ý tạo Voucher theo AOV hay tạm khóa món sắp hết nguyên liệu được kiểm chứng ở mức chức năng và Human-in-the-Loop, không đưa vào benchmark mô phỏng offline do việc đo hiệu quả kinh tế thực tế đòi hỏi A/B Testing trên lưu lượng đơn hàng thật.)*

---

## 2. BÀI TOÁN 1: KIỂM DUYỆT BÌNH LUẬN ĐỘC HẠI 2 TẦNG (ĐO TRỰC TIẾP TRÊN CODE JAVA)

### 2.1. Thiết kế Thử nghiệm & Chia Tập Không Rò Rỉ (Group-Split)
* **Phân chia dữ liệu theo `group_id` (Zero Data Leakage):**
  * **Train (311 mẫu):** `{'CONSTRUCTIVE': 91, 'CLEAN': 188, 'MALICIOUS': 12, 'TOXIC': 20}` (dùng để huấn luyện Python Baseline `TF-IDF + LogisticRegression`).
  * **Dev (198 mẫu):** `{'CLEAN': 125, 'CONSTRUCTIVE': 59, 'TOXIC': 9, 'MALICIOUS': 5}` (dùng để chọn ngưỡng Tầng 1 của Java sao cho Recall lớp vi phạm $\ge 0.95$; ngưỡng được chọn: **`0.05`**).
  * **Test giữ riêng (250 mẫu):** `{'CONSTRUCTIVE': 71, 'CLEAN': 159, 'MALICIOUS': 8, 'TOXIC': 12}` (chỉ dùng để báo cáo kết quả cuối; trong đó có **6 mẫu khiếu nại vệ sinh viết tay** hoàn toàn chưa từng thấy).
* **Lưu ý chế độ chạy:** Thử nghiệm Java Cascade chạy ở chế độ **Live Gemini 2.5 Flash (Tầng 2)** (kết quả đo trực tiếp từ `ModerationBenchmarkRunner.java` trên chính `AiCopilotServiceImpl.java`).

### 2.2. Bảng So sánh Baseline (Python) & Ablation Hệ thống Thật (Java) trên tập TEST (250 mẫu)

| Phương pháp | Tầng 1 Recall | % Leo Tầng 2 | Violation P | Violation R | Violation F1 | 4-Class Macro-F1 | Oan khiếu nại VS |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Baseline 1: Rating <= 2 (Python)** | - | - | 26.2% | 85.0% | 40.0% | 29.6% | 6/6 |
| **Baseline 2: Blacklist Regex (Python)** | - | - | 63.2% | 60.0% | 61.5% | 30.8% | 0/6 |
| **Baseline 3: TF-IDF + LR (Python)** | - | - | 55.6% | 100.0% | 71.4% | 76.5% | 0/6 |
| **Ablation A: Java Tier 1 Only** | 90.0% | 27.2% | 100.0% | 80.0% | 88.9% | 61.9% | 0/6 |
| **Ablation B: Java Gemini Only** | 100.0% | 100.0% | 100.0% | 100.0% | 100.0% | 100.0% | 0/6 |
| **Proposed: Java 2-Stage Cascade** | **90.0%** | **27.2%** | **100.0%** | **90.0%** | **94.7%** | **87.2%** | **0/6** |

### 2.3. Chi tiết từng lớp của `Java Two-Stage Cascade` trên TEST
* **CLEAN:** $P = 81.96\%$, $R = 100.0\%$, $F1 = 90.08\%$
* **CONSTRUCTIVE:** $P = 100.0\%$, $R = 53.52\%$, $F1 = 69.72\%$
* **TOXIC:** $P = 100.0\%$, $R = 91.67\%$, $F1 = 95.65\%$
* **MALICIOUS:** $P = 100.0\%$, $R = 87.5\%$, $F1 = 93.33\%$
* **Ma trận Nhầm lẫn Vi phạm (`TOXIC` + `MALICIOUS`):** $TP = 18$, $FP = 0$, $TN = 230$, $FN = 2$, `PENDING_REVIEW` = `0`.
* **Khoảng tin cậy Wilson 95% (`Java Two-Stage Cascade`):** Violation Recall = `[69.9, 97.2]%` ($18/20$), Violation Precision = `[82.4, 100.0]%` ($18/18$).
* **Đối chiếu `Gemini Only` (Ablation B):** Gọi 100% mẫu test trực tiếp lên Gemini có giãn cách tránh rate-limit (`PENDING_REVIEW` = `0/250`, thời gian ~`214.7s` so với `19.9s` của Cascade).
* **Bảo vệ khiếu nại vệ sinh viết tay:** 5/6 ca được Tầng 2 phân loại đúng là `CONSTRUCTIVE`, **0/6** bị kết tội nhầm.

---

## 3. BÀI TOÁN 2: TRUY HỒI THỰC ĐƠN HYBRID RAG (100 QUERIES x 1000 MÓN ĂN)

### 3.1. Thiết kế Thử nghiệm (Đồng bộ Tokenizer & Chunk Text với Java)
* **Phân tập truy vấn (`dataset_food_search.json`):** Tổng 100 truy vấn gồm **36 câu khớp chuỗi con tên món** và **64 câu mô tả tự nhiên** trên corpus tổng hợp 1000 món ăn (`db_1000_foods.json`; lưu ý CSDL seed thực tế trong app có 82 món).
* **Đồng bộ với `CustomerChatServiceImpl.java`:** Cùng chiến lược bỏ giá số khỏi chunk BM25, cùng tokenizer Unicode NFC + bản bỏ dấu, và cùng hợp nhất Weighted RRF ($k=60$, trọng số Dense `0.80` + BM25 `0.20`).
* **Ghi chú Dense Vector:** Production Java sử dụng `gemini-embedding-001`; benchmark offline dùng `TruncatedSVD_256d_LSA (zero peeking, synced tokenizer/chunk)` (độc lập hoàn toàn với `expected_food_ids`, không peeking).

### 3.2. Bảng Kết quả Tổng thể trên Toàn bộ 100 Truy vấn

| Chỉ số RAG (IR Metrics) | SQL Exact | SQL Token | Sparse BM25 | Dense LSA 256d | Hybrid RRF (k=60) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Zero-Result Rate** | 64.0% | 0.0% | 0.0% | 0.0% | **0.0%** |
| **Hit Rate @ 1** | 36.0% | 90.0% | 96.0% | 98.0% | **98.0%** |
| **Hit Rate @ 3** | 36.0% | 95.0% | 100.0% | 99.0% | **99.0%** |
| **Hit Rate @ 5** | 36.0% | 99.0% | 100.0% | 100.0% | **100.0%** |
| **Hit Rate @ 10** | 36.0% | 99.0% | 100.0% | 100.0% | **100.0%** |
| **MRR** | 0.36 | 0.932 | 0.977 | 0.988 | **0.988** |
| **nDCG @ 3** | 0.335 | 0.787 | 0.904 | 0.931 | **0.931** |
| **nDCG @ 5** | 0.324 | 0.765 | 0.891 | 0.922 | **0.916** |
| **Recall @ 5** | 31.3% | 74.8% | 87.9% | 91.1% | **90.3%** |
| **Độ trễ trung bình** | 0.19 ms | 16.94 ms | 11.29 ms | 17.48 ms | **32.2 ms** |

* **Khoảng tin cậy Bootstrap 95% (`Hybrid RRF k=60`):** Hit@3 = `[97.0, 100.0]%`, MRR = `[0.968, 1.0]`.

### 3.3. Tách riêng 2 Phân tập & Ablation RRF $k \in \{20, 60, 100\}$
* **Trên 64 câu MÔ TẢ TỰ NHIÊN (Hit@3 / MRR):**
  * `SQL Exact`: 0.0% / 0.0
  * `SQL Token LIKE`: 93.8% / 0.942
  * `Sparse BM25`: 100.0% / 0.971
  * `Dense LSA 256d`: **98.4% / 0.98**
  * `Hybrid RRF (k=60)`: 98.4% / 0.98
* **Trên 36 câu KHỚP TÊN MÓN (Hit@3 / MRR):**
  * `SQL Exact`: 100.0% / 1.0 | `BM25`: 100.0% / 0.986 | `Dense LSA`: 100.0% / 1.0 | `Hybrid RRF (k=60)`: 100.0% / 1.0
* **Ablation tham số RRF $k$ (Hit@3 / nDCG@5 / MRR):**
  * $k=20$: 99.0% / 0.919 / 0.988
  * $k=60$: 99.0% / 0.916 / 0.988
  * $k=100$: 99.0% / 0.916 / 0.988

---

## 4. TỔNG KẾT & GIỚI HẠN THỰC NGHIỆM

1. **Kết quả định lượng 2 bài toán AI cốt lõi:**
   * Hệ thống Java kiểm duyệt 2 tầng đạt Violation F1 **94.7%** (4-Class Macro-F1 **87.2%**) trên tập test giữ riêng (250 mẫu, 20 mẫu vi phạm), chỉ đẩy **27.2%** bình luận lên Gemini (cắt giảm **72.8%** lượt gọi LLM so với `Gemini Only` đạt **100.0%** với `PENDING_REVIEW` = `0`), vượt xa Blacklist (61.5%) và `Rating <= 2` (40.0%, xóa oan 6/6 khiếu nại vệ sinh).
   * Trong truy hồi thực đơn 1.000 món, các phương pháp dựa trên từ vựng/ngữ nghĩa triệt tiêu hoàn toàn tỷ lệ rỗng (**0.0%** so với **54.0%** của `SQL Exact`); Weighted Hybrid RRF (`0.20 BM25 + 0.80 Dense`, $k=60$) đạt Hit@3 = **99.0%**, Hit@5 = **100.0%**, nDCG@5 = **0.916**, MRR = **0.988** (riêng 54 câu mô tả tự nhiên: Dense LSA **98.4%** vs Weighted Hybrid RRF **98.4%** vs `SQL Exact` **0.0%**).
2. **Giới hạn minh bạch cần lưu ý khi báo cáo:**
   * Bộ dữ liệu kiểm duyệt có mẫu kiểm tra chéo cần 2 người gán nhãn độc lập xác nhận (khung sẵn sàng tại `human_annotation_audit_sample.csv` + `compute_inter_annotator_kappa.py`).
   * Benchmark RAG offline dùng Dense LSA 256d thay cho `gemini-embedding-001` do giới hạn quota 100 chunks/phút của free-tier API, và chưa chấm riêng phần Generation (`dishId` refusal/hallucination) với live LLM trên 100 câu.
