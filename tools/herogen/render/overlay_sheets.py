"""Art pass B previews (docs/heroes-v2/notes/artpass-ae.md 3.7), written to docs/heroes-v2/previews/overlay/ by
`herogen overlay` (`--check` renders them in a temporary folder and fails on a stale one):

- `symbols.png`: the eight symbols of the overlay (overlay.py), each from the front and from the front
  three-quarter at 8 screen pixels per symbol pixel, with what shows it, and the texture at 8x.
- `on_heroes.png`: each symbol above `style_tobin` (chibi), `style_wren` (teen), `natsuho_komezaki` (adult) and
  `the_wither` (boss), placed by the crown rule of 3.4 (overlay.crown, overlay.anchor) and sized against each hero's
  render scale and visual scale (overlay.size_factor), in the idle stance from the front three-quarter over a sky:
  4 screen pixels per hero model pixel (times the hero's visual scale), then 1 (the 1x row), then the 1x row with each
  pixel repeated 4 times.

The symbols are drawn unshaded (each pixel the texel's own colour): how the game lights them is the Java round's
choice (3.9 task 4; an entity cutout layer would shade a camera-facing quad to 0.50-0.74 of its colour by the vanilla
diffuse light). The heroes are lit as the game lights them (raster). The made heroes are read from their committed
files; the style fixtures are built in memory (they have no files). Nothing of any hero is written.
"""
import os

import numpy as np
from PIL import Image, ImageDraw

import overlay
from render import raster
from render.scene import PITCH, HeroAssets, to_image
from render.sheet import BG, DIM, INK, backdrop, font, ground_row, save

OUT_DIR = overlay.PREVIEW_DIR
SYMBOLS_SHEET = "symbols.png"
ON_HEROES_SHEET = "on_heroes.png"
FRONT = -34.0                       # the front three-quarter of the art pass sheets
SYMBOL_SCALE = 8                    # screen pixels per symbol pixel on symbols.png
BIG = 4                             # screen pixels per hero model pixel (a scale-1 hero) on on_heroes.png
REPEAT = 4
GROUND = 4.0                        # model pixels of grass below the lowest point of a cell
HEROES = (("style_tobin", "chibi"), ("style_wren", "teen"), ("natsuho_komezaki", "adult"), ("the_wither", "boss"))


def unshaded(fr, tex):
    """A raster Frame's image with every drawn pixel in its texel's own colour (no light)."""
    out = fr.rgba.copy()
    on = fr.ids >= 0
    t = np.asarray(tex)
    out[on] = t[fr.texels[..., 1][on], fr.texels[..., 0][on]]
    out[on, 3] = 255
    return out


def symbol_frame(geo, tex, name, view, pose=None, bounds=None, pad=2):
    """One symbol rendered alone (the others hidden), unshaded: (RGBA array, raster Frame)."""
    fr = raster.render(geo, tex, view, pose=pose, hidden=overlay.hidden_but(geo, name), bounds=bounds, pad=pad,
                       frame=True)
    return unshaded(fr, tex), fr


def _answers(src, name):
    out = []
    for key, e in sorted(src["map"].items(), key=lambda kv: (overlay.SHOW_MODES.index(kv[1]["show"]), kv[0])):
        if e["symbol"] != name:
            continue
        if e["show"] == "clip":
            out.append("clip %s" % key)
        elif e["show"] == "entry":
            out.append("mood %s, %g s" % (key, e["seconds"]))
        else:
            out.append("mood %s, all along" % key)
    return out


def symbols_sheet(path):
    """symbols.png (module docstring). Returns the image."""
    src = overlay.load_source()
    geo, tex, mp = overlay.outputs()
    f18, f13 = font(18), font(13)
    measure = ImageDraw.Draw(Image.new("RGBA", (1, 1)))
    views = (("front", raster.View(0.0, 0.0, SYMBOL_SCALE)), ("three-quarter", raster.View(FRONT, PITCH, SYMBOL_SCALE)))
    cols = []
    for s, info in zip(src["symbols"], mp["symbols"]):
        name = s["name"]
        hidden = overlay.hidden_but(geo, name)
        ims = []
        for _, v in views:
            b = raster.model_bounds(geo, [v], hidden)
            ims.append(Image.fromarray(symbol_frame(geo, tex, name, v, bounds=b, pad=4)[0], "RGBA"))
        lines = [s["color"].upper(), "%d x %d px, %d cubes" % (info["size"][0], info["size"][1], info["cubes"])]
        lines += _answers(src, name) + (["bobs"] if s.get("bob") else [])
        w = max([im.width for im in ims] + [int(measure.textlength(t, font=f13)) for t in lines + [name]])
        cols.append((name, ims, lines, w + 16))
    head = ["The eight symbols of the shared overlay (artpass-ae.md section 3), each from the front and from the front "
            "three-quarter, %d screen pixels per symbol pixel, unshaded." % SYMBOL_SCALE,
            "Each is its own 8 x 8 cell of the texture, its colour and one tone darker; the cubes are 1 px deep, the "
            "picture on the north face. Below: what shows it (artpass-ae.md 3.1).",
            "Bottom: emote_symbols.png (64 x 32) at 8x; rows 0-7 the pictures, row 8 each symbol's colour, row 9 the "
            "darker tone (the cubes' sides)."]
    img_h = max(im.height for _, ims, _, _ in cols for im in ims[:1]) + max(im.height for _, ims, _, _ in cols
                                                                           for im in ims[1:]) + 10
    text_h = 18 + 16 * max(len(lines) for _, _, lines, _ in cols)
    tex_im = Image.fromarray(np.asarray(tex), "RGBA").resize((overlay.TEX_W * 8, overlay.TEX_H * 8), Image.NEAREST)
    W = max(sum(w for _, _, _, w in cols) + 32, tex_im.width + 32, 900)
    H = 36 + 16 * len(head) + 14 + img_h + text_h + 24 + tex_im.height + 40
    sheet = Image.new("RGBA", (W, H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((16, 10), "Art pass B: the emote symbols", fill=INK, font=f18)
    y = 36
    for line in head:
        d.text((16, y), line, fill=DIM, font=f13)
        y += 16
    y += 14
    x = 16
    front_h = max(ims[0].height for _, ims, _, _ in cols)
    for name, ims, lines, w in cols:
        sheet.alpha_composite(ims[0], (x + (w - ims[0].width) // 2, y + front_h - ims[0].height))
        sheet.alpha_composite(ims[1], (x + (w - ims[1].width) // 2, y + front_h + 10))
        ty = y + img_h
        d.text((x + w // 2, ty), name, fill=INK, font=f13, anchor="ma")
        ty += 18
        for t in lines:
            d.text((x + w // 2, ty), t, fill=DIM, font=f13, anchor="ma")
            ty += 16
        x += w
    y += img_h + text_h + 24
    for i, s in enumerate(src["symbols"]):
        d.text((16 + i * overlay.CELL * 8 + overlay.CELL * 4, y - 16), str(i), fill=DIM, font=f13, anchor="ma")
    d.rectangle([15, y - 1, 16 + tex_im.width, y + tex_im.height], outline=DIM)
    sheet.alpha_composite(tex_im, (16, y))
    save(sheet, path)
    return sheet


def hero_assets(hero_id):
    """A preview hero: its committed files for a made hero of herosrc/heroes, else built in memory."""
    import build
    if hero_id in build.hero_ids():
        return HeroAssets.committed(hero_id)
    return HeroAssets.build(hero_id)


def placed_cells(a, geo, tex, src, scale_px, phase=1):
    """{symbol: RGBA array} of the hero in its idle stance with each symbol placed by the crown rule, from the front
    three-quarter at `scale_px` screen pixels per hero model pixel (times its visual scale), on one framing; plus
    (crown, size factor, bounds, view)."""
    vs = float(a.visual.get("scale", 1.0))
    view = raster.View(FRONT, PITCH, scale_px * vs)
    pose = a.stance()
    c = overlay.crown(a.geo, a.visual, phase)
    pl = src["placement"]
    sym_pose = overlay.symbol_pose(overlay.anchor(a.geo, pose, c, view.yaw, pl), view.yaw,
                                   overlay.size_factor(a.visual, pl))
    names = [s["name"] for s in src["symbols"]]
    bs = [a.bounds([view], (pose,), phase)] + [raster.model_bounds(geo, [view], overlay.hidden_but(geo, n), sym_pose)
                                               for n in names]
    # a little ground under the feet
    b = (min(q[0] for q in bs), max(q[1] for q in bs), min(q[2] for q in bs) - GROUND, max(q[3] for q in bs))
    pad = 3
    hero = a.render(view, pose, phase=phase, bounds=b, pad=pad, frame=True)
    cells = {}
    for n in names:
        rgba, fr = symbol_frame(geo, tex, n, view, sym_pose, b, pad)
        out = hero.rgba.copy()
        front = (fr.ids >= 0) & (fr.depth < hero.depth)
        out[front] = rgba[front]
        bg = backdrop(out.shape[1], out.shape[0], min(out.shape[0] - 1, max(1, ground_row(view, b, pad))))
        bg.alpha_composite(Image.fromarray(out, "RGBA"))
        cells[n] = bg
    return cells, (c, overlay.size_factor(a.visual, pl), b, view)


def _repeat(im, n):
    return im.resize((im.width * n, im.height * n), Image.NEAREST)


def on_heroes(path):
    """on_heroes.png (module docstring). Returns the image."""
    src = overlay.load_source()
    geo, tex, _ = overlay.outputs()
    names = [s["name"] for s in src["symbols"]]
    f18, f13 = font(18), font(13)
    rows = []
    for hid, label in HEROES:
        a = hero_assets(hid)
        big, (c, factor, _, _) = placed_cells(a, geo, tex, src, BIG)
        small, _ = placed_cells(a, geo, tex, src, 1)
        rep = {n: _repeat(small[n], REPEAT) for n in names}
        caption = ("%s (%s, %s, visual scale %.2f): crown %.2f px above the head pivot; symbol %.2f hero px per "
                   "symbol px" % (hid, label, a.visual["base"], float(a.visual.get("scale", 1.0)), c, factor))
        rows.append((caption, big, small, rep))
    gap = 6
    col_w = [max(max(r[1][n].width, r[3][n].width) for r in rows) for n in names]
    head = ["Each symbol above a chibi, a teen, an adult and a boss, placed by the crown rule (artpass-ae.md 3.4): the "
            "head's pivot in the idle stance, crown + %g px up, %g px to the camera's right," % (
                src["placement"]["above_crown_px"], src["placement"]["right_px"]),
            "at %g times the hero's render scale and visual scale (the 8 px cell clamped to %g-%g blocks). Front "
            "three-quarter over a sky; the hero lit as in game, the symbol unshaded." % (
                src["placement"]["scale"], src["placement"]["size_blocks"][0], src["placement"]["size_blocks"][1]),
            "Rows per hero: %d screen pixels per hero model pixel (times its visual scale); 1 (the 1x row); the 1x "
            "row with each pixel repeated %d times. Made heroes from their committed files, fixtures in memory." % (
                BIG, REPEAT)]
    W = sum(col_w) + gap * (len(names) - 1) + 32
    H = 36 + 16 * len(head) + 12 + 18
    for _, big, small, rep in rows:
        H += 22 + max(im.height for im in big.values()) + 8 + max(im.height for im in small.values()) + 8 \
            + max(im.height for im in rep.values()) + 20
    sheet = Image.new("RGBA", (max(W, 900), H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((16, 10), "Art pass B: the emote symbols above the heroes", fill=INK, font=f18)
    y = 36
    for line in head:
        d.text((16, y), line, fill=DIM, font=f13)
        y += 16
    y += 12
    x = 16
    for n, w in zip(names, col_w):
        d.text((x + w // 2, y), n, fill=INK, font=f13, anchor="ma")
        x += w + gap
    y += 18
    for caption, big, small, rep in rows:
        d.text((16, y + 2), caption, fill=INK, font=f13)
        y += 22
        for row in (big, small, rep):
            h = max(im.height for im in row.values())
            x = 16
            for n, w in zip(names, col_w):
                im = row[n]
                sheet.alpha_composite(im, (x + (w - im.width) // 2, y + h - im.height))
                x += w + gap
            y += h + 8
        y += 12
    save(sheet, path)
    return sheet


def write_all(out=OUT_DIR):
    """Write both sheets. Returns {name: path}."""
    os.makedirs(out, exist_ok=True)
    written = {}
    for name, fn in ((SYMBOLS_SHEET, symbols_sheet), (ON_HEROES_SHEET, on_heroes)):
        path = os.path.join(out, name)
        fn(path)
        written[name] = path
    return written


def check(out=OUT_DIR):
    """Render both sheets in a temporary folder and list the committed ones that differ (stale) or are missing."""
    import tempfile
    problems = []
    with tempfile.TemporaryDirectory() as tmp:
        for name, path in sorted(write_all(tmp).items()):
            have = os.path.join(out, name)
            if not os.path.exists(have):
                problems.append("%s: missing (run herogen overlay)" % name)
                continue
            with open(path, "rb") as f1, open(have, "rb") as f2:
                if f1.read() != f2.read():
                    problems.append("%s: differs from a fresh render (run herogen overlay)" % name)
    return problems
