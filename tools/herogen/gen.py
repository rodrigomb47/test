"""Part generators (style pass 2): many rotated cubes from a few numbers.

The references build hair from dozens of thin strands fanned and tilted at different depths, skirts and sleeves
from flared panels, frills from rings of small slabs, ears from stacked slabs and big tails from overlapping boxes
on a bone chain (docs/heroes-v2/notes/reference-study.md 5, reference-survey.md 5-6). Writing each of those cubes by
hand would make 250-cube heroes unmaintainable, so a part can carry generators next to its plain `cubes`:

`strands` (a list of groups): a row of boxes, each hanging from an anchor point (or standing on it with "dir": "up"),
  rotated about the anchor so its far end swings outward ("flare", degrees), sideways ("fan", spread from -fan on the
  first to +fan on the last, so a positive fan parts a fringe and a negative one draws it together; "zigzag",
  alternating; "lean", the same for every strand: a side-swept fringe), turned to face the path's outward direction.
  - "path": "line" from "from" to "to" (points), with "out" the outward direction (default [0, 0, -1], the front);
    or "arc" around "center" [x, z] with "radius" [rx, rz] at height "y", over "angles" [a0, a1] in degrees
    (0 = the front, -z; 90 = the hero's left, +x; 180 = the back; -90 = the hero's right), outward = away from the
    centre.
  - "count", "width", "depth", "length" (a number or a list, cycled; expressions allowed), "jitter" (a deterministic
    +-length variation, in steps of 0.25 px), "layers" (outward offsets, cycled: depth layering), "drop" (anchor
    height offsets, cycled), "tone" (cycled), "flare" and "width" may be lists too (cycled).
  - "clear_face" (default true) shortens any strand that would reach in front of the eyes (the clear face rule), and
    every strand is shortened to stay above the ground (a long tress on a chibi).
  - "bones_by_angle" {bone: [a0, a1]} (arc only): each strand goes to the bone whose sector holds its angle (skirt
    panels on skirt_f, skirt_b, skirt_l, skirt_r).
  - cube fields shared by the group: bone, slot, material (default hair), taper, cutout, trim, shade, density,
    inflate, tip, outline, pattern, stamp (G6c: talisman strips), fine (default true: strands are level-of-detail),
    mirror (a mirrored copy, for side
    groups), name.
`chains` (a list): bones along a polyline and a box per segment aligned with it, with optional extra boxes rolled
  about the segment axis ("extra": [{"roll": 30, "scale": 0.85}]) to round the cross-section (big tails), and the
  last segment optionally tapered ("taper_last", "cutout_last", "slot_last"); "copies", "fan", "fan_axis" and
  "copy_scale" build a fan of several chains (G6a: a fox's three to nine tails).
  - "bones" [names], "parent", "points" (one more than bones), "sections" [[w, d]] per segment, "overlap" (each box
    reaches this far past both ends of its segment), "slots" (cycled), material, fine_extra (extra boxes on fine_).
  - "reuse" (C1): a chain over the bones of a chain an earlier part built (the tail a phase part's fur puffs up),
    with no "points" of its own: it takes that chain's points, declares no bone and puts its boxes on those bones
    (pN_ children with a phase prefix, so they follow every key of the chain).
  - "angles" (C2): the copies' fan angles listed in build order (expressions; as many as "copies"), in place of
    "fan": the first keeps the bone names, the rest take "_b", "_c", ... in that order (a fan whose tails a hero's
    phase looks show a few at a time, Yugen's nine).
  - "lod_from" (C2): copies from this index on (in build order) are level-of-detail: each is built on ONE bone,
    "fine_" + the first bone's name + its suffix (fine_tail_1_d), holding every segment, on "lod_points" and
    "lod_sections" (default "copy_points" and "copy_sections"); beyond the fine distance they vanish, and a whole
    tail costs one bone (it keeps its shape and sways as one piece).
`groups` (a list): {"rotation", "pivot", "cubes": [...]}: plain cubes that share one rotation about one pivot (an
  ear's stacked slabs tilted as one piece).
`fringes` (art pass D, docs/heroes-v2/notes/artpass-ae.md 2.3; only the parts of `trims/` and `props/` use it): ragged
  rows of thin pieces along an edge, hanging from a hem or a cuff or lying out from a collar, every piece on a `fine_`
  bone (`fringes` below).
Every generator may carry "when": <expression>; it is skipped when that is 0 (an optional ahoge).
All coordinates are part coordinates (the part's offset is added, so head parts stay head-local) and expressions
over the part's params and the base dims.
"""
import math

import numpy as np

from rot import about, align, file_angles, file_matrix, rotate_points, rx, ry, rz
from util import HerogenError, hash_unit, seed_of

GROUND = 0.25          # strands stay this far above the ground


def _wanted(ctx, g):
    """A generator with "when": <expression> is skipped when the expression is 0 (an optional ahoge, a second tail)."""
    return "when" not in g or abs(float(ctx.ev(g["when"]))) > 1e-9


def _cycle(v, i):
    if isinstance(v, list):
        return v[i % len(v)]
    return v


def _num_list(ctx, v):
    """A scalar or a list of scalars (each an expression)."""
    if isinstance(v, list):
        return [float(ctx.ev(x)) for x in v]
    return float(ctx.ev(v))


def _anchors(ctx, g):
    """[(anchor point, outward unit vector (x, z), angle or None)] along the group's path."""
    n = int(ctx.ev(g.get("count", 1)))
    if n < 1:
        return []
    path = g.get("path", "line")
    out = []
    if path == "line":
        a = np.array(ctx.at(g["from"]), dtype=float)
        b = np.array(ctx.at(g["to"]), dtype=float)
        o = np.array(ctx.ev(g.get("out", [0, 0, -1])), dtype=float)
        o = o / (np.linalg.norm(o) or 1.0)
        for i in range(n):
            t = 0.5 if n == 1 else i / float(n - 1)
            out.append((a + (b - a) * t, (o[0], o[2]), None))
    elif path == "arc":
        cx, cz = ctx.ev(g.get("center", [0, 0]))
        r = ctx.ev(g["radius"])
        rxv, rzv = (r, r) if not isinstance(r, list) else r
        y = ctx.ev(g["y"])
        a0, a1 = ctx.ev(g["angles"])
        for i in range(n):
            t = 0.5 if n == 1 else i / float(n - 1)
            ang = a0 + (a1 - a0) * t
            s, c = math.sin(math.radians(ang)), math.cos(math.radians(ang))
            p = np.array([cx + rxv * s, y, cz - rzv * c], dtype=float) + np.array(ctx.offset)
            # the ellipse normal at that point
            nx, nz = s / max(rxv, 1e-6), -c / max(rzv, 1e-6)
            ln = math.hypot(nx, nz) or 1.0
            out.append((p, (nx / ln, nz / ln), ang))
    else:
        raise HerogenError("%s: strands path %r is unknown (line, arc)" % (ctx.where, path))
    return out


def strand_matrix(out_xz, flare, side, up=False):
    """File-space rotation of a strand: yaw so its depth axis faces `out_xz`, tilt its far end outward by `flare`
    degrees and sideways (toward its local +x, the path's tangent) by `side` degrees."""
    nx, nz = out_xz
    beta = math.degrees(math.atan2(-nx, -nz))
    if up:
        return ry(beta) @ rz(-side) @ rx(-flare)
    return ry(beta) @ rz(side) @ rx(flare)


def _clip(ctx, origin, size, angles, pivot, up, clear_face):
    """Shorten a strand (from its free end) until it stays above the ground and, for clear_face, out of the zone
    in front of the eyes. Returns the new (origin, size) or None when nothing is left."""
    model = ctx.model
    face = model.rig["face"]
    hy = model.env["head_y"]
    front = model.rig["head"]["front_z"]
    lim = hy + face["clear_below_y"]
    half = face["clear_half_width"]
    o, s = list(origin), list(size)
    for _ in range(200):
        pts = rotate_points(_corners(o, s), angles, pivot)
        lowest = min(p[1] for p in pts)
        bad = lowest < GROUND
        if clear_face and not bad:
            zs = [p[2] for p in pts]
            ys = [p[1] for p in pts]
            xs = [p[0] for p in pts]
            if min(zs) < front - 1e-6 and min(ys) < lim - 1e-6 and max(ys) > hy + 1e-6 \
                    and min(xs) < half - 1e-6 and max(xs) > -half + 1e-6:
                bad = True
        if not bad:
            return tuple(o), tuple(s)
        if s[1] <= 0.5 + 1e-9:
            return None
        s[1] -= 0.25
        if not up:
            o[1] += 0.25
    return None


def _corners(o, s):
    return [(o[0] + a, o[1] + b, o[2] + c) for a in (0, s[0]) for b in (0, s[1]) for c in (0, s[2])]


RING_MIN_RADIUS = 5.0     # C (artpass-ae.md 2.2): an arc with no centre and radii of at least this is a head ring
SIDE_BONES = ("hair_r", "hair_l")
FLARE_PER_VOLUME = 6.0    # C: degrees added to a moved group's positive flare per px of volume
HEAVY_EXTRA_STRANDS = 2   # C, bangs "heavy": strands added to each `fringe` group
HEAVY_EXTRA_LENGTH = 1.0  # C, bangs "heavy": px the fringe's tips hang lower


def hair_c(ctx):
    """Art pass C's hair knobs for this part (artpass-ae.md 2.2): the hero's `art.artpass.hair` spec when C is on and
    the part is a hair part file (category `hair`); None otherwise, and then `strands` runs the old code unchanged."""
    spec = getattr(ctx.model, "artpass", None)
    if spec is None or spec.hair is None or ctx.pid.split("/")[0] != "hair":
        return None
    return spec.hair


def tail_shifts(ctx):
    """{bone: (dx, 0, dz)}: C moves a hair part's tails out by the volume its rings grow by (artpass-ae.md 2.2: at
    volume 1.5 the rings buried the roots of hair/half_up_long's knot tail and the ties of hair/twin_tails, measured in
    step 2).
    Every bone the part declares (`bones`: a ponytail's chain, a twin tail) moves by `volume` along the level
    direction from the head axis to the pivot of its chain's first bone, and everything on it moves with it (its
    cubes, its tail strands, its bow), so the tail keeps its place against the rings. Empty on the old path (C off)
    and for a part that declares no bone."""
    hair = hair_c(ctx)
    if hair is None or not ctx.part.get("bones"):
        return {}
    declared = {b["name"]: b for b in ctx.part["bones"]}
    out = {}
    for name in declared:
        root = name
        while declared[root]["parent"] in declared:
            root = declared[root]["parent"]
        x, _, z = ctx.ev(declared[root]["pivot"])
        ln = math.hypot(x, z)
        if ln < 1e-6:
            raise HerogenError("%s: bone %s sits on the head axis: art pass C cannot tell which way its tail moves"
                               % (ctx.where, root))
        v = float(hair.volume)
        out[name] = (x / ln * v, 0.0, z / ln * v)
    return out


def hair_class(ctx, g):
    """What C's `hair.volume` does to a strand group, by what the group is, not by its name (2.2): "ring" (an arc
    with no centre and radii of at least 5 px: it grows outward), "side" (a line on a side bone, hair_r or hair_l:
    it grows outward along its `out`), "tail" (a group with a centre, and a line on the bone of such a group: its bow; moved
    whole with its tail, `tail_shifts`), or "fixed" (not moved: an arc under 5 px on the crown (crown, spikes), a line
    on the crown (the part line), and a `fringe`, which the bangs knob shapes). A group that is none of these raises:
    C never guesses."""
    path = g.get("path", "line")
    bone = g["bone"]
    if path == "arc":
        if "center" in g:
            return "tail"
        r = ctx.ev(g["radius"])
        rx, rz = (r, r) if not isinstance(r, list) else r
        if min(float(rx), float(rz)) >= RING_MIN_RADIUS - 1e-9:
            return "ring"
        if bone == "hair_top":
            return "fixed"
    elif path == "line":
        if bone in SIDE_BONES:
            return "side"
        if bone == "hair_top" or g.get("name") == "fringe":
            return "fixed"
        tail_bones = {t["bone"] for t in ctx.part.get("strands", []) if t.get("path") == "arc" and "center" in t}
        if bone in tail_bones:
            return "tail"
    raise HerogenError("%s: strands group %r (%s on %s) fits no class of art pass C's hair volume (a head ring, a "
                       "side line, a tail, or not moved: artpass-ae.md 2.2)" % (ctx.where, g.get("name"), path, bone))


def _flared(ctx, flare, volume):
    """A moved group's flare: +6 degrees per px of volume where it is positive; a negative flare (a curl tucked in)
    and a zero flare keep their value. A list stays a list (cycled)."""
    v = _num_list(ctx, flare)
    grow = FLARE_PER_VOLUME * volume
    if isinstance(v, list):
        return [f + grow if f > 0 else f for f in v]
    return v + grow if v > 0 else v


def _thicker(ctx, depth, volume):
    """A moved group's strand depth (its radial thickness) + volume; a list stays a list (cycled)."""
    d = _num_list(ctx, depth)
    if isinstance(d, list):
        return [x + volume for x in d]
    return d + volume


def hair_group(ctx, g, hair):
    """A copy of strand group `g` with C's knobs applied (`hair`: artpass.Hair). A head ring and a side line grow
    outward by `volume` px: their strands' depth (the radial thickness) + volume and their anchors out by half of it
    (a ring's radii + volume / 2; a side line's `from` and `to` along its normalised `out`), so each strand's outer
    face moves out by volume and its inner face stays where the part put it, on the cap (step 2: moving the anchors by
    the whole volume opened a gap to the cap, 10 px2 on top of hair/braid_crown at 1.5); the flare of both + 6 degrees
    per px where positive. A tail's groups (its strands and bow) move with its bone (`tail_shifts`, kept in
    `ctx.shift`); a `fringe` with bangs "heavy" gets 2 more strands and its tips 1 px lower (still clipped by the clear
    face). Everything else is the group as written."""
    kind = hair_class(ctx, g)
    g = dict(g)
    v = float(hair.volume)
    if kind == "ring":
        r = ctx.ev(g["radius"])
        rx, rz = (r, r) if not isinstance(r, list) else r
        g["radius"] = [float(rx) + v / 2.0, float(rz) + v / 2.0]
        g["depth"] = _thicker(ctx, g.get("depth", 1), v)
        g["flare"] = _flared(ctx, g.get("flare", 0), v)
    elif kind == "side":
        o = np.array(ctx.ev(g.get("out", [0, 0, -1])), dtype=float)
        o = o / (np.linalg.norm(o) or 1.0)
        g["from"] = [float(a) for a in np.array(ctx.ev(g["from"]), dtype=float) + o * v / 2.0]
        g["to"] = [float(a) for a in np.array(ctx.ev(g["to"]), dtype=float) + o * v / 2.0]
        g["depth"] = _thicker(ctx, g.get("depth", 1), v)
        g["flare"] = _flared(ctx, g.get("flare", 0), v)
    elif kind == "tail" and g["bone"] in getattr(ctx, "shift", {}):
        dx, _, dz = ctx.shift[g["bone"]]
        if g.get("path") == "arc":
            cx, cz = ctx.ev(g["center"])
            g["center"] = [float(cx) + dx, float(cz) + dz]
        else:
            g["from"] = [float(a) for a in np.array(ctx.ev(g["from"]), dtype=float) + (dx, 0.0, dz)]
            g["to"] = [float(a) for a in np.array(ctx.ev(g["to"]), dtype=float) + (dx, 0.0, dz)]
    if g.get("name") == "fringe" and hair.bangs == "heavy":
        g["count"] = int(ctx.ev(g.get("count", 1))) + HEAVY_EXTRA_STRANDS
        length = _num_list(ctx, g.get("length", 3))
        g["length"] = ([L + HEAVY_EXTRA_LENGTH for L in length] if isinstance(length, list)
                       else length + HEAVY_EXTRA_LENGTH)
    return g


def strands(ctx, add_cube):
    """Expand the part's `strands` groups into cube specs and pass them to add_cube(spec, origin, size, rotation,
    pivot, bone, name_suffix, mirror_of). Art pass C (artpass-ae.md 2.2): with the hero's `art.artpass.hair` on, a
    hair part's groups are moved first (`hair_group`); without it nothing here changes."""
    seed = seed_of(ctx.pid) ^ int(ctx.entry.get("seed", 0))
    hair = hair_c(ctx)
    for gi, g in enumerate(ctx.part.get("strands", [])):
        if not _wanted(ctx, g):
            continue
        if hair is not None:
            g = hair_group(ctx, g, hair)
        anchors = _anchors(ctx, g)
        n = len(anchors)
        up = g.get("dir", "down") == "up"
        width = _num_list(ctx, g.get("width", 1))
        depth = _num_list(ctx, g.get("depth", 1))
        length = _num_list(ctx, g.get("length", 3))
        flare = _num_list(ctx, g.get("flare", 0))
        fan = float(ctx.ev(g.get("fan", 0)))
        zig = float(ctx.ev(g.get("zigzag", 0)))
        lean = float(ctx.ev(g.get("lean", 0)))
        jitter = float(ctx.ev(g.get("jitter", 0)))
        layers = _num_list(ctx, g.get("layers", 0))
        drop = _num_list(ctx, g.get("drop", 0))
        tones = g.get("tone", 0)
        sector = g.get("bones_by_angle")
        clear_face = bool(g.get("clear_face", True))
        base = {k: v for k, v in g.items() if k in ("slot", "material", "taper", "cutout", "trim", "shade",
                                                     "density", "inflate", "glow", "faces", "tip", "outline",
                                                     "pattern", "stamp")}
        base.setdefault("material", "hair")
        for i, (p, o_xz, ang) in enumerate(anchors):
            w, d = _cycle(width, i), _cycle(depth, i)
            L = _cycle(length, i)
            if jitter:
                L += math.floor((hash_unit(seed, gi, i) * 2 - 1) * jitter * 4 + 0.5) / 4.0
            L = max(0.5, L)
            lay = _cycle(layers, i)
            p = np.array(p, dtype=float) + np.array([o_xz[0] * lay, _cycle(drop, i), o_xz[1] * lay])
            t = 0.0 if n == 1 else (i / float(n - 1)) * 2 - 1
            side = lean + fan * t + (zig if i % 2 == 0 else -zig)
            m = strand_matrix(o_xz, _cycle(flare, i), side, up)
            angles = file_angles(m)
            origin = (p[0] - w / 2.0, p[1] if up else p[1] - L, p[2] - d / 2.0)
            size = (w, L, d)
            clipped = _clip(ctx, origin, size, angles, tuple(p), up, clear_face)
            if clipped is None:
                continue
            origin, size = clipped
            bone = g["bone"]
            if sector and ang is not None:
                a = ((ang + 180.0) % 360.0) - 180.0
                for bname, (b0, b1) in sector.items():
                    if b0 - 1e-6 <= a <= b1 + 1e-6 or b0 - 1e-6 <= a + 360 <= b1 + 1e-6:
                        bone = bname
                        break
            spec = dict(base, tone=int(_cycle(tones, i)), fine=g.get("fine", True))
            name = "%s#%s%d" % (ctx.pid, g.get("name", "s%d_" % gi), i)
            add_cube(spec, origin, size, angles, tuple(p), bone, name, bool(g.get("mirror")))


# ------------------------------------------------------------------ art pass D: fringes (artpass-ae.md 2.3)

FRINGE_PITCH = (0.75, 1.5)     # px between pieces along the edge
FRINGE_LEN = (0.75, 3.0)       # px, each end of a piece's length range
FRINGE_WIDTH = (0.5, 1.0)
FRINGE_DEPTH = (0.25, 0.5)
FRINGE_TILT = (0.0, 25.0)      # degrees
FRINGE_MAX = (1, 24)
FRINGE_OFFSET_MIN = 0.05       # px off the surface (the face planes' 0.05 px rule)
FRINGE_LEN_STEP = 0.25         # piece lengths are drawn in steps of this
FRINGE_ROOT = 0.25             # px a hanging piece reaches up over its edge (in front of the garment: no gap shows)
# extra px off the surface, cycled along the edge: pieces one to four apart never share a plane, so two pieces that
# swing into each other do not z-fight (nor merge into one tone under A); five apart they are too far to meet
FRINGE_LAYERS = (0.0, 0.1, 0.2, 0.05, 0.15)
FRINGE_HANGS = ("down", "out")
FRINGE_CUBE_KEYS = ("slot", "shade", "outline", "density", "pattern", "tip")


def fringe_count(length, pitch, most):
    """Pieces on an edge `length` px long: min(most, floor(length / pitch) + 1); an edge shorter than `pitch` gets
    one."""
    return int(min(int(most), math.floor(length / pitch + 1e-9) + 1))


def _fringe_edge(ctx, g):
    """[(start point, unit direction, length, outward unit (x, z))] of the group's edge: `points` (a polyline) or
    `from`, `to`. Outward is (dz, 0, -dx) of each segment: an edge drawn from the hero's right to the left faces the
    front, so a ring runs from the back of the right side forward, across the front, back along the left side and
    across the back."""
    pts = g["points"] if "points" in g else [g["from"], g["to"]]
    pts = [np.array(ctx.at(p), dtype=float) for p in pts]
    if len(pts) < 2:
        raise HerogenError("%s: fringe %r needs an edge of two points or more" % (ctx.where, g.get("name")))
    out = []
    for a, b in zip(pts, pts[1:]):
        d = b - a
        ln = float(np.linalg.norm(d))
        flat = math.hypot(d[0], d[2])
        if flat < 1e-6:
            raise HerogenError("%s: fringe %r has an edge segment with no horizontal length" % (ctx.where, g["name"]))
        out.append((a, d / ln, ln, (d[2] / flat, -d[0] / flat)))
    return out


def _fringe_range(ctx, g, key, default, lo, hi):
    """A group's number (an expression), checked against its range (2.3)."""
    v = float(ctx.ev(g.get(key, default)))
    if not lo - 1e-9 <= v <= hi + 1e-9:
        raise HerogenError("%s: fringe %r %s = %g is outside %g..%g" % (ctx.where, g["name"], key, v, lo, hi))
    return v


def _fringe_material(ctx, g):
    """A group's material: a name, or {"pick": <expression>, "from": [names]} (a part param chooses: cloth, fur or
    paper), the expression rounded and clamped to the list."""
    m = g.get("material", "cloth")
    if isinstance(m, dict):
        names = m["from"]
        i = int(round(float(ctx.ev(m["pick"]))))
        return names[max(0, min(len(names) - 1, i))]
    return m


def fringes(ctx, add_cube):
    """Art pass D (artpass-ae.md 2.3): the part's `fringes` groups, ragged rows of thin pieces along an edge, each
    piece on `fine_<bone>` (hidden beyond 20 blocks), passed to add_cube(spec, origin, size, rotation, pivot, bone,
    name, mirror) like a strand.

    A group: `name`, `bone` (required); the edge `from`, `to` (or `points`, a polyline; outward as `_fringe_edge`
    says); `pitch` (0.75-1.5, default 1), `len` ([lo, hi] in 0.75-3, default [1, 2], drawn in 0.25 steps), `width`
    (0.5-1, 0.75), `depth` (0.25-0.5, 0.25), `tilt` (0-25 degrees, 12), `hang` ("down" from a lower edge, "out" from a
    collar), `offset` (px off the surface, at least 0.05), `max` (1-24, 24), `seed`, `mirror`, `when`, and the cube
    fields `slot`, `material` (a name or {"pick", "from"}), `tone` (cycled), `shade`, `outline`, `density`, `pattern`,
    `tip`. Every number may be an expression over the part's params and the base dims.

    Pieces: `fringe_count(edge length, pitch, max)`, `pitch` apart and centred on the edge (spread evenly over it when
    `max` cuts them). Each takes from the seed `seed_of(part id) ^ the hero entry's seed ^ the group's seed`, the
    group's name and its index along the edge (never the order of anything else) a length in `len` and a tilt in
    [-tilt, +tilt]. "down": the piece hangs from FRINGE_ROOT px above the edge, `offset` (plus FRINGE_LAYERS) px out
    from the surface, turned by its tilt about the surface's normal, so it swings sideways and stays exactly that far
    off the surface. "out": the piece lies `offset` px above the surface (a chest top) and points outward along the
    edge's normal, turned by its tilt about the vertical. A part file with no `fringes` builds as before."""
    base_seed = seed_of(ctx.pid) ^ int(ctx.entry.get("seed", 0))
    for g in ctx.part.get("fringes", []):
        if not _wanted(ctx, g):
            continue
        name = g["name"]
        if g.get("fine", True) is not True:
            raise HerogenError("%s: fringe %r: fringe pieces are always fine (on fine_ bones)" % (ctx.where, name))
        hang = g.get("hang", "down")
        if hang not in FRINGE_HANGS:
            raise HerogenError("%s: fringe %r hang %r is unknown (down, out)" % (ctx.where, name, hang))
        pitch = _fringe_range(ctx, g, "pitch", 1.0, *FRINGE_PITCH)
        lo, hi = (float(ctx.ev(v)) for v in g.get("len", [1.0, 2.0]))
        if not (FRINGE_LEN[0] - 1e-9 <= lo <= hi + 1e-9 and hi <= FRINGE_LEN[1] + 1e-9):
            raise HerogenError("%s: fringe %r len [%g, %g] must lie in %g..%g, low end first" % (
                ctx.where, name, lo, hi, FRINGE_LEN[0], FRINGE_LEN[1]))
        width = _fringe_range(ctx, g, "width", 0.75, *FRINGE_WIDTH)
        depth = _fringe_range(ctx, g, "depth", 0.25, *FRINGE_DEPTH)
        tilt = _fringe_range(ctx, g, "tilt", 12.0, *FRINGE_TILT)
        most = _fringe_range(ctx, g, "max", 24, *FRINGE_MAX)
        offset = float(ctx.ev(g.get("offset", FRINGE_OFFSET_MIN)))
        if offset < FRINGE_OFFSET_MIN - 1e-9:
            raise HerogenError("%s: fringe %r offset %g is under %g px (a piece on the surface z-fights)" % (
                ctx.where, name, offset, FRINGE_OFFSET_MIN))
        seed = base_seed ^ int(ctx.ev(g.get("seed", 0)))
        salt = seed_of(name)
        edge = _fringe_edge(ctx, g)
        total = sum(seg[2] for seg in edge)
        n = fringe_count(total, pitch, most)
        if n == fringe_count(total, pitch, FRINGE_MAX[1] * 100):
            step, first = pitch, (total - (n - 1) * pitch) / 2.0
        else:                                           # cut by `max`: spread over the whole edge
            step = total / n
            first = step / 2.0
        steps = int(math.floor((hi - lo) / FRINGE_LEN_STEP + 1e-9))
        spec_base = {k: v for k, v in g.items() if k in FRINGE_CUBE_KEYS}
        spec_base["material"] = _fringe_material(ctx, g)
        spec_base["fine"] = True
        tones = g.get("tone", 0)
        for i in range(n):
            t = first + i * step
            for a, u, ln, o_xz in edge:
                if t <= ln + 1e-9 or (a is edge[-1][0]):
                    break
                t -= ln
            p = a + u * min(t, ln)
            L = lo + FRINGE_LEN_STEP * min(steps, int(hash_unit(seed, salt, i, 0) * (steps + 1)))
            side = tilt * (2.0 * hash_unit(seed, salt, i, 1) - 1.0)
            off = offset + FRINGE_LAYERS[i % len(FRINGE_LAYERS)]
            beta = math.degrees(math.atan2(-o_xz[0], -o_xz[1]))
            if hang == "down":
                # local frame before the yaw: x along the edge, -z outward; hang from FRINGE_ROOT above the edge
                origin = (p[0] - width / 2.0, p[1] + FRINGE_ROOT - L, p[2] - off - depth)
                size = (width, L, depth)
                m = ry(beta) @ rz(side)
            else:
                # lying on the surface (a chest top), pointing outward (-z before the yaw), `off` above it
                origin = (p[0] - width / 2.0, p[1] + off, p[2] - L)
                size = (width, depth, L)
                m = ry(beta + side)
            spec = dict(spec_base, tone=int(_cycle(tones, i)))
            add_cube(spec, origin, size, file_angles(m), tuple(float(c) for c in p), g["bone"],
                     "%s#%s%d" % (ctx.pid, name, i), bool(g.get("mirror")))


def groups(ctx):
    """Cube specs of the part's `groups`, each cube with the group's rotation and pivot."""
    out = []
    for gi, g in enumerate(ctx.part.get("groups", [])):
        if not _wanted(ctx, g):
            continue
        for c in g.get("cubes", []):
            if "rotation" in c:
                raise HerogenError("%s: a cube in a rotated group has its own rotation" % ctx.where)
            c = dict(c)
            c["rotation"] = g["rotation"]
            c["pivot"] = g["pivot"]
            out.append(c)
    return out


def chains(ctx, declare, add_cube):
    """Bones along a polyline and boxes aligned with each segment (big tails, ponytails). With "copies" n (an
    expression, G6a) the chain is built n times, fanned "fan" degrees in all about "fan_axis" (default [0, 0, 1], the
    axis pointing back from the root) through its first point: the copy nearest the middle keeps the bone names, the
    others get "<bone>_b", "_c", ... and each copy beyond the first is scaled by "copy_scale" (a fox's tails, up to
    nine). "copy_points" (indices into "points") gives the copies beyond the first a coarser chain, and
    "copy_sections" their sections (indices into "sections"), so nine tails stay inside the bone budget. Returns
    {tuple(first copy's bones): [each copy's bones]} for the secondary chains."""
    copies_of = {}
    for ci, ch in enumerate(ctx.part.get("chains", [])):
        if not _wanted(ctx, ch):
            continue
        names = ch["bones"]
        if ch.get("reuse"):
            # C1: a chain laid over the bones of a chain an earlier part built (a phase part's fur over the tail it
            # puffs up): its points are that chain's, so it fits whatever size that part chose; no bone is
            # declared, and with a phase prefix the boxes nest in pN_ children that follow every key of the chain
            pts0 = (getattr(ctx.model, "chain_points", None) or {}).get(tuple(names))
            if pts0 is None or any(n not in ctx.model.bones for n in names):
                raise HerogenError("%s: chain %d reuses %s, which no earlier part built as a chain" % (
                    ctx.where, ci, ", ".join(names)))
            if ch.get("copies", 1) != 1 or "points" in ch:
                raise HerogenError("%s: chain %d reuses a chain: no points or copies of its own" % (ctx.where, ci))
            pts0 = [p.copy() for p in pts0]
        else:
            pts0 = [np.array(ctx.at(p), dtype=float) for p in ch["points"]]
        if len(pts0) != len(names) + 1:
            raise HerogenError("%s: chain %d needs one more point than bones" % (ctx.where, ci))
        n_copies = int(round(float(ctx.ev(ch.get("copies", 1)))))
        if not 1 <= n_copies <= 11:
            raise HerogenError("%s: chain %d copies must be 1..11" % (ctx.where, ci))
        axis = np.array(ctx.ev(ch.get("fan_axis", [0, 0, 1])), dtype=float)
        axis = axis / (np.linalg.norm(axis) or 1.0)
        if "angles" in ch:
            # C2: the fan's angles in build order (the first keeps the names)
            angles = [float(ctx.ev(a)) for a in ch["angles"]]
            if len(angles) != n_copies:
                raise HerogenError("%s: chain %d has %d angles for %d copies" % (ctx.where, ci, len(angles), n_copies))
            order = list(range(n_copies))
        else:
            fan = float(ctx.ev(ch.get("fan", 0)))
            angles = [0.0] if n_copies == 1 else [fan * (j / float(n_copies - 1) - 0.5) for j in range(n_copies)]
            order = sorted(range(n_copies), key=lambda j: (abs(angles[j]), angles[j]))
        copy_scale = float(ctx.ev(ch.get("copy_scale", 1.0)))
        cpts = ch.get("copy_points", list(range(len(pts0))))
        csec = ch.get("copy_sections", list(range(len(names))))
        if len(csec) != len(cpts) - 1 or any(not 0 <= i < len(pts0) for i in cpts):
            raise HerogenError("%s: chain %d copy_points / copy_sections do not match" % (ctx.where, ci))
        lod_from = int(round(float(ctx.ev(ch["lod_from"])))) if "lod_from" in ch else None
        if lod_from is not None and not 1 <= lod_from <= n_copies:
            raise HerogenError("%s: chain %d lod_from must be 1..copies" % (ctx.where, ci))
        lpts = ch.get("lod_points", cpts)
        lsec = ch.get("lod_sections", csec)
        if lod_from is not None and (len(lsec) != len(lpts) - 1 or any(not 0 <= i < len(pts0) for i in lpts)):
            raise HerogenError("%s: chain %d lod_points / lod_sections do not match" % (ctx.where, ci))
        all_names = []
        for k, j in enumerate(order):
            suffix = "" if k == 0 else "_" + "bcdefghijk"[k - 1]
            lod = lod_from is not None and k >= lod_from
            pi, si = (lpts, lsec) if lod else (cpts, csec)
            idx = list(range(len(pts0))) if k == 0 else pi
            if lod:
                # C2: a level-of-detail copy: every segment on one fine_ bone
                cnames = ["fine_" + names[0] + suffix] * (len(pi) - 1)
            else:
                cnames = [nm + suffix for nm in (names if k == 0 else names[:len(cpts) - 1])]
            sections = ch["sections"] if k == 0 else [ch["sections"][i % len(ch["sections"])] for i in si]
            rot = about(axis, angles[j]) if angles[j] else np.eye(3)
            sc = 1.0 if k == 0 else copy_scale
            pts = [pts0[0] + rot @ ((pts0[i] - pts0[0]) * sc) for i in idx]
            _one_chain(ctx, ch, ci, cnames, pts, sections, sc, suffix, declare, add_cube)
            all_names.append(cnames[:1] if lod else cnames)
        copies_of[tuple(names)] = all_names
    return copies_of


def _one_chain(ctx, ch, ci, names, pts, sections, scale, suffix, declare, add_cube):
    sections = [[v * scale for v in ctx.ev(s)] for s in sections]
    overlap = float(ctx.ev(ch.get("overlap", 0.5)))
    slots = ch.get("slots", "main")
    parent = ch.get("parent", "body")
    rigid = len(names) > 1 and len(set(names)) == 1      # C2: a level-of-detail copy, every segment on one bone
    if not ch.get("reuse"):
        if rigid:
            declare(names[0], parent, tuple(pts[0]))
        else:
            for i, name in enumerate(names):
                declare(name, parent if i == 0 else names[i - 1], tuple(pts[i]))
            # C1: kept, so a later part can lay a chain over the same bones (`reuse`)
            if not hasattr(ctx.model, "chain_points"):
                ctx.model.chain_points = {}
            ctx.model.chain_points[tuple(names)] = [np.array(p, dtype=float) for p in pts]
    extra = ch.get("extra", [])
    prev = None
    for i, name in enumerate(names):
        a, b = pts[i], pts[i + 1]
        u = b - a
        ln = float(np.linalg.norm(u))
        if ln < 1e-6:
            raise HerogenError("%s: chain %d has a zero-length segment" % (ctx.where, ci))
        u = u / ln
        w, d = _cycle(sections, i)
        if prev is not None:
            # two overlapping boxes of one width have their side faces in one plane wherever the chain stays in
            # a plane (a tail curling in yz keeps every x face at +-w/2): a different colour there z-fights in
            # game, so a box as wide (or deep) as the one before it is drawn 0.1 px narrower (or shallower)
            if abs(w - prev[0]) < 0.1 - 1e-9:
                w = prev[0] - 0.1
            if abs(d - prev[1]) < 0.1 - 1e-9:
                d = prev[1] - 0.1
        prev = (w, d)
        L = ln + 2 * overlap
        last = i == len(names) - 1
        base_m = align((0.0, -1.0, 0.0), u)
        boxes = [(1.0, 0.0, False)] + [(float(e.get("scale", 0.85)), float(e.get("roll", 0)), True)
                                       for e in extra]
        for k, (sc, roll, is_extra) in enumerate(boxes):
            if last and is_extra and not ch.get("extra_last", False):
                continue
            m = about(u, roll) @ base_m if roll else base_m
            ww, dd = w * sc, d * sc
            origin = (a[0] - ww / 2.0, a[1] - L + overlap, a[2] - dd / 2.0)
            spec = {"slot": ch.get("slot_last", _cycle(slots, i)) if last else _cycle(slots, i),
                    "material": ch.get("material", "fur"), "fine": bool(is_extra and ch.get("fine_extra")),
                    "tone": int(_cycle(ch.get("tone", 0), i)), "shade": "flat", "outline": last}
            if last and "taper_last" in ch:
                spec["taper"] = ch["taper_last"]
            if last and "cutout_last" in ch:
                spec["cutout"] = ch["cutout_last"]
            add_cube(spec, origin, (ww, L, dd), file_angles(m), tuple(a), name,
                     "%s#%s%d_%d%s" % (ctx.pid, ch.get("name", "c%d_" % ci), i, k, suffix), False)
        crest = ch.get("crest")
        if crest and (not last or crest.get("last", False)):
            _crest(ctx, ch, ci, crest, a, base_m, w, d, ln, name, i, suffix, add_cube)


def _crest(ctx, ch, ci, crest, a, m, w, d, ln, bone, i, suffix, add_cube):
    """B5: a spine standing on a chain segment's top (a dragon's tail): a box in the segment's own frame, on the side
    of the box that faces up most, `size` [across, out, along as a share of the segment] (expressions), tapered to a
    point; it turns with the segment's bone like the segment's own box."""
    up_local = m.T @ np.array([0.0, 1.0, 0.0])
    # the segment's local frame: y along the chain (pointing back to the start), x across, z the depth; stand on the
    # side (x or z) whose normal is nearest the world's up
    axis = 0 if abs(up_local[0]) > abs(up_local[2]) else 2
    sgn = 1.0 if up_local[axis] >= 0 else -1.0
    across, out, along = (float(ctx.ev(v)) for v in crest.get("size", [0.6, 1.0, 0.5]))
    half = (w if axis == 0 else d) / 2.0
    L = ln * along
    # the box in segment space before the rotation about the pivot a: the segment box hangs from a along -y
    lo = half - 0.05 if sgn > 0 else -half + 0.05 - out
    if axis == 0:
        origin = (a[0] + lo, a[1] - (ln + L) / 2.0, a[2] - across / 2.0)
        size = (out, L, across)
    else:
        origin = (a[0] - across / 2.0, a[1] - (ln + L) / 2.0, a[2] + lo)
        size = (across, L, out)
    spec = {"slot": crest.get("slot", "trim"), "material": crest.get("material", "bone"),
            "fine": bool(crest.get("fine", True)), "shade": "flat", "tone": int(crest.get("tone", 0)),
            "taper": crest.get("taper", 0.2), "glow": crest.get("glow", False)}
    add_cube(spec, origin, size, file_angles(m), tuple(a), bone,
             "%s#%s%d_crest%s" % (ctx.pid, ch.get("name", "c%d_" % ci), i, suffix), False)


def check_matrix(angles):
    """For tests: the file-space matrix of file angles."""
    return file_matrix(angles)
