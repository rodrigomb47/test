# Reference study 2: a downloaded wolf-girl player model (what it adds to the first study)

Written 2026-12-02 for the art pipeline. The owner downloaded a player-model pack ("wolf girl Luka") and asked two
things: can the mod use it, and what can our heroes learn from it either way. The first study
(`reference-study.md`, eight fox-girl models) already measured this kind of model. This file records the answer, the
numbers, and only what is new compared with that study.

## 0. Source, licence and method

- **Pack**: a Yes Steve Model (YSM, spec 2) player-model pack with three outfits of one character: a plain outfit
  (fur-trimmed tunic), a dark hooded "Red Riding Hood" outfit, and a blue festival outfit. Each outfit has Bedrock
  geometry (format 1.12.0), a 256x256 texture, YSM animations and controllers, an arm model, an arrow model and 30
  voice clips.
- **Credits in the pack**: model by 烈鸟比百, animations by 空气避难所.
- **Licence**: each outfit's `ysm.json` declares CC BY-NC-SA 4.0. This was read from the files only; we did not see
  the download page's own terms.
- **The character comes from somewhere else**: the pack's tooltip line calls her "your most loyal companion in the
  mod 与魔物娘的冒险日常", so she is a character of another mod. A web search did not find that mod or show who owns the
  character.
- **Nothing from the pack is in our repository or generator**: no geometry, texture, animation, sound or design was
  copied, converted or traced. The renders made to study it stayed in the session scratchpad and went to the owner
  privately. This file holds only numbers and techniques described in words.
- **Method**: Python with `json`, numpy and PIL, run from the scratchpad on the extracted files. The pack's geometry
  was drawn with our own preview renderer (`tools/herogen/render/raster.py` reads it unchanged, per-face UV
  included). Our numbers come from the committed hero files, plus `build.build_files` for the `style_tansy` (chibi)
  and `style_wren` (teen) fixtures. Colours were counted only inside the UV rectangles of the model's faces; the
  texture also holds a painted backdrop for the selection screen (bone `bj`), which was left out.

## 1. Can the mod use it? No: reference only

1. **The owner's rule**: our heroes are original, and other creators' models are reference only. This one is
   moreover an existing character of another mod.
2. **The licence**:
   - NonCommercial: the mod could never be monetised while it shipped her.
   - ShareAlike: her files and any edit of them would have to stay CC BY-NC-SA, with the credits.
   - The model's author can only license what they own. Whether they also own the character is unknown.
3. **Technical**:
   - 663-720 cubes per outfit, against our validator cap of 300.
   - The animations are written for YSM. They use `ysm.*` queries, YSM physics (`ysm.second_order`), the pack's own
     variables (`v.roaming`, `v.jump`) and YSM bone and locator names, so GeckoLib cannot play them as they are.
   - Using her would mean renaming the bones to our rig, rebuilding our clips for her, and cutting more than half of
     her cubes.
4. **Personal use is a separate matter**: the licence allows the owner to use the pack as their own player model with
   the YSM mod, outside our mod. Whether YSM has a build for our loader version was not checked.

## 2. Numbers

| Measure | This pack | First study (fox-girl models) | Ours (committed heroes, rig v3) |
|---|---|---|---|
| Cubes | 663-720 | 276-471 | 195-298 (cap 300) |
| Rotated cubes | 620-629 (94%) | 63-80% | 61-73% |
| Cubes thinner than 1 px | 389-399 | sub-pixel face and mouth cubes | 66-122 |
| Head cube width | 6.3 px (head bone 7x7.6x7) | 7 px | 10 px |
| Hair mass width / head cube width | 1.89 (festival outfit 2.54) | 1.9 | 1.45-1.80 |
| Hair cubes | 59-138 | 87-116 | 70-105 |
| Distinct colours on the model | 686-791 | not counted | 54-66 |
| Colours per face, median | 1 (hair, ears, clothes); tail 3 | hair 2-3, skirt 1-2 | hair 3-4, clothes 2 |
| Texel density | 1 texel per px | 1 | 1 (face 2) |
| Texels used | about 12-13k of 65k | 12-15k | 12-36k |
| Upper arm, thigh (width x depth) | 2.55 x 3.05, 3 x 3.9 | not measured | 2.5-4.2, 3-3.5 |

The model stands 48 px to the ear tips, between our teen and adult forms. Its limbs are no thinner than ours (our
teen and Natsuho have 2.5 px arms). What reads as slimmer is the torso. It is built from about 85 cubes, mirrored left and
right, that taper at the waist, where ours is one 6-8 px box. On top of that, a fur collar, a rope belt and a ragged hem break
the torso's outline.

## 3. What this pack adds to the first study

1. **Many flat tones, one per small cube.**
   - Each face is painted one flat colour (median 1), but neighbouring strands, fringe pieces and panels each take a
     slightly different tone from a wide ramp. That gives about 700-800 colours over the model.
   - The result looks painted without any texel noise. We do the reverse: few colours overall (54-66), and strand
     lines painted inside each face (3-4 colours per hair face).
   - Cost: texture only, nothing at run time.
2. **Fur fringe trims.**
   - Collar, cuffs, boot tops and hem are rows of tiny cubes (0.5-1 px) at small random angles. They give a ragged
     outline that reads as fur or worn cloth from far away.
   - Cost: cubes. They would have to be `fine_` bones (hidden beyond 20 blocks) and fit inside the 300 cap.
3. **Small story props in 3D.**
   - A rope belt with a knot and a hanging pouch, a necklace of teeth and beads, cross-laced boots, wrapped bracers.
     Each is a handful of thin cubes, and together they tell who the character is.
   - Cost: as point 2.
4. **Emote symbols above the head.**
   - The hooded outfit has hidden bones for an anger mark, hearts, a sweat drop, "zzz", "!" and "?", shown during
     emotes. They read at a distance where a face no longer does.
   - Our mood system (`MoodRules`, the face frames) could drive a set of these, with the faction or the moment
     choosing which.
   - Cost: a few cubes per symbol, hidden by default.
5. **Expression bones.**
   - Nine mouth shapes as separate hidden bones, plus eyelid and eyebrow cubes that move. This confirms finding 7 of
     the first study.
   - Our texture-frame faces already cover this more cheaply.
   - Nothing to adopt, except perhaps 3D eyebrows for heroes whose brows matter to their look.
6. **A small face inside big hair.**
   - The hair mass is 1.9-2.5 times the head cube, the eyes sit low, and heavy bangs come down to the brows. This is
     finding 2 of the first study again.
   - Our committed heroes reach 1.45-1.8 times on a 10 px head. The ones nearer 1.45 (Yugen, Ilsabet) still read as
     "big face, thin hair shell".

## 4. Options for a later art pass (decided by the owner on 2026-12-02; built step by step, status under "Decided")

| Option | What changes | Run-time cost |
|---|---|---|
| A. Tone per cube | The painter gives each strand, fringe piece and panel its own flat tone from a wider ramp (for example 7-9 steps), with jitter by seed, and stops painting strand lines inside faces | none (texture only) |
| B. Emote symbols | A shared set of 6-8 hidden symbol bones over the head, shown by mood or emote clips | small: a few cubes, hidden by default |
| C. Fuller hair | Raise the hair mass to at least 1.8 times the head width for every hero, with heavier bangs | 10-30 cubes per hero, inside the cap |
| D. Fringe and props | A fringe generator (ragged rows along an edge) and a props kit (knotted cord, pouch, bead string, lacing), all as `fine_` bones | up to about 40 `fine_` cubes per hero, inside the cap |
| E. Tapered torso | A torso built from 2-4 tapered pieces in place of one box, on the forms that suit it | 4-10 cubes |

A and B are the cheapest, and they show on every hero. C-E spend the cube budget, so they belong in the same pass
as a fresh 1/16/64-hero render measurement (HEROES_V2 14.7).

**Decided (owner, 2026-12-02):** "a b c d e you can do all that but no need to rework the heroes already made".

- **All five options are adopted for heroes made from now on.** C's "for every hero" now means every new hero, and so
  does "they show on every hero" under the table, for A. Only B reaches every hero, through the overlay below.
- **The heroes already made keep their art.** They are not rebuilt with A, C, D or E: the eight slice heroes (Natsuho,
  Hinae, Benika, Yugen, Kagenori, Ambrose, Ilsabet, Tobimaru) and the two boss looks (`the_wither`,
  `the_ender_dragon`).
- **B is a shared overlay** (the lead's choice, not the owner's words). It is one shared geometry and texture that the
  renderer draws above any hero's head, shown by the mood system and by emote clips. No hero file holds its bones, so
  it reaches the heroes already made without changing their files. This replaces the table's "hidden symbol bones"
  in each hero.
- **Order of building.** Nothing of A to E was built when this was decided. The art round after the one now running
  builds A, C, D, E and the B geometry in `tools/herogen`, each opt-in per hero source, so the heroes already made
  build byte-identical. A later Java round draws the B overlay in game.
- The cube budget still applies: C to E land with a fresh 1/16/64-hero render measurement (HEROES_V2 14.7).
- **Status** (one dated line per option; the plan is `notes/artpass-ae.md`, the as-built notes `notes/artgen.md`,
  "Art pass A-E"):
  - A: built in the tool (2026-12-03, step 1); step 1r look check passed (2026-12-10) with `tones.root_light: true`
    as the default, which keeps the in-face root light and lower band and adds the per-cube tones; look check owed
    (step 7, owner).
  - C: built in the tool (2026-12-10, step 2); measurement owed (the Java round's 1/16/64-hero render measurement,
    HEROES_V2 14.7). By the study's own measure the three `hair_mass` parts take a hero's hair to at least 1.84 head
    widths and its far silhouette to 1.45 (the made heroes: 1.34-1.99, 15 of 18 under 1.8, and 1.15-1.72); helmets
    are waived (owner, 2026-12-03).
  - D: built in the tool (2026-12-10, step 3); measurement owed (the same render measurement). Four fringes (hem,
    cuff, collar, boot) and four props (knotted cord, pouch, bead string, lacing) on `fine_` bones: 4-26 cubes a
    part, 1 LOD cube (the pouch's body), six bones for the whole kit; the hem fringe hangs from a wrap top's hem line
    so the legs stay clear in the walk and the run.
  - E: built in the tool (2026-12-10, step 4); measurement owed (the same render measurement); the review gate
    judges whether it reads (step 7, question 19). On teen and adult bases the chest and waist boxes become 3 or 4
    pieces narrowing to the waist inside the base's envelope (+1 or +2 LOD cubes, no bone); chibi keeps the box;
    the tops and robes paint the pieces, so it shows under them, and only the breastplate hides it.
  - B: tool side built (2026-12-10, step 5); in game owed (the Java round, `notes/artpass-ae.md` 3.9). Eight symbols
    of our own (anger, gloom, question, exclaim, sparkle, sweat, zzz, ellipsis; 52 cubes) in one shared overlay,
    staged in `tools/herogen/staging/overlay/` outside `src/`, shown by the emote clips and moods they answer; the
    crown rule places them above every made hero without changing its files.
  - The demo: built in the tool (2026-12-11, step 6); review gate (step 7) and owner's look owed. Halden
    (`style_halden`), an original adult lock keeper with A, C, D and E on, beside his off twin. The previews are in
    `previews/artpass/halden_*.png` and `halden_move.gif`.
