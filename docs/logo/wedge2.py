"""Wedge K: final-tune variants (spacing / flick length) + background tests.
M1 baseline | M2 flick +15% longer | M3 tighter joints (bottom tips + flick gap).
Backgrounds: dark bg uses SOFT gold, light bg uses DEEP gold for contrast.
"""
import math
import os

os.chdir(os.path.dirname(os.path.abspath(__file__)))   # paths below are relative to this script

SOFT = ("#C9A05F", "#E0B97C", "#F3E0B0")   # dark, mid, light  (for dark bg)
DEEP = ("#8F6220", "#C08A35", "#E6B45C")   # for light bg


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


def path(pts, nd=2):
    return "M" + "L".join(f"{round(x, nd)} {round(y, nd)}" for x, y in pts) + "Z"


def grad(gid, h, t, pal, rev=False):
    dark, mid, light = pal
    c = (dark, mid, light) if rev else (light, mid, dark)
    return (f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" '
            f'x1="{round(h[0],2)}" y1="{round(h[1],2)}" x2="{round(t[0],2)}" y2="{round(t[1],2)}">'
            f'<stop offset="0" stop-color="{c[0]}"/><stop offset=".5" stop-color="{c[1]}"/>'
            f'<stop offset="1" stop-color="{c[2]}"/></linearGradient>')


# geometry: (head, tip, width, bow)
M1 = dict(v=((32, 15.5), (35, 84.5), 11, 2.0),
          d=((60, 26), (37.5, 84), 14, 2.5),
          s=((72, 77), (57, 54), 9.5, 1.5))
M2 = dict(v=M1["v"], d=M1["d"],
          s=((73.5, 79), (56, 52.5), 9.5, 1.6))          # flick +15% longer
M3 = dict(v=((32, 15.5), (35.5, 84.3), 11, 2.0),
          d=((60, 26), (36.8, 84.2), 14, 2.5),
          s=((71, 76), (56.3, 53.3), 9.5, 1.5))          # tighter joints


def build(g, pal, bg=None):
    def _st(spec):
        (hx, hy), (tx, ty), w, bow = spec
        return stroke(hx, hy, tx, ty, w, bow)
    s1, h1, t1 = _st(g["v"])
    s2, h2, t2 = _st(g["d"])
    s3, h3, t3 = _st(g["s"])
    xs = [p[0] for poly in (s1, s2, s3) for p in poly]
    ys = [p[1] for poly in (s1, s2, s3) for p in poly]
    dx, dy = 50 - (min(xs) + max(xs)) / 2, 50 - (min(ys) + max(ys)) / 2
    def sh(poly, h, t):
        return ([(x + dx, y + dy) for x, y in poly], (h[0] + dx, h[1] + dy), (t[0] + dx, t[1] + dy))
    s1, h1, t1 = sh(s1, h1, t1)
    s2, h2, t2 = sh(s2, h2, t2)
    s3, h3, t3 = sh(s3, h3, t3)
    rect = f'  <rect width="100" height="100" fill="{bg}"/>\n' if bg else ""
    return f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" role="img" aria-label="Kino Brush Wedge K">
  <defs>
    {grad("g1", h1, t1, pal, rev=True)}
    {grad("g2", h2, t2, pal, rev=True)}
    {grad("g3", h3, t3, pal)}
  </defs>
{rect}  <path fill="url(#g1)" d="{path(s1)}"/>
  <path fill="url(#g2)" d="{path(s2)}"/>
  <path fill="url(#g3)" d="{path(s3)}"/>
</svg>
'''


# 1) final-tune variants (transparent, shown on dark stages)
for name, g in (("32-k-m1", M1), ("33-k-m2", M2), ("34-k-m3", M3)):
    open(f"v2/{name}.svg", "w", encoding="utf-8").write(build(g, SOFT))
    print(name, "written")

# 1b) FINAL: M3 + soft gold, transparent master + self-contained black version
open("v2/kino-final.svg", "w", encoding="utf-8").write(build(M3, SOFT))
open("v2/kino-final-black.svg", "w", encoding="utf-8").write(build(M3, SOFT, bg="#0A0A0B"))
print("kino-final.svg / kino-final-black.svg written")

# 2) background tests (FINAL M3 geometry, self-contained with bg rect)
BGS = (("40-bg-black", "#0A0A0B", SOFT, "黑"),
       ("41-bg-white", "#FFFFFF", DEEP, "白"),
       ("42-bg-navy", "#0E1628", SOFT, "深蓝"),
       ("43-bg-cream", "#F5F1E8", DEEP, "米白"),
       ("44-bg-maroon", "#1A0F0F", SOFT, "暗红"))
for name, bg, pal, _ in BGS:
    open(f"v2/{name}.svg", "w", encoding="utf-8").write(build(M3, pal, bg=bg))
    print(name, "written")
