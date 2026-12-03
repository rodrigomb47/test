"""Art pass A-E (docs/heroes-v2/notes/artpass-ae.md): the opt-in block, the art-round lock and the new-hero rule.

The owner's decision (2026-12-02): "a b c d e you can do all that but no need to rework the heroes already made".
A new hero opts into the pass with one block inside `art` (1.1):

    "artpass": {"version": 1,
                "tones": {"steps": 9, "jitter": 1, "outline": true, "root_light": false, "no_jitter": []},   (A)
                "hair":  {"volume": 1.0, "bangs": "heavy"},                                                    (C)
                "torso": {"pieces": 3, "taper": 0.5, "depth_taper": 0.25}}                                     (E)

D has no key (a hero wears parts of the categories `trims/` and `props/`), C's add-ons are parts of `hair_mass/` and
B is a shared overlay. `parse(art)` validates the block: an unknown key, a value out of range or a `no_jitter` id the
hero does not wear is an error, so a typo never turns an option off in silence.

What this module holds (step 0b):

- The art-round lock (1.6): while `ART_ROUND_OPEN` is True nothing is written under `src/` unless the environment
  variable HEROGEN_WRITE_SRC=1 is set (the Java round, or on the lead's word). `src_write_refused` is the check the
  two sinks run (`build.write_files`, `icons.write`); `cli` runs `write_locked` first for a clear message. The lead
  sets the flag to False in a commit of its own when the art round ends (artpass-ae.md 7).
- The rule (section 4): `problems(hero_id, hero, built)` -> (errors, notes). The 18 made ids (`GRANDFATHERED`) keep
  their art and may not carry the block; any other id must use the pass: A (`tones`), C (the hair thresholds), D (at
  least 8 cubes of worn `trims/`/`props/` parts) and E (`torso` on a teen or adult base), within the budgets.
- `off_twin` (5.3): the same hero with the pass taken off, built in memory for the before/after previews.

Options are parsed before they are built: until the step that builds an option is done, a build of a hero that
turns it on raises "art pass option <X> is not built yet (step <N>)" (`refuse_unbuilt`), so nothing half-built is
ever produced. Each step removes its letter from `NOT_BUILT`. C's hair thresholds are a placeholder until step 2: a
new hero gets "C: not measurable before step 2", so the rule fails closed.

At its top this module imports only `madeset` and the standard library: `build` imports it, and the Java unit suite
loads that chain (artpass-ae.md 1.2 and 6.0). `util.HerogenError` is imported where an error is raised.
"""
import copy
import os
from dataclasses import dataclass

import madeset

# ------------------------------------------------------------------ the art-round lock (1.6)

# True while the art pass round runs beside the Java round: nothing is written under src/ unless HEROGEN_WRITE_SRC=1.
ART_ROUND_OPEN = True
WRITE_SRC_ENV = "HEROGEN_WRITE_SRC"
# The repository root, from this file's own path (as util.ROOT), so a worktree checks its own src/.
REPO_ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
LOCK_MESSAGE = ("the art pass round is open (artpass.ART_ROUND_OPEN): nothing is written under src/ (set "
                "HEROGEN_WRITE_SRC=1 only in the Java round or on the lead's word)")


def write_locked():
    """LOCK_MESSAGE while the art round is open and HEROGEN_WRITE_SRC=1 is not set; else None."""
    if ART_ROUND_OPEN and os.environ.get(WRITE_SRC_ENV) != "1":
        return LOCK_MESSAGE
    return None


def under_src(path, root=REPO_ROOT):
    """True when `path` (relative to `root`, or absolute) lies under <repository>/src/."""
    full = os.path.realpath(os.path.join(root, path))
    src = os.path.realpath(os.path.join(REPO_ROOT, "src"))
    return full == src or full.startswith(src + os.sep)


def src_write_refused(path, root=REPO_ROOT):
    """The refusal for writing `path` (relative to `root`, or absolute) while the lock holds; None when the write may
    go ahead (the lock is off, HEROGEN_WRITE_SRC=1 is set, or the path is not under <repository>/src/)."""
    locked = write_locked()
    if locked and under_src(path, root):
        return "%s: %s" % (os.path.relpath(os.path.realpath(os.path.join(root, path)), os.path.realpath(REPO_ROOT))
                           .replace(os.sep, "/"), locked)
    return None


# ------------------------------------------------------------------ the made set and the categories

# The 18 made ids keep their art byte for byte (owner, 2026-12-02). Never extended (artpass-ae.md 1.5 and 4).
GRANDFATHERED = frozenset(madeset.MADE_IDS)
# The part categories the art pass adds (C's add-ons, D's trims and props). No other category gains a part file.
ARTPASS_CATEGORIES = ("hair_mass", "trims", "props")
# E's torso pieces carry this part id (a label, not a part file; step 4's torso.PART_ID reuses it). They replace the
# base's `chest` and `waist` boxes, so E adds (pieces - 2) cubes.
TORSO_PART = "artpass/torso"
TORSO_REPLACES = ("chest", "waist")

# Options not built yet: letter -> the step of artpass-ae.md 6 that builds it. Each step removes its letter.
NOT_BUILT = {"A": 1, "C": 2, "D": 3, "E": 4}

# C's hair thresholds (2.2), checked from step 2 (hairmass.py measures them); a constant, not per hero.
MASS_MIN = 1.8
BODY_MIN = 1.6
LOD_MIN = 1.4
# The budgets of section 4: cubes and LOD cubes (outside fine_ bones) per option.
C_MAX_CUBES, C_MAX_LOD = 30, 6
D_MAX_CUBES, D_MAX_LOD = 40, 2
D_MIN_CUBES = 8
E_MAX_ADDED = 2

OWNER_RULE = "owner, 2026-12-02; docs/heroes-v2/notes/artpass-ae.md"
MADE_RULE = "owner, 2026-12-02: 'no need to rework the heroes already made'"


def _error(msg):
    from util import HerogenError
    return HerogenError(msg)


# ------------------------------------------------------------------ the block (1.1)

@dataclass(frozen=True)
class Tones:
    """A: one flat tone per cube from a 9-step ramp (2.1)."""
    steps: int = 9
    jitter: int = 1
    outline: bool = True
    root_light: bool = False
    no_jitter: tuple = ()


@dataclass(frozen=True)
class Hair:
    """C: fuller hair (2.2)."""
    volume: float = 1.0
    bangs: str = "heavy"


@dataclass(frozen=True)
class Torso:
    """E: a tapered torso (2.4)."""
    pieces: int = 3
    taper: float = 0.5
    depth_taper: float = 0.25


@dataclass(frozen=True)
class Spec:
    """A parsed art.artpass block. A sub-spec is None when its sub-block is absent (that option is off)."""
    version: int = 1
    tones: Tones = None
    hair: Hair = None
    torso: Torso = None


# key -> (kind, allowed, default); kind "int" and "num" take ranges (lo, hi) or a tuple of values, "bool" and "enum"
_TONES = {"steps": ("int", (7, 9), 9), "jitter": ("int", range(0, 3), 1), "outline": ("bool", None, True),
          "root_light": ("bool", None, False), "no_jitter": ("ids", None, ())}
_HAIR = {"volume": ("num", (0.0, 1.5), 1.0), "bangs": ("enum", ("normal", "heavy"), "heavy")}
_TORSO = {"pieces": ("int", (3, 4), 3), "taper": ("num", (0.25, 1.0), 0.5), "depth_taper": ("num", (0.0, 0.5), 0.25)}
_BLOCKS = {"tones": (_TONES, Tones), "hair": (_HAIR, Hair), "torso": (_TORSO, Torso)}
COMMENT = "_comment"


def _value(where, kind, allowed, v, worn):
    if kind == "bool":
        if not isinstance(v, bool):
            raise _error("%s must be true or false" % where)
        return v
    if kind == "enum":
        if v not in allowed:
            raise _error("%s must be %s" % (where, " or ".join('"%s"' % a for a in allowed)))
        return v
    if kind == "ids":
        if not isinstance(v, list) or not all(isinstance(x, str) for x in v):
            raise _error("%s must be a list of part ids" % where)
        stray = sorted(set(v) - worn)
        if stray:
            raise _error("%s: %s not worn by this hero" % (where, ", ".join(stray)))
        return tuple(v)
    if isinstance(v, bool) or not isinstance(v, (int, float)) or (kind == "int" and not isinstance(v, int)):
        raise _error("%s must be %s" % (where, "a whole number" if kind == "int" else "a number"))
    if kind == "int":
        ok = v in allowed
        text = ("%d-%d" % (allowed[0], allowed[-1]) if isinstance(allowed, range)
                else " or ".join(str(a) for a in allowed))
    else:
        ok = allowed[0] <= v <= allowed[1]
        text = "%g-%g" % allowed
    if not ok:
        raise _error("%s is %r, out of range (%s)" % (where, v, text))
    return float(v) if kind == "num" else v


def part_category(entry):
    """The category of one art.parts entry: the folder of its part file under herosrc/parts/ ("" for anything
    else). An inline part is "inline" whatever `category` it declares: the preview tools of anim/core_preview.py and
    anim/style_preview.py are inline parts with category "props", and they are not D's props/ parts."""
    part = entry.get("part") if isinstance(entry, dict) else None
    if isinstance(part, str):
        return part.split("/")[0] if "/" in part else ""
    if isinstance(part, dict):
        return "inline"
    return ""


def worn_part_ids(art):
    """Every part id the hero wears: art.parts (phase parts too; inline parts have no id) and the weapon's props."""
    ids = {e["part"] for e in art.get("parts", []) or [] if isinstance(e, dict) and isinstance(e.get("part"), str)}
    weapon = art.get("weapon") or {}
    for w in (weapon, weapon.get("offhand") or {}):
        if isinstance(w, dict) and isinstance(w.get("prop"), str):
            ids.add(w["prop"])
    return ids


def parse(art):
    """art.artpass -> Spec, or None when the hero has no block (every option off: the old path, artpass-ae.md 1.2).
    Raises util.HerogenError on an unknown key, a value out of range or a no_jitter id the hero does not wear."""
    if "artpass" not in art:
        return None
    block = art["artpass"]
    if not isinstance(block, dict):
        raise _error("art.artpass must be an object")
    unknown = sorted(set(block) - {"version", COMMENT} - set(_BLOCKS))
    if unknown:
        raise _error("art.artpass: unknown key %s (version, %s)" % (", ".join(unknown), ", ".join(_BLOCKS)))
    if "version" not in block:
        raise _error("art.artpass.version is required (1)")
    version = block["version"]
    if isinstance(version, bool) or version != 1 or not isinstance(version, int):
        raise _error("art.artpass.version is %r; only 1 is known" % (version,))
    worn = worn_part_ids(art)
    subs = {}
    for name, (keys, cls) in _BLOCKS.items():
        if name not in block:
            subs[name] = None
            continue
        sub = block[name]
        if not isinstance(sub, dict):
            raise _error("art.artpass.%s must be an object" % name)
        unknown = sorted(set(sub) - set(keys) - {COMMENT})
        if unknown:
            raise _error("art.artpass.%s: unknown key %s (%s)" % (name, ", ".join(unknown), ", ".join(keys)))
        values = {}
        for key, (kind, allowed, default) in keys.items():
            values[key] = (_value("art.artpass.%s.%s" % (name, key), kind, allowed, sub[key], worn)
                           if key in sub else default)
        subs[name] = cls(**values)
    return Spec(version=1, **subs)


def options_on(spec, art):
    """The option letters a hero turns on: A, C and E by the block, C by a worn hair_mass part, D by a worn trims or
    props part."""
    on = set()
    if spec is not None:
        if spec.tones is not None:
            on.add("A")
        if spec.hair is not None:
            on.add("C")
        if spec.torso is not None:
            on.add("E")
    cats = {part_category(e) for e in art.get("parts", []) or []}
    if "hair_mass" in cats:
        on.add("C")
    if cats & {"trims", "props"}:
        on.add("D")
    return on


def refuse_unbuilt(spec, art):
    """Raise when the hero turns on an option whose step is not built yet (NOT_BUILT): nothing half-built."""
    late = sorted(o for o in options_on(spec, art) if o in NOT_BUILT)
    if late:
        raise _error("; ".join("art pass option %s is not built yet (step %d)" % (o, NOT_BUILT[o]) for o in late))


# ------------------------------------------------------------------ the rule (section 4)

def _model_of(built):
    """The assembled model of `built`: a build.Built (its .model), a rig.Model, or None."""
    return getattr(built, "model", built)


def _fine_bones(model):
    """Bones hidden beyond the fine distance: every fine_ bone and everything under it (validate.lod_cubes)."""
    fine = set()
    for name in model.bones:
        n = name
        while n is not None:
            if n.startswith("fine_"):
                fine.add(name)
                break
            bone = model.bones.get(n) or model.catalogue.get(n)
            n = bone.parent if bone is not None else None
    return fine


def counts(model):
    """{option: (cubes, lod cubes)} of what the art pass added to a model: C the hair_mass cubes, D the trims and
    props cubes, E the torso pieces beyond the two base boxes they replace (all LOD: the body)."""
    fine = _fine_bones(model)
    out = {"C": [0, 0], "D": [0, 0], "E": [0, 0]}
    for c in model.cubes:
        cat = c.part.split("/")[0]
        key = "C" if cat == "hair_mass" else "D" if cat in ("trims", "props") else "E" if c.part == TORSO_PART else None
        if key:
            out[key][0] += 1
            out[key][1] += 0 if c.bone in fine else 1
    if out["E"][0]:
        out["E"] = [out["E"][0] - len(TORSO_REPLACES), out["E"][1] - len(TORSO_REPLACES)]
    return {k: tuple(v) for k, v in out.items()}


def c_missing(model):
    """C's hair thresholds (MASS_MIN, BODY_MIN, LOD_MIN) on a new hero. A placeholder until step 2 builds the measure
    (hairmass.py): it fails closed."""
    return ["C: not measurable before step 2 (hair mass >= %g, body >= %g, lod >= %g from then on)"
            % (MASS_MIN, BODY_MIN, LOD_MIN)]


def missing(hero_id, hero, built=None):
    """[(option, what is missing)] for a hero outside GRANDFATHERED: the source-only rules first (the block, A's
    tones, E's torso), then those that need the hero as built (C, D and the budgets). Empty when it uses the pass.
    `built` is a build.Built or the assembled rig.Model; without it the build rules fail closed."""
    from util import HerogenError
    art = hero.get("art") or {}
    out = []
    try:
        spec = parse(art)
    except HerogenError as e:   # the block is wrong, so nothing of it counts
        out.append(("block", "art.artpass is invalid: %s" % e))
        spec = None
    if spec is None and not out:
        out.append(("A", "A: no art.artpass block"))
    elif spec is not None and spec.tones is None:
        out.append(("A", "A: art.artpass has no tones"))
    form = art.get("form", "adult")
    if form != "chibi" and (spec is None or spec.torso is None):
        out.append(("E", "E: no torso on a%s %s base (only chibi keeps the box)" % ("n" if form[:1] in "aeiou" else "",
                                                                                   form)))
    model = _model_of(built)
    if model is None:
        out.append(("build", "C, D and the budgets: not measured (the rule needs the hero as built)"))
        return _in_order(out)
    out += [("C", m) for m in c_missing(model)]
    have = counts(model)
    worn = sorted(p for p in model.parts_used if p.split("/")[0] in ("trims", "props"))
    if not worn:
        out.append(("D", "D: no worn part from trims/ or props/"))
    elif have["D"][0] < D_MIN_CUBES:
        out.append(("D", "D: %d cubes from trims/ and props/ (%s), fewer than %d" % (have["D"][0], ", ".join(worn),
                                                                                       D_MIN_CUBES)))
    for opt, (cubes, lod), (max_cubes, max_lod) in (("C", have["C"], (C_MAX_CUBES, C_MAX_LOD)),
                                                    ("D", have["D"], (D_MAX_CUBES, D_MAX_LOD)),
                                                    ("E", have["E"], (E_MAX_ADDED, E_MAX_ADDED))):
        if cubes > max_cubes or lod > max_lod:
            out.append((opt, "%s: over budget, %d cubes (at most %d) and %d LOD (at most %d)"
                        % (opt, cubes, max_cubes, lod, max_lod)))
    return _in_order(out)


_ORDER = ("block", "A", "C", "D", "E", "build")


def _in_order(gaps):
    """The gaps listed by option (block, A, C, D, E, then what was not measured), in the order they were found."""
    return sorted(gaps, key=lambda g: _ORDER.index(g[0]))


def problems(hero_id, hero, built=None):
    """(errors, notes) of the art-pass rule (artpass-ae.md 4) for one hero source. A made id (GRANDFATHERED) is checked
    from its source alone and never built or parsed here: with art.artpass it is an error, without it one NOTE. Any
    other id gets one error listing what it is missing (`missing`). `herogen check` prints these after the file rules;
    they never go into assets.check_committed (HeroAssetsTest compares its messages with the Java checker's)."""
    art = hero.get("art") or {}
    if hero_id in GRANDFATHERED:
        if "artpass" in art:
            return (["%s is a made hero (%s); it keeps its art: remove art.artpass" % (hero_id, MADE_RULE)], [])
        return ([], ["art pass: a made hero, keeps its art (%s); hair numbers from step 2" % MADE_RULE])
    gaps = missing(hero_id, hero, built)
    if not gaps:
        return ([], [])
    return (["%s: new heroes use the art pass (%s): %s" % (hero_id, OWNER_RULE, "; ".join(t for _, t in gaps))], [])


def check_grandfathered(ids=None):
    """[problems] when the grandfathered set is not the 18-id pin (madeset.MADE_IDS and its sha256)."""
    import hashlib
    ids = GRANDFATHERED if ids is None else frozenset(ids)
    out = []
    added = sorted(ids - set(madeset.MADE_IDS))
    removed = sorted(set(madeset.MADE_IDS) - ids)
    if added or removed:
        out.append("the grandfathered ids are not madeset.MADE_IDS:%s%s" % (
            " added " + ", ".join(added) if added else "", " removed " + ", ".join(removed) if removed else ""))
    sha = hashlib.sha256("\n".join(sorted(ids)).encode("utf-8")).hexdigest()
    if sha != madeset.MADE_IDS_SHA256 or len(ids) != 18:
        out.append("the grandfathered ids (%d) do not match the 18-id pin (madeset.MADE_IDS_SHA256)" % len(ids))
    return out


# ------------------------------------------------------------------ the off twin (5.3)

def off_twin(hero):
    """A deep copy of `hero` with the pass taken off: id `<id>_off`, no art.artpass, and no worn part of hair_mass/,
    trims/ or props/. Built in memory (build.build_files(id, hero=twin)); never a file, and the rule never sees it."""
    twin = copy.deepcopy(hero)
    twin["id"] = hero["id"] + "_off"
    art = twin.setdefault("art", {})
    art.pop("artpass", None)
    if "parts" in art:
        art["parts"] = [e for e in art["parts"] or [] if part_category(e) not in ARTPASS_CATEGORIES]
    return twin
