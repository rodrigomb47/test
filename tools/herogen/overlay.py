"""Art pass B (docs/heroes-v2/notes/artpass-ae.md section 3, step 5): the emote symbols, one shared overlay that the
renderer draws above any hero's head. No hero file holds its bones, so it reaches the made heroes without changing
their files.

Source: herosrc/overlay/emote_symbols.json (its comment says what each key means). `build_overlay()` turns it into
three files, `herogen overlay` writes them with the previews and `herogen overlay --check` compares them with a fresh
build and re-renders the previews (render/overlay_sheets.py):

- `emote_symbols.geo.json`: geometry 1.12.0, texture 64 x 32. The root bone `symbols` and one child bone
  `sym_<name>` per symbol, every pivot at (0, 0, 0): each symbol is built with the bottom centre of its cubes at the
  origin, so one anchor serves all eight. Cubes are 1 px deep (z -0.5 to 0.5), with no rotation and per-face UV.
  The picture is on the north face (file -z: the side a camera in front of an unturned hero sees, as a hero's face),
  read the right way round from there; the south face shows the same texels mirrored, so each texel sits on the same
  spot of both faces (a negative uv_size width, as the bottom face's negative height in geo.py); the four thin sides
  map to the symbol's darker swatch.
- `emote_symbols.png`: rows 0-7 one 8 x 8 picture per symbol (cell i at u = 8 i, density 1, the symbol's colour and
  one tone darker, palette.ramp tone -1); row 8 the colour swatch and row 9 the darker swatch of each symbol, at
  u = 8 i; everything else empty.
- `emote_symbols.map.json`: the symbols (bone, cell, size, cube count, `bob`), `hidden_by_default` (the name of every
  `sym_` bone: geometry files have no visibility flag, so the Java layer hides them when it loads the model and
  unhides one at a time), the map (clip and mood names to a symbol, `show` mode and seconds), `not_shown`, `priority`
  and `placement`.

They are staged in `OUT_DIR` (tools/herogen/staging/overlay/), outside src/ while the art round runs beside the Java
round. The Java round moves them to the three resource paths of 3.2 (`out_paths` changes in this one place) and
deletes the staging copies (3.9).

The crown (3.4) is a mirror of the rule the Java layer computes from the baked geometry, once per hero and phase:
`crown(geo, visual, phase)` is the highest y of any cube corner (inflate included, as drawn) over the cubes of the
head bone's subtree that the phase look shows, each cube turned by its own rotation and by the bind rotations of its
bones below the head, measured from the head pivot in the head's own frame (the head's own rotation and its
ancestors' are left out: the symbol follows the head's animated pivot and ignores its pitch and roll). The phase look
is `HeroModel.plan`'s phase rule (render/scene.py mirrors it): a bone `visual.json` lists with phase N shows from
phase N on (phase 1: only in phase 1), each phase look up to this one then shows and hides its lists, the later
winning, and a bone the file does not list follows its `pN_` name; a hidden bone hides its children. A signature
artifact's bones (`visual.json` `bones.artifacts`, and any `artifact_` bone) are left out: they come and go with what
is worn. `fine_` bones count (the crown is cached per hero and phase, not per distance).

At the top this module imports only the standard library, numpy and util; everything else is imported where it is
used (the Java unit suite imports `build` and `cli` from this tree, artpass-ae.md 6.0).
"""
import json
import os

import numpy as np

from util import GENERATOR, HEROSRC, ROOT, HerogenError, dumps_json, load_json, png_bytes, rel, sha256_bytes

SOURCE = os.path.join(HEROSRC, "overlay", "emote_symbols.json")
EMOTES = os.path.join(HEROSRC, "anim", "core", "emotes.json")
# Repository-relative, like build.out_paths. While the art round runs the outputs stay outside src/ (artpass-ae.md
# 1.4, 3.2); the Java round points `out_paths` at the three resource paths of 3.2 and deletes the staging copies.
OUT_DIR = "tools/herogen/staging/overlay"
PREVIEW_DIR = os.path.join(ROOT, "docs", "heroes-v2", "previews", "overlay")
NAME = "emote_symbols"
IDENTIFIER = "geometry.factionclash.overlay.emote_symbols"
CELL = 8                       # each symbol's picture is one 8 x 8 cell of the texture
TEX_W, TEX_H = 64, 32
SWATCH_ROW, DARK_ROW = 8, 9    # the 1 x 1 colour swatches: the symbol's colour, and one tone darker (the sides)
MAX_CUBES_SYMBOL = 9
MAX_CUBES = 64
ROOT_BONE = "symbols"
BONE_PREFIX = "sym_"
HEAD = "head"
SHOW_MODES = ("clip", "entry", "while")
PIXELS = {".": None, "#": 2, "o": 1}   # pixel code -> index in palette.ramp's five tones (2: the colour, 1: darker)


def out_paths(out_dir=None):
    """{key: repository-relative path} of the three outputs (geo, texture, map)."""
    d = OUT_DIR if out_dir is None else out_dir
    return {"geo": d + "/" + NAME + ".geo.json", "texture": d + "/" + NAME + ".png", "map": d + "/" + NAME + ".map.json"}


# ------------------------------------------------------------------ the source

def load_source(path=None):
    """The parsed source. Its shape is checked here (a malformed file raises HerogenError); what the shapes mean (the
    names, the cube budgets, the cells, the tiling) is `problems`' job, so a test or `--check` names it."""
    path = path or SOURCE
    src = load_json(path)
    where = rel(path)

    def bad(msg):
        raise HerogenError("%s: %s" % (where, msg))

    if src.get("format") != 1:
        bad("format must be 1")
    pl = src.get("placement")
    if not isinstance(pl, dict) or set(pl) != {"scale", "size_blocks", "above_crown_px", "right_px"}:
        bad("placement needs exactly scale, size_blocks, above_crown_px and right_px")
    if not (isinstance(pl["size_blocks"], list) and len(pl["size_blocks"]) == 2
            and 0 < pl["size_blocks"][0] <= pl["size_blocks"][1]) or pl["scale"] <= 0:
        bad("placement: scale above 0 and size_blocks [low, high] with 0 < low <= high")
    syms = src.get("symbols")
    if not isinstance(syms, list) or not syms:
        bad("symbols must be a non-empty list")
    names = set()
    for s in syms:
        n = s.get("name")
        if not isinstance(n, str) or not n.isidentifier() or n in names:
            bad("symbol name %r must be a new identifier" % (n,))
        names.add(n)
        extra = set(s) - {"name", "color", "pixels", "cubes", "bob"}
        if extra:
            bad("symbol %s: unknown keys %s" % (n, ", ".join(sorted(extra))))
        try:
            from palette import parse_hex
            parse_hex(s.get("color", ""))
        except (HerogenError, ValueError, TypeError, AttributeError):
            bad("symbol %s: color %r is not #RRGGBB" % (n, s.get("color")))
        px = s.get("pixels")
        if (not isinstance(px, list) or len(px) != CELL
                or any(not isinstance(r, str) or len(r) != CELL or set(r) - set(PIXELS) for r in px)):
            bad("symbol %s: pixels must be %d rows of %d characters from '.#o'" % (n, CELL, CELL))
        cubes = s.get("cubes")
        if not isinstance(cubes, list) or not cubes or any(
                not isinstance(c, list) or len(c) != 4 or any(not isinstance(v, int) or isinstance(v, bool)
                                                              for v in c) or c[2] < 1 or c[3] < 1 for c in cubes):
            bad("symbol %s: cubes must be [x, y, w, h] lists of whole numbers, w and h at least 1" % n)
        if not isinstance(s.get("bob", False), bool):
            bad("symbol %s: bob must be true or false" % n)
    mp = src.get("map")
    if not isinstance(mp, dict) or not mp:
        bad("map must be a non-empty object")
    for k, v in mp.items():
        if not isinstance(v, dict) or set(v) - {"symbol", "show", "seconds"} or "symbol" not in v or "show" not in v:
            bad("map %s: needs symbol and show (and seconds for an entry)" % k)
    if not isinstance(src.get("not_shown"), list) or not isinstance(src.get("priority"), list):
        bad("not_shown and priority must be lists")
    return src


def emote_clips():
    """The clip names of the core emote library (herosrc/anim/core/emotes.json)."""
    return sorted(load_json(EMOTES).get("animations", {}))


def moods():
    import face
    return list(face.MOODS)


def colours(sym):
    """(colour, one tone darker) of a symbol as RGB tuples (palette.ramp tones 0 and -1)."""
    from palette import ramp
    r = ramp(sym["color"])
    return tuple(r[PIXELS["#"]]), tuple(r[PIXELS["o"]])


def drawn(sym):
    """The set of drawn (non-empty) pixels (x, y) of a symbol's cell."""
    return {(x, y) for y, row in enumerate(sym["pixels"]) for x, ch in enumerate(row) if ch != "."}


def covered(sym):
    """{(x, y): number of cubes covering it} over a symbol's cubes (cell pixels)."""
    out = {}
    for x, y, w, h in sym["cubes"]:
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                out[(xx, yy)] = out.get((xx, yy), 0) + 1
    return out


def bbox(sym):
    """(x0, y0, x1, y1) of a symbol's cubes in cell pixels (y from the top)."""
    cs = sym["cubes"]
    return (min(c[0] for c in cs), min(c[1] for c in cs), max(c[0] + c[2] for c in cs), max(c[1] + c[3] for c in cs))


# ------------------------------------------------------------------ the build

def texture(src):
    """The 64 x 32 RGBA texture (numpy uint8, rows top first)."""
    img = np.zeros((TEX_H, TEX_W, 4), dtype=np.uint8)
    for i, sym in enumerate(src["symbols"]):
        tones = colours(sym)
        u0 = CELL * i
        for y, row in enumerate(sym["pixels"]):
            for x, ch in enumerate(row):
                if PIXELS[ch] is not None and 0 <= u0 + x < TEX_W:
                    img[y, u0 + x] = tones[0 if ch == "#" else 1] + (255,)
        if u0 < TEX_W:
            img[SWATCH_ROW, u0] = tones[0] + (255,)
            img[DARK_ROW, u0] = tones[1] + (255,)
    return img


def geometry(src):
    """The geometry file as a dict (module docstring)."""
    from uvpack import to_file_uv
    bones = [{"name": ROOT_BONE, "pivot": [0, 0, 0]}]
    for i, sym in enumerate(src["symbols"]):
        x0, _, x1, y1 = bbox(sym)
        cx = (x0 + x1) / 2.0
        u0 = CELL * i
        side = (u0, DARK_ROW, 1, 1)
        cubes = []
        for x, y, w, h in sym["cubes"]:
            rects = {"north": (u0 + x, y, w, h), "south": (u0 + x + w, y, -w, h)}
            uv = {}
            for face in ("north", "south", "east", "west", "up", "down"):
                fuv, size = to_file_uv(face, rects.get(face, side))
                uv[face] = {"uv": fuv, "uv_size": size}
            cubes.append({"origin": [x - cx, y1 - y - h, -0.5], "size": [w, h, 1], "uv": uv})
        bones.append({"name": BONE_PREFIX + sym["name"], "parent": ROOT_BONE, "pivot": [0, 0, 0], "cubes": cubes})
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {"identifier": IDENTIFIER, "texture_width": TEX_W, "texture_height": TEX_H,
                            "visible_bounds_width": 1, "visible_bounds_height": 1,
                            "visible_bounds_offset": [0, 0.5, 0]},
            "bones": bones,
        }],
    }


def map_json(src, source_bytes):
    """The map file as a dict (module docstring)."""
    syms = []
    for i, sym in enumerate(src["symbols"]):
        x0, y0, x1, y1 = bbox(sym)
        syms.append({"name": sym["name"], "bone": BONE_PREFIX + sym["name"], "cell": i, "size": [x1 - x0, y1 - y0],
                     "cubes": len(sym["cubes"]), **({"bob": True} if sym.get("bob") else {})})
    return {
        "format": 1,
        "generator": GENERATOR,
        "source": rel(SOURCE).replace(os.sep, "/"),
        "source_sha256": sha256_bytes(source_bytes),
        "geometry": IDENTIFIER,
        "texture": {"width": TEX_W, "height": TEX_H, "cell": CELL, "swatch_row": SWATCH_ROW, "dark_row": DARK_ROW},
        "root": ROOT_BONE,
        "symbols": syms,
        "hidden_by_default": [BONE_PREFIX + s["name"] for s in src["symbols"]],
        "map": src["map"],
        "not_shown": list(src["not_shown"]),
        "priority": list(src["priority"]),
        "placement": src["placement"],
    }


def build_overlay(path=None, out_dir=None):
    """{repository-relative path: bytes} of the three outputs, a pure function of the source."""
    path = path or SOURCE
    src = load_source(path)
    with open(path, "rb") as f:
        source_bytes = f.read()
    from PIL import Image
    paths = out_paths(out_dir)
    return {
        paths["geo"]: dumps_json(geometry(src)).encode("utf-8"),
        paths["texture"]: png_bytes(Image.fromarray(texture(src), "RGBA")),
        paths["map"]: dumps_json(map_json(src, source_bytes)).encode("utf-8"),
    }


def outputs(files=None):
    """(GeoModel, texture RGBA array, map dict) of a build (or of `files`, {path: bytes} as build_overlay gives)."""
    import io

    from PIL import Image

    from geo import GeoModel
    files = files if files is not None else build_overlay()
    paths = out_paths()
    geo = GeoModel(json.loads(files[paths["geo"]]))
    tex = np.array(Image.open(io.BytesIO(files[paths["texture"]])).convert("RGBA"))
    return geo, tex, json.loads(files[paths["map"]])


# ------------------------------------------------------------------ the rules

def problems(src=None, files=None):
    """What the source and its build break (artpass-ae.md 3.5 and 3.8): unknown or misused names, symbols over 9 cubes
    or outside their cell, more than 64 cubes, cubes that do not cover exactly the drawn pixels, a `sym_` bone left
    out of `hidden_by_default`, outputs under src/. [messages]; empty when clean."""
    import artpass
    src = src if src is not None else load_source()
    out = []
    clips, mds = set(emote_clips()), set(moods())
    syms = {s["name"] for s in src["symbols"]}
    # names (3.5): a clip of the core emote library or a mood, each used the way its kind allows
    for name, e in sorted(src["map"].items()):
        show = e.get("show")
        if show not in SHOW_MODES:
            out.append("map %s: show %r is not one of %s" % (name, show, ", ".join(SHOW_MODES)))
        elif show == "clip" and name not in clips:
            out.append("map %s: not a clip of %s" % (name, rel(EMOTES)))
        elif show != "clip" and name not in mds:
            out.append("map %s: not a mood (face.MOODS)" % name)
        if e.get("symbol") not in syms:
            out.append("map %s: symbol %r is not one of the symbols" % (name, e.get("symbol")))
        secs = e.get("seconds")
        if show == "entry" and not (isinstance(secs, (int, float)) and not isinstance(secs, bool) and secs > 0):
            out.append("map %s: an entry symbol needs seconds above 0" % name)
        if show in ("clip", "while") and secs is not None:
            out.append("map %s: seconds only go with show entry" % name)
    for name in src["not_shown"]:
        if name not in clips | mds:
            out.append("not_shown %s: neither a clip of %s nor a mood" % (name, rel(EMOTES)))
        if name in src["map"]:
            out.append("not_shown %s: also in the map" % name)
    for name in sorted((clips | mds) - set(src["map"]) - set(src["not_shown"])):
        out.append("%s is neither in the map nor in not_shown (decide whether it shows a symbol)" % name)
    if sorted(src["priority"]) != sorted(SHOW_MODES):
        out.append("priority must list %s once each" % ", ".join(SHOW_MODES))
    # cubes and cells (3.3)
    if len(src["symbols"]) * CELL > TEX_W:
        out.append("%d symbols do not fit the %d px wide texture" % (len(src["symbols"]), TEX_W))
    total = 0
    for s in src["symbols"]:
        n = len(s["cubes"])
        total += n
        if n > MAX_CUBES_SYMBOL:
            out.append("symbol %s: %d cubes (at most %d)" % (s["name"], n, MAX_CUBES_SYMBOL))
        for c in s["cubes"]:
            x, y, w, h = c
            if x < 0 or y < 0 or x + w > CELL or y + h > CELL:
                out.append("symbol %s: cube %s leaves its %d x %d cell" % (s["name"], c, CELL, CELL))
        cov, want = covered(s), drawn(s)
        over = sorted(p for p, k in cov.items() if k > 1)
        gaps = sorted(want - set(cov))
        empty = sorted(set(cov) - want)
        if over:
            out.append("symbol %s: cubes overlap at %s" % (s["name"], over[:4]))
        if gaps:
            out.append("symbol %s: drawn pixels no cube covers: %s" % (s["name"], gaps[:4]))
        if empty:
            out.append("symbol %s: cubes over empty pixels: %s" % (s["name"], empty[:4]))
    if total > MAX_CUBES:
        out.append("%d cubes in all (at most %d)" % (total, MAX_CUBES))
    # hidden by default (3.3), on the built files
    geo, _, mp = outputs(files)
    listed = set(mp.get("hidden_by_default", []))
    for b in geo.order:
        if b.startswith(BONE_PREFIX) and b not in listed:
            out.append("bone %s is not hidden by default" % b)
    for b in sorted(listed):
        if b not in geo.bones:
            out.append("hidden_by_default names %s, which is no bone" % b)
    if ROOT_BONE in listed:
        out.append("the root bone %s must stay visible" % ROOT_BONE)
    # outside src/ while the art round runs (3.2)
    for p in [OUT_DIR] + sorted(out_paths().values()):
        if artpass.under_src(p):
            out.append("%s lies under src/: the outputs stay in the staging folder until the Java round" % p)
    return out


def stale(files=None, root=ROOT):
    """The staged outputs on disk that differ from `files` (a fresh build by default) or are missing."""
    files = files if files is not None else build_overlay()
    out = []
    for p, data in sorted(files.items()):
        full = os.path.join(root, p)
        if not os.path.exists(full):
            out.append("%s: missing (run herogen overlay)" % p)
            continue
        with open(full, "rb") as f:
            if f.read() != data:
                out.append("%s: differs from a fresh build (run herogen overlay)" % p)
    return out


def check(previews=True):
    """`herogen overlay --check`: the rules, the staged outputs against a fresh build and (with `previews`) the
    committed previews against a fresh render. [problems]."""
    files = build_overlay()
    out = problems(files=files) + stale(files)
    if previews:
        from render import overlay_sheets
        out += overlay_sheets.check()
    return out


def write_all(previews=True):
    """Write the staged outputs (through build.write_files, so nothing lands under src/ while the art round's lock
    holds) and the previews. Refused while `problems` finds any. Returns {name: path}."""
    import build
    files = build_overlay()
    found = problems(files=files)
    if found:
        raise HerogenError("the overlay has problems, nothing written: " + "; ".join(found))
    build.write_files(files)
    written = {os.path.basename(p): p for p in files}
    if previews:
        from render import overlay_sheets
        written.update(overlay_sheets.write_all())
    return written


# ------------------------------------------------------------------ the crown (3.4)

def phase_of_name(bone):
    """HeroLook.phaseOf's naming rule: N for a `pN_` bone, else 0."""
    if len(bone) > 3 and bone[0] == "p" and bone[2] == "_" and bone[1].isdigit():
        return int(bone[1])
    return 0


def phase_hidden(geo, visual, phase):
    """The bones a phase look hides by `HeroModel.plan`'s phase rule (module docstring), sorted."""
    def shown(p):
        return phase == 1 if p == 1 else phase >= p
    by = {b: shown(p) for b, p in visual.get("bones", {}).get("phase", {}).items()}
    for ph in sorted(visual.get("phases", []), key=lambda q: q["phase"]):
        if ph["phase"] <= phase:
            for b in ph.get("show", []):
                by[b] = True
            for b in ph.get("hide", []):
                by[b] = False
    vis = dict(by)
    for b in geo.order:
        if b not in by and phase_of_name(b) > 0:
            vis[b] = shown(phase_of_name(b))
    return sorted(b for b, v in vis.items() if not v)


def phases_of(geo, visual):
    """Every phase a hero has: 1, the phases of its phase bones (listed or named) and of its phase looks."""
    ps = {1} | set(visual.get("bones", {}).get("phase", {}).values()) | {p["phase"] for p in visual.get("phases", [])}
    ps |= {phase_of_name(b) for b in geo.order if phase_of_name(b) > 0}
    return sorted(ps)


def artifact_bones(geo, visual):
    """A signature artifact's bones: those `visual.json` lists under `bones.artifacts`, and any `artifact_` bone."""
    out = {b for bones in (visual.get("bones", {}).get("artifacts") or {}).values() for b in bones}
    return out | {b for b in geo.order if b.startswith("artifact_")}


def subtree(geo, top):
    """`top` and every bone below it."""
    out = set()
    for b in geo.order:
        if b == top or geo.parent(b) in out:
            out.add(b)
    return out


def head_frame(geo, head=HEAD):
    """{bone: (A, t)} for the head's subtree: render-space point p of the bone -> A p + t in the head's own frame (the
    bind rotations of the bones below the head applied, the head's own and its ancestors' left out)."""
    from render import raster
    out = {}
    sub = subtree(geo, head)
    for name in geo.order:
        if name not in sub:
            continue
        if name == head:
            out[name] = (np.eye(3), np.zeros(3))
            continue
        b = geo.bones[name]
        rot = list(b.get("rotation") or (0.0, 0.0, 0.0))
        a = raster.rotation_matrix(-rot[0], -rot[1], rot[2]) if any(abs(x) > 1e-12 for x in rot) else np.eye(3)
        pivot = raster.to_render(b["pivot"])
        t = pivot - a @ pivot
        pa, pt = out[b["parent"]]
        out[name] = (pa @ a, pa @ t + pt)
    return out


def cube_corners(c):
    """The eight corners of a geometry cube (inflate included) in render space, turned by the cube's own rotation."""
    from render import raster
    inf = c.inflate
    x, y, z = c.origin
    sx, sy, sz = c.size
    pts = np.array([raster.to_render((px, py, pz)) for px in (x - inf, x + sx + inf) for py in (y - inf, y + sy + inf)
                    for pz in (z - inf, z + sz + inf)])
    if c.rotation is not None:
        piv = raster.to_render(c.pivot)
        r = raster.rotation_matrix(-c.rotation[0], -c.rotation[1], c.rotation[2])
        pts = piv + (r @ (pts - piv).T).T
    return pts


def crown(geo, visual, phase=1, head=HEAD):
    """The crown of 3.4 (module docstring): px above the head pivot, or None when the look shows no cube on the
    head."""
    from render import raster
    hs = raster.hidden_set(geo, set(phase_hidden(geo, visual, phase)) | artifact_bones(geo, visual))
    sub = subtree(geo, head)
    frame = head_frame(geo, head)
    top = None
    for c in geo.cubes:
        if c.bone not in sub or c.bone in hs:
            continue
        a, t = frame[c.bone]
        y = float(((a @ cube_corners(c).T).T + t)[:, 1].max())
        top = y if top is None else max(top, y)
    return None if top is None else top - float(geo.bones[head]["pivot"][1])


def crowns(geo, visual):
    """{phase: crown} for every phase of the hero."""
    return {p: crown(geo, visual, p) for p in phases_of(geo, visual)}


def committed_model(hero_id):
    """(GeoModel, visual dict) of a hero's committed files in src/ (read only)."""
    import build
    from geo import GeoModel
    paths = build.out_paths(hero_id)
    with open(os.path.join(ROOT, paths["geo"]), encoding="utf-8") as f:
        geo = GeoModel(json.load(f))
    with open(os.path.join(ROOT, paths["visual"]), encoding="utf-8") as f:
        visual = json.load(f)
    return geo, visual


def built_model(hero_id, hero=None):
    """(GeoModel, visual dict) as `herogen build` would write them, assembled in memory without painting (a style
    fixture has no committed files). Written through dumps_json and read back, so the numbers are the files' own."""
    import build
    import face as facemod
    import palette
    from geo import GeoModel, geo_json
    from visual import visual_json
    hero = hero or build.load_hero(hero_id)
    model = build.assemble(hero)
    art = hero["art"]
    ramps = palette.resolve(art.get("palette"), model.family)
    spec = facemod.face_spec(dict(art.get("face") or {}), model.family, ramps["_hex"])
    geo = GeoModel(json.loads(dumps_json(geo_json(model))))
    visual = json.loads(dumps_json(visual_json(hero, model, spec, {}, "")))
    return geo, visual


def made_crowns():
    """{id: {phase: crown}} of the 18 made ids, from their in-memory geometry (artpass-ae.md 3.8 test 4)."""
    import madeset
    return {hid: crowns(*built_model(hid)) for hid in sorted(madeset.MADE_IDS)}


# ------------------------------------------------------------------ placement (3.3, 3.4)

def size_factor(visual, placement):
    """Hero model px per symbol px: `scale` (1.25), unless the 8 px cell, at `scale` times the hero's render scale
    and visual scale, falls outside `size_blocks`, where it is clamped."""
    s = float(placement["scale"])
    rs, sc = float(visual["render_scale"]), float(visual.get("scale", 1.0))
    blocks = CELL * s * rs * sc / 16.0
    lo, hi = placement["size_blocks"]
    return s * min(float(hi), max(float(lo), blocks)) / blocks


def anchor(geo, pose, crown_px, yaw, placement, head=HEAD):
    """The symbol's bottom centre in render space: the head's animated pivot, `crown + above_crown_px` up and
    `right_px` to the camera's right (a camera `yaw` degrees round the hero, raster.View's angle)."""
    from render import raster
    a, t = raster.bone_transforms(geo, pose)[head]
    p = a @ raster.to_render(geo.bones[head]["pivot"]) + t
    right = raster.rotation_matrix(0.0, yaw, 0.0).T @ np.array([-1.0, 0.0, 0.0])
    return p + np.array([0.0, crown_px + placement["above_crown_px"], 0.0]) + right * placement["right_px"]


def symbol_pose(at, yaw, factor):
    """The pose of the root bone that puts the overlay's origin at render-space point `at`, turned to face a camera
    `yaw` degrees round the hero (about the vertical axis only) and scaled by `factor`."""
    return {ROOT_BONE: {"rotation": [0.0, float(yaw), 0.0], "position": [-float(at[0]), float(at[1]), float(at[2])],
                        "scale": [float(factor)] * 3}}


def hidden_but(geo, name):
    """Every `sym_` bone but the named symbol's (the Java layer unhides one at a time)."""
    return [b for b in geo.order if b.startswith(BONE_PREFIX) and b != BONE_PREFIX + name]
