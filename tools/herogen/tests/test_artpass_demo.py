"""Art pass A-E: the demo (docs/heroes-v2/notes/artpass-ae.md section 5, step 6).

`style_halden` (herosrc/style/artpass/style_halden.hero.json) is an original adult with A, C, D and E on; its off
twin (`artpass.off_twin`, 5.3) is built in memory only. These tests hold:

- the art-pass rule gives the demo no error (section 4), with its hair NOTE;
- the caps (300 cubes, 130 LOD cubes, 100 bones) and the C, D and E budgets, with the measured numbers of 5.4 pinned;
- C's hair thresholds on the demo, and the twin's hair numbers (it misses them: the pass is what clears them);
- the twin differs from the demo only where the pass acts: the hair_mass, trims and props cubes and the bones they
  hang on, the torso pieces in place of the base's chest and waist, the hair part's own strands (C's volume and heavy
  bangs), the cubes' order, the UV layout and the texture (A's tones; E's pieces paint the bust's bottom row); every
  other cube keeps its geometry;
- the demo id is in neither `build.hero_ids()` nor `build.style_ids()` (it is never shipped) and `herogen build
  style_halden` is refused (1.6);
- the golden tests/golden/artpass_demo.json: the decoded-RGBA sha256 of `build.build_files` for the demo and the twin
  (PNGs on their pixels, every other file on its bytes, as frozen.output_sha256). Re-record it only when the demo or
  the art pass changes on purpose, in the commit that changes it, with

    python3 tools/herogen/tests/test_artpass_demo.py --record
"""
import contextlib
import io
import json
import os
import sys
import unittest
from unittest import mock

from helpers import HERE, HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import cli
import frozen
import hairmass
import palette

DEMO = "style_halden"
TWIN = DEMO + "_off"
GOLDEN = os.path.join(HERE, "golden", "artpass_demo.json")
CAP_CUBES, CAP_LOD, CAP_BONES = 300, 130, 100
# Measured in step 6 (2026-12-11); artpass-ae.md 5.4 holds the same numbers.
MEASURED = {
    DEMO: {"cubes": 181, "lod": 46, "bones": 52, "C": (24, 4), "D": (35, 1), "E": (1, 1),
           "hair": (1.84, 1.97, 1.87, 1.45)},
    TWIN: {"cubes": 119, "lod": 40, "bones": 48, "C": (0, 0), "D": (0, 0), "E": (0, 0),
           "hair": (1.34, 1.65, 1.35, 1.15)},
}
# the geometry of a cube that the pass must leave alone on every cube it does not act on
GEOMETRY = ("bone", "origin", "size", "rotation", "pivot", "inflate", "material", "cutout", "faces")

_CACHE = {}


def hero():
    return build.load_hero(DEMO)


def built(which):
    """(files, build.Built) of the demo or the twin, built once per process."""
    if which not in _CACHE:
        h = hero()
        _CACHE[which] = build.build_files(DEMO, h) if which == DEMO else build.build_files(TWIN, artpass.off_twin(h))
    return _CACHE[which]


def lod_cubes(model):
    fine = artpass._fine_bones(model)
    return sum(1 for c in model.cubes if c.bone not in fine)


def golden_hashes():
    """{"style_halden" | "style_halden_off": {path: sha256}} of the two builds (frozen.output_sha256)."""
    return {which: frozen.hash_outputs(built(which)[0]) for which in (DEMO, TWIN)}


def load_golden():
    with open(GOLDEN) as f:
        return json.load(f)


def record():
    data = {"_about": "Art pass A-E demo (artpass-ae.md section 5, step 6): sha256 of build.build_files for the demo "
                      "and its off twin, PNGs on their decoded RGBA pixels and size, every other file on its bytes "
                      "(frozen.output_sha256). Re-record only when the demo or the art pass changes on purpose: "
                      "python3 tools/herogen/tests/test_artpass_demo.py --record"}
    data.update(golden_hashes())
    with open(GOLDEN, "w") as f:
        json.dump(data, f, indent=1, sort_keys=True)
        f.write("\n")
    print("recorded %s" % GOLDEN)


def geometry(cube):
    return tuple(getattr(cube, k, None) for k in GEOMETRY)


class DemoTest(unittest.TestCase):

    def test_the_rule_gives_no_error(self):
        _, b = built(DEMO)
        errors, notes = artpass.problems(DEMO, hero(), b)
        self.assertEqual([], errors)
        self.assertTrue(any(n.startswith("art pass: hair mass") for n in notes), notes)
        self.assertNotIn(DEMO, artpass.GRANDFATHERED)
        self.assertEqual({"A", "C", "D", "E"}, artpass.options_on(b.model.artpass, hero()["art"]))

    def test_the_twin_misses_the_pass(self):
        """The same hero without the pass breaks the rule on every option: the pass is what makes the demo pass."""
        _, b = built(TWIN)
        gaps = artpass.missing(TWIN, artpass.off_twin(hero()), b)
        self.assertEqual({"A", "C", "D", "E"}, {opt for opt, _ in gaps}, gaps)

    def test_caps(self):
        for which in (DEMO, TWIN):
            m = built(which)[1].model
            with self.subTest(which):
                self.assertLessEqual(len(m.cubes), CAP_CUBES)
                self.assertLessEqual(lod_cubes(m), CAP_LOD)
                self.assertLessEqual(len(m.bones), CAP_BONES)
                want = MEASURED[which]
                self.assertEqual((want["cubes"], want["lod"], want["bones"]), (len(m.cubes), lod_cubes(m),
                                                                             len(m.bones)))

    def test_budgets(self):
        for which in (DEMO, TWIN):
            have = artpass.counts(built(which)[1].model)
            with self.subTest(which):
                self.assertEqual({k: MEASURED[which][k] for k in "CDE"}, have)
        have = artpass.counts(built(DEMO)[1].model)
        self.assertLessEqual(have["C"][0], artpass.C_MAX_CUBES)
        self.assertLessEqual(have["C"][1], artpass.C_MAX_LOD)
        self.assertLessEqual(have["D"][0], artpass.D_MAX_CUBES)
        self.assertLessEqual(have["D"][1], artpass.D_MAX_LOD)
        self.assertGreaterEqual(have["D"][0], artpass.D_MIN_CUBES)
        self.assertLessEqual(have["E"][0], artpass.E_MAX_ADDED)
        self.assertLessEqual(have["E"][1], artpass.E_MAX_ADDED)

    def test_hair_thresholds(self):
        for which in (DEMO, TWIN):
            m = hairmass.measure(built(which)[1].model)
            with self.subTest(which):
                for got, want in zip((m.mass, m.rot, m.body, m.lod), MEASURED[which]["hair"]):
                    self.assertAlmostEqual(want, got, delta=0.006)
        on = hairmass.measure(built(DEMO)[1].model)
        self.assertGreaterEqual(on.mass, artpass.MASS_MIN)
        self.assertGreaterEqual(on.body, artpass.BODY_MIN)
        self.assertGreaterEqual(on.lod, artpass.LOD_MIN)
        off = hairmass.measure(built(TWIN)[1].model)
        self.assertLess(off.mass, artpass.MASS_MIN)
        self.assertLess(off.lod, artpass.LOD_MIN)

    def test_the_twin_differs_only_where_the_pass_acts(self):
        on, off = built(DEMO)[1].model, built(TWIN)[1].model
        cats = artpass.ARTPASS_CATEGORIES
        on_cubes = {c.name: c for c in on.cubes}
        off_cubes = {c.name: c for c in off.cubes}
        self.assertEqual(len(on.cubes), len(on_cubes))
        self.assertEqual(len(off.cubes), len(off_cubes))
        # what only the demo has: the art-pass parts' cubes, E's third piece (chest_lo) and C's heavy bangs strands
        extra = {n for n in on_cubes if n not in off_cubes}
        for n in extra:
            c = on_cubes[n]
            self.assertTrue(c.part.split("/")[0] in cats or c.part == artpass.TORSO_PART
                            or c.part.startswith("hair/"), (n, c.part))
        # E's pieces keep the names chest and waist of the base boxes they replace (part artpass/torso)
        relabelled = {n for n in set(on_cubes) & set(off_cubes) if on_cubes[n].part != off_cubes[n].part}
        self.assertEqual(set(artpass.TORSO_REPLACES), relabelled)
        for n in relabelled:
            self.assertEqual(("base", artpass.TORSO_PART), (off_cubes[n].part, on_cubes[n].part), n)
        self.assertEqual(sum(1 for c in on.cubes if c.part.split("/")[0] in cats or c.part == artpass.TORSO_PART),
                         sum(1 for n in extra if not on_cubes[n].part.startswith("hair/")) + len(relabelled))
        # what only the twin has: at most hair strands C moved away
        for n in set(off_cubes) - set(on_cubes):
            self.assertTrue(off_cubes[n].part.startswith("hair/"), (n, off_cubes[n].part))
        # every other cube keeps its geometry; only the hair part's own cubes may move (C's volume and bangs)
        same = (set(on_cubes) & set(off_cubes)) - relabelled
        moved = sorted(n for n in same if geometry(on_cubes[n]) != geometry(off_cubes[n]))
        for n in moved:
            self.assertTrue(on_cubes[n].part.startswith("hair/"), (n, on_cubes[n].part))
        self.assertTrue(moved, "C's volume moves the hair part's strands")
        self.assertGreater(len(same) - len(moved), 40)
        # the twin's bones are the demo's, in the same places; the demo adds only the bones its art-pass parts hang on
        for name, bone in off.bones.items():
            self.assertIn(name, on.bones)
            self.assertEqual(bone.pivot, on.bones[name].pivot, name)
        added = set(on.bones) - set(off.bones)
        hung = {c.bone for c in on.cubes if c.part.split("/")[0] in cats}
        self.assertTrue(added)
        self.assertLessEqual(added, hung)
        # the texture: A paints the demo's tones; the twin is on the old path
        self.assertIsNotNone(artpass.tones_of(on))
        self.assertIsNone(artpass.tones_of(off))

    def test_never_shipped(self):
        self.assertIn(DEMO, build.artpass_ids())
        self.assertNotIn(DEMO, build.hero_ids())
        self.assertNotIn(DEMO, build.style_ids())
        self.assertEqual(os.path.join(build.ARTPASS_DIR, DEMO + ".hero.json"), build.hero_path(DEMO))
        args = cli.argparse.Namespace(ids=[], all=True, style=False, slice=False, artpass=True)
        self.assertIn(DEMO, cli._check_ids(args))
        args.artpass = False
        self.assertNotIn(DEMO, cli._check_ids(args))
        self.assertEqual("fixture", hero().get("archetype"))

    def test_build_is_refused(self):
        """`herogen build style_halden` is refused, with or without HEROGEN_WRITE_SRC (1.6: the lock, then "fixtures
        never reach src/"); nothing is built or written."""
        def refuse(*a, **k):
            raise AssertionError("written or built before the write rules")
        base = {k: v for k, v in os.environ.items() if k != artpass.WRITE_SRC_ENV}
        for value, expect in ((None, "the art pass round is open"), ("1", "is a style or art-pass fixture")):
            e = dict(base, **({artpass.WRITE_SRC_ENV: value} if value else {}))
            out = io.StringIO()
            with contextlib.ExitStack() as stack:
                stack.enter_context(mock.patch.dict(os.environ, e, clear=True))
                stack.enter_context(mock.patch.object(artpass, "ART_ROUND_OPEN", True))
                for obj, name in ((build, "write_files"), (build, "library_files"), (build, "build_files")):
                    stack.enter_context(mock.patch.object(obj, name, side_effect=refuse))
                with contextlib.redirect_stdout(out), contextlib.redirect_stderr(out):
                    code = cli.main(["build", DEMO])
            with self.subTest(value=value):
                self.assertEqual(1, code, out.getvalue())
                self.assertIn(expect, out.getvalue())
                self.assertIn("build refused", out.getvalue())

    def test_palette(self):
        """5.1: palette.check_palette gives no note for the demo's palette."""
        self.assertEqual([], palette.check_palette(built(DEMO)[1].ramps["_hex"]))

    def test_golden(self):
        golden = load_golden()
        have = golden_hashes()
        for which in (DEMO, TWIN):
            with self.subTest(which):
                self.assertEqual(golden[which], have[which])


if __name__ == "__main__":
    if sys.argv[1:] == ["--record"]:
        record()
    else:
        unittest.main()
