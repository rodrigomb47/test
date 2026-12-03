# Strategic buildings and faction outposts: towers that see farther, posts that are not bases

Design of 2026-12-02. Status: **designed, not built.** Docs only: no code, config or test was changed for it.
Critiqued against the code and vanilla 1.21.1 the same day; the fixes are folded in below and listed in section 14.
The owner's answers of the same day settle four of its five questions (section 12): towers only, the lookout yes,
strikes on enemy posts yes, and defence buildings allowed at outposts and towers now, and at the main base only together
with an attack tool that counters each one. Question 2 (the tower warning) got no answer of its own that time, so
the lead sent three points back. The owner's second answer of the same day (section 12) settles them, as the lead reads
it: the home tower counts as a tower, a warning needs a person at the tower who spots the enemy and alerts the others
(5.2), traps are the work of a new specialist, the trapper (`docs/design/trapper.md`), and a separate message allows
lava, piston gates and obsidian walls under the same rule (2.3). Section 13 lists what the answers leave open.
On 2026-12-03 the owner answered the five questions of `trapper.md` 11 with one line,
"All the latest questions : default"; section 13 records what that settles here (traps beyond 16 blocks of the walls,
the bait's distance, who pours lava, faced gates, and a warning with nobody watching).

The owner's request (2026-11-26, verbatim): "Also to be added in their fitting phase / More building types, not only
workstations but also strategic buildings, like a watchtower that provides a bonus vision to the npc on top of it and
even more bonus to any zoom type tool, spyglass, binocular sniper rifle etc. / Factions may create outposts that are not
a base, more kind of strategic buildings by your design / Also, factions should be able to use and interact with every
element and weapon/tool of vanilla minecraft".

Earlier the same day: "spyglass shouldnt be a passive increase in vision, only when using it" (built in a41ab21: the
spyglass's 96 counts only while raised to the eye), and "we can use the spyglass leaving potential for more advanced
recon items made for this mod in the future that will require tech level, vanilla spyglass requires no tech level".

The third sentence of the request ("every element and weapon/tool of vanilla minecraft") is planned in its own document,
`docs/design/vanilla_coverage.md`. This one takes from it only the parts that buildings and outposts hold (bells, signal
fires, horns, ladders, campfires).

Read with this: `docs/design/recon.md` (who may estimate an enemy, the vantage band, the spyglass),
`docs/design/knowledge.md` (a faction knows only what its people saw and carried home), `docs/design/missing_npcs.md`
(the roll call), `docs/design/lair_energy.md` (the Hollow's watch spire, a sense tower), `docs/design/arrows.md` and
`docs/design/breaching.md`. The standing rules hold throughout: player-like work, equal treatment, vanilla never behind
a tech level, the hard defence kept, no pacts, a faction dies with its last base.

## 0. Summary

| Area | Decision |
|---|---|
| What is built first | **The home watchtower**: a 5 x 5 stone tower with a spiral stair and an open platform 16 blocks up, built by the builder inside the walls, near the centre. It needs no far-site machinery and gives the vision rule a place to live. Then **tower posts**: the same tower away from the base, the first kind of outpost. |
| How buildings are made | From **templates** (the ROADMAP's "Procedural buildings from templates"): parts, a size range, material roles and the faction's style, fitted to the ground. A template is accepted only if a pure check proves an NPC can climb it and the builder can place every block from a standing cell the plan names, within a player's reach (4.5 blocks from the eye to the block, vanilla's `block_interaction_range`) (section 2.1). The builder walks to that cell; today it only walks "within 4.5" of the block by a looser test (`NpcNavigator.within`), which task ST2 changes for templates. |
| The vision rule | Anyone (NPC or hero, of any faction) standing on a **standing tower's open platform** at least 6 blocks above the tower's ground has each of its **sight ranges** (the looks of section 4.4; never a fight range) multiplied by **1 + h/32** for the eyes (h = platform height, 6 to 16: at most x1.5), or by **1 + h/24** while a zoom tool is **in use** (at most x1.67), on top of the tool's own zoom. Every result is capped at **120 blocks** (100 for a focused recon), below vanilla's 128-block line of sight, and never beyond what the server would send a player standing there (V: at most its view distance times 16, section 4.2). Section 4. |
| Zoom tools | Only a tool raised to the eye counts (`isUsingItem`, the vanilla use pose), and only for looks inside its field (**10 degrees** either side of where its user faces: the zoomed view at vanilla's widest field of view, rounded up). Carried or lowered, it gives nothing. A shooter cannot scope. The spyglass's zoom (96/72 = 1.33) is vanilla and never gated; binoculars and a rifle scope are later `ReconOptic` rows behind tech levels. |
| Fights | Fight ranges (target search, archers' reach, a hero's search) take **no** tower bonus. Two equal-treatment fixes come first (task ST0): the target search finds an NPC (or a monster) at any height as it finds a player, and an archer's range to a target **below** it is measured across the ground, so an archer on a platform can still hit the ground below it (a target level with it or above stays measured in 3D, as today). |
| What a watchman sees | It is knowledge like any other: at home it is known at once (sightings, the alarm); at a post it is carried home at the end of the shift. One-bit **signals** (a signal fire, a goat horn) tell "enemies near post X now", never a count. A watchman stands at the platform's **rim**, on the side it watches: from the middle of the platform the floor itself hides the ground for about 25 to 27 blocks round a 16-high tower (section 3.1). |
| Recon from a tower | A tower is a **vantage**, never a standing report. A scout, or a lookout, that took a council's recon order at home may watch from its own tower when the tower's platform lies in the target's band. It follows every recon rule (coverage, a minute's watch, the report told at the station, fresh for half a day). A watch with no order is never a recon. Starting settlements stand at least 150 blocks apart (`CampaignStarter.tooClose`), so a home tower is never in another settlement's band (61 to 100): in practice only a post is a vantage. |
| The lookout | ***(addition)*** a soldier role that keeps watch from a platform, raises a spyglass in sweeps, lights the signal fire, and may take recon orders whose band holds its tower. Section 5.1. |
| Outposts | A separate record (`OutpostState` in `CampaignData.outposts`), never a `BaseState`. It has no heart, no recruits, no home area, no forced chunks, no war council, no respawn and no revival. It never keeps a fallen faction alive: its staff are members and die with the faction. It is lost when its **standard** (a sign, later the leader's banner) is broken. Section 6. |
| Where posts go | Only where the faction's scouts have been (explored sectors) and with every cell of the post's pad at least 69 blocks (Chebyshev) from every enemy base its people reported. A base its people never saw does not move a site. |
| Defence | The vision rule was asked. The rest was the owner's call, answered on 2026-12-02 (section 12): the lookout yes (question 3); the alert, answered by the owner's second answer ("someone has to be there to spot and alert the others of enemies"), as the lead reads it (R2): a person at the tower spots and calls it, only members the call reaches react, and no one leaves the walls (question 2, 5.2); gatehouses with iron doors, wall walks, traps, moats and golems are **allowed** "at outposts and towers now, and at the main base only together with an attack tool that counters each one" (question 5, 2.2). The plan reads "together with" as a counter landing in the same wave or already there, each pairing checked in a campaign (section 13, reading 2). None of them is in the first build. The second answer adds the trapper and its traps (`trapper.md`); a separate message the same day allows, as the lead reads it (R5), defenders' lava, piston gates and obsidian walls under the same rule (2.3). Archers reaching farther from height is in question 5's allowed list; how it is delivered is a lead default, not the owner's words: it comes through ranged parity's real arrow flight (`vanilla_coverage.md` W3, which the owner said yes to, landing with the TNT expert in Phase 2), and the tower factor stays off fight ranges (section 13, reading 4). |
| Morale | The game has no morale (the leader research's morale, `docs/heroes-v2/research/research-systems.md` 2.8, is pure and not built). No building here changes it. |

### 0.1 What was asked, and what is added

The owner welcomes additions when they are named. Each row says which kind it is and which task builds it (section 11).

| Part | Asked, needed or added | Task |
|---|---|---|
| A watchtower that gives a bonus to the vision of an NPC on top | asked | ST2, ST3, ST5 |
| More bonus for a zoom tool, only while in use; spyglass ungated; binoculars and scopes as later rows | asked (the owner's words of 2026-11-26 included) | ST1, ST5 |
| Strategic buildings beyond workstations (the catalogue) | asked; the catalogue beyond the watchtower is our design | section 2 |
| Outposts that are not bases | asked ("by your design") | O1 to O5 |
| Templates and the buildability check | needed: the builder cannot reach a tower top today, and the ROADMAP's templates row is where buildings come from | ST2 |
| The builder places from a named standing cell, within a player's reach, and clears ground at player speed with vanilla's drops | needed: today it places anything "within 4.5" by a feet-based test and clears a block in the way in 10 ticks whatever it is, keeping the block itself (`BuilderJob.java:618, 628-637`) | ST2 |
| The target search finds NPCs at any height; an archer's range to a target below it measured across the ground | needed: without them an NPC on a tower is safe from below where a player is not, and an archer 16 up cannot hit the ground | ST0 |
| Rays that never load chunks (a horizon profile), and profile reads that never block the server thread | needed: a longer reach would otherwise load chunks on the server thread | ST3 (the clip and the profile), ST5 (every look) |
| The lookout role | added; accepted by the owner (2026-12-02, question 3): inside the garrison limit, never sent on raids, shooting into the yard from 16 up | ST4 |
| The alert (a person at the tower spots and calls; those the call reaches come inside or take the gate; no sortie) | added; a small defence boost. Question 2 got no answer of its own in the first answer of 2026-12-02; the second answer of that day settled it: "someone has to be there to spot and alert the others of enemies" (5.2, the lead reading R2) | ST4, ST7 |
| The watcher rule: an enemy standing on a tower gives a line, never the alert or a signal fire | added with the alert, so a rival's post cannot shut a base in for days (5.2) | ST4 |
| Signal fire, horn, station bell | added | ST7 (the bell with ST4) |
| Strikes on enemy posts after a short focused look | added; accepted by the owner (2026-12-02, question 4) | O5 |
| Gatehouse, wall walk for archers, traps, golem post | listed; allowed by the owner (2026-12-02, question 5) at outposts and towers now, and at the main base only together with an attack tool that counters each one (2.2; the home tower counts as a tower by the owner's "1 default"; traps are the trapper's, section 13); not in the first build | later; ST8 |
| The trapper, its traps and the trap register (the owner's "base anotations") | asked: the owner's second answer (2026-12-02), "there can be a trapper specialist npc, that can make traps" | `trapper.md` TP0 to TP9 |
| Defenders' lava (a hand pour from the walls, lava traps), piston gates, obsidian walls and faced gates | allowed by the owner's separate message of 2026-12-02, "Lava piston gates and obsidian walls is ok too"; what each covers is the lead reading R5 (2.3); faced gates and who pours are the owner's decisions since 2026-12-03 (`trapper.md` 11, questions 3 and 4) | ST8, ST9, `trapper.md` TP7 |

## 1. What exists today (read from the code)

All paths are under `src/main/java/com/factionclash/` unless they start with `docs/` or `mcsrc:`. Line numbers were
read on 2026-12-02 (the working tree after a41ab21 and ca6a39b); a symbol beside a line is the anchor if lines drift.

| Fact | Where |
|---|---|
| The starting settlement is placed at once by `BaseBuilder.buildSettlement` from `BaseLayout.generate`; no NPC places a block of it. Anything founded later must go through the builder, or it breaks the player-like rule. | `campaign/BaseBuilder.java:45` (`buildSettlement`), `structure/BaseLayout.java:46-266` |
| The walls are 49 x 49 (`HALF` 24), 5 high, with merlons; gates west and east are oak double doors. Any NPC opens wooden doors whatever its faction, so the walls stop monsters, not raiders. | `structure/BaseLayout.java:29, 60-91`; `npc/FactionNpc.java:180` (`OpenDoorGoal`) |
| The yard near the centre: the plaza (x and z -5 to 5, lantern posts at its corners), a path north at x = 0 (z -12 to -6), lantern posts at (+-8, -11), (+-16, -11), (+-12, -2), the station hall x -6 to 6, z -21 to -13, the staging chest at (7, 0, -5) with a frame post at (7, -4). The five expansion lots are (-20, -9), (14, -9), (-3, 13), (-11, 13) and (5, 13), 7 x 7 each. | `structure/BaseLayout.java:103-153, 207-212, 253-258` |
| Three project types: `HOUSE`, `STORAGE_EXPANSION`, `WATCHTOWER`. The WATCHTOWER's plan is the house plan (`house(p.origin, base.faction, true)`), and nothing queues one: `FactionDirector.projects` queues only houses (on free lots) and storage expansions, at most one open project per base and one every 2400 ticks. A project of an unknown type is dropped on load. | `campaign/Project.java:8-18, 41-54`; `structure/ProjectLayouts.java:19-25`; `campaign/FactionDirector.java:660-692` |
| The builder walks until `NpcNavigator.within(pos, 4.5)` holds: its **feet** within 4.5 blocks across the ground of the block's centre and within 4.5 above or below it. That is not a player's reach (4.5 from the **eye** to the nearest point of the block), and the pathfinder, not the plan, picks where it stands. It places one block every `speed()` ticks (10, at least 3 with affixes), gathers at the storehouse, crafts at the workshop table, stages in the home staging chest. Blocks already right are skipped (`satisfied`). A block in the way (no block entity) is removed after `speed()` ticks whatever its hardness and the block's own item is kept, not its loot. When a project finishes it adds the plan's bedrolls to the beds. Vanilla's pathfinding plans no climb up a ladder or scaffolding. | `work/BuilderJob.java:255, 296, 342-353, 478, 501, 546, 591-593, 618, 628-637, 659-684`; `npc/NpcNavigator.java:129-136`; `mcsrc:net/minecraft/world/entity/player/Player.java:231, 2229-2231`; `mcsrc:net/minecraft/world/level/pathfinder/WalkNodeEvaluator.java` (no climbable rule) |
| A walker steps up one block only if its own column is free from its feet to the new floor plus its height (1.8 for NPCs, at most 1.98 for heroes): 3 clear blocks over the cell it climbs from, 2 over the cell it lands on. | `mcsrc:net/minecraft/world/level/pathfinder/WalkNodeEvaluator.java:293-322` (`tryJumpOn`); `registry/ModEntities.java:17`; `logic/hero/HeroSize.java:22` |
| The builder's material groups are stone, planks, logs, stone and wooden stairs, fences, glass, dirt, torches, doors, chests and bedrolls; signs count as planks; any other block needs that exact item. The craft rows are planks, sticks, torches, cobblestone stairs, fences, bread, chests, doors, arrows, the bow and the spyglass: no campfire, hay bale, ladder, slab, trapdoor, flint and steel or bell. | `work/MaterialRules.java:27-30, 48-52`; `work/Crafting.java:38-52` |
| A base is a `BaseState` of kind SETTLEMENT or LAIR. A third kind would fall into every `!isSettlement()` branch, and an unknown kind loads as SETTLEMENT. | `campaign/BaseState.java:26, 176-178, 288-292` |
| `livingBasesOf` is every non-destroyed `BaseState` of a faction. `destroyBase` eliminates the faction when it is empty (every member dies, wherever it is); `survivors` reads the same list. Hero revival, player respawn, `/fc base` and the station screens read it too. | `campaign/CampaignData.java:87-95`; `campaign/CampaignManager.java:87-122, 331-339`; `hero/HeroManager.java:74, 256, 277`; `event/FCEvents.java:262`; `command/FCCommands.java:182` |
| A base falls when its heart block is gone (`checkHearts` every 100 ticks, `onHeartRemoved` at once). | `campaign/CampaignManager.java:65-85` |
| Chunks: `forceBase` force-loads a base's MIN/MAX box (ticking); an NPC away from its base (not `deepInside`) holds a ticking 3 x 3 chunk area (a hero in flight 5 x 5). | `util/ChunkLoading.java:59-72, 75-125`; `campaign/BaseState.java:206-213` |
| The home area: within `homeAreaRadius` (64, Chebyshev) of a **standing settlement's** centre. Outside every home area a member is AWAY on its trip's plan; `Whereabouts.shiftPlan` (a shift's end plus the walk back) already exists for miners. | `campaign/RollCall.java:68-98`; `logic/campaign/Whereabouts.java:83, 204` |
| Guards walk to a random post (the gates' inner sides, the spawn, the station stand, the staging chest), all on the ground, and back to the home storehouse every 6000 ticks. | `work/GuardJob.java:132-161` |
| Fighters never break a block that is a standing base's planned block (`planIndex`), nor a block with a block entity. A stuck NPC digging out (`DigOut`) and a worker's dig (`WorkSafety.mayDig`) never break a standing base's planned block either; all three loop over `data.bases` only. | `combat/Reach.java:45-70`; `npc/DigOut.java:469-474`; `work/WorkSafety.java:55-60` |
| The faction knows the 32 x 32 sectors its scouts' delivered reports cover (`explored`). Report kinds are saved by name and the map's marker kinds follow their order, so new kinds are appended. `Report.base()` is true for ENEMY_BASE and LAIR only; recon orders read it. | `campaign/FactionState.java:68-69`; `campaign/Report.java:19-28, 130-132`; `campaign/ReconOrders.java:226` |
| `SiteFinder.evaluate` reads the `WORLD_SURFACE_WG` and `OCEAN_FLOOR_WG` heightmaps through `getChunk(x, z, SURFACE, true)`, on the server thread. A chunk never generated is generated up to SURFACE there and then (terrain only, no trees). A chunk already generated in full is read from disk whole, and on it the "WG" heightmaps read the live surface as last saved: trees and buildings included (`ImposterProtoChunk.fixType`). It is cheap only at the campaign's start, when nothing is generated yet. | `structure/SiteFinder.java:54-89`; `mcsrc:net/minecraft/world/level/chunk/ImposterProtoChunk.java:112-128`; `mcsrc:net/minecraft/server/level/ServerChunkCache.java:211-248` (`getChunkFuture` blocks when called on the server thread, `managedBlock`, and runs the load off it only when called from another thread; the ticket it adds, `TicketType.UNKNOWN`, lasts one tick, `TicketType.java:19`) |
| Starting settlements stand at least 150 blocks apart, centre to centre (a lair at least 100 from any other start); the live checks start with `fc start 256`. | `campaign/CampaignStarter.java:192-199`; `tools/setup_server.sh:35` |
| The war council's soldier census is an entity search of the home's MIN/MAX box (40 blocks above and below); the party is drafted from the ordinary soldiers in it. The garrison cap (12) and the ranged share count roles by name: swordsmen and axe fighters, archers and crossbowmen. | `campaign/FactionDirector.java:846-860` (census and party; `1150-1153`, the operators' `/fc admin raid`, drafts the same way), `171-172` and `244-253` (cap and share) |
| A player is sent the NPCs within the lesser of their tracking range (10 chunks, 160 blocks, scaled on a dedicated server by `entity-broadcast-range-percentage`, default 100) and its view distance times 16 (the player's own setting, clamped to the server's), across the ground. The server's default view distance is 10 and a client's default render distance 12; the live checks' server runs view distance 6: 96 blocks. | `mcsrc:net/minecraft/server/level/ChunkMap.java:812-814, 1296-1331`; `mcsrc:net/minecraft/server/dedicated/DedicatedServer.java:582-584`; `mcsrc:net/minecraft/server/dedicated/DedicatedServerProperties.java:83`; `mcsrc:net/minecraft/client/Options.java:1107-1112`; `registry/ModEntities.java:19, 27`; `tools/setup_server.sh:29` |

### 1.1 Sight today

Every look below that has a line of sight casts a ray from the eye against blocks' collision shapes, so height already
counts physically (rays from higher up clear walls and trees). What height does not change are the fixed caps.

| Look | Where | Range | Who |
|---|---|---|---|
| Passing look at a base | `campaign/BaseWatch.java:43, 67-91` | 64, horizontal, to the centre | a scout on a trip; where a base is and that it stands, no count |
| Recon sample (the focused watch) | `BaseWatch.java:107-121, 131-136`; `logic/campaign/ReconRules.java:67-77`; `logic/campaign/ReconOptic.java:28, 35` | 72 with the eyes, 96 with a spyglass **in use** (`work/ReconOptics.java:44`, `inUse`); a lair 72 whatever is carried; standoff 61; pillar at most 20 | a recon scout on an order; the only input to the council's estimate. Its soldier box is the walls plus 8, **12 up and down** |
| A raider sees a fall | `BaseWatch.java:45, 314-321` | 48, 3D | ruins known only where seen |
| Sightings at home | `campaign/EnemySightings.java:98-134` | witness range 32 from the 4 nearest members, inside the home area | soldiers and heroes at our walls (`Sightings.Source.HOME`) |
| Sightings in the field and on a watch | `EnemySightings.java:56, 190-214, 234-250` | 64 horizontal, 24 up and down | scouts, carried home (`FIELD`, `WATCH`) |
| The alarm box | `campaign/FactionDirector.java:467-492` | the walls plus 4 (`BaseLayout.HALF`), from 12 below the yard's floor to **17 above it** (`center.y + 1 + FightMobility.ALARM_UP`); an entity whose feet stand 17 or more above the floor is outside it | runs every 20 ticks for loaded settlements |
| Noticed, approaching | `FactionDirector.java:619-656`; `logic/hero/FightMobility.java:253-255` | 24, 3D, the 4 nearest members, line of sight; heard within 3 | an intruder becomes known |
| A strike on us | `FactionDirector.java:541-559` | the alarm's intruders only | `FactionState.struck`, which opens the counter-attack window |
| Soldiers' target search | `npc/FactionNpc.java:137, 190-196`; monsters on NPCs `event/FCEvents.java:82`; `mcsrc:net/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal.java:54-72` | follow range 48; **a box only 4 blocks up and down for mobs**, while players are found by distance alone | an NPC 6 or more blocks above a soldier is never picked; a player there is |
| Archers | `combat/NpcRangedAttackGoal.java:16-18, 121` (the range), `130, 144, 155` (the 3D test) | 16 (bow), 20 (crossbow), 3D. A target out of range is walked toward (`pursuit().approachRanged`, 144-146); a melee enemy close by is kited away from (`safeAway`, 100-113, 133-143) | who is shot |
| The lookout talent | `hero/HeroTalents.java:236-268`; `logic/leader/Talents.java:104` | 32 / 40 / 48 by tier | calls fighters near; one faction line a minute, only from a home area |
| The Hollow's sense | `LairRuntime.java:146-196` (`senseRange`, `sensed`; `FactionDirector.java:1403-1410` when this was written); `docs/design/lair_energy.md` 3.4 | 300 when this was written; since lair_energy T5 (2026-12-03): 96 + 5 per standing block of the spire's column, at most 256, horizontal (300 in 3D with `war.lairEnergy` false), **no line of sight** | the kept exception |

Vanilla facts (checked in `mcsrc`):

* `LivingEntity.hasLineOfSight` goes eye to eye, returns false beyond 128 blocks, and is stopped by any block with a
  collision shape, glass and leaves included (`mcsrc:net/minecraft/world/entity/LivingEntity.java:2969-2979`).
  `BaseWatch.clear` applies the same 128 to a point (`BaseWatch.java:324-330`).
* `Level.getBlockState` loads a full chunk on demand, so a long ray through a chunk nobody holds loads it on the server
  thread (research brief; `mcsrc:net/minecraft/world/level/Level.java`, `getChunk`).
* The spyglass is used for at most 1200 ticks a use and zooms the client's view by `ZOOM_FOV_MODIFIER` 0.1
  (`mcsrc:net/minecraft/world/item/SpyglassItem.java:12-13, 20-21`; `mcsrc:net/minecraft/client/player/AbstractClientPlayer.java:94-95`).
  At the default field of view (70 degrees, vertical; `mcsrc:net/minecraft/client/Options.java:579-590`) that is a view 7 degrees high and
  about 12 wide on a 16:9 screen, about 6 degrees either side of where the player faces; at the widest setting (110),
  about 10 either side. It magnifies; it does not extend the render distance or entity tracking. A recon scout raises
  it again when a use runs out (`work/ScoutJob.java:2099, 2113`). Stopping a use is immediate (`stopUsingItem` clears it
  at once, `mcsrc:net/minecraft/world/entity/LivingEntity.java:3242-3254`).
* Any hit from an entity pushes the one hit (`LivingEntity.hurt` calls `knockback(0.4, ...)`,
  `mcsrc:net/minecraft/world/entity/LivingEntity.java:1225`), so a watcher on an open platform's rim can be knocked off,
  player or NPC alike.
* A bell's ring is heard by living things within 32. A bell rings from a hand (`attemptToRing` takes any entity), a
  redstone signal, a projectile and a wind charge's burst; the ringer is named only for a hand or a player's projectile
  (`mcsrc:net/minecraft/world/level/block/BellBlock.java:73-77, 85-89, 136, 224-226`). Only an explosion that
  triggers blocks rings it (`Explosion.canTriggerBlocks`: a wind charge), so a TNT or creeper blast never does; it
  can break the bell instead. Goat horns sound over 256 blocks;
  a campfire on a hay bale makes a signal smoke that only the client draws (the vanilla-coverage audits of 2026-11-26,
  from `BellBlockEntity`, `Instruments` and `CampfireBlock`). Bells have no recipe (the armorer, the weaponsmith and the
  toolsmith sell one for 36 emeralds, `mcsrc:net/minecraft/world/entity/npc/VillagerTrades.java:429, 443, 469, 481, 496,
  510`); goat horns come from pillager outpost chests and ramming goats. A campfire is placed **lit**
  (`mcsrc:net/minecraft/world/level/block/CampfireBlock.java:133-141`), and a signal fire is a campfire on a hay bale
  (155-156).

## 2. The building catalogue

### 2.1 How a strategic building is made: templates

A strategic building is a **template**, the ROADMAP's Phase 3 row "Procedural buildings from templates" made concrete for
the buildings here. A template is pure data and pure rules (`logic/structure/BuildingTemplate`, no Minecraft classes):

| Field | Meaning | Watchtower |
|---|---|---|
| purpose | what it is for (sight, signal, storage, rest, defence) | sight, signal |
| parts | named parts generated in order, bottom up | ground, shaft, stair, column, platform, signal, standard |
| size range | the ranges a site may pick from | footprint 5 x 5; platform height 8 to 16 (default 16). Not higher: the vision rule counts height only to 16, and a home platform above 16 would put whoever stands on it above the alarm box (section 1.1, 17 above the floor) |
| material roles | WALL, FRAME, FLOOR, STAIR, LIGHT, SIGNAL, STANDARD: each role names the builder's material group it takes | WALL = stone group; FLOOR = planks; STAIR = stone stairs; LIGHT = torches |
| style | the role-to-block mapping: today `faction.style` (`BaseLayout.java:48-53`); when leaders are built (ROADMAP Phase 4, L4) the leader's base style (`logic/leader/BaseStyles`) | cobblestone walls and oak floor by default |
| terrain fit | the site rule and the ground preparation (section 3.2, 6.4) | a 9 x 9 pad levelled by hand; foundations at most 4 deep |
| marks | named cells the game reads: the door, the watch cell, the rim posts, the platform box, the signal cell, the standard, and every block's standing cell | as section 3.1 |

`TemplateGen.plan(template, size, style, origin)` turns a template into a `Blueprint` the builder follows, in the same
deterministic way as `ProjectLayouts` (the saved `Project.placed` index stays valid after a reload). A `Project` saves
only its type and origin today (`campaign/Project.java:30-39`) and its plan is rebuilt from them and the faction; a
templated project also saves its template, size and style, so that a later change of style (a leader's, L4) cannot
reorder a plan half built.

**The buildability rule.** A plan is accepted only when the pure check `TemplateCheck` proves two things on its cell grid:

1. **Climbable**: a walking path exists from the door to the platform, every step at most 1 block up, with 2 blocks of
   headroom over every standing cell and 3 over every cell the path climbs **from** (vanilla's `tryJumpOn` needs the
   walker's own column clear from its feet to the new floor plus its height, `WalkNodeEvaluator.java:293-322`; heights
   checked for 1.98, the tallest hero). No ladder: vanilla's pathfinding never climbs one (`WalkNodeEvaluator`), and a
   ladder link for NPCs is a later item (`vanilla_coverage.md`).
2. **Buildable**: in plan order, every block carries a **standing cell** that already exists when it is placed, from
   which the block lies within a player's reach (4.5 from the eye, 1.62 above the cell, to the nearest point of the
   block: vanilla's `block_interaction_range`, `Player.java:231, 2229-2231`), the cell is not the block's own cell or the
   cell above it, and no placed block cuts off the builder's way out (the door stays open until last, as the house plan
   does today).

Both are unit-tested for every template and every size and style (section 10.1). The game side must then follow the
proof: for a templated project the builder walks to the block's standing cell (`goTo(stand, 0.5)`), not "within 4.5" of
the block, because `NpcNavigator.within` measures from the feet with 4.5 across and 4.5 up or down
(`npc/NpcNavigator.java:129-136`) and the pathfinder would choose the place (task ST2). This is what lets the builder
raise a 16-high tower at player speed with nothing new in its navigation: it walks up the stair it has just built.

**Terrain fitting.** A site is scored with `SiteFinder.evaluate` (heightmaps at chunk status SURFACE; see section 1 for
what that costs once the land is generated). The plan's first part prepares the ground by hand: the builder breaks the
natural blocks in the pad **at player speed with the right tool and keeps their loot-table drops** (`BlockWork.breakNow`,
`work/BlockWork.java:209-225`), and fills holes under the footprint with stone down to solid ground. Today's
`BuilderJob` does not do this for a block in the way: it removes it after `speed()` ticks whatever its hardness and
keeps the block's own item (`BuilderJob.java:628-637`); task ST2 sends every project's clearing through `BlockWork`
(a fix of an older gap, named here because a post's pad on a hillside is mostly stone and dirt). A site that needs more
than 4 blocks of foundation is rejected when it is chosen. Nothing is placed at once.

**Where a building's record lives.** A building inside a base is a `StructureRecord` of that base (repairs, fighters'
`Reach` protection, the builder's lists, all as today). A building at an outpost is a record of the outpost (section 6).
A tower of either kind also has a `TowerState` (section 3.4).

### 2.2 The catalogue

"Defence boost" marks a building that makes a base harder to take. The owner keeps the hard defence as it is
(2026-11-25), and the knowledge live check saw 2 of 15 settlement raids take their target (HANDOFF section 6). These
rows were "defence boost, owner's call" until the owner answered question 5 on 2026-12-02 ("allow them"). Five rows
move to **allowed**: the wall walk, the gatehouse, the moat, the dispenser traps (as a lead default reads "traps",
section 13, reading 3) and the golem post. The owner's second answer of the same day (section 12) made traps the work
of a new specialist, the trapper (`trapper.md`), and a separate message allows, as the lead reads it, defenders' lava,
piston gates and obsidian walls under the same rule. Their designs are 2.3.

**The pairing rule** (option (b) of sent item 4, which the owner answered "allow them"): allowed "at outposts and towers
now, and at the main base only together with an attack tool that counters each one". The plan reads "together with" as:
the counter lands in the same wave as the building, or already exists when it lands, and each pairing is checked in a
campaign judged by `tools/warcheck.py`'s launch table, as other fight-changing batches are (section 13, reading 2). So
the TNT breach (Phase 2, `breaching.md` X1 to X3), which comes a phase before these buildings, meets it. The counters
available are the TNT breach and shears on tripwires (`vanilla_coverage.md` T8's port, in wave 2B; raiders who take
shears to a wire they know of are PROPOSED, `trapper.md` TP3); `trapper.md` 3.6 adds other PROPOSED ones (raiders'
leather boots and water buckets, the pickaxe breach) with their tasks, and section 13 copies its table. Ladders over a
wall (`vanilla_coverage.md` U1 with `breaching.md` 13's scaling) and ender pearls thrown over a wall
(`vanilla_coverage.md` S3) are attack-side tactics of `breaching.md` 13 that stay the owner's pick, so they count as
counters only once the owner picks them. Each building's own design names the counter it is paired with. The hard
defence holds, since no main-base item comes without its counter. None of these is in the first build (ST0 to ST5). What
"traps" covers follows the owner's second answer and, for lava, his separate message, as the lead reads them (section
13, reading 3): the kinds a trapper makes (`trapper.md` 3.3, TK1 to TK7), lava traps among them (R5); TNT only as the
trapper's bait, placed beyond 16 blocks of the walls and inside the home area (owner, 2026-12-03, `trapper.md` 11,
question 2; `trapper.md` 4.2); TNT under a plate or a wire stays out everywhere (`trapper.md` TX3, lead default, shown
to the owner on 2026-12-03 and not overruled). Section 13 is the one list of what the answers leave open ("together
with", traps outside the walls, archers' reach from height); traps outside the walls are the owner's decision since
2026-12-03 (`trapper.md` 11, question 1).
Nothing vanilla is ever behind a tech level; the mod's own buildings (the radio tower, the lab) may be. The owner's
second answer adds (verbatim): "Also, everything is subject to more automatic and advanced stuff with in mind of the
future tech update". The lead reading (R4): every building here is built now in its basic, player-like vanilla form
and leaves room for more automatic and advanced versions in the tech tree (6.12 lists some, PROPOSED); nothing vanilla
moves behind a tech level.

| Building | Purpose | Vanilla blocks and cost (default size) | Builds / staffs | What it changes | Phase | In this design |
|---|---|---|---|---|---|---|
| **Watchtower** (home) | sight over the yard and the approaches; early warning; a recon vantage when an enemy is near | about 261 stone, 7 cobblestone stairs, 22 planks, 5 torches, 1 door (section 3.1) | builder / one lookout | sight (section 4), sightings and the alert (5.2) | 3 (first slice) | **designed**: ST2 to ST7 |
| **Tower post** (an outpost) | the same tower 80 to 104 blocks out toward a known enemy | the watchtower plus a site chest, a sign as its standard, a campfire on a hay bale | builder (far build) / two lookouts in shifts | sight beyond the home area, signals, sightings carried home, a vantage | 3 | **designed**: O1 to O5 |
| **Signal fire** | one fact by sight: "enemies near here now" | a campfire (3 logs, 3 sticks, 1 coal or charcoal) on a hay bale (9 wheat); new craft rows with vanilla's recipes; flint and steel (flint, iron) to light it, a shovel to douse it | builder / the lookout | knowledge (5.3) | 3 | **designed**: ST7 |
| **Goat horn** (carried) | one fact by sound over 256 blocks | a goat horn (pillager outpost chests, goats); no recipe | the lookout, when the storehouse has one | knowledge (5.3) | 3 | **designed**: ST7 |
| **Alarm bell** *(addition)* | a warning made audible: players at home hear what NPCs are told; at a post, its staff hear it | a bell, bought by the trader from a smith villager (36 emeralds; no recipe) | builder hangs it on the plaza / the nearest member who heard a call or was told of the alarm walks to it and rings it | it carries the alert to every member within 32 of the plaza, players included. A ring is read from the world, whoever rang it; no wire runs to it, so it rings only from a member's hand or a stranger's hand, arrow or wind charge (R2; the owner's decision since 2026-12-03, `trapper.md` 11, question 5; the 32 PROPOSED; who rings it a lead default; 5.2, 5.3). The alarm's "told" rule for intruders stays (the yard's corners are beyond its 32); at a post only once posts keep more than one on duty | now (plaza), 3 (posts) | **designed**: ST7. Not near the home hero: a hero's bell weak point has no faction check |
| Wall walk and corner towers | archers and guards on the walls | stone stairs up the inside of the wall, a walk 2 wide | builder / guards | the wall top is reachable by everyone, raiders included | 3 | **allowed** (question 5): a main-base wall, so only with its counter. Ladders (`vanilla_coverage.md` U1) are the one named, and scaling a wall with them is still the owner's pick (`breaching.md` 13), so for now no settled counter is named (section 13). A guard posted on it may pour lava over the outer face where 2.3's checks pass (at a main base only within 3 of a gate, `trapper.md` 3.2) |
| Gatehouse | gates raiders cannot open by hand | iron doors (6 iron each), a lever and a stone plate inside; or a **piston gate**: 4 sticky pistons (each 3 planks, 4 cobblestone, 1 iron, 1 redstone and a slime ball), a lever and redstone dust inside (2.3); a gatekeeper | builder / a guard (the gatekeeper) | today soldiers open every gate; this would stop them | 3, with breaching (Phase 2 X1 to X3) | **allowed** (question 5): at the main base only together with its counter, the breaching of the Phase column (a Phase 2 counter meets "together with" for a Phase 3 building, the plan reading: section 13, reading 2). A piston gate, allowed by the owner's "Lava piston gates and obsidian walls is ok too" (the lead reading R5), has the same counter; a guard in the gatehouse may pour lava over the gate where 2.3's checks pass |
| Obsidian facing *(the owner's message of 2026-12-02, the lead reading R5)* | a gate frame or wall face that TNT does not break | obsidian: cast by a miner with water on lava, or mined with a diamond pickaxe (about 16 a gate) | builder / none | a breach must go round it | 3, with casting (wave 3E) | **allowed** (the lead reading R5 of "obsidian walls", faced gates included; the owner's decision since 2026-12-03, `trapper.md` 11, question 4): at outposts and towers now; at the main base only with its counter, the TNT breach through a wall cell beside the gate; a full ring waits for the pickaxe breach (2.3; `trapper.md` 3.5) |
| Palisade and ditch | a fence ring round a post | fences and a 1-deep ditch | builder / none | slows walkers at a post that has no walls | 3 | later, posts only |
| Moat, magma or bubble ditch | a water ring; a ring of lava only where `trapper.md` 3.5 allows it (2.3) | water, magma (Nether), soul sand | builder / none | a strong defence | 3 | **allowed** (question 5): at outposts and towers; at the main base only with its counter, and none is settled yet (the TNT breach is none: a charge in water breaks nothing; section 13). The water moat is the "moats" of sent item 4; a magma or bubble ditch (water over magma or soul sand, `vanilla_coverage.md` U8's bubble columns) counts as a moat only as the plan reading, which the owner may overrule (section 13, reading 3); U8's magma gateway floor is no moat and stays the owner's pick |
| Tripwire alarm | an approach that rings the post's bell in the dark | string, tripwire hooks (iron, stick, planks), a bell or note block | the trapper (`trapper.md` 3.3) / none | the post's staff within 32 hear the ring and look that way; a warning starts only if they then see enemies (R2, 5.2), and home learns only from a signal lit on sight. No wire runs to the home bell. A wire ringing only a post's bell, and the staff warning only on seeing enemies, are the owner's decision since 2026-12-03 (`trapper.md` 11, question 5). An NPC with shears must disarm a wire as a player does | 3 | later, posts only |
| Dispenser traps | arrows or fire on a wire | dispensers (7 cobblestone, bow, redstone), arrows | trapper / none | a defence | 3 | **allowed** as a defence (question 5): at outposts and towers; at the main base only with its counter (`trapper.md` 3.6: for TK2, shears on the wire, T8's port in wave 2B with raiders who disarm a wire they know of, PROPOSED TP3; for TK3, stepping round or breaking a spotted plate, PROPOSED TP3; for TK6, the TNT breach's bypass by the gate-only rule, settled, and raiders' water buckets, PROPOSED TP7). The trapper builds them with its other kinds (`trapper.md` 3.3: TK2 and TK3, TK6 with lava; section 13, reading 3), and writes each in the trap register; TNT under a wire or a plate stays out (`trapper.md` TX3); vanilla, so never gated |
| Golem post | an iron golem holding a gate or a post | 4 iron blocks and a carved pumpkin (36 iron) | builder / none | a defender that a rival counts only through a recon | 3 | **allowed** (question 5): at outposts and towers; at a main-base gate only with its counter. The golem taking the faction's side (`vanilla_coverage.md` M17, an addition beyond vanilla) is the plan reading of "golems"; the owner may overrule it |
| Barracks | beds for soldiers near the gate | a house variant (bedrolls) | builder / none | housing only (houses already do it) | 3, templates | later (a template variant) |
| Armoury | a second store for weapons near the gates | chests, item frames | builder / none | logistics only (the storehouse already has a weapons pair) | 3 | not needed now |
| Stable and paddock | tamed horses for scouts and messengers | fences, a gate, hay bales, water | builder / the animal carer | trips at a horse's speed; the roll call plans at the ride's speed | 3, with mounts | later (`vanilla_coverage.md`) |
| Supply depot | a cache on a long road | chests or barrels, a roof | builder / none | shorter trips for raids and far work | 3, far-apart starts | later (an outpost kind, 6.12) |
| Bridge | a crossing on a road to a post | planks, fences, logs | builder / none | shorter, safer walks | 3 | later (NPCs already bridge gaps when stuck) |
| Forward camp | a raid's rally point near a far target | bedrolls, a chest, a campfire, torches; struck after | the raid party | rest and food before an assault | 3, far-apart starts | later (an outpost kind, 6.12) |
| Work camp | a far miner's or woodcutter's camp | bedrolls, a chest, a crafting table, a campfire | builder / the workers | fewer walks home | 3, far-apart starts | later (an outpost kind) |
| Waystation, trading post, portal post | a horse change on a long road; a post by a village; a guarded Nether portal | see `vanilla_coverage.md` | builder / keepers | logistics, trade, the Nether | 3 | later (outpost kinds) |
| Lighthouse | a coastal tower | the watchtower template with a light at the top | builder / a lookout | the same vision rule; a style for a shore site, nothing more | 3 | a style variant of the tower |
| Radio / communication tower | reports known when sent | the mod's own blocks; may need a tech level once the tree exists (Phase 6) | builder or engineer / none | **when** a faction knows, never **what** (`recon.md` 5.6) | 3 (ROADMAP row) | not here; a post is where a relay would stand |
| Lab | research | the mod's own | engineer / researchers | the tech tree | 6 | not here |

### 2.3 Lava, piston gates and obsidian walls (the owner's separate message, 2026-12-02)

The owner wrote in a separate message (verbatim): "Lava piston gates and obsidian walls is ok too". The lead reading
(R5): defenders' lava (a hand pour from a bucket, and lava in traps such as a dispenser that places lava), piston gates
(vanilla sticky-piston gates closed from inside) and obsidian walls, read as covering obsidian-faced gates too (owner,
2026-12-03, `trapper.md` 11, question 4), are allowed under the same rule as the other defence buildings: at outposts
and towers now, and at the main base only together with an attack tool that counters each one. Lava traps are the
trapper's (`trapper.md` 3.3, TK6). The counters are `trapper.md` 3.6's (section 13 repeats its table), and its
combination check (3.2) refuses a main-base defence that would leave raiders no working counter. Everything here is
player-like: real lava carried in buckets, which flows, burns wood and hurts anyone, the faction's own members included;
obsidian cast or mined at player speed; pistons and redstone from vanilla recipes. The numbers are PROPOSED.

**The hand pour from the walls** (as `trapper.md` 3.4 sets it; who pours is the owner's decision since 2026-12-03,
`trapper.md` 11, question 3: "the guards and lookouts, who already count as soldiers; the trapper only fetches lava
and builds lava traps"; the checks and numbers below stay PROPOSED).
- *Who.* A guard posted on a wall walk or in a gatehouse over the attacked side, or a tower's or post's lookout on its
  platform. Each takes one lava bucket from the storehouse when the alarm or the alert reaches it
  (`trapper.guardLavaBuckets`, at most 2 a base). The trapper fills the buckets from lava its people saw and never
  pours.
- *When.* At least 2 enemy fighters within 4 of the foot of the column, none of its own people within 6 of it, and
  nothing that burns within 6 of the column or the foot. Never inside its own walls (`vanilla_coverage.md` X9). At a
  main base only within 3 of a gate, so the TNT breach keeps a dry wall cell (`trapper.md` 3.2).
- *How.* It places the source in the open cell just beyond the wall's outer face, at its own height, within a player's
  reach. The lava falls to the foot and spreads there: up to 3 cells from the column on flat ground in the Overworld
  (levels 6, 4, 2: `FlowingFluid.getNewLiquid` with lava's drop-off of 2; read, not run, `trapper.md` 1.2). The
  GameTest `trapLavaHandPour` (`trapper.md` 9.2) settles it. It picks the source back up after 200 ticks, or when the
  enemies leave.
- *Own wood and roads.* The burn check keeps the lava off them, and it decides where a pour can happen at all. Today's
  gates are oak doors, so no pour lies within 6 of one: a main-base pour needs a gatehouse with iron doors or a piston
  gate. The default tower's platform floor is planks (2.1, the FLOOR role), and a post's platform holds a campfire on
  a hay bale and a wooden sign, so neither is a pour post until a style with a stone floor exists. The home tower's
  foot is inside the walls, so its lookout never pours.
- *Equal treatment.* A player defender may pour as the guards do; a player raider meets all of it. Raiders answer with
  the TNT breach away from the gate (settled, Phase 2) and, PROPOSED, with water buckets (`trapper.md` TP7).

**Piston gates** (the gatehouse row of 2.2; the template is PROPOSED).
- *What.* The 2-wide, 2-high gateway is closed by four sticky pistons in its side walls, two on each side, each
  pushing a block of the wall's material across the opening. Redstone dust inside the wall links them to a lever on
  the inside face. The template fixes the circuit, and `pistonGateKeepsRaidersOut` proves it (10.2).
- *Cost.* 4 sticky pistons (12 planks, 16 cobblestone, 4 iron, 4 redstone, 4 slime balls), a lever (a stick and a
  cobblestone), about 8 redstone dust and 4 wall blocks. Slime balls are the short part: from slimes the guards kill, or
  bought from a wandering trader, who may offer one for 4 emeralds, at most 5 times (`vanilla_coverage.md` D7; checked
  in `VillagerTrades`, the wandering trader's list). Both slimes and the wandering trader appear only near a player
  (`vanilla_coverage.md` G4 and D7), so a base far from every player gets no slime balls, and its piston gate falls
  back to iron doors. With none in store, the builder builds iron doors instead.
- *Who builds it.* The builder, from the gatehouse template's piston variant, at player speed (task ST8).
- *Who works it.* The gatekeeper, a guard posted at the lever. The gate stands open by default. The gatekeeper closes
  it when the alarm or the alert reaches it, and keeps it closed while it sees an enemy fighter within 16 of the gate.
  It opens it for its own members it sees waiting at the gate when no enemy is in its sight within 16, and closes it
  once they are through. With no gatekeeper, the nearest guard inside does this.
- *Equal treatment.* Anyone inside may pull the lever: a player of any faction, or a raider who got in. A closed gate is
  a wall to every path search, and nobody outside can open it by hand, as with iron doors.
- *Counter at a main base.* The TNT breach (settled, Phase 2): a gate the path search cannot pass makes the council plan
  a breach 6 or more from it (`breaching.md` 6.1, 6.2). At outposts and towers it is allowed now (a tower's door, for
  example).

**Obsidian walls and faced gates** (a wall upgrade; the template is PROPOSED).
- *Material.* Obsidian cast by a miner with water on lava sources its people know (`vanilla_coverage.md` L9, wave 3E),
  or mined with a diamond pickaxe at player speed (9.4 s a block). There is no other source.
- *Who builds it.* The builder, as a facing template on a standing wall (task ST9). It breaks each outer-face block at
  player speed (the drop kept), places obsidian, and the base's plan records obsidian for that cell, so a repair puts
  obsidian back from stock. With none in stock, the cell waits.
- *What and when.* A faced gate is the outer face of the wall cells within 2 of a gateway and the course above it,
  about 16 obsidian a gate. It matters only round iron doors or a piston gate, since anyone opens an oak door. A
  cautious leader's answer to a breach (`breaching.md` 7.4) may face the side that failed.
- *Counter at a main base.* A faced gate: the TNT breach through a wall cell beside it, 6 or more from the gate
  (settled, Phase 2, with 3E's casting). A full ring: the pickaxe breach (PROPOSED, `trapper.md` TP8). Until it lands,
  the combination check refuses a full ring at a main base (`trapper.md` 3.2, 3.5). At outposts and towers: allowed
  now.

**Traps outside a main base's walls** (owner, 2026-12-03, `trapper.md` 11, question 1; `trapper.md` 3.1). Within 16
blocks of the walls box a trap is main-base defence and waits for its counter. Beyond that it is a field trap, allowed
now, and each kind still names its counter. The home tower is a tower (R1): a trap whose parts, and every cell it hurts,
lie on its stair or platform is tower defence, allowed now; a trap at its foot is in the yard.

## 3. The watchtower

### 3.1 The building

The default watchtower is a 5 x 5 stone shaft with a stair inside and an open platform on top. x and z are relative to
the tower's centre. **Heights:** y = 0 is the walking level of the ground floor (the levelled pad's blocks are at
y = -1), and a block "at y" fills y to y + 1, so one stands on a block at y with one's feet at y + 1. The platform's
walking level is H, so h = H.

| Part | Cells | Material role (default block) |
|---|---|---|
| ground | the 9 x 9 pad cleared and levelled by hand (at player speed, 2.1); holes under the 5 x 5 filled down to solid ground (at most 4). Inside the walls the yard is level already, and this part holds no block | stone |
| shaft | the 16 cells of the outer ring (x or z = +-2), blocks at y = 0 to H - 2, with a 1 x 2 doorway (y = 0 and 1) in the middle of the side facing the base's centre (or home) | WALL (cobblestone) |
| column | (0, y, 0), y = 0 to H - 2 | WALL |
| stair | the 8 cells round the column, numbered round from **ring cell 0, the cell just inside the door** (a side's middle cell). Step i (i = 1 to H - 1) is a block at y = i - 1 in ring cell i mod 8, so its top is at walking level i, each lap climbs 8, and a step has 7 blocks of headroom until the platform caps the last lap. Cell 0's first step is step 8, so the walker enters onto clear ground and climbs from cell 0 onto step 1. Edge cells (the even ones) take a stair block, corner cells (the odd ones) a full block | STAIR (cobblestone stairs), WALL |
| shaft lights | a torch on the column every 4 steps, so nothing spawns in the dark stairwell | LIGHT |
| platform | the 5 x 5 floor, blocks at y = H - 1 (walking level H), except the **3** cells over steps H - 1, H - 2 and H - 3 (the stairwell's mouth). Two cells are not enough: the climb from step H - 3 needs 3 clear blocks over its own cell (section 1, `tryJumpOn`), and a floor 2 above it stops every walker; the geometry check of this critique (section 14) found that failure at every H from 8 to 16 with 2 cells and none with 3. The walker leaves step H - 1 onto the floor over ring cell H mod 8. The **watch cell** is the floor's centre (the column's top): the open-view test and a site's view rays start there. A watcher does not stand there (below) | FLOOR (oak planks) |
| rim posts | the middle cell of each side of the floor. A watcher stands on the rim post on the side it watches: from the watch cell the floor itself hides the ground nearer than about 25 to 27 blocks (from the watcher) round a 16-high tower, 12 to 15 round an 8-high one; from a rim post it hides only the nearest 3 to 6 blocks on that side, and the shaft hides the far side's foot | none |
| platform edge | open: no parapet (a parapet a block high would hide the ground for some 40 blocks round from a watcher one cell in). Anyone on the rim can be knocked off by a hit, player or NPC (section 1). A style may add a roof on posts at least 3 high at the corners only if `TemplateCheck` still finds the view open (4.1) | none by default |
| platform lights | 2 torches on the floor at opposite corners | LIGHT |
| signal (posts; optional at home) | a hay bale with a campfire on it at a platform corner. A campfire is placed lit (vanilla), so the builder douses it with its shovel (its role tool, `npc/NpcRole.java:11`) at once, as a player would | SIGNAL |
| standard (posts only) | a wall sign with the faction's name on the outside face of the shaft's top layer (y = H - 2), on the side facing home, within a player's reach of the rim post above it; the leader's banner once banners exist (L4) | STANDARD (counts as 2 planks, `MaterialRules.java:73-75`) |

The default H is 16 (two laps). The template allows 8 to 16 (2.1). A platform below 6 gives no bonus (section 4.1).

**Cost of the default tower** (H = 16): 238 shaft blocks (16 x 15 less the doorway's 2) + 15 column + 8 corner steps =
**261 stone**, **7 cobblestone stairs** (two crafts at the table: 12 cobblestone, 8 stairs), **22 planks**, **5 torches**
(3 in the shaft, 2 on the platform), **1 door**. A post adds a chest (8 planks), a sign (2 planks), a campfire and a hay
bale. About 300 blocks: at 10 ticks a block about 3000 ticks of placing, a quarter of a day with the walking. The
stairs' 12 cobblestone must be cobblestone (the craft row takes that item), and the builder never takes the tool stones
below 24 (`BuilderJob.TOOL_STONE_RESERVE`, `BuilderJob.java:430-447`), so the director waits for **297** stone of the
stone group in store, at least 36 of it cobblestone, before it queues one (3.3). Every block comes from a group the
builder can already source, except the campfire and the hay bale (two new craft rows with vanilla's recipes, task ST2).
The counts for H = 8 to 16, the mouth and the blind distances come from the geometry check of this critique (section 14 gives its method).

### 3.2 Where the home tower stands: the inner ring

The home tower stands **inside the walls, with every cell of its platform within 12 blocks (Chebyshev) of the base's
centre**. This is not a matter of taste; it keeps the recon rules whole:

* `recon.md` 3.5's standoff of 61 rests on "no yard place within a guard's 48-block follow range sees the scout". A
  platform cell 12 out reaches 12.5 from the centre at its far edge, so it lies at least 61 - 12.5 = 48.5 blocks (across
  the ground) from every column of the band (49.5 on the west site), so nobody standing on the home tower can pick a recon scout as a target either, even after task ST0 lets the target
  search look up (section 4.8).
* Inside the walls it is in the alarm box, the forced belt and the home area: what its lookout sees is known at once,
  and it needs no chunk of its own. The alarm box reaches 17 above the yard's floor (section 1.1), so a platform of at
  most 16 keeps whoever stands on it, an enemy included, inside the box.

On the start layout two 5 x 5 sites qualify and are clear: **x -11 to -7, z -10 to -6** (north-west of the plaza,
between the plaza, the storehouse lot and the station) and **x 8 to 12, z -10 to -6** (north-east, clear of the staging
chest at (7, -5)). Checked against `BaseLayout.generate`: the nearest plan blocks are the lantern posts at (+-8, -11)
(one row north of the sites), the expansion lots from x = -14 and x = 14, and the staging chest's frame post at
(7, -4); the doors face the centre (east at x = -7, west at x = 8) and open onto clear yard. The director takes the
first that is clear: every cell of 5 x 5 x (H + 2) air or replaceable, no block entity, and no cell of the base's plan
in it but the ground floor's path or turf (`planIndex`). No expansion lot is used, so no bed is lost. A GameTest base
(`testHalf`) scales the ring to a quarter of its half.

Cost to the war: the tower is a 16-high block in the north of the yard, so an enemy recon from the north or west sees a
little less of the yard behind it. Task ST3 re-runs `recon.md` 3.3's coverage tables with the tower standing and adds
them to that section (the script that made them, `far.py`, with one more box).

### 3.3 Who builds it, and when

**When** (`FactionDirector.projects`, one more branch after the house and the storage expansion):

* the settlement stands and has no tower;
* its faction knows of at least one enemy settlement or lair (a delivered report): a tower watches for someone;
* no project is open, 2400 ticks passed since the last, and no house is needed now (houses come first);
* the store holds at least 297 stone of the stone group (at least 36 of it cobblestone) and 30 planks (or 8 logs: the
  floor's 22, a door's 6, sticks for the torches), so a tower is not queued to wait for materials for days;
* an inner-ring site is clear.

The leader knob "Watchtowers, wall extensions: priority by c" (`docs/heroes-v2/research/research-systems.md`, pure and
not read, `logic/leader`) is the later hook: a neutral leader gets exactly these conditions.

**How.** The builder runs the project exactly as a house (GATHER, CRAFT, DELIVER, FETCH, BUILD; `BuilderJob.check`, line 111),
from the home storehouse and staging chest. The plan comes from `TemplateGen` (the `WATCHTOWER` type gets its own plan
in `ProjectLayouts.plan`, which today hands it the house plan, `ProjectLayouts.java:23`; nothing saved has one, since
nothing ever queued it). In BUILD it walks to each block's standing cell in plan order and places from there (2.1);
the plan is ordered so that it stands on the stair it has just placed (the buildability rule). The stair takes it up;
no ladder, no scaffold, no teleport. If a walk to a standing cell fails, today's `goTo` digs or pillars its way out
(`work/Job.java:379-414`, `DigOut.shutIn` and `DigOut.step` at 399 and 405); on a tower that would cut the stair, so a templated project's walk that fails waits and
retries instead (`DigOut` never breaks a planned block of a standing base already, `npc/DigOut.java:469-474`, and
posts join that rule in O1). `finish` adds no bedroll (the plan has none) and records "Watchtower #id"; repairs then
follow as for any record of the base.

### 3.4 The tower record

`TowerState` (saved with its owner: a base's `towers` list, or the outpost's record):

| Field | Meaning |
|---|---|
| `platform` | the platform's box (the 5 x 5 floor cells, blocks at y = H - 1), the watch cell and the four rim posts |
| `groundY` | the tower's ground floor (its walking level), fixed when it is finished |
| `h` | the platform's walking level minus `groundY` (= H) |
| `open` | the open-view test's last result (4.1), rescanned every 1200 ticks while loaded |
| `profile` | the horizon profile (4.6), made once when the tower is finished |
| `owner` | the faction and the base or post that built it (presentation and repairs only) |

`Towers` is the index of every tower record whose platform floor still stands, **whoever owns it and whatever became of
its owner**. A tower is terrain: an enemy who climbs it, a player, or anyone after its faction fell, stands on the same
platform and gets the same rule. A floor cell that is broken no longer counts as platform; a platform whose floor is
broken under the watch cell no longer counts at all.

## 4. The vision rule

### 4.1 Standing on a platform

An observer (any `LivingEntity` the mod gives a sight: an NPC or a hero of any faction) is **on a platform** when its
feet cell is a cell just above a standing platform floor cell of a tower in `Towers`, and it stands there (on the
ground, not jumping or hovering above it). Then:

* **h** is the tower's platform height (`TowerState.h`). Below **6** the tower gives nothing: a platform must stand
  above the 5-high walls to see over anything a wall walk would not. Templates stop at 16 (2.1); the pure rule still
  counts any greater h as 16.
* The tower must be **open**. The open-view test casts 32 rays from the watch cell's eye, one every 11.25 degrees, each to
  a point 8 blocks out across the ground and 1 block below the eye, with the loaded-only clip of 4.6. The tower is open
  while at least **24 of 32** are clear. It is tested when the tower is finished and every 1200 ticks while its chunk is
  loaded. A player or an NPC who walls in or roofs over the platform closes it, and it gives nothing until opened again.
  `TemplateCheck` demands at least 28 of 32 for every template and style as designed, so that a little clutter (a
  campfire, a banner later) never closes it.

Why a built tower and not any height: question 1, decided by the owner on 2026-12-02 ("only for towers"): hills, dirt
pillars, trees and flying heroes give no bonus. In short, the recon rules are calibrated on pillars and hills that
get no bonus (`recon.md` 3.3 and 5.6); a general height bonus would change every recon pillar, every woodcutter's
scaffold and every hilltop at once. A tower is a building, its bonus a building's effect, open to anyone who stands
there.

### 4.2 The rule

For each sight range **R** a look uses (its value on the ground today, from the table in 4.4):

```
on a platform, eyes only:            R' = R x (1 + h/32)            h counted from 6 to 16: x1.19 to x1.5
a zoom tool in use, in its field:    R' = R x Z                     Z = the tool's zoom (spyglass 96/72 = 1.33)
on a platform with a tool in use:    R' = R x (1 + h/24) x Z        x1.25 to x1.67, then the zoom
then:                                R' = min(R', 120, V)           (a focused recon's reach: min(R', 100, V))
```

**V** is the most the server would send a player standing there: the lesser of 160 (the NPCs' tracking range, times
the server's `entity-broadcast-range-percentage` / 100) and the server's view distance times 16, read live (section 1;
a player whose own render distance is lower is sent less, but the rule takes the most a player there could be sent).
On a default dedicated server (view distance 10) and in single player at the default render distance (12) V is 160 and
changes nothing. On the live
checks' server (`tools/setup_server.sh:29`, view distance 6) V is 96, so the tower's eyes still reach 96 but a spyglass
adds nothing beyond that. O7 runs its live check at view distance 8 (V = 128) so that the rule is seen at its design
values; the lead edits `setup_server.sh` (task O6).

The tower's factor for a tool in use is larger than its factor for the eyes: the owner's "even more bonus to any zoom
type tool". The reason in the world: what height clears (trees, roofs, folds in the ground between the watcher and the
target) matters more the farther one looks, and a tool is what lets the eye use that distance.

Worked values (floored to whole blocks; the ceiling applied):

| Look (R on the ground) | ground, eyes | ground, spyglass in use | platform h = 8: eyes / spyglass | platform h = 16: eyes / spyglass |
|---|---|---|---|---|
| passing look, a lookout's sweep, a signal seen (64) | 64 | 85 | 80 / 113 | 96 / 120 (142 capped) |
| focused recon of a settlement (72; a spyglass row is 96) | 72 | 96 | 90 / 100 (128 capped) | 100 (108 capped) / 100 (160 capped) |
| a fall seen (48) | 48 | 64 | 60 / 85 | 72 / 106 |
| noticed and approaching (24) | 24 | 32 | 30 / 42 | 36 / 53 |
| a death witnessed (32) | 32 | 42 | 40 / 56 | 48 / 71 |
| the lookout talent (32 / 40 / 48) | 32 / 40 / 48 | 42 / 53 / 64 | 40 / 50 / 60 and 56 / 71 / 85 | 48 / 60 / 72 and 71 / 88 / 106 |

### 4.3 "Only when using it": the tool

The owner's rule of 2026-11-26 holds for every look, not only the recon's:

* **In use** means the item in the hand the observer is using, in vanilla's use pose (`LivingEntity.isUsingItem`; the
  spyglass's use lasts at most 1200 ticks). That is `ReconOptics.inUse` (`work/ReconOptics.java:44`) as built. A tool
  carried in the backpack, held lowered, or in the other hand gives nothing. Only a trip's planning reads what is
  carried (`ReconOptics.carried`, as today).
* **In its field**: the zoom applies only to a look whose direction (across the ground, to the target or to the base's
  centre) lies within the tool's **field** of where the user faces: **10 degrees** either side for the spyglass. A
  player's spyglass shows about 6 degrees either side at the default field of view and about 10 at the widest
  (section 1.1), so 10 is the most a player could see zoomed at once. (The first draft had 30, three to five times the
  real view: an NPC would have seen zoomed across 60 degrees in a glance.) A recon scout faces the target's centre, so
  the built recon sample is unchanged. Looks outside the field use the eyes' range (with the tower's eyes factor).
* **A shooter cannot scope.** Vanilla uses one item at a time; an NPC raising a spyglass has lowered its weapon. Stopping
  the spyglass's use is immediate, but the bow then needs its full draw (20 ticks) before a full-power shot. Fight
  ranges never take a zoom (4.4).
* **Extending the rule is a change.** Today only the recon sample reads `inUse` (`BaseWatch.java:110`). This design
  applies the same rule to the other looks in 4.4; a look that was 64 with a spyglass held is still 64 unless it is
  raised and pointed.

**The record.** `ReconOptic(id, item, name, sight, share, techLevel)` keeps its fields and gains one, **field** (degrees
either side; 180 means all round), and one derived value, **zoom** = `sight / ReconRules.SIGHT`:

| Row | sight | zoom | field | tech level | Status |
|---|---|---|---|---|---|
| the eyes | 72 | 1 | 180 | none | built |
| the vanilla spyglass | 96 | 1.33 | 10 | **never** (vanilla) | built; the field and zoom added by ST1 |
| binoculars (Phase 6) | 96 (the 128 line caps the reach) | 1.33 | 20 (a placeholder: binoculars show a wider view than a spyglass) | the mod's, so gated | placeholder: what they give beyond a spyglass is Phase 6's to set (`recon.md` 5.6) |
| a rifle's scope (Phase 6, the owner's "sniper rifle") | the rifle's | while the rifle is aimed | narrow | with the rifle | placeholder: the scope is part of the weapon, so aiming the rifle is using it; it may extend that rifle's own target search while aimed, which is Phase 6's balance |

The class keeps its name (a report saves the row's id). Placeholder rows go into BALANCE.md only when built.

### 4.4 Which sights take it

| Sight (today) | Tower factor | Tool zoom | Why |
|---|---|---|---|
| Passing look at a base (64) | yes | yes, in use and in field | it tells where a base is and that it stands, never a count |
| Focused recon (72 / 96) | yes, capped at 100 | yes (as built) | 4.5 and section 5.4; a lair is still watched from the ground with the eyes' 72 (`BaseWatch.reconSight`, `recon.md` 3.7), whatever tower or tool |
| Sightings in the field and on a watch (64) | yes | yes | the lookout's sweep is built on them (5.2) |
| Sightings at home (32, the 4 nearest members) | yes, for whoever of them stands on a platform (in practice the lookout); no change for anyone on the ground | no | the home rule stays; a lookout's own sweep (64-based) adds to it |
| A fall seen (48) | yes | yes | ruins are known where seen |
| Noticed and approaching (24) | yes, for whoever stands on a platform | yes | the base's eyes; what is noticed is still only what is inside the alarm box (or an approaching hero, as built). From a home tower at 12 from the centre, 36 covers most of the yard: intruders the ground could not see are now handed to the guards. That is a defence effect of the lookout, named in question 3; it was not in the text sent to the owner (sent item 2a), so it is the plan reading of the lookout the owner accepted on 2026-12-02 (section 12) |
| A death witnessed (32) | yes | yes | a death seen is seen (`missing_npcs.md` 4); the witness still carries the news home if it is away |
| The lookout talent (32 to 48) | yes, for its line and for the alert | yes | its call to fighters (`Alerts.callGuards`) keeps the ground radius: no fighter is sent farther out (question 2) |
| Soldiers' target search (48), archers (16 / 20), an airborne hero (24), a hero's own search (12 to 28), the crowd sense (16) | **no** | **no** | fight ranges never take the tower factor. The farther reach a player's arrow gets from height comes with ranged parity (`vanilla_coverage.md` W3, the owner's yes of 2026-12-02, landing with the TNT expert in Phase 2), not from this rule (a lead default, section 13, reading 4). ST0 changes how two of them are measured, not how far they reach (4.7) |
| Structures (48, no ray), the home area, the alarm box, the Hollow's sense | no | no | not sights, or a sense (section 7.5) |

### 4.5 The ceiling and the 128-block line

Vanilla's line of sight ends at 128 blocks, eye to eye (`LivingEntity.java:2975`), and `BaseWatch.clear` stops the same
way. The rule's caps sit under it:

* **120 for a look at an entity or a point** (across the ground). A platform's eye stands at most 17.6 above the tower's
  ground (h 16, the template's top, plus the eye). A target 1.6 tall on the same ground level is 16 below: at 120 across,
  the ray is sqrt(120^2 + 16^2) = 121.1 long. The ray stays under 128 for a target down to 44 blocks below the eye
  (sqrt(128^2 - 120^2) = 44.5); deeper than that, vanilla's own check fails, which is physics, not a rule.
* **100 for a focused recon** (across the ground, from the target's centre to the watcher). The yard's farthest grid
  point lies 22 beyond the centre (`half - 2`) and up to 22 + 8 to the side for a column off the axis (`ReconRules.LATERAL`
  8): sqrt(122^2 + 30^2) = 125.6 across; the grid's points stand 1.5 above the yard's floor (`BaseWatch.java:156-166`),
  so a 16-high platform's eye on ground level with the yard is 16.1 above them: 126.6. Under 128, so every point the
  grid has can be seen from 100. A tower on ground higher than the target's floor by more than about 8 loses the
  farthest corner point, as a pillar would; the coverage rule (8 of 25 and the middle) absorbs one point.
* The spyglass's own 96 stays the recon's reach on the ground (`recon.md` 5.6): from 96 the yard's far side lies within
  about 120.

### 4.6 Rays never load chunks: the loaded-only clip and the horizon profile

A longer reach would make rays cross chunks nobody holds, and `Level.getBlockState` loads a chunk on demand on the server
thread. `lair_energy.md` 3.4 refused a seeing spire for that reason and because a rule that skips unloaded chunks
"would make the rule depend on which chunks happen to be loaded". A tower differs in three ways, and the rule below keeps
it independent of loading:

* both ends of a ray are loaded: entities exist only in loaded chunks, and the watcher's own chunk is loaded (a base's
  belt, or a post lookout's traveller area);
* rays are at most 120 blocks, not 100 to 256;
* the tower keeps a physical line of sight, measured the same way every time.

**The rule.** Every look that takes a tower factor or a zoom (that is, every look longer than its ground value) uses
`LoadedClip`: it walks the ray chunk by chunk with `getChunkSource().getChunkNow(x, z)`, never `getChunk`. In a loaded
chunk it tests blocks exactly as `ClipContext.Block.COLLIDER` does. In a chunk that is not loaded it tests the ray
against the tower's **horizon profile**: the surface height (`WORLD_SURFACE_WG` read at chunk status SURFACE, as
`SiteFinder.evaluate` reads it) sampled along 64 directions every 4 blocks out to 120, taken once when the tower is
finished and saved with it (64 x 30 heights, about 2 kB as bytes relative to the tower's ground). A ray below the
profile there is blocked; above it, it is clear. Taking the profile reads about 15 x 15 chunks, and that is not free
(section 1): a chunk never generated is generated up to SURFACE by the read, and a chunk generated in full is read
from disk whole. So the profile never reads a chunk with a blocking call on the server thread. It holds a ticket of
the mod's own on each chunk it needs, at the level of status SURFACE (loaded, never ticking, never forced), at most 2
new chunks a tick; the load or the generation runs on the worker threads; it reads the heightmap once the chunk has
reached SURFACE and then drops its ticket. Vanilla's `getChunkFuture` is not enough by itself: on the server thread it
blocks until the chunk is there, and the ticket it adds lasts one tick (section 1). The tower counts as open but
profile-less, and treats unloaded chunks as blocked, until the profile is complete (a few hundred ticks). The same
throttle serves the post site search (6.4, 7.9). A watcher on the ground with a raised spyglass (no tower, no profile) treats an unloaded chunk on
its ray as blocked; this case is rare (a scout's look of 85 crosses at most its own 3 x 3 area and the target's).

So the same tower sees the same thing whatever is loaded, up to what changed since the profile was taken. The leftover
difference is named in 4.7.

### 4.7 Equal treatment

* **Players.** A player's sight is its client's: the render distance, and faction NPCs and heroes sent to it out to
  the lesser of 160 blocks (`registry/ModEntities.java:19, 27`, tracking range 10 chunks) and the server's view distance
  times 16 (`ChunkMap.java:1296-1304`), and a spyglass that magnifies about ten times over a narrow view. A player on the
  tower gets its height and its tool from the real view. The rule above is how an NPC's sight stands in for the same
  view, and it never exceeds the player's: every result is capped by V (4.2). Without V the first draft let an NPC on a
  tower see 120 where a player on the live checks' server (view distance 6) is sent nothing beyond 96. Only presentation
  (the alert's line in chat) is player-side.
* **Anyone on the platform.** The rule reads the platform and the stance, never the faction: an enemy raider who climbs
  our tower, our scout on an enemy's abandoned post, a hero, all get it.
* **The target box (task ST0, a prerequisite).** Vanilla's target search finds mobs in a box only 4 blocks up and down
  (`NearestAttackableTargetGoal.java:54-56`) and players by distance alone (58-72). Without a fix, a lookout 16 up is
  safe from every soldier and monster below, where a player there is not. ST0 gives the faction NPCs' goals on other
  NPCs and on monsters (`FactionNpc.java:190-193`) and the monsters' goal on NPCs (`FCEvents.java:82`) a search area as
  tall as it is wide, so an NPC (or a monster on a platform) is found at any height within the follow range, by line of
  sight, as a player is. This also reaches recon scouts on their pillars, woodcutters on their scaffolds and miners in
  an open shaft below a monster: soldiers and monsters will now attack them as they would a player there (closing
  HANDOFF section 6's recon item 4; the owner already chose the player's rule for the woodcutter knocked off its
  scaffold, 62f8b0a). Since the owner's answer of 2026-11-26 removed every job's knock-back guard, a scout hit on its
  pillar usually falls 12 to 20 blocks, often fatally (HANDOFF section 6, the recon review's item 2), so ST0 is expected
  to cost recons; the live check counts it. The search box grows from 9 to 97 blocks tall, so each search reads about
  six times the entity sections; the live check's tick time covers it (7.9). Its tests are re-run (recon, tall trees,
  the mine shaft).
* **An archer's range to a target below it is measured across the ground (task ST0).** `NpcRangedAttackGoal` checks its
  16 or 20 in 3D. On a platform 16 up, that reaches nothing on the ground: a player's arrow from the same place does.
  ST0 measures the range across the ground **only when the target stands lower than the shooter** (at most 24 lower); a
  target level with the shooter or above it keeps today's 3D range, so no archer on the ground gains any reach upward.
  This is needed, not a boost: the reach across the ground from a platform is the same 16 or 20 as on the ground. Making
  it longer with height was part of question 5. As a lead default (owner may overrule), this document reads the owner's
  answers of 2026-12-02 as giving it through ranged parity (`vanilla_coverage.md` W3): arrows fly as far as a player's
  do, so height adds reach as it does for a player, landing with the TNT expert (Phase 2). The tower factor does not
  apply to it (section 13, reading 4).
* **Glass.** NPC rays stop at glass and panes, a player sees through them. The tower has no glass. A glazed top works only
  once the glass fix of `vanilla_coverage.md` is built; the owner said yes to it on 2026-12-02 (its Q3), and the plan
  puts it in wave 1.
* **Night.** NPC rays ignore light, so a lookout sees at night as by day, while a player on the tower sees lit things
  only. This is older than this design (`recon.md` 8) and is named, not changed. The owner chose on 2026-12-02 to design
  darkness later, together with the towers' lights (`vanilla_coverage.md` Q3, row L5).
* **The horizon profile.** In a stretch of unloaded chunks the profile stands for the land as it was when the profile
  was taken: where the chunk had been generated in full it holds that surface as last saved, trees and buildings
  included; where the chunk had never been generated it holds bare terrain, so the look passes over forest that a
  player (whose client loads the chunks round it) would see as trees. A column's top is used, so a ray under a canopy
  or an overhang counts as blocked. Bounded to unloaded stretches between two loaded ends; counted by the live check
  (10.4).
* **The zoom.** Only in use and in its field, and the user cannot shoot meanwhile, as for a player.

### 4.8 The recon standoff with towers

`recon.md`'s vantage is safe because "no yard place within the guards' 48-block reach sees the scout". With towers:

1. The home tower's platform lies within Chebyshev 12 of the centre (3.2), so every column of the band (Chebyshev 61 or
   more) is at least 48.5 across the ground from anyone on it (49.5 on the west site): beyond the follow range of 48 even once ST0 lets the search
   look up. The tower factor does not raise archers' 16 and 20. No defender on the tower can attack the scout.
   Ranged parity (the owner's yes of 2026-12-02, `vanilla_coverage.md` W3, wave 2B) will let an arrow fly as far as a
   player's. After that, this holds only if an archer still shoots only what its target search (48) picks, which
   `arrows.md` has not settled yet (section 13, reading 4).
   Note of 2026-12-02: ranged parity (sent item 6a, landing with the TNT expert) must keep the rule that an archer
   shoots only what its target search picks, or settle this standoff anew; `arrows.md` gets the matching note from the
   lead after the arrows round.
2. The lookout **sees** the scout (96 with its eyes). It files nothing about it as a soldier (a scout is not a fighter in
   the sightings ledger) and leaves its post for nothing. The faction hears a line, "Edrin Cole sees a Tide scout
   watching from the west", and the station screen shows when we were last watched from each side. Nothing else changes:
   no sortie (question 2), and `FactionState.struck` still reads only the alarm box's intruders
   (`FactionDirector.java:541-559`).
3. A rival's recon counts our lookout. Today the sample's soldier box is 12 up and down (`BaseWatch.java:119`), which a
   lookout 16 up stands above. ST3 makes it **20 up** (the tallest platform a template allows, 16, plus 4) and 12 down,
   for every base. A fixed number, not "the tallest standing platform of that base": the first draft read the enemy's
   `TowerState` to size the box, which is the watcher's AI reading a record of the enemy's. Who is counted is still
   decided by the rays.
4. The coverage tables of `recon.md` 3.3 are re-run with the tower standing (3.2).
5. An enemy's post keeps every cell of its pad at least 69 (Chebyshev) from every base its faction has a report of
   (6.4), so its platform is at least 71 from our centre and at least 48 across the ground from every place in our yard
   (which reaches 23 from the centre): beyond our guards' 48 even after ST0. A base the enemy never reported can have a
   post nearer; then our guards may see and attack its lookout, as they would a player there. A home tower stands in
   its own yard, at least 150 - 12 from any other settlement's centre (`CampaignStarter.java:192-199`).

## 5. The watch: what a watchman sees becomes knowledge

### 5.1 The lookout *(addition)*

A new soldier role, `NpcRole.LOOKOUT`, appended to the roles. It is the "other related role" the owner's recon rule
leaves room for, and the role that staffs towers.

| Point | Rule |
|---|---|
| Gear | a bow or a crossbow and its arrows (arrows.md: 48 at home, 64 away), a spyglass when the storehouse has one (the blacksmith already makes one for the scouts, `work/BlacksmithJob.java:301`, from vanilla's recipe, `work/Crafting.java:48-52`; lookouts come after scouts), flint and steel and a shovel for the signal fire (5.3), a goat horn when the storehouse has one (5.2, 5.3), food |
| Hired | one per standing home tower and two per standing post (one on duty, one resting), as a ranged recruit is paid today (a bow or a crossbow). A need reads "a lookout for the tower". Lookouts count **inside** today's garrison cap and ranged share (12 soldiers, 40% ranged; `arrows.md` 1): a tower adds no soldier to a base, and a post's two lookouts are two fewer guards at home. The cap and the share count roles by name (`FactionDirector.java:171-172, 244-253`), so ST4 adds `LOOKOUT` to the ranged count there; with a full garrison the lookout comes from an archer retrained, not from a new hire |
| Job | `WatchJob`: walk to its tower, climb the stair, stand on a rim post (3.1), sweep and call the alert (5.2), moving to the rim post on the side of whatever it watches. At home it visits the storehouse every 6000 ticks as a guard does (food, arrows), so the tower is empty for a minute and warns nobody unless someone holds it (5.2); a post lookout stays the whole shift |
| Fights | it is a ranged soldier: it shoots what attacks it or what the alarm hands it (inside the alarm box), from the platform, at its ground reach (16 or 20 across the ground to a target below, ST0). It never leaves its tower to chase. Today's ranged goal would take it off the platform: a target out of range is walked toward and a melee enemy close by is kited away from, down the stair (`NpcRangedAttackGoal.java:100-113, 133-146`), so ST4 turns both off while it is on duty (it holds, as a player on a tower would). A lookout on the home tower is a new firing position over the yard: an archer 16 up that walls and roofs do not hide targets from. That is a defence effect, named in question 3. It pours lava only where 2.3's checks pass, which no default platform does (a plank floor, and at home a foot inside the walls) |
| Counted | the war council's census is the soldiers in the home's MIN/MAX box, 40 above and below (`FactionDirector.java:846-860`): the home tower's lookout is in it and counts in the garrison; a post's lookout on its shift is outside it and counts neither as at home nor for the party, which is right (it is away). It is **never drafted**: the party is drawn from that census, so ST4 excludes `LOOKOUT` there (and in the operators' `/fc admin raid`, 1150-1153). A rival's recon counts it when it is seen (4.8) |
| Heroes | a hero whose duty maps to the lookout role (`HeroLoadout.dutyRoleId`) runs `WatchJob` as any worker-duty hero runs that worker's job; its lookout talent's radius takes the tower factor for its line (4.4) |

Without the lookout role, only scouts would use towers, and only as recon vantages: the standing watch, the signals and
the early warning would have no one to keep them. Question 3; the owner said yes on 2026-12-02 ("lookout soldier") to
sent item 2(a): it counts toward the garrison limit, is never sent on raids, and shoots into the yard from 16 up.

### 5.2 The sweep and what it makes

Every **40 ticks**, a lookout on a platform looks round, and so does any other member NPC standing on a tower platform
(a guard or a free archer holding it; R2's "any member standing there counts", lead default): one entity search in a box
reaching its sweep range (64 x the tower's factor, at most 120 and at most V) to each side, and the platform's height
plus 24 up and down; the **8 nearest** candidates outside the blind ground at the tower's foot (3.1) get a ray
(`LoadedClip`) from its eye where it stands. Candidates are enemy faction NPCs and heroes and enemy member players.
Monsters, the Hollow's included, are left to today's alarm and to the lookout's own target search, or every night would
be an alert. (The first draft counted the Hollow's raiders by the lair's tag, `BaseBuilder.java:313-314`; that tag is
persistent data no player can see, and the leather helmet a lair monster gets only when it spawned bare-headed, 308-311,
is no mark either: wild monsters can spawn in one, `mcsrc:net/minecraft/world/entity/Mob.java:1041-1083`, and faction
NPCs are given one, `BaseBuilder.java:257`.)

Every **600 ticks**, and at once when its eyes see an enemy, it raises the spyglass (if it has one) and pans: **18
headings, 20 ticks each** (one 360-tick use, under vanilla's 1200), looking with the tool's zoom inside its 10-degree
field. Then it lowers it. A player watching sees the scoping pose (`client/FactionNpcRenderer.java` draws the spyglass
arm pose for any NPC using one).

What one sweep makes:

| Seen | Inside the home area (a home tower) | Away (a post) |
|---|---|---|
| an enemy fighter or hero inside the alarm box | **noticed**: handed to the alarm as today. `FactionDirector.noticed` looks only among members within 24 of the intruder, so it also asks the base's lookouts on platforms, each at its own range | n/a (a post has no alarm box) |
| an enemy fighter or hero anywhere in range | a **sighting**, known at once (`Sightings.Source.TOWER`, appended), for the council's reserve as other sightings are | a sighting the lookout **carries home** at the end of its shift, dated by its own time, lost if it dies |
| an enemy fighter within the **alert zone** (Chebyshev 112 of the home centre: the home area plus 48), except a **watcher**: one standing on a tower platform, as a scout on a pillar is | the **alert** (below), which the lookout calls; a watcher gives a line ("a Tide lookout on the tower to the west") | the **signal** (5.3) is lit for any enemy fighter it sees, in the zone or not, but not for a watcher; home is alerted only when a member there sees the signal and calls it |
| an enemy scout or worker (not a fighter) | a line ("a Tide scout watching from the west"), and the station's "last watched from" per side | the same line, carried home |
| a base, a lair, ruins | a passing look's report (where, standing or fallen), as a scout's | the same, carried home |
| an enemy post | an `ENEMY_POST` report (6.9). An enemy's home tower is part of its base: the base's passing look already covers it | the same, carried home |
| a death in sight | a witness, as `RollCall.witnesses` today, at the platform's range | a witness away, whose news goes home with it |

Nothing in this table is a count of an enemy base. Soldiers seen in their own yard are not "away" and file no sighting,
as today (`EnemySightings.watch` keeps soldiers inside their walls box out). The war council's estimate stays a focused
recon's (5.4).

**The alert: a person's warning** *(addition; question 2)*. The owner's second answer (2026-12-02, verbatim): "someone
has to be there to spot and alert the others of enemies". The lead reading (R2): a tower never warns by itself. A
warning starts only when a member at the tower sees enemies along a line of sight and alerts the others in a
player-like way. The reaction of the default sent to the owner stands, but only members the alert reaches react;
others learn later, as news. No one at the tower, no warning. The same holds at a post (5.3). The rules below are
lead defaults where R2's words do not fix them (owner may overrule); the numbers are PROPOSED. Two of them are the
owner's decision since 2026-12-03 (`trapper.md` 11, question 5): a ring of the home bell alerts anyone who hears it,
whoever rang it, and no wire runs to the home bell.

* **Who spots.** A member on the tower's platform: its lookout on the rim post, or any member standing there (a guard
  or a free archer holding it while the lookout is at the storehouse, a member player). Only a member's sweep (above)
  or a player's own eyes start it. The tower block, a trap, a record or a sighting that someone else filed never do.
  The one exception is the station bell: a ring is read from the world, as a player at home hears one, so it alerts
  every member within 32 whoever or whatever rang it (below; the owner's decision since 2026-12-03, `trapper.md` 11,
  question 5: "anyone who hears the home bell ring is alerted, whoever rang it"; the 32 is PROPOSED).
* **What it must see.** An enemy fighter or hero in the alert zone, by a ray from its eye within its sweep range, and
  not a watcher (below).
* **How it spreads: calling out** (lead default, since it needs no item). The spotter calls at once, naming the side
  ("Enemies to the north!", a line over its head). Every member within `Watch.CALL_RANGE` (32) of it hears the call;
  it is a sound, so no ray is needed. Each guard who hears a call passes it on once, `Watch.CALL_RELAY_TICKS` (20)
  later, with the same side, as it moves to its gate. Workers do not pass it on: they walk in. A member player within
  hearing gets the call in chat, as it would hear a shout.
* **What carries it farther.** The station bell (2.2): of the members who heard a call or were told of the alarm (an
  intruder noticed, 1.1), the nearest walks to the bell and rings it (`BellBlock.attemptToRing` takes any entity). A
  ring is read from the world, as a player hears one: every member within 32 of the bell is alerted, with no side,
  whoever or whatever rang it (a hand, an arrow, a wind charge; 1.1). No wire runs to the home bell (owner, 2026-12-03,
  `trapper.md` 11, question 5: "A tripwire only rings an outpost's bell"; a wire would warn with nobody having seen the
  enemy). A goat horn: a lookout that carries one blows it
  with its first call, and every member within 256 is alerted (vanilla's horn range). A post's horn names the post's
  side; the home tower's names no side, since that tower stands within 12 of the centre (3.2) and its sound tells
  nothing of where the enemy is (lead default). A post's signal fire (5.3): the member at home who sees it lit calls the
  alert, naming the post's side.
* **Who reacts.** Only members the alert reached, until `Watch.ALERT_TICKS` (1200) after the last call, bell or horn
  each heard. Each NPC keeps its own time and side (`FactionNpc.alertUntil`, `alertSide`; not saved, since they last
  a minute), in place of a base-wide `BaseState.alertUntil`. While alerted:
  - workers outside the walls walk in through the nearest gate, and start no remote work;
  - guards on patrol take the gate post on the called side; with no side (the bell, or the home tower's horn) they keep
    their posts;
  - lookouts stay on their platforms; a free archer may take a tower platform as its post;
  - **no one leaves the walls** for it: guards still take only the alarm's intruders and their own target search, as
    today.
* **Who learns later.** A member the alert did not reach goes on as before. It learns of the alert as news: at the
  station or the storehouse while the alert still runs (then it starts no remote work), or as a line once it is over.
  A worker far out, beyond every hearer, is not warned: it meets the enemy unwarned, or sees it itself and flees as
  today, as a player alone there would.
* **What the faction knows.** The sighting enters the faction's knowledge as the table above says: a home tower's at
  once (the home-area rule of `knowledge.md`), a post's when it is carried home. The alert decides who acts now, not
  what the council knows.
* **No one there, no warning.** An empty platform warns nobody, also during the lookout's storehouse visit (5.1) when
  no one holds the platform. A post with nobody on duty lights no fire and blows no horn (6.6).
* **Night.** NPC sight ignores light (section 13, Night), so a lookout spots by night as by day, keeps its shift
  through the night (6.6), and a call is heard in the dark.
* **Players and false warnings.** A member player warns NPCs only through what the world carries: ringing the bell,
  blowing a horn, lighting a signal fire. The mod reads no chat. An enemy that rings our bell (by hand, with an arrow
  or a wind charge) or lights our fire raises a false alert, read from the world like any other (the bell: the
  owner's decision since 2026-12-03, `trapper.md` 11, question 5, "whoever rang it"; the fire: lead default).
* **The line.** Member players hear the call as NPCs do (within hearing); the station screen shows the last alert,
  as news is shown there.

Defence: it changes who is outside when a raid arrives, not who fights. It is still a small defence boost, so it was the
owner's call (question 2). The first answer of 2026-12-02 ("lookout soldier") named the lookout only; the second answer
quoted above settles the warning. It is weaker than the default the lead sent: only members within hearing react.

**Why a watcher raises no alert.** Starting settlements stand 150 to about 280 blocks apart (section 1), so a post 80 to
104 out toward an enemy is often within that enemy's 112, and its lookout stands there for whole days. Counted as a
fighter in the zone, it would keep the enemy's workers inside for good, a siege nobody ordered. A fighter standing still
on a platform is what a player there would take for a sentry, not a raid: it is filed as a sighting (it is a soldier
away) and told as a line. The rule reads what is seen (a figure standing on a tower), never whose tower it is, and the
same holds for a player standing on one.

### 5.3 Signals: one fact, never a count

A post is beyond the home area, so what its lookout sees is news it must carry. Two signals carry **one fact at once**:
"enemies near post X now". Neither carries a count, a direction beyond the post's own, or a time other than now. The
station bell, the third row, carries a call to the members near it. The fire and the horn are made by a person (R2,
5.2): a post with nobody on duty makes neither. A ring of the bell is read from the world, whoever rang it (5.2; the
owner's decision since 2026-12-03, `trapper.md` 11, question 5).

| Signal | How it is made | Who learns | What it does |
|---|---|---|---|
| **Signal fire** | a campfire on a hay bale at a platform corner, placed and then doused with a shovel (as a player does). The lookout lights it with flint and steel when its sweep sees enemy fighters, and douses it 1200 ticks after the last sight | any member with a ray (`LoadedClip`) to a point 2 blocks above the campfire within its own passing-look range (64, raised on a platform or by a tool in use): the home tower's lookout is placed to see it (6.4). The smoke is only drawn on the client; the server's rule is this ray to the column's foot, never farther than a player standing there could see the fire. The ray's far end must be loaded: while a lookout stands at the post its area is. A lookout killed after lighting the fire leaves a lit fire that home stops seeing once the post's area unloads, where a player at home would still see the smoke; named in 13 | the one who sees it, if it is in its home area, calls the alert (5.2) with the post's side; anyone away carries it home |
| **Goat horn** | a lookout holding a goat horn blows it (vanilla's use, its own cooldown) on its first sight of enemies; horns come from pillager outpost chests and ramming goats, no recipe | every member within **256** blocks hears it (vanilla's horn range; a sound, so no ray) | every member who hears it is alerted (5.2), through hills and at night alike: from the post's side for a post's horn, with no side for the home tower's |
| **Bell** (the station's) | a bell on the plaza (bought by the trader; no recipe), rung by the nearest member who heard a call or was told of the alarm, who walks to it (5.2); anyone may ring it, by hand, with an arrow or a wind charge, and no wire runs to it | every member and player within 32 of it (vanilla's bell) | members within 32 are alerted with no side (5.2); a player at home hears it too. The alarm's "told" rule for intruders stays as it is (the yard's corners lie beyond 32 of the plaza). A post has no bell in the first build: it has one lookout on duty, and a bell there would reach nobody |

Anyone may make or fake a signal: a player who lights an enemy post's fire alerts the members of that enemy's base who
see it and hear the call that follows, exactly as an NPC lighting it would. A signal is read from the world (the fire's
lit state, the horn's sound event), never from the record of who meant it.

### 5.4 A watch from a tower as a recon: the "other related role"

The owner's rule: "Only estimate enemy defence when the scout or other related role makes a report of what he saw while
focused on this particular task". A tower is a vantage; a watch from it counts only as a focused, ordered, reported
watch, under every rule `recon.md` already holds.

| Condition | Rule |
|---|---|
| An order | the council placed a recon order on that target (`recon.md` 2.1). No order, no recon: a lookout's standing watch never makes one |
| Taken at home | as every order (`recon.md` 2.1: "news reaches people where they are"): a scout at the station or the storehouse, or a lookout at the storehouse (the home tower's on its 6000-tick visit, or a post's resting lookout between shifts). A post lookout on duty never takes one. The one who takes it is the one who watches and the one who carries the report home, so `ReconOrders.settle` ends the order by what that one does, as today |
| The vantage | an own tower's platform (standing, open) in the target's band: Chebyshev at least 61 from its centre and at most the watcher's recon reach there (72 x the tower's eyes factor, or the spyglass's 96 x the tower's tool factor, at most 100 and at most V). A scout considers its faction's towers in the band before it plans a pillar (`ReconVantage`); a lookout takes only orders whose band holds a tower. A home tower is never in another settlement's band (they stand 150 or more apart), so in practice this is a post's tower |
| Focused | the watcher stands on the rim post facing the target for the whole watch (`ReconRules.WATCH_TICKS` 1200), the spyglass raised if it has one; samples every 40 ticks with `BaseWatch.reconSample`, whose reach reads the tower factor (4.2, capped at 100) |
| Good | at least 8 of the 25 points and the middle in view, watched at least 600 ticks (`ReconRules.goodLook`, `MIN_WATCH_TICKS`) |
| Reported | told at the home station when the watcher walks in (or by the Phase 3 radio, when sent), dated by the watch. A watch from a post is a recon trip of its own: the taker walks out on a recon plan (`Whereabouts.reconPlan`, as a scout's), watches from the platform beside whoever is on duty, and walks straight home. The shift does not change; a resting post lookout's trip (about 3000 ticks for a post 100 out) ends long before its next shift |
| Fresh | half a day from the watch, as any recon (`ReconRules.FRESH_TICKS` 12000) |
| Counted | each face once by UUID over the watch; the reserve of half again, as `recon.md` 5.5 |

A recon from a tower is not better than one from a pillar at the same place and height: the walls set the coverage
(`recon.md` 3.3). What a tower changes is that the vantage is ready (no 22 dirt, no climb of a bare pillar) and is
reached by a stair. It is never higher than a pillar may be (templates stop at 16, the pillar's cap is 20).

## 6. Outposts: strategic places that are not bases

### 6.1 What an outpost is

An outpost is a strategic building, or a small cluster of them, away from a base, built and kept by one of a faction's
settlements (its **home**). It has no heart. It is never a base. The first kind built is the tower post; the others are
named so the record has room for them (6.12).

| Kind | What it is | First built |
|---|---|---|
| `TOWER_POST` | a watchtower 80 to 104 blocks from home toward a known enemy, with a signal fire, a cache chest and a standard; two lookouts in shifts | **yes** (O1 to O5) |
| `FORWARD_CAMP` | a raid's rally point near a far target: bedrolls, a chest, a campfire; struck after the raid | later (Phase 3, far-apart starts) |
| `WORK_CAMP` | a far mine's or woodland's camp: bedrolls, a chest, a crafting table, a campfire | later |
| `RELAY` | a chain of signal fires toward a far base; later the radio relay | later (with far-apart starts, then the radio) |
| `WAYSTATION`, `TRADING_POST`, `PORTAL_POST` | a horse change on a road; a post beside a village; a guarded Nether portal | later (`vanilla_coverage.md`) |

### 6.2 The record, and why it is not a `BaseState`

`OutpostState`, kept in a new map `CampaignData.outposts` (saved as a list, `outposts`):

| Field | Meaning |
|---|---|
| `id`, `faction`, `homeBaseId`, `kind` | who keeps it |
| `status` | PLANNED, BUILDING, STANDING, LOST, ABANDONED (the truth; what the faction believes is in 6.9) |
| `origin`, `template`, `size`, `style` | its plan, regenerated as a project's is |
| `structure` | its `StructureRecord` (the plan and its index), for repairs and `Reach` |
| `tower` | its `TowerState` (3.4) |
| `standard`, `chest`, `signal` | the marked cells |
| `staff`, `onDuty`, `shiftEnd` | the posted lookouts and the shift |
| `foundedAt`, `lostAt`, `knownLostAt` | times; the last is when its own faction learned of the loss |
| `reportedDamage` | plan cells its lookouts reported broken, waiting for a repair trip |

A new `BaseState.Kind` would fall into every `!isSettlement()` branch and every loop over `data.bases`. The separate
record is seen by none of them, and each place where a post must matter is written on purpose. Walking the research
brief's table of what reads a base:

| What reads bases today | For a post |
|---|---|
| `CampaignData.livingBasesOf`, `CampaignManager.destroyBase`'s "last base", `survivors` (`CampaignData.java:87-95`, `CampaignManager.java:96, 331-339`) | **never sees a post.** A faction whose last settlement falls is eliminated; its post staff are members and die with it wherever they are (`eliminate`, in loaded places at once, in unloaded ones when they load). Its posts turn ABANDONED |
| `checkHearts`, `onHeartRemoved` | a post has no heart; it is lost when its standard is broken (6.9) |
| `ChunkLoading.forceBase` | a post has no forced box (6.7) |
| `FactionDirector.tick`, `settlement`, `lair` (recruitment, projects, raids, workplaces, logistics) | posts are not iterated. `Outposts.tick` runs from its home settlement's pass, after `projects`: founding, staffing, shifts, reported repairs. A post **never recruits**, holds no council, owns no workplace and keeps no ledger |
| The alarm (`FactionDirector.java:73-79`) | settlements only. A post's alarm is its lookout's sweep and its signals |
| `RollCall.edge`, the home area | a post is **not a home area**: its staff are away on a shift plan (6.6). A death there is unknown until a witness carries it home or the roll call's plan runs out |
| `BaseWatch.look`, `ruins`; the report kinds | never reported as a base; seen as an `ENEMY_POST` (6.9). `Report.base()` stays ENEMY_BASE and LAIR only (`Report.java:130-132`), so recon orders (`ReconOrders.java:226`) and every reader of `base()` never take a post for a base; `reportedBase` matches a base within 32 of the report (`FactionDirector.java:1072-1080`) and a post stands 80 or more from its home, so it never matches either. O5 checks every other reader of `Report.kind` |
| `reportedBase`, recon orders, raid targets | never a raid target of the base kind; a strike on a post is its own small order (6.9, question 4), with its own target field, never a base id in `FactionState`'s raid target |
| The Hollow's target (`FactionDirector.java:1403-1410` when this was written; `LairRuntime.sensed` since lair_energy T5) | settlements only: the Hollow never senses or raids a post |
| `BaseZones`, `MineSites`, `WorkSafety`, `DigOut` | two rules added. A standing post's planned blocks are never dug, by a stuck NPC digging out or by a worker of any faction, as a standing base's are today (`npc/DigOut.java:469-474`, `work/WorkSafety.java:55-60` loop over `data.bases` only, so posts must be added there in O1). And its own faction's work sites keep 4 blocks off a post's pad (its people know where it stands); other factions' workers are not kept off a post they never reported |
| `Reach.mayBreak` (`combat/Reach.java:45-70`) | also reads standing posts' plan index (fighters never break a planned block while pursuing). The standard is a sign, which has a block entity, so `Reach` never breaks it either; an enemy strike's goal breaks it on purpose, as a raider breaks a heart |
| `HeroBlasts` own-side check (`hero/HeroBlasts.java:160-168`, the loop over allied bases), `HeroNodeEvaluator`'s berth round hostile bases | a hero's blast avoids its own faction's posts as it avoids its bases; no berth round enemy posts (a hero passes a tower as it passes a hill) |
| `FCEvents.onRespawn`, `/fc base` | never a respawn point; `/fc base` lists bases only |
| `HeroManager` revival (`NEAREST_BASE`), a hero's home | a hero never rises at a post; it rises at a living base as today, or dies with its faction |
| `HeroSenses` `IN_HOME_BASE`, `HeroEscape`'s refuge | false at a post; never a refuge |
| `BaseInfo` screens, map boards, achievements | own posts in their own list on the station screen, with what the faction knows of each ("north post: standing, Edrin Cole on duty until day 4.3, last news day 3.6"); a map marker; never a base |
| `GuardJob`'s walk home every 6000 ticks, `Job.atStorage` | a post lookout runs `WatchJob`, which stays the shift; it eats what it carried and the cache. The storehouse stays the home one for everything else |
| `repairScan` (runs only from `settlement()`) | the lookout on duty scans its post's plan every 1200 ticks (its own traveller area keeps the chunks loaded); damage is carried home at relief and queued then as a post repair. Nobody at home learns of damage at a post any other way |

### 6.3 When a faction founds one

`OutpostRules.want(...)` (pure), read by `Outposts.tick` once per home settlement pass:

| Condition | Why |
|---|---|
| the home settlement stands, its faction is alive, its home tower stands | a post extends the home watch; its signal fire must be seen from home |
| the faction knows of at least one enemy settlement or lair (a delivered report) | the direction to watch comes from knowledge |
| at least 6 soldiers at home in the council's census (the party rule's floor; the census counts the home tower's lookout and no post's, 5.1) | a faction that cannot raid should not spread its soldiers thin |
| no food shortage (`BaseState.shortages`) | lookouts away eat what they carry |
| at least 297 stone, 36 of it cobblestone (plus the chosen site's foundation, counted when the site is chosen), and 40 planks in store (the tower's 30, the site chest's 8, the sign's 2) | a post must not wait for materials for days |
| no open project; fewer than `war.maxOutposts` (2) standing or building posts of this home; none being built by the faction | one at a time |
| 24000 ticks since the last founding, or since a post of this home was known lost | no rebuilding race |

The leader knob of the leader research, "Forward outposts (phase 3): only when m >= 0.6 and food is not short"
(`docs/heroes-v2/research/research-systems.md:276`, pure, not read), is the later hook: a neutral leader gets these rules.

### 6.4 Where: only what its people know

`OutpostRules.site(...)` (pure; the terrain comes in as heightmap samples):

1. **Direction**: toward the nearest enemy settlement or lair the faction has a report of (its kept report's position,
   never the base's true one), within 45 degrees either side.
2. **Ring**: 80 to 104 blocks (across the ground) from the home centre, beyond the home area (64), and at most 96 from
   the home tower's watch cell, so the home lookout's eyes reach its signal fire.
3. **Known ground only**: the 9 x 9 pad lies in sectors the faction has **explored** (`FactionState.explored`, the 32 x 32
   sectors). A scout marks every sector it looks round in beyond 40 blocks from home and adds them when it reports
   (`work/ScoutJob.java:995, 1174`), so the ring round home fills as scouts go out and back.
4. **Away from what it knows**: every cell of the 9 x 9 pad at least 69 (Chebyshev; the recon standoff plus 8) from
   every enemy base it has a report of, so the platform stays at least 48 across the ground from every place in that
   base's yard (4.8); at least 16 outside every known base's land and every reported structure (village, pillager
   outpost, mansion); at least 24 from its own work sites.
5. **Ground**: `SiteFinder.evaluate` over the 9 x 9 pad (slope, range, water), no more than 4 blocks of foundation; among
   the candidates (every 8 blocks along the ring), the best ground first and the higher ground before the lower. The
   heightmap reads go through the throttled chunk requests of 4.6, never `getChunk` on the server thread (section 1).
6. **In view of home**: a ray from the home tower's watch cell to the post's platform over the terrain heightmaps (the
   horizon profile's method, 4.6) is clear. A candidate that fails is skipped. Every sample this reads lies in the home
   area or in explored sectors; a ray that crosses ground nobody of the faction saw skips the candidate.

What it does not read: `data.bases`, any enemy's true position, any structure no scout reported. An enemy base its
people never saw does not move a site (test 10.2). The builder who walks there may then find the place unsafe (6.5).

### 6.5 Who builds it: the far build

A post is a project of its home (`Project.Type.OUTPOST`, appended; its origin is the post's site). The builder:

1. **GATHER** and **CRAFT** at home as for any project.
2. **Carries it out**: one or two loads. The default tower post is about 300 blocks; the stone alone fills 5 slots when
   it is one kind and more when it is mixed (cobblestone, andesite and diorite do not stack together), the foundation up
   to 2 more, and the builder also carries the tools that clearing the pad by hand needs, a pickaxe and an axe beside its
   shovel (its role tool), and its food, out of the backpack's 18 slots (`npc/FactionNpc.java:83`). The first load
   includes the chest for the site. Its trip is remote work, so the night rule applies (`Job.remoteAtNight`, `work/Job.java:242-248`): it
   leaves by day and its plan is `Whereabouts.dayShiftPlan` (until nightfall plus the walk back, at least half a day),
   which exists.
3. **Places the site chest first** and unloads into it: the site's own staging. It takes from it as it builds.
4. **Prepares the ground by hand** (2.1): breaks the pad's natural blocks at player speed with the right tool
   (`BlockWork.breakNow`), keeping their loot-table drops (into the site chest when its backpack fills), fills holes
   under the footprint with stone.
5. **Builds the tower** as at home, on its stair, from each block's standing cell (2.1, 3.3). It skips a cell that
   already holds its planned block, as every project already does (`BuilderJob.satisfied` and the skip at the top of
   `build`, `BuilderJob.java:342-353, 591-593`); a refounded site (6.9) relies on it.
6. At nightfall it walks home and comes back the next day; the chest keeps the materials.

If it meets enemy fighters at the site, it retreats home as a civilian does (`CivilianFleeGoal`) and the project pauses
for 12000 ticks, then tries again. If it dies there, nobody knows until its plan runs out (MISSING, then PRESUMED_DEAD and
replaced); the project keeps its `placed` index, and the next builder resumes. While BUILDING, the post's plan cells are
in its index, so fighters' `Reach` keeps off them (6.2).

### 6.6 Staff, shifts and the roll call

| Point | Rule |
|---|---|
| Staff | two lookouts per standing post: one on duty, one at home resting |
| Shift | **24000 ticks** (a day). The resting one leaves home in time to arrive at the shift's end. On arrival they swap; the relieved one walks home |
| What the relief brings | food for a shift and 32 arrows to top up the post's cache. Recon orders are not handed over at a post: they are taken and carried by one person (5.4) |
| What the relieved one carries home | its sightings, the lines it saw, deaths it witnessed, reports of bases and posts it looked at, the post's damage, a recon it made: all told at home as a scout's news is (`missing_npcs.md` 5) |
| Its plan | `Whereabouts.shiftPlan(now, shiftEnd + RELIEF_WAIT, blocksBack)` when it leaves home (the miner's shift plan, which exists, `Whereabouts.java:204`). `RELIEF_WAIT` 6000: a lookout whose relief does not come waits that long, then walks home and leaves the post empty |
| Missing | past the plan plus the grace (2400), as any member; presumed dead 12000 later and replaced by a need ("a lookout for the north post") |
| A relief that finds no one | takes the post and notes "no one at the north post on day 4.3" in its own news; the roll call has already counted the missing one by its plan |
| Heroes | a lookout-duty hero takes shifts like any lookout. Its 10-minute revival is at home, never at the post |
| Night | a lookout is a soldier, as a guard: the night rule for remote work (`Job.remoteAtNight`) does not apply to it. It keeps its shift through the night; NPCs do not sleep |
| Nobody on duty | a relief late past `RELIEF_WAIT`, or a lookout dead: the post spots nothing, lights no fire and blows no horn. By the owner's second answer (2026-12-02, "someone has to be there to spot and alert the others of enemies"), no one there means no warning (R2, 5.2) |

### 6.7 Chunks and ticking

A post holds **no forced box**. Its lookout on duty is away from home (not `deepInside`), so it holds its own ticking 3 x
3 chunk area (`ChunkLoading.updateTraveler`), which covers the post. A post nobody stands at is not loaded and costs
nothing; its tower is just blocks. Long rays from it use the horizon profile (4.6). An enemy who walks there carries its
own area.

### 6.8 What it gives

* **Sight** beyond the home area: a post about 100 out, seeing 96 to 120 farther (at most V, 4.2), watches ground
  about 200 blocks from home.
* **Early warning**: its signals, seen or heard at home by a member who calls them, alert the home (5.2, 5.3) about a
  minute before raiders reach the walls (200 blocks at a walk is about 1000 ticks, at the pace `recon.md` 2.5 measured);
  the home tower alone gives about half that.
* **Sightings** for the council's reserve, carried home.
* **A recon vantage**, when an enemy base is in its band (5.4): in practice the only tower that can be one, since
  settlements stand 150 or more apart.
* **A cache** on the road toward the enemy (food and arrows the reliefs leave). The faction's ledgers never count it.
* Later (Phase 3, far-apart starts): a rally point for raids and the first link of a relay.

### 6.9 How enemies find, strike, take and lose a post

**Found by sight only.** A passing look (a scout on a trip, a lookout's sweep, a raider on the march: any member whose
sight rule runs) with a ray to the standard or to the platform within its look range files an **`ENEMY_POST`** report
(a new `Report.Kind`, appended after `WOODLAND_MANSION`, so the saved names and the map's marker order hold; marker kind
10). Whose post it is comes only from what is in view: the standard (a sign with the faction's name; a player reads
the same sign), or one of its staff on the platform. The sign faces home, so a look from the other side that sees
neither files a post of unknown faction, which the council may strike but never counts as anyone's. Whether it stands
comes from what is seen: a standard broken in view is reported lost. Nothing reads the record.

**Struck** *(addition; question 4, accepted by the owner on 2026-12-02)*. A council may order a strike on a reported
enemy post within 160 blocks of one of its settlements, or one on the way to its next raid target, when no settlement
raid is ready:

1. A **post look**: a recon order of a new kind, taken at home by a scout, watched from the ground 24 to 48 blocks from
   the post with a ray to its platform, for 600 ticks, counting each face once in the post's box (its pad plus 8, from
   the ground to the platform plus 4). Good when the platform was in view; fresh for half a day. The owner's rule holds:
   only a focused, reported look gives a count.
2. A **strike party** of the count plus half again (at least 2 soldiers). A strike is a raid in the machinery (raiders,
   the plan, the end's news), and only one raid is out at a time.
3. **The goal**: break the standard. The party climbs the stair and breaks the sign from the platform's edge (the sign is
   on the outside of the shaft just under the platform, within reach), or pillars up to it, as a player would. The
   strike ends when they see the standard broken, or when its plan runs out.

**Lost.** When its standard is broken, by anyone (an NPC, a hero, a player, a creeper), the post is LOST (the truth).
Its own faction learns it only by its people's eyes: the lookout on duty (which lights the signal fire if it lives, and
walks home with the news), the relief that finds it, or a member that passes in sight. Until then the faction believes
it stands, as it believes a base stands until its ruins are seen. A lost post is not repaired; the faction may found a
post again after 24000 ticks.

**Taken.** No faction captures a standing post. A LOST or ABANDONED post is a ruin: anyone may stand on its tower (the
tower rule is the platform's, whoever built it), and any faction may found its own post on the site if its site rule
allows; the blocks already right count as placed.

**Abandoned.** When the faction falls, its posts turn ABANDONED (the staff die with it). When a home settlement falls
but the faction lives (several settlements come with Phase 3's far-apart starts), its posts pass to the faction's
nearest standing settlement.

### 6.10 What keeps a post from acting as a base (the checklist the tests prove)

1. It is in no list of bases; the last settlement's fall eliminates the faction, and the staff die wherever they are.
2. It never recruits, never holds a council, never launches a raid of its own.
3. It is not a home area; its staff are away on a shift plan and can go missing.
4. Nobody respawns or rises there; it is no refuge.
5. The Hollow never senses it.
6. It is never the target of a base recon or a base raid; only a post look and a strike (question 4).
7. It forces no chunk.

### 6.11 Logistics

Nothing carries goods between two places of a faction today (`HaulerJob` tidies inside its base). A post needs no hauler:
the builder carries the building out in one or two loads, and each relief carries a shift's food and arrows. The cache is a
convenience for the staff, never a store the faction counts. The ROADMAP's rail engineer (Phase 2) and delivery trucks
(Phase 6) are the later answers for posts that need more, such as work camps.

### 6.12 Later kinds

Every later kind is an `OutpostState` with the same rules of 6.10:

* **Forward camp**: the raid party pitches it 30 to 60 blocks from a far target (a chest, bedrolls, a campfire), rests
  and eats there, and strikes it after the raid. With the far-apart starts.
* **Work camp**: a far miner's or woodcutter's camp, so the shift does not start with a long walk. The miners' shift
  plan already exists.
* **Relay**: a chain of signal-fire towers toward a far base, each in view of the next; the radio relay when the radio
  tower exists.
* **Waystation, trading post, portal post**: with mounts, the trader's village work and the Nether expeditions
  (`vanilla_coverage.md`).

**Advanced versions** (the owner's "Also" line of 2026-12-02; the lead reading R4; PROPOSED, ROADMAP Phase 6). Each
building in this document is built first in its basic vanilla form, and the tech tree may add a more automatic
version beside it, never in its place: the radio relay at a post (named above) and a mod gate that closes itself
when a member calls the alert. A version that warns with no person at all needed the owner's word first, since R2
asks for a person: `trapper.md` 7's trap sensor, and its alarm line, a mod wire that rings the base's bell from afar
when an enemy trips it (section 13). Both stay out: the owner answered on 2026-12-03 that "no device warns by itself"
(`trapper.md` 11, question 5). The sent text names neither, so in the lead's reading the tech update (R4) brings one
in only with the owner's word. Nothing vanilla moves behind a tech level.

## 7. Interactions

### 7.1 Focused reconnaissance (`recon.md`)

* **A tower as a vantage**: 5.4. The rules of an order, a minute's focused watch, the coverage, the report told at home
  and its freshness are unchanged; only the place the watcher stands on is new.
* **Towers in the watched yard**: 4.8. The standoff holds (the home tower stands within 12 of the centre); the lookout
  sees the scout and does nothing about it but a line; a rival's watch counts the lookout (the sample's box reaches 20
  up for every base); the coverage tables are re-run with the tower.
* **ST0 reaches recon scouts**: once the target search looks up, an enemy soldier or a monster passing below a recon
  pillar within its follow range attacks the scout, as it would a player there. The hit rule then brings the scout down
  (`recon.md` 3.5), and with no knock-back guard left a hit on top often throws it off: a fall of 12 to 20 blocks,
  often fatal (HANDOFF section 6). The R8 live check saw no scout hit on a pillar in 18 watches, when nothing below
  could pick it; the live check here counts hits, falls and deaths again (10.4).
* **A post as early warning**: a post's signals tell the home that enemies pass now; its sightings feed the reserve
  (`recon.md` 5.5). Neither is an estimate.

### 7.2 The war council

* Its estimate is still a focused recon's, nothing else (`recon.md` 0). A tower's standing watch makes sightings, never a
  count of a base.
* More sightings (towers see farther) can raise a plan's reserve (soldiers of that faction seen away), so a council may
  wait a little more often. This is the reserve rule the owner accepted, fed by more eyes.
* `FactionState.struck` still reads only the alarm box's intruders (`FactionDirector.java:541-559`): a tower that sees an
  enemy party pass at 90 blocks does not open the counter-attack window.
* The council learns of enemy posts only from reports (6.9). Strikes on them never come before a ready settlement raid
  (question 4).

### 7.3 Raids

* A raid party marching on a base with posts is seen by them: the target's members that the call reaches are alerted
  about a minute before it arrives (workers inside, guards at the gate on that side; 5.2). The hard defence the owner
  keeps is not changed in who fights (question 2). A lone lookout standing on its own tower near the target raises no
  alert there (5.2: a watcher).
* Raiders see enemy posts on the march and report them (6.9).
* A home tower inside enemy walls is part of that base's plan: raiders never break it while pursuing (`Reach`), and
  breaching (`breaching.md` X1 to X3) aims at walls, not towers. A lookout on it shoots intruders in the yard at its ground
  reach; `breaching.md` 7.1's "archers shoot the explosives carrier first" can be done from a platform within that reach.
* Posts as raid staging (a rally point, a cache) come with the forward camp (6.12).

### 7.4 Heroes

* A hero whose duty is the lookout's runs `WatchJob` (5.1) and takes post shifts (6.6). Its revival, its home and its
  refuge are never a post (6.2).
* The lookout talent's radius takes the tower factor (and a zoom in use) for its line and the alert, never for its call
  to fighters (4.4).
* A flying or climbing hero gets the rule only standing on a platform: hovering high is not a tower (question 1). A hero
  of any faction on our platform gets the rule (4.7).
* A boss hero's bell weak point fires on any ring within 8 (`HeroBossEvents`, no faction check): the station bell is hung
  away from where the home hero stands, and a ring is skipped while a hero of its own side with that weak point is within
  8 (`HeroBossEvents.java:132-133` stuns every hero near a rung bell, `HeroBoss.bellRung`).

### 7.5 The Hollow and its spires (`lair_energy.md`)

The spire and the tower are both tall, breakable buildings whose height buys detection, with counterplay in the world.
They differ on purpose, and stay consistent:

| | The Hollow's watch spire (built: lair_energy T5) | A faction's watchtower (this design) |
|---|---|---|
| What it gives | a **sense**: settlements within 96 + 5 per standing column block, at most 256 | a **sight**: each look's range times the tower factor, at most 120 |
| Line of sight | none (the kept exception, `knowledge.md` 9) | always (rays; the horizon profile where chunks are not loaded) |
| What it reads | only where a settlement stands and whether it fell | what its watcher sees: fighters, scouts, bases, posts, deaths, signals |
| Broken | each column block lost costs 5 of range | a closed or broken platform gives nothing |
| Who uses it | the lair alone | anyone standing on it |

The Hollow founds no outposts (owner, 2026-11-26: "No outposts: ok") and never senses a post (6.2). Its raiding monsters
are not candidates of a lookout's sweep (5.2: no player can tell them from wild monsters), so a lair's raid passing a
post lights no fire; the lookout's own target search still shoots monsters near it, and at home the alarm meets them as
today. A lair is still watched from the ground with the eyes' 72 (`BaseWatch.reconSight`), whatever tower or tool the
scout has.

### 7.6 Arrows (`arrows.md`)

A lookout is a ranged soldier and uses arrows as arrows.md says: from its backpack, one a shot, picked up by touch. It
carries 48 at home and 64 on a post (arrows.md's away number), and the relief tops the post's cache by 32. A lookout does
not climb down to fetch the arrows it shot during a shift (it keeps its post); the relief or anyone passing may pick them
up. The tower factor does not raise archers' reach; ST0 only measures it across the ground. The reach that height
adds to a player's arrow comes with ranged parity (`vanilla_coverage.md` W3, the owner's yes of 2026-12-02), with the
TNT expert (section 13, reading 4).

### 7.7 Elimination

A faction dies with its last settlement whatever posts it has; every lookout on a post dies where it is (in an unloaded
place, when it loads), and the posts turn ABANDONED (6.9, 6.10). A fallen base's tower stays terrain: whoever stands on
its open platform gets the rule.

### 7.8 Saves

| Saved | Change | An older jar reading it |
|---|---|---|
| `CampaignData` | a new list `outposts` | ignores the key: the posts are gone, their staff are members away on their plan |
| `BaseState` | a new list `towers` (its `TowerState`s with the horizon profile, about 2 kB each) | ignores it; the tower's blocks stay in the "Watchtower #id" structure record and are repaired as plan blocks |
| `Project.Type` | `OUTPOST` appended; `WATCHTOWER` gets its own plan | drops an unknown type (`Project.java:44-49`); none was saved before (nothing queued one) |
| `Project` | a templated project also saves its template, size and style (2.1) | ignores the keys |
| `Report.Kind` | `ENEMY_POST` appended | drops a report of an unknown kind (`Report.java:295-300`): enemy posts are forgotten |
| `NpcRole` | `LOOKOUT` appended | `NpcRole.byId` returns null for an unknown id (`npc/NpcRole.java:51-58`); ST4 checks what each caller then does (an NPC and its roster record must load as something, not crash) |
| `Sightings.Source` | `TOWER` appended | to be checked in ST4 |
| `NpcRecord` | the posting (post id, shift end) | ignores it |
| `CampaignData` format | 5 to 6 (logged only, never a gate) | |

### 7.9 Performance

| Work | How often | Cost |
|---|---|---|
| a lookout's sweep | every 40 ticks per lookout, or other member NPC, on a platform | one entity search, at most 8 rays of at most 120 blocks through `LoadedClip` |
| a scope sweep | 360 ticks in every 600 | the same sweep, narrowed to the field |
| the open-view scan | every 1200 ticks per loaded tower | 32 rays of 8 blocks |
| a post's damage scan | every 1200 ticks per post on duty | compare about 300 plan cells in loaded chunks |
| the horizon profile | once per finished tower | about 15 x 15 chunks read at status SURFACE. Not cheap (section 1): a chunk generated in full is read from disk whole, and one never generated is generated to SURFACE. Each is held by a short ticket of the mod's own (never ticking, never forced) while the worker threads load it, at most 2 new a tick (4.6), so about 110 ticks or more, then saved |
| post founding | once per home pass when wanted | at most a few dozen candidates of `SiteFinder.evaluate` and one terrain ray each, their chunks requested under the same throttle |
| ST0's taller target search | every target search of every NPC and of every monster hunting NPCs | the box grows from 9 to 97 blocks tall: about six times the entity sections read per search. Measured by the live check's tick time (10.4) |

With one home tower and at most two posts per settlement and four factions, at most 12 lookouts sweep: about 2.4 rays a
tick across the server, less than the recon watches. Another member NPC on a platform is mostly a guard standing in
for a lookout at the storehouse (5.1), so the count rarely grows. No chunk is force-loaded, no ray loads a chunk, and
no heightmap is read with a blocking call on the server thread; the profile's and the site search's short tickets load
chunks to SURFACE only, never ticking, and drop them once read.

### 7.10 Players

A member player stands on a tower with its own view; it may light or douse a signal fire, blow a horn, ring a bell and
break a standard, each with the same effect as an NPC doing it. Its own call is not read (the mod reads no chat): it
alerts NPCs through the bell, a horn or a fire (5.2). Players still file no sightings and no recon (as today;
`recon.md` 8). The station screen and `/fc info` show the faction's posts with what the faction knows of them.

### 7.11 Operators

`/fc admin dump` lists each tower (h, open, who is on it), each post (status, staff, shift end, the faction's belief
beside the truth) and each alert (when, from where, who called it, whom it reached, the enemies truly in the zone then).
`sim.py` gets a `towers` and a `posts` line. `tools/rolltrack.py` and `tools/warcheck.py` add the sightings by source
`TOWER`, the recons by vantage (tower or pillar), the alerts against the truth and the posts founded against the
faction's knowledge at the time.

## 8. PROPOSED constants (BALANCE.md, a new "Strategic buildings" part) and config

| Name | Value | Why |
|---|---|---|
| `TowerSight.MIN_HEIGHT` | **6** | a platform must stand above the 5-high walls |
| `TowerSight.HEIGHT_CAP` | **16** | heights above count as 16; templates stop at 16 (the alarm box's top, 2.1) |
| `TowerSight.EYES_GAIN` | **1/32 a block** | x1.5 at 16 |
| `TowerSight.TOOL_GAIN` | **1/24 a block** | x1.67 at 16: "even more bonus to any zoom type tool" |
| `TowerSight.LOOK_CEILING` | **120** (across the ground) | under vanilla's 128 eye to eye with up to 44 blocks of height between (4.5) |
| `TowerSight.RECON_CEILING` | **100** (from the target's centre) | the yard's farthest point stays under 128 (4.5) |
| V, the player's view (not a constant) | **min(160, view distance x 16)**, read live | no look reaches farther than the server would send a player there (4.2, 4.7) |
| `TowerSight.OPEN_RAYS` / `OPEN_MIN` / `OPEN_TEMPLATE_MIN` | **32 / 24 / 28** | open while three quarters of the view is clear; a template must leave room for clutter |
| `TowerSight.OPEN_REACH`, `OPEN_DROP` | **8, 1** | the rays go 8 out and 1 down from the eye |
| `TowerSight.OPEN_SCAN_TICKS` | **1200** | a closed platform is noticed within a minute |
| `Horizon.DIRECTIONS`, `Horizon.STEP` | **64, 4** | about 2 kB per tower |
| `ReconOptic.SPYGLASS.field` | **10** degrees either side | a player's zoomed view is about 6 either side at the default field of view, 10 at the widest (1.1) |
| `Towers.INNER_RING` | **12** (Chebyshev from the centre) | the recon standoff holds (3.2, 4.8) |
| `WATCHTOWER` height | **16** (template 8 to 16) | two laps of the stair |
| `WATCHTOWER` stairwell mouth | **3** cells | the climb from step H - 3 needs 3 clear blocks (3.1) |
| `WATCHTOWER` stone floor | **297**, at least 36 of it cobblestone | 261 for the tower, 12 cobblestone for the 7 stairs, the builder's reserve of 24 tool stones |
| `Watch.SWEEP_TICKS`, `Watch.SWEEP_RAYS` | **40, 8** | as a recon sample's rhythm |
| `Watch.SCOPE_EVERY`, `SCOPE_HEADINGS`, `SCOPE_STEP_TICKS` | **600, 18, 20** | a 360-tick pan (18 headings of 20 degrees cover the round with a 10-degree field) under vanilla's 1200-tick use |
| `Watch.ALERT_MARGIN` | **48** (zone: Chebyshev 112 from the home centre) | the home area plus about 15 s of a walker's warning |
| `Watch.ALERT_TICKS` | **1200** | as `NOTICE_MEMORY` doubled: a member stays alerted a minute after the last call, bell or horn it heard (5.2) |
| `Watch.CALL_RANGE` | **32** | a called warning is heard as far as a bell is (vanilla's 32); a sound, so no ray (5.2) |
| `Watch.CALL_RELAY_TICKS` | **20** | a guard passes a call on once, a second after it heard it (5.2) |
| `Watch.SIGNAL_DOUSE_TICKS` | **1200** | the fire burns a minute after the last sight |
| `Watch.LINE_EVERY` | **1200** | one alert line a minute, to member players within hearing |
| `Gatehouse.ENEMY_CLEAR` | **16** | a gatekeeper opens a piston gate only with no enemy fighter in its sight within 16 of the gate (2.3) |
| Obsidian for a faced gate | **about 16** | the outer face within 2 of the gateway and the course above it (2.3) |
| `war.maxOutposts` (config) | **2** per settlement (0: no posts) | the one new config key |
| `OutpostRules.RING_MIN`, `RING_MAX` | **80, 104** | beyond the home area (64), within the home tower's sight |
| `OutpostRules.FROM_HOME_TOWER` | **96** | the home lookout's eyes on a 16 platform |
| `OutpostRules.CONE` | **45** degrees | toward the nearest known enemy |
| `OutpostRules.ENEMY_MIN` | **69**, for every cell of the pad | the recon standoff plus 8: the platform stays 48 or more from every yard place (4.8) |
| `OutpostRules.STRUCTURE_MARGIN`, `WORK_MARGIN`, `SITE_STEP` | **16, 24, 8** | |
| `OutpostRules.FOUNDATION_MAX` | **4** | |
| `OutpostRules.GAP_TICKS` | **24000** | one founding a day at most |
| `OutpostRules.MIN_SOLDIERS` | **6** | the party rule's floor |
| `Outposts.SHIFT_TICKS`, `RELIEF_WAIT` | **24000, 6000** | a day's shift; the wait for a late relief is inside the plan |
| `Outposts.RELIEF_ARROWS` | **32** | |
| `Outposts.SITE_RETRY` | **12000** | a builder that met enemies tries again after half a day |
| `Outposts.WORK_KEEP_OFF` | **4** | own work sites keep off the pad |
| `Outposts.STRIKE_RANGE` | **160** | a post near home is a threat worth a strike |
| Post look: distance, watch | **24 to 48, 600 ticks** | a small target; the recon's minimum watch |
| Recon sample's soldier box | **20 up, 12 down** (for every base) | a lookout on a tower is counted; no record of the watched base is read (4.8) |

## 9. Proposed README and BALANCE text

README, under the war and the buildings: "Factions build watchtowers. Anyone standing on a tower's open platform sees
farther (half again from 16 blocks up), and farther still through a spyglass raised to the eye and pointed; nothing is
seen beyond 120 blocks, nor beyond what the game would show a player standing there, and a spyglass carried or lowered
gives nothing. Lookouts keep watch from the towers: what they see at home is known at once, and when enemies come they
call out a warning, so the workers who hear it come inside and the guards take that side's gate; with nobody on the
tower, nobody is warned. Factions also build tower posts on the road toward
an enemy they know of. A post is not a base: it never recruits, nobody respawns there, and it never keeps a faction
alive. Its lookouts serve one-day shifts, carry what they saw home, and light a signal fire the home tower can see when
enemies pass. An enemy who breaks a post's standard takes it out."

BALANCE: the table of section 8 under "Strategic buildings", marked PROPOSED until the live check, and `war.maxOutposts`
in the config list.

## 10. Tests

### 10.1 Unit tests (pure, `src/test/java/com/factionclash/logic/...`)

| Class | What it proves |
|---|---|
| `campaign/TowerSightTest` | no factor below 6; the factors at 6, 8, 12 and 16, and a height above 16 counted as 16; the tool factor above the eyes factor at every height; a tool not in use or outside its field gives the eyes' value; the ceilings 120 and 100; every result at most V (96 at view distance 6, 120 at 8, unchanged at 10 and more); every value of the worked table in 4.2 |
| `campaign/ReconOpticTest` (extended) | the spyglass's zoom 96/72 and field 10, usable with no tech level; a placeholder row with a tech level is not usable at `NO_TECH` and never chosen by `best` |
| `structure/TemplateCheckTest` | the watchtower at every height 8 to 16 and every style is climbable (door to platform; 2 clear over every standing cell, 3 over every cell climbed from, for a walker 1.98 tall), buildable (every block from its named standing cell, within 4.5 of the eye at 1.62 above it, never into that cell or the one above, the way out open) and open (28 of 32); each fails on a broken plan: one step missing, a stairwell mouth of 2 cells (the climb from step H - 3), the door opening onto ring cell 1 (all not climbable), the platform ordered before the stair, a block 5 from its standing cell's eye (both not buildable), posts 1 high on the corners (not open); a template of 17 is refused (the alarm box) |
| `campaign/HorizonTest` | a ray over the profile is clear and under it blocked; the walk crosses chunk borders in order; a cell the caller marks unloaded is answered from the profile, never asked for as a block (the pure walk's half; the game's half is `loadedClipNeverLoadsAChunk`) |
| `campaign/OutpostRulesTest` | each condition of 6.3 false in turn; the site: the ring, the cone, explored sectors only, every pad cell 69 from a reported base, the structure and work margins, the foundation limit, the view from the home tower and its samples only in the home area or explored sectors; the function takes only the faction's knowledge (its signature has no world list) |
| `campaign/WhereaboutsTest` (extended) | a post lookout's plan is the shift end plus the relief wait plus the walk; a relieved lookout home early is never missing |
| `campaign/SightingsTest` (extended) | the `TOWER` source files, ages and merges as the others |

### 10.2 GameTests (`gametest/StrategicGameTests`; each test that runs a job has its own batch)

GameTest platforms are about 29 blocks apart on a flat world near y = -60, so ranges of 64 to 120 do not fit. Tests
scale the looks as `BaseState.testSight` and `ReconOptic.scaled` do: a test sets `TowerState.testRange`, the ground
value of the looks it checks (10), so the ground sees 10 (13 with a spyglass raised), a platform 8 up 12 with the eyes
and 17 with a spyglass raised. Every observer on a platform stands on the rim post facing its target, and every test
that expects a look to fail for a reason of the rule first asserts the line of sight is clear: from an 8-high platform's
middle the floor hides the ground 12 to 15 out (3.1), which would make those tests pass for the wrong reason. The posts'
distances and times do not fit either: a test post takes test values set on its record, as `testHalf` and `testSight`
are on a base (a ring of 16 to 22 from its test home, a standoff of 12 from a test enemy base, a shift of 600 ticks, a
relief wait of 100, a grace of 200), and the pure rules are tested at their real values in 10.1. The alert's sound
ranges scale the same way (`Watch.testCallRange`, `Watch.testBellRange`, `Watch.testHornRange`: transient, set by the
test and cleared after it). Towers are placed with `Blueprint.placeAll` (except in the build test), in structures with
`skyAccess = true`; bases through `GameTestBases.register`, always cleaned up.

| Test | Batch | Checks |
|---|---|---|
| `towerTemplatesAreBuildable` | `workers_static` | the generated watchtower plans pass `TemplateCheck` in the game's own block terms |
| `lookoutOnPlatformSeesFarther` | `towers_sight_eyes` | an enemy soldier 11 out from the rim post: a lookout there files a sighting; the same lookout on the ground, and on a dirt pillar 8 high, does not |
| `spyglassCountsOnlyRaisedAndInField` | `towers_sight_tool` | on an 8-high platform's rim, a target 15 out (beyond the eyes' 12 there and the ground spyglass's 13, within the platform spyglass's 17): seen with the spyglass raised and facing it; not with it lowered, in the backpack, raised facing 30 degrees off (outside the 10-degree field) or facing away |
| `closedPlatformGivesNothing` | `towers_closed` | blocks two high on the platform (the open test's rays pass about 1.3 above the floor at the rim, so blocks one high would leave it open) that close 9 or more of its 32 directions, all on the side away from the target, the line to the target asserted clear: the open scan turns false within 1200 ticks and the target at 11 is not seen; removed, it is seen again |
| `enemyOnOurTowerGetsTheRule` | `towers_equal` | an enemy scout on a trip (its field look runs) on our rim post files its own sighting of our soldier at 11; on the ground beside the tower it does not |
| `enemyOnHomePlatformIsAnIntruder` | `towers_alarm` | an enemy soldier on a 16-high home platform is in the alarm box and handed to the guards (the template's top stays under the box's 17) |
| `soldierBelowTargetsNpcOnPlatform` | `towers_target_box` | ST0, on a platform of placed blocks (no template needed): an enemy soldier passing under a platform 8 up picks the NPC at its edge as its target, as it picks a player standing there; a monster below does the same |
| `archerOnPlatformHitsTheGround` | `towers_archer` | ST0, placed platform: an archer at the edge of a platform 16 up shoots an enemy 8 out across the ground (17.9 in 3D), the line asserted clear |
| `archerBelowKeepsItsReach` | `towers_archer_up` | ST0, placed platform: an archer on the ground does not shoot an enemy standing at the platform's edge 16 up and 8 across (17.9 in 3D, beyond its 16), as today; the line is asserted clear first (from the platform's middle the floor would hide the target and the test could not fail) |
| `lookoutHoldsItsPlatform` | `towers_hold` | a lookout on duty with an enemy out of range below and a melee enemy coming up the stair: it shoots, it does not walk toward the one or kite down the stair from the other |
| `lookoutIsNeverDrafted` | `towers_draft` | a raid launched (by the council and by `/fc admin raid`): the home tower's lookout stays, an archer of the same base goes (the positive control); a post's lookout on shift is not in the census |
| `watcherOnTowerIsALineNotAnAlert` | `towers_watcher` | an enemy fighter standing on a platform inside our alert zone, in view of our lookout: a line and a sighting, no alert; the same fighter walking on the ground there: the alert (the positive control) |
| `loadedClipNeverLoadsAChunk` | `towers_chunks` | a look whose ray crosses a chunk far off that nobody holds: afterwards the chunk is still not loaded (`hasChunk` false) and the ray was answered by the profile, or blocked without one |
| `builderBuildsTowerFromItsStair` | `towers_build` | a builder with the materials staged builds an 8-high tower: every block placed from its plan's standing cell (the builder's cell logged at each placement), within a player's reach, no dig-out and no stuck recovery, done within a bound |
| `scoutReconsFromOwnTowerInBand` | `towers_recon` | a recon order, an own tower in the (scaled) band: a good report from the platform, no dirt taken, told at the station |
| `standingWatchIsNeverARecon` | `towers_no_order` | a lookout on a tower in band with no order: no recon in any report; the council has no estimate |
| `homeTowerKnownAtOncePostCarried` | `posts_knowledge` | a sighting from the home tower is in the faction's ledger at once; one from a post only after the relieved lookout reports at home |
| `lastSettlementFallsWithStaffedPost` | `posts_elimination` | the settlement's heart broken: the faction is eliminated, the post's lookout dies, the post is ABANDONED, `survivors` excludes the faction |
| `postStaffGoMissingOnShiftPlan` | `posts_rollcall` | a lookout held at the post past its plan and the grace is MISSING; one relieved on time never is |
| `postIsNotABase` | `posts_not_base` | no recruit appears at the post while the home recruits in the same window (the positive control), a hero rises at home, a member player respawns at home, the Hollow's target picks the home settlement and never the post |
| `postIsNeverABaseTarget` | `posts_not_target` | an `ENEMY_POST` report: `Report.base()` is false, no recon order of the base kind is placed on it, `reportedBase` finds no base for it, the raid target never holds it |
| `postForcesNoChunk` | `posts_chunks` | a standing post with nobody there holds no forced chunk; with its lookout there, only the lookout's traveller tickets |
| `enemyPostFoundOnlyBySight` | `posts_found` | a scout passing a post behind a hill files nothing; in view of the platform with the sign out of view, a post of unknown faction; with the sign in view, the faction's post |
| `brokenStandardLosesThePost` | `posts_standard` | an enemy breaks the sign: the post is LOST; its faction's belief changes only when its lookout or a relief sees it |
| `signalFireAlertsHome` | `posts_signal` | the post lookout sees an enemy and lights the fire; the home lookout sees it and calls: a worker outside within hearing walks in, no guard leaves the walls |
| `alertNeedsSomeoneAtTower` | `watch_alert_person` | R2: an enemy fighter in the zone, in clear view of the home tower's empty platform: no worker walks in, no line is told; a lookout on the rim post spots it and calls, and a worker outside within hearing walks in (the positive control); with no lookout, a guard standing on the platform spots it and calls the same way (the second positive control, any member there counts) |
| `alertReachesOnlyThoseWhoHear` | `watch_alert_reach` | the call range scaled to 8 (`Watch.testCallRange`): worker A within the lookout's call walks in; worker B beyond it but within a guard's who heard the call walks in (the relay); worker C beyond both, but within B's 8, keeps working (workers do not relay) and learns of the alert only as news at the station |
| `bellRungByAPlayerAlertsThoseNear` | `watch_alert_bell` | a mock member player rings the station bell with no call: NPC workers within the (scaled) bell range (`Watch.testBellRange`) walk in and guards keep their posts (no side); a worker beyond it keeps working. Then an arrow from a mock player of another faction rings it: the same workers walk in (a false alert, read from the world) |
| `bellRungByMemberWhoHeardACall` | `watch_alert_bell_npc` | a lookout calls (call and bell ranges scaled); a guard within the call is the member nearest the bell, walks to it and rings it from within reach (never from afar); a worker beyond every call but within the bell's range walks in after the ring, not before. With no call and no alarm, nobody rings the bell (the negative control) |
| `hornAlertsWithinRange` | `watch_alert_horn` | the horn range scaled to 24 (`Watch.testHornRange`): a post lookout blows its horn on sight; a worker within 24 walks in and a guard takes the gate on the post's side; a worker beyond 24 keeps working. The home tower's horn alerts the same way with no side: guards keep their posts |
| `emptyPostLightsNoFire` | `posts_empty` | an enemy fighter in clear view of a post with nobody on its platform: the fire stays unlit and no member at home is alerted; with its lookout on duty the fire is lit (the positive control) |
| `pistonGateKeepsRaidersOut` | `defence_piston_gate` | a piston gate placed from its template: the circuit works from the lever; the gatekeeper closes it when the alarm starts; an enemy soldier's path search finds no way through; the gatekeeper opens it for an own worker when no enemy is within the (scaled) 16 and closes it after; a mock player of another faction inside pulls the lever and it opens (equal treatment) |
| `obsidianFacingIsRepairedInObsidian` | `defence_obsidian` | a faced gate's obsidian block broken: the repair queues obsidian and the builder places obsidian from stock, never stone; with no obsidian in stock the cell waits |
| `siteIgnoresBasesNobodyReported` | `posts_site_knowledge` | a test enemy base on the best candidate: chosen while unreported, skipped once reported |
| `outpostSurvivesSaveAndReload` | `posts_save` | the post, its tower (profile included), its staff's posting and the shift survive a save and load |

The hand pour of 2.3 is tested with the traps (`trapper.md` 9.2, `trapLavaHandPour`), and the rule that refuses a full
obsidian ring at a main base by `DefenceCheckTest` (`trapper.md` 9.1).

### 10.3 Sabotages (each must fail a test)

| Sabotage | Fails |
|---|---|
| count a spyglass that is carried or lowered | `spyglassCountsOnlyRaisedAndInField` |
| ignore the field, or widen it back to 30 | `spyglassCountsOnlyRaisedAndInField` (30 degrees off) |
| give the factor for any height, not only a platform | `lookoutOnPlatformSeesFarther` (the dirt pillar) |
| skip the open check | `closedPlatformGivesNothing` (the closing blocks leave the target's line clear, so only the open check can hide it) |
| drop a ceiling or V, or give the tool the eyes' factor | `TowerSightTest` |
| read the observer's faction in the rule | `enemyOnOurTowerGetsTheRule` |
| allow a home platform above 16 | `TemplateCheckTest` (17 refused), `enemyOnHomePlatformIsAnIntruder` |
| keep the 4-block target box | `soldierBelowTargetsNpcOnPlatform` |
| measure the archer's range in 3D for a target below | `archerOnPlatformHitsTheGround` |
| measure it across the ground for a target above too | `archerBelowKeepsItsReach` (the target in view at the platform's edge) |
| leave the ranged goal's approach or kiting on for a lookout | `lookoutHoldsItsPlatform` |
| draft lookouts with the other soldiers | `lookoutIsNeverDrafted` |
| raise the alert for a watcher on a platform | `watcherOnTowerIsALineNotAnAlert` |
| raise the alert from the tower or its record with nobody on the platform | `alertNeedsSomeoneAtTower` |
| alert every member of the base at once (a base-wide `alertUntil`) | `alertReachesOnlyThoseWhoHear` (worker C) |
| skip the guards' relay | `alertReachesOnlyThoseWhoHear` (worker B) |
| let workers relay too | `alertReachesOnlyThoseWhoHear` (worker C) |
| alert only from NPC sweeps, ignoring a bell a player rings | `bellRungByAPlayerAlertsThoseNear` |
| start the alert only from lookouts, ignoring another member on the platform | `alertNeedsSomeoneAtTower` (the guard) |
| ring the bell from the record or from afar, with nobody walking to it | `bellRungByMemberWhoHeardACall` |
| ring the bell with no call and no alarm | `bellRungByMemberWhoHeardACall` (the negative control) |
| let a horn alert every member at any range, or give the home tower's horn a side | `hornAlertsWithinRange` |
| light a post's fire from its record with nobody on duty | `emptyPostLightsNoFire` |
| a gatekeeper that opens with an enemy near, or a lever that answers only to members | `pistonGateKeepsRaidersOut` |
| repair a faced cell in the wall's old material | `obsidianFacingIsRepairedInObsidian` |
| accept a watch with no order as a recon | `standingWatchIsNeverARecon` |
| put posts in `livingBasesOf` | `lastSettlementFallsWithStaffedPost` |
| make a post a home area | `postStaffGoMissingOnShiftPlan`, `homeTowerKnownAtOncePostCarried` |
| run the settlement pass (recruiting) for a post, or use it as a respawn, revival or Hollow target | `postIsNotABase` |
| make `ENEMY_POST` a `base()` kind | `postIsNeverABaseTarget` |
| force a post's chunks | `postForcesNoChunk` |
| file an `ENEMY_POST` without a ray, or name its faction unseen | `enemyPostFoundOnlyBySight` |
| let the site rule read `data.bases` | `siteIgnoresBasesNobodyReported` |
| mark a post's loss known when the standard breaks | `brokenStandardLosesThePost` |
| let a ray read an unloaded chunk (`getBlockState` in place of `getChunkNow`) | `loadedClipNeverLoadsAChunk` (a pure `HorizonTest` cannot see a game-side load) |
| a stairwell mouth of 2 cells, or the builder's reach measured from the feet | `TemplateCheckTest`, `builderBuildsTowerFromItsStair` |

### 10.4 Live acceptance (dedicated server, `docs/HANDOFF.md` 4)

An 8-day campaign with no operator command, `tools/rolltrack.py` running, on a server at view distance 8 (V = 128;
`tools/setup_server.sh` sets 6 today, task O6):

1. Every settlement whose faction knows an enemy builds its home tower; time to build and the builder's stuck
   recoveries against the workers' mean; no block placed out of reach (the builder's position at each placement, logged).
2. Lookouts on duty most of the time; every sighting from a tower matches an enemy truly in range at that tick (no false
   sighting); every alert starts from a member on a platform who saw an enemy fighter truly in the zone (none from an
   empty platform), or from a ring of the bell, counted apart with who or what rang it; the workers it reached inside
   during alerts, and those it did not reach counted; no guard beyond the walls plus 4 during an alert without an
   intruder there.
3. Recons: how many were watched from towers and how many from pillars, their coverage and verdicts; every launch still
   rests on a good, fresh focused recon (`warcheck.py`'s launch table); scouts hit on pillars, knocked off and killed
   counted (the ST0 effect) against R8's none in 18, and the war rate against R8's. Lookouts: how often one was knocked
   off its rim, how often it left its platform (never, while on duty), how many enemy watchers stood in a zone and
   raised no alert, and no look longer than V.
4. Posts: each founded in explored sectors and at least 69 from every base its faction had reported then (checked
   against the faction's reports at the founding tick); shifts on time; no lookout presumed dead while alive; signal
   fires seen and alerts raised; any post lost, and how its faction learned.
5. The war: launches and their outcomes against the R8 campaign; a faction eliminated with a post standing dies whole.
6. Tick time within 10% of the last campaigns (6 to 9 ms), ST0's taller target search included; no chunk loaded by a
   look (the server's loaded chunk count with and without towers on the same seed); the horizon profiles' and site
   searches' chunk requests never more than 2 a tick, no blocking chunk read on the server thread for them, and none of
   their tickets left behind.
7. Screenshots for the owner (`docs/screenshots/towers/`): a tower, a lookout scoping, a signal fire lit, a post with its
   standard.

## 11. Tasks (in order; one agent each)

| Task | Size | What | ROADMAP |
|---|---|---|---|
| **ST0** | M | Fight parity for height: the target search finds an NPC (and a monster) at any height within the follow range (the NPCs' goals on NPCs and on monsters, `FactionNpc.java:190-193`, and the monsters' goal on NPCs, `FCEvents.java:82`); an archer's range to a target below it measured across the ground (3D otherwise, as today). Its GameTests stand on platforms of placed blocks, so it needs no template. Re-run the recon, tall-tree and mine GameTests | Phase 3 prerequisite; can land at once (it closes HANDOFF 6's recon item 4) |
| **ST1** | S | Pure `TowerSight` (with V as an input), `ReconOptic`'s field (10) and zoom, the pure ray walk and horizon test; unit tests | Phase 3, "Forward outposts and perimeter expansion" |
| **ST2** | M | Templates: `BuildingTemplate`, `TemplateGen`, `TemplateCheck` (the player's reach from the eye, the 3-cell mouth, ring cell 0 at the door, heights 8 to 16); the watchtower template and styles; `ProjectLayouts`' WATCHTOWER plan; a templated `Project` saves its template, size and style; the builder places from the plan's standing cell, does not dig out of a failed walk on a template, and clears every project's blocks in the way through `BlockWork` at player speed with vanilla's drops; craft rows for the campfire, the hay bale and flint and steel (vanilla's recipes); unit tests | Phase 3, "Procedural buildings from templates" (its first template) |
| **ST3** | M | The home tower: the director's rule (297 stone, 30 planks), the inner-ring site, the build, `TowerState` and `Towers`, the game-side `LoadedClip` (here, not in ST5: the open scan and the profile need it), the open scan, the horizon profile through throttled tickets of the mod's own read off the server thread, the recon sample's box at 20 up; re-run `recon.md` 3.3's coverage tables with the tower | Phase 3 |
| **ST5** | M | Every sight of 4.4 reads the rule through one helper (V read from the server) and `LoadedClip`; the equal-treatment GameTests | Phase 3 |
| **ST4** | L | The lookout role and `WatchJob`: hiring inside the cap (`LOOKOUT` in the ranged count, `FactionDirector.java:171-172`, or an archer retrained), never drafted (846-860, 1150-1153), rim posts, holding the platform (no approach, no kiting), sweeps and scope sweeps, `TOWER` sightings, noticing from the platform, the lines, the alert as a person's warning (5.2, the lead reading R2 of the owner's second answer; the call, the guards' relay, each member's own alert time and the bell rung by a member who walks to it are lead defaults) with the watcher rule, and the station bell bought by the trader (ST7's home part) | Phase 3 |
| **O1** | M | `OutpostState`, its save, `Outposts.tick`, and every never-a-base guard of 6.2 with its tests first, `DigOut` and `WorkSafety.mayDig` protecting a post's plan among them | Phase 3, "Forward outposts" |
| **O2** | M | `OutpostRules.want` and `site` (pure), the site search bound to knowledge, its heightmap reads under ST3's throttle | Phase 3 |
| **O3** | L | The far build: the outpost project, the site chest, one or two loads with a pickaxe and an axe, the ground prepared by hand at player speed, day trips | Phase 3 |
| **O4** | M | Staff and shifts: hiring, the relief and what it carries, the roll call's plan, the cache, damage reports, the standard and the knowledge of a loss | Phase 3 |
| **ST6** | M | Recon from a tower (after O4: only a post's tower can lie in another settlement's band, so before posts it is checked by GameTests alone): towers among the vantages, lookouts take orders at home, the tower factor in `reconSight`; an as-built note in `recon.md` | Phase 3 |
| **ST7** | S-M | Signals: the signal fire (light, douse, seen), the horn, the alert called by the member at home who sees a post's signal, and no signal from a post with nobody on duty (R2); the station bell bought by the trader can land with ST4 (it is a home item) | Phase 3 |
| **O5** | M-L | Enemy posts: the `ENEMY_POST` report (never a `base()` kind; its faction only when seen), the lookout sweep's row for it, the post look, the strike with its own target field (question 4) | Phase 3 |
| **O6** | S | Operators and docs: the dump, `sim.py`, `rolltrack.py` and `warcheck.py`, `tools/setup_server.sh` at view distance 8, README, BALANCE, the config file, HANDOFF, ROADMAP | Phase 3 |
| **O7** | L | The live check of 10.4 | Phase 3 |
| **ST8** | M | The gatehouse (2.2) with its piston variant (2.3): the template and its circuit, the gatekeeper's lever rule, paths through a closed gate, craft rows for pistons, sticky pistons and the lever (vanilla's recipes); `pistonGateKeepsRaidersOut`. At posts and towers at once; at the main base only once the Phase 2 TNT breach exists | Phase 3 (owner, 2026-12-02) |
| **ST9** | M | Obsidian facing (2.3): the facing template, the plan's material change, repairs in obsidian, a faced gate beside iron doors or a piston gate; the full ring left to `DefenceCheck` (`trapper.md` 3.2); `obsidianFacingIsRepairedInObsidian` | Phase 3, wave 3E with casting (`vanilla_coverage.md` L9) |

ST0 to ST5 (ST4 with the station bell) are a complete first slice, a home tower with its lookout, and can be built and
checked live before any outpost exists. ST6 and ST7 come after O4: a recon from a tower needs a post's tower in an
enemy's band (settlements stand 150 or more apart), and the signal fire and the horn are a post's signals. Later, each with its own small design: the forward camp and work camp (far-apart starts), the relay
(then the radio tower), the waystation, trading post and portal post (with `vanilla_coverage.md`), and the defence
buildings the owner allowed on 2026-12-02 (question 5): at posts and towers as those are built, at the main base each
only together with its counter (2.2; section 13). ST8 and ST9 are the first two of those. The hand pour of 2.3 lands
with the traps (`trapper.md` TP7, after ST8 or a wall walk), and the traps are `trapper.md`'s tasks TP0 to TP9.

## 12. Questions for the owner

**Answered on 2026-12-02.** The owner's words, verbatim (" / " marks a line break): "a b c d e you can do all that but
no need to rework the heroes already made / 1 only for towers / 2 lookout soldier / 3 yes / 4 allow them / 5 default /
6 yes to all / 7 Yes / 8 default". The numbers are those of the lead's merged list of eight questions (this section's
five and `vanilla_coverage.md` 6's six); the letters answer the art options of
`docs/heroes-v2/notes/reference-study-2.md` 4. A second answer the same day settled what the first left open (the
end of this section). For this document:

| Owner's item | Question here | Answer |
|---|---|---|
| 1 "only for towers" | 1 | towers only |
| 2 "lookout soldier" | 3 (and 2, asked in the same item) | the lookout yes; question 2 (the tower warning, sent item 2b) got no answer of its own in this answer; the second answer settled it (below) |
| 3 "yes" | 4 | strikes on enemy posts yes |
| 4 "allow them" | 5 (also `vanilla_coverage.md` Q4) | option (b): defence buildings allowed at outposts and towers now, at the main base only together with a counter |
| 5 to 8 | none | `vanilla_coverage.md` 6 |

**What the owner saw.** The owner did not see the question texts below. The lead sent a shorter merged list, and only
what that list says is the owner's decision. Its items for this document, verbatim (the lead's words, not the owner's;
the bold of the sent text is left out):

* Sent item 1: "Height bonus only from built towers? Default: yes, so no bonus from hills, dirt pillars, trees or
  flying heroes."
* Sent item 2: "Lookout role and tower warnings: (a) Add a lookout soldier. It counts toward the garrison limit, is
  never sent on raids, and shoots into the yard from 16 up. Default: yes. (b) When a tower sees enemies, workers
  outside come in, guards take that side's gate, and nobody leaves the walls. Default: yes."
* Sent item 3: "Attacking enemy outposts: after a short look, a council may send a small team to break the standard.
  Default: yes, but never before a base raid that is ready to go."
* Sent item 4: "Defence buildings (gatehouses, wall walks, archers outranging from height, traps, golems, moats). The
  two documents disagree: (a) None for now; decide after the TNT breaching round. This is my default, since you chose
  to keep the hard defence. (b) Allow them at outposts and towers now, and at the main base only together with an
  attack tool that counters each one."

Each question below keeps this document's own text, followed by the decision and what it settles. Where this document
reads more into an answer than the sent item says, the text says so ("the plan reading", or "lead default (owner may
overrule)"); section 13 is the one list of what the answers leave open.

1. **Only built towers, or any height?** Should the vision bonus come only from a built watchtower's open platform, or
   from any height (a hill, a dirt pillar, a tree, a hero hovering)? **Recommended: towers only.** The recon rules are
   calibrated on pillars and hills without a bonus, and a general height bonus would change every recon, every
   woodcutter on its scaffold and every hilltop at once. Anyone of any faction may still use any tower.
   **Decided (owner, 2026-12-02): "only for towers".** Only a standing tower's open platform gives the bonus (4.1);
   hills, dirt pillars, trees and flying or hovering heroes give none (7.4). The recon rules stay calibrated as they
   are.
2. **What does a tower's warning do?** **Recommended: workers outside the walls come in and guards take the gate on that
   side, but no one leaves the walls to meet the enemy** (5.2). An enemy standing on a tower (a watcher, such as a
   rival post's lookout) gives a line, not an alert, so a post near a rival never keeps it shut in. The other choices:
   no alert at all (towers only file sightings and lines), or guards going out to meet raiders (a clear defence boost
   against "keep a hard defence").
   **Default stands, not confirmed by the owner (2026-12-02).** It was sent as item 2(b), in the same item as the
   lookout, and the owner answered that item "lookout soldier", which names the lookout only. The default of 2(b)
   stands: workers outside come in, guards take the gate on that side, nobody leaves the walls (5.2). The watcher rule
   (an enemy standing on a tower gives only a line) was not in the sent text; it stays this document's design. The
   lead will mention the default to the owner, who may still change it.
   **Answered (owner, 2026-12-02, the second answer): "someone has to be there to spot and alert the others of
   enemies".** The lead reading (R2, below): the default's reaction stands, but a person at the tower must spot the
   enemy and call it, and only members the call reaches react. 5.2 is written to it; the watcher rule stays.
3. **The lookout role** *(addition)*: a soldier that keeps watch from towers, lights signal fires and may take recon
   orders whose band holds its tower. It counts inside today's garrison cap (a tower adds no soldier) and is never
   drafted into a raid, but a lookout on the home tower shoots into the yard from 16 up, a new firing position, and from
   there it notices intruders anywhere in the yard it can see (36 blocks where a member on the ground notices within
   24), so more of them are handed to the guards: two small defence effects. **Recommended: yes.**
   Without it, towers are used only by scouts on recon orders, and there is no standing watch, no signal and no early
   warning.
   **Decided yes (owner, 2026-12-02): "lookout soldier".** Sent item 2(a) named what the owner said yes to: it counts
   toward the garrison limit, is never sent on raids, and shoots into the yard from 16 up. The lookout is built as 5.1
   sets it (task ST4). Its noticing of intruders at 36 instead of 24 was not in the sent text: it comes with the role
   as the plan reading (4.4), and the owner may overrule it.
4. **Enemy outposts as targets** *(addition)*: may a war council order a short focused look at an enemy post it knows of,
   then a small strike to break its standard? **Recommended: yes, never before a ready settlement raid.** Otherwise posts
   fall only to whoever happens to meet them.
   **Decided yes (owner, 2026-12-02): "yes".** After a short focused look a council may send a small strike party to
   break an enemy post's standard, never before a ready settlement raid (6.9, 7.2, task O5).
5. **Defence buildings**: gatehouses with iron doors (soldiers could no longer open enemy gates), wall walks for archers,
   archers reaching farther from height, traps, golems and moats all make a main base harder to take. **Recommended:
   none of them now; weigh them after the breaching round (Phase 2, TNT expert) and your word on ranged parity.**
   **Decided (owner, 2026-12-02): "allow them".** This question and `vanilla_coverage.md` Q4 disagreed, so the owner was
   sent item 4 (quoted above), with its options (a) and (b). The answer is (b); the recommendation above (none for now)
   is overruled. In the sent text, which the owner accepted, defence buildings are allowed "at outposts and towers now,
   and at the main base only together with an attack tool that counters each one". What it settles:
   * the five catalogue rows that were marked "defence boost, owner's call" (the wall walk, the gatehouse, the moat, the
     dispenser traps and the golem post) are allowed under the pairing rule of 2.2, the dispenser traps as a lead
     default read "traps" then (the second answer made traps the trapper's, and the separate message allowed lava;
     section 13, reading 3);
   * the six things sent item 4 named (gatehouses, wall walks, archers outranging from height, traps, golems, moats)
     are allowed under the same rule;
   * the owner's standing rule to keep the hard defence (2026-11-25) holds: no main-base item comes without its counter.
   What it does not settle, and the plan readings put on it, are section 13's one list: the home watchtower
   (reading 1, closed by the second answer), "together with" (reading 2), what "traps" covers (reading 3, settled by
   the second answer and, for lava, piston gates and obsidian, the separate message) and archers from height
   (reading 4). Golems taking the faction's side, an addition
   beyond vanilla (`vanilla_coverage.md` M17), is the plan reading of "golems"; the owner may overrule it.

**The second answer (2026-12-02).** The first answer left three points open, and the lead sent the owner this text
(verbatim, the lead's words; the owner saw exactly this):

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

The owner answered (verbatim, line breaks kept; the third line is wrapped here):

> 1 default
> 2 someone has to be there to spot and alert the others of enemies
> 3 there can be a trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a
> distance at the base to bait enemies, but they write in the base anotations where traps are
> Also, everything is subject to more automatic and advanced stuff with in mind of the future tech update

In a separate message the same day the owner added (verbatim): "Lava piston gates and obsidian walls is ok too"

What each settles here. The readings are the lead's, labelled as such; `trapper.md` 0.3 holds the same table.

| The owner's words | The lead reading | What it settles here |
|---|---|---|
| "1 default" | **R1.** The home watchtower counts as a tower. Defence on the tower itself is allowed now with no counter; defence on the main base's walls, gates and ground is main-base defence and needs its counter | section 13, reading 1, closed as the owner's decision |
| "2 someone has to be there to spot and alert the others of enemies" | **R2.** A tower never warns by itself. A warning starts only when a member at the tower (its lookout on the platform; any member standing there counts) sees enemies along a line of sight, and that member alerts the others in a player-like way. The default's reaction stands (workers outside come in, guards take that side's gate, nobody leaves the walls), but only members the alert reaches react; others learn later, as news. No one at the tower, no warning. The same holds at an outpost | question 2; the alert of 5.2 (calling out, the guards' relay, the bell, the horn), the signals of 5.3, a post with nobody on duty (6.6); tests in 10.2 |
| "3 there can be a trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a distance at the base to bait enemies, but they write in the base anotations where traps are" | **R3.** A new role, the trapper, makes traps. Powder snow traps and the other kinds a trapper makes become allowed through it. TNT traps are allowed for the trapper as bait placed at a distance from the base; the lead default for "a distance" was outside the 16 blocks from the walls box of `breaching.md` 6.5 and inside the 64-block home area, so still "at the base" (owner may overrule); since 2026-12-03 it is the owner's decision (`trapper.md` 11, question 2). Every trap is written into "the base anotations": a trap register the faction keeps at its base, which its own people read | section 13, reading 3; the 2.2 trap rows; `trapper.md` |
| "Also, everything is subject to more automatic and advanced stuff with in mind of the future tech update" | **R4.** A standing principle: every design is built now in a basic, player-like vanilla form and leaves room for more automatic and advanced versions from the future tech tree. Nothing vanilla moves behind a tech level | 2.2's intro, 6.12's advanced versions |
| "Lava piston gates and obsidian walls is ok too" | **R5.** Defenders' lava (a hand pour from a bucket, and lava traps such as a dispenser that places lava), piston gates (vanilla sticky-piston gates closed from inside) and obsidian walls are allowed under the same rule: at outposts and towers now, at the main base only together with an attack tool that counters each one. The owner's "obsidian walls" is read as covering obsidian-faced gates too (a lead default until 2026-12-03; since then the owner's decision, `trapper.md` 11, question 4). All player-like: lava collected in buckets from real lava, which flows, burns wood and hurts anyone, its own members included, and is kept off the faction's own wooden buildings and roads; obsidian cast or mined at player speed; pistons, sticky pistons and redstone from vanilla recipes, the slime balls from slimes or a wandering trader (2.3) | 2.2's gatehouse, moat and new obsidian rows; 2.3; section 13, reading 3 and the counters table; tasks ST8 and ST9 |

The pairing rule still holds for traps at a main base. Each of the three points has an answer. Where an answer
leaves room (how far "a distance" is for bait, the trap kinds left out as TX1 to TX3, faced gates, field traps, who
pours lava, the bell relay), lead defaults fill it and the owner may overrule them (section 13; `trapper.md` 11).
On 2026-12-03 the owner answered `trapper.md` 11 with "All the latest questions : default": the distance, faced gates,
field traps and who pours lava are now his decisions, and so are "no device warns by itself" and the home bell heard
whoever rang it (section 13).
The sent defaults for the first three, verbatim: the bait lies "more than 16 blocks from the walls, still inside the
64-block home area, away from roads and paths"; for "obsidian walls" covering faced gates, "yes, both. At the main base,
faced gates come once attackers can blow through the wall beside them with TNT; a full obsidian ring waits until they
can mine through it"; for a trap more than 16 blocks outside a main base's walls, "yes. Closer traps wait for theirs."
Who pours is quoted in 2.3, the warning in 13.
TX1 to TX3 were shown to the owner on 2026-12-03 and not overruled, and stay lead defaults. The bell relay (the
guards passing the call on, who rings the bell) was not asked and stays a lead default.

## 13. Open items (not questions)

* **What the defence answer leaves open** (question 5, sent item 4, dated 2026-12-02). This is the one list of it;
  `vanilla_coverage.md` 6 (Q4) and 6.1 point here with the same numbers. The sent text, which the owner accepted, reads
  "at outposts and towers now, and at the main base only together with an attack tool that counters each one". Reading
  1 is closed by the owner's second answer ("1 default"); reading 2 is closed as the plan reading; reading 3 follows
  the second answer and the owner's separate message of the same day, with lead defaults inside it; reading 4 is a
  lead default (owner may overrule). Three of reading 3's lead defaults (the bait's distance, faced gates and traps
  outside the walls) are the owner's decisions since 2026-12-03 (`trapper.md` 11, questions 1, 2 and 4).
  1. **The home watchtower** (closed: the owner's decision, "1 default", 2026-12-02; the lead reading R1, section 12).
     It was the lead's default, sent to the owner as point 1 of the text quoted there. At face value the home
     watchtower is a tower. So defence on the tower itself (its lookout shooting from the platform, anything built on
     the tower) is allowed now with no paired counter. Defence on the main base's walls, gates and ground (a gatehouse,
     a wall walk, a moat, traps, golems) is main-base defence and needs its counter. The sent text shows only that the
     tower stands inside the walls: item 2(a) has its lookout shoot "into the yard from 16 up".
  2. **"Together with"** (closed: the plan reading). The plan reads "together with" as: the counter lands in the same
     wave as the defence item, or already exists when the item lands. So the TNT breach of Phase 2 (`breaching.md` X1
     to X3) meets it for a Phase 3 gatehouse. Each pairing is still checked in a campaign and judged by
     `tools/warcheck.py`'s launch table, as other fight-changing batches are. The number is kept so the readings keep
     their numbers.
  3. **What "traps" covers** (settled by the owner's second answer of 2026-12-02 and, for lava, piston gates and
     obsidian, his separate message of the same day, section 12; the lead readings R3 and R5, with lead defaults
     inside them, owner may overrule). Traps are the trapper's: "there can be a trapper
     specialist npc, that can make traps". The kinds it makes are covered (`trapper.md` 3.3, TK1 to TK7): covered
     pits, wire and plate dispenser traps, powder snow trenches, cobweb screens, dispenser lava traps and the TNT
     bait. TNT comes in only as the bait, left "at a distance at the base"; the distance, a lead default until the
     owner's answer of 2026-12-03 (`trapper.md` 11, question 2), is beyond 16 blocks of the walls box and inside the
     home area (`trapper.md` 4.2), so `breaching.md` 6.5's "Never at home" gains one exception (its amended text). TNT
     under a pressure plate or a tripwire stays out everywhere (`trapper.md` TX3, lead default, shown to the owner on
     2026-12-03 and not overruled). Every trap is written in the trap register (the owner's "base anotations",
     `trapper.md` 5). The separate message, "Lava piston gates and obsidian walls is ok too", adds defenders' lava (a
     hand pour and lava traps), a moat of lava where `trapper.md` 3.5 allows it, piston gates and obsidian walls, read
     as covering obsidian-faced gates too (R5; the owner's decision since 2026-12-03, `trapper.md` 11, question 4;
     2.3). Water moats are settled as before; a magma or bubble
     ditch counts as a moat only as the plan reading (2.2); a magma gateway floor (`vanilla_coverage.md` U8) is no
     moat and stays the owner's pick. Still the owner's pick in `breaching.md` 13: every attack-side tactic (a TNT
     cannon, raiders pouring lava, ender pearls thrown over a wall, scaling a wall with dirt or ladders). Traps outside
     a main base's walls: beyond 16 blocks of the walls box a trap is a field trap, allowed now; within 16 it is
     main-base defence and waits for its counter (owner, 2026-12-03, `trapper.md` 11, question 1; `trapper.md` 3.1).
     Before the second answer and the separate message this reading covered only pit traps, tripwire traps that fire
     dispensers and dispenser traps, and left lava, buried TNT, powder snow, cobwebs, piston gates and obsidian to the
     owner.
  4. **Archers from height** (lead default, owner may overrule). Sent item 4 named "archers outranging from height".
     This document delivers it through ranged parity's real arrow flight (`vanilla_coverage.md` W3, sent item 6a, which
     lands with the TNT expert), never through the tower factor: arrows fly as far as a player's, so height adds reach
     as it does for a player, and the tower factor stays off fight ranges (0, 4.4, 4.7, 7.6). A tower factor on
     archers' reach would be a separate addition. Every archer reach of 16 or 20 in this document (4.7, 4.8, 5.1, 7.3,
     and 10.2's `archerOnPlatformHitsTheGround` and `archerBelowKeepsItsReach`) is today's; once ranged parity lands
     they take its reach, and 4.8's standoff holds only while an archer shoots only what its target search (48) picks.

  What follows for the counters: those available are the TNT breach (Phase 2) and shears on tripwires
  (`vanilla_coverage.md` T8's port, wave 2B; raiders who take shears to a wire they know of are PROPOSED, `trapper.md`
  TP3). Ladders over a wall (`breaching.md` 13's scaling) and ender pearls thrown over a
  wall are attack-side tactics, so they count as counters only once the owner picks them. A main-base wall walk names
  ladders as its counter (2.2), so for now it has no settled counter: its own design must name one the owner has
  settled, or wait for the owner's pick. A main-base moat has none either: the TNT breach is no counter to it, since a
  charge in water breaks nothing (`breaching.md` 13, water moats).

  The second answer and the separate message (section 12) bring `trapper.md` 3.6's counters for the traps, lava,
  piston gates and obsidian.
  The table is copied from there (PROPOSED where its status says so); `trapper.md` stays the source:

| Defence | Counter | Status | Earliest at a main base |
|---|---|---|---|
| TK1 covered pit, TK2 wire dispenser | shears on the wire: T8's port, and raiders who take shears and disarm a known wire | port settled (T8); behaviour PROPOSED (TP3) | with TP3, wave 3A (after T8 in 2B) |
| TK3 plate dispenser | spot it; step round or break the plate | PROPOSED (TP3) | with TP3, wave 3A |
| TK4 powder snow | leather boots for raiders who know | PROPOSED (TP5) | with TP5, wave 3A |
| TK5 cobweb | cut with a sword or shears | PROPOSED (TP5) | with TP5, wave 3A |
| TK6 lava trap, hand pour | TNT breach bypass (gate-only rule); raiders' water buckets | bypass settled (Phase 2); water PROPOSED (TP7) | Phase 2 TNT expert and TP7 |
| Lava moat | raiders' water buckets | PROPOSED (TP7) | with TP7 |
| Piston gate | TNT breach | settled | Phase 2 TNT expert |
| Obsidian-faced gate | TNT breach through the wall beside it | settled | Phase 2 TNT expert and 3E (casting) |
| Obsidian ring | pickaxe breach | PROPOSED (TP8) | with TP8 |
| TK7 TNT bait | none: never at a main base | — | — |

* **A warning with nobody watching** (for the owner, 2026-12-03; asked as `trapper.md` 11, question 5; closed: the
  owner answered on 2026-12-03, "All the latest questions : default"). May anything warn the base when no member has
  seen the enemy? Three cases: a tripwire wired to the home bell; `trapper.md` 7's trap sensor and alarm line; the
  home bell rung by an enemy's arrow or wind charge. R2 asks for a person who saw the enemy. The sent default, now
  the owner's decision: "no device warns by itself. A tripwire only rings an outpost's bell, and the staff there warn
  only if they then see enemies. The one exception: anyone who hears the home bell ring is alerted, whoever rang it,
  as a player at home would be." So nothing is wired to the home bell, and the trap sensor and the alarm line stay
  out; a ring of the home bell by any hand, arrow or wind charge alerts whoever hears it ("whoever rang it"). The rest
  stays PROPOSED design: a wire may also ring a post's note block, the post's staff who hear it look that way, and
  the bell's reach is 32 and names no side (2.2, 5.2, 5.3, 6.12). A TNT or creeper blast does not ring a bell (1.1).
* **Glass.** NPC rays stop at glass; a glazed tower top needs the glass sight fix of `vanilla_coverage.md` (which also
  re-runs the recon coverage tables). The owner said yes to that fix on 2026-12-02 (its Q3); the plan puts it in wave 1.
* **Ladders.** A ladder link in the NPC navigator would allow thinner towers and wall walks; until then towers use a
  stair (2.1).
* **Night.** NPC sight ignores light (older than this design, `recon.md` 8). The owner chose on 2026-12-02 to design
  darkness with the towers' lights, not yet (`vanilla_coverage.md` Q3, row L5).
* **The horizon profile** is the land as it was when the tower was finished: bare terrain where the chunk had never been
  generated, the last saved surface (trees, buildings) where it had (4.7); the live check counts how often a look
  relied on it.
* **A lit signal fire with nobody at the post.** A lookout killed after lighting it leaves the fire burning, but once
  the post's area unloads home can no longer see it, where a player at home would still see the smoke (5.3).
* **The rim.** A watcher on the open rim can be knocked off by any hit (vanilla's 0.4 knock-back), as a player there
  can; the live check counts it. A parapet would hide the tower's foot for some 40 blocks (3.1), so none is planned.
* **What the builder may reach.** Templates fix the builder's reach to a player's (2.1). Houses and storage expansions
  keep today's looser test (`NpcNavigator.within`, from the feet, 4.5 across and 4.5 up or down) until they move to
  templates. Neither checks that the block's face can be seen, so the builder may place through the column or a wall
  where a player would have to walk round.
* **The recon spyglass's width.** The built recon sample counts the whole yard through a raised spyglass whose real view
  is about 6 degrees either side (section 1); at the standoff of 61 the yard spans about 22 either side. Older than this
  design (`recon.md` 5.9); the field rule here only demands that the scout face the centre.
* **The view distance.** V depends on the server's setting; a campaign at view distance 6 sees no spyglass bonus beyond
  96 from a tower (4.2). `tools/setup_server.sh` is the lead's to change (O6).
* **The standard** is a sign until leaders' banners exist (L4); then the leader's banner, made at a loom.
* **The radio tower** is the mod's own building: once the tech tree exists (Phase 6) it may need a tech level; a post is
  where a relay would stand.
* **Recon coverage with a tower in the yard** is re-run in ST3; until then `recon.md` 3.3's tables are for a yard without
  one.
* **ST0's reach**: recon scouts on pillars, woodcutters on scaffolds and miners in open shafts become targets from
  below or above, as players are; with no knock-back guard left, a scout hit on its pillar often dies of the fall
  (HANDOFF section 6). The live check measures how often, and the war rate against R8's.
* **Names.** The role "lookout" shares its name with a hero talent (`TalentId.LOOKOUT`); the talent stays as it is, and a
  hero with that talent on lookout duty uses both.

## 14. Critique (2026-11-26)

An adversarial read of this design against the code (the working tree of 2026-12-02), the decompiled vanilla 1.21.1
sources and the owner's standing rules, done the same day the design was written; the fixes are folded into the
sections named. The heading keeps the date of the owner's request it answers. Every row says what was wrong, the
evidence, and what changed. Most severe first.

**How the geometry was checked.** A cell model of the tower in the frame of 3.1 (the ground's walking level y = 0, a
block at y filling y to y + 1), for every H from 8 to 16: the walk from the door through every step to the platform,
with vanilla's step-up rule (2 clear blocks over a cell stood on, 3 over a cell climbed from, for a walker 1.98 tall,
`WalkNodeEvaluator.tryJumpOn`); the material counts; and rays from an eye 1.62 above the platform to a target's eye and
feet on the ground, sampled every 0.02 blocks against the solid cells, from the platform's middle and from a rim post.
The same model gave the blind distances of 3.1 and checked the lines of sight of the platform tests at 8, 11 and 15 out
and of the archer below; the soldier-below test and the closed platform's layout were not cast, which is why 10.2 has
every such test assert its line of sight before it checks the rule.

| # | Severity | What was wrong | Evidence | What changed |
|---|---|---|---|---|
| 1 | blocking | The tower could not be climbed. The stairwell's mouth was 2 cells, so the platform floor stood 2 blocks over step H - 3 and no walker can step up from there. The heights were also inconsistent: with the shaft to H - 1, the floor at H and step i "at height i", the last step is 2 below the floor | `WalkNodeEvaluator.java:293-322` needs the cell climbed from clear to the new floor plus the walker's height; the geometry check fails at every H from 8 to 16 with 2 cells, passes with 3 | 3.1 rewritten in one frame: the mouth is 3 cells, ring cell 0 is inside the door so the walker enters onto clear ground, counts redone (261 stone, 7 stairs, 22 planks, 5 torches); `TemplateCheckTest` fails a 2-cell mouth |
| 2 | blocking | The watchman stood on the platform's middle, from where the floor hides the ground for 25 to 27 blocks round a 16-high tower (12 to 15 round an 8-high one): the home lookout could not see most of its own yard or the tower's foot, and four GameTests (targets 8 and 11 out) would have failed or passed for the wrong reason | the geometry check; the open-view test's rays (8 out, 1 down) never look that steeply, so it could not notice | rim posts (3.1); the lookout, the recon watcher and every test observer stand on the rim facing the target (5.1, 5.2, 5.4, 10.2); tests assert the line of sight first |
| 3 | owner rule (equal treatment) | An NPC on a tower would see farther than a player there. The 120 cap assumed players see NPCs to 160, but a player is sent NPCs only within the lesser of 160 and the server's view distance times 16, and the live checks' server runs view distance 6 (96) | `ChunkMap.java:1296-1304`; `registry/ModEntities.java:19, 27`; `tools/setup_server.sh:29` | every result is also capped by V, read live (4.2, 4.7, 8); the live check runs at view distance 8 and O6 changes `setup_server.sh` (the lead's file) |
| 4 | owner rule (equal treatment) | The spyglass's zoom applied 30 degrees either side; a player's zoomed view is about 6 degrees either side at the default field of view and 10 at the widest | `SpyglassItem.java:12-13`, `AbstractClientPlayer.java:94-95` (0.1 of the field of view), `Options.java:579-590` (default 70, range 30 to 110) | field 10 (4.3, 8); the scope sweep is 18 headings of 20 ticks, a 360-tick use (5.2, 8); the binoculars' placeholder field 20; a sabotage row for widening it back |
| 5 | owner rule (player-like) | The buildability proof ("every block within 4.5 of the builder's eye", cited to `BuilderJob.java:618`) did not describe the code: the builder walks until its feet are within 4.5 across and 4.5 up or down of the block, and the pathfinder picks where it stands, so the pure proof would not bind the game and the builder may place where a player cannot reach | `npc/NpcNavigator.java:129-136`; `mcsrc Player.java:231, 2229-2231` (4.5 from the eye to the block's box) | every block carries a standing cell; the check uses a player's reach from the eye; the builder walks to that cell and does not dig out of a failed walk on a template (2.1, 3.3, ST2) |
| 6 | owner rule (player-like) | "The builder clears natural blocks in the pad, keeping the drops, as `BuilderJob` already does": today a block in the way is removed in `speed()` ticks whatever its hardness, and the block itself is kept, not its loot. A post's pad on a hillside is mostly stone and dirt | `BuilderJob.java:628-637`; `BlockWork.breakNow`, `work/BlockWork.java:209-225` is the player-speed path | every project's clearing goes through `BlockWork` at player speed with the right tool (2.1, ST2); the far builder carries a pickaxe and an axe (6.5, O3) |
| 7 | owner rule (alarm parity) | Templates up to 20 high: anyone standing on a home platform above 16, an enemy raider included, is outside the alarm box, whose top is 17 above the yard's floor | `FactionDirector.java:470-472` with `FightMobility.ALARM_UP` 16 | templates 8 to 16 (2.1, 3.1, 3.2, 4.1, 4.5, 8); a GameTest and a sabotage row |
| 8 | gameplay (defence) | A post's lookout standing for days within 112 of an enemy base would keep that enemy "alerted" for good: workers inside, no remote work. Starting settlements stand 150 to about 280 apart, so a post 80 to 104 out toward a rival is often in its zone | `CampaignStarter.java:192-199` (150 minimum), `tools/setup_server.sh:35` (`fc start 256`) | the watcher rule *(addition)*: an enemy fighter standing on a tower platform gives a line and a sighting, not the alert and not a signal fire (5.2, 7.3, question 2); a GameTest with a positive control |
| 9 | owner rule (knowledge) | A rival's recon box would be sized from "the tallest standing platform of that base": the watcher's AI reading the enemy's `TowerState` | 4.8 item 3 of the first draft | a fixed 20 up (the template's top plus 4) and 12 down for every base (4.8, 7.1, 8) |
| 10 | owner rule (knowledge) | The sweep counted the Hollow's raiders by the lair's tag, which no player can see; the leather helmet is not a mark either (a lair monster gets one only when it spawned bare-headed, and faction NPCs and wild zombies wear them) | `BaseBuilder.java:308-314`, `257`; `mcsrc Mob.java:1041-1083` | monsters are not sweep candidates; the alarm and the lookout's own target search meet them (5.2, 7.5) |
| 11 | owner rule (knowledge) | An `ENEMY_POST` report named its faction "from the standard in plain sight" even when the look saw only the platform; the sign faces home | 3.1 (the standard's side), 6.9 | the faction only when the sign or one of its staff was in view, else a post of unknown faction (6.9); a GameTest |
| 12 | owner rule (knowledge) | The site's "in view of home" ray read terrain heightmaps wherever it ran | 6.4 item 6 | its samples must lie in the home area or explored sectors (6.4, 10.1) |
| 13 | post acting as a base (council) | The lookout was "never drafted" and "inside the cap" only on paper: the party is drafted from the census of combatants in the home box, the operators' raid drafts the same way, and the cap and the ranged share count roles by name, so a `LOOKOUT` would be drafted and would sit outside the 12-soldier cap | `FactionDirector.java:846-860`, `1150-1153`, `171-172`, `244-253` | ST4 adds `LOOKOUT` to the ranged count (or retrains an archer) and excludes it from both drafts; the census counts the home tower's lookout and no post's (5.1, 6.3); `lookoutIsNeverDrafted` with a positive control |
| 14 | post acting as a base (protection) | A stuck NPC digging out, or a worker's dig, would break a post's tower: only bases' plans are protected | `npc/DigOut.java:469-474`, `work/WorkSafety.java:55-60` loop over `data.bases` | posts' plans added there in O1 (6.2, 11) |
| 15 | post acting as a base (targeting) | Nothing pinned that an enemy post is never read as a base by recon orders or the raid target | `Report.java:130-132` (`base()`), `ReconOrders.java:226`, `FactionDirector.java:1072-1080` (`reportedBase`, within 32) | `ENEMY_POST` never a `base()` kind; the strike has its own target field (6.2, O5); `postIsNeverABaseTarget` |
| 16 | owner rule (player-like) | The lookout "never leaves its tower", but today's ranged goal walks toward a target out of range and kites from a melee enemy, which on a tower means down the stair | `NpcRangedAttackGoal.java:100-113, 133-146` | ST4 turns both off while it is on duty (5.1); `lookoutHoldsItsPlatform` |
| 17 | cost (server thread) and fact | `SiteFinder.evaluate` was called cheap and free of full chunk loads, and the profile "bare terrain". `getChunk(..., SURFACE, true)` on the server thread generates a chunk never generated and reads a generated one whole from disk, and on such a chunk the "WG" heightmaps read the live surface, trees and buildings included | `SiteFinder.java:59`; `ImposterProtoChunk.java:112-128`; `ServerChunkCache.java:211-248` (`getChunkFuture` itself blocks on the server thread, and its own ticket lasts one tick, `TicketType.java:19`) | the profile and the site search hold short tickets of the mod's own at status SURFACE, at most 2 new a tick, and read each chunk off the server thread once it is there (4.6, 6.4, 7.9); the profile's description corrected (1, 4.7, 13) |
| 18 | cost (fact) | The stone threshold of 301 left out the 12 cobblestone the stairs are crafted from (the craft row takes that item, and the tool-stone reserve of 24 applies to it), and the plank threshold left out the door and the torches' sticks | `Crafting.java:41` (stairs from cobblestone), `BuilderJob.java:430-447` | 297 stone with at least 36 cobblestone and 30 planks at home; 297 and 40 planks for a post (3.1, 3.3, 6.3, 8) |
| 19 | fact | "It skips a cell that already holds its planned block (to be checked in O3)": it already does, for every project | `BuilderJob.java:342-353, 591-593` (`satisfied`) | 6.5, section 1 |
| 20 | fact | "Needs 20 ticks to lower the spyglass": stopping a use is immediate; 20 ticks is the bow's full draw | `SpyglassItem`; `NpcRangedAttackGoal.java:171` | 4.3 |
| 21 | fact (cites) | The spyglass order is the blacksmith's, not the recipe row; the archers' 3D test is at 130, 144 and 155; the alarm box's top is 17 above the floor, not 16; sightings lines drifted | `work/BlacksmithJob.java:301`; `NpcRangedAttackGoal.java`; `FactionDirector.java:470-472`; `EnemySightings.java:56, 190, 234` | 1.1, 5.1 |
| 22 | fact (saves) | A templated plan would be rebuilt from type and origin only, so a style changed later (a leader's, L4) would reorder a plan half built and break `placed` | `campaign/Project.java:30-39` | a templated project saves template, size and style (2.1, 7.8) |
| 23 | fact | The far build's "one load, about 13 of 18 slots" ignored that mixed stones do not stack, the foundation, and the tools clearing needs | `npc/FactionNpc.java:83` (18 slots) | one or two loads (6.5, 6.11) |
| 24 | consistency | A home tower was offered as a recon vantage and a tower as "higher than the pillar's cap of 20"; settlements stand 150 or more apart, so only a post can be in a band, and templates stop at 16 | `CampaignStarter.java:192-199`; 2.1 | 0, 5.4, 6.8 |
| 25 | consistency (recon standoff) | "69 from every reported base" did not say from what; measured from the post's centre, the platform's near edge would be 43.5 from a yard place, inside the guards' 48 once ST0 lets them look up | 4.8; the yard reaches 23 from the centre | every cell of the pad 69 from the reported centre, so the platform is 48 or more from every yard place (4.8, 6.4, 8) |
| 26 | scope of ST0 | ST0's reach was under-stated: the NPCs' goal on monsters has the same 4-block box, miners in open shafts become targets too, a scout hit on its pillar now often dies of the fall (the knock-back guard is gone), and the search box grows from 9 to 97 blocks tall | `FactionNpc.java:190-193`; HANDOFF section 6 (the recon review's item 2); `NearestAttackableTargetGoal.java:54-56` | 4.7, 7.1, 7.9, 10.4, 13; ST0's tests use placed platforms and re-run the mine tests (11) |
| 27 | tests that could not fail | `closedPlatformGivesNothing`: the closing blocks also blocked the ray, so skipping the open check still passed. `archerBelowKeepsItsReach`: a target in the platform's middle is hidden by the floor, so measuring across the ground for a target above still passed. `spyglassCountsOnlyRaisedAndInField`: a target 15 out is beyond even a raised spyglass on the ground (13). `enemyOnOurTowerGetsTheRule`: an NPC whose job files no sightings files none anywhere. `HorizonTest` is pure and cannot see a game-side chunk load. Five of 6.10's seven guards had no sabotage row, and "no recruit appears" had no positive control | the scaled ranges of 10.2 and the geometry check | the tests rewritten and eight added (10.2); the sabotage table covers every guard of 6.10 and every fix above (10.3) |
| 28 | task order | ST3's open scan and horizon profile need `LoadedClip`, which was ST5's; ST0 "can land at once" but its tests stood on a tower ST2 creates; the standing-cell placement and the clearing fix must precede the first tower; ST6 (recon from a tower) and ST7's fire and horn came before any post existed, though only a post's tower can be in a band and the fire and horn are a post's | 11 | `LoadedClip` moves to ST3; ST0 uses placed platforms; ST2 carries the builder fixes; ST6 and ST7 move after O4, the bell to ST4 (11) |
| 29 | unnamed defence effect | A lookout 16 up notices intruders at 36, covering most of the yard where members on the ground notice at 24: more intruders handed to the guards | `FactionDirector.java:619-656` (`noticed`, 24) | named in 4.4 and question 3 |
| 30 | consistency | "Sightings at home: no change for ordinary members" contradicted "anyone on a platform gets the rule" | 4.1, 4.4 | the witness range takes the factor for whoever stands on a platform (4.4) |

**What was checked and found right.** The section 1 facts not listed above (the layout's coordinates and the two
inner-ring sites, which no plan block touches; the project queue; the base list, elimination and survivors; hearts;
forced chunks and the traveller areas; the home area; guard posts; `Reach`; the sight table's ranges; the vanilla line
of sight, spyglass, bell, horn and campfire facts; the Hollow's sense); the worked values of 4.2, every one recomputed;
the recon standoff from the home tower (48.5); the save behaviour of an older jar; the bell trades (36 emeralds from the
armorer, weaponsmith and toolsmith).

**The owner's questions as they stand** are section 12: 1 (towers only), 2 (what a warning does, now with the watcher
rule), 3 (the lookout, now naming its two defence effects), 4 (strikes on enemy posts), 5 (defence buildings). The
critique adds no question. Most fixes apply a rule the owner already set; two change what the owner would see and are
named here: the watcher rule is an addition (inside question 2), and the Hollow's raiders are no longer seen by a
lookout's sweep, so a lair's raid passing a post no longer lights its fire (row 10). The 10-degree field, the cap V and
the 16-block height limit also change numbers the first draft showed.

The owner's answers of 2026-12-02 settle four of the five questions; question 2 got no answer of its own, so its
default stands, not confirmed by the owner. Section 12 records them with the text the owner saw, section 13 what they
leave open, and this critique is left as it was written. A second answer the same day settled question 2 and the
points the first left open, with a separate message for lava, piston gates and obsidian walls (section 12, "The
second answer").
