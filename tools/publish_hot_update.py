# -*- coding: utf-8 -*-
"""构建并发布「华利弗随身管家」Android 脚本热更新包。

默认只在本机 hot_update/ 生成清单、签名和 JS 文件：
    python tools/publish_hot_update.py --version 0.11.1

确认后加上 --upload 推送到 GitHub 仓库 hot_update/ 目录：
    python tools/publish_hot_update.py --version 0.11.1 --upload

签名私钥默认读取 %USERPROFILE%/.config/hlf_secret_garden/hot_update_private.pem，
也可用环境变量 HLF_HOT_UPDATE_KEY 指定。私钥不会上传到仓库。
"""
from __future__ import annotations

import argparse
import base64
import hashlib
import json
import os
import re
import sys
from datetime import datetime, timezone
from pathlib import Path

from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import ec

from publish_github import API, BRANCH, OWNER, REPO, read_token, request

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app" / "src" / "main" / "assets"
MANIFEST = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"
OUT_DIR = ROOT / "hot_update"
REGION = "valefor-butler-android"
HOT_FILES = [
    "hlf_hook.js",
    "hlf_helpers.js",
    "hlf_mobile_ext.js",
    "team_inspect.js",
    "game_wiki.js",
    "hlf_daily.js",
    "hlf_autobox.js",
    "hlf_orchestrator.js",
    "hlf_relay.js",
    "canvas_fit.js",
]


def app_version_name() -> str:
    text = MANIFEST.read_text(encoding="utf-8")
    m = re.search(r'android:versionName="([^"]+)"', text)
    if not m:
        raise SystemExit("无法从 AndroidManifest.xml 读取 versionName")
    return m.group(1).strip()


def private_key_path() -> Path:
    env = os.environ.get("HLF_HOT_UPDATE_KEY", "").strip()
    if env:
        return Path(env)
    return Path.home() / ".config" / "hlf_secret_garden" / "hot_update_private.pem"


def build_package(version: str, min_app: str, out_dir: Path) -> tuple[bytes, bytes]:
    key_path = private_key_path()
    if not key_path.is_file():
        raise SystemExit("找不到热更新签名私钥：%s" % key_path)
    private_key = serialization.load_pem_private_key(key_path.read_bytes(), password=None)
    if not isinstance(private_key, ec.EllipticCurvePrivateKey):
        raise SystemExit("热更新签名私钥不是 EC 私钥")

    files_dir = out_dir / "files"
    files_dir.mkdir(parents=True, exist_ok=True)
    # 清理旧文件，避免残留已不在清单里的脚本
    for old in files_dir.iterdir():
        if old.is_file():
            old.unlink()

    files_meta = {}
    for name in HOT_FILES:
        src = ASSETS / name
        if not src.is_file():
            raise SystemExit("缺少脚本文件：%s" % src)
        data = src.read_bytes()
        (files_dir / name).write_bytes(data)
        files_meta[name] = {
            "sha256": hashlib.sha256(data).hexdigest(),
            "size": len(data),
        }

    manifest = {
        "schema": 1,
        "region": REGION,
        "version": version,
        "minAppVersion": min_app,
        "publishedAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "files": files_meta,
    }
    manifest_bytes = json.dumps(
        manifest, ensure_ascii=False, sort_keys=True, separators=(",", ":")
    ).encode("utf-8")
    signature = private_key.sign(manifest_bytes, ec.ECDSA(hashes.SHA256()))
    sig_text = base64.b64encode(signature).decode("ascii")

    (out_dir / "manifest.json").write_bytes(manifest_bytes)
    (out_dir / "manifest.sig").write_text(sig_text + "\n", encoding="utf-8")
    return manifest_bytes, signature


def upload_file(token: str, rel_path: str, data: bytes, message: str) -> None:
    url = "%s/repos/%s/%s/contents/%s" % (API, OWNER, REPO, rel_path)
    sha = None
    try:
        cur = request("GET", url + "?ref=" + BRANCH, token)
        sha = cur.get("sha") if isinstance(cur, dict) else None
    except Exception as e:
        if "HTTP 404" not in str(e):
            raise
    payload = {
        "content": base64.b64encode(data).decode("ascii"),
        "message": message,
        "branch": BRANCH,
    }
    if sha:
        payload["sha"] = sha
    request("PUT", url, token, payload)
    print("已上传 %s" % rel_path)


def upload_package(token: str, version: str) -> None:
    # 先传脚本文件，再传签名的清单，降低上传中途被客户端拉取到半成品的概率
    for name in HOT_FILES:
        data = (OUT_DIR / "files" / name).read_bytes()
        upload_file(token, "hot_update/files/" + name, data, "Update hot-update script " + version + ": " + name)
    upload_file(
        token,
        "hot_update/manifest.sig",
        (OUT_DIR / "manifest.sig").read_bytes(),
        "Update hot-update signature " + version,
    )
    upload_file(
        token,
        "hot_update/manifest.json",
        (OUT_DIR / "manifest.json").read_bytes(),
        "Update hot-update manifest " + version,
    )


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--version", required=True, help="热更新脚本版本号，例如 0.11.1")
    ap.add_argument("--min-app", default="", help="最低兼容的 App 壳版本，默认读取 AndroidManifest.versionName")
    ap.add_argument("--output", default="", help="本地输出目录，默认工程下 hot_update/")
    ap.add_argument("--upload", action="store_true", help="构建后上传到 GitHub hot_update/ 目录")
    args = ap.parse_args()

    version = args.version.strip().lstrip("vV")
    if not version:
        raise SystemExit("版本号不能为空")
    min_app = args.min_app.strip().lstrip("vV") or app_version_name()
    out_dir = Path(args.output) if args.output else OUT_DIR
    build_package(version, min_app, out_dir)
    print("热更新包已生成：%s" % out_dir)
    print("版本：%s，最低 App 壳版本：%s，文件数：%d" % (version, min_app, len(HOT_FILES)))
    if args.upload:
        upload_package(read_token(), version)
        print("GitHub 热更新已发布：https://github.com/%s/%s/tree/%s/hot_update" % (OWNER, REPO, BRANCH))
    else:
        print("未上传；确认无误后加 --upload 推送到 GitHub")


if __name__ == "__main__":
    main()
