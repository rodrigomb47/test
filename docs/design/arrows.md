# Arrows: archers use them up, and bases start with plenty

Design of 2026-11-25. Status: **designed, critiqued and answered by the owner (section 10); T1, the pure rules, T2,
the starting stock and the base's arrows, T3, carry and restock, T4, consumption (each shot uses its arrow up), and
T5, pickup by touch, built 2026-12-02, and T6, the sweep after a fight, T7, out of arrows, T8, the council's own party
and the ranged hire, T9, the blacksmith fletches, T10, the pen's chickens, T11, the trader buys arrows, and T12, the
docs, built 2026-12-03 (section 11.1); T13, the live check, comes with the lair energy round's combined check.
Reviewed 2026-12-03: eight findings, each fixed with a test that failed first (section 13).**

The owner's request (2026-11-25, verbatim): "archers should consune arrows normally, stsrting faction bases stsrt with a
large amount of arrow in their storage".

Read with this: `docs/design/knowledge.md` (a faction knows only what its people saw and carried home) and
`docs/design/missing_npcs.md` (the roll call). The war balance stays as the owner left it ("keep a hard defence for
now"), until the owner ended the hard defence on 2026-12-10 (`no_mercy.md`). There are no pacts, and a fallen faction's
members die with it (`docs/HANDOFF.md` 5).

## 0. Summary

Today an archer or crossbowman holds a single arrow in a slot of its own. That arrow is never used up, and nobody can
pick up its shots. After this change:

| Area | Decision |
|---|---|
| Where arrows live | In the NPC's backpack, as a player's live in its inventory. The separate never-used-up arrow slot stays only for a hero's kit arrow. |
| Shooting | A bow needs an arrow in the backpack, and each shot uses one. A crossbow loads one arrow when its charge completes. Vanilla's `EnchantmentHelper.processAmmoUse` decides what a shot costs, so Infinity spares plain arrows only, exactly as for a player. |
| The arrow it fires | An ordinary vanilla arrow with pickup **allowed**, as a player's shot is. A shot that cost nothing (Infinity, a hero's kit arrow) cannot be picked up, as vanilla marks it. |
| Which arrow | Special arrows first (spectral, tipped with harmful or neutral effects), never one that would help its target: no beneficial tipped arrow at all, and no Harming arrow at the undead it would heal. |
| Picking arrows up | Every faction NPC picks up an arrow it touches, in the same box and under the same rules as a player (`playerTouch`). After a fight, soldiers fetch the arrows they can see within 12 blocks while no enemy is in sight. |
| Carrying | 48 arrows at home and 64 on a raid. A raider stops at the storehouse before it marches and never takes the stock below a reserve of 64. |
| Out of arrows | At home, it runs to the storehouse if the stand is within 32 blocks. Otherwise it fights with a sidearm (a spare sword or axe from the storehouse), else bare-handed. A raider with no arrows and no sidearm leaves the raid as a wounded raider does. |
| Starting stock | **512 arrows** (8 stacks) in each starting settlement's storehouse, from the config key `campaign.starterArrows`. An older save gets them once, at the first director pass with this build. |
| Resupply | Pickups, plus drops from skeletons. The blacksmith crafts arrows from flint, sticks and feathers, and digs flint out of the miners' gravel. The pen keeps chickens (an older save's pen gets the pair once), and the butcher's culls give feathers. The trader buys arrows from fletcher villagers it meets. No new role. |
| Heroes | No change. A bow or crossbow hero, and a dormant hero with a ranged role, keeps its bound kit arrow, never used up, because the kit is its abilities (owner question 2). Its shots become intangible, so a kit is never a source of free arrows. |
| Vanilla mobs | No change. Skeletons, strays and pillagers keep vanilla's unlimited arrows, which cannot be picked up. |
| No off switch | Arrows are always used up. A switch back to the old never-used-up arrow would be a rule only NPCs get (owner question 3; built without it). |

### 0.1 What was asked, and what is added

The owner welcomes additions as long as they are named. Each row says which it is, and the task that builds it.

| Part | Asked, needed, or added | Task |
|---|---|---|
| One arrow a shot, as for a player | asked ("consume arrows normally") | T4 |
| 512 arrows in each starting storehouse, older saves included | asked ("a large amount of arrows in their storage") | T2 |
| Arrows in the backpack, restock at the storehouse, raiders' reserve | needed: an archer that only holds one slot cannot use arrows up | T3 |
| Shots pickable by anyone, NPCs pick up by touch | needed: "normally" means as for a player, whose arrows anyone can pick up | T4, T5 |
| Out of arrows: run home, sidearm, spent raider | needed: says what an archer does when "normally" leaves it empty | T7 |
| The blacksmith crafts arrows (vanilla recipe, unused today) | needed: without any resupply the ranged half of every garrison is gone after about a week | T9 |
| A beneficial or Harming arrow is never shot at a target it would help | added: fixes today's latent fault (a Healing arrow taken as an upgrade) | T1, T3, T4 |
| Sweep after a fight | added | T6 |
| Flint dug from gravel, chickens in the starting pen, the trader buying arrows | added (more resupply) | T9, T10, T11 |
| Council: dry archers counted by their sidearm, ranged hire needs a quiver | added | T8 |

## 1. What exists today (read from the code)

| Fact | Where |
|---|---|
| Roles: `ARCHER` (bow) and `CROSSBOWMAN` (crossbow) are `ranged` combatants. Both run `GuardJob`. | `npc/NpcRole.java:20,26`, `work/Jobs.java:20` |
| One arrow is held in `FactionNpc.ammo`, saved as `FcAmmo` and dropped at death. `setAmmo` keeps one copy, and the arrow it replaces disappears. | `npc/FactionNpc.java:84,471-473,1334-1336,1373-1374,1418` |
| `performRangedAttack` copies the arrow. It never shrinks it, and it sets `arrow.pickup = DISALLOWED`. Bow shot speed is 1.6; crossbow bolt speed is 2.2 with less spread. Marksman scales damage. Each shot wears the weapon by 1. | `FactionNpc.java:554-585` |
| Fire cycle: a bow draws 20 ticks; a crossbow charges for `CrossbowItem.getChargeDuration` (25 ticks, 5 fewer per Quick Charge level). Then 20 ticks of cooldown. Range is 16 for a bow and 20 for a crossbow, line of sight only, 5 blocks when blinded. The NPC never calls the crossbow's `releaseUsing`, so vanilla never loads it. | `combat/NpcRangedAttackGoal.java:16-18,116-179` |
| An archer with no arrow is not `armed()`. The melee goal then takes it, and it swings its bow (fist damage). | `NpcRangedAttackGoal.java:63-65`, `combat/NpcMeleeAttackGoal.java:50-53` |
| Out of reach, an archer holds a spot in sight of the target. It lets the target go beyond `Pursuit.WATCH` (24). | `combat/Pursuit.java:76,971` |
| The equipment check prefers any non-plain arrow, which includes a tipped arrow of Healing (every shot would heal the enemy). It runs at most once a minute, at the storehouse. | `work/Job.java:627-629,666-675` |
| A ranged recruit pays 1 arrow, or flint + stick + feather, in which case the other 3 of the batch of 4 go back to storage. | `campaign/Recruitment.java:180-206` |
| Starter supplies: 1 bow, **4 arrows**, 2 flint, 2 feathers, 16 sticks and more. They are granted once (`BaseState.starterGranted`), and what does not fit is logged and lost. The starting roster has no archer. | `campaign/BaseBuilder.java:218-239`, `NpcRole.java:61-63` |
| The garrison is 40% ranged (`recruitment.rangedShare` 0.4) up to 12 soldiers, so at most 5 archers and crossbowmen per base. A ranged recruit is hired only when there is a bow (or 3 string) or a crossbow (or 2 iron and 2 string). | `campaign/FactionDirector.java:214-226` |
| Guards pick up item drops (not arrow entities) within 2 blocks every 10 ticks (`pickUpLoot`). They visit the storehouse every 6000 ticks, where they keep 1 golden apple and 8 climbing blocks. They raid as `RAID_TRAVEL` → `RAID_ASSAULT` → `RAID_LOOT` → `RAID_RETURN`; `run` forces any other state to `RAID_TRAVEL` while the NPC is a raider. They leave a raid under 35% health. `RAID_RETURN` unloads at the storehouse and goes on to `PATROL`. | `work/GuardJob.java:59-65,67-80,85-95,99-104,132-135,164-182,199` |
| A job is paused while its NPC has a living target (`WorkGoal.free`): anything an NPC must do in a fight cannot live in its job. | `work/WorkGoal.java:18-31` |
| `Crafting.ARROWS` (flint + stick + feather gives 4 arrows) exists but nothing uses it. The blacksmith's plan makes bows for archers that lack one. It never makes arrows. It forges one batch per 40 ticks. | `work/Crafting.java:46`, `work/BlacksmithJob.java:149-153,285-291` |
| Miners bring gravel home (it is junk only once the storehouse holds 512). Gravel gives flint 10% of the time with no Fortune, whatever breaks it, so miners already bring a little flint; nobody turns stored gravel into flint. | `work/MinerJob.java:69-71`, vanilla `blocks/gravel` (0.1, 0.143, 0.25, 1.0 by Fortune level) |
| The pen supports chickens (seeds), but the starting pen has 2 cows and 2 pigs. The carer lures only species already kept (and cows and pigs). The cap is 8 animals a species, and the butcher keeps 4 breeding adults; it is hired once a species has more than 5 adults. A chicken drops 0-2 feathers (mean 1, Looting +0-1) and 1 raw chicken. | `BaseBuilder.java:202-214`, `work/PenJob.java:31-35`, `work/AnimalCarerJob.java:34,111-118`, `work/ButcherJob.java:23`, `FactionDirector.java:147`, vanilla `entities/chicken` |
| The trader sells flint and feathers above 32 each and sticks above 64. It buys only ranked gear (iron or better, bows, crossbows; at most 2 of a kind) and bread while rationing. It takes only one-price offers paid in emeralds. At the village, `wanted` reads the home storehouse (a knowledge leak this design does not copy). A village report counts trading villagers; it does not say which professions they have. | `work/TraderJob.java:54-79,306-318,381-400`, `campaign/Report.java:90-91` |
| Vanilla fletchers: a novice holds 2 of {32 sticks for 1 emerald; **1 emerald for 16 arrows**, 12 uses; 10 gravel + 1 emerald for 10 flint}, so 2 novice fletchers in 3 sell arrows. A master sells 5 tipped arrows for 2 emeralds + 5 arrows. | vanilla `VillagerTrades` (FLETCHER level 1), `Villager` (2 offers a level) |
| Skeletons drop 0-2 arrows and 0-2 bones; their own shots are `DISALLOWED`. Hollow lairs spawn 40% skeletons. | vanilla `entities/skeleton`, `BaseBuilder.java:297` |
| Heroes: a bow or crossbow hero (`HeroLoadout.needsArrow`), and a dormant hero with a ranged role, gets a kit-marked arrow in the `ammo` slot. Its shots are tagged as its basic hit. No shipped hero uses a bow (Natsuho, Hinae, the test rig). GameTests make a bow hero with `HeroRegistry.fixtureDefinition(id, name, "bow", "")`. `ROSTER_PLAN.md` plans 13 bow and 15 crossbow heroes. | `hero/HeroEntity.java:488-516`, `logic/hero/HeroLoadout.java:94-97`, `gametest/HeroDefinitionGameTests.java:457-460`, `ROSTER_PLAN.md:60-61` |
| GameTests that arm an archer or assert today's rule: 7 `setAmmo` calls (`FCGameTests` 319, 511, 537, 595; `CombatReachGameTests` 104; `HeroRaidGameTests` 304; `EliminationGameTests` 673, a hero), and three tests that assert the old rule: `oneArrowIsNeverConsumed` (the spec's acceptance 9), `crossbowmanChargesAndFires` ("the arrow was used up") and `saveReloadKeepsIdentityWithoutStacking` (the arrow back in the slot after a load, loading the tag twice). `HeroMoveGameTests` and `HeroMobilityGameTests` only build `Arrow` entities; `HeroDefinitionGameTests:460` and `HeroGameTests:226` read a hero's kit arrow. | `gametest/` |

Vanilla facts used below (checked against the 1.21.1 sources and data in this build):

- An arrow that hurts a living target is discarded. One that is refused (a raised shield, the hurt cooldown) bounces off and
  can land.
- An arrow in the ground despawns after 1200 ticks.
- `playerTouch` picks up an arrow that is in the ground and has stopped shaking, and only if its `pickup` allows it:
  `ALLOWED` for anyone, `CREATIVE_ONLY` for creative players.
- `setOwner(Player)` turns `DISALLOWED` into `ALLOWED`. A mob's arrow from `ProjectileUtil.getMobArrow` stays
  `DISALLOWED`.
- `ProjectileWeaponItem.useAmmo` asks `EnchantmentHelper.processAmmoUse`. Infinity's data (`minecraft:ammo_use` set to 0)
  applies only to `minecraft:arrow`. A free shot's stack is marked `INTANGIBLE_PROJECTILE`, and the arrow made from it is
  `CREATIVE_ONLY`.
- Multishot fires 3 for 1, and the extra 2 are intangible.
- A tipped arrow applies its potion to what it hits (`Arrow.doPostHurtEffects`). Instant Damage heals a target with
  `isInvertedHealAndHarm()` (zombies, skeletons, the Hollow's monsters), so a Harming arrow's hit on them nets nothing.
- A player picks things up in its box inflated by (1.0, 0.5, 1.0).
- `AbstractArrow.inGround` is protected in 1.21.1, and NeoForge's own access transformer does not open it, so the NPC
  pickup needs one of ours (section 2.4).

## 2. Consumption

### 2.1 The quiver is the backpack

An NPC's arrows are the arrow stacks in its 18-slot backpack (`FactionNpc.inventory`). There is no separate quiver
item and no new slot. A new helper, `npc/Quiver`, reads and draws from the backpack:

- `count(npc)`: all arrows it would shoot, plus a hero's kit arrow.
- `has(npc, target)`: an arrow it would shoot at this target (a kit arrow always counts).
- `draw(npc, weapon, target)`: takes one arrow for a shot, or returns a free copy.

The `ammo` slot and `setAmmo` stay only for a hero's bound kit arrow (`HeroKit.isKit`); no other code calls `setAmmo`.

Arrows are classed by `ArrowRules.kind` from the effect categories of their `PotionContents`:

| Kind | Arrows | Shot at an enemy? |
|---|---|---|
| `PLAIN` | `minecraft:arrow`; a tipped arrow with no effect | yes |
| `SPECIAL` | spectral arrows; tipped arrows whose effects are all harmful or neutral (Slowness, Poison, Weakness, Harming, Glowing) | yes, **first**, as a player loads its best arrows (the order today's equipment check already uses); but a Harming arrow is never drawn against a target with `isInvertedHealAndHarm()` (it would heal it), and a plain arrow is drawn before a Poison one there (the undead ignore poison: vanilla's `ignores_poison_and_regen` tag) |
| `NEVER` | a tipped arrow with any beneficial effect (Healing, Regeneration, Strength, ...) | never. Soldiers do not take them, and they stay in the storehouse (a field medic, ROADMAP phase 2, could use them on allies later). This fixes today's latent fault of a Healing arrow equipped as an upgrade. |

The pure rules are `ArrowRules.drawOrder(kind, harming, poisonOnly, undeadTarget)` (lower first, `NOT_SHOT` for an
arrow it never shoots at this target) and `ArrowRules.usable(kind, harming, undeadTarget)` (as built in T1, 11.1;
`undeadTarget` is vanilla's `inverted_healing_and_harm`, which holds the same `#undead` as
`ignores_poison_and_regen`). An archer whose only arrows are Harming
arrows has nothing to shoot at a zombie: for that target it is out of arrows (3.3).

### 2.2 One arrow per shot

`performRangedAttack` calls `Quiver.draw(npc, weapon, target)` and uses what it gets:

1. **A crossbow that is already loaded** (`CHARGED_PROJECTILES` not empty, such as a player's crossbow stored
   charged) fires its loaded arrow first and takes nothing from the backpack, as vanilla does. The component is then
   cleared. As built (section 13, finding 2): a load it would not shoot at this target (a Healing arrow, Harming at the
   undead, a firework) blocks the crossbow, as a player's crossbow cannot be charged over its load. It shoots nothing,
   not even a backpack arrow, and counts as out of arrows (3.3), so it draws its sidearm.
2. Otherwise it picks the first usable arrow by class (2.1): `SPECIAL` before `PLAIN`, never `NEVER`.
3. `cost = EnchantmentHelper.processAmmoUse(level, weapon, arrow, 1)`, the same call vanilla's `useAmmo` makes. It also
   honours NeoForge's `ArrowItem.isInfinite`:
   - With `cost == 0` (Infinity with a plain arrow), the shot is a copy marked `INTANGIBLE_PROJECTILE`. The backpack
     keeps the arrow.
   - Otherwise one arrow is split off the stack.
4. The arrow is made by `ProjectileUtil.getMobArrow(npc, shot, power, weapon)` as today. Piercing and Power come from
   the weapon as for any shooter.
5. With **no usable arrow** there is no shot. `NpcRangedAttackGoal.armed()` and `NpcMeleeAttackGoal.ranged()` read
   `Quiver.has(npc, target)` instead of `ammo()`, so the ranged goal never even draws.

| Weapon | Arrow use | Notes |
|---|---|---|
| Bow | one per shot, taken at the release | as a player: it needs an arrow to draw at all |
| Bow with Infinity | none for a plain arrow (it needs at least one in the backpack); one per shot for a special arrow | vanilla's data-driven rule, not ours |
| Crossbow | one per shot, taken when its charge completes (that is when it loads; the NPC fires on the same tick, as today) | a charge broken off before it completes takes nothing |
| Crossbow with Multishot | one per shot, one bolt as today | the NPC fires a single bolt today. Firing vanilla's three (two intangible) would be a war-balance change and is left out (section 6.13). **Note of 2026-12-03:** the owner said yes to ranged parity on 2026-12-02 ("yes to all", `vanilla_coverage.md` section 6, Q2): an NPC's arrows fly at a player's speed and range, and Multishot fires 3 bolts. That lands with the TNT expert (wave 2B); until then this row's one bolt stands. |

### 2.3 The arrow it fires

`arrow.pickup` is `ALLOWED`, exactly what vanilla gives a survival player's shot (`setOwner(Player)`). The exceptions
follow vanilla's own exceptions:

| Shot | `pickup` | Why |
|---|---|---|
| An NPC's shot that used an arrow | `ALLOWED` | equal treatment: a player's shot is pickable by anyone |
| A free shot (Infinity, a hero's kit arrow) | `CREATIVE_ONLY` (`INTANGIBLE_PROJECTILE`) | no free arrows from a free shot, as with a player's Infinity bow |
| A skeleton's, stray's or pillager's | `DISALLOWED` (vanilla, unchanged) | vanilla mob |
| A player's | `ALLOWED` (vanilla, unchanged) | the NPCs may now pick these up too |

The pickup item is the arrow drawn (a tipped arrow keeps its potion), so an arrow comes back as what it was.

### 2.4 Picking arrows up

**Touch (everyone, always).** Every faction NPC (workers, soldiers, heroes) does once every 10 ticks, in
`FactionNpc.aiStep` (not in a job, which is paused while it fights), what `Player.aiStep` does each tick:

- It takes each `AbstractArrow` in its bounding box inflated by (1.0, 0.5, 1.0) that is **in the ground** (or has no
  physics), has `shakeTime <= 0`, and is `ALLOWED`.
- It puts `getPickupItemStackOrigin().copy()` into its backpack if there is room, calls `npc.take(arrow, 1)` for the
  animation and discards the arrow.

Reading `inGround` needs the project's first access transformer
(`public net.minecraft.world.entity.projectile.AbstractArrow inGround` in `src/main/resources/META-INF/accesstransformer.cfg`,
which ModDevGradle picks up by its default path (confirmed in T5, 11.1), and an `[[accessTransformers]]` entry in
`src/main/templates/META-INF/neoforge.mods.toml` for the built jar). A cached reflected field would work too (1.21.1
NeoForge runs with Mojang names, as the GameTests' reflection already relies on). The AT is cleaner.

A worker's arrows are cargo and go to the storehouse at its next unload. A ranged soldier keeps them up to its quiver
(section 3.1). An NPC picks up enemy shots too, as a player does. A hero with a job unloads them with its cargo; a hero
without one carries them until it dies (they drop with its pack).

**The sweep (soldiers, after a fight).** Arrows despawn 1200 ticks after they land. So a soldier sweeps when all of
these hold:

- it shot or struck within the last 1200 ticks;
- it has no target (its job runs only then anyway);
- no enemy it can see is within 24 blocks (`Pursuit.WATCH`);
- it is not raiding;
- at night, the spot is inside its walls.

It then walks (by path, `NpcNavigator`) to the `ALLOWED` arrows in the ground within 12 blocks of where it stands that
it **can see** (a line of sight from its eyes to the arrow, as it sees an enemy): an arrow behind a wall is not known to
it. Touch does the picking up. It sweeps for at most 600 ticks and stops at once if an enemy comes into sight. The
sweep is part of `GuardJob`'s patrol, not a saved state; a reload ends it.

Haulers do not sweep (they keep the storehouse). Raiders only touch, because a raid has its plan, and its march home
and the target's yard are never safe in this sense.

## 3. Carrying and restock

### 3.1 How many, and the keep rule

| Situation | Arrows carried | Why |
|---|---|---|
| At home (guard duty) | **48** (`war.quiverArrows`) | At 29 shots a minute, a bow empties 48 in about 100 s of continuous fire. That is more than one archer fires in a typical defended raid (section 4.2), and three quarters of a stack, so one slot. |
| On a raid | **64** (`war.raidQuiverArrows`) | A full stack: a raider cannot restock away from home. |
| Bow with Infinity | 1 plain arrow, plus any special arrows it holds. As built (section 13, finding 1): 1 `minecraft:arrow`, the only item vanilla's Infinity spares, plus every arrow it pays for (special ones, and tipped ones with no effect, which are `PLAIN` by kind but cost one a shot) | It needs one plain arrow, and the stock is not tied up in its backpack. |

`GuardJob.keep` keeps arrows up to that target across **all arrow kinds together**. Today's `keptPerSlot` map is keyed
by item, so arrows (`ARROW`, `TIPPED_ARROW`, `SPECTRAL_ARROW`) need one shared key. Arrows above the target, and any
`NEVER` arrow, are cargo and are deposited.

### 3.2 When it restocks

All restocks take from its own base's storehouse with `FactionStorage.extract`, which takes at most the count asked
for (never a whole stack by mistake).
The pure rule is `ArrowRules.take(carried, target, stored, reserve)`.

| When | What | Rule |
|---|---|---|
| Every `STORAGE` visit (on arrival, and every 6000 ticks on patrol), and the storehouse stop of `RAID_RETURN` | tops up to the home quiver, `SPECIAL` first, then `PLAIN`; deposits what is above it | home archers may take the stock to 0 |
| Below **16** arrows on patrol, not fighting | goes to the storehouse now (status "Low on arrows - going to the storehouse"), not at the next 6000-tick visit, **if the storehouse had arrows when it last saw it**; after a visit that found none it waits for the next regular visit (no loop on an empty storehouse) | `ArrowRules.restockNow(carried, target, atHome, hasTarget, lastSeen)`: below min(16, its quiver target), so a full quiver of 8 or an Infinity bow's 1 plain arrow is never low; `lastSeen` -1 (not looked since its job started) allows one trip to find out. The stock it saw is kept in the job as `Job.storehouseFood` keeps food |
| Drafted into a raid | new first step `RAID_STOCK`: walks to the storehouse stand and tops up to 64, never taking the stock below the **reserve of 64** (`war.arrowReserve`); then `RAID_TRAVEL` | `GuardJob.run` must let `RAID_STOCK` stand (today it forces every non-raid state to `RAID_TRAVEL`), and a raid called off during `RAID_STOCK` goes to `STORAGE`, not `RAID_RETURN`. The stop takes a few hundred ticks and fits inside the muster's 6000-tick allowance (`Whereabouts.RAID_MUSTER_TICKS`, counted from the launch), so the council's raid plan is unchanged. A raider that cannot reach the stand in 600 ticks marches with what it has. |
| A new recruit | pays 1 arrow (or its materials) as today, then starts in `STORAGE` and fills its quiver there | the director hires a ranged soldier only when the storehouse can fill a quiver after the bill (section 6.3) |
| A member player hands it arrows (sneak + right-click) | the whole held stack goes into its backpack, up to room | as handing a friend a stack. Today one arrow replaces the old one. |

### 3.3 Out of arrows

As a player archer would, it fetches more when they are close, and otherwise draws its sword:

1. **At home, the storehouse close.** A new `ResupplyGoal` at priority 2 (the `WithdrawGoal`'s) fires when all of these
   hold:
   - the NPC is a ranged fighter with no arrow it can shoot at its target;
   - it stands within **32 blocks** of its storehouse stand, in its home area;
   - the storehouse had arrows when it last saw it (3.2).

   It breaks off, walks to the stand, takes its quiver and goes back to its target. A visit that finds no arrows sets
   the stock it saw to 0, so it does not go again. A new rule of its own (the `WithdrawGoal` has no such check): it is
   not taken while an enemy stands within 4 blocks, since it would be cut down turning its back. As built (T7 and
   section 13, finding 7): a run that brought back nothing it would shoot at its target is not made again for that
   target until it has an arrow for it again.
2. **A sidearm.** Archers and crossbowmen carry one spare melee weapon: the best sword or axe the storehouse can spare.
   One definition of a spare serves the archer and the blacksmith (`ArrowRules.spareSidearms`): the swords and axes
   stored, less the swordsmen and axe fighters at home with no sword or axe of their own. An archer takes one when
   that is at least 1. With arrows gone, `Quiver.armForFight` (run from `FactionNpc`'s tick while it has a target,
   since the job is paused then) swaps the sidearm into its hand, as a player switches hotbar slots; the bow waits in
   the backpack and it fights with the melee goal. It takes the bow back when it has a usable arrow and no enemy is
   within its kite distance, or when the fight ends. As built (section 13, findings 2, 3, 6 and 8): a crossbow loaded
   with what it would not shoot counts as out of arrows; with nothing in its hand (its bow or its sidearm broke) it
   takes up what it would fight with, as a player picks another hotbar slot (its bow when it has an arrow and no enemy
   within its kite distance, or has no sidearm; else its sidearm); and the bow that comes back is its best one, not the
   first in its backpack. `GuardJob.usesOtherTool` says yes while it is dry and holds its sidearm, so `Job.survival`
   does not put the bow back meanwhile. `GuardJob.keep` keeps one sword or axe for a ranged soldier (today it keeps
   none, so the sidearm would go into the storehouse at the next unload). A raider uses it the same way.
3. **Bare hands.** With neither, it fights with the bow in hand (fist damage), as today. A bow that breaks mid-fight
   leaves its hand empty: it takes up its sidearm, else fights with its fists (section 13, finding 3).
4. **A spent raider.** A raider with no arrow and no sidearm leaves the raid when its fight ends, that is the next time
   its job runs (`f.leaveRaid`, `RAID_RETURN`, "out of arrows"), as a raider under 35% health does. It counts in the
   party's roll as any raider walking home. As built (section 13, findings 3 and 5): "no arrow" means none it can shoot,
   so a raider whose bow broke is spent too; and the council does not draft a soldier that would be spent on its first
   march tick (6.2).

An archer that runs dry adds 1 to its faction's `ranDry` count (section 6.11).

### 3.4 What the faction knows

- Its own storehouse: allowed knowledge. The blacksmith, the council and the director count it at home.
- Its members at home: `FactionDirector.seenAtHome`, which the blacksmith already uses.
- Each NPC knows its own backpack, and the storehouse's arrows as it last saw them.
- A worker away (the trader) uses what it saw at its last visit home, as `storehouseFood` does.
- Nothing reads another faction's arrows. The council's estimate of an enemy base is unchanged: archers seen count as
  soldiers.

**One measure of stock.** "The base's arrows" is the arrows in its storehouse **plus** those carried by its members at
home (`seenAtHome`). Filling quivers moves arrows; it does not use them. So `arrowTarget`, the blacksmith's order, the
trader's budget, the shortage line, the `ARROWS` ledger and the live check all read this one measure. A raid party's
quivers are out of the count until it is home, so a launch can start a crafting batch; the overshoot is at most the
party's quivers, once.

Two rules are about what is physically in the chests, and read the storehouse alone:

- the raiders' reserve;
- the director's ranged hire, which needs a quiver it can fill.

## 4. The starting stock

### 4.1 What the code bounds

| Quantity | Value | From |
|---|---|---|
| Bow cycle | 41 ticks (20-tick draw, 20-tick cooldown, 1 tick to start again), so **29 shots a minute** | `NpcRangedAttackGoal.tick` |
| Crossbow cycle | 46 ticks (25-tick charge), so **26 a minute**; Quick Charge III: 31 ticks, 39 a minute | same, `CrossbowItem.getChargeDuration` |
| Damage per hit before armour | bow 4 (3 about a quarter of the time: speed 1.6, about 1.48 at impact, × base 2.0 + 0.22 on Normal, rounded up); crossbow 5 (4 or 6 a sixth of the time each); Marksman +10% a stack | `getMobArrow` → `setBaseDamageFromMob`, vanilla `ceil(speed × base)` |
| Ranged soldiers at a full garrison | 5 (`round(0.4 × 12)`) | `FactionDirector` |
| One full refill of every quiver | 5 × 48 = 240 arrows | section 3.1 |

Note of 2026-12-03: these are this round's numbers. Ranged parity (the owner's yes of 2026-12-02, `vanilla_coverage.md`
section 6, Q2; wave 2B) gives an NPC's arrow a player's speed and range, so more damage a hit, and Multishot's 3 bolts;
the fight costs below are measured again then.

### 4.2 What a fight costs (an estimate; the live check measures it)

The war logs (`knowledge.md` 12, `missing_npcs.md` 14) count launches and losses, not shots, and night fire at
monsters is not logged at all. So consumption is estimated from the damage a fight needs. The assumptions are marked,
and section 9.4 measures them.

Assumptions:

- 2 arrows in 3 hit (an assumption).
- Archers do about half the killing in a mixed fight (an assumption).
- Armour per vanilla's formula: 4 points (part leather) take about 8% off a 4-damage arrow, a full leather set (7)
  20%, full iron (15) about 52%.
- A soldier that withdraws to eat and comes back costs about half again.

| Event | Targets | Arrows (whole fight, all archers) |
|---|---|---|
| Zombie or skeleton at the walls | 20 health, 5-6 hits | 8-9 per monster |
| Raider in leather | 20 health, 6-7 hits | 9-11, up to 16 with a withdrawal |
| Raider in iron | 20 health, 11 hits | about 16, up to 25 with a withdrawal |
| A defended settlement raid (live parties: 3-4 raiders) | half the killing by arrows | **30-80** |
| The same with an enemy hero (about 120 health at level 1, `ARTIFACTS.md` table 6, more as it levels; capped at 12% a hit) | arrows hit a hero in the air first | **+60-150** |
| A raid of its own (1-2 archers in the party) | a quiver's worth each | **48-128** |
| A lair raid (8 monsters, 40% skeletons) | half the killing | **about 35** (and about 3 arrows back from skeleton drops) |
| A night at home (monsters that come in sight inside 16 blocks) | unknown; assumed a few | **10-30** |

The two knowledge campaigns launched 6 raids in 5.18 days and 5 in 7.25 days across the four factions, that is 1.2 to
2.0 launches per faction per week, and as many defences received. With a lair raid every other week and 20 arrows a
night, a faction uses about **330-440 arrows a week** (own raids at 88, defences at 55, a lair at 35; the first draft's
3 × 60 + 35 + 7 × 20 ≈ 360 is inside that), plus about 100 for each fight with an enemy hero. That counts no pickups: arrows that hit are gone, and
those on the ground are gone 60 s after landing unless someone collects them.

### 4.3 The number: 512

**`campaign.starterArrows` = 512**: 8 stacks, in the starting settlement's WEAPONS chests (a double chest, 54 slots).
It replaces the 4 arrows of today's starter list. The flint, feathers and bow stay.

- 512 is about **2 full refills of a full ranged garrison's quivers** (2 × 240) plus 32.
- By the estimate it is **about 1.2 to 1.5 weeks of the war seen in the live campaigns**, or 4-6 hard defended fights,
  with no resupply at all.
- The starting roster has no archer, and ranged recruits arrive over the first days. Early stock is barely touched, so
  the resupply chain (section 5) has several days to start before it is needed.
- It goes to the campaign's starting settlements only. A base founded later (ROADMAP phase 3) gets none, as the
  owner's words say.

Config range: 0-4096. With 0, a base starts with no arrows and its first ranged recruits wait for crafting or trade.

**Older saves.** Their settlements already have `starterGranted`, and their archers start using arrows up with this
build. A new saved flag, `BaseState.arrowsGranted` (absent means false), marks the grant, and `BaseState.arrowsOwed`
(absent means 0) holds what is still to be delivered:

- The grant runs in the director's pass for a base, never while the campaign data loads: `FactionStorage` sees only
  chests in loaded chunks, and at load the base's chunks may not be.
- It runs once for every settlement (`isSettlement()`, not `destroyed`; lairs and ruins get nothing) with
  `starterGranted` and no `arrowsGranted`: it sets `arrowsOwed = starterArrows` and `arrowsGranted`.
- Each director pass inserts what fits of `arrowsOwed` and lowers it, so a full storehouse delays the arrows instead of
  losing them (`grantStarterSupplies` logs and drops what does not fit).
- A new campaign's `grantStarterSupplies` sets `arrowsGranted` and owes whatever of the 512 did not fit, so no later
  pass adds another 512.

Separately (T3), each NPC's old `FcAmmo` arrow moves into its backpack when the NPC loads. A campaign begun before the
change therefore gets the same stock as a new one.

## 5. Resupply after the stock

Sources in order of how much they bring:

| Source | New or existing | Yield (estimate) |
|---|---|---|
| **Fletcher villagers through the trader** | trade code existing; buying arrows **new** | up to 192 per fletcher restock (1 emerald for 16, 12 uses). The trader buys at most 128 per trip (8 emeralds), one trip at most each half day (`TRIP_INTERVAL` 12000), from whatever fletcher it meets in the village it goes to: the faction does not know beforehand which village has one (reports count trading villagers only). The base must have a trader (14 people and a trading village within 320 blocks, as today). |
| **Crafting by the blacksmith** | the recipe exists but is unused; the order is **new** | limited by feathers: about 32 arrows a day from the pen's chickens from day 3 (5.3), plus any feathers the trader no longer sells |
| **Pickups and the sweep** | **new** | misses, bounced arrows and fallen archers' quivers. 0-25% of the arrows fired, measured live; not counted in section 4. |
| **Skeleton drops** | existing (guards pick up drops within 2 blocks) | 0-2 per skeleton killed (mean 1). Lair raids and monsters at the walls. |
| **Raid loot** | existing (`RAID_LOOT` takes from the enemy storehouse) | a won raid can carry off the enemy's arrows |

### 5.1 The blacksmith fletches

A new order in `BlacksmithJob.planOrders` comes after "archer bows" (5): **"arrows for the archers"**.

- It runs when the base's arrows (storehouse plus carried at home, 3.4) are fewer than the target (7: `war.arrowTarget`,
  **256**, and never less than a full ranged garrison's quivers).
- Batches: `ArrowRules.arrowCrafts(baseArrows, target, flint, feathers, sticksAvail)` = min(ceil((target − baseArrows) /
  4), flint, feathers, sticks, **16**), so at most 64 arrows a plan.
- It uses the existing `Crafting.ARROWS` at the workshop table. Sticks come from planks and logs through
  `craftWithIntermediates`, as for every recipe.
- At 40 ticks a batch, 16 batches take 640 ticks.

While the base's `ARROWS` shortage is on (6.10), the order moves ahead of swords and armour (step 3): ammunition
first when it is nearly gone.

**Flint from gravel** is new, and is what a player does: place gravel, dig it, keep the flint.

- When it runs: arrows are below target, feathers are more than flint, the storehouse has gravel, and the blacksmith has
  no other order.
- Setup: it takes up to min(16, feathers − flint, gravel) gravel. It also takes a spare shovel if one is stored (Fortune
  preferred: III gives flint every time). Otherwise it works by hand.
- Where: a free floor cell beside the workshop stand, chosen once and kept in the job.
- The loop: it places a gravel block and digs it at player speed (`BlockWork.Breaker`), picking up the drop, and
  repeats.
- Yield (vanilla loot): each dig gives flint 10% of the time (14%, 25%, 100% with Fortune I-III), else the gravel back.
  So each gravel block becomes exactly one flint, after 10 digs on average.
- Time: gravel (hardness 0.6) takes 5 ticks with a stone shovel and 18 by hand (vanilla's speed / hardness / 30 a tick,
  which `BlockWork.progressPerTick` follows), so about 10 and 23 ticks a cycle with
  the placing and the pickup: about 100 ticks a flint with a stone shovel (16 flint in about 1.5 minutes), about 230 by
  hand (about 3 minutes).
- The session is not saved: a gravel block left at the spot is dug first next time. The shovel goes back with its
  cargo.

**Sidearms.** A new low-priority order, "sidearms for the archers", makes max(0, ranged members at home with no sword or
axe − `spareSidearms`) stone swords (2 cobblestone + 1 stick each), the same count of spares the archers take by (3.3),
so every archer it makes one for can take it. The miners always bring cobblestone.

### 5.2 Sticks

Existing. Woodcutters bring logs, and the blacksmith keeps 16 sticks ("stick stock"). Arrows need one stick per 4
arrows, about 8 a day.

### 5.3 Feathers: the pen's chickens

- **New:** the starting pen gets **2 chickens** (a breeding pair) beside its 2 cows and 2 pigs
  (`BaseBuilder.spawnAnimals`).
- **New, for older saves:** a standing settlement whose pen holds no chicken gets the same pair once, in the director's
  pass (`BaseState.chickensGranted`), as the arrows are granted once (4.3). Without it an older save has no feather
  source: its carer lures only species it already keeps, and cows and pigs (`AnimalCarerJob.java:115-116`).
- **New:** chickens join cows and pigs as species the carer always lures back, so an escaped hen is not lost.
- **New:** chickens' own cap is **16** (`AnimalCarerJob.CHICKEN_CAP`; other species keep 8). The 9 × 5 pen then holds at
  most 8 cows, 8 pigs and 16 chickens (a chicken is 0.4 blocks wide).
- Existing: the carer breeds them with seeds (the farmer's) while the species is under its cap
  (`AnimalCarerJob.java:252`), and the butcher culls adults over the 4 kept for breeding. The vanilla loot table drops
  0-2 feathers (mean 1) and 1 raw chicken (food).
- Yield: the 4 breeding adults make 2 chicks every 6000 ticks, and a chick grows in 24000, so with a prompt butcher the
  flock settles at about 12 (4 adults and about 8 chicks) and about **8 chickens a day** are culled from day 3: about
  8 feathers, so **about 32 arrows a day**, plus 8 raw chicken. With today's cap of 8 the same flock gives only 4 a
  day. The cap of 16 is slack for a slow butcher: grown hens waiting to be culled count against the cap and stop the
  breeding, and the butcher does not work at night. With half a day of delay a cap of 12 gives about 6.7 a day and 16
  still 8 or more.
- The butcher is hired as today ("surplus livestock" once a species has more than 5 adults).

### 5.4 The trader buys arrows

- **Budget, fixed at home.** In `PLAN`, at home, the trader sets
  `arrowBudget = ArrowRules.tradeBudget(baseArrowsSeen, target, cap 128)` from the base's arrows as it sees them there
  (3.4), saved with its job. At the village it spends
  from that budget, not from a look at the storehouse from afar (`knowledge.md`'s rule, as `storehouseFood` does).
- **Buying.** `wanted()` accepts an `ItemsForEmeralds` offer of plain arrows while the budget lasts. That is the vanilla
  fletcher novice offer: 1 emerald for 16 arrows, still in stock, Haggler discount as today. Each purchase lowers the
  budget by what it got. Tipped arrows (the master's two-price offer) are not bought, since the trader takes only
  one-price offers.
- **Selling.** While the base's arrows it saw are below target, it does not sell flint or feathers (the `SELL` keep
  counts are ignored for those two). Above target, it sells them as today. It still sells sticks above 64, and a
  fletcher buys them (32 for 1 emerald), which pays for its arrows.

### 5.5 Weighed and not taken

| Option | Why not (now) |
|---|---|
| A new **fletcher** role | The chain's limit is feathers, not labour. A day's arrows take the blacksmith under 2 minutes of crafting and 1.5 of digging. A fletcher would be one more bed and one more hire rule for no more arrows. Decided: the blacksmith now; if the live check (9.4) shows the blacksmith falling behind on tools while fletching, a fletcher (crafting, flint, wild-chicken hunting) is a clean later addition, said to the owner then. |
| Hunting wild chickens | Wild chickens do not respawn in any number. The few near a base are better lured into the pen by the carer (existing). |
| The fletcher's gravel-and-emerald trade for flint | It is a two-price offer the trader cannot take. Digging is cheaper and needs no emeralds. |
| Arrows from loot chests, and strays' tipped arrows | Strays drop tipped arrows only when a player kills them (vanilla `killed_by_player`). Chest loot is not a planned source. |

## 6. Interactions

### 6.1 The blacksmith

Its arrow order counts the base's arrows: its storehouse plus its members at home (3.4). Its sidearm order counts
ranged members at home (`seenAtHome`), as its other orders count members at home. It fletches only below the target, so
512 starting arrows mean no arrows are crafted until half the starting stock has been shot.

Until then, the trader keeps selling flint and feathers above 32 each, as today. So the blacksmith starts fletching with
up to 32 of each in store (128 arrows' worth) plus whatever the pen and the miners brought since the trader's last trip.
Once below target, the trader keeps them all.

### 6.2 The war council

`FactionDirector.power(n)` **stays as it is**: what anyone sees (armour worn, weapon held). Two other readers use it:

- `BaseWatch.look` uses it on **enemy** soldiers (`BaseWatch.java:84`), so it must not read their arrows (that would
  leak their stock);
- `f.soldierPower`, the council's prior for a garrison nobody has seen, comes from it. A prior lowered by the council's
  own dry archers would make every unseen enemy look weaker too.

A new **`FactionDirector.partyPower(n, share)`**, used only for the council's own drafted soldiers (the party's sum and
the pick order), reads the soldier's effective weapon:

- The stock above the reserve is handed out in pick order (`ArrowRules.partyShares`): each archer in turn gets
  min(64 − carried, what is left), so two archers never count the same arrows.
- An archer with at least 16 arrows carried plus its share counts its bow (tier 1).
- Otherwise it counts its sidearm's tier, and with neither tier 0 (fists).

A bow is tier 1 like a stone sword, so this moves a party's power by at most 0.25 of a soldier per dry archer (down
for one with no sidearm, up for one with an iron sword, which then fights as a swordsman does). Its main use is the
pick: archers that get less than 16 arrows sort last. No new rule weighs arrows against the enemy: the council never
knows the enemy's stock. All of this reads its own soldiers at home and its own storehouse.

As built (T8 and section 13, finding 5): a pick that would march with no arrow it can shoot and no sidearm (a spent
raider, 3.3) is no pick, since it would leave on its first march tick: it stays home. The storehouse's spare sidearms
go,
in pick order, to the ranged picks that stop there with none, as each takes one at its stock stop. With fewer soldiers
fit to march than the party it planned, the council plans the party from those fit by the same size rule; with none it
does not raid ("no raid: N of the M soldiers it could send have no arrow and no sidearm to march with"). An operator's
raid sends those fit.

### 6.3 Recruitment

- The director adds a "ranged support" need only when the storehouse holds a quiver after the recruit's bill
  (**49**: 48 + the 1 arrow it pays, `ArrowRules.rangedHireOk`). Otherwise it hires a melee soldier for "garrison
  growth".
- The recruit's bill is unchanged: 1 arrow, or its materials.
- This cannot stall the ranged hire for good while the crafting target is above the full ranged garrison's quivers
  (7: at least 5 × 48 + 1 = 241): with a ranged place free, the quivers at home hold at most 4 × 48, so a store under
  49 keeps the base's arrows at 240 or less, under the target, and the blacksmith fletches, as long as it has flint
  and feathers (5.1, 5.3); without them the hire waits for the trader or for pickups.

### 6.4 Raids

- Raiders carry 64 arrows (with the reserve kept at home).
- Their arrows drop where they die (`dropCustomDeathLoot` drops the whole backpack), and the defenders' guards pick
  the drops up.
- Their shots are pickable by the defenders too.
- A raider out of arrows draws its sidearm, or leaves the raid (3.3).
- The raid plan, the muster and the roll call are unchanged.

### 6.5 The hard defence (ended 2026-12-10)

This change tilts the war further toward the defender:

- Defenders restock mid-fight within 32 blocks of their storehouse and sweep their walls afterwards.
- Raiders carry what they took and cannot restock.

No counterweight for the arrows is proposed; the owner ended the hard defence on 2026-12-10, and `no_mercy.md` NM-T9
measures the war. The live check compares settlement raid outcomes with the baseline of the two knowledge campaigns: 2
of 15 settlement raids took their target.

### 6.6 Elimination

When a faction falls, every member dies by the generic kill:

- Its backpack, quiver included, drops where it stands, at once or when its chunk loads.
- A hero's kit arrow vanishes with its kit.
- The ruins' storehouse keeps its arrows for whoever loots it.

Nothing new is needed.

### 6.7 Heroes

No change to any hero's arrow: none of the shipped heroes shoots a bow.

- A bow or crossbow hero (a test fixture today; 28 planned in `ROSTER_PLAN.md`) keeps its **bound kit arrow** in the
  `ammo` slot, never used up, because a hero's kit is its abilities (HEROES_V2: the kit is bound and never dropped).
  Owner question 2 asks whether that should change when the bow heroes come.
- A **dormant** hero with a ranged role keeps the kit arrow it gets today (`HeroEntity.java:499-500`), so a broken
  hero file never leaves a hero unable to shoot.
- Its shots become `CREATIVE_ONLY`, as an Infinity shot is, so a hero's kit gives nobody free arrows.
- Heroes pick up arrows by touch like anyone (2.4).

### 6.8 Vanilla mobs

Skeletons, strays, pillagers and piglins keep vanilla's unlimited arrows, which cannot be picked up. Equal treatment is
between faction members (NPCs, heroes, players). Vanilla monsters are the world and keep vanilla's rules.

### 6.9 Players

Vanilla already applies: a player's bow uses its arrows, and its shots are pickable by anyone, NPCs now included. A
member player may hand arrows to an archer (3.2). A player who baits archers drains their arrows, as it would drain
another player's. No rule here is for NPCs only or players only.

### 6.10 Logistics, station and dump

- A new `Logistics.Resource.ARROWS` ("Arrows", "arrows in the storehouse and quivers at home"): the base's arrows
  (3.4), sampled each minute with the others and saved by name (no format change). `Logistics.measure` gains the
  campaign data it needs to find the members at home.
- Its shortage line: "arrows are running low (N, about D days at this rate)", with "- the blacksmith fletches, the
  trader buys" added by the tasks that make those true (T9, T11). It fires below 128 (about half the quivers of a full
  ranged garrison) and recovers from 192, with hysteresis like the wood line's. As built (section 13, finding 4): each
  clause says what that member can do with what the base has. "the blacksmith fletches" only with feathers and flint
  (or gravel to dig flint from) stored, else which of them it has none of; "the trader buys" only with a trading
  village known within its 320-block range and something to pay with (emeralds, goods to sell above what the base
  keeps, or a trip already under way), else "the trader knows no village to buy from" or "the trader has nothing to pay
  with".
- The station's logistics report shows it.
- The dump gives each NPC `arrows` (backpack count) and `kitArrow`, in place of `ammo`, and each faction its
  `arrowStats`.
- `sim.py` prints an `arrows` line per base: store, carried by members, fired, picked up, crafted, bought, ran dry.

### 6.11 Save format

| What | Key | Old save |
|---|---|---|
| A hero's kit arrow | `FcAmmo` (written only for a kit arrow) | a non-kit `FcAmmo` moves into the backpack at load, after the backpack is read from the same tag, so loading a tag twice still gives one arrow; if the backpack is full it is dropped at the NPC's feet on its first tick, not in the load (HANDOFF 5: no drop while an entity joins with its chunk) |
| The one-time grant | `BaseState` `arrowsGranted` (boolean), `arrowsOwed` (int) | absent means false and 0: granted once (4.3) |
| The pen's pair for an older save | `BaseState` `chickensGranted` (boolean) | absent means false: a pen with no chicken gets 2 once (5.3) |
| Operator counters | `FactionState` `arrowStats` (int[5]: fired, picked up, crafted, bought, ran dry) | absent means zeros. No AI reads it. |
| Raid stop | `GuardJob` state `RAID_STOCK` (enum name, appended) | never present |
| Arrows seen at the storehouse | `GuardJob` `arrowsSeen` (int, -1 unknown) | absent means unknown: the next visit counts, and a low quiver may make one trip to find out (`restockNow`) |
| Trader budget | `TraderJob` `arrowBudget` | absent means 0 (next plan sets it) |
| Arrow ledger | `BaseState.ledgers["ARROWS"]` | absent means a new ledger |

`CampaignData.FORMAT` is unchanged.

### 6.12 Performance

- The touch scan is one entity query over a box of about 3 × 2 × 3 per NPC every 10 ticks. That is the cost of today's
  guard loot scan, now for about 100 NPCs: well under 0.05 ms a tick.
- The sweep runs one 12-block query, a line of sight per arrow found and a few paths, for a soldier just after a fight.
- The ledger adds one storage count per base per minute.
- Arrow entities in the world: no more than today. NPC shots already lay 60 s in the ground; pickups remove some sooner.

### 6.13 Left out

- Multishot's three bolts (6.2 would weigh it; a balance change). **Note of 2026-12-03:** the owner said yes to ranged
  parity on 2026-12-02 ("yes to all", `vanilla_coverage.md` section 6, Q2): an NPC's arrows fly at a player's speed and
  range, and Multishot fires 3 bolts. It lands with the TNT expert (wave 2B), so this round's rules (one bolt; shots
  within 16 blocks for a bow and 20 for a crossbow; speeds 1.6 and 2.2) stand until then. Section 13 says what it must
  settle about the 48-block target search.
- Fireworks in crossbows (a crossbow that holds one is blocked until its load goes: section 13, finding 2).
- Shooting special arrows only at hard targets.
- A fletcher role (5.5).
- Endermen dodging arrows: the arrows still land and can be swept.

## 7. Config keys and PROPOSED constants (for BALANCE.md)

| Name | Value | Kind | Why |
|---|---|---|---|
| `campaign.starterArrows` | 512 (0-4096) | config | "a large amount" (4.3): 2 full refills of a full ranged garrison, about 1.2-1.5 weeks of the live war |
| `war.quiverArrows` | 48 (8-64) | config | 100 s of continuous fire; one slot |
| `war.raidQuiverArrows` | 64 (16-128) | config | a full stack; no restock away |
| `war.arrowReserve` | 64 (0-512) | config | raiders leave this for the home archers |
| `war.arrowTarget` | 256 (0-2048) | config | the blacksmith fletches and the trader buys while the base's arrows (store + quivers at home) are below it; half the starting stock. The rule uses max(`arrowTarget`, ranged cap × `quiverArrows` + 1), the ranged cap being `round(rangedShare × 12)` (5), so a config cannot stall the ranged hire (6.3). Built in T9 (`Logistics.arrowTarget()`); the 12 is `FactionDirector.MAX_SOLDIERS` |
| `ArrowRules.RESTOCK_AT` | 16 | constant | under a third of a quiver: fetch more now, not at the next visit (only if the storehouse had arrows when last seen) |
| `ArrowRules.RESUPPLY_RANGE` | 32 blocks | constant | a mid-fight run to the storehouse only when it is close |
| `ArrowRules.RESUPPLY_CLEAR` | 4 blocks | constant | no run while an enemy is this close |
| `ResupplyGoal.MAX_TICKS` | 600 | constant | added in T7: a run that has not reached the stand by then is given up (32 blocks take well under 200 ticks) |
| `ResupplyGoal.RETRY_TICKS` | 200 | constant | added in T7: after a run it gave up, or one that found no way to the stand, no other run for this long |
| `ResupplyGoal.SPEED`, `REACH` | 1.25, 2.0 blocks | constant | added in T7: the `WithdrawGoal`'s pace, and the job's storehouse reach |
| `ArrowRules.SWEEP_RADIUS` | 12 blocks | constant | where most misses land around a fighter at range 16 |
| `ArrowRules.SWEEP_TICKS` | 600 | constant | a sweep is short; arrows despawn 1200 ticks after landing |
| `ArrowRules.SWEEP_WINDOW` | 1200 | constant | after the last shot or blow; vanilla's arrow lifetime in the ground |
| `ArrowRules.SWEEP_CLEAR` | 24 blocks | constant | no sweep with an enemy in sight nearer than this: `Pursuit.WATCH`, compared as `Pursuit` does |
| `GuardJob.SWEEP_LOOK_TICKS` | 10 | constant | added in T6: how often a soldier that may sweep looks for an arrow to fetch (an entity query and sight lines) |
| `GuardJob.SWEEP_REACH` | 1.0 block | constant | added in T6: how close it walks to an arrow, well inside its touch box (about 1.3 blocks out) |
| `GuardJob.SWEEP_ARROW_TICKS` | 200 | constant | added in T6: it gives up on an arrow it has walked toward this long (stuck out of reach) |
| `GuardJob.SWEEP_ARRIVED_TICKS` | 20 | constant | added in T6: ... or that is still there this long after it arrived beside it (two touch checks) |
| `ArrowRules.ARROW_ORDER_MAX` | 16 crafts | constant | at most 64 arrows a blacksmith plan, so tools never wait long |
| `ArrowRules.ARROWS_PER_CRAFT` | 4 | constant | vanilla's recipe (`Crafting.ARROWS`) |
| `ArrowRules.FLINT_SESSION` | 16 gravel | constant | about 1.5 minutes with a stone shovel |
| `BlacksmithJob.FLINT_PLACE_TICKS` | 4 | constant | added in T9: the wait before it places the next gravel block on the cleared spot, vanilla's delay between two uses of the right mouse button |
| `BlacksmithJob.FLINT_STALL_TICKS` | 1200 | constant | added in T9: a flint session with no progress at the stand this long (a mob on the spot) ends |
| `BlacksmithJob.FLINT_RETRY_TICKS` | 2400 | constant | added in T9: after a session that found no free floor beside the stand, or stalled, none for this long (it would walk between the storehouse and the workshop) |
| `FactionDirector.MAX_SOLDIERS` | 12 | constant | added in T9: the director's soldier cap (a literal before), which the target's ranged cap reads |
| `ArrowRules.TRADE_BUY_MAX` | 128 a trip | constant | 8 emeralds at the novice price |
| `ArrowRules.rangedHireOk` | `quiverArrows` + `RECRUIT_BILL` (1) | rule | hire a ranged soldier only when the storehouse can fill its quiver after its bill |
| `AnimalCarerJob.CHICKEN_CAP` | 16 | constant | chickens are the feather source (5.3); 12 gives the full 8 culls a day only with a prompt butcher, 16 keeps it through half a day of delay (the night) |
| starting chickens | 2 | constant | a breeding pair in the starting pen, and once in an older save's pen with none |
| `ArrowRules.SHORTAGE_BELOW`, `SHORTAGE_RECOVERED` | base's arrows below 128, recovered from 192 | constant | about half a full ranged garrison's quivers; hysteresis as for wood. While it is on, the blacksmith fletches ahead of swords. |

## 8. Proposed README and BALANCE text

**README** (replaces "Archers hold one arrow that is never used up (tipped/spectral effects apply to every shot, and
shots cannot be picked up)." in the gear paragraph):

> Archers and crossbowmen **use arrows up like a player**: each shot takes one arrow from the backpack (a crossbow loads
> one as its charge completes), Infinity spares plain arrows as in vanilla, and an NPC with none cannot shoot. They carry
> 48 (64 on a raid), restock at the storehouse, run back for more during a fight at home, and otherwise draw a spare
> sword or axe. They never shoot an arrow that would help its target (a beneficial tipped arrow, or Harming at the
> undead). Their shots can be picked up by anyone, as a player's can, and every faction member picks up arrows it walks
> over; soldiers collect the arrows they can see round them after a fight. Each starting storehouse holds **512
> arrows** (`campaign.starterArrows`). After that, the blacksmith crafts arrows (flint dug out of the miners' gravel,
> feathers from the pen's chickens, sticks) and the trader buys them from fletcher villagers. Bow heroes keep their
> bound kit arrow.

**BALANCE**, section "Soldiers", replaces "Both use the one equipped arrow that is never used up." with "Both draw
arrows from the backpack, one per shot (section Arrows)". Recruitment's line keeps "Archers also take 1 arrow ...". The
hero kit line becomes "Bow and crossbow heroes, and a dormant hero with a ranged role, carry the one never-used-up kit
arrow; their shots cannot be picked up". Plus a new section:

> ## Arrows (config `campaign.starterArrows`, `war.*`; `logic/combat/ArrowRules`, `npc/Quiver`) — 2026-11-25
> * Starting stock 512 per starting settlement (8 stacks, WEAPONS chests); older saves get it once, what does not fit
>   owed and delivered as room is made.
> * One arrow a shot (`EnchantmentHelper.processAmmoUse`: Infinity spares plain arrows); special arrows (spectral, tipped
>   with only harmful or neutral effects) first, but no Harming arrow at the undead; tipped arrows with a beneficial
>   effect are never shot or taken.
> * Quiver 48 at home, 64 on a raid; restock at every storehouse visit and below 16 (if the storehouse had arrows when
>   last seen); raiders leave 64 in the stock.
> * Out of arrows: back to the storehouse within 32 blocks (at home, no enemy within 4), else the sidearm, else bare
>   hands; a raider with neither leaves the raid.
> * Pickup: shots `ALLOWED` (free shots `CREATIVE_ONLY`); NPCs pick up as a player does (box +1.0/+0.5/+1.0, in the
>   ground, not shaking); soldiers sweep the arrows they see within 12 blocks for up to 600 ticks within 1200 ticks of
>   their last shot, no enemy in sight within 24.
> * The base's arrows = storehouse + quivers of members at home; target 256 (always above 5 quivers); shortage below 128
>   (recovered from 192).
> * Resupply: blacksmith fletches below the target (at most 16 crafts a plan; ahead of swords during a shortage) and digs
>   flint from gravel (vanilla 10%/14%/25%/100%); pen chickens cap 16, a starting pair (older saves' pens get one once), always
>   lured back; trader buys up to 128 a trip below
>   the target and keeps flint and feathers meanwhile.
> * Council: in its own party a dry archer counts its sidearm's tier (`partyPower`, the stock above the reserve shared
>   out in pick order); what scouts see (`power`) is unchanged; a ranged recruit needs 49 arrows in the storehouse.

`docs/factionclash-common.toml` is regenerated with the new keys. The download jar and README line 13 are **not** touched
in this phase (the owner deferred the jar until heroes are playable).

## 9. Tests

### 9.1 Unit tests (`src/test/java/com/factionclash/logic/combat/ArrowRulesTest`)

- `take`: tops up to the target; never below the reserve on a raid; home takes to 0; nothing when full; a stock smaller
  than the need gives what is above the reserve.
- `quiverTarget`: 48 at home, 64 raiding, 1 plain with Infinity.
- `restockNow`: below 16 at home with no target only; not while fighting; not away; not when the stock last seen was 0;
  once when it is unknown (-1); never with a full quiver smaller than 16 (8, or Infinity's 1).
- `kind`: plain, spectral, Slowness and Poison are `SPECIAL`, Healing and a mixed Strength + Poison are `NEVER`, an empty
  tipped arrow is `PLAIN`; draw order is special before plain.
- `usable`: Harming is not usable against an undead target and is against a living one; against the undead a plain
  arrow comes before Poison; only Harming left against a zombie means none usable.
- `arrowCrafts`: limited by each input and by 16; zero at or above target.
- `effectiveTarget`: max(`arrowTarget`, ranged cap × quiver + 1); with `quiverArrows` 64 and `arrowTarget` 256 it is 321.
- `tradeBudget`: (target − seen) capped at 128; zero above target.
- `rangedHireOk`: at 49, not at 48.
- `sweepSafe`: false with an enemy in sight within 24, while raiding, outside the walls at night, or past the
  1200-tick window. (The sight rule is tested here: in a GameTest a soldier targets any monster it sees within its
  follow range of 48, and its job, where the sweep runs, is paused while it has a target. As built in T6 the GameTest
  covers it too: a zombified piglin with no AI is an enemy in sight that a soldier does not take as its target.)
- `spareSidearms`: swords and axes stored less melee soldiers at home without one; the blacksmith's sidearm count and
  the archers' takes agree (N archers without one, no spare: N made, N taken).
- `partyShares` and `effectiveTier` (for `partyPower`): two archers and a stock 36 above the reserve: the first gets 36,
  the second 0; bow with 16+, sidearm, fists.
- `shortage`: on below 128, stays on until 192.
- `spent`: raider with no arrow and no sidearm.

### 9.2 GameTests (`gametest/ArrowGameTests`, each job-running test in its own `batch = "arrows_..."`, bases through `GameTestBases.register`)

Platforms are about 29 blocks apart and never cleared, and an arrow flies farther than that. So every test that shoots
puts a backstop (a 3-high wall of blocks) behind its target, and every test counts only the arrow entities it made or
its shooter fired (by UUID or owner), never all arrows in a box.

| Test | Shows |
|---|---|
| `anArcherWithNoArrowsDoesNotShoot` | a bow archer with an empty backpack and a zombie in range: no arrow entity in 200 ticks, it fights in melee |
| `aBowShotUsesOneArrow` | 5 arrows: after the first shot 4 remain and one `ALLOWED` arrow flies; after three, 2 |
| `aCrossbowLoadsOneArrow` | the same for a crossbowman; a crossbow stored charged fires its load first and takes none |
| `infinitySparesPlainArrowsOnly` | Infinity bow, 1 plain arrow: several shots, still 1, shots `CREATIVE_ONLY`; with a Slowness arrow, it is used up |
| `arrowsThatWouldHelpTheTargetAreNotShot` | a backpack with only a Healing tipped arrow: no shot, and the storehouse's Healing arrows are not taken; Harming and plain arrows: at a zombie the plain ones go, at an enemy soldier the Harming ones first |
| `aPlayerPicksUpAnNpcArrow` | an NPC's arrow in the ground: `arrow.playerTouch(fakePlayer)` (a survival `FakePlayer`, as `HeroControlGameTests` makes them; a fake player is not ticked) puts it in the player's inventory |
| `anNpcPicksUpAPlayersArrowButNotASkeletons` | a worker walking over a player's arrow takes it; a skeleton's (`DISALLOWED`) and an Infinity shot stay |
| `anArcherRestocksFromTheStorehouse` | storehouse 100, archer 2: it leaves with 48, the storehouse holds 54; below 16 it goes at once; with the storehouse emptied it goes once, finds none and waits for its regular visit (no second trip within 400 ticks) |
| `aRaiderTakesAFullQuiverButLeavesTheReserve` | storehouse 100, two drafted archers: they take 36 between them and 64 stay; both then march |
| `aStartingBaseHasItsArrows` | a granted test settlement holds `starterArrows`; a second grant adds none; an old-save base (`starterGranted` true, no flag) gets them once at the director pass; with its chests all but full it gets what fits and the rest after room is made |
| `anOldSavesArrowMovesToTheBackpack` | an NPC loaded with `FcAmmo` has 1 arrow in its backpack and none in the slot, also when the tag is loaded twice; with a full backpack the arrow lies at its feet after its first tick |
| `anArcherOutOfArrowsRunsToTheStorehouse` | at home, empty, a target, storehouse 20 blocks away with arrows: it fetches 48 and shoots again |
| `anArcherDrawsItsSidearm` | empty, a stone sword in the backpack, a zombie: the sword is in its hand within 20 ticks and it fights with it; given arrows and the zombie dead, the bow is back in hand; the sword survives an unload |
| `aSpentRaiderLeavesTheRaid` | a raider with no arrow and no sidearm, its fight over, goes `RAID_RETURN` |
| `soldiersSweepTheirArrowsAfterAFight` | arrows in the ground 8 blocks off inside the walls, in sight: a soldier that shot within the last 1200 ticks picks them up within 600; a soldier that never fought does not walk to them (400 ticks); an arrow behind a wall is left |
| `theBlacksmithFletches` | storehouse 10 arrows, 4 flint, 4 feathers, sticks: the plan holds "arrows for the archers" for 4 (read as the existing blacksmith test reads `planOrders`), then 16 more arrows in storage (as built in T9, batch `arrows_fletch`, also: the shortage line's clause only with a blacksmith; 2 flint give 2 crafts; the base's arrows at the target with a quiver at home give none, one under gives 1; the order after swords, and ahead of them while the shortage is on; the sidearm order by the spare swords; one gather takes both orders' sticks; `arrowStats.crafted` 16; 11.1) |
| `theBlacksmithDigsFlintFromGravel` | 4 gravel, a Fortune III shovel stored (100% flint, deterministic): 4 flint, no gravel left at the spot (as built in T9, batch `arrows_flint`: 6 gravel, 5 feathers and 1 flint stored and a gravel block left at the spot; it takes 4 gravel and the Fortune shovel, digs the left block first, and 6 flint, 2 gravel and the shovel end in the storehouse; first the shovel's choice: never Silk Touch, the most Fortune, a builder at home with none served first; 11.1) |
| `theTraderBuysArrowsFromAFletcher` | at `tradeOnce` level, as the existing trader test: a fletcher villager with the arrow offer and the trader with emeralds and a saved budget of 32: it buys 32 and then stops; with the storehouse filled above target after the budget was set, it still buys up to its budget (it does not look home); above target its plan sets no budget and packs feathers; below target it packs none (as built in T11, batch `arrows_trade`, through the trader's own `packForTrip` and `tradeWith`; also: the shortage line's clause, an archer's quiver at home in the count, spectral and tipped offers left, `arrowStats.bought`, the bought arrows left in the storehouse at the next packing, the store emptied after a budget of 0, the cap of 128 and a budget of 20 buying two offers; 11.1) |
| `theStartingPenHasChickensAndTheButcherCullsThem` | `BaseBuilder.spawnAnimals` (made public, as built: the GameTests are in another package) at a pen marker on the platform gives 2 chickens; a test base flagged as an older save (`starterGranted`, no `chickensGranted`) with an empty pen gets 2 at the director pass, and none at the next; a pen of 13 adult chickens (as built: 10 gave only 6 culls, P(no feather) 3^-6, about 1.4e-3): the butcher culls down to 4; feathers in its cargo (9 culls, P(no feather) 3^-9, about 5e-5) |
| `aDryArcherCountsItsSidearm` | `partyPower()` of an archer with 0 arrows and an empty storehouse is its sidearm's, while `power()` (what a scout sees) is unchanged |
| `noRangedHireWithoutAQuiver` | storehouse 48 arrows and a bow: the need is melee "garrison growth"; with 49, "ranged support" |
| `aBowHerosKitArrowStaysAndCannotBePickedUp` | a bow hero from `HeroRegistry.fixtureDefinition(id, name, "bow", "")`: shots leave the kit arrow, each shot `CREATIVE_ONLY` |

Existing GameTests that change (section 1's list):

- T3 moves the 6 `setAmmo` calls on ordinary archers (`FCGameTests` 319, 511, 537, 595; `CombatReachGameTests` 104;
  `HeroRaidGameTests` 304) to a helper `GameTestBases.quiver(npc, n)` that puts n arrows in the backpack, and rewrites
  `saveReloadKeepsIdentityWithoutStacking` to find the spectral arrow in the backpack after its double load.
  `oneArrowIsNeverConsumed` and `crossbowmanChargesAndFires` read the backpack: still 5 after 5 shots in T3, where shots
  are free.
- T4 replaces `oneArrowIsNeverConsumed` (the spec's acceptance 9, now superseded by the owner's request) with
  `aBowShotUsesOneArrow`, and `crossbowmanChargesAndFires` asserts one arrow used per bolt.
- `EliminationGameTests` 673/692 (a hero's plain arrow in the slot drops at its death), `HeroDefinitionGameTests` 460
  and `HeroGameTests` 226 (kit arrows) stay as they are.

### 9.3 Sabotage targets (each must fail its test)

| Sabotage | Caught by |
|---|---|
| the shot does not shrink the stack | `aBowShotUsesOneArrow` |
| shots stay `DISALLOWED` | `aPlayerPicksUpAnNpcArrow` |
| Infinity ignored (every shot costs) | `infinitySparesPlainArrowsOnly` |
| `NEVER` arrows treated as special | `arrowsThatWouldHelpTheTargetAreNotShot` |
| Harming arrows shot at the undead | `arrowsThatWouldHelpTheTargetAreNotShot` |
| NPC touch ignores `pickup` | `anNpcPicksUpAPlayersArrowButNotASkeletons` |
| keep rule keyed per item (arrows deposited) | `anArcherRestocksFromTheStorehouse` |
| the below-16 trip ignores the stock last seen (loops on an empty storehouse) | `anArcherRestocksFromTheStorehouse` |
| reserve ignored | `aRaiderTakesAFullQuiverButLeavesTheReserve` |
| starter grant skipped for old saves, or its overflow dropped | `aStartingBaseHasItsArrows` |
| `FcAmmo` dropped at load, or added twice on a double load | `anOldSavesArrowMovesToTheBackpack` |
| the sidearm swap left to the job (paused in the fight) | `anArcherDrawsItsSidearm` (as built in T7, at the bow's return: the job still runs one tick as a fight begins, which draws the sword) |
| the sweep ignores its 1200-tick window | `soldiersSweepTheirArrowsAfterAFight` |
| the sweep fetches arrows it cannot see | `soldiersSweepTheirArrowsAfterAFight` |
| the sweep ignores enemies in sight | `ArrowRulesTest.sweepSafe`, and since T6 `soldiersSweepTheirArrowsAfterAFight` |
| the trader reads the storehouse at the village | `theTraderBuysArrowsFromAFletcher` (the storehouse is filled after its budget is set; as built in T11 it got 0 arrows, not 32) |
| two archers counted on the same stock | `ArrowRulesTest.partySharesNeverCountTheSameArrowsTwice` |
| the hero kit arrow consumed | `aBowHerosKitArrowStaysAndCannotBePickedUp` |

### 9.4 Live acceptance (dedicated server, `docs/HANDOFF.md` 4)

Run a fresh 7-day campaign (seed 20261107, `fc start 256`, Natsuho with Ember and Hinae with Stoneguard), followed by
`tools/rolltrack.py` and `sim.py`'s new `arrows` line each day. Then an older save loaded with the new jar for one day.

Measure, per faction per day:

- arrows in the storehouse (the ledger) and carried;
- fired, picked up, crafted, bought (`arrowStats`);
- archers that ran dry;
- archer-minutes of fire, which is fired / 29;
- shots per settlement fight and per lair fight (from `war.log`'s launch and end times).

Pass:

1. Day 0: every starting storehouse holds 512. The old save gains 512 once (owed arrows delivered within a day), and
   its archers' single arrows are in their backpacks.
2. No archer holds a bow in a fight with arrows in its storehouse within 32 blocks for more than 600 ticks (`rolltrack`
   positions plus status "Low on arrows" / "Out of arrows").
3. The flows add up for each base within the arrows lost at deaths:
   Δ(store + carried) ≈ crafted + bought + picked up + looted + skeleton drops − fired.
4. Resupply works: a base with chickens crafts arrows by day 4 once below target, and a trader buys arrows wherever its
   village has a fletcher with the offer.
5. War rate and outcomes are compared with the knowledge campaigns (launches by day 5, and the 2-of-15 settlement raid
   baseline), and reported to the owner; no pass mark (the war balance is `no_mercy.md` NM-T9's to measure).
6. Tick time within 0.5 ms of the knowledge campaigns' 5.8-8.8 ms.
7. The measured fight costs replace section 4.2's estimates. All thresholds use the base's arrows (storehouse plus
   quivers at home, 3.4), so filling quivers counts as no use. If any base's arrows fall below the target before day
   3, or none is below 400 by day 7, `starterArrows` is reconsidered with the owner.
8. The blacksmith's tool orders keep up while it fletches (no worker waits for a tool more than a day longer than in the
   knowledge campaigns); if not, the fletcher role (5.5) is proposed to the owner.

## 10. Questions for the owner

1. **Is 512 arrows (8 stacks) "a large amount"?** By the estimate it covers about 1.2 to 1.5 weeks of the live
   campaigns' war, or 2 full refills of a full ranged garrison, before resupply is needed. Recommended default:
   **512**, set by `campaign.starterArrows`, revisited with the live counts.
2. **Do bow and crossbow heroes count as "archers"?** No shipped hero uses a bow; 28 are planned. Recommended default:
   **no, for now**: a hero keeps its bound kit arrow, never used up, because its kit is its abilities (its shots cannot
   be picked up, so it is no source of arrows); this is settled again with the first bow hero's design.
3. **An off switch back to the old rule?** A config `war.arrowsUsedUp = false` would restore the spec's single arrow
   that is never used up, as `survival.toolWear` and `survival.hunger` restore theirs, but while off it is a rule only
   NPCs get, against equal treatment. Recommended default: **no switch** (the tasks are built without one; the
   knowledge campaigns' logs are the comparison baseline).

**The owner's answers (2026-11-26): all three recommendations accepted.** (1) Yes: 512 starting arrows, set by
`campaign.starterArrows`. (2) Bow and crossbow heroes keep their bound kit arrow, never used up, and their shots cannot
be picked up. (3) No off switch: arrows are always used up.

## 11. Tasks

The owner's sentence comes first: stock, carry and restock land before any shot costs an arrow. Each task builds green
with its own tests and the full suites, updates the BALANCE/README lines of what it adds, and regenerates
`docs/factionclash-common.toml` when it adds a key. No task rebuilds the download jar or touches README line 13.

| Task | Size | What | Tests |
|---|---|---|---|
| T1 | M | Pure rules `logic/combat/ArrowRules`: `take`, `quiverTarget`, `restockNow` (with the stock last seen), `kind` (from effect categories), `usable` (Harming at the undead), `arrowCrafts`, `effectiveTarget`, `tradeBudget`, `rangedHireOk`, `sweepSafe`, `spareSidearms`, `partyShares`, `effectiveTier`, `spent`, `shortage`, the constants of 7. No behaviour change. | `ArrowRulesTest` (9.1) |
| T2 | M | Starting stock: `campaign.starterArrows` (512) replaces the 4 starter arrows; `grantStarterSupplies` sets `BaseState.arrowsGranted` and owes what did not fit; the old-save grant on the director's pass (settlements standing only) with `arrowsOwed` delivered as room is made; `Logistics.Resource.ARROWS` on the base's arrows (store + backpacks of members at home) with its shortage line (without the resupply clause); dump `arrowStats` (zeros yet) and `sim.py`'s `arrows` line. Archers unchanged. | `aStartingBaseHasItsArrows` (no second grant, the overflow owed and delivered) |
| T3 | L | Carry and restock, with shots still free and `DISALLOWED`. `npc/Quiver` over the backpack with the **read side switched over**: `armed()`, `ranged()` and `performRangedAttack` read `Quiver.has(npc, target)` and draw a free copy (no shrink), so archers keep shooting, never a `NEVER` arrow nor Harming at the undead; `FcAmmo` migration at NPC load (idempotent, overflow dropped on the first tick), with the slot kept for kit arrows only; `GuardJob.keep` with a shared arrow key; top-up at `STORAGE` and at `RAID_RETURN`'s stop; the below-16 trip with the stock last seen; `RAID_STOCK` with the reserve (in `run`'s raid-state list; a called-off raid goes to `STORAGE`); replace the arrow block of `Job.upgradeEquipment` (with `NEVER` arrows left alone); `Recruitment`, `NpcInspector` (a stack goes into the backpack), `fc admin spawn` (a 48 quiver) and the dump (`arrows`, `kitArrow`) on the backpack; `GameTestBases.quiver` and the existing tests of 9.2 moved to it. | `anArcherWithNoArrowsDoesNotShoot` (no arrow in the backpack, no shot), `anArcherRestocksFromTheStorehouse`, `aRaiderTakesAFullQuiverButLeavesTheReserve`, `anOldSavesArrowMovesToTheBackpack`, the rewritten `saveReloadKeepsIdentityWithoutStacking`, the whole existing suite green |
| T4 | M | Consumption: the shrink. `Quiver.draw` costs `processAmmoUse` (Infinity), the crossbow's load and a stored charge, the draw order (special first, `usable` against the target); shots `ALLOWED` (free shots `CREATIVE_ONLY`); a hero's kit shots `CREATIVE_ONLY` (dormant heroes keep their kit arrow); `arrowStats.fired` and `ranDry`; `oneArrowIsNeverConsumed` replaced, `crossbowmanChargesAndFires` asserts one arrow a bolt. | `aBowShotUsesOneArrow`, `aCrossbowLoadsOneArrow`, `infinitySparesPlainArrowsOnly`, `arrowsThatWouldHelpTheTargetAreNotShot`, `aBowHerosKitArrowStaysAndCannotBePickedUp` |
| T5 | M | Pickup by touch: the access transformer for `AbstractArrow.inGround` (the cfg file and its `neoforge.mods.toml` entry); every faction NPC picks up as a player does, every 10 ticks, from `FactionNpc.aiStep`; `arrowStats.pickedUp`. | `aPlayerPicksUpAnNpcArrow`, `anNpcPicksUpAPlayersArrowButNotASkeletons` |
| T6 | M | The post-fight sweep in `GuardJob` patrol (12 blocks, arrows in sight only, 600 ticks, the 1200-tick window, safety, night inside the walls). | `soldiersSweepTheirArrowsAfterAFight` (inside the window, past it, an arrow behind a wall) |
| T7 | M | Out of arrows: `ResupplyGoal` (priority 2, 32 blocks, the stock last seen, no enemy within 4); sidearms (taken by `spareSidearms`, kept by `GuardJob.keep`, swapped by `Quiver.armForFight` from the NPC's tick, `usesOtherTool` while dry, the bow back); a spent raider leaves the raid. | `anArcherOutOfArrowsRunsToTheStorehouse`, `anArcherDrawsItsSidearm` (also: the sidearm survives an unload), `aSpentRaiderLeavesTheRaid` |
| T8 | S | Council and director: a new `partyPower()` by `partyShares` and `effectiveTier` for the party's sum and the pick order (archers short of 16 last). `power()`, `BaseWatch.look` and `soldierPower` stay as they are. The ranged hire needs 49 in store. | `aDryArcherCountsItsSidearm`, `noRangedHireWithoutAQuiver` |
| T9 | M | The blacksmith: the arrow order on the base's arrows against `effectiveTarget` (ahead of swords while the `ARROWS` shortage is on), flint from gravel at its spot with a stored shovel, the sidearm order by `spareSidearms`; the shortage line's "the blacksmith fletches"; `arrowStats.crafted`. | `theBlacksmithFletches`, `theBlacksmithDigsFlintFromGravel` |
| T10 | S | Feathers: 2 chickens in the starting pen and once in an older save's pen with none (`chickensGranted`, director pass); chickens always lured back; `CHICKEN_CAP` 16. | `theStartingPenHasChickensAndTheButcherCullsThem` |
| T11 | M | The trader: `arrowBudget` fixed at home and saved; buying plain arrows from `ItemsForEmeralds` offers within it; flint and feathers kept while below target; the shortage line's "the trader buys"; `arrowStats.bought`. | `theTraderBuysArrowsFromAFletcher` |
| T12 | S | Docs: the README and BALANCE text of section 8 consolidated, the regenerated toml, `docs/HANDOFF.md` (history item 15, section 5 entry), `docs/ROADMAP.md` row "Archers use arrows up" with its Status. | doc review only |
| T13 | L | Live acceptance (9.4): the 7-day campaign plus the old-save day; fix what it finds, with a test that fails first; report the measured fight costs and the stock curve to the owner. | 9.4's pass list |

### 11.1 Built

**T1 (2026-12-02): the pure rules.** `logic/combat/ArrowRules` with `ArrowRulesTest` (16 tests, 9.1). Nothing calls it
yet, so no behaviour changed, and no config key was added: each key comes with the task that reads it, its default
and range are `ArrowRules.DEFAULT_*`, `MIN_*` and `MAX_*` (section 7). Where the build differs from the text above,
the text was corrected in place:

- `usable(kind, harming, poison, undeadTarget)` became two rules (2.1): `drawOrder(kind, harming, poisonOnly,
  undeadTarget)` gives the draw order (special 0, plain 1, a Poison-only arrow at the undead 2, `NOT_SHOT` for a
  `NEVER` arrow and for Harming at the undead), and `usable(kind, harming, undeadTarget)` says whether it is shot at
  all. One undead flag serves both vanilla rules: `inverted_healing_and_harm` and `ignores_poison_and_regen` are both
  `#undead` in 1.21.1.
- `restockNow(carried, target, atHome, hasTarget, lastSeen)` (3.2) takes the quiver target: the trip is below
  min(16, target). Found while building: `war.quiverArrows` goes down to 8 and an Infinity bow's target is 1, and with
  a flat 16 a full quiver of either would read as low and walk to the storehouse at every patrol tick. `lastSeen` -1
  (not looked since its job started) allows one trip, which then records what it saw.
- Helpers the 9.1 tests need: `rangedCap(rangedShare, maxSoldiers)` (the 5 that `effectiveTarget` reads; the
  director's 12 is passed in), `takesSidearm` and `sidearmOrder` (the archer's and the blacksmith's sides of
  `spareSidearms`), `armedForParty` (6.2's line of 16, shared by `effectiveTier` and the pick order).
- `partyShares(carried[], stored, reserve, raidQuiver)` gives each ranged pick, in order, what `take` would give it at
  its stock stop from what the picks before it left; a negative `carried` marks a pick that is not ranged.
- `effectiveTier` answers on `ToolKind.tierOf`'s scale (-1 with no sidearm), so `power()`'s `max(0, tier)` counts that
  as fists.
- `sweepSafe(sinceFight, nearestSeenEnemy, raiding, night, insideWalls)`: an enemy in sight blocks the sweep when it
  is nearer than 24 (`Pursuit.WATCH`, compared as `Pursuit` does); the window is under 1200 ticks (vanilla discards an
  arrow that has lain 1200 ticks); a soldier that never fought (negative) does not sweep.

Sabotaged, each failing its own test: 9.3's two T1 rows (the sweep ignoring enemies in sight; two archers counted on
the same stock), plus Harming shot at the undead, the stock last seen ignored, the reserve ignored, and the flat 16 of
the restock trip.

**T2 (2026-12-02): the starting stock and the base's arrows.** Archers are unchanged (their one arrow in its own slot,
never used up). Built as 4.3, 6.10 and 6.11 say, with these details and differences (the code is the truth):

- `campaign.starterArrows` (512, 0-4096) replaces the 4 starter arrows. `BaseBuilder.grantStarterSupplies` puts them in
  after the other supplies, a stack of 64 at a time (`FactionStorage.insert` places a stack whole in an empty slot,
  and a chest slot holds one stack: 512 in one go would have been cut down to 64), so they land in the WEAPONS chests
  first, then the general ones, then any. It sets `arrowsGranted` and owes in `arrowsOwed` what did not fit; the other
  supplies are still logged and lost when they do not fit.
- The director's pass calls `BaseBuilder.starterArrows` for each settlement, before the logistics sample: a
  settlement with `starterGranted` and no `arrowsGranted` (an older save) is granted `starterArrows` once, and any
  debt is delivered, stack by stack, until a stack does not fit whole. The step guards itself (a settlement, not
  destroyed, its starter supplies granted), so a lair, a ruin and a base whose starter supplies were never granted (a
  base founded later) get none.
- `Logistics.Resource.ARROWS` ("Arrows", "arrows in the storehouse and quivers at home") is
  `Logistics.storedArrows` plus `Logistics.carriedArrowsAtHome`: the backpacks of the base's members that
  `FactionDirector.seenAtHome` sees, never a member the roll call has away and never a soldier's own arrow slot (a
  hero's kit arrow lives there; it is no stock). `Logistics.measure` takes the campaign data in a new overload; the
  old one reads it from the server. In T2 every arrow item counted (one predicate, `Logistics.isArrow`, for the
  store, the backpacks and the dump), a tipped arrow with a beneficial effect included; **T3 narrowed it** to the
  arrows a soldier would shoot (`Quiver.shootable`, below), so a Healing arrow in store never holds back the
  blacksmith.
- The shortage line reads `ArrowRules.shortage` (on below 128, off from 192) and says "arrows are running low (N in
  the storehouse and quivers at home, TREND)", TREND being the ledger's forecast as for food ("-40/day, gone in about
  3.2 days"); it ends with "arrow stock recovered". The resupply clause comes with T9 and T11.
- `FactionState.arrowStats` (int[5], `FactionState.ArrowStat`: fired, picked up, crafted, bought, ran dry) is saved
  and loaded (absent: zeros) and stays at zero until the tasks that count it.
- The dump (`/fc admin dump`) gives each faction `arrowStats` (`fired`, `pickedUp`, `crafted`, `bought`, `ranDry`) and,
  an addition, each settlement `arrows` (`store`, `carried`, `granted`, `owed`); the per-NPC `arrows` and `kitArrow`
  come with T3. `tools/sim.py` prints an `arrows` line under each settlement (store, carried, any owed, the faction's
  counters) and prints nothing for a dump from before.
- Tests: `ArrowGameTests.aStartingBaseHasItsArrows` (9.2: the new campaign's grant, exactly 512 in stacks of 64 and
  none added by the pass after it; an older save made by stripping the two keys from a saved tag, granted once on the
  pass, 192 in and 320 owed with 3 free slots, the debt kept across a save, nothing delivered or lost with no room,
  the rest delivered once room is made; a new campaign's grant into a full storehouse owing all 512; a lair and a ruin
  given none) and `theBasesArrowsAreTheStoreAndQuiversAtHome` (an addition: the ledger's count, the shortage's
  hysteresis at 191 and 192, the dump's fields, `arrowStats` across a save). Sabotaged, each failing its test: 9.3's T2
  row (the old-save grant skipped; the overflow dropped), plus the new campaign's grant leaving no flag (the pass then
  added a second 512), `arrowsOwed` not saved, the whole debt offered as one oversize stack, a member away counted,
  and the shortage without its hysteresis.
- Not covered by a GameTest: the one-line call in `FactionDirector.settlement` (the director does not run in the
  GameTest world, and switching the campaign on would run recruitment and raids on the test base). The live check's
  old-save day (9.4, T13) covers it.

**T3 (2026-12-02): carry and restock, with shots still free.** Archers and crossbowmen carry their arrows in the
backpack and shoot only while they have one they would shoot at their target. A shot is still a free copy (nothing
taken from the stack) and still `DISALLOWED`, until T4 and T5. Built as 2.1, 2.2 (the read side), 3.1, 3.2 and 6.11
say, with these details and differences (the code is the truth):

- `npc/Quiver` classes a stack by `ArrowRules.kind` from its `PotionContents` (a spectral arrow is special) and reads
  the backpack: `shootable` (an arrow item that is neither a hero's kit arrow nor `NEVER`), `count`, `has(npc, target)`
  (the kit arrow, or a backpack arrow whose `ArrowRules.drawOrder` at this target is not `NOT_SHOT`; with no target,
  any shootable arrow) and `draw(npc, weapon, target)`, which in T3 returns a copy of the first arrow by draw order and
  leaves the stack as it is. `NpcRangedAttackGoal.armed()`, `NpcMeleeAttackGoal.ranged()` and
  `FactionNpc.performRangedAttack` read it, so an archer with only Healing arrows, or with only Harming arrows facing a
  husk, does not shoot and fights in melee with its bow in hand, as an archer with no arrow did before.
- `Quiver.freePlain`: a weapon for which vanilla's `EnchantmentHelper.processAmmoUse` gives 0 for a plain arrow
  (Infinity). Its quiver is 1 plain arrow (`ArrowRules.quiverTarget`); it keeps any special arrows it holds besides,
  and takes only plain ones at the storehouse.
- The keep rule lives in `Job.keptPerSlot`, not in `GuardJob.keep`. A hook, `Job.quiverKeep()`, is 0 for every job;
  `GuardJob` returns its quiver target, which is 0 for a soldier that is not ranged or that holds a kit arrow. That
  many shootable arrows are kept across every arrow item together, special stacks first; arrows above it and any
  `NEVER` arrow are cargo. While it is drafted (until its march home) the quiver is the raid quiver.
- Top-up (`GuardJob.topUpQuiver`, by `ArrowRules.take`): at every `STORAGE` visit, after the unload, to the home quiver
  with no reserve; and at `RAID_RETURN`'s stop, after the unload (which leaves the raid quiver's extra arrows as
  cargo), to the home quiver. Special arrows are taken first, then plain, with `FactionStorage.extract` (never more
  than asked). `upgradeEquipment`'s arrow block is gone: arrows are not equipment.
- The stock last seen (`GuardJob.arrowsSeen`, saved, -1 when absent): after a visit, the arrows of the kinds it takes
  that the storehouse still holds. A visit that took none while it is still below the trip's line records 0 (also
  when it had no room, or the store held only kinds it does not take), so it never walks back and forth. The trip
  below 16 (`ArrowRules.restockNow`, at home by `RollCall.inHomeArea`, with no target) starts from `patrol`; its walk
  reads "Walking to the storehouse for arrows".
- `RAID_STOCK` (appended to the state enum): a drafted soldier that is ranged, holds no kit arrow and carries fewer
  than a raid quiver goes there first; any other raider goes straight to `RAID_TRAVEL`, as before. It tops up to
  `war.raidQuiverArrows`, never taking the stock below `war.arrowReserve`, then marches. `run` keeps it as a raid state,
  and a raid called off during it sends the soldier to `STORAGE`. It marches with what it has when it has not reached
  the stand 600 ticks after the stop began (`GuardJob.RAID_STOCK_TICKS`; not saved, so a reload starts the 600 again).
- The old one-arrow slot holds a hero's kit arrow only. `setAmmo` with a kit arrow sets it, with an empty stack clears
  it, and with any other arrow puts the arrow in the backpack (two GameTests still hand an NPC a plain arrow that way).
  At load, a non-kit `FcAmmo` goes into the backpack read from the same tag, so a second load gives one arrow, not
  two. With no room it waits in `FactionNpc.ammoOverflow`: it is dropped on the NPC's first tick (after the
  fallen-faction check, so a member that dies with its faction drops it with its death loot), and **written back as
  `FcAmmo` if the NPC is saved before that tick**, so it is never lost.
- Peripherals: a recruit's bill arrow must be shootable (a Healing arrow is not taken as the bill) and goes into its
  backpack; it fills its quiver at its first storehouse visit (the job starts in `STORAGE`). A member player's sneak +
  right-click with arrows hands the whole stack over, up to the room in the backpack; an arrow the archer would never
  shoot at an enemy is refused, with a message. `/fc admin spawn` gives a ranged NPC `war.quiverArrows` plain arrows.
  The dump gives each NPC `arrows` (its shootable backpack arrows) and `kitArrow` (whether it holds one) in place of
  `ammo`, and the inspector shows "kit arrow" and "arrows: N".
- Config: `war.quiverArrows` 48 (8-64), `war.raidQuiverArrows` 64 (16-128), `war.arrowReserve` 64 (0-512).
- Tests: `GameTestBases.quiver(npc, n)` (or a stack) puts arrows in the backpack, and the six `setAmmo` calls on
  ordinary archers use it. `saveReloadKeepsIdentityWithoutStacking` finds its spectral arrow in the backpack, once,
  after a double load; `oneArrowIsNeverConsumed` (5 Poison arrows) and `crossbowmanChargesAndFires` (5 plain) still
  count 5 after their shots; the T2 ledger test's slot arrow is a kit arrow. New in `ArrowGameTests`:
  `anArcherWithNoArrowsDoesNotShoot` (with an empty backpack, only Healing arrows, or only Harming arrows at a husk:
  no arrow of its own in 240 ticks and a husk struck in melee; plain arrows shoot; a mixed backpack draws plain at a
  husk and Harming at a living enemy, nothing used up), `anArcherRestocksFromTheStorehouse` (100 in store, 40
  spectral and 60 plain; the archer with 2 plain and 5 Healing leaves with 48, the 40 spectral first, its Healing
  arrows deposited, 54 left and seen; with 78 it keeps 48 across both kinds and deposits 30; below 16 it goes at once
  and comes back with 48; with the store emptied it goes once, records 0 and does not go again in 400 ticks),
  `aRaiderTakesAFullQuiverButLeavesTheReserve` (two archers with no arrow, drafted before their jobs ran: 36 between
  them, 64 left, both march and neither goes on patrol or to an ordinary visit first) and
  `anOldSavesArrowMovesToTheBackpack` (one arrow after a double load, not saved back under the slot's key; a kit arrow
  stays in the slot; with a full backpack the arrow is not dropped while the NPC joins the world, lies at its feet
  once after its first tick, and is written back if the NPC is saved before that tick).
- Sabotaged, each failing its test (9.3's rows that belong to T3, plus the rest of what T3 adds): `NEVER` arrows treated
  as special, Harming arrows drawn at the undead and `Quiver.has` accepting any arrow item (each fails
  `anArcherWithNoArrowsDoesNotShoot`; 9.3 names `arrowsThatWouldHelpTheTargetAreNotShot`, which comes with T4's
  shots); the keep rule keyed per item (78 kept, the spectral arrows and the plain ones each up to 48), the below-16
  trip ignoring the stock last seen (a second walk to the empty storehouse) and `Logistics.isArrow` counting every
  arrow item (also failing `theBasesArrowsAreTheStoreAndQuiversAtHome`), each failing
  `anArcherRestocksFromTheStorehouse`; the reserve ignored (64 and 36 taken) and the draft going straight to
  `RAID_TRAVEL` (nothing taken), each failing `aRaiderTakesAFullQuiverButLeavesTheReserve`; and, failing
  `anOldSavesArrowMovesToTheBackpack`, `FcAmmo` dropped at load, a double load adding it twice (the backpack read
  without clearing it first), the waiting arrow not reset at load (two dropped), dropped during the load, never
  dropped on the first tick, and not written back on a save before that tick. The drop during the load is caught by
  the write-back check (the NPC there is saved before it joins the world), not by the count at its feet.
- Not covered by a GameTest: a raid called off during `RAID_STOCK`, the 600-tick cap, `RAID_RETURN`'s top-up, the
  Infinity quiver of 1, the hand-over and `/fc admin spawn`. The live check (T13) watches them.

**T4 (2026-12-02): consumption, the shrink.** Each shot uses its arrow up as a player's does, and anyone may pick up a
shot that used an arrow (NPCs pick arrows up from T5). Built as 2.2, 2.3 and 6.7 say, with these details and
differences (the code is the truth):

- `Quiver.draw(npc, weapon, target)` takes, in this order: (1) a crossbow's stored charge (`CHARGED_PROJECTILES`; its
  first item, the real arrow, since a multishot load's other two are free copies), when the NPC would shoot that arrow
  at this target: one arrow, the component cleared, nothing taken from the backpack; (2) a hero's kit arrow: a free
  copy, with the kit mark stripped (`HeroKit.unmark`), so the slot keeps it; (3) the first backpack arrow by its draw
  order at the target (special first, Poison-only after plain at the undead, never `NEVER` nor Harming at the undead).
  A backpack arrow costs `Quiver.cost`, vanilla's rule for every shooter (`ProjectileWeaponItem.useAmmo`): 0 for a
  shooter with infinite materials or an arrow NeoForge's `ArrowItem.isInfinite` spares, else
  `EnchantmentHelper.processAmmoUse(level, weapon, arrow, 1)`. With 0 the shot is a copy marked
  `INTANGIBLE_PROJECTILE`; otherwise the arrows are split off the stack. `Quiver.freePlain` now reads `cost` for a plain
  arrow.
- Difference: a stored charge the NPC would not shoot at this target (a Healing arrow, Harming at the undead, or a
  firework rocket, which 6.13 leaves out) stays in the crossbow, and the shot comes from the backpack. Vanilla fires any
  load; firing one that would heal the target would break 2.1's rule. Changed by the review (section 13, finding 2):
  nothing is shot over such a load, since a player's crossbow cannot be charged over it; the crossbowman draws its
  sidearm.
- Addition: `NpcRangedAttackGoal` fires a crossbow that is already loaded at once, with no charge, as a player fires a
  charged crossbow (before, the goal always charged first, and 2.2's "fires its loaded arrow first" would have waited a
  charge). `Quiver.has` counts a usable load, so a crossbowman whose only arrow is its load still shoots.
- The shot's `pickup` (2.3): after `customArrow`, a `DISALLOWED` arrow (what `getMobArrow` gives any mob) becomes
  `ALLOWED`; a free shot is already `CREATIVE_ONLY`, because the arrow's constructor reads `INTANGIBLE_PROJECTILE` as
  it does for a player. The pickup item is the arrow drawn, one of it, potion kept, no kit mark.
- Heroes (6.7, owner answer 2): a bow or crossbow hero shoots its kit arrow, so every shot is free and `CREATIVE_ONLY`,
  and the kit arrow is never used up; the kit comes before the backpack, so arrows a hero carries are not used either.
  A dormant ranged hero keeps the kit arrow it is given (`HeroEntity` 499-500), unchanged. Because a kit bolt is now
  `CREATIVE_ONLY`, `HeroMovement.kind` would weigh it as a multishot's free side bolt (15 poise); a bolt tagged as the
  hero's basic arrow (`HeroEntity.BASIC_ARROW_TAG`) weighs as one bolt (30), as before.
- Counters (6.10): `FactionNpc.countShot` adds to `arrowStats` `fired` the arrows the shot took from the backpack (none
  for a free shot or a crossbow's load), and one to `ranDry` when that shot took the last shootable arrow. A faction
  the campaign does not know is not counted, and no `FactionState` is made for it.
- Multishot: one bolt a shot, as before (2.2's table, 6.13). Note of 2026-12-03: the owner's yes to ranged parity
  (2026-12-02, "yes to all", `vanilla_coverage.md` section 6, Q2) brings Multishot's 3 bolts and a player's arrow speed
  and range with the TNT expert (wave 2B); until then one bolt stands.
- Tests: `oneArrowIsNeverConsumed` is gone (superseded by `aBowShotUsesOneArrow`); `crossbowmanChargesAndFires` counts
  the bolts its crossbowman fired (by owner, every tick) and asserts the backpack holds 5 less that many. The archers
  of `woundedSoldiersFallBackAndArchersKite`, `CombatReachGameTests.soldier` and `archersShootAirborneHeroFirst` that
  had one arrow now carry 64, so they do not run dry. T3's `anArcherWithNoArrowsDoesNotShoot` now asserts what its
  shots used (the plain archer 8 less its shots, the Healing arrows untouched, the mixed draw leaving 2 plain and 2
  Harming). New in
  `ArrowGameTests`, with NoAI shooters calling `performRangedAttack` (except one), a backstop behind each target and
  the arrows counted by owner and UUID: `aBowShotUsesOneArrow` (5 Poison arrows: 4, 3, 2, 1, 0 left, each shot
  `ALLOWED` with one Poison arrow as its pickup item, a sixth shot none, `fired` +5 and `ranDry` +1);
  `aCrossbowLoadsOneArrow` (3 bolts, each from a crossbow and `ALLOWED`, 2 arrows left; a stored spectral charge fires
  first as a spectral arrow and takes none, the crossbow empty after; a stored Healing charge stays and the bolt comes
  from the backpack; a crossbowman with its AI, an empty backpack and a stored plain charge fires within 22 ticks of
  facing a husk and is left uncharged); `infinitySparesPlainArrowsOnly` (an Infinity bow with 1 plain arrow: 4 shots,
  each `CREATIVE_ONLY`, still 1, `fired` unchanged; given 2 Slowness arrows, a Slowness one goes first, `ALLOWED`, one
  used, `fired` +1); `arrowsThatWouldHelpTheTargetAreNotShot` (only Healing arrows: no shot at an enemy soldier;
  Healing and plain: the 4 plain go, then none; Harming and plain: Harming first at the soldier, plain at a husk, and
  with only Harming left none at the husk); `aBowHerosKitArrowStaysAndCannotBePickedUp` (a bow hero and a crossbow
  hero from `HeroRegistry.fixtureDefinition`: the bow hero, also carrying 3 plain arrows, shoots 3 times, each
  `CREATIVE_ONLY` with no kit mark on its pickup item, its kit arrow and the 3 plain arrows still there, `fired`
  unchanged; the crossbow hero's bolt is `CREATIVE_ONLY` and weighs as a bolt, while an untagged free crossbow arrow
  still weighs as a side bolt).
- 9.2's "the storehouse's Healing arrows are not taken" is not repeated in `arrowsThatWouldHelpTheTargetAreNotShot`:
  T3's `anArcherRestocksFromTheStorehouse` asserts it. 9.3's "shots stay `DISALLOWED`" names T5's
  `aPlayerPicksUpAnNpcArrow`; until T5, `aBowShotUsesOneArrow` asserts `ALLOWED` and catches it (since T5, both
  catch it).
- Sabotaged, each failing its test (9.3's rows that belong to T4, plus the rest of what T4 adds): the shot not
  shrinking the stack (a copy taken), shots left `DISALLOWED` and the counters not counted, each failing
  `aBowShotUsesOneArrow`; Infinity ignored (every shot costs one) and a free shot not marked intangible (`ALLOWED`),
  each failing `infinitySparesPlainArrowsOnly`; `NEVER` arrows treated as special and Harming arrows drawn at the
  undead, each failing `arrowsThatWouldHelpTheTargetAreNotShot`; the kit arrow used up (split off the slot), a kit
  shot not free, the kit mark left on the shot and `HeroMovement.kind` without its kit-bolt exemption, each failing
  `aBowHerosKitArrowStaysAndCannotBePickedUp`; and the stored charge ignored (the bolt taken from the backpack), a
  load it would not shoot fired anyway, and the loaded crossbow charging again instead of firing at once, each failing
  `aCrossbowLoadsOneArrow`.
- Not covered by a GameTest: a dormant ranged hero's kit arrow (the code path it had), a multishot crossbow's stored
  load, and a shooter with infinite materials (no NPC has them). The live check (T13) measures what fights cost.

**T5 (2026-12-02): pickup by touch.** Every faction NPC picks up the arrows it touches, by a survival player's rule.
Built as 2.4's first paragraph (the touch) says, with these details and differences (the code is the truth):

- The access transformer, the project's first: `src/main/resources/META-INF/accesstransformer.cfg` makes
  `AbstractArrow.inGround` public, and `src/main/templates/META-INF/neoforge.mods.toml` lists it
  (`[[accessTransformers]] file="META-INF/accesstransformer.cfg"`) for the built jar. ModDevGradle 2.0.148 takes that
  default path from the main resources itself (its `DataFileCollections` reads `META-INF/accesstransformer.cfg`), so
  the Minecraft the dev runs compile and run against has the field public. The built jar carries both files, and a
  dedicated NeoForge 21.1.209 server running it (no dev classpath) loaded with no access error; there a faction NPC
  with no AI took an `ALLOWED` arrow summoned onto it (its backpack then held the arrow) and left a `DISALLOWED` and
  a `CREATIVE_ONLY` arrow beside it, both in the ground.
- Where: `FactionNpc.tick`, beside the experience pickup, every 10 ticks and under that tick's guards (alive, on the
  server, not a display copy), not `aiStep` as 2.4 says: it is the same tick, not a job's, so a fight does not pause
  it, and heroes run it (`HeroEntity`'s server tick goes through it). The rule is `Quiver.pickable`, the touch
  `Quiver.touch`, the count `FactionNpc.pickUpArrows`.
- The rule is vanilla's `AbstractArrow.playerTouch` and `tryPickup` for a survival player: in the ground or without
  physics, done shaking (`shakeTime <= 0`), and `ALLOWED` (a `CREATIVE_ONLY` arrow needs infinite materials, which no
  NPC has). The box is `Player.aiStep`'s: its box grown by 1 x 0.5 x 1, or, riding, its and its mount's boxes together
  grown by 1 x 0 x 1. The item is the arrow's pickup item (a tipped arrow keeps its potion), with the pickup animation
  (`take`).
- Difference: only arrows (a pickup item that is an `ArrowItem`). A thrown trident is an `AbstractArrow` too, but
  vanilla lets only its thrower take it (anyone once its thrower is gone: `ThrownTrident.playerTouch`), and no NPC
  throws one, so NPCs leave tridents.
- Difference: an arrow is taken only when its whole pickup item fits in the backpack, else it stays. Vanilla's
  `Inventory.add` would take part of a stack of several and lose the rest; a shot's pickup item is one arrow, so this
  only differs for an arrow made by a command.
- What it picks up goes where 2.4 says, with nothing new: a soldier keeps it up to its quiver (T3's keep rule), a
  worker's is cargo for its next unload, a hero without a job carries it until it dies. Its faction counts it
  (`arrowStats` picked up, 6.10); a faction the campaign does not know is not counted.
- Tests (in `ArrowGameTests`): `aPlayerPicksUpAnNpcArrow` (an archer's Poison shot lands in a wall between it and its
  target, with no NPC within reach of it; in the ground and done shaking, a survival `FakePlayer` touching it gets the
  Poison arrow and the arrow is gone); `anNpcPicksUpAPlayersArrowButNotASkeletons` (a worker with no AI, which the
  test walks 0.15 blocks a tick along a line, takes a player's Slowness arrow, made as a bow makes it, and its faction
  counts one picked up; it leaves a skeleton's arrow (`DISALLOWED`), a player's Infinity shot (`CREATIVE_ONLY`), a
  player's arrow hovering in its touch box above its head (not in the ground) and one 3 blocks beside its line; a
  worker with a full backpack leaves a player's arrow under its feet, and the walker leaves a trident the player
  threw; each arrow that stays was within reach, pickable but for its rule, for at least 12 ticks, so the 10-tick
  check saw it).
- Sabotaged, each failing its test (9.3's rows that belong to T5, plus the rest of what T5 adds): an NPC's shot left
  `DISALLOWED` (`aPlayerPicksUpAnNpcArrow`, and T4's `aBowShotUsesOneArrow`); the touch ignoring `pickup` (the
  skeleton's arrow and the Infinity shot taken); `CREATIVE_ONLY` taken as `ALLOWED` (the Infinity shot taken); the
  touch ignoring whether the arrow is in the ground (the hovering arrow taken); a box grown by 4 (the arrow beside
  its line taken); no room check (the arrow under the full worker taken and lost); the pickup not counted; the
  pickup never run from the tick (the player's arrow stays); and any `AbstractArrow` taken (the trident taken), each
  failing `anNpcPicksUpAPlayersArrowButNotASkeletons`.
- Not covered by a GameTest: the riding box, a hero's pickup (the same tick as any NPC's) and an arrow without
  physics (a returning loyalty trident is the vanilla case, and NPCs leave tridents). The live check (T13) counts
  what NPCs pick up (`arrowStats`).

**T6 (2026-12-03): the sweep after a fight.** After a fight, a soldier on patrol fetches the arrows it can see round
it before they despawn. Built as 2.4's second paragraph says, with these details and differences (the code is the
truth):

- Where: `GuardJob.sweep`, the first thing `patrol` does, so every soldier role (swordsman, archer, crossbowman, axe
  fighter; all run `GuardJob`) sweeps, not only archers: a melee soldier picks up the archers' arrows near it. Raiders
  do not (`sweepSafe`'s raiding flag, and a raider's states are not `PATROL`); workers and haulers only touch.
- The fight: `FactionNpc.sinceAttack()`, the ticks since its last landed blow or fired shot (`lastAttackTime`, not
  saved, so a reload forgets the fight as it ends a sweep). Its "never" value moved from -1000 to far below any tick
  (`NEVER_ATTACKED`): with -1000 a freshly spawned NPC read as one that had fought 1000 ticks before, inside the
  window. The other readers of that field (`NpcMeleeAttackGoal`, the stale-target check, the shield, a hero's drawn
  weapon) read "long ago" either way.
- Difference: a sweep begins only once the soldier sees an arrow it may fetch. While the other conditions hold it
  looks every 10 ticks (`SWEEP_LOOK_TICKS`). 2.4 reads as a sweep that starts as soon as they hold; built that way, a
  sweep begun while the fight's last shots were still flying or shaking in the ground found none, ended and spent the
  fight (found when the window's sabotage first went uncaught).
- Difference: the 12 blocks are counted from where it stood when the sweep began, not from where it stands as it
  walks: otherwise each arrow picked up brings the next 12 blocks into reach, and a sweep could wander across the base.
  Within that circle it fetches the nearest arrow to where it stands that it can see from there (`hasLineOfSight`, its
  eyes to the arrow, as it sees an enemy), so an arrow hidden from its starting place but seen once it has walked is
  fetched.
- Enemy in sight: any `FactionNpc.isEnemy` entity (a monster, another faction's NPC, an enemy player) within 24 that its
  senses reach (`senses`: Blindness cuts it to 5) and that it can see (`getSensing().hasLineOfSight`), one it does not
  take as its target included (a zombified piglin it leaves alone, a target it gave up on).
- Night (difference): 2.4 names only the spot it stands on. As built, at night it begins and goes on only while
  standing inside its walls (`BaseZones.insideWalls`), and it also fetches only arrows inside its walls, since an arrow
  outside would take it out. By day neither rule applies.
- The walk: `NpcNavigator.travel` to within 1.0 block of the arrow (`SWEEP_REACH`, inside its touch box); T5's touch
  picks it up. It gives up on an arrow it has walked toward for 200 ticks (`SWEEP_ARROW_TICKS`), that is still there 20
  ticks after it arrived beside it (`SWEEP_ARRIVED_TICKS`, two touch checks), or whose path fails (an arrow stuck high
  in a wall, across water), and goes on to the next; this sweep does not try it again.
- It ends after 600 ticks, when an enemy comes into sight, when the window closes, when its backpack has no room for an
  arrow (and it begins only with room), when it sees no arrow left, when its job pauses (`onPause`: a target, lava, a
  creeper), when its state leaves `PATROL` (drafted, off to the storehouse) and at a reload. It then picks a guard post
  again.
- Addition: one sweep a fight. A fight (its last blow or shot) is swept once: once a sweep has begun, or once the
  window has closed, only its next shot or blow allows another. Without this, 600 ticks would be no limit, since a
  soldier would start again at once.
- Known limit: a fight that pauses a sweep ends it, and if the soldier lands no blow or shot in that new fight (its
  target dies to another or runs), the earlier fight stays swept, and its arrows wait for a touch or despawn. Only a
  target or a threat pauses a job (lava, a creeper, a civilian's flight, a withdrawal with a target), never a routine
  goal.
- Test (in `ArrowGameTests`, batch `arrows_sweep`): `soldiersSweepTheirArrowsAfterAFight`. Two archers stand guard at
  their post in the middle of a walled yard, with arrows anyone may pick up lying round them: three 8 or 9 blocks off
  in the open, one in a stone room whose only door faces away from the yard (it can be walked to but not seen), and
  one in sight but more than 12 blocks from the post. For 400 ticks neither fetches any: one has never fought, and the
  other's last shot was 1300 ticks ago. Then the second shoots once for real, into the room's wall on the yard side,
  while a zombified piglin with no AI stands in its sight 8 blocks off: no sweep for 60 ticks. With the piglin gone it
  sweeps and, within 600 ticks, picks up the three open arrows and its own shot (its backpack and its faction's count
  both gain four), leaving the hidden arrow and the far one (within 12 of where it picked up the nearest open arrow,
  but not of where it began). Back at its post, it leaves an arrow laid 6 blocks off in its sight for 100 ticks: one
  sweep a fight. Preconditions check that each arrow lay in the ground, in sight (or, for the hidden one, out of
  sight) and in reach while the archer was expected to leave it.
- Sabotaged, each failing that test: the window ignored (an archer whose fight was 1322 ticks ago began a sweep); no
  sight check (the arrow behind the wall fetched); enemies ignored (a sweep began with the piglin 7.7 blocks off);
  the 12 blocks counted from where it stands (the far arrow fetched); and one sweep a fight dropped (a second sweep
  9 ticks after the first). These cover 9.3's rows for T6, the window and the sight, and the enemy row is caught here as
  well as by `ArrowRulesTest.sweepSafe`.
- Not covered by a GameTest: night (the soldier's side is `sweepSafe`'s unit test; the inside-the-walls filter on
  arrows has no test), no room in the backpack, the 600-tick cap (the test asserts it, but its sweep is shorter), the
  give-up timers, and a reload. The live check (T13) counts what NPCs pick up (`arrowStats`).
- No config key (no toml change), and no access transformer or reflection outside the tests, so no dedicated-server
  check was needed beyond T5's (the touch, which reads `inGround` through T5's access transformer).

**T7 (2026-12-03): out of arrows.** An archer or crossbowman out of arrows runs for the storehouse when it is near,
otherwise fights with a sidearm, and a raider with neither goes home. Built as 3.3 says, with these details and
differences (the code is the truth):

- The run: `combat/ResupplyGoal`, priority 2 (the `WithdrawGoal`'s), flags MOVE and LOOK, so it takes over from the
  fight goals at 3. It asks `GuardJob.wantsResupply`, which reads a new pure rule, `ArrowRules.resupplyRun(canShoot,
  carried, target, toStand, atHome, lastSeen, nearestEnemy)` (unit test `aRunToTheStorehouseMidFight`). It walks at
  the withdrawal's pace (1.25) to within 2.0 blocks of the stand, takes its quiver there (`resupplyAtStand`: the home
  quiver, or while drafted the raid quiver above the reserve, as `RAID_STOCK` does) and a sidearm if it has none, and
  goes back to its target. A hero with a bound kit arrow never runs (`keepsQuiver`).
- Difference: a run also needs fewer arrows carried than its quiver. With a full quiver of arrows it may not shoot at
  this target (only Healing, or Harming at a husk) the top-up, which counts every kind toward the quiver, takes
  nothing, so the run would be for nothing.
- Addition: a run that brought back nothing it would shoot at its target (the storehouse empty, or holding only
  arrows that would help this target) is not made again for that target (`dryAt`). An empty storehouse also sets the
  stock seen to 0, as 3.3 says, but a storehouse holding only Harming arrows keeps its stock seen above 0 when the
  target is a husk, and the archer ran to it again and again (found by the test). Changed by the review (section 13,
  finding 7): `dryAt` is forgotten once it has an arrow for that target again.
- Addition: the run counts as engaging its target (`Pursuit.engagedAt`), so the stale-target check (200 ticks with no
  blow) does not drop the target on the way. A run that has not reached the stand in 600 ticks, or whose path fails,
  is not tried again for 200 ticks (section 7, PROPOSED).
- The enemy within 4: any `FactionNpc.isEnemy` entity (a monster, another faction's NPC, an enemy player), seen or
  not: one round a corner still cuts it down as it turns its back.
- Spare sidearms: `GuardJob.sidearms(level, data, base)` (public, for T9's blacksmith order). Difference: counted per
  kind, and against every role whose tool is that kind, not swords and axes together against swordsmen and axe
  fighters: the swords stored beyond one for each member at home (the roll call's, `FactionDirector.seenAtHome`,
  alive and loaded) whose role tool is a sword (swordsman, scout, butcher, cave explorer) and that has none in hand or
  backpack, and the same for axes (woodcutter, axe fighter). Otherwise a spare sword would let an archer take the only
  axe a woodcutter is waiting for. Each kind goes through `ArrowRules.spareSidearms`. Those members keep the best ones:
  the archer skips as many of the best (by `Job.gearScore`: tier, enchantments, wear) as are needed and takes the next,
  the better of the two kinds.
- When it takes one: only with none of its own, after the top-up at a `STORAGE` visit, at the `RAID_STOCK` stop, at the
  `RAID_RETURN` stop and on a mid-fight run.
- The keep: `GuardJob.keep` keeps its best sidearm when none is in its hand (a second one goes to the storehouse), and,
  while a sidearm is in its hand, its bow in the backpack (a safeguard: the bow is back in its hand before its job
  runs again).
- The swap: `Quiver.armForFight`, from `FactionNpc.tick` every tick, and (addition) at the top of `GuardJob.run`: the
  work goal, which updates every tick, runs the job once more after a target is set (the goal selector checks
  `canContinueToUse` every other tick), and that tick must not run with the bow put away. It draws when it has a live
  target, no arrow it would shoot at it, and its hand empty or holding its bow or crossbow (addition: an empty hand
  draws too). The sidearm and the bow change places (the bow goes into the sidearm's backpack slot); a draw under way
  is let go. It takes the bow back when the fight is over, or when it has an arrow it would shoot at its target and no
  enemy within its kite distance (6). `GuardJob.usesOtherTool` as 3.3. `Quiver.freePlain` (Infinity) reads the bow in
  the backpack while the sidearm is in hand, so its keep does not change mid-fight. Changed by the review (section 13,
  findings 3, 6 and 8): an empty hand takes up what it would fight with (the sidearm when the bow broke, the bow when
  the sidearm broke), and the bow that comes back is the best one in its backpack.
- The blacksmith (addition): an archer counts as bowless only with no bow in hand or backpack, so one fighting with its
  sidearm does not get a bow made for it.
- A spent raider: in `raidTravel`, beside the wounded check, with `ArrowRules.spent(ranged, raiding, hasArrow,
  hasSidearm)` (any arrow it would shoot, and a sidearm in hand or backpack): `f.leaveRaid`, `RAID_RETURN`, "Out of
  arrows - leaving the raid". The assault at the heart needs no arrows; a raider pulled away from the heart by a fight
  goes back to `RAID_TRAVEL`, where the check runs. A drafted archer that the reserve left with no arrow and no
  sidearm leaves before it marches. Changed by the review (section 13, findings 3 and 5): an arrow counts only with a
  bow or crossbow to shoot it (`Quiver.canShoot`), and the council no longer drafts such an archer.
- Changed test: in `aRaiderTakesAFullQuiverButLeavesTheReserve` each raider carries a stone sword, since a raider the
  reserve leaves without arrows would otherwise go home.
- Tests (in `ArrowGameTests`): `anArcherOutOfArrowsRunsToTheStorehouse` (batch `arrows_resupply`): an archer with no
  arrows fights a husk (no AI) with 100 arrows stored. It does not run with the husk 1 block off, nor with its
  storehouse stand moved 58 blocks off; at home with the stand back it runs at once, takes 48 (the store at 52, the
  stock seen 52) and shoots the husk again (a new arrow of its own, by UUID). With the store and its backpack emptied
  its next run finds none and sets the stock seen to 0, and it does not run again for a new husk. With 100 Strong
  Harming arrows stored (and Harming in its backpack) it runs once for the husk, brings back none it would shoot, and
  runs no more. `anArcherDrawsItsSidearm` (batch `arrows_sidearm`): a swordsman with no sword waits at home (no AI)
  and the storehouse holds an iron sword: the archer takes none; with a stone sword added it takes that one and leaves
  the iron. Out of arrows against a husk it holds the sword within 20 ticks with the bow in its backpack, a waiting
  tick and a full tick of its job leave them so, and its first blow is a sword's; the husk dead, the bow is back. In a
  second fight, given 16 arrows with the husk within 3 blocks, it keeps the sword (30 ticks); with the husk 8 blocks off
  the bow comes back and it shoots. At its next unload, a second sword-less swordsman now at home, it keeps the stone
  sword and leaves its cargo and a wooden axe. `aSpentRaiderLeavesTheRaid` (batch `arrows_spent`): two drafted archers
  on the march with no arrows, one with a stone sword in its backpack, each fight a husk; the husks dead, the one with
  no sidearm leaves the raid and walks home within 100 ticks, the other marches on.
- Sabotaged, each failing its test: the swap left to the job (caught at the bow's return, 9.3); the stock seen ignored
  (it ran to a storehouse it saw empty); the 4-block clearance ignored; the 32 blocks ignored (it ran 58.5 blocks); the
  `dryAt` memory dropped (it ran twice for the husk); the sidearm not kept (after an unload it carried the wooden axe,
  not its stone sword); the need of the members at home ignored (it took the sword the swordsman was waiting for); the
  spent check removed (the spent raider stayed in the party); a sidearm ignored by the spent check (the armed raider
  left); the bow never taken back; the kite-distance check dropped (it put its sword away with the husk 0.5 blocks
  off); `usesOtherTool` false (a waiting tick of its job put the bow in its hand).
- Not covered by a GameTest: a crossbowman (the same code paths), a run while drafted (the raid quiver and reserve at
  the stand), the 600-tick give-up and the 200-tick retry, an axe as a sidearm in a fight, and a reload mid-run (the
  run is not saved; the sidearm and the bow are items in its hand and backpack, which are). The live check (T13)
  watches the runs and the sidearms in a campaign.
- No config key (no toml change), and no reflection outside the tests.

**T8 (2026-12-03): the council's own party and the ranged hire.** The war council counts its own drafted soldiers by
the weapon each would fight with and picks archers short of arrows last; the director hires a ranged soldier only with
a quiver in store. Built as 6.2 and 6.3 say, with these details and differences (the code is the truth):

- `FactionDirector.partyPower(n, share)` (public): a soldier that keeps a quiver (`GuardJob.keepsQuiver`: ranged, no
  hero's kit arrow) counts `ArrowRules.effectiveTier` in place of its held weapon's tier, on `power()`'s formula (1 +
  armour/20 + tier/4, the tier at least 0); any other soldier counts `power(n)`. Its bow's tier is the one in its hand
  or waiting in its backpack (`Quiver.rangedWeaponTier`, -1 with none), its sidearm's the best of its hand and
  backpack (`Quiver.sidearmTier`).
- Difference: "carried" and the raid quiver come from one definition shared with the archer's own job:
  `GuardJob.carriedArrows(n)` and `GuardJob.quiverTarget(n, true)` (now public static; the job's instance methods call
  them). So an Infinity bow's raid quiver is its 1 plain arrow, and it counts as armed with that one arrow: 6.2's "at
  least 16" is read as at least min(16, its raid quiver), as the below-16 rule reads it (`restockNow`). New pure
  overloads: `ArrowRules.partyShares(carried, raidQuivers, stored, reserve)` (each pick up to its own raid quiver; 0 or
  less, not ranged), `armedForParty(carried, share, raidQuiver)` and `effectiveTier(carried, share, raidQuiver, bowTier,
  sidearmTier)`; the T1 forms delegate to or stand beside them (unit test `eachPickTakesUpToItsOwnRaidQuiver`).
- The pick: `FactionDirector.party(level, home, draftable)` returns a `Party(picks, shares)`. It sorts as before (level,
  then armour, the best first), hands the storehouse's arrows (`Logistics.storedArrows`, those an archer would shoot)
  above `war.arrowReserve` out in that order, moves every ranged pick short of 16 (its carried plus its share) to the
  end in the same order, and hands the shares out again in the new order (the others keep their order and only gain
  arrows by the move, so none of them falls short). `Party.power(n)` sums the first n picks' `partyPower`. Both the
  council (`raids`: the party's sum, which also feeds `Reserve.judge`, `Reserve.needed` and the heroes-out verdict, and
  the soldiers sent to `launch`) and the operator's raid (`forceRaid`: its picks and its plan's party power) go
  through it. `power()` is unchanged in what it returns; `soldierPower`, `BaseWatch.look` and the sightings still call it.
- The ranged hire: `needs()`'s "ranged support" branch also needs `ArrowRules.rangedHireOk(Logistics.storedArrows(level,
  b), war.quiverArrows)`, so 49 arrows an archer would shoot in the storehouse; the arrows its members carry are not
  counted. Otherwise the branch falls to "garrison growth", as before.
- Gap between 6.2 and T7 (not changed; for the owner and T13): 6.2 counts a dry archer with no sidearm at its fists
  (1 + armour/20), but T7's spent rule sends a drafted ranged soldier with no arrow and no sidearm home from its march
  (`raidTravel`; it leaves before it marches when its stock stop gave it none). Such a soldier is counted in the party's
  power yet never reaches the fight. It is picked last, so it is drafted only when the party is larger than the soldiers
  armed or with a sidearm; at most one soldier's power (about 1) is counted that never arrives. Closed by the review
  (section 13, finding 5): such a soldier is no longer drafted.
- Test infrastructure (an addition): `GameTestBases.purgeLeftovers` now also removes the roster entries that earlier
  runs left with test-base ids (1449 in the GameTest world at the first run). Ids restart at 990100 every run, so those
  entries were counted as members of the new base with the same id: the director's census for
  `noRangedHireWithoutAQuiver` saw 27 soldiers there and wanted none.
- Tests (in `ArrowGameTests`): `aDryArcherCountsItsSidearm` (batch `arrows_party`, on the knowledge tests' council base,
  members with no AI): `power()` of four archers (no arrows with an iron sword in the backpack, none with nothing, 15
  arrows, 16 arrows) is their bow's 1.25; `partyPower` is 1.5, 1.0, 1.0 (1.25 with a share of 1) and 1.25, and a
  swordsman's equals its `power()`. With the reserve plus 20 arrows stored, the iron-sword archer (level 6), a swordsman
  (level 1) and the bare archer (level 5) are picked iron, swordsman, bare with shares 20, 0, 0 and power 1.25 + 1.25 +
  1.0. With none stored, all six are picked 16-arrow archer, the two swordsmen, then the three dry archers in level
  order. Then, the 16 arrows taken, against an empty yard (a focused recon counting none) the council sends the two
  swordsmen and the iron-sword archer, not its three best (dry) archers, with a plan's party power of 1.25 + 1.25 + 1.5;
  the operator's raid sends the same three with the same power (it goes from the faction's first standing
  settlement, so the test sets aside, for that call, any settlement of its side an earlier test of the run left
  standing: the first full run had one). `noRangedHireWithoutAQuiver` (batch `arrows_hire`): two
  swordsmen and an archer at home, 8 beds, bread, a bow: 48 stored gives "garrison growth" and 49 "ranged support"; 48
  stored with 48 in the archer's backpack at home, "garrison growth"; 49 Healing arrows stored, "garrison growth".
- Sabotaged, each failing its test: the sidearm ignored (counted 1.0, not 1.5); the shares not taken from the stock
  (the second archer got 20 too); the reserve ignored (the first took 64, the second 20); the dry archers not moved
  last; the council summing `power()` (3.75, not 4.0); the operator's raid with the old sort (it sent the dry
  archers); the operator's raid summing `power()`; `power()` reading the arrows (the bow read as the sidearm); the
  hire check removed (48 gave "ranged support"); the hire reading the arrows carried at home too; the hire counting
  Healing arrows; and in the unit test, the raid quiver ignored by `armedForParty` (an Infinity bow's one arrow read as
  short). 9.3 lists no row for T8 (its "two archers counted on the same stock" is T1's unit test, which still passes).
- Not covered by a GameTest: a crossbowman (the same code), an Infinity archer in a party (the unit test covers the
  rule), a hero (never drafted; one with a kit arrow counts `power()`), and armour (every soldier in the tests wears
  none). The live check (T13) compares the councils' parties with what marches.
- No config key (no toml change), and no reflection outside the tests.

**T9 (2026-12-03): the blacksmith fletches.** The blacksmith crafts arrows while the base's arrows are under their
target, digs the flint its feathers need out of the storehouse's gravel, and makes stone swords for archers with no
sidearm. Built as 5.1, 6.1 and 6.10 say, with these details and differences (the code is the truth):

- The target: the config key `war.arrowTarget` (256, 0-2048, after `arrowReserve`). `Logistics.arrowTarget()` gives
  `ArrowRules.effectiveTarget(war.arrowTarget, rangedCap(recruitment.rangedShare, FactionDirector.MAX_SOLDIERS),
  war.quiverArrows)`, 256 with the defaults. `FactionDirector.MAX_SOLDIERS` (12) is the director's soldier cap, which
  was a literal; `LeaderBiasesTest`, which reads that line of the source, now looks for the constant.
- The arrow order ("arrows for the archers", `BlacksmithJob.ARROW_ORDER`): `ArrowRules.arrowCrafts` of the base's
  arrows (`Logistics.measure(ARROWS)`: the storehouse's and those in the backpacks of members at home), the target, the
  flint and feathers stored and the sticks the plan has left (planks and logs count, as for every recipe). It comes
  after the archers' bows (step 5c) or, while the base's `ARROWS` shortage is on (`BaseState.shortages`, the
  quartermaster's line), right after the worker tool upgrades and ahead of the soldiers' swords (step 2b). With no
  flint, feather or stick stored it does not count the base's arrows.
- `arrowStats.crafted`: 4 for each arrow craft at the workshop (`FactionState.countArrows(CRAFTED, 4)`).
- The sidearm order ("sidearms for the archers", `SIDEARM_ORDER`, step 8, the last): `ArrowRules.sidearmOrder` of the
  soldiers at home that keep a quiver (`GuardJob.keepsQuiver`) with no sword or axe in hand or backpack
  (`Quiver.hasSidearm`), less `GuardJob.sidearms(...).spare()`, the one count of spare sidearms the archers take by
  (3.3, critique 15). Limited by cobblestone / 2 and the sticks left. "Ranged members" is read as the soldiers that keep
  a quiver, so a hero with a kit arrow gets none.
- Difference (a gap found on the way, fixed): the plan's gather took each order's inputs as if it were the only order,
  so when two orders shared an input (sticks for arrows and for the sidearm) the second found the first's sticks in the
  backpack, took none, and waited for the next plan. `gather` now counts what the earlier orders of the plan take of
  each input. This changes every plan with two orders sharing an input, not only the arrows.
- The shortage line: `Logistics.arrowShortage(data, base)` adds " - the blacksmith fletches" when the roster has a
  living blacksmith of the base (at home or not: it is the base's own member). T11 adds the trader's clause. Changed
  by the review (section 13, finding 4): the clause says what the blacksmith can do with the feathers, flint and gravel
  stored.
- Flint from gravel, a new `FLINT` state. At the storehouse, a plan with no order, no repair and no anvil to forge
  tries a session before smelting (which a blacksmith does only with no smelter alive). It needs gravel stored, more
  feathers than flint stored, no session given up within `FLINT_RETRY_TICKS`, and `ArrowRules.flintSession(base's
  arrows, target, gravel, feathers, flint)` above 0. Difference: the T1 rule did not look at the target; it now gives 0
  at or above it, else min(16, feathers - flint, gravel) (unit test `aFlintSessionDigsTheFlintTheFeathersNeed`). It
  takes that much gravel and the shovel `BlacksmithJob.flintShovel` gives.
- The shovel: of the stored shovels that dig gravel and have no Silk Touch (`DirtDig.digTool`), the builders at home
  with no shovel in hand or backpack get theirs first (as many of the best by gear score as there are such builders;
  with no more left, none for flint); of the rest, the most Fortune, then the best. With none it digs by hand, as 5.1
  says.
- The spot: one of the 8 cells round the workshop stand at its height that is gravel already, or air over a block that
  holds gravel (`FallingBlock.isFree` false), never an empty cell in the blacksmith's own body. Gravel comes first (a
  session cut short), then the cell with the most solid neighbours. It is kept in the job while it stays such a cell,
  else chosen again; with none, the session ends with the status "No free floor beside the workshop stand to dig flint
  at" and none starts for `FLINT_RETRY_TICKS`.
- The loop: it walks to the stand, then within 4.5 blocks of the spot, holds the shovel from its backpack (the most
  Fortune), looks at the spot, says "Digging flint out of gravel (N flint)". A gravel block there is dug with
  `BlockWork.Breaker` at player speed, the drop (vanilla's loot table with its tool, so Fortune applies) going into its
  backpack. On a clear spot it places the next gravel block `FLINT_PLACE_TICKS` later, with the place sound and a
  swing, unless an entity stands in the cell (`BlockWork.obstructed`, itself included). It ends when the spot is clear
  and it carries no gravel, or after `FLINT_STALL_TICKS` without progress (then it rests `FLINT_RETRY_TICKS`). The
  shovel goes into its backpack, and the next plan at the storehouse unloads it with the flint and any gravel left.
  That plan also stows a shovel still in its hand first, so one held when a session was cut short (a reload: `FLINT` is
  saved as `PLAN`, like `FORGE` and `REPAIR`) goes back too.
- Tests (in `ArrowGameTests`): `theBlacksmithFletches` (batch `arrows_fletch`, a test base with the workshop stand and
  anvil set, `planOrders` read by reflection with the blacksmith's AI off): the shortage line has no clause with no
  blacksmith and ends in " - the blacksmith fletches" with one; 10 arrows, 4 flint, 4 feathers and sticks give 4 crafts,
  2 flint 2; an archer's 48 at home plus the target less 48 stored give none, one arrow fewer 1; with iron and a
  swordsman holding a stone sword, "soldier swords" comes before the arrows and after them with the shortage on; the
  sidearm order is 1 for the archer, 0 with a stone sword stored, 1 again once the swordsman at home has no sword, 0 for
  the archer carrying a wooden axe. Then, with 10 arrows, 4 flint, 4 feathers, 5 sticks and 2 cobblestone stored, the
  plan is exactly [arrows 4, sidearms 1]; the blacksmith takes all 5 sticks in one gather, and the storehouse ends with
  26 arrows and a stone sword, no input left, `arrowStats.crafted` 16 more. `theBlacksmithDigsFlintFromGravel` (batch
  `arrows_flint`, the stand on the platform, the 3 x 3 x 2 cells round it cleared before and after): `flintShovel` gives
  nothing for a Silk Touch shovel alone, the Fortune I iron one of a stone, a diamond and a Fortune I iron, nothing with
  only a Fortune III iron one and a builder at home with none, that one once the builder holds a stone shovel, and the
  plain iron one of a Fortune III diamond and a plain iron with the builder empty-handed. The spot (`flintSpot` and
  the private `flint` and `startFlint`, by reflection, on a second blacksmith with its AI off, standing on the stand):
  none with the 8 cells round the stand stone; of a free west cell (2 solid blocks round it) and a free east one (3),
  the east, and the west with the blacksmith's body in the east; with no free cell a session ends at once and the next
  waits 2400 ticks (`noFlintUntil`), no gravel taken while it waits. At work, with a Fortune III
  iron shovel and a plain diamond one (the best, kept for the builder, empty-handed again), 6 gravel, 5 feathers and 1
  flint stored and a gravel block left at the spot: it digs the left block before its first own (its first flint comes
  while it still carries 4 gravel), the stored flint never passes 6, and it ends with 6 flint, 2 gravel and the Fortune
  shovel in the storehouse, the spot clear, the diamond shovel undamaged, its hand empty and no gravel, flint or shovel
  in its backpack. As run: the 5 flint by tick 146, the 16 arrows and the sword by tick 241.
- Sabotaged, each failing its test: the arrow order on the storehouse only (the quiver at home ignored); the target
  ignored; the order never ahead of swords; always ahead of them; the sidearm order ignoring the spare swords; the spare
  ignoring a swordsman's need; `arrowStats.crafted` not counted; the shortage line without the clause; with it always;
  the gather per order (it left with 1 stick stored); the session ignoring the flint stored; a Silk Touch shovel taken;
  no Fortune preference; a builder's need ignored; the left gravel block not first; the shovel kept in hand; no flint
  session; the spot on a stone cell (no floor check); a spot in its body; the spot without the solid-blocks score; no
  retry wait after a spot was not found; the retry wait ignored; and in the unit test, the session ignoring the flint
  and ignoring the target (24 in all). 9.3 lists no row for T9.
- Not covered by a GameTest, so neither tested nor sabotaged: digging by hand (the same loop, about 18 ticks a dig),
  the stall (a mob on the spot: the session ends after 1200 ticks without progress, then the 2400-tick wait), a real
  base's workshop spot (the test stand is on the flat platform), a reload mid-session, a crossbowman (the same
  `keepsQuiver` rule), the plank and log fallback for the sticks, and the order and the flint over days in a campaign
  (T13's live check).
- Left as it is: holding the shovel swaps it with the item in the blacksmith's hand, which then goes to the storehouse
  with the next unload. The blacksmith's role has no tool, so its hand is normally empty.
- Test infrastructure: with the two new tests in, the GameTest grid put `minerDigsItsOwnShaftAndSealsTheGroundRing`
  26 blocks from the enemy base Grove of `ReconOperatorsGameTests.theOperatorsSeeTheReconTheOrdersAndThePlan`, and
  the miner test failed in every full run (it passed alone). That test ended with the helper's `succeed`, which skips
  the handle's cleanup, so Grove stayed in the campaign. A base with no MIN/MAX points (`KnowledgeGameTests.enemyBase`)
  falls back to a 24-block radius, plus the 8-block foreign margin of `WorkSafety.mayDig`, so the miner's stone counted
  as foreign. The test now ends with the handle's `succeed`. Nothing it asserts changed. In the first full run after
  that, T3's `anArcherWithNoArrowsDoesNotShoot` failed once (an archer with no arrow it would shoot struck no husk in
  240 ticks); it passed twice alone and in the next full run, so it is noted as a timing flake.
- Config: `war.arrowTarget`, in the regenerated `docs/factionclash-common.toml`. No reflection outside the tests.

**T10 (2026-12-03): feathers, the pen's chickens.** Built as 5.3 and 6.11 say, with these details and differences
(the code is the truth):

- `BaseBuilder.spawnAnimals` (now public, for the GameTests; 9.2 said package-visible) spawns 2 cows, 2 pigs and 2
  chickens round the pen marker, each persistent; `BaseBuilder.build` sets `BaseState.chickensGranted` on the new base.
- `BaseBuilder.starterChickens(level, data, base)`, called by the director's settlement pass right after
  `starterArrows`: a standing settlement (not a lair or a ruin) with its starter supplies granted and no
  `chickensGranted` finds its `PEN` workplace; with none it does nothing (and keeps looking each pass). It waits while
  the chunks of the pen's inside or their entities are not loaded (it cannot see the pen yet). It counts the chickens
  in the pen's inside as the carer does (`PenJob.interior`, now public, inflated by 0.5); with none it spawns 2 round
  the pen's centre, and with any it only sets the flag. The flag is saved (`chickensGranted`; absent means false).
- `AnimalCarerJob.CHICKEN_CAP` 16 and `cap(type)` (16 for chickens, `SPECIES_CAP` 8 for the rest), used for breeding
  (`chooseTask`) and for luring strays (`findStray`, a stray is lured only while its species is below the cap). The
  species always lured are cows, pigs and now chickens; any other only while the pen keeps some.
- The butcher is unchanged (it keeps `BREEDING_STOCK` 4 adults a species; the council hires one once a species has
  more than 5 adults in the pen). Difference: 5.3 says the butcher does not work at night; no code stops it at night (`ButcherJob` has no
  night gate, and its pen is inside the walls), so the cap of 16 has more slack than 5.3 counts. Not changed.
- Test (`ArrowGameTests`, batch `arrows_pen`): `theStartingPenHasChickensAndTheButcherCullsThem`. `spawnAnimals` at a
  marker on the platform adds exactly 2 cows, 2 pigs and 2 chickens, all persistent. A fence pen (9 x 5 inside, its
  gate on the north side) as the test base's `PEN` workplace; the base saved with `starterGranted` and loaded with the
  `chickensGranted` key removed: `starterChickens` (the call the director's pass makes, called by the test) puts 2
  chickens in the empty pen and sets the flag, the next pass none, the flag survives a save, and a pen emptied since gets no second pair; a pen keeping one chicken gets the flag
  only; a destroyed settlement gets nothing. The carer (no AI, seeds in its backpack; its private `findStray` and
  `chooseTask` called by reflection) lures an escaped hen back to the pen with no chicken, breeds 8 adult hens, and
  has no task with 16 (cows' cap still 8). The butcher (a stone sword) walks through the gate into a pen of 13 adult
  hens (no AI, away from the gate) and culls 9, never into the 4 kept; 100 ticks after the ninth, 9 raw chicken are
  in its backpack, the storehouse or on the ground, and at least one feather (9 culls: P(none) = 3^-9). 13 hens, not
  9.2's 10: 10 gave 6 culls, so the 1e-4 bound did not hold (3^-6, about 1.4e-3). The jobs run on the test-sized base
  (the reloaded copy is put back first) with every grant marked done. As run: the 9 culls by tick 347, 8 feathers.
- Sabotaged, each failing the test: the starting pen without chickens; the older save's pair never spawned; the pair
  spawned at every pass (the flag ignored); the flag not saved; a pair spawned beside a chicken already kept; a
  destroyed settlement granted; `CHICKEN_CAP` 8; the breeding cap read as `SPECIES_CAP`; chickens not always lured;
  and the butcher culling into the breeding stock (an existing rule, checked to show the cull count is watched).
  9.3 lists no row for T10.
- Not covered by a GameTest: the director's call site (one line in `settlement`), the wait while the pen's chunks or
  entities are not loaded, a base with no pen, `BaseBuilder.build` setting the flag (a new base's pen has its pair, so
  a pass would only set it), and the yield over days (T13's live check: chickens and feathers per day).
- No config key (no toml change). No reflection outside the tests.

**T11 (2026-12-03): the trader buys arrows.** Built as 5.4, 6.10 and 6.11 say, with these details and differences
(the code is the truth):

- The budget: `TraderJob.packForTrip`, called by its plan at the storehouse as it sets out, unloads, then sets
  `arrowBudget = ArrowRules.tradeBudget(the base's arrows, Logistics.arrowTarget(), TRADE_BUY_MAX)`, the base's arrows
  being `Logistics.measure(ARROWS)`, the storehouse's and the quivers of the members at home, the one measure of 3.4
  (counted after its own unload, so what it carried home, the arrows it bought too, stays in the storehouse and is not
  taken off on the next trip; `home()` unloads as before, this is the second guard). It is saved with the job
  (`arrowBudget`; absent: 0), lowered by each purchase and set to 0 once the trader is home (or when a plan finds
  nothing to trade), so the dump's `workplace` line (", to buy up to N arrows") shows it only during a trip.
- Buying: `wanted` takes a plain `minecraft:arrow` result while the budget is above 0 and reads nothing else (no
  storehouse, no base state). `tradeOnce` still takes only one-price offers paid in emeralds, so the novice fletcher's
  16 for an emerald is bought and the master's tipped arrows (two prices) are not; a spectral or tipped arrow offered
  for one price is not bought either. Difference: "while the budget lasts" is read as "while it is above 0", so the last
  offer may take the base past the target by less than one offer's arrows (a budget of 20 buys two offers of 16). A
  strict reading (only an offer that fits) would leave a base 1-15 arrows short buying nothing at all.
- `TraderJob.tradeWith(villager)` (public, for the GameTest) is one `tradeOnce` with the trader's own sale and want
  rules plus the bookkeeping the trading loop had (the trip's totals, the goods the village buys) and the arrow
  purchase: the budget lowered and `arrowStats.bought` counted (a faction the campaign does not know is not counted).
  The static `tradeOnce` is unchanged (the existing trader test calls it).
- Flint and feathers: while the budget is above 0 (the base's arrows below the target as seen at home), `packForTrip`
  packs no flint or feathers; at or above the target it packs those above 32 each, as before. A trader carries only what
  it packed, so nothing else is needed at the village.
- The shortage line: `Logistics.arrowShortage` adds "the trader buys" while the base has a living trader (at home or
  away), after "the blacksmith fletches" when it has both: "... - the blacksmith fletches, the trader buys". Changed by
  the review (section 13, finding 4): only with a trading village known within its range and something to pay with.
- Test (`ArrowGameTests`, batch `arrows_trade`): `theTraderBuysArrowsFromAFletcher`, at `tradeOnce` level through the
  trader's `packForTrip` and `tradeWith` with no AI. The shortage line with neither, with a trader (" - the trader
  buys") and with both. A fletcher with a spectral and a tipped arrow for one emerald, the master's two-price tipped
  arrows, and the novice's 16 for 1. With 48 in an archer's quiver at home and the target less 80 stored, the budget is
  32, and the trader packs its 16 wheat and 6 emeralds but no flint or feathers (48 of each stored); an empty tag loads
  a budget of 0 and the saved one 32. With the storehouse then filled above the target it still buys 32 (two offers),
  then stops with 4 emeralds and the offer's stock left, the spectral and tipped offers unused, and its faction counts
  32 bought. Packing again, it leaves those 32 in the storehouse. Above the target the budget is 0 and it packs 16 flint
  and 16 feathers; with the storehouse and the quiver then emptied it trades nothing. With no arrows at home the budget
  is 128. A budget of 20 buys 32.
- Sabotaged, each failing the test (14 cases, each file restored and compared identical): the base's arrows measured
  again at the village (the budget recomputed in `wanted`, the 9.3 row: 0 arrows bought, not 32); the budget not lowered
  by a purchase (96 bought); the budget not saved (0 across a save); not loaded (an older save's trader has 32); the cap
  of 128 ignored (256 with no arrows at home); the storehouse alone measured (80, the archer's quiver not counted);
  flint and feathers packed below the target (16 each); never packed (0 above the target); `arrowStats.bought` not
  counted (0, not 32); spectral and tipped arrows bought too (spectral bought, no plain); the shortage line's "the
  trader buys" missing, and always there (in a base with neither); a strict budget, only an offer that fits (a budget of
  20 buys 16, not 32); no unload before the count (the trader still carries the 32 it bought; first caught at a
  precondition, then given its own check, which the rerun hit).
- Not covered by a GameTest: the trading loop itself (`trade`, a villager walked to; the existing trader test is at the
  same level), the plan's call to `packForTrip` at the storehouse, the budget zeroed at home, and the trips over days
  (T13's live check: `arrowStats.bought` and the trader's chat summaries).
- Left as it is (an open item, not T11's): the trader's other wants still look home from the village, gear through
  `FactionStorage.findBest` and bread through the base's rationing flag (section 1's knowledge leak, which this design
  does not copy).
- Suites: 1198 unit tests and 496 GameTests, all green in the fourth full run. The three before it each had one or two
  single failures, none of them an arrow test: `minerClearsAFloodedTunnelCell`, `stunStopsPlayerLikeNpc`,
  `aMinerTakesTheAmethystClusterItsTunnelUncovers` and the known `soldiersHoldOutOfReachOfAPlayerTheyCannotReach`; each
  passed twice alone, so they are noted as timing flakes (the machine was shared with another workflow's work).
- No config key (no toml change). No reflection in the test.

**T12 (2026-12-03): the docs.** Section 8's text was carried into README.md and BALANCE.md task by task, in its as-built
form (section 8 is the draft: flint, for one, comes from the storehouse's gravel at the blacksmith's workshop stand,
not "the miners' gravel"), so T12 consolidated rather than pasted:

- README.md: the starting stock's line and the unit-test line no longer read as a build in progress ("the first part
  of", "which the game partly reads already"); every rule of `ArrowRules` is read by the game.
- BALANCE.md: the Arrows section's heading and opening paragraph state the built rule with the owner's answers of
  2026-11-26 (512, the bow heroes' kit arrow, no off switch) and how the base keeps its arrows up; each bullet keeps
  the task label that points to its entry above. Section 8's compact draft was not pasted: the built bullets are the
  as-built form of each of its lines.
- `docs/factionclash-common.toml`: regenerated from the file the mod writes on first start (the run folder's copy moved
  aside, then a filtered GameTest run): identical to the committed copy, whose last arrow key (`war.arrowTarget`) came
  with T9, so it is unchanged.
- `docs/HANDOFF.md`: history item **20**, not 15 as the T12 row says (items 15 to 19 went to later requests before this
  one was built, and other docs cite them by number); section 5's entry "Archers use arrows up"; a section 6 bullet
  with what the live check must measure, what no GameTest covers and the open items; architecture map rows for
  `npc/Quiver`, `logic/combat/ArrowRules` and `combat/ResupplyGoal`.
- `docs/ROADMAP.md`: the row "Archers use arrows up; starting storehouses hold plenty (owner, 2026-11-25)" in Phase 1,
  status "built; live check with the lair energy round". `docs/design/README.md`'s entry likewise.
- Section 10 already held the owner's answers of 2026-11-26 (recorded with T1, 54420d7) and is unchanged. The request
  quoted at the top is now the owner's words as they wrote them, as HANDOFF and ROADMAP quote it (it was given with the
  spelling corrected).

## 12. Critique (2026-11-25)

An adversarial read of the first draft against the code, vanilla 1.21.1 and the owner's rules. The numbers were rerun in
the scratch model `designs/arrows/arrow_model.py` (session scratchpad, not in the repository).

| Changed | Why |
|---|---|
| Section 1: file:line for every fact; "13 call sites" replaced by the real list (7 `setAmmo` calls; three tests that assert the old rule); the bow hero fixture named as the tests make it (`fixtureDefinition(..., "bow", ...)`; there is no `fixture_bow`) | The first draft's list named classes that only build `Arrow` entities and missed the three tests that would go red. |
| No off switch: `war.arrowsUsedUp`, its test and its README sentence taken out of the build; asked as owner question 3 with "no switch" recommended | Off, it is a rule only NPCs get (never-used-up arrows for them, not for players), against the equal-treatment rule; the knowledge campaigns are the comparison baseline anyway. |
| Dormant heroes keep their kit arrow (6.7, T4) | The draft changed them while claiming "no change for heroes"; the code gives them one (`HeroEntity.java:499-500`). Whether hero archers should use arrows up is owner question 2. |
| Harming arrows are not shot at the undead (2.1, 2.2, `usable`) | Harming heals zombies and skeletons (`isInvertedHealAndHarm`), the commonest targets: the same fault as the Healing arrow the draft fixed. |
| Touch pickup and the sidearm swap live in `FactionNpc`, not in a job; `usesOtherTool` only stops `survival` from swapping back | `WorkGoal.free` pauses the job while the NPC has a target, so a job-side swap would never happen in a fight. |
| The below-16 trip and `ResupplyGoal` remember the arrows last seen at the storehouse | Otherwise an archer at 15 arrows walks to an empty storehouse at every patrol tick. |
| `RAID_STOCK` joins `GuardJob.run`'s raid-state list; a called-off stock stop goes to `STORAGE`; `RAID_RETURN`'s storehouse stop tops up | `run` forces every non-raid state to `RAID_TRAVEL`, which would skip the stop; a returning raider waited up to 6000 ticks for its home quiver. |
| One definition of a spare sidearm for the archer and the blacksmith | With "one more must stay stored" for the archer and "make one when none is spare" for the blacksmith, the last archer never got its sword. |
| The old-save grant runs on the director's pass, settlements standing only, with `arrowsOwed` for what does not fit | `FactionStorage` sees no chest in an unloaded chunk at load time, and `grantStarterSupplies` drops what does not fit (old storehouses are often full). |
| `FcAmmo` migration idempotent; its overflow drop waits for the first tick | The existing save test loads a tag twice; HANDOFF 5 forbids drops while an entity joins with its chunk. |
| `partyPower` shares the stock above the reserve in pick order; its effect stated (at most 0.25 of a soldier) | Each archer counted the same arrows; a bow is tier 1 like a stone sword. |
| The ranged hire needs 49 (the quiver after the bill) and the crafting target is always above 5 quivers (max with 5 × `quiverArrows` + 1) | A hire at 48 left the recruit at 47; with 5 × `quiverArrows` at or above `arrowTarget` (a `quiverArrows` of 64 gives 320 against 256) no arrow was crafted and no archer hired, for good. |
| The sweep fetches only arrows it can see; its GameTest negative is the 1200-tick window, its sight rule a unit test | An entity query found arrows behind walls (line-of-sight rule); a soldier targets any monster within 48 and its job pauses, so the draft's zombie case could not fail under its sabotage. |
| Trader: no "known village with a fletcher"; its test at `tradeOnce` level | Reports count trading villagers, not professions; the existing trader test works at that level. |
| Pen test through `spawnAnimals`; shooting tests with a backstop and arrows counted by UUID | No GameTest builds a 49 × 49 base on a 24 × 24 platform; arrows fly past the 29-block spacing. |
| Chicken cap kept at 16, with its reason; the flock settles at about 12 with 8 culls a day from day 3 | "Reaches its cap by day 3" was not so. 12 gives the same yield only with a prompt butcher; waiting hens count against the cap (`AnimalCarerJob.java:252`), and with half a day of delay 12 gives 6.7 a day, 16 still 8. |
| An older save's pen gets the breeding pair once; chickens always lured | Its pen has no chicken and the carer lures only species kept (and cows and pigs), so an older save had no feather source and would never fletch. |
| Numbers: damage 4 (bow, 3 a quarter of the time) and 5 (crossbow); full leather is 7 points; weekly use 330-440 (so 512 is 1.2-1.5 weeks); hero health about 120 at level 1; flint by hand about 3 minutes; tick-time baseline 5.8-8.8 ms | Rerun from the code and the logs (`knowledge.md` 12). The 512 conclusion stands. |
| "Like the withdrawal ... within 4 blocks" corrected to a new rule; scope table 0.1; the fletcher question made a decision with a live trigger (9.4 item 8); T3 sized L | `WithdrawGoal` has no such check; the owner asked for two things and the additions should be named; the question slots went to decisions the owner must make. |

## 13. Review (as built)

The review of 2026-12-03 read the arrows commits (T1 to T12) against this design, vanilla 1.21.1 and the owner's
rules, and sent eight findings. Each was checked against the code. Each real one got a test that failed on the code as
reviewed, then the fix, then the test passing; the fixes were then broken one at a time to see their tests fail
(sabotage). The owner's answers of 2026-11-26 (section 10) are unchanged.

| # | Finding | Verdict | Fix (the code is the truth) | Test (failed first, then passes) |
|---|---|---|---|---|
| 1 | Infinity treats a tipped arrow with no effect as plain | **Real.** Vanilla's `infinity.json` sets the ammo use to 0 only when the ammo is the item `minecraft:arrow`, and NeoForge's `ArrowItem.isInfinite` spares nothing more, so a Water or Mundane arrow costs one a shot from an Infinity bow. `ArrowRules.kind` classes such an arrow `PLAIN`, and the keep, the top-up and the quiver count took it as the free arrow: the archer could keep a Water arrow as its one and pay an arrow every shot | `Quiver.free(npc, arrow)` (a shot of it costs 0 with its ranged weapon, by `Quiver.cost`, vanilla's rule) and `Quiver.freeCount`. An Infinity archer's quiver counts its free arrows (`GuardJob.carriedArrows`), its top-up takes a free arrow for its one, and its keep holds one free arrow and every arrow it pays for besides (`Job.keptPerSlot`) | `infinityKeepsARealArrowNotATippedOne` (red: "its quiver counts 17, not its 16 arrows") |
| 2 | A crossbow fires backpack arrows over a load it will not shoot | **Real.** A crossbow loaded (`CHARGED_PROJECTILES`) with a Healing arrow, Harming at the undead or a firework: `Quiver.has` counted the backpack, so the ranged goal charged and fired backpack bolts over the load. A player's crossbow fires what it holds and cannot be charged over it | Option (a) of the review: such a load blocks the crossbow. `Quiver.has` reads only the load of a loaded crossbow, `Quiver.draw` returns nothing over it, and `Quiver.loadBlocks(weapon, target)` names the case: the crossbowman is out of arrows for that target and draws its sidearm (3.3). A mid-fight run is not made for it (`GuardJob.wantsResupply`: arrows from the storehouse cannot be shot over the load), and a raider with such a load and no sidearm is spent | `aCrossbowmanWithALoadItWillNotShootDrawsItsSidearm` (red: "20 ticks into the fight it holds 1 minecraft:crossbow, not its sword"); `aCrossbowLoadsOneArrow` changed (red: "a crossbow loaded with a Healing arrow has something to shoot") |
| 3 | A bow breaks mid-fight and the archer stays bare-handed | **Real.** With tool wear on, each shot wears the bow (`wearWeapon`); when it breaks the hand is empty, and `Quiver.armForFight` drew the sidearm only with no arrow left, so an archer with arrows and a sword fought with its fists. The review's other half, that the ranged goal should need a bow or crossbow in hand to shoot, already held (`NpcRangedAttackGoal.armed`) | An empty hand in a fight takes up what it would fight with, as a player picks another hotbar slot: its bow when it has an arrow and no enemy within its kite distance (or no sidearm), else its sidearm, else its bow. `Quiver.canShoot` (a bow or crossbow and an arrow for it) is what the spent rule reads, so a raider whose bow broke and that has no sidearm is spent | `aBowThatBreaksMidFightGivesWayToTheSidearm` (red: "20 ticks after its bow broke it holds 0 minecraft:air with 19 arrows and a sword in its backpack") |
| 4 | The shortage line names roles, not what they can do | **Partly real.** The blacksmith half is real: "the blacksmith fletches" was added with a living blacksmith whatever was stored. The trader half is partly wrong: the review said the trader buys only with emeralds, but its budget (`tradeBudget`) does not read emeralds and it sells its packed goods at the village first. The trader's real gaps are no trading village known within its 320-block range (it never sets out) and nothing to pay with | `ArrowRules.shortageClauses` (unit-tested): "the blacksmith fletches" with feathers and flint, or gravel to dig flint from, stored; else "the blacksmith has no feathers to fletch with", "... no flint or gravel to fletch with" or "... no feathers and no flint or gravel to fletch with". "the trader buys" with a trading village known within range (`TraderJob.nearestVillage`, one definition with the trader's own) and something to pay with (`TraderJob.canPay`: emeralds, or 8 of a good it sells above what the base keeps, never flint or feathers, no food while rationing; or a trip already under way); else "the trader knows no village to buy from" or "the trader has nothing to pay with". Sticks are not checked (planks and logs count), nor what a village buys, which is known only on the trip | `theShortageLineSaysWhatTheBaseCanDo` GameTest (red: "with nothing stored: ... - the blacksmith fletches") and unit test; `theBlacksmithFletches` and `theTraderBuysArrowsFromAFletcher` changed |
| 5 | The council drafts a dry archer with no sidearm, who leaves on the first march tick | **Real** (T8 recorded it as a gap). 6.2 counted it at its fists; T7's spent rule sent it home on its first `RAID_TRAVEL` tick, so the party marched one short of its plan | `FactionDirector.party` leaves out a pick that would be spent (`GuardJob.spentRaider`, with its share of the stock), after handing the storehouse's spare sidearms (`GuardJob.sidearms`) in pick order to the ranged picks that stop there with none. The council plans its party from the soldiers fit to march by the same size rule (`Intel.partySize`); with none fit it does not raid and says why ("no raid: N of the M soldiers it could send have no arrow and no sidearm to march with"). An operator's raid sends those fit, or says none is | `aDryArcherWithNoSidearmStaysHome` (red: the council sent "[s1, s2, bare]"); `aDryArcherCountsItsSidearm` changed (red: "[iron, s1, bare]") |
| 6 | `armForFight` does not handle an empty main hand: (a) a broken bow, (b) a broken sidearm | **Real**, both. (a) is finding 3. (b): a sidearm that breaks while the bow waits in the backpack leaves the hand empty, and only a sidearm in hand gave the bow back, so it fought with its fists with a bow and arrows in its backpack | The same empty-hand rule as finding 3 | `aBrokenSidearmGivesTheBowBack` (red: "20 ticks after its sword broke it holds 0 minecraft:air, its bow in its backpack") |
| 7 | `ResupplyGoal.dryAt` is never cleared | **Real.** A later fight with the same target (a player, a long-lived NPC) after the storehouse was refilled got no run | `dryAt` is forgotten once it has an arrow for that target again (`Quiver.has`, read in `canUse`). No timer: the stock seen of 0 already stops runs to a storehouse it found empty | `aDryRunIsForgottenOnceItHasArrows` (red: "dry again with 100 arrows seen in its storehouse, it did not run there") |
| 8 | `stowedWeaponSlot` takes the first bow, not the best | **Real.** An archer that picked up a plain bow (touch pickup, a raid) took back the first bow in its backpack, not its own enchanted one; the council's bow tier and the keep read the same slot | The best by `Job.gearScore` (tier, enchantments, less for a worn one), the first of equals. `Quiver.rangedWeapon` (the role's bow or crossbow in hand, else the best stowed) is the one weapon `has`, `free`, `freePlain` and the spent rule read | `theArchersOwnBowComesBackNotALootedOne` (red: "with its sword in hand its bow is read from slot 0, not its Power bow's 9") |

**Equal treatment.** Every fix applies vanilla's own rule to the NPC as it applies to a player: Infinity's ammo use
(finding 1), a loaded crossbow that fires only its load (2), a broken item that leaves the hand empty and the next one
taken up (3, 6), the shot's cost and pickup untouched. No rule was added for NPCs only.

**Sabotaged, each failing its test** (the file backed up, the rule broken, the test run, the file restored and compared
with `cmp`): the spent picks kept (the council sent the dry archer); an empty hand in a fight not taking up the sidearm
(it held nothing 20 ticks after its bow broke); the empty hand ignored (it held nothing after its sword broke); the
quiver counting every arrow, not the free ones (17, not 16); the keep reading `special` again (it kept the Water arrow
as its one; this first run was not caught, since the visit's top-up took the missing arrow back, so the test now reads
the keep before the visit as well, and the rerun failed); `has` ignoring the load; `draw` shooting over the load (a
bolt went over the Healing load); `dryAt` never forgotten (no second run); the first bow, not the best (slot 0); the
trader's means ignored ("the trader buys" with nothing to pay with); and, in the unit test, the blacksmith's clause for
nothing stored given for flint alone.

**Ranged parity (note of 2026-12-03).** The owner said yes to ranged parity on 2026-12-02 ("yes to all",
`vanilla_coverage.md` section 6, Q2): an NPC's arrows fly at a player's speed and range, a bolt at a player's 3.15,
and Multishot fires 3 bolts. It lands with the TNT expert (wave 2B), where it is judged with the launch table, so that
raids gain as walls do. Until then this round's rules stand: one bolt a Multishot shot (2.2, 6.13, T4), shots within
16 blocks for a bow and 20 for a crossbow, at 1.6 and 2.2.

**The 48-block target search (`strategic_buildings.md` 4.8).** Today, and unchanged by this round, an archer or
crossbowman shoots only its current target, and only within 16 blocks (bow) or 20 (crossbow) with a line of sight
(`NpcRangedAttackGoal`); a target farther off is walked toward, not shot. That target is not always the pick of the
48-block search (`FOLLOW_RANGE` 48, the `NearestAttackableTargetGoal`s): being hurt (`FactionHurtByTargetGoal`), the
defence alarm (inside the alarm box) and the airborne-hero goal set it too, and focus fire (`NpcRangedAttackGoal.focus`)
switches to a weaker enemy it sees within its shot range. So "an archer shoots only what its 48-block search picks" is
not today's rule. What keeps 4.8's standoff is the shot range: 16 or 20 blocks, far inside the 48.5 between the band
and anyone on the home tower, and the scout neither attacks nor enters the alarm box. Ranged parity takes that gate
away (an arrow flies as far as a player's), and focus fire's range is the shot range, so ranged parity must settle it:
keep every shot, focus fire included, on targets within 48 blocks (the follow range), or settle 4.8's standoff anew.

**Tests.** New GameTests (`ArrowGameTests`): `infinityKeepsARealArrowNotATippedOne` (batch `arrows_infinitykeep`),
`aCrossbowmanWithALoadItWillNotShootDrawsItsSidearm` (`arrows_jammed`), `aBowThatBreaksMidFightGivesWayToTheSidearm`
(`arrows_bowbreak`), `aBrokenSidearmGivesTheBowBack` (`arrows_swordbreak`), `theArchersOwnBowComesBackNotALootedOne`
(`arrows_ownbow`), `aDryArcherWithNoSidearmStaysHome` (`arrows_party2`), `aDryRunIsForgottenOnceItHasArrows`
(`arrows_resupply2`) and `theShortageLineSaysWhatTheBaseCanDo` (`arrows_shortage`). New unit test
`ArrowRulesTest.theShortageLineSaysWhatTheBaseCanDo`. Changed: `aCrossbowLoadsOneArrow` (a Healing load is nothing to
shoot and no bolt goes over it), `aDryArcherCountsItsSidearm` (the bare archer is no pick), `theBlacksmithFletches`
(with nothing stored the clause says so) and `theTraderBuysArrowsFromAFletcher` (the clauses read by pattern).
**Suites.** 1199 unit tests (1198 + the new one) and 504 GameTests (496 + the eight above), all green in the first
full run after the fixes: no test failed, so none was rerun and no flake was seen.

**Open (for the owner and the live check, T13).**

- A crossbow holding a load it would not shoot stays blocked until that load goes. A player can clear such a load by
  firing it at the ground or a friend; firing it off at no target is left to the owner. Fireworks in crossbows stay
  out (6.13), so a crossbow given one is blocked the same way.
- A dry pick that is handed a spare sidearm is counted at its fists in the party's power until it takes the sidearm at
  its stock stop (a cautious count: the sidearm's tier/4 is left out, 0.25 for a stone sword).
- The shortage line does not check sticks or what a village buys.
- Ranged parity and the 48-block gate, above (wave 2B).
- None of these fixes has run in a multi-day campaign yet; the live check (T13) watches them with the rest.
- No config key (no toml change), and no reflection outside the tests.
