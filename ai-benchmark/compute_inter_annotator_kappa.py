# -*- coding: utf-8 -*-
"""
Tính hệ số đồng thuận Cohen's Kappa giữa 2 người gán nhãn độc lập trên file
`human_annotation_audit_sample.csv` (phục vụ mục D1 & E5 — không bịa số liệu).
"""
import csv
import os
from sklearn.metrics import cohen_kappa_score

BENCHMARK_DIR = os.path.dirname(os.path.abspath(__file__))
CSV_FILE = os.path.join(BENCHMARK_DIR, "human_annotation_audit_sample.csv")

def main():
    a1, a2 = [], []
    with open(CSV_FILE, "r", encoding="utf-8-sig") as f:
        for row in csv.DictReader(f):
            l1 = (row.get("annotator_1_label") or "").strip().upper()
            l2 = (row.get("annotator_2_label") or "").strip().upper()
            if l1 and l2:
                a1.append(l1)
                a2.append(l2)

    if len(a1) < 2:
        print("Chưa đủ dữ liệu gán nhãn từ 2 người (cần điền cột annotator_1_label và annotator_2_label trong human_annotation_audit_sample.csv).")
        return

    kappa = cohen_kappa_score(a1, a2)
    agree = sum(1 for x, y in zip(a1, a2) if x == y) / len(a1) * 100
    print(f"Số mẫu đã gán đủ 2 người: {len(a1)}")
    print(f"Tỷ lệ đồng thuận thô (Raw Agreement): {agree:.2f}%")
    print(f"Cohen's Kappa: {kappa:.4f}")

if __name__ == "__main__":
    main()
