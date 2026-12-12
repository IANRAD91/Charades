"""Writes the Charades Night launcher icons and launch screen into the Capacitor Android project.
Usage: python make_android_assets.py <repo icons dir> <android/app/src/main/res>"""
import glob, os, sys
from PIL import Image

icons, res = sys.argv[1], sys.argv[2]
BG = (18, 20, 31)
full = Image.open(os.path.join(icons, "icon-512.png")).convert("RGBA")
mask = Image.open(os.path.join(icons, "icon-maskable-512.png")).convert("RGBA")

legacy = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for d, px in legacy.items():
    folder = os.path.join(res, f"mipmap-{d}")
    os.makedirs(folder, exist_ok=True)
    full.resize((px, px), Image.LANCZOS).save(os.path.join(folder, "ic_launcher.png"))
    full.resize((px, px), Image.LANCZOS).save(os.path.join(folder, "ic_launcher_round.png"))
    fg = round(px * 108 / 48)
    mask.resize((fg, fg), Image.LANCZOS).save(os.path.join(folder, "ic_launcher_foreground.png"))

with open(os.path.join(res, "values", "ic_launcher_background.xml"), "w") as f:
    f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
            '    <color name="ic_launcher_background">#12141F</color>\n</resources>\n')

for path in glob.glob(os.path.join(res, "drawable*", "splash.png")):
    w, h = Image.open(path).size
    canvas = Image.new("RGB", (w, h), BG)
    s = int(min(w, h) * 0.35)
    logo = full.resize((s, s), Image.LANCZOS)
    canvas.paste(logo, ((w - s) // 2, (h - s) // 2), logo)
    canvas.save(path)
print("android assets written")
