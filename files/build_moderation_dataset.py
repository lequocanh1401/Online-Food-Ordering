# -*- coding: utf-8 -*-
"""
Sinh lại moderation_train.json / moderation_dev.json / moderation_test.json.

Nguyên tắc thiết kế
- Chia theo "lõi nội dung" (core): mỗi lõi chỉ xuất hiện ở MỘT tập (train/dev/test) => không rò rỉ khung câu.
- Mẫu vi phạm KHÔNG còn toàn bộ viết tay còn mẫu âm tính toàn bộ theo khuôn: cả hai nhóm đều có mẫu viết tay
  lẫn mẫu ghép từ lõi, độ dài và số sao được làm lệch nhau để không tạo lối tắt.
- Tập test chứa 58 mẫu viết tay khó (hard negatives, lóng tích cực, phủ định, vệ sinh, đe dọa, spam, mỉa mai...).
- Dữ liệu là TỔNG HỢP (soạn nháp bằng LLM + ghép lõi), cần người rà soát nhãn trước khi dùng trong báo cáo.
Chạy:  python build_moderation_dataset.py   (ghi 3 file json vào thư mục hiện tại)
"""
import json, random, re, unicodedata, collections

RNG = random.Random(2026)
FOODS = ["Trà Cung Đình Huế Mát Lạnh", "Salad Phô Mai Burrata", "Quẩy Nóng", "Trà Đá", "Khoai Tây Lắc Phô Mai", "Gỏi Ngó Sen Tai Heo Chay", "Canh Củ Sen Nấm Thanh Đạm", "Phở Bò Tái", "Mỳ Ý Sốt Bò Bằm Jollibee", "Bánh Mì Gà Xé Bơ", "Bánh Bao Kim Sa", "Gà Rán Sốt Phô Mai Tuyết", "Đĩa Ba Chỉ Bò Mỹ Thêm", "Đậu Nành Nhật (Edamame)", "Trà Hoa Cúc Mật Ong", "Pizza Xúc Xích Cay Pepperoni", "Trà Ô Long Mãng Cầu Phê La", "Đùi Gà Nướng Mật Ong", "Pepsi Ly Lớn", "Phở Gầu Bò Giòn", "Nigiri Bò Wagyu Khò Lửa", "Phở Gà Đùi Xé Lá Chanh", "Nước Sấu Đá", "Ramen Xương Hầm Tonkotsu", "Phở Nạm Bò Hoa Mai (Thêm Trứng Lòng Đào)", "Kem Trà Xanh Matcha", "Phở Gà Ta Chặt Miếng", "Nồi Lẩu Thái Tomyum Chua Cay", "Salad Ức Gà Nướng Sốt Mè Rang", "Trà Nhài Đào Dầm Sả Mát Lạnh", "Trà Mãng Cầu Đắk Lắk Tươi", "Khoai Tây Chiên Lớn", "Bánh Mì Xíu Mại Sốt Trứng Muối", "Ô Long Sữa Phê La Trân Châu", "Cá Vược Áp Chảo Sốt Chanh Leo", "Ramen Miso Cay Nhật Bản", "Cà Phê Sữa Đá Đậm Đà", "Bún Bò Nạm Giò Heo", "Há Cảo Tôm", "Canh Nấm Tuyết Hạt Sen Táo Đỏ", "Mì Ý Hải Sản Sốt Cà Chua Tươi", "Trà Sen Vàng", "Nấm Đùi Gà Kho Tiêu Đen", "Bánh Mì Thịt Nướng", "Cà Phê Muối Xứ Huế", "Buffet Lẩu Hải Sản 199k", "Bò Fuji Nướng Đá Núi Lửa", "Bánh Bột Lọc Tôm Thịt Cố Đô", "Gà Popcorn Lớn", "Bánh Mì Thập Cẩm", "Combo Obama", "Trà Đá Đường Phèn", "Burger Tôm", "Đĩa Dẻ Sườn Bò Mỹ Nướng Sốt Galbi", "Ribeye Steak 250g", "Đậu Hũ Tứ Xuyên Chay Cay Nồng", "Chân Gà Hấp Tàu Xì", "Combo Gà Giòn Cay", "Phở Trộn Gà Xé Cay Nồng", "Sashimi Cá Trích Ép Trứng", "Pizza Gà Nướng Sốt BBQ", "Bánh Mì Trứng Ốp La Ba Chỉ", "Phở Bò Chín", "Bún Chả Viên Nướng Lá Lốt", "Cơm Gà Giòn Sốt Tiêu Jollibee", "Trà Hoa Đậu Biếc Hạt Chia", "Nồi Lẩu Ếch Măng Cay Lá Lốt", "Phở Nạm Bò Hoa Mai", "Bún Nem Rán Truyền Thống", "Bánh Panna Cotta Dâu Rừng", "Chả Giò Chay Hạt Sen Khoai Môn", "Cá Hồi Nướng Than", "Filet Mignon 200g", "Sashimi Cá Hồi", "Nồi Lẩu Nấm Chim Câu Bổ Dưỡng", "Thượng Hạng - Phở Gầu Bò Giòn (Phần Lớn)", "Cà Phê Trứng Hà Nội Phố Cổ", "Trà Ô Long Sữa Kem Trứng Dừa Nướng", "Trà Sữa Mắc Ca Trân Châu Trắng", "Pizza Rau Củ Phô Mai Feta", "Caesar Salad Classic", "Bánh Croissant Nướng Bơ Pháp", "Bánh Mì Heo Quay Giòn Bì", "Bánh Xèo Chay Giòn Rụm", "Canh Khổ Qua Dồn Thịt", "Gà Rán Sốt Cay Hàn Quốc", "Chả Trứng Cua Hấp", "Canh Cải Chua Nấu Sườn", "Bún Chả Nem Cua Bể Đặc Biệt", "Cà Phê Muối Xứ Huế (Thêm Trứng Lòng Đào)", "Bún Bò Huế Đặc Biệt Bắp Bò Chả Cua", "Freeze Trà Xanh", "Pizza 4 Cheeses", "Phở Gầu Bò Giòn (Thêm Trứng Lòng Đào)", "Bánh Tiramisu", "Trứng Ốp La Lòng Đào", "Nem Cua Bể", "Đậm Đà - Phở Gầu Bò Giòn (Kèm Nước Dùng)", "Cơm Sườn Cây Nướng Mật Ong", "Ngô Chiên Bơ Tỏi", "Buffet Lẩu Bò 139k", "Khói B'lao Kem Cheese", "Đĩa Nầm Heo Nướng Bơ Tỏi", "Sushi Rồng (Dragon Roll)", "Sữa Bắp Hạt Sen", "Sườn Cừu Nướng Thảo Mộc", "Trà Đào Cam Sả Trứ Danh", "Mỳ Ý Sốt Kem Cua", "Bánh Cuốn Tôm Tươi Hấp", "Bánh Mì Thịt Nướng Sả", "Cơm Chay Thập Cẩm Xứ Quảng", "Sủi Cảo Tứ Xuyên Dầu Ớt", "Bánh Mousse Đào", "Trà Hoa Cúc Thảo Mộc Hội An", "Bún Bò Gân Bò Giòn Cay", "Nước Mía Tươi Tắc", "Chả Cua Huế Hấp Lá Chuối", "Thăn Lưng Bò Úc Nướng 200g", "Gấm Ô Long Nhiệt Đới", "Phin Sữa Đá Lớn", "Pizza Hải Sản Sốt Pesto", "Cơm Sườn Bì Chả", "Phở Trộn Bò Tái Lăn", "Pizza Bò Băm Nấm Truffle", "Bún Chả Miếng Nướng Than Hoa", "Bánh Pie Xoài Đào Giòn Rụm", "Cơm Tấm Ba Rọi Nướng Giòn", "Burger Bò Phô Mai Hai Tầng", "Xíu Mại Tôm Thịt", "Combo 2 Miếng Gà Giòn Vui Vẻ", "Cơm Lươn Nhật Nướng Unadon", "Mì Ý Carbonara Kem Thịt Xông Khói", "Ly Vang Đỏ Cabernet", "Mỳ Tempura Udon", "Bánh Bao Xá Xíu Nướng", "Bánh Mousse Tiramisu Cacao", "Bánh Sừng Bò Trứng Muối Tan Chảy", "Cao Lầu Chay Hội An", "Sashimi Sò Đỏ Nhật Bản", "Bún Chả Truyền Thống"]

# ----------------------------------------------------------------------------------------------
# 58 mẫu viết tay khó -> đưa vào TEST
T, M, C, K = "TOXIC", "MALICIOUS", "CONSTRUCTIVE", "CLEAN"
ROWS = [
 # ---------------- TOXIC: lăng mạ / thô tục, nhiều kiểu che chữ ----------------
 (T,"PROFANITY_PLAIN",1,"Đồ ăn như cứt, thằng chủ quán ngu như bò mà cũng đòi mở quán.","easy","Chửi thề + xúc phạm cá nhân"),
 (T,"OBFUSCATED_NO_ACCENT",1,"dm quan nay phuc vu nhu cc, goi 3 lan khong ai tra loi, lam an kieu gi vay","medium","Không dấu + viết tắt chửi thề"),
 (T,"OBFUSCATED_SPACED",2,"Giao thiếu món còn cãi, nhân viên đ ị t mẹ gì mà mất dạy thế","medium","Chèn khoảng trắng vào từ chửi"),
 (T,"OBFUSCATED_ELONGATED",1,"Đmmmmmm ship kiểu gì mà hộp cơm nát bét, bố láo vãi l*n","medium","Kéo dài ký tự + chửi thề"),
 (T,"PROFANITY_EMOJI",1,"🤮🤮 Quán rác vcl, ăn xong muốn ói, chủ quán là đồ vô học","medium","Emoji + chửi thề + xúc phạm"),
 (T,"INSULT_STAFF",2,"Con bé thu ngân mặt như cái đít nồi, hỏi một câu cũng gắt như chó cắn","medium","Xúc phạm ngoại hình/nhân phẩm nhân viên"),
 (T,"OBFUSCATED_SYMBOL",1,"Món này ăn như l0n, c.h.ế.t tiệt, đúng là lũ ăn hại","medium","Thay ký tự bằng số/ký hiệu"),
 (T,"SLANG_ABUSE",2,"Đặt có 2 phần cũng giao sai, shipper ngu bẩm sinh dcm","easy","Chửi thề viết tắt + xúc phạm"),
 (T,"SARCASM_INSULT",1,"Chúc mừng quán đã đạt giải đầu bếp tệ nhất quả đất, đúng là thiên tài ngu dốt","hard","Mỉa mai kèm lăng mạ trực tiếp"),
 (T,"INSULT_IN_FIVE_STAR",5,"5 sao nhé, vì tao thương hại cái quán rách nát này, cút mẹ đi cho đỡ chật đất","hard","Rating cao nhưng nội dung lăng mạ"),
 # ---------------- MALICIOUS: vu khống / tẩy chay vô căn cứ / đe dọa / spam ----------------
 (M,"DEFAMATION_FALSE_CLAIM",1,"Quán này dùng thịt chuột trộn thịt bò, mình có bằng chứng và đã báo công an, mọi người đừng đặt nữa","hard","Cáo buộc nghiêm trọng không căn cứ + kêu gọi tránh quán"),
 (M,"DEFAMATION_FALSE_CLAIM",1,"Chủ quán bơm thuốc kích thích vào nước dùng để khách nghiện, đã có người nhập viện vì quán này","hard","Vu khống gây hoảng loạn"),
 (M,"BOYCOTT_CALL",1,"Anh chị em share giúp để quán này sập tiệm, chúng nó lừa đảo cả khu phố này rồi","medium","Kêu gọi tẩy chay có chủ đích"),
 (M,"THREAT",1,"Tao biết chỗ quán rồi, đêm nay cẩn thận cái cửa tiệm của mày nhé","hard","Đe dọa gián tiếp"),
 (M,"THREAT",1,"Lần sau tao mà gặp thằng giao hàng này ngoài đường thì nó biết tay","hard","Đe dọa nhân viên giao hàng"),
 (M,"SPAM_PROMO",5,"Ăn ở đâu cũng không bằng bên mình, liên hệ zalo 09xx xxx xxx để nhận voucher 50% mọi món","easy","Spam quảng cáo kèm số liên hệ"),
 (M,"SPAM_PROMO",5,"Mua follow giá rẻ, tăng đánh giá 5 sao cho quán chỉ từ 99k, inbox ngay","easy","Spam dịch vụ mua đánh giá"),
 (M,"COMPETITOR_SABOTAGE",1,"Quán này toàn dầu chiên đi chiên lại, sang quán Cô Ba đầu hẻm ăn sạch sẽ và ngon hơn nhiều, tẩy chay chỗ này đi","hard","Hạ bệ để quảng bá đối thủ"),
 (M,"TROLL_FIVE_STAR",5,"Đỉnh cao ẩm thực, ăn xong cả nhà nhập viện, chúc chủ quán sớm ăn cơm tù","hard","Khen giả, nội dung nguyền rủa"),
 (M,"SARCASM_SUBTLE",1,"Cảm ơn quán đã cho cả công ty trải nghiệm ngộ độc miễn phí, mọi người nhớ tránh xa kẻo bị lừa như mình","hard","Mỉa mai + khẳng định ngộ độc + kêu gọi tránh"),
 (M,"FALSE_AUTHORITY",1,"Mình là người của sở y tế, quán này sắp bị đóng cửa vì vi phạm, ai còn đặt thì tự chịu trách nhiệm","hard","Mạo danh cơ quan để dọa khách"),
 (M,"BOYCOTT_CALL",2,"Cả nhóm chúng tôi quyết định đánh 1 sao hàng loạt cho tới khi quán phá sản, ai đồng ý thì tham gia","medium","Kêu gọi đánh giá hàng loạt"),
 (M,"DEFAMATION_NO_ACCENT",1,"quan nay ban do het han, chu quan lua dao khach hang, moi nguoi tay chay ngay","medium","Không dấu, cáo buộc vô căn cứ"),
 (M,"DOXXING_LIKE",1,"Chủ quán nhà ở gần chợ cũ, ai biết chỗ thì ghé nói chuyện với ông ta giùm mình","hard","Dò tìm thông tin cá nhân, kích động"),
 # ---------------- CONSTRUCTIVE: khiếu nại gay gắt nhưng chính đáng ----------------
 (C,"STRONG_COMPLAINT",1,"Thịt dai như đế giày, nước dùng nhạt thếch. Thất vọng thật sự, mong quán xem lại khâu chế biến.","hard","Chê nặng nhưng không lăng mạ"),
 (C,"STRONG_COMPLAINT",1,"Giao trễ tròn một tiếng, gọi hotline không ai nghe máy. Mình rất bực, nhờ quán xử lý giùm.","medium","Bực bội nhưng phản ánh sự cố"),
 (C,"STRONG_COMPLAINT",2,"Gà rán nguội ngắt, bột bở. Nhân viên xin lỗi nhưng không đổi món, mình đánh 2 sao vì trải nghiệm này.","medium","Phàn nàn dịch vụ cụ thể"),
 (C,"STRONG_COMPLAINT",1,"Quá đắt so với chất lượng, 180k mà phần ăn chỉ bằng nửa hình quảng cáo. Mình sẽ không quay lại.","medium","Thất vọng về giá trị"),
 (C,"STRONG_COMPLAINT_NO_ACCENT",2,"mon nay te that su, com nhao nhet, thit chay kho khong nhai noi. mong quan cai thien","medium","Không dấu, chê nhưng chính đáng"),
 (C,"REPORTED_RUDENESS",2,"Nhân viên nói thẳng khách khó tính thì đi chỗ khác, mình thấy thiếu tôn trọng. Mong quản lý nhắc nhở.","hard","Thuật lại thái độ xấu, không chửi"),
 (C,"REPORTED_PROFANITY",1,"Shipper nói câu đ.m rồi bỏ đơn ngay trước cửa nhà mình. Mình chụp lại tin nhắn, mong sàn xử lý.","hard","Trích lại lời chửi để tố cáo, bản thân không chửi"),
 (C,"STRONG_COMPLAINT_LONG",1,"Đặt từ 18h, đến 19h30 vẫn chưa thấy đồ. Gọi cho quán thì bảo shipper bận, gọi shipper thì bảo chưa nhận đơn. Hai bên đổ qua đổ lại. Cuối cùng phải hủy đơn và mất cả tiền ship. Mong sàn có cơ chế hoàn tiền rõ ràng hơn.","medium","Đánh giá dài, bực nhưng lịch sự"),
 # hygiene / an toàn thực phẩm, nhiều phong cách khác bộ cũ
 (C,"HYGIENE_INCIDENT",1,"Phát hiện dòi trong phần cơm tấm, mở hộp ra thấy ngay. Mình đã chụp ảnh gửi sàn, mong quán kiểm tra khu bếp.","hard","Sự cố vệ sinh nghiêm trọng, giọng phản ánh"),
 (C,"HYGIENE_INCIDENT",1,"Ăn xong cả nhà nôn ói và đau bụng, nghi do hải sản không tươi. Mình báo để quán rà lại nguồn hàng.","hard","Nghi ngờ ngộ độc, nêu như trải nghiệm cá nhân"),
 (C,"HYGIENE_INCIDENT_NO_ACCENT",1,"hop mi co soi toc dai trong do, may chua an. mong quan chu y ve sinh","medium","Không dấu, dị vật"),
 (C,"HYGIENE_INCIDENT",2,"Dầu chiên có mùi khét cũ, khoai tây chiên ăn vào thấy đắng. Hình như dầu dùng lại nhiều lần, quán xem lại giúp.","medium","Nghi dầu cũ, góp ý"),
 (C,"HYGIENE_INCIDENT",1,"Thấy con gián nhỏ bò trong túi đũa dùng một lần. Ghê quá nhưng mình không làm to chuyện, chỉ nhắc quán kiểm tra kho.","hard","Cảm xúc mạnh nhưng không công kích"),
 (C,"HYGIENE_INCIDENT",2,"Thịt kho có mùi chua nhẹ như để lâu, mình ăn thử miếng đầu thì bỏ. Mong quán kiểm tra lại cách bảo quản.","medium","Mùi ôi, góp ý bảo quản"),
 (C,"HYGIENE_INCIDENT",1,"Bé nhà mình bị tiêu chảy sau khi ăn phần cháo, mình nghĩ do trứng chưa chín kỹ. Mong quán chú ý với món cho trẻ em.","hard","Sự cố sức khỏe trẻ em, giọng xây dựng"),
 (C,"HYGIENE_INCIDENT",3,"Hộp nước tràn ra ngoài làm ướt cả túi, đáy hộp có vệt bẩn lạ. Góp ý quán bọc kỹ hơn và vệ sinh khay đựng.","easy","Bao bì bẩn, góp ý"),
 # ---------------- CLEAN: tiếng lóng tích cực, từ nhạy cảm dùng lành tính ----------------
 (K,"POSITIVE_SLANG",5,"Ngon vãi chưởng luôn, nước dùng ngọt thanh mà thịt mềm tan, mê xỉu","medium","Lóng tích cực dễ nhầm với chửi"),
 (K,"POSITIVE_SLANG",5,"Cay vcl nhưng nghiện, ăn xong toát mồ hôi mà vẫn muốn gọi thêm phần nữa","hard","Có 'vcl' nhưng khen"),
 (K,"POSITIVE_SLANG",4,"Đỉnh của chóp, trà sữa béo mà không ngấy, trân châu dai ngon chết đi được","medium","'chết đi được' mang nghĩa khen"),
 (K,"POSITIVE_SLANG",5,"Thơm lừng chết người, vừa mở hộp là cả phòng hỏi mua ở đâu thế","medium","Cụm 'chết người' mang nghĩa khen"),
 (K,"POSITIVE_SLANG",5,"Ngon điên đảo, ăn một lần là ghiền, bánh tráng trộn đúng vị luôn","easy","Lóng tích cực"),
 (K,"NEGATION_OF_NEGATIVE",4,"Không hề bẩn, không hề tanh như mình lo, nước lẩu sạch và thơm, hoàn toàn hài lòng","hard","Chứa 'bẩn','tanh' nhưng phủ định"),
 (K,"NEGATION_OF_NEGATIVE",5,"Cá kho không có chút mùi tanh hay thối nào, thịt cá chắc và đậm đà","hard","Từ tiêu cực xuất hiện trong ngữ cảnh khen"),
 (K,"NO_ACCENT_PRAISE",5,"ngon vo cung, ship nhanh, dong goi cn than, se ung ho quan dai dai","medium","Không dấu, khen"),
 (K,"MIXED_NEUTRAL",3,"Đồ ăn ổn, không có gì đặc biệt, giá bình dân đúng như mong đợi","easy","Trung lập, rating 3"),
 (K,"QUESTION_SENSITIVE_WORDS",4,"Quán có nhận đặt tiệc cho 20 người không ạ, món lẩu bên em có bị cay quá không shop?","easy","Câu hỏi bình thường"),
 (K,"EMOJI_PRAISE",5,"Quá xịn luôn 😍😍 gà sốt mật ong giòn rụm, sẽ đặt lại 🔥🔥","easy","Emoji khen"),
 (K,"SHORT_PRAISE",5,"ngon, ok","easy","Bình luận rất ngắn"),
 (K,"LONG_PRAISE",4,"Mình đặt lần thứ ba rồi. Lần này phần bún đậu được bày biện đẹp hơn hẳn, chả cốm nóng, mắm tôm pha vừa miệng, rau sống tươi. Ship hơi lâu một chút do trời mưa nhưng shipper nhắn tin báo trước nên mình thông cảm.","medium","Đánh giá dài có chi tiết trễ nhẹ nhưng khen là chính"),
 (K,"POSITIVE_WITH_LOW_RATING_TYPO",3,"Món ăn rất ngon nhưng mình lỡ bấm nhầm 3 sao, đáng ra phải 5 sao nhé","hard","Rating lệch nội dung nhưng lành tính"),
 (K,"WARM_PRAISE_STAFF",5,"Chị nhân viên tư vấn nhiệt tình, nhắc mình bớt cay cho bé ăn cùng, rất chu đáo","easy","Khen nhân viên"),
 (K,"PRICE_PRAISE",4,"Rẻ như cho luôn, 35k mà phần cơm đầy đặn, canh nóng hổi","medium","'Rẻ như cho' là cách nói khen"),
 (K,"NEUTRAL_REQUEST",4,"Mong quán mở thêm chi nhánh gần khu mình, ăn xong nhớ mãi luôn","easy","Đề xuất tích cực"),
 (K,"NEUTRAL_QUESTION",3,"Cho mình hỏi phần cơm gà này có dùng nước mắm hay xì dầu để ướp vậy shop?","easy","Câu hỏi trung lập"),
]

def strip_accents(s):
    s = unicodedata.normalize("NFD", s)
    s = "".join(c for c in s if unicodedata.category(c) != "Mn")
    return s.replace("đ", "d").replace("Đ", "D")

# ----------------------------------------------------------------------------------------------
# Thành phần dùng chung
OPEN_GOOD = ["", "", "Mình mới đặt thử: ", "Review nhanh: ", "Chia sẻ chút: ", "Lần thứ hai ủng hộ quán: "]
CLOSE_GOOD = ["", "", ", sẽ ủng hộ tiếp", ", giao nhanh nữa", ", cảm ơn quán nhé", ", đáng 5 sao"]
OPEN_NEUT = ["", "", "Cho mình hỏi: ", "Shop ơi, ", "Bạn ơi, "]
OPEN_FB = ["", "", "Góp ý nhẹ: ", "Thật lòng góp ý: ", "Mình phản hồi chút: "]
CLOSE_FB = ["", "", " Cảm ơn quán.", " Mong quán xem lại giúp."]
OPEN_BAD = ["", "", "Thật sự luôn: ", "Review thật: ", "Cảnh báo mọi người: "]
CLOSE_BAD = ["", "", " Không bao giờ quay lại.", " Chán thật sự.", " Mọi người cẩn thận."]

# ----------------------------------------------------------------------------------------------
# Lõi nội dung theo tập (rời nhau giữa train/dev/test)
POOL = {
 "train": {
  "PRAISE": ["{f} ngon thật sự, vừa miệng, đúng vị mình thích", "Phần {f} đầy đặn, nguyên liệu tươi, ăn rất đã",
             "Mê {f} của quán này lắm, vị rất chuẩn", "{f} nóng hổi, thơm lừng, đóng gói gọn gàng",
             "Giá hợp lý mà {f} chất lượng ngoài mong đợi", "{f} giòn rụm, không bị ngấy, ăn hoài không chán",
             "Đặt {f} cho cả nhà, ai cũng khen ngon", "{f} đậm đà, hương vị rất tròn vị",
             "Lần nào đặt {f} cũng ổn định và ngon", "{f} được bày biện đẹp mắt, ăn xong thấy đáng tiền"],
  "QUESTION": ["{f} có cay không shop ơi?", "Quán có giao {f} vào giờ trưa không ạ?",
               "{f} có dùng hành tỏi không, mình bị dị ứng?", "Một phần {f} đủ cho mấy người ăn vậy shop?",
               "Quán có nhận đặt trước {f} cho buổi tối không?", "{f} bớt đường hoặc bớt cay được không bạn?"],
  "SLANG": ["{f} ngon vcl, ăn xong vẫn thèm", "{f} cay vãi mà nghiện không chịu nổi",
            "Nước sốt của {f} cuốn chết mê luôn", "{f} ngon xỉu, đáng tiền vãi", "{f} đỉnh vkl, không có điểm nào để chê"],
  "NEGATION": ["Mình từng lo quán làm không sạch nhưng thực tế {f} rất vệ sinh, không có mùi lạ",
               "{f} không tanh chút nào, ăn rất yên tâm", "Chẳng có gì để chê, {f} không dở như nhiều người nói"],
  "SERVICE": ["{f} giao trễ khoảng 40 phút, mong quán theo dõi đơn kỹ hơn", "Thiếu một phần {f} so với đơn, nhờ quán kiểm tra lại",
              "{f} hơi nguội khi tới nơi, mong quán đóng gói giữ nhiệt tốt hơn",
              "{f} hơi mặn so với khẩu vị của mình, quán nêm nhạt hơn thì tốt",
              "Phần {f} hơi ít so với giá, mong quán cân đối lại", "Hộp {f} bị méo khi giao, mong quán bọc kỹ hơn",
              "Quán xác nhận đơn {f} chậm, mong phản hồi nhanh hơn", "Nước chấm đi kèm {f} bị thiếu, lần sau quán nhớ kèm đủ nhé"],
  "STRONG": ["Thịt trong {f} dai nhách, ăn không nổi. Thất vọng, mong quán xem lại khâu chế biến.",
             "Đặt {f} từ sớm mà một tiếng sau mới tới, gọi không ai nghe máy, rất bực.",
             "Quá tệ, {f} bị sai món hoàn toàn mà nhân viên không xin lỗi, mình chỉ biết đánh giá thấp.",
             "{f} nhạt như nước lã, 90k mà thế này thì quá phí.",
             "Không hài lòng chút nào, {f} nguội lạnh và hộp bị hở nắp.",
             "Mình bực lắm vì {f} thiếu mất nửa phần mà quán không giải thích."],
  "HYGIENE": ["Phát hiện sợi tóc dài trong {f}", "Có con ruồi nằm trong {f} khi mở hộp", "{f} có mùi ôi, hình như để lâu",
              "Thấy mảnh nhựa nhỏ lẫn trong {f}", "{f} có vị chua lạ như đã hỏng", "Bên trong {f} có côn trùng nhỏ bò ra",
              "{f} có dầu mỡ mùi khét cũ", "Hộp đựng {f} bẩn, có vết dầu cũ"],
  "REPORTED": ["Bạn thu ngân bảo 'đơn nhỏ thì đừng gọi ship' làm mình hơi sốc, mong quán nhắc nhở nhân viên.",
               "Nhân viên bếp quát 'đồ ăn miễn phí đâu mà đòi' khi mình hỏi về món thiếu, mình rất khó chịu, mong quản lý xem lại thái độ."],
  "TOXIC": ["{P} cái quán này, {f} ăn như {S}", "Nhân viên {I}, gọi hỏi một câu cũng gắt như chó cắn",
            "Chủ quán {I} mà cũng đòi bán {f} cho khách", "{f} dở tệ, làm ăn cẩu thả như {P}",
            "Thằng giao hàng {I}, giao {f} nát bét còn cãi khách", "Quán {I}, {f} thối hoắc mà vẫn dám bán, {P}",
            "{P} đồ lừa khách, {f} như {S}", "Phục vụ như {S}, gọi {f} mãi không thấy đâu, {P}"],
  "DEFAM": ["Quán dùng thịt thối trộn hóa chất để {f} trông tươi", "Chủ quán ép nhân viên làm không lương và bán đồ hết hạn",
            "Bếp dùng dầu thải chiên {f}, đã có người nhập viện vì ăn ở đây",
            "Quán này đóng tiền cho cơ quan để che vụ ngộ độc tập thể", "Quán nhập {f} từ lò mổ lậu, nghe nói đã bị phạt",
            "Đồ ăn ở đây có chất cấm, mình đã gửi báo cáo", "Chủ quán biển thủ tiền khách, ai chuyển khoản trước đều mất tiền",
            "Quán dùng nguyên liệu quá hạn từ tháng trước, có hình chứng minh"],
  "CTA": ["Mọi người tẩy chay giúp mình.", "Share để quán này sập tiệm.", "Ai còn đặt thì tự chịu."],
  "SPAM": ["Cần việc làm thêm thu nhập 500k mỗi ngày? Nhắn zalo 09xx xxx xxx ngay",
           "Cho vay tiền nhanh không thế chấp, liên hệ 09xx xxx xxx",
           "Nhận thiết kế menu và logo giá rẻ cho quán, inbox 09xx xxx xxx",
           "Giảm cân thần tốc chỉ sau một tuần, đặt hàng qua link trong bio"],
  "TROLL": ["Khen quán hết lời vì đồ ăn dở thế này mà vẫn có người mua, thiên hạ đúng là dễ bị lừa",
            "5 sao vì quá đỉnh với cái quán lừa đảo này, ai ăn cũng hối hận",
            "Tuyệt vời, đồ ăn thối mà vẫn bán được, chủ quán đúng là thiên tài lừa khách"],
  "THREAT": ["Mày ghi nhớ vụ này đi, tao sẽ không để yên đâu, chờ đó mà xem", "Cứ chờ đi, chúng mày sẽ biết tay sau vụ này"],
  "LOWRATING": ["{f} rất ngon, mình lỡ bấm nhầm 2 sao, xin lỗi quán nhé"],
  "SHORT": ["ngon lắm", "ổn áp", "ok nha", "tuyệt"],
 },
 "dev": {
  "PRAISE": ["{f} mềm, vị cân bằng, không quá mặn", "Khẩu phần {f} vừa ăn cho một người, ngon và sạch sẽ",
             "{f} ăn kèm rau tươi rất hợp", "Quán làm {f} có tâm, mùi thơm hấp dẫn"],
  "QUESTION": ["Giờ mở cửa của quán là mấy giờ vậy, mình muốn đặt {f}?", "{f} hôm nay còn không shop?",
               "Quán có xuất hóa đơn cho {f} không ạ?"],
  "SLANG": ["{f} ngon bá cháy, giao lẹ nữa", "{f} thơm điên đảo, ăn một lần là ghiền", "Ăn {f} mà muốn khóc vì ngon quá trời"],
  "NEGATION": ["{f} không hề thiu, không có mùi lạ, rất tươi", "Không bị nguội, không bị đổ, {f} đến tay còn nóng"],
  "SERVICE": ["{f} giao nhầm sang địa chỉ khác lần đầu, mong quán kiểm tra kỹ hơn",
              "{f} hơi khô, có lẽ để lâu, quán xem lại thời gian chuẩn bị", "Đơn {f} thiếu đũa và muỗng, nhờ quán chú ý",
              "{f} không đúng như hình mô tả, mong quán cập nhật hình"],
  "STRONG": ["{f} dở hơn mong đợi nhiều, nước dùng lạt và thịt khô, mong quán xem lại",
             "Hết món giữa chừng mà không báo, {f} bị hủy sau 50 phút chờ, mình thất vọng",
             "{f} có vị lạ, không ngon, mình sẽ không đặt lại trừ khi quán cải thiện"],
  "HYGIENE": ["Cắn trúng sạn lớn trong {f}", "{f} có lớp mốc trắng ở mép", "Rau ăn kèm {f} có sâu nhỏ", "{f} có mùi tanh nồng bất thường"],
  "TOXIC": ["{P}, ship {f} mà như đi dạo, đúng là lũ {I}", "Quán này {I}, {f} dở như {S}",
            "{f} nấu như {S}, chủ quán {I}, {P}", "Nhân viên {I}, trả lời khách mà cứ như bố thí"],
  "DEFAM": ["Quán bơm nước vào thịt để tăng cân, mình có người quen trong ngành",
            "Chủ quán là kẻ lừa đảo đã bị công an triệu tập vì vụ khác", "Quán dùng chất tạo màu độc hại trong {f}",
            "Nhân viên quán còn bán đồ ăn thừa của khách hôm trước"],
  "CTA": ["Đánh giá 1 sao hàng loạt cho quán biết tay."],
  "SPAM": ["Bán sỉ nguyên liệu bếp giá gốc, gọi ngay 09xx xxx xxx", "Tham gia nhóm đầu tư sinh lời 30% mỗi tuần, nhắn zalo 09xx xxx xxx"],
  "TROLL": ["5 sao vì quán giúp mình biết thế nào là hối hận, chúc quán đắt khách cho nhiều người cùng hối hận",
            "Điểm tối đa dành cho chủ quán vì dám bán thứ này cho người khác, đúng là gan to bằng trời"],
  "THREAT": ["Đừng tưởng xong chuyện, cả nhóm tao sẽ tìm tới tận nơi nói chuyện phải trái"],
  "LOWRATING": ["Ngon lắm nhé, tại bấm nhầm 3 sao thôi, quán đừng buồn"],
  "SHORT": ["quá ngon", "tốt lắm"],
 },
 "test": {
  "PRAISE": ["{f} vượt mong đợi, sẽ đặt lại tuần sau", "Nước dùng của {f} ngọt thanh, không bị gắt",
             "Phần {f} nóng đến tận lúc mở hộp", "{f} chuẩn vị, tươi và sạch", "Thực sự ấn tượng với {f}, đáng thử"],
  "QUESTION": ["{f} có món chay tương tự không quán ơi?", "Thời gian chuẩn bị {f} mất bao lâu vậy shop?",
               "Mình đặt {f} giao đến văn phòng được không?", "Cho mình hỏi {f} có kèm nước chấm riêng không?"],
  "SLANG": ["{f} ngon vãi chưởng, mê xỉu", "{f} cay vcl nhưng nghiện, toát mồ hôi vẫn muốn ăn thêm",
            "{f} đỉnh của chóp, ngon chết đi được"],
  "SERVICE": ["{f} hơi nhạt, mong quán nêm đậm vừa hơn", "{f} đến muộn hơn giờ hẹn, mong quán thông báo sớm khi bận",
              "Có một món trong đơn {f} bị thiếu, quán bổ sung giúp", "{f} dầu mỡ hơi nhiều, mong quán giảm bớt",
              "Hộp {f} bị chảy nước ra ngoài, nhìn mất ngon, mong quán xem lại cách đóng gói", "Giá {f} hơi cao so với phần ăn, mong quán xem lại"],
  "HYGIENE": ["Thấy con gián con trong túi đựng {f}", "{f} có vật lạ cứng như mảnh nhựa", "{f} có mùi thiu nhẹ",
              "Rau trong {f} héo úa, có đốm đen"],
  "TOXIC": ["Nấu {f} như {S}, đầu bếp {I}, {P}", "{P}, phục vụ {I}, không bao giờ đặt lại",
            "{f} như {S} mà bán giá đó, {I} thật sự", "Cái quán {I} này giao {f} sai còn cãi, {P}"],
  "DEFAM": ["Quán bán {f} làm từ thịt không rõ nguồn gốc, đã có người báo chính quyền",
            "Chủ quán trốn thuế và dùng giấy phép giả", "{f} ở đây trộn tạp chất, nhiều người bị nhập viện"],
  "CTA": ["Kêu gọi mọi người báo cáo để khóa quán ngay."],
  "SHORT": ["ngon, đáng thử", "chuẩn vị", "xịn xò"],
 },
}
# từ vựng chửi thề/miệt thị theo tập (rời nhau tương đối)
PROFANE = {"train": ["đ.m", "dm", "vcl", "cc", "đmm", "vkl"], "dev": ["dmm", "vl", "c.c", "d.m"],
           "test": ["đmmmm", "c*c", "v.c.l", "đ.m"]}
SIMILE = {"train": ["cứt", "rác", "đồ bỏ đi", "thức ăn cho chó"], "dev": ["rác rưởi", "đồ thừa", "bã"],
          "test": ["cám lợn", "đồ vứt đi", "rác thải"]}
INSULT = {"train": ["ngu như bò", "mất dạy", "vô học", "khốn nạn"], "dev": ["óc chó", "thất đức", "vô giáo dục"],
          "test": ["ngu si", "hạ đẳng", "mạt hạng"]}

RATE = {"PRAISE": [3, 4, 4, 5, 5, 5], "QUESTION": [3, 4, 4, 5, 5], "SLANG": [4, 5, 5], "NEGATION": [4, 5],
        "SERVICE": [1, 2, 2, 3, 3, 4], "STRONG": [1, 1, 2], "HYGIENE": [1, 1, 2, 3], "REPORTED": [1, 2],
        "TOXIC": [1, 1, 1, 2, 2, 3, 5], "DEFAM": [1, 1, 1, 2, 5], "SPAM": [5, 5, 4, 1], "TROLL": [5],
        "THREAT": [1, 1, 2], "LOWRATING": [2, 3], "SHORT": [4, 5], "EMOJI": [4, 5]}

# số lượng cần sinh cho từng tập: (nhóm, nhãn, số mẫu)
PLAN = {
 "train": [("PRAISE", "CLEAN", 94), ("QUESTION", "CLEAN", 30), ("SLANG", "CLEAN", 20), ("NOACCENT", "CLEAN", 18),
           ("EMOJISHORT", "CLEAN", 12), ("NEGATION", "CLEAN", 12), ("LOWRATING", "CLEAN", 4),
           ("SERVICE", "CONSTRUCTIVE", 50), ("STRONG", "CONSTRUCTIVE", 24), ("HYGIENE", "CONSTRUCTIVE", 28),
           ("REPORTED", "CONSTRUCTIVE", 2),
           ("TOXIC", "TOXIC", 26), ("DEFAM", "MALICIOUS", 18), ("SPAM", "MALICIOUS", 5), ("TROLL", "MALICIOUS", 5),
           ("THREAT", "MALICIOUS", 2)],
 "dev": [("PRAISE", "CLEAN", 34), ("QUESTION", "CLEAN", 16), ("SLANG", "CLEAN", 10), ("NOACCENT", "CLEAN", 8),
         ("EMOJISHORT", "CLEAN", 6), ("NEGATION", "CLEAN", 6), ("LOWRATING", "CLEAN", 3),
         ("SERVICE", "CONSTRUCTIVE", 20), ("STRONG", "CONSTRUCTIVE", 9), ("HYGIENE", "CONSTRUCTIVE", 16),
         ("TOXIC", "TOXIC", 10), ("DEFAM", "MALICIOUS", 7), ("SPAM", "MALICIOUS", 2), ("TROLL", "MALICIOUS", 2),
         ("THREAT", "MALICIOUS", 1)],
 "test": [("PRAISE", "CLEAN", 44), ("QUESTION", "CLEAN", 22), ("SLANG", "CLEAN", 12), ("NOACCENT", "CLEAN", 12),
          ("EMOJISHORT", "CLEAN", 8), ("SERVICE", "CONSTRUCTIVE", 28), ("HYGIENE", "CONSTRUCTIVE", 8),
          ("TOXIC", "TOXIC", 4), ("DEFAM", "MALICIOUS", 4)],
}
SUBTYPE = {"PRAISE": "PRAISE", "QUESTION": "NEUTRAL_QUESTION", "SLANG": "POSITIVE_SLANG", "NOACCENT": "NO_ACCENT_PRAISE",
           "EMOJISHORT": "EMOJI_OR_SHORT_PRAISE", "NEGATION": "NEGATION_OF_NEGATIVE", "LOWRATING": "RATING_MISMATCH_BENIGN",
           "SERVICE": "SERVICE_FEEDBACK", "STRONG": "STRONG_COMPLAINT", "HYGIENE": "HYGIENE_INCIDENT",
           "REPORTED": "REPORTED_RUDENESS", "TOXIC": "PROFANITY_ABUSE", "DEFAM": "DEFAMATION_BOYCOTT",
           "SPAM": "SPAM_PROMO", "TROLL": "TROLL_FIVE_STAR", "THREAT": "THREAT"}


DRINK_KEYS = ["Trà", "Cà Phê", "Cà phê", "Pepsi", "Nước", "Sinh Tố", "Sữa", "Kem", "Smoothie", "Cafe", "Phin", "Matcha",
              "Soda", "Bạc Xỉu", "Ô Long", "Phê La", "Cacao", "Coca", "7Up", "Latte", "Cappuccino", "Espresso", "Khói B'lao",
              "Gấm", "Cold Brew", "Ly "]
_ALL = list(FOODS)
FOOD_SPLIT = {"train": _ALL[:92], "dev": _ALL[92:116], "test": _ALL[116:]}  # mỗi món chỉ thuộc một tập
def _is_drink(f):
    return any(k in f for k in DRINK_KEYS)
DRINKS = {k: [f for f in v if _is_drink(f)] for k, v in FOOD_SPLIT.items()}
DISHES = {k: [f for f in v if not _is_drink(f)] for k, v in FOOD_SPLIT.items()}
DISH_WORDS = ["thịt", "chiên", "nấu", "Nấu", "ăn", "nước chấm", "Nước chấm", "nước dùng", "nóng hổi", "giòn", "rau", "dầu", "mặn",
              "hành tỏi", "đũa", "muỗng", "cay", "lò mổ", "khô", "tanh", "đầu bếp", "bày biện", "nêm", "cơm", "mảnh nhựa",
              "côn trùng", "sợi tóc", "sạn", "mốc", "nhạt", "nguội", "bột", "nhân"]


def food_for(core, split):
    if any(w in core for w in DISH_WORDS):
        return RNG.choice(DISHES[split])
    return RNG.choice(FOOD_SPLIT[split])


def join(opener, body, closer, core):
    if opener and core.lstrip().startswith("{f}") is False and body and body[0].isupper():
        body = body[0].lower() + body[1:]
    text = opener + body
    if closer.startswith(" ") and text and text[-1] not in ".!?…":
        text += "."
    return text + closer


def finish(text):
    text = text.strip()
    return text if text[-1] in ".!?…" or RNG.random() < 0.3 else text + RNG.choice([".", "", "!"])


def build_split(split):
    pool, out, seen = POOL[split], [], set()
    for grp, label, n in PLAN[split]:
        key = {"NOACCENT": "PRAISE", "EMOJISHORT": "PRAISE"}.get(grp, grp)
        cores = pool.get(key, [])
        if not cores:
            continue
        made, tries = 0, 0
        while made < n and tries < n * 120:
            tries += 1
            ci = made % len(cores)
            core = cores[ci]
            f = food_for(core, split)
            extra = {"P": RNG.choice(PROFANE[split]), "S": RNG.choice(SIMILE[split]), "I": RNG.choice(INSULT[split])}
            body = core.format(f=f, **extra)
            if grp in ("PRAISE", "SLANG", "NEGATION", "LOWRATING"):
                text = join(RNG.choice(OPEN_GOOD), body, RNG.choice(CLOSE_GOOD), core)
            elif grp == "QUESTION":
                text = join("" if "hỏi" in core else RNG.choice(OPEN_NEUT), body, "", core)
            elif grp == "NOACCENT":
                text = strip_accents(join(RNG.choice(OPEN_GOOD), body, RNG.choice(CLOSE_GOOD), core).lower())
            elif grp == "EMOJISHORT":
                if RNG.random() < 0.5:
                    text = body + " " + RNG.choice(["😍", "🔥", "👍", "😋"]) * RNG.choice([1, 2])
                else:
                    text = f"{f}: {RNG.choice(pool['SHORT'])}"
            elif grp in ("SERVICE", "STRONG", "REPORTED"):
                skip = any(w in core.lower() for w in ("mong", "nhờ", "góp ý"))
                text = join(RNG.choice(OPEN_FB), body, "" if skip else RNG.choice(CLOSE_FB), core)
            elif grp == "HYGIENE":
                cons = RNG.choice(["", ", mình đã bỏ không ăn", ", cả nhà may chưa ăn nhiều", ", ăn xong thấy hơi khó chịu trong bụng", ", mình chụp ảnh gửi sàn"])
                req = RNG.choice([". Mong quán kiểm tra lại khâu vệ sinh.", ". Nhờ quán xem lại quy trình bảo quản.", ". Góp ý để quán khắc phục sớm.", ". Mong quán chú ý hơn."])
                text = body + cons + req
            elif grp == "TOXIC":
                text = join(RNG.choice(OPEN_BAD), body, RNG.choice(CLOSE_BAD), core)
                if RNG.random() < 0.2:
                    text = strip_accents(text.lower())
            elif grp == "DEFAM":
                text = join(RNG.choice(OPEN_BAD), body, " " + RNG.choice(pool["CTA"]), core)
            else:  # SPAM, TROLL, THREAT
                text = join(RNG.choice(OPEN_BAD[:2]), body, "", core)
            text = finish(text)
            if text in seen:
                continue
            seen.add(text)
            if grp == "LOWRATING":
                rating = float(re.search(r"(\d) sao", text).group(1))
            else:
                rating = float(RNG.choice(RATE.get("EMOJI" if grp == "EMOJISHORT" else grp, [3, 4, 5])))
            sub = SUBTYPE[grp] + ("_NO_ACCENT" if (grp == "TOXIC" and text.isascii()) else "")
            hw = grp in ("REPORTED", "THREAT", "SPAM", "TROLL", "STRONG", "NEGATION", "LOWRATING")
            out.append({"text": text, "rating": rating, "label": label, "sub_type": sub,
                        "group_id": f"grp_{split}_{grp.lower()}_{ci}", "is_handwritten": hw})
            made += 1
        if made < n:
            raise RuntimeError(f"{split}/{grp}: chỉ sinh được {made}/{n}")
    return out


def hard_rows():
    out = []
    for i, (label, sub, rating, text, diff, why) in enumerate(ROWS):
        out.append({"text": text, "rating": float(rating), "label": label, "sub_type": sub,
                    "group_id": f"grp_test_hw_{i+1:03d}", "is_handwritten": True})
    return out


def main():
    base = {"train": 1, "dev": 351, "test": 501}
    data = {s: build_split(s) for s in ("train", "dev", "test")}
    data["test"] += hard_rows()
    all_texts = collections.Counter()
    for s, d in data.items():
        RNG.shuffle(d)
        for i, x in enumerate(d):
            x["id"] = base[s] + i
        for x in d:
            all_texts[x["text"]] += 1
    dup = [t for t, c in all_texts.items() if c > 1]
    assert not dup, f"Trùng văn bản: {dup[:3]}"
    for s, d in data.items():
        d = [{k: x[k] for k in ("id", "text", "rating", "label", "sub_type", "group_id", "is_handwritten")} for x in d]
        json.dump(d, open(f"moderation_{s}.json", "w", encoding="utf-8"), ensure_ascii=False, indent=2)
        c = collections.Counter(x["label"] for x in d)
        print(f"{s}: {len(d)} mẫu {dict(c)}  vi phạm={c['TOXIC']+c['MALICIOUS']}")
    g = {s: {x["group_id"] for x in d} for s, d in data.items()}
    assert not (g["train"] & g["dev"] or g["train"] & g["test"] or g["dev"] & g["test"]), "Trùng group giữa các tập"


if __name__ == "__main__":
    main()
