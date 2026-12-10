"""Art pass A-E test heroes (docs/heroes-v2/notes/artpass-ae.md 6, step 0b): deep copies of the style fixtures under
new ids, one per base (chibi, teen and adult, female and male), held in memory only. Never files: a test hero must
not become a source that `build.hero_ids()`, the golden or the rule's `test_every_source` would see.

Later steps add their own makers here (step 1's A heroes, step 2's hair, step 3's kit, step 4's torso).

Step 1 (A, 2.1): `a_block`, `a_hero`, `golden_hero` and `sheet_hero` (the three heroes of a_before_after.png, made by
render/artpass_sheets.py). Every A hero writes `root_light` out, both values, so the default that step 1r settles
(question 18) never re-records a golden.

Step 2 (C, 2.2): `hair_entry`, `c_block`, `c_hero` (a hair part with C's hair_mass parts over it), `helmet_hero` (the
helmet waiver of section 4, negative test 11) and `inline_helmet`.

Step 3 (D, 2.3): `D_PARTS` and `D_TAGS` (the kit of eight trims/ and props/ parts and their `occupies` tags),
`d_entry`, `d_hero` (the test hero wearing D parts; with all eight, test 9's hero), `inline_fringe` (an in-memory
trims part with `fringes` groups, for the generator's tests) and `d_neg2_heroes` (negative test 2 of section 4).

Step 4 (E, 2.4): `E_BASES`, `e_block`, `e_hero` (the test hero with `torso`, bare or in the parts given) and
`WRAP_TOP` (test 4's outfit); `d_neg2_heroes` now builds the hero as written (E is built).
"""
import copy
import dataclasses

from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build

# the style fixture each test hero is copied from, by base
STYLE_BY_BASE = {"chibi_f": "style_tansy", "chibi_m": "style_tobin", "teen_f": "style_wren", "teen_m": "style_rowan",
                 "adult_f": "style_maren", "adult_m": "style_garrick"}
BASES = tuple(STYLE_BY_BASE)


def make_hero(base="adult_m", hero_id=None, block=None, form=None, parts=None):
    """A test hero: the style fixture on `base` copied under a new id (default `artpass_test_<base>`), with an
    art.artpass `block` when given, its art.form set to `form` (the same hero on another form) and its art.parts
    replaced by `parts` when given."""
    hero = copy.deepcopy(build.load_hero(STYLE_BY_BASE[base]))
    hero["id"] = hero_id or "artpass_test_" + base
    hero["name"] = "Art pass test %s" % base
    hero["_comment"] = "An in-memory art pass test hero (tools/herogen/tests/artpass_fixtures.py); never a file."
    art = hero["art"]
    if block is not None:
        art["artpass"] = copy.deepcopy(block)
    if form is not None:
        art["form"] = form
    if parts is not None:
        art["parts"] = copy.deepcopy(parts)
    return hero


def newcomer():
    """`style_garrick` copied in memory as `style_newcomer` (section 4, negative tests 1 and 9): a new id without
    the pass."""
    return make_hero("adult_m", "style_newcomer")


def add_cubes(model, part, n, bone="chest", fine=False):
    """Append `n` synthetic copies of the model's first base cube with part id `part` (on `fine_<bone>` when `fine`)
    and record the part as worn: for counting the rule's budgets on a model whose parts do not exist yet."""
    target = model.nested_bone("fine_", bone, "test").name if fine else model.use_bone(bone).name
    proto = next(c for c in model.cubes if c.part == "base")
    for i in range(n):
        model.cubes.append(dataclasses.replace(proto, name="%s_%s_%d" % (part.replace("/", "_"), bone, i),
                                               bone=target, part=part, order=len(model.cubes)))
    if part not in model.parts_used and part != artpass.TORSO_PART:
        model.parts_used.append(part)
    return model


# ------------------------------------------------------------------ step 1: A (flat tones, 2.1)

# the golden of 2.1 (tests/golden/artpass_tones.json): hair/bob and outfit_top/wrap_top on adult_f and on chibi_m
GOLDEN_PARTS = [{"part": "hair/bob", "color": "hair", "trim": "trim"},
                {"part": "outfit_top/wrap_top", "color": "primary", "alt": "secondary", "trim": "trim"}]
GOLDEN_BASES = ("adult_f", "chibi_m")


def a_block(root_light, **tones):
    """An art.artpass block with A on: `tones` with `root_light` always written out (and any other key given)."""
    t = dict(tones)
    t["root_light"] = bool(root_light)
    return {"version": 1, "tones": t}


def a_hero(base="adult_f", root_light=False, hero_id=None, parts=None, **tones):
    """The test hero on `base` with A on (`a_block`)."""
    return make_hero(base, hero_id, block=a_block(root_light, **tones), parts=parts)


def golden_hero(base, root_light):
    """The golden's hero: hair/bob and outfit_top/wrap_top on `base`, A on with `root_light` written out."""
    return a_hero(base, root_light, hero_id="artpass_a_golden_" + base, parts=GOLDEN_PARTS)


def sheet_hero(index, root_light):
    """Hero `index` (0 chibi, 1 teen, 2 adult) of docs/heroes-v2/previews/artpass/a_before_after.png; A off when
    `root_light` is None."""
    from render import artpass_sheets
    return artpass_sheets.sheet_hero(index, root_light)


# ------------------------------------------------------------------ step 2: C (fuller hair, 2.2)

HAIR_MASS = ("hair_mass/side_swell", "hair_mass/back_swell", "hair_mass/heavy_bangs")
HAIR_SLOTS = {"color": "hair", "trim": "trim", "alt": "secondary", "detail": "accent"}


def hair_entry(pid, **extra):
    """An art.parts entry of a hair or hair_mass part in the hair colours (the lint mannequin's slots)."""
    return dict(HAIR_SLOTS, part=pid, **extra)


def c_block(volume=1.0, bangs="heavy", **subs):
    """An art.artpass block with C on (`hair`) and any other sub-block given (tones={}, torso={})."""
    b = {"version": 1, "hair": {"volume": volume, "bangs": bangs}}
    b.update(subs)
    return b


def c_hero(base="adult_m", hero_id=None, hair="hair/short_crop", mass=HAIR_MASS, block=None, extra=()):
    """The test hero on `base` wearing the hair part `hair` (in place of its own), the hair_mass parts `mass` over it
    and the parts `extra` (entries) after them, with the art.artpass `block` (default: C at volume 1, heavy bangs)."""
    others = [p for p in make_hero(base)["art"]["parts"]
              if not (isinstance(p["part"], str) and p["part"].split("/")[0] in ("hair", "hair_mass"))]
    parts = [hair_entry(hair)] + others + [hair_entry(m) for m in mass] + [copy.deepcopy(e) for e in extra]
    return make_hero(base, hero_id or "artpass_c_" + base, block=c_block() if block is None else block, parts=parts)


def helmet_hero(helmet="headwear/visored_helm", phase=None, base="adult_f", block=None):
    """Negative test 11's hero: the test hero with `hair.volume` 0 and no hair_mass part, wearing `helmet` (a part
    id, an inline part, or None for no helmet) from `phase` (None: in every look)."""
    extra = []
    if helmet is not None:
        entry = {"part": copy.deepcopy(helmet), "color": "primary", "trim": "trim", "alt": "secondary",
                 "detail": "accent"}
        if phase is not None:
            entry["phase"] = phase
        extra.append(entry)
    hero = c_hero(base, "artpass_helmet_" + base, hair="hair/short_crop", mass=(),
                  block=c_block(0.0, "normal", tones={}) if block is None else block, extra=extra)
    if phase is not None:
        hero["art"]["phases"] = [{"phase": phase, "show": ["p%d_hat" % phase]}]
    return hero


def inline_helmet(helmet=True):
    """An in-memory headwear part, a plain metal shell over the cap: with "helmet": true when `helmet` (no key
    otherwise)."""
    part = {"id": "inline/test_helm", "category": "headwear", "occupies": ["head_top"], "offset": [0, "head_y", 0],
            "slots": {"main": "metal"},
            "cubes": [{"name": "shell", "bone": "head", "origin": [-5.6, 5.0, -5.6], "size": [11.2, 5.9, 11.2],
                       "slot": "main", "material": "metal"}]}
    if helmet:
        part["helmet"] = True
    return part


# ------------------------------------------------------------------ step 3: D (fringes and props, 2.3)

D_TAGS = {"trims/hem_fringe": "trim_hem", "trims/cuff_fringe": "trim_cuff", "trims/collar_fringe": "trim_collar",
          "trims/boot_fringe": "trim_boot", "props/knot_cord": "prop_cord", "props/pouch": "prop_pouch",
          "props/bead_string": "prop_beads", "props/lacing": "prop_lacing"}
D_PARTS = tuple(D_TAGS)
D_SLOTS = {"color": "primary", "trim": "trim", "alt": "secondary", "detail": "accent"}


def d_entry(pid, params=None, **extra):
    """An art.parts entry of a trims/ or props/ part (an id or an in-memory part) in the lint colours."""
    e = dict(D_SLOTS, part=copy.deepcopy(pid), **extra)
    if params:
        e["params"] = dict(params)
    return e


def d_hero(base="adult_m", parts=D_PARTS, hero_id=None, block=None):
    """The test hero on `base` wearing the D parts `parts` (ids or entries) after its own; with every part of the kit
    (the default) it is test 9's hero. Its cube count is over D's budget: it is for bones and builds, not the rule."""
    hero = make_hero(base, hero_id or "artpass_d_" + base, block=block)
    hero["art"]["parts"] += [d_entry(p) if isinstance(p, str) else copy.deepcopy(p) for p in parts]
    return hero


def inline_fringe(*groups, pid="inline/test_fringe"):
    """An in-memory trims part with the `fringes` groups given (each a dict; "name" and "bone" required)."""
    return {"id": pid, "category": "trims", "slots": {"main": "secondary"}, "occupies": ["trim_test"],
            "fringes": [copy.deepcopy(g) for g in groups]}


def d_neg2_heroes(base="adult_f"):
    """Negative test 2 of section 4 (a test hero with every option except `tones`): (source, buildable). The source
    turns on C (the hair block with the three hair_mass parts at volume 1, heavy bangs: C met on every base), D
    (trims/hem_fringe, front only, and props/pouch: 13 or more cubes, 1 LOD) and E (`torso`). Until step 4 built E,
    `buildable` was the same hero without `torso`; since step 4 it is the source itself (E builds), so the rule
    measures C, D, E and the budgets on the hero as written."""
    extra = [d_entry("trims/hem_fringe", {"edge": 0}), d_entry("props/pouch")]
    source = c_hero(base, "artpass_neg2_" + base, block=c_block(1.0, "heavy", torso={}), extra=extra)
    return source, copy.deepcopy(source)


# ------------------------------------------------------------------ step 4: E (a tapered torso, 2.4)

# the bases E changes (chibi keeps the box)
E_BASES = ("teen_f", "teen_m", "adult_f", "adult_m")
# test 4's outfit: the wrap top in the outfit colours the base layer does not use (main primary, trim trim; the bare
# torso's base_top is the style fixtures' secondary)
WRAP_TOP = {"part": "outfit_top/wrap_top", "color": "primary", "trim": "trim", "alt": "accent", "detail": "accent"}


def e_block(pieces=3, tones=None, **torso):
    """An art.artpass block with E on (`torso` with `pieces` and any other knob given) and A's `tones` when given."""
    b = {"version": 1, "torso": dict(torso, pieces=pieces)}
    if tones is not None:
        b["tones"] = dict(tones)
    return b


def e_hero(base="adult_f", pieces=3, parts=None, hero_id=None, tones=None, build_name="standard", **torso):
    """The test hero on `base` with E on (`e_block`), in the build `build_name` (standard by default: style_wren is
    slim and style_tobin large): bare (short hair only) unless `parts` (entries) is given."""
    parts = [{"part": "hair/short_crop", "color": "hair"}] if parts is None else parts
    hero = make_hero(base, hero_id or "artpass_e_%s_%d" % (base, pieces), block=e_block(pieces, tones, **torso),
                     parts=parts)
    hero["art"]["build"] = build_name
    return hero
