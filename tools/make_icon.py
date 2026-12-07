"""Gera o ícone do app (livro aberto com uma luz) em todas as densidades."""
from PIL import Image, ImageDraw, ImageFilter
import os, sys
res = sys.argv[1]
S = 1024
img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
bg = Image.new("RGBA", (S, S))
d = ImageDraw.Draw(bg)
for y in range(S):  # gradiente quente
    t = y / S
    d.line([(0, y), (S, y)], fill=(int(214 - 60 * t), int(128 - 50 * t), int(64 - 30 * t), 255))
mask = Image.new("L", (S, S), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], radius=230, fill=255)
img.paste(bg, (0, 0), mask)
d = ImageDraw.Draw(img)
# brilho atrás do livro
glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
ImageDraw.Draw(glow).ellipse([300, 170, 724, 594], fill=(255, 230, 170, 150))
img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(60)))
# livro aberto
cx, top, bot = S // 2, 430, 790
d.polygon([(cx, top + 40), (190, top - 10), (190, bot - 40), (cx, bot)], fill=(255, 250, 240, 255))
d.polygon([(cx, top + 40), (S - 190, top - 10), (S - 190, bot - 40), (cx, bot)], fill=(255, 244, 228, 255))
d.line([(cx, top + 40), (cx, bot)], fill=(170, 95, 45, 255), width=10)
for i in range(4):  # linhas de texto
    o = 85 + i * 62
    d.line([(250, top + o - 20), (cx - 50, top + o + 25)], fill=(214, 170, 130, 255), width=14)
    d.line([(S - 250, top + o - 20), (cx + 50, top + o + 25)], fill=(214, 170, 130, 255), width=14)
# pequena cruz acima
d.rectangle([cx - 14, 190, cx + 14, 360], fill=(255, 255, 255, 255))
d.rectangle([cx - 62, 238, cx + 62, 264], fill=(255, 255, 255, 255))
for name, px in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
    os.makedirs(f"{res}/mipmap-{name}", exist_ok=True)
    img.resize((px, px), Image.LANCZOS).save(f"{res}/mipmap-{name}/ic_launcher.png")
img.resize((512, 512), Image.LANCZOS).save(os.path.join(os.path.dirname(res), "..", "..", "..", "icon-512.png"))
