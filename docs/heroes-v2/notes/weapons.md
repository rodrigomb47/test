# Weapons for new heroes: the design rule

## 0. Status and the owner's request

Designer round, 2026-12-03, revised the same day with the critics' findings (section 11). **Status: design, docs
only. Nothing in this file is built.** The rule (tasks T0-T12) is built after the art pass A-E round
(`artpass-ae.md`) finishes its last step (step 7 and the owner's look), and before any new hero is designed (batch 1's
first kit). Two parts wait for their first users: conjured move props (T13, batch 4) and the thrown state (T14,
batch 2). Baseline: commit `f88cecb` (art pass step 0a). The measurements were taken on an
extracted copy of `53097b5`; `git diff --stat 53097b5 f88cecb -- herosrc tools/herogen docs/heroes-v2` shows only
the art round's four new files (`frozen.py`, `madeset.py`, the golden and its test), so every number holds at
`f88cecb`. Each build task starts by checking that again (task T0). Some facts come from the art round's work in
progress, not yet committed at `f88cecb`: `artpass.py`, the third lookup of `build.hero_path`
(`herosrc/style/artpass/`) and `build.artpass_ids()`. This plan builds on them as the art pass plan describes them,
and T0 re-checks them as committed.

The owner's words (2026-12-03, verbatim):

> "Also one thing i would like you to do in future hero designs is their weapon, try to give an extra attention in
> their weapon design, i dont want you to change the one already made but the hero with a lance, her weapon looks
> like a sword. / Also its ok to be ambitious with heros skins and aninations"

What the owner's words settle:

- **New heroes' weapons get extra care**, and each reads as its kind: a lance looks like a lance, not a sword.
- **The made heroes keep their weapons** ("i dont want you to change the one already made").
- **Hero looks ("skins") and animations may be ambitious.**

The lead's readings, which this plan follows (`docs/HANDOFF.md` section 2, item 21):

- **"The hero with a lance" is Ilsabet Frostmere.** Her move Frost Lance Charge is done with a longsword, so the name
  promises a lance the hero does not carry. Section 1.4 measures why it reads as a sword.
- **She stays as she is**, the lead's reading of "i dont want you to change the one already made". The lead offered
  the owner a fix in case one was meant; section 9 describes it, and nothing in the build plan waits for the answer.
- **The made set is kept byte for byte**: the 18 ids of `tools/herogen/madeset.py` (`MADE_IDS`, pinned by
  `MADE_IDS_SHA256`), the same list the art pass grandfathers. The weapon rule grandfathers exactly that list and
  never extends it. Nothing in the build plan (section 8) edits a made hero, a made weapon part or a made preview.
- **"Ambitious" is a standing permission about looks and animations** of new heroes (richer weapons, more flourishes,
  secondary motion, intros and victories), not a request for alternate costumes. Every bigger budget still passes the
  1/16/64 render measurement (section 6).

What this plan does:

- **Every hero designed from now on gets a designed weapon**: its own part, a declared class, a look that reads as
  that class at fight distance, its own carry, draw and flourishes. Section 3 states the rule (W1-W8), section 4 how
  `herogen check` holds it. Its first job is that no new hero repeats Ilsabet's case (W1).

What this plan keeps true at every step:

- **The made set builds byte-identical** (`frozen.py verify` passes after every task).
- **Player-like.** A weapon's look never changes reach (3.5 blocks), damage, poise or gear. The gear follows the
  style's mechanical item, as today (W7).
- **Originality.** Every weapon is an original design. None may read as the signature weapon of an existing
  character from any game, anime or manga, and never a HoYoverse character's. WineFox, Luka and the wolf-girl model
  are reference only (W6).
- **Plain status words.** A check is "built in the tool"; anything that depends on the game is "measurement owed"
  until the Java round measures it. Numbers not yet tried on a prototype are marked PROPOSED, with the task that
  measures them.

Terms: **px** is a rig (model) pixel: 1 px = 0.56 / 16 = 0.035 blocks. **H** is the body height to the top of the
head, `head_y + 10`: adult 52 px (1.82 blocks), teen 45, chibi 35. **Screen px** is a pixel of the player's screen.
**Fine** cubes sit on `fine_` bones and are not drawn beyond 20 blocks (`HeroLod.FINE_DISTANCE`). **Cue** is a shape
feature that names the weapon's class. **Vamplate**: the cone or disc guard in front of a lance's grip. **Pennon**:
the small flag below a lance's head. **Couch**: to hold a lance levelled under the arm for a charge. **Culling box**:
the box round a hero outside which the game stops drawing it.

Contents: 0 status and the owner's request, 1 what the made weapons teach, 2 weapon classes, 3 the rules W1-W8,
4 checks, 5 animation, 6 ambition and budgets, 7 images for the owner, 8 build plan, 9 appendix: Ilsabet,
10 questions for the owner, 11 critique.

## 1. What the made weapons teach

### 1.1 How the audit measured

A read-only audit (scratch scripts, nothing committed) rendered the ten made heroes with herogen's orthographic
software renderer from their committed assets, weapon drawn (frame 0 of `combat.idle`), and measured every weapon.

| Scale | Screen px per rig px (times the hero's render scale) |
|---|---|
| Lineup previews (`hero_previews.py` `LINEUP_SCALE`) | 8 |
| In game, 1920x1080, FOV 70, 16 blocks | 1.687 (21 blocks: 1.285) |
| In game, 1280x720 (the project's capture setting), 16 blocks | 1.125 (21 blocks: 0.857) |

The 1080p scale was checked against an in-game capture (`previews/game/cp1/test_rig_lod_20_blocks.png`: 55.5 px
measured against 55.2 predicted). A rule built on 1080p alone would pass weapons that are 1 px wide in the 720p
captures, so this doc uses 720p at 16 blocks as the design distance. Value contrast is CIELAB L*: the audit's
backdrops are grass 42.9 (`grass_block_top` with the plains tint), stone 52.6 and sky about 68.

### 1.2 The made weapons as a player sees them

Length is the true 3D length in px with its share of H. Stroke is the median cross-section of the outline at
16 blocks, 1080p (multiply by 0.667 for 720p). Hidden is the share behind the body; "over" is the share drawn in
front of the body, against the outfit.

| Weapon (hero) | Length (H) | Stroke at 16 | Hidden / over | L* | Reads at 16 blocks? |
|---|---|---|---|---|---|
| cauldron_staff (Ambrose) | 34.4 (0.66) | 2.3-2.7 | 0.07 | 8-11 | yes, also at 21: a dark diagonal with a hook |
| iron_club (Benika) | 23.5 (0.45) | 5.5-7.8 | 0.14-0.21 | 24-28 | yes; at 21 a plain bar (studs are fine) |
| kite_shield (Ilsabet) | 15.9 (0.31) | 7.4-13.5 | 0 | 69.5 | yes, the largest weapon area of the set |
| wither_rose_sceptre (Wither) | 15.8 (0.30) | 1.7 | 0.14-0.18 | 1-2 | yes, as a black wand or mace |
| longsword (Ilsabet) | 21.2 (0.41) | 1.9-2.5 | 0.16-0.20 | 35-52 | side-on only; on stone from the side dE 2.3 |
| katana (Kagenori) | 22.4 (0.43) | 1.3-1.9 | over 1.0 front, 0.6 at 3/4 | 52-60 | no: a dashed line, grey on grey |
| purification_wand (Hinae) | 13.3 (0.26) | tuft 3.6-5.9, rod 1.1 | 0.09-0.13 | 32-48 | as a whisk; her outfit's value |
| folding_fan (Yugen) | 11.2 (0.21) | 3.0-4.0 | 0.14-0.17 | 33-50 | as a baton; closed, grass value |
| short_blade (Tobimaru) | 14.3 (0.28) | 0.8-3.2 | over 0.44-1.0 | 10 | no: L* 10 on a L* 10 outfit, reverse grip |
| kunai (Tobimaru) | 9.3 (0.18) | 1.2-1.7 | 0.31-0.48 | 41-46 | no: a 5-15 px sliver |
| talisman_fan (Hinae) | 5.5 (0.11) | 1.9-7 | over 0.66-1.0 | 50-66 | no: 0.15 px strips over her body |
| claw_gauntlet (Natsuho) | claws 4.9 (0.09) | 0.8-1.6 | 0.01-0.11 | 39-42 | as a fist: sub-pixel claws, grass value |
| dragon_claws (Dragon) | talons 4.4 (0.09) | 2.1-3.4 | 0-0.13 | 2-3 | as a fist: dark on a dark outfit (dE 0.2-3.5) |

Four of thirteen read as a weapon at 16 blocks: the staff, the club, the shield and the sceptre. The longsword reads
as a sword only side-on. Everything else vanishes or reads as a fist. Sheathed, every made weapon is at most 2% of
the hero's pixels from the front; only back-mounted large props show, and only from behind (the shield 15.6%, the
staff 7.9%).

### 1.3 Lessons

1. **One-pixel blades.** Every bladed weapon measures a stroke of 0.8-2.5 screen px at 16 blocks (1080p); the blunt
   ones 2.3-7.8. An edge-on blade of 0.36-0.44 px is sub-pixel; a line under about 2 screen px at an angle breaks
   into dashes (the katana and the longsword at 21 blocks).
2. **Length against H.** At 0.45 H or more a weapon reads (staff 0.66, club 0.45). At 0.41-0.43 (longsword, katana)
   only side-on. At 0.30 or less it vanishes unless its value stands apart (the sceptre, L* 1-2).
3. **Value.** Grey metal (L* 50-55) equals stone (52.6); mid tones equal grass (42.9). A weapon in its owner's
   outfit value disappears (Tobimaru's blade 10 against 10; the Dragon's talons; the sceptre held across the gown).
4. **Hidden by the body.** The katana from the front, the short blade and the talisman fan are mostly over the body.
5. **Fine cubes carry cues that vanish beyond 20 blocks.** The club's 16 studs and loop, the longsword's cross-guard
   tips and the scabbard's end cap, the sceptre's rose petal, thorns and leaves are all fine. The type cue must be in
   non-fine cubes.
6. **The scabbard outdraws the blade.** Ilsabet in the charge: scabbard 89 screen px against the sword's 13 at
   16 blocks. Tobimaru: 595 against 77 and 148 at lineup. An empty dark scabbard is a stronger line than its blade.
7. **Reverse grip foreshortens** (Tobimaru's blade: 18 px at 3/4 against 112 from the side).
8. **Small weapons need a carrier.** The talisman fan, kunai, claws and closed fan cannot read alone at 16 blocks.
   They need a bigger outline (an open fan), a held-out pose, or an effect.
9. **What reads is a type outline at 3/4 and from the side**, not detail: the staff's hook with its hanging pot, the
   shield's kite shape, the sceptre's ball on a rod. Two types that differ only by a tip or a guard (lance against
   sword, wand against whisk) need length and outline differences above the 2-3 screen px floor.

### 1.4 The Ilsabet case

**The plain cause: she carries a sword.** Her kit sheet (`docs/heroes-v2/kits/ilsabet_frostmere.txt:21`) says
"Weapon: a longsword in her right hand and a kite shield with the frost-lily emblem in her left"; her source declares
`weapons/longsword` and the off-hand `weapons/kite_shield` (`ilsabet_frostmere.hero.json:581-606`), style
`sword_shield`, gear `["iron_sword","shield"]`. "Lance" appears only in the move's name and in the pose text: pose
`ils.fl_set`, "the sword levelled past its right edge like a lance" (`:2405-2406`), and `move.frost_lance_charge`
(`:5304`, 2.7 s, hit at 0.90). The pose levels a sword; it cannot make one.

**Why the pipeline let it through.** No polearm style is built (7 of 16 libraries exist), no lance part exists, the
procedure of `ROSTER_PLAN.md` section 7 treats the weapon as one item of the art block, and nothing compares a
move's name with the weapon. The first planned lance, row 154 Roderic Lancefield (batch 1, "polearm: lance and
pavise", signature "Lance charge across the arena; stops hard against walls"), has the same signature as her move.

**Measured in the hit pose** (0.90 s, held to 1.30 s; body 432.6 px tall at lineup scale):

| View | Sword projected (lineup) | Hidden | Past the shield edge | At 16 blocks, 1080p |
|---|---|---|---|---|
| 3/4 front | 98 px (0.23 of the body) | 58%, behind the shield and body | 52.7 px | 13 px (11 x 1) |
| Her right side | 173 px (0.40) | - | 14.8 px | 61 px (36 x 2) |
| Head-on | 48 px (0.11) | - | 0 px | 20 px (10 x 2) |

At 16 blocks the empty scabbard is 89 px from 3/4 and 56 head-on, the shield 270 and 323 px. At 21 blocks the
sword is 9-31 px. A spot-check from this round (hit frame, 3/4 front) gave 57.8% hidden and 52.7 px past the shield,
matching the audit.

**Why it reads as a sword:**

1. Its length is 0.41 H, and only 0.11-0.23 of the body's height of it shows from the front and 3/4.
2. The gold cross-guard is its only shape cue, and it is a sword's.
3. The empty dark scabbard at her hip (L* 12.6, against the lit blade's 68) says "a sword drawn from here".
4. There is no cone head, no vamplate and no pennon.
5. The shield covers the grip half.

**What a lance needs to read.** A scratch mock lance (never a design; it is in the audit's scratch folder with a red
"MOCK" banner) of 60.5 px (1.16 H) with a stepped vamplate, a striped tapering shaft, a socketed head and a
swallow-tail pennon was put in her hand in the same frame. Its tip is about 2.2 blocks from her centre, inside the
reach the move already has. Three lessons carry into the class sheet of 2.2:

- **Length flips the read.** 16 blocks: the shaft is 31 x 3 screen px at 3/4 and 60 px long from the side, against
  the sword's 11 x 1. Length reads from the side and 3/4, not head-on.
- **Head-on, the vamplate is the only cue** (64 screen px against 14 for the shaft), and a metal vamplate (L* about
  83) merges with a white shield (70). It needs a value of its own and a place outside the shield's outline.
- **The head and pennon need width.** The mock's head was as wide as its shaft (3 screen px) and barely read: a
  head needs a width step of at least 1 screen px over the shaft. The pennon showed edge-on in most views (3 px at
  3/4): it needs a droop or two planes.

### 1.5 The back-test: the proposed floors against the made set

Section 4's geometric and render floors were tried on the made weapons before they were written down, so that they
pass what reads and fail what does not. Cue width is the second-largest extent of the non-fine cue cubes times the
hero's scale (the cue cubes of made parts were picked by hand; new parts name them in `reads`, 4.1). Value fails
when the cue's L* is within 15 of both grass and stone, that is inside 37.6-57.9.

| Weapon | Length / H (class floor) | Cue width (floor 2.0) | Cue L* (fails in 37.6-57.9) | Outside body (0.6) | Audit |
|---|---|---|---|---|---|
| cauldron_staff | 0.66 (staff 0.60) pass | 4.90 (head) pass | 8-11 pass | about 0.93 pass | reads |
| iron_club | 0.45 (club 0.42) pass | 4.54 (head) pass | 24-28 pass | 0.79-0.86 pass | reads |
| kite_shield | shield: none | 8.11 (face) pass | 69.5 pass | shields exempt | reads |
| wither_rose_sceptre | wand: carrier rule | 2.18 (head) pass | 1-2 pass | 0.82-0.86 pass | reads |
| longsword | 0.41 (sword 0.45) fail | 1.46 (blade) fail | 35-52 fail | charge hit 0.42 fail | side-on only |
| katana | 0.43 (katana 0.48) fail | 1.1-1.71 fail | 52-60 partly fail | 0.40 fail | no |
| short_blade | dagger: carrier rule | 0.98 fail | 10, body overlap fail | fail | no |
| kunai | dagger: carrier rule | 0.39 fail | 41-46 fail | fail | no |
| claw_gauntlet | claws: carrier rule | 0.3 per claw fail | 39-42 fail | - | no |
| folding_fan (closed) | fan: opens about 30 degrees (100) fail | 3.30 (leaf) pass | 33-50 fail | - | no |
| purification_wand | wand: carrier rule | 5.14 (tuft) pass | 32-48 fail | - | as a whisk |
| talisman_fan | focus: carrier rule | strips 0.15 fail | 50-66 partly fail | over 0.66-1.0 fail | no |

For the staff, the club and the sceptre the share outside the body is 1 minus the audit's hidden share (none of them is
held over the body). Every weapon the audit saw read passes every floor; every weapon it saw vanish fails at least one.
The wand passes on width but fails on value, which is the audit's verdict (a white tuft that reads as a whisk). The
floors are therefore used as ERRORs for new heroes (section 4). Tasks T3 and T4 pin this table in a test (4.4) so a
later change of a floor that flips a made weapon's verdict fails loudly; the made heroes themselves only ever get
NOTEs.

The value and visibility cells are the audit's ranges. T4 fixes the statistic (K14: the median L* of the cue's
visible pixels in frame 0 of the drawn idle at 3/4 front; K15: that frame and the first `hit` marker of each move that
names the weapon) and gives the two "partly fail" cells (katana, talisman fan) a plain verdict; both weapons fail other
columns, so the per-weapon pattern does not hang on them. Two floors added in revision, the drawn cue width of K18 and
the fan's opening angle (2.7), are PROPOSED: T4 back-tests them on the made set before they become ERRORs. The fan's
30 degrees is computed from the part's cubes (geometry only, no render).

## 2. Weapon classes

### 2.1 How to read the class sheets

The roster's 200 rows map to the classes below (the map is in the study's scratch `weapon_classes.tsv`; task T6 puts
it in `tools/roster/roster_data.py`, from which `check_roster.py --json` writes `roster.json`). Counts are all /
planned / made.

| Class | Rows | First batch | Style (built or not) | Made part |
|---|---|---|---|---|
| lance | 3 / 3 / 0 | B1 (154) | polearm (not built) | none |
| spear | 6 / 6 / 0 | B1 (153) | polearm; 34 in sword_shield | none |
| glaive / naginata | 3 / 3 / 0 | B3 (58) | polearm | none |
| trident | 3 / 3 / 0 | B1 (135) | polearm | none |
| javelin (thrown polearm) | 1 / 1 / 0 | B7 (33) | polearm | none |
| halberd | 0 | - | - | none |
| sword (one-hand, great, thrusting) | 23 / 22 / 1 | B1 | sword_shield, greatblade, rapier | longsword |
| katana (with nodachi) | 12 / 11 / 1 | B1 | katana; 67 in greatblade | katana |
| dagger (knife, kunai, cleaver) | 11 / 10 / 1 | B1 | twin_blades; 90 in katana | short_blade, kunai |
| staff (caster, martial) | 12 / 11 / 1 | B1 | staff; 57 in instrument | cauldron_staff |
| wand / sceptre | 5 / 4 / 1 | B1 | focus, staff | purification_wand |
| club / mace | 5 / 4 / 1 | B1 | hammer; 25 in sword_shield | iron_club |
| hammer | 8 / 8 / 0 | B1 | hammer | none |
| axe | 10 / 10 / 0 | B2 | axe; 156 in sword_shield | none |
| scythe (great, sickle, chain) | 10 / 10 / 0 | B2 | scythe; 38 in twin_blades | none |
| bow | 13 / 13 / 0 | B1 | bow | none |
| crossbow (with launchers, firearms) | 15 / 15 / 0 | B2 | crossbow | none |
| fan | 14 / 13 / 1 | B2 | fan; 6 (made) in focus | folding_fan |
| gauntlet / claws | 15 / 14 / 1 | B3 | fists | claw_gauntlet |
| thrown (stars, flasks) | 2 / 2 / 0 | B3 | focus | kunai |
| instrument | 13 / 13 / 0 | B1 | instrument | none |
| focus prop, whip, tool | 16 / 16 / 0 | B1 | focus, rapier, others | talisman_fan |

The counts are the study's; the default of 2.8 moves row 152 from lance to spear. Shields are a secondary class
(12 rows; only the kite shield exists). The px numbers below are for the adult (H 52); on a teen (H 45) or a chibi
(H 35) the lengths follow the fractions of H. Widths are absolute floors in px times the hero's scale, on every base
the hero is built on, because a screen pixel does not shrink with the hero (parts scale with the form by
`k = 0.6 + 0.4 * head_y / 42`: chibi 0.838, teen 0.933, adult 1.0, so a chibi part needs wider params to keep a
cue at 2.0 px). At 720p and 16 blocks 1 px is 1.125 screen px times the hero's scale.

What every class sheet gives: the **read cues** (the 2-4 shape features that make a player name it at a glance and at
16 blocks); **proportions**; **grips** (the `hand` value and the hand poses, and for a flat head its **head plane**);
the **stowed place** (a `sheath`); the **style** it needs; **materials and detail ideas**. Mechanics never follow the
look: every polearm row's gear is a trident (`check_roster.py` `STYLE_MECH`), reach stays 3.5 blocks, and a move's
range comes from the kit.

**Common to the polearms (2.2-2.6).**

- **Carry: `back_up`** (head up, diagonal across the back, the butt below the hip): the study's probe passed the
  ground rule on every base up to length 70. Not `back` (head down): it fails the ground rule above about hero
  height (about 56 px on an adult). Not `hip` or `obi`: past hero height the shaft trails about 1.7 blocks behind
  the body, and `hip` fails the ground rule by 1.4 H.
- **Sized for the game.** Long weapons are drawn at game size: a lance is 1.05-1.3 times the hero's height (a real
  lance is longer), because a longer one would be cut off, or vanish, near the edge of the screen. The demo sheets of
  7.2 show the sizes to the owner.
- **Height and the culling box.** The box is the hitbox inflated by 1.5 blocks on every side
  (`HeroEntity.CULLING_MARGIN`, `HeroEntity.java:155,1020-1021`); the hitbox is 0.6 x scale blocks wide
  (`HeroSize.WIDTH`, `HeroSize.java:18,75`) and at most 1.98 blocks tall. So its top is 1.5 blocks over the hitbox
  (about 3.3 blocks, 95 px, over an adult's feet) and its side is 0.3 x scale + 1.5 blocks (1.8 on an adult) from
  the hero's centre; the box is axis-aligned, so the worst case is a hero facing along an axis. Carried on
  `back_up`, a 1.4 H polearm reaches about 87.5 px (3.06 blocks), under the top; held in the staff's stance, the
  same polearm puts its tip at 98.5 px (3.45 blocks), above it. So a polearm is at most 1.3 H long and its stance
  holds the tip under the top (K12, ERROR). Levelled (the couch, the thrust, the sweep), a polearm of 1.05-1.3 H
  reaches about 1.6-2.2 blocks ahead of the centre, at or past the side, so its tip can be cut where the hero stands
  just off the screen's edge. That part of K12 is a NOTE until the Java round gives opted-in heroes their own margin
  (J7, 8.3), which must land before the first polearm hero ships (batch 1).
- **Head plane** (every flat head: the trident's prongs, the glaive's or naginata's blade, the halberd's blade; in
  2.7 also the axe bit, the scythe blade and the fan's leaf): the head spreads along the part's x axis, across the
  hand. The hand's -y points forward when the shaft is upright (`cauldron_staff`'s note), so a head spread along y
  is edge-on from the front and 3/4: the review's probe saw a trident read as one spike, and a glaive blade as a
  1 px line, until the head was turned to x. The hand poses of 5.2, the `back_up` carry and each move's key frame
  show the face at 3/4 front (K18).
- **Grips.** `hand: "both"` with `grip2` on the shaft ahead of the grip. Between the hands the spacing is bounded by
  the chibi's arm (9.75 px shoulder to grip, from G6c). A thrust slides the shaft through the front hand: new parts
  may set `grip2_slide` (up to 4 px; today's fixed 1.2) and write `grip2` as an expression of `k` (task T2).
- **Texture.** A 1.2 px shaft gets one texel across (`uvpack`), so patterns run along the shaft: bands, gauge marks,
  spiral steps, never a motif across it. The shaft costs almost nothing in texture.

### 2.2 Lance (rows 154 and 110; row 152 by default a spear, 2.8)

Read cues:

1. **Longer than the hero is tall** (1.05-1.3 H). This is the cue that separates it from every sword.
2. **The vamplate**: a stepped cone or disc guard ahead of the grip, at least 3 times the shaft's width, in a value
   apart from the outfit and from any shield (|dL| at least 15 against both).
3. **A pennon** below the head, drooping or in two planes so it shows at 3/4 (recommended, not required).

At 16 blocks (720p) the lance is told from a spear by its vamplate, and from a sword by its length and the vamplate
(the review's probe, from the front, 3/4 and the side). The taper (thick at the vamplate, thin toward a small socketed
point with a width step) narrows the shaft by only 0.2-0.4 px, under W3's cue floor, so it is a detail that shows at
lineup scale and in close-up, not a read cue.

| Piece | Adult px | Against H | Note |
|---|---|---|---|
| Total length | 55-68 | 1.05-1.3 | tip inside the move's range and under the culling top |
| Shaft | 1.2-1.5 at the grip end, 1.0-1.2 near the head | | one texel across |
| Vamplate | 4.5-6.0 across, 3 steps, 3-5 long in all | | 6-10 px ahead of the grip |
| Head | 5-7 long; base flare at least shaft + 1.2 (about 2.5-3) | 0.10-0.14 | the 1 screen px width step |
| Butt | 6-9 behind the grip, with a cap | 0.12-0.18 | |
| Pennon | 3-5 x 5-7, 20-30 degrees of droop or two planes | | edge-on in most views otherwise |

- **Grips**: polearm style, `both`, with the couch hand pose (the mock's lesson in 1.4, and 5.4): the right hand
  behind the vamplate, the shaft under the right arm, the left hand forward on the shaft. A one-hand lance beside a
  shield (row 154's pavise) needs the variant of task T11, because `apply_weapon` allows an off-hand only when the
  main weapon is right-hand only (`parts.py:999`).
- **Stowed**: `back_up`.
- **Style**: polearm, with the couched charge as the class's signature move (5.4).
- **Materials and details**: a wooden shaft with painted bands or a spiral along it; a metal or lacquered vamplate
  with a rim trim and a stamped mark on its face; a leather grip wrap behind it; a darker socket collar under a
  steel head; a cloth pennon with a two-tone split (an emblem on a 3 x 5 face is only a few texels). Distinct from a
  sword: length and the vamplate, never a cross-guard. Distinct from a spear: the vamplate (the taper only up close).

### 2.3 Spear (rows 153, 8, 193, 66, 97, 34, and 152 by default)

Read cues:

1. **A long straight shaft of even width** (0.95-1.25 H).
2. **A leaf or diamond head clearly wider than the shaft**: at least 2.5 px and at least shaft + 1.2.
3. **A socket collar, binding or tassel** at the head's base.
4. **No hand guard** (that is the lance's cue); a winged spear (row 8's cross-bladed spear) adds a cross-bar of lugs.

| Piece | Adult px | Against H |
|---|---|---|
| Total length | 49-65 | 0.95-1.25 |
| Head | 6-10 long, 2.5-3.5 wide | 0.12-0.20 |
| Shaft | 1.2-1.4, even | |
| Butt spike or cap | 1.5-3 | |
| Tassel | 2-4 below the head, 1.5-2.5 wide | |

- **Grips**: `both`, mid guard, hands 6-10 px apart on an adult (narrower on the chibi). Row 34 (sword_shield, a
  turtle-shell shield and a short spear) uses a one-hand spear variant (T11).
- **Stowed**: `back_up`.
- **Style**: polearm: the thrust (the shaft slides through the front hand), the low sweep, the vault (plant and
  swing). Throws need the thrown state (question 2, task T14).
- **Materials and details**: hardwood shaft, steel or bronze head with a darker fuller line, coloured horsehair or
  cord tassel (secondary motion, T10), cord bindings at the socket. Row 66 also carries a banner (worn on the back,
  2.8); row 97's "formation banner spear" carries the banner as an oversize pennon.

### 2.4 Glaive and naginata (rows 58, 79, 30)

Read cues:

1. **A long curved single-edged blade** on a shaft, about a third of the weapon (0.25-0.4 H).
2. **The curve**: in cuboids, 3-4 blade segments each rotated 5-10 degrees more than the last, the edge sweeping away
   from a straighter back.
3. **A guard disc or collar** (3-4.5 px across) where blade meets shaft.
4. **A broad blade face** of 2.5-3.5 px, wider than any sword blade here, in a value apart from the shaft.

| Piece | Adult px | Against H |
|---|---|---|
| Total length | 47-62 | 0.9-1.2 |
| Blade | 13-21 long, face 2.5-3.5 | 0.25-0.4 |
| Shaft | 1.2-1.4 | |
| Guard | 3-4.5 across | |
| Butt cap or ferrule | 2-4 | |

- **Grips**: `both`, wide grip. The blade's face spreads along the part's x axis (head plane, 2.1), not along y: a
  blade whose edge faces -y, the sword convention, is a 1 px line from the front and 3/4 when the shaft is upright.
  Which side of x the edge faces follows the class's main cut (the sweep); the hand poses roll the shaft so the face
  shows at 3/4 front in the stance, the carry and each move's key frame (K18).
- **Stowed**: `back_up`, blade up. A blade cover, if any, does not stay on the body (lesson 6).
- **Style**: polearm, with the wide sweep and the figure-eight wheel as the class's flourishes.
- **Materials and details**: a dark lacquered shaft with metal rings and a pale blade (two value bands at least
  25 L* apart); row 30's feathers hang below the guard (secondary motion); row 79's monk's glaive has a ringed
  pommel and prayer cord.

### 2.5 Trident (rows 135, 172, 35)

Read cues:

1. **Three prongs, the middle one longer**, joined by a crossbar: the head 4-6 px wide.
2. **Gaps that show**: each prong and each gap at least 0.9 px (1 screen px at 720p and 16 blocks).
3. **A long shaft**, 0.9-1.2 H. Barbs are fine detail.

| Piece | Adult px | Against H |
|---|---|---|
| Total length | 47-62 | 0.9-1.2 |
| Head | 6-9 long, 4-6 wide | 0.12-0.18 |
| Prongs and gaps | at least 0.9 each | |

- **Grips**: `both`, mid guard; an overhand grip for the throw. The prongs spread along the part's x axis (head plane,
  2.1): along y the fork shows only from the side. With the head face-on, the 0.9 px prongs and gaps survive at
  16 blocks (the review's probe).
- **Stowed**: `back_up`.
- **Style**: polearm (thrust, the throw of row 172 with the thrown state, T14).
- **Materials and details**: bronze, coral, shell, kelp wraps. Row 135's "three-pronged sceptre" is a trident in
  this class (a regal one, full length), not a short wand (2.8). Row 35's fishing line is a conjured line shown in
  its move (T13).

### 2.6 Javelin and halberd

- **Javelin** (row 33, ice javelins): a short spear, 0.7-0.9 H, leaf head at least 2.5 px; carried as a bundle of
  three on the back. Throwing needs the thrown state (T14) and a projectile model (`HEROES_V2` A9 has none for it).
- **Halberd**: no row needs one. Reserved cues: an axe blade, a spike and a back hook on a 1.0-1.3 H shaft.

### 2.7 The other classes

| Class | Read cues (2-4) | Length / H | Cue (at least 2.0 px) | Carry and style | Note |
|---|---|---|---|---|---|
| sword, one-hand | blade + cross-guard + pommel | 0.45-0.6 | blade face, guard | hip; sword_shield | scabbard rule |
| greatsword | broad blade 3-5 + long grip | 0.75-1.1 | blade face | back; greatblade | no guardless slab (W6) |
| thrusting sword | long narrow blade + cup or swept hilt | 0.5-0.65 | hilt 3+ | hip; rapier | the hilt is the cue |
| katana, nodachi | slight curve, round guard, long grip | 0.48-0.6; nodachi 0.7+ | blade face | obi; katana | |
| dagger, knife, cleaver | blade + guard; in pairs | 0.2-0.3 | carrier rule | waist_back; twin_blades | |
| staff, caster | shaft + a head shape (crook, ring, orb) | 0.6-0.9 | head 3+ | back_up; staff | |
| staff, martial | even shaft + end caps; no head | 0.9-1.1 | caps 2+ | back_up; polearm | rows 81, 101, 181 |
| wand, sceptre | rod + a large head | 0.25-0.35 | head 2+ | hip_same, obi; focus | carrier rule |
| club, mace | handle + heavy head (flanges, studs in non-fine) | 0.42-0.6 | head 3.5+ | back; hammer | |
| hammer | handle + block head with a face | 0.45-0.8 | head 4+ | back; hammer | |
| axe | haft + a bit (blade) face 4+ | 0.45-0.8 | bit face | back, hip; axe | head plane (2.1) |
| scythe, great | long snath + curved blade at a right angle | 0.9-1.2 | blade 2.5+ | back_up; scythe | head plane |
| sickle, chain sickle | short handle, hooked blade, chain | 0.25-0.35 | carrier rule | waist_back; scythe | |
| bow | two curved limbs + string; limb 1.5+ | 0.6-0.9 | limb curve | back; bow | string is fine |
| crossbow, launcher, gun | stock + prod (or barrel) at a right angle | 0.35-0.6 | prod 0.3 H | back, hip; crossbow | |
| fan | an open leaf when drawn, face on | chord 0.15 H+ | opening 100 degrees+ | obi, hip; fan | head plane |
| claws, gauntlets | an oversize gauntlet; claws 1+ wide | gauntlet 0.15+ | gauntlet | worn; fists | carrier rule |
| whip | coloured handle + a lash shown in motion | handle 0.2+ | handle 2+ | hip; rapier | lash is an effect |
| instrument | its own outline (lute body, drum, harp frame) | per kind | body 3+ | back; instrument | |
| focus prop | an outline that names it (tome, lantern, mirror) | 0.15+ | outline 3+ | per kind; focus | carrier rule |
| shield (secondary) | its outline: kite, round, tower, pavise | face 6+ | rim value apart | back_flat | |

**The carrier rule** (dagger, wand, sickle, claws, thrown, focus props, any weapon under 0.3 H): the part declares at
least one carrier in `reads.carrier`, and the visual review judges it:

- `outline`: a pair crossed, an open fan, an oversize gauntlet: a combined outline that passes the cue floor;
- `pose`: a held-out drawn idle that puts at least 60% of the weapon outside the body at 3/4;
- `glow`: a value-apart glow or trail on the weapon in its attack clips (phase glow or a VFX at `vfx_tip`);
- `case`: a holster or sheath whose shape names the class (never a dark empty scabbard, lesson 6).

**The fan's open-leaf rule** (on the hand copy, and also in the drawn idle and the key frames when the fan opens by
animation): the leaf opens at least 100 degrees about its rivet (PROPOSED; T4 sets it), measured in the leaf's own
plane over the corners of the leaf cubes in the outer half of its radius, so the cubes' width near the rivet does not
count; the part names the rivet in `reads.pivot`. Its chord (longest extent) is at least 0.15 H (7.8 px on an adult).
Yugen's closed fan opens about 30 degrees by this measure (computed from its part's cubes) and fails, which is the
audit's "reads as a baton". A ratio of the leaf's extents would not do: it is 0.50 both for the closed fan and for a
fan opened 180 degrees, and higher for one opened 60 degrees.

### 2.8 Rows that need a decision before their batch

Rows whose text names another class than their weapon, or whose weapon sits in another class's style. Each has the
default the batch agent applies (the lead can change it; none is an owner question):

- **152 Torin Highspear (B8)**: weapon "dragoon lance", surname "spear", signature a high jump dive. *Default:* a
  spear (class spear) with an original head, so the surname matches. The class change does not clear the dragoon look
  (famous dragoons carry spears as well as lances): his helm and jump still need the search (W6).
- **154 Roderic Lancefield (B1)**: a one-hand lance and a pavise in a two-hand style; his signature is Ilsabet's move.
  *Default:* a one-hand lance with the pavise through the T11 variant. His charge differs from hers in timing and in
  how it stops (the batch's distinctness check), and it is done with a real lance.
- **110 Tamsin Rook (B4)**: "banner lance"; "the planted banner shelters allies". *Default:* the banner is the
  lance's oversize pennon; the planted banner is a conjured copy shown in that move (T13).
- **135 Belphira Ashenthrone (B1)**: a "three-pronged sceptre" in polearm, with a casting signature. *Default:* class
  trident, full length and regal; her casting poses start from `polearm.plant`.
- **146 Morden Kesh (B5)**: a focus tome; signature "bone spears". *Default:* the spears are conjured projectiles of
  class spear (T13 and a projectile model, `HEROES_V2` A9), or the move is renamed.
- **66 Chiyo Akazonae (B6)**: a straight spear, "a spear-wall sweep", and a banner. *Default:* spear; the sweep is the
  polearm sweep; the banner is worn on her back.
- **35 Minamo Kawazoe (B8)**: a fishing trident; "reels foes in with a fishing line". *Default:* trident; the line is
  a conjured line from the tip in that move (T13).
- **34 Genkichi Kawabe (B8)**: a short spear in sword_shield. *Default:* the one-hand spear variant (T11).
- **25 Ganzo Ishidoro (B3)** and **156 Runa Ironvow (B2)**: a club and an axe in sword_shield. *Default:*
  sword_shield variants with overhand strikes (club) and chops (axe).
- **38 Itoha Kurozome (B2)**: sickles in twin_blades. *Default:* a twin_blades sickle variant (hooking cuts).
- **90 Ryuzo Kosho (B2)**: a slicing knife in katana. *Default:* style twin_blades, class dagger.
- **171 Ondine Shellbright (B2)**: an instrument, and the look says "coral staff". *Default:* drop the staff from the
  look; the shell is her weapon.
- **117 Agathe Morrow (B7)**: a tome in phase 1, a mace in phase 2, one style. *Default:* decided at batch 7; one
  style (hammer) with the phase-1 tome as a carried focus prop.
- **81, 101, 181 (B6-B8)**: martial staves in the caster staff style. *Default:* style polearm, class martial staff;
  81's pole vault is the polearm vault.
- **57, 94, 95 (B2-B5)**: a bell staff in instrument, flying swords in focus, a jade whisk in staff. *Default:*
  flagged for the batch; each needs a variant or a carrier, decided with its kit.

Names that contain a class word inside a longer word (Highspear, Lancefield) give a NOTE (K2, 4.4), never an ERROR.

## 3. The rules for every new hero

These apply to every hero id outside the made set: roster heroes, bosses and fixtures designed from now on. A hero
with no weapon (bare fists or wraps, 6 rows) meets W1 and W7 only. Each rule names the checks of section 4 that hold
it; what no check can measure is in the visual review (4.6).

### W1. The class is set at the kit stage

- The kit sheet's "Weapon:" line names the weapon's class with a word of that class (2.1), and its "in game terms"
  line names the mechanical item. The weapon part declares the same class (W2).
- A move name, move id, ultimate name, roster signature or title that names a weapon class with a **hard word**
  (a whole word) must be done with a weapon of that class, or with a **conjured prop** of that class drawn in that
  move (a prop that appears for that move only, declared in `art.weaponpass.conjured`, task T13). "Frost Lance
  Charge" with a sword is the case this forbids.
- **Hard words** (an ERROR on mismatch): lance; spear, pike; glaive, naginata; halberd; trident; javelin; sword,
  longsword, greatsword, broadsword, sabre, cutlass, rapier, katana, nodachi; dagger, knife, kunai; axe, hatchet;
  hammer, maul, mallet; club, mace; scythe, sickle; crossbow; gun, musket, cannon, pistol; wand, sceptre; whip.
  Word families: "sword" is met by every sword class and by katana and dagger; "spear" by spear and javelin;
  "polearm" by any polearm class.
- **Soft words** (a NOTE to judge, because they often mean something else): shield, pavise, aegis (a barrier
  effect); bow (a polite bow); staff (house staff); fan (a spread, as in "Kunai Fan"); claw, talon; blade.
- **The hero's name, and class words inside longer words** (Highspear, Lancefield), give a NOTE only.
- The roster is checked the same way before a kit exists: `check_roster.py` reads each row's signature against its
  class (task T6), so the next "lance charge with a sword" is caught at the row, before any art.
- Back-test on the made set: the only hard mismatch is Frost Lance Charge (a NOTE for Ilsabet, grandfathered). The
  other weapon words match (Meteor Club, Claw String, Kunai Fan, Fan Cut, Shield Bash, Talisman Fan; "the Iron Club
  Oni"). On the 200 roster signatures the only hard mismatch is row 146's "bone spears" (2.8), pinned as pending
  until its batch decides (T6).
- Checks: K2, K3, K6.

### W2. The weapon is its own part, designed for that hero

- Each new hero has its own weapon part, `herosrc/parts/weapons/<hero_id>_<class>.json` (and its own off-hand part
  if it carries one). No other hero or fixture uses it.
- The part declares (new keys, in new parts only, task T2): `class`; `owner` (the hero id); `motif`, one line that
  ties the weapon to the hero's story and palette ("a lock keeper's gauge post: linen with olive depth marks, a
  sluice-wheel guard"); `reads`, the cue roles mapped to cube names (4.1); `cleared`, the file where the weapon's
  originality search is recorded (W6).
- No unchanged reuse: a part whose cubes equal another weapons/ part's (ids and the new keys left out) is an error.
  A new part may start as a copy, but its outline must change; the visual review judges that two weapons of one
  class are told apart in the lineup.
- The shared library of about 70 weapon parts at "3-5 props per style" (`HEROES_V2.md` 13.3) is superseded: the
  roster's 192 planned prop strings are all distinct, so a part per hero costs about 190 parts against 70 planned.
  The 14 made parts (`sword_plain` among them) stay as starting templates. Task T12 reconciles the docs.
- Checks: K4, K7.

### W3. Readable at three distances

The weapon must read as its class in close-up, at lineup scale and at fight distance: 16 blocks at 720p (and at
21 blocks, where fine cubes are gone). The floors come from the audit and the back-test of 1.5:

- **Length**: the true length of the drawn weapon over H within its class's range (2.2-2.7).
- **Cue width**: every cue (the `reads` roles) at least 2.0 px times the hero's scale, on every base the hero is
  built on: 2.25 screen px at 720p and 16 blocks, 3.4 at 1080p. That is the smallest cue the audit saw read (the
  sceptre's head, 2.18).
- **Cues are never fine.** Fine cubes may add detail, never the class.
- **Value against the world**: the cue's L* at least 15 from grass (42.9) or from stone (52.6), so outside
  37.6-57.9. Grey metal and mid tones are inside that band; a blade of them needs a darker grip, a lighter edge band
  or a coloured fuller to carry the cue.
- **Value against the body**: where the drawn weapon overlaps the body at 3/4 front, |dL| at least 15 against the
  body pixels it covers. (A plain "against the outfit" rule would fail the staff, which reads: 8-11 against 17, but
  only 7% of it overlaps.)
- **Visibility**: at least 60% of the weapon's projected outline outside the body outline at 3/4 front, in the drawn
  idle and in the key frame of every move that names it. Shields are exempt.
- **Face to the camera** (PROPOSED until T4 back-tests it): each cue's drawn width, the narrow side of its projected
  outline, at least 2.0 px times the hero's scale in K15's frames (3/4 front) and in the stowed carry from 3/4 back.
  This catches a flat head turned edge-on, which the model-space width (K9) passes (head plane, 2.1).
- **Recommended, not a floor: the scabbard does not outdraw the weapon**: a scabbard that stays on the body while
  the weapon is drawn has a projected area at most the weapon's visible area at 3/4, or a value within 15 of the
  outfit next to it. A NOTE (K16): no made weapon was back-tested on it (1.5), and lesson 6 is judged in review.
- **Small classes declare a carrier** (2.7), and a fan meets the open-leaf rule.
- **Recommended, not a floor: two value bands** inside the weapon, at least 25 L* apart (a dark grip and a light head,
  a dark vamplate and a light shaft), so a cue that sits near one backdrop still has a band that reads on it. A NOTE
  (K14), because weapons that read have one band: the sceptre (L* 1-2), the staff (8-11) and the club (24-28).
- Checks: K8, K9, K14-K18.

### W4. Detail and craft

- **Tones and materials**: at least three slots used (main, trim, detail or alt) across at least two materials
  (wood and metal, lacquer and cloth, bone and leather). Weapon colours are the hero's palette slots plus cube tones
  (`tone`, -2 to +2 on the slot's ramp), never free hex values: a part's slots name palette slots only
  (`parts.py` `slot()`, `palette.SLOTS`).
- **A wrap, a trim and a mark**: at least one wrap or binding (grip wrap, socket cord), one trim (`trim` edge on the
  head, guard or vamplate) and one mark tied to the motif (an emblem `stamp`, a `pattern`, gauge marks, an
  engraving band).
- **Secondary motion** on every polearm and on any weapon over 0.6 H: a tassel, pennon, ribbon, cord or chain.
  Until task T10 lets weapon parts carry a `secondary` chain, it is a static piece in two planes, angled so it shows
  at 3/4.
- **The art pass's D kit** (fringes, cords, beads, lacing) may dress the weapon, drawn as the weapon's own cubes:
  D counts worn `trims/` and `props/` parts, and weapon parts stay in `weapons/` (the grip checks key on that
  prefix), so a weapon never earns D credit and never sits in `props/`.
- **Phase looks**: a hero with phases changes the weapon's look in at least one phase (a `phase_glow`, a phase cube
  set, a frost crust). A NOTE, not an error.
- **The sheathed copy** may make detail cubes fine with `"fine": "sheathed"`, which keeps the LOD count low.
- Checks: K10 (fewer than three palette slots is a NOTE); the materials, wraps, trims and marks and their quality
  are the visual review's (V3).

### W5. Motion that shows the weapon

- **A style of the weapon's class** (`CLASS_STYLES`, 4.2): a lance, spear, glaive or trident is polearm; a club in
  sword_shield needs that style's club variant (2.8).
- **Its own draw and stow**: the hero's own `draw` and `sheathe` clips, reaching the part's carry (the style's
  generic draw may not match a long `back_up` shaft or an obi draw).
- **At least two weapon flourishes** among the hero's own clips: an idle quirk with the weapon (spin and re-seat,
  check the edge, shake out the pennon, plant and lean), a victory or intro beat with it.
- **Signature moves show what the weapon is**: in every move that names the weapon, and in at least one signature,
  the weapon is drawn and its key frame passes W3's visibility.
- **Held right in every clip**: body depth and ground on every drawn tick of the hero's own clips; for a two-handed
  weapon the second hand on the shaft on every drawn tick, except in clips marked one-handed (clip meta
  `grip: "one"`: draw, sheathe, intro, victory, the rest pose); coplanar faces in the hand poses and in the key frame
  of each move.
- **Inside the culling box** (2.1): no tick puts the weapon above the top of today's box (ERROR); past its side
  (1.8 blocks from an adult's centre) is a NOTE until the Java round's per-hero margin (J7) lands.
- Checks: K5, K11-K13, K15, K18.

### W6. Originality

- The name and concept search of `ROSTER_PLAN.md` section 8 (item 2) covers the weapon: queries for the weapon's
  concept (its class with its motif and signature move) as well as the hero's. The search is done when the part is
  made, ahead of the batch's clearance step. The part's `cleared` key names the record: `herosrc/clearance/<batch>.md`
  for roster heroes (`ROSTER_PLAN.md` section 8, item 4), artgen.md for fixtures and the demo.
- The visual review (`ROSTER_PLAN.md` section 8, items 3 and 5) compares the weapon's silhouette with famous signature
  weapons; a match changes at least two of: head shape, guard, length class, carry.
- Watch list from the roster study (recall, unverified, for the search): 152's dragon helm with a lance and a high
  jump (keep the head and guard plainly original: no dragon-head point, no wing guard; his class change to spear does
  not clear the dragoon look); 153's wyvern helm and diving thrusts (batch 1: no dragon- or wyvern-head blade, no wing
  guard, and dives that differ in look from the famous dragoon "Jump"); 157's returning thrown axe; 165's harp that is
  also a bow; 191's rocket fists; 12, 23, 72 and 112's oversized blades (no guardless slab, no cleaver with a round
  hole, no cloth-wrapped tang).
- Search terms for polearms (recall, unverified): a red barbed spear (Gae Bolg), a red forked twisted lance
  (Longinus), a giant conical lance (Rhongomyniad), a dragon-head crescent glaive (guandao).
- Never a HoYoverse character's weapon; the reference models (WineFox, Luka, the wolf-girl model) are never a source
  for a weapon.
- Checks: K7 (the record exists); the judgement is the review's.

### W7. Mechanics stay player-like

- The look never changes reach (`HeroForms.MELEE_REACH` 3.5 blocks), damage, poise or gear. The gear follows the
  style's mechanical item (`STYLE_MECH`: polearm is a trident), and the kit sheet's "in game terms" line says so.
- A move's range comes from its kit; the weapon's tip in that move stays within it (the demo lance's tip is about
  2.2 blocks from the hero's centre, inside its charge's range, though past the side of today's culling box, 2.1).
- A thrown weapon leaves the hand only through the thrown state (question 2, task T14); until then a throwing move
  uses a projectile look and the weapon stays in hand.

### W8. Budgets, and the ambition they allow

- **Weapon part**: at most 30 cubes in the hand copy, at most 12 of them non-fine. Built, a part counts about double
  (hand copy and sheathed copy), so a 30-cube lance adds about 60 cubes and 24 LOD cubes, less with
  `"fine": "sheathed"`.
- **Hero**: the rig's caps (300 cubes, 130 LOD cubes, 100 bones, textures 256x128 or 256x256) and the own-clip cap
  (24, or the raised cap of 6.4 once measured).
- Anything bigger is measured first (section 6).
- Checks: K10, and the existing budget checks.

## 4. Checks

### 4.1 The opt-in and the new part keys

A new hero opts in with one block inside `art` (inside `art` for the same reason as `art.artpass`:
`BuiltinHeroesTest` compares top-level fields):

```json
"weaponpass": {"version": 1,
               "conjured": [{"move": "<move id>", "class": "<class>", "part": "weapons/<hero_id>_<prop>"}]}
```

- `version` is 1. `conjured` is optional; an entry makes a class word in that move's name legal (W1). Until task T13
  builds move props, any `conjured` entry is the error "conjured weapon props are not built yet (task T13)", so the
  rule fails closed and nothing half-built ships.
- `parse(art)` validates the block as `artpass.parse` does: an unknown key or a bad value is an error.
- The class itself lives in the part, not the hero: one source of truth that the sheets and the roster check read.

New keys of a weapon part (task T2; accepted in any part, used only by new parts, because an edited made part
changes the made heroes' source hash):

| Key | Value | Used by |
|---|---|---|
| `class` | a class id of `weaponpass.CLASSES` | K2-K5, K8, the sheets |
| `owner` | the hero id | K4 |
| `motif` | one line | K4, the sheet's caption |
| `reads` | `{"cue": [cubes], "carrier": "outline", "pose", "glow" or "case", "pivot": cube}` | K9, K14, K17, K18 |
| `cleared` | the record of the originality search: `herosrc/clearance/<batch>.md`, or artgen.md for a fixture | K7 |
| `grip2_slide` | px the second hand may slide along the shaft (default `grips.GRIP2_SLIDE`, 1.2; at most 4) | K11 |
| `grip2` | may be an expression of `k` (today plain numbers only, `grips.py:216`) | K11 |
| `secondary` | the existing part chain key (pennon, tassel), honoured on weapon parts from task T10 | budgets |

### 4.2 The module

New `tools/herogen/weaponpass.py`, built like `artpass.py`: at its top it imports only `madeset` and the standard
library (`build` will import it, and the Java unit suite loads that chain), and it imports render code lazily inside
the render checks.

```python
GRANDFATHERED = frozenset(madeset.MADE_IDS)      # the 18 made ids; never extended
CLASSES = (...)                                   # the class ids of 2.1-2.7
CLASS_STYLES = {...}                              # class -> styles that may carry it, and named variants
WORDS = {"hard": {...}, "soft": {...}}            # W1's lists, word -> class family
FLOORS = {...}                                    # class -> (length min, length max) over H, carrier or not
MADE_WEAPON_CLASSES = {...}                       # made part -> class, pinned like MADE_IDS (made parts carry none)
MADE_CUES = {...}                                 # made part -> [cue cube names], for the back-test pin
def parse(art): ...
def problems(hero_id, hero, built=None): ...      # -> (errors, notes)
def own_clip_cap(hero): ...                       # 24; a raised cap only once measured and J8 is built (6.4)
```

- A grandfathered id with `art.weaponpass` gets the error "<id> is a made hero (owner, 2026-12-03: 'i dont want you
  to change the one already made'); it keeps its weapon: remove art.weaponpass".
- A grandfathered id without it gets NOTEs only: the made weapon's class words, and for Ilsabet the line
  "frost_lance_charge names a lance; her weapon is a longsword (the made set keeps its weapons; weapons.md 1.4
  and 9)".
- Any other id without the block gets one error: "<id>: new heroes use the weapon rule (owner, 2026-12-03;
  docs/heroes-v2/notes/weapons.md)". With the block, one error per failed check, each naming the rule (W1-W8), the
  measured number and the floor.

### 4.3 Where it runs

The same places as the art pass rule (`artpass-ae.md` section 4):

- `herogen check` (`cli.cmd_check`) for every id it checks, after the art pass rule. `check --weaponpass` adds the
  demo fixtures (`build.weaponpass_ids()`, 7.2).
- The unit suite: `test_weaponpass_rule.test_every_source` runs `weaponpass.problems` on every id of
  `hero_ids() + style_ids() + artpass_ids() + weaponpass_ids()`: no errors outside `GRANDFATHERED`, and no
  grandfathered id carries the block. Made ids pass `built=None` (NOTEs from the source only); their measured verdicts
  come from the back-test pin, which reads their committed assets.
- `herogen build` in write mode refuses a `herosrc/heroes` id with weapon errors, after the art pass's three
  write-mode rules. Gradle's `verifyHeroAssets` runs `check --all`, so the rule also runs in the Java build.
- Never in `assets.check_committed`: `HeroAssetsTest` compares its messages with the Java checker's, so a new NOTE
  there fails the Java suite. `assets.py` is not edited.
- The render checks (K14-K18) render a few frames per hero. Their time is measured in task T4; if a hero's render
  checks take more than about 20 s, T4 caches their results by source hash in a file outside the repository.

### 4.4 What `herogen check` measures

Each check names its rule, its level and the task that builds it.

- **K1** (all; ERROR; T1): the block is present on a new id, absent on a made id, with valid keys.
- **K2** (W1; T1): hard class words (whole words) in move names and ids, the ultimate's name and the title,
  against the part's class family: ERROR. The hero's name, words inside longer words and soft words: NOTE.
- **K3** (W1; T1): the kit sheet's "Weapon:" line has a word of the class: ERROR when the sheet exists, NOTE before.
- **K4** (W2; ERROR; T1): the part has `class`, `owner` equal to the id, a `motif` and `reads`; no other id uses it;
  its cubes do not equal another part's.
- **K5** (W5; ERROR; T1): the hero's style is in `CLASS_STYLES[class]` or is a named variant.
- **K6** (W1; ERROR; T1): a `conjured` entry is "not built yet (task T13)" until T13.
- **K7** (W6; ERROR; T1): `cleared` is present, and the file it names exists and names the hero id.
- **K8** (W3; ERROR; T3): the drawn length over H is within the class range, on every base the hero builds.
- **K9** (W3; ERROR; T3): each `reads.cue` group is non-fine, and its second-largest extent times the hero's scale is
  at least 2.0 px (in model space; K18 measures the drawn width).
- **K10** (W8, W4; T3): the part has at most 30 cubes, at most 12 of them non-fine: ERROR. It names fewer than three
  palette slots: NOTE.
- **K11** (W5; ERROR; T3): the style has hand poses visible to `grips` (none is an error: the check would pass
  empty); `grips.problems` with this weapon (coplanar faces included); `grips.animation_problems` on every drawn tick
  of the hero's own clips, with the second hand checked on every drawn tick of a `hand: both` weapon except in clips
  marked `grip: "one"` (today it is checked only in `GRIP2_CLIPS`, `grips.py:268`, which leaves out every `move.*`);
  coplanar faces in the key frame of each move.
- **K12** (W5; T3): in every tick of every clip the hero plays, the weapon's top stays under the culling box's top
  (hitbox height + 1.5 blocks): ERROR. Its horizontal reach past the box's side (0.3 x scale + 1.5 blocks from the
  centre): a NOTE with the number, until J7 lets an opted-in hero carry its own margin; then an ERROR against that
  margin.
- **K13** (W5; T3): own `draw` and `sheathe` clips: ERROR if missing; fewer than two flourishes: NOTE.
- **K14** (W3; T4): the cue's L* (the median of its visible pixels in frame 0 of the drawn idle at 3/4 front) outside
  37.6-57.9, and |dL| at least 15 against the body where it overlaps: ERROR. Two value bands 25 apart: NOTE.
- **K15** (W3, W5; ERROR; T4): at least 60% of the weapon outside the body outline at 3/4 front, in frame 0 of the
  drawn idle and in the key frame (the first `hit` marker) of each move that names the weapon.
- **K16** (W3; NOTE; T4): a staying scabbard's area against the weapon's visible area at 3/4.
- **K17** (W3; ERROR; T4): a small class has `reads.carrier`; a fan's leaf opens at least 100 degrees about
  `reads.pivot` (PROPOSED) with a chord of at least 0.15 H (2.7).
- **K18** (W3; ERROR once T4's back-test holds, PROPOSED; T4): each cue's drawn width (the narrow side of its projected
  outline) at least 2.0 px times the hero's scale in K15's frames and in the stowed carry from 3/4 back.

`herogen check` does not run `grips.animation_problems` on a hero's own clips today (`cli._anim_problems` runs the
quality checks only; the per-hero tests run it). K11 adds it for opted-in heroes. It also closes the hole the study
found: a style whose hand poses are not in `herosrc/anim/poses/` passes the hand-pose check with nothing checked
(`grips.style_poses` reads only `animlib.pose_library()`), so a polearm style would pass empty today. And
`grips.held(name)` and `grips.pose` expand a pose with the global pose library only (`grips.py:59-64`), so a hand pose
defined in a style file would not resolve: T3 keys them on (style, name) and expands with `animlib.style_poses(style)`
(4.5).

**Negative tests** (`tools/herogen/tests/test_weaponpass_rule.py`; each built in memory, nothing written). "The
test lance" is a part built inside the test file (a shaft, a three-step vamplate, a head: the study's probe lance with
`reads`), because the demo lance does not exist before T7. Test parts reach the build through one helper of T1
(`tests/weaponpass_fixtures.py`) that patches `parts.load_part` to serve named in-memory parts before the disk;
`weapon_defaults` and `_place_weapon` look it up in the module, so the one patch covers `grips` and `build`, and
`build.source_hash` skips a file that does not exist. No production code changes for it:

1. `style_garrick` copied as `style_newcomer` (no block) → the "new heroes use the weapon rule" error.
2. `ilsabet_frostmere` with `art.weaponpass` added → the "made hero" error; without it → the Frost Lance Charge NOTE
   and no error.
3. A test hero with a lance part and a move named "Frost Sword Cut" → the K2 error naming "Sword"; a move named
   "Rime Blade" → a NOTE only ("blade" is a soft word).
4. A test hero with a longsword-class part and a move "Ice Lance Charge" → K2 error; with a `conjured` lance entry
   for that move → the K6 "not built yet" error instead.
5. A test hero whose part is a byte copy of `weapons/longsword` with only `owner` and `class` added → K4 error.
6. Two test heroes wearing the same new part → K4 error on the second.
7. The test lance at 0.9 H → K8 error with both numbers; the same at 1.1 H → no K8 error.
8. The test lance with its vamplate made fine → K9 error ("cue is fine").
9. A test hero in style polearm with no `hand_poses` visible to `grips` (before T8a, or removed in memory) → K11
   error "no hand poses".
10. A test hero whose `attack.1` puts the second hand 6 px off the shaft → K11 error naming the tick.
11. A test hero without an own `sheathe` → K13 error.
12. The test lance with its vamplate recoloured to L* 48 → K14 error; on a test hero whose outfit equals the
    shaft's value where it crosses the body → the body-value error.
13. A test hero holding the test lance, with an own `combat.idle` that puts the lance behind the body → K15 error.
14. A dagger-class test part without `reads.carrier` → K17 error; Yugen's closed fan as a new fan part → the
    open-leaf error.
15. `weaponpass.GRANDFATHERED | {"style_newcomer"}` → the pin test fails (the list never grows).
16. A test hero holding the test lance whose own `move.couched_charge` puts the left hand 6 px off the shaft → K11
    error naming the move and the tick; the same hero's own `draw` (marked `grip: "one"`) → no second-hand error.
17. A polearm style file in memory whose `hand_poses` names a pose it does not define → a clear error naming the
    pose (T3).
18. A test trident with its prongs spread along the part's y axis, held in the staff stance (the only built two-hand
    upright stance before T8a) → K18 error; the same head spread along x → no K18 error (T4).
19. A test fan opened 180 degrees → no open-leaf error; the same leaf opened 60 degrees → the open-leaf error (T4).
20. The test lance in a stance that lifts its tip over the box's top → K12 error; levelled past the box's side →
    a K12 NOTE only (T3).

**The back-test pin** (T3 and T4): the made heroes are measured with the same functions (as NOTEs) from their
committed assets (`HeroAssets.committed`, frozen by the golden; about a second each, against about two minutes to
build one), with the hand-written `MADE_WEAPON_CLASSES` and `MADE_CUES` of `weaponpass.py`, because made parts carry
no `class` or `reads` and are never edited. The pass and fail pattern of the table in 1.5 is asserted; a floor change
that flips a made weapon's verdict fails it.

### 4.5 The made set

`weaponpass.GRANDFATHERED = frozenset(madeset.MADE_IDS)`: the same 18 ids and the same pin as the art pass
(`MADE_IDS_SHA256`, test 5 of `artpass-ae.md` 1.5). Never extended: a new hero is never a made hero. The made heroes
get NOTEs only, never an error, and their files, parts and previews are never edited by this rule.

**Frozen surfaces** (the art round's golden records them; each weapon task avoids them as listed):

- **`herosrc/anim/poses/*.json`**: the pose folder is hashed into `_core`, every `_style_*` and every timing file,
  so a new file there fails the golden for all 18 ids. The polearm hand poses are defined in
  `herosrc/anim/styles/polearm.json` (its `poses`) and named in its `"hand_poses"` list; T3 makes
  `grips.style_poses` list them and `grips.held`/`grips.pose` expand them with `animlib.style_poses(style)`, keyed on
  (style, name). A test shows the seven existing styles give the same `held()` channels as at HEAD.
- **`herosrc/anim/secondary.json` and `herosrc/bases/*.json`**: hashed into every library and every hero file
  (`anim/library.py` `_shared_sources`), and the secondary bake reads only that file (`anim/secondary.py`). Never
  edited: weapon chains take another route (T10).
- **The made weapon parts**: each made hero's source hash covers its props. Never edited; the new keys appear only
  in new parts.
- **`previews/parts/weapons.png`**: `partsheet` puts every `weapons/` part on it. It is filtered to the 14 made parts
  (T5); new weapons go to `previews/weapons/`.
- **Art pass D test 8** ("part ids outside `ARTPASS_CATEGORIES` equal the baseline"): rescoped in T5 to leave out
  weapon parts that carry an `owner`, with the lead, once the art round is closed.
- **`anim/style_preview.py` `HEROES`, its README, `herosrc/style/outfits.json`**: recorded previews; not touched.
  The polearm preview is written by `herogen weapon-previews`.
- **`herosrc/rig/rig_v3.json`**: hashed into every made hero; its budgets are not edited. A raised own-clip cap
  lives in code (6.4).
- **`_style_polearm` in `src/`**: once `styles/polearm.json` exists, `check --all` and gradle's `herogenBuildCheck`
  expect its written output. T8a writes it in the same commit as the style file, after the lead lifts the art-round
  lock (or sets `HEROGEN_WRITE_SRC=1` for that write).

`frozen.verify` checks recorded paths only and allows a new library file, so a new `_style_polearm` and new parts
pass it; every task still runs `herogen frozen` before its commit.

### 4.6 What stays in the visual review

The review gate (task R, then the owner's look) and each batch's review (`HEROES_V2` 14.4 gate 2, "weapon held right
in every style animation"; `ROSTER_PLAN` section 8, item 3) judge from the weapon sheet (7.1):

- V1: it reads as its class at a glance, in close-up, at lineup scale and at 16 blocks.
- V2: the motif fits the hero's story and palette, and the weapon could not belong to another hero of the class.
- V3: craft: tones, materials, wraps, trims and marks look made, not placeholder.
- V4: it is not, and does not suggest, a famous character's signature weapon.
- V5: the draw, flourishes and signature moves read as this class's motion.
- V6: the carrier of a small weapon works (2.7).

## 5. Animation

### 5.1 One polearm library; class motion in hand poses and hero moves

The 16 style names stay (`anim/library.py` `STYLES`), and polearm stays one two-handed library ("two-handed mid
guard; thrust, sweep, vault; throw", `HEROES_V2.md` 13.6). Eighteen roster rows will use it: the 15 the roster writes
as polearm (2 lances, 6 spears with row 152 by the default of 2.8, 3 glaives, 3 tridents and 1 javelin hero) and the
three martial staves of 2.8 (81, 101, 181); row 34's one-hand spear comes through T11's variant. So a single string
of clips would turn "a lance that reads as a sword" into "a lance that reads as a spear". The class differences live
in three places that already exist:

- **Shared hand poses of the style** (5.2): every polearm hero's own moves extend them, as Ilsabet's own pose
  `ils.fl_set` extends the sword_shield poses.
- **Hero variants** (`herosrc/anim/variants/`): a variant is copied into the hero's own file and counts toward the
  own-clip cap.
- **The hero's own clips** (`move.<id>`, draw, sheathe, flourishes).

### 5.2 The polearm hand poses

In `herosrc/anim/styles/polearm.json` (its `poses`), named in its `"hand_poses"` list so `grips` checks them (4.5).
Each roll of the shaft shows a flat head's face at 3/4 front (head plane, 2.1). Each is solved
offline per base as in G6c (artgen.md), with the chibi's 9.75 px arm setting the hand spacing, and a `form` field
where a pose touches the ground (the planted butt), as the club slam does.

| Pose | What it is | Used by |
|---|---|---|
| `polearm.stance` | mid guard: both hands, shaft diagonal, head up about 30 degrees, tip under the box | every class |
| `polearm.high` | overhand, head forward and down, for the dive and the throw | spear, trident, javelin |
| `polearm.couch` | shaft levelled under the right arm, left hand forward, head at chest height | lance charge |
| `polearm.thrust` | the couch or stance extended, the shaft slid through the front hand | spear, trident, lance |
| `polearm.sweep` | low horizontal arc at knee height, both hands wide | glaive, spear sweep |
| `polearm.plant` | butt planted beside the front foot, both hands high on the shaft | vault, brace, banner, casting |
| `polearm.rest` | upright at the side, butt on the ground, one hand | intro, victory, idle quirks |

### 5.3 The polearm clips

The library's clips (the usual set of a style): `combat.idle` (mid guard, breathing, a slow head bob), `combat.run`
(the shaft trailed low at the side), `attack.1` thrust, `attack.2` sweep, `attack.3` thrust and a butt strike on the
recovery, `draw` (from `back_up`: reach over the shoulder, pull down and forward, the left hand meets the shaft,
turn to mid guard; 0.6-0.8 s, `weapon:drawn` at the hand-off), `sheathe` (the reverse), `guard` (shaft across, both
hands), `guard.loop`, `guard.hit`, `guard.hit.loop`, `dodge` (a back-step with the shaft trailing), `intro` (plant
and lift), `victory` (plant and salute), `taunt` (a spin). `attack.ranged` (the throw) waits for the thrown state
(question 2): until then a polearm hero's ranged move is its own clip with a projectile look. `draw`, `sheathe`,
`intro`, `victory` and the clips that use `polearm.rest` carry the clip meta `grip: "one"` (one hand on the shaft),
so K11 does not ask for the left hand there.

### 5.4 The couched charge

The class's signature motion and the demo's move (7.2), modelled on `move.frost_lance_charge` (2.7 s, hit at 0.90):

1. **Tell** (0.0-0.6 s): from mid guard the lance lowers into the couch, the body leans, the pennon swings.
2. **Run** (0.6-0.9 s and after the hit): alternating run poses with the couch held, head level at chest height,
   the pennon streaming back. The charge is the hero's own clip, so the pennon's keys are baked into it once T10
   lands (a fixed trailing angle before); in the style's shared clips the pennon only sways as the body turns (T10).
3. **Hit** (0.9 s): a lunge and a 2-3 px extension of the lance; the tip stays inside the move's range.
4. **Stop**: the front foot digs in, the tip lifts, and the lance returns to mid guard.

Seen from 3/4 front, the vamplate sits outside the shield line (a lancer with a pavise keeps the pavise on the
left and the vamplate to the right of it), and at least 60% of the lance lies outside the body (K15).

### 5.5 Weapon clips per hero

Own clips every new hero with a weapon carries (W5): `draw`, `sheathe`, at least two flourishes, and every signature
move that uses the weapon. A typical plan against the cap of 24:

| Own clips | Count |
|---|---|
| draw, sheathe | 2 |
| weapon flourishes (idle quirks with the weapon) | 2-3 |
| intro, victory | 2 |
| moves and ultimate (7 moves, 1-2 for the ultimate) | 8-9 |
| other quirks, phase transition, moments | 4-6 |
| **total** | **18-22** |

The made heroes use 18-23 own clips (Ender Dragon 23, Ambrose 22, Ilsabet 19), so the cap binds; 6.4 says how it may
be raised.

### 5.6 What "ambitious" allows in animation

Within the budgets of section 6, for new heroes:

- more quirks and weapon flourishes (a spin, a pennon shake, a check of the edge, a plant and lean);
- the hero's own intro and victory clips with the weapon, not only the style's;
- secondary motion on weapons (pennons, tassels, ribbons, cords, chains; T10): baked into the hero's own clips, and
  swaying with the body's turn in the style's shared clips, as part chains do today;
- layered oscillation in long moves (Ilsabet's charge alternates run poses with oscillate layers);
- weapon-specific phase transitions (the weapon changes look with a flourish);
- held key frames on hits, so the weapon's outline is seen in the key frame K15 measures.

### 5.7 The other styles

Bow, instrument and rapier are needed in batch 1; axe, crossbow, fan, greatblade and scythe in batch 2 (HEROES_V2
G8). They are not this doc's tasks, but each follows the same pattern: hand poses in the style file under
`"hand_poses"`, checked by `grips`; class motion in shared poses and hero moves; variants for the misfits of 2.8
(`sword_shield` with a spear, a club or an axe; `twin_blades` with sickles; polearm with a one-hand lance and a
shield, T11).

## 6. Ambition and budgets

### 6.1 What the permission unlocks

For new heroes, the owner's "its ok to be ambitious with heros skins and aninations" means:

- weapons up to the W8 budget (30 cubes), with two-plane cloth, motif marks and phase looks;
- polearms and great weapons longer than the hero is tall (2.1), inside the culling box;
- secondary-motion bones on weapons and outfits up to the rig's 100 bones;
- 256x256 textures for heroes with large weapons (`HEROES_V2` 4.3 already allows them);
- more own clips (flourishes, intro, victory, quirks) up to the cap, and above it once measured (6.4).

It does not mean alternate costumes, a new skin system, or more cubes than the rig allows.

For outfits, hair and faces, the permission works through the art pass A-E rule (`artpass-ae.md` section 4, with its
own budgets). This doc covers weapons and animation. Any bigger budget there is the art pass lead's call and goes
through the same 1/16/64 measurement.

### 6.2 The budgets that still bind

| Budget | Value | Where it is enforced | Made heroes today |
|---|---|---|---|
| Bones | 100 | `rig_v3.json`, `validate.check_geometry` | 61-98 (Yugen 95, Dragon 98) |
| Cubes | 300 | `validate.check_geometry` | 173-298 (Ilsabet 237, Yugen 298) |
| LOD cubes (outside `fine_`) | 130 | `validate.py:67-74` | 82-127 (Kagenori, Wither, Yugen 127) |
| Own clips | 24 per hero file | `anim/quality.py:395-398`; Java `HeroAssetCheck.java:61,941` | 18-23 |
| Texture | 256x128 or 256x256 | `uvpack.py:166-176` (the first size that fits) | 3 heroes at 256x256 |
| Own animation file | 1 MB (PROPOSED) | new, T3 adds it as a NOTE | 397-778 KB |
| Weapon part | 30 cubes, 12 non-fine | K10 | 4-24 cubes |
| Client cost | the 1/16/64 measurement (6.3) | the Java round | CP1 numbers |

The made weapons already spend 6-37 LOD cubes (their weapon, sheath and mount bones, phase copies included). A new
hero's weapon of 12 non-fine cubes costs about 24 built LOD cubes (hand copy and sheathed copy), inside that range,
which leaves the rest of the hero about 106 LOD cubes before the art pass's C and D add theirs.

The bone number for new heroes is the rig's 100. The 72 of `SLICE_PLAN.md` was the slice's own target; the slice
tests that assert it (`test_ilsabet` test_budgets) stay as they are for their heroes. Server tick cost does not grow
with looks: the server does not animate the model. The client's cost does, which is what the measurement judges.

### 6.3 The measurement that judges

The 1/16/64 render measurement of `HEROES_V2` 14.7: lineups of 1, 16 and 64 heroes on the Xvfb client with
`-Dfactionclash.heroRenderStats`, compared with the CP1 numbers (software GL: 5.0 ms for one hero, 2.1-2.9 ms each
with 16, 0.93-1.29 ms each with 64). The Java round runs it as it runs the art pass's (`artpass-ae.md` 7): the demo
built into a dev-only resource pack outside `src/` and registered as a fixture hero.

- **Pass** (PROPOSED): measured in one session, a lineup of the heaviest new hero (the demo lancer with the art pass
  on, its lance and its secondary motion) costs per hero at most 1.25 times a lineup of a made hero (Ilsabet: 237
  cubes, 125 LOD cubes) at 16 and at 64. A ratio, because the CP1 numbers were taken at load average 6-9 and a later
  run gave 0.6-0.9 ms for one hero against CP1's 5.0 (`HEROES_V2.md` 15.2): a fixed millisecond threshold would judge
  the machine's load. CP1's numbers stay the recorded reference. The 1-hero number is noise-bound on software GL and
  is recorded, not judged.
- Also recorded: the own animation file size, the resource reload time with the demo pack, and the frames per second.
- Until it is run, everything in this section is "built in the tool, measurement owed".

### 6.4 Raising the own-clip cap

The cap of 24 comes from `rig_v3.json`, which is hashed into every made hero and is not edited, and is enforced twice:
in Python (`anim/quality.py:395-398`) and in the Java asset checker (`HeroAssetCheck.BUDGET_OWN_ANIMATIONS`, `:61`,
`checkOwnBudget` at `:938-944`; `HeroAssetsTest` pins it to the rig's number and tests 25 clips failing), which
gradle's `verifyHeroAssets` runs. Raising it takes both sides. If the measurement passes with a test hero of 32 own
clips (and its file size and reload time are within the 6.2 ceilings), and the Java round has built J8 (8.3), the lead
may raise the cap for opted-in heroes only: `anim/quality.py` asks `weaponpass.own_clip_cap(hero)`, which returns 24
for every made hero and 32 (PROPOSED) for a hero with `art.weaponpass`, and the build writes that cap into the
hero's `visual.json` (only for such a hero, so made heroes' files stay the same) for the Java checker to read. Until
both are in, the cap stays 24 on both sides, and no task here depends on a higher one.

## 7. Images for the owner

### 7.1 A weapon sheet per new hero

`docs/heroes-v2/previews/weapons/<hero_id>.png`, written by `herogen weapon-previews <id>` and compared by `--check`.
One sheet per hero, part of each batch's image set:

1. **Close-up turnaround**: the weapon alone at 6 screen px per px, eight views; the stowed carry from the front,
   3/4 back and the side.
2. **In hand at lineup scale**: the drawn idle at 3/4 front and from the side; the key frame of its signature move.
3. **At fight distance**: 16 blocks at 720p, 1:1 and 4x, on grass, stone and sky; 21 blocks with fine cubes hidden.
4. **Beside the made weapons**: the 14 made parts at the same scale (from committed assets, read-only), and the other
   new weapons of its class.
5. **The numbers**: length over H, cue widths, cue L* and dL against grass, stone and the body, the visible share
   at 3/4, with each floor beside it.

### 7.2 The demo for this rule's build

A demo fixture, never a roster hero, never shipped: **`style_halden_lancer`** in `herosrc/style/weaponpass/`. It is
the art pass demo Halden's look unchanged (so it meets the art pass rule), with the demo lance and the polearm style.
`build.hero_path` gains a fourth lookup for that folder and `build.weaponpass_ids()` lists it, as the art pass did for
its demo (`artpass-ae.md` 5.2); `style_ids()` does not change. The demo's id follows the art pass demo's cleared id
(provisionally Halden, `artpass-ae.md` 5.1, until that demo's name search): T0 fixes the id and every path in 7.2,
8.1 and the task briefs.

**The demo lance** (`herosrc/parts/weapons/style_halden_lancer_lance.json`), an original design. Motif: a canal lock
keeper's tools, from Halden's story and his palette:

- **Shaft**: a lock's water gauge: linen `#CFC6A6` (L* 79.8) with olive `#55613A` (39.2) depth marks every 4 px,
  tapering from 1.4 to 1.1 px.
- **Vamplate**: a sluice wheel: three stepped discs in slate (Halden's accent `#3E4A57` at tone -1, base L* 21.4) of
  5.6, 4.4 and 3.2 px, four brass spokes (`#B89A4E`, 64.8) stamped on the face, a brass rim.
- **Grip wrap**: leather (`#4A3424`, 23.8) behind the vamplate, 1.6 px thick and 6 long.
- **Socket collar and butt cap**: brass, 2.2 px across.
- **Head**: a steel leaf cone (`#AEB6BE`, 73.7), 6 px long, 2.8 px at the flared base.
- **Pennon**: a linen swallow-tail with a brass edge, 3.5 x 6 px, drooping 25 degrees in two planes.
- **Whole**: about 60 px (1.15 H) with an 8 px butt, stowed `back_up`; in the couch the tip is about 2.2 blocks
  from the hero's centre, past the side of today's culling box (1.8 blocks), so K12 gives a NOTE until J7 (2.1).
- **Value** (base L* read from `palette.ramp`, not a render): the vamplate (21.4) is 21.5 from grass, 31 from stone
  and about 49 from Ilsabet's white shield as it renders (L* about 70), where the mock's metal vamplate (about 83) was
  only 13 from it. The shaft's two bands are 41 apart; the head is 31 from grass and 21 from stone. The review's probe
  painted the vamplate this way and it read as a dark disc at the hand at 16 blocks, from the front, 3/4 and side, on
  grass and on sky.
- **Count**: about 18 cubes, 8 of them non-fine (the shaft segments, the three vamplate discs, the head's flare).
  Its name and concept search (W6) is the first action of task T7.

**The demo shield** (`herosrc/parts/weapons/style_halden_lancer_shield.json`, owner the demo), for the shield sheet
only (T11): a sluice-gate board, a tall pavise of about 9 x 15 px: linen planks (secondary, L* 79.8) with olive
straps, a brass rim and a slate gauge stripe. Its face sits in the same value band as Ilsabet's white shield (about
70), so the comparison is fair, and the slate vamplate is about 58 from it. Its own search is part of T7.

**The previews** (`docs/heroes-v2/previews/weapons/`, by `herogen weapon-previews --demo`):

- `style_halden_lancer.png`: the weapon sheet of 7.1 for the demo.
- `demo_lance_vs_longsword.png`: the demo lance beside Ilsabet's longsword: both weapons in close-up, in hand at
  lineup scale, at 16 blocks (720p and 1080p) and at 21 blocks. Ilsabet is rendered read-only from her committed
  assets (read with `assets.committed_files`), never rebuilt or written.
- `demo_couched_charge.png` and `.gif`: the demo's couched charge at the tell, the hit and the run, from 3/4 front,
  the right side and head-on, beside Ilsabet's Frost Lance Charge at the same times (read-only), laid out like the
  audit's sheet.
- `demo_shield_charge.png` and `.gif` (T11): the owner's case and row 154's. The demo built in memory, never written,
  with the lance in the right hand (`art.weapon.hand: "right"`), the demo shield as its off-hand and T11's one-hand
  couched charge, at the tell, the hit and the run from 3/4 front and head-on, beside Ilsabet's Frost Lance Charge at
  the same times (read-only).
- Each sheet that shows Ilsabet is captioned: "Ilsabet as made, for comparison only. Not a change to Ilsabet: the
  rule for new heroes."
- `polearm_style.gif`: the polearm library's clips on chibi and adult with the demo lance.

## 8. Build plan

### 8.1 Order

After the art pass round's last step (step 7, the owner's look) and before any new hero is designed. Batch 1 needs
the polearm style (rows 135, 153, 154 in task C1.5), so tasks T0-T12 come before batch 1's first kit; T13 and T14
wait for their first users (batch 4 and batch 2). One task at a time, each from the commit the one before pushed,
except T6, which touches only `tools/roster/` and may run beside T2-T5. No task's pass condition depends on a Java
item of 8.3: the Java round's J7 (culling margin) must land before the first polearm hero ships in batch 1, and J8
(own-clip cap) only before any hero uses more than 24 own clips.

| Task | What | Main files | Starts after | Size |
|---|---|---|---|---|
| T0 | re-verify this plan against the art round as built | none (this file's numbers) | art pass step 7 | S |
| T1 | the rule skeleton and the source checks K1-K7 | `weaponpass.py`, `cli.py`, `build.py`, tests | T0 | M |
| T2 | the new part keys | `parts.py`, `grips.py`, `lint.py`, tests | T1 | S |
| T3 | geometry checks K8-K13; grips reads `hand_poses`; back-test pin | `weaponpass.py`, `grips.py`, tests | T2 | M |
| T4 | render checks K14-K18 | `weaponpass.py`, a render helper, tests | T3 | M |
| T5 | weapon sheets; made-parts sheet filtered; D test 8 rescoped | `partsheet.py`, `weaponsheet.py` | T4 | M |
| T6 | the roster's class map and its check | `roster_data.py`, `check_roster.py`, a roster test | T1 | S-M |
| T7 | the demo lance and shield parts and their search | `weapons/style_halden_lancer_*.json` | T5 | S |
| T7r | look check of the first lance (a reviewer who built no task) | artgen.md | T7 | S |
| T8a | polearm style: hand poses, stance, idle, run, draw, sheathe | `styles/polearm.json` | T7r, lock off | M |
| T8b | polearm style: attacks, couch, guard, dodge, intro, victory, taunt | the same | T8a | M |
| T9 | the demo fixture, its couched charge and the previews | `style/weaponpass/`, `build.py` | T8b | M |
| T11 | the one-hand polearm beside a shield; the shield sheet | a polearm variant, previews, tests | T9 | M |
| R | review gate, then the owner's look | artgen.md, this file | T11 | M |
| T10 | secondary motion: weapon parts honour `secondary` chains | `parts.py`, own-clip bake, tests | R | M |
| T12 | docs reconciliation | `HEROES_V2.md`, `gen_roster_md.py`, kit template | T10 | S |
| T13 | conjured move props (gated: row 110, batch 4) | `parts.py`, `visual.py`; Java J4 | its first user | M |
| T14 | the thrown state (gated: row 172, batch 2; question 2) | markers, `visual.py`; Java J5 | its first user | M |

Every task follows `artpass-ae.md` 6.0 (never gradle, every save importable, sabotage in a throwaway worktree,
reports) and commits with the private-index procedure of 6.1. The tripwire of 6.0 item 6 runs with two changes: its
second command also excludes the rule's own files (`':(exclude)herosrc/parts/weapons/style_halden_lancer_lance.json'`,
`':(exclude)herosrc/parts/weapons/style_halden_lancer_shield.json'` and `':(exclude)herosrc/style/weaponpass'`), and
in task T8a its first command prints exactly the new `_style_polearm` animation and timing files, nothing else. This
line must print nothing in every task:

```sh
git status --short --untracked-files=no -- herosrc/parts/weapons docs/heroes-v2/previews/parts/weapons.png \
  herosrc/anim/poses herosrc/anim/secondary.json herosrc/bases herosrc/rig \
  ':(exclude)herosrc/parts/weapons/style_halden_lancer_lance.json' \
  ':(exclude)herosrc/parts/weapons/style_halden_lancer_shield.json'
```

New files in `herosrc/parts/weapons/` are allowed (hence `--untracked-files=no`); an edit to a made part is not.
`herogen frozen` passes before every commit. Docs each task writes: a "Weapons" section in
`docs/heroes-v2/notes/artgen.md` (T1 creates it; one subsection per task), a row in a new `HEROES_V2.md` 15.11
(T1 creates it), and "Built in task N (date)" at the top of each section of this file it built. `HANDOFF.md`,
`ROADMAP.md`, README and BALANCE belong to the lead; each report says what to copy. No made hero, made part or made
preview changes in any task.

### 8.2 The task briefs

**T0: re-verify (no code).** Read what the art round built: `artpass.py` (the order of the three write-mode rules,
`ART_ROUND_OPEN`), `frozen.py` and the golden's recorded paths, the wording of the art pass D test 8, `build.hero_path`
and `artpass_ids`, `cli.cmd_check`'s order. Re-run the study's scratch scripts (cue widths, the class words, the made
set back-test) on HEAD. Re-read `HeroSize.WIDTH` (0.6, `HeroSize.java:18,75`) and `HeroEntity.CULLING_MARGIN` (1.5,
`HeroEntity.java:155,1020-1021`) and confirm K12's numbers in 2.1. Fix the demo's id from the art pass demo's cleared
id (7.2). Write every changed number into this file with "measured in T0"; report every difference to the lead before
T1 starts.

**T1: skeleton.** `tools/herogen/weaponpass.py` whole (GRANDFATHERED, CLASSES, CLASS_STYLES, WORDS, FLOORS, `parse`,
`problems` with K1-K7, the render and geometry checks as stubs that return "not built yet (task T3/T4)" for an
opted-in hero, so the rule fails closed). `cli.cmd_check` runs it after the art pass rule; `check --weaponpass`;
`build` write mode refuses a `herosrc/heroes` id with weapon errors. The test helper of 4.4 that patches
`parts.load_part` with in-memory parts. Tests: the pin, negative tests 1-6 and 15, and `test_every_source`. Ilsabet's
NOTE text exactly as 4.2.

**T2: part keys.** `parts.py` accepts `class`, `owner`, `motif`, `reads` (with `pivot`), `cleared`, `grip2_slide`
and a `grip2` expression of `k` (evaluated like sizes; a plain number evaluates to itself, so made parts are
unchanged). `grips` uses the part's `grip2_slide` when set. `lint` checks the new keys' types and that `reads` names
existing cubes. Tests: each key, the made parts' built bytes unchanged (`herogen frozen`).

**T3: geometry.** K8-K13 on the built model of every base the hero uses. `grips.style_poses(style)` adds the poses a
style file names in `"hand_poses"`, and `grips.held` and `grips.pose` take the style and expand with
`animlib.style_poses(style)`, cached on (style, name); the seven existing styles have no such key, and a test shows
they give the same pose lists and `held()` channels as at HEAD. K11 runs `grips.animation_problems` on the hero's own
clips, with the second hand on every drawn tick of a `hand: both` weapon except in clips marked `grip: "one"` (T3
reads the meta; T8a and T8b mark the style's clips), and the coplanar check in the key frame of each move. K12 as
4.4: the top an ERROR, the side a NOTE until J7. `MADE_WEAPON_CLASSES` and `MADE_CUES` in `weaponpass.py`, and the
back-test pin of 4.4 for the geometric columns of 1.5, from committed assets. Negative tests 7-11, 16, 17 and 20.
Adds the own-file size NOTE (6.2).

**T4: render.** K14-K18 with the software renderer: frame 0 of the drawn idle at 3/4 front and the key frame (the
first `hit` marker) of each move that names the weapon, the stowed carry from 3/4 back for K18, the backdrop values
of 1.1, the body mask from the same render without the weapon; K14's L* is the median of the cue's visible pixels.
Back-tests the PROPOSED floors (K18's drawn width, the fan's 100 degrees) on the made set and writes their verdicts
and the two "partly fail" cells into 1.5 before they become ERRORs; a floor that fails a weapon the audit saw read is
revised with the lead. Renders one test cue at L* 30-37 (inside W3's floor on stone's side only) on grass at
16 blocks: if it does not read, W3's world-value floor becomes "15 from both" with the lead. Records the time per hero
(4.3). The back-test pin for the value, visibility and drawn-width columns. Negative tests 12-14, 18 and 19.

**T5: sheets.** `partsheet` keeps `weapons.png` to the 14 made parts (a pinned list `MADE_WEAPON_PARTS`), so the
recorded sheet is unchanged. New `herogen weapon-previews [ids] [--demo] [--check]` writes 7.1's sheet into
`docs/heroes-v2/previews/weapons/`. The art pass D test 8 is rescoped to "part ids outside `ARTPASS_CATEGORIES`,
leaving out weapon parts with an `owner`, equal the baseline", agreed with the lead (it is the art round's test).

**T6: roster.** The study's class map goes into `tools/roster/roster_data.py` as `CLASSES = {row: class}` beside
`ROWS` (the 18 judged rows checked by hand; the defaults of 2.8 applied, so 152 is a spear and 135 a trident); a row
keeps its 15 fields (`check_roster.py:135-150`). `roster.json` is generated: `check_roster.py --json` adds `class` to
each row and rewrites it; it is never edited by hand. `check_roster.py` reads each signature and name against the
class with `weaponpass.WORDS` (imported by path, as the save check does); a hard mismatch is an error except the
pinned `PENDING_WORD_MISMATCH = {146}` (cleared when batch 5 decides), so the check still prints OK and the
`gen_roster_md.py` workflow ("run check_roster.py --json first; it must print OK") holds. A new
`tools/roster/test_check_roster.py` (the roster has no test file today): every row has a class, the pin, a sabotaged
signature fails. T6 and every later task that touches `tools/roster/` run it with
`python3 -m unittest discover -s tools/roster`.

**T7: the demo lance and shield.** The name and concept search of W6 first, for both (queries and verdict in
artgen.md: the demo is a fixture). Then the two parts of 7.2, `lint`-clean on all six bases, the lance carried on
`back_up`, each with `class`, `owner`, `motif`, `reads` and `cleared`. Their cue widths and values measured on a test
mannequin and written into 7.2.

**T7r: look check.** A reviewer who built no task (as the art pass's step 1r) looks at the T7 lance on a mannequin in
Halden's palette: close-up, in hand at lineup scale (held in the staff stance, the only built two-hand upright stance
before T8a, as the review's probe did), at 16 blocks on grass, stone and sky, and beside Ilsabet's longsword
(read-only), from T5's tool or an ad-hoc sheet. Findings are fixed before T8a, so the polearm style is not built round
a lance that does not read. The sheet goes to the lead, who sends it to the owner as question 1's early look.

**T8a and T8b: the polearm style.** The hand poses of 5.2 solved per base (as G6c), then the clips of 5.3, checked
with the demo lance by `grips` on all six bases (K11 for a style). `herosrc/anim/styles/polearm.json` and the written
`_style_polearm` animation and timing files land in one commit, after the lead has lifted the art-round lock
(`artpass.ART_ROUND_OPEN = False`) or set `HEROGEN_WRITE_SRC=1` for this write. The library ships in `src/` before
any polearm hero uses it; `frozen.verify` allows the new file. A style preview of the clips goes to
`previews/weapons/polearm_style.gif` (not the frozen style previews).

**T9: the demo.** `herosrc/style/weaponpass/style_halden_lancer.hero.json` (Halden's look and art pass block, the demo
lance, style polearm, its own `draw`, `sheathe`, two flourishes and `move.couched_charge`); `build.hero_path`'s fourth
lookup and `weaponpass_ids()`; a test that the id is not in `hero_ids()` and that `build style_halden_lancer` is
refused. The previews of 7.2 that need no shield, Ilsabet read-only. `check --weaponpass` passes with no errors
(K12's side NOTE for the couched charge is expected until J7). Its own golden, `tests/golden/weaponpass_demo.json`,
never the made baseline.

**T11: a one-hand polearm beside a shield.** Today `apply_weapon` allows an off-hand only with a right-hand main
weapon (`parts.py:997-999`), and polearm is two-handed; a hero may set `art.weapon.hand` over the part's own. A
polearm variant (`herosrc/anim/variants/`) with one-hand couch, thrust and guard poses (right hand only, checked by
`grips` as T3's hand poses are) and a one-hand couched charge, used with `hand: "right"` and a shield off-hand: rows
154 (lance and pavise) and 34 (spear and turtle shell). Checked on a test hero and on the demo built in memory with
its shield, never written (`weaponpass.problems` gives no errors); writes `demo_shield_charge.png` and `.gif` (7.2),
so the reviewer and the owner see the shield case. Open item, decided and recorded here: a lance and a shield both
want the back when stowed (`back_up` and `back_flat`); T11 chooses how they share it (for example the shield over the
lance's lower shaft), checked by the ties and ground rules.

**R: review gate.** A reviewer who built no task looks at every sheet and GIF against V1-V6, runs every check and the
negative tests, and lists findings; the fixes go in before the owner's look. The owner sees the demo sheet, the
lance beside the longsword, the two-handed charge and the charge beside a shield (question 1).

**T10: secondary motion.** Weapon parts honour the existing part key `secondary` (a pennon or tassel as a short bone
chain, at most 6 bones per weapon); today `_place_weapon` ignores it (only `art.parts` entries reach
`parts.py:543-547`). The chain goes into `visual.json`'s `secondary` list like a worn part's, under the hand copy
and the sheathed copy, so the Java sway from the body's turn (`HeroModel.java:298-303`) moves it in every clip,
shared clips included. The hero's own clips may also key its bones (the couched charge's streaming pennon), baked
with the hero's skeleton and the part's chain passed in, never through `herosrc/anim/secondary.json` (frozen, 4.5);
the sway adds its lag to the animated rotation (`HeroModel.swayChain`), so the two add up, and the sum is checked by
`grips` and the ties. First step: confirm a chain on weapon bones works with the drawn flag that shows and hides them,
and that the made heroes' bytes are unchanged. A pennon that streams in the shared clips needs the Java round's J9
(optional). The demo lance's pennon moves; its previews are regenerated.

**T12: docs.** `HEROES_V2.md` 12.5 (the weapon row lists 8 sheaths plus worn and none, and the new keys), 13.3 (a
part per hero; the 70-part library superseded), 13.6 (the polearm poses), 14.4 gate 2 (the weapon sheet and V1-V6),
and the G8 row: polearm leaves G8 (built in T8a and T8b), the other eight libraries stay in G8, and its parts goal
points at W2's one part per hero. `ROSTER_PLAN.md` is generated whole by `tools/roster/gen_roster_md.py`, so T12
edits that script's text of sections 7 and 8 (`gen_roster_md.py:345-379`) and regenerates, never the file by hand:
section 7 (a weapon step between step 1 and the art block) and section 8, item 2 (the weapon search) and item 4 (the
weapon's record in the same clearance file). The kit sheet template's "Weapon:" line names the class.

**T13: conjured move props (gated).** A part shown only during one move: bones listed in `visual.json` as
`move_props`, hidden except while that move plays. Needs the Java round (J4). Until it lands, K6 refuses any
`conjured` entry. First user: row 110's planted banner (batch 4).

**T14: the thrown state (gated).** A `weapon:thrown` marker, its bone list in `visual.json`, and the return; needs the
Java round (J5). First user: row 172's trident throw (batch 2). Question 2.

### 8.3 What the Java round owes (read, not run)

- **J1**: the demo in a dev-only resource pack and the 1/16/64 measurement of 6.3 (with the art pass's `--out DIR`).
- **J2**: `HeroItemLayer` (lines 39-56) hides the held vanilla item only for a sword, bow or crossbow, a kit item, or
  while drawn. A non-kit trident, axe or mace held while sheathed draws beside the model's own weapon. Hide them too.
- **J3**: `HeroEffects.attackPower` gives TRIDENT `8 + max(0, attr - 1)`, and `attr` already holds a held trident's
  own modifier: the first polearm kit checks for a double count.
- **J4**: move-prop bones for T13. **J5**: the thrown state for T14.
- **J6**: a screenshot of the demo's couched charge at the edge of the screen, to show whether the lance tip is cut
  where it passes the side of today's culling box (K12's NOTE), before and after J7.
- **J7** (needed before the first polearm hero ships, batch 1): a culling margin per hero. The build writes a margin
  key into `visual.json` only for an opted-in hero whose weapon passes the side of today's box (K12's measured reach,
  capped at 2.5 blocks, PROPOSED), so made heroes' `visual.json` stays byte-identical; `HeroEntity` inflates the
  culling box by it on the client (`getBoundingBoxForCulling`, `HeroEntity.java:1020-1021`). With a test in
  `HeroAssetsTest` for the key. Once built, K12's side check becomes an ERROR against that margin.
- **J8** (needed only before a hero uses more than 24 own clips): the own-clip cap per hero. `HeroAssetCheck`
  (`BUDGET_OWN_ANIMATIONS`, `checkOwnBudget`) reads a cap from a `visual.json` field the build writes only when
  `art.weaponpass` is set and the lead has raised the cap (6.4); `HeroAssetsTest` gets a positive test (a hero with
  the field and 30 clips passes) and a negative one (30 clips without it fail).
- **J9** (optional): a follow-through for weapon chains driven by the weapon bone's motion
  (`HeroModel.setCustomAnimations`), so a pennon streams in the style's shared clips too (T10). No task needs it.

## 9. Appendix: Ilsabet, if the owner says yes to the lead's offer

The lead has offered the owner a fix in case "the hero with a lance" meant one (HANDOFF item 21). This is what it
would be. Not built and not planned unless the owner says yes. Ilsabet is in the made set and stays byte for byte as
made. Any of these needs the owner's word, a change to her source and her kit sheet, and the lead re-recording her
golden entries and source hash.

- **A. A conjured ice lance.** During Frost Lance Charge only, frost runs along her blade into a lance of about
  1.1 H, with a frost vamplate over her guard in a value apart from her white shield: a deep blue core, her accent
  `#3D6FA8` at tone -2 (base L* about 27; at tone 0 it is 45.9, inside the band W3 fails on grass and stone). The
  longsword, the shield, the gear, reach and every other clip stay. Cost: T13 (with the Java round's J4), one new
  part, her move clip, one kit sheet line.
- **B. Rename the move** (for example "Rime Shield Charge"). Only the display name changes: her kit sheet, her slice
  definition (`src/test/resources/heroes/slice/ilsabet_frostmere.json`) and her hero source's text. The id
  `frost_lance_charge` and the clip stay, but her source hash changes, so the lead re-records her golden entry. The
  smallest change.
- **C. A real lance.** A one-hand lance with the kite shield (T11's variant); her draw, idle and moves re-done. The
  gear stays `iron_sword`, so damage and reach do not change. The largest change: a new silhouette in every clip
  (the study's budget probe with a test lance: 224 cubes, 117 LOD, 60 bones, 256x128).

If the owner says yes without choosing, A keeps her design and makes the name true in the one move that names it.

## 10. Questions for the owner

Each has the default the build uses if the owner just says ok. Not asked here: whether Ilsabet changes. The lead's
offer stands (HANDOFF item 21; section 9).

**Answered (owner, 2026-12-03): "Default for the 2 questions".** Both defaults below are now decisions: each new
weapon is shown with its batch's previews (plus the early look at the first lance while this rule is built), and a
thrown weapon flies and comes back like a Loyalty trident.

1. **When do you want to see each new weapon?** Before its hero is built (one more stop per hero), or with each
   batch's previews? *Default: with each batch's previews (every batch's images include a sheet for each new
   weapon). While this rule is built you also get an early look at the first lance as soon as it is drawn, before
   its animations; once it is built, the demo lance's sheet, the lance beside Ilsabet's sword, and pictures and GIFs
   of a lance charge, with and without a shield.*
2. **Thrown weapons** (a thrown trident, ice javelins): should the hero's own weapon fly and come back to the hand,
   as a vanilla trident with Loyalty does, or should a copy fly while the weapon stays in hand? *Default: the weapon
   flies and comes back, like a Loyalty trident (player-like). It is built with the first hero who throws one
   (Thalassor Wake's trident, batch 2).*

## 11. Critique

Three critics read the first draft: art direction (A), pipeline (P) and the owner's view (O). Each finding was
checked against the files before it was applied: the code it names (`grips.py`, `parts.py`, `anim/secondary.py`,
`HeroAssetCheck`, `CULLING_MARGIN`, the roster tools), the numbers it gives (re-measured on the extracted copy of
HEAD) and the doc's own lines. Every finding held, so none is rejected; three are accepted in part, for the reasons
under the table.

| # | Finding | Verdict | What changed |
| --- | --- | --- | --- |
| A1 | Flat heads have no plane; K9 passes one edge-on | accepted | 2.1 head plane; 2.4, 2.5, 2.7; W3; K18; test 18 |
| A2 | Dark-iron vamplate: colours are palette slots | accepted | 7.2 vamplate slate at tone -1 (L* 21.4); W4 rule |
| A3 | Fan spread ratio does not grow as it opens | accepted | 2.7 opening angle (100 degrees); K17; tests 14, 19 |
| A4 | The owner's demo has no shield | accepted in part | T11 before R; demo shield; shield charge sheet, GIF |
| A5 | The taper is below the cue floor | accepted | 2.2: the taper is a detail, not a read cue |
| A6 | Watch list misses row 153 and 152's look | accepted | W6: row 153, the 152 note, search terms; 2.8 |
| A7 | W3 floor vs K14 NOTE on two value bands | accepted | W3 "recommended, not a floor"; K14 NOTE; "or" to T4 |
| A8 | 5.1's count adds up to 16 | accepted | 5.1: 18 rows (15 polearm, three staves); row 34 via T11 |
| A9 | Appendix A's blue core is in the fail band | accepted | 9 A: accent at tone -2 (L* about 27) |
| A10 | First lance seen only at R | accepted | T7r look check; T8a waits for it; Q1 early look |
| P1 | K12 fails the demo on the box's side | accepted | top ERROR, side NOTE until J7 (2.1, W5, K12, 8.3); test 20 |
| P2 | Java does cap own clips at 24 | accepted | 6.2, 6.4; J8; the cap stays 24 until J8 |
| P3 | T10 edits `secondary.json` (all made ids) | accepted | 4.5 freezes it; T10 uses parts' `secondary`; 5.4, 5.6 |
| P4 | `roster.json` is generated; row 146 fails | accepted | T6 map in `roster_data.py`, 146 pending, a test; T12 |
| P5 | Second hand checked only in `GRIP2_CLIPS` | accepted | W5, K11, 5.3 rescoped with `grip: "one"`; test 16 |
| P6 | `held` and `pose` ignore style poses | accepted | T3 keys them on (style, name); 4.5; test 17 |
| P7 | Pass threshold on uncontrolled timings | accepted | 6.3: same-session ratio at most 1.25 vs Ilsabet |
| P8 | The back-test pin cannot be built | accepted in part | `MADE_` maps; K14, K15 defined; committed assets |
| P9 | No way to supply a test prop in memory | accepted | 4.4: tests patch `parts.load_part` |
| P10 | Budget column hides heroes near caps | accepted | 6.2: cubes 173-298, LOD 82-127; weapons 6-37 |
| P11 | T12 leaves HEROES_V2 G8 stale | accepted | T12 updates the G8 row |
| O1 | Lead's readings shown as the owner's words | accepted | section 0 split in three; 9 and 10 intros |
| O2 | Q3 framed wrongly (shorter than a real lance) | accepted | Q3 dropped; 2.1 "Sized for the game" |
| O3 | A trident comes back only with Loyalty | accepted | Q2 reworded |
| O4 | Q1 says "now" and uses the doc's words | accepted | Q1 in plain words, with when the owner sees what |
| O5 | 6.1 skips the skins half of "ambitious" | accepted | 6.1 points to `artpass-ae.md` section 4 |
| O6 | "Before any new hero" vs T13 and T14 | accepted | section 0 names T13, T14 and their batches |
| O7 | 7.2 argues against slate, which W3 accepts | accepted in part | "or" kept; sentence gone (A2); doubt to T4 |
| O8 | 5.1's count; row 34 is sword_shield | accepted | as A8 |
| O9 | Records belong in `herosrc/clearance/` | accepted | W6, 4.1 `cleared`, K7, 4.6 |
| O10 | Appendix B names the wrong files | accepted | 9 B: kit sheet, slice fixture, source, golden |
| O11 | Lance terms used before defined | accepted | section 0 terms: vamplate, pennon, couch, culling box |
| O12 | One Ilsabet sheet carries the caption | accepted | 7.2: every sheet showing her carries it |
| O13 | The demo's id is provisional | accepted | 7.2 and T0: T0 fixes the id and every path |
| O14 | `sword_plain` wording; T12 skips G8 | accepted | W2 "the 14 made parts"; T12 (as P11) |

The final re-read also matched two rules to their checks: W3's scabbard line is labelled a NOTE (K16), as K16 always
was, and W4's slot count is a NOTE of K10, the rest of W4 being the review's (V3).

Why three are in part:

- **A4.** The critic offered T11 before T9, or T11's test hero at R. The plan takes a third order, T9, then T11, then
  R, so T11 can build the demo itself in memory with the shield (nothing written) and the reviewer and the owner see
  the demo's charge with and without a shield, beside Ilsabet's.
- **P8.** The maps, the statistic, the key frame and the committed-asset source are as the critic asked. The two
  "partly fail" cells of 1.5 (katana, talisman fan) are not re-derived here: that needs renders under the new
  statistic, and this round keeps renders few. T4 renders them and writes plain verdicts into 1.5.
- **O7.** The world-value floor keeps its "or", as the critic chose, because the back-test is built on it. The slate
  sentence it asked to reword is gone: the vamplate is now slate at tone -1 (A2), 21.5 from grass and 31 from stone,
  so it passes on both sides. The doubt about the "or" is not closed here: the art critic (A7) asked for a render-based
  answer, and T4 renders a cue at L* 30-37 on grass before the floor is final.
