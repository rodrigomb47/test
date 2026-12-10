"""The four scale tiers of big_moves.md drawn over a starting settlement at true scale (PIL only).

Geometry from the code at 0f03c90 (BaseLayout.java buildings 135/156/184/250-251, walls HALF 24 :29, gates :74-93;
alarm box HALF+4, FactionDirector.java:477; lair ground 28, LairRules.java:289). Block (x, z) covers [x, x+1).
Run: python3 -I tiers_plan.py OUT.png
"""
import math
import sys

from PIL import Image, ImageDraw, ImageFont

OUT = sys.argv[1] if len(sys.argv) > 1 else "tiers_plan.png"
S = 11
X0, X1 = -38, 40
Z0, Z1 = -38, 40
LEG = 600
W = (X1 - X0) * S + LEG
H = (Z1 - Z0) * S + 150
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONTB = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
fs = ImageFont.truetype(FONT, 13)
fm = ImageFont.truetype(FONT, 15)
fb = ImageFont.truetype(FONTB, 16)
ft = ImageFont.truetype(FONTB, 21)
img = Image.new("RGB", (W, H), (250, 250, 246))
d = ImageDraw.Draw(img, "RGBA")


def px(x, z):
    return ((x - X0) * S, (z - Z0) * S + 50)


def rect(x1, z1, x2, z2, fill=None, outline=None, width=1):
    a, b = px(x1, z1), px(x2 + 1, z2 + 1)
    d.rectangle([a[0], a[1], b[0] - 1, b[1] - 1], fill=fill, outline=outline, width=width)


def dashed(x1, z1, x2, z2, col, width=2, dash=9):
    a, b = px(x1, z1), px(x2 + 1, z2 + 1)
    pts = [(a[0], a[1]), (b[0], a[1]), (b[0], b[1]), (a[0], b[1]), (a[0], a[1])]
    for p, q in zip(pts, pts[1:]):
        n = int(math.hypot(q[0] - p[0], q[1] - p[1]) // dash)
        for i in range(0, n, 2):
            t0, t1 = i / n, min(1, (i + 1) / n)
            d.line([(p[0] + (q[0] - p[0]) * t0, p[1] + (q[1] - p[1]) * t0),
                    (p[0] + (q[0] - p[0]) * t1, p[1] + (q[1] - p[1]) * t1)], fill=col, width=width)


def label(x, z, text, font=fs, fill=(20, 20, 20), anchor="mm"):
    p = px(x, z)
    bb = d.textbbox(p, text, font=font, anchor=anchor)
    d.rectangle([bb[0] - 3, bb[1] - 2, bb[2] + 3, bb[3] + 2], fill=(255, 255, 255, 215))
    d.text(p, text, font=font, fill=fill, anchor=anchor)


def circle(cx, cz, r, col, width):
    a, b = px(cx - r, cz - r), px(cx + r, cz + r)
    d.ellipse([a[0], a[1], b[0], b[1]], outline=col, width=width)


# ground, yard and the base tier's area: the walls box (Chebyshev <= 24)
rect(-25, -25, 25, 25, fill=(214, 232, 200))
rect(-24, -24, 24, 24, fill=(220, 40, 40, 38))
# roads, pen, farm, lots (context only)
rect(-23, -1, 23, 1, fill=(205, 180, 135))
rect(-5, -5, 5, 5, fill=(185, 185, 185))
rect(-20, 3, -10, 9, fill=(225, 205, 150), outline=(120, 90, 40))
rect(8, 3, 22, 9, fill=(170, 200, 110), outline=(90, 120, 40))
for lx, lz in [(-20, -9), (14, -9), (-3, 13), (-11, 13), (5, 13)]:
    rect(lx, lz, lx + 6, lz + 6, fill=(232, 220, 196), outline=(170, 150, 120))
# roofed buildings = cover for a sky move
ROOF = (110, 80, 55)
for x1, z1, x2, z2, name in [(-6, -21, 6, -13, "station + heart"), (-21, -21, -12, -13, "storehouse"),
                             (12, -21, 21, -13, "workshop"), (-21, 12, -13, 20, "house"), (13, 12, 21, 20, "house")]:
    rect(x1, z1, x2, z2, fill=ROOF, outline=(50, 35, 20), width=2)
    label((x1 + x2 + 1) / 2, (z1 + z2 + 1) / 2, name + " (roof)", fs, fill=(60, 40, 20))
# walls ring and gates
for i in range(-24, 25):
    for x, z in [(i, -24), (i, 24), (-24, i), (24, i)]:
        rect(x, z, x, z, fill=(150, 95, 40) if abs(x) == 24 and -1 <= z <= 1 else (85, 85, 92))
label(-24.4, -26.6, "a base move's caster stands inside the walls box, on the ground", fs, (170, 20, 20), "lm")
def dotted_circle(cx, cz, r, col, width, n=72):
    for i in range(0, n, 2):
        a0, a1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        d.line([px(cx + r * math.cos(a0), cz + r * math.sin(a0)), px(cx + r * math.cos(a1), cz + r * math.sin(a1))],
               fill=col, width=width)


# tier circles round a hero at the centre point (0.5, 0.5)
C = 0.5
for r, col, w in [(8, (40, 90, 210, 255), 3), (16, (130, 60, 200, 255), 3)]:
    circle(C, C, r, col, w)
# a yard circle of 24 from the plaza: 75% of the box, refused (dotted)
dotted_circle(C, C, 24, (225, 130, 0, 255), 3)
# a yard circle of 17 at the east gate (24.5, 0.5): 19% of the box, allowed
GX = 24.5
circle(GX, C, 17, (225, 130, 0, 255), 4)
d.ellipse([px(GX - 0.45, C - 0.45)[0], px(GX - 0.45, C - 0.45)[1], px(GX + 0.45, C + 0.45)[0],
           px(GX + 0.45, C + 0.45)[1]], fill=(0, 0, 0))
label(GX + 0.2, C + 2.6, "hero at the gate", fs)
label(GX + 6.5, C - 13.2, "yard 17 at the gate:", fb, (200, 110, 0))
label(GX + 6.5, C - 11.4, "19% of the base, allowed", fs, (200, 110, 0))
d.ellipse([px(0.05, 0.05)[0], px(0.05, 0.05)[1], px(0.95, 0.95)[0], px(0.95, 0.95)[1]], fill=(0, 0, 0))
label(C, 2.2, "hero", fs)
label(C + 8 * 0.71 + 0.2, C - 8 * 0.71, "personal 8", fb, (40, 90, 210))
label(C + 16 * 0.71 + 1.5, C - 16 * 0.71 - 0.3, "squad 16", fb, (130, 60, 200))
label(-14.5, 10.9, "yard 24 from the plaza (dotted):", fb, (210, 120, 0))
label(-14.5, 12.7, "75% of the base, refused", fs, (210, 120, 0))
label(-12.5, 26.8, "base: the walls box 49 x 49, its corners 34.7 from the centre", fb, (190, 20, 20))
# worst open yard cell to a covered cell (leave.py): (0,-23), 24.1 blocks
rect(0, -23, 0, -23, fill=(255, 220, 0), outline=(0, 0, 0), width=2)
path = [(0.5, -22.5), (-6.8, -22.5), (-7.2, -12.2), (0.5, -12.2)]
d.line([px(*p) for p in path], fill=(20, 20, 20), width=3)
label(9.5, -24.9 + 0.2, "worst yard cell: 24.1 blocks to a roof, 4.3 s at a sprint", fs, (20, 20, 20))

# title, scale, north
d.text((14, 12), "Big moves: the four scale tiers over a starting settlement (1 block = %d px, north up)" % S,
       font=ft, fill=(10, 10, 10))
sx, sy = px(-36, 37.5)
d.line([sx, sy, sx + 16 * S, sy], fill=(0, 0, 0), width=3)
d.text((sx, sy + 6), "16 blocks", font=fs, fill=(0, 0, 0))

# legend
lx = (X1 - X0) * S + 24
y = 60
d.text((lx, y), "Tier (PROPOSED)       reach             min wind-up", font=fb, fill=(10, 10, 10))
y += 28
rows = [
    ((40, 90, 210), "personal (today)", "8 round hero/target", "class (0.4-1.5 s)"),
    ((130, 60, 200), "squad (today)", "16; range 24", "class (0.4-1.5 s)"),
    ((225, 130, 0), "yard (new)", "17-24 round the hero", "3.0 s"),
    ((210, 30, 30), "base (new)", "one whole base", "6.0 s"),
]
for col, a, b, c in rows:
    d.rectangle([lx, y + 3, lx + 16, y + 17], fill=col)
    d.text((lx + 24, y), a, font=fm, fill=(10, 10, 10))
    d.text((lx + 200, y), b, font=fm, fill=(10, 10, 10))
    d.text((lx + 400, y), c, font=fm, fill=(10, 10, 10))
    y += 26
y += 12
notes = [
    "Base tier area, by where the caster stands:",
    "  settlement: the walls box (Chebyshev <= 24, walls included)",
    "  lair: its ground, a circle of 28 (waits for lair cover)",
    "  no base in reach: a circle of 25-35 round the hero",
    "A yard move over more than a quarter of a base: refused.",
    "",
    "A move that roofs stop (cover: sky):",
    "  first damage >= 8.0 s after the warning starts",
    "  = worst walk 5.6 s + reaction 1.0 s + margin 1.4 s;",
    "  NPCs sprint to cover: worst 1.0 + 4.3 = 5.3 s",
    "  roofed buildings (brown) and the gate lintels are cover",
    "",
    "Warning anchored on the AREA, not the hero:",
    "  text line to players inside + 16 (always on)",
    "  ground outline, marks, sky wheel, cue range 96, alarm",
    "",
    "Caster: on the ground, inside the base, in reach.",
    "Guards that see or reach it go at it. A stun, death,",
    "being pushed out, or 65% of its health in damage",
    "before the first call (6.5-7 s) stops the move.",
]
for t in notes:
    d.text((lx, y), t, font=fm, fill=(30, 30, 30))
    y += 22
# lair inset: the ground circle 28 at the same scale
y += 14
d.text((lx, y), "Lair, drawn at 0.4 of the plan's scale: ground circle 28", font=fb, fill=(10, 10, 10))
r = 28 * S * 0.4
cx, cy = lx + 140, y + 30 + r
d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(220, 40, 40, 38), outline=(210, 30, 30), width=3)
h = 7.5 * S * 0.4
d.rectangle([cx - h, cy - h, cx + h, cy + h], fill=(120, 100, 120), outline=(60, 40, 60))
d.text((cx + r + 10, cy - 8), "hall (half 7)", font=fs, fill=(40, 40, 40))
img.save(OUT)
print(OUT, img.size)
