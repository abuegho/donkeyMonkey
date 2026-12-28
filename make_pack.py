#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Write the canonical lesson pack, its manifest, and the web bundle."""

import hashlib
import json
import os

from lessons_beginner import LESSONS as BEGINNER
from lessons_life import LESSONS as LIFE
from lessons_intermediate import LESSONS as INTERMEDIATE
from lessons_next import LESSONS as NEXT

ROOT = os.path.dirname(os.path.abspath(__file__))
WORKSPACE = os.path.dirname(ROOT)

PACK = {
    "id": "en-us-levantine",
    "version": 5,
    "dialect": "en-US",
    "titleAr": "حكي",
    "titleEn": "Haki",
    "lessons": BEGINNER + LIFE + INTERMEDIATE + NEXT,
}

def main():
    ids = []
    for lesson in PACK["lessons"]:
        if len(lesson["items"]) != 8:
            raise SystemExit("lesson %s has %d items" % (lesson["id"], len(lesson["items"])))
        for item in lesson["items"]:
            ids.append(item["id"])
            for key in ("en", "ar", "say", "exEn", "exAr", "tip"):
                if not str(item.get(key, "")).strip():
                    raise SystemExit("empty %s in %s" % (key, item["id"]))
    if len(ids) != len(set(ids)):
        raise SystemExit("duplicate item ids")
    blob = (json.dumps(PACK, ensure_ascii=False, separators=(",", ":")) + "\n").encode("utf-8")
    digest = hashlib.sha256(blob).hexdigest()
    manifest = {
        "packId": PACK["id"],
        "version": PACK["version"],
        "sha256": digest,
        "bytes": len(blob),
        "url": "https://raw.githubusercontent.com/abuegho/donkeyMonkey/main/packs/en-us-levantine.json",
        "notesAr": "حصة الإنجليزي. التطبيق بيفحص هاد الملف الصغير أولاً، وبينزّل الحصة بس إذا تغيّر رقم النسخة.",
        "app": {
            "versionCode": 14,
            "versionName": "1.1.12",
            "apkUrl": "https://github.com/abuegho/donkeyMonkey/releases/latest/download/haki-english.apk",
            "sha256": "",
        },
    }
    manifest_blob = (json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n").encode("utf-8")
    pack_paths = [
        os.path.join(ROOT, "packs", "en-us-levantine.json"),
        os.path.join(WORKSPACE, "public", "packs", "en-us-levantine.json"),
        os.path.join(ROOT, "android", "app", "src", "main", "assets", "packs", "en-us-levantine.json"),
    ]
    manifest_paths = [
        os.path.join(ROOT, "packs", "manifest.json"),
        os.path.join(WORKSPACE, "public", "packs", "manifest.json"),
        os.path.join(ROOT, "android", "app", "src", "main", "assets", "packs", "manifest.json"),
    ]
    for path in pack_paths:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as handle:
            handle.write(blob)
    for path in manifest_paths:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as handle:
            handle.write(manifest_blob)
    ts_path = os.path.join(WORKSPACE, "src", "content", "pack.ts")
    os.makedirs(os.path.dirname(ts_path), exist_ok=True)
    pretty = json.dumps(PACK, ensure_ascii=False, indent=2)
    with open(ts_path, "w", encoding="utf-8") as handle:
        handle.write(
            "import type { Pack } from \"./types\";\n\n"
            "export const bundledPack: Pack = "
            + pretty
            + ";\n"
        )
    print("lessons", len(PACK["lessons"]), "items", len(ids))
    print("bytes", len(blob), "sha256", digest)
    print("manifest bytes", len(manifest_blob))


if __name__ == "__main__":
    main()
