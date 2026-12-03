"""Art pass A-E test heroes (docs/heroes-v2/notes/artpass-ae.md 6, step 0b): deep copies of the style fixtures under
new ids, one per base (chibi, teen and adult, female and male), held in memory only. Never files: a test hero must
not become a source that `build.hero_ids()`, the golden or the rule's `test_every_source` would see.

Later steps add their own makers here (step 1's A heroes, step 2's hair, step 3's kit, step 4's torso).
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
