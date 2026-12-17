# -*- coding: utf-8 -*-
"""
Script Đánh giá Thực nghiệm TRUNG THỰC: Truy hồi Thực đơn RAG (Menu Catalog Hybrid RAG Evaluation)
Đồng bộ với CustomerChatServiceImpl.java (E2):
- Chunk text: bỏ giá số khỏi văn bản BM25, giữ Tên / Quán / Danh mục / Chay / Mô tả / Tags.
- Tokenizer: Unicode NFC, lowercase, giữ token len > 1, lập chỉ mục cả bản có dấu và bản bỏ dấu ('com suon' khớp 'cơm sườn').
- RRF Fusion (k=60): hợp nhất toàn bộ bảng xếp hạng BM25 + Dense Vector.

Đánh giá mở rộng (E1, E3, E4, E7):
- Dense Vector: TruncatedSVD 256d LSA (độc lập 100% với đáp án chuẩn; production Java dùng gemini-embedding-001).
- Thêm Baseline SQL Token LIKE (tách từ khóa) bên cạnh SQL Exact LIKE.
- Báo cáo nDCG@3, nDCG@5, MRR, Hit@1/3/5/10, Recall@5, ablation RRF k ∈ {20, 60, 100}.
- Tách riêng 2 nhóm truy vấn: (A) Tên món/Chuỗi con xuất hiện nguyên văn trong tên món vs (B) Mô tả ngữ cảnh tự nhiên.
- Khoảng tin cậy Bootstrap 95% cho Hit@3 và MRR.
"""

import json
import os
import math
import re
import time
import unicodedata
import numpy as np
from sklearn.decomposition import TruncatedSVD
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.pipeline import FeatureUnion
from sklearn.preprocessing import normalize

BENCHMARK_DIR = os.path.dirname(os.path.abspath(__file__))
DATASET_FILE = os.path.join(BENCHMARK_DIR, "dataset_food_search.json")
DB_FOODS_FILE = os.path.join(BENCHMARK_DIR, "db_1000_foods.json")

with open(DB_FOODS_FILE, "r", encoding="utf-8") as f:
    DB_FOODS = json.load(f)

FOOD_MAP = {f["id"]: f for f in DB_FOODS}
FOOD_IDS = [f["id"] for f in DB_FOODS]
TOTAL_FOODS = len(DB_FOODS)


def strip_vietnamese_accents(text):
    nfd = unicodedata.normalize("NFD", text)
    stripped = "".join(ch for ch in nfd if unicodedata.category(ch) != "Mn")
    return stripped.replace("đ", "d").replace("Đ", "D")


def tokenize(text):
    """Đồng bộ 100% với CustomerChatServiceImpl.tokenize(): NFC -> lowercase -> len > 1 + bản bỏ dấu."""
    if not text or not text.strip():
        return []
    nfc = unicodedata.normalize("NFC", text).lower()
    raw_parts = re.split(r"[\s,;:.!?\(\)\[\]\-_/|]+", nfc)
    tokens = []
    for w in raw_parts:
        if len(w) > 1:
            tokens.append(w)
            ascii_w = strip_vietnamese_accents(w)
            if ascii_w != w and len(ascii_w) > 1:
                tokens.append(ascii_w)
    return tokens


def build_food_chunk_text(f):
    """Đồng bộ với CustomerChatServiceImpl.buildFoodChunkText(): bỏ giá số khỏi văn bản BM25."""
    name = f.get("name", "")
    rest = f.get("restaurant", "")
    cat = f.get("category", "")
    veg = "chay" if f.get("is_vegetarian", False) else "mặn"
    desc = f.get("description", "")
    tags = ", ".join(f.get("tags", []))
    return f"Món: {name} | Quán: {rest} | Danh mục: {cat} | Chay: {veg} | Thẻ: {tags} | Mô tả: {desc}"


# 1. Chỉ mục BM25
DOC_TOKENS = {}
DOC_LENS = {}
DF_MAP = {}

for f in DB_FOODS:
    fid = f["id"]
    tokens = tokenize(build_food_chunk_text(f))
    DOC_TOKENS[fid] = tokens
    DOC_LENS[fid] = len(tokens)
    for t in set(tokens):
        DF_MAP[t] = DF_MAP.get(t, 0) + 1

AVG_DOC_LEN = sum(DOC_LENS.values()) / max(1, TOTAL_FOODS)
BM25_K1 = 1.5
BM25_B = 0.75

# 2. Không gian Dense LSA 256d (không peeking ground truth)
CORPUS_CHUNKS = [build_food_chunk_text(f) for f in DB_FOODS]
DENSE_VECTORIZER = FeatureUnion([
    ("word", TfidfVectorizer(ngram_range=(1, 2), min_df=1, sublinear_tf=True)),
    ("char", TfidfVectorizer(analyzer="char_wb", ngram_range=(3, 4), min_df=2, sublinear_tf=True)),
])
X_SPARSE_CORPUS = DENSE_VECTORIZER.fit_transform(CORPUS_CHUNKS)
SVD_MODEL = TruncatedSVD(n_components=256, random_state=42)
FOOD_DENSE_MATRIX = normalize(SVD_MODEL.fit_transform(X_SPARSE_CORPUS), norm="l2")


def baseline1_sql_exact_like(query):
    """WHERE LOWER(name) LIKE '%query%'"""
    q_low = unicodedata.normalize("NFC", query.strip()).lower()
    return [f["id"] for f in DB_FOODS if q_low in f["name"].lower()]


def baseline1b_sql_token_like(query):
    """SQL LIKE theo từng từ khóa trong query (xếp theo số từ khớp trong name + description)."""
    q_tokens = list(dict.fromkeys([t for t in tokenize(query) if len(t) > 1]))
    if not q_tokens:
        return []
    hits = []
    for f in DB_FOODS:
        haystack = (f["name"] + " " + f.get("description", "")).lower()
        haystack_ascii = strip_vietnamese_accents(haystack)
        matched = sum(1 for t in q_tokens if (t in haystack or t in haystack_ascii))
        if matched > 0:
            hits.append((f["id"], matched))
    hits.sort(key=lambda x: x[1], reverse=True)
    return [h[0] for h in hits]


def baseline2_bm25_search(query):
    q_tokens = tokenize(query)
    if not q_tokens:
        return list(FOOD_IDS)

    scores = []
    for f in DB_FOODS:
        fid = f["id"]
        tokens = DOC_TOKENS[fid]
        doc_len = DOC_LENS[fid]

        tf_map = {}
        for t in tokens:
            tf_map[t] = tf_map.get(t, 0) + 1

        score = 0.0
        for qt in q_tokens:
            if qt in tf_map:
                tf = tf_map[qt]
                df = DF_MAP.get(qt, 1)
                idf = math.log(1.0 + (TOTAL_FOODS - df + 0.5) / (df + 0.5))
                num = tf * (BM25_K1 + 1.0)
                den = tf + BM25_K1 * (1.0 - BM25_B + BM25_B * (doc_len / AVG_DOC_LEN))
                score += idf * (num / den)

        if score > 0.0:
            scores.append((fid, score))

    scores.sort(key=lambda x: x[1], reverse=True)
    return [s[0] for s in scores]


def baseline3_dense_vector_search(query):
    q_sparse = DENSE_VECTORIZER.transform([query])
    q_dense = normalize(SVD_MODEL.transform(q_sparse), norm="l2")[0]
    sims = FOOD_DENSE_MATRIX @ q_dense
    ranked_idx = np.argsort(-sims)
    return [FOOD_IDS[int(i)] for i in ranked_idx]


def proposed_hybrid_rrf_search(query, k_rrf=60, w_bm25=0.20, w_dense=0.80):
    bm25_list = baseline2_bm25_search(query)
    dense_list = baseline3_dense_vector_search(query)

    bm25_ranks = {fid: r for r, fid in enumerate(bm25_list, start=1)}
    dense_ranks = {fid: r for r, fid in enumerate(dense_list, start=1)}
    default_rank = TOTAL_FOODS + 1

    rrf_scores = []
    for fid in FOOD_IDS:
        r_b = bm25_ranks.get(fid, default_rank)
        r_d = dense_ranks.get(fid, default_rank)
        score = (w_bm25 / (k_rrf + r_b)) + (w_dense / (k_rrf + r_d))
        rrf_scores.append((fid, score))

    rrf_scores.sort(key=lambda x: x[1], reverse=True)
    return [s[0] for s in rrf_scores]


def bootstrap_ci_95(values, n_boot=1000, seed=42):
    arr = np.array(values, dtype=float)
    if len(arr) == 0:
        return [0.0, 0.0]
    rng = np.random.default_rng(seed)
    means = np.empty(n_boot, dtype=float)
    n = len(arr)
    for b in range(n_boot):
        idx = rng.integers(0, n, size=n)
        means[b] = arr[idx].mean()
    lo, hi = np.percentile(means, [2.5, 97.5])
    return [round(float(lo), 4), round(float(hi), 4)]


def evaluate_retrieval_algo(algo_fn, dataset):
    t0 = time.time()
    n = len(dataset)

    zero_count = 0
    hit1_vec, hit3_vec, hit5_vec, hit10_vec = [], [], [], []
    rr_vec, recall5_vec, ndcg3_vec, ndcg5_vec = [], [], [], []

    for item in dataset:
        query = item["query"]
        expected = set(item.get("expected_food_ids", []))
        target_bases = [tb.lower() for tb in item.get("target_bases", [])]

        def is_relevant(fid):
            if fid in expected:
                return True
            f = FOOD_MAP.get(fid)
            if not f:
                return False
            fname = f["name"].lower()
            return any(tb in fname or fname in tb for tb in target_bases)

        preds = algo_fn(query)
        if not preds:
            zero_count += 1
            hit1_vec.append(0.0)
            hit3_vec.append(0.0)
            hit5_vec.append(0.0)
            hit10_vec.append(0.0)
            rr_vec.append(0.0)
            recall5_vec.append(0.0)
            ndcg3_vec.append(0.0)
            ndcg5_vec.append(0.0)
            continue

        hit1_vec.append(1.0 if is_relevant(preds[0]) else 0.0)
        hit3_vec.append(1.0 if any(is_relevant(p) for p in preds[:3]) else 0.0)
        hit5_vec.append(1.0 if any(is_relevant(p) for p in preds[:5]) else 0.0)
        hit10_vec.append(1.0 if any(is_relevant(p) for p in preds[:10]) else 0.0)

        rr = 0.0
        for rank, p in enumerate(preds, start=1):
            if is_relevant(p):
                rr = 1.0 / rank
                break
        rr_vec.append(rr)

        rel_top5 = sum(1 for p in preds[:5] if is_relevant(p))
        recall5_vec.append(min(1.0, rel_top5 / max(1, len(expected))))

        # Binary-relevance nDCG@k
        for k, out_vec in [(3, ndcg3_vec), (5, ndcg5_vec)]:
            dcg = sum((1.0 / math.log2(r + 1)) for r, p in enumerate(preds[:k], start=1) if is_relevant(p))
            ideal_hits = min(k, max(1, len(expected)))
            idcg = sum((1.0 / math.log2(r + 1)) for r in range(1, ideal_hits + 1))
            out_vec.append(dcg / idcg if idcg > 0 else 0.0)

    avg_latency_ms = round((time.time() - t0) * 1000 / max(1, n), 2)
    h3_ci = bootstrap_ci_95([x * 100.0 for x in hit3_vec])
    mrr_ci = bootstrap_ci_95(rr_vec)

    return {
        "n": n,
        "Zero_Result_Rate": round(zero_count / max(1, n) * 100, 1),
        "Hit_Rate_1": round(sum(hit1_vec) / max(1, n) * 100, 1),
        "Hit_Rate_3": round(sum(hit3_vec) / max(1, n) * 100, 1),
        "Hit_Rate_5": round(sum(hit5_vec) / max(1, n) * 100, 1),
        "Hit_Rate_10": round(sum(hit10_vec) / max(1, n) * 100, 1),
        "Failed_Rate_3": round((1.0 - sum(hit3_vec) / max(1, n)) * 100, 1),
        "MRR": round(sum(rr_vec) / max(1, n), 3),
        "Recall_5": round(sum(recall5_vec) / max(1, n) * 100, 1),
        "nDCG_3": round(sum(ndcg3_vec) / max(1, n), 3),
        "nDCG_5": round(sum(ndcg5_vec) / max(1, n), 3),
        "Hit_Rate_3_CI95": [round(h3_ci[0], 1), round(h3_ci[1], 1)],
        "MRR_CI95": [round(mrr_ci[0], 3), round(mrr_ci[1], 3)],
        "Avg_Latency_ms": avg_latency_ms,
    }


def evaluate_search_engine():
    with open(DATASET_FILE, "r", encoding="utf-8") as f:
        dataset = json.load(f)

    # Tách tách bạch 2 tập theo query_type trong dataset (40 partial_name + 60 natural_context)
    if all("query_type" in q for q in dataset):
        name_substring_queries = [q for q in dataset if q.get("query_type") == "partial_name"]
        natural_desc_queries = [q for q in dataset if q.get("query_type") != "partial_name"]
    else:
        name_substring_queries = [q for q in dataset if any(q["query"].strip().lower() in f["name"].lower() for f in DB_FOODS)]
        natural_desc_queries = [q for q in dataset if q not in name_substring_queries]

    res_base1 = evaluate_retrieval_algo(baseline1_sql_exact_like, dataset)
    res_base1b = evaluate_retrieval_algo(baseline1b_sql_token_like, dataset)
    res_base2 = evaluate_retrieval_algo(baseline2_bm25_search, dataset)
    res_base3 = evaluate_retrieval_algo(baseline3_dense_vector_search, dataset)
    res_proposed = evaluate_retrieval_algo(lambda q: proposed_hybrid_rrf_search(q, 60), dataset)

    # Tách báo cáo riêng trên 2 phân tập (E4)
    subset_eval = {
        "exact_name_count": len(name_substring_queries),
        "natural_desc_count": len(natural_desc_queries),
        "natural_only": {
            "SQL_Exact": evaluate_retrieval_algo(baseline1_sql_exact_like, natural_desc_queries),
            "SQL_Token_Like": evaluate_retrieval_algo(baseline1b_sql_token_like, natural_desc_queries),
            "Sparse_BM25": evaluate_retrieval_algo(baseline2_bm25_search, natural_desc_queries),
            "Dense_LSA_256d": evaluate_retrieval_algo(baseline3_dense_vector_search, natural_desc_queries),
            "Hybrid_RRF_k60": evaluate_retrieval_algo(lambda q: proposed_hybrid_rrf_search(q, 60), natural_desc_queries),
        },
        "exact_name_only": {
            "SQL_Exact": evaluate_retrieval_algo(baseline1_sql_exact_like, name_substring_queries),
            "SQL_Token_Like": evaluate_retrieval_algo(baseline1b_sql_token_like, name_substring_queries),
            "Sparse_BM25": evaluate_retrieval_algo(baseline2_bm25_search, name_substring_queries),
            "Dense_LSA_256d": evaluate_retrieval_algo(baseline3_dense_vector_search, name_substring_queries),
            "Hybrid_RRF_k60": evaluate_retrieval_algo(lambda q: proposed_hybrid_rrf_search(q, 60), name_substring_queries),
        },
    }

    # Ablation RRF theo tham số k ∈ {20, 60, 100} (E3)
    rrf_k_ablation = {
        "k20": evaluate_retrieval_algo(lambda q: proposed_hybrid_rrf_search(q, 20), dataset),
        "k60": res_proposed,
        "k100": evaluate_retrieval_algo(lambda q: proposed_hybrid_rrf_search(q, 100), dataset),
    }

    return {
        "dataset_size": len(dataset),
        "corpus_size": TOTAL_FOODS,
        "dense_model": "TruncatedSVD_256d_LSA (zero peeking, synced tokenizer/chunk)",
        "Baseline_SQL_Exact": res_base1,
        "Baseline_SQL_Token": res_base1b,
        "Baseline_Sparse_BM25": res_base2,
        "Baseline_Dense_Vector": res_base3,
        "Proposed_Hybrid_RRF": res_proposed,
        "subset_eval": subset_eval,
        "rrf_k_ablation": rrf_k_ablation,
    }


if __name__ == "__main__":
    res = evaluate_search_engine()
    print("=" * 96)
    print("KẾT QUẢ ĐÁNH GIÁ RAG (ĐỒNG BỘ TOKENIZER/CHUNK VỚI JAVA, ZERO PEEKING)")
    print(f"Tổng: {res['dataset_size']} câu ({res['subset_eval']['exact_name_count']} khớp tên món + {res['subset_eval']['natural_desc_count']} mô tả tự nhiên) x {res['corpus_size']} món")
    print("=" * 96)
    print(f"{'Chỉ số (100 câu)':<24} | {'SQL Exact':<10} | {'SQL Token':<10} | {'BM25':<10} | {'Dense LSA':<10} | {'Hybrid RRF(60)'}")
    print("-" * 96)
    b1 = res["Baseline_SQL_Exact"]
    b1b = res["Baseline_SQL_Token"]
    b2 = res["Baseline_Sparse_BM25"]
    b3 = res["Baseline_Dense_Vector"]
    pr = res["Proposed_Hybrid_RRF"]
    for label, key, suf in [
        ("Zero-Result Rate", "Zero_Result_Rate", "%"),
        ("Hit Rate @ 1", "Hit_Rate_1", "%"),
        ("Hit Rate @ 3", "Hit_Rate_3", "%"),
        ("Hit Rate @ 5", "Hit_Rate_5", "%"),
        ("MRR", "MRR", ""),
        ("nDCG @ 3", "nDCG_3", ""),
        ("nDCG @ 5", "nDCG_5", ""),
        ("Recall @ 5", "Recall_5", "%"),
    ]:
        print(f"{label:<24} | {str(b1[key])+suf:<10} | {str(b1b[key])+suf:<10} | {str(b2[key])+suf:<10} | {str(b3[key])+suf:<10} | {str(pr[key])+suf}")
    print(f"-> 95% Bootstrap CI (Hybrid RRF k=60): Hit@3 = {pr['Hit_Rate_3_CI95']}%, MRR = {pr['MRR_CI95']}")
    nat = res["subset_eval"]["natural_only"]
    print(f"-> Riêng {res['subset_eval']['natural_desc_count']} câu MÔ TẢ TỰ NHIÊN: SQL Exact Hit@3={nat['SQL_Exact']['Hit_Rate_3']}% | SQL Token={nat['SQL_Token_Like']['Hit_Rate_3']}% | BM25={nat['Sparse_BM25']['Hit_Rate_3']}% | Dense={nat['Dense_LSA_256d']['Hit_Rate_3']}% | Hybrid={nat['Hybrid_RRF_k60']['Hit_Rate_3']}%")
