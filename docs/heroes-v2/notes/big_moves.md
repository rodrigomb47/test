# Big hero moves: ambitious effects, skill radius and kits

## In short (for the owner)

- **Both of your examples become possible.** A hero can call a storm of many thunderbolts (example E1: 32 bolts a
  volley, 4 volleys), and a hero can hit the entire area of a base with one move (example E2). Both are written out as
  hero data in section 11, and a test checks that they load exactly as written.
- **Two new sizes on top of today's.** Today a hero's areas reach about 8 blocks (personal) or 16 (squad). New:
  **yard**, a circle of 17-20 blocks round the hero, for any hero; and **base**, a magic circle of radius 35 that the
  hero aims where it chooses, on a base or on open ground. Aimed at the middle of a base, it covers the whole base,
  walls and corners included, and spills about 11 blocks past the walls along the sides. Picture: section 2.6.
- **The hero chooses where.** It aims at a spot it can see, at most 24 blocks from where it stands, and stays on the
  ground in that range until the move is over. It needs no enemy in sight: it may strike a base its scouts reported, at
  a spot it sees. From inside a base, or standing in its open gateway, a hero sees the middle and can hit the whole
  base; out on the road through an open gate it covers less the farther it stands (97% from 8 blocks out, 82% from 16,
  66% from 24). From outside a shut wall it sees nothing of the yard, so it can only aim at the foot of the wall, and
  the circle then covers about two thirds of the base (question 7 in section 14).
- **The warning is a magic circle and a gathering sound, never text.** When the hero starts, a large magic circle of
  rings, stars and glyphs appears over the area. One ring of glyphs lights each second; the circle turns faster and
  glows brighter; the last second flares; then the strike lands. Under it runs one continuous sound of magic being drawn
  in, with no beat: it swells, brightens, thickens and swirls faster from the cast to the strike and surges into the
  hit. Each hero has a sound of its own, built from its element and numbers drawn from its id. A small circle under the
  caster's feet and a thread of light to the big circle show everyone who is casting; the hero itself says nothing until
  the strike lands. If the hero is stopped, the circle shatters and the sound collapses. Sketches, a short video, four
  example sounds and two fire heroes side by side: section 7 (what changed after your note on the sound: 15.4; how alike
  two heroes may sound: question 8).
- **From the sky or from the ground.** A strike from the sky falls from a circle hanging over the area: anyone under a
  roof takes nothing. A strike from the ground rises from a circle on the ground: a roof does not help, but anyone
  standing higher than the spell level, shown by a fainter ring floating 2-4 blocks over the circle (3 in E6), takes
  nothing; a jump does not count (example E6).
- **A thunder move in play (E1).** An enemy hero plants its staff and taps off each second while the circle fills for 7
  seconds. Then rings appear under the people still in the open, a second later the bolts fall, and so on for four
  volleys, one a second. A bolt does 12 at level 1: no armour dies to the second, iron to the third, diamond lives.
  Under a roof: nothing.
- **A whole-base move in play (E2).** The same eight-ring countdown to 8 seconds: at 6.5 seconds the circle's rim locks
  (the strike is called), the last second flares, and then every enemy in the open anywhere under it takes 20 at once:
  no armour dies, iron lives.
- **Stopping the caster.** It must stay on the ground within 24 blocks of where it aims, where people on foot can reach
  it: kill it, stun it, push it out of range, or take 65% of its health before the first bolts are called (6.5-7
  seconds). Inside the base, a full garrison of nine, or six archers, stops it at level 1; four or five soldiers do not.
  A hero standing in the base's open gateway is stopped only if at least two swordsmen happen to be on guard at that
  gate (guards move between five posts: about one time in three or four at level 1, almost never at level 30); a
  garrison coming from the yard is too late, and a hero 8 blocks out on the road is almost never stopped. A hero outside
  the walls aiming at the wall's foot stands where no defender sees it, and nothing stops it in time; its price is that
  it covers two thirds of the base, not all of it. What is already called still lands, unless the hero dies.
- **No mercy.** You asked for no mercy mechanics; we read that as: nothing holds a big move back because its targets
  are not ready, not warned, under a roof, unable to dodge, asleep or weak, and a hero needs no enemy in sight to cast.
  What stays is fixed and the same whatever the targets do: the 8-second countdown, the circle and the sound, the cost,
  the day's cooldown, and the channel that the defenders' damage can break. Strikes on monster lairs and strikes from
  the ground are allowed from the start; teaching NPCs to climb and lair monsters to take cover are tasks that make
  them as able as players, not conditions.
- **Same for everyone.** A player in the open takes exactly what an NPC in the open takes, and an NPC takes cover or
  keeps fighting by the same choice a player has. A hero never hurts its own side. Animals and villagers are never
  touched.
- **The thunder is the mod's own.** It looks like lightning but sets no fires, breaks nothing, turns no pig or villager
  into anything, and lightning rods do nothing to it. Fire and blocks stay as the breaching and hazard rules already
  settle them (HEROES_V2 6.17, 6.18).
- **Rare, and priced, not capped.** You left it to us who gets these moves: a base move belongs only to an epic or
  legendary hero's ultimate, with at most two such heroes in each batch; yard moves are open to any hero. Each hero has
  a cooldown of one day on its base move (24000 ticks of game time; sleeping does not reset it), which starts when a
  strike lands: one stopped before anything lands costs its energy but keeps the day (our choice). A base is not
  protected after a strike: two enemy heroes can strike it the same day, and the campaign counts how often that
  happens. The war council and the scouts learn to price such a hero.
- **The heroes already made keep their kits.** This is for heroes designed from now on.
- **When it is built.** After the weapons round's code and the art pass, before the first new hero is designed. Until
  heroes choose these moves themselves, only an operator command fires them.
- **Three new questions for you** (section 14), each with the answer the build uses if you just say ok.

## 0. Status and the owner's request

Designer round, 2026-12-10: the draft, then its revision after four critics (war, engine, the owner's intent,
consistency; 15.1), then a second revision the same day after the owner answered the five questions of section 14
(HANDOFF item 22, commit `72d042d`) and asked for no mercy mechanics (HANDOFF item 24, commit `90e400a`); 15.3 lists
what the answers changed and the critique of that revision, with the lead's decisions on it. **Status: design, docs
only. Nothing in this file is built.** An earlier draft of 2026-12-03 was lost before it was committed; its four
critics' findings are designed out from the start (0.6). It is built with the weapon rule's round (`weapons.md` 8): its
Java tasks after the Java round, its `herogen` task after the art pass A-E round, all before any new hero is designed
(batch 1's first kit). Section 12 gives the order. Baseline: commit `0f03c90`, read and not built; the lair energy
round, finished at `26ebd72`, is part of it.

Paths: **S** is `src/main/java/com/factionclash`; **MC** is the vanilla 1.21.1 source (`net/minecraft/...`), read from
an extracted copy; **NF** is the NeoForge 21.1.209 sources jar; **H2** is `docs/heroes-v2/HEROES_V2.md`; **MW** is
`docs/heroes-v2/MOBILITY_AND_WORK.md`. A reference "(study, not re-read)", or "study" in a table, is a study report's
reading that this round did not open again; every other code and source line was opened for this draft or its revisions.

### 0.1 The owner's words and what they settle

The owner's words (2026-12-03, verbatim, typos kept):

> "Also together with heroes design, is also ok to be ambitious with the effects and skill ratius and kits / Like if
> something summons a lot of thunders or a skill hits the entire area of a base"

What the words settle:

- **A standing permission**: the effects, the area a skill reaches and the kits of heroes may be ambitious.
- **Two examples** of what that means: something that calls a lot of thunderbolts, and a skill that hits the entire area
  of a base.

The lead's reading, which this design follows as decided (`docs/HANDOFF.md` section 2, item 22; these are the lead's
words, not the owner's):

- The permission sits next to item 21's (weapons, skins and animations) and covers heroes designed from now on.
- The standing rules hold at every size: equal treatment, the own-side check, the hero physically present, a readable
  warning, terrain only through `docs/design/breaching.md`, and no mercy (item 24, whose last bullet also ends item
  14's hard defence: defenders build their defences and traps at once with what they have, attackers may use any tool
  to invade), so a hero this strong is priced by the war council, not capped back down.
- Bigger costs go through the 1/16/64 render measurement and the scaling leg (HANDOFF section 6).
- "Kits" means bolder moves within the hero format (more or bigger moves, phases, summons), not a new kit system.
- The made heroes keep their kits, as they keep their art and weapons.

Two more readings of the round's brief, which this design also takes as decided: a new **scale tier**, with its own
wind-up, warning, cost and budget, is preferred to lifting today's ranges for every move; and fire and terrain are not
reopened (they go through `breaching.md`, 0.4).

The owner's answers to section 14's five questions (2026-12-10) are quoted there verbatim, each with what the design now
does and the lead's decisions that follow from it (L1-L6). The same day the owner added (HANDOFF item 24, verbatim,
typos kept):

> "Also i dont want any mercy mechanics, like waitibg for someone to be ready for defense to use something, any battle
> resource should be used regardless of enemy dense condition and readiness"

HANDOFF item 24 reads "dense" as "defense". The lead's reading for big moves (L7, the lead's words, not the owner's): no
rule may hold back, delay, soften or refuse a big move because of the targets' state: not ready, not warned, not
sheltered, unable to dodge, inside a base, asleep, away or weak. What stays is what is fixed and the same whatever the
targets do: the tier's least wind-up, the magic circle and the sound, costs, the day cooldown, the channel that damage
can break (the defenders' own play, not a wait), equal treatment and the player-like rules. 15.3 lists every rule this
removed or kept, with the reason.

### 0.2 The acceptance test

This design succeeds only if both of the owner's examples can be authored as heroes under the format, reader and balance
rules proposed here:

- **(a)** a move that calls many thunderbolts at once (section 11, E1);
- **(b)** one move that covers the entire area of a base (section 11, E2: aimed at a base's centre, its disc holds the
  whole walls box, 2.2).

"Authored" means: the hero file loads with exactly the authored numbers. The reader reports no `CLAMPED` and no
`LIGHTNING_ULTIMATE` (S/logic/hero/HeroReader.java:613-619, :1704-1708), and the balance reports no `SLOT_CAP`,
`FRAMES_RAISED`, `CLASS_RAISED`, `COOLDOWN_FLOOR`, `EXPLOSIVE_RULE` or `SUMMON_COUNT` (S/logic/hero/HeroBalance.java:
682-710, :737-776, :862-876, :909-935, :409-418). The test asserts the loaded amount per bolt (12 for E1) and per hit
(20 for E2), the bolts per volley (32) and the number of volleys (4). In a GameTest each move then lands on more than 16
receivers (today's cap, S/hero/HeroForms.java:38), players and NPCs alike, and E2 aimed at a test base's centre reaches
every exposed enemy in its walls box. Section 13.3 writes the test out.

### 0.3 The made heroes

The made heroes keep their kits, art and weapons: the 18 ids of `tools/herogen/madeset.py` (`MADE_IDS`: the eight slice
heroes, the Wither, the Ender Dragon, the style fixtures, `_fallback` and `test_rig`). No task of section 12 edits a
made hero's file, and every rule here is opt-in through the new `tier` key (2.1), which no made hero has. Their tests
(`HeroBalanceV2Test` among them) pass unchanged. One made hero, Kagenori Tsurumine, uses today's `look.lightning`
(`herosrc/heroes/kagenori_tsurumine.hero.json:343-345`); it keeps exactly today's behaviour (4.6).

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
| A faction knows only what its people saw; a hero aims at what it sees | `knowledge.md` (:8-19); `recon.md` | B9 |
| The kill feed shows hero deaths only | HANDOFF item 13 | B11 |
| Item 14's hard defence has ended; heroes are priced, not capped | HANDOFF items 14, 22 and 24 | B12, 10 |
| No mercy: nothing held back for the targets' state | HANDOFF item 24 | 0.1, 15.3 |

Fire and blocks are settled and not asked again: a big move breaks no block and starts no fire unless it is an explosive
move within H2 6.18's limits, which stay exactly as they are (at most 6 blasts a use, powers adding up to at most 8;
S/logic/hero/HeroCatalogue.java:1246-1247).

### 0.5 Terms

- **Tier**: the size class of a move: personal, squad, yard or base (section 2). Distances are measured to the nearest
  point of a body's box, as `HeroForms.distance` does; a body counts as inside an area when any part of its box is in
  it.
- **Aim point**: the block surface a base move is aimed at, chosen by the hero (or the operator command, 8.8) at the
  wind-up's start. It must be the top face of a block the hero sees from its eyes, at most the **cast range** (24
  blocks, measured flat from the hero's feet to the aim column) away (2.2, B3). No enemy need be in sight (8.8).
- **Area**: the ground a yard or base move covers, fixed when its wind-up starts. A yard move's area is a circle of
  17-20 round where the caster stood; a base move's is a disc of radius 35 round its aim point. Both run from 12 blocks
  under the area's **plane** to 17 above it. The plane is the aim surface's height for a base move (for a ground
  origin never more than 1 block above the ground the caster stands on, 2.2) and the caster's ground for a yard move.
- **Origin**: where a damaging tier move's strike comes from, named by its `origin` key. **Sky**: the magic circle hangs
  over the area and the strike comes down from it. **Ground**: the circle lies on the plane and the strike rises from it
  up to the **spell level**, the plane plus the move's `rise` (2-4 blocks).
- **Covered** (sky origin): a body whose column (the column of its block position) holds a motion-blocking block or a
  fluid above the top of its box: the vanilla `MOTION_BLOCKING` heightmap there is higher than its head. Under a roof, a
  gate's lintel or a tree's leaves, or wholly under water. A slab, farmland or a path under its feet, or water to its
  waist, does not cover it.
- **Floor** (ground origin): where, in each column of the area, the ground circle is drawn and a ground bolt starts. A
  column open from the plane up to the spell level (a yard, a room under a roof, a pit, a shaft) has its floor on the
  plane; a column with a block in that span has it on the first block top above the plane with room for a body over it
  (a step, a crafting table), and where that top is at or above the level (a wall's top, a bank) the column is not
  drawn and nothing rises there. Never the column's top by the heightmap: a roof is not a floor (2.2, 7.3).
- **Above the level** (ground origin): a body whose feet stand at or above the spell level. A body that is not on the
  ground counts as standing on the first surface below its feet, unless it is flying, gliding, hovering or levitating
  (then its feet count): no jump, hop, leap or knock-up lifts a body above the level, whatever its height (Jump Boost
  II lifts feet 2.52 and a leaper hero's jump 3.5; B5, 5.4); standing on something does. **Exposed**: neither covered
  (sky) nor above the level (ground).
- **Volley**: the bolts of a `storm` that land together. **Aimed bolt**: one that follows an exposed enemy's mark and
  strikes it where it stands when it lands. **Pattern bolt**: one that lands on a fixed mark laid on a pattern that
  covers the area.
- **Called**: a volley is called when its marks appear (`delay` before it lands); an expanse is called when its final
  tell starts (the wind-up's end, `delay` before it lands). What is called lands after any stop but death (B3), so a
  defence must stop the move before the first call.
- **Time to first damage**: from the start of the wind-up (the circle's first light) to the moment the first hit can
  land.
- **Dodge**: what a receiver does to take nothing: get covered (sky), get above the level (ground), step off a fixed
  mark or leave the area (B5). A **hop** (a jump timed to a wave's front) is the dodge of the `wave` form only, a
  different thing from the ground origin's height (2.1).
- **Fighting**: in melee with an enemy (within 3.5 blocks of one it attacks), or an archer shooting a target it sees.
  The cover reaction (8.9) uses it the same way for every faction NPC.
- **The magic circle**: the drawn warning of a tier move (7.3), one mesh drawn from the area's payload; **the caster's
  mark**: a small circle under the caster's feet and a thread of light from it to the big circle (B3).

### 0.6 The lost draft's pitfalls, and where this draft answers them

| # | Pitfall (the lost draft's critics) | Answer |
|---|---|---|
| P1 | Rain priced as count/3 impacts cut 48 bolts to a sliver, with only an ADJUSTED report | B7, 8.3, 13.3 |
| P2 | Volleys had no schedule (`MovePlan` spreads rain impacts one a tick) | 4.3, 8.5 |
| P3 | "No option turns the warning off" was false | B4 |
| P4 | Impacts landing after the hero's death broke "the hero is present" | B3 |
| P5 | The caster's place disagreed between the rules and the counterplay | B3, B6 |
| P6 | The only shelter from an inward wave was a hop | 2.1, B5 |
| P7 | No measure of how often base strikes happen | B8, 9.4 |
| P8 | Who fires a strike before the AI can | B13 |
| P9 | Two base strikes could land in one raid | B8, 5.5, 9.4 |
| P10 | Hops, walking off marks, four archers and rods each voided the move | B6, B7, 4.4, 5.7 |
| P11 | "Rods attract hero bolts" voided the storm for players who build rods | 4.5 |

In one line each: a storm is priced as one bolt per receiver per volley, and the test asserts 12 a bolt (P1); a volley
is one plan hit whose bolts land together (P2); B4 lists what each option removes, and the magic circle is drawn
whatever the options say (P3); death clears every mark and bolt, as today's code does (P4); the caster stands on the
ground within its cast range of an aim it sees, checked every tick, and B6 gives what stops it inside the walls and
outside (P5); every damaging tier move names a sky or ground origin whose dodge is a roof or height, and the wave, the
one form whose dodge is a hop, is not built at the yard or base tier yet (P6); a launch log line feeds strikes per day
in `tools/sim.py` (P7); the operator command fires strikes until the selector task (P8); P9 is reopened by L4, the
lead's choice after answer 3: the per-base lock is dropped, two strikes on one base in a day are allowed, counted and
priced, and 5.5 measures them (P9); aimed bolts follow their mark, the base channel breaks at 65% with the guards sent
at the caster, what is already called lands, and 5.7 says what a strike achieves (P10); vanilla rods divert only natural
storms and hero bolts are not vanilla bolts (P11).

The minor findings are answered where they arise: knockback from the move's own origin (8.6), zones and novas at scale
(6.2, 8.5), the per-use summon counts (6.3), `look` keys (4.6, 7.1), the `OUT_OF_RANGE` interrupt (B3), the playback
clamp (2.4), a transient test radius in GameTests (13.2), decal heights (7.2), a client config (7.6), performance
instruments (9.3), task order (12), the owner's decisions not reopened (0.4) and the lead's reading attributed to the
lead (0.1, 10.2, 14).

## 1. Today's limits

Every limit on a move's size, count, effects and kit, what it is for, and what this design does with it. **For**:
P performance, F fairness, R readability, D the hard defence (HANDOFF item 14, which item 24's last bullet ended on
2026-12-10, so a D limit now stands on its other reasons or goes with the build order of B13), T terrain. **Here**:
"kept" (for today's tiers and the made heroes), "tier" (a yard or base move has its own value, section 2), or a
section. Paths are under S, shortened:
`Catalogue` is `logic/hero/HeroCatalogue.java`, `Balance` `logic/hero/HeroBalance.java`, `Combat`
`hero/HeroCombat.java`.

### 1.1 Size and count

| Limit | Today | Where | For | Here |
|---|---|---|---|---|
| Receivers of one query | 16 nearest, cut before the shape | `HeroForms.java:38`, :103-108 | P | tier 64, 128 (2.3) |
| "Queries capped at radius 12" | prose only; no clamp in code | H2:1954; HeroForms.java:37 | P | doc fix (BM11) |
| Wave | radius 6-16, speed 6-12, waves 1-3 | Catalogue:1209-1210 | R, P | kept; tier wave not built yet (2.1) |
| Rain | range 24, count 3-12, radius 3-8, delay 0.75-1 | Catalogue:1212-1214 | R, P | kept; `storm` (4) |
| Nova, zone, allies | radius 2-8, 2-6, 4-12 | Catalogue:794-800 | R | kept; tier `zone` (6.2) |
| Effect and passive radius | 2-12 | Catalogue:170-171, :223 | R | kept |
| Rain schedule | at most one impact a tick | `MovePlan.java:164-167` | - | kept; volleys (4.3) |
| Rain placement | round the target; ground +2..-4 | Combat:1885-1907 | - | kept; heightmap (4.2) |
| Zones a hero | 2; a new one ends the oldest | Combat:108, :1187-1193 | P | kept (6.2) |
| Summons | per use 3/2/1; alive 3 a hero, 12 a faction | Catalogue:204; `SummonRules.java`:15-28 | P, F | 6 (6.3) |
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
| Channel | 5-30% of max health | Catalogue:1608; MoveTiming:162 | F | base 30-80% (B6) |
| Ultimate wind-up | never staggered | H2:1119-1120; Combat:758-761 | R | kept |

### 1.3 Warning, look and AI

| Limit | Today | Where | For | Here |
|---|---|---|---|---|
| Decals | 12 pieces a hero; to players within 32 of it | `Decals.java:31`; Telegraphs:40 | P, R | tier (7.2) |
| "48 decals a level" | prose only; its test name does not exist either | H2:1955 | - | doc fix |
| Decal height | one per shape, from its centre | Telegraphs:181-200 | - | tier per piece |
| Boss bars | 3, within 32 of the hero | `BossRules.java:967-969` | R | kept |
| Warning cues | area 24 blocks, ultimate 48 | `hero_sfx.json`:1834-1906 | R | tier gathering sound, 96 (7.4) |
| Particles | unforced, seen within 32 | MC `ServerLevel.java:1277-1289` | P | tier payload (7.1) |
| `look.lightning` | ultimates; one vanilla bolt at the target | Combat:1779-1787 | - | kept (4.6) |
| Knockback | away from the hero | `HeroEffects.java:401-422` | - | tier origin (8.6) |
| Selector | target in sight and reach; 16 within 16 | `MoveSelector.java:572-577` | F | gated until BM12 (B13) |
| Raids | heroes not drafted | `HeroRaid.java:44-46` | D | kept; task L4 drafts them (10.2) |
| War power | health and level; heroes at most 1.5x soldiers | `HeroRules.java:519`, :535 | D | plan term (10) |
| Kit size | 12 moves, 3 states, 3 phases, strings of 4 | Catalogue:1072-1075 | R | kept (6.1) |

`HeroForms` and `Telegraphs` (`HeroTelegraphs.java`) are in `hero/`; `MoveSelector`, `MoveTiming`, `MovePlan`,
`Decals`, `UseLedger`, `BossRules`, `HeroRules` and `HeroDef` are in `logic/hero/`. The real decal test is
`telegraphDecalsGrowAndClean` (`gametest/HeroBossGameTests.java:664`). The cue ranges are read from
`src/main/resources/assets/factionclash/sounds/hero_sfx.json` (area and heavy 24, light 16, ultimate 48, all in the
Hostile category). The rows marked "doc fix" are reported to the lead (15.2); this round edits only this file.

## 2. Scale tiers

### 2.1 The four tiers

| Tier | Reach | Forms | Who may author it | Since |
|---|---|---|---|---|
| personal | up to 8 round the hero or its target | every form of today | any move | today |
| squad | radius up to 16, range up to 24 | every form of today | any move | today |
| yard | a circle of 17-20 round the hero | zone, storm, expanse | any skill or ultimate, any rarity | new |
| base | a disc of 35 round a seen aim within 24 (2.2) | zone, storm, expanse | an epic or legendary ultimate | new |

- **Authored, never inferred.** A move is yard or base only when its file says `"tier": "yard"` or `"tier": "base"`.
  Without the key, every range of section 1 holds as today, so no made hero changes.
- **The new forms.** `storm` (volleys of bolts over an area, section 4) and `expanse` (one hit over the whole area,
  section 5) exist only at the yard and base tiers. `zone` gets tier ranges.
- **"Ultimate"** means the `ultimate` or the `awakened` ultimate. A hero has at most one base move and at most two yard
  moves (6.1).
- **Only a base move is aimed; a yard circle stays round its caster, at most 20** (PROPOSED; fixed properties of the
  yard tier, the same whatever the targets do). A yard circle of 20 covers 52% of a settlement's walls box from the
  plaza, 39-46% from mid-yard, 27% from a gate, 25% from against the wall outside and 20% from 4 blocks out; one of 17
  covers 38% from the plaza (`tools/bigmoves/overlap.py` part E, a count of the box's 2401 block centres; a circle of 24
  from the plaza would cover 75%). So the base tier keeps what no yard move has: the whole of a base in one move, aimed
  at its centre; a strike on a base from outside its walls (62-64% of it, aimed at the wall's foot, 2.2); and a cap of
  60 a receiver against 45 (2.5). It does not keep the most damage per fight: a yard skill at its 30 s floor may deal a
  receiver up to 4 x 24 = 96 over a 120 s fight, a base move 60 once a day (`numbers.py` part E). Damage per fight was
  never the base tier's meaning: today's squad-tier area skills already outdo both, since a skill at its slot cap of 16
  a receiver (HeroCatalogue.java:1012) has a cooldown floor of 2 + 24 / 2 = 14 s at a weight of 16 x `AREA_WEIGHT` 1.5
  (HeroBalance.java:228; HeroCatalogue.java:1020) and may land 9 times in 120 s, 144 a receiver. A yard skill is a fight
  move used again and again over part of a base; the base move is one strike over all of it, and the cap of 20 does not
  change that. The draft's quarter rule (a yard move refused over more than a quarter of a base) is removed: it refused
  a move because its targets stood in their base (L7, 15.3).
- **Tier waves are not built yet.** A ground wave's front passes through house walls (FormGeometry.java:290-294 tests
  only `onGround` and height; `HeroForms.near` has no line-of-sight test, HeroForms.java:103-108) and would be starved
  by today's 16-nearest cut (8.4). A tier wave needs its front routed through the area query first (task BM13a); until
  that lands, `wave` has no yard or base tier (`TIER_RULE`: "not built yet"). Once built, its dodge is the hop, as
  today's wave's is, whether or not NPCs can jump yet: the NPC jump reaction (BM13b) is a task that makes NPCs as able
  as players, never a condition (L7). The hop is the wave's own dodge, never the ground origin's (B5).
- **Lairs are struck like any ground.** A base move may be aimed at a lair's ground. Its monsters have no cover reaction
  yet (vanilla zombies and skeletons, S/campaign/LairRuntime.java:396-397) and stand in the open; that is not a reason
  to refuse the strike (L7). Task BM15 gives them a shelter rule (into the hall or the nests) as a capability, and a
  lair's own heroes may carry base moves (10.4).
- **Artifacts never carry a tier.** An artifact's active is a move (`ARTIFACTS.md`:432-445); the artifact reader refuses
  `tier`, `storm` and `expanse` on one (PART LEFT OUT). A kit mod never raises a tier and never takes a tier move past
  its tier's ranges (`ARTIFACTS.md`:1592-1593: a mod never changes a move's class, wind-up or telegraph).
- **Who gets them** (the lead's choice, L6; the owner left it to the lead): base moves only as an epic or legendary
  hero's ultimate, at most two base-tier heroes in each batch of `ROSTER_PLAN.md` (PROPOSED, measured by the roster
  check of task BM10); yard moves for any hero. Which heroes exactly is chosen at each batch's kit design. This, the
  rarity and the day cooldown (B8) are what keep base moves rare.

### 2.2 The aimed disc

The base area is a disc, fixed when the wind-up starts, round the aim point the hero chooses (the owner's answer 1; L1,
L2):

- **The aim point** is the top face of a block the hero sees: a ray from its eyes to the face's centre, clipped as
  vanilla clips a sight line (`level.clip` with `ClipContext.Block.COLLIDER` and `Fluid.NONE`, MC
  `world/level/BlockGetter.java:65-77`), hits that block on its UP face. Glass and panes block it, as they block archers
  and the alarm: `LivingEntity.hasLineOfSight` is the same COLLIDER clip, eye to eye (MC
  `world/entity/LivingEntity.java:2969-2977`). The aim lies within the cast range, 24 blocks measured flat from the
  hero's feet to the aim column (PROPOSED, B3), on a base, a lair's ground or open ground: the hero chooses. Sight is
  checked at the start, the range every tick (B3). No enemy need be in sight: a hero may cast on enemies it sees or on
  a base or lair its faction knows of, always at a surface it sees (B9, 8.8, 8.10; the lead's choice in the critique).
- **The disc** has radius 35 round the aim column's centre (PROPOSED, L1). Aimed at a settlement's centre it holds the
  whole walls box, the walls included (49 x 49 blocks, its outer corners 34.65 from the centre; half 24,
  S/structure/BaseLayout.java:29): the owner's "entire area of a base". A lair's ground, a circle of 28
  (`LairRules.GROUND`, S/logic/campaign/LairRules.java:289), fits inside it for any aim within 7 of the lair's centre.
- **The plane** is the aim surface's height. For a ground-origin move it is never more than 1 block above the surface
  the caster stands on: the ground circle lies on the ground the caster stands on, and a roof is not ground (L3), so a
  hero in a yard who aims at a roof lays its circle at the yard's level. That is a fixed property of the ground origin,
  the same whatever the targets do (15.3). The area runs from 12 blocks
  under the plane to 17 above it, the box of today's alarm (FactionDirector.java:474-478: inflated by 12 and capped at
  the centre + 1 + `ALARM_UP` 16). A body above it, a flyer high over the walls among them, is not in the area; nor is
  one more than 12 under the plane. Measured by `BigMoveArea`'s unit tests.
- **Why 35, and not 28** (`tools/bigmoves/overlap.py` part B: the share of the walls box's 2401 block centres inside a
  disc, by how far its aim is from the box's centre, along an axis and diagonally):

| Disc radius | at the centre | 5 off | 10 off | 15 off | on the wall line (24 off) |
|---|---|---|---|---|---|
| 28: the base's own area | 92% | 87-88% | 76-78% | 65-68% | 45-50% |
| 30 | 97% | 93% | 83% | 71-73% | 50-55% |
| 35 | 100% | 99% | 95-96% | 85-88% | 64-66% |

  The owner's answer asks for "an area that is the average size of a base". A disc of a base's own area (radius 27.65
  for the 49 x 49 box) leaves 196 block cells (8.2%) out at the centre, all in the four corners, the corner cell 5.9
  past its edge: it misses the corners of the base it is aimed at, so it fails the owner's first example. 35 is the
  smallest whole radius that holds the box's corners (the lead's choice, L1; question 6 asks the owner). "The entire
  base" holds while the aim is within 1.45 blocks of the centre along an axis, or 1.05 diagonally, counting cell
  centres; counting bodies by any part of their box, as the area test does (0.5), a body in the yard's far corner is
  still caught with the aim 2.6 off, and one on the wall top's corner with it 1.8 off. So aiming at the centre block or
  a neighbour of it strikes the whole base.
- **Past the walls.** Aimed at a settlement's centre, the disc reaches 11 blocks past the wall line along each axis and
  0.35 past the corners: 1452 of its 3853 cells (38%) lie outside the walls box, 824 of them in the forced work belt (x
  -58 to +78, z ±25; BaseLayout.java:41, S/campaign/BaseBuilder.java:109-114) and 628 beyond z ±25. It covers the east
  landing (BaseBuilder.java:56-57) and 45% of the west grove pad (:52-54) (`overlap.py` part D). Whoever stands there is
  in the area like anyone else: the owner sized the area, not the walls.
- **Loaded ground.** With `keepFactionAreasLoaded` on (S/config/FCConfig.java:107-108, read at
  S/util/ChunkLoading.java:62), a settlement's chunks are forced with region tickets of distance 2 (NF
  `net/neoforged/neoforge/common/world/chunk/ForcedChunkManager.java:119`), level 33 - 2 = 31, entity-ticking (MC
  `server/level/DistanceManager.java:194-195`; `ChunkMap.java:115`), and chunks are loaded up to level 33, two chunks
  farther (MC `server/level/ChunkLevel.java:10-12`). So from a settlement's centre, at any chunk alignment, the ground
  is entity-ticking at least to z ±25 and x -58 to +78 and loaded at least to z ±57 and x -90 to +110 (`overlap.py` part
  D): a disc aimed within 22 of a settlement's centre lies wholly on loaded ground, and reading a block above a receiver
  there loads nothing. A traveller's ticket keeps the ground loaded within 48 of it (Chebyshev; 64 with a ticket of
  radius 2, in flight); a disc aimed 24 from a hero away from home reaches 59 from it, so its far side may be unloaded,
  and B14 drops what lies there.
- **The open field.** Aimed away from any base the disc is the same, on whatever ground is there: a fight in the field,
  a raiding party on its approach, a player's build. Nothing is refused near a base: a disc that covers part of a base
  strikes that part.
- **Sloped ground.** The plane is flat. For a sky strike a receiver anywhere in the area's height is hit unless covered.
  For a ground strike, ground that rises to the spell level or above is out of the strike's reach (whoever stands there
  is above the level), and ground below the plane is in it down to 12 under the plane: a cellar, a mine shaft or a
  valley under the circle is no shelter, since the strike comes up through the ground; only height is (the owner's
  answer 2). The circle is drawn, and a ground bolt starts, on each column's floor (0.5): the plane where the column
  is open up to the level (a yard, a room under a roof, a pit), else the first block top a body can stand on; a column
  whose floor is at or above the level (a wall, a bank) is not drawn. A roof is never the floor: under a roof the circle
  lies on the room's floor, hidden from above by the roof, as everyone under that roof is struck (5.3).

### 2.3 Receivers at scale

- **Who**: every enemy (`HeroForms.enemy`, unchanged) inside the area, tested against the shape and the move's origin
  rule first, cut afterwards (`HeroForms.inArea`, 8.4). Today's query cuts to the 16 nearest before the shape test
  (HeroForms.java:103-108); every tier form, a tier zone's allies included, uses the new query instead (8.5).
- **Ceiling** (PROPOSED): 64 a storm volley (its bolts are at most 64 anyway) and 128 an expanse hit or a zone pulse.
  Over it, those nearest the area's centre come first; a storm's next volley starts with the ones left out. Measured by
  the performance smoke (9.5): E1 over 100 dummies, and E2 over 130 to reach the ceiling of 128. A settlement holds at
  most 30 people by its beds (study), plus raiders, so the ceiling is a guard, not a cap anyone meets in a campaign.
- **A flat ledger, no crowd rule.** Each receiver's total is held by the use's ledger (S/logic/hero/UseLedger.java:
  46-70), the same for everyone. A crowd-dependent soft cap (each of n receivers takes amount x sqrt(16 / n)) was
  considered and not taken: it makes what one receiver takes depend on how many others stand in the open, which no one
  can read.

### 2.4 Wind-up, tell and timing

| Tier | Least wind-up | Least recovery | Least time to first damage | Channel | Stance |
|---|---|---|---|---|---|
| yard | 3.0 s | 1.5 s | 8.0 s | optional, 5-30% | on the ground, inside its circle |
| base | 6.0 s | 3.0 s | 8.0 s | required, 30-80% (65) | on the ground, within 24 of an aim it sees |

- **On top of the class.** The least wind-up is the larger of the class's and the tier's; a shorter one is raised with
  `FRAMES_RAISED` naming the tier, as today (HeroBalance.java:761-776). A damaging tier move whose wind-up and first
  `delay` add up to less than 8.0 s has its wind-up raised the same way, with the same report. All numbers PROPOSED.
- **Frames for tier moves**: wind-up 0-10 s, active 0-12 s, recovery 0-6 s (today 0-4, 0-6, 0-4, HeroCatalogue.java:
  1604-1605).
- **The 30 s plan.** A tier move's wind-up, active part and recovery add up to at most 15 s, so it still fits
  `MovePlan.MAX_TICKS` 600 (MovePlan.java:45) at the slowest playback, 0.5 (`MoveTiming.playback`,
  MoveTiming.java:94-104). Over 15 s the reader reports `TIER_RULE` and shortens the active part.
- **Never faster than written.** Today a hasted hero plays a move faster, at a playback of up to 2.0
  (`HeroActions.MAX_SPEED`, S/logic/hero/HeroActions.java:27-28; `MoveTiming.clamp`, MoveTiming.java:64-69), down to its
  class minimum (`MoveTiming.playback` and `scale`, :94-104, :117-135): an ultimate's 7.0 s wind-up could shrink to 3.5
  s. A tier move's playback is held at 1.0 at most (slower, under Slowness, stays allowed), so its time to first damage
  is never under what the file says, and the circle's countdown (7.3) always matches it.
- **The clip cannot shorten it.** Today a move's frames come from its clip's timing file when there is one
  (`HeroCombat.timingFor`, HeroCombat.java:441-463). For a tier move the runtime keeps the longer of the file's and the
  clip's wind-up, and `herogen`'s check (BM8) reports a tier clip whose wind-up differs from the file. A tier move's
  authored `frames` are a floor that `herogen` builds the clip to, the one exception to H2 12.7's rule that `frames` are
  authored only with `animations.source: manual` (H2:2074; a change for the lead, 15.2).
- **Why 8 seconds.** 8.0 s is the tier's fixed least time from the circle's first light to the first damage: eight rings
  of the circle and 8 s of the gathering sound (7.3, 7.4). It is the same whatever the targets do: no rule raises
  it because a body is far from cover, a disc is wide or a ground strike has no reachable height (L7). The base
  wind-up's 6.0 s leaves a storm its mark delay and an expanse its final tell inside those 8 s. The number came from the
  first draft's shelter walk, kept here as what 8 s lets a body do, not as a rule: a starting settlement's worst open
  yard cell is 24.1 blocks from cover, the median 10.4 and 90% within 17.7 (`tools/bigmoves/leave.py` part A); at a walk
  of 4.3 blocks a second the worst takes 5.6 s, with 1.0 s to react and 1.4 s for doors and crowding 8.0 s; at a sprint
  (5.6 a second, 8.9) 1.0 + 4.3 = 5.3 s. Leaving the disc of 35 in the open from its centre at a sprint takes 1.0 + 35
  / 5.6 = 7.2 s (`numbers.py` part C); from a settlement's yard, out through the gates, leaving a disc aimed at the
  centre takes a median 6.7 s and 9.7 s at worst, and 19% of the yard is not out by 8.0 s (`leave.py` part D);
  pillaring 3 blocks up takes 2.5 s (`leave.py` part C, 5.4).
- **How the walk was measured** (`leave.py`, rerun by BM0): a grid of the walls box's inner cells (Chebyshev at most
  23), with the five starting buildings' footprints (BaseLayout.java:134-315: x -6..6 and -21..-12 and 12..21 at z
  -21..-13; x -21..-13 and 13..21 at z 12..20) and the fenced pen (x -20..-10, z 3..9, its gap at (-15, 3)) blocked; a
  shortest path over the 8 neighbours (diagonals 1.41, no corner cutting) from every open cell to the nearest cover
  cell, the five door steps ((0,-12), (-16,-12), (16,-12), (-17,11), (17,11)) and the cells just inside the two gates
  ((±23, -1), (±23, 0)); leaving the box is the same search to the gate cells plus 1 block. Leaving the disc (part D)
  is the same search through the gates, out to 60 from the centre, to every cell whose centre is more than 35.3 from
  the aim (35 plus a body's half-width). The door positions are the model's reading of BaseLayout and are checked by
  BM0.
- **Why 3 seconds for a yard.** A yard move that damages, stuns, pushes or pulls still waits 8.0 s for its first hit,
  the same countdown. Its 3.0 s least wind-up, three times an area move's minimum, only shortens a move that harms no
  one, a heal field for instance, and the rest of the 8.0 s goes into a storm's `delay` or a field's wind-up.

Who is warned, by tier (the channels are in B4):

| Tier | The circle, the caster's mark and the marks | The gathering sound | NPCs that perceive it |
|---|---|---|---|
| yard | players in the area + 64 | to the payload's edge (the area + 64) | in it, or within 64 seeing the circle |
| base | players in the area + 64 | the same | the same; and the alarm of a base it covers |

Perception is continuous through the wind-up and the active part: a player or NPC that comes within reach later gets the
circle's current state and perceives the strike on entry (B1, 7.1). The sound's range is 96 for both tiers, with
vanilla's linear falloff from the circle's nearest point to the listener (7.4): a sky circle's sound is still -10.6 dB
at the payload's edge, where at 64 it would fall silent about 5 blocks before it (`tools/bigmoves/falloff.py`).
Nobody past the payload's edge hears it, since each client plays it from the payload. Any base whose walls box the
disc covers in part rings its alarm for its own people (B4).

### 2.5 Cost and damage shape

| Tier | Per receiver per use (level 1) | One hit | An ultimate | A skill |
|---|---|---|---|---|
| yard | the slot cap x 1.5: skill 24, ultimate 45 | at most 40 | 100 energy; gap at least 45 s | cooldown 30-180 s |
| base | ultimate cap x 2: 60 damage, 48 over time, 28 heal, 24 shield; stun 3 s | at most 40 | see below | none |

- **Base cost**: 100 energy, spent at the start as for any ultimate (HeroCombat.java:504-505); at least 120 s after the
  hero's last ultimate; one base move per hero in any 24000 ticks (the day cooldown, B8). There is no limit per struck
  base (B8, L4).
- **The caps** are today's level-1 slot caps (HeroCatalogue.java:1012-1013) times the factor; a stun is not multiplied,
  so it stays at the ultimate's 3 s. They grow with the caster's ability power as every cap does (UseLedger.java:46-70),
  so the level rows of 10.1 stay under them.
- **The tier factor** (1.5 or 2) replaces the zone and combo factors for a tier move, at load and in the runtime ledger
  (8.3). `heroes.maxHit` (40) and the 12% cap on a hero hold for every hit.
- **Falloff** (optional `falloff`: `{ "from": "centre" | "edge", "floor": 40-100 }`): strength falls in a straight line
  to the floor at the far side. The floor is at least 40% (PROPOSED) so no part of "the entire area" is nearly safe.
  Measured by GameTest 14 with dummies at the centre, half-way and the edge. None of section 11's examples uses it.
- **Terrain and fire**: as B10. Storm and expanse are not explosive forms; `explosive` is refused at the base tier, and
  a yard zone keeps H2 6.18's zone rule and its own-side test.
- **Recharge never shortens a tier.** An artifact's recharge and `cooldown_cut` (`ARTIFACTS.md`:299, :555) never shorten
  a tier move's gap (45 or 120 s), the day cooldown or a yard skill's 30 s floor (a change for the lead to write into
  `ARTIFACTS.md` 4.4, 15.2).

### 2.6 Budgets and the picture

| Tier | Server (the move's own time) | Client (effects only) | Network |
|---|---|---|---|
| yard | at most 0.5 ms on its busiest tick | at most 1 ms a frame | one payload a phase |
| base | at most 2 ms on a volley tick, 0.1 ms on others | at most 3 ms a frame | at most 2 KB a volley a player |

All PROPOSED and measured as section 9 says. The picture for the owner
(`docs/heroes-v2/previews/big_moves/tiers_plan.png`, drawn by `python3 -I tools/bigmoves/tiers_plan.py OUT.png`) draws
the tiers over a starting settlement at true scale: the personal and squad circles and a yard circle of 20 round a hero
in the plaza (52% of the walls box); a base disc of 35 aimed at the centre by a hero in the south yard, with its cast
range of 24 and its thread of light (the whole base); the same disc aimed at the north wall's foot by a hero outside the
shut wall (64%, the most a hero outside a shut wall sees to aim at); a disc aimed in the open field east of the base by
a hero there; the five roofed buildings, the worst yard cell's walk to cover, the forced and loaded edges, and a lair's
ground beside it. The magic circle's own sketches are in 7.3.

### 2.7 Every proposed number, and how it is measured

Every number of this design that is not today's code is PROPOSED. This table gathers them with what measures each; the
GameTests are 13.2's, the unit tests 13.1's, "campaign" is BM9's run with `sim.py`'s big-move lines (9.4), and the
scripts are `tools/bigmoves/` (15.2).

| Number | Value | Measured by |
|---|---|---|
| Yard circle, round its caster | 17-20 | `overlap.py` E; unit tests; GameTest 2 |
| Base disc; cast range | 35; 24 flat, to a seen aim | `overlap.py` B-D, `sight.py`, `numbers.py` B-C; GameTest 17 |
| Area height; ground plane | plane -12 to +17; at most 1 over the caster's ground | unit tests |
| Ground origin: rise | 2-4 (E6: 3) | `leave.py` C; GameTest 20 |
| Ground floor of a column | the plane where open to the level, else the first standing top | unit tests; BM5 |
| Above the level in the air | at the surface below the feet, unless flying, gliding, hovering | unit tests (no jump) |
| Out of range or airborne before `OUT_OF_RANGE` | 10 ticks | GameTest 4 (a 1-block knock-up does not end the move) |
| Caster's stance | at most 1 block above ground an enemy can stand on | GameTest 4 |
| Least wind-up, recovery | yard 3.0, 1.5 s; base 6.0, 3.0 s | GameTest 3 |
| Least time to first damage | 8.0 s, fixed | GameTest 3; the circle's count (BM5) |
| NPC reaction; cover pace | 1.0 s; 1.3 (a sprint) | GameTests 3, 8 |
| Tier frames; total | 0-10, 0-12, 0-6 s; 15 s | unit tests (the plan fits 600 ticks at 0.5) |
| Caps | yard x1.5; base x2; stun 3 s | unit tests; deaths per landed strike (campaign) |
| Gaps; yard skill cooldown | 45 s, 120 s; 30-180 s | unit tests; launches per hero per day (campaign) |
| Base channel | 30-80%, default 65% | GameTest 5 against B6's tables |
| Falloff floor | 40% | GameTest 14 |
| Receivers a volley; a hit or pulse | 64; 128 | GameTest 15 (the smoke) |
| Storm fields | volleys 1-8; count 1-64; interval 0.5-3; radius 1-3; delay 0.75-2 and at most interval | unit tests |
| Expanse delay; tier zone | 1-3 s; duration 4-30, interval 1-4 s | unit tests; GameTest 2 |
| Payload; marks; NPC perception | area + 64; + 32; in the area or + 64 seeing it | GameTest 12 (who receives what), 8 |
| NPC sight test of the circle | one an NPC a second | the smoke (9.5); GameTest 8 |
| A tier move's speech | at its first hit, never at its start | GameTest 12 |
| Sound range | 96 for both tiers, from the circle's nearest point | `falloff.py`; the owner's play session |
| Sky circle height | plane + 24 | `visibility.py`; seen inside and outside, day and night (BM5) |
| Circle contrast | 3:1 or better on snow, sand and day sky | `magic_circle.py` readability; BM5 screenshots |
| Gathering sound | no 1 s beat; rises 10-14 dB; heroes θ apart (7.4) | `gather_sound.py`; the owner's listening |
| Thunder cracks a volley | 6 | the cue scheduler's unit test; F3's sound count (9.2); the owner's listening |
| Gate-post share (a model) | each guard at a given gate's post with odds 1/5 | `numbers.py` F; GameTest 5 on posts |
| Late arrival of the payload | within 2 s | GameTest 12 |
| Detail distances (7.5) | 48, 96 from the circle | the 1/16/64 extension (7.7) |
| Summons a use; alive; gap | wolf 6, snow golem 4, iron 1; 6 a hero; lifetime or 2 x weight | GameTest 13; unit tests |
| Day cooldown | 1 base move a hero in 24000 ticks | GameTest 6; strikes per day (campaign) |
| A refused start's wait | 30 s | GameTest 11 |
| Kit and roster | 1 base move, 2 yard moves; 2 base heroes a batch | the roster check (BM10) |
| What a landed strike achieves | 5.7's measures | the campaign's launch lines (9.4) |
| Plan term | from 10.3's model; `war.bigMoveWeight` 25% to start | repeated operator raids, then the campaign (10.3) |
| Budgets | 2.6 | the smoke (9.5), the 1/16/64 extension (7.7), the scaling leg (9.6) |

## 3. Rules for big moves

Each rule holds for every yard and base move; the reader, the balance or the runtime enforces it, as each says.

### B1. Equal treatment

- Every receiver, player, NPC or hero, is hit by the same test: the area, the origin's test (covered or above the level,
  0.5), the aimed-bolt order (the longest since it was last struck first, then the nearest to the area's centre), the
  ledger. Nothing reads whether a receiver is a player.
- **Perception**, continuous through the wind-up and the active part. An NPC perceives a big move as a player would:
  when it stands in the area, or when it stands within the area + 64 (the payload's reach, so as far as a player
  sees it) and has a line of sight from its eyes to the circle's nearest point (the sky circle's rim overhead, or the
  ground circle's nearest edge; the COLLIDER clip of 2.2, one test an NPC a second, PROPOSED), at the start or when it
  comes in later. An enemy of the caster (an NPC the move can hit, B2) that perceives it from outside the area and is
  not fighting keeps out of the area until the move ends, as a player who sees the circle would: a path that would
  enter it waits at its edge (8.9). The caster's own side ignores the circle, since nothing in it can hit them. The
  base's alarm also passes the move to its own people (B4). An NPC reacts 1.0 s after it perceives the move
  (PROPOSED: a player's reaction time; measured by GameTest 8). The cover reaction (8.9) moves it at a player's
  sprint, 1.3 times its walk, as `CivilianFleeGoal` already flees (S/combat/CivilianFleeGoal.java:109, :115). A player
  gets no help from AI; both read the same circle at the same moment.
- **Fighting is the same choice for both.** An NPC that is fighting (0.5) when the warning reaches it keeps fighting and
  stays exposed, as a player who keeps fighting does; defenders and raiders follow the same rule (8.9).
- **The same means of escape.** A player who carries blocks can pillar above a ground strike's level in 2.5 s; an NPC
  cannot yet (5.4). Task BM14 gives NPCs that climb as a player-like ability (8.9); until it lands the difference
  favours players, and no ground strike waits for it (L7).
- A factionless player is never a receiver: `HeroForms.enemy` asks `CombatRules.isEnemyPlayer` for a player
  (HeroForms.java:61-63; S/combat/CombatRules.java:80-86), which needs a faction hostile to the hero's
  (`Diplomacy.hostile` is false when either has none, S/campaign/Diplomacy.java:19-21), and returns before the target
  clause at :71. Creative and spectator players never are (H2 6.14 rule 6).

### B2. The own side

- The own-side check stays per receiver (HeroEffects.java:100-101): the caster's faction, its heroes and its summons are
  never hit, at any size. Bystanders (animals, villagers, golems, armour stands, display copies; HeroForms.java:48-51)
  are never hit, so no animal or villager is ever hurt or turned into anything (4.1).
- A hero may aim over its own base: only the enemies inside the disc are hit.
- No base move is explosive (B10); a yard explosive zone keeps 6.18's own-side test (H2:1517-1520), which the operator
  command also runs (8.8).

### B3. The hero is present

- **Where** (L2): on the ground, within the cast range of its aim point, 24 blocks measured flat from its feet to the
  aim column (PROPOSED), through the wind-up and the active part. It need not stand inside the disc: a hero in the field
  may aim at a base it sees (GameTest 17). A yard move's caster stands inside its own circle, which is centred where it
  stood at the start.
- **Why 24** (the study measured 24, 32, 48 and 64; `sight.py`, `leave.py` part B, `numbers.py` parts B, C and F): 24
  is today's longest range (the squad tier's, 2.1). From inside the walls, 1308 of a starting settlement's 1719 open
  yard cells (76%) see the centre's top within 24, against 79% within 32, so the range costs an inside caster almost
  nothing. Outside, a hero on flat ground sees no yard cell over a shut wall at any distance; with a gate open it sees
  along the road axis, and at 24 the most it can aim at falls with how far out it stands: 100% of the walls box from
  the gateway, 99.5% from 4 out, 97% from 8 out, 91% from 12, 82% from 16 and 66% from 24 (`sight.py`, the standoff,
  counting the box's cell centres), where at 48 a caster 24 out still aims at the centre and strikes all of it. So at
  24 a whole-base strike from outside needs a caster in or just outside an open gateway; farther out it pays in
  coverage, not in counterplay, since from 8 out almost no garrison stops it, and in the gateway only guards that happen
  to be at that gate's post do (B6). A defending hero striking raiders in the field from its gateway can still be
  stopped by a party of eight at 24 (one volley of E1 lands), by none at 48. The lead's first figure was 48 (L2); after
  the critique the lead keeps 24, for that reason: coverage falls with distance at 24 and does not at 48 (15.3). The
  counterplay against a caster outside the walls stays weak, and under L7 that is not a defect (the lead's call).
- **What no range fixes**: a hero outside a shut wall can aim only at the wall's foot (the disc then covers 62-64% of
  the base, 2.2), with or without an enemy in sight (8.8), standing up to 24 out, about 60 blocks' walk from the
  nearest gate post: a garrison's first arrows fly at about 10 s at the earliest, and no garrison breaks the channel
  before 14 s (B6). That is a property of 5-high walls with no wall walk: archers inside see nothing outside. It
  stays; roofs are the counterplay for a sky strike that covers at most two thirds of a base, and a wall walk is a
  defender-side build for the lead to weigh (15.2).
- **Stance**: on the ground through the wind-up and the active part, at most 1 block above a cell an enemy on foot can
  stand on (the perch rule of `BOSS_HEROES.md`:1969-1972: an NPC's melee reaches about 2 blocks up), so never on a roof
  (4 above the yard, BaseLayout.java:280-291) or on the wall. MW 5.1 rule 15's allowance for winding up a telegraphed
  move on ground no enemy can reach (MW:727-735), rule 5's aerial rain and rule 6's reach exemption (MW:700-706) do not
  apply to tier moves (changes to MW, 15.2). A knock-up of at most 1 block (H2 6.14 rule 2) is not leaving the ground.
- **The caster's mark.** While it casts, the hero has a small circle of radius 1.6 under its feet and a thread of light
  from its chest to the big circle's centre, arching over walls for a ground circle (7.3). Both follow it and last as
  long as the cast. Whoever perceives the circle sees the thread and so learns where the caster stands, players and NPCs
  alike (B6, 8.9).
- **When checked**: at the start (no start, or the command says why: the aim unseen, out of range, unloaded), every tick
  of the wind-up and the active part, and at each call. Sight is checked at the start only; the aim never moves. Farther
  than the cast range from the aim (a yard caster: out of its circle), above the stance, or airborne by its own
  take-off, for more than 10 ticks: a new interrupt, `OUT_OF_RANGE`, ends the move (not `PRESENCE`, which already names
  the guard and court talents, S/logic/hero/WorkMastery.java:514).
- **Its own goals.** The hero's move goal sits under goals it inherits (lava escape at 0, creeper evade at 1,
  FactionNpc.java:181-185; `HeroAbilityGoal` at 2, HeroEntity.java:224, :233), and a goal that takes over stops the run
  (HeroAbilityGoal.java:50-52; HeroCombat.java:587-600). During a tier move's wind-up and active part the creeper evade
  is held off (the hero accepts the creeper, as a player channelling would); lava escape still wins and ends the move
  like an escape.
- **What ends**:

| Event | The wind-up | Not yet called | Already called | The circle and the caster's mark |
|---|---|---|---|---|
| Death | ends | never come | cleared; never land | the circle shatters at once |
| Stun, broken channel, `OUT_OF_RANGE`, escape | ends | never come | land on time | thread snaps, circle breaks after |
| Stagger (an ultimate: only after its wind-up) | ends | never come | land on time | as above |
| Knockback over 0.5: an ultimate or a `super_armor` move | goes on | go on | land | stay |
| Knockback over 0.5, yard skill wind-up, no `super_armor` | ends | never come | (none yet) | the circle shatters |
| A save and reload | lost | lost | lost | lost |

What is already called is at most one volley (`delay` is at most `interval`, 4.3) or an expanse's final tell, landing
within its `delay` (1.0 s in E1, 1.5 s in E2). Today's code already does the death row (`reset`,
HeroCombat.java:642-654; the wave ends at :1272, a rain impact at :1316-1320) and the interrupt row for rain impacts (an
interrupt ends the run, not what is in flight, HeroCombat.java:608-639). A knock-back does not stop an ultimate's or a
`super_armor` move's wind-up (HeroCombat.java:615; MoveTiming.java:169), and nothing staggers an ultimate's wind-up
(`HeroCombat.protectedFromStagger`, :758-761; H2:1119-1120). A base field ends at the caster's death (HeroZone discards
itself when its hero is dead or gone, S/hero/entity/HeroZone.java:84-86) and at `OUT_OF_RANGE` (new). Flights are not
saved today, so a strike cut by a save and reload is lost; its day cooldown stays spent only if something landed (B8).

### B4. The warning scales with size

| Channel | Reach | Turned off by |
|---|---|---|
| The hero's body, cast pose and the caster's mark | as far as the client draws them | nothing |
| The wind-up's length | everyone | nothing |
| The magic circle over or on the area | players the area payload reaches (the area + 64) | nothing |
| The gathering and its collapse, captioned | to the payload's edge (2.4) | `heroes.soundVolume` 0; Hostile slider |
| The marks of a storm's bolts | players within the area + 32 | `boss.telegraphDecals` |
| The alarm of a base the disc covers (its NPCs take cover) | the base's own people (B1) | nothing |
| Boss bar and darkening | within 32 of the hero, 3 bars | `boss.bossBars` |
| Thunder and the flash of a bolt | (they come with the hit) | not a warning |
| The hero's speech (its `line`), at the first hit | chat within 32 of the hero; a bubble 3 s | `heroes.dialogue` off |

- **No text before the first damage** (the owner's answer 4; L5; the lead's choice in the critique). No line on the
  action bar, in chat or on screen tells anyone of a strike before its first hit or pulse lands. Today's code speaks a
  move's `line` at its start, or else the slot's default line, "Now!" for an ultimate (S/hero/HeroCombat.java:517-524,
  S/logic/hero/HeroSpeech.java:68): chat to players within 32 and a text display over the hero's head for 3 s
  (FCConfig.java:258-268; `docs/heroes/HERO_FORMAT.md`:985-989). For a yard or base move that line is spoken when the
  first hit or pulse lands, and not at all if nothing lands (BM4b): flavour with the strike, never a countdown in
  text. From the move's start to that hit the caster sends no other text either: a line any other event raises in that
  span (its fight start, low health, a counter, an intro or a phase change; HeroEntity.java:1266, :1410;
  HeroCombat.java:1675; S/hero/HeroBoss.java:605, :948) is dropped, not queued, and the intro title a player would
  first get from that hero in that span (H2 6.13, `ClientboundSetTitleTextPacket`) waits for the hit. The hero's
  standing display, its boss bar's ultimate-ready mark and its name tag's energy (`heroes.showEnergy`,
  FCConfig.java:269-270), changes as the energy is spent, as for any ultimate: it is the hero's state, not a message
  sent for the strike (a doubt for the lead, 15.3). `heroes.dialogue` and `heroes.speechBubbles` still govern the
  speech. The alarm sends none either: the alarm code sends no message (S/campaign/FactionDirector.java:496-512); its
  `Messages.toFaction` calls (:418, :685, :696, :1244) are for retraining, expansion, construction and party launches,
  and the cover mode (8.9) adds none. The launch line goes to the server log only (B11).
- **The circle is the warning no option removes** (L5). It is one mesh drawn from the area payload, not a decal and not
  particles, so `boss.telegraphDecals`, a particle setting or a mod that caps particles never hides it; the
  render-distance fog does not hide it either (7.3). F1 hides the HUD, not the world, so it does not hide the circle.
- **With everything off.** With every server option off (S/config/FCConfig.java:305-312, :340-345) and every client
  slider down, three channels remain: the hero's body and mark, the wind-up's length and the magic circle. With all
  sound off, the circle alone still counts every second down (7.3).
- **The subtitle.** The gathering carries one caption ("Spell circle gathers"), its collapse another ("Spell circle
  breaks"): vanilla's subtitles, an accessibility setting the player turns on, not warning text. Vanilla tells the
  subtitle listeners once, when a sound starts, before the master volume is checked (MC
  `client/sounds/SoundEngine.java:355-365`), and drops a caption 3 s times the notification display time (0.5-10, MC
  `client/Options.java:353-362`) after its last refresh (`client/gui/components/SubtitleOverlay.java:61-66`). One long
  stream would lose its caption after 1.5-3 s, so the client refreshes it at the start and with each ring, once a
  second: a silent captioned sound that sets `canStartSilent` (7.4), merged into the same caption
  (SubtitleOverlay.java:120-133), with the streams' range of 96 (the critique, 15.4: a caption keeps the range of
  the play that created it). The streams themselves carry no caption. So the caption stays through the countdown
  with the Hostile or Master slider or `heroes.soundVolume` at 0, and when no streaming channel is free; a stop plays
  the break's caption the same way.
- **At night.** The circle is drawn full-bright and additive over a dark underlay, so it reads on a night sky and on
  bright snow by day (7.3: contrast 3.6-12.7 in the sketch); the marks are full-bright, as today's decals are (H2:1018;
  `HeroDecalRenderer`).
- **Thunder never counts as a warning.** It plays in the Weather category (MC `world/entity/LightningBolt.java:89-110`)
  and comes with the hit; the flash is hidden by the accessibility option "Hide Lightning Flashes" (study).
- **Not a timer for the world.** Nothing is told to factions or players far away: no public countdown (that would be
  knowledge nobody earned, B9).

### B5. The dodge is real

Every tier move that damages, stuns, pushes or pulls enemies names its origin with `origin` (8.1). Its least time to
first damage is the tier's fixed 8.0 s (2.4); nothing lengthens it to fit the time a dodge needs (L7).

- **`sky`**: a covered receiver takes nothing (0.5). In a starting settlement the worst open yard cell reaches cover in
  5.3 s at a sprint, with the reaction (2.4).
- **`ground`**: a receiver above the level takes nothing (0.5): its feet at or above the plane plus the move's `rise`
  (2-4 blocks). A roof does not shelter it; height does. A body that is not on the ground counts at the first surface
  below its feet unless it flies, glides, hovers or levitates (0.5), so no jump dodges, a plain hop (feet at most 1.25,
  `leave.py` part C) and one under Jump Boost II (2.52; MC `world/entity/LivingEntity.java:2114-2120`) alike: the dodge
  is height, never timing. What a settlement offers today is in 5.4: nothing reachable at a rise of 3.
- **Fixed marks**: a storm's pattern bolts land on marks shown `delay` before; stepping off dodges. A storm names its
  origin as every damaging tier move does (a property of its file, 8.2), so its marks add a dodge to the origin's.
- **Leaving the area** is always open, but a gate is not its edge: a disc of 35 aimed at a settlement's centre reaches
  11 blocks past the walls (2.2). In the open, from the disc's centre, 7.2 s at a sprint with the reaction. From the
  yard, out through the gates, a median of 32.1 blocks and 48.6 at worst, 6.7 s and 9.7 s, so 19% of the yard is not
  out by 8.0 s; from a disc aimed at a wall's foot, 7.8 s at worst (`leave.py` part D).
- **The hop** is the `wave` form's own dodge (feet in the air or more than 1.5 above the wave's ground,
  FormGeometry.java:290-294). No tier move uses it until tier waves are built (2.1); then it is allowed as it is.

Each example of section 11 states its dodge, the worst distance and the time, for a defender at home and for a raider in
an enemy yard, and GameTests 3 and 20 measure them.

### B6. Stopping the caster

- **A base move** is channelled: 30-80% of the caster's maximum health in damage, default 65%, over the wind-up and the
  active part, breaks it (the field `channel.interrupt` gets this tier range). A stun, `OUT_OF_RANGE`, an escape and
  death also stop it. Knockback does not (an ultimate's armour), nor a stagger in the wind-up (H2:1119-1120).
- **The deadline is the first call**: what is called lands anyway (B3), so the defence must break the channel by 7.0 s
  against E1 and 6.5 s against E2. Damage after that saves only what is not called yet.
- **Who goes at the caster** (8.9): today's alarm sees no one outside the walls unless a base NPC within 24 sees it (the
  alarm box is `HALF + 4` = 28, FactionDirector.java:476-477; noticing needs a line of sight within 24 or hearing within
  3, :622-640; heroes approaching outside the box, :646-661). The caster's mark is the new channel: every guard of a
  base the disc covers that perceives the circle sees the thread, learns where the caster stands, and is sent at it by
  the alarm, as every guard is sent at an intruder at the heart (FactionDirector.java:511); it does not take cover.
  Guards sent at a caster are not held by the melee leash of 56 while it casts (FactionNpc.java:315-317; a raider or a
  scout has none). An archer keeps the caster as its focus through the wind-up, as it keeps an airborne hero
  (NpcRangedAttackGoal.java:41-45). Every other NPC takes cover. A defence that fails to break the channel is struck
  where it stands: that is the price of trying.
- **The model** (PROPOSED until GameTest 5 measures it; the study's rates): an arrow 8.5 at 75% after armour, 80%
  landing, one shot in 2 s, so 2.55 a second an archer; a swordsman 3.7 a second. Every defender starts from the median
  open yard cell 1.0 s after the warning (the reaction) and walks at a sprint, 5.6 a second: an archer to a spot within
  16 of the caster, a swordsman to melee (`leave.py` part B, `numbers.py` part B); for a caster in the plaza archers
  fire from 1.3 s and swords strike from 3.9 s. Guards sent at a caster close at the attack goal's 1.2
  (S/combat/NpcMeleeAttackGoal.java:32), about 5.2 a second, 8% under the model's pace: at level 1 the inside verdicts
  do not change, and against a gateway caster a garrison from the yard lets one more of E1's volleys land (`numbers.py`
  part B). Health is H2 6.2's:
  (the role's base + its growth x (level - 1)) x the rarity's scale x the role factor (HeroCatalogue.java:714-741,
  :1095-1105; H2:934-936): E1's legendary controller has 130 at level 1, 148 at level 10 and 188 at level 30; E2's epic
  vanguard 119, 144 and 200 (`numbers.py` part A).

| Caster inside, 65% | 4 archers | 6 archers | 2 archers + 2 swords | 2 archers + 3 swords | 4 archers + 5 swords |
|---|---|---|---|---|---|
| E1, level 1 | 9.6 s: 3 volleys | 6.8 s: stopped | 9.6 s: 3 volleys | 8.3 s: 2 volleys | 5.9 s: stopped |
| E1, level 10 | 10.7 s: 4 volleys | 7.5 s: 1 volley | 10.6 s: 4 volleys | 9.0 s: 3 volleys | 6.3 s: stopped |
| E1, level 30 | 13.3 s: 4 volleys | 9.2 s: 3 volleys | 12.6 s: 4 volleys | 10.6 s: 4 volleys | 7.2 s: 1 volley |
| E2, level 1 | 8.8 s: lands | 6.3 s: stopped | 9.0 s: lands | 7.8 s: lands | 5.6 s: stopped |
| E2, level 10 | 10.5 s: lands | 7.4 s: lands | 10.4 s: lands | 8.8 s: lands | 6.2 s: stopped |
| E2, level 30 | 14.1 s: lands | 9.8 s: lands | 13.3 s: lands | 11.1 s: lands | 7.5 s: lands |

  Each cell is when the channel breaks and what was called by then (E1's volleys are called at 7.0, 8.0, 9.0 and 10.0 s;
  E2 at 6.5 s). Campaign garrisons hold 2-9 soldiers (`knowledge.md`:379-381), about 40% of them archers (`rangedShare`
  0.4, FCConfig.java:181-182), so the middle columns are the usual case. The first revision's table started every
  archer at 1.0 s and every sword 2.0 s later (`numbers.py` part A, kept for the record); the walk from the median cell
  changes 7 of the table's 30 verdicts, all E1's, each by one more volley. 5.5 uses the same model.
- **A caster outside the walls.** The same model, every defender walking from the median yard cell (and, in brackets,
  the best case: the whole garrison at the east gate's guard post, 2 blocks inside the gate, S/work/GuardJob.java:
  722-733) out of a gate (0.5 s for the door, PROPOSED) to an archer's spot within 16 of the caster or to melee
  (`leave.py` part B, `numbers.py` part B; level 1). A gateway row's caster stands in the open east gateway; an "8 out"
  row's stands on the road 8 blocks out of the wall line and aims at (8, 0), 8 blocks from the centre toward that gate
  (97% of the base):

| Caster at level 1, 65% | 4 archers | 6 archers | 2 archers + 3 swords | 4 archers + 5 swords |
|---|---|---|---|---|
| E1, gateway | 11.6: 4 [9.3: 3] | 8.8: 2 [6.5: stopped] | 10.2: 4 [6.2: stopped] | 7.8: 1 [3.9: stopped] |
| E2, gateway | 10.9: lands [8.6] | 8.3: lands [6.1: stopped] | 9.8: lands [5.8: stopped] | 7.6: lands [3.7: stopped] |
| E1, 8 out on the road | 15.2: 4 [10.4: 4] | 12.4: 4 [7.6: 1] | 12.7: 4 [7.9: 1] | 10.4: 4 [5.6: stopped] |
| E2, 8 out on the road | 14.5: lands [9.7] | 11.9: lands [7.1] | 12.3: lands [7.4] | 10.1: lands [5.3: stopped] |
| E1, 24 out of the north wall | 21.4: 4 [18.2: 4] | 18.6: 4 [15.4: 4] | 19.9: 4 [16.7: 4] | 17.6: 4 [14.4: 4] |
| E2, 24 out of the north wall | 20.7: lands [17.5] | 18.2: lands [15.0] | 19.5: lands [16.3] | 17.3: lands [14.1] |

  The brackets are the best case, not the usual one. A guard picks one of five posts at random (the two gates, the
  spawn, the station stand and staging; GuardJob.java:722-733) and picks again after 8-18 s there (:552-560), so about
  a fifth of a garrison stands at any one gate. With each guard at the east post with odds 1/5, independently
  (`numbers.py` part F; the critique's model, PROPOSED, measured by GameTest 5 with guards on their posts), a garrison
  of nine stops a gateway caster at level 1 only when the post holds a stopping share, at least two of its swords (the
  least) or more guards with archers among them: odds 0.34 against E1 and 0.27 against E2. At level 30 it takes four or
  five swords there (odds 0.02 or less). Six archers need five of them at the post, and two archers and three swords
  need all three swords there (odds 0.01 or less). Against a caster 8 out, a garrison of nine stops either move at
  level 1 only with six of the nine at that post (odds under 0.01), and from farther out not at all. The gateway view
  is a moment, since NPCs close a door 20 ticks after passing (`OpenDoorGoal(this, true)`, FactionNpc.java:194; MC
  `world/entity/ai/goal/OpenDoorGoal.java:17-33`). Aiming at the north wall's foot from 24 out (62-64% of the base),
  with or without an enemy in its sight (8.8), the caster is about 60 blocks' walk from the nearest post and no
  garrison of up to nine stops it before both moves land, at any level. By 6.5 s a garrison of nine coming from the
  median yard cell has dealt 86% of the caster's health (132% of the channel) to a caster in the plaza, 39% (61% of
  the channel) to one in the gateway and nothing to one outside. These are the true numbers of the counterplay
  against a caster outside the walls: weak, and under L7 not a defect (B3, 15.3).
- **What that means.** At level 1, a full garrison of nine that goes at a caster inside the walls stops either move
  before anything is called, and so do six archers; at a caster in the gateway only a garrison that happens to hold a
  stopping share at that gate's post does (at least two swords there; about one time in three or four), and at one 8
  out almost never. A garrison of four or five does not stop it by damage alone: E2 lands and two or three of E1's
  volleys do.
  Then what stops it is a stun (a hero's, or anything else that stuns), pushing the caster out of range, or more damage
  (a player joining in counts like any attacker); otherwise the garrison's choice is to fight the caster and be struck
  if it fails, or take cover and leave the walls empty for the move's length (5.7). A caster outside a shut wall is not
  stopped in time by a garrison on foot; it pays by covering two thirds of the base at most, and one out on an open
  gate's road pays in coverage too (97% from 8 out, 66% from 24). A higher-level caster is harder to stop; it is priced
  by the war council, which reads its level (B12, 10.3), not capped. The lost draft's critics found that at a 50%
  channel four archers alone voided its storm (P10); under this model at 50%, four archers break E1 at 7.6 s, after one
  volley, and five soldiers break E2 at 6.7 s, just after its call (`numbers.py` part B), so a garrison of four or five
  nearly stops both, and 65% is the default (PROPOSED). If GameTest 5 finds the break times more than 1 s off these
  tables, the share moves, never the damage.
- **A raiding party struck from a gateway.** A defending hero in its open gateway aiming at raiders 24 out: a party of
  eight (3 archers, 5 swords) breaks E1 after one volley (7.4 s); smaller parties let three or four land, and E2 lands
  on any party (`numbers.py` part C).
- **A yard move** keeps today's optional channel (5-30%), and a yard skill's wind-up is stopped by a knock-back over 0.5
  unless it is `super_armor` (B3).

### B7. A landed strike does what it says

- **Pricing per receiver.** The balance prices what one receiver can take in one use: a storm, its volleys times one
  bolt (a receiver is struck at most once a volley); an expanse, one hit; a tier zone, its pulses. That total is held to
  the tier cap (2.5). Over it, `SLOT_CAP` scales the amounts down as today, so an author sees at once whether the move
  loads as written; the acceptance test asserts it does (13.3).
- **Aimed bolts follow their mark.** A mark (a ring) sits under an exposed enemy's feet and follows it; the bolt strikes
  it where it stands when the volley lands, if it is still exposed and still in the area. Walking does not dodge an
  aimed bolt; cover (sky), height (ground) or leaving the area does.
- **What is called lands** after any stop but death (B3).
- **Rods do nothing** (4.5). **Shields** block a bolt by where it lands (8.6): one landing beside a receiver is blocked
  by a shield facing it; one on its own head is not, since vanilla blocks by the horizontal direction only (MC
  `world/entity/LivingEntity.java:1331-1349`). An expanse and a tier zone come down onto, or up into, every receiver, so
  no shield stops them, as no shield stops a zone today (HeroEffects.java:150-155, through `HeroDamage.dealUnblockable`,
  HeroDamage.java:210-217).
- **So**: every enemy that stays exposed through a whole storm takes volleys times the bolt (E1: 4 x 12 = 48 before
  armour); GameTest 1 measures it on receivers with health enough to live through it, GameTest 3 in the open and under a
  roof. What a strike achieves against a base that sees it coming is 5.7.

### B8. How often

- **The clock** is game time (`getGameTime`), rolling: one per 24000 ticks (an in-game day), counted from the last one,
  so no bed skip or midnight resets it (stricter than the boss intro's calendar day, `BossRules.day` of the day time,
  HeroEndGameTests.java:527). The owner asked for a cooldown "the equivalent of a day" (answer 3).
- **A hero**: one base move per 24000 ticks (the day cooldown), kept in `HeroState` (S/campaign/HeroState.java, beside
  `lastEscapeAt` at :63-67, which outlives a death and a restart), because a revival spawns a fresh entity
  (S/hero/HeroManager.java:320) about 600 s later (`heroes.reviveSeconds`, FCConfig.java:252-254). It is spent when the
  first hit or pulse lands; a move stopped before anything landed keeps it (its 100 energy is spent all the same). That
  is this design's choice, for the lead to confirm (15.3), not the owner's words: the day pays for a strike that
  happened.
- **No lock on a base** (the lead's choice, L4). The draft's per-base lock (one landed strike a base a day) is dropped:
  the owner asked for one cooldown, a freely aimed disc has no natural base to lock, and a limit keyed on the struck
  base spares the target, which L7 forbids. A base may be struck by more than one hero on one day; each strike is
  counted (9.4) and priced (10.3). What that means in numbers is 5.5.
- **Heroes on one target** stay unlimited (H2 6.14 rule 4).
- **A refused start.** A hero whose start is refused (its energy, gap or cooldown, an unseen or out-of-range aim) knows
  only that its own move failed, as a player sees a refused command, and waits 30 s (PROPOSED) before trying that move
  again. Nothing the hero cannot see refuses a start.
- **Counted**: every move with a `tier` key writes one server log line at its start, `[BigMove] game time, hero,
  faction, move, tier, origin, aim, caster's distance, bases covered, outcome, receivers, struck, covered or above,
  fighting struck, summons not called, ms`, and `tools/sim.py` reports launches and landed strikes per day and per base
  (9.4).

### B9. Knowledge

- **The hero aims only at what it sees** (`knowledge.md`:8-15; `recon.md` 5.8): the aim point is a surface its own eyes
  see (2.2). A base move needs no enemy in sight (the lead's choice in the critique, under L7): a hero may cast on
  enemies it sees or on a target its faction knows, a base or a lair its scouts reported (`recon.md`), as a player
  strikes a base a scout told them of. Knowing where a base stands does not let the hero see its centre: a base it
  cannot see into is struck only through a surface the hero does see, such as the wall's foot (62-64%, 2.2). Casting
  reads nothing else. The future selector (BM12) weighs only what the hero sees and what its faction was told (8.10).
- The struck faction learns of the strike through its own people who perceived it: those at home at once, as the witness
  rule tells an enemy hero's fall (`knowledge.md`:146-148), one away when it comes home. A strike perceived at home also
  records `struckBy[the caster's faction]`, as an enemy soldier noticed inside the walls does (`recon.md`:1257-1260), so
  it opens the same counter-attack window. Other factions learn only through their own witnesses.
- The faction keeps it as a flag on that hero's entry among its known heroes (`Sightings.Known`,
  S/logic/campaign/Sightings.java:81; `recon.md`:870-871), learnt from the sighting sources of `recon.md`'s table
  (:885-890): members at home, scouts on trips and the recon watch (10.3).

### B10. Terrain and fire

- No tier move breaks a block or starts a fire. `explosive` is refused at the base tier (`TIER_RULE`); a yard zone may
  be explosive within H2 6.18's limits, unchanged (at most 6 blasts a use, powers adding up to at most 8,
  HeroCatalogue.java:1246-1247). `storm` and `expanse` are not explosive forms, from the sky or from the ground.
- Hero thunder is not a vanilla bolt (4.1): no fire, no copper change, no powered rod. Crops, doors and dropped items
  are untouched.

### B11. No kill-feed noise

- NPC and monster deaths from a big move are not in the kill feed (HANDOFF item 13); a hero's death is, once, as any
  hero's. No text of any kind goes out before a yard or base move's first damage (B4): the caster's speech (its line, or
  the slot's default) comes with that hit, and nothing else the caster would say is sent before it; the launch line goes
  to the server log only.

### B12. Priced, not capped

- Item 14's hard defence has ended: the owner's answer 1 of 2026-12-10, "1 they can still build the defenses  and
  traps with what they have, and the attackers may use any tool to invade the base" (HANDOFF item 24, last bullet).
  A hero with a base move is still priced by the war council and recon (section 10), never by lowering its numbers
  once it exists.

### B13. The operator command first

- Until the selector task (BM12) lands, no hero casts a yard or base move on its own. The gate is built in BM1, the task
  that makes tier moves loadable: `MoveSelector` skips every move with a yard or base tier and `HeroEntity.readyFrom`
  (HeroEntity.java:695-698) ignores them, so a yard zone, a form `EffectRouting.FORMS` already runs
  (EffectRouting.java:82-84), is never picked once it loads. A unit test holds it (13.1). This gate waits for the build,
  not for anything about the targets.
- Only `/fc admin hero strike <hero> <move> [<pos>|look]` fires one before BM12, through a variant of `forceMove`
  (HeroCombat.java:571-579) that passes the gate and runs every check of B3 and B8 (8.8).
- **Batch smokes.** H2 14.4 gate 5 wants every move cast at least once in a batch's 3-day smoke (H2:2961-2962); until
  BM12 a tier move counts when the command fires it in the smoke, by its `[BigMove]` line (a change for the lead, 15.2).
- **Then both sides at once.** BM12 lifts the gate for heroes at home and heroes on raids in the same step, with the
  leaders' raids (L4 of HANDOFF's plan), so defending and raiding heroes get the move together (10.2). That is a
  choice of build order, not a rule a strike checks. It was made while item 14's hard defence stood; with that defence
  ended (B12), whether the pairing still earns its wait is for the lead (15.2).

### B14. Loaded ground only

- A tier move reads blocks and heightmaps only in loaded chunks, through an `isLoaded` guard (MC
  `world/level/Level.java:795-799`), since `getBlockState` would load a chunk (MC `Level.java:378-384`). A bolt, a mark,
  a sight-line block or a circle cell over an unloaded chunk is dropped and counted in the launch line; nothing loads a
  chunk. Today's `ground()` and `groundUnder` read with no such check (HeroCombat.java:1897-1907;
  HeroTelegraphs.java:181-200).
- A disc aimed within 22 of a settlement's centre lies on loaded ground, a lair's ground inside its forced square when
  `war.lairEnergy` is on (S/util/ChunkLoading.java:66-67), and a hero away from home has its ground loaded within 48
  (2.2): a disc aimed far from any base can reach past that, and those parts are dropped. The sight check (2.2) is
  guarded the same way: a sight line that crosses an unloaded block refuses the aim ("that spot is not loaded", 8.8).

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

It looks like lightning: a jagged white-blue trunk from the magic circle to the ground (for a ground storm, from
the ground up to the spell level) with a few short branches, a flash of the ground round it for 2 ticks, and a crack.
Its colour and branching come from the move's `look`
(`look.storm`, 7.1). Rods, copper, sculk and fire are settled (no block changes, `breaching.md`), and no mob is
converted: animals and villagers are bystanders, never receivers (B2).

### 4.2 Where a bolt lands

- **On the top of its column** (a sky storm): the vanilla `MOTION_BLOCKING` heightmap at the bolt's x and z (the same
  map vanilla storms use, MC `server/level/ServerLevel.java:593`; MC `world/level/levelgen/Heightmap.java:144`: any
  block that blocks motion, leaves and glass included, or any fluid). A bolt over a roof lands on the roof; whoever is
  under it is covered (0.5). The map is kept on the client too (it is a `CLIENT` heightmap), so the client draws the
  bolt to the same point with no extra data.
- **An aimed bolt** lands at its receiver's x and z as it stands when the volley lands, and strikes it if it is
  still exposed (0.5: for a sky storm, nothing motion-blocking above the top of its box; for a ground storm, not
  above the spell level). Vanilla's own storm test
  is sky light (`canSeeSky`, ServerLevel.java:600); the heightmap is used instead because it is exact the tick a
  block is placed, where sky light waits for the light engine.
- **A pattern bolt** lands on a fixed mark of the move's `pattern` (`rings`, `grid` or `scatter`), laid over the
  area when the volley is called and rotated from volley to volley so the volleys together cover it. It strikes every
  exposed receiver within `bolt_radius` of its landing point.
- **A ground storm's bolt** rises from its column's floor (0.5: the plane in a yard or in a room under a roof, never
  the roof) to the spell level, and strikes every receiver not above the level within `bolt_radius` of it; a roof over
  the receiver does not stop it, and its mark lies on that floor.
- Only loaded columns (B14). A bolt whose column is in an unloaded chunk is dropped and counted.

### 4.3 The volley schedule

- **One plan hit per volley.** `MovePlan` gets `volleys` hits, the first at the active part's start and the others
  `interval` apart. A storm's `delay` is at most its `interval` (the reader raises the interval with `TIER_RULE`
  otherwise), so at most one volley's marks are ever in flight: the volley that lands is the one called `delay`
  before, and the next is called on the same tick at the latest. Each hit calls one volley: the server picks its
  marks (aimed first, then pattern), sends one payload with all of them, and lands them together `delay` later, on
  one tick, as a flight (`StormFlight`, beside `RainFlight`, HeroCombat.java:1297-1333). Today's rain, one impact a
  tick (MovePlan.java:164-167), is kept for `rain`.
- **Aimed bolts first.** Up to `aimed` of a volley's `count` bolts follow exposed enemies in the area, one each, in
  B1's order (the longest since last struck, then the nearest to the centre). The rest go to the pattern.
- **One bolt per receiver per volley.** A receiver within reach of an aimed bolt and a pattern bolt takes one. That
  is what the balance prices (B7). An aimed bolt whose receiver is covered or out of the area when it lands strikes
  the ground where the mark is and hits no one.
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
  not a warning, B4). The client plays them from the payload: no sound packet per bolt, and a tier form skips the
  per-apply `HeroSounds.impact` that today plays where a move struck (HeroEffects.java:113-115; HeroSounds.java:
  475-484), which would otherwise send up to 64 impact sounds a volley. The cap keeps a storm from crowding out the
  cues: the client mixes only so many sounds at once (9.2).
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

The area is the aimed disc of 2.2: radius 35 round the aim point, its plane at the aim surface, from 12 under the plane
to 17 over it. It is fixed at the wind-up's start and never follows the hero. The caster stands on the ground within 24
of the aim (B3), inside the disc or outside it. A base move is one of three forms, each from the sky or from the ground:

| Form | What lands | Priced as (per receiver) | Example |
|---|---|---|---|
| `storm` | volleys of bolts; aimed ones follow exposed enemies | volleys x one bolt | E1 (sky) |
| `expanse` | one hit over the whole area, on every exposed enemy | one hit | E2 (sky), E6 (ground) |
| `zone` | a field over the whole area, pulsing for a while | its pulses | E4 (sky) |

### 5.2 A strike from start to end (E1, aimed at a settlement's centre)

- **0.0 s.** The wind-up starts. At once: the magic circle appears 24 over the plane with its first ring lit, the
  caster's small circle and thread, the gathering sound (96 blocks), and the alarm of the base under the disc.
  The channel starts counting, and every guard that perceives the circle, and so sees the thread, is sent at the caster
  (B6).
- **1.0 s.** Every other NPC of the base that perceived it starts for cover at a sprint (B1, 8.9); most are under a roof
  by about 3 s, the farthest by 5.3 s (5.4). A second ring lights, and one more each second, as the sound swells.
- **7.0 s.** The wind-up ends; the last second flares and the sound surges. Volley 1 is called: 32 marks appear, the
  aimed ones under exposed enemies. From here a stop saves only what is not called yet.
- **8.0 s.** Volley 1 lands: the time to first damage. The hero's day cooldown is spent and it speaks its line, the
  first text of the strike (B4). Volley 2 is called.
- **9.0 and 10.0 s.** Volleys 2 and 3 land; volleys 3 and 4 are called.
- **11.0 s.** Volley 4 lands and the active part ends. The circle fades over 1.2 s; the channel stops counting.
- **11.0-14.0 s.** Recovery: the hero stands spent, and every hit on it lands in full. The cover hold ends with the
  move, and the base's people go back to what they were doing.

### 5.3 Who is hit

| Who, inside the area | Hit? | Why |
|---|---|---|
| An enemy NPC, player or hero, exposed | yes, the same | B1; a hero takes at most 12% of its max health a hit |
| The same, covered (sky) or above the level (ground) | no | the move's origin (B5) |
| Under a roof, from the ground | yes | a roof shelters only from the sky (B5) |
| In a cellar or mine within 12 under the plane, from the ground | yes | the strike rises through the ground (2.2) |
| An enemy's summon or decoy, exposed | yes | it is an enemy (HeroForms.java:64-70) |
| A hostile monster, exposed, a lair's too | yes | an enemy, as today (HeroForms.java:71); nothing spares a lair (2.1) |
| The caster's side: faction, heroes, summons | never | B2 |
| Animals, villagers, golems, armour stands, display copies | never | bystanders (HeroForms.java:48-51) |
| A factionless, creative or spectator player | never | B1 |
| Anyone above the area's height (a flyer high over the walls) | no | not in the area (2.2) |
| Blocks, crops, doors, items on the ground | untouched | B10 |

### 5.4 The dodge, at home, away and in the open

Times are at a sprint (5.6 blocks a second, 8.9) with the reaction (1.0 s), for a starting settlement (`leave.py`).
Nothing here changes a move's timing: the 8.0 s is fixed (2.4), and these are what a body can do inside it.

| Who | From the sky: where they shelter | Median | Worst | In 8.0 s? |
|---|---|---|---|---|
| A defender at home | its own buildings and gate lintels | 10.4 blocks, 2.9 s | 24.1 blocks, 5.3 s | yes, everywhere |
| A raider inside enemy walls | the enemy's buildings, through open doors | 10.4, 2.9 s | 24.1, 5.3 s | yes |
| Anyone who only leaves the yard | out of a centre-aimed disc | 32.1, 6.7 s | 48.6, 9.7 s | not 19% of the yard |
| The same, the disc at a wall's foot | out of the disc | 6.4, 2.1 s | 38.0, 7.8 s | yes, at a sprint |
| Anyone under a disc in the open | out of the disc | | 35 from the centre, 7.2 s | yes, at a sprint |
| A player | the same as any of the above | | | the same |

From the ground, what a settlement offers today (`leave.py` part C; S/structure/BaseLayout.java,
S/structure/ProjectLayouts.java):

- **Nothing a body reaches stands at a rise of 3 or 4.** The wall is 1 thick and 5 high with crenels at 6
  (BaseLayout.java:59-73), the roofs are flat at feet height 5 with no way up (:280-291), and there are no stairs,
  ladders, scaffolding or wall walk anywhere; project houses and the watchtower are the same flat-roof house
  (ProjectLayouts.java:19-24, :36-77), and `Blueprint.stairs` has no caller (study, not re-read). The highest standing
  tops are the crafting table, furnaces, smoker and anvil at 1.0 and the staging frame column at 2.0 beside the staging
  chest (one body; 45.7 blocks and 10.1 s from the worst cell). Bookshelves are 2.0 high with no step beside them.
- **No NPC climbs today.** Vanilla path search rises at most 1.125 a node and has no ladder case (MC
  `world/level/pathfinder/WalkNodeEvaluator.java:33, :230, :266-267`); faction NPCs do not climb, and only `CLIMBER`
  heroes climb faces, at 2.35 blocks a second (S/logic/hero/MobilityRules.java:97-98, :240). `Reach.mayPlace` forbids an
  NPC to place a block above the floor inside the walls of a base of its own side (S/combat/Reach.java:169-190), so a
  defender cannot pillar at home; `Pursuit.pillarUp` lifts a pursuer one block at a time by a teleport, at most 3
  (S/combat/Pursuit.java:59, :689-712), which is not time-true. The player-like climb exists: `PillarClimb`, the
  jump-and-place climb woodcutters and scouts use (S/work/PillarClimb.java:12-30).
- **A player** who carries blocks pillars as vanilla lets it: feet pass +1.0 at tick 3 of a jump and land on the placed
  block at tick 9, one block every 9-10 ticks, so a rise of 2 in 2.0 s, 3 in 2.5 s and 4 in 3.0 s from the yard, with
  the reaction; from the farthest indoor cell 1.6 s more, since the ceiling caps an indoor pillar.
- **So, today, a ground strike at a rise of 3 hits every NPC under it** that does not leave the disc, roofs or not,
  while a player with blocks can pillar out of it. That is said plainly, and no ground strike is refused or delayed for
  it (L7). Task BM14 builds the NPC climb reaction as a player-like ability (8.9, 12.1): an NPC that perceives a ground
  circle and is not fighting pillars with `PillarClimb` if it carries blocks enough (stepping out of doors first), else
  walks to the nearest reachable top at or above the level, else stays. Ladders to the roofs (a worst of 7.4 s) or a
  wall walk would be defender-side builds for the lead to weigh (15.2).
- **Leaving** works for both origins, but a gate is not the disc's edge: in the open, 7.2 s from a disc's centre at a
  sprint; from a yard under a disc aimed at the centre, a median 6.7 s and 9.7 s at worst through the gates, and 19% of
  the yard is not out by 8.0 s (`leave.py` part D).

A body that is fighting (0.5) does not take cover, by its own choice or the cover rule's (8.9); 5.7 says what a strike
does to them. Raiders may enter an enemy building through an open door, as a player can (8.9); a closed door is a door a
player could open too, so the cover search treats it as open. A lair's monsters have no cover or climb reaction yet; a
strike over a lair hits them where they stand, and BM15 gives them a shelter rule as a capability (2.1, 10.4).

### 5.5 Several heroes, several bases

- **Two strikes on one base in a day are allowed** (L4). Each hero has its own day cooldown; nothing counts strikes per
  base. A home hero's strike on raiders and a raiding hero's strike on the defenders may both land the same day, each
  hitting only its own enemies (B2).
- **How often that happens** (`numbers.py` part D: a faction of 6 heroes, `heroes.maxPerFaction`, H2:1722, dealt at
  random from 200 with 16 base-tier heroes, 2 a batch for 8 batches; recruitment is not built, so random dealing is an
  assumption): a faction has no base hero with odds 0.60, one with 0.32 and two or more with 0.075; one of the four
  human factions has two or more with odds 0.27; about 1.9 base heroes are in play, about 1.4 of them hostile to any one
  base. If they strike only on raids (one raid a faction per 36000 ticks, FCConfig.java:198-199, all its base heroes
  along) and every raid of each enemy faction comes to this one base, a base meets at most about 0.67 strikes a day per
  hostile base hero, about 1.0 on average: an upper bound, since a council spreads its raids over the targets it
  chooses. Dropping the lock barely moves the average and opens the tail (two or three strikes on a day when two raids
  come).
- **Two strikes on one body.** E1 then E2 on a body that stays in the open through both, level 1: none 68.0, leather
  64.2, iron 46.7, diamond 23.4, netherite 21.4: dead in every armour, where each move alone leaves diamond and
  netherite alive.
- **Two base heroes in one raid.** A garrison split between two casters stops neither: with a caster inside, 2 archers
  and 2 swords break E1 only at 9.6 s (3 volleys) and E2 lands; 2 archers and 3 swords break E1 at 8.3 s (2 volleys) and
  E2 lands.
- **Priced on the caster's side.** None of this is capped by the struck base (L7). If stacking must be priced, it is
  priced where the heroes come from: the war council's plan term counts each flagged hero (10.3), and a rule of at most
  one base-tier hero per faction is an option for recruiting (milestone 3), for the lead.
- One hero cannot strike two bases within 24000 ticks: the day cooldown (B8).

### 5.6 What is left after a strike

Wounded people, spent energy and a log line. No block, crop, door or roof is changed; no fire burns; no entity is
converted. Wounded NPCs recover as after any fight. The struck faction remembers the strike through its witnesses (B9)
and the war council prices the hero from then on (10.3).

### 5.7 What a landed strike achieves

A base that sees the circle hides, and a covered body (sky) takes nothing, so a sky strike's yield is not "everyone in
the base"; a ground strike, until NPCs can climb (5.4), hits nearly everyone under it who does not leave. This is what a
strike does, and the campaign measures it (9.4):

- **Who is still exposed at the first hit.**
  - *A raiding hero's sky strike on an enemy settlement*: the guards that went at the caster and did not break the
    channel (B6: with a garrison of four or five, all of them; with a caster outside, every guard that went), defenders
    fighting raiders in the open, and anyone who perceived it late or found its cover cell taken.
  - *A home hero's sky strike on raiders in its walls*: raiders fighting defenders or the caster, raiders breaking a
    door or at the heart, and raiders with no open door in reach.
  - *A strike in the open*: everyone under it who neither leaves nor finds a roof (sky) or height (ground); in a field
    fight most bodies are fighting.
  - *A ground strike*: everyone under it below the level who does not leave the disc; today that is every NPC who stays
    (5.4), and from a yard under a disc aimed at the centre a fifth of the yard cannot leave by 8.0 s.
  - *A lair*: its monsters, which have no cover reaction yet (2.1).
- **What it does to everyone else.** Every enemy who is not fighting stops, takes cover and holds it until the move ends
  (E1: from 1-5 s to 14 s; E2: to 11 s). For that long the struck side's walls and gates stand unmanned and its work
  stops, while the caster's own side, never hit, has the yard: raiders can reach the heart or a door, defenders can
  re-form and pick off raiders who leave cover. That window is the strike's floor: it happens whenever the move is not
  stopped.
- **The measures** (PROPOSED, per landed strike, the median over BM9's campaign and BM12's): the share of the enemy
  fighters in the area struck at the first hit (the strike does something; the plan term of 10.3 starts from a quarter);
  the share of the enemies who were not fighting that were covered or above the level at the first hit; and how long the
  struck side's people were held in cover. They are reported, never fed back into the move: no timing grows and no
  warning lengthens because targets failed to reach cover (L7). A low share of fighters struck is answered by pricing
  (10.3), never by raising the damage or the area.

## 6. Kits

"Kits" in the owner's words means bolder moves within the hero format (the lead's reading, 0.1): more and bigger
moves, phases and summons, not a new kit system.

### 6.1 What a kit may hold

| Limit | Today | A new hero (all PROPOSED) | Where today |
|---|---|---|---|
| Moves, states, phases, strings | 12, 3, 3, 4 | kept | Catalogue:1072-1075 |
| Base moves | none | at most 1, an epic or legendary hero's ultimate (2.1) | (new) |
| Yard moves | none | at most 2, skills or ultimates, any rarity | (new) |
| Summons a use: wolf, snow and iron golem | 3, 2, 1 | 6, 4, 1: an epic or legendary tiered ultimate | Catalogue:204 |
| Summons alive | 3 a hero (iron 1); 12 a faction | 6 a hero while that pack lives; 12 | `SummonRules.java:15`, :40-58 |
| Zones a hero | 2; a new one ends the oldest | 2; a tier zone is never the one ended | Combat:108, :1187-1193 |
| Wind-up over 4 s | never | tier moves only (2.4) | Catalogue:1604-1605 |
| An artifact's active | a move under the skill row | never a tier move (2.1) | `ARTIFACTS.md`:432-445 |

- **The opt-in.** Nothing in this section applies to a move without a `tier` key. Writing `"tier": "personal"` or
  `"tier": "squad"` changes no range of section 1; it only opts the move into this section's summon rule (6.3) and
  the launch line (B8).
- **Two yard moves at most** keeps a kit from reading as a storm machine: the hero still fights with its ordinary
  moves between them. Any rarity may have them: a yard circle of at most 20 round its caster covers about half a
  base at most (2.1), and the 30 s cooldown floor and the x1.5 cap price it. Measured by the roster check (BM10): every
  kit sheet of
  a batch lists its tier moves.

### 6.2 Fields and zones at scale

- **The area.** A tier `zone` covers the yard circle (17-20) round where the caster stood at the wind-up's start, or
  the base disc aimed as 2.2 says. It does not follow the hero.
- **Fields** (PROPOSED): `duration` 4-30 s, `interval` 1-4 s, the effects of one pulse, and no `delay`: as for every
  format-2 zone, the field is laid as the wind-up ends and pulses at once (HeroBalance.java:784-791 folds a zone's
  delay into its wind-up), `1 + floor(duration / interval)` times (HeroDef.java:756-758). Enemies are struck by the
  move's origin rule; allies are reached anywhere in the area, roofs or not (a healing field heals the people in
  their houses).
- **Its own query.** Each pulse asks the area for its receivers (2.3, a ceiling of 128), enemies and allies alike.
  Today a zone's `to: allies` effects go to `alliesNear` round a circle, cut to 16 (EffectRouting.java:45;
  HeroEffects.java:89-90; HeroForms.java:107), and a use stores only a circle (`HeroUse.area`, HeroUse.java:40-42,
  :66-70); a tier use carries its `BigMoveArea` instead (8.5).
- **Priced by its pulses**, per receiver (B7), against the tier cap; a heal or shield field is priced on its allies.
- **One tier zone a hero.** It counts as one of the hero's two zones (HeroCombat.java:108); a newer ordinary zone
  ends the older ordinary one, never the tier zone (`zoneStarted`, HeroCombat.java:1187-1193). It ends at the caster's
  death and at `OUT_OF_RANGE` (B3), so the caster must stay within range of its aim (a yard caster in its circle)
  while it lasts.
- **No tier nova or allies form.** A yard `expanse` round the hero is the big nova; a tier zone with effects on
  allies is the big allies form. Today's ranges for nova (2-8), zone (2-6) and allies (4-12) stay
  (HeroCatalogue.java:794-800).
- **Explosive** only at the yard tier, within H2 6.18 as it is: at most 6 blasts a use and powers adding to at most 8
  (HeroCatalogue.java:1246-1247), so no field can level a base (B10). A base zone is never explosive.

### 6.3 Summons

- **The rule** (PROPOSED): a tiered ultimate (any `tier` key) of an epic or legendary hero may call up to 6 wolves or
  4 snow golems in one use; iron golems stay at 1. Every other move keeps 3, 2, 1: the reader's range (1-3,
  HeroCatalogue.java:204) and the balance's `SUMMON_COUNT` (HeroBalance.java:409-418) stay as today for it.
- **At runtime too.** Today the runtime clamps every call to 3 wolves a use and 3 alive a hero
  (`SummonRules.perUse` and `plan`, S/logic/hero/SummonRules.java:22-28, :40-58, whose `min(want, MAX_PER_HERO)` is at
  :50), and `HeroSummons` calls it with no tier or rarity (S/hero/HeroSummons.java:124), so a 6-wolf move would load
  and then call 3. `perUse` and the per-hero cap take the move's tier and the hero's rarity, and `HeroSummons` passes
  them (BM4b).
- **Alive.** That hero may have 6 summons alive while that pack lives (today 3, `SummonRules.MAX_PER_HERO`); when it
  ends, the hero is back to 3. A faction keeps 12 (`MAX_PER_FACTION`): when a use would pass 12, the extra summons
  are not called and the launch line says how many (B8).
- **Price.** A summon weighs count x seconds / 10 x the creature's factor (HeroBalance.java:177; wolves 1.0, snow
  golems 0.5, iron golems 3.0, HeroCatalogue.java:612-614). A tiered summon's ultimate gap is at least the larger of
  the pack's lifetime and twice its weight (PROPOSED; derived, so no report), so a bigger pack is paid for: 6 wolves
  for 30 s weigh 18 and wait 36 s, where 3 untiered wolves wait today's floor of 20 s (E5).
- **Kept.** The leash of 16 and the vanishing at 48 (SummonRules.java:16-17), so a pack fights round its hero, and
  `heroes.summons` (FCConfig.java:293-294) turns them off on a server; its comment's "at most 3 a hero" is corrected
  by BM11.

### 6.4 Phases, states and the big move

- A base move may wait for a phase (`phases`, as a made hero's rain does) or be the awakened ultimate.
- A state or an artifact's kit mod never raises a tier (2.1); a tier move inside a state keeps its tier's wind-up.
- The 15 s plan of 2.4 holds in every state and phase.
- A kit is still a kit: the base move is one of its 12 moves, and every other move keeps today's limits.

## 7. Effects

### 7.1 Drawn from one payload

- **The payload.** A new `BigMovePayload` carries a tier move to the clients:
  - at the wind-up's start: the area (its centre, radius, plane, height band, origin and rise), the caster's entity id
    (for its mark), the circle's look (the element's colours, the star, the seal and a glyph seed) and the timings (the
    time to first damage and the call ticks); under 24 bytes more than the draft's payload; and the gathering's
    inputs (7.4): the hero's id, its family, its salt and any `gather` override, at most 96 bytes (PROPOSED), since a
    hero file lives on the server only (`config/factionclash/heroes`, HERO_FORMAT.md:43-44) and no client asset can
    hold its sound;
  - for each volley or pulse: its marks (each an offset from the centre in quarter blocks, a height, aimed or pattern,
    and for an aimed mark the receiver's entity id so the ring follows it);
  - at a stop or the end: which marks still land and what clears, and whether the circle shatters at once or after the
    last called hit (B3).
- **Who gets it**: players within the area + 64 (B4), and a player who comes into that range later gets the current
  state within 2 s (PROPOSED), with the elapsed ticks, so the rings already lit show at once. A server-side record of
  what was sent to whom, like `HeroTelegraphs.Sent` (HeroTelegraphs.java:57-65), lets GameTest 12 check it without a
  client.
- **Size**: a volley of 64 marks at about 10 bytes each is under 1 KB; the 2 KB budget of 2.6 leaves room.
- **Drawing.** A new `BigMoveRenderer` draws the magic circle, the caster's mark, the marks, the bolts and an expanse's
  sweep as quads in the world render, as `HeroDecalRenderer` draws today's decals. None of it is particles, so a
  particle setting or a mod that caps particles never removes a warning.
- **The look keys** (`look.storm`, `look.expanse`, `look.field`): a colour (a palette word; the circle takes the hero's
  element colours by default, 7.3), a branch shape (`forked`, `straight` or `ribbon`), the circle (`circle: { "star":
  "9/2" }`, one of the star polygons of 7.3, defaulting from the hero's seed) and one decor particle (a vanilla particle
  id). The draft's `wheel` (cloud, ash, leaf or petal) is gone with the sky wheel. The reader checks them; each element
  has a default. A reviewer checks that no two tier moves of one batch share colour and star.
- **Decor** (dust where a bolt lands, streaks in a field, leaves in a gust) is vanilla particles spawned by the client
  near the viewer and scaled by the player's particle setting. Decor is never a warning.

### 7.2 The marks and the rim

- **Their own budget.** Tier marks are not pieces of `Decals` (12 a hero, Decals.java:31), so a big move never takes a
  hero's ordinary decals away.
- **Full-bright**, as today's decals are (H2:1018), so they read at night and in caves.
- **A height per piece.** Each mark carries its own height in the payload: the top of its column (the heightmap, 4.2)
  for a sky storm, its column's floor (0.5) for a ground storm; today's decal takes one height for the whole shape from
  its centre (HeroTelegraphs.java:181-200).
- **The sky circle's rim on the ground**: a thin line at the disc's edge, cut into 4-block segments each on the top of
  its own column, so whoever stands near the edge sees where the area ends; it is part of the circle's mesh and no
  option hides it.
- `boss.telegraphDecals` false hides a storm's marks (B4); it never hides the circle or its rim.

### 7.3 The magic circle

The circle is the warning (the owner's answer 4; L5): one mesh drawn from the payload, shown to every player within the
area + 64, the same for every tier move, with a yard circle scaled to its radius. Its design is generic and original:
concentric rings, star polygons and glyphs made by a seeded generator, never a copy of a circle or a script from any
anime, game or manga. Sketches (`tools/bigmoves/magic_circle.py`, rerun 2026-12-10; each image says "sketch, not the
in-game effect"): `docs/heroes-v2/previews/big_moves/circle_strip.png` (the countdown, sky and ground, second by
second), `circle_shatter.png` (an interrupt), `circle_world.png` (both origins in the world at 6.5 s), `circle_sky.gif`
(10 s, looping), `circle_preview.mp4` (the sky countdown of four example heroes, each with its own gathering sound,
then one interrupted; made by `gather_sound.py`, 7.4) and `circle_readability.png`. In every sketch the caster stands
in the south yard, 20 blocks from the aim at the centre.

- **Layout** (units are fractions of the radius R): a double rim line with 144 tick marks; four outer glyph rings at
  0.93, 0.865, 0.80 and 0.735 R, each 0.05 R wide; a star polygon inscribed at 0.69 R with its inner polygon, a small
  node circle on each point and a boundary circle at 0.345 R; an orbit of 36 dots at 0.52 R; four inner glyph rings at
  0.31, 0.25, 0.19 and 0.13 R; a centre seal of two circles, a small {11/4} star and a dot. Each band turns on its own,
  neighbours in opposite directions. The star is one of {7/2}, {8/3}, {9/2}, {10/3} or {12/5}; the pentagram and
  hexagram are left out on purpose (they carry real religious meanings and are the most common circle motifs in anime
  and games), as are any known circle layout and any real or invented script.
- **The glyphs** come from a seeded stroke generator (a bent spine and two or three strokes, at least one curved, maybe
  a loop or a dot). Each is kept only if it is less like a real letter (Latin, Greek, Cyrillic, kana, runic) or the
  game's enchanting-table and illager fonts than the same Latin letter is like itself across two fonts (a blurred
  24-pixel correlation; threshold 0.679, the 5th percentile of that self-match): 224 kept, 67 rejected
  (`glyph_check.txt`). Some kept glyphs still read as letters by eye; an owner and reviewer look, and a list of rejected
  indices, finish the set before BM5 freezes it as one atlas (`circle_atlas.png`, 1024 x 1024, 224 glyph cells and the
  line cells) with the glyph list, so the alphabet never depends on the fonts of the machine that drew it. The atlas is
  white on transparent and shows blank in most viewers; `circle_atlas_sheet.png` (`tools/bigmoves/atlas_sheet.py`)
  shows it over a dark backing with each cell's index, for that look.
- **The countdown.** T is the time to first damage (8.0 s for E1, E2 and E6). The circle has N = ceil(T) glyph rings, at
  most 12, ceil(N / 2) outside the star and the rest inside; ring k lights at max(0, T - (N - k + 1)) s, so the last
  ring always lights exactly 1 s before the hit, and a wind-up that is not whole seconds lights its first rings together
  at the start. A ring "writes on" round the circle in 0.45 s from the caster's side, overshoots to 1.7 brightness and
  settles at 1.0; unlit rings sit at 0.07. The rim turns at 1.2 blocks a second, rising to 7.2 at the hit; the glow
  breathes as each ring lights, while the sound swells with no beat (7.4); the star lights once the first group of
  rings is done. **The last second flares**: the
  glow rises to 2.8 times, the colour moves halfway to white, the seal blazes. **At the hit** a white flash and a column
  of light between the circle and the ground (sky) or up to the spell level (ground), then the circle fades over 1.2 s.
  The move's own hit look (bolts, a downburst) replaces the sketch's column.
- **Sky and ground read differently at a glance, placement first.** *Sky*: the circle hangs 24 over the plane, a dark
  disc shades the sky under it and deepens through the countdown (alpha 0.10 to 0.35), a thin rim lies on the ground at
  its edge (7.2), and its rings light from the outside in, closing on the centre the strike falls from. *Ground*: the
  circle lies on the plane (lifted by `Decals.LIFT`, as decals are, against flicker), so roofs and walls hide it from
  above; a fainter dashed ring floats at the spell level with 48 thin threads rising from the rim to it, so everyone
  sees how high is safe; its rings light from the inside out, a pool of light glows on the ground, and at the hit
  everything above the level stays dark. Each glyph cell lies on its column's floor (0.5): the plane in a yard or in a
  room under a roof, a block's top where one stands lower than the level, and it is not drawn where the floor is at or
  above the level (a wall's top, a bank). A roof is never the floor: a body standing on the roof sees no circle under
  its feet, and one in the room under it sees the circle on the room's floor. So the circle's presence means "the
  strike reaches here" and the faint ring means "this high is safe".
- **The caster's mark** (B3): a circle of radius 1.6 under its feet (two rings and 8 glyph cells) and a flickering arc
  of light from its chest to the big circle's centre, arching over the walls for a ground circle. At the call the rim's
  ticks fuse into a solid ring and stop turning.
- **An interrupt reads as cancelled.** Stopped before anything is called (B3): rotation freezes, the arcs drift outward,
  turn grey and fade in 1 s, the thread snaps, the caster's circle fades in 0.3 s, and the break sounds (7.4). Stopped
  after a call: the thread snaps, the circle runs on to the hit and breaks after the last called hit lands. Death:
  everything called is cleared, so the circle shatters at once. Several volleys (E1): the circle stays lit, flashes at
  each volley, and fades 1.2 s after the last. The locked state after the call and the partial stop are designed here
  and not yet drawn in the sketches.
- **Colour**: the hero's element (S/logic/hero/HeroDef.java:94), a core colour drawn additively and a dark backing drawn
  under it (PROPOSED, `magic_circle.py`'s table): physical 232,238,246 on 34,40,52; fire 255,176,90 on 74,20,0; frost
  140,226,255 on 6,38,66; shock 186,182,255 on 26,16,86; venom 150,255,100 on 16,56,8; blight 255,150,176 on 66,6,24;
  arcane 236,160,255 on 58,10,80; radiant 255,222,110 on 76,52,0. Today's red for an ultimate's decal
  (HeroTelegraphs.java:204-222) stays for small decals; a tier circle uses the element, and `look.<form>.color` may
  override it with a palette word.
- **Readable by day and night** (`magic_circle.py`'s readability check, WCAG contrast at 6.5 s of the lit lines against
  what lies just round them): day sky 5.8-8.4 across the eight elements, night sky 7.8-12.7, grass 5.6-8.2, sand
  4.2-5.9, stone 5.7-8.5, snow 3.6-4.8 (blight the worst). The dark underlay is what makes day readable: additive light
  alone gave snow 1.6. These come from the sketch's compositor; BM5's target is 3:1 or better on snow, sand and day sky
  in real screenshots.
- **How high the sky circle hangs** (`tools/bigmoves/visibility.py`: a disc of 35, eyes at 1.62, a level gaze at the
  default 70 degrees on 16:9, MC `client/renderer/GameRenderer.java:981-986`; the share of the rim in view): at 24 over
  the plane, 28% from the centre, 57% from the edge facing in, all of it from 32 and 64 past the edge; at 32, 0%, 57%,
  80%, 100%; at the draft's wheel height of 40, 0%, 43%, 70%, 100%. So 24 over the plane (PROPOSED; 19 over a
  settlement's roofs, BaseLayout.java:59, :280-291). A viewer running outward for the edge sees none of it at any height
  of 16 or more; the rim on the ground and the sound carry the warning for that viewer. Only a disc of 35 was measured;
  yard circles are not.
- **Not hidden by any option** (B4). `position_tex_color`'s shader has no fog, so the render-distance slider never fades
  the circle (where `rendertype_eyes` fades with fog and the beacon beam mixes to the fog colour; MC
  `client/renderer/FogRenderer.java:273-276`). The far plane is four times the render distance
  (GameRenderer.java:989-990, :1242): at 2 chunks the far rim of a circle seen from the area + 64, about 136 away, is
  clipped; 3 chunks is enough. Under Blindness or Darkness the circle fades with vanilla's fog values (PROPOSED), so a
  blinded player is treated as an NPC that must see the circle.
- **The world's weather does not change**: no rain or thunder starts, the sky light is untouched. The draft's fog tint
  (`bigMoveTint`) is dropped: the circle's dark disc does its work.

### 7.4 Sound: one gathering, its own for each hero

The second half of the warning. The owner asked for a sound "that gete intenser by the second" (answer 4) and, after
hearing the first sketch's pulses, for "a constsnt  magic gathering sound" instead of "a music note playing each
second", with "their own unique sound" for each hero (15.4). So the warning sound is one continuous sound of energy
being drawn in, from the cast to the first hit, with no beat; each hero's is built from its element's family and numbers
drawn from its id; an interrupt makes it collapse. The circle still lights one ring a second (7.3); the sound swells
with the gathering, not with the rings, and never ticks. Sketch: `tools/bigmoves/gather_sound.py` (numpy only,
deterministic, run again 2026-12-11): `docs/heroes-v2/previews/big_moves/gather_a.wav` to `gather_d.wav` (example A
shock, B fire, C frost, D venom: an 8 s countdown, then a placeholder hit), `gather_a_interrupted.wav` (A stopped at
5 s), `gather_spectrogram.png` (the four side by side, log frequency, with their loudness), two fire heroes side by side
(`gather_pair_closest.wav`, the closest pair the lint lets through, and `gather_pair_median.wav`, a median pair; below),
`circle_preview.mp4` (7.3) and the measures, `gather_measure.txt`. Each is a "sketch, not the in-game sound". The pulse
sketch (`warning_sound.py` and its four files) is removed; git history keeps it (commit 85971cf).

- **What it is made of** (PROPOSED; every range is in the script's `signature`):
  - *the bed*: noise through 2-3 inharmonic resonances (kept off the simple ratios a listener hears as a chord) that
    start at the family's base, 85-700 Hz, glide up 1.0-2.2 octaves and narrow (Q 2.5-4.5 to 7-14) as the energy
    focuses, swinging round a swirl that speeds up from 0.35-0.9 to 4-7 turns a second (tripled in the surge); the
    swing grows with the gathering, from 30% of the hero's 250-500 cents at the cast to all of it at the hit;
  - *the family's texture*: physical, a grinding low band and a scrape; fire, a roar with a little hiss; frost, icy
    wind with two wandering whistles; shock, a sizzle over a rising resonance; venom, a gurgling band; blight, a dark
    whisper of two drifting formants; arcane, a phasing comb that turns with the swirl; radiant, airy shine and two
    rising formants;
  - *grains* of the family's kind (knocks, crackles, glassy pings, buzzing arcs and snaps, bubbles, dry rustles, FM
    sparkles, soft chimes), a random stream whose rate rises from 5-12 a second to 16-24 times that, their band
    rising with the gathering; a grain keeps its level as the rate rises, so the grains take a growing share of
    the sound (the "thickens" rows below);
  - *a faint body* of 3-5 inharmonic partials that glide with the resonances and jitter, so nothing holds a pitch;
  - *the swirl heard in the mix* (added after the critique, 15.4, which found it inaudible): with each turn the level of
    the bed and the texture swells and ebbs by 14-24% at the hit (up 1.1-1.9 dB, down 1.3-2.4 dB; 30% of that at the
    cast), the spectral balance turns (the highs swell while the lows ebb, then back: 1.8-3.0 dB an octave either way at
    the hit, growing from nothing at the cast), the texture's main band swings with it (fire's roar half an octave;
    shock's resonance and venom's band 0.3 octave; blight's formants a quarter; physical's scrape, frost's whistles,
    arcane's comb and radiant's formants already turned with it), and the grains' band swings up to 0.35 octave. So the
    swirl is slow and faint at the cast and fast and wide at the hit: one more way the sound grows, never a beat.

  Over it all the band above 1.2 kHz rises 8-12 dB more than the rest (it brightens), and the level rises by the
  family's 8.2-12 dB (more for the darker families, whose grains and brightening add less, so the heard rise lands
  near 12-13 dB). A slow leveller (0.15 s
  against 2 s) keeps clusters of grains from denting that rise. **The surge**: over the last 0.6-1.1 s the level
  climbs 3-5 dB more, a riser sweeps up from 900 Hz into the hit and, for about two heroes in three, an inhale
  follows; the reference render ends 40 ms before the first hit, so the hit lands clean (in the game the stream
  stops at the hit's tick instead, below). **The collapse**: from an interrupt the same machinery runs down: the
  gathering's progress falls back (0.22 s), the resonances spread and drop 1.5-2.2 octaves, the swirl slows and the
  level dies away (0.26 s). No note plays. It follows the stop after a quiet tick (50 ms), as the game plays it
  (below).
- **The targets** (PROPOSED), measured by the script on renders set to sfxgen's ultimate telegraph loudness (-14,
  SOUND.md 8), from 0.5 s to the surge's start: the four examples at T = 8 s and example A also at 11, 13, 16 and 24
  s (a long wind-up, or Slowness at playback 0.5, 2.4); 32 probe heroes, four per element, at 8, 11 and 13 s; and the
  pulse sketch over the same span. All 96 probe renders pass every target (run 2026-12-11, `gather_measure.txt`).

| Target | Measured as | Limit | Examples | Probes' worst | Pulses |
|---|---|---|---|---|---|
| No 1 s beat | the onset envelope's autocorrelation at 1 s | at most 0.20 | -0.010-0.063 | 0.14 | 0.81 |
| No onset stands out | the largest onset over the median | at most 3.0 | 1.28-1.57 | 1.86 | 15.5 |
| It rises | loudness, 75-85% of T against 5-15% | 10-14 dB | 11.5-13.3 | 13.52 | 9.55 |
| It never dips | a window's fall under the loudest before it | at most 1.5 dB | 0.00-0.82 | 1.13 | 5.79 |
| No gap | a 50 ms window under its second's median | at most 6 dB | 1.44-2.95 | 4.47 | 3.54 |
| It brightens | the centroid, 75-85% of T against 5-15% | at least 0.7 octave | 1.09-1.81 | 0.71 | 1.49 |
| ... all along | the centroid's rank correlation with time | at least 0.85 | 0.965-0.992 | 0.86 | 0.31 |
| It thickens | the grain stem's density index, 65-85% of T over 5-25% | at least 3 | 4.4-11.0 | 3.19 | - |
| ... and is heard | the grains' share of the mix, 65-85% of T over 5-25% | at least 2 | 2.7-8.2 | 2.36 | - |
| The swirl is heard | the hero against itself with the swirl stopped | over ν (1.3) | - | 1.34 | - |
| No held pitch | share of peaks held within 25 cents for 150 ms | at most 0.05 | 0.000 | 0.02 | 0.60 |
| It surges | the last 0.4 s against the 1 s before the surge | at least 2 dB | 4.0-7.4 | 3.14 | - |
| It collapses | loudness 0.25 s before a stop against 0.75-1.0 s after | at least 20 dB | 28.6-43.0 | - | - |
| ... falling | the centroid's fall in that second | at least 0.8 octave | 1.06-2.72 | - | - |
| ... not a note | held-pitch share in the 1.2 s after the stop | at most 0.05 | 0.000 | - | - |

  The onset envelope is the spectral flux (hop 11.6 ms), its slow trend removed, and an onset is its 46 ms mean;
  loudness is K-weighted over 0.25 s windows, as is the centroid; the cut is 40 ms before the hit. The collapse rows
  are example A stopped at 2, 5 and 7.5 s and examples B, C and D stopped at 5 s. The density index (mean squared
  over variance of the grain layer's 2 ms power envelope, its slow level removed) is read on the grain stem alone:
  it says the grains come faster, not that the mix shows it, since overlapping grains hide each other. What the mix
  shows is the share row (added after the critique, 15.4): the share of 5 ms windows in which the grain layer, as
  mixed, is louder than everything else in at least one octave band from 125 Hz to 8 kHz. The swirl row is the
  distance below, between the hero and its own render with both swirl speeds near zero (seeds 3-5), on the 32
  probes; ν is the noise ceiling, what a hero re-rendered may measure, so a swirl under it is not shown to be heard.
  Over ν is not proof either where it is close: fire's swirl measures at the ceiling (below).
  The swirl's speed itself is designed, not measured: read off the mix it erred by up to 7 turns a second. The pulse
  sketch fails six of the eight targets it can be measured on.
- **Any length, any moment.** T is fixed when the move starts (its plan is built once, HeroCombat.java:441-463, :495),
  so the gathering is rendered for that T from its first sample, its progress the elapsed time over T. Every layer is
  counted from the cast (counter-based SplitMix64 numbers for the noise frames and the grains), and each layer's level
  is a constant of the signature, taken once from its reference countdown at T = 8 s. Any stretch therefore renders the
  same whenever it starts: renders stopped at 2, 5 and 7.5 s differ from the unstopped one by -168 dB or less (rounding
  only) up to 1.2 s before the stop (the leveller looks 1 s ahead). A tier move under 8 s (a harmless yard move, 2.4)
  renders the same way but is not measured.
- **Its own for each hero.** A hero's signature is its family (its `element`, or the override's) and 43 numbers drawn
  from SHA-256 of `gather/v1/<hero id>/<salt>` in the ranges above. An author may set some of them (the `gather` key,
  15.2); the rest stay drawn. One signature a hero, for all its tier moves. The measures below were rebuilt after the
  critique (15.4), which found the first threshold inside the noise of a single render.
  - **The features** of a signature are measured on its renders at T = 8 s. S is the spectral shape in 21
    third-octave bands from 99 Hz to 10 kHz at three stages (10-30%, 40-60% and 62-82% of T), each less its mean: 63
    numbers. M is the motion: for three bands (60-500 Hz, 0.5-2.5 kHz and 2.5-10 kHz), the fluctuation spectrum of the
    band's envelope over 20-82% of T (1 s pieces, detrended) in five octave bands from 1 to 32 Hz: 15 numbers. All are
    in dB, and each is the mean of three renders with other random numbers (seeds 0-2), since one render's motion is
    mostly its own noise.
  - **The distance** is the root mean square of the 78 differences, each divided by that feature's re-render spread:
    the standard deviation of one render about its hero's mean, pooled over 24 calibration heroes
    (`calib_<element>_1..3`) rendered three times each. The spread's median is 0.38 dB for the shape and 0.98 dB for
    the motion; the table of all 78 is frozen with the reference (`gather_measure.txt` part 2), and a change to the
    synthesis measures it again. A distance is so in units of one render's spread, with no unit of its own.
  - **The noise ceiling and the threshold** (PROPOSED). One signature against itself, its seeds 0-2 against 3-5 (36
    heroes), and the four examples also at T = 11 s against 8 s: median 0.89, 95th percentile 1.20, largest 1.28
    (`probe_radiant_2`, other random numbers). The noise ceiling ν = 1.3 is that largest, rounded up: what one hero
    re-rendered may measure. The threshold θ = 1.6 is a quarter above it, rounded up: closer than θ is not shown to be
    another sound. A near copy of example A, every number 3% off, measures 1.47 and is refused. No codec anchor: under
    (c) below the sound is never encoded.
  - **36 signatures** (the four examples and 32 probes, four per element): before the lint the same element's pairs
    are 1.79 apart at least and 5.44 at the median, different elements' 3.74 and 12.36; no pair is under θ. Each
    probe against its own swirl stopped measures at least 1.34 (`probe_fire_4`), median 2.69: over ν for all 32.
  - **The lint** (PROPOSED, `sfxgen check`, SOUND.md 9): heroes in order, the made ones first, each rendered by the
    reference at T = 8 s, three times. A hero within θ of an earlier one, or whose swirl stopped measures under ν (its
    swirl not shown to be heard), is refused with the ids and the distance, and the check names the next salt that
    passes, which the author writes as `gather.salt` (15.2). A hero refused up to salt 8 is reported with no salt named:
    its author sets an override. Run so over the 36: none re-rolled, and the smallest of all 630 pairs is 1.79. A hero
    in a server's own folder is never linted, so its sound may sit near another's.
  - **A crowded element** (yard moves are open to any hero, about 25 an element in a roster of 200): 25 fire heroes
    (`roster_fire_1..25`) are 1.76 apart at least and 4.27 at the median before the lint, none under θ; the lint
    re-rolls 4 of them, every one for its swirl (one needed four salts; a separate check of the same loop), and none
    runs out of salts; after it the smallest pair is 1.69 and the median 4.31. 25 frost heroes: 2.36 at least, 7.39 at
    the median, none re-rolled. Fire's swirl measures at the noise ceiling: the eight fire draws the check refused for
    it measured 1.04 to just under 1.3, inside the anchors (up to 1.28), and the smallest probe, `probe_fire_4`, clears
    ν by 0.04. So for fire a passing draw is one whose reading cleared ν, not one shown to be clearly heard, and a salt
    picked there may be picked on noise. Open (for BM5, before the port's golden renders are frozen): a stronger swirl
    for fire, likely on its roar, measured again. Over all 32 probes the median is 2.69, well clear.
  - **What the lint promises**: that no two linted heroes are re-renders of one sound by this measure, not that a
    listener tells every pair apart. The closest fire pair it lets through, 1.69, sits just above one hero against
    itself (up to 1.28); one render against one, as a player hears them, the pair measures 1.67 and the first hero
    against its own re-render 1.53. `gather_pair_closest.wav` plays that pair, then the first hero again with other
    random numbers; `gather_pair_median.wav` plays a median fire pair (4.32). Whether those differ enough is the
    owner's call (14.1, question 8).
- **The engine**: three ways to play it, compared on 2026-12-10 and measured again on 2026-12-11 (`gather_measure.txt`
  part 3).

| | (a) a file baked per hero | (b) loops steered each tick | (c) synthesis on the client |
|---|---|---|---|
| In the jar | about 60 KB a hero | a few loops a family | 3,443 bytes in all |
| Any length | loops past 8 s | yes | exact |
| A beat | the loop repeats | yes: 0.64 at a 2 s loop's period | none (0.06) |
| Own per hero | yes | shared loops, pitch held to 0.5-2.0 | yes |
| A late joiner | hears it from its start | yes | exact |
| An interrupt | one baked collapse | volume and pitch fall | the collapse from that moment |
| A server's own heroes | nothing to play | their family's loops | yes |
| What it costs | a new sfxgen kind | 3-4 static channels a circle | a streaming channel a circle; CPU |

  (a) A hero's files are the 8 s climb, a 2 s loop for a longer wind-up and the collapse: 58.6-62.7 KB for the four
  examples, so 0.58 MB for 10 heroes, 2.9 MB for 50 and 11.5 MB for 200 (SOUND.md 11 plans about 24 KB of a batch
  hero's own files). sfxgen's kinds stop at 4 s (`tools/sfxgen/recipe.py`:32-48, telegraph 2.0 s), and a static
  buffer always plays from its start (MC SoundEngine.java:398-405), so a late joiner needs a stream that decodes and
  drops. (b) A 2 s loop of example A repeated at one pitch has an onset autocorrelation of 0.64 at its period, against
  0.06 for the gathering; a rising pitch only shortens the period, and pitch is clamped to 0.5-2.0
  (SoundEngine.java:437-439), two octaves in all. (c) One placeholder serves every hero, and a hero's inputs come with
  the payload (7.1).

  **Chosen: (c).** It is the only one that gives every hero, a server's own included, its own sound at no jar cost; any
  length and any interrupt are exact, and a late joiner hears the right moment. Its costs (PROPOSED, checked in BM5):
  the Java port (`GatherSynth`, 8.4) held to the script by a golden test (13.1); one streaming channel a circle from a
  pool of 5-8 that every other streamed sound shares (9.2); and the synthesis, which the numpy sketch does in 36 ms a
  second of sound (the last run; runs vary), with a Java budget of 20 ms a second of sound a circle on a background
  thread.
- **How the game plays it** (BM5, PROPOSED):
  - **The events.** `hero.bigmove.gather` and `hero.bigmove.break` name one silent placeholder Ogg with `"stream":
    true` (a sound's file must exist, MC `client/sounds/SoundManager.java:141-144`; the stream flag sends a play
    through `getStream`, SoundEngine.java:371-373, :406-413). They carry no subtitle; the captions have events of
    their own (below). `GatherSound`, an `AbstractTickableSoundInstance`, overrides NeoForge's `getStream` (MC
    `client/resources/sounds/SoundInstance.java:59-62`) to return an `AudioStream` of 16-bit mono at 22050 Hz (mono,
    so OpenAL places it).
  - **Rendered ahead; `read` only copies** (the critique, 15.4). Vanilla opens a stream off the sound thread
    (`Util.nonCriticalIoPool`, `client/sounds/SoundBufferLibrary.java:47-56`), but every `read` runs on the sound
    engine's own thread ("Sound engine", `client/sounds/SoundEngineExecutor.java:17-23`): attaching a stream reads
    four buffers at once (`com/mojang/blaze3d/audio/Channel.java`:128-133, :139-154), each tick's refill runs on that
    thread (`client/sounds/ChannelAccess.java`:47-59), and `play` on the client thread waits on it for a channel
    (`createHandle(...).join()`, SoundEngine.java:372-374). Synthesis inside `read` would hold that thread (2 s of
    sound at attach, about 40 ms at the budget below) and every sound started meanwhile, so it could drop frames. So
    a client worker thread runs `GatherSynth` for each playing circle into a ring buffer 3 s long; `getStream`'s
    future completes once the first 2 s are rendered; `read` copies 0.5 s out and never renders. It never returns
    null before the end: a null queues nothing (Channel.java:144-147), the source drains and stops, and the next tick
    releases its channel (ChannelAccess.java:54-56), which would silence the warning until the retry. On an underrun
    it returns its last 0.5 s again, crossfaded over 20 ms at the seam, and counts the underrun for the client's
    debug line.
  - **The signature** comes with the payload (7.1: id, family, salt, override). The client draws it and takes its
    level constants once a hero (one 8 s reference render, off-thread) and keeps them for the session.
  - **Where it sounds**: moved each tick to the circle's nearest point to the listener, overhead for sky, at the
    listener's own column on the plane for ground (tickable sounds move each tick, SoundEngine.java:236-257); with
    vanilla's directional audio on, that too tells sky from ground. Category Hostile, as today's telegraph cues
    (HeroSounds.java:168-177), scaled by `heroes.soundVolume` (FCConfig.java:305-307). `attenuation_distance` 96 in
    `sounds.json` for both tiers (default 16, MC `client/resources/sounds/SoundEventRegistrationSerializer.java:62`;
    at 64 a sky circle would fall silent before the payload's edge, 2.4); the range is max(volume, 1) x that
    (SoundEngine.java:348-349), falling linearly to zero. No client past the payload's edge plays it.
  - **In step with the circle.** A stream runs on the audio clock with four buffers queued (Channel.java:19-20,
    :128-133), so up to 2 s of sound are committed before they play, but the hit lands on game time. So the worker
    takes the stream's start from the circle's clock at the first `read`, not at `play`, and renders each stretch for
    the game time the circle's clock projects for it at the client's measured tick rate: a server at 15 ticks a
    second stretches the gathering as it stretches the circle. The stream never holds the cut (the critique, 15.4):
    past the projected hit it renders the surge's top held (the progress kept at 1, the noise and grains running on,
    nothing looped) for as long as the hit has not come. The tick the first hit lands, early or late, the instance
    reports itself stopped and vanilla stops its source that tick (SoundEngine.java:241-243), and the hit's own
    sound covers the cut. So in the game the gathering ends within the hit's tick; the 40 ms cut before
    the hit is the reference render's (the sketches and the golden test of 13.1), not the stream's. A late server
    therefore never leaves a gap in the last second. A paused game pauses both.
  - **The captions** (the critique, 15.4). Two silent static events carry them: `hero.bigmove.caption.gather`
    ("Spell circle gathers"), played at the start and once a second, and `hero.bigmove.caption.break` ("Spell circle
    breaks"), played at a stop. Each plays with `canStartSilent` (default false, SoundInstance.java:41), so vanilla
    tells the subtitle listeners even with a slider at 0 (SoundEngine.java:355-365), and each has
    `attenuation_distance` 96 in `sounds.json` as the streams do: a subtitle keeps the range of the play that
    created it, and later plays only refresh it by its text (`client/gui/components/SubtitleOverlay.java`:120-133,
    :172-179), so a caption event at the default 16 would show the caption only within 16 blocks of where it played.
    The streams do not set `canStartSilent`: with the Hostile slider or `heroes.soundVolume` at 0 vanilla skips them
    before taking a channel (SoundEngine.java:355-356), and with Master at 0 after telling the subtitles (:367-368);
    a stream that did start at a category volume of 0 would be stopped at the next tick (:265-268) after rendering
    2 s for nothing. The client also prepares no stream while any of the three is 0; the retry below picks up a
    raised slider. The captions then carry the warning's sound half (B4).
  - **At most 2 streams a listener, of either kind** (gathering or break; the critique, 15.4), the nearest
    circles'; a break pre-empts the farther stream, so a near circle's collapse is never lost to a far circle's
    gathering. A farther circle keeps its caption and its rings. If no streaming channel is free (the pool is
    shared with music and every other streamed sound, 9.2), the play is dropped without a word
    (SoundEngine.java:374-378); the client sees a tick later that the instance is not playing and tries again once a
    second from the elapsed time.
  - **The collapse**: on a stop before the first hit the client stops the gathering's instance at the stop's tick
    and plays the break on the next tick, once vanilla has released the gathering's channel at the end of its tick
    (ChannelAccess.java:47-59, run from SoundEngine.java:228); so a circle never holds two streams, and the collapse
    follows the cut by about a tick, as the circle shatters. The break renders the collapse, 1.6 s long, as it stands
    by then (counted from the stop). The sketch's interrupted render has the same quiet tick (`BREAK_GAP`, 50 ms). A
    stop after the first hit, when the circle shatters after the last called hit (7.1), plays the same collapse from
    the full state: the only stream a circle plays after its first hit.
- **Thunder and the hits are unchanged** (4.4): one roll and at most 6 cracks a volley, in the Weather category; an
  expanse, one gust (sky) or rumble (ground) from the centre and at most 6 thuds near the listener.
- **Original**: shaped noise, gliding partials and grains made by the mod's own code; no samples, nothing taken from
  vanilla or from any game, anime or manga. The vanilla sounds the first sketch listed for layering are dropped.
- **With all sound off**, the circle still counts every second down (B4).

### 7.5 Detail by distance

| Viewer's distance from the circle's nearest point | What is drawn (PROPOSED) |
|---|---|
| up to 48 | everything: the circle's three passes, the mark, the marks, bolts with branches, flashes, decor |
| 48 to 96 | the circle without its glow pass (mipmaps carry the glyphs); bolts as single quads; no marks or decor |
| beyond the area + 64 | nothing (the payload does not reach) |

Measured by the 1/16/64 extension (7.7). `HeroLod` (S/logic/hero/HeroLod.java) keeps the heroes' own detail rules; this
table is for the move's drawing only.

### 7.6 The options

- **A client config, new.** Today the mod registers only a COMMON config (S/FactionClash.java:32). A CLIENT config
  (`factionclash-client.toml`) adds `bigMoveDetail` (`full` or `reduced`: no glow pass, no branches and no decor at any
  distance; never the circle, its rim, the caster's mark or the marks).
- **A server option**: `heroes.bigMoves` (true). false keeps every tier move loading and priced as written, but refuses
  it at its start ("big moves are off on this server"): a server owner's off switch for the whole feature. README,
  BALANCE and `docs/factionclash-common.toml` follow (BM11).

### 7.7 The client budget and the 1/16/64 extension

- **Budget** (2.6): at most 1 ms a frame for a yard move's drawing and 3 ms for a base move's, on the Xvfb client. The
  circle's estimate (`tools/bigmoves/cost.py`): 1,191 line quads a pass (557 of them glyph cells; ring lines cut so a
  chord strays at most 0.02 blocks), three passes (underlay, core, glow): 3,853 quads and 15,412 vertices a frame for a
  sky circle, 3,996 and 15,984 for a ground one. One pass covers 63% of the disc, so looking straight up from inside
  about 2.9 layers of blended pixels, against 37 if each of 12 layers were a full-disc quad: why the circle is built
  from ring strips. Texels: 37 a block, one texel a pixel at 21 blocks at 1080p.
- **Instrument**: `-Dfactionclash.heroRenderStats` (`client/hero/HeroRenderer`) gets one more line, the average
  microseconds a frame of `BigMoveRenderer`, every 600 frames.
- **The extension**: the lineups of 1, 16 and 64 heroes (H2:1956, `/fc admin hero lineup`) are run again with E1 cast
  over them by the operator command, and again with E2 and E6. Pass: the effect line within budget, and the heroes' own
  time per hero no more than 10% above the same lineup without the move (PROPOSED). If the effect line goes over 3 ms,
  each band is uploaded once to a `VertexBuffer` and turned by its model matrix. The owner's PC gets the same run in the
  next play session.

## 8. Engine changes

What changes, file by file, and in which task of section 12. Paths are under S unless they say otherwise; "new" marks a
file that does not exist yet. Nothing here touches a made hero's file.

### 8.1 The hero format (BM1)

- `logic/hero/HeroDef.java`: a `Tier` enum (personal, squad, yard, base) on a move, apart from `MoveClass` (:879), whose
  `atLeast` compares by order and stays untouched; the forms `STORM` and `EXPANSE`; an `Origin` enum (sky, ground) and
  `rise`; records for the storm's fields, `falloff` and the look keys `look.storm`, `look.expanse` and `look.field` with
  their `circle` (7.1). A storm's or an expanse's class, when the file gives none, is `area`, or `ultimate` in an
  ultimate slot, never lighter (H2 6.4 infers the class from the form, H2:999-1003; its list gains the two forms, a
  change for the lead, 15.2).
- `logic/hero/HeroCatalogue.java`: a new `TIER_FIELDS` table keyed by form and tier. Today `FORM_FIELDS` is keyed by
  form alone (HeroCatalogue.java:1201-1227; a wave's radius 6-16 at :1209), a zone's radius sits in its `FormSpec` (2-6,
  :796), and `duration` (0-10) and `interval` (0.15-3) are fields shared by every form (:1587), so without the table
  E4's duration would be clamped. The reader reads `tier` first; for a yard or base move a `TIER_FIELDS` row overrides
  `FORM_FIELDS`, the form's preset and the shared fields. Its rows are the table below, the frames 0-10, 0-12 and 0-6 s,
  and `channel.interrupt` 30-80 at the base tier. Also the summon counts of 6.3 and the look keys.
- **The selector gate** (B13): `logic/hero/MoveSelector.java` skips every move with a yard or base tier, and
  `HeroEntity.readyFrom` (HeroEntity.java:695-698) ignores them, until BM12 lifts the gate.
- `logic/hero/HeroSchemaGen.java` and its committed output `docs/heroes-v2/hero2.schema.json`, rewritten with `./gradlew
  heroSchema` (HeroSchemaGen.java:18, :67), since `HeroSchemaGenTest` fails on a stale file
  (src/test/java/com/factionclash/logic/hero/HeroSchemaGenTest.java:28).

The new fields (PROPOSED ranges; each clamped with `CLAMPED` as today):

| Key | Where | Range |
|---|---|---|
| `tier` | any move | `personal`, `squad`, `yard`, `base` |
| `origin` | yard and base moves that damage, stun, push or pull enemies | `sky` or `ground` |
| `rise` | `origin: ground` | 2-4 blocks |
| `radius` | yard moves (a base move's disc is always 35) | 17-20 |
| `volleys`, `interval` | `storm` | 1-8; 0.5-3 s |
| `count`, `aimed`, `bolt_radius` | `storm` | 1-64; 0 to `count`; 1-3 |
| `delay` | `storm`; `expanse` | 0.75-2 s and at most `interval`; 1-3 s |
| `pattern` | `storm` | `rings`, `grid` or `scatter` |
| `duration`, `interval` | tier `zone` (no `delay`, 6.2) | 4-30 s; 1-4 s |
| `falloff` | `expanse`, tier `zone` | `from`: `centre` or `edge`; `floor` 40-100 |

The draft's `cover` key is gone: `origin: sky` is the draft's `cover: sky`, and the draft's `cover: ground` (a hop over
a wave's front) no longer exists as a key; the hop is the `wave` form's own dodge (B5). A move that names no origin and
harms no one (a heal field) needs none.

**Authored frames.** A tier move's `frames` in its hero file are a floor that `herogen` (BM8) builds its clip to, and
the runtime keeps the longer wind-up (2.4); that is an exception to H2 12.7's "authored only with `animations.source:
manual`" (H2:2074), for the lead to write in (15.2). Test fixtures author `frames` with `animations.source: manual` as
today.

### 8.2 The reader (BM1)

- `logic/hero/HeroReader.java` and `HeroReader2.java` read the keys of 8.1, `tier` first.
- **`TIER_RULE`** (an error; the move falls back to no tier and is reported): a tier the hero's rarity or slot may not
  carry (2.1); a second base move or a third yard move (6.1); a form not allowed at the yard or base tier (the personal
  and squad tiers allow every form of today), and `wave` at the yard or base tier ("not built yet", until BM13a, 2.1); a
  damaging tier move with no `origin`, or `rise` without `origin: ground`; `explosive` at the base tier (B10); a storm's
  `delay` over its `interval` (the interval is raised to it); a tier move's frames over 15 s (shortened, 2.4); `radius`
  on a base move (ignored: the disc is 35). Every case is a property of the file, never of where or on whom the move
  will land.
- **The least time to first damage** (2.4): a damaging tier move whose wind-up and first `delay` add to less than 8.0 s
  gets its wind-up raised with `FRAMES_RAISED`, naming the tier. The draft's `SHELTER_TIME` report, which raised a
  wind-up to fit the time targets needed to reach shelter, is gone (L7, 15.3).
- **`look.lightning` on a tier move** is ignored with a `TIER_RULE` note (4.6). Today's `LIGHTNING_ULTIMATE` note
  (HeroReader.java:1704-1708) stays as it is.
- **Artifacts.** `ArtifactReader` (`ARTIFACTS.md` 16.5, not built yet) refuses `tier`, `storm` and `expanse` on an
  active (PART LEFT OUT), and a kit mod's `count`, `radius` or `duration` never takes a tier move past its tier's ranges
  (2.1). Written into `ARTIFACTS.md` 4.4 and 16.5 by the lead (15.2); built with the artifact rounds.

### 8.3 Balance and the ledger (BM2)

- `logic/hero/HeroBalance.java`:
  - **per-receiver pricing** for the tier forms (B7): a storm is `volleys` x one bolt, an expanse one hit, a tier zone
    its pulses; never rain's count / 3 (:844-849), which stays for `rain`; the origin does not change the price;
  - **the tier factor** (1.5 or 2) in place of the zone and combo factors in `capMany` (:909-935);
  - **the tier's least wind-up, recovery and time to first damage** in the raising of frames (:737-776), naming the tier
    in the message; a tier zone's delay folded into its wind-up as every format-2 zone's is (:784-791);
  - **gaps and cooldowns**: a yard ultimate's gap at least 45 s and a base ultimate's at least 120 s, over today's
    weight gap (:239-241); a yard skill's cooldown 30-180 s, over today's floor (:862-876); a tiered summon's gap at
    least the larger of the pack's lifetime and twice its weight (6.3). All derived, so none is a report;
  - **summons** (6.3) in the count check (:409-418).
- `logic/hero/UseLedger.java`: the tier factor in the runtime cap (:46-70), so what a receiver takes at runtime is held
  to what the balance priced.
- The acceptance test (13.3) pins all of it: E1, E2 and E6 load with no report at all.

### 8.4 Areas and pure rules (BM3)

- **New `logic/hero/BigMoveArea.java`** (pure): the area from the aim (2.2): a yard circle round the caster, or the base
  disc of 35 round the aim column; its plane (the aim surface, capped at the caster's ground + 1 for a ground origin)
  and height (plane -12 to +17); the inside test by a body's box; the cast range (24, flat) and the caster's stance
  (B3); the sight test's acceptance (the clip's hit is the aim block on its UP face, from block values the caller reads
  with its `isLoaded` guard, B14); the share of a walls box or a lair's ground a disc or circle covers, for the launch
  line and the tests, never for a refusal.
- **New `logic/hero/BigMoveRules.java`** (pure): the origin's tests from heightmap and height values (covered for sky;
  above the level for ground, with the airborne rule of 0.5); B1's aimed order; the pattern marks and their turn from
  volley to volley; the volley schedule; the receivers' ceiling; falloff; the day cooldown as arithmetic over game time
  (24000 ticks); the circle's ring count and lighting times, the gathering's clock (its progress, surge and collapse
  from the payload's times) and the cues a listener plays (7.3, 7.4, 9.2); a column's floor for a ground origin from
  block values (0.5).
- **New `logic/sound/GatherSynth.java`** (pure, no Minecraft class): a hero's gathering signature drawn from its id,
  family, salt and override, its level constants, and the samples of 7.4 rendered block by block from any time: the
  Java port of `tools/bigmoves/gather_sound.py`'s `signature`, `constants` and `render`, held to it by 13.1's golden
  test.
- `hero/HeroForms.java`: a new `inArea` query that tests the shape and the origin first and cuts to the ceiling after
  (2.3). Today's `near` (:103-108) stays for the other forms. Its cut to the 16 nearest before the shape test also
  starves today's waves and cones in a crowd (a wave's front asks `enemiesNear` for the whole disc,
  HeroCombat.java:1276, and gets the 16 nearest, most already hit): noted for the lead, not changed here. A tier wave,
  when BM13a builds it, tests the ring at its front inside `inArea` before the cut, with a ceiling of 64.

### 8.5 The runtime (BM4a, BM4b)

BM4 is split in two, each with its own GameTests (12.1).

**BM4a: the strike itself** (GameTests 1, 2, 7, 10, 14, 16, 20):

- `logic/hero/MovePlan.java`: a storm's volleys as plan hits at `interval` (4.3); a tier zone's pulses; the 600-tick
  plan (:45) holds.
- `hero/HeroCombat.java`: `StormFlight` and `ExpanseFlight`, flights like `RainFlight` (:1297-1333): marks shown,
  landing on one tick; loaded-only reads for marks and bolts (B14); the origin's test per receiver; `reset` (:642-654)
  clears them at death as it clears rain today, and `interrupt` (:608-639) leaves what is called to land.
- `logic/hero/EffectRouting.java`: `STORM` and `EXPANSE` in `FORMS` (:82-84), so `runs` accepts them (the selector gate
  of BM1 still keeps them from being picked), and their receivers in `receivers` (:40-48).
- `hero/HeroUse.java` and `hero/HeroEffects.java`: a tier use carries its `BigMoveArea` beside today's circle
  (HeroUse.java:40-42, :66-70); `ALLIES_IN_AREA` asks it through `inArea` (ceiling 128) instead of `alliesNear`
  (HeroEffects.java:89-90); an expanse's and a tier zone's hits go through `HeroDamage.dealUnblockable` as a zone's do
  (HeroEffects.java:150-155); a tier form skips the per-apply `HeroSounds.impact` (HeroEffects.java:113-115).
- `hero/entity/HeroZone.java`: a tier zone asks the area for its receivers; `HeroCombat.zoneStarted` (:1187-1193) never
  ends a tier zone to make room.
- The damage's origin and knockback (8.6).

**BM4b: presence, aim, limits and the record** (GameTests 4, 6, 9, 13, 17, 19):

- `logic/hero/MoveTiming.java`: a new interrupt `OUT_OF_RANGE`, stopping a move in its wind-up or active part, beside
  today's stops (:162-173). `TARGET_LOST` does not stop a tier move: its area is fixed, not its target. A tier move's
  playback is held at 1.0 at most (2.4). `HeroCombat.timingFor` (:441-463): for a tier move, the longer of the file's
  and the clip's wind-up (2.4).
- `hero/HeroCombat.java`: the aim at the start (sight by `level.clip` with `ClipContext.Block.COLLIDER` and `Fluid.NONE`
  from the eyes to the aim's top-face centre, each block it crosses read only where loaded; the range); the range and
  stance check every tick of the wind-up and the active part (B3); the creeper evade held off during a tier move (B3);
  the 30 s wait after a refused start (B8); the launch log line `[BigMove] ...` (B8), the receivers struck, covered or
  above and fighting counted. The speech (B4): the start path (:517-524) skips the line and the default for a tier
  move, and the first landed hit or pulse speaks them; `HeroEntity.speak` and `say` (HeroEntity.java:865) drop every
  other line while the hero's tier move has not landed, and the intro title waits for the hit.
- `hero/HeroUse.java` and `logic/hero/MoveSelector.java`: a `Pick` that carries an aim point (`MoveSelector.Pick`), and
  a use that carries its `BigMoveArea` (HeroUse.java:40-42, :66-70), so the command (8.8) and later the selector (8.10)
  hand the aim to the run. Today `forceMove` passes only a move id and a null target (HeroCombat.java:571-579).
- `campaign/HeroState.java`: the hero's day cooldown, the game time of its last landed base move, saved with the hero's
  state beside `lastEscapeAt` (:63-67), so a death and a revival do not reset it.
- `logic/hero/SummonRules.java` and `hero/HeroSummons.java`: `perUse` and the per-hero cap take the move's tier and the
  hero's rarity (SummonRules.java:22-28, :40-58), and `HeroSummons` passes them (HeroSummons.java:124) (6.3).

### 8.6 Hits: where they come from (BM4a)

- **Knockback from the move's origin.** Today knockback pushes away from the hero (`HeroEffects.java:401-422`). A tier
  move pushes from its own origin: a bolt's landing point, an expanse's centre, a zone's centre. For a hero's ordinary
  moves nothing changes.
- **The damage's position.** A hero's damage source today names the hero as what struck (`HeroDamage.source`,
  `HeroDamage.java:70-72`), so its position is the hero's. A bolt's source adds its landing point, through vanilla's
  four-argument constructor (MC `world/damagesource/DamageSource.java:37`; `getSourcePosition` prefers it, :117-123).
  Shields then block by where the bolt lands (B7). The same position also moves vanilla's own small hurt knock (0.4) to
  the landing point (MC `world/entity/LivingEntity.java:1213-1225`), which agrees with the knockback's origin.
- **Unblockable from above or below.** An expanse's and a tier zone's hits come down onto, or up into, each receiver:
  they go through `HeroDamage.dealUnblockable` (HeroDamage.java:210-217), as a zone's already do, so a shield raised
  toward the caster does not stop E2 or E6 (B7; GameTest 10).
- **Armour applies** to the hit damage types (only `hero_arcane` bypasses it:
  `src/main/resources/data/minecraft/tags/damage_type/bypasses_armor.json`).

### 8.7 Warnings and drawing (BM5)

- **New `net/BigMovePayload.java`**: the payload of 7.1, registered in `net/FCNetwork.java` (:20-24), with a server-side
  record of what was sent to whom, like `HeroTelegraphs.Sent` (HeroTelegraphs.java:57-65), for GameTest 12.
- **New `client/hero/BigMoveRenderer.java`**: the magic circle (7.3), the caster's mark, the rim, the marks, the bolts
  and the sweep; installed by `client/ClientSetup`. It hooks `RenderLevelStageEvent` (NF
  `client/event/RenderLevelStageEvent.java:37`, stages :151-207), as today's decals do at `AFTER_PARTICLES` with
  `RenderType.debugQuads()` (HeroDecalRenderer.java:70-71, :85). That way is not enough for a sky circle: clouds are
  drawn after the `AFTER_PARTICLES` stage, which is dispatched at MC `client/renderer/LevelRenderer.java:1185` and
  :1203, and would paint over it under Fast and Fancy, and under Fabulous a layer with no depth of its own sorts wrongly
  against clouds and weather (the transparency shader merges five side targets, each with one colour and one depth a
  pixel; the translucent and particles targets start from the scene's depth, :1174-1175, :1180-1181). **Route A**, tried
  first: vanilla lightning's way, render types with output `WEATHER_TARGET` (MC
  `client/renderer/RenderStateShard.java:321`) and colour-and-depth write (lightning does so, MC
  `client/renderer/RenderType.java:526-538`), drawn at `AFTER_WEATHER`. **Route B**: output `PARTICLES_TARGET`
  (RenderStateShard.java:312), like `NeoForgeRenderTypes.TRANSLUCENT_ON_PARTICLES_TARGET` (NF
  `client/NeoForgeRenderTypes.java:32`, :322-333), at `AFTER_PARTICLES` with depth write on. Known catches: one weather
  layer a pixel (rain and the circle merge); additive passes also add alpha, which darkens what is behind in the
  Fabulous composite. Three passes with `DefaultVertexFormat.POSITION_TEX_COLOR` and the `position_tex_color` shader (MC
  `client/renderer/GameRenderer.java:1408`): an underlay (TRANSLUCENT, the dark backing colour, alpha 0.95), the core
  (ADDITIVE) and a glow (ADDITIVE on the blurred atlas); `NO_CULL`, since the builder culls by default
  (RenderType.java:1336-1343) and the sky circle is seen from above too. The shader discards alpha under 0.1, so
  additive passes keep alpha 1 and set brightness by colour. If either catch bites, a mod core shader
  (`RegisterShadersEvent`, NF `client/event/RegisterShadersEvent.java:27`). BM5's first check: Fast, Fancy and Fabulous,
  by day and by night, with rain and clouds, the sky circle seen from below, beside and above, the ground circle through
  glass and water (study facts, rechecked by BM5).
- **The atlas**: one texture made once by `magic_circle.py` and committed with its glyph list (7.3), with a blurred twin
  for the glow; uploaded by a small `AbstractTexture` that builds 4 mip levels with `MipmapGenerator.generateMipLevels`
  (MC `client/renderer/texture/MipmapGenerator.java:20`), since `SimpleTexture` uploads level 0 only
  (`SimpleTexture.java:52`). About 486 KB for both in the jar.
- **The sound** (7.4): new `hero/client/GatherSound.java`, the tickable gathering instance whose `getStream` returns
  an `AudioStream` over `GatherSynth`, the collapse stream and the silent caption refresh, run from the payload on the
  circle's clock (`ClientTickEvent.Post`); `hero/HeroSounds.java`, `assets/factionclash/sounds/hero_sfx.json`,
  `sounds.json` and the lang file: the events `hero.bigmove.gather` and `hero.bigmove.break` (`"stream": true`) and
  `hero.bigmove.caption.gather` and `hero.bigmove.caption.break` on one silent placeholder Ogg, the captions, the
  thunder, gust and rumble sounds. The stream's samples come from a ring a client worker thread fills (7.4).
- `config/FCConfig.java`: `heroes.bigMoves` (7.6). **New `config/FCClientConfig.java`**: `bigMoveDetail`, registered
  beside the COMMON config in `FactionClash.java:32`.
- `client/hero/HeroRenderer.java`: the effect line of `heroRenderStats` (7.7).
- No text is sent before a strike's first hit (B4): `HeroTelegraphs` sends the payload only, and the caster's speech
  waits for the hit (BM4b).

### 8.8 The operator command (BM6)

- `command/HeroCommands.java`: `/fc admin hero strike <hero> <move> [<pos>|look]`, through a variant of
  `HeroCombat.forceMove` (HeroCombat.java:571-579) that passes the selector gate (B13) and nothing else, with a `Pick`
  carrying the aim (8.5). `<pos>` is a `BlockPosArgument` read with `getLoadedBlockPos`, which refuses an unloaded or
  out-of-world position (MC `commands/arguments/coordinates/BlockPosArgument.java:32-46`; already used at
  HeroCommands.java:34, :223-224); `^ ^ ^n` aims n blocks ahead of the operator's eyes. `look` takes the block the
  operator looks at (`pick(128, 1, false)`, MC `world/entity/Entity.java:1599-1604`): the operator's sight chooses the
  spot, and the hero's own sight check still runs. With no position the command uses the selector's aim function
  (8.10), which aims at an enemy the hero sees or at a target its faction knows, and refuses only when it finds no aim
  ("the hero sees no enemy and knows no target in reach; give a position").
- The hero must be loaded and on the ground. It need not be fighting or see any enemy: a yard or base move may start
  out of a fight, at a surface the hero sees (the lead's choice in the critique, under L7: a base move needs no seen
  enemy). That is an exception to H2 6.18's "a hero's moves run only in fights" (H2:1514), of the kind H2 already makes
  for an explosive move against a raid's breach spot (H2:1514-1516); a change for the lead (15.2). In a fight, its
  opening gap holds as for any ultimate (H2 6.3); out of one there is no gap to wait. The move must be a tier move of
  its kit. Every check of B3
  (aim seen, range, stance) and B8 (energy, gap, day cooldown) runs as for a hero's own cast, plus H2 6.18's own-side
  test for a yard explosive zone (B10). The command prints the first that fails in plain words ("the hero has 40 of 100
  energy", "the hero does not see that spot", "that spot is 31 blocks away; the move reaches 24", "that spot is not
  loaded", "the hero struck 6000 ticks ago; its move is ready in 18000", "the opening gap has 3 s left"). On success it
  prints the disc's centre, the bases it covers, the caster's distance and the time to first damage.
- The command does not skip the wind-up or any warning; it only chooses the moment and the spot.

### 8.9 The cover reaction (BM7) and the climb (BM14)

- **New `combat/TakeCoverGoal.java`** (beside `CivilianFleeGoal`) and **new pure `logic/combat/CoverRules.java`**: for a
  sky strike, the nearest covered standing cell an NPC can reach (a building's floor through a door, a gate's covered
  cell, a tree's shade), shared out so no cell takes more than one body; moved to at a player's sprint, 1.3, as
  `CivilianFleeGoal` flees (CivilianFleeGoal.java:109, :115), starting 1.0 s after the NPC perceives the move (B1); held
  until the move ends, then back to work. Cells with a lethal edge behind them are skipped while a pusher is near, as
  `breaching.md` 8.1 asks of every cover spot (`EdgeSafety`, S/logic/combat/EdgeSafety.java; `breaching.md`:300-306).
  For a ground strike, the nearest reachable standing top at or above the level (none in a starting settlement, 5.4),
  else out of the disc if that is nearer in time, else the climb (below).
- **Who takes cover, who fights** (one rule for every faction NPC, defenders and raiders alike):
  - an NPC that is fighting (0.5) when it perceives the move keeps fighting and stays exposed;
  - an enemy of the caster outside the area that perceives the circle and is not fighting does not walk into the area
    until the move ends (B1): a path that would enter it waits at its edge;
  - a guard of a base the disc covers that perceives the circle sees the caster's thread (B3) and is sent at the caster
    by the alarm; it does not take cover, is not held by the melee leash while the caster casts, and an archer keeps
    that caster as its focus through the wind-up (as it keeps an airborne hero, NpcRangedAttackGoal.java:41-45) rather
    than switch to a weaker enemy;
  - every other NPC that perceives the move takes cover: workers, guards with no fight and no way to the caster, and
    raiders, who may enter an enemy building through any door, as a player can;
  - heroes follow the same rule: a hero that is fighting (0.5; a hero using a move on an enemy it sees counts as an
    archer shooting) fights on, any other takes cover.
- **The alarm and the cover hold.** `campaign/FactionDirector.java` gets a cover mode for the alarm of any base whose
  walls box the disc covers in part (B4), sending no text. A winding-up tier caster, inside the walls or out, is handed
  to every guard of that base that perceives the circle, as an intruder at the heart is (`want = atHeart ? guards.size()
  : 2`, FactionDirector.java:511); those guards are exempt from the cover hold, and every other guard holds cover (the
  heart alarm does not pull them out). Today's alarm box is `BaseLayout.HALF + 4` (:477), which ignores a GameTest's
  `testHalf`; the cover mode reads the disc, and the gap in today's alarm is noted for the lead.
- **The climb (BM14, new)**: the NPC climb reaction, a player-like ability and never a condition for a ground strike
  (L7). An NPC that perceives a ground circle and is not fighting, with blocks enough for the rise in its backpack,
  steps out of doors if inside and pillars with `PillarClimb` (S/work/PillarClimb.java) up to the level; its pillar in
  its own yard is allowed for the strike's length (today `Reach.mayPlace` forbids it, Reach.java:169-190) and taken down
  after, the blocks back to the backpack. Who carries blocks today (study, not re-read): guards up to 8 dirt or
  cobblestone when the storehouse keeps 64 (S/work/GuardJob.java:510-534), scouts dirt (S/work/ScoutJob.java:304-308),
  woodcutters dirt for a tall tree (S/work/WoodcutterJob.java:274-278); miners and builders only when their cargo is
  stone or planks; others none (`DigOut.blockSlot`, S/npc/DigOut.java:335-347, :402-409). BM14 may have every worker
  stock 4 dirt as guards stock theirs. Otherwise it walks to the nearest reachable top at or above the level, else it
  stays.
- **The hop.** No NPC hops a wave front today; BM13b builds the jump reaction as a player-like ability. It is no
  condition for anything: tier waves open when BM13a has built them (2.1).

### 8.10 The selector and the war (BM12)

- `logic/hero/MoveSelector.java`: the gate of BM1 is lifted, for heroes at home and on raids together (B13). Today a
  move needs a target in sight and reach (:572-577, :742-753), and a hero's moves run only in fights (H2:1514). A tier
  move needs instead only its own fixed checks: energy, the 120 s gap, the day cooldown, the stance, and an aim point
  it sees within 24 (8.5); no enemy in sight and no fight (B9, 8.8). **The aim function**: its candidates are
  - for each enemy the hero sees (line of sight) within 24 + 35: the ground column under it when the hero sees that
    column's top within 24, else the seen top face within 24 nearest that enemy, searched along the line toward it;
  - the centre of each seen cluster, kept when its top is seen within 24;
  - for each target its faction knows within 24 + 35 (a settlement or a lair its scouts reported, `recon.md`; B9): the
    seen top face within 24 nearest that target's centre, the centre itself when the hero sees it, else for a base
    behind a shut wall its wall's foot.

  Every candidate is a top face the hero sees within 24. Each is scored by the seen enemies inside its disc, exposed
  ones first, then by the share of a known target's walls box or lair ground inside it (what the faction knows of the
  place, never who stands in it), ties to the nearer point; the own side and bystanders are never counted (nor ever
  hit, B2). Cost: at most 64 seen enemies and 8 known targets, about 72 x 72 distance tests, and at most 64 clips of
  24 blocks a pass, spent on the candidates nearest the hero first (PROPOSED).
- **What the selector never does** (L7): it has no least number of enemies, never reads cover cells, the time enemies
  need to reach cover, their health or whether they are ready, never needs an enemy in sight, and never waits for, or
  spares, the enemy. Weighing whether its own strike will do anything (seen enemies inside the disc, or the share of a
  known target it covers) is the hero's own interest, as a leader weighs its chance before it commits (HANDOFF item
  24). A base it cannot see into it reaches only through a seen surface, such as the wall's foot; a known target's
  position is knowledge, its aim is sight (B9).
- `hero/HeroRaid.java` and `logic/hero/WallEntry.java`: a raiding hero with a base move may take a `STRIKE` goal: to
  stand where it sees an aim within 24 whose disc covers the most of the raid's target (inside the target's walls, in
  or near a gateway, or outside aiming at the wall's foot) and cast there, with or without an enemy in sight, as H2
  6.18's breach blast acts in a raid goal (H2:1514-1516); with the leaders' raids (task L4).
- `logic/campaign/Sightings.java`, `campaign/FactionDirector.java` and `logic/campaign/Reserve.java`: the flag on a
  known hero and the plan term (10.3).

### 8.11 Saving

Flights are not saved today; a tier move cut by a save and reload is lost (B3). The day cooldown (in `HeroState`) is
saved, so neither a restart nor a revival grants a second base move within 24000 ticks. Nothing is saved per base: there
is no base lock (B8).

## 9. Performance

### 9.1 Budgets

The budgets of 2.6 (server, the move's own time: 0.5 ms a yard move's busiest tick, 2 ms a base volley's tick,
0.1 ms its other ticks; client: 1 and 3 ms a frame; network: 2 KB a volley a player). What makes them reachable:

- one area query per volley or pulse, shape and cover first (2.3), at most 64 or 128 receivers;
- heightmap reads only, one per bolt and one per receiver, in loaded chunks only (B14);
- one payload per volley; no entity per bolt; no sound packet per bolt (4.4) or for the gathering (7.4);
- no block change at all.

### 9.2 Sounds and particles on the client

- A volley plays one roll and at most 6 cracks a listener (4.4). The client mixes a fixed number of sounds at once:
  `com/mojang/blaze3d/audio/Library.java` (NeoForge 21.1.209 sources, not under `net/minecraft`) takes the device's mono
  sources (30 when the device does not say), makes the streaming pool their square root clamped to 2-8 and the static
  pool the rest clamped to 8-255 (:92-96, read in source this round): 8 streaming and 247 static at OpenAL Soft's 255
  sources, 5 and 25 at the fallback of 30. A full pool drops a new sound without a word outside the IDE
  (`CountingChannelPool.acquire`, :286-293; SoundEngine.java:374-378). Six cracks and a roll fit either static pool. A
  GameTest cannot count them: a headless server has no sound engine, and each client schedules its cues from the
  payload. So the count is held by a unit test of the cue schedule in `BigMoveRules` (8.4: from a payload and a
  listener's position, one roll and at most the 6 nearest cracks a volley, one stream a circle and at most 2 streams a
  listener of either kind, gathering or break) and measured by the F3 count of sounds playing on the Xvfb client in the
  1/16/64 extension (7.7, 9.3).
- The countdown adds one stream a circle on the streaming pool and at most 2 a listener, gathering and break counted
  together (the nearest circles; a break pre-empts the farther stream), and a silent caption refresh a second on the
  static pool (7.4). A circle never holds two streams: its break asks for a channel only a tick after its gathering
  was stopped, once vanilla has released it. The gathering stops at the first hit's tick, and the cracks are static
  sounds, so they never compete with it for a channel. With the Hostile or Master slider or `heroes.soundVolume` at 0
  no stream is prepared at all (7.4).
- Warnings are quads, not particles (7.1), so a full particle buffer never hides one.

### 9.3 Instruments

- **Server**: the launch line (B8) carries the move's own time on its busiest tick, taken with `System.nanoTime`
  round the flight's step, as `HeroEntity.tickStats` (HeroEntity.java:1168-1172; the sixteen-hero tick timing of the
  A3-A6 review, HANDOFF:962-963) times a hero's tick and its fight runtime; tickStats is read during a strike too.
- **Client**: the effect line of `heroRenderStats` (7.7) and the F3 screen's count of sounds playing (vanilla's
  debug line, MC `client/sounds/SoundEngine.java:492-493`).
- **Network**: the payload's size is logged at the debug level with the launch line.

### 9.4 How often, and what it does, in a campaign

`tools/sim.py` reads the `[BigMove]` lines and reports per in-game day: launches, outcomes (landed, stopped, refused,
with the refusal's reason), receivers struck, covered or above the level and struck while fighting, deaths, and the
busiest tick; and per base: landed strikes a day and the days a base met two or more (5.5). Before the selector (BM12)
the number is whatever the operator fires; after it, the ceiling is one base move per base-tier hero in any 24000 ticks
(B8), and nothing caps strikes per base (L4): with raids every 36000 ticks at most (FCConfig.java:198-199), a base meets
at most about 0.67 strikes a day per hostile base hero, if every raid comes to it (an upper bound, 5.5). The measures
that matter are 5.7's: the fighters struck (the strike does something) and the non-fighters covered or above the level
(the warning is seen). They are reported, never fed back into the move (L7).

### 9.5 The GameTest smoke

GameTest 15 (13.2) casts E1 by the operator command's code path over 100 dummies inside a `testHalf` 8 base, then
E2 over 130 to reach the ceiling of 128. The dummies have no AI and health enough to live through every volley, so
the measure is the move, not 64 deaths in one tick (the death path can be timed apart if wanted). It asserts the
move's own nanoTime on each volley's tick (the launch line's number, or tickStats' fight part on that tick, as
`HeroReviewGameTests` asserts per-tick limits on tickStats, HeroReviewGameTests.java:713-744) under 2 ms, averaged
over the volleys so one slow tick of a shared machine does not fail it; at most 64 receivers a volley and 128 for the
hit; one payload a volley; no entity added but the dummies. The whole server tick, which the dummies' own ticks and
collisions dominate, is measured by the scaling leg instead (9.6).

### 9.6 The scaling leg

HANDOFF section 6 already plans it (HANDOFF:1726-1730: "The leg also runs one base-scale hero move ... on a full
base: tick time during the strike and the client frame time"), after the lair round. Casting E1 and E2 needs the
operator command (BM6), so the leg's big-move pass runs inside BM9, after BM6, on a full settlement: the server tick
during a volley within 2.6's budget above the leg's mean for that base count, and the client's effect line within 3
ms. The rest of the leg is unchanged (the lead rewords HANDOFF:1729-1730, 15.2). The plan term (10.3) is measured in
BM12's campaign, not in the leg.

## 10. Balance and the war

### 10.1 What a base move costs its hero

- 100 energy, spent at the start; at least 120 s since the hero's last ultimate (2.5).
- One base move per 24000 ticks for the hero: the day cooldown (B8).
- A channel of 65% that a full garrison going at a caster inside the walls, or six archers, breaks before anything is
  called at level 1, and a smaller garrison does not (B6). At a caster in the gateway only a garrison that happens to
  hold a stopping share at that gate's post breaks it (odds about 0.3 for nine); at one 8 out on the road, almost
  never. A caster outside a shut wall is not reached in time, and covers at most two thirds of a base.
- 6.0 s or more of wind-up on the ground within 24 of an aim it sees, with its mark showing where it stands (B3), and
  3.0 s or more of recovery after.
- Per receiver at most 60 damage at level 1 (2.5), growing with ability power; each hit at most 40, each hit on a hero
  at most 12% of its health.

What it can do in the open, by the caster's level (vanilla's armour rule, MC `world/damagesource/CombatRules.java:
16-29`, no enchantments; a player has 20 health, as has a faction NPC without the vitality affix, S/npc/FactionNpc.java:
144). Ability power grows 2% a level for E1's controller (`MYSTIC`) and 0.5% for E2's vanguard (`TOUGH`)
(HeroCatalogue.java:714, :735-738, :1103; HeroRules.java:58-60; `numbers.py` part A):

| Armour | E1 a bolt: level 1 / 10 / 30 | E1: the bolt that kills, 1 / 10 / 30 | E2 the hit: level 1 / 10 / 30 |
|---|---|---|---|
| none | 12.0 / 14.2 / 19.0 | 2nd / 2nd / 2nd | 20.0 / 20.9 / 22.9: dead at every level |
| leather | 11.3 / 13.4 / 17.9 | 2nd / 2nd / 2nd | 18.9 / 19.7 / 21.6: dead at level 30 |
| iron | 7.7 / 9.7 / 14.8 | 3rd / 3rd / 2nd | 16.0 / 17.1 / 19.6 |
| diamond | 3.8 / 4.8 / 7.4 | alive / alive / 3rd | 8.0 / 8.5 / 9.8 |
| netherite | 3.6 / 4.4 / 6.7 | alive / alive / 3rd | 7.2 / 7.7 / 8.8 |

Under a roof (a sky strike) or above the level (a ground strike): nothing. A hero hit by E2 takes at most 12% of its
health; the rest goes to poise. So an exposed body without armour dies to E1's second bolt or to E2 at any level; an
iron-armoured one survives E2 and dies to E1's third bolt, its second at level 30; a diamond-armoured player survives E1
until the caster is near level 30. E6's hit, 20 at level 1 from the ground, does what E2's does: no armour dies, iron
lives.

### 10.2 Who it favours

A hero's base move is strongest at home: the base's own people know their houses and hear their own alarm, the raiders
inside the walls are in the open, farther from cover they may enter (5.4), and a defending hero in its gateway sees the
raiders in the field. With no lock on a base and the hero's cooldown running on 24000 ticks, the cooldown does not bind
in defence: once heroes choose these moves, every raid on a base whose base-tier hero is home with its move ready may
meet a strike. In attack, a raiding hero strikes the whole base only from inside the walls or at an open gateway, where
a garrison reaches it in time only from the yard or that gate's post; nearly all of it (97%) from 8 out on an open
gate's road, where almost no garrison does; or two thirds of it from outside a shut wall, with no enemy in its sight,
where none does (B6).

So this design ships the two halves together (B13): BM12 lets heroes at home and heroes on raids choose tier moves in
the same step, with the leaders' raids (task L4), and no home hero strikes on its own before raiding heroes can. That is
this design's choice of build order, so the big moves do not tilt the war toward the defender on their own; it is not a
rule any strike checks. It was chosen while item 14's hard defence stood ("Its fine to keep a hard defence, i believe
as more tools and hero presence are introduced things will change"); the owner has since ended it: "1 they can still
build the defenses  and traps with what they have, and the attackers may use any tool to invade the base" (HANDOFF
item 24, last bullet, 2026-12-10). Keeping the two halves together is now the lead's and this design's choice for
equal timing, not a reading of the owner's words, and whether to keep it is for the lead (15.2). Two things price it,
and none caps it (B12):

- **The campaign's measure** (PROPOSED): in BM12's campaign, settlement raids launched per day and won per day are
  reported beside the last campaign's (1-2 of 11-15 taken, `knowledge.md`:362-370; HANDOFF:1909-1910). The draft's gate,
  which raised the selector's threshold for a home strike if raids fell, is removed: it would have held a strike back to
  spare the raiders (L7, 15.3). If raids fall, the war council's pricing (10.3) is what answers.
- **The plan term** (10.3), so a council stops sending parties a strike will break.

### 10.3 What the council and the scouts learn

- **The flag.** A faction's known heroes (`Sightings.Known`, S/logic/campaign/Sightings.java:81: kept by hero id, never
  aged out, at most 64, saved as `knownHeroes`; `recon.md`:870-871) gain a saved field: the game time this faction's
  people last saw that hero cast a base move. It is learnt as every hero sighting is (`recon.md`:885-890): a member at
  home sees it at once, a scout or another member away carries it home, a recon watch reports it. Nothing else sets it:
  a faction knows of a base move only by seeing one (B9). Not the recon's hero map (`Intel.Recon.heroes`,
  S/logic/campaign/Intel.java:82), which holds one watch's heroes and is replaced by the next (`recon.md`:658-662).
- **The term.** When the plan against a target holds a flagged hero, counted by the watch or "known, assumed home"
  (`recon.md`:857-870), the council expects a landed strike to take a share of its party: the plan's power gains that
  share of the party's power (`war.bigMoveWeight`, PROPOSED 25%, 0-100), added after the soldier backbone
  (`HeroRules.countedPower`, Reserve.java:185-192), so a thin garrison does not cap it and a hero alone, which the
  backbone counts at nothing (Reserve.java:86-89; `recon.md`:879-880), still prices its strike. Each flagged hero
  counts, so two base heroes at one target count twice (5.5). That is a named exception to H2 8.1 rule 1 (H2:1806) and
  to `recon.md` 5.5's backbone line (:798), for the lead to write in (15.2).
- **Where 25% comes from**: 5.7's first measure, a quarter of the fighters in the area struck, and struck nearly means
  killed for a soldier (10.1). **How it is measured**: repeated `/fc admin raid` against a base whose home hero carries
  E1 and against the same base without it, once BM12 lets the hero choose it; the share of the party lost to the strike
  sets the weight; then BM12's campaign checks it with the councils' own raids, by `sim.py`'s council and big-move
  lines.
- **Hero power is unchanged.** `HeroRules.heroPower` (HeroRules.java:527-537) is not raised for a base move; the term
  prices the strike where it applies.
- **Offence.** A council may count its own hero's ready base move as part of a party; that term is designed with BM12,
  with the leaders' raids.

### 10.4 Against the boss heroes, and the Hollow

- The Wither and the Ender Dragon are made heroes (`MADE_IDS`) and keep their kits. A new legendary hero with a base
  move reaches farther than either. That is noted for the lead, not changed here.
- Lair raids already win: both lair raids of the knowledge campaign won without a loss (`knowledge.md`:369-370), and the
  recon campaign's lair raid won (HANDOFF:1515). A strike over a lair's ground makes lairs weaker still, since their
  monsters have no cover reaction yet. That is allowed from the start (L7): the draft's refusal of lair strikes until
  BM0, and its bar on lair heroes carrying base moves, are removed. BM15 gives lair monsters a shelter rule (into the
  hall or the nests) as a capability, and BM9's campaign reports the effect of lair strikes on the Hollow's defence
  (9.4); the Hollow is priced like any target, not spared.

## 11. Example moves

Six original moves, written as hero data under the rules above. E1 and E2 are the owner's two examples and the
acceptance test (0.2); E6 is a strike from the ground (the owner's answer 2). Each names the hero that would carry it
only by rarity and role: these are examples of the format, not roster rows. All numbers are at level 1, with
`heroes.powerScale` 100 (10.1 gives levels 10 and 30). The `frames` written here are the floor `herogen` builds each
clip to (8.1); the load test reads them in test heroes with `animations.source: manual` (13.3). A move's `line` is the
hero's speech (chat to players within 32 of the hero and a text display over its head, `docs/heroes/HERO_FORMAT.md`:
985-987); for a tier move it is spoken when the first hit lands, never at the start (B4): flavour with the strike, never
a warning, and none of these lines tells anyone where to hide.

### E1. Tally of the Open Sky (the many thunderbolts)

A legendary controller's ultimate, base tier, from the sky. The hero plants a chalk-white staff and taps it once a
second, in silence, while its pale violet circle fills overhead; then at each tap a volley of straight, pale violet
bolts falls, every one a tally stroke, and the fourth volley lands across the first three as a tally is closed. The hero
speaks its line as the first volley lands.

```json
"ultimate": {
  "id": "tally_of_the_open_sky",
  "name": "Tally of the Open Sky",
  "form": "storm",
  "class": "ultimate",
  "tier": "base",
  "origin": "sky",
  "volleys": 4,
  "interval": 1.0,
  "count": 32,
  "aimed": 32,
  "bolt_radius": 2,
  "delay": 1.0,
  "pattern": "rings",
  "channel": { "interrupt": 65 },
  "frames": { "windup": 7.0, "active": 4.0, "recovery": 3.0 },
  "effects": [ { "type": "damage", "amount": 12, "element": "shock" } ],
  "look": { "storm": { "color": "pale_violet", "branch": "straight", "circle": { "star": "9/2" } } },
  "line": "Four strokes. Count them."
}
```

| Check | Value |
|---|---|
| Loads as written | no report: 32 bolts a volley, 4 volleys, 12 a bolt |
| Per receiver | 4 volleys x 12 = 48, under the base cap of 60 |
| Weight and gap | 12 x 1.5 x 4 = 72; the weight gap 60 s, raised to the base tier's 120 s |
| Timing | wind-up 7.0 s; volleys called at 7.0-10.0 s (`delay` 1.0 = `interval` 1.0); first damage at 8.0 s; 14.0 s |
| Where | a disc of 35 round a spot the hero sees within 24 (2.2) |
| Aimed at | a base's centre from its yard or gateway (all of it); 8 out on its road (97%); a wall's foot (62-64%) |
| Dodge | `sky`: under a roof; at a sprint a defender's worst is 5.3 s (5.4) |
| Leaving | in the open, 7.2 s from the centre; from a yard, median 6.7 s, worst 9.7 s, 19% not out by 8.0 s (5.4) |
| Stopping it | 65% of 130 health by 7.0 s: inside the walls, a garrison of nine or six archers do (B6) |
| Not stopped | by four or five (2-3 volleys land); in the gateway, unless 2+ swords are at that post; outside, by any |
| Reaches | up to 32 exposed enemies a volley, a different 32 each volley in a crowd; spare bolts on the rings |

The 14.0 s in all is 28 s at the slowest playback of 0.5, inside the 30 s plan. Originality: not a ring of drums or of
crystals round a town, not one bolt on every enemy of the map, not a dragon of lightning, not a summoned storm god's
judgment. The look is a counting gesture and straight strokes.

### E2. The Sky Leans Down (the whole base in one hit)

An epic vanguard's ultimate, base tier, from the sky. The hero sets both palms on the ground; its slate-grey circle
fills ring by ring overhead and darkens the sky under it, its eight rings counting to 8.0 s as E1's do: at 6.5 s its rim
locks (the final tell starts), the last second flares, and then the air itself presses down on everything in the open:
one downburst over the whole disc, dust rising from every exposed block.

```json
"ultimate": {
  "id": "the_sky_leans_down",
  "name": "The Sky Leans Down",
  "form": "expanse",
  "class": "ultimate",
  "tier": "base",
  "origin": "sky",
  "delay": 1.5,
  "channel": { "interrupt": 65 },
  "frames": { "windup": 6.5, "active": 1.5, "recovery": 3.0 },
  "effects": [
    { "type": "damage", "amount": 20, "element": "physical" },
    { "type": "effect", "id": "slowness", "level": 2, "seconds": 4 }
  ],
  "look": { "expanse": { "color": "slate", "circle": { "star": "8/3" } } },
  "line": "Stay standing, if you can."
}
```

| Check | Value |
|---|---|
| Loads as written | no report: one hit of 20 over the whole disc; Slowness II for 4 s (slowness allows III and 8 s) |
| Per receiver | 20, under 60 |
| Weight and gap | 20 x 1.5 + 2 x 4 / 4 x 1.5 = 33; the gap raised to 120 s |
| Timing | wind-up 6.5 s; called at 6.5 s (the final tell, 1.5 s); first damage at 8.0 s; 11.0 s in all |
| Where | as E1: aimed at a base's centre, the whole walls box and up to 11 blocks past it along each side |
| Dodge | `sky`, as E1; leaving, as E1. No shield stops it: it comes down onto each receiver (8.6) |
| Stopping it | 65% of 119 health by 6.5 s: inside the walls, a garrison of nine or six archers do (B6) |
| Not stopped | by four or five; in the gateway, unless 2+ swords are at that post; outside, by any (B6) |
| Reaches | every exposed enemy in the disc (ceiling 128) |

Originality: not a hovering caster pushing a village flat from its centre, not a giant ball dropped from above, not a
falling moon or meteors. Nothing is pushed: the hit comes straight down and only on the open sky's side of roofs.

### E3. Winnowing Hail (a yard skill, any rarity)

A rare controller's skill, yard tier, from the sky. The hero opens a broad paper fan and beats it upward three times, as
grain is winnowed; each beat throws a fistful of chaff into a small pale circle overhead, and two seconds later it comes
back down as hail on the circle of 20 round where the hero stood.

```json
{
  "id": "winnowing_hail",
  "name": "Winnowing Hail",
  "form": "storm",
  "class": "area",
  "tier": "yard",
  "origin": "sky",
  "radius": 20,
  "volleys": 3,
  "interval": 2.0,
  "count": 24,
  "aimed": 8,
  "bolt_radius": 2,
  "delay": 2.0,
  "pattern": "grid",
  "cooldown": 45,
  "frames": { "windup": 6.0, "active": 6.0, "recovery": 1.5 },
  "effects": [ { "type": "damage", "amount": 7, "element": "frost" } ],
  "look": { "storm": { "color": "ice_white", "branch": "straight", "circle": { "star": "7/2" } } }
}
```

| Check | Value |
|---|---|
| Loads as written | no report; a yard storm skill, which any rarity may carry (2.1) |
| Per receiver | 3 volleys x 7 = 21, under the yard skill cap of 24 (16 x 1.5) |
| Weight and cooldown | 7 x 1.5 x 3 = 31.5; floor 17.75 s, under its 45 s (yard skills 30-180 s) |
| Timing | wind-up 6.0 s; volleys called at 6.0, 8.0, 10.0 s (`delay` = `interval` = 2.0); first damage 8.0 s; 13.5 s |
| Dodge | `sky`: under a roof, or out of the circle: 20 blocks from its centre is 4.7 s walking, 3.6 s at a sprint |
| Where | round the hero: 52% of a base from its plaza, 27% from a gate, 25% against the wall outside (2.1) |
| Stopping it | no channel; a stun, a knock-back over 0.5 in its wind-up (it is not `super_armor`), or death (B3) |

Originality: not a rain of arrows, not a blizzard or an ice storm called down, no wind blade or whirlwind from the fan;
chaff tossed up from a winnowing fan comes back as hail.

### E4. Sunshower Over the Eaves (a base field)

An epic support's awakened ultimate, base tier, from the sky. Warm rain falls in sunlight over the whole disc for 16 s,
golden streaks off every eave: the caster's people are healed wherever they stand, and enemies in the open are slowed.

```json
"awakened": {
  "id": "sunshower_over_the_eaves",
  "name": "Sunshower Over the Eaves",
  "form": "zone",
  "class": "ultimate",
  "tier": "base",
  "origin": "sky",
  "duration": 16,
  "interval": 2,
  "channel": { "interrupt": 65 },
  "frames": { "windup": 6.0, "active": 2.0, "recovery": 3.0 },
  "effects": [
    { "type": "heal", "amount": 3, "to": "allies" },
    { "type": "effect", "id": "slowness", "level": 1, "seconds": 2 }
  ],
  "look": { "field": { "color": "gold", "circle": { "star": "10/3" } } }
}
```

| Check | Value |
|---|---|
| Loads as written | no report; the disc is the base tier's 35, aimed like any base move |
| Per receiver | 9 pulses x 3 heal = 27, under the base heal cap of 28 |
| Weight and gap | 3 x 1.25 x 1.5 x 9 + 1 x 2 / 4 x 1.5 x 9 = 57.4; gap raised to 120 s |
| Timing | wind-up 6.0 s; the field is laid as it ends and pulses at 6.0, 8.0, ..., 22.0 s (9 pulses, 6.2) |
| Dodge | slowed only in the open (`sky`); it deals no damage, so its wind-up keeps its own 6.0 s |
| Limits | it spends the hero's day cooldown at its first pulse; it ends if the caster dies or goes out of range (6.2) |
| Reaches | allies anywhere in the disc, indoors too, through the area query (ceiling 128, not today's 16) |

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
| Loads as written | no report under 6.3 (6 wolves on an epic's tiered ultimate); today: 3 at load and 3 at runtime |
| Weight and gap | 6 x 30 / 10 x 1.0 = 18; the gap is the larger of the pack's 30 s and twice the weight: 36 s (6.3) |
| Alive | 6 for this hero while the pack lives; 12 a faction, the rest not called and in the launch line (B8) |
| Tell | the ultimate's 1.5 s wind-up with today's warnings: it is a squad move |

Today the reader would clamp the count to 3 (HeroCatalogue.java:204) and the runtime would call 3
(SummonRules.java:50). Originality: the hero does not become a wolf and the wolves are not spirits: vanilla wolves,
called by a horn.

### E6. High-Water Mark (a whole-base strike from the ground)

An epic vanguard's ultimate, base tier, from the ground. The hero drives a pole into the ground and cuts a notch in it
at the height of a raised hand; its teal circle lies on the ground and fills ring by ring from the centre out, while a
faint dashed ring floats 3 blocks over it with thin threads rising to it from the rim; under a roof the circle lies on
the room's floor. At the hit a cold, glassy tide of light wells up out of the ground across the whole disc to the faint
ring, and sinks back, and the hero speaks its line. Whoever stands higher than the mark stays dry.

```json
"ultimate": {
  "id": "high_water_mark",
  "name": "High-Water Mark",
  "form": "expanse",
  "class": "ultimate",
  "tier": "base",
  "origin": "ground",
  "rise": 3,
  "delay": 1.5,
  "channel": { "interrupt": 65 },
  "frames": { "windup": 6.5, "active": 1.5, "recovery": 3.0 },
  "effects": [ { "type": "damage", "amount": 20, "element": "frost" } ],
  "look": { "expanse": { "color": "teal", "circle": { "star": "12/5" } } },
  "line": "The water remembers how high it came."
}
```

| Check | Value |
|---|---|
| Loads as written | no report: one hit of 20 rising over the whole disc; `rise` 3 |
| Per receiver | 20, under 60 |
| Weight and gap | 20 x 1.5 = 30; the gap raised to 120 s |
| Timing | wind-up 6.5 s; called at 6.5 s (final tell 1.5 s: the tide rises to the ring); first damage 8.0 s; 11.0 s |
| Safe height | feet at or over the plane + 3 (0.5); no jump counts; a roof does not shelter, standing on one does |
| Below the plane | a cellar or a mine within 12 under the plane is struck (2.2); deeper is out of the area |
| Dodge | height, or leaving: 7.2 s from the centre in the open; from a yard, 9.7 s at worst, 19% not out (5.4) |
| Height | in a starting settlement only roofs and wall tops (5) are above the level; nothing reaches them today |
| Pillars | a player with 3 blocks pillars out in 2.5 s; no NPC climbs yet (5.4); BM14 gives them the player's pillar |
| Stopping it | as E2 (same health and call): 65% of 119 by 6.5 s; inside, a garrison of nine or six archers do |
| Not stopped | as E2: by four or five; in the gateway, unless 2+ swords are at that post; outside, by any (B6) |
| Reaches | every enemy under the level in the disc, indoors too (ceiling 128); no shield stops it (8.6) |

Today E6 strikes every NPC that stays under it, roof or not, while a player who carries blocks can climb out: the gap is
closed by BM14 giving NPCs the climb, never by holding E6 back (L7). The 11.0 s in all is 22 s at the slowest playback.
Originality: not a tidal wave, not a flood that drowns a town, no water dragon or sea spirit, no water placed (B10); the
image is a high-water mark notched on a post, and the tide is light.

## 12. Build plan

### 12.1 Order

This design is built with the weapon rule's round (`weapons.md` 8): its Java tasks after the Java round (`weapons.md`
8.3), its `herogen` task after the art pass A-E round, and BM0-BM11 before batch 1's first kit, so that kits may use
tier moves from the first batch. The lair energy round, which this design also waited for, is done (0). BM12 lands both
halves at once (heroes at home and on raids), with the leaders' raids (task L4). BM13 (tier waves, then the NPC jump
reaction), BM14 (the NPC climb reaction) and BM15 (lair monsters take cover) are not needed for the acceptance test and
may come any time after BM7; none is a condition for any move (L7).

One task at a time, each from the commit the one before pushed. BM8 and BM10 go on the weapon round's queue, since its
tasks edit the same tools under the same one-at-a-time rule (`weapons.md` 8.1, :1106-1121): BM8 after T12 (which edits
the kit template BM8 edits) and after the art pass A-E; BM10 after T6 (which edits `roster_data.py` and
`check_roster.py`). BM8 is not tools-only: its tier-clip check lands in `tools/herogen/assets.py` and in its Java
mirror, `HeroAssetCheck` (src/test/java/com/factionclash/logic/hero/HeroAssetCheck.java, run by `./gradlew
verifyHeroAssets`), so it also waits for BM1.

| Task | What | Main files | Starts after | Size |
|---|---|---|---|---|
| BM0 | re-check this plan; the sound pool's formula; the walk and sight models rerun | this file | Java round | S |
| BM1 | format (`origin`, `rise`), reader, `TIER_FIELDS`, `TIER_RULE`; the selector gate | HeroDef, readers | BM0 | M |
| BM2 | balance and the ledger; the acceptance test's load half (13.3) | HeroBalance, UseLedger | BM1 | M |
| BM3 | the aimed disc, the plane, the origin tests, the pure rules; `inArea` | BigMoveArea, BigMoveRules | BM2 | M |
| BM4a | the strike: volleys, flights, routing, areas, origins, unblockable | HeroCombat, HeroEffects | BM3 | M |
| BM4b | presence: aim, sight, range, stance; goals, day cooldown, runtime summons, log line | MoveTiming | BM4a | M |
| BM5 | the magic circle, the caster's mark, the sound, the payload; client config | payload, renderer | BM4b | L |
| BM6 | the operator command with its aim | HeroCommands | BM5 | S |
| BM7 | the cover reaction, the alarm's cover mode; guards sent at a caster by its thread | TakeCoverGoal | BM6 | M |
| BM8 | herogen: kit template, tier clips, checks and Java mirror, previews | `tools/herogen` | T12, A-E, BM1 | M |
| BM9 | performance: smoke, 1/16/64, the leg's big-move pass, `sim.py`; the campaign | `tools/sim.py` | BM7 | M |
| BM10 | the roster check: tier moves per batch, rarity, the originality list | `tools/roster` | T6; BM8 | S |
| BM11 | docs: MW 5.1, H2, README, BALANCE, the config file, the jar, ROADMAP (15.2) | docs | BM9, BM10 | S |
| BM12 | the selector, both halves, its aim function; the flag, the plan term | MoveSelector | BM11, task L4 | M |
| BM13 | BM13a tier waves (the front through the area query); BM13b the NPC jump reaction | FormGeometry | BM7 | M |
| BM14 | the NPC climb reaction against a ground strike (new) | TakeCoverGoal, PillarClimb, Reach | BM7 | M |
| BM15 | lair monsters take cover (new; a capability) | LairRuntime, a goal beside TakeCoverGoal | BM7 | S |

### 12.2 What each task must show

- **BM0**: every file:line of this draft still holds, or the draft is corrected first; the sound pool's formula, read in
  source this round (9.2), checked again on the build's version; the walk and sight models of 2.4, B3 and B6 rerun
  (`leave.py`, `sight.py`, `numbers.py`), the door cells and the guards' posts checked against BaseLayout and GuardJob.
- **BM1-BM3**: the unit tests of 13.1 for their files; every made hero's file loads with exactly today's numbers
  (`HeroBalanceV2Test` and `BuiltinHeroesTest` unchanged); the schema golden file rewritten; BM1 adds the look colour
  words the examples use (`pale_violet`, `slate`, `ice_white`, `gold`, `teal`) to the palette the reader checks, so
  13.3's "no report" holds.
- **BM4a-BM7**: the GameTests of 13.2 for their parts, in their own batches.
- **BM5**: the circle readable by day and night in real screenshots (3:1 or better on snow, sand and day sky), the
  render route settled under Fast, Fancy and Fabulous with rain and clouds (8.7), the circle and its gathering sound
  in step at 20 ticks a second and on a server held at 15 (7.4), the owner's listening to four heroes' sounds,
  a ground circle seen on a house's floor under its roof and not on the roof, and the glyph set frozen as one committed
  atlas and list after an owner and reviewer look at `circle_atlas_sheet.png` (7.3).
- **BM9**: the smoke, the 1/16/64 extension, the scaling leg's big-move pass and a campaign of at least three in-game
  days on a dedicated server (`docs/HANDOFF.md`, "Campaign verification"), with E1, E2 and E6 fired by the operator
  command through an operator override hero, aimed at a base's centre from inside and at its wall's foot from outside
  with the gates shut and no enemy in the hero's sight; `sim.py`'s big-move lines and 5.7's measures in the report,
  and the effect of lair strikes on the Hollow's defence (10.4).
- **BM10**: no batch with more than two base-tier heroes; a base move only on an epic or legendary hero; at most two
  yard moves a kit; no two tier moves of a batch with the same colour and star; the originality list (11) checked
  against each tier move's description.
- **BM11**: the edits of 15.2 that belong to the build (MW 5.1 rules 5, 6 and 15; H2's prose; the summons comment);
  README and BALANCE list the new rules and keys; `docs/factionclash-common.toml` regenerated; the jar rebuilt and its
  SHA-256 on README line 13; ROADMAP's status column.
- **BM12**: a home hero with E1 strikes raiders inside its walls on its own, and a raiding hero with E1 strikes a
  defended base from where it sees its aim, with no enemy in sight from outside a shut wall too, in GameTests and in a
  campaign; raids launched and won per day reported (10.2); the plan term measured as 10.3 says.
- **BM13**: BM13a, a yard wave's GameTest with a worker indoors at floor level (houses do not stop a ground wave, so the
  wave's dodge is stated before it opens); BM13b, NPCs hop a wave front at least as often as a player reacting at 1.0 s
  would (PROPOSED: a GameTest of fronts at speeds 6-12).
- **BM14**: an NPC carrying blocks that perceives a ground circle with a rise of 3 pillars above the level before the
  first hit (2.5 s from the yard), in its own yard too, and takes the pillar down after; one with no blocks walks to the
  nearest reachable top at or above the level, or stays; a GameTest with E6 over a test base.
- **BM15**: a shelter rule for lair monsters (into the hall or the nests), a capability and never a gate (2.1, 10.4),
  in `S/campaign/LairRuntime.java` and a goal beside `TakeCoverGoal`; a GameTest with E2 over a test lair, its
  monsters reaching the hall or the nests before the first hit.

## 13. Tests

### 13.1 Unit tests (pure logic, `src/test/java/com/factionclash/logic`)

- **The area**: the disc of 35 holds a walls box of half 24 aimed at its centre and within 1.45 of it, not at 2 off
  along an axis; at the wall's foot 64%; a lair's circle of 28 within 7; a yard circle round its caster at 17 and 20
  (52% from the plaza); a body inside by any part of its box; the height range from the plane; the plane capped at the
  caster's ground + 1 for a ground origin; the cast range of 24 measured flat; the caster's stance.
- **The aim**: the sight acceptance from block values (the clip's hit is the aim block on its UP face; glass refuses; an
  unloaded block refuses).
- **The origins**: the sky cover test on heightmap values (a roof, a lintel, leaves, open sky; a slab, farmland or a
  path under the feet and water to the waist do not cover; wholly under water does); the ground test (feet at the level
  safe, 0.1 under struck; under a roof struck; no jump safe, a plain hop from flat ground or from a 2-high top and a
  Jump Boost II jump whose feet reach 2.52 at a rise of 2 alike; a flying, gliding, hovering or levitating body with its
  feet above the level safe; a body in a cellar within 12 under the plane struck; ground above the level safe); a
  column's floor (the plane in a yard and under a roof, a block's top lower than the level, none where a wall or bank
  reaches the level); B1's aimed order; one bolt per receiver per volley; the pattern's turn; the ceilings of 64 and
  128.
- **Falloff**: the floor of 40% at the far side; the centre at full strength.
- **The day cooldown**: 24000 ticks of game time, not the calendar day; kept when nothing landed; nothing per base (two
  heroes strike one base the same day).
- **The circle and the sound**: ring count and lighting times for T = 8.0 (8 rings, the last at 7.0 s), 6.5 and 10;
  the gathering's clock for each (its progress and surge, also projected at 15 ticks a second; the surge's top held
  past a late hit; the stop at the hit's tick, early or late) and its collapse from a stop at any time; the cues a
  listener plays (one roll and at most the 6 nearest cracks a volley; one stream a circle and at most 2 streams a
  listener, gathering and break together, a break pre-empting the farther stream; a circle's break asked for only a
  tick after its gathering stopped; no gathering after the first hit, and a break after it only when the circle
  shatters; no stream prepared while the Hostile or Master slider or `heroes.soundVolume` is 0; 9.2).
- **The stream's reader** (7.4): `read` only copies from the ring and returns the length asked; it never returns null
  before the end; on an underrun it returns its last 0.5 s again with the 20 ms crossfade and counts it; `getStream`'s
  future completes only once 2 s are rendered; and `GatherSynth` is never entered from the thread that calls `read`
  (the test calls `read` from a thread of its own and checks).
- **The gathering's port** (`GatherSynth`, 7.4): the signature drawn from an id matches the script's, number for
  number; Java renders of examples A-D at T = 8 s and of A stopped at 5 s, on the same random numbers, are within
  θ / 4 (0.4 in 7.4's units) of the script's by 7.4's distance and pass every target of 7.4; a render started at 3.0 s
  matches one from the cast; two renders are the same. The lint's own test (a refusal names both ids and the distance;
  a hero whose swirl stopped measures under ν is refused; a salt moves a hero out; a hero refused at its last salt is
  reported, not kept) runs with sfxgen's tests in `tools/sfxgen`.
- **The aim function** (BM12): a seen enemy beyond 24 gives the seen top face within 24 nearest it; a known base behind
  a shut wall, with no enemy seen, gives its wall's foot; a candidate is always a seen top face within 24; nothing is
  scored by cover, health or readiness.
- **The reader**: each `TIER_RULE` case of 8.2 (`wave` at a tier, no `origin` on a damaging move, `rise` without a
  ground origin, `explosive` at the base tier, a storm's delay over its interval, `radius` on a base move and
  `look.lightning` among them); `TIER_FIELDS` overriding the form's ranges; a short time to first damage raised with
  `FRAMES_RAISED` to 8.0 s and never further; the 15 s cap.
- **The balance**: a storm priced per receiver, not as rain; the tier factor; the gaps and cooldowns; the summon rule
  and a tiered summon's gap; the ledger's tier factor.
- **Summons at runtime**: `SummonRulesTest` cases for an epic's tiered ultimate (6 wolves called, 6 alive, back to 3
  when the pack ends) and for every other move (3, as today).
- **The selector gate**: a kit with a yard zone and a base storm never gets a tier move picked by `MoveSelector` or
  readied by `readyFrom`, whatever enemies are near.
- **Timing**: `OUT_OF_RANGE` stops the wind-up and the active part; `TARGET_LOST` does not stop a tier move; a hasted
  tier move plays at 1.0, never faster; a clip's shorter wind-up does not shorten a tier move.
- **The made heroes**: no made hero's file has a `tier` key; their tests pass unchanged.
- **The acceptance test's load half** (13.3).

### 13.2 GameTests

Each test that runs a move has its own `batch`; each base is registered with `GameTestBases.register` at a `testHalf` of
8 (a 17 x 17 box) and cleaned up. A base move's disc of 35 would cross the neighbouring platforms, about 29 blocks away
and never cleared, so every test that casts one sets a transient test disc radius and cast range (like `testHalf`, never
saved): 35 and 24 scaled by the test base's 8 / 24, a disc of 12 (it holds every cell centre of the 17 x 17 box, the
corner cells' 11.3 from its centre, and every body in it by its box; only the corner cells' outer corners, 12.02 out,
stick out) and a range of 8 (a caster aiming at the walls' foot still stands outside them). A test that reads the cover
heightmap or needs exposed bodies sets `skyAccess = true`, since without it the test structure gets a barrier ceiling
(MC `gametest/framework/StructureUtils.java:131-146`) and every body reads as covered: tests 1-4, 6-8, 10, 12, 14-18
and 20-26. A
player is built with `HeroAbilityGameTests.player` (HeroAbilityGameTests.java:170-200: a survival player in a faction,
in the level so areas find it, with its own health), not a `FakePlayer` kept out of the level. Receivers whose damage a
test adds up get health enough to live through the move (a 20-health body dies at E1's second bolt). What a player was
sent is checked through `BigMovePayload`'s server-side record (8.7). A test of a big move runs alone in its batch, so no
other test's bodies stand in its area. The worst walk of 2.4 (24.1 blocks) does not fit a test base; test 3 checks the
reaction and the pace, and BM9's campaign checks the worst cell on a real settlement.

| # | Test | Shows |
|---|---|---|
| 1 | `bigMoveStormStrikesMany` | E1 lands on 24 exposed enemies, NPCs and players: each takes 4 x 12 before armour |
| 2 | `bigMoveExpanseWholeBase` | E2 at the centre strikes each exposed enemy in the box, corners too; none else |
| 3 | `bigMoveShelter` | a worker 12 out covered in time; a roof shelters, a slab or puddle not; fighters exposed |
| 4 | `bigMovePresence` | pushed out of range: `OUT_OF_RANGE`, the called lands; death clears all; on a roof: refused |
| 5 | `bigMoveChannel` | archers and swords break the 65% channel; the times against B6's tables, guards on posts too |
| 6 | `bigMoveDayCooldown` | a hero's 2nd base move in 24000 ticks refused, after reload or revival too; 2 heroes may |
| 7 | `bigMoveNoTerrain` | after E1: no rod powered, copper as it was, crops whole, no fire, pig and villager kept |
| 8 | `bigMovePerception` | in the disc: hides 1.0 s after; outside, seeing the circle: stays out; a late one too |
| 9 | `bigMoveLoadedOnly` | marks over unloaded chunks dropped, nothing loaded; an aim past an unloaded block refused |
| 10 | `bigMoveShields` | a shield blocks a bolt beside its bearer, facing it, not one on its head; never E2 or E6 |
| 11 | `bigMoveCommand` | each refusal of 8.8 in words; a success prints the disc and the time; the 30 s wait |
| 12 | `bigMovePayload` | a payload a volley, under 2 KB; late arrival in 2 s; no chat or text display before the hit |
| 13 | `bigMoveSummonPack` | E5 calls 6 wolves at runtime; at the faction's 12 the rest are not called and logged |
| 14 | `bigMoveFalloff` | dummies at the centre, half-way and the edge take full, between and the floor |
| 15 | `bigMoveSmoke` | the performance smoke of 9.5 |
| 16 | `bigMoveCrowd` | E2 over 40 bodies in the area, more than 16: every exposed one struck (the area query) |
| 17 | `bigMoveAim` | aimed from outside at the walls' seen foot, strikes what it covers; unseen or far aims refused |
| 18 | `bigMoveCoverChoices` | a guard seeing the thread goes at the caster; archers keep it in focus; raiders go in |
| 19 | `bigMoveGoals` | a creeper near does not stop a tier wind-up; lava under the caster ends it like an escape |
| 20 | `bigMoveFromGround` | E6 struck: under a roof (circle on the floor), mid-jump, in a pit; safe: a 3-high pillar |
| 21 | `bigMoveBlindWall` | gates shut, no enemy in sight: a wall-foot aim starts and strikes the exposed it covers |
| 22 | `bigMoveSelector` | a home hero strikes raiders in its walls; a raider seeing no enemy aims at the wall's foot |
| 23 | `bigMoveYardWave` | a yard wave's front through the area query; a worker indoors at floor level is reached |
| 24 | `bigMoveNpcHop` | NPCs hop fronts at speeds 6-12 at least as often as a player reacting at 1.0 s |
| 25 | `bigMoveNpcClimb` | E6 over a test base; an NPC with blocks pillars above the level before the hit |
| 26 | `bigMoveLairCover` | E2 over a test lair; its monsters reach the hall or the nests before the hit |

By task: BM4a 1, 2, 7, 10, 14, 16, 20; BM4b 4, 6, 9, 13, 17, 19; BM5 12; BM6 11, 21; BM7 3, 5, 8, 18; BM9 15; BM12 22;
BM13 23, 24; BM14 25; BM15 26.

### 13.3 The acceptance test

- **Load half (unit, BM2)**: `BigMoveExamplesTest` reads E1 inside a legendary test hero and E2 inside an epic one, as
  written in section 11, in test heroes with `animations.source: manual` (so their `frames` are authored as H2 12.7
  allows today), and asserts: no `CLAMPED` or `LIGHTNING_ULTIMATE` from the reader; no `SLOT_CAP`, `FRAMES_RAISED`,
  `CLASS_RAISED`, `COOLDOWN_FLOOR`, `EXPLOSIVE_RULE` or `SUMMON_COUNT` from the balance (in fact no report at all); E1's
  loaded amount 12, count 32 and volleys 4, origin sky; E2's loaded amount 20, origin sky. E3 (in a rare test hero), E4,
  E5 and E6 (in epic ones) load with no report too, E6 with origin ground and rise 3, which needs `TIER_FIELDS` (8.1)
  and the summon rule (6.3).
- **Game half (GameTests 1, 2 and 16, BM4a)**: each move lands on more than 16 receivers (today's cap), players and NPCs
  alike, each taking what the move says; E2 aimed at the test base's centre reaches every exposed enemy in its walls
  box, corners included, and through a raised shield (GameTest 10).
- The owner's two examples are possible when both halves pass.

## 14. The owner's answers

The five questions went to the owner on 2026-12-10 as section 14 stood at commit `c1985c6`; the owner answered the same
day (HANDOFF item 22, commit `72d042d`). Each question is given as sent, then the answer verbatim (typos and spacing
kept), then what the design now does. The lead's decisions that follow from the answers are labelled L1-L7: they are the
lead's choices, not the owner's words.

**1. "The entire area of a base": only inside the walls, or also the fields, groves and mines around them?** *(Default
sent: inside the walls, walls included.)*

> "1  an area that is the average size of a base, the hero may aim on a base or an open field, its the hero that
> chooses where the spell will hit"

- The base area is no longer the walls box round the caster: it is a disc the size of a base, aimed where the hero
  chooses, on a base, a lair or open ground (2.2). Nothing is refused near a base.
- **L1 (the lead's)**: the disc's radius is 35, the smallest that holds a whole settlement's walls box when aimed at its
  centre, so "the entire area of a base" of the owner's first message still holds; a disc of a base's own area (radius
  28) leaves the corners (8% of the box) out. Question 6 asks whether that is the size the owner meant.
- **L2 (the lead's)**: the hero aims at a block surface it sees, within a cast range, and stays on the ground in that
  range through the move, marked by a small circle under its feet and a thread of light to the big circle (B3). The
  lead's first figure for the range was 48; after the study and the critique the lead keeps 24, since coverage then
  falls with how far out a caster stands (B3, 15.3). A hero in the field may aim at a base it sees (GameTest 17). It
  needs no enemy in sight: it may cast on enemies it sees or on a base or lair its scouts reported, aiming at a surface
  it sees (B9, 8.10; the lead's choice in the critique). From outside a shut wall it sees only the wall's foot
  (question 7).

**2. Roofs: anyone who gets under a roof escapes a base strike completely. Its power is clearing the yard and walls and
hitting whoever stays out. Is that what you meant?** *(Default sent: yes.)*

> "2 yes, but there might be a case where an area spell comes from the ground instead of the the sky, in that case
> whoever is above the spell level will be safe"

- A damaging tier move names its origin (8.1). From the sky, a roof shelters, as before. From the ground, a roof does
  not; a body whose feet are at or above the spell level is safe (0.5, B5).
- **L3 (the lead's)**: the spell level is the circle's plane plus the move's `rise`, 2-4 blocks (E6: 3), drawn as a
  fainter ring at that height. A body that is not on the ground counts as standing on the first surface below its feet
  unless it flies, glides, hovers or levitates, so the dodge is height, never a jump of any height. Below the plane, a
  cellar or mine within 12 is struck: the strike comes up through the ground. On a slope the level stays flat and ground
  above it is safe (2.2); the circle lies on each column's floor, never on a roof (0.5). The plane lies on the ground
  the caster stands on, at most 1 block over it, since a roof is not ground. No NPC can reach a rise of 3 in a starting
  settlement today (5.4); BM14 builds their climb as a player-like ability, and ground strikes are not held back
  meanwhile (L7). The draft's `cover: ground`, a hop over a wave's front, is a different dodge: it is no longer a key,
  and the hop stays the `wave` form's own (2.1).

**3. How often: at most one base move a day per hero, and each base struck at most once a day?** *(Default sent: yes.)*

> "3 make a cooldown for it, the cooldown may be the equivalent of a day"

- One base move per hero per 24000 ticks of game time, rolling, not reset by sleeping, kept through death and revival
  (B8). The day starts when a strike lands: one stopped before anything lands costs its energy and keeps the day (this
  design's choice, for the lead to confirm, B8).
- **L4 (the lead's)**: the per-base lock is dropped. The owner asked for one cooldown; a freely aimed disc has no
  natural base to lock; and a lock keyed on the struck base spares a target (L7). Launches and landed strikes per day
  and per base are counted (9.4), and 5.5 gives how often two strikes may meet one base.

**4. Warning text: every player inside a base about to be struck gets one line on screen, with no option to turn it
off?** *(Default sent: yes.)*

> "4 no need for warning text but put well animated magic circle thingy that have in animes, with a sound effect that
> gete intenser by the second, that can be the warning"

- No warning text of any kind: the action-bar line is gone from every rule (B4, B11, 7.1, 8.7), and the alarm sends
  none. The caster's own speech, which today comes at a move's start, comes with a yard or base move's first hit, and
  the caster sends no other text before it (B4; the lead's choice in the critique).
- **L5 (the lead's)**: the warning is the magic circle (7.3): one mesh from the payload, drawn for every player within
  the area + 64, never hidden by an option; one ring of glyphs lights each second, it turns faster and glows brighter,
  the last second flares, then the strike; an interrupt shatters it and its sound collapses. A sky circle hangs 24 over
  the area with a thin rim on the ground; a ground circle lies on the plane with a faint ring at the safe height. The
  sound (7.4), first one pulse a second over a rising drone, is since the owner's note of 15.4 one continuous gathering
  sound with no beat, its own for each hero, that swells, brightens and thickens into a surge at the hit, made on the
  client so any wind-up and any interrupt work; it follows the player's sliders and keeps a vanilla subtitle.
  With sound off, the circle is the warning. NPCs react when they perceive the circle, as players do (B1). The design is
  generic and original (7.3).

**5. Who gets these moves: base moves only as the ultimate of an epic or legendary hero, at most two per batch, while
yard moves are open to any hero?** *(Default sent: yes.)*

> "5 you choose who gets them and who  doesnt"

- **L6 (the lead's)**: base moves stay an epic or legendary hero's ultimate, at most two such heroes in each batch; yard
  moves for any hero (2.1, 6.1). Which heroes exactly is chosen at each batch's kit design.

**No mercy** (HANDOFF item 24, 2026-12-10, quoted in 0.1). **L7 (the lead's reading)**: no rule holds back, delays,
softens or refuses a big move because of its targets' state. 15.3 lists what this removed and what it kept.

### 14.1 Three new questions

Each has the default the build uses if the owner just says ok.

6. **The circle's size.** A base move's circle has a radius of 35 blocks: aimed at the middle of a base it covers all of
   it, walls and corners, and reaches about 11 blocks past the walls along each side, so it is about 1.6 times a base's
   area. A circle exactly a base's area (radius 28) would leave the four corners out when aimed at the middle. Is 35 the
   size you meant by "the average size of a base"? *Default: yes, 35.*
7. **Aiming over a wall.** A hero aims only at a spot it can see, with or without an enemy in sight. From outside a
   shut wall on flat ground it sees nothing of the yard, so from outside it can strike at most about two thirds of a
   base (aimed at the wall's foot), and no defender reaches it in time. To strike all of a base it must stand inside
   the walls or in an open gateway, or nearly all of it (97%) from 8 blocks out on the gate's road; there only guards
   who happen to stand at that gate's post reach it in time. Should a hero outside be able to aim at the middle of a
   base it cannot see into (for instance at a point in the air over it)? *Default: no, it aims only at what it sees.*
8. **How different two heroes of one element sound.** Each hero's gathering is its own, and a check refuses a hero that
   measures too close to another: closer than one hero measures against itself rendered again, plus a quarter (7.4).
   That rules out copies, not near neighbours. Of 25 fire heroes, the two closest the check lets through are in
   `gather_pair_closest.wav` (the pair, then the first again with other random numbers, which is still the same hero); a
   typical pair is in `gather_pair_median.wav`. Is the closest pair different enough for you, or should two heroes of
   one element always be told apart at once? *Default: yes, enough; the check stays as it is. If not, its limit is
   raised to the pair you call different, and each family gains a few distinct kinds (other textures and grains) that
   its heroes are spread over.*

## 15. Critique

### 15.1 The four critics' findings

The reviser checked each finding against the code and the docs before acting on it. Tags: W the war critic, E the
engine critic, O the owner's-intent critic, C the consistency critic; a finding several raised is one row.

| Finding | Verdict | What changed |
|---|---|---|
| W, O, C: E3's yard wave, dodged only by a hop NPCs cannot make (P6) | accepted | no tier wave till BM13; E3 a storm |
| W: yard moves and the open circle get round the base's limits (P9) | accepted | over a quarter: refused (2.1, 2.2) |
| W: an open circle needs its own shelter time (P6) | accepted | 1.0 + r / 4.3 + 1.4 s (2.4, B5, 8.2) |
| W, C: caster on the rim behind the wall, or on a roof (P5) | accepted | inside the walls box; perch rule (B3) |
| W, O, C: archers hide; level-1 health; wrong deadline (P10) | accepted | B6 redone; channel 65%; who fights (8.9) |
| W, O: no floor on what a landed strike achieves (P10) | accepted | 5.7 with bands; 9.4 measures them |
| W: equal cover rule for raiders in melee | accepted | one fighting rule for every NPC (0.5, B1, 8.9) |
| W: B6's mixed columns were miscomputed | accepted | the table is replaced (B6) |
| W: defence first with no gate | accepted | both halves together with L4; BM12 gate (10.2) |
| W, O, C: the lead's reading put in the owner's mouth (10.2) | accepted | 10.2 reworded; In short too |
| W, C: plan term inside or after the backbone; too small | accepted | after the backbone, a named exception (10.3) |
| W: plan term's value and measure | accepted | from 5.7's band; operator raids, then BM12 (10.3) |
| C: the flag stored on one watch's recon | accepted | on `Sightings.Known`, three sources (10.3, B9) |
| E, O, W: summons clamped at runtime; a doubled pack is free | accepted | runtime in BM4b; a longer gap (6.3) |
| E, C: no selector gate before BM12; batch gate 5 | accepted | gate in BM1 with a unit test; command counts (B13) |
| E, W: day charge on the entity; which clock; calendar day | accepted | `HeroState`; rolling 24000 ticks (B8) |
| E, C: a shield facing the caster stops E2 | accepted | expanse and tier zone unblockable (8.6, B7) |
| E: tier wave starved by the 16-cut | accepted | waits for BM13, then tests its ring in `inArea` (8.4) |
| E: overlapping volleys | accepted | `delay` at most `interval` (4.3, 8.2) |
| E: the smoke measured the whole server tick | accepted | the move's own time; E2 over 130 (9.5) |
| E: no per-tier field table | accepted | `TIER_FIELDS`, `tier` read first (8.1) |
| E, O: E4's pulse times and its undefined `delay` | accepted | no `delay`; pulses 6.0-22.0 s (6.2, E4) |
| E: a tier zone's allies cut to 16 in a circle | accepted | the use carries its area (6.2, 8.5) |
| E: an impact sound packet per bolt | accepted | tier forms skip `HeroSounds.impact` (4.4) |
| E: creeper evade or lava escape preempts the move | accepted | creeper held off, lava ends it (B3); GameTest 19 |
| E: GameTest set-up (sky access, in-level player, record) | accepted | 13.2's set-up; payload record (8.7) |
| E, C: order against the weapon round; schema file; BM4's size | accepted | BM8, BM10 queued; BM4a, BM4b (12.1) |
| E: the lock's reservation saved | accepted | transient, cleared on load (B8, 8.11) |
| E: the area has no height | accepted | ground -12 to +17 (2.2) |
| E: fact fixes (haste floor, stagger cite, cues, pool, zone, Intel) | accepted | 2.4, 1.2, 1.3, 9.2, B3, 10.3 |
| E: scratch script and picture only in the scratchpad | accepted in part | method in 2.4; picture and scripts: 15.2 |
| E: the 4-argument source moves vanilla's hurt knock | accepted | 8.6 |
| W: lair strikes unpriced; monsters have no cover | accepted | refused until BM0 (2.1, 10.4) |
| W: support field takes the lock; home strike race | accepted | damaging moves only; the race stated (B8) |
| W: damage table at level 1 only | accepted in part | levels 10, 30 added; E2 grows 0.5% (vanguard) (10.1) |
| W, O, C: In short says marks land after the caster's death | accepted | "unless the hero dies" (In short) |
| W: perception only at the wind-up's start | accepted | continuous, on entry (B1, 2.4, 7.1) |
| O: "as you decided" credited breaching's rules to the owner | accepted | reworded (In short, 14) |
| O: question 2 not open; the roof question missing; "a skill" | accepted | new question 2; 5 says ultimate (14) |
| O: yard skills epic-only with no reason | accepted | any rarity; the overlap rule is the reason (2.1, 6.1) |
| C: cover AI walks while players sprint | accepted | 1.3, as `CivilianFleeGoal` (8.9); 5.4 redone |
| C: artifact actives could carry a tier; recharge | accepted | refused; recharge never shortens tiers (2.1, 2.5) |
| C: the scaling leg cannot cast before BM6 | accepted | its big-move pass inside BM9 (9.6) |
| C: the selector reading the lock is knowledge | accepted | never read; a refused start waits 30 s (B8) |
| C: a strike and `struckBy` | accepted | recorded as a noticed intruder (B9) |
| C: the sky wheel at night | accepted | lit rim, full-bright marks (B4, 7.2, 7.3) |
| C: an explosive base zone over its own base | accepted | no `explosive` at the base tier (B10) |
| C: class of the new forms; authored `frames` | accepted | `area` or `ultimate`; the frames floor (8.1) |
| C: knockback row wrong for yard skills | accepted | the row split (B3) |
| C: "a base neither own nor enemy" cannot exist | accepted | dropped (5.5, 8.8) |
| C: `PRESENCE` names talents; alarm row; cover edges | accepted | `OUT_OF_AREA`; B4 row; `EdgeSafety` (8.9) |
| C: E3's flail is no weapon class | accepted | E3's fan is a class of `weapons.md` 2.7 |
| C: cue ranges unverified | accepted | cited from `hero_sfx.json` (1.3, 7.4) |
| C: the command and fights | accepted | must be fighting; opening gap holds (8.8) |
| C: a factionless player as the hero's target is hit | rejected | the player branch returns first (B1) |
| C: BM11's doc list too short | accepted | 15.2 |

Why the one rejection: `HeroForms.enemy` returns from its `Player` branch (HeroForms.java:61-63) with
`CombatRules.isEnemyPlayer`, false for a player with no faction (CombatRules.java:80-86; Diplomacy.java:19-21),
before the target clause at :71 is reached. The engine critic read it the same way.

**After the revision.** P1-P11 and the minor pitfalls were checked again against the revised text (0.6). The
acceptance test still passes: E1 (32 bolts a volley, 4 volleys, 12 a bolt, 48 a receiver under 60, `delay` 1.0 =
`interval` 1.0, first damage at 8.0 s, 14 s in all) and E2 (one hit of 20 over the 49 x 49 walls box, first damage at
8.0 s) load with no report under 8.1-8.3; the channel's move to 65% stays in the new range of 30-80 and changes no
amount. No finding added a cap on damage, count or area: every fix is a gate, a timing or a price.

**Since the owner's answers.** The table is the first revision's record and is kept as it was. These rows are superseded
by the owner's answers, item 24 and the lead's L1-L7 (15.3): the yard move and open circle limited over a base (now: an
aimed disc, no refusal near a base, yard circles of at most 20 round their caster); the open circle's shelter time (now:
a fixed 8.0 s); the caster inside the walls box (now: within 24 of an aim it sees); the lock's reservation, the support
field and the lock, and the selector reading the lock (now: no lock); the lair refusal (now: lairs struck like any
ground); the sky wheel at night (now: the magic circle); the BM12 gate (now: reported, not a gate); `OUT_OF_AREA` (now:
`OUT_OF_RANGE`); the command's need to be fighting (now: no enemy in sight is needed, 8.8); and E3's wave (now: tier
waves not built yet, E3 still a storm).

### 15.2 Edits other documents need (for the lead)

This round edits only this file and its scripts and pictures. These follow from it; the ones marked BM11 land with the
build.

- **`HEROES_V2.md`**: :1954-1955 ("radius 12" and "48 decals a level" are prose only); 6.4's class list (:999-1003)
  gains `storm` and `expanse`, and a tier move's warning is the magic circle in the element's colour, not an ultimate's
  red decal (HeroTelegraphs.java:204-222); 6.5 the two forms and the `tier`, `origin` and `rise` keys; 6.9 the base
  channel's range of 30-80 and the unblockable expanse; 6.11 a tiered pack of 6 and its gap; 6.14 rule 1's readable
  warning, for tier moves the circle and its gathering sound; 6.18 no `explosive` at the base tier; 8.1 rule 1 (:1806)
  the plan term's exception; 10.2 and 10.4 (:1945) the big-move payload of up to 2 KB a volley against "under 100
  bytes/s per hero"; 11 (:1954) a volley's 2 ms against 0.05 ms a hero; 12.1 the `strike` command with its aim; 12.7
  (:2074) the tier `frames` exception and 12.8 the 45 and 120 s gaps beside "20-60 s"; 14.1, 14.4 gate 5 (:2961-2962,
  the command counts until BM12) and 14.5; :1531 "Heaven Split is a harmless flash" is not true of the visual bolt's rod
  and copper side effects (4.6); 6.18 (:1514) "a hero's moves run only in fights" gains the exception that a yard or
  base move needs no fight and no enemy in sight, cast on what the hero sees or a target its faction knows (8.8, 8.10);
  6.13's intro title and every line of a tier caster wait for, or are dropped until, its first hit (B4). (BM11)
- **`docs/heroes/HERO_FORMAT.md`** (:973-989): a yard or base move's `line`, and the `ultimate` default when it has
  none, is spoken when its first hit or pulse lands, never at its start; the caster's other lines in that span are
  dropped (B4). (BM11)
- **The `gather` key** (PROPOSED; a new top-level field in `HEROES_V2.md` 12.3 and `HERO_FORMAT.md` 4, and in
  `hero2.schema.json` and `hero.schema.json`; BM1): the hero's gathering signature (7.4). A field given replaces one
  drawn number; the rest stay drawn from the id. One signature a hero, for all its tier moves; a hero with no yard or
  base move ignores the key. The reader reports a value outside its range with `TIER_RULE` and clamps it. The script's
  `signature` takes the same numbers under its own names.

| Field | Req. | Default | Meaning |
|---|---|---|---|
| `gather.family` | no | the hero's `element` | one of the eight elements: the texture and the grain kind (7.4) |
| `gather.salt` | no | `0` | a new draw of every number not given; the lint names the next free salt |
| `gather.base` | no | drawn | Hz, the lowest resonance at the cast, within the family's range (85-700 in all) |
| `gather.glide` | no | drawn, 1.0-2.2 | octaves the resonances rise through the countdown |
| `gather.swirl` | no | drawn | `[start, end]`, turns a second: 0.35-0.9 at the cast, 4-7 at the hit |
| `gather.grains` | no | drawn | `[start, times]`: 5-12 grains a second at the cast, 16-24 times that at the hit |
| `gather.texture` | no | drawn, 0.40-0.75 | the texture's level against the bed |
| `gather.bright` | no | drawn, 8-12 | dB the band above 1.2 kHz rises more than the rest |
| `gather.surge` | no | drawn | `{"length": 0.6-1.1 s, "rise": 3-5 dB, "inhale": 0-1}` |

  An example: `"gather": {"family": "frost", "glide": 1.8, "surge": {"inhale": 0}}`. The payload carries the id, the
  family, the salt and the fields given (7.1), so a hero in a server's own folder sounds the same on every client.
- **`MOBILITY_AND_WORK.md`** 5.1: rules 5 and 6 (:700-706) and rule 15 (:727-735) do not apply to tier moves; 5.2: a
  tier caster outside the walls is announced to the guards by its thread (B6), and guards sent at it are not held by the
  leash; the NPC climb reaction (BM14) and its own-yard pillar beside `PillarClimb`'s other uses. (BM11)
- **`ARTIFACTS.md`**: 4.4 (:371-380, the "20-60 s minimum gap") gains the tier gaps, the day cooldown and the yard skill
  floor, which recharge never shortens; 16.5 `ArtifactReader` refuses `tier`, `storm` and `expanse` on an active, and a
  kit mod never takes a tier move past its tier's ranges.
- **`BOSS_HEROES.md`**:1740 "4.6 s of warning, the longest of any ultimate" is not true once base moves exist (8.0 s);
  its perch rule (:1969-1972) is the stance rule B3 uses.
- **`SOUND.md`** 3, 7, 9, 11 and 13: no baked big-move set (the first design's pulses, drone, swell and break, 64,163
  bytes, are dropped). Instead the events `hero.bigmove.gather` and `hero.bigmove.break` (`"stream": true`, no
  subtitle) and `hero.bigmove.caption.gather` and `hero.bigmove.caption.break` (static, with the subtitles), all four
  with `attenuation_distance` 96, name one silent placeholder Ogg of 3,443 bytes, in a small set of their own (budget
  8 KB), since the cue set is at 318 of its 320 KB (:497-515); 7: the client plays the gathering from the payload,
  never the server, renders it on a worker thread, never inside `read`, and prepares no stream while the Hostile or
  Master slider or `heroes.soundVolume` is 0; 9: `sfxgen check` gains 7.4's lint (renders at T = 8 s, three a hero;
  θ = 1.6 and ν = 1.3 in units of the re-render spread, whose table of 78 is frozen with the reference renderer; the
  swirl check; a hero out of salts reported), with the reference renderer moved from `tools/bigmoves/gather_sound.py`
  into `tools/sfxgen`; 13: the captions "Spell circle gathers" and "Spell circle breaks". (BM5)
- **`docs/design/recon.md`** 5.5 (:798, :857-880): the plan term added after the backbone, each flagged hero counted,
  and `Sightings.Known`'s new field; :1257-1261 a perceived strike records `struckBy`; 5.8: a hero aims only at a
  surface it sees, and a base's known position is not sight of its centre, but a base or lair its scouts reported is a
  target it may cast on with no enemy in sight (8.10).
- **`docs/design/knowledge.md`** (:8-15): one line that a hero's aim is part of "only what its people saw" (B9); no
  other edit.
- **`docs/design/breaching.md`**: no edit needed for the strike (no block or fire changes); 8.1's cover spots now
  include the cover reaction's cells; BM14's own-yard pillar, placed and taken down by the climber, is a work placement
  like a woodcutter's scaffold, not a breach.
- **`docs/HANDOFF.md`**: :1729-1730, the scaling leg's big-move pass moves into BM9 after BM6; item 22's "area queries
  capped at radius 12" is the H2 prose, not code; item 24's audit: the big-move part is 15.3; the opening gap of a fight
  (H2 6.3), `Reach.mayPlace`'s ban on pillaring at home and `Pursuit.pillarUp`'s teleport are for its audit of the rest
  of the code; a new item if the owner answers questions 6 to 8.
- **`docs/ROADMAP.md`**: rows for BM0-BM15 with their status: BM13 split into BM13a (tier waves) and BM13b (the NPC jump
  reaction), BM14 the NPC climb reaction (new), BM15 lair monsters take cover (new, split from BM0).
- **B13 and 10.2, for the lead**: both halves ship together (BM12 with task L4), a pairing chosen while item 14's
  hard defence stood. With that defence ended (HANDOFF item 24, last bullet), the pairing no longer keeps the big
  moves from hardening the defence; it still gives both sides the move at once. Keep it, or let heroes at home cast
  from BM12 without waiting for L4? This design keeps it until the lead decides.
- **A defender-side build, for the lead to weigh** (not designed here): a wall walk with stairs, or ladders to the roofs
  (a worst of 7.4 s from the yard, `leave.py` part C), would let archers see out over the walls (B3) and give NPCs
  height against a ground strike (5.4).
- **`notes/weapons.md`**: no edit; no contradiction found (W7, :630-636, keeps weapons player-like and puts a big effect
  in a move, which is what this design does). BM8 and BM10 join its task queue (12.1).
- **Code notes** (no change this round): the alarm box ignores `testHalf` (FactionDirector.java:477); the 16-nearest cut
  starves today's waves and cones in a crowd (8.4); Kagenori's visual bolt powers rods and strips copper (4.6);
  `heroes.summons`' comment says "at most 3 a hero" (FCConfig.java:293, BM11); a move's `line` is sent as chat and a
  text display at the move's start (HeroCombat.java:517-524; HERO_FORMAT.md:985-987), which BM4b moves to a tier
  move's first hit (B4).
- **Scripts and pictures** (committed under `tools/bigmoves/` and `docs/heroes-v2/previews/big_moves/`, each run with
  `python3 -I` from the repository root, rerun on 2026-12-10; each script prints today's numbers first where it extends
  an earlier one):
  - `overlap.py`: the yard shares and the removed quarter rule's old distances (part A, 2.1), the disc's share of a
    walls box by radius and aim offset and its slack (part B, 2.2), a lair's ground (C), the reach past the walls and
    the loaded edges (D), the yard circle by where its caster stands, against the wall outside included (E, 2.1),
    bodies at the corners (F).
  - `leave.py OUT_DIR`: the walk to cover and out of a gate (part A, 2.4, B5), the defenders' walks to a caster outside
    (part B, B6; writes `walks.json`), the jump, the standing tops and the pillar times (part C, 5.4), the walk out of
    the disc from every yard cell (part D, 2.4, B5, 5.4).
  - `numbers.py WALKS_JSON`: the first revision's inside table and 10.1's damage by level (part A), B6's tables from
    the median yard cell, the 50% channel and the attack goal's pace (B), a raiding party struck from a gateway (C),
    the dealing odds, two strikes on one body and two casters (D, 5.5), yard against base per fight (E, 2.1), the
    gate-post share (F, B6).
  - `sight.py`: what a hero sees inside and outside the walls, the heights needed to see over them, who sees a caster
    outside, and the best aim of a caster out on an open gate's road at range 24 (B3, B6, B9).
  - `atlas_sheet.py ATLAS_PNG OUT_PNG`: `circle_atlas_sheet.png`, the atlas over a dark backing for the owner's look
    (7.3).
  - `tiers_plan.py OUT.png`: `tiers_plan.png` (2.6).
  - `magic_circle.py OUT_DIR WORK_DIR [FONT_REF_DIR]`: the circle's sketches, GIF, video frames, readability check,
    atlas and glyph check (7.3); the glyph rejection reads the game's two alternate-font images from FONT_REF_DIR, kept
    out of the repository, so the committed `circle_atlas.png` and `glyph_check.txt` are the frozen set.
  - `gather_sound.py OUT_DIR WORK_DIR [--old OLD_WAV] [--video]`: the gathering sound's reference renderer and its
    measures (7.4): `gather_a.wav` to `gather_d.wav`, `gather_a_interrupted.wav`, `gather_pair_closest.wav`,
    `gather_pair_median.wav`, `gather_spectrogram.png`, `gather_measure.txt` (every target, the probes, the distance
    with its spread table, anchors, noise ceiling and threshold, the swirl check, the lint and a crowded element, the
    engine options' costs) and, with `--video`, `circle_preview.mp4`, its frames drawn by `magic_circle.py`'s renderer
    from the committed atlas; OLD_WAV is the pulse sketch from git history (85971cf), measured beside it. About 6.5
    minutes on the 4-CPU build machine (2026-12-11).
  - `visibility.py` (the sky circle's height, 7.3), `cost.py` (the client cost, 7.7), `falloff.py` (the sound's reach,
    2.4, 7.4).

### 15.3 The owner's answers (2026-12-10)

What changed, in short: the base area became a disc of 35 aimed where the hero chooses and sees, within 24 of where it
stands (answer 1; L1, L2); strikes name an origin, sky (a roof shelters) or ground (height shelters, rise 2-4) (answer
2; L3); the hero's day cooldown stays and the per-base lock is gone (answer 3; L4); the text line is gone and the
warning is the magic circle and the rising pulses (answer 4; L5; the sound superseded by 15.4); base moves stay rare as
the lead chooses (answer 5; L6); and no rule spares the targets (item 24; L7). The examples aim their discs (E1, E2), E6
strikes from the ground, and the tests and scripts follow.

**Where this revision departs from the lead's decisions, and why.**

- **L2's cast range: 24, not 48, kept by the lead after the critique.** L2 set 48 as PROPOSED and asked the study to
  measure 24, 32, 48 and 64 against counterplay (B3, B6). At 48 a hero on an open gate's road axis, 24 blocks out,
  aims at a base's centre and strikes all of it, and no garrison of up to nine stops it at any level. At 24 what it
  strikes falls with how far out it stands: 100% from the gateway, 97% from 8 out, 91% from 12, 82% from 16 and 66%
  from 24 (`sight.py`). Inside the walls the range costs almost nothing (76% of yard cells see the centre within 24,
  79% within 32), and 24 is today's longest range. The counterplay against a caster outside the walls is weak at 24
  too: in the gateway only guards that happen to be at that gate's post stop it (odds about 0.3 for a garrison of
  nine, `numbers.py` part F), from 8 out almost never, from outside a shut wall never in time. Under L7 that is not a
  defect; the lead keeps 24 for the coverage-by-distance reason. The first revision's leash argument is dropped:
  guards sent at a caster are not held by the leash (B6), and raiders have none.
- **The yard circle's cap: 20, not 24** (L7 asked for a fixed property if the base tier lost its meaning without the
  quarter rule). With yard circles of 24, one from the plaza covered 75% of a base, again and again, with no channel;
  at 20 it covers 52%, 25% from against the wall outside and 20% from 4 blocks out. The base tier keeps the whole base
  in one strike, the strike from outside the walls and its cap of 60. It does not keep the most damage per 120 s fight
  (a yard skill's 96 against 60); the war critic's verdict is that damage per fight was never the base tier's meaning,
  since today's squad-tier area skills reach 144 a receiver in such a fight (2.1), and the cap of 20 stays.
- **Added to L3.** The plane of a ground strike lies on the ground the caster stands on, at most 1 block over it: L3's
  ground circle lies on the ground, and a roof is not ground, a fixed property of the origin. A column's floor (0.5) is
  where the circle is drawn and a bolt starts, never a roof. A body that is not on the ground counts at the first
  surface below its feet unless it flies, glides, hovers or levitates, so no jump of any height dodges (a plain hop
  reaches 1.25, Jump Boost II 2.52): a fixed rule, where the critique proposed a 20-tick timer, since a body in the air
  lands where it lands.
- **Added to L5.** The sky circle hangs 24 over the plane (measured; the draft's wheel at 40 is not seen from the area's
  centre); the draft's fog tint and its client option are dropped; the pulses, the swell and the break start silent so
  the caption holds with the Hostile slider at 0 (superseded by 15.4: a silent refresh a second); the sound carries to
  the payload's edge (96 for both tiers); NPCs perceive the circle as far as the payload reaches (the area + 64), and an
  enemy of the caster that sees it from outside keeps out, as a player would (B1).
- **For the lead to confirm**: the day cooldown spent only when a strike lands (B8); the yard tier's sound range of 96
  (2.4, 7.4); the column's floor (0.5); NPCs keeping out of a circle they see from outside (B1).

**The L7 audit.** The doc was searched for refused, until, ADJUSTED, `SHELTER_TIME`, `TIER_RULE`, raised, wait, gate,
lock, fight and sight, and each rule judged by one test: does it hold back, delay, soften or refuse a big move because
of the targets' state?

| Rule in the first revision | Now | Why |
|---|---|---|
| A yard move refused over a quarter of a base | removed | keyed on targets in their base; now fixed yard sizes (2.1) |
| An open circle refused where a base was in reach | removed | gone with the open circle (answer 1) |
| Lair strikes refused until BM0; lair heroes barred | removed | spared monsters that cannot hide; BM15: a capability |
| `cover: ground` refused until BM13 | removed | never refused for want of a reachable height; BM14 is a capability |
| Tier waves refused because NPCs cannot jump | changed | "not built yet" until BM13a's engine work; then allowed |
| `SHELTER_TIME`: wind-up raised to targets' time to cover | removed | keyed on targets; the 8.0 s floor is fixed |
| The open circle's 1.0 + r / 4.3 + 1.4 s | removed | the same, keyed on how long targets need to leave |
| The per-base lock and its race | removed | a refusal keyed on the struck base (L4) |
| The selector's "at least 3 enemies unlikely to reach cover" | removed | waited for an unready enemy |
| 10.2: a home strike's threshold rises if raids fall | removed | held strikes back to spare raiders; now reported |
| 5.7: "the warning grows" if few reached cover; "a timing moves" | removed | fed readiness back; now measures only |
| The text line on the action bar | removed | the owner's answer 4, not a mercy rule |
| A tier move only in a fight, an enemy in sight | removed | keyed on targets in sight; the aim is still sight (B9) |
| The tier's least time to first damage, 8.0 s | kept | fixed whatever targets do: the countdown the owner asked for |
| The magic circle and the sound | kept | the owner's warning (answer 4) |
| The caster's speech moved to the first hit | changed | no text before the first damage (L5); it delays nothing |
| The channel of 65% | kept | the defenders' own play, not a wait |
| The day cooldown; energy; the 120 s gap | kept | the owner's cooldown (answer 3); costs |
| A start refused for an unseen, out-of-range or unloaded aim | kept | the hero's own sight and presence (player-like) |
| The 30 s wait after a refused start | kept | keyed on the hero's own failed start, never on its targets |
| The ground plane at most 1 over the caster's ground | kept | the circle lies on the ground and a roof is not ground |
| No jump counts as above the level | kept | one fixed rule for every body, whatever it does |
| A storm names an origin besides its marks (B5) | kept | a property of the move's file, not of its targets |
| `TIER_RULE` and `FRAMES_RAISED` cases | kept | properties of the hero's file |
| The selector gate until BM12; both halves together | kept | the build's state and order, not a check on targets |
| `heroes.bigMoves` false | kept | the server owner's switch for the feature, not keyed on targets |
| NPCs that are fighting keep fighting; the 1.0 s reaction | kept | equal treatment: a player's choice and reaction |
| NPCs keep out of a circle they see from outside | added | the targets' own player-like choice; holds no move back |
| The opening gap of a fight (H2 6.3) | kept, flagged | a rule of every hero's fight; for item 24's code audit (15.2) |

**The critique of this revision (2026-12-10).** Two critics read it: the owner's-intent critic (O) and the numbers,
war and engine critic (N). Each finding was checked against the files and the scripts' reruns before acting. The two
majors on the strike from outside a shut wall and on the caster's speech were decided by the lead: a base move needs no
seen enemy, and no text of any kind goes out before a yard or base move's first damage.

| Finding | Verdict | What changed |
|---|---|---|
| O, N: no wall-foot strike with no enemy in sight | accepted (lead) | 8.8, 8.10, B9, Q7, BM9, BM12; tests 21, 22 |
| O, N: the caster speaks text at the start | accepted (lead) | at the first hit (B4, B11, 8.5, 11, 14); test 12 |
| N: a caster 8 out on a gate's road strikes 96% | accepted | B3, B6, In short, 10.1, 10.2, Q7; 24 kept (lead) |
| N: the brackets put a whole garrison at one post | accepted in part | `numbers.py` F: two swords least; 0.34, 0.27 |
| N: leaving by a gate is not leaving the disc | accepted | `leave.py` D: 6.7 s, 9.7 s, 19% (B5, 2.4, 5.4, 5.7, 11) |
| N: BM0 holds Java work and a campaign measure | accepted | BM15 lair cover; the Hollow measure in BM9 (10.4, 12) |
| O: a ground circle's surface is undefined over roofs | accepted | the floor (0.5, 2.2, 4.2, 7.2, 7.3); test 20, BM5 |
| O, N: NPCs perceive at the area + 16, players at + 64 | accepted | + 64; enemies that see it keep out (B1, 2.4, 8.9) |
| O: the lead's readings credited to the owner | accepted | In short, B4, 0.6, 15.1 |
| O: In short's flare, ring height, stopped strike | accepted | In short, E2, B8, 14 (the day starts on landing) |
| O, N: the leash argument for 24 | accepted | dropped (B3, 15.3) |
| O: three rules missing from the L7 audit | accepted | the plane, the fight and sight rule, the storm's origin |
| O: the atlas shows blank in a viewer | accepted | `circle_atlas_sheet.png` by `atlas_sheet.py` (7.3, BM5) |
| O: 0.5's hop height pointed at 2.2 | accepted | B5, 5.4 |
| N: two walk models in B6 and 5.5; the attack goal's pace | accepted | one model, part B (7 of 30 verdicts move); 1.2 |
| N: 86% and 39% are of health; B3's 14 s is not arrival | accepted | B6, B3 |
| N: "at most 20% from outside" | accepted | 25% against the wall (2.1, E3, 15.3) |
| N: a Jump Boost II hop clears a rise of 2 | accepted, other fix | no jump counts (0.5, B5, 13.1, 14) |
| N: the caption lasts 3 s with the Hostile slider at 0 | accepted | silent start; now a refresh a second (B4, 15.4) |
| N: no GameTest counts client sounds; 96 past the payload | accepted | cue unit test, F3 (9.2); 96 to payload's edge |
| N: test plan gaps | accepted | `skyAccess` list, 11.3 not 12.0, tests 21-26, tests by task |
| N: the aim function drops enemies beyond 24 | accepted | the seen face nearest each far enemy (8.10, 13.1) |
| N: 0.67 strikes a day is an upper bound | accepted | 5.5, 9.4 |
| N: yard against base per fight | accepted | one sentence in 2.1 and here; no size or cap changed |
| O: the look colour words are in no palette | accepted | BM1 adds them (12.2) |

The critic's standoff shares (96%, 90%, 81%, 65%) put the aims half a block off the box's cell centres; the committed
`sight.py` counts the same centres from the aim cell's centre (97%, 91%, 82%, 66%) and the doc uses those. The critic's
"at least three guards at the post" tried one archer and two swords; `numbers.py` part F tries every share and finds two
swords enough at level 1.

**Doubts for the lead.** The disc of 35 is 1.6 times a base's area where the owner wrote "the average size of a base"
(question 6). From outside a shut wall the base tier reaches two thirds of a base and no garrison stops it; with a gate
open, 97% from 8 out and almost no garrison stops it (B3, B6; question 7). Until BM14, a ground strike hits every NPC
under it that stays, while players can pillar out (5.4). Two base heroes on one raid split any garrison (5.5). The
hero's standing display, its boss bar's ready mark and its name tag's energy, changes at a tier move's start as for any
ultimate: whether that counts as text is for the lead (B4). The render route of 8.7 is unverified in game. The glyphs
were checked coarsely and upright only, and some kept glyphs read as letters by eye (7.3).

### 15.4 The owner on the sound (2026-12-10)

After the revised design's previews, the owner wrote (verbatim, typos and spacing kept; HANDOFF item 22):

> "One thing i would like you to change is the magic circle sound, instead of a music note playing each second (thats
> whats sounds to me) it should be a constsnt  magic gathering sound, i dont know how to explain very well, and each
> hero that has it should have their own unique sound"

What changed:

- The pulses, the drone and the swell are gone, with their eleven baked pieces (64,163 bytes). The warning sound is
  one continuous gathering a hero, rendered by the client from the circle's payload (7.4, engine option (c)). The
  circle (7.3) is unchanged and still lights one ring a second; thunder and the hit sounds are unchanged.
- The lead's reading of "a constsnt  magic gathering sound" (the lead's words, not the owner's): energy being drawn
  in, with no beat, that grows all the way (louder, brighter, denser), never dips, holds no pitch and surges into the
  hit; a stop collapses it instead of playing a note.
- The lead's reading of "their own unique sound": a hero's sound is its element's family and numbers drawn from its
  id; an author may set some of them (`gather`, 15.2); and a lint refuses a made hero that measures within θ of
  another by a distance on the audio, or whose swirl is not shown to be heard (7.4). What it promises is "not a
  re-render of another hero", not "a sound you will always tell apart": the closest pair it lets through is for the
  owner's ear (14.1, question 8). A server's own heroes get their sound the same way but are not linted.
- Measured (`gather_measure.txt`, the run of 2026-12-11; every target PROPOSED): no 1 s beat (autocorrelation at 1 s
  -0.010 to 0.063, limit 0.20; the pulse sketch 0.81); no onset over 1.57 times the median (the pulses 15.5); a rise of
  11.5-13.3 dB with no dip over 0.82 dB (the pulses 9.55 and 5.79); the centroid up 1.09-1.81 octaves; the grains' share
  of the mix up 2.7-8.2 times (their own stem's density index up 4.4-11 times); the swirl over the noise ceiling on
  every probe, though fire's only just (7.4, an open item); no held pitch (the pulses 0.60); a surge of 4.0-7.4 dB; a
  collapse of 28.6-43.0 dB within a second. The four examples, example A at 8 to 24 s, the four examples stopped at 5 s
  (and A at 2 and 7.5 s) and 32 probe heroes at 8, 11 and 13 s pass every target. After the lint the smallest distance
  among 36 heroes is 1.79, and among 25 fire heroes 1.69 (θ 1.6).
- Nobody has heard it yet: the four example WAVs, the two fire pairs and `circle_preview.mp4` are for the owner's
  ear, and BM5 adds a listening in game (12.2).
- In the same pass this file follows HANDOFF item 24's last bullet: item 14's hard defence has ended (0.1, 0.4, 1,
  B12, B13, 10.2; the pairing's question is in 15.2).
- Touched for the sound: In short, 2.4, 2.7, B4, 5.2, 7.1, 7.3, 7.4, 8.4, 8.7, 9.1, 9.2, 12.2, 13.1, 14 (L5), 14.1
  (question 8), 15.2, and 15.3, whose rows on the sound are marked as superseded.

**The critique of the gathering sound (2026-12-11).** One critic reran the script (it gave every WAV and the
spectrogram again byte for byte), measured the sound with features of its own and read the vanilla sources. It
accepted the sound's shape and engine option (c) and raised seven findings. Each was checked against the files and
measured again before it was applied; all seven held. The script was then run again and every preview it makes was
remade (`gather_measure.txt`, 2026-12-11).

| Finding | Verdict | What changed |
|---|---|---|
| 1. θ = 1.5 sat inside the distance's own noise (major) | real | 3-render features in spread units; ν 1.3, θ 1.6 |
| 2. no two heroes of one element to hear; no question (major) | real | two fire pairs; 14.1 question 8 |
| 3. "denser" and "faster swirl" not shown in the mix | real | the swirl moves level, tilt and bands; two targets |
| 4. the stream's threading unspecified | real | a worker fills a 3 s ring; `read` only copies |
| 5. the cut queued up to 2 s before a late hit | real | no cut in the stream; its top held; stop at the hit |
| 6. the break stream not counted | real | at most 2 streams a listener, of either kind |
| 7. captions at range 16; streams at a slider of 0 | real | caption events at 96; no stream at 0 |

1. **θ inside the noise.** Checked: `probe_fire_1` against its own render with other random numbers measured 2.00 by the
   old distance (its shape 0.75, its motion 2.72), over the old θ. A scratch check (4 elements x 6 heroes x 3 renders,
   not kept) found each shape number's variance between heroes a median 34 times its variance between renders of one
   hero, but the motion numbers' only 1.5-11 times, mostly 2-4: the old distance's motion half was mostly noise. The old
   lint kept a hero still too close after salt 8 without a word. Changed (7.4): each feature is the mean of three
   renders, divided by its re-render spread (a frozen table from 24 calibration heroes); the anchors cover all 36 heroes
   (largest 1.28, so ν = 1.3 and θ = 1.6); 25 fire and 25 frost heroes fit, with 4 fire heroes re-rolled and none out of
   salts; a hero out of salts is reported; 7.4 and this section say what the lint promises, "not a re-render", not "a
   sound always told apart". Not done: the critic's other remedy, a few distinct kinds in each family; it is question
   8's fallback.
2. **No pair of one element.** Checked: the four examples are shock, fire, frost and venom. Changed:
   `gather_pair_closest.wav` (the closest of 25 fire heroes after the lint, 1.69, then the first again with other
   random numbers) and `gather_pair_median.wav` (a median pair, 4.32); question 8 (14.1). The critic's short ABX
   listening at a few distances is the owner's ear (question 8) and BM5's listening (12.2).
3. **Denser and faster, in the mix.** Checked: with the old synthesis and the new distance, the swirl stopped measured
   about what a re-render does for example B (0.88 against 0.75), example D (1.07 against 0.71) and a blight probe (1.10
   against 1.09); the density index is read on the grain stem. Changed (7.4): the swirl now swings the level of the bed
   and the texture, the spectral tilt, the texture's main band and the grains' band, more as the gathering grows; a
   grain keeps its level as the rate rises; the family rises were lowered to 8.2-12 dB so the heard rise stays within
   14 dB. Two targets measure it on the mix: the swirl stopped measures over ν on every probe (at least 1.34, and the
   lint checks it per hero; fire's only just clears ν, an open item in 7.4), and the grains' share of the mix grows at
   least 2 times (2.7-8.2 on the examples, 2.36 at worst on the probes). The density row now says it is read on the
   stem.
4. **Threading.** Checked in the 1.21.1 sources 7.4 cites (`SoundEngineExecutor`, `SoundBufferLibrary`, `Channel`,
   `ChannelAccess`, `SoundEngine.play`). Changed: 7.4 "Rendered ahead; `read` only copies" and 13.1 "The stream's
   reader".
5. **The queued cut.** Checked: four 1 s buffers are queued (Channel.java:19-20, :128-133). Changed (7.4, 13.1): the
   stream never renders the cut; past the projected hit it holds the surge's top; the instance stops at the hit's
   tick (SoundEngine.java:241-243); the 40 ms cut belongs to the reference render only.
6. **The break stream.** Checked: the streaming pool (Library.java:92-97, :286-293) and the silent drop
   (SoundEngine.java:374-378). Changed (7.4, 9.2, 13.1): the cap counts both kinds and a break pre-empts the farther
   stream; the gathering stops at its tick and the break asks for its channel a tick later, so a circle never holds
   two streams; the sketch's interrupt has the same 50 ms gap (`BREAK_GAP`).
7. **Captions and sliders.** Checked: SubtitleOverlay.java:120-133, :172-179; SoundEventRegistrationSerializer.java:62;
   SoundEngine.java:265-268, :355-368. Changed (B4, 7.4, 9.2, 15.2): two silent static caption events with
   `canStartSilent` and `attenuation_distance` 96; no stream prepared while the Hostile or Master slider or
   `heroes.soundVolume` is 0.
