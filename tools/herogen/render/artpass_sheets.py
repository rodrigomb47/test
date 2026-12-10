"""Art pass A-E previews (docs/heroes-v2/notes/artpass-ae.md), written to docs/heroes-v2/previews/artpass/ by
`herogen artpass-previews` (`--check` renders them in a temporary folder and fails on a stale sheet).

- `a_before_after.png` (step 1, option A of 2.1, for the look check of step 1r): three in-memory test heroes (a
  chibi, a teen and an adult: short, spiky and long hair; cloth tops; fur ears and a fur mantle), each seen from the
  front three-quarter and the back, at 4 screen pixels per model pixel: A off | A on (`root_light: false`) | A on
  (`root_light: true`). Below each hero the same six views at 1 screen pixel per model pixel (`raster.View` scale 1),
  then those 1x pixels repeated 4 times so the eye can judge them.
- `kit.png` (step 3, option D of 2.3): the trims/ and props/ parts on the six bases (render/partsheet.py
  `kit_sheet`: the parts sheets' mannequin, columns and crops, each part in its own default colours), one row per part
  at its defaults and then its other codes (`edge`, `ring`, `at`, `material`).

The test heroes are copies of the style fixtures under ids of their own (`SHEET_HEROES`), built in memory only: never
a made hero (their look is frozen, artpass-ae.md 1.5) and never a file. `tests/artpass_fixtures.py` wraps
`sheet_hero` for the tests.
"""
import copy
import os

from PIL import Image, ImageDraw

from render import raster
from render.scene import PITCH, HeroAssets, to_image
from render.sheet import BG, DIM, INK, font, save
from util import ROOT

OUT_DIR = os.path.join(ROOT, "docs", "heroes-v2", "previews", "artpass")
A_SHEET = "a_before_after.png"
KIT_SHEET = "kit.png"
FRONT = -34.0                      # the front three-quarter of the parts sheets
BACK = 180.0
BIG = 4                            # screen pixels per model pixel of the main rows
REPEAT = 4                         # the 1x row's pixels repeated this many times
# the art pass test heroes of the sheet: (id, style fixture, base, parts or None to keep the fixture's, jitter, what)
# The ids seed A's jitter (artpass.jitter), so they never change; the teen carries jitter 2 (step 1r looks at it).
ADULT_PARTS = [
    {"part": "hair/long_layered", "color": "hair", "trim": "trim"},
    {"part": "outfit_top/wrap_top", "color": "primary", "alt": "secondary", "trim": "trim"},
    {"part": "outfit_bottom/pleated_skirt", "color": "accent", "trim": "trim"},
    {"part": "back/cape_long", "color": "accent", "alt": "secondary", "trim": "trim"},
    {"part": "accessories/sash_obi"},
    {"part": "legwear/boots", "color": "leather", "trim": "trim"},
]
SHEET_HEROES = (
    ("artpass_a_chibi", "style_tobin", "chibi_m", None, 1,
     "chibi: short hair (hair/bob), fur ears, a cloth kimono top; jitter 1"),
    ("artpass_a_teen", "style_rowan", "teen_m", None, 2,
     "teen: spiky hair (hair/messy_short), an open cloth jacket; jitter 2"),
    ("artpass_a_adult", "style_maren", "adult_f", ADULT_PARTS, 1,
     "adult: long hair (hair/long_layered), a cloth wrap top, a long cape with a fur mantle; jitter 1"),
)
LOOKS = (("A off", None), ("A on, root_light false", False), ("A on, root_light true", True))


def sheet_hero(index, root_light=None, jitter=None):
    """Test hero `index` of `SHEET_HEROES` in memory: the style fixture copied under the sheet's id, with the parts
    of the sheet, and with A on (`tones` {root_light, jitter}, both written out) unless `root_light` is None."""
    import build
    hid, style, base, parts, jit, _ = SHEET_HEROES[index]
    hero = copy.deepcopy(build.load_hero(style))
    hero["id"] = hid
    hero["name"] = "Art pass sheet %s" % base
    hero["_comment"] = "An in-memory art pass test hero (render/artpass_sheets.py); never a file."
    art = hero["art"]
    form, fam = base.split("_")
    art["form"] = form
    art["base"] = "female" if fam == "f" else "male"
    if parts is not None:
        art["parts"] = copy.deepcopy(parts)
    if root_light is not None:
        art["artpass"] = {"version": 1, "tones": {"root_light": bool(root_light),
                                                  "jitter": jit if jitter is None else jitter}}
    return hero


def _views(a, scale):
    """The front three-quarter and back renders of a built test hero at `scale`, on shared bounds (one feet line)."""
    pose = a.stance()
    views = [raster.View(FRONT, PITCH, scale), raster.View(BACK, PITCH, scale)]
    yb = a.bounds(views, (pose,))[2:]
    out = []
    for v in views:
        xb = a.bounds([v], (pose,))
        out.append(to_image(a.render(v, pose, bounds=(xb[0], xb[1], yb[0], yb[1]))))
    return out


def _repeat(im, n):
    return im.resize((im.width * n, im.height * n), Image.NEAREST)


def a_before_after(path):
    """The A before/after sheet (module docstring). Returns the image."""
    f18, f13 = font(18), font(13)
    gap, group_gap = 8, 26
    rows = []                                   # (caption, [[big images per look]], [[1x images per look]])
    for i, (_, _, base, _, _, what) in enumerate(SHEET_HEROES):
        big, small = [], []
        for _, rl in LOOKS:
            a = HeroAssets.build(sheet_hero(i, rl))
            big.append(_views(a, BIG))
            small.append(_views(a, 1))
        rows.append(("%s (%s)" % (what, base), big, small))
    measure = ImageDraw.Draw(Image.new("RGBA", (1, 1)))

    def group_w(ims):
        return sum(im.width for im in ims) + gap * (len(ims) - 1)

    col_w = []
    for k, (label, _) in enumerate(LOOKS):
        w = int(measure.textlength(label, font=f13))
        for _, big, small in rows:
            w = max(w, group_w(big[k]), group_w([_repeat(im, REPEAT) for im in small[k]]))
        col_w.append(w)
    W = max(sum(col_w) + group_gap * (len(LOOKS) - 1) + 32, 900)
    head = ["Each test hero from the front three-quarter and the back: A off | A on (root_light false) | "
            "A on (root_light true).",
            "Rows: %d screen pixels per model pixel; 1 screen pixel per model pixel (the 1x row); the 1x row with "
            "each pixel repeated %d times." % (BIG, REPEAT),
            "In-memory test heroes (copies of the style fixtures), never a made hero. Idle stance, vanilla entity "
            "light."]
    body = []
    for label, big, small in rows:
        h_big = max(im.height for g in big for im in g)
        h_small = max(im.height for g in small for im in g)
        body.append((label, big, small, h_big, h_small))
    H = 20 + 26 + 16 * len(head) + 10 + 18
    for _, _, _, h_big, h_small in body:
        H += 22 + h_big + 10 + h_small + 10 + h_small * REPEAT + 24
    sheet = Image.new("RGBA", (W, H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((16, 10), "Art pass A (flat tones): before and after", fill=INK, font=f18)
    y = 36
    for line in head:
        d.text((16, y), line, fill=DIM, font=f13)
        y += 16
    y += 10
    x = 16
    for k, (label, _) in enumerate(LOOKS):
        d.text((x + col_w[k] // 2, y), label, fill=INK, font=f13, anchor="ma")
        x += col_w[k] + group_gap
    y += 18
    for label, big, small, h_big, h_small in body:
        d.text((16, y + 2), label, fill=INK, font=f13)
        y += 22
        for row, h, n in ((big, h_big, 1), (small, h_small, 1), (small, h_small * REPEAT, REPEAT)):
            x = 16
            for k, group in enumerate(row):
                gx = x + (col_w[k] - group_w([_repeat(im, n) for im in group])) // 2
                for im in group:
                    im = _repeat(im, n) if n > 1 else im
                    sheet.alpha_composite(im, (gx, y + h - im.height))
                    gx += im.width + gap
                x += col_w[k] + group_gap
            y += h + 10
        y += 14
    save(sheet, path)
    return sheet


def write_all(out=OUT_DIR, a=True, kit=False):
    """Write the sheets named (step 1: `a_before_after.png`; step 3: `kit.png`). Returns {name: path}."""
    written = {}
    if a:
        path = os.path.join(out, A_SHEET)
        a_before_after(path)
        written[A_SHEET] = path
    if kit:
        from render import partsheet
        path = os.path.join(out, KIT_SHEET)
        os.makedirs(out, exist_ok=True)
        partsheet.kit_sheet(path)
        written[KIT_SHEET] = path
    return written


def check(out=OUT_DIR, a=True, kit=False):
    """Render the sheets named in a temporary folder and list the committed ones that differ (stale) or are
    missing."""
    import tempfile
    problems = []
    with tempfile.TemporaryDirectory() as tmp:
        for name, path in sorted(write_all(tmp, a, kit).items()):
            have = os.path.join(out, name)
            if not os.path.exists(have):
                problems.append("%s: missing" % name)
                continue
            with open(path, "rb") as f1, open(have, "rb") as f2:
                if f1.read() != f2.read():
                    problems.append("%s: differs from a fresh render (run herogen artpass-previews --%s)" % (
                        name, "a" if name == A_SHEET else "kit"))
    return problems
