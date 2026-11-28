#!/usr/bin/env python3
"""Genera www/ a partir de src/app.html: pone la versión, el historial de cambios y las fuentes dentro de la app."""
import json, os, re, shutil
from pathlib import Path
root = Path(__file__).resolve().parent.parent
t = (root / "src/app.html").read_text(encoding="utf-8")
version = (root / "VERSION").read_text(encoding="utf-8").strip()
log = []
for block in re.split(r"^## ", (root / "CHANGELOG.md").read_text(encoding="utf-8"), flags=re.M)[1:]:
    head, _, body = block.partition("\n")
    m = re.match(r"v?([\d.]+)\s*(?:—|-)?\s*(.*)", head.strip())
    if m: log.append({"v": "v" + m.group(1), "date": m.group(2).strip(), "text": body.strip()})
t = t.replace("__APP_VERSION__", "v" + version)
t = t.replace("__CHANGELOG__", json.dumps(log, ensure_ascii=False).replace("</", "<\\/"))
t = t.replace("__UPDATE_REPO__", os.environ.get("GITHUB_REPOSITORY", "avillar25/fitness-app"))
www = root / "www"; (www / "fonts").mkdir(parents=True, exist_ok=True)
(www / "index.html").write_text(t, encoding="utf-8")
# Fuentes (Inter y Space Grotesk) dentro de la app: se ven igual sin internet
for fam, ws in (("inter", (400, 500, 600, 700)), ("space-grotesk", (500, 600, 700))):
    for w in ws:
        f = f"{fam}-latin-{w}-normal.woff2"
        shutil.copy(root / "node_modules/@fontsource" / fam / "files" / f, www / "fonts" / f)
print("www/ generado (v" + version + ")")
