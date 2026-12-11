# No mercy: the audit of mercy mechanics

**Status: an audit, docs only; nothing is built (2026-12-10).** It applies the owner's standing rule of 2026-12-10
(HANDOFF item 24) to the code and to every design document except the big moves, which
`docs/heroes-v2/notes/big_moves.md` handles in its own round (section 7 lists only contradictions with it). **Revised
the same day for the owner's answers to its three questions** (0.5, 0.6): the hard defence ends (NM11 to NM15), no
faction attacks without a scout's knowledge (LC3) and a leader keeps weighing its chances (LC14 to LC18). Code lines
are those of commit 833ab53; the source has not changed since (HEAD b513257 changed only docs). Doc lines are those
of b513257; the apply step (49c8fde) and the critique pass (8.6) have since moved lines in the docs they edited, so
`git show b513257:<file>` or 7.1's quotes find a cited line (8.6, 7.1's last table, 7.4's paragraph of records and 7.5
cite lines at 49c8fde, and say so). `S` is `src/main/java/com/factionclash` (the GameTests live in `S/gametest`), `T` is
`src/test/java/com/factionclash`. A doc cite reads file, section, line (`trapper.md` 3.2:379); in `docs/HANDOFF.md` the
section is the item number (`HANDOFF.md` 24:432); README.md, BALANCE.md and the kit sheets are cited by line alone;
vanilla 1.21.1 is cited by class and line. The owner's words are quoted only verbatim; the lead's readings are labelled
as such. Every change and number proposed here is PROPOSED until the lead accepts it and a later round builds it. The
ids R1 to R152 are those of the audit's working list (two verifiers, a critic and a gap sweep: section 8), kept so each
verdict can be traced; NM1 to NM15 are what goes, LC1 to LC35 the lead's calls, C1 to C6 the conflicts, NM-T1 to NM-T13
the build tasks.

---

## 0. Status

### 0.1 The owner's rule

The owner, on 2026-12-10, after answering the big-moves questions of item 22 (`HANDOFF.md` 24:432-434, verbatim,
typos kept):

> "Also i dont want any mercy mechanics, like waitibg for someone to be ready for defense to use something, any battle
> resource should be used regardless of enemy dense condition and readiness"

"dense" is read as "defense" (`HANDOFF.md` 24:434).

### 0.2 The reading

The lead's reading (`HANDOFF.md` 24:436-443, the lead's words): a standing rule for every fight, NPCs, heroes, lairs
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

### 0.5 The lead's acceptance and the owner's answers (2026-12-10)

The lead accepts NM1 to NM10 and the defaults of LC2, LC4 to LC13 and LC19 to LC28 (LC22's default since struck, D4);
NM-T1 to NM-T8 build them after the art round. Three points went to the owner on 2026-12-10, each with its default: LC1
(does item 24 end item 14's hard defence; default (b), item 14 stands), LC3 (may a faction raid a base no focused recon
has seen; default (a), no) and the prudence rows LC14 to LC18 (a leader comparing its force with the defence its scouts
saw before it raids; default keep). The owner was also told that LC2 moves their date for the undead's half damage
forward, and that NM7 removes the lead's come-back rule (C5) unless they want it kept.

The questions as sent (the lead's text, verbatim):

1. "Does "no mercy" also end the "hard defence" you allowed earlier? Today: a main base gets its strongest defences
   (traps near the walls, a full obsidian ring, powder snow) only once attackers have a tool that counters each one;
   raiders can't mine a base's walls, though you can; lairs buy only zombies and skeletons; attack tactics (pearls
   over walls, climbing walls, pouring lava, digging through obsidian, TNT cannons) wait for you to pick them. Ending
   it means all defences right away, raiders mining walls at player speed, lairs buying spiders and creepers, and me
   choosing which tactics to build. Default: keep it as you decided."
2. "May a faction attack a base none of its scouts has ever managed to see? Today such a base may never be raided;
   the faction keeps retrying its scouting, waiting up to two days between tries. Default: no, it attacks only after
   a scout's report, as you said before."
3. "May a leader still weigh its chances before a raid? It compares its force with the defence its scouts saw: it
   raids only with at least two thirds of what it needs; it counter-attacks at 3 to 2; it adds half again for what
   its scouts couldn't see; it retreats after losing half its force. This reads the enemy's defence, so it's your
   call. Default: keep it, as the attacker's own prudence."

The owner's answers, the same day (verbatim, typos and spacing kept; `HANDOFF.md` 24:453-455):

> "1 they can still build the defenses  and traps with what they have, and the attackers may use any tool to invade
> the base / 2 no attack without knowledge / 3 yes"

The same message asked for a new magic-circle sound; that belongs to the big-moves round (`big_moves.md`), not to
this audit.

### 0.6 What the answers settle (the lead's decisions D1 to D7)

What follows is the lead's reading of the answers; this revision applies it.

- **D1** (answer 1): item 14's hard defence ends, and with it the pairing of items 17.4 and 19. Every defence and
  trap the designs allow anywhere is allowed at the main base at once, built with what the faction has. There is no
  "only together with an attack tool that counters it", no combination check and no "waits for its counter" (closer
  traps, the full obsidian ring, powder snow until raiders carry boots, faced gates, wall walks, golem posts).
  Defences stay player-like. Placement rules that protect the base's own people stay as fixed properties: traps off
  the paths of members and villagers, written in the register so its NPCs avoid them. The owner's TNT-bait distance
  (beyond 16 blocks of the walls, `trapper.md` 11, question 2) stays. NM11.
- **D2** (answer 1): raiders may break a base's planned blocks at player speed with the right tool.
  `S/combat/Reach.java:61-65` stops refusing an enemy base's blocks; a faction never breaks its own. The pickaxe
  breach (`trapper.md` TP8) comes forward. Every attack-side tactic is allowed (`breaching.md` 13 and the other
  designs: ender pearls over a wall, scaling, a raider's lava pour, the pickaxe breach, the TNT cannon, end crystals
  and beds as bombs where they work); the lead chooses the build order (6). NM12, NM14.
- **D3** (the lead's reading of "any tool"): a lair may buy any monster kind its energy can pay for, spiders and
  creepers included. Prices are fixed properties. NM13.
- **D4**: TX2 (the deep drop pit) and TX3 (TNT under a plate or a wire) are allowed under D1's placement and register
  rules, TX3 only where a TNT bait may stand. LC22's own-safety ban is struck. NM15.
- **D5** (answer 2): no faction attacks a base it has no scout's knowledge of. LC3 is settled as (a); item 15 stands.
  This holds for raids, sieges and hero strikes alike (a base move strikes a base its scouts reported); a lair's own
  sensing is its knowledge.
- **D6** (answer 3): LC14 to LC18 are kept as the owner's decision.
- **D7**: C1, C2 and C4 are resolved, so section 5 is rewritten. HANDOFF items 14, 17, 19 and 22 each get a short
  note (7.2); no other HANDOFF text changes.

The answers leave five edges unnamed; they are the lead's calls LC29 to LC33 (3.6), each with a default. The second
critique (8.6) found two more, LC34 (posts) and LC35 (a lair creeper's blast and its own side).

**Decided by the lead (2026-12-11).** LC29 (a), LC30 (a), LC32 (a), LC33 (a), LC34 (a) and LC35 (a), each its default;
LC31 (c), not its default: in a hostile base a fighter may break a block whose fluid neighbours are water only, and lava
stays refused, so a water moat flush with a wall or a waterlogged wall block stops NPC hands no more than a player's
(a player-like rule); NM-T11 builds it with LC29, LC30 and LC32. NM-T11 part b's PROPOSED defaults (who breaches with a
pickaxe, when and where) are accepted. The rows of section 7 that wait for LC30 or LC33 apply as accepted; the ones
that read "whether answer 1 covers it is LC33" now read as allowed. The pairing of `big_moves.md` BM12 with task L4
is dropped (`big_moves.md` B13, 10.2, 15.2): holding home heroes' big moves back until raiding heroes have them would
be a wait on the other side's readiness, which item 24 rules out.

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
- **Your answers of 2026-12-10**: "1 they can still build the defenses  and traps with what they have, and the
  attackers may use any tool to invade the base / 2 no attack without knowledge / 3 yes". What goes with them:
- **The hard defence ends** (answer 1). Defenders build every defence and trap at once with what they have, at the
  main base too: traps near the walls, a full obsidian ring, powder snow, faced gates, wall walks, golem posts. None
  waits for an attacker's counter. Traps still keep off the paths of the base's own people and are written down so
  its own NPCs walk round them, and TNT keeps beyond 16 blocks of the walls, as you decided. Deep drop pits and TNT
  under a plate or a wire come in under the same rules (the lead's reading of "traps with what they have").
- **Attackers use any tool** (answer 1). Raiders may break a base's walls and doors at player speed with the right
  tool, a pickaxe through obsidian included; a faction never breaks its own. Every attack tactic is allowed: pearls
  over a wall, climbing, pouring lava, TNT cannons, end crystals and beds as bombs where they work. The lead chooses
  the order they are built in. Lairs may buy spiders and creepers as well as zombies and skeletons (the lead's
  reading of "any tool").
- **No attack without knowledge** (answer 2). A base no scout has seen is never raided, besieged or struck by a hero;
  the faction keeps trying to scout it, as today.
- **Leaders keep weighing their chances** (answer 3), as the attacker's own prudence.

---

## 2. What goes

Each row is class M. "Unbuilt" means the rule exists only as code no game system calls yet, or only in a design.
NM11 to NM15 go by the owner's answers of 2026-12-10 (D1 to D4): each held a resource back until the other side could
answer it, which item 14 kept and answer 1 ends. Their "What it becomes" cells end with the docs they touch; section 7
has the exact edits.

| Id | Where | What it does today | What it becomes | Tests that pin it | Risk |
|---|---|---|---|---|---|
| NM1 | The first war's gate (R1, R78, R122): `S/logic/campaign/ReconRules.java:97-99` (`nextRaidAt`), `:139-141` (`counterWindow`); `S/campaign/FactionDirector.java:879-882` | Before any raid, every faction's first raid, counter-attack and ordinary recon order waits until the campaign's start plus one raid interval (36000 ticks, 1.5 days; `S/config/FCConfig.java:199`), whatever the enemy does | `nextRaidAt` returns `startedAt` while `lastRaidAt` is 0 and `lastRaidAt + interval` after it; `counterWindow` drops `now - startedAt >= interval`. A first raid still needs a fresh focused recon and the odds (LC14) | `T/logic/campaign/ReconTest.java:166, :242-258`; `T/logic/leader/LeaderBiasesTest.java:74-77` (reads the source text; goes with NM4); GameTests that silence the council with `startedAt = now` also set `lastRaidAt = now`: `S/gametest/ReconDirtGameTests.java:68`, `ReconOrderGameTests.java:145, :462`, `ReconTripGameTests.java:106`; `noUrgentReconBeforeTheFirstRaid` (`ReconOrderGameTests.java:454`) is rewritten | First raids come one recon trip after the start, not after day 1.5, while settlements still build their walls; measured in NM-T9. In GameTests the gate is today the only thing that keeps a test faction's council quiet (`S/gametest/GameTestBases.java` sets neither `startedAt` nor `lastRaidAt`), so NM-T2 adds a scaffolding stamp |
| NM2 | The lair's first-raid wait (R2, R46, R79, R124): `S/campaign/BaseBuilder.java:386`; `S/campaign/LairRuntime.java:580` | A new lair's raid clock is stamped with its build tick, so its first raid waits `war.lairRaidIntervalTicks` (30000, day 1.25) though it starts with monsters | The build stamp is the build tick minus `war.lairRaidIntervalTicks`: the lair raids once it has 4 monsters and senses a settlement (`LairRuntime.java:580-585`). `S/gametest/GameTestBases.java:158` keeps stamping `now` (test scaffolding that keeps test lairs from raiding mid-test) | none pins the build stamp; `LairGameTests` and `LairSpireGameTests.java:369, :386` set their own; the T9 expectation "the first raid 30000 ticks after the building" (`HANDOFF.md` 6:1808-1809) changes | The first lair raid comes when the lair first senses its settlement (model: day 0.55 and 0.69, `lair_energy.md` 0:47), with 2 or 3 monsters; see LC2 |
| NM3 | The leaders' mercy rule (R3, R38, R76, R107): `S/logic/leader/LeaderBiases.java:358-361`; `S/logic/leader/Temperaments.java:43-44, :111-112` | Unbuilt (no director reads it, `LeaderBiases.java:18-22`): a leader with honour 0.7 or more, or a gentle giant, spares a faction that lost a base in the last day | `sparesBeaten` and the `ALWAYS_SPARES` flag go; the gentle giant's row keeps "helps allies defend" | `T/logic/leader/LeaderBiasesTest.java:176, :371, :412-416`; `T/logic/leader/TemperamentsTest.java:29-48` (each row's text equals `HEROES_V2.md` Appendix A), `:92` | None in play. The row text and Appendix A change in one commit; Appendix A is the art round's file (NM-T1 waits) |
| NM4 | The leaders' first-raid delay (R4, R47's first half, R77, R123): `S/logic/leader/LeaderBiases.java:30, :127-136`; `S/logic/leader/Temperaments.java:45-46, :125-127` | Unbuilt: a leader's first raid waits 0.5 to 1.6 raid intervals from the start by its honour and caution (`HEROES_V2.md` 5.5:724); an ancient sage's never before day 3 (48000 ticks) | `TODAY_FIRST_RAID_INTERVALS`, `firstRaidIntervals`, `firstRaidTicks` and `NO_RAIDS_BEFORE_DAY_3` go; the sage's row keeps "coalition builder". The raid interval multiplier (5.5:723) stays: a tempo after the leader's own raid (F) | `LeaderBiasesTest.java:74-77, :150, :188, :346, :419`; `TemperamentsTest.java:29-48, :93` | None in play; the same Appendix A tie as NM3 |
| NM5 | Honour lets a fleeing hero go (R5, R37, R73, R106): `S/logic/hero/TargetRules.java:22-23, :64-67`; `S/combat/HeroTargetGoal.java:55-61`; `S/logic/hero/EscapeRules.java:145-146, :369-371, :462-469` (no game caller) | Live: a hero with honour 60 or more drops, and never picks, an escaping enemy hero. Both shipped heroes qualify: Hinae 75 and Natsuho 65 (`src/main/resources/data/factionclash/heroes/hinae_shirasuzu.json:72`, `natsuho_komezaki.json:81`) | The threshold, the drop and the EscapeRules honour helpers go: every hero pursues an escaping hero as far as its leash and legs allow, as soldiers already do. The escaper keeps every mobility (owner, `MOBILITY_AND_WORK.md` 19.1:1723) | `T/logic/hero/TargetRulesTest.java:81`; `T/logic/hero/EscapeRulesTest.java:332-336`; a new GameTest: an honour-90 hero chases an escaping enemy hero | Escaping heroes are caught more often; escape stays decided by mobility. Natsuho and Hinae change at once |
| NM6 | A factionless attacker is spared (R39 and critic gap 3): `S/hero/HeroForms.java:54-72` (players at :61-62; the target fallback at :71 is never reached for a player); `S/hero/HeroSummons.java:193-194, :288-327` | A player with no faction is never a hero's enemy (`S/combat/CombatRules.java:80-86`; `S/campaign/Diplomacy.java:20-22` needs two factions). They can strike a hero, which turns on them (`S/npc/FactionNpc.java:203`), yet its moves pass through them (`S/hero/entity/HeroProjectile.java:193`, `S/hero/HeroEffects.java:100`), and its summons, whose target goals are all replaced (:193-194), never answer anyone `HeroForms.enemy` does not count | A player is also the hero's enemy while they are its current target or hurt the hero, its summons or its side within the last 10 s (PROPOSED); `SummonTargetGoal` also takes the summon's and its hero's last attacker. Bystanders (`HeroForms.java:44-51`) stay untouched | none today; new GameTests: a factionless player who strikes a hero is hit by its next move and attacked by its summons; one who never struck stays untouched | A factionless player loses a shield they had only by having no faction. Soldiers already answer them (`S/combat/FactionHurtByTargetGoal.java:17-35`) |
| NM7 | The fight-reach clock and the come-back (R44, R75, R128; gap sweep G4): `S/logic/hero/BossRules.java:1182-1184, :1200-1235`; `S/hero/HeroFightMobility.java:66-67, :499-541`; `S/combat/HeroComeBackGoal.java`; `S/hero/HeroEntity.java:231-232`; `S/logic/hero/FightMobility.java:203-219`; `S/logic/hero/MobilityRules.java:919-936` | While fighting, a hero may spend at most 4 s (`REACH_LIMIT_TICKS`) more than 3 blocks above every engaged enemy, or on ground none of them can reach, then must land or walk back; the pure rule also counts deep water after 4 s and lava after 2 s (not wired in) | The clock, `aboveReach`, `outOfReach`, `comeBack` and `HeroComeBackGoal` go. Stays (F): the air budget per take-off, at most 3 light ranged moves per take-off (`FightMobility.java:28`), air poise and the fight ceiling of 6 above the ground or the highest enemy (`BossRules.java:1179-1197`); the bow answer (LC19) | `T/logic/hero/BossRulesTest.java:488, :581`; `T/logic/hero/FightMobilityTest.java:112-128`; `T/logic/hero/MobilityRulesTest.java:631-650`; `T/logic/hero/HeroLinksTest.java:414`; `S/gametest/HeroFightMobilityGameTests.java:100, :317, :341, :349, :354` | A flyer or climber can stay out of a swordsman's reach until its own budget ends. The dragon's perch (unbuilt) can be arrow-proof for up to 8 s (`BOSS_HEROES.md` 5.3:1204, :1232); if her perch rises once the reach clause goes, an NPC's swing (about 2 blocks up, 12:1968-1972) reaches less than a player's: an equal-treatment gap to close on the NPC side |
| NM8 | The lead's combination check (R10 and R110, split): `trapper.md` 0.4:95, 3.2:379-387 (part 2), 3.5:587-588; `strategic_buildings.md` 2.3:290; `vanilla_coverage.md` 5.2:1168; `ROADMAP.md` Phase 3:102 | Design only (PROPOSED `logic/war/DefenceCheck`): a main-base defence is refused if, with the others, it leaves a raid no working counter; its rules keep lava within 3 of a gate that does not burn and refuse a lava moat until raiders carry water buckets | The check and those two rules are struck. The pairing itself (part 1: the full obsidian ring of item 19's question 4, powder snow until boots, TK4, `trapper.md` 3.3:460) ends with NM11, the owner's answer to LC1 | none (unbuilt) | A main base may stack defences that together stop a TNT breach; the raiders' other tools answer them (NM12, NM14) |
| NM9 | TX1's "no counter" ground (R11, R111): `trapper.md` 3.3:499-501 | The suffocation trap is out because it "kills with no counter in a fight" (a lead default shown to the owner on 2026-12-03 and not overruled, `HANDOFF.md` 19:329-331) | The no-counter ground is struck; TX1 stays out on its other ground, scope (`vanilla_coverage.md` X12 does not plan falling blocks) | none (unbuilt) | none in play |
| NM10 | Levitation that spares a fall (R48, critic gap 2): `docs/heroes/HERO_FORMAT.md` B.1:2318; `docs/heroes-v2/BOSS_HEROES.md` 5.3:1207 | The format says levitation is "not renewed until the receiver has landed, so zones and multi-hits cannot lift anyone into fall damage"; end_gravity repeats it ("nobody falls far"). The code already renews: `S/hero/HeroEffects.java:197-198` calls a plain `addEffect`, and vanilla renews an effect of the same level with a longer duration (`MobEffectInstance.update`, :151-154) | Strike the non-renewal and its motive in both docs; keep the cap of level I for 3 s (`S/logic/hero/HeroCatalogue.java:441`) | none (no code change) | The docs match the code; a zone can keep a receiver up and let it fall (owner, item 11: heroes may "push someone of a cliff") |
| NM11 | The main-base pairing (R9, R90, R114, R115, R116; D1), design only: `trapper.md` 0.1:28-32, 0.3:84-87, 3.1:357, :360, 3.2:372-387, 3.3:457, :460, :489, 3.5:581-588, 3.6:590-603; `strategic_buildings.md` 2.2:217-228, :249-256, 2.3:274-277, :321-323, :334-341, 11:1435-1443; `vanilla_coverage.md` 0:72-93, 2.3:237, 3.3:782, :796-797, 3.7:855-866, 4.4:1031-1032, 5.2:1168, 5.3:1188-1191; `breaching.md` 7:268-269, 13:494, :497; `ROADMAP.md` Phase 3:100-102 | A main-base defence (traps within 16 of the walls, faced gates, a full obsidian ring, powder snow until raiders carry boots, lava moats, wall walks, gatehouses, golem posts, dispenser traps) lands only "together with an attack tool that counters it", read as a counter landing in the same wave or already there; at outposts and towers it lands now | Each lands at the main base at once, in its own wave, built with what the faction has; a counter is the raiders' answer, never a gate. Stays (F): traps off the ways of members and villagers: none on a work site or within 8 of one, a lethal one never on a lane and any other only with a free cell (`trapper.md` 3.1:362-365), the bait and TX3 8 from daily paths, buildings and villages (4.2:615-624), and, PROPOSED by the second critique (8.6) since `trapper.md` had no villager rule but the bait's, no trap within 8 of a village (3.1) and TX2 8 from daily paths (3.3); each written in the register from PLANNED so its own NPCs walk round it (5.4:758); TNT beyond 16 of the walls box (owner, `trapper.md` 4.2:615-624); a pour never with its own people or anything that burns within 6 (3.4). Docs: the four design docs above, ROADMAP, HANDOFF's notes (7.2) | none (unbuilt); the trapper's and the strategic buildings' tests are written without the gate (NM-T10) | Main bases get every defence before raiders carry pickaxes, boots, shears or water buckets, so raids fail more until NM-T11 and NM-T13 land; measured in NM-T10's campaign check and reported to the owner, not a gate |
| NM12 | An enemy base's planned blocks (R15, R43, R84; D2): `S/combat/Reach.java:61-65` (`return false; // a faction's own building`), the class comment :21-28 and `mayBreak`'s :38-44; callers `S/combat/Pursuit.java:434` (the reach planner, through `Reach.world` :128-134) and :646, `S/hero/HeroRaid.java:318` (a wall gate, BREAKABLE or SHUT) | A fighter never breaks a block of any base's plan (walls, doors, fences, houses), an enemy's as its own, though a player can pickaxe the same wall; only explosions break planned blocks (`breaching.md`). A raiding hero finds an enemy's planned gate SHUT | :61-65 refuses a planned block only when the fighter's faction is not hostile to the base's (`Diplomacy.hostile`, as :66-68 already reads it). An enemy's fighter breaks it at player speed with what it holds (`S/work/BlockWork.java:75`, vanilla's `BlockBehaviour.getDestroyProgress` :343-351); the planner's `MAX_BREAK_TICKS` (100, :31, :134) stays, so a wall slower than 5 s is the breach's work (TP8, NM-T11). The Hollow's lair is a base like any other. A post's planned blocks (unbuilt, `strategic_buildings.md` 6.2) are LC34. A hand-broken planned block is found by the director's repair scan (`S/campaign/FactionDirector.java:725-753`, `REPAIR_SCAN_BUDGET` 384 at :43, called at :105), as one a player broke is. Stays: its own side's planned blocks; the other refusals of `mayBreak` and `mayPlace` are LC29 to LC32. A raiding hero's `HeroRaid.gateAt` (:307-320) reaches `mayBreak` only for a gate cell that is no door, fence gate or passable block; an iron door with no switch near it reads SHUT without asking (:309-313), so NM-T11 sends that branch through `mayBreak` too (D2). Docs: README.md:145-150; BALANCE.md:562-566; `trapper.md` 1.3, 3.1, 3.5, 3.6, 10; `lair_energy.md` 3.2.4; `strategic_buildings.md` 2.3; `vanilla_coverage.md` 2.10, 3.7 | `S/gametest/CombatReachGameTests.java:465` ("a planned block must never be broken": own and foe); `S/gametest/LairGrowthGameTests.java:400-401` (a fighter and the lair's buildings); no test pins `gateAt`'s `mayBreak` branch (`T/logic/hero/WallEntryTest.java` takes the gate state as input); new GameTests in NM-T11 | Raiders cut wooden walls and fences with an axe within seconds (a wooden door they already open: `Reach.java:98-99`, :127-128), and stone and iron doors need a pickaxe, so walls fall more often and builders rebuild more. Measured in NM-T9's campaign check (raids that end inside the walls; `tools/sim.py:74`'s `repairs=` after a raid) |
| NM13 | The lair's two kinds (R53, R112; D3): `S/logic/campaign/LairRules.java:95-99` (`Kind { ZOMBIE, SKELETON }`, "no spiders or creepers: the hard defence is kept"), :101-104 (`ZOMBIE_COST` 12, `SKELETON_COST` 16), :115-118 (`cost`), :211-212 (`ZOMBIE_SHARE` 7, `SKELETON_SHARE` 5), :219-225 (`nextKind`); `S/campaign/LairRuntime.java:395-403` (`type`, `kindOf`), :409-418; `S/campaign/BaseBuilder.java:389-400`; `S/logic/campaign/LairPolicy.java:76, :167` | A lair buys only zombies and skeletons at 7 : 5, "the kinds walls stop today" (`lair_energy.md` 0:50-51) | `Kind` gains SPIDER and CREEPER at fixed prices, PROPOSED: a spider 16 (a skeleton's price: it climbs walls, with 16 health to a zombie's 20, vanilla `Spider.java:87`), a creeper 24 (two zombies': it blasts walls and dies in its blast). Target mix PROPOSED 5 zombies : 3 skeletons : 2 spiders : 2 creepers of a full lair of 12, with `nextKind` over four counts; `type` and `kindOf` map `Spider` and `Creeper`. Nothing else is needed: `CombatRules.huntsNpcs` already counts both (`S/combat/CombatRules.java:41-44`), a spider hunts NPCs only in darkness as vanilla's hunts players (`S/event/FCEvents.java:80-84`, F), and a creeper's blast queues a settlement's repairs like any (`FCEvents.java:231-245`); how the blast meets the lair's own monsters and buildings is LC35. Any kind is allowed (D3, the lead's reading): NM13 prices these two now, and another vanilla kind joins once it has a price and a share of the mix, a balance matter and never a gate (`lair_energy.md` 6.10). `nextKind` balances the monsters alive (`LairRuntime.java:409-418`), not the purchases, and a creeper is spent in its blast, so the measure is the standing mix at home at the quarter-day polls: the dump writes only a count today (`S/command/FCCommands.java:734`, printed by `tools/sim.py:123-127`), so NM-T12 adds the count by kind. Purchases by kind are reported only: the lair log's decision records carry the kind (`S/campaign/LairLog.java:66-68`), and `tools/warcheck.py:548-553` counts them by reason alone, so NM-T12 adds a count by kind. The share of the Hollow's raids that end inside the walls comes from `warcheck.py`'s lairs section. Docs: BALANCE.md:1074-1095; `lair_energy.md` 0, 3.1, 3.2.7, 3.3, 5.3, 6.10; `HANDOFF.md` 23:429-430 (unchanged under D7, 7.4) | `T/logic/campaign/LairRulesTest.java:148-186`; `T/logic/campaign/LairPolicyTest.java:64, :72, :112, :191, :250, :255, :265, :307, :311`; `S/gametest/LairGameTests.java:365-387, :595, :817-821`; `S/gametest/LairSpireGameTests.java:356-361` | Spiders climb walls and creepers breach them, so the Hollow takes settlements more often; a full lair's first fill costs 188 energy instead of 164 (5x12 + 3x16 + 2x16 + 2x24 against 7x12 + 5x16), so it fills a little slower, and its upkeep is higher, since a creeper that blasts is bought again (24 each time) |
| NM14 | The tactics' gate (R14; D2), design only: `breaching.md` 13:460-462 ("none is planned work until the owner chooses it"), :469, :501, :513; `vanilla_coverage.md` 0:83-93, 2.3:236, :238, 2.4:247, 3.7:855-866, :873, :886, 5.2:1163, :1176, 6.1:1451; `strategic_buildings.md` 13:1647-1653; `ROADMAP.md` Phase 2:92, Phase 3:113; the history in `HANDOFF.md` 17:190 and 18:303-304 | Every attack-side tactic (a raider's lava pour, ender pearls thrown over a wall, scaling with dirt or ladders, the pickaxe breach, a TNT cannon, TNT minecarts, end crystals and beds as bombs, fire on wooden buildings) waits for the owner's pick | All allowed, each as player-like as a player's use (walking, player speed, a player's costs, knowing only what scouts saw); the lead orders them by the earliest waves of `vanilla_coverage.md` 3.7 (NM-T13), the pickaxe breach first (NM-T11). Docs: `breaching.md` 13 (a fourth note), `vanilla_coverage.md`, `strategic_buildings.md` 13, ROADMAP | none (unbuilt); each tactic lands with its own GameTest (NM-T13) | Each is a new attack-side system; built one wave at a time, each with a campaign check |
| NM15 | LC22's ban on TX2 and TX3 (R12, R134; D4), design only: `trapper.md` 3.3:503-512, the catalogue :525-533, 3.6:603; `strategic_buildings.md` 2.2:232-233; `vanilla_coverage.md` 0:90-91, 3.7:861-863, :879, 6.1:1451; `breaching.md` 6.5:238-239, 13:486-488; `ROADMAP.md` Phase 2:92, Phase 3:100, :102 | The deep drop pit is out ("A deep shaft near a base would also kill its own workers who stray") and TNT under a plate or a wire is out everywhere (it "fires for whoever steps there", and "no raider has a counter for it in a fight"); LC22 kept both out on own-safety grounds | Both in under D1's placement and register rules. TX2 is TK1 dug to `trapper.dropDepth` (24, PROPOSED: vanilla fall damage is the fall less the safe fall distance of 3, `LivingEntity.calculateFallDamage` :1627-1635 and `Attributes.SAFE_FALL_DISTANCE` :82-83, so 21 points, more than a full 20; measured by `trapDropPitKills`, whose shaft is walled up above the platform since the test world is flat near y=-60), never on a lane, never within 8 of a work site, a daily path of its own members or a village (the second critique, 8.6), written in the register from PLANNED. TX3 stands only where a bait may (`trapper.md` 4.2: beyond the walls box plus 16, inside the home area, 8 from lanes, roads, daily paths, work sites, buildings, villages and its own planned blocks, 12 from another bait or mine), its plate a stone one, written in the register with the bait's path cost. TNT primed by a plate or a wire has no owner (`trapper.md` 1.2:175), so a kill credits nobody, as the bait's (4.5:679). Docs: `trapper.md` 3.3, 3.6, 8, 9.2; the others above | none (unbuilt); new GameTests `trapDropPitKills` and `trapPlateMineFiresForAnyone` (NM-T10) | A villager or a member who strays off its paths can die in its own side's trap; the paths, the gaps and the register are the guard. Measured in NM-T10's campaign check: deaths in a registered trap of its own side (0 expected among members who knew of it). TX2 finds few sites, if any, inside a standard settlement's walls (`trapper.md` 3.3, an estimate that `TrapRulesTest` counts), so a main base's pits stand mostly in its 16-block margin |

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
- **NM12, what it keeps.** A faction never breaks its own planned blocks (D2). The other refusals of `Reach` are not
  settled by the answers alone: the base's ground (LC29), block entities (LC30), fluid neighbours (LC31) and building
  into a planned cell (LC32). By vanilla's formula a sword takes 200 ticks on a cobblestone block (hardness 2, no
  harvest: speed 1 / 2 / 100 a tick) and an iron axe 10 on oak planks (6 / 2 / 30), so the 100-tick cap leaves stone
  walls to the breach while wooden ones open to an axe.
- **NM13's prices** sit on the scale of `lair_energy.md` 3.1:139-145 (a zombie 12, "the cheapest"; a skeleton 16,
  "ranged, the lair's better defender"): a spider prices as a skeleton, a creeper as two zombies, since its blast is
  spent with it. The starting monsters of `BaseBuilder.java:389-400` follow the new mix, so a new lair starts with a
  zombie, a skeleton, a spider, a zombie and a creeper (largest shortfall first, ties in the order of `Kind`).
- **NM15's depth** is measured, not assumed: an NPC's health and armour may differ from a player's, so
  `trapDropPitKills` drops both a mock player and an NPC and `trapper.dropDepth` follows what kills both.

---

## 3. The lead's calls

### 3.1 LC1, settled by the owner (2026-12-10)

**Settled by the owner's answer 1** ("they can still build the defenses  and traps with what they have, and the
attackers may use any tool to invade the base"), applied by D1 to D3: option (a). The pairing ends (NM11), raiders
break an enemy base's planned blocks at player speed (NM12, TP8 brought forward), lairs buy any kind (NM13, the lead's
reading) and every tactic is the lead's to build in order (NM14); TX2 and TX3 come in with them (NM15, D4). The
question as this audit put it before the answer is kept below as the record.

**LC1. Does item 24 end item 14's hard defence?** Four rules hold a resource back until the other side can answer it,
and each hangs on the owner's item 14 ("Its fine to keep a hard defence, i believe as more tools and hero presence are
introduced things will change", `HANDOFF.md` 14:127):

- the main-base pairing (R9, R90, R114, R115, R116): a main-base defence (traps within 16 of the walls, faced gates, a
  full obsidian ring, powder snow until raiders carry boots) waits for the attack tool that counters it (owner, items
  17.4 and 19, questions 1 and 4: C2);
- raiders never break a base's planned blocks (R15, R43, R84): `S/combat/Reach.java:61-65` (`return false; // a
  faction's own building`), though a player can pickaxe the same wall; the pickaxe breach is TP8, unbuilt;
- lairs buy only zombies and skeletons, "the kinds walls stop today" (R53, R112):
  `S/logic/campaign/LairRules.java:210-225`; `lair_energy.md` 0:58-61; `HANDOFF.md` 23:429-430;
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
| LC3 | Blind bases (R16): a base no focused recon sees backs off up to 48000 ticks and may never be raided (`S/campaign/FactionDirector.java:945-965`; `S/logic/campaign/ReconRules.java:43-45, :165-170`; the cap is a time, not a count) | (a) keep item 15's letter; (b) after several failed recons, raid on the reserve's worst case | **Settled by the owner (answer 2, "no attack without knowledge"; D5): (a).** Item 15 stands and no code changes: the back-off keeps retrying (`ReconRules.java:165-170`). The rule holds for raids, sieges and hero strikes alike (a base move strikes a base its scouts reported, `big_moves.md` B9:915-918), and a lair's own sensing is its knowledge. Pinned by `T/logic/campaign/ReconTest.java:57`, `T/logic/campaign/ReserveTest.java:271` and `S/gametest/ReconTripGameTests.java:435` |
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
winning ... stays", `HANDOFF.md` 24:442-443); each reads the enemy's defence, so the lead sees it. **The owner kept
LC14 to LC18 on 2026-12-10** (answer 3, "yes"; D6): they stay as the owner's decision. LC19 is the lead's.

| Id | What and where | Default |
|---|---|---|
| LC14 | The council's verdict (R17, R93, R139): it attacks at the interval only at two thirds of the target's plan, a counter-attack at 3 to 2, else it waits (`ReconRules.java:677-682`; `S/logic/campaign/Intel.java:42-58`) | kept (P; the owner's, D6) |
| LC15 | The reserve (R18): the plan adds half again of the counted defence for what the scout could not see (`S/logic/campaign/Reserve.java:39-43`, `SHARE` 0.5); owner, "ok" (`HANDOFF.md` 15:140) | kept (P, O; the owner's, D6) |
| LC16 | The target ranking (R19): a target it can attack now first, then the fewest of its soldiers needed, then the weaker plan, then the nearest (`Reserve.java:342-346`; `ReconRules.java:209-213`) | kept (P; the owner's, D6) |
| LC17 | Own-state retreats (R141): retreat after losing half, despairing morale, sleepy's few raids, coward's avoided wars, "a cautious leader waits for a recon first" (`trapper.md` 6.2:837-838) and a post strike party of the count plus half (`strategic_buildings.md` 6.9:1021-1023) | kept (P; the owner's, D6) |
| LC18 | When a breach is planned (R13, R135): the gate is closed to NPCs, the party was beaten there last time, the heart is far from every gate, or a bold leader carries 2 TNT (`breaching.md` 6.1:169-183) | kept (P; the owner's, D6); strike the motive "raids are not made too easy" (`breaching.md` 15:642) |
| LC19 | The bow answer (R81): when its target draws a bow while the hero is airborne, a flyer lands (60%, once in 8 s; `S/logic/hero/FightMobility.java:35-36`; `S/hero/HeroFightMobility.java:362-374`) | keep (P, the hero's cover from arrows); reword "so a drawn bow is a real threat" and fix "land or dive" to "land" (`MOBILITY_AND_WORK.md` 7.5:948-949) |

### 3.4 Calls on designs not built

| Id | What and where | Options | Default |
|---|---|---|---|
| LC20 | Leader diplomacy rows (R7, R47's second half, R91, R108, R109, R131): text-only temperament rows for milestones 2 and 3 (`Temperaments.java:15-18`; rows :77, :85, :102, :106, :108, :113, :128, :134): protective pacts with weaker factions, "declare instead of betraying" (`HEROES_V2.md` 5.7:829), "never at first sight" (5.7:832-833) | (a) strike the rows that read the enemy's weakness or warn it, if the milestone survives; (b) leave them to the owner's diplomacy decision | (a) for those rows; the rest waits for the owner, who has "not decided" on leader diplomacy (`HANDOFF.md` 14:133-134) |
| LC21 | Talents (R87, R130): spymaster, "enemy raids announced before they reach the walls", and intimidation, rival councils see a defence 1.15 to 1.45 times larger (`S/logic/leader/Talents.java:107-109, :114-116`; `HEROES_V2.md` 7.2:1609, :1612) | (a) drop both; (b) tie them to sightings (only raids its people saw; no inflated estimate) | (b): neither is mercy, but both break the knowledge rule |
| LC22 | TX2 and TX3 (R12, R134): the deep drop pit and TNT under a plate are out (`trapper.md` 3.3:503-512) | (a) keep both out on own-safety grounds and strike TX3's "no raider has a counter for it in a fight"; (b) let them in | **Struck (D4): (b).** The owner's answer 1 lets defenders build "traps with what they have", which the lead reads to cover both; they come in under D1's placement and register rules, TX3 only where a TNT bait may stand (NM15). This call's own-safety default is struck |
| LC23 | The withering body (R129): it breaks blocks only when boxed, not on every hurt as vanilla's does (`BOSS_HEROES.md` 4.5:792-801) | (a) keep boxed-only on the tell ground alone and strike "answers ... would be gone"; (b) follow vanilla | (a): a breach nobody aims and nobody sees coming breaks the tell rule (F) |
| LC24 | The scout standoff (R136): "No defender on the tower can attack the scout", and the lookout makes "no sortie" (`strategic_buildings.md` 4.8:658, :668) | (a) once ranged parity lands, a defender in range shoots a seen scout; (b) keep | (a): today it is an engine and range fact; it must not become a protection |
| LC25 | The Wither's summon (R137): "summoned well away from any base" (`ROADMAP.md` Phase 3:113) | (a) "away from its own base"; (b) keep | (a): away from every base forbids summoning it at an enemy as a weapon |

### 3.5 Engine and player-like notes

| Id | What and where | Options | Default |
|---|---|---|---|
| LC26 | Lair gear by regional difficulty (critic gap 5, gap sweep G14): lair monsters are finalised with the chunk's regional difficulty (`S/campaign/BaseBuilder.java:438-446`); below an effective 2.0 the special multiplier is 0 (vanilla `DifficultyInstance.java:35-40`), so no armour, enchantments or loot pickup. On Normal, in a lair chunk force-ticked from day 0 (`S/util/ChunkLoading.java:110-118`), it first rises at about day 20.6 at full moon and day 28.6 at new moon | (a) keep vanilla's rule and document the ramp; (b) a fixed difficulty for lair spawns | (a): it reads nothing about the defender (E); the ramp goes in BALANCE.md |
| LC27 | No pillar at home: `Reach.mayPlace` bans pillaring in an own-side base (`S/combat/Reach.java:163-191`) | (a) keep (P: its own yard); (b) a pillar taken down afterwards | (a); (b) where a later design needs a pillar at home |
| LC28 | A pursuer's pillar teleports: `Pursuit.pillarUp` lifts a pursuer one block at a time by `teleportTo` (`S/combat/Pursuit.java:689-711`, :703) | (a) a player-like note for the next navigation round; (b) nothing | (a): it is outside item 24 (R); a player jumps and places |

### 3.6 Calls the answers leave open (LC29 to LC35)

The answers end the hard defence; these are the edges they do not name. Each default is the lead's; the lead's
decisions of 2026-12-11 are in 0.6. LC34 and LC35 come from the second critique (8.6).

| Id | What and where | Options | Default |
|---|---|---|---|
| LC29 | The enemy base's ground (D2's edge): `S/combat/Reach.java:74-76` refuses any unplanned block inside a base's walls box below its floor (`return false; // the base's ground: its yard floor and the rock under it`), an enemy's as its own; pinned by `S/gametest/CombatReachGameTests.java:477` and `LairGrowthGameTests.java:406-407`. Sapping (`breaching.md` 13; `vanilla_coverage.md` 3.7, wave 2B) tunnels under a wall through that ground | (a) refuse only its own side's ground, so an enemy digs in at player speed; (b) keep | (a): "any tool to invade" covers digging under a wall, as a player may; its own side keeps its floor |
| LC30 | Block entities: `Reach.java:47` refuses every block with a block entity (`s.hasBlockEntity()`), so no fighter breaks a chest, a dispenser, a bed or a banner; pinned by `CombatReachGameTests.java:478`. A raider who spots a trap's dispenser cannot break it (`trapper.md` 1.3:222-224, 9.2:1021) | (a) breakable in a hostile base by an enemy's fighter, never by its own side, never outside every base; (b) keep | (a): a player breaks a spotted dispenser with a pickaxe |
| LC31 | Fluid neighbours: `Reach.java:47` (a block holding a fluid) and :50-54 (`return false; // never let water or lava in`); pinned by `CombatReachGameTests.java:479` | (a) keep (F); (b) allow in a hostile base; (c) in a hostile base, allow a block whose fluid neighbours are water only, and keep lava refused | (a): it reads the block's place, not the enemy's state, and keeps a fighter from flooding or burning its own path; raiders' water buckets answer a lava moat (`trapper.md` TP7). The asymmetry to weigh (the second critique, 8.6): a player may break a block that touches water and an NPC may not, so under (a) a water moat flush with a wall, or a waterlogged wall block, stops NPC hands and the pickaxe breach on that side (NM-T11, part b) but not a player. (c) closes that gap and keeps lava out. **Decided (c) by the lead, 2026-12-11 (0.6)** |
| LC32 | A block into a planned cell: `Reach.mayPlace` refuses every planned cell of any base (`Reach.java:182-184`), so a raider cannot block or bridge a gap in an enemy wall; pinned by `CombatReachGameTests.java:488` ("a gap in a wall stays for the builders") | (a) refuse only its own side's planned cells; (b) keep | (a): a player may build in a gap of an enemy's wall; its own side's gaps stay for its builders |
| LC33 | Defence-side items the owner never named: dogs in a garrison and cats in the yard (`vanilla_coverage.md` 2.15:479-480; `ROADMAP.md` Phase 3:106), U8's magma gateway floor (`vanilla_coverage.md` 2.10:365; `trapper.md` 3.3:520-521; `strategic_buildings.md` 2.2:253) | (a) the lead's reading that answer 1 ("they can still build the defenses  and traps with what they have") covers them: each lands in its own wave with no gate; (b) they stay the owner's pick | (a); (b) if the lead reads answer 1 as covering only what the designs already allowed. Section 7's rows read "`no_mercy.md` LC33" and fit either |
| LC34 | A post's planned blocks (D2's edge; the second critique, 8.6): `strategic_buildings.md` 6.2 (unbuilt) has `Reach.mayBreak` read standing posts' plan index, written when no fighter broke any planned block; D2 names "the base" | (a) as at a base: an enemy's fighter breaks a post's planned block at player speed, its own side never; (b) a post keeps the refusal for everyone | (a): a strike on a post is an attack like a raid (`strategic_buildings.md` 6.9), and keeping the refusal there would hold back at a post what NM12 frees at a base (item 24). `strategic_buildings.md` 6.2 now points here |
| LC35 | A lair creeper's blast and the lair's own side (D3's edge; the second critique, 8.6): a creeper's blast hurts every entity near it but the creeper (vanilla `Creeper.explodeCreeper` :234-238; `Explosion.java:271`, :288), so beside a raid party's zombies and skeletons it hurts them, and in a fight at home (`lair_energy.md` 4.3, rule 1), where the 10-block leash keeps every monster of the lair (`lair_energy.md` 1:68; `S/event/FCEvents.java:89-90`, :100), it also breaks the lair's spire and nest blocks, which the lair pays 2 energy a block to grow back (3.1) | (a) the own-side rule of the mod's other explosives, a breacher's charge (`breaching.md` 6.5, "Never beside its friends") and a hero's blast (`S/hero/HeroBlasts.java:158-170`, `ownSideDistance`): a lair's creeper starts its fuse only when no monster of its lair and no planned block of its lair lies within the blast's reach, 6 blocks (PROPOSED: vanilla's entity reach is twice the blast's power, `Explosion.java:264`, and a creeper's power is 3, `Creeper.java:51`, so 12 for a charged one, :236; a block ray ends within 5.2 blocks, :232-237; measured as the straight distance from the creeper to each monster's position and each planned cell's centre). A replacement for vanilla's `SwellGoal` (whose `canUse` reads only the target's distance, `SwellGoal.java:19-21`; added at `Creeper.java:61`) is set on a lair's creeper where a lair monster's goals are set (`S/event/FCEvents.java:89-90`). Once lit, the blast is vanilla's and collateral is real, as after a breacher stands clear: a monster that walks in during the 1.5 s fuse (`Creeper.java:50`, 30 ticks) is hurt; (b) vanilla's blast as it is, own side included, as a player's TNT hurts a friend who stands beside it; (c) a mod rule in the blast that spares the lair's own monsters and blocks, which no player's blast has | (a): it keeps "the own side never hurt" as far as a breacher's charge does (never lit beside its own side; only (c) spares the own side always), and the blast stays the vanilla monster's (F). Its cost: a creeper crowded by its own side holds its fuse, at home most of all. Measured by NM-T12: a line on the lair log for each of its creepers' blasts, at home or away, with the lair's monsters it hurt (reported only). NM-T12 tests whichever is chosen |

---

## 4. What stays and why

| Class | Ids | What | Why it stays |
|---|---|---|---|
| F | R20, R21, R36 | A counter-attack only on a faction that struck, after a quarter of its own interval; one raid per interval from its own last raid; no grace, night or offline key in `FCConfig` (`S/config/FCConfig.java:184-249`) | cooldowns on the attacker's own use, the same for everyone |
| F | R28, R54, R149 | A lair raids with 4 or more monsters, and only a settlement it senses (96 plus 5 per spire block, at most 256; lairs 100 apart, `S/campaign/CampaignStarter.java:196`) | the lair's own size and a sensor its own building grows; owner "4 ok" (`HANDOFF.md` 23:416) |
| P | R142 | A lair keeps 4 monsters home (`MIN_HOME`, `LairRules.java:113`) | its own garrison |
| F | D1, D2 | Traps keep off the ways of members and villagers (`trapper.md` 3.1, 3.3's TX2 and TX3, 4.2; the villager rule for every trap and TX2's path gap written by the second critique, 8.6) and are written in the register so its own NPCs walk round them (5.4); TNT traps stand beyond 16 of the walls box (owner, `trapper.md` 4.2); a faction never breaks its own planned blocks (`Reach.java:61-65` for its own side, NM12) | placement and ownership rules that protect the base's own people, the same whoever attacks |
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
| O | R92, R147 | A council launches only on a focused recon no older than half a day (owner, item 15) | the knowledge rule; its blind-base side is LC3, settled by the owner on 2026-12-10 (answer 2, D5) |
| O | R117, R118, R119 | Item 14's quote itself (its hard defence ended on 2026-12-10: NM11 to NM15); item 11 ("no need for anyone to be "civil" in battle"); item 22's circle, sound and day's cooldown | item 11 already says item 24; a tell and a cooldown are F |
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

The owner's answers of 2026-12-10 resolve C1, C2 and C4 (D7); C3, C5 and C6 stand, C6 with TX2 and TX3 let in.

- **C1. Item 14, the hard defence** (`HANDOFF.md` 14:127): "Its fine to keep a hard defence, i believe as more tools
  and hero presence are introduced things will change". **Resolved by the owner on 2026-12-10** (answer 1): the hard
  defence ends (D1 to D3; NM11 to NM14). Item 24 is newer and the owner has now said it covers the defence side and
  the attack side alike. HANDOFF items 14, 17, 19 and 22 get a one-line note (7.2).
- **C2. Item 17.4 and item 19, the pairing.** The owner's words were "4 allow them" (`HANDOFF.md` 17:167) and "All
  the latest questions : default" (19:307), which settled defence buildings at "the main base only together with an
  attack tool that counters each one" (17:180-181), "Closer traps wait for theirs." (19:310-311) and "a full obsidian
  ring waits until they can mine through it" (19:319-320). **Resolved by the same answer**: every defence lands at
  the main base at once (D1, NM11), and raiders may mine an enemy's walls, obsidian included, at player speed (D2,
  NM12, TP8 brought forward). NM8 had already struck the lead's own rules around the pairing.
- **C3. Item 17.6, the undead's half damage.** The owner's words were "6 yes to all" (`HANDOFF.md` 17:167-168);
  HANDOFF records that it settled "the undead's half damage to NPCs ends when structure raids start" (17:197). That
  date belongs to a rule that softens the lair by its target's kind; LC2's default moves it forward and must be told
  to them.
- **C4. Item 15, focused recon** (`HANDOFF.md` 15:136-137): "Only estimate enemy defence when the scout or other
  related role makes a report of what he saw while focused on this particilar task". **Resolved by the owner on
  2026-12-10** (answer 2, "no attack without knowledge"): LC3 is settled as (a). No faction raids, besieges or
  strikes with a hero a base it has no scout's knowledge of; a lair's own sensing is its knowledge (D5).
- **C5. The come-back clock is a lead reading told to the owner.** On 2026-11-12 the owner answered the walls
  question with "its ok for heros to use their abilities to makes thing "unfair"" (`MOBILITY_AND_WORK.md`
  19.1:1719) and added "if the hero tries to escape, its ok if they make it impossible for the catcher" (19.1:1723).
  The rule that a fighting hero "comes back" (19.1:1755-1756) is the lead's addition, "the reading told to the owner"
  (19.1:1725); they were not asked about it. NM7 removes it under item 24 and tells them, so they can say if they
  want it kept; no owner decision is overruled.
- **C6. TX1 to TX3 are lead defaults** shown to the owner on 2026-12-03 "as lead defaults, not as questions, and not
  overruled, so they stay lead defaults" (`HANDOFF.md` 19:329-331). NM9 changes only TX1's reason. TX2 and TX3 come
  in by the owner's answer 1 as the lead reads it (D4, NM15), so those two defaults end; TX1 stays out on scope.

No other owner decision conflicts. Item 11 (`HANDOFF.md` 11:107-112) already says the same as item 24, and item 22's
tell and cooldown are class F. The TNT bait's distance (`trapper.md` 11, question 2) is the owner's and stays (D1);
TX3 keeps to it.

---

## 6. Build plan

The tasks wait until the art round ends (the machine is shared) and run with the next Java round or the combined live
check (`HANDOFF.md` 6:1803-1809). Each lands with its tests green: unit tests, then GameTests (counts at handoff 174
and 137). They run in this order: NM-T1 to NM-T6, then NM-T11's part a and NM-T12 (the owner's answers that change code
now), then NM-T7's remainder, NM-T8 and NM-T9, whose campaign check shows them all. NM-T11's part b, the pickaxe
breach, follows as the first breach work, ahead of the TNT expert (`breaching.md` X2), with its own campaign check.
NM-T10 and NM-T13 follow the waves of the trapper, the strategic buildings and the tactics, each with its own
campaign check. NM-T6 builds only the calls the lead accepts.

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
- **NM-T7. Design-doc edits.** Done in part on 2026-12-10 (the apply step, 49c8fde, and the critique pass, 8.6): the
  designs have lost the pairing (the first half of NM-T10). Left, after the art round like every task here: the 32
  rows of 7.1 and 7.2 whose Done cell begins "no", the 17 rows of 7.3 (with the art round's commit of
  `HEROES_V2.md`) and the pronouns 8.6 lists.
- **NM-T8. Player docs and the jar.** README.md and BALANCE.md lines not yet done above (NM12: README.md:145-150 and
  BALANCE.md:562-566; NM13: BALANCE.md:1074-1095); `docs/factionclash-common.toml` regenerated only if a config key
  changed (none is planned); rebuild `download/factionclash-0.1.0.jar` and put its SHA-256 on README.md line 13.
- **NM-T9. The campaign check** (`HANDOFF.md` section 4, :502-523), with the combined live check: seed 20261107,
  `fc start 256`, `tools/days.sh` 8 days, `tools/rolltrack.py`, `tools/warcheck.py`'s launch table and lairs section,
  `tools/sim.py`'s lair line every quarter day. It must show: each faction's first raid launched before day 1.5 on a
  good recon; each lair's first raid at its first sensing with 4 monsters (near day 0.55 and 0.69 after building, not
  day 1.25); no faction wiped before day 3 by the earlier raids (if one is, report it to the owner, not a gate); in
  hero fights, no flyer stays aloft past its air budget. For the owner's answers: every launch on a scout's report
  (`warcheck.py` flags a "no recon" basis as a FAILURE; D5); raids that end inside a settlement's walls, and planned
  blocks broken by hand queued and rebuilt (each base's `repairs=` in `tools/sim.py:74` rises after a raid and falls
  back; NM-T11); each lair's standing mix at home within 1 of 5 : 3 : 2 : 2 of a full lair of 12 at the polls of
  day 7 (PROPOSED; the dump's count by kind, NM-T12), with purchases and raid parties by kind reported
  (`warcheck.py`'s lairs section), and the share of the Hollow's raids that end inside the walls, reported to the
  owner. The lair round's expectation (7), "no settlement razed by the Hollow (the hard
  defence)" (`HANDOFF.md` 6:1816-1817), no longer holds as a pass mark under NM13: the count is reported, not judged
  (D7 leaves that text as it is).
- **NM-T10. The pairing's end and the trap and defence templates (NM11, NM15; NM8).** First the designs lose the gate
  (section 7; done on 2026-12-10 by the apply step and 8.6). Then, when the trapper (`trapper.md` 10, TP0 to TP9) and
  the strategic buildings (`strategic_buildings.md` 11, ST8 and ST9, and the rows of 2.2) are built in their waves
  (`vanilla_coverage.md` 3.3: 3A, 3E), their main-base templates carry no gate: `logic/war/DefenceCheck` is never
  written, and the trapper's zone rule (`trapper.md` 3.1) offers every kind at a main base, the TNT kinds (TK7, TX3)
  only in the field band. TX2 adds `trapper.dropDepth` (24, PROPOSED) to TP1's pit. Tests: `trapper.md` 9's lists
  without `DefenceCheckTest` and its sabotage; `TrapRulesTest` gains the village gap and TX2's gaps (8 from a work site,
  a daily path and a village) and counts TX2's sites by zone on the standard layout (`trapper.md` 3.3, 9.1); new
  GameTests, each in its own batch: `trapDropPitKills` (a shaft walled up 24 above the platform, since the test world is
  flat near y=-60: a mock player and an NPC fall 24 and die; the register lists the pit; a member who knows it walks
  round), `trapPlateMineFiresForAnyone` (a member who does not know it, an enemy NPC and a mock player each set it off;
  a member who knows it walks round) and "a main base builds a full obsidian ring and powder snow with no raider tool in
  the world". Campaign check (in its wave, `HANDOFF.md` section 4): main bases build traps within 16 of the walls, rings
  and powder snow once the faction has the materials; no member dies in a registered trap of its own side and no
  villager in any registered trap (the death lines of `logs/latest.log`, by cause); the share of settlement raids that
  get inside a main base's walls, reported to the owner, not a gate.
- **NM-T11. The raiders' breach (NM12; LC29, LC30 and LC32 as accepted), in two parts.**
  - **Part a, built with NM-T12.** `S/combat/Reach.java:61-65` refuses a planned block only to its own side
    (`Diplomacy.hostile`, as :66-68 reads it); the class comment (:21-28) and `mayBreak`'s (:38-44) follow; LC29 changes
    :74-76, LC30 :47, LC32 :182-184; `S/hero/HeroRaid.java:309-313` asks `mayBreak` for an iron door too. The pursuit
    planner keeps `MAX_BREAK_TICKS` (100, :31, :134): a wall slower than 5 s with what a fighter holds is the breach's
    work (part b), not a pursuit's. A wooden door is passable (`Reach.java:98-99`), so the planner walks through it
    (:127-128; `S/combat/Pursuit.java:643-644`) and no test asks a fighter to break one. Tests:
    `S/gametest/CombatReachGameTests.java:465` becomes "an enemy may break a planned block, its own side may not"; :477,
    :478 and :488 follow LC29, LC30 and LC32; `LairGrowthGameTests.java:400-401` and :406-407 follow NM12 and LC29; new
    GameTests, each in its own batch: an enemy fighter holding an iron axe breaks a planned oak-plank wall cell (10
    ticks by vanilla's formula, NM12's note) and the repair scan queues it (`FactionDirector.java:725-753`); an enemy
    fighter holding an iron pickaxe breaks a planned iron door; a fighter never breaks its own side's planned block; a
    raiding hero reads an enemy's planned stone gate cell as BREAKABLE and its own side's as SHUT. Docs:
    README.md:145-150; BALANCE.md:562-566. Campaign check: NM-T9 (hand breaks of wooden walls and fences, the repairs
    after raids).
  - **Part b, the pickaxe breach (`trapper.md` TP8), brought forward ahead of the TNT expert.** The breach machinery it
    needs is unbuilt and written for TNT: a breacher carries TNT (`breaching.md` 5:149), a raid plans a breach only when
    its party carries TNT (6.1:171), and the spot planner `logic/war/BreachPlanner` is task X1, still open (12:446; no
    `S/logic/war` package exists). Part b brings forward X1's `BreachPlanner` (`S/logic/war/BreachPlanner.java`, pure,
    with `T/logic/war/BreachPlannerTest.java`) and X3's muster and escorted approach (breachers named when the raid is
    launched, `S/campaign/FactionDirector.java:1217`, and a breacher goal that mines under its party's cover); X3's
    placing, lighting, standing clear and second charge stay with the TNT expert (`breaching.md` 12 says so). Its open
    points, as PROPOSED defaults for the lead:
    - who: a pickaxe breacher is a raider carrying a pickaxe that harvests the wall's block (vanilla's correct tool: a
      diamond or netherite one for obsidian). The council names breachers within `war.breachersPerRaid` (2), TNT
      carriers first (`breaching.md` 5); with no fitting pickaxe in the party, a swordsman takes the best one from the
      storehouse at the muster, as 5's third case takes TNT;
    - when: 6.1's four triggers stay as they are (LC18, the owner's, D6); only "its party carries TNT" widens to
      "carries TNT or a pickaxe breacher's pickaxe", and with both the planner takes the better-scored spot;
    - where: 6.2's factors stay but two. "Breakable" becomes the time to mine a 1-wide, 2-high hole through the wall
      with the breacher's pickaxe (vanilla's formula, `S/work/BlockWork.java:71`), lower better, so obsidian is a
      candidate (9.4 s a block with a diamond pickaxe, `trapper.md` 1.2). "Dry" becomes "no fluid beside any cell of the
      hole", since `Reach.java:50-53` refuses a block that touches a fluid (LC31); a blast's absorption does not apply.
    Tests: `BreachPlannerTest` (an obsidian cell scored by its mining time; a wet cell refused; a TNT and a pickaxe cell
    compared); GameTests, each in its own batch: a breacher opens a two-high hole in a planned obsidian wall and its
    party walks through; a party with neither TNT nor a fitting pickaxe plans no breach. Docs: BALANCE.md (TP8's
    constants, PROPOSED); `breaching.md` 5, 6.1, 6.2 and 12 point here. Campaign check: its own 8-day campaign
    (`HANDOFF.md` section 4), where bases have stone walls: a line on the raid's log for each block a breacher mines and
    the raid's end in `warcheck.py`'s launch table; obsidian rings come in their wave (3E, NM-T10's check).
- **NM-T12. The lairs' kinds, with their prices (NM13).** `S/logic/campaign/LairRules.java:95-104` (`Kind` gains SPIDER
  and CREEPER; `SPIDER_COST` 16 and `CREEPER_COST` 24, PROPOSED), :115-118 (`cost`), :211-225 (shares 5 : 3 : 2 : 2 and
  `nextKind` over four counts), :229-256 (the party); `S/campaign/LairRuntime.java:395-418` (`type`, `kindOf`),
  :618-626; `S/campaign/BaseBuilder.java:389-400` (the starting monsters follow the mix);
  `S/logic/campaign/LairPolicy.java:76, :167`; the measure's tools: `S/command/FCCommands.java:734` (the dump's lair
  monsters by kind), `tools/sim.py:123-127` (the lair line prints them), `tools/warcheck.py:548-553` (purchases by kind
  from the decision records). Tests: `T/logic/campaign/LairRulesTest.java:148-186` (the mix, the prices and the order),
  `T/logic/campaign/LairPolicyTest.java:64, :72, :112, :191, :250, :255, :265, :307, :311` (four-kind views);
  `S/gametest/LairGameTests.java:365-387, :595, :817-821` and `S/gametest/LairSpireGameTests.java:356-361` (the kinds
  spawned); a new GameTest: a lair with the energy for a creeper buys one in the mix's order, and a creeper that blasts
  a settlement's wall queues its repairs; with LC35 as decided, one more (under its default (a): a lair's creeper with a
  foe 2 blocks away holds its fuse while one of its lair's zombies stands within 6 of it, and lights once none does),
  and a line on the lair log for each of its creepers' blasts, at home or away, with the lair's monsters it hurt
  (reported only). Docs: BALANCE.md:1074-1095; README.md's lair lines. Campaign check: NM-T9.
- **NM-T13. The tactics, in the lead's order (NM14).** Each lands in the earliest wave `vanilla_coverage.md` 3.7
  gives it; within a wave the answers to the defences NM11 ungates come first. The lead's order: wave 1 (gunpowder by
  trade 1C, snowballs and eggs off a ledge 1E, breaking torches at night 1F); 2B (sapping, with LC29, and dirt pillars
  over a wall first; then fire on wooden buildings, fishing rods, crossbow fireworks, economic raids); 2C (TNT
  minecarts); 3A (the raiders' answers to the trapper's kinds first: shears on a known wire, TP3, boots and cutting
  webs, TP5, water buckets, TP7; then ladders over a wall, a raider's lava pour, TNT cannons); 3D (pearls over a wall
  first, then wind charges and luring monsters); 3E and 3F (respawn anchors, splash and lingering potions, end
  crystals and beds as bombs where they work). Boat traps stay harmless (V7: an NPC put in a boat gets out at once).
  Each tactic is written as a design section first (its files and constants, PROPOSED), then built with a GameTest
  that shows it against an NPC defender and a player alike. Campaign check (each wave's, `HANDOFF.md` section 4): the
  tactic logs its use on the raid's line, `warcheck.py`'s launch table shows how those raids ended, and no tactic is
  used on a base no scout reported (D5).

---

## 7. Edits other docs need

Every row is one edit: the section and line in the file at HEAD b513257, the text as it is (an exact quote; wrapped
lines are joined by one space and a table cell's pipe shows as `\|`), the new text (or, when it is long, what to do,
in plain words) and why (the NM or LC id and the lead's decision, 0.6). A check opened every cited line with
`git show HEAD:<file>` and found each quote there. The rows carry over the first version's list (NM1 to NM10 and the
lead's defaults, now with exact quotes and corrected cites in `MOBILITY_AND_WORK.md` 5.1) and add the owner's
answers; the first version's row for item 24's pointer and ROADMAP's row is done (commit 59dfda4). Records stay as
written (7.4); each doc whose live rules change gets one dated note. NM-T7 applies what is left after the art round
(6).

Applied on 2026-12-10 (the Done column of 7.1 and 7.2): 221 rows done and one in part (`trapper.md` 9.2: the two
GameTests added, the dispenser line waiting for LC30). 32 rows were not applied: 30 in files outside that step
(`docs/design/README.md`, `SLICE_PLAN.md`, the kits, `research-archetypes.md`), which NM-T7 still applies; HANDOFF's
carried-over row, outside D7; and `trapper.md` 1.3, which waits for LC30. The same step fixed 15 places that no row
named and that still stated an ended rule, on or beside a grep hit (lines at b513257): `strategic_buildings.md` 0:50,
2.2:230-231, 2.2:233-234 and its table :250, :253 and :255 (two); `vanilla_coverage.md` 2.15 M13:479 and 3.2:768, :769
and :771-772; `ROADMAP.md` :92 (two) and :100; `recon.md` 5.4:763-764.

The second critique (8.6) then reverted two rows (`lair_energy.md` 1:71 and 1:73: a code-fact table, which changes
with NM-T3), extended HANDOFF's item 19 note, amended some applied text and fixed the live lines that still stated
an ended rule; the last table of 7.1 lists them, with lines and quotes at 49c8fde. Counts now: 219 rows done, one in
part, two reverted and 32 not applied, plus the second critique's rows.

### 7.1 Design docs, ROADMAP and the hero docs

#### `docs/design/trapper.md` (45 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| header:6-7 | `` a choice that answer settles is labelled `` | after this sentence add: "On 2026-12-10 the owner ended the hard defence (`docs/HANDOFF.md` item 24; `no_mercy.md` NM11 to NM15): 12.4 records what that changes here." | NM11, NM15; D1, D4 | done |
| header:11 | `` the watch, the pairing rule), `` | the watch, the defence templates), | NM11; D1 | done |
| 0.1:28-29 | `` a trap at the main base lands only together with an attack tool that counters it (the pairing rule). `` | since 2026-12-10 traps are allowed at the main base too, at once, built with what the faction has (owner; `no_mercy.md` NM11); TNT keeps to the field beyond 16 blocks of the walls (4.2). | NM11; D1 | done |
| 0.1:31-32 | `` Piston gates and obsidian walls are allowed under the same rule; this document names their counters and `` | Piston gates and obsidian walls are allowed at once as well; this document names the raiders' answers to them and | NM11; D1 | done |
| 0.3:84-87 | `` The pairing rule still holds for traps at a main base: a trap there lands together with an attack tool that counters `` | replace the paragraph with: "The pairing rule held for traps at a main base until 2026-12-10, when the owner ended it (`no_mercy.md` NM11): a trap there lands at once. Traps outside a main base's walls are the owner's decision since 2026-12-03 (11, question 1)." | NM11; D1 | done |
| 0.4:93 | `` a fighter that no cap counts would grow the hard defence `` | a fighter that no cap counts would add a soldier the garrison cap does not see | NM11; D1 (stale motive) | done |
| 0.4:95 | `` The **combination check**: a main-base defence is refused if, with the others, it leaves raiders no working counter `` | strike the row | NM8 | done |
| 1.3:222-224 | `` Trap parts with block entities cannot be broken by fighters `` | if LC30 is accepted: "**Trap parts with block entities** are broken by an enemy's fighters like any block (`no_mercy.md` LC30), never by their own side's; a block next to a fluid stays refused (LC31)." | LC30, LC31; D2 | no: LC30 open |
| 1.3:225-226 | `` Planned blocks are never broken by anyone's fighters.** A trap must not enter a base's plan index, or raiders `` | "**Planned blocks are never broken by their own side's fighters**; an enemy's fighters break them at player speed (`no_mercy.md` NM12). A trap still stays out of a base's plan index, since repairs would refill its cells (item 5)." | NM12; D2 | done |
| 3.1:357 | `` main-base defence: only together with its counter (3.2) `` | allowed now, as in every zone (owner, 2026-12-10; `no_mercy.md` NM11); no TNT trap here (TK7, TX3) | NM11, NM15; D1, D4 | done |
| 3.1:360 | `` not main-base defence: allowed now. Each kind still names its counter (3.6) `` | allowed now; the only zone for TNT traps (TK7, TX3; 4.2) | NM11, NM15; D1, D4 | done |
| 3.1:365-366 | `` and a planned block can never be broken by fighters, so its counter would not work. `` | strike the clause (the sentence ends at "(1.3, item 5).") | NM12; D2 | done |
| 3.2:372 | `` ### 3.2 The pairing rule and the combination check `` | ### 3.2 The pairing rule and the combination check (ended 2026-12-10) | NM8, NM11; D1 | done |
| 3.2:374-387 | `` At the main base a trap lands only together with an attack tool that counters it `` | replace 3.2's body with: "Both ended on 2026-12-10. The owner's answer to `no_mercy.md` LC1 ends the pairing: a trap or a defence at a main base lands at once, built with what the faction has (NM11). The combination check and its rules (lava only within 3 of a gate, no full obsidian ring, no powder snow across every lane until raiders carry boots) are struck (NM8, NM11). Each kind still names the raiders' answer to it (3.6), attack-side work the lead orders (NM14)." | NM8, NM11; D1, D2 | done |
| 3.3:391 | `` Codes are stable: TK1 to TK7 are in; TX1 to TX3 are out. `` | Codes are stable: TK1 to TK7 are in, and TX2 and TX3 since 2026-12-10 (`no_mercy.md` NM15); TX1 is out. | NM15; D4 | done |
| 3.3, 3.5:410, :429, :442, :458, :472, :492, :575, :579 | `` Counter at a main base: `` | Raiders' answer: | NM11; D1 (a counter is no longer a gate) | done |
| 3.3 TK4:457 | `` - *Where:* every zone; at the main base only once its counter lands. `` | - *Where:* every zone. | NM11; D1 | done |
| 3.3 TK4:460 | `` Until TP5, no powder snow at a main base. `` | strike the sentence | NM11; D1 | done |
| 3.3 TK6:489-491 | `` - *Where:* every zone; at the main base only within 3 of a gate (3.2). `` | "- *Where:* every zone, with nothing that burns within 6; a main-base outlet beside a gate needs a gate that does not burn (today's oak doors fail: a gatehouse with iron doors or a piston gate, `strategic_buildings.md` 2.3, ST8)." | NM8 | done |
| 3.3 TK6:493 | `` which the gate-only rule keeps `` | strike the clause | NM8 | done |
| 3.3 TX1:499-501 | `` kills with no counter in a fight. `` | "kills. Out on scope: `vanilla_coverage.md` X12 does not plan falling blocks." (lead default kept) | NM9 | done |
| 3.3 TX2:503-506 | `` **TX2. Drop trap: out as its own kind** `` | replace TX2 with: "**TX2. Drop trap: in** (since 2026-12-10; `no_mercy.md` NM15, the lead's reading of the owner's "traps with what they have"). TK1 dug to `trapper.dropDepth` (24, PROPOSED: fall damage is the fall minus 3, so 21 points, more than a full 20; measured by `trapDropPitKills`). Lethal, so never on a lane, never within 8 of a work site, and written in the register from PLANNED so its own NPCs walk round it (5.4). Every zone." | NM15, LC22; D4 | done |
| 3.3 TX3:507-512 | `` **TX3. TNT under a pressure plate or a wire: out everywhere** `` | replace TX3 with: "**TX3. TNT under a stone plate or a wire: in where a bait may stand** (since 2026-12-10; `no_mercy.md` NM15): the field band of 4.2 only, with its gaps (8 from lanes, roads, daily paths, work sites, buildings, villages and planned blocks; 12 from another bait or mine), written in the register from PLANNED with the bait's 8-cell path cost (5.4). TNT primed by a plate or a wire has no owner, so a kill credits nobody, as the bait's (4.5). The tech update's land mine (7) stays a separate item that waits for the owner's word." | NM15, LC22; D4 | done |
| 3.3:520-521 | `` is not lava and stays the owner's pick. `` | is not lava; whether answer 1 covers it is `no_mercy.md` LC33. | LC33 | done |
| 3.3 table:525 | `` Main base counter `` | Raiders' answer | NM11; D1 | done |
| 3.3 table:533 | `` none needed: never at a main base `` | keep the row; after it add two rows: TX2 drop pit, wire, yes, spotting the hooks and walking round (TP3), TP3, TP4; TX3 plate or wire mine, plate or wire, yes, spotting the plate or wire, shears on a wire (TP3), TP3, TP6 | NM15; D4 | done |
| 3.4:553 | `` `trapper.pourCrowd` (2) enemy fighters within 4 of the foot of the column `` | an enemy fighter within 4 of the foot of the column | LC9 | done |
| 3.4:557-558 | `` At a main base a pour post needs a wall walk or a gatehouse (themselves main-base defence with their own counters) and the gate-only rule of 3.2. `` | A pour post needs a wall walk or a gatehouse (built at once since 2026-12-10, `no_mercy.md` NM11); the gate-only rule is struck (NM8). | NM8, NM11 | done |
| 3.5:581 | `` so its counter is a new one: `` | so the raiders' answer is a new one: | NM11; D1 | done |
| 3.5:582-586 | `` Until it lands, the combination check refuses a full obsidian ring at a main base `` | replace from "It needs an exception" to "(TP8)." with: "It needs `Reach.mayBreak` to open a hostile base's planned blocks (`no_mercy.md` NM12). A full ring is allowed at a main base at once since 2026-12-10 (owner; NM11 ends question 4's wait); the pickaxe breach comes forward (TP8, `no_mercy.md` NM-T11)." | NM11, NM12; D1, D2 | done |
| 3.5:587-588 | `` at a main base it leaves no dry breach cell, so the combination check refuses it until water buckets for raiders (TK6's counter) land. `` | allowed at a main base too since 2026-12-10 (`no_mercy.md` NM8, NM11); raiders' water buckets (TP7) answer it. | NM8, NM11; D1 | done |
| 3.6:590 | `` ### 3.6 Counters at a main base, in one table `` | ### 3.6 Raiders' answers, in one table (no longer gates since 2026-12-10: `no_mercy.md` NM11) | NM11; D1 | done |
| 3.6:592 | `` Earliest at a main base `` | Lands with | NM11; D1 | done |
| 3.6:598 | `` TNT breach bypass (gate-only rule); raiders' water buckets `` | raiders' water buckets; the TNT breach round it | NM8 | done |
| 3.6:602 | `` pickaxe breach `` | pickaxe breach (brought forward: `no_mercy.md` NM-T11) | NM12; D2 | done |
| 3.6:603 | `` none: never at a main base `` | keep the row; after it add: TX2 drop pit, spotting the hooks, TP3; TX3 plate or wire mine, spotting the plate or wire and shears on a wire, TP3 | NM15; D4 | done |
| 8:962 | `` `trapper.powderDepth` `` | keep; after it add a row: `trapper.dropDepth`, 24, a drop pit's depth (TX2: fall damage is the fall minus 3) | NM15; D4 | done |
| 8:966 | `` `trapper.gateLaneLava` `` | strike the row | NM8 | done |
| 8:969 | `` `trapper.pourCrowd` \| 2 `` | the value 2 becomes 1 ("an enemy fighter within 4 of the foot") | LC9 | done |
| 9.1:992-995 | `` `DefenceCheckTest`: a piston gate with ordinary walls passes `` | strike the item (no `DefenceCheck`: `no_mercy.md` NM8, NM11) | NM8, NM11 | done |
| 9.2:1021 | `` it cannot break the dispenser `` | it breaks the dispenser too in an enemy base (if LC30 is accepted); after the row add `trapDropPitKills` (a shaft walled up 24 above the platform, since the test world is flat near y=-60: a mock player and an NPC fall 24 and die; the register lists the pit; a member who knows it walks round) and `trapPlateMineFiresForAnyone` (a member who does not know it, an enemy NPC and a mock player each set it off; a member who knows it walks round) | LC30, NM15; D4 | part: the two GameTests added; the dispenser line waits for LC30 |
| 9.3:1042 | `` The combination check skipped: `DefenceCheckTest`'s obsidian ring case fails. `` | strike the item | NM8 | done |
| 10:1064 | `` `DefenceCheck`,  `` | strike `DefenceCheck` from TP1 | NM8, NM11 | done |
| 10:1071 | `` The pickaxe breach for obsidian rings (`Reach.mayBreak` exception, breacher behaviour) `` | The pickaxe breach of any hostile wall, obsidian included (`Reach.mayBreak` opens a hostile base's planned blocks, `no_mercy.md` NM12; breacher behaviour); its "Where it fits" becomes "brought forward: `no_mercy.md` NM-T11, before the TNT expert" | NM12; D2 | done |
| 12.3:1210 | `` supersedes them. `` | after 12.3 add "### 12.4 The owner's answers to `no_mercy.md` (2026-12-10)": the owner's words verbatim ("1 they can still build the defenses  and traps with what they have, and the attackers may use any tool to invade the base / 2 no attack without knowledge / 3 yes"); what changed here: the pairing and the combination check ended (3.2), every zone allows traps (3.1), TX2 and TX3 are in (3.3), a counter is the raiders' answer, not a gate (3.3, 3.6), TP8 comes forward (10); 11 and 12.1 to 12.3 are left as written. | NM8, NM11, NM12, NM15; D1, D2, D4 | done |

#### `docs/design/strategic_buildings.md` (32 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| header:6-7 | `` and defence buildings allowed at outposts and towers now, and at the main base only together `` | after the paragraph add: "Since 2026-12-10 the owner's answers to `no_mercy.md` end the main-base pairing: defence buildings land at the main base at once (`no_mercy.md` NM11; 2.2)." | NM11; D1 | done |
| header:34 | `` a tech level, the hard defence kept, no pacts `` | a tech level, the hard defence ended on 2026-12-10 (`no_mercy.md`), no pacts | NM11; D1 | done |
| 0:50 | `` and at the main base only together with an attack tool that counters each one" (que `` | keep the quote; after its cite add "; at the main base at once since 2026-12-10 (`no_mercy.md` NM11)" | NM11; D1 | done |
| 0.1:72 | `` at outposts and towers now, and at the main base only together with an attack tool that counters each one (2.2; `` | at outposts, towers and the main base, at once since 2026-12-10 (`no_mercy.md` NM11; 2.2; | NM11; D1 | done |
| 2.2:209-210 | `` The owner keeps the hard defence as it is (2026-11-25), `` | The owner kept the hard defence (2026-11-25) until 2026-12-10, when the owner's answers to `no_mercy.md` ended it, | NM11; D1 | done |
| 2.2:217-228 | `` **The pairing rule** (option (b) of sent item 4, which the owner answered "allow them"): allowed "at outposts and towers `` | replace from "**The pairing rule**" to "None of these is in the first build (ST0 to ST5)." with: "**The pairing rule ended on 2026-12-10.** The owner's answer 1 to `no_mercy.md` LC1 ("they can still build the defenses  and traps with what they have, and the attackers may use any tool to invade the base") ends it: each building here lands at a main base at once, built with what the faction has (`no_mercy.md` NM11). The raiders' answers (the TNT breach, the pickaxe breach, shears, boots, water buckets, ladders, pearls over a wall) are attack-side work in the lead's order (NM14, `no_mercy.md` 6). None of these is in the first build (ST0 to ST5)." | NM11, NM14; D1, D2 | done |
| 2.2:232-233 | `` TNT under a plate or a wire stays out everywhere (`trapper.md` TX3, lead default, shown `` | TNT under a plate or a wire only where a bait may stand (`trapper.md` TX3, since 2026-12-10, `no_mercy.md` NM15). | NM15; D4 | done |
| 2.2 table:249 | `` a main-base wall, so only with its counter. Ladders (`vanilla_coverage.md` U1) are the one named, and scaling a wall with them is still the owner's pick (`breaching.md` 13), so for now no settled counter is named (section 13). `` | at a main base at once since 2026-12-10 (`no_mercy.md` NM11); ladders and scaling answer it (NM14). | NM11, NM14; D1, D2 | done |
| 2.2 table:249 | `` (at a main base only within 3 of a gate, `trapper.md` 3.2) `` | strike the parenthesis | NM8 | done |
| 2.2 table:250 | `` at the main base only together with its counter, the breaching of the Phase column `` | at the main base at once since 2026-12-10 (`no_mercy.md` NM11); the breaching of the Phase column answers it | NM11; D1 | done |
| 2.2 table:251 | `` at the main base only with its counter, the TNT breach through a wall cell beside the gate; a full ring waits for the pickaxe breach `` | at the main base at once, a full ring included (`no_mercy.md` NM11); the TNT breach beside a faced gate and the pickaxe breach (brought forward, NM-T11) answer them | NM11, NM12; D1, D2 | done |
| 2.2 table:253 | `` at the main base only with its counter, and none is settled yet `` | at the main base at once since 2026-12-10 (`no_mercy.md` NM11) | NM11; D1 | done |
| 2.2 table:253 | `` U8's magma gateway floor is no moat and stays the owner's pick `` | U8's magma gateway floor is no moat; whether answer 1 covers it is `no_mercy.md` LC33 | LC33 | done |
| 2.2 table:255 | `` at the main base only with its counter `` | at the main base at once since 2026-12-10 (`no_mercy.md` NM11), with these as the raiders' answers | NM11; D1 | done |
| 2.2 table:256 | `` at a main-base gate only with its counter `` | at a main-base gate at once since 2026-12-10 (`no_mercy.md` NM11) | NM11; D1 | done |
| 2.3:274-277 | `` are allowed under the same rule as the other defence buildings `` | replace from "are allowed under the same rule" to "no working counter." with: "are allowed at outposts, towers and the main base, at once since 2026-12-10 (`no_mercy.md` NM11). Lava traps are the trapper's (`trapper.md` 3.3, TK6). The raiders' answers are `trapper.md` 3.6's; the combination check is struck (NM8)." | NM8, NM11; D1 | done |
| 2.3:288 | `` At least 2 enemy fighters within 4 of the foot of the column `` | An enemy fighter within 4 of the foot of the column | LC9 | done |
| 2.3:289-290 | `` At a main base only within 3 of a gate, so the TNT breach keeps a dry wall cell (`trapper.md` 3.2). `` | strike the sentence | NM8 | done |
| 2.3:321 | `` *Counter at a main base.* `` | *Raiders' answer.* | NM11; D1 | done |
| 2.3:322-323 | `` At outposts and towers it is allowed now (a tower's door, for example). `` | It is allowed everywhere at once (`no_mercy.md` NM11). | NM11; D1 | done |
| 2.3:334-337 | `` A full ring: the pickaxe breach (PROPOSED, `trapper.md` TP8). Until it lands, `` | "*Raiders' answer.* A faced gate: the TNT breach through a wall cell beside it, 6 or more from the gate (settled, Phase 2, with 3E's casting). A full ring: the pickaxe breach (PROPOSED, `trapper.md` TP8, brought forward). Allowed everywhere at once since 2026-12-10 (`no_mercy.md` NM11)." | NM11, NM12; D1, D2 | done |
| 2.3:339-341 | `` Within 16 blocks of the walls box a trap is main-base defence and waits for its counter. `` | replace the paragraph's first two sentences with: "Since 2026-12-10 a trap is allowed at once in every zone, the main base included (`no_mercy.md` NM11); TNT traps keep to the field beyond 16 blocks of the walls box (`trapper.md` 4.2, TX3)." | NM11, NM15; D1, D4 | done |
| 4.8:658 | `` No defender on the tower can attack the scout. `` | No defender on the tower can reach the scout today (an engine and range fact); once ranged parity lands, a defender in range shoots a seen scout (`no_mercy.md` LC24). | LC24 | done |
| 4.8:668 | `` no sortie (question 2) `` | no sortie (question 2; an order of its own posture, not a protection: `no_mercy.md` LC24) | LC24 | done |
| 7.3:1113-1114 | `` The hard defence the owner keeps is not changed in who fights (question 2). `` | Who fights is not changed (question 2). | NM11; D1 (stale motive) | done |
| 10.2:1344-1345 | `` and the rule that refuses a full obsidian ring at a main base by `DefenceCheckTest` (`trapper.md` 9.1). `` | strike the clause (the sentence ends at "`trapLavaHandPour`).") | NM8, NM11 | done |
| 11:1435 | `` at the main base only once the Phase 2 TNT breach exists `` | at the main base at once (`no_mercy.md` NM11) | NM11; D1 | done |
| 11:1436 | `` the full ring left to `DefenceCheck` (`trapper.md` 3.2) `` | a full ring allowed at once (`no_mercy.md` NM11) | NM11; D1 | done |
| 11:1442-1443 | `` at the main base each only together with its counter (2.2; section 13). `` | at the main base at once (2.2; `no_mercy.md` NM11). | NM11; D1 | done |
| 13:1597-1599 | `` * **What the defence answer leaves open** `` | before the item add: "* **Closed on 2026-12-10.** The owner's answers to `no_mercy.md` end the main-base pairing (NM11), allow every attack-side tactic (NM14) and TNT under a plate or a wire where a bait may stand (NM15). Readings 1 to 3 below are left as written as the record of 2026-12-02 and 2026-12-03; where they say a main-base item waits for its counter, NM11 ends the wait." | NM11, NM14, NM15; D1, D2, D4 | done |
| 13:1647-1653 | `` What follows for the counters: those available are the TNT breach (Phase 2) and shears on tripwires `` | replace the paragraph with: "What follows for the raiders' answers: none is a gate since 2026-12-10 (`no_mercy.md` NM11). The TNT breach, shears on tripwires, the pickaxe breach, boots, water buckets, ladders and pearls over a wall are attack-side work in the lead's order (NM14, `no_mercy.md` 6)." | NM11, NM14; D1, D2 | done |
| 13:1659 | `` Earliest at a main base `` | Lands with | NM11; D1 | done |

#### `docs/design/vanilla_coverage.md` (52 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| status:7 | `` The owner answered its six questions on 2026-12-02 (section 6) `` | before this sentence add: "Since 2026-12-10 the owner's answers to `no_mercy.md` end the hard defence (section 0, rule 5; `no_mercy.md` NM11 to NM15)." | NM11 to NM15; D1 to D4 | done |
| 0, rule 5:72 | `` 5. **A hard defence, no defence tuning** (owner, 2026-11-25). `` | 5. **No defence tuning; the hard defence ended** (owner, 2026-11-25 and 2026-12-10). | NM11; D1 | done |
| 0, rule 5:76-77 | `` The plan reads "together with" as a counter landing in the same wave or already there, each pairing checked in a campaign. `` | Since 2026-12-10 they and every other (D) row the designs allow land at the main base at once, built with what the faction has (`no_mercy.md` NM11). | NM11; D1 | done |
| 0, rule 5:78-79 | `` keeps its wave as its place, and its defence use stays the owner's pick. `` | keeps its wave as its place; whether answer 1 covers its defence use is `no_mercy.md` LC33. | LC33 | done |
| 0, rule 5:83-84 | `` These stay the owner's picks, except the defence side the owner has allowed, under the (D) rule above. `` | These are allowed since 2026-12-10, attack and defence side alike, in the order `no_mercy.md` 6 sets (NM14). | NM14; D2 | done |
| 0, rule 5:90-91 | `` TNT under a plate or a wire stays out everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled). `` | TNT under a plate or a wire is in where a bait may stand (`trapper.md` TX3, since 2026-12-10, `no_mercy.md` NM15). | NM15; D4 | done |
| 0, rule 5:91-93 | `` Every attack-side tactic stays the owner's pick, and so do ender pearls thrown over a wall `` | replace from "Every attack-side" to "over a wall." with: "Every attack-side tactic is allowed since 2026-12-10, ender pearls thrown over a wall included (`no_mercy.md` NM14)." | NM14; D2 | done |
| 2:181-182 | `` the six things Q4's answer named are allowed at outposts and towers now, and at the main base only together with an attack tool that counters each one; the rest stay the owner's pick (section 0, rule 5); `` | allowed everywhere at once since 2026-12-10 (section 0, rule 5); the rows Q4's answer did not name are `no_mercy.md` LC33; | NM11, LC33; D1 | done |
| 2:183-185 | `` (T): a `breaching.md` 13 tactic, the owner's pick, except the defence side the owner allowed `` | "(T): a `breaching.md` 13 tactic, allowed since 2026-12-10, attack and defence side alike (`no_mercy.md` NM14; section 0, rule 5; 3.7)." | NM14; D2 | done |
| 2.3 X9:236 | `` at a main base only within 3 of a gate `` | strike the clause | NM8 | done |
| 2.3 X9:236 | `` A raider's pour stays the owner's pi `` | A raider's pour is allowed since 2026-12-10 (`no_mercy.md` NM14) | NM14; D2 | done |
| 2.3 X11:238 | `` with the TNT breach as the main-base counter `` | at a main base at once (`no_mercy.md` NM11); the TNT breach answers it | NM11; D1 | done |
| 2.3 X11:238 | `` TNT cannons stay the owner's pick. `` | TNT cannons are allowed since 2026-12-10 (`no_mercy.md` NM14). | NM14; D2 | done |
| 2.4 S3:247 | `` a `breaching.md` 13 tactic, still the owner's pick, not settled by Q1. `` | a `breaching.md` 13 tactic, allowed since 2026-12-10 (`no_mercy.md` NM14). | NM14; D2 | done |
| 2.4 S3:247 | `` Wave 3D is the earliest wave 3.7 gives pearls over a wall, once the owner picks it `` | Wave 3D is the earliest wave 3.7 gives pearls over a wall | NM14; D2 | done |
| 2.9 R1:339 | `` breaching (2B), its counter, keeps raids possible `` | breaching (2B) answers it | NM11; D1 | done |
| 2.9 R10:348 | `` at a main base with the TNT breach as its counter `` | at a main base at once (`no_mercy.md` NM11); the TNT breach answers it | NM11; D1 | done |
| 2.10 U8:365 | `` its defence use stays the owner's pick `` | whether answer 1 covers its defence use is `no_mercy.md` LC33 | LC33 | done |
| 2.10 U11:368 | `` at a main base a faced gate with the TNT breach as its counter, a full ring only once the pickaxe breach exists (`trapper.md` TP8) `` | at a main base at once, a full ring included (`no_mercy.md` NM11); the TNT breach and the pickaxe breach (`trapper.md` TP8, brought forward) answer them | NM11, NM12; D1, D2 | done |
| 2.15 M13:479 | `` Q4's answer did not name them, so that use stays the owner's pick (section 0, rule 5). `` | Q4's answer did not name them; whether answer 1 covers that use is `no_mercy.md` LC33. | LC33 | done |
| 3.3, 3A row:782 | `` X11's TNT cannons stay the owner's pick (3.7) `` | X11's TNT cannons allowed since 2026-12-10 (`no_mercy.md` NM14) | NM14; D2 | done |
| 3.3, 3A row:782 | `` at a main base, an attack tool that counters each one, landing with it or already there (the plan reading of "together with"; `trapper.md` 3.6 lists each counter), checked in a campaign `` | at a main base too, at once since 2026-12-10 (`no_mercy.md` NM11), checked in a campaign | NM11; D1 | done |
| 3.3, 3A:796-797 | `` at a main base each only together with an attack tool that counters it (one landing in the same wave or already there, the plan reading; `trapper.md` 3.6) `` | at a main base at once since 2026-12-10 (`no_mercy.md` NM11) | NM11; D1 | done |
| 3.3, 3B:801 | `` their defence use is the owner's pick (section 0, rule 5). `` | their defence use is `no_mercy.md` LC33. | LC33 | done |
| 3.3, 3D:803 | `` S3's pearls (over a wall only once the owner picks it) `` | S3's pearls (over a wall too, `no_mercy.md` NM14) | NM14; D2 | done |
| 3.3, 3E:810 | `` its magma floor is the owner's pick); X8 once the owner picks it. `` | its magma floor `no_mercy.md` LC33); X8 (allowed since 2026-12-10, NM14). | NM14, LC33; D2 | done |
| 3.7:855-856 | `` None is planned until the owner picks it (`breaching.md` 13), except the defence side the owner has allowed under the (D) rule of section 0, rule 5. `` | Every one is allowed since 2026-12-10 (`no_mercy.md` NM14) and planned in the order of `no_mercy.md` 6 (NM-T13), which follows the earliest waves below. | NM14; D2 | done |
| 3.7:861 | `` At a main base each still lands only together with its counter (`trapper.md` 3.6). `` | At a main base each lands at once since 2026-12-10 (`no_mercy.md` NM11). | NM11; D1 | done |
| 3.7:861-863 | `` TNT under a plate or a wire stays out everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled). `` | TNT under a plate or a wire is in where a bait may stand (`trapper.md` TX3, `no_mercy.md` NM15). | NM15; D4 | done |
| 3.7:864-866 | `` The rest stay on the owner's list, every attack-side tactic and ender pearls thrown over a wall included; this table only gives each one's prerequisite and the earliest wave it fits. `` | This table gives each one's prerequisite and the earliest wave it fits. | NM14; D2 | done |
| 3.7 table:873 | `` at a main base only within 3 of a gate, with the TNT breach and raiders' water buckets as counters `` | raiders' water buckets answer them (TP7); the gate-only rule is struck (`no_mercy.md` NM8) | NM8 | done |
| 3.7 table:873 | `` lava walls: no design yet (lead default: the same rule, with its own counter); a raider's pour still the owner's pick `` | lava walls: no design yet; a raider's pour allowed since 2026-12-10 (NM14) | NM11, NM14; D1, D2 | done |
| 3.7 table:876 | `` at a main base with fighters who cut webs (TP5) `` | fighters cut webs (TP5) | NM11; D1 | done |
| 3.7 table:877 | `` at a main base with raiders who cut a known wire (T8, TP3) `` | raiders cut a known wire (T8, TP3) | NM11; D1 | done |
| 3.7 table:878 | `` at a main base with raiders' leather boots (TP5) `` | raiders' leather boots answer it (TP5) | NM11; D1 | done |
| 3.7 table:879 | `` TNT under a plate or a wire is out everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled); the one TNT use at home is the trapper's bait `` | TNT under a plate or a wire is in where a bait may stand (`trapper.md` TX3, `no_mercy.md` NM15); the TNT uses at home are the trapper's bait and that mine | NM15; D4 | done |
| 3.7 table:880 | `` at a main base once raiders' water buckets land `` | at a main base too (`no_mercy.md` NM8, NM11) | NM8, NM11; D1 | done |
| 3.7 table:881 | `` at a main base a faced gate with the TNT breach as its counter, a full ring with the pickaxe breach (`trapper.md` TP8) `` | at a main base at once; the TNT breach and the pickaxe breach (`trapper.md` TP8, brought forward) answer them | NM11, NM12; D1, D2 | done |
| 3.7 table:882 | `` at a main base with the TNT breach (2B) `` | at a main base at once; the TNT breach (2B) answers it | NM11; D1 | done |
| 3.7 table:886 | `` a raider's throw over a wall is still the owner's pick `` | a raider's throw over a wall allowed since 2026-12-10 | NM14; D2 | done |
| 4.4:1031-1032 | `` - **The hard defence is unchanged.** These are new counts, not new weights on the old ones. Any row marked (D) follows the owner's answer to Q4 (section 0, rule 5): at the main base only together with the attack tool that counters it. `` | - **No new weights.** These are new counts, not new weights on the old ones. A (D) row lands at the main base at once since 2026-12-10 (section 0, rule 5). | NM11; D1 | done |
| 5.1:1130 | `` dropped once structure raids start (Q5: yes, owner 2026-12-02) \| 3D `` | dropped with `no_mercy.md` NM-T3 (LC2), before the date of Q5's answer, as the owner was told \\| the no-mercy round | LC2 | done |
| 5.2:1163 | `` A raider's throw over a wall is still a (T) tactic, the owner's pick (3.7) `` | A raider's throw over a wall is a (T) tactic, allowed since 2026-12-10 (3.7) | NM14; D2 | done |
| 5.2:1168 | `` dogs and cats not named, the owner's pick; `` | dogs and cats not named, `no_mercy.md` LC33; | LC33 | done |
| 5.2:1168 | `` At a main base only together with an attack tool that counters each one `` | replace from "At a main base only together" to "no working counter." with: "At a main base at once since 2026-12-10 (`no_mercy.md` NM11); the raiders' answers (the TNT breach, shears, boots, water buckets, the pickaxe breach, ladders and pearls over a wall) come in the lead's order (NM14)." | NM8, NM11, NM14; D1, D2 | done |
| 5.2:1176 | `` at a main base only within 3 of a gate, with the TNT breach and raiders' water buckets as counters (`trapper.md` 3.2, 3.4) `` | with raiders' water buckets as their answer (`trapper.md` 3.4; the gate-only rule struck, `no_mercy.md` NM8) | NM8 | done |
| 5.2:1176 | `` Fire on wooden buildings, a raider's lava and TNT carts stay the owner's picks `` | Fire on wooden buildings, a raider's lava and TNT carts are allowed since 2026-12-10 (`no_mercy.md` NM14) | NM14; D2 | done |
| 5.3:1181-1182 | `` and the owner keeps the hard defence for now ("as more tools and hero presence are introduced things will change"). So the plan keeps this order: `` | and the owner ended the hard defence on 2026-12-10 (`no_mercy.md` NM11 to NM15). The plan keeps this order: | NM11; D1 | done |
| 5.3:1188-1191 | `` at a main base each only together with an attack tool that counters it (landing with it or already there, the plan reading), checked in a campaign. `` | replace from "at a main base each only together" to "(`strategic_buildings.md` 13, reading 1, the owner's decision of 2026-12-02: "1 default")." with: "at a main base at once since 2026-12-10, checked in a campaign; attack-side tools come in the lead's order (`no_mercy.md` NM-T13)." | NM11, NM14; D1, D2 | done |
| 6.1:1451 | `` Each stays the owner's pick, except the defence side the owner allowed: `` | Each is allowed since 2026-12-10 (`no_mercy.md` NM14), the defence side as before: | NM14; D2 | done |
| 6.1:1451 | `` TNT under a plate or a wire is out (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled). The attack side and ender pearls over a wall stay the owner's pick; `` | TNT under a plate or a wire is in where a bait may stand (`trapper.md` TX3, NM15). The attack side and ender pearls over a wall are allowed (NM14); | NM14, NM15; D2, D4 | done |
| 6.1:1470 | `` at a main-base gate only together with its counter (changed by Q4's answer, 2026-12-02) `` | at a main-base gate at once (changed by Q4's answer, 2026-12-02, and by the owner's answers of 2026-12-10, `no_mercy.md` NM11) | NM11; D1 | done |

#### `docs/design/breaching.md` (16 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| status:11-12 | `` Updated 2026-12-03 for the owner's answer to `trapper.md` 11 (13's third note). `` | after it add: "Updated 2026-12-10 for the owner's answers to `no_mercy.md` (13's fourth note; 6.5's plate mine; 7's answers 4 and 5)." | NM11, NM14, NM15; D1, D2, D4 | done |
| 6.3:220 | `` Hand-breaking rules are unchanged: a raider still never breaks a planned block by hand (`Reach.mayBreak`). `` | Since 2026-12-10 a raider may also break an enemy's planned block by hand at player speed (`Reach.mayBreak`, `no_mercy.md` NM12), so a breach can be widened by hand. | NM12; D2 | done |
| 6.5:238-239 | `` The one use of TNT at home is the trapper's **bait** `` | "The uses of TNT at home are the trapper's **bait** and, since 2026-12-10, its plate or wire mine (`trapper.md` TX3, `no_mercy.md` NM15)"; and at :242 "and fired only by whoever opens the chest" becomes "the bait fired only by whoever opens the chest, the mine by whoever steps on its plate or wire" | NM15; D4 | done |
| 7:268-269 | `` at the main base only together with its counter: 13's note). `` | at the main base at once since 2026-12-10: 13's fourth note). | NM11; D1 | done |
| 7:274-276 | `` At a main base a pour post stands only within 3 of a gate, so the breach keeps a dry wall cell farther along (6.2: at least 6 from a gate, no fluid within 2) and is its counter; raiders' water buckets are the other (PROPOSED). `` | Raiders' water buckets answer it (PROPOSED, `trapper.md` TP7); the gate-only rule is struck (`no_mercy.md` NM8). | NM8 | done |
| 7:279 | `` the gate-only rule and the numbers are PROPOSED. `` | the numbers are PROPOSED. | NM8 | done |
| 13:460-461 | `` Each line is a proposal for the owner to pick from; none is planned work until the owner chooses it. `` | Each line was a proposal for the owner to pick from; since 2026-12-10 every line is allowed, attack side included, and is planned work in the order `no_mercy.md` 6 sets (NM-T13; the fourth note). | NM14; D2 | done |
| 13:469 | `` The raiders' side is still the owner's pick.* `` | The raiders' side is allowed since 2026-12-10 (fourth note).* | NM14; D2 | done |
| 13:486-488 | `` Buried TNT: out everywhere (`trapper.md` TX3, lead default, shown to the owner on 2026-12-03 and not overruled; third note); the trapper's bait (6.5) takes its place.* `` | Buried TNT under a plate or a wire: in since 2026-12-10 where a bait may stand (`trapper.md` TX3; fourth note).* | NM15; D4 | done |
| 13:494 | `` a main base with their counters.* `` | a main base at once since 2026-12-10 (fourth note).* | NM11; D1 | done |
| 13:497 | `` with the TNT breach as the main-base counter.* `` | at a main base at once since 2026-12-10 (fourth note); the TNT breach answers it.* | NM11; D1 | done |
| 13:501 | `` *Still the owner's pick: the owner's yes to pearls of 2026-12-02 covers the item and travel, not this.* `` | *Allowed since 2026-12-10 (fourth note), with a player's costs (`vanilla_coverage.md` S3).* | NM14; D2 | done |
| 13:513 | `` *Still the owner's pick.* `` | *Allowed since 2026-12-10 (fourth note).* | NM14; D2 | done |
| 13:518-519 | `` so heroes would need an answer before NPCs use it `` | every NPC and hero put in a boat leaves it at once, as a player does (`vanilla_coverage.md` V7, an equal-treatment port, not a wait) | NM14; D2 | done |
| 13:593 | `` The first and second notes are left as written. `` | after the third note add "**Fourth note of 2026-12-10: the owner's answers to `no_mercy.md`.**" with the owner's words verbatim ("1 they can still build the defenses  and traps with what they have, and the attackers may use any tool to invade the base / 2 no attack without knowledge / 3 yes") and what they allow here: every defence line at a main base at once (NM11); every attack-side line, the lead choosing the order (NM14, `no_mercy.md` 6); buried TNT under a plate or a wire where a bait may stand (NM15). The first three notes are left as written. | NM11, NM14, NM15; D1, D2, D4 | done |
| 15:642 | `` *raids are not made too easy* `` | strike the motive; the rest of the paragraph stays | LC18 | done |

#### `docs/design/lair_energy.md` (19 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| header:11-12 | `` grows with a building (section 3.4). `` | after it add: "Since 2026-12-10 (`no_mercy.md` NM2, NM13, LC2) a lair's first raid comes at its first sensing, it buys spiders and creepers beside zombies and skeletons, and its undead deal full damage to NPCs." | NM2, NM13, LC2; D3 | done |
| 0, item 7:47 | `` so the first raid comes when it does today `` | so the first raid comes at the first sensing (`no_mercy.md` NM2) | NM2 | done |
| 0, item 7:50-51 | `` Lairs buy only zombies and skeletons, the kinds walls stop today, so the settlements' hard defence is unchanged. `` | Since 2026-12-10 lairs buy spiders and creepers too (`no_mercy.md` NM13: the owner ended the hard defence). | NM13; D3 | done |
| 0:58-61 | `` and **spiders and creepers** for sale: they climb or blast walls, and the owner keeps the hard defence for now `` | replace from "and **spiders and creepers** for sale" to "answers to breaches." with: "and monsters that build. Spiders and creepers, left out at first for the hard defence, are in since 2026-12-10 (`no_mercy.md` NM13; 3.1, 3.3)." | NM13; D3 | done, joined to 3.2.7's own "monsters that build" |
| 1:71 | `` every 30000 ticks (`lairRaidIntervalTicks`) from its building `` | every 30000 ticks (`lairRaidIntervalTicks`), the first at its first sensing (the build stamp set back one interval, `no_mercy.md` NM2) | NM2 | reverted (8.6): a code-fact table; the row now ends "(changes with NM-T3: `no_mercy.md` NM2)" |
| 1:73 | `` zombies and skeletons deal half damage to NPCs (spec 14); spiders full `` | full damage to NPCs and players alike (`no_mercy.md` LC2) | LC2 | reverted (8.6): a code-fact table; the row now ends "(changes with NM-T3: `no_mercy.md` LC2)" |
| 3.1:144 | `` ranged, the lair's better defender `` | keep the row; after it add: spider, **16** (PROPOSED), climbs walls, a skeleton's price; creeper, **24** (PROPOSED), blasts walls and dies in its blast, two zombies' price (`no_mercy.md` NM13) | NM13; D3 | done |
| 3.2.4:297-299 | `` **Fighters** never break a planned block to reach a target `` | "**Fighters** of a hostile faction break a planned block at player speed since 2026-12-10 (`no_mercy.md` NM12), and every faction is hostile to the Hollow; the "base's ground" branch is `no_mercy.md` LC29. Unplanned blocks inside the hall stay breakable to anyone." | NM12, LC29; D2 | done |
| 3.2.4:305-308 | `` **So, of the NPCs, only explosions break the Hollow's buildings** `` | replace the item's first sentence and its "That is exactly how ... at once." with: "**Explosions and enemy fighters break the Hollow's buildings** (enemy fighters at player speed since 2026-12-10, `no_mercy.md` NM12), as they do a settlement's planned walls." | NM12; D2 | done |
| 3.2.7:357 | `` Spiders (climb walls, full damage to NPCs) and creepers (blast walls) for sale `` | strike the row | NM13; D3 | done |
| 3.3:368-370 | `` The targets are **7 zombies : 5 skeletons**: today's 60/40 rounded to a full lair of 12. `` | The targets are **5 zombies : 3 skeletons : 2 spiders : 2 creepers** of a full lair of 12 (PROPOSED, `no_mercy.md` NM13). | NM13; D3 | done |
| 4.4:491 | `` so those left at home keep the same share of zombies and skeletons. `` | so those left at home keep the same share of each kind (four since 2026-12-10, `no_mercy.md` NM13). | NM13; D3 | done |
| 5.3:604 | `` The first raid comes when it does today `` | The first raid comes at the first sensing (`no_mercy.md` NM2) | NM2 | done |
| 5.3:605-606 | `` Monster kinds are unchanged, so walls keep the Hollow out as before (it razed no settlement live). `` | Since 2026-12-10 spiders and creepers take raids over and through walls (`no_mercy.md` NM13); the live check measures it. | NM13; D3 | done |
| 6.6:672-673 | `` The leftover asymmetry is older than this design and unchanged: zombies and skeletons deal half damage to NPCs, not to players (spec 14). `` | The leftover asymmetry ended on 2026-12-10: undead deal full damage to NPCs and players alike (`no_mercy.md` LC2). | LC2 | done |
| 6.10:718-719 | `` The hard defence is untouched: lairs buy only the zombies and skeletons that walls stop today (no spiders or creepers, 3.2.7). `` | The hard defence ended on 2026-12-10: a lair buys any kind its energy pays for, spiders and creepers included (`no_mercy.md` NM13). | NM13; D3 | done |
| 7.4:859 | `` no NPC breaks one except by an explosion `` | no NPC breaks one except by an explosion or, since 2026-12-10, an enemy fighter's hand at player speed (`no_mercy.md` NM12) | NM12; D2 | done |
| 7.4:861 | `` 7. **settlements razed by the Hollow: 0** (today 0): lairs buy only zombies and skeletons; `` | 7. **settlements razed by the Hollow**: reported, not a pass mark, since lairs buy spiders and creepers too (`no_mercy.md` NM13, NM-T9); | NM13; D3 | done |
| 9.1:1130-1131 | `` break only what `Reach.mayBreak` allows: never a planned block, never the hall's floor or the rock under it once the lair has a plan. `` | break only what `Reach.mayBreak` allows: an enemy's planned block at player speed since 2026-12-10 (`no_mercy.md` NM12); the hall's floor and the rock under it once the lair has a plan as `no_mercy.md` LC29 settles. | NM12, LC29; D2 | done |

#### `docs/design/recon.md` (3 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 2.1:125-126 | `` (the first war's gate, `data.startedAt + interval`, before any raid) `` | (`data.startedAt` before any raid: the first war's gate is gone, `no_mercy.md` NM1) | NM1 | done |
| 2.1:129-130 | `` inside the interval and past the first war's gate, so never before the faction's first raid `` | inside the interval, so never before the faction's first raid (its first-war clause went with `no_mercy.md` NM1) | NM1 | done |
| 17:1931 | `` the first war's gate ends the interval too `` | keep; append "(history: the first war's gate went on 2026-12-10, `no_mercy.md` NM1)" | NM1 | done |

#### `docs/design/arrows.md` (4 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| header:14-15 | `` The war balance stays as the owner left it ("keep a hard defence for now"). `` | The war balance stays as the owner left it ("keep a hard defence for now"), until the owner ended the hard defence on 2026-12-10 (`no_mercy.md`). | NM11; D1 | done |
| 6.5:527 | `` ### 6.5 The hard defence `` | ### 6.5 The hard defence (ended 2026-12-10) | NM11; D1 | done |
| 6.5:534 | `` The owner keeps the hard defence for now, so no counterweight is proposed. `` | No counterweight for the arrows is proposed; the owner ended the hard defence on 2026-12-10, and `no_mercy.md` NM-T9 measures the war. | NM11; D1 | done |
| 9.4:822 | `` no pass mark, since the hard defence stays `` | no pass mark (the war balance is `no_mercy.md` NM-T9's to measure) | NM11; D1 | done |

#### `docs/design/README.md` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| index:62 | `` "All the latest questions : default": each takes its default), its critique section 12. `` | after this item add: "- `no_mercy.md`: the audit of the owner's no-mercy rule (HANDOFF item 24, 2026-12-10), docs only: NM1 to NM15 go (NM11 to NM15 by the owner's answers of the same day: the hard defence ends), LC1 to LC35 the lead's calls, NM-T1 to NM-T13 the build tasks." | this doc | no: outside this step's files |

#### `docs/ROADMAP.md` (16 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| dated list:66 | `` `docs/HANDOFF.md` section 2, item 19). `` | after this item add: "- The answers of 2026-12-10 (`docs/HANDOFF.md` item 24): no mercy mechanics; the hard defence ends (defences and traps at the main base at once, raiders may break an enemy's walls at player speed, every attack-side tactic allowed in the lead's order, lairs buy any kind); no attack without a scout's knowledge; leaders keep weighing their chances (`docs/design/no_mercy.md`)." | NM11 to NM15; D1 to D6 | done |
| Phase 2, TNT expert:92 | `` buried TNT under a plate or a wire out everywhere (lead default, shown to the owner on 2026-12-03 and not overruled) `` | buried TNT under a plate or a wire allowed where a bait may stand since 2026-12-10 (`no_mercy.md` NM15) | NM15; D4 | done |
| Phase 2, TNT expert:92 | `` Every attack-side tactic stays a proposal, ender pearls over a wall included `` | Every attack-side tactic is allowed since 2026-12-10, ender pearls over a wall included, the lead setting the order (`no_mercy.md` NM14, NM-T13) | NM14; D2 | done |
| Phase 3, strategic buildings:100 | `` The plan reads "together with" as a counter landing in the same wave or already there, checked in a campaign; `` | Since 2026-12-10 they land at the main base at once (`no_mercy.md` NM11); | NM11; D1 | done |
| Phase 3, strategic buildings:100 | `` buried TNT under a plate or a wire out, a lead default shown to the owner on 2026-12-03 and not overruled `` | buried TNT under a plate or a wire where a bait may stand, since 2026-12-10 (`no_mercy.md` NM15) | NM15; D4 | done |
| Phase 3, strategic buildings:100 | `` at a main base each with its counter. `` | at a main base at once (`no_mercy.md` NM11). | NM11; D1 | done |
| Phase 3, outposts:101 | `` at the main base only together with an attack tool that counters them (ladders over a wall, the counter named so far, are still the owner's pick: `strategic_buildings.md` 13) `` | at the main base at once since 2026-12-10 (`no_mercy.md` NM11) | NM11; D1 | done |
| Phase 3, outposts:101 | `` ; a main-base wall walk still needs a settled counter `` | strike | NM11; D1 | done |
| Phase 3, trapper:102 | `` TNT under a plate or a wire is out everywhere (TX3, lead default, shown to the owner on 2026-12-03 and not overruled). `` | TNT under a plate or a wire only where a bait may stand (TX3, since 2026-12-10, `no_mercy.md` NM15). | NM15; D4 | done |
| Phase 3, trapper:102 | `` at the main base each lands only together with its counter (`trapper.md` 3.6), and a combination check refuses a defence that would leave raiders no working counter. `` | at the main base too, at once since 2026-12-10 (`no_mercy.md` NM8, NM11). | NM8, NM11; D1 | done |
| Phase 3, trapper:102 | `` TP8 (the pickaxe breach for obsidian rings) in wave 3E `` | TP8 (the pickaxe breach) brought forward to the no-mercy round (`no_mercy.md` NM-T11) | NM12; D2 | done |
| Phase 3, animals:106 | `` so that use stays the owner's pick `` | so whether answer 1 covers that use is `no_mercy.md` LC33 | LC33 | done |
| Phase 3, boss raids:113 | `` summoned well away from any base `` | summoned well away from its own base | LC25 | done |
| Phase 3, boss raids:113 | `` end crystals and beds as bombs stay the owner's pick (`breaching.md` 13) `` | end crystals and beds as bombs allowed where they work, since 2026-12-10 (`no_mercy.md` NM14) | NM14; D2 | done |
| Phase 3, no mercy:114 | `` NM1 to NM10 go: `` | NM1 to NM15 go (NM11 to NM15 by the owner's answers of 2026-12-10: the hard defence ends): | NM11 to NM15 | done |
| Phase 3, no mercy:114 | `` the owner was asked LC1, LC3 and LC14 to LC18 on 2026-12-10, their defaults standing until answered `` | the owner answered LC1, LC3 and LC14 to LC18 on 2026-12-10 (HANDOFF item 24): the hard defence ends, no attack without a scout's knowledge, leaders keep weighing their chances; tasks NM-T10 to NM-T13 added | D1 to D6 | done |

#### `docs/heroes-v2/MOBILITY_AND_WORK.md` (15 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 1.6:232 | `` , but comes back within 4 s (rule 5.1.15) `` | strike | NM7 | done |
| 1.8:264 | `` but comes back within 4 s (rule 5.1.15) `` | (rule 5.1.15) | NM7 | done |
| 1.12:316-317 | `` while fighting, a swimmer more than 3 blocks under water for 4 s counts as unreachable and surfaces (5.1.9); escaping, deep water is a refuge (7.7). `` | a swimmer may stay under water in a fight as its own breath allows (5.1.9); escaping, deep water is a refuge (7.7). | NM7 | done |
| 1.13:329-330 | `` While fighting it never stands on lava or fire for more than 2 s (no enemy can follow, so that counts as unreachable: 5.1.9); `` | strike | NM7 | done |
| 5.1, rule 6:705-707 | `` 6. **Reach**: while fighting, at most 4 s per take-off where no engaged enemy can hit it in melee `` | "6. **Reach**: struck on 2026-12-10 (`no_mercy.md` NM7); the air budget (rule 4) and the light moves per take-off (rule 5) bound a flyer." (the audit's cite :701-703 corrected to :705-707) | NM7 | done |
| 5.1, rule 9:711-712 | `` count as unreachable after 4 s and 2 s; the hero comes back (rule 15). `` | are places it may use as its own mobility allows (rule 15). (the audit's cite :709-711 corrected to :711-712) | NM7 | done |
| 5.1, rule 15:730-732 | `` but it spends at most 4 s at a time there (PROPOSED) unless it is winding up a telegraphed move; then it comes back toward its enemies. `` | strike | NM7 | done |
| 5.1, rule 15:733-735 | `` This is what keeps a 3.5-block leaper or a 16-block climber from kiting a swordsman forever `` | strike from "This is what keeps" to "is not out of reach." | NM7 | done |
| 5.2:807-808 | `` a raider with honour 60 or more does not chase a home hero that escapes, §5.4.) `` | strike (the parenthesis ends "(No hero yields.)") | NM5 | done |
| 7.2:909 | `` and comes back within 4 s from ground no engaged enemy can reach (5.1.15) `` | strike | NM7 | done |
| 7.5:948-949 | `` land or dive (60%, cooldown 8 s), so a drawn bow is a real threat. `` | land (60%, cooldown 8 s), the hero's cover from arrows (`no_mercy.md` LC19). | LC19 | done |
| 7.5:951 | `` , and comes back within 4 s from one no engaged enemy can reach: 5.1.15 `` | strike | NM7 | done |
| 15.2:1397 | `` and he comes back within 4 s from ground his enemies cannot reach `` | strike | NM7 | done |
| 17.1:1565 | `` the fight-reach clock of 5.1.15 (a link that leaves every engaged enemy behind starts it, for a player and for an NPC soldier alike, and the hero is back within 4 s) and no clock while escaping; `` | strike | NM7 | done |
| 19.1:1738-1739 | `` (a hero may take any position but comes back within 4 s) `` | (a hero may take any position; the come-back went on 2026-12-10, `no_mercy.md` NM7) | NM7 | done |

#### `docs/heroes-v2/BOSS_HEROES.md` (13 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 4.5:800-801 | `` and the doorway and tunnel answers of `HEROES_V2.md` 6.16 and of her own sheet would be gone. `` | strike the clause (the sentence ends at "6.18's decals).") | LC23 | done |
| 4.5:808 | `` They never break a faction's planned walls: the first design's 2x3 breach by hand is gone. `` | Since 2026-12-10 they break an enemy's planned walls as any raider's tool does, under `Reach`'s may-break rule (`no_mercy.md` NM12), never her own side's. | NM12; D2 | done |
| 4.6:847 | `` at most 4 s out of every enemy's reach. `` | strike | NM7 | done |
| 5.3:1207 | `` never renewed before the receiver lands, so it lifts about 2.5 blocks and nobody falls far: a kit choice that stays; `` | renewed as vanilla renews it, so a receiver kept in the zone stays up and may fall; | NM10 | done |
| 5.6:1353 | `` at most 4 s out of every enemy's reach unless winding up a telegraphed move. `` | strike | NM7 | done |
| 5.6:1359-1362 | `` target that her engaged enemies can reach or strike (its top at most 1 block above ground an engaged enemy stands on `` | replace from "that her engaged enemies can reach or strike" to "no higher than its own height)" with: "whose top is at most 1 block above ground an engaged enemy stands on or can walk to beside it (a step, a low wall, a rock, a stair top), so a sword reaches her there, a soldier's included: the perch's own height, a property of her kit (`no_mercy.md` NM7, LC12)"; `PerchSpotTest` (9.1:1817-1818) stays | NM7, LC12 | done |
| 5.6:1366 | `` and the reach rule holds (a perch is always within her enemies' reach). `` | (the perch's height is this design's choice; the reach rule went on 2026-12-10, `no_mercy.md` NM7). | NM7 | done |
| 5.8:1419 | `` so she lets a hero that escapes her go. `` | strike (honour no longer lets an escaping hero go: `no_mercy.md` NM5) | NM5 | done |
| 6.3:1685-1687 | `` - **Never unreachable**: neither hero is projectile-immune and out of melee reach at once. `` | "- **The armoured Wither fights close**: its own design, as vanilla's powered Wither comes down to its target's height (`WitherBoss.java:161`); the perched dragon's perch follows 5.6." | LC12 | done |
| 6.4:1702 | `` air budget, reach clock, perch within reach, air poise `` | air budget, air poise | NM7, LC12 | done |
| 6.4:1704 | `` her hands never break a faction's planned walls (4.5) `` | her hands never break her own side's planned walls (4.5) | NM12; D2 | done |
| 9.1:1821 | `` a projectile-immune state never with an aerial window; `` | strike (the lint goes: `no_mercy.md` LC12) | LC12 | done |
| 12:1968-1972 | `` Two places let a hero be safe from arrows and out of a soldier's reach at once `` | keep (review record); append to the paragraph "(2026-12-10: the reach rule went, `no_mercy.md` NM7; the perch keeps its height by design.)" | NM7 | done, after the perch sentence it records |

#### `docs/heroes/HERO_FORMAT.md` (3 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 13.4:630 | `` so multi-hit abilities cannot juggle anyone into fall damage. `` | as vanilla's knockback keeps an airborne receiver's vertical speed (`LivingEntity.knockback`). | LC13 | done |
| 20:889-891 | `` plus "follow the hero" (leash 16 blocks). `` | plus its own and its hero's last attacker within 10 s, a factionless player included (`no_mercy.md` NM6), plus "follow the hero" (leash 16 blocks). | NM6 | done |
| B.1:2318 | `` not renewed until the receiver has landed, so zones and multi-hits cannot lift anyone into fall damage `` | renewed as vanilla renews an effect of the same level, so a zone can keep a receiver up and let it fall | NM10 | done |

#### `docs/heroes-v2/SLICE_PLAN.md` (3 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 3.3:281-282 | `` (an honourable fighter: she lets a hero that runs from her go, and as a leader she spares a faction that has just lost a base) `` | (an honourable fighter) | NM3, NM5 | no: outside this step's files |
| 3.5:402-403 | `` With honour 90 he does not chase or strike a hero that runs from him. `` | strike | NM5 | no: outside this step's files |
| 3.7:521-522 | `` With honour 90 she does not chase or strike a hero that runs. `` | strike | NM5 | no: outside this step's files |

#### `docs/heroes-v2/ARTIFACTS.md` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 0:83 | `` touches the boss rules that make a fight fair `` | touches the boss rules that bound a hero's own kit | LC4 | done |

#### `docs/heroes-v2/kits/benika_akagane.txt` (4 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| fight:219 | `` with honour 60 or more she lets it go and takes another target. `` | she chases it as far as her leash and legs allow. | NM5 | no: outside this step's files |
| leading:391-392 | `` Mercy rule (honour 70 or more): she spares a faction that lost a base in the last in-game day. `` | strike | NM3 | no: outside this step's files |
| personality:403-404 | `` : she lets a hero that runs from her go, and as a leader she spares a faction that has just lost a base. `` | "." (the sentence ends at "an honourable fighter.") | NM3, NM5 | no: outside this step's files |
| personality:407-408 | `` ; with honour 60 or more she lets a hero that runs from her go. `` | "." | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/hinae_shirasuzu.txt` (3 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| fight:223 | `` with honour 60 or more she lets it go and takes another target. `` | she chases it as far as her leash and legs allow. | NM5 | no: outside this step's files |
| leading:378-379 | `` Mercy rule (honour 70 or more): she spares a faction that lost a base in the last in-game day. `` | strike | NM3 | no: outside this step's files |
| personality:395-396 | `` , and lets a hero that runs from her go (honour 60 or more). `` | "." | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/ilsabet_frostmere.txt` (3 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| fight:223-224 | `` with honour 90 she does not chase or strike it; she lets it go and takes another target. `` | she chases it as far as her leash and legs allow. | NM5 | no: outside this step's files |
| leading:385-386 | `` Mercy rule (honour 70 or more): she spares a faction that lost a base in the last in-game day. `` | strike | NM3 | no: outside this step's files |
| personality:402-403 | `` , and with honour 60 or more she never strikes a foe who runs: she lets a fleeing hero go. `` | "." | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/kagenori_tsurumine.txt` (4 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| fight:234-235 | `` with honour 90 he does not chase or strike it; he lets it go and takes another target. `` | he chases it as far as his leash and legs allow. | NM5 | no: outside this step's files |
| leading:397-398 | `` Mercy rule (honour 70 or more): he spares a faction that lost a base in the last in-game day. `` | strike | NM3 | no: outside this step's files |
| leading:400-401 | `` he declares a break openly instead of betraying. `` | strike the clause; the stoic rule waits for the owner's diplomacy decision (`no_mercy.md` LC20) | LC20 | no: outside this step's files |
| personality:411-412 | `` and, with honour 60 or more, never strikes a foe who runs: he lets a fleeing hero go. `` | "." | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/ambrose_nettlewick.txt` (2 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| fight:259 | `` with honour 60 he lets it go and takes another target. `` | he chases it as far as his leash and legs allow. | NM5 | no: outside this step's files |
| personality:458-459 | `` , and lets a hero that runs from him go (honour 60 or more). `` | "." | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/natsuho_komezaki.txt` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| personality:387-388 | `` With honour 60 or more she lets a hero that runs from her go and takes another target. `` | She chases a hero that runs from her as far as her leash and legs allow. | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/the_ender_dragon.txt` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| personality:466-467 | `` and lets a hero that runs from her go (honour 60 or more). `` | and chases a hero that runs from her as far as her leash and wings allow. | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/tobimaru_usugumo.txt` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| personality:405 | `` His honour (50) is under 60, so he chases `` | He chases | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/yugen_kagaribi.txt` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| personality:385 | `` With honour under 60 he chases `` | He chases | NM5 | no: outside this step's files |

#### `docs/heroes-v2/kits/the_wither.txt` (1 row)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| personality:492-493 | `` and she chases a hero that runs from her (honour under 60). `` | and she chases a hero that runs from her. | NM5 | no: outside this step's files |

#### `docs/heroes-v2/research/research-archetypes.md` (5 rows)

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| Part 2, 13:361 | `` protects weaker factions in pacts. `` | strike | LC20 | no: outside this step's files |
| Part 2, 17:431-432 | `` declares war before raiding [P:declaration], never attacks a faction that is already beaten, keeps every pact. `` | keeps every pact. | NM3, LC20 | no: outside this step's files |
| Part 2, 29:609 | `` Lawful, honours pacts, protects the weak. `` | Lawful, honours pacts. | LC20 | no: outside this step's files |
| Part 5:959 | `` **Honour** (keeps pacts, spares beaten factions) `` | **Honour** (keeps pacts) | NM3 | no: outside this step's files |
| Part 6:1036-1037 | `` [P:declaration] honourable leaders announce war before raiding; `` | strike | LC20 | no: outside this step's files |

#### Added by the second critique (8.6; lines and quotes at 49c8fde)

Each row was applied with this pass. The quotes were checked against `git show 49c8fde:<file>`. The review of this pass
(8.6's closing paragraph) added the rows for `breaching.md` 6.2 and `trapper.md` 9.1 and updated the new text of four
rows.

| File, section:line | As it was | New text | Why | Done |
|---|---|---|---|---|
| `vanilla_coverage.md` 2.3 X10:238 | `` at a main base only once raiders whose faction knows it carry leather boots (TP5). `` | at a main base at once since 2026-12-10 (`no_mercy.md` NM11), where raiders' leather boots answer it (TP5). | NM11; D1 (F1) | done |
| `vanilla_coverage.md` 2.15 M17:484 | `` at a main-base gate, a counter (Q4's rule) `` | no counter at a main-base gate since 2026-12-10 (`no_mercy.md` NM11) | NM11; D1 (F2) | done |
| `vanilla_coverage.md` 2.21 L8:581 | `` at a main base once raiders' water buckets land (`trapper.md` TP7) `` | at a main base too since 2026-12-10 (`no_mercy.md` NM11); raiders' water buckets answer it (`trapper.md` TP7). The Needs cell "at a main base, a counter (Q4's rule)" becomes "no counter at a main base since 2026-12-10 (`no_mercy.md` NM11)" | NM11; D1 (F2) | done |
| `vanilla_coverage.md` 3.3 3D:786 | `` over a wall only once the owner picks it `` | over a wall allowed since 2026-12-10, `no_mercy.md` NM14 | NM14; D2 (F2) | done |
| `vanilla_coverage.md` 3.3 3E:808-809 | `` U11 (obsidian walls and faced gates, and the pickaxe breach of `trapper.md` TP8 for a full ring) `` | U11 (obsidian walls and faced gates; the pickaxe breach of `trapper.md` TP8 that answers a full ring comes earlier, with `no_mercy.md` NM-T11, part b) | NM-T11; D2 (F2, F3) | done |
| `vanilla_coverage.md` 3.7:879 | `` faced gates, and the full ring waiting at a main base, the owner's decision since 2026-12-03, `trapper.md` 11, question 4) `` | faced gates the owner's decision since 2026-12-03, `trapper.md` 11, question 4, whose wait for a full ring at a main base ended on 2026-12-10); "at a main base at once" gains "(`no_mercy.md` NM11)" and "brought forward" gains "with `no_mercy.md` NM-T11, part b" | NM11, NM-T11 (F2) | done |
| `vanilla_coverage.md` 4.2:983 | `` a raider at a wall it cannot pass only once the owner picks that (T) tactic (3.7) `` | a raider at a wall it cannot pass, a (T) tactic allowed since 2026-12-10 (`no_mercy.md` NM14; 3.7) | NM14 (F2) | done |
| `vanilla_coverage.md` 0, rule 5:80-81 | `` a magma gateway floor, U8; falling blocks, X12) `` | a magma gateway floor, U8); after "is `no_mercy.md` LC33." add: "Falling blocks (X12) stay unplanned, on scope (`trapper.md` TX1)." | LC33, NM9 (F14) | done |
| `vanilla_coverage.md` 6 Q4:1387 | `` buckets, the pickaxe breach) are PROPOSED there. `` | add after it a dated paragraph: "**Since 2026-12-10** (the owner's answers to `no_mercy.md`, `docs/HANDOFF.md` item 24): every defence above lands at the main base at once, with no counter to wait for (`no_mercy.md` NM11), and every attack-side tactic is allowed in the lead's order (NM14). The answer and the readings above are kept as the record." | NM11, NM14; 7.4 (F2) | done |
| `vanilla_coverage.md` 3.3 3A:783; 3.7:864 | `` faced gates his decisions `` | faced gates their decisions; at :864 "are his decisions" becomes "are their decisions" | "they" for the owner (F15) | done |
| `ROADMAP.md` 0:68-69 | `` lead's order, lairs buy any kind) `` | lead's order, and lairs buy any kind, the lead's reading) | D3 (F6) | done |
| `ROADMAP.md` Phase 2:96 | `` and his separate message ("Lava piston gates `` | and their separate message ("Lava piston gates | "they" for the owner (F15) | done |
| `ROADMAP.md` Phase 2:97 | `` A TNT cart only if the owner picks that tactic (`breaching.md` 13) `` | A TNT cart as a siege tactic, allowed since 2026-12-10 in the lead's order (`breaching.md` 13; `no_mercy.md` NM14) | NM14 (F2) | done |
| `ROADMAP.md` Phase 3:104 | `` at the main base only together with a counter; question 2 `` | at the main base only together with a counter (ended 2026-12-10, `no_mercy.md` NM11); question 2 | NM11 (F2's grep) | done |
| `ROADMAP.md` Phase 3:106 | `` brought forward to the no-mercy round (`no_mercy.md` NM-T11); `` | brought forward to the no-mercy round (`no_mercy.md` NM-T11, part b); | NM-T11 (F3) | done |
| `strategic_buildings.md` 2.2:225 | `` for lava, his separate message `` | for lava, their separate message | "they" for the owner (F15) | done |
| `strategic_buildings.md` 2.2 table:246 | `` the pickaxe breach (brought forward, NM-T11) answer them `` | the pickaxe breach (brought forward, NM-T11, part b) answer them | NM-T11 (F3) | done |
| `strategic_buildings.md` 6.2:885 | `` also reads standing posts' plan index (fighters never break a planned block while pursuing). `` | also reads standing posts' plan index: a fighter never breaks its own side's planned block of a post while pursuing; whether an enemy's fighter breaks one at player speed, as at a base since 2026-12-10 (`no_mercy.md` NM12), is `no_mercy.md` LC34 (default: yes). | LC34 (F10) | done |
| `strategic_buildings.md` 13:1650-1661 | `` TNT breach bypass (gate-only rule); raiders' water buckets `` | re-copy `trapper.md` 3.6's table: its TK6 and obsidian-ring rows as there, and its TX2 and TX3 rows added | NM11, NM15 (F2) | done |
| `breaching.md` header:10 | `` and its TNT in 3) and his `` | and its TNT in 3) and their | "they" for the owner (F15) | done |
| `breaching.md` 5:163-164 | `` never uses it at home (6.5). `` | add after it: "**The pickaxe breacher** (since 2026-12-10; PROPOSED, `no_mercy.md` NM-T11, part b): a raider that carries a pickaxe able to harvest the wall's block (vanilla's correct tool) may breach without TNT. The council names it after the TNT carriers above, within the same `war.breachersPerRaid`." | NM-T11 (F3) | done |
| `breaching.md` 6.1:184 | `` Without TNT nothing changes: soldiers take the gate, and heroes open the way (`MOBILITY_AND_WORK.md` 5.2). `` | append: "Since 2026-12-10 a party with a pickaxe breacher (section 5) may plan a pickaxe breach on the same four triggers (`no_mercy.md` NM-T11, part b, PROPOSED)." | NM-T11 (F3) | done |
| `breaching.md` 6.2:201 | `` The best cell wins; with none, no breach. `` | after the paragraph add: "With a pickaxe instead of TNT (since 2026-12-10; PROPOSED in `no_mercy.md` NM-T11, part b), Breakable becomes the time to mine a 1-wide, 2-high hole, so obsidian is a slow candidate, not a never, and Dry becomes "no fluid beside any cell of the hole"." (the review of this pass) | NM12 (F3) | done |
| `breaching.md` 12:455-456 | `` so soldiers can defend themselves the day heroes start aiming at edges. `` | add after it: "Since 2026-12-10 the pickaxe breach (`trapper.md` TP8) comes first: `no_mercy.md` NM-T11, part b, brings X1's `BreachPlanner` and X3's muster and escorted approach forward for it, ahead of X2; X3's placing, lighting, standing clear and second charge stay with the TNT expert." | NM-T11 (F3) | done |
| `breaching.md` 13:460 | `` further tactics (PROPOSED, not committed) `` | further tactics (PROPOSED; every line allowed since 2026-12-10) | NM14 (F2) | done |
| `breaching.md` 13:466 | `` the owner's second answer and his separate message allow `` | the owner's second answer and their separate message allow | "they" for the owner (F15) | done |
| `breaching.md` 14:624-629 | `` The further tactics of section 13 are proposals, not questions: none is planned until the owner picks one, and none is needed for the TNT expert. `` | rewrite the paragraph: until 2026-12-10 none was planned until the owner picked it, with the defence-side exception as before; since then every one is allowed and planned in the order `no_mercy.md` 6 sets (NM14; 13's fourth note), and none is needed for the TNT expert. "his separate message" becomes "their separate message" | NM14 (F2, F15) | done |
| `trapper.md` 3.1:363 | `` and a lethal trap (lava, bait) never on a lane at all. `` | and a lethal trap (lava, bait, the drop pit TX2) never on a lane at all; at the paragraph's end add: "No trap stands within `trapper.baitGap` (8) of a village, since villagers read no register (PROPOSED since 2026-12-10: the people rule `no_mercy.md` NM11 keeps; measured Chebyshev from the trap's nearest cell to the nearest bed or bell of the village)." Since the review of this pass the parenthesis ends "...; checked by `TrapRulesTest`, 9.1, and by `no_mercy.md` NM-T10's campaign check, where no villager dies in a registered trap)." | NM11, NM15; D1 (F4) | done |
| `trapper.md` 3.3 TX2:492-493 | `` never within 8 of a work site, and written in the register from PLANNED so its own NPCs walk round it (5.4). `` | never within 8 of a work site, a path its own members walk daily (4.2) or a village (3.1), and written in the register from PLANNED so its own NPCs walk round it (5.4); then why the 8 (`trapper.baitGap` reused, PROPOSED, Chebyshev from the pit's nearest cell to the path) and why no gap from buildings (the bait's is for its blast; a pit hurts only whoever steps into it); since the review of this pass, an estimate that TX2 finds few sites, if any, inside a standard settlement's walls, which `TrapRulesTest` counts (9.1) | NM15; D1 (F4) | done |
| `trapper.md` 3.5:574; 3.6:590; 10:1058 | `` `no_mercy.md` NM-T11 `` | `no_mercy.md` NM-T11, part b (TP8's task row also names `breaching.md` X1's planner and X3's muster, before the TNT expert's X2) | NM-T11 (F3) | done |
| `trapper.md` 9.1:981 | `` bait spacing; the caps. `` | append "the village gap (8 from a bed or bell, 3.1); TX2's gaps (3.3) and a count of its sites by zone on the standard layout" (the review of this pass) | NM11, NM15 (F4) | done |
| `lair_energy.md` 1:70, :72 | `` the first at its first sensing (the build stamp set back one interval, `no_mercy.md` NM2) `` | today's text again ("from its building"), ending "(changes with NM-T3: `no_mercy.md` NM2)"; the Damage row likewise, ending "(changes with NM-T3: `no_mercy.md` LC2)" | 7.4's code-fact rule (F8) | done |
| `lair_energy.md` header:12-13 | `` Since 2026-12-10 (`no_mercy.md` NM2, NM13, LC2) a lair's first raid comes at its first sensing, it buys spiders and creepers beside zombies and skeletons, `` | adds "to be built in NM-T3 and NM-T12" to the cite ("built with" until the review of this pass) and "(the lead's reading of the owner's answer 1)" after the kinds | D3 (F6); F8's rule | done |
| `lair_energy.md` 0:51-52, 0:59-60, 5.3:603-604, 7.4:858-859 | `` (`no_mercy.md` NM13: the owner ended the hard defence) `` | each of the four gains "the lead's reading" (5.3 also "to be built in NM-T12", "built with" until the review of this pass) | D3 (F6) | done |
| `lair_energy.md` 6.10:715-716 | `` a lair buys any kind its energy pays for, spiders and creepers included `` | a lair may buy any kind its energy pays for (the lead's reading of the owner's answer 1, `no_mercy.md` D3). NM13 prices spiders and creepers beside zombies and skeletons (3.1); another vanilla kind joins once it has a price and a share of the mix (3.3), a balance matter and never a gate. How a creeper's blast meets the lair's own side is `no_mercy.md` LC35. | D3, LC35 (F6, F7) | done |
| `lair_energy.md` 3.2.4:298, :306; 6.6:670; 7.4:856 | `` at player speed since 2026-12-10 (`no_mercy.md` NM12) `` | "once `no_mercy.md` NM-T11 is built" (3.2.4 also "until then no fighter breaks one"); 6.6's "ended on 2026-12-10" becomes "ends with `no_mercy.md` NM-T3 (LC2, decided 2026-12-10)", naming today's half damage | F8's rule: unbuilt behaviour is not stated as code | done |

### 7.2 `docs/HANDOFF.md`: D7's notes and one carried-over row (5 rows)

D7 allows these four notes and no other HANDOFF change. The fifth row is the first version's NM2 row, carried over;
it is outside D7's notes, so the lead may strike it (see 7.4 for the HANDOFF text left as it is).

| Section:line | As it is | New text | Why | Done |
|---|---|---|---|---|
| 14:134 | `` a separate design the owner has not decided on. `` | add a line at the item's end, indented as its body: "Superseded in part by item 24 (2026-12-10): the hard defence ended (`docs/design/no_mercy.md` NM11 to NM15)." | D7 | done |
| 17:227 | `` what is still not decided.) `` | add a line at the item's end, indented as its body: "Superseded in part by item 24 (2026-12-10): the main-base pairing of 4 ended (`no_mercy.md` NM11, NM14)." | D7 | done |
| 19:349 | `` tactic; dogs and cats as defence. `` | add a line at the item's end, indented as its body: "Superseded in part by item 24 (2026-12-10): closer traps and a full ring no longer wait (`no_mercy.md` NM11)."; extended by 8.6 to "Superseded in part by item 24 (2026-12-10): closer traps, a full ring, TX2 and TX3 are in (`no_mercy.md` NM11-NM15)." | D7 | done (extended, 8.6) |
| 22:387 | `` not capped back down). `` | "not capped back down) (item 14's hard defence ended on 2026-12-10, item 24)." (re-wrap the bullet at 120) | D7 | done |
| 6 (T9):1808-1809 | `` (2) the first raid 30000 ticks after the building (day 1.28 on that clock) `` | (2) the first raid at the lair's first sensing with 4 monsters (`no_mercy.md` NM2). Carried over from the audit's list; outside D7's notes, so the lead may strike this row | NM2 | no: outside D7's notes |

### 7.3 For the lead: `docs/heroes-v2/HEROES_V2.md` (17 rows)

The art round owns this file until it ends, so these rows are the lead's to apply then (NM-T1 and NM-T7). Lines are
those of HEAD b513257; the working tree is 6 lines longer after line 528, so lines past it move by 6 until the art
round commits. Appendix A changes with `Temperaments.java` in one commit (`TemperamentsTest.everyRowMatchesAppendixA`).

| Section:line | As it is | New text | Why |
|---|---|---|---|
| 5.4:708-710 | `` a hero with h >= 60 does not chase or strike an escaping hero; it lets it go and takes another target. Other heroes and every soldier pursue `` | every hero and every soldier pursues an escaping hero | NM5 |
| 5.5:724 | `` No raids before (from start) `` | strike the row | NM4 |
| 5.5:773-774 | `` h >= 0.7 spares a faction that lost a base in the last in-game day; `` | strike | NM3 |
| 5.7:829 | `` honourable leaders (h >= 0.75) declare instead of betraying. `` | strike | LC20 |
| 5.7:833 | `` , never at first sight `` | strike | LC20 |
| 6.3:958-959 | `` A fight also opens with a full gap (from its first engaged enemy, or from the end of the intro) `` | A fight also opens with a full gap of the hero's current phase, counted from its first engaged enemy (`no_mercy.md` LC4, LC5) | LC4, LC5 |
| 6.13:1298-1299 | `` , except that a hero with honour 60 or more lets it go (5.4) `` | strike | NM5 |
| 6.14:1328-1329 | `` so several heroes cannot chain their stuns `` | the same for every receiver, as vanilla's hurt cooldown is | LC6 |
| 6.14:1335-1336 | `` are what a ganged-up target has `` | apply to every target alike, each gap the hero's own tempo | LC4 |
| 7.2:1609 | `` enemy raids announced 0.5/1/2 minutes before they reach the walls `` | enemy raids its people saw told at home as news | LC21 |
| 7.2:1612 | `` rival war councils see this base's defence x1.15/1.3/1.45; `` | rival war councils see only what their scouts saw; | LC21 |
| 15.2:3563 | `` always spares, no raids before day 3, `` | strike | NM3, NM4 |
| A:5784 | `` never surprise-breaks (as h >= 75) `` | strike (LC20; the row's text changes with `Temperaments.java` in one commit, NM-T1) | LC20 |
| A:5796 | `` protective pacts with weaker factions; `` | strike | LC20 |
| A:5800 | `` always spares beaten factions; helps allies defend `` | helps allies defend | NM3 |
| A:5801 | `` pacts with weaker neighbours, broken when strong `` | strike (an empty cell reads "none") | LC20 |
| A:5807 | `` no raids before day 3; coalition builder `` | coalition builder | NM4 |

### 7.4 Hits left unchanged

`git grep -i` over `docs/` at HEAD for "together with", "its counter", "counter that", "owner's pick", "hard defence",
"pairing", "kinds walls stop", "planned blocks", "TX2" and "TX3" (this file and images left out) gives 252 hits. 100
fall inside the rows above; the other 152 stay as they are, for these reasons:

- **HANDOFF's history** (26 hits): `docs/HANDOFF.md` :127, :181, :183, :188, :195, :216, :222, :239, :256, :260, :271,
  :281, :284, :287, :311, :331, :376, :386, :429, :450, :455, :458, :460, :1787, :1817, :1966. D7 changes only the four
  notes of 7.2 (items 14, 17, 19 and 22). Flagged for the lead: item 18 (:239 to :287), item 23 (:429) and section 6
  (:1787, :1817, :1966) get no note under D7 and still state the pairing, TX2 and TX3 out, the lair's two kinds and the
  hard defence; item 24 (:450 to :460) is the record of the answers.
- **Records** (79 hits): `docs/ROADMAP.md` :60, :80, :82; `docs/design/breaching.md` :523, :528, :529, :530, :534, :537,
  :538, :555, :560, :571, :579, :591; `docs/design/lair_energy.md` :1729, :1739;
  `docs/design/notes/combat-unreachable.md` :67; `docs/design/recon.md` :14, :56, :1741, :1871, :1892;
  `docs/design/strategic_buildings.md` :1460, :1476, :1494, :1525, :1527, :1532, :1534, :1543, :1547, :1577, :1581,
  :1583, :1584, :1594, :1601, :1610, :1612, :1614, :1625, :1632, :1635; `docs/design/trapper.md` :38, :42, :46, :78,
  :82, :112, :116, :120, :1086, :1091, :1093, :1178, :1207; `docs/design/vanilla_coverage.md` :1206, :1207, :1227,
  :1229, :1236, :1240, :1288, :1299, :1329, :1340, :1349, :1352, :1357, :1359, :1361, :1367, :1368, :1376, :1377, :1383,
  :1486, :1585. The owner's words, the questions as sent, answer tables, dated notes, critiques and reviews, left as
  written; each doc's new dated note (7.1) says what changed since.
- **Facts that stay true** (14 hits): `docs/design/breaching.md` :218, :264; `docs/design/lair_energy.md` :244, :1616;
  `docs/design/strategic_buildings.md` :892; `docs/design/trapper.md` :249, :624; `docs/design/vanilla_coverage.md`
  :228; `docs/heroes-v2/BOSS_HEROES.md` :169, :797, :1749, :1890, :2045; `docs/heroes-v2/notes/kit-gaps.md` :901. About
  code or vanilla after NM11 to NM15: a blast's repairs, a nest's planned blocks, a side never breaking its own planned
  blocks, the bait's gap from its own planned blocks, an open question on yard floors.
- **Another round's or chain's file** (11 hits): `docs/heroes-v2/notes/artgen.md` :2573;
  `docs/heroes-v2/notes/artpass-ae.md` :1202; `docs/heroes-v2/notes/big_moves.md` :87, :101, :164, :253, :946, :961,
  :1949, :1950, :2548. The art round's notes, and `big_moves.md` (7.5).
- **Another sense of the words** (22 hits): `docs/design/notes/scouts.md` :413; `docs/design/notes/step2.md` :213;
  `docs/design/recon.md` :1292; `docs/design/strategic_buildings.md` :643; `docs/design/worker-redesign-spec.md` :55,
  :369, :853, :1401; `docs/heroes-v2/ARTIFACTS.md` :1238; `docs/heroes-v2/HEROES_V2.md` :834, :1636, :3444, :3680,
  :5479; `docs/heroes-v2/MOBILITY_AND_WORK.md` :1252; `docs/heroes-v2/ROSTER_PLAN.md` :575; `docs/heroes-v2/SOUND.md`
  :55; `docs/heroes-v2/kits/benika_akagane.txt` :323; `docs/heroes-v2/kits/natsuho_komezaki.txt` :319;
  `docs/heroes-v2/research/research-archetypes.md` :1129; `docs/heroes-v2/research/research-systems.md` :430, :1117.
  "together with" as plain English, Despairing, repairing, a trope's pairing, a hits counter.

A second grep for other phrasings of the same rules ("planned block", "planned wall", "never a planned", "zombies and
skeletons", "spiders and creepers", "SHUT") found seven live lines the first missed, now rows (`breaching.md` 6.3:220;
`lair_energy.md` 4.4:491, 7.4:859, :861, 9.1:1130-1131; `BOSS_HEROES.md` 4.5:808, 6.4:1704; with `vanilla_coverage.md`
5.1:1130 for LC2), and code-fact tables that describe today's code and stay true until it changes:
`strategic_buildings.md` 1:96; `trapper.md` 1.1:145; `vanilla_coverage.md` 1:164, 3.0:708; and `lair_energy.md` 1:71
and 1:73, which 8.6 put back to today's text. NM-T3, NM-T11 and NM-T12 update those with their commits. The rest are
records, facts that stay true, or other senses ("shut" a gate). The second critique (8.6) moved
`strategic_buildings.md` 6.2:893 out of this list: posts are unbuilt, so the line is a design rule, now changed and
put to the lead as LC34.

Kept as records after 8.6, with their reason: `vanilla_coverage.md` 6's Q4 answer and readings (:1342-1387 at
49c8fde; "ladders and pearls over a wall count only once the owner picks them"), now followed by a dated paragraph;
the answer tables and dated notes that still say "owner's pick" or "together with" (`vanilla_coverage.md` :1203,
:1284; `strategic_buildings.md` 13, reading 3; `breaching.md` 13's first three notes; `ROADMAP.md` :60), each under
its doc's dated note of 2026-12-10.

### 7.5 Contradictions with big_moves.md

`big_moves.md` is the other chain's file. At b513257 it still kept the hard defence (:101, :164, :253, :946, :961,
:1949-1951 and :2548). Since its commit d0756a7 it follows item 24 (lines at 49c8fde): its standing rules end with
"no mercy (item 24, whose last bullet also ends item 14's hard defence" (:103-104), and B12 opens "Item 14's hard
defence has ended" (:951). This section was revised on 2026-12-10 by the second critique (8.6):

- The pairing of BM12 with L4 (B13; 15.2), under which the big moves shipped to heroes at home and heroes on raids in
  one step, was chosen while item 14's hard defence stood. The lead dropped it on 2026-12-11 (0.6): heroes at home
  cast as soon as BM12 lands, and heroes on raids gain the move with task L4.
- It agrees with D5: a base move "may strike a base its scouts reported" (:13), and B9 (:918-922; :913-918 at
  b513257, the cite of LC3) names "a base or a lair its scouts reported".
- LC4's option (c), dropping the opening gap, would create a contradiction, since that file keeps the gap for its
  moves; LC4's default does not. The contradiction R27 and R88 reported is gone in HEAD (8.1).
- The new magic-circle sound the owner asked for in the same message is that round's (0.5; its commit d0756a7).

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

### 8.5 The owner's answers (2026-12-10)

The owner answered the three questions of 0.5 the same day: "1 they can still build the defenses  and traps with what
they have, and the attackers may use any tool to invade the base / 2 no attack without knowledge / 3 yes". What that
changes in this critique's verdicts (8.1 to 8.4 are left as written):

- **R14** (X, under LC1): settled. Every attack-side tactic is allowed (NM14, D2), in the lead's order (NM-T13).
- **R10, R110** (split): the combination check went with NM8 before the answer; the full obsidian ring, the half that
  was the owner's question 4, now lands at once (NM11), and the pickaxe breach comes forward (NM12, NM-T11).
- **R12, R134** (LC22): the own-safety default is struck; TX2 and TX3 come in under the placement and register rules
  (NM15, D4).
- **R16** (LC3): settled as (a) by answer 2 (D5).
- **R53, R112** (the lair's kinds, under LC1): spiders and creepers come in at fixed prices (NM13, D3, the lead's
  reading of "any tool").
- **R15, R43, R84** (planned blocks, under LC1): an enemy's planned blocks open to raiders at player speed (NM12,
  D2). The refusals the answers do not name went to LC29 to LC32 rather than being widened without a call.
- **R9, R90, R114, R115, R116** (the pairing): ended (NM11, D1).
- **R13, R17, R18, R19, R93, R135, R139, R141** (LC14 to LC18): kept as the owner's decision (D6).
- New in this revision: LC33 (defence-side items no answer named), since "with what they have" can be read either way.

### 8.6 The second critique (2026-12-10)

A critic read the revision (13b5b44) and the apply step (49c8fde). Each finding was checked against the files at
49c8fde before anything was changed; lines in this table are at 49c8fde. "Applied in part" and "Rejected" say why.
The fixes to other docs are the last table of 7.1.

| Finding | Verdict | What changed |
|---|---|---|
| F1. Powder snow at a main base still waits for raiders' boots (`vanilla_coverage.md` X10:238); no row covered it and NM11's cites left it out | Applied | X10 now lands at a main base at once, with raiders' leather boots as the answer (NM11); NM11 cites `vanilla_coverage.md` 2.3:237 (b513257); a row in 7.1's last table |
| F2. Nine live passages still state ended rules: `vanilla_coverage.md` :484, :581, :786, :808-809, :879, :983; `ROADMAP.md` :97; `strategic_buildings.md` 13's copy of the counters table; `breaching.md` :460, :624 | Applied | Each fixed as its neighbours were ("at once since 2026-12-10, NM11", "allowed since 2026-12-10, NM14"); TP8 moved out of wave 3E to NM-T11, part b; `strategic_buildings.md` 13 re-copied from `trapper.md` 3.6 with TX2 and TX3. A second grep for the wordings the first one missed ("a counter (Q4's rule)", "once raiders", "only once", "gate-only rule", "owner picks") also found `ROADMAP.md` :104 (fixed). `vanilla_coverage.md` 6's Q4 record gained a dated paragraph; it and the other records are listed in 7.4 with their reason |
| F3. NM-T11 brings the pickaxe breach (TP8) forward, but breachers, the breach trigger and `BreachPlanner` are unbuilt and written for TNT (`breaching.md` 5:150, 6.1:172, 12:448) | Applied | NM-T11 is split, keeping its id since three docs cite it. Part a (Reach, HeroRaid, their tests) is built with NM-T12. Part b (TP8) brings X1's `BreachPlanner` and X3's muster and escorted approach forward, with PROPOSED defaults for who breaches, when (6.1's triggers kept: LC18 is the owner's) and where (6.2's Breakable and Dry replaced for a pickaxe cell). `breaching.md` 5, 6.1, 6.2 and 12 point to it (6.2 after a review of this pass); the build order in 6 is updated |
| F4. TX2's own-side safety: NM11 cites a villager rule `trapper.md` does not have, and TX2, lethal, keeps clear only of lanes and work sites | Applied in part | Not the bait's full gaps: "never within 8 of a building of any faction" would keep TX2 out of the walls box, against D4 and "Every zone", and the bait's 8 is its blast's reach (`trapper.md` 4.2, 1.2). TX2 now also keeps 8 from its members' daily paths and from villages (PROPOSED, `trapper.baitGap` reused); 3.1 lists TX2 as lethal and gains a villager rule for every trap (PROPOSED, measured from the village's beds and bell); NM11, NM15 and section 4 cite the real rules. After a review of this pass: `TrapRulesTest` and NM-T10's campaign check measure the new gaps, and TX2's sites inside a standard settlement's walls are few if any (`trapper.md` 3.3, an estimate the test counts) |
| F5. NM-T11's GameTest asks a fighter to axe a planned oak door, which the planner walks through; NM12's risk line says raiders cut doors | Applied | The GameTest axes a planned oak-plank wall cell, and a second one breaks a planned iron door with an iron pickaxe; NM12's risk line names walls and fences and says wooden doors are opened (`Reach.java:98-99`, :127-128; `Pursuit.java:643-644`) |
| F6. `lair_energy.md` and `ROADMAP.md` state that lairs buy any kind with no lead's-reading label; NM13 delivers four kinds against D3's "any kind" | Applied in part | The label is added in `lair_energy.md` (header, 0 twice, 5.3, 6.10, 7.4) and `ROADMAP.md` :69. D3's "any kind" is the lead's decision, so it is not narrowed to four: NM13 and `lair_energy.md` 6.10 say NM13 prices two kinds now and another vanilla kind joins once priced, never gated |
| F7. NM13 adds creepers without facing the rule that the own side is never hurt: the blast hurts the lair's monsters and breaks its spire and nests | Applied, as a lead's call | LC35 (3.6), default (a): a lair's creeper lights only with none of its lair's monsters or planned blocks within the blast's reach (6, PROPOSED), the own-side rule of a breacher's charge (`breaching.md` 6.5) and a hero's blast, and the blast itself stays vanilla's; (b) vanilla's blast as it is; (c) a rule that spares the own side. Cited in NM13 and `lair_energy.md` 6.10; NM-T12 gains a GameTest for the call as decided and a line on the lair log per blast. A review of this pass replaced the first default, which kept creepers out of fights inside their own hall's box: the 10-block leash keeps them there (`lair_energy.md` 1:67) |
| F8. `lair_energy.md` 1's code-fact rows Raids and Damage were rewritten to the design | Applied | Both rows show today's code again, ending "(changes with NM-T3: ...)"; their 7.1 rows read "reverted". The same rule was applied to the apply step's other lines that stated unbuilt behaviour as fact: `lair_energy.md` 3.2.4 (twice), 6.6 and 7.4 item 6 now say "once NM-T11 is built" or "ends with NM-T3", and the header names NM-T3 and NM-T12 as the tasks to build it |
| F9. 7.5 is out of date after big_moves' commit d0756a7, and LC3's B9 cite moved | Applied in part | 7.5 is rewritten: big_moves follows item 24 since d0756a7, and its BM12 and L4 pairing (B13, 15.2) is listed for the lead. LC3's cite (:915-918) is right at b513257, the commit the header names for doc lines, so it stays; 7.5 gives both |
| F10. `strategic_buildings.md` 6.2 keeps the old refusal for posts' planned blocks, and 7.4 filed the line as a code fact though posts are unbuilt | Applied, as a lead's call | LC34 (3.6), default (a): a post's planned blocks open to an enemy's fighter as a base's do. `strategic_buildings.md` 6.2 points to it, NM12 names it, and 7.4 no longer lists the line as a code fact |
| F11. BALANCE.md:562-566 documents the Reach rules NM12 changes, but no task lists it | Applied | Added to NM12's docs, NM-T8 and NM-T11's part a. BALANCE.md itself is not this pass's file |
| F12. LC31 does not show that the fluid rule lets water stop NPC raiders but not players | Applied | Option (c) (water neighbours allowed in a hostile base, lava still refused) and the asymmetry are in LC31, including its effect on the pickaxe breach; the default (a) is unchanged for the lead to weigh |
| F13. HANDOFF item 19's note does not say TX2 and TX3 are in | Applied | The note reads "Superseded in part by item 24 (2026-12-10): closer traps, a full ring, TX2 and TX3 are in (`no_mercy.md` NM11-NM15)." (120 characters; the critic's wording ran to 143). HANDOFF's diff since b513257 is still D7's four notes; 7.2's row says so |
| F14. `vanilla_coverage.md` section 0, rule 5 sends falling blocks (X12) to LC33, which does not name them | Applied | X12 is out of the LC33 list and stays unplanned on scope (`trapper.md` TX1) |
| F15. Rewritten paragraphs still call the owner "his" | Applied | `strategic_buildings.md` :225 and `breaching.md` :466 and :628 read "their", and so do the live lines `breaching.md` :10, `vanilla_coverage.md` :783 and :864 and `ROADMAP.md` :96. Left in records, for NM-T7: `breaching.md` :547, :581, :598; `trapper.md` :1075, :1198; `strategic_buildings.md` :1577, :1613; `vanilla_coverage.md` :1231, :1366; `ROADMAP.md` :62; `arrows.md` :1568 |
| F16. This document did not reflect the apply step: NM-T7 still ran "after the art round", NM-T10 lost the gate "with NM-T7", and 0.5 still accepted LC22's default | Applied | NM-T7 is now its remainder (the 32 rows marked "no", 7.3 and the pronouns of F15); NM-T10's first half is marked done; 0.5 notes that LC22's default was struck (D4); 7's opening gives the new counts; the `docs/design/README.md` row of 7.1 now names LC1 to LC35 |
| F17. Doc cites pinned to b513257 no longer point at the right lines at HEAD | Applied in part | The header already pinned doc lines to b513257. It now says the apply step and this pass moved them, how to find a cited line (`git show b513257:<file>`, or 7.1's quotes), and which sections cite lines at 49c8fde. Re-citing every line at HEAD was not done: the cited text is what the rows changed, and it no longer exists at HEAD |

A review of this pass, the same day, changed five things. LC35's first default kept creepers out of fights inside their
own hall's box, which the 10-block leash makes unbuildable (`lair_energy.md` 1:67, 4.3); it is now the own-side rule of
F7. The village gap and TX2's gaps gained their checks (NM-T10; `trapper.md` 9.1), and `trapper.md` 3.3 estimates TX2's
sites inside the walls. The header names every section that cites lines at 49c8fde. `lair_energy.md`'s header and 5.3
say "to be built in" NM-T3 and NM-T12. `breaching.md` 6.2 points to NM-T11, part b, which now lists 6.2 among its
pointers.

For the lead, from this pass: LC34 and LC35 (new calls, each with a default; LC35's (a) keeps the own side unhurt only
as a breacher's charge does), LC31's option (c), and NM-T11 part b's PROPOSED defaults (who breaches with a pickaxe,
when, where).
