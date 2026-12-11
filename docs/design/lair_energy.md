# The Hollow's energy: lairs that gather, grow, breed and watch

Design, 2026-11-25, with a critique the same day (section 11); the owner accepted the three defaults of section 10 on
2026-11-26. **Built** on 2026-12-03 in tasks T1 to T8: T1 (the pure rules, no game change), T2 (the energy in the
game: gathering, kill energy, paid spawns), T3 (the growth engine), T4 (nests in the campaign: sites, the cap by nests,
the forced ground, an interim choice), T5 (the watch spire and the sense it grows), T6 (the full choice: the threat, the
garrison, the reserve, the log line, the raid party by kind), T7 (presentation and tools) and T8 (the docs), their notes
in 9.1. The live check, T9 (7.4), comes with the combined round, beside `arrows.md`'s T13. The tasks are section 9's
(cite them as "lair_energy T1" and so on, since `HEROES_V2.md` 15.9 has T1 to T3 of its own). It answers the
open question about the Hollow's fixed 300-block sense of settlements (`knowledge.md` 9; `recon.md` 8, whose revision of
2026-11-25 already points here in its answer 3) and replaces the 300-block sense: the sense is kept, but its range now
grows with a building (section 3.4). Since 2026-12-10 (`no_mercy.md` NM2, NM13, LC2; to be built in NM-T3 and NM-T12) a
lair's first raid comes at its first sensing, it buys spiders and creepers beside zombies and skeletons (the lead's
reading of the owner's answer 1), and its undead deal full damage to NPCs.

## 0. The request, and the design in brief

The owner's words (2026-11-25): "monster lairs can automatically gather energy and spend energy. Its energy can be spent
on extra buildings nearby, more monsters or increasing detection range".

1. **Energy** is a number each lair keeps (`BaseState.lairEnergy`, saved), 0 to 300. Every 400 ticks the lair gathers 1,
   or 3 at night (about 110 a day). A person (a faction NPC, a hero or a player) who dies on the lair's own ground adds 10,
   and so does a kill its monster makes away from home, once that monster walks back. Each lair keeps its own energy.
2. **Buildings.** The Hollow has no builders. Its lair **grows** them block by block, one block every 5 seconds, as
   vanilla's sculk spreads from a catalyst. Each grown block is shown with sculk particles and the sculk spread sound.
   All blocks are vanilla, and anyone breaks them at their own hardness and gets vanilla drops. There are two kinds:
   * the **watch spire**, a bone column on the hall's roof above the heart (54 blocks), which is how detection grows;
   * up to two **nests**, low mounds of mossy stone and bone in the lair's diagonal quadrants, wholly on its 28-block
     ground (53 blocks each). Each nest raises the monster cap by 4 and is where new monsters come out.
   A broken block loses its share of the effect, with no refund, and the lair grows it back. At the lair's fall its
   buildings stay as ruins.
3. **More monsters cost energy**: a zombie 12, a skeleton 16. This replaces today's free respawn and the cap's growth of
   one a day. The cap is now 5, plus 4 for each working nest, at most 12. Spawning keeps today's rules: vanilla zombies
   and skeletons, vanilla loot tables, the lair's mark, the 10-block leash, and one spawn per 400 ticks. A spawn needs a
   free cell to stand in; a lair with none, or in peaceful difficulty, spawns nothing and pays nothing.
4. **Detection** stays a sense, the kept exception, but it is no longer 300 for free. It starts at **96** and grows by
   **5 for each standing block of the spire's column**, up to **256**. A lair always has room to grow its spire, because
   the spire stands on its own roof, so every lair can come to sense any settlement within 256. Breaking the spire blinds
   the lair again until it regrows.
5. **The Hollow's choice** is a pure, testable rule run every 100 ticks. In order: defend when its monsters fight on their own ground;
   keep at least 4 monsters; repair a finished building that lost blocks; grow the spire while it senses no settlement;
   buy monsters up to the cap; grow nests; grow the spire higher; save. A rule that cannot act this period (no free
   spawn cell, no cell it can grow) gives way to the next; a rule that cannot pay waits. Growth keeps 16 energy in
   reserve once a settlement is sensed. Nothing is said in chat. Players see the growth itself, and operators see the
   decision.
6. **Raids are kept**: once every 30000 ticks, with at least 4 monsters, on the nearest settlement it senses, sending half
   its monsters. Losses now cost energy, so every raid is an investment the lair has to rebuild.
7. **Balance** (a model, section 5.2). The raid clock is unchanged and both live lairs sense their settlement by day
   0.55 and 0.69 after they are built, so the first raid comes at the first sensing (`no_mercy.md` NM2). The first party
   has 2 monsters (today 3), the next two 3 to 5. Lairs hold 7 to 9 monsters on day 3 and 10 to 12 on day 5 (today 8 and
   10), and send 5 or 6 from the fourth raid (today 4 to 5). Monsters killed at a lair now cost it energy to replace
   (today they come back within 400 ticks). Since 2026-12-10 lairs buy spiders and creepers too (`no_mercy.md` NM13: the
   owner ended the hard defence; the kinds are the lead's reading of their answer 1).

Added beyond the three things asked for (the owner welcomes additions when told): deaths on a lair's ground and kills
its monsters carry home also give energy (2.2); the lair answers a fight at home first (4.3, rule 1); a raid party keeps
the lair's mix of kinds (4.4); a `war.lairEnergy` switch gives today's lair back for comparison runs (6.8).

Considered and left out: a bone wall round the lair (it would blind a recon watching from the ground, `recon.md` 3.7),
outposts (a second, smaller lair; question 3) and monsters that build (section 3.2.7). Spiders and creepers, left out at
first for the hard defence, are in since 2026-12-10 (`no_mercy.md` NM13, the lead's reading of the owner's answer 1;
3.1, 3.3).

## 1. Today (what the code does)

| What | Today | Where |
|---|---|---|
| The lair | a 15 x 15 hall: walls of mossy cobblestone and cobblestone 4 high (a third of the top course broken) with a 3-wide, 3-high gap in the middle of each side, a roof at y+4 over the inside (one roof block in nine left out at random), the heart at the centre, the spawn point at (3, 0, 3), the ground levelled ±8 and cleared 16 up; no plan (`structures` is empty) | `LairLayout`, `BaseBuilder.buildLair` |
| Monsters | vanilla zombies (60%) and skeletons, `finalizeSpawn(EVENT)`, a leather helmet with drop chance 0 when they spawned without one, persistent, marked `factionclash_lair` = lair id, leashed 10 blocks from the centre (`restrictTo` + `MoveTowardsRestrictionGoal`) | `BaseBuilder.spawnLairMob`, `FCEvents.onJoin` |
| How many | 5 at the start (`lairBaseCap`), +1 every 24000 ticks to 12 (`lairMaxCap`); a missing one is replaced **for free**, one every 400 ticks | `FactionDirector.lair` |
| Losses | a monster that falls within 28 blocks (`LAIR_GROUND`) is missed at once; one that falls further off after 6000 ticks away | `FCEvents.onDeath`, `FactionDirector.lair` |
| Raids | every 30000 ticks (`lairRaidIntervalTicks`) from its building, with at least 4 monsters, on the nearest standing settlement within **300 blocks** (3D distance), sending max(2, half) of them; raiders walk to the heart (`restrictTo(heart, 4)`), each one within 4.5 of it adds 100 a period, 3000 breaks it; the raid ends at the target's fall, with no raider left, or after 24000 ticks (changes with NM-T3: `no_mercy.md` NM2) | `FactionDirector.lairRaid` |
| The sense | "The Hollow senses settlements within its territory": an exception to "a faction knows only what its people saw", kept for the owner's word | `knowledge.md` 9, `recon.md` 8 |
| Damage | zombies and skeletons deal half damage to NPCs (spec 14); spiders full (changes with NM-T3: `no_mercy.md` LC2) | `CombatRules.isUndeadHalfDamageSource` |
| Chunks | the chunks of the hall's MIN/MAX box (±8) are force-loaded, ticking (`ChunkLoading.forceBase`); a monster more than 28 blocks out carries a 3 x 3 ticking area. Chunks one or two away from forced ones are loaded but tick no entities (vanilla ticks entities only at ticket level 31, `ChunkLevel`) | `ChunkLoading` |
| The director | the lair's step runs every 100 ticks only while a campaign is started (`CampaignManager.tick`), so GameTests call it themselves | `FactionDirector.tick` |

**Live numbers** (seed 20261107, `fc start 256`, the verification campaign of `knowledge.md` 12, and the logs of the two
before it):

| lair | centre | settlements by distance |
|---|---|---|
| 5 | (272, 64, -48) | Tide Alliance 132, Stoneguard 143, Ember Legion 244, Grove Covenant 320 |
| 6 | (208, 69, 240) | Ember Legion 172, Stoneguard 295, Grove Covenant 334, Tide Alliance 417 |

Lairs are placed at least 100 blocks from every settlement (`CampaignStarter.tooClose`). On this map 300 blocks
reaches all but one or two settlements, so the "sense" is in effect "knows every settlement".

| day | lair monsters (both lairs, verification run) | Hollow raids launched (monsters sent) |
|---|---|---|
| 1 | 6, 6 | 1.28: lair 5 on Tide (3), lair 6 on Ember (3) |
| 3 | 8, 8 | 2.53: 3 and 2; 3.78: 3 and 4 |
| 5 | (lair 5 razed at 4.04), 10 | 5.03: lair 6 (4) |
| 7 | 12 | 6.28: lair 6 (5) |

Days here are the world's clock (`gameTime` / 24000, as `rolltrack.py` logs it). The raid days are the server log's
"Hollow lair N raids" lines placed between the `FC_DUMP` lines' `gameTime` round them (30331 to 31196 for the first,
then 60428 to 61090, 90239 to 91094, 120195 to 120878, 150624 to 151210): the lairs were built at about day 0.025, and
each raid came 30000 ticks after the last, the first 30000 after the building, exactly the code's clock.

In none of the three campaigns did the Hollow raze a settlement. The polls (every 659 ticks) saw five one-monster dips
across both lairs in their first four days, and none at lair 6 after day 4. The free respawn puts a loss back within
400 ticks, so most dips fall between two polls, and a raider missed 6000 ticks after its death looks the same as a loss
at home: the record gives no rate of losses at home. Councils raided lairs: the Tide Alliance launched on lair 5 at day
3.94 with 3 soldiers against 8 monsters (3 of them away on the lair's own raid of 3.78), razed it by day 4.04 and lost
none. In the first run the Ember Legion broke the Hollow's last lair at day 7.19 with 8 soldiers.

## 2. Energy

### 2.1 What it is

`BaseState.lairEnergy`: an int per lair, saved under `"lairEnergy"`, from 0 to `ENERGY_MAX` (300). A new lair starts
with 0. An old save's lair also starts with 0 (the key is missing, section 6.7). Gathering beyond the cap is lost.

### 2.2 How it is gathered

| Source | Gives | Decided | Why |
|---|---|---|---|
| A base rate | **1 every 400 ticks** by day | yes | the lair "breathes": a steady income that makes the request's "automatically" true. 400 ticks is today's spawn tick, so nothing new runs more often |
| Night | **3 every 400 ticks** from dayTime 13000 to 23000 (`Job.isNight`'s window) | yes | monsters are of the night, as in vanilla (they spawn and stay out at night); 35 day pulses + 25 night pulses = **110 a day** |
| A person dying on the lair's ground | **+10** for a faction NPC, a hero or a player that dies within `LAIR_GROUND` (28, horizontal, `FactionDirector.atLair`) of the centre, whatever killed it, except a generic kill (`DamageTypes.GENERIC_KILL`: a faction's fall killing its members, an operator's `/kill`), which is no death in the world | yes | vanilla's sculk catalyst feeds on deaths near it (whoever caused them); a raid that fails at a lair feeds it. The lair knows of it at once, as it already knows of its own monsters' deaths on that ground (the roll call's rule) |
| A kill its monster makes away | **+10**, carried by that monster (`factionclash_carried` in its data, the killer being the death's source entity, a skeleton for its arrow) and given when it is back within 28 blocks; lost if it dies first. A death on the ground counts once, by the row above | yes | the Hollow knows only what its own people bring home (`knowledge.md`; the same as an NPC's experience carried home) |
| Animals, wild monsters, its own monsters' deaths | 0 | no | a kill farm of cows or wild zombies at a lair would feed it for nothing |
| Monsters alive | 0 | no | more monsters giving more energy compounds: a full lair would only grow faster |
| Darkness or biome | 0 | no | a lair in a dark forest would out-earn one on plains, and the map, not the play, would decide |
| Buildings | 0 | no | same compounding; buildings are what energy buys, not where it comes from |

The pulse is pure: `LairRules.gain(night)` returns 1 or 3; `LairRules.add(energy, n)` clamps to 300.

### 2.3 Several lairs

**Each lair keeps its own** energy. No energy moves between lairs.

* Lairs stand 100 blocks or more apart. Sharing would need a carrier walking between them, or a second sense.
* A lair that falls loses its own energy and nothing of another's (sections 3.2.6 and 6.3).
* Each lair raids its own nearest settlement, so their needs are separate anyway.

## 3. Spending

### 3.1 Costs

| Item | Cost | Notes |
|---|---|---|
| zombie | **12** | the cheapest |
| skeleton | **16** | ranged, the lair's better defender |
| spider | **16** (PROPOSED) | climbs walls, a skeleton's price |
| creeper | **24** (PROPOSED) | blasts walls and dies in its blast, two zombies' price (`no_mercy.md` NM13) |
| a building block | **2** | spire and nest alike, paid as each block grows |
| the watch spire, whole | 108 (54 blocks) + 2 per roof hole filled under it | section 3.2.1 |
| a nest, whole | 106 (53 blocks) + 2 per root block under it | section 3.2.2 |

In peaceful difficulty a lair neither spawns nor pays: vanilla discards a monster there on its next tick
(`Mob.checkDespawn`), so the lair checks the difficulty first and the spawn gives way to the next rule (4.3). Elsewhere
a spawn needs a **free spawn cell**: the cell and the one above it hold no solid block and no fluid, and nobody stands
there. Without that check a player's block on the spawn point would make every bought monster suffocate as it appears,
and the lair would pour its energy into deaths. The lair tries its spawn points in turn (4.3 and 3.3); with none free,
there is no spawn and no payment. A spawn is paid once `addFreshEntity` succeeds.

### 3.2 Buildings

#### Who builds them

**The lair grows them.** No monster builds anything.

* The Hollow has no hands. Vanilla zombies and skeletons have no goal for carrying or placing blocks. A zombie
  laying bone blocks would be new AI with no basis in the game.
* Vanilla already has a world that grows by itself: sculk spreads from a catalyst, with nobody placing it. The lair
  grows in the same way: from the heart outward, one block at a time, with sculk's particles and sound.
* The standing rules are about NPCs: they break and place blocks at player speed, and the same rules apply to NPCs and
  players. Growth is not an NPC acting. It is how this one faction builds, the way settlements build with builders and
  stone. Players cannot join the Hollow (`/fc join` takes human factions only), so no player ever has, or lacks, this
  way of building. It is still a Hollow-only rule beside the sense, so question 2 asks the owner.

How growth looks and behaves (`LairGrowth.step`, once per director period):

* **One block per lair per 100 ticks** (5 s), at most: slower than a builder at work. A watching player sees a spire
  rise about 12 blocks a minute.
* In plan order: plinth, then column and ribs bottom-up for the spire; walls, then roof, then the cobwebs for a nest. A
  block always grows on or beside a solid block, its own or anyone's, never floating. So a foreign block in the spire's
  column is grown round (the column goes on above it), and a cell whose block was broken grows back in place, as any
  repaired plan block does.
* A block grows only into **air or a replaceable cell** (grass, a flower, a snow layer, a fern). It never replaces a
  solid block or a fluid. It never grows into a cell where an entity stands: the builders' `BlockWork.obstructed` check,
  so nobody is walled in. It never grows in an unloaded chunk.
* A cell held by **someone else's block** (a player's dirt, a fallen gravel block) is **skipped**: the lair has no hands
  to clear it, and growth goes on with the next cell. A foreign block costs the spire 5 of range and a nest one of its
  53 (3.2.2 says how many must stand), so one block cannot stop a building. A player who fills six cells of a nest
  before they grow keeps that nest from working until the blocks go: that is counterplay anyone has, and the lair grows
  its other nest meanwhile.
* A cell held by an entity, or in an unloaded chunk, is passed over **for this period** only. When no cell of a building
  can grow this period, the rule that chose it gives way to the next (4.3), so a monster or a player standing in a
  broken cell never stops the lair's spawning.
* Each grown block: `level.setBlock(..., UPDATE_ALL)`, a burst of 6 `ParticleTypes.SCULK_SOUL` at the block, and
  `SoundEvents.SCULK_BLOCK_SPREAD` at volume 1 (vanilla's 16-block range).
* Growth ignores `mobGriefing`, as builders' placing does: it is the faction's building, not a mob changing the world.
  A creeper's blast keeps obeying it.

#### 3.2.1 The watch spire

**Where.** On the hall's roof, above the heart. One per lair. The roof is levelled with the lair, force-loaded, inside
the lair's own land and inside nobody else's, so the spire never needs a site search and can never fail to find a place.
So every lair can come to sense any settlement within 256 (`lairDetectMax`): lairs start at least 100 blocks from every
settlement, and the base range is 96. A lair whose nearest settlement is farther than `lairDetectMax` never raids, as
today beyond 300; on the larger maps of ROADMAP Phase 3's far-apart starts the key must grow with the map.

**Plan** (relative to the heart at (0, 0, 0); the roof is y = 4):

| part | cells | block |
|---|---|---|
| roots | any of the 9 roof cells under the plinth (x, z in -1..1, y = 4) that is air (the hall's random roof holes) | mossy cobblestone |
| plinth | 3 x 3 at y = 5 | cobbled deepslate (9) |
| column | (0, y, 0) for y = 6 to 37 | bone block, axis Y (32) |
| ribs | at y = 13, 21 and 29 (column heights 8, 16, 24): the four cells beside the column | mossy cobblestone wall (12) |
| crown | (0, 38, 0) | soul lantern (1): a light seen from afar at night |

That makes 54 blocks, plus 0 to 9 roots. A rib grows right after the column passes its height, and the crown grows last.
The hall's interior (y 0 to 3) is untouched, so the heart, the raiders' way to it and the monsters' room do not change.
`Terrain.level` cleared the air only up to 16 above the floor. Higher up, a cell held by terrain (an overhanging cliff,
a tree's leaves) is skipped like a foreign block.

**Effect:** the detection range (section 3.4): 96 plus 5 for each **standing bone block of the column**, at most 256. It
counts the standing column cells, not the unbroken run from the plinth, so one broken block costs 5 blocks of range, not
the whole spire.

#### 3.2.2 Nests

**Where.** In the lair's **diagonal quadrants**. A building cell (dx, dz) from the centre must have
**min(|dx|, |dz|) ≥ 12** and lie **on the lair's ground**, dx² + dz² ≤ 28² (`FactionDirector.atLair`, the same 28
blocks the roll call, the kill energy and the threat use). The ground is a circle: a square corner out to 26, as first
written here, reached 36.8 blocks from the centre at (26, 26), off the ground, so a death or a fight in that nest
would not have been the lair's. With the 5 x 5 footprint, 34 origins per quadrant fit, and every nest cell lies within
22 of the centre on either axis. One building per quadrant and at most 2 nests, so two quadrants always stay free
(section 3.2.3 has the rest of the rule).

**Plan** (a 5 x 5 footprint, its mouth facing the lair):

| part | cells | block |
|---|---|---|
| roots | under any footprint cell whose ground lies below the site's floor (spread ≤ 2, so at most 2 per column) | coarse dirt |
| walls | the 16-cell ring at y = 0 and y = 1, minus a 3-wide, 2-high mouth in the middle of the side nearest the hall (ties: the side facing along x) | mossy cobblestone (26) |
| roof | 5 x 5 at y = 2: the ring bone block, the 3 x 3 inside mossy cobblestone | bone block (16), mossy cobblestone (9) |
| inside | the two inner corners away from the mouth, at y = 1 | cobweb (2) |

That makes 53 blocks plus roots. The inside is 3 x 3 and 2 high, and the mouth 3 wide and 2 high, so a zombie or a
skeleton can walk out. **Spawn point:** the inside's middle cell, at y = 0.

**Effect:** while at least **48 of its 53** planned blocks stand (90%), a nest **works**. A working nest raises the
lair's cap by **4**, and new monsters come out of its mouth (with two nests, they take turns). Below 48 the nest stops
working until it is grown back to 48. The roots do not count toward the 48.

#### 3.2.3 Where a nest may go

`LairRules` has the pure geometry and scoring; `LairSites` reads the world. A nest's origin is valid when every cell of
its footprint and plan:

1. lies in one quadrant, as defined above;
2. stands on ground whose height varies by **at most 2** across the footprint, and that ground is within 6 blocks of the
   lair's floor. The nest's floor (y = 0) is one above the highest ground under its footprint, and each lower cell gets
   roots up to it;
3. is air or replaceable from the floor up to the roof (no leaves, logs or stone in the way). There is no water or lava
   in the footprint, or on the ground under it;
4. is in no base's plan; is outside every other base's land plus 8 (`BaseZones.inForeignArea`, the workers' own
   margin); and lies more than the **settlement clearance** (Chebyshev) from every standing settlement's centre: the
   largest of the configured `mineSiteRadius`, `forestRadius`, `fishingRadius` and `homeAreaRadius` plus 8, so **72**
   with the defaults (64 each; each key goes up to 128 or 256, so a constant 72 would not hold). Nests therefore never
   sit in a base's plan, land or work area;
5. lies more than 8 from every workplace record's origin (a mine's mouth, a fishing stand); and is on the map
   (`MapBounds`, margin 8).
6. (added by the review, section 12, finding 1) has a way out: a monster at the spawn cell can walk through the inside
   and a mouth column to the cell beyond it on the nest's floor, with ground at most `MOUTH_DROP` (3) below it.

**Choice:** the valid origin with the least height spread, then the one nearest the centre; quadrants are tried in a
fixed order (north-east, south-east, south-west, north-west). The search reads heightmaps for one quadrant per
director period, 34 origins at a time. Every nest cell lies within one chunk of the hall's forced chunks, so those
chunks are loaded (ticket level 32 or 33) and readable with no player near even before the lair forces its whole
ground (3.2.4, "Chunks"). A quadrant with no valid origin is **barren for a day** (24000 ticks, saved like a base's
`barrenUntil`). A lair with no nest site keeps a cap of 5 and still raids.

**Why diagonal quadrants.** A look along one of the hall's four gap axes stays clear. Take any vantage on an axis, say
(0, d), and any point (gx, gz) with |gx| ≤ 11: every point of the line between them has |x| ≤ 11, and a nest cell has
min(|dx|, |dz|) ≥ 12, so it is never on that line. That covers today's passing look (`BaseWatch.look`: a grid of
reach 5 inside the hall, monsters counted in a ±15 box), the leash (10), and the recon of `recon.md` 3.7 (a design,
not built: a ground vantage on a gap axis 46 to 64 blocks out, a grid of reach 10). The spire stands on the roof's
centre, behind the hall's walls and roof for any ground ray. A look from a diagonal, as a passing scout may take, can
be blocked by a nest, as a player's view would be. The four gap axes also stay open: the monsters' way out, and
raiders' way in. A unit test pins this geometry (section 7.1, item 9).

#### 3.2.4 How a building is recorded, and what that changes

Each building is a `StructureRecord` in `lair.structures` (named `hollow_spire` and `hollow_nest_<quadrant>`), so the
lair has a **plan** like a settlement's. Beside it, `BaseState.lairBuildings` saves a small `LairBuilding` per building:
its kind, quadrant, origin, mouth side, roots, and `complete` (whether every growable cell once stood). The records are
saved as any structure is. The plans are regenerated from the `LairBuilding` only to check them.

Making the lair's plan non-empty has side effects. These are deliberate, and the same as for every faction's plan:

* **Workers** never dig or fell a planned cell (`WorkSafety.mayDig`). The `planIndex().isEmpty()` guard there now lets
  the "under a base" rule cover the hall: no worker digs within the hall's walls box plus 2, from 16 below its floor up.
  `MineSites` already keeps mines 16 from a lair, so nothing changes in practice.
* **Fighters** of a hostile faction break a planned block at player speed once `no_mercy.md` NM-T11 is built (NM12,
  decided 2026-12-10; until then no fighter breaks one), and every faction is hostile to the Hollow; the "base's
  ground" branch is `no_mercy.md` LC29. Unplanned blocks inside the hall stay breakable to anyone.
* **Stuck NPCs** never dig out through a planned cell, nor through the hall's box (±8, from its floor to 8 above):
  `DigOut`'s guard turns on for the lair as for a settlement. The hall's 3-wide gaps keep a way out.
* **Explosions** queue a planned cell inside a base's box for its builders (`FCEvents.onExplosion` ->
  `pendingRepairs`). A lair has no builders and repairs from its own plan (3.2.5), so `onExplosion` skips lairs; else
  the queue would only grow.
* **Explosions and enemy fighters break the Hollow's buildings** (enemy fighters at player speed once NM-T11 is built,
  `no_mercy.md` NM12), as they do a settlement's planned walls. **Players** break them by hand like any block.
* **The lair's land stays the hall's box** (MIN/MAX ±8). It is not widened to cover the nests, so `inForeignArea` (a
  lair's box plus margin plus 8) does not push into a nearby settlement's work square. Rule 4 already keeps nests clear
  of settlements' work areas, and `MineSites` keeps mines 16 beyond the hall's walls (±23), which holds every nest cell
  (within 22), so no mine opens under a nest.
* **Chunks:** today `ChunkLoading.forceBase` forces only the chunks of the hall's box (±8), ticking. The chunks round
  them are loaded but tick no entities (vanilla ticks entities only at ticket level 31: `ChunkLevel`,
  `ChunkMap.FORCED_TICKET_LEVEL`; NeoForge's ticking region ticket of radius 2 gives 31 to the forced chunk only). With
  no player near, a monster that comes out of a nest there would stand frozen, and so would one that follows a fight
  past the forced chunks while still on the ground (no traveller ticket within 28). A lair under the energy rules
  therefore forces its **whole ground**: the square ±28 round its centre, which holds every building it can grow. That
  is 16 to 25 chunks (a settlement's ±25 box forces about as many). The square is computed from the centre alone, so
  `forceBase(false)` at the fall clears exactly the chunks it forced. The lair applies it on its first director tick
  after each server start (forcing is idempotent), so an old save's lair gets it too; with `war.lairEnergy` false it
  releases the outer ring on that tick instead (forced tickets are saved, so turning the key off must undo them).

#### 3.2.5 When someone breaks a block

* The effect follows the standing blocks at once: the spire loses 5 range per column block, and a nest stops working
  below 48 (`LairRules.range`, `LairRules.nestWorks`, read every period).
* **No refund.** The energy became the block, and the block drops by its **vanilla loot table** to whoever broke it:
  bone block, cobbled deepslate, mossy cobblestone, the wall, the soul lantern (each needing a pickaxe, as vanilla
  says, `requiresCorrectToolForDrops`); a cobweb gives string, or itself to shears or silk touch. That is a raider's
  or a player's loot, as a settlement's broken walls are.
* The lair **grows it back** at the block's cost, as "repair" in its choice (section 4). A finished building
  (`complete`) that is missing growable cells is repaired before anything new is grown. Cells held by someone else's
  block are not counted as missing.
* A nest that drops the cap leaves the monsters it already has alive. None spawn until the count is under the new cap.

#### 3.2.6 At the lair's fall

* Its buildings **stay as ruins**, plain blocks, like the hall itself. A fallen base's plan is ignored by every check
  (`b.destroyed` is skipped in `mayDig`, `mayBreak`, `inForeignArea`), as for a fallen settlement, so anyone may mine
  them.
* No growth, no gathering, no spawning. Its energy is gone (section 2.3).
* Its chunks are unforced (the same ground square).
* Its monsters: unchanged from today. Those of a lair that is not the last live on near its ruins. At the Hollow's last
  lair, every lair monster dies wherever it is (built 2026-11-25, `CampaignManager.eliminate`). A monster carrying a kill
  home carries it into its death.

#### 3.2.7 Considered and left out

| Idea | Why not |
|---|---|
| A bone wall round the lair (a 2-high ring at 12 with gaps on the axes) | it would hide the monsters' ground from a recon on the ground at 46 to 64 blocks: a blind report, so no council could ever launch on a walled lair once `recon.md`'s rule is built. Its only effect is in the world (parties walk through its gaps), and its 168 blocks would starve the monsters |
| Cobweb snares at the gaps | they catch the lair's own monsters as much as raiders |
| An outpost (a second, smaller lair) | a new base changes elimination and the war far more than the rest of this design; question 3 |
| Monsters that build | section 3.2, "Who builds them" |
| Energy-earning buildings | compounding (section 2.2) |

### 3.3 More monsters

* **The cap:** `lairBaseCap` (5) **plus 4 for each working nest**, at most `lairMaxCap` (12): 5, 9, then 12 (13 with
  two nests is held at 12). It **replaces** today's +1 a day. `BaseState.lairCap` is kept as the cap last computed (the
  dump reads it). `lastLairGrowth` is still read from old saves and no longer used.
* **Paid spawning:** one monster per 400 ticks at most (today's cadence), while the count is under the cap, when the
  choice (section 4) says "spawn" and the energy covers its cost. The five starting monsters of a new lair are free,
  as today.
* **Which kind** (`LairRules.nextKind`, deterministic): the kind whose share of the lair's monsters, once it is added,
  falls furthest below its target. The targets are **5 zombies : 3 skeletons : 2 spiders : 2 creepers** of a full lair
  of 12 (PROPOSED, `no_mercy.md` NM13). Ties go to the zombie.
* **Spawn rules:** today's (`spawnLairMob`): `EntityType.create`, `finalizeSpawn(MobSpawnType.EVENT)`, a leather helmet
  with drop chance 0 for a zombie or skeleton that spawned without a helmet (so it does not burn by day), persistent, the
  lair's mark, `restrictTo(centre, 10)`, vanilla loot tables at death. Only the place changes: a working nest's spawn
  point if the lair has one (with two, they take turns), otherwise the hall's (3, 0, 3); the first of these with a free
  spawn cell (3.1) is used, and with none free there is no spawn this period. A monster from a nest walks into the
  leash by itself (`MoveTowardsRestrictionGoal`); the forced ground (3.2.4) keeps it ticking on the way. Each spawn
  shows 8 `ParticleTypes.SOUL` at its feet.
* **The count** is today's `lairMobs`: living monsters, including raiders away not yet missed. A far death becomes known
  after 6000 ticks, and only then does the lair pay to replace it. That keeps the knowledge rule.

### 3.4 Detection range

**Decision: it stays a sense, the kept exception, but bounded, and grown through a building in the world.**

* The lair senses every **standing settlement whose centre lies within its range**, measured horizontally from the
  lair's centre. Today's check measures in 3D, with Y included.
* **range = 96 + 5 × (standing column blocks of its spire), at most 256** (`war.lairDetectBase` 96, `war.lairDetectMax`
  256, PROPOSED `DETECT_PER_BLOCK` 5). This replaces the fixed 300.
* What it reads: **only that a settlement stands there**, its position and its fall (a raid ends at its target's fall, as
  today). It never reads a defence, a roster or a hero, and the Hollow estimates nothing.

Why a sense and not a spire that "sees" (a line of sight from its top):

* the lines would be 100 to 256 blocks long and cross chunks nobody has loaded. Loading them costs a lot; skipping them
  would make the rule depend on which chunks happen to be loaded;
* a player on the spire's top sees only within its view distance (10 chunks, 160 blocks, by default) and through fog, so
  a "sees" rule would still not be a player's sight;
* the owner kept the sense, and the request is a sense that grows ("increasing detection range");
* tying the range to a tall, breakable spire gives everyone a counterplay in the world: climb it and break the column,
  and the lair is blind until it regrows.

What the lairs on the live map would sense (column height h, range 96 + 5h):

| lair | nothing (h < 8) | first settlement | then |
|---|---|---|---|
| 5 | 96 | Tide 132 at h = 8 (136) | Stoneguard 143 at h = 10; Ember 244 at h = 30 (246); Grove 320 never |
| 6 | 96 | Ember 172 at h = 16 (176) | Stoneguard 295 and the rest never |

Both lairs raid the same settlement they raid today (the nearest). At 256, lair 6 no longer senses Stoneguard (295),
which today's 300 reached but never raided. Growing to the first settlement costs lair 5 17 blocks (34 energy, day
0.55) and lair 6 29 blocks (58 energy, day 0.69), both well before the first raid (30000 ticks, day 1.25 from the
lair's building).

## 4. The Hollow's choice

### 4.1 When

Every director period (100 ticks, `FactionDirector.lair`) for each standing lair, as today. The decision is pure:
`LairPolicy.decide(LairView v)` returns a `Decision(action, building, kind, reason)`. Growth places at most one block
per period, and a spawn happens at most once per 400 ticks.

### 4.2 What it reads (only the lair's own)

| Input | From |
|---|---|
| energy | `lairEnergy` |
| monsters, by kind | `lairMobs` (living, loaded, with the raiders away not yet missed) |
| cap | `LairRules.cap(baseCap, maxCap, workingNests)` |
| buildings | each `LairBuilding`: planned, standing, growable missing cells, `complete`, works |
| range, and the nearest settlement it senses | `LairRules.range`, `LairRules.nearestSensed` |
| **threatened** | a monster of the lair **on its ground** (within 28 of the centre) and **not on a raid** targets a person who is also on the ground (a faction NPC or hero, or a player in survival or adventure mode), or was hurt by one (`getLastHurtByMob`, which vanilla keeps only 100 ticks, `LivingEntity.baseTick`: read every period, which is 100 ticks long); or a lair monster died on the ground. Each sets `lastThreatAt`, and the lair stays threatened for 600 ticks after it (`THREAT_TICKS`). Raiders fighting at their target are no threat to the lair. This is what its own monsters lived through at home, the same way the settlement alarm needs one of its people to see or hear an intruder |
| a raid out | `lairRaidTarget >= 0` |
| what can happen this period (for "can't act, can't pay", 4.3) | a spawn tick or not (one period in four); peaceful difficulty; whether any spawn point has a free spawn cell (3.1); for each building, whether any missing cell can grow now (not held by a foreign block, an entity or an unloaded chunk). The world-reading side fills these in; the choice itself stays pure |

### 4.3 The rules, in order

| # | When | Action | Reason shown |
|---|---|---|---|
| 1 | threatened and under the cap | **spawn**; if it cannot pay this period, only rule 4 may grow (the spire while nothing is sensed), and nothing else does | "defend" |
| 2 | fewer than **4** monsters (`MIN_HOME`, the raid threshold) | **spawn** | "rebuild the garrison" |
| 3 | a `complete` building misses growable cells | **grow** it (the spire first while nothing is sensed, else the nests first) | "repair" |
| 4 | no settlement sensed and the spire is unfinished | **grow the spire** | "seek" |
| 5 | under the cap | **spawn** | "muster" |
| 6 | fewer than 2 nests begun, or one unfinished, and a quadrant has a site | **grow a nest** | "brood" |
| 7 | the spire unfinished | **grow the spire** | "watch farther" |
| 8 | otherwise | **save** (up to 300) | "save" |

**Can't act, can't pay.** A rule whose action cannot happen this period gives way to the next rule: a spawn with no
free spawn cell (3.1) or in peaceful difficulty, a growth with no cell it can grow (every missing cell is held by a
foreign block, an entity or an unloaded chunk, 3.2). A rule that could act but cannot pay **waits**: the lair saves for
it and nothing below it runs that period. So a player standing in a broken nest cell, or a block on the hall's spawn
point, never stops the rest of the lair, and a lair never spends on a nest the energy a needed monster is waiting for.
A spawn on a period that is not a spawn tick (one in four) also waits. As built since the review (section 12, finding
7), one exception: a repair that cannot pay gives way to a muster (rule 5) that can act and pay this period, so a
player breaking a spire block every period cannot hold the lair from ever buying a monster.

**A threat never blinds a lair.** At the cap, a threat changes nothing and the other rules run. Under the cap, the
spire still grows while nothing is sensed. A scout lingering near a lair only makes it fill its cap, which rule 5 does
anyway once a settlement is sensed.

**The reserve:** once a settlement is sensed, growth (rules 3, 6 and 7) needs energy ≥ the block's cost + **16**
(`RESERVE`, a skeleton's price), so a loss can always be replaced. Rule 4 spends everything, because finding a target
matters most. Spawning spends everything.

What the owner's states turn into:

* no settlement detected: grow detection (4);
* a settlement detected: monsters for a raid (5), then a nest for more of them (6);
* under attack: monsters (1);
* losing buildings: rebuild once quiet (3).

The rule is short enough that each line is one unit test (section 7.1, item 6).

### 4.4 Raids: kept

The rule stays as it is today. A raid goes every `lairRaidIntervalTicks` (30000), with at least 4 monsters, on the
nearest settlement **it senses**. It sends max(2, half) of its monsters, who walk to the heart and break it by the
same progress. It ends at the target's fall, when no raider is left, or after 24000 ticks.

Why keep it:

* it is the pressure the live campaigns were measured with (section 5);
* the energy model already changes what a raid means: every raider lost costs the lair 12 to 16 to replace, so a raid
  is now spent strength. Before, it was a free trickle;
* the choice fills the lair to its cap before the interval runs out (rule 5), so a raid goes with what the lair could
  afford.

Two small changes:

* **The target must be sensed** (section 3.4).
* **The party keeps the lair's mix.** Raiders are taken in turn by kind (each time the kind furthest above its share at
  home), so those left at home keep the same share of each kind (four since 2026-12-10, `no_mercy.md` NM13). Today the
  party is whatever the set's order gives.

A raider that kills someone and later walks home (the raid over, the leash back at the lair) brings its 10 energy with
it.

### 4.5 What players see

* **In the world:** the spire rising on the roof with a soul lantern on top; nests growing in the diagonal quadrants; the sculk
  particles and sound at each grown block; soul particles where a monster comes out; a raid party marching. That is all.
* **Chat:** nothing. The Hollow has no members to tell, and its spending is not news.
* **Scouts:** a look at a lair (`BaseWatch.look`, and the recon's when built) adds the buildings in sight to the
  report's text. There is one ray to the spire's crown and one to each nest's roof centre: "Hollow lair, 4 monsters seen,
  24% of its ground in view, a spire about 20 high, 1 nest". The station's map tooltip shows that text. It is
  player-side presentation only: no council reads it (section 6.1).
* **Operators:** `/fc admin dump` per lair: `energy`, `range`, `cap`, each building's `standing/planned`, `works`,
  `complete`, the last decision and its reason. `sim.py` prints a lair line:
  `lair 5: mobs=8/9 energy=42 range=136 spire=8/32 nests=53/53,14/53 decide=brood`. One log line is written when the
  decision's reason changes, at most one per lair every 1200 ticks ("Hollow lair 5: brood (nest NE 14/53, energy 42)").

## 5. Balance

### 5.1 PROPOSED constants (BALANCE.md, "Hollow lairs")

| Name | Value | Why |
|---|---|---|
| `LairRules.ENERGY_MAX` | **300** | a whole nest and a full raid's replacements; more would let a quiet lair bank days of income |
| `LairRules.PULSE` | **400** ticks | today's spawn tick |
| `LairRules.GAIN_DAY` / `GAIN_NIGHT` | **1** / **3** | 110 a day; with 2 at night (85 a day) lairs fell to 9 monsters by day 7 under raid losses (5.2's model), well below today's 12 |
| `LairRules.KILL_ENERGY` | **10** | almost a zombie per person killed; a bonus, not relied on (no live Hollow raid has killed much) |
| `LairRules.RESERVE` | **16** | a skeleton, so rule 1 can always answer a loss |
| `LairRules.MIN_HOME` | **4** | the raid threshold |
| costs | zombie **12**, skeleton **16**, a block **2** | a monster is worth 6 to 8 building blocks; a nest (106) costs about 8 zombies, so the cap's +4 pays back over a few raids |
| `LairRules.NEST_CAP` | **+4** | 5, 9, 12 with two nests (the old `lairMaxCap`) |
| `LairRules.NEST_MAX` | **2** | leaves two quadrants free |
| `LairRules.NEST_WORKS` | **48** of 53 (90%) | a few foreign blocks or broken corners do not shut a nest; a real attack does |
| `LairRules.QUADRANT_MIN` | **12** | outside the leash (10) and every axis sight line (section 3.2.3); the outer edge is the lair's ground itself, `FactionDirector.LAIR_GROUND` (28, a circle), so a nest is never off the ground |
| `LairRules.SITE_SPREAD` | **2** | the most root blocks under a nest |
| `LairRules.CLEAR_MARGIN` | **8** | the settlement clearance is the largest configured work radius (mines, woodland, fishing, home area) + 8: 72 with the defaults |
| `LairRules.THREAT_TICKS` | **600** | the alarm's `NOTICE_MEMORY` |
| `LairRules.BARREN_TICKS` | **24000** | a quadrant with no site is tried again a day later |
| `war.lairDetectBase` | **96** | below the 100 at which lairs are placed, so every lair begins blind and its spire matters |
| `LairRules.DETECT_PER_BLOCK` | **5** | 32 column blocks reach 256 |
| `war.lairDetectMax` | **256** | less than today's 300; on a radius-256 map it still reaches most of the map |
| `lairBaseCap` / `lairMaxCap` | 5 / 12 (unchanged) | now "the cap with no nest" and "the most with nests" |
| `lairRaidIntervalTicks` | 30000 (unchanged) | |
| growth | one block per **100** ticks | the director's period; slower than a builder at work |

### 5.2 A lair's expected state

The model (a short script in this round's scratchpad: the designer's `designs/lair_model.py`, rerun by the critique as
`designs/lair_model_critic.py`; the scratchpad does not last) runs rules 2 and 4 to 8 of section 4 every 100 ticks.
There is no threat and no broken building in it, so rules 1 and 3 never apply. It uses the constants above, both live
lairs' distances, a campaign starting at dawn, the raid party taken in turn by kind (4.4), and no council raid on the
lair. Days count from the lair's building. Two losses are **assumptions**, not measurements:

* every raider dies at its target and is missed 7500 ticks after the launch (the march, the fight, the 6000);
* one monster is lost at home every 0.8 day per lair. The live record cannot give this rate (section 1), so the model
  also runs with no loss at home.

It counts the monsters at home before any raid at the same tick. In the table, "nest blocks" lists each nest's blocks
grown.

**Lair 5** (Tide Alliance at 132):

| day | monsters (today live) | cap | energy | range (column) | nest blocks |
|---|---|---|---|---|---|
| 1 | **5** (6) | 5 | 16 | 136 (8) | 24 / 53 |
| 3 | **8** (8) | 9 | 6 | 136 (8) | 53, 12 / 53 |
| 5 | **12** (razed at 4.04) | 12 | 6 | 136 (8) | 53, 48 |
| 7 | **12** | 12 | 6 | 161 (13) | 53, 53 |
| 10 | **12** | 12 | 64 | 256 (32) | 53, 53 |

**Lair 6** (Ember Legion at 172):

| day | monsters (today live) | cap | energy | range (column) | nest blocks |
|---|---|---|---|---|---|
| 1 | **5** (6) | 5 | 16 | 176 (16) | 12 / 53 |
| 3 | **9** (8) | 9 | 2 | 176 (16) | 53, 2 / 53 |
| 5 | **11** (10) | 12 | 10 | 176 (16) | 53, 48 |
| 7 | **12** (12) | 12 | 6 | 211 (23) | 53, 53 |
| 10 | **12** (12) | 12 | 92 | 256 (32) | 53, 53 |

**Raids** (monsters sent), model against today live:

| | 1st | 2nd | 3rd | 4th | 5th on |
|---|---|---|---|---|---|
| model (days from building) | 1.25: **2** | 2.50: **3 or 4** | 3.75: **4** | 5.00: **5 or 6** | **6** |
| today (verification run, world clock) | 1.28: 3, 3 | 2.53: 3, 2 | 3.78: 3, 4 | 5.03: 4 | 6.28: 5 |

The live row is on the world's clock, which ran 0.025 day before the lairs were built (section 1); the raid clock is
the same, so the raids come at the same times, and only the party sizes differ.

How much the table moves (the critique's variants, days 3 / 5 / 7, monsters at home, lair 5 and lair 6):

| variant | lair 5 | lair 6 | what changes |
|---|---|---|---|
| the table (one loss at home per 0.8 day) | 8 / 12 / 12 | 9 / 11 / 12 | full range (256) by day 8 |
| one loss per 1.6 day | 8 / 12 / 12 | 8 / 12 / 12 | range 241 on day 7, full by day 8 |
| no loss at home | 8 / 12 / 12 | 8 / 12 / 12 | full range by day 7 (lair 5) or 6 (lair 6) |
| half of each party comes home | 9 / 12 / 12 | 9 / 12 / 12 | full range by day 6, energy at 300 by day 10 |
| campaign starts at noon | 7 / 12 / 10 | 7 / 10 / 10 | the first settlement sensed at day 0.39 and 0.52 |
| campaign starts at dusk | 7 / 12 / 8 | 7 / 10 / 9 | sensed at 0.22 and 0.35 |
| night gain 2 instead of 3 | 7 / 9 / 9 | 5 / 9 / 9 | parties of 2 to 4 to day 7; why `GAIN_NIGHT` is 3 |

With the chosen constants (every row but the last) the parties hold within one monster: 2, then 3 or 4, then 4 or 5,
then 5 or 6. A count on a given day moves by up to 4 with the hour the campaign starts, because a lair refilling after
a raid gathers three times as fast at night: so the live check compares parties, and compares counts with a rerun of
the model on the campaign's own start time and losses (7.4). Raider survival has never been measured, so the live check
measures it.

### 5.3 What changes for the war

* **The early Hollow is today's.** The first raid comes at the first sensing (`no_mercy.md` NM2), parties have 2 to 5
  monsters for the first three raids, and there are 7 to 9 monsters on day 3. Since 2026-12-10 spiders and creepers take
  raids over and through walls (`no_mercy.md` NM13, the lead's reading; to be built in NM-T12); the live check measures
  it.
* **The mid-game Hollow is a little stronger.** It holds 10 to 12 monsters on day 5 (today 10; 12 only on day 7) and
  sends parties of 5 or 6 from its fourth raid. At the live launch on lair 5 (day 3.94: 3 soldiers, party power 5.6,
  against "about 7"; the lair counted 8, 3 of them away on its own raid of 3.78) the model's lair would count 9, 4 of
  them away on its raid of 3.75, so about as many at home as today. Lairs live longer only where a council looks when
  the lair is full. This is the request's point ("more monsters"), and the live check watches it.
* **Attrition now counts.** A council party that kills 8 monsters at a lair and is beaten back leaves the lair about 110
  energy (a day) short. Today it refilled for free, one every 400 ticks (8 in under three minutes). The people the
  party lost there feed the lair (+10 each).
* **The public prior** (`Intel.lairPrior`, "5 + 1 a day up to 12", read by the councils for a lair nobody has looked at)
  stays as it is. Under the model it errs by at most 2 in either direction until day 5: low on days 3 to 5, high on day
  1. Either landing order works. If `recon.md` R5 lands first, the prior is gone and nothing here touches it. If this
  lands first, the prior stays as the rule of thumb every faction knows, and it is no less true than today's for a lair
  that has been raided.

## 6. Interactions

### 6.1 Scouts and the recon of lairs (`recon.md` 3.7)

* The recon's vantage (`recon.md` 3.7, not built: the ground on a gap axis, 46 to 64 blocks out) and its grid (reach
  10) are untouched. No building crosses an axis sight line (section 3.2.3), and the spire stands on the roof's centre.
* Monsters from a nest walk into the leash within seconds and are counted there. One still inside a nest during a watch
  is missed, as a player would miss it.
* Buildings seen go into the report's **text** only (4.5). The council's estimate of a lair stays "monsters seen, power
  1 each". A nest says how many monsters a lair *can* have, not how many it has, and counting those is the owner's
  focused-report rule.

### 6.2 The war councils' lair targets

The rule is unchanged: a lair is a target. A council raids the lair with the fewest monsters seen, under the two-thirds
rule, and breaks its heart. Its raiders never break the lair's buildings (`Reach.mayBreak`, 3.2.4), and neither do a
settlement raid's raiders. A raid that breaks the heart leaves the spire and nests as ruins. People killed at the lair
feed it (+10 each). Heroes on a lair raid behave as on any raid, and their explosive moves can break the lair's blocks
(3.2.4).

### 6.3 Elimination (built 2026-11-25)

Unchanged and complete. When the Hollow's last lair falls, every lair monster dies wherever it is; one away in an
unloaded place dies when it loads (`CampaignManager.lairMonsterJoined`). Energy, growth and buildings add nothing to the
fall: buildings stay as ruins (3.2.6) and the energy is gone. A lair that is not the last falls alone: its monsters live
on near its ruins as today, and its energy is not handed to another lair.

### 6.4 The Hollow's roll call

Unchanged: a monster's far death becomes known after 6000 ticks. The energy model only makes this matter more, because
the lair pays for a replacement only once it knows of the loss. A kill carried home is given only by a monster that
reaches home (2.2).

### 6.5 Knowledge and the exception

`knowledge.md` 9's bullet becomes: "**The Hollow senses settlements within its detection range**: 96 blocks, plus 5 for
each standing block of its watch spire's column, at most 256. It reads only where a settlement stands and whether it has
fallen; its monsters never leave the lair to look." Everything else the Hollow uses is its own: energy, its own monsters'
fights and deaths (the threat), its own buildings, kills carried home, and deaths on its own 28-block ground, which it
knows of at once as it already knows of its own monsters' deaths there (the roll call's rule, `knowledge.md` 7).

### 6.6 Equal treatment

* All blocks are vanilla, broken at their own hardness by anyone, with vanilla loot tables.
* The Hollow's plan is protected from workers and fighters exactly as every faction's plan is (3.2.4), and players may
  break it as they may break a settlement's walls.
* The kill energy counts every person who dies on the ground, NPC or player alike, whoever killed it.
* The threat input counts a player and an NPC alike.
* Growth is the faction's way of building (3.2), and nobody else is denied it, because no one else can be of the Hollow
  (`/fc join` takes human factions only). It is still a second Hollow-only rule beside the sense, so question 2 puts it
  to the owner.
* The leftover asymmetry ends with `no_mercy.md` NM-T3 (LC2, decided 2026-12-10): undead then deal full damage to NPCs
  and players alike. Until then zombies and skeletons deal half damage to NPCs, not to players (spec 14).

### 6.7 Saves

* New keys on a lair's `BaseState`: `lairEnergy` (int), `lairBuildings` (list: kind, quadrant, origin, mouth, roots,
  `complete`), `barrenQuadrants` (tick per quadrant), `lastThreatAt` (long). The plans live in `structures`, as any
  base's do.
* `CampaignData.FORMAT` stays 4. Every key is optional: missing means 0, none or empty. `recon.md` R2's FORMAT 5 is
  independent of this.
* **An old save's lair** loads with energy 0, no buildings and a range of 96: the new rules from its first tick. A raid
  already under way keeps its target. Its monsters stay, even above the new cap of 5 (no killing), and it buys none
  until it is under the cap. It begins its spire at once. Keeping 300 for old saves would leave two rules alive for a
  world nobody keeps (campaign worlds are test worlds), so it is not done.
* `lairCap` is still saved, as the last computed cap; `lastLairGrowth` is read and no longer used.

### 6.8 Config keys (section `war`, beside the lair keys there today)

| Key | Default | Meaning |
|---|---|---|
| `lairEnergy` | **true** | false: today's rules exactly (free respawn, +1 a day, the 300-block sense, no buildings, only the hall's box forced), for comparison runs |
| `lairDetectBase` | **96** (32 to 512) | the range with no spire |
| `lairDetectMax` | **256** (32 to 1024) | the most a spire gives (raise it with the map on far-apart starts) |

The existing `lairBaseCap`, `lairMaxCap` and `lairRaidIntervalTicks` keep their names. Only the first two's comments
change. The keys stay in `war`, because moving them to a new section would reset a server's existing values. The other
numbers are PROPOSED constants in `LairRules`.

### 6.9 Performance

Per lair, every 100 ticks:

* the pure choice;
* reading the standing count of its plans, at most 54 + 9 roots and 2 × (53 + 50 roots) cells, about 270 block reads;
* at most one block placed;
* the threat check, which reads its own monsters' targets and hurt times (they are already in the loop).

The nest site search reads the heightmap columns of the 106 cells of one quadrant per period, and only until a nest
has a site. Forced chunks are 16 to 25 per lair (today 4 for the hall's box): with two lairs, up to 42 more
entity-ticking chunks on the server, with nothing on most of them but grass and trees; the live check measures the tick
time (7.4, item 10). A spawn is one per 400 ticks, as today. No long rays: the sense is a distance check.

### 6.10 The standing rules

* Vanilla things stay available: the Hollow locks nothing, and only uses vanilla blocks and mobs.
* There are no pacts.
* The hard defence ended on 2026-12-10: a lair may buy any kind its energy pays for (the lead's reading of the
  owner's answer 1, `no_mercy.md` D3). NM13 prices spiders and creepers beside zombies and skeletons (3.1); another
  vanilla kind joins once it has a price and a share of the mix (3.3), a balance matter and never a gate. How a
  creeper's blast meets the lair's own side is `no_mercy.md` LC35.
* Single-player only: the sound and particles are server-sent vanilla effects.

## 7. Tests

### 7.1 Unit tests (pure: `logic/campaign/LairRulesTest`, `LairPolicyTest`)

1. Gain: 1 by day, 3 at night (dayTime 12999 / 13000 / 22999 / 23000), the clamp at 300, kill energy added and clamped.
2. Range: 0 column blocks give 96, 8 give 136, 16 give 176, 32 give 256; the clamp at `lairDetectMax`; a smaller
   `lairDetectBase`.
3. Cap: no nest 5, one 9, two 12 (13 held at 12); a nest with 47 blocks standing does not work, one with 48 does.
4. Kind choice: from 3 zombies and 2 skeletons the sequence to 12 is the 7 : 5 mix; ties go to the zombie.
5. Costs: the table of 3.1. A spawn the lair cannot afford is no spawn.
6. The policy: one test per rule of 4.3, each with the inputs that make it the first to apply. Plus the reserve: growth
   with energy 17 is refused once something is sensed and allowed while nothing is; with energy 18 it is allowed. Rule 4
   spends to 0. Repair comes before a new nest. A threat under the cap stops all growth but the seeking spire; at the
   cap it changes nothing. A monster on a raid fighting at its target is no threat. **Can't act, can't pay:** a spawn
   with no free spawn cell, or in peaceful, gives way to the next rule; a building with no growable cell gives way; a
   spawn that cannot pay waits and nothing below it runs.
7. The nearest settlement sensed: by horizontal distance, fallen settlements skipped, none beyond range, the nearest of
   several.
8. The raid party: max(2, half); taken in turn by kind so the home mix holds.
9. Quadrant geometry: every cell of a nest valid at any origin in the four quadrants has min(|dx|, |dz|) ≥ 12 and
   dx² + dz² ≤ 28²; there are 34 such origins per quadrant. **For every vantage (0, ±d) or (±d, 0) with d from 24 to 64
   and every point with |x| (or |z|, for a vantage on the x axis) ≤ 11 within 15 of the centre, no nest cell lies on the
   segment between them.** The mouth faces the hall.
10. Plans: the spire has 54 blocks plus roots; the column's 32 cells and their order (each rib after its height, the
    crown last); a nest has 53 blocks plus roots, a 3 x 2 mouth, and the spawn cell inside.
11. Site score: spread ≤ 2 is accepted and 3 refused; the least spread wins, then the nearest; with the default radii a
    cell 72 from a settlement's centre is refused and 73 is accepted; with `mineSiteRadius` 100, 108 is refused and 109
    accepted.
12. Old save defaults: a `LairView` built from missing keys has energy 0, no buildings and range 96.

### 7.2 GameTests (each with its own `batch`; `GameTestBases.registerLair`)

Helpers. `GameTestBases.registerLair(h, faction HOLLOW, relCentre, ...)` builds a real `LairLayout` hall at a known
relative position (with a fixed random, so its roof has no holes unless the test asks for one) and registers the lair
with an id from the test range. It cleans up its monsters, buildings (the spire stands above the template, so the
framework does not clear it), forced chunks and records afterwards. A transient `BaseState.testGround` (the quadrants'
inner edge and the ground's radius), never saved, brings the quadrants within the template: for example 9 and 19 in
the 32 x 32 `mobility_field`, the way `testHalf` shrinks a settlement.

How the tests drive the lair:

* **They call the lair's step themselves.** The director runs only in a started campaign (section 1), and the real
  cadence (a block per 100 ticks, a spawn per 400, a pulse per 400) would make a nest take 4800 ticks. The lair's step
  (`LairRuntime.step(level, data, lair, t)`, the body of today's `FactionDirector.lair` made callable) and its parts
  (`LairEnergy.pulse(lair, dayTime)`, `LairGrowth.step`) are called directly, several periods per game tick where a test
  needs many, with the period's `t` and `dayTime` passed in. So no test changes the world's time, and none runs past a
  few hundred ticks. One test (7) checks the real cadence over 800 ticks.
* **`skyAccess = true`** for every test that grows the spire (the crown is 38 above the floor; the barrier ceiling
  would stop it) and for every test that searches for a nest site (heightmaps read the barrier ceiling otherwise).
* **Nothing marches.** A raid launched in a test is checked at launch (target, party) and ended in the same tick, so no
  monster walks 150 blocks across other tests' platforms. "Far" cases (60 blocks out) move the lair record's centre
  away instead of the monster, as `KnowledgeGameTests.aLairMissesAMonsterThatFellFarOffOnlyLater` does.
* Fake settlements for range tests are records only, with a centre and a heart point and no blocks, at 120 to 300
  blocks. Each test runs in its own batch.

1. `lairGathersByDayAndNight`: 10 pulses with dayTime 1000 give +10; 10 with dayTime 14000 give +30; the clamp at 300.
2. `aSpireGrowsBlockByBlockOnTheRoof` (skyAccess): energy 60 and no settlement. After 5 steps exactly 5 plan cells
   stand, plinth first. After 24 steps the plinth (9), the column to 8, its four ribs and 3 more column blocks stand:
   the column holds 11 and the range reads 151 (96 + 5 × column blocks). Energy has gone down by 2 per block, net of
   the pulses. A variant with one roof hole under the plinth grows that root first;
   another with a dirt block in column cell 3 grows the column on above it.
3. `breakingTheSpireLowersTheRangeAndItRegrows`: a mock player breaks 3 column blocks; the range drops by 15; the
   blocks drop as items; the lair grows them back (repair) before anything new.
4. `detectionGatesTheRaidTarget`: a fake settlement at 150; 5 monsters; the interval passed. With range 96 there is no
   target. Grow the column to 11 (151) and the raid goes to it (checked at launch, then ended). A fake settlement at
   140 that is fallen is never the target.
5. `aNestGrowsInAQuadrantAndRaisesTheCap` (`testGround`, skyAccess): a valid site is chosen in a diagonal quadrant,
   every cell on the ground; the nest grows a block per step; the cap reads 5 until 48 blocks stand, then 9. The next
   spawn comes out of the nest's inside.
6. `breakingANestRemovesItsEffect`: from 53 standing, a mock player breaks 6 (47 left): the cap is 5 again, the
   monsters above it live on, and no new spawn comes until the count is under 5. Regrown to 48, the cap is 9.
7. `monstersAreBoughtWithinTheCap`: cap 5 with 3 monsters and energy 100. Over 800 ticks of the real cadence, one
   spawn per 400 ticks, each paying its kind's cost, stopping at 5. With energy 5, none spawn. The kinds follow the mix.
   With a block on every spawn point, nothing spawns and nothing is paid (and, from T4 on, the lair goes on growing).
8. `nestsNeverInAnotherBasesLandOrWorkArea` (skyAccess): a settlement's record placed so that its clearance covers two
   quadrants: only the other two are used. A quadrant filled with stone is barren, and is not tried again until a day
   later.
9. `growthSkipsAForeignBlockAndNeverWallsSomeoneIn`: dirt placed in a plan cell is left there and growth goes on with
   the next cell; a mock player standing in a cell holds that cell until it moves; while a mock player stands in the
   only missing cell of a finished nest, the lair still spawns (repair gives way).
10. `workersAndFightersLeaveTheLairsPlanAlone`: on a grown nest block, `WorkSafety.mayDig` and `Reach.mayBreak` are both
    false; after the lair's fall both are true and the blocks are still there (ruins).
11. `aDeathOnTheGroundFeedsTheLairAndAKillIsCarriedHome`: an NPC killed 10 blocks from the centre gives +10, once. A
    lair monster that kills an NPC with the lair's centre 60 blocks away carries 10, which is given when the centre is
    moved back within 28 of it. If it dies away, nothing is given. A generic kill on the ground gives nothing.
12. `aThreatenedLairBuysDefendersAndGrowsNothing`: an enemy soldier on the ground hurts a monster. Until the cap is
    reached, or 600 quiet ticks pass, no nest grows, and spawns happen to the cap. The same fight with the lair's centre
    60 blocks away (a raider at its target) is no threat.
13. `lairEnergySavesAndOldSavesLoad`: a save and reload keeps energy, buildings, `complete`, barren quadrants and the
    plans. A lair NBT without the new keys loads with energy 0, no buildings and range 96, and keeps its monsters.
14. `lairEnergyOffIsTodaysLair`: with `war.lairEnergy` false there is free respawn, the cap +1 a day, the 300 sense, no
    growth, and only the hall's box is forced. It is written in T2 and extended by T4, T5 and T6 for what each of them
    changes.
15. `theLairsGroundIsForceLoaded`: under the energy rules the lair forces the chunks of its ±28 ground on its first
    step, so a monster spawned at a nest ticks and walks to the leash with no player near. At the fall the same chunks
    are unforced (the lair's forced-chunk record, a test accessor as `travellerRadius` is for travellers, goes back to
    empty); with `war.lairEnergy` turned false the outer ring is released.

### 7.3 Sabotages (each must fail a test; each is run in the task that builds what it breaks)

| Sabotage | Fails | Task |
|---|---|---|
| the reserve ignored | unit 6 | T1 |
| a quadrant cell at min(\|dx\|, \|dz\|) = 11, or one off the ground's circle | unit 9 | T1 |
| night gain the same as day | GameTest 1 | T2 |
| spawns without paying | GameTest 7 | T2 |
| a spawn onto a blocked spawn cell | GameTest 7 | T2 |
| the kill energy given without the carrier reaching home | GameTest 11 | T2 |
| growth replacing a foreign block | GameTest 9 | T3 |
| buildings left out of the plan, so a worker may dig them | GameTest 10 | T3 |
| a nest working below 48 | GameTest 6 | T4 |
| the ground not forced, so a nest's monster stands frozen | GameTest 15 | T4 |
| the range counting all spire blocks instead of the column | GameTests 2, 3 | T5 |
| the sense left at 300 | GameTest 4 | T5 |
| a repair that waits on an occupied cell and blocks the spawns | GameTest 9 (its last case) | T4 |

T6 reruns every row against the full choice.

### 7.4 Live acceptance (a campaign: seed 20261107, `fc start 256`, `days.sh` 8 days, `rolltrack.py` and `sim.py`)

For each lair, `sim.py`'s lair line once every quarter day. Check that:

1. its spire begins within the first game hour and senses its first settlement by day 0.8 after the lair is built
   (model: 0.55 and 0.69 from dawn; earlier from a later hour, 5.2);
2. its first raid comes 30000 ticks after the lair is built, once a settlement is sensed (the raid clock is unchanged:
   day 1.28 on this seed's world clock in the last campaign), on the same settlement as today (lair 5 on the Tide
   Alliance, lair 6 on the Ember Legion);
3. raid parties are within ±1 of the raid row of 5.2; monsters on days 1, 3, 5 and 7 are within ±2 of a **rerun of the
   model** with this campaign's start hour (its `dayTime` at the lairs' building) and the raider survival and home
   losses measured in item 4 (the table of 5.2 moves by up to 4 with the hour alone);
4. **raider survival**: the share of each party that comes home (the model assumes 0), and the home losses per day
   (the model assumes one per 0.8 day per lair), from a log of each lair monster's death with its place (on the ground
   or away) and its killer;
5. each lair's first nest is sited by day 1.5 (model: during day 1, with no player near); nests stand in diagonal
   quadrants, every cell within 28 of the lair's centre, none in a base's plan or land, none within the settlement
   clearance (72 with the defaults); every monster spawned at a nest reaches the leash within 600 ticks (none frozen);
   spires on the roofs, crowns lit at night;
6. no worker digs or fells a lair block; no NPC breaks one except by an explosion or, once `no_mercy.md` NM-T11 is
   built, an enemy fighter's hand at player speed (NM12) (log any lair block broken, with what broke it);
7. **settlements razed by the Hollow**: reported, not a pass mark, since lairs buy spiders and creepers too
   (`no_mercy.md` NM13, the lead's reading; NM-T9);
8. council raids on lairs still happen (by day 7), and their outcome and losses are recorded against the lair's count at
   the launch;
9. passing looks at lairs list the buildings; any recon (when built) counts within its rule;
10. tick time per day within 0.5 ms of the last campaign (6.6 to 8.8 ms); forced chunk count per lair ≤ 25;
11. with the viewer: a player breaks 6 blocks of a nest, the cap drops, and the regrowth is seen and heard. Screenshots
    of a grown spire, a nest and a lair at night go to the owner.

## 8. Docs the implementation rewrites (none edited in this design round)

Each task that changes behaviour updates the README and BALANCE lines and the regenerated toml for what it changes
(CLAUDE.md); T8 rewrites the rest:

* `README.md` (The Hollow);
* `BALANCE.md` (the "Hollow lairs" bullet: energy, costs, cap, buildings, range; the war council's lair prior note);
* `knowledge.md` 9 (the sense's new wording, 6.5) and its section 8 test list;
* `recon.md` 8 ("The Hollow"): its revision of 2026-11-25 already points here; check the wording once both land;
* `HANDOFF.md`: the architecture row for `campaign/` and `logic/campaign` (`LairRules`, `LairPolicy`, `LairRuntime`,
  `LairEnergy`, `LairGrowth`, `LairSites`, `structure/LairBuildings`); how to watch lairs in section 4; section 6's
  open items, and the sense's line in it;
* `ROADMAP.md`: a row for this request with its status;
* `docs/factionclash-common.toml`, regenerated (the three new keys and the two changed comments).

The download jar and README's line 13 are **not** rebuilt in this phase (the owner deferred them until heroes are
playable).

## 9. Implementation tasks

Each task builds, passes both suites and carries its own tests and sabotages (7.3). Order rule: **no build shrinks the
sense before spires can grow, or the cap before nests can grow.** T2 keeps the 300 sense and the daily cap; T4 swaps the
cap for nests in the same task that grows them; T5 swaps the sense for the spire's range in the same task that grows
the spire. `war.lairEnergy` false gives today's lair in every build.

| Task | Size | Content | Tests in the task |
|---|---|---|---|
| **T1** | S | Pure rules, additive: `logic/campaign/LairRules` (gain, clamp, costs, cap, nest works, range, kind choice, party, nearest sensed, quadrant geometry on the ground's circle, site score with the clearance from the radii), `LairPolicy.decide` with `LairView` and `Decision` (the rules of 4.3 with "can't act, can't pay"); no game change | unit 7.1 items 1 to 12; sabotages: the reserve, the quadrant |
| **T2** | M | Energy in the game: the lair's step made callable (`LairRuntime.step`, today's `FactionDirector.lair`); `BaseState.lairEnergy`, `lastThreatAt` and their save (old save gives 0); the pulse (`LairEnergy.pulse(lair, dayTime)`); kill energy (`FCEvents.onDeath`: a death on the ground, a carried kill, no generic kill); the three config keys (`lairEnergy` read; the two range keys registered); **paid spawning** with the free spawn cell and peaceful checks, today's daily cap and today's 300 sense; dump `energy`; `sim.py`; the test helper `GameTestBases.registerLair` | GameTests 1, 7 (cap by days here), 11, 13 (energy part), 14; sabotages: night gain, unpaid spawns, blocked spawn cell, carried kill |
| **T3** | M | The growth engine, additive (after T2, whose helper it uses): `structure/LairBuildings` (spire and nest plans with roots), `LairBuilding` and its save, `LairGrowth.step` (plan order, the support rule, skip rules, `obstructed`, sound and particles, `complete`, regrowth in place), the plans in `structures` with their side effects (3.2.4: `WorkSafety`, `Reach`, `DigOut`, `onExplosion` skipping lairs), ruins at the fall, the transient `testGround`; buildings are placed only by tests in this task, so campaigns do not change | GameTests 9 (its first two cases), 10, 13 (buildings); a growth test on a test-placed nest; sabotages: foreign block, plan left out |
| **T4** | M | Nests in the campaign: the lair forces its ±28 ground (`ChunkLoading.forceBase`; the outer ring released when the key is off), `LairSites` (the quadrant search, a quadrant per period, barren quadrants), the nest effect (the cap becomes base + 4 per working nest, the daily growth removed), spawns from a nest; an interim choice: repair first, then spawn to the cap, else grow a nest, with "can't act, can't pay" | GameTests 5, 6, 7 (cap by nests), 8, 9 (its last case), 15; 14 extended (no nests, no ground forcing when off); sabotages: a nest below 48, the ground not forced, repair blocking spawns |
| **T5** | M | The spire and the sense: the spire's growth on the roof, `LairRules.range` used by `lairRaid` (300 replaced; horizontal distance), the interim choice extended (spire first while nothing is sensed) | GameTests 2, 3, 4 (skyAccess); 14 extended (the 300 sense when off); sabotages: range from all blocks, the sense left at 300 |
| **T6** | M | The full choice: `LairPolicy` wired in, with the threat input (`lastThreatAt`, 600 ticks), `MIN_HOME`, the reserve, the decision and its reason kept for the dump and the log line; the raid party by kind | GameTest 12; 14 extended; every sabotage of 7.3 rerun against the full choice |
| **T7** | S | Presentation and tools: buildings in a lair look's text (`BaseWatch`, the map tooltip), the dump's lair fields, `sim.py`'s lair line, `rolltrack.py` and `warcheck.py` lair columns (energy, range, buildings, decision, raid parties, survivors, each lair monster's death with place and killer) | a look GameTest with a nest and a spire in sight; the tools on a short run's logs |
| **T8** | S | Docs of section 8 not already updated by T2 to T7 (no jar, no README line 13) | none |
| **T9** | L | Campaign verification (7.4), a fresh world on the same seed and setup as the last campaigns; the model rerun on the campaign's start hour and measured losses (5.2) against what happened | the live checks of 7.4 |

Order: strictly T1 to T9. T3 needs T2's test helper; T5 extends T4's interim choice; T6 replaces it.

### 9.1 As built

**T1 (2026-12-03): the pure rules.** Commit aff168d ("Lair energy, task T1: the pure rules"). New, with no Minecraft
classes: `logic/campaign/LairRules` (gain and the clamp, the kill credit, costs, the reserve, the cap and a nest's
working threshold, the range, the nearest settlement sensed, the next kind, the raid party, the threat, the quadrants on
the ground's circle, the mouth, the site rules and the settlement clearance), `LairPlans` (the spire's and a nest's
cells in growth order), `LairView` (what the choice reads, with a builder) and `LairPolicy` (`decide`: the rules of 4.3
with "can't act, can't pay"). Tests: `LairRulesTest` (28), `LairPlansTest` (4) and `LairPolicyTest` (16), 48 in all, for
7.1's items 1 to 12. Nothing calls these classes yet, so no behaviour changed, and no config key was added: the range
keys come with T2, their defaults being `LairRules.DEFAULT_DETECT_BASE` (96) and `DEFAULT_DETECT_MAX` (256). The tests
check the design's numbers as literals, so a changed rule or constant fails a test. Suites: 1247 unit tests (1199
before), 504 GameTests passing (one failure in the full run, `soldiersleavethepenthroughthegateafteralongfight`, passed
on two filtered reruns: a flake, with no game code changed).

Sabotages of 7.3 (T1's rows), each run, seen to fail and restored: the reserve ignored in `LairRules.growthNeed`
(`LairPolicyTest.growthKeepsSixteenInReserveOnceASettlementIsSensed` and `LairRulesTest.theCostsOfTheTable` fail) and,
separately, only for a new nest in rule 6 (the reserve test fails); `QUADRANT_MIN` 11 (the 34-origins test and the
sight-line test fail); the ground taken as a square instead of the circle (the 34-origins test and the smaller-ground
test fail).

What differs from the text above, or settles a point it leaves open:

- **The plans are in T1.** 7.1's item 10 is one of T1's tests, so the plans' geometry is pure (`LairPlans`, its blocks
  as an enum of vanilla block names); T3's `structure/LairBuildings` maps them to block states. The order: the spire's
  roots (roof holes under the plinth), the plinth (its middle first), the column with each rib's four cells (east,
  south, west, north) right after the column reaches its height, the crown last; that gives the critique's numbers
  (after 24 cells a column of 11, range 151; the column at 8 after 17 cells and at 16 after 29). A nest: its roots
  bottom-up, the walls' lower course then the upper, each walked round the ring from the footprint's corner, the roof's
  ring (bone) before its inside, the cobwebs last; so a roof cell over the mouth always grows beside one standing. A
  plan is given from its building's origin: the heart for the spire, the footprint's corner with the least x and z at
  the nest's floor for a nest.
- **A third test class**, `LairPlansTest`, beside the two 7.1 names.
- **`LairView`** carries what 4.2 lists except "a raid out": no rule of 4.3 reads it, and the raid's place in the threat
  is per monster (`LairRules.threatens`: a monster on a raid, or off the ground, is no threat). Each building is a
  `LairView.Building(name, planned, standing, missing, complete, canGrow)`; the spire is never null (one not begun has
  nothing standing); "a quadrant has a site" is `nestSite`, the next nest as a building not begun. A view built with
  nothing set is an old save's lair (item 12): energy 0, no buildings, range 96, cap 5. T2 builds it from `BaseState`
  with missing keys read as 0.
- **`Decision`** has a `rule` (1 to 8) beside the design's four fields, and an action `WAIT` (a rule that could act but
  cannot pay, its building or kind the one waited for) beside `SPAWN`, `GROW` and `SAVE`.
- **Rule 1** gives way like any rule when its spawn cannot act (peaceful, no free spawn cell): the threat holds growth
  back only while a defender can be bought. While it waits, only rule 4 may grow.
- **The spawn tick is built as 4.3 says** ("a spawn on a period that is not a spawn tick (one in four) also waits"):
  `LairView.spawnTick` is true one period in four, and on the others a spawn rule that could act waits, so nothing
  below it runs. What that means, which 4.3 does not spell out: while the lair is under its cap and a spawn can act,
  rules 6 and 7 never run on any period, so nests and the spire beyond rule 4 grow only once the lair is at its cap
  (or cannot spawn); rules 3 and 4 run above it. T6's live run should check that lairs still reach their cap of 5 and
  begin their nests.
- **Rule 2** needs the lair under its cap too (every spawn does, 3.3): with `lairBaseCap` below 4 it stops at the cap.
- **Rule 6** grows the begun, unfinished nest first; when that one cannot grow this period it begins the next at the
  quadrant's site, if fewer than two are begun (3.2: "the lair grows its other nest meanwhile").
- **The kind** is chosen as 3.3 says, by each kind's share "once it is added"; from none the order is zombie,
  skeleton, zombie, skeleton, zombie (3 : 2 at five, today's 60/40), and from 3 : 2 it fills to 7 : 5.
- **The raid party's "share at home"** is the lair's mix at the launch: each pick is the kind whose count at home is
  furthest above that share (ties to the zombie), so the zombies left at home stay within one of the launch mix's share.
- **The sense includes its edge**: a settlement exactly at the range is sensed (as `atLair` includes its 28). Today's
  check is 3D with a strict `< 300`; the new one is horizontal.
- **The threat** lasts 600 ticks inclusive (`now - lastThreatAt <= 600`, as the alarm's `NOTICE_MEMORY`); 0 means none
  (an old save), and `LairRules.threatStamp` never records 0.
- **The kill credit** is one rule, `LairRules.credit(person, genericKill, onGround, byOwnMonster)`: at once on the
  ground whoever killed, carried by the lair's own killer away, nothing for a generic kill or a death that is not a
  person's.
- **Site rules**: "ground within 6 blocks of the lair's floor" is every footprint column's top solid block within 6, up
  or down, of the hall's ground (the top of its floor, the centre's y less 1): `SITE_DEPTH`. The choice compares the
  least spread, then the footprint middle's distance from the centre, then x and z (so it never depends on the search
  order). The workplace margin (3.2.3 rule 5) uses the same Chebyshev `clearOf` as the settlement clearance; the design
  names no distance. The mouth: of the footprint's two sides facing the hall, the one whose middle cell is nearer the
  centre (a tie: the side facing along x).
- **Constants 5.1 does not list**: `SITE_DEPTH` 6, `WORKPLACE_MARGIN` 8 and `MAP_MARGIN` 8 (3.2.3), `NEST_SIZE` 5, the
  mix `ZOMBIE_SHARE` 7 and `SKELETON_SHARE` 5 (3.3), and copies the pure rules need: `GROUND` 28 (of
  `FactionDirector.LAIR_GROUND`; T2 should make that constant read this one), `NIGHT_START`/`NIGHT_END` 13000/23000
  (of `Job`'s), `PERIOD` 100 (the director's).
- **The cap and the range** take the config's ends as given: `cap` is min(`lairMaxCap`, base + 4 per working nest, at
  most two), so a max set below the base wins, as today's daily growth ends at the max; `range` is min(`lairDetectMax`,
  base + 5 per column block), so the max caps the base too.

Where the code has moved since the design (the code is the truth; checked 2026-12-03):

- `CampaignData.FORMAT` is **5** (`recon.md` R2), not 4 as 6.7 says. The energy keys stay optional, so it stays 5.
- `Intel.lairPrior` is **gone**: `recon.md` R5 removed the lair's prior with the rest of the estimate's priors
  (BALANCE). 5.3's "if `recon.md` R5 lands first, the prior is gone" is what happened.
- **The recon of lairs (`recon.md` 3.7) is built**, though 3.2.3 and 6.1 call it "not built": a vantage on a gap axis
  (`ReconRules.LAIR_STANDOFF` 46 to `LAIR_SIGHT` 64, no lateral offset), the grid over the monsters' ground out to
  `BaseWatch.LAIR_REACH` (the leash, 10). 7.1 item 9's sight lines (vantages 24 to 64 out on the four axes, every point
  within 11 of the axis and 15 along it) cover that band and that grid, so the nests stay out of its view as designed.
- Today's sense is 3D `distSqr` with a strict `< 300 * 300` (`FactionDirector.lairRaid`), as section 1 says.
- `BaseBuilder.spawnLairMob` adds the monster to `lairMobs` whatever `addFreshEntity` returns. 3.1 says a spawn is paid
  once `addFreshEntity` succeeds; T2's paid spawn should pay and record only then.

**T2 (2026-12-03): the energy in the game.** Commit 5e22e8b ("Lair energy, task T2: the energy in the game"). What it
added:

- **`campaign/LairRuntime`** (new): the lair's step, `step(level, data, lair, t)` (and a form with the `dayTime` passed
  in, for tests), is the body of `FactionDirector.lair` and `lairRaid` moved out, in the same order, with the energy
  added: the roll call (unchanged, with its `MISSING_SINCE`), the pulse on a spawn tick, the carried kills given home,
  the daily cap (+1 a day up to `lairMaxCap`, kept until T4), a spawn on a spawn tick while under the cap (bought under
  the energy rules, free with them off), the travellers' chunk tickets, and the raid (the 3D `< 300` sense and the party
  of before, kept until T5). The director calls it on the same phase as before (`(t + 17 id) % 100 == 0`, which
  `LairRuntime.due` repeats for tests); the spawn tick is still `(t / 100) % 4 == 0` (`LairRules.onPulse`), so a lair's pulse and its spawn fall on one of
  its steps in four. `FactionDirector.LAIR_GROUND` now reads `LairRules.GROUND`.
- **`campaign/LairEnergy`** (new): `add` (held to 0..300), `pulse(data, lair, dayTime)` and `pulse(lair, dayTime)`,
  `carryHome`, `onDeath` (called at the end of `FCEvents.onDeath`, when the event is not cancelled), `person` and the
  monster's `factionclash_carried` tag.
- **`BaseState.lairEnergy` and `lastThreatAt`**, saved under those keys; a save without them loads both as 0, so an old
  lair starts with no energy and never threatened (`CampaignData.FORMAT` stays 5). Nothing sets or reads `lastThreatAt`
  until T6.
- **Config**: `war.lairEnergy` (true; read), `war.lairDetectBase` (96, 32 to 512) and `war.lairDetectMax` (256, 32 to
  1024), registered and not read until T5; `docs/factionclash-common.toml` regenerated (only the three keys changed).
- **Paid spawning** (`LairRuntime.buy`): nothing in peaceful; nothing without a free spawn cell (the hall's `SPAWN`
  point, loaded, it and the cell above with no collision shape and no fluid, and no living thing in them); the kind by
  `LairRules.nextKind` from the lair's living monsters; nothing the lair cannot pay for (it waits, and pays nothing);
  paid once `addFreshEntity` has taken the monster, with 8 soul particles at its feet. A new lair's starting five are
  still free and, under the energy rules, follow the mix (zombie, skeleton, zombie, skeleton, zombie).
- **Kill energy**: a person (a faction NPC or hero that is not a display copy, or a player that is not a spectator)
  dying on a standing lair's ground gives that lair 10 at once, whoever killed them; one killed elsewhere by a living
  monster of a standing lair has that monster carry 10 home, given on the first step it is within 28 of the centre and
  lost if it dies first. A generic kill gives nothing.
- **The dump** has `lairEnergy` on each lair (beside `lairCap`); `sim.py`'s lair line prints `energy=` when the dump
  has it (an older dump prints the line of before).
- **Tests**: `GameTestBases.registerLair` and `LairGameTests` with 7.2's tests 1, 7, 11, 13 (its energy part) and 14,
  each in its own batch (`lair_gather`, `lair_buy`, `lair_kill`, `lair_save`, `lair_off`). Suites: 1247 unit tests
  (unchanged: T2 adds no pure rules) and 509 GameTests (504 before), all passing. The first full run had two failures:
  `aminertakestheamethystclusteritstunneluncovers`, a known flake (a timeout), passed on two filtered reruns; and
  `lairenergyoffistodayslair` failed in the test itself: another test's base record (id 990137), still registered when
  its batch ran, stood within 300 blocks and became the raid's target. Its two raid checks now run the step with every
  other settlement record set aside for that one call (`stepAlone`), and the second full run passed. A follow-up
  commit ("Lair energy, task T2: the lairs of before record as before") keeps the old recording with the energy rules
  off (below); both full suites passed again after it (1247 and 509).

Sabotages of 7.3 (T2's rows), each run on its own test, seen to fail and restored (the files compared with their
backups afterwards): night gain the same as day (`LairRules.gain(false)` in the pulse) fails test 1 ("a pulse at night
gave 1, not 3"); spawns without paying (the payment line removed) fail test 7 ("after 800 ticks: 5 monsters and 102
energy (74 expected)"); a spawn onto a blocked spawn cell (the free-cell check removed) fails test 7 ("with a block at
15, 2, 15 the lair has 4 monsters and 85 energy (101 expected)"); the kill energy given without the carrier reaching
home (the ground check removed from `carryHome`) fails test 11 ("the kill was given while the carrier was away: the lair
has 30, the monster carries 0").

What differs from the text above, or settles a point it leaves open:

- **`registerLair(h, relCentre, timeoutTicks)`** takes no faction (a lair is the Hollow's). It builds the hall with a
  fixed random and fills every roof cell inside the walls, so the roof has no holes; it makes the Hollow standing for
  the test (its state of before is put back at the cleanup) and, at the cleanup, discards the lair's monsters, releases
  their chunk tickets and removes the record. It has no `testGround` and forces no chunks: T3 and T4 add what they need.
- **Test 7** checks more than 7.2 lists: with 2 zombies, a skeleton, cap 5 and 100 energy, the real cadence over 800
  ticks (the step run on the director's own phase, `due`, with the world's game time) gives 8 steps, 2 pulses, a
  skeleton (16) and then a zombie (12) as the mix asks, and 100 + 2 - 28 = 74 energy; each way a spawn cell is not free
  (a block on the point, a block above it, water, a monster standing there) and peaceful each spawn nothing and pay
  nothing; with 5 energy nothing is bought; a full lair buys nothing; and the cap by days (6 a day on) lets one more be
  bought. 7.2's "with a block on every spawn point" is the hall's one point until T4 adds the nests'.
- **Test 11** covers arrows as well: a skeleton's arrow kill away is carried, a dying skeleton's arrow carries nothing,
  and an NPC archer's shot feeds no lair. A player's death on the ground is checked by calling `LairEnergy.onDeath` with
  a mock player (the call `FCEvents.onDeath` makes), not by killing the mock player.
- **Test 13** is its energy part: `BaseState`'s save and load keep the energy, `lastThreatAt`, the cap and the monsters;
  a lair saved without the two keys loads with 0 and 0 and keeps its monsters and cap; a monster's carried energy is
  saved with the monster. Buildings, `complete`, barren quadrants and the plans come with T3 and T4.
- **Test 14** checks free respawn on a spawn tick (nothing paid, no pulse), no kill energy and nothing carried or given
  home, the cap +1 a day, and the 300 sense (a settlement at 290 is the raid's target with a party of 2, one at 310 is
  not; the raid is ended at once). "No growth" and "only the hall's box is forced" are left to T3 and T4, which bring
  growth and forcing. Any test that checks the raid's target must keep other tests' base records out of the sense (the
  platforms stand about 29 blocks apart), as `LairGameTests.stepAlone` does.
- **The killer** is the death's source entity (`DamageSource.getEntity`: the one who struck, or an arrow's shooter). It
  must be alive: vanilla keeps a dying mob in the level for its death animation, and an arrow it shot before can land
  then. Since the arrows round an NPC's arrow may be picked up and shot again; that shot is a new arrow of its new
  shooter, so it is never a lair's kill unless a lair monster shot it, and a skeleton's arrows cannot be picked up. A
  person who dies of a fall, lava or the void after a lair monster's blow has no source entity, so nothing is carried
  for that death (on the ground it counts anyway). Deaths outside the overworld count for no lair, and nothing counts
  once the Hollow has fallen.
- **The kind** is chosen from the lair's living monsters in the level; the cap counts every tracked monster (`lairMobs`,
  those away included), as before.
- **With `war.lairEnergy` false** the lair is the one of before: a free monster of a random kind (60% zombies) on a
  spawn tick, with no free-cell or peaceful check, a random starting five, no pulse, no kill energy and nothing given
  home; such a monster is recorded in `lairMobs` whatever `addFreshEntity` answers, as before. Under the energy rules
  (a bought monster, and the starting five) a monster that `addFreshEntity` refuses is not recorded and costs nothing,
  as the last of T1's code notes asks.
- **The dump's key** is `lairEnergy`, beside the dump's `lairCap`, not `energy` (4.5); `sim.py` prints `energy=`.

Where the code has moved since the design (the code is the truth; checked 2026-12-03): nothing beyond T1's notes. The
spawn tick T2 keeps is the old lair's own, and `FCEvents.onDeath` already gave the roll call a lair monster's death on
the ground, which T2 leaves as it was.

**T3 (2026-12-03): the growth engine.** Commit 98ba467 ("Lair energy, task T3: the growth engine"). Additive: nothing
in a campaign begins or grows a building yet (`LairGrowth.begin` and `step` are called only by GameTests; T4 and T5
wire them in), so a campaign plays as after T2. What it added:

- **`campaign/LairBuilding`** (new): a building as the lair saves it: its kind (spire or nest), a nest's quadrant and
  mouth, its origin (the heart for the spire; for a nest the footprint's corner with the least x and z, at its floor),
  its roots (the spire: 9 flags, one per roof cell under the plinth; a nest: 25 depths) and `complete`. Its plan is
  `LairPlans`' cells from those fields. **`BaseState.lairBuildings`**, saved as the list `lairBuildings` (absent in an
  old save: none), and the transient **`BaseState.testGround`** ({inner edge, ground radius}, never saved).
- **`structure/LairBuildings`** (new): the vanilla block state of each plan block, a building's cells in growth order,
  its `StructureRecord` (its positions kept in growth order), `restore` (run at load: a building's record that is
  missing or differs is made again from the building, a `hollow_` record with no building is dropped), and the two
  kinds read from the world when begun: the spire with a root in each open roof cell under its plinth, a nest with its
  mouth from `LairRules.mouth` and, under each footprint column, as many roots as there are open cells below its floor
  (at most `SITE_SPREAD`).
- **`campaign/LairGrowth`** (new): `begin` (records the building and puts its plan in the lair's `structures`),
  `survey` (planned, standing, missing, foreign, complete, the next cell that can grow, the spire's column; as
  `LairView.Building` for the choice) and `step` (at most one block: `GREW`, `NOTHING_MISSING`, `CANT_ACT`, `CANT_PAY` or
  `OFF`). A grown block is placed shaped to its neighbours (`Block.updateFromNeighbourShapes`, so a rib's wall connects),
  with `UPDATE_ALL`, 6 `SCULK_SOUL` particles and `SCULK_BLOCK_SPREAD` at volume 1, and paid 2 once placed.
- **The plan's side effects (3.2.4)** needed no change in `WorkSafety`, `Reach` or `DigOut`: they read every standing
  base's plan, and a lair has one from its first building. `FCEvents.onExplosion` now queues a blown-up planned cell
  only for a settlement (`FCEvents.blastRepairBase`), so a lair's cells are never queued; the director's repair scan
  already ran for settlements only. `DigOut.isProtected` is public, for the test.
- **Ruins at the fall** needed no code either: `CampaignManager.destroyBase` leaves the buildings standing, every check
  skips a fallen base (`b.destroyed`), and `LairGrowth.step` returns `OFF` at a fallen lair or once the Hollow has fallen.
- **`GameTestBases.registerLair`**'s cleanup removes every block the test's buildings grew (a cell holding its planned
  block; the top first) and drops their records: the spire stands above a template, where the framework never clears.
- **Tests**: `LairGrowthGameTests` (new, 4): `aNestGrowsBlockByBlockInPlanOrder` (the growth test on a test-placed nest,
  batch `lair_grow`), `growthSkipsAForeignBlockAndNeverWallsSomeoneIn` (test 9's first two cases, `lair_foreign`),
  `aBlockNeverGrowsFloating` (the support rule, `lair_support`) and `workersAndFightersLeaveTheLairsPlanAlone` (test 10,
  `lair_plan`); `LairGameTests`' test 13 now saves and loads buildings, and test 14 checks that nothing grows with the
  key off. Suites: 1247 unit tests (unchanged: T3 adds no pure rules) and 513 GameTests (509 before), all passing.

Sabotages of 7.3 (T3's rows), each run on its own test, seen to fail and restored (the file compared with its backup
afterwards): growth replacing a foreign block, as a step that picks a foreign cell to grow (the counts left right), fails
test 9 ("the first step: GREW, cell 0 holds Block{minecraft:mossy_cobblestone}"), and as a foreign cell counted missing
it fails there too, at the first survey; buildings left out of the plan (`begin` not adding the record) fail test 10
("the lair's buildings are not planned").

Every path that breaks blocks, checked from the breaking side for what it does to a lair's buildings now:

- **Fighters** (`Pursuit`, the breach and the pillar's way through) break only what `Reach.mayBreak` allows: an enemy's
  planned block at player speed since 2026-12-10 (`no_mercy.md` NM12); the hall's floor and the rock under it once the
  lair has a plan as `no_mercy.md` LC29 settles.
- **Miners** (`MinerJob`, `CaveMinerJob`): every block they break or clear goes through `WorkSafety.mayDig` (a planned
  cell, the lair's land and, with a plan, its under-base box are refused), or is a fluid in their own mine; `MineSites`
  keeps mines 16 beyond a lair's walls.
- **Woodcutters** fell only wood that `WorkSafety.planned` and `protectedWood` leave them, dig dirt through
  `DirtDig.mayDigNow`, and otherwise break only their own scaffold, a crown's natural leaves, their own planting spot
  and the flowers beside it. **Scouts' dirt digging** goes through `DirtDig.mayDigNow` too (planned above or below,
  protected wood, `mayDig`).
- **The arrows round**: the soldiers' sweep after a fight picks arrows up and breaks nothing; the blacksmith's flint
  digging breaks only its own gravel at its spot beside the workshop.
- **Stuck NPCs** (`DigOut`) dig only what `allDiggable` and `isProtected` allow: never a planned cell, never the hall's
  box once the lair has a plan. **Climbers** (`PillarClimb`, the scaffold) break only their own pillar; **farmers** their
  own crops; **builders** work their own settlement; `TerrainSurvival` picks up only the water it poured.
- **Explosions** are the one NPC way through (3.2.4, as for a settlement's walls): a hero's explosive move
  (`HeroBlasts`, gated by `mobGriefing` and `heroes.explosiveBlocks`) and a creeper's blast. `CampaignManager` breaks
  only the heart at a fall.
- **The rest**, from a sweep of every call that breaks a block or sets one to air outside the tests: base construction
  (`Terrain.level`, `BaseLayout`, `LairLayout`, through `BaseBuilder`) runs only in `CampaignStarter`, before any
  building exists; the blacksmith's worn-out anvil is its own; heroes are NPCs and break blocks through the same
  paths (`Pursuit`, `DigOut`, their jobs), plus `HeroBlasts`. Vanilla mobs stay vanilla: with `mobGriefing` an
  enderman may carry off a root's coarse dirt, which is then a missing cell and grows back.

What differs from the text above, or settles a point it leaves open:

- **A cell's state.** It stands when it holds its planned block (any state of it); it is missing when it is air or a
  replaceable block with no fluid; anything else (a solid block, a fluid, a waterlogged plant) is someone else's block:
  skipped, and not missing. An unloaded cell counts as missing but cannot grow. `complete` is set by the first survey or
  step that finds nothing missing and is never cleared.
- **Someone in a cell** is the builders' `BlockWork.obstructed` for a block with a collision shape; for one with none
  (the cobweb) any living thing anywhere in the cell holds it, since `obstructed` sees nothing there and a cobweb would
  otherwise grow onto someone.
- **Support** is a loaded block with a collision shape below the cell or on one of its four sides (not above): "on or
  beside". A wall's or a lantern's shape counts; a cobweb has none and holds nothing up (it grows last). So a roof hole
  made after the spire was begun is no root: the plinth's middle over it waits until a plinth cell stands beside it
  (`aBlockNeverGrowsFloating`). Changed by the review (section 12, findings 2, 4 and 5): a cell of the same building
  held by someone else's block counts as support, and an open roof cell under the plinth becomes a root on the next
  survey; the test now hangs a cobweb in the hole, which is not open and is still no root.
- **Can't act comes before can't pay**: with nothing that can grow this period a step is `CANT_ACT` whatever the energy;
  with a cell that could grow and too little energy it is `CANT_PAY`, and nothing grows or is paid.
- **`begin`** refuses a building on a settlement, a second building of a name (one spire, one nest a quadrant), a
  spire away from the heart, a third nest, a nest with no quadrant or mouth, and a nest whose footprint is not wholly
  in its quadrant on the lair's ground (`LairRules.fits` with the real 12 and 28, or `testGround`'s pair). The site rules
  of 3.2.3 (spread, depth, clearances) are T4's `LairSites`. `begin` is not gated by `war.lairEnergy`; `step` is.
- **`testGround`** changes only the nests' quadrants; the lair's ground (28: the roll call, kill energy, threat) is the
  same in tests. The tests use 9 and 19 in the 32 x 32 `mobility_field`, and 8 and 17 on the platform (test 13).
- **The records are kept in growth order** (`StructureRecord.of` with a `LinkedHashMap`), so a lair's plan reads in the
  order it grows; at load each is checked against the plan regenerated from its building.
- **Test 10's `mayDig`.** Every lair building cell already lies in the lair's land as `inForeignArea` reads it (the hall
  box ±8 plus 8 plus the worker margin 8: ±24 across, and 32 more than that up and down), so a worker of another base
  was refused there before T3 too. The test therefore also asks as one of the lair's own (`mayDig(cell, lair, null)`),
  where only the plan refuses, and checks `WorkSafety.planned` (the woodcutters' and scouts' check), `Reach.mayBreak`
  and `DigOut.isProtected`; after the fall all four let anyone at the ruins. The explosion is checked through
  `FCEvents.blastRepairBase`, since `onExplosion` does nothing before a campaign starts (the GameTest world).
- **A lair's plan turns on the under-base rule** (`WorkSafety`: within the walls box plus 2, from 16 below the floor up)
  and the hall's floor as the base's ground (`Reach`) and box (`DigOut`) from its first building, as 3.2.4 says. Since
  only tests begin buildings in T3, no campaign lair has a plan yet.
- **Test 9's third case** (a lair spawning while someone stands in its only missing cell) is T4's, with the choice;
  **test 13's barren quadrants** come with T4 too.
- **A fourth test** beyond the row: the support rule (`aBlockNeverGrowsFloating`, on the platform).

Where the code has moved since the design (the code is the truth; checked 2026-12-03): `FCEvents.onExplosion` queues
repairs only in a started campaign, and the director's repair scan (`FactionDirector.repairScan`) runs for settlements
only, so the lair's plan could never have fed the builders' queue through the scan; only the blast hook needed the
skip. `BaseState.contains` (the land `inForeignArea` reads) reaches 32 blocks further up and down than the box plus its
margin, which is why the whole spire, crown included, lies in the lair's land.

**T4 (2026-12-03): nests in the campaign.** Commit b9626cd ("Lair energy, task T4: nests in the campaign"). What it
added:

- **The forced ground** (`ChunkLoading.forceBase(level, base, add, ground)`; the old three-argument form passes `ground`
  as "a lair under the energy rules"). A lair under the energy rules forces, ticking, the chunks of the square ±28 round
  its centre (`ChunkLoading.lairGround`, 16 to 25 chunks; the hall's box lies inside it); with `war.lairEnergy` false
  only its hall's box, the rest of the square released (the tickets are saved with the world, so turning the rules off
  must undo them). A release frees the box, the square and whatever this server recorded forcing for the base (by base
  id; `ChunkLoading.forcedChunks(base)` reads it, the accessor 7.2's test 15 asks for), so the fall
  (`CampaignManager.destroyBase`) clears exactly what was forced. `LairRuntime.step` applies it on the lair's first step
  after a server start and whenever the key has changed since (the transient `BaseState.forcedGround`);
  `BaseBuilder.buildLair` already forces through the three-argument form when it builds a lair.
- **`campaign/LairSites`** (new): the site search of 3.2.3. One quadrant per director period, in the order north-east,
  south-east, south-west, north-west, skipping a quadrant that holds a nest and one still barren; the search runs while
  fewer than two nests are begun and no site is waiting. Each of the 34 origins is read from the heightmap
  (`MOTION_BLOCKING_NO_LEAVES`, the ground being the block under it) and must have: no fluid on the ground;
  `LairRules.groundAccepted` (spread at most 2, within 6 of the hall's ground); every cell from the ground up to the
  nest's roof open (air or a replaceable plant, no fluid), in no base's plan and outside every other base's land plus 8
  (`BaseZones.inForeignArea`, `LairSites.LAND_MARGIN`); each footprint column beyond the settlement clearance of every
  standing settlement (`LairRules.clearance` from the configured radii, Chebyshev) and more than 8 from every workplace
  of a standing base; and the map (`MapBounds`, margin 8). The best by `LairRules.SITE_ORDER` waits in the transient
  `BaseState.nestSite` and is checked again when the lair begins its nest there; a site no longer valid is dropped and
  searched for again. A quadrant with no valid origin is barren for 24000 ticks (`BaseState.barrenQuadrants`, saved as
  `barrenQuadrants`, absent in an old save); one with a column in an unloaded chunk is not searched that period.
- **The cap by nests**: under the energy rules, every step, `LairRules.cap(lairBaseCap, lairMaxCap, working nests)`,
  kept in `BaseState.lairCap` (the dump reads it); the cap's daily growth runs only with `war.lairEnergy` false.
- **Spawns from a nest** (`LairRuntime.spawnPoints`): the spawn cell inside each working nest (`LairPlans.spawnCell`,
  the middle of its inside), two nests taking turns (the transient `BaseState.nestTurn`: after a monster comes out of
  one, the other is tried first), then the hall's spawn point; the first with a free cell is used.
- **The interim choice** (`LairPolicy.interim`, pure; `LairRuntime.spend` reads the world for it and acts): repair a
  complete building that misses cells that can grow (the nests first, then the spire; rule 3, "repair"), else buy a
  monster while under the cap (rule 5, "muster"), else grow a nest, the begun and unfinished one first and else a new
  one at the site found (rule 6, "brood"), else save (rule 8). "Can't act, can't pay" as in `decide`. It reads no
  threat, no `MIN_HOME` and no reserve (T6 brings them), and grows no spire (T5). The decision is kept in the transient
  `BaseState.lairDecision` (for tests now; the dump and the log line are T6's and T7's).
- **Config**: the comments of `war.lairBaseCap`, `war.lairMaxCap` and `war.lairEnergy` say what they mean now (no key
  added); `docs/factionclash-common.toml` regenerated.
- **Tests**: `LairNestGameTests` (new, 4): 7.2's test 5 (`aNestGrowsInAQuadrantAndRaisesTheCap`, batch `lair_nest`), 6
  (`breakingANestRemovesItsEffect`, `lair_nest_broken`), 8 (`nestsNeverInAnotherBasesLandOrWorkArea`, `lair_nest_sites`)
  and 15 (`theLairsGroundIsForceLoaded`, `lair_ground`); test 7 now checks the cap by nests, test 9 its last case, test
  13 the barren quadrants and test 14 the forcing and the search with the key off; three unit tests of the interim
  choice in `LairPolicyTest`. Suites: 1250 unit tests (1247 before) and 517 GameTests (513 before). All pass: the second
  full GameTest run passed 517 of 517. The first failed four: test 15 itself (its fixed 20-tick wait for the far chunks,
  now a bounded wait, below), `sixteenHeroesFightWithinBudget` (a timing budget, with the machine's load near 19 on 4
  cores) and two known flakes (`escapingHeroFleesAtThresholdFromNpcsAndPlayer`,
  `aMinerTakesTheAmethystClusterItsTunnelUncovers`); all four passed two filtered reruns.

Sabotages of 7.3 (T4's rows), each run on its own test, seen to fail and restored (the files compared with their backups
afterwards):

- **A nest working below 48** (`NEST_WORKS` 47) fails test 6 ("with 47 standing the cap is 9, not 5").
- **The ground not forced**, tried three ways, fails test 15 each time: the ground left out of `forceBase` ("the first
  step forced 4 chunks (20 expected)"); the record of the ground kept but only the box forced (no north-east site found
  far off: its columns are not loaded); the ground forced on the first step and released on every step after it (the
  monster out of the far nest did not walk 3 blocks toward the centre in 400 ticks; run again after the change to the
  test's wait, with the same result). Forcing the ground without NeoForge's ticking flag passed: a forced ticket alone
  already gives entity ticking (vanilla's level 31); the flag adds block ticks and natural spawning with no player near,
  so that variant is no sabotage of the rule.
- **A repair that waits on an occupied cell and blocks the spawns** (the repair chosen for a complete nest with a
  missing cell even when none can grow) fails test 9's last case ("cap 9, 0 monsters at -", the decision a repair with
  `canGrow=false`) and `LairPolicyTest.theInterimChoiceGivesWayWhenItCannotActAndWaitsWhenItCannotPay`.

**The cost of the forced ground.** Measured after the commit on a dedicated server with its jar: seed 20261107,
`fc start 256` (four factions and two lairs), no player. `war.lairEnergy` was turned off and on in the config file while
the server ran (FML reloads it; each lair's next step releases or forces its ring again), and each side sprinted 3000
ticks from nightfall (`time set 13000`), in alternating pairs. Over seven pairs: 14.1 ms a tick with the ground forced,
13.2 without (the differences, on minus off: +6.3, +4.4, -1.4, -2.0, -1.9, -1.2 and +2.0 ms; the last four pairs alone
13.3 against 14.1). The first three ran while the new campaign was still settling (42 ms a tick in its first 1200 ticks,
20 down to 9 in those pairs) on a shared machine (load near 16 on 4 cores), so the forced ground costs less than this
run could tell apart, about 3 ms a tick either way. With the key off the lairs also skip the pulse, the search and the
growth, a few hundred block reads each 100 ticks. The switch itself was checked afterwards on the same world:
`execute if loaded` (true only for a chunk that ticks entities) at the four far corners of each lair's ground, 26 blocks
out on both axes, gave 0 of 8 220 ticks after the key was turned off and 8 of 8 220 ticks after it was turned on again;
the server's log shows one reload for each write of the file, and no error from the mod. After a restart the saved
tickets bring all 8 back about 50 ticks (15 s) after the server is up, before either lair's first step (a sprint started
at once runs ahead of the chunk loading: 1 of 8 after 220 sprinted ticks). The live check (7.4, item 10; T9) measures
the tick time over days.

What differs from the text above, or settles a point it leaves open:

- **`LairView` has `away`**: the monsters of the lair not in the level (raiders far off, or in unloaded chunks) count
  toward the cap but not toward the mix by kind (rule 5 reads the kinds of those in the level). T1's view had no such
  field, so a lair with raiders away would have bought past its cap.
- **A nest is begun when the choice first grows it**, at the site found, after checking the site again (`grow` in
  `LairRuntime`); that period grows its first block. A site found while the lair is under its cap waits, since the
  choice broods only at the cap (T1's note on the spawn tick); after a restart the site is searched for again.
- **"A quadrant filled with stone is barren"** (test 8): the ground is read from the heightmap, so a solid block is
  never "in the way" of a site; it is the ground. Stone 7 high makes the quadrant barren because its ground lies more
  than 6 above the hall's (`SITE_DEPTH`). What stands in the way is what the heightmap passes over (leaves) or a plant
  that cannot be replaced; logs are the ground, and their height breaks the spread or the depth.
- **The search runs early**: with one nest begun and unfinished, the second nest's site is searched for and waits; rule
  6 grows the begun nest first and begins the second only when the first cannot grow that period, or is done.
- **The workplace margin** counts the workplaces of every standing base (all settlements' today); the land margin and
  the plan are checked on every cell from the ground up to the roof, roots included.
- **Test 6** fills the six broken cells with someone's dirt (not missing, so not regrown: the nest stays at 47 while the
  cap and the spawns are checked; with one dirt block removed, the lair repairs that cell first). Beyond the row, test 6
  also grows a second nest (cap 12) and checks that monsters come out of the two nests in turn, out of the other when
  one's spawn cell is taken, and out of the hall when both are.
- **Test 15** moves the lair's record 1000 blocks west (no player near, nothing loaded): the box's chunks stay on the
  platform (the MIN and MAX points do not move), the ground's square is forced there, a north-east site is found, the
  test grows the nest, and once the far place ticks entities (the test waits up to 300 ticks for it: a busy server takes
  a while to generate chunks that far out; the first version checked after 20 ticks and failed once in a full run under
  heavy load; it logs the wait, 5 ticks run alone and 34 in the full run) the monster out of the nest must walk 3 blocks
  toward the centre within 400 ticks (its leash, 10). It runs on the shared test world, so `registerLair` starts every
  other test's lair with `forcedGround` already set: only tests 15 and 14 force anything, and the cleanup releases it.
- **`registerLair`** also gives a test lair a `testGround` with no origin until a test sets its own, so no lair test
  begins a nest by accident.
- **`war.keepFactionAreasLoaded` false** forces nothing for any base, a lair's ground included.

Where the code has moved since the design (checked 2026-12-03): no other GameTest steps a lair (the director runs only
in a started campaign, and the two tests that set `CampaignData.started` set it back within one tick), so only the lair
tests force a lair's ground. Nothing else in 3.2.3 to 3.3 differs from the code T1 to T3 left.

**T5 (2026-12-03): the spire and the sense.** Commit d353571 ("Lair energy, task T5: the spire and the sense"). What
it added:

- **The sense** (`LairRuntime.senseRange` and `LairRuntime.sensed`). Under the energy rules the range is
  `LairRules.range(war.lairDetectBase, war.lairDetectMax, column)`, the column being the standing bone blocks of the
  spire's column (`LairGrowth.Survey.column`: the cells standing, not the unbroken run, 3.2.1); a lair with no spire
  senses the base, 96. The range is read once a step, after the pulse and before anything grows, and the choice
  (`LairView.range` and `sensed`) and the raid both read that one value, so a block grown this step widens the sense
  from the next step. `sensed` is the nearest standing settlement whose centre lies within the range, measured
  horizontally from the lair's centre with the edge included (`LairRules.nearestSensed`); a fallen one is skipped, so
  it is never the target and counts for nothing in the choice. The raid takes its target from `sensed`, and the fixed
  300 is gone from `raid`; the party and the raid's end are unchanged (T6 brings the party by kind). With
  `war.lairEnergy` false both stay the lair of before: 300 (`LairRuntime.OLD_SENSE`), the nearest standing settlement
  strictly closer than 300 in 3D, whatever spire stands.
- **The spire in the campaign**: begun the first time the choice grows it (`LairRuntime.grow`: `LairBuildings.spire`,
  on the hall's roof over the heart, a root in each roof hole under the plinth), then a block a period in plan order by
  T3's `LairGrowth.step` (round someone else's block, never floating, regrown in place).
- **The interim choice extended** (`LairPolicy.interim`): a repair takes the spire first while nothing is sensed (else
  the nests first, as in T4); then rule 4, "seek": the spire while no settlement is sensed and it is unfinished, paid
  with everything (no reserve); then T4's muster, brood and save. A seek that cannot act gives way; one that cannot pay
  waits, and nothing below it runs. With a settlement sensed the choice is exactly T4's.
- **Config**: no key added; the comments of `war.lairEnergy`, `war.lairDetectBase` and `war.lairDetectMax` say what they
  do now, and `docs/factionclash-common.toml` is regenerated.
- **Tests**: `LairSpireGameTests` (new, 3, all `skyAccess`): 7.2's test 2 (`aSpireGrowsBlockByBlockOnTheRoof`, batch
  `lair_spire_grow`), 3 (`breakingTheSpireLowersTheRangeAndItRegrows`, `lair_spire_break`) and 4
  (`detectionGatesTheRaidTarget`, `lair_spire_sense`); test 14 extended (and `skyAccess` now); three unit tests of the
  interim choice in `LairPolicyTest` (the spire first while nothing is sensed; the repair's order either way; a seek
  that cannot grow gives way and one that cannot pay waits), and T4's interim tests now say a settlement is sensed.
  Suites: 1253 unit tests (1250 before) and 520 GameTests (517 before). The full GameTest run passed 519 of 520: the
  one failure, `soldiersholdoutofreachofaplayertheycannotreach` (a known flake of the soldiers' hold, no lair in it),
  passed two filtered reruns.

Sabotages of 7.3 (T5's rows), each run on its own tests, seen to fail and restored (the file compared with its backup
afterwards):

- **The range counting all spire blocks instead of the column** (`senseRange` reading the survey's `standing`) fails
  test 2 ("a column of 11 senses 216, not 151") and test 3 ("3 column blocks broken: ... sense 256 (241 expected)").
- **The sense left at 300**, two ways: `senseRange` reading 300 under the energy rules fails test 4 at its
  precondition (a lair with no spire senses 300); `sensed` reading the old 3D 300 while the range is reported honestly
  fails test 4 on the behaviour ("with the sense at 96: raid target" the settlement at 150, and the lair, sensing it,
  stopped growing its spire: its decision a save).

What differs from the text above, or settles a point it leaves open:

- **No rule 7 until T6.** The interim choice has no "watch farther" (4.3's rule 7, with the reserve, is the full
  choice's), so until T6 a spire grows only while its lair senses nothing and stops at the first settlement its range
  reaches: on the live map (3.4) lair 5's column would stop at 8 (136 against Tide at 132) and lair 6's at 16 (176
  against Ember at 172). Such a spire is never `complete`, so its repair is the seek itself: a player who breaks the
  column blinds the lair, which then grows the missing blocks back first (they come first in plan order).
- **No rules 1 and 2 until T6 either.** Seek stands above muster, and a seek that cannot pay waits, so until T6 a lair
  that senses nothing buys no monster, whatever it has lost and even under attack, until its spire senses a settlement
  or is finished. On the live map that is 17 blocks (34 energy) for lair 5 and 29 (58) for lair 6, well under a day's
  gathering (110); lairs start with their 5 monsters, so only a lair that loses some while blind waits, and one a player
  keeps blind by breaking its column buys nothing meanwhile. 4.3's "defend" and "rebuild the garrison", above seek, come
  with T6.
- **One range a step**, read before anything grows (the text does not say when): the choice and the raid agree, and a
  block grown this step counts from the next. In test 4 the 24th block grows on a step that read 146, and the
  settlement at 150 is first sensed, and raided, on the step after.
- **The design names `lairRaid`**: T2 moved it to `LairRuntime.raid`, which reads the range now. `LairRules.range`,
  `nearestSensed` and `LairView.range` were T1's and are used as they were.
- **Horizontal with the edge included, 3D strict when off**: under the energy rules a settlement exactly at the range is
  sensed (`dx² + dz² ≤ range²`); the lair of before keeps its strict `< 300` in 3D, so test 14 now also checks a
  settlement 290 out and 80 up (300.8 away), not sensed with the key off.
- **The lair tests share one way of stepping** (`LairGameTests.step`): every other base set aside for the call and,
  under the energy rules, a record-only settlement 95 blocks west of the lair's centre (within the spire-less 96), so
  the lairs of the tests of T2 to T4 sense something and choose as they did; none of their assertions changed. On a
  test's own ground (nest cells at most 16 out on an axis) that settlement lies beyond the settlement clearance of every
  nest cell; on the real ground (test 15, cells up to 25 out) it covers the outer cells of the two west quadrants, and
  test 15 expects its site in the north-east. The same holds in a campaign: a settlement a spire-less lair senses
  (96 or nearer) always covers part of that lair's ground (96 − 25 = 71, within 72), which only a settlement built
  after the lair can do (lairs start 100 or more from every settlement, 3.2.1).
- **Test 2** also checks the recon of a lair (6.1): a focused recon's sample (`BaseWatch.reconSample`) from the north
  gap's axis 11 blocks out sees the same 25-point mask before and after 24 spire blocks, the spire standing on the roof
  over the heart, above every ray from the ground to the grid at 1.5 above the floor. The recon of lairs
  (`knowledge_lair_recon`, `recon_trip_lair`) and the councils' lair targets read no range and pass unchanged; a look
  telling the spire and nests it sees is T7's.
- **Test 3** grows the whole spire by the lair's own steps (54, the crown last; 256), has a mock player with an iron
  pickaxe break column heights 4, 12 and 20 (three bone blocks dropped as items: bone blocks need a pickaxe to drop,
  the critique's item 11), then steps on three spawn ticks with the lair under its cap and 100 energy: each grows one
  back, the lowest first (rule 3, the spire first since it senses nothing), and none buys; the fourth buys a monster.
- **Test 14** grows a spire's column to 11 with the key turned on for a moment (151 under the energy rules) and, with
  the key off again, checks that the sense still reads 300 and that the settlement at 290 is raided.

**T6 (2026-12-03): the full choice.** Commit 7ca4eae ("Lair energy, task T6: the full choice"). What it added:

- **The full choice**: under the energy rules `LairRuntime.spend` reads `LairPolicy.decide` every period, the eight
  rules of 4.3 with "can't act, can't pay", `MIN_HOME` (4) and the reserve (16 once a settlement is sensed). The
  interim choice of T4 and T5 (`LairPolicy.interim`) is gone. The view now carries `threatened`
  (`LairRules.threatened(t, lastThreatAt)`, 600 ticks with the 600th included). The decision is kept in the transient
  `BaseState.lairDecision`, as before.
- **The threat seen** (`LairRuntime.threat`, each step under the energy rules, after the pulse and before the choice):
  a living monster of the lair, on its ground (`FactionDirector.atLair`, 28) and not on a raid (its
  `factionclash_raid` tag), whose target or last attacker (`getLastHurtByMob`) is a person also on the ground, sets
  `lastThreatAt` to the period's `t` (`LairRules.threatens`, `threatStamp`). A person is a faction NPC or hero that is
  not a display copy, or a player in survival or adventure mode (`LairRuntime.threatPerson`: `LairEnergy.person`, as
  the kill energy reads it, without a creative player), and must be alive.
- **The threat of a death**: the branch of `FCEvents.onDeath` for a lair monster calls `LairRuntime.monsterDied`. Under
  the energy rules, a monster of a standing lair that dies on its ground in the overworld sets `lastThreatAt` to the
  game time, unless the death is a generic kill or the event was cancelled. `lastThreatAt` is saved as T2 left it.
- **The operators' log line** (4.5): `LairPolicy.describe` and `logDue` (pure). The server log gets "Hollow lair 5:
  brood (nest NE 14/53, energy 42)" when the decision's reason changes, at most one line a lair every
  `LairPolicy.LOG_EVERY` (1200) ticks. A change that comes sooner is written once the time is up, if the reason still
  differs then. A wait says what it waits for ("defend (waits for a skeleton, energy 4)"). The energy shown is what the
  choice read, before this period's spending. The reason last written and its time are transient
  (`BaseState.lairLoggedReason`, `lairLoggedAt`), so each lair writes a line on its first step after a start. Nothing
  is said in chat.
- **The raid party by kind** (`LairRuntime.party`): under the energy rules the raiders are taken in the order of
  `LairRules.party(zombies, skeletons)`, each time the kind furthest above its share of the mix at the launch (ties to
  the zombie). Within a kind, the first in the roll call's order is taken. The size is unchanged (max(2, half)). With
  `war.lairEnergy` false the party is the first max(2, half) in the roll call's order, as before.
- **Config**: no key added; `docs/factionclash-common.toml` unchanged.
- **Tests**:
  - `LairThreatGameTests` (new, 1): 7.2's test 12 (`aThreatenedLairBuysDefendersAndGrowsNothing`, batch
    `lair_threat`, skyAccess).
  - Test 4 extended. With zombies at roll call places 0 to 2 and skeletons at 3 and 4 (UUIDs chosen so the hash set
    keeps that order; the order is checked first), the party is the first zombie and the first skeleton, where the old
    rule took two zombies. At the cap with a settlement sensed, 17 energy makes the spire wait (rule 7, one short of a
    block plus the reserve) and 18 grows it.
  - Test 14 extended, with the key off: a soldier's blow on the ground and a monster killed there set no threat and
    leave no decision, and the party is the first two in the roll call's order (two zombies, where the party by kind
    would take a zombie and a skeleton).
  - `LairPolicyTest`: the five tests of the interim choice are removed (`decide`'s own tests cover the same rules); the
    test of monsters away now reads `decide`, with a garrison case
    (`monstersAwayCountTowardTheCapAndTheGarrisonButNotTheMix`); two new tests cover the log line's text and its
    timing. 19 tests (22 before).
  - Suites: 1250 unit tests (1253 before) and 521 GameTests (520 before). Both full runs passed at the first try,
    the GameTests 521 of 521 with no flake.

Sabotages: every row of 7.3 rerun against the full choice, and T6's own. Each was run on its own tests by one script,
seen to fail and restored, and the files were compared with their backups after each case.

- **7.3's rows against the full choice** (each fails the test 7.3 names, some more besides):
  - The reserve ignored (`growthNeed` without it) fails test 4 (at 17 energy the spire grew: "the spire 25 blocks,
    decision ... GROW, rule=7"), test 7 (the spire grew while the spawn cell was blocked: "15 energy (17 expected) and 1
    buildings") and `LairPolicyTest`'s reserve test and log line test.
  - `QUADRANT_MIN` 11, and the ground as a square, fail `LairRulesTest` (the 34 origins, the sight lines, the smaller
    ground).
  - Night gain as day's fails test 1 ("a pulse at night gave 1, not 3").
  - Spawns without paying fail test 7 ("5 monsters and 102 energy (74 expected)").
  - A spawn onto a blocked cell fails test 7 (the garrison bought with a block on the spawn point, rule 2).
  - The kill energy given before the carrier is home fails test 11 ("the kill was given while the carrier was away").
  - Growth replacing a foreign block fails test 9 ("dirt in the first cell"); the buildings left out of the plan fail
    test 10 ("the lair's buildings are not planned").
  - `NEST_WORKS` 47 fails test 6 ("with 47 standing the cap is 9, not 5"); the ground not forced (the box only) fails
    test 15 ("the first step forced 4 chunks (24 expected)").
  - A repair that waits on an occupied cell fails test 9's last case (4 monsters, the decision a repair of the nest)
    and `LairPolicyTest.aBuildingWithNoCellItCanGrowGivesWay`. As T4 wrote it (one monster), that case would no longer
    catch this: rule 2, above the repair, buys the garrison whatever the repair does. With 4 monsters the purchase is
    rule 5's, below the repair, so the case checks the repair again.
  - The range from every spire block fails tests 2 ("a column of 11 senses 216, not 151") and 3 ("sense 256 (241
    expected)"); the sense left at 300 fails test 4 at its precondition, and the old 3D 300 for the target fails test
    4 on the behaviour ("with the sense at 96: raid target").
- **T6's own**:
  - The threat never read (`threatened(false)`) fails test 12 ("threatened between spawn ticks": the lair repaired).
  - A raider's fight counted, a foe off the ground counted, a monster off the ground counted, and a creative player
    counted each fail test 12 on its own case ("a raider's fight on the ground threatened the lair", "a foe off the
    ground ...", "a fight of a monster off the ground ...", "a creative player's blow ...").
  - A generic kill stamping the threat, a death far off stamping it, and a death on the ground not stamping it each
    fail test 12 ("a generic kill on the ground: last threat 43 (2500)", "a monster killed with the centre 60 blocks
    away threatened the lair", "a monster killed on the ground: last threat 0 (59)").
  - The threat ending before its 600th tick fails test 12 ("600 ticks after the fight": the lair repaired) and
    `LairRulesTest.aThreatLasts600Ticks`; a threat that never ends fails test 12 ("700 ticks after the fight": still
    defending).
  - The party taken as the first two under the energy rules fails test 4 ("the raid party is [ZOMBIE 0, ZOMBIE 1]");
    the party by kind with the key off fails test 14 ("[ZOMBIE 0, SKELETON 2]"); the threat scan, or the death hook,
    run with the key off each fail test 14 ("with war.lairEnergy false a fight or a death on the ground threatened the
    lair").
  - Rule 2 removed (`MIN_HOME` ignored) fails `LairPolicyTest`'s garrison test and the monsters-away test; the log line
    written on every change of reason, with no 1200-tick gap, fails the log line's timing test.

What differs from the text above, or settles a point it leaves open:

- **A generic kill is no threat.** 4.2 says "a lair monster died on the ground". An operator's `/kill` and the deaths
  of the Hollow's fall (`CampaignManager.killOutright`) are generic kills. They give no kill energy (T2), and they do
  not threaten the lair either.
- **A foe must be alive.** A monster's target or last attacker that has died is no threat. Vanilla clears a dead last
  attacker on the monster's next tick anyway. So a person who strikes and dies within one period, with no monster dead,
  leaves no threat. The design reads the fight once a period (4.2), which accepts that.
- **Two clocks, one time**: the scan stamps the period's `t`, which the director gets from the overworld's game time
  (`CampaignManager.tick`). The death stamps the game time it happens. In a campaign they are the same clock. The
  tests pass their own `t` to the step; test 12 checks the death's stamp against the level's game time, then steps on
  the next quiet period of that clock and sees the lair defend (added after the review of T6, below).
- **The log line is T6's, the dump T7's.** Section 9 gives T6 "the decision and its reason kept for the dump and the
  log line" and T7 "the dump's lair fields". So the decision is kept (`lairDecision`) and the line is written here; the
  dump reads nothing new yet. A wait and a growth for the same reason ("brood" waiting, then growing) are one reason, so
  one line.
- **The party is gated by the key.** With `war.lairEnergy` false the party is the old one (test 14 checks it), so the
  lair of before stays as it was. The design says only "taken in turn by kind"; within a kind the roll call's order
  (`lairMobs`, a hash set of UUIDs: fixed for a lair, otherwise arbitrary) picks which.
- **T5's two interim notes end here**: rules 1 and 2 stand above seek, so a blind lair under 4 monsters, or
  threatened, buys monsters again; and rule 7 grows the spire on at the cap once a settlement is sensed, with the
  reserve.
- **Tests adapted to the full choice, and why.** The interim choice had no rules 1, 2 and 7, which the old tests relied
  on:
  - Tests 2 and 3 (the spire): a lair under 4 monsters buys first (rule 2 stands above seek). Each now gives its lair a
    garrison of 4 (`LairSpireGameTests.garrison`) and checks that no monster is bought while the spire grows or is
    repaired. In test 3 the fourth spawn tick buys one (rule 5, "muster").
  - Test 4: at the cap with a settlement sensed, rule 7 grows the spire. The test now checks the reserve there, and the
    party by kind (above).
  - Test 6: at its cap the lair begins its spire (rule 7), so the test counts nests, not buildings.
  - Test 7: when the spawn cannot act (a block on the spawn point, water, a stander) or the lair is at its cap, rule 7
    grows the spire. Its blocked cases start each step at 16 energy (17 after the pulse: a skeleton's price, one short
    of a block plus the reserve), so nothing grows and nothing is paid; in peaceful the decision is that wait (rule
    7). Its sums over the real cadence take off 2 for each spire block standing (`LairGameTests.spireBlocks`), and the
    step at the full cap checks rule 7.
  - Test 9's last case: with one monster, rule 2 bought it, which hid whether the repair gives way. The lair now has 4
    more, and the fifth comes out of the nest's spawn cell by rule 5 while a mock player stands in the nest's missing
    cell.
- **Test 12, beyond the row.** The test holds its monsters still (no AI) and strikes the blows itself, each step within
  one game tick, so a blow lasts until the test clears it. The nest growth held back is the repair of the lair's one
  nest, which has a wall cell broken (rule 3); the other quadrants are barren, so no second nest has a site. It also
  checks that a blind lair,
  threatened under its cap, grows its seeking spire while it waits (rule 4); that a player in survival threatens it as
  the soldier does and a creative player does not (equal treatment); that a monster which targets a person on the
  ground threatens it; that a raider fighting on the ground, a foe off the ground and a monster off it do not; and the
  three deaths (killed on the ground; a generic kill; the centre 60 blocks away). The fought monster is a skeleton, so
  no zombie reinforcement joins on a hard test world.
- **After a review of T6** (the same day; the commit after fc405c1, "Lair energy, task T6: the log line and the clock in
  test 12"): test 12 now also checks the log line's game side (the first step tells "repair"; the defence that comes
  within 1200 ticks is not told; it is told on its first step 1200 ticks after the last line) and the death's threat
  read by the choice on the game's clock (above). Two more sabotages, each failing test 12: the line's time not kept
  ("the first step's log line: repair at 0 (repair at 500 expected)") and its reason not kept ("null at 500"). Two test
  comments that still named the interim choice were corrected. The full GameTest run after it passed 521 of 521.
- **T1's note on the spawn tick** ("T6's live run should check that lairs still reach their cap of 5 and begin their
  nests") goes to T9: T6's row has no campaign, and T9 (7.4) runs one on the full choice.

**T7 (2026-12-03): presentation and tools.** Commit d4c9023 ("Lair energy, task T7: presentation and tools"). What it
added:

- **The buildings in a look's text** (4.5): `BaseWatch.lairSeen` casts one ray from the looker's eyes to the spire's
  highest standing block and one to each nest's roof centre (at most 128 blocks each, as `clear` bounds a ray). A
  building is seen when its ray is clear or ends on one of that building's own standing blocks; a building with nothing
  standing but its roots is not looked for. The spire's height is its top block above the hall's roof (`ROOF_Y`), so a
  column of 19 is 20 high; it is told exact under 5 and to the nearest 5 above, halves up (`LairRules.seenHeight`,
  PROPOSED `SEEN_HEIGHT_STEP` 5). `LairRules.seenText` gives ", a spire about 20 high, 1 nest" (nothing when nothing is
  seen). `BaseWatch.look` adds it to a standing lair's note: "The Hollow lair seen, a spire about 20 high, 1 nest". It
  never makes a lair seen: the look still needs the lair's yard, its heart's place or one of its monsters in view, and a
  fallen lair's look is its ruins, with no word of its buildings. A recon trip keeps the most it saw
  (`ReconTrip.buildings`: the tallest spire and the most nests of any one sample, from `ScoutJob.sawBuildings` at each
  sample at a lair; saved as `spireSeen` and `nestsSeen`), and the report it files ends with it ("Hollow lair, 3
  monsters counted from ground, a spire about 5 high"). The station's map list and tooltip show the note as before. No
  council reads it: `Report.note` is display only (the map list, the tooltip, and a merge that copies the newer report's
  note).
- **The dump's lair fields** (`FCCommands.lairDump`, each lair in `fc admin dump`, changing nothing): `lairRange`
  (`LairRuntime.rangeNow`, the range a step would read now), `lairSensed` (the settlement sensed, -1 for none or a
  fallen lair), `lairThreatAt`, `lairThreatened`, `lairRaidTarget`, `lairLastRaid`, `lairEnergyOn`, `lairBuildings`
  (each with `name`, `kind`, `origin`, `standing`, `planned`, `missing`, `foreign`, `complete`, `canGrow`, and a nest's
  `works` or the spire's `column`), `lairDecision` (`action`, `rule`, `reason`, and the `building` or `mob` it concerns;
  null before a lair's first step after a start, with the key off, or never made) and `lairMonsters` (each monster the
  lair counts: `uuid`, `mob`, `pos`, `onGround`, `raid`, `health`, or `loaded: false` when the level does not hold it).
  The buildings are read with `LairGrowth.peek`, which changes nothing; `survey` is now `peek` plus the complete mark.
- **The log for the tools** (`campaign/LairLog`): one `FC_LAIR {json}` line in the server log, each with `ev`, `t` and
  `lair`, for each decision line (beside T6's prose line, at the same moments), each raid's launch (the target, its
  centre, the party by UUID, kind and place), each raid's end (`why`: `fell`, `target_gone`, `no_raiders` or `timeout`;
  the survivors) and each lair monster's death that was not cancelled (its UUID, kind and place, `onGround`, its raid,
  `counted` (whether the lair still counted it), the damage's message id as `cause`, `generic` for an operator's `/kill`
  or the Hollow's fall, and the killer: `player`, `hero`, `npc`, `mob` or `none`, with its name and faction).
- **The tools**: `sim.py` prints a lair line under each lair base
  (`lair 6: mobs=5/5 energy=18 range=176 spire=16/32 nests=42/53! decide=brood sensed=1 threatened=no raid=1 away=1
  unloaded=2`; "!" after a nest that does not work). `rolltrack.py` writes `lair.jsonl` (a "poll" record per poll from
  the dump, and each `FC_LAIR` line as a "log" record) and `lair.log` (a STATE line when a lair's state changes, and
  DECIDE, RAID, RAID END and DEATH lines). `warcheck.py`'s "lairs" section gives each lair at the first and last poll,
  its decisions by reason, each raid with its party by kind, its end and each raider's fate (died where and by whom;
  alive at the end and home by a later poll, or not seen home; unknown), and every death with a tally by place (home or
  away) and killer type, an operator's kill and a monster the lair no longer counted marked.
- **Config**: no key added; `docs/factionclash-common.toml` unchanged.
- **Tests**:
  - `LairLookGameTests` (new, 2). `aLookTellsTheSpireAndTheNestInSight` (batch `lair_look`, skyAccess): a whole nest
    and a spire grown to a column of 19. An enemy NPC outside the hall with a monster and both buildings in sight gets
    "The Hollow lair seen, a spire about 20 high, 1 nest"; a stone screen before the nest leaves only the spire in the
    text; from the hall's roof, with no monster in sight and the inside out of view, the look sees no lair; fallen, with
    its heart broken, the look from inside is the ruins' note. The dump's fields: the range, the sensed settlement as
    `LairRuntime.sensed` gives it, the nest read whole and not marked complete, its `works`, the spire's column. The
    death records: a monster killed by a mock player, one killed by an NPC (`npc`, its faction) and an operator's kill
    (`generic`, no killer, not counted).
  - `aLairReconBringsTheBuildingsItSaw` (batch `lair_look_recon`, skyAccess): `ReconTripGameTests.lairRecon`'s lair
    (walls of half 3 with a gap in each, the band scaled to 15 to 17, three zombies) with a spire record whose plinth
    and first 4 column blocks the test sets in place. Once a sample has seen the spire, the test takes it down and
    saves and loads the scout; the report filed at home still ends ", a spire about 5 high", with its count of 3.
  - `LairRulesTest`: the height to the nearest 5 and the text (2 new).
  - Suites: 1252 unit tests (1250 before) and 523 GameTests (521 before). Both full runs passed at the first try, the
    GameTests 523 of 523 with no flake.

Sabotages, T7's own, each run on its tests, seen to fail and restored; each file compared with its backup after:

- The look's ray ignored (every building seen) fails `aLookTellsTheSpireAndTheNestInSight` ("behind the screen:
  LairSeen[spireHeight=20, nests=1]").
- The text never added in `look` fails it ("the look's report: The Hollow lair seen").
- The dump read with `survey` (marking complete) fails it ("the dump: ... the nest's record complete true").
- A killer NPC named `mob` fails it ("killed by an NPC: ...").
- The trip's `spireSeen` not saved fails `aLairReconBringsTheBuildingsItSaw` ("after the load the trip would bring:
  Hollow lair, could not see inside"); the samples keeping no buildings, and `brought` without the text, each fail it
  ("no sample saw the spire before the report was filed").
- `seenHeight` rounding down fails both new `LairRulesTest` tests; the nests' plural dropped fails the text test.

What differs from the text above, or settles a point it leaves open:

- **4.5's example predates recon R5.** Since R5 a passing look gives no count ("The Hollow lair seen"), and a recon's
  report gives the count from its watch ("Hollow lair, 3 monsters counted from ground"). There is no "4 monsters seen,
  24% of its ground in view": the buildings follow whichever note the look or the recon writes.
- **The height told**: 4.5 says "about 20". Built: exact under 5, else the nearest multiple of 5, halves up. The height
  counts from the roof, so the plinth alone is 1.
- **The dump's names**: the fields carry a `lair` prefix beside the `lairEnergy`, `lairCap` and `lairMobs` of before,
  and add what the tools needed (the threat, the raid, the monsters by UUID). The decision's reason is its text in the
  dump, `sim.py` writes its spaces as "_".
- **The spire in the lines**: `sim.py` shows the spire as its column of 32 (as 4.5 wrote it); `rolltrack.py`'s STATE
  line and `warcheck.py` show every building as standing of planned blocks (the spire's 54). A nest's `missing` counts
  every missing cell of its plan, roots included, so it can exceed `planned` (counted blocks only).
- **The log lines with the key off**: the raid, raid end and death lines are written whatever `war.lairEnergy` says;
  decisions exist only under the energy rules.
- **Survivors** are the raiders loaded and alive at the raid's end; one in an unloaded chunk is not among them, and
  `warcheck.py` calls its fate unknown.
- **The recon test does not use `GameTestBases.registerLair`**: a recon's vantage and grid need `lairRecon`'s walled
  test base (its gaps and its scaled band). It registers that base and removes it, the spire's blocks and the scout at
  the end, as `lairRecon` does.
- **A fallen lair in the dump** keeps its last decision and its counted monsters (a raider that died away stays in
  `lairMobs` until the lair misses it, and a fallen lair takes no more steps), and its range is that of its ruined
  spire; it senses nothing (`lairSensed` -1). Presentation only.
- **The short run** (7.4's tools on real logs; T9 runs the campaign): a fresh world from `setup_server.sh` (run on a
  folder holding an earlier install's `run.sh` and a link to its libraries, so it skipped the installer; `-Xmx6G`
  written after it in place of its 8G), the jar of the tree, `war.lairRaidIntervalTicks` lowered to 6000 in that
  server's config only, `days.sh` to day 1.87 with `rolltrack.py` every 8 s, one council raid on a lair by order (`fc
  admin raid tide_alliance 5`; lair 5 fell at about day 1.18, after its last decision at 1.17 and before the next poll
  at 1.20) and one `/kill` of a lair monster. Every `FC_LAIR` line came: decisions, 3 lair raids (2 ended
  `no_raiders`, 1 still out), 11 deaths (away by NPC 4, a swordsman's and a woodcutter's; away by none 1, burning;
  home by NPC 4, in the council's raid; home by none 2, the `/kill` marked `generic` and one burning). Two scouts'
  lair reports in the saved campaign carried the text ("The Hollow lair seen, a spire about 10 high"; "... a spire
  about 15 high, 1 nest"). No raider was alive at a raid's end, so `warcheck.py`'s survivor branch was checked on a
  copy of the run's records with a made-up raid (one survivor home by a later poll, one not seen home, one dead). The
  outputs (`lair.log`, `lair.jsonl`, `warcheck.txt`, the `sim.py` summaries) are kept with the round's notes.
- **Not in T7's row, left for the lead** (7.4 items 5 and 6, which T9 checks): no log line tells a lair block broken
  and what broke it, and no tool times a nest's new monster to the leash (the dump's monster places at each poll give
  only a rough look). `knowledge.md` 9 and `recon.md` 3.7 and 8 were checked: nothing they say is false after T7 (the
  look's rule and the recon's count are unchanged; only the text grows).

**T8 (2026-12-03): the docs.** Commits 1c9ba2f ("Lair energy, task T8: the docs"), f9b1e7d (its hash here and in
`HANDOFF.md`) and the follow-up after it ("Lair energy, task T8: the review's corrections"). No code and no config key.
Section 8's list, and where each item went:

- `README.md` (The Hollow): T2 to T7 wrote the paragraph and the test lists. T8 changed only the spire's wording:
  breaking the column brings the range back toward 96, the base range, which reaches no starting settlement (the start
  places every lair at least 100 blocks from the other bases, `CampaignStarter.tooClose`). The paragraph said the lair
  was then "blind", as the lead told the owner (section 10): true of the campaign's settlements, but the range itself
  is 96, not 0. The choice's "the spire while it is blind" now reads "while it senses no settlement".
- `BALANCE.md`: "Hollow lairs" and "The Hollow's energy" were written by T2 to T7; T8 rewrote the second one's header
  (built in T1 to T8, the owner's three answers, the numbers PROPOSED until T9). The "lair prior note" needs nothing:
  the knowledge bullet already says the prior went with recon R5.
- `knowledge.md` 9: the owner's acceptance of the spire sense ("4 ok") and what breaking the column does; its
  section 8: the sense's own tests (`LairRulesTest`, `LairSpireGameTests`).
- `recon.md`: 3.7 gets a dated note for the energy rules (the bought monsters' mix, a nest's inside as the first spawn
  point, every monster on the same 10-block leash, the nests off the gap axes, the look's text); 8 ("The Hollow") names
  the nests beside the spire. The recon's rule and its count are unchanged, as T7 found.
- `strategic_buildings.md` cites the sense in its table of sights: its "300 today" and two `FactionDirector` line
  cites now say what T5 built (`LairRuntime.senseRange` and `sensed`).
- `HANDOFF.md`: history item 23 (the request and the owner's answers); the architecture rows of `campaign/LairRuntime`
  with the energy classes, `logic/campaign/LairRules`, `LairPlans`, `LairView` and `LairPolicy`, and
  `gametest/Lair*GameTests`; section 5's entry with every task's commits and counts; section 6's sense line, and a
  bullet with what T9 must measure (7.4's eleven items, two more from these notes, what is not instrumented, how to
  read the records, two open items). Section 4's "Watching the lairs" is T7's.
- `ROADMAP.md`: a row for this request, "built; live check with the combined round".
- `docs/design/README.md`: the entry says built in T1 to T8, with T9 in the combined round.
- `docs/factionclash-common.toml`: the full GameTest run started with the run's config moved aside, and the file the
  mod wrote is identical to it, so it stays as T5 left it (T2's three keys, with comments T4 and T5 rewrote).

What differs, and why:

- **Section 10 was not rewritten.** It has held the owner's answer, with the lead's words and the whole reply, since
  T1 (aff168d).
- **The body keeps its stale lines.** 6.7's `FORMAT` 4 (it is 5), 5.3's `Intel.lairPrior` (gone), "not built" for
  the recon of lairs in 3.2.3 and 6.1 (built), and 4.5's example from before recon R5 stay as the design wrote them;
  T1's and T7's notes above correct them, and the code is the truth. Rewriting the body would lose what was designed.
- **The numbers stay PROPOSED.** "4 ok / 5 ok / 6 ok" settled the three questions (the spire's sense, buildings grown
  like sculk, no outposts). The lead's words before them named some numbers (96 plus 5 a block up to 256, zombie 12,
  skeleton 16, 4 more a nest, a block every 5 seconds), and the owner accepted the questions with them in view; they are
  still marked PROPOSED until T9 measures them, a call the lead may overrule.
- **Suites**: no code changed since T7, so the counts are T7's: **1252 unit tests, 523 GameTests**. The full GameTest
  run had one failure, `anarcherwithnoarrowsdoesnotshoot` (an arrows test: "did not fight in melee (no husk struck by
  it)"), not one of the known flakes; it passed two filtered reruns, so it is named as a flake here and in the round's
  result.

## 10. Questions for the owner

1. **Detection as a sense tied to the spire?** The lair senses settlements within 96 blocks, plus 5 for each block of
   its spire's column, up to 256, instead of 300 for free. The alternative is to make it fully "seen": a monster
   prowler that walks out and looks, like a scout, and reports when it gets home.
   **Recommended default: the spire sense.** It is cheap, it is visible in the world, and anyone can blind a lair by
   breaking its spire. A prowler could come later if you want the Hollow under the same knowledge rule as everyone.
2. **May a lair grow its buildings by itself?** The Hollow has no builders, so its lair grows the spire and the nests
   one vanilla block every 5 seconds, with sculk's particles and sound, the way sculk spreads in vanilla. Anyone breaks
   the blocks at their own hardness and gets vanilla drops. NPCs keep placing blocks at player speed; this is the
   Hollow's alone, like its sense. The alternative is monsters carrying and placing blocks, which vanilla zombies and
   skeletons have no behaviour for.
   **Recommended default: yes, grown like sculk.**
3. **Outposts?** Should a grown lair found a second, smaller lair nearby, a new base the Hollow must lose before it is
   eliminated? **Recommended default: not now.** It changes elimination and the war far more than the rest of this
   design. It could come after the live check shows how the energy lairs hold up.

**The owner's answer (2026-11-26): all three defaults.** The lead put the three questions to the owner as items 4 to 6
of a list of nine (1 to 3 were the recon's, `recon.md` 16; 7 to 9 the arrows', `arrows.md` 10), in these words: "4. Lair
detection grows with the spire, rather than monsters walking out to scout. 5. Lairs grow their own buildings like sculk,
since they have no builders. 6. No outposts (second, smaller lairs) for now." Before them the lead had told the owner:
"Buildings grow by themselves, one vanilla block every 5 seconds, with the particles and sound of vanilla's spreading
sculk blocks, since the monsters have no builders. Anyone can break them at normal hardness. A watch spire of bone on
the lair's roof: detection starts at 96 blocks and grows 5 blocks per spire block, up to 256, instead of today's free
300. Breaking the spire blinds the lair until it regrows. Up to two nests: each lets the lair keep 4 more monsters, and
new monsters come out of them. Monsters cost energy (zombie 12, skeleton 16), instead of today's free +1 a day." The
owner's whole reply was "1ok / 2 ok / 3 we can use the spyglass ... / 4 ok / 5 ok / 6 ok / 7 ok / 8 ok / 9 ok". So "4 ok
/ 5 ok / 6 ok" settles question 1 (the spire sense), question 2 (the lair grows its buildings like sculk, the
Hollow-only growth the owner allows beside the sense) and question 3 (no outposts for now), each as its recommended
default.

## 11. Critique (2026-11-25)

An adversarial pass over this design the day it was written: every claim about the code checked against the source,
the model rerun, the rules tried for deadlocks, exploits and GameTest feasibility. What changed, and why:

| # | Problem found | Change | Sections |
|---|---|---|---|
| 1 | Nests could sit off the lair's ground. The ground is a circle of 28 (`FactionDirector.atLair`); the quadrant square out to 26 reached 36.8 at its corner, so a death or a fight in a far nest was not the lair's, and its kill energy and threat missed it | every nest cell on the ground (dx² + dz² ≤ 28²), min(\|dx\|, \|dz\|) ≥ 12; 34 origins per quadrant, all within 22, inside `MineSites`' lair margin; `QUADRANT_MAX` removed | 0, 3.2.2, 3.2.3, 3.2.4, 5.1, 7.1 |
| 2 | Spiders and creepers were specified, tested and switched off: more than asked, against the owner's "Its fine to keep a hard defence" | cut entirely (no dormant code, two config keys fewer, no question); listed under "left out" | 0, 3.1, 3.2.7, 3.3, 4.4, 6.1, 6.8, 6.10, 7.1, 9, 10 |
| 3 | Deadlocks and a drain: a block on the spawn point made every bought monster suffocate as it appeared; rule 3 or 5 stalled every rule below it while a cell was occupied or spawning was impossible (peaceful) | a free spawn cell before a spawn (none free: no spawn, no payment); "can't act, can't pay": a rule that cannot act this period gives way, one that cannot pay waits | 0, 3.1, 3.2, 3.3, 4.3, 7.1, 7.2 |
| 4 | A foreign block in the spire's column would have stopped the column ("grows on one already standing") | a block grows on or beside any solid block; six foreign blocks in a nest are stated as counterplay | 3.2 |
| 5 | The chunk-forcing reason was wrong ("the quadrants may never load"): they are loaded, one chunk from the forced hall, but tick no entities (level 32/33; vanilla ticks entities at 31), so a nest's monster would stand frozen | the reason corrected from `ChunkLevel` and NeoForge's `ForcedChunkManager`; the site search needs no forcing; turning the key off releases the ring; a live item for frozen monsters | 1, 3.2.3, 3.2.4, 6.9, 7.4 |
| 6 | The threat read `getLastHurtByMob` for 600 ticks; vanilla forgets the attacker after 100 (`LivingEntity.baseTick`) | read every 100-tick period, remembered by the lair in `lastThreatAt` for 600 | 4.2 |
| 7 | GameTests were not feasible as written: the director does not run outside a started campaign, a nest at the real cadence takes 4800 ticks, site searches read heightmaps without `skyAccess`, a launched raid would march 150 blocks over other platforms, and "60 blocks out" lands on another test | tests call the lair's step and pulse directly with `t` and `dayTime`; `skyAccess` for site tests; raids checked at launch and ended; far cases move the lair's centre | 1, 7.2 |
| 8 | Task order: T3's tests needed T2's helper while the order allowed T3 first; the regrowth asserted in T4 and T5 needed the repair rule that only T6 wired; every sabotage sat in T6 | strict order T1 to T9; repair first in T4's interim choice; each sabotage in the task it targets; tasks renamed from L to T (ROADMAP's L4 means the hero leaders) | 7.2, 7.3, 9 |
| 9 | Side effects of a lair plan missing: `DigOut`'s guard and `FCEvents.onExplosion` (a lair's repair queue that would only grow) | both listed; `onExplosion` skips lairs | 3.2.4 |
| 10 | Numbers: the model's raid party sent zombies first while 4.4 takes them in turn; the live raid days (1.42, 2.67, 3.92, 5.17, 6.42) were about 0.14 day late: the server log's raid lines, bracketed by the dumps' `gameTime`, give 1.28, 2.53, 3.78, 5.03 and 6.28, 30000 ticks after the lairs' building at day 0.025 and apart, the same clock as the model's; "a dip every 0.8 day" was read from polls 659 ticks apart that miss most dips; the day-7 snapshot moves by up to 4 with the hour the campaign starts | model rerun with the party by kind (tables updated); the live raid days corrected and the first raid stated as unchanged; home losses an assumption bracketed by "no loss"; a variant table; the live check compares parties and a rerun on the campaign's own start hour and measured losses | 0, 1, 5.2, 5.3, 7.4 |
| 11 | Smaller claims | the hall's walls are mixed mossy and plain cobblestone; the council launched on lair 5 at 3.94 and razed it by 4.04 (with 3 of its 8 away on the lair's own raid); a cobweb gives string, or itself to shears or silk touch (`loot_table/blocks/cobweb.json`), and every other lair block needs a pickaxe to drop (`Blocks`); the settlement clearance follows the configured radii, not a fixed 72; a lair beyond `lairDetectMax` never raids (far-apart starts); the builder-speed claim softened; added beyond the request (kill energy, threat, party mix, the off switch) said in 0 | 0, 1, 2.2, 3.2, 3.2.3, 3.2.5, 6.8 |
| 12 | Owner questions: spiders and creepers were already answered by the hard defence; the lair growing blocks with no hands is a new Hollow-only rule the owner has not seen | question 1 dropped (cut, item 2); a question on growth added | 10 |
| 13 | Two details a builder would trip on: GameTest 2 counted 11 column blocks after 20 steps, but the four ribs at height 8 grow first (9 + 8 + 3 = 20 leaves the column at 8), and 40 energy could not pay for 24 blocks; the pure choice could not tell "can't act" from "can't pay" without knowing what the world allows this period | GameTest 2 at 24 steps with 60 energy; four inputs added to the choice (spawn tick, peaceful, a free spawn cell, a growable cell per building) | 4.2, 7.2 |

Checked and found right: the lair code (`FactionDirector.lair` and `lairRaid`, `BaseBuilder.buildLair` and
`spawnLairMob`, `LairLayout`, `FCEvents.onJoin`/`onDeath`, `ChunkLoading`), the live distances (lair 5 to Tide 131.9
and Stoneguard 143.1, lair 6 to Ember 172.3, horizontal and 3D alike) and the column heights that reach them, the
110-a-day gathering, the plan block counts (54 and 53), `CampaignData.FORMAT` 4, the config section, `/fc join` taking
human factions only, peaceful's discard (`Mob.checkDespawn`), and the designer's model output.

## 12. Review (as built, 2026-12-03)

Two read-only reviews of the built round (T1 to T8) raised ten findings. Each was checked against the code, and all
ten hold: one is only BALANCE.md's wording, one a test that read the lair's own record instead of the world. Every
finding that touches behaviour got a test that failed on the old code first, then the fix. The new tests are in
`gametest/LairReviewGameTests.java` (7 GameTests); GT15 (`theLairsGroundIsForceLoaded`) is extended and
`LairPolicyTest` has one more case.

| # | Finding (severity) | Verdict | Fix | Test |
|---|---|---|---|---|
| 1 | A nest site could trap every monster bought: nothing checked that a monster can walk out of the mouth (high) | real: a site needed only an open footprint, so ground one block higher beyond the whole mouth made a valid site, and the nest's roof over the mouth leaves no head room to jump | `LairBuildings.wayOut`: from the spawn cell through the 3 x 3 inside to a mouth column, each 2 high with nothing a monster collides with (a cobweb only slows it) and no lava, then the cell beyond it on the floor's level, 2 high, with ground or water at most `MOUTH_DROP` (**3**, PROPOSED) below. `LairSites.evaluate` takes no site without one (an unloaded corner is tried later) | `aNestSiteNeedsAWayOutOfItsMouth`: flat beyond the mouth, a site; a rise beyond the whole mouth, none; the rise's middle cleared, a site; stone at head height, none |
| 2 | A torch or water on the spire's plinth stops the column from ever regrowing (medium) | real: the column's first cell had nothing solid under it or beside it | a cell of the same building held by someone else's block counts as support (`LairGrowth.supported` with the held cells of the plan), so the spire grows on past it | `theSpireGrowsOnPastABlockHeldInItsCells`: water in the plinth's middle, the column grows to 32 and senses 256 |
| 3 | BALANCE.md said the garrison rule counts monsters "at home"; the code counts every monster, raiders and those away included (low) | real, in the doc only: `LairView.monsters` is every living monster of the lair | BALANCE.md and README say "in all (at home and away)"; the code is unchanged and matches 4.3's rule 2 ("fewer than 4 monsters"), so a raid out does not set off purchases at home | none (doc) |
| 4 | One torch or water source in the spire's column stops all growth above it (high) | real, as 2, for any cell of the column; and a torch on the column's top let the crown's lantern be placed where it cannot stand: it fell off as an item, paid for | as 2; and a cell grows only where its block can stand (`canSurvive`), so no lantern grows on a torch | `theSpireGrowsOnPastABlockHeldInItsCells`: a torch in the column's first cell, 31 column blocks, 12 rib blocks and the crown, 251; a torch on the top, `CANT_ACT` and nothing paid |
| 5 | The spire's roof roots were read once when it began, so breaking the hall's roof under the plinth blinds the lair for good (medium) | real: a roof cell broken later was in no plan, and with the roof under the plinth gone nothing held the plinth up | each survey of the spire takes every open roof cell under the plinth as a root (`LairBuildings.rootSpire`; the lair's record of the plan is rebuilt); once a root, always planned | `theSpireRegrowsOverARoofBrokenUnderIt`: all 54 spire blocks and the 9 roof cells broken, 69 steps regrow everything, the roof as mossy cobblestone, 256 |
| 6 | A nest with its mouth sealed still spawned bought monsters into its walled spawn cell; they fill the cap and are picked for raids they cannot leave for (medium) | real: a spawn checked only that the spawn cell was free | each purchase reads which working nests have a way out (`LairRuntime.shutNests`, the same `wayOut`); a shut nest is passed over for the other nest or the hall's spawn point | `aBoughtMonsterNeverComesOutOfANestItCannotLeave`: a rise beyond the mouth, the monster comes out in the hall; the rise gone, in the nest; cobblestone across the mouth's lower row, in the hall again |
| 7 | Repair first, with "can't pay" waiting, let a player farm the spire's soul lantern and bone blocks while the lair never musters (medium) | real: once a settlement is sensed a repair waits for 18 (2 and the reserve); a player breaking a block each period keeps a repair due, the lair grows each block back at 2 when it reaches 18, and rule 5 below it never runs | a repair that can act but not pay gives way to rule 5's muster when that can act and pay this period (its spawn tick, a free spawn cell, under the cap, energy for the kind); else it waits as before. The blocks still drop as items, as any block a player breaks | `LairPolicyTest.aRepairTheLairCannotPayGivesWayToAMusterItCanPay`; `aRepairTheLairCannotPayGivesWayToAMuster`: the crown broken every period at 17 energy, a monster bought within 12 periods while the crown still regrows |
| 8 | Starting a new campaign leaks every old base's forced chunk tickets (16 to 25 chunks a lair) (low) | real: the starter forgot the bases without releasing them, and the tickets are saved with the world | `CampaignStarter` releases every old base's chunks before `data.reset()` (`ChunkLoading.releaseAll`); on load the mod drops each block ticket of its own whose owner is no standing base's heart (`staleBlockOwner`; a crash or an older save) | `anOldCampaignsBasesGiveBackTheirForcedChunks`: the real tickets all held, none after the release; a standing heart kept, any other point, a fallen base's heart and a forgotten base's heart dropped |
| 9 | GT15 checks the lair's ground release only through its own bookkeeping, not the real forced state (low) | real, a test gap: `forcedChunks` is this server's record of what it asked for | GT15 probes the real tickets: `TicketController.forceChunk` with the heart as owner reports whether the ticket was already held (the probe is undone). All held with the key on, the box held and the ring free with it off, all again on, none after the fall | `theLairsGroundIsForceLoaded`; the release skipping the real unforce (the record kept) now fails it |
| 10 | A lair whose heart sits high enough puts the spire's crown above the build limit, so the spire never completes and is never repaired (low) | real: the cells above the limit counted as missing and could never grow, so `complete` was never set | a cell outside the build height is no part of the plan's count (`LairGrowth.peek`): such a spire is complete without it and senses with the column it has | `aSpireUnderTheBuildLimitIsCompleteWithoutTheCellsAboveIt`: the heart 37 under the limit, 52 blocks grow, 52 planned, complete, then `NOTHING_MISSING` |

**Notes on the fixes.**

* Support, as built now (findings 2, 4): a block grows on or beside a loaded block with a collision shape, or beside a
  cell of its own building that someone else's block holds; and only where its block can stand. A held cell holds up
  only its own building's cells. A crown over a torch never grows: the sense is whole (the column is), and a spire not
  yet complete stays one block short of it, so its broken blocks are grown back by the seek and watch rules, not rule 3.
* Water (the reviewer's owner's call): a water source in the spire's cells counts as a held cell like a torch, so the
  spire grows on above it. That bends 3.2's "never floating" for a block resting on water. The default keeps one
  bucket of water from blinding a lair for good, and the other way round is one line (`held` only for cells with a
  collision shape); it is raised in HANDOFF section 6.
* The way out (findings 1, 6) is conservative: a slab or a carpet beyond the mouth on the floor's level counts as a
  step it does not take, and so does a drop deeper than 3 (a mob's path keeps to falls of 3 unless it chases
  something); a cobweb does not block. It is read at each purchase: at most the 12 cells of the inside and the mouth,
  and up to 4 cells below each cell beyond the mouth.
* The roof (finding 5): the lair does not repair its hall. A roof broken in a wider ring round the plinth leaves the
  roots with nothing beside them, and the spire waits until something solid stands there.
* The raid party (finding 6's second half) is unchanged: a monster already standing in a nest walled up after it came
  out can still be picked for a raid. No new monster is bought into such a nest; listed in HANDOFF section 6.
* `aBlockNeverGrowsFloating` changed: its hole under the plinth's middle was air, which is now a root that grows back
  (finding 5). The hole holds a cobweb instead (not open, no collision shape), so the test still shows the middle
  passed over while nothing holds it up, and asserts the spire took no root.

**Sabotage checks** (each rule broken in the source, the named test failing as the finding says, the source restored
and compared): no way-out check for a site (1); `shutNests` empty (6); held cells no support (2, 4); `canSurvive`
dropped (4: the lantern popped and was paid for); `rootSpire` a no-op (5); the build-height filter dropped (10:
planned 54, 2 missing); rule 3's exception dropped (7: the unit test and the GameTest); `releaseAll` a no-op and
`staleBlockOwner` keeping every owner (8); the release skipping the real unforce (9: GT15).
