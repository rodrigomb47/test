"""C2-C4 review gate 2 (HEROES_V2 14.4): the art director's fixes for the six heroes of C2-C4.

Benika's off-hand gauntlet no longer passes through her face in her charge, her grab and throw, Meteor Club and her
ultimate (the arms re-solved; the club stays where it was in the charge and the grab and on every hit tick, and comes
up to 1.7 px forward in the ultimate's crouch and 5-6 px in the recovery drop of Meteor Club and the ultimate, with the
hands now before her face); Kagenori's front thigh no longer shows through his hakama in the
drawn stance (the hakama's new `flare` param, 13 on him, the old 9 by default so every other wearer builds as before)
nor his knee through its front panel in the rise of his ultimate (the panel keyed in his own two rise poses); and his
haori's coat skirt still hangs over the wider hakama (the haori's new `flare` param, 12 on him, the old 8 by default:
at the hakama's 13 with the coat's 8 the hakama buried the coat skirt, about three quarters of its outer face)."""
import unittest

import numpy as np

from helpers import HEROGEN  # noqa: F401  (sets the path)

import build
import grips
import parts
from anim import library
from anim.clip import form_var
from anim.skeleton import Skeleton

HEAD_BONES = ("head", "eyes", "mouth", "cheeks", "brows")


def _lookup(*libs):
    def lookup(name):
        for lib in libs:
            if name in lib.by_name:
                return lib.by_name[name]
        return None
    return lookup


def arm_into_head(hid, hero, clips, style):
    """The worst exact overlap (px) of either arm (upper arm, forearm, hand and what they wear; the held prop left
    out) into the base head's cubes, on every tick of each clip, as it plays over its base."""
    _, b = build.build_files(hid, hero)
    m = b.model
    sk = Skeleton.from_model(m)
    d = form_var(m.env)
    lookup = _lookup(b.animations, library.style(style), library.core())
    head = [c for c in m.cubes if c.part == "base" and c.bone in HEAD_BONES]
    arms = []
    for s in "rl":
        sub = grips._subtree(m, {"arm_" + s})
        prop = grips._subtree(m, {"weapon_" + s})
        arms.append([c for c in m.cubes if c.bone in sub and c.bone not in prop and not c.part.startswith("weapons/")])
    out = {}
    for name in clips:
        worst = 0.0
        for _t, pose, _drawn in grips.clip_poses(b.animations.by_name[name], lookup, d, 1):
            w = sk.world(pose)
            for cubes in arms:
                worst = max(worst, grips.worst_overlap(w, cubes, head)[0])
        out[name] = worst
    return out


def thigh_into_skirt(hid, hero, clips, style, window=None):
    """The worst exact overlap (px) of the thighs (leg_ bones) into the skirt panels (skirt_ bones), on every tick of
    each clip (the hero's own or its style's), only the ticks inside `window` (start, end in seconds) when given."""
    _, b = build.build_files(hid, hero)
    m = b.model
    sk = Skeleton.from_model(m)
    d = form_var(m.env)
    lib = library.style(style)
    lookup = _lookup(b.animations, lib, library.core())
    thighs = [c for c in m.cubes if c.bone in ("leg_r", "leg_l")]
    panels = [c for c in m.cubes if c.bone in ("skirt_f", "skirt_b", "skirt_r", "skirt_l")]
    out = {}
    for name in clips:
        worst = 0.0
        for t, pose, _drawn in grips.clip_poses(lookup(name), lookup, d, 1):
            if window and not window[0] - 1e-6 <= t <= window[1] + 1e-6:
                continue
            worst = max(worst, grips.worst_overlap(sk.world(pose), thighs, panels)[0])
        out[name] = worst
    return out


def _ray_hits(p, n, box, reach):
    """Whether the ray p + t n (0 <= t <= reach) meets the oriented box (slab test in the box's frame)."""
    c, r, h = box
    o, dd = r.T @ (p - c), r.T @ n
    t0, t1 = 0.0, reach
    for i in range(3):
        if abs(dd[i]) < 1e-12:
            if abs(o[i]) > h[i]:
                return False
            continue
        a1, a2 = (-h[i] - o[i]) / dd[i], (h[i] - o[i]) / dd[i]
        t0, t1 = max(t0, min(a1, a2)), min(t1, max(a1, a2))
        if t0 > t1:
            return False
    return True


def coat_covered(hid, hero, clips=("combat.idle",)):
    """How much of the haori's coat skirt the hakama covers: on each coat panel (the `skirt` and `front` strands) a
    3 x 11 grid on the middle of its outer face casts a ray outward from 0.15 px off the face, 1.5 px long; a sample
    is covered when the ray meets a hakama panel. Returns the worst (covered fraction of all samples, covered samples
    on the front trim panels) over the bind pose and the first tick of each clip."""
    _, b = build.build_files(hid, hero)
    m = b.model
    sk = Skeleton.from_model(m)
    d = form_var(m.env)
    lookup = _lookup(b.animations, library.style(library.style_of(b.hero)), library.core())
    coat = [c for c in m.cubes if c.part == "outfit_top/haori" and ("#skirt" in c.name or "#front" in c.name)]
    hakama = [c for c in m.cubes if c.part == "outfit_bottom/hakama" and "#panel" in c.name]
    worlds = [sk.world({})]
    for name in clips:
        _t, pose, _drawn = next(iter(grips.clip_poses(lookup(name), lookup, d, 1)))
        worlds.append(sk.world(pose))
    worst = (0.0, 0)
    for w in worlds:
        axis = w["skirt"][1]
        boxes = [grips._oriented_box(c, w) for c in hakama]
        hit = total = trim = 0
        for c in coat:
            ctr, r, h = grips._oriented_box(c, w)
            n = r[:, 2].copy()
            radial = ctr - axis
            radial[1] = 0.0
            if np.dot(n, radial) < 0:
                n = -n
            for u in (-0.45, 0.0, 0.45):
                for v in np.linspace(-0.95, 0.95, 11):
                    p = ctr + r[:, 0] * (u * h[0]) + r[:, 1] * (v * h[1]) + n * (h[2] + 0.15)
                    k = any(_ray_hits(p, n, bx, 1.5) for bx in boxes)
                    hit += k
                    total += 1
                    trim += k and "#front" in c.name
        worst = max(worst, (hit / float(total), trim))
    return worst


class BenikaGate2Test(unittest.TestCase):
    # The committed C2 poses reached 4.61 (charge), 3.10 (grab), 3.37 (Meteor Club) and 4.02 px (ultimate): the
    # gauntlet buried in her face. What is left is the upper arm brushing the cheek at the ultimate's apex (behind
    # the raised club) and the hands passing the brow as the club goes up over her head.
    LIMITS = {"move.shoulder_charge": 1.5, "move.grab_throw": 1.5, "move.meteor_club": 2.4, "ultimate": 2.9}

    def test_her_gauntlets_stay_out_of_her_face(self):
        got = arm_into_head("benika_akagane", build.load_hero("benika_akagane"), sorted(self.LIMITS), "hammer")
        for name, limit in self.LIMITS.items():
            self.assertLessEqual(got[name], limit, "%s: %.2f px" % (name, got[name]))


class KagenoriGate2Test(unittest.TestCase):
    def test_his_thigh_stays_under_the_hakama_in_the_drawn_stance(self):
        """The drawn stance (combat.idle, and attack.1-2 that open from it): the front thigh at most 1.0 px into the
        hakama's and the haori's panels (0.93; 1.89 px with the hakama's old flare of 9, a light patch on the front of
        it every tick)."""
        got = thigh_into_skirt("kagenori_tsurumine", build.load_hero("kagenori_tsurumine"),
                               ("combat.idle", "attack.1", "attack.2"), "katana")
        for name, v in got.items():
            self.assertLessEqual(v, 1.0, "%s: %.2f px" % (name, v))

    def test_his_knee_stays_under_the_hakama_in_the_ultimate_rise(self):
        """Heaven-splitting Draw from the hit (1.90 s) through the held zanshin to the chiburi (2.85 s): the thrown-
        forward thigh at most 1.0 px into the panels (0.78 px with the front panel keyed in kag.ul_rise and
        kag.ul_high; 1.94 px at the hit without it, the knee showing through the front of the hakama, and 2.29 with
        the haori's old flare)."""
        got = thigh_into_skirt("kagenori_tsurumine", build.load_hero("kagenori_tsurumine"), ("ultimate",), "katana",
                               window=(1.9, 2.85))
        self.assertLessEqual(got["ultimate"], 1.0, "ultimate rise: %.2f px" % got["ultimate"])

    def test_his_haori_still_hangs_over_the_hakama(self):
        """The coat skirt over the wider hakama, at rest and in the drawn stance: at most 0.40 of its outer face
        covered (0.35 with both flares as committed in C3, 9 and 8, and now with 13 and 12: what covers it is the
        hakama's layered pleats meeting the flat coat panels' edges) and none of the front trim (0.77, and the trim
        buried from the waist to the middle of the thigh, with the hakama's 13 under the coat's 8)."""
        frac, trim = coat_covered("kagenori_tsurumine", build.load_hero("kagenori_tsurumine"))
        self.assertLessEqual(frac, 0.40, "coat skirt %.2f covered" % frac)
        self.assertEqual(trim, 0, "front trim: %d samples covered" % trim)

    def test_the_hakama_and_haori_flares_are_his_alone(self):
        """Each flare is a param of its part whose default is the old constant, so Benika, Hinae and the style
        fixtures build as before; only Kagenori's source sets them."""
        part = parts.load_part("outfit_bottom/hakama")
        self.assertEqual(part["params"]["flare"]["default"], 9)
        self.assertEqual(part["strands"][0]["flare"], "flare")
        coat = parts.load_part("outfit_top/haori")
        self.assertEqual(coat["params"]["flare"]["default"], 8)
        self.assertEqual([g["flare"] for g in coat["strands"] if g["name"] in ("skirt", "front")], ["flare", "flare"])
        for hid, want in (("kagenori_tsurumine", 13), ("benika_akagane", None), ("hinae_shirasuzu", None)):
            use = [p for p in build.load_hero(hid)["art"]["parts"] if p.get("part") == "outfit_bottom/hakama"]
            self.assertEqual(len(use), 1, hid)
            self.assertEqual((use[0].get("params") or {}).get("flare"), want, hid)
        coats = {hid: [(p.get("params") or {}).get("flare") for p in build.load_hero(hid)["art"]["parts"]
                       if p.get("part") == "outfit_top/haori"] for hid in build.hero_ids()}
        self.assertEqual({hid: v for hid, v in coats.items() if v}, {"kagenori_tsurumine": [12]})


if __name__ == "__main__":
    unittest.main()
