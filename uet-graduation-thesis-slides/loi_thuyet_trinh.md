# Lời thuyết trình (15 phút) và câu hỏi dự kiến

## Slide 1 – Bìa (0:15)
Em xin chào thầy cô. Em là Lê Quốc Anh, em xin trình bày khóa luận "Nghiên cứu và phát triển nền tảng thương mại điện tử F&B tích hợp quản trị thông minh" do thầy Mẫn Đức Chức hướng dẫn.

## Slide 2 – Bài toán (1:00)
Một nền tảng đặt đồ ăn nhiều nhà hàng phải làm tốt ba việc. Một là giao dịch đúng và an toàn: mã giảm giá có điều kiện, thanh toán thẻ, chủ quán này không được xem dữ liệu quán khác. Hai là vận hành tức thời: đơn mới phải báo ngay, kho nguyên liệu phải tự trừ và không được âm. Ba là quản trị thông minh: AI biến số liệu thành gợi ý hành động, và khách tìm món được bằng câu nói tự nhiên. Mục tiêu của em là xây dựng hệ thống full-stack hoàn chỉnh cho ba vai trò, và mỗi chức năng đều có kiểm chứng đo được.

## Slide 3 – Hệ thống (1:00)
Hệ thống gồm giao diện React 19, backend Spring Boot 3.4 có Spring Security và JWT, cơ sở dữ liệu MySQL 22 bảng. Hệ thống tích hợp Stripe cho thanh toán và Gemini cho phần AI. Có 3 vai trò là khách hàng, chủ nhà hàng và quản trị viên sàn, được mô tả bằng 11 ca sử dụng. Phần AI tách khỏi luồng giao dịch nên AI có lỗi thì khách vẫn đặt hàng bình thường.

## Slide 4 – Giao dịch an toàn (1:00)
Về phân quyền, em dùng JWT và RBAC, kiểm tra quyền sở hữu nhà hàng và chặn tự đăng ký quản trị viên. Mã giảm giá được kiểm tra ở cả hai đầu: máy chủ kiểm tra phạm vi, đơn tối thiểu và mức giảm không vượt 50% đơn tối thiểu, còn giao diện tự gỡ mã khi giỏ hàng không còn đủ điều kiện. Thanh toán Stripe xác thực chữ ký webhook, kiểm tra đúng chủ đơn và chỉ chuyển trạng thái PAID một lần.

## Slide 5 – Quản trị thông minh (1): thời gian thực và kho (1:30)
Khi khách đặt đơn, WebSocket báo ngay cho chủ quán kèm chuông. Hệ thống trừ kho nguyên liệu bằng một câu lệnh có điều kiện, sắp xếp ID nguyên liệu tăng dần để tránh khóa chéo. Khi nguyên liệu về 0, món tự động khóa; hủy đơn thì hoàn kho. Em kiểm chứng bằng thử nghiệm 100 luồng cùng đặt món khi chỉ còn 50 tồn kho: kết quả đúng 50 thành công, 50 bị từ chối, không deadlock, kho cuối bằng 0, tổng thời gian 141,92 ms trên MySQL thật.

## Slide 6 – Quản trị thông minh (2): AI Copilot (1:30)
AI Copilot hỏi đáp số liệu kinh doanh, gợi ý voucher theo giá trị đơn trung bình, gợi ý khóa món cạn nguyên liệu, và có chức năng kiểm duyệt bình luận gọi là AI Sentinel. AI chỉ tạo bản nháp, người dùng bấm xác nhận thì hệ thống mới ghi dữ liệu. Nếu hết hạn mức gọi API, hệ thống tự chuyển sang mô hình nhẹ rồi bộ quy tắc Java dùng số liệu thật. Với kiểm duyệt, hệ thống lọc nhanh tại chỗ và chỉ gửi ca nghi vấn lên Gemini, giảm 82,4% lượt gọi AI và không xóa oan khiếu nại vệ sinh nào trong 6 ca thử.

## Slide 7 – Hybrid RAG: phương pháp (1:30)
Khách thường nói "món nhẹ bụng" chứ không gõ đúng tên món. Tìm chuỗi chính xác sẽ thất bại. Em kết hợp hai nhánh: BM25 khớp từ khóa có trọng số và nhánh ngữ nghĩa dùng embedding, rồi hợp nhất bằng Weighted RRF với trọng số 0,20 và 0,80, k bằng 60, lấy Top 12. Kết quả đưa cho Gemini kèm bước kiểm tra: chỉ giữ mã món có thật trong cơ sở dữ liệu, nên chatbot không bịa món.

## Slide 8 – Hybrid RAG: kết quả (1:30)
Em đo trên 100 truy vấn và 1.000 món. Tìm chuỗi chính xác không tìm thấy gì ở 90% truy vấn, BM25 bỏ sót 2%, còn Hybrid không bỏ sót truy vấn nào. Ở nhóm 60 câu mô tả tự nhiên, Hybrid đạt Hit@3 là 91,7%. BM25 đạt Hit@3 toàn tập cao nhất, 92%, vì tên món tiếng Việt giàu từ khóa; Hybrid thắng ở độ bền khi khách diễn đạt khác từ vựng. Phép đo dùng mô hình ngữ nghĩa ngoại tuyến thay cho embedding thật, nên em coi đo lại bằng embedding thật là bước tiếp theo.

## Slide 9 – Kiểm chứng (1:00)
Hệ thống có 32 ca kiểm thử tự động trên 7 lớp, tất cả đạt, trong đó phân quyền và thanh toán chiếm nhiều ca nhất. Độ phủ mã JaCoCo toàn dự án là 34,0%; các lớp bảo mật và AI cốt lõi đạt từ 52,2% đến 100%. Độ trễ phát sóng WebSocket trung bình 0,72 ms, bắt tay WebSocket kèm JWT 78,69 ms.

## Slide 10 – Demo (3:30)
(Bám theo kịch bản trên slide. Nếu mạng hoặc Gemini lỗi, mở video quay sẵn.)

## Slide 11 – Kết luận (0:45)
Tóm lại, em xây dựng được nền tảng full-stack hoàn chỉnh với 32 ca kiểm thử đạt, không deadlock khi 100 luồng tranh kho, giảm 82,4% lượt gọi AI ở kiểm duyệt, và Hybrid RAG không bỏ sót truy vấn nào. Hạn chế là dữ liệu thử nghiệm tự xây dựng và RAG đo bằng mô hình ngữ nghĩa ngoại tuyến; hướng tiếp theo là đo lại bằng embedding thật. Em xin cảm ơn thầy cô.

---

# Câu hỏi hội đồng dễ hỏi (phần AI) và gợi ý trả lời

1. **Em có tự viết hết code không? ("vibe code")**
   Em dùng công cụ AI hỗ trợ lập trình (đã khai trong báo cáo). Em tự thiết kế yêu cầu, kiến trúc và phạm vi, tự chạy và kiểm tra kết quả bằng 32 ca kiểm thử, và em giải thích được các luồng chính: đăng nhập và phân quyền, đặt hàng và trừ kho, thanh toán Stripe, Copilot, Hybrid RAG.

2. **Công thức Tầng 1 của kiểm duyệt lấy ở đâu ra?**
   Đó là bộ lọc heuristic có chủ đích (luật ưu tiên cộng với độ giống n-gram), không phải mô hình học máy. Ngưỡng τ được chọn trên tập Dev theo mục tiêu Recall ≥ 0,95, rồi đo trên tập Test riêng. Em không tuyên bố đây là mô hình tối ưu.

3. **Vì sao chọn τ = 0,05 mà không phải 0,25?**
   0,05 là ngưỡng duy nhất đạt Recall ≥ 0,95 trên Dev. Trên Test, 0,05 cho Recall 75% và F1 85,7%; 0,25 chỉ được Recall 45% và F1 62,1%. Cái giá là gửi thêm 13,2% mẫu lên AI (17,6% so với 4,4%).

4. **Recall 75% có thấp không? Tập test chỉ có 20 mẫu vi phạm.**
   Đúng, 20 mẫu nên khoảng tin cậy rộng (Wilson 95% cho Recall là 53,1–88,8%); em đã nêu trong báo cáo. Điểm quan trọng là Precision 100% và không xóa oan khiếu nại vệ sinh nào. Bình luận độc hại bị lọt vẫn có thể xử lý bằng báo cáo thủ công của quản trị viên.

5. **Vì sao Hybrid không vượt BM25 trên Hit@3?**
   Trên bộ này tên và mô tả món tiếng Việt giàu từ khóa, đáp án chuẩn lại xác định bằng luật từ khóa, nên BM25 rất mạnh (92%). Hybrid hơn ở độ bền: 0,0% không tìm thấy và nhỉnh nhất ở nhóm câu mô tả tự nhiên (91,7% so với 90,0%, chỉ chênh một câu nên em không kết luận vượt trội). Phép đo dùng LSA ngoại tuyến, yếu hơn embedding thật của Google nên đã đánh giá thấp nhánh ngữ nghĩa.

6. **Trọng số 0,20/0,80 và k = 60 chọn thế nào?**
   k = 60 là giá trị chuẩn trong tài liệu RRF; em khảo sát k = 20, 60, 100 thấy kết quả ổn định. Trọng số 0,20/0,80 ưu tiên ngữ nghĩa vì sản phẩm dùng embedding thật; em chưa tối ưu lại trên bộ test mới để tránh chỉnh theo bộ test.

7. **Chatbot có thể bịa món không?**
   Không: câu trả lời chỉ giữ các mã món có thật trong Top 12 truy hồi từ cơ sở dữ liệu; mã không hợp lệ bị loại. Nếu ngoại tuyến thì dùng phương án dự phòng WSM phía khách.

8. **Chạy RAG bằng Python mà hệ thống viết bằng Java thì kết quả có đáng tin không?**
   Báo cáo nêu rõ phép đo RAG dùng bản Python tương đương thuật toán (BM25, RRF, cùng tham số), còn kiểm duyệt được đo trực tiếp trên mã Java. Em coi đây là một hạn chế và hướng tiếp theo là đo trực tiếp trên hệ thống với embedding thật.

9. **Độ phủ mã 34% có thấp không?**
   Đúng là mức tổng thể không cao. Em ưu tiên kiểm thử các luồng rủi ro cao: phân quyền, thanh toán, tranh chấp kho, router AI (các lớp lõi 52,2–100%). Mở rộng độ phủ cho các lớp còn lại là việc tiếp theo.

10. **Hệ thống có chạy được khi Gemini hết hạn mức không?**
    Có: điều tuyến 3 lớp tự chuyển sang mô hình nhẹ rồi bộ quy tắc Java dùng số liệu thật từ cơ sở dữ liệu; luồng đặt hàng không phụ thuộc AI.
