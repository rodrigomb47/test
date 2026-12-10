# Makes the magic circle's sketches (countdown strip, shatter, world view, GIF, video frames, readability, atlas,
# glyph check) for big_moves.md 7.3. Run: python3 -I magic_circle.py OUT_DIR WORK_DIR [FONT_REF_DIR]
# Magic circle sketch for big moves (big_moves.md L5): glyphs, atlas, countdown frames, GIF and in-world views.
#
# A preview for the owner, not the built effect: every image says "sketch, not the in-game effect". The circle is made
# the way the build would make it: a seeded alphabet of procedural glyphs baked into one texture atlas (white on
# transparent, tinted per element), glyph rings laid on concentric bands, a star polygon layer and a centre seal. The
# preview mimics the client's drawing: each band is a ring strip that rotates on its own, lights by its own colour,
# over a dark alpha underlay (so it reads by day) with an additive glow (so it reads by night).
#
import math
import os
import sys

# numbers.py beside this script would shadow the standard library's numbers module, which numpy imports
sys.path[:] = [p for p in sys.path if os.path.abspath(p or ".") != os.path.dirname(os.path.abspath(__file__))]

import numpy as np  # noqa: E402
from PIL import Image, ImageDraw, ImageFont

OUT = WORK = None    # set by main() from the arguments
SEED = 20261210
LABEL = "sketch, not the in-game effect"
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONT_B = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
MCRES = None        # FONT_REF_DIR: the game's ascii_sga.png and asciillager.png, a scratch copy outside the repo

# ---------------------------------------------------------------- world facts used by the sketch (PROPOSED values)
R_BLOCKS = 35.0     # the base-tier disc (L1)
SKY_H = 24.0        # sky circle height above the aim's ground (visibility.py)
RISE = 3.0          # ground origin: the spell level above the circle's plane, an EXAMPLE for the drawing only
T_HIT = 8.0         # seconds from the circle's appearance to the first damage (the tier's least, 2.4 / L7)
CASTER = (3.0, 20.0)  # the caster stands in the south yard, 20.2 from the aim point (L2: within 24)
WALL_HALF = 24      # BaseLayout: 49 x 49 walls, 5 high (structure/BaseLayout.java:25, :59)
BUILDINGS = [(-6, -21, 6, -13), (-21, -21, -12, -13), (12, -21, 21, -13), (-21, 12, -13, 20), (13, 12, 21, 20)]

# element -> (core colour, backing colour); the core is drawn additively, the backing with alpha (PROPOSED)
ELEMENTS = {
    "physical": ((232, 238, 246), (34, 40, 52)),
    "fire": ((255, 176, 90), (74, 20, 0)),
    "frost": ((140, 226, 255), (6, 38, 66)),
    "shock": ((186, 182, 255), (26, 16, 86)),
    "venom": ((150, 255, 100), (16, 56, 8)),
    "blight": ((255, 150, 176), (66, 6, 24)),
    "arcane": ((236, 160, 255), (58, 10, 80)),
    "radiant": ((255, 222, 110), (76, 52, 0)),
}

# ---------------------------------------------------------------- glyphs
CELL = 64
SS = 4  # glyphs are drawn at 4x and reduced


def _stroke_pts(kind, rng, start, cell=1.0):
    """A stroke as a polyline in cell units [0, 1], starting at start."""
    x0, y0 = start
    if kind == "line":
        for _ in range(20):
            ang = rng.choice([0, 45, 90, 135, 180, 225, 270, 315]) + rng.uniform(-12, 12)
            ln = rng.uniform(0.22, 0.5)
            x1, y1 = x0 + ln * math.cos(math.radians(ang)), y0 + ln * math.sin(math.radians(ang))
            if 0.12 <= x1 <= 0.88 and 0.1 <= y1 <= 0.9:
                return [(x0, y0), (x1, y1)]
        return None
    if kind == "hook":
        p = _stroke_pts("line", rng, start)
        if p is None:
            return None
        (xa, ya), (xb, yb) = p
        dx, dy = xb - xa, yb - ya
        ln = math.hypot(dx, dy)
        s = rng.choice([-1, 1])
        hx, hy = xb - s * dy / ln * 0.14, yb + s * dx / ln * 0.14
        if not (0.08 <= hx <= 0.92 and 0.06 <= hy <= 0.94):
            return None
        return [(xa, ya), (xb, yb), (hx, hy)]
    if kind == "arc":
        rad = rng.uniform(0.11, 0.24)
        a0 = rng.uniform(0, 2 * math.pi)
        cx, cy = x0 - rad * math.cos(a0), y0 - rad * math.sin(a0)
        sweep = rng.uniform(1.6, 3.6) * rng.choice([-1, 1])
        pts = [(cx + rad * math.cos(a0 + sweep * i / 16), cy + rad * math.sin(a0 + sweep * i / 16)) for i in range(17)]
        if all(0.08 <= x <= 0.92 and 0.06 <= y <= 0.94 for x, y in pts):
            return pts
        return None
    if kind == "loop":
        rad = rng.uniform(0.06, 0.09)
        a0 = rng.uniform(0, 2 * math.pi)
        cx, cy = x0 + rad * math.cos(a0), y0 + rad * math.sin(a0)
        pts = [(cx + rad * math.cos(a0 + math.pi + 2 * math.pi * i / 16), cy + rad * math.sin(a0 + math.pi + 2 * math.pi * i / 16))
               for i in range(17)]
        if all(0.06 <= x <= 0.94 and 0.05 <= y <= 0.95 for x, y in pts):
            return pts
        return None
    return None


def _point_on(strokes, rng):
    s = strokes[rng.integers(len(strokes))]
    i = rng.integers(len(s))
    return s[i]


def make_glyph(rng):
    """One procedural glyph: a spine, two or three strokes that start on it, and maybe a dot. Not a letter of any
    script: strokes come from a random generator and every glyph is checked against real scripts (glyph_check)."""
    for _ in range(200):
        # spine: top to bottom, bent once
        xs = rng.uniform(0.3, 0.7)
        xe = np.clip(xs + rng.uniform(-0.25, 0.25), 0.2, 0.8)
        ys, ye = rng.uniform(0.1, 0.22), rng.uniform(0.78, 0.9)
        mid = ((xs + xe) / 2 + rng.uniform(-0.15, 0.15), (ys + ye) / 2 + rng.uniform(-0.1, 0.1))
        strokes = [[(xs, ys), mid, (xe, ye)]]
        kinds = list(rng.choice(["line", "hook", "arc", "line", "arc"], size=rng.integers(2, 4)))
        if not any(k in ("arc", "loop") for k in kinds):
            kinds[0] = "arc"
        ok = True
        for k in kinds:
            p = None
            for _ in range(12):
                p = _stroke_pts(k, rng, _point_on(strokes, rng))
                if p:
                    break
            if not p:
                ok = False
                break
            strokes.append(p)
        if not ok:
            continue
        if rng.random() < 0.5:
            p = _stroke_pts("loop", rng, strokes[-1][-1])
            if p:
                strokes.append(p)
        dot = None
        if rng.random() < 0.45:
            dot = (rng.uniform(0.18, 0.82), rng.uniform(0.12, 0.88))
        img = Image.new("L", (CELL * SS, CELL * SS), 0)
        d = ImageDraw.Draw(img)
        w = int(0.066 * CELL * SS)
        for s in strokes:
            pts = [(x * CELL * SS, y * CELL * SS) for x, y in s]
            d.line(pts, fill=255, width=w, joint="curve")
            for x, y in (pts[0], pts[-1]):
                d.ellipse([x - w / 2, y - w / 2, x + w / 2, y + w / 2], fill=255)
        if dot:
            x, y = dot[0] * CELL * SS, dot[1] * CELL * SS
            d.ellipse([x - w * 0.8, y - w * 0.8, x + w * 0.8, y + w * 0.8], fill=255)
        g = np.asarray(img.resize((CELL, CELL), Image.LANCZOS), dtype=np.float32) / 255
        ink = g.mean()
        if 0.07 <= ink <= 0.24:
            return g
    raise RuntimeError("no glyph")


def _norm(a, size=24):
    """Crop to ink, pad square, resize, blur, zero-mean unit-norm: the comparison form of a glyph or a letter."""
    a = np.asarray(a, dtype=np.float32)
    ys, xs = np.nonzero(a > 0.2 * a.max())
    if len(xs) == 0:
        return None
    a = a[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    h, w = a.shape
    s = max(h, w)
    pad = np.zeros((s, s), np.float32)
    pad[(s - h) // 2:(s - h) // 2 + h, (s - w) // 2:(s - w) // 2 + w] = a
    im = Image.fromarray((pad / pad.max() * 255).astype(np.uint8)).resize((size, size), Image.BILINEAR)
    from PIL import ImageFilter
    im = im.filter(ImageFilter.GaussianBlur(0.7))
    v = np.asarray(im, dtype=np.float32).ravel()
    v -= v.mean()
    n = np.linalg.norm(v)
    return v / n if n > 0 else None


def _font_chars(path, chars, px=96):
    f = ImageFont.truetype(path, px)
    out = {}
    for c in chars:
        m = f.getmask(c)
        if m.getbbox() is None:
            continue
        a = np.asarray(m, dtype=np.float32).reshape(m.size[1], m.size[0])
        v = _norm(a)
        if v is not None:
            out[c] = v
    return out


def _bitmap_cells(path, rows):
    if path is None or not os.path.exists(path):
        return {}
    im = np.asarray(Image.open(path).convert("RGBA"))[..., 3].astype(np.float32)
    out = {}
    for r in rows:
        for c in range(16):
            cell = im[r * 8:(r + 1) * 8, c * 8:(c + 1) * 8]
            if cell.max() > 0:
                big = np.kron(cell, np.ones((8, 8), np.float32))
                v = _norm(big)
                if v is not None:
                    out[f"{os.path.basename(path)}:{r},{c}"] = v
    return out


def reference_scripts():
    """Letters of real scripts (system fonts: DejaVu Sans, FreeSans, FreeMono, IPAGothic) and the game's two alternate
    fonts (ascii_sga.png, asciillager.png, extracted from the NeoForge client-resources jar into FONT_REF_DIR,
    a scratch copy that must never go into the repo). Compared in memory; no reference glyph is written to any
    output. Without those files the check has fewer references and the alphabet changes (the generator's rejections
    move), so record which were found (glyph_check.txt lists the counts)."""
    dv = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    fs = "/usr/share/fonts/truetype/freefont/FreeSans.ttf"
    fm = "/usr/share/fonts/truetype/freefont/FreeMono.ttf"
    jp = "/usr/share/fonts/truetype/fonts-japanese-gothic.ttf"
    latin = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    greek = "".join(chr(c) for c in range(0x391, 0x3AA) if c != 0x3A2) + "".join(chr(c) for c in range(0x3B1, 0x3CA))
    cyr = "".join(chr(c) for c in range(0x410, 0x450))
    kana = "".join(chr(c) for c in range(0x3041, 0x3097)) + "".join(chr(c) for c in range(0x30A1, 0x30FB))
    runic = "".join(chr(c) for c in range(0x16A0, 0x16F1))
    sets = {
        "Latin": _font_chars(dv, latin), "Greek": _font_chars(dv, greek), "Cyrillic": _font_chars(dv, cyr),
        "kana": _font_chars(jp, kana), "runic": _font_chars(fm, runic),
        "game alt font (enchanting table)": _bitmap_cells(MCRES and os.path.join(MCRES, "ascii_sga.png"), range(4, 8)),
        "game illager font": _bitmap_cells(MCRES and os.path.join(MCRES, "asciillager.png"), range(0, 5)),
    }
    # calibration: the same Latin letter in another font
    other = _font_chars(fs, latin)
    same = sorted(float(sets["Latin"][c] @ other[c]) for c in latin if c in other and c in sets["Latin"])
    return sets, same


def make_alphabet(n, rng, refs, threshold):
    glyphs, vecs, rejected_dup, rejected_script = [], [], 0, 0
    allref = [(name, k, v) for name, s in refs.items() for k, v in s.items()]
    refmat = np.stack([v for _, _, v in allref])
    best = []
    while len(glyphs) < n:
        g = make_glyph(rng)
        v = _norm(g)
        if v is None:
            continue
        if vecs and max(float(v @ u) for u in vecs) > 0.86:
            rejected_dup += 1
            continue
        sc = refmat @ v
        i = int(np.argmax(sc))
        if sc[i] > threshold:
            rejected_script += 1
            continue
        glyphs.append(g)
        vecs.append(v)
        best.append((float(sc[i]), allref[i][0], allref[i][1]))
    return glyphs, best, rejected_dup, rejected_script


# atlas layout: 16 x 16 cells of 64 px; cells 0-223 glyphs, row 14 the line and mark cells
SEP_DOT, SEP_DIAMOND, LINE_THIN, LINE_MED, LINE_GLOW, NODE_RING, SOFT_DISC, TICK = range(224, 232)


def special_cells():
    yy, xx = np.mgrid[0:CELL, 0:CELL].astype(np.float32) + 0.5
    c = CELL / 2
    cells = {}
    cells[SEP_DOT] = np.clip(1.6 - np.hypot(xx - c, yy - c) / 5.0, 0, 1)
    cells[SEP_DIAMOND] = np.clip(1.5 - (np.abs(xx - c) + np.abs(yy - c)) / 9.0, 0, 1) * \
        (1 - np.clip(1.5 - (np.abs(xx - c) + np.abs(yy - c)) / 5.0, 0, 1))
    cells[LINE_THIN] = np.clip(1.5 - np.abs(yy - c) / 1.5, 0, 1)
    cells[LINE_MED] = np.clip(1.5 - np.abs(yy - c) / 3.5, 0, 1)
    cells[LINE_GLOW] = np.exp(-((yy - c) / 12.0) ** 2)
    r = np.hypot(xx - c, yy - c)
    cells[NODE_RING] = np.clip(1.5 - np.abs(r - 24) / 2.2, 0, 1)
    cells[SOFT_DISC] = np.clip(1 - r / 31, 0, 1) ** 1.5
    cells[TICK] = np.clip(1.5 - np.abs(xx - c) / 2.0, 0, 1) * (yy > 8) * (yy < 56)
    return cells


def band_cell(g):
    """A glyph as the atlas stores it: scaled to 50 px in the middle of its 64 px cell, with the band's two border
    lines baked in at the top and bottom, so a band is drawn as one quad per cell and its borders join up."""
    im = Image.fromarray((np.clip(g, 0, 1) * 255).astype(np.uint8)).resize((50, 50), Image.LANCZOS)
    cell = np.zeros((CELL, CELL), np.float32)
    cell[7:57, 7:57] = np.asarray(im, np.float32) / 255
    yy = np.arange(CELL, dtype=np.float32)[:, None] + 0.5
    for yb in (2.5, 61.5):
        cell = np.maximum(cell, np.clip(1.4 - np.abs(yy - yb) / 1.0, 0, 1) * np.ones((1, CELL), np.float32))
    return cell


def build_atlas(glyphs):
    a = np.zeros((16 * CELL, 16 * CELL), np.float32)
    for i, g in enumerate(glyphs[:224]):
        r, c = divmod(i, 16)
        a[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL] = band_cell(g)
    for i, g in special_cells().items():
        r, c = divmod(i, 16)
        a[r * CELL:(r + 1) * CELL, c * CELL:(c + 1) * CELL] = g
    rgba = np.zeros((16 * CELL, 16 * CELL, 4), np.uint8)
    rgba[..., :3] = 255
    rgba[..., 3] = (np.clip(a, 0, 1) * 255).astype(np.uint8)
    return a, Image.fromarray(rgba, "RGBA")


# ---------------------------------------------------------------- the circle in polar form
NR, NT, RMAX = 480, 3072, 1.06


def r_row(r):
    return int(round(r / RMAX * NR))


STARS = [(7, 2), (8, 3), (9, 2), (10, 3), (12, 5)]   # star polygons {n/k} the generator may pick
SEALS = [(7, 3), (9, 4), (11, 4), (11, 3)]          # small star of the centre seal


class Circle:
    """One hero's circle: its bands (outer group, star layer, inner group, seal), all in polar layers."""

    def __init__(self, seed, glyphs, n_rings=8, star=None, seal=None):
        rng = np.random.default_rng([SEED, seed])
        self.n = n_rings
        self.star = star or STARS[rng.integers(len(STARS))]
        self.seal = seal or SEALS[rng.integers(len(SEALS))]
        n_out = (n_rings + 1) // 2
        n_in = n_rings - n_out
        bands = []
        outer = np.linspace(0.93, 0.735, n_out) if n_out > 1 else [0.93]
        for rm in outer:
            bands.append((rm - 0.025, rm + 0.025))
        inner = np.linspace(0.31, 0.13, n_in) if n_in > 1 else [0.25]
        for rm in inner:
            bands.append((rm - 0.02, rm + 0.02))
        self.bands = bands  # band 0 outermost
        self.layers = []    # (kind, band index or None, row0, ink (h, NT))
        self.dirs = []
        for b, (r0, r1) in enumerate(bands):
            self.layers.append(("band", b) + self._band_layer(r0, r1, glyphs, rng))
            self.dirs.append(1 if b % 2 == 0 else -1)
        self.layers.append(("rim", None) + self._rim_layer())
        self.layers.append(("star", None) + self._cart_layer(self._draw_star, 0.33, 0.72))
        self.layers.append(("orbit", None) + self._orbit_layer(0.52, rng))
        self.layers.append(("seal", None) + self._cart_layer(self._draw_seal, 0.0, 0.105))

    # -- bands: glyph cells laid isotropically along a strip, then stretched to NT (as the annulus maps the strip)
    def _band_layer(self, r0, r1, glyphs, rng):
        rm, w = (r0 + r1) / 2, r1 - r0
        n_cells = max(8, int(round(2 * math.pi * rm / w)))
        seq = []
        while len(seq) < n_cells:
            word = list(rng.integers(0, len(glyphs), size=rng.integers(3, 7)))
            seq += word + [-1]
        seq = seq[:n_cells]
        strip = np.zeros((CELL, n_cells * CELL), np.float32)
        sep = band_cell(special_cells()[SEP_DOT])
        cells = {}
        for i, gi in enumerate(seq):
            if gi not in cells:
                cells[gi] = band_cell(glyphs[gi]) if gi >= 0 else sep
            strip[:, i * CELL:(i + 1) * CELL] = cells[gi]
        i0, i1 = r_row(r0), r_row(r1)
        h = i1 - i0
        im = Image.fromarray((strip * 255).astype(np.uint8)).resize((NT, h), Image.BILINEAR)
        ink = np.asarray(im, np.float32)[::-1] / 255  # row 0 = inner edge
        return i0, ink.astype(np.float32)

    def _rim_layer(self):
        i0, i1 = r_row(0.955), r_row(1.02)
        rr = (np.arange(i0, i1) + 0.5) / NR * RMAX
        ink = np.zeros((i1 - i0, NT), np.float32)
        for rb, wd in ((1.0, 0.0045), (0.975, 0.0022), (0.962, 0.0015)):
            ink = np.maximum(ink, np.clip(1.4 - np.abs(rr - rb)[:, None] / wd, 0, 1))
        th = np.arange(NT)
        for k in range(144):
            c = int(k * NT / 144)
            long_ = k % 6 == 0
            rows = (rr > (0.964 if long_ else 0.977)) & (rr < 0.998)
            for dc in (-1, 0, 1):
                ink[rows, (c + dc) % NT] = np.maximum(ink[rows, (c + dc) % NT], 1.0 if dc == 0 else 0.45)
        del th
        return i0, ink

    def _orbit_layer(self, rm, rng):
        i0, i1 = r_row(rm - 0.02), r_row(rm + 0.02)
        rr = (np.arange(i0, i1) + 0.5) / NR * RMAX
        ink = np.zeros((i1 - i0, NT), np.float32)
        ink = np.maximum(ink, np.clip(1.3 - np.abs(rr - rm)[:, None] / 0.0016, 0, 1) * 0.55)
        n = 36
        for k in range(n):
            c = (k + 0.5) * NT / n
            th = np.arange(NT)
            dth = np.minimum(np.abs(th - c), NT - np.abs(th - c)) / NT * 2 * math.pi * rm
            d = np.hypot(dth[None, :], (rr - rm)[:, None])
            ink = np.maximum(ink, np.clip(1.4 - d / 0.007, 0, 1))
        return i0, ink

    def _cart_layer(self, draw_fn, rin, rout):
        S = 1600
        img = Image.new("L", (S, S), 0)
        draw_fn(ImageDraw.Draw(img), S)
        a = np.asarray(img, np.float32) / 255
        i0, i1 = r_row(rin), r_row(rout)
        rr = (np.arange(i0, i1) + 0.5) / NR * RMAX
        th = (np.arange(NT) + 0.5) / NT * 2 * math.pi
        x = (rr[:, None] * np.cos(th)[None, :] / RMAX * 0.5 + 0.5) * (S - 1)
        y = (rr[:, None] * np.sin(th)[None, :] / RMAX * 0.5 + 0.5) * (S - 1)
        x0, y0 = np.floor(x).astype(int), np.floor(y).astype(int)
        fx, fy = x - x0, y - y0
        x1, y1 = np.clip(x0 + 1, 0, S - 1), np.clip(y0 + 1, 0, S - 1)
        ink = (a[y0, x0] * (1 - fx) * (1 - fy) + a[y0, x1] * fx * (1 - fy) + a[y1, x0] * (1 - fx) * fy
               + a[y1, x1] * fx * fy)
        return i0, ink.astype(np.float32)

    def _to_px(self, S, x, y):
        return ((x / RMAX * 0.5 + 0.5) * S, (y / RMAX * 0.5 + 0.5) * S)

    def _circle(self, d, S, r, w):
        c = S / 2
        rp = r / RMAX * 0.5 * S
        d.ellipse([c - rp, c - rp, c + rp, c + rp], outline=255, width=max(1, int(w * S / 2 / RMAX)))

    def _poly(self, d, S, pts, w, closed=True):
        p = [self._to_px(S, x, y) for x, y in pts]
        if closed:
            p.append(p[0])
        d.line(p, fill=255, width=max(1, int(w * S / 2 / RMAX)), joint="curve")

    def _draw_star(self, d, S):
        n, k = self.star
        rs = 0.69
        self._circle(d, S, rs, 0.006)
        self._circle(d, S, rs - 0.014, 0.0025)
        pts = [(rs * math.cos(2 * math.pi * i / n - math.pi / 2), rs * math.sin(2 * math.pi * i / n - math.pi / 2))
               for i in range(n)]
        g = math.gcd(n, k)
        for s in range(g):
            order = [pts[(s + i * k) % n] for i in range(n // g)]
            self._poly(d, S, order, 0.007)
        rin = rs * math.cos(math.pi * k / n) / math.cos(math.pi * (k - 1) / n)
        inner = [(rin * math.cos(2 * math.pi * (i + 0.5) / n - math.pi / 2),
                  rin * math.sin(2 * math.pi * (i + 0.5) / n - math.pi / 2)) for i in range(n)]
        self._poly(d, S, inner, 0.004)
        self._circle(d, S, 0.345, 0.004)
        for x, y in pts:
            cx, cy = self._to_px(S, x, y)
            rp = 0.03 / RMAX * 0.5 * S
            d.ellipse([cx - rp, cy - rp, cx + rp, cy + rp], outline=255, width=max(1, int(0.004 * S / 2 / RMAX)))
            rp2 = 0.009 / RMAX * 0.5 * S
            d.ellipse([cx - rp2, cy - rp2, cx + rp2, cy + rp2], fill=255)

    def _draw_seal(self, d, S):
        n, k = self.seal
        self._circle(d, S, 0.095, 0.005)
        self._circle(d, S, 0.083, 0.002)
        rs = 0.078
        pts = [(rs * math.cos(2 * math.pi * i / n), rs * math.sin(2 * math.pi * i / n)) for i in range(n)]
        g = math.gcd(n, k)
        for s in range(g):
            self._poly(d, S, [pts[(s + i * k) % n] for i in range(n // g)], 0.004)
        cx, cy = self._to_px(S, 0, 0)
        rp = 0.018 / RMAX * 0.5 * S
        d.ellipse([cx - rp, cy - rp, cx + rp, cy + rp], fill=255)


# ---------------------------------------------------------------- the countdown
def light_times(n, T):
    """Ring j (in lighting order) lights at T - (n - j): counted back from the first hit, so the last ring always
    lights one second before it; a ring whose time falls before 0 lights at 0."""
    return [max(0.0, T - (n - j)) for j in range(n)]


def angle_of(t, r):
    """Rotation of a band at radius r (units of R): rim speed 1.2 blocks/s rising to 7.2 at the hit."""
    tt = min(t, T_HIT)
    s = 1.2 * tt + 6.0 * tt ** 3 / (3 * T_HIT ** 2)
    if t > T_HIT:
        s += 7.2 * (t - T_HIT) * 0.3
    return s / (r * R_BLOCKS)


def canvas_at(c, t, origin, t_int=None):
    """The circle's ink at time t (polar, NR x NT) and the state numbers the compositor needs."""
    T = T_HIT
    n = c.n
    order = list(range(n)) if origin == "sky" else list(range(n))[::-1]   # sky: outer first; ground: inner first
    lt = light_times(n, T)
    when = {b: lt[j] for j, b in enumerate(order)}
    tt = t if t_int is None else min(t, t_int)       # rotation freezes at an interrupt
    shatter = None if t_int is None or t < t_int else (t - t_int) / 1.0
    canvas = np.zeros((NR, NT), np.float32)
    caster_th = math.atan2(CASTER[1], CASTER[0])     # write-on starts on the caster's side
    th = (np.arange(NT) + 0.5) / NT * 2 * math.pi
    rel = (th - caster_th) % (2 * math.pi)
    rel = np.minimum(rel, 2 * math.pi - rel) / math.pi  # 0 at the caster's side, 1 opposite
    half = n // 2 if origin == "sky" else n - (n + 1) // 2
    star_on = lt[half - 1] + 0.5 if half >= 1 else 0
    flare = float(np.clip(t - (T - 1), 0, 1)) if t < T else 1.0
    post = max(0.0, t - T)
    fade = math.exp(-post / 1.2) if t >= T else 1.0
    rng = np.random.default_rng([SEED, 7])
    for kind, b, i0, ink in c.layers:
        if kind == "band":
            rm = sum(c.bands[b]) / 2
            ang = c.dirs[b] * angle_of(tt, rm)
            age = tt - when[b]
            dormant = 0.07
            if age < 0:
                br = np.full(NT, dormant, np.float32)
            else:
                sweep = np.clip(age / 0.45, 0, 1)
                lit = 1.0 + 0.7 * math.exp(-age / 0.3)
                br = np.where(rel <= sweep, lit, dormant).astype(np.float32)
        elif kind == "rim":
            ang = 0.15 * angle_of(tt, 1.0)
            br = np.full(NT, 0.45 + 0.55 * min(1, tt / T), np.float32)
        elif kind == "star":
            ang = 0.35 * angle_of(tt, 0.6)
            on = np.clip((tt - star_on) / 0.5, 0, 1)
            br = np.full(NT, 0.3 + 0.75 * on, np.float32)
        elif kind == "orbit":
            ang = -0.8 * angle_of(tt, 0.52)
            br = np.full(NT, 0.35 + 0.5 * min(1, tt / T), np.float32)
        else:  # seal
            ang = 2.0 * angle_of(tt, 0.08)
            br = np.full(NT, 0.35 + 1.4 * flare, np.float32)
        shift = int(round(ang / (2 * math.pi) * NT)) % NT
        layer = np.roll(ink, shift, axis=1) * br[None, :]
        h = layer.shape[0]
        if shatter is None:
            canvas[i0:i0 + h] += layer
        else:
            # break into arcs that drift outward and fade
            u = shatter
            if u >= 1:
                continue
            edges = np.sort(rng.integers(0, NT, size=14))
            edges = np.concatenate([[0], edges, [NT]])
            for a0, a1 in zip(edges[:-1], edges[1:]):
                v = rng.uniform(0.1, 0.35)
                spin = int(rng.uniform(-0.03, 0.03) * u * NT)
                dr = int((v * u + 0.2 * u * u) / RMAX * NR)
                j0 = i0 + dr
                if j0 + h >= NR:
                    continue
                cols = np.arange(a0, a1)
                canvas[j0:j0 + h, (cols + spin) % NT] += layer[:, cols] * (1.4 if u < 0.08 else 1.0) * (1 - u) ** 1.3
    if t >= T:
        canvas *= fade
    if shatter is not None:
        fade = max(0.0, 1 - shatter)
    pulse = sum(math.exp(-(tt - x) / 0.3) for x in lt if tt >= x) if shatter is None else 0.0
    state = dict(flare=flare if t < T else 0.0, strike=math.exp(-post / 0.35) if t >= T and t_int is None else 0.0,
                 fade=fade, pulse=pulse, shatter=shatter, progress=min(1, tt / T))
    return canvas, state


def sample_polar(canvas, r, th, mask):
    ir = np.clip((r / RMAX * NR).astype(np.int32), 0, NR - 1)
    it = ((th % (2 * math.pi)) / (2 * math.pi) * NT).astype(np.int32) % NT
    v = canvas[ir, it]
    v[(r >= RMAX) | ~mask] = 0
    return v


# ---------------------------------------------------------------- image-space helpers
def box_blur(a, rad):
    if rad < 1:
        return a
    k = 2 * rad + 1
    p = np.pad(a, ((rad + 1, rad), (0, 0)), mode="edge")
    c = np.cumsum(p, axis=0)
    a = (c[k:] - c[:-k]) / k
    p = np.pad(a, ((0, 0), (rad + 1, rad)), mode="edge")
    c = np.cumsum(p, axis=1)
    return (c[:, k:] - c[:, :-k]) / k


def blur(a, rad):
    """Soft blur: 2x reduce, two box passes, back up."""
    h, w = a.shape
    s = a[:h // 2 * 2, :w // 2 * 2].reshape(h // 2, 2, w // 2, 2).mean(axis=(1, 3))
    r = max(1, rad // 2)
    s = box_blur(box_blur(s, r), r)
    up = np.repeat(np.repeat(s, 2, axis=0), 2, axis=1)
    out = np.zeros_like(a)
    out[:up.shape[0], :up.shape[1]] = up
    return out


def compose(bg, ink, core, backing, state, fill=None, fill_alpha=0.0, pool=None, pool_gain=0.0, grey=0.0,
            backing_alpha=0.95, thin=None):
    """bg (H, W, 3) in 0-1; ink (H, W): the circle's line intensity. Dark underlay, then additive core and glow."""
    core = np.array(core, np.float32) / 255
    back = np.array(backing, np.float32) / 255
    if grey > 0:
        lum = core.mean()
        core = core * (1 - grey) + lum * grey
    out = bg.copy()
    if fill is not None and fill_alpha > 0:
        out = out * (1 - fill_alpha * fill[..., None]) + back * fill_alpha * fill[..., None]
    under = np.clip(blur(ink, 4) * 7.0, 0, 1)
    if thin is not None:  # thread, rims, caster circle: a light underlay of their own, so they read as light
        under = np.clip(under + blur(thin, 2) * 1.2, 0, 1)
        ink = ink + thin
    out = out * (1 - backing_alpha * under[..., None]) + back * backing_alpha * under[..., None] * 0.6
    white = 0.5 * state["flare"] + 0.6 * state["strike"]
    hot = core * (1 - white) + white
    glow_gain = 0.55 + 0.35 * min(state["pulse"], 1.5) + 1.8 * state["flare"] + 2.5 * state["strike"]
    out = out + hot * np.clip(ink, 0, 1.6)[..., None] * 0.95
    out = out + core * blur(ink, 10)[..., None] * glow_gain
    if pool is not None and pool_gain > 0:
        out = out + core * pool[..., None] * pool_gain
    return np.clip(out, 0, 1)


def to_img(a):
    return Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8), "RGB")


def font(px, bold=False):
    return ImageFont.truetype(FONT_B if bold else FONT, px)


def label(img, text, sub=None, pos="bottom"):
    d = ImageDraw.Draw(img)
    f = font(11 if img.width <= 400 else 15)
    w = d.textlength(LABEL, font=f)
    x, y = 4, img.height - f.size - 8
    d.rectangle([x - 2, y - 2, x + w + 6, y + f.size + 4], fill=(0, 0, 0))
    d.text((x + 2, y), LABEL, fill=(255, 255, 255), font=f)
    if text:
        w2 = d.textlength(text, font=f)
        d.rectangle([img.width - w2 - 10, 2, img.width - 2, f.size + 8], fill=(0, 0, 0))
        d.text((img.width - w2 - 6, 4), text, fill=(255, 255, 255), font=f)
    return img


# ---------------------------------------------------------------- top-down map (the strip)
def settlement_map(S, half_blocks, night=False):
    """Top-down day map of a starting settlement: grass, walls, five roofs, the caster's spot. Returns (rgb, roof mask,
    world x, world z)."""
    sc = S / (2 * half_blocks)
    yy, xx = np.mgrid[0:S, 0:S].astype(np.float32) + 0.5
    wx = xx / sc - half_blocks
    wz = yy / sc - half_blocks
    rgb = np.zeros((S, S, 3), np.float32)
    rgb[:] = np.array([104, 150, 66]) / 255
    chk = ((np.floor(wx) + np.floor(wz)) % 2 == 0)
    rgb[chk] *= 0.97
    inside = (np.abs(wx) < WALL_HALF) & (np.abs(wz) < WALL_HALF)
    plaza = (np.abs(wx) < 6) & (np.abs(wz) < 6)
    rgb[plaza] = np.array([138, 132, 120]) / 255
    path = inside & ((np.abs(wz + 0.0) < 1.2) | (np.abs(wx) < 1.2))
    rgb[path] = np.array([150, 128, 90]) / 255
    cover = np.zeros((S, S), bool)
    wall = ((np.abs(np.abs(wx) - WALL_HALF) < 0.5) & (np.abs(wz) <= WALL_HALF + 0.5)) | \
           ((np.abs(np.abs(wz) - WALL_HALF) < 0.5) & (np.abs(wx) <= WALL_HALF + 0.5))
    gate = (np.abs(np.abs(wx) - WALL_HALF) < 0.6) & (wz > -1.5) & (wz < 0.5)
    wall &= ~gate
    rgb[wall] = np.array([120, 120, 124]) / 255
    cover |= wall
    for x1, z1, x2, z2 in BUILDINGS:
        m = (wx >= x1 - 0.5) & (wx <= x2 + 0.5) & (wz >= z1 - 0.5) & (wz <= z2 + 0.5)
        edge = m & ~((wx >= x1 + 0.3) & (wx <= x2 - 0.3) & (wz >= z1 + 0.3) & (wz <= z2 - 0.3))
        rgb[m] = np.array([112, 78, 48]) / 255
        rgb[edge] = np.array([70, 50, 32]) / 255
        cover |= m
    if night:
        rgb = rgb * np.array([0.16, 0.18, 0.28])
    return rgb, cover, wx, wz


def draw_caster_topdown(img_ink, wx, wz, t, origin, t_int):
    """The caster's small circle (radius 1.6) and the thread to the big circle's centre, as ink."""
    cx, cz = CASTER
    rc = np.hypot(wx - cx, wz - cz)
    on = 1.0 if t_int is None or t < t_int else max(0.0, 1 - (t - t_int) / 0.4)
    ring = np.clip(1.3 - np.abs(rc - 1.6) / 0.25, 0, 1) + np.clip(1.3 - np.abs(rc - 1.1) / 0.15, 0, 1) * 0.7
    img_ink += ring * on * 1.2
    # thread: a line from caster to centre (top-down)
    vx, vz = -cx, -cz
    L = math.hypot(vx, vz)
    ux, uz = vx / L, vz / L
    px, pz = wx - cx, wz - cz
    along = px * ux + pz * uz
    perp = np.abs(-px * uz + pz * ux)
    seg = (along > 1.6) & (along < L)
    flick = 0.75 + 0.25 * np.sin(along * 0.9 - t * 12)
    img_ink += seg * np.clip(1.2 - perp / 0.35, 0, 1) * flick * on * 1.1


def topdown_tile(c, t, origin, S=200, half=48, element="shock", t_int=None):
    SS2 = 2
    rgb, cover, wx, wz = settlement_map(S * SS2, half)
    r = np.hypot(wx, wz) / R_BLOCKS
    th = np.arctan2(wz, wx)
    canvas, st = canvas_at(c, t, origin, t_int)
    if origin == "sky":
        mask = np.ones_like(cover)
    else:
        mask = ~cover
    ink = sample_polar(canvas, r, th, mask)
    thin = np.zeros_like(ink)
    if origin == "sky":
        # the thin rim on the ground (under the sky circle's own rim, seen from above they coincide)
        thin += np.clip(1.2 - np.abs(r - 1.0) * R_BLOCKS / 0.35, 0, 1) * 0.5 * (~cover) * st["fade"]
    draw_caster_topdown(thin, wx, wz, t, origin, t_int)
    core, back = ELEMENTS[element]
    disc = np.clip((1.0 - r) * 40, 0, 1)
    if origin == "sky":
        fill, fa = disc, (0.12 + 0.28 * st["progress"]) * st["fade"]
        pool, pg = None, 0.0
        if st["strike"] > 0:
            pool, pg = disc, 1.4 * st["strike"]
    else:
        fill, fa = None, 0.0
        pool = disc * (~cover)
        pg = (0.04 + 0.10 * st["progress"]) * st["fade"] + 1.6 * st["strike"]
        if st["shatter"] is not None:
            pg = 0.04 * max(0, 1 - st["shatter"])
    grey = 0.0 if st["shatter"] is None else min(1, st["shatter"] * 1.5)
    out = compose(rgb, ink, core, back, st, fill=fill, fill_alpha=fa, pool=pool, pool_gain=pg, grey=grey, thin=thin)
    img = to_img(out).resize((S, S), Image.LANCZOS)
    return img


def strip(c, path, element="shock"):
    S, gap, left, top = 186, 6, 150, 58
    times = [k - 0.5 for k in range(1, 9)] + [T_HIT + 0.05]
    W = left + 9 * (S + gap) + 4
    H = top + 2 * (S + 34) + 40
    img = Image.new("RGB", (W, H), (22, 22, 28))
    d = ImageDraw.Draw(img)
    d.text((10, 8), "Magic circle countdown, top-down, 8 s to the first hit (one glyph ring lights each second)",
           fill=(240, 240, 240), font=font(17, True))
    d.text((10, 32), f"disc radius {R_BLOCKS:.0f} blocks over a starting settlement (walls 49 x 49); caster 20 blocks"
           f" south, in the yard; element: {element}", fill=(200, 200, 200), font=font(13))
    rows = [("sky", "SKY ORIGIN", ["circle 24 above,", "drawn over roofs;", "rings light outer", "to inner; strike",
                                   "falls on all open", "ground (roofs too:", "under them is safe)"]),
            ("ground", "GROUND ORIGIN", ["circle on the", "ground, hidden by", "roofs and walls;", "rings light inner",
                                         "to outer; strike", "rises to the spell", "level: roof tops", "safe, under them", "struck"])]
    for ri, (origin, title, lines) in enumerate(rows):
        y = top + ri * (S + 34)
        d.text((10, y + 4), title, fill=(255, 230, 150), font=font(15, True))
        for li, ln in enumerate(lines):
            d.text((10, y + 26 + li * 17), ln, fill=(210, 210, 210), font=font(12))
        for k, t in enumerate(times):
            tile = topdown_tile(c, t, origin, S=S, element=element)
            x = left + k * (S + gap)
            img.paste(tile, (x, y))
            cap = f"second {k + 1}: {k + 1} lit" if k < 8 else "the hit (8.0 s)"
            if k == 7:
                cap = "second 8: flare"
            d.text((x + 4, y + S + 4), cap, fill=(230, 230, 230), font=font(12))
    label(img, "")
    img.save(path)


def interrupt_strip(c, path, element="shock"):
    S, gap = 168, 6
    t_int = 4.6
    times = [4.5, 4.7, 4.9, 5.1, 5.3, 5.7]
    W = 10 + len(times) * (S + gap) + 4
    H = 58 + S + 40 + 30
    img = Image.new("RGB", (W, H), (22, 22, 28))
    d = ImageDraw.Draw(img)
    d.text((10, 8), "Interrupted at 4.6 s (the channel broke before anything was called): the circle shatters",
           fill=(240, 240, 240), font=font(16, True))
    d.text((10, 32), "rotation stops, arcs drift apart and fade grey in 1 s, the thread snaps; the sound falls (no strike)",
           fill=(200, 200, 200), font=font(13))
    for k, t in enumerate(times):
        tile = topdown_tile(c, t, "sky", S=S, element=element, t_int=t_int)
        x = 10 + k * (S + gap)
        img.paste(tile, (x, 58))
        d.text((x + 4, 58 + S + 4), f"{t:.1f} s" + (" (before)" if t < t_int else f" (+{t - t_int:.1f})"),
               fill=(230, 230, 230), font=font(12))
    label(img, "")
    img.save(path)


# ---------------------------------------------------------------- perspective views (ray cast)
def camera(eye, target, vfov, W, H):
    eye = np.array(eye, np.float64)
    fwd = np.array(target, np.float64) - eye
    fwd /= np.linalg.norm(fwd)
    right = np.cross(fwd, [0, 1, 0])
    right /= np.linalg.norm(right)
    up = np.cross(right, fwd)
    tn = math.tan(math.radians(vfov) / 2)
    j, i = np.mgrid[0:H, 0:W].astype(np.float64) + 0.5
    xs = (2 * i / W - 1) * tn * W / H
    ys = (1 - 2 * j / H) * tn
    D = fwd[None, None, :] + xs[..., None] * right + ys[..., None] * up
    D /= np.linalg.norm(D, axis=2, keepdims=True)
    return dict(eye=eye, fwd=fwd, right=right, up=up, tn=tn, W=W, H=H, D=D)


def project(cam, P):
    v = np.asarray(P, np.float64) - cam["eye"]
    z = v @ cam["fwd"]
    x = v @ cam["right"]
    y = v @ cam["up"]
    W, H, tn = cam["W"], cam["H"], cam["tn"]
    return ((x / (z * tn * W / H) + 1) / 2 * W, (1 - y / (z * tn)) / 2 * H, z)


def boxes():
    b = []  # (min, max, kind)
    h = WALL_HALF
    b.append(((-h - 0.5, 0, -h - 0.5), (h + 0.5, 5, -h + 0.5), "wall"))
    b.append(((-h - 0.5, 0, h - 0.5), (h + 0.5, 5, h + 0.5), "wall"))
    for sx in (-1, 1):
        x0 = sx * h - 0.5
        b.append(((x0, 0, -h - 0.5), (x0 + 1, 5, -1.5), "wall"))
        b.append(((x0, 0, 0.5), (x0 + 1, 5, h + 0.5), "wall"))
    for x1, z1, x2, z2 in BUILDINGS:
        b.append(((x1 - 0.5, 0, z1 - 0.5), (x2 + 0.5, 5, z2 + 0.5), "house"))
    people = [(-4, 6), (8, 3), (-10, -6), (2, -9), (15, 5), (-15, 0), (6, 16), (-2, 20)]
    for x, z in people:
        b.append(((x - 0.3, 0, z - 0.3), (x + 0.3, 1.8, z + 0.3), "npc"))
    cx, cz = CASTER
    b.append(((cx - 0.35, 0, cz - 0.35), (cx + 0.35, 2.0, cz + 0.35), "caster"))
    return b


COL = {"wall": ((128, 128, 132), (150, 150, 154)), "house": ((150, 110, 70), (104, 70, 44)),
       "npc": ((60, 80, 150), (60, 80, 150)), "caster": ((170, 40, 50), (170, 40, 50))}


def trace(cam, night=False):
    D, e = cam["D"], cam["eye"]
    H, W = D.shape[:2]
    tmin = np.full((H, W), np.inf)
    rgb = np.zeros((H, W, 3))
    # sky
    el = np.clip(D[..., 1], 0, 1)
    if night:
        sky = np.array([10, 12, 30]) * (1 - el[..., None]) + np.array([3, 4, 12]) * el[..., None]
    else:
        sky = np.array([186, 212, 255]) * (1 - el[..., None]) ** 2 + np.array([120, 167, 255]) * (1 - (1 - el[..., None]) ** 2)
    rgb[:] = sky / 255
    # ground
    with np.errstate(divide="ignore", invalid="ignore"):
        tg = np.where(D[..., 1] < -1e-6, -e[1] / D[..., 1], np.inf)
    hit = tg < tmin
    gx, gz = e[0] + tg * D[..., 0], e[2] + tg * D[..., 2]
    fx = np.where(np.isfinite(gx), gx, 0.0)
    fz = np.where(np.isfinite(gz), gz, 0.0)
    chk = (np.floor(fx) + np.floor(fz)) % 2 == 0
    grass = np.array([104, 150, 66]) / 255 * (0.97 + 0.03 * chk)[..., None]
    inside = (np.abs(gx) < WALL_HALF) & (np.abs(gz) < WALL_HALF)
    plaza = (np.abs(gx) < 6) & (np.abs(gz) < 6)
    grass[plaza] = np.array([138, 132, 120]) / 255
    path = inside & ((np.abs(gz) < 1.2) | (np.abs(gx) < 1.2))
    grass[path] = np.array([150, 128, 90]) / 255
    rgb[hit] = grass[hit]
    tmin[hit] = tg[hit]
    sun = np.array([0.4, 0.8, 0.45])
    sun /= np.linalg.norm(sun)
    for bmin, bmax, kind in boxes():
        bmin, bmax = np.array(bmin, float), np.array(bmax, float)
        with np.errstate(divide="ignore", invalid="ignore"):
            t1 = (bmin - e) / D
            t2 = (bmax - e) / D
        tlo = np.minimum(t1, t2)
        thi = np.maximum(t1, t2)
        tn = np.nanmax(tlo, axis=2)
        tf = np.nanmin(thi, axis=2)
        ax = np.nanargmax(tlo, axis=2)
        h = (tn <= tf) & (tf > 0) & (tn > 0) & (tn < tmin)
        if not h.any():
            continue
        side, top = COL[kind]
        nrm = np.zeros((H, W, 3))
        sgn = -np.sign(np.take_along_axis(D, ax[..., None], axis=2))[..., 0]
        for a in range(3):
            nrm[..., a] = np.where(ax == a, sgn, 0)
        shade = 0.55 + 0.45 * np.clip(nrm @ sun, 0, 1)
        base = np.where((ax == 1)[..., None], np.array(top) / 255, np.array(side) / 255)
        c = base * shade[..., None]
        rgb[h] = c[h]
        tmin[h] = tn[h]
    if night:
        lit = np.isfinite(tmin)
        rgb[lit] = rgb[lit] * np.array([0.14, 0.16, 0.26])
    # light haze with distance
    fogc = np.array([186, 212, 255]) / 255 if not night else np.array([10, 12, 30]) / 255
    f = np.clip(np.where(np.isfinite(tmin), tmin, 400) / 900, 0, 0.3)[..., None]
    rgb = rgb * (1 - f) + fogc * f
    return rgb, tmin


def plane_hits(cam, y, depth):
    D, e = cam["D"], cam["eye"]
    with np.errstate(divide="ignore", invalid="ignore"):
        t = (y - e[1]) / D[..., 1]
    ok = (t > 0) & (t < depth + 0.02) & np.isfinite(t)
    x = e[0] + t * D[..., 0]
    z = e[2] + t * D[..., 2]
    return x, z, ok


def cylinder_len(cam, R, y0, y1, depth):
    """Length of each eye ray inside the cylinder x^2 + z^2 <= R^2, y0 <= y <= y1, before the scene's depth."""
    D, e = cam["D"], cam["eye"]
    a = D[..., 0] ** 2 + D[..., 2] ** 2
    b = 2 * (e[0] * D[..., 0] + e[2] * D[..., 2])
    cc = e[0] ** 2 + e[2] ** 2 - R * R
    disc = b * b - 4 * a * cc
    sq = np.sqrt(np.clip(disc, 0, None))
    with np.errstate(divide="ignore", invalid="ignore"):
        ta = (-b - sq) / (2 * a)
        tb = (-b + sq) / (2 * a)
        ya = (y0 - e[1]) / D[..., 1]
        yb = (y1 - e[1]) / D[..., 1]
    tyl = np.minimum(ya, yb)
    tyh = np.maximum(ya, yb)
    lo = np.maximum(np.maximum(ta, tyl), 0)
    hi = np.minimum(np.minimum(tb, tyh), depth)
    L = np.where((disc > 0) & (hi > lo), hi - lo, 0)
    return np.nan_to_num(L)


def draw_lines_ink(shape, segs, width):
    """Rasterise 2D segments [(x0, y0, x1, y1, intensity)] into an ink array."""
    im = Image.new("F", (shape[1], shape[0]), 0.0)
    d = ImageDraw.Draw(im)
    for x0, y0, x1, y1, v in segs:
        d.line([(x0, y0), (x1, y1)], fill=float(v), width=width)
    return np.asarray(im, np.float32)


def perspective_frame(c, ctx, t, origin, element, t_int=None, night=False):
    cam, rgb, depth, pre = ctx["cam"], ctx["rgb"][night], ctx["depth"], ctx["pre"]
    canvas, st = canvas_at(c, t, origin, t_int)
    core, back = ELEMENTS[element]
    H, W = depth.shape
    if origin == "sky":
        x, z, ok = pre["sky"]
    else:
        x, z, ok = pre["ground"]
    r = np.hypot(x, z) / R_BLOCKS
    ink = sample_polar(canvas, r, np.arctan2(z, x), ok)
    thin = np.zeros_like(ink)
    gx, gz, gok = pre["ground"]
    gr = np.hypot(gx, gz) / R_BLOCKS
    on = 1.0 if t_int is None or t < t_int else max(0.0, 1 - (t - t_int) / 0.6)
    if origin == "sky":
        thin += np.clip(1.2 - np.abs(gr - 1.0) * R_BLOCKS / 0.3, 0, 1) * gok * 0.55 * on * st["fade"]
    else:
        sx, sz, sok = pre["safe"]
        sr = np.hypot(sx, sz) / R_BLOCKS
        dash = (np.sin(np.arctan2(sz, sx) * 90) > -0.3)
        thin += np.clip(1.2 - np.abs(sr - 1.0) * R_BLOCKS / 0.25, 0, 1) * sok * dash * (0.25 + 0.25 * st["progress"]) * on
    # caster's small circle
    cx, cz = CASTER
    rc = np.hypot(gx - cx, gz - cz)
    ccast = 1.0 if t_int is None or t < t_int else max(0.0, 1 - (t - t_int) / 0.3)
    thin += (np.clip(1.3 - np.abs(rc - 1.6) / 0.12, 0, 1) + 0.7 * np.clip(1.3 - np.abs(rc - 1.1) / 0.08, 0, 1)) * gok * ccast
    segs = []
    # the thread: a bezier from the caster's hands to the circle's centre (sky) or over the walls to it (ground)
    p0 = np.array([cx, 1.6, cz])
    p2 = np.array([0, SKY_H, 0]) if origin == "sky" else np.array([0, 0.2, 0])
    p1 = (p0 + p2) / 2 + np.array([0, 10 if origin == "sky" else 14, 0])
    if ccast > 0:
        pts = []
        for i in range(25):
            u = i / 24
            P = (1 - u) ** 2 * p0 + 2 * u * (1 - u) * p1 + u * u * p2
            pts.append(project(cam, P))
        for i in range(24):
            (xa, ya, za), (xb, yb, zb) = pts[i], pts[i + 1]
            if za > 0.5 and zb > 0.5:
                fl = 0.8 + 0.2 * math.sin(i * 0.9 - t * 12)
                segs.append((xa, ya, xb, yb, 0.9 * fl * ccast * st["fade"]))
    if origin == "ground":
        # rising threads at the rim, up to the spell level
        for k in range(48):
            a = 2 * math.pi * k / 48
            P0 = np.array([R_BLOCKS * math.cos(a), 0.05, R_BLOCKS * math.sin(a)])
            P1 = P0 + np.array([0, RISE, 0])
            (xa, ya, za), (xb, yb, zb) = project(cam, P0), project(cam, P1)
            if za < 1 or zb < 1:
                continue
            xm, ym = int((xa + xb) / 2), int((ya + yb) / 2)
            if 0 <= xm < W and 0 <= ym < H:
                zm = (za + zb) / 2
                if depth[ym, xm] < np.linalg.norm((P0 + P1) / 2 - cam["eye"]) - 1:
                    continue
            phase = (t * 1.5 + k * 0.37) % 1
            segs.append((xa, ya, xb, yb, (0.25 + 0.5 * st["progress"]) * on * (0.6 + 0.4 * phase)))
    if segs:
        thin += draw_lines_ink((H, W), segs, max(1, W // 300))
    if origin == "sky":
        fill = pre["skydisc"]
        fa = (0.10 + 0.25 * st["progress"]) * st["fade"]
        vol = pre["vol_sky"]
    else:
        fill, fa = None, 0.0
        vol = pre["vol_ground"]
    pool = None
    pg = 0.0
    if origin == "ground":
        pool = np.clip((1 - gr) * 30, 0, 1) * gok
        pg = (0.03 + 0.08 * st["progress"]) * st["fade"] * on
    grey = 0.0 if st["shatter"] is None else min(1, st["shatter"] * 1.5)
    out = compose(rgb, ink, core, back, st, fill=fill, fill_alpha=fa, pool=pool, pool_gain=pg, grey=grey, thin=thin,
                  backing_alpha=0.95)
    if st["strike"] > 0:
        cc = np.array(core) / 255
        out = np.clip(out + (cc * 0.5 + 0.5) * (vol * st["strike"] * 1.6)[..., None], 0, 1)
    return out


def make_ctx(eye, target, vfov, W, H, nights=(False,)):
    cam = camera(eye, target, vfov, W, H)
    rgbs = {}
    depth = None
    for n in nights:
        rgbs[n], depth = trace(cam, night=n)
    pre = {"sky": plane_hits(cam, SKY_H, depth), "ground": plane_hits(cam, 0.03, depth),
           "safe": plane_hits(cam, RISE, depth)}
    sx, sz, sok = pre["sky"]
    pre["skydisc"] = np.clip((1 - np.hypot(sx, sz) / R_BLOCKS) * 30, 0, 1) * sok
    pre["vol_sky"] = np.clip(cylinder_len(cam, R_BLOCKS, 0, SKY_H, depth) / (2 * R_BLOCKS), 0, 1)
    pre["vol_ground"] = np.clip(cylinder_len(cam, R_BLOCKS, 0, RISE, depth) / (R_BLOCKS * 0.6), 0, 1)
    return dict(cam=cam, rgb=rgbs, depth=depth, pre=pre)


def gif(c, path, frames_dir, element="shock"):
    W = H = 320
    ss = 2
    ctx = make_ctx((10.0, 14.0, 64.0), (0.0, 9.0, 0.0), 70, W * ss, H * ss)
    os.makedirs(frames_dir, exist_ok=True)
    seqs = [("full", None, [i / 10 for i in range(100)]),
            ("interrupted", 5.0, [i / 10 for i in range(70)])]
    gif_frames = []
    n = 0
    for name, t_int, ts in seqs:
        for t in ts:
            out = perspective_frame(c, ctx, t, "sky", element, t_int=t_int)
            img = to_img(out).reduce(ss)
            if t_int is None:
                tag = f"sky origin  {t:4.1f} s" + ("  HIT" if T_HIT <= t < T_HIT + 0.5 else "")
            else:
                tag = f"interrupted at {t_int:.0f} s  {t:4.1f} s"
            label(img, tag)
            img.save(os.path.join(frames_dir, f"f{n:03d}.png"))
            n += 1
            if name == "full":
                gif_frames.append(img)
    # one shared palette of 64 colours, no dither
    mont = Image.new("RGB", (W * 4, H))
    for i, k in enumerate((10, 50, 78, 82)):
        mont.paste(gif_frames[k], (i * W, 0))
    pal = mont.quantize(colors=64, method=Image.Quantize.MEDIANCUT)
    q = [f.quantize(palette=pal, dither=Image.Dither.NONE) for f in gif_frames]
    q[0].save(path, save_all=True, append_images=q[1:], duration=100, loop=0, optimize=False)
    return n


def world(c, path, element="shock"):
    W, H = 600, 430
    ss = 2
    ctx = make_ctx((-58.0, 40.0, 74.0), (0.0, 7.0, -2.0), 52, W * ss, H * ss)
    t = 6.5
    panels = []
    for origin in ("sky", "ground"):
        out = perspective_frame(c, ctx, t, origin, element)
        img = to_img(out).reduce(ss)
        d = ImageDraw.Draw(img)
        f = font(13)
        cam = ctx["cam"]

        def at(P):
            x, y, _ = project(cam, P)
            return x / ss, y / ss

        def note(P, text, dx, dy):
            x, y = at(P)
            d.line([(x, y), (x + dx, y + dy)], fill=(255, 255, 255), width=1)
            w = d.textlength(text, font=f)
            tx = x + dx - (w if dx < 0 else 0)
            tx = min(max(tx, 6), W - w - 8)
            d.rectangle([tx - 3, y + dy - 9, tx + w + 3, y + dy + 8], fill=(0, 0, 0))
            d.text((tx, y + dy - 8), text, fill=(255, 255, 255), font=f)

        if origin == "sky":
            note((0, SKY_H, -R_BLOCKS), "magic circle, radius 35, 24 above the ground", 40, -40)
            note((R_BLOCKS * 0.7, 0, R_BLOCKS * 0.7), "thin rim on the ground: the edge", 60, 34)
            note((-6, 5, -17), "roof: under it is safe", -60, -30)
        else:
            note((0, 0.1, -R_BLOCKS * 0.95), "magic circle on the ground, radius 35", 30, -48)
            note((-R_BLOCKS, RISE, 0), "faint ring at the spell level (3 above here, an example)", -30, -60)
            note((-6, 5, -17), "on a roof, above the level: safe; under it: struck", -40, -28)
        note((CASTER[0], 2.0, CASTER[1]), "caster: small circle and thread", -40, 56)
        panels.append(img)
    out = Image.new("RGB", (2 * W + 12, H + 70), (22, 22, 28))
    d = ImageDraw.Draw(out)
    d.text((10, 8), "In the world, 6.5 s into an 8 s countdown: seven rings lit (three-quarter view from 100 blocks)",
           fill=(240, 240, 240), font=font(16, True))
    d.text((10, 32), "left: sky origin (the strike falls from the circle; a block overhead shelters)   right: ground"
           " origin (the strike rises; feet at or above the faint ring are safe)", fill=(200, 200, 200), font=font(12))
    out.paste(panels[0], (4, 58))
    out.paste(panels[1], (W + 8, 58))
    label(out, "")
    out.save(path)


def readability(c, path, txt_path):
    """The circle at 6.5 s on day and night backgrounds, and the lines' contrast for every element (WCAG ratio
    between the lit lines' mean luminance and the luminance just around them)."""
    S = 150
    backs = {"day sky": (120, 167, 255), "night sky": (8, 10, 26), "grass": (104, 150, 66), "sand": (219, 207, 163),
             "snow": (248, 250, 252), "stone": (126, 126, 126), "grass, night": (15, 24, 17), "snow, night": (36, 40, 66)}
    canvas, st = canvas_at(c, 6.5, "sky")
    yy, xx = np.mgrid[0:S * 2, 0:S * 2].astype(np.float32) + 0.5
    wx = (xx / (S * 2) - 0.5) * 2 * 1.04
    wz = (yy / (S * 2) - 0.5) * 2 * 1.04
    r = np.hypot(wx, wz)
    ink = sample_polar(canvas, r, np.arctan2(wz, wx), np.ones_like(r, bool))

    def lum(a):
        lin = np.where(a <= 0.04045, a / 12.92, ((a + 0.055) / 1.055) ** 2.4)
        return lin @ np.array([0.2126, 0.7152, 0.0722])

    rows = []
    tiles = []
    for el in ELEMENTS:
        core, back = ELEMENTS[el]
        row = []
        for bname, bc in backs.items():
            bg = np.zeros((S * 2, S * 2, 3), np.float32) + np.array(bc, np.float32) / 255
            night = "night" in bname
            sky = "sky" in bname
            fill = np.clip((1 - r) * 40, 0, 1) if sky else None
            out = compose(bg, ink, core, back, st, fill=fill, fill_alpha=0.3 if sky else 0.0)
            L = lum(out)
            lines = ink > 0.6
            around = (blur(ink, 3) > 0.05) & (ink < 0.05)
            l1, l2 = L[lines].mean(), L[around].mean()
            ratio = (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
            lb = lum(np.array(bc, np.float32) / 255)
            ratio_bg = (max(l1, lb) + 0.05) / (min(l1, lb) + 0.05)
            row.append((bname, ratio, ratio_bg))
            if el == "shock" or bname in ("day sky", "snow"):
                tiles.append((el, bname, to_img(out).resize((S, S), Image.LANCZOS)))
        rows.append((el, row))
    with open(txt_path, "w") as f:
        f.write("contrast of the lit lines (WCAG ratio) at 6.5 s: lines vs just around them / lines vs bare background\n")
        f.write("element    " + "  ".join(f"{b:>16s}" for b in backs) + "\n")
        for el, row in rows:
            f.write(f"{el:10s} " + "  ".join(f"{a:6.1f} / {b:6.1f}  " for _, a, b in row) + "\n")
    shock = [t for t in tiles if t[0] == "shock"]
    others = [t for t in tiles if t[0] != "shock"]
    cols = len(backs)
    W = 10 + cols * (S + 6)
    H = 60 + (S + 26) + 30 + 2 * ((len(others) + cols - 1) // cols) * 0 + (S + 26) * ((len(others) + cols - 1) // cols) + 30
    img = Image.new("RGB", (W, H), (22, 22, 28))
    d = ImageDraw.Draw(img)
    d.text((10, 8), "Readability: the circle at 6.5 s over day and night backgrounds (dark underlay + additive glow)",
           fill=(240, 240, 240), font=font(16, True))
    d.text((10, 32), "row 1: shock on each background; below: every element on day sky and on snow (the hardest)",
           fill=(200, 200, 200), font=font(12))
    for i, (el, bname, tile) in enumerate(shock):
        x, y = 10 + i * (S + 6), 58
        img.paste(tile, (x, y))
        d.text((x + 2, y + S + 4), bname, fill=(230, 230, 230), font=font(12))
    for i, (el, bname, tile) in enumerate(others):
        x, y = 10 + (i % cols) * (S + 6), 58 + (S + 26) + (i // cols) * (S + 26)
        img.paste(tile, (x, y))
        d.text((x + 2, y + S + 4), f"{el}, {bname}", fill=(230, 230, 230), font=font(12))
    label(img, "")
    img.save(path)
    return rows


def main():
    global OUT, WORK, MCRES
    if len(sys.argv) < 3:
        sys.exit("usage: python3 -I magic_circle.py OUT_DIR WORK_DIR [FONT_REF_DIR]")
    OUT, WORK = os.path.abspath(sys.argv[1]), os.path.abspath(sys.argv[2])
    MCRES = os.path.abspath(sys.argv[3]) if len(sys.argv) > 3 else None
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(WORK, exist_ok=True)
    refs, same = reference_scripts()
    q = np.percentile(same, 5)
    threshold = float(q)
    rng = np.random.default_rng([SEED, 1])
    glyphs, best, dup, scr = make_alphabet(224, rng, refs, threshold)
    a, atlas = build_atlas(glyphs)
    atlas.save(os.path.join(OUT, "circle_atlas.png"), optimize=True)
    from PIL import ImageFilter
    glow = Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(3))
    grgba = np.zeros((16 * CELL, 16 * CELL, 4), np.uint8)
    grgba[..., :3] = 255
    grgba[..., 3] = np.clip(np.asarray(glow, np.float32) * 2.0, 0, 255).astype(np.uint8)
    Image.fromarray(grgba, "RGBA").save(os.path.join(WORK, "atlas_glow.png"), optimize=True)
    la = Image.fromarray(np.stack([np.full(a.shape, 255, np.uint8), (np.clip(a, 0, 1) * 255).astype(np.uint8)], -1), "LA")
    la.save(os.path.join(WORK, "atlas_la_test.png"), optimize=True)
    sheet = Image.new("RGB", atlas.size, (20, 20, 28))
    sheet.paste(Image.new("RGB", atlas.size, (230, 230, 240)), (0, 0), atlas)
    label(sheet, "glyph atlas: 224 glyphs + line cells")
    sheet.resize((512, 512), Image.LANCZOS).save(os.path.join(WORK, "atlas_preview.png"))
    with open(os.path.join(OUT, "glyph_check.txt"), "w") as f:
        f.write(f"reference letters: " + ", ".join(f"{k} {len(v)}" for k, v in refs.items()) + "\n")
        f.write(f"same Latin letter in another font (DejaVu Sans vs FreeSans), similarity: min {min(same):.3f}, "
                f"5th percentile {q:.3f}, median {np.median(same):.3f}\n")
        f.write(f"threshold (a glyph more like a real letter than this is rejected): {threshold:.3f}\n")
        f.write(f"glyphs kept 224; rejected as near-duplicates {dup}; rejected as too like a letter {scr}\n")
        sc = np.array([b[0] for b in best])
        f.write(f"kept glyphs' best match to any letter: max {sc.max():.3f}, median {np.median(sc):.3f}\n")
        by = {}
        for s, name, k in best:
            by.setdefault(name, []).append(s)
        for name, v in by.items():
            f.write(f"  nearest script {name}: {len(v)} glyphs, max {max(v):.3f}\n")
        f.write(f"circle_atlas.png {os.path.getsize(os.path.join(OUT, 'circle_atlas.png'))} bytes (1024 x 1024 RGBA); "
                f"its glow {os.path.getsize(os.path.join(WORK, 'atlas_glow.png'))} bytes; the same atlas as grey+alpha "
                f"{os.path.getsize(os.path.join(WORK, 'atlas_la_test.png'))} bytes\n")
    c = Circle(3, glyphs, star=(9, 2), seal=(11, 4))
    strip(c, os.path.join(OUT, "circle_strip.png"))
    interrupt_strip(c, os.path.join(OUT, "circle_shatter.png"))
    n = gif(c, os.path.join(OUT, "circle_sky.gif"), os.path.join(WORK, "frames"))
    world(c, os.path.join(OUT, "circle_world.png"))
    readability(c, os.path.join(OUT, "circle_readability.png"), os.path.join(OUT, "readability.txt"))
    for fn in ("circle_atlas.png", "circle_strip.png", "circle_shatter.png", "circle_sky.gif", "circle_world.png",
               "circle_readability.png"):
        p = os.path.join(OUT, fn)
        print(f"{fn}: {os.path.getsize(p)} bytes")
    print(f"frames: {n}")


if __name__ == "__main__":
    main()
