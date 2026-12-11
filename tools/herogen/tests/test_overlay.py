"""Art pass B, step 5 (docs/heroes-v2/notes/artpass-ae.md section 3): the emote symbol overlay (overlay.py,
herosrc/overlay/emote_symbols.json, staged in tools/herogen/staging/overlay/).

Tests 1-6 of 3.8 by number in the names, then the as-built ones: the geometry shows each cell's picture (the preview
renderer, and GeckoLib's own UV mapping through test_geckolib's port), every symbol's bottom centre at the origin,
the texture's swatches, the phase rule against render/scene.py's, the placement (size, anchor, the turn to the
camera), the write path never reaching src/, and `herogen overlay --check` without the previews. Nothing here writes
a file.
"""
import copy
import json
import os
import types
import unittest
from unittest import mock

import numpy as np

from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import cli
import face
import madeset
import overlay
from geo import GeoModel
from render import raster
from test_geckolib import gecko_quads, gecko_uvs, point_at_uv, unbake
from util import HerogenError, ROOT, load_json

# The crown (3.4) of the 18 made ids in each of their phases, px above the head pivot (built in memory; the twelve of
# herosrc/heroes give the same from their committed files). The hair top of section 0 is crown - 10 where nothing
# but hair rises above it (2.82; Rowan 3.84; Wren's ahoge 6.13); ears, hats and horns set the others. Ilsabet's and
# Kagenori's phase-2 hats raise theirs.
MADE_CROWNS = {
    "_fallback": {1: 12.8229},
    "ambrose_nettlewick": {1: 20.9938, 2: 20.9938, 3: 20.9938},
    "benika_akagane": {1: 18.9990, 2: 18.9990, 3: 18.9990},
    "hinae_shirasuzu": {1: 12.8229, 2: 12.8229, 3: 12.8229},
    "ilsabet_frostmere": {1: 12.8229, 2: 14.1000, 3: 14.1000},
    "kagenori_tsurumine": {1: 12.8229, 2: 17.2993, 3: 17.2993},
    "natsuho_komezaki": {1: 19.1214, 2: 19.1214, 3: 19.1214},
    "style_garrick": {1: 12.8229},
    "style_maren": {1: 12.8229},
    "style_rowan": {1: 13.8371},
    "style_tansy": {1: 17.8685},
    "style_tobin": {1: 15.7770},
    "style_wren": {1: 16.1323},
    "test_rig": {1: 17.8685, 2: 17.8685},
    "the_ender_dragon": {1: 14.7506, 2: 14.7506, 3: 14.7506},
    "the_wither": {1: 14.5476, 2: 14.5476, 3: 14.5476},
    "tobimaru_usugumo": {1: 12.8229, 2: 12.8229, 3: 12.8229},
    "yugen_kagaribi": {1: 20.7537, 2: 20.7537, 3: 20.7537},
}
UV1 = {"north": {"uv": [0, 0], "uv_size": [1, 1]}}


def synth(bones, phase=None, phases=None, artifacts=None):
    """A synthetic hero: a GeoModel of `bones` ([name, parent, pivot, rotation or None, [cube dicts]]) under a head
    at y 30 whose 10 px cube tops out at 40 (crown 10), and its visual dict."""
    out = [{"name": "root", "pivot": [0, 0, 0]},
           {"name": "neck", "parent": "root", "pivot": [0, 28, 0]},
           {"name": "head", "parent": "neck", "pivot": [0, 30, 0],
            "cubes": [{"origin": [-5, 30, -5], "size": [10, 10, 10], "uv": UV1}]}]
    for name, parent, pivot, rotation, cubes in bones:
        b = {"name": name, "parent": parent, "pivot": pivot}
        if rotation:
            b["rotation"] = rotation
        if cubes:
            b["cubes"] = [dict(c, uv=UV1) for c in cubes]
        out.append(b)
    geo = GeoModel({"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.t", "texture_width": 16, "texture_height": 16}, "bones": out}]})
    visual = {"bones": {"phase": phase or {}, **({"artifacts": artifacts} if artifacts else {})},
              "phases": phases or []}
    return geo, visual


def tall(top, x=0.0):
    """A 1 x 1 cube on the head's axis reaching up to y `top`."""
    return {"origin": [x - 0.5, 40, -0.5], "size": [1, top - 40, 1]}


class OverlayTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.src = overlay.load_source()
        cls.files = overlay.build_overlay()
        cls.geo, cls.tex, cls.map = overlay.outputs(cls.files)

    # ---------------------------------------------------------------- 3.8 tests 1-6

    def test_1_every_map_name_is_a_known_mood_or_emote_clip(self):
        clips = set(load_json(os.path.join(ROOT, "herosrc", "anim", "core", "emotes.json"))["animations"])
        moods = set(face.MOODS)
        self.assertTrue(clips and moods)
        names = {s["name"] for s in self.map["symbols"]}
        for name, e in self.map["map"].items():
            self.assertIn(e["symbol"], names, name)
            if e["show"] == "clip":
                self.assertIn(name, clips, "%s is shown while a clip plays: it must be an emote clip" % name)
            else:
                self.assertIn(e["show"], ("entry", "while"), name)
                self.assertIn(name, moods, "%s is shown for a mood: it must be a mood" % name)
                self.assertEqual("seconds" in e, e["show"] == "entry", name)
        # every clip and mood is decided: shown (the map) or not (not_shown, 3.1), never both
        self.assertEqual(set(self.map["map"]) | set(self.map["not_shown"]), clips | moods)
        self.assertFalse(set(self.map["map"]) & set(self.map["not_shown"]))
        self.assertEqual(sorted(self.map["priority"]), sorted(overlay.SHOW_MODES))
        self.assertEqual(overlay.problems(files=self.files), [])

    def test_2_each_symbol_has_at_most_9_cubes_in_its_cell_and_64_in_all(self):
        total = 0
        for i, s in enumerate(self.src["symbols"]):
            self.assertLessEqual(len(s["cubes"]), overlay.MAX_CUBES_SYMBOL, s["name"])
            total += len(s["cubes"])
            for x, y, w, h in s["cubes"]:
                self.assertTrue(0 <= x and 0 <= y and x + w <= overlay.CELL and y + h <= overlay.CELL,
                                "%s: cube %s leaves its cell" % (s["name"], [x, y, w, h]))
            # the cubes cover exactly the drawn pixels, once each (no gap, no overlap, nothing over an empty pixel)
            cov = overlay.covered(s)
            self.assertEqual(set(cov), overlay.drawn(s), s["name"])
            self.assertEqual(set(cov.values()), {1}, s["name"])
            # in the built geometry: 1 px deep, no rotation, the picture's rectangle inside the symbol's own cell
            cubes = [c for c in self.geo.cubes if c.bone == overlay.BONE_PREFIX + s["name"]]
            self.assertEqual(len(cubes), len(s["cubes"]))
            for c in cubes:
                self.assertEqual(c.size[2], 1)
                self.assertIsNone(c.rotation)
                u, v, w, h = c.uv["north"]
                self.assertTrue(8 * i <= u and u + w <= 8 * i + 8 and 0 <= v and v + h <= 8, (s["name"], c.uv))
        self.assertLessEqual(total, overlay.MAX_CUBES)
        self.assertEqual(total, len(self.geo.cubes))
        self.assertLessEqual(len(self.src["symbols"]) * overlay.CELL, overlay.TEX_W)

    def test_3_hidden_by_default_covers_every_sym_bone(self):
        bones = [b for b in self.geo.order if b.startswith(overlay.BONE_PREFIX)]
        self.assertEqual(len(bones), len(self.src["symbols"]))
        listed = self.map["hidden_by_default"]
        for b in bones:
            self.assertIn(b, listed, "%s would show on every hero" % b)
        self.assertTrue(set(listed) <= set(self.geo.order))
        self.assertNotIn(overlay.ROOT_BONE, listed)
        self.assertEqual([self.geo.parent(b) for b in bones], [overlay.ROOT_BONE] * len(bones))

    def test_4_crown_of_the_made_ids_in_each_phase(self):
        got = overlay.made_crowns()
        self.assertEqual(sorted(got), sorted(madeset.MADE_IDS))
        for hid, want in MADE_CROWNS.items():
            self.assertEqual(sorted(got[hid]), sorted(want), hid)
            for p, v in want.items():
                self.assertAlmostEqual(got[hid][p], v, delta=0.01, msg="%s phase %d" % (hid, p))
        # the committed files of herosrc/heroes give the same (Java computes it from the baked geometry)
        for hid in build.hero_ids():
            self.assertEqual(overlay.crowns(*overlay.committed_model(hid)), got[hid], hid)

    def test_4_crown_counts_a_rotated_corner(self):
        """A 2 px cube turned 45 degrees about z on its centre rises sqrt(2) above its centre, not 1."""
        spike = {"origin": [-1, 40, -1], "size": [2, 2, 2], "rotation": [0, 0, 45], "pivot": [0, 41, 0]}
        geo, vis = synth([("spike", "head", [0, 40, 0], None, [spike])])
        self.assertAlmostEqual(overlay.crown(geo, vis), 11 + 2 ** 0.5, places=9)
        # a bone's bind rotation below the head turns its cubes too: a 4 px bar lying along x on the bone's pivot,
        # stood up by 90 degrees (2 px above the pivot either way round), not 1 px as it lies
        bar = {"origin": [-2, 40, -0.5], "size": [4, 1, 1]}
        geo, vis = synth([("arm", "head", [0, 40, 0], [0, 0, 90], [bar])])
        self.assertAlmostEqual(overlay.crown(geo, vis), 12.0, places=9)
        geo, vis = synth([("arm", "head", [0, 40, 0], None, [bar])])
        self.assertAlmostEqual(overlay.crown(geo, vis), 11.0, places=9)

    def test_4_crown_follows_the_phase_rule(self):
        """A p2_ cube counts only from phase 2, a p1_ cube only in phase 1; a pN_ bone the file does not list follows
        its name; each phase look's hide list hides a bone and its children from that phase on."""
        geo, vis = synth([("p2_horn", "head", [0, 40, 0], None, [tall(46)]),
                          ("p1_bow", "head", [0, 40, 0], None, [tall(44, 2)]),
                          ("p3_crest", "head", [0, 40, 0], None, [tall(48, -2)])],
                         phase={"p2_horn": 2, "p1_bow": 1})
        self.assertEqual(overlay.phases_of(geo, vis), [1, 2, 3])
        self.assertEqual(overlay.crowns(geo, vis), {1: 4.0 + 10, 2: 6.0 + 10, 3: 8.0 + 10})
        geo, vis = synth([("hat", "head", [0, 40, 0], None, [tall(45)]),
                          ("plume", "hat", [0, 45, 0], None, [tall(47)])],
                         phases=[{"phase": 2, "show": [], "hide": ["hat"]}])
        self.assertEqual(overlay.crowns(geo, vis), {1: 17.0, 2: 10.0})
        geo, vis = synth([("p2_hat", "head", [0, 40, 0], None, [tall(45)])], phase={"p2_hat": 2},
                         phases=[{"phase": 2, "show": [], "hide": []}, {"phase": 3, "show": [], "hide": ["p2_hat"]}])
        self.assertEqual(overlay.crowns(geo, vis), {1: 10.0, 2: 15.0, 3: 10.0})

    def test_4_crown_leaves_out_artifacts_and_what_is_not_on_the_head(self):
        geo, vis = synth([("artifact_star", "head", [0, 40, 0], None, [tall(50)]),
                          ("relic", "head", [0, 40, 0], None, [tall(49)]),
                          ("relic_gem", "relic", [0, 49, 0], None, [tall(52)]),
                          ("banner", "neck", [0, 28, 0], None, [tall(60)])],
                         artifacts={"star": ["artifact_star"], "relic": ["relic"]})
        self.assertEqual(overlay.crown(geo, vis), 10.0)

    def test_4_crown_is_measured_in_the_head_frame_with_inflate(self):
        """The head's own rotation and its ancestors' are left out (the symbol ignores head pitch and roll); a cube's
        inflate counts, as it is drawn."""
        geo, vis = synth([("cap", "head", [0, 40, 0], None, [{"origin": [-1, 40, -1], "size": [2, 1, 2],
                                                               "inflate": 0.25}])])
        self.assertAlmostEqual(overlay.crown(geo, vis), 11.25, places=9)
        geo.bones["neck"]["rotation"] = [0, 0, 40]
        geo.bones["head"]["rotation"] = [25, 0, 0]
        self.assertAlmostEqual(overlay.crown(geo, vis), 11.25, places=9)

    def test_5_out_dir_is_outside_src(self):
        for p in [overlay.OUT_DIR] + list(overlay.out_paths().values()):
            self.assertFalse(artpass.under_src(p), p)
            self.assertFalse(p.replace("\\", "/").startswith("src/"), p)
        self.assertFalse(artpass.under_src(overlay.PREVIEW_DIR))

    def test_6_two_builds_are_byte_identical_and_match_the_staged_files(self):
        self.assertEqual(overlay.build_overlay(), self.files)
        self.assertEqual(overlay.stale(self.files), [])

    # ---------------------------------------------------------------- as built

    def test_the_front_shows_each_cell_and_the_back_its_mirror(self):
        """An orthographic render at 1 screen pixel per pixel from the front (yaw 0: the north faces) shows exactly
        the symbol's cell, the right way round; from behind, each texel on the same spot (mirrored)."""
        for i, s in enumerate(self.src["symbols"]):
            x0, y0, x1, y1 = overlay.bbox(s)
            for yaw in (0.0, 180.0):
                view = raster.View(yaw, 0.0, 1)
                hidden = overlay.hidden_but(self.geo, s["name"])
                fr = raster.render(self.geo, self.tex, view, hidden=hidden, pad=0, frame=True)
                self.assertEqual(fr.ids.shape, (y1 - y0, x1 - x0), s["name"])
                for py in range(y1 - y0):
                    for px in range(x1 - x0):
                        cx = x0 + px if yaw == 0.0 else x1 - 1 - px
                        drawn = s["pixels"][y0 + py][cx] != "."
                        self.assertEqual(fr.ids[py, px] >= 0, drawn, (s["name"], yaw, px, py))
                        if drawn:
                            self.assertEqual(tuple(fr.texels[py, px]), (8 * i + cx, y0 + py), (s["name"], yaw))
                            self.assertEqual(fr.quads[fr.ids[py, px]].face, "north" if yaw == 0.0 else "south")

    def test_geckolib_puts_each_texel_on_the_same_spot_of_both_faces(self):
        """Through test_geckolib's port of GeckoLib 4.9.3 (per-face UV, the south face's negative width): every texel
        centre of a north face lands where the picture puts it, and the south face puts the same texel behind it."""
        for i, s in enumerate(self.src["symbols"]):
            x0, _, x1, y1 = overlay.bbox(s)
            cx = (x0 + x1) / 2.0
            for c in (c for c in self.geo.cubes if c.bone == overlay.BONE_PREFIX + s["name"]):
                quads = gecko_quads(c.origin, c.size)
                for face, z in (("north", -0.5), ("south", 0.5)):
                    uv, size = c.raw_uv[face]
                    verts = [unbake(p) for p in quads[face]]
                    uvs = gecko_uvs(uv, size)
                    u, v, w, h = c.uv["north"]
                    for j in range(h):
                        for k in range(w):
                            tu, tv = u + k + 0.5, v + j + 0.5
                            got = point_at_uv(verts, uvs, tu, tv)
                            want = (tu - 8 * i - cx, y1 - tv, z)
                            np.testing.assert_allclose(got, want, atol=1e-9, err_msg="%s %s" % (s["name"], face))
                for face in ("east", "west", "up", "down"):
                    u, v, w, h = c.uv[face]
                    self.assertEqual((u, min(v, v + h), abs(w), abs(h)), (8 * i, overlay.DARK_ROW, 1, 1))

    def test_every_symbol_stands_on_the_origin(self):
        """Every pivot at (0, 0, 0) and every symbol's cubes with their bottom centre there, so one anchor serves
        all eight."""
        for b in self.geo.order:
            self.assertEqual(self.geo.bones[b]["pivot"], [0, 0, 0], b)
        for s in self.src["symbols"]:
            cubes = [c for c in self.geo.cubes if c.bone == overlay.BONE_PREFIX + s["name"]]
            lo = min(c.origin[0] for c in cubes)
            hi = max(c.origin[0] + c.size[0] for c in cubes)
            self.assertAlmostEqual(lo + hi, 0.0, msg=s["name"])
            self.assertEqual(min(c.origin[1] for c in cubes), 0, s["name"])
            self.assertEqual({(c.origin[2], c.size[2]) for c in cubes}, {(-0.5, 1)}, s["name"])

    def test_texture_layout(self):
        self.assertEqual(self.tex.shape, (overlay.TEX_H, overlay.TEX_W, 4))
        used = np.zeros(self.tex.shape[:2], dtype=bool)
        for i, s in enumerate(self.src["symbols"]):
            colour, dark = overlay.colours(s)
            self.assertEqual(colour, tuple(int(c) for c in bytes.fromhex(s["color"][1:])), s["name"])
            self.assertEqual(tuple(self.tex[overlay.SWATCH_ROW, 8 * i]), colour + (255,))
            self.assertEqual(tuple(self.tex[overlay.DARK_ROW, 8 * i]), dark + (255,))
            self.assertLess(sum(dark), sum(colour), s["name"])
            used[overlay.SWATCH_ROW, 8 * i] = used[overlay.DARK_ROW, 8 * i] = True
            for y, row in enumerate(s["pixels"]):
                for x, ch in enumerate(row):
                    want = {".": (0, 0, 0, 0), "#": colour + (255,), "o": dark + (255,)}[ch]
                    self.assertEqual(tuple(self.tex[y, 8 * i + x]), want, (s["name"], x, y))
                    used[y, 8 * i + x] = True
        self.assertFalse(self.tex[~used].any(), "nothing outside the cells and swatches")

    def test_phase_rule_matches_the_preview_renderer(self):
        """overlay.phase_hidden is render/scene.py's phase rule (HeroModel.plan) for the made heroes with phases."""
        from render.scene import HeroAssets
        for hid in build.hero_ids():
            geo, vis = overlay.committed_model(hid)
            ns = types.SimpleNamespace(visual=vis, carrier_is_weapon=lambda: False)
            ns.bones = lambda group, v=vis: v["bones"].get(group, [])
            other = set(ns.bones("mount")) | set(ns.bones("weapon_drawn"))
            for p in overlay.phases_of(geo, vis):
                scene = set(HeroAssets.hidden(ns, p)) - other
                self.assertEqual(set(overlay.phase_hidden(geo, vis, p)) - other, scene, (hid, p))

    def test_placement(self):
        pl = self.src["placement"]
        self.assertEqual(pl, self.map["placement"])
        self.assertAlmostEqual(overlay.size_factor({"render_scale": 0.56, "scale": 1.0}, pl), 1.25)
        self.assertAlmostEqual(overlay.size_factor({"render_scale": 0.56, "scale": 1.04}, pl), 1.25)
        # the 8 px cell is clamped to 0.3-0.8 blocks: a tiny or a huge hero keeps a readable symbol
        tiny = {"render_scale": 0.56, "scale": 0.5}
        self.assertAlmostEqual(8 * overlay.size_factor(tiny, pl) * 0.56 * 0.5 / 16, 0.3)
        huge = {"render_scale": 0.56, "scale": 3.0}
        self.assertAlmostEqual(8 * overlay.size_factor(huge, pl) * 0.56 * 3.0 / 16, 0.8)
        geo, vis = synth([])
        for yaw in (0.0, -34.0, 90.0, 180.0):
            at = overlay.anchor(geo, None, 10.0, yaw, pl)
            # crown + 2 px above the head pivot, 5 px to the camera's right (screen right is view -x)
            v = raster.View(yaw, 0.0, 1).to_view(np.array([at, raster.to_render([0, 30, 0])]))
            self.assertAlmostEqual(at[1], 30 + 10 + 2)
            self.assertAlmostEqual(v[1][0] - v[0][0], 5.0)
            self.assertAlmostEqual(v[0][2], v[1][2])
            # the pose turns the picture (north, file -z) to face the camera
            xf = raster.bone_transforms(self.geo, overlay.symbol_pose(at, yaw, 1.25))
            a, _ = xf[overlay.ROOT_BONE]
            n = raster.View(yaw, 0.0, 1).matrix @ (a @ raster.to_render([0, 0, -1]))
            np.testing.assert_allclose(n / np.linalg.norm(n), [0, 0, -1], atol=1e-9)
            np.testing.assert_allclose(xf[overlay.ROOT_BONE][1], at, atol=1e-9)

    def test_writing_never_reaches_src(self):
        """With the outputs pointed at src/ the rules refuse and write_all writes nothing (its sink, build.write_files,
        is stubbed here, so even a broken rule cannot write; test_artpass covers the sink's own lock)."""
        with mock.patch.object(overlay, "OUT_DIR", "src/main/resources/assets/factionclash"), \
                mock.patch.object(build, "write_files", side_effect=AssertionError("written")) as w:
            self.assertTrue(any("under src/" in p for p in overlay.problems()))
            with self.assertRaises(HerogenError):
                overlay.write_all(previews=False)
            w.assert_not_called()

    def test_problems_name_what_is_wrong(self):
        src = copy.deepcopy(self.src)
        src["map"]["emote.angery"] = {"symbol": "anger", "show": "clip"}
        src["map"]["calm"] = {"symbol": "zzz", "show": "while"}
        src["symbols"][0]["cubes"].append([7, 7, 1, 1])
        found = "\n".join(overlay.problems(src, self.files))
        self.assertIn("map emote.angery: not a clip", found)
        self.assertIn("not_shown calm: also in the map", found)
        self.assertIn("symbol anger: cubes over empty pixels", found)
        bad = copy.deepcopy(self.src)
        bad["symbols"][2]["cubes"] = [[x + 2, y, w, h] for x, y, w, h in bad["symbols"][2]["cubes"]]
        self.assertIn("symbol question: cube [7, 1, 2, 2] leaves its 8 x 8 cell",
                      "\n".join(overlay.problems(bad, self.files)))

    def test_load_source_refuses_a_malformed_file(self):
        import tempfile
        raw = load_json(overlay.SOURCE)
        for change in (lambda d: d["symbols"][0]["pixels"].append("........"),
                       lambda d: d["symbols"][1].update(color="grey"),
                       lambda d: d["symbols"][2]["cubes"].append([1, 1, 0, 1]),
                       lambda d: d["placement"].pop("right_px"),
                       lambda d: d["symbols"][3].update(name="anger")):
            d = copy.deepcopy(raw)
            change(d)
            with tempfile.TemporaryDirectory() as tmp:
                path = os.path.join(tmp, "s.json")
                with open(path, "w") as f:
                    json.dump(d, f)
                with self.assertRaises(HerogenError):
                    overlay.load_source(path)

    def test_cli_check_without_previews(self):
        with mock.patch("builtins.print"):
            self.assertEqual(cli.main(["overlay", "--check", "--no-previews"]), 0)


if __name__ == "__main__":
    unittest.main()
