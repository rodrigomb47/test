"""Art pass A-E: the made set keeps its art (docs/heroes-v2/notes/artpass-ae.md 1.5, tests 1-5; owner, 2026-12-02:
"no need to rework the heroes already made").

Fast checks against the golden tests/golden/artpass_baseline.json (written by frozen.py --record). The full proof, a
fresh build of all 18 made ids and the libraries, is `herogen frozen` (or `python3 tools/herogen/frozen.py`; minutes);
here only `_fallback` is built, as a canary for the assembler and painter path.
"""
import hashlib
import os
import unittest

from helpers import HEROGEN  # noqa: F401  (puts tools/herogen on sys.path)

import artpass
import build
import frozen
import madeset
from util import ROOT, load_json

# The pin, written here and not imported: sha256 of the 18 made ids, sorted and joined by newlines. Growing the list
# needs edits to madeset.py, the golden and this file, which no art pass step may make (artpass-ae.md 1.5).
MADE_IDS_SHA256 = "eac688d6c6889cb187b6cf546f3d092fd2500917c13cf3f38dc3035c942a47a1"


def sha256_file(path):
    with open(os.path.join(ROOT, path), "rb") as f:
        return hashlib.sha256(f.read()).hexdigest()


def changed(recorded):
    """Recorded {path: sha256} entries that are missing or differ on disk."""
    out = []
    for path, sha in sorted(recorded.items()):
        if not os.path.exists(os.path.join(ROOT, path)):
            out.append("%s: missing" % path)
        elif sha256_file(path) != sha:
            out.append("%s: changed" % path)
    return out


def source_path(hero_id):
    return os.path.relpath(build.hero_path(hero_id), ROOT).replace(os.sep, "/")


class ArtpassFrozenTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.golden = frozen.load_golden()

    def test_1_made_sources_unchanged(self):
        inputs = self.golden["inputs"]
        for d in frozen.INPUT_DIRS:
            self.assertTrue(any(p.startswith(d + "/") for p in inputs), "the golden records nothing under " + d)
        for hid in madeset.MADE_IDS:
            self.assertIn(source_path(hid), inputs)
        self.assertEqual([], changed(inputs), "a file the made heroes build from changed (artpass-ae.md 1.4)")

    def test_2_committed_previews_unchanged(self):
        previews = self.golden["previews"]
        for d in frozen.PREVIEW_DIRS:
            self.assertTrue(any(p.startswith(d + "/") for p in previews), "the golden records nothing under " + d)
        self.assertIn("docs/heroes-v2/previews/heroes/lineup.png", previews)
        self.assertEqual([], changed(previews), "a committed preview was regenerated (artpass-ae.md 1.4)")

    def test_3_no_made_source_opts_in(self):
        for hid in madeset.MADE_IDS:
            hero = load_json(build.hero_path(hid))
            self.assertFalse("artpass" in hero.get("art", {}),
                             "%s is a made hero; it keeps its art: remove art.artpass" % hid)

    def test_4_fallback_builds_to_golden(self):
        files, _ = build.build_files("_fallback")
        outputs = self.golden["outputs"]
        own = sorted(build.out_paths("_fallback").values())
        self.assertEqual([], sorted(set(files) - set(own)))
        built = [p for p in own if p in outputs]
        self.assertGreaterEqual(len(built), 3)
        for path in own:
            self.assertEqual(path in files, path in outputs, path)
            if path in files:
                self.assertEqual(outputs[path], frozen.output_sha256(path, files[path]), path)

    def test_4b_golden_covers_the_made_set(self):
        outputs = self.golden["outputs"]
        for hid in madeset.MADE_IDS:
            paths = build.out_paths(hid)
            for key in ("geo", "texture", "visual", "animation", "timing"):
                self.assertIn(paths[key], outputs, "%s: no %s in the golden" % (hid, key))
        self.assertTrue(any(p.endswith("/_core.animation.json") for p in outputs), "no _core library in the golden")

    def test_5_pin(self):
        ids = madeset.MADE_IDS
        self.assertEqual(18, len(ids))
        self.assertEqual(18, len(set(ids)))
        self.assertEqual(MADE_IDS_SHA256, hashlib.sha256("\n".join(sorted(ids)).encode("utf-8")).hexdigest())
        self.assertEqual(MADE_IDS_SHA256, madeset.MADE_IDS_SHA256)
        self.assertEqual(sorted(ids), self.golden["ids"])
        # step 0b: the rule's grandfathered set is exactly the pin (artpass-ae.md 1.5 test 5 and 4)
        self.assertEqual(frozenset(ids), artpass.GRANDFATHERED)
        self.assertEqual([], artpass.check_grandfathered())


if __name__ == "__main__":
    unittest.main()
