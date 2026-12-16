#!/usr/bin/env python3
import json
from collections import Counter
from pathlib import Path
import sys

assets = Path("app/src/main/assets")
files = sorted(assets.glob("articles_*.json"))
required = {
    "id", "title", "category", "level", "kind", "summary", "technical",
    "practical", "steps", "commands", "expected", "compatibility",
    "limitations", "risks", "recovery", "sources",
}
levels = {"начинающий", "средний", "продвинутый", "экспертный"}
items = []
for path in files:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        sys.exit(f"Invalid JSON in {path}: {exc}")
    if not isinstance(data, list):
        sys.exit(f"{path}: root must be a JSON array")
    items.extend(data)

if len(items) != 200:
    sys.exit(f"Expected exactly 200 articles; found {len(items)}")
ids = [a.get("id") for a in items]
dupes = [k for k, v in Counter(ids).items() if v > 1]
if dupes:
    sys.exit(f"Duplicate article ids: {dupes}")
for a in items:
    missing = required - set(a)
    if missing:
        sys.exit(f"{a.get('id')}: missing keys {sorted(missing)}")
    if a["level"] not in levels:
        sys.exit(f"{a['id']}: invalid level {a['level']}")
    for key in required - {"steps", "commands", "sources"}:
        if not isinstance(a[key], str) or not a[key].strip():
            sys.exit(f"{a['id']}: empty {key}")
    if not isinstance(a["steps"], list) or not a["steps"]:
        sys.exit(f"{a['id']}: steps must be non-empty")
    if not isinstance(a["commands"], list):
        sys.exit(f"{a['id']}: commands must be an array")
    for command in a["commands"]:
        for key in ("label", "command", "where", "rights", "explanation"):
            if not command.get(key):
                sys.exit(f"{a['id']}: command missing {key}")
    if not isinstance(a["sources"], list) or not a["sources"]:
        sys.exit(f"{a['id']}: sources must be non-empty")
    for source in a["sources"]:
        if not source.get("title") or not source.get("note") or not source.get("url", "").startswith("https://"):
            sys.exit(f"{a['id']}: invalid source: {source}")
print(f"OK: {len(items)} unique articles in {len(files)} offline JSON catalogs.")
for category, count in sorted(Counter(a["category"] for a in items).items()):
    print(f"{count:3d}  {category}")
