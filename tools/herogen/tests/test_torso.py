"""Art pass E, step 4 (docs/heroes-v2/notes/artpass-ae.md 2.4): a tapered torso (torso.py, herosrc/artpass/torso.json).

Tests 1-9 of 2.4 by number in the names, then the as-built ones: the bust's bottom row, A paints the pieces as the
base boxes, the pieces are the body for the weapon check and the skeleton, E's NOTEs (chibi, covered), the E sweep of
`lint --artpass` and its clipping check. The heroes are in-memory copies of the style fixtures (artpass_fixtures.py),
never files.
"""
import copy
import itertools
import unittest
from unittest import mock

import numpy as np

import artpass_fixtures as fx
from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import frozen
import lint
import madeset
import torso
from rig import BUILDS, Model
from util import load_json

EPS = 1e-6
SIDES = ("north", "south", "east", "west")

# 2.4's table at the defaults (taper 0.5, depth_taper 0.25): piece -> (y0, y1, width, depth); with 4 pieces `waist`
# runs from waist_y + 0.875 and `waist_lo` is added, 0.875 px tall as built (LO_H: the plan's 1 px put its top in the
# plane of outfit_bottom/flared_skirt's band, where they z-fought)
TABLE = {
    "teen_f": {"chest": (27.5, 32.5, 6.5, 4), "chest_lo": (25.5, 27.5, 5.5, 3.75), "waist": (22.5, 25.5, 5, 3.25),
               "waist_lo": (22.5, 23.375, 5.5, 3.5)},
    "teen_m": {"chest": (28, 32.5, 7.5, 4), "chest_lo": (25.5, 28, 6.5, 3.75), "waist": (22.5, 25.5, 6, 3.25),
               "waist_lo": (22.5, 23.375, 6.5, 3.5)},
    "adult_f": {"chest": (33.5, 39.5, 7.5, 4.5), "chest_lo": (31, 33.5, 6.5, 4.25), "waist": (27.5, 31, 5.5, 3.75),
                "waist_lo": (27.5, 28.375, 6, 4)},
    "adult_m": {"chest": (34, 39.5, 9, 5), "chest_lo": (31, 34, 8, 4.75), "waist": (27.5, 31, 7, 4.25),
                "waist_lo": (27.5, 28.375, 7.5, 4.5)},
}
LO_H = 0.875
NAMES = {3: ["chest", "chest_lo", "waist"], 4: ["chest", "chest_lo", "waist", "waist_lo"]}
ALIAS = {"chest": None, "chest_lo": "chest", "waist": None, "waist_lo": "waist"}


def mine(model):
    return [c for c in model.cubes if c.part == torso.PART_ID]


def inside(outer, inner):
    return all(outer[a] <= inner[a] + EPS and inner[a + 3] <= outer[a + 3] + EPS for a in range(3))


def face_texels(b, cube, face):
    u, v, w, h = cube.uv[face]
    return b.image[v:v + h, u:u + w]


def overlaps(r, s):
    (u, v, w, h), (a, b, c, d) = r, s
    return u < a + c and a < u + w and v < b + d and b < v + h


class PiecesTest(unittest.TestCase):
    """Tests 1, 2, 3 and 9: the pieces, their envelope, the bust, the order."""

    def test_1_pieces_as_the_table(self):
        for base, pieces in itertools.product(fx.E_BASES, (3, 4)):
            with self.subTest(base=base, pieces=pieces):
                model = build.assemble(fx.e_hero(base, pieces))
                got = mine(model)
                self.assertEqual(NAMES[pieces], [c.name for c in got])
                base_area = tuple(model.rig["uv_template"]["base"])
                for c in got:
                    y0, y1, w, d = TABLE[base][c.name]
                    if c.name == "waist" and pieces == 4:
                        y0 += LO_H
                    self.assertAlmostEqual(y0, c.origin[1], 6, c.name)
                    self.assertAlmostEqual(y1, c.origin[1] + c.size[1], 6, c.name)
                    self.assertAlmostEqual(w, c.size[0], 6, c.name)
                    self.assertAlmostEqual(d, c.size[2], 6, c.name)
                    self.assertAlmostEqual(0.0, c.origin[0] + c.size[0] / 2, 6, c.name)     # centred in x and z
                    self.assertAlmostEqual(0.0, c.origin[2] + c.size[2] / 2, 6, c.name)
                    self.assertEqual(torso.PART_ID, c.part)
                    self.assertEqual(("base_top", "cloth"), (c.slot, c.material))
                    self.assertEqual(c.name[:5], c.bone)                    # chest* on chest, waist* on waist
                    self.assertEqual(ALIAS[c.name], c.alias)
                    self.assertEqual({"north", "south", "east", "west", "up", "down"}, set(c.uv))
                    for face, rect in c.uv.items():
                        self.assertFalse(overlaps(rect, base_area), "%s %s in the base UV area" % (c.name, face))
                # the base boxes are gone; the other base cubes stay base
                self.assertFalse(any(c.part == "base" and c.name in torso.REPLACES for c in model.cubes))
                self.assertEqual(len(Model("x", base).cubes) + pieces - 2, len([c for c in model.cubes
                                                                               if artpass.is_body(c)]))

    def test_2_envelope_swept(self):
        """288 cases: no piece wider, deeper, higher or lower than the base box it replaces; the pieces of a box fill
        its height. teen_f and adult_f at 4 pieces are the cases waist_lo's `min` exists for."""
        cases = 0
        for base, build_name, pieces, taper, depth in itertools.product(
                fx.E_BASES, BUILDS, (3, 4), (0.25, 0.5, 0.75, 1.0), (0.0, 0.25, 0.5)):
            model = Model("e_env", base, build_name)
            boxes = torso.base_boxes(model)
            got = torso.pieces(model, artpass.Torso(pieces, taper, depth))
            self.assertEqual(NAMES[pieces], [c.name for _, c in got])
            for replaced, c in got:
                self.assertEqual(replaced, torso.replaced_box(c))
                self.assertTrue(inside(boxes[replaced], c.box), (base, build_name, pieces, taper, depth, c.name,
                                                                 c.box, boxes[replaced]))
            for name in torso.REPLACES:
                spans = sorted((c.box[1], c.box[4]) for r, c in got if r == name)
                self.assertAlmostEqual(boxes[name][1], spans[0][0], 6)
                self.assertAlmostEqual(boxes[name][4], spans[-1][1], 6)
                for (a0, a1), (b0, b1) in zip(spans, spans[1:]):
                    self.assertAlmostEqual(a1, b0, 6)
            cases += 1
        self.assertEqual(288, cases)
        # without the min, waist_lo is wider than the base waist on the female bases (5.75 > 5.5, 6.5 > 6.0)
        for base, raw in (("teen_f", 5.75), ("adult_f", 6.5)):
            env = Model("e_env", base).env
            self.assertAlmostEqual(raw, (env["waist_w"] - 0.5 + env["hips_w"]) / 2 - 0.25, 6)
            self.assertGreater(raw, env["waist_w"])

    def test_3_bust_against_the_upper_piece(self):
        for base, build_name, pieces, taper, depth in itertools.product(
                ("teen_f", "adult_f"), BUILDS, (3, 4), (0.25, 0.5, 0.75, 1.0), (0.0, 0.25, 0.5)):
            model = Model("e_bust", base, build_name)
            torso.apply_torso(model, artpass.Torso(pieces, taper, depth))
            bust, chest = model.cube("bust"), model.cube("chest")
            self.assertEqual("base", bust.part)
            self.assertAlmostEqual(chest.box[2], bust.box[5], 6, (base, build_name))       # back face on the front
            self.assertTrue(chest.box[1] - EPS <= bust.box[1] and bust.box[4] <= chest.box[4] + EPS,
                            (base, build_name, pieces, taper, depth))
            lo = model.cube("chest_lo")
            self.assertLessEqual(lo.box[4], bust.box[1] + EPS)               # chest_lo ends where the bust begins

    def test_9_order_in_place(self):
        for base, pieces in itertools.product(fx.E_BASES, (3, 4)):
            with self.subTest(base=base, pieces=pieces):
                model = Model("e_order", base)
                before = [c.name for c in model.cubes]
                added = torso.apply_torso(model, artpass.Torso(pieces))
                self.assertEqual(NAMES[pieces], [c.name for c in added])
                names = [c.name for c in model.cubes]
                self.assertEqual(list(range(len(model.cubes))), [c.order for c in model.cubes])
                i = before.index("chest")
                self.assertEqual(before[:i], names[:i])                        # nothing before the chest moves
                self.assertEqual(["chest", "chest_lo"], names[i:i + 2])
                j = before.index("waist") + 1
                self.assertEqual(NAMES[pieces][2:], names[j:j + pieces - 2])
                self.assertEqual(before[i + 1:j - 1], names[i + 2:j])          # the bust between them, as before
                self.assertEqual(before[j:], names[j + pieces - 2:])
                # assembled with parts: still unique and 0..n-1; every part cube comes pieces - 2 later than without
                # E, so the painter's per-face hash (Painter.material_tone: fur tufts, a cloth fold) of the parts
                # differs from the same hero without E (artgen, step 4)
                full = build.assemble(fx.e_hero(base, pieces, parts=None))
                self.assertEqual(list(range(len(full.cubes))), sorted(c.order for c in full.cubes))
                bare = fx.e_hero(base, pieces, parts=None)
                del bare["art"]["artpass"]
                off = {c.name: c.order for c in build.assemble(bare).cubes}
                self.assertEqual({pieces - 2}, {c.order - off[c.name] for c in full.cubes if not artpass.is_body(c)})


class PaintTest(unittest.TestCase):
    """Tests 4 and 7, and A on the pieces."""

    def test_4_alias_paint(self):
        """outfit_top/wrap_top paints ["chest", "bust", "waist"]: chest_lo answers to "chest", so its front is the
        outfit's main (or trim) colour, never the bare torso's base_top."""
        for pieces, tones in ((3, None), (4, None), (3, {})):
            with self.subTest(pieces=pieces, tones=tones):
                hero = fx.e_hero("adult_f", pieces, parts=[{"part": "hair/short_crop", "color": "hair"},
                                                           fx.WRAP_TOP], tones=tones)
                b = build.build(hero)
                outfit = {tuple(c) for slot in ("primary", "trim") for c in b.ramps[slot]}
                bare = {tuple(c) for c in b.ramps["secondary"]}           # base_layer base_top -> secondary
                self.assertFalse(outfit & bare)
                for name in ("chest_lo",) + (("waist_lo",) if pieces == 4 else ()):
                    tex = face_texels(b, b.model.cube(name), "north").reshape(-1, 4)
                    colours = {tuple(int(x) for x in t[:3]) for t in tex}
                    self.assertTrue(colours <= outfit, (name, colours))
                    self.assertFalse(colours & bare, name)

    def test_7_no_outline_inside_the_torso(self):
        """A bare adult_f with E (3 and 4 pieces, A off and on): where chest meets chest_lo and chest_lo meets waist,
        no outline or occlusion row: on every side face, chest's last row is its row above, chest_lo is one colour
        per column, waist's first row is its row below. At the default taper only: a step of more than 0.6 px a side
        (taper 0.75 and up between chest and chest_lo) gets the ledge outline the bare chest has over its waist."""
        for pieces, tones in ((3, None), (4, None), (3, {})):
            with self.subTest(pieces=pieces, tones=tones):
                b = build.build(fx.e_hero("adult_f", pieces, tones=tones))
                m = b.model
                for face in SIDES:
                    chest = face_texels(b, m.cube("chest"), face)
                    lo = face_texels(b, m.cube("chest_lo"), face)
                    waist = face_texels(b, m.cube("waist"), face)
                    np.testing.assert_array_equal(chest[-2], chest[-1], "chest %s bottom row" % face)
                    for j in range(1, lo.shape[0]):
                        np.testing.assert_array_equal(lo[0], lo[j], "chest_lo %s row %d" % (face, j))
                    np.testing.assert_array_equal(waist[1], waist[0], "waist %s top row" % face)

    def test_bust_bottom_row(self):
        """As built (step 4): with E, chest_lo's top lies at the bust's bottom, and the painter treats a cube below
        within 0.6 px as a ledge, not an edge (`Painter._cube_below`), so the bust's bottom row may lose its outline.
        Only that row ever changes. The hidden back face loses it always; the front only where chest_lo's front lies
        within 0.6 px behind it (bust_d + depth_taper / 2 <= 0.6): at depth_taper 0 on teen_f standard and slim (an
        open item for step 7), never at the default 0.25 or above."""
        for base, build_name, depth in itertools.product(("teen_f", "adult_f"), BUILDS, (0.0, 0.25, 0.5)):
            with self.subTest(base=base, build=build_name, depth_taper=depth):
                hero = fx.e_hero(base, 3, build_name=build_name, depth_taper=depth)
                bare = copy.deepcopy(hero)
                del bare["art"]["artpass"]
                on, off = build.build(hero), build.build(bare)
                bust = on.model.cube("bust")
                changed = {}
                for face in bust.uv:
                    a, b = face_texels(on, bust, face), face_texels(off, off.model.cube("bust"), face)
                    rows = sorted({int(j) for j in np.argwhere(np.any(a != b, axis=2))[:, 0]})
                    if rows:
                        changed[face] = rows
                for face, rows in changed.items():
                    self.assertEqual([bust.uv[face][3] - 1], rows, face)          # the bottom row only
                self.assertIn("south", changed)
                self.assertEqual(bust.size[2] + depth / 2 <= 0.6 + EPS, "north" in changed, changed)

    def test_A_paints_the_pieces_as_the_base_boxes(self):
        """A (2.1) never paints the base body flat, and E's pieces are the base body (artpass.is_body): with A on,
        every texel of the pieces and the bust is what it is with A off. The hero id gives at least one piece a
        non-zero jitter, so a piece A painted would differ."""
        parts = [{"part": "hair/short_crop", "color": "hair"}, fx.WRAP_TOP]
        on = build.build(fx.e_hero("adult_f", 4, parts=parts, hero_id="artpass_e_a", tones={"jitter": 2}))
        off = build.build(fx.e_hero("adult_f", 4, parts=parts, hero_id="artpass_e_a"))
        self.assertTrue(any(artpass.jitter("artpass_e_a", torso.PART_ID, n, 2) for n in NAMES[4]))
        for c in mine(on.model) + [on.model.cube("bust")]:
            self.assertFalse(artpass.in_scope(c), c.name)
            for face in c.uv:
                np.testing.assert_array_equal(face_texels(on, c, face), face_texels(off, off.model.cube(c.name), face),
                                              "%s %s" % (c.name, face))
        self.assertTrue(any(artpass.in_scope(c) for c in on.model.cubes))     # A is on for the parts


class OffPathTest(unittest.TestCase):
    """Tests 5, 6 and 8."""

    def test_5_chibi_is_a_no_op(self):
        for base in ("chibi_f", "chibi_m"):
            with self.subTest(base=base):
                with_e = fx.e_hero(base, 4, hero_id="artpass_e_chibi")
                without = copy.deepcopy(with_e)
                del without["art"]["artpass"]
                a, b = build.build(with_e), build.build(without)
                key = [(c.name, c.bone, c.origin, c.size, c.slot, c.material, c.part, c.order, c.uv, c.alias)
                       for c in a.model.cubes]
                self.assertEqual(key, [(c.name, c.bone, c.origin, c.size, c.slot, c.material, c.part, c.order, c.uv,
                                        c.alias) for c in b.model.cubes])
                np.testing.assert_array_equal(a.image, b.image)
                self.assertEqual([], mine(a.model))
                self.assertEqual((0, 0), artpass.counts(a.model)["E"])

    def test_6_off_path(self):
        """apply_torso never runs without a torso block: patched to raise, the canary `_fallback` builds to its
        golden outputs, every made id and the A, C and D test heroes assemble, and no source path is torso.json."""
        golden = load_json(frozen.GOLDEN)["outputs"]
        with mock.patch.object(torso, "apply_torso", side_effect=AssertionError("E ran off the art pass")):
            files, _ = build.build_files("_fallback")
            for path, data in files.items():
                if path in golden:
                    self.assertEqual(golden[path], frozen.output_sha256(path, data), path)
            for hid in madeset.MADE_IDS:
                hero = build.load_hero(hid)
                model = build.assemble(hero)
                self.assertNotIn(torso.DATA, build.source_paths(hero, model), hid)
                self.assertEqual([], mine(model), hid)
            for hero in (fx.a_hero("adult_f"), fx.c_hero("teen_m"), fx.d_hero("adult_m", parts=("props/pouch",))):
                build.assemble(hero)

    def test_8_label_not_a_part(self):
        for base, pieces in itertools.product(fx.E_BASES + ("chibi_f",), (3, 4)):
            with self.subTest(base=base, pieces=pieces):
                hero = fx.e_hero(base, pieces, parts=[{"part": "hair/short_crop", "color": "hair"}, fx.WRAP_TOP])
                model = build.assemble(hero)
                self.assertNotIn(torso.PART_ID, model.parts_used)
                paths = build.source_paths(hero, model)
                self.assertEqual(torso.DATA, paths[-1])          # chibi too: the hero opted in (artgen, step 4)
                self.assertEqual(1, paths.count(torso.DATA))
                bare = copy.deepcopy(hero)
                del bare["art"]["artpass"]
                self.assertNotIn(torso.DATA, build.source_paths(bare, build.assemble(bare)))


class BodyTest(unittest.TestCase):
    """The pieces are the base body (artpass.is_body) for the weapon check and the skeleton."""

    def test_skeleton_body_points(self):
        from anim.skeleton import Skeleton
        model = build.assemble(fx.e_hero("adult_m", 4))
        sk = Skeleton.from_model(model)
        self.assertEqual(8 * 2, len(sk.body["chest"]))                # chest and chest_lo (adult_m has no bust)
        self.assertEqual(8 * 2, len(sk.body["waist"]))                # waist and waist_lo
        lo = model.cube("waist_lo")
        self.assertTrue(any(np.allclose(p, lo.origin) for p in sk.body["waist"]))

    def test_weapon_check_counts_the_pieces(self):
        import grips
        hero = fx.e_hero("adult_f", 3, parts=[{"part": "hair/short_crop", "color": "hair"}])
        hero["art"]["weapon"] = {"prop": "weapons/sword_plain", "hand": "right"}
        model = build.assemble(hero)
        seen = []
        real = artpass.is_body

        def spy(cube):
            seen.append(cube.name)
            return real(cube)
        with mock.patch.object(artpass, "is_body", side_effect=spy):
            grips.measure(model, hero, {})
        self.assertTrue({"chest", "chest_lo", "waist"} <= set(seen))
        self.assertTrue(all(artpass.is_body(c) for c in mine(model)))


class NoteTest(unittest.TestCase):
    """E's NOTEs (2.4), through artpass.problems with the build."""

    def notes(self, hero):
        return [n for n in artpass.problems(hero["id"], hero, build.assemble(hero))[1] if n.startswith("torso:")]

    def test_chibi_note(self):
        self.assertEqual([torso.CHIBI_NOTE], self.notes(fx.e_hero("chibi_m", 3)))
        self.assertEqual([], self.notes(fx.e_hero("teen_m", 3)))
        no_e = fx.make_hero("chibi_m", block={"version": 1, "tones": {}})
        self.assertEqual([], self.notes(no_e))

    def test_covered_note(self):
        """A part that occupies `torso` with a cube enclosing chest_lo hides E (armour/breastplate); the tops and robes
        that paint the torso do not, and robes/smoke_gown does not occupy it."""
        hair = {"part": "hair/short_crop", "color": "hair"}
        for pid, covered in (("armour/breastplate", True), ("outfit_top/wrap_top", False),
                             ("robes/court_robe", False), ("robes/priest_robe", False), ("robes/long_coat", False),
                             ("robes/smoke_gown", False)):
            for base in ("teen_f", "adult_m"):
                with self.subTest(part=pid, base=base):
                    hero = fx.e_hero(base, 3, parts=[hair, dict(fx.WRAP_TOP, part=pid)])
                    want = ["torso: covered by %s; E does not show" % pid] if covered else []
                    self.assertEqual(want, self.notes(hero))


class SweepTest(unittest.TestCase):
    """E's sweep of `lint --artpass` (2.4) and its clipping check."""

    def test_sweep_list(self):
        ids = lint.part_ids()
        want = []
        for pid in ids:
            with open(lint.os.path.join(lint.HEROSRC, "parts", pid + ".json"), encoding="utf-8") as f:
                if pid.startswith("outfit_top/") or "waist_y" in f.read():
                    want.append(pid)
        self.assertEqual(want, lint.torso_sweep_ids(ids))
        for pid in ("outfit_top/wrap_top", "outfit_top/kimono_top", "outfit_bottom/long_skirt", "accessories/sash_obi",
                    "accessories/belt", "armour/breastplate", "robes/court_robe", "robes/smoke_gown"):
            self.assertIn(pid, want)
        jobs = [j for j in lint.artpass_jobs(ids) if j[0] == "artpass_torso"]
        self.assertEqual(len(want) * 8, len(jobs))                    # the parts only (2.4), no sample outfit
        self.assertEqual(set(lint.TORSO_BASES), {j[2] for j in jobs})
        self.assertEqual({3, 4}, {j[3] for j in jobs})
        self.assertEqual([], [j for j in lint.artpass_jobs(["hair/bob"], outfits=False) if j[0] == "artpass_torso"])

    def test_clip_check(self):
        """No piece pokes through a garment over the base box it replaces (outfit_bottom/long_skirt's band, waist_w +
        0.3 wide); without waist_lo's `min` it does on adult_f (0.1 px), and lies outside the base waist."""
        for base, pieces in itertools.product(fx.E_BASES, (3, 4)):
            hero = lint.with_artpass(lint.lint_hero("outfit_bottom/long_skirt", base), lint.torso_block(pieces))
            self.assertEqual([], torso.clip_problems(build.assemble(hero)), (base, pieces))
        data = copy.deepcopy(torso.load())
        data["names"]["lo_w"] = "(waist_w - taper + hips_w) / 2 - 0.25"
        with mock.patch.dict(torso._DATA, {torso.DATA: data}):
            hero = lint.with_artpass(lint.lint_hero("outfit_bottom/long_skirt", "adult_f"), lint.torso_block(4))
            got = torso.clip_problems(build.assemble(hero))
        self.assertIn("torso piece waist_lo lies outside the base box waist it replaces", got)
        self.assertIn("torso piece waist_lo pokes 0.100 px through outfit_bottom/long_skirt#band, which covered the "
                      "base waist", got)


if __name__ == "__main__":
    unittest.main()
