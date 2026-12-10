"""herogen lint (HEROES_V2 13.3, task G6a): the parts library on every base, and the sample outfits.

For every part (or the ids and globs given):
- on each of the six bases in the standard build, alone on a mannequin (short hair, the default face, a sword at
  the hip; a hair part replaces the hair; G6c: a weapon is carried as its part says, in its hand, sheath and grip,
  and checked in each hand pose of its style, grips.py): the whole build (assembly, packing into
  the texture, painting, the animation chain), the asset checks of `herogen check` (budgets, whole-texel UVs, islands
  inside the texture, the clear face, the face planes), every cube above the ground in the rest pose, and the
  coplanar-face rule (no two coplanar faces of different colour in the idle stance and the combat stance with the
  sword drawn, from six directions: they z-fight in game);
- on the slim and large builds, and at the minimum and maximum of each param on the smallest and the largest base:
  assembly, packing and the geometry checks (widths and params must not break a part);
- once: every `conflicts` glob names an existing part, every mirrored cube (`<name>:l`) is the exact mirror of its
  right-hand cube, and the part declares what it `occupies` (weapons excepted); C1: every part a part `requires`
  exists, and a part with `requires` is built over those parts everywhere (tails/cat_puff over tails/cat_long).
Then every sample outfit (herosrc/style/outfits.json: the slice heroes' looks, combinations a single part never
shows, such as a sash over a hakama band) on all six bases, with the same checks as a part.

Problems are returned as lines "<what>: <problem>"; `herogen lint` prints them and fails on any.

`herogen lint --artpass` (art pass A, docs/heroes-v2/notes/artpass-ae.md 2.1): the same mannequins and sample outfits
on the six bases, painted with A on (`ARTPASS_BLOCK`, the default tones), with the whole build, the asset checks, the
ground rule, the hand poses and the coplanar-face rule. A gives each cube its own tone, so this is where a coplanar
pair the tone groups miss would show. The build and param extremes and the static checks do not depend on the paint
and are left to the plain `herogen lint`. Art pass C (step 2, 2.2) adds each `hair_mass` part over each `hair` part on
the six bases, and all the `hair_mass` parts together over each `hair` part, with C on at its widest
(`ARTPASS_HAIR_BLOCK`: A's default tones, hair volume 1.5, heavy bangs), the same checks. Art pass D (step 3, 2.3)
needs no job of its own: its `trims` and `props` parts are parts, so each is built on the six bases with A on like any
other (the coplanar-face rule and the tie check catch a fringe piece on its garment's plane), and the plain `herogen
lint` gives them the static rules (each declares its `occupies` tag) and the param extremes. Art pass E (step 4, 2.4)
adds its sweep: every `outfit_top` part and every part whose file mentions `waist_y` (`torso_sweep_ids`: the bottoms,
belts, sashes, apron, breastplate, robes, ...) on the teen and adult bases with A on and E at 3 and at 4 pieces
(`torso_block`), with the same checks plus the torso clipping check (`torso.clip_problems`: every piece inside the
base box it replaces, and none poking through a garment cube that covered that box). The sample outfits are not in
it (2.4 names the parts): the `kagenori` outfit is at the 130 LOD cap on the teen and adult bases, and E's pieces are
LOD cubes (docs/heroes-v2/notes/artgen.md, step 4).
"""
import copy
import fnmatch
import glob
import json
import os

import numpy as np

import build
import validate
from geo import GeoModel, geo_json
from parts import apply_part, apply_weapon, load_part, weapon_defaults
from rig import BASE_IDS, BUILDS, Model
from rot import rotate_points
from util import HEROSRC, HerogenError, load_json
from uvpack import pack

OUTFITS = os.path.join(HEROSRC, "style", "outfits.json")
# the mannequin a part is linted on: neutral body layer, short hair, the default face of the family
LINT_PALETTE = {"skin": "#F1D0B8", "hair": "#4A3F3A", "eyes": "#4F78C8", "primary": "#B5473A",
                "secondary": "#E4DCC8", "accent": "#3F5A86", "trim": "#D9A944", "metal": "#B9C1CD",
                "leather": "#5E4031", "hair_accent": "#C9A27E", "glow": "#8FE3FF"}
SLOT_MAP = {"color": "primary", "trim": "trim", "alt": "secondary", "detail": "accent"}
# the parts sheets dress the mannequin more naturally: a lighter hair colour (strands read), animal parts in the hair
# colours, horns in ivory, headwear in its own default slots
SHEET_PALETTE = dict(LINT_PALETTE, hair="#A8744C", hair_accent="#F2E6D4", accent="#3A3542")
SHEET_SLOTS = {"ears": {"color": "hair", "alt": "blush", "detail": "accent"},
               "tails": {"color": "hair", "alt": "hair_accent", "detail": "accent"},
               "wings": {"color": "accent", "alt": "secondary", "trim": "trim"},
               "horns": {"color": "secondary", "alt": "primary", "detail": "trim"}}
GROUND_EPS = 0.01
# G6c: the emblem the mannequin's stamps take (a part offers a stamp with "emblem": "@"; a hero entry names it), and
# the params a part is linted and shown with where its defaults would leave it empty
EMBLEM = "crest"
LINT_PARAMS = {"markings/crest": {"back": 1, "chest": 1, "sleeves": 1}}
# a part's own default colour that would vanish on the sheet mannequin (the crest's cream on a cream shirt)
SHEET_PART_SLOTS = {"markings/crest": {"color": "primary"}}
# `lint --artpass`: the block the mannequins and outfits wear (A with its default tones, artpass-ae.md 1.1 and 2.1)
ARTPASS_BLOCK = {"version": 1, "tones": {}}
# `lint --artpass`, art pass C (2.2): the block the hair_mass jobs wear, C's volume at its maximum (the rings and side
# lines at their thickest, the tails moved farthest) with heavy bangs
ARTPASS_HAIR_BLOCK = {"version": 1, "tones": {}, "hair": {"volume": 1.5, "bangs": "heavy"}}
# `lint --artpass`, art pass E (2.4): the bases E changes (chibi keeps the box) and the piece counts it is swept with
TORSO_BASES = ("teen_f", "teen_m", "adult_f", "adult_m")
TORSO_PIECES = (3, 4)


def torso_block(pieces):
    """The block of E's sweep: A's default tones and `torso` with `pieces` (3 or 4) at the default taper."""
    return {"version": 1, "tones": {}, "torso": {"pieces": pieces}}


def torso_sweep_ids(ids):
    """E's sweep (2.4) among `ids`: every `outfit_top` part and every part whose file mentions `waist_y` (the plan's
    `grep -l waist_y herosrc/parts/*/*.json`: whatever sits at the waist, where the narrowed pieces are)."""
    from parts import part_path
    out = []
    for pid in ids:
        if pid.split("/")[0] == "outfit_top":
            out.append(pid)
            continue
        with open(part_path(pid), encoding="utf-8") as f:
            if "waist_y" in f.read():
                out.append(pid)
    return out


def with_artpass(hero, block=None):
    """The in-memory hero with art.artpass set (`ARTPASS_BLOCK` unless `block`): `lint --artpass` paints with A."""
    hero = copy.deepcopy(hero)
    hero["art"]["artpass"] = copy.deepcopy(ARTPASS_BLOCK if block is None else block)
    return hero


def weapon_entry(pid, params=None, sheet=False):
    """The art.weapon entry a weapon part is linted and shown with: its own hand, sheath and grip (the part's
    defaults), the mounted copy when it has one, the mannequin's emblem, and the lint colours (the sheets keep the
    part's own slots: steel, leather, wood)."""
    d = weapon_defaults(pid)
    entry = {"prop": pid, "emblem": EMBLEM}
    if not sheet:
        entry.update(SLOT_MAP)
    if params:
        entry["params"] = params
    if d["mount"]:
        entry["mount"] = True
    return entry


def part_ids(patterns=None):
    """Every part id of the library (herosrc/parts/<category>/<name>.json), or those matching the globs given."""
    root = os.path.join(HEROSRC, "parts")
    ids = sorted(os.path.relpath(p, root)[:-5].replace(os.sep, "/")
                 for p in glob.glob(os.path.join(root, "*", "*.json")))
    if patterns:
        ids = [i for i in ids if any(fnmatch.fnmatchcase(i, p) for p in patterns)]
    return ids


def required_entries(pid, sheet=False):
    """C1: the art.parts entries of the parts `pid` is worn over (its `requires`: tails/cat_puff puffs up the fur of
    tails/cat_long), in the colours the part itself gets, so lint and the sheets build it as a hero wears it."""
    cat = pid.split("/")[0]
    out = []
    for req in load_part(pid).get("requires", []) if not pid.startswith("weapons/") else []:
        e = {"part": req}
        if not sheet:
            e.update(SLOT_MAP)
        elif cat in SHEET_SLOTS:
            e.update(SHEET_SLOTS[cat])
        else:
            e.update(SLOT_MAP)
        out.append(e)
    return out


def lint_hero(pid, base_id, params=None, sheet=False):
    """A mannequin on `base_id` wearing part `pid` (an in-memory hero). `sheet` dresses it for the parts sheets
    (natural colours) instead of the lint colours (every slot distinct, so a coplanar face cannot hide)."""
    form, fam = base_id.split("_")
    family = "female" if fam == "f" else "male"
    parts = [{"part": "hair/short_crop", "color": "hair"}]
    art = {"base": family, "form": form, "build": "standard",
           "palette": dict(SHEET_PALETTE if sheet else LINT_PALETTE), "parts": parts,
           "base_layer": {"base_top": "secondary", "base_bottom": "accent", "shoes": "leather"}}
    entry = {"part": pid, "emblem": EMBLEM}
    cat = pid.split("/")[0]
    if not sheet:
        entry.update(SLOT_MAP)
    elif cat in SHEET_SLOTS:
        entry.update(SHEET_SLOTS[cat])
    elif cat not in ("headwear", "accessories", "markings"):
        entry.update(SLOT_MAP)          # clothes in the sheet colours; headwear and details in their own slots
    if sheet:
        entry.update(SHEET_PART_SLOTS.get(pid, {}))
    params = dict(LINT_PARAMS.get(pid, {}), **(params or {}))
    if params:
        entry["params"] = params
    style = None
    if pid.startswith("weapons/"):
        # G6c: the prop as its part says it is carried (hand, sheath, grip), in the hand poses of its style
        art["weapon"] = weapon_entry(pid, params, sheet)
        style = weapon_defaults(pid)["style"]
    elif not sheet:
        # a sword at the hip: the coplanar rule also runs on the combat stance (arms raised: the ends of sleeves,
        # cuffs and gauntlets show) and on a scabbard against skirts and coats
        art["weapon"] = {"prop": "weapons/sword_plain", "hand": "right", "sheathed": "hip"}
    if pid.startswith("hair/"):
        parts[0] = dict(entry, color="hair", detail="hair_accent", alt="primary" if sheet else "secondary")
    elif not pid.startswith("weapons/"):
        for r in required_entries(pid, sheet):
            if r["part"].startswith("hair/"):
                # B5: a part worn over a hairstyle (markings/soul_fire_tips over hair/hime_long) wears that hair in
                # place of the mannequin's own, in the hair's colours
                parts[0] = {"part": r["part"], "color": "hair", "detail": "hair_accent",
                            "alt": "primary" if sheet else "secondary"}
            else:
                parts.append(r)
        parts.append(entry)
    safe = pid.replace("/", "_")
    anims = {"blink": "normal"}
    if style:
        anims["style"] = style
    return {"format": 2, "id": "lint_%s_%s" % (safe, base_id), "name": "%s on %s" % (pid, base_id),
            "gender": family, "art": art, "animations": anims}


def hair_mass_hero(mass_ids, hair_id, base_id):
    """Art pass C: the mannequin on `base_id` wearing the hair part `hair_id` with the `hair_mass` parts `mass_ids`
    over it (in place of the hair/short_crop they require), in the lint colours."""
    hero = lint_hero(mass_ids[0], base_id)
    parts = hero["art"]["parts"]
    parts[0] = dict(parts[0], part=hair_id)
    for mid in mass_ids[1:]:
        parts.append(dict(parts[-1], part=mid))
    names = "+".join(m.split("/")[1] for m in mass_ids)
    hero["id"] = "lint_%s_over_%s_%s" % (names, hair_id.replace("/", "_"), base_id)
    hero["name"] = "%s over %s on %s" % (", ".join(mass_ids), hair_id, base_id)
    return hero


def outfit_hero(outfit, base_id):
    """A sample outfit (an entry of herosrc/style/outfits.json) on a base: its palette, parts, face and weapon."""
    form, fam = base_id.split("_")
    family = "female" if fam == "f" else "male"
    art = json.loads(json.dumps(outfit["art"]))
    art.update({"base": family, "form": form, "build": art.get("build", "standard")})
    return {"format": 2, "id": "outfit_%s_%s" % (outfit["id"], base_id), "name": outfit.get("name", outfit["id"]),
            "gender": family, "art": art, "animations": json.loads(json.dumps(outfit.get("animations",
                                                                                     {"blink": "normal"})))}


def load_outfits():
    data = load_json(OUTFITS)
    return data["outfits"]


def _below_ground(model):
    out = []
    for c in model.cubes:
        x0, y0, z0 = c.origin
        sx, sy, sz = c.size
        pts = [(x0 + a, y0 + b, z0 + d) for a in (0, sx) for b in (0, sy) for d in (0, sz)]
        if c.rotation is not None:
            pts = rotate_points(pts, c.rotation, c.pivot)
        low = min(p[1] for p in pts) - c.inflate
        if low < -GROUND_EPS:
            out.append("%s reaches %.2f px below the ground" % (c.name, -low))
    return out


def full_check(hero, ties=True, model_checks=None):
    """Build an in-memory hero and run the asset checks, the ground rule and (optionally) the coplanar-face rule;
    `model_checks(model) -> [problems]` runs last on the assembled model (art pass E's torso clipping check)."""
    import io

    from PIL import Image

    import cli
    hid = hero["id"]
    try:
        files, b = build.build_files(hid, hero)
    except HerogenError as e:
        return [str(e)]
    paths = build.out_paths(hid)
    geo = GeoModel(json.loads(files[paths["geo"]]))
    tex = np.array(Image.open(io.BytesIO(files[paths["texture"]])).convert("RGBA"))
    problems = validate.check_built(geo, tex, asymmetric=b.spec["asymmetric"])
    problems += _below_ground(b.model)
    if ties:
        problems += cli.tie_problems(hid, files, b, hint=False)
    problems += hand_pose_problems(hero, files, b, ties)
    if model_checks is not None:
        problems += model_checks(b.model)
    return problems


def hand_pose_problems(hero, files, b, ties=True):
    """G6c: the weapon in each hand pose of its style (grips.py): clear of the body and the ground, the second hand
    on a two-handed prop, and (with `ties`) the coplanar rule with the weapon drawn."""
    import grips
    if grips.style_of_weapon(hero)[0] is None:
        return []
    assets = None
    if ties:
        from anim import library as animlib
        from render.scene import HeroAssets
        files = dict(files)
        files.update(animlib.core().files())
        files.update(animlib.style(animlib.style_of(b.hero)).files())
        assets = HeroAssets(hero["id"], files, b.hero)
    return grips.problems(hero, b, assets, ties)


def geometry_check(pid, base_id, build_name="standard", params=None):
    """Assembly, packing and the geometry checks only (no painting): the cheap pass for builds and param extremes."""
    m = Model("lint", base_id, build_name)
    try:
        if pid.startswith("weapons/"):
            apply_weapon(m, weapon_entry(pid, params or {}))
        else:
            entry = {"part": pid, "params": dict(LINT_PARAMS.get(pid, {}), **(params or {})), "emblem": EMBLEM}
            entry.update(SLOT_MAP)
            reqs = required_entries(pid)
            for i, r in enumerate(reqs):
                apply_part(m, r, i)
            apply_part(m, entry, len(reqs))
        pack(m)
    except HerogenError as e:
        return [str(e)]
    geo = GeoModel(json.loads(json.dumps(geo_json(m))))
    return validate.check_geometry(geo, np.zeros((m.tex_h, m.tex_w, 4), dtype=np.uint8)) + _below_ground(m)


def static_check(pid, all_ids):
    """Base-independent rules: conflicts name parts, mirrored cubes mirror, occupies is declared."""
    part = load_part(pid)
    out = []
    for g in part.get("conflicts", []):
        if not any(fnmatch.fnmatchcase(i, g) for i in all_ids):
            out.append("conflicts %r matches no part" % g)
    if not part.get("occupies") and part.get("category") != "weapons":
        out.append("declares no occupies tags (two parts on one slot could not be refused)")
    for r in part.get("requires", []):
        if r not in all_ids:
            out.append("requires %r, which is not a part" % r)
    m = Model("lint", "adult_m")
    try:
        if pid.startswith("weapons/"):
            apply_weapon(m, weapon_entry(pid))
        else:
            entry = {"part": pid, "emblem": EMBLEM}
            if pid in LINT_PARAMS:
                entry["params"] = dict(LINT_PARAMS[pid])
            entry.update(SLOT_MAP)
            reqs = required_entries(pid) if all(r in all_ids for r in part.get("requires", [])) else []
            for i, r in enumerate(reqs):
                apply_part(m, r, i)
            apply_part(m, entry, len(reqs))
    except HerogenError as e:
        return out + [str(e)]
    by_name = {c.name: c for c in m.cubes}
    for c in m.cubes:
        if not c.name.endswith(":l") or c.part != pid:
            continue
        r = by_name.get(c.name[:-2])
        if r is None:
            out.append("%s has no right-hand cube" % c.name)
            continue
        want = (round(-(r.origin[0] + r.size[0]), 3), round(r.origin[1], 3), round(r.origin[2], 3))
        got = tuple(round(v, 3) for v in c.origin)
        if want != got or tuple(round(v, 3) for v in r.size) != tuple(round(v, 3) for v in c.size):
            out.append("%s is not the mirror of %s" % (c.name, r.name))
        if r.rotation is not None:
            mr = (r.rotation[0], -r.rotation[1], -r.rotation[2])
            if c.rotation is None or any(abs(a - b) > 1e-6 for a, b in zip(mr, c.rotation)):
                out.append("%s is not rotated as the mirror of %s" % (c.name, r.name))
    return out


def _job(job):
    kind = job[0]
    if kind == "part":
        _, pid, base_id, ties = job
        return "%s on %s" % (pid, base_id), full_check(lint_hero(pid, base_id), ties)
    if kind == "artpass":
        _, what, base_id, ties = job
        if isinstance(what, dict):
            label, hero = "outfit %s on %s" % (what["id"], base_id), outfit_hero(what, base_id)
        else:
            label, hero = "%s on %s" % (what, base_id), lint_hero(what, base_id)
        return label + " (A)", full_check(with_artpass(hero), ties)
    if kind == "artpass_hair":
        _, mass_ids, hair_id, base_id, ties = job
        label = "%s over %s on %s (A, C)" % (", ".join(mass_ids), hair_id, base_id)
        return label, full_check(with_artpass(hair_mass_hero(mass_ids, hair_id, base_id), ARTPASS_HAIR_BLOCK), ties)
    if kind == "artpass_torso":
        import torso
        _, pid, base_id, pieces, ties = job
        return ("%s on %s (A, E %d pieces)" % (pid, base_id, pieces),
                full_check(with_artpass(lint_hero(pid, base_id), torso_block(pieces)), ties, torso.clip_problems))
    if kind == "geometry":
        _, pid, base_id, build_name, params = job
        what = "%s on %s %s%s" % (pid, base_id, build_name,
                                  " " + ", ".join("%s=%g" % kv for kv in sorted(params.items())) if params else "")
        return what, geometry_check(pid, base_id, build_name, params)
    if kind == "outfit":
        _, outfit, base_id, ties = job
        return "outfit %s on %s" % (outfit["id"], base_id), full_check(outfit_hero(outfit, base_id), ties)
    raise ValueError(kind)


def jobs(ids, ties=True, outfits=True, builds=True, params=True):
    out = []
    for pid in ids:
        for base_id in BASE_IDS:
            out.append(("part", pid, base_id, ties))
        if builds:
            for base_id in BASE_IDS:
                for build_name in BUILDS:
                    if build_name != "standard":
                        out.append(("geometry", pid, base_id, build_name, {}))
        if params:
            spec = load_part(pid).get("params", {})
            for name, p in sorted(spec.items()):
                for v in (p.get("min"), p.get("max")):
                    if v is None:
                        continue
                    for base_id in ("chibi_f", "adult_m"):
                        out.append(("geometry", pid, base_id, "standard", {name: v}))
    if outfits:
        for o in load_outfits():
            for base_id in BASE_IDS:
                out.append(("outfit", o, base_id, ties))
    return out


def artpass_jobs(ids, ties=True, outfits=True):
    """`lint --artpass`: each part's mannequin (D's trims/ and props/ parts too) and each sample outfit on the six
    bases, painted with A on; C (2.2):
    each `hair_mass` part among `ids` over each `hair` part on the six bases, and those parts together (when there are
    several) over each `hair` part, with C on (`ARTPASS_HAIR_BLOCK`); E (2.4): each part of `torso_sweep_ids(ids)`
    on the teen and adult bases with E at 3 and 4 pieces (`torso_block`; the parts only, as 2.4 says)."""
    out = [("artpass", pid, base_id, ties) for pid in ids for base_id in BASE_IDS]
    masses = [pid for pid in ids if pid.split("/")[0] == "hair_mass"]
    combos = [(m,) for m in masses] + ([tuple(masses)] if len(masses) > 1 else [])
    out += [("artpass_hair", combo, hair_id, base_id, ties) for combo in combos for hair_id in part_ids(["hair/*"])
            for base_id in BASE_IDS]
    out += [("artpass_torso", pid, base_id, n, ties) for pid in torso_sweep_ids(ids) for base_id in TORSO_BASES
            for n in TORSO_PIECES]
    if outfits:
        out += [("artpass", o, base_id, ties) for o in load_outfits() for base_id in BASE_IDS]
    return out


def run(patterns=None, ties=True, outfits=True, workers=None, progress=None, artpass=False):
    """Lint the library (or the parts matching `patterns`) and the sample outfits. Returns the problem lines.
    `artpass`: the art pass mode (the module docstring), the painted mannequins and outfits only."""
    all_ids = part_ids()
    ids = part_ids(patterns)
    if patterns and not ids:
        raise HerogenError("no part matches %s" % ", ".join(patterns))
    problems = []
    if artpass:
        todo = artpass_jobs(ids, ties=ties, outfits=outfits and not patterns)
    else:
        for pid in ids:
            problems += ["%s: %s" % (pid, p) for p in static_check(pid, all_ids)]
        todo = jobs(ids, ties=ties, outfits=outfits and not patterns)
    workers = workers or min(4, os.cpu_count() or 1)
    if workers > 1:
        import multiprocessing
        ctx = multiprocessing.get_context("fork")
        with ctx.Pool(workers) as pool:
            results = pool.imap(_job, todo, chunksize=2)
            for what, found in results:
                problems += ["%s: %s" % (what, p) for p in found]
                if progress:
                    progress(what, found)
    else:
        for job in todo:
            what, found = _job(job)
            problems += ["%s: %s" % (what, p) for p in found]
            if progress:
                progress(what, found)
    return problems
