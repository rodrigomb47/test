"""Art pass A-E (docs/heroes-v2/notes/artpass-ae.md): the opt-in block, the art-round lock and the new-hero rule.

The owner's decision (2026-12-02): "a b c d e you can do all that but no need to rework the heroes already made".
A new hero opts into the pass with one block inside `art` (1.1):

    "artpass": {"version": 1,
                "tones": {"steps": 9, "jitter": 1, "outline": true, "root_light": true, "no_jitter": []},    (A)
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
  Every hero checked with its build gets the hair NOTE (mass, rot, body, lod and bangs, `hairmass.py`, step 2).
- C (step 2, 2.2): `MASS_MIN`, `BODY_MIN` and `LOD_MIN` are hard errors, checked per look (each phase look's visible
  hair); `BANGS_MIN` is None until the lead accepts a number (bangs is in the NOTE only). The helmet waiver (section
  4, owner 2026-12-03: "There can be helmet"): a look whose visible cubes include a helmet (`HELMETS`, or a part that
  declares `"helmet": true`) is exempt from C's thresholds, with one NOTE naming the waiver.
- D (step 3, 2.3): counted from the worn `trims/` and `props/` parts (`gen.fringes` and the kit of eight parts); the
  rule here did not change.
- E (step 4, 2.4): the torso pieces (`torso.py`, part id `TORSO_PART`) replace the base boxes `chest` and `waist` and
  count as the base body everywhere but the UV packer (`is_body`: the painter's slot groups, A's scope, the weapon
  check, the skeleton's body points). With its build a hero with `torso` gets E's NOTEs (`e_notes`): chibi keeps the
  box; a worn part that hides the narrowed chest.
- `off_twin` (5.3): the same hero with the pass taken off, built in memory for the before/after previews.

Options are parsed before they are built: until the step that builds an option is done, a build of a hero that
turns it on raises "art pass option <X> is not built yet (step <N>)" (`refuse_unbuilt`), so nothing half-built is
ever produced. Each step removes its letter from `NOT_BUILT`. Without a build (a source alone) C, D and the budgets
are "not measured" and the rule fails closed.

At its top this module imports only `madeset` and the standard library: `build` imports it, and the Java unit suite
loads that chain (artpass-ae.md 1.2 and 6.0). `util.HerogenError` is imported where an error is raised.
"""
import copy
import hashlib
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


def is_body(cube):
    """True for a cube of the base body: the base's own boxes (part "base") and E's torso pieces (`TORSO_PART`, 2.4),
    which replace the base's `chest` and `waist` and are the body wherever a check or the painter asks for it (only
    `uvpack.pack` keeps them out of the base's UV area). Off the art pass no cube has the label, so this is
    `part == "base"`."""
    return cube.part == "base" or cube.part == TORSO_PART

# Options not built yet: letter -> the step of artpass-ae.md 6 that builds it. Each step removes its letter.
NOT_BUILT = {}            # A: built in step 1 (2.1, flat tones); C: built in step 2 (2.2, fuller hair); D: built
#                           in step 3 (2.3, the fringes generator and the trims/props kit); E: built in step 4 (2.4,
#                           the tapered torso, torso.py)

# C's hair thresholds (2.2, measured by hairmass.py from step 2); constants, not per hero, so a hero cannot lower them.
MASS_MIN = 1.8
BODY_MIN = 1.6
LOD_MIN = 1.4
# Bangs is provisional (2.2): None until the lead accepts a number, and then a hard error like the three above. Step 2
# measured the made set (median 0.43) and proposed 0.6, one band row (1/8 at the bangs render's scale) above it,
# rounded up (artgen.md, "Art pass A-E", step 2). Until then bangs is in the hair NOTE only.
BANGS_MIN = None
# The helmet waiver (section 4; owner, 2026-12-03: "There can be helmet"): a look whose visible cubes include a helmet
# is exempt from C's thresholds. Listed by id because these files may not change (1.4); a new part file declares
# "helmet": true instead (an inline part too).
HELMETS = frozenset({"headwear/kabuto", "headwear/visored_helm"})
WAIVER_RULE = "owner, 2026-12-03: 'There can be helmet'"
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
    root_light: bool = True                       # step 1r (2026-12-10): the default keeps the in-face root light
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
          "root_light": ("bool", None, True), "no_jitter": ("ids", None, ())}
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


def _declares_helmet(part_id):
    """True when the part file `part_id` exists and declares "helmet": true."""
    import parts
    try:
        path = parts.part_path(part_id)
    except Exception:           # not a <category>/<name> id: no file, so no helmet
        return False
    return os.path.isfile(path) and parts.load_part(part_id).get("helmet") is True


def helmet_parts(art):
    """The part ids (as the model's cubes carry them) of the helmets a hero wears in art.parts: an id in HELMETS, a
    part file that declares "helmet": true, or an inline part that does (its id, "inline/<index>" by default)."""
    out = set()
    for i, entry in enumerate(art.get("parts", []) or []):
        part = entry.get("part") if isinstance(entry, dict) else None
        if isinstance(part, dict):
            if part.get("helmet") is True:
                out.add(part.get("id", "inline/%d" % i))
        elif isinstance(part, str) and (part in HELMETS or _declares_helmet(part)):
            out.add(part)
    return out


def hair_looks(hero, model):
    """[(phase, hairmass.HairMass of the hair visible in that look, sorted helmet ids visible in it)] for each look of
    the hero (phase 1 and each phase look: hairmass.looks)."""
    import hairmass
    helmets = helmet_parts(hero.get("art") or {})
    out = []
    for phase in hairmass.looks(hero, model):
        visible = hairmass.visible_cubes(model, hairmass.look_hidden(hero, model, phase))
        out.append((phase, hairmass.measure(model, visible), sorted({c.part for c in visible if c.part in helmets})))
    return out


def _image_of(built):
    """The phase 1 texture of a build.Built (an RGBA array); None for a bare model or a stand-in."""
    image = getattr(built, "image", None)
    return image if hasattr(image, "shape") and not callable(image) else None


def _phases(phases):
    return "phase %s look%s" % (" and ".join(str(p) for p in phases), "s" if len(phases) > 1 else "")


def hair_note(hero, built):
    """The hair NOTE of a hero as built (2.2): mass, rot, body and lod of all its hair cubes (section 0's numbers for
    the made set) and bangs on the front render of its phase 1 look (when `built` has its texture: a build.Built;
    "n/a" for a bare model)."""
    import hairmass
    model = _model_of(built)
    m = hairmass.measure(model)
    image = _image_of(built)
    if image is not None:
        bangs = "%.2f" % hairmass.bangs(model, image, hairmass.look_hidden(hero, model, 1))
    else:
        bangs = "n/a (no texture)"
    return ("hair mass %.2f, rot %.2f, body %.2f, lod %.2f, bangs %s (%s)" % (
        m.mass, m.rot, m.body, m.lod, bangs, "art pass C, 2.2: bangs has no threshold yet" if BANGS_MIN is None
        else "art pass C, 2.2"))


def c_missing(hero, built, notes=None):
    """C's hair thresholds on a new hero as built (MASS_MIN, BODY_MIN, LOD_MIN; BANGS_MIN once the lead sets it),
    checked per look: [what is missing], one entry per distinct shortfall, labelled with its looks when the hero
    has more than one and they differ. A look that shows a helmet is waived (section 4) and adds one NOTE to
    `notes`. Bangs (when BANGS_MIN is set) is measured on the phase 1 look, with the texture of a build.Built."""
    import hairmass
    model = _model_of(built)
    looks = hair_looks(hero, model)
    short, waived = {}, {}
    for phase, m, helmets in looks:
        if helmets:
            waived.setdefault(tuple(helmets), []).append(phase)
            continue
        miss = []
        if m.mass < MASS_MIN:
            miss.append("hair mass %.2f < %g (study measure)" % (m.mass, MASS_MIN))
        if m.body < BODY_MIN:
            miss.append("body %.2f < %g" % (m.body, BODY_MIN))
        if m.lod < LOD_MIN:
            miss.append("lod %.2f < %g" % (m.lod, LOD_MIN))
        image = _image_of(built)
        if BANGS_MIN is not None and phase == 1 and image is not None:
            b = hairmass.bangs(model, image, hairmass.look_hidden(hero, model, 1))
            if b < BANGS_MIN:
                miss.append("bangs %.2f < %g" % (b, BANGS_MIN))
        if miss:
            short.setdefault("; ".join(miss), []).append(phase)
    out = []
    for text, phases in short.items():
        label = "" if len(phases) == len(looks) else " (%s)" % _phases(phases)
        out.append("C%s: %s" % (label, text))
    if notes is not None:
        for helmets, phases in waived.items():
            where = "wears" if len(phases) == len(looks) else "%s: wears" % _phases(phases)
            notes.append("C: %s a helmet (%s): the hair thresholds are waived (%s)" % (where, ", ".join(helmets),
                                                                                       WAIVER_RULE))
    return out


def missing(hero_id, hero, built=None, notes=None):
    """[(option, what is missing)] for a hero outside GRANDFATHERED: the source-only rules first (the block, A's
    tones, E's torso), then those that need the hero as built (C, D and the budgets). Empty when it uses the pass.
    `built` is a build.Built or the assembled rig.Model; without it the build rules fail closed. C's helmet waiver
    NOTEs go to `notes` when it is a list."""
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
    out += [("C", m) for m in c_missing(hero, built, notes)]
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


def _measurable(built):
    """True when `built` is a build.Built or an assembled model (it has cubes), not None or a stand-in."""
    return hasattr(_model_of(built), "cubes")


def problems(hero_id, hero, built=None):
    """(errors, notes) of the art-pass rule (artpass-ae.md 4) for one hero source. A made id (GRANDFATHERED) is checked
    from its source and never built or parsed here: with art.artpass it is an error, without it one NOTE, which
    carries its hair numbers when the caller passes its build (`hair_note`). Any other id gets one error listing what
    it is missing (`missing`), and with its build the hair NOTE and any helmet waiver NOTE. `herogen check` prints
    these after the file rules; they never go into assets.check_committed (HeroAssetsTest compares its messages with
    the Java checker's)."""
    art = hero.get("art") or {}
    if hero_id in GRANDFATHERED:
        if "artpass" in art:
            return (["%s is a made hero (%s); it keeps its art: remove art.artpass" % (hero_id, MADE_RULE)], [])
        numbers = hair_note(hero, built) if _measurable(built) else "hair numbers with its build (herogen check)"
        return ([], ["art pass: a made hero, keeps its art (%s); %s" % (MADE_RULE, numbers)])
    notes = []
    gaps = missing(hero_id, hero, built, notes)
    if _measurable(built):
        notes.insert(0, "art pass: " + hair_note(hero, built))
        notes += e_notes(hero, built)
    if not gaps:
        return ([], notes)
    return (["%s: new heroes use the art pass (%s): %s" % (hero_id, OWNER_RULE, "; ".join(t for _, t in gaps))],
            notes)


def e_notes(hero, built):
    """E's NOTEs (2.4) for a hero whose art.artpass has `torso`, from its build (a build.Built or the assembled
    model): on chibi "torso: chibi keeps the box; E is for teen and adult" (the pieces are not built there); when a
    worn part hides the narrowed chest (`torso.covering_parts`: the part that occupies `torso` with a cube enclosing
    `chest_lo`), "torso: covered by <part>; E does not show". [] without E, or with an invalid block (the rule's error
    says so)."""
    from util import HerogenError
    try:
        spec = parse(hero.get("art") or {})
    except HerogenError:
        return []
    model = _model_of(built)
    if spec is None or spec.torso is None or not hasattr(model, "cubes"):
        return []
    import torso
    if not torso.applies(model):
        return [torso.CHIBI_NOTE]
    return ["torso: covered by %s; E does not show" % pid for pid in torso.covering_parts(model)]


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


# ------------------------------------------------------------------ A: one flat tone per cube (2.1)

# The materials A paints with one flat tone per cube (question 10); skin, metal, glow, scale, wood, lacquer, bone and
# the face planes are painted as before. Only cubes of parts count, never the base's own boxes (`part == "base"`) or
# E's torso pieces that replace two of them (`is_body`, step 4: the torso is painted as the bust and arms are).
A_MATERIALS = ("hair", "fur", "cloth", "leather")
# With `root_light: false` these lose the in-face root light and lower band and get `mass_step` instead.
A_MASS_MATERIALS = ("hair", "fur")
# mass_step: the shares of the painter's ROOT_LIT (the top 30% of a strand lit) and of the hair band (the lowest 40%
# dark), moved from the texels of one face to the cubes of one part.
MASS_TOP, MASS_LOW = 0.3, 0.4
COPLANAR_EPS = 1e-6
# `steps: 7` drops the outer midpoints of ramp9 (indices 1 and 7): a half-step there goes to its neighbour toward the
# middle, so jitter never pushes a tone into the darkest or lightest step the outline and the top light use.
SEVEN = {1: 2, 7: 6}


def tones_of(model):
    """The hero's A settings (artpass.Tones), or None when A is off (no block, or no `tones`)."""
    spec = getattr(model, "artpass", None)
    return spec.tones if spec is not None else None


def in_scope(cube):
    """True for a cube A paints flat: a cube of a part (not the base body: its own boxes and E's torso pieces,
    `is_body`) of hair, fur, cloth or leather."""
    return not is_body(cube) and cube.material in A_MATERIALS


def jitter(hero_id, part_id, cube_name, j):
    """A cube's seeded jitter, an int in -j..+j half-steps, from the sha256 of `hero \\0 part \\0 name`: never from the
    cube's order or its place in a list, so adding or moving a cube never re-tones another."""
    if j <= 0:
        return 0
    digest = hashlib.sha256(("%s\0%s\0%s" % (hero_id, part_id, cube_name)).encode("utf-8")).digest()
    return int.from_bytes(digest[:8], "little") % (2 * j + 1) - j


def tone_index(t2, steps=9):
    """The ramp9 index of a tone on the doubled scale (t2 in -4..4 half-steps; clamped): t2 + 4, with `steps: 7`
    using only the indices 0, 2, 3, 4, 5, 6 and 8."""
    i = max(-4, min(4, int(t2))) + 4
    return SEVEN.get(i, i) if steps == 7 else i


def _corners(cube):
    """The eight corners of a cube (inflate included) after its own rotation, in model coordinates."""
    (x, y, z), (sx, sy, sz), f = cube.origin, cube.size, cube.inflate
    pts = [(x - f + a, y - f + b, z - f + d) for a in (0, sx + 2 * f) for b in (0, sy + 2 * f) for d in (0, sz + 2 * f)]
    if cube.rotation is not None:
        from rot import rotate_points
        pts = rotate_points(pts, cube.rotation, cube.pivot)
    return pts


def mass_steps(model):
    """{cube name: -1, 0 or +1} for the hair and fur cubes A paints (`in_scope`): +1 half-step when the cube's top
    lies in the top 30% (MASS_TOP) of its part's height range, -1 when its bottom lies in the lowest 40% (MASS_LOW),
    both for a cube that spans the range. The range is that of the part's own hair and fur cubes, each taken with its
    own rotation, so the hair still reads lit at the root and dark at the tips with every face flat."""
    ext, by_part = {}, {}
    for c in model.cubes:
        if in_scope(c) and c.material in A_MASS_MATERIALS:
            ys = [p[1] for p in _corners(c)]
            ext[c.name] = (min(ys), max(ys))
            lo, hi = by_part.get(c.part, (min(ys), max(ys)))
            by_part[c.part] = (min(lo, min(ys)), max(hi, max(ys)))
    out = {}
    for c in model.cubes:
        if c.name not in ext:
            continue
        lo, hi = by_part[c.part]
        span = hi - lo
        bottom, top = ext[c.name]
        step = 0
        if span > COPLANAR_EPS:
            if top >= hi - MASS_TOP * span - 1e-9:
                step += 1
            if bottom <= lo + MASS_LOW * span + 1e-9:
                step -= 1
        out[c.name] = step
    return out


# face -> (axis of its normal, which end of the box it lies on: 0 the low end, 1 the high end); rig.py's NORMALS:
# north faces -z, south +z, east -x, west +x, up +y, down -y
_FACE_PLANE = {"north": (2, 0), "south": (2, 1), "east": (0, 0), "west": (0, 1), "down": (1, 0), "up": (1, 1)}


def _face_quads(cube):
    """[(unit normal, four corners)] of the cube's faces (inflate included) after its own rotation, in model
    coordinates (the rest pose: the rig's bones carry no rotation of their own)."""
    from rot import file_matrix, rotate_points
    x0, y0, z0, x1, y1, z1 = cube.box
    f = cube.inflate
    lo, hi = (x0 - f, y0 - f, z0 - f), (x1 + f, y1 + f, z1 + f)
    m = file_matrix(cube.rotation)
    out = []
    for face in cube.faces:
        axis, end = _FACE_PLANE[face]
        u, v = [a for a in (0, 1, 2) if a != axis]
        pts = []
        for a, b in ((0, 0), (1, 0), (1, 1), (0, 1)):
            p = [0.0, 0.0, 0.0]
            p[axis] = (hi if end else lo)[axis]
            p[u] = (hi if a else lo)[u]
            p[v] = (hi if b else lo)[v]
            pts.append(tuple(p))
        normal = [0.0, 0.0, 0.0]
        normal[axis] = 1.0 if end else -1.0
        if cube.rotation is not None:
            pts = rotate_points(pts, cube.rotation, cube.pivot)
            normal = list(m @ normal)
        out.append((tuple(float(c) for c in normal), [tuple(float(c) for c in p) for p in pts]))
    return out


def _overlap(p, q):
    """True when two convex polygons (2D point lists) share an area wider than COPLANAR_EPS (separating axes)."""
    for poly in (p, q):
        for i in range(len(poly)):
            (ax, ay), (bx, by) = poly[i], poly[(i + 1) % len(poly)]
            nx, ny = by - ay, ax - bx
            ln = (nx * nx + ny * ny) ** 0.5
            if ln < 1e-12:
                continue
            nx, ny = nx / ln, ny / ln
            pa = [x * nx + y * ny for x, y in p]
            qa = [x * nx + y * ny for x, y in q]
            if min(max(pa), max(qa)) - max(min(pa), min(qa)) <= COPLANAR_EPS:
                return False
    return True


def coplanar_groups(model):
    """[[cube names]] (each group sorted, groups sorted) of cubes joined by coplanar faces: two faces that face the
    same way, lie in one plane (within 1e-6) and overlap in area in the rest pose, each taken with its cube's own
    rotation, on any bones (a bone and its `fine_` or `p2_` child, and also two bones that only stand still together,
    such as `hair_top` and `hair_back`; a mirrored cube rotated onto its twin, such as the parting locks of
    hair/braid_crown). They z-fight in game unless they show one colour, so a group takes one tone offset
    (`cube_offsets`). Faces that only meet in a pose are left to the tie check (`herogen check`, `lint --artpass`)."""
    faces = []
    for c in model.cubes:
        for normal, pts in _face_quads(c):
            key = tuple(int(round(x * 1e4)) + 0 for x in normal)
            d = sum(a * b for a, b in zip(normal, pts[0]))
            faces.append((key, d, normal, pts, c.name))
    faces.sort(key=lambda r: (r[0], r[1], r[4]))
    parent = {}

    def find(n):
        while parent.get(n, n) != n:
            parent[n] = parent.get(parent[n], parent[n])
            n = parent[n]
        return n

    def plane2d(normal, pts):
        # two in-plane axes: the world axis least along the normal, crossed with it, and the normal crossed with that
        k = min(range(3), key=lambda i: abs(normal[i]))
        ax = [0.0, 0.0, 0.0]
        ax[k] = 1.0
        n = normal
        e1 = (n[1] * ax[2] - n[2] * ax[1], n[2] * ax[0] - n[0] * ax[2], n[0] * ax[1] - n[1] * ax[0])
        ln = sum(x * x for x in e1) ** 0.5
        e1 = tuple(x / ln for x in e1)
        e2 = (n[1] * e1[2] - n[2] * e1[1], n[2] * e1[0] - n[0] * e1[2], n[0] * e1[1] - n[1] * e1[0])
        return e1, e2

    for i, (key, d, normal, pts, name) in enumerate(faces):
        e1 = e2 = None
        for key2, d2, _, pts2, other in faces[i + 1:]:
            if key2 != key or d2 - d > COPLANAR_EPS:
                break
            if other == name or find(name) == find(other):
                continue
            if e1 is None:
                e1, e2 = plane2d(normal, pts)
            p = [(sum(a * b for a, b in zip(e1, x)), sum(a * b for a, b in zip(e2, x))) for x in pts]
            q = [(sum(a * b for a, b in zip(e1, x)), sum(a * b for a, b in zip(e2, x))) for x in pts2]
            if _overlap(p, q):
                ra, rb = find(name), find(other)
                parent[max(ra, rb)] = min(ra, rb)
    groups = {}
    for n in set(parent) | set(parent.values()):          # the joined cubes, roots included
        groups.setdefault(find(n), set()).add(n)
    return sorted(sorted(g) for g in groups.values() if len(g) > 1)


def cube_offsets(model, tones=None):
    """{cube name: tone offset in half-steps} for every cube A paints (`in_scope`): its jitter (0 for a part in
    `tones.no_jitter`) plus, with `root_light: false`, its hair or fur `mass_step`. The cubes of a coplanar group
    (`coplanar_groups`) all take the offset of its representative, the member with the smallest (part, name), so the
    choice never depends on order; a group with a member A does not paint (a base box, a metal or lacquer cube) takes
    0, the tone that member keeps (a cloth sleeve flush with the base's cloth torso shows one colour, as before).
    Empty when A is off. `tones` defaults to the model's own (`tones_of`)."""
    tones = tones if tones is not None else tones_of(model)
    if tones is None:
        return {}
    masses = {} if tones.root_light else mass_steps(model)
    out = {}
    for c in model.cubes:
        if in_scope(c):
            j = 0 if c.part in tones.no_jitter else jitter(model.hero_id, c.part, c.name, tones.jitter)
            out[c.name] = j + masses.get(c.name, 0)
    by_name = {c.name: c for c in model.cubes}
    for group in coplanar_groups(model):
        members = [n for n in group if n in out]
        if not members:
            continue
        rep = min(group, key=lambda n: (by_name[n].part, n))
        value = out[rep] if len(members) == len(group) else 0
        for n in members:
            out[n] = value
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
