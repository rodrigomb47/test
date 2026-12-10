# No mercy: the audit of mercy mechanics

**Status: an audit, docs only; nothing is built (2026-12-10).** It applies the owner's standing rule of 2026-12-10
(HANDOFF item 24) to the code and to every design document except the big moves, which
`docs/heroes-v2/notes/big_moves.md` handles in its own round (section 7 lists only contradictions with it). Code lines
are those of commit 833ab53; the source has not changed since (HEAD a4d0783 changed only big-move files). Doc lines
are those of a4d0783. `S` is `src/main/java/com/factionclash` (the GameTests live in `S/gametest`), `T` is
`src/test/java/com/factionclash`. A doc cite reads file, section, line (`trapper.md` 3.2:379); in `docs/HANDOFF.md`
the section is the item number (`HANDOFF.md` 24:426); README.md, BALANCE.md and the kit sheets are cited by line
alone. The owner's words are quoted only verbatim; the lead's readings
are labelled as such. Every change and number proposed here is PROPOSED until the lead accepts it and a later round
builds it. The ids R1 to R152 are those of the audit's working list (two verifiers, a critic and a gap sweep: section
8), kept so each verdict can be traced; NM1 to NM10 are what goes, LC1 to LC28 the lead's calls, C1 to C6 the
conflicts, NM-T1 to NM-T9 the build tasks.

---

## 0. Status

### 0.1 The owner's rule

The owner, on 2026-12-10, after answering the big-moves questions of item 22 (`HANDOFF.md` 24:426-428, verbatim,
typos kept):

> "Also i dont want any mercy mechanics, like waitibg for someone to be ready for defense to use something, any battle
> resource should be used regardless of enemy dense condition and readiness"

"dense" is read as "defense" (`HANDOFF.md` 24:428).

### 0.2 The reading

The lead's reading (`HANDOFF.md` 24:430-437, the lead's words): a standing rule for every fight, NPCs, heroes, lairs
and bosses alike: no rule holds back, delays, softens or refuses a battle resource (an attack, a raid, a siege tool,
a hero's move, a big move, a lair's monsters) because of the enemy's state: "not ready, not warned, not sheltered,
unable to dodge, asleep, away, newly started or weak". What stays: fixed properties of a resource (a move's cast time
and visible tell; the magic circle and the rising sound the owner asked for in item 22), costs and cooldowns, the
player-like rules (walking, breaking at player speed, line of sight, knowing only what was seen) and equal treatment.
"A leader weighing its own chance of winning before it commits is its own interest, not mercy, and stays."

The one test this audit applies (the audit's reading, for the lead): a rule is mercy when its condition is the
enemy's state (ready, warned, sheltered, able to dodge, reach or answer, newly started, weak, few, beaten, fleeing,
factionless) and its effect holds a battle resource back. A rule whose condition is the attacker's own state, the
resource's own fixed property or what the attacker knows is not mercy, even when it happens to help the enemy.

### 0.3 The classes

| Class | Meaning | What happens to it |
|---|---|---|
| M | mercy: waits for, spares, softens or refuses a battle action because of the enemy's state | goes (section 2) |
| F | a fixed property of the resource, the same whatever the enemy does: cast time, tell, cost, cooldown, a cap on its own use | stays (4) |
| P | the attacker's own prudence: it weighs its own chance of winning or its own losses | stays (4); one that reads the enemy's defence is shown to the lead (3) |
| O | an owner decision, its HANDOFF item quoted | stays unless the lead and the owner decide otherwise; conflicts in 5 |
| R | a player-like or knowledge rule: walking, player speed, line of sight, knowing only what was seen, news carried home, equal treatment | stays (4) |
| E | an engine or performance limit: unloaded chunks, tick budgets, caps | stays; reported when it favours one side (4, 3) |
| X | borderline: the audit cannot decide alone | the lead's call (3) |

### 0.4 How the audit ran

Two verifiers judged 152 candidate rules found by sweeps of the code and the docs; a critic read both and named
gaps; a gap sweep searched what the sweeps had not read. The writer opened every cited line (code, docs and the
vanilla 1.21.1 sources), settled each disagreement (8.1) and verified every gap-sweep finding (8.3), so no unverified
finding is left for the lead. Nothing was run: no build, no tests, no server.

### 0.5 The lead's acceptance (2026-12-10)

The lead accepts NM1 to NM10 and the defaults of LC2, LC4 to LC13 and LC19 to LC28; NM-T1 to NM-T8 build them after
the art round. Three points went to the owner on 2026-12-10, each with its default, which stands until they answer:
LC1 (does item 24 end item 14's hard defence; default (b), item 14 stands), LC3 (may a faction raid a base no focused
recon has seen; default (a), no) and the prudence rows LC14 to LC18 (a leader comparing its force with the defence its
scouts saw before it raids; default keep). The owner was also told that LC2 moves their date for the undead's half
damage forward, and that NM7 removes the lead's come-back rule (C5) unless they want it kept.

---

## 1. In short (for the owner)

- **Wars start at once.** Today no faction raids or counter-attacks until a day and a half after the start. That wait
  goes: a faction raids as soon as its scout's report says it can win. Lairs no longer wait a day and a quarter after
  they appear: a lair raids as soon as it has 4 monsters and senses a settlement.
- **Nobody is spared for being beaten or running.** A hero with high honour no longer lets a fleeing enemy hero go
  (Hinae and Natsuho do so today). The planned leader rules that spared a faction that just lost a base, and that kept
  some leaders from raiding before day 3, are taken out before they are built.
- **No shield for having no faction.** A player without a faction who hits a hero is fair game for its moves and its
  summons, as they already are for soldiers.
- **Heroes may stay out of reach.** A fighting hero no longer has to come back within 4 s when its enemies cannot
  reach it; its own air budget and move limits still bring a flyer down. The 4 s rule was the lead's addition, told
  to you with the mobility answers of 2026-11-12, not your words; it goes under this rule unless you want it kept.
- **Design text that left raiders a counter goes**: the trap plan's extra rules that kept a dry wall cell for the TNT
  breach, the suffocation trap's "no counter" reason, and a levitation rule that spared a fall.
- **What stays**: cooldowns and raid intervals, cast times and the warnings you asked for (the magic circle and the
  rising sound), walking and breaking at player speed, knowing only what scouts saw, and a leader weighing its own
  chance before it raids.
- **One question for you** (3.1): does this rule also end the "hard defence" of item 14? Today a main base gets a
  defence only with the attack tool that counters it, lairs buy no spiders or creepers, and raiders cannot mine a
  base's walls. Until you answer, those stay as you decided.

---

## 2. What goes

Each row is class M. "Unbuilt" means the rule exists only as code no game system calls yet, or only in a design.

| Id | Where | What it does today | What it becomes | Tests that pin it | Risk |
|---|---|---|---|---|---|
| NM1 | The first war's gate (R1, R78, R122): `S/logic/campaign/ReconRules.java:97-99` (`nextRaidAt`), `:139-141` (`counterWindow`); `S/campaign/FactionDirector.java:879-882` | Before any raid, every faction's first raid, counter-attack and ordinary recon order waits until the campaign's start plus one raid interval (36000 ticks, 1.5 days; `S/config/FCConfig.java:199`), whatever the enemy does | `nextRaidAt` returns `startedAt` while `lastRaidAt` is 0 and `lastRaidAt + interval` after it; `counterWindow` drops `now - startedAt >= interval`. A first raid still needs a fresh focused recon and the odds (LC14) | `T/logic/campaign/ReconTest.java:166, :242-258`; `T/logic/leader/LeaderBiasesTest.java:74-77` (reads the source text; goes with NM4); GameTests that silence the council with `startedAt = now` also set `lastRaidAt = now`: `S/gametest/ReconDirtGameTests.java:68`, `ReconOrderGameTests.java:145, :462`, `ReconTripGameTests.java:106`; `noUrgentReconBeforeTheFirstRaid` (`ReconOrderGameTests.java:454`) is rewritten | First raids come one recon trip after the start, not after day 1.5, while settlements still build their walls; measured in NM-T9. In GameTests the gate is today the only thing that keeps a test faction's council quiet (`S/gametest/GameTestBases.java` sets neither `startedAt` nor `lastRaidAt`), so NM-T2 adds a scaffolding stamp |
| NM2 | The lair's first-raid wait (R2, R46, R79, R124): `S/campaign/BaseBuilder.java:386`; `S/campaign/LairRuntime.java:580` | A new lair's raid clock is stamped with its build tick, so its first raid waits `war.lairRaidIntervalTicks` (30000, day 1.25) though it starts with monsters | The build stamp is the build tick minus `war.lairRaidIntervalTicks`: the lair raids once it has 4 monsters and senses a settlement (`LairRuntime.java:580-585`). `S/gametest/GameTestBases.java:158` keeps stamping `now` (test scaffolding that keeps test lairs from raiding mid-test) | none pins the build stamp; `LairGameTests` and `LairSpireGameTests.java:369, :386` set their own; the T9 expectation "the first raid 30000 ticks after the building" (`HANDOFF.md` 6:1785-1786) changes | The first lair raid comes when the lair first senses its settlement (model: day 0.55 and 0.69, `lair_energy.md` 0:47), with 2 or 3 monsters; see LC2 |
| NM3 | The leaders' mercy rule (R3, R38, R76, R107): `S/logic/leader/LeaderBiases.java:358-361`; `S/logic/leader/Temperaments.java:43-44, :111-112` | Unbuilt (no director reads it, `LeaderBiases.java:18-22`): a leader with honour 0.7 or more, or a gentle giant, spares a faction that lost a base in the last day | `sparesBeaten` and the `ALWAYS_SPARES` flag go; the gentle giant's row keeps "helps allies defend" | `T/logic/leader/LeaderBiasesTest.java:176, :371, :412-416`; `T/logic/leader/TemperamentsTest.java:29-48` (each row's text equals `HEROES_V2.md` Appendix A), `:92` | None in play. The row text and Appendix A change in one commit; Appendix A is the art round's file (NM-T1 waits) |
| NM4 | The leaders' first-raid delay (R4, R47's first half, R77, R123): `S/logic/leader/LeaderBiases.java:30, :127-136`; `S/logic/leader/Temperaments.java:45-46, :125-127` | Unbuilt: a leader's first raid waits 0.5 to 1.6 raid intervals from the start by its honour and caution (`HEROES_V2.md` 5.5:724); an ancient sage's never before day 3 (48000 ticks) | `TODAY_FIRST_RAID_INTERVALS`, `firstRaidIntervals`, `firstRaidTicks` and `NO_RAIDS_BEFORE_DAY_3` go; the sage's row keeps "coalition builder". The raid interval multiplier (5.5:723) stays: a tempo after the leader's own raid (F) | `LeaderBiasesTest.java:74-77, :150, :188, :346, :419`; `TemperamentsTest.java:29-48, :93` | None in play; the same Appendix A tie as NM3 |
| NM5 | Honour lets a fleeing hero go (R5, R37, R73, R106): `S/logic/hero/TargetRules.java:22-23, :64-67`; `S/combat/HeroTargetGoal.java:55-61`; `S/logic/hero/EscapeRules.java:145-146, :369-371, :462-469` (no game caller) | Live: a hero with honour 60 or more drops, and never picks, an escaping enemy hero. Both shipped heroes qualify: Hinae 75 and Natsuho 65 (`src/main/resources/data/factionclash/heroes/hinae_shirasuzu.json:72`, `natsuho_komezaki.json:81`) | The threshold, the drop and the EscapeRules honour helpers go: every hero pursues an escaping hero as far as its leash and legs allow, as soldiers already do. The escaper keeps every mobility (owner, `MOBILITY_AND_WORK.md` 19.1:1723) | `T/logic/hero/TargetRulesTest.java:81`; `T/logic/hero/EscapeRulesTest.java:332-336`; a new GameTest: an honour-90 hero chases an escaping enemy hero | Escaping heroes are caught more often; escape stays decided by mobility. Natsuho and Hinae change at once |
| NM6 | A factionless attacker is spared (R39 and critic gap 3): `S/hero/HeroForms.java:54-72` (players at :61-62; the target fallback at :71 is never reached for a player); `S/hero/HeroSummons.java:193-194, :288-327` | A player with no faction is never a hero's enemy (`S/combat/CombatRules.java:80-86`; `S/campaign/Diplomacy.java:20-22` needs two factions). They can strike a hero, which turns on them (`S/npc/FactionNpc.java:203`), yet its moves pass through them (`S/hero/entity/HeroProjectile.java:193`, `S/hero/HeroEffects.java:100`), and its summons, whose target goals are all replaced (:193-194), never answer anyone `HeroForms.enemy` does not count | A player is also the hero's enemy while they are its current target or hurt the hero, its summons or its side within the last 10 s (PROPOSED); `SummonTargetGoal` also takes the summon's and its hero's last attacker. Bystanders (`HeroForms.java:44-51`) stay untouched | none today; new GameTests: a factionless player who strikes a hero is hit by its next move and attacked by its summons; one who never struck stays untouched | A factionless player loses a shield they had only by having no faction. Soldiers already answer them (`S/combat/FactionHurtByTargetGoal.java:17-35`) |
| NM7 | The fight-reach clock and the come-back (R44, R75, R128; gap sweep G4): `S/logic/hero/BossRules.java:1182-1184, :1200-1235`; `S/hero/HeroFightMobility.java:66-67, :499-541`; `S/combat/HeroComeBackGoal.java`; `S/hero/HeroEntity.java:231-232`; `S/logic/hero/FightMobility.java:203-219`; `S/logic/hero/MobilityRules.java:919-936` | While fighting, a hero may spend at most 4 s (`REACH_LIMIT_TICKS`) more than 3 blocks above every engaged enemy, or on ground none of them can reach, then must land or walk back; the pure rule also counts deep water after 4 s and lava after 2 s (not wired in) | The clock, `aboveReach`, `outOfReach`, `comeBack` and `HeroComeBackGoal` go. Stays (F): the air budget per take-off, at most 3 light ranged moves per take-off (`FightMobility.java:28`), air poise and the fight ceiling of 6 above the ground or the highest enemy (`BossRules.java:1179-1197`); the bow answer (LC19) | `T/logic/hero/BossRulesTest.java:488, :581`; `T/logic/hero/FightMobilityTest.java:112-128`; `T/logic/hero/MobilityRulesTest.java:631-650`; `T/logic/hero/HeroLinksTest.java:414`; `S/gametest/HeroFightMobilityGameTests.java:100, :317, :341, :349, :354` | A flyer or climber can stay out of a swordsman's reach until its own budget ends. The dragon's perch (unbuilt) can be arrow-proof for up to 8 s (`BOSS_HEROES.md` 5.3:1204, :1232); if her perch rises once the reach clause goes, an NPC's swing (about 2 blocks up, 12:1968-1972) reaches less than a player's: an equal-treatment gap to close on the NPC side |
| NM8 | The lead's combination check (R10 and R110, split): `trapper.md` 0.4:95, 3.2:379-387 (part 2), 3.5:588-589; `strategic_buildings.md` 2.3:290; `vanilla_coverage.md` 5.2:1168; `ROADMAP.md` Phase 3:102 | Design only (PROPOSED `logic/war/DefenceCheck`): a main-base defence is refused if, with the others, it leaves a raid no working counter; its rules keep lava within 3 of a gate that does not burn and refuse a lava moat until raiders carry water buckets | The check and those two rules are struck; a main-base defence then needs only its own counter (pairing part 1). The full obsidian ring (owner, item 19 question 4) and powder snow until boots (TK4, `trapper.md` 3.3:460) are pairing part 1 and go to LC1 | none (unbuilt) | A main base may stack defences that together stop a TNT breach; the raiders' other tools and LC1 decide |
| NM9 | TX1's "no counter" ground (R11, R111): `trapper.md` 3.3:499-501 | The suffocation trap is out because it "kills with no counter in a fight" (a lead default shown to the owner on 2026-12-03 and not overruled, `HANDOFF.md` 19:329-331) | The no-counter ground is struck; TX1 stays out on its other ground, scope (`vanilla_coverage.md` X12 does not plan falling blocks) | none (unbuilt) | none in play |
| NM10 | Levitation that spares a fall (R48, critic gap 2): `docs/heroes/HERO_FORMAT.md` B.1:2318; `docs/heroes-v2/BOSS_HEROES.md` 5.3:1207 | The format says levitation is "not renewed until the receiver has landed, so zones and multi-hits cannot lift anyone into fall damage"; end_gravity repeats it ("nobody falls far"). The code already renews: `S/hero/HeroEffects.java:197-198` calls a plain `addEffect`, and vanilla renews an effect of the same level with a longer duration (`MobEffectInstance.update`, :151-154) | Strike the non-renewal and its motive in both docs; keep the cap of level I for 3 s (`S/logic/hero/HeroCatalogue.java:441`) | none (no code change) | The docs match the code; a zone can keep a receiver up and let it fall (owner, item 11: heroes may "push someone of a cliff") |

Notes on the table:

- **NM1, why this form.** The smaller change `nextRaidAt = lastRaidAt + interval` fails: with `lastRaidAt` 0 it gives
  tick 36000, today's gate (R122). With the sentinel, `intervalOver` is true from the start, so the council raids at
  once on a good recon; `counterWindow` needs `!intervalOver`, so before the first raid it stays shut and nothing is
  lost: the ordinary window is open. Dropping its `startedAt` clause matters after an early first raid: today a faction
  that raided at 0.3 of an interval could not counter-attack before the start plus a full interval.
- **NM2, why this form.** `lastLairRaid = 0` does nothing in a fresh world: starting lairs are built near tick 600,
  and `t - 0 < 30000` holds to tick 30000 (R2). A stamp below zero is safe: the other readers are the save
  (`S/campaign/BaseState.java:324, :427`), the raid's 24000-tick end check, read only while a raid is out
  (`LairRuntime.java:549`), and the dump's `lairLastRaid` (`S/command/FCCommands.java:655`), which no tool reads.
- **NM3 and NM4** are unbuilt, so nothing changes in play; they go now so the director's leader wiring (task L3 of
  `HEROES_V2.md`) never builds them.
- **NM7** keeps everything that bounds a hero's own mobility the same against every enemy (the class F rows of 4). The
  rule it removes is the lead's, not the owner's (C5).

---

## 3. The lead's calls

### 3.1 One question for the owner (LC1)

**LC1. Does item 24 end item 14's hard defence?** Four rules hold a resource back until the other side can answer it,
and each hangs on the owner's item 14 ("Its fine to keep a hard defence, i believe as more tools and hero presence are
introduced things will change", `HANDOFF.md` 14:127):

- the main-base pairing (R9, R90, R114, R115, R116): a main-base defence (traps within 16 of the walls, faced gates, a
  full obsidian ring, powder snow until raiders carry boots) waits for the attack tool that counters it (owner, items
  17.4 and 19, questions 1 and 4: C2);
- raiders never break a base's planned blocks (R15, R43, R84): `S/combat/Reach.java:61-65` (`return false; // a
  faction's own building`), though a player can pickaxe the same wall; the pickaxe breach is TP8, unbuilt;
- lairs buy only zombies and skeletons, "the kinds walls stop today" (R53, R112):
  `S/logic/campaign/LairRules.java:210-225`; `lair_energy.md` 0:58-61; `HANDOFF.md` 23:423-424;
- every attack-side tactic (pearls over a wall, scaling, a raider's lava pour, TP8, a TNT cannon) waits for the
  owner's pick (R14): `breaching.md` 13:538-540; `HANDOFF.md` 18:303-304.

Options: (a) item 24 ends them all: main-base defences land at once, raiders may mine planned blocks at player speed
(TP8 brought forward), lairs buy spiders and creepers, and the tactics become the lead's to build; (b) they stay as
the owner's balance choice, since a strong defence used fully is itself a resource; (c) item 24 ends the pairing and
the lair's kinds (both wait for the other side's readiness) while TP8 and the tactics stay the owner's pick.
**Default: ask the owner this one question; until they answer, their decisions stand (b).** The letter of item 24 covers
the pairing (a defence waits for the attacker to be ready), but item 14 expects the hard defence to soften as tools
arrive, and lifting the pairing alone would harden it further; only the owner can weigh that.

### 3.2 Calls on live code

| Id | What and where | Options | Default |
|---|---|---|---|
| LC2 | The undead's half damage (R8, R52, R89, R113): zombies and skeletons, the Hollow's only raiders, deal half damage to NPCs and full damage to players (`S/event/FCEvents.java:119-121`; `S/combat/CombatRules.java:46-49`); pinned by `S/gametest/FCGameTests.java:460-462` | (a) end it now, with NM2; (b) keep it until structure raids start, the owner's date (C3) | (a): it softens a resource by the target's kind and weakness; the owner already agreed to end it ("yes to all", `vanilla_coverage.md` 6:1405-1408); tell them it moves their date, and measure the early lair raids with NM2 in NM-T9 |
| LC3 | Blind bases (R16): a base no focused recon sees backs off up to 48000 ticks and may never be raided (`S/campaign/FactionDirector.java:945-965`; `S/logic/campaign/ReconRules.java:43-45, :165-170`; the cap is a time, not a count) | (a) keep item 15's letter; (b) after several failed recons, raid on the reserve's worst case | (a), and ask the owner: their words "Only estimate enemy defence when the scout ... makes a report" (`HANDOFF.md` 15:136-137) do not say an unseen base is never attacked (C4) |
| LC4 | The opening gap's phase (R40, R98, R125's first half): a fight's opening gap is drawn with phase 1 forced (`S/logic/hero/MoveSelector.java:171-186`, draw :195-199), so a hero restarting a fight in phase 2 or 3 waits 1.5-2.5 s instead of 1.0-2.0 or 0.6-1.5; the motive is the target's (`MoveSelector.java:26-31`; `HEROES_V2.md` 6.14:1333-1336; `ARTIFACTS.md` 0:83-85) | (a) draw from the current phase and reword the motive; (b) keep; (c) drop the opening gap | (a): the gap stays as the hero's own tempo (basic attacks go on, 6.3:955-962); (c) would contradict big_moves (7) |
| LC5 | The intro (R41, R83, R125's second half): in its first fight each day against a person, a hero plays a 1.0-1.5 s intro with super armour and half damage taken, making no move and no basic attack (`S/logic/hero/BossRules.java:936-961`; `S/hero/HeroBoss.java:511-516`; `S/hero/HeroCombat.java:386`), and the opening gap counts from its end (`HeroBoss.java:962`) | (a) count the opening gap from `fightStarted`; (b) also drop the intro's half damage; (c) keep | (a): the intro is a fixed presentation the owner sees once a day; only its adding to the wait reads as a delay |
| LC6 | Stun immunity (R45, R82, R126): after a stun the receiver is immune to new stuns from anyone for twice its length (`BossRules.java:1088-1098`; `S/logic/hero/StatusBook.java:489-512`) | (a) keep (F) and reword "cannot be chained" in `HEROES_V2.md` 6.14:1327-1330; (b) remove | (a): it applies to every receiver alike, like vanilla's hurt cooldown, and caps the stunner's own tool |
| LC7 | Give-up graces (R42, R127, R148): soldiers away from home wait 1200 ticks for a way to a target, then ignore it for 1200 ticks by time alone (`S/combat/Pursuit.java:66-71, :731-746`); a hero's unreachable clock also runs while it works its way in (`HeroBoss.java:858-870`: anything but CHASE counts) | (a) keep the give-up, clear the ignore once the target is reachable, count the hero's 30 s only in HOLD; (b) keep as is | (a): the give-up is the raider's own budget (P); the two graces read the target's shelter |
| LC8 | The ultimate's default (R51, R74): an ultimate with no `use_when` gets `big_fight`: 3 or more enemies within 12, a target with 40 or more health or a hero, or the hero under half health (`S/logic/hero/HeroCatalogue.java:819-823`; `S/logic/hero/Conditions.java:23-25, :120-128`). Neither shipped ultimate sets `use_when` | (a) `big_fight` also holds for a person target (a player or a faction NPC); (b) keep | (a): today a lone, healthy person never draws an ultimate because they are one and weak; the lone-zombie motive (`HERO_FORMAT.md` 14:671) still holds for monsters |
| LC9 | The pour's threshold (R32): a pour waits for at least 2 enemy fighters within 4 of the column's foot (`strategic_buildings.md` 2.3:288), though the pourer picks the lava back up after 200 ticks (2.3:294-295) | (a) pour at any enemy fighter in reach; keep the own-safety checks; (b) keep | (a): the pour is reusable, so the threshold holds a resource back from a lone raider |
| LC10 | Target order (R50): an NPC's target goals run airborne hero 0, hurt-by 1, monster 2, enemy NPC 3, enemy player 4 (`S/npc/FactionNpc.java:196-212`); by vanilla preemption a monster or an enemy NPC takes over from a player for every combatant, raiders included; only the home alarm sorts monsters last (`FactionDirector.java:506`) | (a) merge the enemy-NPC and enemy-player goals, nearest first; (b) keep | (a): equal treatment; whether monsters come first stays the lead's own tactic |
| LC11 | A factionless player (R26, R85, R132): never an alarm intruder or a target on sight (`Diplomacy.java:20-22`), and `/fc leave`, `join` and `base` have no cooldown (`S/command/FCCommands.java:164-189`), so a player can leave their faction mid-fight | (a) a combat tag: no `/fc leave`, `join` or `base` within 30 s (PROPOSED) of a blow given or taken; with NM6 for heroes; (b) keep | (a): soldiers already answer a factionless attacker; the tag closes the escape by command |
| LC12 | The "never unreachable" doctrine (critic gap 0, gap sweep G1): `BOSS_HEROES.md` 6.3:1685-1687 ("neither hero is projectile-immune and out of melee reach at once"), the planned lint (9.1:1821; no `BossKitsTest` exists) | (a) state the armoured Wither's close fighting as its own design and drop the lint; (b) keep | (a): vanilla's powered Wither itself comes down to its target's height (`WitherBoss.java:161`, it rises above it only while not powered), so the Wither's kit stays (F); the dragon's perch follows NM7 |
| LC13 | The knock-up's ground gate (critic gap 1, gap sweep G5): `S/hero/HeroEffects.java:416` lifts only a receiver on the ground; its motive is "so multi-hit abilities cannot juggle anyone into fall damage" (`HERO_FORMAT.md` 13.4:630) | (a) keep the code, reword the motive; (b) lift airborne receivers too | (a): vanilla's own knockback keeps an airborne receiver's vertical speed (`LivingEntity.knockback`, :1509), so the code is the player-like rule; only the motive is mercy. No shipped kit uses `up` |

### 3.3 P items that read the enemy's defence

Each weighs the attacker's own chance (P), so it stays by the lead's reading ("A leader weighing its own chance of
winning ... stays", `HANDOFF.md` 24:436-437); each reads the enemy's defence, so the lead sees it.

| Id | What and where | Default |
|---|---|---|
| LC14 | The council's verdict (R17, R93, R139): it attacks at the interval only at two thirds of the target's plan, a counter-attack at 3 to 2, else it waits (`ReconRules.java:677-682`; `S/logic/campaign/Intel.java:42-58`) | keep (P) |
| LC15 | The reserve (R18): the plan adds half again of the counted defence for what the scout could not see (`S/logic/campaign/Reserve.java:39-43`, `SHARE` 0.5); owner, "ok" (`HANDOFF.md` 15:140) | keep (P, O) |
| LC16 | The target ranking (R19): a target it can attack now first, then the fewest of its soldiers needed, then the weaker plan, then the nearest (`Reserve.java:342-346`; `ReconRules.java:209-213`) | keep (P) |
| LC17 | Own-state retreats (R141): retreat after losing half, despairing morale, sleepy's few raids, coward's avoided wars, "a cautious leader waits for a recon first" (`trapper.md` 6.2:837-838) and a post strike party of the count plus half (`strategic_buildings.md` 6.9:1021-1023) | keep (P) |
| LC18 | When a breach is planned (R13, R135): the gate is closed to NPCs, the party was beaten there last time, the heart is far from every gate, or a bold leader carries 2 TNT (`breaching.md` 6.1:169-183) | keep (P); strike the motive "raids are not made too easy" (`breaching.md` 15:642) |
| LC19 | The bow answer (R81): when its target draws a bow while the hero is airborne, a flyer lands (60%, once in 8 s; `S/logic/hero/FightMobility.java:35-36`; `S/hero/HeroFightMobility.java:362-374`) | keep (P, the hero's cover from arrows); reword "so a drawn bow is a real threat" and fix "land or dive" to "land" (`MOBILITY_AND_WORK.md` 7.5:948-949) |

### 3.4 Calls on designs not built

| Id | What and where | Options | Default |
|---|---|---|---|
| LC20 | Leader diplomacy rows (R7, R47's second half, R91, R108, R109, R131): text-only temperament rows for milestones 2 and 3 (`Temperaments.java:15-18`; rows :77, :85, :102, :106, :108, :113, :128, :134): protective pacts with weaker factions, "declare instead of betraying" (`HEROES_V2.md` 5.7:829), "never at first sight" (5.7:832-833) | (a) strike the rows that read the enemy's weakness or warn it, if the milestone survives; (b) leave them to the owner's diplomacy decision | (a) for those rows; the rest waits for the owner, who has "not decided" on leader diplomacy (`HANDOFF.md` 14:133-134) |
| LC21 | Talents (R87, R130): spymaster, "enemy raids announced before they reach the walls", and intimidation, rival councils see a defence 1.15 to 1.45 times larger (`S/logic/leader/Talents.java:107-109, :114-116`; `HEROES_V2.md` 7.2:1609, :1612) | (a) drop both; (b) tie them to sightings (only raids its people saw; no inflated estimate) | (b): neither is mercy, but both break the knowledge rule |
| LC22 | TX2 and TX3 (R12, R134): the deep drop pit and TNT under a plate are out (`trapper.md` 3.3:503-512) | (a) keep both out on own-safety grounds and strike TX3's "no raider has a counter for it in a fight"; (b) let them in | (a): they kill the base's own members and villagers; lethal lava is already allowed under a placement rule (3.1:363-364) |
| LC23 | The withering body (R129): it breaks blocks only when boxed, not on every hurt as vanilla's does (`BOSS_HEROES.md` 4.5:792-801) | (a) keep boxed-only on the tell ground alone and strike "answers ... would be gone"; (b) follow vanilla | (a): a breach nobody aims and nobody sees coming breaks the tell rule (F) |
| LC24 | The scout standoff (R136): "No defender on the tower can attack the scout", and the lookout makes "no sortie" (`strategic_buildings.md` 4.8:658, :668) | (a) once ranged parity lands, a defender in range shoots a seen scout; (b) keep | (a): today it is an engine and range fact; it must not become a protection |
| LC25 | The Wither's summon (R137): "summoned well away from any base" (`ROADMAP.md` Phase 3:113) | (a) "away from its own base"; (b) keep | (a): away from every base forbids summoning it at an enemy as a weapon |

### 3.5 Engine and player-like notes

| Id | What and where | Options | Default |
|---|---|---|---|
| LC26 | Lair gear by regional difficulty (critic gap 5, gap sweep G14): lair monsters are finalised with the chunk's regional difficulty (`S/campaign/BaseBuilder.java:438-446`); below an effective 2.0 the special multiplier is 0 (vanilla `DifficultyInstance.java:35-40`), so no armour, enchantments or loot pickup. On Normal, in a lair chunk force-ticked from day 0 (`S/util/ChunkLoading.java:110-118`), it first rises at about day 20.6 at full moon and day 28.6 at new moon | (a) keep vanilla's rule and document the ramp; (b) a fixed difficulty for lair spawns | (a): it reads nothing about the defender (E); the ramp goes in BALANCE.md |
| LC27 | No pillar at home: `Reach.mayPlace` bans pillaring in an own-side base (`S/combat/Reach.java:163-191`) | (a) keep (P: its own yard); (b) a pillar taken down afterwards | (a); (b) where a later design needs a pillar at home |
| LC28 | A pursuer's pillar teleports: `Pursuit.pillarUp` lifts a pursuer one block at a time by `teleportTo` (`S/combat/Pursuit.java:689-711`, :703) | (a) a player-like note for the next navigation round; (b) nothing | (a): it is outside item 24 (R); a player jumps and places |

---

## 4. What stays and why

| Class | Ids | What | Why it stays |
|---|---|---|---|
| F | R20, R21, R36 | A counter-attack only on a faction that struck, after a quarter of its own interval; one raid per interval from its own last raid; no grace, night or offline key in `FCConfig` (`S/config/FCConfig.java:184-249`) | cooldowns on the attacker's own use, the same for everyone |
| F | R28, R54, R149 | A lair raids with 4 or more monsters, and only a settlement it senses (96 plus 5 per spire block, at most 256; lairs 100 apart, `S/campaign/CampaignStarter.java:196`) | the lair's own size and a sensor its own building grows; owner "4 ok" (`HANDOFF.md` 23:410) |
| P | R142 | A lair keeps 4 monsters home (`MIN_HOME`, `LairRules.java:113`) | its own garrison |
| F | R61, R62 | No hit takes more than a hero's max hit share; a hero's hits are capped (`BossRules.java:98-106`; `S/hero/HeroDamage.java:34-40`) | the same whoever lands or takes it |
| F | R63, R146 | `OWNERLESS_GRACE` for a summon (`S/hero/HeroSummons.java:48-51`); `missingGraceTicks` for one's own scout (`FCConfig.java:116-119`) | only the word "grace": neither reads the enemy |
| F | R64, R65, R66, R143, R144 | Gaps between moves by phase; wind-up minimums; knock-ups at most 1 block; Birth Blast at power 4 inside its warning disc | cast times and tells, which item 24 keeps |
| F | R67, R80, R97 | The air budget, 3 light moves per take-off, the fight ceiling lifted by the enemies' height; the revive floor, escape cooldown, heart assault | fixed budgets of the hero's own mobility and kit |
| F | R133; spires (`BOSS_HEROES.md` 5.5:1305-1307); intro lines (`SLICE_PLAN.md` 3.5:399) | "Charge set!" to its own side; no spire that closes a narrow way; "Draw when you are ready." | a call to its own side; placement and voice, holding nothing back |
| P | R6, R22, R23, R94 | Ambush bonus by temperament; fall back after half the party is down, leave under 35% health, muster at 70% of its own party | the attacker's own losses and party |
| P | R25, R121 | The alarm shares out its own guards; nobody leaves the walls (the lead's reading of item 17.2) | the defender's own posture |
| P | R30, R140 | No new raids while its leader is dead, but one vengeance raid | its own leader's state |
| P | R33, R55, R96 | An urgent recon waits until its own alarm is quiet; a scout steps round monsters and goes home from soldiers | its own scout's safety |
| P | R34, R68, R69, R70, R71, R95 | A hero raider climbs a wall only with a way out; a wind-up called off when its target leaves; leashes, withdrawals, edge-play budget, a soldier waiting out of reach | its own safety and its own charge; none reads readiness |
| O | R31, R120 | A post strike only when no settlement raid is ready (owner, "never before a ready settlement raid", `HANDOFF.md` 17:178-179) | the order of its own raids |
| O | R92, R147 | A council launches only on a focused recon no older than half a day (owner, item 15) | the knowledge rule; its blind-base side is LC3 |
| O | R117, R118, R119 | Item 14's quote itself; item 11 ("no need for anyone to be "civil" in battle"); item 22's circle, sound and day's cooldown | item 11 already says item 24; a tell and a cooldown are F |
| R | R72, R99 | Creative and spectator players are never enemies | the game mode, as vanilla |
| R | R100, R101, R102 | An offline member dies at login; the raid's launch line goes to its own side only; "no yield, no attack token" (`BossRules.java:20-27`) | already the rule of item 24 |
| R | Crystals (`BOSS_HEROES.md` 5.5:1308-1312) | Crystals low enough for a sword from the ground | equal treatment of NPC and player reach |
| E | R29, R105, R150 | With `keepFactionAreasLoaded` off, far bases freeze; natural monsters spawn only near a player | reported: a hidden grace for NPC bases only when the default (true, `FCConfig.java:104-109`) is changed; R150 is the owner's port (item 17.8) |
| E | R56 | Vanilla scales mob damage by difficulty against players only, NPC blows included (`S/npc/FactionNpc.java:1148-1166`) | reported: favours players on Easy, NPCs on Hard; a server setting |
| E | R57, R152 | No lair spawns or raids on Peaceful (`S/logic/campaign/LairPolicy.java:75-79`) | vanilla's rule for everyone |
| E | R58, R104, R59, R60 | 16 receivers per area move; 16 breaks and 3 pillar blocks per pursuit plan; decals only near players | performance caps; the wind-up itself never changes |
| E | R103 | Lair raiders are leashed to 4 round the target's heart, so vanilla's hurt-by goal ignores a defender who strikes from farther (`LairRuntime.java:594`; vanilla `TargetGoal.java:95`) | reported: it favours defenders who stay off the heart; the nearest-target goal still picks them |
| E | R151 | Many vanilla monsters hunt players only | reported: vanilla's targeting |
| X | R24, R145 | The council never drafts heroes into raids (`S/hero/HeroRaid.java:40-54`) | an unused resource until the leader milestone drafts heroes, the same against every target |
| X | R35 | An NPC never spots a trapped chest; a player can | works against NPC attackers, not for a target; a player-like gap to log |
| X | R49, R86 | Hero moves never touch animals, villagers, golems or armour stands (`HeroForms.java:44-51`) | no faction fields golems yet |
| X | R138 | Duels are agreed bouts | a chosen ritual, not a battle |

---

## 5. Conflicts with earlier owner decisions

- **C1. Item 14, the hard defence** (`HANDOFF.md` 14:127): "Its fine to keep a hard defence, i believe as more tools
  and hero presence are introduced things will change". The pairing, the ban on mining planned blocks and the lair's
  two kinds hang on it, and each holds a resource back until the other side can answer. Item 24 is newer and its
  letter covers them; item 14 is about balance, not mercy. The lead asks the owner (LC1); until then item 14 stands.
- **C2. Item 17.4 and item 19, the pairing.** The owner's words were "4 allow them" (`HANDOFF.md` 17:167) and "All
  the latest questions : default" (19:307). HANDOFF records what they settled: defence buildings at "the main base
  only together with an attack tool that counters each one" (17:180-181); and, as the sent defaults they accepted,
  question 1, "yes. Closer traps wait for theirs." (19:310-311), and question 4, "a full obsidian ring waits until
  they can mine through it" (19:319-320). The same LC1 question. NM8 strikes only what the lead added around them
  (the combination check's rules).
- **C3. Item 17.6, the undead's half damage.** The owner's words were "6 yes to all" (`HANDOFF.md` 17:167-168);
  HANDOFF records that it settled "the undead's half damage to NPCs ends when structure raids start" (17:197). That
  date belongs to a rule that softens the lair by its target's kind; LC2's default moves it forward and must be told
  to them.
- **C4. Item 15, focused recon** (`HANDOFF.md` 15:136-137): "Only estimate enemy defence when the scout or other
  related role makes a report of what he saw while focused on this particilar task". It stays (R); LC3 asks whether a
  base nobody can see may be raided blind, which the owner never ruled on.
- **C5. The come-back clock is a lead reading told to the owner.** On 2026-11-12 the owner answered the walls
  question with "its ok for heros to use their abilities to makes thing "unfair"" (`MOBILITY_AND_WORK.md`
  19.1:1719) and added "if the hero tries to escape, its ok if they make it impossible for the catcher" (19.1:1723).
  The rule that a fighting hero "comes back" (19.1:1755-1756) is the lead's addition, "the reading told to the owner"
  (19.1:1725); they were not asked about it. NM7 removes it under item 24 and tells them, so they can say if they
  want it kept; no owner decision is overruled.
- **C6. TX1 to TX3 are lead defaults** shown to the owner on 2026-12-03 "as lead defaults, not as questions, and not
  overruled, so they stay lead defaults" (`HANDOFF.md` 19:329-331). NM9 and LC22 change only their reasons.

No other owner decision conflicts. Item 11 (`HANDOFF.md` 11:107-112) already says the same as item 24, and item 22's
tell and cooldown are class F.

---

## 6. Build plan

The tasks wait until the art round ends (the machine is shared) and run with the next Java round or the combined live
check (`HANDOFF.md` 6:1780-1786). Each lands with its tests green: unit tests, then GameTests (counts at handoff 174
and 137). They run in this order; NM-T6 builds only the calls the lead accepts.

- **NM-T1. Leader rules (NM3, NM4; LC20 if accepted).** `S/logic/leader/LeaderBiases.java` (:30, :127-136, :358-361,
  the class comment :18-22), `S/logic/leader/Temperaments.java` (:43-46, :111-112, :125-127; rows of LC20) and, in the
  same commit, `HEROES_V2.md` Appendix A (:5800, :5807), 5.5:724 and :773-774, 15.2:3563. Tests:
  `LeaderBiasesTest.java:74-77, :150, :176, :188, :346, :371, :412-416, :419` lose their cases;
  `TemperamentsTest.java:92-93` goes, `everyRowMatchesAppendixA` (:29-48) passes on the new rows.
- **NM-T2. The first war's gate (NM1).** `S/logic/campaign/ReconRules.java:93-99, :124-141` and their comments;
  `S/campaign/FactionDirector.java:864-882` comments. Unit: `ReconTest.java:166, :242-258` rewritten, plus "a first
  raid may go at the start", "a counter window after an early first raid opens at a quarter interval". GameTests:
  `lastRaidAt = now` beside `startedAt = now` in `ReconDirtGameTests.java:68`, `ReconOrderGameTests.java:145, :462`,
  `ReconTripGameTests.java:106`; `noUrgentReconBeforeTheFirstRaid` (:454) becomes "an ordinary order is placed at the
  start". Scaffolding: `GameTestBases.register` stamps the faction's `lastRaidAt = now` while it is 0, as :158 does
  for lairs, so other tests' councils stay quiet; a test that wants the council open sets its own `lastRaidAt` after
  registering (many already set it), and NM-T2 runs every batch that registers a settlement to find any other.
  Docs: README.md:192-199; BALANCE.md:973-977.
- **NM-T3. The lair's first raid (NM2; LC2 if accepted).** `S/campaign/BaseBuilder.java:386` (a pure
  `LairRules.firstRaidStamp(now, interval)` with a unit test); keep `GameTestBases.java:158`. A GameTest: a lair built
  the campaign way, with 4 monsters and a settlement in range, raids on its first pass. LC2: `FCEvents.java:119-121`
  and `CombatRules.java:46-49` go; `FCGameTests.java:460-462` becomes "undead deal full damage to NPCs". Docs:
  README.md:488 ("zombies and skeletons do half damage to NPCs"), BALANCE.md (the lair's first raid).
- **NM-T4. Honour and the factionless (NM5, NM6).** `TargetRules.java:22-23, :64-67`; `HeroTargetGoal.java:55-61`;
  `EscapeRules.java:145-146, :369-371, :462-469`; `HeroForms.java:54-72` (a recent-attacker memory of 10 s, PROPOSED);
  `HeroSummons.java:288-327`. Unit: `TargetRulesTest.java:81`, `EscapeRulesTest.java:332-336`. GameTests (own batch):
  an honour-90 hero chases an escaping hero; a factionless player who strikes a hero is hit by its move and its
  summons; a factionless bystander is not. Docs: BALANCE.md:1325.
- **NM-T5. The reach clock (NM7).** `BossRules.java:1182-1184, :1200-1235`; `HeroFightMobility.java:45, :66-67, :113,
  :499-541`; delete `S/combat/HeroComeBackGoal.java` and `HeroEntity.java:231-232`; `FightMobility.java:203-219`;
  `MobilityRules.java:919-936`. Unit: `BossRulesTest.java:488, :581`, `FightMobilityTest.java:112-128`,
  `MobilityRulesTest.java:631-650`, `HeroLinksTest.java:414`. GameTests: `HeroFightMobilityGameTests.java:100, :317,
  :341, :349, :354` rewritten to "a flyer out of reach comes down when its air budget ends, against an NPC soldier and
  a player alike". Docs: README.md's GameTest list ("the fight-reach clock brings down a flyer that stays out of reach
  ... a hero out of reach comes back", README.md:867).
- **NM-T6. The lead's code calls (as accepted).** LC4: `MoveSelector.java:171-186`, tests `MoveSelectorTest.java:159,
  :188, :213`. LC5: `BossRules.java:936-961`, `HeroBoss.java:962`, test `BossRulesTest.java:407-412`. LC7:
  `Pursuit.java:731-746`, `HeroBoss.java:858-870`. LC8: `HeroCatalogue.java:819-823`, `Conditions.java:120-128`. LC10:
  `FactionNpc.java:196-212`. LC11: `FCCommands.java:164-189`. Each with a unit test of its pure part and, for LC7, LC10
  and LC11, a GameTest against an NPC soldier and a player alike. BALANCE.md: LC5 (:1423-1426) and every new constant
  as PROPOSED.
- **NM-T7. Design-doc edits.** Section 7, after the art round for `HEROES_V2.md`.
- **NM-T8. Player docs and the jar.** README.md and BALANCE.md lines not yet done above; `docs/factionclash-common.toml`
  regenerated only if a config key changed (none is planned); rebuild `download/factionclash-0.1.0.jar` and put its
  SHA-256 on README.md line 13.
- **NM-T9. The campaign check** (`HANDOFF.md` section 4, :479-500), with the combined live check: seed 20261107,
  `fc start 256`, `tools/days.sh` 8 days, `tools/rolltrack.py`, `tools/warcheck.py`'s launch table and lairs section,
  `tools/sim.py`'s lair line every quarter day. It must show: each faction's first raid launched before day 1.5 on a
  good recon; each lair's first raid at its first sensing with 4 monsters (near day 0.55 and 0.69 after building, not
  day 1.25); no faction wiped before day 3 by the earlier raids (if one is, report it to the owner, not a gate); in
  hero fights, no flyer stays aloft past its air budget.

---

## 7. Edits other design docs need

| Doc | Section:line | Change | For |
|---|---|---|---|
| `docs/design/README.md` | index | add `no_mercy.md`: the audit of item 24 (2026-12-10), docs only | this doc |
| `docs/HANDOFF.md` | 24:438-440; 6:1785-1786 | item 24: "audited in `docs/design/no_mercy.md`"; T9's expectation (2) becomes "the first raid at the first sensing" | NM2 |
| `docs/ROADMAP.md` | Phase 3:102, :113 | the trapper row loses the combination check; "away from its own base" | NM8, LC25 |
| `docs/design/recon.md` | 2.1:124-130; 17:1931 | the first war's gate and finding 3 become history | NM1 |
| `docs/design/lair_energy.md` | 0:46-47; 1:71, :73; 5.3:604; 6.6:672 | "the first raid comes when it does today" becomes "at the first sensing" | NM2 |
| `docs/design/trapper.md` | 0.4:95; 3.2:379-387; 3.5:588-589; 3.3:499-501, :507-512 | strike the combination check and its two rules; TX1's no-counter ground; TX3's no-counter clause | NM8, NM9, LC22 |
| `docs/design/strategic_buildings.md` | 2.3:288, :290; 4.8:658, :668 | the pour's threshold; "only within 3 of a gate"; the scout once parity lands | LC9, NM8, LC24 |
| `docs/design/breaching.md` | 15:642 | strike "raids are not made too easy" as a motive | LC18 |
| `docs/design/vanilla_coverage.md` | 5.2:1168 | the combination check line goes | NM8 |
| `docs/heroes-v2/HEROES_V2.md` (art round) | 5.4:708-710; 5.5:723-724, :773-774; 5.7:829, :832-833; 6.3:955-962; 6.13:1296-1299; 6.14:1327-1330, :1333-1336; 7.2:1609, :1612; 15.2:3563; Appendix A :5784, :5796, :5800, :5801, :5807 | honour and the fleeing; the first-raid row and the mercy rule; the diplomacy rows; the opening gap's motive; stun wording; talents; the flag list and rows | NM3-NM5, LC4, LC6, LC20, LC21 |
| `docs/heroes-v2/MOBILITY_AND_WORK.md` | 5.1:701-703, :709-711, :727-736; 1.12:316-317; 1.13:327-330; 5.2:807-808; 7.5:948-949; the "comes back within 4 s" lines :232, :264, :909, :951, :1397, :1738; 17.1:1565 | strike the reach clock, water and lava, the honour line; the bow answer's motive and "dive" | NM5, NM7, LC19 |
| `docs/heroes-v2/BOSS_HEROES.md` | 4.6:847; 5.3:1207; 5.6:1353, :1359-1366; 5.8:1419; 6.3:1685-1687; 6.4:1702; 9.1:1818-1819, :1821; 12:1968-1972; 4.5:792-801 | the 4 s clauses and the perch's reach clause; end_gravity; honour; the doctrine and its lint; the withering body's second reason | NM5, NM7, NM10, LC12, LC23 |
| `docs/heroes/HERO_FORMAT.md` | 13.4:630; B.1:2318; 20:888-891 | the knock-up's motive; levitation; summons answer their attackers | LC13, NM10, NM6 |
| `docs/heroes-v2/SLICE_PLAN.md` | 3.3:281-282; 3.5:403; 3.7:522 | Benika's sparing; Kagenori's and Ilsabet's "does not chase" | NM3, NM5 |
| `docs/heroes-v2/ARTIFACTS.md` | 0:83-85 | "boss rules that make a fight fair": the opening gap's motive | LC4 |
| `docs/heroes-v2/kits/*.txt` | benika :219, :391, :404, :407; hinae :223, :378, :396; ilsabet :223, :385, :403; kagenori :234, :397, :399-402, :411-412; ambrose :259, :459; natsuho :386-387; the_ender_dragon :466-467 | the "Mercy rule" lines and honour-lets-go lines; tobimaru :405, yugen :385 and the_wither :492 restate the threshold | NM3, NM5, LC20 |
| `docs/heroes-v2/research/research-archetypes.md` | Part 5:959; :361, :431-432, :609, :1036-1037 | sparing the beaten, declaring first, "protects the weak" | NM3, LC20 |

**Contradictions with big_moves.md** (HEAD a4d0783): none found. LC4's option (c), dropping the opening gap, would
create one, since that file keeps the gap for its moves; LC4's default does not. The contradiction R27 and R88
reported is gone in HEAD (8.1).

---

## 8. Critique

### 8.1 The verifiers' disagreements

| Ids | V1 / V2 | Settled | Why (lines the writer opened) |
|---|---|---|---|
| R2 | change GameTestBases / keep it | keep it (V2) | `GameTestBases.java:158` is scaffolding that stops test lairs raiding mid-test; only `BaseBuilder.java:386` changes |
| R10, R110 | lead call / remove | split (V1) | the full ring is the owner's question 4 (`trapper.md` 3.5:584-586); the check and its lava rules are the lead's (NM8) |
| R12, R134 | keep P / lead call | lead call (LC22) | own safety alone does not settle it: lethal lava is already allowed under a placement rule (3.1:363-364) |
| R13, R135 | P / X | P (LC18) | route, memory and temperament; only the motive at `breaching.md` 15:642 reads the enemy |
| R14 | X / O | X, under LC1 | no owner decision exists yet: `HANDOFF.md` 18:303-304 still lists every attack-side tactic as their pick |
| R16 | X / O | O and X (LC3) | the block rests on item 15's words; there is no retry count, only a time cap (`ReconRules.java:43-45`) |
| R24, R145 | X / F | X | an unused resource and a scheduling question, not a fixed property |
| R27, R88 | lead call / remove | stale | both quote big_moves lines that commit 256538d removed; nothing to do |
| R28 | lines | `CampaignStarter.java:196`; `LairRules.java:158` | :97 of CampaignStarter is a sort comment; `DEFAULT_DETECT_BASE` is at :158 |
| R32 | keep P / lead call | lead call (LC9) | the pour is reusable: the pourer picks the lava up after 200 ticks (`strategic_buildings.md` 2.3:294-295) |
| R35 | X / R lead call | X, kept | it works against NPC attackers, not for a target; logged as a player-like gap |
| R40, R98, R125 | lead call / F | lead call (LC4) | the gap reads nothing (F), but its forced phase 1 (`MoveSelector.java:172-173, :184-185`) and its motive are the target's |
| R42, R127, R148 | P / X | X (LC7) | a give-up that is P, plus two graces that read the target's shelter |
| R44, R75, R128 | remove / lead call | remove (NM7) | the clock is the lead's reading (C5), the same standard as R11 |
| R48 | F / X | remove the motive (NM10) | the code renews (`HeroEffects.java:197-198`; `MobEffectInstance.update` :151-154); only the docs spare the fall |
| R50 | lead call / P | lead call (LC10) | vanilla preemption (`WrappedGoal.canBeReplacedBy`) lets a monster or NPC take over from a player for every combatant |
| R81 | P / X | P (LC19) | it is the hero's cover; V2 is right on the fact: `HeroFightMobility.java:362-374` only lands |
| R87, R130 | X / R | X (LC21) | the rows break the knowledge rule, so they cannot simply stay as R |
| R103 | E / E with a mechanism | E, V1 | only hurt-by retaliation is leashed (`TargetGoal.java:95`); `canContinueToUse` and the nearest-target search are not; Zombie passes false (`Zombie.java:110`) |
| R121 | P / O | P | "nobody leaves the walls" is the lead's reading (`HANDOFF.md` 18:236-237, :248) |
| R142 | F / P | P for `MIN_HOME` (`LairRules.java:113`), F for the sense | the lair keeps its own 4 home |
| R147 | O / R | O, a duplicate of R92 | no practical difference |

### 8.2 The critic's gaps

| Gap | Finding | Where it went |
|---|---|---|
| 0 | BOSS_HEROES' "never unreachable" doctrine and its planned lint | LC12; the perch's reach clause goes with NM7 |
| 1 | The knock-up lifts only a grounded receiver (`HeroEffects.java:416`) | LC13: the code is vanilla's rule; the motive goes |
| 2 | Levitation's non-renewal (`HERO_FORMAT.md` B.1:2318) | NM10 |
| 3 | Hero summons never answer an attacker `HeroForms.enemy` does not count | NM6 |
| 4 | Strike lists were incomplete (SLICE_PLAN, research-archetypes, kit lines, BALANCE.md:1325) | section 7; one correction: `SLICE_PLAN.md` 3.7:520-522 is Ilsabet, not Kagenori |
| 5 | Lair gear by regional difficulty | LC26; the days corrected (8.3) |
| 6 | Areas read by grep only | the writer found nothing more in them |

### 8.3 What the gap sweep found

The writer verified every finding; none is left unverified.

- **G0, G1** (the perch's reach; never unreachable): NM7 and LC12. Vanilla's powered Wither does fight close
  (`WitherBoss.java:161`), so the armoured Wither's kit is F.
- **G2, G3, G15** (crystal heights; spire placement; the intro lines): kept (4).
- **G4** (the water and lava half of the reach clock): one correction. The sweep called it unbuilt; its pure half
  is built and tested (`MobilityRules.java:919-936`, `MobilityRulesTest.java:640-644`), only not wired in
  (`HeroFightMobility.java:535-541`). It goes with NM7.
- **G5, G6** (knock-up; levitation): LC13 and NM10.
- **G7** (summons): NM6.
- **G8 to G10** (strike lists; declaring first; "protects the weak"): section 7, NM3, LC20.
- **G11** (BALANCE.md:1423-1426, the intro): LC5.
- **G12** (`vanilla_coverage.md` 5.2:1168; `ROADMAP.md` Phase 3:102): NM8.
- **G13** (the opening gap's motive): LC4.
- **G14** (regional difficulty): LC26. The writer recomputed the days from vanilla's formula on Normal
  (`Level.getCurrentDifficultyAt` :1081-1089, `DifficultyInstance` :43-61) and got the sweep's: day 20.6 at full
  moon and 28.6 at new moon for a chunk force-ticked from day 0; day 33 at full moon and never at new moon without
  forced ticking. This corrects the critic's "only near a player": lair chunks are force-ticked.

### 8.4 Checked, no finding

`FactionDirector.struck` files strikes only between human factions (`S/campaign/FactionDirector.java:548, :560`), and
`ReconRules.candidate` (`ReconRules.java:645-647`) lets an early counter pick only a settlement, so a lair is raided
only at the interval: a schedule, not a rule that reads the target. No war key in `FCConfig` is a grace, night,
offline or start switch (R36). The raid launch line goes only to the attacker's own side
(`FactionDirector.java:1242-1246`).
