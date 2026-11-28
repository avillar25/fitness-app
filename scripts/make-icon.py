#!/usr/bin/env python3
"""Genera el icono (mancuerna sobre azul marino con los cuatro colores de las secciones) y la pantalla de inicio."""
from pathlib import Path
from PIL import Image, ImageDraw

root = Path(__file__).resolve().parent.parent
res = root / "android/app/src/main/res"
BG = (31, 42, 68)                       # azul marino de la app
CREAM = (243, 241, 236)
SECT = [(255, 217, 184), (207, 224, 245), (205, 232, 213), (222, 213, 242)]   # fuerza, bici, comida, sueño

def emblem(T):
    """El dibujo sin fondo, centrado en un lienzo T×T."""
    im = Image.new("RGBA", (T, T), (0, 0, 0, 0)); d = ImageDraw.Draw(im); c = T / 2
    # Cuatro arcos de colores alrededor (las cuatro secciones)
    r = T * 0.44; w = int(T * 0.06)
    for i, col in enumerate(SECT):
        a0 = -90 + i * 90 + 8; d.arc([c - r, c - r, c + r, c + r], start=a0, end=a0 + 74, fill=col, width=w)
    # Mancuerna
    bar_h = T * 0.06; d.rounded_rectangle([c - T * 0.24, c - bar_h / 2, c + T * 0.24, c + bar_h / 2], radius=bar_h / 2, fill=CREAM)
    for s in (-1, 1):
        x1 = c + s * T * 0.15; x2 = c + s * T * 0.21
        d.rounded_rectangle([min(x1, x2), c - T * 0.17, max(x1, x2), c + T * 0.17], radius=T * 0.025, fill=CREAM)
        x3 = c + s * T * 0.225; x4 = c + s * T * 0.27
        d.rounded_rectangle([min(x3, x4), c - T * 0.115, max(x3, x4), c + T * 0.115], radius=T * 0.02, fill=CREAM)
    return im

S = 4
big = emblem(1024 * S // 2)

def save(img, path, size):
    path.parent.mkdir(parents=True, exist_ok=True); img.resize((size, size), Image.LANCZOS).save(path)

dens = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
for name, k in dens.items():
    n = int(48 * k); fg = int(108 * k)
    canvas = Image.new("RGBA", (big.width * 100 // 62,) * 2, (0, 0, 0, 0))
    canvas.alpha_composite(big, ((canvas.width - big.width) // 2,) * 2)
    save(canvas, res / f"mipmap-{name}/ic_launcher_foreground.png", fg)
    sq = Image.new("RGBA", (big.width,) * 2, (0, 0, 0, 0)); ImageDraw.Draw(sq).rounded_rectangle([0, 0, sq.width - 1, sq.width - 1], radius=sq.width * 0.22, fill=BG)
    inner = big.resize((int(big.width * 0.86),) * 2, Image.LANCZOS); sq.alpha_composite(inner, ((sq.width - inner.width) // 2,) * 2)
    save(sq, res / f"mipmap-{name}/ic_launcher.png", n)
    save(sq, res / f"mipmap-{name}/ic_launcher_round.png", n)

(res / "values/ic_launcher_background.xml").write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <color name="ic_launcher_background">#1F2A44</color>\n</resources>\n')

for f in res.glob("drawable*/splash.png"):
    w, h = Image.open(f).size
    sp = Image.new("RGBA", (w, h), BG + (255,)); m = int(min(w, h) * 0.45)
    e = big.resize((m, m), Image.LANCZOS); sp.alpha_composite(e, ((w - m) // 2, (h - m) // 2)); sp.convert("RGB").save(f)

(root / "assets-src").mkdir(exist_ok=True)
Image.open(res / "mipmap-xxxhdpi/ic_launcher.png").save(root / "assets-src/icon-preview.png")
print("Icono generado")
