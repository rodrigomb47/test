"""Art pass C, step 2 (docs/heroes-v2/notes/artpass-ae.md 2.2): the hair metric (hairmass.py), `hair.volume` and
heavy bangs (gen.strands), and the hair_mass parts. Tests 1-10 of 2.2, plus the tail roots of 2.2's generator rule
and a test hero that meets C within its budget.

The heroes are in-memory test heroes (artpass_fixtures.py) or bare models with one part applied, never files.
"""
import copy
import glob
import json
import math
import os
import unittest
from collections import deque

import numpy as np

import artpass_fixtures as fx
from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import hairmass
import madeset
import validate
from geo import GeoModel, geo_json
from parts import apply_part, load_part
from render import raster
from rig import Cube, Model
from util import HEROSRC

HAIR_PARTS = sorted("hair/" + os.path.basename(p)[:-5]
                    for p in glob.glob(os.path.join(HEROSRC, "parts", "hair", "*.json")))
MASS_PARTS = sorted("hair_mass/" + os.path.basename(p)[:-5]
                    for p in glob.glob(os.path.join(HEROSRC, "parts", "hair_mass", "*.json")))
TAIL_PARTS = ("hair/half_up_long", "hair/high_ponytail_long", "hair/hime_long", "hair/low_ponytail",
              "hair/twin_tails")
SIDE_BONES = ("hair_r", "hair_l")

# Test 2: the 18 made ids, (mass, rot, body, lod). mass, rot and lod are section 0's table (the study's measure
# reproduces); body is the exact cross-section of hairmass.py, re-measured in step 2 (section 0's first body column came
# from a lost script whose slicing could not be reproduced: artgen.md, "Art pass A-E", step 2).
MADE = {
    "_fallback": (1.35, 1.46, 1.29, 1.15),
    "ambrose_nettlewick": (1.43, 1.85, 1.62, 1.25),
    "benika_akagane": (1.49, 2.47, 1.93, 1.25),
    "hinae_shirasuzu": (1.45, 1.51, 1.42, 1.25),
    "ilsabet_frostmere": (1.51, 1.56, 1.33, 1.15),
    "kagenori_tsurumine": (1.37, 1.64, 1.41, 1.15),
    "natsuho_komezaki": (1.80, 1.86, 1.62, 1.25),
    "style_garrick": (1.43, 1.60, 1.46, 1.15),
    "style_maren": (1.37, 1.64, 1.42, 1.15),
    "style_rowan": (1.34, 1.65, 1.35, 1.15),
    "style_tansy": (1.99, 2.23, 2.08, 1.72),
    "style_tobin": (1.80, 1.81, 1.62, 1.25),
    "style_wren": (1.45, 1.61, 1.49, 1.25),
    "test_rig": (1.37, 1.64, 1.41, 1.15),
    "the_ender_dragon": (1.45, 1.61, 1.49, 1.25),
    "the_wither": (1.45, 1.51, 1.42, 1.25),
    "tobimaru_usugumo": (1.37, 1.64, 1.37, 1.15),
    "yugen_kagaribi": (1.45, 1.72, 1.54, 1.25),
}
# Test 10: bangs of the 18 made ids (the share of the brow band showing hair on the front render of the phase 1
# look), measured in step 2. BANGS_MIN stays None until the lead accepts a number (step 2 proposed 0.6).
MADE_BANGS = {
    "_fallback": 0.0, "ambrose_nettlewick": 0.5, "benika_akagane": 0.3926, "hinae_shirasuzu": 0.75,
    "ilsabet_frostmere": 0.4941, "kagenori_tsurumine": 0.0, "natsuho_komezaki": 0.584, "style_garrick": 0.5566,
    "style_maren": 0.0, "style_rowan": 0.3184, "style_tansy": 0.2402, "style_tobin": 0.6074, "style_wren": 0.4805,
    "test_rig": 0.0039, "the_ender_dragon": 0.4746, "the_wither": 0.875, "tobimaru_usugumo": 0.0,
    "yugen_kagaribi": 0.0723,
}


def hair_model(pid, volume=None, bangs="normal", base="adult_f", extra=()):
    """A bare model on `base` with the hair part `pid` (and the parts `extra` over it), C on at `volume` (None: no
    art.artpass block, the old path)."""
    m = Model("t", base)
    m.artpass = None if volume is None else artpass.Spec(version=1, hair=artpass.Hair(volume=volume, bangs=bangs))
    for i, p in enumerate((pid,) + tuple(extra)):
        apply_part(m, fx.hair_entry(p), i)
    return m


def box(name, origin, size, rotation=None, pivot=None, part="hair/test", bone="hair_top"):
    return Cube(name=name, bone=bone, origin=origin, size=size, slot="hair", material="hair", part=part,
                rotation=rotation, pivot=pivot)


def group_of(name):
    """The strand group of a strand cube (`<part>#<group><i>`, `:l` for a mirrored copy); None for other cubes."""
    return name.split("#", 1)[1].split(":")[0].rstrip("0123456789") if "#" in name else None


class MetricTest(unittest.TestCase):
    """Tests 1 and 2: the widths on synthetic boxes and on the made set."""

    def test_1_synthetic_boxes(self):
        m = Model("t", "adult_f")
        hy = m.env["head_y"]
        m.cubes = [box("a", (-5.0, hy, -5.0), (10.0, 10.0, 10.0))]
        got = hairmass.measure(m)
        self.assertAlmostEqual(1.0, got.mass, places=6)
        self.assertAlmostEqual(1.0, got.rot, places=6)
        self.assertAlmostEqual(1.0, got.body, places=6)
        m.cubes = [box("a", (-9.0, hy, -5.0), (18.0, 10.0, 10.0))]
        self.assertAlmostEqual(1.8, hairmass.measure(m).mass, places=6)
        # 2 px wide, 10 px tall, turned 90 degrees about z around its centre: 10 px wide for rot, 2 for mass
        m.cubes = [box("a", (-1.0, hy + 1.0, -1.0), (2.0, 10.0, 2.0), rotation=(0.0, 0.0, 90.0),
                       pivot=(0.0, hy + 6.0, 0.0))]
        got = hairmass.measure(m)
        self.assertAlmostEqual(0.2, got.mass, places=6)
        self.assertAlmostEqual(1.0, got.rot, places=6)
        # body is a median over the planes head_y + 2..10: five such boxes stacked over them count 10 px for it too
        m.cubes = [box("a%d" % k, (-1.0, hy + c - 5.0, -1.0), (2.0, 10.0, 2.0), rotation=(0.0, 0.0, 90.0),
                       pivot=(0.0, hy + c, 0.0)) for k, c in enumerate((3.0, 5.0, 7.0, 9.0, 11.0))]
        got = hairmass.measure(m)
        self.assertAlmostEqual(0.2, got.mass, places=6)
        self.assertAlmostEqual(1.0, got.rot, places=6)
        self.assertAlmostEqual(1.0, got.body, places=6)
        # a cube below the chin does not count; a cube of another part does not count; a hair_mass cube does
        m.cubes = [box("a", (-5.0, hy, -5.0), (10.0, 10.0, 10.0)),
                   box("low", (-9.0, hy - 8.0, -1.0), (18.0, 7.0, 1.0)),
                   box("hat", (-9.0, hy + 2.0, -1.0), (18.0, 1.0, 1.0), part="headwear/test"),
                   box("swell", (-6.5, hy + 2.0, -1.0), (13.0, 7.0, 1.0), part="hair_mass/test")]
        got = hairmass.measure(m)
        self.assertAlmostEqual(1.3, got.mass, places=6)
        self.assertEqual(3, got.cubes)          # the cube below the chin is hair; it is only left out of the widths
        # lod leaves out the cubes under fine_ bones
        m.cubes[-1] = box("swell", (-6.5, hy + 2.0, -1.0), (13.0, 7.0, 1.0), part="hair_mass/test",
                          bone=m.nested_bone("fine_", "hair_top", "test").name)
        got = hairmass.measure(m)
        self.assertAlmostEqual(1.3, got.rot, places=6)
        self.assertAlmostEqual(1.0, got.lod, places=6)
        self.assertEqual(2, got.lod_cubes)       # "a" and the cube below the chin

    @classmethod
    def setUpClass(cls):
        cls.built = {hid: build.build(build.load_hero(hid)) for hid in madeset.MADE_IDS}

    def test_2_made_set_is_pinned(self):
        for hid, (mass, rot, body, lod) in sorted(MADE.items()):
            got = hairmass.measure(self.built[hid].model)
            with self.subTest(hero=hid):
                self.assertAlmostEqual(mass, got.mass, delta=0.01)
                self.assertAlmostEqual(rot, got.rot, delta=0.01)
                self.assertAlmostEqual(body, got.body, delta=0.01)
                self.assertAlmostEqual(lod, got.lod, delta=0.01)
        self.assertEqual(set(madeset.MADE_IDS), set(MADE))

    def test_10_made_bangs_are_pinned(self):
        for hid, want in sorted(MADE_BANGS.items()):
            b = self.built[hid]
            got = hairmass.bangs(b.model, b.image, hairmass.look_hidden(b.hero, b.model, 1))
            with self.subTest(hero=hid):
                self.assertAlmostEqual(want, got, delta=0.01)
        self.assertEqual(set(madeset.MADE_IDS), set(MADE_BANGS))
        self.assertIsNone(artpass.BANGS_MIN)        # provisional until the lead accepts a number (2.2)

    def test_made_heroes_note_their_numbers(self):
        """`herogen check` gives every made hero the hair NOTE with its numbers (artpass.problems with the build)."""
        for hid in ("benika_akagane", "style_tansy"):
            b = self.built[hid]
            errors, notes = artpass.problems(hid, b.hero, b)
            self.assertEqual([], errors)
            self.assertEqual(1, len(notes))
            m = hairmass.measure(b.model)
            self.assertIn("made hero", notes[0])
            self.assertIn("hair mass %.2f, rot %.2f, body %.2f, lod %.2f, bangs %.2f" % (
                m.mass, m.rot, m.body, m.lod, MADE_BANGS[hid]), notes[0])


class VolumeTest(unittest.TestCase):
    """Tests 3, 4 and 8, and the tail roots: what `hair.volume` does to the 12 hair parts."""

    def test_3_body_rises_with_volume_on_every_hair_part(self):
        self.assertEqual(12, len(HAIR_PARTS))
        for pid in HAIR_PARTS:
            bodies = [hairmass.measure(hair_model(pid, v)).body for v in (0.0, 0.5, 1.0, 1.5)]
            with self.subTest(part=pid):
                for lo, hi in zip(bodies, bodies[1:]):
                    self.assertGreater(hi, lo + 1e-6, bodies)

    def test_4_layer_order(self):
        """At volume 0 and 1.5: each head ring's strands (an arc with no centre, radii >= 5) grow outward by exactly the
        volume (their outer face at the anchor 1.5 px further from the head axis, their inner face where it was, on the
        cap), each side line's (a line on hair_r or hair_l) the same along its `out`; the cubes of a tail (on the bones
        the part declares, and their mirrors) move whole by the volume, level; every other cube is unchanged; and the
        rank of the moved groups by their outer extent from the head axis is the same at both volumes (on bob, curl
        stays outside mid; on messy_short, nape outside mid). The classes are 2.2's rule, written out here."""
        v = 1.5
        for pid in HAIR_PARTS:
            part = load_part(pid)
            kinds = {}
            for g in part.get("strands", []):
                path = g.get("path", "line")
                r = g.get("radius", 0)
                radii = r if isinstance(r, list) else [r, r]
                if path == "arc" and "center" not in g and min(float(x) for x in radii) >= 5:
                    kinds[g["name"]] = ("ring", g)
                elif path == "line" and g["bone"] in SIDE_BONES:
                    kinds[g["name"]] = ("side", g)
            tail_bones = {b["name"] for b in part.get("bones", [])}
            m0, m1 = hair_model(pid, 0.0), hair_model(pid, v)
            c0, c1 = {c.name: c for c in m0.cubes}, {c.name: c for c in m1.cubes}
            with self.subTest(part=pid):
                self.assertEqual(sorted(c0), sorted(c1))
                outer = ({}, {})
                for name in sorted(c0):
                    a, b = c0[name], c1[name]
                    group = group_of(name)
                    kind, g = kinds.get(group, (None, None))
                    bone = a.bone[len("fine_"):] if a.bone.startswith("fine_") else a.bone
                    if bone.endswith("_l"):
                        bone = bone[:-2] + "_r"
                    if kind:
                        faces = []
                        for k, c in ((0, a), (1, b)):
                            p = np.array(c.pivot, dtype=float)
                            if kind == "ring":
                                at = math.hypot(p[0], p[2])
                            else:
                                o = np.array(g.get("out", [0, 0, -1]), dtype=float)
                                o = o / np.linalg.norm(o)
                                if name.endswith(":l"):
                                    o[0] = -o[0]
                                at = float(p @ o)
                            faces.append((at + c.size[2] / 2.0, at - c.size[2] / 2.0))
                            outer[k][group] = max(outer[k].get(group, -1e9), faces[-1][0])
                        (out0, in0), (out1, in1) = faces
                        self.assertAlmostEqual(v, out1 - out0, delta=0.01, msg="%s: outer face" % name)
                        self.assertAlmostEqual(0.0, in1 - in0, delta=0.01, msg="%s: inner face" % name)
                    elif bone in tail_bones:
                        d = np.array(b.origin, dtype=float) - np.array(a.origin, dtype=float)
                        self.assertAlmostEqual(0.0, d[1], delta=1e-6, msg=name)
                        self.assertAlmostEqual(v, math.hypot(d[0], d[2]), delta=0.01, msg=name)
                        self.assertEqual(tuple(a.size), tuple(b.size), name)
                        self.assertEqual(a.rotation, b.rotation, name)
                    else:
                        self.assertEqual((tuple(a.origin), tuple(a.size), a.rotation, a.pivot),
                                         (tuple(b.origin), tuple(b.size), b.rotation, b.pivot), name)
                rank = [sorted(o, key=lambda gname: (round(o[gname], 6), gname)) for o in outer]
                self.assertEqual(rank[0], rank[1])
        # the plan's own examples
        for pid, inner, outside in (("hair/bob", "mid", "curl"), ("hair/messy_short", "mid", "nape")):
            for v in (0.0, 1.5):
                cubes = hair_model(pid, v).cubes

                def reach(group):
                    return max(math.hypot(c.pivot[0], c.pivot[2]) + c.size[2] / 2.0 for c in cubes
                               if group_of(c.name) == group)
                self.assertGreater(reach(outside), reach(inner), (pid, v))

    def test_8_volume_is_ignored_without_the_block(self):
        """Off path (1.2): without art.artpass.hair, or on a part that is not a hair part, nothing moves (the made
        set's bytes are test_artpass_frozen's golden)."""
        def key(m):
            return [(c.name, tuple(c.origin), tuple(c.size), c.rotation, c.pivot) for c in m.cubes]
        for pid in HAIR_PARTS:
            with self.subTest(part=pid):
                plain = key(hair_model(pid, None))
                m = Model("t", "adult_f")
                m.artpass = artpass.Spec(version=1)            # a block without hair: C off
                apply_part(m, fx.hair_entry(pid), 0)
                self.assertEqual(plain, key(m))
                self.assertEqual(plain, key(hair_model(pid, 0.0)))   # volume 0 with normal bangs is the old hair
        # C's knobs touch hair parts only: ears and headwear under a hair block are as before
        for pid in ("ears/cat", "headwear/kabuto"):
            m0, m1 = Model("t", "adult_f"), Model("t", "adult_f")
            m1.artpass = artpass.Spec(version=1, hair=artpass.Hair(volume=1.5, bangs="heavy"))
            apply_part(m0, fx.hair_entry(pid), 0)
            apply_part(m1, fx.hair_entry(pid), 0)
            self.assertEqual(key(m0), key(m1), pid)

    def test_tail_roots_show(self):
        """2.2: the five tail parts' ties (and half_up_long's knot) still show from behind at volume 1.5: the tails move
        out with the rings (gen.tail_shifts)."""
        for pid in TAIL_PARTS:
            hero = fx.make_hero("adult_f", parts=[fx.hair_entry(pid)], block=fx.c_block(1.5, "normal"))
            b = build.build(hero)
            geo = GeoModel(json.loads(json.dumps(geo_json(b.model))))
            fr = raster.render(geo, b.image, raster.View(180.0, 0.0, 8), frame=True)
            own = hairmass._owners(b.model)
            seen = {}
            for idx in np.unique(own[fr.texels[..., 1], fr.texels[..., 0]][fr.ids >= 0]):
                if idx < 0:
                    continue
                name = b.model.cubes[idx].name
                if "#tie" in name or "#knot" in name:
                    hit = (own[fr.texels[..., 1], fr.texels[..., 0]] == idx) & (fr.ids >= 0)
                    seen[name] = seen.get(name, 0) + int(hit.sum())
            with self.subTest(part=pid):
                self.assertGreaterEqual(sum(seen.values()), 16, seen)    # at least a quarter of a model pixel


def enclosed(bg):
    """[sizes] of the transparent regions (4-connected) that do not reach the edge of the render."""
    h, w = bg.shape
    seen = np.zeros_like(bg)
    out = []
    for sy, sx in zip(*np.nonzero(bg)):
        if seen[sy, sx]:
            continue
        seen[sy, sx] = True
        q, n, edge = deque([(sy, sx)]), 0, False
        while q:
            y, x = q.popleft()
            n += 1
            edge = edge or y in (0, h - 1) or x in (0, w - 1)
            for yy, xx in ((y + 1, x), (y - 1, x), (y, x + 1), (y, x - 1)):
                if 0 <= yy < h and 0 <= xx < w and bg[yy, xx] and not seen[yy, xx]:
                    seen[yy, xx] = True
                    q.append((yy, xx))
        if not edge:
            out.append(n)
    return out


class HolesTest(unittest.TestCase):
    """Test 5: the hair grows without opening a gap to the cap."""

    SCALE = 4
    VIEWS = ((0.0, 0.0), (90.0, 0.0), (0.0, 90.0))      # front, side, top

    @classmethod
    def gaps(cls, pid, volume):
        """[enclosed transparent area, in screen pixels, of the regions of at least one model pixel] per view of the
        hair alone (every other cube's texels made transparent) on adult_f. Smaller regions are raster cracks between
        neighbouring strands (up to 7 px at volume 0); a ring floating off the cap opens regions of 60-70 px
        (hair/braid_crown's top at 1.5, step 2)."""
        hero = fx.make_hero("adult_f", parts=[fx.hair_entry(pid)], block=fx.c_block(volume, "normal"))
        b = build.build(hero)
        geo = GeoModel(json.loads(json.dumps(geo_json(b.model))))
        own = hairmass._owners(b.model)
        hair = np.array([hairmass.is_hair(c) for c in b.model.cubes] + [False])
        tex = np.array(b.image, copy=True)
        tex[~hair[own], 3] = 0
        out = []
        for yaw, pitch in cls.VIEWS:
            fr = raster.render(geo, tex, raster.View(yaw, pitch, cls.SCALE), frame=True)
            out.append(sum(n for n in enclosed(fr.rgba[..., 3] == 0) if n >= cls.SCALE * cls.SCALE))
        return out

    def test_5_no_new_holes(self):
        for pid in HAIR_PARTS:
            before, after = self.gaps(pid, 0.0), self.gaps(pid, 1.5)
            with self.subTest(part=pid):
                for view, b0, b1 in zip(("front", "side", "top"), before, after):
                    self.assertLessEqual(b1, b0, "%s: %s view" % (pid, view))


class PartsTest(unittest.TestCase):
    """Tests 6, 7 and 9, the parts' tags, and a hero that meets C."""

    def test_the_parts(self):
        self.assertEqual(["hair_mass/back_swell", "hair_mass/heavy_bangs", "hair_mass/side_swell"], MASS_PARTS)
        tags = {"hair_mass/side_swell": "hair_mass_side", "hair_mass/back_swell": "hair_mass_back",
                "hair_mass/heavy_bangs": "hair_mass_bangs"}
        budget = {"hair_mass/side_swell": (2, 8, 10), "hair_mass/back_swell": (1, 5, 7),
                  "hair_mass/heavy_bangs": (1, 3, 6)}
        for pid in MASS_PARTS:
            part = load_part(pid)
            self.assertEqual("hair_mass", part["category"], pid)
            self.assertEqual([tags[pid]], part["occupies"], pid)
            self.assertEqual(["hair/short_crop"], part["requires"], pid)
            m = hair_model("hair/short_crop", None, extra=(pid,))
            cubes = [c for c in m.cubes if c.part == pid]
            lod = [c for c in cubes if not c.bone.startswith("fine_")]
            lod_n, fine_lo, fine_hi = budget[pid]
            self.assertEqual(lod_n, len(lod), pid)
            self.assertTrue(fine_lo <= len(cubes) - len(lod) <= fine_hi, (pid, len(cubes) - len(lod)))

    def test_6_add_ons_count(self):
        m = hair_model("hair/short_crop", None, extra=("hair_mass/side_swell",))
        self.assertGreaterEqual(hairmass.measure(m).lod, artpass.LOD_MIN)
        self.assertLess(hairmass.measure(hair_model("hair/short_crop", None)).lod, artpass.LOD_MIN)

    def test_7_hair_mass_parts_are_form_independent(self):
        for pid in MASS_PARTS:
            local = {}
            for bid in ("chibi_f", "adult_m"):
                m = hair_model("hair/short_crop", None, base=bid, extra=(pid,))
                hy = m.env["head_y"]
                local[bid] = sorted((c.name, c.origin[0], round(c.origin[1] + c.size[1] - hy, 3), c.origin[2],
                                     tuple(c.size), c.rotation)
                                    for c in m.cubes if c.part == pid)
            self.assertEqual(local["chibi_f"], local["adult_m"], pid)

    def test_9_heavy_bangs_keep_the_eyes_clear(self):
        """Heavy bangs (the knob and hair_mass/heavy_bangs) at the widest volume never cover the eye rows: the
        clear-face rule (on the packed model: it checks the faces that have UVs) on every hair part, on the smallest
        and the largest head-to-body base. Unclipped, the heavy fringes reach 3.1-4.5 px above the chin, into the
        eyes (1.5-6.5); clipped, they stop at 5.5 or above."""
        for base in ("chibi_f", "adult_m"):
            for pid in HAIR_PARTS:
                hero = fx.make_hero(base, parts=[fx.hair_entry(pid), fx.hair_entry("hair_mass/heavy_bangs")],
                                    block=fx.c_block(1.5, "heavy"))
                m = build.assemble(hero)
                geo = GeoModel(json.loads(json.dumps(geo_json(m))))
                hy = m.env["head_y"]
                fringe = [c for c in m.cubes if group_of(c.name) in ("fringe", "strand")]
                with self.subTest(part=pid, base=base):
                    self.assertEqual([], validate._check_clear_face(geo, m.rig))
                    self.assertGreaterEqual(min(min(p[1] for p in artpass._corners(c)) for c in fringe) - hy,
                                            m.rig["face"]["clear_below_y"] - 0.01)

    def test_heavy_bangs_knob(self):
        """bangs "heavy": every `fringe` group gets 2 more strands (unless the clear face clips one away) and none is
        shorter; "normal" is the part as written."""
        for pid in HAIR_PARTS:
            def fringe(bangs):
                return sorted(c.size[1] for c in hair_model(pid, 1.0, bangs).cubes if group_of(c.name) == "fringe")
            normal, heavy = fringe("normal"), fringe("heavy")
            with self.subTest(part=pid):
                self.assertEqual(normal, sorted(c.size[1] for c in hair_model(pid, None).cubes
                                                if group_of(c.name) == "fringe"))
                self.assertGreater(len(heavy), len(normal))
                self.assertGreaterEqual(sum(heavy), sum(normal) + 1.0)

    def test_a_hero_meets_C_within_its_budget(self):
        """The three hair_mass parts over a hair part at volume 1.25 with heavy bangs: no C error, on every base,
        inside C's budget (30 cubes, 6 LOD)."""
        for base in fx.BASES:
            hero = fx.c_hero(base, block=fx.c_block(1.25, "heavy", tones={}))
            b = build.build(hero)
            with self.subTest(base=base):
                self.assertEqual([], artpass.c_missing(hero, b))
                cubes, lod = artpass.counts(b.model)["C"]
                self.assertLessEqual(cubes, artpass.C_MAX_CUBES)
                self.assertLessEqual(lod, artpass.C_MAX_LOD)
                m = hairmass.measure(b.model)
                self.assertGreaterEqual(m.mass, artpass.MASS_MIN)
                self.assertGreaterEqual(m.body, artpass.BODY_MIN)
                self.assertGreaterEqual(m.lod, artpass.LOD_MIN)


class LooksTest(unittest.TestCase):
    """The looks C is checked in (the helmet waiver of section 4): each phase look's visible hair."""

    def test_ilsabet_loses_her_hair_under_the_helmet(self):
        hero = build.load_hero("ilsabet_frostmere")
        model = build.assemble(hero)
        self.assertEqual([1, 2, 3], hairmass.looks(hero, model))
        counts = [sum(1 for c in hairmass.visible_cubes(model, hairmass.look_hidden(hero, model, p))
                      if hairmass.is_hair(c)) for p in (1, 2, 3)]
        self.assertEqual([105, 0, 0], counts)
        helmets = [h for _, _, h in artpass.hair_looks(hero, model)]
        self.assertEqual([[], ["headwear/visored_helm"], ["headwear/visored_helm"]], helmets)

    def test_kagenori_wears_the_kabuto_from_phase_2(self):
        hero = build.load_hero("kagenori_tsurumine")
        model = build.assemble(hero)
        looks = artpass.hair_looks(hero, model)
        self.assertEqual([[], ["headwear/kabuto"], ["headwear/kabuto"]], [h for _, _, h in looks])
        self.assertEqual({77}, {m.cubes for _, m, _ in looks})


if __name__ == "__main__":
    unittest.main()
