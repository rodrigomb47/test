"""Art pass C (docs/heroes-v2/notes/artpass-ae.md 2.2 and section 0): how full a hero's hair is.

Built in step 2. The head is 10 px wide on every form of rig v3, so each width below is divided by 10 ("1.8 head
widths"). The hair is every cube of a part of category `hair` or `hair_mass` (C's add-ons).

- `mass` (the study's measure, reference-study-2.md section 2): the x extent of the hair at or above the chin
  (`head_y`), each cube taken as its unrotated box (rotation ignored), inflate included.
- `rot`: the same with each cube's own rotation applied, on 6 x 6 x 6 sample points per cube.
- `body`: the median, over the 17 planes y = head_y + 2, 2.5, ..., 10, of the hair's exact cross-section width (the
  x extent where each rotated cube meets the plane). One spike or ahoge does not move it. Section 0's first table
  was measured by a lost scratch script whose slicing could not be reproduced; step 2 defined `body` exactly and
  re-measured the 18 made ids (artgen.md, "Art pass A-E", step 2). `mass`, `rot` and `lod` reproduce section 0.
- `lod`: `rot` over the hair cubes outside `fine_` bones (what is drawn beyond 20 blocks).
- `bangs`: on a front orthographic render of the built geometry and texture (raster.py, textures on, so the cap's
  cut-out face area is see-through), the share of the brow band that shows hair: the face-plane rows of the brows
  (rig face.eye_rows.brows, from the brow line to 1 px above the eye body: head_y + 5.5 to + 6.5 on rig v3) over
  |x| < 4. A pixel shows hair when its texel belongs to a hair-material cube of a `hair` or `hair_mass` part.

`looks(hero, model)` splits a hero into its phase looks (the bones each look hides, as HeroModel and
render/scene.HeroAssets.hidden apply them), so C can be checked per look (the helmet waiver, artpass-ae.md 4).

This module is imported lazily (by `artpass` and `cli` inside the functions that need it), never by the chain the
Java unit suite loads at import time.
"""
import json
from dataclasses import dataclass

import numpy as np

from rot import rotate_points

HAIR_CATEGORIES = ("hair", "hair_mass")
HEAD_WIDTH = 10.0                 # px: the head of rig v3 on every form
SAMPLES = 6                       # sample points per cube edge for rot and lod (section 0)
BODY_PLANES = tuple(2.0 + 0.5 * k for k in range(17))      # head-local heights of body's planes
BAND_HALF_WIDTH = 4.0             # px: the brow band spans |x| < 4
BANGS_SCALE = 8                   # screen pixels per model pixel of the bangs render
_EDGES = tuple((a, b) for a in range(8) for b in range(a + 1, 8) if bin(a ^ b).count("1") == 1)


@dataclass(frozen=True)
class HairMass:
    """The hair numbers of one model (or one look of it): counts and widths in head widths."""
    cubes: int
    lod_cubes: int
    mass: float
    rot: float
    body: float
    lod: float


def is_hair(cube):
    """A cube of a `hair` or `hair_mass` part."""
    return cube.part.split("/")[0] in HAIR_CATEGORIES


def _corners(cube):
    """The eight corners of a cube (inflate included) after its own rotation: (8, 3)."""
    (x, y, z), (sx, sy, sz), f = cube.origin, cube.size, cube.inflate
    pts = [(x - f + (sx + 2 * f) * ((i >> 2) & 1), y - f + (sy + 2 * f) * ((i >> 1) & 1),
            z - f + (sz + 2 * f) * (i & 1)) for i in range(8)]
    if cube.rotation is not None:
        pts = rotate_points(pts, cube.rotation, cube.pivot)
    return np.array(pts, dtype=float)


def _samples(cube, n=SAMPLES):
    """n x n x n points through the cube (its corners included, inflate included), after its own rotation."""
    (x, y, z), (sx, sy, sz), f = cube.origin, cube.size, cube.inflate
    t = np.linspace(0.0, 1.0, n)
    pts = [(x - f + (sx + 2 * f) * a, y - f + (sy + 2 * f) * b, z - f + (sz + 2 * f) * d)
           for a in t for b in t for d in t]
    if cube.rotation is not None:
        pts = rotate_points(pts, cube.rotation, cube.pivot)
    return np.array(pts, dtype=float)


def _mass(cubes, hy):
    xs = []
    for c in cubes:
        x0, _, _, x1, y1, _ = c.box
        f = c.inflate
        if y1 + f >= hy - 1e-9:
            xs += [x0 - f, x1 + f]
    return float(max(xs) - min(xs)) / HEAD_WIDTH if xs else 0.0


def _rot_width(cubes, hy):
    if not cubes:
        return 0.0
    pts = np.concatenate([_samples(c) for c in cubes])
    pts = pts[pts[:, 1] >= hy - 1e-9]
    return float(pts[:, 0].max() - pts[:, 0].min()) / HEAD_WIDTH if len(pts) else 0.0


def section_x(corners, y):
    """[x, ...] of the points where a convex box (its 8 corners) meets the plane at height y (empty if it does not)."""
    xs = []
    for a, b in _EDGES:
        ya, yb = corners[a, 1], corners[b, 1]
        if (ya - y) * (yb - y) > 0:
            continue
        if abs(yb - ya) < 1e-12:
            xs += [corners[a, 0], corners[b, 0]]
        else:
            t = (y - ya) / (yb - ya)
            xs.append(corners[a, 0] + t * (corners[b, 0] - corners[a, 0]))
    return xs


def body_widths(cubes, hy):
    """The hair's cross-section width (head widths) on each of body's planes, head_y + 2 to + 10."""
    corners = [_corners(c) for c in cubes]
    out = []
    for dy in BODY_PLANES:
        xs = []
        for p in corners:
            xs += section_x(p, hy + dy)
        out.append((max(xs) - min(xs)) / HEAD_WIDTH if xs else 0.0)
    return out


def _fine_bones(model):
    import artpass
    return artpass._fine_bones(model)


def measure(model, cubes=None):
    """HairMass of a model's hair (every hair cube, or the hair among `cubes`, e.g. one look's visible cubes)."""
    hy = model.env["head_y"]
    hair = [c for c in (model.cubes if cubes is None else cubes) if is_hair(c)]
    fine = _fine_bones(model)
    lod = [c for c in hair if c.bone not in fine]
    return HairMass(cubes=len(hair), lod_cubes=len(lod), mass=_mass(hair, hy), rot=_rot_width(hair, hy),
                    body=float(np.median(body_widths(hair, hy))) if hair else 0.0, lod=_rot_width(lod, hy))


# ------------------------------------------------------------------ looks (the helmet waiver, artpass-ae.md 4)

def _parents(model):
    return {name: (b.parent if b is not None else None) for name, b in
            ((n, model.bones.get(n) or model.catalogue.get(n)) for n in model.bones)}


def look_hidden(hero, model, phase):
    """The bones hidden in the hero's phase-`phase` look, without their children: a pN_ bone before phase N (a p1_
    bone after phase 1), then each phase look up to this one shows and hides its own lists in phase order, the later
    look winning (render/scene.HeroAssets.hidden; the weapon's auto-hidden copies (model.phase_hide) included)."""
    vis = {b: (phase == 1 if p == 1 else phase >= p) for b, p in model.phase_bones().items()}
    phases = {ph["phase"]: ph for ph in (hero.get("art", {}).get("phases") or [])}
    auto = getattr(model, "phase_hide", {}) or {}
    for p in sorted(set(phases) | set(auto)):
        if p > phase:
            continue
        ph = phases.get(p, {})
        for b in ph.get("show", []):
            vis[b] = True
        for b in list(ph.get("hide", [])) + list(auto.get(p, [])):
            vis[b] = False
    return sorted(b for b, v in vis.items() if not v)


def looks(hero, model):
    """[phase, ...]: the hero's looks, phase 1 and every phase its source or its bones name."""
    out = {1}
    out |= {ph["phase"] for ph in (hero.get("art", {}).get("phases") or [])}
    out |= set(model.phase_bones().values())
    out |= set((getattr(model, "phase_hide", {}) or {}).keys())
    return sorted(out)


def visible_cubes(model, hidden):
    """The model's cubes drawn when the bones `hidden` (and everything under them) are hidden."""
    parents = _parents(model)
    hidden = set(hidden)
    gone = {}

    def off(bone):
        if bone not in gone:
            parent = parents.get(bone)
            gone[bone] = bone in hidden or (parent is not None and parent in parents and off(parent))
        return gone[bone]
    return [c for c in model.cubes if not off(c.bone)]


# ------------------------------------------------------------------ bangs (a front render)

def brow_band(rig):
    """(y0, y1) head-local of the brow band: the face-plane rows of the brows (face.eye_rows.brows of the eyes
    plane, at the face density), from the brow line down to 1 px above the eye body."""
    face = rig["face"]
    eyes = face["planes"]["eyes"]
    row = 1.0 / face["density"]
    top = eyes["origin"][1] + eyes["size"][1]
    b0, b1 = face["eye_rows"]["brows"]
    return top - (b1 + 1) * row, top - b0 * row


def _owners(model):
    """(H, W) index of the model cube that owns each texel (-1 where none)."""
    own = np.full((model.tex_h, model.tex_w), -1, dtype=np.int32)
    for i, c in enumerate(model.cubes):
        for (u, v, w, h) in c.uv.values():
            own[v:v + abs(h), u:u + abs(w)] = i
    return own


def bangs(model, image, hidden=(), scale=BANGS_SCALE):
    """The share (0-1) of the brow band that shows hair, on a front orthographic render (no pose, `hidden` bones off)
    of the model's geometry (geo_json, as written to the geo file) and its texture `image` (RGBA, as written)."""
    from geo import GeoModel, geo_json
    from render import raster
    geo = GeoModel(json.loads(json.dumps(geo_json(model))))
    view = raster.View(0.0, 0.0, scale)
    fr = raster.render(geo, np.asarray(image), view, hidden=tuple(hidden), frame=True)
    hy = model.env["head_y"]
    y0, y1 = brow_band(model.rig)
    front = model.rig["head"]["front_z"]
    ax, ay = fr.to_screen(view, raster.to_render((-BAND_HALF_WIDTH, hy + y1, front)))
    bx, by = fr.to_screen(view, raster.to_render((BAND_HALF_WIDTH, hy + y0, front)))
    cols = [i for i in range(fr.rgba.shape[1]) if min(ax, bx) < i + 0.5 < max(ax, bx)]
    rows = [j for j in range(fr.rgba.shape[0]) if min(ay, by) < j + 0.5 < max(ay, by)]
    if not cols or not rows:
        return 0.0
    own = _owners(model)
    hair = np.array([is_hair(c) and c.material == "hair" for c in model.cubes] + [False])
    sub_ids = fr.ids[np.ix_(rows, cols)]
    tex = fr.texels[np.ix_(rows, cols)]
    cube = np.where(sub_ids >= 0, own[tex[..., 1], tex[..., 0]], -1)
    shows = (fr.rgba[np.ix_(rows, cols)][..., 3] > 0) & hair[cube]
    return float(shows.mean())
