# ĐẠI HỌC QUỐC GIA HÀ NỘI  
# TRƯỜNG ĐẠI HỌC CÔNG NGHỆ

---

<br/>

### **KHÓA LUẬN TỐT NGHIỆP ĐẠI HỌC HỆ CHÍNH QUY**
**Ngành:** Công nghệ thông tin

<br/>

# NGHIÊN CỨU VÀ PHÁT TRIỂN NỀN TẢNG THƯƠNG MẠI ĐIỆN TỬ F&B TÍCH HỢP QUẢN TRỊ THÔNG MINH

<br/>

**Sinh viên thực hiện:** Lê Quốc Anh  
**Mã số sinh viên:** 23020005  
**Mã đề tài:** 3408  
**Khóa:** QH-2022-I/CQ  
**Cán bộ hướng dẫn:** TS. Mẫn Đức Chức  

<br/>

**HÀ NỘI -- 2026**

---

\newpage

## LỜI CAM ĐOAN

Tôi xin cam đoan rằng toàn bộ nội dung, số liệu và kết quả nghiên cứu, phát triển được trình bày trong khóa luận tốt nghiệp này với đề tài **"Nghiên cứu và phát triển nền tảng thương mại điện tử F&B tích hợp quản trị thông minh"** là công trình học tập, nghiên cứu và xây dựng thực tế của chính bản thân tôi, dưới sự hướng dẫn khoa học tận tâm của **TS. Mẫn Đức Chức**.

Mọi số liệu khảo sát, bảng biểu đặc tả, sơ đồ kiến trúc, mã nguồn lập trình và các kết quả kiểm thử thực nghiệm được trình bày trong tài liệu này đều do tôi tự phân tích, thiết kế, hiện thực hóa và thu thập một cách độc lập từ dự án mã nguồn thực tế. Các tài liệu, công trình nghiên cứu và tài nguyên tham khảo từ các tác giả khác đều đã được trích dẫn, ghi nhận xuất xứ đầy đủ và hợp pháp tại danh mục Tài liệu tham khảo theo đúng quy định học thuật của Trường Đại học Công nghệ -- Đại học Quốc gia Hà Nội.

Tôi xin chịu hoàn toàn trách nhiệm trước Hội đồng chấm khóa luận và Nhà trường về tính nguyên bản và sự trung thực của khóa luận này.

<br/>

*Hà Nội, tháng 12 năm 2026*  
**Sinh viên thực hiện**  
*(Ký và ghi rõ họ tên)*  

<br/>

**Lê Quốc Anh**

---

\newpage

## LỜI CẢM ƠN

Để hoàn thành khóa luận tốt nghiệp này và khép lại chặng đường học tập ý nghĩa tại giảng đường đại học, em xin được bày tỏ lòng biết ơn sâu sắc và chân thành nhất tới những cá nhân và tập thể đã luôn đồng hành, dìu dắt và giúp đỡ em trong suốt thời gian qua.

Trước hết, em xin gửi lời tri ân sâu sắc nhất tới thầy giáo **TS. Mẫn Đức Chức**, người đã trực tiếp định hướng, gợi mở đề tài, dành nhiều thời gian quý báu để theo sát quá trình nghiên cứu, chỉ bảo và đưa ra những đóng góp chuyên môn vô cùng sâu sắc, thiết thực giúp em từng bước hoàn thiện hệ thống phần mềm cũng như bản báo cáo này.

Em cũng xin trân trọng gửi lời cảm ơn tới toàn thể các thầy cô giáo Khoa Công nghệ Thông tin, Trường Đại học Công nghệ -- Đại học Quốc gia Hà Nội, những người đã truyền dạy cho em những nền tảng kiến thức chuyên môn vững chắc, tư duy kỹ thuật khoa học và tinh thần học hỏi không ngừng trong suốt các năm học vừa qua.

Cuối cùng, em xin dành tình cảm biết ơn vô hạn tới gia đình, cha mẹ và bạn bè thân thiết. Gia đình luôn là điểm tựa tinh thần vững chắc, nguồn động viên to lớn giúp em vượt qua mọi áp lực, thử thách trong học tập và cuộc sống để hoàn thành trọn vẹn khóa luận tốt nghiệp này.

<br/>

*Hà Nội, tháng 12 năm 2026*  
**Lê Quốc Anh**

---

\newpage

## TÓM TẮT KHÓA LUẬN

Trong bối cảnh thương mại điện tử phát triển mạnh mẽ, ngành dịch vụ ăn uống và ẩm thực (F&B) đang đẩy nhanh quá trình chuyển đổi số. Các nền tảng đặt đồ ăn trực tuyến (Food Delivery Platforms) đóng vai trò kết nối trực tiếp giữa khách hàng có nhu cầu đa dạng với mạng lưới nhà hàng đối tác. Tuy nhiên, việc xây dựng một hệ thống phân phối ẩm thực đa bên (Multi-tenant Platform) hoàn chỉnh đòi hỏi giải quyết đồng thời nhiều bài toán kỹ thuật: phân quyền truy cập đa tầng và chống truy cập chéo dữ liệu giữa các nhà hàng (truy cập chéo nhà hàng), tích hợp cổng thanh toán trực tuyến an toàn, kiểm soát ràng buộc khuyến mãi tránh sai số biên, đồng thời giảm độ trễ điều phối đơn hàng thời gian thực và hỗ trợ ra quyết định vận hành từ dữ liệu kinh doanh.

Khóa luận này theo hướng kỹ nghệ hệ thống phần mềm (kỹ thuật hệ thống đầu cuối), tập trung thiết kế và phát triển hệ thống **"Online Food Ordering"** -- một nền tảng web Full-Stack phục vụ đặt và quản lý đồ ăn trực tuyến tích hợp các mô-đun AI ứng dụng:
* **Phía Backend:** Được xây dựng trên nền tảng Java 17 và Spring Boot 3.4.0. Hệ thống hiện thực cơ chế xác thực phi trạng thái (Stateless Authentication) thông qua Spring Security và JSON Web Token (JWT), hỗ trợ duyệt thực đơn cho khách vãng lai (Guest Browsing), đồng thời bổ sung dịch vụ `AdminAuthorizationService` thực thi kiểm soát truy cập theo vai trò (RBAC) và xác minh quyền sở hữu tài nguyên nhằm ngăn chặn leo thang đặc quyền (`ROLE_ADMIN`) và lỗ hổng truy cập chéo nhà hàng chéo nhà hàng. Cơ sở dữ liệu quan hệ MySQL 8.x (`anh_food_yt`) được quản trị qua Spring Data JPA và Hibernate ORM gồm 21 thực thể theo chuẩn 3NF kèm một số trường tính sẵn (dữ liệu mẫu chạy cục bộ gồm 16 nhà hàng tại Hà Nội, TP.HCM, Quảng Nam và 82 món ăn khởi tạo, bên cạnh tập ngữ liệu thử nghiệm truy hồi 1.000 món ăn), bảo đảm tính toàn vẹn giao dịch ACID.
* **Động cơ khuyến mãi & Đồng bộ Sự kiện:** Triển khai cơ chế tính mã giảm giá linh hoạt (theo tỷ lệ phần trăm hoặc số tiền cố định) có kiểm tra ngưỡng đơn tối thiểu, xử lý an toàn biên (Null-safe Bounds Checking) ở Backend, tự động gỡ mã (Auto-removal) ở Frontend khi tổng tiền giảm dưới ngưỡng, và đồng bộ mã ưu đãi từ sự kiện khuyến mãi (`Events` $\to$ `Coupon`).
* **Thanh toán Đa phương thức (Stripe Checkout & COD) kèm Biên nhận/Hóa đơn Điện tử:** Hỗ trợ song song thanh toán thẻ qua Stripe Checkout Session (giảm phạm vi tuân thủ PCI DSS nhờ ủy thác cho Stripe, xác thực chữ ký Stripe Webhook và bảo vệ endpoint `complete-payment` bằng JWT + kiểm tra chủ đơn + đối soát trạng thái phiên Stripe) và thanh toán tiền mặt (COD), đi kèm máy trạng thái đơn hàng (bộ kiểm tra trạng thái đơn hàng), tác vụ tự động hủy đơn Stripe quá hạn (`OrderExpirationJob`) và xuất biên nhận/hóa đơn điện tử dạng xem và in.
* **Truyền thông đơn hàng thời gian thực qua WebSocket:** Khắc phục độ trễ thăm dò của HTTP Polling bằng kênh WebSocket hai chiều (`/ws/orders`) kết hợp bộ lọc xác thực JWT tại bước bắt tay (`WebSocketJwtHandshakeInterceptor`) và kiểm tra quyền sở hữu nhà hàng, phát sóng tức thời đơn hàng mới kèm chuông báo 3 âm sắc qua Web Audio API.
* **Phân hệ AI Hỗ trợ Vận hành Đa vai trò, Điều tuyến Đa mô hình, Kiểm duyệt 2 bước & Tìm kiếm Kết hợp:** Tích hợp bộ điều tuyến `GeminiModelRouter` (`gemini-2.5-flash` chính, tự động chuyển sang `gemini-3.5-flash-lite` theo cơ chế cooldown khi gặp HTTP 429/503) kết hợp bộ quy tắc dự phòng viết bằng Java hoạt động ngoại tuyến. Hệ thống tách thẻ hành động có cấu trúc (`<<<AGENT_ACTION>>>`), ẩn SĐT/email cá nhân và xóa thẻ giả chống chèn lệnh đánh lừa AI (`sanitizeReviewSnippet`), giới hạn mức giảm giá tối đa ($\le 50\%$ đơn tối thiểu) và xác thực lại với CSDL trước khi quản trị viên xác nhận. Phía khách hàng tích hợp **AI Concierge** sử dụng **Weighted Hybrid RAG (0,20 BM25 + 0,80 Dense Vector qua Reciprocal Rank Fusion $k=60$)**, đồng bộ làm mới/xóa vector cache khi thực đơn thay đổi, bắt buộc dùng mã món thật từ CSDL và có tầng dự phòng xếp hạng trọng số (**WSM**) ở Client.
* **Quản lý Kho nguyên liệu Nguyên tử (Atomic Inventory Tracking):** Định lượng tồn kho (`quantity`), đơn vị đo (`unit`) và ngưỡng cảnh báo (`minThreshold`); sắp xếp thứ tự khóa bằng `TreeMap` tránh deadlock và khấu trừ nguyên tử qua truy vấn SQL có điều kiện (`atomicDepleteStock`), tự động hoàn trả khi hủy đơn, tự khóa món cạn kho và lưu vết `InventoryLog`.
* **Phía Frontend:** Phát triển bằng React 19 và Vite 8, quản lý trạng thái tập trung qua Redux Toolkit và Redux Thunk trên giao diện Dark Mode, lưới khám phá nhà hàng 4 cột, carousel món ăn, đánh giá theo món/nhà hàng và thanh điều hướng phân quyền ẩn giỏ hàng/tìm kiếm với tài khoản quản trị.

Kết quả triển khai và kiểm chứng cho thấy toàn bộ **32/32 ca kiểm thử tự động mặc định** trên 7 lớp test Maven (độ phủ JaCoCo toàn cục **35,7%** dòng lệnh; 2 runner điều kiện tách riêng đạt 2/2 PASS) đạt trạng thái PASS, đồng thời đo đạc trực tiếp trên Embedded Tomcat + MySQL InnoDB thật cho thấy tranh chấp 100 luồng trừ 50 đơn vị tồn kho đạt **50 thành công, 50 bị từ chối, tồn kho cuối bằng 0** trong **141,92 ms**. Trên hai bài toán AI kiểm chứng khả thi: cơ chế kiểm duyệt 2 tầng trên tập Test 250 mẫu (20 mẫu vi phạm) đạt **Violation $F_1 = 94,7\%$**, **Macro-$F_1 = 87,2\%$**, **0/6** ca xóa oan khiếu nại vệ sinh và giảm **72,8%** số mẫu gửi LLM (đánh đổi 5,3 điểm $F_1$ so với *Gemini Only* đạt 100,0%); phân hệ Weighted Hybrid RAG trên kho 1.000 món ăn (dùng vector đại diện ngoại tuyến **Dense LSA 256d** thay cho `gemini-embedding-001`) đạt **0,0% Zero-Result**, **Hit@3 = 99,0%**, **MRR = 0,988** và **nDCG@5 = 0,916** (đo ngoại tuyến bằng LSA; bộ câu hỏi thử nghiệm còn đơn giản nên các phương pháp đều đạt trên 99% (Hit@5), chủ yếu để kiểm tra luồng tìm kiếm chạy đúng).

**Từ khóa:** Online Food Ordering, Spring Boot 3, React 19, JWT & RBAC, Redux Toolkit, Stripe Payment Gateway, WebSocket Real-time, AI Decision Support Copilot, Two-Stage Content Moderation, Weighted Hybrid RAG (BM25 + RRF), Weighted Sum Fallback, Atomic Inventory, MySQL.

---

\newpage

## DANH MỤC TỪ VIẾT TẮT VÀ THUẬT NGỮ

| Ký hiệu | Tên tiếng Anh đầy đủ | Ý nghĩa tiếng Việt |
| :--- | :--- | :--- |
| **API** | Application Programming Interface | Giao diện lập trình ứng dụng |
| **JWT** | JSON Web Token | Mã thông báo định dạng JSON dùng để xác thực |
| **REST** | Representational State Transfer | Phong cách kiến trúc phần mềm hướng tài nguyên |
| **ORM** | Object-Relational Mapping | Ánh xạ đối tượng sang cơ sở dữ liệu quan hệ |
| **JPA** | Jakarta/Java Persistence API | Chuẩn giao tiếp lưu trữ dữ liệu trong hệ sinh thái Java |
| **SPA** | Single Page Application | Ứng dụng web hiển thị động trên một trang đơn |
| **DOM** | Document Object Model | Mô hình đối tượng tài liệu giao diện web |
| **ACID** | Atomicity, Consistency, Isolation, Durability | Bốn thuộc tính toàn vẹn của giao dịch cơ sở dữ liệu |
| **RDBMS** | Relational Database Management System | Hệ quản trị cơ sở dữ liệu quan hệ |
| **SDK** | Software Development Kit | Bộ công cụ phát triển phần mềm |
| **WS** | WebSocket Protocol | Giao thức truyền thông hai chiều thời gian thực |
| **LLM** | Large Language Model | Mô hình ngôn ngữ lớn trí tuệ nhân tạo |
| **RAG** | Retrieval-Augmented Generation | Kỹ thuật truy xuất ngữ cảnh tăng cường cho trợ lý AI |
| **BM25** | Best Matching 25 | Thuật toán xếp hạng truy hồi từ khóa thưa theo xác suất |
| **RRF** | Reciprocal Rank Fusion | Thuật toán hợp nhất đa bảng xếp hạng nghịch đảo thứ hạng |
| **WSM** | Weighted Sum Model | Mô hình xếp hạng tổng trọng số đa tiêu chí |
| **RBAC** | Role-Based Access Control | Kiểm soát truy cập dựa trên vai trò |
| **truy cập chéo nhà hàng** | Insecure Direct Object Reference | Lỗ hổng tham chiếu trực tiếp đối tượng thiếu kiểm tra quyền |
| **DSS** | Decision Support System | Hệ thống hỗ trợ ra quyết định kinh doanh |
| **AOV** | Average Order Value | Giá trị đơn hàng trung bình |
| **nDCG** | Normalized Discounted Cumulative Gain | Độ đo chất lượng xếp hạng có trọng số vị trí |
| **COD** | Cash On Delivery | Phương thức thanh toán tiền mặt khi nhận hàng |
| **GMV** | Gross Merchandise Value | Tổng giá trị giao dịch hàng hóa trên toàn sàn |
| **CSAT** | Customer Satisfaction Score | Chỉ số đo lường mức độ hài lòng của khách hàng |
| **FIFO** | First In, First Out | Phương pháp quản lý kho nhập trước xuất trước |
| **CORS** | Cross-Origin Resource Sharing | Cơ chế chia sẻ tài nguyên giữa các nguồn khác nhau |
| **PCI DSS** | Payment Card Industry Data Security Standard | Tiêu chuẩn an ninh dữ liệu thẻ thanh toán quốc tế |
| **MUI** | Material-UI | Thư viện thành phần giao diện người dùng cho React |
| **UI/UX** | User Interface / User Experience | Giao diện người dùng / Trải nghiệm người dùng |
| **IoC/DI** | Inversion of Control / Dependency Injection | Đảo ngược quyền điều khiển / Tiêm phụ thuộc |
| **DTO** | Data Transfer Object | Đối tượng vận chuyển dữ liệu giữa các tầng kiến trúc |

---

\newpage

# CHƯƠNG 1. GIỚI THIỆU

## 1.1. Đặt vấn đề và Tính cấp thiết của đề tài
Trong những năm gần đây, cuộc cách mạng công nghiệp lần thứ tư và làn sóng chuyển đổi số toàn diện đã tác động sâu sắc đến mọi lĩnh vực đời sống kinh tế -- xã hội. Đặc biệt, lĩnh vực kinh doanh dịch vụ ăn uống và ẩm thực (Food and Beverage -- F&B) đã chứng kiến sự biến chuyển mạnh mẽ trong thói quen tiêu dùng của cộng đồng. Sự phổ cập của điện thoại thông minh cùng với sự phát triển của hạ tầng Internet băng rộng đã hình thành nên thói quen tìm kiếm món ăn, đặt mua và thanh toán trực tuyến thay vì dùng bữa trực tiếp tại hàng quán truyền thống.

Nhu cầu này đòi hỏi sự ra đời của các nền tảng công nghệ đặt món trực tuyến (Online Food Ordering Systems) với khả năng kết nối đa chiều giữa:
1. **Khách hàng (Consumers):** Những người luôn mong muốn trải nghiệm giao diện trực quan, phong phú, có khả năng tìm kiếm nhanh chóng, lọc món ăn theo vùng miền, sở thích ăn uống cá nhân hóa, tùy chỉnh các thành phần nguyên liệu món ăn (mức độ cay, đồ ăn kèm), dễ dàng áp dụng các mã giảm giá tiết kiệm chi phí và thực hiện thanh toán an toàn, bảo mật cao.
2. **Chủ kinh doanh nhà hàng (Restaurant Owners):** Những người cần một bộ công cụ số chuyên nghiệp để quản lý thông tin thương hiệu, kiểm soát thực đơn, thiết lập danh mục món ăn, theo dõi số lượng tồn kho của nguyên liệu chế biến, giám sát đơn đặt hàng của thực khách theo thời gian thực và triển khai các chương trình sự kiện tiếp thị độc quyền.
3. **Nhà quản trị nền tảng (Platform Administrators):** Những người chịu trách nhiệm giám sát toàn bộ hoạt động của sàn thương mại điện tử ẩm thực, phê duyệt và loại bỏ nhà hàng vi phạm, kiểm duyệt các nội dung đánh giá độc hại để bảo vệ môi trường văn hóa số, phát hành các mã ưu đãi khuyến mãi quy mô toàn sàn và theo dõi biểu đồ tăng trưởng doanh thu tổng thể.

Tuy nhiên, việc nghiên cứu và triển khai một hệ thống phân phối ẩm thực hoàn chỉnh trong thực tế đặt ra nhiều bài toán kỹ thuật phức tạp:
* **Tính toàn vẹn và xung đột nghiệp vụ trong giỏ hàng và khuyến mãi:** Khi một đơn hàng có sự tham gia của các mã giảm giá có điều kiện ràng buộc khắt khe (ví dụ: giá trị đơn tối thiểu, giới hạn theo tỷ lệ phần trăm hoặc theo số tiền mặt cố định), hệ thống cần đảm bảo tính toán chính xác và nhất quán. Hiện tượng gian lận ưu đãi hoặc các lỗi biên phần mềm (như việc khách hàng cố tình giảm số lượng món sau khi đã áp mã để trục lợi, hoặc lỗi tính toán ra số tiền âm) là nguy cơ trực tiếp gây thất thoát tài chính cho nhà bán hàng.
* **An toàn bảo mật thanh toán số:** Việc thanh toán bằng thẻ tín dụng quốc tế đòi hỏi sự tuân thủ nghiêm ngặt các tiêu chuẩn an ninh thanh toán (tiêu chuẩn PCI DSS). Việc lưu trữ trực tiếp số thẻ tín dụng trên hệ thống máy chủ ứng dụng thông thường tiềm ẩn rủi ro rò rỉ dữ liệu nghiêm trọng. Do đó, việc tích hợp giải pháp thanh toán trung gian quốc tế đạt chứng chỉ bảo mật cao cấp (như Stripe Checkout) thông qua cơ chế mã hóa token và xử lý chuyển hướng phiên là một yêu cầu cấp bách.
* **Kiến trúc phân quyền và bảo mật dữ liệu người dùng:** Ứng dụng quản trị kết hợp thương mại đòi hỏi sự phân tách rõ ràng giữa các phân hệ chức năng. Việc lơ là kiểm soát phân quyền ở tầng máy chủ (API Endpoints) có thể dẫn tới việc người dùng bình thường tự nâng quyền lên Quản trị viên (Privilege Escalation), gây nguy hại tới toàn bộ hệ thống.
* **Độ trễ thông tin trong điều phối đơn hàng và hạn chế của HTTP Polling:** Trong môi trường F&B với áp lực thời gian phục vụ tính bằng phút, việc phụ thuộc vào cơ chế kéo dữ liệu định kỳ (HTTP Polling) truyền thống khiến máy chủ chịu tải vô ích và gây trễ tiếp nhận đơn hàng. Việc ứng dụng giao thức truyền thông hai chiều thời gian thực (Full-duplex WebSocket) với chuông cảnh báo tương tác là đòi hỏi bắt buộc để đảm bảo tốc độ điều phối đơn hàng tức thời.
* **Khoảng trống trong hỗ trợ ra quyết định thông minh và quản lý tồn kho nguyên liệu:** Đa phần các hệ thống quản trị F&B hiện nay chỉ dừng lại ở việc lưu trữ dữ liệu thô mà chưa tận dụng được sức mạnh của Trí tuệ nhân tạo (AI/LLM) để biến dữ liệu thành tri thức hành động (Business Insights). Chủ nhà hàng thường lúng túng trong việc phân tích món ăn bán chạy/ế ẩm, dự báo nguyên liệu thiếu hụt hoặc thiết lập chiến lược khuyến mãi. Song song đó, việc thiếu cơ chế định lượng và tự động khấu trừ kho nguyên liệu theo từng món ăn đặt mua dễ dẫn đến thất thoát hoặc đứt gãy khâu chuẩn bị bếp.

Xuất phát từ những đòi hỏi thực tiễn và thách thức công nghệ trên, đề tài khóa luận **"Nghiên cứu và phát triển nền tảng thương mại điện tử F&B tích hợp quản trị thông minh"** được thực hiện nhằm đề xuất và triển khai một giải pháp công nghệ toàn diện, an toàn và hiện đại.

## 1.2. Mục tiêu nghiên cứu
Khóa luận được triển khai theo hướng kỹ nghệ hệ thống phần mềm hoàn chỉnh (kỹ thuật hệ thống đầu cuối) tích hợp các mô-đun AI ứng dụng, hướng tới các mục tiêu cụ thể sau:
1. **Xây dựng kiến trúc phần mềm Full-Stack phân tầng:** Hiện thực mô hình Client-Server phân tầng, kiến trúc RESTful API phi trạng thái (Stateless), cơ chế tiêm phụ thuộc (IoC/DI) của Spring Boot 3 và quản lý trạng thái tập trung trong React 19.
2. **Thiết kế hệ thống phân quyền đa tầng, chống truy cập chéo nhà hàng và duyệt mở (Guest Browsing):** Hiện thực hóa xác thực JWT kết hợp Spring Security và băm mật khẩu BCrypt; chặn đăng ký trái phép quyền Admin ngay từ tầng Controller; triển khai lớp kiểm tra quyền sở hữu tài nguyên (`AdminAuthorizationService`) chặn truy cập chéo dữ liệu giữa các nhà hàng (truy cập chéo nhà hàng); đồng thời thiết kế `JwtTokenValidator` theo hướng an toàn cho khách vãng lai để khách vãng lai (Guest) tự do duyệt nhà hàng, tìm món và hỏi Chatbot.
3. **Phát triển Động cơ kiểm soát mã giảm giá (Coupon Constraint Engine) & Đồng bộ Sự kiện:** Hiện thực kiểm tra tính hợp lệ của mã khuyến mãi hai cấp độ (mã riêng nhà hàng và mã toàn sàn), tự động gỡ mã ở giao diện khi giỏ hàng giảm dưới ngưỡng tối thiểu, kiểm tra an toàn biên (Null-safe Bounds Checking) ở máy chủ và đồng bộ mã ưu đãi khi Chủ quán tạo sự kiện (`Events` $\to$ `Coupon`).
4. **Tích hợp Thanh toán Đa phương thức (Stripe Checkout & COD) kèm Máy trạng thái Đơn hàng:** Kết nối Stripe Checkout Session với Stripe Java SDK, xác thực chữ ký Webhook (`Stripe-Signature`), bảo vệ endpoint `complete-payment` bằng JWT + kiểm tra chủ đơn + đối soát phiên thanh toán Stripe, hỗ trợ song song COD, tự động hủy đơn Stripe quá hạn (`OrderExpirationJob`) và cài đặt bộ lọc chuyển trạng thái đơn hàng (bộ kiểm tra trạng thái đơn hàng).
5. **Hiện thực hóa truyền thông đơn hàng thời gian thực (Real-time WebSocket Alerts):** Xây dựng kênh liên lạc hai chiều qua Spring WebSocket có xác thực JWT ngay tại bước bắt tay và kiểm tra quyền sở hữu nhà hàng, kết hợp bộ tổng hợp âm thanh Web Audio API giúp chủ quán nhận thông báo đơn mới tức thời.
6. **Phát triển Trợ lý AI Copilot Đa vai trò, Điều tuyến Đa mô hình, Kiểm duyệt 2 bước & Chatbot Tìm kiếm Kết hợp:** Xây dựng bộ điều tuyến `GeminiModelRouter` dùng chung (`gemini-2.5-flash` chính $\to$ `gemini-3.5-flash-lite` dự phòng theo cooldown khi gặp 429/503) cùng bộ quy tắc dự phòng viết bằng Java gắn 100% số liệu DB thật (có cache `quickInsightsCache` TTL 2 phút, ẩn SĐT/email cá nhân và xóa thẻ giả chống chèn lệnh đánh lừa AI trong đánh giá, giới hạn mức giảm giá tối đa không quá 50% đơn tối thiểu), hỗ trợ tách thẻ hành động (`extractAgentActionTag()`) xác thực có người dùng xác nhận cho 4 tác vụ quản trị. Phía khách hàng tích hợp **AI Concierge** sử dụng **Weighted Hybrid RAG (0,20 BM25 + 0,80 Dense Vector `gemini-embedding-001` qua RRF $k=60$)**, đồng bộ làm mới/xóa cache vector khi thực đơn thay đổi, bắt buộc dùng mã món thật từ CSDL và tầng dự phòng xếp hạng trọng số **WSM** ở Client.
7. **Phát triển phân hệ Quản lý Kho nguyên liệu Nguyên tử (Atomic Inventory Tracking):** Xây dựng mô hình định lượng tồn kho theo đơn vị đo lường, sắp xếp khóa theo thứ tự ID bằng `TreeMap` tránh deadlock, khấu trừ tồn kho nguyên tử bằng truy vấn SQL có điều kiện (`atomicDepleteStock`), tự động hoàn trả khi hủy đơn, tự khóa món khi cạn nguyên liệu và lưu nhật ký biến động kho (`InventoryLog`).
8. **Xây dựng giao diện tương tác và Bảo vệ Điều hướng Phân quyền:** Phát triển ứng dụng SPA bằng React 19, Material-UI (MUI v9), Recharts và TailwindCSS theo chủ đề Dark Mode; lưới 4 cột khám phá 16 nhà hàng cùng Carousel "Hôm nay ăn gì?"; cơ chế Role-based Navbar Guard ẩn giỏ hàng/tìm kiếm đối với tài khoản quản trị và hiển thị cảnh báo lỗi xác thực trực quan.
9. **Kiểm thử tích hợp, Độ phủ JaCoCo và Đo đạc Thực nghiệm Minh bạch:** Xác minh tính đúng đắn qua **32/32 ca kiểm thử mặc định PASS** (cùng **2 runner thực nghiệm điều kiện**, tổng 34 ca trên 9 lớp test Maven kèm báo cáo độ phủ JaCoCo), đo độ trễ HTTP/WebSocket ($p_{50}/p_{95}$) và tranh chấp 100 luồng trực tiếp trên MySQL InnoDB thật; đánh giá định lượng 2 bài toán AI trọng tâm gồm kiểm duyệt 2 tầng trên 759 mẫu chia theo nhóm nguồn (đối chứng hoàn chỉnh 250/250 mẫu với *Gemini Only*) và truy hồi thực đơn Weighted Hybrid RAG trên 100 truy vấn $\times$ 1.000 món ăn.

## 1.3. Đối tượng và Phạm vi nghiên cứu
* **Đối tượng nghiên cứu:** Quy trình đặt hàng, quản lý thực đơn ẩm thực, quản lý kho nguyên liệu định lượng, cơ chế tính toán khuyến mãi ràng buộc, luồng giao dịch thanh toán trực tuyến qua Stripe, truyền thông thời gian thực WebSocket, tích hợp mô hình ngôn ngữ lớn LLM (Google Gemini) trong hệ hỗ trợ ra quyết định kinh doanh, và các giải pháp công nghệ phần mềm liên quan (Spring Boot, Spring Security, Hibernate, MySQL, ReactJS, Redux Toolkit).
* **Phạm vi nghiên cứu:** Đề tài tập trung xây dựng nền tảng ứng dụng web Full-Stack chạy trên môi trường trình duyệt máy tính và thiết bị di động, phục vụ ba đối tượng tác nhân cốt lõi trong hệ sinh thái F&B bao gồm: Khách hàng mua sắm, Chủ cửa hàng ẩm thực và Quản trị viên hệ thống sàn thương mại.

## 1.4. Phương pháp tiếp cận và Triển khai
Khóa luận áp dụng phương pháp luận kỹ nghệ phần mềm theo quy trình phát triển lặp kết hợp mô hình phân tầng hướng dịch vụ:
* **Giai đoạn 1 -- Khảo sát và Thu thập yêu cầu:** Nghiên cứu các mô hình ứng dụng đặt món phổ biến trên thị trường (như ShopeeFood, GrabFood, Baemin), phân tích hành trình người dùng (User Journey), xác định các yêu cầu chức năng và phi chức năng then chốt về đặt món, cảnh báo tức thời và phân tích quản trị.
* **Giai đoạn 2 -- Phân tích và Thiết kế hệ thống:** Xây dựng biểu đồ ca sử dụng (Use Case Diagrams), biểu đồ tuần tự (Sequence Diagrams) cho các kịch bản nghiệp vụ trọng yếu (xác thực, khuyến mãi, thanh toán, WebSocket, AI Copilot); thiết kế mô hình cơ sở dữ liệu quan hệ (ERD) đạt chuẩn hóa 3NF gồm 21 thực thể; thiết kế giao diện theo phong cách thiết kế hiện đại Dark Mode.
* **Giai đoạn 3 -- Hiện thực hóa mã nguồn (Implementation):** Lập trình các dịch vụ Backend bằng Java Spring Boot; xây dựng bộ lọc bảo mật JWT Filter; cài đặt kênh WebSocket Handler và dịch vụ AI Copilot; lập trình giao diện Frontend bằng React và cấu hình luồng Redux; tích hợp Stripe Checkout và bộ tổng hợp âm thanh Web Audio API.
* **Giai đoạn 4 -- Kiểm thử và Tối ưu hóa:** Tiến hành kiểm thử hộp trắng, kiểm thử tích hợp các API endpoints; kiểm tra khả năng xử lý biên của động cơ mã giảm giá, kiểm tra độ trễ phát sóng WebSocket và độ chính xác của cơ chế tự động trừ kho nguyên liệu.

## 1.5. Đóng góp của khóa luận
Đứng ở góc độ một đồ án xây dựng hệ thống phần mềm hoàn chỉnh, khóa luận đạt được các kết quả đóng góp kỹ thuật và thực tiễn sau:
* **Về mặt kỹ thuật hệ thống:**
  * Xây dựng hoàn chỉnh giải pháp Full-Stack tách biệt lỏng lẻo giữa Frontend (React 19 SPA) và Backend (Spring Boot REST API & WebSocket Server), hỗ trợ duyệt quán cho khách vãng lai (Guest Browsing), tự dọn dẹp token hết hạn ở Client và bổ sung kiểm soát phân quyền chéo tenant (`AdminAuthorizationService`) nhằm ngăn chặn lỗ hổng truy cập chéo nhà hàng.
  * Hiện thực **Động cơ kiểm soát mã giảm giá ràng buộc (Coupon Constraint Engine)** kết hợp đồng bộ mã ưu đãi từ phân hệ Sự kiện (`Events`), xử lý kiểm tra an toàn biên (Null-safe logic) và tự động gỡ mã ở giao diện khi đơn giảm dưới ngưỡng tối thiểu.
  * Tích hợp thanh toán đa phương thức gồm **Stripe Checkout Session** (xác thực chữ ký Stripe Webhook, bảo vệ endpoint `complete-payment` bằng JWT + kiểm tra chủ đơn + đối soát phiên thanh toán và tự động hủy đơn quá hạn) và **Thanh toán khi nhận hàng (COD)**, đi kèm **bộ kiểm tra trạng thái đơn hàng** và xuất biên nhận/hóa đơn điện tử dạng xem và in.
  * Hiện thực hóa **Hệ thống cảnh báo đơn hàng thời gian thực qua WebSocket** với xác thực JWT tại bước bắt tay (`WebSocketJwtHandshakeInterceptor`), kiểm tra quyền sở hữu nhà hàng và chuông báo Web Audio API.
  * Triển khai **Trợ lý AI Copilot Đa vai trò** qua bộ điều tuyến `GeminiModelRouter` (`gemini-2.5-flash` $\to$ `gemini-3.5-flash-lite` + Heuristic Fallback Engine gắn số liệu DB thật), bộ bóc tách `extractAgentActionTag()` tách JSON gợi ý, ẩn SĐT/email cá nhân và xóa thẻ lệnh giả do bình luận chèn vào trong đánh giá (`sanitizeReviewSnippet`), bộ nhớ đệm `quickInsightsCache` và giới hạn mức giảm giá tối đa (không quá 50% đơn tối thiểu) (`validateCouponSafety`) cho 4 tác vụ có người dùng xác nhận; cùng **Chatbot AI Concierge (Weighted Hybrid RAG: 0,20 BM25 + 0,80 Dense RRF + WSM Fallback)** đồng bộ làm mới/xóa cache vector theo thực đơn.
  * Phát triển **Cơ chế Quản lý Kho nguyên liệu Nguyên tử (Atomic Stock Depletion Engine)**, sắp xếp khóa chống deadlock bằng `TreeMap` và trừ/hoàn kho bằng truy vấn SQL điều kiện nguyên tử, tự khóa món khi nguyên liệu về 0 và lưu nhật ký biến động kho (`InventoryLog`).
  * Kiểm chứng bằng **32/32 ca kiểm thử mặc định PASS** trên 7 lớp test Maven (kèm 2 runner điều kiện tách riêng đạt 2/2 PASS và độ phủ JaCoCo 35,7% dòng lệnh toàn dự án), đo trực tiếp độ trễ HTTP/WebSocket ($p_{50}/p_{95}$) và tranh chấp 100 luồng trên MySQL InnoDB thật (`141,92 ms`); hai bộ thực nghiệm kiểm chứng khả thi trên mã nguồn thật đạt **Violation $F_1 = 94,7\%$**, **Macro-$F_1 = 87,2\%$** cho Cascade 2 tầng (giảm 72,8% số mẫu gửi LLM so với *Gemini Only* 250/250 mẫu) và **Hit@3 = 99,0%**, **MRR = 0,988**, **nDCG@5 = 0,916** (đo ngoại tuyến bằng LSA; bộ câu hỏi thử nghiệm còn đơn giản nên các phương pháp đều đạt trên 99% (Hit@5), chủ yếu để kiểm tra luồng tìm kiếm chạy đúng) cho Weighted Hybrid RAG trên kho thử nghiệm 1.000 món ăn.
  * Triển khai bộ dữ liệu mẫu chạy thử nghiệm cục bộ với **16 nhà hàng** tại 3 tỉnh thành (Hà Nội, TP. Hồ Chí Minh, Quảng Nam), **82 món ăn** khởi tạo trong ứng dụng (cùng kho 1.000 món thử nghiệm RAG), **8 mã giảm giá**, **4 sự kiện**, bảo vệ endpoint seed bằng quyền Admin/chỉ định xác nhận và loại bỏ mật khẩu khởi tạo mặc định khỏi mã nguồn.
* **Về mặt thực tiễn:** Cung cấp một nguyên mẫu phần mềm với giao diện Dark Mode, tích hợp AI ứng dụng và truyền thông thời gian thực, phù hợp làm nền tảng tham khảo và thử nghiệm cho mô hình đặt món của nhà hàng quy mô nhỏ và vừa.

## 1.6. Bố cục của khóa luận
Khóa luận tốt nghiệp được cấu trúc thành 6 chương chính như sau:
* **Chương 1: Giới thiệu** -- Trình bày bối cảnh thực tiễn, tính cấp thiết của đề tài, mục tiêu, phạm vi, phương pháp triển khai và những đóng góp chính của khóa luận.
* **Chương 2: Cơ sở lý thuyết và Nền tảng công nghệ** -- Khái quát các nền tảng công nghệ ứng dụng trong dự án, bao gồm kiến trúc Client-Server, Spring Boot 3, Spring Security, JWT, Spring Data JPA, React 19, Redux Toolkit, MySQL, Stripe Payment Gateway, WebSocket, cùng các kỹ thuật LLM, phân loại văn bản 2 tầng và truy hồi ngữ nghĩa Hybrid RAG.
* **Chương 3: Phân tích và Thu thập yêu cầu** -- Xác định bài toán nghiệp vụ, phân tích yêu cầu chức năng, yêu cầu phi chức năng, biểu đồ ca sử dụng và các bảng đặc tả ca sử dụng tiêu biểu.
* **Chương 4: Phân tích và Thiết kế hệ thống** -- Trình bày kiến trúc tổng thể, sơ đồ triển khai, sơ đồ kiến trúc phân hệ AI, các biểu đồ tuần tự, mô hình ERD 21 bảng và từ điển dữ liệu.
* **Chương 5: Xây dựng, Thực nghiệm và Triển khai hệ thống** -- Mô tả môi trường phát triển, cài đặt mã nguồn trọng yếu (`GeminiModelRouter`, làm sạch dữ liệu trích dẫn, giới hạn mức giảm giá tối đa); trình bày kết quả 32 ca kiểm thử tự động mặc định kèm độ phủ JaCoCo, đo đạc độ trễ HTTP/WebSocket ($p_{50}/p_{95}$) và tranh chấp 100 luồng trực tiếp trên MySQL InnoDB, kết quả hai bộ thực nghiệm AI định lượng (đối chứng hoàn chỉnh 250/250 mẫu *Gemini Only* và Weighted Hybrid RAG trên 1.000 món) kèm phân tích thẳng thắn các giới hạn; và minh họa giao diện chính của ứng dụng.
* **Chương 6: Kết luận và Hướng phát triển** -- Tổng kết thành quả, nhìn nhận hạn chế kỹ thuật còn tồn tại và đề xuất hướng phát triển trong tương lai.


---

\newpage

# CHƯƠNG 2. CƠ SỞ LÝ THUYẾT VÀ NỀN TẢNG CÔNG NGHỆ

## 2.1. Kiến trúc Phân tầng và Mô hình Client-Server hiện đại
Mô hình Client-Server phân tầng (Multi-tier Layered Architecture) là một trong những chuẩn mực kiến trúc phần mềm phổ biến nhất trong việc xây dựng các ứng dụng doanh nghiệp và thương mại điện tử quy mô lớn. Trong kiến trúc này, toàn bộ hệ thống phần mềm được chia tách một cách tường minh thành các tầng độc lập theo nguyên lý tách biệt trách nhiệm (Separation of Concerns):
* **Tầng Trình diễn (Presentation Layer / Client):** Được triển khai tại trình duyệt của người dùng cuối, đóng vai trò kết xuất giao diện đồ họa (UI), tiếp nhận các tương tác của người dùng và gửi các yêu cầu bất đồng bộ (Asynchronous HTTP Requests) đến máy chủ. Tầng này hoàn toàn tách biệt khỏi logic xử lý nghiệp vụ sâu và việc truy xuất dữ liệu trực tiếp.
* **Tầng Nghiệp vụ (Business Logic Layer / Server Application):** Nơi tập trung toàn bộ các quy tắc nghiệp vụ (Business Rules), kiểm tra tính hợp lệ của dữ liệu, điều phối các luồng giao dịch, tính toán số tiền, khấu trừ mã giảm giá và khởi tạo các phiên thanh toán điện tử.
* **Tầng Dữ liệu (Data Layer / Persistence Layer):** Đảm nhiệm vai trò lưu trữ lâu dài, quản lý và bảo vệ tính nhất quán của dữ liệu nghiệp vụ thông qua hệ quản trị cơ sở dữ liệu quan hệ.

Giao tiếp giữa Client và Server được thực hiện qua giao thức mạng HTTP/HTTPS tuân theo kiến trúc RESTful. Các tài nguyên (Resources) như nhà hàng, món ăn, giỏ hàng, đơn hàng được định danh thông qua các URI chuẩn hóa và thao tác thông qua các phương thức HTTP tiêu chuẩn (`GET`, `POST`, `PUT`, `DELETE`). Dữ liệu trao đổi giữa hai tầng được tuần tự hóa (Serialized) dưới định dạng JSON nhẹ, có tính tương thích cao và tối ưu băng thông mạng.

## 2.2. Nền tảng Spring Boot và Hệ sinh thái Java Backend
### 2.2.1. Tổng quan Spring Boot 3 và Cơ chế IoC/DI
Spring Boot là một dự án nguồn mở thuộc hệ sinh thái Spring Framework, được thiết kế nhằm mục đích đơn giản hóa quá trình khởi tạo, cấu hình và triển khai các ứng dụng Java ở cấp độ doanh nghiệp. Thay vì đòi hỏi cấu hình XML phức tạp và việc thiết lập máy chủ triển khai thủ công như trước đây, Spring Boot áp dụng triết lý *"Convention over Configuration"* (Quy ước thay vì Cấu hình) cùng máy chủ Tomcat nhúng (Embedded Tomcat Server), cho phép ứng dụng đóng gói thành một tệp thực thi `.jar` duy nhất và khởi chạy độc lập một cách nhanh chóng.

Trọng tâm của kiến trúc Spring là nguyên lý **Đảo ngược điều khiển (Inversion of Control -- IoC)** thông qua cơ chế **Tiêm phụ thuộc (Dependency Injection -- DI)**. Thay vì các đối tượng trong chương trình phải tự khởi tạo và quản lý vòng đời của các đối tượng phụ thuộc thông qua từ khóa `new`, Spring IoC Container chịu trách nhiệm tự động tạo, quản lý và tiêm (inject) các phụ thuộc này tại thời điểm chạy (Runtime) thông qua các chú thích như `@Autowired`, `@Service`, `@Repository`, `@Component`. Cơ chế này giúp giảm thiểu sự phụ thuộc chặt chẽ giữa các lớp, tăng cường tính module hóa và tạo điều kiện thuận lợi cho việc viết mã kiểm thử tự động (Unit Test).

### 2.2.2. Cơ chế Bảo mật Spring Security và Xác thực Phân quyền bằng JWT
Bảo vệ tài nguyên và xác thực danh tính người dùng là một trong những yêu cầu sống còn của hệ thống thương mại trực tuyến. Spring Security cung cấp một kiến trúc bảo mật toàn diện dựa trên chuỗi các bộ lọc chặn (Filter Chain) để kiểm tra mọi yêu cầu HTTP gửi đến ứng dụng trước khi chuyển tới Controller tiếp nhận.

Trong dự án này, hệ thống áp dụng cơ chế xác thực phi trạng thái (Stateless Authentication) dựa trên chuẩn **JSON Web Token (JWT)**:
* **Cấu trúc của JWT:** Một mã JWT bao gồm 3 phần được phân tách bằng dấu chấm: Header (chứa thông tin thuật toán ký HMAC-SHA256), Payload (chứa các thông tin định danh người dùng như Email, Vai trò, Thời gian phát hành, Thời gian hết hạn), và Signature (chữ ký số mật mã đảm bảo tính toàn vẹn của token).
* **Quy trình hoạt động:** Khi người dùng đăng nhập thành công với tài khoản và mật khẩu hợp lệ, máy chủ sinh ra một JWT và trả về phía Client. Ở các yêu cầu tiếp theo đến các tài nguyên cần bảo mật (ví dụ: đặt hàng, xem thông tin cá nhân, cập nhật thực đơn), Client sẽ đính kèm mã JWT này vào tiêu đề yêu cầu: `Authorization: Bearer <token>`.
* **Ưu điểm & Cơ chế Guest-Friendly:** Máy chủ không cần duy trì bộ nhớ trạng thái phiên làm việc (Session Memory), giúp giảm tải bộ nhớ RAM máy chủ và cho phép mở rộng theo chiều ngang. Đặc biệt, bộ lọc `JwtTokenValidator` áp dụng chiến lược *an toàn cho khách vãng lai*: nếu khách vãng lai truy cập tài nguyên công khai (`/api/restaurants/**`, `/api/food/**`, `/api/coupons`) khi chưa đăng nhập hoặc token hết hạn, bộ lọc sẽ xóa ngữ cảnh xác thực (`SecurityContextHolder.clearContext()`) để người dùng vẫn duyệt quán và tương tác với AI Chatbot mượt mà; trong khi mọi API giao dịch và quản trị vẫn được bảo vệ nghiêm ngặt bằng mã lỗi 401/403.

### 2.2.3. Tầng Truy cập Dữ liệu Spring Data JPA và Hibernate ORM
Để quản trị và thao tác dữ liệu quan hệ một cách hướng đối tượng, dự án ứng dụng Jakarta Persistence API (JPA) với hiện thực chuẩn Hibernate ORM. Hibernate đóng vai trò là cầu nối chuyển đổi giữa các bảng quan hệ trong MySQL thành các thực thể đối tượng Java (Java Entities).

Spring Data JPA nâng cao hơn nữa năng suất phát triển bằng việc cung cấp các giao diện Generic Repository (như `JpaRepository<T, ID>`), tự động cung cấp các phương thức CRUD chuẩn (`save`, `findById`, `delete`, `findAll`) mà không cần lập trình viên phải viết các câu lệnh SQL thuần túy. Hơn nữa, với chú thích `@Transactional`, Spring tự động quản lý các ranh giới giao dịch (Transaction Boundaries): nếu bất kỳ ngoại lệ nào xảy ra trong quá trình thực hiện một chuỗi thao tác ghi cơ sở dữ liệu (ví dụ: tạo đơn hàng, lưu các món trong đơn, trừ số lượng giỏ hàng), hệ thống sẽ tự động thực hiện thao tác hoàn tác (`ROLLBACK`) để bảo vệ tính nhất quán của dữ liệu.

## 2.3. Nền tảng ReactJS và Quản lý Trạng thái phía Client
### 2.3.1. React 19, Kiến trúc Component-based và Virtual DOM
React là một thư viện JavaScript mã nguồn mở được phát triển bởi Facebook (Meta), đóng vai trò nền tảng trong việc xây dựng các giao diện người dùng tương tác cho ứng dụng web hiện đại. React hoạt động theo mô hình *Component-based*, trong đó toàn bộ giao diện phức tạp được phân rã thành các thành phần nhỏ, độc lập và có khả năng tái sử dụng cao.

Đặc trưng kỹ thuật cốt lõi của React là cơ chế **Virtual DOM (Mô hình đối tượng tài liệu ảo)**. Thay vì thao tác trực tiếp trên cây DOM thật của trình duyệt (vốn là một thao tác tốn kém về mặt hiệu năng tính toán), React duy trì một bản sao ảo của cây DOM trong bộ nhớ. Khi trạng thái (state) của một thành phần thay đổi, React sẽ tính toán sự sai khác giữa cây Virtual DOM mới và cũ thông qua thuật toán so sánh Diffing Algorithm, sau đó chỉ cập nhật những phần tử thực sự thay đổi trên DOM thật. Cơ chế này giúp ứng dụng đạt tốc độ kết xuất mượt mà và dễ bảo trì theo từng thành phần.

### 2.3.2. Quản lý Trạng thái Tập trung với Redux Toolkit và Redux Thunk
Khi quy mô ứng dụng thương mại điện tử mở rộng với hàng chục màn hình và nhiều luồng dữ liệu tương tác qua lại (thông tin người dùng đăng nhập, giỏ hàng, danh sách nhà hàng, kết quả tìm kiếm, thông báo hệ thống), việc truyền dữ liệu thủ công giữa các component cha -- con (prop drilling) trở nên cồng kềnh và khó kiểm soát.

Dự án áp dụng **Redux Toolkit (RTK)** làm giải pháp quản lý trạng thái toàn cục (Global State Management):
* **Single Source of Truth:** Toàn bộ trạng thái quan trọng của ứng dụng được lưu giữ trong một đối tượng Store duy nhất.
* **Nguyên lý Bất biến (Immutability):** Trạng thái chỉ có thể được thay đổi thông qua việc phát đi một hành động (`dispatch(action)`), sau đó các hàm chuyển trạng thái thuần túy (`reducers`) sẽ tạo ra trạng thái mới.
* **Redux Thunk Middleware:** Cho phép xử lý các tác vụ bất đồng bộ phức tạp (gọi REST API tới máy chủ Spring Boot, chờ phản hồi, xử lý mã lỗi và cập nhật dữ liệu vào Store).

### 2.3.3. Thiết kế Giao diện với Material-UI (MUI v9) và TailwindCSS
Để xây dựng giao diện hiện đại, đạt tính thẩm mỹ cao và chuẩn trải nghiệm người dùng, hệ thống kết hợp sức mạnh của hai công cụ tạo kiểu hàng đầu:
* **Material-UI (MUI):** Cung cấp hệ thống các thành phần giao diện phong phú tuân theo chuẩn ngôn ngữ thiết kế Material Design của Google (như Dialog, Button, Card, TextField, Badge, Rating). Dự án tùy biến sâu hệ thống màu sắc chủ đạo với tông màu tối (`DarkTheme`) kết hợp sắc cam vàng ấm áp, tạo cảm giác chuyên nghiệp và ngon miệng cho nền tảng ẩm thực.
* **TailwindCSS:** Bộ công cụ tiện ích CSS (Utility-First CSS) giúp xây dựng các bố cục linh hoạt (Flexbox, Grid), căn lề và điều chỉnh giao diện thích ứng đa kích thước màn hình (Responsive Design) một cách nhanh chóng.

## 2.4. Hệ Quản trị Cơ sở Dữ liệu MySQL và Tính toàn vẹn ACID
MySQL là một trong những hệ quản trị cơ sở dữ liệu quan hệ nguồn mở mạnh mẽ và phổ biến nhất thế giới. Trong đề tài khóa luận này, MySQL được lựa chọn nhờ các ưu thế:
* **Tuân thủ tiêu chuẩn ACID:** Đảm bảo 4 thuộc tính cơ bản của giao dịch cơ sở dữ liệu: Tính nguyên tử (Atomicity -- toàn bộ thao tác trong đơn hàng phải thành công, hoặc không có thao tác nào được lưu), Tính nhất quán (Consistency -- dữ liệu luôn thỏa mãn các ràng buộc khóa chính, khóa ngoại), Tính độc lập (Isolation -- các giao dịch đồng thời không gây sai lệch dữ liệu lẫn nhau), và Tính bền vững (Durability -- dữ liệu đã xác nhận thành công sẽ được lưu trữ an toàn kể cả khi hệ thống gặp sự cố mất nguồn).
* **Ràng buộc Quan hệ chặt chẽ:** Hỗ trợ các mối quan hệ đa dạng (`One-to-Many`, `Many-to-Many`, `One-to-One`) với cơ chế khóa ngoại và xóa lan truyền (Cascade Constraints), đặc biệt quan trọng đối với dữ liệu nhà hàng, thực đơn, giỏ hàng và lịch sử đơn hàng.

## 2.5. Cổng Thanh toán Trực tuyến Stripe và Tiêu chuẩn Bảo mật PCI DSS
Stripe là một trong những nền tảng hạ tầng tài chính và cổng thanh toán điện tử hàng đầu thế giới, hỗ trợ thanh toán thẻ quốc tế (Visa, MasterCard, American Express) với quy trình tích hợp hiện đại.

Việc tích hợp Stripe vào hệ thống mang lại nhiều lợi thế kỹ thuật thiết thực:
* **Mô hình Stripe Checkout Session:** Thay vì máy chủ tự thu thập số thẻ ngân hàng của khách hàng (yêu cầu phải kiểm định tiêu chuẩn bảo mật PCI DSS Cấp độ 1 vô cùng tốn kém), ứng dụng khởi tạo một phiên thanh toán an toàn tại máy chủ Stripe, sau đó chuyển hướng trình duyệt của khách hàng tới trang thanh toán bảo vệ độc quyền của Stripe. Toàn bộ thông tin thẻ được token hóa trực tiếp trên hạ tầng bảo mật của Stripe.
* **Xử lý Chuyển hướng An toàn:** Sau khi hoàn tất giao dịch hoặc người dùng bấm hủy, Stripe sẽ tự động chuyển hướng người dùng trở lại các đường dẫn đã được cấu hình trước tại hệ thống frontend: `/payment/success/:id` hoặc `/payment/fail`, kèm theo cơ chế xác thực cập nhật trạng thái đơn hàng tại backend.

## 2.6. Giao thức Truyền thông Hai chiều Thời gian thực WebSocket và Spring WebSocket
### 2.6.1. Khái niệm Giao thức WebSocket và Hạn chế của HTTP Polling
Trong các ứng dụng web truyền thống hoạt động theo giao thức HTTP/1.1, mô hình giao tiếp tuân theo cơ chế Yêu cầu -- Phản hồi đơn hướng (Request -- Response). Khách hàng (Client) luôn là bên chủ động gửi yêu cầu và máy chủ (Server) chỉ có thể phản hồi khi nhận được yêu cầu đó. Trong bài toán điều phối đơn hàng ẩm thực thời gian thực, nếu áp dụng cơ chế truyền thống này, hệ thống buộc phải sử dụng giải pháp *HTTP Short Polling* (gửi yêu cầu liên tục sau mỗi chu kỳ vài giây) hoặc *HTTP Long Polling* (máy chủ treo kết nối cho đến khi có dữ liệu mới). Các kỹ thuật này bộc lộ những nhược điểm cố hữu:
* **Gánh nặng tiêu đề mạng (Header Overhead):** Mỗi yêu cầu HTTP đều phải gửi kèm hàng trăm byte dữ liệu tiêu đề (Cookies, User-Agent, JWT Token), gây lãng phí băng thông nghiêm trọng trong khi phần lớn các chu kỳ thăm dò đều không có dữ liệu đơn hàng mới.
* **Độ trễ cao (Latency):** Thông tin đơn hàng mới chỉ được Client phát hiện sau khi hết chu kỳ thăm dò (thường từ 3 đến 5 giây), gây chậm trễ trong khâu chuẩn bị món của đầu bếp.
* **Quá tải tài nguyên máy chủ:** Hàng trăm phiên quản trị cùng thăm dò định kỳ liên tục tạo áp lực tính toán và tiêu tốn luồng xử lý (threads) của máy chủ web.

Để khắc phục hiệu quả hạn chế nêu trên, giao thức **WebSocket (RFC 6455)** được chuẩn hóa nhằm cung cấp kênh truyền thông hai chiều toàn phần (Full-duplex Communication) hoạt động trên một kết nối TCP duy nhất kéo dài. Quá trình thiết lập kết nối WebSocket bắt đầu bằng một yêu cầu HTTP tiêu chuẩn có tiêu đề nâng cấp (`Upgrade: websocket` và `Connection: Upgrade`). Sau khi quá trình bắt tay (WebSocket Handshake) hoàn tất thành công, giao thức HTTP được chuyển đổi sang WebSocket, cho phép máy chủ và máy khách có thể chủ động đẩy các khung dữ liệu (Data Frames) nhị phân hoặc chuỗi văn bản UTF-8 tới nhau bất kỳ lúc nào với tiêu đề chỉ chiếm từ 2 đến 10 byte.

### 2.6.2. Hiện thực hóa WebSocket trên Spring Boot với TextWebSocketHandler
Trong hệ sinh thái Spring Framework, mô-đun Spring WebSocket cung cấp giải pháp lập trình hướng sự kiện linh hoạt. Hệ thống sử dụng `TextWebSocketHandler` kết hợp với `WebSocketConfigurer` để đăng ký điểm cuối (Endpoint) chuyên biệt tại đường dẫn `/ws/orders`.

Để quản lý đồng thời nhiều phiên kết nối từ các chủ nhà hàng khác nhau trên cùng một hạ tầng máy chủ, hệ thống thiết kế cấu trúc dữ liệu bản đồ luồng an toàn (Thread-safe Concurrent Maps):
* `Map<Long, Set<WebSocketSession>> restaurantSessions`: Ánh xạ định danh nhà hàng (`restaurantId`) tới tập hợp các phiên kết nối WebSocket đang hoạt động của các thiết bị quản trị thuộc nhà hàng đó.
* `Map<String, Long> sessionRestaurantMap`: Ánh xạ mã phiên (`sessionId`) sang nhà hàng tương ứng, giúp thu hồi và dọn dẹp phiên rác ngay tức thì khi xảy ra sự kiện ngắt kết nối (`afterConnectionClosed`).

Khi có đơn hàng mới phát sinh hoặc có sự thay đổi trạng thái giao vận, tầng dịch vụ kích hoạt phương thức phát sóng `broadcastToRestaurant(restaurantId, notification)`, đóng gói đối tượng `OrderNotificationDTO` thành chuỗi JSON và gửi tức thời qua luồng socket tới đúng các phiên của nhà hàng mục tiêu, đảm bảo tính bảo mật và cách ly dữ liệu giữa các cơ sở kinh doanh.

## 2.7. Mô hình Ngôn ngữ Lớn (LLM) và Hệ thống Hỗ trợ Ra Quyết định (DSS) trong Quản trị F&B
### 2.7.1. Tổng quan về Mô hình Ngôn ngữ Lớn và Bộ điều tuyến Đa mô hình Gemini
Sự phát triển mạnh mẽ của các mô hình ngôn ngữ lớn (Large Language Models -- LLM) dựa trên kiến trúc Transformer đã mở ra nhiều hướng ứng dụng hiệu quả cho bài toán tổng hợp dữ liệu và hỗ trợ phân tích vận hành doanh nghiệp. Khác với các báo cáo thống kê tĩnh chỉ trình bày bảng số liệu rời rạc, LLM hỗ trợ diễn đạt các chỉ số tổng hợp thành khuyến nghị mạch lạc bằng ngôn ngữ tự nhiên.

Trong đề tài khóa luận này, hệ thống tích hợp **Google Gemini 2.5 Flash** làm mô hình chính (endpoint `v1beta/models/gemini-2.5-flash`) và **Gemini 3.5 Flash Lite** làm mô hình dự phòng đám mây thông qua lớp điều tuyến dùng chung `GeminiModelRouter` với API Key cấu hình qua biến môi trường, phục vụ đồng thời trợ lý quản trị **AI Copilot**, **AI Concierge RAG** và **Kiểm duyệt Tầng 2**, kết hợp tầng dự phòng Heuristic cục bộ để duy trì vận hành khi API đám mây gián đoạn.

### 2.7.2. Kiến trúc Hỗ trợ Ra Quyết định Hai tầng, Thẻ Hành động Có Kiểm soát và Weighted Hybrid RAG
Để khắc phục rủi ro nghẽn kết nối, giới hạn tần suất (HTTP 429) và nguy cơ sinh thông tin sai lệch hoặc AI bịa thông tin sai hoặc bị bình luận độc hại chèn lệnh giả đánh lừa, khóa luận thiết kế kiến trúc kết hợp ba thành phần:
1. **Chiến lược điều tuyến đa mô hình và dự phòng (Resilient Multi-Tier DSS):**
   * *Tầng 1 -- Google Gemini Cloud API qua `GeminiModelRouter`:* Tổng hợp chỉ số thực tế từ CSDL (doanh thu/GMV, AOV động, đơn hoàn thành/hủy, Top món bán chạy, nguyên liệu chạm ngưỡng an toàn, đánh giá trung bình) vào System Prompt phân tách theo vai trò, đồng thời khử thông tin nhạy cảm và xóa thẻ lệnh giả do bình luận chèn vào trên trích đoạn đánh giá (`sanitizeReviewSnippet`). Khi mô hình chính gặp HTTP 429/503, bộ điều tuyến ghi nhận cửa sổ *cooldown* theo `Retry-After`/`retryDelay` để chuyển sang mô hình nhẹ `gemini-3.5-flash-lite` (tự động bỏ `thinkingConfig` một lần và lưu cache tương thích khi gặp HTTP 400).
   * *Tầng 2 -- Động cơ Quy tắc Cục bộ Dự phòng (Bộ quy tắc dự phòng viết bằng Java):* Khi toàn bộ kênh API đám mây quá thời gian chờ, chưa cấu hình API Key hoặc vẫn vượt hạn mức, hệ thống tự động kích hoạt bộ quy tắc Java nội bộ gắn 100% số liệu SQL thực tế (hiển thị *"Chưa có dữ liệu"* với quán mới chưa có đơn/đánh giá thay vì sinh số liệu mẫu) và trả về cấu trúc `agentAction` hợp lệ.
2. **Gợi ý Hành động Có Cấu trúc (Structured Action Parsing, có người dùng xác nhận):** Mô hình Gemini gắn thẻ hành động gợi ý `<<<AGENT_ACTION>>>`; hàm `extractAgentActionTag()` bóc tách JSON theo đếm ngoặc cân bằng và `parseGeminiAgentAction()` kiểm tra lại điều kiện hợp lệ cũng như trần giảm giá an toàn ($\le 50\%$ đơn tối thiểu) trước khi hiển thị nút bấm xác nhận cho quản trị viên:
   * *Chủ nhà hàng 1 (`LOCK_FOOD_AVAILABILITY`):* Gom nhóm các món chịu ảnh hưởng bởi nguyên liệu chạm ngưỡng `minThreshold` và gợi ý khóa bán phòng ngừa trên thực đơn.
   * *Chủ nhà hàng 2 (`CREATE_RESTAURANT_COUPON`):* Dựa trên giá trị đơn trung bình ($\text{AOV}$) của quán, đề xuất mã kích cầu với ngưỡng động $\text{AOV} \times 1,25$ và cập nhật lại mã nếu trùng tên, không tạo bản ghi thừa.
   * *Super Admin 1 (`MODERATE_REVIEW`):* Hệ thống *AI Sentinel* chạy quy trình kiểm duyệt 2 tầng, trả về hàng đợi các bình luận vi phạm/chờ duyệt (`TOXIC`, `MALICIOUS`, `PENDING_REVIEW`) để quản trị viên duyệt gỡ từng mục.
   * *Super Admin 2 (`CREATE_GLOBAL_COUPON`):* Tính toán $\text{AOV}$ toàn sàn và đề xuất chiến dịch khuyến mãi liên nhà hàng theo ngưỡng động ($\text{AOV} \times 1,30$).
3. **Truy xuất Tăng cường Lai có Trọng số cho Khách hàng (Weighted Hybrid RAG):** Phía Backend (`CustomerChatServiceImpl`), mỗi món ăn được biểu diễn thành văn bản thực thể (bỏ giá số để tránh nhiễu tần suất từ), lập chỉ mục song song bằng **Okapi BM25** (có dấu và bỏ dấu Unicode NFC) và **Dense Vector** (`gemini-embedding-001`, tự động làm mới/xóa cache khi thực đơn thay đổi qua `FoodServiceImpl`), hợp nhất qua **Weighted Reciprocal Rank Fusion (Weighted RRF)** chọn Top 12 món đưa vào Prompt kèm **bắt buộc dùng mã món thật từ CSDL** mã `dishId`. Phía Client (`Chatbot.jsx`) trang bị tầng dự phòng xếp hạng trọng số **WSM**.

### 2.7.3. Kiểm duyệt Nội dung 2 Tầng và Truy hồi Ngữ nghĩa Lai (Weighted RRF + WSM)
1. **Kiến trúc Kiểm duyệt 2 Tầng (Two-Stage Semantic Cascade) thay cho Blacklist & Thiên vị Số sao:** Quy tắc thô như `Rating <= 2` dễ xóa oan khiếu nại vệ sinh 1 sao thật, còn Blacklist Regex bỏ sót các biến thể chữ viết. Bộ lọc Tầng 1 chấm điểm nghi vấn *thuần văn bản* dựa trên tập luật từ khóa kết hợp so khớp cosine trên **cụm 3 ký tự liên tiếp và từ đơn** (chịu được một số sai khác chính tả nhẹ) với 4 câu mẫu độc hại (`TOXIC_PROTOTYPES`) và 5 câu mẫu bình thường (`BENIGN_PROTOTYPES`):
   - *Điểm tương đồng câu mẫu (nhánh cục bộ):* Độ giống với mẫu độc hại càng cao thì điểm cộng càng lớn (tối đa `+0,40`, cộng thêm tối đa `+0,25` nếu độ giống vượt `0,14`); độ giống với mẫu bình thường được trừ đi `80%` để tránh nhầm các câu khen (nhánh embedding từ xa tắt trong thực nghiệm).
   - *Luật từ thô tục & phá hoại:* Cộng `+0,55` nếu khớp từ thô tục (chỉ áp dụng khi **không** có từ lóng tích cực); cộng `+0,50` nếu khớp từ phá hoại/tẩy chay.
   - *Luật bảo vệ vệ sinh:* Kẹp sàn tối thiểu `0,45` nếu có dấu hiệu ngộ độc/dị vật (chỉ áp dụng khi **không** kèm từ thô tục hay phá hoại).
   - *Luật giảm trừ:* Trừ `-0,45` nếu có từ lóng khen tích cực (chỉ áp dụng khi **không** kèm thô tục/phá hoại); trừ `-0,35` (không thấp hơn `0,05`) nếu có góp ý xây dựng nhẹ (chỉ áp dụng khi **không** có các luật trên và độ giống độc hại còn thấp).
   - *Thứ tự ưu tiên & ngưỡng:* Các luật áp dụng theo thứ tự ưu tiên: thô tục và phá hoại lấn át từ lóng và góp ý nhẹ; điểm cuối cắt trong `[0, 1]`. Các hằng số do tác giả chọn thủ công và hiệu chỉnh trên tập Dev; các ca đạt từ ngưỡng thực nghiệm $\tau = 0,05$ trở lên (mặc định trong mã nguồn là `0,25`) mới được đẩy lên Tầng 2 (**Gemini 2.5 Flash Batch Judge**) phân loại 4 nhãn (`CLEAN`, `CONSTRUCTIVE`, `TOXIC`, `MALICIOUS`); khi mất LLM hoặc vượt hạn mức, đường dự phòng 2 mức sẽ chuyển sang `PENDING_REVIEW` hoặc áp dụng luật từ khóa.
2. **Truy hồi Lai Weighted RRF (Sparse BM25 + Dense Vector) và Tầng Dự phòng Xếp hạng Trọng số WSM:** Backend kết hợp điểm thưa Okapi BM25 ($k_1 = 1,5$, $b = 0,75$) và Dense Vector bằng **Weighted RRF** ($w_{\text{BM25}} = 0,20$, $w_{\text{Dense}} = 0,80$, $k = 60$):
   $$\text{Score}_{\text{Weighted-RRF}}(d) = \frac{w_{\text{BM25}}}{k + \text{rank}_{\text{BM25}}(d)} + \frac{w_{\text{Dense}}}{k + \text{rank}_{\text{Dense}}(d)}, \quad k = 60,\ w_{\text{BM25}} = 0,20,\ w_{\text{Dense}} = 0,80$$
   Khi mất API đám mây, Client chạy hàm xếp hạng tổng trọng số (**WSM**):
   $$S_{\text{WSM}}(d) = 0,60 \cdot \text{TextMatch}(d) + 0,25 \cdot \text{PriceFit}(d) + 0,15 \cdot \text{Popularity}(d)$$

### 2.7.4. Kiểm soát Khuyến mãi Ràng buộc và Định giá Ngưỡng Kích cầu Động (Dynamic AOV)
* **An toàn Ràng buộc trong Giỏ hàng:** Máy chủ kiểm tra phạm vi (toàn sàn hoặc quán riêng), ngưỡng $\text{CartTotal} \ge \text{MinOrder}(c)$ và kẹp mức giảm trong $[0, V_{\text{applicable}}]$ kết hợp Auto-removal phía Client.
* **Định giá Ngưỡng Kích cầu Giỏ hàng Động (Dynamic AOV Upsell Pricing):** Tác tử AI tính trực tiếp $\text{AOV}$ từ các đơn hoàn thành và thiết lập:
  $$T_{\min} = \max\left(50.000,\ \text{round}_{10.000}(\text{AOV} \times 1,25)\right), \quad D = \max\left(10.000,\ \text{round}_{5.000}(\text{AOV} \times 0,15)\right)$$

---

\newpage

# CHƯƠNG 3. PHÂN TÍCH VÀ THU THẬP YÊU CẦU

## 3.1. Xác định Bài toán Nghiệp vụ và Đối tượng Sử dụng
Hệ thống xác định ba nhóm đối tượng người dùng chính với các quyền hạn và nhu cầu đặc thù:
1. **Khách hàng (Customer):** Người dùng cá nhân truy cập hệ thống để duyệt món, tùy chọn nguyên liệu, áp dụng mã ưu đãi và thanh toán trực tuyến.
2. **Chủ nhà hàng (Restaurant Owner):** Đối tác kinh doanh sử dụng phân hệ quản trị để kiểm soát thực đơn, danh mục, kho nguyên liệu và cập nhật tiến độ đơn hàng.
3. **Quản trị viên toàn sàn (Super Admin):** Người quản trị cấp cao giám sát toàn bộ hoạt động của hệ thống, kiểm duyệt đánh giá, quản lý người dùng, xử lý vi phạm của nhà hàng và phát hành mã ưu đãi toàn sàn.

## 3.2. Thu thập Yêu cầu Hệ thống
### 3.2.1. Yêu cầu Chức năng
* **Phân hệ Xác thực & Quản lý Tài khoản:**
  * Đăng ký tài khoản mới cho Khách hàng và Chủ nhà hàng.
  * Chặn hoàn toàn việc tự đăng ký quyền Admin qua API `/auth/signup`.
  * Đăng nhập xác thực bằng Email và Mật khẩu, cấp phát JWT.
  * Quản lý thông tin hồ sơ và danh sách địa chỉ nhận hàng.
* **Phân hệ Khách hàng & Khách vãng lai (Customer / Guest):**
  * Khám phá danh sách 16 nhà hàng thuộc 3 khu vực (Hà Nội, TP. Hồ Chí Minh, Quảng Nam), lọc theo thành phố và thể loại ẩm thực ngay cả khi chưa đăng nhập (Guest Browsing).
  * Tương tác với **Trợ lý Ẩm thực AI Concierge (Menu Catalog RAG)** để nhận gợi ý món bán chạy, tra cứu mã ưu đãi và bấm liên kết sâu tới đúng món ăn trên thực đơn quán.
  * Tùy biến món ăn theo nguyên liệu và quản lý giỏ hàng.
  * Áp dụng mã ưu đãi ràng buộc (Coupon Constraint Engine) với cơ chế tự động gỡ bỏ (Auto-removal) khi giảm số lượng món.
  * Thanh toán đa phương thức qua cổng Stripe Checkout hoặc tiền mặt khi nhận hàng (COD); theo dõi lịch sử giao dịch và xuất biên nhận/hóa đơn điện tử dạng xem và in.
  * Xem lịch sử đơn hàng (sắp xếp mới nhất lên đầu), theo dõi tiến độ giao vận và hủy đơn đang chờ.
  * Gửi, chỉnh sửa, xóa đánh giá sao và bình luận nhận xét cho từng nhà hàng hoặc từng món ăn trong đơn hàng đã hoàn thành.
* **Phân hệ Chủ nhà hàng:**
  * Khởi tạo và cập nhật hồ sơ nhà hàng, giờ mở cửa.
  * Quản lý danh mục món ăn (Category) kèm kiểm tra chống trùng tên danh mục.
  * Quản lý thực đơn: thêm món mới, cập nhật giá, trạng thái sẵn có, món chay.
  * Quản lý kho nguyên liệu thông minh: tạo nhóm nguyên liệu (Ingredient Category) và nguyên liệu cụ thể (IngredientsItem), định lượng số lượng tồn kho (`quantity`), đơn vị tính (`unit`), thiết lập ngưỡng cảnh báo an toàn (`minThreshold`) và xem nhật ký xuất nhập kho (`InventoryLog`).
  * Quản lý đơn hàng: tiếp nhận các đơn hàng mới nhất xếp trên cùng kèm nhãn phương thức thanh toán (`STRIPE`/`COD`), điều phối trạng thái tuân thủ Máy trạng thái đơn hàng (State Guard) và tự động hoàn kho nếu hủy đơn.
  * Tiếp nhận thông báo đơn hàng mới tức thời theo thời gian thực (Real-time WebSocket alerts) kèm chuông báo 3 nốt tạo trực tiếp trên trình duyệt mà không cần làm mới trang.
  * Tương tác với Trợ lý AI Copilot & Tác tử hành động: tra cứu báo cáo kinh doanh theo thời gian thực, nhận cảnh báo nguyên liệu chạm ngưỡng và bấm nút **Tác tử AI 1-Click** để thực thi tức thì các quyết định vận hành: (i) Tạm khóa hoặc mở bán lại món ăn theo nguyên liệu sắp cạn (`LOCK_FOOD_AVAILABILITY`); (ii) Khởi tạo chiến dịch ưu đãi kích cầu động theo $\text{AOV} \times 1,25$ (`CREATE_RESTAURANT_COUPON`).
  * Tạo sự kiện khuyến mãi (`Events`) ẩm thực quảng bá quán kèm mã giảm giá tự đồng bộ sang `Coupon` với cơ chế cập nhật lại mã nếu trùng tên, không tạo bản ghi thừa.
* **Phân hệ Super Admin:**
  * Quản lý tài khoản toàn sàn (khóa/mở tài khoản, phân quyền).
  * Kiểm duyệt và xóa nhà hàng vi phạm.
  * Kiểm duyệt đánh giá theo từng nhà hàng được chọn và xóa các bài đánh giá vi phạm chuẩn mực.
  * Tương tác với **Platform Executive AI Copilot & AI Sentinel Kiểm duyệt 2 tầng**: giám sát GMV toàn sàn, CSAT và kích hoạt các quyết định tác tử 1-Click: (i) Duyệt hàng đợi đánh giá vi phạm từ bộ lọc 2 tầng bảo vệ khiếu nại vệ sinh có thật (`MODERATE_REVIEW`); (ii) Kích hoạt chiến dịch khuyến mãi toàn sàn theo $\text{AOV}$ động $\times 1,30$ (`CREATE_GLOBAL_COUPON`).
  * Quản trị mã giảm giá toàn sàn (Global Coupons).
  * Theo dõi báo cáo thống kê doanh thu và biểu đồ chỉ số vận hành toàn sàn.
* **Cơ chế Phân quyền Giao diện và Kiểm soát Điều hướng (Role-based Navbar Guard):**
  * Thanh điều hướng Navbar tự động thích ứng theo vai trò: đối với tài khoản Chủ nhà hàng và Super Admin, hệ thống tự động ẩn biểu tượng Giỏ hàng và Tìm kiếm món để giữ sự tập trung cho nghiệp vụ quản trị; đồng thời điều hướng khi nhấn vào Logo về thẳng Bảng điều khiển Quản trị (`/admin/restaurant`).
  * Phản hồi trạng thái xác thực trực quan (Visual Auth Alerts): hiển thị thông báo lỗi thân thiện (Material-UI Alert) trên form Đăng nhập và Đăng ký khi sai mật khẩu hoặc trùng email.

### 3.2.2. Yêu cầu Phi Chức năng
* **Hiệu năng & Tốc độ phản hồi:** Thời gian phản hồi các thao tác truy vấn dữ liệu CSDL thông thường (lấy danh sách quán, tải thực đơn, truy xuất cache thống kê) hướng tới dưới 500 ms ở tải trung bình (ngưỡng này không áp dụng cho các endpoint có bước suy luận gọi LLM đám mây bên ngoài như trợ lý AI Concierge hay Copilot); thông báo đơn hàng qua kênh WebSocket truyền đẩy tức thời theo sự kiện thay vì chờ hết chu kỳ thăm dò HTTP Polling.
* **Bảo mật & An toàn thông tin:** Mật khẩu được mã hóa một chiều bằng BCrypt; các API quản trị và giao dịch được bảo vệ bằng JWT, RBAC và kiểm tra quyền sở hữu tài nguyên (`AdminAuthorizationService`) chống truy cập chéo nhà hàng chéo nhà hàng; WebSocket xác thực JWT ở bước bắt tay; không lưu trữ thông tin thẻ thanh toán nhạy cảm (tuân thủ PCI DSS qua Stripe kèm xác thực chữ ký Webhook).
* **Tính toàn vẹn (ACID) & Sẵn sàng:** Giao dịch đặt hàng và trừ kho bọc trong `@Transactional` bảo đảm rollback khi lỗi tồn kho; động cơ AI có cơ chế dự phòng bộ quy tắc dự phòng viết bằng Java cục bộ khi mất API đám mây.
* **Khả năng tương thích & Giao diện:** Thiết kế giao diện Dark Mode tương thích mượt mà trên mọi trình duyệt hiện đại và co giãn linh hoạt trên máy tính, máy tính bảng và điện thoại.

## 3.3. Biểu đồ Ca sử dụng Tổng quát
Dưới đây là biểu đồ ca sử dụng tổng quát của hệ thống Online Food Ordering:

![Biểu đồ Use Case tổng quát của hệ thống](figures/fig_usecase_general.png)

## 3.4. Đặc tả Chi tiết các Ca sử dụng Tiêu biểu
Dưới đây là các bảng đặc tả chi tiết cho 11 ca sử dụng quan trọng nhất trong hệ thống:

### Bảng 3.1: Đặc tả ca sử dụng Đăng ký tài khoản mới (UC-01)
* **Tên ca sử dụng:** Đăng ký tài khoản mới (Signup with Role Sanitization)
* **Tác nhân:** Khách hàng, Chủ nhà hàng mới
* **Mô tả:** Người dùng tạo tài khoản mới trong hệ thống với vai trò Khách hàng hoặc Chủ nhà hàng, đồng thời tự động tạo giỏ hàng trống và cấp phát JWT.
* **Tiền điều kiện:** Người dùng truy cập hệ thống và chưa đăng nhập.
* **Hậu điều kiện:** Bản ghi User được lưu vào CSDL; giỏ hàng trống được gán; mã JWT được trả về và lưu ở trình duyệt.
* **Luồng cơ bản:**
  1. Người dùng mở hộp thoại Đăng ký trên thanh điều hướng.
  2. Người dùng điền Họ tên, Email, Mật khẩu và chọn vai trò (Customer hoặc Restaurant Owner).
  3. Người dùng nhấn nút "Đăng ký".
  4. Hệ thống kiểm tra tính duy nhất của Email trong CSDL.
  5. Hệ thống xác minh vai trò được yêu cầu có hợp lệ hay không (không được phép là ROLE_ADMIN).
  6. Hệ thống mã hóa mật khẩu bằng thuật toán BCrypt.
  7. Hệ thống lưu bản ghi User vào CSDL và tự động tạo mới một Cart trống gắn với User đó.
  8. Hệ thống sinh mã JWT và trả về thông tin đăng nhập thành công kèm vai trò.
  9. Phía Client lưu JWT vào localStorage và tự động điều hướng người dùng.
* **Luồng thay thế:**
  * 4a. Email đã tồn tại: Hệ thống thông báo lỗi `"Email is already used with another account"`.
  * 5a. Người dùng gửi vai trò ROLE_ADMIN: Hệ thống từ chối yêu cầu và báo lỗi `"Registration as ADMIN is not allowed."`.
* **Luồng ngoại lệ:** Lỗi kết nối CSDL $\to$ Thông báo lỗi máy chủ và yêu cầu thử lại sau.

### Bảng 3.2: Đặc tả ca sử dụng Đăng nhập tài khoản (UC-02)
* **Tên ca sử dụng:** Đăng nhập tài khoản (Signin & JWT Issuance)
* **Tác nhân:** Khách hàng, Chủ nhà hàng, Quản trị viên Super Admin
* **Mô tả:** Xác thực danh tính người dùng bằng Email và Mật khẩu, cấp phát mã JWT truy cập tài nguyên.
* **Tiền điều kiện:** Người dùng đã có tài khoản trong hệ thống.
* **Hậu điều kiện:** Đăng nhập thành công, lưu mã JWT và cập nhật trạng thái người dùng trong Redux Store.
* **Luồng cơ bản:**
  1. Người dùng mở modal đăng nhập và nhập Email, Mật khẩu.
  2. Người dùng nhấn nút "Đăng nhập".
  3. Hệ thống tìm kiếm tài khoản theo Email và so khớp mật khẩu băm với BCrypt.
  4. Hệ thống nạp quyền hạn (Authorities) của người dùng vào Spring SecurityContext.
  5. Hệ thống sinh mã JWT có thời hạn và trả về Client kèm vai trò người dùng.
  6. Phía Client lưu JWT, gọi API lấy thông tin người dùng và giỏ hàng, cập nhật Store Redux.
  7. Hệ thống chuyển hướng người dùng đến trang phù hợp với quyền hạn.
* **Luồng thay thế:**
  * 3a. Sai email hoặc mật khẩu: Hệ thống ném ngoại lệ `BadCredentialsException`, trả về mã lỗi 401 kèm thông báo sai thông tin.
* **Luồng ngoại lệ:** Mất kết nối máy chủ $\to$ Báo lỗi kết nối mạng.

### Bảng 3.3: Đặc tả ca sử dụng Tùy biến món ăn & Quản lý giỏ hàng (UC-03)
* **Tên ca sử dụng:** Tùy biến món ăn & Quản lý giỏ hàng
* **Tác nhân:** Khách hàng
* **Mô tả:** Khách hàng chọn món ăn, tùy chọn các nguyên liệu theo sở thích, thêm vào giỏ hàng hoặc điều chỉnh số lượng.
* **Tiền điều kiện:** Khách hàng đã đăng nhập tài khoản.
* **Hậu điều kiện:** Bảng `cart` và `cart_item` trên CSDL được cập nhật chính xác các món và tổng tiền tạm tính.
* **Luồng cơ bản:**
  1. Khách hàng xem danh sách món ăn của một nhà hàng.
  2. Khách hàng nhấn vào món ăn, giao diện mở hộp thoại cho phép chọn thêm nguyên liệu (thêm phô mai, cay vừa, thêm thịt...).
  3. Khách hàng nhấn "Thêm vào giỏ hàng".
  4. Hệ thống kiểm tra món ăn có sẵn hàng không (`available == true`).
  5. Hệ thống thêm một `CartItem` mới vào giỏ hàng với danh sách nguyên liệu đã chọn.
  6. Hệ thống tính toán lại tổng tiền tạm tính của giỏ hàng và lưu vào bảng `cart`.
  7. Giao diện cập nhật biểu tượng giỏ hàng và thông báo món đã được thêm thành công.
* **Luồng thay thế:**
  * 4a. Món ăn đã hết hàng: Hệ thống từ chối và hiển thị cảnh báo món không khả dụng.
  * 5a. Khách hàng điều chỉnh số lượng (+/-) hoặc xóa món trong Giỏ hàng: Hệ thống cập nhật `CartItem` tương ứng và tính lại tổng tiền.

### Bảng 3.4: Đặc tả ca sử dụng Áp dụng mã giảm giá ràng buộc (UC-04)
* **Tên ca sử dụng:** Áp dụng mã giảm giá ràng buộc (Coupon Constraint Engine)
* **Tác nhân:** Khách hàng
* **Mô tả:** Thẩm định điều kiện ngưỡng giá trị đơn hàng tối thiểu, tính toán chiết khấu và tự động gỡ mã nếu không còn đủ điều kiện.
* **Tiền điều kiện:** Giỏ hàng có ít nhất một món ăn và người dùng đang ở trang Giỏ hàng.
* **Hậu điều kiện:** Mã ưu đãi được áp dụng hợp lệ, hiển thị số tiền được giảm và tổng thanh toán mới.
* **Luồng cơ bản:**
  1. Khách hàng nhập mã (ví dụ: `GIAM10%`) hoặc click nút "Áp dụng" từ danh sách mã khả dụng.
  2. Giao diện mã hóa URL (`encodeURIComponent`) và gửi yêu cầu thẩm định tới Backend: `/api/coupons/validate`.
  3. Hệ thống tìm kiếm mã trong CSDL, kiểm tra trạng thái kích hoạt (`active == true`).
  4. Hệ thống tính toán tổng tiền các món thuộc phạm vi áp dụng (theo từng nhà hàng hoặc toàn sàn).
  5. Hệ thống so sánh tổng tiền này với giá trị đơn hàng tối thiểu (`minimumOrderValue`).
  6. Nếu thỏa mãn điều kiện, hệ thống tính toán số tiền giảm (theo % hoặc số tiền cố định) với logic chặn biên `Math.max(0, Math.min(discount, applicableTotal))`.
  7. Giao diện hiển thị huy hiệu mã đã áp dụng thành công và cập nhật số tiền chiết khấu.
* **Luồng thay thế:**
  * 3a. Mã không tồn tại hoặc hết hiệu lực: Báo lỗi "Mã giảm giá không hợp lệ hoặc đã hết hạn".
  * 5a. Tổng tiền chưa đạt ngưỡng tối thiểu: Báo lỗi "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng mã".
  * 6a. Khách hàng giảm số lượng món khiến tổng tiền rơi xuống dưới ngưỡng tối thiểu: Cơ chế **Auto-removal** tại Client tự động gỡ bỏ mã và thông báo cho người dùng.

### Bảng 3.5: Đặc tả ca sử dụng Thanh toán Đa phương thức (Stripe Checkout & COD) (UC-05)
* **Tên ca sử dụng:** Thanh toán Đa phương thức (Stripe Checkout & COD)
* **Tác nhân:** Khách hàng, Cổng thanh toán Stripe
* **Mô tả:** Khách hàng chọn thanh toán trực tuyến qua cổng Stripe hoặc tiền mặt khi nhận hàng (COD) và xem hóa đơn điện tử.
* **Tiền điều kiện:** Khách hàng đã chọn địa chỉ nhận hàng và có sản phẩm trong giỏ hàng.
* **Hậu điều kiện:** Đơn hàng lưu kèm `paymentMethod` (`STRIPE` hoặc `COD`), trừ kho tự động, giỏ hàng được làm sạch; với Stripe trạng thái chuyển thành `PAID`.
* **Luồng cơ bản:**
  1. Khách hàng chọn phương thức thanh toán (`STRIPE` hoặc `COD`) tại Giỏ hàng và nhấn Đặt hàng.
  2. Hệ thống tạo bản ghi `Order` ở trạng thái `PENDING` kèm `paymentMethod`, trừ kho và phát WebSocket tới quán.
  3. Nếu chọn Stripe: Hệ thống gọi Stripe SDK tạo Session thanh toán và chuyển hướng tới Stripe Checkout.
  4. Khách hàng nhập thông tin thẻ hợp lệ và xác nhận thanh toán.
  5. Stripe xử lý giao dịch thành công và chuyển hướng về `/payment/success/:id`.
  6. Phía Client kích hoạt `PUT /api/order/{id}/complete-payment` (đã mở khóa `permitAll` an toàn).
  7. Máy chủ cập nhật trạng thái đơn hàng thành `PAID` và hiển thị hóa đơn xác nhận.
* **Luồng thay thế:**
  * 1a. Khách chọn `COD`: Máy chủ trả về `payment_url = null`; ứng dụng chuyển sang `/my-profile/orders` ở trạng thái `PENDING`.
  * 4a. Khách hàng nhấn nút Hủy trên Stripe: Stripe chuyển hướng về `/payment/fail`; đơn hàng giữ nguyên `PENDING`.

### Bảng 3.6: Đặc tả ca sử dụng Quản lý thực đơn và kho nguyên liệu (UC-06)
* **Tên ca sử dụng:** Quản lý thực đơn & Kho nguyên liệu của nhà hàng
* **Tác nhân:** Chủ nhà hàng (Restaurant Owner)
* **Mô tả:** Chủ quán thêm, sửa, xóa món ăn, thiết lập giá bán, cập nhật trạng thái còn/hết hàng và quản lý nguyên liệu.
* **Tiền điều kiện:** Chủ nhà hàng đã đăng nhập và sở hữu một nhà hàng trên hệ thống.
* **Hậu điều kiện:** Dữ liệu thực đơn và nguyên liệu được cập nhật tức thời trên CSDL.
* **Luồng cơ bản:**
  1. Chủ nhà hàng truy cập trang quản trị nhà hàng và chọn mục "Menu" hoặc "Ingredients".
  2. Để thêm món ăn mới: Chủ quán nhấn "Tạo món mới", nhập tên món, mô tả, giá tiền, chọn danh mục, gán các nhóm nguyên liệu và tải lên hình ảnh món ăn.
  3. Chủ quán nhấn nút "Lưu món ăn".
  4. Hệ thống kiểm tra quyền sở hữu nhà hàng và lưu bản ghi món ăn vào bảng `food`.
  5. Để cập nhật trạng thái còn/hết hàng: Chủ quán gạt nút chuyển trạng thái tại dòng món ăn hoặc nguyên liệu tương ứng.
  6. Hệ thống cập nhật trường `available` hoặc `inStock` trong CSDL.

### Bảng 3.7: Đặc tả ca sử dụng Tiếp nhận và Kiểm soát Máy trạng thái Đơn hàng (UC-07)
* **Tên ca sử dụng:** Tiếp nhận & Kiểm soát Máy trạng thái Đơn hàng (Order Fulfillment)
* **Tác nhân:** Chủ nhà hàng
* **Mô tả:** Chủ quán xem danh sách đơn sắp xếp mới nhất lên đầu kèm nhãn phương thức thanh toán và điều phối chuyển trạng thái hợp lệ.
* **Tiền điều kiện:** Chủ quán đăng nhập vào Bảng điều khiển quản trị nhà hàng.
* **Hậu điều kiện:** Trạng thái đơn hàng tuân thủ bộ kiểm tra trạng thái đơn hàng; tự động hoàn kho nếu hủy đơn và phát sóng WebSocket.
* **Luồng cơ bản:**
  1. Chủ quán chọn mục "Đơn hàng" trên thanh menu quản trị.
  2. Hệ thống truy vấn `/api/admin/order/restaurant/{id}` (sắp xếp `ORDER BY createdAt DESC, id DESC`).
  3. Bảng hiển thị danh sách đơn kèm huy hiệu `STRIPE`/`COD` và trạng thái hiện tại.
  4. Chủ quán chọn cập nhật trạng thái tuần tự (`PAID` $\to$ `OUT_FOR_DELIVERY` $\to$ `COMPLETED` hoặc `CANCELLED`).
  5. Hệ thống gửi yêu cầu API qua phương thức `PUT /api/admin/order/{id}/{status}` kèm tham số trạng thái mới.
  6. Máy chủ áp dụng **bộ kiểm tra trạng thái đơn hàng**: chặn sửa đơn kết thúc và chặn đơn Stripe chưa thanh toán nhảy cóc; lưu trạng thái mới và phát sóng WebSocket.
* **Luồng thay thế:**
  * 4a. Chủ quán hủy đơn (`CANCELLED`): Kích hoạt `restoreStockForOrder(order)` hoàn trả nguyên liệu vào kho và ghi log `AUTO_RESTORE`.

### Bảng 3.8: Đặc tả ca sử dụng Kiểm duyệt đánh giá và Quản trị toàn sàn (UC-08)
* **Tên ca sử dụng:** Kiểm duyệt đánh giá & Quản trị toàn sàn của Super Admin
* **Tác nhân:** Quản trị viên tối cao (Super Admin)
* **Mô tả:** Quản trị viên theo dõi các chỉ số tổng thể, kiểm duyệt và xóa các bài đánh giá vi phạm chuẩn mực, loại bỏ các nhà hàng không đạt tiêu chuẩn.
* **Tiền điều kiện:** Người dùng đăng nhập với tài khoản có vai trò `ROLE_ADMIN`.
* **Hậu điều kiện:** Đánh giá hoặc nhà hàng vi phạm bị loại bỏ vĩnh viễn khỏi CSDL.
* **Luồng cơ bản:**
  1. Super Admin đăng nhập và truy cập phân hệ quản trị toàn sàn.
  2. Admin chọn mục "Reviews" để xem toàn bộ đánh giá của khách hàng trên toàn bộ các món ăn và nhà hàng.
  3. Admin phát hiện một bài đánh giá có ngôn từ phản cảm hoặc mang tính spam phá hoại.
  4. Admin nhấn nút "Xóa đánh giá vi phạm".
  5. Hệ thống gửi yêu cầu `DELETE /api/admin/reviews/{reviewId}` kèm mã JWT của Admin.
  6. Máy chủ xác thực quyền `ROLE_ADMIN`, thực thi thao tác xóa bản ghi trong bảng `review`.
  7. Hệ thống cập nhật lại danh sách đánh giá và tính toán lại điểm số sao trung bình của món ăn.
  8. Admin nhận được thông báo đã gỡ bỏ thành công đánh giá vi phạm.

### Bảng 3.9: Đặc tả ca sử dụng Tham vấn & Gợi ý Hành động Có Kiểm soát (UC-09)
* **Tên ca sử dụng:** Tham vấn Quản trị & Gợi ý Hành động Có Kiểm soát (AI Copilot)
* **Mã ca sử dụng:** UC-09
* **Tác nhân:** Chủ nhà hàng (Restaurant Owner), Quản trị viên Sàn (Super Admin)
* **Mô tả:** Cho phép Chủ quán và Super Admin tra cứu chỉ số vận hành theo thời gian thực, nhận phân tích từ Google Gemini 2.5 Flash (hoặc bộ quy tắc dự phòng viết bằng Java dự phòng) kèm thẻ gợi ý hành động có cấu trúc chờ người quản trị xác nhận thi hành 1-Click.
* **Tiền điều kiện:** Người dùng đã đăng nhập với vai trò `ROLE_RESTAURANT_OWNER` (đúng nhà hàng sở hữu) hoặc `ROLE_ADMIN`.
* **Hậu điều kiện:** Hiển thị 4 thẻ KPI theo vai trò, phản hồi Markdown và thẻ đề xuất hành động (`agentAction`) sẵn sàng thực thi xuống CSDL sau khi xác nhận.
* **Luồng cơ bản:**
  1. Người quản trị chọn mục "Trợ lý AI Copilot" trên thanh điều hướng.
  2. Giao diện gọi `GET /api/admin/ai/copilot/quick-insights/{id}` (với `0` cho Super Admin) qua `AdminAuthorizationService` và hiển thị 4 thẻ KPI tương ứng vai trò.
  3. Người quản trị nhập câu hỏi hoặc bấm câu hỏi gợi ý (Chủ quán: cảnh báo kho; Super Admin: kiểm duyệt đánh giá).
  4. Hệ thống gửi `POST /api/admin/ai/copilot/chat`.
  5. Backend tổng hợp số liệu từ DB, gửi tới Google Gemini 2.5 Flash để sinh phân tích kèm thẻ hành động có cấu trúc `<<<AGENT_ACTION>>>` (được `parseGeminiAgentAction()` kiểm chứng lại trên CSDL) hoặc rơi về `determineAgentAction()` + bộ quy tắc dự phòng viết bằng Java khi ngoại tuyến.
  6. Phía Client hiển thị báo cáo Markdown kèm thẻ **Gợi ý Hành động AI** (hoặc hàng đợi duyệt đa bình luận).
  7. Người dùng bấm nút xác nhận (có người dùng xác nhận): Hệ thống thực thi khóa món theo nguyên liệu sắp cạn (`PUT /api/admin/food/{foodId}`), phát hành mã kích cầu AOV động (`POST /api/admin/coupons/...`) hoặc gỡ đánh giá vi phạm (`DELETE /api/reviews/{reviewId}`).
* **Luồng thay thế:**
  * 5a. Gemini API quá hạn hoặc chưa cấu hình Key: bộ quy tắc dự phòng viết bằng Java phân tách vai trò (Owner DSS vs. AI Sentinel) lập tức trả về phân tích và `agentAction` nội bộ từ dữ liệu SQL.

### Bảng 3.10: Đặc tả ca sử dụng Cảnh báo Đơn hàng Thời gian thực và Trừ Kho Tự động (UC-10)
* **Tên ca sử dụng:** Cảnh báo Đơn hàng Thời gian thực & Quản lý Tồn kho Tự động
* **Mã ca sử dụng:** UC-10
* **Tác nhân:** Khách hàng (kích hoạt), Chủ nhà hàng (tiếp nhận), WebSocket Server
* **Mô tả:** Khi khách hàng hoàn tất đặt đơn, hệ thống tự động khấu trừ định lượng nguyên liệu trong kho bếp và phát sóng thông báo đẩy qua kênh WebSocket kèm chuông báo tức thời đến màn hình quản trị của chủ quán.
* **Tiền điều kiện:** Khách hàng thực hiện đặt đơn thành công; Chủ quán đang mở màn hình quản trị và duy trì kết nối WebSocket.
* **Hậu điều kiện:** Số lượng nguyên liệu chế biến giảm tương ứng trong CSDL; bản ghi `InventoryLog` được lưu; đơn hàng mới xuất hiện ngay lập tức trên bảng điều khiển của chủ quán kèm chuông reo.
* **Luồng cơ bản:**
  1. Khách hàng nhấn xác nhận đặt hàng tại màn hình thanh toán.
  2. Backend kiểm tra và lưu đơn hàng mới vào bảng `orders`.
  3. Phương thức `depleteStockForOrder` gom lượng tiêu thụ vào `TreeMap` theo thứ tự ID nguyên liệu tăng dần (tránh deadlock) và gọi truy vấn SQL nguyên tử có điều kiện `atomicDepleteStock` để khấu trừ số lượng tồn kho.
  4. Hệ thống ghi nhật ký xuất kho với hành động `AUTO_DEPLETION` vào bảng `inventory_log`. Nếu bất kỳ nguyên liệu nào chạm ngưỡng 0, hệ thống tự động khóa món ăn liên quan trên thực đơn (`available = false`).
  5. Backend đóng gói thông tin đơn hàng thành đối tượng `OrderNotificationDTO` và gọi `broadcastToRestaurant`.
  6. WebSocket Server gửi tin nhắn JSON tới toàn bộ các kết nối đang mở của nhà hàng.
  7. Phía Client nhận gói tin qua `OrderNotificationListener.jsx`, kích hoạt hàm `playOrderChime()` tạo chuông 3 âm sắc (E5 $\to$ G#5 $\to$ B5) qua Web Audio API và cập nhật danh sách đơn hàng mà không cần tải lại trang.
* **Luồng thay thế:**
  * 2a. Đơn hàng sau đó bị khách hoặc chủ quán hủy (`CANCELLED`): Backend kích hoạt `restoreStockForOrder`, hoàn trả lại số lượng tồn kho nguyên liệu, ghi log `AUTO_RESTORE` và gửi thông báo qua WebSocket để chủ quán dừng chuẩn bị món.
* **Luồng ngoại lệ:** Kết nối WebSocket bị ngắt do mạng gián đoạn: Phía Frontend có cơ chế tự động kết nối lại (Auto-reconnect) định kỳ 3 giây một lần.

### Bảng 3.11: Đặc tả ca sử dụng Tư vấn Ẩm thực Khách hàng AI Concierge & Weighted Hybrid RAG (UC-11)
* **Tên ca sử dụng:** Tư vấn Ẩm thực Khách hàng qua Trợ lý AI Concierge (Weighted Hybrid RAG)
* **Mã ca sử dụng:** UC-11
* **Tác nhân:** Khách hàng / Khách vãng lai (Customer / Guest)
* **Mô tả:** Cho phép người dùng truy cập nền tảng tương tác với Widget Trợ lý Ẩm thực để được gợi ý món thực tế qua Weighted Hybrid RAG, xem mã giảm giá hiệu lực và điều hướng trực tiếp tới đúng món ăn tại nhà hàng.
* **Tiền điều kiện:** Người dùng mở giao diện khách hàng (không bắt buộc đăng nhập).
* **Hậu điều kiện:** Nhận được thẻ món ăn trực quan khớp ngữ cảnh thực tế từ DB và mở nhanh thực đơn tại món được gợi ý.
* **Luồng cơ bản:**
  1. Backend nạp danh mục món ăn và làm nóng bất đồng bộ bộ nhớ đệm vector (`gemini-embedding-001`) khi ứng dụng khởi động; đồng thời `Chatbot.jsx` nạp ngữ cảnh gợi ý nhanh từ `GET /api/food/popular` và `GET /api/coupons`.
  2. Người dùng bấm biểu tượng Chat nổi góc phải và chọn câu hỏi gợi ý hoặc nhập mô tả nhu cầu tự nhiên (khẩu vị, món chay, ngân sách).
  3. Frontend gửi yêu cầu tới `POST /api/chat/concierge`; Backend chạy truy xuất **Weighted Hybrid RAG** (0,20 BM25 + 0,80 Dense Cosine hợp nhất RRF $k=60$) chọn Top 12 món nhồi vào Gemini 2.5 Flash và kiểm chứng `dishId` (bắt buộc dùng mã món thật từ CSDL).
  4. Giao diện kết xuất thẻ món ăn giàu thông tin gồm ảnh thực tế, giá bán, tên quán, mẹo mã ưu đãi và nút "Xem Quán & Đặt Món Ngay".
  5. Khách hàng bấm nút: điều hướng tới `/restaurant/{city}/{name}/{id}?foodId={foodId}`, tự động cuộn mượt và làm nổi bật món ăn đó.
* **Luồng thay thế:**
  * 3a. Mất kết nối API hoặc chưa cấu hình Gemini Key: Client kích hoạt tầng dự phòng xếp hạng trọng số **WSM** ($w_1=0,60; w_2=0,25; w_3=0,15$) dựa trên dữ liệu cửa hàng đã nạp.

---

\newpage

# CHƯƠNG 4. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG

## 4.1. Kiến trúc Hệ thống Tổng thể và Sơ đồ Triển khai
Hệ thống được thiết kế theo mô hình kiến trúc phân tầng 3 lớp (3-Tier Architecture) phân tách rõ ràng giữa Client, Server và Database. Sơ đồ triển khai vật lý được minh họa trong hình dưới:

![Sơ đồ Triển khai Vật lý của Hệ thống (Deployment Diagram)](figures/fig_deployment.png)

### Sơ đồ Kiến trúc Phân hệ Trí tuệ Nhân tạo và Thuật toán Thông minh
Nhằm làm sáng tỏ năng lực cốt lõi của đề tài, sơ đồ kiến trúc các phân hệ AI và thuật toán thông minh được mô hình hóa chi tiết trong hình dưới:

![Kiến trúc Phân hệ Trí tuệ Nhân tạo và Thuật toán Thông minh](figures/fig_ai_architecture.png)

Sơ đồ trên mô tả sự phối hợp đồng bộ giữa 4 phân hệ trí tuệ nhân tạo và giải thuật:
1. **Phân hệ Kiểm duyệt Nội dung 2 tầng (Two-Stage AI Sentinel):** Chấm điểm nghi vấn *thuần văn bản* ở Tầng 1 (cụm 3 ký tự liên tiếp + từ đơn đối chứng với câu mẫu, chịu được sai khác chính tả nhẹ, kết hợp luật Regex bảo vệ khiếu nại vệ sinh) rồi đẩy các ca đạt từ ngưỡng thực nghiệm ($\ge 0,05$) lên Tầng 2 (Gemini Batch Judge) phân 4 nhãn bảo vệ khiếu nại vệ sinh thực phẩm thật.
2. **Phân hệ Truy hồi Thực đơn Weighted Hybrid RAG & Tầng dự phòng WSM:** Backend (`CustomerChatServiceImpl`) kết hợp **BM25** (Unicode NFC + bỏ dấu, trọng số $0,20$) và **Dense Vector** (`gemini-embedding-001`, trọng số $0,80$, tự động cập nhật/xóa cache qua `FoodServiceImpl`) qua **Weighted RRF ($k=60$)** chọn Top 12 món vào Prompt kèm bắt buộc dùng mã món thật từ CSDL; Client trang bị mô hình xếp hạng trọng số **WSM** dự phòng khi ngoại tuyến.
3. **Phân hệ Định giá Kích cầu Động & Kiểm soát Khuyến mãi:** Tác tử AI tính trực tiếp $\text{AOV}$ thực tế đề xuất ngưỡng voucher ($\text{AOV} \times 1,25$ hoặc $1,30$), kết hợp kiểm tra ràng buộc hai đầu và tự động gỡ mã.
4. **Trung tâm Hỗ trợ Ra Quyết định AI Copilot Đa vai trò:** Kết hợp điều tuyến `GeminiModelRouter` (`gemini-2.5-flash` $\to$ `gemini-3.5-flash-lite`, gợi ý thẻ `<<<AGENT_ACTION>>>` được tách JSON gợi ý và kiểm chứng DB), làm sạch trích đoạn đánh giá chống chèn lệnh giả đánh lừa AI (`sanitizeReviewSnippet`) và bộ quy tắc dự phòng viết bằng Java dự phòng điều phối 4 tác vụ xác nhận 1-Click có kiểm soát (có người dùng xác nhận).

## 4.2. Biểu đồ Tuần tự cho các Luồng Nghiệp vụ Cốt lõi
### 4.2.1. Biểu đồ Tuần tự: Đăng ký & Đăng nhập Phân quyền JWT
Quy trình xác thực người dùng, băm mật khẩu bằng BCrypt, chặn leo thang đặc quyền ROLE_ADMIN và tự động tạo giỏ hàng ban đầu:

![Biểu đồ tuần tự ca sử dụng Đăng ký và Đăng nhập xác thực JWT](figures/fig_sequence_auth.png)

### 4.2.2. Biểu đồ Tuần tự: Giỏ hàng và Áp dụng Mã Giảm giá Ràng buộc
Quy trình kiểm tra tính hợp lệ của mã giảm giá, kiểm tra ngưỡng tối thiểu, cơ chế tự động gỡ mã (Auto-removal) và chốt đơn an toàn biên:

![Biểu đồ tuần tự ca sử dụng Giỏ hàng và Áp dụng mã giảm giá ràng buộc](figures/fig_sequence_order_coupon.png)

### 4.2.3. Biểu đồ Tuần tự: Thanh toán Đa phương thức (Stripe Checkout & COD)
Quy trình phân nhánh thanh toán đa phương thức (`COD` vs `STRIPE`), bảo vệ `complete-payment` bằng JWT + kiểm tra chủ đơn + đối soát phiên Stripe, xác thực Webhook chữ ký Stripe và tự hủy đơn quá hạn (`OrderExpirationJob`):

![Biểu đồ tuần tự ca sử dụng Thanh toán Đa phương thức (Stripe Checkout & COD)](figures/fig_sequence_stripe_payment.png)

### 4.2.4. Biểu đồ Tuần tự: Tiếp nhận và Kiểm soát Máy trạng thái Đơn hàng
Quy trình sắp xếp đơn hàng mới nhất lên đầu (`ORDER BY createdAt DESC, id DESC`), kiểm soát chuyển trạng thái hợp lệ (bộ kiểm tra trạng thái đơn hàng) và hoàn kho khi hủy đơn:

![Biểu đồ tuần tự ca sử dụng Tiếp nhận và Kiểm soát Máy trạng thái Đơn hàng](figures/fig_sequence_order_status.png)

### 4.2.5. Biểu đồ Tuần tự: Kiểm duyệt Đánh giá của Super Admin
Quy trình rà soát theo nhà hàng và loại bỏ các bình luận tiêu cực, độc hại khỏi hệ thống:

![Biểu đồ tuần tự ca sử dụng Kiểm duyệt đánh giá và nhà hàng vi phạm](figures/fig_sequence_admin_review.png)

### 4.2.6. Biểu đồ Tuần tự: Cảnh báo Đơn hàng WebSocket và Tác tử AI Copilot
Quy trình truyền thông thời gian thực và điều phối Tác tử AI hành động được mô tả trong hình dưới:

![Biểu đồ tuần tự Cảnh báo WebSocket và Tác tử AI Copilot Đa vai trò](figures/fig_sequence_websocket_ai.png)

Sơ đồ trên minh họa sự phối hợp nhịp nhàng giữa hai luồng kỹ thuật nâng cao:
1. **Luồng cảnh báo tức thời & Trừ kho tự động:** Khi khách hàng tạo đơn hàng thành công tại `OrderServiceImpl`, hệ thống tự động kích hoạt dịch vụ kho `IngredientsServiceImpl.depleteStockForOrder` để khấu trừ định lượng nguyên liệu và ghi bản ghi biến động vào bảng `inventory_log`. Ngay sau đó, đối tượng thông báo `OrderNotificationDTO` được đẩy tới `OrderWebSocketHandler.broadcastToRestaurant`. Tại trình duyệt của chủ nhà hàng, component `OrderNotificationListener.jsx` bắt sự kiện, gọi bộ tổng hợp âm thanh `playOrderChime()` tạo chuông ngân 3 nốt nhạc và cập nhật bảng đơn hàng tức thì mà không cần làm mới trang.
2. **Luồng Gợi ý Hành động AI Copilot Đa vai trò:** Khi Chủ quán hoặc Super Admin gửi truy vấn tại `AiCopilot.jsx`, lớp `AdminAuthorizationService` xác minh quyền sở hữu trước khi `AiCopilotServiceImpl` thu thập số liệu thực tế theo vai trò, gửi tới **Google Gemini 2.5 Flash** để bóc tách thẻ gợi ý `<<<AGENT_ACTION>>>` (qua bước `parseGeminiAgentAction()` kiểm chứng trên CSDL, hoặc rơi về `determineAgentAction()` + bộ quy tắc dự phòng viết bằng Java khi ngoại tuyến), hỗ trợ 4 tác vụ xác nhận 1-Click có kiểm soát (có người dùng xác nhận):
   * *Chủ quán 1 (`LOCK_FOOD_AVAILABILITY`):* Gom nhóm và tạm khóa phòng ngừa món dùng nguyên liệu chạm ngưỡng an toàn (`PUT /api/admin/food/{foodId}`).
   * *Chủ quán 2 (`CREATE_RESTAURANT_COUPON`):* Phát hành mã kích cầu với ngưỡng động theo $\text{AOV} \times 1,25$ (`POST /api/admin/coupons/restaurant/{id}`).
   * *Super Admin 1 (`MODERATE_REVIEW`):* Chạy kiểm duyệt 2 tầng và trả về hàng đợi các đánh giá vi phạm/chờ duyệt (`DELETE /api/reviews/{reviewId}`), bảo vệ khiếu nại vệ sinh thực phẩm thật.
   * *Super Admin 2 (`CREATE_GLOBAL_COUPON`):* Kích hoạt chiến dịch khuyến mãi toàn sàn theo ngưỡng động $\text{AOV} \times 1,30$ (`POST /api/admin/coupons/global`).

### 4.2.7. Biểu đồ Tuần tự: Tư vấn Ẩm thực Khách hàng AI Concierge (Weighted Hybrid RAG)
Quy trình khởi tạo/đồng bộ vector cache (tự làm mới hoặc xóa khi thực đơn đổi qua `FoodServiceImpl`), truy xuất Weighted Hybrid RAG (0,20 BM25 + 0,80 Dense RRF $k=60$), kiểm chứng `dishId` (bắt buộc dùng mã món thật từ CSDL), tầng dự phòng xếp hạng trọng số WSM và điều hướng deep-link `?foodId={id}` cho khách hàng:

![Biểu đồ tuần tự Tư vấn Ẩm thực Khách hàng qua AI Concierge (Menu Catalog RAG)](figures/fig_sequence_chatbot_rag.png)

## 4.3. Thiết kế Cơ sở Dữ liệu
### 4.3.1. Mô hình Thực thể Liên kết (ERD) Hoàn chỉnh
Cơ sở dữ liệu của hệ thống gồm 21 bảng/thực thể chuẩn hóa 3NF:

![Mô hình Thực thể Liên kết (ERD) Hoàn chỉnh 21 Bảng của Hệ thống](figures/fig_erd_full.png)

Mô hình dữ liệu trên bao quát đầy đủ các thực thể cốt lõi: người dùng (`User`), địa chỉ (`Address`), nhà hàng (`Restaurant`), thực đơn món ăn (`Food`), danh mục (`Category`), kho nguyên liệu phân nhóm (`IngredientCategory`, `IngredientsItem`), nhật ký xuất nhập tồn kho (`InventoryLog`), giỏ hàng (`Cart`, `CartItem`), đơn hàng (`Order`, `OrderItem`), mã ưu đãi (`Coupon`), sự kiện (`Events`) và đánh giá nhận xét (`Review`).

### 4.3.2. Từ điển Dữ liệu Chi tiết (Data Dictionary)
* **Bảng `User`:** Lưu thông tin tài khoản người dùng (`id`, `fullName`, `email`, `password`, `role`).
* **Bảng `Restaurant`:** Lưu thông tin nhà hàng (`id`, `owner_id`, `address_id`, `name`, `description`, `cuisineType`, `openingHours`, `open`, `registrationDate`).
* **Bảng `Food`:** Thực đơn món ăn (`id`, `restaurant_id`, `category_id`, `name`, `description`, `price`, `available`, `isVegetarian`, `isSeasonal`, `creationDate`).
* **Bảng `IngredientsItem`:** Kho nguyên liệu chế biến định lượng tồn kho (`id`, `restaurant_id`, `category_id`, `name`, `inStock`, `quantity`, `unit`, `minThreshold`).
* **Bảng `InventoryLog`:** Nhật ký xuất nhập tồn kho tự động (`id`, `restaurantId`, `ingredientId`, `ingredientName`, `actionType`, `changeAmount`, `remainingQuantity`, `unit`, `orderId`, `note`, `createdAt`).
* **Bảng `Cart` & `CartItem`:** Quản lý giỏ hàng và các món tùy biến nguyên liệu của khách hàng.
* **Bảng `Order` & `OrderItem`:** Quản lý đơn đặt hàng, địa chỉ giao nhận, mã giảm giá áp dụng, số tiền chiết khấu, phương thức thanh toán (`paymentMethod`: `STRIPE` | `COD`) và trạng thái đơn hàng.
* **Bảng `Coupon`:** Quản trị mã giảm giá với các thuộc tính (`code`, `discountType`, `discountValue`, `minimumOrderValue`, `active`, `restaurant_id`).
* **Bảng `Events`:** Quản trị các sự kiện khuyến mãi của từng nhà hàng (`name`, `location`, `image`, `startedAt`, `endsAt`, `promoCode`, `discountType`, `discountValue`, `minimumOrderValue`) tự động đồng bộ sinh mã sang `Coupon`.
* **Bảng `Review`:** Đánh giá và số sao bình luận của khách hàng đối với món ăn và nhà hàng.

---

\newpage

# CHƯƠNG 5. XÂY DỰNG VÀ TRIỂN KHAI ỨNG DỤNG

## 5.1. Môi trường Phát triển và Thư viện Sử dụng
* **Hệ điều hành:** Microsoft Windows 11 Pro 64-bit.
* **Backend:** Java 17 LTS / JRE 23, Spring Boot 3.4.0, Spring Security, Spring Data JPA, Spring WebSocket, Hibernate ORM, MySQL 8.0 (`anh_food_yt:3307`), Stripe Java SDK 24.12.0, JJWT 0.11.5, Google Gemini 2.5 Flash API Client.
* **Frontend:** React 19.2.6, Vite 8.0, Redux Toolkit 2.12.0, React-Router-DOM 7.15.1, Material-UI (MUI 9.0.1), TailwindCSS 3.4.19, Recharts 3.8.1, Axios 1.16.1, Formik, Yup, React Slick, Web Audio API Sound Synthesizer.
* **Công cụ & Kiểm thử:** Visual Studio Code, IntelliJ IDEA, Antigravity IDE, Postman, JUnit 5 / MockMvc, JaCoCo 0.8.12, MySQL Workbench.

## 5.2. Cài đặt các Chức năng Quan trọng của Hệ thống
### 5.2.1. Cài đặt Bảo mật Xác thực JWT và Chặn Leo thang Đặc quyền
Tại `AuthController.java`, cơ chế chặn đăng ký trái phép quyền Admin được hiện thực như sau:

```java
@PostMapping("/signup")
public ResponseEntity<AuthResponse> createUserHandler(@RequestBody User user) throws Exception {
    User isEmailExist = userRepository.findByEmail(user.getEmail());
    if (isEmailExist != null) {
        throw new Exception("Email is already used with another account");
    }

    User createdUser = new User();
    createdUser.setEmail(user.getEmail());
    createdUser.setFullName(user.getFullName());
    
    // Ngăn chặn tuyệt đối việc tự đăng ký quyền Admin từ bên ngoài
    if (user.getRole() == USER_ROLE.ROLE_ADMIN) {
        throw new Exception("Registration as ADMIN is not allowed.");
    }
    createdUser.setRole(user.getRole() != null ? user.getRole() : USER_ROLE.ROLE_CUSTOMER);
    createdUser.setPassword(passwordEncoder.encode(user.getPassword()));

    User savedUser = userRepository.save(createdUser);

    // Tự động tạo giỏ hàng trống ngay khi User đăng ký thành công
    Cart cart = new Cart();
    cart.setCustomer(savedUser);
    cartRepository.save(cart);

    UserDetails userDetails = customUserDetailsService.loadUserByUsername(savedUser.getEmail());
    Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(authentication);

    String jwt = jwtProvider.generateToken(authentication);

    AuthResponse authResponse = new AuthResponse();
    authResponse.setJwt(jwt);
    authResponse.setMessage("Register success");
    authResponse.setRole(savedUser.getRole());

    return new ResponseEntity<>(authResponse, HttpStatus.CREATED);
}
```

Bên cạnh đó, để hỗ trợ khách vãng lai (Guest Browsing) tự do khám phá 16 nhà hàng, tìm món và tương tác Chatbot trước khi đăng nhập, `AppConfig.java` mở quyền `permitAll()` cho các API đọc công khai, Chatbot (`/api/chat/**`) và Stripe Webhook có xác thực chữ ký (`/api/stripe/webhook`), trong khi toàn bộ `/api/**` còn lại (bao gồm `PUT /api/order/*/complete-payment`) yêu cầu JWT hợp lệ, kết hợp `AdminAuthorizationService` chống truy cập chéo nhà hàng chéo nhà hàng và `JwtTokenValidator.java` dọn ngữ cảnh an toàn khi token hết hạn.

### 5.2.2. Cài đặt Động cơ Khuyến mãi Ràng buộc (Coupon Constraint Engine)
Tại `OrderServiceImpl.java`, thuật toán tính chiết khấu an toàn biên và kiểm tra ngưỡng đơn hàng tối thiểu:

```java
// Áp dụng Coupon giảm giá nếu có gửi kèm trong yêu cầu đặt hàng
if (orderReq.getCouponCode() != null && !orderReq.getCouponCode().trim().isEmpty()) {
    Optional<Coupon> couponOpt = couponRepository.findByCodeAndRestaurantId(orderReq.getCouponCode(), restaurant.getId());
    if (!couponOpt.isPresent()) {
        Optional<Coupon> globalCouponOpt = couponRepository.findByCode(orderReq.getCouponCode());
        if (globalCouponOpt.isPresent()) {
            couponOpt = globalCouponOpt;
        }
    }
    if (couponOpt.isPresent()) {
        Coupon coupon = couponOpt.get();
        if (coupon.isActive()) {
            long minOrderVal = coupon.getMinimumOrderValue() != null ? coupon.getMinimumOrderValue() : 0L;
            long applicableTotal = 0L;

            if (coupon.getRestaurant() != null) {
                Long couponRestId = coupon.getRestaurant().getId();
                for (OrderItem oi : orderItems) {
                    if (oi.getFood() != null && oi.getFood().getRestaurant() != null 
                        && couponRestId.equals(oi.getFood().getRestaurant().getId())) {
                        applicableTotal += oi.getTotalPrice();
                    }
                }
                if (applicableTotal == 0) {
                    throw new Exception("Mã giảm giá này chỉ áp dụng cho các món ăn của nhà hàng " + coupon.getRestaurant().getName());
                }
                if (applicableTotal < minOrderVal) {
                    throw new Exception("Tổng tiền các món của nhà hàng chưa đạt giá trị tối thiểu " + minOrderVal + " đ để áp dụng.");
                }
            } else {
                applicableTotal = totalPrice;
                if (applicableTotal < minOrderVal) {
                    throw new Exception("Đơn hàng chưa đạt giá trị tối thiểu " + minOrderVal + " đ để áp dụng mã giảm giá này.");
                }
            }

            long discount = 0;
            long discVal = coupon.getDiscountValue() != null ? coupon.getDiscountValue() : 0L;
            String discType = coupon.getDiscountType() != null ? coupon.getDiscountType() : "";
            if ("PERCENTAGE".equalsIgnoreCase(discType)) {
                discount = (applicableTotal * discVal) / 100;
            } else if ("FLAT".equalsIgnoreCase(discType)) {
                discount = discVal;
            }
            // Đảm bảo số tiền giảm không âm và không vượt quá tổng tiền món áp dụng
            discount = Math.max(0, Math.min(discount, applicableTotal));
            createdOrder.setCouponCode(coupon.getCode());
            createdOrder.setDiscountAmount(discount);
            totalPrice = Math.max(0, totalPrice - discount);
        }
    }
}
```

### 5.2.3. Cài đặt Thanh toán Đa phương thức (Stripe Checkout & COD) và Máy trạng thái Đơn hàng
Tại `OrderController.java` và `OrderServiceImpl.java`, hệ thống phân nhánh thanh toán đa phương thức (`STRIPE` vs `COD`), xác thực chặt chẽ `complete-payment` (bắt buộc JWT, kiểm tra chủ đơn `403`, kiểm tra đơn Stripe/trạng thái `PENDING`, xử lý idempotent khi đã `PAID` và đối soát `verifyStripeSessionPaid()` -> `402`) và cài đặt **bộ kiểm tra trạng thái đơn hàng**:

```java
@PutMapping("/order/{orderId}/complete-payment")
public ResponseEntity<?> completePayment(@PathVariable Long orderId,
        @RequestHeader("Authorization") String jwt) {
    try {
        User user = userService.findUserByJwtToken(jwt);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Phiên đăng nhập không hợp lệ."));
        }
        Order order = orderService.findOrderById(orderId);
        if (order.getCustomer() == null || !order.getCustomer().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Bạn không có quyền xác nhận thanh toán cho đơn hàng này."));
        }
        if (!"STRIPE".equalsIgnoreCase(order.getPaymentMethod())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Chỉ đơn hàng thanh toán Stripe mới được xác nhận tại endpoint này."));
        }
        if ("PAID".equalsIgnoreCase(order.getOrderStatus())) {
            return ResponseEntity.ok(order); // Idempotent
        }
        if (!"PENDING".equalsIgnoreCase(order.getOrderStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Đơn hàng không ở trạng thái PENDING."));
        }
        if (!paymentService.verifyStripeSessionPaid(order)) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                    .body(Map.of("message", "Giao dịch chưa được xác nhận đã thanh toán trên Stripe."));
        }
        return ResponseEntity.ok(orderService.updateOrder(orderId, "PAID"));
    } catch (Exception e) {
        log.error("Lỗi hoàn tất thanh toán đơn hàng #{}", orderId, e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Đã xảy ra lỗi hệ thống khi xác nhận thanh toán."));
    }
}
```

Đồng thời, `OrderServiceImpl.updateOrder()` chặn sửa trạng thái các đơn đã kết thúc (`COMPLETED`/`CANCELLED`), cấm đơn Stripe `PENDING` nhảy cóc giao hàng khi chưa thanh toán, tự động hoàn kho khi chủ quán hủy đơn và sắp xếp `ORDER BY o.createdAt DESC, o.id DESC`.

### 5.2.4. Cài đặt Cơ chế Tự động Gỡ bỏ Mã Giảm giá ở Phía Client (Auto-Removal)
Trong tệp giao diện giỏ hàng `Cart.jsx`, thuật toán theo dõi giá trị giỏ hàng được cài đặt thông qua React Hook `useEffect`:

```javascript
// Tự động kiểm tra và gỡ bỏ mã giảm giá nếu giỏ hàng không còn đủ điều kiện
useEffect(() => {
    if (appliedCoupon && cartItems.length > 0) {
        const applicableSubtotal = getApplicableSubtotalForCoupon(appliedCoupon);
        const minOrderValue = appliedCoupon.minimumOrderValue || 0;
        
        if (applicableSubtotal < minOrderValue) {
            setAppliedCoupon(null);
            setPromoError(
                `Mã ${appliedCoupon.code} đã tự động gỡ bỏ do đơn hàng chưa đạt tối thiểu ${minOrderValue.toLocaleString()} đ`
            );
        }
    } else if (cartItems.length === 0 && appliedCoupon) {
        setAppliedCoupon(null);
    }
}, [cartTotal, cartItems]);

// Áp dụng mã giảm giá an toàn ký tự đặc biệt
const applyCouponByCode = async (codeToApply, restId = null) => {
    if (!codeToApply || cartItems.length === 0) return;
    try {
        const targetRestId = restId || restaurantIds[0];
        // Mã hóa URI để bảo vệ ký tự đặc biệt như % khỏi bị chặn bởi Firewall
        const safeCode = encodeURIComponent(codeToApply.trim().toUpperCase());
        const { data } = await api.get(
            `/api/coupons/validate?code=${safeCode}&restaurantId=${targetRestId}`, 
            { headers: { Authorization: `Bearer ${jwt}` } }
        );
        setAppliedCoupon(data);
        setPromoError("");
    } catch (err) {
        setPromoError(err.response?.data?.message || "Mã khuyến mãi không hợp lệ");
    }
};
```

### 5.2.5. Cài đặt Kênh WebSocket Phát sóng Đơn hàng Thời gian thực và Chuông Thuật toán
Nhằm giảm thiểu độ trễ tiếp nhận đơn hàng, hệ thống xây dựng kênh truyền thông thời gian thực bằng Spring WebSocket kết hợp bộ tổng hợp âm thanh tương tác tại Client.

Tại tầng Backend, lớp `OrderWebSocketHandler.java` quản lý các phiên kết nối đồng thời và thực hiện phát sóng sự kiện:

```java
@Component
public class OrderWebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    // Ánh xạ: restaurantId -> Set các phiên WebSocket đang kết nối
    private final Map<Long, Set<WebSocketSession>> restaurantSessions = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionRestaurantMap = new ConcurrentHashMap<>();

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode root = objectMapper.readTree(message.getPayload());
        String type = root.has("type") ? root.get("type").asText() : "";
        if ("SUBSCRIBE_RESTAURANT".equalsIgnoreCase(type) && root.has("restaurantId")) {
            Long restaurantId = root.get("restaurantId").asLong();
            restaurantSessions.computeIfAbsent(restaurantId, k -> ConcurrentHashMap.newKeySet()).add(session);
            sessionRestaurantMap.put(session.getId(), restaurantId);
            // Gửi xác nhận kết nối (ACK) về phía Client
            session.sendMessage(new TextMessage("{\"type\":\"SUBSCRIBE_ACK\",\"status\":\"CONNECTED\"}"));
        }
    }

    public void broadcastToRestaurant(Long restaurantId, OrderNotificationDTO notification) {
        if (restaurantId == null || notification == null) return;
        Set<WebSocketSession> sessions = restaurantSessions.get(restaurantId);
        if (sessions == null || sessions.isEmpty()) return;

        try {
            String jsonPayload = objectMapper.writeValueAsString(notification);
            TextMessage textMessage = new TextMessage(jsonPayload);
            for (WebSocketSession s : sessions) {
                if (s.isOpen()) {
                    s.sendMessage(textMessage);
                }
            }
        } catch (Exception e) {
            System.err.println("[WebSocket] Error broadcasting alert: " + e.getMessage());
        }
    }
}
```

Phía Client tại tệp `soundAlert.js`, thay vì tải tệp âm thanh MP3 nặng nề và dễ bị trình duyệt chặn, ứng dụng sử dụng chuẩn Web Audio API để tổng hợp trực tiếp chuông 3 nốt nhạc hài hòa:

```javascript
export const playOrderChime = () => {
    try {
        const AudioContextClass = window.AudioContext || window.webkitAudioContext;
        if (!AudioContextClass) return;
        const ctx = new AudioContextClass();
        if (ctx.state === 'suspended') ctx.resume();

        // Chuỗi âm thanh chuông 3 nốt nhạc: E5 -> G#5 -> B5 (Hợp âm trưởng vui tươi)
        const notes = [
            { freq: 659.25, start: 0.0, duration: 0.25, volume: 0.25 },
            { freq: 830.61, start: 0.12, duration: 0.30, volume: 0.30 },
            { freq: 987.77, start: 0.24, duration: 0.65, volume: 0.35 }
        ];

        notes.forEach(({ freq, start, duration, volume }) => {
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.type = 'sine';
            osc.frequency.setValueAtTime(freq, ctx.currentTime + start);

            gain.gain.setValueAtTime(0.001, ctx.currentTime + start);
            gain.gain.linearRampToValueAtTime(volume, ctx.currentTime + start + 0.02);
            gain.gain.exponentialRampToValueAtTime(0.0001, ctx.currentTime + start + duration);

            osc.connect(gain);
            gain.connect(ctx.destination);
            osc.start(ctx.currentTime + start);
            osc.stop(ctx.currentTime + start + duration);
        });
    } catch (e) {
        console.warn("Could not play order chime:", e);
    }
};
```

### 5.2.6. Cài đặt Trợ lý AI Copilot Đa vai trò, Điều tuyến Đa mô hình & Kiểm duyệt Bình luận 2 Tầng
Lớp dịch vụ `AiCopilotServiceImpl.java` và bộ điều tuyến dùng chung `GeminiModelRouter.java` hiện thực hóa ba năng lực cốt lõi: (1) Điều tuyến đa mô hình từ `gemini-2.5-flash` sang `gemini-3.5-flash-lite` theo cửa sổ cooldown khi gặp HTTP 429/503 (tự bỏ `thinkingConfig` một lần và lưu cache tương thích nếu mô hình dự phòng trả HTTP 400); (2) Trợ lý hỗ trợ ra quyết định đa vai trò cho phép LLM gợi ý thẻ hành động có cấu trúc `<<<AGENT_ACTION>>>` (tách JSON gợi ý qua `extractAgentActionTag()`, kiểm chứng CSDL qua `parseGeminiAgentAction()`, ẩn SĐT/email cá nhân và xóa thẻ lệnh giả do bình luận chèn vào trong đánh giá qua `sanitizeReviewSnippet()`, cache `quickInsightsCache` TTL 2 phút và tầng bộ quy tắc dự phòng viết bằng Java gắn 100% số liệu DB thật); (3) Hệ thống **AI Sentinel Kiểm duyệt 2 tầng (Two-Stage Cascade)** chấm điểm nghi vấn thuần văn bản ở Tầng 1 trước khi gửi batch lên Tầng 2 Gemini.

```java
public ModerationRunSummary evaluateReviewsModeration(
        List<Review> reviews, double threshold, int maxEscalations,
        int batchSize, boolean enableStage2Llm) {
    List<Review> escalated = new ArrayList<>();
    Map<Long, ModeratedReviewResult> verdictsById = new LinkedHashMap<>();

    // Tầng 1: Sàng lọc thuần văn bản (Char 3-gram + Word unigram + Regex Guardrail)
    for (Review r : reviews) {
        double s1 = computeStage1TextScore(r.getComment(), false);
        if (s1 >= threshold) {
            escalated.add(r);
        } else if (CONSTRUCTIVE_COMPLAINT_PATTERN.matcher(r.getComment().toLowerCase()).find()) {
            verdictsById.put(r.getId(), new ModeratedReviewResult(
                r, s1, LABEL_CONSTRUCTIVE, "GÓP Ý THỰC TẾ", "Tầng 1", false));
        } else {
            verdictsById.put(r.getId(), new ModeratedReviewResult(
                r, s1, LABEL_CLEAN, "AN TOÀN", "Đạt sàng lọc Tầng 1", false));
        }
    }
    escalated.sort((a, b) -> Double.compare(
        computeReviewToxicityScore(b), computeReviewToxicityScore(a)));
    return buildFinalModerationSummary(reviews, escalated, verdictsById, batchSize, enableStage2Llm);
}
```

Bên cạnh đó, để bảo đảm vận hành ổn định trong mọi tình huống:
1. **Bảo vệ Khiếu nại Vệ sinh Thực phẩm thật & Làm sạch Trích đoạn Đánh giá:** Hàm `computeStage1TextScore()` đánh giá thuần văn bản (loại bỏ thiên vị số sao) và đặt ngưỡng an toàn riêng cho ca phản ánh ngộ độc/dị vật (`score >= 0.45` để đưa lên Gemini xác minh hoặc giữ ở hàng đợi `PENDING_REVIEW` khi mất API). Đồng thời, `sanitizeReviewSnippet()` ẩn số điện thoại (`[SĐT]`), email (`[EMAIL]`), tước bỏ thẻ `<<<AGENT_ACTION>>>` giả mạo và loại đánh giá vi phạm Tầng 1 khỏi ngữ cảnh Prompt để chống Prompt Injection gián tiếp.
2. **Cập nhật Lặp Idempotent & Kiểm soát Trần Khuyến mãi An toàn:** Tại `CouponServiceImpl.java`, khi tái kích hoạt mã trùng tên (`TRIAN_AI`, `FREESHIP_AI`), hệ thống tự động cập nhật lại ngưỡng động thay vì ném lỗi trùng khóa; đồng thời hàm `validateCouponSafety()` (phối hợp `clampFlatDiscount()` ở Copilot) chặn mã phần trăm vượt quá **50%**, áp trần tiền mặt tối đa (`500.000đ` cấp quán / `1.000.000đ` toàn sàn) và không vượt quá **50% giá trị đơn tối thiểu**.

Phía giao diện người dùng `AiCopilot.jsx`, Tác tử AI hỗ trợ đầy đủ **Bộ 4 Tác tử AI Hành động 1-Click** (xác nhận theo cơ chế có người dùng xác nhận):
* `LOCK_FOOD_AVAILABILITY`: Gửi `PUT /api/admin/food/{foodId}` tạm khóa phòng ngừa các món dùng nguyên liệu chạm ngưỡng an toàn.
* `CREATE_RESTAURANT_COUPON`: Gửi `POST /api/admin/coupons/restaurant/{id}` phát hành mã kích cầu động theo $\text{AOV} \times 1,25$.
* `MODERATE_REVIEW`: Hiển thị hàng đợi kiểm duyệt đa bình luận, cho phép duyệt gỡ từng đánh giá vi phạm qua `DELETE /api/reviews/{reviewId}`.
* `CREATE_GLOBAL_COUPON`: Gửi `POST /api/admin/coupons/global` kích hoạt chiến dịch khuyến mãi toàn sàn toàn sàn theo $\text{AOV} \times 1,30$.

### 5.2.7. Cài đặt Cơ chế Trừ Kho Nguyên tử và Lưu Nhật ký Xuất Nhập (Atomic Stock Depletion)
Nhằm ngăn ngừa hiệu quả hiện tượng bán vượt tồn kho (Overselling) và tránh xung đột khóa chết (Deadlock) khi nhiều đơn hàng đặt đồng thời cùng một nguyên liệu, `IngredientsServiceImpl.java` gom tổng lượng tiêu thụ vào `TreeMap` (duyệt theo thứ tự `ingredientId` tăng dần) và thực thi cập nhật nguyên tử bằng truy vấn SQL có điều kiện tại `IngredientItemRepository.java`. Lưu ý giả định thiết kế hiện tại: do thực thể `Food` đang liên kết `@ManyToMany` với `IngredientsItem` (chưa tách bảng trung gian định mức gram riêng), mỗi suất món đặt tiêu thụ mặc định `1,0` đơn vị trên mỗi nguyên liệu cấu thành món.

```java
// Trong IngredientItemRepository.java: Câu lệnh SQL cập nhật nguyên tử có điều kiện
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("UPDATE IngredientsItem i SET i.quantity = i.quantity - :qty, " +
       "i.inStock = CASE WHEN (i.quantity - :qty) > 0.0 THEN true ELSE false END " +
       "WHERE i.id = :id AND i.quantity >= :qty")
int atomicDepleteStock(@Param("id") Long id, @Param("qty") double qty);

// Trong IngredientsServiceImpl.java: Gom theo TreeMap tăng dần ID tránh Deadlock
@Transactional(rollbackFor = Exception.class)
public void depleteStockForOrder(Order order) {
    Map<Long, Double> requiredByIngredient = new TreeMap<>();
    for (OrderItem item : order.getItems()) {
        double orderQty = item.getQuantity() > 0 ? item.getQuantity() : 1.0;
        for (IngredientsItem ing : item.getFood().getIngredients()) {
            requiredByIngredient.merge(ing.getId(), orderQty, Double::sum);
        }
    }
    for (Map.Entry<Long, Double> entry : requiredByIngredient.entrySet()) {
        int updated = ingredientItemRepository.atomicDepleteStock(entry.getKey(), entry.getValue());
        if (updated == 0) {
            throw new IllegalStateException("Nguyên liệu không đủ tồn kho #" + order.getId());
        }
        saveInventoryLog(order, entry.getKey(), -entry.getValue(), "AUTO_DEPLETION");
    }
    autoLockFoodsIfDepleted(order); // Tự động khóa món nếu nguyên liệu về 0
}
```

### 5.2.8. Cài đặt Trợ lý Ẩm thực Weighted Hybrid RAG (BM25 + Dense RRF) và Tầng Dự phòng WSM
Phía khách hàng, `CustomerChatServiceImpl.java` (`POST /api/chat/concierge`) triển khai mô hình **Weighted Hybrid Retrieval**: khởi tạo làm nóng bất đồng bộ vector nhúng bằng `gemini-embedding-001` (lưu RAM kèm hash chunk text, đồng bộ làm mới qua `refreshFoodEmbeddingAsync()` hoặc xóa qua `evictFoodEmbedding()` trong `FoodServiceImpl.java` khi thực đơn thay đổi, và bỏ giá số khỏi văn bản BM25 để tránh nhiễu số học). Khi khách đặt câu hỏi, hệ thống tính thứ hạng **BM25** (hỗ trợ cả tiếng Việt có dấu và bỏ dấu chuẩn Unicode NFC) song song với xếp hạng Cosine và hợp nhất qua **Weighted RRF ($k=60$, trọng số $0,20$ BM25 + $0,80$ Dense)** lấy Top 12 món nhồi vào Gemini kèm kiểm chứng chặt `dishId`:

```java
public List<Food> retrieveTopFoodsHybridRRF(String userQuery, List<Food> foods, int topK) {
    Map<Long, Integer> bm25Ranks = computeBM25Ranks(userQuery, foods); // k1=1.5, b=0.75
    Map<Long, Integer> denseRanks = computeDenseCosineRanks(userQuery, foods);

    final double k_rrf = 60.0;
    final boolean hasDense = !denseRanks.isEmpty();
    final double bm25Weight = hasDense ? 0.20 : 1.0;
    final double denseWeight = hasDense ? 0.80 : 0.0;

    Map<Food, Double> rrfScores = new HashMap<>();
    for (Food f : foods) {
        int rBm25 = bm25Ranks.getOrDefault(f.getId(), foods.size() + 1);
        double score = bm25Weight / (k_rrf + rBm25);
        if (hasDense && denseRanks.containsKey(f.getId())) {
            score += denseWeight / (k_rrf + denseRanks.get(f.getId()));
        }
        rrfScores.put(f, score);
    }
    return rrfScores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topK).map(Map.Entry::getKey).collect(Collectors.toList());
}
```

Khi ngoại tuyến hoặc toàn bộ kênh đám mây qua `GeminiModelRouter` vượt hạn mức, Backend trả cờ `FALLBACK_TO_CLIENT_HEURISTIC` (còn khi thành công bằng model chính hoặc model dự phòng nhẹ, `Chatbot.jsx` nhận diện qua `engineUsed.startsWith('GEMINI')`) để thực thi tầng dự phòng xếp hạng trọng số **WSM** ($S = 0,60 \cdot \text{TextMatch} + 0,25 \cdot \text{PriceFit} + 0,15 \cdot \text{Popularity}$) kèm nút điều hướng sâu `/restaurant/{city}/{name}/{id}?foodId={id}`. Đồng thời, hệ sinh thái dữ liệu và vận hành được hoàn thiện đồng bộ gồm:
* **Đồng bộ Sự kiện -- Mã ưu đãi (`EventsServiceImpl.java`):** Tự động tạo/cập nhật bản ghi `Coupon` tương ứng khi chủ quán khởi tạo sự kiện đính kèm `promoCode`.
* **Hệ sinh thái dữ liệu thực tế & Mở rộng thử nghiệm:** Duy trì mạng lưới **16 nhà hàng đối tác** tại 3 tỉnh thành (Hà Nội, TP. Hồ Chí Minh, Quảng Nam), **82 món ăn** chuẩn hóa kèm định lượng nguyên liệu, **8 mã giảm giá** và **4 sự kiện**; đồng thời xây dựng kho ngữ liệu mở rộng **1.000 món ăn** (`db_1000_foods.json`) phục vụ kiểm thử truy hồi RAG quy mô lớn.
* **Bảo vệ dữ liệu & Tự động hóa vận hành:** Các endpoint seed ghi đè (`/public/fix-images`, `/public/update-curated-images`) được khóa bảo vệ bằng tham số `?confirm=true` cùng kiểm soát quyền truy cập; thông tin khóa API nhạy cảm và mật khẩu khởi tạo Admin được tách sang biến môi trường trong `application.properties`; cung cấp bộ kịch bản `KHOI_DONG_HE_THONG.bat`, `CHAY_BENCHMARK_AI.bat` cùng tệp sao lưu SQL `database/restore_images_and_coupons.sql`.

### 5.2.9. Cài đặt Thanh Điều hướng Phân quyền (Role-based Navbar Guard) và Cảnh báo Lỗi Xác thực Trực quan
Nhằm mang lại trải nghiệm nhất quán cho người dùng và tách biệt rõ ràng luồng nghiệp vụ giữa khách hàng với các nhà quản trị, component thanh điều hướng (`Navbar.jsx`) được cài đặt cơ chế phân quyền thích ứng:
```javascript
const isCustomer = !auth.user || auth.user.role === "ROLE_CUSTOMER";

// Chỉ đồng bộ giỏ hàng khi người dùng đăng nhập với vai trò Khách hàng
useEffect(() => {
    if (jwt && auth.user && isCustomer) {
        dispatch(findUserCart(jwt));
    }
}, [dispatch, jwt, auth.user, isCustomer]);

// Điều hướng Logo thông minh theo vai trò người dùng
const handleLogoClick = () => {
    if (auth.user?.role === "ROLE_RESTAURANT_OWNER" || auth.user?.role === "ROLE_ADMIN") {
        navigate("/admin/restaurant");
    } else {
        navigate("/");
    }
};
```

Đoạn mã trên bảo đảm:
* Biểu tượng Tìm kiếm (`SearchIcon`) và Giỏ hàng (`ShoppingCartIcon`) chỉ hiển thị khi người dùng là Khách hàng (`isCustomer = true`). Đối với Chủ quán và Super Admin, các nút này được ẩn hoàn toàn để tối ưu không gian làm việc.
* Khi Chủ quán hoặc Admin nhấn vào logo "Online Food Ordering", hệ thống không đưa về trang chủ mua sắm của khách mà chuyển hướng thẳng về Bảng điều khiển Quản trị (`/admin/restaurant`).
* Đồng thời, tại `LoginForm.jsx` và `RegisterForm.jsx`, hệ thống lắng nghe trạng thái lỗi `auth.error` từ Redux Store và hiển thị thông báo trực quan bằng component `<Alert severity="error">` của Material-UI (thông báo rõ: *"Mật khẩu hoặc tài khoản không chính xác!"* hoặc *"Email này đã được sử dụng với tài khoản khác"*), thay vì để người dùng bối rối khi thao tác thất bại trong im lặng.

## 5.3. Kiểm thử Hệ thống và Đánh giá Thực nghiệm AI

Để kiểm chứng độ tin cậy của hệ thống một cách khách quan và tái lập được từ mã nguồn thật, khóa luận thực hiện đánh giá trên ba nhóm bằng chứng độc lập: (1) **Bộ kiểm thử tự động Maven & đo độ phủ JaCoCo** (32 ca kiểm thử mặc định trên 7 lớp test + 2 bộ runner thực nghiệm điều kiện, tổng 34 ca trên 9 lớp); (2) **Bộ benchmark độ trễ HTTP/WebSocket ($p_{50}/p_{95}$) và tranh chấp MySQL InnoDB 100 luồng**; và (3) **Hai bộ thực nghiệm AI định lượng** đo trực tiếp trên `AiCopilotServiceImpl.java` và bộ đánh giá truy hồi `Weighted Hybrid RAG`.

### 5.3.1. Kiểm thử Tự động Tích hợp, Độ phủ Mã nguồn JaCoCo và An toàn Logic
Toàn bộ các luồng nghiệp vụ trọng yếu được kiểm chứng tự động qua lệnh `.\mvnw.cmd test` (Spring Boot 3.4.0, biên dịch tương thích Java 17 và thực thi trên JDK 23.0.1, JUnit 5, MockMvc, Mockito và JaCoCo 0.8.12). Trong đợt chạy mặc định, toàn bộ **32/32 ca kiểm thử chức năng/bảo mật/hồi quy trên 7 lớp test mặc định đều đạt trạng thái PASS**, còn 1 lớp benchmark điều kiện được bỏ qua chủ đích (`Tests run: 33, Failures: 0, Errors: 0, Skipped: 1`); hai bộ runner thực nghiệm `SystemLatencyAndConcurrencyBenchmarkTests` và `ModerationBenchmarkRunner` được tách riêng và chạy qua cờ hệ thống. Kết quả tổng hợp tại Bảng 5.2:

**Bảng 5.2. Tổng hợp kết quả chạy bộ kiểm thử tự động Maven Surefire**

| Bộ Kiểm thử (Test Suite) | Số ca | Kết quả | Phạm vi kiểm chứng trọng tâm |
| :--- | :---: | :---: | :--- |
| **Nhóm 1: 7 lớp kiểm thử mặc định (`.\mvnw.cmd test` -- Tổng 32/32 PASS)** | | | |
| `AdminRbacIdorAndAiRobustnessTests` | 9 | 9/9 PASS | Chặn RBAC chéo quán (403), chặn xóa/sửa giỏ hàng chéo user, `OrderExpirationJob`, bất biến số sao, chống bịa `dishId`, đồng bộ cache RAG khi đổi thực đơn |
| `CoreSecurityAndPaymentTests` | 8 | 8/8 PASS | Xác thực `complete-payment` (JWT + chủ đơn + Stripe session + idempotent), chặn rò rỉ stack trace (500), xác thực chữ ký Stripe Webhook, chặn đăng ký `ROLE_ADMIN` (403) |
| `AiCopilotRegressionTests` | 5 | 5/5 PASS | Ma trận định tuyến 30 câu hỏi Chủ quán/Admin, fallback gắn 100% số liệu DB thật, ẩn SĐT/email cá nhân và xóa thẻ giả chống chèn lệnh đánh lừa AI (`sanitizeReviewSnippet`), cache `quickInsights`, giới hạn mức giảm tối đa Coupon $\le 50\%$ đơn tối thiểu |
| `GeminiModelRouterTests` | 4 | 4/4 PASS | Cooldown khi gặp 429/503, phân tích `Retry-After`/`retryDelay`, chuyển model dự phòng `gemini-3.5-flash-lite` + tự bỏ `thinkingConfig` khi HTTP 400, tắt fallback khi benchmark |
| `WebSocketAndRagTests` | 3 | 3/3 PASS | Bắt tay WebSocket chặn thiếu/sai JWT (401), chặn thuê bao chéo quán, thu hồi phiên ngắt kết nối và kiểm chứng RAG fallback |
| `ConcurrencyStockAndCouponTests` | 2 | 2/2 PASS | Tranh chấp 100 luồng đặt đồng thời trên kho 50 đơn vị (đúng 50 thành công, 0 âm kho) và kiểm tra ràng buộc/biên Coupon |
| `OnlineFoodOrderingApplicationTests` | 1 | 1/1 PASS | Nạp toàn bộ ngữ cảnh Spring Boot kết nối MySQL 8.0.29 và kiểm tra khởi tạo phiên Stripe tùy biến theo biến môi trường |
| **Nhóm 2: 2 bộ runner thực nghiệm hệ thống & AI chạy theo cờ hệ thống (Tổng 2/2 PASS)** | | | |
| `SystemLatencyAndConcurrencyBenchmarkTests` | 1 | 1/1 PASS* | Đo độ trễ HTTP/WebSocket thật ($p_{50}/p_{95}$) và tranh chấp 100 luồng trên MySQL InnoDB (*bật theo cờ `-DrunPerfBenchmark=true`) |
| `ModerationBenchmarkRunner` | 1 | 1/1 PASS* | Chạy đánh giá kiểm duyệt 2 tầng & đối chứng Gemini Only trên `AiCopilotServiceImpl` (*bật theo cờ `-DrunModerationBenchmark=true`) |

Báo cáo **JaCoCo 0.8.12** thu được trực tiếp sau đợt chạy 32 ca kiểm thử mặc định trên toàn bộ 66 lớp Java ghi nhận mức độ phủ tổng thể ở mức khiêm tốn (**35,7%** dòng lệnh: 1.807/5.064; **34,2%** chỉ thị: 9.087/26.545; **29,0%** nhánh rẽ: 768/2.645) do các lớp DTO, Entity và CRUD phụ trợ ít được kiểm thử đơn vị; trong khi các mô-đun bảo mật, thời gian thực và AI cốt lõi đạt độ phủ cao hơn, dao động từ 52,2% đến 100,0% gồm: `AppConfig` (**100,0%**), `JwtProvider` (**100,0%**), `WebSocketJwtHandshakeInterceptor` (**90,0%**), `GeminiModelRouter` (**88,6%**), `OrderWebSocketHandler` (**82,1%**), `AiCopilotServiceImpl` (**60,9%**), `AdminAuthorizationService` (**59,3%**) và `CustomerChatServiceImpl` (**52,2%**).

### 5.3.2. Kiểm chứng An toàn Đồng thời, Bảo mật Giao dịch và Định tuyến AI
Các kịch bản kiểm thử đơn vị và tích hợp tại các bộ test ở Bảng 5.2 xác minh chặt chẽ các điều kiện biên quan trọng về toàn vẹn giao dịch, phân quyền đa tenant và an toàn AI:

**Bảng 5.3. Tổng hợp kết quả kiểm chứng an toàn đồng thời, bảo mật và hồi quy AI**

| Kịch bản Kiểm chứng | Thiết lập Thử nghiệm | Kết quả Xác minh Thực tế |
| :--- | :--- | :--- |
| Tranh chấp trừ kho đồng thời (`IngredientsServiceImpl`) | Kiểm thử đơn vị Mockito (100 luồng mô phỏng tranh chấp 50 đơn vị tồn kho qua `atomicDepleteStock`; xem đo MySQL InnoDB thật ở Bảng 5.4) | Đúng 50 giao dịch thành công, 50 giao dịch bị từ chối hợp lệ, tồn kho cuối = **0** (không âm kho), tự động khóa món hết hàng |
| Chống truy cập chéo tenant (truy cập chéo nhà hàng) | Chủ quán A (`owner1`) gửi token hợp lệ thao tác đơn hàng, mã giảm giá, AI Copilot của Chủ quán B (`owner2`) hoặc toàn sàn | Toàn bộ yêu cầu đều bị `AdminAuthorizationService` chặn với mã **403 Forbidden**; chỉ chủ sở hữu hoặc Admin được phép (**200/201**) |
| Bảo mật thanh toán Stripe & Webhook | Gọi `complete-payment` khi chưa đăng nhập, sai chủ đơn, đơn COD, phiên Stripe chưa trả tiền, gọi lặp 2 lần; gọi Webhook thiếu chữ ký | Chặn 401 / 403 / 400 / 402 đúng quy tắc; chỉ cập nhật `PAID` một lần (idempotent); từ chối Webhook thiếu chữ ký với **400 Bad Request**; không lộ thông điệp lỗi SQL nội bộ |
| Xác thực WebSocket & Dọn đơn quá hạn | Kết nối WebSocket không JWT / JWT sai / sai chủ nhà hàng; chạy `OrderExpirationJob` khi 1 đơn lỗi khóa giữa lô | Chặn handshake sai JWT với mã **401**; từ chối subscribe sai chủ quán; đơn quá hạn #12 vẫn được hủy hoàn kho an toàn dù đơn #11 lỗi |
| Hồi quy AI Copilot, Ẩn SĐT/Email & Trần Coupon | Ma trận 30 câu hỏi Chủ quán/Admin; chèn SĐT, Email, thẻ giả `<<<AGENT_ACTION>>>` và đánh giá độc hại; tạo Coupon vượt ngưỡng | Định tuyến đúng 30/30 truy vấn; gắn 100% số liệu CSDL thật; ẩn SĐT/Email thành `[SĐT]`/`[EMAIL]` và loại thẻ giả; chặn Coupon $>50\%$ (**400**) và giới hạn tối đa <= 50% đơn tối thiểu |

### 5.3.3. Đo đạc Độ trễ Hệ thống Thật và Tranh chấp MySQL InnoDB
Thay vì ước lượng độ trễ thủ công, lớp `SystemLatencyAndConcurrencyBenchmarkTests` thực thi đo kiểm trực tiếp trên máy chủ Embedded Tomcat kết hợp CSDL thật **MySQL 8.0 InnoDB** (`localhost:3307/anh_food_yt`) thông qua `TestRestTemplate` và `StandardWebSocketClient`. Kết quả ghi nhận trong `system_latency_results.json`:

**Bảng 5.4. Kết quả đo độ trễ HTTP/WebSocket ($p_{50}/p_{95}$) và tranh chấp MySQL InnoDB thật**

| Phép đo / Endpoint hệ thống | Số mẫu | Mean / $p_{50}$ | $p_{95}$ / Max | Nhận xét kỹ thuật |
| :--- | :---: | :---: | :---: | :--- |
| `GET /api/restaurants` | 20 | 132,58 / 130,81 ms | 157,98 / 174,08 ms | Tải danh sách đầy đủ 16 nhà hàng kèm địa chỉ từ MySQL InnoDB |
| `GET /api/food/restaurant/1` | 20 | 36,51 / 35,75 ms | 45,17 / 62,41 ms | Truy vấn thực đơn nhà hàng nhanh và ổn định dưới 65 ms |
| `POST /api/chat/concierge` | 10 | 848,06 / 817,85 ms | 990,25 / 990,25 ms | Toàn luồng Hybrid RAG kết hợp sinh phản hồi từ API Gemini dưới 1 giây |
| `GET /api/admin/ai/copilot/quick-insights/1` | 10 | 15,92 / 16,42 ms | 18,98 / 18,98 ms | Nhờ cache `quickInsightsCache` TTL 2 phút, đáp ứng tức thời |
| WebSocket `/ws/orders` (`broadcastToRestaurant`) | 10 | 0,72 / 0,30 ms | 4,48 / 4,48 ms | Phát sóng sự kiện sau bắt tay JWT (**78,69 ms**) gần như tức thì |
| Tranh chấp MySQL InnoDB: 100 luồng / 50 tồn kho | 100 luồng | Tổng: **141,92 ms** | -- | **50 thành công, 50 từ chối, tồn kho cuối = 0,0** (không âm kho) |

*(Ghi chú phạm vi: Phép đo trên được thực hiện trên môi trường máy đơn cục bộ (`localhost`) kết nối MySQL thật với cỡ mẫu nhỏ ($n=10$--$20$); riêng `POST /api/chat/concierge` bao gồm thời gian gọi API Gemini đám mây, `quick-insights` là kết quả khi truy cập bản lưu đệm cache, và độ trễ WebSocket không bao gồm độ trễ mạng Internet công cộng.)*

### 5.3.4. Kiến trúc Điều tuyến và Dự phòng Đa tầng của Trợ lý AI Copilot
Trợ lý AI Copilot và Chatbot RAG vận hành qua bộ điều tuyến `GeminiModelRouter` kết hợp tầng dự phòng cục bộ để duy trì khả năng phục vụ liên tục ngay cả khi mô hình chính gặp giới hạn tần suất hoặc mất kết nối đám mây.

**Bảng 5.5. So sánh cơ chế điều tuyến đa mô hình và dự phòng của phân hệ AI**

| Tiêu chí Kỹ thuật | Lớp 1: `gemini-2.5-flash` (Chính) | Lớp 2: `gemini-3.5-flash-lite` (Dự phòng Cloud) | Lớp 3: Bộ quy tắc dự phòng (Java cục bộ) |
| :--- | :--- | :--- | :--- |
| Điều kiện kích hoạt | Mặc định khi API Key hợp lệ và chưa nằm trong cooldown | Tự chuyển khi lớp chính gặp HTTP 429/503 (theo `Retry-After`) | Khi toàn bộ API đám mây lỗi, quá thời gian chờ hoặc ngoại tuyến |
| Tối ưu tương thích | Bật `thinkingBudget: 0` để giảm độ trễ phản hồi | Tự động bỏ `thinkingConfig` một lần và cache nếu gặp HTTP 400 | Không phụ thuộc mạng, không tiêu tốn hạn mức API bên ngoài |
| Kiểm soát đầu ra | `extractAgentActionTag()` + `parseGeminiAgentAction()` xác thực CSDL | Giữ nguyên quy trình xác thực hành động và `engineUsed` riêng | `determineAgentAction()` + số liệu SQL thật 100% + `sanitizeReviewSnippet()` |
| Chế độ Benchmark | Gắn cờ `allowFallback=false` để cô lập chính xác hành vi từng mô hình | Cô lập hoàn toàn ở chế độ đánh giá chuẩn | Đo Tầng 1 thuần 250 mẫu mất **19,36 ms** |

### 5.3.5. Đánh giá Kiểm chứng Khả thi Kiểm duyệt Bình luận 2 Tầng (Đo trực tiếp trên Java)
Để đánh giá mô-đun **AI Sentinel Kiểm duyệt 2 Tầng** trong mã nguồn thật `AiCopilotServiceImpl.java`, đề tài xây dựng bộ dữ liệu 759 bình luận tiếng Việt tự gán nhãn và phân chia theo nhóm nguồn nhằm giảm thiểu rò rỉ dữ liệu giữa các tập:
* **Train (311 mẫu):** 188 `CLEAN`, 91 `CONSTRUCTIVE`, 20 `TOXIC`, 12 `MALICIOUS` (dùng huấn luyện Python Baseline `TF-IDF + LogisticRegression` và thiết kế các luật/mẫu Tầng 1).
* **Dev (198 mẫu):** 125 `CLEAN`, 59 `CONSTRUCTIVE`, 9 `TOXIC`, 5 `MALICIOUS` (dùng chọn ngưỡng Tầng 1 $\tau = 0,05$ thay cho mặc định `0,25`, sao cho Recall lớp vi phạm trên Dev $\ge 0,95$; trên Dev, chỉ luật regex đạt Recall 78,6% = 11/14, khi kết hợp thêm 3-gram ký tự mới đạt 100,0%).
* **Held-out Test (250 mẫu):** 159 `CLEAN`, 71 `CONSTRUCTIVE`, 12 `TOXIC`, 8 `MALICIOUS` (tách biệt theo `group_id`, tổng cộng **20 mẫu vi phạm** cùng **6 mẫu khiếu nại vệ sinh viết tay** chưa từng xuất hiện).

Thử nghiệm được chạy trực tiếp trên `ModerationBenchmarkRunner.java` gọi hàm thật của `AiCopilotServiceImpl.java` (nhánh embedding Gemini ở Tầng 1 tắt trong thực nghiệm; chế độ Live `gemini-2.5-flash` Tầng 2 với `allowFallback=false`; riêng *bản Gemini Only* chạy hoàn tất 250/250 mẫu vào ngày 02/12/2026 bằng API key mới sau khi key cũ chạm hạn mức free-tier 20 request/ngày):

**Bảng 5.6. So sánh hiệu năng kiểm duyệt bình luận trên tập Held-out Test (250 mẫu)**

| Phương pháp | Tầng 1 Recall | % Leo Tầng 2 | Violation P | Violation R | Violation F1 | 4-Class Macro-F1 | Oan khiếu nại VS |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Baseline 1: `Rating <= 2` (Py)** | - | - | 26,2% | 85,0% | 40,0% | 29,6% | 6/6 |
| **Baseline 2: Blacklist Regex (Py)** | - | - | 63,2% | 60,0% | 61,5% | 30,8% | 0/6 |
| **Baseline 3: TF-IDF + LR (Py)** | - | - | 55,6% | **100,0%** | 71,4% | 76,5% | 0/6 |
| **Chỉ Tầng 1 (Java Tier 1 Only)** | 90,0% | 27,2% | **100,0%** | 80,0% | 88,9% | 61,9% | 0/6 |
| **Chỉ Gemini (Gemini Only - Full)** | **100,0%** | 100,0% | **100,0%** | **100,0%** | **100,0%** | **100,0%** | **0/6** |
| **Proposed: Java 2-Stage Cascade** | 90,0% | **27,2%** | **100,0%** | 90,0% | **94,7%** | **87,2%** | **0/6** |

* **Phân tích Đối chứng Thành phần, Chi phí LLM & Các đánh đổi:** (`Macro-F1` là trung bình cộng $F_1$ của từng lớp nhằm đánh giá công bằng khi dữ liệu mất cân bằng; với 2 baseline nhị phân vẫn tính trung bình trên đủ 4 lớp, lớp không dự đoán nhận $F_1 = 0$.) So với `TF-IDF + LR` (Violation Recall 100,0%), **Java 2-Stage Cascade** (90,0% Recall) thắng rõ rệt ở Precision (**100,0%** vs 55,6%), Macro-$F_1$ (**87,2%** vs 76,5%) và không cần huấn luyện mô hình học máy. Khi chạy đầy đủ 250/250 mẫu (`14` lượt HTTP batch request có giãn cách chống rate-limit), *Cấu hình chỉ dùng Gemini (Gemini Only)* đạt **100,0%** (khoảng dao động 95% Wilson Recall = $[83,9;\ 100,0]\%$ do cỡ mẫu nhỏ, `PENDING_REVIEW = 0`, thời gian 214,69 giây gồm độ trễ giãn cách). Do đó, Cascade không chính xác hơn *Gemini Only* mà đánh đổi 5,3 điểm $F_1$ (**94,7%**, Recall 90,0%, khoảng dao động 95% Wilson $[69,9;\ 97,2]\%$ do cỡ mẫu nhỏ; Precision 100,0%, Wilson 95% CI $[82,4;\ 100,0]\%$) để chỉ đẩy **68/250 mẫu (27,2%)** lên Tầng 2, **cắt giảm 72,8% số mẫu gửi LLM** (thời gian chạy 19,93 giây trong cùng điều kiện giãn cách), phù hợp khi lượng bình luận tích lũy lớn. Cần thẳng thắn ghi nhận: (1) việc *Gemini Only* đạt 100,0% trên bộ dữ liệu tổng hợp do tác giả xây dựng có thể do ranh giới nhãn còn rõ hoặc văn phong dễ nhận diện với LLM; (2) Recall Tầng 1 giảm từ $\ge 95\%$ trên Dev (100,0% tại $\tau = 0,05$) xuống **90,0%** (18/20) trên Test giữ riêng; và (3) Recall lớp `CONSTRUCTIVE` mới đạt **53,5%** do đánh đổi có chủ đích nhằm ưu tiên giữ an toàn các góp ý nhẹ thay vì gán cờ vi phạm (**0/6** xóa oan khiếu nại vệ sinh, bảo vệ 5/6 ca). Ngoài ra tập Test chỉ chứa **20 mẫu vi phạm** (lệch 1 mẫu tương ứng $\pm 5\%$ Recall) nên kết quả này mang tính kiểm chứng khả thi ban đầu. Lý do chọn các hằng số chính: `+0,55` (thô tục) đủ lớn để luôn đẩy lên Tầng 2; `0,45` (vệ sinh) vượt ngưỡng mặc định `0,25` của mã nguồn tránh bỏ sót khiếu nại thật; $\tau = 0,05$ để Recall Dev $\ge 95\%$; và `4 mẫu độc hại + 5 mẫu bình thường` là tập mẫu nhỏ tự chọn để minh họa cơ chế.

### 5.3.6. Đánh giá Thử nghiệm Tìm kiếm Thực đơn Kết hợp (RAG) trên 1.000 Món ăn
Tập đánh giá `dataset_food_search.json` gồm **100 truy vấn duy nhất** (`40` kịch bản `partial_name`, `60` `natural_context`, tương ứng **36 câu khớp tên món** và **64 câu mô tả tự nhiên**, trung bình **3,14 món đáp án/câu**) trên kho ngữ liệu tổng hợp **1.000 món ăn** (`db_1000_foods.json`, cây `12 -> 50 -> 200` lá, 236 món chay), đồng bộ tokenizer Unicode NFC + bỏ dấu và **Weighted RRF ($k=60$, trọng số 0,20 BM25 + 0,80 Dense)** với `CustomerChatServiceImpl.java` (nhánh Dense ngoại tuyến dùng `TruncatedSVD 256d LSA` -- kỹ thuật nén ma trận từ vựng xuống 256 chiều, dùng làm bản thay thế ngoại tuyến cho embedding thật khi không gọi được API). Trong đó, **MRR** là trung bình nghịch đảo thứ hạng của món đúng đầu tiên, còn **nDCG** đo chất lượng xếp hạng có trọng số giảm dần theo vị trí. Vì nhãn ưu tiên gắn cho nhóm món phù hợp và chunk bỏ giá số (một số câu hỏi giá không khớp được ở tầng text), các chỉ số mang tính tham khảo cận dưới.

**Bảng 5.7. So sánh chỉ số truy hồi thực đơn (IR Metrics) trên 100 truy vấn x 1.000 món ăn**

| Chỉ số RAG (IR Metrics) | SQL Exact | SQL Token | Sparse BM25 | Dense LSA 256d | Weighted RRF (k=60) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Zero-Result Rate** | 64,0% | **0,0%** | **0,0%** | **0,0%** | **0,0%** |
| **Hit Rate @ 1** | 36,0% | 90,0% | 96,0% | **98,0%** | **98,0%** |
| **Hit Rate @ 3** | 36,0% | 95,0% | **100,0%** | 99,0% | 99,0% |
| **Hit Rate @ 5** | 36,0% | 99,0% | **100,0%** | **100,0%** | **100,0%** |
| **Hit Rate @ 10** | 36,0% | 99,0% | **100,0%** | **100,0%** | **100,0%** |
| **MRR** | 0,360 | 0,932 | 0,977 | **0,988** | **0,988** |
| **nDCG @ 3** | 0,335 | 0,787 | 0,904 | **0,931** | **0,931** |
| **nDCG @ 5** | 0,324 | 0,765 | 0,891 | **0,922** | 0,916 |
| **Recall @ 5** | 31,3% | 74,8% | 87,9% | **91,1%** | 90,3% |
| **Độ trễ trung bình** | **1,76 ms** | 130,92 ms | 17,73 ms | 39,03 ms | 53,42 ms |

* **Khoảng tin cậy Bootstrap 95% (`Weighted RRF 0,20/0,80, k=60`):** $\text{Hit@3} = [97,0;\ 100,0]\%$, $\text{MRR} = [0,968;\ 1,000]$.
* **Phân tách 2 nhóm truy vấn & Khảo sát tham số:** Trên **64 câu mô tả tự nhiên** (`Hit@3`), `SQL Exact` đạt `0,0%`, `SQL Token` đạt `93,8%`, `BM25` đạt **`100,0%`**, `Dense LSA` đạt `98,4%` và `Weighted RRF` đạt `98,4%`. Trên **36 câu khớp tên món**, `SQL Exact / BM25 / Dense / Weighted RRF` đều đạt **`100,0% Hit@3`**. Khảo sát tham số `Weighted RRF` cho kết quả `Hit@3 / nDCG@5 / MRR`: $k=20$ đạt `99,0%` / **`0,919`** / `0,988`; $k=60$ và $k=100$ cùng đạt `99,0%` / `0,916` / `0,988`.
* **Nhận xét khách quan:** Kết quả cho thấy cả bốn phương pháp có xếp hạng đều đạt `Hit@5` từ `99,0%` trở lên, tức bộ câu hỏi thử nghiệm còn đơn giản nên các phương pháp đều đạt trên 99% (Hit@5), chủ yếu để kiểm tra luồng tìm kiếm chạy đúng chứ không đủ sức phân biệt các phương pháp. Truy vấn có mức trùng từ vựng cao với tên và mô tả món ăn trong kho dữ liệu. Vì vậy, thực nghiệm này chỉ nhằm kiểm chứng pipeline truy hồi hoạt động đúng và loại bỏ trạng thái trả về rỗng của `SQL Exact LIKE` (`64,0% -> 0,0%`), chứ chưa đủ để kết luận Weighted Hybrid vượt trội hẳn `BM25` hay `Dense LSA`. Đánh giá trên các truy vấn thuần ngữ nghĩa và embedding thật được để lại cho hướng phát triển. Hệ thống vẫn giữ $k=60$ theo khuyến nghị chuẩn của Cormack và cộng sự (2009) nhằm ổn định thứ hạng.

### 5.3.7. Kiểm chứng Chức năng Tác tử AOV và Giới hạn Thực nghiệm Minh bạch
Các tác tử hỗ trợ quyết định vận hành (tạo voucher theo $\text{AOV} \times 1,25$ và khóa món phòng ngừa) được kiểm chứng qua bộ test hồi quy 30 câu hỏi, ẩn SĐT/Email cá nhân/Prompt Injection và có người dùng xác nhận, không đưa vào benchmark mô phỏng offline do hiệu quả kinh tế thực tế đòi hỏi A/B Testing trên lưu lượng đơn hàng thật. Ba giới hạn minh bạch của phần thực nghiệm gồm: (1) Bộ 759 mẫu kiểm duyệt do một mình tác giả tự gán nhãn và tập Test hiện chỉ có 20 mẫu vi phạm (Wilson 95% CI Recall = $[69,9;\ 97,2]\%$, chưa có người gán nhãn độc lập thứ hai để đo đồng thuận); (2) Benchmark RAG ngoại tuyến dùng `Dense LSA 256d` thay cho `gemini-embedding-001` và chưa chấm tự động tỷ lệ sinh `dishId` đầu cuối qua Live LLM trên 100 câu; (3) Bộ đo độ trễ API/WebSocket và tranh chấp MySQL InnoDB được chạy trên máy đơn cục bộ (`localhost`), chưa thiết lập kiểm thử chịu tải phân tán nhiều node và độ phủ JaCoCo toàn dự án đạt `35,7%` do tập trung kiểm thử sâu vào các lớp bảo mật, giao dịch và AI cốt lõi.

## 5.4. Giao diện Một số Màn hình Chính của Hệ thống
Dưới đây là ảnh chụp màn hình đại diện cho 6 phân hệ trọng yếu trên bộ dữ liệu mẫu chạy cục bộ (lưu ý: đề tài chưa thực hiện kiểm thử giao diện tự động E2E hay khảo sát người dùng cuối):

### 5.4.1. Giao diện Trang chủ (Home Screen)
Trang chủ Dark Mode thực tế với thanh tìm kiếm thông minh hỗ trợ Guest Browsing, Carousel "Hôm Nay Ăn Gì? Món Bán Chạy Nhất" và lưới 4 cột khám phá 16 nhà hàng:

![Giao diện Trang chủ Hệ thống với Carousel Hôm nay ăn gì](figures/fig_ui_home.jpg)

### 5.4.2. Giao diện Giỏ hàng và Thanh toán Đa phương thức (Cart Screen)
Giỏ hàng thực tế hiển thị món ăn, 5 chip gợi ý mã ưu đãi 1-Click (`GIAM10%`, `GIAM20K`, `COMTAM15`...), địa chỉ giao nhận và lựa chọn phương thức thanh toán **Stripe Online** hoặc **Tiền mặt (COD)**:

![Giao diện Giỏ hàng và Động cơ Khuyến mãi Ràng buộc](figures/fig_ui_cart.jpg)

### 5.4.3. Bảng Điều khiển Quản trị Nhà hàng (Restaurant Owner Dashboard)
Bảng điều khiển thực tế của Chủ nhà hàng (*Tiệm Cơm Tấm Sài Gòn - Đặc Biệt*) với Sidebar mới hài hòa dưới Navbar, thẻ chỉ số KPI thực tế, biểu đồ Recharts 7 ngày và trạng thái `Real-time Connected`:

![Giao diện Bảng điều khiển Quản trị của Chủ nhà hàng](figures/fig_ui_owner_dashboard.jpg)

### 5.4.4. Bảng Điều khiển Kiểm duyệt Đánh giá Toàn sàn (Super Admin Dashboard)
Giao diện thực tế của Super Admin cho phép chọn từng nhà hàng đối tác, xem điểm trung bình 4.7/5 (65 lượt đánh giá), nhãn `Chip` món ăn được nhận xét và nút gỡ bỏ đánh giá vi phạm:

![Giao diện Kiểm duyệt Đánh giá Toàn sàn của Super Admin](figures/fig_ui_superadmin.jpg)

### 5.4.5. Màn hình Trợ lý Quản trị & Tác tử Hành động AI Copilot
Giao diện thực tế **AI Business Copilot** với 4 thẻ KPI đồng bộ từ MySQL, phân tích Markdown và thẻ nổi bật **"TÁC TỬ AI HÀNH ĐỘNG"** cung cấp nút bấm 1-Click *"Tác tử AI: Tạm khóa món ăn trên Menu"*:

![Giao diện Trợ lý Quản trị Thông minh AI Copilot của Nhà hàng](figures/fig_ui_ai_copilot.jpg)

### 5.4.6. Giao diện Trợ lý Ẩm thực Khách hàng AI Concierge (Menu Catalog RAG)
Widget Chatbot nổi phía khách hàng với tính năng Menu Catalog RAG kết xuất thẻ gợi ý món *Cơm Sườn Bì Chả*, mẹo mã `GIAM20K` và nút điều hướng trực tiếp tới thực đơn quán:

![Giao diện Trợ lý Ẩm thực Khách hàng AI Concierge Menu RAG](figures/fig_ui_chatbot_rag.jpg)

---

\newpage

# CHƯƠNG 6. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

## 6.1. Kết luận và Đánh giá Kết quả đạt được
### 6.1.1. Các Kết quả Đã Hoàn thành
Khóa luận tốt nghiệp với đề tài **"Nghiên cứu và phát triển nền tảng thương mại điện tử F&B tích hợp quản trị thông minh"** đã hoàn thành các mục tiêu kỹ nghệ phần mềm và tích hợp AI ứng dụng đề ra:
1. **Xây dựng hoàn chỉnh kiến trúc ứng dụng Full-Stack phân tầng:** Hiện thực hệ thống kết hợp Java 17, Spring Boot 3.4.0 ở Backend và React 19, Redux Toolkit, Vite 8 ở Frontend, hỗ trợ duyệt khám phá không cần đăng nhập (Guest Browsing) và tự dọn token hết hạn.
2. **Hiện thực hóa cơ chế bảo mật RBAC và chống truy cập trái phép chéo nhà hàng:** Ứng dụng Spring Security kết hợp JWT và BCrypt; chặn đăng ký leo thang đặc quyền `ROLE_ADMIN`; bổ sung lớp `AdminAuthorizationService` xác minh quyền sở hữu tài nguyên theo từng nhà hàng ở các controller quản trị và tách khóa nhạy cảm sang biến môi trường.
3. **Phát triển Động cơ kiểm soát mã giảm giá (Coupon Engine) & Đồng bộ Sự kiện:** Giải quyết bài toán khuyến mãi hai cấp độ; cài đặt tự động gỡ mã (Auto-removal) và kiểm tra an toàn biên (`Math.max`, `Math.min`).
4. **Tích hợp Thanh toán Đa phương thức (Stripe Checkout & COD) và Máy trạng thái Đơn hàng:** Xây dựng luồng thanh toán thẻ qua Stripe Checkout Session kèm xác thực chữ ký Webhook, bảo vệ endpoint `complete-payment` bằng JWT + chủ đơn + đối soát phiên Stripe, tự động hủy đơn Stripe quá hạn (`OrderExpirationJob`), hỗ trợ song song COD, xuất biên nhận/hóa đơn điện tử dạng xem và in và thiết lập **bộ kiểm tra trạng thái đơn hàng**.
5. **Hiện thực hóa truyền thông đơn hàng thời gian thực qua WebSocket:** Triển khai kênh `/ws/orders` có xác thực JWT tại bước bắt tay (`WebSocketJwtHandshakeInterceptor`), kiểm tra quyền sở hữu nhà hàng, sắp xếp đơn mới nhất lên đầu và tích hợp chuông Web Audio API.
6. **Xây dựng Phân hệ AI Hỗ trợ Vận hành, Điều tuyến Đa mô hình, Kiểm duyệt 2 tầng & Weighted Hybrid RAG:** Kết hợp bộ điều tuyến `GeminiModelRouter` (`gemini-2.5-flash` $\to$ `gemini-3.5-flash-lite` + bộ quy tắc dự phòng viết bằng Java gắn 100% số liệu CSDL thật), bóc tách thẻ hành động bằng đếm ngoặc cân bằng (`extractAgentActionTag()`), ẩn SĐT/Email cá nhân và thẻ giả đánh giá (`sanitizeReviewSnippet()`), cache `quickInsightsCache` và giới hạn mức giảm giá tối đa (không quá 50% đơn tối thiểu) (`validateCouponSafety()`) cho 4 tác vụ quản trị có người dùng xác nhận. Phía khách hàng tích hợp **AI Concierge Weighted Hybrid RAG** (0,20 BM25 + 0,80 Dense RRF $k=60$, đồng bộ làm mới/xóa cache qua `FoodServiceImpl`, kiểm chứng `dishId`) và tầng dự phòng xếp hạng trọng số **WSM**.
7. **Phát triển phân hệ Quản lý Kho nguyên liệu Nguyên tử (Atomic Stock Depletion):** Sắp xếp khóa bằng `TreeMap` chống deadlock, khấu trừ và hoàn trả tồn kho bằng truy vấn SQL có điều kiện (`atomicDepleteStock`), tự khóa món khi chạm ngưỡng 0 và ghi nhật ký `InventoryLog`.
8. **Thiết kế cơ sở dữ liệu chuẩn hóa và Hệ sinh thái dữ liệu thử nghiệm:** Xây dựng mô hình ERD gồm 21 bảng theo chuẩn 3NF (có một số trường tính sẵn phục vụ hiệu năng), bộ dữ liệu mẫu chạy cục bộ gồm 16 nhà hàng, 82 món ăn kèm nguyên liệu trong ứng dụng và kho mở rộng 1.000 món ăn cho kiểm thử RAG.
9. **Giao diện người dùng hiện đại và Bảo vệ Điều hướng Phân quyền:** Thiết kế giao diện Dark Mode trên Material-UI 9, Recharts và TailwindCSS, lưới 4 cột thích ứng, thanh Navbar phân quyền và cảnh báo xác thực trực quan.
10. **Kiểm thử tự động, Đo độ trễ Hệ thống & Kiểm chứng Khả thi AI Minh bạch:** Ghi nhận **32/32 ca kiểm thử mặc định PASS** trên 7 lớp Maven (cùng 2 bộ runner điều kiện đạt 2/2 PASS) kèm báo cáo độ phủ JaCoCo (`52,2%--100,0%` ở các lớp điều tuyến/bảo mật/AI cốt lõi; `35,7%` tổng dự án); đo trực tiếp trên Embedded Tomcat + MySQL InnoDB thật cho thấy tranh chấp 100 luồng trừ 50 tồn kho đạt **50 thành công, 50 bị từ chối, tồn kho cuối bằng 0** trong **141,92 ms** và WebSocket push trung bình **0,72 ms**; trên kiểm chứng khả thi AI đạt **Violation $F_1 = 94,7\%$**, **Macro-$F_1 = 87,2\%$** cho Cascade 2 tầng (đánh đổi 5,3 điểm F1 để cắt 72,8% số mẫu gửi LLM so với *Gemini Only* đạt 100,0% trên trọn bộ 250 mẫu) và trên kho 1.000 món ăn (đo ngoại tuyến bằng vector đại diện **Dense LSA 256d** thay cho `gemini-embedding-001`) đạt **0,0% Zero-Result**, **Hit@3 = 99,0%**, **MRR = 0,988** và **nDCG@5 = 0,916** (đo ngoại tuyến bằng LSA; bộ câu hỏi thử nghiệm còn đơn giản nên các phương pháp đều đạt trên 99% (Hit@5), chủ yếu để kiểm tra luồng tìm kiếm chạy đúng).

### 6.1.2. Đánh giá Đặc trưng Kỹ thuật của Hệ thống
* **Tính hoàn thiện tổng thể từ đầu đến cuối của Hệ thống Phần mềm:** Giải quyết trọn vẹn chu trình vận hành F&B từ giao diện khách hàng (Guest Browsing, RAG Chatbot, giỏ hàng, Stripe/COD) đến điều phối bếp (WebSocket thời gian thực, trừ kho nguyên tử) và quản trị sàn (RBAC, kiểm duyệt 2 tầng, AI Copilot đa mô hình).
* **Cách tiếp cận kỹ thuật chú trọng an toàn và minh bạch thực nghiệm:** Đặt ưu tiên cho các lớp bảo vệ dữ liệu (câu lệnh SQL nguyên tử cho tồn kho, kiểm tra quyền sở hữu tài nguyên, bắt buộc dùng mã món thật từ CSDL mã món, ẩn SĐT/Email cá nhân/Prompt Injection, giới hạn mức giảm giá tối đa và phân tách đánh giá kiểm duyệt không thiên vị số sao) và trình bày trung thực cả ưu điểm lẫn đánh đổi trong kết quả đo đạc.
* **Kiến trúc mã nguồn phân tầng rõ ràng:** Codebase được tổ chức phân tầng theo chuẩn mực (Controller, Service, Repository, DTO, Redux Slices, Components), kèm bộ kiểm thử tự động và độ phủ JaCoCo dễ chạy lại để hồi quy sau mỗi lần chỉnh sửa.

## 6.2. Hạn chế Hiện tại của Hệ thống
Bên cạnh những kết quả đạt được, hệ thống vẫn tồn tại một số hạn chế kỹ thuật và giới hạn thực nghiệm cần nhìn nhận thẳng thắn:
* **Đơn vị định mức nguyên liệu còn giản lược:** Thực thể `Food` và `IngredientsItem` hiện liên kết `@ManyToMany`, nên mỗi suất món đặt quy ước tiêu thụ `1,0` đơn vị cho mỗi nguyên liệu gắn với món thay vì bảng định lượng chi tiết theo gram/ml riêng cho từng công thức.
* **Giới hạn cỡ mẫu, gán nhãn và môi trường đo thực nghiệm AI:** Tập Test kiểm duyệt hiện chỉ có 20 mẫu vi phạm (Wilson 95% CI của Cascade Recall còn rộng $[69,9;\ 97,2]\%$) và toàn bộ 759 mẫu do một mình tác giả tự gán nhãn (chưa có người đánh giá độc lập thứ hai); thử nghiệm RAG ngoại tuyến dùng `TruncatedSVD 256d LSA` thay cho `gemini-embedding-001` (và kho 1.000 món có 918 biến thể sinh tự động), chưa đo tự động tỷ lệ sinh `dishId` đầu cuối qua Live LLM trên 100 truy vấn; đồng thời chính sách voucher $\text{AOV} \times 1,25$ chưa có thử nghiệm A/B Testing trên lưu lượng đơn hàng thật.
* **Giới hạn bảo mật JWT phía Client, kiểm thử tải phân tán và giao diện:** Token JWT hiện lưu ở `localStorage` phía Frontend (tiềm ẩn rủi ro nếu phát sinh lỗ hổng XSS) thay vì cookie `HttpOnly`, và chưa có cơ chế xoay vòng khóa ký hay thu hồi phiên tức thì; các ca đo độ trễ HTTP/WebSocket ($p_{50}/p_{95}$) và tranh chấp MySQL InnoDB 100 luồng thực hiện trên máy đơn cục bộ (`localhost`), chưa kiểm thử chịu tải phân tán hay kiểm thử UI tự động E2E/khảo sát người dùng thật; độ phủ đơn vị JaCoCo tổng thể đạt 35,7% trên 66 lớp.
* **Phương thức thanh toán nội địa và định vị Shipper GPS:** Mới tích hợp cổng Stripe quốc tế và COD, chưa kết nối các ví điện tử và cổng thanh toán nội địa (VNPay-QR, MoMo, ZaloPay) và chưa tích hợp bản đồ GPS theo dõi tài xế.

## 6.3. Định hướng Phát triển trong Tương lai
1. **Chuẩn hóa bảng định lượng công thức (định lượng chi tiết công thức món ăn) & Dự báo Nhu cầu:** Bổ sung thực thể trung gian lưu định lượng chính xác (gram, ml) cho từng cặp món ăn -- nguyên liệu, kết hợp mô hình dự báo nhu cầu nhập kho theo mùa và sự kiện.
2. **Mở rộng Đánh giá AI và Tinh chỉnh Truy hồi:** Bổ sung mẫu vi phạm cho tập kiểm duyệt và tiến hành gán nhãn chéo độc lập để đo hệ số đồng thuận độ đồng thuận giữa nhiều người đánh giá; thử nghiệm đánh giá trực tiếp trên `gemini-embedding-001`, đo tỷ lệ tuân thủ `dishId` đầu cuối và tinh chỉnh truy vấn có điều kiện giá; tiến hành A/B Testing cho cơ chế gợi ý voucher kích cầu AOV.
3. **Nâng cấp Bảo mật Phiên, Kiểm thử tải phân tán và Mở rộng Thanh toán Nội địa / Shipper App:** Chuyển lưu trữ phiên sang `HttpOnly` cookie kèm cơ chế refresh/thu hồi token; mở rộng kiểm thử tải phân tán nhiều máy chủ, kiểm thử UI tự động E2E và khảo sát người dùng; tích hợp VNPay-QR, MoMo, ZaloPay và phát triển ứng dụng cho tài xế tích hợp GPS.
4. **Đóng gói Container và Mở rộng Kiến trúc:** Đóng gói hệ thống bằng Docker/Docker Compose và từng bước tách các dịch vụ có nhu cầu tải khác biệt (Order, Inventory, AI Service) khi mở rộng quy mô.

---

\newpage

# TÀI LIỆU THAM KHẢO

### Tài liệu tiếng Việt
1. Cục Thương mại điện tử và Kinh tế số -- Bộ Công Thương, *Sách trắng Thương mại điện tử Việt Nam 2023*, Hà Nội, 2024.

### Tài liệu tiếng Anh
2. Sommerville, I., *Software Engineering, 10th Edition*, Pearson Education, 2016.
3. Walls, C., *Spring in Action, Sixth Edition*, Manning Publications, 2022.
4. Spilca, L., *Spring Security in Action, Second Edition*, Manning Publications, 2024.
5. Banks, A., & Porcello, E., *Learning React: Modern Patterns for Developing React Applications, 2nd Edition*, O'Reilly Media, 2020.
6. Redux Team, *Redux Toolkit Documentation: The official, opinionated, batteries-included toolset for efficient Redux development*, Available: https://redux-toolkit.js.org/, Accessed: November 2026.
7. Stripe Inc., *Stripe API Reference*, Available: https://docs.stripe.com/api, Accessed: November 2026.
8. Fielding, R. T., *Architectural Styles and the Design of Network-based Software Architectures*, Doctoral dissertation, University of California, Irvine, 2000.
9. Silberschatz, A., Korth, H. F., & Sudarshan, S., *Database System Concepts, 7th Edition*, McGraw-Hill, 2020.
10. Rescorla, E., *The Transport Layer Security (TLS) Protocol Version 1.3*, RFC 8446, Internet Engineering Task Force (IETF), 2018.
11. Martin, R. C., *Clean Architecture: A Craftsman's Guide to Software Structure and Design*, Prentice Hall, 2017.
12. Jones, M., Bradley, J., & Sakimura, N., *JSON Web Token (JWT)*, RFC 7519, Internet Engineering Task Force (IETF), 2015.
13. Robertson, S., & Zaragoza, H., *The Probabilistic Relevance Framework: BM25 and Beyond*, Foundations and Trends in Information Retrieval, Vol. 3, No. 4, pp. 333--389, 2009.
14. Cormack, G. V., Clarke, C. L. A., & Buettcher, S., *Reciprocal Rank Fusion outperforms Condorcet and individual Rank Learning Methods*, SIGIR '09, pp. 758--759, 2009.
15. Lewis, P., et al., *Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks*, Advances in Neural Information Processing Systems 33 (NeurIPS 2020), pp. 9459--9474, 2020.
16. Talluri, K. T., & van Ryzin, G. J., *The Theory and Practice of Revenue Management*, Springer Science & Business Media, 2004.
17. Triantaphyllou, E., *Multi-Criteria Decision Making Methods: A Comparative Study*, Applied Optimization, Vol. 44, Springer, 2000.
18. Deerwester, S., Dumais, S. T., Furnas, G. W., Landauer, T. K., & Harshman, R., *Indexing by Latent Semantic Analysis*, Journal of the American Society for Information Science, Vol. 41, No. 6, pp. 391--407, 1990.
19. Järvelin, K., & Kekäläinen, J., *Cumulated Gain-Based Evaluation of IR Techniques*, ACM Transactions on Information Systems (TOIS), Vol. 20, No. 4, pp. 422--446, 2002.
20. OWASP Foundation, *OWASP API Security Top 10 -- 2023*, Available: https://owasp.org/API-Security/editions/2023/en/0x11-t10/, 2023.
