# Draws tiers_plan.png: the four scale tiers and three aimed base discs with their casters' ranges over a starting
# settlement at true scale, for big_moves.md 2.6. Run: python3 -I tiers_plan.py OUT.png (PIL only)
# Geometry from the code: BaseLayout.java (walls HALF 24 :29, gates z -1..0 :74-91, roads :103-118, pen :214-226,
# farm :228-247, buildings :135/156/184/250-251, lots :253-258), BaseBuilder.java:50-57 (pads), the loaded edges of
# overlap.py part D, the walks of leave.py parts A-B, the shares of overlap.py parts B and E, LairRules.java:289 (a
# lair's ground, 28). Block (x, z) covers [x, x+1).
import math
import sys

from PIL import Image, ImageDraw, ImageFont

if len(sys.argv) < 2:
    sys.exit("usage: python3 -I tiers_plan.py OUT.png")
OUT = sys.argv[1]
S = 6
X0, X1 = -44, 124
Z0, Z1 = -80, 50
TOP = 52
LEG = 600
W = (X1 - X0) * S + LEG
H = max((Z1 - Z0) * S + TOP + 36, 980)
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONTB = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
fs = ImageFont.truetype(FONT, 12)
fm = ImageFont.truetype(FONT, 14)
fb = ImageFont.truetype(FONTB, 14)
ft = ImageFont.truetype(FONTB, 19)
img = Image.new("RGB", (W, H), (250, 250, 246))
d = ImageDraw.Draw(img, "RGBA")

RED, ORANGE, TEAL = (200, 30, 30), (215, 115, 0), (0, 130, 130)
BLUE, PURPLE, YARD, RANGE = (40, 90, 210), (130, 60, 200), (225, 130, 0), (30, 90, 200)


def px(x, z):
    return ((x - X0) * S, (z - Z0) * S + TOP)


def box(x1, z1, x2, z2, fill=None, outline=None, width=1):
    a, b = px(x1, z1), px(x2 + 1, z2 + 1)
    d.rectangle([a[0], a[1], b[0] - 1, b[1] - 1], fill=fill, outline=outline, width=width)


def ring(cx, cz, r, col, width, dot=False, n=160):
    for i in range(n):
        if dot and i % 2:
            continue
        a0, a1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        d.line([px(cx + r * math.cos(a0), cz + r * math.sin(a0)), px(cx + r * math.cos(a1), cz + r * math.sin(a1))],
               fill=col, width=width)


def disc(cx, cz, r, fill):
    a, b = px(cx - r, cz - r), px(cx + r, cz + r)
    d.ellipse([a[0], a[1], b[0], b[1]], fill=fill)


def dashed_rect(x1, z1, x2, z2, col, dash=10):
    corners = [px(x1, z1), px(x2, z1), px(x2, z2), px(x1, z2), px(x1, z1)]
    for p, q in zip(corners, corners[1:]):
        n = max(1, int(math.hypot(q[0] - p[0], q[1] - p[1]) // dash))
        for i in range(0, n, 2):
            t0, t1 = i / n, min(1, (i + 1) / n)
            d.line([(p[0] + (q[0] - p[0]) * t0, p[1] + (q[1] - p[1]) * t0),
                    (p[0] + (q[0] - p[0]) * t1, p[1] + (q[1] - p[1]) * t1)], fill=col, width=1)


def tag(x, z, text, font=fs, fill=(20, 20, 20), anchor="mm"):
    p = px(x, z)
    bb = d.textbbox(p, text, font=font, anchor=anchor)
    d.rectangle([bb[0] - 3, bb[1] - 2, bb[2] + 3, bb[3] + 2], fill=(255, 255, 255, 225))
    d.text(p, text, font=font, fill=fill, anchor=anchor)


def dot(x, z, r=0.9, col=(0, 0, 0)):
    a, b = px(x - r, z - r), px(x + r, z + r)
    d.ellipse([a[0], a[1], b[0], b[1]], fill=col)


def cross(x, z, col, r=1.4):
    d.line([px(x - r, z - r), px(x + r, z + r)], fill=col, width=3)
    d.line([px(x - r, z + r), px(x + r, z - r)], fill=col, width=3)


# ground: the levelled box and pads (BaseBuilder.java:50-57)
box(-25, -25, 25, 25, fill=(214, 232, 200))
box(-45, -7, -26, 7, fill=(205, 225, 190))
box(26, -4, 34, 4, fill=(205, 225, 190))
# the loaded edges from a settlement's centre (overlap.py part D)
dashed_rect(-58, -25, 78, 26, (90, 90, 90, 255))
dashed_rect(-90, -57, 110, 58, (150, 150, 150, 255))
tag(36.5, 28.2, "entity-ticking to z \u00b125 and x 78 (forced)", fs, (80, 80, 80), "lm")
tag(90, -59.6, "loaded at least to z -57 and x 110", fs, (120, 120, 120))
# the three base discs of 35 (L1): aimed at the centre, at the north wall's foot from outside, in the open field
disc(0.5, 0.5, 35, (220, 40, 40, 34))
disc(0.5, -24.5, 35, (230, 140, 0, 26))
disc(85.5, 5.5, 35, (0, 150, 150, 30))
ring(0.5, 0.5, 35, RED + (255,), 3)
ring(0.5, -24.5, 35, ORANGE + (255,), 3, dot=True)
ring(85.5, 5.5, 35, TEAL + (255,), 3)
# the settlement: roads, plaza, pen, farm, lots, roofed buildings, walls and gates
box(-23, -1, 23, 1, fill=(205, 180, 135))
box(0, -12, 0, -6, fill=(205, 180, 135))
box(0, 6, 0, 11, fill=(205, 180, 135))
box(-5, -5, 5, 5, fill=(185, 185, 185))
box(-20, 3, -10, 9, fill=(225, 205, 150), outline=(120, 90, 40))
box(8, 3, 22, 9, fill=(170, 200, 110), outline=(90, 120, 40))
for lx, lz in [(-20, -9), (14, -9), (-3, 13), (-11, 13), (5, 13)]:
    box(lx, lz, lx + 6, lz + 6, fill=(232, 220, 196), outline=(170, 150, 120))
for x1, z1, x2, z2 in [(-6, -21, 6, -13), (-21, -21, -12, -13), (12, -21, 21, -13), (-21, 12, -13, 20),
                       (13, 12, 21, 20)]:
    box(x1, z1, x2, z2, fill=(110, 80, 55), outline=(50, 35, 20))
for i in range(-24, 25):
    for x, z in [(i, -24), (i, 24), (-24, i), (24, i)]:
        box(x, z, x, z, fill=(150, 95, 40) if abs(x) == 24 and -1 <= z <= 0 else (70, 70, 78))
# today's tiers and a yard circle of 20 round a hero in the plaza (overlap.py part E: 52% of the walls box)
ring(0.5, 0.5, 8, BLUE + (255,), 2)
ring(0.5, 0.5, 16, PURPLE + (255,), 2)
ring(0.5, 0.5, 20, YARD + (255,), 3)
dot(0.5, 0.5, 0.8)
tag(0.5 + 8 * 0.71 + 1.0, 0.5 + 8 * 0.71 + 0.8, "personal 8", fb, BLUE)
tag(0.5 + 16 * 0.71 + 1.2, 0.5 + 16 * 0.71 + 0.6, "squad 16", fb, PURPLE)
tag(-8.5, -9.0, "yard 20 round a hero in the plaza: 52%", fb, (200, 110, 0))
# the worst yard cell's walk to a roof (leave.py part A): (0, -23), 24.1 blocks
box(0, -23, 0, -23, fill=(255, 220, 0), outline=(0, 0, 0), width=2)
d.line([px(*p) for p in [(0.5, -22.5), (-6.8, -22.5), (-7.2, -12.2), (0.5, -12.2)]], fill=(20, 20, 20), width=2)
tag(3.0, -29.0, "worst yard cell: 24.1 blocks to a roof, 5.3 s at a sprint", fs, anchor="lm")
# casters, their cast range of 24 (measured flat from the feet) and the thread to the aim
CASTERS = [((3.5, 20.5), (0.5, 0.5), RED, "caster in the south yard, 20 from the centre", (3.5, 23.6)),
           ((0.5, -48.5), (0.5, -24.5), ORANGE, "caster 24 out of the shut north wall", (0.5, -51.6)),
           ((62.5, 0.5), (85.5, 5.5), TEAL, "caster in the field", (62.5, 3.6))]
for (cx, cz), (ax, az), col, text, (tx, tz) in CASTERS:
    ring(cx, cz, 24, RANGE + (170,), 2, dot=True, n=120)
    d.line([px(cx, cz), px(ax, az)], fill=(255, 255, 255, 255), width=4)
    d.line([px(cx, cz), px(ax, az)], fill=col + (255,), width=2)
    cross(ax, az, col)
    dot(cx, cz, 1.1)
    tag(tx, tz, text, fs, col)
tag(-42.0, 42.5, "blue dotted: a caster's range of 24", fs, RANGE, "lm")
# the walk from the east gate post to the outside caster (leave.py part B): 59.9 blocks
d.line([px(*p) for p in [(22.5, 0.5), (25.5, -0.5), (25.5, -25.5), (0.5, -48.5)]], fill=(60, 60, 60, 200), width=2)
tag(24.0, -40.0, "east gate post to it: 59.9 blocks", fs, (60, 60, 60))
# disc labels
tag(-42.0, 39.5, "aimed at the centre: the whole base, corners too, and 11 past the walls", fb, RED, "lm")
tag(-2.0, -63.0, "aimed at the north wall's foot from outside: 64% of the base", fb, (190, 100, 0))
tag(85.5, -22.0, "aimed in the open field", fb, TEAL)
tag(108.0, 36.0, "past x 110 may be unloaded:", fs, (120, 120, 120))
tag(108.0, 38.4, "marks there are dropped (B14)", fs, (120, 120, 120))
# title, scale and north
d.text((12, 12), "Big moves: the scale tiers and the aimed base disc over a starting settlement "
       f"(1 block = {S} px, north up; PROPOSED)", font=ft, fill=(10, 10, 10))
sx, sy = px(-41, 46.5)
d.line([sx, sy, sx + 16 * S, sy], fill=(0, 0, 0), width=3)
d.text((sx, sy + 5), "16 blocks", font=fs, fill=(0, 0, 0))
nx, ny = px(-38, -74)
d.line([nx, ny + 26, nx, ny], fill=(0, 0, 0), width=2)
d.polygon([(nx - 5, ny + 6), (nx + 5, ny + 6), (nx, ny - 4)], fill=(0, 0, 0))
d.text((nx + 8, ny - 2), "N", font=fb, fill=(0, 0, 0))

# legend
lx, y = (X1 - X0) * S + 22, 60
d.text((lx, y), "Tier", font=fb, fill=(10, 10, 10))
d.text((lx + 150, y), "reach", font=fb, fill=(10, 10, 10))
d.text((lx + 390, y), "least wind-up", font=fb, fill=(10, 10, 10))
y += 26
for col, a, b, c in [(BLUE, "personal (today)", "8 round the hero or target", "the class's"),
                     (PURPLE, "squad (today)", "16; range 24", "the class's"),
                     (YARD, "yard (new)", "17-20 round the hero", "3.0 s"),
                     (RED, "base (new)", "a disc of 35, aimed within 24", "6.0 s")]:
    d.rectangle([lx, y + 3, lx + 14, y + 17], fill=col)
    d.text((lx + 22, y), a, font=fm, fill=(10, 10, 10))
    d.text((lx + 150, y), b, font=fm, fill=(10, 10, 10))
    d.text((lx + 390, y), c, font=fm, fill=(10, 10, 10))
    y += 24
y += 10
notes = [
    ("First damage: never before 8.0 s, the same for everyone.", fm),
    ("", fm),
    ("The aim (B3, B9)", fb),
    ("a block top the hero sees, at most 24 from its feet,", fm),
    ("measured flat; it stays on the ground in that range", fm),
    ("until the move ends. Inside the walls or in an open", fm),
    ("gateway it sees the centre; outside a shut wall only", fm),
    ("the wall's foot (sight.py).", fm),
    ("", fm),
    ("The origin (B5)", fb),
    ("sky: falls from a circle 24 over the plane; a roof", fm),
    ("shelters. ground: rises to the plane + rise (2-4);", fm),
    ("a roof does not shelter, standing above the level does.", fm),
    ("", fm),
    ("The warning (7.3, 7.4)", fb),
    ("the magic circle over the disc and a small one under", fm),
    ("the caster, joined by a thread; one ring lit and one", fm),
    ("pulse a second; no text.", fm),
    ("", fm),
    ("How often (B8)", fb),
    ("one base move a hero in 24000 ticks; no lock on a", fm),
    ("base: two heroes may strike one the same day.", fm),
    ("", fm),
    ("Stopping the caster (B6)", fb),
    ("kill, stun, push out of range, or 65% of its health", fm),
    ("before the first call (6.5-7 s). Inside at level 1:", fm),
    ("a garrison of nine or six archers do; in a gateway only", fm),
    ("guards at its post; outside: none in time.", fm),
]
for t, f in notes:
    d.text((lx, y), t, font=f, fill=(25, 25, 25))
    y += 20
# lair inset at 0.4 of the plan's scale: its ground (28) and a disc of 35 aimed at its hall
y += 8
d.text((lx, y), "A lair, at 0.4 of the plan's scale (overlap.py part C)", font=fb, fill=(10, 10, 10))
k = S * 0.4
cx, cy = lx + 110, y + 34 + 35 * k
r28, r35 = 28 * k, 35 * k
d.ellipse([cx - r35, cy - r35, cx + r35, cy + r35], fill=(220, 40, 40, 30), outline=RED, width=2)
d.ellipse([cx - r28, cy - r28, cx + r28, cy + r28], fill=(120, 100, 120, 40), outline=(90, 60, 90), width=2)
h = 7.5 * k
d.rectangle([cx - h, cy - h, cx + h, cy + h], fill=(120, 100, 120), outline=(60, 40, 60))
for i, t in enumerate(["its ground: a circle of 28", "a disc of 35 holds it for", "any aim within 7 of its",
                       "centre; nothing spares it"]):
    d.text((cx + r35 + 14, cy - 36 + i * 19), t, font=fm, fill=(40, 40, 40))
img.save(OUT, optimize=True)
print(OUT, img.size)
