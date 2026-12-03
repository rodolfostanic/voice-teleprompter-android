"""Renders docs/images/banner.png (README header, also usable as the GitHub social preview, 1280x640).

    python docs/tools/render_banner.py

Drawn at 2x and downscaled for smooth edges.
"""
import os
import sys
from PIL import Image, ImageDraw, ImageFilter, ImageFont

S = 2
W, H = 1280 * S, 640 * S
BG = (14, 14, 17)
SURFACE = (23, 23, 27)
TEXT = (242, 242, 244)
MUTED = (161, 161, 170)
DIM = (95, 95, 102)
AMBER = (255, 176, 32)
ON_AMBER = (36, 24, 0)
GREEN = (70, 215, 120)


def font(size, bold=False):
    candidates = []
    if sys.platform == "darwin":
        if bold:
            candidates.append(("/System/Library/Fonts/HelveticaNeue.ttc", 1))
            candidates.append(("/System/Library/Fonts/SFNS.ttf", 0))
        else:
            candidates.append(("/System/Library/Fonts/HelveticaNeue.ttc", 0))
            candidates.append(("/System/Library/Fonts/SFNS.ttf", 0))
    else:
        win_fonts = os.environ.get("BANNER_FONTS", r"C:\Windows\Fonts")
        candidates.append((os.path.join(win_fonts, "seguisb.ttf" if bold else "segoeui.ttf"), 0))
        candidates.append(("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 0))
    for path, idx in candidates:
        if os.path.exists(path):
            return ImageFont.truetype(path, size * S, index=idx)
    return ImageFont.load_default()


def rr(draw, box, r, fill, outline=None, width=1):
    draw.rounded_rectangle([v * S for v in box], radius=r * S, fill=fill, outline=outline, width=width * S)


img = Image.new("RGB", (W, H), BG)

# Soft amber glow behind the landscape phone.
glow = Image.new("RGB", (W, H), BG)
g = ImageDraw.Draw(glow)
g.ellipse([660 * S, 80 * S, 1240 * S, 560 * S], fill=(90, 60, 10))
glow = glow.filter(ImageFilter.GaussianBlur(120 * S))
img = Image.blend(img, glow, 0.55)
d = ImageDraw.Draw(img)

# ---- left: icon, name, tagline, chips ----
rr(d, (88, 138, 168, 218), 22, AMBER)
d.ellipse([122 * S, 150 * S, 134 * S, 162 * S], fill=ON_AMBER)
rr(d, (106, 172, 150, 180), 4, ON_AMBER)
rr(d, (106, 186, 142, 194), 4, ON_AMBER)
rr(d, (106, 200, 130, 208), 4, (110, 85, 30))

d.text((188 * S, 132 * S), "Teleponto", font=font(70, bold=True), fill=TEXT)
d.text((90 * S, 248 * S), "The teleprompter that listens.", font=font(32, bold=True), fill=TEXT)
d.text(
    (90 * S, 300 * S),
    "Built for glass teleprompters in fullscreen & landscape.\nFollows your voice, responds to voice commands, 100% offline.",
    font=font(21, bold=False), fill=MUTED, spacing=8 * S,
)

chips = ["Fullscreen & glass", "Voice commands", "Landscape UX", "100% offline"]
x = 90
cf = font(16, bold=True)
for c in chips:
    w = d.textlength(c, font=cf) / S + 24
    rr(d, (x, 412, x + w, 448), 18, SURFACE)
    d.text(((x + 12) * S, 420 * S), c, font=cf, fill=AMBER if c == chips[0] else MUTED)
    x += w + 8

# ---- right: landscape phone running fullscreen teleprompter ----
px, py, pw, ph = 748, 168, 456, 268
# phone bezel
rr(d, (px - 10, py - 10, px + pw + 10, py + ph + 10), 42, (42, 42, 48))
# fullscreen black background
rr(d, (px, py, px + pw, py + ph), 34, (10, 10, 12))
# front camera dot on left bezel edge (landscape)
d.ellipse([(px + 12) * S, (py + ph / 2 - 6) * S, (px + 24) * S, (py + ph / 2 + 6) * S], fill=(24, 24, 28))

# fullscreen teleprompter lines
tf = font(23, bold=False)
tf_bold = font(23, bold=True)
lines = [
    ("Hi! Today I'll show you how this", DIM, tf),
    ("teleprompter follows your voice", TEXT, tf_bold),
    ("in fullscreen and on glass rigs.", TEXT, tf),
    ("Just speak naturally — it waits.", TEXT, tf),
]
ly = py + 34
for i, (t, col, fnt) in enumerate(lines):
    if i == 1:
        rr(d, (px + 34, ly + 5, px + 38, ly + 29), 2, AMBER)
    d.text(((px + 48) * S, ly * S), t, font=fnt, fill=col)
    ly += 38

# compact single-row landscape fullscreen control bar at bottom
bar_y = py + ph - 52
rr(d, (px + 34, bar_y - 4, px + pw - 22, bar_y + 34), 18, (22, 22, 26))
# green listening dot + label
d.ellipse([(px + 50) * S, (bar_y + 11) * S, (px + 58) * S, (bar_y + 19) * S], fill=GREEN)
d.text(((px + 66) * S, (bar_y + 5) * S), "listening", font=font(14, bold=False), fill=MUTED)

# compact control pills on the right of the bar: Mirror | View | Pause | Hide
pills = [("Mirror", False), ("View", False), ("Pause", True), ("Hide", False)]
bx = px + 224
pf = font(13, bold=True)
for label, active in pills:
    pw_btn = d.textlength(label, font=pf) / S + 18
    rr(d, (bx, bar_y + 2, bx + pw_btn, bar_y + 28), 13, AMBER if active else (36, 36, 42))
    d.text(((bx + 9) * S, (bar_y + 7) * S), label, font=pf, fill=ON_AMBER if active else TEXT)
    bx += pw_btn + 6

# glass reflection subtle diagonal highlight
refl = Image.new("RGBA", (W, H), (0, 0, 0, 0))
rd = ImageDraw.Draw(refl)
rd.polygon(
    [
        ((px + 20) * S, py * S),
        ((px + 180) * S, py * S),
        ((px + 70) * S, (py + ph) * S),
        ((px + 20) * S, (py + ph) * S),
    ],
    fill=(255, 255, 255, 9),
)
img = Image.alpha_composite(img.convert("RGBA"), refl).convert("RGB")

out = os.path.join(os.path.dirname(__file__), "..", "images", "banner.png")
os.makedirs(os.path.dirname(out), exist_ok=True)
img.resize((1280, 640), Image.LANCZOS).save(out, optimize=True)
print("saved", os.path.abspath(out))
