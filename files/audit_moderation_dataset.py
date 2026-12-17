# -*- coding: utf-8 -*-
"""
Kiểm toán bộ dữ liệu kiểm duyệt: đo mức tập trung theo khung câu (template), lối tắt (shortcut),
rò rỉ gần-trùng giữa các tập và kích thước mẫu hiệu dụng.

Cách chạy (từ thư mục chứa các file json):
    python audit_moderation_dataset.py --dir . --foods db_1000_foods.json \
        --sets train=moderation_train.json dev=moderation_dev.json test=moderation_test.json \
               hard=moderation_test_hard.json --out audit_report.json
"""
import argparse, collections, json, os, re, statistics as st
import numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import roc_auc_score

VIOLATION = {"TOXIC", "MALICIOUS"}


def load_foods(path):
    if not path or not os.path.exists(path):
        return []
    foods = json.load(open(path, encoding="utf-8"))
    names = sorted({f["name"] for f in foods if f.get("name")}, key=len, reverse=True)
    return names


def make_masker(food_names):
    pats = [re.compile(re.escape(n), re.I) for n in food_names]
    prefix = re.compile(r"đặc biệt\s*-\s*", re.I)

    def mask(text):
        t = text
        for p in pats:
            t = p.sub(" <FOOD> ", t)
        t = prefix.sub("", t)
        t = re.sub(r"\d+\s*k\b", "<PRICE>", t, flags=re.I)
        t = re.sub(r"\d+", "<NUM>", t)
        t = re.sub(r"[^\w<>\s]", " ", t.lower())
        return re.sub(r"\s+", " ", t).strip()
    return mask


def frames_by_group(data, mask):
    out = collections.defaultdict(set)
    for x in data:
        if not x.get("is_handwritten"):
            out[x["group_id"]].add(mask(x["text"]))
    return out


def safe_auc(y, s):
    return round(float(roc_auc_score(y, s)), 3) if len(set(y)) == 2 else None


def audit(sets, foods_path):
    mask = make_masker(load_foods(foods_path))
    report = {"sets": {}, "leakage": {}}
    allx = [x for d in sets.values() for x in d]
    vec = TfidfVectorizer(analyzer="char_wb", ngram_range=(3, 5)).fit([x["text"] for x in allx])

    for name, d in sets.items():
        n = len(d)
        hw = [x for x in d if x.get("is_handwritten")]
        templ = [x for x in d if not x.get("is_handwritten")]
        fr = frames_by_group(d, mask)
        n_frames = sum(len(v) for v in fr.values())
        y = [1 if x["label"] in VIOLATION else 0 for x in d]
        ent = {
            "n": n,
            "labels": dict(collections.Counter(x["label"] for x in d)),
            "violations": int(sum(y)),
            "handwritten": len(hw),
            "templated": len(templ),
            "templated_share": round(len(templ) / n, 3),
            "groups": len({x["group_id"] for x in d}),
            "distinct_frames_templated": n_frames,
            # mẫu hiệu dụng: mỗi khung câu tính 1, mỗi mẫu viết tay tính 1
            "effective_sample_size": n_frames + len(hw),
            # số "họ câu" độc lập: mỗi mẫu viết tay là 1 group, mỗi lõi nội dung ghép là 1 group
            "independent_groups": len({x["group_id"] for x in d}),
            "median_len_by_label": {l: st.median(len(x["text"]) for x in d if x["label"] == l)
                                    for l in sorted({x["label"] for x in d})},
            "rating_range_by_label": {l: [min(x["rating"] for x in d if x["label"] == l),
                                          max(x["rating"] for x in d if x["label"] == l)]
                                      for l in sorted({x["label"] for x in d})},
            "shortcut_auc_violation": {
                "is_handwritten": safe_auc(y, [int(bool(x.get("is_handwritten"))) for x in d]),
                "text_length_short": safe_auc(y, [-len(x["text"]) for x in d]),
                "rating_low": safe_auc(y, [-x["rating"] for x in d]),
            },
        }
        report["sets"][name] = ent

    # rò rỉ: gần-trùng giữa mỗi tập đánh giá với train+dev
    ref_names = [n for n in ("train", "dev") if n in sets]
    ref = [x for n in ref_names for x in sets[n]]
    if ref:
        B = vec.transform([x["text"] for x in ref])
        ref_frames = set()
        for n in ref_names:
            for v in frames_by_group(sets[n], mask).values():
                ref_frames |= v
        for name, d in sets.items():
            if name in ref_names:
                continue
            A = vec.transform([x["text"] for x in d])
            mx = (A @ B.T).toarray().max(1)
            own_frames = set()
            for v in frames_by_group(d, mask).values():
                own_frames |= v
            report["leakage"][name] = {
                "max_cosine_mean": round(float(mx.mean()), 3),
                "max_cosine_max": round(float(mx.max()), 3),
                "n_ge_0.8": int((mx >= 0.8).sum()),
                "n_ge_0.6": int((mx >= 0.6).sum()),
                "frames_shared_with_train_dev": len(own_frames & ref_frames),
                "exact_duplicates": len({x["text"] for x in d} & {x["text"] for x in ref}),
            }
    return report


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dir", default=".")
    ap.add_argument("--foods", default=None, help="db_1000_foods.json (để che tên món khi tính khung câu)")
    ap.add_argument("--sets", nargs="+", required=True, help="tên=file.json ...")
    ap.add_argument("--out", default="audit_report.json")
    a = ap.parse_args()
    sets = {}
    for item in a.sets:
        k, v = item.split("=", 1)
        sets[k] = json.load(open(os.path.join(a.dir, v), encoding="utf-8"))
    foods = os.path.join(a.dir, a.foods) if a.foods else None
    rep = audit(sets, foods)
    json.dump(rep, open(a.out, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    for name, e in rep["sets"].items():
        print(f"\n[{name}] n={e['n']} violations={e['violations']} templated={e['templated']} "
              f"({e['templated_share']*100:.1f}%) frames={e['distinct_frames_templated']} "
              f"=> mẫu hiệu dụng (theo khung câu) ≈ {e['effective_sample_size']}, số họ câu độc lập = {e['independent_groups']}")
        print("   AUC lối tắt (dự đoán vi phạm):", e["shortcut_auc_violation"])
        print("   rating theo nhãn:", e["rating_range_by_label"])
    print("\nRò rỉ so với train+dev:")
    for name, e in rep["leakage"].items():
        print(f"   [{name}]", e)
    print("\nĐã ghi", a.out)


if __name__ == "__main__":
    main()
