"""Art pass D (docs/heroes-v2/notes/artpass-ae.md 2.3, step 3): the `fringes` generator (gen.fringes) and the kit of
eight trims/ and props/ parts.

Tests 1-9 of 2.3, then: every code of the kit (`edge`, `material`, `ring`, `at`, `count`, `rows`) on the six bases
against the as-built counts of 2.3, the generator's parse errors, and the worst case under A (the most and the
longest pieces a group allows: no two of them share a plane, so A's tones cannot merge them, and the tie check is
clean). The heroes are in memory (artpass_fixtures.py): the lint mannequin (lint.lint_hero), the style fixtures under
new ids, and in-memory trims parts for the generator.
"""
import copy
import math
import unittest

import artpass_fixtures as fx
from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import cli
import frozen
import gen
import lint
import parts
from render import partsheet
from rig import BASE_IDS, mirror_name
from rot import rotate_points
from util import HerogenError

TRIMS = tuple(p for p in fx.D_PARTS if p.startswith("trims/"))
PROPS = tuple(p for p in fx.D_PARTS if p.startswith("props/"))
# the base cube each trims part's edge runs along (its pieces stay clear of it)
SURFACE = {"trims/hem_fringe": ("hips",), "trims/cuff_fringe": ("outfit_top/wrap_top#cuff", "forearm_r"),
           "trims/collar_fringe": ("chest", "neck"), "trims/boot_fringe": ("shin_r",)}
# 2.3 as built: cubes of each part and code at its other defaults, per base (chibi_f, chibi_m, teen_f, teen_m, adult_f,
# adult_m)
COUNTS = {("trims/hem_fringe", (("edge", 0),)): (8, 8, 8, 9, 9, 10),
          ("trims/hem_fringe", (("edge", 1),)): (17, 17, 17, 18, 19, 20),
          ("trims/hem_fringe", (("edge", 2),)): (24, 24, 24, 24, 24, 24),
          ("trims/cuff_fringe", (("ring", 0),)): (14, 14, 14, 16, 16, 18),
          ("trims/cuff_fringe", (("ring", 1),)): (20, 22, 22, 22, 22, 26),
          ("trims/collar_fringe", ()): (9, 9, 9, 10, 10, 12),
          ("trims/boot_fringe", ()): (16, 16, 16, 18, 18, 20),
          ("props/knot_cord", (("at", 0),)): (7,) * 6,
          ("props/knot_cord", (("at", 1),)): (6,) * 6,
          ("props/knot_cord", (("at", 2),)): (5,) * 6,
          ("props/pouch", (("at", 0),)): (4,) * 6,
          ("props/pouch", (("at", 1),)): (4,) * 6,
          ("props/pouch", (("at", 2),)): (4,) * 6}
for _at in (0, 1, 2):
    for _n in (5, 7, 9):
        COUNTS[("props/bead_string", (("at", _at), ("count", _n)))] = (_n + 1,) * 6
    for _r in (2, 3, 5):
        COUNTS[("props/lacing", (("at", _at), ("rows", _r)))] = ((2 if _at == 0 else 4) * _r,) * 6
# the bones each part's cubes go on, by code (the pouch's body is its one LOD cube, on the bone itself)
BONES = {"trims/hem_fringe": {"fine_body"}, "trims/cuff_fringe": {"fine_forearm_r", "fine_forearm_l"},
         "trims/collar_fringe": {"fine_chest"}, "trims/boot_fringe": {"fine_shin_r", "fine_shin_l"},
         ("props/knot_cord", 0): {"fine_chest"}, ("props/knot_cord", 1): {"fine_forearm_r"},
         ("props/knot_cord", 2): {"fine_head"}, ("props/pouch", 0): {"body", "fine_body"},
         ("props/pouch", 1): {"body", "fine_body"}, ("props/pouch", 2): {"chest", "fine_chest"},
         ("props/bead_string", 0): {"fine_forearm_r"}, ("props/bead_string", 1): {"fine_chest"},
         ("props/bead_string", 2): {"fine_head"}, ("props/lacing", 0): {"fine_chest"},
         ("props/lacing", 1): {"fine_forearm_r", "fine_forearm_l"}, ("props/lacing", 2): {"fine_shin_r", "fine_shin_l"}}
TOL = 1e-3          # file_angles rounds rotations to 0.01 degree


def mannequin(pid, base="adult_m", params=None):
    """The lint mannequin wearing `pid` (an id or an in-memory part) without its sword, assembled."""
    if isinstance(pid, str):
        hero = lint.lint_hero(pid, base, params)
    else:
        hero = lint.lint_hero("accessories/belt", base)
        hero["art"]["parts"][-1] = fx.d_entry(pid, params)
    hero["art"].pop("weapon", None)
    return hero


def kit_mannequin(base, parts=fx.D_PARTS):
    """The lint mannequin (short hair, no sword) wearing the D parts `parts` (every part of the kit by default)."""
    hero = mannequin("accessories/belt", base)
    hero["art"]["parts"] = hero["art"]["parts"][:1] + [fx.d_entry(p) for p in parts]
    hero["id"] = "lint_d_kit_" + base
    return hero


def part_cubes(model, pid):
    return [c for c in model.cubes if c.part == pid]


def corners(c):
    o, s = c.origin, c.size
    pts = [(o[0] + a, o[1] + b, o[2] + d) for a in (0, s[0]) for b in (0, s[1]) for d in (0, s[2])]
    return [tuple(float(v) for v in p) for p in (rotate_points(pts, c.rotation, c.pivot) if c.rotation else pts)]


def lod(model):
    fine = artpass._fine_bones(model)
    return sum(1 for c in model.cubes if c.bone not in fine)


class CountTest(unittest.TestCase):
    """Test 1: pieces = min(max, floor(edge length / pitch) + 1); an edge shorter than pitch gets one."""

    def test_1_formula(self):
        for length, n, n5 in ((0.5, 1, 1), (1.0, 2, 2), (7.5, 8, 5), (30.0, 24, 5)):
            with self.subTest(length=length):
                self.assertEqual(n, gen.fringe_count(length, 1.0, gen.FRINGE_MAX[1]))
                self.assertEqual(n5, gen.fringe_count(length, 1.0, 5))
        self.assertEqual(6, gen.fringe_count(7.5, 1.5, 24))
        self.assertEqual(31, gen.fringe_count(30.0, 1.0, 100))     # the cap is `max`, nothing else

    def test_1_generator(self):
        """The generator places that many pieces: `pitch` apart and centred on the edge, or spread evenly over the
        whole edge when `max` cuts them."""
        for length, n_all, n5 in ((0.5, 1, 1), (1.0, 2, 2), (7.5, 8, 5), (30.0, 24, 5)):
            for most, want in ((None, n_all), (5, n5)):
                g = {"name": "e", "bone": "body", "from": [-length / 2, "hip_y + 2", "-hips_d / 2 - 0.5"],
                     "to": [length / 2, "hip_y + 2", "-hips_d / 2 - 0.5"], "tilt": 0}
                if most is not None:
                    g["max"] = most
                part = fx.inline_fringe(g)
                with self.subTest(length=length, max=most):
                    cubes = sorted(part_cubes(build.assemble(mannequin(part)), part["id"]), key=lambda c: c.pivot[0])
                    self.assertEqual(want, len(cubes))
                    xs = [c.pivot[0] for c in cubes]
                    step = 1.0 if want == math.floor(length + 1e-9) + 1 else length / want     # pitch, or spread
                    if want > 1:
                        for a, b in zip(xs, xs[1:]):
                            self.assertAlmostEqual(step, b - a, places=6)
                    self.assertAlmostEqual(0.0, xs[0] + xs[-1], places=6)           # centred

    def test_1_measured_counts_of_2_3(self):
        """The hem and cuff counts of 2.3's table, as built (at the parts' defaults: the hem 0.25 px out from the
        hips and 1.75 px above the hip line, the cuff on the wrap top's cuff, 0.3 px out from the forearm)."""
        for (pid, params), counts in sorted(COUNTS.items()):
            if not pid.startswith("trims/"):
                continue
            for base, want in zip(BASE_IDS, counts):
                with self.subTest(part=pid, params=params, base=base):
                    model = build.assemble(mannequin(pid, base, dict(params)))
                    self.assertEqual(want, len(part_cubes(model, pid)))


class DeterminismTest(unittest.TestCase):
    """Test 2: the pieces come from seeds, never from chance or from order."""

    def test_2_two_builds_are_equal(self):
        hero = fx.d_hero("teen_f")
        files1, _ = build.build_files(hero["id"], copy.deepcopy(hero))
        files2, _ = build.build_files(hero["id"], copy.deepcopy(hero))
        self.assertEqual(sorted(files1), sorted(files2))
        for path in files1:
            self.assertEqual(files1[path], files2[path], path)

    def test_2_seeds_come_from_names_not_order(self):
        def geometry(hero):
            m = build.assemble(hero)
            return {c.name: (c.bone, c.origin, c.size, c.rotation, c.pivot, c.material)
                    for c in m.cubes if c.part in fx.D_PARTS}
        hero = fx.d_hero("adult_f")
        other = copy.deepcopy(hero)
        own = [p for p in other["art"]["parts"] if p["part"] not in fx.D_PARTS]
        other["art"]["parts"] = own[:1] + [fx.d_entry(p) for p in reversed(fx.D_PARTS)] + own[1:]
        self.assertEqual(geometry(hero), geometry(other))
        # an entry's seed draws other lengths and tilts
        seeded = copy.deepcopy(hero)
        for p in seeded["art"]["parts"]:
            if p["part"] == "trims/hem_fringe":
                p["seed"] = 7
        hem = {k: v for k, v in geometry(hero).items() if k.startswith("trims/hem_fringe")}
        hem7 = {k: v for k, v in geometry(seeded).items() if k.startswith("trims/hem_fringe")}
        self.assertEqual(sorted(hem), sorted(hem7))
        self.assertNotEqual(hem, hem7)


class FineTest(unittest.TestCase):
    """Test 3: every piece on a fine_ bone; a fringe adds no LOD cube."""

    def test_3_every_piece_is_fine(self):
        for base in BASE_IDS:
            model = build.assemble(kit_mannequin(base))
            for pid in fx.D_PARTS:
                cubes = part_cubes(model, pid)
                with self.subTest(base=base, part=pid):
                    self.assertTrue(cubes)
                    for c in cubes:
                        if pid == "props/pouch" and c.name.endswith("_body"):
                            self.assertFalse(c.bone.startswith("fine_"), c.name)     # the one LOD cube D allows
                        else:
                            self.assertTrue(c.bone.startswith("fine_"), "%s on %s" % (c.name, c.bone))

    def test_3_lod_count_unchanged(self):
        for base in ("chibi_f", "adult_m"):
            plain = lod(build.assemble(fx.make_hero(base)))
            with self.subTest(base=base):
                self.assertEqual(plain, lod(build.assemble(fx.d_hero(base, parts=TRIMS))))
                self.assertEqual(plain + 1, lod(build.assemble(fx.d_hero(base, parts=PROPS))))       # the pouch

    def test_3_a_coarse_piece_is_refused(self):
        part = fx.inline_fringe({"name": "e", "bone": "body", "from": [-2, 20, -3], "to": [2, 20, -3], "fine": False})
        with self.assertRaises(HerogenError) as cm:
            build.assemble(mannequin(part))
        self.assertIn("always fine", str(cm.exception))


class GeometryTest(unittest.TestCase):
    """Test 4: every length within `len`, every tilt within +-`tilt`, every piece `offset` off its surface."""

    def check_down(self, g, out_axis, sign):
        part = fx.inline_fringe(g)
        cubes = part_cubes(build.assemble(mannequin(part)), part["id"])
        lo, hi = g.get("len", [1.0, 2.0])
        offset = g.get("offset", gen.FRINGE_OFFSET_MIN)
        tilt = g.get("tilt", 12.0)
        self.assertTrue(cubes)
        for i, c in enumerate(sorted(cubes, key=lambda c: int(c.name.split("#e")[1]))):
            L = c.size[1]
            self.assertTrue(lo - TOL <= L <= hi + TOL, (c.name, L))
            self.assertAlmostEqual(0.0, (L - lo) / gen.FRINGE_LEN_STEP - round((L - lo) / gen.FRINGE_LEN_STEP),
                                   places=6)
            # the surface is the edge's vertical plane; every corner lies `offset` (plus its layer) or more out of it
            surface = c.pivot[out_axis]
            dist = min(sign * (p[out_axis] - surface) for p in corners(c))
            self.assertGreaterEqual(dist, offset - TOL, c.name)
            self.assertAlmostEqual(offset + gen.FRINGE_LAYERS[i % len(gen.FRINGE_LAYERS)], dist, delta=TOL)
            # the tilt turns the piece about the surface's normal: |angle| <= tilt
            a, b = rotate_points([tuple(c.pivot), (c.pivot[0], c.pivot[1] - 1.0, c.pivot[2])], c.rotation, c.pivot)
            down = [float(y - x) for x, y in zip(a, b)]
            self.assertAlmostEqual(0.0, down[out_axis], delta=TOL)          # it stays parallel to the surface
            ang = math.degrees(math.atan2(abs(down[0 if out_axis == 2 else 2]), -down[1]))
            self.assertLessEqual(ang, tilt + 0.02, c.name)

    def test_4_front_edge(self):
        self.check_down({"name": "e", "bone": "body", "from": [-4, "hip_y + 2", "-hips_d / 2 - 0.5"],
                         "to": [4, "hip_y + 2", "-hips_d / 2 - 0.5"], "len": [1.0, 3.0], "tilt": 25}, 2, -1)

    def test_4_side_edge_with_an_offset(self):
        # drawn from the back to the front on the hero's right: outward is -x
        self.check_down({"name": "e", "bone": "body", "from": ["-hips_w / 2 - 0.5", "hip_y + 2", 2],
                         "to": ["-hips_w / 2 - 0.5", "hip_y + 2", -2], "len": [0.75, 1.5], "tilt": 10,
                         "offset": 0.3}, 0, -1)

    def test_4_out_pieces_lie_above_their_surface(self):
        g = {"name": "e", "bone": "chest", "hang": "out", "from": [-2, "chest_top", "-chest_d / 2"],
             "to": [2, "chest_top", "-chest_d / 2"], "len": [1.0, 2.0], "tilt": 20, "offset": 0.1}
        part = fx.inline_fringe(g)
        cubes = part_cubes(build.assemble(mannequin(part)), part["id"])
        self.assertTrue(cubes)
        for c in cubes:
            self.assertTrue(1.0 - TOL <= c.size[2] <= 2.0 + TOL)
            self.assertGreaterEqual(min(p[1] for p in corners(c)), c.pivot[1] + 0.1 - TOL)
            self.assertLessEqual(abs(c.rotation[1]), 20 + 0.02)

    def test_4_the_kit_clears_its_surfaces(self):
        """Every piece of the trims parts lies 0.05 px or more outside the cubes its edge runs along (the hips, the
        wrap top's cuff and the forearm, the chest and the neck, the shin), on every base at their defaults and codes."""
        codes = {"trims/hem_fringe": ({}, {"edge": 0}, {"edge": 2}),
                 "trims/cuff_fringe": ({}, {"ring": 1}, {"ring": 1, "sleeve": 0.4}),
                 "trims/collar_fringe": ({}, {"standoff": 0.15}), "trims/boot_fringe": ({}, {"boot": 1, "standoff": 0})}
        for base in BASE_IDS:
            for pid in TRIMS:
                for params in codes[pid]:
                    model = build.assemble(mannequin(pid, base, params))
                    walls = [c for c in model.cubes if c.name in SURFACE[pid] or
                             any(c.name.startswith(s) for s in SURFACE[pid] if "#" in s)]
                    self.assertTrue(walls)
                    for c in part_cubes(model, pid):
                        for w in walls:
                            for p in corners(c):
                                inside = all(w.origin[k] - 0.05 + TOL < p[k] < w.origin[k] + w.size[k] + 0.05 - TOL
                                             for k in range(3))
                                if inside:
                                    self.fail("%s on %s: %s is within 0.05 px of %s" % (pid, base, c.name, w.name))

    def test_material_pick(self):
        for code, mat in enumerate(("cloth", "fur", "paper")):
            model = build.assemble(mannequin("trims/hem_fringe", "teen_m", {"material": code}))
            self.assertEqual({mat}, {c.material for c in part_cubes(model, "trims/hem_fringe")})

    def test_parse_errors(self):
        base = {"name": "e", "bone": "body", "from": [-2, 20, -3], "to": [2, 20, -3]}
        bad = [({"pitch": 0.5}, "pitch"), ({"pitch": 2}, "pitch"), ({"len": [0.5, 1]}, "len"),
               ({"len": [2, 1]}, "len"), ({"len": [1, 4]}, "len"), ({"width": 2}, "width"), ({"depth": 1}, "depth"),
               ({"tilt": 30}, "tilt"), ({"max": 25}, "max"), ({"max": 0}, "max"), ({"offset": 0.0}, "offset"),
               ({"hang": "up"}, "hang"), ({"from": [0, 20, -3], "to": [0, 25, -3]}, "no horizontal length"),
               ({"points": [[0, 20, -3]]}, "two points")]
        for change, words in bad:
            g = dict(base, **change)
            if "points" in change:
                g.pop("from")
                g.pop("to")
            with self.subTest(change=change):
                with self.assertRaises(HerogenError) as cm:
                    build.assemble(mannequin(fx.inline_fringe(g)))
                self.assertIn(words, str(cm.exception))


class MirrorTest(unittest.TestCase):
    """Test 5: `mirror` gives mirrored pairs."""

    def check_pairs(self, model, pid):
        cubes = {c.name: c for c in part_cubes(model, pid)}
        right = [c for n, c in cubes.items() if not n.endswith(":l")]
        self.assertEqual(len(right), len(cubes) - len(right))
        for r in right:
            l = cubes[r.name + ":l"]
            self.assertEqual(mirror_name(r.bone), l.bone)
            self.assertNotEqual(r.bone, l.bone)
            self.assertAlmostEqual(-(r.origin[0] + r.size[0]), l.origin[0], places=6)
            self.assertEqual(tuple(r.origin[1:]), tuple(l.origin[1:]))
            self.assertEqual(tuple(r.size), tuple(l.size))
            self.assertEqual((r.rotation[0], -r.rotation[1], -r.rotation[2]), tuple(l.rotation))
            self.assertEqual((-r.pivot[0], r.pivot[1], r.pivot[2]), tuple(l.pivot))

    def test_5_inline(self):
        part = fx.inline_fringe({"name": "e", "bone": "forearm_r", "mirror": True,
                                 "from": ["-shoulder_x - arm_w / 2 - 0.3", "wrist_y", 2],
                                 "to": ["-shoulder_x - arm_w / 2 - 0.3", "wrist_y", -2], "tilt": 20})
        self.check_pairs(build.assemble(mannequin(part)), part["id"])

    def test_5_kit(self):
        all_ids = set(lint.part_ids())
        for pid in ("trims/cuff_fringe", "trims/boot_fringe"):
            with self.subTest(part=pid):
                self.check_pairs(build.assemble(mannequin(pid, "teen_f")), pid)
                self.assertEqual([], lint.static_check(pid, all_ids))


class SheetTest(unittest.TestCase):
    def test_6_the_committed_sheets_do_not_change(self):
        cats = set()
        for sheet in partsheet.HEAD_SHEETS + partsheet.BODY_SHEETS + (partsheet.DETAIL_SHEET,):
            cats |= set(sheet[2])
        for cat in artpass.ARTPASS_CATEGORIES:
            self.assertNotIn(cat, cats)

    def test_the_kit_sheet_shows_every_part(self):
        self.assertEqual(set(fx.D_PARTS), {r[0] for r in partsheet.KIT_ROWS})
        for pid in PROPS:
            ats = {r[1].get("at", 0) for r in partsheet.KIT_ROWS if r[0] == pid}
            self.assertEqual({0, 1, 2}, ats, pid)


class LibraryTest(unittest.TestCase):
    def test_7_static_rules_and_tags(self):
        all_ids = lint.part_ids()
        self.assertEqual(sorted(fx.D_PARTS), [p for p in all_ids if p.split("/")[0] in ("trims", "props")])
        for pid, tag in sorted(fx.D_TAGS.items()):
            with self.subTest(part=pid):
                self.assertEqual([], lint.static_check(pid, set(all_ids)))
                self.assertEqual([tag], parts.load_part(pid)["occupies"])
        self.assertEqual(["outfit_top/wrap_top"], parts.load_part("trims/cuff_fringe")["requires"])

    def test_8_no_other_category_gained_a_part(self):
        """Every part file added in the art pass is in ARTPASS_CATEGORIES: the part ids outside them are those of the
        golden's inputs (the baseline)."""
        golden = frozen.load_golden()
        base = {p[len("herosrc/parts/"):-len(".json")] for p in golden["inputs"] if p.startswith("herosrc/parts/")}
        now = {p for p in lint.part_ids() if p.split("/")[0] not in artpass.ARTPASS_CATEGORIES}
        self.assertEqual(base, now)
        self.assertEqual(0, len([p for p in lint.part_ids() if p.split("/")[0] in ("trims", "props")
                                 and "herosrc/parts/%s.json" % p in golden["inputs"]]))


class BoneTest(unittest.TestCase):
    def test_9_at_most_six_bones(self):
        """A hero wearing every part of the kit (one of each, at their defaults) adds at most 6 bones: the fine_
        bones of its edges (fine_body, fine_forearm_r/l, fine_chest, fine_shin_r/l), which the props reuse."""
        six = {"fine_body", "fine_forearm_r", "fine_forearm_l", "fine_chest", "fine_shin_r", "fine_shin_l"}
        for base in BASE_IDS:
            with self.subTest(base=base, hero="mannequin"):
                # on the lint mannequin (short hair only) they are exactly those six
                plain = build.assemble(kit_mannequin(base, ()))
                worn = build.assemble(kit_mannequin(base))
                self.assertEqual(six, set(worn.bones) - set(plain.bones))
                self.assertEqual(6, len(worn.bones) - len(plain.bones))
        # over the style fixtures (fine_ bones of their own garments reused); the dense chibi fixtures with all eight
        # parts pass the 300-cube cap (306 on chibi_f), so the teen and adult ones
        for base in ("teen_f", "teen_m", "adult_f", "adult_m"):
            with self.subTest(base=base, hero="fixture"):
                plain = build.assemble(fx.make_hero(base))
                worn = build.assemble(fx.d_hero(base))
                self.assertLessEqual(len(worn.bones) - len(plain.bones), 6)
                self.assertTrue(set(worn.bones) - set(plain.bones) <= six)


class HairPropTest(unittest.TestCase):
    def test_hair_props_give_no_C_credit(self):
        """C measures the cubes of `hair` and `hair_mass` parts (hairmass.HAIR_CATEGORIES): a prop worn in the hair
        (`at` 2, on the head) changes none of the hair NOTE's numbers."""
        import hairmass
        for base in ("chibi_f", "adult_m"):
            hero = fx.c_hero(base, block=fx.c_block(1.0, "heavy", tones={}))
            before = hairmass.measure(build.assemble(hero))
            for pid, params in (("props/knot_cord", {"at": 2}), ("props/bead_string", {"at": 2, "count": 9})):
                with self.subTest(base=base, part=pid):
                    worn = copy.deepcopy(hero)
                    worn["art"]["parts"].append(fx.d_entry(pid, params))
                    self.assertEqual(before, hairmass.measure(build.assemble(worn)))


class PhaseTest(unittest.TestCase):
    def test_a_phase_worn_part_builds(self):
        """A D part worn from a phase on (its cubes on pN_ bones under the fine_ ones) builds, and stays fine."""
        hero = fx.d_hero("teen_m", parts=(fx.d_entry("trims/hem_fringe", phase=2),))
        hero["art"]["phases"] = [{"phase": 2, "show": []}]
        model = build.assemble(hero)
        cubes = part_cubes(model, "trims/hem_fringe")
        self.assertEqual(COUNTS[("trims/hem_fringe", (("edge", 1),))][3], len(cubes))
        self.assertEqual(set(), {c.bone for c in cubes} - artpass._fine_bones(model))


class KitSweepTest(unittest.TestCase):
    """Every code of every part on the six bases: it builds, with the counts of 2.3 as built, on the bones of its
    edge, and with D's LOD rule (only the pouch's body)."""

    def test_every_code_on_every_base(self):
        extra = [(("trims/hem_fringe", (("edge", e), ("material", m))), None) for e in (0, 1, 2) for m in (1, 2)]
        cases = [(k, v) for k, v in sorted(COUNTS.items())] + extra
        for base_i, base in enumerate(BASE_IDS):
            for (pid, params), counts in cases:
                with self.subTest(base=base, part=pid, params=params):
                    model = build.assemble(mannequin(pid, base, dict(params)))
                    cubes = part_cubes(model, pid)
                    if counts is not None:
                        self.assertEqual(counts[base_i], len(cubes))
                    at = int(dict(params).get("at", 0))
                    want = BONES.get(pid) or BONES[(pid, at)]
                    self.assertEqual(want, {c.bone for c in cubes})
                    self.assertEqual(1 if pid == "props/pouch" else 0,
                                     sum(1 for c in cubes if not c.bone.startswith("fine_")))


class WorstCaseTest(unittest.TestCase):
    """The tie check of 2.3 under A: the most pieces a group allows (24 at pitch 0.75 round the hips), the widest and
    the longest, tilted 25 degrees, share no plane (FRINGE_LAYERS), so A gives each its own tone and nothing z-fights;
    the kit's parts at their defaults likewise."""

    WORST = {"name": "w", "bone": "body", "pitch": 0.75, "len": [3, 3], "width": 1.0, "depth": 0.25, "tilt": 25,
             "points": [["-hips_w / 2 - 0.25", "hip_y + 1.75", "hips_d / 2 + 0.25"],
                        ["-hips_w / 2 - 0.25", "hip_y + 1.75", "-hips_d / 2 - 0.25"],
                        ["hips_w / 2 + 0.25", "hip_y + 1.75", "-hips_d / 2 - 0.25"],
                        ["hips_w / 2 + 0.25", "hip_y + 1.75", "hips_d / 2 + 0.25"],
                        ["-hips_w / 2 - 0.25", "hip_y + 1.75", "hips_d / 2 + 0.25"]]}

    def check(self, hero, prefixes):
        hero = lint.with_artpass(hero)
        files, b = build.build_files(hero["id"], hero)
        for g in artpass.coplanar_groups(b.model):
            for pre in prefixes:
                self.assertLessEqual(sum(1 for n in g if n.startswith(pre)), 1, g)
        self.assertEqual([], cli.tie_problems(hero["id"], files, b, hint=False))
        return b.model

    def test_worst_case(self):
        part = fx.inline_fringe(self.WORST, pid="inline/worst")
        for base in ("chibi_f", "adult_m"):
            with self.subTest(base=base):
                model = self.check(mannequin(part, base), ("inline/worst#",))
                self.assertEqual(24, len(part_cubes(model, "inline/worst")))

    def test_the_kit_under_A(self):
        for base in ("chibi_m", "adult_f"):
            for pid in fx.D_PARTS:
                with self.subTest(base=base, part=pid):
                    self.check(mannequin(pid, base), (pid + "#",))
        # the cuff's whole ring passes the hips and the wrap top's hem in the rest pose; its 0.22 px offset keeps its
        # pieces off their quarter-pixel planes (at 0.2 a piece shared the hips' plane on chibi_f and adult_f)
        for base in ("chibi_f", "adult_f"):
            for params in ({"ring": 1}, {"ring": 1, "sleeve": 0.4}):
                with self.subTest(base=base, params=params):
                    self.check(mannequin("trims/cuff_fringe", base, params), ("trims/cuff_fringe#",))
        # every other code of the props (lint and lint --artpass build the defaults; the param extremes, at 0 and 2,
        # are not painted with A); the beads at their most (a stacking slip once put them inside each other)
        for pid in PROPS:
            for at in (1, 2):
                params = {"at": at, "count": 9} if pid == "props/bead_string" else {"at": at}
                with self.subTest(part=pid, params=params):
                    self.check(mannequin(pid, "adult_f", params), (pid + "#",))


if __name__ == "__main__":
    unittest.main()
