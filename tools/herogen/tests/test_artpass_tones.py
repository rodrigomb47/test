"""Art pass A: flat tones from a nine-step ramp (docs/heroes-v2/notes/artpass-ae.md 2.1, step 1), tests 1-9 and the
golden tests/golden/artpass_tones.json.

Every hero here is an in-memory test hero (tests/artpass_fixtures.py); none is a made hero. The golden's "a" entries
are the decoded-RGBA sha256 of the A texture of hair/bob and outfit_top/wrap_top on adult_f and on chibi_m, with
`root_light` false and true; its "off" entries were recorded with the code before step 1 (A did not exist) and are
never re-recorded: the off path must keep painting them. Re-record the "a" entries (only when A changes on purpose,
in the commit that changes it) with

    python3 tools/herogen/tests/test_artpass_tones.py --record
"""
import copy
import dataclasses
import hashlib
import json
import os
import sys
import unittest
from unittest import mock

from helpers import HERE, HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import artpass_fixtures as fx
import build
import frozen
import lint
import paint
import palette
from util import HerogenError

GOLDEN = os.path.join(HERE, "golden", "artpass_tones.json")
OFF_LINT = (("hair/bob", "adult_f"), ("outfit_top/wrap_top", "chibi_m"))
# 24 colours over hair, cloth (the "default" kind) and skin: the slice palettes' kinds of hue, light and dark
COLOURS = ("#4A3F3A", "#A8744C", "#B9532C", "#C7A15A", "#2B2B33", "#E8E2D6", "#7A4FA0", "#3F5A86", "#B5473A",
           "#E4DCC8", "#D9A944", "#5E4031", "#8C2633", "#E9E1D0", "#3B3E4C", "#3E9C70", "#F1D0B8", "#FBDBC8",
           "#C98E6B", "#8D5A3B", "#6FA8D8", "#9FBF5A", "#1E4D3A", "#D07A9C")
KINDS = ("hair", "default", "skin")
SEVEN = {0, 2, 3, 4, 5, 6, 8}


def rgba_sha256(img):
    from PIL import Image
    im = Image.fromarray(img, "RGBA")
    return hashlib.sha256(("RGBA %d %d\n" % im.size).encode("ascii") + im.tobytes()).hexdigest()


def a_textures():
    """{golden key: sha256} of the A textures the golden records."""
    out = {}
    for base in fx.GOLDEN_BASES:
        for rl in (False, True):
            out["%s root_light %s" % (base, str(rl).lower())] = rgba_sha256(build.build(fx.golden_hero(base, rl)).image)
    return out


def load_golden():
    with open(GOLDEN) as f:
        return json.load(f)


def face_pixels(img, rect):
    u, v, W, H = rect
    return img[v:v + H, u:u + W]


def colours(img, rect):
    a = face_pixels(img, rect).reshape(-1, 4)
    return {tuple(int(x) for x in p[:3]) for p in a if p[3]}


def painted(model, hero):
    """(colour texture, ramps) of an assembled model, painted as build.build paints it."""
    _, ramps, img, _ = build.paint_all(model, hero)
    return img, ramps


def a_faces(model, materials=("hair",)):
    """(cube, face, rect) of every painted face of a cube A paints, of the given materials."""
    offs = artpass.cube_offsets(model)
    for c in model.cubes:
        if c.name in offs and c.material in materials:
            for f, r in sorted(c.uv.items()):
                if f not in c.fixed:
                    yield c, f, r


def names_with_jitters(hero_id, part, j, prefix, n=2):
    """`n` cube names `<prefix><k>` whose jitters all differ (asserted by the caller)."""
    found, seen, k = [], set(), 0
    while len(found) < n:
        name = "%s%d" % (prefix, k)
        v = artpass.jitter(hero_id, part, name, j)
        if v not in seen:
            seen.add(v)
            found.append(name)
        k += 1
    return found


def add_pair(model, bone_a, bone_b, names, dx=1.0):
    """Two overlapping coplanar hair cubes (2 px boxes, the second `dx` to the side, faces sharing their up, down,
    north and south planes) far to the side of the hero, in the middle of their part's height, named `names`, on
    `bone_a` and `bone_b`. Returns their part id. The model is re-packed."""
    from rig import Cube
    from uvpack import pack
    proto = next(c for c in model.cubes if artpass.in_scope(c) and c.material == "hair" and c.rotation is None)
    ys = [p[1] for c in model.cubes if c.part == proto.part and artpass.in_scope(c) for p in artpass._corners(c)]
    y0 = (min(ys) + max(ys)) / 2.0 - 1.0
    for name, bone, x in ((names[0], bone_a, 300.0), (names[1], bone_b, 300.0 + dx)):
        model.cubes.append(Cube(name=name, bone=bone, origin=(x, y0, 0.0), size=(2.0, 2.0, 2.0), slot=proto.slot,
                                material="hair", part=proto.part, order=len(model.cubes)))
    pack(model)
    return proto.part


class RampTest(unittest.TestCase):
    def test_1_ramp9_keeps_the_five_tones(self):
        """1. ramp9's even indices are ramp()'s five tones, for 24 colours over hair, cloth and skin; OKLab L rises
        through every half-step wherever the five-tone ramp itself rises (the lightest colours' top tones already
        meet at the ramp's lightness cap, which A does not change)."""
        strict = 0
        for c in COLOURS:
            for kind in KINDS:
                with self.subTest(colour=c, kind=kind):
                    five = [tuple(t) for t in palette.ramp(c, kind)]
                    nine = [tuple(t) for t in palette.ramp9(c, kind)]
                    self.assertEqual(9, len(nine))
                    self.assertEqual(five, nine[0::2])
                    L = [palette.rgb_to_oklab(t)[0] for t in nine]
                    for k in range(4):
                        if L[2 * k + 2] - L[2 * k] > 0.005:
                            self.assertLess(L[2 * k], L[2 * k + 1])
                            self.assertLess(L[2 * k + 1], L[2 * k + 2])
                    if all(b > a for a, b in zip(L, L[1:])):
                        strict += 1
        self.assertGreaterEqual(strict, 50, "most of the 72 ramps rise through all nine tones")

    def test_resolve_nine_only_on_request(self):
        pal = dict(lint.LINT_PALETTE)
        self.assertNotIn("_ramps9", palette.resolve(pal, "female"))
        ramps = palette.resolve(pal, "female", nine=True)
        for slot, five in ramps.items():
            if not slot.startswith("_"):
                self.assertEqual([tuple(t) for t in five], [tuple(t) for t in ramps["_ramps9"][slot][0::2]], slot)

    def test_2_seven_steps(self):
        """2. `steps: 7` uses exactly the indices 0, 2, 3, 4, 5, 6 and 8, on paper and on a painted hero."""
        self.assertEqual(SEVEN, {artpass.tone_index(t2, 7) for t2 in range(-8, 9)})
        self.assertEqual(set(range(9)), {artpass.tone_index(t2, 9) for t2 in range(-8, 9)})
        used = {}
        for steps in (9, 7):
            b = build.build(fx.a_hero("adult_f", False, steps=steps))
            nine = [tuple(t) for t in b.ramps["_ramps9"]["hair"]]
            idx = {t: i for i, t in reversed(list(enumerate(nine)))}
            used[steps] = {idx[c] for cube, f, r in a_faces(b.model) for c in colours(b.image, r) if c in idx}
        self.assertTrue(used[9] & {1, 7}, "the 9-step hero reaches index 1 or 7, so the 7-step test means something")
        self.assertTrue(used[7] <= SEVEN, used[7])


class OffsetTest(unittest.TestCase):
    def test_3_jitter_never_follows_order(self):
        """3. A far dummy cube inserted first (every order renumbered, the UV layout moved) changes no other cube's
        offset and no texel of any hair face; renaming an ungrouped cube changes its offset only; reversing a coplanar
        group's members in the cube list leaves its tone as it was."""
        hero = fx.sheet_hero(2, False)
        m1 = build.assemble(hero)
        img1, _ = painted(m1, hero)
        m2 = build.assemble(hero)
        proto = next(c for c in m2.cubes if artpass.in_scope(c) and c.material == "hair" and c.rotation is None)
        dummy = dataclasses.replace(proto, name="far_dummy", origin=(proto.origin[0] + 200.0,) + tuple(proto.origin[1:]))
        m2.cubes.insert(0, dummy)
        for i, c in enumerate(m2.cubes):
            c.order = i
        from uvpack import pack
        pack(m2)
        o1, o2 = artpass.cube_offsets(m1), artpass.cube_offsets(m2)
        self.assertIn("far_dummy", o2)
        o2.pop("far_dummy")
        self.assertEqual(o1, o2)
        img2, _ = painted(m2, hero)
        by2 = {c.name: c for c in m2.cubes}
        moved = 0
        for c, f, r in a_faces(m1):
            r2 = by2[c.name].uv[f]
            moved += r2[:2] != r[:2]
            self.assertTrue((face_pixels(img1, r) == face_pixels(img2, r2)).all(), "%s %s" % (c.name, f))
        self.assertGreater(moved, 0, "the dummy moves the UV layout")
        # renaming an ungrouped cube changes its own offset only
        grouped = {n for g in artpass.coplanar_groups(m1) for n in g}
        tones = artpass.tones_of(m1)
        victim = next(c for c in m1.cubes if c.name in o1 and c.name not in grouped and c.material == "hair")
        old = artpass.jitter(m1.hero_id, victim.part, victim.name, tones.jitter)
        new_name = next(victim.name + "_renamed%d" % k for k in range(50)
                        if artpass.jitter(m1.hero_id, victim.part, victim.name + "_renamed%d" % k, tones.jitter) != old)
        before = dict(o1)
        victim.name = new_name
        after = artpass.cube_offsets(m1)
        self.assertNotEqual(before.pop(next(n for n in before if n not in after)), after.pop(new_name))
        self.assertEqual(before, after)
        # a coplanar pair whose jitters differ: its tone does not depend on which member comes first
        m3 = build.assemble(hero)
        part = next(c for c in m3.cubes if artpass.in_scope(c) and c.material == "hair" and c.rotation is None).part
        names = names_with_jitters(m3.hero_id, part, tones.jitter, "pair_")
        self.assertNotEqual(*[artpass.jitter(m3.hero_id, part, n, tones.jitter) for n in names])
        add_pair(m3, "head", "head", names)
        first = artpass.cube_offsets(m3)
        i, k = [j for j, c in enumerate(m3.cubes) if c.name in names]
        m3.cubes[i], m3.cubes[k] = m3.cubes[k], m3.cubes[i]
        second = artpass.cube_offsets(m3)
        self.assertEqual(first[names[0]], first[names[1]])
        self.assertEqual(first[names[0]], second[names[0]])
        self.assertEqual(second[names[0]], second[names[1]])

    def test_5_coplanar_cubes_share_a_tone(self):
        """5. Two overlapping coplanar cubes get one tone: on one bone, and across a bone and its fine_ child. Their
        names have jitters known to differ (asserted first), so the test cannot pass by chance."""
        for case, fine in (("one bone", False), ("bone and fine_ child", True)):
            with self.subTest(case=case):
                hero = fx.a_hero("adult_f", False)
                m = build.assemble(hero)
                part = next(c for c in m.cubes if artpass.in_scope(c) and c.material == "hair").part
                j = artpass.tones_of(m).jitter
                names = names_with_jitters(m.hero_id, part, j, "pair_")
                ja, jb = [artpass.jitter(m.hero_id, part, n, j) for n in names]
                self.assertNotEqual(ja, jb)
                bone_b = m.nested_bone("fine_", "head", "test").name if fine else "head"
                add_pair(m, "head", bone_b, names)
                self.assertIn(sorted(names), artpass.coplanar_groups(m))
                offs = artpass.cube_offsets(m)
                self.assertEqual(offs[names[0]], offs[names[1]])
                img, _ = painted(m, hero)
                by = {c.name: c for c in m.cubes}
                for f in ("up", "north"):
                    self.assertEqual(colours(img, by[names[0]].uv[f]), colours(img, by[names[1]].uv[f]), f)

    def test_9_no_jitter(self):
        """9. `tones.no_jitter` naming a part the hero does not wear is a parse error; with a worn part, its cubes'
        offsets are 0 apart from mass_step."""
        with self.assertRaises(HerogenError) as cm:
            build.assemble(fx.a_hero("chibi_m", False, no_jitter=["hair/hime_long"]))
        self.assertIn("not worn", str(cm.exception))
        plain = build.assemble(fx.a_hero("chibi_m", False))
        quiet = build.assemble(fx.a_hero("chibi_m", False, no_jitter=["hair/bob"]))
        grouped = {n for g in artpass.coplanar_groups(quiet) for n in g}
        mass = artpass.mass_steps(quiet)
        po, qo = artpass.cube_offsets(plain), artpass.cube_offsets(quiet)
        bob = [n for n in qo if n.startswith("hair/bob#") and n not in grouped]
        self.assertGreater(len(bob), 10)
        self.assertTrue(any(po[n] != mass[n] for n in bob), "hair/bob jitters without no_jitter")
        for n in bob:
            self.assertEqual(mass[n], qo[n], n)
        for n in qo:
            if not n.startswith("hair/bob#") and n not in grouped:
                self.assertEqual(po[n], qo[n], n)


class FaceTest(unittest.TestCase):
    def test_4_flat_hair_faces(self):
        """4. With `root_light: false` every hair face is flat: at most two colours (its tone and the outline), one
        with `outline: false`."""
        for outline in (True, False):
            for i in range(3):
                hero = fx.sheet_hero(i, False)
                hero["art"]["artpass"]["tones"]["outline"] = outline
                b = build.build(hero)
                n = 0
                for c, f, r in a_faces(b.model):
                    n += 1
                    self.assertLessEqual(len(colours(b.image, r)), 2 if outline else 1,
                                         "%s %s %s outline %s" % (hero["id"], c.name, f, outline))
                self.assertGreater(n, 100)

    def test_6_hair_uses_six_tones(self):
        """6. A test hero's hair uses at least 6 distinct tones of the nine."""
        b = build.build(fx.sheet_hero(2, False))
        nine = {tuple(t) for t in b.ramps["_ramps9"]["hair"]}
        used = {c for cube, f, r in a_faces(b.model) for c in colours(b.image, r) if c in nine}
        self.assertGreaterEqual(len(used), 6, used)

    def _diff(self, hero, patch_target, patch_value, materials):
        """Paint `hero` with A, then again with `patch_target` patched; returns (before, after, ramps9, faces) where
        faces are the A faces of `materials`."""
        m = build.assemble(hero)
        img1, ramps = painted(m, hero)
        with mock.patch(patch_target, patch_value):
            img2, _ = painted(m, hero)
        return img1, img2, ramps["_ramps9"], list(a_faces(m, materials))

    def _steps(self, img1, img2, ramps9, faces):
        """[(index before, index after, (y, x))] of every texel of `faces` that differs, both colours found in one
        slot's ramp9."""
        out = []
        for c, f, (u, v, W, H) in faces:
            for y in range(v, v + H):
                for x in range(u, u + W):
                    a, b = tuple(int(t) for t in img1[y, x, :3]), tuple(int(t) for t in img2[y, x, :3])
                    if a == b:
                        continue
                    hit = None
                    for nine in ramps9.values():
                        nine = [tuple(t) for t in nine]
                        if a in nine and b in nine:
                            hit = (nine.index(a), nine.index(b), (y, x))
                            break
                    self.assertIsNotNone(hit, "texel %d,%d of %s %s is off the ramps" % (x, y, c.name, f))
                    out.append(hit)
        return out

    def assert_whole_tone(self, before, after, direction, where):
        """`before` is the painted index with a term of one tone (two half-steps, `direction` +1, -1 or 0 for
        either sign), `after` the index without it; both clamped to 0..8, so at an end of the ramp the step shows
        partly."""
        if 1 <= after <= 7:
            want = {max(0, min(8, after + 2 * d)) for d in ((direction,) if direction else (-1, 1))}
        elif after == 0:
            want = {0} if direction < 0 else {0, 1, 2}
        else:
            want = {8} if direction > 0 else {6, 7, 8}
        self.assertIn(before, want, where)

    def test_8_material_terms_are_whole_tones(self):
        """8. A keeps the materials' own terms as whole tones (two half-steps): a cloth fold texel is one tone below
        its neighbour, a fur tuft one tone off the flat tone, and with `root_light: true` a hair strand's top 30% one
        tone above the rest, as before A (each found by painting again without the term)."""
        orig = paint.Painter.material_tone

        def without(mat):
            def tone(self, cube, m, *a):
                return 0 if m == mat else orig(self, cube, m, *a)
            return tone

        tabard = [{"part": "hair/short_crop", "color": "hair"},
                  {"part": "outfit_top/tabard", "color": "primary", "alt": "secondary", "trim": "trim"}]
        cases = (("cloth", -1, fx.a_hero("adult_m", False, parts=tabard)),      # big flat cloth panels fold
                 ("fur", 0, fx.sheet_hero(2, False)))                            # the cape's fur mantle
        for mat, direction, hero in cases:
            with self.subTest(material=mat):
                img1, img2, ramps9, faces = self._diff(hero, "paint.Painter.material_tone", without(mat), (mat,))
                steps = self._steps(img1, img2, ramps9, faces)
                self.assertGreater(len(steps), 3, "the %s term shows on the hero" % mat)
                for before, after, where in steps:
                    self.assert_whole_tone(before, after, direction, (mat, where))
                self.assertTrue(any(abs(b - a) == 2 for b, a, _ in steps))
                if mat == "cloth":
                    # the literal reading: a fold texel sits one tone below a neighbour in its row
                    self.assertTrue(any(
                        tuple(img1[y, x + dx, :3]) == tuple(img2[y, x, :3])
                        for _, _, (y, x) in steps for dx in (-1, 1) if 0 <= x + dx < img1.shape[1]))
        img1, img2, ramps9, faces = self._diff(fx.sheet_hero(2, True), "paint.ROOT_LIT", 0.0, ("hair",))
        steps = self._steps(img1, img2, ramps9, faces)
        self.assertGreater(len(steps), 20, "the root light shows with root_light: true")
        for before, after, where in steps:
            self.assert_whole_tone(before, after, 1, where)
        self.assertTrue(any(b - a == 2 for b, a, _ in steps))


class OffPathTest(unittest.TestCase):
    def test_7_off_path_is_untouched(self):
        """7. Without the block nothing of A runs: `_fallback` and lint mannequins paint exactly as before step 1,
        with ramp9 and its helpers patched to raise."""
        golden = load_golden()
        fb = frozen.load_golden()["outputs"][build.out_paths("_fallback")["texture"]]

        def boom(*a, **k):
            raise AssertionError("ramp9 ran on the off path")
        with mock.patch("palette.ramp9", boom), mock.patch("palette.ramp9_of", boom), \
                mock.patch("palette.oklab_midpoint", boom), mock.patch("artpass.cube_offsets", boom):
            files, b = build.build_files("_fallback")
            self.assertEqual(fb, frozen.output_sha256(build.out_paths("_fallback")["texture"],
                                                      files[build.out_paths("_fallback")["texture"]]))
            self.assertNotIn("_ramps9", b.ramps)
            for pid, base in OFF_LINT:
                h = lint.lint_hero(pid, base)
                self.assertEqual(golden["off"][h["id"]], rgba_sha256(build.build(h).image), h["id"])

    def test_golden_a_textures(self):
        """The A textures of hair/bob and outfit_top/wrap_top on adult_f and chibi_m match the golden."""
        self.assertEqual(load_golden()["a"], a_textures())

    def test_a_off_and_on_differ(self):
        h_off = fx.make_hero("adult_f", parts=fx.GOLDEN_PARTS)
        h_on = fx.golden_hero("adult_f", False)
        self.assertNotEqual(rgba_sha256(build.build(h_off).image), rgba_sha256(build.build(h_on).image))
        spec = artpass.parse(copy.deepcopy(h_on["art"]))
        self.assertEqual(False, spec.tones.root_light)


def record():
    """Write the "a" entries of the golden; the "off" entries (recorded before step 1) are kept as they are."""
    data = load_golden()
    data["a"] = a_textures()
    with open(GOLDEN, "w") as f:
        json.dump(data, f, indent=1, sort_keys=True)
        f.write("\n")
    print("wrote %s" % GOLDEN)


if __name__ == "__main__":
    if sys.argv[1:] == ["--record"]:
        record()
    else:
        unittest.main()
