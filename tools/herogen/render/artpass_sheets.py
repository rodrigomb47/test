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

- The demo's sheets (step 6, section 5.5): `style_halden` (herosrc/style/artpass/, A-E on) and its off twin
  (`artpass.off_twin`, built in memory, never a file), both built fresh:
  - `halden_turnaround.png`: the eight views of the turnaround with A-E on, and the same eight of the off twin below.
  - `halden_faces.png`: the head from the front in the twelve moods, then the eight B symbols over his head (placed by
    the crown rule, overlay_sheets.placed_cells, from the staged overlay files).
  - `halden_lineup.png`: Halden on and off between `natsuho_komezaki` and `kagenori_tsurumine` (read from their
    committed files) on grass, each at its own render scale; the idle stance from the front three-quarter, the combat
    stance from the front, and the idle row at 1 screen pixel per model pixel, then repeated 4 times.
  - `halden_before_after.png`: off | A | A+C | A+C+D | A+C+D+E from the front three-quarter (one hero id for the four
    "on" columns, so A's jitter is the same seed in each); a second row at LOD distance (fine_ bones hidden, where C's
    slabs must still show), and the first row at 1x, then repeated 4 times.
  - `halden_move.gif`: the fists `attack.1` over combat.idle with A-E on (gif.action_film).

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


# ------------------------------------------------------------------ the demo (step 6, section 5.5)

DEMO_ID = "style_halden"
DEMO_SHEETS = ("halden_turnaround.png", "halden_faces.png", "halden_lineup.png", "halden_before_after.png",
               "halden_move.gif")
LINEUP_BESIDE = ("natsuho_komezaki", "kagenori_tsurumine")      # made heroes, read from their committed files
TURN_SCALE = 7                     # the turnaround's screen pixels per model pixel (render/sheet.turnaround)
FACE_SCALE = 13                    # the head close-ups (render/hero_previews.faces)
LINEUP_SCALE = 8                   # the lineup's screen pixels per model pixel, times the hero's visual scale
MOVE_ACTION = "attack.1"
# The before/after columns: (label, art pass block or None, parts categories worn beyond the off twin's)
STAGES = (("off (the twin)", None, ()), ("A", ("tones",), ()), ("A+C", ("tones", "hair"), ("hair_mass",)),
          ("A+C+D", ("tones", "hair"), ("hair_mass", "trims", "props")),
          ("A+C+D+E (the demo)", ("tones", "hair", "torso"), ("hair_mass", "trims", "props")))


def demo_hero():
    """The demo source (herosrc/style/artpass/style_halden.hero.json)."""
    import build
    return build.load_hero(DEMO_ID)


def staged_hero(hero, blocks, categories):
    """The demo with only some options on, in memory: its off twin (`artpass.off_twin`) when `blocks` is None, else
    the demo under its own id with the art pass block cut to `blocks` and only the worn art-pass parts of
    `categories` (the order of art.parts kept). One id for every "on" stage, so A's jitter has one seed throughout."""
    import artpass
    if blocks is None:
        return artpass.off_twin(hero)
    out = copy.deepcopy(hero)
    art = out["art"]
    art["artpass"] = {k: v for k, v in art["artpass"].items() if k in ("version",) + tuple(blocks)}
    art["parts"] = [e for e in art["parts"] if artpass.part_category(e) not in artpass.ARTPASS_CATEGORIES
                    or artpass.part_category(e) in categories]
    return out


def demo_assets():
    """(HeroAssets of the demo, HeroAssets of its off twin), both built in memory."""
    import artpass
    hero = demo_hero()
    on = HeroAssets.build(hero)
    off = HeroAssets.build(artpass.off_twin(hero))
    on.name, off.name = "Halden, A-E on", "Halden off (the twin)"
    return on, off


def _bottom_row(cells, gap, label_font, label_h=18):
    """Cells [(label or None, image)] side by side on a feet line, each label centred under its image (a column as
    wide as the wider of the two). Returns the row image."""
    measure = ImageDraw.Draw(Image.new("RGBA", (1, 1)))
    widths = [max(im.width, int(measure.textlength(label, font=label_font)) + 6 if label else 0)
              for label, im in cells]
    w = sum(widths) + gap * (len(cells) - 1)
    h = max(im.height for _, im in cells)
    row = Image.new("RGBA", (w, h + label_h), (0, 0, 0, 0))
    d = ImageDraw.Draw(row)
    x = 0
    for (label, im), cw in zip(cells, widths):
        row.alpha_composite(im, (x + (cw - im.width) // 2, h - im.height))
        if label:
            d.text((x + cw // 2, h + 3), label, fill=DIM, font=label_font, anchor="ma")
        x += cw + gap
    return row


def _wrap(text, f, width):
    """`text` broken into lines of at most `width` screen pixels in font `f` (at spaces)."""
    measure = ImageDraw.Draw(Image.new("RGBA", (1, 1)))
    lines, line = [], ""
    for word in text.split(" "):
        trial = word if not line else line + " " + word
        if line and measure.textlength(trial, font=f) > width:
            lines.append(line)
            line = word
        else:
            line = trial
    return lines + ([line] if line else [])


def _sheet(title, head, blocks, path, gap_y=14):
    """A sheet: the title, the caption (`head`, one paragraph, wrapped to the sheet), then each (caption or None,
    image) block under the last."""
    f18, f13 = font(18), font(13)
    W = max([b.width for _, b in blocks] + [900]) + 32
    head = _wrap(" ".join(head), f13, W - 32)
    blocks = [(_wrap(c, f13, W - 32) if c else [], b) for c, b in blocks]
    H = 36 + 16 * len(head) + 10 + sum(b.height + 16 * len(c) + (4 if c else 0) + gap_y for c, b in blocks) + 10
    sheet = Image.new("RGBA", (W, H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((16, 10), title, fill=INK, font=f18)
    y = 36
    for line in head:
        d.text((16, y), line, fill=DIM, font=f13)
        y += 16
    y += 10
    for caption, b in blocks:
        for line in caption:
            d.text((16, y), line, fill=INK, font=f13)
            y += 16
        y += 4 if caption else 0
        sheet.alpha_composite(b, (16, y))
        y += b.height + gap_y
    save(sheet, path)
    return sheet


def halden_turnaround(path, on=None, off=None):
    """halden_turnaround.png: the eight views of the turnaround (sheet.TURN_VIEWS) with A-E on, the off twin's below,
    feet on one line, at TURN_SCALE."""
    from render.sheet import TURN_VIEWS
    if on is None:
        on, off = demo_assets()
    f13 = font(13)
    rows = []
    views = [(label, raster.View(yaw, PITCH, TURN_SCALE)) for label, yaw in TURN_VIEWS]
    poses = {id(a): a.stance() for a in (on, off)}
    yb = None
    for a in (on, off):
        b = a.bounds([v for _, v in views], (poses[id(a)],))[2:]
        yb = b if yb is None else (min(yb[0], b[0]), max(yb[1], b[1]))
    for a in (on, off):
        cells = []
        for label, v in views:
            xb = a.bounds([v], (poses[id(a)],))
            cells.append((label, to_image(a.render(v, poses[id(a)], face=a.mood("calm"),
                                                   bounds=(xb[0], xb[1], yb[0], yb[1])))))
        rows.append((a.name, _bottom_row(cells, 14, f13)))
    head = ["Eight views round the hero, 45 degrees apart, at %d screen pixels per model pixel, idle stance, feet on one "
            "line: A-E on (top), the off twin (below: artpass.off_twin, the same source without the art pass" % TURN_SCALE,
            "block and without its hair_mass, trims and props parts; built in memory, never a file). Vanilla entity "
            "light; the faction sash in the preview blue."]
    return _sheet("Art pass demo: Halden (style_halden), turnaround on and off", head, rows, path)


def halden_faces(path, on=None):
    """halden_faces.png: the head from the front in the twelve moods (visual.json's table), then the eight B symbols
    over his head in the idle stance from the front three-quarter (overlay_sheets.placed_cells), at 4 and at 1 screen
    pixel per model pixel (the 1x row repeated 4 times)."""
    import overlay
    from render import overlay_sheets
    from render.hero_previews import MOODS
    from render.sheet import head_bounds, head_image
    if on is None:
        on, _ = demo_assets()
    f13 = font(13)
    pose = on.stance()
    front = raster.View(0.0, 4.0, FACE_SCALE)
    hb = head_bounds(on, front, pose)
    moods = [(m, head_image(on, front, pose, on.mood(m), bounds=hb)) for m in MOODS]
    blocks = [("The twelve moods (visual.json's mood table), the head from the front at %d screen pixels per model "
               "pixel:" % FACE_SCALE, _bottom_row(moods[:6], 10, f13)), (None, _bottom_row(moods[6:], 10, f13))]
    src = overlay.load_source()
    geo, tex, _ = overlay.outputs()
    names = [s["name"] for s in src["symbols"]]
    big, (crown, factor, _, _) = overlay_sheets.placed_cells(on, geo, tex, src, overlay_sheets.BIG)
    small, _ = overlay_sheets.placed_cells(on, geo, tex, src, 1)
    blocks.append(("The eight B symbols over his head (the crown rule of artpass-ae.md 3.4: crown %.2f px above the "
                   "head pivot; %.2f hero px per symbol px), idle stance, front three-quarter, %d screen pixels per "
                   "model pixel:" % (crown, factor, overlay_sheets.BIG), _bottom_row([(n, big[n]) for n in names], 8,
                                                                                    f13)))
    blocks.append(("The same at 1 screen pixel per model pixel (the 1x row), then each pixel repeated %d times:"
                   % REPEAT, _bottom_row([(None, small[n]) for n in names], 8, f13, label_h=4)))
    blocks.append((None, _bottom_row([(n, _repeat(small[n], REPEAT)) for n in names], 8, f13)))
    head = ["Halden (style_halden) with A-E on, built in memory. The symbols are the staged overlay "
            "(tools/herogen/staging/overlay/), drawn unshaded as on overlay/on_heroes.png; the hero lit as in game."]
    return _sheet("Art pass demo: Halden's faces and the emote symbols", head, blocks, path)


def halden_lineup(path, on=None, off=None):
    """halden_lineup.png (module docstring): natsuho_komezaki | Halden on | Halden off | kagenori_tsurumine on grass."""
    from render.sheet import backdrop, ground_col, ground_row, height_blocks, shadow
    if on is None:
        on, off = demo_assets()
    heroes = [HeroAssets.committed(LINEUP_BESIDE[0]), on, off, HeroAssets.committed(LINEUP_BESIDE[1])]
    rows = [("idle stance, 3/4 front", -24.0, 10.0, False, LINEUP_SCALE),
            ("combat stance, front", 0.0, 6.0, True, LINEUP_SCALE),
            ("idle stance, 3/4 front, 1x", -24.0, 10.0, False, 1)]
    cells = []
    for label, yaw, pitch, drawn, scale in rows:
        out = []
        for a in heroes:
            k = scale * float(a.visual.get("scale", 1.0))
            v = raster.View(yaw, pitch, k)
            pose = a.stance(drawn)
            b = a.bounds([v], (pose,), drawn=drawn)
            b = (b[0] - 1, b[1] + 1, min(b[2], -1.0), b[3] + 1)
            im = to_image(a.render(v, pose, face=a.mood("calm"), drawn=drawn, bounds=b, pad=2))
            fr, fc = ground_row(v, b, 2), ground_col(v, b, 2)
            if scale == 1:
                im, fr, fc = _repeat(im, REPEAT), fr * REPEAT, fc * REPEAT
            out.append((im, fr, fc))
        cells.append(out)
    f16, f13 = font(16), font(13)
    measure = ImageDraw.Draw(Image.new("RGBA", (1, 1)))

    def label_of(a):
        vis = a.visual
        name = a.name if a in (on, off) else (a.hero or {}).get("name", a.id)
        return name, "%s %s, %d%%: %.2f blocks" % (vis["base"], vis["build"], round(vis.get("scale", 1.0) * 100),
                                                 height_blocks(a))
    gap = 30
    slots = []
    for i, a in enumerate(heroes):
        n, dsc = label_of(a)
        slots.append(max(max(cells[r][i][0].width for r in range(len(rows))),
                         int(measure.textlength(n, font=f16)) + 12, int(measure.textlength(dsc, font=f13)) + 12))
    title = ("Halden with A-E on and off, between two made heroes (Natsuho and Kagenori, from their committed files), "
             "each at its own render scale")
    W = max(sum(slots) + gap * (len(heroes) + 1) + 190, int(measure.textlength(title, font=font(18))) + 40)
    heights = [max(im.height for im, _, _ in row) for row in cells]
    top = 46
    H = top + sum(h + 60 for h in heights) + 10
    sheet = backdrop(W, H, 30)
    d = ImageDraw.Draw(sheet)
    d.text((16, 12), title, fill=(250, 250, 250, 255), font=font(18), stroke_width=2, stroke_fill=(40, 60, 90, 255))
    y = top
    for (label, _, _, _, scale), row, h in zip(rows, cells, heights):
        d.text((12, y + h // 2), label, fill=(250, 250, 250, 255), font=f13, stroke_width=2,
               stroke_fill=(30, 50, 26, 255))
        if scale == 1:
            d.text((12, y + h // 2 + 16), "(each pixel x%d)" % REPEAT, fill=(250, 250, 250, 255), font=f13,
                   stroke_width=2, stroke_fill=(30, 50, 26, 255))
        feet_y = y + max(fr for _, fr, _ in row)
        x = gap + 180
        for (im, fr, fc), slot, a in zip(row, slots, heroes):
            ix = x + (slot - im.width) // 2
            sw = int(7.0 * (scale if scale > 1 else REPEAT) * 2.2)
            sh = max(10, sw // 3)
            sheet.alpha_composite(shadow((sw, sh)), (ix + fc - sw // 2 - 8, feet_y - sh // 2 - 8))
            sheet.alpha_composite(im, (ix, feet_y - fr))
            if row is cells[0]:
                n, dsc = label_of(a)
                d.text((x + slot // 2, feet_y + 12), n, fill=(250, 250, 250, 255), font=f16, anchor="ma",
                       stroke_width=2, stroke_fill=(30, 50, 26, 255))
                d.text((x + slot // 2, feet_y + 32), dsc, fill=(250, 250, 250, 255), font=f13, anchor="ma",
                       stroke_width=2, stroke_fill=(30, 50, 26, 255))
            x += slot + gap
        y += h + 60
    save(sheet, path)
    return sheet


def halden_before_after(path):
    """halden_before_after.png (module docstring): the five stages of STAGES from the front three-quarter at BIG, at
    LOD distance (fine_ hidden), and at 1x then repeated REPEAT times."""
    hero = demo_hero()
    f13 = font(13)
    built = []
    for label, blocks, cats in STAGES:
        a = HeroAssets.build(staged_hero(hero, blocks, cats))
        built.append((label, a))
    v_big, v_one = raster.View(FRONT, PITCH, BIG), raster.View(FRONT, PITCH, 1)
    rows = []
    for caption, view, far, n in (("Front three-quarter, %d screen pixels per model pixel:" % BIG, v_big, False, 1),
                                  ("At LOD distance (beyond 20 blocks: the fine_ bones hidden; C's slabs keep the hair "
                                   "wide):", v_big, True, 1),
                                  ("At 1 screen pixel per model pixel (the 1x row):", v_one, False, 1),
                                  ("The 1x row with each pixel repeated %d times:" % REPEAT, v_one, False, REPEAT)):
        yb = None
        poses = {}
        for _, a in built:
            poses[id(a)] = a.stance()
            b = a.bounds([view], (poses[id(a)],), far=far)[2:]
            yb = b if yb is None else (min(yb[0], b[0]), max(yb[1], b[1]))
        cells = []
        for label, a in built:
            xb = a.bounds([view], (poses[id(a)],), far=far)
            im = to_image(a.render(view, poses[id(a)], face=a.mood("calm"), far=far,
                                   bounds=(xb[0], xb[1], yb[0], yb[1])))
            cells.append((label if (n > 1 or view is v_big) else None, _repeat(im, n) if n > 1 else im))
        rows.append((caption, _bottom_row(cells, 26 if view is v_big or n > 1 else 8, f13,
                                          label_h=18 if cells[0][0] else 4)))
    head = ["Halden (style_halden) as each option is added: the off twin | A (flat tones) | A+C (fuller hair: volume "
            "1.25, heavy bangs, the three hair_mass parts) | A+C+D (the frayed cuffs and hem,",
            "the pouch on its chest strap, the lacing) | A+C+D+E (the tapered torso: the demo). One hero id for the four "
            "\"on\" columns (A's jitter keeps its seed); all built in memory. Idle stance, vanilla entity light."]
    return _sheet("Art pass demo: Halden before and after", head, rows, path)


def halden_move(path, on=None):
    """halden_move.gif: the fists attack.1 over combat.idle with A-E on (gif.action_film, 20 fps)."""
    from render import gif
    if on is None:
        on, _ = demo_assets()
    frames = gif.action_film([on], MOVE_ACTION)
    gif.write_gif(frames, path)
    return frames


def write_demo(out=OUT_DIR):
    """Write the demo's five sheets (DEMO_SHEETS). Returns {name: path}."""
    os.makedirs(out, exist_ok=True)
    on, off = demo_assets()
    written = {}
    for name, fn in zip(DEMO_SHEETS, (lambda p: halden_turnaround(p, on, off), lambda p: halden_faces(p, on),
                                      lambda p: halden_lineup(p, on, off), halden_before_after,
                                      lambda p: halden_move(p, on))):
        path = os.path.join(out, name)
        fn(path)
        written[name] = path
    return written


def write_all(out=OUT_DIR, a=True, kit=False, demo=False):
    """Write the sheets named (step 1: `a_before_after.png`; step 3: `kit.png`; step 6: the demo's `DEMO_SHEETS`).
    Returns {name: path}."""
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
    if demo:
        written.update(write_demo(out))
    return written


def _flag(name):
    return "--a" if name == A_SHEET else "--kit" if name == KIT_SHEET else "--demo"


def check(out=OUT_DIR, a=True, kit=False, demo=False):
    """Render the sheets named in a temporary folder and list the committed ones that differ (stale) or are
    missing."""
    import tempfile
    problems = []
    with tempfile.TemporaryDirectory() as tmp:
        for name, path in sorted(write_all(tmp, a, kit, demo).items()):
            have = os.path.join(out, name)
            if not os.path.exists(have):
                problems.append("%s: missing" % name)
                continue
            with open(path, "rb") as f1, open(have, "rb") as f2:
                if f1.read() != f2.read():
                    problems.append("%s: differs from a fresh render (run herogen artpass-previews %s)" % (
                        name, _flag(name)))
    return problems
