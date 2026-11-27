"""Build every app and store graphic from the approved homidev assets (Nov 2026).

Sources (see assets/ASSET-REGISTER.md):
  icon      assets/icons/20261126-1449-system-pulse-icon-02_{raw,cutout}.png
  banner    assets/images/20261126-1449-system-pulse-image-01_raw.png
  analytics assets/images/20261126-1449-system-pulse-icon-04_cutout.png
  coverage  assets/images/20261126-1454-system-pulse-icon-01_cutout.png

Run from the repo root:  python3 scripts/make_graphics_v2.py
The feature graphic is rendered with headless Chrome (Google Fonts need network).
"""
import os
import subprocess
import tempfile

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app/src/main/res")
GFX = os.path.join(ROOT, "graphics")

ICON_RAW = os.path.join(ROOT, "assets/icons/20261126-1449-system-pulse-icon-02_raw.png")
ICON_CUT = os.path.join(ROOT, "assets/icons/20261126-1449-system-pulse-icon-02_cutout.png")
BANNER = os.path.join(ROOT, "assets/images/20261126-1449-system-pulse-image-01_raw.png")
EMPTY_ANALYTICS = os.path.join(ROOT, "assets/images/20261126-1449-system-pulse-icon-04_cutout.png")
EMPTY_COVERAGE = os.path.join(ROOT, "assets/images/20261126-1454-system-pulse-icon-01_cutout.png")

BG = (10, 14, 23, 255)  # #0A0E17, same as @color/ic_launcher_background
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}


def centered(img, canvas, content_ratio):
    """Scale img's visible content to content_ratio of canvas and centre it."""
    box = img.split()[3].getbbox()
    content = img.crop(box)
    scale = canvas * content_ratio / max(content.size)
    content = content.resize((round(content.width * scale), round(content.height * scale)), Image.LANCZOS)
    out = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    out.paste(content, ((canvas - content.width) // 2, (canvas - content.height) // 2), content)
    return out


def launcher_icons():
    cut = Image.open(ICON_CUT).convert("RGBA")
    for name, d in DENSITIES.items():
        # Legacy square + round icons (pre-adaptive launchers, Play fallback)
        size = round(48 * d)
        square = Image.new("RGBA", (size * 4, size * 4), BG)
        gauge = centered(cut, size * 4, 0.80)
        square.alpha_composite(gauge)
        square = square.resize((size, size), Image.LANCZOS)
        folder = os.path.join(RES, f"mipmap-{name}")
        square.save(os.path.join(folder, "ic_launcher.png"), optimize=True)
        mask = Image.new("L", (size * 4, size * 4), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, size * 4 - 1, size * 4 - 1], fill=255)
        mask = mask.resize((size, size), Image.LANCZOS)
        rnd = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        rnd.paste(square, (0, 0), mask)
        rnd.save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)

        # Adaptive layers: 108dp canvas, gauge inside the 66dp safe zone
        fg_size = round(108 * d)
        fg = centered(cut, fg_size, 0.50)
        dfolder = os.path.join(RES, f"drawable-{name}")
        os.makedirs(dfolder, exist_ok=True)
        fg.save(os.path.join(dfolder, "ic_launcher_foreground.png"), optimize=True)
        mono = Image.new("RGBA", fg.size, (255, 255, 255, 0))
        mono.putalpha(fg.split()[3])
        mono.save(os.path.join(dfolder, "ic_launcher_monochrome.png"), optimize=True)


def play_icon():
    Image.open(ICON_RAW).convert("RGB").resize((512, 512), Image.LANCZOS).save(
        os.path.join(GFX, "play_store_icon_512.png"), optimize=True)


def empty_states():
    folder = os.path.join(RES, "drawable-nodpi")
    os.makedirs(folder, exist_ok=True)
    for src, name in ((EMPTY_ANALYTICS, "img_empty_analytics"), (EMPTY_COVERAGE, "img_empty_coverage")):
        img = centered(Image.open(src).convert("RGBA"), 480, 0.96)
        img.save(os.path.join(folder, f"{name}.webp"), "WEBP", quality=88, method=6)


FEATURE_HTML = """<html><head><style>
@import url('https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@700&family=Inter:wght@500;700&display=block');
*{margin:0;padding:0}body{width:1024px;height:500px;overflow:hidden;background:#0A0E17}
.bg{position:absolute;left:0;top:-290px;width:1024px;height:1024px;background:url('BANNER') no-repeat}
.shade{position:absolute;inset:0;background:linear-gradient(90deg,rgba(10,14,23,.92) 0%,rgba(10,14,23,.6) 45%,rgba(10,14,23,0) 70%)}
.txt{position:absolute;left:56px;top:70px;color:#F0F6FC;font-family:Inter,sans-serif}
.brand{display:flex;align-items:center;gap:18px}
.brand img{width:84px;height:84px;border-radius:20px;box-shadow:0 0 28px rgba(0,240,255,.35)}
h1{font-family:'Space Grotesk';font-size:64px;letter-spacing:-1px;line-height:1}
h2{font-size:34px;font-weight:700;margin-top:34px;line-height:1.2}
h2 span{color:#00F0FF}h2 b{color:#9D4EDD}
p{font-size:22px;color:#8B949E;margin-top:16px}
</style></head><body><div class="bg"></div><div class="shade"></div>
<div class="txt"><div class="brand"><img src="ICON"><h1>System Pulse</h1></div>
<h2>Slow internet? Is it your <span>Wi-Fi</span><br>or your <b>ISP</b>?</h2>
<p>Speed test &middot; Bufferbloat grade &middot; Gaming &amp; video-call scores</p></div></body></html>"""


def feature_graphic():
    with tempfile.TemporaryDirectory() as tmp:
        html = os.path.join(tmp, "fg.html")
        with open(html, "w") as f:
            f.write(FEATURE_HTML.replace("BANNER", "file://" + BANNER)
                    .replace("ICON", "file://" + os.path.join(GFX, "play_store_icon_512.png")))
        shot = os.path.join(tmp, "fg.png")
        subprocess.run(["google-chrome", "--headless=new", "--disable-gpu", "--hide-scrollbars",
                        "--force-device-scale-factor=1", "--virtual-time-budget=6000",
                        "--allow-file-access-from-files", "--window-size=1024,500",
                        f"--screenshot={shot}", "file://" + html],
                       check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        Image.open(shot).convert("RGB").save(os.path.join(GFX, "feature_graphic_1024x500.png"), optimize=True)


if __name__ == "__main__":
    launcher_icons()
    play_icon()
    empty_states()
    feature_graphic()
    print("graphics written")
