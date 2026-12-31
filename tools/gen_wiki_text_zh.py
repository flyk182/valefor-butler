# -*- coding: utf-8 -*-
"""把 PC 端中文 Wiki 数据压缩成安卓离线中文覆盖表（wiki_zh_text.js）。

数据源：G:\\华利弗的小黑屋\\app\\wiki_data\\
输出：app\\src\\main\\assets\\wiki_zh_text.js

只保留角色详情需要的字段：简介、普通攻击、主动/神绊技能、被动。
技能文本中的 {{se:xxx}} 会按 status_effects.json 替换成中文状态名。
"""
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = sys.argv[1] if len(sys.argv) > 1 else r"G:\华利弗的小黑屋\app\wiki_data"
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "wiki_zh_text.js")
UPDATE_OUT = os.path.join(ROOT, "update", "wiki_zh_text.js")


def load(name):
    with open(os.path.join(SRC, name), encoding="utf-8") as f:
        return json.load(f)


def clean_text(s, se_map):
    s = str(s or "").strip()
    if not s:
        return ""
    s = re.sub(r"\{\{se:([^}]+)\}\}", lambda m: se_map.get(m.group(1), m.group(1)), s)
    s = s.replace("<upgrade>", "")
    s = re.sub(r"[ \t]+\n", "\n", s)
    s = re.sub(r"\n{3,}", "\n\n", s)
    return s.strip()


def clean_bio(s, se_map):
    s = clean_text(s, se_map)
    # 去掉末尾的“角色设计：xxx”署名，只保留角色简介正文
    s = re.sub(r"\n+\s*角色设计[：:][^\n]*\s*$", "", s).strip()
    return s


def latest_text(rows, field):
    """同一技能/被动有多条强化版本时，取最后一条非空中文。"""
    val = ""
    for r in rows or []:
        if not isinstance(r, dict):
            continue
        t = str(r.get(field) or "").strip()
        if t:
            val = t
    return val


def main():
    se_map = load("status_effects.json")
    items = load("soulmates.json")["items"]
    chars = {}
    for it in items:
        gid = str(it.get("gameId") or "").strip()
        if not gid:
            continue
        entry = {}
        bio = clean_bio(it.get("descriptionZh") or "", se_map)
        if bio:
            entry["d"] = bio

        na = it.get("normalAttack") or {}
        na_levels = na.get("levels") or []
        na_zh = ""
        for lv in na_levels:
            t = clean_text(lv.get("effectZh") or "", se_map)
            if t:
                na_zh = t
        if not na_zh:
            na_zh = clean_text(na.get("effectZh") or "", se_map)
        if na_zh:
            entry["n"] = na_zh

        # 主动技能/神绊技能：按中文名或日文名索引，取最高等级版本
        smap = {}
        for src_list in (it.get("skills") or [], it.get("superDivineBondSkills") or []):
            for sk in src_list:
                if not isinstance(sk, dict):
                    continue
                zh = clean_text(sk.get("effectZh") or "", se_map)
                if not zh:
                    continue
                for key in (sk.get("nameZh"), sk.get("nameJa"), sk.get("name")):
                    k = str(key or "").strip()
                    if k:
                        smap[k] = zh
        if smap:
            entry["s"] = smap

        # 被动：按出现顺序取每个被动最高强化版本
        passives = []
        for p in it.get("passiveSkills") or []:
            if not isinstance(p, dict):
                continue
            up = p.get("upgradedEffectsZh") or []
            zh = ""
            for t in up:
                z = clean_text(t or "", se_map)
                if z:
                    zh = z
            if not zh:
                zh = clean_text(p.get("effectZh") or "", se_map)
            passives.append(zh)
        if passives:
            entry["p"] = passives

        if entry:
            chars[gid] = entry

    data = {"c": chars}
    js = "window.__HLF_WIKI_ZH_TEXT__ = " + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n"
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(js)
    os.makedirs(os.path.dirname(UPDATE_OUT), exist_ok=True)
    with open(UPDATE_OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(js)
    print("characters:", len(chars), "bytes:", len(js.encode("utf-8")), "->", OUT, "&", UPDATE_OUT)


if __name__ == "__main__":
    main()
