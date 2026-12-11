# Handoff: state of the project and how to take over

Written 2026-11-09 at the end of a long working session, so a new session can continue without the old chat. Read
this file, then README.md (player-facing description, campaign results) and BALANCE.md (every number). Rules for
commits, language and testing are in `/CLAUDE.md`.

## 1. The owner and how they work

- Owner: rodrigomb47 (GitHub repo `rodrigomb47/test`). Portuguese speaker who asked for the chat
  and reports to be in **English** (automatic messages after a usage-limit pause may come in Portuguese; answer in English).
- They describe features in plain words and expect the agent to fill in the design sensibly ("do as you see fit").
  When an interpretation is uncertain, state it briefly and proceed; they confirm or correct.
- They explicitly allowed adding things the agent finds worthwhile ("if you find something that you want to add,
  like a npc role or an affix or anything, feel free to do so, also feel free if you want to improve something that i
  asked"). Say what was added.
- They usually work with "ultracode" on: substantial tasks are run as multi-agent workflows (design panel →
  implement step by step with a reviewer per step → adversarial review → fixes → campaign verification). Token cost
  is not their concern; correctness is.
- Usage limits sometimes interrupt a session; they come back with "continue from where you left off".

## 2. History of requests (newest last)

1. The original spec ("spec §1–§21", referenced in code comments as `spec N`): a campaign of 4 human factions
   (Ember Legion, Grove Covenant, Tide Alliance, Stoneguard) plus The Hollow (monster lairs) on a square map;
   safe starting settlements with a central reporting station, storage, workplaces; worker roles; scouts that
   only report what they saw; recruitment paid with real items; raids; levels and XP. Built as a "foundation
   build" first, then extended.
2. Player-like work: real block breaking at player speed, drops into backpacks, spiral-staircase mines with branch
   mining, real woodcutting and farming, animal carer/butcher/fisherman, cave explorers and cave miners, bridging,
   dig-out when stuck, hunger (vanilla food bar), tool/armour wear and anvil repair, enchanter, achievements
   (vanilla advancements per faction), logistics (shortages, haulers), custom combat behaviour.
3. Diplomacy and roles the agent added on its own: pacts against a conqueror (removed by the owner on 2026-11-25, item
   14), trader role (trades with villagers like a player), affixes (Thrifty, Hardy, Duelist, Angler, Haggler…), war
   council weighing gear.
4. **Worker redesign** (owner's words: "miners can dig down any place to create their mining route, and they will
   go layers down as they see fit, and woodcutters will no longer have a fence, they can cut and replant any tree as
   they like, also, the fisherman is using the water from the farm to fish, it shouldn't be like that"):
   - miners pick their own mine site and dig their own spiral shaft; layers chosen by stock needs and pickaxe;
   - woodcutters have no fenced plot; they fell natural trees around the base, replant the same species, and keep a
     grove (default 16 saplings) in the always-ticking work belt; old fences are taken down;
   - fishermen fish real water outside the walls (never farm irrigation), forage for water, open-water treasure.
   Design: `docs/design/worker-redesign-spec.md`; per-step notes and review/fix notes: `docs/design/notes/`.
5. **Scouts** (owner: "scouts should also be able to report villages, pillager outposts and woodland mansions, and
   they should be able to avoid confrontation with monsters without retreating home"): structure reports (new
   report kinds PILLAGER_OUTPOST, WOODLAND_MANSION; structure-based VILLAGE with trader counts), known
   outposts/mansions avoided by work sites and travel, scouts step aside from monsters and keep exploring. Choice
   made by the agent and told to the owner: enemy *soldiers* still send a scout home (urgent intel); easy to change
   if the owner prefers. Notes: `docs/design/notes/scouts.md`.
6. **Tall trees** (the owner's goal from request 4: woodcutters "can cut and replant any tree as they like"): trees too
   tall to fell from the ground are felled from a scaffold pillar, as a player nerd-poles (see §6 and
   `docs/design/notes/tall-trees.md`).
7. **Soldiers that cannot reach a player** (owner, playing: a player in an animal pen, or behind a broken door with a
   block put in the doorway, killed soldiers that stood within reach unable to do anything). Soldiers now open fence
   gates (closing them behind), break blocks in the way that are not anyone's planned building, build themselves up or
   break the block under a player on a pillar, and otherwise wait out of reach, watching, calling the archers
   (`docs/design/notes/combat-unreachable.md`). Checked live with a real client as the player (that note's "Live
   check"): pen, broken doorway, pillar, hole; five faults found there were fixed (pen exit after a long fight, a
   factionless player's blocks, the pit trap, standing in the opened doorway, broken doors never repaired). A second
   live check in a fresh campaign ("Live check 2") fixed three more: a player against a pen's far fence (soldiers now
   go round through the gate), home guards held for good on a monster they could not get at, and wounded workers
   shut in a pit with the player.
8. **Later additions** (owner, 2026-11-13: "you may add it when its a good fit in the development state, so no need to
   rush it"):
   - Nether fortress raids;
   - netherite tools and armour;
   - Wither and Ender Dragon boss raids ("factions may look to fight a boss, in the fight with the ender dragon, they
     should know how to destroy the crystals");
   - vehicles ("light and heavy vehicles, like bikes for scout, a car with a turret, tank, helicopter and jets",
     "customizable by the faction, and it needs a certain building to build the vehicle");
   - far-apart starts ("first bases spawning far away from each other, and factions should be able to clash as they
     explore and create more bases and find out about each other");
   - procedural buildings ("factions dont need one exactly blueprint for a building, but a template for it and it can
     be built based on the terrain and resource available").

   - later the same day: more vehicle kinds ("transport items for raids like a van and carrier plane", "more scouting
     vehicles like a baloon or scout helicoprters"), "more items that factions can craft and use" and "new gear with
     more advanced weapons and guns" ("this can be added on the appropiate time").
   - faction tech levels ("they need a lab or something like that, a researcher, engineer and more types of npc, so
     only having materials is not enough to build, but having knowledge too").
     Answered right after: "Vanilla things should stay always available": research gates only what the mod adds.
   - work technology ("more work related tech, like a machine that mines with an operator, fishing boats and more, but
     i will leave it for you to design and add more tech stuff and the npcs that handle them"), "when the time comes".

   Recorded in `docs/ROADMAP.md` (Phase 3 rows and Phase 6), with where each fits.
9. **Hero kill feed and unknown far deaths** (owner, 2026-11-13): "a kill feed for the heroes in the game chat, the same
   way it shows when a player dies"; and "when a npc dies and it is far away from the base, the faction shouldnt
   automatically know about it, but if someone whos is meant to return base doesnt return after a set amount of time
   then the faction should assume that they died and replace them". Recorded in `docs/ROADMAP.md` (Phase 4 owner
   decisions; Phase 1 row "Deaths far from home are not known at once"). Both built 2026-11-19 (the far deaths:
   `docs/design/missing_npcs.md`, section 5 "The roll call").
10. **Artifacts and the Wither and Ender Dragon heroes** (owner, 2026-11-18): "artifacts, these are items that are only
    effective to heroes, artifacts are named items and each can enhance something, think of somethint like the items
    from league of legends for example, normal npcs can have these artifacts in their inventory and transport them
    around but it has no effect on them. If a hero dies, their artofifacts are dropped"; "2 more specific heroes, the
    wither and the ender dragon. When the vanilla whither and enderdragon are defeated for the first time a chest will
    spawn at the ground respective to their death location, inside the chest will have a wither or enderdragon hero
    token (based on who was defeated) and if anyone from the faction bring the token inside a base it will consume it
    and the hero will join the faction, this token may be dropped on death so anothet faction can steal it before they
    can be used and use it for themselves. The whither and the ender dragon has female appearances based on the boss
    design and they come with an unique artifact that cant be crafted and are best suited for them, but they are also
    dropped if they die. Make theit kit with the same you ve been doing with the other bosses, unique and complex and
    base it on the boss itself". Recorded in `docs/ROADMAP.md` (Phase 4 milestones); design in
    `docs/heroes-v2/ARTIFACTS.md` and `docs/heroes-v2/BOSS_HEROES.md`.
11. **Answers on artifacts and the boss heroes; breaching; lethal terrain** (owner, 2026-11-18), to the questions of
    `ARTIFACTS.md` 20 and `BOSS_HEROES.md` 11: "1 Heroes may have more slots as they level up but artifact strenght
    doesnt change 2 heroes decide if they want to use, replace, or leave for someone else the artifact 3 no personal
    names 4 token 5 its ok for any hero or npc that usrs explosives to breach walls, theres no need for anyone to be
    "civil" in battle, so they may use the resources they have to full advantage"; then "for artifacts, some npcs or
    hero with can tinker with artefacts may upgrade the artifact, but the artifacts doesnt level up with the hero,
    though an artifact may become stronger of its in the artifact design, like an artifact that needs blood to get
    stronger for example"; "some artifacts may nees tech level to be built and/or upgraded"; and "its fine for heroes
    abilities to push someone of a cliff or to lava". Recorded in `docs/ROADMAP.md` (Phase 4 owner decisions, the
    artifacts milestone row, Phase 2 "TNT expert"); the design revision follows in `ARTIFACTS.md` and
    `BOSS_HEROES.md`.
12. **No tail between the legs** (owner, 2026-11-19, looking at the Ender Dragon's wings sheet): "her tail downwards
    while she is flying, and it kinda looks like a male genitalia like this, can you make it so her tail will not go
    downwards when she flies". In every airborne pose a tail now trails behind, level with or above the hips, and
    `herogen check` refuses any hero whose tail sits below the hips between or in front of the legs in a frame with
    the feet off the ground, or in the front view of the turnaround (`notes/artgen.md`).
13. **Checkpoint 2 approved; the kill feed's scope** (owner, 2026-11-19), answering the checkpoint 2 captures: "1 their
    are ok as they are 2 she is fine 3 only hero on hero and hero deaths by other sources should show, if a hero kills
    a npc or a .onster it shouldnt show". So Natsuho and Hinae stay as they are (14.4 gate 4 passed; their ground marks
    stay as drawn), Hinae's shrine-maiden look stays, and C2-C4 (the other six slice heroes' art) may start. The hero
    kill feed shows every death of a hero, whatever killed it, and nothing else: no line when a hero kills an ordinary
    NPC, a monster or an animal (a player's own death keeps vanilla's message).
14. **No pacts; a faction dies with its last base** (owner, 2026-11-25, after the knowledge live check's open items):
    "Its fine to keep a hard defence, i believe as more tools and hero presence are introduced things will change"
    (no war balance change this round); "Lets remove the pacts thing, if a faction gets eliminated, all of their members
    dies". The pact against a conqueror is gone (config `war.pacts` too): every faction is hostile to every other. When
    a faction's last base falls, every member dies with it: NPCs and heroes in loaded places at once, a member away in
    an unloaded place when it next loads, a member player at once or at its next login (then factionless); its heroes
    never rise again and are freed with their level kept (a later hero-recruitment milestone may take "heroes of fallen
    factions"); the kill feed tells each hero's death once (section 5, "A faction's fall"). The planned leader
    diplomacy of milestones 2 and 3 (`HEROES_V2.md` 5, `logic/leader`) is a separate design the owner has not decided on.
    Superseded in part by item 24 (2026-12-10): the hard defence ended (`docs/design/no_mercy.md` NM11 to NM15).
15. **Focused reconnaissance** (owner, 2026-11-25 and 2026-11-26, after the knowledge live check found 23 of 26 looks at
    settlements saw none of the yard): "Only estimate enemy defence when the scout or other related role makes a report
    of what he saw while focused on this particilar task"; on counting only what the scout saw, "they can assume that
    what they saw is not the enemy mainforce, also when the tech phase arrives, there will also be items that should
    facilitate like drones or binoculars"; a second scout for watching, "ok"; and, answering `docs/design/recon.md` 12 on
    2026-11-26: the reserve of half again with what our people saw away, "ok"; lairs with no reserve, "ok"; and "we can
    use the spyglass leaving potential for more advanced recon items made for this mod in the future that will require
    tech level, vanilla spyglass requires no tech level". Designed in `docs/design/recon.md` (reviewed twice, sections
    13 and 15) and built in tasks R1 to R12 (section 5, "Focused reconnaissance"); checked live in task R8 (section 5,
    "Focused reconnaissance, the live check"; recon.md 18). After the live check the lead asked four questions (the
    woodcutter's knock-back guard; a council assuming every enemy hero it knows of is home unless seen to fall; a watch
    pillar in shallow water; a hero dying with its faction keeping its last words); the owner (2026-11-26): "1 remove /
    2 yes / 3 yes / 4 yes / Also i couldnt confirm in your screenshot, but also add the spyglass animation for npcs like
    the player do", and later the same day "Also spyglass shouldnt be a passive increase in vision, only when using it".
    Built in the owner-answers round (section 5, "Focused reconnaissance, the owner's answers"; recon.md 16.1).
16. **Strategic buildings, outposts and every vanilla element** (owner, 2026-11-26): "Also to be added in their fitting
    phase / More building types, not only workstations but also strategic buildings, like a watchtower that provides a
    bonus vision to the npc on top of it and even more bonus to any zoom type tool, spyglass, binocular sniper rifle
    etc. / Factions may create outposts that are not a base, more kind of strategic buildings by your design / Also,
    factions should be able to use and interact with every element and weapon/tool of vanilla minecraft". Designed on
    2026-12-02, docs only (nothing built), each critiqued the same day: `docs/design/strategic_buildings.md` (the home
    watchtower built from a template, and its vision rule: more sight on an open platform, more again with a zoom tool
    raised to the eye, never past what a player there would be sent; the lookout, the alert, signals and the station
    bell as additions; tower posts as the first outposts, never bases; critique in section 14, the owner's questions in
    section 12) and `docs/design/vanilla_coverage.md` (280 vanilla elements in five waves with four gates, the use-item
    layer and the kill credit first; critique in section 8, the owner's questions in section 6). Recorded in
    `docs/ROADMAP.md`: the additions of 2026-11-26 at its top, wave 1 in Phase 1, the roles' vanilla items in Phase 2,
    the watchtower, outposts, the first template and wave 3 in Phase 3, waves 4 and 5 in Phases 4 and 5, binoculars and
    a sniper rifle's scope in Phase 6.
17. **Answers on strategic buildings, vanilla coverage and hero art** (owner, 2026-12-02), to the lead's merged list
    of eight questions (from `docs/design/strategic_buildings.md` 12 and `docs/design/vanilla_coverage.md` 6) and to the
    art options A to E of `docs/heroes-v2/notes/reference-study-2.md` 4: "a b c d e you can do all that but no need to
    rework the heroes already made / 1 only for towers / 2 lookout soldier / 3 yes / 4 allow them / 5 default / 6 yes
    to all / 7 Yes / 8 default". The owner saw the lead's shorter merged text, not the documents' own question texts;
    only what that text says is the owner's decision, and it is quoted in `strategic_buildings.md` 12 and
    `vanilla_coverage.md` 6. Docs only; nothing is built yet. What each settles:
    - 1: the watchtower's vision bonus comes only from a built tower's open platform, never from hills, pillars, trees
      or flying heroes (`strategic_buildings.md` 12, question 1).
    - 2: the lookout soldier: it counts toward the garrison limit, is never sent on raids, and shoots into the yard from
      16 up (question 3). The tower warning (question 2, sent as 2b) was asked in the same item and got no answer of
      its own: the default stands, not confirmed by the owner, and the lead will mention it. Workers outside come in,
      guards take the gate on that side, nobody leaves the walls; the watcher rule (an enemy standing on a tower gives
      only a line) and the lookout noticing intruders at 36 are the documents' design, not in the sent text.
    - 3: after a short focused look, a council may send a small party to break an enemy post's standard, never before a
      ready settlement raid (question 4).
    - 4: defence buildings (gatehouses, wall walks, archers outranging from height, traps, golems, moats) are allowed at
      outposts and towers now, and at the main base only together with an attack tool that counters each one (the
      owner's "allow them" to option (b) of sent item 4; question 5 and `vanilla_coverage.md` Q4). Item 14's hard
      defence holds. The plan reads "together with" as a counter landing in the same wave or already there, checked in a
      campaign. Lead defaults the owner may overrule (`strategic_buildings.md` 13, the one list): the home watchtower is
      a tower for defence on the tower itself, the base's walls, gates and ground are main base (the lead will ask);
      "traps" covers pit traps, tripwire traps that fire dispensers and dispenser traps; archers reach farther from
      height through ranged parity, never the tower factor. Golems taking the faction's side is the plan reading of
      "golems" (owner may overrule). Not settled, still the owner's pick (`breaching.md` 13 and its dated note): lava in
      any form, a defender's lava pours included; buried TNT under a plate or a wire; powder snow traps, cobweb traps,
      piston and obsidian-faced gates; every attack-side tactic (a TNT cannon, a raider's lava pour, ender pearls thrown
      over a wall, scaling a wall with dirt or ladders); dogs in a garrison and cats in the yard. So a main-base wall
      walk has no settled counter yet, and neither has a main-base moat (the TNT breach is no counter to it:
      `strategic_buildings.md` 13).
    - 5: portals and End gateways yes, ender pearls with a player's costs, chorus fruit no (`vanilla_coverage.md` Q1).
      This settles pearls as an item and for travel; a raider throwing one over an enemy wall stays the owner's pick.
    - 6: ranged parity (the player's arrow speed and range, three Multishot bolts) lands with the TNT expert (Phase 2;
      the plan judges it by the launch table); the undead's half damage to NPCs ends when structure raids start; the
      experience pool opens to member players; villager reputation is ported to NPC traders and Haggler stays (Q2, Q5).
    - 7: NPC eyes see through glass and panes (in batch 1A, the plan's placing; iron bars too, the plan reading;
      arrows still stop; the recon coverage tables of `recon.md` 3.3 are re-run when it lands); Glowing shows its
      holder through walls to NPCs as to players, in wave 1 (the batch is the plan's choice); darkness waits for the
      towers' lights (Q3).
    - 8: members count as players for monster spawning only at a structure they raid or explore and next to a spawner
      (within 16, vanilla's spawner range: the plan reading); creepers, endermen, slimes and ghasts stay round the
      player (Q6, answer (c), gate G4 at the start of structure raids).
    - a to e: the five art options are adopted for heroes made from now on; the heroes already made (the eight slice
      heroes and the Wither and Ender Dragon looks) keep their art. B (emote symbols) is built as a shared overlay the
      renderer draws above any hero head, so it reaches the made heroes too (the lead's choice, not the owner's words).
      The art round after the one now running (the C2 to C4 review gate) builds A, C, D, E and B's geometry in
      `tools/herogen`, opt-in per hero source so the made heroes build byte-identical; a later Java round draws the B
      overlay.
    Recorded in `strategic_buildings.md` 12, `vanilla_coverage.md` 6 (every row that waited for a question now has its
    wave), `reference-study-2.md` 4, `breaching.md` 13 (a dated note) and `docs/ROADMAP.md`. What the answers leave open
    is one list, `strategic_buildings.md` 13, which `vanilla_coverage.md` 6 (Q4) follows with the same numbers. The
    standing decisions from this item: the height bonus from towers only; the lookout soldier; strikes on enemy posts;
    defence buildings allowed at outposts and towers, each main-base one only together with a counter; portals, End
    gateways and ender pearls (with a player's costs) allowed to NPCs beside the stuck recovery, chorus fruit not;
    ranged parity with the TNT expert; sight through glass; monsters round members only at structures and spawners; art
    options A to E for heroes made from now on, the made heroes not reworked (B's shared overlay, the lead's choice,
    reaches them without changing their files). Not decided by the owner: the tower warning's default (it stands, not
    confirmed); the lead defaults of `strategic_buildings.md` 13 (the home watchtower, what "traps" covers, archers from
    height) and the plan readings (golems taking the faction's side, "together with", a spawner's 16 blocks); lava,
    buried TNT and the other `breaching.md` 13 tactics outside the moats and the traps that reading covers; pearls over
    a wall; dogs and cats as defence. (Updated 2026-12-02: the owner's second answer, item 18, settled the tower
    warning and the home watchtower and, as the lead reads it, what "traps" covers; his separate message of the same
    day allowed defenders' lava, piston gates and obsidian walls; item 18 lists the standing decisions they add and
    what is still not decided.)
    Superseded in part by item 24 (2026-12-10): the main-base pairing of 4 ended (`no_mercy.md` NM11, NM14).
18. **The second answer and a separate message: the tower warning, the trapper, lava, piston gates and obsidian
    walls** (owner, 2026-12-02). The second answer replied to the three points item 17 left open, which the lead sent
    the same day (the sent text is quoted verbatim in `docs/design/strategic_buildings.md` 12; " / " marks a line
    break): "1 default / 2 someone has to be there to spot and alert the others of enemies / 3 there can be a trapper
    specialist npc, that can make traps, as for tnt traps they can create and leave it at a distance at the base to
    bait enemies, but they write in the base anotations where traps are / Also, everything is subject to more
    automatic and advanced stuff with in mind of the future tech update". In a separate message the same day: "Lava
    piston gates and obsidian walls is ok too". Docs only; nothing is built yet. The readings R1 to R5 are the lead's,
    not the owner's words (`strategic_buildings.md` 12; `docs/design/trapper.md` 0.3 holds the same table). What each
    settles:
    - "1 default": the lead reading R1. The home watchtower counts as a tower: defence on the tower itself is allowed
      now with no counter, and defence on the main base's walls, gates and ground needs its counter. This closes
      `strategic_buildings.md` 13, reading 1, as the owner's decision.
    - "2 someone has to be there to spot and alert the others of enemies": the lead reading R2. A tower never warns by
      itself. Any member NPC on a tower's platform sweeps (its lookout, or a guard or free archer holding it), and one
      who sees enemies calls out, naming the side; guards within hearing pass the call on once. The station bell
      carries it farther: the nearest member who heard a call or was told of the alarm walks to it and rings it. A
      ring is read from the world whoever rang it (a hand, an arrow, a wind charge), as a player at home hears one, and
      alerts every member within 32 with no side. Nothing is wired to the home bell. A goat horn carries a call 256
      blocks: a post's horn names the post's side, the home tower's horn names no side. Only members it reaches react
      (workers come in, guards take the gate on the called side, nobody leaves the walls); the others learn later, as
      news. No one at the tower, no warning; the same at outposts. This answers question 2 (`strategic_buildings.md`
      5.2 and 5.3; the relay, who rings the bell and its reach, the unwired bell and the per-member alert are lead
      defaults, the numbers PROPOSED).
    - "3 there can be a trapper specialist npc, that can make traps, as for tnt traps they can create and leave it at a
      distance at the base to bait enemies, but they write in the base anotations where traps are": the lead reading R3.
      A new civilian role, the trapper, makes the trap kinds `trapper.md` 3.3 lets in (TK1 to TK7): covered pits, wire
      and plate traps that fire dispensers, powder snow trenches, cobweb screens and dispenser lava; suffocation traps
      and deep drop traps are out (TX1, TX2), and TNT under a plate or a wire is out everywhere (TX3), all lead
      defaults. TNT only as bait: a trapped chest over TNT beyond 16 blocks of the walls box and inside the home area
      (the distance a lead default), fired only by whoever opens it. Every trap goes into the faction's trap register
      (the owner's "base anotations"), shown on its own map board and station screen. Traps outside a main base's walls:
      within 16 blocks of the walls box a trap is main-base defence and waits for its counter; beyond that it is a field
      trap, allowed now (lead default, `trapper.md` 3.1). The design is `docs/design/trapper.md` (tasks TP0 to TP9, its
      questions in section 11); `breaching.md` 6.5 is amended for the bait. This settles `strategic_buildings.md` 13,
      reading 3, with the lead defaults inside it.
    - "Also, everything is subject to more automatic and advanced stuff with in mind of the future tech update": the
      lead reading R4, a standing principle. Each thing is built now in a basic, player-like vanilla form and leaves
      room for advanced versions from Phase 6's tech tree; nothing vanilla moves behind a tech level
      (`strategic_buildings.md` 6.12, `trapper.md` 7, a standing line in `docs/ROADMAP.md`).
    - "Lava piston gates and obsidian walls is ok too" (the separate message): the lead reading R5. Defenders' lava (a
      guard's pour from the walls and the trapper's lava traps), piston gates, and obsidian walls with obsidian-faced
      gates (faced gates a lead default) are allowed under item 17's rule for defence buildings: at outposts and towers
      now, at the main base only together with an attack tool that counters each one. `trapper.md` 3.6 lists the
      counters, and its combination check refuses a main-base defence that would leave raiders none. The designs are
      `strategic_buildings.md` 2.3 (tasks ST8 and ST9) and `trapper.md` 3.4 and 3.5; `breaching.md` 7 gains a fifth
      answer, lava from the walls.
    Recorded in `strategic_buildings.md` (2.2, 2.3, 5.2, 5.3, 6.12, 11, 12, 13), `vanilla_coverage.md` (section 6, "The
    second answer"; B16, trapped chests, moves to wave 3A as the bait, and 7.3 is recounted), `breaching.md` (3, 6.5,
    7, and 13's second note), `docs/design/trapper.md`, `docs/design/README.md` and `docs/ROADMAP.md` (a new Phase 3
    row, "Trapper and the trap register", and the standing line). The standing decisions this item adds to item 17's,
    as the lead reads the answer and the separate message (R1 to R5): the home watchtower is a tower; a warning needs a
    person who saw the enemy, and only those it reaches react; the trapper and its trap register; TNT at home only as
    the trapper's bait; defenders' lava, piston gates and obsidian walls, each main-base one only together with its
    counter; vanilla first, advanced versions later. Not decided by the owner (updated 2026-12-03: item 19 records the
    owner's answer to `trapper.md` 11, which makes the bait's 16 blocks, field traps, faced gates, who pours and a
    warning with nobody watching his decisions; TX1 to TX3, the bait's TNT and the trapped chest gap were shown to him
    and stay lead defaults):
    - the lead defaults named above: the bait's 16 blocks; field traps beyond 16 blocks of the walls box, allowed now;
      the trap kinds left out (suffocation and deep drop traps, TX1 and TX2; TNT under a plate or a wire, TX3, out
      everywhere); faced gates; who pours; the relay rule, who rings the bell and its reach;
    - a warning with nobody watching (lead default, the same text as `strategic_buildings.md` 13 and `trapper.md` 11,
      question 5): no device warns. Nothing is wired to the home bell, and the trap sensor and the alarm line
      (`trapper.md` 7) wait for the owner's word. A wire rings only a post's bell or note block; the post's staff who
      hear it look that way and warn only on seeing enemies. The one exception is the home bell itself: a ring is read
      from the world, so a ring by any hand, arrow or wind charge alerts every member within 32, with no side (a TNT
      or creeper blast never rings a bell);
    - the bait's safety (all PROPOSED): every cell within 8 of a bait carries a path cost for its own NPCs; its own
      members run from their own bait's fuse even in melee, and never chase a fight into its 8 cells (`trapper.md`
      4.5, 4.6, 5.4);
    - an NPC never spots a trapped chest as a trap, so a player who knows the red marks can avoid a bait and an NPC
      cannot (lead default, `trapper.md` 5.6 and 5.7);
    - the bait's TNT (added 2026-12-03): while a bait is planned and unarmed, the TNT expert's target stock is
      `war.tntStock` plus one per such bait, so a bait is not armed only from loot (lead default, PROPOSED, `trapper.md`
      4.3, TP6);
    - `trapper.md` 11's questions; archers from height (`strategic_buildings.md` 13, reading 4); every attack-side
      tactic (a raider's lava pour, ender pearls thrown over a wall, scaling, TNT cannons); dogs and cats as defence.
19. **The answer to the trapper's five questions** (owner, 2026-12-03). After commit 77e00fc the lead sent the five
    questions of `docs/design/trapper.md` 11, numbered as there, each with a default (11 quotes the sent text). The
    owner answered, verbatim: "All the latest questions : default". Docs only; nothing is built yet. Each of the five
    is now the owner's decision, exactly as its sent default; what the design adds around a default (gaps, checks,
    numbers) stays PROPOSED. What each settles:
    - Question 1, traps outside a main base's walls (default: "yes. Closer traps wait for theirs."): a trap more than
      16 blocks outside a main base's walls is built now without waiting for its counter; closer traps wait for theirs
      (`trapper.md` 3.1). The gaps from work sites and lanes stay PROPOSED.
    - Question 2, the bait's distance (default: "more than 16 blocks from the walls, still inside the 64-block home
      area, away from roads and paths"): `trapper.md` 4.2 and `breaching.md` 6.5. The gaps of 8 and 12 stay PROPOSED.
    - Question 3, who pours lava from the walls (default: "the guards and lookouts, who already count as soldiers; the
      trapper only fetches lava and builds lava traps"): the trapper never pours and is not counted as a soldier
      (`trapper.md` 2.1 and 3.4, `strategic_buildings.md` 2.3, `breaching.md` 7, answer 5). The pour's checks and
      numbers stay PROPOSED.
    - Question 4, faced gates (default: "yes, both. At the main base, faced gates come once attackers can blow through
      the wall beside them with TNT; a full obsidian ring waits until they can mine through it"): `trapper.md` 3.5 and
      `strategic_buildings.md` 2.3. The pickaxe breach itself stays PROPOSED (`trapper.md` TP8).
    - Question 5, a warning with nobody watching (default: "no device warns by itself. A tripwire only rings an
      outpost's bell, and the staff there warn only if they then see enemies. The one exception: anyone who hears the
      home bell ring is alerted, whoever rang it, as a player at home would be."): nothing is wired to the home bell,
      and the trap sensor and the alarm line of `trapper.md` 7 stay out (the sent text names neither, so in the lead's
      reading the tech update brings one in only with the owner's word). The bell's reach of 32, its naming no side
      and a post's note block are design (PROPOSED), not the sent text. This closes `strategic_buildings.md` 13's item
      "A warning with nobody watching".
    Shown to the owner on 2026-12-03 as lead defaults, not as questions, and not overruled, so they stay lead defaults:
    TNT only as bait, with no TNT under a plate or a wire and with suffocation traps and deep drop pits left out
    (`trapper.md` TX1 to TX3); the TNT expert keeping one extra TNT per planned bait (`trapper.md` 4.3, TP6); NPCs never
    recognising a trapped chest as a trap (`trapper.md` 5.6, 5.7). What the owner was not shown keeps its label: the
    lead defaults of the relay by guards, who rings the bell, any member on a platform sweeping and the home tower's
    horn naming no side (`strategic_buildings.md` 5.2), how a faction gets a trapper, the empty bait and lava walls
    under the same rule (`trapper.md` 2.2, 4.3, 12.2); and the PROPOSED bait's safety and raiders who open a lone
    chest (`trapper.md` 4.5, 4.6). The same sending also carried corrections of fact (read in the code, not yet run);
    they are not decisions.
    Recorded in `trapper.md` (header, 0.1, 0.3, 0.4, 2.1, 3.1, 3.3, 3.4, 3.5, 4.2, 4.3, 5.6, 5.7, 6.5, 7, 8, 10, 11,
    12.2 and the new 12.3), `strategic_buildings.md` (header, 0.1, 2.2, 2.3, 5.2, 5.3, 6.12, 12, 13),
    `vanilla_coverage.md` (header, section 0's rule 5, X9, S5, B16, R6, U11, the 3A defence row, 3.7, section 6 with a
    dated paragraph, Q4, 6.1), `breaching.md` (header, decision 6, 3, 6.5, 7, 13 and its third note),
    `docs/design/README.md` and `docs/ROADMAP.md` (a dated line; the TNT expert, strategic buildings and trapper rows).
    The standing decisions this item adds: traps more than 16 blocks outside a main base's walls are built now; the bait
    lies more than 16 blocks from the walls, inside the home area, away from roads and paths; guards and lookouts pour
    lava and the trapper does not; "obsidian walls" covers faced gates, and a full ring at a main base waits until
    attackers can mine through it; no device warns by itself, a tripwire only rings an outpost's bell and its staff
    warn only if they then see enemies, and anyone who hears the home bell ring is alerted, whoever rang it. Not
    decided by the owner: the lead defaults and PROPOSED rules above; archers from height (`strategic_buildings.md`
    13, reading 4); every attack-side tactic; dogs and cats as defence.
    Superseded in part by item 24 (2026-12-10): closer traps, a full ring, TX2 and TX3 are in (`no_mercy.md` NM11-NM15).
20. **Archers use arrows up; starting storehouses hold plenty** (owner, 2026-11-25, asked before items 15 to 19 and
    numbered here when it was built): "archers should consune arrows normally, stsrting faction bases stsrt with a large
    amount of arrow in their storage". Designed in `docs/design/arrows.md` (critiqued in its section 12). The owner's
    answers of 2026-11-26 to its section 10, all three as recommended: (1) "ok", 512 starting arrows, set by
    `campaign.starterArrows`; (2) "ok", bow and crossbow heroes keep their bound kit arrow, never used up, and their
    shots cannot be picked up; (3) "ok", no off switch: arrows are always used up. Built on 2026-12-02 and 2026-12-03
    in tasks T1 to T12 (section 5, "Archers use arrows up"); the live check (T13, `arrows.md` 9.4) comes with the lair
    energy round's combined check. The standing rules it keeps: vanilla decides what a shot costs and who may pick an
    arrow up, for an NPC as for a player; a faction knows its arrows only by what its people see at home.
21. **Extra care for the weapons of new heroes; ambition is welcome** (owner, 2026-12-03): "Also one thing i would
    like you to do in future hero designs is their weapon, try to give an extra attention in their weapon design, i
    dont want you to change the one already made but the hero with a lance, her weapon looks like a sword. / Also its
    ok to be ambitious with heros skins and aninations". What it settles:
    - Every hero designed from now on gets a weapon designed with extra care, and the weapon reads as its kind: a
      lance looks like a lance, not a sword. The rule is designed in `docs/heroes-v2/notes/weapons.md` and built
      after the art pass A-E round, before any new hero is designed.
    - The made heroes keep their weapons (the made set of the art pass, `tools/herogen/madeset.py`). The lead reads
      "the hero with a lance" as Ilsabet Frostmere. No made hero carries a lance or any polearm. Her kit sheet gives
      her a longsword and a kite shield, and her move Frost Lance Charge is a couched charge with that longsword, so
      the move's name promises a lance her weapon does not have. She stays as she is, the lead's reading of "i dont
      want you to change the one already made"; the lead offered a fix in case the owner meant one.
    - A standing permission: hero looks ("skins") and animations may be ambitious. Bigger budgets still go through
      the 1/16/64 render measurement. The lead does not read it as a request for alternate costumes.
    - The design is in `docs/heroes-v2/notes/weapons.md` (2026-12-03). Its two questions were answered "Default for
      the 2 questions": each new weapon is shown with its batch's previews (plus an early look at the first lance),
      and a thrown weapon flies and comes back like a Loyalty trident.
22. **Ambitious effects, skill radius and kits** (owner, 2026-12-03): "Also together with heroes design, is also ok to
    be ambitious with the effects and skill ratius and kits / Like if something summons a lot of thunders or a skill
    hits the entire area of a base". What it settles:
    - A standing permission for hero design, next to item 21's: effects, the area a skill reaches and kits may be
      ambitious. The owner's two examples are the test: a move that calls many thunderbolts at once, and a move that
      covers a whole base. Neither fits the hero format today (area queries capped at radius 12 and 16 receivers, a
      wave at most radius 16, a rain at most 12 impacts within radius 8), so the scale is designed first, docs only, in
      `docs/heroes-v2/notes/big_moves.md`, and built with the weapon rule's round, before any new hero is designed.
    - The standing rules still hold at any size: equal treatment (a player in the area takes the same hit as an NPC),
      the own-side check, the hero physically there, a readable warning, terrain only through `docs/design/breaching.md`
      and the hard defence as the owner left it (item 14: "as more tools and hero presence are introduced things will
      change", so a hero this strong is priced by the war council, not capped back down) (item 14's hard defence ended
      on 2026-12-10, item 24). Bigger costs go through the 1/16/64 render measurement and the scaling leg (section 6).
    - "Kits" is read as bolder moves within the hero format, not a new kit system. The made heroes keep their kits, as
      they keep their art and weapons; the permission is for heroes designed from now on.
    - The owner's answers to the design's five questions (2026-12-10, verbatim, typos and spacing kept): "1  an area
      that is the average size of a base, the hero may aim on a base or an open field, its the hero that chooses where
      the spell will hit / 2 yes, but there might be a case where an area spell comes from the ground instead of the
      the sky, in that case whoever is above the spell level will be safe / 3 make a cooldown for it, the cooldown may
      be the equivalent of a day / 4 no need for warning text but put well animated magic circle thingy that have in
      animes, with a sound effect that gete intenser by the second, that can be the warning / 5 you choose who gets
      them and who  doesnt". The questions they answer are `big_moves.md` 14 as of commit `c1985c6`. What they settle:
      a base move covers an area the size of an average base, aimed where the hero chooses, on a base or in the open
      (no longer the walls box round the caster); a roof shelters from a strike that comes from the sky, and a strike
      may instead come from the ground, where whoever is above the spell's level is safe; the move has a cooldown of
      about a day; no warning text: the warning is a well-animated magic circle and a sound that grows more intense
      every second; the lead chooses which heroes get these moves. The design is revised to match.
    - The owner on the warning sound (2026-12-10, after the revised design's previews, verbatim, typos and spacing
      kept): "One thing i would like you to change is the magic circle sound, instead of a music note playing each
      second (thats whats sounds to me) it should be a constsnt  magic gathering sound, i dont know how to explain
      very well, and each hero that has it should have their own unique sound". What it settles: no per-second
      pulses; the warning sound is one continuous gathering sound that grows through the countdown, and every hero
      with a circle move has a sound of its own. The design is revised to match.
    - Open for the owner (`big_moves.md` 14.1, each default standing until they answer): Q6, is a disc of radius 35
      what "the average size of a base" meant (default yes); Q7, may a hero outside a shut wall aim at a base's middle
      it cannot see (default no); Q8, are two heroes of one element as close as the previews' closest fire pair
      different enough (default yes). The lead dropped the pairing of BM12 with task L4 on 2026-12-11 (item 24: no
      wait for the other side's readiness), and decided `no_mercy.md` LC29 to LC35 the same day (its 0.6).
23. **The Hollow's energy: lairs that gather and spend** (owner, 2026-11-25, answering the first recon design's question
    on the Hollow's 300-block sense, `docs/design/recon.md` 14; numbered here when it was built): "monster lairs can
    automatically gather energy and spend energy. Its energy can be spent on extra buildings nearby, more monsters or
    increasing detection range". Designed in `docs/design/lair_energy.md` (critiqued the same day, its section 11). The
    lead put its three questions to the owner as items 4 to 6 of a list of nine (1 to 3 the recon's, 7 to 9 the
    arrows'): "4. Lair detection grows with the spire, rather than monsters walking out to scout. 5. Lairs grow their
    own buildings like sculk, since they have no builders. 6. No outposts (second, smaller lairs) for now."; the owner
    (2026-11-26): "4 ok / 5 ok / 6 ok" (`lair_energy.md` 10 quotes the whole exchange). What it settles:
    - The Hollow's sense stays the owner's kept exception to "a faction knows only what its people saw", but its range
      now grows with a building: a watch spire of bone on the lair's roof gives 96 blocks plus 5 per standing block of
      its column, at most 256, in place of the free 300; breaking the column shrinks the range back toward 96, which
      reaches no starting settlement, until it grows again.
    - The lair grows its buildings by itself, one vanilla block every 5 seconds with the particles and sound of
      spreading sculk: a second Hollow-only rule beside the sense, allowed by the owner. Anyone breaks the blocks at
      their own hardness and gets vanilla drops.
    - No outposts (second, smaller lairs) for now.
    - Built on 2026-12-03 in tasks T1 to T8 (section 5, "The Hollow's energy"): energy gathered (by day, three times as
      much at night, a person's death on the lair's ground, a kill its monster carries home) and spent on monsters
      (zombie 12, skeleton 16, in place of the free respawn and the cap's +1 a day), up to two nests (each lets the
      lair keep 4 more, and new monsters come out of them) and the spire, chosen by eight rules in order. The numbers
      stay PROPOSED (BALANCE, "The Hollow's energy"). The hard defence is kept (item 14): a lair buys only zombies and
      skeletons. `war.lairEnergy` false gives the lair of before. The live check (T9, `lair_energy.md` 7.4) comes with
      the combined round, beside the arrows' T13 (section 6).
24. **No mercy mechanics** (owner, 2026-12-10, after answering the big-moves questions of item 22): "Also i dont want
    any mercy mechanics, like waitibg for someone to be ready for defense to use something, any battle resource should
    be used regardless of enemy dense condition and readiness" (verbatim, typos kept; "dense" is read as "defense").
    What it settles (the lead's reading where marked):
    - A standing rule for every fight, NPCs, heroes, lairs and bosses alike: no rule holds back, delays, softens or
      refuses a battle resource (an attack, a raid, a siege tool, a hero's move, a big move, a lair's monsters) because
      of the enemy's state: not ready, not warned, not sheltered, unable to dodge, asleep, away, newly started or weak.
    - What stays (lead's reading): fixed properties of a resource that are the same whatever the enemy does: a move's
      cast time and its visible tell (the owner asked for the magic circle and the rising sound as the warning, item
      22), costs and cooldowns (the owner asked for a day's cooldown), the player-like rules (walking, breaking at
      player speed, line of sight, knowing only what was seen) and equal treatment. A leader weighing its own chance
      of winning before it commits is its own interest, not mercy, and stays.
    - The big-moves design drops its refusals that spared targets unable to dodge (lair strikes until lair monsters
      take cover, ground strikes until NPCs can climb or jump); NPC climbing and jumping are still built, as
      player-like abilities, not as gates. The code and every design doc are audited for other such rules.
    - The audit (2026-12-10): `docs/design/no_mercy.md` (commit 7c16df3). NM1 to NM10 go, among them the first war's
      day-and-a-half gate, the lair's first-raid wait, honour sparing a fleeing hero, the factionless player's shield
      from heroes and the hero's 4 s come-back clock; the lead accepted the defaults of its calls (0.5 there). Asked
      of the owner the same day, each default standing until they answer: LC1 (does this end item 14's hard defence;
      default no), LC3 (raid a base no scout has seen; default no) and LC14 to LC18 (a leader's prudence that reads
      the scouted defence; default keep). Tasks NM-T1 to NM-T9 wait for the art round.
    - The owner's answers to those three questions (2026-12-10, verbatim, typos and spacing kept): "1 they can still
      build the defenses  and traps with what they have, and the attackers may use any tool to invade the base / 2 no
      attack without knowledge / 3 yes". The questions as sent: 1, does the rule also end item 14's hard defence
      (LC1); 2, may a faction attack a base none of its scouts has ever seen (LC3); 3, may a leader still weigh its
      chances before a raid, comparing its force with the defence its scouts saw (LC14 to LC18). What they settle:
      item 14's hard defence ends and the pairing of items 17.4 and 19 with it: defenders build their defences and
      traps at once with what they have, at the main base too, with no wait for an attacker's counter; attackers may
      use any tool to invade, so raiders may break a base's planned blocks at player speed and every attack-side
      tactic is allowed, the lead choosing the build order (that lairs may then buy any kind of monster is the lead's
      reading); no faction attacks a base it has no scout's knowledge of (item 15 stands); a leader keeps weighing its
      chances. `docs/design/no_mercy.md` is revised to match.

## 3. Architecture map (`src/main/java/com/factionclash`)

| Package | What lives there |
|---|---|
| `campaign/` | Saved campaign state and the per-base "brain". `RollCall` (what a faction knows of its members: home area, sightings, trips' expected returns, missing and presumed dead, witnesses and the `News` they carry home (deaths, lines, a member's own lines such as a level gained away), `/fc admin roll`; pure rules `logic/campaign/Whereabouts`; `docs/design/missing_npcs.md`; the council's wait for its raid's end: `FactionState.raidEndNews`/`lastParty`; the last raider to leave the party alive carries its end: `FactionState.leaveRaid`/`raidLast`, `RollCall.raidEndCarriers`; a day's remote work is planned until nightfall: `Job.tripPlanTicks(now, dayTime)`, `Whereabouts.dayShiftPlan`); `NpcRecord` keeps the faction's knowledge (`alive`, `where`) apart from the truth (`dead`, `vanished`), which only the engine reads. What a faction knows of everything else (`docs/design/knowledge.md`, the knowledge review of 2026-11-19; since 2026-11-26 focused reconnaissance, `docs/design/recon.md`): `BaseWatch` (what its people see of an enemy base: a passing look that tells where it is and that it stands, and at a lair the buildings in sight (`lairSeen`, text only, lair_energy T7), the recon sample a watch takes (the yard's 25 points in view, the soldiers and heroes in sight), ruins (`seesFall`), an enemy soldier's fall at home as a strike; `truth`, the operators' truth of a watched box) and pure `logic/campaign/Intel` (the estimate from a good, fresh focused recon: the faces counted, no prior, no losses); `Report.recon` (the kept good recon) with `reconFailedAt`/`reconFailures`/`reconSidesTried` (the back-off and the sides tried), `fallen`; `ReconOrder`/`ReconOrders` (the council's recon orders: placed, taken at home, settled; `FactionState.reconOrders`, `struckBy`, `reconUrgentAt`), `FactionDirector.raids` on `Reserve.plan` (`LAST_PLAN`: the last plan judged, for the dump and the station; `LAST_COUNCIL` with the operators' truth); `FactionState.raidPlanTicks` (the raid's plan), `raidIntel` (ruins only, home with the raid's end), `raidReconHeroes` (the heroes the launching recon saw, for `HeroRaid`); `FactionDirector.seenAtHome` (retraining and the blacksmith). `CampaignData` (SavedData, FORMAT 5), `BaseState` (one settlement or lair: centre, points, MIN/MAX work belt, `barrenUntil`, shortages), `FactionState` (reports, explored sectors, raid target, `alive`/`eliminatedAt`), `WorkplaceState` (MINE / TREE_PLOT / FISHERY / FARM / PEN / CAVE records; per-type NBT blocks keyed `mineV`, `woodV`, `fishV`; old saves convert in `load`), `FactionDirector` (needs, recruitment, retraining, war council, `FishingSpots.maintain`), `LairRuntime` (a Hollow lair's step: its ground forced once a server start, roll call, gathering, its sense (`senseRange`: 96 + 5 per block of its watch spire's column, at most 256; `sensed`, the kept exception of `knowledge.md` 9), the threat its monsters see at home (`threat`, and `monsterDied` from `FCEvents.onDeath`; `BaseState.lastThreatAt`), the choice of what to spend on (`spend`, the full choice `LairPolicy.decide` since task T6: defend, the garrison, a repair, the spire while nothing is sensed, a paid spawn out of a working nest or the hall, a nest, the spire on, with the reserve; a server log line per change of reason), the cap by its working nests, its raid on the nearest settlement sensed with a party by kind (`party`); `docs/design/lair_energy.md`), `LairSites` (where a lair's next nest may go: one diagonal quadrant a period, a quadrant with no site barren for a day), `LairEnergy` (the Hollow's energy: the pulse, kill energy on the ground and carried home by a monster, `FCEvents.onDeath`; pure rules `logic/campaign/LairRules`), `LairLog` (the `FC_LAIR` lines of the server log for the tools: decisions, raids, raids' ends, every lair monster's death) and `LairGrowth`/`LairBuilding` (the buildings a lair grows, one block at a time, and their saved form; plans `logic/campaign/LairPlans`, cells and records `structure/LairBuildings`), `BaseBuilder` (builds settlements and lairs; `ensureWorkplaces`), `CampaignStarter`/`CampaignManager` (a base's fall; `eliminate`: every member dies with its faction, `memberJoined` and `diesWithFaction` for one that loads later, `loggedIn` for a member player; pure rules `logic/campaign/Elimination`), `Diplomacy` (who is hostile: any two different factions; there are no pacts since 2026-11-25), `Logistics`, `Report`, `BaseZones` + `MapBounds` (walls-box zone maths, map clamp). `EnemySightings` (`docs/design/recon.md` 5.8, task R11: the enemy soldiers and heroes a faction's people saw away from their bases and the falls they saw, at home with the alarm's sweep, carried home by scouts, from a recon watch; kept in `FactionState.sightings` for the war council's reserve, pure ledger `logic/campaign/Sightings`). |
| `work/` | One `Job` per role (`Jobs.create`). `Job` = shared helpers: `goTo`, `atStorage`, survival errands, `markIdle/markBusy/idleFor`, `beforeErrand`, night rule. Big ones: `MinerJob` (+`MineSites` site search/retire/rest, `WorkSafety.mayDig`), `WoodcutterJob` (+`ForestScan`, which also holds `TreeClaims`; `Scaffold`, the dirt pillar it fells tall trees from, driven by `PillarClimb`, the climb and descent the recon scout shares; `ReconVantage`, the recon's side order and column search, recon.md 3.5; `ReconOptics`, the instrument an NPC carries, recon.md 5.9), `FishermanJob` (+`FishingSpots`), `ScoutJob` (+`StructureSightings`; its recon trip, `ReconTrip`: an order taken at home, 22 dirt kept or dug, the walk round, the pillar climb and its looks, the watch counting faces by UUID, the hold and the hits, the report told first at the station, recon.md 3.8; a spyglass from the storehouse held in hand while it watches, 5.9), `CaveMinerJob`/`CaveWork`, `TraderJob`, `BlacksmithJob`, `BuilderJob`, `HaulerJob`, `CookingJob`/`ChefJob`/`SmelterJob`. `BlockWork` = player-speed breaking (`Breaker`), reach, wear. `Workplaces` = claim/held/release (role-aware holder check). |
| `logic/` | Pure, unit-tested rules (no Minecraft classes): `SpiralMine` (shaft + branch geometry), `MinePlanner` (which layer next), `MineSiteRules`, `LegacyMine` (old hut-mine maths, migration only), `TreeShape`, `ForestRules`, `FishingWater`, `EscapeRoute`, `StructureRules`, `Zones`, `CaveSurvey`, `NpcHunger`, `Ledger`, `FoodPayment`, `AffixRoller`, `XpLevels`, `StuckRecovery`, `ScoutRules`, `Pads`; `logic/campaign/Whereabouts` (the roll call's states, waits, trip plans (a raid's plan, a miner's shift), the edge band, lines), `logic/campaign/ReconOptic` (the recon scout's instruments as rows of data: the eyes 72 and the vanilla spyglass 96, never behind a tech level; Phase 6's binoculars and drones come as rows with one; recon.md 5.9), `logic/campaign/Intel` (the war council's estimate of an enemy base since focused reconnaissance: `Recon` (the faces
counted by UUID, their power, the heroes seen, the yard's coverage and middle, the watch, the vantage, the scout, the
instrument), `good`, `usable`, `estimate`, the kept recon's merge and back-off (`ReconFile`); two thirds in whole
soldiers (`twoThirds`), the counter-attack's 3 to 2 (`threeToTwo`), the party rule (`partySize`)), `logic/campaign/ReconRules`
(the order window, priority, back-off, the urgent gap and quiet, the second scout's need, the side order, the vantage band
and the column ranking, the climb, the watch's perch and hold, the candidate filter and the verdict), `ReconWatch` (the
watch's accumulator: points, middle, faces by UUID), `Reserve` (the plan: the count, the share, the soldiers seen away, the
heroes known, the lines), `Sightings` (the ledger of enemy soldiers and heroes seen away: newest per face, the fallen,
age, the cap, the attribution); `Whereabouts.raidTurnHomeAt` (when the party on the spot turns home by the council's
plan), `Whereabouts.reconPlan` (a recon trip's plan). |
| `npc/` | `FactionNpc` (the entity: inventory, hunger, gear, affixes, role changes release workplaces; hooks a hero overrides (A11 adds `travelHelper`, `travelBusy`, `travelTicketRadius`, `ticksSinceHurt`): `withdrawsToRecover`, `regeneratesNaturally` (a hero heals by its boss reset, not its food bar), `fightsBareHanded`, `needsRoleTool`, `takesStoreWeapons`, `takesShield`, and since A4 `fightsLikeSoldier`, `jobIgnoresCombat`, `rangedFighter`, `meleeLeash`, `kiteDistance`, `skirmishes`, `holdsDistance`, `leashCentre` (where the leash is measured from: a hero caught in a fight far from home uses where it began); `senses` is blindness's 5-block sight), `NpcNavigator` (travel/ARRIVED/MOVING/FAILED, stall and no-progress watchdogs, danger-zone waypoints; a hero's `TravelHelper` runs its links and flights, and is asked before a trip fails), `NpcPathNavigation` (its `GateEvaluator` is what a hero's evaluator extends), `DigOut` (digging/bridging/pillaring out when stuck; `perched` also knows a bare pillar), `NpcRole`, `ToolKind`. |
| `structure/` | `BaseLayout` (settlement blueprint: 49x49 walls, gates W/E, grove pad W, 10-block landing E, `WORK_AREA_WEST/EAST`), `Blueprint`, `Terrain` (level/skirt pads), `SiteFinder` (base sites), `MineLayout` (per-level mine geometry, `nearStairs`), `TreePlotLayout` (legacy fences only), `LairLayout`, `LairBuildings` (a lair's spire and nests in the world: block states, cells in growth order, records, roots read from the world), `ProjectLayouts`. |
| `combat/` | Goals and rules: `CombatRules` (who is hostile, `sameSide`: the same faction), melee/ranged goals, `CivilianFleeGoal`, `CreeperEvadeGoal`, `WithdrawGoal`, `Alerts`. `Pursuit` (per NPC: a target it cannot walk up to: work through a `logic/ReachPlanner` plan or wait out of reach), `Reach` (what a fighter may break or build), `HeroAbilityGoal` and `HeroThrowGoal` (a hero's moves and its thrown basic attack, A3), `HeroTargetGoal` (a hero's target: focus, protects, no attack tokens, A4), `StunnedGoal` (holds a stunned mob, A4) and `HeroHoldGoal` (holds a hero in a stagger, a phase transition, its intro or a flinch, A6a/A6b), `HeroEscapeGoal` (runs a hero from a lost fight on foot, its `Movement` hook ready for A12, A6b), `OpenGateGoal` (fence gates on a fighting NPC's path; `npc/NpcPathNavigation` makes them passable while fighting), `KillCredits` with `KillCreditEvents` (kill credit for every receiver, HEROES_V2 6.17: each one's newest enemy push or blow for 15 s, a push as a hit of 0 in its combat tracker, the last-attacker refresh, the credit at a death; pure rules `logic/hero/KillCredit`). Lethal terrain (T1 and T3, 2026-11-19): `TerrainEdges` (what a push would carry anyone into, read from the blocks, the ring of edges round a receiver, a safe cell), `EdgeSense` (per NPC and hero: the pushers near and the path cost of a cell with a lethal edge at its back; pure rules `logic/combat/EdgeSafety`), `LavaEscapeGoal` (out of lava at once), `TerrainSurvival` (Fire Resistance and the water landing, neither while stunned; the poured water saved with the NPC). The pushers an `EdgeSense` reads: every one sets the reach, the four lines read are heroes first, then the nearest (`EdgeSafety.keep`). |
| `npc/Quiver` (arrows, `docs/design/arrows.md`) | An NPC's arrows are the arrow stacks in its backpack, as a player's are in its inventory (no quiver item, no slot; the old one-arrow slot `FactionNpc.ammo` holds only a hero's bound kit arrow, never used up). `kind` (special, plain, never: from the effects a shot applies), `has`/`draw` (what an archer would shoot at this target, special first, never one that would help it), `cost` (vanilla's `useAmmo` rule: one arrow, or nothing for Infinity with a plain arrow, whose shot is then `CREATIVE_ONLY`; `free` names such an arrow, `minecraft:arrow` only), `rangedWeapon` (its bow or crossbow: in hand, else the best in its backpack), `loadBlocks` (a crossbow load it would not shoot blocks it, as a player's), `touch` (every faction NPC picks up the arrows it touches by a survival player's rule, every 10 ticks from its own tick), `armForFight` (the sidearm drawn while dry and the bow taken back; an empty hand, a bow or sidearm broken, takes up the other), `shootable` (the arrows the base's count and the hire count). The keep rule (`GuardJob.keep`), restock, the raid stock stop (`RAID_STOCK`), the sweep after a fight and the sidearm a ranged soldier takes (`GuardJob.sidearms`) live in `GuardJob`; the arrow order, flint from gravel and the sidearm order in `BlacksmithJob`; the trip's arrow budget in `TraderJob`; the base's arrows (`Logistics.Resource.ARROWS`, `Logistics.arrowTarget`, `arrowShortage`) in `campaign/Logistics`; `FactionState.arrowStats` (fired, ran dry, picked up, crafted, bought) in the dump and `sim.py`'s `arrows` line. |
| `logic/combat/ArrowRules` (arrows, unit-tested by `ArrowRulesTest`) | The pure rules of arrows that are used up, with no Minecraft classes: the take and the raid reserve, the quiver target, the restock trip by the stock last seen, an arrow's kind and draw order (never Harming at the undead), the blacksmith's crafts, the target that never stalls the ranged hire (`effectiveTarget`, `rangedCap`), the flint session, the trader's budget (`tradeBudget`, `TRADE_BUY_MAX` 128), the ranged hire, the sweep's safety, spare sidearms and the sidearm order, the run for arrows mid-fight, the spent raider, a raid party's shares and each pick's effective tier, the shortage line with its hysteresis and its clauses (what the blacksmith and the trader can do), and the defaults the config keys start from. Every rule is read by the game. |
| `combat/ResupplyGoal` (arrows task T7) | An archer or crossbowman out of arrows in a fight runs to its storehouse stand for more, as a player archer would, at the withdrawal's priority (2): no arrow it would shoot at its target, fewer than its quiver, within 32 blocks of the stand in its home area, the storehouse had arrows when it last looked, no enemy within 4 blocks (`ArrowRules.resupplyRun`, `GuardJob.wantsResupply`); it takes its quiver at the stand and goes back to its target. A run that finds nothing it would shoot is not made again for that target until it has an arrow for it again; one that does not reach the stand in its time is not tried again for a while. Otherwise the archer fights with its sidearm (`Quiver.armForFight`). |
| `campaign/LairRuntime` and the Hollow's energy in the game (`docs/design/lair_energy.md`, tasks T2 to T7) | A Hollow lair's step each director period (`LairRuntime.step`, also called by GameTests with their own `t` and `dayTime`): its ground forced once a server start, the roll call, the pulse and the kills carried home, the threat (`threat`, and `monsterDied` from `FCEvents.onDeath`), the sense (`senseRange`, `sensed`), the choice and what it pays for (`spend`: buy a monster out of a free spawn point, `grow`, save), the raid and its party by kind (`raid`, `party`, `endRaid`). `LairEnergy` (the pulse, kill energy on the ground and carried home by a monster, `onDeath`), `LairGrowth` and `LairBuilding` (the buildings a lair grows: `begin`, `peek` and `survey`, `step` one block in plan order with sculk's particles and sound; saved in `BaseState.lairBuildings`), `LairSites` (a nest's site, one diagonal quadrant a period, `barrenQuadrants`), `LairLog` (the `FC_LAIR` lines for the tools), `structure/LairBuildings` (block states, cells in growth order, the plan's records rebuilt at load, roots read from the world) and `ChunkLoading.forceBase` with the lair's ground. With `war.lairEnergy` false the step is the lair of before. |
| `logic/campaign/LairRules`, `LairPlans`, `LairView`, `LairPolicy` (the Hollow's energy, task T1; unit-tested by `LairRulesTest` 30, `LairPlansTest` 4, `LairPolicyTest` 19) | The pure rules of the lair, with no Minecraft classes: gain and the clamp, the kill credit, costs and the reserve, the cap and a nest's working threshold, the range and the nearest settlement sensed, the next kind and the raid party, the threat, the quadrants on the ground's circle and the site rules, what a look tells of the buildings (`seenText`); the spire's and a nest's cells in growth order (`LairPlans`); what the choice reads (`LairView`) and the choice (`LairPolicy.decide`: eight rules in order with "can't act, can't pay"; `describe` and `logDue` for the log line). |
| `gametest/Lair*GameTests` (the Hollow's energy, tasks T2 to T7) | `GameTestBases.registerLair` (a real hall at a known place with an id from the test range and the Hollow standing; its cleanup discards the monsters, removes the grown blocks and their plans, releases any forced chunk and the record) and `LairGameTests.step` (the lair's step with every other base set aside and a record-only settlement 95 blocks west, since the director runs only in a started campaign); `LairGameTests` (5: gathering, buying, kill energy, saves, the key off), `LairGrowthGameTests` (4), `LairNestGameTests` (4), `LairSpireGameTests` (3), `LairThreatGameTests` (1), `LairLookGameTests` (2), each in its own `lair_...` batch. |
| `command/` | `FCCommands`: `/fc start [radius]`, `/fc status|join|leave|base|info|map|achievements`, admin: `/fc admin dump|npcs|spawn|recruit|info|probe|mine <id>|blocks <from> <to>|destroy|raid <faction> <base>` (the last launches a raid now with the council's party, for live checks; the dump lists, per faction, each known base's recon, the recon orders, `struckBy`, the sightings and the last plan, and per scout its recon trip: recon.md 10.4, task R6; per lair its range, sense, threat, raid, buildings, last decision and monsters: `lairDump`, lair_energy T7), `/fc admin roll [faction]` (who is away, missing, presumed or known dead, beside the truth, and the news carried). |
| `config/` | `FCConfig` (NeoForge common config; sections campaign, movement, survival, achievements, workplaces, recruitment, war). |
| `info/`, `net/`, `client/` | Station/info screen text (`BaseInfo`; `warLines`: the council's last plan in the faction's words, the open recon orders, each enemy base's recon, the strikes and the sightings, never the operators' truth), map payload (`MapPayload` marker kinds: … VILLAGE 7, PILLAGER_OUTPOST 8, WOODLAND_MANSION 9, STALE flag 16), client screens (`MapScreen`, `InfoScreen`). |
| `gametest/` | `FCGameTests` (all GameTests), `GameTestBases` (register an isolated test base, clean-up), and one class per hero task or live check (`Hero*GameTests`; `HeroLiveCp2GameTests` holds checkpoint 2's live findings). |
| `hero/` (Heroes v2, `docs/heroes-v2/HEROES_V2.md`) | `HeroEntity` (a `FactionNpc` subclass and GeckoLib `GeoEntity`: hero id and the synced fields `DATA_HERO/ACTION/STATE/MOOD/LOCO`, hitbox from the model, kit never dropped, `FcHero` NBT), `HeroRegistry` (every `assets/factionclash/heroes/*.visual.json` read from the mod file, and since A1b the server definitions `data/factionclash/heroes/*.json` read by `HeroDefinitions`, a reload listener, with the operators' overrides from `config/factionclash/heroes/<id>.json` merged (one that would break its hero is left out) and the whole checked; `registerTransient` fixtures for GameTests with a minimal definition; a hero without a valid definition is dormant), `HeroVisual`/`HeroEntry` (what a hero looks like, where its files are, its checked definition `def`), `HeroManager` (give, release, a faction's fall (`factionFell`: its heroes die with it and are freed for good, level kept), death and revival after `heroes.reviveSeconds`, the hero's own revival block and the `revival_rite` talent, never under `heroes.minReviveSeconds`; one living entity per id, preview copies, `refreshAll` after a reload), `HeroKit` (the definition's gear as bound items), `HeroEvents`, `HeroLook` (the visual file's bone groups, face table, blink, phases, move names, chains), `HeroAnimator` (the three GeckoLib controllers, common code), `HeroTimingFiles` (the server timing files through a hero's chain). Preview fixtures: `config/factionclash/hero_fixtures/*.visual.json` on a server. Campaign record: `campaign/HeroState` in `CampaignData.heroes` (format 3); a hero's roster `NpcRecord` has `heroId`. Pure rules in `logic/hero/` (`HeroAssembly`, `HeroOverride`, `HeroLoadout`, `HeroSpeech`: what the game makes of a definition, A1b, section 5 "The game reads the hero definitions"; `HeroSize`, `HeroActions`, `HeroIdentity`, `HeroRevival`, `FaceRules`, `BlinkSchedule`, `FaceClock`, `HeroLod`, `HeroClips`, `Sway`, `MoodRules`, `HeroTimings`, `JsonTree`, `FormScale`; and the hero file format, not yet read by the game: `HeroJson`, `HeroCatalogue`, `HeroDef`, `HeroReader`, `Problems`, `HeroBalance`, `HeroRules`, section 5 "The hero file format"; format 2: `HeroReader2`, `EscapeRules`, `HeroSchemaGen`, `HeroCheckMain` for `./gradlew checkHeroes`, section 5 "Hero format 2"; the boss fight: `MoveSelector`, `Sense` and `Conditions`, read by the game since A3, `BossRules` and `Decals`, read since A6a, and `EscapeRules`' runtime half, read since A6b (its `Escape` from start to end), section 5 "The boss rules"; the ability core (A3, section 5 "The ability core"): `MovePlan` (a move's wind-up, hit ticks and recovery), `MoveTiming` (A5: speed, the playback step, the scaled plan with its class minimums, interrupts), `BossRules`' `Engagement`, `Phases` and `HurtLedger.remember` and `Decals`' packing and growth (A6a, read by the game), `UseLedger` (the slot caps per use and receiver), `StatusBook` (marks, damage over time, stats, shield, freeze, and since A4 stun, its immunity, taunt and dispel), `EffectRouting` (who receives each effect, which moves the engine runs), `FormGeometry` (cones, lines, volleys, leaps, dashes, knock-back and pull); control and behaviour (A4, section 5 "The control, passives, states and behaviour"): `PassiveBook` (triggers, cooldowns, the loop guard), `TargetRules` (target choice and spacing), `SummonRules` (summon caps); mobility and work mastery (`MobilityRules` and `LeapSolver` read by the game since A10; the rest not yet):
`MobilityRules`, `LeapSolver`, `FlightPlanner`, `HeroLinks`, `WallEntry`, `WorkMastery`, section 5 "Mobility and work
mastery"); the ability core in the game (A3): `HeroCombat` (a hero's fight runtime: its move selector, energy gained and spent, ability power, the running move from wind-up to recovery, saved cooldowns), `HeroForms` (who a form reaches), `HeroEffects` (the effects), `HeroDamage` (element damage types, the factors, `heroes.maxHit`, the hurt cooldown cleared and restored), `HeroStatus` (a data attachment from `HeroAttachments` on any living entity) with `HeroCombatEvents`, `HeroSenses` (fills a `Sense` from the world), `HeroUse` (one use and its ledger), `entity/HeroProjectile` and `entity/HeroZone`, with `combat/HeroAbilityGoal` and `combat/HeroThrowGoal`; control, passives, states and behaviour (A4): `HeroStates` (format 2's states), `HeroPassives` (passive firing and forms), `HeroSummons` (summoned helpers), `HeroTalents` (v1's base abilities as talents), `HeroControlEvents` (a stun's cancelled player actions, the taunt factor, summons' events), with `combat/HeroTargetGoal` and `combat/StunnedGoal`; the move runner and format 2's forms and effects (A5): `HeroCombat` (`timingFor`: a move's frames from its clip in the timing files, its `DATA_ACTION` code and speed; `interrupt`, the `stagger` hook, `poiseDamage`, the counter, the barrier, decoys; waves and rain impacts as flights), `HeroMoveEvents` (the counter's catch, the knock-back interrupt, unblockable hits, a broken guard), `entity/HeroDecoy` (the `decoy` add; its look is A7's), `HeroTimingFiles.registerTransient` (a GameTest's own timing file); the boss controller's first part (A6a): `HeroBoss` (the engaged enemies and the fight clock, the hurt cooldown per attacker, the incoming path with the per-hit cap and poise, the parry, the stagger's hold, phases and their transitions, the out-of-fight healing and re-arm), `HeroBossEvents` (the damage event's cap, the parry on the shield event), `HeroTelegraphs` (the decals sent to the players near, their budget and clears; `net/HeroDecalPayload`), with `combat/HeroHoldGoal`; the boss controller's second part (A6b): `HeroBoss` (the intro, the soft and hard enrage, the event weak points, the arena sample and the unreachable give-up, the winning side of a death, reactions counted), `HeroEscape` (escape or last stand at runtime from `EscapeRules`, the refuge, cornered, the stay away), `HeroBossBars` (the boss bars and intro titles for the players near, `fled` and `fallen`, the ultimate's darkening), `HeroRewards` (XP orbs and the `hero_crest` at a death), `HeroBossEvents` (snowball, water bottle, bell, light, critical hit, heart attacked, favoured hurt, base lost), with `combat/HeroEscapeGoal`; the sound engine (S2, `docs/heroes-v2/SOUND.md` 15 "S2 as built"): `HeroSounds` (every event of `assets/factionclash/sounds/hero_sfx.json` registered at its fixed range in the mod constructor, the server player with its companion queue and notifications to those who see the bar, every server hook of SOUND.md 7, a play recorder and per-fixture sound maps for GameTests), `HeroLocalSounds` (common code only the client calls: GeckoLib sound keyframes, their companions, the voice blips from the synced `DATA_LINE`), the hero's steps, hurt and death sounds in `HeroEntity`, pure `logic/hero/SoundIndex` and `VoiceLine`; `HeroCombatLog` (the opt-in combat log, `-Dfactionclash.heroCombatLog=true`); the mobility engine (A10, 15.2 "A10 as built"): `HeroMovement` (one per hero, ticked before vanilla's AI and travel: the level-scaled attribute modifiers of `MobilityRules`, jumps, leaps solved by `LeapSolver`, air jumps, wall kicks, the mantle, climbing and clinging through `HeroEntity.onClimbable`, gliding, flight with stamina, the bursts, air poise and the downing, `DATA_LOCO`, `FcHero.mobility`), pure `logic/hero/MovementRules`, the `wings` controller in `HeroAnimator` and the mount bone in `client/hero/HeroModel`; navigation with mobility (A11, 15.2 "A11 as built"): `HeroGroundNavigation` (the hero's navigation: its path's links by node index, the follower that walks to a link's start and lets `HeroMovement` take it, dead links for 10 minutes) with `HeroNodeEvaluator` (the gate-aware evaluator plus `HeroLinks`' links over a loaded-chunks-only grid, the links' costs and the berth round hostile bases), `HeroTravel` (a flyer's travel flights for `NpcNavigator` through `npc/TravelHelper`: the mode per waypoint, the cruise layer, the forward probe, the landing, the ground fallback, the 5x5 ticket), `HeroEntity.getMaxFallDistance` (its safe fall); the fight's mobility (A12, 15.2 "A12 as built"): `HeroFightMobility` (aerial windows, dives, reach flights, the strike from a link, the reach clock), `HeroRaid` (a raid's way in over the walls, its goal inside, home; `wallsClosedTo`: no link over the target's wall before a way over it is chosen), `HeroEscapeMovement` (an escape's movement), pure `logic/hero/FightMobility`, with `combat/HeroRaidGoal`, `HeroComeBackGoal` and `AirborneHeroTargetGoal`; commands in `command/HeroCommands` (`/fc hero list\|info\|check\|reload`, `/fc admin hero give\|release\|revive\|preview\|lineup\|pose\|health\|poise\|escape\|target-state\|mobility`); GameTests in `gametest/HeroGameTests`, `HeroLookGameTests`, `HeroDefinitionGameTests`, `HeroAbilityGameTests`, `HeroControlGameTests`, `HeroMoveGameTests`, `HeroBossGameTests`, `HeroEndGameTests`, `HeroSoundGameTests`, `HeroReviewGameTests` (the review of A3-A6 and S2, with the sixteen-hero tick timing of `HeroEntity.tickStats`), `HeroLiveCheckGameTests` (the faults the combat engine's live check found) and `HeroMobilityGameTests` (A10, in the 32 x 24 x 32 `mobility_field` template) and `HeroNavigationGameTests` (A11, the same field; flight tests need `skyAccess = true`), `HeroFightMobilityGameTests` and `HeroRaidGameTests` (A12; `gametest/GameTestFilter` runs a few by name), `HeroMobilityReviewGameTests` (the review of A10-A12: saves mid-flight, mid-dive, on a wall and mid-escape, a raider with no way out, the fall after an air jump, a failed link left dead, a phase crossed in the air, sixteen heroes navigating), `HeroMobilityLiveGameTests` (the faults the mobility live check found: the chimney link, the mantle, a glide on a ditch's lip, a flyer in a pit); the asset checks are unit tests (G7): `src/test/.../logic/hero/HeroAssetCheck` (the Java mirror of `tools/herogen/assets.py`), `HeroAssetsTest` and `BuiltinHeroesTest`, run alone with herogen's own checks by `./gradlew verifyHeroAssets`. The hero kill feed (2026-11-19, 15.2 "Shipped heroes, kill credit and the kill feed, mobility polish"): `HeroKillFeed` (vanilla's death-message words with each name's faction for every death of a hero and nothing else, the owner's scope of 2026-11-19; `fellAway`: the one line of a hero that died unloaded with its faction; `showDeathMessages`; the hero's server-side `getDisplayName` names it in a player's vanilla death message; player-side only, no campaign code reads it), `HeroEntity.creditKill`, with `gametest/HeroKillFeedGameTests`; `HeroMovement.afterTravel` (a touch-down's clip on its own tick) and the `WINDED` rest, with `gametest/HeroMobilityPolishGameTests`. Terrain is a weapon (2026-11-19, 15.9 "T1 and T3 as built"): `HeroEdgePlay` (per hero, owned by `HeroCombat`: the ring of edges round its target, the walk round to the far side, a grab's aim), pure `logic/hero/EdgePlay` (edges with the receiver's immunities, the pick's factor read by `MoveSelector`, the walk round's clock, the throw's tries), `HeroCombat.safeHop` and the dash's `burnAhead`, `HeroManager.safeCellNear` (a death outside the overworld keeps no `fellAt`: it rises at home), with `gametest/HeroTerrainGameTests` and the round's review in `gametest/HeroTerrainReviewGameTests`. Explosive moves (2026-11-19, 15.9 "T2 as built"): `HeroBlasts` (a move's blast: vanilla's `Level.explode` with interaction `MOB` and a damage calculator that hurts and pushes nobody, the detonation's empty entity list, `heroes.explosiveBlocks`, the blast log; the own-side distance the pick reads), called at each blast point of the runner (`HeroCombat`, `entity/HeroProjectile`, `entity/HeroZone`), pure `logic/hero/Blasts` (the reach, vanilla's ray rule, where a move blasts, the own-side factor read by `MoveSelector`), the format's `HeroDef.Explosive`, with `gametest/HeroExplosiveGameTests` (the fixture `fixture_bomber`). How to see a hero in game: section 4, "Seeing a hero in game". |
| `logic/leader/` (Heroes v2 F4, not yet read by the game) | `Personality` (`t_eff`, the 20-point rule, noise, compatibility), `Temperaments` (Appendix A, affinity, the rules' flags), `LeaderBiases` (every director knob of `HEROES_V2.md` 5.5; neutral equals today's constants), `LeaderDraft`, `FactionNameGen`, `Palette` (Lab, delta-E, nearest dye, chat and bar colours), `BannerDesign`, `BaseStyles` (Appendix B), `Talents` (7.2's tier numbers). Section 5, "The leader rules". |
| `client/hero/` | `HeroModel` (files and the animation chain with missing files dropped, `_fallback` for a missing model; after the animation pass: head look, face, flinch, ears, chain sway, bone visibility, LOD), `HeroRenderer` (face-frame UV shift, sash tint, layers, `-Dfactionclash.heroRenderStats`), `HeroFace`, `HeroClientState`, `HeroGlowLayer`, `HeroItemLayer`, `ClientHeroVisuals` (a resource pack's hero visual files become preview fixtures on the client), `HeroDecalRenderer` (A6a: telegraph decals drawn from `net/HeroDecalPayload`, growing over the wind-up), `HeroLoopSounds` (S2: a channel's `loop` and the glide's wind as tickable sounds following the hero; installed by `client/ClientSetup`). HEROES_V2 15.2 "A2 as built". |
| `tools/` (repo root) | `sim.py` (drive a server over RCON, print campaign summaries), `rcon.py`, `days.sh`, `setup_server.sh`, `gen_assets.py`, `rolltrack.py` (logs every change of the roll call beside the truth during a live campaign, the war record and, since task R6, the focused reconnaissance in `recon.jsonl` and `recon.log`; since lair_energy T7 the lairs in `lair.jsonl` and `lair.log`), `warcheck.py` (reads a `rolltrack.py` folder: launches and their basis, the leak test, the roll call, the recon sections of `docs/design/recon.md` 10.4, and the lairs). |
| `libs/maven/` (repo root) | Vendored GeckoLib 4.9.3 (the hero models' animation library; jar, POM, `.module`, a hand-written `maven-metadata.xml`, `LICENSE-geckolib.txt`). The build reads the group `software.bernie.geckolib` only from here and embeds the jar (jar-in-jar). Hashes in section 5. |

## 4. Campaign verification (do this for any behaviour change)

GameTests cannot show real terrain, real structures or multi-day economies; every significant change so far was
checked on a dedicated server, and several real bugs were only found there.

```bash
./gradlew build -x test                                   # builds build/libs/factionclash-0.1.0.jar
tools/setup_server.sh /path/to/server                      # installs NeoForge 21.1.209 once (needs maven.neoforged.net), copies the jar
cd /path/to/server && (nohup ./run.sh nogui > console.log 2>&1 &)   # wait for "Done (" in logs/latest.log
python3 tools/rcon.py "fc start 256"                       # new campaign, map radius 256 (prep takes ~1-2 min; log says "campaign started")
tools/days.sh /path/to/server 8 days.log                   # 8 in-game days, a full summary per day, "DONE" at the end
python3 tools/sim.py /path/to/server summary               # summary of the current state at any time
python3 tools/rcon.py "stop"
```

- The server uses seed 20261107, RCON port 25575, password `fctest` (`rcon.py` defaults). `/tick sprint` runs the
  game as fast as the CPU allows (~100-200 ticks/s; one in-game day ≈ 2-4 min). Delete `config/factionclash-common.toml`
  in the server folder to get fresh config defaults (an existing file keeps old values, e.g. `groveSize = 8`).
- `sim.py` summary: per faction (alive, NPC roles, reports, raids), per base (stock, every workplace with its
  levels/fields, recruitment line), status histogram of all NPCs, recoveries (stuck-recovery count; a high number
  on one NPC means it is stuck somewhere). `/fc admin dump` writes `world/factionclash_dump.json` and an `FC_DUMP`
  JSON line into `logs/latest.log` each time (good for tracking an NPC across days).
- Debugging an NPC: `python3 tools/rcon.py "data get entity <uuid>"` shows its saved job state (`FcJob`), status,
  position. `/fc admin mine <id>` logs a mine's levels and plan window; `/fc admin blocks x1 y1 z1 x2 y2 z2` logs a
  block map. For a stuck loop, a temporary `LOGGER.info` guarded by a `-D` system property (added to the server's
  `user_jvm_args.txt`) is the fastest way; remove it before committing.
- Old-save migration: keep a copy of a world from before a format change and load it with the new jar.
- Screenshots: `build.gradle` has a `clientViewer` run (a real client that joins `localhost:25565` as "Viewer",
  offline mode). With the server up: `Xvfb :99 -screen 0 1280x720x24 &`, then
  `DISPLAY=:99 ./gradlew runClientViewer &`; once "Viewer joined the game" is logged, use RCON (`op Viewer`,
  `gamemode spectator Viewer`, `execute as Viewer run fc join <faction>`, `tp Viewer x y z yaw pitch`,
  `execute as Viewer run fc info` / `fc map` to open the screens) and capture with `DISPLAY=:99 import -window
  root shot.png`; the game window is the 854x480 box at (213,120) of the 1280x720 screen. To catch an NPC mid-task (a
  scout on its recon pillar), run the game faster with `tick rate 60`, poll `fc admin dump` for the moment (a scout whose
  `recon` has phase `PILLAR`), then `tick freeze` (the viewer still moves; `tick step 60` advances it a little) and `tp
  Viewer x y z facing x y z` for each angle; `tick unfreeze` and `tick rate 20` after (recon.md 18's screenshots).
- **Watching the roll call** (deaths far from home, `docs/design/missing_npcs.md` 14): `python3 tools/rolltrack.py
  <server> <out_dir> 8 &` polls `fc admin dump` every 8 s and writes `<out_dir>/events.log`: each change of a member's
  record (`where`, `alive`, `expectedBy`, `since` beside the truth `dead`, `vanished`, `witnessed`), each crossing of a
  home area's edge with the trip's farthest point, news carried and dropped, heroes' deaths and revivals (touch
  `<out_dir>/STOP` to end it). `fc admin roll [faction]` and `sim.py`'s `roll` line give the same at a glance. To make
  the cases happen: `kill <uuid>` far away (unseen) or beside a member (a witness); a member held alive far away with
  `data merge entity <uuid> {NoAI:1b}` inside a barrier box (missing, then presumed dead; `NoAI:0b` and it walks home
  and rejoins); `fc admin raid <faction> <base>` with `fc admin hero raid <id>` for raids.
- **Watching the war** (what a faction knows, `docs/design/knowledge.md` 12): the same `rolltrack.py` run also writes
  `<out_dir>/war.log` (each change of a council's line with `[truth: ...]`, each launch with the report its estimate
  rested on and the soldiers truly in the target's walls, each raid's end, each report delivered or changed),
  `war.jsonl` (one record per poll) and `chat.log` (the faction lines, stamped with the game day). `python3
  tools/warcheck.py <out_dir> [from_tick] [to_tick]` reads it: the launch table (basis "recon N% day D", the count and
  the reserve, the truth, the raiders out and dead; a launch with no focused recon is a FAILURE but for an operator's
  raid, labelled "by order"), the leak test (every garrison departure of 3 or more with the other councils' estimates
  of that base round it), the members reported missing or presumed dead beside the truth, far miners' expected
  returns, the cave surveys with the explorer's place, fighters keeping a target more than 24 blocks off, and members
  frozen on one spot with a moving status.
- **Watching the recons** (`docs/design/recon.md` 10.4, task R6): the same `rolltrack.py` run writes `recon.jsonl` (one
  "poll" record per poll with every faction's recon orders, strikes, kept recons, sightings and last plan, every scout's
  recon trip, and the truth of each base: its soldiers in its walls box and its own soldiers away, its heroes home and
  away; each `FC_RECON` line of the server log as a "log" record: an order's end, a side given up and why, a watch's
  end with the truth of the target's box at its last sample, who hurt the scout and its holds; a "launch" record with
  the plan launched on and the truth then) and `recon.log` (the same for a reader). `warcheck.py` adds the orders
  (placed, taken, the wait, how they ended, scouts lost), every focused look (side, pillar height, instrument, coverage,
  good or blind, counted beside the truth, why it ended, the holds; the coverage histogram, the misses, the recons above
  the truth), the sides given up and the targets never seen well, the scouts attacked (a guard of the watched yard must
  be 0) and pillar blocks left, the plan at each launch beside the truth away and the sightings by source, and each
  faction's longest gap without a launch and why. `sim.py`'s summary has a `recon`, a `plan` and a `scout` line. To see a
  spyglass in use without a geode: put one in a faction's general chest (a settlement's centre plus (-13, 0, -16): `item
  replace block x y z container.0 with minecraft:spyglass 1`); its next scout sent to a settlement takes it. Stop the server cleanly (`save-all flush`, then `stop`): a hard kill leaves
  the region files ahead of the campaign data (the knowledge live check lost a day that way).
- **Watching the lairs** (`docs/design/lair_energy.md` 4.5 and 7.4, task T7): `fc admin dump` gives each lair its
  state, read without changing anything (`lairRange`, `lairSensed`, the threat, the raid, each building's
  `standing`/`planned`, `works`, `complete` and the spire's `column`, the last decision, each counted monster with its
  place, `onGround` and raid, or `loaded: false`). The server log gets one `FC_LAIR {json}` line per decision line,
  raid launch (the party by UUID and kind), raid end (`why`: fell, target_gone, no_raiders, timeout; the survivors)
  and lair monster death (place, on the ground or away, raid, the killer: player, hero, npc, mob or none; an
  operator's `/kill` marked `generic`). The same `rolltrack.py` run writes `lair.jsonl` (a "poll" record per poll and
  each `FC_LAIR` line as a "log" record) and `lair.log` (STATE lines on a change, DECIDE, RAID, RAID END, DEATH);
  `warcheck.py`'s "lairs" section gives each lair at the first and last poll, its decisions by reason, each raid with
  its party, end and each raider's fate (died where and by whom, alive at the end and home by a later poll, or
  unknown), and every death with a tally by place and killer. `sim.py` prints a lair line under each lair
  (`lair 6: mobs=5/5 energy=18 range=176 spire=16/32 nests=42/53! decide=brood sensed=1 threatened=no raid=1 away=1
  unloaded=2`; "!" a nest that does not work). For raids in a short run, lower `war.lairRaidIntervalTicks` in that
  server's config only; `fc admin raid <faction> <lair id>` sends a council's raid on a lair.
- `/locate structure minecraft:pillager_outpost` (or `#minecraft:village`, `minecraft:mansion`) via RCON finds
  structures to test scouts; a scout can be teleported next to one (`tp <uuid> x y z`) and back home to deliver.
- **Seeing a hero in game** (Heroes v2; the art pipeline's `test_rig`, Natsuho Komezaki and Hinae Shirasuzu ship:
  `fc admin hero give natsuho_komezaki ember_legion`, `... hinae_shirasuzu ...`, the same commands as for the test rig below). With the server up and a
  campaign started (`fc start 256`): `python3 tools/rcon.py "fc admin hero give test_rig ember_legion"` puts the
  campaign's hero at Ember's spawn point (from RCON; a player operator gets it beside them, `[pos]` anywhere in the
  overworld); `fc hero info test_rig` prints where it is (operators and its own faction only) and its sheet; `fc hero check test_rig` checks
  its definition (`data/factionclash/heroes/test_rig.json`) now and `fc hero reload` applies a changed one, or an
  override in the server's `config/factionclash/heroes/test_rig.json` (for example `{"title": "the Campaign Model"}`), to
  the hero at once. Its lines go to the server log as `[Heroes] test_rig says (event): ...`. Join with the Xvfb
  viewer as above, `op Viewer`, `gamemode spectator Viewer`, `tp Viewer <x> <y+1> <z-4> 0 10` to stand in front of it.
  For screenshots: `execute as Viewer at Viewer run fc admin hero lineup` stands display copies of every hero (and of
  the preview fixtures) 4 blocks in front of the viewer, facing it; `fc admin hero pose test_rig base walk` walks it in
  place, `pose test_rig action attack.1 [speed]` swings, `pose test_rig mood <mood>` (12 moods), `talk on`, `phase 2`,
  `weapon drawn`, `pose all clear` undoes it all; `fc admin hero lineup clear` removes the copies. Add
  `-Dfactionclash.heroMarkers=true` to the server's `user_jvm_args.txt` for the server side of the hit timing; the
  `clientViewer` run already logs markers and render times. The style fixtures need their files built first (section 5,
  "The hero client model"). F3+B shows the hitbox (1.82 blocks for the test rig). To try a slice kit on it, write the fixture's
  fields (all but `id`, `art`, `animations` and `format`, and `"leader": {"eligible": false}`) from
  `src/test/resources/heroes/slice/<hero>.json` as the override `config/factionclash/heroes/test_rig.json` and run
  `fc hero reload` (the combat engine's live check wore Natsuho's and Hinae's kits this way). `-Dfactionclash.heroCombatLog=true`
  in `user_jvm_args.txt` logs every move a hero starts and every hit it deals and takes (`[Heroes] combat ...`: who, the
  amount sent, what the boss rules let land, poise, health); off by default. To record what the client hears, start the
  viewer with `ALSOFT_DRIVERS=wave` and `ALSOFT_CONF` naming a file with `[general] drivers = wave` and `[wave] file =
  <path>.wav` (OpenAL Soft's Wave File Writer); with subtitles on, the screenshots show what played. A first-person
  camera turned by `tp Viewer ... facing entity <uuid>` and `xdotool click 1` land real player blows on a hero within reach.
  Its mobility (A10): `fc admin hero mobility test_rig` prints its state and stamina; `... jump`, `leap <x y z>`, `takeoff`,
  `fly <x y z>`, `land`, `glide`, `climb <north|south|east|west>`, `airjump`, `down` drive it by hand (a slice kit's
  `mobility` block in the override gives the test rig a flyer's or a climber's moves). Since A11 its trips use its
  links and a flyer's flights by themselves; `fc admin dump` (and `sim.py`'s `moves` line under each living hero) counts
  the links it took by kind and those that failed, its flights and how they ended, its downings and its stuck
  recoveries against the workers' mean. `/fc admin raid <faction> <base>` launches that faction's raid at once (its
  council's party) and `fc admin hero raid <id>` adds the hero. The mobility live check's way of watching a hero move
  (an x11grab recording of the viewer, a follow camera by RCON `tp ... facing entity` 20 times a second, a 10 Hz poll
  of `fc admin hero mobility` and the position, the viewer's `[Heroes] ... base` lines naming each clip it plays, a
  leveled course with a trench, walls and a shaft with a glass side) is described in `HEROES_V2.md` 15.2 "Mobility
  in game". One hero id that wears several kits by override shares one escape window: after one kit's escape, the
  next kit makes its last stand for 10 minutes.

## 5. State at handoff (branch head after commit 9ee3f4a + this handoff)

- 139 unit tests, 94 GameTests, all green. Download jar rebuilt; SHA-256 on README line 13.
- After the tall-trees change (scaffold pillars, request 6), its review fixes and the live fixes from its campaign check:
  **145 unit tests, 108 GameTests**, all green; jar rebuilt (SHA-256 on README line 13). Checked in a fresh 14-day
  campaign with 21 hand-grown trees (`docs/design/notes/tall-trees.md` → "Live check"): 13 hand-grown tall trees and,
  over days 7 to 13, 29 tall regrown trees felled from pillars 1 to 19 high, no log or dirt left, no woodcutter hurt
  or fallen, a restart mid-pillar resumed. Three faults found there are fixed: vines on giant jungle trunks, a branch
  end in the wall margin, and a suffocation from an instant Regrowth.
- Final 8-day fresh campaign (results in README "The final check"): 11 self-chosen mines, all shafts reached the
  diamond layer through aquifers; 104-247 trees felled per base; all fisheries on real water; scouts reported a real
  village (2 traders) and, when placed by an outpost by hand, the outpost; 4.6-10.4 ms per tick.
- An old-format world (day 19 of an earlier campaign) loaded and converted: hut mine levels migrated and worked on,
  fences taken down, fishing spots moved off the farm.
- **GeckoLib vendored and embedded** (Heroes v2 task A0, 2026-11-12, `docs/heroes-v2/HEROES_V2.md` 4.2). Downloaded
  once from `https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/` (HTTP 200) into
  `libs/maven/software/bernie/geckolib/geckolib-neoforge-1.21.1/4.9.3/`. Checked after the download, all equal to the
  values the design recorded and to the published `.sha1`/`.md5` files:
  - `geckolib-neoforge-1.21.1-4.9.3.jar`: 634,531 bytes, SHA-1 `5cfe835472a5c5457ae9ac192d9d7b317454d5ac`,
    SHA-256 `20a1995e4074f387ff549e2c57ea79dd7d41ee83c6afb9dd6a6e840e592d1c47`, MD5 `ddb8a5ef680c3a1df09ef98dc8b7c116`
    (its `.module` file lists the same SHA-1, SHA-256 and MD5);
  - `.pom`: SHA-1 `1584949c103cdc35f1cc4f74943a43be2b06210e`, SHA-256
    `eedbe316a4139d5e3bee192dde83eda793a26a1b3c9e91810dbb9ee22c95207f`;
  - `.module`: SHA-1 `dac3d3e8823ea8008a8216269416a776f8d62bc0`, SHA-256
    `620d417479935e29fc6b8474a653824853b3f543bbdea206d3adb0216d9f2b7d` (no dependencies in any variant);
  - `maven-metadata.xml` is hand-written (lists only 4.9.3); `libs/maven/LICENSE-geckolib.txt` and
    `src/main/resources/META-INF/licenses/geckolib-LICENSE.txt` are the jar's own `GECKOLIB_LICENSE` (MIT).

  Re-check with `sha256sum libs/maven/software/bernie/geckolib/geckolib-neoforge-1.21.1/4.9.3/*`. Versions:
  `geckolib_version=4.9.3` and `geckolib_version_range=[4.9.3,4.10)` in `gradle.properties`; the mods.toml template
  (`src/main/templates/META-INF/neoforge.mods.toml`) requires `geckolib` in that range on both sides. The mod jar
  carries `META-INF/jarjar/geckolib-neoforge-1.21.1-4.9.3.jar` (byte-identical to the vendored one, 0.63 MB of the
  jar's 1.64 MB). Verified: 174 unit tests and 137 GameTests green (one earlier run lost
  `soldiersLeaveThePenThroughTheGateAfterALongFight`, the known flake of `docs/design/notes/combat-unreachable.md`,
  while a server was starting beside it; the next two runs passed); a dedicated server from `tools/setup_server.sh`
  with only our jar in `mods/` logs `Found mod file "geckolib-neoforge-1.21.1-4.9.3.jar" [parent: factionclash-0.1.0.jar,
  locator: jarinjar ...]` and lists `GeckoLib 4 4.9.3 (geckolib)`; the Xvfb `clientViewer` loads GeckoLib and joins
  it. In development runs (`runClient`, `runClientViewer`, `runGameTestServer`) GeckoLib comes from the classpath (the
  vendored jar), not from inside our jar; only an installed server or client uses the jar-in-jar copy. GeckoLib's
  log line `Reference map 'geckolib.refmap.json' ... could not be read` appears in both and is harmless (NeoForge runs on
  Mojang's names, so no reference map is needed). The download jar (README line 13) was not rebuilt for this: it has no
  GeckoLib until the next release.
- **The hero entity** (Heroes v2 task A1a, 2026-11-12; `HEROES_V2.md` 15.2 has the as-built notes). A hero is a
  `factionclash:hero` entity: a faction NPC that counts as one soldier of the role its weapon style fits (the test rig's
  katana: swordsman) for needs, garrison and war council, is never drafted into a raid party or retrained, fights with
  that role's basic attacks and a bound kit weapon, and has a hitbox from its model (test rig 1.82 blocks; floor 1.2,
  cap 1.98). Only the art pipeline's `test_rig` exists so far; operators give it with `/fc admin hero give test_rig
  <faction> [pos]` (from RCON it appears at the base's spawn point). **191 unit tests and 145 GameTests** (8 new: the
  registry, synced fields, size, the raid rule, uniqueness, a fight, saving and death/return). Checked on a dedicated
  server built by `tools/setup_server.sh` (fresh world, `fc start 256`): the registry logs `Heroes: 1 loaded (test_rig)`
  with no problems; the test rig, given to Ember, killed a summoned husk (`slain by Test Rig` and Ember's Monster Hunter
  advancement credited to it); after `save-all` and a restart it was back with the same UUID and kit; `/kill` gave
  "has fallen ... returns in 10:00", no sword on the ground, `/fc hero list` "returns in 9:58", and
  `/fc admin hero revive` brought it back as a new entity (one hero entity in the world throughout); `release` removed
  it. The Xvfb viewer drew it next to a swordsman with hitboxes on (F3+B): `docs/screenshots/hero_test_rig_a1a.png`
  (bind pose; the phase-2 halo still shows until A2 sets bone visibility). `docs/factionclash-common.toml` was
  regenerated (new `[heroes] reviveSeconds`). The download jar was not rebuilt (heroes are not playable yet).
  Six full GameTest runs, with the art workflow's Python jobs loading the machine: three green (the last two on the
  final code), three lost one or two combat tests that ran with no hero batch beside them (batches run one at a
  time): `soldiersHoldOutOfReachOfAPlayerTheyCannotReach`, `soldiersLeaveThePenThroughTheGateAfterALongFight` and
  `soldiersDoNotKeepBreakingABlockThePlayerPutsBack` (known flakes, `docs/design/notes/combat-unreachable.md`), and
  once `aGuardWaitingOnAMonsterTurnsToAnIntruder` (the guard was still in CHASE, not HOLD, at its tick-100 check; not
  seen failing before; watch it).
- **The hero client model** (Heroes v2 task A2, 2026-11-12; checkpoint 1 "pipeline alive" with A0 and A1a; `HEROES_V2.md`
  15.2 "A2 as built"). Heroes animate: three GeckoLib controllers (`hero/HeroAnimator`: base from how the hero moves,
  action from `DATA_ACTION` with the timing files' blends, secondary), a face that blinks, talks and shows 12 moods
  (`client/hero/HeroFace` on pure `FaceRules`/`BlinkSchedule`/`FaceClock`), the faction-tinted sash, the glow mask,
  vanilla tools in the hands, phase looks and LOD. **230 unit tests and 149 GameTests** (39 and 4 new). Checked in the
  Xvfb viewer against a dedicated server from `tools/setup_server.sh` (the A1a world): the test rig idles, walks
  (forced with `/fc admin hero pose test_rig base walk`), swings (`hit` logged at animation tick 10.36-10.72 for the
  file's 10.00, at 1x and 2x), blinks (caught in a frame burst), shows all 12 moods, talks, takes each faction's
  sash colour, holds a pickaxe and mines, shows the phase-2 halo and glowing eyes (day and night) and drops its
  `fine_` bones beyond 20 blocks; the art pipeline's six style fixtures stand beside it in a lineup. Screenshots and
  GIFs: `docs/screenshots/hero_a2_*`. Screenshot tools: `/fc admin hero preview|lineup|pose` (operators; previews are
  display copies the campaign never counts). To show the style fixtures: build them into a scratch folder with the
  art pipeline's own `build.build_files(id)` / `build.write_files(files, root=...)` (a short Python script with
  `tools/herogen` on its path; nothing there is edited), copy their `visual.json` files to the server's
  `config/factionclash/hero_fixtures/`, zip the `assets` folder with a `pack.mcmeta` (format 34) into
  `run/resourcepacks/` and add it to `resourcePacks` in `run/options.txt`. The `clientViewer` run now logs hero markers
  and render times (`factionclash.heroMarkers`, `factionclash.heroRenderStats`). Found in the viewer and fixed: a
  restarted action was dropped on its first frame (GeckoLib still reports the previous clip as finished), and
  offsets added after GeckoLib's pass built up frame after frame (GeckoLib leaves a bone its setters marked as
  changed; heads slowly turned round). Measured 0.84-2.3 ms per hero render on the software-GL viewer.
- **Checkpoint 1 checked in game** (2026-11-12; `HEROES_V2.md` 15.2 "Checkpoint 1 in game"; images in
  `docs/heroes-v2/previews/game/cp1/`). On the A1a world's dedicated server with the Xvfb viewer (window resized to
  1280x720 with `xdotool windowsize`; `run/options.txt`, which git ignores, set to `fovEffectScale:0.0`, `bobView:false`,
  `maxFps:260`, so the spectator camera's FOV is exactly 70): the test rig and the six style fixtures stand, walk, run, swing, blink, show
  12 moods, talk, take four sash colours, hold tools, a torch and a shield, drop `fine_` bones beyond 21 blocks, stay drawn
  at the screen edge, die lying flat and return, and survive a restart. The G2 fidelity test passed: game and preview
  silhouettes within one pixel in three poses and three views (frozen with `tick freeze`/`tick step`; the server
  pushes no entity updates while frozen, so move or tp a hero before freezing). Five Java fixes: `v.fc_dhip` set
  (`logic/hero/FormScale`), no GeckoLib death roll, face planes keep their true normals, left-hand items mirrored as a
  left hand, a teleport is not running (`HeroClips.TELEPORT_STEP`); the server logs timing-file hits under
  `-Dfactionclash.heroMarkers=true` (add it to a test server's `user_jvm_args.txt`). **233 unit tests, 149 GameTests.**
  Software-GL frame rates: no hero 10 fps, 1 hero 7-9, 16 heroes 5-7, 64 heroes 4-6 (a loaded 4-core machine).
- **Review of A0-A2 and checkpoint 1** (2026-11-12; `HEROES_V2.md` 15.2 "Review of A0-A2"). An adversarial review of
  everything since `67317d8`, GeckoLib read in the decompiled 4.9.3 jar (Vineflower is in the Gradle cache:
  `java -jar ~/.gradle/caches/modules-2/files-2.1/org.vineflower/vineflower/1.10.1/*/vineflower-1.10.1.jar <jar> <out>`).
  Fixed: `/fc hero info` showed every player an enemy hero's position and its home's coordinates (now operators and its
  own faction only); a hero saved during its death animation came back as a dying copy that revived its record, so the
  hero never returned (a dead or dying copy is now discarded on joining); per-frame allocations in the render path
  (chain lookups, the visibility plan, resource ids, the glow mask, the Molang supplier, the base candidates; now
  cached); `give` from another dimension; a preview's death announced to its sash faction; and, seen in the viewer,
  the campaign hero flipping between walk and run several times a second at its ordinary pace (now a 0.20 band and a
  6-tick hold, `HeroClips.PaceGate`). Tests strengthened: uniqueness on the chunk-load path
  (`ServerLevel.addLegacyChunkEntities`), the dead copy, a real blow for the 5 s weapon rule, three new unit tests;
  four sabotage checks each caught. Re-checked in the Xvfb viewer (lineup, walk, swing, moods, weapon bones, the hero's
  own walking, `/fc hero info` typed by a non-operator in and out of Ember). Confirmed: no client class on the server
  path, synced ids, face UVs over the baked texture size, GeckoLib scaling the blend with the speed (the checkpoint's
  2x hit excess is frame timing), old worlds, the director rule. Checkpoint 1 stands. **236 unit tests, 149 GameTests.**

- **The hero file format** (Heroes v2 task F1, 2026-11-13; `HEROES_V2.md` 15.2 "F1 as built"; the format is
  `docs/heroes/HERO_FORMAT.md`, "v1"). Seven pure classes in `logic/hero/`, with no game code reading them yet:
  `HeroJson` (a JSON reader that keeps lines and columns, forgives comments, trailing commas, code fences and a
  byte-order mark, and refuses the rest in plain words), `HeroCatalogue` (the single source of every field, word
  list, synonym, allowlist, cap and weight), `HeroDef` (the immutable definition), `HeroReader`
  (`HeroReader.read(path, text)` or `readAll(sources, options)` gives the loaded heroes, the ids not loaded and
  every problem with file, line, field path and outcome: NOT LOADED, PART LEFT OUT, ADJUSTED or NOTE), `Problems`
  (`report()` for a `_report.txt`, `summary()` for chat), `HeroBalance` (slot caps, cooldown and passive floors) and
  `HeroRules` (damage formula, energy, growth, XP, dialogue rate, rarity draws, revival). The owner's rules are in
  it: no word of the format and no input of the arithmetic tells players from NPCs (`protects: players` reads as
  `allies`, the `target_is` kinds `player` and `npc` as `person`); every hero returns 600 s after its death unless
  its own revival seconds or the faction's `revival_rite` tier change that, never under 30 s; nothing knows a yield
  or attack tokens. **`HeroRules.heroPower` is a hook**: it still returns v1's number behind
  `WAR_POWER_IS_PROVISIONAL`; `HEROES_V2.md` section 8 has the war power the design proposes. To check a hero file
  by hand until `/fc hero check` exists (A1b): a unit test in the style of `HeroReaderTest`, or
  `python3 tools/herotool/herotool.py check <file>` for the Python reference checker (it does not know the equal
  readings). `tools/herotool/crosscheck.py` rewrites the 38 cross-check cases under
  `src/test/resources/heroes/crosscheck/` (it needs the Python `jsonschema` package). **473 unit tests, 149
  GameTests** (237 unit tests new; the GameTests passed in one run).

- **Hero format 2** (Heroes v2 task F2, 2026-11-13; `HEROES_V2.md` 15.2 "F2 as built"; the format is `HEROES_V2.md`
  section 12). Still pure logic with no game code reading it: `HeroReader` peeks at a file's `format` and reads a
  format-2 hero through `HeroReader2` (moves with classes, frames, bands, followups and the eight new forms, the
  seven new effects, states, the boss block as the owner's decisions left it, personality and the end of a fight,
  leader, talents, voice, recruit, relationships, revival, mobility); format-1 files read as before and also map to
  format 2 (`HeroDef.v2()` is never null). `EscapeRules` decides from a hero's file whether it escapes or fights to
  the death and at what health it leaves (`flee_at`); the runtime choice is F5/A12's. `HeroBalance` adds the class
  minimums, the decals, the slot caps and weights of the new forms. Removed or player-only fields (`damage_vs_players`,
  `defeat`, tokens, `target_is_player`, `on_yield`, the `yield` lines, `unlock_level`) are read and ignored or read
  the equal way, each with a message. **`./gradlew checkHeroes`** (`HeroCheckMain`, part of `check`) validates
  `src/main/resources/data/factionclash/heroes` (not there yet: C1-C4 write it, so it passes with nothing to check;
  `-PheroDir=src/test/resources/heroes/slice` checks the eight slice kits, which are test fixtures, not the authored
  heroes). **`./gradlew heroSchema`** rewrites `docs/heroes-v2/hero2.schema.json` (a test fails when it is stale).
  The format decisions F2 took on `docs/heroes-v2/notes/kit-gaps.md` are listed at its end. **613 unit tests, 149
  GameTests** (140 unit tests new; one GameTest, `aGuardWaitingOnAMonsterTurnsToAnIntruder`, failed once and passed
  on the rerun; F2 changes no game code).

- **The boss rules** (Heroes v2 task F3, 2026-11-13; `HEROES_V2.md` 15.2 "F3 as built"; the rules are section 6 and
  `MOBILITY_AND_WORK.md` 2.3-2.4, 5.1 and 7.7). Pure logic in `logic/hero/`, not read by the game yet (A3-A6 and A12
  wire it in): `BossRules` (boss health with no attacker or player count, the per-hit cap with its excess to poise,
  the hurt cooldown kept per attacker in a `HurtLedger`, poise, parry and stagger, the damage-taken windows and weak
  points, the fight clock, enrage and its +25% ceiling, phases and the rebirth, the intro, the receiver's stun
  immunity, air poise, the fight's ceiling and the 4 s reach clock), `MoveSelector` with `Sense` and `Conditions` (the
  gaps and the opening gap, the score, charges, followup strings, reactions with one roll per occurrence, the arena
  filters, the frames' class minimums), `Decals` (the ground marks as flat block-display boxes, their growth and the
  budget of 12), and `EscapeRules`' runtime half (escape or the last-stand beat under `flee_at`, a lost raid, a lost
  base, the window, cornered, the refuge, the stay away). Rewards at a death are in `HeroRules`; `HeroActions` bit 7
  is `STATE_ESCAPING`. The fight rules F3 decided are in `docs/heroes-v2/notes/kit-gaps.md`, "F3 decisions" (decal
  shapes per form, the back bonus inside recoveries only, reactions' rolls, followups' charges, postures).
  `BossRulesTest.referenceDuel` gives SLICE_PLAN criterion 15's table to the second. **674 unit tests, 149 GameTests**
  (61 unit tests new; six sabotage checks, each caught; F3 changes no game code).

- **The leader rules** (Heroes v2 task F4, 2026-11-13; `HEROES_V2.md` 15.2 "F4 as built"; the rules are sections 5,
  7.2 and 8.1). Pure logic in the new `logic/leader/`, not read by the game yet (L1-L5 wire it in): `Personality`,
  `Temperaments`, `LeaderBiases` (one method per knob of 5.5; a neutral leader gives today's constants, which
  `LeaderBiasesTest` reads from `FCConfig`, `FactionDirector` and `TraderJob`, and `leaders.personalityStrength = 0`
  is neutral whatever the leader, focus and temperament rules included), `LeaderDraft`, `FactionNameGen`, `Palette`,
  `BannerDesign`, `BaseStyles` and `Talents`. The war power of 8.1 replaces F1's hook in `HeroRules` (`heroPower`,
  `countedPower` with the soldier backbone, `defencePower` at half under half health). The eight kit sheets' leader
  numbers agree with `LeaderBiases` to the last digit; F4's decisions (a half rounds up; `sage_of_letters` and
  `warden_of_walls` beside the knobs) are in `docs/heroes-v2/notes/kit-gaps.md`, "F4 decisions". **717 unit tests**
  (43 new; seven sabotage checks, each caught; F4 changes no game code).

- **Mobility and work mastery** (Heroes v2 task F5, 2026-11-13; `HEROES_V2.md` 15.2 "F5 as built"; the rules are
  `MOBILITY_AND_WORK.md` sections 1-3, 5, 7, 8 and 9-13). Pure logic in `logic/hero/`, not read by the game yet
  (A10-A12 and L5m wire it in): `MobilityRules` (ceilings and the level power, the attribute modifiers, stamina, the
  air budget, the altitude ceilings, which rule of 5.1 holds where, the reach clock's input from engaged enemies of any
  kind), `LeapSolver` (vanilla's air physics: jumps of 1.25 / 1.84 / 2.52 / 3.54 blocks and 1.6's leaps come out of
  it), `FlightPlanner` (the cruise layer over a height function, 24-block waypoints over loaded terrain only, the
  hostile-base berth, the stuck watch, fly or walk), `HeroLinks` (jump-up, gap, drop, climb, chimney and glide links on
  a grid; who can reach whom; the strike from a link), `WallEntry` (the way over a hostile wall, the way out, the goal
  inside), `EscapeRules`' last parts (the scout's step aside, pursuers, no rewards, morale) and `WorkMastery`
  (proficiency, specialties, Presence, the caps, never virtual levels and an extra roll on one drop). The format-2
  `dive` form is in the catalogue and the validator (`dive_rule`), and `checkHeroes` prints each hero's mobility at
  levels 1, 10 and 20. F5's decisions are in `docs/heroes-v2/notes/kit-gaps.md`, "F5 decisions". **793 unit tests,
  149 GameTests** (76 unit tests new; ten sabotage checks, each caught; F5 changes no game code).

- **The game reads the hero definitions** (Heroes v2 task A1b, 2026-11-13; `HEROES_V2.md` 15.2 "A1b as built"). The
  server reads `data/factionclash/heroes/*.json` with a reload listener (`hero/HeroDefinitions`; `/reload` reads them
  again; only the mod's own heroes load), merges an operator's override from `config/factionclash/heroes/<id>.json`
  (its top-level fields replace the built-in's; `logic/hero/HeroOverride`, each problem naming the override file and
  line) and checks everything (`logic/hero/HeroAssembly`); `config/factionclash/heroes/_report.txt` is rewritten after
  every load. `/fc hero check <id|all>` checks without applying and prints the hero's sheet; `/fc hero reload` applies
  at once to the heroes in the world. A hero whose definition breaks or goes is **dormant** (plain soldier, neutral
  model, `(dormant)`; a synced flag tells clients) until a good one comes back. The entity takes its definition
  (`logic/hero/HeroLoadout`): stats with growth, **boss health at all times** (the test rig: 84 at level 1; nothing reads
  who engages it), role, kit (a fists hero holds no weapon and never fetches one), the name tag `★ Name · title
  [Fighting N%]`, lines in chat and a 3 s speech bubble with v1's rate limit (`logic/hero/HeroSpeech`), its own revival
  block and the faction's `revival_rite` tier on the 10-minute rule, never under `heroes.minReviveSeconds` (30). The war
  council counts ordinary soldiers by heads and heroes by war power (`war.heroPowerPercent`), and `sim.py` prints a
  `council` line per faction and a `hero` line per hero. The test rig's definition
  (`data/factionclash/heroes/test_rig.json`) is hand-written. New config: `[heroes]` `minReviveSeconds`, `dialogue`,
  `dialogueRadius`, `dialogueCooldownSeconds`, `defaultLines`, `speechBubbles`, `showEnergy`; `[boss] healthScale`;
  `[war] heroPowerPercent` (`docs/factionclash-common.toml` regenerated). **829 unit tests, 159 GameTests** (36 and 10
  new; sixteen sabotage checks, each caught). GameTest runs: one run lost `soldiersHoldOutOfReachOfAPlayerTheyCannotReach`
  and another `soldiersDoNotKeepBreakingABlockThePlayerPutsBack` (known flakes, `docs/design/notes/combat-unreachable.md`;
  A1b changes nothing an ordinary NPC does), and one sabotage run `secondMinerHelpsInAMineAtTheCap` (not seen before:
  watch it); a run with a fresh config and the final run on the final code passed all 159. Checked on a dedicated
  server from `tools/setup_server.sh` (fresh world, `fc start 256`, this build's jar): the definitions load from the
  jar (`Heroes: 1 loaded (test_rig); definitions: 1 loaded`); `fc admin hero give test_rig ember_legion` says its
  summoned line; `fc hero check test_rig` prints its sheet (84 health at level 1, war power 7.1); an override
  `{"title": "the Campaign Model", "stats": {"health": 30}}` applies with `fc hero reload` (90 health, the title on its
  tag); a datapack replacing `test_rig.json` with a broken file makes it dormant on `/reload` (20 health, `(dormant)`,
  the check naming the datapack's file and line) and removing the datapack brings it back; `/kill` gives its fallen
  line and "returns in 10:00", `revive` its revived line; over two in-game days (`tools/days.sh`, 5.5-6.7 ms per tick)
  it fought a Hollow raid on its base and enemy NPCs (`sim.py`: `fights[monsters=1,soldiers=3] kills=2 energy=51`,
  `fight_start` and `victory` lines in the log; no war council had a target yet, so no `council` line); after a
  restart it came back with its UUID and its saved health clamped to the definition's 84. Found there and fixed:
  `/reload` kept the overrides of the last load (one removed from the config folder stayed applied until
  `/fc hero reload`); it now reads them again. The download jar was not rebuilt (heroes are not playable yet).

- **Review of F1-F5 and A1b** (2026-11-13; `HEROES_V2.md` 15.2 "Review of F1-F5 and A1b"). An adversarial pass of the
  hero format, the pure rules and the game side against HERO_FORMAT, `HEROES_V2.md` 3.5, 6, 12 and 14.1,
  `MOBILITY_AND_WORK.md`, SLICE_PLAN 3 and the kit sheets. Clean: no Minecraft class in `logic/`, no player branch in a
  rule (the `Player` checks left in `hero/` are who hears a line, the greeting, `sim.py`'s count and the existing
  hostility test), no attack token, no yield, every number of 6.2-6.13 the code holds, the eight fixtures move by move.
  Fixed: **heroes no longer withdraw like soldiers** (they inherited `WithdrawGoal` and, with boss health, stepped back
  to eat under 30%: `FactionNpc.withdrawsToRecover` is false for a hero, GameTest
  `heroNeverWithdrawsToEatAsSoldiersDo`); **an operator's override that would break its hero is left out** and the
  built-in hero loads (`HeroAssembly`, `override_breaks`; before, a parsable but breaking override made the hero
  dormant, while an unparsable one did not); `boss.poise: 0` means no poise bar instead of a stagger on every hit
  (`BossRules.Poise.none`); unknown words of long lists (archetypes, talents, format-2 conditions and line events,
  banner patterns) name the document that lists them; a reordered file's phase NOTE names the phase by fight order
  and health share; a `dive` counts as a gap closer for the reach NOTE; two fixture details (Yugen's melee-only
  `contract`, the great brew's 2 s of rain). Every place of every slice kit and v1 example was given each of 16 wrong
  values (57,232 reads, no exception, every loaded hero sane); a fast slice of that is now a unit test. Twelve sabotage
  checks, each caught. **836 unit tests, 160 GameTests** (7 and 1 new; the GameTests passed in one run). Left open: a
  rare or common leader's third phase (6.7, L4), Ilsabet's two radii on `rime_wall` and the great brew's pick-one
  effect (content, C3-C4).

- **The ability core** (Heroes v2 task A3, 2026-11-13; `HEROES_V2.md` 15.2 "A3 as built"; HERO_FORMAT 32 phase 4
  adapted to format 2). A hero now fights with its moves: `combat/HeroAbilityGoal` asks F3's `MoveSelector` for a move
  every 5 ticks while it fights (after the fight's opening gap, against any enemy, player or NPC alike) and
  `hero/HeroCombat` runs it select -> wind-up -> hit ticks -> recovery (`logic/hero/MovePlan`; A5 plugs the timing
  files' frames, `DATA_ACTION`, speed and interrupts in at `HeroCombat.planFor`, `Run.begin` and `stopRun`). v1's
  fourteen forms and the combo (`HeroForms`, `entity/HeroProjectile`, `entity/HeroZone`, chains, physical leaps and
  dashes), the effects damage, dot, heal, shield, effect, stat, knockback, pull, ignite, freeze, cleanse, energy,
  cooldown_cut, move_self, mark and clear_marks (`HeroEffects`, `logic/hero/EffectRouting`, `Conditions` per
  receiver), element damage types and resistances (`HeroDamage`, `data/factionclash/damage_type`), the slot caps per
  use and receiver whoever it is (`logic/hero/UseLedger`), marks and statuses on any entity, saved with it
  (`HeroStatus`, `logic/hero/StatusBook`); energy is gained (ranged and thrown hits too) and the ultimate spends it;
  cooldowns, charges and energy survive a save; a `thrown` hero throws with `combat/HeroThrowGoal`. A move whose form
  or an effect is A4's or A5's is not picked yet (kit-gaps "A3 decisions" lists them per slice hero). New config
  `[heroes]` `powerScale`, `maxHit`, `maxDotPerSecond` (`docs/factionclash-common.toml` regenerated from a fresh
  server). **877 unit tests, 183 GameTests** (41 and 23 new; every effect that can land on a player is checked on an NPC
  soldier and a mock player with the same numbers; six sabotage checks in the pure rules and 22 in the game, each
  caught; the clean runs passed them all, 182 before the bow test was added and 183 after). Not yet checked on a dedicated server in a campaign (only the test rig
  ships; its one move, a dash, runs now); the GameTest server is itself a dedicated server, so no client class loads
  on the common side.

- **The control, passives, states and behaviour** (Heroes v2 task A4, 2026-11-13; `HEROES_V2.md` 15.2 "A4 as built";
  HERO_FORMAT 32 phase 5 adapted to format 2). The effects stun, taunt, dispel, empower and summon run, each the same
  on a player and an NPC (6.15): a stun holds anyone (`factionclash:stun` speed and jump modifier; `combat/StunnedGoal`
  on a mob; a player's attacks, uses, interactions, breaking and placing cancelled by `hero/HeroControlEvents`), with
  the stun immunity of F3 kept by the receiver whoever stunned it, and interrupts a hero's wind-up; a taunt binds a
  mob's target and halves anyone's damage to others; blindness cuts an NPC's ranges to 5 blocks. Format 2's states
  (`hero/HeroStates`), passives with the loop guard (`logic/hero/PassiveBook`, `hero/HeroPassives`; world hooks answer
  on the hero's next tick), plain vanilla summons (`hero/HeroSummons`, `logic/hero/SummonRules`). Behaviour:
  `combat/HeroTargetGoal` (`logic/hero/TargetRules`: focus, protects, aggression radius, **no attack tokens**), the
  leash by aggression, the skirmisher's step back, a melee hero's held keep distance; a worker-duty hero is that
  worker (its role, tool and job) and still fights like a soldier, alarms call heroes of any duty (new `FactionNpc`
  hooks `fightsLikeSoldier`, `jobIgnoresCombat`, `rangedFighter`, `meleeLeash`, `kiteDistance`, `skirmishes`,
  `holdsDistance`, `senses`; ordinary NPCs answer as before); v1's base abilities as their five talents at home
  (`hero/HeroTalents`); combat XP (kills, ultimates, healing others, days, raids) and growth; telegraph poses; the ground
  leap and dash checked at drops and walls. Heroes still never withdraw. New config `[heroes]` `summons`, `xpRate`
  (`docs/factionclash-common.toml` regenerated from a fresh server). **911 unit tests, 203 GameTests** (34 and 20 new;
  every control checked on an NPC soldier and a mock player; 7 sabotage checks in the pure rules and 23 in the game,
  each caught). Left open: format-2 forms and effects with `DATA_ACTION` and a state's bones (A5), the boss triggers
  and decals (A6), summons' looks (A8), heroes on raids (so the won-raid XP waits, L4/A12). Not yet checked on a
  dedicated server in a campaign (only the test rig ships; A4 changes only its target choice there).

- **The move runner** (Heroes v2 task A5, 2026-11-13; `HEROES_V2.md` 15.2 "A5 as built"; SLICE_PLAN 2 "Move runner"). A
  move's wind-up, active part, recovery and hit ticks now come from its clip in the hero's timing files (the one its
  `DATA_ACTION` code names through the hero's animation chain; the clip's `hit` markers are the hits), else from its own
  frames; `DATA_ACTION` gets the move's code (`move.<slot>` by its `visual.json` list, `ultimate`, `ultimate.awakened`) on
  the tick its wind-up starts, and the hit lands exactly the wind-up later. Speed from Haste, Mining Fatigue, Slowness
  and the `attack_speed` stat, held to the class minimums and rounded down to a `DATA_ACTION` step, so clip and plan
  agree (`logic/hero/MoveTiming`). Interrupts: a stun, the stagger hook A6a completes, a knock-back over 0.5 in a
  wind-up (not through super armour or an ultimate), a broken channel (2 s recovery), an escape, death, a lost target
  (charge kept). Format 2's forms (charge, wave, rain, sweep, grab, counter, barrage beside A3's combo; the `dive` waits
  for A12) and effects (guard_break, poise, silence, tether, barrier, spawn_add with server-side decoys whose look is
  A7's, call_guards), `breaks_guard` and `unblockable`; triggers `on_counter`, `on_stagger`, `on_add_died`. Every move of
  the eight slice fixtures now runs. No new config. **937 unit tests, 224 GameTests** (26 and 21 new; the counter, the
  grab, the wave, the guard break, the barrier, the tether and the unblockable hit each checked on an NPC soldier and a
  mock player with the same numbers; 6 sabotage checks in the pure rules and 24 in the game, each caught; the three
  known flakes did not show). GameTest facts learned: a mob with `setNoAi(true)` does not move by its velocity (its
  `travel` needs effective AI), a hurt's last damage source is forgotten after 40 ticks, a mock player's own
  `teleportTo` goes to its fake client (use `moveTo`), and a new fight empties a hero's poise bar. Left open: the decals,
  the per-hit cap, poise from hits and the stagger's hold (A6a); the decoy's look and soldiers targeting decoys (A7); the
  `dive` (A12); a state's shown and hidden bones (still need a synced state slot). Not yet checked on a dedicated server
  in a campaign: only the test rig ships, and its one move has no clip, so it plays as before.

- **The boss controller, part one** (Heroes v2 task A6a, 2026-11-13; `HEROES_V2.md` 15.2 "A6a as built"; section 6 as one
  mode). A hero's fight now runs on its engaged enemies (a blow in the last 15 s or its target, within 32 blocks, of any
  kind) and ends 10 s after the last (`hero/HeroBoss`, `logic/hero/BossRules.Engagement`); vanilla's half-second hurt
  cooldown is kept per attacker, so six soldiers' blows all land (`HeroEntity.hurt`); every hit from an attacking entity
  is capped at 12% of its maximum after the damage-taken windows (stagger +25%, recovery +15% and +15% from behind, a
  transition's -50%), the excess and the weapon's factor going to poise (`HeroBossEvents`); a parry adds 25; full poise
  staggers it (the move interrupted, `stagger`, 2.5 s held by `combat/HeroHoldGoal`, stars); phases begin at their
  thresholds with a transition between moves (super armour, a hazard-aware shockwave on everyone near, the line, the face,
  `phase.N`, `DATA_STATE`'s phase that the renderer reads, `on_phase`, then the phase's stats, state and adds) and re-arm
  out of a fight while it heals 1% of its base health a second after 30 s; heavy, area and ultimate wind-ups send ground
  decals to the players within 32 blocks, drawn and grown by the client (`hero/HeroTelegraphs`, `net/HeroDecalPayload`,
  `client/hero/HeroDecalRenderer`; no block displays, no access transformer). New config `[boss] telegraphDecals`
  (`docs/factionclash-common.toml` regenerated). **945 unit tests, 231 GameTests** (8 and 7 new; the cap, the hurt
  cooldown, the stagger, the parry, the shockwave and the fight clock each with an NPC soldier and a mock player; 7
  sabotage checks in the pure rules and 20 in the game, each caught). Two A5 GameTests changed with the rules:
  `counterAbsorbsMelee` strikes after the arrows' hurt window, `channelBreaksAfterItsShare` uses two blows under the cap.
  GameTest facts learned: a move forced from a test callback lands its wind-up + 1 tick later (its first step is the next
  tick); a still (no-AI) mob's own tick slows its velocity by 2% (spawn what a test pushes before the pusher to read the
  push itself); a soldier lowers a shield it has no reason to raise (give it an archer target to raise it); clearing a
  hero's `invulnerableTime` no longer resets its hurt cooldown. Left open: A6b (reactions, the event weak points, enrage,
  the intro, the bar and title, `fled`/`fallen`, rewards, hooks), the `rebirth`, A12's downed window, S2's sound cues; the
  decals not yet seen on a real client; not yet checked on a dedicated server in a campaign (only the test rig ships).

- **The boss controller, part two** (Heroes v2 task A6b, 2026-11-13; `HEROES_V2.md` 15.2 "A6b as built"; section 6 as one
  mode, no yield). Reactions read any target (an NPC soldier's raised shield draws the answer a player's does; log line
  `[Heroes] reaction <id> <when> -> <move>`); the event weak points (a snowball or water douses: a fire hero's state ends
  or a water-hater flinches, -10% dealt; a bell rung near stuns 1 s; an enemy's light weakens 10%; a falling critical
  from above and its own charge into a wall stagger), each caused alike by an NPC and a player (`hero/HeroBossEvents`,
  hooks in `CaveWork.placeTorch`, the miner's torches, `FactionNpc.doHurtTarget`, `BlockWork`'s breaker on a heart and
  `CampaignManager.destroyBase`); the soft enrage (180 s) and the hard triggers, ending with the fight; the arena sampled
  every 2 s and a target out of reach 30 s given up (`Pursuit.giveUp`); the intro once a day against people; the boss
  bar and intro title for the players within 32 blocks, at most 3 a player, with `fled` and `fallen`
  (`hero/HeroBossBars`, a vanilla `ServerBossEvent`); the end of a fight with no yield (`hero/HeroEscape` on
  `EscapeRules`: an escaping kind runs on foot from its threshold, its home stand, the 10-minute window, cornered and
  running again, the stay away; a last-stand kind says its line once and dies fighting; `combat/HeroEscapeGoal`);
  rewards only at a death to the side of the last person that hurt it (XP orbs, the new `factionclash:hero_crest` item,
  its non-kit gear; `hero/HeroRewards`); `/fc admin hero health|poise|escape|target-state`. New config `[heroes] escape`,
  `escapeAwaySeconds`, `escapeCooldownSeconds`, `[boss] bossBars` (`docs/factionclash-common.toml` regenerated). **957
  unit tests, 241 GameTests** (12 and 10 new, `HeroEndGameTests`; every rule a player can cause checked with an NPC
  soldier and a mock player; 7 sabotage checks in the pure rules and 18 in the game, each caught; three full GameTest runs
  green on the final code, none of the known flakes seen). GameTest helpers take the day's intro as played
  (`HeroBoss.introPlayedToday`) so older tests' first blows land as before. GameTest facts learned: a still (no-AI) hero
  does not fall, so set it on the ground or its senses read it airborne and no melee move is eligible; the test area is
  walled in by barrier blocks (a hero that runs must start on the far side); a mob's death comes inside vanilla's
  `hurt`, before anything after `super.hurt` runs (the killing blow's side is taken in `die`); a full GameTest run takes
  about 3 minutes here. Left open: A12's escape mobility and the lost raid, leaders (their stand, the 240 s enrage,
  `favoured_hurt` for a leader: L4), the rebirth, S2's stings, the crest's own texture; not yet seen on a real client
  (bar, title) or run in a campaign on a dedicated server (only the test rig ships).

- **The sound engine** (Heroes v2 task S2, 2026-11-13; `HEROES_V2.md` 15.2 "S2 as built", `docs/heroes-v2/SOUND.md` 15
  "S2 as built"). First the sound follow-ups of SOUND.md 16 in `tools/sfxgen` and `herosrc/sfx`: `cues.yield` renamed
  `cues.fled`, `cues.spared` reused as `cues.revived` (a hero's return), the new `cues.fallen` sting and
  `cues.last_stand` accent, `sfxgen check` refusing a yield or spare cue (242 events, 302 Ogg files, 2.09 MB; `check`
  clean; 33 Python tests: `python3 -m unittest discover tools/sfxgen/tests`). Then the game: every event of the index
  registered at its fixed range (`hero/HeroSounds`), the subtitles merged into `en_us.json` (from
  `python3 tools/sfxgen/sfxgen.py subtitles`; a unit test fails on a missing or stale key); the server plays by the slot
  rule (a move's own wind-up sound on its first tick and the class cue timed by `hit_at` on the run's clock, a server
  release, impacts, a broken channel, states, passives, weak points, the parry at whoever parried, counter, poise crack
  and break with the dizzy stars, phase, enrage, the intro with its title, `fled`, `fallen`, the last stand, ultimate
  ready, wall, decoy, barrier, a leap's landing, the revival, steps, hurt and death), with companions and notifications
  to the players who see the bar, whoever causes a cue; the client (`hero/HeroLocalSounds`, `client/hero/HeroLoopSounds`)
  plays GeckoLib sound keyframes with the index's pitch and volume, voice blips from the synced line (`DATA_LINE`) with
  the note-block fallback, and loops. Placeholder vanilla sounds of A5-A6b replaced by the cues. New config `[heroes]`
  `soundVolume`, `voiceBlips`, `telegraphCues` (`docs/factionclash-common.toml` regenerated from a fresh server). **975
  unit tests, 245 GameTests** (18 and 4 new; the wind-up timing, the parry, the stagger and `fallen` each against an
  NPC soldier and a mock player; 7 sabotage checks in the pure rules and 8 in the game, each caught). GameTest facts
  learned: a fixture's `boss.poise` from 1 to 49 reads as 50 (an ADJUSTED message), so one capped blow of 40 (about
  40 poise) does not break a bar; engage the hero before filling it (a new fight empties the bar); a test that changes
  a config value sets it back in its cleanup (`FCConfig.HERO_TELEGRAPH_CUES.set`). Left open: the owner's listening
  pass on the real client (V2); the client side has no automated test; take-off and downed wait for A10-A12, the clips'
  sound markers for C1-C4; the cue preview MP3 under
  `docs/heroes-v2/previews/sound/` still has the old names (the art workflow's folder); not yet run in a campaign on a
  dedicated server (only the test rig ships, with no sounds of its own: its class cues, the player's hurt and death and
  a note-block voice).

- **Review of A3-A6 and S2** (2026-11-13; `HEROES_V2.md` 15.2 "Review of A3-A6 and S2", `docs/heroes-v2/notes/kit-gaps.md`
  "Review of A3-A6 decisions"). An adversarial pass over the hero fight code. Clean: no player-only rule of a fight, no
  token, nothing yields, no client class on the common side, death and saves in a move. Fixed: a `self`, `ally` or
  `allies` move never started its followups (Natsuho's ultimate never went into Pounce, Tobimaru's Shadow Step never
  into Backstab, Yugen's Vanish never into Foxfire Volley); heroes regenerated from their food bar in fights
  (`FactionNpc.regeneratesNaturally`, false for a hero with a definition: the boss reset is its healing); a weak point's
  stagger could be chained into a poise stagger; the poise of the blow that opened a fight was wiped as the fight began;
  zones were blocked by shields (Hinae's answer to a shield); `to: allies` in an area move ignored the effect's own
  radius (Hinae's rite, Ilsabet's vow); a sweep's gifts to allies needed a hit; a barrier's focus staggered the hero
  through every protection and could be popped by its own `spawn_add`. Tests the old suite lacked (each found by a
  deliberate break the whole suite let through): the cap on a hero's move against a hero, the enraged gap, the
  recovery/back/iron windows read from a hit, creative players. `gametest/HeroReviewGameTests` (13); `HeroEntity.tickStats`
  times heroes' ticks (16 heroes 8 against 8: 0.06-0.10 ms a hero tick in all, 0.008-0.013 ms in the fight runtime).
  **976 unit tests, 258 GameTests.** GameTest facts learned: `setHealth` is not a hurt (a hero's reset heals at once
  unless something hurt it); the old boss tests' `noRegen` on heroes had hidden the food regeneration; a hero picks its
  own moves too, so a followup test must check the start tick (the followup starts on the tick the move's active part
  ends). Not yet in a campaign on a dedicated server (only the test rig ships).

- **The combat engine, live** (2026-11-13; `HEROES_V2.md` 15.2 "Combat engine in game"; captures, GIFs and the
  client's audio in `docs/heroes-v2/previews/game/cp2-engine/`). A dedicated server from `tools/setup_server.sh` and
  the Xvfb viewer as the player; the test rig wore Natsuho's kit (and then Hinae's) through an operator override
  (section 4, "Seeing a hero in game"). Seen on the real client: the intro title and bar, wind-ups with their ground
  decals and hits, a stagger, both phase transitions, the soft enrage, the escape in the wild (bar "fled", home on
  foot), the last stand at home (bar "fallen", XP and the crest once a day), the revival exactly 10 minutes later,
  Hinae's moves and barrier, and a soldier's shield drawing her shield reaction as a player's does; the new opt-in
  combat log (`-Dfactionclash.heroCombatLog=true`, `hero/HeroCombatLog`) showed the same numbers for an Ember
  swordsman and the player, both ways. The client's sounds were recorded (`natsuho_client_audio.mp3`). Fixed, each with a GameTest
  against an NPC soldier and a mock player (`gametest/HeroLiveCheckGameTests`) and caught by a sabotage run: a hero
  far from home never fought (its melee leash was measured from its base's centre; a fight that begins beyond its leash
  of home is now leashed to where it began, `FactionNpc.leashCentre`, pure `TargetRules.leashFromHome`); a phase
  transition's line was swallowed by the dialogue cooldown; an enrage's +15% outlived a restart
  (`HeroStatus.fightScoped`); the intro played again after a same-day revival (`HeroState.introDay`). The comment of
  `[heroes] dialogueCooldownSeconds` names every line that ignores it (`docs/factionclash-common.toml` regenerated). Two
  in-game days with `days.sh`/`sim.py` and the hero in Tide: 9.33 and 9.18 ms a tick, the hero fished, fought a Hollow
  raid's zombie and skeleton at home, no exception, no stuck recovery. **977 unit tests, 262 GameTests** (the review's
  duel, `twoHeroesFightEachOther`, now counts a hurt at any tick: it failed once, most likely after Hinae healed back to full). GameTest
  facts learned: a hero says its `summoned` line when a test spawns it, so a line the test says itself in the next
  ticks is held by the dialogue cooldown (set the clock with `HeroEntity.clock().said` instead). Left for the owner:
  five basic soldiers kill a slice hero in about 10 s (section 6); the listening pass and screenshot session (V2).

- **The asset checks in Java** (G7's Java side, 2026-11-13; `HEROES_V2.md` 15.2 "G7 Java side as built").
  `HeroAssetCheck` (test sources, `logic/hero`) is the Java mirror of `tools/herogen/assets.py`: one method per Python
  function with the same messages, strict JSON as Python reads it, PNGs as Pillow's RGBA, ticks rounded half to even,
  values printed as Python prints them. `HeroAssetsTest` (28) checks every `assets/factionclash/heroes/*.visual.json`
  hero's model, textures, look file, animation and timing files and definition (built-in, else the slice fixture);
  breaks temporary copies of the test rig's files (a marker 3 ticks late, 120 cubes more, eye frame 4 erased or
  skin, and nine more); tests each rule; runs the eight slice kits against the style libraries; and, where python3 has
  NumPy and Pillow, compares every message with herogen's own `assets.check_committed` on 17 sets of files (identical).
  `BuiltinHeroesTest` (4): every shipped definition loads clean as the game loads it, ids unique and their file names,
  the gender rule, the slice four and four. `./gradlew verifyHeroAssets` runs both, then `herogen build --check --all`
  and `herogen check --all` where Python can (not in `check`; about three minutes). The rig's numbers are constants
  held to `herosrc/rig/rig_v3.json` by a test. A new hero's art is checked as soon as its `visual.json` lands: if the
  art workflow is midway (a source without its built files, or files without their timing), `herogen build --check`
  and `HeroAssetsTest` fail until it finishes. **1009 unit tests, 262 GameTests.**

- **The mobility engine** (Heroes v2 task A10, 2026-11-14; `HEROES_V2.md` 15.2 "A10 as built"). Heroes move
  superhumanly on vanilla's own physics (`hero/HeroMovement`, ticked before vanilla's AI and travel; pure
  `logic/hero/MovementRules`): `MobilityRules`' level-scaled modifiers (every feature from level 1, the numbers growing
  to full at level 20), jumps, leaps solved by `LeapSolver` over the real blocks behind a 0.3 s crouch tell (a GameTest
  measures the real arc: the solver's apex, length and ticks within 0.03 blocks and a tick), air jumps, wall kicks, the
  mantle, climbing at the ladder rate and clinging, gliding (opened by itself over a 4-block drop), flight with stamina
  (take-off tell, landing, the descent at 25%, the glide down when empty), the runner's sprint and the charger's charge
  while travelling, air poise from 5.3's counters and the downing (a stagger in the air is a downing), the fight's air
  budget and ceiling counted from engaged enemies of any kind; `DATA_LOCO` drives G10's clips, the wing loops and the
  mount bone; `cues.takeoff`, `cues.landing`, `cues.downed`. Every format-2 hero has its archetype's mobility when its
  file has none (the test rig is a leaper I now). New config `[heroes.mobility]` (`docs/factionclash-common.toml`
  regenerated); `/fc admin hero mobility <id> [action]` drives it by hand until A11 (navigation) and A12 (fights) do.
  **1022 unit tests, 278 GameTests** (13 and 16 new; 14 sabotage checks in the game and 5 in the pure rules, each
  caught). Found by the existing suite and fixed: air poise counted a hero lifted by a blow's knock-back as airborne, so
  four quick blows "shot down" a hero on the ground (`escapingHeroFleesAtThresholdFromNpcsAndPlayer` saw its escaper
  downed and cornered once); air poise now counts only the hero's own airtime. Not yet seen on the real client (the
  one-shots, wings and mount) nor run in a campaign (only the test rig ships).

- **Navigation with mobility** (Heroes v2 task A11, 2026-11-14; `HEROES_V2.md` 15.2 "A11 as built"). A hero's path
  search (`hero/HeroNodeEvaluator`) adds `HeroLinks`' links where a worker's step fails, and a gap over a ditch 2 deep;
  the follower (`hero/HeroGroundNavigation`) walks to each link's start and `HeroMovement` takes it on vanilla's physics
  (new: `jumpUp` with its air jumps, `descend` down a face (the new climb-down link), `chimney`), a failed link dead for
  10 minutes; a flyer flies a trip's waypoint when `FlightPlanner.mode` says so (`hero/HeroTravel`, `npc/TravelHelper`):
  the cruise layer over loaded, ticking terrain, the forward probe (it rises in place under an overhang), a take-off
  only under open sky (a roof or a canopy: it walks out first), a legal landing near the destination, a 5x5 ticket, and
  the ground fallback (the edge of loaded terrain after 3 s, stuck in the air, a fight, low stamina), its failures
  counted with the trip's. Walls are terrain for heroes; soldiers and workers keep `NpcPathNavigation` (a static
  GameTest); `DigOut` only when no link or flight helps; `Pursuit`'s paths have the links (a ledge enemy, an NPC or a
  player, reached at once). **1025 unit tests, 295 GameTests** (3 and 17 new; 16 sabotage checks, each caught). Campaign
  (four days, the test rig in Tobimaru's and then Ambrose's kit with scout duty): no stuck recovery for the hero on any
  day against the workers' mean of 1.2-4.9; a flyer's flights ended stuck 8 times of 21 on day 2, all inside one
  building with a 4-high ceiling, so a trip's take-off now needs the sky over it and a climb rises in place under an
  overhang; day 4: 20 flights, 9 at their landing, none stuck or at the edge; 4.8-6.9 ms/tick with 48-71 NPCs. GameTest
  facts learned: a test field's barrier roof is the heightmap's top unless `skyAccess = true`, and its barrier walls are
  where unloaded terrain would begin, so the edge test marks the far half unloaded through
  `HeroTravel.unloadedForTests`; `NpcNavigator.travel` with a reach of exactly 1.0 can end a trip on the neighbouring
  cell and use a stuck recovery for the last block (use 1.5 in tests). Not built: the scaffold pillar's climbing variant
  (L5m), the strike from a link and reach flights (A12). **A known flake, not A11's**:
  `escapingHeroFleesAtThresholdFromNpcsAndPlayer` (A6b) fails about once in 15-20 runs with "did not run". Its wild
  escape point lies past the platform's north barrier wall when a blow knocks the hero north as it breaks off. The hero
  then runs along the wall on partial paths, is cornered after 3 s, and walks back to fight where it started. Twenty
  to thirty copies of the test in one run (a temporary generator, removed) failed this way about as often on the
  branch head without A11 (2 of 52, 3 cornered) as with A11's code (3 of 52, 4 cornered). The test needs an open side
  to run to; rerun it once, like the other known flakes.

- **Mobility in combat** (Heroes v2 task A12, 2026-11-18; `HEROES_V2.md` 15.2 "A12 as built"). Fights use the mobility:
  aerial windows chosen like a move (`hero/HeroFightMobility`, pure `logic/hero/FightMobility`), the `dive` form with
  touch-and-go chains, reach flights and the strike from a link onto a pillar, the 4 s fight-reach clock (a flyer lands,
  a walker comes back through `combat/HeroComeBackGoal`), the raid ceiling; raids over walls (`hero/HeroRaid`,
  `combat/HeroRaidGoal`: `WallEntry`'s way in only with a way out, one goal inside, home after); the defenders
  (`combat/AirborneHeroTargetGoal`, the alarm 16 up with the approach sighting and the home hero, soldiers holding under
  an airborne hero); escape with the whole mobility (`hero/HeroEscapeMovement` through `HeroEscapeGoal`'s Movement hook)
  and the lost raid's escape. **1034 unit tests, 311 GameTests** (9 and 16 new; 13 sabotage checks, each caught; the
  final full run green, the one before it showed the known flake `stunStopsPlayerLikeNpc` and two measuring flakes of
  A12's own tests, fixed). Found by the wall escape test and fixed (15.2 "A12 as built"): a `move_self` hop "back" with
  no target hopped behind the hero's facing (now away from the blow that set it off), the link follower let vanilla jump
  at a link's landing for a tick at every new path, the escape searched paths from the air, and soldiers ran round under
  a hero in the air instead of holding. Heroes join a raid only through `/fc admin hero raid <id>` until L4's draft. Not
  built: a flyer's scouting circle on a raid, shutting a gate an intruder opened, a breakable gate; no campaign check
  yet. To run a few GameTests: `JAVA_TOOL_OPTIONS=-Dfactionclash.gametestFilter=heroraid,herofight ./gradlew
  runGameTestServer` (names contain a word). GameTest fact learned: the mock player (`HeroAbilityGameTests.player`)
  skips `ServerPlayer.tick` and never counts its hurt cooldown down, so after its first hurt only a harder blow lands; a
  test where several attackers hit it counts the cooldown down itself (`CombatReachGameTests`, A12's pillar test).

- **Review of A10-A12** (2026-11-18/19; `HEROES_V2.md` 15.2 "Review of A10-A12"). Found and fixed, each with a GameTest
  in `gametest/HeroMobilityReviewGameTests`: a hero saved in flight came back hovering with nothing to land it, one
  saved in a dive hung in the air for good on vanilla's saved `NoGravity`, one saved clinging hung on its wall for good
  (now: a powered landing, a climb down its face, `NoGravity` cleared on load); a save ended an escape and forgot whom
  the hero fled (`FcHero.escape` now); a raider whose way in was the gate climbed the wall anyway by its links into a
  yard it could not leave, or was hopped through the wall by the stuck recovery while it pressed against it (now no link
  over the target's wall before a way over is chosen, `HeroRaid.wallsClosedTo`, and it goes in only through a gate that
  opens, waiting outside while all are shut); a phase transition began in the air, so a flyer never landed first (now it
  waits while the hero is up in a fight flight); an air jump kept the fall before it; no test checked that a failed link
  is left dead. Sixteen heroes navigating: 0.050 ms a hero tick. **1034 unit tests, 320 GameTests** (9 new). Three
  breaks no test catches yet are listed in the review note (the bow answer, `travelBusy`, the 10 s wait after a stuck
  flight). Still to do: a campaign day with a slice kit since A12, and the client side of A10-A12 in the viewer.
- **Mobility in game** (2026-11-19; `HEROES_V2.md` 15.2 "Mobility in game",
  `docs/heroes-v2/previews/game/cp2-mobility/`). The test rig in Natsuho's, Tobimaru's and Ambrose's kits on a dedicated
  server with the real client: the crouch tell and leap, climbs with the mantle, the cling, wall kicks up a shaft, a
  trip flown home with its take-off and landing, the exhausted glide, Broom Dive with a touch-and-go, a downing by
  arrows, a raid over Grove's wall while the soldiers went for the gate and the lost raid's escape back over it, an
  escape from a player's blow over a trench and a wall the player could not follow, each clip the one `DATA_LOCO` names.
  Fixed, each with a test: a chimney link never touched a wall in a 1-2 wide shaft (it air-jumped, fell back and came
  out by DigOut and the stuck hop), the mantle never ran at the top of a climb, a glide opened for a tick on a ditch's
  lip, a flyer in a pit in an aerial phase never took off to come back, a raid's rally fell inside its target's walls on
  a diagonal approach (`HeroMobilityLiveGameTests`, `ZonesTest`). New operator hook `/fc admin raid <faction> <base>`.
  Two campaign days: 124 and 162 ticks a second sprinting (8.05 and 6.14 ms a tick), the hero 28 links (5 failed) and 2
  stuck recoveries against the workers' mean of 7.41, Grove taken by Stoneguard's council raid, no mod exception. A
  GameTest fact learned: the test world's clock runs on through two game days in a full run, so a test whose steps span
  a day boundary sees a new day (`bossBarShownInAnyFightNearAPlayer` failed once that way and now allows for it). **1035
  unit tests, 324 GameTests.**
- **Natsuho and Hinae ship; kill credit and the hero kill feed; mobility polish** (2026-11-19; `HEROES_V2.md` 15.2
  "Shipped heroes, kill credit and the kill feed, mobility polish"). Their definitions
  (`data/factionclash/heroes/natsuho_komezaki.json`, `hinae_shirasuzu.json`) are their slice fixtures and the kits of
  their art sources, held equal by `BuiltinHeroesTest`; until L4 an operator gives them to a faction (`fc admin hero
  give <id> <faction>`), and they serve as A1b built (war power, duty, defence, revival). Kill credit for everyone
  (`logic/hero/KillCredit`, `combat/KillCredits`): a death by terrain within 15 s of an enemy's push or blow is that
  enemy's kill, a push is a hit of 0 in the receiver's combat tracker, its last attacker is refreshed while it falls,
  burns or swims; a hero's terrain kills count. The hero kill feed (`hero/HeroKillFeed`): every death a hero is in, in
  vanilla's words with factions, to all players, following `showDeathMessages`; a player's own death message is the
  feed's line. Mobility polish from the live check: no ride loop after a landing, `move.downed` on the downing's
  touch-down tick, a dive's touch-down with its landing, the winded rest of an exhausted flyer (2.2), no move on a reach
  flight (3.7, 7.4; the kit sheet already said so). New config `[heroes] killFeed`, `killFeedMonsters`
  (`docs/factionclash-common.toml` regenerated). **1046 unit tests, 335 GameTests** (11 and 11 new; twelve sabotage
  checks, each caught). GameTest fact learned: NeoForge's `FakePlayer` never dies (its `die` does nothing), so a test of a
  player's death uses a mock that runs the death event itself (`HeroKillFeedGameTests.mortal`), and it counts its own
  hurt cooldown down. Not yet run in a campaign on a dedicated server with the two heroes and a real client's chat.
- **Terrain is a weapon, and the defence** (2026-11-19; `HEROES_V2.md` 15.9 T1 and T3, "T1 and T3 as built";
  `docs/design/breaching.md` 8, X5). A hero's pushes land at full strength wherever they send an enemy (the cut toward
  a hazard is left only for its own side), the phase shockwave pushes only enemies, and the AI aims them: pure
  `logic/hero/EdgePlay` reads the edges round its target as that target can be hurt by them (lava, the void, a deadly
  drop; fire, magma, powder snow, thorns, a shorter drop), doubles a push move's score toward a lethal edge, walks the
  hero round to the far side (at most 3 s, then 10 s off that target) and aims a grab's throw at the nearest one; a hop
  of its own stops short of a hazard and a charge short of lava; a `where_it_fell` revival rises on the nearest safe
  cell. The defence, one rule set for NPCs and heroes: the edge sense (`logic/combat/EdgeSafety`, `combat/EdgeSense`: a
  path costs more through cells with a lethal edge at their back on the line from a pusher near, 6 blocks with a hero
  among them, else 4), `LavaEscapeGoal`, Fire Resistance and the water landing (`combat/TerrainSurvival`). The push's
  distance model was 0.17 block short for knockback 2 (the skid after landing counted one tick too few): fixed and
  held to the 4.13 blocks measured in game. New config `[heroes] edgePlay`, `[war] waterLanding`
  (`docs/factionclash-common.toml` regenerated). **1061 unit tests, 348 GameTests** (15 and 13 new; nineteen sabotage checks, each caught). GameTest fact learned:
  the platform template's floor has air under it, so lava set in the floor runs on underneath and a pool is two deep;
  a test that needs a known depth puts a stone bed under it (a hero once took 69 ticks to climb out of such a pool,
  which also showed the lava escape handing over to its fight while it bobbed at the surface: fixed). Not yet run in a
  campaign on a dedicated server.
- **Explosive moves** (2026-11-19; `HEROES_V2.md` 15.9 T2, "T2 as built"; 6.18). A move or an ultimate may carry
  `"explosive": { "power", "fire" }` (`HeroDef.Explosive`): only an explosion by nature (shot, bolt, volley, barrage, nova,
  zone, rain, leap, dive), a skill's power at most 2 and an ultimate's 4, 1 for a volley's, barrage's or rain's many
  blasts, at most 6 blasts a use adding up to power 8, the class at least heavy, fire only on a fire move (the reader,
  the balance pass and the schema; problem code `explosive_rule`). At each blast point the hero sets off vanilla's
  explosion of that power (`hero/HeroBlasts`: interaction `MOB`, so `mobGriefing` gates it; a damage calculator that
  hurts and pushes nobody, and the detonation's entity list emptied): blocks break exactly as vanilla's TNT of that power
  breaks them (a GameTest seeds the random and compares the two), obsidian and bedrock stand, TNT is lit, drops follow
  `mobExplosionDropDecay`, and nobody, a soldier, a player or a dropped item, is hurt or moved by the blast; the move's
  own effects do the hurting. The pick (and any followup, reaction or opener) never starts a blast that would reach its
  own side's walls box or planned buildings (pure `logic/hero/Blasts`); the wind-up draws a disc of the blast's reach.
  New config `[heroes] explosiveBlocks` (`docs/factionclash-common.toml` regenerated). **1071 unit tests, 352 GameTests**
  (10 and 4 new; eighteen sabotage checks, each caught). Not built: a hero's blast on a raid's breach spot, which needs
  `docs/design/breaching.md` X1's `BreachPlanner` and X3's breach (ROADMAP phase 2). Not yet run in a campaign on a
  dedicated server (no shipped hero has an explosive move: the Wither's skulls come with B1).
- **Review of the round** (2026-11-19; `HEROES_V2.md` 15.9 "Review of the round"): the shipped heroes, the kill credit and
  kill feed, T1, T2 and T3 read against the specs and the owner's decisions. Fixed, each with a test that failed first:
  a stunned NPC drank Fire Resistance and poured its water bucket though a stunned player can use no item (now neither,
  a drink under way cut off); a save between a water landing's pour and its touch-down left the source block and an empty
  bucket (the poured cell is saved, `FcPoured`); the edge sense kept the first four pushers listed and could leave the
  hero out among five, dropping the reach from 6 to 4 (heroes first, then the nearest, `EdgeSafety.keep`); the walk round
  was offered a push the pick could not start (its `use_when`, its state, or just played), holding every move for 3 s
  (`MoveSelector.readyPush`); the walk round's path stopped a block short of its spot (a path counts a neighbouring block
  as arrived), outside the edge's sector, so the hero walked nowhere for 3 s and pushed unaimed (`heroCirclesToPushTowardAnEdge`
  failed 1 run in 4 at the round's head): it now steers straight at the spot's centre within 1.5 blocks and counts as
  standing right wherever its push already lands in as bad an edge (`HeroEdgePlay.walkTo`, `EdgePlay.standsRight`); a
  hero dead beyond a portal rose at the same coordinates in the overworld, and its own side
  was read at its base's coordinates in the Nether (`fellAt` only in the overworld, `ownSideDistance` infinite
  elsewhere). Seven sabotages, each caught. **1074 unit tests, 356 GameTests** (3 and 4 new,
  `gametest/HeroTerrainReviewGameTests`). Not yet run in a campaign on a dedicated server.

- **Checkpoint 2 in game** (2026-11-19; `HEROES_V2.md` 15.2 "Checkpoint 2 in game", `docs/heroes-v2/previews/game/cp2/`,
  SLICE_PLAN 8): Natsuho and Hinae as built-in heroes in their own models on a dedicated server with the real client.
  Captured: the lineup, both face sets, every move, ultimate and phase, Natsuho against the player (decals, phases, the
  ultimate, her escape with "fled") and against soldiers, her last stand at home, Hinae defending her keep and healing her
  allies with Purify, Hiss pushing the player and a soldier into lava, and the kill feed with every kind of line (a hero
  killing, heroes killed, a lava death credited to its pusher). Every action played its own clip; the look is the
  previews'. Natsuho's tail is not bent down by the engine: the rest pose in game is the preview's S-curve, which reads as
  a column from straight behind in both (`natsuho_tail_game_vs_preview.png`). Fixed, each with a GameTest
  (`gametest/HeroLiveCp2GameTests`): the client of a dedicated server logged every hero as dormant at each resource load
  (it never reads definitions; `HeroRegistry.dormantToReport`); Purify by Hinae's own pick now has a test. Gate 5's smoke: a
  fresh campaign with both heroes given, 4 days (3 + 1 with operator raids to bring them into fights), no crash, no mod
  exception, 7.80-8.50 ms a tick, stuck recoveries 0 and 1 against the workers' 12.91; every move cast except the two
  phase-locked ones (Cat Reflex, Purifying Dance), which the player fights cast many times. **1074 unit tests, 358
  GameTests** (2 new).

- **The kill feed shows hero deaths only** (2026-11-19, the owner's answer of section 2 item 13): `HeroKillFeed.told` is
  true only for a campaign hero's death, whatever killed it (a hero, a player, an NPC, a monster, terrain after a push or
  on its own); a hero's kills of NPCs, monsters, animals and players give no line. `heroes.killFeedMonsters` is removed
  (an old config's key is dropped when it loads: the GameTest run's own old `run/config` file was corrected so); a
  player's death is vanilla's own message with nothing added (the faction beside the player's name through
  `PlayerEvent.NameFormat` is gone; the hero in it keeps its server-side `Name (Faction)`). `HeroKillFeedGameTests` (the
  same 6 tests, rewritten): a hero killed by a player, an NPC, a husk, an enemy hero and lava each told, a hero's kills of
  a player, an NPC, a husk and a cow untold, terrain kills after a push credited for an NPC, a player (vanilla's own
  message says "was doomed to fall by") and an enemy hero with only the hero's death told. One sabotage (the old rule
  for NPCs) failed 5 of the 6. `docs/factionclash-common.toml` regenerated. **1074 unit tests, 358 GameTests.**

- **Deaths far from home: the roll call** (2026-11-19, section 2 item 9; `docs/design/missing_npcs.md`). A faction knows
  only what its people saw. `NpcRecord.alive` is now the faction's belief (it counts the member: needs, recruitment,
  workplaces, garrison) beside `where` (HERE, AWAY, MISSING, PRESUMED_DEAD, KNOWN_DEAD); the truth (`dead`,
  `vanished`) is read only by the engine (chunk tickets, a hero's revival timer, the raid party's roll) and operators.
  A death inside a home area (`campaign.homeAreaRadius` 64 round a settlement) or seen by a member at home (32 blocks,
  line of sight) is known at once; one seen only by members away is carried home (`FactionState.news`) and told when
  the carrier enters a home area (a member player: when it uses its faction's station); a dead carrier's news dies with
  it. Every trip out of the home area has an expected return (`Job.tripPlanTicks`: a scout's expedition bound, a raid's,
  a trader's or cave explorer's trip, else half a day); past it plus `missingGraceTicks` (2400) the member is missing,
  `presumedDeadTicks` (12000) later presumed dead and replaced; coming home it rejoins. Raid end lines travel with the
  surviving raiders. Heroes alike: the fall line only when known, else a witness's news or the rising at home ("fell
  where none of the faction saw it"); the revival time is unchanged; `HeroManager.tick` falls a hero only when its
  entity vanished (truth), never because its faction presumes it dead. The kill feed is untouched and unread by the
  faction side (`KnowledgeIsolationTest`). New: `campaign/RollCall`, `campaign/News`, `logic/campaign/Whereabouts`,
  `/fc admin roll`, dump fields, `sim.py`'s `roll` line, config `[campaign] farDeathsUnknown`, `homeAreaRadius`,
  `witnessRange`, `missingGraceTicks`, `presumedDeadTicks` (`docs/factionclash-common.toml` regenerated), save format 4
  (old entries read as here, away for a scout that had set out, or known dead). Tests: `WhereaboutsTest` (12),
  `KnowledgeIsolationTest`, `gametest/MissingNpcGameTests` (8: the far scout's whole timeline, deaths near home and
  seen from home, a witness coming home, a dead witness, a member player's report and death, a raider rejoining, a
  hero learned of by its rising, old saves); eight sabotages, each caught. **1087 unit tests, 366 GameTests.** Of three
  full GameTest runs on this code, one lost `herosavesandreloads` (it pinned save format 3; now >= 3), one
  `escapingHeroFleesAtThresholdFromNpcsAndPlayer` (the hero ran 3.3 of its 5 blocks by the check) and one
  `twoHeroesFightEachOther` and the known flake `stunStopsPlayerLikeNpc`; each passed when run again, alone and in the
  other full runs, with the art workflow's Python jobs loading the machine (watch the two hero tests). Not yet checked
  in a campaign on a dedicated server (the next live check: `sim.py`'s `roll` line over a few days with raids and
  scouts; watch for foraging workers reported missing while alive, the default trip being half a day).
- **Review of the roll call** (2026-11-19, `docs/design/missing_npcs.md` 13): an adversarial pass for every path where a
  faction still learned the truth at once. Fixed, each with a test that fails without it: the war council heard of its
  raid's end at once (a party wiped out unseen ended on the spot and the next raid could go at once); it now waits
  while the end's news is not home (`FactionState.raidEndNews`, the party as launched in `lastParty`, saved; absent in
  older saves), it still counts someone of the party and the raid's bound (launch + 72000) has not passed
  (`Whereabouts.raidStillOutAtHome`). `farDeathsUnknown` turned off left unknown deaths counted for ever; the roll call
  now knows them (`Whereabouts.knownUnderOldRule`). A `where_it_fell` hero rising unseen far from home told its faction
  at once; it now keeps the faction's view and tells its own fall at home (`RollCall.heroRisesAway`, `News.Kind.OWN`).
  Lines from members away were said at once: a level gained (`RollCall.ownLine`), the raid party's "has gathered"
  (`GuardJob`, carried like the raid's end), and a hero's faction-audience lines, its dying words included
  (`HeroSpeech.audience(event, atHome)`: away, only players near hear them). The station said "(dead)" of a
  presumed-dead worker; it now shows "Away N; missing: ...; presumed dead: ..." and "(missing)" / "(presumed dead)"
  (`BaseInfo.rollLine`). "Adventure" was made by the death event; now when the death is known (`RollCall.apply`).
  `KnowledgeIsolationTest` also scans `info` and `achieve` and forbids a roster entry's truth fields outside `NpcRecord`
  and `RollCall` but for the raid party's two engine lines (marked `// truth:`). Checked sound: workplaces held by the
  belief, no double replacement, a returner never sharing its replacement's workplace, chunk tickets by the truth, the
  kill feed unchanged and unread. Tests: 7 GameTests in `MissingNpcGameTests` ("the review of 2026-11-19"), 3
  `WhereaboutsTest`, 1 `HeroSpeechTest`, 1 `KnowledgeIsolationTest`; nine sabotages, each caught. **1092 unit tests,
  373 GameTests.** Not checked live yet: a lost raid now keeps the council from raiding for up to three days.
- **Live check of the roll call** (2026-11-19, `docs/design/missing_npcs.md` 14, screenshots in
  `docs/screenshots/rollcall/`): a fresh campaign on a dedicated server, days 0 to 6.94, Natsuho with Ember Legion and
  Hinae with Stoneguard, every member's record logged beside the truth (`tools/rolltrack.py`). As designed: deaths at
  home known at once; scouts dead far away unseen missing at their expedition's bound plus the grace and presumed dead
  half a day later (Edrin Cole, Isla Oakes, Rhea Lowe, Aldo Grey, Mara Brook), a cave explorer at its trip's bound,
  raiders killed unseen at the raid's bound plus the walk (Ember's three, missing on day 4.5, three days after they
  died); a scout held alive far away missing, presumed dead, then "has come back and rejoins" beside the follow-up
  scout; witnesses bringing news home ("Nils Stone brings news: Zeno Stone (Swordsman) was killed near 274, -46 on day
  2", a hero's fall "and returns in 7:33"); Natsuho, killed unseen in a raid, rising at home ("fell where none of the
  faction saw it"); Hinae's fall at home told at once. Of 13 members reported missing, 11 were dead, one held by the
  operator and one (Grove's miner Pell Vale) truly stuck 67 blocks out at a tunnel face; none working was reported
  missing. The kill feed printed four lines in seven days, all hero deaths; none for 92 other named deaths, Hinae's and
  Natsuho's kills of NPCs among them. Fixed: a raid party that came home one by one told its end to nobody (each raider
  leaves the party at its storehouse) and the council waited out the bound; the last raider to leave the party alive
  now carries it (`FactionState.leaveRaid`/`raidLast`, saved; `RollCall.raidEndCarriers`; checked live on a new jar:
  "Raid on The Hollow has ended in victory" at home). A fisherman out from dawn to dusk came home 700 ticks inside half
  a day plus the grace: fishermen and woodcutters, whose remote work stops at nightfall, are now planned until nightfall
  plus the walk home (`Whereabouts.dayShiftPlan`; live: Natsuho's dawn trip planned 13320 ticks). The recruitment
  reason "replacing the missing X" is now "no X left". Seen and left open: Tide's and Grove's councils raided
  Stoneguard the moment its garrison left on a raid, and Tide's raid destroyed it (the council reads the enemy's own
  roster; section 6). Tick time
  6.6 ms on day 1, 9-12 ms on days 5-7 with the art workflow's jobs on two cores; workers' mean stuck recoveries 11-13
  (earlier campaigns 12.9). Tests: `WhereaboutsTest.aDaysRemoteWorkIsExpectedBackAtNightfall`, `MissingNpcGameTests`
  `aRaidPartyThatComesHomeTellsItsEnd` (the raiders' own guard jobs) and `aDaysRemoteWorkIsExpectedBackAtNightfall`.
  **1093 unit tests, 375 GameTests.**
- **The knowledge review** (2026-11-19, `docs/design/knowledge.md`): the rule "a faction's AI uses only what its own
  people know" applied to everything the roll call left open (its sections 13 and 14) and to an audit of every
  faction-side read of the truth. The war council judges an enemy base by its scouts' and raiders' looks (`BaseWatch`:
  soldiers and heroes in sight, the share of the walled yard in view) through pure `Intel` (the newest look, drifting
  to the prior over two days; the prior a garrison like the council's own; the enemy soldiers seen falling at home
  taken off), never the enemy's roster, gear or heroes; a base is believed standing until its ruins are seen
  (`Report.fallen`, `BaseWatch.seesFall` for raiders and heroes, "victory" only for its own party's heart);
  the raiders' look comes home with the raid's end; pact allies are told of an offensive at launch. A raid's expected
  return is its plan (march, muster, assault, march home; `FactionState.raidPlanTicks`), so a raid wiped out unseen is
  given up at the plan plus the grace, not after three days. A miner's trip is its shift, fixed at the storehouse,
  with an edge band (8 blocks) on leaving and coming home; a miner past its shift beyond the home area goes home.
  Retraining and the blacksmith see only members at home (`FactionDirector.seenAtHome`). The lookout's line, an enemy
  hero's fall (its witnesses carry it), the explorer's "no way in" and a far forage's fishing water reach the faction
  at home; experience is carried home (`FactionNpc.carriedXp`) and dropped at death; the alarm raises an intruder only
  when someone sees or hears it, it hurt a member in the last 100 ticks, or it is at the heart, and remembers it 30 s;
  a lair misses a far monster's death after 6000 ticks; the pact hands over the fallen faction's own reports. Kept as
  exceptions: the pact sworn at once, the Hollow's 300-block sense. The cave survey (known leak 2) was already handed
  in at the station only: a GameTest now holds it; a hungry worker away judges the storehouse's food by its last
  visit. New: `KnowledgeGameTests` (13), `IntelTest` (9), 3 `WhereaboutsTest`, 2 `KnowledgeIsolationTest` (the war
  council's methods; `hero/`'s kill credit reads); updated: the council's wait, the raider's plan, the pact's reports,
  ore experience at a base, the hero raid draft, the day-shift miner, the hero reward XP, the alarm at the heart.
  Fifteen sabotages (twelve in the game code, three in the pure rules), each caught. The combat test `soldiersDoNotKeepBreakingABlockThePlayerPutsBack` failed twice
  once the alarm first required sight (the guard lost a player behind the door it kept putting back); with the hurt
  memory and the 30 s notice memory it passed three runs in a row. **1107 unit tests, 388 GameTests.** Not checked in a campaign yet (the next live check: watch the councils' "as seen on day N" launch lines
  and `LAST_COUNCIL`'s truth beside them in `/fc admin dump`, raids after unseen wipe-outs, far miners' roll lines).
- **The review of the knowledge review (2026-11-19, `docs/design/knowledge.md` 11)**: an adversarial re-audit of every
  entity query and cross-faction read on the faction side found no new leak beyond the review's section 10, and five
  behaviour problems, each shown by a GameTest that failed before its fix: (1) the raid party raided on to the 3-day
  limit while home, expecting it by the plan, reported its live raiders missing and presumed them dead, and the party's
  roll dropped a raider home had given up (home's belief recalled it from the field): the party now turns home at
  launch + plan - the walk home (`Whereabouts.raidTurnHomeAt`, "its time is up, the party turns home") and its roll
  drops only a death a member saw; (2) `Report.mergeBase` let a later look that missed the heart's place rebuild ruins
  (a scout outside 5-high walls never sees it), so councils raided ruins again and again: ruins now stay ruins; (3)
  enemy losses seen at home never faded: they now count for less over `Intel.FORGET_TICKS` (`Intel.weight`); (4) a hero
  seen at a base was counted there for ever: reports keep each hero's newest sighting (`id=power@time`, old entries
  dated by their look) and `Intel.heroPower` fades it; (5) against a garrison like its own (the prior) the council
  attacked with 9 or 12 soldiers (at exact equality, so the float `soldierPower` could stop it) but never with 10 or 11:
  two thirds is now counted in whole soldiers (`Intel.twoThirds`), the counter-attack's 3 to 2 to the nearest one
  (`Intel.threeToTwo`), strengths within 0.01 of a soldier equal (`Intel.TIE`), the party rule in `Intel.partySize`
  and the prior counting soldiers, not heroes: a council attacks an unseen settlement from 7 soldiers at home, never at
  6. Seven GameTests (`KnowledgeGameTests`; one pins that a scout counts no soldier behind a wall), seven `IntelTest`,
  one `WhereaboutsTest`; `LeaderBiasesTest` reads the rules where they now live; a test base's cleanup drops the news its
  NPCs carried. Ten sabotages, each caught. **1115 unit tests, 395 GameTests.** Reported, not fixed: a
  scout's pending reports are capped at 24 and a base seen late on a long trip can be dropped; a fisherman walks home
  before it fishes water it found far off; raiders' kills at the target do not lower the estimate; losses are kept as a
  count and the last one's time; a Hollow raid ends at its target's fall seen from anywhere, a raiding hero reads its own
  base's fall from afar; "never at 6" holds only without a home hero (the party counts heroes by heads, the prior does
  not). Not checked in a campaign: watch for small parties sent into full garrisons (most looks are the prior), the
  "its time is up" lines, and that no raider goes missing while its raid is on.
- **The knowledge live check (2026-11-19 and 2026-11-25, `docs/design/knowledge.md` 12)**: two campaigns on a
  dedicated server (seed 20261107, `fc start 256`, Natsuho with the Ember Legion, Hinae with Stoneguard), followed by
  `tools/rolltrack.py` with its new war record and read by the new `tools/warcheck.py` (section 4). The first (the
  review's jar) ran to day 8.34 (a container restart at day 5.18 rewound it to its day 4.29 save; days 0 to 5.18 are the
  clean run); the second (commit 7b8db3e) ran on a fresh world to day 7.25, with no operator command to day 5.19 and one
  forced raid after. What held: no council moved its estimate of a base at a garrison's departure without a report of
  its own (when the Tide Alliance struck Stoneguard's emptied base in the second campaign, it was because its raid
  interval ran out, on a look that still counted about 7 defenders); raids wiped out
  unseen went missing at their plan plus the grace (launch + 0.70 to 0.73 day), not after three days; every member
  reported missing or presumed dead was dead (but for the five the restart lost); every cave survey was told with its
  explorer at home or bound for the station; no far miner's expected return changed while it was away; recruitment
  replaced losses; tick time 5.8 to 8.8 ms. Wars: 6 launches by day 5.18 in the first run and 3 by day 5.19 in the
  second (the roll call's check: 4 in 6.94 days), the first on day 3.1 and 3.9. Found and fixed: (1) two Ember ranged
  soldiers kept an enemy hero, then a passing scout, as their target 77 to 275 blocks off for 1.9 days, frozen at their
  hold spots, and never set out on the raid they were drafted into: `Pursuit.approachRanged` kept a target it could not
  reach engaged at any distance; it now keeps it only within `Pursuit.WATCH` (24 blocks, as the melee hold already did;
  `CombatReachGameTests.anArcherLetsGoOfATargetThatWentFarOutOfReach`; the original case did not recur live, the fix
  rests on the test and its sabotage); in the second campaign ten fighters had a target over 24 blocks off, seven let
  it go by the next poll and three kept one enemy that came back to about 24 blocks at their walls; (2) both parties that
  broke their target's heart came home "in victory" with a look from before the fall, so the Tide Alliance's council kept
  weighing Stoneguard's ruins as a standing base; the party now keeps the ruins its raider saw (`BaseWatch.ruins`,
  `KnowledgeGameTests.aPartyThatBreaksTheHeartBringsTheRuinsHome`); in the second campaign both victories brought "ruins
  (by the raid party)" home. Both new tests fail under sabotage. Tools: `sim.py` and `rolltrack.py` read a hero with no
  faction (Hinae once Stoneguard fell). **1115 unit tests, 397 GameTests** (the last full run on the final tree passed
  all 397; earlier runs had flakes that passed when rerun: `airborneHeroEscapesOrDiesInTheAir`,
  `npcKeepsTheLavaEdgeAwayFromAKnockbackPlayer`, `pushedIntoLavaIsThePushersKillAndOnlyTheHerosDeathIsTold`). Left
  open: section 6.
- **A faction's fall; no pacts** (2026-11-25, the owner's request 14): the pact against a conqueror is gone
  (`Diplomacy` is now two helpers, `allied` = the same faction and `hostile` = two different ones; `CampaignData`'s
  pact fields, `FactionState.pactOffensives`, `war.pacts`, the council's sworn enemy and joint offensives, the status
  and station lines and the dump's `pact` are removed; an old save's pact keys are left unread and gone at the next
  save). When a faction's last base falls (`CampaignManager.eliminate`) its fall is stamped first
  (`FactionState.eliminatedAt`, never 0; `logic/campaign/Elimination.fallen` = not alive with a stamp, so a faction never
  eliminated, or with no state, never kills its members), "X has been eliminated! All of its people die with it." is
  told, and every member dies: loaded NPCs and heroes in every dimension by a generic kill (their things drop as on any
  death; an NPC's death is no chat line); the roll call marks every entry known dead and dead for the engine
  (`RollCall.factionFell`), so no traveller's chunk is kept or restored for a member away; a member in an unloaded place
  dies where it stands on its first tick once its chunk loads (`CampaignManager.diesWithFaction` from `FactionNpc.tick`,
  then once a second); its heroes are freed for good with their level kept (`HeroManager.factionFell`: a loaded one is
  killed and its death frees it, `onDeath`; one away gets one kill-feed line, `HeroKillFeed.fellAway`, "Natsuho Komezaki
  (Ember Legion) was killed"; one waiting to rise is freed silently; `HeroManager.tick` settles any hero of a fallen
  faction it meets, an older save's included, so none rises ten minutes later to "leave"); a stale copy of a freed hero
  is discarded when it loads (`mayJoin`); a member player dies and is factionless (`data.players`), and one offline
  dies at its next login (`FCEvents.onLogin` -> `CampaignManager.loggedIn`); no hero runs from the last base's fall
  (`HeroBossEvents.baseLost` only for a base that is not the last). `GameTestBases` puts a faction's `alive` and
  `eliminatedAt` back at a test base's cleanup. Tests: `EliminationTest` (3), `EliminationGameTests` (8: an away member
  dies when it loads and drops its iron; a member of a faction never eliminated lives; a hero at home dies with the last
  base without running, no return announced, free for good; a hero waiting to rise is freed and never rises; a hero away
  is told once and its copy discarded; after a conquest the survivors stay enemies and are handed nothing; a member
  player dies and is factionless, at once and at its login; an old save with a pact loads); removed the two pact tests
  (`FCGameTests`, `KnowledgeGameTests`) and the pact ally case of `CombatReachGameTests`. Nine sabotages, each caught
  (one, the hero's death branch alone, was first covered by the fall's own hero pass, so the test now also checks that
  no return is announced). **1118 unit tests, 403 GameTests.** Checked live on 2026-11-25 (below, "The faction's fall,
  checked live").
- **The faction's fall, reviewed** (2026-11-25, two read-only reviewers, then fixes, each with a test that failed
  first): (a) the Hollow's monsters die with its last lair wherever they are: `eliminate` now kills every mob with the
  lair mark (`BaseBuilder.LAIR_TAG`, `CampaignManager.lairMonster`) in every dimension, not only the tracked ones in the
  overworld, and one that loads after the fall dies where it stands at the next tick (`FCEvents.onJoin` ->
  `CampaignManager.lairMonsterJoined`; before, a monster of a lair that fell first, or one the lair had stopped
  tracking, lived on for good); (b) a lair monster's death gives up its traveller's chunk area (`FCEvents.onDeath`
  -> `ChunkLoading.releaseTraveler`; before, a raider killed away, or at the Hollow's fall, kept 3x3 ticking chunks until
  the server restarted); (c) a hero away when its faction falls: when its copy loads and is discarded, what it carried
  drops where it stood (`HeroManager.mayJoin` -> `HeroEntity.dropCarried`, the same `dropCustomDeathLoot` as a death by a
  generic kill: pack, ammunition, carried experience, its kit vanishing), only for the record's own last entity (an
  older stale copy drops nothing); (d) a hero presumed lost (its entity missing from a loaded place,
  `HeroState.presumedLost`, saved) whose faction falls is told dead once at the fall and counts no second death
  (`Elimination.heroFate(alive, presumedLost, loaded)`; before, it was freed in silence). Work an entity joining with its
  chunk must not do in its join event (a death, a drop) waits for the next server tick (`CampaignManager.afterJoin`,
  drained first in `CampaignManager.tick`). Docs: the reach rule names no allies (BALANCE, README); the escape texts in
  `HEROES_V2.md` (8.1, 6.13, A6b as built), `MOBILITY_AND_WORK.md` 7.7 and `ARTIFACTS.md` no longer send a hero away from,
  or exile it after, its faction's last base; `BOSS_HEROES.md` 3.12's hero carrier. Tests: `EliminationTest` (4),
  `EliminationGameTests` (12: the Hollow's monsters wherever they are; a lair monster's chunk area; an away hero's things;
  a hero presumed lost). Five sabotages, each caught by its test. **1119 unit tests, 407 GameTests.** Then (the
  lead's check): a hero presumed lost whose entity was in fact loaded at the fall (another dimension) was told twice, by
  its death and by the fall's "died away" line; its real death now clears the presumption and settles it
  (`HeroManager.onDeath`), test `elimHeroPresumedLostButLoadedIsToldOnce` (failed first with two lines).
- **Members of an ended campaign** (2026-11-25, the same review; pre-existing, made visible by the fall's rule): a
  campaign has an id (`CampaignData.campaignId`, random, new at every `/fc start` in `reset`, and given at load to a
  started campaign saved before ids), and each member carries the id of the campaign it was recruited in
  (`FactionNpc` `FcCampaign`, stamped by `Recruitment.register`, so heroes and the starting NPCs too). A member of an
  earlier campaign that is on no roll of this one dies where it stands on its first tick, its things dropping
  (`CampaignManager.ofAnEndedCampaign`, read by `diesWithFaction`): before, a scout away when Stoneguard fell loaded
  alive after `/fc start` as a member of the new Stoneguard, with a base id the new numbering may give to another
  faction's base. An id of 0 (an NPC saved before ids, a test's or an operator's NPC that joined no roll) is never
  checked. Visible: `/fc start` now also ends the old campaign's loaded NPCs within a second (heroes were already
  discarded by `HeroManager.releaseAll`). GameTest `elimAMemberOfAnEndedCampaignDiesWhenItLoads` (failed first; its
  sabotage caught). **1119 unit tests, 409 GameTests** (with the presumed-lost fix above).
- **The faction's fall, checked live** (2026-11-25): a campaign on a dedicated server (`/home/user/fcserver_elim`, seed
  20261107, `fc start 256`, Natsuho with the Ember Legion, Hinae with Stoneguard, the build jar of bd8a470, then of the
  fix below), followed by `rolltrack.py` and a watcher of the dump to day 8.22, with three falls. With
  `keepFactionAreasLoaded` on (the default) every member away holds a ticking 3x3 area, so it is loaded where it stands
  and dies at the fall like the members at home; a member away is in an unloaded place only when nothing keeps its
  chunk, so for the unloaded cases the option was turned off (the file edited in place, NeoForge reloads it) for the
  few seconds the travellers took to give up their areas, and turned on again before the fall; the server was restarted
  after each, so the other factions' travellers got their areas back. (1) **Grove Covenant** fell on day 3.38 to an
  Ember raid sent by `/fc admin raid` (Natsuho in it): 20 on its roll, 11 killed in the battle, the other 9 at once at
  the fall, all loaded (two far miners and a woodcutter among them); its things lay where they fell (19 stacks in the
  yard, 17 and 8 at the far miner's and woodcutter's spots). (2) **The Ember Legion** fell on day 3.61 to a raid
  Stoneguard's council chose (Isla Marsh broke the heart; Ember's three soldiers were out on raids ordered by
  `/fc admin raid`, and the fall came a minute after the unloading window): 4 of its 20 (19 NPCs and Natsuho) had died
  before (Natsuho slain by Isla Marsh at her last stand, one feed line, waiting to rise); 15 died at once at the fall,
  among them its 2 raiders 243 blocks away on the operator-ordered march to the Tide Alliance, a miner 143 blocks away,
  a scout stuck in water 148 blocks away and a second scout 80 away;
  one, a cave explorer 89 blocks away, was in an unloaded place: it stayed in the region files alive through a restart
  and died where it stood ("... of the fallen Ember Legion dies where it stands at 457, 64, 103") when its chunk was
  force-loaded, 7 stacks dropping. Natsuho was freed in silence at the fall ("fell with the Ember Legion and is free (level
  3)", no second line, no return ten minutes later or after); `fc hero list` showed her free at level 3. (3)
  **Stoneguard** fell on day 7.12 by `/fc admin destroy 4` with Natsuho, given to it by `fc admin hero give` (she kept
  level 3), at home and Hinae on a raid in an unloaded place: 23 NPCs and Natsuho died at once (6 raiders 80 blocks out
  among them), Natsuho's death gave "Natsuho Komezaki (Stoneguard) was killed" and Hinae's fall away gave one line,
  "Hinae Shirasuzu (Stoneguard) was killed"; both freed with their levels (3 and 4). Hinae's copy, loaded later, was
  discarded ("Discarding a stale copy ...; the hero is free") with her pack and armour dropping where she stood and no
  second line; the 3 members left in unloaded places (a raider, a miner, a cave explorer) died where they stood when
  their chunks loaded after a restart. Every roll entry was known dead at each fall; no line of a fallen faction after
  its fall; a region scan of the entity files (`save-all flush`, then the saved NPCs) found no living member of a
  fallen faction at the end, only copies saved during their death animation, which finish dying when they load with no
  second drop (checked at a far miner's spot: 18 stacks before and after). No pact anywhere (`/fc status`, chat, logs),
  no exception in the four server logs, tick time 2.0 to 6.1 ms; the survivors kept raiding (7 council launches and 3
  by operator command by day 8). Found and fixed: **a raid party that finds ruins brings them home** (`FactionDirector.partySawRuins`, called by `GuardJob`
  and `HeroRaid` when a raider sees the fall): Stoneguard's council sent a party on Grove's settlement 1.6 days after
  it fell where none of its people saw; the raiders saw the ruins and looted them, but the raid "has ended" with no word
  of them, the report stayed a standing base and the council kept weighing it (only a party that broke the heart itself
  kept the ruins). Test `KnowledgeGameTests.aPartyThatFindsRuinsBringsThemHome` (failed first; two sabotages caught).
  Live on the new jar: Stoneguard's next raid on Grove ended "its settlement was found in ruins" (day 6.67) and the
  Tide Alliance's raid on Stoneguard's unseen ruins the same way (day 8.02); Stoneguard's report of Grove stayed ruins
  to its own fall (its council did not sit again before it, so that the council then leaves the ruins rests on the
  test). The hero's half of the fix (`HeroRaid`) has no test of its own and was not seen live. `tools/rolltrack.py`
  names a launch on ruins as ruins (checked by compiling only; the running tracker kept the old text). **1119 unit tests, 410 GameTests.** Evidence (the session's scratchpad, not in the repository):
  `elim/LIVE_NOTES.md`, `track1/`, `fallenwatch.log`, region scans, the four server logs. Not checked live: a member
  player (single-player only; the GameTests cover it).
- **The faction's fall, the live check's follow-up** (2026-11-25, section 6 items 7 and 9): (a) a member of a fallen
  faction, or of an ended campaign, that joins a level dies where it stands at the next server tick, whether or not its
  chunk ticks (`FCEvents.onJoin` -> `CampaignManager.memberJoined` -> the join queue `afterJoin` -> `diesWithFaction`,
  only if the entity is in its level by then; never in the join event itself), as the Hollow's monsters already did;
  before, one brought into a chunk that is loaded but does not tick stood alive and still until the chunk ticked (twice
  in the live check). The first-tick check in `FactionNpc.tick` stays, and so does the once-a-second one. (b) no hero
  mourns a death of its faction's fall: `HeroEvents.onDeath` skips the `ally_fallen` line and the `ally_hero_died`
  trigger when the dead one's faction has fallen (the fall is stamped before its first death), so a hero killed after a
  member in the same tick no longer says "Yara Flint... no!". Its own `fallen` line at its death is kept ("Ugh...",
  Natsuho's "Tch... keep my spot warm."), heard by its faction's member players at home: a hero dying with its faction
  keeps its last words (the owner's answer of 2026-11-26, "yes"; recon.md 16.1 item 4). Tests (`EliminationGameTests`, each failed with its sabotage):
  `elimAMemberLoadingWhereNothingTicksDies` (three members join a chunk in the ring round the test's own force-loaded
  chunks, found by its state: in the level and alive right after the join, then never ticked yet the fallen one and the
  ended campaign's one dead with their iron on the ground, the standing faction's one alive) and
  `elimAHeroDyingWithItsFactionMournsNobody` (a member killed before the fall draws the line; at the fall, a member
  that joined before the hero dies first and draws none). Four sabotages caught: no join hook, no ended-campaign branch
  at the join, a kill in the join event itself, no mourning gate. **1119 unit tests, 412 GameTests.**
- **Focused reconnaissance** (2026-11-26, section 2 item 15; `docs/design/recon.md`, built in tasks R1 to R7 and R9 to
  R12, its as-built notes 3.8 and 5.7 to 5.10). A war council judges an enemy settlement or lair only by a **focused
  recon**: an order placed half a day before its raid interval ends (or urgently after a strike at its walls), taken by
  a scout at home, which walks round the target outside its guards' sight, finds a column 61 to 72 blocks out (96 with
  a vanilla spyglass it carries), builds a dirt pillar looking after each block, stops two above its first good look (8
  of the 25 yard points and the middle) and watches for a minute counting each soldier once by its face, then carries
  the report home and tells it first at the station; a worse look is a blind report, never "about 0". Only a good
  recon younger than half a day is an estimate; there is no prior, no passing look's count, no losses, no raid party's
  look. The plan is the count plus a reserve (half again, or the soldiers of that faction our people saw away when more;
  the heroes known), none at a lair or in a counter-attack; every target is judged and the first by `Reserve.RANK` is
  chosen (one its party goes against now, then the least plan in our soldiers, then the nearest), at two thirds;
  inside the interval only a counter-attack at 3 to 2 on a striker's settlement, on a recon since the strike.
  The launch and waiting lines say what the plan rests on. The spyglass is forged by the blacksmith (2 copper ingots, 1
  amethyst shard a branch miner takes from a geode) and never needs a tech level. R6 (the operators): `/fc admin dump`
  lists each known base's recon, the orders, `struckBy`, the sightings and the council's last plan
  (`FactionDirector.LAST_PLAN`), and each scout's recon trip; the server log's `FC_RECON` lines give each order's end, each
  side given up and why, and each watch's end with the truth of the target's box at its last sample (`BaseWatch.truth`),
  who hurt the scout and its holds; the station shows the war in the faction's own words (`BaseInfo.warLines`);
  `tools/rolltrack.py` records it all in `recon.jsonl`, `tools/warcheck.py` reads it (section 4, "Watching the recons"),
  `tools/sim.py` has `recon`, `plan` and `scout` lines. Test `ReconOperatorsGameTests` (six sabotages caught). **1168 unit
  tests, 458 GameTests.** **The tools on a headless run** (`/home/user/fcserver_recon`, renamed `fcserver_recon_r6`
  when R8 took the name, seed 20261107, `fc start 256`,
  8.1 days, no heroes; a spyglass put in Ember's general chest; logs in the round's scratchpad, not kept): to day 3.1 no
  faction had six soldiers at home, so no party and no order (the rule, not a fault); an operator recruited three
  swordsmen each for Ember, Stoneguard and Grove at day 3.1. From then: 34 orders ended (19 done, 7 blind, 2
  empty-handed, 6 dropped; no scout lost on a recon; the polls saw 26 placed and 20 taken, a median 15 s from order to
  taking, but miss days 4.56 to 6.13, below); 21 watches, all good (32 to 44% of the yard, pillars of 11 to 19 blocks,
  two lairs from the ground), each count equal to the truth of the box at its last sample (19 settlement and 2 lair
  recons, no miss), no scout hurt on a pillar, no hold; 18 sides given up (8 "no vantage", 10 "no good look"), 3 targets
  never seen well (Grove's scouts on Ember, six orders, their climbs stopping at 8 to 10 blocks, once 16, under the 20
  cap: short of dirt, most likely, not checked; two lair orders); 9 of 28 reported orders came home blind or without a
  vantage on every side tried (above warcheck's one-in-five line); 4 launches, each on a recon (Stoneguard on a Hollow
  lair counted 9, the truth 9, no raider lost; Ember on Stoneguard against 11 and a reserve of 6, the truth 12, all 8
  raiders died; Stoneguard on Ember's emptied base against 4 and 2, the truth 4; Tide on Stoneguard against 4 and a
  reserve of 3 from sightings (2 met in the field, 1 at its walls; 2 of the 3 were back home by then): a true count of
  an emptied yard whose party came home, the truth 11 at the launch, all 8 raiders died); 28 sightings (25 at home, 3 in
  the field; 18 seen to fall). Ember's scout watched twice through the planted spyglass, died at Stoneguard's walls on a
  sector trip (day 3.95), and Stoneguard's scout watched five times through it after (a dropped spyglass changes hands
  as any item). Seams of the run, not of the mod: `rolltrack.py` crashed at the first launch (day 4.56, a variable it
  reused; fixed and tested offline) and was resumed after a server restart at 6.12, so the polls have a gap from 4.56 to
  6.13; its `FC_RECON` and chat lines were backfilled from the first server log; the first poll after the restart
  (entities not loaded yet) shows every garrison at 0 in warcheck's leak section. The tools' attacked and holds
  branches were also run on the GameTests' own `FC_RECON` lines (two scouts hurt on a pillar, two holds of 15 s, one
  indoor soldier the watch missed). A real live check (R8) is still to do.
  **The review of the build** (2026-11-26, `docs/design/recon.md` 17): two read-only reviews found eight faults (two the
  same), all real and fixed with a test that failed first and a sabotage each: the council judges every candidate
  (`Reserve.RANK`, a verdict per plan) instead of testing only the one with the fewest heads; a scout home with an order
  but no trip for it gives the order back and takes it again (`ReconOrders.release`); the urgent recon reads the
  council's own counter-attack window (`ReconRules.counterWindow`, never before the first raid); a scout given up as lost
  that walks in blind counts its trip once (`Report.reconAttemptCounted`); after an errand home a scout done at the
  target reports instead of walking back to the corners; `KnowledgeIsolationTest` counts the council's `// truth:`
  lines exactly (7), scans the helpers the council calls and the sightings ledger; and (a separate commit, easy to
  revert) a hit's knock-back throws a recon scout off its pillar as it would a player (`Job.resistsKnockback`,
  `FactionNpc.reelingFromKnockback`; the woodcutter on its scaffold keeps the old guard). `GameTestBases` clears the test
  bases a stopped run left in the kept GameTest world (`run/world`). **1172 unit tests, 465 GameTests.**

- **Focused reconnaissance, the live check** (task R8, 2026-11-26, `docs/design/recon.md` 18): a fresh campaign on a new
  dedicated server folder (`/home/user/fcserver_recon`, the jar built from a clean export of 71c1e0c, seed 20261107, `fc
  start 256`, Natsuho with the Ember Legion, Hinae with Stoneguard, the generated config equal to the docs' copy), 8
  days with `tools/days.sh`, `tools/rolltrack.py` every 8 s, no operator command, stopped cleanly. **Every one of the 6
  launches rested on a usable focused recon**, and the recons' counts matched the soldiers in the box at the watch's end
  (14 of 16 exact, one 1 under, one 6 over while the target's raid party left during the watch; lairs 6 of 7 and 0 of
  0): Stoneguard on a lair (4.09, won), Ember on Grove (5.08: 5 counted and a reserve of 3; Grove hired 4 soldiers
  before the launch, the recon 26 ticks inside its half day; 6 of 6 dead), Stoneguard on Ember (5.61: 3 and 2; Natsuho,
  away fishing at the watch, was home at the raid; 6 of 6 dead), Grove on Stoneguard (6.00: 3, 2 and Hinae, with
  Stoneguard's own party dead at Ember: won, **Stoneguard eliminated at 6.117**, all 27 of its roster dead, Hinae
  freed), and Tide (6.40) and Ember (6.72) on Stoneguard's unseen ruins ("an empty yard", "found in ruins"). War rate: 6
  in 8.03 days (2 by day 5.18, 6 by 7.25) against the knowledge campaigns' 6 by 5.18 and 5 in 7.25: the replay's 35 to
  50% did not hold (like for like with the second campaign's 1 lair and 4 settlements: 4 without the ruins, or 3
  settlements against 4); first launch at day 4.09 (no faction had a party, six soldiers at home, before day 3.5); no
  counter-attack (the one urgent order came once Ember had six soldiers at home again and found the striker's ruins);
  longest gaps were each faction's wait for its first launch (Tide 6.35 days). Orders: 24 (1 urgent), all taken (median
  34 s), 18 done, 4 blind, 2 empty-handed, 0 lost; 18 watches, all good and a full minute, 32 to 40% of the yard from
  pillars of 11 to 20 or the ground at a lair; 0 scouts hurt on a pillar (none by a yard's guard or a passer-by), 0
  holds, 0 lost on a recon (5 died exploring, each reported missing then presumed dead, each truly dead). Blind or
  empty-handed on every side tried: 6 of 24 orders (25%): 4 of the 6 lair orders (mostly water in every band without a
  vantage, a hill over the ground look, once a zombie that cornered the scout on its way) and 2 of 18 settlement orders:
  Grove on Ember's north and south at the cap (the walls over the line; leaves), and **a scout that set out with no
  dirt** (below). The spyglass: only Grove found amethyst (its first spyglass at day 3.65; all four smelted copper by
  day 0.96); 4 good watches through it, all from columns the eyes use too: it found nothing the 72-block look missed.
  Regressions: 94 recruits; tick 5.00 to 7.75 ms a day (R6's run 5.11 to 9.21); no error in the server log; stuck
  recoveries 19 per NPC (the most, 542, a Grove miner in a branch tunnel flooded by an underground lake, days 1.94 to
  4.08: mining, not recon); woodcutters felled from their scaffolds; two warcheck flags left uninvestigated (8
  cave-survey lines with the explorer away at the polls round them, one far miner's expected return moved 0.003 day;
  most likely the sparse sprint polls). **Found, not fixed** (recon.md 18): Grove's new scout took his order and left 19
  ticks later with no dirt: his one dig search, round a point toward the target, found no patch (most likely because
  that point lay in Grove's own woodland, where the dig rules keep clear of its planted saplings, lattice and road; his
  next search, north-west, gave him 18 dirt); his climbs stopped at height 0 and the trip marked both gate sides tried
  and counted a failure, so the next trip took the north and south sides (blind at the cap) and Grove had no usable
  recon of Ember from 4.58 to 7.19. No code changed in R8: the analysis scripts (order and trip tables from `FC_RECON`,
  a world-copy reader for terrain and blocks) stayed in the round's scratchpad. Screenshots of a recon scout watching
  Ember from its pillar with a spyglass are in `docs/screenshots/recon/` (taken after the measured run, the game frozen;
  section 4 says how).

- **Focused reconnaissance, the follow-up of its live check** (2026-11-26, `docs/design/recon.md` 3.8, closing section
  6's recon item 10): the dirtless trip fixed. `ScoutJob.dig` makes the searches 3.8 promised: the first round the point
  toward the target, and once a search finds no patch the next over the whole home area (`DirtPatch.homeSeeds`, nearest
  that point first, so round both sides of home), a patch dug out followed by another search, ground it could not reach
  or that gave nothing kept out of the later ones; it ends with 22 carried, a full pack, the second search without
  ground or 2400 ticks. A trip whose climb stops below the cap with no good look and no block left (the lead's default
  for the rule question; the owner may revisit it) comes home with nothing of the target, and at the station its order
  is given back (`ReconOrders.noDirt`, `REOPENED` with `why` "no dirt") with no side tried and no failure counted; the
  scout takes it again and digs before it sets out. Only an order's first such return is free
  (`ReconOrder.noDirtReturns`, saved; `ReconTrip.noDirt`/`dirtRetry` saved with the trip), so a base with no dirt to be
  had does not loop. `tools/rolltrack.py` prints the order's `why`. New: `gametest/ReconDirtGameTests` (2) and a
  `DirtPatchTest` case; checked by GameTest only, not yet in a campaign. **1173 unit tests, 467 GameTests.**

- **Focused reconnaissance, the owner's answers** (2026-11-26 to 2026-12-02, `docs/design/recon.md` 16.1, section 2
  item 15; one commit an item): (1) "remove": no job resists a hit's knock-back (`Job.resistsKnockback` and the
  woodcutter's override are gone); a push that is not a knock-back (a Punch arrow, a wind charge, an explosion through
  `ExplosionKnockbackEvent`) also marks the NPC as reeling; a woodcutter knocked off its scaffold falls with vanilla
  fall damage, then takes the blocks left standing down (its stray cleanup waits until it stands, and short of blocks
  breaks what it reaches from the ground first, then fetches or digs) and finishes the tree (62f8b0a). (5, 6) the
  spyglass is **used** as a player uses it: `startUsingItem` on the hand holding it, so every client sees vanilla's
  pose (`FactionNpcRenderer` maps the use to `ArmPose.SPYGLASS` and draws it at the eye; bow and crossbow poses kept),
  vanilla's sounds, raised for a second (`ScoutJob.GLANCE_TICKS`) for each look of the climb and all through the watch
  (again when its 1200-tick use runs out), lowered after the watch, when hit and as it comes down; a look reaches past
  the eyes' 72 only through a spyglass raised at that moment (`ReconOptics.inUse`), never one carried or held lowered;
  planning keeps the carried spyglass's band (a41ab21). Checked in the client with the Xvfb viewer on a copy of the R8
  world: `docs/screenshots/recon/05` to `08` (front, side, beside a player holding one up, over the yard; ca6a39b). (3)
  a watch pillar may stand in water up to 2 blocks deep (`ReconVantage.WADE_MAX`): the land read stands a wader on the
  bottom and walks at the water's top, `Scaffold.place` puts a block into water, the climb swims up filling each water
  cell with dirt, the descent works at the block under it while floating and takes every block back; deeper water stays
  no vantage (6ffaf87). (2) a war council assumes every enemy hero it knows of is home and defends the target, unless
  its people saw it fall less than the standard revival time (`heroes.reviveSeconds`) ago: `Sightings.Known` (the
  faction's known heroes by hero id, learnt from every hero sighting and every delivered recon's heroes, the newest
  deciding its faction, never aged out, at most 64, saved as `knownHeroes`; an older save learns them again from its
  sightings and kept recons), `Sightings.assumedHome`, `Reserve.plan(..., known, faction, revive)`; it applies to a hero
  the watch counted too (one seen to fall after the watch, or with another faction since, is out until then); the lines
  say "NAME, known, assumed home" ("A and B, known, assumed home" for two). The raid's `raidReconHeroes` (task R9) still
  holds only the launching recon's heroes. (4) "yes": a hero dying with its faction keeps its own last words (no code
  change; the faction's fall entry above). New tests: GameTests `woodcutterKnockedOffItsScaffoldTakesItDownAndFinishesTheTree`,
  `aPushThatIsNotAKnockBackIsNotUndoneOnAPillar`, `aLookReachesPastTheEyesOnlyWhileTheSpyglassIsInUse`,
  `ReconWaterGameTests` (3), `aHeroSeenInAnEarlierReconIsAssumedHome`, the rewritten
  `aHerosFallIsFiledByEveryFactionWhosePeopleSawIt`, and `aHeroCountsOnlyInTheWatchThatSawHer` (task R5's old rule,
  which the answer inverts) rewritten as `aHeroAnOlderWatchSawIsAssumedHomeUntilSeenToFall`; unit `SightingsTest` (4) and `ReserveTest` (2 new, the fall
  rewritten). Each failed on the code before it, and each item's rule was sabotaged and caught (the commits list them).
  Checked by GameTest and, for the pose, in the client; not yet in a campaign (section 6 says what the next live check
  must look at). **1179 unit tests, 474 GameTests.**
- **Archers use arrows up** (2026-12-02 and 2026-12-03, section 2 item 20; `docs/design/arrows.md`, built in tasks T1
  to T12, its as-built notes in 11.1; the owner's answers of 2026-11-26 in its section 10). Each starting storehouse
  holds **512 arrows** (`campaign.starterArrows`), in place of the old 4; an older save's standing settlement gets
  them once on the director's pass, what does not fit owed and delivered as room is made (`BaseState.arrowsGranted`,
  `arrowsOwed`). An NPC's arrows are the arrow stacks in its backpack (`npc/Quiver`; the old one-arrow slot holds only
  a hero's bound kit arrow, and an older save's arrow moves into the backpack once). Archers and crossbowmen keep
  `war.quiverArrows` (48) at home and take `war.raidQuiverArrows` (64) at a stop before a raid, leaving
  `war.arrowReserve` (64) for home; they restock at each storehouse visit and at once below 16 when the storehouse had
  arrows when last seen (`GuardJob.arrowsSeen`). They shoot only an arrow they would shoot at that target, special
  first, never one that would help it (a beneficial tipped arrow, Harming at the undead), and each shot costs what it
  costs a player (vanilla's `useAmmo`: Infinity spares plain arrows; a crossbow takes its arrow as the charge
  completes); a shot that used an arrow is `ALLOWED`, a free one (Infinity, a hero's kit arrow) `CREATIVE_ONLY`. Every
  faction NPC picks up the arrows it touches by a survival player's rule, every 10 ticks from its own tick (the access
  transformer opens `AbstractArrow.inGround`), and a soldier on patrol sweeps the arrows it can see within 12 blocks
  after a fight (within 1200 ticks of its last shot or blow, no enemy it sees within 24). Out of arrows in a fight
  an archer within 32 blocks of its storehouse runs there for more (`combat/ResupplyGoal`) or else draws a sidearm, a
  spare sword or axe it took from the storehouse (`Quiver.armForFight`), and a raider with neither leaves the raid.
  The war council counts a drafted archer by the weapon it would fight with (`FactionDirector.partyPower`: under 16
  arrows with its share of the stock, its sidearm), what scouts see (`power()`) unchanged, and hires an archer only
  with a quiver (49) in store. The base's arrows are the storehouse's plus the quivers of its members at home
  (`Logistics.Resource.ARROWS`; shortage line below 128, cleared at 192), kept up to `war.arrowTarget` (256, never
  under a full ranged garrison's quivers plus one, `Logistics.arrowTarget`): the blacksmith fletches (ahead of swords
  while arrows run short), digs flint out of the storehouse's gravel at its workshop stand with a stored shovel, and
  makes a stone sword for each archer at home without a sidearm, less the spares in store; the starting pen gets 2
  chickens (once in an older save's pen), bred up to 16, always lured back, and culled by the butcher down to 4 adults
  for their feathers; the trader buys plain arrows from fletchers within a budget fixed at home (at most 128 a trip)
  and, while it has a budget, sells no flint or feathers. Each faction counts fired, ran dry, picked
  up, crafted and bought (`FactionState.arrowStats`, in the dump; `sim.py`'s `arrows` line); the dump's NPCs show
  `arrows` and `kitArrow`. Pure rules in `logic/combat/ArrowRules` (every rule read by the game). Commits: T1
  54420d7 and e978d20, T2 bb658b6 and 45baa39, T3 712a8ce, T4 a5e8495, T5 7cc5f96, T6 536f7f7, T7 b82e417, T8
  809300a, T10 e9d13f9, T9 e6d4e8e and c4f62b1, T11 d49880b, then this docs commit (T12). Tests: `ArrowGameTests`
  (23, each job-running one in its own `arrows_...` batch, shots counted by their shooter's UUID with a wall behind
  the targets) and `ArrowRulesTest` (19); each task's rules were sabotaged and caught (11.1 lists them). Checked by
  GameTest only, not yet in a campaign: the live check (T13, `arrows.md` 9.4) comes with the lair energy round
  (section 6). **1198 unit tests, 496 GameTests.** Reviewed on 2026-12-03 (`arrows.md` 13): eight findings, seven
  real and one partly real, each fixed with a test that failed first and sabotaged; `ArrowGameTests` 31,
  `ArrowRulesTest` 20. **1199 unit tests, 504 GameTests.**
- **The Hollow's energy** (`docs/design/lair_energy.md`; the owner's request of 2026-11-25 and answers of 2026-11-26,
  section 2 item 23). Built on 2026-12-03 in tasks T1 to T8, as-built notes in the design's 9.1; the live check (T9)
  comes with the combined round (section 6).
  T1 (2026-12-03): the pure rules (`logic/campaign/LairRules`, `LairPlans`, `LairView`, `LairPolicy`), 48 unit tests.
  **1247 unit tests, 504 GameTests.** Commits aff168d and 80252a0.
  T2 (2026-12-03): the energy in the game. The lair's step moved out of `FactionDirector` into `LairRuntime.step`
  (callable by GameTests); `BaseState.lairEnergy` and `lastThreatAt` saved (an old save loads with 0); a pulse every
  400 ticks (1 by day, 3 at night), 10 for a person's death on a lair's ground, 10 carried home by the lair monster that
  killed someone away (`LairEnergy`, hooked in `FCEvents.onDeath`); a missing monster is bought at its kind's cost
  (zombie 12, skeleton 16, the 7 : 5 mix) on a spawn tick, never onto a blocked spawn cell or in peaceful; the daily
  cap and the 300-block sense are kept until T4 and T5. Config `war.lairEnergy` (false: the lair of before),
  `war.lairDetectBase` and `war.lairDetectMax` (registered, read from T5). The dump's lair has `lairEnergy`, `sim.py`
  prints `energy=`. `GameTestBases.registerLair` builds a real hall for lair tests; `LairGameTests` (5). **1247 unit
  tests, 509 GameTests.** Commits 5e22e8b, 7d29102 and 8ed3693.
  T3 (2026-12-03): the growth engine, additive. `LairBuilding` (saved in `BaseState.lairBuildings`), the buildings'
  cells and records (`structure/LairBuildings`, the records rebuilt from the buildings at load), `LairGrowth`
  (`begin`, `survey`, `step`: one block in plan order, skipping someone else's block, a cell where someone stands and
  an unsupported cell, 2 energy a block, regrowth in place, `complete`); the plan's side effects come from every
  base's plan as before, and `FCEvents.onExplosion` skips lairs (`blastRepairBase`). Nothing in a campaign begins a
  building yet (T4 and T5 do); the transient `BaseState.testGround` brings the quadrants onto a test field.
  `LairGrowthGameTests` (4), `LairGameTests` 13 and 14 extended. **1247 unit tests, 513 GameTests.** Commits 98ba467,
  d080e46 and 3b105aa.
  T4 (2026-12-03): nests in the campaign. Under the energy rules a lair forces its whole ground (`ChunkLoading.forceBase`
  with the square ±28 round its centre, 16 to 25 chunks; only the hall's box with `war.lairEnergy` false; what was
  forced is recorded per base, `ChunkLoading.forcedChunks`), finds a nest's site one quadrant a period (`LairSites`;
  `BaseState.barrenQuadrants` saved), and spends by an interim choice (`LairPolicy.interim`: repair, else buy to the
  cap, else grow a nest, else save; "can't act, can't pay"). The cap is `lairBaseCap` + 4 per working nest (the daily
  growth only with the key off); new monsters come out of the working nests in turn, then the hall. The spire is not
  grown yet (T5). `LairNestGameTests` (4), `LairGameTests` 7, 13 and 14 and `LairGrowthGameTests` 9 extended.
  **1250 unit tests, 517 GameTests.** Commits b9626cd, aebce42 and f5fb546 (another session's 003b079 and 64da611,
  "Weapons of new heroes", sit between the first two and touch none of T4's files).
  T5 (2026-12-03): the spire and the sense. `LairRuntime.senseRange` (`war.lairDetectBase` + 5 per standing bone block
  of the spire's column, at most `war.lairDetectMax`; 300 with the key off) is read once a step, before anything grows;
  `LairRuntime.sensed` gives the nearest standing settlement within it, horizontally (`LairRules.nearestSensed`; the 3D
  300 of before with the key off), and both the choice and the raid read it. The interim choice grows the spire while
  nothing is sensed (rule 4, "seek", after a repair, which takes the spire first while nothing is sensed); the spire is
  begun on the roof the first time it is grown (`LairBuildings.spire`, a root in each roof hole). It stops at the first
  settlement sensed until T6's rule 7, and until T6's rules 1 and 2 a lair that senses nothing buys no monster (seek
  stands above muster). `LairSpireGameTests` (3, GameTests 2 to 4), `LairGameTests` 14 extended; the lair
  tests now step through `LairGameTests.step`, which adds a record-only town 95 blocks west so a lair senses something
  and chooses as in T4. **1253 unit tests, 520 GameTests.** Commits d353571, 61815ec and 5a8a389.
  T6 (2026-12-03): the full choice. `LairRuntime.spend` reads `LairPolicy.decide` (the eight rules with `MIN_HOME` 4
  and the reserve 16; `LairPolicy.interim` removed). The threat: each step a monster on the lair's ground and not on a
  raid whose target or last attacker is a person on the ground (a faction NPC or hero, a player not in creative or
  spectator mode) sets `lastThreatAt` (`LairRuntime.threat`), and so does a lair monster's death on the ground that is
  not a generic kill (`LairRuntime.monsterDied`, from `FCEvents.onDeath`); 600 ticks. The server log says "Hollow lair
  N: <reason> (<what>, energy E)" when the reason changes, at most once a lair per 1200 ticks (`LairPolicy.describe`,
  `logDue`; the dump's fields are T7's). The raid party is taken by kind (`LairRuntime.party`, `LairRules.party`;
  the first in the roll call with the key off). `LairThreatGameTests` (GameTest 12), `LairSpireGameTests` 4 and
  `LairGameTests` 14 extended; GameTests 2, 3, 6, 7 and 9 adapted to rules 1, 2 and 7 (lair_energy.md 9.1). No config
  key. **1250 unit tests, 521 GameTests.** Commits 7ca4eae, fc405c1 and 7e0e2fb.
  T7 (2026-12-03): presentation and tools. A look at a lair (a passing look, and a recon trip's samples, the most any
  one saw, kept through a save) adds the buildings in sight to its report's note ("The Hollow lair seen, a spire about
  20 high, 1 nest"; `BaseWatch.lairSeen`, `LairRules.seenText`, the height to the nearest 5): shown on the station's
  map, read by no council, never what makes a lair seen. The dump's lair fields (`FCCommands.lairDump`; the buildings
  read with `LairGrowth.peek`, which marks nothing complete), the `FC_LAIR` log lines (`campaign/LairLog`), `sim.py`'s
  lair line, `rolltrack.py`'s `lair.jsonl` and `lair.log`, and `warcheck.py`'s lairs section (section 4, "Watching the
  lairs"). `LairLookGameTests` (2), `LairRulesTest` (2 more). A short headless run (to day 1.87, the raid interval
  lowered on that server only) wrote every kind of line, and two scouts' lair reports carried the text. No config key.
  **1252 unit tests, 523 GameTests.** Commits d4c9023, eb7caa5, 67f2802 and 5ac7061.
  T8 (2026-12-03): the docs. History item 23 with the owner's answers, the architecture rows of the lair's classes,
  this entry's commits, the live check's list (section 6), the ROADMAP row, BALANCE's and the design index's lines
  as built, the README's spire wording (breaking the column brings the range back toward 96, which reaches no
  starting settlement), and the pointers in `knowledge.md`, `recon.md` and `strategic_buildings.md`; no code, no config
  key (the toml written by the mod is unchanged). Commits 1c9ba2f, f9b1e7d and the follow-up with the review's
  corrections.
  In all: `LairRulesTest` (30), `LairPlansTest` (4) and `LairPolicyTest` (19); `LairGameTests` (5),
  `LairGrowthGameTests` (4), `LairNestGameTests` (4), `LairSpireGameTests` (3), `LairThreatGameTests` (1) and
  `LairLookGameTests` (2), each job-running one in its own `lair_...` batch. Every sabotage of the design's 7.3 was
  run in the task that built what it breaks and rerun against the full choice in T6, with each task's own (9.1).
  Checked by GameTest and a one-day headless run only: the campaign (T9) is still to come. **1252 unit tests, 523
  GameTests.**
  Review fixes (2026-12-03, `lair_energy.md` 12): two read-only reviews raised ten findings, all real (one in
  BALANCE.md's wording only, one a test gap). A nest site and each purchase need a way out of the nest's mouth
  (`LairBuildings.wayOut`, `LairRules.MOUTH_DROP` 3; `LairSites.evaluate`, `LairRuntime.shutNests`): no site whose mouth
  opens onto a step up, and a monster bought while a nest is walled or faces one comes out in the hall. The spire grows
  on past a block someone left in its cells (a held cell of the same building counts as support, `LairGrowth.supported`)
  and only where its block can stand (no lantern on a torch); every survey takes an open roof cell under the plinth as a
  root (`LairBuildings.rootSpire`), so a roof broken under it grows back; cells above the build limit are no part of
  the plan's count. A repair that cannot pay gives way to a muster that can (`LairPolicy` rule 3), so a player
  breaking a spire block each period cannot hold a lair from ever buying. A new campaign releases the old bases'
  chunks (`ChunkLoading.releaseAll` in `CampaignStarter`), and the load check drops block tickets no standing base's
  heart holds (`staleBlockOwner`). GT15 now probes the real tickets. BALANCE's garrison wording fixed ("in all").
  `LairReviewGameTests` (7), `LairPolicyTest` (20), GT15 extended, `aBlockNeverGrowsFloating`'s hole now a cobweb
  (an air hole is a root since finding 5). Ten sabotages run (`lair_energy.md` 12). No config key. **1253 unit
  tests, 530 GameTests.** Commit: "Lair energy review: ten findings fixed".

## 6. Known open items and ideas (none blocking)

- Scale: hundreds of NPCs and many bases (owner's question, 2026-12-03, verbatim: "Also one thing i was wondering, my
  vision of this mod would be in a late game state with lots of base and peharps hundreds of npcs, would it be ok
  performance wise or would it be too heavy  and doing some kind of offline simulation (like in stalker games) would
  be better?"). Today every base is simulated in full all the time (`util/ChunkLoading`: a settlement's box, about
  16 to 25 chunks, and a lair's ground stay force-loaded and ticking; a traveller carries a 3x3 ticket), with no
  offline mode. Measured so far only on the headless test server: 4.8 to 9 ms of the 50 ms tick with 48 to 71 NPCs
  (section 5); hundreds of NPCs are not measured. Answered in chat: no extrapolation; offline simulation would trade
  against the player-like rule (far work computed, not performed); middle steps are far NPCs thinking less often and
  far bases sleeping and catching up; the owner decides after numbers. **Planned:** a scaling leg alone on the box
  (after the lair round, with or right after the combined live check): staged NPC counts across more bases, mean and
  worst ticks, a profile of what dominates (chunk ticking points to sleeping far bases; NPC thinking or pathfinding to
  throttling far NPCs). No design doc before the measurement. The leg also runs one base-scale hero move (item 22,
  `docs/heroes-v2/notes/big_moves.md`) on a full base: tick time during the strike and the client frame time.
- Left by the arrows round (2026-12-03, `docs/design/arrows.md` 11.1). **What the live check (T13, `arrows.md` 9.4,
  run with the lair energy round's combined check) must measure:** per faction per day the base's arrows (the ledger)
  and those carried, `arrowStats` (fired, picked up, crafted, bought, ran dry), the shots per settlement fight and per
  lair fight (they replace the estimates of `arrows.md` 4.2), whether the flows add up within the arrows lost at deaths,
  archers holding a bow in a fight with arrows in a storehouse within 32 blocks, the blacksmith's arrows by day 4 and
  its tool orders keeping up, chickens and feathers a day, a trader's purchases where its village has a fletcher, the
  war rate against the knowledge campaigns (the hard defence stays), and tick time; then one day on an older save (the
  512 granted once, owed arrows delivered, the archers' single arrows in their backpacks). If any base falls below the
  target before day 3, or none is below 400 by day 7, `campaign.starterArrows` goes back to the owner. **Not covered by
  a GameTest** (each task's list is in 11.1): the director's call sites of the old-save grants, a raid called off
  during its stock stop, crossbowmen beyond the shot itself, night and reloads during a sweep or a run, digging flint by
  hand and its stall, the trader's trading loop and its budget zeroed at home. **Open:** (1) the trader's other wants
  still look home from the village (gear through `FactionStorage.findBest`, bread through the rationing flag), the
  knowledge leak of `arrows.md` 1 that the arrow budget does not copy; (2) holding the flint shovel swaps it with the
  item in the blacksmith's hand, which goes to the storehouse at the next unload (its hand is normally empty); (3) the
  fletcher role (`arrows.md` 5.5) is proposed to the owner only if the live check finds the blacksmith's tool orders
  falling behind. From the review of 2026-12-03 (`arrows.md` 13; the live check also watches its fixes: bows and
  sidearms breaking mid-fight, councils' parties against what marches): (4) a crossbow holding a load it would not
  shoot stays blocked until that load goes (firing it off at no target is for the owner); (5) a dry pick handed a
  spare sidearm counts at its fists in the party's power until it takes it; (6) the shortage line checks neither sticks
  nor what a village buys; (7) ranged parity (wave 2B) must keep every shot, focus fire included, on targets within the
  48-block follow range, or settle `strategic_buildings.md` 4.8's recon standoff anew.
- Left by the lair energy round (2026-12-03, `docs/design/lair_energy.md` 9.1). **What its live check (T9,
  `lair_energy.md` 7.4; the combined round, with the arrows' T13 above and the owner's answers' items (a) to (e)
  below) must measure,** on a fresh world with the last campaigns' seed and setup (20261107, `fc start 256`,
  `days.sh` 8 days, `rolltrack.py`, `warcheck.py`'s lairs section and `sim.py`'s lair line every quarter day; section
  4, "Watching the lairs"): (1) each spire begun within the first game hour and its first settlement sensed by day
  0.8 after the lair's building (model 0.55 and 0.69); (2) the first raid 30000 ticks after the building (day 1.28 on
  that clock), on the settlement of before (lair 5 on the Tide Alliance, lair 6 on the Ember Legion); (3) raid parties
  within 1 of the design's 5.2 and the monsters on days 1, 3, 5 and 7 within 2 of the model rerun with the
  campaign's own start hour and the survival and losses of (4); (4) the share of each raid party that comes home
  (the model assumes none) and the losses at home per day (the model assumes one per 0.8 day a lair), from the
  `FC_LAIR` deaths by place and killer; (5) each lair's first nest sited by day 1.5, in a diagonal quadrant, every
  cell within 28 of the centre and none in a base's plan or land or within the settlement clearance (72), every
  monster out of a nest at its leash within 600 ticks (none frozen), spires on the roofs and crowns lit at night; (6)
  no worker digs or fells a lair block and no NPC breaks one except by an explosion; (7) no settlement razed by the
  Hollow (the hard defence); (8) council raids on lairs still launched by day 7, with their outcome and losses
  against the lair's count at the launch; (9) passing looks at lairs telling the buildings, and recons counting
  within their rule; (10) tick time per day within 0.5 ms of the last campaign (6.6 to 8.8 ms) and at most 25 forced
  chunks a lair (T4's sprint on the server could not tell the forced ground's cost apart, about 3 ms either way); (11)
  with the viewer, a player breaking 6 blocks of a nest: the cap drops and the regrowth is seen and heard, and
  screenshots of a grown spire, a nest and a lair at night go to the owner. Also from the as-built notes: (12) lairs
  under their cap still reach it and begin their nests (a lair under its cap grows no nest and no spire beyond
  seeking, T1's note on the spawn tick); (13) after a server restart each lair's saved chunk tickets are back before
  its first step (T4). **Not instrumented yet** (T7): nothing logs a lair block broken and what broke it (item 6: the
  dump's `missing` per building shows only that blocks went), and nothing times a nest's new monster to its leash
  (item 5: the dump's monster places at each poll give only a rough look); the lead decides whether a probe comes
  before the run. **Reading the records:** a raider that died away stays in the lair's count until the roll call
  misses it (6000 ticks), so the lair buys its replacement only then; a fallen lair keeps its last decision, range
  and counted monsters in the dump; a generic kill (an operator's `/kill`, the Hollow's fall) gives no energy and no
  threat. **Open:** (1) a person who dies of a fall, lava or the void after a lair monster's blow has no killer, so no
  kill is carried home for that death (on the lair's ground it counts anyway); (2) an old save's lair starts with no
  energy, no buildings and the 96 range, with its monsters kept above the new cap (`lair_energy.md` 6.7): no older
  save was loaded in this round.
- Left by the lair energy review (2026-12-03, `lair_energy.md` 12). **For the live check (T9):** (14) every nest sited
  in the campaign has a way out (the dump's nests, and a look at each), and no monster stands for a day in a nest's
  spawn cell; (15) a player's torch or water in the spire's column and a broken roof under its plinth (viewer): the
  spire grows on and the roof grows back; (16) a new `fc start` on a world that had a campaign leaves no old base's
  chunks forced (`/forceload query` and the server's chunk count before and after). **Open, for the owner or lead:**
  (1) water as a held cell: a water source in the spire's cells counts as support like a torch, so the spire grows on
  above it, which bends "never floating" for a block resting on water; the default keeps a bucket of water from
  blinding a lair for good, and the strict reading is one line (only held cells with a collision shape count);
  (2) the raid party still may take a monster that stands in a nest walled up after it came out (no new monster is
  bought into such a nest); leaving such monsters out of the party is a small change in `LairRuntime.party` if wanted;
  (3) a roof broken in a ring wider than the plinth's 3 x 3 leaves the spire's roots nothing beside them, and the lair
  does not repair its hall, so that spire waits until something solid stands there; (4) a crown over a torch never
  grows, so a spire not yet complete stays one short (its sense is whole); (5) the way out is conservative: a slab or
  a carpet beyond the mouth counts as a step up, a drop over 3 as no way.
- Left by the owner's answers round (2026-12-02, recon.md 16.1). **What the next live check (the lair energy round's
  combined check) must look at:** (a) a woodcutter hit on its scaffold: it lands, takes the blocks left standing down
  (no stray block left for good, no woodcutter stuck in its errand loop) and finishes the tree; count the scaffold
  blocks left in the world at the end; (b) every watch through a spyglass: the `FC_RECON` lines' `optic` (set only by
  samples taken with the spyglass raised: "spyglass" on every watch of a scout that carries one, and a watch from beyond
  72 never without it) and, in a client, the pose (raised through the watch, lowered after it and when hit; the lines
  do not log the raising and lowering themselves); (c) coastal settlement sides: how many sides that were "no
  vantage" in water now find a column 1 or 2 deep, the dirt they use (a pillar in 2 deep water costs 2 more blocks),
  and that every such pillar comes down with the water back (no dirt left in ponds); a lair's water sides will not
  change (a lair is watched from the ground; 4 of R8's 6 blind orders were such lairs); (d) the plans' heroes: each
  "known, assumed home" hero against the truth at the launch (was it home?), heroes seen to fall kept out until their
  revival, the faction a freed hero is counted for, and whether assuming heroes home slows the war (launches per day
  against R8's 6 in 8 days); (e) heroes' last words at a faction's fall still said. **Open:** (1) the raid's
  `raidReconHeroes` (task R9, `HeroRaid`'s "a defending hero known to be home") still holds only the launching recon's
  heroes, not the heroes the council assumed home: whether a raiding hero should plan on them too is for the lead;
  (2) a hero removed by an operator (`/fc hero` commands) stays known to every faction that saw it and is assumed home
  for good (the factions cannot know it is gone); (3) `Scaffold.place` puts a block into water for every scaffold, so
  a woodcutter's pillar may now stand in a swamp's water too (not tested: the woodcutter's column search is its own);
  (4) the wading descent is needed only in 2 deep water (in 1 deep the scout stands on the bottom), so its sabotage is
  caught by the 2-deep trip alone; (5) the spyglass's glance waits 20 ticks a look on the climb, so a 20-block climb
  with a spyglass takes about 340 ticks longer (inside `VANTAGE_TICKS`); (6) wading is for a settlement's column only:
  a lair is watched from the ground, so the lairs blinded by water bands in R8 stay blind (a lair pillar or a wading
  ground look would be a new rule); (7) a hero the scout sees fall during the very watch that counted her: the
  recon's heroes are learnt at the watch's time (its last sample), which is newer than the fall carried home, so she
  is planned as home (rare; the code before counted her too, but it falls short of "unless its people saw that hero
  fall"); (8) the station's "Seen away in the last half day" line (`BaseInfo`) still lists enemy heroes by the half-day
  sighting rule, so it can name fewer heroes than the council's "known, assumed home".

- Left open by the review of focused reconnaissance (2026-11-26, `docs/design/recon.md` 17): (1) closed by the owner's
  answer ("remove", recon.md 16.1): no job resists knock-back now, the woodcutter on its scaffold included; (2) with knock-back on its
  pillar a recon scout hit up there now usually falls 12 to 20 blocks, often fatally: the live check (R8) saw no scout
  hit on a pillar in 18 watches (none held, none lost on a recon), so hits stayed rare there; (3) vanilla's target search still
  does not pick an NPC 6 or more blocks up, so a soldier passing below ignores the scout where it would attack a player
  (recon.md 8, deferred).

- Left open by the faction's fall (2026-11-25, section 5): (1) a member in an unloaded place stays an entity there until
  its chunk loads (it is dead for the roll call and the engine, so nothing loads it on purpose); (2) the rule reads the
  fall's stamp, so it applies to older saves too: a straggler of a faction that fell before this change dies when it
  loads, a member player of it at its next login, and its heroes are freed at the first second (an away hero gets its
  one feed line then); (3) a member player dies whatever its game mode (vanilla's kill reaches creative and spectator
  players); (4) a fallen Hollow's monster in an unloaded place dies when its chunk loads, as any member does (fixed by the
  review of 2026-11-25; before, it lived on as an ordinary monster); (5) design
  text still names pact allies where it is not built: `BOSS_HEROES.md` 3.12's "A pact" case and its own-side lines,
  `notes/kit-gaps.md`, and in `HEROES_V2.md` the leader diplomacy's "today's pact" (5.x relations, the save table),
  left for the owner's answer on that diplomacy; the retired `tools/herotool/prompt-template.txt` still says "make
  pacts"; (6) an NPC saved before campaign ids (2026-11-25) carries none, so the first `/fc start` after that leaves it
  alive as before (one recruited after the update is told apart). Seen in the live check (2026-11-25): (7) closed by
  the elimination follow-up (section 5): a member of a fallen faction (or of an ended campaign) brought into a loaded but
  not ticking ring (two chunks round a ticking area: another traveller's, a force-loaded chunk, a player's view beyond
  the simulation distance) stood there alive and still until it ticked; it now dies at the server tick after it joins,
  as the lair monsters do (`CampaignManager.memberJoined`), checked by GameTest only, not yet live; (8) a member killed
  by the fall in a chunk that unloads within its death animation is saved dead and finishes dying when it loads (no
  second drop), and one killed in a not ticking ring (at the fall, or now when it joins one) lies loaded and dead until
  the chunk ticks or unloads; (9) closed by the same follow-up: a hero dying with its faction said its "ally fallen" line
  for a member dying in the same tick ("Yara Flint... no!"); no hero mourns a death of its faction's fall now (its own
  `fallen` line is still said, and stays: the owner's answer of 2026-11-26, "yes", a hero dying with its faction keeps
  its own last words); (10) a scout's look of ruins whose
  heart's place it cannot see is reported as a standing base with an empty yard (Stoneguard's scout looked at Grove's ruins three times), so the first raid there finds them
  (since focused reconnaissance a passing look counts nobody, but a recon of ruins still watches an empty yard and the
  raid it allows finds them: recon.md 8);
  (11) not of the fall: the Ember scout Garo Pike stood in water 148 blocks from home for 1.4 days ("Retreating home",
  "no route", 0 stuck recoveries) until his faction fell.
- Left open by focused reconnaissance (2026-11-26, `docs/design/recon.md`, section 5 "Focused reconnaissance"): (1)
  done: the live check, R8, ran on 2026-11-26 (section 5, recon.md 18); what it left is the last items of this list; (2)
  `logic/leader/Talents`' SPYMASTER text ("base reports carry garrison counts") must become an improvement of the
  focused recon when the talent is built (recon.md 9); (3) the cave miner takes no amethyst cluster (only a branch
  tunnel's geode feeds the spyglass; recon.md 5.9); (4) equal treatment: vanilla's target search never picks an NPC 6 or
  more blocks above a soldier, so an enemy passing below a recon pillar ignores the scout where it would attack a player
  there (recon.md 8; a combat item for later, which would touch woodcutters' pillars too); (5) a member player files no
  recon and no sightings, and a scout-duty hero's flight or climb as a vantage is left for later; (6) a passing look
  still shares the 24-report cap (a recon's report is apart); (7) a fallen faction's soldiers stay in other factions'
  sightings until they age out (half a day), so a council may wait that long for an army that is dead (recon.md 8); (8)
  `warcheck.py`'s "waits on the reserve alone" leaves the gear out (two thirds of the count head for head against the
  party), an estimate; (9) seen in R6's headless run (section 5): no recon order before a faction has six soldiers at
  home (its party rule; an operator recruited soldiers at day 3.1 to start them), Grove's recon scouts climbed only 8 to
  10 blocks (once 16) and never got a good look at Ember or Stoneguard (short of dirt, most likely: the trip and the
  dump do not show the dirt it carried; R8 found the same seat of trouble, below), and 9 of 28 reported orders came home
  blind on every side tried. Seen in the live check R8 (recon.md 18): (10) closed by the recon follow-up (2026-11-26,
  section 5, recon.md 3.8): a recon scout short of dirt whose first dig search, round the point toward the target, finds
  no patch (Grove's own woodland, most likely) now searches its whole home area before it sets out, and a trip that
  cannot climb for want of dirt gives its order back with no side tried and no failure counted (the lead's default for
  the rule question, which the owner may revisit: only an order's first such return is free); checked by GameTest only,
  not yet live; (11)
  lairs on the coast stay blind: the bands without a vantage were mostly open water and the ground looks met a hill (4
  of 6 lair orders blind or empty-handed, one of them a scout cornered by a zombie on the way; Ember's lair never seen
  in 3 orders), and a scout needs a column on land; (12) what a recon cannot know decided both lost raids: recruits
  hired in the half day after the watch (Grove went from 5 to 9) and a hero away on her work at the watch (Natsuho
  fishing 74 blocks out) home at the raid; (13) a faction's fall is unseen by others, so two councils raided
  Stoneguard's ruins on recons of an empty yard (recon.md 8, as designed); (14) the spyglass's deeper band found no
  column the eyes lacked in this world (only Grove ever made one); (15) not of reconnaissance: a Grove miner's branch
  tunnel at y=15 met an underground lake and he walked to the flooded face for two days (542 stuck recoveries) before it
  cleared.
- The roll call's open items (`docs/design/missing_npcs.md` 13-14: the survey, the council's view of an enemy base, the
  retraining and the blacksmith, the lookout's line, the raid's 3-day bound, a far miner's crossings) were taken up by
  the knowledge review (2026-11-19, `docs/design/knowledge.md`); `/fc hero info` (player-side) stays. Left open by that
  review (its section 10): work-site choice (mine sites, fishing stands, groves, tree claims) keeps clear of other
  factions' bases, corridors and claims it never saw; a cave miner's marks and a mine's worked-out or resting state are
  written at the face; a woodcutter's far scaffold columns are swept unseen; a miner reads the storehouse's pickaxes for
  a resting mine before walking home; a raiding hero picks its goal with defenders it cannot see and keeps a berth round unreported bases; an
  escaping hero's refuge is among its faction's truly standing bases. Kept as an exception for the owner's word: the
  Hollow senses settlements within its detection range (300 blocks until lair_energy T5; since then 96 plus 5 per
  standing block of its watch spire's column, at most 256, as the owner accepted on 2026-11-26; section 2, item 23)
  (the pact sworn at once was the other, until the owner removed pacts on 2026-11-25). Balance to watch: with walls 5
  high, a scout outside sees little of a yard, so most estimates rest on the prior (a garrison like the council's own):
  since the review of the review (`knowledge.md` 11) factions raid an unseen settlement once their own garrison is 7 or
  more (before it: only at 9 or 12, and never at 10 or 11), and counter-attack only after seeing an enemy weakened
  (losses at their walls, fading over two days, or a scout's look). Left open by the review of the review: a scout's
  pending reports are capped at 24 (a base seen late on a long trip can be dropped), a fisherman walks home before it
  fishes far water it found, raiders' kills at the target do not lower the estimate.
- Left open by the knowledge live check (2026-11-25, `docs/design/knowledge.md` 12, for the owner): (1) **the war's
  balance**: of 15 settlement raids in two campaigns, 2 took their target (the Tide Alliance on Stoneguard both times);
  the rest lost every raider or were beaten back: most estimates rest on the prior (a blind look), and parties of two
  thirds meet walls, archers, the alarm and often a hero; (2) **the loss model's calibration**: the estimates built on
  enemy soldiers seen falling at home were the worst ("about 0" or "about 1" against 3 to 6 soldiers, often with a hero;
  the launch tables in `knowledge.md` 12): each loss should fade from its own time, a blind look should neither replace
  an older look nor clear the losses seen since, and a base whose raiders fell keeps at least `homeDefenders`; the first
  two need a `Report` save change; (3) a pact against a conqueror nobody has found: closed, the owner removed pacts
  on 2026-11-25 (and kept the hard defence: no war balance change for now, items 1 and 2 wait for more tools and heroes);
  (4) a
  Stoneguard miner stood at the storehouse stand overnight (day 2.49 to 2.96, status "Walking to the storehouse", a full
  backpack, the storehouse's cobblestone one under the junk limit) and went back to work at dawn: once, cause not
  found; (5) stuck recoveries: the workers' mean reached 25 at day 7.25 (median 2), nearly all two Grove miners whose
  branch tunnels at y=14 to 15 run 120 to 170 blocks from home, and a hauler and a woodcutter; not of the knowledge
  review: Grove's miner at the same mine's far face had 169 by day 6.6 in the roll call's check before it, while miners
  in branch tunnels as long elsewhere stay under 30; (6) the turn-home in the field ("its time is up, the party turns
  home") was said once, by a party that never left (the frozen archers), and not seen in a party at its target.

- Left open by the review of the round (2026-11-19, `HEROES_V2.md` 15.9 "Review of the round"): the walk round stands at
  most 4 blocks from its target (`EdgePlay.STAND_MAX`), so a ranged hero with a knockback shot would give up its distance
  to aim it (no move in the slice is one); the 15 s kill-credit window counts from the push, so a receiver that climbs
  out of lava and burns on past it dies with no killer; an `ignite` or `freeze` with no damage records no credit (none in
  the slice); heroes and NPCs still use portals while the campaign's look-ups (`HeroManager`, bases) are the overworld's
  (a hero's revival and own-side check no longer read the overworld for another dimension); the water landing pours
  under where the NPC falls, not where a fast push will land it.
- Left open by checkpoint 2 in game (2026-11-19, `HEROES_V2.md` 15.2 "Checkpoint 2 in game"): the owner's review of the
  look (14.4 gate 4, `docs/heroes-v2/previews/game/cp2/`); Natsuho's ground marks are her charcoal accent, faint on dark
  stone or at night (a lightness floor on marks would fix it); a hero shuffling under about 0.05 blocks a tick plays the
  walk at its 0.6x floor, so the feet slide a little; a boss hero raiding into a defended base falls fast to its soldiers
  (Natsuho went from 60% to her escape in about 5 s), so the smoke cast neither phase-locked move (Cat Reflex, Purifying
  Dance).
- A hero's explosive move does not yet blast a raid's breach spot (`HEROES_V2.md` 6.18 "When"): the spot is
  `docs/design/breaching.md` X1's `BreachPlanner` and the breach on a raid X3's (ROADMAP phase 2); `HeroBlasts.blastAt`
  is the hook to call. Until then a hero blasts walls only where its fights land.
- The stuck recovery (`NpcNavigator.tryRecoveryTeleport`, up to 4 blocks across and 2 up or down to a safe spot nearer
  the goal) can hop any NPC through a 1-thick wall: the review of A10-A12 saw a raiding hero pressed against a shut iron
  gate hopped into the yard (heroes now wait at a shut gate with no trip running). A soldier pressing a shut gate on a
  raid may still do it; a check that the spot is on the same side of a base's walls would close it for everyone.
- Movement (see `docs/design/notes/stuck-pits.md`): NPCs that fall into a ravine beside a base now climb out
  (dig-out continues until a walking route exists, ways up first); waypoints and partial paths avoid pits; new
  bases slope the ground beside the walls even over ravines. Left: the gate choice does not know about pits; the
  dig-out escalation rounds (`DigOut.escapeHeading`) have no GameTest (never needed live); NPCs on tree canopies
  get down only through the "perched" rule after a stall.
- Builders keep 24 cobblestone/cobbled deepslate/blackstone for stone tools (a base once built its last cobble
  away and its mine rested forever).

- Soldiers against a target they cannot walk up to (request 7, `docs/design/notes/combat-unreachable.md`): tested
  (174 unit tests, 137 GameTests, sabotage checks), reviewed (a server crash in `OpenGateGoal` fixed; a 1x1 hole,
  a block put back in a doorway, a player just behind a fence, soldiers shut in a pen after the fight, arrows while
  waiting, workers, allies' edits: see the notes' "Review" section), and **checked live with a real client as the
  player** (the notes' "Live check": pen, doorway, pillar, hole, pit; the pit trap, the pen exit after a long fight,
  a factionless player's pillar, a 2 s wait in the opened doorway and never-repaired doors were fixed there). Not yet
  checked in a multi-day campaign with a player, nor a player on a wall or roof, or arrows. Found on the way: the melee
  swing cooldown is 20 ticks for every weapon (vanilla's goal ignored the weapon interval the docs describe); kept, the
  owner's choice. A gate left open by an NPC that dies in it stays open until the animal carer next goes through it.
  Soldiers (and archers) jump into a player's 1x1 hole and fight there; a pit left in a yard is not repaired (not
  part of any plan). Second live check ("Live check 2"): fixed the pen's far fence, monsters held at home and wounded
  workers in a pit; left for the owner: a lone soldier walking straight at a player who hits it every 12 ticks is
  kept off by the knock-back (vanilla mobs too; a player's 3-block melee reach for soldiers would end it but changes
  every fight's balance; on 2026-11-12 the owner chose to keep soldiers player-like: no knockback resistance, no longer
  reach), and animals can slip out of a pen while many soldiers go in and out over a long fight (the
  carer brings them back). Live testing tip: `/fc admin dump` now gives each NPC's exact position (`xyz`), its `pursuit`
  mode and counters and its `path`; a client can be driven with `xdotool` (installable with apt) to place blocks and
  hit (`tp` with explicit yaw/pitch to aim; `tp ... facing` takes the feet, not the eyes).
- A base keeps at most `maxOpenMines` (3) active mines. Roadmap phase 1: a miner left without a site now helps in
  an open mine of its base, on another level (`docs/design/notes/phase1.md`, "Two miners share a mine"); it is still
  retrained after half a day without a mine of its own when the base needs another role. Tested (160 unit tests,
  116 GameTests); not yet checked in a campaign.
- Tall trees (request 6, `docs/design/notes/tall-trees.md`), what is left:
  - **An unexplained trunk loss.** One hand-grown giant jungle tree lost its trunk below the crown with no
    woodcutter, builder or miner near it. The crown and 8 logs were left floating. It looks like fire under the
    canopy in a thunderstorm; watch for it.
  - **Dirt supply depends on the ground.** Ember's miners brought 727 dirt, but Grove had 21 and Stoneguard none. A
    woodcutter keeps up to 32 once fetched, while builders also use dirt. Roadmap phase 1: a woodcutter now digs its
    own from flat open ground when the storehouse has too little (`docs/design/notes/phase1.md`); a base on bare stone
    still has none. Reviewed (night rule, unreachable patches, the blacksmith's axe count fixed); not yet checked
    in a campaign.
  - **Mega tree farms.** A 2x2 stump replanted as four saplings grows a mega tree again (bone meal), so the same 10
    sites gave 29 fellings in six days. That is good wood, but woodcutters spend most of their time there.
  - **Still left standing:** mangroves, huge mushrooms, trees no single pillar reaches, and trees with any log in
    protected wood.
  - **A woodcutter that dies on its pillar** leaves the half-felled tree on its stump. Its pillar is taken down by the
    next woodcutter.
  - **No direct test for the deferred Regrowth.** The deferral waits until the woodcutter is out of the trunk's room.
    It is random, so it has no GameTest of its own; the bone meal GameTest covers the same room check.
  - **The flake is explained.** `woodcutterComesDownItsScaffoldForAnErrand` failed when the suite reached night at
    its start: the woodcutter went home after one empty search pattern and packed bread, so it later ate on its pillar
    instead of coming down. The test now takes such food back, and `decide()` finishes the search before going home
    for the night (`docs/design/notes/phase1.md`).
- Scouts retreat home from enemy *soldiers* (by choice, see §2.5). The drowned rule (only trident drowned are
  archers; swimming monsters count only when close or hunting) came after the last campaign: re-check in the next
  one that scouts no longer make hundreds of sidesteps along rivers.
- Structure detection was verified live for villages and an outpost (hand-placed scout); woodland mansions only by
  GameTest (none within reach of the test maps). The map legend and markers were checked on a real client.
- A base with no needs keeps a fisherman whose rod broke until string comes in (by design, documented).
- Heroes after the combat engine's live check (`HEROES_V2.md` 15.2 "Combat engine in game"), for the owner or C
  content: five Ember swordsmen kill a level-2 slice hero (119 health) in about 10 s, since every soldier lands within
  its own hurt window (6.15 keeps the same rules for everyone; a balance call); a thrown hero keeps a melee weapon's
  damage in its throw (a thrown hero's file should hold no melee weapon); Natsuho on fisherman duty flinches from water
  while wading (her `water` weak point, at most once in 20 s); once Hinae's bar was not seen in the wild (not
  reproduced). The mobility engine (A10) is driven by A11's links and travel flights and A12's fights, raids and
  escapes; checked in the viewer and two campaign days on 2026-11-19 (`HEROES_V2.md` 15.2 "Mobility in
  game"); still to see: the broom, wings and a dive's own clip on a real model. A
  hero woodcutter still builds the dirt pillar for a tall tree (a climber's or a flyer's own way up is L5m's, with
  12.4's mobility at work).
- A woodcutter's long walk to a far tree is not restarted after a survival errand (it can skip the tree for 12000
  ticks). `MinerJob.site()` counts storage pickaxes every tick while a mine rests (cheap).
- The agreed plan for what comes next is `docs/ROADMAP.md` (phases 1-5; keep its Status column current). Smaller
  ideas not on it: water bonus in base siting, headframes/covers over mine mouths.

## 7. Release checklist

1. `./gradlew build` + `./gradlew test` + GameTests green; campaign check for behaviour changes.
2. README/BALANCE updated (test counts in README "Testing"), `docs/factionclash-common.toml` regenerated if config
   changed (copy the file a fresh server writes).
3. `cp build/libs/factionclash-0.1.0.jar download/` and put `sha256sum` on README line 13 (`SHA-256: \`...\``).
4. Commit with the rules in `/CLAUDE.md`, push, report to the owner in English (what changed, what was verified,
   what is left).
