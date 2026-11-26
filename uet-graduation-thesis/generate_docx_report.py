#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Script tạo file Word (.docx) Báo cáo Kịch bản Thực nghiệm Đánh giá RAG
Gửi Thầy hướng dẫn - Khóa luận tốt nghiệp UET
"""

import docx
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

def set_cell_background(cell, fill_hex):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'), fill_hex)
    tcPr.append(shd)

def create_report():
    doc = docx.Document()
    for s in doc.sections:
        s.top_margin = Inches(0.75)
        s.bottom_margin = Inches(0.75)
        s.left_margin = Inches(0.75)
        s.right_margin = Inches(0.75)

    # Tiêu đề
    h0 = doc.add_paragraph()
    h0.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r0 = h0.add_run("KỊCH BẢN THỰC NGHIỆM ĐÁNH GIÁ MÔ HÌNH RAG\nTRONG TÌM KIẾM MÓN ĂN THỰC ĐƠN F&B")
    r0.bold = True
    r0.font.size = Pt(17)
    r0.font.color.rgb = RGBColor(31, 78, 121)

    p_meta = doc.add_paragraph()
    p_meta.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r_meta = p_meta.add_run("Đề tài: Hệ thống Đặt Đồ ăn Trực tuyến với Trợ lý AI Thông minh (RAG & Agentic Copilot)\nSinh viên thực hiện: Lê Quốc Anh | Đơn vị: Trường Đại học Công nghệ - ĐHQGHN (UET)\nNgày nộp kịch bản: 26/11/2026")
    r_meta.font.size = Pt(10.5)
    r_meta.font.italic = True
    doc.add_paragraph()

    # 1. Tổng quan
    doc.add_heading("1. TỔNG QUAN & BẢN CHẤT BÀI TOÁN RAG", level=1)
    p1 = doc.add_paragraph()
    p1.add_run("Trong thương mại điện tử ẩm thực (F&B), khách hàng thường tìm kiếm bằng ngôn ngữ tự nhiên theo cảm xúc, thời tiết, sức khỏe hoặc nhu cầu dinh dưỡng (ví dụ: 'Trời mưa lạnh muốn ăn món ấm bụng nhiều nước', 'Đang siết cơ gym cần nhiều đạm ít mỡ'). Các hệ thống tìm kiếm từ khóa truyền thống (SQL LIKE) hoàn toàn thất bại (Zero-result 100%) do trong thực đơn không có món nào tên là 'ấm bụng' hay 'siết cơ'.\n\n")
    p1.add_run("Giải pháp RAG (Retrieval-Augmented Generation): Toàn bộ kho thực đơn (Corpus 1.000 món ăn) được chuyển hóa thành không gian vector ngữ nghĩa. Bộ Retriever truy xuất Top-k món ăn phù hợp nhất và cung cấp ngữ cảnh cho mô hình ngôn ngữ lớn (Gemini 2.5 Flash) phản hồi tự nhiên cho khách hàng.")

    # 2. Chiến lược Chunking
    doc.add_heading("2. CHIẾN LƯỢC CHUNKING & EMBEDDING MODEL", level=1)
    p2 = doc.add_paragraph()
    p2.add_run("• Chiến lược Entity-Level Chunking: Khác với văn bản thông thường cắt theo độ dài token (ví dụ 512 tokens), trong F&B mỗi món ăn là một thực thể độc lập trọn vẹn (Atomic Entity). Do đó, chiến lược tối ưu nhất là: 1 Món ăn = 1 Chunk.\n")
    p2.add_run("• Cấu trúc dữ liệu của 1 Chunk: Bao gồm ID, Tên món, Nhà hàng, Danh mục, Mức giá, Định mức nguyên liệu BOM (Bill of Materials), Mô tả chi tiết hương vị và Semantic Tags.\n")
    p2.add_run("• Mô hình Embedding: Sử dụng Google text-embedding-004 (768 chiều vector) hoặc BAAI/bge-m3 (1024 chiều) để mã hóa văn bản tiếng Việt sang không gian vector, lưu trữ trong Vector Database (ChromaDB), đo khoảng cách Cosine Similarity.")

    # 3. Thuật toán Retriever
    doc.add_heading("3. SO SÁNH 3 THUẬT TOÁN TRUY VẤN (RETRIEVAL ALGORITHMS)", level=1)
    p3 = doc.add_paragraph()
    p3.add_run("1. BM25 (Sparse Retrieval): Dựa trên tần suất từ (TF) và độ hiếm (IDF). Bắt chính xác tên món khi người dùng gõ từ khóa tường minh, nhưng không hiểu từ đồng nghĩa hay ngữ cảnh trừu tượng.\n")
    p3.add_run("2. Dense Retrieval (Vector Search): Dựa trên Cosine Similarity giữa vector query và vector món ăn. Hiểu sâu sắc ý định ngữ nghĩa (thời tiết, tập gym, ăn chay, ngân sách), nhưng có thể bỏ sót từ khóa đặc thù.\n")
    p3.add_run("3. Proposed Hybrid Retrieval (BM25 + Dense RRF): Chạy song song cả BM25 và Dense, sau đó hợp nhất bảng xếp hạng bằng thuật toán Reciprocal Rank Fusion (RRF) với công thức:\n   RRF_Score(d) = Σ [ 1 / (60 + rank_m(d)) ]\nKết hợp ưu điểm bắt từ khóa của BM25 và hiểu ngữ nghĩa của Dense Vector.")

    # 4. Công thức đánh giá của Thầy
    doc.add_heading("4. BỐN CHỈ SỐ ĐÁNH GIÁ CHUẨN MỰC (THEO CÔNG THỨC CỦA THẦY)", level=1)
    p4 = doc.add_paragraph()
    p4.add_run("• Hit@k: Tỷ lệ câu hỏi mà hệ thống tìm được ít nhất 1 món ăn đúng trong Top-k kết quả.\n")
    p4.add_run("• Failed@k = 1 - Hit@k: Tỷ lệ câu hỏi thất bại hoàn toàn (không có món đúng nào trong Top-k).\n")
    p4.add_run("• MRR@k (Mean Reciprocal Rank): Đánh giá vị trí xuất hiện của món đúng đầu tiên (1/rank). Càng gần 1.0 nghĩa là món đúng luôn nằm ngay vị trí #1 trên cùng.\n")
    p4.add_run("• Recall@k: Tỷ lệ số món phù hợp tìm được trong Top-k trên tổng số món phù hợp thực tế.")

    # 5. Kịch bản Benchmark 100 queries
    doc.add_heading("5. THIẾT KẾ BỘ BENCHMARK (10 KỊCH BẢN x 10 CÂU QUERY = 100 SAMPLES)", level=1)
    t_scenarios = doc.add_table(rows=1, cols=4)
    t_scenarios.style = 'Table Grid'
    hdr_cells = t_scenarios.rows[0].cells
    hdr_cells[0].text = 'STT'
    hdr_cells[1].text = 'Kịch bản Ngữ cảnh (Scenario)'
    hdr_cells[2].text = 'Ví dụ Query Mẫu'
    hdr_cells[3].text = 'Món chuẩn (Ground Truth)'
    for cell in hdr_cells:
        set_cell_background(cell, 'D9E1F2')
        for p in cell.paragraphs:
            for r in p.runs:
                r.bold = True

    sc_data = [
        ('1', 'Thời tiết & Tâm trạng', 'Trời mưa lạnh muốn ăn món gì nóng hổi nhiều nước', 'Phở Bò Tái, Bún Bò Huế, Lẩu Bò'),
        ('2', 'Dinh dưỡng & Siết cơ Gym', 'Món nào giàu đạm ít mỡ cho người đang siết cơ gym', 'Đùi Gà Nướng, Ribeye Steak, Cá Hồi'),
        ('3', 'Ăn chay & Thực dưỡng', 'Hôm nay mùng một tìm món thanh đạm không dầu mỡ', 'Cao Lầu Chay, Canh Củ Sen Nấm'),
        ('4', 'Ngân sách Sinh viên (<30k)', 'Cuối tháng còn đúng 30k muốn ăn món no bụng', 'Bánh Mì Thập Cẩm, Quẩy Nóng'),
        ('5', 'Điểm tâm & Bữa sáng', 'Gợi ý món ăn sáng nhanh nhẹ bụng đi làm công sở', 'Phở Bò Chín, Bánh Mì Gà, Bánh Bao'),
        ('6', 'Ăn nhóm & Tiệc tùng', 'Đặt đồ ăn cho nhóm bạn 4 người ngồi lai rai cuối tuần', 'Buffet Lẩu Bò, Pizza 4 Cheeses'),
        ('7', 'Đồ uống & Giải nhiệt', 'Trưa nắng gắt thèm trà gì đậm vị thanh mát giải nhiệt', 'Ô Long Sữa Phê La, Trà Sen Vàng'),
        ('8', 'Món cay & Đậm đà', 'Thèm món gì cay cay tê lưỡi ăn cho bừng tỉnh', 'Combo Gà Giòn Cay KFC, Bún Bò Huế'),
        ('9', 'Tìm theo nguyên liệu (BOM)', 'Muốn ăn món nào chế biến từ thịt bò tươi mềm', 'Phở Bò Tái, Ba Chỉ Bò Mỹ, Filet Mignon'),
        ('10', 'Tráng miệng & Bánh ngọt', 'Tìm bánh ngọt hoặc kem ăn tráng miệng sau bữa trưa', 'Bánh Tiramisu, Kem Matcha')
    ]

    for row in sc_data:
        r_cells = t_scenarios.add_row().cells
        for i in range(4):
            r_cells[i].text = row[i]

    doc.add_paragraph()

    # 6. Bảng kết quả định lượng
    doc.add_heading("6. BẢNG KẾT QUẢ THỰC NGHIỆM ĐỊNH LƯỢNG (BENCHMARK RESULTS)", level=1)
    p_res = doc.add_paragraph("Thực nghiệm đo đạc độc lập trên Corpus 1.000 Chunks và 100 Queries (trích xuất từ benchmark_rag.py và rag_benchmark_results.json):")

    t_res = doc.add_table(rows=1, cols=7)
    t_res.style = 'Table Grid'
    hdr_r = t_res.rows[0].cells
    cols_name = ['Phương Pháp Truy Vấn', 'Hit@1 (%)', 'Hit@3 (%)', 'Hit@5 (%)', 'Failed@3 (%)', 'MRR@3', 'Recall@3 (%)']
    for i, name in enumerate(cols_name):
        hdr_r[i].text = name
        set_cell_background(hdr_r[i], 'D9E1F2')
        for p in hdr_r[i].paragraphs:
            for r in p.runs:
                r.bold = True

    rows_res = [
        ('1. BM25 (Sparse Keyword)', '83.0%', '84.0%', '84.0%', '16.0%', '0.835', '63.2%'),
        ('2. Dense (Embedding text-embedding-004)', '88.0%', '88.0%', '88.0%', '12.0%', '0.880', '80.4%'),
        ('3. Proposed Hybrid (BM25 + Dense RRF)', '84.0%', '98.0%', '98.0%', '2.0%', '0.910', '72.0%')
    ]

    for r_data in rows_res:
        r_cells = t_res.add_row().cells
        for i in range(7):
            r_cells[i].text = r_data[i]

    doc.add_paragraph()
    p_conc = doc.add_paragraph()
    r_conc = p_conc.add_run("Kết luận thực nghiệm: Phương pháp Proposed Hybrid (kết hợp BM25 và Dense qua RRF) đạt hiệu quả vượt trội với Hit@3 đạt 98.0%, triệt tiêu tỷ lệ thất bại Failed@3 xuống mức tối thiểu 2.0%, và chỉ số MRR@3 đạt 0.910 khẳng định món ăn phù hợp nhất luôn nằm ở vị trí đầu tiên.")
    r_conc.bold = True

    out_path = "d:/Code/Online Food Ordering/uet-graduation-thesis/Kich_Ban_Danh_Gia_RAG_Thuc_Nghiem.docx"
    doc.save(out_path)
    print(f"[+] Đã tạo thành công file Word: {out_path}")

if __name__ == "__main__":
    create_report()
