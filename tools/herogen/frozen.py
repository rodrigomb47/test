"""Art pass A-E: the golden of the made set (docs/heroes-v2/notes/artpass-ae.md 1.5).

The owner's decision (2026-12-02): "no need to rework the heroes already made". The 18 made ids (madeset.MADE_IDS)
must keep building byte for byte while the art pass adds options for new heroes. The golden
(tests/golden/artpass_baseline.json) records, at one commit:

  ids       the 18 made ids
  inputs    {path: sha256 of the bytes} of every file under herosrc/heroes, style, parts, bases, rig and anim
  outputs   {path: sha256} of build.build_files(id) for each made id and of build.library_files() (_core and the
            _style_* libraries with their timing files)
  previews  {path: sha256 of the bytes} of every file under docs/heroes-v2/previews/{style,parts,anim,heroes,render}

Built PNGs are hashed on their decoded RGBA pixels (with the size), every other output on its bytes: PNG bytes depend
on the Pillow and zlib versions (artgen.md, G1), pixels do not.

  python3 tools/herogen/frozen.py             verify: [problems], none when the made set is unchanged (minutes: it
                                              builds the 18 ids and the libraries)
  python3 tools/herogen/frozen.py --record    write the golden; refused when it exists, unless --force

Only the lead, or an agent the lead names for it, re-records with --force, in a commit of its own whose message says
why (a decision of the owner or the lead that a made hero may change). The pin never ends by itself.

`build` is imported inside the functions only, never at the top: `build` imports `artpass` (from step 0b), and the
Java unit suite loads that chain (artpass-ae.md 1.2 and 6.0).
"""
import argparse
import hashlib
import io
import json
import os
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
if HERE not in sys.path:
    sys.path.insert(0, HERE)

import madeset  # noqa: E402  (a leaf module)
from util import ROOT, dumps_json, write_text  # noqa: E402  (util imports nothing of herogen)

GOLDEN = os.path.join(HERE, "tests", "golden", "artpass_baseline.json")

# What hero art builds from (not herosrc/sfx or herosrc/artifacts: the sound and icon rounds own those).
INPUT_DIRS = ("herosrc/heroes", "herosrc/style", "herosrc/parts", "herosrc/bases", "herosrc/rig", "herosrc/anim")
# The committed previews of the made set (not game/, sound/ or artifacts/: other rounds write those).
PREVIEW_DIRS = tuple("docs/heroes-v2/previews/" + d for d in ("style", "parts", "anim", "heroes", "render"))
# The art tree that must be committed and clean when the golden is recorded.
ART_TREE = ("herosrc", "tools/herogen", "docs/heroes-v2/previews")

ABOUT = ("Art pass A-E golden (docs/heroes-v2/notes/artpass-ae.md 1.5): what the 18 made ids build and the files they "
         "build from. Written by tools/herogen/frozen.py --record; checked by frozen.py (verify) and "
         "tests/test_artpass_frozen.py. Never edit by hand; only the lead re-records (--force).")


class FrozenError(Exception):
    """A golden that cannot be recorded or read."""


# ------------------------------------------------------------------ hashing

def ids_sha256(ids):
    """sha256 of the sorted ids joined by newlines (the pin, artpass-ae.md 1.5 test 5)."""
    return hashlib.sha256("\n".join(sorted(ids)).encode("utf-8")).hexdigest()


def files_under(dirs, root=ROOT):
    """Sorted repository-relative paths (with /) of every file under the given folders."""
    out = []
    for d in dirs:
        for dirpath, dirnames, filenames in os.walk(os.path.join(root, d)):
            dirnames[:] = [n for n in dirnames if n != "__pycache__"]
            for name in filenames:
                out.append(os.path.relpath(os.path.join(dirpath, name), root).replace(os.sep, "/"))
    return sorted(out)


def file_sha256(path, root=ROOT):
    with open(os.path.join(root, path), "rb") as f:
        return hashlib.sha256(f.read()).hexdigest()


def hash_files(dirs, root=ROOT):
    return {p: file_sha256(p, root) for p in files_under(dirs, root)}


def output_sha256(path, data):
    """A built file's hash: PNGs on their decoded RGBA pixels and size, everything else on its bytes."""
    if path.endswith(".png"):
        from PIL import Image
        with Image.open(io.BytesIO(data)) as img:
            rgba = img.convert("RGBA")
            head = ("RGBA %d %d\n" % rgba.size).encode("ascii")
            return hashlib.sha256(head + rgba.tobytes()).hexdigest()
    return hashlib.sha256(data).hexdigest()


def hash_outputs(files):
    return {p: output_sha256(p, data) for p, data in sorted(files.items())}


# ------------------------------------------------------------------ the tree

def source_ids():
    import build
    return build.hero_ids() + build.style_ids()


def _git(args, root=ROOT):
    try:
        r = subprocess.run(["git"] + args, cwd=root, capture_output=True, text=True, check=False)
    except OSError as e:
        raise FrozenError("git is not available: %s" % e)
    if r.returncode != 0:
        raise FrozenError("git %s failed: %s" % (" ".join(args), r.stderr.strip()))
    return r.stdout


def head_commit(root=ROOT):
    return _git(["rev-parse", "HEAD"], root).strip()


def uncommitted(root=ROOT):
    """Changes the golden must not be recorded over: edits to tracked files of the art tree (sources, herogen code,
    previews) and any file not committed under the folders the golden hashes."""
    lines = _git(["status", "--short", "--untracked-files=no", "--"] + list(ART_TREE), root).splitlines()
    lines += _git(["status", "--short", "--untracked-files=all", "--"] + list(INPUT_DIRS + PREVIEW_DIRS),
                  root).splitlines()
    return sorted(set(l for l in lines if l.strip()))


def pin_problems(ids):
    """The source ids against the pinned list."""
    problems = []
    if ids_sha256(madeset.MADE_IDS) != madeset.MADE_IDS_SHA256:
        problems.append("madeset.MADE_IDS does not match madeset.MADE_IDS_SHA256 (the 18-id pin)")
    added = sorted(set(ids) - set(madeset.MADE_IDS))
    removed = sorted(set(madeset.MADE_IDS) - set(ids))
    if added:
        problems.append("source ids not in madeset.MADE_IDS: %s" % ", ".join(added))
    if removed:
        problems.append("made ids without a source: %s" % ", ".join(removed))
    return problems


# ------------------------------------------------------------------ build

def build_made(log=None):
    """({path: sha256} of the libraries and the made ids' outputs, {owner: [build --check problems]}). Each id's
    files must be its own outputs (build.out_paths), so one flat map keeps who built what."""
    import build
    say = log or (lambda msg: None)
    t = time.time()
    lib_files = build.library_files()
    outputs = hash_outputs(lib_files)
    committed = {}
    lib_problems = build.check_library_files(lib_files)
    if lib_problems:
        committed["the libraries"] = lib_problems
    say("libraries: %d files, %.0f s" % (len(lib_files), time.time() - t))
    heroes = set(build.hero_ids())
    for hid in sorted(madeset.MADE_IDS):
        t = time.time()
        files, _ = build.build_files(hid)
        foreign = sorted(set(files) - set(build.out_paths(hid).values()))
        if foreign or set(files) & set(outputs):
            raise FrozenError("%s builds files outside its own outputs: %s"
                              % (hid, ", ".join(foreign or sorted(set(files) & set(outputs)))))
        outputs.update(hash_outputs(files))
        if hid in heroes:
            p = build.check_files(hid, files)
            if p:
                committed[hid] = p
        say("%s: %d files, %.0f s" % (hid, len(files), time.time() - t))
    return outputs, committed


# ------------------------------------------------------------------ record and verify

def load_golden(path=GOLDEN):
    if not os.path.exists(path):
        raise FrozenError("%s: missing (record it with python3 tools/herogen/frozen.py --record)"
                          % os.path.relpath(path, ROOT))
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def record(force=False, log=None, path=GOLDEN):
    """Write the golden at HEAD. Refused when it exists (unless force), when the source ids are not the 18 made ids,
    when the art tree has uncommitted changes, or when a made hero or library does not build to its committed files
    (herogen build --check)."""
    if os.path.exists(path) and not force:
        raise FrozenError("%s exists; only the lead re-records it, with --force, in a commit of its own "
                          "(artpass-ae.md 1.5)" % os.path.relpath(path, ROOT))
    problems = pin_problems(source_ids())
    if problems:
        raise FrozenError("; ".join(problems))
    dirty = uncommitted()
    if dirty:
        raise FrozenError("the art tree has uncommitted changes: %s" % "; ".join(dirty))
    commit = head_commit()
    inputs = hash_files(INPUT_DIRS)
    previews = hash_files(PREVIEW_DIRS)
    outputs, committed = build_made(log)
    if committed:
        raise FrozenError("the committed outputs are not what the sources build (herogen build --check): %s"
                          % "; ".join("%s: %s" % (k, "; ".join(v)) for k, v in sorted(committed.items())))
    # Other rounds may commit meanwhile (the Java round shares the branch); only the art tree must hold still.
    moved = _git(["diff", "--name-only", commit, "HEAD", "--"] + list(ART_TREE)).split()
    if moved or uncommitted() or hash_files(INPUT_DIRS) != inputs or hash_files(PREVIEW_DIRS) != previews:
        raise FrozenError("the art tree changed while the golden was being recorded; record again")
    golden = {"_about": ABOUT, "commit": commit, "ids": sorted(madeset.MADE_IDS), "inputs": inputs,
              "outputs": outputs, "previews": previews}
    write_text(path, dumps_json(golden))
    return golden


def file_problems(recorded, kind, root=ROOT):
    """Recorded files ({path: sha256}) that are missing or changed on disk."""
    problems = []
    for path, sha in sorted(recorded.items()):
        if not os.path.exists(os.path.join(root, path)):
            problems.append("%s: missing (a frozen %s)" % (path, kind))
        elif file_sha256(path, root) != sha:
            problems.append("%s: changed since the golden (a frozen %s)" % (path, kind))
    return problems


def verify(log=None, path=GOLDEN):
    """[problems]: the pin, the frozen inputs and previews, and a fresh build of every made id and of the libraries
    against the golden. Empty when the made set is unchanged."""
    try:
        golden = load_golden(path)
    except FrozenError as e:
        return [str(e)]
    problems = []
    if golden.get("ids") != sorted(madeset.MADE_IDS):
        problems.append("the golden's ids are not madeset.MADE_IDS (the 18-id pin)")
    if ids_sha256(madeset.MADE_IDS) != madeset.MADE_IDS_SHA256:
        problems.append("madeset.MADE_IDS does not match madeset.MADE_IDS_SHA256 (the 18-id pin)")
    problems += file_problems(golden["inputs"], "source")
    problems += file_problems(golden["previews"], "preview")
    import build
    from util import HerogenError
    say = log or (lambda msg: None)
    recorded = golden["outputs"]
    fresh = {}
    t = time.time()
    try:
        # A new hero's new style may add a library file: allowed. The recorded ones must not change.
        fresh.update(hash_outputs(build.library_files()))
    except HerogenError as e:
        problems.append("the libraries do not build: %s" % e)
    say("libraries: %.0f s" % (time.time() - t))
    for hid in sorted(madeset.MADE_IDS):
        t = time.time()
        try:
            files, _ = build.build_files(hid)
        except HerogenError as e:
            problems.append("%s: does not build: %s" % (hid, e))
            continue
        for p in sorted(set(files) - set(recorded)):
            problems.append("%s: %s builds a file the golden does not have" % (p, hid))
        fresh.update(hash_outputs(files))
        say("%s: %.0f s" % (hid, time.time() - t))
    for p, sha in sorted(recorded.items()):
        if p not in fresh:
            problems.append("%s: no longer built" % p)
        elif fresh[p] != sha:
            problems.append("%s: builds differently from the golden" % p)
    return problems


# ------------------------------------------------------------------ command line

def main(argv=None):
    ap = argparse.ArgumentParser(prog="frozen.py", description="the art pass golden of the made set "
                                 "(docs/heroes-v2/notes/artpass-ae.md 1.5): verify (default) or record")
    ap.add_argument("--record", action="store_true", help="write the golden (refused when it exists)")
    ap.add_argument("--force", action="store_true", help="with --record: overwrite the golden (the lead only)")
    ap.add_argument("-q", "--quiet", action="store_true", help="no progress lines")
    args = ap.parse_args(argv)
    if args.force and not args.record:
        ap.error("--force goes with --record")
    log = None if args.quiet else (lambda msg: print("  " + msg, flush=True))
    t = time.time()
    if args.record:
        try:
            golden = record(force=args.force, log=log)
        except FrozenError as e:
            print("frozen: refused: %s" % e)
            return 1
        print("frozen: recorded %s at %s: %d ids, %d inputs, %d outputs, %d previews (%.0f s)"
              % (os.path.relpath(GOLDEN, ROOT), golden["commit"][:7], len(golden["ids"]), len(golden["inputs"]),
                 len(golden["outputs"]), len(golden["previews"]), time.time() - t))
        return 0
    problems = verify(log=log)
    for p in problems:
        print("FROZEN %s" % p)
    if problems:
        print("frozen: %d problem(s): the made set changed (artpass-ae.md 1.5) (%.0f s)"
              % (len(problems), time.time() - t))
        return 1
    print("frozen: OK, the %d made ids, their sources, outputs and previews and the libraries match the golden "
          "(%.0f s)" % (len(madeset.MADE_IDS), time.time() - t))
    return 0


if __name__ == "__main__":
    sys.exit(main())
