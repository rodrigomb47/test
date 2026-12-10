"""Art pass A-E, step 0b (docs/heroes-v2/notes/artpass-ae.md 1.1, 1.6, 4 and 5.3): the art.artpass block, the
new-hero rule, the write guards and the off twin.

Negative tests 1-11 of section 4 (3, 5 and 11, C's thresholds and the helmet waiver, from step 2; 2 from step 3, once
D's trims/ and props/ parts exist), `test_every_source` (the rule on every source, so it holds where nobody runs the
CLI) and the block's parse errors.
The heroes here are in-memory copies of the style fixtures (artpass_fixtures.py), assembled (0.2 s each), never
files. The write guards run with `build.write_files` and `icons.write` patched to raise, so nothing is written even
when a guard regresses.
"""
import contextlib
import copy
import io
import os
import tempfile
import unittest
from unittest import mock

import artpass_fixtures as fx
from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import cli
import icons
import madeset
from util import ROOT, HerogenError

LOCK = "the art pass round is open"
NEW_HERO = "new heroes use the art pass"
MADE_HERO = "is a made hero"


def letters(gaps):
    return {opt for opt, _ in gaps}


def env(value=None):
    """os.environ without HEROGEN_WRITE_SRC, or with it set to `value` (the Java round may export it)."""
    e = {k: v for k, v in os.environ.items() if k != artpass.WRITE_SRC_ENV}
    if value is not None:
        e[artpass.WRITE_SRC_ENV] = value
    return mock.patch.dict(os.environ, e, clear=True)


def run_cli(argv):
    out = io.StringIO()
    with contextlib.redirect_stdout(out), contextlib.redirect_stderr(out):
        code = cli.main(argv)
    return code, out.getvalue()


def every_source():
    """{id: source} of every hero source: herosrc/heroes, the style fixtures and the art pass demo fixtures."""
    return {hid: build.load_hero(hid) for hid in build.hero_ids() + build.style_ids() + build.artpass_ids()}


def source_failures(sources):
    """test_every_source's rule over {id: source}: every grandfathered id without art.artpass, every other id with no
    error (built in memory: the rule needs the model for C, D and the budgets). [failures]"""
    out = []
    for hid, hero in sorted(sources.items()):
        if hid in artpass.GRANDFATHERED:
            if "artpass" in (hero.get("art") or {}):
                out.append("%s: a made hero with art.artpass" % hid)
            errors, _ = artpass.problems(hid, hero)
        else:
            try:
                errors, _ = artpass.problems(hid, hero, build.assemble(hero))
            except HerogenError as e:
                errors = ["%s: does not build: %s" % (hid, e)]
        out += errors
    return out


def block(**subs):
    b = {"version": 1}
    b.update(subs)
    return b


class PinTest(unittest.TestCase):
    """Section 4's pin: the grandfathered ids are the 18 made ids, each with a source (the sha256 literal and the
    golden's ids are test 5 of tests/test_artpass_frozen.py)."""

    def test_grandfathered_is_the_pin(self):
        self.assertEqual(frozenset(madeset.MADE_IDS), artpass.GRANDFATHERED)
        self.assertEqual([], artpass.check_grandfathered())

    def test_every_made_id_has_a_source(self):
        # not compared with hero_ids(): a new hero must not join the list by existing
        for hid in sorted(artpass.GRANDFATHERED):
            path = build.hero_path(hid)
            self.assertTrue(os.path.exists(path), hid)
            self.assertIn(os.path.relpath(os.path.dirname(path), ROOT).replace(os.sep, "/"),
                          ("herosrc/heroes", "herosrc/style"), hid)

    def test_6_a_grown_or_shrunk_list_is_caught(self):
        self.assertTrue(artpass.check_grandfathered(artpass.GRANDFATHERED | {"style_newcomer"}))
        self.assertTrue(artpass.check_grandfathered(artpass.GRANDFATHERED - {"natsuho_komezaki"}))
        swapped = (artpass.GRANDFATHERED - {"natsuho_komezaki"}) | {"style_newcomer"}
        self.assertTrue(artpass.check_grandfathered(swapped))


class ParseTest(unittest.TestCase):
    """1.1: every key and range of the block; an unknown key, a value out of range or a no_jitter id the hero does not
    wear is an error, so a typo never turns an option off."""

    def art(self, b):
        return dict(fx.make_hero("adult_m")["art"], artpass=b)

    def test_no_block_is_none(self):
        self.assertIsNone(artpass.parse(fx.make_hero("adult_m")["art"]))

    def test_version_only_turns_nothing_on(self):
        spec = artpass.parse(self.art(block()))
        self.assertEqual(artpass.Spec(version=1), spec)
        self.assertIsNone(spec.tones)
        self.assertIsNone(spec.hair)
        self.assertIsNone(spec.torso)

    def test_defaults_of_present_sub_blocks(self):
        spec = artpass.parse(self.art(block(tones={}, hair={}, torso={})))
        # root_light true: step 1r's outcome (b), 2026-12-10 (artpass-ae.md question 18)
        self.assertEqual(artpass.Tones(steps=9, jitter=1, outline=True, root_light=True, no_jitter=()), spec.tones)
        self.assertEqual(artpass.Tones(), spec.tones)          # the dataclass and the parse table agree
        self.assertEqual(artpass.Hair(volume=1.0, bangs="heavy"), spec.hair)
        self.assertEqual(artpass.Torso(pieces=3, taper=0.5, depth_taper=0.25), spec.torso)

    def test_values_in_range(self):
        spec = artpass.parse(self.art(block(
            tones={"steps": 7, "jitter": 2, "outline": False, "root_light": True,
                   "no_jitter": ["hair/low_ponytail", "weapons/sword_plain"], "_comment": "a note"},
            hair={"volume": 1.5, "bangs": "normal"}, torso={"pieces": 4, "taper": 1, "depth_taper": 0})))
        self.assertEqual(artpass.Tones(7, 2, False, True, ("hair/low_ponytail", "weapons/sword_plain")), spec.tones)
        self.assertEqual(artpass.Hair(1.5, "normal"), spec.hair)
        self.assertEqual(artpass.Torso(4, 1.0, 0.0), spec.torso)
        for lo in (block(hair={"volume": 0}), block(torso={"taper": 0.25, "depth_taper": 0.5}),
                   block(tones={"jitter": 0})):
            artpass.parse(self.art(lo))

    def test_errors(self):
        cases = [
            ("art.artpass must be an object", ["version"]),
            ("version is required", {}),
            ("only 1 is known", {"version": 2}),
            ("only 1 is known", {"version": True}),
            ("only 1 is known", {"version": 1.0}),
            ("unknown key colour", block(colour=1)),
            ("must be an object", block(tones=None)),
            ("unknown key step", block(tones={"step": 9})),
            ("tones.steps is 8, out of range", block(tones={"steps": 8})),
            ("tones.steps must be a whole number", block(tones={"steps": 9.0})),
            ("tones.jitter is 3, out of range", block(tones={"jitter": 3})),
            ("tones.jitter is -1, out of range", block(tones={"jitter": -1})),
            ("tones.outline must be true or false", block(tones={"outline": 1})),
            ("tones.root_light must be true or false", block(tones={"root_light": "no"})),
            ("tones.no_jitter must be a list", block(tones={"no_jitter": "hair/low_ponytail"})),
            ("hair/bob not worn", block(tones={"no_jitter": ["hair/bob"]})),
            ("hair.volume is 1.6, out of range", block(hair={"volume": 1.6})),
            ("hair.volume is -0.1, out of range", block(hair={"volume": -0.1})),
            ("hair.volume must be a number", block(hair={"volume": True})),
            ('hair.bangs must be "normal" or "heavy"', block(hair={"bangs": "light"})),
            ("torso.pieces is 5, out of range", block(torso={"pieces": 5})),
            ("torso.taper is 0.2, out of range", block(torso={"taper": 0.2})),
            ("torso.taper is 1.1, out of range", block(torso={"taper": 1.1})),
            ("torso.depth_taper is 0.6, out of range", block(torso={"depth_taper": 0.6})),
        ]
        for fragment, b in cases:
            with self.subTest(block=b):
                with self.assertRaises(HerogenError) as cm:
                    artpass.parse(self.art(b))
                self.assertIn(fragment, str(cm.exception))

    def test_worn_part_ids(self):
        art = fx.make_hero("adult_m")["art"]
        worn = artpass.worn_part_ids(art)
        self.assertIn("hair/low_ponytail", worn)
        self.assertIn("weapons/sword_plain", worn)
        hinae = build.load_hero("hinae_shirasuzu")["art"]
        self.assertIn("weapons/talisman_fan", artpass.worn_part_ids(hinae))     # the off-hand prop

    def test_unbuilt_options_are_refused(self):
        """A build turns an option on only once its step is built (artpass.NOT_BUILT, which each step shrinks):
        nothing half-built. The block turns on A, C and E; worn hair_mass parts C; worn trims and props parts D."""
        turn_on = {"A": [("block", block(tones={}))], "C": [("block", block(hair={})), ("part", "hair_mass/x")],
                   "D": [("part", "trims/x"), ("part", "props/x")], "E": [("block", block(torso={}))]}
        self.assertTrue(set(artpass.NOT_BUILT) <= set(turn_on))
        self.assertNotIn("C", artpass.NOT_BUILT)         # built in step 2: the block and a hair_mass part build
        self.assertIsNotNone(build.assemble(fx.make_hero("adult_m", block=block(hair={}))).artpass.hair)
        self.assertIn("hair_mass/side_swell",
                      build.assemble(fx.c_hero("adult_m", mass=("hair_mass/side_swell",))).parts_used)
        self.assertNotIn("D", artpass.NOT_BUILT)         # built in step 3: a worn trims or props part builds
        used = build.assemble(fx.d_hero("adult_m", parts=("trims/hem_fringe", "props/pouch"))).parts_used
        self.assertTrue({"trims/hem_fringe", "props/pouch"} <= set(used))
        self.assertNotIn("E", artpass.NOT_BUILT)         # built in step 4: the block's torso builds the pieces
        model = build.assemble(fx.make_hero("adult_m", block=block(torso={})))
        self.assertEqual(artpass.Torso(), model.artpass.torso)
        self.assertEqual(3, sum(1 for c in model.cubes if c.part == artpass.TORSO_PART))
        self.assertEqual({}, artpass.NOT_BUILT)          # every option of the pass is built
        # since step 4 the list is empty, so the refusal is tested on a patched list: every option put back on it
        # (at a step number no step has) is refused by each way of turning it on
        with mock.patch.dict(artpass.NOT_BUILT, {opt: 99 for opt in turn_on}):
            for opt, step in sorted(artpass.NOT_BUILT.items()):
                for how, what in turn_on[opt]:
                    with self.subTest(option=opt, by=what):
                        hero = fx.make_hero("adult_m", block=what if how == "block" else None)
                        if how == "part":
                            hero["art"]["parts"].append({"part": what})
                        with self.assertRaises(HerogenError) as cm:
                            build.assemble(hero)
                        self.assertIn("art pass option %s is not built yet (step %d)" % (opt, step),
                                      str(cm.exception))
                        self.assertIn("artpass_test_adult_m", str(cm.exception))
        self.assertEqual({}, artpass.NOT_BUILT)

    def test_preview_tools_are_not_D(self):
        """The preview tools of anim/core_preview.py and anim/style_preview.py are inline parts with category "props";
        they are not D's props/ part files, so they turn nothing on and the made set's previews still build (found by
        `anim-previews --styles --check` in step 0b)."""
        from anim import core_preview, style_preview
        for hero in (core_preview.prop_hero("style_tansy", "pickaxe"),
                     style_preview.prop_variant(build.load_hero("style_tansy"), "pickaxe")):
            with self.subTest(hero=hero["id"]):
                self.assertEqual("inline", artpass.part_category(hero["art"]["parts"][-1]))
                self.assertEqual(set(), artpass.options_on(None, hero["art"]))
                self.assertIsNone(build.assemble(hero).artpass)
                self.assertEqual(len(hero["art"]["parts"]), len(artpass.off_twin(hero)["art"]["parts"]))

    def test_assemble_sets_the_spec(self):
        self.assertIsNone(build.assemble(fx.make_hero("adult_m")).artpass)
        self.assertEqual(artpass.Spec(version=1), build.assemble(fx.make_hero("adult_m", block=block())).artpass)
        with self.assertRaises(HerogenError):
            build.assemble(fx.make_hero("adult_m", block=block(tones={"steps": 8})))


class RuleTest(unittest.TestCase):
    """Section 4: problems(hero_id, hero, built) -> (errors, notes)."""

    def test_1_newcomer_names_A_C_D_and_E(self):
        hero = fx.newcomer()
        model = build.assemble(hero)
        errors, notes = artpass.problems("style_newcomer", hero, model)
        self.assertEqual(1, len(errors))
        self.assertEqual(1, len(notes))                     # the hair NOTE (step 2): a new hero's numbers too
        self.assertTrue(notes[0].startswith("art pass: hair mass 1.43, rot 1.60, body 1.46, lod 1.15"), notes)
        self.assertTrue(errors[0].startswith("style_newcomer: " + NEW_HERO), errors[0])
        for opt in ("A:", "C:", "D:", "E:"):
            self.assertIn(opt, errors[0])
        self.assertEqual({"A", "C", "D", "E"}, letters(artpass.missing("style_newcomer", hero, model)))
        # the same with the build (build.Built) instead of the model
        self.assertEqual(letters(artpass.missing("style_newcomer", hero, model)),
                         letters(artpass.missing("style_newcomer", hero, mock.Mock(model=model))))

    def test_2_every_option_except_tones(self):
        """Negative test 2 (step 3, once D's parts exist): a test hero with every option except `tones` gets one error,
        naming A only. Since step 4 the hero builds as written, `torso` included (artpass_fixtures.d_neg2_heroes); C,
        D and E are measured on the build, D on the real parts, E on the torso pieces (3: one cube more)."""
        for base in ("adult_f", "teen_m"):
            source, buildable = fx.d_neg2_heroes(base)
            with self.subTest(base=base):
                model = build.assemble(buildable)
                self.assertEqual([("A", "A: art.artpass has no tones")], artpass.missing(source["id"], source, model))
                errors, _ = artpass.problems(source["id"], source, model)
                self.assertEqual(1, len(errors), errors)
                self.assertTrue(errors[0].startswith(source["id"] + ": " + NEW_HERO), errors[0])
                self.assertIn("A:", errors[0])
                for opt in ("C:", "D:", "E:"):
                    self.assertNotIn(opt, errors[0])
                cubes, lod = artpass.counts(model)["D"]
                self.assertTrue(artpass.D_MIN_CUBES <= cubes <= artpass.D_MAX_CUBES, cubes)
                self.assertEqual(1, lod)                     # the pouch's body
                self.assertEqual((1, 1), artpass.counts(model)["E"])     # three pieces for two base boxes
                # the same hero with tones meets the pass; without the D parts it gets the D error too
                tones = copy.deepcopy(source)
                tones["art"]["artpass"]["tones"] = {}
                self.assertEqual([], artpass.missing(tones["id"], tones, model))
                bare = copy.deepcopy(buildable)
                bare["art"]["parts"] = [p for p in bare["art"]["parts"] if p["part"] not in fx.D_PARTS]
                self.assertEqual({"A", "D"}, letters(artpass.missing(source["id"], source, build.assemble(bare))))

    def test_4_made_hero_with_a_block(self):
        hero = build.load_hero("natsuho_komezaki")
        for b in (block(), block(tones={}), None):
            with self.subTest(block=b):
                h = copy.deepcopy(hero)
                h["art"]["artpass"] = b
                # checked from the source alone: never built, never parsed (a broken block gives the same error)
                errors, notes = artpass.problems("natsuho_komezaki", h, built=object())
                self.assertEqual(1, len(errors))
                self.assertIn("natsuho_komezaki " + MADE_HERO, errors[0])
                self.assertIn("remove art.artpass", errors[0])
                self.assertEqual([], notes)

    def test_made_hero_without_a_block_is_one_note(self):
        for hid in sorted(artpass.GRANDFATHERED):
            errors, notes = artpass.problems(hid, build.load_hero(hid))
            self.assertEqual([], errors, hid)
            self.assertEqual(1, len(notes), hid)
            self.assertIn("made hero", notes[0])

    def test_7_chibi_is_exempt_from_E(self):
        for base in ("chibi_m", "chibi_f"):
            hero = fx.make_hero(base)
            self.assertNotIn("E", letters(artpass.missing(hero["id"], hero, build.assemble(hero))), base)
            teen = fx.make_hero(base, form="teen")
            gaps = artpass.missing(teen["id"], teen, build.assemble(teen))
            self.assertIn("E", letters(gaps), base)
            self.assertIn("teen base", dict(gaps)["E"])
        for base in ("teen_f", "teen_m", "adult_f", "adult_m"):
            hero = fx.make_hero(base)
            self.assertIn("E", letters(artpass.missing(hero["id"], hero, build.assemble(hero))), base)

    def test_10_accessories_give_no_D_credit(self):
        parts = [p for p in fx.make_hero("adult_m")["art"]["parts"] if p["part"] != "accessories/sash_obi"]
        hero = fx.make_hero("adult_m", parts=parts + [{"part": "accessories/rope_belt"},
                                                      {"part": "accessories/prayer_beads"}])
        model = build.assemble(hero)
        worn = sum(1 for c in model.cubes if c.part in ("accessories/rope_belt", "accessories/prayer_beads"))
        self.assertGreaterEqual(worn, artpass.D_MIN_CUBES)    # enough cubes for D, were they counted
        gaps = artpass.missing(hero["id"], hero, model)
        self.assertIn("D", letters(gaps))
        self.assertIn("no worn part from trims/ or props/", dict(gaps)["D"])

    def test_new_hero_without_a_build_fails_closed(self):
        errors, _ = artpass.problems("style_newcomer", fx.newcomer())
        self.assertEqual(1, len(errors))
        self.assertIn("not measured", errors[0])

    def test_an_invalid_block_is_reported(self):
        hero = fx.make_hero("adult_m", "style_newcomer", block=block(tones={"steps": 8}))
        model = build.assemble(fx.newcomer())
        gaps = artpass.missing("style_newcomer", hero, model)
        self.assertIn("block", letters(gaps))
        self.assertIn("tones.steps is 8", dict(gaps)["block"])

    def test_tones_and_torso_are_read_from_the_block(self):
        model = build.assemble(fx.newcomer())
        hero = fx.make_hero("adult_m", "style_newcomer", block=block(tones={}, torso={}))
        gaps = letters(artpass.missing("style_newcomer", hero, model))
        self.assertNotIn("A", gaps)
        self.assertNotIn("E", gaps)
        self.assertIn("C", gaps)        # style_garrick's hair, measured (step 2): mass 1.43, body 1.46, lod 1.15
        self.assertIn("C", letters(artpass.missing("style_newcomer", hero, model)))

    def test_budgets_and_D_credit(self):
        """The counts the rule makes from the model: D's 8-cube floor, the C, D and E budgets (cubes and LOD), and E
        counted as the pieces beyond the two base boxes they replace."""
        hero = fx.make_hero("adult_m", "style_newcomer", block=block(tones={}, torso={}))

        def gaps(*adds):
            model = build.assemble(fx.newcomer())
            for part, n, fine in adds:
                fx.add_cubes(model, part, n, fine=fine)
            return dict(artpass.missing("style_newcomer", hero, model))

        self.assertNotIn("D", gaps(("trims/test", 8, True)))
        self.assertIn("fewer than 8", gaps(("trims/test", 7, True))["D"])
        self.assertNotIn("D", gaps(("trims/test", 6, True), ("props/test", 2, False)))
        self.assertNotIn("D", gaps(("trims/test", 40, True)))
        self.assertIn("over budget", gaps(("trims/test", 41, True))["D"])
        self.assertIn("over budget", gaps(("trims/test", 8, True), ("props/test", 3, False))["D"])
        self.assertNotIn("D", gaps(("trims/test", 8, True), ("props/test", 2, False)))
        c_ok = gaps(("trims/test", 8, True), ("hair_mass/test", 24, True), ("hair_mass/test2", 6, False))
        self.assertNotIn("over budget", c_ok.get("C", ""))
        self.assertIn("over budget", gaps(("hair_mass/test", 31, True))["C"])
        self.assertIn("over budget", gaps(("hair_mass/test", 7, False))["C"])
        for pieces in (3, 4):
            self.assertNotIn("E", gaps(("trims/test", 8, True), (artpass.TORSO_PART, pieces, False)), pieces)
        self.assertIn("over budget", gaps(("trims/test", 8, True), (artpass.TORSO_PART, 5, False))["E"])
        model = build.assemble(fx.newcomer())
        fx.add_cubes(model, artpass.TORSO_PART, 4)
        fx.add_cubes(model, "trims/test", 3, fine=True)
        fx.add_cubes(model, "trims/test", 1)
        self.assertEqual({"C": (0, 0), "D": (4, 1), "E": (2, 2)}, artpass.counts(model))


class CTest(unittest.TestCase):
    """C's thresholds (2.2) and the helmet waiver (section 4): negative tests 3, 5 and 11, built in step 2."""

    def c_gaps(self, hero, model=None):
        model = model if model is not None else build.assemble(hero)
        return [t for opt, t in artpass.missing(hero["id"], hero, model) if opt == "C"]

    def test_3_no_volume_and_no_hair_mass(self):
        hero = fx.c_hero("adult_f", mass=(), block=fx.c_block(0.0, "normal", tones={}))
        errors, notes = artpass.problems(hero["id"], hero, build.build(hero))
        self.assertEqual(1, len(errors))
        self.assertIn("C: hair mass 1.35 < 1.8 (study measure); body 1.29 < 1.6; lod 1.15 < 1.4", errors[0])
        self.assertEqual(1, len(notes))
        self.assertIn("hair mass 1.35, rot 1.46, body 1.29, lod 1.15, bangs 0.00", notes[0])

    def test_5_fine_add_ons_only(self):
        """The hair_mass parts without their LOD slabs (removed from the model): mass and body still pass, lod does
        not."""
        hero = fx.c_hero("adult_f", block=fx.c_block(1.0, "heavy", tones={}))
        model = build.assemble(hero)
        self.assertEqual([], self.c_gaps(hero, model))
        fine = artpass._fine_bones(model)
        slabs = [c for c in model.cubes if c.part.startswith("hair_mass/") and c.bone not in fine]
        self.assertEqual(4, len(slabs))
        model.cubes = [c for c in model.cubes if c not in slabs]
        gaps = self.c_gaps(hero, model)
        self.assertEqual(1, len(gaps), gaps)
        self.assertTrue(gaps[0].startswith("C: lod 1.15 < 1.4"), gaps)

    def test_meets_C(self):
        """The three hair_mass parts at volume 1 with heavy bangs meet C on every base (no C error, the hair NOTE)."""
        for base in fx.BASES:
            hero = fx.c_hero(base, block=fx.c_block(1.0, "heavy", tones={}))
            with self.subTest(base=base):
                self.assertEqual([], self.c_gaps(hero))

    def test_11_the_helmet_waiver(self):
        waived = "the hair thresholds are waived (owner, 2026-12-03: 'There can be helmet')"
        # a helmet in every look: no C error, one waiver NOTE (after the hair NOTE)
        for helmet in ("headwear/visored_helm", "headwear/kabuto", fx.inline_helmet()):
            hero = fx.helmet_hero(helmet)
            errors, notes = artpass.problems(hero["id"], hero, build.build(hero))
            with self.subTest(helmet=helmet if isinstance(helmet, str) else "inline"):
                self.assertEqual(1, len(errors))
                self.assertNotIn("C:", errors[0])
                self.assertNotIn("C (", errors[0])
                self.assertEqual(2, len(notes), notes)
                self.assertIn("C: wears a helmet (%s): %s" % (helmet if isinstance(helmet, str) else "inline/test_helm",
                                                              waived), notes[1])
                # A, D and E still apply to a helmeted hero
                for opt in ("D:", "E:"):
                    self.assertIn(opt, errors[0])
        no_tones = fx.helmet_hero(block=fx.c_block(0.0, "normal"))
        errors, _ = artpass.problems(no_tones["id"], no_tones, build.assemble(no_tones))
        self.assertIn("A: art.artpass has no tones", errors[0])
        # no helmet, or an inline part without "helmet": true: the C error
        for helmet in (None, fx.inline_helmet(False)):
            hero = fx.helmet_hero(helmet)
            errors, notes = artpass.problems(hero["id"], hero, build.assemble(hero))
            with self.subTest(helmet="none" if helmet is None else "inline without the key"):
                self.assertIn("C: hair mass 1.35 < 1.8", errors[0])
                self.assertFalse(any(waived in n for n in notes), notes)
        # a helmet worn from phase 2 (as Kagenori and Ilsabet wear theirs): the phase 1 look meets C on its own
        hero = fx.helmet_hero(phase=2)
        errors, notes = artpass.problems(hero["id"], hero, build.assemble(hero))
        self.assertIn("C (phase 1 look): hair mass 1.35 < 1.8", errors[0])
        self.assertIn("C: phase 2 look: wears a helmet (headwear/visored_helm): " + waived, notes)
        # a part file is a helmet by HELMETS or by declaring it; the helmets' own files may not change (1.4)
        self.assertEqual({"headwear/kabuto", "headwear/visored_helm"}, set(artpass.HELMETS))
        self.assertEqual(set(), artpass.helmet_parts({"parts": [{"part": "headwear/witch_hat"}, {"part": "hair/bob"},
                                                                {"part": "hair_mass/test"}]}))
        import json
        import parts
        with tempfile.TemporaryDirectory() as tmp:
            files = {}
            for name, extra in (("test_helm", {"helmet": True}), ("test_cap", {})):
                files["headwear/" + name] = os.path.join(tmp, name + ".json")
                with open(files["headwear/" + name], "w") as f:
                    json.dump(dict({"id": "headwear/" + name, "category": "headwear"}, **extra), f)
            real = parts.part_path
            with mock.patch.object(parts, "part_path", lambda pid: files.get(pid) or real(pid)):
                self.assertEqual({"headwear/test_helm"}, artpass.helmet_parts(
                    {"parts": [{"part": "headwear/test_helm"}, {"part": "headwear/test_cap"}]}))

    def test_bangs_threshold_once_set(self):
        """BANGS_MIN is None (bangs only in the NOTE) until the lead accepts a number; then it is an error like the
        others, measured on the phase 1 look of the build (it needs the texture)."""
        hero = fx.c_hero("adult_f", block=fx.c_block(1.0, "heavy", tones={}))
        b = build.build(hero)
        self.assertEqual([], artpass.c_missing(hero, b))
        with mock.patch.object(artpass, "BANGS_MIN", 0.99):
            gaps = artpass.c_missing(hero, b)
            self.assertEqual(1, len(gaps))
            self.assertRegex(gaps[0], r"^C: bangs 0\.\d\d < 0\.99$")


class EverySourceTest(unittest.TestCase):
    """Section 4: the rule over every source, so it holds even where nobody runs the CLI."""

    def test_every_source(self):
        sources = every_source()
        self.assertTrue(set(artpass.GRANDFATHERED) <= set(sources))
        self.assertEqual([], source_failures(sources))

    def test_9_an_extra_source_is_caught(self):
        sources = every_source()
        sources["style_newcomer"] = fx.newcomer()
        failures = source_failures(sources)
        self.assertEqual(1, len(failures))
        self.assertTrue(failures[0].startswith("style_newcomer: " + NEW_HERO), failures)

    def test_a_made_source_with_a_block_is_caught(self):
        sources = every_source()
        sources["test_rig"] = copy.deepcopy(sources["test_rig"])
        sources["test_rig"]["art"]["artpass"] = block()
        failures = source_failures(sources)
        self.assertTrue(any("test_rig " + MADE_HERO in f for f in failures), failures)

    def test_demo_fixtures_folder(self):
        """5.2: herosrc/style/artpass/ is the third lookup of hero_path; its ids are never hero_ids() or
        style_ids()."""
        self.assertEqual([], sorted(set(build.artpass_ids()) & set(build.hero_ids() + build.style_ids())))
        styles = build.style_ids()
        with tempfile.TemporaryDirectory() as tmp:
            path = os.path.join(tmp, "zz_demo.hero.json")
            with open(path, "w") as f:
                f.write("{}")
            with mock.patch.object(build, "ARTPASS_DIR", tmp):
                self.assertEqual(["zz_demo"], build.artpass_ids())
                self.assertEqual(path, build.hero_path("zz_demo"))
                self.assertNotIn("zz_demo", build.hero_ids())
                self.assertEqual(styles, build.style_ids())
                self.assertEqual(os.path.join(build.STYLE_DIR, "style_garrick.hero.json"),
                                 build.hero_path("style_garrick"))
                args = cli.argparse.Namespace(ids=[], all=True, style=False, slice=False, artpass=True)
                self.assertEqual(build.hero_ids() + ["zz_demo"], cli._check_ids(args))
                args.artpass = False
                self.assertEqual(build.hero_ids(), cli._check_ids(args))

    def test_off_twin(self):
        hero = fx.make_hero("adult_m", "zz_demo", block=block(tones={}))
        kept = [p["part"] for p in hero["art"]["parts"]]
        hero["art"]["parts"][1:1] = [{"part": "hair_mass/side_swell"}, {"part": "trims/hem_fringe", "phase": 2}]
        hero["art"]["parts"].append({"part": "props/pouch"})
        before = copy.deepcopy(hero)
        twin = artpass.off_twin(hero)
        self.assertEqual(before, hero)                          # the demo is not touched
        self.assertEqual("zz_demo_off", twin["id"])
        self.assertNotIn("artpass", twin["art"])
        self.assertEqual(kept, [p["part"] for p in twin["art"]["parts"]])
        build.assemble(twin)                                    # builds on the old path
        self.assertIsNone(build.assemble(twin).artpass)


class WriteGuardTest(unittest.TestCase):
    """Negative test 8 (1.6): the CLI's write rules, with the sinks patched to raise and nothing built before them."""

    def setUp(self):
        def refuse(*a, **k):
            raise AssertionError("written or built before the write rules")
        stack = contextlib.ExitStack()
        self.addCleanup(stack.close)
        stack.enter_context(mock.patch.object(artpass, "ART_ROUND_OPEN", True))
        for obj, name in ((build, "write_files"), (icons, "write"), (build, "library_files"),
                          (build, "build_files"), (icons, "build_files"), (icons, "load")):
            stack.enter_context(mock.patch.object(obj, name, side_effect=refuse))
        self.stack = stack

    def test_8_the_lock_refuses_every_write(self):
        with env():
            for argv in (["build"], ["build", "--all"], ["build", "natsuho_komezaki"], ["build", "style_garrick"],
                         ["icons"], ["icons", "build"]):
                with self.subTest(argv=argv):
                    code, out = run_cli(argv)
                    self.assertEqual(1, code, out)
                    self.assertIn(LOCK, out)
            for value in ("0", "true", ""):
                with env(value):
                    code, out = run_cli(["build", "natsuho_komezaki"])
                    self.assertEqual(1, code, value)
                    self.assertIn(LOCK, out)

    def test_8_fixtures_never_reach_src(self):
        with env("1"):
            for argv in (["build", "style_garrick"], ["build", "natsuho_komezaki", "style_wren"]):
                code, out = run_cli(argv)
                self.assertEqual(1, code, out)
                self.assertIn("is a style or art-pass fixture", out)
                self.assertNotIn(LOCK, out)
            code, out = run_cli(["build", "zz_nobody"])
            self.assertEqual(1, code)
            self.assertIn("no source in herosrc/heroes", out)

    def test_8_a_new_hero_needs_the_pass(self):
        newcomer = fx.newcomer()
        real_load = build.load_hero
        with env("1"), mock.patch.object(build, "hero_ids", return_value=["style_newcomer"]), \
                mock.patch.object(build, "load_hero", side_effect=lambda h: newcomer if h == "style_newcomer"
                                  else real_load(h)):
            code, out = run_cli(["build", "style_newcomer"])
        self.assertEqual(1, code, out)
        self.assertIn("style_newcomer: " + NEW_HERO, out)

    def test_8_with_the_variable_a_made_hero_reaches_the_sink(self):
        self.stack.close()                      # this test patches the sinks to record instead
        written = []
        files = {p: b"" for p in build.out_paths("natsuho_komezaki").values()}
        built = mock.Mock()
        built.model.bones, built.model.cubes, built.model.tex_w, built.model.tex_h = {}, [], 64, 64
        with env("1"), mock.patch.object(artpass, "ART_ROUND_OPEN", True), \
                mock.patch.object(build, "write_files", side_effect=lambda f, *a: written.append(sorted(f))), \
                mock.patch.object(build, "library_files", return_value={}), \
                mock.patch.object(build, "stale_library_files", return_value=[]), \
                mock.patch.object(build, "stale_files", return_value=[]), \
                mock.patch.object(build, "build_files", return_value=(files, built)), \
                mock.patch.object(cli, "_palette_notes", return_value=[]):
            code, out = run_cli(["build", "natsuho_komezaki"])
        self.assertEqual(0, code, out)
        self.assertEqual([[], sorted(files)], written)

    def test_check_runs_are_untouched(self):
        """`build --check` and `icons --check` (gradle's herogenBuildCheck, test_icons) never meet the lock."""
        self.stack.close()
        built = mock.Mock()
        with env(), mock.patch.object(artpass, "ART_ROUND_OPEN", True), \
                mock.patch.object(cli, "_write_rules", side_effect=AssertionError("write rules in --check")), \
                mock.patch.object(build, "library_files", return_value={}), \
                mock.patch.object(build, "check_library_files", return_value=[]), \
                mock.patch.object(build, "build_files", return_value=({}, built)), \
                mock.patch.object(build, "check_files", return_value=[]), \
                mock.patch.object(cli, "_palette_notes", return_value=[]), \
                mock.patch.object(cli, "_icon_problems", return_value=0):
            self.assertEqual(0, run_cli(["build", "--check", "natsuho_komezaki"])[0])
            self.assertEqual(0, run_cli(["icons", "--check"])[0])

    def test_frozen_command(self):
        self.stack.close()
        import frozen
        with mock.patch.object(frozen, "main", return_value=0) as fmain:
            self.assertEqual(0, run_cli(["frozen"])[0])
            self.assertEqual(0, run_cli(["frozen", "--record", "--force", "-q"])[0])
            self.assertEqual(2, run_cli(["frozen", "--force"])[0])
        self.assertEqual([mock.call([]), mock.call(["--record", "--force", "-q"])], fmain.call_args_list)


class SinkTest(unittest.TestCase):
    """Negative test 8, the sinks themselves: build.write_files and icons.write refuse a path under src/ while the lock
    holds (the file write is mocked, so a regression writes nothing), and never a temporary root."""

    def refused(self, call):
        opened = mock.mock_open()
        with env(), mock.patch.object(artpass, "ART_ROUND_OPEN", True), \
                mock.patch("builtins.open", opened), mock.patch("os.makedirs"):
            with self.assertRaises(HerogenError) as cm:
                call()
        self.assertFalse(opened.called, "a file was opened for writing")
        self.assertIn(LOCK, str(cm.exception))
        return str(cm.exception)

    def test_8_build_sink_refuses_src(self):
        msg = self.refused(lambda: build.write_files({"src/x": b""}))
        self.assertTrue(msg.startswith("src/x: "), msg)
        hero_geo = build.out_paths("natsuho_komezaki")["geo"]
        msg = self.refused(lambda: build.write_files({"docs/x": b"", hero_geo: b"", "src/y": b""}))
        self.assertIn("(and 1 more)", msg)
        self.refused(lambda: build.write_files({"main/x": b""}, root=os.path.join(ROOT, "src")))
        self.refused(lambda: build.write_files({"../%s/src/x" % os.path.basename(ROOT): b""}))

    def test_8_icons_sink_refuses_src(self):
        self.refused(lambda: icons.write({os.path.join(icons.OUT_DIR, "zz_probe.png"): b""}))
        self.refused(lambda: icons.write({os.path.join(ROOT, "src", "x"): b""}))

    def test_8_temporary_root_is_never_refused(self):
        with env(), mock.patch.object(artpass, "ART_ROUND_OPEN", True), tempfile.TemporaryDirectory() as tmp:
            build.write_files({"src/main/x.bin": b"ok"}, root=tmp)
            with open(os.path.join(tmp, "src", "main", "x.bin"), "rb") as f:
                self.assertEqual(b"ok", f.read())
            icons.write({os.path.join(tmp, "src", "y.bin"): b"ok"})
            self.assertTrue(os.path.exists(os.path.join(tmp, "src", "y.bin")))

    def test_the_check_itself(self):
        with env(), mock.patch.object(artpass, "ART_ROUND_OPEN", True):
            self.assertEqual(artpass.LOCK_MESSAGE, artpass.write_locked())
            self.assertIsNotNone(artpass.src_write_refused("src/x"))
            self.assertIsNotNone(artpass.src_write_refused("src"))
            self.assertIsNotNone(artpass.src_write_refused(os.path.join(ROOT, "src", "a", "b")))
            for path in ("srcx/y", "docs/src/x", "tools/herogen/src.py", "build/herogen/x.png"):
                self.assertIsNone(artpass.src_write_refused(path), path)
        with env("1"), mock.patch.object(artpass, "ART_ROUND_OPEN", True):
            self.assertIsNone(artpass.write_locked())
            self.assertIsNone(artpass.src_write_refused("src/x"))
        with env(), mock.patch.object(artpass, "ART_ROUND_OPEN", False):
            self.assertIsNone(artpass.write_locked())
            self.assertIsNone(artpass.src_write_refused("src/x"))


if __name__ == "__main__":
    unittest.main()
