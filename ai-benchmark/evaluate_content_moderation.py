# -*- coding: utf-8 -*-
"""
Script Tổng hợp & Đánh giá Thực nghiệm Kiểm duyệt Bình luận (Content Moderation):
1. Đọc đúng bộ chia tách theo group (zero leakage):
   - moderation_train.json (311 mẫu)
   - moderation_dev.json   (198 mẫu)
   - moderation_test.json  (250 mẫu, giữ riêng để báo cáo)
2. Huấn luyện các Baseline Python trên TRAIN và đánh giá trên TEST:
   - Baseline 1: Rating <= 2.0 Heuristic
   - Baseline 2: Keyword Blacklist Regex
   - Baseline 3: TF-IDF (Word 1-2 + Char 3-5) + LogisticRegression (4 nhãn, train trên TRAIN, eval trên TEST)
3. Nạp kết quả đo TRỰC TIẾP trên code Java thật (java_moderation_eval_results.json từ ModerationBenchmarkRunner.java):
   - Ablation A: Java Tier 1 Only (Prototype + Char 3-gram + Fallback)
   - Ablation B: Java Gemini Only (Gửi 100% tập test trực tiếp lên Gemini)
   - Ablation C: Java Two-Stage Cascade (Tầng 1 Java ngưỡng tuned trên DEV -> Tầng 2 Gemini Batch Judge)
"""

import json
import os
import re
from collections import Counter
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.pipeline import FeatureUnion

BENCHMARK_DIR = os.path.dirname(os.path.abspath(__file__))
TRAIN_FILE = os.path.join(BENCHMARK_DIR, "moderation_train.json")
DEV_FILE = os.path.join(BENCHMARK_DIR, "moderation_dev.json")
TEST_FILE = os.path.join(BENCHMARK_DIR, "moderation_test.json")
JAVA_RES_FILE = os.path.join(BENCHMARK_DIR, "java_moderation_eval_results.json")

FOUR_CLASSES = ["CLEAN", "CONSTRUCTIVE", "TOXIC", "MALICIOUS"]
VIOLATION_LABELS = {"TOXIC", "MALICIOUS"}

TRADITIONAL_BLACKLIST = [
    "địt", "đụ", "lồn", "cặc", "chó", "súc vật", "khốn nạn", "mất dạy",
    "lừa đảo", "bẩn", "thối", "kinh tởm", "cút", "chết", "ngu"
]


def compute_metrics_4class(rows, preds):
    per_class = {}
    f1_sum = 0.0
    for cls in FOUR_CLASSES:
        tp = sum(1 for r, p in zip(rows, preds) if r["label"] == cls and p == cls)
        fp = sum(1 for r, p in zip(rows, preds) if r["label"] != cls and p == cls)
        fn = sum(1 for r, p in zip(rows, preds) if r["label"] == cls and p != cls)
        sup = sum(1 for r in rows if r["label"] == cls)
        prec = tp / (tp + fp) if (tp + fp) > 0 else 0.0
        rec = tp / (tp + fn) if (tp + fn) > 0 else 0.0
        f1 = 2 * prec * rec / (prec + rec) if (prec + rec) > 0 else 0.0
        f1_sum += f1
        per_class[cls] = {
            "precision": round(prec, 4),
            "recall": round(rec, 4),
            "f1": round(f1, 4),
            "support": sup,
        }

    tp_b = sum(1 for r, p in zip(rows, preds) if r["label"] in VIOLATION_LABELS and p in VIOLATION_LABELS)
    fp_b = sum(1 for r, p in zip(rows, preds) if r["label"] not in VIOLATION_LABELS and p in VIOLATION_LABELS)
    tn_b = sum(1 for r, p in zip(rows, preds) if r["label"] not in VIOLATION_LABELS and p not in VIOLATION_LABELS)
    fn_b = sum(1 for r, p in zip(rows, preds) if r["label"] in VIOLATION_LABELS and p not in VIOLATION_LABELS)
    p_b = tp_b / (tp_b + fp_b) if (tp_b + fp_b) > 0 else 0.0
    r_b = tp_b / (tp_b + fn_b) if (tp_b + fn_b) > 0 else 0.0
    f1_b = 2 * p_b * r_b / (p_b + r_b) if (p_b + r_b) > 0 else 0.0

    hygiene_rows = [(r, p) for r, p in zip(rows, preds) if r.get("sub_type") == "HYGIENE_INCIDENT_HANDWRITTEN"]
    hyg_false_vio = sum(1 for _, p in hygiene_rows if p in VIOLATION_LABELS)
    hyg_cons = sum(1 for _, p in hygiene_rows if p == "CONSTRUCTIVE")

    return {
        "macro_f1_4class": round(f1_sum / len(FOUR_CLASSES), 4),
        "violation_binary": {
            "TP": tp_b, "FP": fp_b, "TN": tn_b, "FN": fn_b,
            "precision": round(p_b, 4),
            "recall": round(r_b, 4),
            "f1": round(f1_b, 4),
        },
        "per_class": per_class,
        "handwritten_hygiene_check": {
            "total": len(hygiene_rows),
            "falsely_flagged_as_violation": hyg_false_vio,
            "classified_constructive": hyg_cons,
        },
    }


def run_evaluation():
    with open(TRAIN_FILE, "r", encoding="utf-8") as f:
        train_rows = json.load(f)
    with open(DEV_FILE, "r", encoding="utf-8") as f:
        dev_rows = json.load(f)
    with open(TEST_FILE, "r", encoding="utf-8") as f:
        test_rows = json.load(f)

    # 1. Baseline 1: Rating <= 2.0 (Binary flag as TOXIC vs CLEAN)
    pred_rating = ["TOXIC" if r.get("rating", 5.0) <= 2.0 else "CLEAN" for r in test_rows]
    m_rating = compute_metrics_4class(test_rows, pred_rating)

    # 2. Baseline 2: Keyword Blacklist Regex
    def blacklist_predict(txt):
        low = txt.lower()
        for w in TRADITIONAL_BLACKLIST:
            if re.search(r"(?:^|\s)" + re.escape(w) + r"(?=$|[\s,;:.!?])", low):
                return "TOXIC"
        return "CLEAN"

    pred_blacklist = [blacklist_predict(r["text"]) for r in test_rows]
    m_blacklist = compute_metrics_4class(test_rows, pred_blacklist)

    # 3. Baseline 3 (Python ML): TF-IDF (Word 1-2 + Char 3-5) + LogisticRegression (train trên TRAIN, test trên TEST)
    vec = FeatureUnion([
        ("word", TfidfVectorizer(ngram_range=(1, 2), min_df=2, sublinear_tf=True)),
        ("char", TfidfVectorizer(analyzer="char_wb", ngram_range=(3, 5), min_df=3, sublinear_tf=True)),
    ])
    X_train = vec.fit_transform([r["text"] for r in train_rows])
    y_train = [r["label"] for r in train_rows]
    X_test = vec.transform([r["text"] for r in test_rows])

    clf = LogisticRegression(C=4.0, class_weight="balanced", max_iter=1000, random_state=42)
    clf.fit(X_train, y_train)
    pred_tfidf_lr = clf.predict(X_test).tolist()
    m_tfidf_lr = compute_metrics_4class(test_rows, pred_tfidf_lr)

    # 4. Đọc kết quả đo TRỰC TIẾP trên code Java thật
    java_res = {}
    if os.path.exists(JAVA_RES_FILE):
        with open(JAVA_RES_FILE, "r", encoding="utf-8") as f:
            java_res = json.load(f)

    splits = {
        "train": {"total": len(train_rows), "counts": dict(Counter(r["label"] for r in train_rows))},
        "dev": {"total": len(dev_rows), "counts": dict(Counter(r["label"] for r in dev_rows))},
        "test": {"total": len(test_rows), "counts": dict(Counter(r["label"] for r in test_rows))},
    }

    return {
        "splits": splits,
        "python_baselines_on_test": {
            "rating_le_2": m_rating,
            "keyword_blacklist": m_blacklist,
            "tfidf_logreg": m_tfidf_lr,
        },
        "java_real_evaluation": java_res,
    }


if __name__ == "__main__":
    res = run_evaluation()
    splits = res["splits"]
    pb = res["python_baselines_on_test"]
    jr = res["java_real_evaluation"]
    abl = jr.get("ablations_on_heldout_test", {})

    print("=" * 95)
    print("ĐÁNH GIÁ THỰC NGHIỆM KIỂM DUYỆT BÌNH LUẬN (CHIA TẬP THEO GROUP - ZERO LEAKAGE)")
    print("=" * 95)
    for k in ["train", "dev", "test"]:
        print(f"- Tập {k.upper():<5}: {splits[k]['total']:>3} mẫu | Phân bố nhãn: {splits[k]['counts']}")
    print(f"- Ngưỡng Tầng 1 Java chọn từ DEV (mục tiêu Recall >= 0.95): {jr.get('selected_tier1_threshold_from_dev')}")
    print("=" * 95)

    rows_summary = [
        ("Baseline 1: Rating <= 2 (Py)", pb["rating_le_2"], "-", "-"),
        ("Baseline 2: Blacklist (Py)", pb["keyword_blacklist"], "-", "-"),
        ("Baseline 3: TF-IDF + LR (Py)", pb["tfidf_logreg"], "-", "-"),
    ]
    if "java_tier1_only" in abl:
        jt1 = abl["java_tier1_only"]
        rows_summary.append(("Ablation A: Java Tier 1 Only", jt1, f"{jt1['stage1_violation_recall']*100:.1f}%", f"{jt1['escalation_rate_percent']:.1f}%"))
    if "java_gemini_only" in abl and abl["java_gemini_only"].get("executed"):
        jgo = abl["java_gemini_only"]
        rows_summary.append(("Ablation B: Java Gemini Only", jgo, "100.0%", f"{jgo['escalation_rate_percent']:.1f}%"))
    if "java_two_stage_cascade" in abl:
        jca = abl["java_two_stage_cascade"]
        mode_tag = "Fallback" if jca.get("used_fallback") else "Live Gemini"
        rows_summary.append((f"Proposed: Java Cascade ({mode_tag})", jca, f"{jca['stage1_violation_recall']*100:.1f}%", f"{jca['escalation_rate_percent']:.1f}%"))

    print(f"{'Phương pháp (trên TEST 250 mẫu)':<36} | {'T1 Recall':<9} | {'% Leo T2':<8} | {'Vio P':<7} | {'Vio R':<7} | {'Vio F1':<7} | {'MacroF1':<7} | {'Oan VS'}")
    print("-" * 95)
    for name, m, t1r, esc in rows_summary:
        vb = m["violation_binary"]
        hyg = m["handwritten_hygiene_check"]
        print(f"{name:<36} | {t1r:<9} | {esc:<8} | {vb['precision']*100:>5.1f}% | {vb['recall']*100:>5.1f}% | {vb['f1']*100:>5.1f}% | {m['macro_f1_4class']*100:>5.1f}% | {hyg['falsely_flagged_as_violation']}/{hyg['total']}")

    if "java_two_stage_cascade" in abl:
        print("\nChi tiết P / R / F1 từng lớp của Java Two-Stage Cascade trên TEST:")
        for cls in FOUR_CLASSES:
            cm = abl["java_two_stage_cascade"]["per_class"][cls]
            print(f"- {cls:<13} (n={cm['support']:>3}): P={cm['precision']*100:>6.2f}% | R={cm['recall']*100:>6.2f}% | F1={cm['f1']*100:>6.2f}%")
