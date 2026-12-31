"""Rebuild the two social cards from the app's own tokens and its CI screenshot.

Run from the repo root:  python3 site/tools/make-og.py

`og.png` is the 1200×630 card the site advertises to link unfurlers (drawn at 2×, so 2400×1260).
`og-github.png` is the same card re-laid out for GitHub's repository preview, which is 1280×640 —
exactly 2:1, so the wide card would lose its top and bottom to GitHub's crop.

Both read docs/screenshots/dashboard.png (the dark gallery shot) and the TTFs in
core/ui/src/main/res/font, so the cards cannot drift away from the app.
"""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
FONT = ROOT / "core" / "ui" / "src" / "main" / "res" / "font"
SHOT = ROOT / "docs" / "screenshots" / "dashboard.png"
OUT_WIDE = ROOT / "site" / "public" / "og.png"
OUT_SQUARE = ROOT / "site" / "public" / "og-github.png"

NIGHT = (0x14, 0x13, 0x0F)
INK = (0xF1, 0xEC, 0xDF)
SOFT = (0xB5, 0xAE, 0x9C)
FAINT = (0x8A, 0x83, 0x72)
PAPER = (0xF6, 0xF1, 0xE6)
SAGE = (0xA6, 0xBE, 0x9E)

VERSION = "V1.0.2"
FOOTER = ("GPL-3.0", VERSION, "MIN SDK 26", "NO INTERNET PERMISSION")


def font(name: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(str(FONT / name), size)


def tracked(draw, x, y, text, f, fill, spacing):
    """Draw text letter by letter so a mono footer can breathe without a font that does that."""
    for ch in text:
        draw.text((x, y), ch, font=f, fill=fill, anchor="lm")
        x += f.getlength(ch) + spacing
    return x


def footer(draw, x, y, f, spacing=4, gap=56):
    for part in FOOTER:
        x = tracked(draw, x, y, part, f, FAINT, spacing) + gap


def mark(draw, x, y, size):
    """The launcher's tile: a sage square with two eyes and a smile."""
    unit = size / 96
    draw.rounded_rectangle((x, y, x + size, y + size), radius=round(28 * unit), fill=SAGE)
    eye = round(14 * unit)
    draw.ellipse((x + 30 * unit, y + 32 * unit, x + 30 * unit + eye, y + 32 * unit + eye), fill=NIGHT)
    draw.ellipse((x + 54 * unit, y + 32 * unit, x + 54 * unit + eye, y + 32 * unit + eye), fill=NIGHT)
    draw.arc(
        (x + 27 * unit, y + 38 * unit, x + 71 * unit, y + 72 * unit),
        start=20,
        end=160,
        fill=NIGHT,
        width=max(3, round(5 * unit)),
    )


def phone(img, draw, shot, px, py, height):
    """A paper edge, then the CI screenshot itself, rounded on both."""
    scale = height / shot.height
    shot = shot.resize((round(shot.width * scale), height), Image.LANCZOS)

    draw.rounded_rectangle((px - 26, py - 26, px + shot.width + 40, py + shot.height + 40), radius=64, fill=PAPER)

    mask = Image.new("L", shot.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, shot.width, shot.height), radius=40, fill=255)
    img.paste(shot, (px, py), mask)
    return shot


def render_wide() -> None:
    w, h = 2400, 1260
    img = Image.new("RGB", (w, h), NIGHT)
    d = ImageDraw.Draw(img)

    mark(d, 128, 168, 96)
    d.text((250, 216), "TiringBiring", font=font("bricolage_bold.ttf", 84), fill=INK, anchor="lm")

    # Three lines stacked by their own ascent so nothing collides. The third is the serif the
    # app sets its own headings in — roman, never italic, which is the one typographic rule here.
    y = 356
    for text, name, size, fill in (
        ("Tasks, focus and", "bricolage_extrabold.ttf", 108, INK),
        ("people,", "bricolage_extrabold.ttf", 108, INK),
        ("all on your phone.", "newsreader_regular.ttf", 116, SAGE),
    ):
        d.text((128, y), text, font=font(name, size), fill=fill)
        y += int(size * 1.04) + 10

    body = font("bricolage_regular.ttf", 46)
    d.text((128, 800), "An offline Android app for the day you actually have.", font=body, fill=SOFT)
    d.text((128, 862), "No account, no cloud, no trackers.", font=body, fill=SOFT)

    footer(d, 128, 1046, font("jb_mono_regular.ttf", 32))

    phone(img, d, Image.open(SHOT).convert("RGB"), 1800, 128, 1000)

    img.save(OUT_WIDE, optimize=True)
    print(f"wrote {OUT_WIDE.relative_to(ROOT)} ({OUT_WIDE.stat().st_size // 1024} KB)")


def render_github() -> None:
    """1280×640 at 2× — GitHub's card is 2:1, so the layout moves rather than the pixels."""
    w, h = 2560, 1280
    img = Image.new("RGB", (w, h), NIGHT)
    d = ImageDraw.Draw(img)

    shot = Image.open(SHOT).convert("RGB")
    height = 1000
    scale = height / shot.height
    shot_w = round(shot.width * scale)
    px = w - shot_w - 170
    phone(img, d, shot, px, 140, height)

    mark(d, 120, 124, 92)
    d.text((244, 170), "TiringBiring", font=font("bricolage_bold.ttf", 78), fill=INK, anchor="lm")

    y = 330
    for text, name, size, fill in (
        ("Tasks, focus and people,", "bricolage_extrabold.ttf", 96, INK),
        ("all on your phone.", "newsreader_regular.ttf", 104, SAGE),
    ):
        d.text((120, y), text, font=font(name, size), fill=fill)
        y += int(size * 1.06) + 8

    body = font("bricolage_regular.ttf", 42)
    d.text((120, 700), "An offline Android app for the day you", font=body, fill=SOFT)
    d.text((120, 758), "actually have. No account, no cloud,", font=body, fill=SOFT)
    d.text((120, 816), "no trackers.", font=body, fill=SOFT)

    footer(d, 120, 1140, font("jb_mono_regular.ttf", 28), spacing=3, gap=44)

    img = img.resize((1280, 640), Image.LANCZOS)
    img.save(OUT_SQUARE, optimize=True)
    print(f"wrote {OUT_SQUARE.relative_to(ROOT)} ({OUT_SQUARE.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    render_wide()
    render_github()
