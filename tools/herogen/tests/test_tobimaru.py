"""C4: Tobimaru Usugumo, the quiet ash ninja, the eighth slice hero with his own source, art and signature animations.

His one body (the owner's rule), his moves' frames equal to his kit's (Night Strikes' four strikes, the ultimate's
followup; Backstab, Shadow Step's), his sound markers, his clips' rules on every base, both blades clear of his body
and his arms clear of his head and both masks (measured exactly); the mask he pulls down in phase 3
(headwear/half_mask_down: a phase part over the mask, which phase.3 raises to the mask's place and drags down); the
spare kunai hidden in his sleeve that his kunai flip slides out (accessories/sleeve_kunai); the climber II's climb down
in his locomotion film."""
import json
import os
import unittest

import numpy as np

import helpers  # noqa: F401
import assets
import build
import grips
import validate
from anim import library
from anim import quality
from anim.clip import form_var
from anim.skeleton import Skeleton
from util import ROOT

HID = "tobimaru_usugumo"
FIXTURE = os.path.join(ROOT, "src", "test", "resources", "heroes", "slice", HID + ".json")
OWN = {"move.kunai_fan", "move.shadow_step", "move.backstab", "move.smoke_bomb", "move.shadow_clones",
       "move.log_swap", "move.shadow_dash", "move.night_strikes", "ultimate", "phase.2", "phase.3", "intro",
       "victory", "taunt", "last_stand", "escape", "personal.1", "personal.2", "personal.3"}
MASK_UP_POS = (0.0, 1.3, 0.5)           # where phase.3 raises the lowered mask: the half mask's own place
MASK_UP_SCALE = (1.40, 1.36, 1.47)


def _ticks(s):
    return int(round(float(s) * 20))


class TobimaruTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.hero = build.load_hero(HID)
        cls.files, cls.b = build.build_files(HID)
        cls.own = cls.b.animations
        cls.visual = json.loads(cls.files[build.out_paths(HID)["visual"]])
        with open(FIXTURE) as f:
            cls.kit = json.load(f)
        cls.model = cls.b.model
        cls.sk = Skeleton.from_model(cls.model)
        cls.d = form_var(cls.model.env)

    def lookup(self, name):
        for b in (self.own, library.style("twin_blades"), library.core()):
            if name in b.by_name:
                return b.by_name[name]
        return None

    def cubes_of(self, bones):
        return [c for c in self.model.cubes if c.bone in bones]

    def world(self, clip, t, base=None):
        """The model's world transforms at clip time t (the clip over its base where it keys only some bones)."""
        ch = {}
        if base is not None:
            ch = {b: dict(v) for b, v in base.sample(0.0, self.d).items()}
        for b, v in clip.sample(t, self.d).items():
            ch.setdefault(b, {}).update(v)
        return self.sk.world(ch)

    # -------------------------------------------------------------- body, kit, frames, rules

    def test_one_body_for_good(self):
        """An adult man of ordinary size, slim build, drawn at 98% (SLICE_PLAN 3.6; the owner's one-body rule of
        HEROES_V2 3.6): no phase changes the body; he has no tail."""
        art = self.hero["art"]
        self.assertEqual((art["form"], art["base"], art["build"], art["scale"]), ("adult", "male", "slim", 98))
        self.assertEqual((self.visual["form"], self.visual["base"], self.visual["build"]), ("adult", "adult_m", "slim"))
        for ph in art.get("phases", []):
            self.assertFalse({"form", "base", "build"} & set(ph), "a phase changes the body")
        self.assertNotIn("tail_1", self.model.bones)

    def test_kit_is_the_fixtures(self):
        for k, v in self.kit.items():
            if k != "_comment":
                self.assertEqual(self.hero[k], v, k)

    def test_budgets(self):
        """Inside HEROES_V2 4.3's budgets (100 bones, 300 cubes, 130 cubes outside fine_ bones) and SLICE_PLAN 3.9's
        72 bones."""
        problems, g = assets.check_geometry(HID, self.files, self.visual)
        self.assertEqual(problems, [])
        self.assertLessEqual(len(g.order), 72)
        self.assertLessEqual(len(g.cubes), 300)
        self.assertLessEqual(validate.lod_cubes(g), 130)

    def test_move_frames_equal_the_kit(self):
        """Every move's clip and the ultimate's have the kit's wind-up, active and recovery to the tick (from the
        action's start, the 2-tick blend included): the release on a `hit`, the active part's last tick on a `cast`;
        Night Strikes (a combo of 4) has a `hit` per strike, 5 ticks apart (8, 13, 18, 23)."""
        timing = self.own.timing_json()["animations"]
        items = [("move." + m["id"], m) for m in self.kit["moves"]] + [("ultimate", self.kit["ultimate"])]
        for name, m in items:
            want = {k: _ticks(v) for k, v in m["frames"].items()}
            self.assertEqual(timing[name]["frame_ticks"], want, name)
            hits = [e["tick"] for e in timing[name]["events"] if e["type"] == "hit"]
            if m["form"] != "combo":
                self.assertEqual(hits, [want["windup"]], name)
        self.assertEqual([e["tick"] for e in timing["move.night_strikes"]["events"] if e["type"] == "hit"],
                         [8, 13, 18, 23])
        definition, _ = assets.definition_of(HID)
        files = dict(self.files, **library.core().files(), **library.style("twin_blades").files())
        self.assertEqual(assets.check_frames(definition, assets.Chain.of(self.visual, files)), [])
        self.assertEqual(self.visual["moves"], [m["id"] for m in self.kit["moves"]])

    def test_own_clips_pass_every_rule_on_every_base(self):
        """Every own clip passes the quality rules on all six bases; he escapes when a fight is lost (SLICE_PLAN 3.6),
        so he has an escape clip; no ultimate.loop."""
        self.assertEqual(quality.check_built(self.own, self.lookup, list(self.b.model.bones), own_file=True), [])
        self.assertEqual({c.name for c in self.own.clips}, OWN)

    def test_blades_clear_of_his_body(self):
        """The reversed short blade and the kunai clear of his body on every tick of his own clips."""
        self.assertTrue(grips.prop_cubes(self.model, "l"))   # the kunai is a prop of the left hand
        self.assertEqual(grips.animation_problems(self.hero, self.b, self.own, self.lookup, every=1), [])

    def test_arms_clear_of_his_head_and_masks_exactly(self):
        """With the exact overlap (grips.worst_overlap, C4: the sampled depth cannot see a thin band crossed), on every
        tick of his own clips: his arms (bracers and hands, and the blades while drawn) at most 0.5 px into his head;
        his forearms, hands and props at most 0.5 px into the half mask and the lowered mask, his upper arms at most
        1.0 px (the shoulder meets the band's side at the jaw, as in the core's own emote.wave, 0.83). The half mask
        is hidden in phase 3, so phase.3 and Shadow Dash (phase 3 only) are not measured against it; phase.3 holds
        the lowered band raised by scale in his hand, which the skeleton does not apply, and the idle quirks play out
        of a fight, so neither is measured against the lowered mask."""
        arm_bones = set(grips._subtree(self.model, ["arm_r", "arm_l"]))
        arms = [c for c in self.model.cubes if c.bone in arm_bones]
        head = [c for c in self.model.cubes if c.bone == "head" and c.part == "base"]
        mask = self.cubes_of({"mask", "fine_mask"})
        down = [c for c in self.model.cubes if "mask_down" in c.bone]
        self.assertTrue(head and mask and down)
        for clip in self.own.clips:
            if clip.name.startswith("sec."):
                continue
            bands = []
            if clip.name not in ("phase.3", "move.shadow_dash"):
                bands.append(("mask", mask))
            if clip.name != "phase.3" and not clip.name.startswith("personal."):
                bands.append(("lowered mask", down))
            for t, pose, drawn in grips.clip_poses(clip, self.lookup, self.d, 1):
                mine = arms if drawn else [c for c in arms if "weapon" not in c.bone]
                upper = [c for c in mine if c.bone.startswith("arm_")]
                lower = [c for c in mine if not c.bone.startswith("arm_")]
                world = self.sk.world(pose)
                checks = [("head", mine, head, 0.5)]
                for label, band in bands:
                    checks += [(label, lower, band, 0.5), (label, upper, band, 1.0)]
                for label, a, b, limit in checks:
                    v, k = grips.worst_overlap(world, a, b)
                    self.assertLessEqual(v, limit, (clip.name, round(t, 2), label, k))

    def test_followups_start_where_their_move_leaves_him(self):
        """Backstab starts on Shadow Step's pose at the end of its active part (where the move runner starts it) and
        Night Strikes on the ultimate's pose at its `cast` (within 2 degrees on every bone both key, the baked
        follow-through of the hair and sleeves aside)."""
        from anim.secondary import chain_bones
        baked = set(chain_bones())                 # the follow-through the bake adds (it answers each clip's motion)
        for parent, child in (("move.shadow_step", "move.backstab"), ("ultimate", "move.night_strikes")):
            p, c = self.own.by_name[parent], self.own.by_name[child]
            tim = self.own.timing_json()["animations"][parent]
            last = max(e["tick"] for e in tim["events"] if e["type"] in ("hit", "cast"))
            tp = (last + 1 - 2) * 0.05            # the runner starts the followup a tick after the last marker
            a, b = p.sample(tp, self.d), c.sample(0.0, self.d)
            for bone in set(a) & set(b):
                if "rotation" in a[bone] and "rotation" in b[bone] and bone != "face_ctrl" and bone not in baked:
                    off = max(abs(x - y) for x, y in zip(a[bone]["rotation"], b[bone]["rotation"]))
                    self.assertLess(off, 2.0, "%s > %s: %s %.1f" % (parent, child, bone, off))

    # -------------------------------------------------------------- the mask, the sleeve kunai

    def test_phase_3_pulls_the_mask_down(self):
        """Phase 3 hides the half mask and shows it pulled down round his neck (headwear/half_mask_down on p3_ bones,
        behind the face plane at rest, below the chin); phase.3 starts with it raised to the mask's own place and
        size and ends with it at rest."""
        from render import hero_previews as hp
        bones = self.visual["bones"]["phase"]
        down = [b for b in bones if b.startswith("p3_mask_down") or b.startswith("fine_p3_mask_down")]
        self.assertTrue(down)
        a = hp.assets(HID)
        hidden = {ph: set(a.hidden(phase=ph, drawn=False)) for ph in (1, 2, 3)}
        mask = {"mask", "fine_mask"}
        self.assertFalse(mask & hidden[1])
        self.assertTrue(mask <= hidden[3])
        self.assertTrue(set(down) <= hidden[2] and not set(down) & hidden[3])
        head_y = self.model.bones["head"].pivot[1]
        for c in self.cubes_of(set(down)):
            self.assertLessEqual(c.origin[1] + c.size[1], head_y + 1e-6, c.name)   # under the chin
            self.assertGreater(c.origin[2], -5.0 + 0.3, c.name)                     # behind the face plane
        clip = self.own.by_name["phase.3"]
        self.assertIn(("p3_mask_down", "position"), clip.tracks)
        self.assertIn(("p3_mask_down", "scale"), clip.tracks)
        pos, sc = clip.tracks[("p3_mask_down", "position")], clip.tracks[("p3_mask_down", "scale")]
        self.assertTrue(np.allclose(pos.sample(0.0), MASK_UP_POS, atol=1e-6))
        self.assertTrue(np.allclose(sc.sample(0.0), MASK_UP_SCALE, atol=1e-6))
        self.assertTrue(np.allclose(pos.sample(clip.length), (0, 0, 0), atol=1e-6))
        self.assertTrue(np.allclose(sc.sample(clip.length), (1, 1, 1), atol=1e-6))
        # raised, it covers where the mask's front sits (head-local z -5.75..-5.2, y -0.75..1.5)
        front = [c for c in self.model.cubes if c.bone == "p3_mask_down" and c.name.endswith("#front")][0]
        piv = np.array(self.model.bones["p3_mask_down"].pivot)
        lo = piv + (np.array(front.origin) - piv) * np.array(MASK_UP_SCALE) + np.array(MASK_UP_POS)
        self.assertLess(abs(lo[2] - (-5.75)), 0.4)

    def test_the_sleeve_kunai(self):
        """The spare kunai lies inside the left forearm at rest on every base (nothing shows), and the kunai flip
        slides it out point first until it is beyond the fingers, tosses it turning, and puts it back."""
        for base in ("chibi_m", "teen_m", "adult_m", "adult_f"):
            m = build.assemble({"id": "t", "art": {"base": base[:-2] and ("male" if base.endswith("_m")
                                                                         else "female"),
                                                   "form": base.split("_")[0], "parts": [
                                                       {"part": "accessories/sleeve_kunai"}]}})
            fa = [c for c in m.cubes if c.bone == "forearm_l"]
            lo = np.min([c.origin for c in fa], axis=0)
            hi = np.max([np.array(c.origin) + np.array(c.size) for c in fa], axis=0)
            for c in m.cubes:
                if c.bone == "sleeve_kunai":
                    self.assertTrue(np.all(np.array(c.origin) >= lo - 1e-6), (base, c.name))
                    self.assertTrue(np.all(np.array(c.origin) + np.array(c.size) <= hi + 1e-6), (base, c.name))
        clip = self.own.by_name["personal.3"]
        pos = clip.tracks[("sleeve_kunai", "position")]
        rot = clip.tracks[("sleeve_kunai", "rotation")]
        self.assertLess(min(pos.sample(t)[1] for t in (0.5, 0.7, 0.9)), -5.0)
        self.assertTrue(np.allclose(pos.sample(0.0), (0, 0, 0)) and np.allclose(pos.sample(clip.length), (0, 0, 0)))
        self.assertGreater(max(abs(rot.sample(t)[0]) for t in np.arange(0.7, 1.1, 0.05)), 150.0)
        self.assertTrue(np.allclose(rot.sample(clip.length), (0, 0, 0)))

    # -------------------------------------------------------------- sounds and faces

    def test_sound_markers(self):
        """His client-played sounds are markers in the clips their slots name (SOUND.md 4.7, 5): the client
        `release` of Kunai Fan, Backstab, Shadow Clones, Log Swap, Shadow Dash and Nightfall, one blade_swish per
        Night Strike, Shadow Dash's `end` (the kneel), the phases, the intro and the kunai twirl; the server's slots
        (wind-ups, impacts, Smoke Bomb's burst, the passive's puff) are never markers."""
        with open(os.path.join(ROOT, "herosrc", "sfx", HID + ".sfx.json")) as f:
            sfx = json.load(f)
        sounds = {}
        for c in self.own.clips:
            for e in c.events:
                if e.kind == "sound":
                    sounds.setdefault(c.name, []).append(e.value)
        pre = "factionclash:hero.%s." % HID
        for clip in sounds.values():
            for s in clip:
                self.assertTrue(s.startswith(pre) and s[len(pre):] in sfx["sounds"], s)
        hm = sfx["hero"]

        def plays(name):
            snd = sfx["sounds"][name]
            if "plays" in snd:
                return snd["plays"]
            return "client" if snd.get("kind") in ("voice", "emote", "swing", "cast", "foley", "quirk",
                                                   "loop") else "server"

        ult = self.kit["ultimate"]["id"]
        for mid, slots in hm["moves"].items():
            if mid == "basic":
                continue
            clip = "ultimate" if mid == ult else "move." + mid
            if "release" in slots:
                if plays(slots["release"]) == "client":
                    self.assertIn(pre + slots["release"], sounds.get(clip, []), mid)
                else:
                    self.assertNotIn(pre + slots["release"], sounds.get(clip, []), mid)
            if "end" in slots:
                self.assertIn(pre + slots["end"], sounds.get(clip, []), mid)
        self.assertEqual(sounds["move.night_strikes"].count(pre + "blade_swish"), 4)
        self.assertNotIn("move.smoke_bomb", sounds)            # its burst is the server's (heavy)
        self.assertNotIn("move.shadow_step", sounds)           # its puff is the server's wind-up
        self.assertIn(pre + hm["phases"]["2"], sounds["phase.2"])
        self.assertIn(pre + hm["phases"]["3"], sounds["phase.3"])
        self.assertIn(pre + hm["intro"], sounds["intro"])
        self.assertIn(pre + hm["quirks"]["personal.3"], sounds["personal.3"])
        server = {pre + s for m in hm["moves"].values() for k, s in m.items() if k in ("windup", "impact")}
        server -= {pre + hm["phases"]["2"]}                    # the hand seal is also phase 2's client slot
        server |= {pre + hm["passives"]["unseen"], pre + hm["quirks"]["invisible_step"]}
        for name, got in sounds.items():
            self.assertFalse(set(got) & server, name)

    def test_faces(self):
        """face_ctrl in every clip; his happy face is a rare faint smile (open eyes) and his angry one a silent glare
        (angry eyes, a level mouth); the moves leave the eyes to the mood but where Nightfall closes them over the
        seal."""
        for c in self.own.clips:
            self.assertIn(("face_ctrl", "position"), c.tracks, c.name)
        moods = self.visual["face"]["moods"]
        self.assertEqual((moods["happy"]["eyes"], moods["happy"]["mouth"]), (0, 1))
        self.assertEqual((moods["angry"]["eyes"], moods["angry"]["mouth"]), (4, 0))
        for m in self.kit["moves"]:
            tr = self.own.by_name["move." + m["id"]].tracks[("face_ctrl", "position")]
            self.assertTrue(all(k.v[0] == 0 for k in tr.keys), m["id"])
        ult = self.own.by_name["ultimate"].tracks[("face_ctrl", "position")]
        self.assertEqual(ult.sample(0.8)[0], 3.0)             # eyes closed (frame 2, +1) over the seal

    # -------------------------------------------------------------- previews

    def test_locomotion_follows_his_traits(self):
        """An acrobat III and climber II: the acrobat's set (Natsuho's) and, a climber II, the climb down; a climber I
        (Natsuho) has no climb down."""
        from render import hero_previews as hp

        class A:
            def __init__(self, mob):
                self.hero = {"mobility": mob}
                self.visual = {"base": "adult_m"}

        mine = [n for s in hp.loco_segments(A(self.hero["mobility"])) for n, _ in s.items]
        self.assertEqual(mine[-2:], ["move.climb_idle", "move.climb_down"])
        self.assertIn("move.wall_kick", mine)
        nat = {"primary": {"trait": "acrobat", "tier": 3}, "secondary": {"trait": "climber", "tier": 1}}
        theirs = [n for s in hp.loco_segments(A(nat)) for n, _ in s.items]
        self.assertNotIn("move.climb_down", theirs)
        self.assertEqual(mine[:len(theirs)], theirs)

    def test_previews_draw_him_in_his_own_phases(self):
        """Shadow Clones and Log Swap are drawn in phase 2, Shadow Dash and his last stand in phase 3; Backstab and
        Night Strikes follow their moves; his captions name his phase looks."""
        from render import hero_previews as hp
        a = hp.assets(HID)
        self.assertEqual(hp.phase_of_clip(a, "move.shadow_clones"), 2)
        self.assertEqual(hp.phase_of_clip(a, "move.log_swap"), 2)
        self.assertEqual(hp.phase_of_clip(a, "move.shadow_dash"), 3)
        self.assertEqual(hp.phase_of_clip(a, "last_stand"), 3)
        self.assertEqual(hp.followup_only(a, [{"move": "backstab"}, {"move": "night_strikes"}]),
                         ["backstab", "night_strikes"])
        self.assertIn("mask", hp.captions(a)["phase.3"])

    def test_the_lineup_takes_him(self):
        from render import hero_previews as hp
        ids = hp.lineup_ids()
        self.assertIn(HID, ids)
        self.assertEqual(ids[-1], "test_rig")


if __name__ == "__main__":
    unittest.main()
