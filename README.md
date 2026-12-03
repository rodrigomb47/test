# Faction Clash

An autonomous faction-war simulation mod for **Minecraft Java 1.21.1 / NeoForge 21.1.209 / Java 21**, written
from scratch from the Faction Clash master specification. Four human factions — **Ember Legion, Grove
Covenant, Tide Alliance, Stoneguard** — and the monster faction **The Hollow** build, mine, farm, scout, recruit,
repair and raid on a bounded campaign map without the player having to manage them.

## Download

**[⬇ Download factionclash-0.1.0.jar](https://github.com/rodrigomb47/test/raw/claude/minecraft-mod-build-9amjyg/download/factionclash-0.1.0.jar)**
(NeoForge 21.1.209, Minecraft 1.21.1 — put it in the `mods` folder of the server and every client)

SHA-256: `6fd855a49cc3626ed5c4791de7bb1aacd54aff96a6e765d44257f7eb2a59374a`

This is the **foundation build** (spec §21 priority order): safe starts, a working central station, useful
starting workers, movement, storage and uninterrupted workspace production first, then recruitment, upgrades,
construction, scouting, combat, levels and raids. **Workers do their jobs like players** — miners really dig,
woodcutters really chop, farmers harvest, animal carers breed by feeding, butchers and fishermen work with real
weapons and rods. Several later systems from the spec are not built yet — see [Status](#status) for an honest
breakdown.

## Install

1. Install **NeoForge 21.1.209** for Minecraft **1.21.1** (Java 21) — client and/or server.
2. Put `factionclash-0.1.0.jar` in the `mods` folder (it is needed on both the server and every client).
3. Start the world/server. As an operator run `/fc start` (or `/fc start <radius>`). Preparing a campaign takes
   1–2 minutes of background work; progress is announced in chat and the server keeps running.
4. Players: `/fc join <ember_legion|grove_covenant|tide_alliance|stoneguard>`, then `/fc base` to teleport home.

No other mods are required. Build from source with `./gradlew build` (jar in `build/libs/`).

## Playing

| Command | Who | What |
|---|---|---|
| `/fc start [radius]` | op | Start a new campaign (map centred on world spawn); the NPCs of an earlier campaign die where they stand (loaded ones within a second, others when they load) |
| `/fc status` | all | Which factions still stand; the winner when there is one |
| `/fc join <faction>` / `/fc leave` | all | Join or leave a human faction |
| `/fc base` | member | Teleport to your faction's base (the player teleport; NPCs always travel physically) |
| `/fc info`, `/fc map` | member | Base report and your faction's delivered map knowledge |
| `/fc achievements [faction]` | anyone | The vanilla advancements a faction has made (day, who) and its progress on the long ones |
| `/fc admin dump\|npcs\|info <f>\|spawn <f> <role>\|recruit <f> <role>\|probe <x> <z>\|mine <id>\|blocks <from> <to>\|destroy <id>` | op | Diagnostics, kept separate from player commands |
| `/fc hero list`, `/fc hero info <id>` | all | Heroes (in development: Natsuho Komezaki, Hinae Shirasuzu and the test model `test_rig` ship so far): whom each serves, alive or "returns in m:ss", level, dormant ones; one hero's body, size and model, its numbers (boss health at levels 1, its own and 30, war power), kit, moves, how its fights end, revival, talents and lines, and where it and its home are (that part only for its own faction and operators) |
| `/fc hero check [id\|all]`, `/fc hero reload` | op | Read the hero definitions (`data/factionclash/heroes`, and your overrides in `config/factionclash/heroes/<id>.json`) and check them without applying anything, printing every problem with its file and line; or read, check and apply them to the heroes in the world at once (`/reload` does the same) |
| `/fc admin hero give <id> <faction> [pos]\|release <id>\|revive <id>` | op | A hero joins a faction (beside you, at the position given, or at the faction's base from the console), leaves it, or returns at once after a death |
| `/fc admin hero preview <id> [faction] [pos] [yaw]\|lineup [first] [count] [spacing] [faction]\|preview clear [id]` | op | Screenshot tools: stand display copies of heroes (no AI, cannot be hurt, never part of the campaign), one or a row in front of you facing you; the faction gives the sash colour |
| `/fc admin hero pose <id\|all> mood <mood>\|action <name> [speed]\|base <pose>\|weapon <drawn\|sheathed\|auto>\|phase <n>\|talk\|windup\|blush\|glow <on\|off>\|stop\|clear` | op | Force what a hero's model shows on every loaded copy of it (a mood, an animation at a speed, a walk in place, the drawn weapon, a phase look, the talking mouth...) |

In the world:
* **Reporting Station** (right-click): opens a scrollable screen with population, stock, recruitment decision,
  the mines (each layer's ore, height, progress and lengthening, how deep the shaft goes; worked-out, given-up and
  resting mines), the woodland (trees felled, saplings growing, stumps to replant), the fishing spot (where, open
  or still water, catches - or that water is being looked for or is not within reach), surveyed caves, projects,
  repairs, delivered reports, the villages, outposts and mansions the scouts found, and raids. Only members (and
  ops) see their own faction's records.
* **World Map Board** (right-click): opens a drawn map of the campaign area — explored sectors shaded, your
  bases, and every report your scouts physically delivered as a marker (enemy settlements, lairs, monsters, cave
  entrances, exposed ore, surveyed caves, villages, pillager outposts, woodland mansions; hover a marker for
  details; moving things fade when *stale*), your own position, a legend and the written report list.
* **NPCs** (right-click): a screen with identity, job, equipment, backpack, current task, destination, workplace,
  level and affixes. Sneak + right-click with a better tool, weapon or armour piece to hand it over — the
  replaced item disappears. Arrows handed to an archer or crossbowman go into its backpack, the whole stack up to
  room (never a tipped arrow that would help its target).
* **Construction sign** next to the staging chest lists what the current project still needs.
* **Faction Heart**: destroy it and the base falls. Members' deliberate edits inside their own base are
  preserved by builders; damage from mobs, explosions or enemies is repaired.

Players respawn at their faction's nearest surviving base when they have no bed.

## How the simulation works

* **Gates with doors**: each base wall has a west and an east gate with wooden double doors that players and NPCs
  open to go in and out (monsters cannot open them). NPCs coming home from outside head for the nearest gate;
  NPCs leaving take the gate with the shortest walk to where they are going, and long trips past their own base
  go around its walls.
* **Getting unstuck like a player**: an NPC first gets a small validated hop (≤ 4 across / ≤ 2 up-down by
  default, configurable). If it truly has no way (a sealed cave pocket, the floor of a ravine or pit, a tree
  canopy, the top of a tall trunk or of a bare one-block pillar) it **digs its own way out**, a staircase step by
  step toward its destination's height (or chops the leaves, log or block it stands on), until it can walk again. Where the floor is missing
  (a ravine between it and home) it **builds a bridge** with stone or dirt from its backpack (any solid block it
  carries, such as logs, when it has none), one block per step, rising toward a higher destination; where nothing
  can be dug or bridged (a pit under a settlement's path, or beside a settlement's floor, which may not be dug) it
  **pillars up**. Out in the open below its destination it builds or digs its way up first and only then sideways,
  and it keeps at it until it can really walk on: standing in the open is not enough, a pit a few blocks deep is
  still a dead end. If a whole round of digging finds no way, the next one tries off to one side, then the other.
  Out of blocks on the tip of its own
  bridge, it **walks back** to firm ground (the tip is remembered as a dead end) and digs its way up through the
  rock instead, and it never paces back onto a spot it just left. In a mine stairwell with a step mined away it
  climbs the spiral and **puts the missing stair floor back**. It never digs faction structures, walls, mine stairs,
  containers or anything next to water or lava. A watchdog also catches NPCs that "walk" for 30 s without leaving
  the same spot.
* **Keeping out of pits**: long walks never aim at the floor of a ravine (a waypoint far below both ends of the
  trip is replaced by one off to the side), and a path that only leads down into one is not followed: the NPC goes
  round. New bases also slope the ground beside their walls when a ravine runs right along them. Miners walk long
  mine levels stretch by stretch along their own tunnels, so a far tunnel face no longer sends them up the stairs and
  over the surface.
* **Starting bases** are placed on dry, gentle land: each faction searches its own map sector on real generated
  terrain, widens to the whole map (and a 1.5× map) if needed, and levels the footprint: the walled base, a grove
  pad outside the west gate and a 10-block landing with a path outside the east gate, all sloped into the ground
  around them. Every base starts with a finished reporting station, map board, faction heart, categorised storage
  (food, raw, building, tools, weapons, armour, special, general), workshop (crafting table, 2 furnaces, smoker,
  anvil, enchanting table with bookshelves), 10 beds, a farm, a pen with 2 cows, 2 pigs and 2 chickens, walls with gates,
  lighting, and four oak saplings on the grove pad, two of them already grown. No mine and no fence are built: the
  miner chooses its own mine site and the woodcutter fells the trees around the base. A belt of ground beside the
  walls (out to 58 blocks west and 78 east of the centre) is kept loaded and ticking, so the grove grows and nearby
  mines keep working without players. Starter supplies are finite and granted once (saved flag); among them **512
  arrows** (`campaign.starterArrows`), which an older save's settlements also get once, and of which what does not fit
  waits until the storehouse has room; archers use them up (see the gear paragraph below, `docs/design/arrows.md`).
* **Ten starting NPCs**: builder, miner, farmer, woodcutter, blacksmith, chef, scout and three swordsmen. Animal
  carers, butchers, smelters, fishermen, cave explorers, extra miners for caves, haulers and an enchanter are
  recruited when the base needs them and has a bed free. A worker left with nothing to do for half a day (a miner
  with no place to dig a mine, a woodcutter with no trees or saplings, a fisherman with no fishing water) or without
  the tool for its job takes up the job the base needs most instead of a new recruit (keeping its level and traits)
  and hands back its workplace; the faction is told why ("Elsa Wells (Fisherman) has had no fishing rod for half a
  day and becomes a Miner (...)"). When none of a role's workers had anything to do, the base does not hire into
  that role again for two days.
* **Hunger like a player's** (config `survival.hunger`, on by default): every NPC has the vanilla food bar (food,
  saturation, exhaustion). Actions cost what they cost a player (blocks broken, attacks, damage taken, jumps,
  swimming) plus a working day's metabolism (`survival.workExhaustionPerDay`, 30 = about 1.5 bread a day, since
  walking costs a player nothing). NPCs heal only when fed (18+, paid in exhaustion), so wounds after a fight cost
  food; at 0 they starve down to 10 health on Easy, 1 on Normal, and die on Hard. They pack 2 meals at the
  storehouse (3 for soldiers, scouts and explorers who go far), eat the best-fitting safe food below 18 (1.6 s,
  shown in the off hand; rotten flesh only when starving) and go home to eat when out of food. Badly hurt, they
  eat even a meal that does not fit and fetch food (two extra meals) to get back over 18 and heal before working on.
  Golden apples stay for fights. With hunger off, NPCs regenerate slowly as before.
* **Faction achievements**: each faction makes the **vanilla advancements** (the game's own names, descriptions
  and requirements) through what its NPCs do the way a player would: Stone Age, Getting an Upgrade, Acquire
  Hardware, Suit Up, Isn't It Iron Pick, Diamonds!, Cover Me with Diamonds, Enchanter, Not Today, Thank You (a
  shield stopping an arrow), Husbandry and A Balanced Diet (what they eat), A Seedy Place, The Parrots and the Bats
  and Two by Two (breeding in the pen), Fishy Business, Adventure, Monster Hunter, Monsters Hunted, Take Aim, Ol'
  Betsy, Sniper Duel, Adventuring Time (biomes its NPCs reach) and more. A faction player's own advancements count
  for the faction too. Each one is announced in chat in the vanilla wording ("Ember Legion has made the advancement
  [Diamonds!]", with the hover text) and who made it. Config `[achievements]`: `enabled`, `announce`, and
  `grantToFactionPlayers` (off by default) to also hand the faction's advancements to its players.
* **Logistics**: each base's quartermaster samples food, wood, stone, iron, fuel, diamonds and arrows (the
  storehouse's plus those its members at home carry) every minute and keeps the trend per day and how long each lasts
  (station screen). The faction is told in chat when food, wood, fuel or arrows run short and when they recover. Short of food (under a day's meals for its people, or gone within 1.5 days) a
  base **rations**: one meal carried each and only food producers recruited, until it has 1.5 days again; and
  recruitment always keeps a day's meals for the people already there. The hauler keeps the workshop furnaces and
  smoker stocked with coal or charcoal. Cooks with no coal craft logs into planks before burning them (four times
  the smelting per log); cooks keep 16 logs back for building and crafting, and the charcoal-making smelter 24.
* **Combat behaviour**: melee soldiers jump and strike on the way down for a player's **critical hit** (×1.5); a
  sword hit on the ground **sweeps** enemies next to the target (Sweeping Edge applies; never allies or animals).
  Swordsmen carry a **shield**, raised while closing on archers and between swings, lowered to strike; it wears,
  and an axe knocks it aside for 5 s. Archers **back away** from melee enemies and **focus** the enemy closest to
  falling. A badly wounded soldier with no golden apple **falls back** toward home, eats, and returns when healed.
  **A target they cannot walk up to** is handled like a player would: soldiers open **fence gates** (closing them
  behind them so the animals stay in) and doors, **break a block in the way** that is not part of any faction's
  buildings (a raider's dirt in a broken doorway; never a planned wall, door or fence, never the ground of a base, and
  in their own base only what an enemy player put there), **build themselves up** a block or two with the dirt they
  carry or **break the block under** a player standing on a pillar. When there is no way they **stay out of the
  player's reach**, watching from near the way out, call the **archers**, and go in as soon as a way opens. A
  soldier that takes a few blows it cannot answer (a player in a 1x1 hole, just behind a fence, or putting back the
  block it breaks) backs off and does not walk up to that spot again; shot at while it waits, it **takes cover**.
  A soldier shut in a **pit** with the player hitting it from the edge builds itself out with its blocks (filling the
  hole) or, with none, gets out by the stuck recovery instead of standing there. Blocks a player of **no faction** puts
  in a base count as an intruder's too. After a fight in a pen they walk out through the gate, however long the fight,
  and a door a raider broke is put back even when the storehouse has none (the builder crafts one). A player pressed
  against a pen's far fence is reached **through the gate**, not from outside the fence. Guards waiting on a monster
  they cannot get at (one in a cave under the yard) **turn to an intruder** in sight and give the monster up. Workers
  step out of reach instead of fighting; a wounded worker shut in a pit with its attacker hops out.
  **Lethal terrain**: with an enemy near that can push (a hero, a Knockback weapon, a Punch bow, a ravager, an iron
  golem, wind charges; a player counts like anyone), soldiers, workers and heroes keep lava, fire, the void and deep
  drops off their backs, going round to fight from the safe side; anyone in lava gets out at once, drinking a Fire
  Resistance potion it carries, then steps into water if any is near; and one carrying a water bucket breaks a long fall
  with it as a player does, picking the water up again (`war.waterLanding`). A stunned NPC drinks and pours nothing, as a
  stunned player can use no item.
  Raids **muster** at a rally point outside the target and go in together; a party that loses more than half
  **retreats**. A **war council** decides when and whom to raid, and it judges an enemy's defence **only by a scout it
  sent to watch that base** (the owner's rule: "Only estimate enemy defence when the scout or other related role makes
  a report of what he saw while focused on this particilar task"). Half a day before its raid interval ends it orders a
  **recon** of a base it has never judged or whose last recon is old or blind (at most two orders open, one of them
  urgent after an enemy struck its walls); a scout takes the order at home and walks out. Outside 5-high walls nobody
  sees into a yard, so the scout stands 61 or more blocks from the centre (where no guard in the yard can see it), builds
  a dirt pillar block by block, looking after each, stops two blocks above its first good look and **watches for a
  minute**, counting each soldier once (a hit up there can knock it off, as it would a player). A look is good with a
  third of the yard and its middle in view; a worse one comes home as "could not see inside", never as "nobody there",
  and the council tries another side next time. It carries the
  report home to the station like any news: a scout killed on the way brings nothing. A recon is fresh for half a day,
  and with no fresh good recon of any target the council does not launch. It treats the count as a floor ("they can
  assume that what they saw is not the enemy mainforce", the owner's words) and plans against the count plus a
  **reserve**: half again the soldiers counted, or more when its own people saw more of that faction's soldiers away
  from home in the last half day (at its walls, met by a scout, seen leaving from the pillar). It assumes every enemy
  hero it knows of is home and defends the target, the watch's and any its people ever saw with that faction (its line
  names such a hero "NAME, known, assumed home"), unless they saw that hero fall less than the standard revival time
  (10 minutes) ago. It judges every target it may raid and picks one its party can beat now before any it must
  wait on, then the one that needs the fewest of its soldiers, then the nearest. The raid party is every soldier
  beyond a third of the garrison (at least `raidPartySize`), and it goes when it is at least two thirds of that plan,
  weighed by arms and armour (a soldier in diamond with a diamond sword counts almost three times one in leather with a
  stone sword): so a party goes against as many soldiers counted as it sends, in the same gear. Its own archers count
  by the weapon they would fight with: one that would march with fewer than 16 arrows (what it carries plus its share
  of the storehouse above the 64 kept at home, handed out in pick order so no two count the same arrows) counts its
  sidearm, or its fists, and is picked after the others; one with no arrow it can shoot and no sidearm is not sent at
  all (it would turn home on its first march) unless the storehouse has a spare sword or axe for it to take at its
  stop; an enemy's scout still sees the bow in its hand. Enemy soldiers seen
  falling at our walls lower nothing; they send a scout to the striker's base once the fight is over, and a **counter-
  attack** may go sooner, at 3 to 2 on what that scout counted (only after the faction's first raid: before it the first
  war's gate ends the interval too, and the scout is sent half a day before it like any other). Lairs are watched from
  the ground and get no reserve.
  The launch line says what the plan rests on: "Launching a raid with 3 soldiers on the Grove Covenant settlement
  reported at 400, 67, 16, against about 4 defenders and Hinae Shirasuzu (scout Edrin Cole, day 5) and a reserve of 2
  (half again the 4 counted)". The reporting station shows the council's last plan, the open orders, each enemy base's
  recon (fresh, stale or blind), the strikes at our walls and the enemy soldiers seen away. A raiding party brings home
  only the ruins it saw. A base razed by someone else is believed standing until a scout or a raider sees its ruins, and
  ruins seen stay ruins. A raid party turns home in time to be back by the council's plan ("its time is up, the party
  turns home"), so home never gives up raiders who are still fighting.
* **A faction's fall**: a faction whose last base falls is eliminated ("Stoneguard has been eliminated! All of its
  people die with it."), and every member of it dies with it, wherever it is: the NPCs and heroes in loaded places at
  once, where they stand, their things dropping as on any death; a member away in an unloaded place (a scout, a far
  miner, a raider, a monster of the Hollow) where it stands when its chunk next loads, a moment later, even where nothing
  ticks (a chunk loaded at the edge of a ticking area), its things dropping too; a hero
  away there is told dead at the fall, and when its chunk loads what it carried drops where it stood (its kit vanishes,
  as at any hero's death); a member player at once, or as it next logs in, after which it respawns by vanilla's rules
  with no faction and may join a surviving one. A hero dies for good: it never rises again (it has no base to rise at)
  and becomes a free hero with its level kept. The kill feed tells each hero's death once: a hero killed where it stood,
  or one that died unloaded or was missing and presumed lost, in vanilla's words with its faction ("Natsuho Komezaki
  (Ember Legion) was killed"); a hero already dead and waiting to rise is freed with no second line. Nothing of the fallen
  faction acts again (no recruitment, council, raid or work), and no hero of it mourns another of its people dying with
  it (the fall kills them all at once). There is no diplomacy between factions: the owner removed
  the pact against a conqueror on 2026-11-25, so the survivors of a conquest stay each other's enemies.
* **Traders and villages**: scouts report villages - any village they come within sight of (plains, desert,
  savanna, snowy, taiga, abandoned ones too), with the villagers with a trade they saw there, or two or more such
  villagers met elsewhere. A base of 14 or more people with a village with traders within 320 blocks hires a
  **trader**; an abandoned village is on the map but no trader goes there. By day, at most every half day, it packs the base's surplus
  (crops, sticks, string, leather, rotten flesh, stone, coal above the reserves — after the first visit, only what
  that village buys) and the stored emeralds, walks to the village and trades with each villager **as a player
  does**: the villager's own offers, prices (with demand) and stock, paid from its backpack. It sells for emeralds
  first, then buys iron or better armour, weapons, tools, bows and crossbows that beat the storehouse's best of that
  kind (bread when the base is rationing), and brings everything home with a summary in chat. Villagers gain trading
  experience and unlock their next offers; their orbs go to the faction's experience. The first trade makes **What
  a Deal!**. While the base's arrows (storehouse and quivers at home) are below their target, the trader sets out
  with an arrow budget fixed at home, what is short of the target and at most 128 a trip: it buys plain arrows from
  the villagers that sell them for one price (a fletcher's 16 for an emerald) until the budget is spent, and keeps the
  base's flint and feathers for the blacksmith instead of selling them. At the village it spends that budget whatever
  the storehouse holds by then (it cannot see it from there).
* **Gear wears like a player's** (config `survival.toolWear`, on by default): tools lose durability per block
  they actually speed up (swords 2; like a player switching to an empty hand, an axe is not worn on leaves nor a
  sword on stone), weapons per hit (tools 2), bows and crossbows per shot, armour per hit taken, rods per catch, hoes
  per till; Unbreaking works; items break. Workers swap worn gear (under 25%) for fresh at the storehouse, miners
  carry a spare pickaxe, and a worker whose tool broke takes a spare or fetches a new one; woodcutters, farmers and
  builders work by hand meanwhile (a woodcutter with no axe punches trees, which is how the wood for an axe comes).
  The blacksmith makes replacements (iron, else stone, else wood, so a base is never locked out) and repairs good
  gear at the **anvil with the vanilla rules** (a quarter per material unit, levels = units + prior work, "Too
  Expensive" at 40), paid from the faction's experience; the anvil chips and breaks and a new one is forged.
  Archers and crossbowmen carry their arrows in the backpack: 48 at home, 64 on a raid (a raider stops at the
  storehouse before it marches and leaves 64 there for the archers at home), topped up at the storehouse, and fetched
  at once when fewer than 16 are left and the storehouse had some when last seen. With no arrow they would shoot at
  their target they cannot shoot, and they never shoot an arrow that would help it (a tipped arrow with a beneficial
  effect, or Harming at the undead); special arrows go first. Each shot uses one arrow up, as a player's does: a
  crossbow takes its arrow when the charge completes, a crossbow that is already loaded fires its load first (a load it
  would not shoot at its target, such as a Healing arrow, blocks it, as a player cannot charge a crossbow over its
  load), and Infinity spares plain arrows only (a tipped arrow, even one with no effect, costs one). Anyone can pick
  up a shot that used an arrow up; a free shot (Infinity's) cannot
  be picked up. Bow and crossbow heroes keep their bound kit arrow, never used up, and their shots cannot be picked
  up. Every faction member (workers, soldiers, heroes) picks up the arrows it walks over, as a player does: an arrow
  in the ground, done shaking, that anyone may pick up (its own shots, other NPCs', players'), never a skeleton's
  or a free shot, and only with room in its backpack. Soldiers keep them in their quiver; workers carry them to the
  storehouse. After a fight (within 1200 ticks of its last shot or blow, before its arrows despawn) a soldier on
  patrol sweeps: with no enemy in sight, not on a raid, and at night only inside its walls, it walks to the arrows it
  can see within 12 blocks, nearest first, never one behind a wall, for at most 600 ticks, once a fight. Out of
  arrows in a fight, an archer within 32 blocks of its storehouse with no enemy within 4 blocks runs there for more
  and back to its target (not when the storehouse was empty when it last looked, and not twice for a target its run
  found nothing for until it has arrows for it again). Otherwise it fights with a sidearm: a sword or an axe it takes
  from the storehouse when one is
  spare (never one a swordsman, scout, woodcutter or other sword or axe user at home is without), drawn while it has
  nothing to shoot and put away for its bow after the fight, or once it has arrows and no enemy within 6 blocks. A bow
  or sidearm that breaks in a fight leaves its hand empty, and it takes up the other, as a player picks another hotbar
  slot; the bow it takes back is its best one. A raider with neither arrows nor a sidearm leaves the raid and goes
  home. The blacksmith fletches (a flint, a feather
  and a stick make 4 arrows, at most 16 crafts an order) while the base's arrows are under its target
  (`war.arrowTarget`, 256, never under a full ranged garrison's quivers plus one), ahead of swords while arrows run
  short; it digs the flint the feathers need out of the storehouse's gravel beside its workshop stand, with a stored
  shovel no builder at home is without (Fortune first, never Silk Touch, the shovel back in the storehouse after),
  and makes a stone sword for each archer at home without a sidearm when the storehouse has none spare. The trader
  buys arrows from fletcher villagers while the base is below that target (see Traders and villages).
* **Workers work like players.** Nothing is produced by a timer or a loot roll: every item comes from a block a
  worker really broke, an animal it really bred or killed, or a vanilla loot table a player would also roll.
  * Breaking uses the player formula (tool speed, Efficiency, Haste, underwater and in-air penalties, ×30 with the
    right tool, ×100 without), shows the crack animation, and gives the block's own loot only when the tool can
    harvest it (a wooden pickaxe gets nothing from iron ore). What a miner, woodcutter or farmer breaks goes
    straight into its backpack, as a player's mined blocks go into the inventory; only what does not fit (or junk
    a miner no longer wants) drops at its feet. Things that fall on their own (decaying leaves, eggs, wool) are
    walked over and picked up.
  * Output goes into the worker's backpack and is carried to storage; full storage pauses work without deleting
    anything.
* **Mines** are sited and dug by the miners, as a player would. A miner with no open mine of its base to work and
  no surveyed cave looks for a place to dig one within `mineSiteRadius` (64) of the base centre, on ground already
  loaded: more than 8 blocks beyond every base's walls, out of other factions' land, 48 blocks from the villages,
  pillager outposts and woodland mansions its scouts reported and 24 from every other mine's mouth; firm, nearly
  level ground deep enough for a mine, with no water, lava or built blocks around the mouth; and room for the
  tunnels to run away from the base without coming near walls, other bases, lairs, other mines' tunnels or the map
  edge. Of those it takes the shortest walk from a gate, weighed against water over the tunnels, ground dipping
  toward them, uneven or sandy ground at the mouth and less room to lengthen the tunnels. Finding nothing, it walks
  out to four points around the base to look there, then looks again every few minutes. A base works at most
  `maxOpenMines` (3) mines at once. There is no hut: the miner sets a torch by the mouth, plugs the ground around
  it and digs an open 2×2 spiral staircase (one step down per block, a torch every 8 steps), plugging water, lava
  and loose sand beside each step and digging on through aquifers.
* **Mine layers** follow what the base needs and the pickaxe in hand, at the heights where vanilla ore is richest:
  coal 6 blocks under the surface (any pickaxe), iron at y=16 and lapis at y=0 (stone or better), gold at y=−16 and
  diamonds and redstone at y=−56 (iron or better). Iron comes first when the storehouse is nearly out, then
  diamonds, then more iron, coal while fuel or wood runs short, gold, and lapis once there is an enchanting table.
  The miner finishes a layer before it switches, uses a layer already near the wanted height, and opens a new one
  at least 6 steps from every other, digging the spiral down to it first. Each layer is a **branch mine** (a
  40-block main tunnel with 10-block side branches every 4 blocks, torches every 8 blocks); a finished layer is
  lengthened 40 blocks further, up to 4 times, where its tunnels have room, and a mine with little room digs more
  layers of the same ore a little above or below instead. When only a better pickaxe would help, the mine
  **rests** until the blacksmith has made one (the miner fetches it, or looks for another site meanwhile); when
  every layer it can reach is dug, the mine is **worked out** and its miner moves on to a cave or a new site.
* **Two miners can share a mine.** While every mine site of the base is taken (or no site can be found), a miner
  without a mine **helps** in an open mine of its base instead of standing idle: one with a miner of its own, no
  helper yet and its stairs dug. It takes another level of it by the same rules (the ore the base lacks most that
  its pickaxe can harvest): an unfinished level, one to lengthen, or a new branch mine where the stairs already
  pass. It never works the holder's level or one within 3 steps of it, and never digs the shaft, so the two never
  dig the same cells; the holder goes on planning the mine and digging the shaft deeper, both use the same stairs,
  and neither follows an ore vein into the other's level. A holder whose only work left is the helper's level
  waits for it rather than calling the mine worked out. The helper leaves (climbing out first) when its level is
  done or cut, when the mine is set aside or rests, or when it gets a mine or cave of its own; it takes the mine
  over when its miner dies or is retrained. The station's mine line names it ("helped by ... on y=..."). Helping
  is no reason to hire miners, and a helper with no mine of its own for half a day counts as a spare hand: the
  base may retrain it for a role it needs, as it did idle miners.
  Miners follow exposed ore veins and take the grown amethyst clusters a tunnel uncovers in a geode (four shards each,
  by vanilla's loot table; the growing buds are left, as a player leaves them), plug water, lava and loose sand before
  opening a cell (or dig through falling sand like a player), clear flooded tunnel cells, bridge cave holes in the
  tunnel floor, stop a branch where it breaks out of a hillside, and stop collecting cobblestone-type junk once
  storage holds 512 of it. They never dig block entities, built blocks (bricks, polished and tiled stone: dungeons,
  strongholds, trial chambers, ancient cities), another mine's stairs, the deep dark, the ground under a base or other
  factions' land: a tunnel that meets one ends there, and a shaft that meets one (or stays stuck) stops above it. A
  mine whose mouth cannot be reached, whose stairs stay blocked or whose shaft cannot get 6 steps down is given up,
  and its miner never picks that site again. Stair steps whose floor was dug away are repaired with stone from the
  miner's backpack.
* **Woodland**: there is no tree plot and no fence. Woodcutters fell the natural trees within `forestRadius` (64)
  of the base centre (oak, birch, spruce, jungle, acacia, dark oak and cherry, 2×2 trunks too) log by log with
  their axe from the top down, cutting high branch ends from the ground under them, break the canopy (the leaves'
  own loot drops saplings, sticks and apples), collect what fell and **replant the same species** at the stump
  (four saplings for a dark oak, and for a mega spruce or giant jungle tree, so it grows back huge; a stump still
  waiting for its sapling after half a day gets another species if one is at hand, and after two days it is
  forgotten). They fell only a whole natural tree: a trunk of 3 or more logs on dirt with natural leaves, touching no
  built block, bee nest or other tree; never by the walls, in other factions' land, by a lair, within 32 blocks of a
  known village or 48 of a known outpost or mansion. **Tall trees** (mega spruces, giant and tall jungle trees, tall
  fancy oaks and birches: any log more than 8 blocks over the stump, up to 32) are felled from a **scaffold**, as a
  player "nerd-poles": the woodcutter fetches up to 32 dirt from the storehouse or, when the storehouse has too little
  (a base on stone), **digs its own**: by hand, or with a shovel it carries, at player speed, it scrapes the top block
  (grass, dirt or podzol, which drop dirt) off a flat patch of open ground near the tree, just what the scaffold
  needs. Every dug cell is one block deep with a block left beside it to step out onto (two rows dug, one left
  standing), never by water, a drop, a tree or a sapling, never twice in the same place, and never by the walls, on
  the road strip, by a mine's mouth, a fishing spot, a stump waiting for its sapling or a grove spot, or in protected
  land; the storehouse's own dirt is left to the builders. Then it chooses a column beside the trunk from which every
  log comes within reach, cuts away the vines in its way (a giant jungle trunk is hung with them), jumps and places a
  block under its feet until the top is in reach, fells the tree top down and clears the canopy within reach (its
  saplings go into the backpack), then breaks the pillar block under its feet one at a time on the way down, the dirt
  going back into its backpack. Up there it ignores fights, but a hit knocks it off as it would a player (it falls,
  then takes the blocks left standing down and finishes the tree); hurt, hungry, with a full backpack
  or at nightfall far out it comes down first, and a reload resumes the pillar exactly. The tree comes down strictly
  from the top, so even a climb cut short leaves no log hanging, and a pillar a woodcutter could not take down itself
  (it died up there) is taken down by the woodland's next woodcutter. With no dirt and no open ground to dig it from
  such trees are left standing, as are mangroves, trees whose branches no single pillar reaches, and trees with any
  log (a branch end too) in protected wood such as the margin by the walls. A woodcutter steps out of a sapling's
  column before its bone meal (or an instant Regrowth) grows the tree, since vanilla grows the trunk into whatever
  stands there. Each base also keeps a **grove** of `groveSize` (16) saplings growing on a lattice in its
  always-ticking belt (birch first, then spruce, oak, cherry, acacia; twice as many while the base is short of
  wood), fetching the saplings from the storehouse and first picking any flowers beside an oak, birch or cherry
  sapling so no bee nest grows. Saplings grow naturally — woodcutters only speed growth up with real bone meal
  (made by the blacksmith from bones). With nothing to fell near home a woodcutter walks 72 blocks out, in one of
  eight directions in turn, to look for trees. Old tree-plot fences are taken down into storage. Between dusk and
  dawn woodcutters and fishermen do not work more than 16 blocks outside the walls (config
  `remoteWorkInDaylightOnly`).
* **Cave explorers** go to cave entrances the scouts reported, find the way in, and explore the cave on foot:
  they light dark spots with real torches, note every ore they can actually see (an exposed face and a clear
  line of sight — nothing behind rock), and build steps with placed cobblestone or dirt down drops of two blocks
  or more so the way stays walkable both ways. They never mine. They turn back when out of torches, wounded,
  attacked or done, and hand the survey (the route walked and the ores seen) in at the reporting station.
* **Cave mining**: a miner with no open mine of its base to work takes a surveyed cave before it looks for a new
  mine site. It walks the explorer's route, mines the marked ores and every ore it uncovers, tunnels a short way to
  ores it cannot otherwise reach, then digs prospecting tunnels from the deepest spot into the cave walls. There is
  no artificial supply limit — the cave holds exactly the ore that is really in it; when it is worked out the miner
  hands it back. Bases take on up to two cave miners.
* **Haulers** (from 12 NPCs on) keep the base tidy: they pick up items lying around inside the walls and re-sort
  the storehouse, carrying stacks from the overflow chest or a wrong chest to the chests of their category.
* **Farmers** harvest ripe crops by breaking them, collect the drops, till, and replant; the first row of the
  farm is a carrot row so the pigs can be bred.
* **Animal carers** go into the pen through the gate (waiting for the animals to move away from it and closing
  it behind them), feed two adults the food their species eats (wheat for cows and sheep, carrots, potatoes or
  beetroot for pigs, seeds for chickens) so vanilla breeding makes a real baby, shear sheep, milk cows with
  buckets, pick up eggs and wool, and lure animals that got out back into the pen by holding their food (cows,
  pigs and chickens always, any other species while the pen keeps some). Pens stop breeding at 8 animals per
  species, and at 16 chickens: their feathers make arrows. A settlement from an older save whose pen has no chicken
  gets the starting pair once.
* **Butchers** kill only surplus adults with real sword hits — never babies, never animals that are breeding,
  and never below 4 breeding adults per species — and collect the meat and leather.
* **Fishermen** fish real water outside the walls with a rod (a pond, lake, river or the sea), never the farm's
  irrigation or any water within 5 blocks of farmland. The fisherman, and the base every few minutes, look within
  `fishingRadius` (64) of the base centre for water at least 2 deep under open sky with at least 25 blocks of
  surface, beyond every base's walls, out of other factions' land and away from lairs and known outposts and
  mansions, with a dry stand on the bank 2–5 blocks from the bobber and 1–2 above the water; open water first, then
  the shortest walk from a gate. The fisherman climbs out onto the stand before it casts and checks the water with
  every cast; when the water is gone or the stand cannot be reached it remembers the spot as unfit and looks for
  other water. With none near the base it walks 72 blocks out in one of eight directions in turn; when a whole
  round finds nothing, the base remembers for two days that it has no fishing water (no fisherman is hired
  meanwhile) and the fisherman waits at the storehouse, to be retrained after half a day. Bites follow vanilla
  timing (100–600 ticks plus 20–80, shortened by Lure, sooner when it rains on the water) and the vanilla fishing
  loot table (Luck of the Sea applies); in open water (vanilla's 5×5, 2-deep, open-sky test) the treasure catches
  can come up as for a player (config `fishingTreasure`). There is no visible bobber entity.
* **Farmer, chef, smelter, blacksmith** use the real farm, smoker, furnaces and crafting recipes. The blacksmith
  crafts batches from real needs of every worker of its base: replacements for worn-out tools, better pickaxes for
  the miners (stone at once, then iron, which opens the gold and diamond layers, and diamond, which only digs
  faster), iron swords, armour and shields for soldiers, bows, arrows (with flint it digs out of gravel) and
  stone-sword sidearms for the archers, a vanilla spyglass for each scout at home without one (two copper ingots
  and an amethyst shard),
  sticks, bone meal, torches, golden apples, diamond swords when diamonds exist. Furnace and
  smoker workers fetch fuel as soon as any station runs dry (coal, charcoal, a coal block, then logs and planks
  beyond a building reserve); with nothing to burn they wait at the storehouse and say so.
* **Experience and the enchanter**: NPCs pick up experience orbs like players: from ores they mine, from furnaces
  when the output is taken, from animals they breed. The faction's experience goes to its **enchanter**, who works
  the workshop's enchanting table (10 bookshelves) exactly like the vanilla screen: three random offers set by the
  bookshelves, paid with experience levels and 1–3 lapis lazuli. It enchants the best unenchanted iron, diamond or
  netherite weapons, armour and pickaxes and bows in the storehouse (soldiers' gear first); everyone then prefers
  enchanted gear of the same material. Silk Touch tools are kept aside (ore would come out as ore blocks).
* **Recruitment** replaces missing workers and grows the garrison (40% archers by default) up to the number of
  beds; it charges food by normal hunger value plus exactly one equipment payment route. An archer or crossbowman is
  hired only while the storehouse holds a quiver after the recruit's arrow (49 arrows an archer would shoot; those its
  members carry do not count); otherwise the base hires a melee soldier. A fisherman is hired only
  where the base has found fishing water or has not looked yet (or last looked two days ago), no miner is hired for
  an open mine or a surveyed cave while one of the base's miners is free to take it up, and a role found barren is
  not hired again for two days.
* **Deaths far from home are not known at once**: a faction knows only what its people saw. A death within 64
  blocks of one of its settlements (`homeAreaRadius`), or one a member at home sees (32 blocks, a clear line of
  sight), is known at once ("Ash Rook (Scout) was killed"). A death a member away sees is carried home by that member
  and told when it gets back ("Mara Vey brings news: Ash Rook (Scout) was killed near 412, -96 on day 3"); a witness
  who dies carries nothing. A death nobody sees is learned by waiting: every trip out of the home area has an
  expected return (a scout's expedition, a raid, a trader's or a cave explorer's trip, nightfall plus the walk home for
  a fisherman or woodcutter working far water or a far wood, half a day for anything else);
  a member not back by then and 2 more minutes is **missing** ("is missing: expected back by day 3"), still counted
  and not replaced, and half a day later **presumed dead** and replaced. One presumed dead who comes home after all
  rejoins with its own gear ("presumed dead, has come back and rejoins"), and its replacement stays. Raid news ("the
  raid party has gathered", "the raid is beaten back", "has ended") comes home with the raiders who saw it (a party
  that comes home one by one: the last one home tells how it ended), and the
  war council sends no new raid until that news is home, every raider of the party is known or presumed dead, or the
  raid's own plan has passed (the march there, the muster, the assault and the march home, about three quarters of a
  day for a target 300 blocks away; its raiders are missing then). A miner working a branch face or a cave beyond the
  home area is on its shift, planned at the storehouse (until nightfall, at least half a day): crossing the edge again
  sets no new plan, and it comes back when the shift ends. A level a member gains away is announced when it comes home, and a hero's lines
  for its faction carry home only from home (away, only players near hear them). Heroes follow the same rule and still
  return 10 minutes after a fall: a fall nobody saw is learned when the hero rises at home ("fell where none of the
  faction saw it"); a hero that rises where it fell, far from home, tells its fall itself when it gets back. The
  reporting station shows how many are away, who is missing (since which day) and who is presumed dead, and a
  workplace's worker as "(missing)" or "(presumed dead)". A member player reports deaths it saw itself by using its
  faction's reporting station. The kill feed is for players only; no faction learns anything from it.
  `campaign.farDeathsUnknown` false brings back the old rule (every death known at once, and the next roll call knows
  the deaths not yet known); `/fc admin roll` shows who is away, missing or dead, beside the truth.
* **A faction knows only what its people know** (`docs/design/knowledge.md`): besides deaths and the war council's
  view of enemy bases, a worker away is not retrained (nobody at home sees it idle) and the blacksmith plans gear for
  the members it sees at home; a cave survey, fishing water found on a far leg, a lookout hero's "spots 3 enemies" and
  the news of an enemy hero's fall reach the faction when someone brings them home (or say them at home); experience
  picked up away is carried home and lost with its carrier; guards are sent at an intruder in the yard only when
  someone sees or hears it; a Hollow lair misses a monster that fell far off only when it stays away. Kept as an
  exception: a lair senses settlements within its detection range (96 blocks, plus 5 for each block of its watch
  spire's column, at most 256).
* **Builders** queue houses (with straw bedrolls made from wheat) and storage expansions, carry materials to the
  staging chest, build bottom-up from saved plans with substitutes for unavailable styled blocks, and repair any
  damaged plan block.
* **Scouts** explore unexplored map sectors, record only what they see and what is worth a trip (enemy
  settlements, lairs, monsters, cave entrances they can see a way into, exposed ore, villages, pillager outposts
  and woodland mansions — not trees or water, which are easy to find), and publish by reaching the station.
  Monsters do not end a trip: the scout steps aside to firm ground 12-20 blocks away, clear of them and on the
  side of where it is going, and carries on; it retreats home along a fixed route from enemy soldiers, or from
  monsters only when badly hurt, hit again and again or unable to shake or get past them. Known pillager outposts and
  woodland mansions are dangerous ground: no exploration target, mine, tree, fishing spot or travel waypoint lies
  within 48 blocks of one. Once
  everything within `scoutRange` is explored and no living rival settlement is known, they push the frontier out
  64 blocks at a time, up to the edge of the map, so distant factions find each other. A passing scout tells only
  where a base is and that it stands; counting a garrison is a **recon trip**, ordered by the war council and taken at
  home (above): the scout keeps 22 dirt for its pillar (from the storehouse, or dug near home), walks round the target
  outside its guards' sight, tries up to two sides a trip, holds still on its pillar while an enemy passes below and
  comes down at once when hit. Its pillar may stand in water up to 2 blocks deep, as a player's could: it wades in and
  fills the water with its dirt as the first blocks, and takes them all back on the way down. The enemy soldiers and heroes any scout meets away from their bases come home with it as
  sightings for the council's reserve. A base with one scout busy exploring hires a second for an order nobody took. A
  scout sent to watch an enemy settlement takes a spyglass along when the storehouse has one and uses it as a player
  does, the spyglass raised to its eye in vanilla's pose: for a moment after each block of its climb and all through
  the watch, lowered when the watch ends, when it is hit and as it comes down. Only while it is raised does its look
  reach 96 blocks instead of 72 (carrying one gives no farther sight), so trees or a hill near the walls blind it less
  often (a lair is watched from the ground with the eyes). The spyglass is vanilla and needs no tech level; later instruments of
  the mod's own (binoculars, drones) will need one.
* **Soldiers**: swordsmen, axe fighters, archers and crossbowmen. The held weapon sets the real attack speed and
  damage (an axe hits harder and knocks shields down; so far every weapon swings every 20 ticks, see BALANCE);
  crossbows charge for their real charge time and fire faster, straighter bolts a little farther than bows.
  Every third melee recruit carries an axe, and every third ranged recruit a crossbow when one can be paid for.
* **War**: guards patrol, pick up loot and answer a base defence alarm; hostile vanilla mobs hunt NPCs; zombies
  and skeletons do half damage to NPCs; wounded civilians flee and call guards; NPCs jump back from priming
  creepers. Factions raid targets their scouts reported, keeping home defenders; raiders travel physically, break
  the target's heart, loot its storage and carry it home. Hollow lairs grow and raid nearby settlements. Each lair
  gathers energy (a little every 20 seconds, three times as much at night, and more for each person who dies on its
  ground or is killed by one of its monsters, which carries that kill home) and pays it for every new monster: a lair
  that has lost its monsters cannot buy them back at once, and none appears on a blocked spawn point or in peaceful.
  A lair also grows up to two nests of mossy stone and bone in its diagonal corners, by itself, one vanilla block every
  5 seconds with the particles and sound of spreading sculk (2 energy a block; anyone can break them and the lair grows
  them back): a working nest lets the lair keep 4 more monsters (5, 9, then 12), and new monsters come out of it.
  A nest is only grown where a monster can walk out of its mouth, and while someone has walled its mouth new monsters
  come out in the hall instead.
  A lair grows a watch spire of bone on its roof, topped by a soul lantern, first while it senses no settlement and
  then, once it holds all the monsters it can keep, to see farther: it senses settlements 96 blocks off, and 5 more for
  each block of the spire's column (up to 256), so a lair raids only what its spire lets it sense; break the column and
  its range falls back toward 96, which reaches no starting settlement, until it grows it back (a torch or water left
  in the column does not stop it: the spire grows on past it, and a roof broken under it is grown back too). A lair
  chooses what to
  pay for in order: defenders while its monsters fight someone on its ground or one of them has died there (for 30
  seconds after), a garrison of 4 (counting its raiders away), repairs (one it cannot pay for yet gives way to a new
  monster it can), the spire while it senses no settlement, monsters up to what it can keep,
  nests, the spire on; once it senses a settlement, every block it grows leaves 16 energy for a new monster. A raid
  takes half its monsters in the lair's own mix of zombies and skeletons. The server log tells each change of a lair's
  choice, never the chat. A scout who looks at a lair tells the buildings it saw ("The Hollow lair seen, a spire about
  20 high, 1 nest"), on the station's map; no council reads it. Operators get each lair's state in `fc admin dump` and a
  log record of its choices, raids and monsters' deaths for the tools (`tools/sim.py`, `rolltrack.py`, `warcheck.py`). A
  lair keeps its whole ground loaded, so its monsters walk out with no player near (`war.lairEnergy`; false gives the
  free respawn, the cap growing by one a day, no nests or spire and the 300-block sense, as before).
* **Levels**: completed work earns XP for the NPC that did it; every level grants one capped affix (e.g. faster
  digging, instant sapling regrowth); reloads never re-stack bonuses. Affixes for the newer systems: **Thrifty**
  (gear wears less), **Hardy** (hunger drains slower), **Duelist** (stronger critical hits, melee soldiers),
  **Angler** (a second catch, fishermen) and **Haggler** (lower villager prices, traders).
* **Heroes** (in development, `docs/heroes-v2/`): two of the eight slice heroes ship, **Natsuho Komezaki**, the
  Harbour Cat (a tsundere dock brawler who fights with claws, leaps, climbs and wall-kicks; fisherman duty) and **Hinae
  Shirasuzu**, the White Bell shrine maiden (a support who throws talismans, heals and shields her side; guard duty),
  each with her own animated model, face, sounds, moves, three boss phases and how her lost fights end (both escape).
  Until hero-led factions come, no faction drafts or recruits a hero by itself: an operator gives one with
  `/fc admin hero give natsuho_komezaki <faction>` (`hinae_shirasuzu`; in single player with cheats on), and from then
  on she works her duty, defends her base, counts in her faction's war council and returns 10 minutes after a death. A
  hero fights as a boss against anyone, a player or an NPC alike, with a boss bar near players. **Hero kill feed**: every
  death of a hero, whatever killed it (another hero, a player, an NPC, a monster or terrain), is told in chat to every
  player in vanilla's words with the factions beside the names ("Hinae Shirasuzu (Grove Covenant) tried to swim in lava
  to escape Natsuho Komezaki (Ember Legion)"), following the `showDeathMessages` game rule. Nothing else is: a hero
  killing an NPC, a monster or an animal gives no line, and a player killed by a hero gets vanilla's own death message
  ("Steve was slain by Hinae Shirasuzu (Ember Legion)"). The feed is for the players only: no faction learns anything
  from it. A death by a fall, lava, fire, a magma block, the void,
  drowning, freezing, suffocation, a cactus or a berry bush within 15 s of an enemy's push or blow is that enemy's kill,
  for anyone ("was doomed to fall by"), as vanilla credits a player's. **Terrain is a weapon**: a hero's pushes land
  at full strength wherever they send you, into lava, fire, the void or off a cliff, and a hero aims them: with a push
  ready and you near an edge it walks round to your far side first (that walk, at most 3 s, is the tell), and a grab
  throws you at the nearest deadly edge. It never pushes its own side, nor takes its own body into a hazard (its hops
  and charges stop short). `heroes.edgePlay` false stops the aiming; the pushes stay full strength. **Explosive
  moves**: a hero move that is an explosion by nature (a bomb, a blast, a crashing landing) breaks blocks where it lands
  exactly as vanilla TNT of its power would, a player's house and a faction's wall alike (obsidian and bedrock stand,
  TNT nearby is lit), but the blast itself hurts and pushes nobody: only the move's own damage counts, and its ground
  mark shows how far the blast reaches. A hero never aims one where it would reach its own base. The game rule
  `mobGriefing` false or `heroes.explosiveBlocks` false keeps every block whole. No hero that ships yet has one. Config
  `heroes.killFeed` (an old config's `killFeedMonsters` is dropped when it loads). An exhausted flying hero that lands stands
  and catches its breath before going on.
* **Background simulation** is bounded: base areas and travelling NPCs hold ticking chunk tickets, so factions
  progress away from players without loading the whole map.

All numbers that the spec left open are documented as proposals in [BALANCE.md](BALANCE.md) and most are
configurable.

### Config file

The config is **not** part of this repository: NeoForge creates `config/factionclash-common.toml` inside your
Minecraft instance (or server) folder the first time the game starts with the mod. Edit that file while the game
is closed. A copy with the default values is in [docs/factionclash-common.toml](docs/factionclash-common.toml)
for reference; you can also place it in your `config` folder before the first launch.

## Status

Legend — **U** unit test, **G** in-game GameTest (headless server), **S** observed in the multi-day dedicated
server simulation, **V** seen on a real client (the Xvfb viewer joined to a dedicated server), **—** implemented but
not separately verified, **✗** not implemented.

| Spec area | State | Verified |
|---|---|---|
| §1 Factions, bounded map, join/teleport/respawn, last-faction-standing victory | Implemented (victory rule proposed: faction heart) | S (bases destroyed, a faction eliminated); player join/respawn — (no client was connected) |
| §2 No hunger, nutrition-weighted recruitment, no gear wear, equipment cost, one arrow, finished station at start | Implemented; hunger and gear wear were added later and are on by default (`survival.hunger`, `survival.toolWear` off restore the spec's rule); the one arrow became the arrows in the backpack, each shot using one up, at the owner's request of 2026-11-25 (`docs/design/arrows.md`) | U, G, S |
| §2/§16 Great People (HSR/ZZZ characters), starter hero, 10-minute revival | In development as original heroes (`docs/heroes-v2/`): the hero entity with the test model, given by an operator; it counts as a soldier of its role but is never drafted into a raid, fights with that role's basic attacks, keeps one entity per hero, saves, and returns 10 minutes after a death. It takes its definition from its hero file: boss health against anyone (the same whether a player or an NPC fights it), its stats, role and kit (a fists hero holds no weapon), a name tag `★ Name · title [Fighting 80%]`, lines in chat and in a speech bubble, its own revival time and the revival_rite talent (never under 30 s), and the war councils weigh it by its war power; a hero whose file breaks or goes is dormant (a plain soldier with the neutral look). Its model is animated (idle, walk, run, the katana swing, work clips) with a face that blinks, talks and shows 12 moods, a sash in its faction's colour, glowing phase looks, tools in its hands and less detail far away. Natsuho Komezaki and Hinae Shirasuzu ship with their kits, boss fights and mobility (an operator gives them to a faction), with the hero kill feed in chat; hero-led factions and the other heroes are still to come | U (size, synced fields, revival, face, clips, LOD, sway, mood, timings), G (files, fields, size, raids, uniqueness, a fight, saving, death and return, look, previews, poses, fight flags), S (a dedicated server: give, fight, restart), V (the Xvfb viewer: idle, walk, swing, blink, moods, talk, sash, tools, phase look, LOD) |
| §3 Safe starting bases, roster, supplies once, animals, enchanting setup | Implemented | S (incl. save/reload) |
| §4 Roles: builder, miner, farmer, woodcutter, blacksmith, chef, smelter, scout, swordsman, archer | Implemented | S |
| §4 Roles: animal carer, butcher, fisherman | Implemented (player-like) | G (breeding, culling rules), S |
| §4 Roles: cave explorer, hauler/quartermaster | Implemented | U (survey rules), G (ore sight, torches, sorting), S |
| §4 Roles: crossbowman, axe fighter | Implemented | G (crossbow fire, weapon attack speed) |
| §4 Roles: enchanter | Implemented (vanilla table, real experience from orbs, lapis) | G (table, levels and lapis paid; ore experience reaches the faction; gear choice), S |
| §4 Roles: field medic, TNT expert, rail engineer | ✗ not implemented | — |
| §5–6 Workspaces, mines dug by the miner (spiral shaft, branch mine, tier levels, pickaxe-gated drops) | Implemented (player-like; instead of a fixed hut mine with tiers, each miner chooses its own site and its layers by need and pickaxe) | U (geometry, layer planner, site rules, old-mine migration), G (break times, drops, own shaft and ground ring, aquifers, protected blocks, resting and given-up mines), S |
| §7 Natural cave mining | Implemented (surveyed by explorers, mined by miners; depletion is real ore running out) | U, G, S |
| §8 Tree plots + upgrades, farm, chef | Implemented differently: no plot, fence or upgrades - woodcutters fell and replant the natural trees around the base and keep a grove (player-like woodcutting and farming) | U (tree shape, replanting, grove rules), G (felling and replanting, protected wood, old fences, reloads, grove), S |
| §8 Pens/breeding/butchering, fishing | Implemented (fishing on real water outside the walls, never the farm's irrigation) | U (water and stand rules), G, S |
| §9 Golden apples used by NPCs | Implemented (soldiers carry one; eaten when badly hurt in a fight; blacksmith crafts them) | G |
| §10 Categorised storage, blacksmith batches, soldier armour priority, hauler | Implemented | G (storage, hauler), S |
| §11 Builder projects, staging chest + signs, repairs, player-edit preservation | Implemented (houses, storage expansion) | S |
| §11 Perimeter expansion, outposts, procedural building variety | ✗ | — |
| §12 Scouts, reports, map board, stale sightings, retreat, overdue follow-up | Implemented (chat-based map; villages, pillager outposts and woodland mansions; scouts step aside from monsters, retreating home only when badly hurt or unable to shake them, and from enemy soldiers) | U (escape routes, structure rules), G (stepping aside, retreats, structure sightings), S (before villages, outposts, mansions and stepping aside) |
| §12 Radio / communication tower | ✗ | — |
| §13 Player-equivalent speed, allies pass through each other, stuck recovery (default ≤4 across / ≤2 up-down, configurable), day/night continuity | Implemented | G (4.25 blocks/s; recovery), U, S |
| §14 Mob targeting, half undead damage, civilian flee, creeper jump-back, raids, defence alarm | Implemented | G, S |
| §14 Soldiers against targets they cannot walk up to (gates, breaking players' blocks, building up, waiting out of reach, calling archers, no blows taken twice from one spot, cover, out of a pit) | Implemented | U (reach planner), G (pen, doorway, pillars, waiting, a hole, a pit, a re-blocked doorway, leaving the pen after a long fight, cover, workers, break rules, outsiders' blocks, door repair, a player against a pen's far fence, guards turning from a monster to an intruder, a wounded worker in a pit); **checked live** twice on a dedicated server with a real client as the player (pen, far side of a pen, doorway, 2-high pillar, 1x1 hole and pit); not yet in a multi-day campaign with a real player |
| §14 Field medics, potions | ✗ | — |
| §15 Overworld/Nether dungeons, Nether expeditions, TNT, rails | ✗ (Hollow lairs are the only monster bases) | — |
| §17 Boss reward chests and hero tokens | ✗ | — |
| §18 Work XP, levels, random capped affixes, no re-stacking | Implemented | U, G, S |
| §19 Inspection, station/map info, signs | Implemented (station, map board and NPC screens) | S; screens checked in a real client |
| §20 Persistence, bounded background simulation, no duplication on reload | Implemented (campaigns saved by earlier versions load and convert) | G (incl. old-format mines, tree plots and fishing spots), S (restart comparison) |

Graphical check: a real 1.21.1 client (software OpenGL on a virtual display) joined the test server with the
mod and rendered the bases, blocks, NPC skins, armour and held items, and opened the station and map board
screens (screenshots below; the screens were opened with `/fc info` and `/fc map`, which send the same screens
as right-clicking the blocks). No interactive play session by a human player was performed.

Grove Covenant's base on day 16 of a campaign with this version: no fenced plot or mine hut any more; the woodland
the woodcutter fells and replants grows all around the walls, and the miners' own shafts lie outside them.

![Grove Covenant base](docs/screenshots/grove_covenant_base.png)
![NPCs in the plaza](docs/screenshots/ember_legion_plaza_npcs.png)

The reporting station and world map board screens of the same base, captured in the same real client. The station
lists each self-chosen mine with its layers (height, ore, progress, lengthening rounds) and how deep its shaft goes;
the map legend has the village, pillager outpost and woodland mansion markers scouts now report:

![Reporting station screen](docs/screenshots/station_screen.png)
![World map board screen](docs/screenshots/map_board_screen.png)

## Testing

* `./gradlew test` — 1253 JUnit tests for the pure rules (the Hollow's energy, its buildings' plans, its choice of
  what to buy and the log line that tells it, what a look tells of its buildings; a faction's fall: who has fallen,
  the stamp, a hero's fate (a hero presumed lost dies with its faction too); what
  a faction knows of an enemy base: only a scout's focused recon, good (8 of the 25 yard points and its middle, half a
  minute's watch) and fresh (half a day), the faces counted with no extrapolation, the plan of half again the count
  (none at a lair or in a counter-attack), raised by the soldiers seen away, the target chosen by its plan and not its
  count, and the council's lines with what the sightings add; the enemy heroes a faction knows of (kept for good, the
  newest sighting deciding a hero's faction, one seen to fall out until the standard revival time has passed, then
  "known, assumed home", even one the watch counted and our people saw fall since); the recon scout's instruments as rows of data (the eyes
  72, the vanilla spyglass 96 and never behind a tech level, a later row waiting for its own), the band 61 to 96 a
  spyglass opens with the eyes' columns first and a lair's unchanged, the report's tag; a counter-attack only on a
  recon made since the strike, two thirds in whole soldiers (a party goes against as many counted as it sends,
  whatever the gear), a counter-attack's 3 to 2, the party rule; a raid's plan, a wipe-out given up by it and the party turning home by it, the home edge's band, a miner's shift; and that the war council reads no enemy roster, soldier power, raid party, hero record, lair
  list or true fall, and hero code reads kill credit only for its presentation lines; the roll call: when an away member is missing and presumed
  dead, coming home, who knows a death at once, the trip plans, the faction's lines, old records, a death still unknown
  under the old rule, the council's wait for its raid's news, a day's remote work expected back at nightfall, a hero's own fall, a hero's faction lines heard only
  nearby away from home, and that no faction code reads the kill feed, kill credit or a roster entry's truth; explosive moves: the field's forms, powers, six blasts and
  two TNT, a heavy class and fire only on a fire move, vanilla's ray rule with obsidian kept and water soaking a blast
  up, where a move blasts, the pick never blasting near its own side, the blast's ground disc; terrain as a weapon: the edges round a target as it
  can be hurt by them, the pick's doubling, the walk round to the far side and its 3 s limit, a grab's aim, how far
  a push carries, and the soldiers' edge sense with its 6 blocks when a hero pushes; the hero asset files, read as
  the art generator's own check reads them and giving the same messages: every built-in hero's model, textures, look file, animation and
  timing files present and agreeing, hit markers on their server frames, every animation code the server can send
  resolving, and a moved marker, an over-budget model or a missing eye frame failing; every shipped hero loading
  clean with a unique id; the hero file format, both formats: reading a file with the
  line of every problem, every message the checker can write, thousands of damaged files that must load within every
  limit or be refused, the balance caps and cooldown floors, format 2's moves, boss block, personality and whether a
  hero escapes or fights to the death, the eight slice heroes' kits loading clean, the generated JSON Schema, the
  damage formula, energy, growth and revival time, and the same verdicts as the Python reference checker on the
  example heroes; a hero as a boss: its health against anyone, the per-hit cap and one hurt cooldown per attacker,
  poise and stagger, phases, enrage, the move picker with its opening gap, followups and reactions, the ground marks'
  geometry, escape or last stand in a lost fight, raid or base, an escape from its start (running, cornered, running
  again) to its end, the enrage's share of the +25% cap, a douse's rate, the intro's length, the boss bar's text and the
  three nearest bars a player sees, and each slice hero's reference duel; hero sounds: the sound index read whole, every
  sound a hero map or the cue map names existing, no yield or spare left, every subtitle in the language file, the slice
  heroes' moves, states, passives and weak points matching their sound maps, the class cue of a move and its delay so
  its swell ends on the hit, impacts cycling per shot, the poise crack once per bar, and a spoken line's voice blips
  (syllables, pauses, the question's rise, nothing past the speech bubble); the ability
  core: a move's wind-up, hit ticks and recovery, the slot caps held per use and receiver whoever it is, who each
  effect reaches, marks, damage over time, stat modifiers, shields and freezes with their durations, the forms' cone,
  line, chain, leap, dash, knock-back and pull geometry, cooldowns and charges kept across a save; control and
  behaviour: a stun's immunity from any source, never trimmed, taunts and dispels, passives with their cooldowns,
  chance, re-arm and the loop guard (passive and summon damage, a passive's own effects, 8 firings a second), states
  in the move picker, a hero's target by its focus with no attack tokens, its spacing, and the summon caps; the move
  runner: a move's speed from Haste, Fatigue, Slowness and its attack-speed stat, never shortening a wind-up or a
  recovery under its class minimum, a playback speed the client plays exactly, the plan scaled by it, a timing file's
  hit markers as the hits, which interrupt stops what and gives what back, the move's action code naming its clip,
  the charge, wave, rain, sweep, grab and tether arithmetic, silences, tethers, broken guards and barriers; the boss
  controller: the engaged enemies and the fight clock, the healing's delay, phases that wait for the hero and play one
  transition, their re-arm, each attacker's own hurt cooldown, a ground mark's packed corners and growth; a leader's
  personality and every director number it moves (neutral equals today's), the leader draft, faction names,
  colours, banners, base styles, talent tiers and a hero's war power; a hero's mobility (its numbers by ceiling and
  level, flight stamina, the air budget and altitude ceilings, the leap solver's re-simulation of vanilla's air
  physics, the flight planner over a height map, its jump, gap, drop, climb, chimney and glide links, who can reach
  whom, the way over a hostile wall and out again with the goal inside, the dive form) and its work mastery
  (proficiency, specialties, Presence, every cap, never virtual enchantment levels and an extra loot roll on one drop);
  the game's set of heroes (built-in heroes only, an operator's override merged over one with each problem naming
  its own file and line, and an override that would break its hero left out so the built-in hero still loads), what a definition makes of the hero (its role, its kit with no weapon for a fists hero,
  boss health at a level), what it says and to whom (its own line or a generic one, the placeholders, the rate
  limit, the name tag), the revival time with its floor and the revival_rite tier,
  a hero's hitbox from its model, its synced fields and revival time,
  its face (which frame each plane shows, blink timing, the talking mouth, the mood hold), which animation clip plays
  (a teleport is not running; one clip per motion class; walk and run do not flip about the threshold), the form-scaled animation keys' variable,
  the level of detail by distance, the chain sway, its mood, and the animation timing files, each clip written for the
  controller that plays it; how a soldier reaches a target it cannot walk up to: break,
  build up, undermine or nothing; spiral mine and branch-mine geometry, the mine layer
  planner and the level a helper takes in a shared mine, mine site rules and corridors, the migration of old hut mines, tree shapes and the felling rule, the
  scaffold pillar's column and height for tall trees, the dirt patches a woodcutter digs for one (one block deep, a
  step out from every cell, never beside water, a drop or an earlier patch), branch ends in protected wood, replanting (2x2 for mega spruces and jungle trees) and the grove, fishing water and stand rules including vanilla's open-water test, work zones, scouts'
  escape routes and structure sightings, cave survey walk graph, vanilla experience levels, the vanilla food bar,
  the logistics ledger, food payment, affix caps, XP curve, stuck-recovery selection, scout rules; and the rules of
  arrows that are used up (`docs/design/arrows.md`, all read by the game: the take that keeps a raid reserve, the
  quiver's size, the restock trip, the draw order that never shoots an arrow that would help its target, the
  blacksmith's crafts, its flint session's size and its sidearm order, the trader's budget, the target that cannot
  stall the ranged hire, the ranged hire's stock, the sweep's safety, the run for arrows mid-fight, spare sidearms, the
  spent raider, a raid party's shares of the stock by each pick's own raid quiver, the shortage line).
* `./gradlew verifyHeroAssets` — the hero asset checks alone (`HeroAssetsTest`, `BuiltinHeroesTest`) and, where
  python3 has NumPy and Pillow, the art generator's `herogen build --check --all` and `herogen check --all`.
* `./gradlew checkHeroes` — the hero file checker over `src/main/resources/data/factionclash/heroes` (part of
  `check`; the test rig's, Natsuho's and Hinae's definitions ship, `-PheroDir=<folder>` checks another folder).
* `./gradlew runGameTestServer` — 530 GameTests on a real headless server, including **the Hollow's energy** (a lair
  gathers 1 a pulse by day and 3 at night up to 300; a person's death on its ground gives 10 once, a generic kill
  nothing; its monster carries a kill made away home and gives it only there, a skeleton's arrow is its shooter's kill
  and a dying shooter carries nothing; a monster is bought at its kind's cost within the cap, a skeleton then a zombie
  over 800 ticks of the real cadence, none while the lair is too poor, its spawn cell is blocked or the world is
  peaceful; the energy saved, an old save loading with none; `war.lairEnergy` false keeps the lair of before), **the
  lair's buildings** (a nest grows one block a step in plan order at 2 energy a block, round someone else's block,
  never onto anyone standing in a cell and never floating, and grows a broken block back in its place; workers,
  fighters, stuck NPCs and explosions leave a lair's plan alone, and a fallen lair's buildings are ruins anyone may
  mine; buildings saved with the lair), **the lair's nests** (a lair finds a site in a diagonal corner and grows its
  nest itself, its cap 5 until 48 of the nest's 53 blocks stand and 9 after, the next monster coming out of the nest;
  six blocks broken drop the cap to 5 with the monsters above it living on, and a repair brings it back; two nests take
  turns and the hall is used when both are blocked; no site in a settlement's clearance, a corner with none left alone
  for a day; someone standing in a finished nest's only missing cell does not stop the spawns; the lair's whole ground
  force-loaded, so a monster out of a far nest walks with no player near, only the hall's box with
  `war.lairEnergy` false and nothing after its fall, as the real tickets show, and an old campaign's bases give their
  chunks back; no site whose mouth opens onto a step up, and a monster bought while a nest's mouth is walled or faces
  a step up comes out in the hall), **the lair's watch spire** (with nothing to sense, a lair grows
  its spire on its roof a block a period, the plinth first, and senses 96 plus 5 for each column block, 151 at 11; a
  roof hole gets a root first and someone's dirt in the column is grown round; a torch or water in its cells is grown
  past, but no lantern grows on a torch; a roof broken under it after it began is grown back with it; on a heart near
  the build limit it is complete without the cells above it; a crown broken every period cannot stop a muster; three column blocks broken by a player
  drop as items and cut the sense from 256 to 241, and the lair grows them back before it buys a monster; a settlement
  150 blocks off is raided only once the column reaches 11, a fallen one never, by a zombie and a skeleton from a lair
  of three zombies and two skeletons; at its cap and sensing a settlement, the spire grows on only with 16 energy kept;
  a recon scout sees the lair's yard the same with the spire up; with `war.lairEnergy` false the 300-block sense of
  before, in 3D, whatever spire stands, and a raid party of the first monsters in the roll call), **a lair under
  threat** (an enemy soldier hurting a lair monster on its ground makes the lair buy a monster on each spawn tick to its
  cap and grow nothing meanwhile, for 600 ticks after the last blow; at its cap the threat changes nothing, and a blind
  lair still grows its spire; a survival player threatens it as a soldier does, a creative player does not; a raider
  fighting, a fight off the ground or with the lair 60 blocks away is no threat; a monster killed on the ground is, a
  generic kill is not; the server log tells a change of the lair's choice at most once in 1200 ticks; with
  `war.lairEnergy` false nothing threatens it), **a look at a lair** (a passing look tells the spire about 20 high and
  the nest in sight, not a nest behind a stone screen, no lair from its roof with nothing of the lair in view, and the
  ruins of a fallen one; a recon scout's report keeps the spire it saw through a save and load; the dump reads the
  buildings without marking one complete; a monster's death record names a player, an NPC or an operator's kill),
  **carrying arrows** (an archer
  with no arrow it would shoot at its target, none at all, only Healing arrows or only Harming arrows at a husk,
  fires nothing and fights in melee, and a mixed backpack draws plain at a husk and Harming at a living enemy; an
  archer restocks at the storehouse, special arrows first and never a Healing one, keeps 48 across every kind when it
  unloads, goes at once below 16 and only once to a storehouse it then finds empty; two drafted archers take 36
  between them and leave the reserve of 64; an older save's arrow moves from the old slot into the backpack once,
  even when its tag is loaded twice, and with a full backpack lies at its feet after its first tick, never lost),
  **using arrows up** (each bow shot takes one arrow, the shot can be picked up and the faction counts it, and the
  last one is counted as running dry; a crossbow takes one arrow per bolt, fires a stored charge first and at once,
  and keeps a load it would not shoot at this target and shoots nothing over it; Infinity makes plain arrows free and
  unpickable but a tipped arrow still costs one, and its archer keeps a real arrow, not a Water arrow, as its free
  one; an archer never shoots a Healing arrow, nor Harming at the undead; a bow hero's kit arrow
  stays and its shots, and a crossbow hero's, cannot be picked up), **picking arrows up** (a player touching an
  archer's shot in a wall gets the arrow it was; a worker walking over arrows takes a player's and its faction counts
  it, but leaves a skeleton's, an Infinity shot, one still in the air, one beside its path, a thrown trident, and any
  arrow when its backpack is full), **sweeping arrows** (after a real shot an archer on patrol fetches the arrows in
  its sight within 12 blocks of where its sweep began, and its own shot, but not one behind a wall nor one farther
  off; an archer that never fought and one whose fight was past the 1200-tick window fetch none, nor one with an enemy
  in sight; one sweep a fight, so an arrow laid after it is left), **running out of arrows** (an archer out of arrows
  in a fight runs for its storehouse nearby and comes back to shoot, but not with an enemy within 4 blocks,
  not from 58 blocks off, not to a storehouse it saw empty, and not again for a target its run brought back nothing
  for until it has arrows for it again; it takes a spare sword, never the one a swordsman at home is without, draws
  it with no arrow and lands a
  sword's blow, takes its bow back after the fight, keeps the sword with arrows and an enemy within 6 blocks and
  takes the bow once the enemy is 8 blocks off, keeps its sword at an unload while its cargo goes to the
  storehouse, and a tick of its job in the fight leaves the sword in its hand; a bow that breaks mid-fight gives way to
  the sword, a broken sword gives the bow back, its own Power bow comes back rather than a plain one it picked up, and a
  crossbowman whose crossbow holds a Healing arrow draws its sword and shoots nothing; a raider with neither arrows
  nor a
  sidearm leaves the raid after its fight and goes home, one with a sword marches on), **the council's own
  party** (an archer with no arrows and an iron sword in its backpack counts its sword, one with 15 counts its bow
  only once a share of the stock above the reserve brings it to 16, while what a scout sees of either is still its
  bow; with the stock short the archers left dry are picked last, and the council and an operator's raid send two
  swordsmen and the dry archer with a sword rather than their three best dry archers, never an archer with no arrow
  and no sidearm, though with a spare sword in store the best such archer goes and takes it; the ranged hire wants 49
  arrows an archer would shoot in the storehouse, not counting those carried at home nor Healing arrows), **the
  pen's chickens** (the starting pen's animals are 2
  cows, 2 pigs and 2 chickens; an older save's settlement with an empty pen gets the pair once, kept across a save, a
  pen that keeps a chicken gets none and a destroyed settlement nothing; the carer lures an escaped hen back and
  breeds chickens up to 16, cows still to 8; in a pen of 13 hens the butcher culls 9 and keeps 4, with their raw
  chicken and feathers),
  **the blacksmith's arrows** (the shortage line says the blacksmith fletches only in a base with one that has
  feathers and flint or gravel stored, and otherwise which it has none of; its arrow order
  counts the storehouse's arrows and the quivers at home against the target, is limited by flint and stops at the
  target, comes after swords and before them while the shortage is on; its sidearm order makes a stone sword per
  archer at home without one less the spare ones, a stored sword or an axe in the archer's backpack ending it; a live
  smith crafts 16 arrows and the sword, and the faction counts them; it digs flint out of gravel at its stand with the
  stored Fortune shovel, never a Silk Touch one nor one a builder at home is without, only the flint the feathers need,
  and puts the shovel and the left gravel back; its spot is a free floor cell beside the stand, the most enclosed and
  never one it stands in, and with none free it waits 2400 ticks before it tries again), **the trader's arrows** (the
  shortage line says the trader buys only in a base with one that knows a trading village within its range and has
  something to pay with, and otherwise which it lacks; setting out 32 short of the target, counting an archer's
  quiver at home, the trader's budget is 32 and it packs no flint or feathers, the budget kept across a save; with the
  storehouse filled above the target after that it still buys its 32 from a fletcher, two offers of 16, and stops,
  never taking a spectral or tipped arrow, and its faction counts 32 bought; above the target it sets out with no
  budget and packs the flint and feathers above the 32 kept, and buys none with the storehouse emptied after; with no
  arrows at home the budget is a trip's 128; a budget of 20 buys two offers of 16), **the starting arrows** (a new
  campaign's storehouse holds its 512 in stacks of 64 and no later pass adds more; an older save's settlement gets
  them once on the director's pass, what does not fit owed across a save and delivered once there is room; a lair and
  a ruin get none; the base's arrows are the storehouse's and those in the backpacks of its members at home, not one
  away nor a soldier's own arrow slot, and the shortage line comes on below 128 and goes off only from 192), **focused reconnaissance** (a
  scout takes its council's recon order only at home, at the station or the storehouse, with its 22 dirt, dug from
  open ground at home when the storehouse has none, round the far side of home when its own sapling plot fills the
  target's side; a trip that could not climb a block for want of dirt gives its order back, no side tried and no
  failure counted, and digs again; walks round
  to the gate side facing home, climbs on the axis at the standoff looking after each block, stops two above its first
  good look, watches a minute counting each soldier once by its face, also across a save and reload midway, and not one
  shut indoors; takes the pillar down with every block back in its pack and tells its report first at the station; a
  ring too high for its 20-block cap on both gate sides comes home as "could not see inside", round the base by its
  corner outside the standoff, and the target backs off;
  a patrol below the pillar keeps it up, a hit or a broken block brings it down, good only past 600 ticks; a lair is
  watched from the ground through a gap; a dead scout's report is lost, its order lapses once it goes missing by its
  recon trip's plan and a follow-up scout is wanted; a second scout for an order nobody took; the council's switch: no
  launch on a passing look, which counts nobody, only on a focused recon, "against an empty yard (scout Edrin Cole,
  day N) and no soldier of theirs seen away"; enemy soldiers killed at our walls move no estimate and bring an urgent
  recon, and the counter-attack goes 3 to 2 on it; a weaker bystander does not block it; a blind or stale recon is no
  estimate; a raid party's look is none; ten soldiers send six against six counted and wait on seven; a hero an older
  watch saw is assumed home until our people see her fall; a lair is judged on its monsters with no reserve; an operator's raid says what it
  rests on; old reports load as positions; the sightings: enemy soldiers seen at our walls raise the reserve ("a reserve
  of 2 (2 Grove Covenant soldiers seen at our walls on day N, not seen to fall)"), but not one seen to fall there nor
  one the watch counted; six seen leaving an emptied base hold back a party of three and let four go; an enemy hero
  seen at our walls holds a party back, and one an earlier recon saw though the newest did not, "known, assumed home";
  one seen to fall stays out of the plan until its revival time has passed, then is assumed home again; a scout carries what it met and saw fall
  away, and from its pillar what it saw leaving, and tells it only at the station; a scout killed first tells nothing;
  a raiding hero hunts only the hero its raid's recon saw, or one it sees inside, and gives up a hunt for one it never
  sees after a minute; the spyglass: a hill just beyond the eyes' reach is a vantage only through a spyglass, after
  the eyes' own columns, and the one left when leaves cover the eyes' band; a scout takes the spyglass from the
  storehouse, raises it to its eye for each look of its climb and all through the watch (also across a save and
  reload) with its sword in its backpack, lowers it after, puts it away as it climbs down and reports "with a spyglass"
  from the hill; a look at 80 blocks counts only while the spyglass is raised, not carried nor held lowered; at a lair
  it keeps it in its pack; a scout wades into a pond 1 or 2 blocks deep to build its pillar from the bottom and takes
  every block back, while 3 deep is no vantage; it
  keeps one through unloading and the tag survives a save; the blacksmith forges vanilla's recipe for a scout with
  none; a branch miner keeps the four shards of an amethyst cluster its tunnel uncovers; the operators' view: the dump
  lists each known base's recon, the open orders, the strikes and the plan the council last judged by, the station
  tells the same in the faction's words with no truth in it, and the truth of a watched yard counts its soldiers
  whatever is in sight; the review of the build: a council raids a target its party can beat while another it cannot
  no longer holds it back; a scout whose trip was lost to a retraining takes its order again; a scout given up as lost
  that walks in blind counts its trip once; after an errand home a scout done at the target reports instead of walking
  back out to its corners; no urgent recon before the faction's first raid; a monster's hit knocks a scout off its
  pillar as it would a player, and it falls; a hit knocks a woodcutter off its scaffold as well, and it takes the
  blocks left standing down and finishes the tree; a push that is not a knock-back is not undone on a pillar), **what a faction knows**
  (ruins seen stay ruins when only the yard is seen again; a raid party turns home by its plan and home never gives up a raider still fighting, nor
  pulls one off its party; a party that broke its target's heart brings the ruins home;
  a base razed by another faction is a target until a scout sees its ruins, and a raider sees a fall only near it; a raid
  wiped out unseen is given up at its plan, its raiders missing then, not at three days; a miner crossing the home edge
  twice on one shift keeps one expected return; a cave survey is the faction's only when handed in at the station;
  retraining and the blacksmith see only members at home; a worker away knows the storehouse's food as it last saw it;
  experience picked up away is carried home and dropped at death; the alarm needs someone to see the intruder, or the intruder to be at the heart; a lookout hero's line is heard
  only at home; a lair misses a monster that fell far off only later), **a faction's fall** (a member away in an
  unloaded place dies when its chunk loads and its things drop, at the next tick in a chunk loaded but not ticking too; a
  member of a faction never eliminated lives; a hero dying with its faction mourns nobody dying with it; a hero at
  home dies with the last base without running and is free for good, as are one waiting to rise and one away, the feed
  telling each death once and the away one's stale copy discarded, what it carried dropping where it stood (an older
  copy drops nothing); a hero presumed lost is told dead at the fall, once, whether it is away or in fact loaded; the Hollow's monsters die with its last lair, a
  loaded one on no lair's list and one away when it loads, and a lair monster's death gives up its chunk area; a member
  player dies and is factionless, at once or at its login; a member of an ended campaign dies when it loads in a new one;
  the survivors of a conquest stay enemies; an old save that holds a pact loads), **deaths far from home** (a
  scout killed far away unseen is not known, goes missing past its expected return, is presumed dead and replaced; a
  death near the base or seen from home is known at once; a witness away carries the news home and tells it; a dead
  witness carries nothing; a member player reports what it saw at the station and loses it if it dies; a raider
  presumed dead walks back in and rejoins with its gear beside its replacement; a hero killed far away is learned of
  when it rises at home after its unchanged revival time; old roster entries and factions load; and from their review:
  the war council sends no raid after a party nobody lived to report on until the raid's plan, and plans at once when
  every raider died in sight of home; a death still unknown is known once `farDeathsUnknown` is off; a hero that rises
  unseen where it fell far away tells nobody until it is home; a level gained away is told on coming home; the raid
  party's gathering travels home with it; the station tells who is away, missing and presumed dead; "Adventure" is
  made when a death is known, not when it happens; and from their live check: a raid party whose raiders come home
  one by one, each leaving the party at its storehouse, tells its end with the last one home, and a raider falling back
  wounded carries it home; a fisherman's and a woodcutter's day of remote work is expected back at nightfall plus the
  walk home), **heroes** (checkpoint 2's live check: Hinae heals hurt allies with Purify by her own choice in a fight, and a client logs no hero as dormant before any definitions are read; the review of the
  round's terrain work: a stunned soldier neither drinks its Fire Resistance nor pours its water bucket, as a stunned
  player cannot drink, and drinks once the stun is over; a soldier saved between its water landing's pour and its
  touch-down picks its water up again; a hero among five pushers still gives a soldier its 6-block edge sense; a hero
  that dies beyond a portal rises at home and its own side is not at its base's coordinates in the Nether; explosive moves: a hero's blast breaks exactly the blocks vanilla's TNT of its power breaks with the same random draws, obsidian and bedrock standing and TNT lit, and hurts, moves or destroys no soldier, player or dropped item; a bomber's shot at a wall opens its hole and deals only its own damage, the same to an NPC soldier and a player, and with `mobGriefing` or `heroes.explosiveBlocks` false breaks nothing for the same damage; a rain blasts at most 6 times and a zone once; a bomber never blasts at a target inside its own base, a soldier or a player, and does once the target is outside; terrain is a weapon: a hero's knockback beside lava carries an NPC soldier and a player as far as on open ground and into the lava, a hero walks round a soldier and a player standing near a 20-block drop and pushes them off from the far side (not with no edge near, nor with `heroes.edgePlay` off, where the push is still full strength), a grab throws its target into the lava beside it, a phase shockwave pushes only enemies, a charge sends its target over a cliff or into lava and stops short itself, a raised shield stops a push's damage but not the push, a hop of the hero's own stops short of lava and a hero that rises where it fell rises out of the lava it died in; and the defence, for soldiers and heroes alike: a soldier fighting a hero, or a player with a Knockback sword, beside lava goes round to keep the lava off its back, a soldier and a hero climb out of lava, the soldier drinking its Fire Resistance, and a soldier breaks a 12-block fall with a water bucket; the kill feed: a hero's push into lava, off a height and onto magma is the hero's kill, for an NPC soldier and a player alike, even after vanilla's 5 s, in vanilla's words with both factions, a 15 s old push is no one's, a hero killed by a player, an NPC or lava alone and a player killed by a hero are told, nothing with `showDeathMessages` off; Natsuho and Hinae ship and serve a faction, go dormant without a definition and take an operator's override; from the mobility live check's seams: no ride loop after a broom landing, a downing shows `move.downed` on the tick it lands, a dive's touch-down plays its landing, an exhausted flyer catches its breath until a soldier's or a player's blow, and no move starts on a reach flight, against an NPC and a player alike; from the mobility live check: a chimney link kicks off the walls of a 1-wide shaft and out, a climb ends in a mantle, a glide opens only over a drop under the whole body, and a flyer in a pit takes off to come back, from an NPC archer and a player alike; the review of their mobility: a hero saved in flight, in a dive or on a wall comes back down physically and one saved in an escape runs on, a raider with no way out over a wall goes in only through a gate that opens, an air jump's fall counts from its apex, a failed link is left dead, a flyer that crosses a phase threshold in the air lands before its transition, and sixteen heroes navigate within their tick budget; their fights with mobility: the fight-reach clock brings down a flyer that stays out of reach, a dive lands on its ground mark, a hero out of reach comes back, a flyer and a climber reach an enemy on a pillar top at once, Natsuho escapes over a wall a soldier must go round and Ambrose flies off, from an NPC and a player alike, a hop back from a blow goes away from it, a hero raids over a wall only with a way out and opens the gate from inside, archers shoot a hero in the air first, guards and the home hero intercept a hero raider; their navigation: a leaper leaps a ditch a worker walks round, a leaper and an acrobat jump up a 2-block ledge, a climber climbs up a 6-high wall and down its far face unhurt, a hero climbs a yard's wall while a soldier walks round to the gateway, a leaper leaps a lava channel only with no hostile near, an NPC or a player alike, a flyer flies over a ravine and lands, lands at the edge of loaded terrain and walks on, walks out from under a leaf roof before it takes off, rises clear of a canopy's edge, ends a flight roofed over and walks on, and walks a low tunnel, heroes cross an obstacle course with no more stuck recoveries than a worker, a hero reaches an enemy on a ledge at once, an NPC or a player, and workers keep their own navigation; their mobility: a leap's real arc is the leap solver's to 0.03 blocks after its crouch tell, jump, air-jump, gap, climb and fall numbers grow from level 1 to 20 with every feature there at level 1, a leaper rolls out of a leap while another lands heavily, an acrobat makes two air jumps and drops 12 blocks unhurt, wall kicks climb a chimney, a climber climbs at ladder speed, clings at its limit and lets go when an NPC soldier or a player hits it, a runner sprints while travelling and loses it in a fight against an NPC or a player, a charger walks through cobwebs, a swimmer wades faster and a snow knight never freezes, a broom flyer takes off, flies, lands at 25% stamina and glides down exhausted, arrows from an NPC archer and from a player down a flyer alike, a stagger in the air downs it, a glider steps off a tower and lands unhurt, a flyer's air budget and ceiling are the same in a fight against an NPC and a player, and workers move as before; the shipped hero files load; a hero picks its own moves after the fight's opening gap and runs them through their wind-up, hits and recovery; its melee, combo, cone, line, nova, chain, zone, shot, leap and dash reach exactly their shape and only enemies, never allies, animals or what a wall hides; damage, damage over time through vanilla's hurt cooldown, heals, shields that run out, stat changes, potion effects, knock-back, pull, marks, cleansing, energy and cooldown cuts do what they say; the elements against undead, strays and husks; a hero's projectile sets nothing alight; Natsuho's claw combo, a knock-back and pull, a stat and a potion, a shield and the slot cap give an NPC soldier and a player exactly the same; the ultimate waits for full energy and spends it; cooldowns and energy survive a save; a thrown hero throws from range and a bow hero's arrows count as its basic hits; a hero takes its definition: boss health, stats, kit, role, name tag and its summoned line in a speech bubble, with the dialogue rate limit; a fists hero holds no weapon and fights bare-handed; its health is the same whether a player or an NPC engages it; a badly hurt hero never steps back to eat as a soldier does; a broken or removed definition leaves it dormant and a good one brings it back; `/fc hero reload` applies an override and a changed definition at once; `/fc hero check` reports a broken file; its own revival block and the revival_rite talent shorten its return, never under 30 s; the war council weighs it by its war power; a saved speech bubble is dropped; a hero's synced fields, hitbox and its 1.98 cap; never drafted into a raid party; one entity per hero, a copy from a loaded chunk or a dead copy turned away; it fights, saves and reloads, falls and returns; its look and timings load; a preview copy is never the campaign's hero; a pose drives the synced fields and a played swing is cleared after its clip; fighting draws the weapon for 5 s after the last blow and sets the mood; a hero's stun stops an NPC soldier and a player alike, no attack, shield or item use, with the same immunity from a second stun; a stun breaks a hero's wind-up; a taunt turns a soldier onto the hero and halves the soldier's and the player's blows on anyone else; a dispel takes the helpful part from an NPC and a player; Natsuho's Midnight Frenzy state holds its stats, face and bleed, survives a save and ends on time; summoned wolves fight the hero's foes and vanish on time; passives fire on a hit, a full mark, a hurt from an NPC or a player alike, low health and always, and two heroes' follow-up passives never set each other off; three heroes press one target, NPC or player, with no turn-taking; a skirmisher steps back after its blow and a melee support holds its distance; a fisherman-duty hero catches fish and answers an alarm with its weapon drawn; the aura, rally and mend base abilities, mend healing an NPC and a player alike; combat XP and level growth; a dash stops at a drop and at a wall; a blinded soldier sees 5 blocks; the move runner: a hero's move sets its animation code on the tick its wind-up starts and lands exactly the wind-up of its timing file later, Haste doubles a light move and a heavy one keeps its minimum, a hard knock-back or a lost target stops a wind-up and super armour does not; a combo's strikes land on its clip's markers, a charge runs through an enemy and staggers itself on a wall, a ring rolls past whoever jumps, rain lands its delay after each call, a sweep stops at a wall and its arc, a grab holds a soldier and a player and throws them into the lava beside them, a counter catches a soldier's and a player's blow alike, a barrage aims each shot anew, a barrier blocks its hits, a broken guard keeps a soldier's and a player's shields down alike, a call brings the nearest soldiers, a silence stops a hero's moves and poise staggers it, a tether pulls a soldier and a player back alike, decoys pop at a hit, a channel breaks, and a grab goes through shields; the boss controller: no hit takes more than 12% of a hero's health, a soldier's or a player's alike, the excess going to its poise, and lava is not capped; six soldiers' blows all land in one hurt window while one attacker's spam does not; full poise staggers a hero in its wind-up, holds it 2.5 s taking 25% more, and a player's blows stagger it as a soldier's; a shield raised just in time parries a heavy move, a soldier's or a player's; a phase begins at its threshold with a transition (super armour, a shockwave that pushes a soldier and a player alike, its state and stats after); a fight ends 10 s after its last enemy, a soldier or a player, and the hero heals and re-arms its phases 30 s later; a heavy move's ground mark goes to the players near, grows over its wind-up and is gone at the hit, at an interrupt and at death; a soldier's raised shield draws the same answer as a player's, at the same tick; a hero that escapes when losing breaks off at its threshold from soldiers and from a player at the same health, drops nothing and runs, and its bar shows "fled"; a hero that fights to the death says its last-stand line once and dies to a soldier or a player, its bar showing "fallen"; Natsuho runs from a fight afield, stands at her home and runs once its heart is gone; the boss bar and the title reach a player near and nobody far, at most three bars, and the intro plays once a day; the enrage after its minutes or at once when the heart is attacked, and it ends with the fight; XP orbs and the crest drop only at a death, for a soldier's side or a player, and the soldiers pick the orbs up; snowballs, water, a bell, an enemy's light and a falling critical hit work alike from a soldier and a player; the operator's health, poise, escape and target-state hooks; hero sounds: a heavy move's own wind-up sound at its start and the heavy cue 10 ticks into its 1.3 s wind-up so the swell ends on the hit, against a soldier and a player alike, a light cue at once and none with the cues turned off; every sound event registered at its range; a soldier's parry plays the same cue as a player's; the stagger's break and dizzy stars, and the "fallen" toll in the heads of those who saw the bar, from a soldier's blows and a player's alike; the review of the hero fight code: a state or vanish goes on into its followup, a hero never heals from its food, a kneel is never stretched by a second stagger, a barrier's focus holds its last hit and staggers the hero when killed, a zone bursts through raised shields, an area heal reaches its own radius and a sweep's gift to allies lands without a hit, a creative player never starts a fight, a hero's move on another hero is capped at 12% and the blow that opens a fight keeps its poise, a blow in the recovery from behind with iron lands the same extra for a soldier and a player, an enraged hero waits shorter gaps, two heroes fight each other, a save and a death in a wind-up leave nothing behind, and sixteen heroes fighting stay within their tick budget; and from the live check on a real server: a hero caught far from home fights there, a phase change's line is said right after another line, an enrage does not outlive a reload and the intro plays once a day even across a revival, each against a soldier and a player), **soldiers against a player
  they cannot reach** (open a pen's gate and close it behind them with the cow still in, and walk out through it after
  the fight, also after a fight longer than the gate memory; break a player's block in a broken doorway and never the
  wall, and go straight in once it is broken, but not again and again when the player puts it back; break the block
  under a player on a pillar, build themselves up beside a perch they may not break,
  hit a player one block up without breaking anything, wait out of the player's reach and call the archer when there
  is no way in, then go in once there is; take only a few blows from a player in a 1x1 hole, then keep away; get out
  of a pit in their own yard with the player at the edge, by building up or by the stuck recovery; take
  cover when shot at while waiting; a worker steps out of reach; what a fighter may break and build (a third faction's
  soldier treated as any enemy), and
  that a factionless player's blocks in a base are its soldiers' to break; a broken door put back with no door in
  the storehouse; go round through the gate to a player pressed against the pen's far fence; a guard waiting on a
  monster it cannot get at turns to an intruder, and lets go of one it can neither see nor reach; an archer lets go of
  a target that went far out of its reach; a wounded worker
  shut in a pit with the player gets out), **miners** (digs its own
  shaft and plugs the ground ring around the mouth, digs on through an aquifer and clears a flooded tunnel, goes on
  down a half-dug shaft, never digs protected blocks, finds no site on shallow ground, fetches a better pickaxe for
  a resting mine; a mine set aside keeps only the ground it dug; a second miner helps in a mine at the cap on
  another level with no shared cell, through a reload, leaves a mine that is set aside and takes over one whose
  miner died), **woodcutters** (fells a tree and replants the same
  species, leaves built and protected wood alone, takes down an old fence, resumes a tree after a reload, cuts a
  branch end from below, leaves an unreachable tree for a while, fills the grove from the storehouse and picks the
  flowers first; fells a mega spruce and a tall jungle tree from a dirt scaffold and leaves no log or block behind,
  replants the spruce as a square of four, resumes its scaffold after reloads, comes down it for food, digs its own
  dirt from open grass (one block deep, a step out from every cell, never in the places kept from digging, with a
  shovel it carries) and fells the tall tree with it, digs elsewhere when it cannot get to a patch, leaves tall trees
  alone with no dirt and no ground to dig, leaves
  no log hanging when a climb is cut short, takes down a pillar a dead woodcutter
  left, builds its pillar through a trunk's vines, fells three vanilla giant jungle trees grown from the real feature,
  leaves a tree whose branch end lies by the walls, steps out of a sapling's way before it grows; any NPC left on a
  bare pillar breaks its way down), **fishermen** (never picks farm irrigation, catches at a pond, leaves when the water is gone,
  climbs onto the bank before casting, treasure only in open water, no fisherman hired without water),
  **retraining** (frees the workplace, barren roles, a worker with its tool again is not toolless), **old saves**
  (old mines, tree plots and fishing spots load and convert), **scouts** (walk on past a drowned in a pond, step aside from zombies and keep
  exploring, walk on past a monster that cannot see them, retreat when badly hurt or from enemy soldiers, find
  villages and outposts through loaded chunks only), **faction advancements**
  (single, any-of and all-of requirements; an NPC's diamond makes Diamonds!), **rationing** on and off,
  **critical hits and sweeps**, **shields** (up against an archer, an axe knocks it aside), **wounded withdrawal and
  archer kiting**, **gear wear** (sword per hit,
  armour per hit taken, pickaxe per block, a used-up pickaxe breaking), **hunger** (a hungry NPC eats its bread, not
  rotten flesh, unless starving; only a fed NPC heals), **anvil repair rules** (and no new axe for a woodcutter whose
  axe is only put away while it digs), **digging out** (sealed in
  rock it climbs out by a staircase; on a canopy or a tall trunk it chops its way down; just above its goal it digs
  down; a gap is bridged with exactly one block per step; a miner in a pit beside a settlement's protected floor and
  wall builds itself up beside the edge and walks round to the storehouse), the **enchanter** at a real table (levels and lapis paid,
  nothing without experience), **ore experience** reaching the faction, enchanted-gear choice (Silk Touch loses),
  a cold furnace sending its worker for fuel, cave explorers seeing only visible ore and placing real torches, haulers sorting the storehouse,
  crossbow charging, player attack speeds, golden apples and mined blocks going into the backpack, plus: walking speed, no gear wear, half
  undead damage only, no friendly fire, ranged attacks with effects from the arrows in the backpack, save/reload without affix
  stacking, local stuck recovery, creeper jump-back, mob targeting, full storage never deletes items,
  recruitment payment routes, guards engaging enemies, defence alarm, **player break times** (stone pickaxe on
  stone 12 ticks, iron 8, bare hand 150), **real drops and pickup** (a wooden pickaxe gets nothing from iron
  ore), **breeding by feeding** (two fed cows make a calf; babies can't be fed to breed) and **butcher rules**
  (babies and the breeding stock are spared).
* `tools/sim.py` + `tools/rcon.py` drive a real NeoForge dedicated server over RCON (`/tick sprint`) and print a
  per-day summary of every faction, with a line per Hollow lair (see the source for usage). `tools/rolltrack.py`
  records a live campaign beside the truth and `tools/warcheck.py` reads its folder: launches, the roll call, recons
  and the lairs (`docs/HANDOFF.md` section 4).

### Dedicated-server simulation results (installed jar, NeoForge 21.1.209, fixed seed)

**Focused reconnaissance on a real server** (fresh campaign, same seed, eight days, Natsuho with Ember Legion and Hinae
with Stoneguard, no operator command; `docs/design/recon.md` 18, screenshots in `docs/screenshots/recon/`):
* Every one of the six raids rested on a scout's focused watch, and each settlement raid's count equalled the soldiers in
  the yard at its watch's end ("Launching a raid with 8 soldiers on the Stoneguard settlement ..., against about 3
  defenders and Hinae Shirasuzu (scout Ulric Oakes, day 6) and a reserve of 2"). That raid found Stoneguard's own army
  dead at Ember's walls and ended the faction on day 6.1; two raids failed on what changed after the watch (four
  recruits at Grove, and Natsuho home from fishing at Ember).
* 18 watches from dirt pillars 11 to 20 high (and from the ground at a lair), all good, none of the watchers hurt or
  lost; 6 of 24 orders came home blind, mostly at lairs on the coast (water where a pillar would stand). Only the Grove
  Covenant found amethyst and forged a spyglass (day 3.7); it watched from the same columns as the others.
* Seen there and left open: a new scout whose one dirt search found no ground (most likely because it lay in its own
  faction's woodland) set out with no dirt and could not climb (recon.md 18).

**Deaths far from home: the roll call on a real server** (fresh campaign, same seed, seven days, Natsuho with Ember
Legion and Hinae with Stoneguard; `docs/design/missing_npcs.md` 14, screenshots in `docs/screenshots/rollcall/`):
* A farmer killed at home was known at once ("Pell Grey (Farmer) was killed") and replaced. Scouts killed far away
  where nobody saw it were not known: each went missing at its expedition's bound plus two minutes and was presumed
  dead half a day later (Ember's Edrin Cole, dead at night on day 1, missing early on day 3, presumed dead that
  evening). Three Ember raiders smitten by Hinae at Stoneguard were missing three days later, the raid's own bound.
* A Tide scout held alive far away by the operator went missing, was presumed dead ("Elsa Thorne (Scout) is presumed
  dead (missing since day 2)"; the station: "Away 2; presumed dead: Elsa Thorne (Scout)") and, set free, walked home:
  "Elsa Thorne (Scout), presumed dead, has come back and rejoins".
* Witnesses brought news home: "Nils Stone brings news: Zeno Stone (Swordsman) was killed near 274, -46 on day 2",
  "Nils Grey brings news: Natsuho Komezaki has fallen near 501, 145 on day 7 and returns in 7:33". Natsuho, slain
  unseen in a raid, rose at home: "Natsuho Komezaki fell where none of the faction saw it and returns to Ember Legion
  Keep". Hinae's fall at home was told at once.
* The kill feed printed four lines in seven days, all hero deaths; Hinae's and Natsuho's kills of NPCs printed nothing.
* Of 13 members reported missing, 11 were dead, one was held by the operator and one was a miner truly stuck far out;
  no working member was reported missing. Two fixes came from this run: a raid party that came home one by one never
  told how its raid ended (now the last one home does: "Raid on The Hollow has ended in victory"), and a fisherman
  out from dawn to dusk came within 700 ticks of being called missing (fishermen and woodcutters are now expected back
  at nightfall).
* Seen there: when Stoneguard's garrison left on a raid, Tide and Grove both raided the emptied base within seconds and
  Tide destroyed it; the war council judged an enemy base by that enemy's own roster. Fixed afterwards by the knowledge
  review (`docs/design/knowledge.md`): the council now judges a garrison only by what its scouts and raiders saw.

**Pits and long mine walks (a 15-day campaign, continued from day 15 with the fixes):** two Grove miners had sat
for 8 and 2 days in a hole they had dug into the pad beside the south wall, at the bottom of a 20-block ravine
that runs along it, and a woodcutter had joined them. All three climbed out (pillaring up beside the pad's edge)
and were at the storehouse about 1,000 ticks after the server started, then went back to work. A miner whose tunnel
face lay 73 blocks out along an aquifer had paced at its mine's landing (257 recoveries in a day); it now walks
the tunnel in stretches. Over the next full day the stuck-recovery count of all NPCs fell from 592 to 97, and Grove
brought in 204 raw iron instead of 128 and 96 coal instead of none. A fresh campaign with the same seed now slopes
the ground beside that wall down to the ravine instead of leaving a 20-block drop, and had 199 recoveries after two
days (274 in the run below). Notes: `docs/design/notes/stuck-pits.md`.

**Tall trees in a fresh campaign** (same seed, 14 days; 21 trees grown by hand with `/place feature` 28 to 51 blocks
from a base centre, 17 of them taller than 8):
* 13 of the hand-grown tall trees (mega spruces and pines of 77 to 101 logs, giant jungle trees of 57 to 109, tall
  jungle trees, a fancy oak, a super birch) were felled from dirt pillars 3 to 17 high. No log and no dirt was left,
  and the 2x2 stumps got four saplings each. Those squares grew back into mega trees (bone meal) and were felled
  again: over days 7 to 13, 29 trees taller than 8 were felled from pillars 1 to 19 high (2,109 logs). Every pillar
  came down normally. No woodcutter fell or was hurt up there.
* A base with no dirt left its three tall trees alone for 28,000 ticks, then felled them once given 64 dirt. A
  server restart with a woodcutter 10 blocks up resumed the same pillar.
* Ember Legion's logs in store rose from 2,517 to 3,868 in four days; 4.8 to 5.8 ms per tick.
* Three faults were found and fixed. Vines on giant jungle trunks stopped the climb. A branch end in the margin by the
  walls was left hanging after a felling. A woodcutter standing half in a sapling's column suffocated when an instant
  Regrowth grew the tree.
* One giant jungle tree lost its trunk below its crown with no woodcutter near it (probably fire; still being looked
  into).

**The final check: a fresh campaign with every fix, the east landing and the new scouts** (same seed, eight days,
default config; the drowned rule for scouts came after it):
* **Mines**: 11 mines, every one on a site its miner chose, and no shaft stopped early. Shafts went down through
  aquifers to the diamond layer (y=−54 to −56) at every base. Miners took iron at y=14 to 16, coal near the surface,
  lapis and gold where the stock called for them, and mines whose tunnels could not be lengthened opened extra iron
  layers nearby (y=9, 16 and 23 at Stoneguard).
* **Wood**: the woodcutters felled 247 (Stoneguard), 227 (Grove), 224 (Ember) and 104 (Tide) trees. Tide's base
  stands on the sparse ground where the run below felled only 25 trees in ten days.
* **Fishing**: all four bases fished real water beyond their walls, two in open water; Tide made 357 catches.
* **Scouts**: 173 expeditions. On 23 of them scouts stepped aside from monsters and went on exploring, and 12 ended
  early because of monsters, five of them because of drowned along rivers. On one trip a scout stepped aside 229
  times from drowned swimming by the shore, which led to the drowned rule and the cap of 40 per trip. Tide's scout reported a plains village 8 blocks from its real centre, with 2 traders. The map holds no outpost
  or mansion (the nearest lie 1,300 and 3,700 blocks out), so a scout was set down beside an outpost by hand: it
  reported it, and its base's station listed "pillager outpost 1324 blocks S (keep away)".
* **War**: Ember Legion and Grove Covenant had fallen by day 8, and one of the two Hollow lairs.
* **Performance**: 4.6 to 10.4 ms per tick over the sprints (the busiest days of the war).

**A fresh campaign with the worker redesign** (same seed, ten days, run before the last round of review fixes,
which came out of it, and before the scouts' villages, outposts, mansions and stepping aside):
* **Mines**: every faction's miners chose their own sites outside the walls and dug their own shafts. Ember Legion
  (six miners by day 10) opened five mines with layers at about y=58 to 69 (coal), 14 to 16 (iron), −2 to 0
  (lapis), −16 to −18 (gold) and −54 to −56 (diamonds), worked two of them out, and had 118 diamonds, 389 raw iron
  and 1,092 redstone in store. One of Grove Covenant's shafts stopped at y=42 in an aquifer (fixed: miners now dig
  on through aquifers).
* **Wood**: Ember's woodcutter felled 422 trees (2,063 logs in store on day 10), Tide's 175. Grove's felled only 25
  and its logs ran out: foraging far out, it gave up its own grove trees as unreachable and never fetched the grove
  saplings waiting in storage (fixed: such trees are walked back to and only left for a while, the grove is filled
  from the storehouse, and the grove default went from 8 to 16 saplings).
* **Fishing**: every base found real water beyond its walls (three of the four in open water), none within 8
  blocks of farmland; Tide's fisherman made 160 catches, Ember's 128.
* **Stuck NPCs**: Stoneguard's east gate opened onto a one-block ledge four blocks above a lake, where four NPCs
  were stuck for days (fixed: new bases level a landing outside the east gate).
* **War**: by day 10 both Hollow lairs were destroyed and Tide Alliance and Stoneguard had fallen.

The runs below are **historical**: they used the old layout (a hut mine with fixed tiers, a fenced tree plot,
fishermen at the farm's water channel), which new campaigns no longer have, so the same seed does not reproduce
them.

**Long campaign with an earlier version** — one world, nothing spawned by hand, run to **day 21.6** with about a dozen
server restarts (each one also tested save/reload) while fixes were rolled in:
* **War**: Ember Legion raided The Hollow from day 5; both monster lairs were destroyed by day 11, eliminating The
  Hollow. Ember went on to raid Grove Covenant (11 raids in all). Grove launched its first raid on day ~21. No
  winner yet: the four human factions were all alive with 14–28 NPCs each.
* **Mines**: every faction's mine reached tier 4 (y = −48) and all its infill levels. Once fully worked out (around
  day 12), miners started **lengthening** the branch mines and found new deepslate diamond and iron veins (Grove
  went from 3 to 24 diamonds in two days). Mine output by day 21: Tide 9,600 blocks, Ember 6,700, Stoneguard 5,000
  (its mine lies under a lake and was stuck for 11 days until the dig-out fix, then reached tier 4 and 45 diamonds
  in four days), Grove 4,800.
* **Caves**: explorers surveyed 47 caves (most had no visible ore); cave miners worked 13 of them, mining about
  1,900 blocks, and handed each back once worked out.
* **Wood**: Ember's tree plot reached tier 3 with 3,400 logs, Tide's 1,300. Grove's woodcutter was stuck for 15 days
  waiting for fence wood that only it could bring (fixed: it now cuts more first), then enlarged its plot.
* **Stuck NPCs**: before the dig-out fix a Grove explorer, two scouts and an Ember swordsman stayed frozen for days
  (cave ledge under the base, ravine floor, tree canopy, pocket under the gate). With it, all of them dug their way
  out within one in-game hour and went back to work.
* No equipped tool or armour piece lost durability; max NPC level 14.

**The new campaign continued to day 18 with achievements, logistics and combat behaviour** (same world):
* The factions made their advancements in chat as they went, credited to the NPC that did it ("Grove Covenant has
  made the advancement [Isn't It Iron Pick] (Orla Oakes)", "Ember Legion has made the advancement [Enchanter]
  (Kael Grey)"); Ember had 10 after two days, with A Balanced Diet at 7/40 and Adventuring Time at 6/53.
* Logistics: Stoneguard was told it was out of wood and fuel; Grove went on rationing when its food fell under a
  day's meals and came off it when it recovered (hysteresis keeps that to a change or two a day).
* Ember's raids on Grove mustered at a rally point ("The raid party (3 of 3) has gathered - assault on Grove
  Covenant!") and fell back when beaten ("...beaten back - 1 of 3 soldiers retreat home").

**A new campaign with hunger and tool wear from the start** (fresh world, same seed, Normal difficulty, ten days so
far). This is where locks would show if the systems could deadlock, and the first run found exactly those; they
are fixed and the run went on with them:
* A woodcutter whose axe broke waited for one that needed its own wood → it now fells trees by hand. A miner with
  no pickaxe in a base without cobblestone → the blacksmith falls back to a wooden pickaxe. A wooden pickaxe
  yields no iron ore, so no iron pickaxe, so no tier 3 → wooden pickaxes are upgraded to stone at once, and a
  miner that cannot go deeper lengthens the levels it has. Woodcutters whose plots were still growing waited →
  they walk out to find wild trees. Smelters burnt logs one by one → they make charcoal (8 smelts per log
  instead of 1.5). Fishermen whose rod broke with no string left → retrained like idle miners.
* With those fixes, days 7–10: nobody hungry (average food 18–19, never below 8), food stocks growing
  (Ember 619 → 1,052, Tide 145 → 775, Stoneguard 654 → 854 hunger points), 34–38 NPCs at a time with visible wear
  and broken tools replaced within the day, wood up from 0 at Grove to 319 logs, all four mines producing
  (Stoneguard's, stuck at tier 2 for days, reached tier 3), retraining of idle miners and rodless fishermen.

**The same world continued to day 33** with bridging, miner retraining, the fuel fix and the enchanter:
* The four NPCs of Grove stuck on the far side of a ravine bridged it and got home within a few hundred ticks.
* Idle extra miners took up other jobs (one Ember miner became a swordsman, one Grove miner the missing farmer);
  every base kept exactly the miners it can use.
* Smelters and chefs no longer stood at the workshop when a furnace ran dry; Stoneguard, out of coal and wood for
  a while, showed "No fuel in the storehouse" until its woodcutter (also unstuck in this round) brought logs again.
* All four factions hired an enchanter once the table, lapis and experience were there. In one in-game day they
  enchanted the bases' good gear with vanilla results, for example a Diamond Sword with Sharpness II, an Iron
  Pickaxe with Efficiency III and Unbreaking III, an Iron Chestplate with Protection II and Unbreaking III, a Bow
  with Power II; 18 NPCs were carrying enchanted weapons or tools, none with Silk Touch.
* The war went on: Ember launched 18 raids and Grove 9 (Grove's first ones from day 21); no human faction has
  fallen yet (24–27 NPCs each).

**The hunger-and-wear world continued to day 55** with the war council, scout frontier and the dig-out and fuel
fixes below:
* **The war was decided.** On day ~33 Ember and Grove raided each other at the same time; Ember's 8 soldiers took
  the Grove settlement while Grove's army was away, and Grove was eliminated. Tide and Stoneguard, 320–375 blocks
  from anyone, had never found a rival (scouts stopped at 160 blocks and then re-scouted the same ground), so the
  war stopped. With the scout frontier, Ember's scouts reached 288 blocks on day 44 and found Tide; one raid with
  enchanted diamond swords eliminated Tide (which never had iron). Ember then found Stoneguard; Stoneguard beat
  back its first two raids (Ember lost 22 NPCs to Stoneguard's 10). Two factions left at day 55.
* **Stuck NPCs fixed in this round:** a woodcutter stranded on top of a staircase it had bridged into a ravine
  (out of blocks) walked back and dug up through the cliff; two miners pacing for days in a pit under their base's
  path (which may not be dug) got out; a woodcutter that paced around one wild tree for days (its leftover path
  kept carrying it out of reach) now stops to chop. Recovery hops fell from about 3,700 to about 200 a day.
* **Wood and tools:** woodcutters wore out a stone axe in minutes on leaves and mostly worked bare-handed; now no
  worker is without its tool. Stoneguard, with no coal, burnt every log above 16 and kept a tier-1 plot for 40
  days; with plank fuel and the wood reserve its logs rose from 16 to 55 in a day.
* Food average 18.6, nobody starving; a hurt woodcutter that went back to work at 1 HP and fell to its death led to
  the "eat to heal" rule.

Known rough edges: a few NPCs still need minutes of digging and bridging in very broken terrain; animals can still
slip out of the pen occasionally; fishing has no visible bobber; the enchanter has nothing to do once all good gear
is enchanted (it waits for new gear); a woodcutter with no dirt in its backpack or the storehouse and no flat open ground
to dig it from (bare stone all around) leaves trees taller than 8 logs standing; a base with no ground deep enough for
a mine, or no fishing water, within reach
keeps only a trial miner or fisherman, hired again two days after the last one was retrained.

**Old campaigns load and continue:** the hut mine is migrated (its levels become layers) and keeps being worked,
old tree-plot fences are taken down into storage, and fishermen leave the farm for real water. Documented
fixed-seed results came from the old layout and are historical.

The original project's source, saves and balance numbers were not available, so this is a fresh implementation;
existing old-mod saves are not compatible with it.

## Credits

* **[GeckoLib](https://github.com/bernie-g/geckolib) 4.9.3** by Gecko, Eliot, AzureDoom, DerToaster, Tslat and Witixin
  (MIT licence), the animation engine for the upcoming hero models. Builds from this source embed it inside the mod
  jar (NeoForge jar-in-jar), so there is still only one file to install; its licence text ships in the jar as
  `META-INF/licenses/geckolib-LICENSE.txt`. If another mod brings its own GeckoLib, NeoForge keeps a single copy;
  Faction Clash needs a GeckoLib 4.9.x from 4.9.3 on. The download above was built before GeckoLib was added and does
  not contain it yet.
