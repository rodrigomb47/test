# Vanilla coverage: factions use every vanilla element

**Status:** designed 2026-12-02, then critiqued and revised the same day (section 8, "Critique (2026-11-26)", named
after the request it answers). This is a plan; nothing in it is built. It answers the owner's request of 2026-11-26.
It merges five category audits made on 2026-11-26 (combat, tools, blocks, mobs and structures, food and environment).
Those audits were working notes and are not kept in the repository, so this document stands on its own.
The owner answered its six questions on 2026-12-02 (section 6), as the shorter merged list the lead sent: every row
that waited for one now has its wave, and no row waits for a question. Only what the sent text says is the owner's
decision; what the defence answer leaves open is `strategic_buildings.md` 13's one list (section 6, Q4). The owner's
second answer of the same day closed that list's first point (the home watchtower) and, as the lead reads it (R1 to
R5), its third (what "traps" covers); it added the trapper (`docs/design/trapper.md`), and a separate message added
lava, piston gates and obsidian walls. The rows they touched were updated on 2026-12-02 (section 6, "The second
answer"). On 2026-12-03 the owner answered the five questions of `trapper.md` 11 with one line,
"All the latest questions : default"; the rows that answer touches were updated that day (section 6, "The answer of
2026-12-03").

**Sources:**
- The code was re-read on 2026-12-02 and is cited by file and symbol. Line numbers drift while other workflows edit
  `src/`.
- As of 2026-12-02 the arrows workflow (`docs/design/arrows.md`) is not in the tree: no NPC spends or picks up an arrow
  yet.
- The spyglass rule "only while raised to the eye" is committed (a41ab21).
- Vanilla facts were checked in the decompiled 1.21.1 sources. Anything not checked there is marked *(unverified)*.
- The critique (section 8) re-checked the claims about today's code it could reach, with file and line, and walked
  vanilla's registries (`Items`, `Blocks`, `EntityType`, `Enchantments`, `Potions`, `MobEffects`) for elements the
  inventory missed.

**The sister design:** `docs/design/strategic_buildings.md` (written in the same round) designs the owner's strategic
buildings, the watchtower's vision rule and faction outposts. This document only says which vanilla elements those
buildings hold and when. Building numbers and building questions belong to that document.

## 0. Summary and the principle

The owner, 2026-11-26 (verbatim): "Also to be added in their fitting phase / More building types, not only
workstations but also strategic buildings, like a watchtower that provides a bonus vision to the npc on top of it and
even more bonus to any zoom type tool, spyglass, binocular sniper rifle etc. / Factions may create outposts that are
not a base, more kind of strategic buildings by your design / Also, factions should be able to use and interact with
every element and weapon/tool of vanilla minecraft". This document answers the last sentence.

**What it holds:**
- **An inventory** of the vanilla 1.21.1 elements a faction could use: 280 rows in 21 categories (section 2).
  Each row gives what factions do with the element today, the gap against a player, the proposed use, the role, what
  it needs first, its wave, and its value and effort. Elements that make sense only for the player or the world stay
  in the list as "not for factions", with the reason.
- **A plan in waves** that fit the ROADMAP phases (section 3).
- **The rules every use shares** (section 4).
- **The risks** (section 5) and **six questions** for the owner, all answered on 2026-12-02, plus the defaults decided
  without asking (section 6).

**The principle.** Every row keeps these six rules. A row that would break one is listed with the rule it breaks and
stays out of the plan until the owner decides.

1. **Player-like.** A use is the vanilla use:
   - at a player's speed;
   - with items the NPC carries, which came from the faction's own work, trade or loot;
   - at the vanilla cost (the item spent or worn, its cooldown, its use time).
   NPCs walk. They never teleport, except in stuck recovery. Vanilla's own teleporting items were question Q1, decided
   by the owner on 2026-12-02: portals and gateways yes, ender pearls with a player's costs, chorus fruit no.
2. **Equal treatment.** Vanilla often applies a rule to `Player` only: a tamed animal's owner, a saddle, a boat's
   paddles, villagers' reputation, trial vaults, beacon effects. For each such rule the mod ports it to faction members
   with vanilla's numbers, no more and no less. Where vanilla already treats every living thing the same, the mod adds
   nothing. Today the code has rules that only NPCs get and rules that only players get. Section 5.1 lists them with
   their fixes.
3. **Vanilla is never gated.** No row needs research or a tech level. Phase 6 is named only where a mod item meets its
   vanilla counterpart (3.6): the horse and the bike, the boat and the fishing boat, the elytra and the drone. The
   owner's second answer of 2026-12-02 (section 6) keeps this: "Also, everything is subject to more automatic and
   advanced stuff with in mind of the future tech update". The lead reading R4: each thing comes now in a basic
   vanilla form, and the tech update may add an advanced version beside it, never in its place.
4. **Knowledge.** Each new sense or report reaches only the people who saw or heard it. The faction learns it when one
   of them carries it home (4.5). The war council still judges an enemy only by a focused recon (`docs/design/recon.md`).
   Nothing in this plan lets the council read what an enemy holds in its packs.
5. **A hard defence, no defence tuning** (owner, 2026-11-25). Two markers apply:
   - **(D)** marks a row that makes a base harder to take. These rows waited for Q4. The owner answered it on
     2026-12-02 ("allow them") as sent item 4, which named six things: gatehouses, wall walks, archers outranging from
     height, traps, golems and moats. Those are allowed "at outposts and towers now, and at the main base only together
     with an attack tool that counters each one". The plan reads "together with" as a counter landing in the same wave
     or already there, each pairing checked in a campaign. A (D) row the six do not name (dogs in a garrison, M13;
     cats, M14; a magma gateway floor, U8; falling blocks, X12) keeps its wave as its place, and its defence use stays
     the owner's pick. What the answer leaves open is `strategic_buildings.md` 13's one list (section 6, Q4). The
     owner's second answer of the same day (section 6) adds the trapper's traps and makes the home watchtower a tower
     ("1 default"); a separate message adds defenders' lava, piston gates and obsidian walls under the same rule (as
     the lead reads them, R3 and R5).
   - **(T)** marks one of the further tactics proposed in `docs/design/breaching.md` 13. These stay the owner's
     picks, except the defence side the owner has allowed, under the (D) rule above. Moats are named (Q4). Traps are
     the trapper's, a new specialist (the owner's second answer of 2026-12-02: "there can be a trapper specialist npc,
     that can make traps"; `docs/design/trapper.md`): covered pits, wire and plate traps that fire dispensers, powder
     snow and cobweb traps, dispenser lava traps and TNT bait at a distance, as the lead reading R3 reads it. The
     owner's separate message the same day, "Lava piston gates and obsidian walls is ok too", adds defenders' lava
     pours, piston gates, and obsidian walls and faced gates (the lead reading R5; faced gates the owner's decision
     since 2026-12-03, `trapper.md` 11, question 4; `strategic_buildings.md` 2.3). TNT under a plate or a wire stays out
     everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled). Every attack-side
     tactic stays the owner's pick, and so do ender pearls thrown over a wall: Q1's answer settled pearls as an item and
     for travel, not a raider's throw over a wall. This plan only gives each one its place and prerequisites (3.7).
6. **Additions are named.** Things the owner did not ask for are marked *(addition)*.

**The plan at a glance:**

| Wave | Fits | What | Size |
|---|---|---|---|
| 1A-1G, 1K, 1U | now, beside the built systems | equal-treatment fixes in today's code; the kill credit (1K); the use-item layer (1U); the workshop and the anvil; farm and food; gear choice and small fight uses; water, fire and light; chests in mineshafts and dungeons | 79 rows in 9 batches (1D and 1E in two steps each), mostly small, each with its own campaign check |
| 2A-2C | ROADMAP Phase 2 | the field medic before the Nether (milk, honey, stews, golden apples, an apiary); the TNT expert (`breaching.md`); the rail engineer (rails and minecarts) | three roles, as planned |
| 3A-3F | ROADMAP Phase 3 | the vanilla parts of strategic buildings and outposts; animals, mounts and pack animals; boats; structures and their raids, trial chambers among them; the Nether with brewing; the End and the bosses | the largest wave, in six parts, each built in ordered steps (3.3); G2 and G4 open 3D |
| 4 | Phase 4 | leaders' banners, trims and styles; hero parity for the mace and the trident | small |
| 5 | Phase 5 | low-value polish, such as sleeping NPCs | small |
| none | Phase 6 | nothing vanilla; only the collisions with mod items | none |

**Four things gate most of Phase 3** (3.0):
- **G1:** an NPC's kill counts as a kill for experience and for the loot vanilla gives only to a player's kill. Blaze
  rods, breeze rods and wither skulls depend on it.
- **G2:** the monsters that hunt only players hunt NPCs too.
- **G3:** each vanilla rule typed to `Player` that a use needs is ported, with vanilla's numbers.
- **G4:** monsters spawn only round a player, a world rule (checked). Away from the player, a faction meets only the
  Hollow's monsters and those a structure places when it generates, so gunpowder, string, pearls, slime balls and every
  blaze rod (no chest holds one) are short. Q6 asked how far to port the rule; the owner chose answer (c) on
  2026-12-02. It brings back blaze rods, wither skulls and the structures' own monsters from the start of 3D;
  creepers, endermen, slimes and ghasts stay round the player.

**Additions in this plan:**
- the use-item layer (4.1), built as batch 1U;
- gear picked by the trip's purpose (4.3);
- an apiary (2A);
- a library open to every faction, not only to a talent's (1C);
- an alarm bell at the station (1F);
- written dispatches (3A);
- tripwire alarms at outposts (3A);
- the Nether trader's bartering (3E);
- golems taking the faction's side against enemy soldiers (M17, M18): vanilla's built golems fight only monsters, so
  this goes beyond vanilla ((D); the plan reading of the "golems" that Q4's answer allowed on 2026-12-02, which the
  owner may overrule);
- the cave explorer's archaeology errand (3D);
- the building parts proposed to `strategic_buildings.md`: kennel, stable, dock, trading post, portal post,
  expedition camp and waystation (3A to 3E).

## 1. Coverage today

What factions already use, from the code as of 2026-12-02. A hero on a worker duty runs that worker's job
(`FactionNpc` through `Jobs.create`), so every worker use is a duty hero's too.

| Element | Who uses it | System (file and symbol) | Limit today |
|---|---|---|---|
| Pickaxes, axes, shovels, hoes as work tools | miners, cave miners, woodcutters, builders, farmers, recon scouts digging dirt | `BlockWork.Breaker` (player break speed from the held tool, Efficiency, Haste, Aqua Affinity; drops from the block's loot with the tool, so Silk Touch and Fortune work), `MinerJob`, `WoodcutterJob`, `FarmerJob`, `DirtDig` | a fighter breaks blocks with its weapon |
| Swords, axes as weapons, shields | swordsmen, axe fighters, scouts, butcher, cave explorer | `FactionNpc.doHurtTarget` (vanilla's mob blow plus a jump critical, a sweep on enemies only and weapon wear), `NpcMeleeAttackGoal` (one swing every 20 ticks for every weapon, the owner's choice), shield raised against shooters and between swings, an axe knocks a raised shield aside | no shield on a telegraph; no tool swap |
| Bows and crossbows | archers, crossbowmen | `NpcRangedAttackGoal` (`RANGE` 16, `CROSSBOW_RANGE` 20), `FactionNpc` shots at speed 1.6 (bow) and 2.2 (crossbow); Power, Punch, Flame, Piercing and Quick Charge work | one arrow is never spent (arrows.md changes that); Multishot fires one bolt |
| Armour, leather to diamond | everyone, soldiers first | `Job` equipment pick (head to feet, best by defence), `BlacksmithJob` (iron pieces), `Recruitment` (best stored), `TraderJob` (buys better), wear and anvil repair | no diamond armour forged; no netherite |
| Crafting table | builder, miner, chef, blacksmith | `Crafting` (the mod's own recipe rows) | any log makes oak planks, any planks make oak doors; some crafting happens away from a table |
| Furnaces and the smoker | smelter, chef, hauler | `SmelterJob` (raw iron, gold, copper; charcoal), `FurnaceWork` (checks vanilla's recipe), `ChefJob`/`CookingJob` | no glass, stone or bricks |
| Anvil | blacksmith | `BlacksmithJob` (repair with material, levels from the faction's experience, vanilla's prior-work penalty and 12% anvil damage, "Too Expensive" at 40; a broken anvil is rebuilt from 31 iron, `BlacksmithJob.ANVIL`) | books never applied; no merging |
| Enchanting table and 10 bookshelves | enchanter | `EnchanterJob.candidate` (iron or better tools and weapons, armour, bows, crossbows) | no books, rods, shears, tridents or maces; 10 shelves |
| Fishing rod | fisherman | `FishermanJob` (vanilla's loot table, Lure, Luck of the Sea, open-water treasure on by default, 1 wear per catch, the experience) | the hook never enters the world |
| Shears, buckets on cows, breeding | animal carer, butcher | `AnimalCarerJob` (shears sheep, milks at most once per cow per 6000 ticks, breeds with vanilla foods), `PenJob`, `ButcherJob` | shears never wear; the pen starts with 2 cows and 2 pigs only (`BaseBuilder`) |
| Wheat, carrots, potatoes, beetroot | farmer | `FarmerJob` (breaks ripe crops, replants, re-tills with a hoe that wears) | no other crop |
| Trees, saplings, bone meal | woodcutter | `WoodcutterJob`, `ForestScan`, `Scaffold` (a dirt pillar for tall trees), a grove of 16 saplings fed with bone meal | — |
| Food bar, meals, golden apples | everyone, heroes too (heroes never heal from food) | `NpcHunger`, `FactionNpc.eat` and `isMeal`, `FactionNpc.goldenApple` (eaten under 40% health in a fight) | eating skips the item's own use (5.1) |
| Fire Resistance; the water bucket landing | anyone carrying them | `TerrainSurvival` (drunk in lava or after burning 3 s with no water near; a water bucket poured under a fall of more than 5 blocks and picked up again) | nobody brews Fire Resistance or fills a bucket. The drink spends the potion and puts the bottle in the pack (`TerrainSurvival.drink`): the pattern 4.1 keeps |
| Torches, lanterns, signs, glass panes, beds | blueprint, miners, cave workers, builder | `BaseLayout`, `MineLayout`, `CaveWork`, `BuilderJob` (construction sign); beds count for recruitment, builders craft straw bedrolls | nobody relights or makes glass |
| Doors and fence gates | every NPC; fighters; the carer | vanilla's `OpenDoorGoal` (no faction check, so raiders walk through enemy gates), `OpenGateGoal`, the carer's pen gate | — |
| Chests | everyone | `FactionStorage` (reached from a stand, the lid never opened) | no world chest is ever opened |
| Spyglass | recon scout | `ReconOptics.inUse` (96 blocks only while raised to the eye, else the eyes' 72), `ReconOptic.SPYGLASS` (no tech level), `Crafting.SPYGLASS` (2 copper, an amethyst shard) | the cave miner takes no amethyst cluster |
| Villager trading | trader | `TraderJob.tradeOnce` (one-cost offers, the offer's price with demand, `notifyTrade`, the Haggler affix) | offers with a second cost are skipped; no reputation |
| Structures | scouts | `StructureSightings` (villages, pillager outposts, woodland mansions from chunk data within 48 blocks; no line-of-sight test) | sees through hills |
| Experience orbs | everyone | `FactionNpc` pickup into the faction's pool (`FactionState.xpBank`) | kills give none (G1); Mending never mends |
| Vanilla advancements | the faction | `FactionAchievements` | — |
| Lethal terrain (lava, cliffs, void, powder snow, magma, campfires, berry bushes) | everyone | `EdgeSense`, `TerrainEdges`, `LavaEscapeGoal`, `NpcNavigator` dangerous cells | — |
| Monsters met | everyone; soldiers and guards fight them | the Hollow's zombies and skeletons (`BaseBuilder`: the only monsters the mod spawns); vanilla monsters, which hunt NPCs where `CombatRules.huntsNpcs` adds the goal (M20) | vanilla spawns monsters only near a player, so a faction far from the player meets none but the Hollow's and those a structure places (G4) |
| Vanilla blasts, summoned wolves and golems, weak points to snowballs, water bottles, bells and light | heroes | `HeroBlasts`, `HeroSummons` (target goals replaced by the faction's), `HeroBossEvents` | — |

## 2. The inventory

**How to read the tables:**
- **Today** is from the code; "none" means a search of `src/main/java` found no use.
- **Gap** is what a player can do that a faction cannot.
- **Wave** is the batch in section 3:
  - `1A`-`1G`, `1K`, `1U`: now (1K, the kill credit, and 1U, the use-item layer, were split out of 1A by the critique);
  - `2A`-`2C`: Phase 2;
  - `3A`-`3F`: Phase 3;
  - `4`, `5`: Phases 4 and 5;
  - `built`: nothing is missing;
  - `no`: not for factions, with the reason;
  - `Q1`-`Q6`: waited for that question. The owner answered all six on 2026-12-02 (section 6), so no row carries one
    now;
  - (D): a defence boost; the six things Q4's answer named are allowed at outposts and towers now, and at the main
    base only together with an attack tool that counters each one; the rest stay the owner's pick (section 0, rule 5);
  - (T): a `breaching.md` 13 tactic, the owner's pick, except the defence side the owner allowed: moats (Q4), and
    the trapper's traps, defenders' lava, piston gates and obsidian walls (the second answer and a separate message
    of 2026-12-02, as the lead reads them; section 0, rule 5; 3.7).
- **V/E** is value (H, M, L) and effort (S, M, L).
- **G1-G4** are the gating prerequisites of 3.0.
- **Roles:** existing roles by name. Phase 2's roles are the field medic, the TNT expert and the rail engineer. The
  "lookout" is `strategic_buildings.md`'s *(addition)* (its 5.1), who staffs towers and tower posts; "keepers" staff
  that document's later post kinds. This plan adds no other
  role: dogs and horses go to the animal carer, and bartering goes to the trader.

### 2.1 Weapons, ammunition and shields (W)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| W1 | Swords: tiers, the jump critical, the sweep | Role tool of swordsman, scout, butcher, cave explorer. The blacksmith forges iron ones and one diamond sword at a time, and replaces worn ones. Jump critical +50%; sweep on enemies only (`FactionNpc.doHurtTarget`) | no netherite | keep; netherite at the smithing table (B8) | blacksmith | the Nether | built; 3E | L/S |
| W2 | Axes as weapons; knocking a shield aside | One melee hire in three is an axe fighter. An axe knocks a raised shield aside for 5 s, the same on an NPC and a player | A player aims the axe at a raised shield on purpose. Note: the 20-tick swing beats a player's stone or iron axe (25 or 22 ticks) | An axe fighter takes the enemy with a raised shield first. A swordsman carrying an axe swaps to it for one blow after its target has blocked twice, then swaps back | swordsmen, axe fighters | none | 1E | M/S |
| W3 | Bows | 20-tick draw, speed 1.6, a mob's base damage, 16 blocks; one arrow never spent | A player's full draw flies at 3.0 and reaches as far as the arrow flies; height adds reach | The player's speed and the arrow's real flight, aiming for the drop (Q2: yes, owner 2026-12-02, with the TNT expert; judging it with the launch table is the plan's check). Archers on towers then outrange the ground, as a player there does (3A) | archers | arrows.md | 2B; 3A | H/M |
| W4 | Crossbows: charge, Quick Charge, a held load; the recipe | Charge from vanilla (Quick Charge works); a bolt at 2.2 within 20 blocks; fires as the charge ends. The blacksmith's recipe is 3 sticks, 2 string and 2 iron, with no tripwire hook | A player's bolt flies at 3.15, and a player keeps a crossbow loaded | (1) The recipe becomes vanilla's: 3 sticks, 2 string, 1 iron and a tripwire hook (iron, stick, planks make 2 hooks). (2) A crossbowman on watch keeps its crossbow loaded; the load spends an arrow, as in arrows.md. (3) The player's bolt speed with ranged parity (Q2: yes, owner 2026-12-02), in 2B | blacksmith, crossbowmen | arrows.md for the load | 1A; 1E; 2B | M/S |
| W5 | Arrows; spectral and tipped arrows | Being built by arrows.md: spent, picked up, 512 at the start, fletching, a Harming arrow never shot at the undead, a beneficial one never shot | A player crafts spectral arrows (glowstone) and tipped arrows (8 arrows and a lingering potion) | Found ones are used under arrows.md's rules. Spectral arrows are crafted once glowstone comes home (3E). Tipped arrows need lingering potions, so dragon's breath, so the End (3F) | archers, field medic | arrows.md; the Nether; the End | arrows.md; 3E; 3F | M/S |
| W6 | Firework rockets as crossbow ammunition | none | A rocket with stars hits everyone within 5 blocks in sight | (T) A garrison crossbowman fires a star rocket at three or more raiders bunched at a gate, never with its own side within 6 blocks of the aim. Rockets come from paper and gunpowder, stars from gunpowder and a dye | crossbowmen; the TNT expert crafts | gunpowder, paper (C3) | 2B (T) | M/M |
| W7 | Tridents: stab and throw | No role takes one, and it counts as no weapon in the council's power (`ToolKind.tierOf` gives -1). Trident heroes fight in melee: their throw goal was designed but not built. Vanilla throws only for a player (`TridentItem`) | A player stabs and throws | A guard that finds a trident in store (a drowned's held trident, which drops only after a player's recent hit, so G1 must cover equipment drops; or a trial vault) holds it. Coastal guards throw it as a drowned does at a foe 5 to 20 blocks off and walk to fetch it. Polearm heroes throw (Phase 4) | guards, heroes | a throw goal; touch pickup (arrows.md); G1 and G4 for drowned tridents | 3D; 4 | M/M |
| W8 | The mace and its smash | NPCs have none. Mace heroes fight as axe fighters. Vanilla's smash bonus is a `ServerPlayer`'s only (`MaceItem.hurtEnemy`), yet its fall reset serves any wielder | A player's fall adds damage and knocks back everyone near | Smash parity in `FactionNpc.doHurtTarget` for any wielder, heroes first. An NPC holding a mace and wind charges jumps on a charge and smashes, a player's own trick. Its source: a heavy core from an ominous vault and a breeze rod | heroes; soldiers | G1 (breeze rods); trial chambers (O6) | 4 (heroes); 3D | M/M |
| W9 | Wind charges | Holding one makes the holder a pusher for the edge sense. A wind charge hitting a flying hero adds air poise. Nobody throws one | A player pushes everyone near and works buttons, levers and wooden doors from range (never iron doors). It also launches the player | (T) A raider knocks defenders off a wall walk, or presses the button of an iron gate from range. A defender knocks a climber off. Four come from a breeze rod | soldiers | G1 (breeze rods) | 3D (T) | M/M |
| W10 | Shields | Swordsmen carry one. They raise it while closing on a shooter and between swings. It wears from hits of 3 or more | A player blocks whenever it likes: a hero's wind-up, a lit TNT, a hissing creeper (explosions are blockable) | Raise it on a telegraph: a hero's ground mark or wind-up, or a lit TNT or hissing creeper within 6 blocks, shield toward it. Recon scouts carry a shield on their trips | swordsmen, scouts | none | 1E | M/S |
| W11 | Banners on shields | Shields are plain | A player paints its shield with a banner | The blacksmith paints new shields with the faction's banner (S6). This is presentation, and identification by sight | blacksmith | banners (S6) | 4 | L/S |
| W12 | Mace and trident in the war council's power | `ToolKind.tierOf` gives both -1, so a wielder counts as unarmed | — | Count them by their damage, as swords are counted | — | none | 1E | L/S |
| W13 | Totem of undying | none for NPCs. Vanilla saves any living thing holding a totem in either hand (`LivingEntity.checkTotemDeathProtection`, checked), but no NPC ever holds one: a swordsman's off hand holds its shield. Only evokers drop totems, for any killer (checked) | A player carries one in its off hand into a hard fight | The council hands totems to a raid's heroes and best raiders (4.2). An archer or crossbowman holds it in its free off hand. A swordsman swaps its shield for it under 30% health, once, and back when safe. A rival learns of totems only by seeing one pop, and never counts them (4.4) | heroes, raiders | mansion raids (O5) for the source | 3D (the behaviour lands with its source: no campaign can check it before a totem exists) | H/S |

### 2.2 Armour and wearables (A)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| A1 | Armour tiers, leather to netherite (chainmail only from loot and trades: it has no recipe) | Starting leather. The blacksmith forges iron pieces for combatants, most protective first. Everyone takes the best piece by defence. Recruits get the best stored, and the trader buys better pieces. Wear and anvil repair. The council counts armour points up to 20 | No diamond piece is ever forged, so diamonds pile up; no netherite | The blacksmith forges diamond pieces for soldiers once pickaxes and swords are served (24 diamonds a set). Netherite comes in 3E | blacksmith | the Nether (netherite) | 1B; 3E | M/S |
| A2 | Armour trims | Looted trimmed armour keeps its trim | A player trims at a smithing table | Trims in the faction's colours on soldiers' armour; presentation only | blacksmith | smithing table; templates from structures | 4 | L/S |
| A3 | Turtle helmet | Worn by defence like any helmet. Its 10 s of Water Breathing is a player's only, in the player's tick | equal-treatment trap: the same helmet helps a player and not an NPC | Give any member wearing it the player's effect. Fishermen and coastal guards prefer it. It takes 5 scutes from grown baby turtles | fisherman, guards | scutes (M8) for new ones | 1A (effect); 3B (scutes) | L/S |
| A4 | Leather against freezing; one gold piece against piglins | none. NPC paths never step into powder snow at walking height, but may cross a trench flush with the ground and sink (read, not run, 2026-12-03; `trapper.md` 1.3). Designed rule (PROPOSED, `trapper.md` TP2): NPCs avoid only powder snow their faction knows, enemies only what their people saw | Any leather piece stops freezing for any living thing, and leather boots walk on powder snow. Piglins attack only players without gold | A member whose trip crosses snowy slopes takes one leather piece. Nether parties wear one gold piece once G2 ports the piglins' rule | everyone on those trips | G2 (gold) | 1E; 3E | L/S |
| A5 | Wolf armour | Filed as armour (an `ArmorItem` of type BODY) and skipped by the equipment loop, which looks at head to feet | A player armours its own wolf (only the owner can) | With faction dogs: the carer brushes armadillo scutes (M9), the blacksmith crafts the armour (6 scutes), and the dog's owner fits it | carer, blacksmith | dogs (M13) | 3B | L/S |
| A6 | Horse armour | none | A player armours its horse | Leather armour is crafted and dyed by the blacksmith; iron and better come from chests (O3) | blacksmith | horses (V1) | 3B | L/S |
| A7 | Mob heads and a carved pumpkin worn | none | A worn skull or head halves that mob's detection range, for any wearer (`LivingEntity.getVisibilityPercent`, checked). A carved pumpkin stops an enderman's gaze anger, a player's rule | Not worth a rule of its own. A carved pumpkin for End and Nether parties only if G2 ports the endermen's gaze rule | — | G2 | 3F | L/S |
| A8 | Dyed leather armour | Starting leather is undyed; nothing dyes it | A player dyes leather armour and leather horse armour any colour | Leather pieces in the faction's colour: presentation, and identification by sight, as banners are (S6) | blacksmith | dyes (C10) | 4 | L/S |

### 2.3 Explosives, fire and hazards as weapons (X)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| X1 | TNT | No NPC places or lights it. Designed in `breaching.md` (X1-X6). Planned blocks broken by any blast are queued for repair | A player crafts, places and lights TNT to breach | As `breaching.md`: the TNT expert crafts TNT (5 gunpowder, 4 sand) and breaches on raids. Defenders shoot the carrier and pour water | TNT expert | gunpowder: creepers drop it for any killer but spawn only near a player (G4); dungeon and desert-pyramid chests hold some (1G, O10) | 2B | H/L |
| X2 | Flint and steel; fire on wood | Filed as a tool, never used | Lights TNT, portals and fires | The breacher's lighter (2B) and the portal lighter (3E). (T) Burning an enemy's wooden houses on a raid, never near its own walls; fire spread stays vanilla's (`doFireTick`) | TNT expert, Nether party | none | 2B; 3E; (T) | M/S |
| X3 | Fire charges | none | Light TNT and fire; dispensers fire them | The breacher's second lighter. Defenders light an enemy's wooden ladder or scaffold. Used on a block within reach, never thrown by hand: only dispensers throw them | TNT expert | blaze powder (the Nether) | 3E | L/S |
| X4 | Flame arrows on TNT | Flame works on the arrow. A burning arrow lights only TNT, campfires and candles, never wood | A player lights placed TNT from range. Trap: a mob's burning arrow primes TNT only when `mobGriefing` allows; a player's always does | The breacher lights its own charge from 10 or more blocks. Defenders set off a placed charge while its breacher still stands beside it. The grief check answers for faction NPCs as for a player (`breaching.md` 10) | archers, TNT expert | the TNT expert | 2B | M/S |
| X5 | Minecart with TNT | none; no rails anywhere | Rails into a wall, set off on an activator rail | (T) In a siege: rails laid toward a wall from 20 or more blocks off, with a TNT cart sent down them. It is slow and visible, so defenders break the rails | rail engineer, TNT expert | rails (V8) | 2C (T) | L/M |
| X6 | End crystals as explosives | none; the dragon heroine's crystals are her own design | A crystal placed on obsidian blows up at power 6 when hit | (T) A breacher places obsidian against a wall, a crystal on it, steps clear, and an archer shoots it. Against the vanilla dragon, crystals are destroyed (Z2) | TNT expert, archers | ghast tear, eye of ender | 3F (T) | M/M |
| X7 | Beds in the Nether and the End | Houses have beds; nobody bombs with one. Vanilla: a bed used outside the Overworld blows up at power 5 with fire, and only on a player's use. The blast has no attacker | A player bombs the dragon with beds | (T) On an End raid, a soldier places a bed where the dragon perches and uses it as she lands, with a block between itself and the bed. It needs our own call of the same blast, and a kill credit given for a player's bed blast and an NPC's alike, or for neither | soldiers | the End (3F); G3 | 3F (T) | L/M |
| X8 | Respawn anchor as a bomb | none | A charged anchor used outside the Nether blows up at power 5 | (T) An Overworld charge when TNT is short but crying obsidian and glowstone are in store. Its respawn half is not for factions (I9) | TNT expert | the Nether | 3E (T) | L/M |
| X9 | Lava bucket as a weapon | Nothing pours lava; the smelter refuses it as fuel on purpose | A player pours lava on raiders and picks it up again | (T)(D) Allowed for defenders (the owner, 2026-12-02: "Lava piston gates and obsidian walls is ok too"; the lead reading R5): a guard on a wall walk or in a gatehouse pours it on raiders massed at the wall's foot, never inside its own walls, nothing of its own that burns within 6, and takes the source back; at a main base only within 3 of a gate (who pours is the owner's decision since 2026-12-03, `trapper.md` 11, question 3; these limits are lead defaults, owner may overrule), with the TNT breach (settled) and raiders' water buckets (PROPOSED, `trapper.md` TP7) as counters (`strategic_buildings.md` 2.3, `trapper.md` 3.4). The trapper fills the buckets and builds dispenser lava traps (`trapper.md` TK6). A raider's pour stays the owner's pick; a raider never pours into what it means to loot | defenders, trapper | a gatehouse or wall walk (`strategic_buildings.md`); buckets (K1); `trapper.md` TP7 | 3A (T)(D) | M/M |
| X10 | Powder snow as a trap | Read only as terrain: NPC paths never step into it at walking height, but accept the cell above a trench flush with the ground, so an NPC may sink in one (read, not run, 2026-12-03; `trapper.md` 1.3) | A pit of powder snow freezes anyone without leather boots | (T)(D) Allowed through the trapper (the owner's second answer, 2026-12-02; the lead reading R3): a trench across a lane, flush with the ground (`trapper.md` TK4); at a main base only once raiders whose faction knows it carry leather boots (TP5). Equal treatment: it stays unbuilt until NPCs avoid only powder snow their faction knows (`trapper.md` TP2; 5.1). An enemy's trench is avoided only once its people saw it. `trapper.md` 1.3's GameTest (`trapPowderSnowUnknownNpcSinks`) settles the sinking | trapper | buckets, known powder snow; `trapper.md` TP2, TP5 | 3A (T)(D) | L/M |
| X11 | Dispenser traps, piston gates, TNT cannons | none | Redstone traps and gates | (T)(D) Vanilla, so never behind a tech level: `breaching.md` 13 put piston gates and TNT cannons with Phase 6 until its fix of 2026-12-02 (7.2). Dispenser traps are the trapper's (`trapper.md` TK2, TK3, TK6; the lead reading R3). Piston gates are allowed (the owner, 2026-12-02: "Lava piston gates and obsidian walls is ok too"; the lead reading R5): the builder's gatehouse variant, with the TNT breach as the main-base counter (`strategic_buildings.md` 2.3, ST8). TNT cannons stay the owner's pick. Outposts first, since they have no walls | trapper, builder | redstone (R-rows) | 3A (T)(D) | L/M |
| X12 | Falling blocks as weapons: an anvil or pointed dripstone dropped on a foe, sand or gravel to bury one | none | A player drops anvils and dripstone on foes below | (D) Not planned: a defender's trick of little value beside archers. If ever built, the blocks fall as vanilla's do for anyone | defenders | — | 5 (D) | L/M |

### 2.4 Throwables, signals and banners (S)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| S1 | Snowballs | No NPC throws one. A snowball triggers a hero's snowball weak point from anyone, and on a flier it adds air poise | A player knocks a foe off a ledge, hits blazes for 3, triggers a hero's weak point | Soldiers of a snowy base carry 16, dug with a shovel or left by snow golems. They throw at blazes and at an enemy hero whose snowball weak point their side has seen work. Throwing at an enemy on an edge or pillar, to knock it off, is (T). A thrown snowball flies at vanilla's 1.5 | soldiers | a weak point is known only once seen to trigger (4.5) | 1E; (T) | M/S |
| S2 | Eggs | none; on a flier an egg counts as a snowball | A tiny push, a chance of a chick | Thrown as snowballs are, when the pen's hens lay | soldiers | chickens (arrows.md 5.3) | 1E; (T) | L/S |
| S3 | Ender pearls | none | A player throws one to cross a wall or escape, and takes 5 damage | Yes as an item and for travel, with a player's costs (Q1, owner 2026-12-02). A scout escapes a corner with one (the plan reading of that yes). (T) A raider throws one over an enemy wall: a `breaching.md` 13 tactic, still the owner's pick, not settled by Q1. Vanilla moves a non-player thrower too, but the 5 damage and the endermite chance are only in the player branch (`ThrownEnderpearl.onHit`), so a port adds them. Pearls also make eyes of ender (O7). Wave 3D is the earliest wave 3.7 gives pearls over a wall, once the owner picks it | raiders, scouts | Pearls come from endermen (no player kill needed, but they spawn only near a player, G4, under the owner's answer (c) too) and bartering (N4, 3E; bastion piglins come with the structure) | 3D; (T) | M/M |
| S4 | Goat horns | none | A blown horn is heard 256 blocks off; 7 s cooldown | A lookout on a tower or post blows its horn when it sees enemy soldiers. Every member within 256 blocks hears "a horn at the north tower", one fact and not what was seen, and is alerted: workers outside walk in, and guards take the gate on the post's side (the home tower's horn names no side, lead default). Only a person blows it, and only members who hear it react (the lead reading R2 of the owner's second answer, 2026-12-02; `strategic_buildings.md` 5.2, 5.3). A raid's leader blows the assault. The player hears the same horn | lookout, raid leader | towers and outposts; horns from outpost chests and goats | 3A | M/S |
| S5 | Bells | No base has one. Any ring stuns a hero with the bell weak point within 8 blocks, with no faction check | A ring is heard within 32 (villagers run home) and makes raiders within 48 glow | *(addition, designed in `strategic_buildings.md` ST7)* A bell on the station plaza, rung by the nearest member who heard a call or was told of the alarm, who walks to it. A ring is read from the world, whoever rang it (a hand, an arrow, a wind charge; a TNT or creeper blast never rings it): every member within 32 of it is alerted, players included. No wire runs to it (the lead reading R2 of the owner's second answer, 2026-12-02, with lead defaults; that a ring alerts anyone who hears it, whoever rang it, and that no wire runs to it are the owner's decision since 2026-12-03, `trapper.md` 11, question 5; `strategic_buildings.md` 5.2). The alarm's "told" rule for intruders is unchanged, because the yard's corners lie about 34 blocks from the plaza. Bells at outposts wait until a post keeps more than one on duty (`strategic_buildings.md` 2.2 and 5.3). Never rung with its own bell-weak hero within 8. No recipe: the trader buys one from an armourer, weaponsmith or toolsmith (36 emeralds) | any member; trader | none | 1F; 3A | M/S |
| S6 | Banners | A base's "banner" is a wool block of its colour. `logic/leader/BannerDesign` is pure logic, not read by the game | A player crafts banners, paints them at a loom, hangs them, and marks a map with them | Every base and outpost flies the faction's banner: plain colours first, the leader's design with Phase 4. A scout that sees a banner learns whose ground it is, in plain sight | builder | wool (M3), dyes (C10); a loom (B6) only for Phase 4's patterns | 3A; 4 | M/S |
| S7 | The ominous banner and the ominous bottle | A faction advancement exists. Captains killed by NPCs already drop bottles: the loot has no player-kill condition | A player drinks a bottle to start a village raid or an ominous trial. Both omen rules are a player's | Bottles are kept as trophies or for ominous trials (O6, with its port), and never eaten. Today an NPC would eat one as a 1-point snack and get no Bad Omen (F2). Starting a village raid on purpose is not in this plan (6.1) | — | the use layer (1U) | 1U; 3D | L/S |
| S8 | Other throwables (splash and lingering potions, bottles o' enchanting) | — | — | Potions are P15-P16; the bottle o' enchanting is T23 | — | — | — | — |

### 2.5 Tools (T)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| T1 | Pickaxe: stone and ore | Spiral shafts and branch tunnels at player speed. The blacksmith upgrades miners from stone to iron to diamond | none | keep | miners | — | built | — |
| T2 | The right tool for a block in a fight | Soldiers break what blocks them with whatever is in the main hand (`Pursuit` uses `BlockWork.Breaker`), so a swordsman digs stone with a sword | A player swaps to a pickaxe, axe or shovel, then back. This is an NPC-only handicap | Soldiers and raiders carry a pickaxe in the pack, swap to the best tool for the block, then swap back. It helps breaching, pillaring and digging out | soldiers, raiders | one pickaxe each from the blacksmith | 1E | M/S |
| T3 | Shovel: sand, gravel, clay, snow, dirt | The builder's tool. Woodcutters and recon scouts dig dirt for pillars. Sand and gravel come up only as a miner's junk; gravel gives flint 10% of the time whatever breaks it (`arrows.md` 2) | A player digs sand for glass and gravel for flint | The builder digs sand when the storehouse is short, for glass (B2). Flint and fletching stay `arrows.md`'s | builder | none | 1B | M/S |
| T4 | Shovel: dirt paths; dousing a campfire | Paths are placed by the blueprint | — | Paths from a base to its outposts (presentation). A post's lookout douses a campfire no longer needed | builder, outpost keeper | outposts | 3A | L/S |
| T5 | Hoe: tilling; fast on leaves, hay and moss | The farmer re-tills trampled soil with a hoe that wears | A player tills new land | When food runs short, the farmer tills grass or dirt by water into new plots. The woodcutter swaps to a hoe for leaves | farmer, woodcutter | none | 1D | M/M |
| T6 | Axe: stripping logs; scraping and waxing copper (with honeycomb) | none | A player strips logs and keeps copper clean | Only where a base style asks for it: presentation | builder | base styles (Phase 4) | 4 | L/S |
| T7 | Shears on sheep | The carer shears with shears from the storehouse, but `Sheep.shear` is called directly, so the shears never wear (vanilla wears them by 1). No sheep at the start | equal-treatment trap: an NPC-only saving | Wear the shears by 1 a sheep. Sheep come with leads (M3) | carer | none | 1A | L/S |
| T8 | Shears on leaves, vines, cobwebs, glow lichen, pumpkins, tripwire | none | A player cuts cobwebs, carves pumpkins, and disarms a tripwire. Vanilla disarms it only when a `Player` breaks it | Cave workers cut cobwebs in mineshafts and lairs instead of walking round. The builder carves pumpkins for jack o'lanterns and golem heads. An NPC breaking a tripwire with shears in hand disarms it, as a player does | cave explorer, builder, raiders | none (tripwire: the port) | 1D; 2B | L/S |
| T9 | Brush: archaeology; armadillo scutes | none | A player brushes suspicious sand and gravel: at desert pyramids diamonds, TNT and gunpowder; elsewhere sherds, trims, the sniffer egg | *(addition)* An archaeology errand for the cave explorer at a reported desert pyramid or ruin, brushing slowly as a player must. Most of the loot is for the look; the pyramid's TNT and gunpowder feed the TNT expert. Scutes with dogs (M9) | cave explorer, carer | structure reports; a brush (feather, copper, stick) | 3D; 3B | L/M |
| T10 | Fishing rod: fishing | Built: the cast, vanilla's bite time, Lure and rain, vanilla's loot table with Luck of the Sea and open-water treasure, 1 wear per catch, the experience. The hook entity never enters the world | Fishing from a boat on deep water | Fishing from a boat with 3C | fisherman | boats (V6) | built; 3C | — |
| T11 | Fishing rod: hooking and pulling | Impossible today: no hook entity | A player hooks a foe and pulls it off a wall or into lava | (T) Soldiers and heroes with a rod pull an enemy off a wall top. It works on a player and an NPC alike | soldiers | the hook entity | 2B (T) | M/M |
| T12 | Spyglass | Built: the recon scout takes one from the storehouse and holds it raised while it watches (96 blocks, else 72). The blacksmith crafts it from 2 copper and an amethyst shard. Never behind a tech level | — | Keep. A lookout raising it on a watchtower is `strategic_buildings.md`'s (its 4.3). Still open (HANDOFF 6): the cave miner takes no amethyst cluster | recon scout, lookout | — | built; 3A | — |
| T13 | Compass, recovery compass, lodestone | none | A player finds spawn, its death spot, a marked place | The compass only as an ingredient: maps and explorer-map trades (T15, T16). The recovery compass and lodestone are not for factions: NPCs know their bases, and a hero knows where it fell | blacksmith | — | 3D; no | L/S |
| T14 | Clock | none. The night rule reads the world's time anywhere, so a miner deep underground knows the hour | Underground, a player needs a clock or a trip up | Default (6.1): a miner carries a clock when 4 gold are spare. A harmless convenience otherwise | blacksmith | gold | 1B | L/S |
| T15 | Maps: drawn, copied, banner markers, locator maps | none. The faction's map is the mod's own board, filled from reports. Vanilla draws a map only for a `Player` holder (`MapItem`) | A player's map fills as it walks, and a dropped map can be read by whoever finds it | A scout carries a map that fills as it walks: a port of the player's drawing rule, with the same scale and radius, never more. A dead scout's map, carried home by anyone, tells exactly what it shows, including its banner markers. Player markers stay player-only | scouts | the board (built) | 3D | M/L |
| T16 | Explorer and treasure maps | The trader skips offers with a second cost. A cartographer's map costs emeralds and a compass | A player buys a woodland, monument or trial chambers map | The trader buys a woodland or trial chambers map when the council wants that target and knows none. The faction knows the marked spot, and nothing else, once the trader is home | trader | 1C (second-cost offers), a compass | 3D | M/S |
| T17 | Book and quill; written books | none | A player writes; anyone reads what it finds | *(addition)* Written dispatches. A scout's report travels home as a book: book, ink sac, feather. A scout that dies far away drops it, and an enemy that picks it up and carries it home learns what it says. This is the vanilla step before the radio tower: news is physical. A player can read every captured book, with the same access as an NPC | scouts | ink sacs (M11) | 3A | M/L |
| T18 | Lead | none | A player leads animals home, ties a horse to a fence, leads a llama caravan | The carer leads two wild sheep home, or any species the pen lacks. Horses are tied at outposts; llamas form caravans (V3). A lead takes 4 string and 1 slime ball for 2; slime balls drop for any killer | carer, hauler | slime balls | 1D; 3B | H/M |
| T19 | Name tag | Fishing treasure brings them in; none is used | A player names a mob | Not needed to keep animals: pen animals are persistent. Used to name faction horses and dogs (presentation) | carer | horses, dogs | 3B | L/S |
| T20 | Saddle; carrot on a stick; warped fungus on a stick | none | A player rides | V-rows (V1, V5) | — | — | 3B; 3E | — |
| T21 | Bone meal and the composter | The woodcutter bone-meals its grove; the blacksmith grinds bones | A player bone-meals crops and composts spare plants | The farmer bone-meals crops when food is short and composts spare seeds and saplings in a composter (7 wooden slabs) | farmer | none | 1D | M/S |
| T22 | Bundle | none | Experimental in 1.21.1: behind the `bundle` feature flag | Not for factions in a default world | — | — | no | — |
| T23 | Bottle o' enchanting | none | A player buys bottles from a master cleric and throws them for experience | When the faction's experience is short and emeralds are spare, the trader buys bottles. The enchanter throws them at its table (vanilla's throw, 0.7 at -20°) and the orbs go to it | trader, enchanter | none | 1C | L/S |
| T24 | Glass bottles | One is left after a Fire Resistance drink | A player fills bottles for brewing and honey | Glass comes from the smelter (B2) and bottles from glass (3 make 3). The medic fills them | field medic | glass | 2A; 3E | M/S |

### 2.6 Buckets and fluids (K)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| K1 | Empty bucket | Carers take 2 for milking. No job crafts one and none is in the starter kit | A player crafts one from 3 iron | The blacksmith crafts buckets for the jobs that use them when iron allows | blacksmith | none | 1B | M/S |
| K2 | Water bucket | The water landing is built (`TerrainSurvival`) but nobody fills a bucket, so it rarely fires | A player fills buckets to break falls, put out fire, make a water source, cast obsidian, cross lava | Soldiers, recon scouts and scaffold woodcutters fill one before a trip: they are the ones who fall. The builder pours one on a fire in the base (L6). A miner seals water with it, and casts obsidian for the portal (3E) | fallers, builder, miner | K1 | 1F; 3E | H/S |
| K3 | Lava bucket as fuel | Refused as furnace fuel on purpose (`FurnaceWork`) | 100 items smelted per bucket (20000 ticks of fuel, checked) | The smelter burns lava a miner brought from a pool it found; the bucket comes back empty. Lava as a weapon is X9 (defenders' pours allowed, 2026-12-02) | smelter, miner | K1 | 1F | M/S |
| K4 | Powder snow bucket | none | A trap | X10: the trapper's trench (`trapper.md` TK4) | trapper | known powder snow (`trapper.md` TP2) | 3A (T)(D) | — |
| K5 | Milk bucket | The carer milks at most once per cow per 6000 ticks (vanilla has no wait). Nobody drinks milk | A player drinks milk to clear poison, wither, slowness, mining fatigue, blindness, darkness, Bad Omen, knowing it clears good effects too | Any member carrying milk drinks it when its bad effects outweigh its good ones: never with Fire Resistance in lava, never during Strength in a fight. The medic carries several; the chef bakes cake (F8). The 6000-tick wait goes once milk is used. Vanilla gives the empty bucket back only to a player, so the use layer returns it (4.1) | anyone, field medic, chef | the use layer | 1D; 2A | M/S |
| K6 | Fish, axolotl and tadpole buckets | none | Keep fish; axolotls fight drowned and guardians; frogs make froglights | Axolotls only for a monument raid (O17, late). Fish and tadpole buckets are not for factions: decoration only | — | monuments | 3D (late); no | L/M |

### 2.7 Light, camp, beds and signs (I)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| I1 | Torches | In the starter kit; the blacksmith crafts them; miners and cave workers place them; buildings have them. Nobody relights a broken one | A player lights every dark spot round home | A light round at dusk (L4). Outposts get a ring of torches. A torch placed beside an enemy hero with the light weak point (only an enemy's light counts, so never against its own hero), once its side has seen that weak point trigger (4.5); raiders may do the same to defenders | builder, defenders | none | 1F | M/S |
| I2 | Lanterns; soul torches and soul lanterns | The blueprint places lanterns; no job makes one | A player hangs lanterns; soul fire, soul torches, soul lanterns and soul campfires keep piglins away (`BlockTags.PIGLIN_REPELLENTS`, checked) | Hung where a base style asks for them. Soul torches round a Nether camp | builder | base styles; the Nether | 4; 3E | L/S |
| I3 | Glowstone, sea lanterns, jack o'lanterns, froglights | none | Lights that need no wall | Glowstone after the Nether. Jack o'lanterns from the farm's pumpkins (C2). Sea lanterns after a monument. Froglights are not worth it | builder | — | 3E; 1D | L/S |
| I4 | Campfire: cooking | Only a hazard: pathed round, a lethal edge | A player cooks 4 raw items with no fuel | A field kitchen at an outpost or a raid party's camp. Campfire: 3 logs, 3 sticks, coal. Broken without Silk Touch it drops no campfire, so a camp builds a new one | a camp's keepers, raiders | outposts | 3A | M/S |
| I5 | Campfire: signal fire (on a hay bale) | none | Its tall smoke is drawn on every client | The lookout lights it with flint and steel on seeing enemies and douses it with a shovel. A member with a line of sight to it learns "enemies near post X now" and carries it home; a member at home who sees it calls the alert, naming the post's side (the lead reading R2; `strategic_buildings.md` 5.2). A post with nobody on duty lights none. The reach and the ray are `strategic_buildings.md` 5.3's: the seer's own passing-look range (64), raised on a platform or by a tool in use, never past vanilla's 128. Enemies who see it learn only that the post is alarmed. The smoke exists only on the client, so no NPC may see farther than a player standing there could | lookout | outposts | 3A | H/M |
| I6 | Campfire smoke for bees | none | A player harvests a hive calmly | The apiary (M7) | farmer | — | 2A | — |
| I7 | Beds: housing | Built. Recruitment counts beds; builders craft straw bedrolls | — | Outposts get a few bedrolls (`strategic_buildings.md`) | builder | — | built; 3A | — |
| I8 | Beds: sleeping | No NPC sleeps | A player sleeps and is woken when hurt | Off-duty NPCs sleep at night while lookouts and guards stay up, and are woken by a hit or the alarm. They cannot sleep with monsters near and never skip the night, which only players do. Mostly presentation, with a real effect on night raids | everyone | none | 5 | M/M |
| I9 | Beds and respawn anchors: a spawn point | — | A player sets its spawn | Not for factions: NPCs come back by recruitment, and heroes rise at home by the mod's rule. A member player sets its own spawn as vanilla allows | — | — | no | — |
| I10 | Signs and hanging signs | The blueprint writes signs; the builder keeps the construction sign current | A player writes and reads signs anywhere | Each outpost and tower gets a sign with its name and faction. A scout close enough to read it learns whose it is, in plain sight | builder | outposts | 3A | L/S |

### 2.8 Workstations and storage (B)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| B1 | Crafting table | The mod's own rows in `Crafting`, "with the vanilla recipe ratios". Three slips: (1) any log makes oak planks and any planks make oak doors; (2) the builder crafts repair doors, fences and chests at the storehouse, away from any table; (3) the blacksmith "forges" tools beside the anvil | A player crafts any recipe, keeping the wood's species | Look up the mod's rows in the game's recipe manager, as `FurnaceWork` already does for smelting. Planks and doors then keep their species, and every later row (ladders, scaffolding, banners, lightning rods, buckets) comes from the same place. Craft at the table | every crafter | none | 1B | M/S |
| B2 | Furnace | The smelter smelts raw iron, gold and copper with real fuel, and makes charcoal | A player smelts sand into glass, cobblestone into stone, stone into smooth stone, clay into bricks | The smelter smelts sand into glass when the builder or medic needs it: panes for broken windows (6 glass make 16), bottles. Stone into smooth stone and bricks. The chef uses a free furnace when the smoker has a queue | smelter, chef | sand (T3) | 1B | M/S |
| B3 | Blast furnace | none | Ores in half the time | Once iron is plentiful, set one in the workshop: 5 iron, a furnace, 3 smooth stone | smelter | smooth stone | 1B | L/S |
| B4 | Smoker | Built: the chef cooks there | — | keep | chef | — | built | — |
| B5 | Stonecutter | none; stairs come from 6 cobblestone for 4 | A player cuts 1 cobblestone into 1 stair and stone into bricks 1 for 1 | The builder cuts stairs, slabs and bricks there: a third less stone on stairs | builder | none | 1B | L/S |
| B6 | Loom | none | Banners with patterns | Plain and single-colour banners need no loom: 6 wool and a stick at a crafting table (checked), so S6's banners come in 3A without one. The loom only adds patterns: the leader's `BannerDesign` with Phase 4 | builder | wool, dyes | 4 | M/M |
| B7 | Cartography table | none | Copy, enlarge and lock maps | Not for factions: the mod's board does the map's job | — | — | no | — |
| B8 | Smithing table | none | Netherite upgrades; trims | Netherite (3E, the ROADMAP row); trims (4) | blacksmith | the Nether | 3E; 4 | H/M |
| B9 | Grindstone | none | Join two worn items of a kind (their durability plus 5% of the maximum) and strip every enchantment but curses, for some experience (`GrindstoneMenu`, checked) | When the faction's experience is too low for an anvil repair, join two worn unenchanted tools of a kind; joining strips enchantments, so enchanted ones go to the anvil (B10). Grind looted junk enchantments into experience | blacksmith | none | 1C | L/S |
| B10 | Anvil: books, merging, renaming | Repairs with material only | A player applies books, merges enchanted items, renames | Apply books (E3); merge two worn enchanted items of a kind. Renaming is not for factions (a hero's artifact names are fixed) | blacksmith | none | 1C | H/M |
| B11 | Enchanting table and bookshelves | Built, with 10 shelves | 15 shelves, vanilla's cap (checked), give the level-30 top offer. Only plain bookshelves count: a chiseled bookshelf gives none (`enchantment_power_provider`, checked) | The builder adds five shelves once books exist: paper from sugar cane (C3), leather from the pen | builder, enchanter | C3 | 1C | H/S |
| B12 | Brewing stand | none. The `ALCHEMIST` talent's text waits for Nether wart | A player brews every potion | P-rows. Every faction brews: a talent only improves it (4.7) | field medic | a blaze rod: blazes only, no chest holds one (checked), so G1 and G4 | 3E | H/L |
| B13 | Cauldron | none | Holds water, lava or powder snow; washes dye | The brewer fills bottles from it; the builder washes a wrong banner layer | field medic, builder | brewing | 3E | L/S |
| B14 | Chests | Built storehouse. NPCs reach chests through `FactionStorage` from a stand, never opening the lid | — | An outpost gets one. World chests are O3 | builder | — | built; 3A | — |
| B15 | Barrels | none | A store that opens with a block above it | An outpost's or tower's small store, built into a wall | builder | outposts | 3A | L/S |
| B16 | Trapped chests | none. Vanilla counts only players as openers | A player leaves one over TNT as bait | (T)(D) The trapper's TNT bait (`trapper.md` TK7, 4): a lone trapped chest over TNT, beyond 16 blocks of its own walls box and inside the home area (the owner, 2026-12-02: "leave it at a distance at the base to bait enemies"; the distance is the owner's decision since 2026-12-03, `trapper.md` 11, question 2), written in the trap register. It needs the opener port first: an NPC taking from or looking into a chest counts as an opener while it takes. Not for factions otherwise | trapper | the TNT expert's stock (2B); the opener port and raiders who open a lone chest (`trapper.md` 4.5, TP6) | 3A (T)(D) | M/M |
| B17 | Shulker boxes | none | 27 stacks in one slot, kept when broken | Haulers between far bases and raiders carrying loot home pack it in boxes. Equal: a box keeps its items in an NPC's pack as in a player's | hauler, raiders | shells (End cities) | 3F | M/M |
| B18 | Ender chest | none. The inventory belongs to a player | A player reaches its own 27 slots anywhere | If built: one ender inventory per NPC UUID, never one per faction, which would move goods between bases at once. What an NPC stored is lost to the faction if it dies | — | eyes of ender | 3F (late) | L/M |
| B19 | Crafter (1.21) | none | Crafting on a redstone pulse | Not for factions: hand work is the point. Phase 6's machines are the mod's counterpart, and the crafter stays open, ungated, to anyone | — | — | no | — |
| B20 | Villager workstations (lectern, composter, fletching table, smithing table and the rest as job sites) | none | A player places one by a jobless villager to give it a profession | The trading post sets them (D4) | trader | trading post | 3D | M/M |
| B21 | Furnace recycling: worn iron, gold and chainmail gear | none | A player smelts an iron or gold tool, weapon, armour piece or horse armour, or chainmail, into one nugget (checked) | The smelter melts looted chainmail and golden junk, and gear too worn to repair, into nuggets: iron for buckets and lanterns, gold for golden carrots (F7) and glistering melons (P3) | smelter | none | 5 | L/S |

### 2.9 Redstone, doors, triggers and alarms (R)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| R1 | Doors: wooden, iron, copper | Each gate is a pair of oak doors. Every NPC opens wooden doors through vanilla's `OpenDoorGoal`, with no faction check, so raiders walk through an enemy gate as its own people do: the walls stop monsters, not raiders. Broken doors are put back. No base has an iron door. A raiding hero inside presses a button or lever within 2 blocks of a shut iron gate; soldiers never press one from outside | A player locks raiders out with an iron door and a lever inside | (D) *(addition)* A gatehouse with iron doors, a lever and a stone plate inside, and a gatekeeper (allowed under Q4's answer of 2026-12-02; `strategic_buildings.md` 2.2). Equal treatment: any NPC presses a button placed outside a door, as a player would. Copper doors open by hand, so they are a style choice with no defence change (4) | builder, gatekeeper | breaching (2B), its counter, keeps raids possible | 3A (D); 4 | M/M |
| R2 | Trapdoors | Kept safe from digging; none placed | A trapdoor caps a ladder shaft (it climbs as a ladder) | A tower's ladder ends under a trapdoor. Pit traps are (T)(D), the trapper's covered pit (`trapper.md` TK1) | builder, trapper | ladders (U1) | 3A | L/S |
| R3 | Fence gates | Built: the carer's pen gate; fighters open and shut gates on their path (`OpenGateGoal`) | — | keep; an outpost's pen reuses it | — | — | built | — |
| R4 | Pressure plates | none | Wooden plates sense anything, stone plates only living things. A player walks out over one to open an iron door | A stone plate inside a gatehouse. Plates as trap triggers are (T)(D), the trapper's (`trapper.md` TK3) | builder, trapper | R1 | 3A | L/S |
| R5 | Levers and buttons | A raiding hero presses one (above) | — | The gatehouse lever; a tower lamp's lever (R14) | builder | R1 | 3A | L/S |
| R6 | Tripwires and hooks | none | A wire across an approach, wired to a bell or note block: an alarm in the dark with nobody watching. Shears disarm it only for a player | *(addition)* Tripwire alarms at outposts, posts only and later (`strategic_buildings.md` 2.2; not at the home tower). The trapper strings wire across the paths, wired to its bell or a note block. A tripped wire rings it; the post's staff within hearing (32) hear it and look that way, and a warning starts only if they then see enemies (the lead reading R2, `strategic_buildings.md` 5.2; that they warn only if they then see enemies is the owner's decision since 2026-12-03, `trapper.md` 11, question 5; the 32 and the look are PROPOSED). Home learns only from a signal lit on sight. No wire runs to the home bell (owner, 2026-12-03, `trapper.md` 11, question 5: "A tripwire only rings an outpost's bell"; `strategic_buildings.md` 13). Wire-triggered traps, a covered pit or a dispenser, are the trapper's (`trapper.md` TK1, TK2). An enemy that sees a wire within a few blocks may step over or cut it, as a player would, and never avoids one it did not see. Not a defence boost at a main base if kept to outposts, which have no walls | trapper, a post's lookout | outposts; bells or note blocks | 3A | M/M |
| R7 | Note blocks | none | A chime on a signal | The cheap alarm of an outpost that has no bell yet. Vanilla gives a note block no hearing range for mobs, so the post's staff hear it within a PROPOSED 32, the bell's | a post's lookout | R6 | 3A | L/S |
| R8 | Redstone dust, redstone torches, repeaters | Miners mine redstone ore | A player wires circuits | Only the wiring a building's template lays (a lever to a door, a wire to a bell). NPCs never design circuits | builder | R1-R7 | 3A | L/S |
| R9 | Dispensers, droppers, hoppers | none | Traps; item handling | Dispensers: X11, (T)(D), the trapper's. Hoppers only to unload the rail engineer's carts at the storehouse (2C). Droppers: not for factions (no worker needs one) | trapper, rail engineer | — | 2C; 3A (T)(D); no | L/M |
| R10 | Pistons and sticky pistons | none. The faction heart only reacts to being moved by one | Hidden gates and traps | (T)(D) A piston gate closed from inside by a lever, allowed (the owner, 2026-12-02: "Lava piston gates and obsidian walls is ok too"; the lead reading R5): at outposts and towers now, at a main base with the TNT breach as its counter (`strategic_buildings.md` 2.3, ST8). Vanilla, so never behind a tech level | builder | R1; slime balls (D7) | 3A (T)(D) | L/M |
| R11 | Comparators, observers, daylight detectors | none | Read a container's fill, build auto-farms, light lamps at dusk | Not for factions: NPCs count stock by visiting, harvest by hand, and see the sky | — | — | no | — |
| R12 | Sculk sensors and shriekers | none; the sculk family is kept safe from digging | A sensor hears any entity's vibrations (not a sneaking step, not through wool). A shrieker answers only vibrations a player caused | Late: a sensor under an outpost's door, wired to its bell, hears raiders at night. Sensors drop only with Silk Touch, from the deep dark. Shriekers are not for factions: they react to players only | cave explorer, builder | deep-dark trips | 3D (late); no | L/L |
| R13 | Target blocks, jukeboxes, lecterns | none | A pulse on a hit; music; a book laid open | Not for factions: NPC archers do not train, the mod has no morale, and the station screen already shows the council's plan | — | — | no | — |
| R14 | Copper bulbs | none. Their recipe needs a blaze rod | A lamp that toggles on each pulse | A tower's lamp on its lever, once blaze rods come home; a redstone lamp (glowstone, the Nether too) is the other choice | builder | the Nether | 3E | L/S |

### 2.10 Utility and building blocks (U)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| U1 | Ladders and vines | No NPC climbs: vanilla's pathfinding plans no climb, and only lifts a mob pushed into a ladder. Heroes climb with vanilla's ladder physics. Woodcutters cut vines off their columns | A player climbs ladders and vines in towers and on wall walks, and weeping and twisting vines in the Nether | A ladder link in `NpcNavigator`, as `HeroLinks` gives heroes theirs, so an NPC's path goes up and down at a player's climbing speed. It is the prerequisite of ladder towers and wall walks (the first tower, `strategic_buildings.md` 3.1, climbs an inner stair instead); the same link climbs vines, and the Nether's weeping and twisting vines in 3E. A ladder takes 7 sticks for 3. Scaling an enemy wall with ladders is (T) | every NPC | the navigator link | 3A | H/M |
| U2 | Scaffolding | none. Woodcutters and recon scouts climb dirt pillars, and the recon live check found scouts short of dirt | A player raises scaffolding fast and takes a whole column down with one break. It stands 7 out from a support | Woodcutters' tall-tree columns, recon columns and builders' tower work use scaffolding when the faction has bamboo: quicker, one break to clear, no dirt (the recon question in 7.1). Needs bamboo gathering (C4) and a scaffolding climb mode in `PillarClimb` | woodcutter, recon scout, builder | C4; the climb mode | 3A | M/M |
| U3 | Glass, panes, tinted glass | Windows are glass panes, accepted for repairs, but nobody makes glass, so a broken window waits. Every NPC eye test rays against collision shapes (`BaseWatch.clear`, `hasLineOfSight`), so glass and panes blind NPCs while a player sees through them | equal-treatment trap | Glass from the smelter now (B2). Sight through glass and panes, now (Q3: yes, owner 2026-12-02), and through iron bars (the plan reading of that yes), as an equal-treatment fix in built code (1A); shooting and ranged target choice keep the collision ray, and the recon coverage tables of `recon.md` 3.3 are re-run | smelter; everyone's eyes | none | 1A; 1B | M/M |
| U4 | Lightning rods | none. HANDOFF records a giant tree's trunk lost with nobody near, most likely fire in a storm | A rod draws lightning within 128 blocks | The builder sets one on the station roof and on each wooden tower (3 copper, mined and smelted today) | builder | none | 1F | L/S |
| U5 | Beacons | none. Vanilla gives the effects to players only, within 10 plus 10 per pyramid level | equal-treatment trap | After the Wither raid, the builder raises a pyramid at the capital and the leader picks the effect: Haste for workers or Resistance for the garrison. The port gives it to every NPC and hero in range, friend or enemy, as vanilla gives it to any player there. The beam reveals nothing beyond the sight rule | builder | the nether star (N9) | 3F | M/M |
| U6 | Conduits | none. Effects for players only, in water or rain | equal-treatment trap | Not for factions until a job works under water | — | — | no | L/M |
| U7 | Slime and honey blocks | none | Slime: no fall damage, a bounce. Honey slows and sticks | A slime block at a tower's foot, so a guard jumps down at once (9 slime balls). Honey: not for factions | builder | slime balls | 3A; no | L/S |
| U8 | Magma blocks; soul sand bubble columns | Magma is a lethal edge, pathed round | A burning floor; bubble lifts and dragging moats | (D) A magma gateway floor or a dragging moat. The dragging moat (water over magma or soul sand, `strategic_buildings.md` 2.2's magma or bubble ditch) counts as one of the "moats" Q4's answer named only as the plan reading; the magma gateway floor is no moat, and its defence use stays the owner's pick (section 0, rule 5; `strategic_buildings.md` 13, reading 3). A soul sand lift in a seaside tower (rare) | builder | the Nether | 3E (D) | L/S |
| U9 | Ice, packed ice, blue ice | Ice is avoided as a mine site and a fishing stand | Ice roads for fast boats | An ice road between two far bases of one faction | builder, hauler | boats (V6), Silk Touch, a frozen biome | 3C (late) | L/L |
| U10 | Hay bales | none | Store wheat, soften a fall, base a signal fire, feed horses | Wheat stored as bales when the chest is full; a bale at a tower's ladder foot; the signal fire's base (I5); horse and llama food | farmer, builder | none | 1D; 3A | L/S |
| U11 | Obsidian and crying obsidian | Only an advancement | Portals, enchanting tables, ender chests, beacons; blast-proof walls | The portal frame (N1). Obsidian walls and faced gates are (T)(D), allowed (the owner, 2026-12-02; the lead reading R5, faced gates a lead default until 2026-12-03, since then the owner's decision, `trapper.md` 11, question 4): the builder faces them (`strategic_buildings.md` 2.3, ST9); at a main base a faced gate with the TNT breach as its counter, a full ring only once the pickaxe breach exists (`trapper.md` TP8) | miner, builder | a diamond pickaxe or casting (L9) | 3E | M/M |
| U12 | Monster spawners (dungeons, mineshafts) | Kept safe as block entities. Vanilla runs a spawner only with a player within 16 blocks | A player lights or breaks a spawner, or farms it | Loot the dungeon's chests (O9). What a spawner does near a member was Q6 (G4); the owner chose answer (c) on 2026-12-02: a member within 16 wakes a spawner as a player does, from the start of 3D. Then a miner within 16 wakes it as a player would, and breaks it with its pickaxe or keeps clear. Until 3D: left alone (5.1) | miners, cave explorers | G4's answer (c), at the start of 3D | 1G; 3D | M/S |
| U13 | Decorative blocks and entities: paintings, item frames (glow ones too, and glow ink on signs), armour stands, flower pots, decorated pots, candles, carpets, coral, moss, dripstone | none | Decoration; a painting hides a doorway; armour on a stand | Not for factions, except where a base style uses them (Phase 4, presentation). Candles are lit by Flame arrows (X4) | builder | base styles | 4; no | L/S |
| U14 | Building materials: stone kinds (granite, diorite, andesite, tuff, calcite, deepslate, blackstone, basalt), bricks, terracotta and glazed terracotta, concrete and its powder, sandstone, mud and mud bricks, prismarine, purpur, quartz blocks, copper blocks and grates, wool, the wood kinds, bamboo mosaic, stained glass, chains, end rods, iron bars | The starting settlement is placed from the faction's style blocks. The builder builds houses and storage from its project plans | A player builds with anything it mines, crafts or smelts | The builder uses whatever a building's template and the leader's base style ask for, mined or crafted at player speed: concrete from powder set in water, terracotta smelted from clay, copper waxed or left to weather (T6). Bedrock and reinforced deepslate cannot be had in survival: not for factions | builder, miners | procedural buildings (ROADMAP Phase 3); base styles (Phase 4) | 3A; 4 | M/M |
| U15 | Storage blocks: iron, gold, copper, diamond, emerald, lapis, redstone, coal and raw-ore blocks; bone and slime blocks | The chef burns a stored coal block and the logistics count one as 9 coal (`CookingJob`, `Logistics`); nobody crafts any | A player packs 9 into one block to save chest room; a coal block burns 16000 ticks, 80 items (checked) | The storehouse packs ingots and coal into blocks when its chests are full, and unpacks them on demand. A beacon's pyramid (U5) and an iron golem (M17) need the blocks anyway | blacksmith, hauler | none | 5 | L/S |
| U16 | Sponges | none | A sponge soaks up the water round it; a wet one dries in a furnace (checked). Only ocean monuments hold them *(unverified: their elder guardians' drop)* | With a monument raid (O17): miners dry a flooded face instead of plugging it | miners | O17 | 3D (late) | L/S |

### 2.11 Food and cooking (F)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| F1 | The hunger system | Built: a player's food bar, rule for rule (`NpcHunger`). Its costs are paid the vanilla way, plus a flat work cost standing in for sprinting. Heroes never heal from food | A player's sprint costs 0.1 a metre | keep | everyone | — | built | — |
| F2 | Eating and drinking through the item's own use | `FactionNpc.eat` runs vanilla's `LivingEntity.eat` and adds only the food's listed effects; the item's own finishing never runs. So: (1) no bowl comes back from a stew; (2) honey cures nothing; (3) a suspicious stew loses its effect; (4) chorus fruit is a meal (`isMeal` keeps it) with no teleport; (5) the ominous bottle, a 1-point food, would be eaten as a snack with no Bad Omen and is counted as recruitment food (`Recruitment.isRecruitFood`) | equal-treatment trap (latent: these items rarely reach NPC hands yet) | Eat and drink through vanilla's `startUsingItem`: vanilla's `completeUsingItem` runs the item's own `finishUsingItem` for any living entity (checked), so honey's cure, milk's clear and a potion's effects come exactly. The potion is the exception to its cost: `PotionItem.finishUsingItem` spends it only for a player, so the layer spends it (4.1). Vanilla returns the container (bowl, bottle, bucket) only to a player, so the use layer returns it (4.1). Never eat or pay with chorus fruit or the ominous bottle | everyone | the use layer (4.1) | 1U | M/S |
| F3 | Meals chosen by the trip | Built: meals packed at the storehouse, most filling first; raw meat, fish and potatoes are never packed | A player packs dense food for a long walk and fast food for a fight | Golden carrots or cooked meat for long trips (scouts, recons, raids, far miners, Nether parties). Dried kelp as fight snacks. The trip's plan is already known (`Job.tripPlanTicks`) | everyone | F7, F12 | 1D | M/S |
| F4 | Bread and cooked food | Built: the chef bakes bread and smokes raw food | — | keep | chef | — | built | — |
| F5 | Golden apples | Built: crafted while there are fewer than one per two soldiers; eaten under 40% in a fight; never a meal or recruitment pay | — | keep; the medic hands them out (2A) | soldiers, field medic | — | built; 2A | — |
| F6 | Enchanted golden apple | Kept out of meals; never eaten | A player eats one before a hard fight | Eaten ahead of a golden apple in a hero fight or a boss fight. Found only as loot | soldiers, heroes | loot: mineshaft and dungeon chests (1G, checked) | 1D, after 1G | L/S |
| F7 | Golden carrot | none | A player's best everyday food (6 food, saturation modifier 1.2) | The blacksmith crafts golden carrots (8 gold nuggets round a carrot) for long trips when gold is spare | blacksmith | gold | 1D | M/S |
| F8 | Cake, pumpkin pie, cookies | none | A placed cake gives 7 slices to anyone who passes | The chef bakes a cake (3 milk, 2 sugar, an egg, 3 wheat, the buckets back) and places it in the hall: eaten by anyone at home, players too. Pies from the stem row's pumpkins. Cookies are not worth a recipe | chef | C3 (sugar), eggs (arrows.md 5.3) | 1D; 5 | L/S |
| F9 | Stews and soups: mushroom, beetroot, rabbit | none | 6 to 10 food in a bowl, the bowl back | The chef makes beetroot soup (6 beetroots and a bowl) and mushroom stew once bowls come back (F2) | chef | F2 | 1D | L/S |
| F10 | Suspicious stew | Kept out of meals as harmful | A cheap effect from a flower: oxeye daisy Regeneration, dandelion Saturation, allium Fire Resistance | Before brewing, the medic cooks oxeye daisy stews as a heal and dandelion stews as trip food. Harmful flowers are never used | field medic | F2; flowers (C10) | 2A | M/S |
| F11 | Honey bottle | none | 6 food that cures poison | The medic and anyone poisoned drink it. It keeps good effects, so it beats milk while a potion runs | field medic | the apiary (M7); F2 | 2A | M/S |
| F12 | Kelp, dried kelp, dried kelp blocks | The chef smokes kelp if any is stored; nobody gathers it | A player farms kelp, eats dried kelp fast, burns dried kelp blocks as fuel (4001 ticks, 20 items, checked) | The fisherman cuts kelp in reach of its stand; the chef dries it; the smelter burns kelp blocks when coal is short. A coastal base's answer to a coal shortage | fisherman, chef, smelter | none | 1D | L/S |
| F13 | Harmful foods: rotten flesh, spider eye, poisonous potato, raw chicken, pufferfish | Built: eaten only when starving; never paid in recruitment | A player keeps spider eyes and pufferfish for brewing | Once the faction brews, they are brewing stock, kept out of meals | — | brewing | 3E | L/S |
| F14 | Chorus fruit | A meal without its teleport (F2) | A player eats it to jump up to 8 blocks at random | Never a meal, and never an escape item (Q1: no, owner 2026-12-02). Popped chorus fruit for purpur after the End | — | — | 1U; 3F | L/S |
| F15 | Sweet and glow berries | Dangerous cells and a thorny edge | A player picks berries without breaking the bush and plants hedges | The farmer picks wild berries in the work belt when food is short. A berry hedge is (T)(D) | farmer | none | 1D | L/S |

### 2.12 Crops and plants (C)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| C1 | Wheat, carrots, potatoes, beetroot | Built (`FarmerJob`) | A player extends its fields and farms at an outpost | When the director reports a food shortage, the farmer tills a second plot (T5). An outpost keeps a small plot (`strategic_buildings.md`) | farmer | none | 1D | M/M |
| C2 | Melons and pumpkins | Chickens eat their seeds; the trader sells them; nobody plants them | A stem row gives fruit with no replanting | The farmer keeps a stem row beside the field, from wild seeds a scout or woodcutter brings home. Melon slices are food. Pumpkins go to pies, jack o'lanterns and golem heads | farmer | wild seeds | 1D | M/S |
| C3 | Sugar cane | none | Sugar (cake, pie, Swiftness, fermented spider eyes) and paper (books, maps, rockets) | The farmer plants cane along the farm's water channel from wild cane brought home, and cuts all but the bottom block. Paper and leather make books, books make shelves (B11). One of the most useful small additions | farmer | wild cane | 1C | H/S |
| C4 | Bamboo | none | Scaffolding, fuel, sticks | Where bamboo grows, the woodcutter cuts it as cane is cut. Its use is scaffolding (U2) | woodcutter | none | 3A | L/M |
| C5 | Cactus | A dangerous cell | Green dye; defences | Green dye for banners of a style that wants it. Cactus defences are (T)(D) | farmer | — | 5 | L/S |
| C6 | Cocoa | none | Cookies, brown dye | Only for a base by a jungle | woodcutter | — | 5 | L/S |
| C7 | Nether wart | none | The base of brewing | After the first Nether trip brings wart and soul sand home, the farmer keeps a wart patch at home (it grows in any light) | farmer | the Nether | 3E | H/M |
| C8 | Mushrooms | Mine sites avoid mushroom blocks; woodcutters leave huge mushrooms | Stews; brown mushrooms for fermented spider eyes | Cave workers pick the mushrooms they pass. The farmer may keep a dark corner patch | cave explorer, farmer | none | 1D | L/S |
| C9 | Trees, saplings, apples | Built (woodcutters fell, replant and keep a grove) | A player breaks oak leaves for apples | Check first whether apples already reach the storehouse in a campaign. If not, and golden apples are wanted, the woodcutter breaks some oak leaves by hand and picks the apples up | woodcutter | a campaign count | 1D | L/S |
| C10 | Flowers and dyes: poppies, dandelions, tulips, cornflowers, lilies of the valley, blue orchids, azure bluets, alliums, oxeye daisies, sunflowers, lilacs, peonies, pink petals; wither roses | none | Dyes for banners and wool; flowers for stews | The farmer picks flowers in the work belt, or bone-meals grass for them. Stews need them in 2A, dyes in 3A | farmer | none | 2A; 3A | L/S |
| C11 | Chorus plants, sea pickles, torchflowers and pitcher plants, glow lichen, lily pads, dripleaf, azalea, ferns, seagrass, spore blossoms, mycelium, podzol, nylium, frogspawn | none | Decoration; End material | Not for factions, except chorus as purpur after the End (F14). Lily pads are already walkable for any mob | — | — | no; 3F | — |

### 2.13 Brewing and potions (P)

Nothing brews today. The base has no brewing stand. The only potion any NPC uses is Fire Resistance from its own pack.
- Every useful potion but Weakness starts from Nether wart.
- The stand itself needs a blaze rod, and it burns blaze powder: one powder is 20 brews.
- Blaze rods drop only from a player's kill unless G1 is built (they also come from loot).
- Bottles come from glass.

So brewing waits for the Nether (3E), as ROADMAP Phase 3 "Nether expeditions" already says. The field medic of Phase 2
is the brewer. Every faction may brew: a talent such as `ALCHEMIST` only makes it better (4.7).

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| P1 | The brewing stand and who brews | none | A player brews 3 at a time | The medic brews to stock levels the director sets from the faction's plans: Fire Resistance before a fortress raid, Healing for each raider, Strength for a party. Ingredients come only from the storehouse. A faction with no medic does not brew, as a player who never brews is free not to | field medic | the Nether; a blaze rod (G1 and G4: no chest holds one); glass | 3E | H/L |
| P2 | Water bottles | none | Filled at water or a cauldron | The medic fills bottles at the base's water (L7) | field medic | glass | 3E | M/S |
| P3 | Healing | none | Instant health, reversed on the undead | Raiders and the medic carry it, drunk below a health line like the golden apple. The medic throws splash Healing on a group of hurt allies | soldiers, field medic | glistering melon (gold nuggets and a melon, C2) | 3E | H/M |
| P4 | Harming | none | Instant damage, which heals the undead | Thrown at enemy soldiers, never at the undead | soldiers | fermented spider eye | 3E | M/M |
| P5 | Regeneration | none | Healing over time (ghast tear) | For a defence and a hero fight. Ghast tears drop for any killer, but ghasts spawn only near a player (G4) | field medic | the Nether | 3E | M/M |
| P6 | Strength | none | More melee damage (blaze powder) | Swordsmen and axe fighters drink it at a raid's gathering point; defenders at the alarm. The enemy council never counts it (4.4), though anyone near sees the effect's swirls | soldiers | P1 | 3E | H/S |
| P7 | Fire Resistance | Built for drinking: in lava, or after burning 3 s with no water within 6 blocks (`TerrainSurvival`). Nobody brews it or takes one from the storehouse | A player brews it (magma cream) and drinks before a fortress | Each Nether party member takes one (`breaching.md` 8.3), and the medic brews to the party's size. Piglin bartering gives them too (N4). Magma cream drops for any killer (magma cubes spawn only near a player, G4) | everyone on Nether trips | P1 or bartering | 3E | H/S |
| P8 | Swiftness | none | Faster walking (sugar) | Scouts and messengers on long trips, raid parties crossing open ground. The roll call's trip plans then shorten by the speed | scouts | C3, P1 | 3E | M/S |
| P9 | Night Vision | none | A player sees in the dark (golden carrot) | Useful only once darkness limits an NPC's sight, which the owner's answer to Q3 (2026-12-02) leaves to the design with the towers' lights (L5). Until then presentation for a member player | — | L5 | 3E | L/S |
| P10 | Invisibility | none | Mobs notice an invisible wearer only close up: its visibility is 0.7 times its armour cover, at least 0.07 (`LivingEntity.getVisibilityPercent`, checked). That holds for any wearer, so vanilla mobs already treat an invisible NPC as an invisible player | Recon scouts before a watch; raiders sneaking to a breach. First, the mod's own sight checks (the recon count, the alarm, witnesses) must treat an invisible NPC and an invisible player alike | scouts, raiders | a sight check of `BaseWatch`, `Alerts`, `RollCall` witnesses | 3E | M/M |
| P11 | Water Breathing | none | Breathing under water (pufferfish) | Miners at a flooded face, fishermen in deep water, a monument raid | miners, fishermen | P1 | 3E | L/S |
| P12 | Leaping | none | Higher jumps (rabbit's foot, a player-kill drop) | Not worth it: NPC paths need no jump, and heroes have their own mobility | — | G1 | 5 | L/S |
| P13 | Slow Falling | none. The water landing skips a faller already slowed | No fall damage (phantom membrane) | Recon scouts on pillars and woodcutters on tall scaffolds carry one for a knock-off. Membranes reach a faction only through G1 plus a member player's sleepless nights, or loot: phantoms spawn only for players | recon scout, woodcutter | membranes | 3E | L/S |
| P14 | Turtle Master | none | Resistance with Slowness (turtle helmet) | A last-stand defender's potion. Low | defenders | scutes (M8) | 3E | L/M |
| P15 | Poison, Weakness, Slowness; the fermented spider eye | none | Harmful potions to throw. Weakness needs no Nether wart, but still a stand | (T) Thrown as splash potions at enemy fighters before contact. Weakness also cures zombie villagers (D6). Spider eyes come from witches (any killer) and from spiders only with G1; both spawn only near a player (G4), and desert-pyramid chests hold a few (checked) | soldiers, trader | C3 (sugar), C8 (brown mushroom) | 3E (T) | M/M |
| P16 | Splash and lingering potions | none. A thrown water bottle splashing a hero with the water weak point counts from anyone (`HeroBossEvents`) | Gunpowder makes a splash potion; dragon's breath makes a lingering cloud | The medic adds gunpowder for splash Healing. Soldiers throw with the player's throw (0.5 at -20°). Splash water is a cheap answer to a fire hero, for soldiers and players alike. Lingering potions and tipped arrows wait for dragon's breath (3F) | field medic, soldiers | P1; the End for lingering | 3E; 3F | M/M |
| P17 | Wind Charged, Oozing, Infested, Weaving (1.21) | none | Effects at the drinker's death or when hurt *(details unverified)* | Weaving for gate defenders (cobwebs left in the breach). The rest are low | defenders | breeze rods (G1) for Wind Charged | 3E | L/S |
| P18 | Luck, Bad Omen, Trial Omen | none | Luck has no brewing recipe. Bad Omen and Trial Omen work for players only | Not for factions as effects (S7) | — | — | no | — |
| P19 | Witch drops and potions found as loot | Soldiers kill witches (natural ones spawn only near a player, G4; a swamp hut's witch is placed with the hut, checked); whether they pick up the drops was not checked | Glowstone, sugar, spider eyes, redstone, gunpowder, bottles drop for any killer | Pick drops up after a fight, as a player does. Found potions go to the storehouse, and the medic hands them out | soldiers | — | 1D | L/S |

### 2.14 Enchanting, experience and the anvil (E)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| E1 | Experience orbs and the faction's pool | Orbs drift to any NPC or hero and go to the faction's pool: banked at home, carried home, dropped at a death. Sources: ores, furnaces, breeding, fishing. Never kills: vanilla drops a mob's experience only after a player's hit, and nothing counts an NPC's hit as one (`KillCredits` sets the last attacker as a mob, never as a player) | A player's experience is its own. A member player can neither add to the faction's pool nor spend from it | G1 for kills. The pool stays and is opened to member players (Q5: yes, owner 2026-12-02): a member player gives levels to it, and uses the table and the anvil at the station by the same rules, with enchanting and the anvil (1C) | everyone | G1 | 1K; 1C | M/S |
| E2 | Mending | Orbs an NPC picks up never repair anything. Mending reaches NPCs only by fishing treasure or a librarian | A player's orbs repair its damaged Mending gear first | An NPC's pickup repairs a damaged Mending item it holds or wears first, at vanilla's rate (2 durability a point, checked). Only the rest goes to the pool | everyone | none | 1A | H/S |
| E3 | Enchanted books at the anvil | Filed as special items and never used. Fishing treasure brings them in today | A player applies a book at an anvil | The blacksmith applies each stored book to the best matching gear: Mending and Unbreaking to soldiers' gear, Efficiency and Fortune to pickaxes, Power to bows, Luck of the Sea and Lure to the fisherman's rod. Vanilla's cost and prior-work penalty, paid from the pool, never at 40 levels or more | blacksmith | none | 1C | H/M |
| E4 | Enchanting books, rods, shears, tridents, maces | `EnchanterJob.candidate` takes only tiered tools and weapons, armour, bows and crossbows | The table enchants them all | When no soldier gear waits, the enchanter also enchants books (for the anvil), the fisherman's rod, shears, tridents and maces | enchanter | none | 1C | L/S |
| E5 | Librarians' books | The trader skips them: a book costs emeralds and a book | A player buys Mending or Protection | The trader buys a wanted book, carrying the emeralds and a plain book. It knows a librarian's offers only by visiting | trader | books (C3) | 1C | M/S |
| E6 | Working through vanilla already: Protection, Thorns, Unbreaking, Sharpness, Knockback, Sweeping Edge, Power, Quick Charge, Efficiency, Aqua Affinity, Silk Touch | Work for any wearer or wielder, or are honoured by the mod's own break code (`BlockWork`) | none | keep; picked by purpose (E7) | — | — | built | — |
| E7 | Picked by purpose: Smite, Bane of Arthropods, Looting, Fire Aspect, Fire Protection, Blast Protection, Feather Falling, Projectile Protection, Respiration, Depth Strider, Fortune, Frost Walker, Soul Speed | They work when worn or held. The storehouse pick counts total levels, never the task | A player picks by foe and trip | The trip's purpose scores the pick (4.3): Smite against a Hollow lair whose undead its scouts reported; Looting for the butcher and hunters; Fire Aspect for the butcher (it cooks the loot); Fire Protection and Soul Speed for the Nether; Blast Protection for breachers; Feather Falling and Projectile Protection for climbers and recon scouts; Respiration and Depth Strider for water routes; Fortune for miners at the diamond and lapis layers; Frost Walker when found. Looting multiplies only what drops: player-kill drops need G1 | everyone | none (the Nether ones with 3E) | 1E; 3E | M/S |
| E8 | Punch | Works: the arrow carries the knock-back, and a Punch bow makes its holder a pusher for the edge sense | A player aims Punch at a foe on an edge | An archer with a Punch bow, whose target stands within 2 blocks of a lethal edge, shoots from the side that pushes it over: the rule heroes have (`EdgePlay`) | archers | none | 1E | M/S |
| E9 | Flame | Works on the arrow | — | X4 | — | — | 2B | — |
| E10 | Infinity, Multishot, Piercing | Infinity does nothing until arrows.md lands. Multishot fires one bolt (a player's fires three). Piercing works | equal-treatment trap (Multishot) | Infinity as arrows.md says. Multishot fires three bolts with ranged parity (Q2: yes, owner 2026-12-02), in 2B. A crossbowman at a breach prefers Piercing | archers, crossbowmen | arrows.md | arrows.md; 2B; 1E | M/S |
| E11 | Loyalty, Impaling, Riptide, Channeling | No trident throw exists. Hero kits allow Impaling (in 1.21.1 it adds damage only against the aquatic tag) and Loyalty, and refuse Riptide and Channeling | — | With W7's throw: the owner catches a returning Loyalty trident by touch. Channeling is a storm tactic, never within 16 blocks of its own walls. Impaling is a note for kit authors: no use against soldiers, players or drowned. Riptide is not for ordinary NPCs, since a launch is not walking | guards, heroes | W7 | 3D; 4; no | L/S |
| E12 | Density, Breach, Wind Burst | Mace only. Density does nothing without the smash. Breach works on any blow. Wind Burst is refused for heroes because it launches them | — | Density comes with W8's smash parity. A Breach mace goes to the soldier sent against the best-armoured enemies a recon saw. Wind Burst stays refused for heroes and unused by NPCs | soldiers, heroes | W8 | 3D; 4 | L/M |
| E13 | Curses of Binding and Vanishing | Only from loot. An NPC re-equipping from the storehouse could take off a bound piece. A vanishing item in its pack drops at its death | equal-treatment traps (latent) | Never take off, or pick up to wear, a bound piece. Drop no vanishing item at a death | everyone | none | 1A | L/S |
| E14 | Swift Sneak | none | Faster sneaking | Not for factions: NPCs never sneak | — | — | no | — |

### 2.15 Animals, golems and hostile mobs (M)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| M1 | Cows and pigs | Built: breeding with vanilla foods, milking, the butcher keeps 4 adults. Each base starts with 2 cows and 2 pigs | — | keep | carer, butcher | — | built | — |
| M2 | Chickens | In the pen's list but never stocked | Feathers, eggs | `docs/design/arrows.md` 5.3 adds a breeding pair, a cap of 16 and the lure-back for feathers. This plan defers to it | carer | arrows.md | arrows.md | — |
| M3 | Sheep | In the pen's list, never stocked; a stray is lured only for a species the pen keeps | Wool for beds, banners, carpets | The carer leads two wild sheep home (T18). Wool goes to outposts' bedrolls and to banners | carer | T18 | 1D | M/M |
| M4 | Hunting wild animals | The butcher works the pen only | A player's first food and leather come from hunting | The butcher, or a scout coming home with an empty food bag, kills a wild adult it walks past, never the last two in sight, and brings the drops home | butcher, scouts | none | 1D | M/S |
| M5 | Rabbits | none | Hide, and a foot (a player-kill drop) | Low: the carer may keep rabbits where cows are scarce | carer | G1 for feet | 3B | L/S |
| M6 | Goats | none | Horns from a ram's charge; milk | A mountain base's carer pens two for horns (S4) | carer | T18 | 3B | L/M |
| M7 | Bees, nests, hives | Woodcutters never break a nest (block entities are kept safe) | A player harvests honey and comb over a campfire and moves bees with Silk Touch | *(addition)* An apiary: hives by the fields over a lit campfire (calm bees); 3 honeycomb with shears and honey with bottles. Honey goes to the medic; comb to hives and candles. Woodcutters leave a tree with a nest standing | farmer | campfire, bottles | 2A | M/M |
| M8 | Turtles | none | Scutes for the turtle helmet | A coastal carer guards a turtle beach; slow (one scute per grown baby) | carer | a coastal base | 3B | L/M |
| M9 | Armadillos | none | Scutes, by brush or on a timer, for wolf armour | Only with dogs: the carer keeps two and brushes them | carer | dogs | 3B | L/S |
| M10 | Axolotls | none | They fight drowned and guardians beside a player | Only for a monument raid | raiders | O17 | 3D (late) | L/M |
| M11 | Squid and glow squid | none | Ink sacs for books and quills | The fisherman kills a squid it sees from its stand when written dispatches need ink | fisherman | none | 3A | L/S |
| M12 | Foxes, pandas, polar bears, ocelots, dolphins, frogs, sniffers, bats, fish | none | Decoration, Dolphin's Grace, froglights | Not for factions: no faction use. Froglights need the Nether, and sniffers give decorative plants | — | — | no | — |
| M13 | Wolves (faction dogs) | Heroes summon wolves for seconds (`HeroSummons`, target goals replaced by the faction's). Vanilla's owner is a player only (`OwnableEntity.getOwner`), and a tamed animal teleports to a far owner | A player tames wolves with bones; they follow, sit, defend and attack its target, and wear armour | *(addition: a kennel)* The carer tames wild wolves with bones (skeleton drops) and breeds them with meat. Each scout and patrolling guard takes one dog, which follows, sits while its owner works indoors, and fights what its owner fights. The port gives an NPC owner exactly a player's commands and limits. A rival counts dogs only through a recon. Dogs in a garrison are (D); Q4's answer did not name them, so that use stays the owner's pick (section 0, rule 5). When the faction falls, its dogs stay tame with no owner, as a vanilla pet whose player left (M21) | carer, scouts, guards | G3 (the owner port); for a garrison, the owner's pick, then at a main base a counter (Q4's rule) | 3B | M/L |
| M14 | Cats | none | Creepers flee cats within 6 blocks; phantoms keep 16 away | The carer brings two village cats home. Creepers then shy from the yard for anyone, player or NPC, as in vanilla. (D) It blunts creeper damage to walls | carer | G3 | 3B (D) | M/M |
| M15 | Parrots | none | They copy nearby monsters' sounds | Not for factions: a cue for a player's ears; NPCs sense hostiles by sight | — | — | no | — |
| M16 | Allays | none. The hand-over is `mobInteract(Player)`; delivery to a note block works for anyone | Collect an item and bring it to a player or a note block | A woodcutter or miner keeps an allay holding a sapling or cobblestone near its work, delivering to a note block by the storehouse that the hauler plays. The hand-over is ported | hauler | caged allays at outposts and mansions (O4, O5) | 3D | M/M |
| M17 | Iron golems | Heroes summon one at a time. Village golems fight `Enemy` mobs and players with bad reputation, never faction NPCs | Anyone builds one from 4 iron blocks and a carved pumpkin (36 iron) | (D) A builder with spare iron builds one at a gate or an outpost. As vanilla builds it, a golem fights monsters (never creepers) and whoever hits it, and a player-built one never targets a player at all (`IronGolem.canAttackType`, checked): that much is a vanilla use. *(addition, beyond vanilla)* Taking the faction's side against enemy soldiers, as a hero's summon does, is a mod rule: the plan reading of the "golems" that Q4's answer allowed (2026-12-02), which the owner may overrule, and it holds for a member player's golem as for an NPC's. It stays on its post. A rival counts it only through a recon. When the faction falls, it goes back to vanilla's rules where it stands | builder | C2 (pumpkins), T8 (carving); at a main-base gate, a counter (Q4's rule) | 3A (D) | M/M |
| M18 | Snow golems | Heroes summon them | Cheap turrets: snowballs knock back | (D) A cold base sets two on its wall walk. As vanilla makes them, they shoot only `Enemy` monsters (checked) and melt in warm biomes. Taking the faction's side is M17's addition | builder | M17's adoption | 3A (D) | L/S |
| M19 | Iron golem farms | none | Iron without mining | Not worth it before the faction has a village of its own (D4) | — | — | 5 | L/L |
| M20 | Hostile mobs | Zombies (not zombified piglins), skeletons, creepers, spiders (cave spiders too), witches and illagers hunt NPCs (`CombatRules.huntsNpcs`, the goal added in `FCEvents`). Zombies and skeletons deal half damage to NPCs (`isUndeadHalfDamageSource`, spec 14). Vanilla already lets zoglins (anything but zoglins and creepers), the warden and the Wither hunt any living thing (checked). Blazes, ghasts, slimes and magma cubes, guardians, shulkers, breezes (players and iron golems), ravagers, hoglins, silverfish, endermites and phantoms target players only (checked); piglins by the gold rule; piglin brutes attack a player on sight but an NPC only once it angers them (checked); vexes copy their evoker. Endermen anger only at a player's gaze. The Ender Dragon's strafes, charges and landings pick only players (checked). An elder guardian's Mining Fatigue and the warden's Darkness reach players only (checked). Silverfish come out of infested blocks for any breaker, as vanilla does. The illusioner and the giant never spawn in survival. Every natural monster spawns only near a player (G4) | A player is hunted by all of them, at full damage | G2: each hunts NPCs with its own conditions before factions go where it lives (a ghast's height band, a guardian's minimum range, the piglins' gold rule, a brute's sight of any member). The dragon picks members for her strafes and charges as she picks players (3F). G3: Mining Fatigue and Darkness reach members as they reach players (3D, late). Phantoms stay players' (L13). Endermen anger at an NPC's gaze, and a carved pumpkin stops it for both (6.1). The undead's half damage is dropped once structure raids start, at the start of 3D (Q5: yes, owner 2026-12-02). Where they spawn at all: G4, by Q6's answer (c) | — | G2; G3; G4 | 3D-3F | H/M |
| M21 | A fallen faction's animals | Pen animals are persistent; the fall kills members only | — | No rule needed: they stay as the world's animals in the ruins. Tamed ones stay tame with no owner, as a vanilla pet whose player left | — | — | built | — |
| M22 | Mooshrooms | none | A bowl gives mushroom stew (a brown one fed a flower gives suspicious stew), and shears turn one into a cow and mushrooms, each through `mobInteract(Player)` (checked) | Not for factions: mushroom fields are rare and far, and the pen's cows give milk. If a base ever stands on one, the carer's stew is a port (G3) | — | — | no | L/S |

### 2.16 Mounts and vehicles (V)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| V1 | Horses | none. Vanilla: a player rider needs a saddle, but any `Mob` rider steers with no saddle check (`Mob`, `AbstractHorse`). Taming by temper takes a `Player`. A ridden mob is driven by its own navigation | A player tames, saddles and rides: faster than walking, jumping fences *(speeds unverified)* | *(addition: a stable)* The carer tames wild horses by vanilla's temper rule (feeding, mounting, being thrown) and breeds them with golden carrots. Scouts and messengers ride; raiders ride to the rally point and tie the horses with leads. Fighting stays on foot (6.1). The rider needs a saddle and a tamed horse, as a player does. Its path rules (gates, danger waypoints, stuck recovery) move to the mount. The roll call plans its trips at the ride's speed, or mounted members go missing early or late | carer, scouts, messengers, raiders | G3 (taming, saddle, steering); saddles from loot (O3), fishing or a leatherworker; trip plans | 3B | H/L |
| V2 | Donkeys and mules | none | A chest on a donkey or mule: 15 slots; a llama's holds 3 to 15 by its strength (checked) | A pack donkey for traders and haulers between bases. Kill the donkey and the goods drop | trader, hauler | V1 | 3B | M/M |
| V3 | Llamas | none | A caravan led on one lead | *(addition)* The hauler of the far-apart starts leads a llama caravan between bases: slow, but the largest load without rails. Llamas breed on hay bales | hauler | T18; far-apart starts | 3B | M/M |
| V4 | Camels | none | Two riders; a dash | A desert faction's paired patrol: a rider with an archer behind | scouts, archers | V1 | 3B | L/M |
| V5 | Pigs and striders | none. A pig obeys only a player holding the stick | Steer a saddled pig; cross a Nether lava sea on a strider | Pigs: not worth it. Striders: a Nether party crosses a lava sea on saddled striders, with the stick rule as a player's | Nether party | V1's rules; the Nether | 3E | M/M |
| V6 | Boats, chest boats, bamboo rafts | none. A mob cannot paddle: vanilla forces the paddles off for a non-player (`Boat`) | A player rows, fishes from a boat, carries goods by water | Scouts cross water to coastal vantages: the coastal lairs stayed blind in the recon live check. Fishermen fish open water. Traders carry goods by river; raid parties cross lakes. The NPC rows with exactly the player's forces and turn rate, never faster. A dock at the shore (`strategic_buildings.md`) | scouts, fishermen, traders | G3 (rowing) | 3C | H/L |
| V7 | Getting out of a vehicle | No code makes an NPC leave a boat or a cart (`stopRiding` appears nowhere). Vanilla pulls any non-player into an empty boat it bumps, and a moving cart takes one in | A player gets out at once. Today a player can trap soldiers in boats | Every NPC and hero put in a vehicle it did not choose gets out at once | everyone | none | 1A | H/S |
| V8 | Minecarts (riding, chest, hopper, furnace) and rails (plain, powered, detector, activator) | none. Work safety leaves rails alone; mineshaft rails stay diggable | A player rides rails to far mines and sends ore home | ROADMAP Phase 2's rail engineer. Far miners and haulers ride; chest and hopper carts unload at the storehouse; a furnace cart serves before gold allows powered rails. Rails: 6 iron and a stick make 16. Mineshaft rails come home (O8) | rail engineer, hauler | — | 2C | H/L |
| V9 | Elytra and rocket flight | none. Vanilla lets any living thing glide once its gliding flag is set, but only a player starts a glide (`Player.tryToStartFallFlying`). The 27 flying heroes fly by their own mobility | A player glides and rockets over walls and across the map | After the End: a scout glides from a hill or flies with rockets. A pass over a yard is a passing look, which counts nobody, unless the scout holds a watch over the yard for the recon's length. That costs rockets and keeps it in archers' range. Its row in `recon.md` 5.6 (coverage, share) is designed then, never past vanilla's 128-block sight. A gliding NPC must be a target as a gliding player is (vanilla's target search skips an NPC 6 or more blocks up, HANDOFF 6). No tech level: it comes before Phase 6's drones | scouts | the End; rockets crafted for flight (paper, gunpowder: no owner pick needed; only firing them from a crossbow, W6, is (T)); membranes to repair (G1) | 3F | H/L |
| V10 | Command block and spawner minecarts; skeleton and zombie horses | — | Creative only; skeleton horses come only from a lightning trap near a player; zombie horses never spawn | Not for factions | — | — | no | — |

### 2.17 Villagers and trade (D)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| D1 | Trading | Built (`TraderJob`). It is hired at 14 members with a reported village within 320 blocks. It sells surplus and buys gear better than the store's, or bread when food is short. It pays each offer's price with demand, minus the Haggler affix, and calls `notifyTrade` so villagers level | — | keep; D2-D7 extend it | trader | — | built | — |
| D2 | Offers with a second cost | Skipped (`TraderJob.tradeOnce` needs an empty second cost) | Librarians' books, cartographers' maps, the mason's and fletcher's two-item trades | The trader carries books, or a compass, when the base wants them, and buys at the same offers and prices a player gets. HANDOFF's "trades like a player" holds only for one-cost offers until then | trader | none | 1C | H/S |
| D3 | Reputation and prices | NPCs never gain trade gossip: vanilla gives it to the last trading player. Reputation prices apply only when a player starts a trade. The Haggler affix takes 5% a level off instead | equal-treatment trap both ways: a player gets reputation and Hero of the Village; an NPC trader gets Haggler | Port the trade gossip and the price shift to the trading NPC's UUID. Harm gossip is already keyed by UUID for anyone. Haggler stays as a trait, as heroes keep their talents (Q5: yes, owner 2026-12-02) | trader | none | 1C | M/M |
| D4 | Professions, workstations, rerolling | none | A player places a lectern by a jobless villager and breaks it until a good book shows | *(addition: a trading post by a village, `strategic_buildings.md`)* The trader sets workstations by jobless villagers and rerolls a librarian for a book the enchanter wants. It sees the offers it is shown, as a player does | trader | the trading post | 3D | M/M |
| D5 | Villager breeding | none | A player grows a village with beds and food *(thresholds unverified)* | At the trading post: bread for the villagers and beds from the builder, so the village grows more traders | trader, builder | D4 | 3D | L/M |
| D6 | Curing zombie villagers | Scouts name a village's zombie villagers in their report | A splash of Weakness, then a golden apple: a cure and a big discount | The trader cures them: in an abandoned village, or the igloo's (O12, with its ready potion). The cure starts from `mobInteract(Player)`, and its gossip goes to a player found by UUID. Port both | trader | Weakness (P15, or the igloo's); G3 | 3D | M/M |
| D7 | The wandering trader | The trader deals only with `Villager` (`tradeOnce` accepts any `AbstractVillager`) | Saplings, dyes, slime balls, gunpowder | A trader or scout that sees one within reach may buy slime balls (leads) and gunpowder (the TNT expert). It spawns near the player only, a world rule | trader | none | 1C | L/S |
| D8 | Village raids: waves, Hero of the Village, gifts | none. Ravagers target players, villagers and golems only. A raid starts only for a player with Raid Omen | A player starts one, defends the village, earns Hero of the Village | Where a faction has a trading post, its soldiers near the village fight raiders they see: no council needed. Starting a raid on purpose is not in this plan (6.1), and Hero of the Village is ported only with it | soldiers | G2 (ravagers); D4 | 3D | M/L |
| D9 | Pillager patrols | Illagers hunt NPCs already | — | Nothing to change: patrols spawn round a player, a world rule | — | — | no | — |
| D10 | Golems punishing harm to villagers | An NPC that hurts villagers earns the gossip, but no golem comes for it | A player with bad reputation is hunted by golems | Port the golems' rule to members once village loot or raids come | — | — | 3D | L/S |

### 2.18 Overworld structures (O)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| O1 | How scouts learn of structures | `StructureSightings` reads structure data in loaded chunks and keeps villages (abandoned ones too), pillager outposts and mansions whose pieces come within 48 blocks. People are counted inside the bounds. No line-of-sight test anywhere, though its comment says "it can see" | A player behind a ridge sees no village and counts only the people in view | Report a structure only when one of its built blocks within 48 is in the scout's line of sight (the recon's ray rule), and count only people in sight. Every structure kind added later follows the same rule. Buried structures are then learnt only as 4.5 says | scouts | none | 1A | H/S |
| O2 | World chests | No NPC opens a world container. Work safety never breaks a block entity | A player opens every chest it finds | Any member who sees an unopened structure chest within reach opens it and takes what its pack holds: vanilla's loot rolls on opening. Contents are known only once opened. Chests in a living village's houses are left alone (6.1) | cave explorers, miners, scouts, raiders | none | 1G (mineshafts, dungeons); 3D (the rest) | H/M |
| O3 | What chests and kills bring | — | — | Saddles, horse armour and name tags come from dungeons, temples, fortresses and End cities; golden apples, enchanted books, rails and diamonds from many chests. Equipment a mob wears or holds (a drowned's trident, a pillager's crossbow, a zombie's armour) drops only after a player's recent hit (`Mob.dropCustomDeathLoot`, checked), so it needs G1 too. Drops that need G1: blaze rods, breeze rods, wither skulls, spider eyes from spiders, rabbit's feet, phantom membranes, the evoker's and vindicator's emeralds, drowned copper, strays' and bogged tipped arrows, a zombie's rare drops. Drops for any killer: the evoker's totem, ender pearls, slime balls, ghast tears, magma cream, shulker shells, ominous bottles, gunpowder, feathers, string, bones (checked in vanilla's entity loot). No chest holds a blaze rod (checked in `VanillaChestLoot`). Most of these mobs spawn only near a player (G4) | — | — | — | — |
| O4 | Pillager outposts | Reported and kept away from (no work site, tree, fishing spot or waypoint within 48). The ROADMAP raid row is planned, but its loot text is wrong (7.2) | A player clears one: crossbows; the chest (iron, arrows, string, bottles o' enchanting, a goat horn, a trim); captains' ominous bottles; a caged golem and allays | The ROADMAP raid, judged by a focused recon of its pillagers like any target. Chests looted (O2), bottles kept (S7), allays to the carer (M16). The freed golem walks off (vanilla). Pillagers already hunt NPCs, but an outpost's pillagers are its own natural spawns, so they appear only near a player (G4): under the owner's answer (c) to Q6 (2026-12-02) a member raiding the outpost counts as a player for its spawns, so from the start of 3D an NPC party meets its pillagers. Their crossbows drop only after a player's hit (G1) | soldiers | the ROADMAP row; G1; G4 for the pillagers | 3D | H/M |
| O5 | Woodland mansions | Reported and kept away from | Totems from evokers, emeralds, enchanted golden apples, caged allays | The same ROADMAP raid, the hardest overworld target. Totems go to heroes and the best raiders (4.2). Its illagers are placed with the mansion and kept (checked), so it is manned without a player near. Vexes copy their evoker and evokers already hunt NPCs, so a mansion is as dangerous to NPCs as to a player. A woodland explorer map finds a far one (T16) | soldiers | the ROADMAP row (emeralds: G1) | 3D | H/L |
| O6 | Trial chambers | Their tuff and copper blocks and block entities are kept safe; nothing else | Waves from trial spawners, vaults opened with keys, ominous vaults: wind charges, breeze rods, a trident, the heavy core and the mace | *(addition: an expedition camp)* A cave explorer who sees a chamber's blocks reports it, never from chunk data; so does a bought explorer map. A party clears it room by room and opens vaults with the keys the spawners drop. Vanilla's trial spawners detect players only and vaults reward each player once: the port makes them detect members as players, and reward each member once per vault, as a vault records each opener's UUID (`VaultServerData`, checked), each opening spending a key (6.1). Breezes target only players and golems (G2) | party, cave explorer | G1, G2, G3 | 3D | H/L |
| O7 | Strongholds and eyes of ender | Stone bricks kept safe; nothing else | A player throws eyes of ender to find one and fills the portal | A scout throws eyes and follows them: the eye's flight is vanilla's, and it tells the direction as it tells a player. It digs down and reports the portal room it sees. Eyes from blaze powder and pearls | scout | blaze powder (G1 and G4: no chest holds a rod), pearls (G4 or bartering) | 3F | H/L |
| O8 | Mineshafts | Miners and cave miners meet them; planks and rails stay diggable; spawners are kept safe | A player loots chest minecarts and takes rails | A miner who sees a chest minecart loots it, and takes rails home for the rail engineer. Cobwebs are cut (T8) | miners, cave miners | none | 1G | M/S |
| O9 | Dungeons | Spawners are kept safe | Chests: saddles, horse armour, name tags, golden apples, music discs | Loot the chests (the best early saddle source after fishing); leave the spawner (U12) | miners, cave explorers | none | 1G | M/S |
| O10 | Desert pyramids | none | The TNT trap under the plate, four chests, suspicious sand | The scout reports one it sees. A cave explorer loots it, never stepping on the visible plate, and takes the trap's TNT home for the TNT expert | cave explorer | O1 | 3D | M/M |
| O11 | Jungle temples | none | Tripwire arrow traps, a lever puzzle, two chests | Loot as O10; the tripwires seen are cut (T8) | cave explorer | O1 | 3D | L/S |
| O12 | Igloos | none | A hidden basement with a brewing stand, a Weakness splash and a zombie villager *(unverified)* | The ready cure kit before the Nether (D6). The explorer finds the basement only if it sees the trapdoor. Its brewing stand is worth taking home: a stand without a blaze rod, though it still burns blaze powder, so brewing still waits for blazes (checked) | scout, cave explorer | O1 | 3D | L/M |
| O13 | Shipwrecks, buried treasure, ocean ruins | none | A treasure map leads to the heart of the sea | A wreck seen in shallow water is reported; with boats a diver loots it. The treasure map tells the spot once it is home. The conduit stays not for factions (U6) | fisherman, scout | boats (V6) | 3D | L/M |
| O14 | Ruined portals | none | An early Nether trip: obsidian, gold, a chest | Reported when seen; finished and lit for a cheaper first trip (N1). Its golden carrots feed horses, its gold pays piglins | Nether party | O1 | 3E | M/M |
| O15 | Trail ruins, desert wells, fossils, swamp huts | none | Archaeology; a witch | Not worth a role beyond T9's errand and a witch's drops when a soldier happens on one | — | — | 5 | L/S |
| O16 | Ancient cities | The deep dark and sculk are kept safe; the warden counts as a boss for hero damage caps | A player sneaks in for loot and echo shards | Late and rare: a party that crouches to the chests and leaves before a shrieker wakes the warden. Needs sneaking, which NPCs lack. A shrieker answers only players and the warden's Darkness reaches only players (checked), so the city is safer for NPCs than for a player until G3 ports both | party | sneaking; G3 | 3D (late) | L/L |
| O17 | Ocean monuments | none. Guardians target players, squid and axolotls only | Sponges, gold, prismarine | Harmless to NPCs until G2, and until G3 ports the elder guardians' Mining Fatigue, which reaches players only (checked). The three elders are placed with the monument; the other guardians spawn only near a player (G4). Then a coastal faction may raid one with turtle helmets and axolotls; its sponges dry flooded faces (U16). An ocean explorer map finds one | party | G2, G3, G4, V6 | 3D (late) | L/L |
| O18 | Villages | Reported (O1) and traded with (D1) | — | D-rows | — | — | built | — |

### 2.19 The Nether (N)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| N1 | Nether portals | none. NPCs and heroes that walk into one pass through, while the campaign's look-ups are the Overworld's (HANDOFF 6) | A player builds and lights a portal (10 obsidian, flint and steel) | ROADMAP "Nether expeditions". A miner brings obsidian (a diamond pickaxe, or casting, L9) and the blacksmith crafts flint and steel. *(addition: a portal post)* The portal stands walled and guarded at home. Hoglins shun a Nether portal, warped fungus and a respawn anchor (`BlockTags.HOGLIN_REPELLENTS`, checked), which helps the camp on the far side. Walking through is a player's way to travel (Q1: yes, owner 2026-12-02). Nether news comes home only through the portal, on foot. The roll call needs Nether-side expected returns | Nether party, miner, builder | per-dimension look-ups | 3E | H/L |
| N2 | Nether fortresses | none. Wither skeletons hunt NPCs (they are skeletons); blazes do not | Blaze rods, wither skulls, Nether wart, chests | ROADMAP "Nether fortress raids". First G2 (blazes, ghasts, magma cubes), G1 for rods and skulls, and G4: blazes come only from the fortress's spawners (a player within 16) and its own spawns, and wither skeletons only from those spawns (a player within 128), so the owner's answer (c) to Q6 (2026-12-02) counts a member raiding the fortress as a player for both: from the start of 3D an NPC party meets its blazes and wither skeletons | soldiers | G1, G2, G4 | 3E | H/L |
| N3 | Bastion remnants | none. Piglins count as hostile only while targeting an NPC. A bastion's piglins and hoglins are placed with the structure (checked in its pools; its brutes too, *unverified*: they sit in the structure's templates), so it is manned without a player | Netherite, upgrade templates, gold | ROADMAP netherite row. The piglins' gold rule is ported (6.1): a member without a gold piece is attacked, and mining gold or opening a chest there angers them for anyone | soldiers | G2 | 3E | H/L |
| N4 | Piglin bartering | none | Gold ingots for pearls, Fire Resistance, obsidian, crying obsidian, string, quartz, soul sand, Soul Speed books | *(addition: the Nether trader)* The trader, in a gold helmet, drops gold by a piglin at the portal camp and picks up what is thrown back, as a player must | trader | N3's rule | 3E | H/M |
| N5 | Nether mobs as resources: hoglins, ghasts, magma cubes, striders, zombified piglins, endermen | none | Food, ghast tears, magma cream, pearls, riding | Party members kill what attacks them and bring the drops home. Ghast tears, magma cream and pearls need no player kill. A blow turns a ghast's fireball back only in `Player.attack` (checked), so a soldier's blow needs a G3 port; an arrow that hits a fireball turns it for any shooter (`Projectile.onHit`, checked). Ghasts, magma cubes, hoglins and the Nether's endermen spawn only near a player (G4) | soldiers | G2; G3; G4 | 3E | M/M |
| N6 | Nether materials: quartz, glowstone, soul sand and soil, basalt, blackstone, netherrack, ancient debris, gold | none | Mining | Nether miners at player speed (a diamond pickaxe for debris). Soul sand comes home for the wart patch, glowstone for light. Quartz ore gives experience | miners | N1 | 3E | H/L |
| N7 | Nether dangers: water boils, beds explode, lava seas, ghast fire | The water landing is off there (`TerrainSurvival` reads `ultraWarm`) | A player never sleeps there, drinks Fire Resistance, and bridges or rides striders | Never sleep there or place a bed (except X7's (T) use). Fire Resistance (P7). Striders or bridges | everyone there | — | 3E | — |
| N8 | Netherite | none | Upgrade at the smithing table | The ROADMAP row; the council counts the stronger gear as it counts armour | blacksmith | N3, N6 | 3E | H/M |
| N9 | The Wither | Designed as a boss hero (`BOSS_HEROES.md`); the token chest is not built | A player summons it far from home and fights it for the star | The ROADMAP boss raid: summoned well away from any base, the three skulls needing G1 and G4 (wither skeletons spawn only near a player). The beacon follows (U5) | soldiers | G1; G4 | 3F | H/L |

### 2.20 The End (Z)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| Z1 | The Ender Dragon | Designed (ROADMAP boss raids; `BOSS_HEROES.md`); a boss for hero damage caps | A player kills her | The ROADMAP row: crystals first (archers on the open ones, climbers on the caged ones), keeping clear of her breath and the void. Beds are (T) (X7). The exit portal lands a party at the world's spawn, not at home: its walk home and expected return are planned. Her strafes, charges and landings pick only players today (checked), so an NPC party is ignored except where she happens to pass: G2 ports her choice of target first | soldiers, archers | O7; G2 | 3F | H/L |
| Z2 | End cities and End ships | none. Shulkers target players | Elytra, shulker shells, a dragon head, chests | After the dragon: an End party loots a city for elytra (V9) and shells (B17). G2 for shulkers; their Levitation is a fall risk the edge sense must know | party | G2; Z3 (gateways) | 3F | M/L |
| Z3 | End gateways | none | A pearl thrown in, or a walk in, reaches the outer islands | A place anyone may use, as a portal is (Q1: yes, owner 2026-12-02) | party | none | 3F | M/M |
| Z4 | Dragon's breath | none | Lingering potions | P16, and through them tipped arrows (W5) | field medic | Z1 | 3F | M/S |
| Z5 | The dragon egg and the dragon head | none | Trophies | A trophy for the leader's hall, taken as a player takes it (a torch under it, or a piston) | builder | Z1 | 3F | L/S |
| Z6 | Respawning the dragon | — | A player summons her again with four crystals | Not for factions: the first-kill token is the mod's only reward, and nothing calls for a second fight | — | — | no | — |
| Z7 | The end poem, the credits, spectator mode | — | A player's screens | Not for factions | — | — | no | — |

### 2.21 The environment (L)

| # | Element | Today | Gap | Proposed use | Role | Needs first | Wave | V/E |
|---|---|---|---|---|---|---|---|---|
| L1 | Day and night | Built: the night rule (day time 13000 to 23000) keeps woodcutters and fishermen within 16 blocks of the walls. A day's remote work is expected home at nightfall. Heroes may rise at nightfall | A player keeps watch at night and times raids by the clock | Guards keep a night watch on walls and towers. A council may time a raid's arrival for dawn or night: the sky is common knowledge | guards, council | towers (3A) | 3A | M/S |
| L2 | Rain, thunderstorms, lightning | The fisherman bites sooner in rain. Rain douses a burning NPC. Heroes do not take off for a travel flight in a storm | A player comes in from a storm | Remote workers treat a thunderstorm as night. Lightning rods (U4); firefighting (L6) | remote workers | none | 1F | M/S |
| L3 | Snow and snow layers | A planned block may replace snow | Snowballs, snow blocks, snow golems | S1, M18 | — | — | 1E; 3A | — |
| L4 | Light and monster spawning | Light comes from the blueprint (wall torches every 7 blocks, lantern posts), miners' stairs and cave workers (a torch where block and sky light are both under 8). Nobody relights a broken torch. Whether any yard cell sits at block light 0 was not measured. Overworld monsters spawn only at block light 0 | A player lights every dark spot round home | First measure a built base's block-light-0 cells (a dump or a GameTest). Then the builder walks a light round at dusk: any cell in the walls box, the farm or the pen where a monster could stand at light 0 gets a torch, and broken torches are put back. Light stops spawns for everyone, so it treats both sides alike | builder | none | 1F | M/S |
| L5 | Darkness and an NPC's sight | NPC sight is a line of sight; Blindness and Darkness cut it to 5 blocks. Light never enters a sight check, so scouts, watchers, witnesses and the alarm see as far on a moonless night as at noon. Vanilla mobs do the same | A player sees little at night without light or Night Vision | Not yet (Q3, owner 2026-12-02): designed with the towers' lights in 3A, since it changes every night recon, every alarm and every night raid | everyone's eyes | the towers' lights (`strategic_buildings.md`) | 3A | M/M |
| L6 | Fire and firefighting | NPC paths avoid fire; a burning NPC seeks water or drinks Fire Resistance. Nobody puts a fire out. Bases are wood-roofed among woods | A player puts out fire with a hit or a water bucket | Any NPC at home that sees a fire in the walls, the grove or the farm puts it out with a hit, the builder first, with a water bucket for a spreading fire. The builder's repair plan replaces what burned. Seen at home, so known at home | builder, anyone at home | K2 | 1F | M/S |
| L7 | Water flow and sources | Built where work meets water: miners plug water and lava; the dig-out opens no path for a fluid; the farm has a channel | A player digs an infinite water pool | The builder digs a small infinite pool in each base and outpost (two sources from the farm channel with a bucket). Buckets, bottles, firefighting and casting all draw from it | builder | K1 | 1F | M/S |
| L8 | Moats | none | A ring of water round the walls | (T)(D) A water moat (Q4); a moat of lava only where `trapper.md` 3.5 allows it (the lead reading R5): at outposts and towers now, at a main base once raiders' water buckets land (`trapper.md` TP7) | builder | at a main base, a counter (Q4's rule) | 3A (T)(D) | L/M |
| L9 | Lava flow and obsidian casting | Built safety: climbing out, the edge sense, pathing round, plugging | A player casts obsidian with water on a lava source | Casting the portal frame: a miner with a water bucket pours over lava sources it finds and mines the obsidian, or casts the frame in place. Lava pours are (T)(D), allowed for defenders (the lead reading R5; X9); lava walls have no design yet (lead default: one would come under the same rule, with its own counter; a lava moat, `trapper.md` 3.5, is a different thing). The trapper gathers lava only where its people saw it | miner, trapper | K2 | 3E | M/M |
| L10 | Powder snow and freezing | NPC paths never step into it at walking height, but may cross a trench flush with the ground and sink (read, not run, 2026-12-03; `trapper.md` 1.3). Designed rule (PROPOSED, `trapper.md` TP2): NPCs avoid only powder snow their faction knows, enemies only what their people saw. Heroes with snowstride never freeze | Leather stops freezing | A4; X10 | — | — | 1E | — |
| L11 | Drowning and swimming | Built: a float goal; swimming costs exhaustion; vanilla's air supply for all; breaking under water is slowed | Respiration, Water Breathing, air pockets | Helmets with Respiration and Aqua Affinity for water workers (E7), Water Breathing (P11). Air pockets are not needed while miners plug water | — | — | built; 1E | — |
| L12 | Falls and the water landing | Built: vanilla fall damage; the safe drop; the edge sense near a pusher; the water landing for a member carrying a filled bucket | A player lands on hay, slime or in water, and wears Feather Falling | Supply the bucket (K2), Feather Falling (E7), hay or slime at a tower's foot (U10, U7) | — | — | built; 1E; 1F | — |
| L13 | Phantoms and skipping the night | none. Phantoms spawn only for players who have not slept; only sleeping players skip the night | — | Not for factions: player rules. An NPC never skips the night. Membranes reach a faction only through its member player's nights or loot | — | — | no | — |

### 2.22 Not for factions, in one list

Each of these is in a table above, with its reason:
- the bundle (experimental);
- the command block and spawner minecarts, and creative and operator items in general (command blocks, structure
  and jigsaw blocks, barriers, light blocks, debug sticks, spawn eggs, knowledge books);
- bedrock and reinforced deepslate (not obtainable);
- skeleton and zombie horses, the illusioner and the giant (they come only near a player, or never in survival);
- the cartography table;
- trapped chests, except as the trapper's TNT bait (B16, changed 2026-12-02);
- the crafter;
- droppers, comparators, observers and daylight detectors;
- target blocks, jukeboxes and lecterns;
- sculk shriekers;
- conduits (for now);
- honey blocks;
- decorative blocks and entities, outside base styles;
- the recovery compass and the lodestone;
- renaming at the anvil;
- Swift Sneak, Riptide for ordinary NPCs, and Wind Burst;
- parrots, fish and tadpole buckets, mooshrooms (M22), and the animals of M12;
- Luck, and Bad Omen and Trial Omen as effects;
- pillager patrols and the wandering trader's spawning (world rules);
- phantoms and the night skip;
- a bed or anchor as a spawn point;
- respawning the dragon;
- the end poem, the credits and spectator mode;
- chorus fruit as a meal.

## 3. Waves

Each wave is a set of batches. A batch is one system's change, small enough to build, test and check in a campaign on
its own, as the project's rule asks (HANDOFF 4). A batch that changes fights is also judged by `tools/warcheck.py`'s
launch table (the raids launched, their basis and outcome) against the last campaign's: in the knowledge live check, 2
of 15 settlement raids took their target. Sizes are rough: S is a day's task with its tests, M a few, L a design pass of
its own.

### 3.0 Four prerequisites that gate most of Phase 3

They are named once here, and the rows refer to them.

**G1. An NPC's kill counts as a kill.** Vanilla drops a mob's experience only if a player hurt it in the last 5
seconds. Its "killed by player" loot drops only when a player dealt the last damage. Nothing in the mod credits an NPC
or a hero as one: `KillCredits` sets the last attacker as a mob, never as a player.
- *The rule:* for drops and experience, a kill by a faction NPC or hero counts as a player's kill, with the same 5-second
  window and its weapon's Looting.
- *What it gates* (checked in vanilla's entity loot): blaze rods, so brewing and eyes of ender; breeze rods, so wind
  charges and the mace; wither skeleton skulls, so the Wither; spider eyes from spiders; rabbit's feet; phantom
  membranes; the evoker's and vindicator's emeralds; drowned copper; tipped arrows from strays and bogged; the rare
  drops of zombies; and the equipment a mob wears or holds (a drowned's trident, a pillager's crossbow), which
  `Mob.dropCustomDeathLoot` drops only after a player's recent hit (checked).
- *What it does not gate:* totems, pearls, slime balls, ghast tears, magma cream, shells, ominous bottles, gunpowder,
  feathers, string and bones.
- *Equal treatment:* this removes a rule only NPCs suffer.
- *Balance:* kills start to feed the faction's experience pool, so more enchanting. Watch it in the 1K campaign; with
  G4, the kills there are mostly the Hollow's.
- *The mechanism is open.* Vanilla types both hooks to `Player` (checked): `LivingEntity.lastHurtByPlayer` and the loot
  parameter `LAST_DAMAGE_PLAYER`. So an NPC cannot simply be assigned to them. Two routes for the lead:
  - (a) A NeoForge fake player stands in as the last player attacker for the NPC's killing blow. It must earn no
    advancement or stat, and must trigger no other player-only rule (villagers' gossip, golems' anger).
  - (b) The mod rolls the mob's player-kill pools and its experience itself, in NeoForge's drop events, when a faction
    member dealt the last damage within the 5 seconds. Its equipment drops are rolled the same way.
  Route (b) touches less of vanilla.
- *Size:* M. It lands in its own batch, 1K (3.1).
- *Not checked:* whether a player's kill of a faction NPC already drops its experience.

**G2. Monsters that hunt only players hunt NPCs too.** Each one uses its own vanilla conditions:
- blazes and ghasts (a ghast within its height band);
- slimes and magma cubes;
- guardians (their minimum range);
- shulkers;
- breezes (players and iron golems today);
- ravagers;
- hoglins (players only, checked);
- silverfish and endermites (players only, checked);
- piglins, by the gold rule, and piglin brutes, which attack a player on sight but an NPC only once angered (checked);
- endermen at an NPC's gaze, with the carved pumpkin answer;
- the Ender Dragon, whose strafes, charges and landings pick only players (checked).

Phantoms stay players' (L13).

Without G2, a fortress, a monument, a trial chamber, a raid's ravagers and an End city are safer for an NPC than for a
player. Zoglins, the warden and the Wither already hunt any living thing (checked), so they need nothing. G2 lands at the start of 3D, before the first trip to where those mobs live. It makes the world harder for
NPCs, so it is checked with the expedition's own campaign. Size: M.

**G3. Ports of the vanilla rules typed to `Player`.** Each use that needs one ports it with vanilla's numbers, in the
wave that first needs it. Each port is tested with an NPC and a mock player in the same case, as the hero tasks do.
The list:

| Rule | Wave |
|---|---|
| a held use's container back (the bowl, the bucket and a potion's bottle go only to a player, honey's bottle to others only at the stack's last; 4.1) | 1U |
| a potion spent for its drinker (`PotionItem` spends only a player's; 4.1) | 1U |
| a click use (`Item.use` takes a `Player`; 4.1): the path, then bottles o' enchanting and snowballs | 1U; 1C, 1E |
| the turtle helmet's breathing | 1A |
| Mending's repair from orbs | 1A |
| villagers' trade gossip | 1C |
| a tripwire disarmed with shears | 2B |
| a bed's or an anchor's blast on use | 3E, 3F |
| a tamed animal's owner and its commands | 3B |
| a saddle and the stick for riders | 3B |
| a boat's paddles | 3C |
| the zombie villager's cure and its gossip | 3D |
| the allay's hand-over | 3D |
| trial spawners and vaults | 3D |
| maps drawing for their holder | 3D |
| the mace's smash | 3D, 4 |
| the trident's throw | 3D, 4 |
| a beacon's effects | 3F |
| an elytra's start | 3F |
| a melee blow turning a ghast's fireball (`Player.attack`) | 3E |
| an elder guardian's Mining Fatigue and the warden's Darkness, which reach players only | 3D (late) |
| the dragon's choice of a target for her strafes, charges and landings (with G2) | 3F |

**G4. Monsters live only round a player (a world rule).** Checked in the 1.21.1 sources:
- natural spawning runs only in chunks within 128 blocks of a player (`ChunkMap.anyPlayerCloseEnoughForSpawning`). In
  a chunk the mod keeps ticking, NeoForge lets the spawner run (`ServerChunkCache`, `shouldForceTicks`), but vanilla
  still refuses a monster that would stand more than 128 blocks from the nearest player
  (`NaturalSpawner.isValidPositionForMob`), and finds no player at all when none is in the dimension;
- a monster that strays farther than 128 from every player despawns (`Mob.checkDespawn`);
- a spawner wakes only for a player within 16 (`BaseSpawner.isNearPlayer`);
- the mod spawns no monster of its own except the Hollow's zombies and skeletons (`BaseBuilder`).

So, away from the player, a faction meets only the Hollow's monsters and those a structure places when it generates:
a mansion's illagers, a swamp hut's witch, ocean-ruin drowned, a monument's three elder guardians, a bastion's piglins
and hoglins, End city shulkers and the dragon (checked). On the dedicated-server harness (HANDOFF 4) no player is online,
so campaigns there see no natural monster at all.
- *What it gates:* gunpowder from creepers and ghasts; string and spider eyes from spiders; pearls from endermen; slime
  balls; witches' drops; magma cream; ghast tears; every blaze rod (no chest holds one), so brewing, eyes of ender, fire
  charges and copper bulbs; wither skeleton skulls; an outpost's pillagers; guardians; hoglins outside bastions.
- *What it does not gate:* anything mined, farmed, crafted, traded or found in chests; structure-placed mobs; the Hollow.
- *Equal treatment:* the rule counts a faction member as nobody. A player near a base brings monsters to it; a faction
  alone has none, which makes it both safer and poorer than a player.
- *The owner decided* (Q6, 2026-12-02: "default"): **answer (c)**. Faction members count as players for monster
  spawning only at a structure they are raiding or exploring, and at a spawner within 16 blocks (the sent item said
  "next to a spawner"; 16, vanilla's spawner range, is the plan reading). It lands with G2 at the start of 3D (the
  plan's placing). Of the three answers, (a) would have brought back nothing and (b) everything. (c) brings back a
  structure's own spawns (a fortress's blazes, wither skeletons and magma cubes; an outpost's pillagers; a swamp hut's
  witches; a monument's guardians, checked in `Structures`) and spawner mobs (a dungeon's zombies, skeletons or spiders,
  a mineshaft's cave spiders, a fortress's blazes): so blaze rods, wither skulls, magma cream and some gunpowder, but no
  creeper, enderman, slime or ghast. Those stay round the player; that player-only rule is kept and named.
- *Campaign checks under (c):* a row whose source is a structure's own spawns or a spawner is checked from 3D on with no
  client, once the rule lands. A row whose source is a creeper, an enderman, a slime, a ghast or any monster in the open
  world still carries G4: its campaign check needs a client online near the site, or a GameTest that spawns the mob
  (4.8).

### 3.1 Wave 1: now, beside the built systems

Wave 1 has nine batches. 1U and 1K come first, because later rows lean on them; the rest are independent of each other
unless a row says so, and each can land between other work. None is a defence boost or a `breaching.md` 13 tactic.

| Batch | Items | Roles extended | Depends on | Size | Tests and campaign check |
|---|---|---|---|---|---|
| **1U The use-item layer** *(addition)* | 4.1 and the first rows of 4.2: `npc/ItemUse` and `logic/use/UseRules`. The held path: eating and drinking through the item's own use, the potion spent, the bowl, bottle and bucket returned once, the cooldown map. The click path: throws at 4.1's speeds, buckets. F2 and F14 (no chorus fruit or ominous bottle (S7) as food or recruitment pay). Today's `FactionNpc.eat` and `TerrainSurvival.drink` moved onto it | every NPC | none | M | Unit tests for `UseRules`. GameTests, each with an NPC and a mock player and a sabotage: a stew gives its bowl back; a potion drunk is gone and its bottle is in the pack; the ominous bottle is never eaten. Campaign: eating and Fire Resistance drinks as before (the roll call, `TerrainSurvival`'s counters) |
| **1K Kill credit (G1)** | G1: drops, experience and equipment drops for a member's kill; E1's kills | every fighter | none | M | GameTests: a mob killed by an NPC drops its player-kill loot, experience and worn gear, as when a mock player kills it; a sabotage. Campaign: the pool grows by kills; with G4 they are mostly the Hollow's, so a lair raid is the check |
| **1A Equal-treatment fixes in built code** | T7 (shears wear); V7 (getting out of a vehicle); E2 (Mending); E13 (curses); A3 (turtle helmet); W4(1) (the crossbow recipe); O1 (structure sightings by line of sight); K5's 6000-tick wait dropped once milk has a use (1D); U3's sight through glass and panes (Q3: yes, owner 2026-12-02; iron bars and this batch are the plan's; shots keep the collision ray) | every NPC; scouts; blacksmith | none | S-M (about 9 small tasks) | A GameTest per fix: an NPC beside a mock player where a port is involved, each with a sabotage. Campaign: scouts' village and outpost reports are fewer but true (O1). Count the reports against `/locate`. The recon coverage tables of `recon.md` 3.3 re-run with sight through glass (U3) |
| **1B The workshop** | B1 (the game's recipe manager); B2 (glass, smooth stone, bricks; U3's windows repaired); B3 (blast furnace); B5 (stonecutter); T3 (sand, gravel, flint); K1 (buckets); A1 (diamond armour forged); T14 (a miner's clock) | blacksmith, smelter, builder | none | M | GameTests: planks keep their species; a broken pane is repaired from smelted glass. Campaign: glass made and windows repaired; diamonds spent on armour, not piling up |
| **1C Enchanting, the anvil and trade** | C3 (sugar cane, paper, books); B11 (15 bookshelves); E3 (books applied); E4 (books, rods, shears enchanted); B9 (grindstone); B10 (merging); D2 (offers with a second cost); E5 (librarians' books); D3 (reputation, Haggler kept as a trait); D7 (the wandering trader); T23 (bottles o' enchanting); E1's pool opened to member players (Q5: yes, owner 2026-12-02) | farmer, builder, enchanter, blacksmith, trader | 1B (the recipe manager, for books and shelves); 1U (the bottle's throw) | M | GameTests: a book is applied at vanilla's cost and refused at 40 levels; a two-cost offer is bought; a trader's price falls after trades as a player's does. Campaign: level-30 offers appear; books from fishing treasure end on soldiers' gear |
| **1D Farm, pen and food** | Step 1, the farm and the pen: M3 (sheep led home); T18 (leads); M4 (hunting); T5 and C1 (more tilled land); T21 (bone meal, composter); C2 (stems); C8 (mushrooms); C9 (apples, after a count); F15 (berries); U10 (hay bales); I3 (jack o'lanterns from C2's pumpkins); T8 (cobwebs cut, pumpkins carved). Step 2, the kitchen and trip food: F12 (kelp); F3 (trip food); F6 (enchanted golden apple, once 1G brings one); F7 (golden carrots); F8 (cake, pie); F9 (soups); K5 (milk drunk as a cure); P19 (witch drops) | farmer, carer, butcher, chef, woodcutter, cave workers, blacksmith | 1U for soups and milk (step 2); 1G for F6; arrows.md 5.3 for chickens | M: two steps of about 8 S tasks, each with its own campaign | GameTests per job step. Campaign after step 1: wool and leather in store, more food grown. After step 2: food shortages fewer than in the last campaign; milk used |
| **1E Gear choice and small fight uses** | Step 1, gear: E7 (gear by purpose, 4.3, with the trip's purpose as a new field; L11 and L12's helmets and boots); A4 (leather for snowy trips, L10); T2 (tool swap to break blocks); W12 (mace and trident power). Step 2, fight uses: W2 (shield breaking); W10 (shield on telegraphs; scouts carry one); E8 (Punch at edges); L3's snow for S1; S1 and S2 (snowballs, eggs); W4(2) (a loaded crossbow on watch, after arrows.md); E10 (Piercing at a breach). W13's totem moved to 3D with its source | soldiers, archers, crossbowmen, scouts | 1U (throws); arrows.md for W4(2) | M: two steps | GameTests per use with a mock player on the other side. **Fight-changing:** a campaign judged with `warcheck.py`'s launch table against the last one, and hero fights watched (shields on telegraphs and snowballs on weak points make heroes easier to fight) |
| **1F Water, fire, light and weather** | K2 (filled buckets for fallers, so L12's landing fires; pours on fire); K3 (lava fuel); L7 (an infinite pool); L6 (firefighting); U4 (lightning rods); L2 (a storm is night for remote work); L4 (the light round, after measuring); I1 (torches relit); S5 (the station bell, bought) | builder, smelter, woodcutter, recon scout, soldiers, trader | 1B (buckets); 1U (filling and pouring) | S-M | GameTests: a recon scout knocked off its pillar with a filled bucket lands unhurt; a fire in the yard is put out. Campaign: the water landing fires in the wild; no unexplained burnt trunk |
| **1G Chests underground** | O2 for mineshafts and dungeons; O8; O9; U12 (spawners left alone until 3D, where Q6's answer (c) lets a member next to one wake it; 16 blocks is the plan reading of "next to") | miners, cave miners, cave explorers | 1A (O1's sight rule for what is "seen") | S-M | GameTests: a miner opens a chest minecart it sees and never one it does not. Campaign: saddles, name tags and golden apples reach the storehouse |

These waited for the owner until the answers of 2026-12-02 (section 6). Where each now lands:
- Q2, ranged parity and Multishot (W3, W4(3), E10): with the TNT expert, 2B;
- Q3, sight through glass (U3): here, in 1A. Glowing (4.5): with the first Glowing source a faction uses. That is not
  W5's spectral arrows of 3E: the built hero engine already applies vanilla Glowing (a mark with glow, `HeroEffects`; a
  taunting hero, `HeroStatus.taunt`), and the slice kits use it (Ilsabet's taunt, Ambrose's hex), so it does not wait
  for 3E: it lands in wave 1. Which wave 1 batch carries it is the plan's choice, not the owner's words, and is not
  made yet. Darkness (L5): not yet, designed with the towers' lights in 3A;
- Q5, the pool opened to member players (E1) and Haggler kept beside the reputation port (D3): 1C. The undead's half
  damage (M20) is dropped at the start of 3D;
- Q6, answer (c) (G4): at the start of 3D. Until then, and for creepers, endermen, slimes and ghasts after it, a
  campaign check that needs a natural monster runs with a client connected near the site, or the use is proved in
  GameTests and the report says so.

### 3.2 Wave 2: with ROADMAP Phase 2's roles

| Batch | Items | Roles | Depends on | Size |
|---|---|---|---|---|
| **2A The field medic before the Nether** | Golden apples handed out (F5); milk (K5); honey (F11) from *(addition)* an apiary (M7, I6); oxeye daisy and dandelion stews (F10, C10); glass bottles (T24). Brewing itself is 3E, as the ROADMAP row already says ("potions come after Nether expeditions") | field medic (new, Phase 2); farmer | 1U (F2), 1D (milk), 1B (glass) | M-L (a role) |
| **2B The TNT expert** | As `breaching.md` X1-X6: TNT (X1), flint and steel (X2), Flame arrows on TNT with the grief check answering for NPCs as for players (X4), Blast Protection picks (E7), Flame (E9), shears on tripwires (T8, a G3 port). The desert pyramid's TNT comes with 3D. Gunpowder is G4's: creepers spawn only near a player under the owner's answer (c) to Q6, so the TNT expert's stock comes from chests (1G, the pyramid), from swamp-hut witches (from 3D, under answer (c)), and from creepers near the player. Ranged parity lands here (Q2: yes, owner 2026-12-02): W3's player arrow speed and range, W4(3)'s bolt speed and E10's three Multishot bolts, judged with the launch table, so raids gain as walls do. Once the owner picks them: (T) W6 crossbow rockets, T11 the rod's pull | TNT expert (new, Phase 2); archers, crossbowmen | `breaching.md`; `arrows.md` | L (its own design) |
| **2C The rail engineer** | Rails of every kind, minecarts, chest and hopper carts unloading at the storehouse, the furnace cart (V8, R9); mineshaft rails (O8); once the owner picks it, (T) X5 the TNT cart | rail engineer (new, Phase 2); hauler | 1G for looted rails | L |

The `breaching.md` 13 tactics that fit wave 2 (W6 rockets, T11 the rod's pull, X5 the TNT cart) wait for the owner's
pick (3.7).

### 3.3 Wave 3: with ROADMAP Phase 3

Phase 3 is the largest wave. Its six parts follow the ROADMAP rows they serve, and each is its own design pass where
the row is large.

| Part | Items | Roles | Depends on | Size |
|---|---|---|---|---|
| **3A The vanilla parts of strategic buildings and outposts** (`strategic_buildings.md`) | U1, the ladder link: needed for ladder towers and wall walks (the first tower, `strategic_buildings.md` 3.1, climbs an inner stair and needs none). Then U2 (scaffolding, with C4 bamboo); T12 (the lookout's spyglass, its rule there); S4 (goat horns); S5 (bells at outposts); I5 (signal fires); R6 and R7 (tripwire alarms, note blocks; the trapper strings the wire, `trapper.md`); I4 (campfire cooking); B15 (barrels); S6 (plain banners); I10 (signs); U7 and U10 (slime or hay at a tower's foot); T4 (paths); T17 (written dispatches, with M11 ink); C10 (flowers and dyes); L1 (the night watch); R2, R4, R5, R8 (trapdoors, plates, levers, wiring); U14 (building materials, as templates ask); W3 (archers on towers, once ranged parity is in from 2B); L5 (darkness, designed with the towers' lights: the owner's answer to Q3); I7 (bedrolls); B14 (a post's chest) | builder, lookout, scouts, trapper | the buildings themselves; U1 before ladder towers and wall walks | L |
| **3A defence-side** (Q4: allowed, owner 2026-12-02, for the six things it named; the second answer of the same day adds the trapper's traps and a separate message lava, piston gates and obsidian walls, as the lead reads them, section 6; the owner's answer of 2026-12-03 to `trapper.md` 11 makes the bait's distance, field traps, who pours lava and faced gates his decisions) | (D) R1 (a gatehouse with iron doors), M17 and M18 (golems; snow golems with L3's snow), L8 (moats). (T)(D) the trapper's traps (`trapper.md` TP0 to TP9; the lead reading R3): R2's covered pits (TK1), R9 and X11 (wire and plate traps that fire dispensers, TK2, TK3), X10 and K4 (powder snow, TK4), cobweb screens (TK5) and B16 (TNT bait beyond 16 blocks of the walls, TK7; the distance the owner's decision since 2026-12-03). X9 (defenders' lava pours and dispenser lava, TK6; the lead reading R5; who pours the owner's decision since 2026-12-03). The piston gates of R10 and X11 (`strategic_buildings.md` ST8; the lead reading R5). U11's obsidian walls and faced gates (ST9; the lead reading R5; faced gates the owner's decision since 2026-12-03) come with 3E's obsidian. X11's TNT cannons stay the owner's pick (3.7) | builder, gatekeeper, trapper, guards | at outposts and towers, the buildings themselves; at a main base, an attack tool that counters each one, landing with it or already there (the plan reading of "together with"; `trapper.md` 3.6 lists each counter), checked in a campaign | M each |
| **3B Animals, mounts and pack animals** | The owner and rider ports (G3), with T20's saddles and sticks. M14 (cats; (D)); A3's scutes from M8; T9's brush for scutes; T18's caravans and hitching. Then M13 (dogs, *(addition)* a kennel) and A5 (wolf armour) with M9 (armadillos); V1 (horses, *(addition)* a stable) with A6 (horse armour) and T19 (name tags); V2 (donkeys, mules); V3 (llamas); V4 (camels); M5, M6, M8 (rabbits, goats, turtles). Trips planned at the ride's speed (the roll call) | animal carer (extended); scouts, messengers, hauler | G3; O2 (saddles); far-apart starts for V3 | L |
| **3C Boats** | The rowing port (G3), then V6 (boats, chest boats, rafts; *(addition)* a dock); T10 (fishing from a boat); U9 (ice roads, late) | scouts, fishermen, traders | G3 | L |
| **3D Structures and their raids** | G2 and G4 first (M20 with the undead's half damage dropped, Q5; G4 by Q6's answer (c), with U12's spawners). K6 and M10 (axolotls, late); U16 (sponges, late); B20 (villagers' workstations). Then O2 for every structure; O4 and O5 (outpost and mansion raids, the ROADMAP row, with corrected loot); S3 (ender pearls with a player's costs, Q1; over a wall only once the owner picks it); S7 (bottles kept); M16 (allays); W13 (totems held, and handed to the best raiders, 4.2); T16 (explorer maps); T15 (scouts' maps); T13 (compasses); O6 (trial chambers, *(addition)* an expedition camp; W7 tridents, W8 the mace, W9 wind charges, E11, E12); O10 to O13 (pyramids, temples, igloos, wrecks); T9 (*(addition)* archaeology); D4 to D6, D8, D10 (*(addition)* the trading post: workstations, breeding, cures, raid defence, golems' rule); O16 and O17 (ancient cities, monuments: late); R12 (sculk sensors: late) | soldiers, cave explorer, trader, scouts | G1, G2, G3, G4 (answer (c)); 1G | L (several design passes) |
| **3E The Nether and brewing** | N1 (portals, *(addition)* a portal post) with L9 and K2 (casting), X2 (the portal lighter) and O14 (ruined portals); N7 (its dangers); W1 and A1 (netherite gear); T20 (the strider's stick); T24 (bottles); F13 (harmful foods kept as brewing stock); (T) X8 (anchors as bombs, once picked); N2 (fortress raids); N3 (bastions, the gold rule) with A4; N4 (*(addition)* the Nether trader); N5, N6 (mobs and materials); N8 and B8 (netherite at the smithing table); C7 (the wart patch); B12, B13, P1 to P17 (brewing: the field medic as brewer, every potion, splash); W5 (spectral arrows from glowstone); X3 (fire charges); V5 (striders); I2, I3 (soul torches, glowstone); R14 (copper bulbs); E7's Nether picks; U11 (obsidian, with the builder's walls and faced gates of 3A's defence side); U8 (magma floors and bubble columns, (D)) | field medic (brewer); soldiers; miners; trader; blacksmith | G1 and G4 (blaze rods, wither skulls), G2, G3 (the fireball), per-dimension look-ups, the roll call's Nether returns | L (the ROADMAP rows "Nether expeditions", "Nether fortress raids", "Netherite") |
| **3F The End and the bosses** | O7 (strongholds, eyes of ender); A7 (carved pumpkins against endermen); C11 (chorus); (T) X6 and X7 (crystals and beds, once picked); Z1 (the dragon); N9 (the Wither) and U5 (the beacon); Z2 (End cities); V9 (elytra, with W6 rockets); B17 (shulker boxes); Z4 and P16 (dragon's breath, lingering potions) with W5 (tipped arrows); Z3 (gateways, Q1: yes); Z5 (trophies); B18 (ender chest, late); F14 (chorus as purpur) | soldiers, scouts, archers, field medic | 3E; G1 and G4 (skulls, blaze powder); G2 (shulkers, the dragon's targets) | L (the ROADMAP row "Boss raids") |

**Order inside each part.** A part is several batches, each built, tested and checked in a campaign before the next:
- **3A:** (1) U1, the ladder link, before any ladder tower or wall walk (the stair tower of `strategic_buildings.md` 11
  does not wait for it); (2) the tower's and post's furniture and signals: T12, S4, I5, I4, B15, I10, I7, B14, U7, U10,
  T4, L1; (3) the posts' alarms: R6, R7, R2, R4, R5, R8, and S5 once a post keeps two on duty; (4) S6 banners with C10's
  dyes; (5) T17 dispatches with M11; (6) U2 scaffolding with C4, U14 as templates ask, W3 once 2B's ranged parity is in;
  L5's design of darkness with the towers' lights. (7) The defence side (the (D) rows Q4's answer of 2026-12-02 allowed,
  the trapper's traps the second answer added, and the lava, piston gates and obsidian walls of a separate message,
  section 0, rule 5): at outposts and towers as they are built; at a main base each only together with an attack tool
  that counters it (one landing in the same wave or already there, the plan reading; `trapper.md` 3.6), checked in a
  campaign. The trapper's own order is `trapper.md` 10 (TP1 to TP9).
- **3B:** (1) the owner port (G3) and M13 dogs with the kennel, A5 and M9; (2) the rider ports, V1 horses with the
  stable, the roll call's ride speed, T19, A6; (3) V2, V3, V4, pack animals and caravans; (4) M5, M6, M8, A3's scutes,
  T9's brush. M14's cats come home here; their defence use is the owner's pick (section 0, rule 5).
- **3D:** (1) G2, and G4 by Q6's answer (c) (U12's spawners woken, M20's half damage dropped), with O2 for every
  structure; (2) O4 and O5 raids with S7, M16, W13 and S3's pearls (over a wall only once the owner picks it);
  (3) maps: T13, T15, T16; (4) the trading post: B20, D4-D6, D8, D10; (5) trial chambers: O6, W7, W8, W9, E11,
  E12; (6) O10-O13 and T9. Late: O16, O17, U16, R12, K6, M10.
- **3E:** (1) per-dimension look-ups, N1 with L9, K2, X2, O14, N7 and A4's gold piece; (2) N6 mining, N8 and B8
  netherite, W1, A1; (3) N2 fortress raids (G1, G2, G4) and the brewing they open: C7, B12, B13, P1-P17, T24, F13, W5,
  X3, R14, I2, I3; (4) N3 bastions and N4 bartering; N5, V5, T20, U11 (obsidian walls and faced gates, and the
  pickaxe breach of `trapper.md` TP8 for a full ring); U8's dragging moat under 3A's defence rule
  (a moat only as the plan reading; its magma floor is the owner's pick); X8 once the owner picks it.
- **3F:** (1) O7, strongholds; (2) Z1 with A7 and C11; (3) N9 and U5; (4) Z2, V9, B17, Z3, Z4 with P16 and W5, Z5,
  B18, F14.

### 3.4 Wave 4: with ROADMAP Phase 4 (leaders and heroes)

| Items | Depends on | Size |
|---|---|---|
| The leader's `BannerDesign` made at a loom (B6, S6) and on shields (W11) | L4's leaders | S-M |
| Armour trims in the faction's colours (A2) at the smithing table (B8); leather dyed in them (A8) | the smithing table; dyes | S |
| Copper doors and other style blocks (R1, T6, U13, U14, I2) | `logic/leader/BaseStyles` read by the game | S |
| The mace's smash parity for heroes (W8, with E12's Density), the trident's throw and Loyalty for polearm heroes (W7, E11) | the hero engine | M |
| Hero talents that touch vanilla (`ALCHEMIST`, `SAGE_OF_LETTERS`, `MASTER_CHEF`, `HARVEST_BLESSING`) improve what every faction can already do, never gate it (4.7) | the talents | S each |
| Heroes riding mounts, once the mobility engine knows mounts | 3B; A10-A12 | M |

### 3.5 Wave 5: with ROADMAP Phase 5 (play and polish)

Low value, kept so the list is complete:
- sleeping NPCs (I8);
- cocoa and cookies (C6, F8);
- cactus (C5);
- Leaping (P12);
- iron golem farms (M19);
- the lesser ruins (O15);
- falling blocks as weapons (X12);
- worn iron and gold gear smelted into nuggets (B21);
- storage blocks (U15).

### 3.6 Phase 6: where mod items meet their vanilla counterparts

No wave is placed in Phase 6. Vanilla is never gated, so each Phase 6 item must be worth having beside the vanilla one that comes first:

| Vanilla (wave) | Phase 6 item | What the mod item must add |
|---|---|---|
| horse (3B) | the scout's bike | no feeding or taming, speed on roads |
| boat (3C) | fishing boats with a crew and nets | a crew and nets; the vanilla boat carries one rod |
| elytra (3F) | drones and scouting aircraft | a hover over the yard (`recon.md` 5.6); the elytra is a moving pass |
| spyglass (built) | binoculars, a sniper's scope | as `recon.md` 5.6 and 5.9 and `strategic_buildings.md` set |
| rails and minecarts (2C) | conveyors and delivery trucks | throughput without rails |
| signal fire, horn, written dispatch (3A) | the radio tower (Phase 3, mod-made) | reports at once, not one fact by sight or a book by hand |
| crafter, hoppers (not for factions) | work machines | operators and fuel; the vanilla blocks stay open to players |
| a glass- or torch-lit field (vanilla) | greenhouses and pumps | only the mod's machines; a lit field stays open to every faction |

### 3.7 The `breaching.md` 13 tactics: where each would land

None is planned until the owner picks it (`breaching.md` 13), except the defence side the owner has allowed under the
(D) rule of section 0, rule 5. The answer to Q4 (sent item 4, 2026-12-02) named moats. The owner's second answer of the
same day (section 6) made traps the trapper's (the lead reading R3; `docs/design/trapper.md`): covered pits, wire and
plate traps that fire dispensers, powder snow, cobwebs, dispenser lava and TNT bait beyond 16 blocks of the walls. The
owner's separate message, "Lava piston gates and obsidian walls is ok too", allowed defenders' lava pours, piston gates
and obsidian walls (the lead reading R5, faced gates included as a lead default until 2026-12-03;
`strategic_buildings.md` 2.3). At a main base each still lands only together with its counter (`trapper.md` 3.6). TNT
under a plate or a wire stays out everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not
overruled). Since the owner's answer of 2026-12-03 to `trapper.md` 11, faced gates (question 4), the bait's distance
(question 2), traps outside the walls (question 1) and who pours lava (question 3) are his decisions. The rest stay on
the owner's list, every attack-side tactic and ender pearls thrown over a wall included; this table only gives each
one's prerequisite and the earliest wave it fits. Every one of them is vanilla, so none waits for Phase 6: the second
answer's "Also" line, as the lead reading R4 reads it, leaves room for advanced versions with the tech update, never in
place of the vanilla one. The doc said otherwise for piston gates and TNT cannons, an error (7.2), fixed in
`breaching.md` 13 on 2026-12-02.

| Tactic | Earliest wave | Prerequisite |
|---|---|---|
| Lava pours; lava walls | 3A | buckets (1B), a gatehouse or wall walk; defenders' pours and the trapper's dispenser lava allowed (the owner, 2026-12-02; the lead reading R5; who pours the owner's decision since 2026-12-03, `trapper.md` 11, question 3; `trapper.md` 3.4, TK6, TP7); at a main base only within 3 of a gate, with the TNT breach and raiders' water buckets as counters; a lava moat as `trapper.md` 3.5 says; lava walls: no design yet (lead default: the same rule, with its own counter); a raider's pour still the owner's pick |
| Fire on wooden buildings | 2B | flint and steel |
| Splash and lingering potions thrown | 3E; 3F | brewing; dragon's breath |
| Cobweb traps | 3A | shears (T8, 1D); the trapper's screen (`trapper.md` TK5; the lead reading R3); at a main base with fighters who cut webs (TP5) |
| Pit traps | 3A | the trapper's covered pit (`trapper.md` TK1; the lead reading R3, the owner's second answer, 2026-12-02), under the (D) rule of section 0, rule 5; at a main base with raiders who cut a known wire (T8, TP3) |
| Powder snow traps | 3A | K4's buckets, known powder snow, X10's rule that NPCs avoid only powder snow their faction knows (`trapper.md` TP2); the trapper's trench (TK4; the lead reading R3); at a main base with raiders' leather boots (TP5) |
| Tripwire traps with dispensers or buried TNT | 3A | redstone wiring, 2B; wire and plate traps that fire dispensers are the trapper's (`trapper.md` TK2, TK3; the lead reading R3), under the (D) rule; TNT under a plate or a wire is out everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled); the one TNT use at home is the trapper's bait beyond 16 blocks of the walls (B16, TK7; `breaching.md` 6.5) |
| Moats | 3A | named in Q4's answer (2026-12-02), so allowed under the (D) rule of section 0, rule 5; a dragging moat (U8) counts as one only as the plan reading; a moat of lava allowed at outposts and towers, at a main base once raiders' water buckets land (the lead reading R5; `trapper.md` 3.5, TP7) |
| Obsidian-faced walls | 3E | casting; allowed (the owner, 2026-12-02; the lead reading R5; faced gates, and the full ring waiting at a main base, the owner's decision since 2026-12-03, `trapper.md` 11, question 4): the builder's facing (`strategic_buildings.md` 2.3, ST9); at a main base a faced gate with the TNT breach as its counter, a full ring with the pickaxe breach (`trapper.md` TP8) |
| Piston gates | 3A | a gatehouse; slime balls; allowed (the owner, 2026-12-02; the lead reading R5): the builder's gatehouse variant (`strategic_buildings.md` 2.3, ST8); at a main base with the TNT breach (2B) |
| Sapping (tunnelling under a wall) | 2B | none |
| Scaling with dirt pillars | 2B | none |
| Scaling with ladders | 3A | U1 |
| Ender pearls over a wall | 3D | S3's pearls (Q1, 2026-12-02, settled pearls as an item and for travel; a raider's throw over a wall is still the owner's pick) |
| Wind charges | 3D | G1 |
| Fishing rods to pull | 2B | the hook entity |
| Snowballs and eggs off a ledge | 1E | 1U's click path (the throw itself lands in 1E for blazes and weak points) |
| Crossbow fireworks | 2B | gunpowder, paper |
| End crystals | 3F | the End |
| Respawn anchors as bombs | 3E | the Nether |
| Beds against the dragon | 3F | the End |
| TNT minecarts | 2C | rails |
| TNT cannons | 3A | dispensers, 2B |
| Darkness: breaking torches at night | 1F | matters to NPCs only once darkness is designed with the towers' lights (Q3: not yet; L5, 3A) |
| Gunpowder by trade | 1C | D7 |
| Economic raids | 2B | none |
| Luring monsters | 3D | G4: monsters exist only near a player |
| Boat traps | 1A | V7 makes them harmless to NPCs |

## 4. Cross-cutting rules

### 4.1 The use-item layer *(addition)*

Most rows above are "an NPC uses item X the way a player does". The plan builds that once: `npc/ItemUse` (the game
side) and `logic/use/UseRules` (the pure rules, unit-tested). Each later row adds data and a trigger, not a new
mechanism. Vanilla splits item uses in two, and the layer follows the split (checked in the 1.21.1 sources).

**Held uses** are eating, drinking, the spyglass, the bow's draw, the crossbow's charge, the shield, the goat horn and
the brush.
- They run through vanilla's own `LivingEntity.startUsingItem`. Vanilla ticks the use for any living entity and, at
  its end, `completeUsingItem` runs the item's own `finishUsingItem`.
- So the effects come exact: honey's cure, milk's clear, a potion's effects, chorus fruit's jump, the ominous bottle's
  omen.
- The layer adds only what vanilla gives to a player alone:
  - **the potion spent.** `PotionItem.finishUsingItem` spends the potion only for a player (checked); any other drinker
    gets the full potion back, so vanilla's path alone would be an endless potion. The layer spends it, as
    `TerrainSurvival.drink` already does;
  - **the container back.** Vanilla returns the empty bucket (`MilkBucketItem`), the bowl (`Player.eat`'s
    `usingConvertsTo`) and a potion's bottle only to a `Player`, and honey's bottle to another drinker only when it
    drinks the last of its stack (`HoneyBottleItem`, checked). The layer puts each container in the NPC's pack once,
    never twice, or drops it when the pack is full;
  - **the cooldown** (below).
- Today's eating path (`FactionNpc.eat`, called directly) and Fire Resistance drink (`TerrainSurvival.drink`) move onto
  this path in 1U. That closes the F2 trap.

**Click uses** are throwables (snowballs, eggs, pearls, wind charges, splash potions, bottles o' enchanting, fireworks),
buckets, flint and steel, bone meal, shears on a sheep, leads, saddles, name tags and a trident's throw.
- Vanilla's entry points take a `Player`: `Item.use(Level, Player, InteractionHand)`, `interactLivingEntity`.
- So the layer calls the same world operation with the item's own numbers, as the built water landing already does in
  `TerrainSurvival`. The throw speeds and angles:

| Thrown item | Speed | Angle |
|---|---|---|
| snowball, egg, ender pearl, wind charge | 1.5 | level |
| splash or lingering potion | 0.5 | -20° |
| bottle o' enchanting | 0.7 | -20° |

**The shared rules:**
- **One use at a time.** No use while stunned, and none in the middle of a block break or a swing.
- **Hands as a player has them.**
  - Weapons and tools go in the main hand.
  - The shield, a totem, a held meal or a map go in the off hand.
  - Swapping is what a player does with the hotbar and the off-hand key: one swap, no free second item.
- **Cooldowns per NPC.** Vanilla's `ItemCooldowns` belongs to a `Player`, so the layer keeps its own map with
  vanilla's values:

| Item | Cooldown |
|---|---|
| ender pearl, chorus fruit | 20 ticks |
| wind charge | 10 ticks |
| goat horn | its use time (7 s) |
| a shield knocked aside by an axe | 100 ticks (already built) |

- **Cost.** Durability is worn through vanilla's `hurtAndBreak`, and the item is spent from the stack. Nothing is
  free: no endless snowballs, no potion that is not used up. No item's own path is trusted to spend itself for a
  non-player: each use's test checks the stack after the use (the potion is the known case).
- **Presentation.** Stats, advancements and sounds are the faction's presentation (`FactionAchievements`) and never a
  rule.
- **Heroes** use the same layer:
  - where their kit refuses an item (Riptide, Wind Burst), it is refused;
  - kit items never wear (`HeroCatalogue`);
  - a hero's own moves stay its kit's, not this layer's.
- **Blocks** are placed through the builder's placement, as today, at player speed.

### 4.2 When an NPC uses an item

Each trigger is a row of pure data in `UseRules`: the item family, the trigger, who, the guards, and the knowledge it
needs. The first rows:

| Item family | Trigger | Who | Guards | Knowledge it needs |
|---|---|---|---|---|
| Golden apple (built), enchanted golden apple | under 40% health in a fight; the enchanted one first against a hero or a boss | any fighter | not while stunned | none |
| Totem of undying | held in the off hand for a raid or a defence where a hero, a boss or a stronger party is expected. A swordsman swaps its shield for the totem under 30% health, once, and back when safe | the heroes and the best raiders a council hands them to | one per holder | the council's own plan |
| Milk; honey | bad effects outweigh good ones; honey when only poison is bad | anyone carrying them; the medic | never during Fire Resistance in lava, or during Strength in a fight | its own effects |
| Healing potion | under a health line, as the golden apple | raiders, the medic | — | none |
| Splash Healing | three or more hurt allies within 4 blocks of the aim | the medic | own side only in the cloud | what it sees |
| Harmful splash potion (T) | three or more enemies bunched, none of its own side within 6 blocks of the aim; never Harming at the undead | soldiers | the own-side check of `breaching.md` 6.5 | what it sees |
| Fire Resistance (built) | in lava, or after burning 3 s with no water near; drunk before a Nether trip's first fight | anyone carrying one | — | none |
| Water bucket (built landing) | a fall of more than 5 toward a solid floor; a fire seen at home | fallers; anyone at home | never over lava, water or the void, nor in the Nether | what it sees |
| Shield | a shooter closing (built); a hero's wind-up or ground mark, a lit TNT or a hissing creeper within 6 blocks | swordsmen, scouts | shield toward the threat | what it sees |
| Snowball, egg | a blaze in range; an enemy hero whose snowball weak point its side has seen work. (T): an enemy within 2 blocks of a lethal edge | soldiers of a snowy base | own side not in the line | a weak point seen to trigger, carried home |
| Goat horn, bell | the horn: enemy soldiers seen from a tower or outpost; the bell: a call heard, or the alarm told (R2) | the lookout carrying a horn; the nearest member who heard a call or was told of the alarm, walking to the bell | the horn's cooldown; the bell never rung with its own bell-weak hero within 8 | what it sees or heard |
| Ender pearl (Q1: yes, S3) | a scout cornered; a raider at a wall it cannot pass only once the owner picks that (T) tactic (3.7) | raiders, scouts | only where a player's pearl could land; the 5 damage taken | what it sees |

Every trigger reads only what the NPC sees or carries, or what its faction knows at home (4.5).

### 4.3 Gear chosen from what the faction has

Today every NPC takes the best piece by defence, and weapons by tier and total enchantment levels. Soldiers come
first, and recruits get the best stored (`Job`'s equipment pick, `Recruitment`). The plan keeps that order and adds one
input: **the trip's purpose**.
- The purpose is a new field, set when the trip is planned. Today a trip has only a planned length (`Job.tripPlanTicks`
  returns a duration), so 1E adds the purpose beside it. Examples: a recon, a raid on a Hollow lair, a breach, a Nether
  trip, a snowy route, a water route, a diamond layer.
- The purpose scores pieces and keeps stocks:
  - Smite against a lair its scouts reported as undead;
  - Fire Protection, Soul Speed and one gold piece for the Nether;
  - Blast Protection for a breach;
  - Feather Falling and Projectile Protection for a climber;
  - Respiration and Depth Strider for water;
  - Fortune for diamond and lapis;
  - one leather piece on snowy slopes;
  - a filled water bucket for anyone who climbs;
  - a pickaxe for every soldier.
- Consumables follow `arrows.md`'s "keep" rule: each role keeps a small number and restocks at the storehouse. That is
  2 or 3 golden apples for raiders (built), 1 Fire Resistance for a Nether trip, 16 snowballs at a snowy base, and so on.
  The numbers are PROPOSED for BALANCE.md when each batch is built.
- **Only from the storehouse.** Nothing is conjured.
- **The faction knows what left the storehouse**, as it knows any of its stores. An enemy knows it only by sight (4.4).

### 4.4 What the war council counts

**Its own side.** The council knows its own stores. When it plans a party, it may count:
- the consumables the party takes (healing, golden apples, totems);
- the mounts and dogs at home.

This is not defence tuning: it is the council knowing what it owns.

**An enemy.** Only through a focused recon (`docs/design/recon.md`), unchanged in its shape:
- **Faces, as today.** Each soldier and hero is counted once by UUID, with the power its gear shows. The council counts
  soldiers' armour points and the main hand's tier (`FactionDirector`, `ToolKind.tierOf`). Armour and held weapons are
  visible, so counting them is fair. Fix: the mace and the trident get a power (W12).
- **New faces a watch may count,** only as seen: iron and snow golems, dogs and mounted soldiers in the yard. Each gets
  a PROPOSED weight in the estimate, so the council does not plan against an army it is not told about. Animals
  outside the walls box count as sightings (`EnemySightings`) when seen.
- **Never counted:** potions, totems, pearls, food, or arrows in an enemy's packs, and its stocks of TNT. Packs are not
  visible. A potion in hand or an effect's swirls are, but the estimate counts faces and gear only, as the owner set it. A totem seen to pop, or a potion seen thrown, is at most a line in the faction's chat. It never feeds the
  estimate, which keeps the council's model as the owner set it.
- **The hard defence is unchanged.** These are new counts, not new weights on the old ones. Any row marked (D) follows
  the owner's answer to Q4 (section 0, rule 5): at the main base only together with the attack tool that counters it.

### 4.5 The knowledge rule, sense by sense

Each new sense reaches only those who saw or heard it. It reaches the faction when one of them is home (or, later, by
the radio tower of Phase 3).

| Sense or report | Who learns, and how | Limits |
|---|---|---|
| A structure (O1) | a scout with a line of sight to one of its built blocks within 48; people in it counted in sight | never from chunk data; told at the station |
| A buried structure (trial chambers, ancient cities, strongholds, mineshafts, dungeons, buried treasure) | a member who sees its blocks underground; a bought explorer map (the marked spot only, once the trader is home); a looted treasure map; eyes of ender (the direction, as a player sees the eye fly) | nothing else |
| A chest's contents | the member who opened it | not before |
| A banner or a sign | anyone who sees or reads it, in plain sight: whose ground it is | an unmarked outpost is "a building", nothing more |
| A goat horn | every member, and the player, within 256 blocks: "a horn at X"; members who hear it are alerted (`strategic_buildings.md` 5.2) | not why, not how many |
| A bell | anyone within 32 hears it; members who hear it are alerted, whoever rang it | the main base's "told" rule is unchanged |
| A signal fire (I5) | a member with a line of sight to the fire within its passing-look range as `strategic_buildings.md` 5.3 sets it (64, raised on a platform or by a tool in use), never past 128 | one fact: the post sees enemies. An enemy who sees it learns only that the post is alarmed |
| A tripwire (R6) | the post's staff within the bell's or note block's hearing when it is tripped, who look; an enemy that sees the string within a few blocks | an NPC never avoids a wire it did not see |
| A hero's weak point (S1, I1, S5) | a faction whose people saw it trigger, once the news is home | never from the hero's file |
| A totem's pop; a potion thrown; a mace's smash | witnesses; a line of news at most | never in the council's estimate (4.4) |
| Golems, dogs, mounts in a yard | a focused recon that sees them | counted as faces (4.4) |
| Mounted trips | the roll call plans the trip at the ride's speed (`Whereabouts`) | otherwise mounted members go missing early or late |
| The Nether and the End | the party's news comes home through the portal on foot (the roll call's trips; the Nether side needs its own expected returns); the End's exit portal lands at the world's spawn | the radio tower would need its own rule across dimensions |
| A captured map or written book (T15, T17) | whoever carries it home: exactly what is drawn or written | a player reads the same |
| Villagers' offers | the trader at its visit, dated | — |
| Invisibility (P10), Glowing and darkness (Q3) | the mod's own sight checks (`BaseWatch`, `Alerts`, `RollCall` witnesses) must treat an invisible or glowing NPC and player alike before such potions are brewed. Glowing (Q3: yes, owner 2026-12-02): a glowing enemy is seen through walls within the eyes' reach, by NPCs as by players. It does not wait for W5's spectral arrows of 3E, since heroes already apply vanilla Glowing (3.1). Darkness: not yet, designed with the towers' lights (L5, 3A) | — |

### 4.6 Materials that gate many rows

| Material | Source | Rows waiting on it |
|---|---|---|
| Feathers | chickens (`arrows.md` 5.3), hunting (M4) | arrows; books and quills (T17) |
| String | spiders (any killer, G4), cobwebs with shears (T8), dungeon chests (1G) and desert-pyramid chests (O10), checked | bows, leads (T18), tripwires (R6), scaffolding (U2) |
| Gunpowder | creepers, witches, ghasts (any killer, but each spawns only near a player: G4); dungeon and desert-pyramid chests (1G, O10, checked); the pyramid's trap (O10); the wandering trader (D7, near the player only) | TNT (X1), rockets (W6), splash potions (P16) |
| Paper | sugar cane (C3) | books, bookshelves (B11), maps (T15), rockets (W6) |
| Leather | the pen (M1), hunting (M4), hoglins (G4) | books, item frames, horse armour (A6) |
| Glass | sand (T3) smelted (B2) | windows, bottles (T24), beacons (U5) |
| Slime balls | slimes (any killer, G4), the wandering trader (near the player only) | leads (T18), sticky pistons, slime blocks (U7), magma cream |
| Gold | mining, bastions, ruined portals | golden apples and carrots, the clock, powered rails, bartering (N4), Nether armour (A4) |
| Copper and amethyst | mining, geodes | the spyglass, lightning rods (U4), brushes (T9) |
| Blaze rods | blazes only (G1 and G4): no chest holds one (checked in `VanillaChestLoot`) | the brewing stand, blaze powder, eyes of ender, fire charges, copper bulbs |
| Ender pearls | endermen (any killer, G4), bartering (N4) | eyes of ender (O7), pearls thrown (S3) |
| Emeralds | selling to villagers | bells (S5), books (E5), explorer maps (T16) |

### 4.7 Heroes and their talents

- **Duties.** A hero on a worker duty runs that worker's job (`Jobs.create`), so every worker use here is a duty
  hero's too, at the hero's work mastery.
- **The use layer.** Heroes use it as NPCs do, except for items their kit refuses.
- **Mounts and boats.** A hero riding anything waits until the mobility engine knows mounts (Phase 4). The 27 flyers
  need them least.
- **Talents improve, never gate.** These talents touch vanilla work: `ALCHEMIST` ("a brewing project and potions for
  soldiers once Nether wart is stored"), `SAGE_OF_LETTERS` ("a library project"), `MASTER_CHEF`, `HARVEST_BLESSING`.
  When built, they make vanilla work faster, larger or cheaper for their faction. Every faction still brews, builds a
  library and cooks. Their texts in `logic/leader/Talents` should say so when they are built.

### 4.8 How each batch is tested

- **Unit tests** for every pure rule in `UseRules` and the gear score.
- **A GameTest per use.** It runs in its own `batch`, with test bases through `GameTestBases.register`, spawns at known
  relative positions on the flat test world, and cleans up.
- **Ports are tested both ways.** Where the row is a port of a `Player` rule, the same GameTest runs the case with an
  NPC and with a mock player, and asserts the same result, as the hero tasks did.
- **Sabotage.** At least one sabotage per batch: turn the rule off and the test must fail.
- **A campaign per batch** on a dedicated server (HANDOFF 4). The fight-changing batches (1E, 2B, 3A's defence side,
  3D) are judged with `warcheck.py`'s launch table against the previous campaign.
- **Monsters in campaigns.** The RCON harness has no player online, so no natural monster spawns there (G4). A batch
  whose check needs one (1K's kills, witch drops, gunpowder) runs its campaign with a client connected near the site,
  or proves the use in GameTests and says so in its report.

## 5. Equal-treatment and balance risks

### 5.1 Equal-treatment traps

These are rules that help or hurt only NPCs, or only players.
- "Live" means a campaign reaches the trap today.
- "Latent" means it waits for an item that does not yet reach NPC hands.
- "Port" means the trap appears the day the use is built, unless the port copies vanilla's rule exactly.

| Trap | Side helped | State | Fix | Wave |
|---|---|---|---|---|
| An NPC's kill is not a kill: no experience, no player-kill loot, no worn or held equipment | players | live | G1 | 1K |
| Eating skips the item's own use: no bowl, no honey cure; chorus fruit and the ominous bottle eaten as plain food | mixed | latent | F2 | 1U |
| A potion drunk through vanilla's own path is never spent by a non-player | NPCs, if built carelessly | port | 1U spends it | 1U |
| Shears never wear for NPCs | NPCs | live | T7 | 1A |
| No NPC leaves a boat or cart it was pushed into; a player can trap soldiers | players | live | V7 | 1A |
| Mending never mends NPC gear | players | live, rare | E2 | 1A |
| A bound piece taken off; a vanishing item dropped at death | NPCs | latent | E13 | 1A |
| The turtle helmet's breathing is a player's only | players | live, rare | A3 | 1A |
| Scouts see structures and count villagers through hills | NPCs | live | O1 | 1A |
| The carer's 6000-tick wait between milkings of one cow | players | live, harmless | drop it once milk is drunk | 1D |
| Fighters break blocks with their weapon (no tool swap) | players | live | T2 | 1E |
| An NPC deep in a mine knows the hour | NPCs | live, small | T14 (a clock) or accept | 1B |
| Powder snow at walking height is never a surprise to an NPC: paths read the block (corrected 2026-12-03: a trench flush with the ground is not read, so an NPC may sink in one; `trapper.md` 1.3, read, not run) | NPCs | live | keep while no powder snow trap exists. Before X10 is built, NPCs avoid only powder snow their faction knows: seen someone sink in, poured themselves, or in their own trap register (`trapper.md` TP2, 5.4; PROPOSED), never by the block; an enemy's trench only once its people saw it. GameTest `trapPowderSnowUnknownNpcSinks` (`trapper.md` 9.2) settles the sinking | 3A |
| Glass, panes and iron bars blind NPC eyes; players see through | players | live | U3's sight fix (Q3: yes, owner 2026-12-02; iron bars, the plan reading) | 1A |
| Darkness never limits NPC sight; a player sees little at night | NPCs | live | not yet: designed with the towers' lights (Q3, owner 2026-12-02; L5) | 3A |
| A player's arrow flies at 3.0 and a bolt at 3.15; an NPC's at 1.6 and 2.2, and it shoots only within 16 and 20 blocks | players | live | ranged parity (Q2: yes, owner 2026-12-02) | 2B |
| Multishot fires one bolt for an NPC, three for a player | players | live | three bolts with ranged parity (Q2: yes) | 2B |
| The faction's experience pool: a member player can neither add nor spend | NPCs | live, mild | the pool opened to member players (Q5: yes, owner 2026-12-02) | 1C |
| Zombies and skeletons deal half damage to NPCs (spec 14) | NPCs | live | dropped once structure raids start (Q5: yes, owner 2026-12-02) | 3D |
| Villagers' reputation only for players; Haggler only for NPCs | both | live | D3 port; Haggler kept as a trait (Q5: yes, owner 2026-12-02) | 1C |
| The 20-tick swing: axes and maces swing faster than a player's (22 to 33 ticks) | NPCs | live | kept: the owner's choice (HANDOFF 6). Flagged because heavy weapons now tip it | — |
| Monsters that hunt only players: blazes, ghasts, slimes, guardians, shulkers, breezes, ravagers, hoglins, silverfish, endermites, piglins (gold), piglin brutes (until angered), the dragon's strafes and charges | NPCs | latent until factions go there | G2 | 3D-3F |
| Monsters spawn only near a player, and spawners wake only for one: a faction alone meets none and gets none of their drops | both: NPCs are safer, and poorer | live | G4 by answer (c) (Q6, owner 2026-12-02): members count as players at a structure they raid or explore and at a spawner within 16; creepers, endermen, slimes and ghasts stay round the player | 3D |
| An elder guardian's Mining Fatigue and the warden's Darkness reach players only | NPCs | latent | G3 | 3D (late) |
| A melee blow turns a ghast's fireball only for a player | players | port | G3 | 3E |
| A tamed animal's owner is a player only | players | port | G3: an NPC owner gets a player's commands and limits, no more | 3B |
| Any `Mob` rider steers a horse, pig or strider with no saddle or stick | NPCs, if ported carelessly | port | an NPC needs the saddle, the stick and a tamed horse | 3B |
| A mob cannot paddle a boat | players | port | rowing with exactly the player's forces | 3C |
| A map draws only for a player holder | players | port | the same scale and radius for an NPC | 3D |
| Trial spawners wake for players only; a vault rewards each player once | players | port | members count as players; one reward per member per vault, each opening spending a key | 3D |
| Villagers' cure and its gossip; the allay's hand-over | players | port | G3 | 3D |
| Flame arrows prime TNT for an NPC only when `mobGriefing` allows | players | port | the grief check answers for NPCs as for a player (`breaching.md` 10) | 2B |
| Shears disarm a tripwire only for a player | players | port | G3 | 2B |
| A bed's or anchor's blast happens only on a player's use, with no attacker | players | port | our own call of the same blast; kill credit for both or neither | 3E, 3F |
| An ender pearl moves a non-player thrower with no 5 damage and no endermite | NPCs, if ported carelessly | port | add both (Q1: yes, owner 2026-12-02; S3) | 3D |
| Only a player starts an elytra glide; a gliding NPC high up is skipped by vanilla's target search (6+ blocks above) | both | port | start as a player does; a gliding NPC is a target as a gliding player is | 3F |
| Beacon and conduit effects reach players only | players | port | beacon: given to any member in range, friend or enemy; conduit: not for factions | 3F |
| Trapped chests count only player openers; NPCs never open a lid | NPCs | not used | the trapper's TNT bait (B16) needs the opener port first: an NPC taking from or looking into a chest counts as an opener (`trapper.md` 4.5, TP6) | 3A |
| An ender chest is per player | players | not used | one per NPC UUID, never per faction | 3F |
| Soldiers never press a button outside a door; a player does | players | latent | any NPC presses an outside button (R1) | 3A |
| Monster spawners wake only near a player | players | live | a member next to one wakes it (Q6's answer (c), G4; "within 16" is the plan reading); left as vanilla until then | 3D |
| Sculk shriekers answer only players | players | kept | not for factions | — |
| A vanilla pet teleports to a far owner | — | port | the pet, not the NPC, teleports, as a player's does (6.1) | 3B |
| Signal fire smoke exists only on the client | — | port | an NPC sees it only within its sight reach (I5) | 3A |
| A player-built golem never targets a player; a golem taking the faction's side goes beyond vanilla | — | addition | M17: the plan reading of the "golems" Q4's answer allowed (2026-12-02), which the owner may overrule; the same for a member player's golem as for an NPC's | 3A |

### 5.2 Balance risks

| Risk | Why it matters | The rule that holds it |
|---|---|---|
| **Totems of undying** | Each saves its holder once. Handed to heroes and the best raiders, they make raids and hero fights longer | The only source is evokers (mansion raids, 3D) and the rare raid: a real limit. One per holder, in the off hand, so a swordsman gives up its shield to hold one. Never counted by the enemy council. A hero holding a totem is saved as anyone is; its boss rules' last stand comes after. Watch hero fights in 3D's campaign |
| **Ender pearls** (Q1: allowed, owner 2026-12-02) | A raider over a wall, a scout out of a corner. They would have broken the standing no-teleport rule; the owner allowed them with a player's costs. A raider's throw over a wall is still a (T) tactic, the owner's pick (3.7) | The player's full cost: 5 damage, a 1 s cooldown, the endermite chance, and only where a player's pearl could land. The supply is limited (endermen, bartering) |
| **Elytra** | A vantage over an enemy yard with no tech level; the Phase 6 drone loses its point | A pass counts nobody. A watch needs the recon's full length over the yard: rockets, in archers' range. No chest loot holds an elytra (checked; End ships show them in item frames, *unverified*), and repairs need phantom membranes (checked; G1 plus a member player's nights). Never past the 128-block sight |
| **Mounted archers** | Kiting from horseback outranges foot soldiers | Fighting stays on foot in the first cut: riders dismount at the rally point (6.1). Mounted combat is a later design with the owner's word |
| **Beds in the Nether and the End** | A power-5 blast on demand | Only as (T) against the dragon. Never placed or slept in there otherwise. The own-side rule of `breaching.md` 6.5 applies |
| **Ranged parity** (Q2: yes, owner 2026-12-02) | Archers hit harder and reach farther. On walls and towers this strengthens the defence most | It lands with the TNT expert (2B), so attack and defence grow together, and judge it with the launch table |
| **Golems, dogs, cats, iron gates, moats, traps** (Q4: golems, gates, moats and traps allowed, owner 2026-12-02; dogs and cats not named, the owner's pick; the second answer of the same day made traps the trapper's, and a separate message allowed lava, piston gates and obsidian walls) | Each makes a base harder to take, against "a hard defence, no tuning" | (D): at outposts and towers now, as they are built. At a main base only together with an attack tool that counters each one (the TNT breach, shears, boots, water buckets and the pickaxe breach, `trapper.md` 3.6; ladders and pearls over a wall once the owner picks them), landing with it or already there (the plan reading), checked in a campaign; `trapper.md` 3.2's combination check refuses a defence that would leave a raid no working counter. Counted by a recon as seen |
| **Kill experience and loot (G1)** | Kills start to feed the faction's pool: more enchanting, Looting drops | The same rule a player has. Watch the pool's growth in 1K's campaign |
| **Mending and books** | Gear lasts longer; soldiers get better enchantments | Books come from fishing treasure and librarians at vanilla's prices. The anvil's 40-level cap holds |
| **Trial vaults per member** | A party of 8 opens a vault 8 times with 8 keys | Keys, one per spawner wave, are the limit, as for 8 players. Default 6.1 |
| **The beacon** | Haste or Resistance for a whole base | Only after the Wither. It reaches enemies standing in range too, as vanilla's does |
| **Potions** | Strength and Regeneration swing fights | Brewing waits for the Nether and G1. A drink is invisible to the enemy council (4.4) |
| **Horses and the roll call** | Mounted members come back sooner than planned | Trips are planned at the ride's speed (4.5) |
| **Shields on telegraphs; snowballs on weak points** | Heroes become easier for NPCs to fight | The same tools a player has. Watch hero fights in 1E's campaign |
| **Fire, lava, TNT carts** | Faster, crueller raids | All (T). Defenders' lava is allowed (the owner, 2026-12-02: "Lava piston gates and obsidian walls is ok too"; the lead reading R5): a guard's pour and the trapper's dispenser lava, at a main base only within 3 of a gate, with the TNT breach and raiders' water buckets as counters (`trapper.md` 3.2, 3.4). Fire on wooden buildings, a raider's lava and TNT carts stay the owner's picks, each with the own-side rule (3.7) |
| **Monsters for factions (Q6: answer (c), owner 2026-12-02)** | Waking spawns round members fills every base and road with monsters at night, and costs tick time | The owner's answer (c) wakes them only at a structure a party is at, and at spawners within 16; the open-world port (b) would come only after a performance check and the light round (L4) |

### 5.3 Order: attack and defence grow together

The knowledge live check saw 2 of 15 settlement raids take their target, and the owner keeps the hard defence for now
("as more tools and hero presence are introduced things will change"). So the plan keeps this order:
- Wave 1 gives both sides small tools that do not change the war's shape. Its fight-changing batch (1E) is checked with
  the launch table.
- The TNT expert (2B) lands before any defence-side item.
- Defence-side items (D) that Q4's answer named, and those the second answer and a separate message added (the trapper's
  traps, lava, piston gates, obsidian walls, as the lead reads them), are allowed (owner 2026-12-02): at outposts and
  towers as those are built; at a main base each only together with an attack tool that counters it (landing with it or
  already there, the plan reading), checked in a campaign. The home watchtower stands inside the walls: defence on the
  tower itself is allowed now, defence on the walls, gates and ground round it needs its counter
  (`strategic_buildings.md` 13, reading 1, the owner's decision of 2026-12-02: "1 default").
- Ranged parity (Q2: yes, owner 2026-12-02) lands with 2B.

## 6. Questions for the owner

Six questions, each with the default the plan takes if the owner says "do as you see fit".

**Answered on 2026-12-02.** The owner's words, verbatim (" / " marks a line break): "a b c d e you can do all that but
no need to rework the heroes already made / 1 only for towers / 2 lookout soldier / 3 yes / 4 allow them / 5 default /
6 yes to all / 7 Yes / 8 default". The numbers are those of the lead's merged list of eight questions (this section's
six and `strategic_buildings.md` 12's five); the letters answer the art options of
`docs/heroes-v2/notes/reference-study-2.md` 4. For this document:

| Owner's item | Question here | Decision |
|---|---|---|
| 4 "allow them" | Q4 (also `strategic_buildings.md` question 5) | option (b): allowed at outposts and towers now, at the main base only together with a counter |
| 5 "default" | Q1 | the default as sent (item 5); the raider's pearl over a wall was not in it and stays the owner's pick |
| 6 "yes to all" | Q2 and Q5 | yes to every part |
| 7 "Yes" | Q3 | yes to sent item 7 (glass, Glowing; darkness later); iron bars are the plan reading |
| 8 "default" | Q6 | answer (c) |
| 1 to 3 | none | `strategic_buildings.md` 12 |

**The second answer (2026-12-02).** The lead then sent the owner the three points `strategic_buildings.md` 13 left
open; the sent text is quoted verbatim in `strategic_buildings.md` 12. The owner's answer, verbatim (" / " marks a
line break): "1 default / 2 someone has to be there to spot and alert the others of enemies / 3 there can be a
trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a distance at the base
to bait enemies, but they write in the base anotations where traps are / Also, everything is subject to more
automatic and advanced stuff with in mind of the future tech update". A separate message the same day, verbatim:
"Lava piston gates and obsidian walls is ok too". The readings are the lead's (R1 to R5, `strategic_buildings.md` 12),
not the owner's words. In this document they are always written "the lead reading R1" and so on, or stand in the middle
column below; a bare R1 to R14 is a row of 2.9 (redstone). For this document:

| The owner's words | The lead reading | What it settles here |
|---|---|---|
| "1 default" | R1: the home watchtower counts as a tower | Q4's open item 1 is closed; 5.3 |
| "2 someone has to be there to spot and alert the others of enemies" | R2: a person at the tower spots the enemy and calls; only those reached react; no one there, no warning; since 2026-12-03 the owner's answer to `trapper.md` 11, question 5 adds that no device warns by itself | S4 (the horn), S5 (the bell), I5 (the signal fire), R6 (a tripwire alarm's hearers look, and warn only on seeing enemies) and 4.2's horn and bell row; the design is `strategic_buildings.md` 5.2 |
| "3 there can be a trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a distance at the base to bait enemies, but they write in the base anotations where traps are" | R3: the trapper makes traps (`trapper.md` TK1 to TK7; TX1 to TX3 stay out, lead defaults, shown to the owner on 2026-12-03 and not overruled); TNT only as bait beyond 16 blocks of the walls and inside the home area (a lead default until 2026-12-03; since then the owner's decision, `trapper.md` 11, question 2); every trap in the trap register (`trapper.md` 5) | Q4's open item 3; R2, R4, R6, R9, X10, X11, K4, B16 (now 3A); 3.3's defence side; 3.7; 5.1 |
| "Also, everything is subject to more automatic and advanced stuff with in mind of the future tech update" | R4: a basic vanilla form now, room for advanced versions with the tech update; nothing vanilla behind a tech level | section 0, rule 3 stands; 3.7 |
| "Lava piston gates and obsidian walls is ok too" | R5: defenders' lava (a hand pour and lava traps), piston gates, obsidian walls and faced gates (faced gates a lead default until 2026-12-03, since then the owner's decision, `trapper.md` 11, question 4), each with its counter at a main base | K3, L8, L9, R10, U11, X9, X11; 3.7; 5.2 |

The markers do not change, except B16, which becomes (T)(D) in wave 3A as the trapper's bait (7.3's recount).

**The answer of 2026-12-03.** After the second answer the lead sent the owner the five questions of `trapper.md` 11,
each with a default. The owner answered, verbatim: "All the latest questions : default". Each of the five defaults is
now his decision. In this document that settles traps outside the walls (question 1: "May a trap more than 16 blocks
outside a main base's walls be built now, without waiting for its counter? Default: yes."; 3.7), the bait's distance
(question 2: "more than 16 blocks from the walls, still inside the 64-block home area, away from roads and paths";
B16, 3.7), who pours lava (question 3: "the guards and lookouts, who already count as soldiers"; X9, 3.7), faced
gates (question 4: "yes, both"; U11, 3A, 3.7) and a warning with nobody watching (question 5: "no device warns by
itself"; S5, R6). TX1 to TX3 were shown to the owner that day as lead defaults and not overruled, so they stay lead
defaults. What the answers leave open is still `strategic_buildings.md` 13's one list.

**What the owner saw.** The owner did not see the question texts below. The lead sent a shorter merged list, and only
what that list says is the owner's decision. Its items for this document, verbatim (the lead's words, not the owner's;
the bold of the sent text is left out; item 4 is quoted in Q4's decision):

* Sent item 5: "Instant-travel items: portals and end gateways yes; ender pearls yes, with the player's costs; chorus
  fruit no."
* Sent item 6: "Rules that only one side has today: (a) NPC arrows get player speed and range (1.6 today versus a
  player's 3.0), and Multishot fires 3 bolts. This lands with the TNT expert. (b) Zombies and skeletons stop dealing
  half damage to NPCs once structure raids begin. (c) Player members can use the faction's shared experience.
  (d) Villagers' reputation applies to NPC traders too, and the Haggler discount stays as a trait."
* Sent item 7: "Seeing like a player: NPCs see through glass (arrows still stop at it) yes; the Glowing effect shows
  targets through walls yes; darkness and night come later, with tower lighting."
* Sent item 8: "Where monsters spawn: (a) Leave it as vanilla, so factions far from you never meet them. (b) Every
  member counts as a player everywhere. This is the most player-like, but it brings many more monsters and costs
  server performance. (c) Members count as players only at a structure they're raiding or exploring, and next to a
  spawner. This is my default: it brings back blaze rods, wither skulls, pillagers, witches and guardians, while
  creepers, endermen, slimes and ghasts still appear only near you."

Each question below keeps this document's own text, longer than what the owner saw, followed by the decision and what
it settles. Where this plan reads more into an answer than the sent item says, it says so ("the plan reading", or
"lead default (owner may overrule)"). The waves, batches and numbers a decision gives are the plan's placing unless the
sent item names them (sent item 6 names the TNT expert, sent item 7 the tower lighting). No row of this plan waits for
a question now.

**Q1. Vanilla items that move you in one step: may NPCs use them as a player does?**

Vanilla has four:
- the Nether portal;
- the End portal and its gateways;
- the ender pearl;
- chorus fruit.

Your standing rule allows NPCs no teleport except stuck recovery. Your newest words ask for every vanilla element.

*Recommended:*
- **Portals and gateways: yes.** They are places any player walks into, and the Nether, the End and the boss raids need
  them.
- **Ender pearls: yes, thrown exactly as a player throws them.** They cost 5 damage and a 1-second cooldown, carry the
  endermite chance, and land only where a player's pearl could. Vanilla gives a non-player thrower none of these costs,
  so we add them. A raider uses one to cross a wall; a scout uses one to escape a corner.
- **Chorus fruit: no.** A random jump is no plan. It is never eaten as a meal either.

**Decided (owner, 2026-12-02): "default".** The default of sent item 5 stands: portals and end gateways yes; ender
pearls yes, with the player's costs (added for NPCs); chorus fruit no. The recommended text above also names two uses
the sent item did not: a raider crossing a wall and a scout escaping a corner. A raider throwing a pearl over an enemy
wall is a `breaching.md` 13 tactic and stays the owner's pick (section 0, rule 5; 3.7). The scout's escape is the plan
reading of "pearls yes". Settles N1 and Z3 (places anyone walks into), S3 (pearls as an item and for travel, 3D), F14
(never an escape item) and the pearl port of 5.1; the pearl trigger of 4.2 for a scout follows as the plan reading. The
standing rule "no teleport except stuck recovery" keeps these three exceptions, each a player's own way to travel.

**Q2. Ranged parity: give NPC archers the player's arrow speed and range, and Multishot's three bolts?**

Today an NPC's arrow flies at 1.6 and is shot only within 16 blocks, where a player's full draw flies at 3.0 and goes
as far as it flies. A crossbow bolt flies at 2.2 against a player's 3.15. Multishot fires one bolt against a player's three.
NPC archers would hit harder and reach farther, from walls and towers most of all.

*Recommended:* yes. It removes a player-only advantage. Land it together with the TNT expert (2B), so raids gain as
walls do, and judge it with the launch table.

**Decided yes (owner, 2026-12-02): "yes to all"** (with Q5). NPC arrows get the player's speed and range, a bolt the
player's 3.15, and Multishot fires three bolts. It lands with the TNT expert (2B); the plan judges it with the launch
table. Settles W3, W4(3) and E10 (all in 2B). Archers on towers then outrange the ground as a player there does (W3,
3A); `strategic_buildings.md` reads this as the way height adds reach, with its tower factor kept off fight ranges
(its section 13, reading 4, a lead default).

**Q3. Sight like a player's eyes: glass, Glowing and darkness?**

Today:
- glass and panes block an NPC's sight but not a player's;
- a glowing enemy's outline is seen through walls by a player only;
- darkness never limits an NPC's sight, as it limits a player's.

*Recommended:*
- **Glass: yes, now.** NPC eyes see through glass, panes and iron bars; arrows and ranged target choice still collide.
  The recon coverage tables are re-run.
- **Glowing: yes.** An enemy is seen through walls while it glows, within the eyes' reach.
- **Darkness: not yet.** Design it with the watchtowers' lights in 3A: it changes every night recon, every alarm and
  every night raid.

**Decided yes (owner, 2026-12-02): "Yes".** All three parts of sent item 7. (a) Glass: NPC eyes see through glass
and panes (and iron bars, the plan reading), arrows and ranged target choice still collide, and the recon coverage
tables of `recon.md` 3.3 are re-run (U3; the plan puts it now, in batch 1A). (b) Glowing: a glowing enemy is seen
through walls within the eyes' reach, by NPCs as by players (4.5). It does not wait for W5's spectral arrows of 3E,
since heroes already apply vanilla Glowing; where it lands is in 3.1. (c) Darkness: not yet, designed with the
towers' lights in 3A (L5, P9).

**Q4. Defence-side vanilla against the hard defence?**

These make a base harder to take:
- iron and snow golems on posts, taking the faction's side (vanilla's built golems fight only monsters, so taking a
  side is an addition: M17);
- dogs and cats in the yard;
- iron gates with a gatekeeper;
- moats;
- lava pours;
- dispenser, tripwire and pit traps.

You keep a hard defence with no tuning, and 2 of 15 settlement raids took their target in the last check.

*Recommended:* allow them at outposts and watchtowers (no walls there) when those are built. At a main base, allow
each only in the same wave as an attack tool that answers it (the TNT breach, ladders, pearls), each checked in a
campaign.

**Decided (owner, 2026-12-02): "allow them".** `strategic_buildings.md` 12 (question 5) recommended none for now, so
the owner was sent item 4, verbatim: "Defence buildings (gatehouses, wall walks, archers outranging from height, traps,
golems, moats). The two documents disagree: (a) None for now; decide after the TNT breaching round. This is my default,
since you chose to keep the hard defence. (b) Allow them at outposts and towers now, and at the main base only together
with an attack tool that counters each one." The answer is (b); the other document's default is overruled. The owner
did not see the list above: dogs and cats, lava pours and the golems' side were not in the sent item. The owner's
standing rule to keep the hard defence (2026-11-25) holds, since no main-base item comes without its counter. It
settles the six things sent item 4 named, under that rule (section 0, rule 5; 3.3's defence side; 5.2; 5.3). It does
not settle:
- golems taking the faction's side (M17, M18), an addition beyond vanilla: the plan reading of "golems", which the
  owner may overrule;
- dogs in a garrison and cats in the yard (M13, M14), and the other (D) rows the six do not name: the owner's pick
  (section 0, rule 5);
- lava pours, and every other `breaching.md` 13 tactic outside what "traps" and "moats" cover: the owner's pick (3.7).
  The second answer of the same day and a separate message (above) since allowed, as the lead reads them, the
  trapper's traps, defenders' lava, piston gates and obsidian walls; the attack side stays the owner's pick.

What the answer leaves open is `strategic_buildings.md` 13's one list; this plan follows it, with the same numbers:
1. The home watchtower (closed: the owner's decision, "1 default", 2026-12-02; the lead reading R1, above): defence on
   the tower itself is allowed now with no paired counter; defence on the main base's walls, gates and ground needs its
   counter. The recommended text's "no walls there" does not hold for it, since it stands inside the walls.
2. "Together with" (closed: the plan reading): a counter landing in the same wave or already there, so the TNT breach
   of 2B meets it for a 3A item a breach can open (not a water moat, where a charge breaks nothing); each pairing is
   checked in a campaign.
3. What "traps" covers (settled by the owner's second answer of 2026-12-02 and, for lava, piston gates and obsidian, his
   separate message of the same day, as the lead reads them: R3 and R5, with lead defaults inside them): every trap is
   the trapper's (`trapper.md` TK1 to TK7): covered pits, wire and plate traps that fire dispensers, powder snow
   trenches, cobweb screens, dispenser lava and TNT bait beyond 16 blocks of the walls and inside the home area (the
   distance a lead default until the owner's answer of 2026-12-03, `trapper.md` 11, question 2; `trapper.md` 4.2), each
   written in the trap register (the owner's "base anotations"). Beyond 16 blocks of the walls box a trap is a field
   trap, allowed now; within 16 it is main-base defence and waits for its counter (owner, 2026-12-03, `trapper.md` 11,
   question 1; `trapper.md` 3.1). TNT under a plate or a wire stays out everywhere (`trapper.md` TX3, lead default,
   shown to the owner on 2026-12-03 and not overruled). Moats are named, so a water moat is settled; a magma or bubble
   ditch (U8's dragging moat) counts as a moat only as the plan reading; a moat of lava follows `trapper.md` 3.5 (the
   lead reading R5); U8's magma gateway floor is not settled. Defenders' lava, piston gates, and obsidian walls and
   faced gates are allowed by the owner's separate message (the lead reading R5; faced gates a lead default until the
   owner's answer of 2026-12-03, `trapper.md` 11, question 4). Every attack-side tactic (ender pearls thrown over a
   wall, scaling with dirt or ladders, a TNT cannon, a raider's lava pour) stays the owner's pick (3.7).
4. Archers from height (lead default, owner may overrule): through ranged parity's real arrow flight (Q2), never
   through the tower factor.

What follows for the counters is in that section too: the counters available are the TNT breach and shears on tripwires
(T8's port, 2B); ladders and pearls over a wall count only once the owner picks them; so a main-base wall walk and a
main-base moat (the breach is no counter to water) have no settled counter yet. `trapper.md` 3.6 (2026-12-02) lists each
trap's counter and those of lava, piston gates and obsidian; the new ones (shears in raiders' hands, boots, water
buckets, the pickaxe breach) are PROPOSED there.

**Q5. Three rules only NPCs have today, older than equal treatment?**

- (a) Zombies and skeletons deal half damage to NPCs (the original spec, 14).
- (b) The faction's pooled experience: NPCs bank their orbs there, and a member player can neither add to it nor spend
  from it.
- (c) The Haggler affix's discount. Today it stands beside villagers' reputation, which only players get.

*Recommended:*
- (a) Drop the half damage when factions start raiding structures (3D), so a mineshaft or a fortress is as dangerous to
  an NPC as to a player.
- (b) Keep the pool, and open it to member players: give levels, and use the table and anvil at the station by the
  same rules.
- (c) Port reputation to NPC traders, and keep Haggler as a trait, as heroes keep their talents.

**Decided yes (owner, 2026-12-02): "yes to all"** (with Q2). (a) Zombies and skeletons stop dealing half damage to NPCs
once structure raids start, at the start of 3D (M20). (b) The pooled experience stays and is opened to member players
(E1, batch 1C). (c) Villagers' reputation is ported to NPC traders and the Haggler discount stays as a trait (D3, 1C).

**Q6. Monsters appear only round a player. Should faction members count as players for monster spawning?**

Vanilla spawns monsters only within 128 blocks of a player, and wakes a spawner only for a player within 16 (checked;
G4). Away from you, a faction meets only the Hollow's monsters and those a structure places when it generates (a
mansion's illagers, a bastion's piglins, a monument's elder guardians, a swamp hut's witch, End city shulkers). So
creepers' gunpowder, spiders' string, endermen's pearls and every blaze rod never reach a faction far from you, and the
Nether fortress and dragon raids of ROADMAP Phase 3 cannot happen unless you are nearby.

Three answers:
- (a) Keep vanilla. A faction far from you lives without monsters; those sources come from chests, trade and
  bartering, and the blaze-rod chain waits for you. Nothing comes back.
- (b) Members count as players everywhere, with vanilla's distances and caps. The most player-like answer: monsters
  at every base at night and on every road, and more tick time. Everything comes back.
- (c) Members count as players only at a structure they are raiding or exploring (its own spawns: a fortress's blazes
  and wither skeletons, an outpost's pillagers, a monument's guardians) and at a spawner within 16. The open world
  stays yours: one player-only rule is left standing, and named, which (b) would remove. It brings back blaze rods,
  wither skulls and magma cream, pillagers, witches and their gunpowder, guardians, and the zombies, skeletons and
  spiders of dungeon spawners. Creepers, endermen, slimes and ghasts stay round you, so the TNT expert's gunpowder
  stays mostly in chests and swamp huts, and pearls come from bartering.

*Recommended:* (c), landing with G2 at the start of 3D, so outposts, fortresses and monuments are manned when a party
arrives, and a miner who wakes a dungeon spawner deals with it as a player would (U12). (b) only after a performance
check and the light round (L4).

**Decided (owner, 2026-12-02): "default".** Answer (c): members count as players only at a structure they are raiding
or exploring and at a spawner within 16 (the sent item said "next to a spawner"; 16 is vanilla's spawner range, the
plan reading); creepers, endermen, slimes and ghasts stay round the player. It lands with G2
at the start of 3D. Settles G4 (3.0), U12, M20, O4, N2 and 2B's gunpowder, and takes the Q6 wait off the ROADMAP's
fortress and boss raid rows (they still wait for G1 and G2). (b) would come only after a performance check and the
light round (L4), as recommended.

### 6.1 Decided by default (the owner may revisit any)

These defaults stand; none of them was asked. The owner's answers of 2026-12-02 changed only the two rows that waited
for a question (monster spawners, by Q6; golems, by Q4) and narrowed the first row (the traps and moats Q4's answer
named), each marked "changed" below. The second answer and a separate message of the same day (section 6) changed the
first row again, and the second answer changed the powder snow row.

| Matter | Default | Why |
|---|---|---|
| `breaching.md` 13 tactics | Each stays the owner's pick, except the defence side the owner allowed: moats, as named in Q4's answer (a dragging moat only as the plan reading); the trapper's traps, TNT bait beyond 16 blocks of the walls included, and defenders' lava, piston gates and obsidian walls (changed by the second answer and a separate message, 2026-12-02, as the lead readings R3 and R5 read them; section 0, rule 5; `trapper.md`; the bait's distance, field traps, who pours and faced gates the owner's decisions since 2026-12-03, `trapper.md` 11). TNT under a plate or a wire is out (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled). The attack side and ender pearls over a wall stay the owner's pick; 3.7 gives each one's wave | that design's own rule |
| Trial vaults | Each member opens a vault once, as each player does (the vault keeps each opener's UUID); each opening spends a key | equal treatment; keys and openers are the limit |
| Village raids started on purpose (Bad Omen) | Not in this plan. Ominous bottles are kept as trophies and never eaten. Factions defend a village where they have a trading post | vanilla starts a raid only for a player; doing it for factions would be a new feature, not a vanilla use |
| Chests in a living village's houses | Left alone. Abandoned villages and unpeopled structures are looted. Leaders' personalities may change this in Phase 4 | a player may take them, but it would turn every trader's village into a target |
| Monster spawners | Left alone until the start of 3D; from then a member next to one wakes it as a player does (changed by Q6's answer (c), 2026-12-02; "within 16" is the plan reading); never an NPC experience farm | G4 by answer (c) |
| Pets of NPCs | Teleport to a far owner as a player's pet does | the pet moves, not the NPC; the same rule as a player's pet |
| Piglins | Attack a member without a gold piece, as they attack such a player | equal treatment (G2) |
| Endermen | Anger at an NPC's gaze as at a player's; a carved pumpkin stops it for both | equal treatment (G2) |
| Mounted combat | Riders dismount at the rally point and fight on foot | kiting is a balance risk (5.2) |
| Scaffolding for recon columns | Allowed: it is a pillar of another material, quicker and with no dirt (U2) | the recon live check found scouts short of dirt |
| A signal fire's reach | As `strategic_buildings.md` 5.3 sets it: the seer's passing-look range (64), raised on a platform or by a tool in use, never past 128 | the smoke exists only on the client; the building's design owns the number |
| An elytra pass | A passing look counts nobody; a watch needs the recon's full length over the yard | `recon.md`'s rules |
| A miner's clock | Carried when gold is spare; otherwise accepted | small; equal treatment |
| Powder snow | Nothing changes until the trapper's trench (X10, `trapper.md` TK4) is built; TP2 lands first and makes NPCs avoid only powder snow their faction knows (changed by the second answer, 2026-12-02) | equal treatment with a player who does not know the trap |
| The 20-tick swing | Kept (the owner's choice); flagged for heavy weapons | HANDOFF 6 |
| Riptide and Wind Burst | Refused for heroes (the kit rule); unused by NPCs | a launch is not walking |
| Sleep | NPCs never skip the night; sleeping is Phase 5 | only players skip it in vanilla |
| A hero's weak points | Learnt only by seeing them trigger | the knowledge rule |
| Dogs and horses | The animal carer tames and breeds them; no new role | fewer roles; the carer already keeps animals |
| Golems | A faction's golem takes its side against enemy soldiers, a member player's as an NPC's (the plan reading of Q4's "golems", which the owner may overrule); at a main-base gate only together with its counter (changed by Q4's answer, 2026-12-02) | M17 |
| A faction's fall | Its dogs and horses stay tame with no owner; an adopted golem goes back to vanilla's rules where it stands; what a member kept in its own ender chest (B18) is gone with it | the owner's rule that a faction dies with its last base; M21 |

## 7. Notes for the lead

### 7.1 Where the audits disagreed, and what this plan chose

| Matter | The audits said | Chosen | Why |
|---|---|---|---|
| Ender pearls, gateways, chorus fruit | combat: an owner question; food and environment: pearls never thrown, gateways out; mobs: gateways allowed | one question, Q1, with portals and gateways yes, pearls yes with the player's cost, chorus fruit no | one position, the owner's word |
| Ominous bottle from NPC kills | food and environment: an NPC killing a captain gets nothing; mobs: the bottle drops for any killer | it drops for any killer | checked: the pillager's loot has no player-kill condition |
| Village raids started on purpose | combat and food: not for factions; mobs: port it and ask | not in this plan (6.1) | vanilla's trigger is a player's; a new feature, not a use |
| Tipped arrows | combat: crafted by the medic "now or 3"; food: they need lingering potions | 3F | crafting needs lingering potions, so dragon's breath; using found ones is `arrows.md`'s |
| Flame on wooden roofs | food: Flame lights roofs (from memory); combat: a burning arrow lights only TNT, campfires and candles | combat's | checked in vanilla; roofs need flint and steel or a fire charge |
| Scaffolding for recon columns | blocks: yes; food: no | yes (6.1) | a pillar of another material; it saves dirt |
| Spawners | blocks: break them; mobs: keep them protected | left alone until Q6; chests looted | dormant without a player (G4); Q6 decides |
| Golems, dogs, goat horns | combat: high value, a kennel with the carer; mobs: medium, a new houndmaster role | medium; the carer; no new role; (D) where they defend | fewer roles; the hard defence |
| Signal fire sight | tools: an open number; blocks: 72 or 96, never past 128 | `strategic_buildings.md` 5.3's (a passing look's 64, raised on a platform or by a tool in use, never past 128) | the building's design owns it; no new sense |
| Mansion totems and kill credit | food: an evoker's drops need a player kill | the totem drops for any killer; only the evoker's emerald needs one | checked in vanilla's entity loot |
| Chickens | tools and mobs: lead chickens home | defer to `arrows.md` 5.3 (a breeding pair at start) | that design owns feathers |

This table is kept as the audits and the plan stood. The owner answered Q1, Q4 and Q6, which three of its rows name, on
2026-12-02 (section 6).

### 7.2 Inconsistencies seen in other documents and the code

This plan does not edit these; each is for the lead.
- **`docs/design/breaching.md` 13** puts piston gates and TNT cannons "with the tech tree of phase 6". Both are vanilla
  redstone, so by the owner's rule they need no tech level, ever. (Fixed in `breaching.md` 13 on 2026-12-02.)
- **`docs/design/breaching.md` 13** also says "Flame bows setting roofs alight". A burning arrow lights TNT, campfires
  and candles, never wood (7.1).
- **`docs/design/breaching.md` and `docs/design/arrows.md`** count on creepers for gunpowder and on skeletons for
  arrows. Natural monsters spawn only near a player (G4), so far from the player only chests, trade and the Hollow's
  skeletons supply them, unless Q6 is answered (b). The owner chose (c) on 2026-12-02, which adds dungeon spawners'
  skeletons and swamp-hut witches from 3D, but no creeper.
- **ROADMAP Phase 3** "Raids on known pillager outposts and woodland mansions" says "crossbows, totems, emeralds".
  - An outpost's chest holds a crossbow, iron, arrows, string, bottles o' enchanting, a goat horn and a trim, but no
    totem and no emerald.
  - Totems come from evokers (mansions); emeralds from vindicators and evokers, and those need a player kill (G1).
  - Outposts also give ominous bottles and caged allays and a golem.
  - The pillagers' crossbows drop only after a player's hit (G1), and an outpost's pillagers spawn only near a player
    (G4).
- **ROADMAP Phase 3, "Nether fortress raids" and "Boss raids":** blaze rods come only from blazes (no chest holds
  one), and blazes and wither skeletons spawn only near a player (G4), so both rows waited for Q6. The owner's answer
  (c) of 2026-12-02 brings both back at a fortress a party raids, so the rows now wait only for G1, G2 and the start
  of 3D.
- **HANDOFF 2, item 3:** the trader "trades with villagers like a player". This holds only for one-cost offers until 1C.
- **`StructureSightings`:** its comment says the people "it can see there", but nothing tests a line of sight (O1).
- **`logic/leader/Talents`:** the texts of `ALCHEMIST` and `SAGE_OF_LETTERS` read as if only those factions brew or build
  a library (4.7).
- **`BlacksmithJob`'s crossbow recipe** has 2 iron and no tripwire hook (W4).
- **`EnchanterJob.candidate`** never takes a trident or a mace, though the table enchants both (E4).
- **`ToolKind.tierOf`** gives a mace or a trident no power (W12).
- **`logic/hero/HeroCatalogue`** allows Impaling (aquatic mobs only in 1.21.1), Loyalty (no throw built) and Density (no
  smash for a non-player): three enchantments a hero can carry that do nothing today.
- **`logic/hero/BossRules`** counts "a mace's fall bonus" in poise that the mob blow never adds.
- **`Project.Type.WATCHTOWER`** builds the house plan (`ProjectLayouts.plan`) and is never queued: the placeholder that
  `strategic_buildings.md` replaces.

### 7.3 Counts

Counted from the inventory's Wave column, except the two Marked columns, which count the rows that carry the marker
anywhere in the row (in the Wave column alone, 14 and 20). A row can sit in more than one wave (for example "1E; 3E"),
so the columns add up to more than the rows.

| Rows | Built | Wave 1 | Wave 2 | Wave 3 | Phases 4-5 | Not for factions | Waiting on a question | `arrows.md` | Marked (D) | Marked (T) |
|---|---|---|---|---|---|---|---|---|---|---|
| 280 | 18 | 79 | 21 | 158 | 25 | 26 | 0 | 3 | 21 | 30 |

Recounted by script on 2026-12-02 after the owner's answers (section 6): the nine rows that waited on a question
now have their waves (W3, W4 and E10 joined 2B; S3, U12 and L5 joined wave 3; U3, E1 and M20 only lost the question
beside waves they had), so wave 2 went from 18 to 21 and wave 3 from 154 to 157. Recounted again the same day when
the record was checked against the text the owner saw: S3 is now marked (T), since a raider's pearl thrown over a wall
is a `breaching.md` 13 tactic that sent item 5 did not settle, so Marked (T) went from 28 to 29. Recounted by script
on 2026-12-02 after the owner's second answer (section 6): B16 (trapped chests) left "not for factions" for wave 3A as
the trapper's TNT bait, marked (T)(D), so wave 3 went from 157 to 158, Not for factions from 27 to 26, Marked (D) from
20 to 21 and Marked (T) from 29 to 30 (in the Wave column alone, 14 and 20).

## 8. Critique (2026-11-26)

An adversarial pass over this document on 2026-12-02, against today's code, the decompiled 1.21.1 sources and the
owner's standing rules. It is named after the request it answers. Every vanilla fact it adds was checked in the sources;
what was not is still marked *(unverified)*. The changes are made in place above; this section says what changed and why,
which code claims were checked, and what stays open.
It is kept as written. Where it says a row waits for one of the six questions (8.1, item 25; 8.3), the owner has since
answered it on 2026-12-02 (section 6).

### 8.1 What changed and why

| # | Where | What changed | Why |
|---|---|---|---|
| 1 | 3.0 (G4), section 0, section 1, 4.6, 4.8, 5.1, 5.2, Q6; rows W7, X1, S3, B12, P1, P5, P7, P15, P19, U12, M20, O3, O4, O7, O17, N2, N5, N9 | A fourth gate, **G4: monsters live only round a player**, and a sixth owner question (Q6) with a recommended answer | Vanilla spawns monsters only within 128 blocks of a player, refuses them farther away even in chunks the mod keeps ticking, despawns them past 128, and wakes spawners only for a player within 16. The mod spawns only the Hollow's monsters. So far from the player a faction meets no creeper, spider, enderman, slime, witch, blaze or wither skeleton, and the RCON harness, with no player online, has none at all. The plan had counted on them for gunpowder, string, pearls, slime balls and blaze rods, and no chest holds a blaze rod: brewing, eyes of ender and the ROADMAP's fortress and dragon raids could not happen for a faction alone. Q6 says which materials each answer brings back: the recommended one restores the structures' monsters, not creepers or endermen |
| 2 | 4.1, F2, 3.0's G3 table, 5.1, 1U | The use layer spends a drunk potion itself, and returns each container once | `PotionItem.finishUsingItem` spends the potion only for a player and hands any other drinker the full potion back. The plan's "potions come free" through vanilla's path would have been an endless potion, a free item. Honey returns its bottle to a non-player only at a stack's last. `TerrainSurvival.drink` already does it right and is the pattern |
| 3 | 3.0 (G1), O3, O4, W7, 5.1, 1K | G1 also covers the gear a mob wears or holds | `Mob.dropCustomDeathLoot` drops worn and held gear only after a player's recent hit: a drowned's trident, a pillager's crossbow (the ROADMAP's outpost loot) need G1 |
| 4 | 3.1, section 0, the key, rows F2, F14, S7, E1, F6, W13 | Wave 1 re-cut: **1U** (the use-item layer) and **1K** (the kill credit) are batches of their own and come first; 1A keeps only the small fixes; 1D and 1E are built in two steps each; 1C, 1D, 1E, 1F and 2A depend on 1U; F6 waits for 1G | The use layer (4.1) is an addition that F2 and every throw depended on, yet had no batch. G1 is M-sized among S fixes. A 15-task batch cannot be checked in one campaign |
| 5 | W13, 1E, 3D | The totem's behaviour moved from 1E to 3D, with its source | A change is verified only in a campaign, and no totem exists before the mansion raids |
| 6 | 3.3 | Ordered steps inside 3A, 3B, 3D, 3E and 3F; the row codes are unchanged | Each part is several design passes; the order shows what each step needs first (the ladder link before ladder towers and wall walks, G2 and G4 before structures, the portal before the fortress) |
| 7 | M17, M18, section 0, Q4, 5.1, 6.1 | Golems: vanilla's own rules are the use; taking the faction's side is named an *(addition, beyond vanilla)*, under Q4, and holds for a member player's golem too | A player-built iron golem never targets a player (`IronGolem.canAttackType`) and fights only monsters and whoever hits it; snow golems shoot only `Enemy` monsters. "Adopted to the faction's side" was a mod rule presented as a vanilla use |
| 8 | M13, M17, 6.1 | What a faction's fall does to its dogs, horses, golems and ender chests | The owner's rule that a faction dies with its last base must say what happens to what it owned; vanilla's answer (a pet whose owner left) is kept |
| 9 | M20, 3.0 (G2, G3), Z1, O16, O17, 5.1 | Completed: cave spiders, zoglins, the warden and the Wither already hunt NPCs; hoglins, silverfish, endermites target players only; piglin brutes ignore an NPC until angered; the Ender Dragon's strafes, charges and landings pick only players; an elder guardian's Mining Fatigue and the warden's Darkness reach players only. Two *(unverified)* marks and one "not checked" removed | Checked in the mobs' sources. Without these ports an NPC party would be safer than a player at a monument, an ancient city and the dragon's island |
| 10 | N5, 3.0 (G3), 5.1 | A melee blow turns a ghast's fireball only in `Player.attack`; an arrow turns it for any shooter | The row said vanilla "is believed to" turn it for any attacker, unverified and wrong |
| 11 | B6, S6, 3.3 | Plain and single-colour banners need no loom (6 wool and a stick at the table); the loom moves to Phase 4 with the patterns | Vanilla's banner recipe is a crafting-table recipe; 3A had listed "plain banners at a loom" |
| 12 | O12 | The igloo's brewing stand saves a blaze rod but still burns blaze powder | `BrewingStandBlockEntity` fuel is blaze powder: the row's "brewing without a blaze rod" was wrong |
| 13 | O6, 5.1, 5.2, 6.1 | A vault rewards each member once per vault, each opening spending a key | A vault records each opener's UUID (`VaultServerData`); "once per key" was not vanilla |
| 14 | B9 | The grindstone's numbers checked; joining strips enchantments, so only unenchanted tools are joined there | `GrindstoneMenu`; the row was marked unverified |
| 15 | T3 | Flint and fletching left to `arrows.md`; miners already bring flint from gravel | `arrows.md` 2 owns flint; the row duplicated it |
| 16 | S5, R7 | Bells at posts only once a post keeps two on duty; the note block's 32 is a PROPOSED number, not a vanilla fact | Agreement with `strategic_buildings.md` 2.2 and 5.3; vanilla gives a note block no hearing range for mobs |
| 17 | 4.3 | The trip's purpose is a new field | `Job.tripPlanTicks` returns a planned duration, not a purpose |
| 18 | P6, 4.4 | "A drink is not visible" replaced: the swirls are visible, and the estimate still counts faces and gear only | Effect particles are synced to every client (`LivingEntity`'s effect-particle data); the owner's rule for the estimate is unchanged |
| 19 | I1 | A torch on an enemy hero's light weak point only once its side has seen that weak point trigger | The knowledge rule (4.5): a weak point is learnt only by seeing it |
| 20 | A8, B21, U15, U16, M22; U1, U13, B11, R14, I2, N1 | New rows: dyed leather, nugget recycling, storage blocks and coal-block fuel, sponges, mooshrooms. Notes: the Nether's climbable vines, glow ink, chiseled bookshelves (no enchanting power), the redstone lamp, soul fire against piglins and the hoglins' repellents | A walk of `Items`, `Blocks`, `EntityType`, `Enchantments`, `Potions` and `MobEffects` against the inventory. Everything else in those registries is a row, a family inside a row (stone kinds, woods, colours, crops) or a not-for-factions entry (creative blocks, spawn eggs) |
| 21 | A7, P10, I2, F12, V2, E2 | Unverified marks replaced by checked facts: mob heads and invisibility lower detection for any wearer; soul fire repels piglins; a dried kelp block burns 4001 ticks; a donkey's chest holds 15; Mending repairs 2 a point | Checked in `LivingEntity.getVisibilityPercent`, the piglin repellent tag, the furnace's fuel table, `AbstractChestedHorse` and `Enchantments` |
| 22 | 2B, 7.2 | New notes for the lead: `breaching.md` 13's burning roofs are not vanilla; `breaching.md` and `arrows.md` count on monsters that G4 removes; the ROADMAP's outpost, fortress and boss rows wait for G1, G4 and Q6 | Errors in other documents go to 7.2 only |
| 23 | Section 1 | A row for the monsters factions meet; the anvil's rebuild; the drink's pattern | The coverage table missed what the code already does there |
| 24 | Section 0, 2.22, 3.4, 3.5, 7.3 | Counts and lists brought up to date: 280 rows, 79 in wave 1 across nine batches, six questions, four gates | Recounted by script from the Wave column |
| 25 | (kept) | Checked and kept: no vanilla element is behind a tech level anywhere in the plan (3.6 names only collisions); no row lets the council read an enemy's packs; every (D) row still waits for Q4 and every (T) row for the owner's pick | The owner's rules hold |

### 8.2 Code claims checked

Line numbers as of 2026-12-02; other workflows edit `src/` meanwhile.

| Claim | Where (file:line under `src/main/java/com/factionclash/`) | Result |
|---|---|---|
| Ranged reach 16, crossbow 20 | `combat/NpcRangedAttackGoal.java:16,18` | holds |
| Shots at 2.2 and 1.6; the arrow copied from `ammo`, never spent, never picked up | `npc/FactionNpc.java:591-608` | holds |
| Golden apple under 40% health, 32 ticks of eating | `npc/FactionNpc.java:864-889` | holds |
| `isMeal` excludes only golden and enchanted golden apples, so chorus fruit and the ominous bottle are meals | `npc/FactionNpc.java:1228-1231` | holds |
| Fire Resistance: burnt 3 s, the drink spends the potion and returns the bottle; the landing over 5; off where `ultraWarm` | `combat/TerrainSurvival.java:44,48,131-149,219` | holds |
| Crossbow recipe: 3 sticks, 2 string, 2 iron | `work/BlacksmithJob.java:563-564` | holds |
| Anvil: 12% damage, "Too Expensive" at 40, rebuilt from 31 iron | `work/BlacksmithJob.java:339,350,476` | holds |
| Golden apples while fewer than one per two soldiers; one diamond sword | `work/BlacksmithJob.java:323,329-331` | holds |
| `EnchanterJob.candidate`: iron and better tiered items, armour, bows, crossbows | `work/EnchanterJob.java:239-251` | holds (chainmail armour is a candidate too) |
| `ToolKind.tierOf` gives a mace and a trident -1 | `npc/ToolKind.java:49-61` | holds |
| Sheep sheared through `Sheep.shear`, no wear; a cow milked after 6000 ticks | `work/AnimalCarerJob.java:272,322` | holds |
| The pen starts with 2 cows and 2 pigs | `campaign/BaseBuilder.java:206` | holds |
| Any log makes oak planks; any planks make oak doors; the spyglass recipe | `work/Crafting.java:38,45,52-53` | holds |
| `ReconOptics.inUse`; the spyglass's 96 with no tech level | `work/ReconOptics.java:44`; `logic/campaign/ReconOptic.java:35` | holds |
| `tradeOnce` takes any `AbstractVillager`; reach 320; hired at 14 members | `work/TraderJob.java:87,381`; `campaign/FactionDirector.java:238,265` | holds |
| Haggler in the price | `work/TraderJob.java:424-427` | holds |
| Structure sightings within 48, no line-of-sight test though the comment says "can see" | `work/StructureSightings.java:39-41,161-162` | holds |
| `KillCredits` sets the last attacker as a mob | `combat/KillCredits.java:47,118`; `combat/KillCreditEvents.java:51` | holds |
| Who hunts NPCs; the undead's half damage | `combat/CombatRules.java:41-48`; `event/FCEvents.java:80-83,119-120` | holds |
| `OpenDoorGoal` with no faction check | `npc/FactionNpc.java:180` | holds |
| Lava refused as fuel | `work/FurnaceWork.java:30` | holds |
| Night 13000 to 23000; 16 blocks from the walls | `work/Job.java:228-231` | holds |
| `Job.tripPlanTicks` as the trip's purpose | `work/Job.java:281-286` | does not hold: it returns a duration (4.3 fixed) |
| The equipment pick looks at head to feet, so wolf armour is skipped | `work/Job.java:678`; `campaign/Recruitment.java:209` | holds |
| `Recruitment.isRecruitFood` | `campaign/Recruitment.java:44` | holds |
| The chef smokes kelp; coal blocks burnt and counted as 9 | `work/ChefJob.java:33`; `work/CookingJob.java:147`; `campaign/Logistics.java:54` | holds (coal blocks new in U15) |
| A wind charge or a Punch bow makes its holder a pusher | `combat/EdgeSense.java:118-130` | holds |
| Snowball, egg and bell weak points | `hero/HeroBossEvents.java:45,101-102`; `hero/HeroMovement.java:2111` | holds |
| `BaseWatch.clear` rays against collision shapes | `campaign/BaseWatch.java:324-330` | holds |
| Hero kits allow Impaling, Loyalty, Density and refuse Riptide, Wind Burst | `logic/hero/HeroCatalogue.java:567,575-576,592` | holds |
| A mace's fall bonus counted in poise | `logic/hero/BossRules.java:248-249` | holds |
| The talents' texts | `logic/leader/Talents.java:63,71,121,125` | holds |
| `Project.Type.WATCHTOWER` builds the house plan | `campaign/Project.java:11`; `structure/ProjectLayouts.java:23` | holds |
| A grove of 16 saplings | `logic/ForestRules.java:106` | holds |
| Open-water fishing treasure in the config | `config/FCConfig.java:157` | holds |
| The mod spawns only the Hollow's zombies and skeletons; bases and travellers keep ticking chunk tickets | `campaign/BaseBuilder.java:299`; `util/ChunkLoading.java:69,151` | holds (the ground of G4) |
| The breaker uses a player's dig speed (the tool, Efficiency as an attribute, Haste) | `work/BlockWork.java:26-49` | holds |
| One swing every 20 ticks for every weapon | `combat/NpcMeleeAttackGoal.java:73-78` | holds |
| A shield wears only from hits of 3 or more | `npc/FactionNpc.java:1127-1129` | holds |
| The fishing rod wears 1 a catch | `work/FishermanJob.java:542` | holds |
| A fighter breaks blocks through `BlockWork.Breaker` with what it holds | `combat/Pursuit.java:117` | holds |
| The trader skips offers with a second cost | `work/TraderJob.java:385,396` | holds |

### 8.3 What stays open

- **The owner's questions:** Q1 (pearls, portals, chorus fruit), Q2 (ranged parity), Q3 (glass, Glowing, darkness), Q4
  (defence-side vanilla, now with golems taking a side), Q5 (three NPC-only rules), and the new Q6 (monsters only round a
  player). All six were answered by the owner on 2026-12-02 (section 6); this critique is left as it was written.
- **Still unverified:** whether a player's kill of a faction NPC drops its experience (G1); horse speeds (V1); villager
  breeding thresholds (D5); the igloo basement's contents (O12); elytra in End ships' item frames (5.2); the 1.21 potions'
  details (P17); piglin brutes placed in bastions (N3: they sit in the structure's templates, not in the Java sources);
  the elder guardians' sponge drop (U16).
- **Code claims not re-checked by line:** Lure and the open-water rule in `FishermanJob`; the count of 10 bookshelves
  round the enchanting table (`BaseLayout`); the trader selling melon and pumpkin seeds (C2); the scaffold and pillar
  details (`Scaffold`, `PillarClimb`); the hero summons' target goals (`HeroSummons`). 8.2 is a sample of about fifty
  claims, not the whole document.
- **For the lead:** the ROADMAP has no row for this plan yet. Where 1U, 1K and 1A-1G sit against the hero milestone, and
  whether G4's answer should change `breaching.md`'s gunpowder supply and `arrows.md`'s skeleton drops, are the lead's
  calls (7.2).
- **G1's mechanism** (a fake player or rolling the pools in the drop events) stays the lead's choice; route (b) must also
  roll the equipment drops.
