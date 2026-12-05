"""Android integration for the final Kino wedge-K mark (M3).

Writes into app/src/main/res:
  drawable/ic_launcher_foreground.xml     adaptive fg: 3 gradient strokes, fitted to the 66dp safe zone
  drawable/ic_launcher_background.xml     flat #0A0A0B
  drawable/ic_launcher_monochrome.xml     single-colour silhouette for <monochrome> (API 33+)
  mipmap-anydpi-v33/ic_launcher{,_round}.xml  bg+fg+mono; API 26-32 keep resolving the v26 files
  drawable/banner.xml                     TV banner 320x180dp, black + mark only
  mipmap-{mdpi..xxxhdpi}/ic_launcher{,_round}.png   legacy icons (replaces the <bitmap> hack)
Plus exports to docs/logo/png/ (1024 masters + the same mipmap set + preview renders).
PNGs come from headless Edge; transparent output needs --default-background-color=00000000.
"""
import math
import os
import shutil
import subprocess
import time
import xml.dom.minidom as minidom

HERE = os.path.dirname(os.path.abspath(__file__))


def find_root(start):
    """walk up until app/build.gradle.kts shows up, so the script works from any nesting"""
    d = start
    while True:
        if os.path.exists(os.path.join(d, "app", "build.gradle.kts")):
            return d
        parent = os.path.dirname(d)
        if parent == d:
            raise RuntimeError("repo root (app/build.gradle.kts) not found above " + start)
        d = parent


ROOT = find_root(HERE)          # E:\Code\kino
RES = os.path.join(ROOT, "app", "src", "main", "res")
LOGO = HERE                     # docs/logo
PNG = os.path.join(LOGO, "png")
TMP = os.path.join(os.environ.get("TEMP", r"C:\Users\bytem\AppData\Local\Temp"), "opencode")
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

SOFT = ("#C9A05F", "#E0B97C", "#F3E0B0")   # dark, mid, light
BG = "#0A0A0B"
MONO = "#FFFFFF"

SAFE_R = 33.0      # adaptive: 66dp safe-zone circle -> radius 33dp on the 108dp canvas (1.08 dp/unit)
LEGACY_R = 40.0    # legacy square icons: content max radius 40 of the 50 half-size
BANNER_H = 104.0   # banner mark height, dp
DENSITIES = (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192))

# final geometry: M3 (rejected M4/M5: longer leg shifted the centre, blunt tips read bad)
M3 = dict(v=((32, 15.5), (35.5, 84.3), 11, 2.0),
          d=((60, 26), (36.8, 84.2), 14, 2.5),
          s=((71, 76), (56.3, 53.3), 9.5, 1.5))


# ---------- stroke geometry (same builder as wedge2.py) ----------
def stroke(hx, hy, tx, ty, w, bow, n=30, pw=0.92):
    dx, dy = tx - hx, ty - hy
    L = math.hypot(dx, dy)
    ux, uy = dx / L, dy / L
    mx, my = (hx + tx) / 2, (hy + ty) / 2
    cx, cy = mx + 2 * bow * (-uy), my + 2 * bow * (ux)
    left, right = [], []
    for i in range(n + 1):
        t = i / n
        u = 1 - t
        x = u * u * hx + 2 * u * t * cx + t * t * tx
        y = u * u * hy + 2 * u * t * cy + t * t * ty
        dvx = 2 * u * (cx - hx) + 2 * t * (tx - cx)
        dvy = 2 * u * (cy - hy) + 2 * t * (ty - cy)
        m = math.hypot(dvx, dvy) or 1.0
        px, py = -dvy / m, dvx / m
        hw = w * (1 - t) ** pw / 2
        left.append((x + px * hw, y + py * hw))
        right.append((x - px * hw, y - py * hw))
    return left + right[::-1], (hx, hy), (tx, ty)


def dpath(pts, nd=2):
    return "M" + "L".join(f"{round(x, nd)} {round(y, nd)}" for x, y in pts) + "Z"


def svg_grad(gid, h, t, rev=False):
    c = SOFT if rev else SOFT[::-1]
    return (f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" '
            f'x1="{round(h[0], 2)}" y1="{round(h[1], 2)}" x2="{round(t[0], 2)}" y2="{round(t[1], 2)}">'
            f'<stop offset="0" stop-color="{c[0]}"/><stop offset=".5" stop-color="{c[1]}"/>'
            f'<stop offset="1" stop-color="{c[2]}"/></linearGradient>')


def collect(g):
    sts = []
    for k in ("v", "d", "s"):
        (hx, hy), (tx, ty), w, bow = g[k]
        sts.append(stroke(hx, hy, tx, ty, w, bow))
    return sts


def xform(sts, s, cx=50.0, cy=50.0):
    def f(p):
        return (cx + (p[0] - 50) * s, cy + (p[1] - 50) * s)
    return [( [f(p) for p in poly], f(h), f(t)) for poly, h, t in sts]


def max_r(sts, cx=50.0, cy=50.0):
    return max(math.hypot(p[0] - cx, p[1] - cy) for poly, _, _ in sts for p in poly)


def bbox(sts):
    xs = [p[0] for poly, _, _ in sts for p in poly]
    ys = [p[1] for poly, _, _ in sts for p in poly]
    return min(xs), max(xs), min(ys), max(ys)


def svg_markup(sts, bg=None, vb=(100, 100)):
    defs = "".join(svg_grad(f"g{i + 1}", h, t, rev=(i < 2)) for i, (_, h, t) in enumerate(sts))
    body = "".join(f'<path fill="url(#g{i + 1})" d="{dpath(poly)}"/>' for i, (poly, _, _) in enumerate(sts))
    rect = f'<rect width="{vb[0]}" height="{vb[1]}" fill="{bg}"/>' if bg else ""
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {vb[0]} {vb[1]}">'
            f'<defs>{defs}</defs>{rect}{body}</svg>')


def solid_markup(sts, color):
    """single-colour silhouette, no background (mirrors ic_launcher_monochrome.xml)"""
    body = "".join(f'<path fill="{color}" d="{dpath(poly)}"/>' for poly, _, _ in sts)
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">{body}</svg>'


# ---------- Android vector drawable emission ----------
def vector_head(w_dp, h_dp, vp_w, vp_h):
    return ['<?xml version="1.0" encoding="utf-8"?>',
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
            '    xmlns:aapt="http://schemas.android.com/aapt"',
            f'    android:width="{w_dp}dp" android:height="{h_dp}dp"',
            f'    android:viewportWidth="{vp_w}" android:viewportHeight="{vp_h}">']


def grad_path(d, h, t):
    return [f'    <path android:pathData="{d}">',
            '      <aapt:attr name="android:fillColor">',
            f'        <gradient android:type="linear" android:startX="{h[0]:.2f}" android:startY="{h[1]:.2f}" '
            f'android:endX="{t[0]:.2f}" android:endY="{t[1]:.2f}" '
            f'android:startColor="{SOFT[0]}" android:centerColor="{SOFT[1]}" android:endColor="{SOFT[2]}"/>',
            '      </aapt:attr>',
            '    </path>']


def solid_path(d, color):
    return [f'    <path android:pathData="{d}" android:fillColor="{color}"/>']


def write(rel, lines):
    p = os.path.join(RES, rel) if not os.path.isabs(rel) else rel
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")
    minidom.parse(p)                     # fails loudly on malformed XML
    print("  xml ", rel)
    return p


# ---------- PNG rendering via headless Edge ----------
def render(markup, size, out, size_h=None, round_mask=False, transparent_body=False, plain=False):
    """transparent_body: page background must stay alpha (round masks / transparent exports)
       plain: the .ico box itself carries no black background (mark floating on alpha)"""
    h = size_h or size
    cls = "ico" + (" round" if round_mask else "") + (" plain" if plain else "")
    html = (f'<!DOCTYPE html><html><head><meta charset="utf-8"><style>\n'
            f'html,body{{margin:0;padding:0;background:{"transparent" if transparent_body else BG}}}\n'
            f'.ico{{width:{size}px;height:{h}px;background:{BG};overflow:hidden}}\n'
            f'.ico.round{{border-radius:50%}}\n'
            f'.ico.plain{{background:transparent}}\n'
            f'.ico svg{{display:block;width:100%;height:100%}}\n'
            f'</style></head><body><div class="{cls}">{markup}</div></body></html>')
    page = os.path.join(TMP, "kino-render.html")
    os.makedirs(TMP, exist_ok=True)
    with open(page, "w", encoding="utf-8") as f:
        f.write(html)
    os.makedirs(os.path.dirname(out), exist_ok=True)
    if os.path.exists(out):
        os.remove(out)
    cmd = [EDGE, "--headless", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1"]
    if transparent_body:
        cmd.append("--default-background-color=00000000")
    cmd += [f"--window-size={size},{h}", f"--screenshot={out}", "file:///" + page.replace("\\", "/")]
    for attempt in (1, 2):
        subprocess.run(cmd, capture_output=True, timeout=90)
        if os.path.exists(out) and os.path.getsize(out) > 0:
            break
        if attempt == 1:
            time.sleep(1.5)
    if not os.path.exists(out) or os.path.getsize(out) == 0:
        raise RuntimeError(f"render failed: {out}")
    print("  png ", os.path.relpath(out, ROOT), f"{size}x{h}", os.path.getsize(out), "B")


def main():
    base = collect(M3)

    # --- adaptive foreground: fit the 66dp safe zone (1 unit = 1.08dp on the 108dp canvas)
    r0 = max_r(base)
    s_adapt = SAFE_R / (r0 * 1.08)
    fg = xform(base, s_adapt)
    assert max_r(fg) * 1.08 <= SAFE_R + 0.01, max_r(fg) * 1.08

    # --- legacy / export PNGs: content radius 40 of 50
    s_leg = LEGACY_R / r0
    leg = xform(base, s_leg)
    assert max_r(leg) <= LEGACY_R + 0.01, max_r(leg)

    # --- banner: mark 104dp tall, centred in 320x180
    x0, x1, y0, y1 = bbox(base)
    s_ban = BANNER_H / (y1 - y0)
    ban = xform(base, s_ban, cx=160, cy=90)
    bx0, bx1, by0, by1 = bbox(ban)
    assert bx0 > 0 and bx1 < 320 and by0 > 0 and by1 < 180, (bx0, bx1, by0, by1)

    print(f"unit max-r {r0:.1f} | adaptive x{s_adapt:.3f} -> {max_r(fg)*1.08:.1f}dp "
          f"| legacy x{s_leg:.3f} -> r{max_r(leg):.1f} | banner x{s_ban:.3f} -> {by1-by0:.0f}dp tall")

    ds_fg = [dpath(poly) for poly, _, _ in fg]
    ds_ban = [dpath(poly) for poly, _, _ in ban]

    # --- vector drawables
    write(os.path.join(RES, "drawable", "ic_launcher_foreground.xml"),
          vector_head(108, 108, 100, 100)
          + [ln for (d, (h, t)) in zip(ds_fg, [(h, t) for _, h, t in fg]) for ln in grad_path(d, h, t)]
          + ["</vector>"])
    write(os.path.join(RES, "drawable", "ic_launcher_background.xml"),
          vector_head(108, 108, 100, 100)
          + solid_path(dpath([(0, 0), (100, 0), (100, 100), (0, 100)]), BG)
          + ["</vector>"])
    write(os.path.join(RES, "drawable", "ic_launcher_monochrome.xml"),
          vector_head(108, 108, 100, 100)
          + [ln for d in ds_fg for ln in solid_path(d, MONO)]
          + ["</vector>"])
    adaptive = ['<?xml version="1.0" encoding="utf-8"?>',
                '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">',
                '    <background android:drawable="@drawable/ic_launcher_background" />',
                '    <foreground android:drawable="@drawable/ic_launcher_foreground" />',
                '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />',
                '</adaptive-icon>']
    write(os.path.join(RES, "mipmap-anydpi-v33", "ic_launcher.xml"), adaptive)
    write(os.path.join(RES, "mipmap-anydpi-v33", "ic_launcher_round.xml"), adaptive)
    write(os.path.join(RES, "drawable", "banner.xml"),
          vector_head(320, 180, 320, 180)
          + solid_path(dpath([(0, 0), (320, 0), (320, 180), (0, 180)]), BG)
          + [ln for (d, (h, t)) in zip(ds_ban, [(h, t) for _, h, t in ban]) for ln in grad_path(d, h, t)]
          + ["</vector>"])

    # --- in-app mark (Logo.kt): bbox-cropped viewport, so the drawable is exactly the mark
    mx0, mx1, my0, my1 = bbox(base)
    ink = xform(base, 1.0, cx=50 - mx0, cy=50 - my0)      # translate only, s=1
    ink_w, ink_h = round(mx1 - mx0, 2), round(my1 - my0, 2)
    ink_lines = []
    for poly, h, t in ink:
        ink_lines += grad_path(dpath(poly), h, t)
    write(os.path.join(RES, "drawable", "kino_mark.xml"),
          vector_head(ink_w, ink_h, ink_w, ink_h) + ink_lines + ["</vector>"])

    # --- PNGs
    print("rendering PNGs ...")
    mk = svg_markup(leg)
    render(svg_markup(base), 1024, os.path.join(PNG, "kino-1024.png"), transparent_body=True, plain=True)
    render(svg_markup(base, BG), 1024, os.path.join(PNG, "kino-1024-black.png"))
    for name, px in DENSITIES:
        for variant, rmask in (("ic_launcher", False), ("ic_launcher_round", True)):
            out = os.path.join(PNG, f"mipmap-{name}", f"{variant}.png")
            render(mk, px, out, round_mask=rmask, transparent_body=rmask)
            dst = os.path.join(RES, f"mipmap-{name}", f"{variant}.png")
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            shutil.copyfile(out, dst)
            print("  res ", f"mipmap-{name}/{variant}.png")

    # previews for the showcase page
    print("rendering previews ...")
    render(svg_markup(fg, BG), 512, os.path.join(PNG, "preview", "adaptive.png"),
           round_mask=True, transparent_body=True)
    render(solid_markup(fg, MONO), 512, os.path.join(PNG, "preview", "monochrome.png"),
           transparent_body=True, plain=True)
    render(svg_markup(ban, BG, vb=(320, 180)), 640, os.path.join(PNG, "preview", "banner.png"), size_h=360)

    # --- drop the old <bitmap> hack (same name as the new PNGs would collide)
    for rel in ("mipmap-mdpi/ic_launcher.xml", "mipmap-mdpi/ic_launcher_round.xml"):
        p = os.path.join(RES, rel)
        if os.path.exists(p):
            os.remove(p)
            print("  removed", rel)

    print("done")


if __name__ == "__main__":
    main()
