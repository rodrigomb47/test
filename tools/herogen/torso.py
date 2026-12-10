"""Art pass E (docs/heroes-v2/notes/artpass-ae.md 2.4): a tapered torso.

A hero whose art.artpass has a `torso` block ({"pieces": 3 or 4, "taper": px per side, "depth_taper": px}) gets, on
a teen or adult base, 3 or 4 stepped pieces in place of the base boxes `chest` and `waist`, narrowing to the waist
inside the base's own envelope. The pieces are read from herosrc/artpass/torso.json (expressions in the style of
bases/_template.json):

- `chest`: from `split` to chest_top, the base chest's width and depth (the same name, so every paint op that names
  the chest still finds it; the bust stays against its front);
- `chest_lo` (alias "chest"): chest_y to split, (chest_w - 2 taper) x (chest_d - depth_taper);
- `waist`: waist_y to chest_y, (waist_w - taper) x (waist_d - depth_taper); with 4 pieces from waist_y + 0.875, and
  `waist_lo` (alias "waist") from waist_y to waist_y + 0.875, `min((waist_w - taper + hips_w) / 2 - 0.25, waist_w)`
  wide and waist_d deep. (The plan's 1 px put waist_lo's top in the plane of outfit_bottom/flared_skirt's band top,
  where the two z-fought; 0.875 lies between the garment edges at waist_y + 0.75 and + 1: torso.json.)

`apply_torso(model, spec)` replaces the two base cubes in place (the pieces go into `model.cubes` at the index of the
cube they replace) and renumbers every cube's `order` 0..n-1: `order` drives the geometry file's cube order, the UV
tie-break and the painter's per-face hash, and `rig.Model.add_cube` numbers by count, so a remove-then-append would
leave duplicate orders. It runs right after `rig.Model(...)` (build.assemble), before any part, so only base cubes
move. The pieces keep the replaced cube's bone, slot and material (`chest` and `waist` bones; base_top; cloth); no
new bone.

The pieces carry the part id `PART_ID` ("artpass/torso"): a label, not a part file. Not "base", because
`uvpack.pack` puts base cubes in the fixed `uv_template.base` area, sized for the template's own cubes; the pieces go
to the parts area. `apply_torso` never adds the label to `model.parts_used` (build.source_hash would look for a part
file `herosrc/parts/artpass/torso.json`, which does not exist); build.source_paths hashes torso.json for an E hero
instead. Elsewhere the pieces count as the base body (`artpass.is_body`): the painter groups them by slot (no outline
inside the torso), A paints them as before like the base boxes, and the weapon check and the skeleton's body points
include them.

Chibi keeps the box: on a chibi base `apply_torso` changes nothing (chibi torsos are 6-6.5 px wide and 7 px tall, a
0.5 px step reads as noise there); `artpass.problems` gives the NOTE `CHIBI_NOTE`.

This module is imported lazily, only inside the art pass branch (build.assemble with a `torso` block, the painter
with E on, lint's E sweep, the tests): artpass-ae.md 1.2.
"""
import os

import artpass
from expr import evaluate
from rig import Cube
from util import HEROSRC, HerogenError, load_json

PART_ID = artpass.TORSO_PART
REPLACES = artpass.TORSO_REPLACES
DATA = os.path.join(HEROSRC, "artpass", "torso.json")
CHIBI_NOTE = "torso: chibi keeps the box; E is for teen and adult"
COMMENT = "_comment"
EPS = 1e-6

_DATA = {}


def load():
    """herosrc/artpass/torso.json (read once per process)."""
    if DATA not in _DATA:
        _DATA[DATA] = load_json(DATA)
    return _DATA[DATA]


def applies(model):
    """True on the bases E changes: teen and adult (chibi keeps the box)."""
    return model.form != "chibi"


def _base_spec(model, name):
    """The base template's spec of the cube `name` (bases/_template.json, as rig.load_base reads it)."""
    for spec in model.base["cubes"]:
        if spec["name"] == name:
            return spec
    raise HerogenError("%s: the base %s has no %s box for art pass E" % (model.hero_id, model.base_id, name))


def base_boxes(model):
    """{name: (x0, y0, z0, x1, y1, z1)} of the base boxes E replaces (`chest`, `waist`), evaluated from the base's
    template on the model's dims: what they were before `apply_torso`, whatever the model holds now."""
    out = {}
    for name in REPLACES:
        spec = _base_spec(model, name)
        (x, y, z), (sx, sy, sz) = evaluate(spec["origin"], model.env), evaluate(spec["size"], model.env)
        out[name] = (x, y, z, x + sx, y + sy, z + sz)
    return out


def has_bust(model):
    """True when the base has a bust box (female teen and adult; `skip_if_empty` drops it elsewhere)."""
    spec = _base_spec(model, "bust")
    return all(abs(s) > 1e-9 for s in evaluate(spec["size"], model.env))


def env_of(model, spec, data=None):
    """The names torso.json's expressions read: the base's dims, `pieces`, `taper`, `depth_taper`, `split` and the
    file's `names` (in their order)."""
    data = data or load()
    env = dict(model.env)
    env.update({"pieces": float(spec.pieces), "taper": float(spec.taper), "depth_taper": float(spec.depth_taper)})
    env["split"] = evaluate(data["split"]["bust" if has_bust(model) else "plain"], env)
    for key, text in data["names"].items():
        if key != COMMENT:
            env[key] = evaluate(text, env)
    return env


def pieces(model, spec):
    """[(the base box it replaces, Cube)] of E's pieces on this model, in torso.json's order, for `spec` (an
    artpass.Torso). Pure: the model is not changed. Empty on chibi."""
    if not applies(model):
        return []
    data = load()
    env = env_of(model, spec, data)
    base = {c.name: c for c in model.cubes if c.part == "base"}
    out = []
    for p in data["pieces"]:
        if p.get("pieces", spec.pieces) != spec.pieces:
            continue
        replaced = base.get(p["replaces"])
        if replaced is None:
            raise HerogenError("%s: art pass E needs the base's %s box (already replaced?)" % (model.hero_id,
                                                                                               p["replaces"]))
        origin, size = tuple(evaluate(p["origin"], env)), tuple(evaluate(p["size"], env))
        if any(s <= EPS for s in size):
            raise HerogenError("%s: art pass E piece %s is empty (%s)" % (model.hero_id, p["name"], size))
        out.append((p["replaces"], Cube(name=p["name"], bone=replaced.bone, origin=origin, size=size,
                                        slot=replaced.slot, material=replaced.material, part=PART_ID,
                                        fixed=dict(replaced.fixed), alias=p.get("alias"))))
    return out


def apply_torso(model, spec):
    """Replace the base boxes `chest` and `waist` of `model` by E's pieces for `spec` (an artpass.Torso), in place:
    each piece goes into `model.cubes` at the index of the box it replaces, then every cube's `order` is renumbered
    0..n-1. A no-op on chibi. Returns the pieces (Cubes) added. Never touches `model.parts_used`."""
    made = pieces(model, spec)
    if not made:
        return []
    by_box = {}
    for replaced, cube in made:
        by_box.setdefault(replaced, []).append(cube)
    out = []
    for c in model.cubes:
        if c.part == "base" and c.name in by_box:
            out += by_box.pop(c.name)
        else:
            out.append(c)
    if by_box:
        raise HerogenError("%s: art pass E found no base box %s" % (model.hero_id, ", ".join(sorted(by_box))))
    names = [c.name for c in out]
    if len(set(names)) != len(names):
        raise HerogenError("%s: art pass E: a cube name is used twice" % model.hero_id)
    model.cubes[:] = out
    for i, c in enumerate(model.cubes):
        c.order = i
    for _, cube in made:
        model.use_bone(cube.bone)
    return [cube for _, cube in made]


def replaced_box(cube):
    """The base box a torso piece replaces: its alias (chest_lo -> chest, waist_lo -> waist), else its name."""
    return cube.alias or cube.name


def _encloses(outer, inner, axes=(0, 2)):
    """True when the box `outer` contains the box `inner` on the axes given (x and z by default), give or take EPS."""
    return all(outer[a] <= inner[a] + EPS and outer[a + 3] >= inner[a + 3] - EPS for a in axes)


def _box(c):
    """A cube's box with its inflate."""
    x0, y0, z0, x1, y1, z1 = c.box
    f = c.inflate
    return (x0 - f, y0 - f, z0 - f, x1 + f, y1 + f, z1 + f)


def covering_parts(model):
    """The worn part that hides E, as a list (the NOTE "torso: covered by <part>; E does not show", 2.4): the part
    that occupies `torso` (`model.occupied`, inline parts too) when one of its cubes (unrotated, not flat, its
    inflate counted) encloses the whole of `chest_lo`, the narrowed piece of the chest, so the step does not show
    (armour/breastplate's plate). A part that paints the torso (the tops and the robes paint the base boxes, and the
    pieces through their alias) does not hide it. Empty without E's pieces (chibi, or no `torso` block)."""
    lo = next((c for c in model.cubes if c.part == PART_ID and c.name == "chest_lo"), None)
    owner = model.occupied.get("torso")
    if lo is None or owner is None:
        return []
    for c in model.cubes:
        if c.part == owner and c.rotation is None and c.flat_axis is None \
                and _encloses(_box(c), lo.box, axes=(0, 1, 2)):
            return [owner]
    return []


def clip_problems(model):
    """lint's E sweep (2.4): every torso piece inside the base box it replaces, and no piece poking through a garment
    cube that covered that box: a cube of a worn part (unrotated, not flat, its inflate counted) whose x and z extent
    contains the base box's over some height. There the piece must stay inside the garment's x and z extent. Rest
    pose; [problem lines]."""
    boxes = base_boxes(model)
    mine = [c for c in model.cubes if c.part == PART_ID]
    out = []
    for p in mine:
        b = boxes[replaced_box(p)]
        if not _encloses(b, p.box, axes=(0, 1, 2)):
            out.append("torso piece %s lies outside the base box %s it replaces" % (p.name, replaced_box(p)))
    for g in model.cubes:
        if g.part in ("base", PART_ID) or g.rotation is not None or g.flat_axis is not None:
            continue
        gb = _box(g)
        for p in mine:
            b = boxes[replaced_box(p)]
            lo, hi = max(gb[1], b[1]), min(gb[4], b[4])
            if hi - lo <= EPS or not _encloses(gb, b):
                continue                       # g does not cover the base box p replaces
            if min(hi, p.box[4]) - max(lo, p.box[1]) <= EPS:
                continue                       # p is not at the height where g covered the box
            if not _encloses(gb, p.box):
                d = max(max(gb[a] - p.box[a], p.box[a + 3] - gb[a + 3]) for a in (0, 2))
                out.append("torso piece %s pokes %.3f px through %s, which covered the base %s"
                           % (p.name, d, g.name, replaced_box(p)))
    return out
