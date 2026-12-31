# -*- coding: utf-8 -*-
"""发布「华利弗随身管家」Android 版本到 GitHub Releases。

用法：
    python tools/publish_github.py --version 0.10.21 --apk "华利弗随身管家-v0.10.21.apk" --notes "更新说明"
    python tools/publish_github.py --version 0.10.21 --apk "..." --dict   # 同时更新线上词库 update/official_wiki_zh.js

令牌读取顺序：环境变量 GITHUB_TOKEN -> %USERPROFILE%/.config/hlf_secret_garden/github_token.txt
"""
from __future__ import annotations

import argparse
import base64
import json
import mimetypes
import os
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

OWNER = "flyk182"
REPO = "valefor-butler"
BRANCH = "main"
API = "https://api.github.com"
UPLOADS = "https://uploads.github.com"
USER_AGENT = "ValeforButler-Publisher/1.0"
ROOT = Path(__file__).resolve().parent.parent


def read_token() -> str:
    token = os.environ.get("GITHUB_TOKEN", "").strip()
    if token:
        return token
    p = Path.home() / ".config" / "hlf_secret_garden" / "github_token.txt"
    if p.is_file():
        return p.read_text(encoding="utf-8").strip()
    raise SystemExit("找不到 GitHub 令牌：请设置 GITHUB_TOKEN 或写入 %s" % p)


def request(method: str, url: str, token: str, payload=None, timeout: float = 60):
    headers = {
        "User-Agent": USER_AGENT,
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
        "Authorization": "Bearer " + token,
    }
    data = None
    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        headers["Content-Type"] = "application/json; charset=utf-8"
    last = ""
    for attempt in range(1, 4):
        req = urllib.request.Request(url, data=data, headers=headers, method=method.upper())
        try:
            with urllib.request.urlopen(req, timeout=timeout) as resp:
                raw = resp.read()
            return json.loads(raw.decode("utf-8")) if raw else None
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            last = "HTTP %s %s" % (e.code, body[:400])
            if e.code in (429, 500, 502, 503, 504) and attempt < 3:
                time.sleep(2 * attempt)
                continue
            raise RuntimeError("GitHub API %s %s 失败：%s" % (method, url, last))
        except Exception as e:
            last = str(e)
            if attempt < 3:
                time.sleep(2 * attempt)
                continue
    raise RuntimeError("GitHub API %s %s 失败：%s" % (method, url, last))


def upload_asset(token: str, upload_url: str, file_path: Path, asset_name: str | None = None, timeout: float = 600):
    import http.client

    name = urllib.parse.quote(asset_name or file_path.name)
    parsed = urllib.parse.urlparse(upload_url)
    base = upload_url.split("{", 1)[0]
    url = base + ("&" if "?" in base else "?") + "name=" + name
    u = urllib.parse.urlparse(url)
    size = file_path.stat().st_size
    mime = mimetypes.guess_type(file_path.name)[0] or "application/octet-stream"
    if file_path.suffix.lower() == ".apk":
        mime = "application/vnd.android.package-archive"
    conn = http.client.HTTPSConnection(u.hostname, u.port or 443, timeout=timeout)
    conn.putrequest("POST", u.path + ("?" + u.query if u.query else ""))
    conn.putheader("User-Agent", USER_AGENT)
    conn.putheader("Authorization", "Bearer " + token)
    conn.putheader("Accept", "application/vnd.github+json")
    conn.putheader("Content-Type", mime)
    conn.putheader("Content-Length", str(size))
    conn.endheaders()
    with file_path.open("rb") as f:
        while True:
            chunk = f.read(1024 * 1024)
            if not chunk:
                break
            conn.send(chunk)
    resp = conn.getresponse()
    raw = resp.read()
    conn.close()
    if resp.status < 200 or resp.status >= 300:
        raise RuntimeError("上传附件失败 HTTP %s：%s" % (resp.status, raw[:500]))
    return json.loads(raw.decode("utf-8")) if raw else {}


def ensure_release(token: str, tag: str, version: str, notes: str) -> dict:
    try:
        rel = request("GET", "%s/repos/%s/%s/releases/tags/%s" % (
            API, OWNER, REPO, urllib.parse.quote(tag)), token)
        if isinstance(rel, dict) and rel.get("id"):
            print("使用已有发行版 %s（id=%s）" % (tag, rel.get("id")))
            return rel
    except Exception as e:
        if "HTTP 404" not in str(e):
            raise
    rel = request("POST", "%s/repos/%s/%s/releases" % (API, OWNER, REPO), token, {
        "tag_name": tag,
        "name": "v" + version,
        "body": notes or ("华利弗随身管家 v" + version),
        "target_commitish": BRANCH,
        "draft": False,
        "prerelease": False,
    })
    print("创建发行版 %s（id=%s）" % (tag, rel.get("id")))
    return rel


def update_dict(token: str) -> None:
    for rel in ("update/official_wiki_zh.js", "update/wiki_zh_text.js"):
        local = ROOT / rel
        if not local.is_file():
            if rel.endswith("wiki_zh_text.js"):
                print("跳过不存在的词库文件：%s" % local)
                continue
            raise SystemExit("缺少词库文件：%s" % local)
        url = "%s/repos/%s/%s/contents/%s" % (API, OWNER, REPO, rel)
        sha = None
        try:
            cur = request("GET", url + "?ref=" + BRANCH, token)
            sha = cur.get("sha") if isinstance(cur, dict) else None
        except Exception as e:
            if "HTTP 404" not in str(e):
                raise
        payload = {
            "content": base64.b64encode(local.read_bytes()).decode("ascii"),
            "message": "Update " + local.name,
            "branch": BRANCH,
        }
        if sha:
            payload["sha"] = sha
        request("PUT", url, token, payload)
        print("已更新线上词库 %s" % rel)


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--version", required=True)
    ap.add_argument("--apk", required=True)
    ap.add_argument("--notes", default="")
    ap.add_argument("--dict", action="store_true", help="同时把本地 update/official_wiki_zh.js 更新到仓库")
    ap.add_argument("--skip-apk", action="store_true")
    args = ap.parse_args()

    token = read_token()
    version = args.version.lstrip("v")
    if args.dict:
        update_dict(token)
    if args.skip_apk:
        return
    apk = Path(args.apk)
    if not apk.is_absolute():
        apk = ROOT / apk
    if not apk.is_file():
        raise SystemExit("找不到 APK：%s" % apk)
    tag = "v" + version
    rel = ensure_release(token, tag, version, args.notes)
    rid = rel.get("id")
    upload_url = rel.get("upload_url")
    if not rid or not upload_url:
        raise SystemExit("创建发行版失败：%s" % rel)
    existing = {str(a.get("name")) for a in (rel.get("assets") or []) if isinstance(a, dict)}
    asset_name = apk.name if apk.name.isascii() else "ValeforButler-%s.apk" % version
    if asset_name in existing:
        print("发行版已存在同名附件，跳过上传：%s" % asset_name)
    else:
        print("上传 %s（%.2f MB）..." % (apk.name, apk.stat().st_size / 1048576.0))
        asset = upload_asset(token, upload_url, apk, asset_name)
        print("附件：%s" % (asset.get("browser_download_url") or asset.get("name") or asset_name))
    print("发行版页面：https://github.com/%s/%s/releases/tag/%s" % (OWNER, REPO, tag))


if __name__ == "__main__":
    main()
