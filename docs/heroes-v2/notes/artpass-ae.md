# Art pass A-E: the build plan

Designer round, 2026-12-03; revised the same day after a critic's review (section 9 lists every finding and what
was done with it). **This file is a plan. Built so far: steps 0a, 0b and 1 (2026-12-03), the A look check of
step 1r (2026-12-10: outcome (b), `root_light: true` by default), step 2, C (2026-12-10), step 3, D (2026-12-10),
step 4, E (2026-12-10), step 5, B on the tool side (2026-12-10) and step 6, the demo (2026-12-11); a section that
is built says so at its top.**
Baseline: the art tree of commit `c4f62b1` on
`claude/minecraft-mod-build-9amjyg`. HEAD was `5b428cd` when this was written (two Java-round commits later);
`git diff c4f62b1 5b428cd -- herosrc tools/herogen docs/heroes-v2/previews` is empty, so both name the same art tree.
"As at `c4f62b1`" below means that tree. If other rounds commit before step 0a, the baseline is the art tree at the
commit step 0a starts from, under the conditions of 1.5.

The owner's decision (2026-12-02), on the options of `reference-study-2.md` section 4: "a b c d e you can do all that
but no need to rework the heroes already made".

What this plan keeps true at every step:

- **The made set builds byte-identical.** That is 18 ids: the 12 sources in `herosrc/heroes/` (ten heroes,
  `test_rig`, `_fallback`) and the 6 style fixtures in `herosrc/style/`. Also the shared library outputs (`_core` and
  the seven `_style_*` libraries) and every committed preview.
- **Nothing under `src/` changes in this round.** A Java workflow runs on the same tree at the same time. Art agents
  run only `build --check` for the `herosrc/heroes` ids (read-only). They iterate on style fixtures. B's built files
  stay outside `src/` until the Java round.
- **Originality.** The reference pack is never copied, traced or converted. No render of it goes into the
  repository. The demo is an original character with its own palette and silhouette (section 5).
- **The approved look is the bar**: rig v3, style pass 2, the eight slice heroes.
- **Plain status words.** C, D and E are "built in the tool, measurement owed" until the Java round measures them in
  game. Never "landed".

Contents: 0 measurements, 1 opt-in and proof, 2 options A, C, D, E, 3 option B, 4 enforcement, 5 demo, 6 build
order (one self-contained brief per step, and the rules every step follows beside the Java round), 7 what the Java
round owes, 8 open questions, 9 critique log.

## 0. Measurements today

**Tool.** Five scripts in the designer's scratchpad (`measure.py`, `measure_all.py`, `proto_demo.py`,
`probe_c.py`, `probe_bangs.py`; not committed). Each builds every source in memory with `build.assemble` and writes nothing to the repository. The C
agent re-implements the metric in `tools/herogen/hairmass.py` (2.2) and pins this table in a test.

**Definitions** (the head is 10 px wide on every form in rig v3):

- **hair**: cubes whose part id starts with `hair/`.
- **mass** (the study's measure): x extent of the hair at or above the chin (`head_y`), each cube taken as an
  axis-aligned box (rotation ignored), divided by 10. The "1.45-1.80" of `reference-study-2.md` section 2 only
  reproduces this way (Yugen 1.45, Hinae 1.45, Ambrose 1.43, Benika 1.49, Natsuho 1.80, Wren 1.45).
- **rot**: the same with each cube's rotation applied (6x6x6 sample points per cube).
- **body**: median, over the 17 planes `head_y+2`, `+2.5`, ..., `+10`, of the hair's exact cross-section width
  (the x extent where each rotated cube meets the plane), divided by 10. One spike or ahoge does not move it. *Step 2
  (2026-12-10): the first body column came from a lost scratch script whose slicing no variant could reproduce on all
  18 ids; the column below now holds `hairmass.py`'s exact values (the first ones are in `artgen.md`, step 2). The
  body numbers of points 6 and 7 are the first script's.*
- **lod**: rotated width of the hair cubes outside `fine_` bones (what is drawn beyond 20 blocks), at or above the
  chin, divided by 10.
- Cubes, LOD cubes (outside `fine_`), bones: from the assembled model. Caps: 300 cubes, 130 LOD cubes, 100 bones.

| id | base | cubes | LOD | fine | bones | hair (LOD) | mass | rot | body | lod |
|---|---|---|---|---|---|---|---|---|---|---|
| `_fallback` | adult_m | 85 | 27 | 58 | 43 | 63 (6) | 1.35 | 1.46 | 1.29 | 1.15 |
| `ambrose_nettlewick` | adult_m | 217 | 122 | 95 | 73 | 77 (8) | 1.43 | 1.85 | 1.62 | 1.25 |
| `benika_akagane` | adult_f | 217 | 95 | 122 | 61 | 89 (8) | 1.49 | 2.47 | 1.93 | 1.25 |
| `hinae_shirasuzu` | adult_f | 213 | 107 | 106 | 66 | 92 (10) | 1.45 | 1.51 | 1.42 | 1.25 |
| `ilsabet_frostmere` | adult_f | 237 | 125 | 112 | 66 | 105 (6) | 1.51 | 1.56 | 1.33 | 1.15 |
| `kagenori_tsurumine` | adult_m | 217 | 127 | 90 | 72 | 77 (8) | 1.37 | 1.64 | 1.41 | 1.15 |
| `natsuho_komezaki` | adult_f | 195 | 102 | 93 | 72 | 72 (10) | 1.80 | 1.86 | 1.62 | 1.25 |
| `test_rig` | adult_f | 187 | 108 | 79 | 67 | 77 (8) | 1.37 | 1.64 | 1.41 | 1.15 |
| `the_ender_dragon` | adult_f | 234 | 115 | 119 | 98 | 84 (8) | 1.45 | 1.61 | 1.49 | 1.25 |
| `the_wither` | adult_f | 286 | 127 | 159 | 88 | 92 (10) | 1.45 | 1.51 | 1.42 | 1.25 |
| `tobimaru_usugumo` | adult_m | 173 | 82 | 91 | 65 | 77 (8) | 1.37 | 1.64 | 1.37 | 1.15 |
| `yugen_kagaribi` | adult_m | 298 | 127 | 171 | 95 | 86 (10) | 1.45 | 1.72 | 1.54 | 1.25 |
| `style_garrick` | adult_m | 168 | 76 | 92 | 57 | 73 (8) | 1.43 | 1.60 | 1.46 | 1.15 |
| `style_maren` | adult_f | 173 | 88 | 85 | 59 | 77 (8) | 1.37 | 1.64 | 1.42 | 1.15 |
| `style_rowan` | teen_m | 131 | 54 | 77 | 51 | 76 (6) | 1.34 | 1.65 | 1.35 | 1.15 |
| `style_tansy` | chibi_f | 225 | 92 | 133 | 75 | 90 (12) | 1.99 | 2.23 | 2.07 | 1.72 |
| `style_tobin` | chibi_m | 174 | 79 | 95 | 64 | 68 (8) | 1.80 | 1.81 | 1.62 | 1.25 |
| `style_wren` | teen_f | 163 | 77 | 86 | 55 | 86 (10) | 1.45 | 1.61 | 1.49 | 1.25 |

What the numbers say:

1. The study's 1.45-1.80 is the unrotated measure. With rotation the made heroes reach 1.46-2.47 (Benika's spikes
   give 2.47). The two measures differ most on spiky or flared hair, so C needs more than one number (2.2).
2. By the study's own measure only Natsuho (1.80), Tobin (1.80) and Tansy (1.99) reach 1.8.
3. Beyond 20 blocks the hair is only its cap and dome: 6-12 LOD hair cubes, width 1.15-1.25 (Tansy 1.72). Far
   away, every hero reads as "big face, thin hair shell".
4. Hair is 63-105 cubes; the hair top is 2.82 px above the head cube (6.13 with an ahoge: Natsuho, Tansy, Wren; 3.84
   on Rowan).
5. Headroom is thin on some made heroes: Yugen has 2 cubes and 3 LOD cubes left, the Wither 14 and 3, Kagenori 3 LOD,
   Ilsabet 5 LOD. They are frozen, so this does not matter to them. It shows that a new hero must plan C-E's cubes
   from the start.
6. The demo's "off" twin, built from existing parts only (section 5): 119 cubes, 40 LOD, 79 fine, 48 bones; hair
   mass 1.34, rot 1.65, body 1.38, lod 1.15 (measured in memory).
7. **C is reachable inside its budget** (crude probe, `probe_c.py`): 22 plain stand-in hair cubes on the off twin
   (two LOD side slabs out to |x| 7.2, one LOD back slab, one LOD fringe block, 14 fine side strands flaring to |x|
   9, 4 fine fringe strands) give mass 1.80, body 1.71, lod 1.44 for 22 cubes and 4 LOD. This proves the numbers,
   not the look; step 2 builds the real parts.
8. **Bangs cannot be measured from geometry.** Every made hero has hair geometry in front of the whole face (the
   cap's front is a shell whose face area is cut out when painted), so a geometric "fringe depth" gives 1.5-2.5 px
   above the chin and a forehead "cover" of 0.76-0.99 for all 18 ids. A bangs number has to come from a front
   render with textures (2.2).

## 1. The opt-in mechanism

### 1.1 The switch

One block inside `art` of a hero source:

```json
"art": {
  "...": "...",
  "artpass": {
    "version": 1,
    "tones": {"steps": 9, "jitter": 1, "outline": true, "root_light": true, "no_jitter": []},
    "hair":  {"volume": 1.0, "bangs": "heavy"},
    "torso": {"pieces": 3, "taper": 0.5, "depth_taper": 0.25}
  }
}
```

Why inside `art`: `BuiltinHeroesTest` compares every top-level field of an art source, except `art`, `animations`
and `_*`, with the shipped definition (`src/test/java/com/factionclash/logic/hero/BuiltinHeroesTest.java`).
`HeroReader2` treats `art` as source-only. A new top-level key would break that Java test the day a new hero ships.

| Key | Option | Type and range | Default when its sub-block is present | Sub-block absent |
|---|---|---|---|---|
| `artpass.version` | all | int, 1 | required | (no block: everything off) |
| `tones.steps` | A | 7 or 9 | 9 | A off |
| `tones.jitter` | A | int 0-2 (half-steps of the approved ramp) | 1 | |
| `tones.outline` | A | bool | true | |
| `tones.root_light` | A | bool: keep today's in-face root light and lower band on hair and fur | true (step 1r, 2026-12-10; false before; step 7 and the owner may change it) | |
| `tones.no_jitter` | A | list of part ids the hero wears | `[]` | |
| `hair.volume` | C | 0.0-1.5 px | 1.0 | C's knobs off (C's gate still applies to a new hero) |
| `hair.bangs` | C | `"normal"` or `"heavy"` | `"heavy"` | |
| `torso.pieces` | E | 3 or 4 | 3 | E off |
| `torso.taper` | E | 0.25-1.0 px per side | 0.5 | |
| `torso.depth_taper` | E | 0.0-0.5 px | 0.25 | |

- **D has no key.** A hero opts into D by wearing parts of the new categories `trims/` and `props/` (2.3).
- **C's add-on parts** are in the new category `hair_mass/` (2.2).
- **B has no key.** It is one shared overlay drawn above any hero (section 3).
- An unknown key inside `artpass`, or a value out of range, is an error. A typo must not silently turn an option
  off. Parsing and validation live in the new `tools/herogen/artpass.py`: `parse(art) -> Spec | None`. A
  `tones.no_jitter` id that the hero does not wear is an error too. (Every A knob is in this block: `parts.apply_part`
  ignores unknown part-entry keys silently, so a per-entry key would not be validated.)

### 1.2 The off path is a branch, not a zero

- `build.assemble` sets `model.artpass = artpass.parse(art)`. `Model.__init__` (rig.py) sets it to None first.
- Every new code path starts with `if model.artpass is None` (or its option's sub-spec is None) and then runs the
  old code unchanged. Never "jitter 0" or "volume 0.0" arithmetic on the old path: `r + 0.0` and similar can still
  change float results, and the golden would catch it late.
- Seeds come from names (hero id, part id, cube name), never from cube index or list order.
- New fields on `rig.Cube` (`alias`, 2.4) default to None and only the new code sets them.
- New modules (`artpass.py`, `madeset.py`, `hairmass.py`, `torso.py`, `overlay.py`) are imported lazily inside the
  branch that needs them, except `artpass` (which `build` imports at the top, so it imports nothing of herogen at its
  own top but `madeset`). The Java unit suite imports `build` (6.0), so no import cycle and no half-written module may
  sit in that chain.
- No existing part, base, rig, anim or hero source file is edited. Knobs live in the hero file; add-ons are new
  part files in new categories.

### 1.3 What the source hash covers

`build.source_hash(hero, model)` (tools/herogen/build.py) is the sha256 over, in this order: the hero source,
`herosrc/rig/rig_v3.json`, the base file and its template, then every part file in
`sorted(set(model.parts_used + [weapon prop]))` (inline parts skipped). Each entry is its repo-relative path, a
NUL, the file's bytes and a NUL. The result is `visual.json`'s `source_sha256`. Code is not hashed; code drift is
caught by `build --check` and the golden (1.5).

Consequences:

- Adding even a defaulted key to a part file worn by a made hero changes that hero's `source_sha256`, so its
  `visual.json`, so it is no longer byte-identical. Hence knobs in the hero file and add-ons in new files.
- E has a data file, `herosrc/artpass/torso.json`. `source_hash` appends it only when the hero opts into E:
  `if model.artpass is not None and model.artpass.torso is not None: paths.append(...)`. The made heroes' path list
  does not change.
- C's and D's add-ons are worn parts. They enter `parts_used` and the hash like any part.
- A's ramp and jitter are code plus the hero's own `tones` block, which is hashed through the hero file.

### 1.4 Files that must not change in this round

Byte for byte as at `c4f62b1`:

- `herosrc/heroes/*.hero.json` (12 files), `herosrc/style/*.hero.json` (6) and `herosrc/style/outfits.json`.
- Every existing file under `herosrc/parts/`, `herosrc/bases/`, `herosrc/rig/`, `herosrc/anim/`,
  `herosrc/artifacts/`, `herosrc/sfx/`.
- Every hero output under `src/main/resources/`: `assets/factionclash/geo/hero/`,
  `assets/factionclash/textures/entity/hero/`, `assets/factionclash/heroes/*.visual.json`,
  `assets/factionclash/animations/hero/`, `data/factionclash/hero_timings/`.
- Every existing file under `docs/heroes-v2/previews/` (style, parts, anim, heroes, render, artifacts, game, sound).
- Nothing at all under `src/` is ours to touch. The Java round's edits there are not ours to stage either.

New files may appear only in new places: `herosrc/parts/{hair_mass,trims,props}/`, `herosrc/artpass/`,
`herosrc/overlay/`, `herosrc/style/artpass/`, `tools/herogen/` (new modules and tests, and edits to existing
modules that keep the off path, never `assets.py`), `tools/herogen/staging/overlay/`, `docs/heroes-v2/previews/artpass/`,
`docs/heroes-v2/previews/overlay/`.

### 1.5 The proof

*Built in steps 0a and 0b (2026-12-03): the golden and the pin in 0a (`f88cecb`), test 5's `GRANDFATHERED` clause
and `herogen frozen` in 0b (`6f3055c`). Measured: `herogen frozen` took 143 s in step 0a, not 4-6 minutes, and 346 s
in step 0b with the whole check set running beside it on four CPUs. `test_artpass_frozen.py` takes about 30-37 s on
its own (95 s under that load), not 0.3 s, because test 4 builds the core animation library once per process (about
25 s). As built: `artgen.md`, "Art pass A-E".*

**Step 0a records a golden** (section 6), as its own commit, before any edit to an existing `tools/herogen`
module.

`tools/herogen/tests/golden/artpass_baseline.json`:

- `commit`: the HEAD it was recorded at. Before recording: `git status --short herosrc tools/herogen
  docs/heroes-v2/previews` is empty; `herogen build --check --all` passes (the committed outputs are what the sources
  build); and the source ids (`build.hero_ids() + build.style_ids()`) equal `madeset.MADE_IDS`. If
  `git diff --quiet c4f62b1 HEAD -- herosrc tools/herogen docs/heroes-v2/previews` fails, another round has changed
  the art tree since this plan: record anyway when the three conditions hold, name the commit in the golden and in
  the step's report; stop and ask the lead if a source id was added or removed.
- `ids`: `madeset.MADE_IDS`, the 18 made ids, written as a literal in the new leaf module `tools/herogen/madeset.py`
  (no herogen imports; `MADE_IDS_SHA256 = "eac688d6c6889cb187b6cf546f3d092fd2500917c13cf3f38dc3035c942a47a1"`, the
  sha256 of the sorted ids joined by newlines). `record()` refuses when the source ids differ from it.
- `inputs`: `{path: sha256}` of every file under what hero art builds from: `herosrc/heroes/`, `herosrc/style/`,
  `herosrc/parts/`, `herosrc/bases/`, `herosrc/rig/`, `herosrc/anim/`. Not `herosrc/sfx/` or `herosrc/artifacts/`:
  other rounds (sound, icons) own those.
- `outputs`: `{path: sha256}` of `build.build_files(id)` for the 18 ids and of `build.library_files()`. PNGs are
  hashed on their decoded RGBA pixels, every other file on its bytes (artgen.md G7: PNG bytes depend on the Pillow
  and zlib versions).
- `previews`: `{path: sha256 of the bytes}` of every file under `docs/heroes-v2/previews/{style,parts,anim,heroes,render}/`.
  Not `game/` (in-game captures by Java rounds), `sound/` or `artifacts/` (icons): other rounds write those.

`tools/herogen/frozen.py` holds `record()` and `verify() -> [problems]`; it imports `build` inside those functions,
never at its top. CLI: `herogen frozen` (verify; about 4-6 minutes: `build --check --all`, the 12 heroes and the
libraries, took 2 min 22 s on this machine, and the 6 style ids add about 20-30 s each) and `herogen frozen --record`
(refuses when the golden exists, unless `--force`; see below). Step 0a records with
`python3 tools/herogen/frozen.py --record`, before `cli.py` is touched. Timings measured on this machine: `build_files("natsuho_komezaki")` with the libraries 71 s, `library_files()` 39 s,
`build_files("style_rowan")` 28 s, `build_files("_fallback")` 0.3 s.

`tools/herogen/tests/test_artpass_frozen.py` (fast; it runs in the normal suite):

1. Every `inputs` path exists and hashes as recorded (the sources are untouched).
2. Every `previews` path hashes as recorded (no regenerated preview was committed).
3. No made source has `art.artpass`.
4. `_fallback` builds to its golden outputs (0.3 s): a canary for the assembler and painter path.
5. The pin: `len(madeset.MADE_IDS) == 18`; the sha256 of the sorted ids joined by newlines equals the literal
   `eac688d6...47a1` written in the test file itself (not imported); `golden["ids"] == sorted(madeset.MADE_IDS)`;
   and (from step 0b) `artpass.GRANDFATHERED == frozenset(madeset.MADE_IDS)`. Growing the list therefore needs
   edits to `madeset.py`, the golden and this test, which no step is allowed to make.

**Who may re-record, and when the pin ends.** Only the lead, or an agent the lead names for it, runs
`herogen frozen --record --force`, in a commit of its own whose message says why. That happens only when the owner or
the lead decides a made hero may change (for example a bug fix the owner asks for in a made hero). The pin never
ends by itself: it holds until such a decision, and then it is re-recorded, not deleted.

**The full proof, run by every step** ("the full check set" in section 6):

- `herogen frozen`
- `herogen build --check --all` (read-only: the 12 heroes and the libraries against the committed files in `src/`)
- `herogen check --all --style`
- `herogen render-previews --check`, `parts-previews --check`, `anim-previews --core --check`,
  `anim-previews --styles --check`, `anim-previews --locomotion --check`, `hero-previews <id> --check` for each of
  the ten heroes, `hero-previews --lineup --check`, `icons --check`, `icons sheet --check`
- `herogen previews --out "$SCRATCH/style" && diff -r "$SCRATCH/style" docs/heroes-v2/previews/style` (`previews`
  has no `--check`)
- `herogen lint`
- `python3 -m unittest discover tools/herogen/tests`

### 1.6 A guard against writing into src/

*Built in step 0b (2026-12-03, `6f3055c`). As built: one check serves both sinks (`artpass.src_write_refused` resolves
the path against its root and refuses it under `<repository>/src/`, so a temporary root is never refused); rule 2 also
refuses an id with no source at all; the negative tests are in `test_artpass_rule.py` (`WriteGuardTest`, `SinkTest`).*

Today two herogen writers put files under `src/`: `build.write_files` (`herogen build` without `--check`, hero
outputs and the shared animation libraries) and `icons.write` (`herogen icons` without `--check`, item textures).
`cli.cmd_build` builds and writes the libraries (`_library`) before it looks at any id, and `herogen build` with no
ids writes every hero. `herogen build style_garrick` writes a style fixture into `src/` today.

Step 0b adds, in this order:

1. **The art-round lock** (`artpass.ART_ROUND_OPEN = True`, committed in step 0b). While it is True, a write into
   `src/` is refused unless the environment variable `HEROGEN_WRITE_SRC=1` is set. The check sits in the two sinks
   (`build.write_files` refuses a path under `src/` when its `root` is the repository root; `icons.write`, which takes
   absolute paths, refuses any path under `<repository>/src/`) and,
   for a clear message, in `cli.cmd_build` in write mode before `_library` or any build, and on `cli.cmd_icons`'s
   write path (after its `sheet` and `--check` branches; `icons sheet` writes under `docs/`): "the art
   pass round is open (artpass.ART_ROUND_OPEN): nothing is written under src/ (set HEROGEN_WRITE_SRC=1 only in the
   Java round or on the lead's word)". Art agents never set the variable. The lead sets the flag to False in a
   commit of its own when the art round ends (section 7).
2. **Fixtures never reach src/** (permanent): `cmd_build` without `--check` refuses any id not in
   `build.hero_ids()`: "<id> is a style or art-pass fixture: built for previews and tests only, never written to
   src/".
3. **New heroes need the pass** (permanent, section 4): `cmd_build` without `--check` refuses a `herosrc/heroes` id
   whose art-pass rule has errors.

Negative tests (`test_artpass_rule.py`; `build.write_files` and `icons.write` patched to raise): with the lock on and
the variable unset, `cli.main(["build"])`, `["build", "natsuho_komezaki"]`, `["build", "style_garrick"]` and
`["icons"]` each return 1 and write nothing; the sink itself refuses a direct `build.write_files({"src/x": b""})`;
with the variable set, `["build", "style_garrick"]` is still refused (rule 2) and `["build", "natsuho_komezaki"]`
reaches the sink (patched to record, not write); `build.write_files` with a temporary root is never refused.

## 2. Options A, C, D, E

### 2.1 A: one flat tone per cube

*Built in step 1 (2026-12-03). Two rules below were changed from the plan's first text when they were built, and
the text now says what is built: the tone formula clamps the sum to the five tones before it is doubled (with the
plan's single clamp, two coplanar faces at sums -2 and -3, one colour today, came apart once an offset was added:
`lint --artpass` found it on `accessories/apron`), and the coplanar groups cover every bone and rotated cubes too
(the mirrored locks of `hair/braid_crown` tied under `lint --artpass` when rotated cubes were left out). Also as
built: a group with a member A does not paint takes offset 0; `steps: 7` moves a tone that would land on index 1 or
7 one half-step toward the middle; test 1 asserts the strict rise only where the five-tone ramp itself rises (the
lightest colours' top tones already meet at the ramp's lightness cap); test 8's cloth case is a tabard on `adult_m`
(no fold-eligible cloth on the sheet heroes). Measured: 63-66 colours off and 82-90 with A on the three sheet heroes
(cost line). As built: `artgen.md`, "Art pass A-E", step 1. Step 1r (2026-12-10) made `root_light: true` the
default (outcome (b); `artgen.md`, step 1r): with `false` the adult's long hair lost about 40% of its lit-root,
dark-tip contrast, since a long strand is one cube with one flat tone.*

**What.** Each strand, fringe piece and panel gets one flat tone from a 9-step ramp, with a small seeded jitter.
With `root_light: false`, inside a face there is no more root light and no lower band: the gradient moves from
inside faces to across cubes. With `root_light: true` (the default since step 1r) the faces keep today's root light
and lower band, and each cube's tone moves by its jitter (with jitter 0 the three sheet heroes paint pixel-equal to
A off, checked in step 1r).

**Files and functions.**

- `palette.py`: new `ramp9(colour, kind)`, indices 0-8. The even indices are exactly today's approved 5 tones
  (`ramp9(c, k)[0::2] == ramp(c, k)`, so a cube with jitter 0 shows an approved colour). The odd indices are OKLab
  midpoints of their neighbours. `steps: 7` uses indices 0, 2, 3, 4, 5, 6, 8 (midpoints only round the middle).
  `resolve(..., nine=False)`: with `nine=True` it adds `"_ramps9"`; `_hex` and the 5-tone ramps stay as they are.
- `paint.py`: `Painter.__init__(..., artpass=None)` and `paint_model(..., artpass=None)`. In `paint_face`, when A
  is on and the cube is in scope, the tone is on a doubled scale and indexes `ramp9` at `t2 + 4`:
  `t2 = clamp(2 * clamp(face_light + cube.tone + pattern + band + AO + outline + root + material_tone, -2, 2) + jitter + mass_step, -4, 4)`,
  where each term is today's value (`band` -1, `AO` -1, `outline` -2 or -1, `root` +1 from `ROOT_LIT`), and the
  table says which terms are kept per material. With A off nothing here runs (1.2).

  | material | `tones.root_light: false` | `tones.root_light: true` (default since step 1r) |
  |---|---|---|
  | hair | `band` and `root` dropped inside the face; `mass_step` and `jitter` added; the rest kept (`material_tone` is 0 for hair today) | every term kept; `jitter` added; no `mass_step` |
  | fur | as hair; the tuft noise of `material_tone` kept | every term kept; `jitter` added |
  | cloth | every term kept (fold, band, AO, outline, `root` on a `shade: vertical` panel); `jitter` added | the same |
  | leather | every term kept (stitches, band); `jitter` added | the same |
  | skin, metal, glow, scale, wood, lacquer, bone | out of scope: painted as today (index `2 t + 4` of `ramp9` is today's colour) | the same |

- **mass_step** (per cube, not per texel; hair and fur only, `root_light: false` only): +1 half-step when the
  cube's top is in the top 30% of its part's height range, -1 when its bottom is in the lowest 40%. The same shares as
  today's `ROOT_LIT` and band, moved from texels to cubes, so the hair still reads lit at the root and dark at the
  tips.
- **jitter**: `artpass.jitter(hero_id, part_id, cube_name, j)`: an int in -j..+j from the sha256 of
  `hero \0 part \0 name`. Never from `cube.order` or list position. `tones.no_jitter` turns it off for the listed
  worn parts.
- **scope**: cubes of parts (not `part == "base"`) with material hair, fur, cloth or leather. Not the face planes,
  not fixed regions.
- **coplanar faces share a tone**: before painting, `artpass.coplanar_groups(model)` joins faces that face the same
  way, lie in one plane (within 1e-6) and overlap in area in the rest pose, each taken with its cube's own rotation,
  on any bones: a bone and its zero-offset visibility children (`fine_`, `p2_`, `p3_`, `p4_` bones made by
  `rig.nested_bone`, which share the parent's pivot), and also two bones that only stand still together, such as
  `hair_top` and `hair_back`. A group takes the per-cube offset (jitter plus mass_step) of its representative, the
  member with the smallest `(part, name)`, so the choice does not depend on order; a group with a member A does not
  paint (a base box, a metal or lacquer cube) takes 0, the tone that member keeps. Faces that only meet in a pose are
  left to the tie check.
- `build.paint_all` passes `model.artpass` to `paint_model`.

**Params**: `steps` 7 or 9 (default 9); `jitter` 0-2 (default 1); `outline` true/false (default true);
`root_light` true/false (default true since step 1r; false before); `no_jitter` (default none).

**Cost**: 0 cubes on every form. 0 texture area: `uvpack.pack` gives every cube its own texels, so per-cube tones
add no area. Colours on a model: today 54-66; estimate 90-150 with A. Measured in step 1 on the three sheet heroes
(chibi, teen, adult): 63, 64 and 66 off; 85, 85 and 90 with A (`root_light: false`); 82, 85 and 90 with
`root_light: true`.

**What the checks say.**

- `check`: no new geometry rule. `palette.check_palette` still runs on `_hex` (the 5-tone ramps).
- **tie check** (`cli.tie_problems`): A can create ties. Two coplanar faces that used to share a colour may now
  differ. The coplanar groups prevent this for axis-aligned faces; the tie check is the backstop for rotated ones.
  The fix for a tie left over is that part in `tones.no_jitter`, or a 0.05 px nudge in the new part.
- `lint`: the lint mannequins never opt in, so `lint` does not change. A new `lint --artpass` paints them with A on.

**Tests** (`tools/herogen/tests/test_artpass_tones.py`). They use in-memory test heroes from
`tests/artpass_fixtures.py` (step 0b), not the demo, so they work before the demo exists.

1. `ramp9` even indices equal `ramp()` for 24 colours over the kinds hair, cloth and skin; OKLab L strictly rises.
2. `steps: 7` uses exactly the indices 0, 2, 3, 4, 5, 6, 8.
3. Jitter depends only on (hero, part, name), never on order: insert a dummy cube (far from every other cube, so it
   joins no coplanar group) at index 0 of `model.cubes` and renumber every `cube.order`; `artpass.cube_offsets(model)`
   is unchanged for every other cube, and every hair face's texels (hair has no order-dependent term) are unchanged
   once each face's rectangle is cut out of the texture (the UV layout moves). Renaming one cube that is in no
   coplanar group changes only that cube's offset; group members and representatives are left out of this
   assertion. Last, reversing the list order of one group's members leaves the group's tone unchanged.
4. Under A with `root_light: false` every hair face has at most 2 colours (flat + outline); with `outline: false`, 1.
5. Two overlapping coplanar cubes get one tone, on one bone and across a bone and its `fine_` child. The test picks
   cube names whose jitters are known to differ (it asserts that first), so it cannot pass by chance.
6. A test hero's hair uses at least 6 distinct tones.
7. Off path: `_fallback` and a lint mannequin painted with `artpass=None` match the golden; `ramp9` is never called
   (patched to raise).
8. Materials: on one cloth panel the fold texel stays one full tone (two half-steps) below its neighbours; on one fur
   panel the tuft texels stay one full tone off the flat tone; with `root_light: true` a hair strand's top 30% is one
   full tone above its middle, as today.
9. `tones.no_jitter` with a part the hero does not wear is a parse error; with a worn part, that part's offsets are
   all 0 apart from `mass_step`.

Golden: `tests/golden/artpass_tones.json`: decoded-RGBA sha256 of the A texture of an in-memory hero wearing
`hair/bob` and `outfit_top/wrap_top` on `adult_f` and on `chibi_m`.

Preview for the look check (step 1r): `docs/heroes-v2/previews/artpass/a_before_after.png`, written by
`herogen artpass-previews --a [--check]`: three in-memory test heroes (chibi, teen, adult; long, short and spiky hair;
a cloth top and a fur trim), each front three-quarter and back at 4x, A off | A on (`root_light: false`) | A on
(`root_light: true`), and the same row at render scale 1x. Never a made hero: their look is frozen.

**Sabotage** (each must make a test fail: apply it in the sabotage worktree of 6.0, see the failure, revert):

1. `ramp9` odd index equal to its lower even neighbour → tests 1 and 6 fail.
2. Jitter seeded from `cube.order` → test 3 fails (the inserted dummy shifts every order).
3. A applied when the block is absent → test 7 and `herogen frozen` fail.
4. Coplanar grouping removed → test 5 fails.
5. `ROOT_LIT` kept inside faces under A with `root_light: false` → test 4 fails.
6. Coplanar grouping per bone only (the `fine_` child left out) → test 5 fails.
7. Group representative taken as the first member in list order → test 3 fails (its last assertion).

**Size: M.**

### 2.2 C: fuller hair

*Built in step 2 (2026-12-10); as built: `artgen.md`, "Art pass A-E", step 2. The text below now says what is built
where it changed: head rings and side lines grow outward (their strands' depth + `volume`, their anchors out by half
of it, so the inner face stays on the cap; moving them by the whole volume opened a gap to the cap, about 10 px2 on top
of `hair/braid_crown` at 1.5, which test 5 catches); the tails move out whole with the rings (at 1.5 the rings buried
`hair/half_up_long`'s knot tail and `hair/twin_tails`'s ties); `body` is the exact cross-section (section 0's column
re-measured); tests 4 and 5 are stated as built. Bangs measured: median 0.43 on the made set; step 2 proposes
`BANGS_MIN = 0.6` (question 16). Every hero checked with its build gets the hair NOTE.*

**What.** A new hero's hair reaches 1.8 times the head width by the study's own measure, with heavier bangs, and
keeps a real mass beyond 20 blocks.

**The metric** (new `tools/herogen/hairmass.py`, `measure(model) -> HairMass`):

- hair cubes: part category `hair` or `hair_mass`.
- `mass`, `body`, `lod`: as defined in section 0.
- `bangs`: measured on a front orthographic render of the built files (`render.raster`, textures on, so the
  cap's cut-out face area is see-through): the share of the brow band (the face-plane rows from the brow line to
  1 px above the eyes, |x| < 4) that shows a hair-slot colour. Geometry alone cannot do it (section 0, point 8).

**Thresholds** are constants in `artpass.py`, not per hero, so a hero cannot lower them: `MASS_MIN = 1.8`,
`BODY_MIN = 1.6`, `LOD_MIN = 1.4` (all three hard errors; the probe of section 0 point 7 reaches them in 22 cubes and
4 LOD). **Bangs is provisional**: step 2 measures `bangs` on the 18 made ids, records the table in artgen.md, and sets
`BANGS_MIN` at least one band row heavier than the made set's median. Until the lead accepts that number, bangs
gives a NOTE, not an error. The eyes stay clear: the existing clear-face rule (`validate._check_clear_face`) still
applies.

Why three widths: `rot` alone would pass spiky hair (Benika: rot 2.47 but mass 1.49). `mass` alone would pass one
wide flare over a thin crown; `body` catches that. `lod` keeps the far silhouette.

**Helmets** (owner, 2026-12-03: "There can be helmet"): a look whose headwear is a helmet is exempt from these
thresholds; section 4, "Waivers", gives the rule and negative test 11.

**Generators** (both only under C):

- `hair.volume` (0-1.5 px): `gen.strands` reads `ctx.model.artpass.hair.volume` (only for parts of category
  `hair`) and moves groups by **what they are, not by name** (the names vary: `curl`, `nape`, `under`, `braid_a/b`,
  `sideburn`, `tuft` and `wisp` exist besides the common ones; step 2 first lists every group of the 12 hair parts with
  its class, section 6):
  - **head rings**: every `arc` group with no `center` and a radius of at least 5 px (`inner`, `mid`, `curl`,
    `side`, `back`, `nape`, `under`, `braid_a`, `braid_b`): they grow outward by `volume`: the strands' `depth` (their
    radial thickness) + `volume` and both radii + `volume / 2`, so each strand's outer face moves out by `volume` and its
    inner face stays on the cap. The same amount on every ring, so the rings keep their order from the inside out (on
    `bob`, `curl` stays outside `mid`; on `messy_short`, `nape` stays outside `mid`).
  - **side lines**: every `line` group on the side bones `hair_r` / `hair_l` (`lock`, `sidelock`, `sideburn`,
    `tuft`, `wisp`): the same along the group's normalised `out` direction (`depth` + `volume`, `from` and `to` out by
    `volume / 2`), so they stay over the rings they hang beside.
  - **flare**: + `6 * volume` degrees on the moved groups whose flare is positive; a negative flare (a curl tucked
    in) keeps its value.
  - **not moved**: `crown` and `spikes` (arcs under 5 px on the crown), the `part` line on top, the `fringe` (C's
    `bangs` knob shapes it).
  - **tails**: groups with a `center` (ponytails, buns, twin tails) with their `bow` keep their shape and move whole
    with their bones: every bone the part declares, its cubes and its strands move out by `volume`, level, along the
    direction from the head axis to its chain root's pivot (`gen.tail_shifts`; step 2 found the knot tail of
    `half_up_long` and the ties of `twin_tails` buried at 1.5 with the bones left in place).
- `hair.bangs: "heavy"`: groups named `fringe` get 2 more strands and tips 1 px lower, still clipped by the
  existing `gen._clip(..., clear_face)`.

**New parts**, category `hair_mass/`. It is on no committed parts sheet (`render/partsheet.py` lists its
categories by name), so no sheet changes.

| part | LOD cubes | fine cubes | what |
|---|---|---|---|
| `hair_mass/side_swell` | 2 | 8-10 (built: 10) | two mirrored side slabs over the cap, a strand layer on them |
| `hair_mass/back_swell` | 1 | 5-7 (built: 6) | a back slab and strands |
| `hair_mass/heavy_bangs` | 1 | 3-6 (built: 4) | a fringe block and strands, clear of the eyes |

Each declares an `occupies` tag (`hair_mass_side`, `hair_mass_back`, `hair_mass_bangs`; `lint.static_check` errors on
a part without one) and `"requires": ["hair/short_crop"]`, so lint, the sheets and `test_style`'s every-part-on-every-
base test build it over a hair part, not floating alone. Slabs sit 0.05 px off the cap and dome planes (as
`accessories/rope_belt` keeps off the hips' plane). They are head-anchored like `hair/`: same cubes at the same
head-local place on every form.

**Cost (budget).** At most 30 cubes per hero, of which at most 6 LOD. The same on every form, because the head is
10 px on all three. The LOD slabs are what lifts `lod` from 1.15-1.25 to at least 1.4. *Measured in step 2: the three
parts are 24 cubes, 4 LOD; with them every hair part at volume 1 and heavy bangs reaches mass 1.84-2.18, body
1.85-2.26 and lod 1.45-1.91 on `adult_f` (the same numbers on every form); `hair/short_crop` with `side_swell` alone
reaches lod 1.45.*

| form | C cubes | of which LOD | hair today (made set) |
|---|---|---|---|
| chibi | ≤ 30 | ≤ 6 | 68-90 |
| teen | ≤ 30 | ≤ 6 | 76-86 |
| adult (bosses too) | ≤ 30 | ≤ 6 | 63-105 |

**What the checks say.**

- `check`: for a new hero, one error per hard threshold missed, with the numbers ("hair mass 1.62 < 1.8 (study
  measure); body 1.41 < 1.6"). For every hero, made ones too, a NOTE line with mass, body, lod and bangs.
- `validate`: budgets as today (300, 130).
- tie check: the slabs keep off existing planes; the check is the backstop.
- `lint`: static rules on the new parts; `lint --artpass` puts each `hair_mass` part over each hair part on the six
  bases.

**Tests** (`tools/herogen/tests/test_hairmass.py`):

1. Synthetic: one 10x10 box → mass 1.0; an 18 px wide box → 1.8; a 2x10 box rotated 90 degrees about z counts
   10 px wide for rot and body and 2 px for mass.
2. Pinned table: the 18 made ids give the mass, body and lod of section 0 within ±0.01.
3. Volume is monotonic, on **every** hair part (not one test hero): `body` strictly rises over volume 0, 0.5, 1.0,
   1.5.
4. Layer order, on every hair part at volume 0 and 1.5: each head ring's strands have their outer face (at the anchor,
   from the head axis) exactly `volume` further out (±0.01) and their inner face where it was, each side line's the
   same along `out`, a tail's cubes move whole by `volume`, every other cube is unchanged, and the rank order of the
   moved groups' outer extents is the same at both volumes. The classes are 2.2's rule written out in the test, not
   read from `gen`.
5. No holes: in front, side and top orthographic renders (4 screen pixels per model pixel) of each hair part alone on
   `adult_f`, the enclosed transparent area in regions of at least one model pixel does not increase from volume 0 to
   1.5 (the rings do not open a gap to the cap). Smaller regions are raster cracks between strands (up to 7 screen
   pixels at volume 0).
6. Add-ons count: a test hero with `hair/short_crop` and `hair_mass/side_swell` reaches lod ≥ 1.4.
7. The `hair_mass` parts are form-independent (the check `test_style.test_head_parts_are_form_independent` makes for
   `hair/`, here in `test_hairmass.py`).
8. Off path: volume is ignored when C is off (frozen golden).
9. Heavy bangs never cover the eye rows (clear-face rule).
10. `bangs` on the 18 made ids is recorded and pinned (like test 2) once step 2 has measured it.

**Sabotage**:

1. Count only `hair/` (forget `hair_mass/`) → test 6 fails.
2. Measure mass on rotated cubes → test 2 fails (Benika gives 2.47, not 1.49).
3. Drop the LOD floor → the rule's negative test 5 (section 4) fails.
4. Volume applied without opt-in → `herogen frozen` and test 8 fail.
5. Heavy bangs not clipped → test 9 fails.
6. Volume by the old name list (`crown, inner, mid, back, side, lock, sidelock`) → test 4 fails on `bob` (`curl`) and
   `messy_short` (`nape`, `sideburn`).
7. Side lines left in place → test 4 fails on `short_crop` (`sideburn` buried under `mid`).

**Size: M.**

### 2.3 D: fringe and props

*Built in step 3 (2026-12-10); as built: `artgen.md`, "Art pass A-E", step 3. The text below now says what is built
where it changed: an edge may be a polyline (`points`), with outward set by its winding; pieces stand off in five
layers (`FRINGE_LAYERS`) so no two neighbours share a plane, and hang from 0.25 px above the edge; `material` may be
picked by a param; the parts' choices are numeric codes; the hem hangs from a wrap top's hem line by default (question
11: the legs pass through a fringe hung lower); the cuff's ring 1 has no inner side; the hem's bone is `fine_body` (the
rig has no hips bone); the props are plain cubes; the counts are measured (higher than the first estimates, the edges
stand off the body).*

**What.** A fringe generator (ragged rows of thin pieces along an edge) and a small props kit, all on `fine_` bones.

**Generator**: `gen.fringes(ctx, add_cube)`, driven by a new **part-file** key `"fringes"` (a list of groups, next
to `"strands"` and `"chains"`, not a key of the hero's part entry), called from `parts._add_cubes` after strands and
chains. Only the new parts in `trims/` and `props/` use it, so no existing part file changes.

| field | meaning | range | default |
|---|---|---|---|
| `name` | piece name prefix | | required |
| `bone` | body bone | | required |
| `from`, `to` | the edge's end points (expressions over base dims) | | required (or `points`) |
| `points` | the edge as a polyline (built: a hem's front and sides, a ring); outward is (dz, -dx) per segment, so an edge drawn from the hero's right to the left faces the front | | |
| `pitch` | spacing along the edge, px | 0.75-1.5 | 1.0 |
| `len` | piece length range, px | 0.75-3.0 each end | [1.0, 2.0] |
| `width` | piece width, px | 0.5-1.0 | 0.75 |
| `depth` | piece thickness, px | 0.25-0.5 | 0.25 |
| `tilt` | largest random tilt, degrees | 0-25 | 12 |
| `hang` | `"down"` from a lower edge, `"out"` from a collar | | `"down"` |
| `offset` | out from the surface, px | ≥ 0.05 | 0.05 |
| `max` | most pieces | 1-24 | 24 |
| `seed` | per group, xor the hero entry's `seed` | int | 0 |
| `mirror` | also on the other side | bool | false |
| `material`, `tone`, `slot`, ... | the pieces' cube fields; `material` may be `{"pick": <expression>, "from": [names]}` (built), `tone` a list cycled per piece | | `cloth` |

- Pieces = `min(max, floor(edge length / pitch) + 1)`. An edge shorter than `pitch` gets one piece. As built they
  are `pitch` apart and centred on the edge, spread over it when `max` cuts them; lengths come in 0.25 px steps.
- Seed: `seed_of(ctx.pid) ^ entry.seed` (built: `^` the group's `seed`), then the group's name and the piece's index
  along the edge (stable, since the part defines the edge).
- As built, a `"down"` piece hangs from 0.25 px above its edge (`FRINGE_ROOT`: no gap shows under the garment's
  edge), turned by its tilt about the surface normal, so it stays exactly its offset off the surface; and `offset`
  gets 0, 0.1, 0.2, 0.05 or 0.15 px more, cycled along the edge (`FRINGE_LAYERS`), so pieces up to four apart never
  share a plane (no z-fight, no merged tone under A).
- Every piece goes on `fine_<bone>` through `parts._target_bone(ctx, bone, fine=True)`. The generator rejects
  `"fine": false`. That reuses the garment's `fine_` bone when it exists and otherwise adds one (`rig.nested_bone`):
  at most one new bone per edge bone (`fine_hips`, `fine_forearm_l/r`, `fine_shin_l/r`, `fine_chest`), and props add
  at most one bone each (a pouch flap hinge). D's bone cost is at most 6. *As built: `fine_body` in place of
  `fine_hips` (the rig has no hips bone; the hips cube is on `body`), no hinge bone (the flap is a fixed cube), and the
  props reuse the edges' bones, so the kit at its defaults adds exactly those six; a prop worn in the hair (`at` 2)
  adds `fine_head`.*

**New parts** (new categories; not on any committed sheet; `accessories/rope_belt` and
`accessories/prayer_beads` stay as they are):

| part | what | params | `occupies` | cubes |
|---|---|---|---|---|
| `trims/hem_fringe` | along the hips' or a robe's lower edge | `edge`: front, front_sides, ring; `material`: cloth, fur, paper | `trim_hem` | per table below |
| `trims/cuff_fringe` | round a sleeve end | `sleeve` as in `outfit_top/wrap_top`; `ring`: front half or full | `trim_cuff` | per table |
| `trims/collar_fringe` | round the neck at the chest top, `hang: "out"` | `material` | `trim_collar` | 8-12 |
| `trims/boot_fringe` | round a shin top | `material` | `trim_boot` | 6-12 per leg |
| `props/knot_cord` | a cord with one knot and two tails | `at`: neck, wrist, hair | `prop_cord` | 5-7 |
| `props/pouch` | a box pouch with a flap and a strap | `at`: hip_l, hip_r, chest_strap | `prop_pouch` | 4-6 (body may be LOD: 1) |
| `props/bead_string` | 5-9 beads on a short cord | `count`, `at`: wrist, neck, hair | `prop_beads` | count + 1 |
| `props/lacing` | X lacing over a closure | `rows` 2-5, `at`: chest, forearm, shin | `prop_lacing` | 2 per row |

*As built (step 3), the choices are numeric codes (part params are numbers), with these defaults and additions:*

| part | params as built (default) | cubes as built |
|---|---|---|
| `trims/hem_fringe` | `edge` 0 front, 1 front and sides, 2 ring (1); `material` 0 cloth, 1 fur, 2 paper (0); `pitch` (1); `lift` 0-2 (1.75) and `standoff` 0-1 (0.25): the hem line's height over the hips' lower edge and its distance out from the hips | table below |
| `trims/cuff_fringe` | `sleeve` 0.4-1 (1); `ring` 0 front half, 1 the cuff less its inner side (0; a full ring's inner side passed through the wrap top's hem on chibi, up to 1.4 px); `material`; `pitch`; offset 0.22 | table below |
| `trims/collar_fringe` | `material`; `pitch` (1.25); `standoff` 0.15-1 (0.25); `lift` 0-1 (0) | 9-12 |
| `trims/boot_fringe` | `boot` 0.3-1 (0.75); `standoff` 0-1 (0.6); `material`; `pitch`; the outer side and front of each shin | 8-10 per leg |
| `props/knot_cord` | `at` 0 neck, 1 right wrist, 2 hair (0); `standoff` | 7, 6, 5 |
| `props/pouch` | `at` 0 right hip, 1 left hip, 2 chest strap (0) | 4 (the body LOD) |
| `props/bead_string` | `count` 5-9 (7); `at` 0 right wrist, 1 neck, 2 hair (0); `standoff` | count + 1 |
| `props/lacing` | `rows` 2-5 (3); `at` 0 chest, 1 forearms, 2 shins (0); `standoff` | 2 per row at the chest, 4 per row on the forearms and shins (both sides) |

`occupies` is a static list in the part file, so a tag cannot depend on `at`: one tag per part, and a hero wears each
of these parts once (parts.py refuses a repeated tag unless the entry is a phase part). Every part declares its tag,
or `lint.static_check` (and `test_partslib.test_static_lint_rules`) fails. Each part is also built alone on every
base by `test_style.test_every_part_on_every_base` (over the parts it `requires`, if any), so each must build and
pass the geometry checks there. `cuff_fringe` declares `"requires": ["outfit_top/wrap_top"]` so lint and the kit
sheet show it on a sleeve; the others build alone on the base's own edges.

Fringe pieces per edge at pitch 1.0, measured on the built parts at their defaults (step 3; the first estimates,
from the bare base dims, were 7-9, 15-18, 6-8 and 11-15: the built edges stand 0.25-0.3 px off the body):

| edge | chibi_f | chibi_m | teen_f | teen_m | adult_f | adult_m |
|---|---|---|---|---|---|---|
| hem, front | 8 | 8 | 8 | 9 | 9 | 10 |
| hem, front and sides | 17 | 17 | 17 | 18 | 19 | 20 |
| hem, ring (`max` 24) | 24 | 24 | 24 | 24 | 24 | 24 |
| cuff, front half, both arms | 14 | 14 | 14 | 16 | 16 | 18 |
| cuff, ring 1, both arms | 20 | 22 | 22 | 22 | 22 | 26 |
| collar | 9 | 9 | 9 | 10 | 10 | 12 |
| boot, both legs | 16 | 16 | 16 | 18 | 18 | 20 |

**Cost (budget).** At most 40 cubes per hero, all `fine_` except at most 2 LOD (prop bodies), and at most 6 new
bones. Per form: adult 40, teen 36, chibi 28 (shorter edges). `fine_` cubes are hidden beyond 20 blocks and do not
count toward the 130 LOD cap; the 300-cube and 100-bone caps apply (`assemble` enforces both; made heroes reach 95-98
bones, which is why a new hero plans D's bones from the start). *As built, the rule holds 40 cubes and 2 LOD on every
form; the per-form figures are not enforced (a chibi with the hem and the cuff at their defaults has 31).*

**What the checks say.**

- `validate`: budgets as today.
- tie check: `offset` ≥ 0.05 px keeps pieces off the garment's plane; tilt makes coplanar pieces rare.
- Leg clipping: no automatic rule exists for skirts and hems (`grips.animation_problems` covers weapon props only).
  The D agent looks at the walk and run GIFs of a test hero with a hem fringe (open question 11). *Done in step 3:
  hung at the hips' lower edge the thighs pass through the front pieces (up to 1.75 px running over trousers); hung
  from a wrap top's hem line, the default as built, 0.33 px at most walking and running, 0.46 in the combat stance;
  no rule (question 11).*
- `lint`: static rules on the new parts; `lint --artpass` puts each on the six bases.

**Tests** (`tools/herogen/tests/test_fringes.py`):

1. Count: the formula above for edges of 0.5, 1, 7.5 and 30 px, with and without `max`.
2. Determinism: two builds are equal byte for byte.
3. Every piece is on a `fine_` bone; LOD count unchanged by a fringe.
4. Every length within `len`; every tilt within ±`tilt`; every piece `offset` off its surface.
5. `mirror` gives mirrored pairs.
6. The committed sheets do not change: none of `hair_mass`, `trims`, `props` is in `partsheet.HEAD_SHEETS`,
   `BODY_SHEETS` or `DETAIL_SHEET`.
7. `lint.static_check` is clean for every new part, and each declares the `occupies` tag of the table.
8. Every part file added in this pass is in `artpass.ARTPASS_CATEGORIES` (`hair_mass`, `trims`, `props`): the set
   of part ids outside those categories equals the baseline's.
9. Bones: a test hero wearing every D part of the table (one of each) adds at most 6 bones over the same hero
   without them.

**Sabotage**:

1. Pieces on a non-`fine_` bone → test 3 fails.
2. `random.random()` with no seed → test 2 fails.
3. `offset` 0 → test 4 fails, and the tie check of `lint --artpass` fails.
4. A prop placed in `accessories/` → test 8 fails, and `parts-previews --check` fails (the details sheet changes).
5. `max` ignored → test 1 fails.
6. A part without `occupies` → test 7 and `test_partslib` fail.
7. Each piece on a new bone of its own → test 9 fails.

**Size: M** (generator S, kit M). New sheet: `docs/heroes-v2/previews/artpass/kit.png`
(`herogen artpass-previews --kit [--check]`).

### 2.4 E: a tapered torso

*Built in step 4 (2026-12-10); as built: `artgen.md`, "Art pass A-E", step 4. The text below now says what is built
where it changed: with 4 pieces `waist_lo` is 0.875 px tall, not 1 (at 1 px its top lay in the plane of
`outfit_bottom/flared_skirt`'s band top, and `lint --artpass` found the two z-fighting); the covered NOTE is
geometric (only `armour/breastplate` hides `chest_lo`; the robes paint the pieces) and comes from `herogen check`;
the pieces are the base body for the painter's groups, A, the weapon check and the skeleton (`artpass.is_body`);
every cube after them, the parts' too, comes 1 or 2 later in `order`; the E sweep takes the parts only; the cost is
measured.*

**What.** The chest and waist boxes become 3 or 4 stepped pieces that narrow to the waist, inside the base's own
envelope.

**Today** (`herosrc/bases/_template.json`): `chest` (chest_y to chest_top, chest_w x chest_d), `bust` (on the
chest's front; female teen and adult bases), `waist` (waist_y to chest_y, waist_w x waist_d), `hips`. For
`adult_f`: chest 7.5 x 4.5 from y 31 to 39.5, waist 6 x 4 from 27.5 to 31, hips 8 x 4.5 from 24.5 to 27.5, bust
5.5 x 2.5 x 1 from y 33.5 to 36.

**Pieces** (expressions in `herosrc/artpass/torso.json`, in the style of `bases/_template.json`):

- `split` = `chest_y + bust_y` when the base has a bust (so the bust stays against the upper piece), else
  `chest_y + 0.35 * (chest_top - chest_y)`, rounded to 0.25.
- `chest`: split to chest_top, chest_w x chest_d. Same name, so every existing paint op still finds it.
- `chest_lo`: chest_y to split, (chest_w - 2 taper) x (chest_d - depth_taper), `alias: "chest"`.
- `waist`: waist_y to chest_y, (waist_w - taper) x (waist_d - depth_taper).
- With `pieces: 4`, `waist` runs from waist_y + 0.875 to chest_y, and `waist_lo` (`alias: "waist"`) from waist_y to
  waist_y + 0.875 (as built; the plan said 1 px, whose top lay in the plane of `outfit_bottom/flared_skirt`'s band top
  at waist_y + 1: 0.875 lies between the garment edges at waist_y + 0.75 and + 1), at width
  `min((waist_w - taper + hips_w) / 2 - 0.25, waist_w)` and depth waist_d: a step back out toward the hips, never
  past the base waist. (Without the `min`, the female bases come out wider than their waist,
  5.75 against 5.5 on teen_f and 6.5 against 6.0 on adult_f, and adult_f's base would poke 0.1 px through
  `outfit_bottom/long_skirt`'s band, which is `waist_w + 0.3` wide.)
- Every piece is inside the base box it replaces (never wider or deeper), so armour and robes made for the base
  still cover it. A probe of the formulas over pieces 3 and 4, taper 0.25-1.0, depth_taper 0-0.5, the four teen and
  adult bases and their three builds (288 cases) finds no piece outside its box and the bust always on the upper
  piece. Pieces stay on the existing `chest` and `waist` bones. No new bones.

With the defaults (taper 0.5, depth_taper 0.25), y ranges and width x depth:

| base | chest | chest_lo | waist (3 pieces) | waist_lo (4 pieces) |
|---|---|---|---|---|
| teen_f | 27.5-32.5, 6.5 x 4 | 25.5-27.5, 5.5 x 3.75 | 22.5-25.5, 5 x 3.25 | 22.5-23.375, 5.5 x 3.5 |
| teen_m | 28-32.5, 7.5 x 4 | 25.5-28, 6.5 x 3.75 | 22.5-25.5, 6 x 3.25 | 22.5-23.375, 6.5 x 3.5 |
| adult_f | 33.5-39.5, 7.5 x 4.5 | 31-33.5, 6.5 x 4.25 | 27.5-31, 5.5 x 3.75 | 27.5-28.375, 6 x 4 |
| adult_m | 34-39.5, 9 x 5 | 31-34, 8 x 4.75 | 27.5-31, 7 x 4.25 | 27.5-28.375, 7.5 x 4.5 |

(Standard build dims, from the probe `revise/tools/e_clamp.py`, as built and pinned in test 1, with `waist_lo` 0.875
px tall; with 4 pieces `waist` itself runs from waist_y + 0.875.
At the default taper `waist_lo` equals the base waist's width on all four bases; the `min` bites on the female bases,
and on the male bases at taper below 0.5, where the formula gives `waist_w + 0.125`. Slim and large builds go through
the same expressions.)

**Code.**

- New `tools/herogen/torso.py`: `apply_torso(model, spec)` replaces the base cubes `chest` and `waist` in place:
  the pieces go into `model.cubes` at the index of the cube they replace, and then every cube's `order` is renumbered
  0..n-1 (`rig.add_cube` sets `order = len(cubes)`, so remove-then-append would leave duplicate orders, and `order`
  drives the geo cube order, the UV tie-break and the painter's per-face hash). It runs before any part, so only base
  cubes are renumbered. (As built: every cube added after it, the parts' too, then comes 1 or 2 later than without E,
  so the parts' fur tufts and fold lines, which `Painter.material_tone` keys on `order`, differ from the same hero
  without E; test 9 pins the shift.) Pieces have part id `artpass/torso`, slot `base_top`, material cloth. Part id, not `"base"`: `uvpack.pack` puts
  base cubes in the fixed `uv_template.base` area, which is sized for the template's cubes. Called from
  `build.assemble` right after `Model(...)` and before the parts, only when `model.artpass.torso` is set.
- `rig.Cube`: new field `alias: str | None = None`. `rig.Model.cubes_matching`: a cube matches when
  `fnmatch(name)` or (`alias` and `fnmatch(alias)`). The painter's `op_cubes` come from `cubes_matching`, so outfit
  paint ops such as `["chest", "bust", "waist"]` (`outfit_top/wrap_top`, `kimono_top`) paint the new pieces.
- **Outline grouping.** `Painter.resolve` puts non-hair cubes in one outline region per slot only when
  `cube.part == "base"`; any other cube is its own region, outlined against its neighbours. With part
  `artpass/torso`, a bare torso would get outline rows between `chest`, `chest_lo` and `waist`. So `resolve` groups
  a cube by slot when `cube.part in ("base", torso.PART_ID)`. No made hero has a cube with that part, so its output
  does not change.
- **Not a part file.** `artpass/torso` is only a label on the cubes. `apply_torso` never appends it to
  `model.parts_used`: `build.source_hash` calls `part_path()` on every non-inline id there, and
  `herosrc/parts/artpass/torso.json` does not exist. The E agent greps for every lookup keyed on `cube.part`
  (`part_path(`, `load_part(`, `split("/")` for a category, the parts sheets, lint) and makes each skip the label.
- The E agent also greps for `part == "base"` and name lookups of `chest` or `waist` (validate, the painter's
  `_rests_on_body` and `_ao_differs`, `parts.settle_leg_shells`, part offsets that read the chest cube) and keeps
  them working.
- **chibi**: E is a no-op with the NOTE "torso: chibi keeps the box; E is for teen and adult". Chibi torsos are
  6-6.5 px wide and 7 px tall; a 0.5 px step reads as noise there.
- When a worn part hides the torso, `herogen check` prints the NOTE "torso: covered by <part>; E does not show" (with
  the rule's other NOTEs, `artpass.problems` with the build). As built: the part that occupies `torso` and has an
  unrotated cube enclosing `chest_lo`; today only `armour/breastplate`. The plan also named the category `robes`, but
  the robes, like the tops, paint the base boxes and so the pieces through their alias: E shows under them.

**Cost.** +1 cube (3 pieces) or +2 (4 pieces), all LOD (the body). Per form: adult +1/+2, teen +1/+2, chibi 0. UV:
a few more texels in the parts area. *Measured (step 4): the pieces take 288 / 318 texels (3 / 4 pieces) against the
two boxes' 266 on teen_f, 396 / 456 against 354 on teen_m, 486 / 534 against 442 on adult_f, 560 / 644 against 526 on
adult_m; the texture stays 256 x 128.*

**Will it read?** At render scale 0.56 (`rig_v3.json` `render.scale`) the default 0.5 px step is 0.28 world px. The
review gate (step 7) compares E on and off at 1x in-game scale; if the step does not read, the default taper becomes
1.0 (question 19), which the probe above already covers.

**What the checks say.**

- `validate`: budgets as today.
- tie check: stacked pieces touch on horizontal planes, as chest and waist do today. At the default taper,
  neighbours differ in width by at least 0.5 px. At taper 1.0 on a teen, `chest_lo` and `waist` can be equally
  wide; their side faces then share a plane but only touch along a line, so nothing overlaps.
- `lint --artpass` builds every `outfit_top`, and every part with a cube at `waist_y` (`outfit_bottom/*`,
  `accessories/belt`, `sash_obi`, `sash_bow`, `rope_belt`, `apron`, `armour/breastplate`, `robes/*`; the list is
  `grep -l waist_y herosrc/parts/*/*.json`), on the teen and adult bases with E on (3 and 4 pieces), with the tie check
  and a clipping check: no torso piece pokes through a garment cube that covered the base box it replaces. *As built:
  36 parts (the 34 part files that mention `waist_y` and the two `outfit_top` parts that do not), 288 builds and
  checks; not the sample outfits (the `kagenori` outfit is at the 130 LOD cap, which E's LOD pieces pass).*

**Tests** (`tools/herogen/tests/test_torso.py`):

1. Pieces for teen_f, teen_m, adult_f, adult_m with 3 and 4 pieces: names, sizes, y ranges as the table; every
   piece has `part == torso.PART_ID` and its UV rectangle lies in the parts area, not `uv_template.base`.
2. Envelope, swept: pieces 3 and 4 × taper 0.25, 0.5, 0.75, 1.0 × depth_taper 0, 0.25, 0.5 × the four bases × the
   builds standard, slim and large: no piece wider or deeper than the base box it replaces (teen_f and adult_f at 4
   pieces are the cases the `min` exists for).
3. Bust contact: the bust's back face z equals the upper chest piece's front face z, and its y range is inside
   that piece.
4. Alias paint: `outfit_top/wrap_top` on adult_f with E: every texel of `chest_lo`'s north face is in the outfit's
   main or trim colour, none in `base_top`.
5. Chibi no-op: the cube list is identical with and without E on chibi_f and chibi_m.
6. Off path: `apply_torso` never runs without the block (frozen golden; patched to raise).
7. No outline inside the torso: on a bare adult_f with E, the texel rows where `chest` meets `chest_lo` and where
   `chest_lo` meets `waist` hold no outline tone.
8. `model.parts_used` never contains `artpass/torso`, and `source_hash` of an E hero lists `herosrc/artpass/torso.json`.
9. Order: after `apply_torso` the `order` values of all cubes are unique and run 0..n-1, on the four bases with 3 and
   4 pieces, and the pieces sit where `chest` and `waist` were.

**Sabotage**:

1. Split above the bust's bottom → test 3 fails.
2. A piece wider than chest_w, or `waist_lo` without the `min` → test 2 fails.
3. No alias → test 4 fails (`chest_lo` in the base_top colour).
4. Pieces as part `"base"` → test 1 fails (part and UV area). (The base area does not overflow: the pieces fit it on
   all four bases, so only the part assertion catches this.)
5. E applied on chibi → test 5 fails.
6. Group torso pieces by name in `resolve` → test 7 fails.
7. Append `artpass/torso` to `parts_used` → test 8 fails (`parts_used` contains it). Nothing raises: `source_hash`
   skips a missing file and `part_path` does not check existence. *As built: appended in `apply_torso`, the first part
   applied raises (`parts._check_tags` loads every worn id: "herosrc/parts/artpass/torso.json: file not found"), so
   test 8 errors; appended after the parts, nothing raises and test 8's own assertion fails.*
8. Remove and append instead of replacing in place → test 9 fails (duplicate orders).

**Size: S** (with the two traps above, close to M).

## 3. B: emote symbols, a shared overlay

*Built in step 5 (2026-12-10), the tool side (3.1-3.8; 3.9 is the Java round's); as built: `artgen.md`, "Art pass
A-E", step 5. The text below now says what is built where it changed: five symbols are larger than first planned
(3.1's table gives the built sizes); the darker tone is a rim on filled shapes and shading on thin strokes, not a full
outline; every pivot is (0, 0, 0) and each symbol is built with its cubes' bottom centre there; the picture is on the
north face and the south face mirrors it; `hidden_by_default` lists the eight bone names (not the glob `sym_*`); the
crown is measured in the head's own frame with inflate counted, and leaves out the artifact bones `visual.json` lists
as well as the `artifact_` ones; the placement numbers live in the source and the map; the previews are drawn unlit
(by `render/overlay_sheets.py`, a file beyond the brief's list); `test_overlay.py` has 20 tests.*

B is one shared geometry and texture that the renderer draws above any hero's head. No hero file holds its bones,
so it reaches the made heroes without changing their files (the lead's choice in `reference-study-2.md` 4).

### 3.1 The eight symbols

Each symbol is justified by a name that already exists in our code: the emote clips of `HeroActions` (a private
array, reached through the public `HeroActions.actionCode(String)` and `actionName(int)`) and the public
`HeroActions.MOODS` (Java), `face.MOODS` and the clips of `herosrc/anim/core/emotes.json` (Python).

| symbol | shape as built (model px, 1 px deep; cubes) | shown for | the names it answers |
|---|---|---|---|
| `anger` | four bent bars in a cross, 6 x 6; 8 cubes | `emote.angry`; mood `angry` on entry, 2 s | emote and mood "angry" |
| `gloom` | a small grey cloud with two slanted drops below a gap, 7 x 7 (planned 7 x 5); 8 cubes | `emote.sad`; mood `sad` on entry, 2 s | emote and mood "sad" |
| `question` | "?", 5 x 7 (planned 4 x 7); 6 cubes | `emote.think` | `emote.think`; the spyglass plays it (`HeroActions`: SPYGLASS → `emote.think`) |
| `exclaim` | "!", 2 x 7; 2 cubes | mood `surprised` on entry, 1.5 s | mood "surprised" |
| `sparkle` | a four-point star and a small one, 8 x 8 (planned 7 x 7); 8 cubes | `emote.cheer`, `emote.laugh`; mood `happy` on entry, 1.5 s | the horn plays `emote.cheer`; mood "happy" |
| `sweat` | one drop, 5 x 6 (planned 3 x 5); 4 cubes | `emote.shrug`; mood `flustered` on entry, 2 s | `emote.shrug`; "flustered" (mood `tired` already has the sweat-drop cheek frame on the face) |
| `zzz` | two stepped Z's (4 x 4 and 3 x 4), 8 x 8 (planned three, 7 x 7), bobbing; 8 cubes | mood `asleep`, for as long as it lasts | mood "asleep" |
| `ellipsis` | three dots cut out of a small speech bubble with a tail, 7 x 5; 8 cubes | `emote.talk` | `emote.talk` |

The planned sizes did not read at 1x on a hero (artgen step 5): the 3 x 5 drop was a speck, the 4 x 7 "?" too thin,
the 7 x 7 star a cross, three Z's in 7 x 7 read as "I I", and drops touching the cloud read as legs. 52 cubes in all.

- **Not shown**: `emote.greet`, `bow`, `wave`, `personal.1-3`, `founding` (the body says it), and the moods
  `calm`, `focused`, `determined`, `hurt`, `tired`, `smug`. The fight moods would add noise in every fight; hurt and
  tired already show on the face.
- **Priority**: an emote clip's symbol, then `asleep`, then a mood's entry symbol. One symbol at a time.
- **Which moods actually occur.** `MoodRules.pick` gives only calm, hurt, asleep, focused, determined and tired.
  Angry, sad, happy, surprised, flustered and smug reach the client only as a forced mood: an operator's
  `setForcedMood` (`HeroCommands`) or a state's face (`HeroCombat.stateMood`, HEROES_V2 12.9). So in natural play
  today the emote clips and `asleep` are what show symbols; the mood-entry rows wait for whatever later sets those
  moods. B adds no new mood triggers (question 15).
- **Originality**: the reference had an anger mark, hearts, a sweat drop, "zzz", "!" and "?". Five of ours are
  common comic marks that any artist uses. We drop hearts (no mood of ours means affection) and add gloom, sparkle
  and ellipsis from our own clips. Every shape is drawn on our pixel grid in our colours; nothing is traced.

### 3.2 Source and outputs

- **Source**: `herosrc/overlay/emote_symbols.json`: each symbol's cubes in px, the colours (fixed: anger `#D8433A`,
  gloom `#6F7A8C`, question and exclaim `#F2D04B`, sparkle `#F6E7A1`, sweat `#7EC8E8`, zzz `#CFD8F0`, ellipsis
  `#FFFFFF`; one tone darker, `palette.ramp` tone -1, as a rim on filled shapes and shading on thin strokes), the
  `map` (emote and mood names → symbol, show mode, seconds), `not_shown`, `priority` and `placement` (3.3, 3.4). As
  built each symbol is an 8 x 8 picture (`#` the colour, `o` the darker tone) and its cubes as [x, y, w, h] in the
  picture's pixels, which must cover exactly the drawn pixels.
- **Code**: `tools/herogen/overlay.py` (`build_overlay() -> {path: bytes}`, `check() -> [problems]`,
  `OUT_DIR`, the crown rule), `tools/herogen/render/overlay_sheets.py` (the previews), CLI
  `herogen overlay [--check] [--no-previews]`.
- **Output this round** (committed, outside `src/`): `tools/herogen/staging/overlay/emote_symbols.geo.json`,
  `emote_symbols.png`, `emote_symbols.map.json`. `overlay --check` compares them with a fresh build. Not `build/`:
  it is gitignored and `gradle clean` wipes it, and a file that is not committed cannot be checked.
- **Java round**: the three files move to
  `src/main/resources/assets/factionclash/geo/overlay/emote_symbols.geo.json`,
  `assets/factionclash/textures/entity/overlay/emote_symbols.png` and
  `assets/factionclash/overlay/emote_symbols.map.json`. `overlay.OUT_DIR` changes in one place; the staging copies
  are deleted in the same commit.

### 3.3 Bone and texture layout

- Geometry format 1.12.0. One root bone `symbols` and eight child bones `sym_<name>`, every pivot at (0, 0, 0);
  each symbol is built with its cubes' bottom centre at the origin, so one anchor serves all eight.
- Each symbol has at most 9 cubes, 1 px deep, no rotation; at most 64 cubes in all.
- Texture 64 x 32. Row 0-7: one 8 x 8 picture per symbol at u = 8 i (density 1, flat colours, the darker tone as
  above). Row 8: each symbol's colour swatch, row 9 its darker swatch, at u = 8 i. Cube nets would not fit an 8 x 8
  cell, so the geometry uses per-face UV (format 1.12.0 allows it; GeckoLib and our `render/raster.py` read it): the
  north face of each cube (the side a camera in front of an unturned hero sees) maps to the part of the picture it
  covers, read the right way round from there; the south face maps the same rectangle with a negative width, so each
  texel sits on the same spot of both faces (mirrored from behind); the four thin sides map to the darker swatch.
- Hidden by default: geometry files have no visibility flag, so `emote_symbols.map.json` lists
  `"hidden_by_default"` with the eight bone names (`sym_anger` ... `sym_ellipsis`, an explicit list rather than a
  glob) and the Java layer hides them when it loads the model. At most one is unhidden at a time.
- Size: drawn at `OVERLAY_SCALE = 1.25` times the hero's render scale (read from `visual().renderScale()`, as
  `HeroRenderer` does; 0.56 in `rig_v3.json` today) times its `visual.json` `scale`. That is about 0.35 blocks for an
  8 px symbol on a scale-1 hero. The final size is clamped to 0.3-0.8 blocks. As built these numbers are the source's
  `placement` (`scale` 1.25, `size_blocks` [0.3, 0.8], `above_crown_px` 2, `right_px` 5), copied into the map.

### 3.4 Where it attaches (chibi to boss)

- **Anchor**: the head bone's animated transform in the current frame (so the symbol follows the head), plus
  (0, crown + 2 px, 0), plus 5 px to the camera's right, so it clears the name tag above the centre.
- **crown**: the highest y of any cube corner, with each cube's own rotation and its bones' bind-pose rotations
  applied, over the cubes of the head bone's subtree (hair, hats, horns, halo, `fine_` strands included), minus the
  head pivot. It is computed **per phase look**, with the renderer's phase rule (`HeroModel.plan`, mirrored in
  `render/scene.py`: a `pN_` bone from phase N on, a `p1_` bone only in phase 1); `artifact_` bones are left out (they
  come and go with what is worn; a head artifact above the crown may touch the symbol, accepted). Java computes it
  once per model and phase from the baked geometry and caches it by (hero id, phase). No hero file changes, so it
  works for the made heroes. Today the hair tops sit 2.82-6.13 px above the head cube; hats sit
  higher (`hat` bone at `head_y + 10`, `halo` at `head_y + 14` in `rig_v3.json`).
- **crown as built** (`overlay.crown`, the mirror the Java rule must match): measured in the head's own frame (the
  bind rotations of the bones below the head applied, the head's own and its ancestors' left out, as the symbol
  ignores head pitch and roll); each cube's inflate counted, as drawn; the phase look is `HeroModel.plan`'s rule in
  full: the `visual.json` phase map, then each phase look's show and hide lists up to this phase, the later winning,
  then `HeroLook.phaseOf`'s naming rule for a `pN_` bone the map does not list, and a hidden bone hides its children;
  left out are the bones `visual.json` lists under `bones.artifacts` and any `artifact_` bone. The 18 made ids
  measure 12.82-20.99 px (Ilsabet's and Kagenori's phase-2 hats raise theirs from 12.82 to 14.10 and 17.30); test 4
  pins them and artgen step 5 lists them. Ears, hats and horns set most of them, so the corners must be the rotated
  ones.
- **Upright**: the symbol turns to face the camera about the vertical axis only; head pitch and roll are ignored.
- **Scales**: one rule for every form. The head is 10 px on all three forms, so the symbol keeps its size next to
  the head. Bosses with `scale` above 1 get bigger symbols, up to the clamp.

### 3.5 Mapping by name

- Python (`overlay.py`) checks every name in the map against `face.MOODS` and the clip names of
  `herosrc/anim/core/emotes.json`. Java checks moods against `HeroActions.MOODS` and clip names with
  `HeroActions.actionCode(name)` (an emote name maps into the emote code range; `actionName` maps back), so the
  private emote array stays private. An unknown name is an error on both sides.
- **Telegraph poses**: `HeroActions.telegraphPose` plays `emote.cheer` for a HORN wind-up and `emote.think` for a
  SPYGLASS wind-up, with the same action code as the emote. The client cannot tell them apart without new synced
  data, so the symbol shows then too (sparkle on a horn, "?" at the spyglass). Both read as the cue they are; the
  Java round may hide symbols during a fight wind-up later if play shows noise (question 17).
- Java: a pure rule `logic/hero/EmoteSymbols.pick(String actionClip, String mood, int moodAgeTicks)` returns a
  symbol name or null. No new synced data: `DATA_MOOD` and `DATA_ACTION` already reach the client.

### 3.6 Distance

- Shown up to 32 blocks (client config `heroes.symbolDistance`, 0 turns symbols off). Beyond the 20-block LOD
  distance, this is what still reads when the face does not.
- Not shown for invisible heroes, in spectator view, with the HUD hidden (F1), or for a downed or dead hero.

### 3.7 Preview

`herogen overlay` also writes, and `--check` re-renders and compares:

- `docs/heroes-v2/previews/overlay/symbols.png`: the eight symbols, front and three-quarter view, at 8x.
- `docs/heroes-v2/previews/overlay/on_heroes.png`: each symbol above `style_tobin` (chibi), `style_wren` (teen),
  `natsuho_komezaki` (adult) and `the_wither` (boss), each at its own render scale, placed by the crown rule. These
  are new files; the made heroes are drawn from their committed or in-memory files and not changed.
- As built: both sheets draw the symbols unlit (the texture's own colours; the hero lit as in game), and on_heroes
  shows each hero three times per symbol: at 4 screen px per model px, at 1x, and the 1x row with each pixel repeated
  4 times. How the symbols are lit in game is the Java round's (3.9 task 4).

### 3.8 Python tests and sabotage (`tools/herogen/tests/test_overlay.py`)

1. Every name in the map is a known mood or emote clip.
2. Each symbol has at most 9 cubes, fits its 8 x 8 cell, and the total is at most 64.
3. `hidden_by_default` covers every `sym_` bone.
4. The crown rule (a Python mirror of the Java rule: rotated corners, per phase, the bone filter above) gives a value
   for each of the 18 made ids and each of their phases; pinned within ±0.01. A synthetic case: a cube rotated 45
   degrees on the head bone raises the crown by its rotated corner, a `p2_` cube counts only from phase 2, and a `p1_`
   cube only in phase 1.
5. `overlay.OUT_DIR` is outside `src/`.
6. Determinism: two builds are byte-identical.

As built `test_overlay.py` has 20 tests: these six (test 4 as five: the pinned crowns, with the committed files of
the twelve `herosrc/heroes` ids giving the same; a rotated corner and a bind rotation; the phase rule; artifacts and
bones off the head; the head's frame and inflate) and the as-built ones: the front shows each cell and the back its
mirror (`render/raster.py`), GeckoLib's own UV mapping puts each texel on the same spot of both faces (test_geckolib's
port), every symbol on the origin, the texture layout, the phase rule equal to `render/scene.py`'s, the placement,
`write_all` refusing outputs under `src/`, the problems' messages, a malformed source refused, and
`overlay --check --no-previews`. Test 2 also checks that the cubes cover exactly the drawn pixels.

Sabotage (in the sabotage worktree of 6.0): (1) a map entry `emote.angery` → test 1 fails; (2) a 10-cube symbol →
test 2 fails; (3) `OUT_DIR` set to the assets path → test 5 fails; (4) a symbol moved out of its cell → test 2 fails;
(5) one bone left out of `hidden_by_default` → test 3 fails; (6) crown from unrotated boxes → test 4's synthetic case
fails; (7) `p2_` bones counted in phase 1 → test 4 fails. All seven fail as written (step 5; sabotage 3 runs test 5
alone and never the writer).

**Size: S** for the tool, **M** for the Java round.

### 3.9 Java task list (the later round)

1. Move the three files into `src/main/resources` (3.2); `herogen overlay --check` then guards them there; delete
   the staging copies.
2. `HeroAssetCheck` / `HeroAssetsTest`: the overlay files exist; geometry 1.12.0; bones `symbols` and `sym_*`; at
   most 64 cubes; texture 64 x 32; every map name known (moods by `HeroActions.MOODS`, clips by
   `HeroActions.actionCode`).
2b. Confirm how GeckoLib 4.9.3 draws a model that has no animation file (the overlay has none): a render layer that
   bakes and draws the geometry directly, or a one-frame idle animation file built by `overlay.py`. Record the choice
   in HEROES_V2 4.6; if a file is needed, `overlay.py` gains it and `overlay --check` covers it.
3. `logic/hero/EmoteSymbols` (pure) and `EmoteSymbolsTest`: every emote and mood in the map, the priority, the entry
   timing, the asleep loop. List which mapped moods can occur in natural play (today only `asleep`; the others come
   from `setForcedMood` or `HeroCombat.stateMood`) and record it in HEROES_V2 4.6.
4. Client `HeroSymbolLayer` (a GeckoLib render layer on `HeroRenderer`): crown cache per (hero, phase), anchor, yaw
   billboard, size from `visual().renderScale()` and the clamp, 4-tick fade in and out, the zzz bob. Decide and note
   whether telegraph poses show symbols (3.5; default: they do).
5. Config `heroes.symbolDistance` (default 32, 0 off). If it is a common key, regenerate
   `docs/factionclash-common.toml`.
6. Name-tag clearance: screenshots of a hero with its name tag and each symbol, on a chibi, a teen, an adult and a
   boss. The symbol must not overlap the tag. The boss bar is part of the HUD, so it cannot overlap; confirm and
   note it.
7. Render measurement with symbols on: HEROES_V2 14.7 lineups of 1, 16 and 64 heroes, every hero showing a symbol,
   with `-Dfactionclash.heroRenderStats`, compared with the CP1 numbers.
8. Docs: HEROES_V2 4.6 (moods) and the B row of 15.10; README, BALANCE and HANDOFF go through the lead.

## 4. The enforcement rule

*Built in step 0b (2026-12-03, `6f3055c`), except what later steps add: C's thresholds, the hair NOTE (every hero
checked with its build, made ones too), the helmet waiver and negative tests 3, 5 and 11 were built in step 2
(2026-12-10), and negative test 2 was built in step 3 (2026-12-10; the D rule needed no change for the real parts).
Step 4 (2026-12-10) built E without changing its rule; E's two NOTEs (2.4) come with the rule's NOTEs from
`problems`. As built: `artgen.md`, "Art pass A-E", steps 0b, 2, 3 and 4. C is checked per look as written below: each phase look's
visible cubes (the bones it hides, as the game hides them); a look that shows a helmet is waived, with one NOTE.*

**Where**: new `tools/herogen/artpass.py`.

```python
# tools/herogen/madeset.py (step 0a; a leaf module: no herogen imports)
MADE_IDS = (
    "_fallback", "ambrose_nettlewick", "benika_akagane", "hinae_shirasuzu", "ilsabet_frostmere",
    "kagenori_tsurumine", "natsuho_komezaki", "style_garrick", "style_maren", "style_rowan", "style_tansy",
    "style_tobin", "style_wren", "test_rig", "the_ender_dragon", "the_wither", "tobimaru_usugumo", "yugen_kagaribi")
MADE_IDS_SHA256 = "eac688d6c6889cb187b6cf546f3d092fd2500917c13cf3f38dc3035c942a47a1"

# tools/herogen/artpass.py (step 0b)
GRANDFATHERED = frozenset(madeset.MADE_IDS)
```

Exactly the ids that have a source at `c4f62b1` (12 in `herosrc/heroes`, 6 in `herosrc/style`). Never extended. One
list, in a leaf module: `build` imports `artpass` (1.2) and `frozen` imports `build`, so the list cannot live in
either without an import cycle in the chain the Java unit suite loads.

**`problems(hero_id, hero, built) -> (errors, notes)`**:

- A grandfathered id with `art.artpass` → error: "<id> is a made hero (owner, 2026-12-02: 'no need to rework the
  heroes already made'); it keeps its art: remove art.artpass".
- A grandfathered id without it → no error; one NOTE with its hair numbers.
- Any other id (a new hero, the demo) → one error listing what is missing: "<id>: new heroes use the art pass
  (owner, 2026-12-02; docs/heroes-v2/notes/artpass-ae.md): <missing>". `<missing>` names each of:
  - no `art.artpass` block, or `tones` absent (A);
  - a C threshold missed, with the numbers (C);
  - no worn part from `trims/` or `props/`, or fewer than 8 cubes from them (D);
  - `torso` absent on a teen or adult base (E; chibi is exempt);
  - a budget over: C more than 30 cubes or 6 LOD, D more than 40 cubes or 2 LOD, E more than 2 (all).

**Where it runs**:

- `herogen check` (`cli.cmd_check`) for every id it checks, after the file rules. `check --artpass` also checks the
  demo ids (`build.artpass_ids()`).
- In the unit suite: `test_artpass_rule.test_every_source` runs `artpass.problems` on every id of
  `build.hero_ids() + build.style_ids() + build.artpass_ids()`; every id outside `GRANDFATHERED` must have no errors
  and every grandfathered id must have no `art.artpass` block. So the rule holds even where nobody runs the CLI.
- `herogen build` in write mode refuses a `herosrc/heroes` id with errors, so a new hero cannot reach `src/` without
  the pass. (A Java-round or batch agent adding a hero meets it there.) This is the third of the three write-mode
  rules of 1.6: the art-round lock first, then "fixtures never reach src/", then this one. Gradle's
  `verifyHeroAssets` runs `herogen check --all`, so the rule also runs in the Java build for the `herosrc/heroes`
  ids.
- Never in `assets.check_committed`: `HeroAssetsTest` compares that function's problems and notes with the Java
  checker's, message for message, so one new NOTE there would fail the Java suite. `assets.py` is not edited.

**Waivers**: one, for helmets (owner, 2026-12-03: "There can be helmet", answering the lead's note that the
default of question 3 left no room for a helmeted hero). A look whose worn headwear is a helmet is exempt from C's
hair thresholds (`mass`, `body`, `lod` and the bangs NOTE), because the helmet covers the hair; A, D and E still
apply to that hero, and C's budget still counts any `hair_mass` part it wears. A helmet is a part in
`artpass.HELMETS` (step 2): today `headwear/kabuto` and `headwear/visored_helm`, listed by id because their files may
not change (1.4), plus any new part file that declares `"helmet": true`. C is checked per look: a hero whose helmet
comes off in a phase look meets C in that look. If the build cannot measure a look on its own, the waiver applies
only when the helmet is worn in every look, and otherwise C applies to the hero as built (the rule fails closed). The
rule gives one NOTE naming the waiver. No other waiver: a bald or hairless new hero and a boss without a helmet meet
C like any other hero (the owner allowed helmets only). Negative test 11 covers it.

**Tests** (`tools/herogen/tests/test_artpass_rule.py`, started in step 0b with negative tests 1, 4 and 6-10; step 2
adds 3 and 5, step 3 adds 2, once the parts they need exist):

- Pin: test 5 of 1.5 (18 ids, the sha256 literal in the test file, the golden's `ids`, `GRANDFATHERED`), and every
  id in it has a source file. (Not compared with `hero_ids()`: a new hero must not be able to join the list by
  existing.)
- Negative tests:
  1. `style_garrick` copied in memory as `style_newcomer` → one error naming A, C, D and E.
  2. A test hero with every option except `tones` → an error naming A only.
  3. A test hero with `hair.volume` 0 and no `hair_mass` part → a C error with the measured numbers.
  4. `natsuho_komezaki` with `art.artpass` added in memory → the "made hero" error.
  5. A test hero whose only C add-on is fine (the LOD slabs removed) → a C `lod` error.
  6. `artpass.check_grandfathered(GRANDFATHERED | {"style_newcomer"})` → a problem (the pin catches a grown list).
  7. A chibi test hero without `torso` → no E error; the same hero on a teen base → an E error.
  8. The write guards of 1.6: `build` with no ids, `build natsuho_komezaki`, `build style_garrick` and `icons`, with
     the lock on, each refused with nothing written; with `HEROGEN_WRITE_SRC=1`, `build style_garrick` still refused.
  9. `test_every_source` with an in-memory extra source `style_newcomer` (no block) → it fails naming that id.
  10. A D part counted from `accessories/` instead of `trims/`/`props/` → no D credit: a test hero wearing only
      `accessories/rope_belt` and `accessories/prayer_beads` gets the D error.
  11. The helmet waiver (step 2): a test hero wearing `headwear/visored_helm` with `hair.volume` 0 and no
      `hair_mass` part → no C error and the waiver NOTE; the same hero without the helmet → the C error; a phase look
      that takes the helmet off → the C error for that look (or, if looks cannot be measured apart, for the hero); an
      in-memory part with `"helmet": true` counts as a helmet, one without the key does not; a helmeted hero missing
      `tones`, D or E still gets those errors.

## 5. The demo

*Built in step 6 (2026-12-11); as built: `artgen.md`, "Art pass A-E", step 6 (the name search and its verdict, the
difference checklist ticked, the numbers, the tests, the sabotage and the checks). The name stays Halden
(`style_halden`): the search found two minor same-name characters of other concepts, no match (5.1). The demo uses
E's default 3 pieces, not the 4 of 5.4's first table: with 4, `waist_lo`'s top shows 0.125 px above a wrap top's
hem (step 4). The twin also differs in the hair part's own strands (C's volume and heavy bangs), the cubes' order
and UV layout and the texture (5.3 now says so). 5.4 holds the measured numbers; 5.5 lists the sheets as
built (the lineup and the before/after sheet gained a 1x row).*

### 5.1 Who

**Halden**, `style_halden`: an original adult man (`adult_m`, standard build), a canal lock keeper. The name is
provisional until the name and concept search of ROSTER_PLAN 8 (steps 1-2), the first action of step 6: the id is
baked into file names and goldens, so a rename happens before any file exists.

- **Look**: a short swept mane in wheat gold with heavy side bangs (C); an olive oilcloth wrap coat over an
  unbleached linen shirt (the wrap top paints the torso, so E shows); slate trousers; leather tabi boots; brass trim.
- **D**: frayed oilcloth cuffs and a frayed coat hem (`trims/cuff_fringe`, `trims/hem_fringe`, material cloth), a
  leather pouch on a chest strap (`props/pouch`, `at: chest_strap`), X lacing at the coat's front closure
  (`props/lacing`, `at: chest`, 2 rows). Three kinds (frayed edges, a pouch, lacing) of the kit's five (fringes,
  cord, pouch, beads, lacing): no bead string and no knotted cord (the kit sheet shows those), so the demo does not
  carry the reference's whole prop vocabulary.
- **Face**: almond eyes with a ring iris and round pupil, inner highlights, bold brows, a fang grin (a chipped
  tooth); teal-green eyes.
- **Palette**: skin `#D9A982`, hair `#C7A15A`, eyes `#3F7F6A`, primary `#55613A` (olive), secondary `#CFC6A6`
  (unbleached linen), accent `#3E4A57` (slate), trim `#B89A4E` (brass), metal `#AEB6BE`, leather `#4A3424`.
  `palette.check_palette` gives no note for it (the first draft's oxblood `#7A2E2A` was a dark red, against the
  checklist below, and only 8% from the olive in greyscale, under the 15% rule). Linen against the nearest colours:
  delta-E 18.9 to the skin, 28.3 to the hair, 30.5 to the brass, 42.0 to the olive.
- **Animations**: style `fists` (he works the gates by hand), blink `calm`.

**Difference checklist against the reference** (each must stay true; the demo agent ticks it in artgen.md):

- a grown man, not a girl; no animal ears, no tail;
- no fur: the fringes are frayed cloth;
- no hood and no red or dark-hood palette (olive, linen, slate, brass);
- no rope belt with a front knot and a hanging pouch (he wears `accessories/sash_obi`; the pouch is on a chest
  strap);
- no necklace of teeth or beads, and no beads or knotted cord anywhere;
- no cross-laced boots and no wrapped bracers (tabi boots; the lacing is only at the coat front);
- short swept hair, not long hair with low bangs round a small face;
- of the reference's prop vocabulary (frayed edges, pouch, beads, cord, lacing) at most three kinds, placed
  differently (the pouch on a chest strap, the lacing on a coat front).

**Name and concept search** (ROSTER_PLAN 8 steps 1-2, first action of step 6): web searches for "Halden" with the
archetype words (lock keeper, canal, anime, game character, manga), and for the concept (an olive-coated lock keeper
with a wheat-gold swept mane, fists style). A hit on a character, a real person's persona or a published group with a
similar concept replaces the name (and the id) before any file is written; a concept match changes at least two of
palette, signature or silhouette. Queries and verdict go into the demo's artgen.md subsection. The visual review of
step 3 of ROSTER_PLAN 8 is the review gate (step 7).

*Step 6 (2026-12-11): eight web searches (the queries are in `artgen.md`, step 6). Two same-name hits, both minor
characters of other concepts on fan or tabletop wikis: an arena pitmaster of about 50 and a freight hauler. Neither is
a lock keeper, an olive-coated man with a wheat-gold mane or a fists fighter. Halden is also a Norwegian town and a
surname, a common name under ROSTER_PLAN 8 step 1. The concept search found no match. The name and the id stay.*

**Against the made set**: no made hero or fixture has wheat-gold hair or an olive primary. Eye shape almond is
used by `_fallback` and Ilsabet, mouth fang by none; the face differs from every made face in at least five
features (the demo agent runs `distinct.py` and records the counts).

### 5.2 Files and who reads them

- `herosrc/style/artpass/style_halden.hero.json`: the same top-level fields as the other fixtures (`format` 2,
  `archetype: "fixture"`, a `_comment` saying it is never shipped and not a roster hero).
- `build.hero_path` gains a third lookup, `herosrc/style/artpass/<id>.hero.json`, and `build.artpass_ids()` lists
  that folder. `build.style_ids()` keeps its top-level glob, so the six style previews, `StyleFixtureTest` (bases,
  unique eyes and mouths) and the style lineup do not change.

| consumer | how the demo joins it |
|---|---|
| `herogen check` (file rules, animation rules, ties, tail rule, art-pass rule) | `check --artpass` adds `artpass_ids()` |
| golden | its own `tests/golden/artpass_demo.json`, never the baseline |
| previews | `herogen artpass-previews [--check]` only |
| never shipped | test: demo ids are not in `hero_ids()`; `build style_halden` is refused (1.6) |
| `lint` | does not read it (lint is for parts and outfits) |
| `StyleFixtureTest`, style previews | do not read it (`style_ids()` unchanged) |
| Java | does not read it (Java reads only `herosrc/heroes` and `herosrc/rig`) |

### 5.3 The "off" twin

`artpass.off_twin(hero)` returns a deep copy with id `<id>_off`, `art.artpass` removed and every worn part of
`hair_mass/`, `trims/` and `props/` removed. It is built in memory with `build.build_files(id, hero=twin)`.

- As built (step 6), the twin differs from the demo in more than the removed parts. The torso pieces replace
  `chest` and `waist`: two pieces keep those names with the part id `artpass/torso`, and `chest_lo` is new. The hair
  part's own strands differ: C's volume moves 38 of them and heavy bangs adds 2. The cubes' order and UV layout and
  the texture differ too (A's tones; E's pieces painted where the chest and waist were). Every other cube keeps its
  geometry, and every bone of the twin is the demo's, in the same place. The demo adds `fine_body`, `fine_chest` and
  `fine_forearm_r/l` (`tests/test_artpass_demo.py`).
- It is not a file: it cannot drift from the demo, and a twin file would share the demo's face, which
  `StyleFixtureTest` forbids if it were ever moved up to `herosrc/style/`. (Question 4.)
- The rule never sees it: `check` runs only on ids that have files; `artpass-previews` builds the twin without
  checking it.

### 5.4 Cube counts

*Measured in step 6 (2026-12-11; the "budget" rows replaced, pinned in `tests/test_artpass_demo.py`).*

| | cubes | LOD | fine | source of the number |
|---|---|---|---|---|
| off twin (existing parts: `hair/messy_short`, `outfit_top/wrap_top`, `outfit_bottom/trousers`, `legwear/tabi_boots`, `accessories/sash_obi`) | 119 | 40 | 79 | measured (`proto_demo.py`, 2026-12-03; step 6 the same); 48 bones |
| + C: `volume` 1.25, `bangs: "heavy"` (+2 on `hair/messy_short`), `side_swell` (12), `back_swell` (7), `heavy_bangs` (5) | +26 | +4 | +22 | measured; the rule counts 24 cubes and 4 LOD (the `hair_mass` parts; the hair part's 2 bangs strands are its own) |
| + D: `cuff_fringe` front half at pitch 1.25 (14), `hem_fringe` front and sides at pitch 1.5 (13), `pouch` at the chest strap (4), `lacing` at the chest, 2 rows (4) | +35 | +1 | +34 | measured; 4 bones (`fine_body`, `fine_chest`, `fine_forearm_r/l`) |
| + E: 3 pieces (the default; see the note at the top of section 5) | +1 | +1 | 0 | measured |
| + A | 0 | 0 | 0 | 74 colours on the texture (54 off) |
| **on** | **181** | **46** | **135** | measured; caps 300 and 130; 52 bones (cap 100) |

Hair (`hairmass.py`): off twin mass 1.34, rot 1.65, body 1.35, lod 1.15, bangs 0.32; on mass 1.84, rot 1.97, body
1.87, lod 1.45, bangs 0.70 (targets mass >= 1.8, body >= 1.6, lod >= 1.4: met, mass by 0.04).

### 5.5 Previews

All in `docs/heroes-v2/previews/artpass/`, written by `herogen artpass-previews` and compared by `--check`
(*step 6: with no flag every sheet of the folder; `--demo` the five demo sheets; `--a` and `--kit` as before*):

- `halden_turnaround.png`: eight views with A-E on, the same eight of the off twin below.
- `halden_faces.png`: the twelve moods, and the eight B symbols over his head (the overlay drawn by the Python
  preview renderer).
- `halden_lineup.png`: Halden on and off between `natsuho_komezaki` and `kagenori_tsurumine`, on grass at render
  scale (the two made heroes from their committed files). *As built: the idle stance from the front three-quarter,
  the combat stance from the front, and the idle row at 1x repeated 4 times (for E at in-game scale, step 7 item 6).*
- `halden_before_after.png`: off | A | A+C | A+C+D | A+C+D+E, front three-quarter; a second row at LOD distance
  (`fine_` hidden), where C's slabs must still show. *As built: the four "on" columns share the demo's id, so A's
  jitter has one seed; then the first row at 1x, and repeated 4 times.*
- `halden_move.gif`: the fists `attack.1` with A-E on (secondary motion of hair and fringe included). *As built:
  `gif.action_film` at 20 fps, what the animation chain moves; the fringes sit on `fine_` bones that no clip keys.*
- `kit.png`: the D parts on the six bases (2.3).

## 6. Build order: one agent per step

| step | who | what | starts after | size |
|---|---|---|---|---|
| P | the lead (else agent 0, first) | commit this plan | | XS |
| 0a | agent 0 | the golden and the 18-id pin, nothing else | P | S |
| 0b | agent 0 | the art-round lock, the write guards, the rule skeleton | 0a | S |
| 1 | agent 1 | A: flat tones | 0b | M |
| 1r | reviewer R1 (built no step) | A look check | 1 | S |
| 2 | agent 2 | C: fuller hair | 1r | M |
| 3 | agent 3 | D: fringes and props | 2 | M |
| 4 | agent 4 | E: tapered torso | 3 | S-M |
| 5 | agent 5 | B: emote symbols, tool side | 4 | S |
| 6 | agent 6 | the demo | 5 | M |
| 7 | reviewer R2 (built no step; may be R1) | review gate, then the owner's look | 6 | M |

One step at a time, each starting from the commit the step before pushed. Every step from 1 to 6 edits `cli.py`, and
all but step 5 edit `artpass.py` and the art-pass tests, so agents side by side would collide there, and each commit is then checked on the tree the next
agent starts from. Each brief below is complete for its agent together with 6.0, 6.1 and the sections it names.

### 6.0 Rules for every step

The Java round (another workflow) edits `src/`, runs gradle and commits **in this same working tree, on the same
branch**, while these steps run. Its gradle test runs our Python from the shared tree: `HeroAssetsTest.python`
(`src/test/java/com/factionclash/logic/hero/HeroAssetsTest.java`) runs `import assets` from `tools/herogen`, which
loads `build`, `paint`, `parts`, `gen`, `palette`, `rig`, `geo`, `uvpack`, `visual`, `face`, `validate`, `emblems`,
`expr`, `rot`, `util` and `anim.*`, and compares `assets.check_committed`'s problems and notes, message for message,
with its own Java checker. Its `verifyHeroAssets` task runs `herogen.py build --check --all` and `check --all`
through `cli.py`. A module that does not import fails their test (or skips it silently on "No module named"). Those
runs read committed hero files, so our uncommitted data does not reach them; our code does.

1. **Never**: run gradle; write, stage or commit anything under `src/`; stage, revert or delete another round's
   file; set `HEROGEN_WRITE_SRC`; edit `tools/herogen/assets.py` (the Java test compares its messages); push with
   `--force`; open a pull request.
2. **Before starting**: `git log --oneline -5` (the previous step's commit is in it), `git status --short` (note
   what other rounds have changed: none of it is yours) and the tripwire (item 6).
3. **Every save importable.** Write a new module whole (it imports, and every function its callers will use exists)
   before any existing module imports it. Edit the callee before the caller (`palette.ramp9` before `paint.py` calls
   it). Import the new modules lazily inside the art-pass branch, except `artpass` and `madeset` (1.2). After every
   save of a file under `tools/herogen/`, run the save check (0.3 s); if it fails, fix that before anything else:

   ```sh
   python3 -c "import sys; sys.path.insert(0,'tools/herogen'); import assets, build, cli; p, n = assets.check_committed('test_rig', '.', assets.action_table()); print('problems', len(p)); sys.exit(1 if p else 0)"
   ```

   It is the Java test's own call plus `cli`, and must print `problems 0`.
4. **The off path holds at every save**, not only at the end. After each batch of edits (from step 0a on):
   `python3 -m unittest discover tools/herogen/tests -p 'test_artpass_frozen.py'` (seconds). `herogen frozen`
   (4-6 min) is the full proof before the commit.
5. **The full check set**: the list at the end of 1.5, plus every command an earlier step added ("Adds to the check
   set" in its brief). All must pass. Record each command and its result in the step's artgen.md subsection.
   (`herogen` below means `python3 tools/herogen/herogen.py`.)
6. **Tripwire** (before work, before the commit, after the commit). Both commands must print nothing:

   ```sh
   R=src/main/resources
   git status --short -- $R/assets/factionclash/geo/hero $R/assets/factionclash/textures/entity/hero \
     $R/assets/factionclash/heroes $R/assets/factionclash/animations/hero $R/data/factionclash/hero_timings \
     $R/assets/factionclash/textures/item $R/assets/factionclash/geo/overlay \
     $R/assets/factionclash/textures/entity/overlay $R/assets/factionclash/overlay
   git status --short --untracked-files=no -- herosrc/heroes herosrc/style herosrc/parts herosrc/bases herosrc/rig \
     herosrc/anim docs/heroes-v2/previews/style docs/heroes-v2/previews/parts docs/heroes-v2/previews/anim \
     docs/heroes-v2/previews/heroes docs/heroes-v2/previews/render ':(exclude)herosrc/style/artpass' \
     ':(exclude)herosrc/parts/hair_mass' ':(exclude)herosrc/parts/trims' ':(exclude)herosrc/parts/props'
   ```

   The first finds anything written into the hero, item-texture and overlay outputs of `src/` (new files too). The
   second finds an edit to a made source, part, base, rig or anim file, or to a committed preview (new files in the
   new places of 1.4 are allowed, hence `--untracked-files=no`, and the art pass's own folders are excluded, so a
   later step may edit what an earlier one committed there). Both print nothing on 2026-12-03. If either prints a
   line, stop. Do not revert or stage it (it may be another round's); report it to the lead.
7. **Sabotage runs in a throwaway worktree**, never in the shared tree: a broken module there fails the Java round's
   test, and a sabotaged source fails its `herogenBuildCheck`.

   ```sh
   WT="$SCRATCH/wt-step<N>"                       # $SCRATCH: your scratchpad directory
   git worktree add --detach "$WT" HEAD           # the committed tree, without anyone's uncommitted edits
   tar -cf - <this step's changed and new files> | tar -xf - -C "$WT"
   cd "$WT"    # apply one sabotage; run the test that must fail; see it fail; undo it; the next sabotage
   cd /home/user/test && git worktree remove --force "$WT"
   ```

   `util.ROOT` comes from the module's own path, so herogen run inside `$WT` reads and checks `$WT`'s files only.
   `git worktree add` and `remove` touch `.git/worktrees/`, not the shared index. Record each sabotage and the test
   that failed in artgen.md.
8. **Docs every step writes** (every existing doc as its own hunks, 6.1):
   - `docs/heroes-v2/notes/artgen.md`, section "Art pass A-E" (step 0b creates it): one subsection per step with what
     was built, files, numbers, tests (count before and after), checks run, sabotage, decisions and open items.
   - `docs/heroes-v2/notes/reference-study-2.md` section 4, under "Decided": one dated status line per option (steps
     1-7), for example "A: built in the tool (2026-12-xx, step 1); look check owed (steps 1r and 7, owner)".
   - `docs/heroes-v2/HEROES_V2.md` 15.10: the step's row (step 0b creates the section).
   - This file: "Built in step N (date)" at the top of each section the step built, and any number it measured in
     place of the estimate. The commit hash goes in the report and the lead's rows (a commit cannot name itself).
   - Status words only as in the header: never "landed".
9. **Report to the lead** (the step's final message): the commit hash; the files; the unit test count before and
   after; each check and its result; each sabotage and the test that failed; the numbers measured and where they
   were written; decisions and open items; the lines for the lead to copy into `docs/HANDOFF.md` and
   `docs/ROADMAP.md` (the art row). README.md, BALANCE.md and the config toml do not change in this round.

### 6.1 Commit procedure: a private index

A plain `git commit` commits the whole shared index, so it would sweep in whatever the Java round has staged; a
pathspec commit (`git commit -- <paths>`) takes whole files and would break the own-hunks rule for shared docs. So
every step commits from a private index built from HEAD and never stages into the shared one. (Tried on scratch
repositories on 2026-12-03, signing off: the commit held only the own paths and hunks, and the other round's staged
file stayed staged; and the race of the line-6 note below, with its recovery, ended in a clean commit on top of the
other round's.) The numbers 1-7 in the block are the "lines" the notes below name.

```sh
OWN="<every new or changed file of this step, by name>"
DOCS="<every existing doc this step changes>"     # artgen.md, reference-study-2.md, HEROES_V2.md, this file
MSG="$SCRATCH/msg-step<N>.txt"                    # ends with the session's Co-Authored-By: and Claude-Session: lines
AUTHOR="<the --author value of CLAUDE.md's commit rule, copied exactly>"
git diff --cached --name-only -- $OWN $DOCS       # 1. must print nothing: the shared index holds none of yours
base=$(git rev-parse HEAD)
IDX=$(mktemp -p "$SCRATCH")
GIT_INDEX_FILE=$IDX git read-tree "$base"         # 2. a private index equal to HEAD
GIT_INDEX_FILE=$IDX git add -- $OWN               # 3. your files
git diff "$base" -- <doc> > "$SCRATCH/doc.patch"  #    each doc: the diff against HEAD, cut by hand to your own hunks
GIT_INDEX_FILE=$IDX git apply --cached "$SCRATCH/doc.patch"
GIT_INDEX_FILE=$IDX git diff --cached --name-only "$base"   # 4. exactly $OWN and $DOCS; nothing under src/
[ "$(git rev-parse HEAD)" = "$base" ] && \
  GIT_INDEX_FILE=$IDX git commit -q --author="$AUTHOR" -F "$MSG" && \
  git reset -q -- $OWN $DOCS                      # 5. commit, then at once re-sync those entries of the shared index
[ "$(git rev-parse HEAD^)" = "$base" ] && echo parent-ok     # 6. after the commit
git diff --name-only HEAD^ HEAD                   #    exactly $OWN and $DOCS
git cat-file commit HEAD | grep -c '^gpgsig'      #    1: the commit is signed
git status --short -- $OWN                        #    nothing: no own file left staged or changed
git push -u origin claude/minecraft-mod-build-9amjyg        # 7. on a network error retry up to 4 times: 2, 4, 8, 16 s
```

- **Line 1 prints a path** (the shared index already holds a change to one of your files or docs, staged by another
  round): wait and check again; if it stays, stop and report. Committing then and resetting the entry (line 5) would
  drop their staging, and not resetting it would let their next commit undo your change.
- **The reset of line 5 must run.** Until it does, the shared index still holds HEAD's old version of your paths: your
  new files show as staged deletions and your changed files as staged reverts, so a commit by the other round in that
  moment would undo your commit. If the reset fails (`index.lock`: another git command is running), repeat it at
  once until it passes.
- **Line 6 does not print `parent-ok`** because `HEAD^` is not `$base`: the other round committed in the moment
  between the check and your commit, so your commit undoes their change (in the scratch run it showed their file as
  deleted in `git diff HEAD^ HEAD`). Do not push. If HEAD is your own commit,
  `git reset -q --soft HEAD^ && git reset -q -- $OWN $DOCS` (the branch goes back to their commit; no file changes)
  and start again at line 1. Any other mismatch: stop and report.
- **The push** also carries any commit the Java round made before yours (one branch); that is expected. If it is
  rejected because the remote has commits you do not have, stop and report; never force.
- Never `git add -A`, `git add .`, `git commit -a` or `git commit -- <paths>`; `git add -p` is interactive and not
  available. Do not override `user.name` or `user.email` (the committer stays the configured identity, so the commit
  is signed). The message ends with the `Co-Authored-By:` and `Claude-Session:` lines the current session gives,
  never copied from an older commit. No model names anywhere else.

### Step P: commit this plan

- **Who**: the lead. If the lead has not done it when agent 0 starts, agent 0 commits it first, alone.
- **Before**: `git diff --quiet c4f62b1 HEAD -- herosrc tools/herogen docs/heroes-v2/previews`. If it fails, the
  lead reads 1.5 and decides whether step 0a records at the new commit.
- **Commit** (6.1): `docs/heroes-v2/notes/artpass-ae.md` only. Message: "Art pass A-E: the build plan".

### Step 0a: the golden and the pin (agent 0)

- **Goal**: record what the made set builds today, before any code changes, and pin the 18 ids.
- **Starts after**: P. **Read**: the header, 1.4, 1.5, section 4 (the `madeset` block).
- **Precondition** (1.5; stop if one fails): `git status --short herosrc tools/herogen docs/heroes-v2/previews` is
  empty; `herogen build --check --all` passes (about 2.5 min); `build.hero_ids() + build.style_ids()` equals
  `MADE_IDS`. If `git diff --quiet c4f62b1 HEAD -- herosrc tools/herogen docs/heroes-v2/previews` fails, record
  anyway and name the commit in the golden and the report; stop and ask the lead if a source id was added or removed.
- **Files** (all new; no existing file changes in this commit):
  - `tools/herogen/madeset.py`: `MADE_IDS` and `MADE_IDS_SHA256` exactly as in section 4; no imports.
  - `tools/herogen/frozen.py`: `record(force=False)`, `verify() -> [problems]` and a `__main__` (`--record`,
    `--force`). Run as a script it puts its own folder on `sys.path`; it imports `build` inside the functions only.
  - `tools/herogen/tests/golden/artpass_baseline.json`, written by `python3 tools/herogen/frozen.py --record`.
  - `tools/herogen/tests/test_artpass_frozen.py`: tests 1-4 of 1.5, and test 5 without its `GRANDFATHERED` clause.
- **Order**: `madeset.py`, `frozen.py`, the save check, `--record`, `python3 tools/herogen/frozen.py` (verify: no
  problems), the test file, the unit suite.
- **Sabotage** (worktree): one byte of `herosrc/parts/hair/bob.json` → test 1 fails; one byte of
  `docs/heroes-v2/previews/heroes/lineup.png` → test 2 fails; `"artpass": {"version": 1}` in the `art` of
  `herosrc/heroes/test_rig.hero.json` → test 3 fails; an extra id in `MADE_IDS` → test 5 fails; `ROOT_LIT` in
  `paint.py` from 0.3 to 0.6 → `frozen.py` verify lists the made heroes' textures, so code drift is caught (checked
  in memory on 2026-12-03: 0.6, and even 0.31, change `test_rig.png` and `test_rig_p2.png`).
- **Checks**: the full check set of 1.5, with `python3 tools/herogen/frozen.py` in place of `herogen frozen` (the CLI
  command comes in 0b).
- **Docs**: none in this commit; step 0b writes the artgen subsection for both. **Report** also: the record and
  verify times, and the number of inputs, outputs and previews in the golden.
- **Commit**: the four files. Message: "Art pass A-E, step 0a: golden of the made set and the 18-id pin".

### Step 0b: the lock, the write guards and the rule skeleton (agent 0)

- **Goal**: nothing is written into `src/` during the art round; fixtures never reach `src/`; a new hero without the
  pass is refused; the rule runs in `check` and in the unit suite. Options A-E are parsed but not built: a build of
  a hero whose block turns on an option that is not built yet raises "art pass option <X> is not built yet (step
  <N>)", so nothing half-built is ever produced.
- **Starts after**: 0a. **Read**: 1.1-1.3, 1.6, 4, 5.2, 5.3.
- **Files**:
  - `tools/herogen/artpass.py` (new; at its top it imports only `madeset` and the standard library):
    `ART_ROUND_OPEN = True`; `src_write_refused(path, root) -> str | None`; `GRANDFATHERED`;
    `ARTPASS_CATEGORIES = ("hair_mass", "trims", "props")`; `Spec` and `parse(art)` (every key and range of 1.1; an
    unknown key, a value out of range or a `no_jitter` id the hero does not wear is an error);
    `problems(hero_id, hero, built)` (section 4); `check_grandfathered`; `off_twin` (5.3);
    `TORSO_PART = "artpass/torso"`. The rules for A, D and E are complete here: the block, `tones`, `torso` on a teen
    or adult base, worn parts from `trims/` and `props/` with their cube count, and the C, D and E budgets, counted by
    part category and by the part id `TORSO_PART` (step 4's `torso.PART_ID` reuses it). Only C is a placeholder: until
    step 2 its thresholds give "C: not measurable before step 2" for any id outside `GRANDFATHERED`, so the rule
    fails closed. The source-only rules come first (the made-hero rule, the block, `tones`, `torso`), so a
    grandfathered id is checked without a build.
  - `tools/herogen/rig.py`: `Model.__init__` sets `self.artpass = None`.
  - `tools/herogen/build.py`: `import artpass` at the top; `assemble` sets `model.artpass = artpass.parse(art)` and
    raises "not built yet" for an option that is on; the third lookup in `hero_path` (`herosrc/style/artpass/`);
    `artpass_ids()`; the sink check in `write_files`.
  - `tools/herogen/icons.py`: the sink check in `write`.
  - `tools/herogen/cli.py`: `herogen frozen [--record [--force]]`; the three write rules of 1.6 at the top of
    `cmd_build` in write mode (before `_library`), and the lock on `cmd_icons`'s write path (after its `sheet` and
    `--check` branches, before `icons.build_files`: `icons sheet` writes under `docs/` and `--check` writes nothing);
    `check` runs `artpass.problems` after the file rules (one NOTE per made hero, no error); `check --artpass` adds
    `artpass_ids()`. No existing Python test calls `build` or `icons` in write mode or a sink on the repository root
    (grep of `tools/herogen/tests`, 2026-12-03); `test_icons` calls `icons --check`, which the lock leaves alone.
  - `tools/herogen/tests/artpass_fixtures.py` (new): in-memory test heroes on chibi, teen and adult bases, made from
    copies of style fixtures with new ids; never files.
  - `tools/herogen/tests/test_artpass_rule.py` (new): negative tests 1, 4, 6, 7, 8, 9 and 10 of section 4;
    `test_every_source`; the parse errors above.
  - `tools/herogen/tests/test_artpass_frozen.py`: test 5's `GRANDFATHERED` clause.
- **Order**: `artpass.py` whole, save check; `rig.py`; `build.py` (the import, then its uses), save check;
  `icons.py`; `cli.py`, save check; the tests.
- **Sabotage** (worktree): `"artpass": {"version": 1}` in a made hero's source → `check` gives the "made hero"
  error and `test_every_source` fails; the lock check moved below `_library` → negative test 8 fails; the sink check
  removed from `build.write_files` → the direct-sink part of test 8 fails; an id added to `GRANDFATHERED` → test 5
  fails; a new `herosrc/heroes/zz_newcomer.hero.json` (a style fixture's body under a new id and name) →
  `test_every_source` and `herogen check --all` fail.
- **Checks**: the full check set (now with `herogen frozen`). `herogen check --all` must show no new error.
- **Docs**: artgen.md: the new section "Art pass A-E" with subsections "Step 0a" and "Step 0b". HEROES_V2.md: the new
  section 15.10 "Art pass A-E (owner, 2026-12-02; notes/artpass-ae.md)" with rows AP0 (golden, lock, rule), APA,
  APC, APD, APE, APB, APX (demo), APR (review gates: 1r, 7, owner) and APJ (the Java round's part, section 7), each
  with its status. This file: 1.5, 1.6 and 4 marked built.
- **Commit**: the files above and the docs. Message: "Art pass A-E, step 0b: art-round lock, write guards and the
  new-hero rule".

### Step 1: A, flat tones (agent 1)

- **Goal**: option A of 2.1, tested on in-memory test heroes; the made set unchanged.
- **Starts after**: 0b. **Read**: 1.1-1.3, 2.1, section 4.
- **Files**: `palette.py` (`ramp9`; `resolve(..., nine=False)`); `artpass.py` (`jitter`, `mass_steps`,
  `cube_offsets`, `coplanar_groups`; A's "not built yet" removed); `paint.py` (`Painter(..., artpass=None)`,
  `paint_model(..., artpass=None)`, the A tone path in `paint_face` per the table of 2.1); `build.py` (`paint_all`
  passes `model.artpass`); `lint.py` (an art-pass mode: the mannequins painted with A on, with the tie check);
  `cli.py` (`lint --artpass`; `artpass-previews --a [--check]`); new `render/artpass_sheets.py` (`a_before_after`;
  imported lazily by `cli`); `tests/artpass_fixtures.py` (A on the three test heroes, with `root_light` set
  explicitly in both values, so a later default change re-records nothing); `tests/test_artpass_tones.py` (tests
  1-9 of 2.1); `tests/golden/artpass_tones.json`; `docs/heroes-v2/previews/artpass/a_before_after.png`.
- **Order**: `palette.ramp9`; the `artpass` helpers; `paint.py`; `build.paint_all`; `lint`, `cli`, the sheet; tests.
  Save check after each.
- **Measure**: colours per model with A on (estimate 90-150) into 2.1's cost line.
- **Sabotage**: the seven of 2.1, in the worktree.
- **Adds to the check set**: `herogen lint --artpass`; `herogen artpass-previews --a --check`.
- **Docs**: artgen "Step 1: A"; reference-study-2 "A: built in the tool (date, step 1); look check owed (steps 1r and
  7, owner)"; the APA row; 2.1 marked built. **Report** also: the path of `a_before_after.png` for step 1r.

### Step 1r: A look check (reviewer R1)

*Done 2026-12-10: outcome (b), `root_light: true` by default; the answers and the numbers are in `artgen.md`,
"Art pass A-E", step 1r.*

- **Who**: a separate agent that built no step (HEROES_V2 14.4 gate 2).
- **Goal**: before C, D and E build on A's tones, decide whether A keeps the approved look. The bar is rig v3, style
  pass 2 and the eight slice heroes; A must make new heroes richer in the same style, not a different style.
- **Starts after**: 1. **Read**: the header, 2.1, HEROES_V2 14.4, reference-study-2 section 4, and the style pass 2
  notes in artgen.md (hair ramp, root light, lower band: added on purpose there).
- **Look at**: `docs/heroes-v2/previews/artpass/a_before_after.png`, its 4x rows and its 1x row, next to
  `docs/heroes-v2/previews/heroes/lineup.png` and `docs/heroes-v2/previews/style/`.
- **Answer, each with a crop (kept in the scratchpad) or a number**: with `root_light: false`, does hair still read
  lit at the root and dark at the tips? Are strands told apart without noise (jitter 1, and 2 on one test hero)? Do
  cloth folds and fur tufts survive? At 1x, does A read richer than off, or flatter? Does `lint --artpass` report a
  tie?
- **Outcome**, one of: (a) A passes; the default `root_light: false` stays. (b) A passes with `root_light: true`:
  change the default in `artpass.parse`, its parse test, the table of 1.1 and question 18 (the fixtures set the value
  explicitly, so nothing re-records). (c) A needs rework: a list of changes, made by the reviewer if small, else by
  agent 1 in a follow-up of step 1; after the change, `tests/golden/artpass_tones.json` and `a_before_after.png` are
  re-recorded in the same commit. Step 2 starts only after the outcome is committed.
- **Docs**: artgen "Step 1r: A look check" (the answers and the outcome); the APR row; the reference-study-2 A line.
- **Commit**: the docs, plus the files of outcome (b) or (c). Run the full check set if any code changed.

### Step 2: C, fuller hair (agent 2)

- **Goal**: option C of 2.2: the metric, the thresholds, `hair.volume` and heavy bangs, and the `hair_mass` parts.
- **Starts after**: 1r. **Read**: section 0, 1.1-1.4, 2.2, section 4.
- **First**: list every strand group of the 12 parts in `herosrc/parts/hair/` with its kind (arc or line), bone,
  radii, `center` and `out`, and its class by the rule of 2.2 (head ring, side line, not moved). Put the table in the
  artgen subsection. A group that fits no class: stop and ask the lead.
- **Files**: new `hairmass.py` (`measure(model)`; `bangs(files)` on a front render); `gen.py` (`strands` reads
  `ctx.model.artpass` in the art-pass branch: volume by class, flare, heavy bangs); `parts.py` only if a tail root is
  buried at volume 1.5 (the tail pivot moved out by `volume` in the art-pass branch, 2.2); `artpass.py` (`MASS_MIN`,
  `BODY_MIN`, `LOD_MIN`, `BANGS_MIN = None` until the lead accepts a number; C's part of `problems` in place of "not
  measurable before step 2"; the hair NOTE; C's "not built yet" removed); `cli.py` and `lint.py` (the hair NOTE in
  `check`; `lint --artpass` puts each `hair_mass` part over each hair part on the six bases);
  `herosrc/parts/hair_mass/{side_swell,back_swell,heavy_bangs}.json` (each with its `occupies` tag and `"requires":
  ["hair/short_crop"]`); `tests/test_hairmass.py` (tests 1-10 of 2.2); `tests/test_artpass_rule.py` (negative tests
  3, 5 and 11); `tests/artpass_fixtures.py`. The helmet waiver of section 4 (owner, 2026-12-03): `artpass.HELMETS`
  and C's check per look, with negative test 11 and a sabotage (the waiver given to a look without a helmet → test 11
  fails).
- **Measure**: mass, body, lod and bangs on the 18 made ids (tests 2 and 10 pin them); propose `BANGS_MIN` (2.2) in
  the report.
- **Sabotage**: the seven of 2.2, in the worktree.
- **Adds to the check set**: `herogen check --all --style` shows the hair NOTE for all 18 ids, with the numbers of
  section 0.
- **Docs**: artgen "Step 2: C" (the group table, the bangs table); reference-study-2 "C: built in the tool (date, step
  2); measurement owed"; the APC row; 2.2 marked built.

*Done 2026-12-10: built as 2.2 now says (rings and side lines grow outward, tails move whole, body exact); the group
table, the bangs table and the numbers are in `artgen.md`, "Art pass A-E", step 2. `BANGS_MIN` stays None; the
proposal is 0.6 (question 16).*

### Step 3: D, fringes and props (agent 3)

- **Goal**: option D of 2.3: the `fringes` generator and the kit of eight parts.
- **Starts after**: 2. **Read**: 1.1-1.4, 2.3, section 4.
- **Files**: `gen.py` (`fringes`); `parts.py` (`_add_cubes` calls `gen.fringes` when the part file has `"fringes"`;
  pieces always on `fine_` bones); the eight parts of the 2.3 table under `herosrc/parts/trims/` and
  `herosrc/parts/props/`, each with its `occupies` tag (`cuff_fringe` with `"requires": ["outfit_top/wrap_top"]`);
  `render/partsheet.py` (a new function for the kit sheet; `write_all` and the existing sheets unchanged);
  `render/artpass_sheets.py` (`kit.png`); `cli.py` and `lint.py` (`artpass-previews --kit [--check]`; `lint
  --artpass` puts each D part on the six bases); `tests/test_fringes.py` (tests 1-9 of 2.3);
  `tests/test_artpass_rule.py` (negative test 2); `tests/artpass_fixtures.py`; `docs/heroes-v2/previews/artpass/kit.png`.
- **The D rule** exists since step 0b (it counts worn `trims/` and `props/` parts by category); this step adds its
  negative test 2, which needs the real parts, and fixes the rule only if the real parts show a gap.
- **Look**: render walk and run of a test hero with `trims/hem_fringe` (edge `ring`) with the preview renderer into
  the scratchpad and look for legs through the fringe (question 11). Write what you saw in the artgen subsection.
- **Sabotage**: the seven of 2.3, in the worktree.
- **Adds to the check set**: `herogen artpass-previews --kit --check`. (`test_partslib` and `test_style` already
  build every new part in the unit suite.)
- **Docs**: artgen "Step 3: D"; reference-study-2 "D: built in the tool (date, step 3); measurement owed"; the APD
  row; 2.3 marked built.

*Done 2026-12-10: built as 2.3 now says (`points` edges, layered offsets, numeric codes, the hem on a wrap top's hem
line, the cuff's ring 1 without its inner side, the kit's bones `fine_body`, `fine_chest`, `fine_forearm_r/l`,
`fine_shin_r/l`); the measured counts, the look at the hem fringe (question 11), the posed overlaps and the kit sheet
are in `artgen.md`, "Art pass A-E", step 3. The D rule needed no change; negative test 2 passes on the real parts.*

### Step 4: E, tapered torso (agent 4)

- **Goal**: option E of 2.4.
- **Starts after**: 3. **Read**: 1.1-1.3, 2.4, section 4.
- **Files**: new `torso.py` (`PART_ID = artpass.TORSO_PART`; `apply_torso` replaces in place and renumbers `order`);
  `herosrc/artpass/torso.json`; `rig.py` (`Cube.alias = None`; `cubes_matching` also matches `alias`); `build.py`
  (`assemble` calls `apply_torso` right after `Model(...)` when `model.artpass.torso` is set; `source_hash` appends
  `herosrc/artpass/torso.json` for an E hero); `paint.py` (`resolve` groups `torso.PART_ID` cubes by slot, like
  base cubes); `artpass.py` (the chibi NOTE and the covered NOTE of 2.4; E's "not built yet" removed; the E rule
  itself exists since step 0b); `lint.py` and `cli.py` (the E sweep of `lint --artpass`, 2.4); `tests/test_torso.py` (tests 1-9 of 2.4);
  `tests/artpass_fixtures.py`.
- **Greps** (list each hit and what was done in the artgen subsection): every lookup keyed on `cube.part`
  (`part_path(`, `load_part(`, `split("/")` for a category, the parts sheets, lint) skips `torso.PART_ID`; every
  `part == "base"` and every name lookup of `chest` or `waist` (validate, the painter's `_rests_on_body` and
  `_ao_differs`, `parts.settle_leg_shells`, part offsets that read the chest cube) still works with the pieces.
- **Sabotage**: the eight of 2.4, in the worktree.
- **Adds to the check set**: nothing new (`lint --artpass` now includes the E sweep).
- **Docs**: artgen "Step 4: E"; reference-study-2 "E: built in the tool (date, step 4); measurement owed; the review
  gate judges whether it reads"; the APE row; 2.4 marked built.

*Done 2026-12-10: built as 2.4 now says (`waist_lo` 0.875 px tall, the covered NOTE geometric and printed by `check`,
the pieces the base body through `artpass.is_body`, also in `grips.py` and `anim/skeleton.py`; the E sweep on the
parts only); the greps and what was done with each hit, the measured cost, the bust's bottom row, the parts' `order`
shift and the sweep at taper 1.0 are in `artgen.md`, "Art pass A-E", step 4. The E rule needed no change.*

### Step 5: B, emote symbols on the tool side (agent 5)

- **Goal**: section 3 up to 3.8: the overlay source, its build and check, the staged outputs and the previews. The
  Java part (3.9) is the Java round's.
- **Starts after**: 4 (B shares no code with A, C, D or E, but shares `cli.py`). **Read**: section 3;
  `HeroActions.java` (`MOODS`, `actionCode`, `actionName`, `telegraphPose`); `face.MOODS`;
  `herosrc/anim/core/emotes.json`.
- **Files**: `herosrc/overlay/emote_symbols.json`; new `tools/herogen/overlay.py` (`build_overlay`, `check`, the
  crown rule of 3.4 as a Python mirror, `OUT_DIR = tools/herogen/staging/overlay`); `cli.py` (`overlay [--check]`);
  `tools/herogen/staging/overlay/{emote_symbols.geo.json,emote_symbols.png,emote_symbols.map.json}`;
  `docs/heroes-v2/previews/overlay/{symbols,on_heroes}.png`; `tests/test_overlay.py` (tests 1-6 of 3.8). The made
  heroes in `on_heroes.png` are read from their committed files; nothing of theirs is written.
- **Measure**: the crown of the 18 made ids in each of their phases, pinned in test 4.
- **Sabotage**: the seven of 3.8, in the worktree.
- **Adds to the check set**: `herogen overlay --check`.
- **Docs**: artgen "Step 5: B"; HEROES_V2 4.6, one line on the symbols (the moods and clips they answer); the APB row
  ("tool side built; Java owed: 3.9"); reference-study-2 "B: tool side built (date, step 5); in game owed".

*Done 2026-12-10: built as section 3 now says (five symbols larger than planned, the darker tone a rim, every pivot at
the origin, the picture on the north face, an explicit `hidden_by_default`, the crown in the head's frame with inflate
and both artifact rules, the previews unlit through `render/overlay_sheets.py`); the measured crowns, the tests, the
sabotage and the checks are in `artgen.md`, "Art pass A-E", step 5. Java owes 3.9.*

### Step 6: the demo (agent 6)

- **Goal**: section 5: one original adult fixture with A-E on, its off twin in memory, and its previews.
- **Starts after**: 5 (the faces sheet shows B's symbols; the rule needs A, C, D and E). **Read**: section 5,
  section 4, ROSTER_PLAN section 8, HEROES_V2 14.4.
- **First**: the name and concept search of 5.1. If the name changes, use the new id below and in section 5.
- **Files**: `herosrc/style/artpass/style_<name>.hero.json`; `tests/test_artpass_demo.py` (the rule gives no error;
  cubes ≤ 300, LOD ≤ 130, bones ≤ 100; the C, D and E budgets; the hair thresholds; the off twin differs from the
  demo only in the `hair_mass`, `trims` and `props` cubes, the torso pieces and the tones; the demo id is in neither
  `hero_ids()` nor `style_ids()`; `herogen build style_<name>` is refused); `tests/golden/artpass_demo.json`
  (decoded-RGBA sha256 of `build_files` for the demo and the twin); `render/artpass_sheets.py` (the previews of
  5.5); `cli.py` (`artpass-previews` with no flag writes all of `docs/heroes-v2/previews/artpass/`); the previews of
  5.5.
- **Measure**: every "budget" of 5.4 replaced by the measured number; the hair numbers on and off; `distinct.py`
  counts against the made faces; colours per model.
- **Tick** the difference checklist of 5.1 in the artgen subsection, each line with its evidence.
- **Sabotage** (worktree): the `trims/` and `props/` parts removed → the rule's D error; `volume` 0 and no
  `hair_mass` part → the C error; the demo file copied into `herosrc/heroes/` → the "not in `hero_ids()`" test fails.
- **Adds to the check set**: `herogen check --artpass`; `herogen artpass-previews --check`.
- **Docs**: artgen "Step 6: the demo" (with the search queries and the verdict); reference-study-2, one line; the APX
  row; section 5 marked built.

*Done 2026-12-11: built as section 5 now says. The name stays (the search and the verdict are in 5.1 and in
`artgen.md`). E uses 3 pieces. The twin test allows the hair part's own strands, the order, the UVs and the texture
(5.3). `artpass-previews` with no flag writes every sheet, and `--demo` the five demo sheets. The numbers,
the ticked checklist, the tests, the sabotage and the checks are in `artgen.md`, "Art pass A-E", step 6.*

### Step 7: review gate, then the owner's look (reviewer R2)

- **Who**: an agent that built no step (HEROES_V2 14.4 gate 2). It may be R1.
- **Starts after**: 6. **Read**: the header (the bar), sections 2, 3 and 5, HEROES_V2 14.4, ROSTER_PLAN section 8,
  artgen "Art pass A-E", the style pass 2 notes.
- **Look at**: everything in `docs/heroes-v2/previews/artpass/` and `docs/heroes-v2/previews/overlay/`, next to
  `docs/heroes-v2/previews/heroes/lineup.png` and the C2-C4 gate 2 previews.
- **Checklist** (each item: pass, or a finding with a crop or a number):
  1. Gate 2 on the demo: a silhouette distinct from every adult of the made set; the palette readable in greyscale;
     face frames right (blink, talk, angry, pain); no clipping in `attack.1-3`; nothing that reads as an existing
     character (ROSTER_PLAN 8, the checklist of 5.1).
  2. The same style, richer: next to the slice lineup the demo reads as the same game (rig v3 proportions, style pass
     2 hair, faces and outline), not a different style.
  3. A: hair and cloth tones at 4x and 1x; whether `root_light` stays as step 1r left it.
  4. C: the mass at LOD distance (the second row of `<name>_before_after.png`); bangs clear of the eyes; no holes.
  5. D: the fringes read as frayed cloth, not noise; in the demo's walk and run, no leg through the hem fringe
     (question 11).
  6. E: on and off at 1x in-game scale. If the step does not read, the default taper becomes 1.0 (question 19).
  7. B: each symbol readable at 1x above chibi, teen, adult and boss, clear of the head and hat.
  8. Originality: not a canine girl; none of the reference's look; the symbols are our own shapes.
- **Fixes**: small ones in the art-pass files only (never a made hero, never `src/`), with tests, regenerated art-pass
  previews and the full check set; larger ones go to the lead as findings.
- **The owner's look** (gate 4): the report lists the images for the lead to show the owner:
  `artpass/a_before_after.png`, `<name>_before_after.png`, `<name>_lineup.png`, `<name>_turnaround.png` and
  `overlay/on_heroes.png`. Until the owner answers, every 15.10 row reads "built in the tool; owner's look owed".
  After it: C, D and E "built in the tool; measurement owed", A "in-game look owed", B "Java owed".
- **Docs**: artgen "Step 7: review gate"; the APR row; the reference-study-2 lines.
- **Commit**: the docs and any fixes.

## 7. What the Java round owes, and the docs

**The lock.** From step 0b, while `artpass.ART_ROUND_OPEN` is True, `herogen build` and `herogen icons` refuse to
write into `src/` unless `HEROGEN_WRITE_SRC=1` is set. The Java round sets the variable for any write it needs in the
meantime (a made hero fixed on the owner's word, a new icon), in its own commits. `--check` runs are never affected,
so gradle's `herogenBuildCheck` and `herogenCheck` behave as before. From step 0b `herogen check --all` (so
`verifyHeroAssets`) prints one art-pass NOTE per made hero (with hair numbers from step 2) and no new error.
`assets.py` does not change, so `HeroAssetsTest`'s message comparison does not change. The lead sets
`ART_ROUND_OPEN = False` in a commit of its own after step 7 and the owner's look (question 20). Rules 2 and 3 of 1.6
stay for good.

**Owed by the Java round** (the status words stay "built in the tool, measurement owed" until then):

- **B in game**: the task list of 3.9. Its task 1 moves `overlay.OUT_DIR` into `src/main/resources` and deletes the
  staging copies; if the lock is still on then, `overlay.py`'s writer gets the same lock check as the other two
  sinks.
- **C, D, E**: a 1/16/64-hero render measurement (HEROES_V2 14.7) with heroes that use them. The demo is not a
  shipped hero. The Java round builds it into a dev-only resource pack outside `src/` (for example
  `run/resourcepacks/artpass_demo/`), through a `herogen build --out DIR` option it adds then (rule 2 of 1.6 then
  refuses a fixture only when DIR is under `src/`), registers it as a fixture hero
  (`HeroRegistry.registerTransient`, as the test rig), and measures lineups of 1, 16 and 64 with
  `-Dfactionclash.heroRenderStats`, against the CP1 numbers.
- **A**: nothing at run time. Owed: one in-game screenshot of the demo next to its preview (the CP1 G2 fidelity
  check), because 9 tones and flat faces must read the same in game.
- **New heroes** after the lock is lifted: a new `herosrc/heroes` hero is written into `src/` only when the rule of
  section 4 passes (1.6 rule 3), and `test_every_source` holds it in the Python suite.

**Docs.** Each step writes artgen.md, reference-study-2.md, its HEROES_V2 15.10 row and this file (6.0 item 8).
`docs/HANDOFF.md`, `docs/ROADMAP.md`, `README.md` and `BALANCE.md` belong to the lead; each step's report says what
to copy into them (ROADMAP's art row is the one that changes). Nothing player-facing changes in this round, so
README, BALANCE and the config toml stay as they are.

## 8. Open questions for the lead (each with my default)

1. **What "1.8 times" means.** The study measured unrotated boxes; it does not say so (section 0 of the study is
   silent). Default: mass (unrotated) ≥ 1.8, plus rotated body ≥ 1.6 and lod ≥ 1.4 (2.2).
2. **The LOD floor of 1.4.** It costs up to 6 LOD cubes per hero, and LOD (130) is the tightest cap. Default: keep
   it; the far silhouette is what reference-study 2 point 6 is about.
3. **Waivers** for C, D or E (a full helmet over the hair, a bald hero, a boss). The owner granted none. Default: no
   waivers; a helmeted hero shows hair under the helmet with `side_swell` or `back_swell`.
   **Answered by the owner, 2026-12-03: "There can be helmet".** A look with a helmet is exempt from C's hair
   thresholds (section 4, "Waivers"; negative test 11, built in step 2). The rest of the default stands: no waiver for
   a bald or hairless hero or a boss, and none for D or E.
4. **The off twin**: the task text asks for "a matching off twin". Default: derived in memory, not a file (5.3).
5. **One demo or two.** Default: one adult. Unit tests already cover chibi and teen with in-memory test heroes. A
   teen demo would show E on a teen; add it if the lead wants a second fixture.
6. **Symbol colours**: fixed or tinted by faction. Default: fixed, for readability.
7. **Mood symbols on entry only** (1.5-2 s), except asleep. Default: yes; a whole-mood symbol would sit on heroes
   for minutes.
8. **No heart symbol.** Default: none (no mood of ours means affection).
9. **E on chibi.** Default: exempt (a no-op with a NOTE).
   *Step 4 (2026-12-10): built as the default. On chibi `apply_torso` changes nothing (test 5) and `herogen check`
   gives the NOTE "torso: chibi keeps the box; E is for teen and adult"; the rule asks no `torso` of a chibi.*
10. **A's scope.** Default: hair, fur, cloth and leather; skin, metal, glow, scale, wood, lacquer and bone excluded
    (the table of 2.1).
11. **Leg clipping by hem fringes.** No automatic rule exists for skirts and hems. Default: a visual check of the
    walk and run in step 3 and again in the review gate (step 7); write a rule only if clipping shows.
    *Step 3 (2026-12-10): it shows when the fringe hangs low. With `trims/hem_fringe` (the ring) at the hips' lower
    edge, the thighs pass through the front pieces at the stride's ends: walk 0.20-0.44 px and run 1.13-1.40 bare,
    0.79 and 1.75 over trousers (adult_m). Hung from a wrap top's hem line (1.75 px higher, 0.25 px out), which is
    the part's default as built, the pieces end at the hips' lower edge: walking and running 0.00 bare on every
    base, at most 0.07 walking and 0.33 running over trousers, nothing visible on the 6x zoom of adult_m's run. The
    combat stance, held all fight, is the worst: up to 0.34 bare and 0.46 over trousers (a front piece's tip in the
    thigh). So no rule (every number under half a pixel); the part's comment says why it sits there. A long fringe
    below the hips would need a skirt bone that swings with the legs; that is for the lead, and step 7 looks again,
    the combat stance first.*
12. **B's staging path** `tools/herogen/staging/overlay/`. Default: as written; the Java round moves it (3.9 task 1).
13. **Symbol distance** 32 blocks (client config). Default: as written.
14. **Old parts on new heroes.** New heroes may wear every existing part unchanged (they are the library); only
    their own hero file opts in. Default: yes.
15. **Who sets the moods B shows.** Only `asleep` occurs in natural play today; angry, sad, happy, surprised and
    flustered come from operators and states. Default: B ships the mapping as it is and adds no triggers; a later
    round may set those moods on events (a won duel, a lost ally, a surprise attack).
16. **Bangs threshold.** Default: a NOTE until step 2 measures the made set from a front render and the lead accepts
    a `BANGS_MIN`; then an error for new heroes. *Step 2 (2026-12-10): the made set's bangs run 0-0.88, median 0.43;
    the proposal is `BANGS_MIN = 0.6` (the median plus one row of the band, 0.125, rounded up; the three hair_mass
    parts with heavy bangs give 0.64-0.84 over the 12 hair parts). `BANGS_MIN` stays None until the lead accepts it.*
17. **Symbols during wind-ups.** A HORN or SPYGLASS wind-up plays `emote.cheer` or `emote.think` under the same action
    code as the emote (3.5). Default: the symbol shows then too (sparkle, "?"); the Java round may hide symbols in a
    fight wind-up later if play shows noise.
18. **A's root light.** `tones.root_light` keeps today's in-face root light and lower band on hair and fur. Default:
    false (flat tones per strand, lit and dark by cube); step 1r decides on the before/after sheet, and the owner sees
    it at step 7.
    **Settled by step 1r (2026-12-10): true.** With `false` the adult's long hair keeps only about 60% of its
    root-to-tip contrast (OKLab L, back view at 1x: +0.105 against +0.179 with A off; `true` +0.166) and shows fewer
    hair colours than A off at 1x (49 against 57; `true` 66), while short hair keeps or gains it. The owner compares
    the two A columns of `previews/artpass/a_before_after.png` at step 7; `false` stays available per hero.
19. **E's taper.** At render scale 0.56 the default 0.5 px step is 0.28 world px. Default: 0.5; the review gate
    compares on and off at 1x, and if it does not read the default becomes 1.0 (the envelope probe covers 1.0).
    *Step 4 (2026-12-10): built with the default 0.5. At 1.0, E's sweep (288 builds, the tie and clipping checks)
    passes on the final files and the envelope test covers it; at a taper over 0.6 px a side the chest's bottom
    row gets the ledge outline the bare chest has over its waist (`artgen.md`, step 4). Still the gate's.*
20. **When the art-round lock ends.** Default: the lead sets `ART_ROUND_OPEN = False` after step 7 and the owner's
    look; until then the Java round writes into `src/` with `HEROGEN_WRITE_SRC=1`.
21. **The demo's palette and props.** Default: linen `#CFC6A6` secondary (the first draft's oxblood was a dark red and
    failed the 15% greyscale rule), and no bead string or knotted cord, so the demo carries three of the kit's five
    prop kinds. The reviewer of step 7 may change both.
22. **The crown leaves out `artifact_` bones.** A head artifact above the hair may then touch a symbol. Default:
    accepted; artifacts come and go with what is worn, and the crown is cached per (hero, phase).
23. **Steps one at a time.** Default: yes, in the order of section 6. B (step 5) could run beside A-E in code terms,
    but it shares `cli.py`; the lead may move it earlier, never alongside another step.

## 9. Critique log

A critic reviewed the first draft (verdict: "not buildable as written": one blocker, seven major, eleven minor). I
checked every finding against the code; all held. The table gives what was done; where I took a different fix from
the one proposed, or rejected part of a finding, the reason is in the last column.

| # | finding (critic's severity) | decision | what changed, and why |
|---|---|---|---|
| 1 | E: `waist_lo` (4 pieces) wider than the base waist on teen_f and adult_f; pokes 0.1 px through `long_skirt`'s band (blocker) | accepted | Width `min((waist_w - taper + hips_w)/2 - 0.25, waist_w)`; table rows corrected (teen_f 5.5, adult_f 6.0); test 2 sweeps 288 cases; the `lint --artpass` E sweep covers every part with a cube at `waist_y` (2.4). Checking it showed the `min` also bites on the male bases at taper below 0.5. |
| 2 | Concurrency: the Java unit suite imports our modules from the shared tree (major) | accepted, partly with a different fix | Every save importable, with a 0.3 s save check; new modules written whole and imported lazily; callee before caller; sabotage only in a throwaway worktree; never gradle; `assets.py` never edited (6.0). Rejected: "check with ps for a running gradle test, or tell the Java round, before editing". A check at one moment protects nothing (gradle can start a second later), and the art agents cannot reach the Java round; keeping every save importable covers any moment. |
| 3 | The 1.6 guard leaves `herogen build` (no ids) and `build <made id>` writing into `src/`; `_library` runs first (major) | accepted | The art-round lock at the top of `cmd_build` and `cmd_icons` and in both sinks (`icons.write` is a second writer into `src/` that the critic did not list); `HEROGEN_WRITE_SRC=1` only for the Java round; negative test 8 covers no ids, a made id, a fixture, `icons` and a direct sink call (1.6, section 4). |
| 4 | Commit race: a plain `git commit` sweeps in the other round's staged files (major) | accepted | A private index (6.1), tried on scratch repositories, the race and its recovery included. Added beyond the proposal: HEAD checked equal to the base just before the commit, the parent, the path list and the signature checked after it, the shared index re-synced with `git reset -q -- <own paths>` at once, and a recovery when the other round commits in between. The proposed `git read-tree HEAD` on the shared index "if it was empty" is not used: whether it is still empty can change between the check and the call, while `git reset -q -- <own paths>` touches only our own entries in every case. |
| 5 | A: test 3 cannot catch jitter seeded from `cube.order`; renaming a group's seed cube retones its partner (major) | accepted | Test 3 inserts a dummy cube at index 0 and renumbers every `order`; the group representative is the member with the smallest (part, name); grouped cubes are left out of the rename assertion; a reversed-order assertion and sabotage 7 added (2.1). |
| 6 | C: the `hair.volume` name list is wrong; `curl`, `nape` and others are left or buried (major) | accepted, with a different fix | Groups move by type, not name: head rings (arcs with no `center`, radius ≥ 5) and side lines (lines on `hair_r`/`hair_l`, moved along `out`); the crown, spikes, part, fringe and centred tails stay. Not the proposed "every arc except crown and part", which would also move tails and buns around their own centres; not "scale every radius by one factor", which widens outer gaps more than inner ones and makes `volume` no longer mean pixels. Tests 3-5 run over every hair part and test 7 checks that the `hair_mass` parts are form-independent; side lines were a gap the critic did not list (sabotage 7). |
| 7 | E: sabotage 4 would pass; sabotage 7's mechanism is wrong (major) | accepted | Test 1 asserts each piece's part and that its UV lies in the parts area; sabotage 7 says that `source_hash` skips a missing file and `part_path` does not check existence, so test 8's `parts_used` assertion is what fails. |
| 8 | No art review gate and no owner look against the approved bar (major) | accepted | Step 1r (A look check before C-E build on it), step 7 (gate 2 checklist plus A/C/D/E/B items and originality), and the owner's look before any status says more than "built in the tool". The in-face root light stays available as `tones.root_light` (question 18). |
| 9 | E: duplicate `cube.order` after remove-and-append (minor) | accepted | `apply_torso` replaces in place and renumbers `order` 0..n-1; test 9 and sabotage 8 (2.4). |
| 10 | A: the tone formula leaves out band and material tone (minor) | accepted | The full doubled-scale formula and a per-material table (hair, fur, cloth, leather; out of scope listed); test 8 checks a cloth fold, fur tufts and `root_light` (2.1). |
| 11 | A: coplanar grouping per bone misses `fine_`/`pN_` children (minor) | accepted | Groups form per transform group (a bone and its zero-offset `fine_`/`pN_` children); test 5 runs across a bone and its `fine_` child with jitters known to differ; sabotage 6 (2.1). |
| 12 | D: `trims`/`props` parts need `occupies` tags and must build alone (minor) | accepted, one part rejected | One tag per part (the `occupies` column of 2.3), `cuff_fringe` and the `hair_mass` parts `require` a part to sit on, test 7 and sabotage 6. Rejected: tags per `at` (`prop_wrist`, `prop_neck`): `occupies` is a static list in the part file and cannot depend on a parameter, so a hero wears each part once. |
| 13 | D: "part-entry key" wording; bones not budgeted (minor) | accepted | A part-file key next to `strands`; pieces reuse the garment's `fine_` bone or add one per edge bone; at most 6 new bones; test 9; the demo's bone count in 5.4. |
| 14 | Enforcement pin rests on two editable lists; no unit test over all sources (minor) | accepted, with a different home | The 18 ids are a literal in a new leaf module `madeset.py`, not in `frozen.py`: `frozen` imports `build` and `build` imports `artpass`, so `artpass` reading the list from `frozen` would make an import cycle in the chain the Java suite loads. The sha256 literal sits in the test file; `test_every_source` runs the rule on every source (1.5, 4). |
| 15 | Demo: oxblood secondary against "no red"; the reference's whole prop vocabulary; no name search (minor) | accepted | Secondary linen `#CFC6A6` (checking showed oxblood also failed the 15% greyscale rule against the olive); the bead string dropped, so three of five prop kinds; the ROSTER_PLAN 8 name and concept search is step 6's first action, and the name is provisional until then (5.1). |
| 16 | B: render scale, private `EMOTES`, telegraph poses, crown rule, no animation file (minor) | accepted, one fix different | The scale is read from `visual().renderScale()` (0.56 today); the crown rule written out (rotated corners, per phase by `HeroModel.plan`'s rule, `artifact_` bones out, cached); telegraph poses show symbols (question 17); Java task 2b for drawing a model without an animation file. Different: `EMOTES` stays private, because the public `actionCode(String)` and `actionName(int)` already map names, so no Java API changes. |
| 17 | Process: plan untracked; precondition pinned to `c4f62b1`; frozen time overestimated (minor) | accepted | Step P commits the plan; the precondition reads "unchanged since `c4f62b1`, or the art tree of the commit step 0a starts from" under three stated conditions; frozen is about 4-6 min (1.5). |
| 18 | E: half-pixel steps may not read in game (minor) | accepted | The step 7 gate compares on and off at 1x; question 19 raises the default to 1.0 if it does not read. |
| 19 | Checked and holding: byte identity, hash coverage, sheets, names, palette and cube arithmetic (no action) | no action | Nothing to change. The demo total is now 177 cubes, not the 183 the critic checked, because the bead string was dropped (finding 15). |

Found while checking, beyond the critic's list: `parts.apply_part` ignores unknown part-entry keys, so the per-part
jitter switch moved into the hero's art-pass block (`tones.no_jitter`, validated); `lint --artpass` is parsed in
`cli.py`, which steps 1-4 therefore edit; `assets.check_committed`'s notes are compared message for message by the
Java test, so the rule's NOTEs go to `cli.cmd_check` only.
