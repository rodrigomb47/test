# Design records

- `worker-redesign-spec.md`: the final design for self-chosen mine sites, the fenceless woodland and real-water
  fishing, as agreed before implementation (written at commit f90ec43).
- `notes/step1.md` … `notes/step6.md`: what each implementation step did, its deviations from the spec and its
  review. `notes/scouts.md`: the scouts' structure reports and monster evasion. `notes/fixes.md`: the 17 problems
  found by the adversarial review of the redesign, the problems seen in campaigns, and how each was fixed.
  `notes/stuck-pits.md`: NPCs trapped in a ravine beside a settlement's wall, a miner pacing at its mine's landing
  and NPCs pacing in a gateway (a 15-day campaign), with causes, fixes, the GameTest and the live results.

- `breaching.md`: a design not built yet (2026-11-18): ROADMAP phase 2's TNT expert, explosive breaching on raids by
  any NPC or hero that carries TNT, the defenders' answers, and how ordinary NPCs live with lethal terrain (the
  owner's "no need for anyone to be civil in battle"), with a list of further tactics proposed to the owner. Updated
  2026-12-02 for the owner's answers of that day: the trapper's TNT bait in 6.5, lava from the walls in 7, and what
  section 13's two dated notes allow; and on 2026-12-03 for his answer to `trapper.md` 11 (13's third note).

- `missing_npcs.md`: deaths far from home are not known at once (the owner's request of 2026-11-13; built
  2026-11-19): what a faction knows of its members (here, away, missing, presumed dead, known dead), trips' expected
  returns, witnesses and the news they carry home, heroes, the kill feed's place, config, save format and tests.

- `knowledge.md`: what a faction knows (the knowledge review of 2026-11-19, built): ruins seen, a raid's plan, a
  miner's shift, retraining and the blacksmith at home, news; its war council section is now a summary of
  `recon.md`, the estimate model it replaced kept as history.

- `recon.md`: focused reconnaissance (the owner's rule of 2026-11-25, built 2026-11-26 in tasks R1 to R7 and R9 to
  R12; live check R8 on 2026-11-26; the owner's answers on it built 2026-12-02): a war council judges an enemy defence only by a scout sent to watch that base, the
  plan with its reserve, the sightings, the spyglass, the operators' tools; its as-built notes are 3.8 and 5.7 to 5.10.

- `arrows.md`: archers use arrows up and starting bases hold plenty (designed 2026-11-25, the owner's answers of
  2026-11-26 in section 10; built 2026-12-02 and 2026-12-03 in tasks T1 to T12, its as-built notes in 11.1; reviewed
  2026-12-03, its findings and fixes in section 13; the live check, T13, comes with the lair energy round).

- `lair_energy.md`: the Hollow's energy (designed 2026-11-25, the owner's answers of 2026-11-26 in section 10; built
  on 2026-12-03 in tasks T1 to T8: T1, the pure rules, T2, the energy in the game (gathering, kill energy, paid
  spawns), T3, the growth engine, T4, nests in the campaign (sites, the cap by nests, the forced ground, an interim
  choice), T5, the watch spire and the sense it grows, T6, the full choice (the threat, the garrison, the reserve, the
  log line, the raid party by kind), T7, presentation and tools (the buildings a look tells, the dump's lair fields,
  the `FC_LAIR` log lines, the tools' lair lines), and T8, the docs; their as-built notes in 9.1; reviewed 2026-12-03,
  its findings and fixes in section 12; the live check, T9, comes with the combined round, beside `arrows.md`'s T13): lairs that gather energy and spend it on nests, more
  monsters and a wider sense of settlements.

- `strategic_buildings.md`: a design not built yet (2026-12-02, for the owner's request of 2026-11-26): strategic
  buildings beyond workstations, the home watchtower built from a template and its vision rule (more sight on an open
  platform, more again with a zoom tool raised to the eye), the lookout, signals, and faction outposts that are never
  bases (tower posts first); its critique is section 14, the owner's questions section 12. The owner's second answer
  of the same day is in 12 too: the tower warning as a person's call (5.2); and so is his separate message of that
  day: lava, piston gates and obsidian walls (2.3).

- `vanilla_coverage.md`: a plan not built yet (2026-12-02, for the last sentence of the same request, "every element and
  weapon/tool of vanilla minecraft"): 280 vanilla elements, what factions do with each today and the gap against a
  player, placed in five waves that fit the ROADMAP phases, with four gates (the kill credit, monsters that hunt NPCs,
  ports of rules vanilla gives players only, monsters that appear only round a player); its critique is section 8, the
  owner's questions section 6.

- `trapper.md`: a design not built yet (2026-12-02, for the owner's second answer of that day on the points
  `strategic_buildings.md` 13 left open, and his separate message on lava, piston gates and obsidian walls): the
  trapper, a civilian specialist who builds vanilla traps at player speed (covered pits, wire and plate traps that fire
  dispensers, powder snow trenches, cobweb screens, dispenser lava, and TNT bait left at a distance from the walls), the
  trap register (the owner's "base anotations") its own people read and avoid, what enemies can learn of a trap, each
  main-base trap's counter, and the guards' lava pour from the walls (who pours: the owner's decision since
  2026-12-03); tasks TP0 to TP9, the owner's questions section 11 (answered on 2026-12-03,
  "All the latest questions : default": each takes its default), its critique section 12.

These are historical working notes. Log files and world copies they mention lived in a temporary folder and are
gone. Where the notes disagree with the code, README.md or BALANCE.md, those win.
