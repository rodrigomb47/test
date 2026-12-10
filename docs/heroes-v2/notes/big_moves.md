# Big hero moves: ambitious effects, skill radius and kits

## In short (for the owner)

- **Both of your examples become possible.** A hero can call a storm of many thunderbolts at once over a whole base
  (example E1: 32 bolts a volley, 4 volleys), and a hero can hit the entire area of a base with one move (example
  E2). Both are written out as hero data in section 11, and a test checks that they load exactly as written.
- **Two new sizes on top of today's.** Today a hero's areas reach about 8 blocks (personal) or 16 (squad). New:
  **yard**, up to 24 blocks round the hero, and **base**, one whole base: everything inside and on a settlement's
  walls (49 x 49 blocks), or a lair's ground (a circle of 28). Picture: section 2.6.
- **What keeps it fair.** A base move takes at least 8 seconds from its first warning to its first damage, enough to
  walk from anywhere in the yard to a roof. The warning comes from the base itself, not only from the hero: a dark
  wheel of cloud over the base, an outline on the ground, a loud cue heard across the base and one line of text to
  every player inside. Roofs shelter. The hero must stand in or at the edge of the base, on the ground, and can be
  stopped: kill it, stun it, push it out, or have enough archers and swordsmen hurt it by half its health during the
  move. Bolts already marked still land, so stopping it late saves only what has not been called yet.
- **Same for everyone.** A player in the open takes exactly what an NPC in the open takes. A hero never hurts its own
  side. Animals and villagers are never touched.
- **The thunder is the mod's own.** It looks like vanilla lightning but sets no fires, breaks nothing, turns no pig
  or villager into anything, and lightning rods do nothing to it. Fire and blocks stay as you decided for breaching.
- **Rare, not routine.** A base move belongs to an epic or legendary hero's ultimate, lands at most once a day for
  each hero, and each base can be struck at most once a day. The war council and the scouts learn to price such a
  hero; nothing caps it back down.
- **The heroes already made keep their kits.** This is for heroes designed from now on.
- **Until heroes can choose these moves themselves, only an operator command fires them.** First a defending hero
  will use one at home, then raiding heroes once heroes join raids.
- **Five questions for you** (section 14), each with the answer the build uses if you just say ok.

## 0. Status and the owner's request

Designer round, 2026-12-10, first draft. **Status: design, docs only. Nothing in this file is built.** An earlier
draft of 2026-12-03 was lost before it was committed; its four critics' findings are designed out from the start
(0.6). It is built with the weapon rule's round (`weapons.md` 8): its Java tasks after the Java round, its `herogen`
task after the art pass A-E round, all before any new hero is designed (batch 1's first kit). Section 12 gives the
order. Baseline: commit `0f03c90`, read and not built; the lair energy round, finished at `26ebd72`, is part of it.

Paths: **S** is `src/main/java/com/factionclash`; **MC** is the vanilla 1.21.1 source (`net/minecraft/...`), read
from an extracted copy; **H2** is `docs/heroes-v2/HEROES_V2.md`; **MW** is `docs/heroes-v2/MOBILITY_AND_WORK.md`.
A reference "(study, not re-read)" is a study report's reading that this round did not open again; every other code
and source line was opened for this draft.

### 0.1 The owner's words and what they settle

The owner's words (2026-12-03, verbatim, typos kept):

> "Also together with heroes design, is also ok to be ambitious with the effects and skill ratius and kits / Like if
> something summons a lot of thunders or a skill hits the entire area of a base"

What the words settle:

- **A standing permission**: the effects, the area a skill reaches and the kits of heroes may be ambitious.
- **Two examples** of what that means: something that calls a lot of thunderbolts, and a skill that hits the entire
  area of a base.

The lead's reading, which this design follows as decided (`docs/HANDOFF.md` section 2, item 22; these are the lead's
words, not the owner's):

- The permission sits next to item 21's (weapons, skins and animations) and covers heroes designed from now on.
- The standing rules hold at every size: equal treatment, the own-side check, the hero physically present, a
  readable warning, terrain only through `docs/design/breaching.md`, and the hard defence as the owner left it
  (item 14: "as more tools and hero presence are introduced things will change"), so a hero this strong is priced by
  the war council, not capped back down.
- Bigger costs go through the 1/16/64 render measurement and the scaling leg (HANDOFF section 6).
- "Kits" means bolder moves within the hero format (more or bigger moves, phases, summons), not a new kit system.
- The made heroes keep their kits, as they keep their art and weapons.

Two more readings of the round's brief, which this design also takes as decided: a new **scale tier**, with its own
wind-up, warning, cost and budget, is preferred to lifting today's ranges for every move; and fire and terrain are
not reopened (they go through `breaching.md`, 0.4).

### 0.2 The acceptance test

This design succeeds only if both of the owner's examples can be authored as heroes under the format, reader and
balance rules proposed here:

- **(a)** a move that calls many thunderbolts at once (section 11, E1);
- **(b)** one move that covers the entire area of a base (section 11, E2).

"Authored" means: the hero file loads with exactly the authored numbers. The reader reports no `CLAMPED` and no
`LIGHTNING_ULTIMATE` (S/logic/hero/HeroReader.java:613-619, :1704-1708), and the balance reports no `SLOT_CAP`,
`FRAMES_RAISED`, `CLASS_RAISED`, `COOLDOWN_FLOOR`, `EXPLOSIVE_RULE` or `SUMMON_COUNT` (S/logic/hero/HeroBalance.java:
682-710, :737-776, :862-876, :909-935, :409-418). The test asserts the loaded amount per bolt (12 for E1) and per hit
(20 for E2), the bolts per volley (32) and the number of volleys (4). In a GameTest each move then lands on more than
16 receivers (today's cap, S/hero/HeroForms.java:38), players and NPCs alike. Section 13.3 writes the test out.

### 0.3 The made heroes

The made heroes keep their kits, art and weapons: the 18 ids of `tools/herogen/madeset.py` (`MADE_IDS`: the eight
slice heroes, the Wither, the Ender Dragon, the style fixtures, `_fallback` and `test_rig`). No task of section 12
edits a made hero's file, and every rule here is opt-in through the new `tier` key (2.1), which no made hero has.
Their tests (`HeroBalanceV2Test` among them) pass unchanged. One made hero, Kagenori Tsurumine, uses today's
`look.lightning` (`herosrc/heroes/kagenori_tsurumine.hero.json:343-345`); it keeps exactly today's behaviour (4.6).

### 0.4 The standing rules that still hold

| Rule | Source | Here |
|---|---|---|
| Equal treatment: no rule reads whether an entity is a player | H2 6.14 (:1322-1323), 6.15 | B1 |
| Heroes may be unfair, but physical: no teleport but stuck recovery | MW 5.1 rule 1 (:687); MW:1719 | B3 |
| The own-side check, per receiver; bystanders are never hit | S/hero/HeroEffects.java:100-101 | B2 |
| A readable warning: each telegraph meets its class minimum | H2 6.14 rule 1 (:1325), 6.4 (:1008) | B4, B5 |
| No new hazards: no lava, fire or water placed | H2 6.17 (:1451-1452) | B10 |
| Blocks break only by an explosive move, within 6.18's limits | H2 6.18 (:1498-1526); `breaching.md` 9 | B10 |
| No limit on how many heroes press one target | H2 6.14 rule 4 (:1334) | B8 |
| A faction knows only what its people saw | `knowledge.md` (:8-19); `recon.md` | B9 |
| The kill feed shows hero deaths only | HANDOFF item 13 | B11 |
| The hard defence stays; heroes are priced, not capped | HANDOFF items 14 and 22 | B12, 10 |

Fire and blocks are settled and not asked again: a big move breaks no block and starts no fire unless it is an
explosive move within H2 6.18's limits, which stay exactly as they are (at most 6 blasts a use, powers adding up to
at most 8; S/logic/hero/HeroCatalogue.java:1246-1247).

### 0.5 Terms

- **Tier**: the size class of a move: personal, squad, yard or base (section 2). Distances are measured to the
  nearest point of a body's box, as `HeroForms.distance` does; a body counts as inside an area when any part of its
  box is in it.
- **Area**: the ground a yard or base move covers, fixed when its wind-up starts. **Rim**: the band round the area
  where its caster may also stand (B3).
- **Covered**: a body whose column (the column of its block position) holds a motion-blocking block or a fluid above
  the top of its box: the vanilla `MOTION_BLOCKING` heightmap there is higher than its head. Under a roof, a gate's
  lintel or a tree's leaves, or wholly under water. A slab, farmland or a path under its feet, or water to its
  waist, does not cover it. **Exposed**: not covered.
- **Volley**: the bolts of a `storm` that land together. **Aimed bolt**: one that follows an exposed enemy's mark and
  strikes it where it stands when it lands. **Pattern bolt**: one that lands on a fixed mark laid on a pattern that
  covers the area.
- **Time to first damage**: from the start of the wind-up (the first warning) to the moment the first hit can land.
- **Dodge**: what a receiver does to take nothing: get covered, hop, step off a fixed mark or leave the area (B5).

### 0.6 The lost draft's pitfalls, and where this draft answers them

| # | Pitfall (the lost draft's critics) | Answer |
|---|---|---|
| P1 | Rain priced as count/3 impacts cut 48 bolts to a sliver, with only an ADJUSTED report | B7, 8.3, 13.3 |
| P2 | Volleys had no schedule (`MovePlan` spreads rain impacts one a tick) | 4.3, 8.5 |
| P3 | "No option turns the warning off" was false | B4 |
| P4 | Impacts landing after the hero's death broke "the hero is present" | B3 |
| P5 | The caster's place disagreed between the rules and the counterplay | B3 |
| P6 | The only shelter from an inward wave was a hop | B5, 5.4 |
| P7 | No measure of how often base strikes happen | B8, 9.4 |
| P8 | Who fires a strike before the AI can | B13 |
| P9 | Two base strikes could land in one raid | B8 |
| P10 | Hops, walking off marks, four archers and rods each voided the move | B6, B7, 4.4 |
| P11 | "Rods attract hero bolts" voided the storm for players who build rods | 4.5 |

In one line each: a storm is priced as one bolt per receiver per volley, and the test asserts 12 a bolt (P1); a
volley is one plan hit whose bolts land together (P2); section 3 lists what each option removes and what is left
with all of them off (P3); death clears every mark and bolt, as today's code does (P4); the caster stands on the
ground inside the area or its rim, checked every tick (P5); every big move names its dodge and the reader checks the
time it needs (P6); a launch log line feeds strikes per day in `tools/sim.py` (P7); the operator command fires
strikes until the selector task (P8); one landed base strike per base per in-game day (P9); aimed bolts follow their
mark, the base channel breaks at 50% and marks already shown land (P10); vanilla rods divert only natural storms
and hero bolts are not vanilla bolts (P11).

The minor findings are answered where they arise: knockback from the move's own origin (8.6), zones and novas at
scale (6.2, 8.5), the per-use summon counts (6.3), `look` keys (4.6), a presence interrupt (B3), the playback clamp
(2.4), `testHalf` in GameTests (13.2), decal heights (7.2), a client config (7.6), performance instruments (9.3), task
order (12), the owner's decisions not reopened (0.4) and the lead's reading attributed to the lead (0.1).

## 1. Today's limits

Every limit on a move's size, count, effects and kit, what it is for, and what this design does with it. **For**:
P performance, F fairness, R readability, D the hard defence, T terrain. **Here**: "kept" (for today's tiers and the
made heroes), "tier" (a yard or base move has its own value, section 2), or a section. Paths are under S, shortened:
`Catalogue` is `logic/hero/HeroCatalogue.java`, `Balance` `logic/hero/HeroBalance.java`, `Combat`
`hero/HeroCombat.java`.

### 1.1 Size and count

| Limit | Today | Where | For | Here |
|---|---|---|---|---|
| Receivers of one query | 16 nearest, cut before the shape | `HeroForms.java:38`, :103-108 | P | tier 64 (2.3) |
| "Queries capped at radius 12" | prose only; no clamp in code | H2:1954; HeroForms.java:37 | P | doc fix (BM11) |
| Wave | radius 6-16, speed 6-12, waves 1-3 | Catalogue:1210-1211 | R, P | kept; yard 17-24 |
| Rain | range 24, count 3-12, radius 3-8, delay 0.75-1 | Catalogue:1212-1214 | R, P | kept; `storm` (4) |
| Nova, zone, allies | radius 2-8, 2-6, 4-12 | Catalogue:794-800 | R | kept; tier `zone` (6.2) |
| Effect and passive radius | 2-12 | Catalogue:170-171, :223 | R | kept |
| Rain schedule | at most one impact a tick | `MovePlan.java:164-167` | - | kept; volleys (4.3) |
| Rain placement | round the target; ground +2..-4 | Combat:1885-1907 | - | kept; heightmap (4.2) |
| Zones a hero | 2; a new one ends the oldest | Combat:108 | P | kept (6.2) |
| Summons | per use 3/2/1; alive 3 a hero, 12 a faction | Catalogue:204, :612-614 | P, F | 6 (6.3) |
| Explosive | power 2 or 4; 6 blasts; total 8 | Catalogue:1246-1247 | T, D | kept (B10) |
| No new hazards | no lava, fire or water | H2:1451-1452 | T | kept (B10) |
| Chunk reads | no loaded check in `ground()` | Combat:1897-1907 | P | tier: loaded only (B14) |

### 1.2 Time, cost and damage

| Limit | Today | Where | For | Here |
|---|---|---|---|---|
| Class minimums (s) | light 0.4/0.3, heavy 0.8, area 1.0/0.8, ult 1.5 | `HeroDef.java:879` | R | kept; tier on top |
| Frames (s) | wind-up 0-4, active 0-6, recovery 0-4 | Catalogue:1604-1605, :1589 | R | tier 10/12/6 |
| Plan length | 600 ticks; playback 0.5-2 | MovePlan:45; MoveTiming:94-104 | P | kept (2.4) |
| Slot caps, level 1 | skill 16, ultimate 30; zone x1.5 | Catalogue:1012-1018 | F | tier x1.5, x2 (2.5) |
| Rain pricing | count/3 impacts on one receiver | Balance:844-849, :966 | F | kept; B7 |
| One hit | `heroes.maxHit` 40 | `FCConfig.java:290` | F | kept |
| Runtime ledger | cap x power x scale x 1.5 x form | `UseLedger.java:46-70` | F | tier factor (8.3) |
| Hit on a hero | 12% of max health; the rest to poise | `BossRules.java:91`, :104-110 | F | kept |
| Skill cooldown | 2-120 s; floor (2 + w/2) x charges | Catalogue:1589; Balance:228 | F | yard skill 30+ |
| Ultimate | 100 energy at the start; gap 20-60 s | `HeroRules.java:211`; Balance:239 | F | tier gap; day charge |
| Channel | 5-30% of max health | Catalogue:1608; MoveTiming:162 | F | base 30-60% (B6) |
| Ultimate wind-up | never staggered | H2:1119-1120; Combat:614-615 | R | kept |

### 1.3 Warning, look and AI

| Limit | Today | Where | For | Here |
|---|---|---|---|---|
| Decals | 12 pieces a hero; to players within 32 of it | `Decals.java:31`; Telegraphs:40 | P, R | tier (7.2) |
| "48 decals a level" | prose only; its test name does not exist either | H2:1955 | - | doc fix |
| Decal height | one per shape, from its centre | Telegraphs:181-200 | - | tier per piece |
| Boss bars | 3, within 32 of the hero | `BossRules.java:967-969` | R | kept |
| Warning cues | area 24 blocks, ultimate 48 | `hero_sfx.json` (study) | R | tier 64, 96 (7.4) |
| Particles | unforced, seen within 32 | MC `ServerLevel.java:1277-1289` | P | tier payload (7.1) |
| `look.lightning` | ultimates; one vanilla bolt at the target | Combat:1779-1787 | - | kept (4.6) |
| Knockback | away from the hero | `HeroEffects.java:401-422` | - | tier origin (8.6) |
| Selector | target in sight and reach; 16 within 16 | `MoveSelector.java:572-577` | F | operator (B13) |
| Raids | heroes not drafted | `HeroRaid.java:44-46` | D | kept |
| War power | health and level; heroes at most 1.5x soldiers | `HeroRules.java:519`, :535 | D | plan term (10) |
| Kit size | 12 moves, 3 states, 3 phases, strings of 4 | Catalogue:1072-1075 | R | kept (6.1) |

`HeroForms` and `Telegraphs` (`HeroTelegraphs.java`) are in `hero/`; `MoveSelector`, `MoveTiming`, `MovePlan`,
`Decals`, `UseLedger`, `BossRules`, `HeroRules` and `HeroDef` are in `logic/hero/`. The real decal test is
`telegraphDecalsGrowAndClean` (`gametest/HeroBossGameTests.java:664`). The cue ranges come from a study report and
were not re-read. The rows marked "doc fix" are reported to the lead; this round edits only this file.

## 2. Scale tiers

### 2.1 The four tiers

| Tier | Reach | Forms | Who may author it | Since |
|---|---|---|---|---|
| personal | up to 8 round the hero or its target | every form of today | any move | today |
| squad | radius up to 16, range up to 24 | every form of today | any move | today |
| yard | a circle of 17-24 round the hero | wave, zone, storm, expanse | any ultimate; an epic's skill | new |
| base | one whole base (2.2) | zone, storm, expanse | an epic or legendary's ultimate | new |

- **Authored, never inferred.** A move is yard or base only when its file says `"tier": "yard"` or `"tier":
  "base"`. Without the key, every range of section 1 holds as today, so no made hero changes. An artifact's kit mod
  never raises a tier (`ARTIFACTS.md`:1592-1593: a mod never changes a move's class, wind-up or telegraph).
- **The new forms.** `storm` (volleys of bolts over an area, section 4) and `expanse` (one hit over the whole area,
  section 5) exist only at the yard and base tiers. `wave` and `zone` get tier ranges.
- **"Ultimate"** means the `ultimate` or the `awakened` ultimate. A hero has at most one base move. "An epic's skill"
  means one skill of an epic or legendary hero.
- **No base-tier wave.** A ground wave across a whole base can only be dodged by a hop timed to a front crossing 35
  blocks in 3-6 s, and no NPC has a jump reaction yet (8.9). It can be added once that reaction is built and measured.
- **Roster budget** (PROPOSED): at most two base-tier heroes in each batch of `ROSTER_PLAN.md`, so they stay rare;
  measured by the roster check of task BM10.

### 2.2 What "the whole base" covers

The base area is fixed when the wind-up starts, from where the caster stands:

1. **A settlement** whose rim holds the caster (Chebyshev distance from the centre at most half + 4, with half from
   `BaseZones.half`, which honours a GameTest's `testHalf`: S/campaign/BaseZones.java:19-21): the area is the walls
   box, Chebyshev at most half, the walls themselves included. For a real settlement, half is 24
   (S/structure/BaseLayout.java:29): 49 x 49 blocks, 2401 blocks², its outer corners 34.65 from the centre.
2. **A lair** whose rim holds the caster (within 32 of its centre): the lair's ground, a circle of 28
   (`LairRules.GROUND`, S/logic/campaign/LairRules.java:289). Not `BaseZones.half`, which is 7 at a lair (the hall,
   S/structure/LairLayout.java:12).
3. **Neither** (a fight in the open, a player's build, a village): a circle round the caster with the move's
   `radius`, 25-35.

Why a square for a settlement, not a circle of 35: the square is exactly the base, walls and corners included, with
nothing spilled outside; a circle that reaches the corners covers 3771 blocks² against 2401 and reaches z ±35, past
the forced box's z ±25 (BaseLayout.java:56-57), where reading blocks would load chunks (B14). The work belt round a
settlement (fields, groves and mines, x -58 to +78, S/campaign/BaseBuilder.java:110-114, study) is not part of the
base area: question 1 (section 14).

### 2.3 Receivers at scale

- **Who**: every enemy (`HeroForms.enemy`, unchanged) inside the area, tested against the shape and the move's cover
  rule first, cut afterwards. Today's query cuts to the 16 nearest before the shape test (HeroForms.java:103-108).
- **Ceiling** (PROPOSED): 64 a storm volley (its bolts are at most 64 anyway) and 128 an expanse hit or a zone pulse.
  Over it, those nearest the area's centre come first; a storm's next volley starts with the ones left out. Measured
  by the performance smoke (13.2) with 100 dummies. A settlement holds at most 30 people by its beds (study), plus
  raiders, so the ceiling is a guard, not a cap anyone meets in a campaign.
- **A flat ledger, no crowd rule.** Each receiver's total is held by the use's ledger (S/logic/hero/UseLedger.java:
  46-70), the same for everyone. A crowd-dependent soft cap (each of n receivers takes amount x sqrt(16 / n)) was
  considered and not taken: it makes what one receiver takes depend on how many others stand in the open, which no
  one can read.

### 2.4 Wind-up, tell and timing

| Tier | Least wind-up | Least recovery | Least time to first damage (`cover: sky`) | Channel | Stance |
|---|---|---|---|---|---|
| yard | 3.0 s | 1.5 s | 8.0 s | optional, 5-30% | on the ground |
| base | 6.0 s | 3.0 s | 8.0 s | required, 30-60% (50) | on the ground |

- **On top of the class.** The least wind-up is the larger of the class's and the tier's; a shorter one is raised
  with `FRAMES_RAISED` naming the tier, as today (HeroBalance.java:761-776). All numbers PROPOSED.
- **Frames for tier moves**: wind-up 0-10 s, active 0-12 s, recovery 0-6 s (today 0-4, 0-6, 0-4, HeroCatalogue.java:
  1604-1605).
- **The 30 s plan.** A tier move's wind-up, active part and recovery add up to at most 15 s, so it still fits
  `MovePlan.MAX_TICKS` 600 (MovePlan.java:45) at the slowest playback, 0.5 (`MoveTiming.playback`,
  MoveTiming.java:94-104). Over 15 s the reader reports `TIER_RULE` and shortens the active part.
- **Never faster than written.** Today a hasted hero plays a move faster, down to its class minimum
  (`MoveTiming.playback` and `scale`, :94-104, :117-135): an ultimate's 7.0 s wind-up could shrink to 1.5 s. A tier
  move's playback is held at 1.0 at most (slower, under Slowness, stays allowed), so its time to first damage is
  never under what the file says.
- **The clip cannot shorten it.** Today a move's frames come from its clip's timing file when there is one
  (`HeroCombat.timingFor`, HeroCombat.java:441-463). For a tier move the runtime keeps the longer of the file's and
  the clip's wind-up, and `herogen`'s check (BM8) reports a tier clip whose wind-up differs from the file.
- **Why 6 and 8 seconds.** A starting settlement's worst open yard cell is 24.1 blocks from cover (a building's door
  or a gate's covered door cell), 5.6 s at a walking 4.3 blocks a second; the median is 10.4 blocks and 90% are within
  17.7 (scratch script `leave.py`, the yard of BaseLayout.java's buildings, :134-315). Add 1.0 s to react and 1.4 s
  for doors and crowding: 8.0 s from the first warning to the first hit. The base wind-up's 6.0 s leaves a storm its
  mark delay and an expanse its final tell inside those 8 s.
- **Why 3 seconds for a yard.** A yard move's dodges are a hop or a step (B5) when it lands sooner than 8 s; 3.0 s is
  three times an area move's minimum and long enough to see the outline and the hero's pose.

Who is warned, by tier (the channels are in B4):

| Tier | Text line to players | Decals to players | Cue, from the area's centre | NPCs that perceive it |
|---|---|---|---|---|
| yard | within the area + 16 | within the area + 32 | 64 blocks | within the area + 16 |
| base | within the area + 16 | within the area + 32 | 96 blocks | within the area + 16; the alarm |

A cue's range is at least the area's widest span plus 16 (a study's rule of thumb): 48 + 16 = 64 for a yard, and
the walls box's diagonal 69 + 16, rounded up to 96, for a base. It is played at the area's centre, not at the hero,
so it reaches the whole area and its rim (the rim's corners are 40.3 from the centre) with room to spare. The
struck base's alarm is described in B4.

### 2.5 Cost and damage shape

| Tier | Per receiver per use (level 1) | One hit | An ultimate | A skill |
|---|---|---|---|---|
| yard | the slot cap x 1.5: skill 24, ultimate 45 | at most 40 | 100 energy; gap at least 45 s | cooldown 30-180 s |
| base | ultimate cap x 2: 60 damage, 48 over time, 28 heal, 24 shield; stun 3 s | at most 40 | see below | none |

- **Base cost**: 100 energy, spent at the start as for any ultimate (HeroCombat.java:504-505); at least 120 s after
  the hero's last ultimate; one landed base strike a day for the hero and one a day for the struck base (B8).
- **The caps** are today's level-1 slot caps (HeroCatalogue.java:1012-1013) times the factor; a stun is not
  multiplied, so it stays at the ultimate's 3 s.
- **The tier factor** (1.5 or 2) replaces the zone and combo factors for a tier move, at load and in the runtime
  ledger (8.3). `heroes.maxHit` (40) and the 12% cap on a hero hold for every hit.
- **Falloff** (optional `falloff`: `{ "from": "centre" | "rim", "floor": 40-100 }`): strength falls in a straight
  line to the floor at the far edge. The floor is at least 40% (PROPOSED) so no part of "the entire area" is nearly
  safe. Measured by a GameTest with dummies at the centre, half-way and the corner. None of section 11's examples
  uses it.
- **Terrain and fire**: as B10. Storm and expanse are not explosive forms; a tier zone keeps 6.18's zone rule.

### 2.6 Budgets and the picture

| Tier | Server | Client (effects only) | Network |
|---|---|---|---|
| yard | at most 0.5 ms on its busiest tick | at most 1 ms a frame | one payload a phase |
| base | at most 2 ms on a volley tick, 0.1 ms on others | at most 3 ms a frame | at most 2 KB a volley a player |

All PROPOSED and measured as section 9 says. The picture sent to the owner with this draft (`tiers_plan.png`)
draws the four tiers over a starting settlement at true scale: the walls box shaded as the base area, the rim, the
yard, squad and personal circles round a hero in the plaza, the five roofed buildings, the worst yard cell's walk to
cover, and the lair's ground beside it.

### 2.7 Every proposed number, and how it is measured

Every number of this design that is not today's code is PROPOSED. This table gathers them with what measures each;
the GameTests are 13.2's, the unit tests 13.1's, and "campaign" is BM9's run with `sim.py`'s big-move lines (9.4).

| Number | Value | Measured by |
|---|---|---|
| Yard circle; open-ground base circle | 17-24; 25-35 | GameTests 2, 14; the owner's look in the campaign |
| Rim | settlement half + 4; lair 32 | GameTest 4; strikes refused for their place, in the campaign |
| Airborne before `PRESENCE` | 10 ticks | GameTest 4 (a 1-block knock-up does not end the move) |
| Least wind-up, recovery | yard 3.0, 1.5 s; base 6.0, 3.0 s | GameTest 3; the covered share at the first hit (9.4) |
| Time to first damage (`sky`) | 8.0 s | GameTest 3 (reaction, pace); the worst cell in the campaign |
| NPC reaction; heroes' cover | 1.0 s; unless fighting within 8 | GameTest 8 |
| Tier frames; total | 0-10, 0-12, 0-6 s; 15 s | unit tests (the plan fits 600 ticks at 0.5) |
| Caps | yard x1.5; base x2; stun 3 s | unit tests; deaths per landed strike (campaign) |
| Gaps; yard skill cooldown | 45 s, 120 s; 30-180 s | unit tests; launches per hero per day (campaign) |
| Base channel | 30-60%, default 50% | GameTest 5 against B6's table |
| Falloff floor | 40% | GameTest 14 |
| Receivers a volley; a hit or pulse | 64; 128 | GameTest 15 (the smoke) |
| Storm fields | volleys 1-8; count 1-64; interval 0.5-3; radius 1-3; delay 0.75-2 | unit tests; the smoke's budget |
| Expanse delay; tier zone | 1-3 s; duration 4-30, interval 1-4 s | unit tests; GameTest 2 |
| Text line; decals; payload | area + 16; + 32; + 64 | GameTest 12 (who receives what) |
| Cue ranges | 64; 96, at the area's centre | heard across a full base in the owner's play session |
| Sky wheel; tint | ground + 40; 30% over 2 s | seen from inside and outside in the owner's play session |
| Thunder cracks a volley | 6 | BM5's count of sounds started; the owner's listening |
| Late arrival of the payload | within 2 s | GameTest 12 |
| Detail distances (7.5) | 16, 32, 64 | the 1/16/64 extension (7.7) |
| Summons a use; alive | wolf 6, snow golem 4, iron 1; 6 a hero | GameTest 13 |
| Day charge; base lock | 1 a hero; 1 a base, a day | GameTest 6; strikes per day (campaign) |
| Kit and roster | 1 base move, 2 yard moves; 2 base heroes a batch | the roster check (BM10) |
| Selector | 3 enemies seen in the area | BM12's GameTest; launches and outcomes (campaign) |
| Plan term | 25% of the hero's war power | raids sent and won against flagged bases (10.3) |
| Budgets | 2.6 | the smoke (9.5), the 1/16/64 extension (7.7), the scaling leg (9.6) |

## 3. Rules for big moves

Each rule holds for every yard and base move; the reader, the balance or the runtime enforces it, as each says.

### B1. Equal treatment

- Every receiver, player, NPC or hero, is hit by the same test: the area, the cover test, the aimed-bolt order (the
  longest since it was last struck first, then the nearest to the area's centre), the ledger. Nothing reads whether
  a receiver is a player.
- **Perception.** An NPC perceives a big move when the always-on text line reaches a player at its place (the area +
  16, at the wind-up's start) and reacts 1.0 s later (PROPOSED: a player's reaction time; measured by GameTest 8).
  The cover reaction (8.9) moves it at a player's walking pace. A player gets no help from AI; both read the same
  warning at the same moment.
- A factionless player is never a receiver (the enemy test needs a hostile faction; study); creative and spectator
  players never are (H2 6.14 rule 6).

### B2. The own side

- The own-side check stays per receiver (HeroEffects.java:100-101): the caster's faction, its heroes and its summons
  are never hit, at any size. Bystanders (animals, villagers, golems, armour stands, display copies;
  HeroForms.java:48-51) are never hit.
- A hero may cast over its own base: only the enemies inside are hit (the defence case, 10.2). An explosive tier zone
  keeps 6.18's own-side score (H2:1517-1520).

### B3. The hero is present

- **Where**: inside the area or its rim. The rim is Chebyshev half + 4 round a settlement (the size of today's alarm
  box, S/campaign/FactionDirector.java:477, but computed from `BaseZones.half` so a GameTest's `testHalf` holds), 32
  from a lair's centre, and the circle itself for an area round the caster.
- **How**: on the ground through the wind-up and the active part. No tier move is wound up in the air: MW 5.1 rule
  5's aerial rain and rule 6's reach exemption (MW:700-706) do not apply to tier moves (a change to MW, task BM11). A
  knock-up of at most 1 block (H2 6.14 rule 2) is not leaving the ground.
- **When checked**: at the start (no start, or the command says why), every tick of the wind-up and the active part,
  and at each volley's call. Outside the rim, or airborne by its own take-off for more than 10 ticks: a new interrupt,
  `PRESENCE`, ends the move.
- **What ends**:

| Event | The wind-up | Volleys or pulses not called | Marks already shown | Outline and sky wheel |
|---|---|---|---|---|
| Death | ends | never come | cleared; never land | cleared |
| Stun, broken channel, `PRESENCE`, escape | ends | never come | land on time | gone when they land |
| Stagger (only after the wind-up) | (none) | never come | land on time | gone when they land |
| Knockback | goes on (an ultimate's armour) | go on | land | stay |
| A save and reload | lost | lost | lost | lost |

Marks already shown are at most one volley, landing within its `delay` (1.0 s in E1). Today's code already does the
death row (`reset`, HeroCombat.java:642-654; the wave ends at :1272, a rain impact at :1316-1320) and the interrupt
row for rain impacts (an interrupt ends the run, not what is in flight, HeroCombat.java:608-639). Knockback does not
stop an ultimate (HeroCombat.java:614-615), and nothing staggers an ultimate's wind-up (H2:1119-1120). A base field
ends at the caster's death (HeroZone discards itself, study) and at `PRESENCE` (new). Flights are not saved today,
so a strike cut by a save and reload is lost; its day charge stays spent only if something landed.

### B4. The warning scales with size

| Channel | Reach | Turned off by |
|---|---|---|
| The hero's body and cast pose | as far as the client draws the hero | nothing |
| The wind-up's length | everyone | nothing |
| One line of text on the action bar | players within the area + 16, at the start | nothing (question 4) |
| The sky wheel over the area | players the area payload reaches (the area + 64) | nothing in the mod |
| The ground outline and the marks | players within the area + 32 | `boss.telegraphDecals` |
| The tier cue, captioned | 64 or 96 blocks from the area's centre | `heroes.soundVolume` 0; `telegraphCues` |
| The struck base's alarm (NPCs take cover) | the base's own people | nothing |
| A fog tint | players within the area + 16 | the new client option `bigMoveTint` |
| Boss bar and darkening | within 32 of the hero, 3 bars | `boss.bossBars` |
| Thunder and the flash of a bolt | (they come with the hit) | not a warning |

- **With everything off.** With every server option off (S/config/FCConfig.java:305-312, :340-345) and every
  client slider down, four channels remain: the hero's body, the wind-up's length, the text line and the sky wheel.
- **The cue's caption** survives the Master slider at 0, because the subtitle is shown before the master volume is
  checked. It does not survive the Hostile slider at 0 (MC `client/sounds/SoundEngine.java:355-368`; study).
- **Thunder never counts as a warning.** It plays in the Weather category (MC `world/entity/LightningBolt.java:89-110`)
  and comes with the hit; the flash is hidden by the accessibility option "Hide Lightning Flashes" (study).
- **Particles.** Client mods that cap particles may drop the decor; the outline and the sky wheel are drawn as quads
  from one payload, not as particles (7.1).
- **Not a timer for the world.** Nothing is told to factions or players far away: no public countdown (that would be
  knowledge nobody earned, B9).

### B5. The dodge is real, and there is time for it

Every tier move that damages, stuns, pushes or pulls enemies names its dodge with `cover`; the reader checks the
time it needs and raises the wind-up when it is short (`SHELTER_TIME`, ADJUSTED, like `FRAMES_RAISED`):

- **`sky`**: a covered receiver takes nothing. The time to first damage is at least 8.0 s (2.4).
- **`ground`**: a receiver in the air, or standing more than 1.5 blocks above the move's ground, takes nothing (the
  wave's rule, FormGeometry.java:290-294, study). A hop dodges, at any time; the front or the final tell must be in
  sight. Yard tier only (2.1).
- **Fixed marks**: a storm's pattern bolts land on marks shown `delay` before; stepping off dodges. Never the only
  dodge of a damaging tier move, so a storm is always `sky` as well.
- **Leaving the area** is always open and never counted: from the yard to a gate is 20.1 blocks at the median and
  36.6 at worst (8.5 s), so it does not always fit in 8 s.

Each example of section 11 states its dodge, the worst distance and the time, for a defender at home and for a
raider in an enemy yard, and GameTest 3 measures it.

### B6. Stopping the caster

- **A base move** is channelled: 30-60% of the caster's maximum health in damage, default 50%, over the wind-up and
  the active part, breaks it (the field `channel.interrupt` gets this tier range). A stun, `PRESENCE`, an escape and
  death also stop it. Knockback does not (an ultimate's armour), nor a stagger in the wind-up (H2:1119-1120).
- **What 50% means** (an estimate from the study's assumptions: an arrow 8.5 at 75% after armour, 80% landing, one
  shot in 2 s; a swordsman 3.7 a second; PROPOSED until GameTest 5 measures it):

| Caster's health | 4 archers | 6 archers | 4 archers + 2 swords | 2 archers + 3 swords |
|---|---|---|---|---|
| 160 | 7.8 s | 5.2 s | 4.6 s | 4.4 s |
| 200 | 9.8 s | 6.5 s | 5.7 s | 5.4 s |

  Against a first hit at 8.0 s: four archers alone let one volley land on a 160-health caster and two or three on a
  200-health one; a committed defence (six archers, or archers and swords together) stops the move before anything
  lands. Health by rarity: H2 6.2 (:936).
- **A yard move** keeps today's optional channel (5-30%).

### B7. A landed strike does what it says

- **Pricing per receiver.** The balance prices what one receiver can take in one use: a storm, its volleys times one
  bolt (a receiver is struck at most once a volley); an expanse, one hit; a tier zone, its pulses; a tier wave, its
  waves. That total is held to the tier cap (2.5). Over it, `SLOT_CAP` scales the amounts down as today, so an author
  sees at once whether the move loads as written; the acceptance test asserts it does (13.3).
- **Aimed bolts follow their mark.** A mark (a ring) sits under an exposed enemy's feet and follows it; the bolt
  strikes it where it stands when the volley lands, if it is still exposed. Walking does not dodge an aimed bolt;
  cover does.
- **Marks already shown land** after any stop but death (B3).
- **Rods do nothing** (4.5). **Shields** block a bolt by where it lands (8.6): one landing beside a receiver is blocked
  by a shield facing it; one on its own head is not, since vanilla blocks by the horizontal direction only (MC
  `world/entity/LivingEntity.java:1331-1349`).
- **So**: every enemy that stays exposed through a whole storm takes volleys times the bolt (E1: 4 x 12 = 48 before
  armour); GameTest 3 measures it in the open and under a roof.

### B8. How often

- **A hero**: one landed base strike per in-game day (the day charge). It is spent when the first hit lands; a move
  stopped before anything landed keeps it (its 100 energy is spent all the same).
- **A base**: one landed base strike per struck base per in-game day, whoever casts it, the base's own heroes
  included (the per-base lock). The lock is reserved at the wind-up's start and released if nothing lands, so two
  heroes cannot wind up on one base together. It is a rule of the world, like a cooldown; reading it is not knowledge.
- **Heroes on one target** stay unlimited (H2 6.14 rule 4): the lock limits strikes, not heroes.
- **Counted**: each launch writes one server log line, `[BigMove] day, hero, faction, move, area, outcome, receivers,
  struck, covered, ms`, and `tools/sim.py` reports strikes per day (9.4).

### B9. Knowledge

- The caster's area is the base it stands in: it sees the walls round it. Casting needs no recon and reads nothing
  else. The future selector (BM12) may weigh only what the hero itself sees in the area.
- The struck faction learns of the strike through its own people at home who perceived the warning, at once, as the
  witness rule tells an enemy hero's fall (`knowledge.md`:146-148). Other factions learn only through their own
  witnesses. Recon keeps it as a flag on the hero's entry (10.3).

### B10. Terrain and fire

- No tier move breaks a block or starts a fire, except an explosive tier zone within 6.18's limits, unchanged
  (HeroCatalogue.java:1246-1247). `storm` and `expanse` are not explosive forms.
- Hero thunder is not a vanilla bolt (4.1): no fire, no copper change, no powered rod. Crops, doors and dropped items
  are untouched.

### B11. No kill-feed noise

- NPC and monster deaths from a big move are not in the kill feed (HANDOFF item 13); a hero's death is, once, as any
  hero's. The warning line is on the action bar, not in chat; the launch line goes to the server log only.

### B12. Priced, not capped

- The hard defence stays as the owner left it. A hero with a base move is priced by the war council and recon
  (section 10), never by lowering its numbers once it exists.

### B13. The operator command first

- Until the selector task (BM12) lands, no hero casts a yard or base move on its own. Only `/fc admin hero strike
  <hero> <move>` fires one, after every check of B3 and B8, and it says why when it refuses (8.8).
- The order in which they reach a campaign: the operator command; then defence (a home hero, once the cover reaction
  BM7 is in); then offence (raiding heroes, with the leaders' raids, L4).

### B14. Loaded ground only

- A tier move reads blocks and heightmaps only in loaded chunks. A bolt, a mark or a decal piece over an unloaded
  chunk is dropped and counted in the launch line; nothing loads a chunk. Today's `ground()` and `groundUnder` read
  with no such check (HeroCombat.java:1897-1907; HeroTelegraphs.java:181-200).
- A settlement's walls box lies inside its forced box (BaseLayout.java:56-57); a lair's ground inside its forced
  ground square when `war.lairEnergy` is on (S/util/ChunkLoading.java:66-67); a circle round a hero in the open can
  reach past its 3 x 3 ticket (ChunkLoading.java:190-228), and those parts are dropped.

## 4. Thunder

### 4.1 Vanilla bolts or the mod's own: the decision

| What happens | A vanilla bolt | A visual-only vanilla bolt | The mod's own bolt |
|---|---|---|---|
| Hurts living things near it | every one, any side, animals too (:155-165) | no | the move's receivers only (B2) |
| Starts fires | on Normal and Hard, with fire tick (:113-117, :181-199) | no (:182) | no |
| Turns pigs, villagers, creepers | yes, `thunderHit` (:165) | no | no |
| Powers a lightning rod | yes (:69-76, :119) | yes: not gated (:119) | no |
| Strips copper's oxidation | yes (:120) | yes: not gated | no |
| Wakes sculk sensors | yes, `LIGHTNING_STRIKE` (:121) | yes: not gated | no |
| Thunder | volume 10000, Weather category (:89-110) | the same | the sound budget (4.4) |
| One entity per bolt | yes, tracked 16 chunks away (MC `EntityType.java:472-475`) | yes | no entity at all |

Line numbers in the first two columns are MC `world/entity/LightningBolt.java`.

**Decision: hero thunder is the mod's own bolt**, drawn by every client from one payload per volley (7.1), its
damage dealt through `HeroEffects` like any hero hit, with the hero's element (`SHOCK`, S/logic/hero/HeroDef.java:94,
for a thunder hero). Nothing vanilla is spawned. Why:

- A vanilla bolt hurts everything in a box round it, the own side and animals included, and turns pigs into
  zombified piglins and villagers into witches: it breaks B2. Gating it per receiver means rewriting its tick.
- A visual-only bolt still powers rods, strips copper and wakes sculk sensors, because those three lines are not
  gated by `visualOnly`. 128 of them (E1) would change blocks across a base, which `breaching.md` does not allow.
- Each vanilla bolt is an entity sent to every player within 16 chunks with two sounds, the thunder at volume 10000.
  128 bolts in 4 seconds would be 256 sounds per player; the client's sound channels would drop most of them, the
  warning cues among them (9.2).
- The mod's bolt can land exactly where the rules say (4.2), on the tick the plan says (4.3), and look like the
  hero's own (a colour, a branch shape) rather than every storm's.

It looks like lightning: a jagged white-blue trunk from the sky wheel to the ground with a few short branches, a
flash of the ground round it for 2 ticks, and a crack. Its colour and branching come from the move's `look`
(`look.storm`, 7.1). Rods, copper, sculk and fire are settled (no block changes, `breaching.md`); question 2 asks
only whether the owner wants vanilla's mob conversions anyway, and the default is no.

### 4.2 Where a bolt lands

- **On the top of its column**: the vanilla `MOTION_BLOCKING` heightmap at the bolt's x and z (the same map vanilla
  storms use, MC `server/level/ServerLevel.java:593`; MC `world/level/levelgen/Heightmap.java:144`: any block that
  blocks motion, leaves and glass included, or any fluid). A bolt over a roof lands on the roof; whoever is under it
  is covered (0.5). The map is kept on the client too (it is a `CLIENT` heightmap), so the client draws the bolt to
  the same point with no extra data.
- **An aimed bolt** lands at its receiver's x and z as it stands when the volley lands, and strikes it if it is
  still exposed (0.5: nothing motion-blocking above the top of its box). Vanilla's own storm test
  is sky light (`canSeeSky`, ServerLevel.java:600); the heightmap is used instead because it is exact the tick a
  block is placed, where sky light waits for the light engine.
- **A pattern bolt** lands on a fixed mark of the move's `pattern` (`rings`, `grid` or `scatter`), laid over the
  area when the volley is called and rotated from volley to volley so the volleys together cover it. It strikes every
  exposed receiver within `bolt_radius` of its landing point.
- Only loaded columns (B14). A bolt whose column is in an unloaded chunk is dropped and counted.

### 4.3 The volley schedule

- **One plan hit per volley.** `MovePlan` gets `volleys` hits, the first at the active part's start and the others
  `interval` apart. Each hit calls one volley: the server picks its marks (aimed first, then pattern), sends one
  payload with all of them, and lands them together `delay` later, on one tick, as a flight (`StormFlight`, beside
  `RainFlight`, HeroCombat.java:1297-1333). Today's rain, one impact a tick (MovePlan.java:164-167), is kept for
  `rain`.
- **Aimed bolts first.** Up to `aimed` of a volley's `count` bolts follow exposed enemies in the area, one each, in
  B1's order (the longest since last struck, then the nearest to the centre). The rest go to the pattern.
- **One bolt per receiver per volley.** A receiver within reach of an aimed bolt and a pattern bolt takes one. That
  is what the balance prices (B7).
- **At most 64 bolts a volley** and at most 8 volleys (PROPOSED), so a volley's payload stays under 2 KB (2.6) and
  the receivers of one volley under the ceiling of 2.3.
- **The time to first damage** is the wind-up plus the first volley's `delay`: E1's 7.0 + 1.0 = 8.0 s.

### 4.4 Each bolt: tell, hit and sound

- **Tell.** A mark (a ring the size of `bolt_radius`) appears `delay` before the bolt: under an aimed bolt's
  receiver, following it, or on a pattern bolt's ground. It brightens as the bolt nears. Drawn from the payload;
  `boss.telegraphDecals` false hides it (B4).
- **Hit.** The move's effects on each struck receiver, through `HeroEffects`, with the bolt's landing point as the
  damage's position (8.6), so a shield blocks a bolt landing beside its bearer and facing it, never one on its head
  (MC `world/entity/LivingEntity.java:1331-1349`: the test uses the horizontal direction only). Every cap holds:
  `heroes.maxHit`, the 12% on a hero, the ledger.
- **Sound.** Per volley, each client plays one rolling thunder from the area's centre and the cracks of at most 6
  bolts, the nearest to the listener (PROPOSED; heard in the Weather category, like vanilla thunder, since thunder is
  not a warning, B4). The client plays them from the payload: no sound packet per bolt. The cap keeps a storm from
  crowding out the cues: the client mixes only so many sounds at once (247 is the number the studies give for
  vanilla's pool; unverified, 9.2).
- **Afterwards.** A scorch decal of 2 seconds where a bolt struck ground; nothing is placed or changed.

### 4.5 Lightning rods

- Vanilla rods divert only natural storms: the weather tick picks a spot with `findLightningTargetAround`, which
  asks `findLightningRod` first (rods within 128 blocks, at the top of their column; MC
  `server/level/ServerLevel.java:480-481`, :580-612). A hero's bolt is placed by its move, not by that search.
- **A rod does nothing to a hero bolt**: it does not attract it and is not powered by it (P11: one rod a player
  builds would otherwise empty a storm aimed at a base, and NPC factions do not build rods, so it would be one more
  thing only players can do).
- A rod is a block like any other for cover: standing under one is being covered by it, as under a fence post. It
  shelters one column.

### 4.6 The made hero with `look.lightning`

Kagenori Tsurumine's ultimate (`herosrc/heroes/kagenori_tsurumine.hero.json:343-345`) keeps today's behaviour: one
visual-only vanilla bolt at the target's position when the ultimate lands (S/hero/HeroCombat.java:1779-1787). That
bolt powers a rod and strips copper where it lands, since vanilla does not gate those for visual bolts (4.1). It is a
made hero and its behaviour is not changed here; the side effect, a small block change outside `breaching.md`, is
left to the lead. A tier move uses `look.storm` (7.1): on a tier move the reader ignores `look.lightning` with a
`TIER_RULE` note (8.2), since that vanilla bolt changes blocks. Today's `LIGHTNING_ULTIMATE` note, for the key on a
move that is not an ultimate (HeroReader.java:1704-1708), stays as it is.

## 5. The whole-base strike

### 5.1 The shape

The area is the base of 2.2: a settlement's walls box (49 x 49 at half 24), a lair's ground (a circle of 28), or a
circle of 25-35 round the caster where there is no base. It is fixed at the wind-up's start and never follows the
hero. The caster stands inside it or on its rim, on the ground (B3). A base move is one of three forms:

| Form | What lands | Priced as (per receiver) | Example |
|---|---|---|---|
| `storm` | volleys of bolts; aimed ones follow exposed enemies | volleys x one bolt | E1 |
| `expanse` | one hit over the whole area, on every exposed enemy | one hit | E2 |
| `zone` | a field over the whole area, pulsing for a while | its pulses | E4 |

### 5.2 A strike from start to end (E1)

- **0.0 s.** The wind-up starts and the struck base reserves its day lock (B8). At once: the text line, the sky
  wheel, the outline, the cue (96 blocks), the fog tint and the struck base's alarm. The channel starts counting.
- **1.0 s.** The struck base's NPCs that perceived it start walking to cover (B1, 8.9).
- **7.0 s.** The wind-up ends. Volley 1 is called: 32 marks appear, the aimed ones under exposed enemies.
- **8.0 s.** Volley 1 lands: the time to first damage. The hero's and the base's day charges are spent. Volley 2 is
  called.
- **9.0 and 10.0 s.** Volleys 2 and 3 land; volleys 3 and 4 are called.
- **11.0 s.** Volley 4 lands and the active part ends. The sky wheel clears over 1 s; the channel stops counting.
- **11.0-14.0 s.** Recovery: the hero stands spent, and every hit on it lands in full.

### 5.3 Who is hit

| Who, inside the area | Hit? | Why |
|---|---|---|
| An enemy NPC, player or hero, exposed | yes, the same | B1; a hero takes at most 12% of its max health a hit |
| The same, covered | no | the move's `cover` (B5) |
| An enemy's summon or decoy, exposed | yes | it is an enemy (HeroForms.java:64-70) |
| A hostile monster, exposed | yes | an enemy, as today (HeroForms.java:71) |
| The caster's side: faction, heroes, summons | never | B2 |
| Animals, villagers, golems, armour stands, display copies | never | bystanders (HeroForms.java:48-51) |
| A factionless, creative or spectator player | never | B1 |
| Blocks, crops, doors, items on the ground | untouched | B10 |

### 5.4 The shelter check, at home and away

The numbers of 2.4 are for a starting settlement (`leave.py`); 8.0 s gives 6.6 s for a walking body (1.0 s to react,
then 5.6 s at 4.3 blocks a second) to reach cover from the worst open cell, 24.1 blocks away.

| Who | Where they shelter | Median | Worst | In time? |
|---|---|---|---|---|
| A defender at home | its own buildings and gate lintels | 10.4 blocks, 3.4 s | 24.1 blocks, 6.6 s | yes, everywhere |
| A raider inside enemy walls, if cover AI enters buildings | the enemy's buildings | 10.4, 3.4 s | 24.1, 6.6 s | yes |
| A raider who only leaves | out of a gate | 20.1, 5.7 s | 36.6, 9.5 s | not from the far corners |
| A player | the same as any of the above | | | the same |

Times include the 1.0 s reaction. A raider in a far corner with no building to enter is out at 9.5 s and takes up to two
volleys first (E1: 2 x 12, or 15.4 on iron armour). Whether raiders' cover AI may enter enemy buildings is part of task
BM7 (8.9): the recommendation is yes, through open doors only, as a player can. A lair's ground (a circle of 28 round
its hall) was not measured: task BM0 measures it, and no lair hero may carry a base move until the measurement shows
8.0 s is enough there (question 1 covers what "the entire area" means for a lair as well).

### 5.5 Several heroes, several bases

- Two heroes cannot strike one base on one day: the second is refused at its start, the lock already reserved (B8).
- A hero may strike its own base's attackers at home: only enemies inside are hit (B2), and its own people take
  cover from nothing (their alarm is only for an enemy's strike).
- A strike over a base that is neither the caster's own nor an enemy's is refused (8.8): it would hit only hostile
  monsters and passing enemies. The future selector never picks it either.

### 5.6 What is left after a strike

Wounded people, spent energy and a log line. No block, crop, door or roof is changed; no fire burns; no entity is
converted. Wounded NPCs recover as after any fight. The struck faction remembers the strike through its witnesses
(B9) and the war council prices the hero from then on (10.3).

## 6. Kits

"Kits" in the owner's words means bolder moves within the hero format (the lead's reading, 0.1): more and bigger
moves, phases and summons, not a new kit system.

### 6.1 What a kit may hold

| Limit | Today | A new hero (all PROPOSED) | Where today |
|---|---|---|---|
| Moves, states, phases, strings | 12, 3, 3, 4 | kept | Catalogue:1072-1075 |
| Base moves | none | at most 1, an epic or legendary hero's ultimate (2.1) | (new) |
| Yard moves | none | at most 2 | (new) |
| Summons a use: wolf, snow and iron golem | 3, 2, 1 | 6, 4, 1: an epic's tiered ultimate | Catalogue:204, :612 |
| Summons alive | 3 a hero (iron 1); 12 a faction | 6 a hero while that pack lives; 12 | `SummonRules.java:15` |
| Zones a hero | 2; a new one ends the oldest | 2; a tier zone is never the one ended | Combat:108 |
| Wind-up over 4 s | never | tier moves only (2.4) | Catalogue:1604-1605 |

- **The opt-in.** Nothing in this section applies to a move without a `tier` key. Writing `"tier": "personal"` or
  `"tier": "squad"` changes no range of section 1; it only opts the move into this section's summon rule (6.3).
- **Two yard moves at most** keeps a kit from reading as a storm machine: the hero still fights with its ordinary
  moves between them. Measured by the roster check (BM10): every kit sheet of a batch lists its tier moves.

### 6.2 Fields and zones at scale

- **The area.** A tier `zone` covers the yard circle (17-24) round where the caster stood at the wind-up's start, or
  the base area (2.2). It does not follow the hero.
- **Fields** (PROPOSED): `duration` 4-30 s, `interval` 1-4 s, the effects of one pulse. Enemies are struck by the
  move's `cover` rule; allies are reached anywhere in the area, roofs or not (a healing field heals the people in
  their houses).
- **Its own query.** Each pulse asks the area for its receivers (2.3, a ceiling of 128), not today's 16 nearest.
- **Priced by its pulses**, per receiver (B7), against the tier cap; a heal or shield field is priced on its allies.
- **One tier zone a hero.** It counts as one of the hero's two zones (HeroCombat.java:108); a newer ordinary zone
  ends the older ordinary one, never the tier zone. It ends at the caster's death and at `PRESENCE` (B3), so the
  caster must stay in the area or its rim while it lasts.
- **No tier nova or allies form.** A yard `expanse` round the hero is the big nova; a tier zone with effects on
  allies is the big allies form. Today's ranges for nova (2-8), zone (2-6) and allies (4-12) stay
  (HeroCatalogue.java:794-800).
- **Explosive tier zones** keep H2 6.18 as it is: at most 6 blasts a use and powers adding to at most 8
  (HeroCatalogue.java:1246-1247), so no field can level a base (B10).

### 6.3 Summons

- **The rule** (PROPOSED): a tiered ultimate (any `tier` key) of an epic or legendary hero may call up to 6 wolves or
  4 snow golems in one use; iron golems stay at 1. "Epic" here means epic or legendary. Every other move keeps 3, 2,
  1: the reader's range (1-3, HeroCatalogue.java:204) and the balance's `SUMMON_COUNT` (HeroBalance.java:409-418)
  stay as today for it.
- **Alive.** That hero may have 6 summons alive while the pack lives (today 3, `SummonRules.MAX_PER_HERO`); a
  faction keeps 12 (`MAX_PER_FACTION`). When a use would pass 12, the extra summons are not called and the launch
  line says how many.
- **Price.** A summon weighs count x seconds / 10 x the creature's factor (HeroBalance.java:177; wolves 1.0, snow
  golems 0.5, iron golems 3.0, HeroCatalogue.java:612-614): 6 wolves for 30 s weigh 18, so the ultimate's gap is 20 s
  (E5).
- **Kept.** The leash of 16 and the vanishing at 48 (SummonRules.java:16-17), so a pack fights round its hero, and
  `heroes.summons` (FCConfig.java:294) turns them off on a server.

### 6.4 Phases, states and the big move

- A base move may wait for a phase (`phases`, as a made hero's rain does) or be the awakened ultimate.
- A state or an artifact's kit mod never raises a tier (2.1); a tier move inside a state keeps its tier's wind-up.
- The 15 s plan of 2.4 holds in every state and phase.
- A kit is still a kit: the base move is one of its 12 moves, and every other move keeps today's limits.

## 7. Effects

### 7.1 Drawn from one payload

- **The payload.** A new `BigMovePayload` carries a tier move to the clients:
  - at the wind-up's start: the area (kind, centre, half or radius, ground height), the rim, the look and the
    timings;
  - for each volley or pulse: its marks (each an offset from the centre in quarter blocks, a height, aimed or
    pattern, and for an aimed mark the receiver's entity id so the ring follows it);
  - at a stop or the end: which marks still land and what clears.
- **Who gets it**: players within the area + 64 (B4), and a player who comes into that range later gets the current
  state within 2 s (PROPOSED).
- **Size**: a volley of 64 marks at about 10 bytes each is under 1 KB; the 2 KB budget of 2.6 leaves room.
- **Drawing.** A new `BigMoveRenderer` draws the sky wheel, the outline, the marks, the bolts and an expanse's sweep as
  quads in the world render, as `HeroDecalRenderer` draws today's decals. None of it is particles, so a particle
  setting or a mod that caps particles never removes a warning.
- **The look keys** (`look.storm`, `look.expanse`, `look.field`): a colour (a palette word), a branch shape
  (`forked`, `straight` or `ribbon`), a wheel (`cloud`, `ash`, `leaf` or `petal`) and one decor particle (a vanilla
  particle id). The reader checks them; each element has a default. A reviewer checks that no two tier moves of one
  batch share colour and wheel.
- **Decor** (dust where a bolt lands, streaks in a field, leaves in a gust) is vanilla particles spawned by the
  client near the viewer and scaled by the player's particle setting. Decor is never a warning.

### 7.2 The outline and the marks

- **Their own budget.** Tier outlines and marks are not pieces of `Decals` (12 a hero, Decals.java:31), so a big move
  never takes a hero's ordinary decals away.
- **A height per piece.** The outline is cut into 4-block segments, each drawn on the top of its own column from the
  client's heightmap (4.2); a 49 x 49 outline is about 49 segments in one mesh. It climbs over walls and roofs, where
  today's decal takes one height for the whole shape from its centre (HeroTelegraphs.java:181-200). Each mark carries
  its own height.
- **Anchored to the area.** The outline stays where the wind-up fixed it.
- `boss.telegraphDecals` false hides the outline and the marks (B4); it does not hide the sky wheel.

### 7.3 The sky wheel and the tint

- **The sky wheel**: a slow ring of cloud over the area, at the area's ground + 40 (below the build limit), as wide as
  the area, darkening through the wind-up and clearing after the last hit. It is the warning seen through any window
  or door and from outside the walls, so no option turns it off (B4). A starting settlement's roofs are at y 4 above
  its ground (BaseLayout.java:280-291), far below it.
- **The world's weather does not change**: no rain or thunder starts, the sky light is untouched.
- **The tint**: for players within the area + 16, the fog colour eases up to 30% toward the move's colour over 2 s
  and back after (PROPOSED). Brightness and gamma are untouched. The client option `bigMoveTint` turns it off.

### 7.4 Sound

- **Tier cues**: two new shared cues, `hero.cue.telegraph.yard` and `hero.cue.telegraph.base`, in the Hostile
  category like today's telegraph cues, captioned, with ranges 64 and 96, played at the area's centre and timed to
  end on the first hit (as `heroes.telegraphCues` cues are, FCConfig.java:310-312). `HeroSounds` registers each event
  at its fixed range (HeroSounds.java:45-48, :88-89).
- **A low bed** under the wind-up for players in the area: a client loop like `HeroLoopSounds`, ending at a stop.
- **Thunder** as 4.4: one roll and at most 6 cracks a volley, in the Weather category. An expanse: one gust from the
  centre and at most 6 thuds near the listener.
- `heroes.soundVolume` scales them all (FCConfig.java:305-307).

### 7.5 Detail by distance

| Viewer's distance from the area's edge | What is drawn (PROPOSED) |
|---|---|
| inside, or up to 16 | everything: wheel, outline, marks, bolts with branches, flashes, decor |
| 16 to 32 | bolts without branches; no decor |
| 32 to 64 | wheel and bolts as single quads; no outline or marks (they reach the area + 32) |
| beyond 64 | nothing (the payload does not reach) |

Measured by the 1/16/64 extension (7.7). `HeroLod` (S/logic/hero/HeroLod.java) keeps the heroes' own detail rules;
this table is for the move's drawing only.

### 7.6 The options

- **A client config, new.** Today the mod registers only a COMMON config (S/FactionClash.java:32). A CLIENT config
  (`factionclash-client.toml`) adds `bigMoveTint` (true) and `bigMoveDetail` (`full` or `reduced`: no branches and
  no decor at any distance; never the wheel, the outline or the marks).
- **A server option**: `heroes.bigMoves` (true). false keeps every tier move loading and priced as written, but
  refuses it at its start ("big moves are off on this server"): a server owner's off switch for the whole feature.
  README, BALANCE and `docs/factionclash-common.toml` follow (BM11).

### 7.7 The client budget and the 1/16/64 extension

- **Budget** (2.6): at most 1 ms a frame for a yard move's drawing and 3 ms for a base move's, on the Xvfb client.
- **Instrument**: `-Dfactionclash.heroRenderStats` (`client/hero/HeroRenderer`) gets one more line, the average
  microseconds a frame of `BigMoveRenderer`, every 600 frames.
- **The extension**: the lineups of 1, 16 and 64 heroes (H2:1956, `/fc admin hero lineup`) are run again with E1
  cast over them by the operator command, and again with E2. Pass: the effect line within budget, and the heroes'
  own time per hero no more than 10% above the same lineup without the move (PROPOSED). The owner's PC gets the
  same run in the next play session.

## 8. Engine changes

What changes, file by file, and in which task of section 12. Paths are under S unless they say otherwise; "new" marks
a file that does not exist yet. Nothing here touches a made hero's file.

### 8.1 The hero format (BM1)

- `logic/hero/HeroDef.java`: a `Tier` enum (personal, squad, yard, base) on a move, apart from `MoveClass` (:879),
  whose `atLeast` compares by order and stays untouched; the forms `STORM` and `EXPANSE`; records for the storm's
  fields, `cover`, `falloff` and the look keys `look.storm`, `look.expanse` and `look.field` (7.1).
- `logic/hero/HeroCatalogue.java`: the tier ranges (2.1, 2.4); the fields below; frames 0-10, 0-12 and 0-6 s for tier
  moves; `channel.interrupt` 30-60 at the base tier; the summon counts of 6.3; the look keys.
- `logic/hero/HeroSchemaGen.java`: the new keys in the generated schema.

The new fields (PROPOSED ranges; each clamped with `CLAMPED` as today):

| Key | Where | Range |
|---|---|---|
| `tier` | any move | `personal`, `squad`, `yard`, `base` |
| `cover` | yard and base moves | `sky` or `ground` (2.1, B5) |
| `radius` | yard moves; base moves with no base | 17-24; 25-35 |
| `volleys`, `interval` | `storm` | 1-8; 0.5-3 s |
| `count`, `aimed`, `bolt_radius` | `storm` | 1-64; 0 to `count`; 1-3 |
| `delay` | `storm`; `expanse` | 0.75-2 s; 1-3 s |
| `pattern` | `storm` | `rings`, `grid` or `scatter` |
| `duration`, `interval` | tier `zone` | 4-30 s; 1-4 s |
| `falloff` | `expanse`, tier `zone` | `from`: `centre` or `rim`; `floor` 40-100 |

### 8.2 The reader (BM1)

- `logic/hero/HeroReader.java` and `HeroReader2.java` read the keys of 8.1.
- **`TIER_RULE`** (an error; the move falls back to no tier and is reported): a tier the hero's rarity or slot may
  not carry (2.1); a second base move or a third yard move (6.1); a form not allowed at the yard or base tier (the
  personal and squad tiers allow every form of today); a tier move's frames over 15 s (shortened, 2.4).
- **`SHELTER_TIME`** (ADJUSTED, like `FRAMES_RAISED`): a damaging `cover: sky` move whose time to first damage is
  under 8.0 s gets its wind-up raised to fit (B5).
- **`look.lightning` on a tier move** is ignored with a `TIER_RULE` note (4.6). Today's `LIGHTNING_ULTIMATE` note
  (HeroReader.java:1704-1708) stays as it is.

### 8.3 Balance and the ledger (BM2)

- `logic/hero/HeroBalance.java`:
  - **per-receiver pricing** for the tier forms (B7): a storm is `volleys` x one bolt, an expanse one hit, a tier zone
    its pulses, a tier wave its waves; never rain's count / 3 (:844-849), which stays for `rain`;
  - **the tier factor** (1.5 or 2) in place of the zone and combo factors in `capMany` (:909-935);
  - **the tier's least wind-up and recovery** in the raising of frames (:737-776), naming the tier in the message;
  - **gaps and cooldowns**: a yard ultimate's gap at least 45 s and a base ultimate's at least 120 s, over today's
    weight gap (:239-241); a yard skill's cooldown 30-180 s, over today's floor (:862-876);
  - **summons** (6.3) in the count check (:409-418).
- `logic/hero/UseLedger.java`: the tier factor in the runtime cap (:46-70), so what a receiver takes at runtime is
  held to what the balance priced.
- The acceptance test (13.3) pins all of it: E1 and E2 load with no report at all.

### 8.4 Areas and pure rules (BM3)

- **New `logic/hero/BigMoveArea.java`** (pure): the area from where the caster stands (2.2): a settlement's walls box
  from `BaseZones.half` (so `testHalf` holds), a lair's ground circle of `LairRules.GROUND`, or a circle; the rim; the
  inside test by a body's box; the outline's segments.
- **New `logic/hero/BigMoveRules.java`** (pure): the cover test from heightmap values; B1's aimed order; the pattern
  marks and their turn from volley to volley; the volley schedule; the receivers' ceiling; falloff; the day charge and
  the base lock as arithmetic over days; the shelter time of B5.
- `hero/HeroForms.java`: a new `inArea` query that tests the shape and the cover first and cuts to the ceiling after
  (2.3). Today's `near` (:103-108) stays for the other forms. Its cut to the 16 nearest before the shape test also
  starves today's waves and cones in a crowd: noted for the lead, not changed here.

### 8.5 The runtime (BM4)

- `logic/hero/MovePlan.java`: a storm's volleys as plan hits at `interval` (4.3); a tier zone's pulses; the 600-tick
  plan (:45) holds.
- `logic/hero/MoveTiming.java`: a new interrupt `PRESENCE`, stopping a move in its wind-up or active part, beside
  today's stops (:162-173). `TARGET_LOST` does not stop a tier move: its area is fixed, not its target. A tier move's
  playback is held at 1.0 at most (2.4).
- `HeroCombat.timingFor` (:441-463): for a tier move, the longer of the file's and the clip's wind-up (2.4).
- `hero/HeroCombat.java`:
  - `StormFlight` and `ExpanseFlight`, flights like `RainFlight` (:1297-1333): marks shown, landing on one tick;
  - the presence check every tick of the wind-up and the active part (B3);
  - `reset` (:642-654) clears them at death as it clears rain today; `interrupt` (:608-639) leaves marks already shown
    to land;
  - the launch log line `[BigMove] ...` (B8), the receivers struck and covered counted;
  - loaded-only reads for marks and bolts (B14).
- `hero/entity/HeroZone.java`: a tier zone asks the area for its receivers and ends at `PRESENCE`.
- `hero/HeroEntity.java`: the hero's day charge, saved with it.
- `campaign/BaseState.java`: the base lock (the day of its last landed strike, and a reservation while a strike
  winds up), saved with the base.

### 8.6 Hits: where they come from (BM4)

- **Knockback from the move's origin.** Today knockback pushes away from the hero (`HeroEffects.java:401-422`). A tier
  move pushes from its own origin: a wave's centre, a bolt's landing point, an expanse's centre. For a hero's ordinary
  moves nothing changes.
- **The damage's position.** A hero's damage source today names the hero as what struck (`HeroDamage.source`,
  `HeroDamage.java:70-72`), so its position is the hero's. A bolt's source adds its landing point, through vanilla's
  four-argument constructor (MC `world/damagesource/DamageSource.java:37`; `getSourcePosition` prefers it, :117-123).
  Shields then block by where the bolt lands (B7).
- **Armour applies** to the hit damage types (only `hero_arcane` bypasses it:
  `src/main/resources/data/minecraft/tags/damage_type/bypasses_armor.json`).

### 8.7 Warnings and drawing (BM5)

- **New `net/BigMovePayload.java`**: the payload of 7.1, registered in `net/FCNetwork.java` (:20-24).
- **New `client/hero/BigMoveRenderer.java`**: the wheel, the outline, the marks, the bolts and the sweep; installed
  by `client/ClientSetup`.
- `hero/HeroTelegraphs.java`: sends the payload to the players in reach, and the text line on the action bar.
- `hero/HeroSounds.java`, `assets/factionclash/sounds/hero_sfx.json`, `sounds.json` and the lang file: the tier cues,
  the thunder and gust sounds, their captions (7.4).
- `config/FCConfig.java`: `heroes.bigMoves` (7.6). **New `config/FCClientConfig.java`**: `bigMoveTint` and
  `bigMoveDetail`, registered beside the COMMON config in `FactionClash.java:32`.
- `client/hero/HeroRenderer.java`: the effect line of `heroRenderStats` (7.7).

### 8.8 The operator command (BM6)

- `command/HeroCommands.java`: `/fc admin hero strike <hero> <move>`. The hero must be loaded and on the ground; the
  move must be a tier move of its kit. Every check of B3 (place, ground) and B8 (energy, gap, day charge, base lock)
  runs as for a hero's own cast, and the command prints the first that fails in plain words ("the hero has 40 of
  100 energy", "this base was struck today", "this base is neither the hero's own nor an enemy's"). On success it
  prints the area and the time to first damage.
- The command does not skip the wind-up or any warning; it only chooses the moment.

### 8.9 The cover reaction (BM7)

- **New `combat/TakeCoverGoal.java`** (beside `CivilianFleeGoal`) and **new pure `logic/combat/CoverRules.java`**:
  the nearest covered standing cell an NPC can walk to (a building's floor through an open door, a gate's covered
  cell, a tree's shade), shared out so no cell takes more than one body; walked at the NPC's walking speed, never
  run, starting 1.0 s after the warning (B1); held until the move ends, then back to work.
- **Who uses it**: every faction NPC in the area that perceives the warning (B1): workers, guards not in melee, and
  raiders. A raider may enter an enemy building through an open door, as a player can (the recommendation of 5.4).
  Heroes use the same rules when not fighting within 8 blocks.
- `campaign/FactionDirector.java`: the struck base's alarm in a cover mode (B4). Today's alarm box is
  `BaseLayout.HALF + 4` (:477), which ignores a GameTest's `testHalf`; the cover mode uses `BaseZones.half` (2.2).
  The gap in today's alarm is noted for the lead.
- **No jump reaction.** No NPC hops a wave front today; that is why there is no base-tier wave (2.1). Yard waves'
  ground dodge stays a player's and a hero's until a jump reaction is built and measured.

### 8.10 The selector and the war (BM12)

- `logic/hero/MoveSelector.java`: tier moves become eligible. Today a move needs a target in sight and reach
  (:572-577, :742-753). A tier move needs instead: the hero inside the area or its rim, at least 3 enemies (PROPOSED)
  in the area that the hero itself sees, and every check of 8.8. Defence first (a home hero, once BM7 is in), then
  offence (raiding heroes, with the leaders' raids, L4).
- `hero/HeroRaid.java` and `logic/hero/WallEntry.java`: a raiding hero with a base move may take a `STRIKE` goal
  inside the target's walls (L4).
- `campaign/FactionDirector.java` and `logic/campaign/Intel.java`: the recon flag and the plan term (10.3).

### 8.11 Saving

Flights are not saved today; a tier move cut by a save and reload is lost (B3). The day charge (on the hero) and the
base lock (on the base) are saved, so a restart never grants a second strike that day.

## 9. Performance

### 9.1 Budgets

The budgets of 2.6 (server: 0.5 ms a yard move's busiest tick, 2 ms a base volley's tick, 0.1 ms its other ticks;
client: 1 and 3 ms a frame; network: 2 KB a volley a player). What makes them reachable:

- one area query per volley or pulse, shape and cover first (2.3), at most 64 or 128 receivers;
- heightmap reads only, one per bolt and one per receiver, in loaded chunks only (B14);
- one payload per volley; no entity per bolt; no sound packet per bolt (4.4);
- no block change at all.

### 9.2 Sounds and particles on the client

- A volley plays one roll and at most 6 cracks a listener (4.4). The client mixes a fixed number of sounds at once;
  the studies give 247 for vanilla's pool, not re-read in this round. BM0 reads it in the client source and BM5's
  GameTest counts the sounds started per volley.
- Warnings are quads, not particles (7.1), so a full particle buffer never hides one.

### 9.3 Instruments

- **Server**: the launch line (B8) carries the milliseconds the move took on its busiest tick; `HeroEntity.tickStats`
  (the sixteen-hero tick timing of the A3-A6 review, HANDOFF:446) is read during a strike.
- **Client**: the effect line of `heroRenderStats` (7.7) and the F3 screen's count of sounds playing (vanilla's
  debug line, MC `client/sounds/SoundEngine.java:492-493`).
- **Network**: the payload's size is logged at the debug level with the launch line.

### 9.4 How often, in a campaign

`tools/sim.py` reads the `[BigMove]` lines and reports per in-game day: launches, outcomes (landed, stopped, refused),
receivers struck and covered, and the busiest tick. Before the selector (BM12) the number is whatever the operator
fires; after it, the expected ceiling is one landed strike per base-tier hero per day and one per base per day
(B8). The measure that matters is how many are stopped and how many receivers were covered: the dodge works when most
of a base's people are covered at the first hit.

### 9.5 The GameTest smoke

GameTest 13.2's performance test: 100 dummies inside a `testHalf` 8 base (scaled), E1 cast by the operator command's
code path; it asserts each volley's server tick under 2 ms on the test machine's mean, at most 64 receivers a volley,
one payload a volley, and no entity added but the dummies. A slow machine fails loudly rather than flakily: the
assertion uses the mean of the four volleys.

### 9.6 The scaling leg

HANDOFF section 6 already plans it (HANDOFF:1728-1730: "The leg also runs one base-scale hero move ... on a full
base: tick time during the strike and the client frame time"). This design gives it its move and its pass: E1 and
E2 cast by the operator command on a full settlement during the leg; the server tick during a volley within 2.6's
budget above the leg's mean for that base count, and the client's effect line within 3 ms.

## 10. Balance and the war

### 10.1 What a base move costs its hero

- 100 energy, spent at the start; at least 120 s since the hero's last ultimate (2.5).
- One landed strike a day for the hero, and one a day for the struck base (B8).
- A channel that six archers, or archers and swords together, break before anything lands (B6).
- 6.0 s or more of wind-up on the ground, in the area or on its rim (B3), and 3.0 s or more of recovery after.
- Per receiver at most 60 damage at level 1 (2.5), each hit at most 40, each hit on a hero at most 12% of its health.

What it can do in the open, at level 1 (vanilla's armour rule, MC `world/damagesource/CombatRules.java:16-29`, no
enchantments; a player has 20 health, as has a faction NPC without the vitality affix, S/npc/FactionNpc.java:144):

| Armour | E1: one bolt | E1: four bolts | E2: the hit |
|---|---|---|---|
| none | 12 | 48: dead at the second bolt | 20: dead |
| leather | 11.3 | 45.3: dead at the second | 18.9 |
| iron | 7.7 | 30.7: dead at the third | 16 |
| diamond | 3.8 | 15.4: alive | 8 |
| netherite | 3.6 | 14.2: alive | 7.2 |

Under a roof: nothing. A hero hit by E2 takes at most 12% of its health; the rest goes to poise.

### 10.2 Who it favours first: the defence

A hero's base move is strongest at home: the base's own people know their houses and are warned by their own
alarm, and the raiders inside the walls are in the open, farther from cover they may enter (5.4). With the order of
B13 (operator, then defence, then offence), the hard defence gets harder before attacks get stronger. That is the
owner's own expectation of item 14 ("as more tools and hero presence are introduced things will change"), and the
answer is to price it (B12), not cap it.

### 10.3 What the council and the scouts learn

- **The recon flag.** A scout or a witness who saw a hero cast a base move marks that hero's entry with `bigMove`
  (the recon file's hero map, `logic/campaign/Intel.java:82`). Nothing else marks it: a faction knows of a base move
  only by seeing one (B9).
- **The plan term.** When a target's recon has a flagged hero, the council adds to the target's estimated defence a
  share of that hero's war power: 25% (PROPOSED, `war.bigMoveWeight`, 0-100), in the party rules (`twoThirds`,
  `threeToTwo`, Intel.java:42-54). Measured in the scaling leg and the next campaign: raids sent and won against
  flagged bases against others, from `sim.py`'s council lines.
- **Hero power is unchanged.** `HeroRules.heroPower` (HeroRules.java:535) is not raised for a base move: the backbone
  rule (at most 1.5 x soldiers, :519) would cap it anyway, and the plan term prices the strike where it applies.
- **Offence** (after L4): a council may count its own hero's unspent day charge as part of a party. Its term waits
  for BM12's offence half and is designed there, with the leaders' raids.

### 10.4 Against the boss heroes

The Wither and the Ender Dragon are made heroes (`MADE_IDS`) and keep their kits. A new legendary hero with a base
move reaches farther than either. That is noted for the lead, not changed here.

## 11. Example moves

Five original moves, written as hero data under the rules above. E1 and E2 are the owner's two examples and the
acceptance test (0.2). Each names the hero that would carry it only by rarity and role: these are examples of the
format, not roster rows. All numbers are at level 1, with `heroes.powerScale` 100.

### E1. Tally of the Open Sky (the many thunderbolts)

A legendary controller's ultimate, base tier. The hero plants a chalk-white staff and counts aloud; at each count a
volley of straight, pale violet bolts falls, every one a tally stroke, and the fourth volley lands across the first
three as a tally is closed. The sky wheel is a low ring of cloud.

```json
"ultimate": {
  "id": "tally_of_the_open_sky",
  "name": "Tally of the Open Sky",
  "form": "storm",
  "class": "ultimate",
  "tier": "base",
  "cover": "sky",
  "volleys": 4,
  "interval": 1.0,
  "count": 32,
  "aimed": 32,
  "bolt_radius": 2,
  "delay": 1.0,
  "pattern": "rings",
  "channel": { "interrupt": 50 },
  "frames": { "windup": 7.0, "active": 4.0, "recovery": 3.0 },
  "effects": [ { "type": "damage", "amount": 12, "element": "shock" } ],
  "look": { "storm": { "color": "pale_violet", "branch": "straight", "wheel": "cloud" } },
  "line": "Four strokes. Count them from under a roof."
}
```

| Check | Value |
|---|---|
| Loads as written | no report: 32 bolts a volley, 4 volleys, 12 a bolt |
| Per receiver | 4 volleys x 12 = 48, under the base cap of 60 |
| Weight and gap | 12 x 1.5 x 4 = 72; the weight gap 60 s, raised to the base tier's 120 s |
| Timing | wind-up 7.0 s; first damage at 8.0 s; 14.0 s in all (28 s at playback 0.5, inside 30) |
| Dodge | `sky`: under a roof. Defender's worst 6.6 s; a raider who only leaves, 9.5 s from the far corners (5.4) |
| Stopping it | 50% of its health over 11 s: six archers break it before the first volley (B6) |
| Reaches | up to 32 exposed enemies a volley, a different 32 each volley in a crowd; spare bolts on the rings |

Originality: not a ring of drums or of crystals round a town, not one bolt on every enemy of the map, not a dragon
of lightning, not a summoned storm god's judgment. The look is a counting gesture and straight strokes.

### E2. The Sky Leans Down (the whole base in one hit)

An epic vanguard's ultimate, base tier. The hero sets both palms on the ground; the ash-grey sky wheel sinks through
the wind-up until, for the last 1.5 s, the whole outline glows, and then the air itself presses down on everything in
the open: one downburst over the whole base, dust rising from every exposed block.

```json
"ultimate": {
  "id": "the_sky_leans_down",
  "name": "The Sky Leans Down",
  "form": "expanse",
  "class": "ultimate",
  "tier": "base",
  "cover": "sky",
  "delay": 1.5,
  "channel": { "interrupt": 50 },
  "frames": { "windup": 6.5, "active": 1.5, "recovery": 3.0 },
  "effects": [
    { "type": "damage", "amount": 20, "element": "physical" },
    { "type": "effect", "id": "slowness", "level": 2, "seconds": 4 }
  ],
  "look": { "expanse": { "color": "slate", "wheel": "ash" } },
  "line": "Stay standing, if you can."
}
```

| Check | Value |
|---|---|
| Loads as written | no report: one hit of 20 over the whole base; Slowness II for 4 s (slowness allows III and 8 s) |
| Per receiver | 20, under 60 |
| Weight and gap | 20 x 1.5 + 2 x 4 / 4 x 1.5 = 33; the gap raised to 120 s |
| Timing | wind-up 6.5 s; the final tell 1.5 s; first damage at 8.0 s; 11.0 s in all |
| Dodge | `sky`, as E1 |
| Stopping it | 50% over 8 s: four archers just in time on a 160-health hero (7.8 s), not on a 200 (9.8 s) |
| Reaches | every exposed enemy in the base (ceiling 128) |

Originality: not a hovering caster pushing a village flat from its centre, not a giant ball dropped from above, not
a falling moon or meteors. Nothing is pushed: the hit comes straight down and only on the open sky's side of roofs.

### E3. Threshing Rings (a yard skill)

An epic striker's skill, yard tier. The hero whirls a flail and beats the ground three times; each beat sends a ring
of chaff and grain-dust out to 24 blocks.

```json
{
  "id": "threshing_rings",
  "name": "Threshing Rings",
  "form": "wave",
  "class": "area",
  "tier": "yard",
  "cover": "ground",
  "radius": 24,
  "speed": 8,
  "waves": 3,
  "interval": 1.0,
  "cooldown": 45,
  "frames": { "windup": 3.0, "active": 5.0, "recovery": 1.5 },
  "effects": [
    { "type": "damage", "amount": 8 },
    { "type": "knockback", "strength": 2 }
  ]
}
```

| Check | Value |
|---|---|
| Loads as written | no report; radius 24 is the yard range (today's wave stops at 16) |
| Per receiver | 3 waves x 8 = 24, exactly the yard skill cap (16 x 1.5) |
| Weight and cooldown | 8 x 1.5 x 3 + 2 / 2 x 1.5 x 3 = 40.5; floor 22.25 s, under its 45 s |
| Timing | wind-up 3.0 s; the third ring reaches 24 blocks at 8.0 s; 9.5 s in all |
| Dodge | `ground`: a hop as each front passes, or standing over 1.5 blocks above the hero's ground (a roof, a wall) |
| Knockback | from the rings' centre, where the hero stood (8.6) |

NPCs do not hop today (8.9), as with today's waves; a player and a hero can. Cast from a settlement's plaza, E3
covers about 1810 of the base's 2401 blocks² with that hop as its only dodge, no day lock and a 45 s cooldown: close
to the base-tier wave that 2.1 rules out. Whether yard waves should wait for an NPC jump reaction is left to the
critique. Originality: no fissure, no totem, no echo that grows with the crowd; a farm tool's beat.

### E4. Sunshower Over the Eaves (a base field)

An epic support's awakened ultimate, base tier. Warm rain falls in sunlight over the whole base for 16 s, golden
streaks off every eave: the caster's people are healed wherever they stand, and enemies in the open are slowed.

```json
"awakened": {
  "id": "sunshower_over_the_eaves",
  "name": "Sunshower Over the Eaves",
  "form": "zone",
  "class": "ultimate",
  "tier": "base",
  "cover": "sky",
  "radius": 30,
  "delay": 2.0,
  "duration": 16,
  "interval": 2,
  "channel": { "interrupt": 50 },
  "frames": { "windup": 6.0, "active": 2.0, "recovery": 3.0 },
  "effects": [
    { "type": "heal", "amount": 3, "to": "allies" },
    { "type": "effect", "id": "slowness", "level": 1, "seconds": 2 }
  ],
  "look": { "field": { "color": "gold", "wheel": "leaf" } }
}
```

| Check | Value |
|---|---|
| Loads as written | no report; `radius` 30 is used only away from any base |
| Per receiver | 9 pulses x 3 heal = 27, under the base heal cap of 28 |
| Weight and gap | 3 x 1.25 x 1.5 x 9 + 1 x 2 / 4 x 1.5 x 9 = 57.4; gap raised to 120 s |
| Timing | wind-up 6.0 s; the first pulse at 8.0 s; the field lives to 24.0 s |
| Dodge | slowed only in the open (`sky`); it deals no damage |
| Presence | the field ends if the caster dies or leaves the rim (6.2) |

Originality: no umbrella, no idol's song, no water creatures, no spirits; a summer rain on a roofer's eaves.

### E5. Night Pack (a bolder kit, squad tier)

An epic summoner's ultimate, squad tier: the hero blows a shepherd's horn and six wolves come running to fight at its
side for 30 s.

```json
"ultimate": {
  "id": "night_pack",
  "name": "Night Pack",
  "form": "self",
  "class": "ultimate",
  "tier": "squad",
  "frames": { "windup": 1.5, "active": 0.5, "recovery": 1.0 },
  "effects": [ { "type": "summon", "creature": "wolf", "count": 6, "seconds": 30, "name": "Pack Wolf" } ]
}
```

| Check | Value |
|---|---|
| Loads as written | no report under 6.3 (6 wolves on an epic's tiered ultimate); today it would be clamped to 3 |
| Weight and gap | 6 x 30 / 10 x 1.0 = 18; the gap is 20 s |
| Alive | 6 for this hero while the pack lives; 12 a faction, the rest not called and logged |
| Tell | the ultimate's 1.5 s wind-up with today's warnings: it is a squad move |

Originality: the hero does not become a wolf and the wolves are not spirits: vanilla wolves, called by a horn.

## 12. Build plan

### 12.1 Order

This design is built with the weapon rule's round (`weapons.md` 8): its Java tasks after the Java round (`weapons.md`
8.3), its `herogen` task after the art pass A-E round, and BM0-BM11 before batch 1's first kit, so that kits may use
tier moves from the first batch. The lair energy round, which this design also waited for, is done (0). BM12 has two
halves: defence once BM11 is in, offence with the leaders' raids (L4). One task at a time, each from the commit the
one before pushed, except BM8 and BM10, which touch only `tools/` and may run beside BM2-BM7.

| Task | What | Main files | Starts after | Size |
|---|---|---|---|---|
| BM0 | re-verify this plan on the code; a lair's shelter; the client's sound pool | this file | the Java round | S |
| BM1 | the format and the reader: `tier`, forms, fields, `TIER_RULE`, `SHELTER_TIME` | HeroDef, readers | BM0 | M |
| BM2 | balance and the ledger; the acceptance test's load half (13.3) | HeroBalance, UseLedger | BM1 | M |
| BM3 | the area and the pure rules; `inArea` | BigMoveArea, BigMoveRules, HeroForms | BM2 | M |
| BM4 | the runtime: volleys, flights, presence, day charge, lock, launch line, origins | HeroCombat (8.5) | BM3 | L |
| BM5 | warnings and drawing; the client config; the sounds | payload, renderer, sounds | BM4 | L |
| BM6 | the operator command | HeroCommands | BM5 | S |
| BM7 | the cover reaction | TakeCoverGoal, CoverRules | BM6 | M |
| BM8 | herogen: kit template, tier clips (long wind-ups), checks, previews | `tools/herogen` | art pass A-E; BM1 | M |
| BM9 | performance: the smoke, the 1/16/64 extension, `sim.py`; the campaign check | `tools/sim.py` | BM7 | M |
| BM10 | the roster check: tier moves per batch, rarity, the originality list | `tools/roster` | BM8 | S |
| BM11 | docs: MW 5.1, H2's prose, README, BALANCE, the config file, the jar, ROADMAP | docs | BM9, BM10 | S |
| BM12 | the selector, defence then offence; the recon flag, the plan term | MoveSelector, Intel | BM11; L4 | M + M |

### 12.2 What each task must show

- **BM0**: every file:line of this draft still holds, or the draft is corrected first; `leave.py` run on a lair's
  ground; the number of sounds the client mixes, read in its source.
- **BM1-BM3**: the unit tests of 13.1 for their files; every made hero's file loads with exactly today's numbers
  (`HeroBalanceV2Test` and `BuiltinHeroesTest` unchanged).
- **BM4-BM7**: the GameTests of 13.2 for their parts, in their own batches.
- **BM9**: the smoke, the 1/16/64 extension and a campaign of at least three in-game days on a dedicated server
  (`docs/HANDOFF.md`, "Campaign verification"), with E1 and E2 fired by the operator command through an operator
  override hero; `sim.py`'s big-move lines in the report.
- **BM10**: no batch with more than two base-tier heroes; a base move only on an epic or legendary hero; the
  originality list (11) checked against each tier move's description.
- **BM11**: MW 5.1 rules 5 and 6 gain the tier exception (B3); H2's "radius 12" (:1954) and "48 decals a level"
  (:1955) corrected; README and BALANCE list the new rules and keys; `docs/factionclash-common.toml` regenerated;
  the jar rebuilt and its SHA-256 on README line 13; ROADMAP's status column.
- **BM12**: a home hero with E1 strikes raiders inside its walls on its own in a GameTest and in a campaign; the
  offence half waits for L4 and gets its own short design there.

## 13. Tests

### 13.1 Unit tests (pure logic, `src/test/java/com/factionclash/logic`)

- **The area**: a settlement's box at half 24 and at a `testHalf` of 8; the rim; a lair's circle of 28; a circle in
  the open; a body inside by any part of its box.
- **Cover and aim**: the cover test on heightmap values (a roof, a lintel, leaves, open sky; a slab, farmland or a
  path under the feet and water to the waist do not cover; wholly under water does); B1's aimed order;
  one bolt per receiver per volley; the pattern's turn; the ceilings of 64 and 128.
- **Falloff**: the floor of 40% at the far edge; the centre at full strength.
- **The day charge and the lock**: across a day's boundary; released when nothing landed; one per base.
- **The reader**: each `TIER_RULE` case of 8.2, `look.lightning` on a tier move among them; `SHELTER_TIME`
  raising a short wind-up; the 15 s cap.
- **The balance**: a storm priced per receiver, not as rain; the tier factor; the gaps and cooldowns; the summon
  rule; the ledger's tier factor.
- **Timing**: `PRESENCE` stops the wind-up and the active part; `TARGET_LOST` does not stop a tier move; a hasted
  tier move plays at 1.0, never faster; a clip's shorter wind-up does not shorten a tier move.
- **The made heroes**: no made hero's file has a `tier` key; their tests pass unchanged.
- **The acceptance test's load half** (13.3).

### 13.2 GameTests

Each test that runs a move has its own `batch`; each base is registered with `GameTestBases.register` at a
`testHalf` of 8 (a 17 x 17 box) and cleaned up; a player is a survival `FakePlayer` in a faction, built as
`ArrowGameTests.java:1066-1067` builds one. A test of a big move runs alone in its batch, so no other test's bodies
stand in its area. The worst walk of 2.4 (24.1 blocks) does not fit a test base; test 3 checks the reaction and the
pace, and BM9's campaign checks the worst cell on a real settlement.

| # | Test | Shows |
|---|---|---|
| 1 | `bigMoveStormStrikesMany` | E1 lands on 24 exposed enemies, NPCs and a player: each takes 4 x 12 before armour |
| 2 | `bigMoveExpanseWholeBase` | E2 hits every exposed enemy in the box, corners included; nobody outside or covered |
| 3 | `bigMoveShelter` | a worker 12 out covered in time, walking; a roof shelters, a slab or puddle not; aims follow |
| 4 | `bigMovePresence` | pushed past the rim: `PRESENCE`, the marks shown land; death clears everything |
| 5 | `bigMoveChannel` | archers break the 50% channel; the time against B6's table |
| 6 | `bigMoveDayLock` | a second strike on the base that day is refused, also after a reload; released if none landed |
| 7 | `bigMoveNoTerrain` | after E1: no rod powered, copper as it was, crops whole, no fire, pig and villager kept |
| 8 | `bigMovePerception` | an NPC within the area + 16 starts for cover 1.0 s after the warning; one farther does not |
| 9 | `bigMoveLoadedOnly` | a circle over unloaded chunks drops those marks and loads nothing |
| 10 | `bigMoveShieldByLanding` | a shield blocks a bolt beside its bearer, facing it, and not one on its head |
| 11 | `bigMoveCommand` | each refusal of 8.8 in words; a success prints the area and the time |
| 12 | `bigMovePayload` | one payload a volley, under 2 KB, its marks matching the server's |
| 13 | `bigMoveSummonPack` | E5 calls 6 wolves; at the faction's 12 the rest are not called and logged |
| 14 | `bigMoveFalloff` | dummies at the centre, half-way and the corner take full, between and the floor |
| 15 | `bigMoveSmoke` | the performance smoke of 9.5 |

### 13.3 The acceptance test

- **Load half (unit, BM2)**: `BigMoveExamplesTest` reads E1 inside a legendary test hero and E2 inside an epic one, as
  written in section 11, and asserts: no `CLAMPED` or `LIGHTNING_ULTIMATE` from the reader; no `SLOT_CAP`,
  `FRAMES_RAISED`, `CLASS_RAISED`, `COOLDOWN_FLOOR`, `EXPLOSIVE_RULE` or `SUMMON_COUNT` from the balance (in fact no
  report at all); E1's loaded amount 12, count 32 and volleys 4; E2's loaded amount 20. E3-E5 load with no report too.
- **Game half (GameTests 1 and 2, BM4)**: each move lands on more than 16 receivers (today's cap), players and NPCs
  alike, each taking what the move says.
- The owner's two examples are possible when both halves pass.

## 14. Questions for the owner

Each has the default the build uses if the owner just says ok. Not asked: whether the made heroes change (they do
not), and fire and blocks (settled with `breaching.md`).

1. **"The entire area of a base"**: inside the walls (and a lair's ground), or also the fields, groves and mines
   round the walls? *Default: inside the walls, the walls included, and a lair's ground. The work belt would make a
   strike reach people who cannot see it coming and load ground far from the base.*
2. **Vanilla lightning's mob conversions**: a vanilla bolt turns a pig into a zombified piglin, a villager into a
   witch and a creeper into a charged creeper. Should hero thunder do that too? *Default: no. Hero thunder only hurts
   those it strikes (4.1). It changes no block either: no fire, no powered rod, no copper change, as decided for
   breaching.*
3. **How often**: at most one landed base strike a day for each hero, and each base struck at most once a day?
   *Default: yes (B8).*
4. **The text line**: every player inside a base about to be struck gets one line on the action bar ("A storm
   gathers over this base: get under a roof"), with no option to turn it off. *Default: yes (B4).*
5. **Who may have one**: base moves only for epic and legendary heroes, and at most two such heroes in each batch?
   *Default: yes (2.1, 6.1).*

## 15. Critique

Filled by the reviser.
