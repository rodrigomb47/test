# The trapper: traps, bait and the trap register

**Status: design only, not built (2026-12-02).** Nothing here is code yet. The docs step of 0.5 (TP0) was applied the
same day; a critic pass then checked this file against the 1.21.1 sources and the other files of the round (section
12). A choice between readings of the owner's words is labelled "lead default (owner may overrule)" where it is made.
On 2026-12-03 the owner answered the five questions of section 11 with one line, "All the latest questions : default";
a choice that answer settles is labelled "owner, 2026-12-03" instead (11). On 2026-12-10 the owner ended the hard
defence (`docs/HANDOFF.md` item 24; `no_mercy.md` NM11 to NM15): 12.4 records what that changes here.
Everything else this document decides in sections 2 to 10 (rules, numbers, names, behaviours) is PROPOSED, whether or
not a line repeats the word; a rule quoted from another document is that document's. The owner's words are quoted
only verbatim; the lead's readings of them are labelled "the lead reading". Related designs: `breaching.md` (TNT,
lethal terrain, the tactics of 13), `strategic_buildings.md` (towers, outposts, the watch, the defence templates),
`vanilla_coverage.md` (rows X9 to X12, K4, R4 to R10, U8, U11, L8, L9, T8, B16; waves 2B and 3A), `arrows.md` (the
base's arrows), `knowledge.md` and `missing_npcs.md` (what a faction knows), `recon.md` (what scouts see).

---

## 0. Summary

### 0.1 In short

A new civilian specialist, the **trapper** (`NpcRole.TRAPPER`), builds vanilla traps with vanilla materials at player
speed: covered pits, tripwire and pressure-plate dispenser traps, powder snow trenches, cobweb screens, dispenser lava
traps and, at a distance from the walls, **TNT bait**: a trapped chest with TNT under it. Every trap goes into the
**trap register**, the owner's "base anotations": a record kept at the base, shown on the faction's own map board and
station screen, and (PROPOSED) written in a book in the storehouse. The faction's own NPCs avoid the cells of traps
they know through a path cost; they have no sense of traps nobody told them about, and neither has anyone else.
Enemies learn of a trap only by seeing its parts, seeing it fire, or (PROPOSED) by looting the book. Traps at outposts
and towers, and "field traps" farther than 16 blocks from the walls (owner, 2026-12-03), are allowed now; since
2026-12-10 traps are allowed at the main base too, at once, built with what the faction has (owner; `no_mercy.md` NM11);
TNT keeps to the field beyond 16 blocks of the walls (4.2). Lava is in (the lead reading R5): dispenser lava traps, and
a hand pour from the walls by guards and lookouts (who pours: owner, 2026-12-03). Piston gates and obsidian walls are
allowed at once as well; this document names the raiders' answers to them and points to where they are designed.

### 0.2 What was asked (verbatim)

On 2026-12-02 the owner answered eight merged questions (commits 4eedcd5 and 7057c29: `strategic_buildings.md` 12 and
13, `vanilla_coverage.md` 6, `breaching.md` 13, `docs/HANDOFF.md` history item 17). The defence answer was option (b):
defence allowed "at outposts and towers now, and at the main base only together with an attack tool that counters
each one". 7057c29 left three points open and the lead sent the owner this text (verbatim, the owner saw exactly this):

> 1. **Is the home watchtower a "tower" or part of the main base?** You allowed defence "at outposts and towers now,
>    and at the main base only together with an attack tool that counters each one". The home tower stands inside the
>    walls.
>    - My default is that it counts as a tower. Defence on the tower itself, such as its lookout shooting from the
>      platform, is allowed now without a counter.
>    - Defence on the walls, gates and ground around it is main-base defence, so it needs its counter.
>
> 2. **The tower warning.** You answered "lookout soldier" but said nothing about the warning in the same question. My
>    default stands unless you object: when a tower spots enemies, workers outside come in, guards take that side's
>    gate, and nobody leaves the walls.
>
> 3. **Defenders using lava, and a few other traps.** Your "traps" answer covers pit traps, tripwire traps and
>    dispenser traps, plus the moats you named. These were not in my question, so they stay your call:
>    - defenders pouring lava;
>    - TNT buried under a pressure plate, which would also break the rule that a faction never uses TNT near its own
>      base;
>    - powder snow traps;
>    - piston gates and obsidian-faced gates.
>
>    My default is not allowed for now; they stay listed as proposals.

The owner answered (verbatim, line breaks kept; the third line is wrapped here to fit 120 characters):

> 1 default
> 2 someone has to be there to spot and alert the others of enemies
> 3 there can be a trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a
> distance at the base to bait enemies, but they write in the base anotations where traps are
> Also, everything is subject to more automatic and advanced stuff with in mind of the future tech update

In a separate message the same day the owner added (verbatim): "Lava piston gates and obsidian walls is ok too"

The owner wrote "anotations"; this document keeps that spelling wherever it quotes the phrase.

### 0.3 What each answer settles (the lead readings)

| Answer | The lead reading | What it settles here |
|---|---|---|
| "1 default" | **R1.** The home watchtower counts as a tower. Defence on the tower itself is allowed now with no paired counter; defence on the main base's walls, gates and ground is main-base defence and needs its counter. This closes reading 1 of `strategic_buildings.md` 13 as the owner's decision | a trap counts as tower defence only when all its parts and every cell it hurts are on the tower (its stair, its platform); a trap at the tower's foot is in the yard, so it is main-base defence (3.1) |
| "2 someone has to be there to spot and alert the others of enemies" | **R2.** A tower never warns by itself. A warning starts only when a member who is at the tower (its lookout on the platform; any member standing there counts) sees enemies along a line of sight, and that member alerts the others in a player-like way. The reaction of the default stands (workers outside come in, guards take that side's gate, nobody leaves the walls), but only members the alert reaches react; others learn later, as news. No one at the tower, no warning. The same holds at an outpost | no trap is a sensor. A trap that fires is a signal only to members who see or hear it, and what they learn is news like any other (6.5). Since 2026-12-03 the owner's answer to 11, question 5 adds that no device warns by itself |
| "3 there can be a trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a distance at the base to bait enemies, but they write in the base anotations where traps are" | **R3.** A new role, the trapper, makes traps. Powder snow traps and the other kinds a trapper can make become allowed through it. TNT traps are allowed for the trapper as bait placed at a distance from the base; the lead default for "a distance" was outside the 16 blocks from the walls box of `breaching.md` 6.5 and inside the 64-block home area, so still "at the base" (owner may overrule); since 2026-12-03 it is the owner's decision (11, question 2). Every trap is written into "the base anotations": a trap register the faction keeps at its base, which its own people read | sections 2 to 5 |
| "Also, everything is subject to more automatic and advanced stuff with in mind of the future tech update" | **R4.** A standing principle: every design is built now in a basic player-like vanilla form and leaves room for more automatic and advanced versions from the future tech tree. Nothing vanilla moves behind a tech level | section 7 |
| "Lava piston gates and obsidian walls is ok too" | **R5.** Defenders' lava (a hand pour from a bucket, and lava in traps such as a dispenser that places lava), piston gates (vanilla sticky-piston gates closed from inside) and obsidian walls are allowed under the same defence rule: at outposts and towers now, at the main base only together with an attack tool that counters each one. "Obsidian walls" is read as covering obsidian-faced gates too (a lead default until 2026-12-03; since then the owner's decision, 11, question 4). All player-like: lava collected in buckets from real lava, it flows, burns wood and hurts anyone, the faction's own members included, and is kept off the faction's own wooden buildings and roads; obsidian cast with water on a lava source or mined with a diamond pickaxe; pistons, sticky pistons and redstone from vanilla recipes, the slime balls from slimes or a wandering trader (1.2, 3.5) | lava traps and who pours (3.3 TK6, 3.4); counters for piston gates and obsidian (3.5, 3.6); their designs stay with the apply step in `strategic_buildings.md` and `breaching.md` |

The pairing rule held for traps at a main base until 2026-12-10, when the owner ended it (`no_mercy.md` NM11): a trap
there lands at once. Traps outside a main base's walls are the owner's decision since 2026-12-03 (11, question 1).

### 0.4 What this document adds on its own (each can be refused)

| Addition | Why | Where |
|---|---|---|
| The trapper is a **civilian**, outside the garrison cap; it never pours lava in a fight (guards do) | a maker, as the owner said "can make traps"; a fighter that no cap counts would add a soldier the garrison cap does not see | 2.1, 3.4 |
| **Field traps**: a trap farther than 16 blocks from the walls box is not main-base defence | the same margin as the TNT rule; keeps one boundary for both | 3.1 |
| **Spotting**: members who see trap parts within a short range learn the trap | the only way an enemy learns of a trap before it fires (bar the book), and the same for a player | 5.6 |
| PROPOSED: the register's **book** can be looted | "the base anotations" are a real thing a raider could carry off | 5.1, 5.6 |
| The **trapped chest port**: an NPC taking from a chest counts as an opener while it takes | without it the bait catches players only | 4.5 |
| NPCs **flee a primed TNT** they see or hear, as from a creeper | a player who hears the hiss runs | 4.5 |

Since 2026-12-03 two parts of these rows are the owner's decisions (11): field traps beyond 16 blocks of the walls
(question 1), and that the trapper does not pour lava, so it is not counted as a soldier (question 3). The rest can
still be refused.

### 0.5 What the apply step changed in other files (TP0, done 2026-12-02)

This design step changed no other file; TP0 then made these edits on 2026-12-02. The list stays as the record of what
changed; 12.2 records what the lead fix pass of 2026-12-03 changed in those files after the critic pass.

- `breaching.md` 6.5: the amendment of 4.7. 13: the statuses of the lines on lava buckets (defence side allowed, R5),
  cobweb traps and powder snow traps (allowed through the trapper, R3), tripwire traps with buried TNT (replaced by
  the TNT bait at a distance; TNT under a plate or wire stays out everywhere, TX3), blast-resistant walls and piston
  gates (allowed, R5); a dated note (2026-12-02, second answer) after the existing note, whose "nothing else"
  paragraph it supersedes for these items. 7: a fifth answer, lava from the walls (3.4).
- `strategic_buildings.md` 2.2: the dispenser traps row's "Builds / staffs" becomes "trapper / none"; the moat row's
  "a ring of lava stays the owner's pick" becomes the rule of 3.5; the tripwire alarm row names the trapper as its
  builder. 13: reading 1 is closed by the owner ("1 default"); reading 3 is extended by R3 and R5; the counters
  paragraph gains this document's table (3.6). 5.2: the alert's start follows R2 (that document's own apply step).
- `vanilla_coverage.md`: X9 (lava: guards pour, the trapper fills), X10 and K4 (powder snow: the trapper; the
  precondition of TP2), X11 (dispenser traps and piston gates allowed; TNT cannons stay the owner's pick), B16 and the
  2.22 line "trapped chests (for now)" (used by the TNT bait, with the port of 4.5), 3.7's rows, the 3A defence-side
  row, 5.1's powder snow and trapped chest rows (and the surprise of 1.3), 6.1's powder snow default.
- `ROADMAP.md`: the TNT expert row's "never near its own base" gains the bait exception (4.7); a new Phase 3 row,
  "Trapper and the trap register", with TP0 to TP9.
- `README.md` (roles) and `BALANCE.md` (a "Traps" part) when TP4 lands, not before.

---

## 1. What exists today (read from the code)

### 1.1 The code

| Fact | Where |
|---|---|
| Roles are an enum appended only: saves store the id, network sync uses the ordinal. Fields: id, display name, combatant, ranged, tool (`ToolKind`), affix job. The header says the field medic, TNT expert and rail engineer are not implemented yet. No trapper | `npc/NpcRole.java:7, 11-29` |
| A role's job comes from one switch; soldier roles share `GuardJob` | `work/Jobs.java:10` |
| `ToolKind` has NONE, PICKAXE, AXE, HOE, SHOVEL, SWORD, BOW, ROD, CROSSBOW; `Affix.Job` has MINER to TRADER plus OTHER | `npc/ToolKind.java:16-25`, `logic/Affix.java:29` |
| Hiring: `FactionDirector` lists `Need(role, reason)`s (lost roles, scouts, home defence, carers, smelter, fisherman, miners, cave explorer, enchanter); `Recruitment.planGear` pays for the role's tool from stock or from its materials | `campaign/FactionDirector.java:143-237`, `campaign/Recruitment.java:84, 137, 153` |
| Guards pick up item entities within 2 blocks every 10 ticks; raiders loot only the target's storehouse (`FactionStorage.extract`), never a chest elsewhere | `work/GuardJob.java` (`pickUpLoot`; `raidLoot`'s `FactionStorage.extract` call; cited by method, since another round is editing the file) |
| The path evaluator `GateEvaluator` extends vanilla's `WalkNodeEvaluator`. It adds an edge cost through `getNeighbors` while a pusher is near (`EdgeSense`), and turns closed fence gates into doors through `getPathType`. These are the two hooks a trap sense can use | `npc/NpcPathNavigation.java:84-131` |
| The only path cost an NPC sets on itself is `WATER_BORDER`. Powder snow, trapdoors, plates and wires are read as vanilla reads them | `npc/NpcNavigator.java:449` |
| `NpcNavigator.isDangerous` (fire, lava, magma, cactus, campfires, berry bush, **powder snow**, wither rose, dripstone) is a block-type test. It is used for waypoints and standable cells, `Reach`, cave work and hero landings. It is not part of the path search | `npc/NpcNavigator.java:567, 574, 582`; `combat/Reach.java:124, 144`; `work/CaveWork.java:84, 91`; `hero/HeroNodeEvaluator.java:214`; `hero/HeroTravel.java:598` |
| Knowledge-based avoidance already exists: waypoints shun a pillager outpost or mansion the faction's scouts reported, within 48 (`BaseZones.nearKnownDanger`, `dangerGap`) | `npc/NpcNavigator.java:367-368`; `campaign/BaseZones.java:88-110` |
| The walls box: `BaseZones.half` (`BaseLayout.HALF` = 24 for a settlement; a GameTest base's own `testHalf`); `insideWalls(b, p, margin)` | `campaign/BaseZones.java:19, 28`; `structure/BaseLayout.java:29` |
| Fighters never break a base's planned block, a block with a block entity (a dispenser, a chest), a fluid or a block next to fluid; inside a base's walls box (plus 1) own-side fighters break only `intruderBlocks`; the base's ground below its centre never. Blocks lower than 0.1875 are stepped over like a carpet or a pressure plate | `combat/Reach.java:30-33, 45-82` |
| `BaseState.playerEdits` (repairs leave them alone) and `intruderBlocks` (what hostile players placed) | `campaign/BaseState.java:73, 78` |
| Reports are delivered observations; their kinds are saved by name and appended; map marker kinds follow their order | `campaign/Report.java` (`Kind`) |
| Map marker kinds use the low 4 bits (0 to 9 used: OWN_BASE to WOODLAND_MANSION), STALE is 16; new kinds are appended below 16. `strategic_buildings.md` 6.9 plans ENEMY_POST next | `net/MapPayload.java:20-22`; `client/MapScreen.java:142-159` |
| The map board opens the faction map; only the faction's own players or operators may read it (`allowed`) | `block/WorldMapBoardBlock.java`; `info/BaseInfo.java:45` |
| Sightings of enemies: at home within the witness range of 32; a scout away looks every 40 ticks within 64 and carries what it saw home; lost if it dies | `campaign/EnemySightings.java:20-50` |
| `Logistics.Resource.ARROWS`: the base's arrows are the storehouse's plus those its members carry at home | `campaign/Logistics.java:36-38`; `arrows.md` 3.4 |
| Craft rows exist for planks, sticks, torches, stairs, fences, bread, chests, doors, arrows, the bow and the spyglass. No row for a tripwire hook, a dispenser, a pressure plate, a trapdoor, a trapped chest, a lever or redstone parts | `work/Crafting.java:38-53` |
| Civilians flee a threat (`CivilianFleeGoal`); everyone jumps back from a creeper's fuse (`CreeperEvadeGoal`); NPCs climb out of lava (`LavaEscapeGoal`) | `combat/` |
| No trap code exists. `grep -i trap` finds only trapdoors and one hero word: `DuelStyle.TRAPPER` and the synonym "trapper" in the hero catalogue | `logic/hero/HeroDef.java:875`; `logic/hero/HeroCatalogue.java:1731` |

### 1.2 Vanilla 1.21.1 facts checked, and where

Sources: the decompiled 1.21.1 classes and data that earlier rounds extracted from the NeoForm/NeoForge artifacts
(recipes and tags from `data/minecraft` of version "1.21.1"; NeoForge 21.1.209's `IItemExtension`). Read, not run;
the GameTests of 9.2 run each one that a rule rests on.

| Fact | Checked in |
|---|---|
| Tripwire hook: an iron ingot over a stick over planks (any) makes 2 | `recipe/tripwire_hook.json` |
| String, cobweb, powder snow and a bell have **no** recipe. String goes into 8 recipes (bow, candle, crossbow, fishing rod, lead, loom, scaffolding, white wool) | the recipe folder |
| Dispenser: 7 cobblestone, a bow, 1 redstone. Bow: 3 sticks, 3 string | `recipe/dispenser.json`, `recipe/bow.json` |
| Stone pressure plate: 2 stone (plain stone, which is cobblestone smelted once; not smooth stone, not cobblestone); oak plate: 2 oak planks | `recipe/stone_pressure_plate.json`, `recipe/oak_pressure_plate.json` |
| TNT: 5 gunpowder, 4 sand or red sand | `recipe/tnt.json` |
| Trapped chest: a chest and a tripwire hook, shapeless | `recipe/trapped_chest.json` |
| Oak trapdoor: 6 oak planks make 2; bucket: 3 iron; leather boots: 4 leather; piston: 3 planks, 4 cobblestone, 1 iron, 1 redstone; sticky piston: a slime ball over a piston; slime block: 9 slime balls; redstone torch, repeater, lever, note block, observer: vanilla shapes | the recipe folder |
| A tripwire fires for **any** entity in its cell that does not ignore block triggers (players, mobs, NPCs, heroes, items, arrows). Shears disarm it only when a `Player` breaks it (NeoForge's `SHEARS_DISARM` in `playerWillDestroy`); broken any other way, it powers its hooks once as it goes (`onRemove`), so the trap fires | `TripWireBlock.java:106-112, 135-160` (`onRemove`) |
| A stone plate senses living entities only (`BlockSetType.STONE` is `MOBS`, `LivingEntity`); a wooden plate senses every entity, items and arrows included | `PressurePlateBlock.java:45-48`; `BlockSetType.java` (STONE, POLISHED_BLACKSTONE are MOBS) |
| A dispensed arrow has **no owner** and `pickup = ALLOWED`; power 1.1, spread 6. An arrow's damage is its speed times its base damage (2.0), rounded up: about 3 points at short range | `ArrowItem.java:22-26`; `ProjectileItem.java:34-35`; `AbstractArrow.java:65, 351` |
| A dispenser places a lava, water or powder snow bucket's contents and keeps the empty bucket; an empty bucket in a dispenser picks up the fluid source or powder snow in front. With nothing in front that a bucket can take (air, or only a flowing cell), it throws the empty bucket out as an item | `DispenseItemBehavior.java:236-268` |
| A dispenser primes TNT with no owner; TNT primed by redstone (`onPlace`, `neighborChanged`) has no owner either. TNT placed where a signal already reaches it primes at once (`onPlace`). Fuse 80 ticks, power 4 | `DispenseItemBehavior.java:321`; `TntBlock.java:48-94`; `PrimedTnt.java:30, 116` |
| A trapped chest's signal is its count of openers, and only a `Player` with the chest's menu open counts. On a change it updates its neighbours and the block below, and gives direct power to the block below, so TNT beside it, or under the block it stands on, is primed when someone opens it | `TrappedChestBlock.java:46-52`; `TrappedChestBlockEntity.java`; `ChestBlockEntity.java:30-50, 125-134` |
| Powder snow: no collision for an entity unless it can walk on it; leather boots let one walk on it (NeoForge default `canWalkOnPowderedSnow` = `LEATHER_BOOTS`), and so does the tag `powder_snow_walkable_mobs` (rabbit, endermite, silverfish, fox). An entity that has fallen more than 2.5 blocks lands on it | `PowderSnowBlock.java:104-136`; `IItemExtension.java:710-712`; `tags/entity_type/powder_snow_walkable_mobs.json` |
| Freezing: 140 ticks in powder snow to freeze fully, then 1 damage every 40 ticks; no freezing while wearing **any** piece in `freeze_immune_wearables` (leather helmet, chestplate, leggings, boots, horse armour). Climbing out of powder snow needs the boots. A burning entity in it puts its fire out; it melts the block only if it is a `Player` or the `mobGriefing` rule is on | `Entity.java:144, 2387`; `LivingEntity.java:2331, 2760-2775, 3601-3612`; `tags/item/freeze_immune_wearables.json`; `PowderSnowBlock.java:84-90` |
| A cobweb has no collision and slows anyone in it to a quarter (`makeStuckInBlock(0.25, 0.05, 0.25)`); hardness 4, and only a sword or shears (speed 15) drop anything: shears or Silk Touch drop the web, a sword drops string | `WebBlock.java:27-32`; `Blocks.java` (cobweb); `loot_table/blocks/cobweb.json` |
| Path types: the powder snow cell itself is `POWDER_SNOW` (malus -1, never entered); the open cell above it is `DANGER_POWDER_SNOW` (malus 0); a trapdoor is `TRAPDOOR` and the cell above one is `DANGER_TRAPDOOR` (malus 0); plates, wires and cobwebs have no path type of their own | `PathType.java:8-29`; `WalkNodeEvaluator.java:226-262, 376-402, 447-463, 510-513` |
| A carpet needs a non-air block under it, so no carpet covers a pit | `CarpetBlock.java:42-44` |
| A fluid source with open room below flows down only; it spreads to its sides only with 3 or more source neighbours. The foot of a falling column counts as 8, and lava drops 2 a cell in the Overworld (1 in the Nether), so lava falling onto flat ground spreads 6, 4, 2: up to 3 cells from the column (read, not run) | `FlowingFluid.java:118-140`, `158` (`getNewLiquid`); `LavaFluid.java` (`getDropOff`) |
| Obsidian: hardness 50, blast resistance 1200, needs a diamond pickaxe. A plain diamond pickaxe (speed 8) takes 50 x 1.5 / 8 = 9.4 s a block by vanilla's breaking formula | `Blocks.java:1320-1328` |
| Lava sets fires: on a random tick (with `doFireTick` on) it lights an air cell up to 2 up and 2 across that touches something flammable, or the top of a flammable block 1 across | `LavaFluid.java` (`randomTick`) |
| Lava meeting water: a lava source becomes obsidian, a flowing lava cell cobblestone | `LiquidBlock.java:159-181` (`shouldSpreadLiquid`) |
| An explosion is sent to players within 64. Its rays start at 0.7 to 1.3 times its power (TNT: at most 5.2) and lose 0.225 a 0.3-block step in air, so TNT breaks blocks at most about 7 away in open air (stone stops it within about 5); it hurts entities within twice its power (8) | `ServerLevel.java:1158-1162`; `Explosion.java` |
| A tripwire hook clicks at volume 0.4: heard within 16 | `TripWireHookBlock.java:195-204` |
| A bell rings from a redstone signal, a projectile hit, a hand or a wind charge's burst. Only an explosion that triggers blocks rings it, so a TNT or creeper blast never does (it can break the bell) | `BellBlock.java:73-77, 85-89, 92-101, 224-226`; `Explosion.java` (`canTriggerBlocks`) |
| A cauldron under falling snow fills with powder snow (a 0.1 chance at each snowfall check); a bucket takes it only when full | `CauldronBlock.java:17, 33-48` |
| A wandering trader may offer one slime ball for 4 emeralds, at most 5 times | `VillagerTrades.java:667` |
| Fishing junk includes string, a tripwire hook and leather boots | `loot_table/gameplay/fishing/junk.json` |
| A trapped chest's texture differs from a plain chest's in 28 pixels: red marks along the lid's edge | `textures/entity/chest/trapped.png` against `normal.png` |
| A chunk section can say cheaply whether it may hold a block of a kind (`LevelChunkSection.maybeHas`) | `LevelChunkSection.java:172` |

### 1.3 Surprises (code facts the apply step must know)

1. **NPCs may walk onto a flush powder snow trench** (read, not run; read again 2026-12-03 in the lead fix pass).
   What NPC paths do today, by the 1.21.1 code:
   - *Powder snow at walking height is never entered.* Its path type is `POWDER_SNOW`, malus -1 (`PathType.java:9`;
     `WalkNodeEvaluator.getPathTypeFromState`, 512-513), and `findAcceptedNode` (226-262) refuses it without trying
     to step on top (the test at 249).
   - *A trench flush with the ground is crossed.* The open cell above it reads `DANGER_POWDER_SNOW`, malus 0
     (`getPathTypeStatic`, 447-463, the case at 458; `PathType.java:10`). The search reads collision with no entity
     (`BlockBehaviour.java:651-653`, `CollisionContext.empty()`), so the powder snow has no shape
     (`PowderSnowBlock.getCollisionShape`, 105-122) and the floor counts as one block lower (`getFloorLevel`,
     215-219): a drop the jump check allows (230). The cell is accepted at no extra cost, and the walker sinks.
   - *The mod adds nothing.* The only malus an NPC sets is `WATER_BORDER` (`npc/NpcNavigator.java:449`).
     `GateEvaluator` (`npc/NpcPathNavigation.java:84-131`) changes only fence gates, plus the EdgeSense cost while a
     pusher is near, where powder snow counts only as the floor of a lethal drop (`logic/combat/EdgeSafety.java:87-93`).
     `HeroNodeEvaluator` walks the same way, and its leaps never land on powder snow
     (`hero/HeroNodeEvaluator.java:212-215`; `logic/hero/HeroLinks.java:278-281`). Only `NpcNavigator.isDangerous`
     (582-586) refuses powder snow, and it picks waypoints and standing cells (`isSafeStandingSpot`, 562-579), not
     path steps.

   So a mob or an NPC paths across a flush trench and sinks, as an unwary player would. Wolves, goats and sniffers
   are the exception: they give that cell a malus of -1 and refuse it (`Wolf.java`, `Goat.java`, `Sniffer.java`
   constructors; read, not run). GameTest
   `trapPowderSnowUnknownNpcSinks` (9.2) settles it before TP5 is built. The designed rule (PROPOSED, TP2, 5.4): an NPC
   avoids powder snow only when its faction knows the cell (`TrapSense`: its own register, or a member's report of
   what it saw), never by the block; an enemy avoids only what its people saw. `vanilla_coverage.md` A4, X10, L10 and
   5.1 state the same facts and rule since 2026-12-03.
2. **Trap parts with block entities cannot be broken by fighters** (`Reach.mayBreak` refuses block entities and blocks
   next to a fluid). So a raider can never break a dispenser or a trapped chest, nor a block beside a lava trap. The
   counters of 3.6 are chosen with that in mind; a "break the dispenser" counter would need an exception.
3. **Planned blocks are never broken by their own side's fighters**; an enemy's fighters break them at player speed
   (`no_mercy.md` NM12). A trap still stays out of a base's plan index, since repairs would refill its cells (item 5).
   Traps live in the register only (5.2).
4. **The word "trapper" is taken** by a hero duel style (`DuelStyle.TRAPPER`). As with the lookout role and the hero
   talent `LOOKOUT`, the two stay apart: the role is `NpcRole.TRAPPER`, the style keeps its name.
5. **Repairs refill planned cells.** The director's repair scan queues every damaged block of a base's structure
   records unless a member player edited it (`FactionDirector.java:720-745`, `event/FCEvents.java:170-232`), and the
   builders put it back. A pit dug through a planned floor would be filled in. So a trap uses unplanned cells only
   (3.1).
6. **Trapped chests are "not for factions" today** (`vanilla_coverage.md` B16 and the 2.22 list). The bait changes that
   (0.5).
7. **New map marker kinds need colours.** `MapScreen` picks a colour with `COLORS[min(kind, COLORS.length - 1)]`
   (`client/MapScreen.java:22, 143`), so a kind past the array's end silently takes the last colour.
8. **A burning NPC melts powder snow only while `mobGriefing` is on; a burning player always does** (1.2). The rule is
   on by default. PROPOSED (TP5): an NPC melts it as a player does, so the trench treats both alike with the rule off.

### 1.4 Not checked (the GameTests of 9.2 or the apply step must settle these)

- The pit's circuit: hooks powering their posts and the trapdoors beside them, and string strung over a trapdoor lid.
- Read but not run: a hanging lava source flowing only down, a falling column spreading up to 3 cells, how far lava
  lights fires, and water on lava making obsidian or cobblestone (1.2); `trapLavaHandPour` (9.2) settles the first two.
- Read but not run: NPCs crossing a flush powder snow trench (1.3, item 1), and TNT under the block below a trapped
  chest being primed when the chest opens (1.2).
- Read but not run: an arrow or an item resting in a wire's cell holding the wire powered, so the trap does not fire
  again until it is cleared (TK2).
- Whether a base's yard floor and gateway floors are planned blocks (which decides how much of the main base 3.1's
  "unplanned cells only" leaves for traps).

---

## 2. The trapper role

### 2.1 The role

| Point | Rule |
|---|---|
| Enum | `NpcRole.TRAPPER("trapper", "Trapper", false, false, ToolKind.SHOVEL, Affix.Job.OTHER)`, appended after whatever role lands before it (`LOOKOUT`, `TNT_EXPERT`), so saved ids and ordinals stay valid |
| Kind | **a civilian** (owner, 2026-12-03, 11, question 3: it does not pour lava, so it is not counted as a soldier; the rest of this row is PROPOSED): not a combatant, not in the garrison cap of 12 nor the ranged share, never drafted, never sent on a raid. When an alarm or an alert reaches it, it comes inside as other workers do (`strategic_buildings.md` 5.2); it flees a threat it sees (`CivilianFleeGoal`) and goes back to work when that ends. It does not fight from its traps and does not pour lava (3.4) |
| Job | `TrapperJob` in `Jobs.create` (2.6) |
| Counted | by the roll call as every member; a rival's recon counts it as a worker, as it counts a builder |

### 2.2 How a faction gets one (lead default, owner may overrule; numbers PROPOSED)

A base's director adds `Need(TRAPPER, "a trapper for the approaches")` when all hold:

- the base has no living trapper (`trapper.perBase`, 1);
- the base has at least `trapper.population` (14) people, the same bar as the trader's;
- the faction has a reason: it knows an enemy settlement (a delivered `ENEMY_BASE` report), or it was raided or struck
  (`FactionState.struckBy`), or it holds a standing outpost;
- `war.traps` is true (8).

The hire is paid as any recruit's (`Recruitment.planGear`): its tool is a shovel. With no recruit affordable, the
director may retrain an idle extra worker (`retrainIdleWorker`, as for other roles). A cautious leader wants one
sooner: a new `LeaderBiases` knob moves `trapper.population` by up to 4 either way (neutral is 14), PROPOSED.

### 2.3 Limits

- One trapper per base. A post has none of its own: the home trapper builds and keeps the post's traps on far trips.
- At most `trapper.maxTraps` (12) entries per base in the states PLANNED, ARMED and FIRED, of which at most
  `trapper.maxBait` (2) TNT bait traps, and at most `trapper.maxLava` (2) lava traps.
- Trap arrows: at most `trapper.trapArrows` (64) in all of a base's dispensers (6.6).

### 2.4 Gear and materials

- **Worn and carried:** a shovel (its tool), a stone or iron pickaxe, shears (when the storehouse has them; needed to
  take up its own wires and to cut webs), two buckets (powder snow, lava, water), food. A water bucket rides with any
  lava trip, to plug or cast where lava runs wrong.
- **Materials, from the storehouse first:** planks and sticks (woodcutters), cobblestone (miners) and stone for plates
  (the smelter smelts cobblestone to stone), iron (miners), string (spiders killed by guards at night, though spiders
  spawn only near a player, `vanilla_coverage.md` G4; a cobweb cut with a sword drops string; fishing junk, 1.2),
  redstone (miners at depth), arrows (the base's stock, 6.6), TNT (the TNT expert's stock, 4.3), chests (crafted
  today). Leather for raiders' boots comes from the butcher's cows (6.2).
- **Gathered by the trapper:** powder snow with a bucket, only where its faction's people saw it (snowy slopes and
  groves on a scout's path), and lava with a bucket, only from lava its people saw (a miner's plugged lava, a surface
  pool a scout passed). PROPOSED: these two sightings become small knowledge lists (`knownPowderSnow`, `knownLava`),
  filed as other sightings are. A cauldron left out where snow falls also fills with powder snow (vanilla: a 0.1
  chance at each snowfall check; a bucket takes it only when the cauldron is full, 1.2).
- **Crafted** at the workshop table, with vanilla recipes (new rows in `Crafting`, 1.2): tripwire hooks, trapdoors,
  pressure plates, dispensers (the bow from stock or crafted), trapped chests, levers and repeaters where a template
  needs them. The trapper crafts its own parts; the blacksmith keeps its orders.

### 2.5 Workplace and station

No workplace claim (`Workplaces` is unchanged). Its station is the storehouse and the workshop table at home. Its
"work list" is the base's **trap plan**: the PLANNED and ARMED entries of the register (5.2). It writes and reads the
register at the station.

### 2.6 Its day (`TrapperJob`)

Day shift, as other workers (`Job.dayShiftPlan`; home by night, `remoteAtNight`):

1. **Morning round.** It walks to every ARMED or FIRED trap of its base that it has not inspected for
   `trapper.inspectTicks` (24000, a day), nearest first: it looks at the parts (are they there, is the wire armed, is
   the dispenser's stock above half), picks up spent arrows lying within 4 (arrows.md 2.4, touch), refills and resets.
   What it finds it writes at the station on its way back (5.5).
2. **Plan.** With room under the caps and nothing to repair, it picks the next site with `TrapRules.site` (pure, 3.1):
   the kind the base lacks most for its sides (a pit or a wire on the side an enemy came from, `struckBy` and the raid
   memories; powder snow only near known powder snow; bait only when the base has a TNT expert, 4.3). It writes the
   entry as PLANNED at the station before it leaves (5.3); a bait is armed only once the expert's stock is above
   `war.tntStock` (4.3).
3. **Gather and craft.** It takes what the storehouse has, crafts parts at the workshop, and walks out for powder snow
   or lava when needed (a far trip planned with `Whereabouts`, as a miner's; never at night).
4. **Build.** At the site it digs and places within a player's reach (4.5 blocks), at player speed (`BlockWork`
   breaking times, one placement per swing), standing outside the cells it opens. It builds only the planned cells;
   a site that proves unbuildable (water, a tree, a claim) is left and the entry is dropped when it reports.
5. **Report.** At the station it marks the entry ARMED, with its contents.

It never works on a trap while an enemy is in its sight, never while an alarm or an alert that reached it is running
(`strategic_buildings.md` 5.2), and never at a site its faction's knowledge marks as dangerous (`nearKnownDanger`).

### 2.7 Player-like rules for the trapper

- It walks; it never teleports except the stuck recovery every NPC has.
- It digs with a shovel or pickaxe at vanilla speed, places one block a swing, fills and pours buckets as a player
  does, and its tools wear.
- It knows only its own register and what its people saw; it never reads where an enemy's traps are from the world.
- Its traps are vanilla blocks; what they do is vanilla's, for every victim.

### 2.8 Levels and affixes

It levels as workers do. PROPOSED affix **Light Step**: its own traps never fire under it (it steps round its own
plates and wires, which any NPC who knows them does anyway), and it builds a trap a fifth faster.

---

## 3. The trap catalogue

### 3.1 Where a trap may stand

Four zones (the field line at 16 blocks: owner, 2026-12-03, 11, question 1; the gaps below stay PROPOSED):

| Zone | Where | Rule |
|---|---|---|
| **Main base** | inside the walls box or within `trapper.mainBaseMargin` (16, the same as `war.tntHomeMargin`) of it: `BaseZones.insideWalls(b, p, 16)`, 40 blocks from the centre of a standard settlement | allowed now, as in every zone (owner, 2026-12-10; `no_mercy.md` NM11); no TNT trap here (TK7, TX3) |
| **The home tower** | on the tower's stair and platform, every part and every cell it hurts | tower defence (R1): allowed now |
| **Outposts and their towers** | inside a post's record box | allowed now |
| **Field** | anywhere else: the home area beyond the main base (40 to 64 from the centre), roads to work sites, far approaches | allowed now; the only zone for TNT traps (TK7, TX3; 4.2) |

Wherever it stands, a trap never sits on a work site or within `trapper.workSiteGap` (8) of one (mines, tree plots,
farms, pens, fisheries, caves), never on a gate lane (the 5-wide strip from a gate straight out to the home area's edge)
unless it leaves a free cell for its own people (3.3), and a lethal trap (lava, bait, the drop pit TX2) never on a lane
at all. It uses no cell of any base's plan (`BaseState.planIndex`): repairs would refill a planned cell (1.3, item 5).
No trap stands within `trapper.baitGap` (8) of a village, since villagers read no register (PROPOSED since 2026-12-10:
the people rule `no_mercy.md` NM11 keeps; measured Chebyshev from the trap's nearest cell to the nearest bed or bell of
the village; checked by `TrapRulesTest`, 9.1, and by `no_mercy.md` NM-T10's campaign check, where no villager dies in a
registered trap).

Why 16: the TNT rule of `breaching.md` 6.5 already draws the line between "at its own base" and "away" at 16 blocks
from the walls box. One line for both keeps the bait (4) and the field traps simple. The home area (64,
`campaign.homeAreaRadius`) is where members at home see what happens, so field traps up to 64 are in sight of home.

### 3.2 The pairing rule and the combination check (ended 2026-12-10)

Both ended on 2026-12-10. The owner's answer to `no_mercy.md` LC1 ends the pairing: a trap or a defence at a main base
lands at once, built with what the faction has (NM11). The combination check and its rules (lava only within 3 of a
gate, no full obsidian ring, no powder snow across every lane until raiders carry boots) are struck (NM8, NM11). Each
kind still names the raiders' answer to it (3.6), attack-side work the lead orders (NM14).

### 3.3 The kinds

Codes are stable: TK1 to TK7 are in, and TX2 and TX3 since 2026-12-10 (`no_mercy.md` NM15); TX1 is out. Every "who it
hurts" means anyone in that place, of any faction or none: players, NPCs, heroes, mobs.

**TK1. Covered pit.**
- *Materials and recipes:* 6 oak trapdoors for a 3-wide, 2-long lid (18 planks), 2 tripwire hooks (1 iron, 1 stick,
  1 plank for 2), 3 string, 2 cobblestone posts, a little redstone where the template needs it.
- *Build:* dig a 3 x 2 hole `trapper.pitDepth` (4) deep with a shovel or pickaxe from the rim (24 blocks); hang closed
  trapdoors on the rim so that they lie as a floor; set the posts at the far row's ends, the hooks on them facing each
  other, the string between, and wire the hooks to the trapdoors. A walker across the far row powers the trapdoors,
  they open, it falls; when the wire clears they close over it. The template fixes the circuit; a GameTest proves it
  (9.2). Lead default; a pit with no lid is no trap (any eye and any path sees it).
- *Who it hurts:* anyone who walks over the lid and touches the wire (the wire fires for any entity, 1.2).
- *What an observer sees:* a strip of trapdoors in the path, two hooks on posts, a string near the ground. Spotting
  (5.6) picks up the hooks and the string; a closed trapdoor floor alone is not "seen" as a trap.
- *Re-arming and upkeep:* the lid closes again by itself; the trapper empties the pit (a fallen player or NPC climbs
  or digs out) and fixes a broken wire.
- *Lethal:* no. A 4-deep fall does 1 point (fall distance minus 3). It holds the victim under the archers; a player or
  an NPC digs or pillars out (NPCs already do, stuck recovery).
- *Where:* every zone; on a gate lane it leaves one free cell (own people step round through it, 5.4).
- *Raiders' answer:* shears on the wire, and a known pit is walked round (5.4). Two parts: T8's port
  (`vanilla_coverage.md`, wave 2B) makes an NPC's shears disarm a wire as a player's do (a disarmed wire never opens
  the lid); TP3 adds the behaviour: a party takes shears when its faction knows a wire at the target, and a raider
  that knows a wire on its path walks to it and breaks it with shears in hand.

**TK2. Tripwire dispenser trap (arrows).**
- *Materials and recipes:* 2 hooks, 1 to 5 string, 2 dispensers (each 7 cobblestone, a bow, 1 redstone), redstone to
  link them, `trapper.dispenserArrows` (16) arrows per dispenser from the base's stock.
- *Build:* string across a lane at ground level between two posts; the dispensers in blocks beside the lane facing
  across it at body height, wired from the hooks.
- *Who it hurts:* whoever stands in a dispenser's line when the wire is touched by anyone (an arrow or an item on the
  wire fires it too).
- *What an observer sees:* the string, the hooks, the dispensers' faces; the hook's click and the shots are heard.
- *Re-arming and upkeep:* fires again at each touch while it has arrows. Spent arrows lie in the ground with pickup
  allowed (1.2): anyone who walks over them takes them (arrows.md 2.4), raiders too. An arrow or an item that comes to
  rest in the wire's cell keeps the wire powered, so the trap does not fire again until it is cleared (read, not run;
  1.4); the trapper clears it on its round. The trapper refills to 16.
- *Lethal:* not alone (a dispensed arrow does about 3 points, 1.2); with the archers, yes.
- *Where:* every zone.
- *Raiders' answer:* shears on the wire, as TK1 (T8's port in wave 2B and TP3's raiders who disarm a known
  wire). A raider cannot break the dispenser (`Reach`, 1.3).

**TK3. Pressure-plate dispenser trap.**
- *Materials and recipes:* as TK2, with a stone pressure plate (2 stone) in place of the wire. A stone plate,
  never a wooden one: a stone plate fires for living things only, so dropped items and the trap's own arrows never
  set it off (1.2). Lead default.
- *Build:* the plate on the lane's middle cell, the dispensers as in TK2, wired from the plate.
- *Who it hurts:* whoever stands in line when a living thing steps on the plate.
- *What an observer sees:* a plate in the path (plain to see up close), the dispensers' faces.
- *Re-arming and upkeep:* as TK2.
- *Lethal:* as TK2.
- *Where:* every zone.
- *Raiders' answer:* a spotted plate is stepped round (5.4) or broken by a raider (a plate has no block entity,
  so `Reach.mayBreak` lets an enemy break one that is not a planned block). Both arrive with spotting (TP3).

**TK4. Powder snow trench.**
- *Materials and recipes:* powder snow, which has no recipe: picked up with an empty bucket from natural powder snow,
  one bucket a block (1.2); 2 buckets carried, so 6 blocks take three trips' worth of filling.
- *Build:* dig a trench across a lane, 1 wide and `trapper.powderDepth` (2) deep, flush with the ground, and fill
  each cell from a bucket. Needs TP2 first (the knowledge rule for powder snow).
- *Who it hurts:* anyone without leather boots sinks; anyone without a leather piece freezes after 7 s and then loses
  1 point every 2 s; slowed, and unable to climb out without boots (1.2). Rabbits, foxes, endermites and silverfish
  walk on it. A burning player melts the cell it is in; a burning mob or NPC does only while `mobGriefing` is on (1.3,
  item 8).
- *What an observer sees:* snow. Up close a player can tell powder snow from snow; spotting reads it at 4 (5.6).
- *Re-arming and upkeep:* none while it stays; the trapper refills a melted or emptied cell.
- *Lethal:* slowly, if the victim cannot dig out. Not a quick kill.
- *Where:* every zone.
- *Raiders' answer:* leather boots worn by raiders whose faction knows the trench (PROPOSED, TP5: the party takes a pair
  each when its faction knows powder snow at the target; the blacksmith crafts them from 4 leather). An empty bucket
  picks a cell up too.

**TK5. Cobweb screen.**
- *Materials and recipes:* cobwebs, which have no recipe: cut with shears in mineshafts and lairs (T8's cave workers,
  wave 1D; `vanilla_coverage.md` T8).
- *Build:* 1 to 3 webs in a gateway or a narrow lane, never where its own people pass without a free cell.
- *Who it hurts:* anyone who walks in is slowed to a quarter; it does no damage. Paths have no cost for webs (1.2), so
  an NPC walks in as an unwary player does.
- *What an observer sees:* a web, plainly.
- *Re-arming and upkeep:* the trapper replaces a cut web.
- *Lethal:* no.
- *Where:* every zone.
- *Raiders' answer:* a sword or shears cut a web in a moment (hardness 4; PROPOSED, TP5: a fighter slowed by a
  web cuts it, as T8's cave workers cut them).

**TK6. Dispenser lava trap (R5).**
- *Materials and recipes:* a dispenser, a lava bucket (a bucket filled at lava its people saw), a trigger (a wire as
  TK2 or a stone plate as TK3), stone or cobblestone round the outlet.
- *Build:* the dispenser faces the lane, its outlet cell and the 3 cells round it of stone, nothing that burns within
  `trapper.lavaWoodGap` (6): no planks, logs, leaves, wool, grass or the faction's own wooden buildings and roads.
  The first trigger places a lava source in front and keeps the empty bucket; the next picks the lava back up (1.2),
  so every second trigger takes the lava away. If the lava in front is gone when the empty bucket fires, the dispenser
  throws the bucket out (1.2) and the trap is spent until the trapper resets it. Why 6: the flow reaches 3 cells, and
  lava lights fires up to 2 cells from itself next to whatever burns (1.2).
- *Who it hurts:* anyone in the lava or in its flow, the faction's own members included; it burns what it touches.
- *What an observer sees:* a dispenser face, its trigger; once fired, bright lava.
- *Re-arming and upkeep:* the trapper resets it on its round (lava back in the bucket, the bucket in the dispenser),
  and refills it if it was picked up.
- *Lethal:* often.
- *Where:* every zone, with nothing that burns within 6; a main-base outlet beside a gate needs a gate that does not
  burn (today's oak doors fail: a gatehouse with iron doors or a piston gate, `strategic_buildings.md` 2.3, ST8).
- *Raiders' answer:* the TNT breach (Phase 2; `breaching.md` 6.1 plans one when a gate cannot be passed, and 6.2 picks a
  dry wall cell at least 6 from every gate), and PROPOSED raiders' water buckets: a party whose faction knows lava at
  the target takes one each and pours on lava in its way (water on a source makes obsidian, on a flow cobblestone), as a
  player does.

**TK7. TNT bait.** Section 4. Field zone only.

**TX1. Suffocation trap: out** (lead default; shown to the owner on 2026-12-03 and not overruled). Sand or gravel
dropped on a head, or a piston pushing a block into one, kills. Out on scope: `vanilla_coverage.md` X12 does not plan
falling blocks.

**TX2. Drop trap: in** (since 2026-12-10; `no_mercy.md` NM15, the lead's reading of the owner's "traps with what they
have"). TK1 dug to `trapper.dropDepth` (24, PROPOSED: fall damage is the fall minus 3, so 21 points, more than a full
20; measured by `trapDropPitKills`). Lethal, so never on a lane, never within 8 of a work site, a path its own members
walk daily (4.2) or a village (3.1), and written in the register from PLANNED so its own NPCs walk round it (5.4). The 8
from a path is `trapper.baitGap` reused (PROPOSED; Chebyshev from the pit's nearest cell to the path): a member or a
villager who strays a few steps off its way stays clear. Unlike the bait it keeps no gap from buildings, which the bait
keeps for its blast (4.2, 1.2): a pit hurts only whoever steps into it. Every zone. On the standard layout these gaps
leave TX2 few sites, if any, inside the walls (an estimate, not yet counted: the road's gap alone covers 19 of the 47
rows, `structure/BaseLayout.java:104-107`, and the gaps of the pen and the farm (work sites) and of the paths to the
doors of the houses, the station, the storage and the workshop cover most of the rest, :134-186, :214-251, :305-311), so
at a main base it stands mostly in the 16-block margin round the walls. `TrapRulesTest` counts its sites by zone (9.1).

**TX3. TNT under a stone plate or a wire: in where a bait may stand** (since 2026-12-10; `no_mercy.md` NM15): the field
band of 4.2 only, with its gaps (8 from lanes, roads, daily paths, work sites, buildings, villages and planned blocks;
12 from another bait or mine), written in the register from PLANNED with the bait's 8-cell path cost (5.4). TNT primed
by a plate or a wire has no owner, so a kill credits nobody, as the bait's (4.5). The tech update's land mine (7) stays
a separate item that waits for the owner's word.

**Kept elsewhere.** The tripwire alarm (`strategic_buildings.md` 2.2, a wire to a post's bell or note block, "later,
posts only") is a trap whose job is to be heard: when it lands, the trapper builds it. The post's staff within 32 hear
the ring and look that way; a warning starts only if they then see enemies (R2, `strategic_buildings.md` 5.2), and home
learns only from a signal lit on sight. No wire runs to the home bell (`strategic_buildings.md` 2.2 and 5.2). That a
wire rings only a post's bell, and that the staff warn only on seeing enemies, is the owner's decision since 2026-12-03
(11, question 5); the 32, the note block and the look that way are PROPOSED. Fire-charge dispensers
(`strategic_buildings.md` 2.2, "arrows or fire") wait for blaze powder (3E). A magma floor (`vanilla_coverage.md` U8) is
not lava; whether answer 1 covers it is `no_mercy.md` LC33.

**The catalogue at a glance**

| Code | Kind | Trigger | Lethal | Raiders' answer | Counter status | Needs first |
|---|---|---|---|---|---|---|
| TK1 | covered pit | wire | no (1 point, holds) | shears on the wire; known pits walked round | port settled (T8, 2B); raiders' disarming PROPOSED (TP3); path cost TP2 | T8, TP3 |
| TK2 | wire dispenser (arrows) | wire | no alone | shears on the wire | port settled (T8, 2B); raiders' disarming PROPOSED (TP3) | T8, TP3 |
| TK3 | plate dispenser (arrows) | stone plate | no alone | step round or break a spotted plate | PROPOSED (TP3) | TP3 |
| TK4 | powder snow trench | none (it is the ground) | slowly | leather boots for raiders who know | PROPOSED (TP5) | TP2, TP5 |
| TK5 | cobweb screen | none | no | swords and shears cut webs | PROPOSED (TP5) | T8 (webs) |
| TK6 | dispenser lava | wire or plate | often | TNT breach bypass; water buckets | settled bypass (Phase 2); water PROPOSED | TP7 |
| TK7 | TNT bait | trapped chest | yes | none needed: never at a main base | — | TP6 |
| TX2 | drop pit | wire | yes | spotting the hooks and walking round | PROPOSED (TP3) | TP3, TP4 |
| TX3 | plate or wire mine | plate or wire | yes | spotting the plate or wire, shears on a wire | PROPOSED (TP3) | TP3, TP6 |

### 3.4 Lava by hand: who pours (owner, 2026-12-03; 11, question 3)

**The guards pour; the trapper fills** (who pours is the owner's decision; the checks and numbers below stay
PROPOSED). A guard posted on a wall walk or in a gatehouse over the attacked side, and a
tower's or post's lookout on its platform, takes one lava bucket (`trapper.guardLavaBuckets`, 1 per pour post, at
most 2 a base) from the storehouse when the alarm or the alert reaches it, as guards take water buckets
(`breaching.md` 7, answer 2).

*How it pours, as a player would.* The pourer stands at the outer edge of the wall walk (or of the platform rim) and
places the lava source in the open cell just beyond the wall's outer face, at the height where it stands, within its
reach (4.5 blocks, a player's block reach). The source hangs there: with open air below, vanilla lava flows straight
down and does not spread to the sides, so nothing reaches the walk (`FlowingFluid.spread`: a source with room below
spreads sideways only with 3 source neighbours). The falling lava lands at the wall's foot and spreads up to 3 cells
from it on flat ground in the Overworld (the foot of a falling column counts as 8 and `LavaFluid.getDropOff` is 2, so
6, 4, 2; read, not run, 9.2). The pourer picks the source back up from where it stands, after
`trapper.lavaPourTicks` (200) or when the enemies leave; the flow then drains.

*When it pours.* The checks are about the cells at the foot, where the lava lands and spreads: at least
an enemy fighter within 4 of the foot of the column, none of its own people within 6 of it, and nothing that burns
within `trapper.lavaWoodGap` (6) of the column or the foot (so never from a wooden wall or palisade). Never inside its
own walls (`vanilla_coverage.md` X9). A player defender may do all of this; a player raider meets all of it. The pourers
are soldiers inside the garrison cap (lookouts are, by `strategic_buildings.md` 5.1), so lava adds no fighter to a base.
The trapper keeps the lava buckets filled. A pour post needs a wall walk or a gatehouse (built at once since 2026-12-10,
`no_mercy.md` NM11); the gate-only rule is struck (NM8).

*Where it can happen today.* The burn check decides it. No default platform passes: the tower's floor is planks, and
a post's platform holds a campfire on a hay bale and a wooden sign. Today's gates are oak doors, so a main-base pour
needs a gatehouse with iron doors or a piston gate. The home tower's foot is inside the walls, so its lookout never
pours (`strategic_buildings.md` 2.3).

TP0 put the pour in `strategic_buildings.md` 2.3 (with the gatehouse and wall walk rows of 2.2 and the lookout's
platform of 5.1), in `breaching.md` 7 (answer 5, lava from the walls) and in `breaching.md` 13 (the lava line's
status).

### 3.5 Piston gates, obsidian, lava moats (pointers)

- **Piston gates** (R5): a sticky-piston gate closed from inside by a lever, built by the builder from a template
  (`strategic_buildings.md` 2.2's gatehouse row and 2.3; task ST8). Slime balls come from slimes or a wandering trader
  (one for 4 emeralds, at most 5 times, 1.2), and both appear only near a player (`vanilla_coverage.md` G4, D7), so a
  base far from every player has none and gets iron doors instead (`strategic_buildings.md` 2.3); pistons, redstone
  and slime blocks from vanilla recipes (1.2). Raiders' answer: the TNT breach, settled (a gate the
  path search cannot pass makes the council plan a breach, `breaching.md` 6.1).
- **Obsidian-faced gates** (R5, the lead reading of "obsidian walls"; the owner's decision since 2026-12-03, 11,
  question 4): obsidian is cast by a miner with water on lava
  or mined with a diamond pickaxe (`vanilla_coverage.md` L9, U11, wave 3E; task ST9). Raiders' answer: the TNT
  breach, settled: it goes through the wall beside the gate (at least 6 from it, `breaching.md` 6.2).
- **Obsidian walls round the whole ring**: the TNT breach never picks obsidian, so the raiders' answer is a new one:
  PROPOSED, the **pickaxe breach**: a breacher with a diamond pickaxe mines one wall block at player speed (9.4 s an
  obsidian block, 1.2) under its party's cover. It needs `Reach.mayBreak` to open a hostile base's planned blocks
  (`no_mercy.md` NM12). A full ring is allowed at a main base at once since 2026-12-10 (owner; NM11 ends question 4's
  wait); the pickaxe breach comes forward (TP8, `no_mercy.md` NM-T11, part b).
- **A moat of lava** (lead reading of R5's "lava"): allowed at outposts and towers now; allowed at a main base too since
  2026-12-10 (`no_mercy.md` NM8, NM11); raiders' water buckets (TP7) answer it.

### 3.6 Raiders' answers, in one table (no longer gates since 2026-12-10: `no_mercy.md` NM11)

| Defence | Counter | Status | Lands with |
|---|---|---|---|
| TK1 covered pit, TK2 wire dispenser | shears on the wire: T8's port, and raiders who take shears and disarm a known wire | port settled (T8); behaviour PROPOSED (TP3) | with TP3, wave 3A (after T8 in 2B) |
| TK3 plate dispenser | spot it; step round or break the plate | PROPOSED (TP3) | with TP3, wave 3A |
| TK4 powder snow | leather boots for raiders who know | PROPOSED (TP5) | with TP5, wave 3A |
| TK5 cobweb | cut with a sword or shears | PROPOSED (TP5) | with TP5, wave 3A |
| TK6 lava trap, hand pour | raiders' water buckets; the TNT breach round it | bypass settled (Phase 2); water PROPOSED (TP7) | Phase 2 TNT expert and TP7 |
| Lava moat | raiders' water buckets | PROPOSED (TP7) | with TP7 |
| Piston gate | TNT breach | settled | Phase 2 TNT expert |
| Obsidian-faced gate | TNT breach through the wall beside it | settled | Phase 2 TNT expert and 3E (casting) |
| Obsidian ring | pickaxe breach (brought forward: `no_mercy.md` NM-T11, part b) | PROPOSED (TP8) | with TP8 |
| TK7 TNT bait | none: never at a main base | — | — |
| TX2 drop pit | spotting the hooks | PROPOSED (TP3) | with TP3 |
| TX3 plate or wire mine | spotting the plate or wire and shears on a wire | PROPOSED (TP3) | with TP3 |

---

## 4. TNT bait traps

### 4.1 The owner's words

"as for tnt traps they can create and leave it at a distance at the base to bait enemies, but they write in the base
anotations where traps are" (2026-12-02). The lead reading (R3): TNT traps are allowed for the trapper as bait placed
at a distance from the base, and every one is written in the register.

### 4.2 The distance rule (owner, 2026-12-03; 11, question 2; the gaps of 8 and 12 stay PROPOSED)

A bait stands:
- **outside** the walls box plus `war.tntHomeMargin` (16): more than 40 blocks (Chebyshev) from the centre of a
  standard settlement, so `breaching.md` 6.5's line is kept, not moved;
- **inside** the home area (`campaign.homeAreaRadius`, 64), so it is "at the base" in the owner's words and in sight of
  home (a blast there is heard at home, 6.5);
- never on a gate lane, never within `trapper.baitGap` (8) of a lane, a work site, a road or a path its own members
  walk daily (the trapper's own routes, the workers' routes to their sites), and never within 12 of another bait;
- never within 8 of a building of any faction, a village or the faction's own planned blocks.

Why 8: TNT breaks blocks at most about 7 away in open air and hurts anyone within 8 (1.2).

### 4.3 The bait, and why it is player-like

**The bait is a trapped chest** standing alone, with TNT (`trapper.baitTnt`, 1) under the block below it. Opening the
chest primes the TNT (1.2). A chest left in the open near an enemy settlement is the oldest bait there is: a player
raider opens it to see what is in it. It may hold nothing (the signal comes on opening, before anyone sees inside);
lead default: empty, so it costs only the chest, the hook and the TNT.

The TNT comes from the TNT expert's stock (`breaching.md` 3), only while it holds more than `war.tntStock` (6): the
bait never takes the breachers' TNT. With no TNT expert (Phase 2 not built, or none hired) there is no bait, and the
trapper plans none (2.6).

**The bait's TNT stock** (lead default; shown to the owner on 2026-12-03 and not overruled; PROPOSED, TP6; added
2026-12-03). An expert that keeps
exactly `war.tntStock` would leave nothing above it, so only loot could arm a bait. So while a bait is PLANNED and not
yet armed, the expert's target stock is `war.tntStock` plus one per such bait (`trapper.baitTnt`, 1 TNT each). It
crafts that TNT as it crafts its own, from gunpowder and sand no other order has claimed; the trapper takes it once
the stock is above `war.tntStock`, and the target falls back as each bait is armed.

### 4.4 Build and trigger

The trapper digs a hole 2 deep at the site, places 1 TNT at the bottom, a stone block on it, the trapped chest on the
stone, and fills round the chest so the ground looks plain. It places by hand within reach, as for any block. TNT is
inert until a signal, fire or a blast primes it, but TNT placed where a signal already reaches it primes at once
(`TntBlock.onPlace`, 1.2), so the trapper builds a bait only where no powered block is near. The trigger is the
chest's opening; there is no wire or plate. The trapper never lights anything.

### 4.5 What it needs before it is built

The bait would catch players only, which is an equal-treatment hole the other way (it would help NPC factions against
players), unless NPCs can take bait. So TK7 is gated, as X10 gates powder snow, on two PROPOSED changes:

1. **The opener port** (`vanilla_coverage.md` B16: "It needs the opener port first: an NPC taking from or looking into
   a chest counts as an opener while it takes"; its 5.1 row says the same): an NPC that takes from or looks into a
   chest counts as one opener for the `trapper.openTicks` (20) ticks it takes, so a trapped chest signals for it as
   for a player.
2. **Raiders open a lone chest**: a raider on its way to or from a target (`RAID_TRAVEL`, `RAID_RETURN`), and a scout
   on a trip, that sees a chest within 8 blocks of its path, with free room in its pack and no enemy in sight, walks
   to it and opens it, as a player would. PROPOSED, and bounded so it never becomes looting of neutral or own chests:
   - the chest stands inside the home area of an enemy settlement the opener's faction knows, and outside that
     settlement's walls box;
   - it is not within 8 blocks of a village or of an outpost's record box (`strategic_buildings.md` 6);
   - a member never opens a lone chest in any home area of its own faction;
   - at most once per chest per member.

   A bold leader's raiders open lone chests readily, a cautious leader's never (a `LeaderBiases` knob).

**What a victim does during the fuse.** A player who opens it hears the hiss and sees the TNT flash: it may run. NPCs
get the same chance (PROPOSED): any NPC that sees a primed TNT within 16 or hears one within 16 (vanilla's fuse sound)
runs from it, as `CreeperEvadeGoal` does from a creeper, unless it is fighting in melee. A member of the bait's own
faction knows the bait from the register, so it runs even from melee. The fuse is 80 ticks (4 s).

**Kills.** TNT primed by a trapped chest has no owner (1.2), so a bait kill credits nobody: no kill credit, no hero
kill feed line beyond vanilla's death message. The faction learns of it as of any trap firing (6.5).

### 4.6 Safety for its own members

- Its own NPCs know a bait as soon as it is PLANNED (5.3): its cell and every cell within 8 (the blast's reach, 1.2)
  get the bait's path cost (5.4), and no NPC of its faction opens a chest that its register lists. No member of its
  faction opens a lone chest in any of its own home areas (4.5).
- Its own players see it on the map board and the station screen (5.1).
- A member away when it was planned learns of it at home; until then it may walk past it, never into it (an NPC opens
  a lone chest only inside an enemy's home area, never in its own, 4.5).
- A member that knows a bait never follows a fight into the 8 cells round it: a guard chasing a raider there breaks
  off, as a player who knows where their own TNT lies would (PROPOSED).
- The blast hurts anyone near, its own members included, as any TNT does (`breaching.md` 6.5's "collateral is real").
  With the rules above, it reaches its own members only when one did not know the bait yet, or could not get clear
  within the fuse.

### 4.7 The amendment to `breaching.md` 6.5 (text the apply step can copy)

> - **Never at home.** No NPC places TNT, lit or not, inside or within 16 blocks of the walls box of a base of its own
>   faction (`war.tntHomeMargin`; there are no pact allies since the owner removed pacts on 2026-11-25). Defenders
>   never light TNT at their own base, even against raiders inside (a player does not blow up their own base on
>   purpose). The one use of TNT at home is the trapper's **bait** (`trapper.md` 4, owner 2026-12-02: "leave it at a
>   distance at the base to bait enemies"): a trapped chest over TNT, placed beyond that margin and inside the home
>   area, never on the faction's gate lanes, roads or work sites, written in the trap register, and fired only by
>   whoever opens the chest. Nobody of the faction lights it.

The ROADMAP's TNT expert row ("never near its own base") gains: "except the trapper's bait beyond 16 blocks of the
walls (`trapper.md` 4)".

---

## 5. The trap register ("the base anotations")

### 5.1 Where it lives, and how a player member sees it

- **In the faction's record**: `FactionState.traps`, a list of entries, each tied to a base or a post. This is the
  faction's knowledge of its traps, as the reports are its knowledge of the world.
- **On the map board** at the station (`WorldMapBoardBlock`): each entry is a marker of a new kind, `OWN_TRAP`, and
  each known enemy trap a marker `ENEMY_TRAP` (5.6), appended as the next free marker kinds below 16 after
  `ENEMY_POST`. Labels: "Pit (armed)", "Bait (fired, day 14)". Only the faction's own players and operators can open
  the board (`BaseInfo.allowed`), so the map is no leak.
- **On the station screen**: a line per base ("Traps: 6 armed, 1 fired, 1 planned"), and the trapper's status line.
  The screen sits behind the same gate as the board (`BaseInfo.sendBaseInfo` checks `allowed`).
- PROPOSED: **a written book**, "Trap register", which the trapper rewrites at the station when an entry changes and
  keeps in the storehouse: one line per trap, its kind and where it lies from the station ("Pit, 30 east 12 south,
  armed day 14"). A player member reads it as any book. A raider who loots the storehouse takes it with the rest
  (5.6).

### 5.2 An entry

| Field | Meaning |
|---|---|
| `id` | unique in the faction |
| `base` | the base or post it belongs to |
| `kind` | TK1 to TK7 (saved by name, appended only) |
| `anchor`, `facing` | the trap's place and the way it faces |
| `cells` | its trigger cells (wire, plate, chest), its hazard cells (lid, trench, outlet, the blast circle of radius 8 round a bait) |
| `state` | PLANNED, ARMED, FIRED, BROKEN, TAKEN, REMOVED |
| `planned`, `armed`, `inspected` | game times |
| `contents` | arrows in its dispensers, a lava bucket, TNT |
| `maker` | the trapper's UUID |
| `lastNews` | the time of the last report about it, and from whom |

Entries are not blocks of any base's plan: `Reach` lets enemies break their unprotected parts (1.3), and repairs do
not rebuild them (the trapper does).

### 5.3 Who writes it, who reads it, and when

- **Written by the trapper**, at the station: PLANNED when it takes the plan (a decision made at home is known at
  home, `knowledge.md`), ARMED when it reports the build, then the results of its rounds.
- **Written by any member** who sees a trap of its base fire, or finds one broken: it reports at the station (or at
  once when it is in the home area), as news.
- **Read by its own people**: members in the home area know an entry from the moment it is written; members away
  learn it when they come home (the news rule of `knowledge.md` and `missing_npcs.md`); a post's staff learn the
  register when they set out for a shift.
- **A trapper killed between building and reporting** leaves the entry PLANNED: its cells are still avoided, since the
  plan was known. Only a trap built off its planned cells would be unknown, and the trapper never does that (2.6).

### 5.4 How its own NPCs avoid registered traps (never a magic sense)

- **`TrapSense`** (new, beside `EdgeSense`): built per path search from the traps the faction knows (its own register's
  PLANNED, ARMED and FIRED entries, and its `ENEMY_TRAP` reports) whose cells lie within the search's reach. Bounded:
  a search with no known trap near uses none.
- **In `GateEvaluator.getPathType`**: a trigger cell (wire, plate, the bait's chest), a lid cell and the cell above a
  known powder snow cell read as `BLOCKED`. **In `getNeighbors`**: a cell within 8 of a bait or within 4 of a lava
  outlet costs `trapper.blastMalus` (8) more. The same goes into `HeroNodeEvaluator` for heroes.
- **Why 8 and 4** (1.2): a TNT blast hurts within 8; lava from an outlet flows 3 cells.
- **Waypoints and standable cells** (`NpcNavigator`) skip known trap cells.
- **The free cell**: a non-lethal trap on a lane leaves one cell clear (3.3), so its own people pass by it.
- Nothing reads a trap the faction does not know. A cell is avoided because it is in the register or in a report, not
  because of the block in it.

### 5.5 When a trap fires, is found broken, or is taken

- **Fired**: the trap does what vanilla does. The faction learns it only if a member saw it (a ray within its look
  range) or heard it (5.6, 6.5): the entry becomes FIRED with the time and what was seen ("a Tide soldier fell in the
  pit"). Otherwise the trapper finds out on its round.
- **Broken**: on its round the trapper finds parts missing, a wire disarmed (shears), a dispenser empty, a trench
  melted: BROKEN. It repairs it from the storehouse, or REMOVES it (takes the parts home) when the side is no longer
  threatened or the site keeps being broken (twice in 3 days, PROPOSED).
- **Taken**: an enemy who breaks the parts it can break keeps the items, as a player would. A trapped chest left
  standing over its TNT is still a bait for anyone. An entry whose parts are gone is TAKEN.

### 5.6 What an enemy can learn

**Spotting** (PROPOSED). A member who looks round (the 40-tick looks of scouts, the sweeps of lookouts, and every member
on a raid or at a post) checks for trap-part blocks near it: tripwire string within `trapper.spotString` (4), hooks and
plates within 8, dispenser faces within 12, cobwebs within 16 and powder snow within 4, each with a clear ray from its
eyes (`LoadedClip`), in loaded chunks only. Buried TNT and a closed trapdoor lid are never "seen". A trapped chest is
never spotted as a trap (lead default; shown to the owner on 2026-12-03 and not overruled): the chest alone harms
nobody, and the TNT that makes it a bait is buried. A player who knows the red marks on a trapped chest's lid (1.2) can
tell one up close; 5.7 records that gap. The block scan uses `LevelChunkSection.maybeHas` to skip sections with no such
block. What it spots becomes a report of a new kind, **`TRAP`** (appended to `Report.Kind`, never stale by time, dropped
when a member sees the cell empty): known at once in a home area, carried home from away, lost if the carrier dies. A
raid party shares a spot among members within `trapper.partyShare` (16), as members call out to each other.

**Seeing one fire** tells where it is: the victim's fall, the lava, the blast.

**The book** (PROPOSED): when a raider who carries an enemy's trap register unloads at its own station, its faction
files every line of the book as a `TRAP` report dated the day the book was last written. A player who takes it reads
it.

Nothing else: no faction learns an enemy's traps from the world's blocks, from the operators' index, or from its own
traps' register.

### 5.7 Equal treatment

- An unregistered trap of another faction, or a player's, is as dangerous to an NPC as to a player: NPC paths read the
  blocks as vanilla reads them (a closed trapdoor is floor, a plate is floor, a wire and a web are passable, a flush
  trench is walkable, 1.3), and only knowledge adds a cost.
- Spotting is done by eyes, at ranges a player might manage, for the same blocks a player sees, whoever built them,
  player traps included.
- A member player who builds its own trap does not register it in the first build: its faction's NPCs do not know it,
  as a teammate who was not told would not. PROPOSED later: a member player registers a trap at the map board.
- The bait waits for the opener port and the raiders' chest rule (4.5), so it catches NPCs as it catches players.
- One gap stays (lead default; shown to the owner on 2026-12-03 and not overruled): a player who knows a trapped chest's
  red marks can avoid a bait, and an NPC never does (5.6). Spotting trapped chests at 4 would close it, but most baits
  would then be known before they fire.

---

## 6. Interactions

### 6.1 Recon

Recon scouts watch a target from 61 or more (`recon.md`), beyond every spot range: a recon counts soldiers, not traps.
Traps are learned by passing scouts, raiders on the approach, lookouts and post staff (5.6). A focused recon adds to
its report the traps it spotted on its way. The council's estimate of an enemy's strength never counts traps.

### 6.2 The war council and raids

- **The approach**: a raid party paths with its faction's `TrapSense`, so known traps are walked round.
- **Counters carried** (PROPOSED): at the muster the party takes, from the storehouse, as guards take building blocks
  today: shears when its faction knows a wire at the target (TP3), a pair of leather boots each when it knows powder
  snow (TP5), and a water bucket each when it knows lava (TP7). A raider that knows a wire on its path disarms it with
  the shears before the party crosses (TP3).
- **The breach**: the planner treats a known lava trap or pour post as a fluid for its 2-block dry rule.
- **Memory**: a raid beaten back after losing members to traps notes "traps" in the raid memory per target
  (`breaching.md` 6.1's memory, kept 5 days), PROPOSED; a cautious leader waits for a recon first.
- **Bait**: raiders open lone chests (4.5) and run from a hissing TNT.

### 6.3 Heroes

A hero is a faction NPC: it touches wires, steps on plates, falls into pits, sinks in powder snow (unless its boots
are leather) and opens bait, by the same rules. `HeroNodeEvaluator` gets the same `TrapSense` (5.4). A hero who leaps
or flies over a trap avoids it, as a player with the same movement would. The hero duel style `TRAPPER` is unrelated
(1.3).

### 6.4 Outposts and the tower

- **Outposts**: the home trapper builds a post's traps on a far trip (`strategic_buildings.md` 6.5's far build rule),
  with entries tied to the post; the post's lookouts learn them when they set out. Allowed now. When a post falls or
  is struck, its traps stay in the world and in the register (state unknown until someone looks).
- **The home tower** (R1): a trap whose parts and hazard cells are all on the stair or the platform is tower defence,
  allowed now (for example a wire on the top flight with a dispenser covering the stair). A trap at the tower's foot is
  in the yard: main base.

### 6.5 The tower warning (R2)

No trap warns with nobody there (R2; and the owner's answer to 11, question 5, 2026-12-03: no device warns by itself).
A trap that fires is a signal only to members who see or hear it:

- **Seen**: a member with a ray to the trap within its look range sees the victim and the trap. If that member is a
  lookout at its tower, its own sweep starts the warning by R2 (it saw an enemy); the trap is only where it looked.
- **Heard**: a bait's blast within `trapper.hearBlast` (64: the server sends an explosion to players that far, 1.2)
  and a dispenser's shot or a hook's click within 16 tell a member that something fired there. The member learns
  "the bait to the north-east went off": news that marks the entry FIRED. It is not an alert: it says nothing of
  enemies, and the alert needs someone to see them (R2).
- **The tripwire alarm** (`strategic_buildings.md` 2.2, later, posts only) is a trap built to be heard. It rings a
  post's bell or note block, never the home bell (`strategic_buildings.md` 5.2): the post's staff within 32 hear it
  and look that way, and a warning starts only if they then see enemies. They are there, so it fits R2; home learns
  only from a signal lit on sight. A wire ringing only a post's bell, and the staff warning only on seeing enemies,
  are the owner's decision since 2026-12-03 (11, question 5).

### 6.6 Arrows

- Trap arrows come from **the base's arrows** (`arrows.md` 3.4: the storehouse plus quivers at home). The trapper takes
  them from the storehouse only while the base's arrows stay at or above `war.arrowTarget` (256) after taking, and
  only up to `trapper.trapArrows` (64) in all of the base's dispensers. Archers come first.
- Arrows put in a dispenser leave the base's measure, as arrows shot do; the `ARROWS` ledger records them as "to traps"
  (PROPOSED line), so the blacksmith's order refills the stock.
- Spent arrows lie with pickup allowed (1.2): the trapper takes them home on its round (they go back into the
  measure), and anyone else who walks over them takes them, raiders included.

### 6.7 Elimination

Traps stay in the world, armed, as a player's would. The eliminated faction's register stays in its record, read by
nobody but operators. The conqueror learns of the traps only by spotting them or by the book it looted. A bait keeps
waiting for whoever opens it.

### 6.8 Saves

- `FactionState`: `traps` (a list of entries) and `nextTrapId`. An old save has none; no migration.
- `Report.Kind.TRAP`, appended (kinds are saved by name). Map marker kinds `OWN_TRAP`, `ENEMY_TRAP`, appended, each
  with its own colour added to `MapScreen.COLORS` (a kind past the array's end takes the last colour, 1.3 item 7).
- `NpcRole.TRAPPER`, appended (ordinal sync). `TrapperJob` saves its state as other jobs do.
- PROPOSED `knownPowderSnow`, `knownLava`: small position lists in `FactionState`, capped at 32 each.

### 6.9 Performance

- `TrapSense`: one hash set per path search, built only when a known trap lies within the search's box; at most 12
  own entries per base plus the known enemy ones (capped with reports at `FactionState.MAX_REPORTS`).
- Spotting: every 40 ticks, per looking member, a box of at most 33 x 9 x 33 blocks (the 16-block cobweb range of
  5.6), skipping chunk sections with no trap-part block (`maybeHas`); only for members on a trip, on a raid, at a
  post or on a lookout platform; at most 2 members of a party scan in the same tick. Budget: under 0.2 ms a tick
  with two parties out (measured in TP9).
- The trapper's round walks are ordinary trips.

### 6.10 Operators

- `/fc traps [faction]`: the faction's register (each entry, state, contents, last news) and its `TRAP` reports.
- `/fc admin traps here [radius]`: the truth near the operator, from the world's blocks (wires, plates, dispensers,
  trapped chests, powder snow), marked with which faction's register lists each, if any.
- Dump lines (for `tools/sim.py`): `traps faction=<f> base=<b> planned=<n> armed=<n> fired=<n> broken=<n> taken=<n>
  known_enemy=<n>` per base each director pass, and one event line per firing:
  `trap_fired faction=<f> kind=<k> pos=<x,y,z> victim=<entity> victim_faction=<f> seen_by=<n>`.

### 6.11 Players

A player of any faction meets traps by their vanilla rules, with shears, boots and buckets as counters. A member
player sees its own faction's traps on the board; a factionless player sees nothing but the blocks.

---

## 7. The tech update (R4): PROPOSED advanced versions

Each one is a mod-made item or behaviour for the future tech tree (ROADMAP Phase 6). None moves a vanilla item, block
or recipe behind a tech level: every TK kind above stays buildable with vanilla parts at any tech level.

| Advanced version | What it adds | Builds on |
|---|---|---|
| **Trap sensor** | a mod block beside a trap that tells the register when it fires, with no member in sight (the first warning that needs no person). It stays out (owner, 2026-12-03, 11, question 5: "no device warns by itself"; the sent text names neither, so the tech update (R4) brings one in only with the owner's word); R2 asks for a person who saw the enemy ("someone has to be there to spot and alert the others of enemies") | the radio tower of Phase 3 |
| **Self re-arming magazine** | a mod dispenser that refills from a linked chest and resets lava by itself | TK2, TK6 |
| **Camouflage netting** | a mod block that looks like the ground round it and hides a lid or a dispenser face from spotting | TK1, TK2, TK3 |
| **Alarm line** | a mod wire that rings the base's bell over any distance. It stays out (owner, 2026-12-03, 11, question 5: "no device warns by itself", and "A tripwire only rings an outpost's bell"; as for the trap sensor, the tech update brings one in only with the owner's word); R2 asks for a person who saw the enemy | the tripwire alarm |
| **Barbed wire** | a mod fence that slows and hurts, cut with shears | TK5 |
| **Land mines** | a mod explosive set off by stepping on it, with a counter (a mine detector) in the same tier | TK7 |
| **Trap planner** | the trapper picks sites from the raid routes enemies used, not only the sides they came from | `TrapRules` |

Hopper-fed dispensers, observers and redstone clocks are vanilla: a trapper may use them whenever a template does,
at any tech level.

---

## 8. PROPOSED constants and config keys (BALANCE.md style, a new "Traps" part)

Config section `[war]` for the switch, `[trapper]` for the rest.

| Value | Default | Effect |
|---|---|---|
| `war.traps` | true | false: no trapper is hired and no trap is planned; built traps stay in the world |
| `war.tntBait` | true | false: no TK7 bait (also off when `war.explosives` is false) |
| `trapper.population` | 14 (8-40) | people a base needs before it hires a trapper |
| `trapper.perBase` | 1 (0-2) | trappers per base |
| `trapper.maxTraps` | 12 (0-32) | register entries per base in PLANNED, ARMED or FIRED |
| `trapper.maxBait` / `trapper.maxLava` | 2 / 2 | of which TNT bait / lava traps |
| `trapper.mainBaseMargin` | 16 | blocks beyond the walls box that still count as the main base (3.1); the same as `war.tntHomeMargin` |
| `trapper.workSiteGap` | 8 | no trap this close to a work site |
| `trapper.baitGap` | 8 | no bait this close to a lane, road, work site or daily path; 12 between baits |
| `trapper.baitTnt` | 1 | TNT under each bait; while a bait is planned and unarmed, the TNT expert keeps this much more than `war.tntStock` for it (4.3) |
| `trapper.openTicks` | 20 | how long an NPC counts as a chest's opener (4.5) |
| `trapper.pitDepth` | 4 | a 1-point fall nobody jumps out of |
| `trapper.powderDepth` | 2 | deep enough that no one without boots climbs out |
| `trapper.dropDepth` | 24 | a drop pit's depth (TX2: fall damage is the fall minus 3) |
| `trapper.dispenserArrows` | 16 | arrows per dispenser |
| `trapper.trapArrows` | 64 | arrows in all of a base's dispensers |
| `trapper.inspectTicks` | 24000 | each trap inspected once a day |
| `trapper.lavaWoodGap` | 6 | nothing that burns this close to a lava outlet, a poured column or its foot |
| `trapper.guardLavaBuckets` | 1 per pour post, 2 per base | lava buckets guards and lookouts take when an alarm or an alert reaches them |
| `trapper.pourCrowd` | 1 | enemy fighters within 4 of the foot of the poured column before a guard pours |
| `trapper.lavaPourTicks` | 200 | a pour is picked back up after this |
| `trapper.blastMalus` | 8 | path cost within 8 of a known bait or 4 of a known lava outlet |
| `trapper.spotString`, `spotHook`, `spotPlate`, `spotDispenser`, `spotWeb`, `spotPowder` | 4, 8, 8, 12, 16, 4 | spot ranges (5.6); a trapped chest is never spotted |
| `trapper.spotTicks` | 40 | how often a looking member checks |
| `trapper.partyShare` | 16 | a raid party shares a spot within this |
| `trapper.hearBlast` | 64 | a bait's blast is heard this far (vanilla sends an explosion to players within 64, 1.2) |
| `trapper.fuseFlee` | 16 | NPCs run from a primed TNT seen or heard this close |

Since 2026-12-03 these rest on the owner's answers (11): the 16 of `trapper.mainBaseMargin` (question 1: field traps
lie beyond it) and of `war.tntHomeMargin`, which it equals (question 2: the bait lies beyond it, 4.2); and who takes
`trapper.guardLavaBuckets` (question 3: guards and lookouts). They stay config keys. `trapper.baitTnt`'s extra stock
for the TNT expert is a lead default, shown to the owner on 2026-12-03 and not overruled.

---

## 9. Tests

### 9.1 Unit tests (pure, `src/test/java/com/factionclash/logic/...`)

- `TrapRulesTest`: the zones of 3.1 (main base at 16 beyond the walls box, field beyond it, the home tower, a post's
  box) for a standard base and a test half; the bait band (41 to 64 from the centre), lanes, work sites, the 12-block
  bait spacing; the caps; the village gap (8 from a bed or bell, 3.1); TX2's gaps (3.3) and a count of its sites by zone
  on the standard layout.
- `TrapRegisterTest`: state changes (PLANNED to ARMED to FIRED to BROKEN to REMOVED), NBT round trip, the book's lines.
- `TrapSenseTest`: blocked cells and costs (within 8 of a bait, 4 of a lava outlet) from entries and reports; nothing
  from an unknown trap.
- `TrapSpotTest`: spot ranges per part; buried TNT, lids and trapped chests never spotted.
- `TrapArrowsTest`: taking never drops the base's arrows under the target; the 64 cap.

### 9.2 GameTests (`gametest/TrapGameTests`)

Each test that runs a job or moves an entity has its own `batch`; static checks share `workers_static`. The test world
is flat near y = -60, so a pit is built up, not dug down: the test raises a platform 5 high and builds the pit in it.
Spawns are at known relative positions (`relativePos` is not the inverse of `absolutePos`). Test bases go through
`GameTestBases.register(...)` and are cleaned up. Platforms stand about 29 apart and are never cleared, so every lava
and TNT test builds a closed box round its area, keeps the blast circle and lava flow inside it, and removes its
blocks and entities at the end. A stone box stands at least 5 from the TNT (stone stops the blast within about 5,
1.2), or the box is obsidian. Where equal treatment matters, an NPC and a mock player stand in the same place.

| Test | Proves |
|---|---|
| `trapPowderSnowUnknownNpcSinks` | an NPC with no knowledge paths across a flush powder snow trench and sinks, as a mock player walking the same line does (settles 1.3) |
| `trapPowderSnowKnownNpcGoesRound` | with the trench in the register, the same NPC paths round it |
| `trapPowderSnowBootsWalkOn` | an NPC and a mock player in leather boots cross on top |
| `trapPitWireOpensLid` | an NPC and a mock player crossing the far row fall; the lid closes over them; 1 point of damage |
| `trapPitShearsDisarm` | a raid party whose faction knows the wire takes shears at the muster; its raider walks to the wire and disarms it with them (T8's port, TP3's behaviour), then the party crosses the lid without falling; a mock player with shears disarms the same wire |
| `trapWireDispenserFires` | crossing fires both dispensers; the arrows have no owner and can be picked up |
| `trapStonePlateIgnoresItems` | an item and an arrow on the plate fire nothing; an NPC and a mock player do |
| `trapRaiderBreaksSpottedPlate` | a raider that spotted a plate outside the walls breaks it; it cannot break the dispenser |
| `trapDropPitKills` | a shaft walled up 24 above the platform, since the test world is flat near y=-60: a mock player and an NPC fall 24 and die; the register lists the pit; a member who knows it walks round |
| `trapPlateMineFiresForAnyone` | a member who does not know it, an enemy NPC and a mock player each set it off; a member who knows it walks round |
| `trapWebSlows` | an NPC and a mock player in a web move at a quarter speed; a fighter cuts it (TP5) |
| `trapLavaHandPour` | a guard NPC on a stone wall top places lava beyond the outer face: it flows down, not onto the walk, spreads at most 3 cells at the foot, and the guard picks the source up from the walk; a mock player doing the same gets the same flow |
| `trapLavaDispenserPlacesAndRetracts` | the first trigger places lava, the second picks it up; nothing burns beyond the stone ring |
| `trapBaitOpenPrimesTnt` | an NPC raider opens a lone trapped chest (with the port) and the TNT primes, as for a mock player |
| `trapBaitVictimRuns` | the NPC that opened it runs more than 8 from the TNT within the fuse when not in melee; a guard of the bait's faction in melee beside it runs too |
| `trapOwnMembersAvoidPlanned` | an NPC of the trap's faction walks round a PLANNED entry's cells; one of another faction walks in |
| `trapTrapperBuildsPit` | a trapper with materials builds TK1 at player speed and marks it ARMED at the station |
| `trapRegisterOnMap` | the map board shows `OWN_TRAP` to a member player and refuses a player of another faction |
| `trapSpotFilesReport` | a scout passing within 4 of a wire files a `TRAP` report, delivered at its station |
| `trapBookLooted` | a raider that looted the book unloads at home and its faction knows the entries |
| `trapBaitNeverInsideMargin` | the trapper never plans a bait within 16 of the walls box (static, `workers_static`) |

### 9.3 Sabotages (each must make a test fail)

1. `TrapSense` reads the world's blocks instead of the register: `trapPowderSnowUnknownNpcSinks` fails.
2. The register is ignored: `trapOwnMembersAvoidPlanned` and `trapPowderSnowKnownNpcGoesRound` fail.
3. The opener port is removed: `trapBaitOpenPrimesTnt` fails for the NPC, not for the mock player.
4. Bait allowed at 10 blocks from the walls: `trapBaitNeverInsideMargin` and `TrapRulesTest` fail.
5. Shears disarm only for players again: `trapPitShearsDisarm` fails.
6. A wooden plate in TK3: `trapStonePlateIgnoresItems` fails.
7. Taking arrows below the target: `TrapArrowsTest` fails.

### 9.4 Live acceptance (dedicated server, `docs/HANDOFF.md` "Campaign verification")

With `tools/setup_server.sh`, `tools/days.sh` and `tools/sim.py`, at least 6 in-game days with four factions:

- a trapper is hired at each base that meets 2.2, and builds traps inside the caps;
- no trap stands on a work site or lane; no bait within 16 of a walls box (checked from `/fc admin traps`);
- own members never fire their own registered traps (`trap_fired` lines with the victim's faction equal to the
  trap's: zero, except a member away who had not been told, which is listed);
- traps fire on raiders and players; spotting files reports; raids that know of traps walk round them;
- the war rate stays near the last live check's (`tools/warcheck.py`'s launch table): traps must not end raids;
- tick time stays within budget with two parties out.

---

## 10. Tasks in order (one agent each)

| Task | What | Size | Where it fits |
|---|---|---|---|
| **TP0** | The apply step: the edits of 0.5 in `breaching.md`, `strategic_buildings.md`, `vanilla_coverage.md`, `ROADMAP.md` (docs only) | S | done 2026-12-02 |
| **TP1** | Pure logic: `TrapRules` (zones, sites, caps, the bait band), `TrapRegister` model and NBT, unit tests | M | wave 3A, with `strategic_buildings.md`'s first slice |
| **TP2** | Knowledge and paths: `TrapSense` in `GateEvaluator` and `HeroNodeEvaluator`; waypoints; the knowledge rule for powder snow (`isDangerous` splits into a block test for fire and lava and a knowledge test for powder snow, `vanilla_coverage.md` X10 and 5.1); the GameTest that settles 1.3 | M | wave 3A; before TK4 |
| **TP3** | Spotting: the scan, `Report.Kind.TRAP`, map marker kinds (with their colours in `MapScreen`), party sharing; the counters that need knowledge: breaking a spotted plate, and raiders who take shears for a known wire and disarm it | M | wave 3A, after T8 (wave 2B) |
| **TP4** | The role: `NpcRole.TRAPPER`, `TrapperJob` (plan, craft, gather, build, round, report), craft rows, the director's need, gear, the station and map lines, `/fc traps`, dump lines; TK1 to TK3 | L | wave 3A, after T8 (wave 2B) for the wire's counter |
| **TP5** | Powder snow, webs and their counters: TK4, TK5, leather boots for raiders who know, fighters cutting webs, a burning NPC melting powder snow as a player does (1.3, item 8) | M | wave 3A, after TP2 |
| **TP6** | TNT bait: the opener port (B16), raiders opening lone chests, running from a fuse, TK7, the 6.5 amendment in code; the expert's bait stock (`war.tntStock` plus one per planned, unarmed bait, 4.3; lead default, shown to the owner on 2026-12-03 and not overruled) | M | after the Phase 2 TNT expert (wave 2B) and TP4 |
| **TP7** | Lava: gathering lava, TK6, the guards' hand pour, raiders' water buckets, the breach planner reading lava traps | M | wave 3A, after the gatehouse or wall walk of `strategic_buildings.md` for the pour |
| **TP8** | The pickaxe breach of any hostile wall, obsidian included (`Reach.mayBreak` opens a hostile base's planned blocks, `no_mercy.md` NM12; breacher behaviour) | M | brought forward: `no_mercy.md` NM-T11, part b, with `breaching.md` X1's planner and X3's muster, before the TNT expert's X2 |
| **TP9** | Live acceptance (9.4), fixes, docs (README roles, BALANCE "Traps", the regenerated config file, the jar) | M | after TP4 to TP7 |

Piston gates and obsidian-faced gates are the builder's templates in `strategic_buildings.md`'s tasks; this list only
gives them their counters (3.5, 3.6).

---

## 11. Questions for the owner

**Answered on 2026-12-03.** After commit 77e00fc the lead sent the owner these five questions, numbered as here, in a
shorter text with a default each (quoted under each question as "Sent"). The owner answered, verbatim:
"All the latest questions : default". So each default as sent is the owner's decision. Where a question's own text
below says more than the sent default, the rest is this document's design (PROPOSED) or a lead reading, as the notes
under each say. The same message showed the owner three lead defaults, not as questions: TNT only as bait, with no
TNT under a plate or a wire and with suffocation traps and deep drop pits left out (TX1 to TX3); the TNT expert
keeping one extra TNT per planned bait (4.3); and NPCs never recognising a trapped chest as a trap (5.6, 5.7). They
were shown to the owner on 2026-12-03 and not overruled; they stay lead defaults, not their decisions.

1. **Traps beyond 16 blocks of the walls.** Should a trap more than 16 blocks from a main base's walls count as a
   "field trap", allowed now without waiting for its counter? Recommended default: **yes**, using the same 16-block
   line as the TNT rule. Traps closer than that, or inside the walls, wait for their counters.
   Sent: "May a trap more than 16 blocks outside a main base's walls be built now, without waiting for its counter?
   Default: yes. Closer traps wait for theirs."
   **Answered (owner, 2026-12-03): "All the latest questions : default".** Field traps beyond 16 blocks of the walls
   box are allowed now; closer traps wait for their counters (3.1). The gaps from work sites and lanes stay PROPOSED.
2. **How far is "a distance" for TNT bait?** Recommended default: **more than 16 blocks from the walls and inside the
   64-block home area**, kept off gate lanes, roads and work sites. The alternative is farther out, for example 32
   blocks or more.
   Sent: "How far is "a distance" for TNT bait? Default: more than 16 blocks from the walls, still inside the 64-block
   home area, away from roads and paths. The alternative is farther out, 32 blocks or more."
   **Answered (owner, 2026-12-03): "All the latest questions : default".** A bait stands more than 16 blocks from the
   walls box and inside the home area, away from roads and paths (4.2); the alternative of 32 or more is not taken.
   The gaps of 8 (lanes, roads, work sites, daily paths, buildings) and 12 (between baits) stay PROPOSED.
3. **Who pours lava from the walls?** Recommended default: **the guards and the lookouts**, who already count toward
   the garrison limit, while the trapper only fetches lava and builds lava traps. The alternative is that the trapper
   also pours; it would then become a soldier counted in the garrison.
   Sent: "Who pours lava from the walls? Default: the guards and lookouts, who already count as soldiers; the trapper
   only fetches lava and builds lava traps. The alternative: the trapper pours too, and then counts as a soldier."
   **Answered (owner, 2026-12-03): "All the latest questions : default".** Guards and lookouts pour; the trapper fills
   the buckets and builds lava traps, and is not counted as a soldier (2.1, 3.4). When a pour happens (its checks and
   numbers) stays PROPOSED.
4. **Obsidian.** Should "obsidian walls" also cover obsidian-faced gates? Recommended default: **yes, both**. At the
   main base, faced gates can come in once the TNT breach exists (it goes through the wall beside the gate). A full
   obsidian ring waits for the pickaxe breach.
   Sent: "Does "obsidian walls" also cover gates faced with obsidian? Default: yes, both. At the main base, faced gates
   come once attackers can blow through the wall beside them with TNT; a full obsidian ring waits until they can mine
   through it."
   **Answered (owner, 2026-12-03): "All the latest questions : default".** Obsidian walls and obsidian-faced gates are
   both allowed under the defence rule; at a main base a faced gate comes with the TNT breach, a full ring only once
   attackers can mine through it (3.5, 3.6). How they mine through, the pickaxe breach, stays PROPOSED (TP8).
5. **A warning with nobody watching** (added 2026-12-03; the same question as `strategic_buildings.md` 13). May anything
   warn the base when no member has seen the enemy? Three cases: a tripwire wired to the home bell; 7's trap sensor and
   alarm line; the home bell rung by an enemy's arrow or wind charge. R2 asks for a person who saw the enemy.
   Recommended default (lead default): **no device warns**. Nothing is wired to the home bell, and the trap sensor and
   the alarm line wait for the owner's word. A wire rings only a post's bell or note block; the post's staff who hear it
   look that way and warn only on seeing enemies (3.3, 6.5). The one exception is the home bell itself: a ring is read
   from the world, as a player at home hears one, so a ring by any hand, arrow or wind charge alerts every member within
   32, with no side (`strategic_buildings.md` 5.2). A TNT or creeper blast does not ring a bell (1.2). The alternative
   is to let a device warn with nobody there.
   Sent: "Can anything warn the base when nobody has seen the enemy? Default: no device warns by itself. A tripwire only
   rings an outpost's bell, and the staff there warn only if they then see enemies. The one exception: anyone who hears
   the home bell ring is alerted, whoever rang it, as a player at home would be."
   **Answered (owner, 2026-12-03): "All the latest questions : default".** No device warns by itself: nothing is wired
   to the home bell, and 7's trap sensor and alarm line stay out under it (the sent text names neither; bringing one
   in with the tech update, R4, would need the owner's word). A wire rings only a post's bell, and the staff there
   warn only on seeing enemies (3.3, 6.5). A ring of the home bell alerts whoever hears it, whoever rang it. The bell's
   reach of 32, that a ring names no side, and the note block are this document's and `strategic_buildings.md` 5.2's
   design, not in the sent text.

---

## 12. Critique (2026-12-02)

### 12.1 What the critic pass changed here

A critic read this file against the owner's words, the other files of the round and the 1.21.1 sources. It changed:

- **Owner's words.** The two cut quotes in 0.3 are now whole. "the base anotations" keeps the owner's spelling
  wherever it is quoted (0.2).
- **Vanilla facts (1.2).** A stone plate takes plain stone, not smooth stone. String goes into 8 recipes, not 1. Lava
  falling onto flat ground spreads 3 cells, not 4 (3.4, 9.2). A burning NPC melts powder snow only with `mobGriefing`
  on (1.3, item 8; TK4). Newly checked: arrow damage (about 3), explosion range (heard within 64, breaks within about
  7, hurts within 8), the hook's click (16), lava's fires, lava and water, the cobweb's drops, the cauldron, the slime
  ball trade, the empty bucket thrown out, fishing junk, bells, and the trapped chest's red marks. 1.4 keeps only what
  is still unread or unrun.
- **Code cites (1.1).** The craft rows are at `Crafting.java:38-53`. `GuardJob` is cited by method, since another
  round is editing it.
- **R2.** The trapper comes inside when an alarm or an alert reaches it (2.1, 2.6), as other workers do. 6.5 and the
  tripwire alarm follow `strategic_buildings.md` 5.2: a ring alerts those who hear it, and a warning with nobody there
  waits for the owner's word (7).
- **Rules.** TK6 alternates and can be spent; at a main base it needs a gate that does not burn. The combination check
  covers any obsidian facing that leaves no breach cell (3.2). 3.4 says where a pour can happen today. 4.2, 4.4 and
  5.4 say why 8, how TNT is primed when placed, and that the bait's path cost now reaches 8, the blast's reach (it
  was 4). Own members run from their own bait even in melee and never chase a fight into its 8 cells (4.5, 4.6).
  5.6 and 5.7 record the trapped chest gap. TK2 notes that an item on the wire jams it. 9.2's stone box stands 5 from
  the TNT, and 9.1 tests the new combination rules.
- **Status.** TP0 is done (0.5, section 10).

### 12.2 The lead fix pass (2026-12-03)

Done 2026-12-03 in the lead fix pass. The five points the critic pass left for other files are fixed there:
- `strategic_buildings.md` 2.3: poured lava spreads up to 3 cells on flat ground (1.2; `trapLavaHandPour` settles
  it). Its slime ball line now says that slimes and the wandering trader appear only near a player
  (`vanilla_coverage.md` G4, D7), so a base far from every player builds iron doors instead of a piston gate.
- `vanilla_coverage.md` A4, X10, L10 and 5.1's powder snow row state 1.3's facts (never into powder snow at walking
  height, but across a flush trench, read, not run) and the designed rule of TP2.
- `docs/HANDOFF.md` item 18 names the kinds left out (TX1 to TX3) and the whole tower warning of
  `strategic_buildings.md` 5.2; its list of lead defaults adds the bait's safety, the trapped chest gap, the bait's
  TNT stock and the warning with nobody watching.
- `docs/ROADMAP.md`'s trapper row already named the PROPOSED book (5.6); nothing changed there.
- `strategic_buildings.md` 12's R3 cell uses the owner's spelling, "anotations"; its R1 to R5 cells and 0.3's agree.

The same pass also changed:
- **Credits.** Lava, piston gates and obsidian walls come from the owner's separate message, not the second answer:
  `strategic_buildings.md` 2.2, 2.3, 12, 13 and 14; `breaching.md`'s header, 13 and 14; `vanilla_coverage.md` 6.1;
  `docs/HANDOFF.md` items 17 and 18; `docs/ROADMAP.md`; `docs/design/README.md`.
- **Here.** 0.3's R3 and R5 cells; 1.3 item 1, with file and line cites; 2.6 (a bait needs a TNT expert); 3.3's
  "Kept elsewhere" and 6.5 (the post's staff hear a ring, look that way, and warn only on seeing enemies); TK5's
  cobwebs in wave 1D; the bait's TNT stock in 4.3, 8 and TP6 (lead default, PROPOSED); 7's trap sensor and alarm
  line; question 5 in 11.
- **Elsewhere.** `breaching.md` 3 points to 4.3 for the bait's TNT; its 13 gives the powder snow line a dated
  correction and labels lava walls "no design yet", as `vanilla_coverage.md` L9 and 3.7's lava row now do.

Still not settled:
- Lava walls have no design (a lava moat, 3.5, is a different thing); one would come under the same rule, with its
  own counter (lead default).
- Read, not run: the flush trench (1.3; `trapPowderSnowUnknownNpcSinks`), the lava spread (`trapLavaHandPour`) and the
  rest of 1.4.
- The owner's word on 11's questions, question 5 included. (Answered 2026-12-03: 11 and 12.3.)

### 12.3 The owner's answer (2026-12-03)

The owner answered 11's five questions on 2026-12-03, verbatim: "All the latest questions : default". 11 records the
sent text of each default beside its question. This pass changed, here: the header; 0.1 (field traps, who pours);
0.3's R2, R3 and R5 cells and the line after the table; a dated line after 0.4's table; 2.1's Kind row; 3.1's zones;
TX1 to TX3 and "Kept elsewhere" in 3.3; 3.4; 3.5's faced gates and full ring; 4.2; 4.3's bait stock; 5.6; 5.7; 6.5;
7's trap sensor and alarm line, which now stay out; a dated line after 8's table; TP6 in 10; and 11. The lines of
12.1 and 12.2 that say a warning with nobody there waits for the owner's word are left as written; this answer
supersedes them. The lead defaults shown to the owner in the same message and not overruled (TX1 to TX3, the bait's
TNT stock, the trapped chest never spotted) stay lead defaults. What they were never shown keeps its label: lead
defaults (how a faction gets a trapper, 2.2; the empty bait, 4.3; lava walls under the same rule, 12.2) and PROPOSED
rules (the bait's safety in 4.5 and 4.6; raiders opening lone chests, 4.5).

### 12.4 The owner's answers to `no_mercy.md` (2026-12-10)

The owner answered `no_mercy.md`'s three questions on 2026-12-10, verbatim (`docs/HANDOFF.md` item 24): "1 they can
still build the defenses  and traps with what they have, and the attackers may use any tool to invade the base / 2 no
attack without knowledge / 3 yes". What changed here: the pairing and the combination check ended (3.2), every zone
allows traps (3.1), TX2 and TX3 are in (3.3), a counter is the raiders' answer, not a gate (3.3, 3.6), TP8 comes forward
(10); 11 and 12.1 to 12.3 are left as written.
