"""Rebuild site/public/og.png from the app's own tokens and its CI screenshot.

Run from the repo root:  python3 site/tools/make-og.py
It reads docs/screenshots/dashboard.png (the dark gallery shot) and the TTFs in
core/ui/src/main/res/font, so the card cannot drift away from the app.
"""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
FONT = ROOT / "core" / "ui" / "src" / "main" / "res" / "font"
SHOT = ROOT / "docs" / "screenshots" / "dashboard.png"
OUT = ROOT / "site" / "public" / "og.png"

W, H = 2400, 1260

NIGHT = (0x14, 0x13, 0x0F)
INK = (0xF3, 0xEE, 0xE2)
SOFT = (0xB5, 0xAE, 0x9C)
FAINT = (0x8C, 0x84, 0x6F)
PAPER = (0xF1, 0xEC, 0xE0)
SAGE = (0x9D, 0xBC, 0xAA)


def font(name: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(str(FONT / name), size)


def centred(draw, xy, text, f, fill, spacing=0):
    """Draw text starting at x=xy[0] with its cap centre on y=xy[1]."""
    if spacing:
        x = xy[0]
        for ch in text:
            draw.text((x, xy[1]), ch, font=f, fill=fill, anchor="lm")
            x += f.getlength(ch) + spacing
        return x
    draw.text(xy, text, font=f, fill=fill, anchor="lm")
    return xy[0] + f.getlength(text)


def tracking(text, spacing):
    return spacing, text


img = Image.new("RGB", (W, H), NIGHT)
d = ImageDraw.Draw(img)

# ── mark: a sage tile with the same two eyes and smile as the launcher icon ──
tile = (128, 168, 224, 264)
d.rounded_rectangle(tile, radius=28, fill=SAGE)
d.ellipse((158, 200, 172, 214), fill=NIGHT)
d.ellipse((182, 200, 196, 214), fill=NIGHT)
d.arc((155, 206, 199, 240), start=20, end=160, fill=NIGHT, width=5)

wordmark = font("bricolage_bold.ttf", 84)
centred(d, (250, 216), "TiringBiring", wordmark, INK)

# ── headline: three lines stacked by their own ascent so nothing collides ──
head = font("bricolage_extrabold.ttf", 108)
serif = font("newsreader_italic.ttf", 116)
y = 356
for text, f, fill in (("Tasks, focus and", head, INK), ("people,", head, INK), ("all on your phone.", serif, SAGE)):
    d.text((128, y), text, font=f, fill=fill)
    y += int(f.size * 1.04) + 10

# ── supporting line ──
body = font("bricolage_regular.ttf", 46)
d.text((128, 800), "An offline Android app for the day you actually have.", font=body, fill=SOFT)
d.text((128, 862), "No account, no cloud, no trackers.", font=body, fill=SOFT)

# ── footer strip ──
mono = font("jb_mono_regular.ttf", 32)
x = 128
for part in ("GPL-3.0", "V0.11.0", "MIN SDK 26", "NO INTERNET PERMISSION"):
    x = centred(d, (x, 1046), part, mono, FAINT, spacing=4) + 56

# ── the phone: a paper edge, then the CI screenshot itself ──
shot = Image.open(SHOT).convert("RGB")
scale = 1000 / shot.height
shot = shot.resize((round(shot.width * scale), 1000), Image.LANCZOS)

px, py = 1800, 128
d.rounded_rectangle((px - 26, py - 26, px + shot.width + 40, py + shot.height + 40), radius=64, fill=PAPER)

mask = Image.new("L", shot.size, 0)
ImageDraw.Draw(mask).rounded_rectangle((0, 0, shot.width, shot.height), radius=40, fill=255)
img.paste(shot, (px, py), mask)

img.save(OUT, optimize=True)
print(f"wrote {OUT.relative_to(ROOT)} ({OUT.stat().st_size // 1024} KB)")
