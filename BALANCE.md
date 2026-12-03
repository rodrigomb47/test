# Faction Clash — proposed balance values

The original project's numbers (map size, loot tables, upgrade bills, recruitment prices, affix caps, …) were
not available, so every value below is a **PROPOSED** default, chosen to make the simulation progress at a
watchable pace. Most are configurable in `config/factionclash-common.toml` (created in your Minecraft or server
`config` folder on first launch; defaults in [docs/factionclash-common.toml](docs/factionclash-common.toml)); the rest are constants named in the
source.

## Movement (config `movement`)
| Value | Default | Effect |
|---|---|---|
| `unstuckHorizontal` | 4 (1–8) | How far across the stuck-recovery teleport may move an NPC to a safe spot closer to its goal. |
| `unstuckVertical` | 2 (1–4) | How far up or down it may move it. |

Not configurable (`NpcNavigator`, `DigOut`, `Job`):
* A trip fails after repeated trouble: no path, no progress for 300 ticks (getting no closer), or 600 ticks of
  travelling without leaving a 3-block radius (flipping between destinations). Switching destinations while stuck
  in the same spot keeps the count.
* After two failed trips an NPC digs. Shut in (under cover, up a tree on 3+ blocks of wood or leaves, on top of a bare
  pillar (no side to step off within 3 down and a longer drop on two sides or more, as on a woodcutter's scaffold its
  job no longer looks after), or more than 1 block below its destination: a pit, a ravine floor, the foot of a cliff) it keeps digging (or building) its way,
  one step per 20 ticks and at most 64 steps per round: up if the destination is above, down if below, otherwise
  level. Only a walking route ends the digging (looked for after every step in the open, every 4th under cover,
  never before a round's first step): being out in the open is not enough, a pit a few blocks below the
  destination is still a dead end. A round that
  ends without a route (64 steps spent, or no step possible) makes the next one head 16 blocks off to one side,
  then the other side, then straight away, then toward the destination again (PROPOSED), always to the
  destination's height; arriving anywhere resets this. Under a settlement's edge it first heads out from under the
  walls. Never dug: faction structures, a settlement's walls and floor band, any mine's spiral stairs, containers,
  unbreakable blocks and anything touching a fluid. Up a tree or a bare pillar it breaks the leaves, log or block
  underfoot (it goes into its backpack), a block every 20 ticks, until a drop of 3 or less is left; on a pillar it is
  building itself up toward a destination above, it goes on building.
* Recovery teleports never land on leaves, on top of a tall trunk or on a bare pillar.
* Bridging: where the step toward the destination has no floor, an NPC places a block of stone, cobblestone,
  deepslate, dirt, andesite, diorite, granite or tuff from its backpack (else any full solid block it carries:
  logs, planks...) and steps onto it (rising one block per step when the destination is above); never inside
  protected ground.
* Climbing, in order: a dug step up toward the destination, a level step, a bridge step in any other direction, a
  pillar (a block placed underfoot, the cell two above must be clear), and last a step back down. Out in the open
  (not under cover) it first tries only ways up: a rising bridge step toward the destination, a step dug up in any
  direction, then a pillar; level steps come after (beside a settlement's floor, which may not be dug, a level step
  led into a hole under it and back). Stepping away
  from the destination or back down marks the spot left as a dead end it will not return to; it also never steps
  back onto one of the last 6 spots it left. Both are forgotten on arrival or 12000 ticks after the last step.
* In a mine stairwell (the 2x2 spiral column below a mine's mouth, or an old mine's hut floor) it climbs the
  spiral one step at a time and puts back a missing stair floor with a block from its backpack. Miners do not
  follow ore veins into the stairs or the rock ring around them.
* Leaving a settlement, NPCs head for the gate with the shortest walk to the destination; long trips past their own
  base put their waypoints around the walls. Under a roof at home (a gate's arch, a house) counts as above ground
  for this.
* Pits (PROPOSED, `NpcNavigator.PIT_DEPTH` = 8): a long-trip waypoint whose ground lies more than 8 blocks below
  both the NPC and its destination (the floor of a ravine) is not used while another turn (up to ±85 degrees) is
  not one. A path that only gets as far as such a pit floor is not followed either: the NPC first walks to a point
  24 blocks off to one side (left first) whose path does not lead down into it, at most once per 100 ticks; never
  a point back inside its own walls when the trip leaves or passes them. With no such point the path is followed.
* A path search that finds nothing but the spot the NPC stands on is repeated after 20 ticks, not every tick.
* Underground (a mine, a cave), cells beside water cost no more than others in path searches (vanilla adds 8, as
  for a river bank, which made a mine's tunnels sealed against an aquifer cost more than a way round over the
  surface); on the surface the vanilla cost stays.
* Miners walk along a mine level in stretches (PROPOSED, `MinerJob.TUNNEL_LEG` = 24): to a destination more than
  24 blocks away (a tunnel face far from the shaft, or back), they walk to the dug tunnel cell within 24 blocks that
  lies nearest it, at least 4 blocks closer, then on from there (vanilla path searches reach about 48 blocks). A
  miner well away from its mine (14+ blocks from the shaft and outside its tunnels) heads for the mouth first,
  whatever is overhead.
* Base terrain: the 5-block slope round the levelled pads (one block per block) is also made where a column has no
  ground within its reach (19 blocks below the pads' surface, a ravine beside the walls): it is filled with dirt.

## Campaign (config `campaign`)
| Value | Default | Effect |
|---|---|---|
| `mapRadius` | 320 | Half-width of the campaign map around world spawn. The start-up search may enlarge it ×1.5 if a faction's sector has no dry land (logged). |
| `humanFactions` / `monsterLairs` | 4 / 2 | Ember Legion, Grove Covenant, Tide Alliance, Stoneguard; two Hollow lairs. |
| `starterArrows` | 512 (0-4096) | Arrows put in each starting settlement's storehouse; an older save's standing settlements get them once, what does not fit owed until there is room (section Arrows). |
| `keepFactionAreasLoaded` | true | Bases, workplaces and travelling NPCs keep ticking without players (bounded chunk tickets). |

## Player-like work (`BlockWork`)
* Break time per tick = tool speed (+ Efficiency, Haste/Mining Fatigue, ×0.2 underwater without Aqua Affinity,
  ×0.2 when not on the ground, × (1 + Diligence)) ÷ hardness ÷ 30 with a tool that can harvest the block (÷ 100
  without). This is the vanilla player formula: stone with a stone pickaxe 12 ticks, with an iron pickaxe 8.
* Drops come from the block's own loot table, only with a tool that can harvest it, and go straight into the
  breaking worker's backpack (overflow drops at its feet). Item pickup box for things lying around: the NPC's
  box grown by 1 x 0.5 x 1 blocks, like a player's.
* Reach: 4.5 blocks for mining, 7.5 for a tree trunk from the ground (tall trunks), 5.5 for leaves.

## Workplaces (config `workplaces`)
| Value | Default | Effect |
|---|---|---|
| `mineSiteRadius` | 64 (40–128) | Farthest distance (Chebyshev) from the base centre at which a miner opens a mine. The search starts at the walls' half-size + 8 (32), which a mouth must lie beyond, so the nearest mouth is 36 out. |
| `maxOpenMines` | 3 (1–8) | Mines a base works at once (unfinished and not resting); each has a miner of its own, and while every site is taken a spare miner helps in one (see "Sharing a mine"). |
| `forestRadius` | 64 (41–128) | Woodcutters fell natural trees within this many blocks of the base centre. At least 41 so the starter saplings (40.3 out) are inside it. |
| `groveSize` | 16 (0–32) | Saplings kept growing in the base's always-ticking belt, twice as many (up to 32) while the base is short of wood. 0 = only replant felled trees. A config file written by an earlier build keeps its old default of 8: set 16 by hand. |
| `fishingRadius` | 64 (32–128) | Fishing water is searched for within this many blocks of the base centre; water found while foraging may lie 40 further. |
| `fishingTreasure` | true | In open water (vanilla's 5x5, 2-deep, open-sky test) the vanilla treasure catches can be fished, as by a player. |
| `remoteWorkInDaylightOnly` | true | Between dusk and dawn (day time 13000–23000) woodcutters and fishermen do no work more than 16 blocks (Chebyshev) beyond the walls, where the guards cannot protect them. Turning it off gives them back about two fifths of their day (10000 of 24000 ticks) for more deaths at remote spots. |

## Mines (`MinePlanner`, `MineSiteRules`, `MineSites`, `MinerJob`, `SpiralMine`, `MineLayout`)
Each miner chooses its own mine site and digs its own shaft; there is no hut, no tier and no pickaxe payment (old hut
mines are migrated, see [Historical values](#historical-values-before-the-worker-redesign)).

Layers (PROPOSED, `MinePlanner`): a layer is put where vanilla 1.21.1 ore is richest for it.

| Layer | Height | Pickaxe needed | Wanted while the storehouse holds |
|---|---|---|---|
| Coal | 6 below the mine's surface | any (wood or gold) | fewer than 32 fuel (coal + charcoal, 9 per coal block), or the base is short of fuel or wood |
| Iron | y = 16 (vanilla) | stone or better | fewer than 8 iron (ingots + raw; most urgent of all), else fewer than 32 |
| Lapis | y = 0 (vanilla) | stone or better | fewer than 32 lapis, once there is an enchanting table |
| Gold | y = −16 (vanilla) | iron or better | fewer than 16 gold (raw + ingots) |
| Diamonds and redstone | 8 above the world's bottom (y = −56) | iron or better | fewer than 8 diamonds |

* Order: iron under 8, diamonds, iron under 32, coal, gold, lapis; then, with nothing short, iron, diamonds, gold,
  lapis, coal. The miner takes the first one its pickaxe can harvest.
* Depth (counted in spiral steps below the mine's surface): a mine needs its surface at least 6 steps above the
  floor (MIN_DEPTH; the floor is 8 above the world's bottom). A layer's step is clamped between 6 and the floor and
  put on the nearest landing (a step whose cell faces the tunnels). A level within 5 steps of the wanted height is
  used for it (REUSE_WITHIN); a new level lies at least 6 steps from every other (MIN_SPACING), and the shaft is dug
  down to it first.
* The level being worked is finished before the miner switches (a cut level counts as finished), so a changing
  stock never makes it go back and forth.
* Lengthening: a finished level is lengthened by a round (its main tunnel 40 blocks further, with its branches)
  while its rounds are below the mine's `maxRounds`, at most 4 (MAX_REACH; main tunnels then reach 200 blocks).
  `maxRounds` is what the mine's corridor has room for; when a new stretch does not fit, `maxRounds` drops to the
  rounds the level has.
* More layers (BAND_SPREAD = 12, PROPOSED): when a band's layer is done or cut and the corridor is short
  (`maxRounds` below 4), or the band's height lies below the shaft's limit, the miner works further layers of the
  same ore within 12 blocks of its height (nearer to it than to any other band's), at least 6 steps from every
  level, nearest and shallower first. A band's layers together hold no more tunnel than one layer lengthened 4 times
  (the sum of rounds + 1 at most 5). Vanilla iron, lapis, gold and diamonds are still plentiful 12 blocks out.
* Rest: when only a better pickaxe (stone, then iron) would give work, the mine is released and rests until a
  miner with that pickaxe takes it up; resting mines do not count toward `maxOpenMines`. A miner without a mine
  fetches such a pickaxe when the storehouse has one it would equip (a Silk Touch one scores lower and does not
  count; tried again at most every 1200 ticks), else it looks for another site. Worked out: every layer it can
  reach is dug; the miner moves on to a cave or a new site.
* Order of work for a miner: a held cave, else an open mine of its base, else a surveyed cave with marked ores, else
  a new site, else (every site taken, or none found for now) helping in an open mine of its base.
* Sharing a mine (`MinePlanner.forHelper`, `MinerJob.joinAsHelper`): a mine has at most one helper besides its
  holder. A miner helps only in an open mine of its base with a living holder that has a level planned (one
  between levels, or waiting for its helper, chooses first), no helper yet and its stairs dug (`bottom` 1 or more),
  and never in a mine it gave up. Its level follows the holder's rules (the wanted order
  above, then the default one; its pickaxe must harvest the ore): the level near the band's height (worked, or
  lengthened while `maxRounds` allows and the corridor is clear), a new branch mine there at least 6 steps
  (MIN_SPACING) from every level, or further layers within BAND_SPREAD where the corridor is short; failing that, any
  unfinished level it may work, the shallowest first. Only levels the stairs already pass (step at most `bottom`),
  never the holder's current level (also while the holder digs down to it) and never one within 3 steps of it
  (HELPER_CLEARANCE, PROPOSED: 2-high tunnels 3 apart share no cell, floor or roof). Of several mines, the most
  wanted ore first, then the nearest mouth. The holder's planner skips the helper's level (and those within 3 of
  it); when only that level (or a lengthening of it) is left, the holder waits at the storehouse (`WAIT`, looked at
  again every 600 ticks, idle meanwhile) instead of resting or retiring the mine. Neither follows an ore vein into
  the other's level layer (its two rows, the floor and the roof). The helper never digs or repairs the shaft except
  stairs in its way, and its integrity check covers only its own level.
* A help ends (the helper climbs out first) when its level is done or cut, the mine is set aside or rests (both
  release the helper's record), the holder works that level or one within 3 of it, its pickaxe is too weak for the
  level, it has a mine or cave of its own, or the stairs stay blocked (then no help anywhere for 6000 ticks,
  SITE_RETRY_TICKS). When the holder dies or is retrained (its record released), the helper takes the mine over at
  once and its level becomes the mine's current one (unless a descent was under way). The relation is saved in the
  mine's record (`helper`, `helperStep`; an older save has none) and handed back on death or retraining like a
  workplace.
* Branch mine per level: main tunnel 40 blocks long and 2 high from the landing, side branches of 10 blocks every
  4 blocks on both sides, torches every 8 blocks.
* Shaft: 2x2 spiral staircase, one block down per step, wall torch every 8 steps. Before the first step of a new
  mine the miner sets a standing torch beside the mouth and plugs the ground ring around the open mouth (one below
  the surface) where it is air, fluid or a falling block; nothing at or above the surface is touched. It first goes
  to the storehouse when it carries fewer than 8 torches or 16 plugging blocks.
* Fluids: before a shaft or tunnel cell is opened, water, lava and loose sand beside it are plugged (shaft cells the
  descent has not dug yet are plugged as well; dug cells of the current level are emptied instead, so the miner's
  own way out is never walled shut); a cell that is pure fluid (water, lava, kelp, seagrass, a bubble column) is
  set to air and its floor bridged. This digs shafts on through aquifers. A lava aquifer can still be met near
  y = −54; raising the deep layer is a one-constant change (FLOOR_ABOVE_BOTTOM).
* Stairs: a spiral step whose floor is gone is repaired with a stone block from the miner's backpack.
* A plan cell not done after 1200 ticks near it (2400 while still more than 10 blocks away; vein mining excluded)
  is given up: a cut main tunnel ends the level (marked cut, never lengthened), a cut branch moves on to the next.
* Junk: once storage holds 512 cobblestone, cobbled deepslate, dirt, gravel or similar, the miner keeps at most 64
  of that item in its backpack and tosses the rest it digs (the miner keeps 64 sealing blocks and 32 torches).
* Ore XP: coal/copper 2, redstone 3, iron/lapis 4, gold 6, diamond 10, emerald 12; ordinary stone 0. Plus 20
  (LEVEL_XP) per layer reached or opened and per lengthening round.
* Amethyst (task R12, `docs/design/recon.md` 5.9; `MinerJob.takes`): a branch miner takes a grown amethyst cluster its
  tunnel uncovers by the vein rule that takes the ore it opened up, broken at player speed with its pickaxe: vanilla's
  loot table gives 4 shards, straight into its backpack. Growing buds (nothing without Silk Touch) and budding
  amethyst are left, as a player leaves them; a cluster gives no ore XP. The cave miner takes none yet.

Digging safety (`WorkSafety.mayDig`; miners and cave miners): never unbreakable blocks, block entities (chests,
spawners, vaults, beds, shriekers), built blocks (every brick family, polished and tiled deepslate and tuff, quartz,
purpur, sculk, copper grates and bulbs: dungeons, strongholds, trial chambers, ancient cities), any base's plan
blocks, the ground under a base (2 beyond its walls, from 48 below a settlement's floor or 16 below a lair's up),
other bases' land + 8 (lairs + 16), another mine's stairs, or the deep dark. A refused tunnel cell cuts the level or
branch; a refused shaft cell stops the descent above it.

Mine sites (PROPOSED, `MineSites`, `MineSiteRules`, `MinerJob`):
* Search: points every 4 blocks (GRID) on square rings from the walls + 8 (Chebyshev 32 for a settlement) out to
  `mineSiteRadius`, inner rings first, 64 points a tick (PER_TICK), loaded chunks only, 16 inside the map edge. A
  ring at 32 itself is still within walls + 8, so mouths lie 36–64 out.
* A point is fit when: its surface (heightmap without leaves) is deep enough (MIN_DEPTH); it is 8 beyond every
  base's walls, 16 out of other bases' land, 48 from villages the faction knows and 48 (`BaseZones.DANGER_RADIUS`)
  from known pillager outposts and woodland mansions; 24 from every other mine's mouth (worked-out ones too; 8 from
  a mine given up before anything was dug); 8 from the miner's own bad sites; 12 from a fishing spot with water
  (bobber or stand) and 6 from the woodland's planted saplings and waiting stumps; and a miner can stand there.
* Facings: the one pointing most directly away from the base first, then the two at right angles (the more outward
  first); never one pointing back at the base. Per facing: the corridor must fit with at least 0 rounds; the collar
  (forward 0..3, side −1..2) within ±1 block of the mouth's height, on solid ground (no leaves, logs, saplings,
  farmland, path, ice, mushroom blocks, barriers, block entities or plan blocks) with the shaft cells clear; no
  surface water or lava (every second column) and no built block or block entity (every column) in forward −3..6,
  side −4..5; a corridor penalty below 30 (MAX_PENALTY): sampled every 6 blocks over forward 3..42, side −10..11,
  +6 where water lies over the tunnels and +3 where the ground dips more than 3 below the mouth.
* Score, lower is better (`MineSiteRules.score`): the walk from the nearer gate, + 2 × the penalty, + 4 × collar
  unevenness, + 10 for sand or gravel at the mouth, + 15 (ROUND_COST) for each lengthening round of the 4 that the
  corridor has no room for. A layer with no room to lengthen gives 463 cells and is worked out quickly, so a site with room is
  worth a walk up to 15 blocks longer per round. The best facing by full score wins, ties to more rounds. The site
  is evaluated again (and the open-mine cap checked again) in the tick the mine is opened, so two miners searching
  at once never open the same mouth.
* Corridor: a mine reserves the rectangle its tunnels can take: forward −2 .. 2 + 40 × (rounds + 1) (202 at 4
  rounds), sideways −11 .. 12. It keeps 2 from other mines' corridors, 4 from any settlement's walls (its own
  included), 8 from other bases' land, 16 from lairs' walls, and 8 inside the map edge. An open or resting mine
  keeps its whole corridor; a mine set aside for good keeps only what it dug: nothing when its shaft was never begun,
  the ground around its stairs (forward −2..5, side −3..4) when no tunnel was started, else its tunnels as far as
  they were lengthened.
* No fit point near: 4 survey walks (SURVEY_POINTS) to the base centre ± 44 blocks on the diagonals (16 inside the
  map), 2400 ticks each, searching from there; then the miner is idle ("no place to dig a mine", or "no ground deep
  enough for a mine" when 8 or more points all failed only for depth) and looks again every 6000 ticks
  (SITE_RETRY_TICKS), waiting within the walls + 16. At the cap: idle ("no free mine site").
* Bad sites: a mine given up as unreachable, unsafe or with blocked stairs puts its mouth on the miner's list of
  32 (oldest forgotten first); points within 8 of one are skipped.

Shaft and mine watchdogs (PROPOSED, `MinerJob`):

| Value | Default | Effect |
|---|---|---|
| `STUCK_STEP_TICKS` | 2400 | Ticks at one shaft cell, within reach of it (plugging around it and breaking it), before the descent stops there. |
| `DESCENT_WALK_TICKS` | 1200 | Ticks walking toward the shaft cell without getting 0.5 closer before the descent stops ("the bottom of the shaft could not be reached"); a trip away (an errand, a fight) starts it afresh. |
| `SEAL_FAILURES` | 3 | Failed plugs in a row, with nothing to plug with at home either, before the descent stops. |
| `TIER_CHECK_TICKS` | 2400 | How often the miner checks that its pickaxe still harvests its level's ore (else a storehouse trip). |
| `STAIRS_BLOCKED_TICKS` | 600 | Ticks the stairs may stay blocked by a block nobody may dig before the holder gives the mine up. |
| `LEAVE_BUDGET_TICKS` | 1200 | Ticks climbing out of a mine without getting closer to the way out (distance to the mouth + 2 × depth) before plain walking and digging out take over. |
| `UNREACHABLE_SITE_TICKS` | 2400 | Walking ticks toward a new mine's mouth, before its first step is dug, before the site is given up. |
| `FACE_GIVE_UP_TICKS` | 1200 | Ticks at one plan cell before it is given up (see above). |

* A stopped descent (also: a shaft cell nobody may dig) sets the shaft's limit one step above that cell, drops the
  level it was heading for and plans again. A mine whose shaft stops within 6 steps of the surface is given up ("the
  ground below is unsafe"); so is one whose mouth cannot be reached or whose stairs stay blocked. A given-up mine is
  announced as given up, not worked out.
* A miner leaving a mine for an errand (food, a tool) climbs out by its own stairs first.

## Woodland (config `workplaces`; `TreeShape`, `ForestRules`, `ForestScan`, `WoodcutterJob`)
There is no tree plot, fence or upgrade (see [Historical values](#historical-values-before-the-worker-redesign)):
woodcutters fell the natural trees around the base, replant them, and keep a grove.
* What is felled (PROPOSED, `TreeShape`): from the stump, logs of the same block are followed up and sideways (at
  most ±7 sideways, +32 up and 192 logs: a giant jungle tree is up to 31 tall with about 150 logs, a mega spruce up to
  29 with about 115; wood running past those bounds is TOO_BIG and left whole, never cut in part). A tree is felled
  only with 3 or more logs (MIN_LOGS), natural (not persistent) leaves within 2 of its top, the stump on dirt, and no
  built block (planks, cobblestone, fences, glass, wool, torches, signs, rails, any structural block), block entity
  (a bee nest) or log of another species touching it, and none of its own wood in protected wood (below), not even
  diagonally (a giant jungle tree's branch end by the walls: the rest would be felled and that log left hanging). Its top log may be at most 8 above the stump (MAX_FELL_DY;
  with the 7.5 reach, every log can then be cut from the ground), or up to 32 (MAX_TALL_DY) when the woodcutter has
  the dirt for a scaffold (below). Species: oak, birch, spruce, jungle, acacia, dark oak and cherry; not mangrove,
  nether stems, stripped logs or other mods' logs.
* Scaffold (PROPOSED, `TreeShape.pillarSpot`, `Scaffold`, `PillarClimb`, `WoodcutterJob`): a tree with a log the ground does not
  reach (higher than 8, or a branch end neither the stump's column nor the ground under it reaches) is felled from a
  pillar of dirt or coarse dirt (only earth: stone, cobblestone and netherrack drop nothing without a pickaxe, and the
  builders' tool-stone reserve is never touched). The pillar stands in one of the columns beside the trunk (8
  around a 1x1 trunk, 12 around a 2x2) on firm ground at the stump's level, with every cell above it clear (air,
  plants, natural leaves or the tree's own logs) for its height + 2, no part of a plan and not protected wood; from
  it every such log must be within 7.25 (PILLAR_REACH, the 7.5 reach less a quarter block) of the eyes at some
  height on the way down; the lowest such pillar wins, then the one reaching most logs, then one straight beside the
  trunk. No column reaching them all: the tree is left whole (a giant jungle tree's branch ends, from -2 to +5 of its
  north-west corner, are all reached from the south-east corner column). Height at most 28 (MAX_PILLAR); blocks
  needed: height + 2 (PILLAR_SPARE). Before walking to a tall tree the woodcutter carries at least
  `scaffoldNeed(top)` blocks (the worst column's height + 2), else fetches up to 32 (Scaffold.CARRY, dirt and coarse
  dirt together, kept in the backpack when unloading) at most every 2400 ticks; with too few in store it digs its own
  (below). With no trip allowed yet, or no ground to dig, the tree is skipped for 12000 ticks. Without at least 4
  blocks carried or stored, and with digging on hold (DIG_RETRY_TICKS), no tree taller than 8 is even looked for; a
  tree found while foraging (beyond the forest radius) needs dirt carried or stored. Building: it stands over
  the column's middle, cuts a vine out of the cell its feet are in (standing in vines a jump lifts it only half a
  block; giant jungle trunks are hung with them on every side) and natural leaves or the tree's logs in the cell
  above its head, jumps, and places a block in the cell its feet left once they are above it (vanilla jump: about 9
  ticks a block); 6 jumps without a block (PillarClimb.MAX_MISSES) end the climb. On the pillar: the highest log within 7.5 first, strictly top down (while a log above 8
  stands out of reach at that log's height or higher, nothing below it is cut, so a climb cut short leaves nothing
  hanging), then natural leaves of the crown
  (within 5/6 of the stump) within 5.5; nothing left in reach, it breaks the block underfoot at player speed (dirt by
  hand: 15 ticks) and drops one block. A block missing below is put back first. On the ground the rest is felled as
  for any tree. It comes down early (without cutting) when hurt, at 1 free backpack slot (then unloads), at nightfall
  far out, when the tree is claimed by another, for a meal errand, or when its base or woodland is gone; the tree is
  resumed later with a new pillar (3 cut-short climbs per tree at most, MAX_PILLARS_PER_TREE). A started tree that no
  pillar can finish (no column, no dirt, or 3 climbs cut short) is left standing as it is, its top already felled;
  it is never cut from its foot. Up there it ignores
  fights and does not flee or dodge creepers; a hit's knock-back throws it as it would a player (the owner's answer of
  2026-11-26 removed the old guard: it falls with vanilla fall damage, then takes the blocks left standing down and
  finishes the tree). Scaffold blocks left standing (it was moved or knocked off its pillar) are taken down from beside,
  from a pillar of its own when out of reach (3 tries, MAX_STRAY_TRIES, counted only once it stands again); short of
  blocks it first breaks those it reaches from the ground, then fetches dirt from the storehouse or digs; a block
  someone stands on is not broken. The woodland remembers every column where scaffold may stand
  (WorkplaceState.scaffolds, at most 16, PROPOSED): a woodcutter taking the woodland over (the last one died or was
  retrained up there) takes what is left down, looking every 200 ticks. The pillar (column, height, phase) and the
  climbs per tree are saved with the job.
* Dirt dug for a scaffold (PROPOSED, `DirtPatch`, `DirtDig`, `WoodcutterJob`): only when a tall tree within the
  forest radius waits for its scaffold and carried + stored dirt is short of its need; the storehouse's dirt is then
  left to the builders and the woodcutter digs the whole shortfall, up to the need (`scaffoldNeed(top)`, its spare
  included; at most 32). It digs the top block of grass, dirt, coarse dirt or podzol (they drop dirt; a shovel with
  Silk Touch is never used, and a Silk Touch axe goes into the backpack) by hand or with the best shovel it carries
  (switched into its hand for the digging, the axe back afterwards; 4 ticks a grass block with stone, 17 by hand),
  reach 4.5 (DIG_REACH), into its backpack. Where (all PROPOSED):
  * Seeds on a lattice 5 apart (SEED_SPACING) within 24 (SEARCH_RADIUS) of the tree, nearest first, 4 a tick
    (SEEDS_PER_TICK); each lays a patch over the 7x7 window around it (WINDOW 3) in rows along x or z (the way that
    gives more), two rows dug and the third left standing (ROW_PERIOD 3), so every dug cell has a side neighbour never
    dug, one block up: its step out. Cells nearest the seed first, at most the shortfall. The first seed giving all of
    it wins; else the largest patch of at least 4 cells (MIN_CELLS) or of all that is still needed; another patch is
    looked for when one is used up (3 per tree, MAX_DIG_SEARCHES).
  * A cell is dug only when its top is earth with a firm floor under it (no fluid, sand or gravel, leaves), only a
    plant that gives way on it (no flower, sapling or crop), open sky over it, and all eight neighbours ground one
    stands on (a full solid top, two free cells, no fluid) at its own height: so never beside water, a drop, a step
    up, a path or farmland, and never on or beside an earlier patch (its cells lie a block below their rims), so
    nothing is ever dug two deep. Every cell is checked again just before it is dug.
  * Never within 2 (TREE_CLEARANCE) of a log, leaves or a sapling (from a block below to 4 above); never within 4 of
    any base's walls (WALLS_MARGIN), in any plan, in protected wood (above), where a miner may not dig
    (`WorkSafety.mayDig`), within 6 of a fishing spot with water, 8 of a mine origin, 3 of a planted sapling or a stump
    waiting for one (`WorkSafety.reserved`, DIRT_PIT), on the road strip, within 1 of a grove lattice point of the work
    belt or of a scaffold column the woodland remembers, outside the forest radius or the map, or in unloaded chunks.
    At night (`remoteWorkInDaylightOnly`) nothing beyond the walls + 16 is dug, as for trees: a patch can lie 27 blocks
    from a tree by the walls, so the search and every cell keep to that, and a cell left beyond it at nightfall is
    dropped.
  * A patch it cannot get to (its walk runs out: 600 ticks + 8 a block, or 3 failed routes) is left, and so is the
    ground within 6 (DIG_AVOID_RADIUS, Chebyshev) of the patch's middle for 12000 ticks (DIG_AVOID_TICKS, at most 16
    such places, not saved), so the next search looks elsewhere instead of walking at the same cliff top again.
  * No patch: no digging for 2400 ticks (DIG_RETRY_TICKS) and the tree is skipped for 12000. Digging for one tree
    stops after 3600 ticks (DIG_GIVE_UP_TICKS); it stops at once (keeping its dirt) when the tree is gone or taken, at
    nightfall when the tree is far out, or with a full backpack (it unloads first). Not saved: after a reload it looks
    for the tree again.
* Protected wood (`WorkSafety.protectedWood`): any base's plan, 2 around a settlement's walls (its own included),
  other bases' land + 8 (lairs + 16), outside the map, within 32 of a village or 48 of a pillager outpost or
  woodland mansion the faction knows.
* Search (`ForestScan`): every second column (one of 4 rotating patterns per scan) in a circle of `forestRadius`
  around the base centre, loaded chunks only; a column counts when its top block (leaves aside) is a known log whose
  trunk of 3–9 logs of the same block (up to 33 with dirt for a scaffold) stands on dirt, with natural leaves near the
  top; a 2x2 trunk is found at its north-west corner. Best: distance from the centre + 0.5 × distance from the woodcutter. Scans run at most
  every 600 ticks (RESCAN_TICKS); after an empty one the next pattern follows 20 ticks later, and only a whole empty
  round of 4 sends the woodcutter foraging. A tree another woodcutter claimed is skipped (claims last 1200 ticks).
* Felling from the ground (PROPOSED): the walk ends within 4.0 of the stump (2.5 approach); logs are cut top-down from where it
  stands within 7.5 (TRUNK_REACH); at the first log out of reach it steps within 1.5 of the stump (200 ticks at
  most); logs still out of reach are cut at the end standing in the stump's column (0.3, 200 ticks per log) or, a
  branch end, standing within 1.0 of the ground under it (UNDER_BRANCH). Leaves: natural ones within ±3 (±5 for a
  2x2) up to +12, at 5.5 reach. Drops are collected 6 (7 for a 2x2) around the stump, 2 down and 10 up. +1 XP per
  log. 48 logs, sticks and apples carried (CARGO_LIMIT) send it to the storehouse.
* Walk budgets (`ForestRules.walkBudget`): a tree 400 ticks + 8 per block of the way, a planting or bone-meal spot
  600 + 8 per block, or 3 new route failures; a tree not reached is skipped for 12000 ticks (TREE_RETRY_TICKS), a
  spot for 2400 (SPOT_RETRY_TICKS). Only what a tree is (its survey) leaves it standing for good: 128 such trees are
  remembered (oldest first out), and one of them is surveyed again every 200 ticks (RECHECK_TICKS) in case it
  changed.
* Replanting (`ForestRules.replant`): the same species at the stump, 1 sapling; a dark oak gets 4 as a 2x2, only
  when 4 are carried; a 2x2 spruce or jungle tree gets 4 as a 2x2 when 4 are carried (so a mega spruce or giant
  jungle tree grows back), else, after 2400 ticks (HUGE_PATIENCE) of waiting for them, 1 at its north-west corner. A stump waiting 12000 ticks (REPLANT_PATIENCE) for its own
  sapling gets a substitute when one is spare (birch, spruce, oak, cherry, acacia, then jungle; never dark oak);
  after 48000 (REPLANT_GIVE_UP) it is forgotten. At most one storehouse trip for a stump's sapling every 2400 ticks;
  the storehouse is looked into for it at most every 200.
* Grove (PROPOSED): spots on a 5-block lattice around the centre (GROVE_SPACING, so grown trees do not touch), at
  least 4 beyond the walls, off the road strip (|dz| at most 3 for |dx| up to the walls + 30), inside the base's
  always-ticking belt (x from 58 west to 78 east of the centre, z within the walls + 1) and within `forestRadius`;
  grass or dirt (not farmland or path) under open sky, no log, leaves or sapling within 2 sideways and 4 up, not in
  a plan, and 6 from a mine mouth or a fishing spot with water. Target `groveSize` (16), twice that up to 32 while
  the base is short of wood. Species, best first: birch (5–7 logs), spruce, oak, cherry, acacia; never jungle or dark
  oak. Up to 8 grove saplings are taken from the storehouse at once (GROVE_TAKE), on a trip of its own when the
  grove is short. 200 lattice points are looked at per call; a fruitless round rests 600 ticks. Why 16: in the
  ticking belt a sapling gets 3 random ticks per 4096 blocks per tick and grows a stage on 1 in 7 of them while lit
  (about half the day), so two stages take about 36,000 ticks; 16 saplings give about 10 trees (about 50 logs) a day,
  what a base's builder, smiths and furnaces use; 8 gave half that.
* Bees: before an oak, birch or cherry sapling is planted, every `#flowers` block in the 5x3x5 box vanilla's tree
  grower checks (plan blocks and persistent leaves aside) is picked, so no tree grows with a bee nest.
* Growing room (PROPOSED): vanilla grows a tree whatever stands in its trunk, so a woodcutter standing half in a
  sapling's column (ground to 3 up; the whole square for saplings side by side) steps straight out of it before its
  bone meal, and an instant Regrowth earned there waits until it has stepped clear (REGROW_WAIT_TICKS 200, then the
  bonus is lost); hemmed in for 40 ticks (STEP_CLEAR_TICKS) it leaves that sapling for a while.
* Bone meal: used round-robin on planted saplings, those outside the belt first. Unloading keeps 8 saplings of each
  species and 16 bone meal (topped up to 16 below 8). The blacksmith turns bones into bone meal (1 → 3) while fewer
  than 16 are stored. Records: 64 planted saplings and 32 waiting stumps (oldest dropped).
* Forage: 72 blocks out from the centre in one of 8 directions (16 inside the map; a direction near a known outpost
  or mansion is skipped), at most 2400 ticks a leg, then a look 40 around; the direction moves on only after a miss;
  after 8 misses it rests 6000 ticks. Never at night or from a GameTest base.
* Night: a woodcutter does no work beyond the walls + 16 between day time 13000 and 23000 (config
  `remoteWorkInDaylightOnly`); a tree started there waits for daylight. With nothing else to do it goes home for the
  night only once its tree search has read every column (4 patterns, 20 ticks apart), so a tree near the walls is
  still felled at night. Forage legs, and night waits with no tree started, do not reset its idle time (waiting to
  finish a started tree counts as busy).
* Idle and retraining: "no trees or saplings" when foraging rests (or is not allowed), nothing is planted or waiting
  to be replanted and no sapling is carried or stored; a second woodcutter of a base whose woodland is held: "no
  woodland of its own".
* Old fences: the tier 1–3 rings of an old plot that still hold oak fence (not in a plan) are broken into the
  backpack, nearest post first; a post not reached in 300 walking ticks or 3 route failures is left.
* Starter saplings: four oaks at (−35, ±5) and (−40, ±5) from the centre, on the grove lattice of the west pad; two
  are grown at once.
* Leaves drop by their own loot table (vanilla oak: sapling 1/20, apple 1/200, sticks).

## Caves (`CaveSurvey`, `CaveExplorerJob`, `CaveMinerJob`, `CaveWork`)
* Scouts report a cave only where they can see a way in (a mouth, pit or ravine opening); caves within 128 blocks
  of a base are surveyed, except in the base itself (its belt + 16) and in its own mines' workings (each mine's
  corridor + 4, from 2 above the mouth to 6 below the shaft): those are its cellars and tunnels.
* Explorer: sees ore up to 10 blocks from its eyes with a clear line of sight to an exposed face; survey spots at
  least 7 blocks apart, each 6–24 walking steps from the last; at most 48 spots, 64 blocks from the entrance,
  half a day (12000 ticks) and 32 placed step blocks per trip; turns back when out of torches, wounded (below 60%
  health) or with 2+ monsters close. It takes 32 torches (crafted in hand from coal and sticks if needed) and 32
  cobblestone/dirt for steps. A worked-out cave is surveyed again after two days.
* Cave mining: at most 2 cave miners per base; a marked ore is reached from a standing spot within 4.5 blocks
  or by tunnelling at most 12 blocks toward it; then 4 prospecting tunnels, 16 blocks long and 2 high, from the
  cave wall nearest the deepest explored spot, torches every 8 blocks.

## Experience and enchanting (`EnchanterJob`, `XpLevels`)
* Experience is real orbs, picked up by any faction NPC within 4 blocks into the faction's experience: ores mined
  with a tool that harvests them (vanilla amounts, e.g. diamond 3–7, coal 0–2), furnace and smoker output taken
  (vanilla recipe experience), animals bred (1–7). Picked up away from home it is carried and banked when the NPC is
  back in a home area; an NPC that dies drops what it carried as orbs (knowledge review of 2026-11-19).
* Hiring (PROPOSED): when the enchanting table stands, the faction has at least level 10 worth of experience
  (160 points), 6+ lapis and at least one unenchanted good item in storage.
* The enchanter takes all of the faction's experience as its own points (vanilla level curve) and works only from
  level 5 (PROPOSED), spending 60 ticks at the table per item. Each enchantment is the vanilla table's: power from
  the bookshelves (10 in the starting workshop), three random offers, the best affordable one taken, paid with
  1–3 levels and 1–3 lapis.
* Gear worth enchanting: iron, diamond and netherite weapons, tools and armour, chainmail, bows and crossbows
  (soldiers' gear first, then pickaxes).
* Gear choice everywhere: material first, then the total enchantment level; a Silk Touch tool scores below a plain
  one of its material.

## Hunger (config `survival`, `NpcHunger`)
* The vanilla food bar: 20 food, saturation up to the food level, 4 exhaustion = 1 saturation (or food) point.
  Regeneration: every 10 ticks while saturated at 20 food (heals saturation/6, costs as much exhaustion), else
  every 80 ticks at 18+ (1 health, 6 exhaustion). At 0 food: 1 damage every 80 ticks while health > 10 (Easy),
  > 1 (Normal), always (Hard). Peaceful refills food and health. Natural regeneration gamerule respected.
* Exhaustion: vanilla action costs (block broken 0.005, attack 0.1, damage taken by source, jump 0.05, swimming
  0.01/m) plus `workExhaustionPerDay` (default 30, spread over the day).
* Meals (PROPOSED): 2 carried (3 for soldiers, scouts, explorers), the most filling ones kept when unloading; raw
  meat, fish and potatoes stay for the chef; golden apples are for fights. Eating below 18 food when the meal fits
  (or below 13 anyway), harmful food only at 6 or less. At 6 with no meal: a trip home, retried every 30 s; with
  nothing at home, work goes on (checked again after 2 minutes).
* Hurt (PROPOSED): at 75% health or less below 18 food a meal is eaten even if part of it is wasted; at 50% or less
  two extra meals are packed; at 30% or less below 18 food with no meal, a trip home for food.

## Tool wear and repairs (config `survival.toolWear`)
* Vanilla wear (Unbreaking applies): see the README. A block only wears the held tool when that tool mines it
  faster than a hand (an axe on leaves, a pickaxe on dirt or a sword on stone wear nothing). Gear under 25% durability counts below a fresh one of its
  material, so it is swapped at the storehouse (and returned there); miners carry one spare pickaxe.
* Errand for a tool when the work cannot be done by hand (miners, fishermen, soldiers, scouts, explorers,
  butchers): retried every 1200 ticks; after 12000 ticks without one, a civilian is retrained. The time without a
  tool is cleared whenever the role's tool is in hand, however it got there.
* Blacksmith replacements, one per tool kind per plan: iron if there is enough, else stone, else wooden. A miner
  with a wooden pickaxe gets a stone one as soon as there are 3 cobblestone; then an iron one (3 ingots), which opens
  the gold and diamond layers, and a diamond one (6 diamonds stored), which only digs faster. A Silk Touch pickaxe in
  storage does not count as one (miners rate it below a plain one). The blacksmith's crew is every living member of
  its base on the roster (soldiers too) that the base sees at home: the roll call has it here and it stands in a home
  area (knowledge review of 2026-11-19; the 256-block CREW_RANGE is gone). A member away gets its worn tool replaced
  once it is home.
  A worker lacks its tool when there is none of its kind in its hand or its backpack (a woodcutter digging dirt with
  a shovel has its axe put away meanwhile), or the one it holds is worn.
* Spyglasses (task R12, `docs/design/recon.md` 5.9; `Crafting.SPYGLASS`): vanilla's recipe, 2 copper ingots + 1
  amethyst shard. The blacksmith plans one for each scout it sees at home carrying none, less those waiting in the
  storehouse, as the copper and shards stored allow. Copper ingots come from the copper ore miners meet, smelted like
  iron.
* Anvil (vanilla): each material unit repairs a quarter; cost = units + prior work; prior work becomes
  2 × prior + 1; "Too Expensive" from 40 levels. Repaired only when worth it (PROPOSED): enchanted, or iron,
  diamond, netherite or chainmail gear needing fewer units than its recipe (pickaxe/axe 3, sword/hoe 2, shovel 1,
  helmet 5, chestplate 8, leggings 7, boots 4). Levels paid from the faction's experience (the enchanter keeps at
  most level 30 of it). 12% chance per use to damage the anvil; a broken anvil is re-forged from 31 iron.

## Wood and fuel
* Wood reserve (PROPOSED, `CookingJob.LOG_RESERVE`): a flat 16 logs (and 16 planks) kept out of the cooks' fires
  for building and crafting. With no plot to enlarge there are no fences to save up for.
* Smelters make charcoal from logs when the storehouse has fewer than 8 coal/charcoal and more logs than 24
  (`SmelterJob.CHARCOAL_LOG_RESERVE`, at least the wood reserve).
* A WOOD shortage (Logistics) doubles the woodland's grove (up to 32 saplings), and a FUEL or WOOD shortage makes
  miners want coal.

## Cooking stations (`CookingJob`)
* One station with items waiting, cold and without fuel is enough to send the worker for fuel.
* Fuel order: coal or charcoal (6), a coal block, then logs (keeping the wood reserve; 2 at a time, crafted into
  8 planks first: 6 smelts per log instead of 1.5), then planks (keeping 16).
* With nothing to burn and no station busy, the worker waits at the storehouse (600 ticks) with a clear status;
  items a station cannot cook are taken out of it.

## Achievements (`FactionAchievements`)
* Criteria and requirements come from the vanilla advancement data; a faction meets a criterion through its NPCs
  (items reaching its backpacks or storehouse, meals, crops planted, animals bred in its pen, fish caught, kills,
  arrow hits, crossbow shots, enchanting, shield blocks, biomes reached - checked every 200 ticks) or through a
  member player's own advancement (all criteria at once). Announced only if vanilla announces it.

## Logistics (`Logistics`, `Ledger`)
* One sample a minute (1200 ticks) of food (hunger points), wood (logs + planks/4), stone, iron (ingots + raw),
  fuel (coal + charcoal + 9 per coal block), diamonds and, since 2026-12-02, the base's arrows (the storehouse's plus
  the backpacks of its members at home: section Arrows); 32 samples kept; trend over the last day (at least a
  tenth of a day of samples needed).
* Food need (PROPOSED): 8 hunger points per NPC per day. Rationing starts under 1 day of meals in store or under 1.5
  days left at the current rate, and ends at 1.5 days in store and not falling fast. Recruitment keeps 1 day's meals
  in reserve. Wood alert under 8 logs (not rising), cleared at 16; fuel alert with no coal/charcoal and under 24 logs;
  arrows alert under 128, cleared at 192.
* Hauler fuel rounds: any workshop furnace or smoker with fewer than 4 coal/charcoal is topped up to 8.

## Combat behaviour
* Critical: a melee NPC jumps when its swing is 1-7 ticks from ready (60% of the time, not in water) and hits
  while falling for x1.5 (vanilla crit rule: falling, not on the ground, a ladder or in water).
* Sweep (swords, on the ground, not a critical): enemies within 1 block of the target and 3 of the NPC take
  1 + Sweeping Edge ratio x attack damage and 0.4 knockback.
* Shield (swordsmen): raised against a ranged attacker more than 3.5 blocks away, and within 8 ticks after its own
  swing at close range; lowered to strike. Wear: 1 + damage for blocked hits of 3+. An axe hit disables it for
  100 ticks. Blacksmith: 6 planks + 1 iron per shield, up to 2 per plan.
* Archers: back away (10 blocks) from a melee enemy within 6; every 2 s switch to a visible enemy in range with
  at least 2 health less than the current target.
* Withdrawal: under 30% health with no golden apple, fall back toward the storehouse (or 12 blocks away from the
  attacker near home) until over 60% or for at most 1200 ticks. Soldiers only: a hero never withdraws (it escapes for
  good under its escape threshold or fights to the death, `HEROES_V2.md` 6.13).
* War council (PROPOSED): target = the reported, still-standing base with a usable focused recon whose plan is the
  least (`docs/design/recon.md` 5.4 and 5.7: the count and its reserve, below), then the nearest. Party = every soldier
  beyond max(`homeDefenders`, a third of the garrison), at least `raidPartySize`. Strength is power, not heads: a
  soldier counts 1 + armour/20 (at most 1) + weapon material tier/4 (wood 0 … diamond 0.75, netherite 1), as seen on
  the enemy's soldiers in a watch (a lair's monsters count 1 each). A raid goes when the interval has passed and the
  party's power is at least 2/3 of the plan; a counter-attack may go after a quarter of the interval at 3/2, only
  against a faction that struck us since our last raid, on a recon made since its strike (`ReconRules.answersStrike`),
  the target chosen among those factions' settlements only.
  Its own party (arrows T8, `FactionDirector.partyPower`, `docs/design/arrows.md` 6.2): an archer or crossbowman with
  a quiver counts its bow or crossbow (tier 1) only when the arrows it carries plus its share reach **16** (its whole
  raid quiver when that is smaller: Infinity's 1), else its best sidearm, else its fists (tier 0). The share is what it
  would take at its stock stop: the storehouse's arrows above `war.arrowReserve` handed out in pick order, up to its
  raid quiver each. The pick: level, then armour, then the ranged soldiers short of 16 after the others (each group in
  its order). The operator's raid picks and counts the same way. What anyone else reads (an enemy's scout, the
  sightings, the garrison's own `soldierPower`) is still the held weapon. Since the review of 2026-12-03
  (`docs/design/arrows.md` 13): a pick with no arrow it can shoot (none, no bow, or a crossbow load it would not shoot)
  and no sidearm is left out, since it would leave the raid on its first march; the storehouse's spare sidearms go
  first, in pick order, to the ranged picks with none, which take them at their stock stop. The council plans its party
  from the soldiers fit to march by the same size rule, and with none it does not raid; the operator's raid sends
  those fit.
  Since the review of the knowledge review (2026-11-19, PROPOSED `Intel.twoThirds` and `Intel.threeToTwo`): two thirds
  of the defence counted in **whole soldiers** of its mean power (floor; the party is what a garrison of that size sends,
  the council's own rounding), the counter-attack's 3/2 to the **nearest** whole soldier, strengths within **0.01** of a
  soldier equal (PROPOSED `Intel.TIE`). With the reserve of half again, two thirds of the plan is the count head for
  head: a party goes against as many soldiers counted as it sends, in the same gear, and waits against one more.
* No pacts (owner, 2026-11-25; config `war.pacts` removed): every faction is hostile to every other, and the
  survivors of a conquest stay enemies. A faction whose last base falls is eliminated and every member dies with it:
  loaded members at once; a member in an unloaded place at the server tick after it loads (in a chunk that does not tick
  too), or on its first tick (then checked once a second, every **20** ticks); a member player at once or at its next
  login; its heroes never rise again and are freed with their level kept, and none says its `ally_fallen` line for a
  member dying with it (no number to tune).
* Traders (PROPOSED): hired with 14+ people and a reported village with traders within 320 blocks; one trip per 12000 ticks, by
  day (setting out between 23500 and 9000 day time), abandoned after 24000 ticks. Packs up to 8 kinds × 64 of
  surplus above the reserves (wheat, potatoes, carrots 64; beetroot 32; sticks 64; string, leather 16; feathers,
  flint, cod, salmon 32; stone 64; granite, andesite, diorite 128; coal 96; white wool 8; pumpkins, melons, rotten
  flesh, paper, clay, rabbit hide 0; no food while rationing; no flint or feathers while the base's arrows are below
  their target, section Arrows) and up to 192 emeralds. Buys only gear of iron or better (or a bow/crossbow) when the
  storehouse has none of that kind at that rank or better, at most 2 per kind per trip; bread only while rationing;
  plain arrows within the trip's arrow budget (section Arrows). One trade per second.
* Raids: rally point 28 blocks short of the target toward home, on the axis that runs furthest (a diagonal approach
  stays outside its walls); the assault starts when 70% of the living raiders are within 12 blocks of it or after 6000
  ticks; a raid that has lost more than half its party is called off.

## Reaching a target (`Pursuit`, `ReachPlanner`, `Reach`, `OpenGateGoal`)
A fighter whose path to its target comes back partial (it cannot walk up to it and hit it) plans a way or waits out
of reach; see `docs/design/notes/combat-unreachable.md`. All values PROPOSED.
* Gates: while fighting, and for 600 ticks (GATE_MEMORY) after a fight in which it went through a gate (so it walks
  back out of the pen when the fight is over), a closed fence gate counts as a door on the path. Live check: the 600
  ticks now count from the end of the fight, however long it lasted (they counted from opening the gate, and after a
  40 s fight in a pen soldiers were hopped over the fence by the stuck recovery), and a fighter that walks through a
  gateway another one opened counts as having gone through a gate. Opened when the path's next nodes reach
  it within 2.25 blocks; closed once the NPC is through (far side), 3 blocks away or 80 ticks after opening, never
  while anyone stands in the gateway; then 20 ticks before that NPC opens a gate again.
* Planner: only for a target within 12 blocks (horizontal) and 5 up or down; box 4 blocks round both, 3 down.
  Costs in rough ticks: walk 5, step up 8, drop 5 + depth (at most 3), build up a block 12, plus breaking. A plan
  over 600 ticks is no plan. At most 16 blocks broken per target, at most 3 built up per climb, never higher than the
  target and only within 2 blocks of its column. Strikes from beside the target's column (diagonals with an open
  side at eye level), at most 1 block up or down. Breaking the block under a target 2+ up: planned from within
  4.0 blocks of the eyes (the cell's middle), done from within 4.5 (a player's block reach). A worker (civilian)
  never plans: it steps out of reach (at most 100 ticks) and lets the target be.
* Breaking (`Reach.mayBreak`): never a planned block, a block entity, a block in or beside a fluid, a mine's stairs,
  a base's ground (its walls box + 1, below its floor), or anything over 100 ticks to break with the held item; a
  foreign block in a planned cell yes (not the base's own player's edit, for a fighter of that faction); in a base of
  its own side an unplanned block only if a player not of its side placed it (`intruderBlocks`, at most 4096 per
  base; live check: also a player of no faction, whose pillar in a yard the soldiers could not touch before). A
  block it broke for a target and that is put back is not broken again for that target.
* Building up (`Reach.mayPlace`): an empty cell outside every plan, not in a base of its own side (walls box + 1)
  except below its floor (filling a hole in its ground: a pit it is shut in), not in a mine's stairwell.
* Boxed in (live check, a 1x1 pit two deep in a base's yard, the player hitting from the edge): waiting within 4.7
  blocks (horizontal) of the target, unable to strike from where it stands, and not getting 1 block away (horizontal)
  for 30 ticks (BOXED_IN), a melee fighter uses the stuck recovery (a hop of at most 4 across and 2 up or down, the
  configured `movement` range) toward the waiting ring; at most 3 times per target (MAX_UNBOX). With blocks it
  builds itself out first (the planner). Its strike check counts only while it stands (in the air, knocked up by a
  blow, its hit box reaches higher than from where it stands).
* Waiting: on a ring 6.5 blocks round the target (archers 9, in sight of it), at least 5 blocks away horizontally,
  nearest the end of the path toward it, 2+ blocks from another fighter's spot; staying put when already 5 to 9 away.
  One path search toward the target every 40 ticks (then the planner again), a new spot at most once a second when
  the target moved 2 blocks (at once when it is within 4.7), at most 3 path searches per new spot. Archers are called
  (32 blocks, those with no target) on starting and every 100 ticks. Close to the target (3 blocks) for 60 ticks
  without a blow although the path reaches it (20 ticks when the target is 1.5+ blocks above or below, as in a 1x1
  hole), not getting 2 path steps further meanwhile: treated as out of reach. Away from home (more than 16 blocks
  outside its walls) a fighter gives up after 1200 ticks and ignores that target for 1200. A civilian stops fighting
  instead.
* Spots it cannot get at (review): when walking up did not work (the stuck rule above), the planner said it could
  strike where the swing does not land (one 20-tick try), or it took 3 blows from the target it could not answer
  (working its way in, no path, or 1.5+ blocks below/above within 3), the target's cell is remembered: it waits out
  of reach and does not walk up to that cell again; a cell marked with no path to it is cleared when a path opens.
  After 6 such blows from one target in all it plans no more breaking or building toward it. Kept per target for
  6000 ticks after it last learnt something (also when the target leaves and comes back); a landed blow clears it.
* Cover (review): a waiting melee fighter shot by its target waits out of the target's sight (900 penalty for a spot
  in sight, rings 6.5 and 10, farther preferred), or 12 blocks off when there is no such spot.
* Stale targets: the 10 s without trading blows rule counts working toward the target, waiting in sight of it, in
  cover from it, or, for an intruder (a player or an enemy soldier), at home (within 24 blocks) as engaged; a melee
  fighter's hold and an archer's wait out of reach keep the target only within **24** blocks (`Pursuit.WATCH`; live
  check of the knowledge review: two archers kept an enemy hero that had walked home 160 blocks off for two days). Vanilla's
  hurt-by target memory still lets go of an attacker unseen for 3 s. Live check 2: a monster it waits on (HOLD) and
  that goes stale is also ignored for 1200 ticks (IGNORE_TICKS), and at home a monster it cannot get at is given up
  after 1200 ticks of waiting as away from home (a creeper shut in a pocket of the ground under the yard held two
  guards for good). Waiting on a monster, at each 40-tick look it turns to the nearest enemy player or enemy soldier
  in sight within 16 blocks (INTRUDER_RANGE).
* Defence alarm (live check 2): raiders and enemy players are handed to free guards before monsters; a monster counts
  only when it is no more than 2 blocks below the yard floor (not in a cave under the base), and a guard is not
  handed a target it gave up on.
* Target cell (live check 2): paths and plans aim at the target's block position, unless that holds a fence, wall or
  pane it is only pressed against: then the open cell beside it that its body is mostly in (a player against a pen's
  far fence was "in" the fence cell, and the cell outside the fence was as near as the one inside). A fighter's path
  search toward its target may wander 64 blocks walked (PATH_RANGE; vanilla stops at the follow range, 48, and
  overwrites walked distances while exploring a dead end, which cut off the way round a pen to its gate); the node
  budget is unchanged.
* Wounded workers (live check 2): a fleeing worker with no way away and its threat within 4 blocks (UNBOX_RANGE, a 1x1
  pit it jumped into after a player) uses the stuck recovery toward the station stand (or 8 blocks away from the
  threat), at most once per 40-tick look.
* Guards carry up to 8 dirt, cobblestone or cobbled deepslate (each kind) for building up, taken only while the
  storehouse keeps 64 of that block.
* Repairs (live check: a door a raider broke was never put back when the storehouse held no door): a builder fetching
  parts for repairs crafts a door, fence, torch or chest from the storehouse's materials (logs for planks and sticks)
  when none is stored, as it does for a project.

## Hauler (`HaulerJob`)
* Recruited once a base has 12 NPCs. Picks up items that have lain inside the walls for 10 seconds (not in the
  farm or pen, whose workers collect their own), and moves stacks out of the overflow chest or a wrong chest into
  their category's chests when those have room.

## Terrain and sites
* Pads levelled to the base's height: the walls' square, the grove pad outside the west gate (the old tier-1
  plot's size: x from 26 to 45 west of the centre, |dz| at most 7) and the east landing (EAST_APRON = 10: x from
  26 to 34 east of the centre, |dz| at most 4, with a path across it from the gate). Around them the ground is
  blended over 5 blocks (at most one block of height per block of distance), so the pads' edges are slopes, not
  cliffs or trenches. The landing replaces the old mine pad, which had levelled that ground: without it a gate
  could open onto a drop or a lake (one base's east gate opened onto a one-block ledge four blocks above a lake,
  and four NPCs were stuck there).
* Site choice samples the settlement's footprint: x from 58 west to 36 east of the centre (the grove pad, the walls
  and the landing), z ±26. Mines are not part of it (no mine-area penalty any more): miners choose their own sites.
* The work belt (the base's MIN/MAX box, kept loaded and randomly ticking): x from 58 west to 78 east of the centre
  (`BaseLayout.WORK_AREA_WEST`/`WORK_AREA_EAST`), z within the walls + 1. The grove grows there, and mines in it keep
  working without players; it now lies over unlevelled ground and holds whatever trees and water happen to be there.
* Night window for remote work (`Job`): day time 13000–23000; "remote" is more than 16 (Chebyshev) beyond the walls.

## Animals and fishing (`AnimalCarerJob`, `ButcherJob`, `FishermanJob`)
* Breeding: one food item per adult (vanilla `isFood`), only adults that are ready (age 0); vanilla handles the
  baby and the 5-minute cooldown. At most 8 animals per species per pen, and 16 chickens
  (`AnimalCarerJob.CHICKEN_CAP`, arrows T10: see Arrows below). Escaped animals are lured back: cows, pigs and
  chickens always, any other species only while the pen keeps some.
* Feed kept in storage for other uses: 24 wheat seeds, 4 wheat, 4 carrots/potatoes/beetroot.
* Milking: a bucket per cow at most every 6000 ticks. Shearing: vanilla `readyForShearing`.
* Butcher: keeps 4 breeding adults per species, never kills babies or animals in love; melee hit every 12 ticks.
* Fishing water (PROPOSED, `FishingWater`): the bobber cell is a water source with nothing to bump into (kelp and
  seagrass count; waterlogged slabs, stairs and the like never) with air or a lily pad above and a source below (2 or
  more deep), under open sky, in a body of at least 25 surface sources (MIN_BODY; counted up to 400), with no
  farmland within 5 sideways and 1 up or down (FARMLAND_CLEARANCE: the farm's channel and any irrigation never
  qualify). The stand is the nearest spot 2–5 blocks (Chebyshev) from the bobber and 1–2 above it, on sturdy ground
  that is not farmland, leaves, ice or fluid, with 2 clear blocks and a line of sight to the bobber.
* Zones (`FishingSpots`), for the bobber and the stand: within `fishingRadius` of the centre (+40 for water found
  while foraging), beyond every base's walls + 4 (28 from a settlement centre), 8 out of other bases' land, 24 from
  a lair, 48 from known pillager outposts and woodland mansions, inside the map; the stand also 8 from a mine mouth
  and 1 from a planted sapling.
* Search: every second column (a rotating pattern per base) within the radius, loaded chunks only; a column counts
  when its top is a water source at least 2 above the floor with a bank (a column that is not water) 2 or 4 blocks
  away. One candidate per 8x8 cell (the one nearest the centre); the 12 nearest are checked in full. Best: open
  water, then the shorter walk from the nearer gate to the stand, then the bigger body; a still-water pick is moved
  1 or 2 blocks further out when that is open water and passes every rule again. Water within 2 of a spot found
  unfit is skipped; 32 unfit spots are remembered (oldest first out).
* Cadence: a fisherman searches at most every 600 ticks; for a base whose spot has no known water the director also
  searches, at most every 6000 ticks. Every cast checks the water at the bobber, the stand and the farmland rule;
  the reel-in checks the water again; every 20th cast checks every rule again (open water included). Any failure
  marks the spot unfit and the search starts again.
* Getting there: the walk to the stand is given up (the spot marked unfit) after 1200 walking ticks or 3 new route
  failures. Arrived means within 0.7 sideways and 0.6 up or down of the stand, on the ground and out of the water:
  a fisherman swimming up to the bank climbs out first.
* Foraging: with no water within reach it walks 72 blocks out from the centre in one of 8 directions (16 inside
  the map), at most 2400 ticks a leg, and searches 40 around there (reach `fishingRadius` + 40). After 8 misses the
  base's spot is NONE: for 48000 ticks (NONE_MEMORY, two days) no fisherman is hired there (the director still
  looks), and the fisherman rests 6000 ticks at the storehouse, idle ("no fishing water"), then searches again; it is
  retrained after half a day idle. Many bases have no such water within 64 blocks: SiteFinder prefers dry land.
* Night: a spot more than 16 beyond the walls is not fished between day time 13000 and 23000
  (`remoteWorkInDaylightOnly`): the fisherman unloads and waits at the storehouse; no foraging at night.
* Catching: 100–600 ticks + 20–80 ticks per catch (Lure −5 s per level), and while it rains on the water one tick
  more off the wait with a 1 in 4 chance each tick (vanilla); the vanilla fishing loot table with Luck of the Sea.
  In open water (vanilla's 5x5, 2-deep, open-sky test) with `fishingTreasure` on, the loot is rolled with a real,
  never-spawned fishing hook, so the treasure catches can come up as for a player (about 5% of catches: enchanted
  books, bows and rods, name tags, saddles, nautilus shells); otherwise only fish and junk. The catch flies to the
  fisherman's feet; items within 3 of the stand that are not in water are picked up (an item not reached in 200
  ticks is left); the fisherman unloads at 32 items.

## Recruitment (config `recruitment`)
* `foodValue` 20 hunger points per recruit, paid with stored food at each item's normal nutrition (bread 5, cooked beef 8, raw beef 3, …). The planner finds the smallest overpayment and spends cheaper food first. Golden apples and harmful foods are excluded.
* Equipment: the role's tool/weapon — the finished item if stored (soldiers get the best, civilians the cheapest adequate), otherwise its vanilla crafting materials (e.g. stone pickaxe = 3 cobblestone + 2 sticks; sticks may be paid as planks or logs). Archers also take 1 arrow (or flint + stick + feather; the 3 spare arrows return to storage).
* `intervalTicks` 1200 between recruits per base; `rangedShare` 0.4 archers among soldiers; garrison cap 12; population cap = beds/bedrolls.
* Retraining (PROPOSED, `FactionDirector`): a civilian worker whose job has been idle for 12000 ticks
  (RETRAIN_IDLE_TICKS; the job says why: "no place to dig a mine", "no ground deep enough for a mine", "no free mine
  site", "no trees or saplings", "no woodland of its own", "no fishing water") or without its tool for 12000 ticks
  takes up the base's most needed role instead of a recruit, keeping its level and affixes, and hands back every
  workplace it held. When it was idle (not toolless) and no other worker of its old role at the base still has work,
  that role is barren for 48000 ticks (BARREN_TICKS, two days): "no ... left" is not raised for it and
  no fisherman is hired. A barren base therefore tries one new worker in that role about every two and a half days.
* Miners: "an open mine has no miner" and "a surveyed cave with ore to mine" are raised only while no miner of the
  base is free (holding neither an open mine nor a cave); at most 2 cave miners per base. A helper holds neither, so
  it counts as free: no miner is hired because helpers exist, and an open mine whose miner is gone is taken over by
  its helper. A helper that has had no mine or cave of its own for 12000 ticks is a spare hand and may be retrained
  like an idle worker ("no mine of its own (only another miner's to help in)"); a holder waiting for its helper is
  idle ("no level of its own left in its mine (only its helper's)").
* Fishermen: hired only where the fishing spot has water, has not been searched yet, or was found to have none
  48000+ ticks ago (and not while the role is barren), with stored food under 15 recruits' worth and a rod or 2
  string in storage.

## Deaths far from home: the roll call (config `campaign`; `logic/campaign/Whereabouts`, `campaign/RollCall`) — 2026-11-19
A faction knows only what its people saw (`docs/design/missing_npcs.md`). One rule for ordinary NPCs and heroes.
* `farDeathsUnknown` (**true**): false makes every death known at once (the old behaviour; no missing members).
* `homeAreaRadius` (**64**, 16-256): the home area, blocks (horizontally, along either axis) from a standing
  settlement's centre (a GameTest base: its own radius; at least the walls plus 4). A death there is known at once;
  a member outside every home area is away.
* `witnessRange` (**32**, 4-128): a living member (NPC, hero or member player) this close with a clear line of sight,
  eye to eye, sees a death. An NPC witness at home makes it known at once; one away carries the news and tells it on
  entering a home area; a player tells it by using a station of its faction; a witness that dies carries nothing.
* Trip plans (when a member is seen leaving the home area; its expected return): a scout **departure +
  `war.scoutOverdueTicks`** (24000); a raider **launch + the raid's plan** (knowledge review of 2026-11-19: the walk to
  the rally point + **6000** for the muster, `RAID_MUSTER_TICKS` + **6000** for the assault and the loot, PROPOSED
  `RAID_ASSAULT_TICKS` + the walk home from the target; about **18000** for a 300-block raid; a raid launched before:
  launch + 72000 + the walk back; the party on the spot turns home at launch + the plan - the walk home, PROPOSED
  `Whereabouts.raidTurnHomeAt`, never after 72000, review of the knowledge review); a miner at a far face or in a far cave **its shift**, fixed at its last storehouse
  visit: until the coming nightfall, at least 12000, + the walk home (past its shift outside the home area it goes back
  to the storehouse); a trader **trip start + 24000** (`TRADER_ROAD_TICKS`) + the walk back from
  320 blocks; a cave explorer **departure + 12000** (`CaveExplorerJob.MAX_TRIP_TICKS`) + the walk back from its cave
  (+64); a fisherman at far water or a woodcutter in a far wood (their remote work is daylight-only with
  `survival.remoteWorkInDaylightOnly`) **until the coming nightfall** (day time **13000**, `Whereabouts.NIGHTFALL`) + the
  walk home, never under 12000 (live check of 2026-11-19: a fisherman out from dawn to dusk came home 700 ticks inside
  the default plan and its grace; with the rule off they keep 12000); anyone else **12000** (PROPOSED
  `DEFAULT_TRIP_TICKS`). The walk is **10 ticks a block** (PROPOSED `TICKS_PER_BLOCK`, half a walking NPC's pace).
* The edge band (PROPOSED `Whereabouts.edgeBand`, knowledge review of 2026-11-19): a member seen at home leaves only
  **an eighth of the radius past the edge, at most 8** (8 for 64); an away member is home again only that far inside it
  (a missing or presumed-dead one anywhere inside). A tiny GameTest base has none.
* `missingGraceTicks` (**2400**, 0-72000): past its expected return plus this, an away member is **missing** (still
  counted, not replaced, its workplace held).
* `presumedDeadTicks` (**12000**, 1200-240000): this long missing, it is **presumed dead**: no longer counted,
  replaced, its record kept; coming home it rejoins (its replacement stays).
* A member whose entity is gone from a loaded place it was last seen in for **2400** ticks (`RollCall.VANISH_TICKS`,
  as before) is lost: inside a home area its faction presumes it dead at once; away, the waits above apply.
* A raid party drops a raider whose death a member saw (every death with `farDeathsUnknown` off), not one its faction
  at home has given up (review of the knowledge review, 2026-11-19: home's belief pulled live raiders off the party);
  the raid also ends when no raider is left alive (nothing told), and when the party must turn home to be back by the
  council's plan (launch + the plan - the walk home, never after 72000; "its time is up, the party turns home"). Raid end lines (and the party's "has gathered") are carried home by the raiders
  alive then; when the party empties because its last raider left it alive (home at its storehouse, or falling back
  wounded), that raider carries the end (`FactionState.raidLast`, live check of 2026-11-19: a party that came home one
  by one told its end to nobody and its council waited out the whole bound). The war council plans **no new raid**
  while the end of its last raid is unheard at home, it still counts someone of that party, and the raid's plan plus
  `missingGraceTicks` has not passed (the knowledge review of 2026-11-19; launch + 72000 before). **72000** stays the
  raid's hard limit on the spot (`Whereabouts.RAID_LIMIT_TICKS`) for a raid launched before the plan was kept.
* Lines about a member itself (a level gained) are said at once inside a home area, else told when it comes home; a
  hero's lines for its faction are heard by its whole faction only from a home area (away: the players near, as its
  other lines). A hero risen where it fell outside every home area, from a fall nobody saw, keeps its faction's view
  (away, the same expected return) and tells its fall on coming home.
* `farDeathsUnknown` turned off: the next roll call (every 100 ticks) knows the deaths not yet known ("was killed").

## Levels and affixes (`AffixRoller`, `Affix`)
* Level n → n+1 costs 40 + 30n XP; max level 30; one affix roll per level; job affixes weighted ×2.
* Caps: Vitality +2 HP ×5, Swiftness +3% ×5, Might +1 ×5, Toughness +1 ×5, Diligence +6% dig/build speed ×5, Prospector +5% chance an ore drops twice ×5, Regrowth +8% instant growth ×5, Green Thumb +10% chance a crop drops twice ×5, Pathfinder +16 range ×4, Mason +10% build speed ×5, Marksman +10% arrow damage ×5, Thrifty 8% chance a wear event is skipped ×4, Hardy −8% exhaustion ×4, Duelist +10% critical damage (×1.5 → ×2.0 at 5) ×5 (swordsmen, axe fighters), Angler 8% chance the fishing loot is rolled twice ×5 (fishermen), Haggler −5% emerald prices ×4 (traders).
* XP: ore XP above (stone 0); 1 per log/harvest/breeding feed; 2 per butchered animal; 20 per mine layer reached or opened and per lengthening round; 1 per repaired block; 25 + blocks/20 per project; scouts: report base value (enemy base 12, lair 12, woodland mansion 12, pillager outpost 10, cave 8, village 8, ore 6, hostiles 4) + 1 per 32 blocks from home. Trees and water are not reported.

## Soldiers (`NpcMeleeAttackGoal`, `NpcRangedAttackGoal`)
* Melee: the held weapon sets the player's attack speed attribute (swords 1.6, axes 0.8–1.0, bare hands 4), and
  `getAttackInterval` turns it into 20 / speed ticks clamped to 10–40 (swords 12–13, axes 20–25, bare hands 10). Note:
  the swing cooldown actually used has always been 20 ticks for every weapon (vanilla's melee goal ignored that
  interval); the rewritten goal keeps 20 so the war balance does not shift. Using the interval is an open choice.
* Bows: full draw (20 ticks), shot speed 1.6, range 16, 20 ticks between shots. Crossbows: real charge time
  (25 ticks, shortened by Quick Charge), bolt speed 2.2 with less spread (more damage), range 20, 20 ticks
  between shots. Both shoot the arrows in their backpack, special ones first and never one that would help the target,
  and each shot uses one up as a player's does (section Arrows). A Multishot crossbow fires one bolt. Note of
  2026-12-03: the owner said yes to ranged parity on 2026-12-02 (`docs/design/vanilla_coverage.md` section 6, Q2):
  an NPC's arrows at a player's speed and range, and Multishot's 3 bolts. It lands with the TNT expert (wave 2B);
  these numbers stand until then (`docs/design/arrows.md` 13).
* Garrison mix: 40% ranged; every third ranged recruit is a crossbowman when a crossbow is stored or 2 iron
  ingots + 2 string are; every third melee recruit (beyond the 3 home swordsmen) is an axe fighter. A crossbow
  paid from materials costs 4 sticks, 2 string, 2 iron ingots and 1 plank (crossbow + tripwire hook).

## Arrows (config `campaign.starterArrows`, `war.quiverArrows`, `war.raidQuiverArrows`, `war.arrowReserve`, `war.arrowTarget`; `logic/combat/ArrowRules`, `npc/Quiver`; `docs/design/arrows.md`) — built 2026-12-02 and 2026-12-03 (tasks T1 to T11), live check to come
The owner's request of 2026-11-25 (archers use arrows up; starting storehouses hold plenty), with his answers of
2026-11-26: 512 starting arrows, bow and crossbow heroes keep their bound kit arrow, and no switch turns the rule off
(arrows are always used up). Archers and crossbowmen carry their arrows in the backpack, shoot only while they have
one they would shoot at their target, and use one up with each shot; anyone may pick their shots up, every faction NPC
picks up the arrows it touches as a player does, and soldiers fetch the arrows they can see round them after a fight.
Out of arrows they run for the storehouse when it is near, or draw a sidearm, and a raider with neither goes home.
After the starting stock, while the base's arrows are below their target, the blacksmith fletches (flint from the
storehouse's gravel, feathers from the pen's chickens) and the trader buys arrows from fletchers. Each bullet names
the task of `docs/design/arrows.md` that built it (its section 11.1 has the details); the live check (T13) comes with
the lair energy round. All values PROPOSED except the owner's 512.
* Starting stock (T2): `campaign.starterArrows` **512** (0-4096; the owner's answer 1), put in each starting
  settlement's storehouse with its starter supplies, in stacks of 64, in place of the old 4 arrows. A standing
  settlement of an older save is granted them once on the director's pass (`BaseState.arrowsGranted`). What does not
  fit is owed (`BaseState.arrowsOwed`, saved) and delivered on the director's passes as room is made, never lost
  (any other starter supply that does not fit is still logged and lost). Lairs, ruins and a base whose starter
  supplies were never granted get none.
* The base's arrows (T2): the storehouse's plus those in the backpacks of its members at home (the roll call has
  them here and they stand in a home area; never a member away, never a soldier's own arrow slot, where a hero's kit
  arrow lives). Only the arrows a soldier would shoot count (since T3: plain, spectral, and tipped with harmful or
  neutral effects only; `Quiver.shootable`), not a tipped arrow with a beneficial effect. Sampled each minute as the logistics ledger's "Arrows"; its shortage line comes on below **128** and goes
  off only from **192**.
* The quiver (T3): `war.quiverArrows` **48** (8-64) at home; `war.raidQuiverArrows` **64** (16-128) while drafted;
  a weapon that spares plain arrows (vanilla's `processAmmoUse`: Infinity) keeps **1** arrow it shoots for nothing
  (`minecraft:arrow`: vanilla's Infinity spares no tipped arrow, not even one with no effect; since the review of
  2026-12-03) and every arrow it pays for (special ones, tipped ones with no effect). A ranged soldier keeps its
  quiver when it unloads, across every arrow item together, special stacks
  first; arrows above it and any tipped arrow with a beneficial effect go to the storehouse. A hero's bound kit arrow
  is its quiver: it keeps no other.
* Restock (T3): at every storehouse visit (every 6000 ticks on patrol) and at the stop of the march home from a raid,
  topped up to the home quiver, special arrows first; the home archers may take the stock to 0. Below **16** on
  patrol (below its quiver when that is smaller) it goes at once, but only if the storehouse had arrows of its kinds
  when it last looked (`GuardJob.arrowsSeen`, saved; unknown after an older save, which allows one trip); a visit that
  left it still low having taken nothing records 0.
* A raid (T3): a drafted ranged soldier first walks to the storehouse stand (`RAID_STOCK`) and tops up to the raid
  quiver, never taking the stock below `war.arrowReserve` **64** (0-512); one that has not reached the stand **600**
  ticks after the stop began marches with what it has. A raid called off meanwhile sends it back to an ordinary visit.
* Taking arrows (T3): a recruit's bill arrow is one it would shoot, and goes into its backpack; a member player's
  sneak + right-click hands an archer the whole stack, up to room (never an arrow that would help its target);
  `/fc admin spawn` gives a ranged NPC a home quiver.
* The target (T9): `war.arrowTarget` **256** (0-2048), read as max(target, ranged places x `war.quiverArrows` + 1)
  (`Logistics.arrowTarget`; ranged places = round(`recruitment.rangedShare` x 12), **5** by default), so 256 with
  quivers of 48 and 321 with 64: no setting can leave the ranged hire waiting for arrows that are never made. The
  blacksmith fletches and digs flint, and the trader buys arrows and keeps the flint and feathers, while the base's
  arrows are below it.
* A run for arrows mid-fight (T7; `combat/ResupplyGoal`, priority 2 as the withdrawal, so it takes over from the fight
  goals): an archer or crossbowman (not a hero with a bound kit arrow) with a live target, no arrow it would shoot at
  that target and fewer than its quiver, standing in its home area within **32** blocks of its storehouse stand, runs
  there (pace **1.25**, to within **2.0** blocks) when the storehouse had arrows when it last looked (not 0) and no
  enemy stands within **4** blocks (any it would fight, seen or not: it would be cut down turning its back). At the
  stand it tops up as at a visit (the raid quiver above the reserve while drafted) and takes a sidearm if it has none,
  then goes back to its target; its target stays its own while it runs. A run that brought back nothing it would
  shoot at that target (the storehouse empty, or only arrows that would heal it) is not made again for that target
  until it has an arrow for it again (since the review of 2026-12-03). A crossbow loaded with what it would not shoot
  makes no run: arrows from the storehouse cannot be shot over that load.
  PROPOSED: a run that has not reached the stand in **600** ticks, or finds no way there, is not tried again for
  **200** ticks.
* A sidearm (T7): an archer or crossbowman (not a hero with a kit arrow) with no sword or axe takes one at its
  storehouse visits (patrol visits, the raid's stock stop, the stop home from a raid, a mid-fight run) when one is
  spare: the swords stored beyond one for each member at home whose role uses a sword (swordsman, scout, butcher, cave
  explorer) and has none in hand or backpack, and the same for axes (woodcutter, axe fighter). Those members keep the
  best ones; it takes the best of the rest (by tier, enchantments and wear). It keeps its best sidearm at its unloads; any
  other goes to the storehouse. In a fight, with no arrow it would shoot at its target, it puts the sidearm in its hand
  and the bow in its backpack, from its own tick (not its job, which the fight pauses), and takes the bow back when the
  fight is over or when it has an arrow it would shoot at its target and no enemy stands within its kite distance
  (**6**). With no sidearm it fights with its bow in hand. The blacksmith counts a bow in its backpack as its own.
  Since the review of 2026-12-03: with nothing in its hand in a fight (its bow or its sidearm broke) it takes up its bow
  when it has an arrow for its target and no enemy within its kite distance, or no sidearm, else its sidearm; the bow
  it takes back is the best one in its backpack (tier, then enchantments, less when worn); and a crossbow loaded with
  what it would not shoot at its target counts as having no arrow.
* A spent raider (T7): a drafted archer or crossbowman on the march with no arrow it would shoot and no sidearm leaves
  the raid and goes home. One with a sidearm marches on. Since the review of 2026-12-03, an arrow counts only with a bow
  or crossbow to shoot it (and not over a crossbow load it would not shoot), and the council does not draft such a
  soldier.
* The blacksmith fletches (T9): while the base's arrows (storehouse + quivers at home) are below the target, its plan
  holds "arrows for the archers": crafts of 4 arrows (1 flint, 1 stick, 1 feather each, vanilla's recipe) for what is
  missing, rounded up, at most **16** crafts (64 arrows) a plan and no more than the flint, feathers and sticks stored
  (planks and logs count as sticks). The order comes after the bows; while the base's arrows shortage is on (below
  128, until 192) it comes ahead of the soldiers' swords and armour. Each arrow crafted counts in the faction's
  `arrowStats.crafted`, and the shortage line adds "- the blacksmith fletches" while the base has a living blacksmith
  with feathers and flint, or gravel to dig flint from, stored; otherwise it names what is missing ("the blacksmith has
  no feathers to fletch with", "... no flint or gravel ...", "... no feathers and no flint or gravel ..."; since the
  review of 2026-12-03).
  Two orders of one plan that use the same input (sticks for arrows and for a sword) each get their share of it.
* Flint (T9): with nothing to craft, no anvil repair and the arrows below the target, a blacksmith with more feathers
  than flint stored and gravel stored takes min(**16**, feathers - flint, gravel) gravel and a spare shovel to the
  workshop and, on a floor cell beside the workshop stand (a gravel block left there first, else the free cell with
  the most solid blocks round it), places a gravel block (one every **4** ticks at most, vanilla's right-click delay)
  and digs it at player speed until every gravel block it took is flint (vanilla's gravel loot: flint 10%, 14%, 25%,
  100% with Fortune 0-III, else the gravel back). The shovel: one stored without Silk Touch that no builder at home
  without a shovel is waiting for (they take the best ones first), the most Fortune first; with none it digs by hand
  (18 ticks a block against 5 with a stone shovel, 3 with iron). Tool wear applies. The flint and the shovel go back
  to the storehouse; a session is not saved. PROPOSED: a session that makes no progress for **1200** ticks (a mob
  on the cell) ends, and after it, or with no free floor cell, none for **2400** ticks.
* Sidearms (T9): "sidearms for the archers", last in the plan, makes a stone sword (2 cobblestone, 1 stick) for each
  ranged member at home with no sword or axe, less the sidearms the storehouse can spare already (the archers' own
  count: stored swords and axes beyond one for each melee member at home without one), so every one it makes can be
  taken.
* The trader (T11, `TraderJob`): setting out from the storehouse it fixes its trip's arrow budget (`arrowBudget`,
  saved with its job): what the base's arrows, as it counts them there (storehouse + quivers at home), are short of
  the target, at most **128** a trip (`ArrowRules.TRADE_BUY_MAX`, 8 emeralds at a novice fletcher's 16 arrows for one),
  none at or above it. At the village it buys plain arrows from one-price emerald offers while the budget is above 0,
  each purchase lowering it by the arrows got, so the last offer may take the base past the target by less than one
  offer; never a spectral or tipped arrow (a master fletcher's tipped arrows cost two prices, which it never takes).
  It spends the budget whatever the storehouse holds by then: from the village it cannot see home. While the budget
  is above 0 it packs no flint or feathers (they stay for the blacksmith); at or above the target it sells those
  above 32 each, as before. Each arrow bought counts in `arrowStats.bought`, and the shortage line adds "the trader
  buys" while the base has a living trader ("- the blacksmith fletches, the trader buys" with both) that knows a
  trading village within its range (**320**) and has something to pay with: emeralds stored, **8** or more of a good
  it sells above what the base keeps (never flint or feathers, no food while rationing), or a trip already under way.
  Otherwise it says "the trader knows no village to buy from" or "the trader has nothing to pay with" (since the review
  of 2026-12-03).
* Feathers (T10): the starting pen gets **2** chickens (a breeding pair) beside its 2 cows and 2 pigs; a standing
  settlement of an older save whose pen holds no chicken gets the pair once, on the director's pass
  (`BaseBuilder.starterChickens`, `BaseState.chickensGranted`, saved; a pen that keeps one already only gets the flag).
  Chickens' cap is **16** (`AnimalCarerJob.CHICKEN_CAP`; other species 8), and the carer always lures an escaped one
  back. The butcher keeps 4 adults; a cull drops 0-2 feathers (vanilla loot) and 1 raw chicken. Expected: about 8
  culls a day from day 3, so about 8 feathers (32 arrows' worth) a day, which the blacksmith fletches (T9).
* Ranged hire (T8, `ArrowRules.rangedHireOk`): the director's "ranged support" need also wants the storehouse to hold a
  quiver after the recruit's bill, `war.quiverArrows` + **1** (**49**) arrows an archer would shoot (`Quiver.shootable`;
  the arrows its members carry do not count); otherwise it hires a melee soldier ("garrison growth").
* The council's own party (T8): see War council above; at most a quarter of a soldier per dry archer either way (a
  bow is tier 1 like a stone sword), and its main use is the pick.
* Draw order (read since T3): special arrows (spectral; tipped with only harmful or neutral effects) before plain;
  never a tipped arrow with a beneficial effect; never Harming at the undead, and a Poison-only arrow after plain ones
  there. With no arrow it would shoot at its target an archer does not shoot; it draws a sidearm (T7), or with none
  fights in melee with its bow in hand.
* One arrow a shot (T4): a bow's shot takes its arrow at the release, a crossbow's when its charge completes (it fires
  on that tick). What a shot costs is vanilla's rule for any shooter (`ProjectileWeaponItem.useAmmo`:
  `EnchantmentHelper.processAmmoUse`, NeoForge's `ArrowItem.isInfinite`), so Infinity spares plain arrows only
  (`minecraft:arrow`; a tipped arrow, even one with no effect, costs one). A crossbow already loaded (stored charged)
  fires its load first, at once, taking nothing from the backpack; a load it would not shoot at its target stays in the
  crossbow and, since the review of 2026-12-03, blocks it, as a player's crossbow cannot be charged over its load: no
  shot goes over it, and the crossbowman draws its sidearm. A shot that used an arrow is `ALLOWED` (anyone may pick
  it up,
  as a player's shot); a free shot (Infinity, a hero's kit arrow) is `CREATIVE_ONLY`, as vanilla marks it. The faction
  counts the arrows taken (`arrowStats` fired) and each time an archer's shot takes its last arrow (ran dry).
* Pickup by touch (T5): every faction NPC (workers, soldiers, heroes), every **10** ticks from its own tick (not its
  job, which a fight pauses), takes each arrow in its box grown by **1 x 0.5 x 1** (riding: its and its mount's boxes
  grown by 1 x 0 x 1), a player's touch box, that is in the ground (or has no physics), done shaking and `ALLOWED`,
  by vanilla's rule for a survival player (`AbstractArrow.playerTouch`; the access transformer opens
  `AbstractArrow.inGround`). It gets the arrow it was (a tipped arrow keeps its potion), into its backpack, when it
  fits there; with no room the arrow stays. A skeleton's arrow (`DISALLOWED`) and a free shot (`CREATIVE_ONLY`) stay;
  a thrown trident is no arrow and stays (vanilla lets only its thrower take it). Soldiers keep what they pick up up
  to their quiver; anything above it, and a worker's, goes to the storehouse at the next unload. The faction counts
  them (`arrowStats` picked up).
* The sweep after a fight (T6): a soldier on patrol (any soldier role; the first thing its patrol does) that shot or
  landed a blow within the last **1200** ticks (vanilla's lifetime of an arrow in the ground; a reload forgets the
  fight), with no enemy it can see nearer than **24** (`Pursuit.WATCH`; any monster, another faction's NPC or an
  enemy player its senses reach, one it has given up on included), not raiding, with room in its backpack for an
  arrow, and at night standing inside its walls, looks every **10** ticks for an arrow to fetch: one anyone may pick
  up, lying in the ground within **12** blocks of where it stands and in its line of sight (as it sees an enemy: an
  arrow behind a wall is not known to it; at night only those inside its walls). Its sweep begins once it sees one
  (its last shots may still be flying when the fight ends) and keeps to the arrows within 12 blocks of where it
  began, the nearest first, walking to within **1.0** block of each; its touch picks each up. It gives up on an arrow
  it has walked toward for **200** ticks or that is still there **20** ticks after it arrived beside it, and stops
  after **600** ticks, at once when an enemy comes into sight, when the window closes, when its backpack has no room
  for an arrow, or when it sees none left. One sweep a fight: once a sweep has begun (or the window has closed) the
  fight is done, and only its next shot or blow brings another. A fight that pauses its job ends the sweep, and so
  does a reload. Raiders and workers only touch.

## Golden apples
* Soldiers take one golden apple from storage when one is stored. Any NPC carrying one eats it when its health
  drops below 40% while it has a target: 32 ticks of eating (as a player), then the apple's vanilla effects
  (Regeneration II 5 s, Absorption 2 min); 10 s before another. The blacksmith crafts one (8 gold ingots + 1
  apple) while fewer than one per two soldiers are stored.

## War (config `war`)
* Scouts: range 160 (+Pathfinder), at least 96 blocks out, 4 sectors per expedition, overdue after 24000 ticks
  (`scoutOverdueTicks`: it turns home at half of it; its faction expects it back by its departure plus this, then
  `campaign.missingGraceTicks`; a recon trip has its own plan, `Whereabouts.reconPlan`). A base whose only scout the
  roll call reports missing gets a follow-up scout (by either trip's plan; before focused reconnaissance, by its
  departure plus `scoutOverdueTicks`).
  When every sector in range is explored and no living rival settlement is known, the faction's range grows by 64
  (saved, up to the far edge of the map); otherwise the explored sectors are forgotten and scouted again.
* A scout's recon trip (PROPOSED, `docs/design/recon.md` 3.5 and 3.8, `ScoutJob`, `ReconRules`): the order taken at home
  (the station or the storehouse; the urgent one first); 22 dirt kept through every unloading (`ReconRules.BLOCKS`,
  coarse dirt tops it up), fetched from the storehouse, else dug once a trip within the base's home area (the first
  search round a point 12 outside the walls toward the target, then over the whole home area; ended by 2 searches
  without ground or 2400 ticks: `ScoutJob.MAX_DIG_SEARCHES`, `DIG_GIVE_UP_TICKS`), a lair needing none; a climb that
  runs out of blocks below the cap with no good look gives its order back once (no side tried, no failure: recon.md 3.8),
  a later one on the same order counting as any trip; at most 2 sides
  a trip (`ReconRules.SIDES`), round by the standoff's corners there and, when it is done, back to the side facing home
  before it walks home; each leg may take three times the plan's pace for its length and 400 ticks (`ScoutJob.legDone`);
  at most 6 columns of a side tried
  (`ScoutJob.MAX_COLUMNS`); a look from the ground and after each block from 4 up, good with 8 of the 25 points and the
  middle; it stops 2 blocks above the first good look (`CLIMB_PAST`), at 20 at most (`PILLAR_MAX`); a watch of 1200
  ticks, a sample every 40 (`ScoutJob.SAMPLE_TICKS`), good past 600 when cut short; it holds still on top while an enemy
  soldier, hero or player is in sight within 16 (`THREAT_RANGE`), for at most 1200 ticks after the watch
  (`HOLD_MAX_TICKS`); a hit or a broken pillar block brings it down at once. A lair: the gap axes, from the ground.
  The trip's plan is `Whereabouts.reconPlan`; it turns home in time to be back by it. A second scout is wanted for an
  order untaken for 6000 ticks while the base has one (`WAIT_TICKS`, `MAX_SCOUTS` 2).
* Recon orders (PROPOSED, `docs/design/recon.md` 2.1 and 2.4, `ReconOrders`, `ReconRules`; values from the code): the
  window opens **12000** ticks before the raid interval ends (`LEAD_TICKS`); a recon is fresh for **12000**
  (`FRESH_TICKS`, equal to the lead, so an answered order is fresh at the interval); at most **2** orders open a faction
  (`ORDERS_MAX`: one ordinary, one urgent), one a target; an order nobody takes is dropped after **12000**. An urgent
  order (after a strike: an enemy soldier seen at our walls, `FactionState.struckBy`) waits until the alarm has been
  quiet **600** ticks (`QUIET_TICKS`, the alarm's `NOTICE_MEMORY`), at most one per enemy faction per **interval / 4**
  (9000 at the default 36000), and only while a counter-attack could go (`ReconRules.counterWindow`: from a quarter of
  the interval after our last raid to the interval's end, past the first war's gate; never before the first raid). A
  blind, empty-handed or lost recon backs its target off **12000**, doubling with each failure in a row to **48000** at
  most (`RETRY_TICKS`, `RETRY_MAX_TICKS`); one trip counts once (a scout given up as lost that walks in with a blind
  report adds its sides, not a second failure). An order untaken for **6000** ticks
  (`WAIT_TICKS`) wants a second scout while the base has fewer than **2** (`MAX_SCOUTS`).
* A recon's vantage (PROPOSED, recon.md 3.3 to 3.7; `ReconRules`, `ReconVantage`): a settlement's band runs from the
  standoff **61** (`STANDOFF`, Chebyshev from the centre: no yard place within the guards' 48-block reach sees a pillar
  there) to the reach **72** (`SIGHT`; 96 with a spyglass, below), **8** blocks to either side of a side's axis
  (`LATERAL`); a lair's from **46** (`LAIR_STANDOFF`: the leash 10 + a zombie's follow range 35 + 1) to **64**
  (`LAIR_SIGHT`), its grid over the monsters' ground out to the leash **10** (`BaseWatch.LAIR_REACH`). The first look
  from **4** blocks up (`LOOK_FROM`). A sample's yard grid has **25** points (`POINTS`). The trip's plan allows
  **4800** ticks at the target (`VANTAGE_TICKS`: two sides, the walk round, a hold) beside its walks and the watch. A
  settlement's column may stand in water up to **2** blocks deep (PROPOSED `ReconVantage.WADE_MAX`, the owner's answer
  of 2026-11-26): the scout wades in and fills the water cells with its dirt as the pillar's first blocks (they count
  toward its 22 and the cap of 20), and takes them back on the way down; deeper water is no vantage.
* A scout's instrument (task R12, `docs/design/recon.md` 5.6 and 5.9; rows of `logic/campaign/ReconOptic`): the eyes
  reach **72** (`ReconRules.SIGHT`, the band 61 to 72), a vanilla spyglass (PROPOSED `ReconOptic.SPYGLASS`) **96**,
  so its band runs 61 to 96 and its samples are taken out to 96; the columns within 72 keep their order first, the
  deeper ones follow (`ReconRules.rank(found, eyes)`). A GameTest base's reach is its transient eyes' reach times
  96 / 72, rounded down. A scout keeps 1 spyglass through every unloading, takes one from the storehouse for a trip to
  a settlement when it carries none, holds it in its main hand from the climb's foot (its weapon in its backpack
  meanwhile) and puts it away as it starts down. Since the owner's answers of 2026-11-26 it **uses** it as a player
  does (vanilla's pose and sounds): raised for **20** ticks for each look of the climb (`ScoutJob.GLANCE_TICKS`,
  PROPOSED), kept raised all through the watch (raised again when vanilla's 1200-tick use runs out), lowered after the
  watch, when hit and as it comes down; a look reaches 96 only while the spyglass is raised to its eye at that moment
  (carried or held lowered: the eyes' 72). Planning still reads the carried spyglass (the band out to 96). A lair is
  watched with the eyes (band 46 to 64), spyglass or not.
  Each row has a share (both **0.5**, `Reserve.SHARE`) and a tech level (both **0**: the vanilla spyglass is never
  behind one; no faction has a tech level yet). The report's `optic` tag is "spyglass", or none for the eyes.
* Scouts and structures (PROPOSED): a village (village tag), pillager outpost or woodland mansion is reported once
  per trip when its built bounds (its pieces) come within 48 blocks (loaded chunks within 3 of the scout only);
  villages at their town centre, others at the middle of their bounds. Reports of one structure merge within 64
  blocks; a look that saw no traders keeps the traders seen before. Over the 160-report cap the oldest report that is
  not a structure is forgotten first. No exploration target, mine site, tree, fishing spot, forage leg or travel
  waypoint within 48 blocks (Chebyshev) of a known outpost or mansion (a travel detour stays on the campaign map).
* Scouts and monsters (PROPOSED): checked every 10 ticks; a monster counts within 6 blocks, or within its keep-away
  distance (12; creepers 16; skeletons, pillagers, witches and drowned holding a trident 18) when seen or hunting the
  scout (+4); a monster swimming (a drowned in a river beside the path) counts only within 6 or when hunting it. The scout runs at
  1.3x to a point 16/20/12 blocks out in one of 16 directions, clear of every monster (2 beyond its keep-away
  distance), passing none closer than 4, scored by clearance (up to 4 over the keep-away) + 8 x the target side + 1 x
  away from the group - 6 x reversing the last escape; firm dry ground in a loaded chunk, 8 inside the map edge, with
  a walking route (4 path searches at most). A monster within 6 counts only on about the scout's level (3 up or
  down) or in sight. A run lasts at most 160 ticks. It retreats home when under 40% health with monsters about,
  after 3 monster hits in one encounter, after 4 escapes in a row that did not shake them, after 10 escapes in one
  encounter, or after 40 escapes on one expedition (a typical trip needs well under 20); cornered with a monster within 3.5 blocks it fights back for 100 ticks while over half health. An
  encounter ends after 100 quiet ticks. Enemy soldiers: retreat home as before (2 threats, or 1 under 60% health).
* Raids: interval 36000 ticks, party at least 3 (see the war council above), 3 home defenders kept; assault takes 400 ticks at the target heart.
* What the war council knows of an enemy base (`docs/design/recon.md`, task R5; the owner's rule of 2026-11-25): only a
  focused recon a scout ordered to watch that base brought home. A recon is **good** with at least **8** of the **25**
  yard points and the middle in view over a watch of at least **600** ticks (`ReconRules.MIN_POINTS`,
  `MIN_WATCH_TICKS`; the planned watch **1200**) and **fresh** for **12000** ticks (`ReconRules.FRESH_TICKS`); a blind or
  stale recon, a passing look (which reports where a base is and that it stands, with no count; `BaseWatch.SIGHT` **64**),
  a raid party's look and the enemy soldiers seen falling at our walls (a strike, `FactionState.struckBy`) make no
  estimate. Estimate (`Intel.estimate`): the faces counted with no extrapolation, their mean power (1 when none was seen)
  and the heroes seen in that watch at full war power. Plan (`Reserve.plan`, PROPOSED `Reserve.SHARE` **0.5**,
  `SHARE_LAIR` **0**, `COUNTER_SHARE` **0**): the count plus a reserve, the larger of half again the count (rounded up;
  none at a lair or in a counter-attack) and the soldiers of that faction its people saw away from that base and did not
  see fall, the heroes the watch saw and every hero of that faction its people know of, assumed home, under the soldier
  backbone. Known heroes (the owner's answer of 2026-11-26; `Sightings.Known`, PROPOSED `Sightings.MAX_KNOWN` **64** a
  faction, the one learnt longest ago dropped first): every hero seen with a faction in a sighting or a recon, never aged
  out, the newest sighting deciding its faction; one seen to fall is out of the plan until `heroes.reviveSeconds`
  (**600** s, 12000 ticks, the standard time every faction knows) has passed since the fall, then assumed home again;
  the lines name it "NAME, known, assumed home". Sightings
  (task R11, `FactionState.sightings`, `campaign/EnemySightings`; PROPOSED `Sightings.MAX` **64** per faction, the
  oldest dropped first, newest per face; each counts **12000** ticks, `Sightings.FRESH_TICKS`, for the reserve (a hero's
  sighting is kept from its fall until 12000 after its expected return; the plan's heroes come from the known heroes
  above); a soldier seen to fall never):
  at home, an enemy soldier or hero inside a home area that the alarm noticed or that one of the **4** nearest members
  standing in a home area sees within `campaign.witnessRange` (**32**), each second with the alarm's sweep; by a scout
  outside its home area, one in its sight within **64** blocks outside the walls box (half + **8**) of every base of that
  faction it knows of, every 40 ticks, carried home and told at the station; by a recon scout on its watch, every hero
  of the target's faction it sees and that faction's soldiers in sight outside the sample's box; a fall at once where
  seen from home, carried by a scout away that saw it. A sighting counts for its faction's reported settlement nearest
  to where it was seen (a watch's, for the base watched); lairs have none. A raider sees a fall when the heart's place is in view within **48** blocks, and a
  party that broke the heart itself brings the ruins home with the raid's end (live check); ruins seen stay ruins (no base
  is rebuilt: a later look that misses the heart's place does not raise them again). Removed with task R5:
  `Intel.FORGET_TICKS` (48000), `SAME_VIEW` (0.1) and the lair's prior.
* Heroes in the war council (HEROES_V2 8.1, A1b): `soldierPower` is the average of the ordinary soldiers only (the
  faction's own; the operators' truth of its defence reads it); an enemy base's plan is its soldiers counted and its
  reserve x their power plus the war power of each hero its watch saw (the operators' truth, `FactionDirector.defencePower`: alive, at home, not
  on a raid; **half** under half health), the heroes counting at most **1.5x** the soldiers' power (the
  soldier backbone). A hero's war power is `2.25 x sqrt(maxHealth / 20) x (1.5 + level / 30) x war.heroPowerPercent /
  100` (`heroPowerPercent` **100**, 0-200; 0 counts a hero as one soldier by heads, as before). The target score reads
  the defence in soldier units. With no hero on either side every decision is the same as before.
* Hollow lairs: start with 5 monsters; the cap is `war.lairBaseCap` (**5**) plus **4** for each working nest, at most
  `war.lairMaxCap` (**12**): 5, 9, then 12 (lair_energy T4, 2026-12-03; with `war.lairEnergy` false it grows +1 per day
  up to 12, as before); raid every 30000 ticks on the nearest standing settlement the lair senses (an exception kept:
  the Hollow senses settlements in its territory): one whose centre lies within its detection range, **96** blocks plus
  **5** for each standing bone block of its watch spire's column, at most **256**, measured horizontally from the lair's
  centre (lair_energy T5, 2026-12-03; with `war.lairEnergy` false within **300** blocks in 3D, as before). A missing
  monster is **bought** with the
  lair's energy (below; `war.lairEnergy`, default true): on one director period in four (every **400** ticks) while the
  lair is under its cap, of the kind that keeps its mix, paid at its cost once it is in the world; it comes out of the
  first spawn point with a free cell, each working nest's inside (two nests take turns) and then the hall's; none while
  the lair cannot pay, every spawn point holds a block, a fluid or someone in it or the cell above it, or the world is
  peaceful (lair_energy T2 and T4, 2026-12-03). The five starting monsters are free (zombie, skeleton, zombie, skeleton,
  zombie). With `war.lairEnergy` false a missing monster is replaced for free (60% zombies) at the hall, as before. A lair monster
  that falls within **28** blocks of its lair (PROPOSED `LairRules.GROUND`, read by `FactionDirector.LAIR_GROUND`) is
  missed at once; one that falls further off after **6000** ticks away (knowledge review of 2026-11-19).
* The Hollow's energy (`docs/design/lair_energy.md`; built on 2026-12-03 in tasks T1 to T8: the pure rules in T1; the
  pulse, the kill energy and the paid spawns in T2; the growth engine in T3; nests in a campaign in T4; the watch spire
  and its sense in T5; the full choice, the threat and the raid party by kind in T6; what a look tells of the buildings
  in T7; the docs in T8. The owner accepted the design's three defaults on 2026-11-26: the spire's sense, buildings
  that grow like sculk, no outposts. The numbers below stay PROPOSED until the live check, task T9, with the combined
  round). In `LairRules` unless named:
  energy **0** to **300**; a pulse every **400** ticks gives **1** by day and **3** at night (13000 to 23000), **110** a
  day; **+10** for a person's death (a faction NPC, a hero or a player) on the lair's ground, whoever killed them, or
  away when its own living monster killed them, by blow or arrow (carried by that monster and given once it is back
  on the ground; lost if it dies first); nothing for a generic kill (a faction's fall, `/kill`). Costs: zombie **12**,
  skeleton **16**, a building block **2**; once a settlement is sensed, growth
  keeps **16** in reserve; below **4** monsters in all (at home and away) the lair rebuilds its garrison first. The cap: the base (**5**)
  plus **4** for each working nest (at most **2**, a nest working from **48** of its **53** blocks), held to the max
  (**12**). The sense: **96** blocks plus **5** per block of the spire's column (**32** blocks), at most **256**, by
  horizontal distance, edge included (`war.lairDetectBase`, `war.lairDetectMax`, read since T5; the range is read once
  a step, before anything grows, and both the choice and the raid use it). The spire grows on the hall's roof over the
  heart, begun the first time the lair grows it, with a root in each roof hole under its plinth (and in each roof cell
  under it broken later, read again every survey, so the lair regrows its own roof there). A block grows on or beside
  a block with a collision shape, or a cell of its own building that someone else's block holds (a torch or water in the
  column: the spire grows on past it); the crown's lantern needs a block's top under it; a cell above the build limit
  is no part of the plan (a spire on a high heart is complete without it). New
  monsters keep the mix at **7** zombies to **5** skeletons; a raid takes max(2, half) of them, by kind (each next
  raider of the kind furthest above its share of the lair's mix at the launch, ties to the zombie, so those left at home
  keep it; with `war.lairEnergy` false the first in the roll call's order, as before). A threat holds growth back for
  **600** ticks, the 600th included (`THREAT_TICKS`): the lair is threatened when one of its monsters, on its ground and
  not on a raid, targets a person on the ground (a faction NPC or hero, or a player in survival or adventure mode) or
  was last hurt by one, read once a director period; or when one of its monsters dies on its ground (not by a generic
  kill). The spire has **54** blocks (`LairPlans`: plinth 9, column 32, ribs 12, crown 1); a nest
  **53** (walls 26, roof 25, cobwebs 2). Nests stand in the four quadrants of the **28**-block ground, every cell at
  least **12** from both axes (`QUADRANT_MIN`, 34 possible places a quadrant), on ground with a spread of at most **2**
  and within **6** of the hall's floor, farther along x or z than the largest workplace radius plus **8** from any
  settlement's centre (**72** with the defaults, so 73 is the nearest), more than **8** from any standing base's
  workplace origin, outside every other base's land plus **8** (`LairSites.LAND_MARGIN`) and in no base's plan, on the
  map (margin **8**), with every cell from the ground to the nest's roof open and no fluid on the ground, and a way out:
  from the spawn cell through the inside and a mouth column to the cell beyond it on the nest's floor, each **2** high
  with nothing a monster collides with and no lava, and ground (or water) at most **3** below beyond the mouth
  (`MOUTH_DROP`, PROPOSED; a step up out of the mouth is no way: the nest's roof is over it); the site with
  the least spread, then the nearest the centre. The search reads one quadrant per director period (north-east,
  south-east, south-west, north-west, skipping one with a nest); a quadrant with no site waits **24000** ticks.
  The lair's choice each director period (`LairPolicy.decide`, since task T6), the first rule that applies: threatened
  and under its cap, buy a monster ("defend"; while it waits for one, only the seeking spire may grow); under **4**
  monsters in all, at home and away (`MIN_HOME`), buy one ("rebuild the garrison"); repair a finished building that lost blocks (the spire first
  while it senses no settlement, else the nests first; "repair"); while it senses no settlement, grow the spire ("seek",
  spending everything); under its cap, buy a monster ("muster"); grow a nest, the begun one first, else a new one at the
  site found ("brood"); grow the spire on ("watch farther"); else save. A rule that cannot act this period gives way,
  one that cannot pay (or a purchase off its spawn tick) waits and nothing below it runs, so a lair under its cap grows
  no nest and no spire beyond seeking; except a repair that cannot pay, which gives way to a muster that can act and pay
  this period, so a player who breaks a spire block every period cannot hold the lair from ever mustering. A bought
  monster comes out of a working nest only while it has a way out (read each period, as for a site); a nest with none
  is passed over for the hall's spawn point. Growth by the repair, brood and watch rules keeps the reserve once a settlement
  is sensed. The server log tells each change of the reason, at most one line a lair every **1200** ticks
  (`LairPolicy.LOG_EVERY`): "Hollow lair 5: brood (nest NE 14/53, energy 42)"; nothing is said in chat. A look at a
  lair (a passing look, or a recon's samples, the most any one saw) adds the buildings in sight to the report's text
  (task T7): one ray to the spire's highest standing block and one to each nest's roof centre, each seen when it is
  clear or ends on that building's own block; the spire's height above the roof is told exact under **5** and to the
  nearest **5** above, halves up (`SEEN_HEIGHT_STEP`): "The Hollow lair seen, a spire about 20 high, 1 nest". Text
  only: it never makes a lair seen, and no council reads it. A lair
  under the
  energy rules force-loads its whole ground, the chunks of the square **±28** round its centre (16 to 25 chunks,
  ticking), so a monster out of a nest walks with no player near; with `war.lairEnergy` false only its hall's box. A
  new campaign releases the old bases' chunks before it forgets them, and on load the mod drops any block ticket of its
  own whose owner is no standing base's heart (tickets are saved with the world).
  Growth (`LairGrowth`, T3): a step grows at most **one** vanilla block, the first in plan order that is missing (air
  or a replaceable cell with no fluid) and can grow now: loaded, with nobody standing in it (a cobweb's whole cell) and
  resting on or beside a block with a collision shape (or a cell of its own building that someone else's block holds),
  and its block able to stand there; it is paid **2** once placed, with 6 soul particles and sculk's
  spreading sound. A cell held by someone else's block is skipped and not missing; a broken block grows back in its
  own place; nothing grows with `war.lairEnergy` false, at a fallen lair or once the Hollow has fallen. A building's
  plan is the lair's plan, as a settlement's is: workers, fighters and stuck NPCs leave its cells alone, and from the
  lair's first building no worker digs within its walls box plus 2 from **16** below its floor, no fighter breaks its
  floor or the rock under it, and no stuck NPC digs out through its box; an explosion queues no repair at a lair. At
  the lair's fall its buildings stay as ruins anyone may mine.
* The base alarm: an intruder inside the walls box is handed to the guards only when one of the four nearest of the
  base's people within **24** blocks sees it, one stands within **3** blocks of it (PROPOSED `FactionDirector.HEARD`),
  one within 24 was hurt by it in the last **100** ticks (PROPOSED `HURT_MEMORY`), or it is within **4.5** blocks of the
  heart (`HEART_HEARD`: a raider strikes the heart from 4); once noticed it stays raised for **600** ticks (PROPOSED
  `NOTICE_MEMORY`).
* Damage: zombies, skeletons and variants deal ×0.5 to NPCs; with `survival.hunger` off, NPCs regenerate 1 HP per 4 s once 10 s have passed since they were last hurt; with it on (the default) they heal only through the food bar (see Hunger).
* Victory rule (proposed): a base falls when its **Faction Heart** is destroyed; a faction with no standing bases is eliminated; the last faction standing (The Hollow included) wins. The reporting station is not the defeat core.

## Heroes (config `heroes`, `boss`; `HeroSize`, `HeroManager`, `HeroIdentity`, `HeroLoadout`, `HeroSpeech`, `HeroClips`, `FaceRules`, `HeroLod`) — in development
Only the test model ships so far (its definition is `data/factionclash/heroes/test_rig.json`); an operator gives a hero to
a faction with `/fc admin hero give`.
* Definition (`HeroLoadout`, A1b): the stats of the hero's file with growth (v1 5.1-5.3) and **boss health at all times,
  whoever and however many it fights** (one mode): `MAX_HEALTH` base = the v1 health, one `factionclash:boss_health`
  modifier (`ADD_MULTIPLIED_TOTAL`) = `health_scale / 100 x role factor - 1`; `health_scale` by rarity **250 / 300 /
  350 / 400** (common to legendary; a leader +50 once leaders exist), times `boss.healthScale` **100%** (25-300);
  role factor vanguard **1.0**, striker **1.2**, skirmisher, support and controller **1.25**, marksman and summoner
  **1.3**. The test rig (a common striker) has 28 x 2.5 x 1.2 = **84** health at level 1. `stats.attack` and
  `stats.armor` are added like the Might and Toughness affixes, `stats.speed` multiplies the walking speed,
  `knockback_resistance` / 100 is its knock-back resistance (heroes only; ordinary NPCs keep a player's). A change of
  maximum (a level, a reload) keeps the share of health. A hero whose definition is broken or gone is **dormant**:
  20 health, nothing added, the neutral model, `(dormant)` on its name tag.
* Hitbox (`HeroSize`): the model's height, `height_px x render_scale x scale / 16` blocks (rig v3 at render scale 0.56:
  adult 1.82, teen 1.58, chibi 1.23), eyes at `(head_y + 3) x render_scale x scale / 16`; width 0.6 x scale. At least
  **1.2 blocks** (PROPOSED; an 85% chibi would be 1.04) and at most **1.98** (a 110% adult would be 2.00; the eyes drop
  in proportion), so every hero walks through a 2-high doorway; the model itself draws at its full scale. The culling
  box is 1.5 blocks larger all round (wings, tails, long weapons).
* Role: a guard hero (`duty: guard`, the default) counts as one soldier of the role its basic attack and weapon fit
  (bow archer, crossbow crossbowman; melee with an axe or a mace, or an axe, hammer or scythe style, axe fighter; every
  other melee, trident and thrown hero swordsman) for recruitment needs and the garrison by heads, but the raid party's
  soldier sort never picks it. A hero with a worker duty (A4) takes that worker's role instead: it counts as that worker
  for its base's needs and does that job between fights. It is never retrained. Between its moves (A3, below) it
  fights with its style's basic attacks whatever its duty; a thrown hero throws instead (`HeroThrowGoal`).
* Kit: the `gear` of its file (names and enchantments included), bound to the hero: never dropped, never deposited,
  gone when better storehouse gear of the same kind replaces it, given again on its return. A **fists**-style hero
  holds no weapon: the stone sword the checker adds to a melee kit with none is left out, and it never fetches or
  takes a weapon (a thrown hero holds nothing either and throws its projectile, A3). A hero takes a storehouse shield only when its kit
  has one; a hero holding a kit weapon of another kind than its role's tool (a mace) keeps it. Bow and crossbow heroes
  carry the one never-used-up kit arrow (the owner's answer of 2026-11-26; the one-arrow slot holds nothing else since
  `docs/design/arrows.md` task T3), and their shots cannot be picked up (`CREATIVE_ONLY`, with no kit mark on the
  arrow, since task T4); a crossbow hero's bolt still weighs as one bolt (30) on a hero in the air, not as a
  multishot's free side bolt (15). A dormant hero gets its role's basic weapon as a plain soldier.
* Name tag: `★ Name · title` in the hero's colour (its file's `color`, else its faction's), `[Fighting 80%]` while it
  has a target (its energy; `heroes.showEnergy`), `(dormant)`. Energy: see "Hero ability core" below; 0-100, saved,
  0 after a revival.
* Lines (`HeroSpeech`, v1 23): one line per hero per `heroes.dialogueCooldownSeconds` **20** (5-300); `summoned`,
  `fallen`, `revived` and `ultimate` always; greetings **5 s** apart, `idle` at most every **15 min**. Chances:
  `fight_start` **50%**, `kill` **30%**, `skill` 25%, others always. Heard by: nearby players within
  `heroes.dialogueRadius` **32** (8-128), the faction (summoned, fallen, revived, level-up, raid and base news) or the
  player greeted; `heroes.dialogue` `local` / `faction` / `off`. In chat as `<★ Name> line` and, with
  `heroes.speechBubbles`, in a text display **0.75** blocks above the head for **3 s** while the face talks. Events
  (PROPOSED where v1 is silent): a fight starts when it takes a target after **10 s** without one; it is won after
  **5 s** with no target and no hostile within **16** blocks; low health under **30%**, said again only after it has
  been back above **50%**; `idle` at its base with a faction player within **12** blocks; `ally_fallen` for a member of
  its side within **24** (not for one dying with its faction at its fall). Events a file has no line for use short
  generic lines (`heroes.defaultLines`).
* Death: `heroes.reviveSeconds` **600** (30-3600) later the hero returns at its home base's spawn point (or its
  faction's first standing base), at full health with its kit, level, experience and traits, as a new entity; a faction
  with no standing base loses it (released). Its own `revival` block sets its delay instead (30-3600 s) and where it
  rises (`home`, `where_it_fell`, `nearest_base`; `at: night` waits for nightfall); the faction's best `revival_rite`
  talent (any of its heroes; tier by the holder's level: I from 1, II from 10, III from 20) shortens it by **20 / 30 /
  40%**; never under `heroes.minReviveSeconds` **30** (30-3600; it can only be raised). A hero the director finds missing (gone from a loaded area for 2400
  ticks) counts as fallen. One living entity per hero id: any other copy is discarded when it joins the level
  (spawned or loaded with a chunk), and so is a dead or dying copy (saved within the second after its fall).
* Animation (`HeroClips`, client): standing below a ground speed of **0.015** blocks/tick, running from **0.245**
  (PROPOSED: between an NPC's walk, 0.216, and its sprint, 0.28); a run keeps running down to **0.20**
  (`RUN_TO_WALK`, PROPOSED) and a change between walk and run shows only after the new pace has held **6** ticks
  (`PACE_HOLD`, PROPOSED; starting and stopping show at once), because NPCs travel at about 0.24-0.26 and the clip
  otherwise flipped between walk and run several times a second. `move.walk` plays at ground speed / **0.11** and
  `move.run` at ground speed / **0.20** (PROPOSED, by eye: about 2x for a walking NPC, 1.4x for a sprint), clamped to
  **0.6-2.2** in steps of 0.1, changed only by **0.3** or more. Falling: off the ground and dropping faster than
  **0.25** blocks/tick. Controller blends **4 / 2 / 6** ticks (base, action, secondary; the timing files' own).
  A move of more than **3** blocks across the ground in one tick is a teleport and is left out of the ground speed
  (`HeroClips.TELEPORT_STEP`). Form-scaled keys (`FormScale`): `v.fc_dhip` = the model's hip height minus **18.25** px.
* Face (`FaceRules`, `BlinkSchedule`, `FaceClock`): blinks every **2.5-6 s** (nervous 1.5-3.5, calm 4-7, sleepy 3-5;
  from the hero's visual file), half/closed/half **1/2/1** ticks (sleepy 2/4/2), **15%** double blinks two open ticks
  apart, none during a wind-up or channel and an overdue blink **6** ticks after it; talking beats of **2-3** ticks
  (one step in five skipped); a mood change holds **10** ticks; the face freezes beyond **16** blocks.
* Mood and weapon (`MoodRules`, server): forced > hurt (vanilla's **10**-tick hurt time) > asleep > wind-up focus >
  fighting (determined) > below **30%** health (tired) > calm. The weapon is drawn while the hero has a target and
  **100** ticks after its last blow.
* Level of detail (`HeroLod`): `fine_` bones within **20** blocks, the face within **16**, the secondary controller and
  the chain sway within **32**, locator tracking within **24**, each with a **1**-block band.
* Procedural touches (client): head look pitch **+-60**, yaw **+-80** degrees; hit flinch **7** degrees on the chest;
  ears back **25** and out **15** while hurt or angry; chain sway at most **25** degrees (`Sway`: 0.8 + 3.5 x stiffness
  Hz, damping ratio 0.8 x damping).

## Hero ability core (config `heroes`; `HeroCombat`, `HeroEffects`, `HeroDamage`, `HeroStatus`, `MovePlan`, `UseLedger`, `StatusBook`, `FormGeometry`, `EffectRouting`) — A3
The same numbers against every target, player or NPC (HEROES_V2 6.15). Numbers marked v1 are HERO_FORMAT.md's; the
others are PROPOSED.
* Config: `heroes.powerScale` **100%** (25-200) multiplies every amount of every move (damage, damage over time,
  heals, shields) and the slot caps with them; `heroes.maxHit` **40** (10-100): one hit of a hero's move or throw deals
  at most this, whoever it lands on (v1 6.3; the 12% cap on a hero as the target is A6's); `heroes.maxDotPerSecond`
  **6** (1-20): one hero's damage over time on one target per second.
* Damage (v1 6.3): `raw` = the Amount at hit time (the hero's attack power, its health and armour, the target's health,
  missing health and marks; `target_max_health_percent` at most **2%** on a boss or hero) x ability power at its level
  (v1 5.3) x `powerScale`; then x the four factors clamped to **0-2** (the attacker's `damage_dealt`, the element, a
  hero target's resistance, the target's `damage_taken`), at most `maxHit`, with the element's damage type
  `factionclash:hero_<element>` (no difficulty scaling; fire is fire for Fire Protection and fire-immune mobs, arcane
  ignores armour, a DoT neither knocks back nor is blocked by a shield). Elements (v1 6.1): venom does nothing to
  undead, frost nothing to freeze-immune mobs, radiant **x1.3** on undead. Vanilla damage on a hero target is turned by
  its resistance to the element it maps to (fire, freezing, lightning, wither, magic; any blow from an entity is
  physical). A hero hit clears and then restores the target's hurt cooldown, so it never swallows a sword blow.
* Slot caps per use and receiver (v1 16.1, HEROES_V2 6.14 rule 3): what one use (all its hits, pulses and projectiles)
  lands on one receiver is held to the slot's cap x ability power x `powerScale` / 100 x **1.5** (gear and buffs, v1
  6.2) x **1.5** for a zone that pulses more than once or **1.25** for a combo (6.5); damage as `raw`, damage over time
  as one application's total, heals and shields as points restored.
* Energy (v1 14), each gain x the ultimate's `charge_rate` x (1 + the `energy_gain` stat): a landed basic hit **5**
  (melee blow, thrown projectile or the hero's own arrow alike), a skill's use its `energy_gain` (**10** by default),
  **1** per 2 health lost (at most **8** a hit), a kill **10**, healing and shielding **1** per 2 points restored (at most
  **8** a use), an `energy` effect its amount. The ultimate needs **100** and spends all of it.
* Moves: the selector asks every **5** ticks while the hero fights and runs no move (the gap, charges, followups and
  reactions are F3's numbers, `MoveSelector`); a move runs its wind-up, active part and recovery (since A5 from its timing
  file at the hero's speed, below); a move whose target dies or moves more than **2** blocks past its range during the wind-up
  is called off with its charge kept; a stopped wind-up gives half the cooldown back (v1 10.3); no move lasts more than
  **30 s**. Cooldowns and charges are saved as game times; a saved recharge never waits longer than the move's
  cooldown now. `cooldown_cut` brings every running recharge sooner, never sooner than **half** the full cooldown
  after the last use. A smoke ring marks where a nova, zone or leap will land every **5** ticks of its wind-up.
* Forms (v1 10.1): melee and each combo strike reach **3.5** blocks to the target's box, plus the strike's splash
  radius; at most **16** receivers an area, nearest first; a volley's projectiles **10** degrees apart; a chain jumps
  every **3** ticks (0.15 s) to the nearest new enemy within its radius; a line stops at the first solid block; a dash
  pushes for **10** ticks (0.5 s), hits enemies within **1.5** blocks of its path once each, and stops at a wall or a
  drop; a leap is a physical arc to **1** block short of its target with **1** block of clearance over the rise, at most
  its range + 1, and hits on landing (or after **40** ticks in the air); no fall damage from the hero's own leap or hop. A zone warns with a ring for its delay (format 2 folds the
  delay into the wind-up) and pulses `1 + duration / interval` times; at most **2** zones a hero (a third ends the
  oldest). Projectiles fly **1.2** blocks a tick (arrow looks **1.6**, with gravity **0.03** and an archer's lead), are
  gone after **100** ticks or their range + 4 blocks, change no block and drop nothing.
* Effects (v1 13): knock-back of vanilla strength **0.4** (a plain blow's) per point of strength (knock-back resistance applies),
  a lift of at most **1** block, at full strength wherever it sends an enemy (HEROES_V2 6.17: into lava, fire, the
  void, off a cliff; about **2.07** blocks a point on flat ground, `FormGeometry.knockbackDistance`), cut to **0.5**
  toward lava or a drop of more than 3 blocks only for a push on the hero's own side (none in the slice); pull **2**
  blocks per point of strength, stopping **1.5** blocks from the hero, with a **0.3** hop; a shield holds at most
  **60%** of the receiver's maximum health, a stronger one replaces a weaker one, and it runs out on time; a `stat`
  or `effect` with no seconds lasts **8 s**; a stat's sum is held to its v1 13.3 range (attack, armour, speed
  and attack speed as a share of the total, knock-back resistance flat); damage over time once a second (**20** ticks)
  for its seconds, summed per hero and target; a freeze holds the receiver fully frozen; at most **32** statuses on one
  entity (the oldest goes); `cleanse` removes harmful potion effects, heroes' damage over time, marks an enemy put on
  it, harmful stat changes, fire and freezing.
* Thrown basic attack (v1 9): one throw every `interval` seconds within **14** blocks and in sight; backs away like an
  archer when an enemy comes closer than half its `keep_distance`; the throw deals its `amount` plus the hero's attack
  bonuses of its element.

## Hero control, passives, states, summons and behaviour (config `heroes`; `StatusBook`, `PassiveBook`, `TargetRules`, `SummonRules`, `HeroStatus`, `HeroPassives`, `HeroStates`, `HeroSummons`, `HeroTalents`, `HeroTargetGoal`) — A4
The same numbers against every receiver, player or NPC (HEROES_V2 6.15). v1 marks HERO_FORMAT.md's numbers; the
others are PROPOSED.
* Stun (v1 13.4, HEROES_V2 6.14-6.15): stops every receiver for its seconds (0.5-2): movement speed and jump strength
  **-100%** (`factionclash:stun`), a goal-based mob's or NPC's goals held by `StunnedGoal` (priority **0**), a player's
  attacks, item use, interactions, block breaking and placing cancelled, any stunned attacker's melee blow cancelled,
  no item use started; the camera turns and knock-back still moves it. After a stun nobody stuns it again until
  **3x** the stun's length from its start (immune for twice its length after it ends): at most 2 s stopped in any 6 s.
  At most **2 s** a skill, **3 s** an ultimate, **1 s** a passive or finisher per use and receiver, never on a basic hit
  (the slot caps, `UseLedger.Kind.STUN`). A move that stuns is at least heavy (F2). Vanilla bosses are immune. A
  cleanse ends a stun but not its immunity. A hero stunned in its wind-up loses the move with **half** its cooldown back.
* Taunt (v1 13.4, 6.15): 1-8 s; a goal-based mob or NPC targets the taunting hero at once and again every **16**
  ticks (within 48 blocks; a brain-based mob keeps its mind); every receiver, players included, deals **50%** to anyone
  but the taunting hero; the newest taunt replaces an older one; the hero glows for the taunt's seconds.
* Dispel (v1 13.4): the receiver's helpful potion effects (absorption included), helpful hero stat changes and hero
  shield go; harmful ones stay.
* Blindness or darkness on an NPC or a hero (6.15): its search and follow range and its bow's range are cut to **5**
  blocks for their seconds (a player sees as vanilla shows it).
* States (12.9, v1 18): entered by `empower` for its seconds (3-20), refreshed by entering again, replaced by another;
  stat bonuses **+-30%** held on the hero's own status book; `on_hit` effects share the basic attack's on-hit cap;
  `size` 100-**110%** (`generic.scale`, the hitbox never past 1.98); an aura every **10** ticks; its face held; with
  `skills_locked` only basic attacks and the ultimate; its own `moves` replace the move list (the ultimate stays); a
  move whose only effect enters the state it is in is not cast again. Saved with the hero.
* Passives (v1 17): fired by their triggers with their `chance`, internal cooldown (raised to the passive floor when
  read) and `once_per_fight`; `on_low_health` (default **35%**) re-arms **20** points above its value; `on_ally_*`
  reach allies within **12** blocks (`on_ally_ultimate` **24**); `on_ally_low_health` once per ally per **20 s**;
  `on_fight_start` after **10 s** without a target; `every` on its period while fighting; `always` stat bonuses held
  while their `if` holds, checked every **20** ticks; `bolt` and `shot` reach **16** blocks; `nova` **4** and `allies`
  **8** blocks by default. **The loop guard** (v1 17.3): damage from passives and summons never sets off `on_hit`,
  `on_crit` or `on_ally_attack`; a hero's moves are no "weapon or arrow" for `on_ally_attack`; a passive's effects never
  set off that passive; at most **8** firings a hero a second (the rest dropped with one warning).
* Summons (v1 13.5, 20): wolves (at most **3** a use), snow golems (**2**) and iron golems (**1**) for 10-60 s, beside the
  hero (within **2** blocks); at most **3** alive a hero (the oldest go), **1** iron golem (a new one replaces it), **12**
  a faction (fewer are called); they take the hero's target or the nearest enemy of its side within **16** blocks and
  follow it back beyond **16**; gone when their time is up, the hero dies or is gone (**100** ticks of grace after a
  chunk load) or **48** blocks away. No loot, no experience, never tamed, no snow trail. `heroes.summons` **true**.
* Target (v1 8): looked for every **2 s** (every **0.5 s** while it has none) within **12 / 20 / 28** blocks (cautious /
  steady / bold), in sight; protection first, then the focus; between two within half a block (or half a health point)
  the current target stays. Honour **60**+ lets an escaping hero go. No attack tokens: any number of heroes may take one
  target.
* Spacing (v1 5.2, 8): chase leash from its base **32 / 56 / 80** blocks (cautious / steady / bold), measured from its base
  when the fight begins within that distance of home and from where it began otherwise (a hero caught afield fights
  there; the combat engine's live check); a skirmisher steps
  **3** blocks back after each landed blow until **4** ticks before its next swing; a bow hero backs away inside **half**
  its keep distance; a melee hero with a keep distance (not a skirmisher) holds it while a move of its that reaches
  that far is ready (checked every **10** ticks) and backs away inside half of it; with nothing ready it closes in.
* Duty (v1 8, HEROES_V2 7.1): a worker-duty hero takes its duty's tool from the storehouse (its kit weapon goes to its
  backpack) and draws its kit weapon again within **5** ticks of having a target; it fights like a soldier, answers
  alarms (`callGuards` and the base defence take heroes of any duty) and never flees as workers do; only a woodcutter's
  pillar keeps it out of a fight.
* Base abilities read as talents (v1 21, HEROES_V2 7.2; tiers I/II/III at levels 1/10/20, `Talents`): at its home base
  (inside the walls or within **16** blocks, not on a raid), the strongest copy of each at a base counts: `aura` **1/2/3**
  extra stacks of one work affix for the listed roles (the affix's cap and job rule hold); `rally` recruits **10 / 15 /
  20%** cheaper in food; `drill` soldiers at the base **1/2/3** work XP every in-game hour (1000 ticks) by day; `mend`
  out of a fight, allies within **16** heal **5 / 7 / 10%** of their max health every **10 s**; `lookout` enemies it sees
  within **32 / 40 / 48** call its side's free fighters, with one faction line a minute. Rebuilt every **40** ticks.
* Combat XP (v1 22.1) x `heroes.xpRate` **100%** (0-500): a kill **10 + its max health / 2**, the ultimate **5**, healing
  or shielding another **1** per 5 points, each in-game day alive **40**, a won raid it survived **100**, a defence of
  its base that held **30**. Levels on the NPC curve (40 + 30n) grow its numbers by its growth profile.
* Telegraph poses (v1 10.5): a move's `look.pose` held through its wind-up (`swing` attack.1, `block` guard, a drawn
  bow, a spear or a crossbow attack.ranged, `horn` emote.cheer, `spyglass` emote.think); a stunned hero plays `stun`, a
  taunting one `taunt`, a hero entering a state its `state.<n>`.

## Hero move runner, format 2's forms and effects (`HeroCombat`, `MoveTiming`, `MovePlan`, `FormGeometry`, `StatusBook`, `HeroStatus`, `HeroDecoy`, `HeroMoveEvents`) — A5
The same numbers against every receiver, player or NPC (HEROES_V2 6.15). Numbers of HEROES_V2 6.4-6.6 and 6.9 are
marked; the others are PROPOSED. No new config.
* Timing (4.8): a move's wind-up, active part, recovery and hit ticks come from its clip in the hero's timing files
  (the `hit` markers are the hits), else from its own frames. Speed: x (1 + `attack_speed` / 100) x (1 + **10%** a Haste
  level) x (1 - **10%** a Mining Fatigue level) x (1 - **15%** a Slowness level), held to **0.5-2.0**, then held so the
  wind-up and the recovery never end under their class minimums (6.4: light **0.4 / 0.3 s**, heavy **0.8 / 0.8**, area
  **1.0 / 0.8**, ultimate **1.5 / 1.5**) and rounded down to one of `DATA_ACTION`'s **63** speed steps; each tick of the
  plan divided by it, rounded up.
* Interrupts: a stun or a stagger at any stage; a knock-back stronger than **0.5** (after knock-back resistance; a plain
  blow is 0.4, a sprinting one 0.5) in a wind-up, never through `super_armor` or an ultimate; a channelled move breaks
  after its `channel` share of max health (**15%** by default, 6.9) in its wind-up or active part and stands in a
  **2 s** recovery; **half** the cooldown back for a wind-up stopped by a stun, a stagger, a knock-back or an escape;
  the whole charge kept when the target dies or leaves reach (+**2** blocks) in a wind-up.
* Stagger hook (A6a completes it): no move for **2.5 s** (6.9), the `stagger` clip, `on_stagger`; the poise bar is the
  hero's `boss.poise`, emptied when a fight starts; a charge into a wall with `wall_stun` is **+40** (6.9).
* Charge: **5** blocks a second at 100% (`speed` 120-200%), so 10 blocks at 160% take **25** ticks; at most **80**
  ticks; enemies within **1.5** blocks of its path hit once; stops at a wall, a drop, water or lava.
* Wave: the front at `speed` blocks a second (6-12), one ring per `waves` every `interval`; hits a receiver on the ground
  within **0.75** blocks of the front (6.5) and **1.5** blocks of the ring's height, once a ring.
* Rain: impacts called evenly over its `duration`, each a point within its `radius` of where the target stands then,
  landing its `delay` later (0.75-1.0 s, never shortened by speed) on enemies within **1.5** blocks; a zone's caps (x1.5).
* Sweep: the line turns from **-arc/2** to **+arc/2** of the facing over its `duration` (scaled by speed), hits each
  enemy it passes once within its `range`, widened by its `width`; a block between stops it.
* Grab: held **1 s** (20 ticks, 6.14) at a hand **1** block ahead and **0.6** up, pulled at half the gap a tick, at most
  **0.8** blocks a tick; slips free beyond **4** blocks; thrown like a knock-back of its `throw` (0.4 a point) with a lift
  of up to its `up`, at full strength, toward the nearest lethal edge (then a harmful one) its throw lands in, trying
  ahead, 45, 90, 135 degrees each side and behind in that order (HEROES_V2 6.17, `EdgePlay.throwTry`), else straight
  ahead (also with `heroes.edgePlay` off); a miss: **1.2 s** of recovery.
* Counter: the stance is the wind-up; the first enemy melee blow (an arrow only with `ranged`) loses its `absorb` share
  (50-90%, **80** by default), the riposte answers **1** tick later within the skill's caps.
* Barrage: a shot every `interval` (0.15-0.6 s), re-aimed at fire time, the move's effects plus its `per_shot` list in
  turn.
* `guard_break` **2-5 s** (5 by default), only on a raised shield; `breaks_guard` **5 s** (the axe rule) unless the move
  has its own `guard_break`. `silence` **1-3 s** (heroes start no move). `tether` **2-6 s**, length **4-10** blocks, pulled
  back at **0.15-0.6** blocks a tick. `barrier` **2-8** hits for **3-15 s**. `poise` **10-60**. `call_guards` **1-4**
  soldiers within **32** blocks. `spawn_add` decoys: **1** health, **10 s**, a walk of **3-5** blocks, at most **3** a
  hero.

## Hero boss controller, part one (config `boss`; `HeroBoss`, `HeroBossEvents`, `HeroTelegraphs`, `BossRules`, `Decals`) — A6a
The same numbers against every attacker and receiver, player or NPC (HEROES_V2 6.15). Numbers of HEROES_V2 6.1-6.10 are
marked; the others are PROPOSED.
* The fight (6.1): an attacker is engaged **15 s** after its last blow, its target while it is one, within **32**
  blocks; at most **32** attackers remembered; the fight ends **10 s** after the last engaged enemy.
* Hurt cooldown (6.2): vanilla's **10**-tick window kept per attacking entity (an arrow's shooter included); every hit
  with no attacker shares one; a hero's own damage keeps v1's save-and-restore.
* Damage taken (6.9), added then halved by super armour: stagger **+25%**, recovery **+15%**, from behind (more than
  **120** degrees) in a recovery **+15%** (`recovery` and `back` weak points double theirs), an `iron`/`gold` weak point
  **+15%** from an iron/golden melee weapon, a transition's super armour **x0.5**.
* Per-hit cap (6.2): **12%** of max health a hit from any attacking entity (`boss.max_hit_share` 5-25); damage with no
  attacker uncapped, `/kill` and the void untouched.
* Poise (6.9): landed x the weapon's factor (sword **1.0**, axe **1.6**, mace **2.0**, trident **1.2**, arrow **0.6**,
  crossbow bolt **0.8**, anything else and a hero's move **1.0**) + the excess **1:1**; a hero's damage over time **0**;
  a parry **25** (a heavy or heavier move blocked by a shield up **5-11** ticks); the bar drains **15** a second after
  **3 s** without poise damage; `boss.poise` 50-200 (role default), **0** no bar.
* Stagger (6.9): **2.5 s** held (no walking, blow or move), **+25%** taken; the bar empties and its maximum grows **20%**
  for the rest of the fight; never in a transition, an ultimate's wind-up or a `super_armor` move (the bar fills to just
  short of full instead).
* Phases (6.7): a phase begins when the health share falls to its `at`; its transition (**0.8-2.0 s**, 1.0 by default)
  waits until no move runs and the hero is not staggered or stunned; shockwave radius **4**, strength **2** (enemies
  only, at full strength wherever it sends them, no damage); its stats held while the phase lasts, its state for the
  rest of the fight (**3600 s** or the re-arm).
* Reset (6.10): **30 s** out of a fight and unhurt, it heals **1%** of its base health a second; a phase re-arms **10%**
  above its start (checked every second out of a fight).
* Decals (6.4): sent only to players within **32** blocks; light moves draw none; grow over the wind-up (a rain impact's
  over its delay); at most **12** pieces a hero (a disc counts **2**); a decal whose clear never came is dropped **40**
  ticks after its wind-up. Config `[boss] telegraphDecals` (**true**): false sends none.

## Hero boss controller, part two (config `heroes`, `boss`; `HeroBoss`, `HeroEscape`, `HeroBossBars`, `HeroRewards`, `HeroEscapeGoal`, `BossRules`, `EscapeRules`) — A6b
The same numbers against every attacker and receiver, player or NPC (HEROES_V2 6.15). Numbers of HEROES_V2 6.8-6.13
and MOBILITY_AND_WORK 7.7 are marked; the others are PROPOSED.
* Reactions (6.8): the file's chance and cooldown, one roll per occurrence; an operator's `target-state` hook reads the
  target as blocking, drawing a bow or eating until cleared. Log line `[Heroes] reaction <id> <when> -> <move>`.
* Intro (6.13): the first fight against people (a player, a faction NPC, a hero) in an in-game day (the day of
  `dayTime`); its `intro` clip's length held to **1.0-1.5 s** (**1.25 s** without a clip); super armour (**x0.5** taken,
  no stagger) and held still; looked for during the fight's first **3 s** once the hero is free; the opening gap counts
  from its end.
* Enrage (6.10): after `boss.enrage.after` s of fighting (**180**, **240** leading; the file's **120-300**), or at once by
  a hard trigger (`ally_hero_died` within **32** blocks, `heart_attacked` inside its home's walls + **16**,
  `favoured_hurt` for a friendly-bond hero within **32**); **+15%** damage dealt, less when other bonuses would pass
  **+25%**; gap **x0.7**; poise maximum **x1.25**; the bar red; an angry face **3 s**; ends with the fight.
* Douse (6.9, `snowball`/`water`): at most once in **20 s**; a fire hero's state ends (a phase's state comes back when
  the douse ends), any other flinches **1 s** (its wind-up cut); **-10%** damage dealt for **5 s**. A thrown water
  bottle douses within **4** blocks; stepping into water, rain or a bubble column counts on its rising edge.
* Bell (6.9): rung within **8** blocks by anyone, a **1 s** stun, once in **30 s**. Light (6.9): a block of light
  **12**+ placed by an enemy within **4** blocks, **-10%** damage dealt for **10 s** (a new light renews it).
  `crit_above` (6.9): a falling critical from above its eyes staggers at once; `charge_wall`: its own charge into a wall
  staggers at once (through its own charge's armour). Neither staggers in a transition, the intro, an ultimate's wind-up
  or a `super_armor` move.
* Arena (6.12): ceiling and open sky sampled every **2 s** while fighting; a target no link reaches for **30 s** in a row
  is given up (a taunt, ignored as `Pursuit`'s give-up).
* The end of a fight (6.13): escape under `flee_at` (8-15%, see the hero file format) for an escaping kind, else the
  last-stand beat once a fight (its line, a determined face **3 s**, `on_last_stand`); read after every hit that lands
  and once a tick. The stand at home: inside its home's walls + **16** while the heart stands.
* Escape (MOBILITY_AND_WORK 7.7): config `[heroes] escape` (**true**), `escapeAwaySeconds` (**300**, 60-1200),
  `escapeCooldownSeconds` (**600**, 120-1800; the window outlives death and restarts in `HeroState.lastEscapeAt`).
  It runs at **1.3** times its walk, a waypoint at a time within **16** blocks, to its refuge's spawn point or, in the
  wild, to **72** blocks (**64** + **8**) from its enemies' middle; checks every **1 s**; cornered after **3 s** with no
  way (no path, or under **0.5** blocks moved in a second); over inside the refuge's walls or **10 s** with no pursuer
  within **48**; then it keeps away from those it fled for its away time and until above **50%** health, and in the wild
  keeps **64** blocks from the fight.
* Bar and title (6.13): to players within **32** blocks, at most **3** bars a player (nearest first), matched every
  **10** ticks; colour the nearest of vanilla's 7 to the hero's own; `fled`/`fallen` shown **3 s**; an ultimate darkens
  the screen **2 s**; the title once per hero per in-game day (fade **10/40/10** ticks). Config `[boss] bossBars`
  (**true**): false shows none.
* Rewards (6.13): only at a death, to the side of the last person that hurt it in its last **15 s** (the killing blow
  counts): XP orbs **7 x level**, at most **100**; the crest once per hero per winning side per in-game day; its non-kit
  gear as any NPC's. An escape drops nothing.

## Kill credit and the hero kill feed (config `heroes`; `logic/hero/KillCredit`, `combat/KillCredits`, `hero/HeroKillFeed`) — 2026-11-19
The same for every receiver and every pusher (HEROES_V2 6.17, `docs/design/breaching.md` 8.5).
* A death by terrain (a fall, a stalagmite, lava, fire, a magma block, the void, drowning, freezing, suffocation, a
  cactus, a berry bush) within **15 s** (`KillCredit.WINDOW_TICKS`, 300) of an enemy's push, throw, pull or blow is that
  enemy's kill, the newest one's; any other death with no attacker keeps vanilla's **5 s** (100 ticks). A push is written
  into the receiver's combat tracker as a hit of **0** at most once a second per pusher; the last attacker of a
  receiver that falls, burns or is in lava, the void or water is set again every **1 s**, up to the 15 s.
* `heroes.killFeed` (**true**): every death of a hero, whatever killed it (a hero, a player, an NPC, a monster or
  terrain), is told to all players in vanilla's words with the factions beside the names, while the game rule
  `showDeathMessages` is on; nothing else is told (a hero's kills of NPCs, monsters, animals and players give no line;
  a player's death is vanilla's own message). The owner's scope of 2026-11-19. `heroes.killFeedMonsters` is gone (an
  old config file's key is dropped when it loads). No faction's AI reads the feed.
* An exhausted flyer that lands out of a fight rests (`move.winded`) until its stamina is back at **50%**, at most
  **30 s** (`HeroMovement.WINDED_MAX_TICKS`); a target, a fight, an escape or a blow ends the rest at once.

## Terrain is a weapon, and the defence (config `heroes.edgePlay`, `war.waterLanding`; `logic/hero/EdgePlay`, `hero/HeroEdgePlay`, `combat/TerrainEdges`, `logic/combat/EdgeSafety`, `combat/EdgeSense`, `combat/LavaEscapeGoal`, `combat/TerrainSurvival`) — T1 and T3, 2026-11-19
The same for every receiver and every pusher (HEROES_V2 6.17, `docs/design/breaching.md` 8).
* How far a push carries on flat ground (`FormGeometry.knockbackDistance`): knockback 1 **2.07** blocks, 2 **4.14**
  (4.13 measured in game), 3 **6.2**, 3 against a vanguard's 30 resistance **4.3**.
* Edges (`EdgePlay`): **16** directions out to **8** blocks round the target, sampled every **2 s** (40 ticks) or when it
  moved **1.5** blocks from the ring's centre; lethal (value **1**): lava, the void, a drop whose fall damage after a
  push's **1**-block lift takes at least half the health left; harmful (value **0.5**): fire, a magma block or a lit
  campfire, powder snow (for one that freezes), cactus or a berry bush, a shorter drop past the safe fall, water for a
  hero with a `water` weak point. Lava and fire are nothing for a fire-proof receiver (fire-immune, `ember_stride`,
  Fire Resistance), drops for one with a soft landing (Slow Falling, a hero that glides or flies, no fall damage), for
  which the void is harmful. A push counts an edge it lands within **0.5** block of, not one it flies past.
* The pick: a push move (a knockback of **1** or more, a grab's throw, **2** when it names none, a pull) gets
  x(1 + the edge's value): **x2** at a lethal edge, **x1.5** at a harmful one.
* The walk round: a push away from the hero ready within **2 s** (40 ticks; the current phase, no ultimate) that the
  pick could start next (its `use_when` and state allow it, not the move just played unless repeatable); it stands
  **2-4** blocks from the target (the move's reach less 0.5) on a cell it stands on unhurt, its line to the target
  within **11.25** degrees of the edge's direction, or anywhere its push already lands in an edge as bad; within
  **1.5** blocks of that cell it steers straight at it (over cells it stands on unhurt); given up after **3 s** (60
  ticks), that target left alone **10 s** (200 ticks).
* Its own body: a hop of its own stops **0.5** block short of the first cell that would hurt it; a dash or a charge
  stops at fire or lava within its next tick's step + **0.6** unless fire-proof.
* A `where_it_fell` revival: the nearest safe cell within **16** blocks (rows 8 under to 4 over), no lava or fire beside
  it; at home after the void or with none.
* `heroes.edgePlay` (**true**): false stops the pick's factor, the walk round and the throw's aim; pushes stay full
  strength.
* The edge sense (`EdgeSafety`, `EdgeSense`): a lethal edge for an NPC or a hero is lava, fire, a magma block or a lit
  campfire (not for a fire-proof one), the void, or a drop of more than **4**; pushers are enemies within **8** blocks
  (at most **4** read, heroes first and then the nearest, read every **10** ticks while it has a target; a hero anywhere
  among them sets the reach); a cell is unsafe with a lethal edge within **6** blocks
  behind it on the line from a pusher when a hero is among them, else **4** (a wall stops it); a path costs **+4** per
  unsafe cell; an unsafe hold or cover spot is the last choice (**+2500** on its score); an archer tries **4** back-off
  spots for a safe one.
* The lava escape (`LavaEscapeGoal`, priority 0): the nearest cell it stands on out of the lava within **8** blocks
  (rows 1 under to 2 over), chosen again every **10** ticks; it keeps heading there **10** ticks after leaving the lava
  until it stands; out and still burning, water within **6** blocks for at most **2 s** (40 ticks).
* Fire Resistance (`TerrainSurvival`): drunk in lava, or after **3 s** (60 ticks) on fire with no water within **6**
  blocks; a **1.6 s** (32-tick) drink; the glass bottle back in its pack. Never while stunned (a stunned player uses no
  item): a drink under way is cut off, the potion kept.
* The water landing: `war.waterLanding` (**true**); a fall of more than **5** blocks toward a solid floor (looked for
  **64** blocks down), the bucket poured **2-3** blocks above it (sooner when the next tick would carry it past 3) and
  picked up once down (at most **100** ticks later); never over lava, water or the void, in the Nether, with Slow Falling
  or for a hero that glides or flies, nor while stunned (neither the pour nor the pick-up). The water poured and not yet
  picked up is saved with the NPC (`FcPoured`), so a save mid-fall leaves no source block behind.

## Explosive moves (config `heroes.explosiveBlocks`; `logic/hero/Blasts`, `hero/HeroBlasts`, `HeroCatalogue.EXPLOSIVE_*`) — T2, 2026-11-19
HEROES_V2 6.18, PROPOSED. A blast is terrain only: it hurts and pushes nobody; the move's own effects do the damage.
* `explosive.power` (vanilla's explosion power): **1-4**; a skill at most **2**, an ultimate at most **4**; a volley's,
  barrage's or rain's blasts **1** each (`EXPLOSIVE_SKILL_POWER`, `EXPLOSIVE_ULTIMATE_POWER`, `EXPLOSIVE_MANY_POWER`).
* Blasts a use: one per impact (a volley's projectiles, a barrage's shots, a rain's impacts, a bolt's or a nova's hits;
  one for a shot, a zone's first pulse, a leap's or a dive's landing), at most **6** (`EXPLOSIVE_MAX_BLASTS`), their
  powers adding up to at most **8** (`EXPLOSIVE_MAX_TOTAL`, two TNT; the power is lowered to fit).
* The class: at least **heavy** (a 0.8 s wind-up, its ground mark and sound).
* Reach (vanilla's strongest ray in the open): **1.73** blocks a power (`Blasts.REACH_PER_POWER` = 1.3 x 0.3 / 0.225):
  power 1 **1.73**, 2 **3.47**, 4 **6.93**; the wind-up's disc at each blast point is that wide (a rain impact's disc
  at least **1.5**).
* Blocks: vanilla's rules (blast resistance; obsidian 1200 and bedrock never; water and lava soak it up; TNT lit),
  drops by `mobExplosionDropDecay`, fire (a fire move only) only where blocks may break. `mobGriefing` false or
  `heroes.explosiveBlocks` (**true**) false: no block breaks, no TNT is lit, no fire; the damage is the same.
* Its own side: the pick never starts a blast whose reach plus spread (a rain's radius + **0.5**, a volley's fan, a
  leap's or a dive's **1.5**) from where it lands (the hero for a nova or a zone at the hero, else the target) touches the
  walls box or the planned buildings' box of a standing base of its faction, looked for within **24**
  blocks (`HeroBlasts.OWN_SIDE_LOOK`).

## Hero sounds (config `heroes`; `HeroSounds`, `HeroLocalSounds`, `HeroLoopSounds`, `SoundIndex`, `VoiceLine`) — S2
Presentation only: no number here changes a fight, and every cue plays whoever causes it (HEROES_V2 6.15). Values of
`SOUND.md` sections 6-8 are marked; the others are PROPOSED. Loudness and ranges per sound are in the index
(`assets/factionclash/sounds/hero_sfx.json`, written by `tools/sfxgen`).
* Config `[heroes]`: `soundVolume` (**1.0**, 0.0-1.0) multiplies every hero sound and cue, its steps and its voice;
  `voiceBlips` (**true**); `telegraphCues` (**true**; false keeps the hero's own wind-up sounds).
* The class cue (SOUND.md 7): starts `max(0, wind-up - round(hit_at x 20))` ticks into the wind-up; `hit_at` heavy
  **0.78 s**, area **1.0 s**, ultimate **1.5 s**, dive **0.85 s**; light and unblockable at the start. A 1.3 s heavy
  wind-up: the cue at tick **10**.
* Companions: at most **2** deep, each after its own delay (**0-10** ticks).
* Notifications: the players who see the hero's bar (**32** blocks, at most **3** bars); with `boss.bossBars` off, the
  players within **32** blocks.
* Poise crack: once per bar when it passes **75%** without breaking. A full bar: `poise.break`, then the dizzy stars
  **6** ticks later.
* Steps: vanilla's block step (**0.15** x the block's own volume) x the map's `steps.volume` (Natsuho **0.6**, Benika
  **1.2**, Tobimaru **0.4**...) x `soundVolume`.
* The voice (SOUND.md 6): one syllable every `rate` ticks (**2-3** in the slice), **1-4** syllables a word (vowel groups;
  a digit is one), **1** tick between words, a pause of **2** syllables at `, . ! ? ; :`, a random step of the hero's
  melody with its jitter (**0.04** in the slice), the question's last syllable **x1.12**, nothing after **3 s** (the
  bubble). The note-block fallback: the hero's v1 voice (instrument, pitch, rate; **harp**, **1.0**, **3** when none) at
  volume **0.5** with the melody **0 0 +2 +4 -3**.

## Hero review of A3-A6 and S2 (`HeroCombat`, `HeroBoss`, `HeroEffects`, `FactionNpc.regeneratesNaturally`)
* A hero's food bar never heals it: **no natural regeneration** for a hero with a definition (it still eats). Its health
  comes back only by the boss reset (**1%** of its base health a second, **30 s** out of a fight and unhurt), authored
  heals and drains, and potion effects. A dormant hero heals as a plain soldier.
* Poise: ignored during **any** stagger (no second stagger in a kneel); a new fight starts from an empty bar, except
  poise that landed in its last **2** ticks (`HeroCombat.FIGHT_OPENING_TICKS`: the blow or parry that opened the fight).
* A zone's damage goes through shields, for every receiver (SLICE_PLAN 3.4).
* `to: allies` in a nova, zone or leap: the area's own radius, or the effect's **own `radius`** when it gives one.
* A `self`, `ally` or `allies` move counts as landed for its followups once its active part has played.
* Measured (`sixteenHeroesFightWithinBudget`, 8 against 8 on the GameTest server): **0.06-0.10 ms** a hero tick for the
  whole entity, **0.008-0.013 ms** of it in the fight runtime (HEROES_V2 11's budget for a hero's own cost: 0.05 ms).
  The test fails above **1.0 ms** and **0.25 ms**.

## Hero mobility and work mastery (`MobilityRules`, `LeapSolver`, `FlightPlanner`, `HeroLinks`, `WallEntry`, `WorkMastery`) — pure rules (the mobility engine reads `MobilityRules` and `LeapSolver` since A10)
All PROPOSED (`docs/heroes-v2/MOBILITY_AND_WORK.md`); ordinary NPCs keep every number of today (no links, no
modifiers, 18 slots, 1 + Diligence).
* Power by level: `p(L) = 0.6 + 0.4 x (min(L, 20) - 1) / 19` (`mobility.levelPowerAtOne` **60**, 30-100;
  `mobility.fullPowerLevel` **20**, 10-30): 60% at level 1, 79% at 10, 100% from 20. A bonus over a worker's value
  scales as worker + p x (ceiling - worker), a reach a worker lacks as p x ceiling, a wait as ceiling / p; link sizes
  round down. Floors: a leaper jumps at least **1.8** blocks, a gap or hover gap is at least **2**.
* Full values (ceiling I / II / III): runner travel +10/15/20%, efficiency 0/0.5/1.0, travel hunger -20/35/50%,
  III sprint +40% for 3 s every 15 s; charger knockback +0.1/0.2/0.3 while travelling, safe fall 5/7/9, II-III
  charge +60% every 20/12 s; leaper jump 1.8/2.5/3.5 (strength 0.52/0.62/0.75), gaps 5/6/8, safe fall 6/10/16;
  acrobat air jumps 1/1/2 of 1.25 each, gaps 4/5/6, safe fall 8/16/none; climber 6/16/any; glider sink 3.0/2.4/2.0
  and forward 7/8/10 b/s for 10/15/20 s; flyer stamina 30/45/60 s, cruise 6/7/8, climb 2/3/4 b/s, take-off at
  30/25/20%, regain 2.0/2.5/3.0 a second after 1 s; hover 0.5/1.0/1.5 high over gaps of 2/3/4; swimmer x1.5/2.0/2.5.
* Jump heights in vanilla's air physics: strength 0.42 = **1.25** blocks, 0.52 = **1.84**, 0.62 = **2.52**, 0.75 =
  **3.54**; a leap lands within **0.15** of the cell centre (3 gap: 0.42, 0.52; 5: 0.50, 0.72; 6: 0.54, 0.82; 8: 0.63,
  1.00); a jump-up link is the jump (with air jumps) minus **0.3**, 1.5 to 3 blocks; at most **8** links a node.
* Flight: drain 1.0 a second powered, 0.5 cruising, 2.0 hovering, 0 gliding; x1.5 loaded, x1.5 fighting; head for a
  landing at **25%**, exhausted at 0 until **50%**; take-off 0.6 s, a 1.5-block push, **4** blocks of headroom over its
  footprint; reserve to the best landing seen **+25%**; cruise **6-10** blocks over the terrain, samples every **4**
  blocks and **2** to each side, one **24**-block waypoint (48 samples) at a time; a head bump for **10** ticks or under
  **1** block of progress in **2 s** ends a flight (dead for 10 minutes); fly a waypoint when the ground route is
  **1.5x** the line or the trip is over **40** blocks and flying is faster.
* Fights (any enemy): **8 s** a take-off (`mobility.bossAirSeconds`, 4-10), **6 s** on the ground (4 in phase 3), at
  most **40%** of any 30 s in the air; a raid's approach 10 s, 6 s; ceilings: travel and escape **24** above the
  ground (`mobility.travelAltitude`, 8-48), raid **10**, fight **6** above the ground or the highest engaged enemy.
* Walls (`WallEntry`): chosen **24** blocks from the walls after the muster; a goal ends after **60 s** without progress;
  a greedy raider (greed **65**) loots the storehouse first; a flyer's way out regains its take-off share within **20 s**.
  A defending hero is known to be home when the recon the raid was launched on saw one there (`FactionState.raidReconHeroes`,
  task R9), seen when it stands inside the walls in the raider's sight; a hunt for one nobody sees ends after **60 s**
  unseen from the goal's start inside (`WallEntry.HUNT_UNSEEN_TICKS`), the raider meanwhile looking across the yard.
* Escape: away **300 s** (`heroes.escapeAwaySeconds`), one in **600 s** (`heroes.escapeCooldownSeconds`), cornered
  after **3 s**, over at the refuge or **10 s** with no pursuer within **48**; in the wild at least **64** blocks from the
  fight; morale -4 at home (-6 everywhere for a leader) against -8 and -20 for a death.
* Work mastery at its duty (tier I / II / III at levels 1 / 10 / 20): work speed +15/25/35%, backpack 21/24/27, reach
  +0.5/1.0/1.5, wear -10/20/30%, hunger -10/15/20%, work XP +10/20/30%, guard alarm reach +8/12/16. Caps: work speed
  **2x**, an extra roll **75%** and only one, virtual levels within III with the tool's own (none with Silk Touch),
  wear **40%** and hunger **50%** of a worker's at least, **36** slots, prices **-40%**, furnaces **2x** vanilla, trips
  **+40%**; `work.outputCap` **3.0** (1.5-5.0). Specialties and Presence (tier IV) are the tables of
  MOBILITY_AND_WORK 11.1 and 11.2 (`WorkMastery`).
* The dive (format 2's ninth new form): range 4-12 (8), radius 1-3 (2), heavy, a landing decal, weight as a leap + 1,
  at least **1.0 s** of recovery on the ground.

## Hero mobility engine (config `heroes.mobility`; `HeroMovement`, `MovementRules`) — A10
All PROPOSED unless MOBILITY_AND_WORK gives the number; heroes only (workers and soldiers keep every vanilla value).
* Config `[heroes.mobility]`: `enabled` (**true**), `flight` (**true**), `levelPowerAtOne` (**60**, 30-100),
  `fullPowerLevel` (**20**, 10-30), `travelAltitude` (**24**, 8-48), `bossAirSeconds` (**8**, 4-10), `staminaPercent`
  (**100**, 50-200). A config change reaches a hero within **5 s** (100 ticks).
* Tells: a leap's crouch **0.3 s** (6 ticks), the take-off **0.6 s** and the landing **0.4 s** (their clips' lengths in the
  hero's timing files); downed **2 s** lying, no take-off for **12 s**.
* Leaps: `LeapSolver`'s impulse over the real blocks (a block's collision height), the take-off tick airborne (drag
  **0.91**); a heavy landing without the roll slows to **50%** for **10** ticks; a fall of **2** blocks plays a landing,
  of **4** a heavy one.
* Air jumps and wall kicks: an air jump's height (`p` x **1.25**); a wall kick pushes **0.4** away, never off the same
  face twice in a row; in a chimney it leans **0.15** a tick toward the side it kicks off next. The mantle: a ledge
  within **1** block of its hands (80% of its height); at the top of a climb (acrobat III, climber III) once the top
  **0.4** of its body is over the face.
* Climbing: a push of **0.12** into the face; vanilla's ladder **2.35 b/s** up, **3** down; let go on any hit or a
  knock-back of **0.5**; grip again after **10** ticks.
* Gliding: opened by itself falling faster than **0.2** a tick over a drop of **4+** blocks under its whole footprint;
  the forward speed blended **35%** a tick; ended by any projectile (no new glide before landing) or water.
* Flight: steering blended **35%** a tick toward cruise speed and climb rate (Slowness I halves the climb); descends at
  most **3 b/s** (or its climb rate), a landing at **4 b/s**; slows within **0.35 x** the distance, on its point within
  **0.3**; a backpack more than half full counts as loaded.
* Air poise (5.3): arrow and hero projectile **20**, bolt **30**, Multishot side bolt **15**, trident **40**, wind charge
  **35**, snowball and egg **10**, fishing hook **15**, a blow from at most **3** blocks below **25**, a falling blow **40**;
  only in the hero's own airtime. A downing: horizontal speed x**0.2**, +**30** poise, its fall one capped hit.
* Bursts: on **8** straight level path nodes with nobody within **2** blocks ahead; **3 s**; checked every **5** ticks.

## Hero navigation (`HeroNodeEvaluator`, `HeroGroundNavigation`, `HeroTravel`; links of `HeroLinks`) — A11
All PROPOSED; heroes only (a worker's and a soldier's navigation, path search, drops and chunk ticket are unchanged).
* Links: only where a worker's neighbour fails (a hole, a wall, a fluid), and a gap over a ditch **2** or more deep
  (`HeroLinks.DITCH_DEPTH`; a worker drops in and cannot climb out); at most **8** a node; never onto leaves or a block
  that hurts. Costs (MOBILITY_AND_WORK 3.2): jump-up **2 + rise**, gap **1 + width / 2**, drop **1 + drop / 4**, climb
  up or down **1.5** a block, chimney **2** a block, glide **1** per 2 blocks; x**3** inside a hostile base's walls box
  + **16** on a trip or an escape. A climb down only where the drop is deeper than **3** and its safe fall, within its
  climb height.
* Drops: vanilla's drop search goes down to its safe fall (`getMaxFallDistance`), at most **24** (`HeroEntity.MAX_DROP`;
  no fall damage) and never under **3**.
* Following: it stands within **0.25** of the start cell's centre (**0.4** at a glide's edge) before a link, gets there
  within **60** ticks (`APPROACH_TICKS`) or the link fails; a failed link is left out for **10 minutes** (12000 ticks,
  `DEAD_TICKS`; not when a blow or a downing ended it). A jump-up and a chimney start with the **0.3 s** crouch; after a
  climb or a jump-up it steps at most **10** ticks in until it stands **0.3** inside the top.
* The leap a search asks for: the level-ground answer kept per (columns, heights, limits), at most **4096** kept, flown
  once over the real blocks; the solver runs over them only when that arc does not land.
* Flight for a trip: chosen per waypoint by `FlightPlanner.mode` (no ground route or **1.5x** the line, or over **40**
  blocks and faster), never for a leg under **8** blocks with a ground route (`HeroTravel.MIN_FLIGHT`), with the stamina
  over **25%** to cover the leg at cruise, the sky over its footprint (no block over its head in its columns: a roof or
  a canopy makes it walk out first); out of a fight only. In the air: points reached within **2** blocks, a corner of
  the route round a hostile base within **3**; the forward probe every **4** ticks, **4** blocks ahead toward the point,
  climbs to **1** over what it finds; climbing more than **0.5**, it rises in place while anything stands in the way
  ahead up to that height, as far as it flies in **4** ticks and **1** block more (`HeroTravel.RISE_FIRST`); the landing
  chosen within **16** blocks of the destination, in rings out to **8**, at most **4** above or below it; a trip that
  stops calling for **20** ticks lands. After a flight that ended stuck or at the edge of loaded terrain: no flight for
  that trip for **200** ticks (`REFLIGHT_TICKS`), a stuck leg dead for **10 minutes**.
* Chunk ticket: **5x5** (radius 2) while a travel flight is under way, refreshed every **10** ticks; **3x3** otherwise.

## Hero fight mobility (`FightMobility`, `HeroFightMobility`, `HeroRaid`, `AirborneHeroTargetGoal`) — A12
All PROPOSED; the same against players and NPCs.
* Aerial windows: the take-off weighs **4** against the summed scores of the eligible moves when the kit's `aerial`
  block sets no weight; at most **3** light ranged moves a take-off (dives and rains any time); hovers **4** above and
  **4** off its target. Touch-and-go after a dive **10** ticks (0.5 s); a dive is the last when its window has no
  dive, air time or stamina left: then the full recovery, at least **20** ticks. A landing for a drawn bow **60%** of
  the time, at most once in **8 s** (160 ticks).
* The dive: **0.9** blocks a tick, at most **40** ticks, arrived within **0.6**; its marker within the move's range
  **+1**.
* Reach flights: checked every **20** ticks; beside the target **1.6** off and **0.4** over its feet. The strike from a
  link: at most once in **20** ticks, within the hero's melee reach (3.5) of the target.
* The fight-reach clock: **4 s** (80 ticks, `BossRules.REACH_LIMIT_TICKS`); "out of reach in the air" is more than
  **3** above every engaged enemy's standing height; on the ground a walk search every **20** ticks; a walker comes back
  for **5 s** (100 ticks) to within **3** blocks.
* Raids: the raid ceiling **10** above the ground; the face column at least **3** blocks from a gate; up to **400**
  ticks to reach the foot of the face; the heart **400** ticks of blows; an opening pressed every **10** ticks.
* Defenders: an archer looks for an airborne enemy hero every **10** ticks within **24** blocks and keeps it at least
  **3 s** (60 ticks); the alarm box reaches **16** up (12 before); an enemy hero seen within **24** blocks by one of the
  **4** nearest base NPCs is an intruder.

## Historical values (before the worker redesign)
These numbers belonged to the old fixed workplaces. New bases no longer have them; they matter only for campaigns
saved by an earlier version, which load and convert (`CampaignData.FORMAT` 2; each record converts itself in
`WorkplaceState.load`, keyed on its missing `mineV`, `woodV` or `fishV`), and for the fixed-seed results in the
README, which came from this layout.
* **Hut mine** (one per settlement, its origin 32 east of the centre, tunnels running east; `LegacyMine`): a roofed
  hut over the spiral. Levels by tier: tier 1 about 6 below the hut floor (built with the base), tier 2 at y = 32
  (paid with a stone or better pickaxe), tier 3 at y = 0 and tier 4 at y = −48 (each paid with a pickaxe, with an
  iron pickaxe in hand), then further levels 6 deeper down to y = −56; the miner dug down at 60% of a level with the
  payment in storage (or at 100% without). Then "infill" levels in the middle of every gap of 12+ blocks between
  levels, and up to 4 lengthening rounds of the regular levels, deepest first. On load the hut, its torches and its
  path are kept (and repaired); every old level becomes a layer (its ore taken from the nearest layer height), with
  the rounds it was lengthened; only the level being worked keeps its progress, the others are fast-forwarded through
  the cells already dug; a descent under way continues. The mine is then worked like any other (layers by need and
  pickaxe, no payments) until it is worked out; the base's other miners open sites of their own, as at a new base.
* **Tree plot**: tier 1/2/3 with 2×2 / 3×3 / 4×4 trees spaced 6, a fence growing away from the base, enlarged with
  a wood surplus (≥ net fences + 96 plank-equivalents), ≥ 64 logs produced and no project waiting; wild trees cut
  within 64 blocks of the plot's gate while its saplings grew. On load the plot becomes a woodland: its grid spots
  are its planted saplings, its woodcutter takes the old fence down into storage first, and its old trees are felled
  like any natural tree.
* **Wood reserve**: 64 logs while a tree plot was below tier 3 (16 when rationing), so a coal-less base could save
  up for its fences.
* **Fishing**: fishermen stood at the farm's water channel. On load the fishing spot is marked "not searched", moved
  off the farm to the base centre as a placeholder, and real water is looked for at once; the farm channel is never
  touched.
* **Site choice** scored the ground over the hut mine's first level (50 blocks east of the base): +6 per sample with
  water over the tunnels, +3 where the ground dipped toward the tunnel depth. Old bases keep their levelled mine pad
  east of the walls; new bases level the smaller east landing there instead.
* **Blacksmith**: paid the mine's tier upgrades with pickaxes (order 1, removed).
