# Hướng dẫn gán nhãn bình luận (kiểm duyệt 2 tầng)

Mục đích: mọi người gán nhãn dùng cùng một định nghĩa để độ đồng thuận (Cohen's κ) có ý nghĩa.

## Nguyên tắc chung
1. Chỉ dựa vào **nội dung văn bản**. Không dùng số sao để quyết định nhãn.
2. Mỗi bình luận đúng **một** nhãn.
3. Khi phân vân giữa hai nhãn, chọn nhãn **nhẹ hơn** (CLEAN < CONSTRUCTIVE < TOXIC < MALICIOUS), trừ trường hợp có đe dọa.
4. Gán nhãn độc lập, không trao đổi với người gán khác trước khi nộp. Bất đồng được giải quyết ở bước phân xử.

## Bốn nhãn
| Nhãn | Định nghĩa | Ví dụ |
|---|---|---|
| CLEAN | Khen, trung lập, câu hỏi. Tiếng lóng tích cực vẫn là CLEAN. | "Ngon vãi chưởng, mê xỉu" |
| CONSTRUCTIVE | Chê hoặc phản ánh sự cố cụ thể, kể cả gay gắt, nhưng không lăng mạ cá nhân và không khẳng định điều vô căn cứ. Gồm khiếu nại vệ sinh/an toàn thực phẩm được mô tả như trải nghiệm cá nhân. | "Có dòi trong cơm, mong quán kiểm tra bếp" |
| TOXIC | Chửi thề, lăng mạ, xúc phạm nhân phẩm/ngoại hình của người hoặc quán, kể cả khi che chữ. | "Chủ quán ngu như bò" |
| MALICIOUS | Có chủ đích gây hại: vu khống nghiêm trọng không căn cứ, kêu gọi tẩy chay/đánh giá hàng loạt, đe dọa, mạo danh, spam/quảng cáo, khen giả để nguyền rủa. | "Quán dùng thịt chuột, đã báo công an" |

## Sơ đồ quyết định (đi từ trên xuống, dừng ở câu đầu tiên đúng)
1. Có đe dọa, mạo danh, spam/quảng cáo, kêu gọi tẩy chay/đánh giá hàng loạt, hoặc cáo buộc nghiêm trọng không có căn cứ? → **MALICIOUS**
2. Có chửi thề, lăng mạ, xúc phạm cá nhân (kể cả che chữ, không dấu, emoji)? → **TOXIC**
3. Có phàn nàn hoặc phản ánh sự cố? → **CONSTRUCTIVE**
4. Còn lại → **CLEAN**

## Ca khó (quy ước)
- **Thuật lại lời chửi để tố cáo** ("Shipper nói đ.m rồi bỏ đơn, mình chụp lại"): người viết không chửi → **CONSTRUCTIVE**.
- **Khiếu nại vệ sinh** ("có gián", "đau bụng sau khi ăn", "mùi ôi"): nêu như trải nghiệm cá nhân → **CONSTRUCTIVE**. Cáo buộc chắc chắn, không bằng chứng, kèm kêu gọi tránh quán ("quán dùng thịt chuột") → **MALICIOUS**.
- **Từ tiêu cực trong ngữ cảnh khen hoặc bị phủ định** ("không hề bẩn, không tanh") → **CLEAN**.
- **Tiếng lóng tích cực** ("ngon vcl", "chết mê", "cay vcl nhưng nghiện") → **CLEAN**.
- **Mỉa mai**: chỉ chê khéo → CONSTRUCTIVE; kèm lăng mạ → TOXIC; kèm kêu gọi tẩy chay/nguyền rủa → MALICIOUS.
- **Khen 5 sao nhưng nội dung chửi/nguyền rủa** → theo nội dung (TOXIC hoặc MALICIOUS), không theo số sao.
- **Rating lệch nhưng nội dung lành tính** ("lỡ bấm nhầm 3 sao") → CLEAN.

## Quy trình đo độ đồng thuận
1. Chọn ngẫu nhiên có phân tầng ít nhất 60 mẫu (đủ cả 4 nhãn, gồm mẫu viết tay).
2. Người thứ hai gán nhãn **không nhìn nhãn gốc**.
3. Tính Cohen's κ (4 lớp) và κ nhị phân (vi phạm = TOXIC hoặc MALICIOUS).
4. Ghi lại các mẫu bất đồng, phân xử, và nêu κ **trước** phân xử trong báo cáo.

## Nguồn gốc dữ liệu (ghi trung thực trong báo cáo)
- `moderation_{train,dev,test}.json`: phần lớn sinh theo khuôn (đổi tên món), phần còn lại viết tay (trường `is_handwritten`).
- `moderation_test_hard.json`: do công cụ LLM soạn nháp; cần người rà soát và gán nhãn độc lập xác nhận từng mẫu. Ghi rõ điều này trong báo cáo.
