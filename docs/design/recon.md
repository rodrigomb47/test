# Focused reconnaissance: a council judges a defence only from a scout sent to watch it

Design, 2026-11-25, reviewed the same day (section 13 lists what the review changed), updated the same day with the
owner's answers to its questions (section 14 lists what they changed), and that update reviewed (section 15); the
owner's answers of 2026-11-26 are section 16. Built on 2026-11-26 in tasks R1 to R7, R9 to R12 (section 11; the
as-built notes are 3.8, 5.7, 5.8, 5.9 and 5.10, and where they and the design differ, the code is the truth); two
reviews of the build found eight faults, fixed the same day (section 17); the live check, R8, ran on 2026-11-26 (section 18). It replaces the estimate model of `docs/design/knowledge.md` section 1 (the prior, the losses seen
at home, every passing look).

## 0. The owner's decisions, and the design in brief

The owner's words (2026-11-25):

* "Its fine to keep a hard defence, i believe as more tools and hero presence are introduced things will change"
* "Only estimate enemy defence when the scout or other related role makes a report of what he saw while focused on this
  particilar task"
* "Lets remove the pacts thing, if a faction gets eliminated, all of their members dies" (built by another workflow;
  nothing here uses pacts).
* The answers to the first version's three questions (section 14): "they can assume that what they saw is not the enemy
  mainforce, also when the tech phase arrives, there will also be items that should facilitate like drones or
  binoculars"; a second scout for watching: "ok"; the Hollow's sense: "monster lairs can automatically gather energy
  and spend energy. Its energy can be spent on extra buildings nearby, more monsters or increasing detection range"
  (designed in `docs/design/lair_energy.md`).

The design in brief:

1. A war council estimates an enemy settlement's or lair's defence **only from a focused report**: a scout ordered at
   home to watch that one base, which walks there, finds a vantage, watches for a minute and carries what it saw home to
   the station. Nothing else feeds the estimate. There is no prior, no loss counting, no raid party's look and no
   passing look.
2. A scout outside 5-high walls sees none of the yard (section 3, table 3.2). A **dirt pillar** (the woodcutter's
   `Scaffold`, a player's nerd-pole) of 10 to 20 blocks (12 to 14 on a gate side), 61 to 72 blocks from the centre, sees
   32 to 60% of it. The scout climbs block by block, looking after each block, and stops two blocks above the first
   height where the look is good enough. At 61 blocks or more no place in the yard within the guards' 48-block reach has
   a line of sight to it, so a player standing there would be just as safe from the yard's guards (section 3.5; soldiers
   passing outside the walls are the one difference left, section 8).
3. A look is **good enough** only when at least 8 of BaseWatch's 25 yard points (32%) and the yard's middle are in view.
   A worse look is a **blind report**: "could not see inside". It never becomes "about 0 defenders" and never lets a
   council launch.
4. The scout **counts faces**: each soldier is counted once, by its UUID, over a 1200-tick watch. This models a player
   who watches a yard for a minute and keeps track of each soldier by where it walks and what it wears (not by name
   tags: vanilla shows a mob's name tag only under the crosshair, a few blocks away, and never beyond 64 blocks).
   Guards change posts about every 8 to 10 s. In the model, from the height where the scout actually stops (two blocks
   above its first good look), this finds 99% of a garrison on average and at least 95% from the worst vantage (section
   3.4). The estimate is that count with no extrapolation, and the council treats it as a **floor**, never the whole
   army (item 8).
5. A report is **fresh for half a day**. The council orders a recon half a day before its raid interval ends. A council
   with no fresh, good report on a target does not launch on it.
6. The **counter-attack** keeps its 3 to 2 rule but now rests on an urgent recon, against the soldiers counted (and,
   with R11, the strikers our people saw walk away from our walls). Inside the raid interval the council picks its target
   only among the factions that struck us, so a weaker bystander cannot block it. Enemy soldiers seen at our walls no
   longer lower any estimate: they make the council send a scout to their base once the fight is over (section 6).
7. Replaying the 16 logged council launches with the reserve of item 8 (section 5.4): 6 would still go with the same
   party (9 without the reserve). The 3 it stops were parties of 3 sent against 4 or 5 soldiers, and every raider who
   set out died; both logged wins still go. Of the 6 that go, 4 failed, 3 of them against Hinae. Expect about 35 to 50%
   of today's launches. Fewer parties are sent against more soldiers than they number, but the hard defence the owner
   keeps, not the estimate, still decides most launches.
8. **The count is a floor** (the owner's answer, section 5.5). The council plans against the count plus a **reserve**:
   half again the soldiers counted. At half again, two thirds of the plan is the count itself: a council attacks with
   at least as many soldiers as its scout counted. A base seen empty gets no share, so the raid on an emptied base stays
   possible. Lairs get no share for now. **Added beyond the answer** (the owner welcomes additions when told; question 1
   asks to keep it): the reserve becomes the soldiers of that faction its own people saw away from that base in the
   last half day and did not see fall, when they are more than the share, and the enemy heroes its people saw in that
   time that the watch missed join the plan. These **sightings** are built last (R11), changed none of the 16 logged
   launches, and never make an estimate: without a fresh good recon nobody launches.
   The launch line says what the plan rests on: "against about 4 defenders and Hinae Shirasuzu (scout Edrin Cole, day
   5.2) and a reserve of 2 (half again the 4 counted)".
9. **Optics** (section 5.6). The vanilla spyglass is never behind a tech level. A scout carrying one watches from up to
   96 blocks instead of 72: a deeper band with more clear columns and hills, not a shorter pillar. The owner had it
   built at once (2026-11-26, section 12 question 3): R12, before the live check (as built: 5.9). Phase 6's drones (over the middle of the yard: 80 to 88% of
   it) and scouting vehicles slot in as rows of data; what binoculars give beyond a spyglass is Phase 6's to set, since
   under these rules an optic at the eye changes only the reach.
10. The owner agreed to a **second scout** for watching (section 2.4). How the Hollow finds settlements now belongs to
    the lair-energy design (section 8); the Hollow still estimates no defence.

## 1. Who does a recon

| Who | Recon? | Why |
|---|---|---|
| **Scout** (`NpcRole.SCOUT`, `ScoutJob`) | **yes** | the role whose job is to go and look; it already walks far, steps round monsters and reports at the station |
| **A hero on the scout duty** (`behaviour.duty: scout`; `HeroLoadout.dutyRoleId` makes it a scout, and it runs `ScoutJob`) | **yes**, exactly as a scout | a hero on a worker duty does that job as that worker does (A4). Its flight or climbing as a vantage is left for later (section 8) |
| The talents `SPYMASTER`, `CARTOGRAPHER` (a leader's, `logic/leader/Talents`; a scout-duty hero's mastery, `logic/hero/WorkMastery`; both pure rules that the game does not read yet) | not now | the hooks for later: SPYMASTER would shorten the watch or name the heroes seen. Its leader text today says "base reports carry garrison counts"; when it is built it may only improve a focused recon, never give a passing report a count (section 9) |
| Soldiers on a raid, raiding heroes (`FactionState.raiders`, `HeroRaid`) | **no** | they are attacking, not watching: their looks never feed an estimate. They still bring home the ruins they saw or made (section 7). They file no sightings for the reserve yet (5.5) |
| Scouts on sector trips (exploring) | **no** | a passing look tells **where** a base is and that it stands (walls seen). It carries no count. The enemy soldiers and heroes it meets away from their base come home as **sightings** for the council's reserve (5.5), never as a count of a base |
| Cave explorers, traders, fishermen, miners, woodcutters | **no** | not their task; their trips never go to watch a base |
| Guards at home, and any member at home | **no** | they see enemy soldiers at our walls; that **triggers** an urgent recon (section 6), and each enemy soldier or hero seen is a **sighting** for the reserve (5.5); it is not a report on the enemy's home |
| A member player | no change | players file no base reports today; a player-filed recon is a later item |
| The Hollow | n/a | it estimates no defence (section 8) |

A hero on the wall top of the base it watches is not a vantage, for two reasons. First, no code puts it there:
`WallEntry` runs only for a hero in a raid party, after the muster, when the party is 24 blocks from the walls
(`HeroRaid`); it chooses a way over the wall and down inside (flight, a climb, a glide), never a stand on the top, and
its jump-up links reach 3 blocks, not today's 5-high wall. Second, the wall top is inside the base's alarm box
(`defenceAlarm`: the walls plus 4, up to 16 above the floor), so a hero standing there is an intruder that any member
within 24 blocks with a line of sight hands to the guards. Its coverage, for the record, is in table 3.3. The unbuilt
"scouting ahead" of `MOBILITY_AND_WORK.md` (a flyer on a raid circling the target and feeding the faction's report)
is a raid party's look and must not feed an estimate either (section 9).

## 2. When the council orders a recon

### 2.1 Orders, and where they sit in `FactionDirector.raids`

`raids()` returns early in five places: while a raid is out, on the `raidEndNews` wait, under `interval / 4`, while
`t - startedAt < interval`, and when `party <= 0`. The recon orders run **after the first two and before the last
three**, with the soldier census moved up so the party size is known:

```
raids(): [raid out: unchanged, watchTarget keeps only ruins] return
         [raidEndNews wait] return
         census (soldiers, draftable, party)              <- moved up, unchanged
         ReconOrders.settle(...)                          <- lapse orders whose scout is missing; drop fallen targets
         nextRaidAt = max(f.lastRaidAt, data.startedAt) + interval
         if party > 0 and (t >= nextRaidAt - RECON_LEAD or an urgent recon is due, section 6): ReconOrders.place(...)
         [interval / 4 gate] [data.startedAt + interval gate] [party <= 0]
         inside the interval with no faction that struck us since our last raid: return (no target, no line)
         judge every report with a USABLE focused recon (2.3) and choose one the party would go against now first,
           then the least plan in our soldiers (5.4, as built since section 17); inside the interval only among the
           settlements of factions that struck us since our last raid (5.4, 6);
           none: LAST_COUNCIL "waiting for a scout's report"
         go / wait on the plan, 5.5 (two thirds at the interval; 3 to 2 inside it, only against a faction that struck us, 6)
```

**What makes the council want a judgement (the order window):**

* **Interval nearly ripe:** `t >= nextRaidAt - RECON_LEAD`, where `nextRaidAt` is the end of the raid interval
  (`data.startedAt` before any raid: the first war's gate is gone, `no_mercy.md` NM1). `RECON_LEAD` = 12000 ticks, half
  a day.
* **The enemy struck us** (urgent, section 6): enemy soldiers of a faction were seen at home since our last raid
  (`struckBy[faction] > lastRaidAt`), the counter-attack window is open (`t >= lastRaidAt + interval / 4`; as built,
  `ReconRules.counterWindow`, the council's own gate: inside the interval, so never before the faction's first raid (its
  first-war clause went with `no_mercy.md` NM1), section 17), the base's
  alarm has been quiet for `NOTICE_MEMORY` (600 ticks: the fight is over, so the scout does not walk out through the
  attackers), and no good recon of that faction's nearest base was made since the strike. A strike seen while our own
  raid was out is acted on at the first pass after the raid's end, as long as the window is still open.
* Inside the window, a target qualifies when it was **never judged**, its last focused report is **stale**
  (older than `RECON_FRESH`) or **blind**, and it is not backing off (2.4).

**Which target, when several qualify (one order at a time):** an urgent target first; then a target never judged,
nearest first; then a stale one, the lowest last estimate first (the likely target), then the nearest. Lairs and
settlements are in one list.

**How many at once:** at most one ordinary and one urgent order open per faction (`FactionState.reconOrders`, at most 2).
Each is taken by one scout. A target is never ordered twice while its report is fresh or an order on it is open.

**Orders are given at home.** The order is written at the station. A scout takes it only at home: at the station when
it reports (`REPORT`), or at the storehouse before it sets out again (`ScoutJob`'s `HOME` state, where it unloads and
picks its next trip; an open order wins over exploring). A scout out exploring does not know of it until it is home.
This is player-like: news reaches people where they are.

**How an order ends** (`ReconOrders.settle`, every pass; each ending is one of the faction's own observations):

| ending | counts as |
|---|---|
| its scout reports at the station with a good recon of the target | done |
| its scout reports with a blind recon | a failed attempt (back-off) |
| its scout reports with no recon of it (it retreated, or found no vantage within reach) | a failed attempt |
| its scout goes MISSING, or is known or presumed dead | a failed attempt (lost) |
| its scout is no longer a scout (retrained) | reopened; not a failure |
| its scout is home holding no trip for it (its trip did not load, or a retraining away and back rebuilt its job; section 17) | given back at home (`ReconOrders.release`), open again; not a failure |
| untaken while the target's report turned fresh by other means, or the target was seen in ruins | dropped |
| untaken for `RECON_FRESH` | dropped; the next pass may place it again |

Without these endings, an order whose scout came home empty-handed would block every later order, since 2.1 allows one
open order per target and two per faction.

### 2.2 What the council does while it waits

It launches on no target without a usable report. It may launch on another target whose report is fresh and good. Its
line says so, for example `LAST_COUNCIL`: "waiting for a scout's report on stoneguard base 3 (ordered day 4.10, Edrin
Cole on the way)". With no usable report on any target, it does not launch at all. This is the owner's rule, not a
fault. A target with a usable report whose plan its party cannot meet waits with the plan's line (5.4).

### 2.3 A usable report

A report is usable when it holds a **good** focused look (section 3.4: at least 8 of the 25 points and the middle in
view, watched at least `RECON_MIN_WATCH`) and that look is **fresh**: `now - recon.at <= RECON_FRESH` (12000).

`RECON_FRESH = RECON_LEAD`, so a report made in answer to an order is still fresh when the interval ends: it cannot be
made before the order. A council that judged "wait" re-judges at most every half day, each time on a new recon. A report
does not drift toward anything as it ages. Stale means "order a new recon", never "assume something".

### 2.4 Deadlocks and spam

| Case | What happens |
|---|---|
| No scout alive | the existing need "no scout left" hires one; it takes the open order at home |
| The only scout is away exploring | an order not taken within `RECON_WAIT` (6000) adds the need "a scout to watch the X settlement", while the base has fewer than `RECON_MAX_SCOUTS` (2) scouts. Decided: the owner agreed on 2026-11-25 ("ok", section 14) |
| The recon scout dies (unseen) | the roll call reports it MISSING by its recon plan plus the grace (2.5). The order lapses as **lost** and the target backs off. Should the scout walk in later with a blind report, its sides count and the failure does not count twice (section 17) |
| Scouts die every time at one target | the back-off doubles with each consecutive failure: 12000, 24000, then 48000 at most. Other targets are reconned first, and each loss costs one recruit at the most every half day |
| A recon comes back blind | the target backs off `RECON_RETRY` (12000). Its next recon starts at the first side not yet tried (3.5), so after two trips all four sides have been tried |
| A target blind on every side (trees, a hill, a wall too high for the 20-block cap) | it stays unjudged and backs off up to 48000 at a time: a council never launches on it. This is the owner's rule, not a fault; the live check counts the targets that never got a good recon (10.4) |
| Every target is blind or backing off | no launch: the councils wait. The live check counts and reports this time (10.4) |
| Enemy soldiers pass the pillar (the vantage is on the gate axis, the enemy's road) | the scout holds still on top and keeps watching; it does not come down into them (3.5). The hold is bounded by `RECON_HOLD_MAX`, and the trip's plan allows for it (2.5), so a live scout does not go MISSING for waiting |
| Spam | one open order per target, two per faction. An urgent order at most once per `interval / 4` per enemy faction. No orders while the faction's own raid is out |

### 2.5 The recon trip's plan (roll call)

`ScoutJob.tripPlanTicks` gets a recon branch: `Whereabouts.reconPlan(now, departedAt, blocks)` = `walkTicks(blocks)` +
`RECON_VANTAGE_TICKS` (4800: two sides, each a climb and a descent of up to 20 blocks, about 660 ticks; the walk round
between the two gate sides, about 200 blocks, 2000 ticks at the plan's 10 ticks a block; and a hold of up to
`RECON_HOLD_MAX`, 1200) + `RECON_WATCH_TICKS` (1200) + `walkTicks(blocks)`, from departure. It is fixed when the scout
leaves, like every trip. For a target 250 blocks away that is 11000 ticks; MISSING comes at 13400 (with the 2400 grace)
and PRESUMED_DEAD 12000 later. The real trip takes about
4500 to 6500 ticks: 1250 ticks each way at a walk, about 170 to climb 14 blocks, 1200 to watch and about 300 to take the
pillar down by hand (15 ticks a block of dirt, and the drop), plus about 1000 for a second side.

The need "follow-up for overdue scout" today reads `departedAt + SCOUT_OVERDUE_TICKS`. It reads the roll call instead:
the base's only scout is MISSING. That works for both trip kinds.

## 3. How a recon sees a yard behind 5-high walls

### 3.1 The model

Throwaway Python scripts (in the design session's scratchpad, not kept in the repository; every number they produced is
below) reproduce `BaseWatch.look`:

* the 25 yard points: `reach = half - 2` (22), at `centre + 0.5 + {-22, -11, 0, 11, 22}` on both axes, 1.5 above the
  floor;
* rays from the observer's eyes (1.62 above its feet), stopped by every block with a collision shape (`ClipContext.Block.COLLIDER`).
  The test is exact: a voxel walk with box tests;
* the blocks from `BaseLayout`: the wall ring y 0 to 4 with crenellations at y 5 every other block, closed gate doors
  (`OpenDoorGoal(this, true)` shuts them behind everyone), the station, storehouse, workshop and two houses (walls 0 to 3,
  a roof at 4), the lantern posts, and in the **grown** layout the five 7x7 expansion houses (`ProjectLayouts.house`);
* flat, treeless land at the base's floor level outside. Real ground has hills (better) and trees, which stop rays
  (worse; the grove pad lies outside the west gate). This is why the procedure in 3.5 climbs and **looks** rather than
  trusting a height from these tables;
* eyes at 1.62 for every faction NPC (`ModEntities`: `eyeHeight(1.62F)`); a scout-duty hero whose form changes its eye
  height looks from its own eyes, and the climb finds its own height.

The review rebuilt this model independently from the same sources (an exact segment-and-box test, the same blocks, the
doors' and panes' thin shapes) and got the same tables to the point, except on the diagonal, where the column's rounding
moves a height by one block. Section 3.3's tables are the review's, for the band the design now uses.

### 3.2 From the ground: nothing (the live result reproduced)

Share of the 25 points in view, eyes 1.62 above flat ground:

| distance from the centre (from the wall face) | 32 (7.5) | 40 (15.5) | 48 (23.5) | 56 (31.5) | 64 (39.5) |
|---|---|---|---|---|---|
| north, south, west, east | 0% | 0% | 0% | 0% | 0% |
| north-west (a corner; 32 on the diagonal is inside the wall ring) | inside | 0% | 0% | 0% | 0% |
| the gate line, west, **doors open** | 20% | 20% | 20% | 20% | 20% |

(An earlier version showed 36% for the north-west corner at 32 blocks: that column, (-23, -23), stands inside the wall
ring. From the ground outside the walls no side sees any of the 25 points.) The doors are shut behind everyone, so the
gate line is a glimpse, not a vantage. This matches the last live campaign: 23 of 26 passing looks saw none of the yard.

### 3.3 From a height: pillar or high ground (N blocks above the floor)

Share of the 25 points in view; `*` marks a look that also has the **middle** (the plaza point) in view. **S** is the
start layout and **G** the grown one (five expansion houses). The band a recon uses is 61 to 72 blocks from the centre
(3.5); the rows at 52 to 60 are the designer's first band, kept for comparison.

| side, distance | N=8 S/G | N=10 S/G | N=12 S/G | N=14 S/G | N=16 S/G | N=18 S/G | N=20 S/G |
|---|---|---|---|---|---|---|---|
| west (gate), 52 | 20/16 | 40*/32* | 40*/32* | 40*/36* | 56*/44* | | 56*/44* |
| west (gate), 56 | 20/16 | 28/24 | 40*/32* | 40*/32* | 44*/36* | | 56*/44* |
| west (gate), 61 | | | 40*/32* | 40*/32* | 40*/36* | 56*/44* | 56*/44* |
| west (gate), 68 | | | 36/28 | 40*/32* | 40*/32* | 40*/36* | 52*/40* |
| south (houses), 56 | 16/8 | 20/20 | 40*/20 | 40*/20 | 40*/32* | | 60*/40* |
| south (houses), 61 | | | 40*/20 | 40*/20 | 40*/20 | 52*/32* | 60*/40* |
| south (houses), 68 | | | 28/20 | 40*/20 | 40*/20 | 40*/20 | 48*/32* |
| north (halls), 56 | 12/0 | 32/12 | 40/20 | 40/20 | 52*/24* | | 60*/40* |
| north (halls), 61 | | | 40/20 | 40/20 | 40/20 | 60*/32* | 60*/40* |
| north (halls), 68 | | | 40/20 | 40/20 | 40/20 | 40/20 | 60*/32* |
| north-west, 56 | 20/8 | 24/8 | 40*/20* | 40*/24* | 40*/24* | | 40*/24* |

The east side gives the same numbers as the west, to the point. Smallest pillar (0 to 24 tried) that gives a **good**
look (at least 8 of the 25 points and the middle in view), on the side's axis, with the range over the columns up to 8
blocks to either side of the axis in brackets:

| side | 61 S / G | 64 S / G | 68 S / G | 72 S / G |
|---|---|---|---|---|
| west or east (a gate) | 12 (10-12) / 12 (10-16) | 13 (12-13) / 13 (12-17) | 13 (11-13) / 13 (13-18) | 14 / 14 |
| south | 12 / 17 | 13 / 18 | 13 / 19 | 14 / 21 |
| north | 17 / 18 (17-18) | 18 / 19 (18-19) | 19 / 20 (20-21) | 21 / 21 |

(The designer's first band, for comparison: gate sides 10 to 13 at 52 to 64 blocks, south 10 to 13 / 15 to 18, north
15 to 18 / 15 to 19, the north-west corner 11 to 13 on the start layout and never on the grown one.)

So on a gate side a pillar of 12 to 14 blocks on the axis is good from 61 to 72 blocks on both layouts; columns off the
axis on a grown base need up to 18 (the expansion houses at the gate's corners). The other two sides need 17 to 21 on a
grown base, which is why the cap is 20 and the gate sides come first (3.5). In the band, no single vantage sees more
than 60% (start) or 48% (grown) of the 25 points, because several points lie in 2-block alleys between the halls and the
wall: the near side's row of points, 1.5 blocks inside the wall, is never in view from outside. Every point is seen from
**some** side. Two opposite vantages see 68 to 80% (start) and 40 to 60% (grown). A finer grid over the open yard only
(81 points, those inside a building or under a roof left out) gives nearly the same shares: 42 to 58% from one gate-side
vantage at N 12 to 16, 73 to 79% from two. The 25-point grid stays (no change to `BaseWatch`'s grid for settlements).

Other vantages:

| vantage | 25-point share, start / grown | used? |
|---|---|---|
| a hero on the wall top: west wall at the gate / north middle / south middle / NW corner | 60 / 24 / 64 / 12% and 40 / 4 / 16 / 4% | no: inside the alarm box (section 1) |
| a flying hero hovering N blocks up | as a pillar of N | later (section 8) |
| a tree top | as high ground, if it can stand there; leaves stop rays | not sought: NPCs do not climb trees, and woodcutters thin the trees near a base |

**Note of 2026-12-02.** The owner answered "only for towers" to the lead's sent item 1 ("Height bonus only from built
towers? Default: yes, so no bonus from hills, dirt pillars, trees or flying heroes"; `strategic_buildings.md` 12,
question 1). So the pillars, high ground, tree tops and hovering heroes of this section only give line of sight over
obstacles, as the rays above measure; none of them raises a sight range, and the tables stand. The code read on
2026-12-02 agrees (`ScoutJob`, `ReconVantage`, `ReconRules`, `BaseWatch`, `EnemySightings`, `StructureSightings` and
the hero lookout talent in `HeroTalents`): none of its looks gives a sight range bonus from height.
`BaseWatch.reconSight` and `ReconVantage.band` use the optic's fixed range across the ground, `EnemySightings` and
`StructureSightings.look` use fixed boxes, and the hero lookout talent a fixed `alarm_radius`. One dormant
data entry names such a bonus: the lookout talent's `sight_alarm_plus` 16 with `from_height` 6
(`logic/hero/WorkMastery.java`, its `personal(TalentId.LOOKOUT, ...)` line), which no game code or test reads yet.
By sent item 1 ("only for towers"), when that talent is built its `from_height` counts only on a built tower, never
on a pillar, hill or tree. A tower's factor on a recon comes with `strategic_buildings.md` (task ST6). The
owner also said yes to NPC sight through glass and panes (sent item 7; `vanilla_coverage.md` U3, wave 1A). The base's
buildings have glass pane windows (`BaseLayout.building`), so the coverage tables of this section must be re-run when
U3 lands.

### 3.4 Watching over time: counting faces

`GuardJob` sends each guard to a random post (the inner side of each gate, the plaza, the station stand **indoors**, the
staging chest). It stays until its timer passes `160 + random(200)`, a bound drawn afresh every tick, so a stay ends
after about 160 to 200 ticks (rarely more), and then walks to another. Every 6000 ticks it visits the storehouse
(indoors). Guards keep their posts at night (faction NPCs do not sleep). Model: guards walking at 0.2 blocks a tick in
straight lines, a look every 40 ticks (the scout's cadence), and 12 to 40 trials per cell. Garrison counted, as a share
of the truth, from one vantage at 56 blocks with N=14:

| vantage (coverage) | watch | distinct faces / coverage | max(faces, mean in sight / coverage) | **distinct faces** |
|---|---|---|---|---|
| west (48% open yard) | 1200 | 2.09 | 1.29 to 1.33 | **1.00** |
| south (42%) | 1200 | 2.37 | 1.13 to 1.22 | **1.00** |
| north (44%; every post hidden) | 1200 | 2.17 to 2.20 | 0.95 to 0.96 | **0.95 to 0.96** |
| north (44%) | 2400 | 2.28 | 1.00 | **1.00** |
| west + east, split watch (73%) | 1200 | 1.37 | 1.33 to 1.35 | **1.00** |
| north + south (73%) | 1200 | 1.37 | 1.00 to 1.04 | **1.00** |

Spreading the faces over the unseen share of the yard (the lead's example) counts the garrison 1.4 to 2.4 times. Guards
who walk through the part in view are already counted, so the area correction counts them again. **Distinct faces**
finds the garrison. Over many vantages (5 sides, 52 to 60 blocks, N 4 to 16, both layouts, 6 guards), the share of the
garrison counted against the vantage's coverage:

| 25-point coverage | watch 600 | watch 1200 |
|---|---|---|
| 0 to 9% | 5% | 8% |
| 10 to 19% | 34% | 51% |
| 20 to 29% | 65% | 83% |
| 30 to 39% | 81% | 93% (worst vantage 29%) |
| 40 to 49% | 87% | 96% (worst vantage 71%) |
| **at least 8 points (32%) and the middle in view** | 94% (worst vantage 72%) | **99.1% (worst vantage 92%, worst single watch 67%)** |

Coverage alone is not enough: a vantage that sees 40% of the yard but only its corners misses the guards' routes. The
**middle** decides. Hence the rule: a look is **good** when it has at least 8 of the 25 points (32%) and the middle in
view, held for a watch of at least `RECON_MIN_WATCH` (600) ticks. The planned watch is `RECON_WATCH_TICKS` (1200).

The scout stops climbing at a height it chose, not at a random good vantage. At the height the procedure actually
reaches (17 vantages: west, south, north and north-west at 53, 56 and 60, both layouts; 6 guards; 30 trials each):

| where it stops | watch 1200: mean (worst vantage, worst watch) | watch 600 |
|---|---|---|
| the first good height | 98.5% (93.3%, 67%) | 91.0% (72.2%, 33%) |
| **two blocks above it** (the procedure, 3.5) | **99.1% (96.1%, 67%)** | 93.3% (77.2%, 33%) |

The review rewrote the guard model on its own (the posts and routes of `GuardJob`, the station and storehouse reached
through their doors, the per-tick stay rule above, 0.2 blocks a tick, a sample every 40 ticks, eye-to-eye sight on a
half-block grid, 6 guards, 40 watches per vantage) and ran it on the band the design now uses:

| vantages (cap 20) and where the scout stops | watch 1200: mean (worst vantage, worst watch) | watch 600 |
|---|---|---|
| gate sides at 60 to 63, both layouts: the first good height | 98.0% (89.2%, 67%) | 89.7% (74.2%, 33%) |
| gate sides at 60 to 63, both layouts: two blocks above it | 99.1% (94.6%, 67%) | 94.2% (80.0%, 33%) |
| **every side within the cap, 61 to 72 blocks, both layouts** (121 vantages), two blocks above | **99.4% (94.6%, 67%)** | 95.0% (79.6%, 33%) |
| the same, start layout only (63) | 99.9% (98.8%, 83%) | 97.4% (93.3%, 50%) |
| the same, grown layout only (58) | 98.8% (94.6%, 67%) | 92.5% (79.6%, 33%) |

Seven columns of the band have no good look under the cap (north at 68 to 72 on the grown layout, north and south at
72): the column search moves on to another column or side. A **small garrison**: from the gate sides at 61 blocks, a
garrison of 3 was never counted as 0 (nor as fewer than 2 at 1200 ticks) in 300 watches per vantage; a lone soldier was
missed in up to 16% of 600-tick watches on a grown base and up to 3% of 1200-tick ones. Every council keeps at least
`homeDefenders` (3) at home, so a good recon's "about 0" means the garrison is gone from the yard; where it went, and
whether it may come back, is the reserve's question (5.5).

This is a model of guards only. Soldiers who stay indoors the whole watch are not counted, and heroes and the Hollow's
monsters move by other rules. The live check measures the count against the truth (10.4).

### 3.5 The vantage procedure (settlements)

1. **Blocks.** Before leaving, the scout takes `RECON_BLOCKS` (22) dirt or coarse dirt (`Scaffold.isItem`) from its
   storehouse and keeps them when it unloads (its `keep` rule, as a woodcutter keeps `Scaffold.CARRY`). If the storehouse
   is short, it digs the rest by hand from open ground outside its own walls box, under `DirtDig`'s rules, as a
   woodcutter does (`DirtDig` speaks of the woodcutter's forest radius; the scout uses its own base's home area instead).
2. **The side.** It looks for a side with a gate (doors in the wall, seen as it approaches; `BaseLayout` puts them west
   and east), the one facing home first, then the other gate side, then the side facing home, then the last. At most
   `RECON_SIDES` (2) sides per trip. A further attempt on the same target starts at the first side in that order not
   yet tried (the report keeps a 4-bit mask of the sides tried, `reconSidesTried`, cleared by a good recon), so a blind
   side is not tried first twice and two trips cover all four. It walks round from one side to the next outside the
   standoff, never across the alarm box.
3. **The column.** On that side's axis through the gate, ±8 blocks sideways, at a Chebyshev distance from the centre of
   `RECON_STANDOFF` (61) or more and a horizontal distance of `RECON_SIGHT` (72) or less. Among the columns it can walk
   to, it prefers the axis and the ground nearest the standoff, and on uneven land the highest standing ground (higher
   ground means a shorter pillar), with a solid top (not water or leaves), open sky for 22 blocks and a loaded chunk, in
   no base's plan or alarm box. A column it cannot walk onto is not ground: the top of an old pillar, a tree, a roof.
   * **Why 61: the guards' sight, the same for a player.** Guards pick a target with vanilla's
     `NearestAttackableTargetGoal` (`FOLLOW_RANGE` 48, a line of sight eye to eye). Checked over every place a guard
     can stand in the yard (a 1-block grid, eyes 1.62 up), for every column 8 blocks to either side of each axis and
     every pillar height from 6 to 22, both layouts (run at 59, 60, 61, 64, 68 and 72 blocks): from 60 blocks out no
     place within 48 blocks has a line of sight to the scout's eyes; at 59 up to 9 places do, and at the designer's 53
     between 11 and 21 places did at the height where the scout stops (the staging chest's guard post among them, on the
     east side at N 10 to 12). The walls hide the scout from the near half of the yard, and the far half is more than
     48 blocks away. 61 keeps one block of margin.
   * The designer's band (53 blocks) was safe only because of a quirk of vanilla's targeting: for a target that is not a
     player, `NearestAttackableTargetGoal.getTargetSearchArea` is `inflate(range, 4.0, range)` (read in the 21.1.209
     sources), so a guard never picks an NPC 6 or more blocks above it, while a **player** on the same pillar is found
     by `getNearestPlayer` at any height and would be attacked. A rule that keeps an NPC scout safe where a player
     would not be breaks equal treatment, so the standoff does not rely on it for the yard's guards. (Soldiers passing
     below the pillar are the one case the quirk still decides: "If enemies come near", below, and section 8.)
   * 61 is also outside the alarm box (the walls' half 24 + 4 = 28) and outside the box in which a base notices an
     approaching hero (that box + `FightMobility.APPROACH_SIGHT` 24 = 52, only for heroes).
   * `RECON_SIGHT` (72) is the focused look's reach; a passing look keeps `BaseWatch.SIGHT` (64). A player sees much
     farther; the band 61 to 72 gives the column search 12 blocks of depth instead of 3.
   * The east vantage lies inside the enemy's work belt (`BaseLayout.WORK_AREA_EAST` reaches 78 blocks), the west one
     just outside it (58): enemy workers may pass; they are civilians and do not attack.
   * **As built (task R4a, `work/ReconVantage`).** The search returns every column of a side it can stand on, ranked by
     `ReconRules.GROUND_ORDER`: the axis first, then each line one block farther off it (the left before the right);
     along a line the highest standing ground first, then the nearest the standoff. So higher ground wins along a line
     but never pulls the scout off the axis (a column off the axis of a grown base needs up to 4 blocks more of pillar,
     table 3.3). "Can walk to" is read from the land: the band and 4 blocks round it, walked from that edge by steps of
     at most one block up and drops of at most three, under leaves too; a column's top must be solid and not leaves, a
     log, a block entity or a built block (`WorkSafety.builtBlock`: planks, cobblestone, glass, a roof). The base's plan
     is tested block by block (the ground and the 22 cells over it), not on the plan's bounding box: a settlement's
     plan holds its outside paths (the east landing and the path to the grove pad, 31 to 34 blocks out), so its box
     would cover open ground. The alarm box is the walls' half plus 4 of every base still standing, the scout's own and
     the target included (a GameTest base's own half; `FactionDirector.defenceAlarm` uses the layout's half for every
     base, the same for real ones). The ground under a solid overhang is read at the overhang's top (the heightmap's),
     so a lair's vantage under a rock ledge is not found; one under leaves is. The walk itself is R4b's: when the scout
     cannot get to the first column, it takes the next. `PillarClimb` (beside `Scaffold`) is the climb and descent
     the woodcutter drives, lifted out of `WoodcutterJob` unchanged, with the look at each block as a hook.
4. **Climb and look.** At the foot it looks once from the ground: natural high ground may already be good. Then it pillars
   up as a woodcutter does (`Scaffold.place`, `Scaffold.holdStill`, a `Scaffold.Pillar` saved with the job), looking
   (`BaseWatch` recon sample, 3.6) after each block from 4 up. At the first height whose look is good it climbs
   `RECON_CLIMB_PAST` (2) more blocks while under the cap (3.4: the worst vantage then counts 95% rather than 89%), then
   stops. The cap is `RECON_PILLAR_MAX` (20; table 3.3: 12 to 14 on a gate side's axis, 17 to 21 on the other sides
   of a grown base).
5. **No good look at the cap.** It takes the pillar down and walks round to the next side (step 2). After 2 sides it goes
   home with a blind report ("could not see inside", with the best coverage it had).
6. **Watch** `RECON_WATCH_TICKS` (1200) from the top (3.6).
7. **Down.** It breaks the pillar block by block under its feet, the blocks going back into its backpack (as a woodcutter
   does, 15 ticks a block of dirt by hand), and leaves nothing behind. Then it goes home (`RETURN`, then `REPORT`).

**If enemies come near.** The vantage is on the gate axis, which is the road the enemy's parties and workers use, so
soldiers will pass below. A player on a nerd-pole stays up while a patrol passes, and so does the scout:

* An enemy soldier, hero or player in sight within `RECON_THREAT_RANGE` (16) blocks: the scout holds still on top and
  goes on watching (what it sees still counts); it does not start down while one is that close.
* It comes down early only when it is **hurt** (an arrow, a blow, a monster's shot) or a block of its pillar is broken
  under it. Then the watch ends, it comes down block by block (a drop would hurt more) and retreats home as today. What
  it saw counts only when the watch had already lasted `RECON_MIN_WATCH` and was good; otherwise the report is blind.
* A watch that ends with an enemy still within 16 blocks waits on the pillar for it to leave, at most `RECON_HOLD_MAX`
  (1200 ticks), then comes down regardless. The hold is part of `RECON_VANTAGE_TICKS` in the trip's plan (2.5), so a
  scout that waits is not reported missing for it.
* **The one difference from a player left.** The yard's guards cannot see the scout (above), but a soldier passing below
  can. Vanilla's target search (`inflate(range, 4.0, range)` for a target that is not a player) means it never picks an
  NPC 6 or more blocks above it, while a player on the same pillar would be attacked. This quirk is older than this
  design and holds for every NPC on a pillar (a woodcutter's too). The hold rule is written so that it does not matter:
  if the guards' search is ever made the same for NPCs and players (a combat item for later, section 8), a passing
  soldier will shoot or break the pillar, and the hit or the broken block brings the scout down as for a player.
* Monsters are handled by its usual step-aside rules on the ground. On the pillar it cannot step aside: a hit ends the
  watch as above. The pillar of a scout killed up there stays standing (a player's would too).

### 3.6 What a watch records

Every 40 ticks (the existing `observe` cadence) the scout takes one `BaseWatch` sample of the target. Over the watch it
keeps:

* the **union of the yard points** seen (a 25-bit mask); the coverage is its share;
* whether the **middle** point was seen at least once;
* the **distinct soldiers** seen, by UUID (the model of a player keeping track of each soldier it watches; the runtime
  entity id is not used, since it changes when the chunk reloads and the saved accumulator would then count one soldier
  twice), each with its visible power (`FactionDirector.power`: armour worn and weapon held) at its last sighting;
* the **heroes** seen, by hero id, with their war power at full strength (as `BaseWatch.seenHeroPower` does today);
* the watch's first and last sample times, and the vantage ("pillar 12", "high ground", "ground").

`BaseWatch.look` is split in two. A **passing look** (exploring, or on the way) reports the base's position and that its
walls or people were seen; it carries no count and no heroes. A **recon sample** returns the point mask, the middle flag,
and the soldier and hero ids with powers. It uses the same rays and the same `hasLineOfSight` for soldiers.

### 3.7 Lairs

`LairLayout` contradicts "lairs have no walls". A lair has 4-high walls with 3-wide, 3-high gaps in the middle of each
side and a roof over the 13x13 hall. `BaseBuilder.spawnLairMob` spawns zombies (60%) and skeletons at the lair's spawn
point inside the hall and leashes them 10 blocks from the centre (`restrictTo`; `FCEvents` adds
`MoveTowardsRestrictionGoal`). `FCEvents` also gives every zombie and skeleton (`CombatRules.huntsNpcs`), lair monsters
included, a goal to target faction NPCs. A zombie's `FOLLOW_RANGE` is 35 (vanilla), and its search box reaches 4 blocks
up and down, so a scout watching from the ground is in it. Today's grid (`reach = half - 2` = 5) lies inside the roofed
hall, where a pillar sees less (the roof stops it). The monsters live on the ground round the hall.

| lair grid, vantage | ground | N=4 | N=8 | N=12 |
|---|---|---|---|---|
| hall grid (today), on a gap's axis, 24 / 48 | 20%* / 20%* | 12%* / 20%* | 4% / 12%* | 0% / 8% |
| **ground grid (reach 10)**, on a gap's axis, 32 / 48 | **52%* / 60%*** | 48%* / 60%* | 40% / 52%* | 56% / 56% |
| ground grid, a corner (north-west), 48 | 36% | 36% | 36% | 36% |

Decision: lairs follow the **same rule** (an enemy defence; a lair is a target). The differences:

* the lair grid is the monsters' ground: `reach` = the leash (10). The middle is the point by the heart;
* the vantage is the **ground** on one of the four gap axes, at `RECON_LAIR_STANDOFF` (46: the leash 10 + a zombie's 35 +
  1) to 64 blocks from the centre. No pillar: the roof hides the middle from above. If one axis is blind (a hill, trees),
  the next axis;
* the count is distinct monsters by entity, power 1 each.

The guard model says nothing about wandering monsters, so for lairs there is no evidence yet that counting faces finds
them all; the live check measures it (10.4). Three more things the review checked in the code and the 21.1.209 sources:

* **The roof has holes.** `LairLayout` leaves one roof block in nine out at random and breaks a third of the walls' top
  course. From the ground it changes nothing (the review's runs on three random lairs: 60% with the middle at 46 to 60
  blocks on a gap axis, every time; the gaps decide); from 8 to 12 blocks up the holes move the share between 52 and
  68%. The table above is the lair with no holes.
* **46 holds for most zombies, not all.** `Zombie.handleAttributes` may multiply a zombie's follow range by up to 2.5 at
  spawn when the regional difficulty's special multiplier (`DifficultyInstance.getSpecialMultiplier`) is above two
  thirds. That multiplier grows with the world's age (from day 3, slowly), the moon and the chunk's inhabited time; on
  normal difficulty a young world stays below it, on hard a long-inhabited chunk can pass it. The live check counts
  recon scouts attacked at lairs (10.4). Equal treatment holds here: a zombie finds a player with the same follow
  range, so a player at 46 blocks is as safe as the scout.
* **Every hostile monster in the box counts.** The sample counts every hostile monster in sight near the lair, a wild one
  at night too (lair monsters wear a leather helmet when they spawned without one, but wild ones may wear one too, so a
  player could not tell them apart either). At night the count errs high, so the council waits rather than launches.

**Since the lair energy (lair_energy T2 to T7, 2026-12-03).** The paragraph above tells the lairs of before, still
those with `war.lairEnergy` false. Under the energy rules (the default) a lair buys each missing monster with its
energy, of the kind that keeps a mix of 7 zombies to 5 skeletons, and it comes out of a working nest's inside (two nests
take turns) before the hall's spawn point; the five starting monsters are free, as before. Every one keeps the 10-block
leash round the centre (`BaseBuilder.LAIR_LEASH`), so one out of a nest walks back onto the ground this grid covers. A
lair's cap is 5, 9 then 12 monsters by its nests. The nests stand in the four quadrants, every cell at least 12 blocks off
both axes, so none stands between a gap axis's vantage and the grid; the watch spire stands on the hall's roof over the
heart (section 8). A look at a lair also tells, in the report's text only, the spire's height and the nests in sight
(lair_energy T7); no council reads it, and the count is the monsters' as before.

### 3.8 As built (task R4b): the scout's trip

`ScoutJob` runs the trip; `work/ReconTrip` holds its state and saves it with the job. Where this list and the sections
above differ, the code is the truth:

* **Taking the order.** A scout takes its base's open order (the urgent one first) at the station after it has told its
  reports, or at the storehouse before it would set out exploring; an open order wins over exploring. Out on an
  expedition it knows of none. It plans the trip from what its faction knows: the report's position and kind (a
  settlement's gates west and east, a lair's on every side) and the kept report's `reconSidesTried`.
* **Dirt.** Its keep rule holds 22 dirt (coarse dirt tops it up) through every unloading. Short of 22 at the storehouse
  it takes dirt, then coarse dirt, from there, then digs the rest once a trip under `DirtDig`'s rules within its own
  base's home area (`RollCall.homeRadius`, outside every walls box plus 4). Its first search is round a point 12 blocks
  outside its walls toward the target (`ScoutJob.digSeed`); once a search finds no patch worth digging, the next one
  goes over the whole home area (`DirtPatch.homeSeeds`: seeds 5 apart round the base's centre whose 7 x 7 windows reach
  every cell that may be dug there, nearest that first point first, so round both sides of home from the target's
  side). A patch dug out is followed by another search of the same kind; ground it could not get to (the walk took
  three times the plan's pace for its length and 400 ticks, or 3 route failures) and a patch that gave it nothing are
  kept out of the dig's later searches. It stops with 22 carried, with a full pack, after 2 searches without ground
  (`ScoutJob.MAX_DIG_SEARCHES`) or after 2400 ticks (`ScoutJob.DIG_GIVE_UP_TICKS`), and sets out with what it has. So
  its own tree farm, a field or water on the target's side no longer sends it out short while open ground lies on
  another side of home (the follow-up to section 18's "dirtless trip", 2026-11-26; before it, the first search that
  found no patch ended the dig at once). A lair needs no dirt.
* **A trip that cannot climb for want of dirt** (the lead's default of 2026-11-26 for the rule question section 18
  left; the owner may revisit it). A climb at a settlement's column that stops below the cap with no good look and no
  block left to place ends the trip there: the side is not judged, only its dirt ran out. It comes down its pillar (the
  blocks back in its pack) and walks home by the corners as from any watch, bringing nothing of the target. At the
  station its order is given back (`ReconOrders.noDirt`: open again, ending `REOPENED`, as for a trip lost to a reload,
  `ReconOrders.release`; the `FC_RECON order_end` line says `why` "no dirt"): no side is marked tried, no failure is
  counted, nothing is filed, and its trip's other reports are told as usual. The scout takes the order again at once
  and digs before it sets out. Only an order's first such return is free (`ReconOrder.noDirtReturns`, saved): a later
  trip on it counts a dirtless climb as any (the side tried, the blind look a failure), so a base with no dirt to be had
  does not send its scout out for ever on an order that never ends.
* **The way there, round and home.** To each side's axis just beyond the standoff, by the corners of the standoff's
  square when it comes from another side (`ReconRules.round`: one corner for a side next to it, two for the opposite
  side, round by the side facing home); and when it is done, round by those corners to the side facing home before it
  walks home, in a retreat from a hit or a broken pillar too. Each leg may take three times the plan's pace for its
  length and 400 ticks. Monsters and enemy soldiers on the ground are stepped round or retreated from as on any trip (a
  monster met on the way out is stepped round and the corners kept; a step aside never goes inside the target's
  standoff square, `ScoutJob.insideReconStandoff`; enemy soldiers that turn it home send it straight home); on the
  pillar it holds still. It turns home when the plan has only the walk home from the target's centre
  left; from the far side its way home by two corners is about 130 to 150 blocks longer than that walk (about 1300 to
  1500 ticks at the plan's pace, some 1900 with a 20-block pillar to take down first), inside the roll call's
  2400-tick grace, so a live scout out of time is not reported missing.
* **The column.** The side's columns are searched once at the side (`ReconVantage.columns`); it tries to walk to at most
  6 of them (`ScoutJob.MAX_COLUMNS`), then gives the side up. A barrier block is no ground (a GameTest's walls).
* **In shallow water** (the owner's answer of 2026-11-26, section 16 item 3: the live check's blind sides were mostly
  open water). As a player can, a scout builds its pillar standing in water up to 2 blocks deep
  (`ReconVantage.WADE_MAX`). The land read stands a walker on the ground under at most 2 blocks of water, and the walk
  between columns runs at the water's top (it swims there and climbs out a block onto a bank); a column in the water is
  a vantage when its water cells take a block (water, or a plant in it that gives way; not kelp) and the sky is open
  over the water's top. A settlement's band only: a lair is still watched from the ground. At the foot it is in the
  water over the column (`PillarClimb.atFoot`), swims up holding jump and fills each water cell with its carried dirt
  as its feet rise past it (`Scaffold.place` puts a block into water, never lava); those blocks count toward its 22
  and the cap of 20 as any. On the way down, floating over its last blocks, it works at the block under it, so it takes
  every block back and vanilla's water flows into the column again. Deeper water stays no vantage. A lair's sides do
  not change: a lair is watched from the ground, so its water bands (4 of the live check's 6 blind orders, section 18)
  stay without a vantage. GameTests
  `ReconWaterGameTests` (a pond over the whole north band of the trip field: 1 and 2 deep found and climbed, 3 deep
  refused).
* **Climb and look.** A look is one recon sample: good when it has 8 points and the middle (`ReconRules.goodLook`). The
  trip keeps its best single look (points, then the middle) and that look's time for a blind report. With a spyglass
  each look of the climb is a glance through it, raised for a second (5.9, "In use, not carried"). The climb's looks
  are not part of the watch; the watch starts afresh at the stop height. A climb stopped short (no blocks left) watches
  from there if it had a good look, else the trip ends for want of dirt (above).
* **The watch.** A sample every 40 ticks from the stop height, the last at 1200 ticks; the report is
  `ReconWatch.recon` ("pillar N", "high ground", "ground"). A hit (any damage) or a block of its pillar gone ends it at
  once: down block by block, then home in a retreat. An errand home (food, a tool) brings it down first too, and a
  trip done at the target (its watch over, or on its way round the base) then goes to the station after the errand,
  not back out to the corners (section 17); so does
  the trip's own bound (it turns home at its departure plus its plan less the walk home). Knocked or moved off its column
  it retreats and the blocks stay. As built since the review (section 17, finding 7) a hit's knock-back applies on the
  pillar as it does to a player there: it can throw the scout off, and it falls with vanilla fall damage; before,
  `onScaffold` made it immune and holding still over the column undid any push. Since the owner's answer of 2026-11-26
  (section 16 item 1) no job resists knock-back (`Job.resistsKnockback` is gone, the woodcutter's guard too), and a push
  that is not a knock-back (a Punch arrow's or a wind charge's, an explosion's blast) also marks the NPC as reeling, so
  holding still never takes its sideways speed away. The watch's spyglass is lowered when it is hit (5.9).
* **A lair** is watched from the ground on the gap's axis (no pillar); a monster that makes it step aside ends that
  watch, its report by the 600-tick rule.
* **What it brings home** (`ReconTrip.brought`): the watch's recon, good or cut short (blind), else a blind recon from
  its best look ("could not see inside", that look's share, no count), else nothing. At the station the order learns of
  it first (`ReconOrders.atStation`), then a recon is filed with `FactionState.addReport` before the trip's other
  reports. A trip that found no vantage tells the order only the sides it tried; no report is filed for it.
* **The needs.** "follow-up for missing scout NAME" when the base's only scout is missing in the roll call (for either
  trip; `Whereabouts.scoutFollowUp`), and "a scout to watch the X settlement" for an order of the base untaken for
  `RECON_WAIT` while it has one scout (with none, "no scout left").

## 4. The report and its way home

**`Intel.Recon`** (pure record, replaces `Intel.Look`): `soldiers` (distinct), `power` (mean visible power of those
soldiers, 0 when none), `heroes` (id to war power, kept as today's `id=power@time` string), `coverage` (0 to 1, the
union), `middle` (boolean), `watchTicks`, `at` (the watch's last sample), `vantage` (text), `by` (the scout's name) and
`faces` (the UUIDs of the soldiers counted, so a sighting of the same face is not counted again in the plan, 5.5).
`good()` = at least `RECON_MIN_POINTS` (8) of the 25 points and middle and watchTicks at least `RECON_MIN_WATCH`. A
report that is not good is **blind**.

**Carried.** The focused report is held apart from the scout's `pending` list (`ScoutJob.reconReport`, saved with the
job). It is exempt from the 24-report cap (`addPending` drops reports past 24). It is told only at the station, at
`report()`, first. A scout that dies carries it into death: it is lost, as everything it carried is (`missing_npcs.md`
5). A scout presumed dead that walks home later still delivers it. If it is stale by then, it is stored but never used to
launch.

**Lines.** When the scout takes the order: "Scout Edrin Cole sets out to watch the Stoneguard settlement". At the
station: "Scout Edrin Cole returned from watching the Stoneguard settlement: about 4 soldiers and Hinae Shirasuzu seen
(40% of the yard in view, watched 60 s)" or "...: could not see inside the walls".

**Merging (the worst bug must not come back as a new one).** A base's report in `FactionState.knowledge` gets
`recon` (the newest **good** focused look), `reconFailedAt` and `reconFailures` (the back-off) and `reconSidesTried`
(a 4-bit mask of the sides tried since the last good recon, 3.5).

| newer report | effect on the kept report |
|---|---|
| a passing look (position only), on the same trip or later | position and `observedAt` refreshed; **`recon` kept untouched** (never cleared, aged or replaced) |
| a good recon, newer than the kept one | replaces `recon`; `reconFailures` = 0; `reconSidesTried` cleared |
| a good recon, older than the kept one (a late scout) | ignored for `recon` |
| a blind recon | `recon` kept; `reconFailedAt` = its time; `reconFailures` + 1; its sides added to `reconSidesTried` |
| ruins (`fallen`) | ruins for good, as today; `recon` dropped |

`Report.mergeBase`, `ScoutJob.mergeOnTrip` and `FactionState.addReport` follow this table. `addReport` orders by
`observedAt` today; for a `recon` it compares `recon.at`.

## 5. The estimate

### 5.1 The rule (pure, `Intel.estimate(Recon r, long now)`)

(R1 adds it beside the old estimate, as `estimateRecon`; R5 deletes the old one and may take its name.)

* `null` (no estimate) when there is no recon, when it is blind, or when `now - r.at > RECON_FRESH`.
* Otherwise: `soldiers = r.soldiers` (the faces counted, no extrapolation: a floor, 5.5), `power = max(1, r.power)` (1, a
  bare soldier, when none was seen), `heroPower = the sum of the heroes' war power seen in that watch`.
* No prior, no drift, no losses, no fading inside the freshness window, no hero carried over from an older report (the
  plan takes the heroes the faction knows of, 5.5, every watch's heroes among them, assumed home since the owner's
  answer of 2026-11-26). The estimate is what the scout
  counted. What the council prepares for beyond it is the plan's reserve (5.5), which never lowers the estimate and
  never stands in for it.

A good recon that counted 0 soldiers is a real "about 0": the scout saw the middle of the yard and a third of it for a
minute and nobody was there (the garrison marched out, or the faction fell). That is the "garrison seen gone" case;
whether an army of theirs seen elsewhere may come back is the plan's question (5.5). A blind look is never 0. It is no
estimate at all.

### 5.2 Ageing

Stale after `RECON_FRESH` (12000), which means a new recon. Nothing in between. Today's `Intel.FORGET_TICKS` (48000),
`weight` and the hero sightings' fading go. The sightings behind the plan's reserve age the same way: in for
`RECON_FRESH`, then out (5.5).

### 5.3 Heroes and lairs

In the estimate, heroes count only if seen in the watch, by their war power at full strength, under the soldier backbone
(`HeroRules.countedPower`) as today. A hero indoors or away for the whole minute is not in the estimate, as a player
would not know of it there; a hero the faction's own people saw elsewhere in the last half day joins the plan's reserve
(5.5). Lairs: monsters counted, power 1 (3.7), and no reserve for now (5.5).

### 5.4 The decision, the launch line and the war rate

The decision keeps its form but reads the **plan** of 5.5, not the bare count. Among the targets with a usable report it
takes the one with the least planned defence, then the nearest: choosing by the count alone could pick a base whose
reserve then holds the council back while another base would go. As built since the review (section 17, finding 1) it
judges **every** target it may raid and ranks them by `Reserve.RANK`: one its party would go against now before any it
must wait on, then the fewest of our soldiers the plan needs (`Reserve.needed`, in the party's mean soldier), then the
weaker plan, then the nearest; with none to go against it waits on the first, the one it is nearest to beating. Ranked
by heads in each target's own soldiers and tested on the first only, a target in better gear than ours with fewer heads
held the council back from another it could beat. Two thirds of the plan at the interval
(`Intel.twoThirds`), `Intel.partySize` for the party. **Inside the interval** (after `interval / 4`), the 3 to 2 of
`Intel.threeToTwo` applies only to a target whose faction struck us since our last raid (`struckBy` after `lastRaidAt`;
section 6), against the counter-attack's own plan (section 6). Today `counter = !intervalOver && threeToTwo(...)` fires
on any estimate. Ordinary recons now arrive a few thousand ticks before the interval ends (2.1), so without this
condition the council would launch early at 3 to 2 whenever a recon happened to arrive early. The counter-attack stays a
reply to a strike. So **inside the interval the target is chosen only among the settlements of factions that struck us**
since our last raid: `raids()` picks one target and then tests it, and today it picks the least defence over every
report, so a weaker base of a faction that did not strike us would be picked, fail the strike test, and block a
counter-attack the striker's base passes. At the interval every usable report is a candidate again.

Lines (in the first and last, 4 counted, Hinae at 6.8 and a reserve of 2 make a plan whose two thirds is 7 soldiers):

* launch: "Launching a raid with 7 soldiers on the Stoneguard settlement reported at 400, 67, 16, against about 4
  defenders and Hinae Shirasuzu (scout Edrin Cole, day 5.2) and a reserve of 2 (half again the 4 counted)";
* with sightings (R11): "... against about 2 defenders (scout Edrin Cole, day 5.2) and a reserve of 3 (3 Stoneguard
  soldiers seen at our walls on day 4.9, not seen to fall) and Hinae Shirasuzu (seen at our walls on day 4.8)";
* an empty yard: "... against an empty yard (scout Edrin Cole, day 5.4) and no soldier of theirs seen away";
* `LAST_COUNCIL` while it waits: "waiting on the Stoneguard settlement: 6 soldiers to send, 7 needed against about 4
  defenders and Hinae Shirasuzu (scout Edrin Cole, day 5.2) and a reserve of 2 (half again the 4 counted)".

"Day D" is the recon's `at`, or a sighting's time. A known hero that the soldier backbone leaves at nothing (no soldier
counted or in the reserve beside it, 5.5) is named "(alone: not counted)". The phrase "a garrison none of ours has seen"
can no longer occur.

**Expected war rate: a replay of the logged launches** (`knowledge.md` 12; scripts `replay.py` and, for the reserve,
`replay2.py`, in the design sessions' scratchpads). The count is taken as the truth a recon would count: the soldiers in
the target's walls at the launch and its heroes there, heroes at 6.8 war power (a common hero at level 1) and soldiers at
power 1.5. The party is the one logged (the knowledge live check's launch table). No launcher had seen soldiers of the
target's faction away from home, alive, in the half day before any of these launches: every party that struck a launcher
died at its walls in sight, and the one hero seen at a launcher's walls (Hinae at Ember's, day 4.78 of the first run)
preceded no Ember launch on Stoneguard within half a day. The logs keep no field sightings (a scout meeting soldiers,
Natsuho fishing), so the reserve below is the share alone, and a "go" is an upper bound. The review checked it from the
timelines' positions (every poll, 660 to 890 ticks apart, of the half day before each launch; nearness only, no line of
sight, so it over-counts): for the 6 launches that go, no member of the launcher came within 32 blocks at home, or a
scout within 64, of a soldier or hero of the target's faction outside its walls box, except three Stoneguard soldiers
at Grove's walls at day 6.77, dead by Grove's launch of 7.07 and counted in its "losses" basis, so seen to fall. Of the
waits, only Grove's 4.08 had one: a Grove scout near Natsuho fishing at day 4.01, which keeps that launch waiting. No
row changes.

| launch (logged basis, "about") | counted: truth in the walls | reserve | soldiers needed, without / with the reserve | party | without the reserve | with it | logged outcome |
|---|---|---|---|---|---|---|---|
| verif 3.94 Tide → lair (look, 7) | 8 monsters | 0 (lairs) | 4 / 4 | 3 | wait (borderline: goes with gear 1.7 or better) | wait | won |
| verif 4.10 Ember → Stoneguard (prior, 7) | 3 + Hinae | 2 | 5 / 6 | 4 | wait | wait | 4 of 4 dead |
| verif 4.34 Stoneguard → Ember (losses, 1) | 5 | 3 | 3 / 5 | 3 | go | **wait** | 3 of 3 dead |
| verif 5.44 Tide → Stoneguard (prior, 7) | 0 | 0 | 0 / 0 | 4 | go | go | won |
| verif 5.47 Grove → Ember (prior, 7) | 9 + Natsuho | 5 | 9 / 12 | 4 | wait | wait | 4 of 4 dead |
| first 3.10 Stoneguard → Ember (prior, 5) | 3 | 2 | 2 / 3 | 3 | go | go | 3 of 3 dead |
| first 4.59 Stoneguard → Ember (prior, 6) | 5 + Natsuho | 3 | 6 / 8 | 4 | wait | wait | 3 set out, 3 dead |
| first 4.77 Tide → Stoneguard (prior, 10) | 3 + Hinae | 2 | 5 / 6 | 6 | go | go | 6 of 6 dead |
| first 5.56 Grove → Ember (prior, 10) | 9 + Natsuho | 5 | 9 / 12 | 6 | wait | wait | 6 of 6 dead |
| first 5.56 Tide → Stoneguard (prior, 10) | 2 + Hinae | 1 | 3 / 5 | 6 | go | go | 6 of 6 dead |
| first 7.07 Tide → Stoneguard (prior, 11) | 4 + Hinae | 2 | 5 / 7 | 7 | go | go | won, 1 dead |
| first 4.08 Grove → Ember (look 52%, 5) | 4 | 2 | 2 / 4 | 3 | go | **wait** | 3 of 3 dead |
| first 6.74 Stoneguard → Grove (look 4%, 5) | 6 | 3 | 4 / 6 | 3 | wait | wait | 2 set out, 2 dead |
| first 4.70 Ember → Stoneguard (losses, 0) | 3 + Hinae | 2 | 5 / 6 | 3 | wait | wait | 3 of 3 dead |
| first 5.59 Ember → Grove (losses, 0; a counter-attack) | 4 | 2; as a counter 0 | 2 / 4; as a counter 6 | 3 | goes at its interval, not as a counter | **wait**, and no counter | 1 set out, 1 dead |
| first 7.07 Grove → Stoneguard (losses, 8) | 4 + Hinae | 2 | 5 / 7 | 7 | go | go | beaten back, 5 of 7 dead |

The 16 are every council launch on a settlement in the two logged campaigns, plus the verification's lair raid: the
first run's clean run and its continuation, with the clean run's 4.59 and 4.70 counted once (the continuation replayed
them as 4.61 and 4.70) and the lost branch's one launch (4.77) included. Left out: the first run's two lair raids (8
monsters against a party of 3 and 12 against 8, both won without a loss; the rule waits on the first and goes on the
second, with or without the reserve) and the operator's forced raid. The logs hold one counter-attack, 5.59 (the chat
log's "Counter-attack!").

**6 of the 16 logged council launches would still go** with the same party (9 without the reserve). The three it stops
(4.34, 4.08, 5.59) were parties of 3 sent against 4 or 5 soldiers, and every raider who set out died. Of the 6 that go, 2
won (5.44, the emptied Stoneguard; 7.07, the Tide Alliance's 7 against 4 and Hinae, in the same hour as Grove's 7 on the
same base) and 4 failed: 3.10 (3 against 3) and three against Hinae (4.77, 5.56, and Grove's 7.07, beaten back). A hero
counts 6.8, about four and a half soldiers, and Hinae behind walls was worth more: the hero weighting and the hard
defence (ended 2026-12-10, `no_mercy.md` NM11) are the owner's (`HEROES_V2.md` 8.1), not this design's. Of the 10 that
wait, 5 face a hero; one had won (the lair raid at 3.94, a borderline case) and 9 had lost every raider who set out.
Parties grow while councils wait (a base hires a soldier about every quarter day while it has losses to make up), and a
recon taken while a garrison is out raiding shows it empty (verification 5.44), so some waits turn into later launches
with larger parties. There are new delays too: a recon about 0.2 to 0.3 day after the order, up to `RECON_WAIT` more
while no scout is home, and a day's back-off after lost scouts.

**Expect about 35 to 50% of today's launches** (2 or 3 in a 7-day campaign like the verification's 5, 4 or 5 where the
first run had 11), with fewer parties sent against more soldiers than they number and no launch "against about 0" on a
full garrison. This is a replay with assumptions, not a measurement. The live check measures it (10.4). Nothing here
tunes the defence: the 5-high walls, the two-thirds rule, the party rule and the hero weighting stay as the owner keeps
them.

### 5.5 The plan: what the scout counted is a floor (the owner's answer 1)

The owner, on counting only the soldiers the scout saw: "they can assume that what they saw is not the enemy
mainforce". The estimate (5.1) stays the faces counted. The council **plans** against more: what it counted, and a
reserve for what it could not see.

The share is the answer to the owner's words. The **sightings** (`seenAway` and the known heroes below) are an addition
beyond them: they bring what the faction's people saw outside a focused report into the plan, only ever upward, and
only on top of a fresh good recon. Question 1 asks the owner to keep them. They are built last (R11, after the council's
switch R5); until then, and for good if the owner says no, the ledger is empty, `seenAway` is 0 and the plan's heroes are
the watch's.

**The rule** (pure, `logic/campaign/Reserve`, task R10):

```
plan soldiers = counted + reserve
reserve       = max( ceil(RESERVE_SHARE x counted), seenAway )
seenAway      = soldiers of that faction our people saw away from that base (outside its box, half + 8)
                within RECON_FRESH, not seen to fall, and not among the faces the watch counted
plan heroes   = the heroes the watch saw
                + the heroes of that faction our people saw within RECON_FRESH that the watch missed
plan          = HeroRules.countedPower(plan soldiers' power, plan heroes' war power)    (the soldier backbone)
```

* The share's soldiers count at the watch's mean power (5.1); when the seen-away soldiers are the larger term, each
  counts at its own visible power. A hero counts at its war power at full strength, as in a watch
  (`BaseWatch.seenHeroPower`).
* **The plan's unit** (one soldier, for `Intel.twoThirds` and `Intel.threeToTwo`) is the mean power of the plan's
  soldiers, counted and reserve together; 1, a bare soldier, when it holds none (an empty yard and nobody seen away).
* **The larger term, not the sum.** Both answer one question, how many soldiers are out of sight: the share assumes some,
  the sightings know of some. Adding them would count a party our people saw twice.
* Faces are told apart as in the watch (3.6): a soldier seen at our walls and later counted in its yard is counted once,
  in the count.
* **Sightings never make an estimate.** No fresh good recon, no plan and no launch, however many soldiers were seen away
  (2.3). The reserve only raises what the council prepares for: it never lowers the count and never stands in for it. A
  passing look still carries no count.

**Choosing `RESERVE_SHARE`** (5.4's replay, the guard model of 3.4, and where the unseen soldiers really were):

| `RESERVE_SHARE` | launches that go, of 16 | of them won | losing launches stopped | wins stopped | guard-model watches whose plan covers the garrison |
|---|---|---|---|---|---|
| 0 (the first version) | 9 | 2 | | | 96.6% |
| 0.25 | 8 | 2 | 1 (4.34) | 0 | 100% |
| **0.5** | **6** | **2** | **3** (4.34, 4.08, 5.59) | **0** | 100% |
| 1.0 | 2 | 1 | 6 | 1 (the Tide Alliance's 7.07) | 100% |
| 2.0 (the raid party, two thirds of the army, always out) | 1 | 1 | 7 | 1 | 100% |

* **The guard model needs no more than a quarter.** Over 2040 watches of 1200 ticks from the height where the scout
  stops (51 vantages in the band, both layouts, 6 guards; the model of 3.4, `share.py`), 1970 counted all six guards
  and 70 counted five; none fewer. Section 3.4's own runs saw one watch count four of six, which a quarter leaves one
  short and a half covers. The model is of guards on their posts and says nothing of soldiers away; by itself it does
  not argue for more than 0.25.
* **Where the unseen soldiers were, live.** Over the knowledge live check's three timelines (509 polls of every NPC,
  `away.py`; the two heroes over the first run's and the verification's, `heroes.py`), soldiers outside their own
  walls box (half + 8) were 1.5 to 5.2% of all soldier positions,
  and in 92 to 98% of polls a faction had none out. Nearly every one out was on a raid (marching, at the rally point, at
  a heart, coming home); a few were wounded falling back. So an army out of sight is a raid party, out a few percent of
  the time and mostly dying where it went, or a hero on a work duty: Natsuho (fisherman duty) was outside her walls in
  59% of polls in the first run and 30% in the verification; Hinae (a guard) in 1%.
* **The replay** (5.4): a half stops the three launches made with fewer soldiers than the scout would have counted
  (parties of 3 against 4 or 5; every raider who set out died) and keeps both wins. A quarter stops one of them. As many
  again stops a win and leaves 2 launches in 16; assuming the raid party always out leaves 1. The war all but stops.
* **At a half, two thirds of the plan is the count.** For soldiers alone, two thirds of C + ceil(C / 2), in whole
  soldiers, is C for every C (checked from 1 to 11). A council attacks with at least as many soldiers as its scout
  counted; since its party is two thirds of its own garrison, it attacks once its garrison is about half again the
  count.

**Decision: `RESERVE_SHARE` = 0.5.** It is the planning margin the owner asked for, set by the replay and by that
reading; it is not a number the guard model needs (that would be 0.25). Seen-away was 0 in every row of the replay, so
the replay tests the share alone; the live check measures the seen-away and hero terms (10.4).

**A base seen empty** (0 counted, the middle in view for a minute). The share adds nothing: half of none is none, and an
empty yard watched a minute hides no garrison (every council keeps at least `homeDefenders` at home when it raids, so the
yard is empty only when its people are away or dead). The army seen away stays in the plan: it is exactly the force that
may come back. So the raid on an emptied base stays possible: a base emptied by an army nobody of ours saw leave is
"about 0" and any party goes (verification 5.44, won); a base whose army our people saw marching off is struck by a party
of at least two thirds of that army, the same odds the council takes against any garrison. The seen-away term is usually
0 by then anyway: a party beaten at our walls walks home before our recon can watch its base (the survivors leave at the
fight's end; the urgent recon waits 600 ticks of quiet, then walks out at about 5 ticks a block, 850 ticks for 170
blocks, and climbs), so its survivors are counted at home by face. (A floor for an empty yard would change little
anyway: two thirds of a plan of 3, a council's `homeDefenders`, is 2, below the smallest party of 3.)

**Heroes known but unseen. Decision: they join the plan.** As built since the owner's answer of 2026-11-26 (section 16,
"yes" to the lead's question 2): **a council assumes every enemy hero it knows of is home and defends the target,
unless its people saw that hero fall.** A hero is known when it was seen with that faction in any recon or sighting the
faction holds, however long ago (at our walls, in the field, in a watch, or counted in a recon's yard); the newest
sighting decides its faction, so a freed hero that joins another faction is that faction's once seen with it. One our
people saw fall is out of the plan until the standard revival time (`heroes.reviveSeconds`, 600 s, 12000 ticks) has
passed since the fall they saw; then it is assumed home again. The faction knows only that standard time, never a
hero's own revival talent or a death ability, which nobody of ours can see (a faction that saw a death ability change
it would need that seen, which nothing records yet). The rule holds for a hero the watch counted too: one seen to fall
after the watch, or seen with another faction since, is out until then, the one case where a plan holds less than its
watch saw. The lines name such a hero "NAME, known, assumed home" (two: "A and B, known, assumed home"). It is in the
plan at the power it was last seen at, by hero id, once. Built in `Sightings.Known` (the faction's known heroes, kept by
hero id beside the sightings, never aged out, at most 64, saved with the faction as `knownHeroes`), learnt from every
hero sighting filed and from every hero a delivered recon saw (`FactionState.addReport`), read by
`Reserve.plan(recon, now, share, sightings, known, faction, revive)`; `Sightings.assumedHome` is the rule.
*Replaced* (R11 as first built): a hero counted only while a sighting of it was under `RECON_FRESH` old (half a day), a
recon's heroes were no sighting at all, and one seen falling counted from the fall ("it rises at home after
`heroes.reviveSeconds`, sooner than a raid's plan runs out") until `RECON_FRESH` after its expected return. Why:
a hero is the largest single item in a defence (6.8 for a common hero at level 1, about four and a half soldiers) and
the one most often away (Natsuho, above). The soldier backbone (`HeroRules.countedPower`, `HEROES_V2.md` 8.1) still caps
heroes at 1.5 times the soldiers beside them: against an empty yard with no soldier seen away a known hero counts
nothing, and the lines name her "(alone: not counted)". Heroes get no share: they are few and known by name, and the
council plans for those it has heard of.

**Where sightings come from** (task R11; a faction may know less than its people saw, never more):

| who sees | what | the faction knows it | line |
|---|---|---|---|
| any member NPC or hero at home (the alarm's `noticed` reads only these) | an enemy soldier or hero the alarm noticed (`defenceAlarm`: inside our walls box, seen or heard), or one in our home area (64 blocks) that such a member within 32 blocks sees (the roll call's witness rule) | at once | "seen at our walls on day D" |
| a scout on any trip | an enemy soldier or hero in sight within 64 blocks, outside the walls box of every base of its faction the scout knows of or sees | at the station, carried as news; lost if the scout dies | "met by scout X on day D" |
| a recon scout on its watch | a soldier or hero of the target's faction in sight outside the target's box (a party leaving, a patrol below the pillar), and every hero it saw in the watch | with its report, at the station | "seen leaving by scout X on day D"; a hero in the yard "seen by scout X on day D" |
| raiders, far workers, member players | nothing yet | | |

A sighting keeps the entity's UUID (never the runtime entity id, which changes at a reload), its faction, a hero's id,
its visible power (a hero's war power at full strength), the time, the place, the source, and whether it was seen to
fall. A fall is marked through hooks that exist only in part today, so R11 builds each one:

* a soldier falling at home: `BaseWatch.enemyFell`'s rule (in our home area, or seen by a member NPC standing in it),
  which today counts a loss and from R5 records the strike; it now also marks the sighting fallen;
* a soldier a scout sees fall on its trip: carried home with its sightings, marked when told at the station
  (`enemyFell` takes only witnesses at home today, so this is new, and only scouts carry it, as the table says);
* a hero's fall: `enemyFell` returns at once for a `HeroEntity`, and `HeroManager`'s death path tells the fall only to
  the killer's faction (its witnesses, `RollCall.tellOrCarry`). R11 files the fall for every hostile faction whose
  members witnessed it (the roll call's witness rule: at once at home, carried home by a scout away).

A sighting counts for that faction's reported settlement nearest to where it was seen (as `BaseWatch.enemyFell` places
losses today; each faction has one settlement until Phase 3's new bases), and one made in a watch for the base watched.
`FactionState.sightings` keeps the newest sighting per UUID, at most `SIGHTINGS_MAX` (64), the oldest dropped first;
one older than `RECON_FRESH` is out (no fading, as 5.2).

**Lairs: no share for now** (`RESERVE_SHARE_LAIR` = 0; question 2) and no sightings (a lair's monsters cannot be told
from wild ones, 3.7). Lairs start at 5 monsters and grow to 12 (by one a day until lair_energy T4; since then by the
nests they grow, 5, 9 then 12, and the energy they spend on monsters). With a half, a party of 3, the smallest,
could raid only a lair counted at 4 or fewer (5 counted make a plan of 8, two thirds 5, against the party's 4.5);
without it, one of up to 7. All three logged lair raids were won without a loss (8 monsters against 3 twice, 12
against 8), and a lair's count already errs high at night (3.7). The lair-energy design (`docs/design/lair_energy.md`)
changes what a lair holds; a lair share belongs with it if the live check finds lair counts low (10.4).

**The counter-attack's plan** is this plan with a share of 0: the count, the seen-away term (the strikers seen
walking away, and any other soldier of theirs seen away) and the plan's heroes (section 6).

### 5.6 Optics and the tech phase's hooks (the owner's answer 1, second half)

The owner: "when the tech phase arrives, there will also be items that should facilitate like drones or binoculars".
Under these rules an instrument can change a recon in four ways only: the focused look's **reach** (how deep the band
goes), the **vantage** (a pillar or hill, or above the yard), the **coverage** that vantage gives (the walls set it, 3.3)
and so the **reserve share**. The watch's length is set by the guards' rounds (3.4), not by the eye. Each instrument is a
row of data (`logic/campaign/ReconOptic`: reach, vantage, share), created by the first task that builds an optic (R12
for the spyglass, else Phase 6); until then the eyes' values are `Recon`'s and `Reserve`'s constants. The report records
the optic its watch used (R12 adds the tag; none means the eyes). Only the eyes' and the spyglass's rows are decided
here; the Phase 6 rows are placeholders for that phase's design pass and go into BALANCE.md only when built.

| instrument | when | reach | vantage | coverage (25 points) | `RESERVE_SHARE` |
|---|---|---|---|---|---|
| the eyes | now | 72 | a pillar or high ground, 61 to 72 (3.5) | 32 to 60% (3.3) | 0.5 |
| a spyglass (vanilla) | built (R12, 5.9) | 96 | a pillar or high ground, 61 to 96 | the same (the walls set it) | 0.5 |
| binoculars (Phase 6) | not built | 96 (vanilla's line of sight caps it) | as the spyglass | the same | 0.5 |
| a drone (Phase 6) | not built | its flight | over the middle of the yard (or 12 blocks off it on an axis), at least 36 above the floor | 80 to 88%, both layouts (68% over a grown base's corner quarter, 17 blocks off the middle, until 48 up) | 0.25 (a placeholder) |
| a balloon or scout helicopter (Phase 6 scouting vehicles) | not built | the eye's or spyglass's aboard | outside the walls, at any height | at most 56 to 60%, a pillar's | 0.5 |
| a radio tower (Phase 3) | not built | | | | (delivery only) |

**The spyglass: vanilla, so never behind a tech level.** The owner's rule "Vanilla things should stay always available"
keeps it out of the tech tree, and a player scouting a base uses one. Its effect here is its zoom: the focused look
reaches 96 instead of 72, so the band is 61 to 96, 35 blocks deep instead of 12. As a player must, the scout holds the
spyglass in its hand while it watches (and puts it away to climb or fight). That gives more columns clear of trees and
more natural high ground in range; it does **not** give a shorter pillar. At the same coverage a farther column needs a
taller one (below): on flat land the gate sides stay under the cap of 20 out to 96, while the north side (both layouts)
and the south of a grown base already need 21 at 72 (the north of a grown base 20 to 21 from 68), so on flat land the
deeper band helps only the gate sides and the south of a start layout. The reach stops at 96 because vanilla's line of
sight ends at 128 blocks for every entity (`LivingEntity.hasLineOfSight`, and `BaseWatch.clear` the same): from 96 the
yard's far side lies within about 120. It changes no count and no share.

| smallest good pillar on the side's axis, start / grown (`far.py`) | 61 | 72 | 80 | 88 | 96 |
|---|---|---|---|---|---|
| west or east (a gate) | 12 / 12 | 14 / 14 | 16 / 16 | 17 / 17 | 19 / 19 |
| south | 12 / 17 | 14 / 21 | 16 / 23 | 17 / 25 | 19 / 27 |
| north | 17 / 18 | 21 / 21 | 23 / 23 | 25 / 25 | 27 / 27 |

**Decision:** the spyglass row is part of the rules now, and the spyglass is built as R12 after the live check (R8). A
spyglass is two copper ingots and an amethyst shard; copper is mined and smelted today, but no job gathers amethyst (R12
adds it: a miner or cave miner that opens a geode takes the shards, as a player does, and the blacksmith crafts the
spyglass for a scout that has none). Its one gain matters only where trees or hills blind the 61 to 72 band, which R8
measures (10.4). If more than one recon order in five ends blind on every side tried, R12 comes next; otherwise it
waits. *Changed by the owner (2026-11-26, section 12 question 3): the spyglass is built now, as R12, before R6 and
R7 and the live check; R8 still measures the blind bands, now with and without one. 5.9 has it as built.*

**Binoculars** (the owner's own example) gain nothing over the spyglass from these rules alone: an optic at the eye
changes only the reach, and the 128-block line of sight above caps the reach near 100. What more they give is for the
Phase 6 design pass to set; seeing through walls is not one (it would break "see by line of sight"). Their row keeps the
spyglass's values until then.

**A drone** watching from above the yard sees every open point, the blind alleys along the walls included; what stays
out of sight is indoors and away, so a quarter is proposed for its share (a placeholder for Phase 6; the seen-away term
is unchanged). Its gain is its place over the yard, not its height: from outside the walls even 48 blocks up sees at
most 56 to 60%. Over a grown base it needs height too (25-point share, start / grown, the middle in view each time;
`drone.py`; over a grown base's corner quarter, 12 blocks off on both axes, 68% from 20 to 36 up and 80% at 48):

| a drone hovering over | 12 up | 20 | 28 | 36 | 48 |
|---|---|---|---|---|---|
| the middle | 80 / 60 | 80 / 60 | 80 / 68 | 80 / 80 | 80 / 80 |
| 12 blocks off the middle | 80 / 60 | 80 / 72 | 88 / 80 | 88 / 80 | 88 / 80 |
| 40 blocks out, outside the walls | 56 / 40 | 56 / 40 | 56 / 48 | 56 / 56 | 60 / 60 |
| 61 blocks out, the standoff | 40 / 32 | 56 / 44 | 56 / 48 | 56 / 56 | 56 / 56 |

The share is keyed by the instrument and its hover height (at least 36 above the floor), not by the coverage a watch
happened to get. A drone at 36 is above the alarm box (16 above the floor) but within the archers' 48 blocks: whether
soldiers shoot it down is Phase 6's balance.

**Scouting vehicles and the radio.** A balloon or scout helicopter gives height without a dirt pillar but stays outside
the walls: a pillar's row. Phase 3's radio tower lets a scout report from afar: the recon and its sightings reach the
station when sent, not when the scout walks in; the report's time stays its watch's. It changes when the faction knows,
not what.

### 5.7 As built (task R5): the council's switch

`FactionDirector.raids` judges only usable recons, on `Reserve.plan` with an empty sightings ledger (the count, its
share, the watch's heroes; R11 fills the ledger). Where this list and the sections above differ, the code is the truth:

* **The counter-attack rests on a recon made since the strike** (`ReconRules.answersStrike`: the recon's last sample
  after the striker's `struckBy` time). Inside the interval a striker's settlement whose only usable recon is older than
  the strike gets no plan: the council waits for a scout's report (the urgent order of 2.1 is placed on it), as
  `urgentDue` and `urgentQualifies` already treat a recon from before the strike. A later strike by the same faction
  dates `struckBy` again, so a recon made between two strikes no longer answers until a newer one comes home. At the
  interval any usable recon is a candidate, struck or not. Lairs never strike, so they are never candidates inside it.
* **The lines.** A day is the chat lines' day (`Whereabouts.day`: "day 5", not "day 5.2"). The launch line:
  "Launching a raid with 3 soldiers on the Grove Covenant settlement reported at 400, 67, 16, against about 4 defenders
  and Hinae Shirasuzu (scout Edrin Cole, day 5) and a reserve of 2 (half again the 4 counted)", with "Counter-attack! "
  or an operator's "By order! " before it; an empty yard: "against an empty yard (scout Edrin Cole, day 5) and no
  soldier of theirs seen away"; a hero the backbone counts at nothing: "an empty yard but for Hinae Shirasuzu (alone:
  not counted) (...)"; a lair: "against about 6 monsters (scout Edrin Cole, day 5)" (no reserve in a lair's line); a
  counter-attack's plan, which has no share: "... and no soldier of theirs seen away". `LAST_COUNCIL` keeps the
  operators' figures first (party, defence: the plan's power, its soldiers and heroes, "recon N% day D", the truth) and
  on a wait adds the design's line: "...: waiting on the Grove Covenant settlement: 3 soldiers to send, 6 needed against
  ...". "N needed" is the fewest soldiers of the party's own mean gear that pass (`Reserve.needed`). With no usable
  report on any candidate it says "day D: waiting for a scout's report on grove_covenant base 3 (settlement: never
  watched)" (or "no good look yet", "backing off after 2 failed recons", "its last recon is stale", "its last recon is
  older than their strike"), naming the candidate with an open order first, else the nearest, and the open orders follow
  it as in R3. Inside the interval with no strike there is no line at all (`ReconRules.considersTargets`). The pure line
  helpers are `Reserve.defenceText`, `needed`, `launchLine` and `waitLine` (unit-tested in `ReserveTest`).
* **The passing look** (`BaseWatch.look`) reports a count of 0, no heroes and the note "Grove Covenant settlement seen"
  (`Report.positionNote`); it is still filed when the walls, the yard, the heart's place or one of its people is in view.
* **The raid party** keeps only ruins: `watchTarget` asks `BaseWatch.seesFall` (the heart's place in view within 48
  blocks) of each raider, no longer the passing look's 64, and `deliverRaidIntel` delivers only ruins.
* **An operator's raid** (`forceRaid`) plans on the faction's usable recon as at the interval (the share; none at a
  lair), else its line says "with no scout's report of it".
* **Deleted.** `Intel.Look`, `Prior`, the old `estimate`, `better`, `SAME_VIEW`, `FORGET_TICKS`, `weight`, `heroPower`,
  `mergeHeroes`, `lairPrior`, and also `Intel.Hero` and the "id=power@time" hero list's parse and format, which 7 keeps:
  nothing reads them since R2 saves a recon's heroes as a compound tag. `Intel.estimateRecon` took the name
  `Intel.estimate`. `Report.look`, `heroes`, `losses`, `lossAt`, `seenAt()`; `FactionDirector.estimate`, `likeOurs`,
  `seenText`; `enemyFell`'s loss counting (it records the strike only); the dump's `soldiers`, `visible`, `power`,
  `heroPower`, `lookAt`, `losses`, `lossAt` and `heroesSeen` of each known base (it keeps `subject`, `pos`, `fallen` and
  `by`; R6 adds the recon); `BaseInfo`'s "seen falling at our walls" text.
* **Old saves.** A report that carries the old `look`, `losses` or `heroes` tag loads as a position: no recon, count 0,
  the passing look's note (its old note's numbers dropped), and none of those tags is written back. A saved raid party's
  look that is not ruins is dropped on load; ruins are kept.
* **Tools** (R6, as it stood after R5): `warcheck.py` still matched the old launch line and `rolltrack.py` printed "no
  look" for every standing base; R6 rewrote both (5.10).

### 5.8 As built (tasks R11 and R9): the sightings, and the raid's home hero

The owner's round of 2026-11-25 builds the recommended defaults of section 12 (the share of half again with the
seen-away term, lairs with no reserve, no spyglass yet). Where this list and the sections above differ, the code is the
truth:

* **The ledger.** `FactionState.sightings` (the pure `logic/campaign/Sightings` of R10), saved with the faction (still
  campaign format 5: an older save has none); the game side is `campaign/EnemySightings`. A sighting keeps the entity's
  UUID, its faction, a hero's id, its visible power (a soldier's armour and weapon, `FactionDirector.power`; a hero's war
  power at full strength, as a watch counts it), the time, the place, the source, who saw it (a scout's name) and the base
  watched for a watch's. Only enemy soldiers and heroes of human factions at war with ours are filed: not workers, not
  monsters, not players (the watch counts no players either; a member player files nothing yet).
* **At home**, with the alarm's sweep each second (`FactionDirector.defenceAlarm` calls `EnemySightings.atHome`): an
  enemy fighter inside that base's home area that the alarm noticed, or that one of the 4 nearest members standing in a
  home area sees within the witness range (32). Keyed on the home area, not the alarm's box: the box is the walls plus 4
  of a full base's half, and `noticed` takes any member within 24, so on a test base the box spans the whole template; in
  a campaign the box lies inside the 64-block home area anyway.
* **A scout away** looks for enemy fighters with its looks every 40 ticks, but from the edge of its home area rather than
  the looks' 40 blocks from home (`ScoutJob.observe`; at home the alarm's sweep sees them): one in its sight within 64
  blocks, outside the walls box (half + 8) of every base of that faction its faction reported or it carries a report of,
  goes into its carried ledger as "met by scout X". It is filed with its faction's only at the station, in `report()`
  after the station check and after the recon, saved with the job, and lost if the scout dies. While it stands on its
  pillar its looks do not run (as before): the watch files instead.
* **The watch** (each sample, `EnemySightings.watch`): every hero of the target's faction in sight in the sample's box,
  and that faction's soldiers and heroes in sight within 64 outside the box (`max(half, reach) + 8`: a party leaving, a
  patrol below), as "seen leaving by scout X" with the base watched. Fighters of other factions seen from the pillar are
  not filed. A soldier seen leaving and again on the way home keeps the newer sighting (newest per face), a field one;
  both count for the same base.
* **Falls.** `BaseWatch.enemyFell` already ran for a hero too (it records the strike; recon.md 15.3 said it returned at once
  for a hero, which the code no longer does). It now also files a soldier's fall (`EnemySightings.fell`, not a hero's):
  for each human faction at war with the victim's that saw it at home (it fell in a home area of theirs, or a member NPC or
  hero standing in one saw it, the roll call's witness rule) at once, and for each of its scouts away that saw it, carried
  home. A hero's fall is filed the same way from `HeroManager.onDeath`, after its early returns (a hero not on the records,
  one already fallen, one whose faction fell) and whoever killed it, so a third faction's member who saw it files it too;
  the killer's faction still hears the line as before. Other members away carry no sighting yet.
* **The plan.** The council prunes the ledger (half a day; a hero seen falling until half a day after its expected return)
  and passes each settlement candidate the faction's sightings that count for it (`Sightings.forBase`, attributed to the
  faction's reported settlement nearest to where each was seen, a watch's to the base watched; the bases by the
  reports' positions, `FactionDirector.reportedSettlements`); a lair gets none. `forceRaid` does the same. The target is
  chosen by `Reserve.score` (the plan in soldiers, then the distance), unit-tested so that a base with the smaller count
  and the larger reserve seen away is not chosen over one whose plan is smaller. (Replaced by `Reserve.RANK` and a
  verdict on every candidate since the review, section 17.) Its heroes come from the faction's known heroes since the
  owner's answer of 2026-11-26 (5.5): every one known of that faction, not seen to fall within the revival time, however
  old the sighting.
* **The lines** use 5.4's form: the watch's heroes with the count, the reserve, then the heroes known only from
  sightings: "about 2 defenders (scout Edrin Cole, day 5) and a reserve of 3 (3 Stoneguard soldiers seen at our walls on
  day 4, not seen to fall) and Hinae Shirasuzu (seen at our walls on day 4)"; a hero seen falling, "(seen to fall at our
  walls on day 4)"; alone, "(seen at our walls on day 4; alone: not counted)". A day is the chat lines' day. Since the
  owner's answer of 2026-11-26 (5.5) a hero the watch missed reads "Hinae Shirasuzu, known, assumed home" (alone, "...,
  known, assumed home (alone: not counted)"), and one seen to fall is not in the line until its revival time has passed.
* **Operators.** `/fc admin dump` lists each faction's `sightings` (id, faction, hero, power, time, place, source, by,
  base, fallen). `KnowledgeIsolationTest` lets the council read its own faction's `sightings` (`f.sightings`) and no
  other's, and checks that both the council and the operators' raid plan with them.
* **The raid's home hero (task R9, section 8).** `launch` keeps the heroes of the recon it rests on
  (`FactionState.raidReconHeroes`, saved; none for an operator's raid with no usable recon). `HeroRaid.choose` takes a
  defending hero as known to be home from them, and as seen inside only when it stands inside the walls in the raider's
  own line of sight (before, any hero of the base within 64 blocks made one known, seen or not). A hunt for a hero it does
  not see now looks for her across the yard and ends after its minute unseen, counted from the goal's start inside
  (before, that minute was set back every tick while it saw nobody, so only the 60 s without progress ended it).
* **Tests.** Unit: `ReserveTest` (the target by its plan; the sightings' line forms). GameTests `SightingsGameTests`
  (the home sweep's rules and a fall at home; 10.2 items 14, 15, 16's second half, 17; a hero's fall filed by the faction
  whose member saw it; a raid knows its recon's heroes; the sightings and a scout's carried ones survive a save; item 18
  with a real recon trip: a soldier met and seen to fall away, one seen leaving only from the pillar, nothing known before
  the station, nothing from a scout killed before it reports) and `HeroRaidGameTests` (the hunt only for a hero the recon
  saw or the raider sees inside; a hunt for nobody ends after a minute). The reserve's sabotages of 10.3 that need the game
  side were each caught.

### 5.9 As built (task R12): the spyglass

The owner's answers of 2026-11-26 to section 12: questions 1 and 2 as recommended, and question 3: "we can use the
spyglass leaving potential for more advanced recon items made for this mod in the future that will require tech level,
vanilla spyglass requires no tech level". So R12 is built now, before the live check (R8) and ahead of R6 and R7. Where
this list and the sections above differ, the code is the truth:

* **The rows.** `logic/campaign/ReconOptic` (pure): one record per instrument with its report tag (`id`), its item (a
  registry id, so the pure side needs no Minecraft classes), its name, its reach (`sight`), its reserve share (`share`)
  and the tech level a faction needs to use it (`techLevel`). The first rows are `NONE` (the eyes: 72, 0.5, no tag) and
  `SPYGLASS` ("spyglass", `minecraft:spyglass`, 96, 0.5, tech level 0); `ROWS` lists them, and `best(items, level)`
  takes the farthest-reaching instrument a scout carries that its faction can use. A Phase 6 instrument (binoculars, a
  drone) is one more row with its own tech level. No faction has a tech level yet (`NO_TECH`, 0), so only rows that need
  none count, and the vanilla spyglass never needs one. The design's `Recon.SIGHT_SPYGLASS` is
  `ReconOptic.SPYGLASS.sight()`. 5.6's "vantage" and "coverage" columns are not fields: an instrument at the eye changes
  only the reach (the walls set the coverage); a drone's vantage over the yard is a field for Phase 6 to add with its
  row. The game side, `work/ReconOptics`, maps an item stack to its row and finds the best instrument an NPC carries
  (hands and backpack).
* **One reach.** `BaseWatch.reconSight(base, optic)`: a settlement's focused look reaches the instrument's sight (72 or
  96); a GameTest settlement's, its transient `testSight` scaled by the same ratio (`ReconOptic.scaled`: rounded down,
  13 is 17 and 16 is 21 through a spyglass). Both the vantage band (`ReconVantage.band(target, optic)`, from the
  standoff to that reach: 61 to 96 with a spyglass; pure `ReconRules.Band.of(lair, optic)`) and the samples' gate
  (`BaseWatch.reconSample(..., optic)`) read it, so a column the search offers is one a sample can be taken from. (On a
  GameTest settlement the gate was 72 before; it is now the band's own scaled reach.) A lair's band (46 to 64) and gate
  (72) stay as they were, whatever the scout carries.
* **The column order.** A spyglass deepens the band, but a farther column needs a taller pillar for the same look (5.6's
  table), so the columns within the eyes' reach keep their own order first and the deeper ones follow in the same order
  (`ReconRules.rank(found, eyes)`): the spyglass never takes a scout off a column the eyes would have used. It helps
  where trees, water, cliffs or a base's plan leave the eyes' band without a column, or a hill stands just beyond it.
* **The carry rule.** A scout keeps 1 spyglass through every unloading (`ScoutJob.keep`, beside its 22 dirt) and,
  setting out to watch a settlement with none, takes one from the storehouse with its dirt. At the watch's start it
  takes the spyglass into its main hand, as a player holds one up to look; what it held (its sword, or a hero's bound
  kit weapon) goes into the spyglass's slot of its backpack, so nothing is dropped or deposited, and the job's tool rule
  leaves the spyglass in hand while it watches (`usesOtherTool`). It puts it away as it starts down, as it leaves its
  column and on any tick it is not watching: the weapon comes back from the slot it went into (after a load, the role's
  weapon or a hero's kit weapon from its backpack, else an empty slot; with no room at all it keeps the spyglass in hand
  rather than drop anything). At a **lair** it takes no instrument out: a lair is watched from the ground on a gap's
  axis (3.7), where it may have to step aside or fight, so it watches with the eyes, weapon in hand (a decision of this
  task; the design measured a lair's look only out to 64).
* **In use, not carried** (the owner's answers of 2026-11-26, section 16 items 5 and 6). The scout uses its spyglass as
  a player does: `LivingEntity.startUsingItem` on the hand that holds it, so every client sees vanilla's spyglass pose
  (the arm raised to the eye, `UseAnim.SPYGLASS`), with vanilla's `SPYGLASS_USE` sound as it is raised and its own
  release (`SPYGLASS_STOP_USING`) as it is lowered, its head turned to the yard. At a settlement's column it holds the
  spyglass in hand from the climb's foot; for the look after each block it raises it for a second
  (`ScoutJob.GLANCE_TICKS`, 20; the climb waits on `PillarClimb.Climber.looking`), takes the look and lowers it; through
  the watch it keeps it raised, raising it again should vanilla's 1200-tick use run out; it lowers it after the watch's
  last sample, when hit and as it starts down. `FactionNpcRenderer` maps a spyglass in use to
  `HumanoidModel.ArmPose.SPYGLASS` on the arm of the hand using it and draws the spyglass at the eye as a player's item
  layer does (a mob renderer does not map use animations to poses as `PlayerRenderer.getArmPose` does; the bow and
  crossbow poses are kept). **The sight follows the use:** `BaseWatch.reconSample` reads the instrument the observer has
  raised to its eye at that moment (`ReconOptics.inUse`: `isUsingItem` with the spyglass as its use item), never what it
  carries or holds lowered; a look taken lowered (hit, coming down, between uses) reaches the eyes' 72 only. Planning
  still reads the carried spyglass (`ScoutJob.tripOptic`, the best instrument it carries: the band out to 96), because
  it will raise it there. The report's tag is the instrument in use for the samples that counted (`ReconTrip.optic` for
  the watch; for a blind report, `ReconTrip.bestOptic`, the best look's).
  Screenshots: `docs/screenshots/recon/05` to `08` (section 16). The text below on "takes the spyglass into its main
  hand" at the watch's start is the first build's; the hand rule (what it held goes into the spyglass's slot) is the same.
* **The report.** `Intel.Recon.optic`, an eleventh field ("spyglass", or empty for the eyes; the ten-field constructor
  is the eyes'); `ReconWatch.recon(vantage, by, optic)`. `Report.saveRecon` writes an `optic` tag only when there is one
  (campaign format 5 unchanged: a recon saved before R12 loads as the eyes'; an unknown tag, a row since removed, loads
  as the eyes, never null). The trip saves the instrument it looked through (`ReconTrip.optic`), so a watch loaded
  midway keeps it. The report's note, the scout's line and the station's line add "with a spyglass" ("3 soldiers counted
  from pillar 14 with a spyglass").
* **The share.** `Reserve.share(lair, counter, optic)`: a lair's and a counter-attack's stay 0; a raid's at the interval
  is the instrument's row's (0.5 for both rows, so nothing changes now; a Phase 6 drone may bring its own). The council
  and the operators' raid read it from the recon's tag (`ReconOptic.of(recon)`).
* **Amethyst.** A branch miner takes a grown amethyst cluster its tunnel uncovers, by the vein rule that takes the ore
  it just opened up (`MinerJob.takes`: ore, or `minecraft:amethyst_cluster`): broken at player speed with its pickaxe,
  vanilla's loot table gives 4 shards, straight into its backpack and home with the rest. The buds still growing give
  nothing without Silk Touch and budding amethyst gives nothing at all, so it leaves them, as a player would; a cluster
  gives no experience. **Who:** the branch miner only. The cave miner (`CaveMinerJob`) does not take clusters yet: its
  marks, survey and lines go by ore kind and no cave-miner GameTest exists to carry the change, so a geode a branch
  tunnel meets is the one source for now (left open).
* **Copper.** Copper ore is taken wherever a tunnel meets it (`MinerJob.isOre`) and raw copper is smelted by the smelter
  (or the blacksmith, with no smelter), so copper ingots came before R12 and no smelting is added.
* **The blacksmith.** `Crafting.SPYGLASS`, vanilla's recipe: 2 copper ingots and 1 amethyst shard make 1 spyglass. The
  blacksmith plans one for each scout it sees at home carrying none, less those waiting in the storehouse, as the copper
  and shards stored allow (step 5b of its plan, "a spyglass for scouts").
* **Tests.** Unit `ReconOpticTest` (8): the two rows, never behind a tech level while a later row waits for its own, the
  items, the tag and an unknown one, the band 61 to 96 with a lair's unchanged, the scaled reach, the ranking, the share
  by row. GameTests `ReconOpticGameTests` (4): the column search on a GameTest settlement whose eyes' band is scaled to
  10 to 13 (17 through a spyglass) in `mobility_field`: on flat ground the eyes' columns first, in their own order; a
  hill 15 to 16 out is found only with a spyglass, after the eyes' columns, and taken first once leaves cover the whole
  of the eyes' band; the samples' gate at the same reach (R12's "hill at 90", scaled to the field as section 15 item 8
  says). A real trip north (its gate sides already tried, leaves over the eyes' north band, a hill 18 to 19 out): the
  spyglass taken from the storehouse, held in hand all through the watch with its sword in its backpack, the scout saved
  and loaded midway, the spyglass put away as it starts down, the report "spyglass" from the hill. The keep rule and the
  tag's save (an old recon loads as the eyes'); the recipe against the server's own (vanilla's recipe manager) and the
  blacksmith's plan (one for a scout with none; none when it carries one, one waits in the storehouse, or no shard is
  stored). `FCGameTests` `aMinerTakesTheAmethystClusterItsTunnelUncovers`: a cluster set beside a tunnel cell is broken
  once the cell is open, its 4 shards in the miner's backpack and none on the floor. `ReconTripGameTests`: a scout
  carrying none reports no tag, and at a lair one carrying a spyglass never holds it and reports none. Twenty sabotages
  (the reach, the samples' gate, the order, the miner, holding, putting away, taking, keeping, both tags' saves, the
  recipe, the blacksmith's two rules, the lair, a tag the trip did not earn, and four pure rules) were each caught.
* **Not checked live.** The live check (R8, after R6 and R7) measures how often the eyes' band is blinded and how often
  a faction has a spyglass at all (it needs a geode met by a branch tunnel, and copper). Measured in section 18: one
  faction of four made one (day 3.65), and its deeper band found no column the eyes lacked.

### 5.10 As built (tasks R6 and R7): the operators' tools and the docs

Built on 2026-11-26 after R12. Where this list and the sections above differ, the code is the truth:

* **`/fc admin dump`** (`FCCommands.snapshot`). Per faction: each known base's report with the base it names (`base`,
  `FactionDirector.reportedBase`), its `kind`, `observedAt`, the kept `recon` (soldiers, power, heroes, coverage,
  points, middle, watch ticks, `at`, vantage, by, `optic`, the faces kept, `good`, `usable` now), `reconFailedAt`,
  `reconFailures`, `reconSidesTried`, `backingOff`; the `reconOrders` (target, subject, kind, home base, ordered and
  taken times, urgent, the scout and its name, what it reported and the sides); `struckBy`, `reconUrgentAt`,
  `raidReconHeroes`, `lastRaidAt`, the `sightings` (R11) and the `plan`: the last plan its council judged a target by
  (`FactionDirector.LAST_PLAN`, a `CouncilPlan`: when, the base, a lair, a counter-attack's or an operator's, the
  verdict, the party, its power and the soldiers it needed, the recon, the count and its power, the share and its
  soldiers, each sighting seen away, the reserve and whether the sightings made it, the heroes and those known only from
  sightings, the powers, the unit, the heads and the line's "against" text). Only the faction's own knowledge is in it;
  the truth stays in `council`'s `[truth: ...]`. Per roster entry its `base`; per NPC its `base`, and a scout on a recon
  trip its `recon` (`ScoutJob.reconJson`: the order, phase and step, the side and the sides tried, the column's foot
  and rise, the pillar's height, the first good height, the watch so far, the vantage, the instrument, the holds and
  whether it holds now, how the trip at the target ended and why, the report it carries).
* **The server log's `FC_RECON` lines** (one JSON object each, like `FC_DUMP`; logger only, never a faction's line):
  `order_end` (`ReconOrders.settle`: each order that ends or reopens, with its ending), `side_over` (`ScoutJob.nextSide`:
  the side given up and why: "no vantage", "could not get there", "no column reached", "no good look", with its best look)
  and `watch_end` (`ScoutJob.watchEnded`, as it starts down, leaves its column or a lair's ground watch ends: the watch,
  why it ended, the holds, who hurt it when it was hurt, and the operators' truth of the target's box,
  `BaseWatch.truth`: the soldiers in the sample's box whatever is in sight, the heroes there, a lair's monsters, taken
  at the watch's last sample, or at its end for a watch cut short). The holds (`ReconTrip.holds`, `heldTicks`) are
  counted for the operators and saved with the trip; nothing in the trip reads them.
* **The station** (`BaseInfo.warLines`, on the base's information panel): the council's last plan in its own words
  ("War council, day 5: waiting on the Grove Covenant settlement: 3 soldiers to send, 6 needed against ..."), the open
  orders, each enemy base's recon ("Recon of the Grove Covenant settlement at 400, 16: about 6 soldiers (scout Edrin
  Cole, day 5; 48% of the yard from pillar 12), fresh", "stale", "never watched", "no good look yet", "; 1 failed recon
  since, backing off"), the strikes since our last raid and the enemy soldiers and heroes seen away in the last half
  day. Never `LAST_COUNCIL` (its truth).
* **`tools/rolltrack.py`** records: `recon.jsonl` ("poll" records with every faction's orders, strikes, recons,
  sightings and plan, every scout's trip and the truth of each base, its soldiers home and away and its heroes; the
  `FC_RECON` lines as "log" records; a "launch" record with the plan launched on and the truth then) and `recon.log`.
  Nothing is judged there. **`tools/warcheck.py`** reads it: the launch basis ("recon N% day D"; a launch with no recon
  is a FAILURE but for an operator's raid), the orders, every focused look against the truth (and its instrument), the
  sides given up, the scouts attacked and pillar blocks left, the holds, the plan beside the truth away, the sightings
  by source, the waits on the reserve alone (an estimate that leaves gear out) and each faction's longest gap and why.
  **`tools/sim.py`** prints a `recon`, a `plan` and a `scout` line.
* **Tests.** GameTest `ReconOperatorsGameTests.theOperatorsSeeTheReconTheOrdersAndThePlan` (the dump's recon, order,
  strike, plan and roster bases; the station's lines with no truth in them; the truth of a watched box); six sabotages
  (the dump's recon, the plan, the station telling `LAST_COUNCIL`, the truth counting every faction, the dump's
  orders, the station's recon lines) were each caught. The tools ran on an 8-day headless campaign's logs (HANDOFF
  section 5: 34 orders ended, 21 watches, all good and each equal to the truth of the box, 4 launches on recons, 9 of 28
  reported orders blind on every side tried).
* **Docs (R7):** `knowledge.md` 1 (now a summary and a pointer here, the old model kept as history), 8 to 12;
  `missing_npcs.md` 3, 5 and 6; `MOBILITY_AND_WORK.md` 5.2 ("Scouting ahead"); README, BALANCE.md (War), HANDOFF and
  ROADMAP. No config key was added (`docs/factionclash-common.toml` is unchanged; a fresh server writes the same file).
  `logic/leader/Talents`' SPYMASTER text ("base reports carry garrison counts") is code and left for the talent's own
  task (section 9).

## 6. What replaces the 3-to-2 counter-attack's input

Losses seen at home are gone as an input. The same sighting is now a **trigger**:

* `BaseWatch.enemyFell` keeps its witness rule (an enemy soldier falling in our home area, or seen by a member standing
  in it). It no longer touches any report. It records `FactionState.struckBy[enemyFaction] = now`.
* The alarm also records it: an enemy faction's soldier noticed inside our walls box (`defenceAlarm`'s `remembered`).
* A later council pass places an **urgent** recon of that faction's reported settlement nearest to our base (2.1), at
  most once per `interval / 4` per enemy faction, once the alarm has been quiet for 600 ticks (the fight is over) and
  the counter-attack window is open; a strike seen while our own raid was out waits for the raid's end. If none of
  their settlements is reported, nothing happens: the faction does not know where they live. (`struckBy` is the
  faction's own observation, saved; it never lowers an estimate.)
* The counter-attack decision is today's (inside the interval, after `interval / 4`, at 3 to 2), on that fresh report,
  and only against a faction that struck us since our last raid (5.4). Inside the interval the council chooses its
  target among those factions' settlements only, so a weaker base of a faction that did not strike us cannot stand in
  the way (5.4). If the recon finds the garrison weakened by the beaten raid, the counter-attack goes. If it finds it
  whole, the council waits.
* **The counter-attack's plan** is 5.5's plan **with no share**: the count, the seen-away term (the strikers our people
  saw walk away from our walls and did not see fall, and any other soldier of theirs seen away) and the plan's heroes
  (the watch's, and once R11 is built the heroes known from sightings). The share stands for an army out of sight;
  this army was in sight at our walls, and what came, what fell and what walked away are known. Three to two of that: 5
  soldiers needed for 3 counted (4.5 rounds up), 6 for 4, 8 for 5. With the share as well it would be 8, 9 and 12, which
  a council's party (two thirds of its garrison) reaches only with a garrison of 12 to 18: counter-attacks would all but
  end. A launch at the interval keeps the full reserve (5.5); the counter-attack, though early, still asks at least half
  as much again as a launch at the interval would against the same report.
* **Survivors.** An enemy party beaten at our walls that walks home is in the reserve (R11) until a watch counts it in
  its yard (by face) or half a day passes. The survivors leave at the fight's end; the urgent recon waits 600 ticks of
  quiet, then walks out (about 850 ticks for 170 blocks at a walk, 5 ticks a block as in 2.5; the roll call's plan
  allows 10) and climbs, so the survivors are usually home before its watch, and counted there.
* In the replay (5.4) the logs' one counter-attack, Ember's 3 on Grove's 4 at 5.59, waits as a counter-attack (6 needed)
  and at its interval (4 needed); every raider who set out on it died.

A raid beaten at our walls therefore leads to a recon about 0.2 to 0.3 day later, and a counter-attack only if the scout
saw the enemy weakened: 3 to 2 against what it counted and the strikers seen walking away. Today the council attacked
"about 0" while the enemy still kept its third at home.

## 7. Deleted, kept, save format

Every deletion below lands in one task, R5 (the council's switch), together with the tests it breaks and their
rewrites; R1 to R4b and R10 only add, so the build and both suites pass after each task (section 11). R11 (sightings)
comes after the switch and deletes nothing.

**Deleted (code):**

* `Intel.Prior`, `Intel.lairPrior`, `Intel.estimate(Look, losses, lossAt, heroPower, Prior, now)`, `Intel.better`,
  `SAME_VIEW`, `FORGET_TICKS`, `weight`, `heroPower(Collection, now)` with its fading, `mergeHeroes` and `Intel.Look`
  (replaced by `Intel.Recon`). Kept: `Estimate`, `twoThirds`, `threeToTwo`, `partySize`, `TIE`, the hero list's parse and
  format.
* `Report.look`, `Report.losses`, `Report.lossAt`, `Report.seenAt()`; the look and loss logic in `Report.mergeBase`.
  Passing reports lose their heroes and counts.
* `BaseWatch.enemyFell`'s loss counting (it becomes the strike notice, section 6, and marks a sighting fallen, 5.5);
  passing looks' soldier and hero counts.
* `FactionDirector.estimate`, `likeOurs`, `seenText`; `watchTarget`'s looks (it keeps only the ruins: `seesFall` within
  `HEART_SIGHT` and the party's own heart break); `deliverRaidIntel` delivers only ruins; `forceRaid`'s prior (an
  operator's raid uses the faction's usable recon if it has one, else says "no scout's report").
* `ScoutJob.mergeOnTrip`'s look merge.
* `/fc admin dump`'s `look` and `losses` fields; `BaseInfo`'s "seen falling at our walls" text.

**Deleted (tests):** in `IntelTest`, the prior, the partial view, ageing and drift, never below what was seen, losses
and their fading, heroes' fading, `better` and the lair prior; in `KnowledgeGameTests`, the garrison that leaves unseen
is believed at home (rewritten, 10.2), losses lowering the estimate and the counter-attack on them, losses fading, heroes
fading and the lair's prior; `MissingNpcGameTests` line 508 and `HeroGameTests` line 263 (the hero raid draft; both
`seen.look`, an empty yard) are rewritten with a recon of an empty yard, which still launches under the reserve (half of
none is none). (`FCGameTests` no longer reads a look: its `groveSaw` test went with the pacts in f0c837f.) Every other
council test that launches on a count is recalibrated for the reserve: a party launches against C counted only with C
or more soldiers (5.5; 10.2 item 13).

**Kept:** ruins facts (`Report.fallen`, `BaseWatch.ruins`, `seesFall`, the raid party's ruins, "ruins stay ruins"), base
positions from any look, `BaseWatch.SIGHT` (64), the raid's plan (`raidPlanTicks`, `raidTurnHomeAt`), the operators'
truth (`LAST_COUNCIL`'s `[truth: …]`, `FactionDirector.defenders`, `defencePower`, `heroDefence`, `heroWarPower`) and
`KnowledgeIsolationTest` (which from R5 also checks that the council reads only `Report.recon`, and from R11 the
faction's own `FactionState.sightings`).

**Save format** (`CampaignData.FORMAT` 5, logged only):

* `Report`: new tag `recon` {soldiers, power, heroes, coverage, middle, watch, at, vantage, by, faces}, `reconFailedAt`,
  `reconFailures`, `reconSidesTried`. Old `look`, `losses`, `lossAt` and `heroes` tags are **ignored on load** (from R5;
  until then the old council still reads them): an old report is a position only, and its base is judged again by a
  recon.
* `FactionState`: new `reconOrders` (at most 2: target position, subject, kind, home base, orderedAt, urgent, scout UUID,
  takenAt, and from R3 what its scout told at the station, `reported`, with the sides an empty-handed trip tried,
  `reportedSides`: a taken order whose outcome a restart lost would never end), `struckBy` (faction to time),
  `reconUrgentAt` (R3: faction to the time of the last urgent order, for 2.4's one urgent order a quarter interval) and
  `sightings` (at most 64: entity UUID, faction, hero id, power, time, place, source, fallen; 5.5, task R11). An old
  `raidIntel` is kept only if it is ruins.
* `ScoutJob`: the recon state, its target, the side tried, the pillar (`Scaffold.Pillar.save`), the watch accumulator
  (soldiers by UUID: a runtime entity id changes at a reload and would count one soldier twice), `reconReport` and the
  sightings it carries home (R11). An old job loads as today's.
* `Report.recon`: an `optic` tag from R12 (none: the eyes).

## 8. Interactions

* **Missing scouts and the roll call.** The recon trip has its own plan (2.5). The council learns that a recon failed
  only by its scout going MISSING (its order lapses, and the target backs off). A death a recon scout saw is carried home
  as news, as on any trip.
* **The raid plan** (`raidPlanTicks`, `raidPlannedBy`, `raidTurnHomeAt`): unchanged. While its raid is out a faction
  places no recon orders (the counter-attack cannot launch then anyway).
* **Heroes on a raid.** `HeroRaid.choose` computes `homeHeroKnown` from a home hero within 64 blocks (an open item,
  `knowledge.md` 10). It should read "the recon this raid was launched on saw a hero" (R9, small). Built: 5.8.
* **The Hollow.** It estimates no defence: it raids the nearest settlement whenever a lair has 4 monsters and its
  interval passed, and the owner's rule is about estimating a defence. How it finds settlements (a sense of 96 blocks
  plus 5 for each block of its watch spire's column, at most 256, since lair_energy T5; `knowledge.md` 9) and how far it
  reaches belong to the lair-energy design (`docs/design/lair_energy.md`: lairs gather energy and spend it on buildings
  nearby, more monsters or a larger detection range); nothing here changes it. The spire stands on the hall's roof
  over the heart, above every sight line of 3.7's vantage and grid, and the nests stand off the gap axes (3.7, since the
  lair energy), so the recon of a lair is unchanged.
  It files no sightings, and its monsters are in no faction's reserve (they cannot be told from wild ones, 3.7).
* **Sightings and the roll call.** A scout's sightings travel home as its news does (`missing_npcs.md` 5): told at the
  station, lost with the scout if it dies, told late by one presumed dead that walks home (then aged by their own
  times). A soldier's fall a scout sees on its trip is carried home the same way and marks its sighting fallen; other
  members away carry no sightings and no falls yet (5.5's table). An enemy hero's fall is filed from `HeroManager`'s
  death path for every hostile faction whose members saw it (5.5), not only the killer's as today.
* **Sightings and a faction's fall.** Every member of a fallen faction dies where it is; nobody of ours sees most of
  those deaths, so their sightings stay until they age out (half a day), and a council may wait that long for an army
  that is dead. It learns of the fall from the ruins only (section 7), as today.
* **Sightings and a hero's return.** A hero seen falling stays in the plan: its sighting is dated at its expected
  return, the fall plus `heroes.reviveSeconds` (600 s, 12000 ticks), and counts until `RECON_FRESH` after it (5.5).
* **Elimination kills every member.** A recon scout of a faction that is eliminated dies where it is, with its report.
  Orders of a dead faction are dropped. A recon of a base whose faction fell watches an empty yard: a good report of
  "about 0" (with the plan of any of its soldiers our people saw away in the last half day, 5.5). The party sent there
  finds the ruins at 48 blocks ("found in ruins"), a player-like mistake. The heart stands inside the station hall, so no
  look from outside sees it.
* **Pacts** are gone (the other workflow): no joint offensive enters the decision, and no sworn enemy narrows the
  target list.
* **A scout-duty hero's mobility** (a flyer hovering, a climber on a cliff) as a vantage is left for later. It would
  need a stamina rule for hovering a minute. The wall top is excluded (section 1). A scout-duty hero runs `ScoutJob`
  (`Jobs` maps the scout role to it; `HeroLoadout.dutyRoleId` gives the hero that role), so it does a recon exactly as
  a scout does, pillar included.
* **Equal treatment.** The vantage is safe from the yard's guards because none within its 48-block reach can see it
  (3.5), a rule that protects a player standing there just as well. One difference is left, older than this design:
  vanilla's target search never picks an NPC 6 or more blocks above a soldier, while it picks a player at any height,
  so an enemy soldier passing below the pillar ignores the scout where it would attack a player. Making the search the
  same for NPCs and players is a combat item for later, outside this design (it would change every NPC on a pillar,
  woodcutters too); if it is done, passing soldiers will attack the scout and the hit rule brings it down (3.5), and the
  yard's guards still cannot see it. A member player of a faction files no recon (players file no base reports today); a
  player-filed recon at the station is a later item, and so are a member player's sightings (5.5).
* **Night, rain and monsters.** Rays do not depend on light: the scout sees the yard at night as by day, and a player
  sees a lit yard too (lanterns and torches). Faction NPCs do not sleep, so guards keep their posts at night and the
  count holds. The scout walks at night as scouts do today (it is not remote work under `remoteWorkInDaylightOnly`;
  the woodcutter's nightfall rule does not apply). Rain changes nothing. Monsters: on the ground, the usual step-aside
  rules; on the pillar, a hit ends the watch (3.5). A monster's own target search (vanilla's, the same quirk) does not
  pick an NPC 6 or more blocks up, and a spider that climbs the pillar and hits it ends the watch like any hit. At a
  lair, the night's wild monsters raise the count (3.7).
* **Performance.** One sample is 25 rays plus a line of sight per soldier in the box, every 40 ticks, for each scout on a
  watch: the same as a passing look today. The climb adds one sample per block from 4 up (at most 17 a side), and the
  column search reads at most 25 x 20 columns per side once (the band's 17 x 12 and 4 blocks round it, task R4a). With at most two open orders per faction, that
  is at most a few hundred rays a second across a campaign of four factions. Sightings: at home, one pass a second over
  the enemies in the home area while there are any (with the alarm's own sweep), a line of sight from the nearest
  members within 32; a scout's, with its existing look every 40 ticks.

## 9. PROPOSED constants (BALANCE.md, "War") and docs to rewrite

| Name | Value | Why |
|---|---|---|
| `Recon.STANDOFF` (settlement) | **61** (Chebyshev, from the centre block to the column) | from 60 out no yard place within the guards' `FOLLOW_RANGE` (48) sees the scout at any height up to 22, any side, both layouts (3.5); one block of margin. Also outside the alarm box (28) and the hero approach box (52) |
| `Recon.SIGHT` | **72** (horizontal, from the centre) | the focused look's reach; gives the column search a band 12 blocks deep |
| `Recon.LAIR_STANDOFF` | **46** | the leash (10) + a zombie's follow range (35) + 1 (3.7: a zombie may get more at a high regional difficulty) |
| `BaseWatch.SIGHT` | 64 (unchanged) | the passing look's reach |
| `Recon.PILLAR_MAX` | **20** | table 3.3: 12 to 14 on a gate side's axis, 17 to 21 on the other sides of a grown base |
| `Recon.CLIMB_PAST` | **2** | blocks above the first good look: the worst vantage counts 95% rather than 89% (3.4) |
| `Recon.BLOCKS` | **22** dirt | 20 + `TreeShape.PILLAR_SPARE` (2) |
| `Recon.SIDES` | **2** a trip | a blind side, then another |
| `Recon.MIN_POINTS` | **8** of the 25 points (32%), and the middle in view | 3.4: 99.4% counted, worst vantage 94.6% where the scout stops |
| `Recon.WATCH_TICKS` | **1200** | 3.4: one minute counts 99.4%; 600 counts 95.0% |
| `Recon.MIN_WATCH_TICKS` | **600** | a watch cut short at 600 still counts 95% on average (worst vantage 80%) |
| `Recon.FRESH_TICKS` | **12000** | half a day; equal to the lead, so an answered order is fresh at the interval |
| `Recon.LEAD_TICKS` | **12000** | the trip takes about 4500 to 6500; the scout may be away up to 6000 more |
| `Recon.RETRY_TICKS` | **12000**, doubling to **48000** | a blind or lost recon; stops a scout a day being fed to one target |
| `Recon.WAIT_TICKS` | **6000** | an order untaken this long asks for a second scout (the owner agreed, 2026-11-25) |
| `Recon.MAX_SCOUTS` | **2** a base | capacity for watching and exploring (the owner agreed, 2026-11-25) |
| `Recon.VANTAGE_TICKS` | **4800** | the plan's allowance: two sides (a climb and descent of up to 20 each, about 660 ticks), the walk round (about 200 blocks, 2000 ticks at the plan's 10 ticks a block), a hold (1200) |
| `Recon.THREAT_RANGE` | **16** | an enemy in sight this close: the scout on its pillar holds still and does not start down (3.5) |
| `Recon.HOLD_MAX` | **1200** | the longest it waits on the pillar after its watch for an enemy to leave; inside `VANTAGE_TICKS` |
| `Recon.QUIET_TICKS` | **600** (`NOTICE_MEMORY`) | an urgent order waits until the alarm has been quiet this long (the fight is over) |
| `Recon.URGENT_GAP` | `interval / 4` (9000) | one urgent recon per enemy faction per counter-attack window (`ReconRules.counterWindow`, the council's gate: never before the faction's first raid, section 17) |
| lair grid `reach` | **10** (the leash) | the monsters' ground, not the roofed hall |
| `Reserve.SHARE` | **0.5** | 5.5: the planning margin the owner asked for. At a half, two thirds of the plan is the count head for head; the replay's 6 of 16 go (it stops three launches that lost every raider who set out and keeps both wins). The guard model alone needs 0.25 |
| `Reserve.SHARE_LAIR` | **0** | 5.5: at 0.5 a party of 3 could not raid a lair of 5 (lairs start at 5); all three logged lair raids won without a loss; `lair_energy.md` changes lairs (question 2) |
| `Reserve.SHARE_DRONE` | 0.25 (a placeholder for Phase 6; no task here builds it, and it goes into BALANCE.md only when the drone is built) | 5.6: a watch from at least 36 above the middle of the yard sees its blind alleys (80 to 88% of the points); indoors and away stay unseen |
| `Reserve.COUNTER_SHARE` | **0** | 6: the counter-attack's plan is the count and the strikers seen walking away; with the share, 3 counted would need 8 at 3 to 2 |
| `Sightings.FRESH_TICKS` | **12000** (= `Recon.FRESH_TICKS`; R11) | a sighting counts as long as a recon does; a hero seen falling rises at home in 600 s (12000 ticks) |
| `Sightings.MAX` | **64** a faction (R11) | several raid parties' worth, kept by UUID; the oldest dropped first |
| `Sightings.FIELD_SIGHT` | **64** (`BaseWatch.SIGHT`; R11) | a scout's sightings in the field: in sight within 64 |
| `Sightings.HOME_WITNESS` | **32** (the roll call's witness reach; R11) | an enemy in our home area is a sighting when a member within 32 sees it |
| `Recon.SIGHT_SPYGLASS` | **96** (R12; as built `ReconOptic.SPYGLASS.sight()`, 5.9) | 5.6: vanilla's line of sight ends at 128; from 96 the yard's far side lies within about 120 |
| `ScoutJob.GLANCE_TICKS` | **20** (the owner's answers of 2026-11-26, 16.1) | a look of the climb through a spyglass is taken a second after it is raised, as a player checks the view; only a spyglass raised at that moment reaches 96 |
| `ReconVantage.WADE_MAX` | **2** (16.1) | the deepest water a vantage column may stand in, as a player wades; the water cells take the pillar's first blocks |
| `Sightings.MAX_KNOWN` | **64** a faction (16.1) | the enemy heroes a faction knows of, by hero id, never aged out; far more than any campaign holds |
| removed | `Intel.FORGET_TICKS` 48000, `SAME_VIEW` 0.1, the lair prior | no prior, no drift |

**Docs the implementation rewrites:** `knowledge.md` section 1 (the whole estimate model becomes a pointer here),
section 8 (tests), section 9 (exceptions: "what a look counts", the pact bullet), section 10 (heroes on a raid), and
section 11's items 3 and 4 plus its open items on the 24-report cap, raiders' kills, the loss count and "never at 6".
Section 12 stays as history with a note. Also `missing_npcs.md` 3 (the plan table: the recon trip) and 6 (the last
bullet), README (war), BALANCE.md (War), HANDOFF (architecture row for `BaseWatch`, `Intel`; how to watch recons),
ROADMAP status, and `docs/factionclash-common.toml` if a config key is added (none is proposed). Two more, found by the
review: `docs/heroes-v2/MOBILITY_AND_WORK.md` 5.2, "Scouting ahead" (a flyer on a raid feeding the faction's report of
the target: a raid party's look, which no longer feeds an estimate; a scouting hero's look counts only as a focused
recon, on the scout duty and sent to watch), and the `SPYMASTER` text in `logic/leader/Talents` ("base reports carry
garrison counts"), which must become an improvement of the focused recon when that talent is built.

The owner's answers (section 14) add: ROADMAP Phase 6, the "Faction tech levels and research" row (recon instruments as
rows of `recon.md` 5.6: the drone, with its share and hover height; binoculars' own job, or their merging with the
spyglass) and the "Scouting vehicles" row (a balloon or helicopter is a vantage outside the walls with a pillar's
coverage, at most 60%; only a vantage over the yard sees more); ROADMAP Phase 3, the "Radio / communication tower" row
(a recon and its sightings reported by radio: known when sent, dated by the watch); BALANCE.md (War) the reserve, the
sightings and the spyglass's reach; README (war) the plan and its launch line; `missing_npcs.md` 5 (sightings are news
carried home). The spyglass stays a vanilla item in every one of them (never behind a tech level).

## 10. Tests

### 10.1 Unit (pure: `logic/campaign/ReconTest`, `IntelTest`, `WhereaboutsTest`)

1. `Recon.good`: 8 of 25 with the middle passes; 7 of 25 fails; 20 of 25 without the middle fails; a watch of 599 fails.
2. `Intel.estimate`: none for no recon, a blind one (0% coverage: **never** "about 0") and a stale one (12001); otherwise
   the faces counted with no extrapolation, power 1 when none were seen, and only the heroes of that watch.
3. Merging (table in section 4): a passing look never clears, ages or replaces a recon; a blind recon keeps the good
   one and raises the back-off; a newer good one replaces it; an older one does not; ruins drop it.
4. Orders: the window (the lead, the first war's gate); no order while a raid is out or with party 0; priority (urgent,
   never judged nearest, stale lowest); one per target, two per faction; back-off doubling and its cap; the urgent gap;
   the second-scout need after 6000; every ending of 2.1's table (an empty-handed scout, a dead or retrained one, an
   order left untaken).
5. The counter-attack: inside the interval, 3 to 2 goes only against a faction in `struckBy` since our last raid. A
   fresh ordinary recon at 3 to 2 inside the interval waits. Inside the interval the target is chosen among the struck
   factions' settlements only: a weaker base of a faction that did not strike us, with a usable report, does not stop
   the counter-attack on the striker's base that passes 3 to 2; at the interval both are candidates again. Inside the
   interval with no faction that struck us since our last raid, there is no candidate and no waiting line (the council does
   nothing until the interval, so 10.4's "longest gap, and why" never counts that time as waiting for a report).
6. The watch accumulator: distinct UUIDs counted once over 30 samples (and once when the accumulator is saved and
   loaded mid-watch), the point mask's union, the middle seen once is enough, a hero's power kept.
7. The vantage ring: candidates at Chebyshev 61 or more and Euclidean 72 or less, the axis first, then the nearest the
   standoff; side order (the gate side facing home, then the other, then the side facing home, then the last; a further
   attempt starts at the first side not yet tried, so two trips cover all four); a lair's gap axes at 46 to 64;
   climbing two past the first good height, never past 20.
   The hold: an enemy within 16 keeps the scout up; a hit or a broken pillar block brings it down; the hold after the
   watch never passes `RECON_HOLD_MAX`, and the plan (item 8) covers it.
8. `Whereabouts.reconPlan` and the follow-up need on MISSING.
9. Kept as they are: `twoThirds`, `threeToTwo`, `partySize`.
10. `Reserve.plan` (5.5): 4 counted, nothing seen away: 6; 4 counted and 3 seen away: 7 (the larger term, not 9); 0
    counted, nothing seen away: 0; 0 counted and 5 seen away: 5; a face the watch counted is not in the reserve; one seen
    to fall is not; one seen 12000 ticks ago is in, 12001 out; two thirds of the plan is the count for 1 to 11 counted;
    the plan's unit is the mean power of its soldiers, 1 when it holds none; a hero seen at our walls and missed by the
    watch joins at its power, one filed by an earlier watch and missed by this one too, one the watch saw is counted
    once; a hero seen falling counts from its fall until 12000 after its expected return (the fall + 12000), not after;
    a known hero with no soldier beside it counts 0 under the backbone; a lair's share is 0; with an empty ledger (R5
    before R11) the plan is the count, its share and the watch's heroes. (The Phase 6 rows of 5.6 are tested when built.)
11. The sightings ledger (pure): the newest per UUID; a soldier's fall marks it and a later sighting does not undo it (a
    hero's does); the cap of 64 drops the oldest; a sighting counts for its faction's reported settlement nearest to
    where it was seen, a watch's for the base watched.
12. **Never an estimate**: no recon, a blind recon or a stale one gives no plan, whatever the sightings hold.
13. The counter-attack's plan: the count and the seen-away, no share; 3 counted need 5, 4 need 6, 5 need 8.
14. The target by its plan: of two bases, the one with the smaller count but the larger seen-away reserve is not chosen.
15. The lines: each form of 5.4 (the share's reason, sightings, a hero, "alone: not counted", an empty yard, the wait).

### 10.2 GameTests

Each test has its own `batch`, uses `skyAccess = true` where a heightmap is read, and removes every pillar and wall it
built in its cleanup. Items 1 to 3, 8, 9, 11 and 12 run a real scout and watch in `mobility_field`. The council tests
(3's council side, 4 to 7, 13 to 17) run on the `platform` as `KnowledgeGameTests`' council tests do today (`base(h,
40)`: half 2, radius 3, so a home area of 6 blocks, `RollCall.homeRadius` = the walls' half plus 4), with the target a
bare record 200 blocks off (`enemyBase`) and its recon delivered by the test as `deliver` hands in a report today; their
enemy soldiers and heroes are placed and moved by the test. Item 18 runs a real scout on the `platform`, outside that
small home area. Three facts of the GameTest world shape them (checked by the review):

* **Height and sky.** A test's area is boxed in barriers (`StructureUtils.encaseStructure`): on its four sides always,
  and over its top, at the template's height, unless the test has `skyAccess = true`. Without it a pillar on the 8-high
  `platform` stops at the barrier ceiling and the column search finds no open sky. So every test that climbs or reads a
  heightmap has `skyAccess = true`. The 32 x 24 x 32 `mobility_field` (`HeroMobilityGameTests.FIELD`, where
  `GameTestBases.register` already works) gives room for two bases and a vantage; the 24 x 24 `platform` is tight for
  that.
* **Two bases.** `GameTestBases.register` centres the home base at relative (12, 2, 12) and gives it no station; the
  test places a `REPORTING_STATION` and its point as `aSurveyIsTheFactionsOnlyWhenTheExplorerIsHome` does, and puts the
  target at another centre with the `enemyBase` helper of `KnowledgeGameTests` (its own `testHalf`). The real standoff
  (61) does not fit: the target carries a transient `testStandoff` (like `testHalf` and `testRadius`). Measured with the
  review's model: a 4-high ring of half 4 seen from 10 blocks off its centre (6 outside the ring) gives a good look
  (15 of 25 points and the middle) at N = 8; from 12 blocks, at N = 9.
* **No reliance on the guards' targeting.** The defenders are soldiers with no AI (`setNoAi`), placed by the test, and
  the one that must walk in and out of view is moved by the test each tick. Nothing in a test depends on whether a guard
  would pick the scout as a target (3.5).

The climb, look, watch, descent and report run for real.

1. **reconOfAWalledBase**: a target with a 4-high ring (half 4) and 3 soldiers inside; a scout with the order and
   22 dirt, vantage column 6 blocks outside the ring. It climbs, stops two above the first good height, watches (a
   test-shortened watch), takes the pillar down (no dirt left in the world, the blocks back in its backpack), walks to
   the station, and the faction's report has a good recon counting 3.
2. **distinctFacesCountedOnce**: one soldier walking in and out of view across the watch counts 1, not one per sample;
   a soldier shut in a stone box the whole watch is not counted.
3. **aBlindReconIsNotUsed**: a ring too high for the pillar cap; the report says "could not see inside", and the council
   does not launch and backs off.
4. **noLaunchWithoutAFocusedReport**: a passing look that saw the yard empty; the council does not launch and places an
   order.
5. **lossesAtOurWallsDoNotMoveTheEstimate**: enemy soldiers killed at our walls in sight of home; the fresh recon's
   count is unchanged and an urgent order goes to their nearest base.
6. **theRaidPartysLookIsNotAnEstimate**: a party at the target sees the yard; no recon results. The ruins it makes still
   come home (`aPartyThatBreaksTheHeartBringsTheRuinsHome` kept).
7. **aStaleReportOrdersANewRecon**: a good recon aged past 12000; no launch; an order is placed.
8. **aDeadScoutsReportIsLost**: the recon scout killed on the way home; nothing is delivered. When it goes MISSING the
   order lapses as lost and the target backs off.
9. **theOrderIsTakenAtTheStation**: an order placed while the only scout is away is taken only when it reports.
10. **oldReportsLoadAsPositions**: a saved report with a `look` and `losses` loads with no recon.
11. **aPatrolDoesNotBringItDown** and **aWatchCutShort**: an enemy soldier walks past the pillar's foot within 16
    blocks; the scout stays up, keeps watching and comes down only after it has gone. Then a hit (the test damages the
    scout) mid-watch: it comes down and goes home, and its report is good only past 600 ticks.
12. **lairRecon**: a lair test base; the scout watches from the ground on a gap axis and counts its monsters.
13. Kept: `aScoutCountsOnlySoldiersInSight` (now on a recon sample), `ruinsSeenStayRuins…`, the raid's plan tests, and
    `tenSoldiersAttackAGarrisonLikeTheirOwnWhereNineDo` rewritten for the reserve: it cannot keep "a recon of the same
    garrison", since 10 counted make a plan of 15 and need a party of 10, and ten soldiers at home send 6. Rewritten:
    ten soldiers at home (party 6, same gear on both sides) launch against a recon counting 6 (plan 9, two thirds 6)
    and wait against one counting 7 (plan 11, two thirds 7). It pins the reserve's whole-soldier arithmetic. Also new:
    **aCounterAttackIsNotBlockedByAWeakerBystander**: a struck faction's base passes 3 to 2 inside the interval while a
    weaker base of a faction that did not strike us has a usable recon; the counter-attack goes to the striker.
14. **aSoldierSeenAtOurWallsJoinsTheReserve**: two enemy soldiers (no AI, moved by the test) stand in our home area in
    sight of a member, then are moved off; a good recon of their base counts 1. The plan holds 3, and the launch line
    reads "a reserve of 2 (2 ... soldiers seen at our walls on day D, not seen to fall)".
15. **aSoldierSeenToFallIsNoReserve** and **aFaceCountedInTheWatchIsCountedOnce**: one of the two is killed in sight
    of a member; the other's UUID is among the delivered recon's `faces` (the watch counted it in its yard). The plan is
    the count and its share.
16. **anEmptiedBase**: the target's yard empty in a good recon. With no sighting, the council launches its smallest
    party (R5). With 6 of its soldiers seen leaving, filed as the recon scout's watch sightings (both sides in the same
    gear), a council with a party of 3 waits and one with 4 goes (R11).
17. **aHeroSeenAtOurWallsJoinsThePlan**: an enemy hero fixture seen at our walls; the delivered recon counts 3 soldiers
    and no hero; the plan holds the hero and the launch line names it.
18. **aScoutCarriesItsSightingsHome**: a scout meets an enemy soldier in the field; the faction's sightings stay empty
    until it reports at the station; a scout killed before it reports brings nothing.
19. The follow-up to the live check's dirtless trip (section 18, 3.8; `ReconDirtGameTests`, as built):
    **reconDirtDugRoundTheHomeArea**: our base in the middle of `mobility_field` with a home area of 15, no dirt stored
    or carried; the point its dig is seeded at lies in a plot of grass with a sapling every 3 blocks (nothing may be
    dug there), and open grass lies north-west, beyond the first search's reach and off the road strip. The scout sets
    out with dirt from that grass, every block one cell of it, the plot untouched. **reconDirtShortTripGivesItsOrderBack**:
    the recon field with a 14-high ring, no dirt anywhere: the first trip cannot climb a block; home, its order is given
    back and taken again, the target's report untouched (no recon, no failure, no side tried), and it digs again before
    it sets out; the second trip counts as any (both gate sides tried, a blind recon, one failure).

### 10.3 Sabotages (each must fail a test)

An estimate from a passing look (4); the coverage gate removed (3); the middle requirement removed (unit 1 and a
GameTest variant where only a corner is in view); counting per sample instead of per face (2); losses still subtracted
(5); the party's look written as a recon (6); freshness ignored (7); a 3-to-2 launch inside the interval with no strike
(unit 5); an order never ended when its scout comes home empty-handed (unit 4); a report written at the watch's end
instead of at the station (8, 9); a passing look clearing a recon on merge (unit 3); the pillar left standing (1); the
standoff back at 53 (unit 7); the scout coming down for a passing soldier (11); a hold with no bound (unit 7). For the
reserve: the reserve left out (14); the sum of the two terms instead of the larger (unit 10); a sighting kept when the
watch counted its face (15); a soldier seen to fall kept (15); sightings that never age (unit 10); a field sighting
known before the station (18); a plan or a launch from sightings with no recon (unit 12); the share in the
counter-attack's plan (unit 13); the target chosen by the bare count (unit 14); a known hero left out of the plan (17).
From the review of the update: the target chosen over every report inside the interval (unit 5 and 13's
`aCounterAttackIsNotBlockedByAWeakerBystander`); a waiting line written inside the interval with no strike (unit 5); the
game side keying the accumulator by the runtime entity id (R4b's save-and-load watch GameTest; a pure unit test cannot
see which id it is handed); the reserve left out of the decision (13's rewritten ten-soldier test, which then launches
against 7); a hero's fall filed only for the killer's faction (R11's hero-fall test). From the follow-up to the live
check (19): the first search without ground ending the dig (the home-area test sets out with none); a dirtless climb
counted as any trip (the short-trip test finds the failure and both sides at its first return); the bound on free
returns removed (the same test never ends: its order is given back 12 times in 6000 ticks); the whole-area seeds
reaching only the lattice points inside the home area, not their windows (unit `DirtPatchTest`).

### 10.4 Live acceptance (campaign check; `rolltrack.py` and `warcheck.py`)

`rolltrack.py` logs recon orders (placed, taken, lapsed), each watch's samples summary and each recon delivered, with the
truth: the soldiers in the target's walls and its heroes at the watch's last sample. `warcheck.py` adds:

* **every launch rests on a usable focused report**: basis "recon N% day D"; any launch without one is a failure;
* **the recon against the truth** at the watch's end: the mean and worst miss in soldiers, for settlements and lairs
  apart. Target: mean miss at most 1 soldier; no good recon above the truth;
* **coverage per focused look** (a histogram) and the share that were good. Target: at least 70% good, none blind
  because it was too close to see over the wall (pillar height and side reported);
* **orders**: placed, taken, delivered, lost and blind; the wait from order to taking; scouts lost on recons;
* **the longest gap without a launch**, and why: no usable report (waiting, back-off, blind) or "wait" on strength;
* **interrupted watches** by cause, and pillar blocks left behind (0 except a scout killed on its pillar);
* **recon scouts attacked** at the vantage, by whom (a guard from the yard must be 0: the standoff's promise; a passing
  party, a hero, a monster, a player), the holds on the pillar and their length, and the targets that never got a good
  recon on any side (trees, hills);
* **heroes**: every hero at the target's base at the watch's end against the heroes the recon saw (a hero indoors or
  away on its duty is missed, 5.3);
* **the plan against the truth** (5.5): at each launch, the reserve and what it rested on (the share, the soldiers seen
  away, the heroes known) beside the target faction's soldiers truly outside its walls box and its heroes away; how
  often the seen-away term was the larger; sightings recorded by source (home, field, watch), and how many of them were
  dead or back home at the launch; launches that waited on the reserve alone;
* **lairs** (5.5): each lair's count against its monsters at the watch's end; if counts run low, a lair share for the
  lair-energy design;
* **blind bands** (5.6): recon orders that ended blind on every side tried, and why (trees, hills, the cap); more than
  one in five calls for a look at the bands (R12, the spyglass, is built already: how often a scout carries one, and
  how often its deeper band helped, are measured too);
* **the war rate** against the replay's 35 to 50% of the logged launches (5.4);
* regressions as before: recruitment, stuck recoveries, tick time.

## 11. Implementation tasks (in order; one agent each)

Each task builds, passes both suites and carries its own tests. R1 to R4b and R10 only **add**: the old council keeps
judging by the old estimate until R5 switches it, so no build in between has a council with nothing to judge by, and no
build has a broken compile. Every deletion of section 7 lands in R5 with the tests it breaks. R5 plans with an empty
sightings ledger (the count, its share and the watch's heroes); R11 then adds the sightings, the designer's addition of
question 1, so the switch does not wait on them and is whole without them. The download jar is not rebuilt in this
phase (the owner deferred it until heroes are playable): no task rebuilds it or touches README's SHA line.

| Task | Size | Content | Tests in the task |
|---|---|---|---|
| **R1** | S | Pure rules, additive: `Intel.Recon` (record, `good()`), a new `Intel.estimateRecon` beside the old estimate, the merge rules of section 4 as a pure function, `logic/campaign/ReconRules` (window, priority, back-off, urgent gap and quiet, second-scout need, side order, the vantage band 61 to 72, climb past, the hold's bound, and the council's candidate filter: inside the interval only the struck factions' settlements, none without a strike), `Whereabouts.reconPlan`. Deletes nothing | unit 10.1 items 1, 2, 4, 5, 7, 8 |
| **R2** | M | Records, additive: `BaseWatch` recon sample beside the passing look (point mask, middle, UUIDs and powers, `RECON_SIGHT` 72, the lair grid's reach 10); `Report.recon` (with the counted faces' UUIDs), `reconFailedAt`, `reconFailures` with the merge and their save (`CampaignData.FORMAT` 5; the old `look` and `losses` tags are still read, for the old council, until R5); `FactionState.reconOrders` and `struckBy`, saved; `enemyFell` and the alarm also record `struckBy` (they still count losses until R5) | unit 10.1 items 3, 6; GameTests: a recon sample variant of `aScoutCountsOnlySoldiersInSight`, a save and reload of a recon and of the orders |
| **R3** | M | Orders: `ReconOrders.place` and `settle` in `raids()` (census moved up, the window, the urgent order after the quiet, every ending of 2.1), the `LAST_COUNCIL` order line. The decision itself is unchanged. (No scout takes an order before R4b, so the needs that react to untaken orders come with R4b) | GameTests with a scout's record driven by the test: an order placed in the window and not outside it, one per target and two per faction, each ending |
| **R4a** | M | The shared pillar: lift the climb and descent driver out of `WoodcutterJob` (jump and place, hold still, break underfoot, misses, save and resume) into `work/PillarClimb` beside `Scaffold`, with a "look at each block" hook. Woodcutters use it unchanged. The vantage column search (`work/ReconVantage`: side order, band, axis first, ground it can walk to, plan and alarm boxes) | every woodcutter tall-tree GameTest unchanged; a column-search GameTest in `mobility_field` (a hill, a tree, a base plan in the band) |
| **R4b** | M | `ScoutJob` recon trip on R4a, and the recruitment needs it brings (a second scout after `RECON_WAIT`, the follow-up on a MISSING scout instead of `departedAt + SCOUT_OVERDUE_TICKS`): take the order at home, keep or dig 22 dirt, travel, climb and look, climb two past, watch (the accumulator), the hold and the hits, down, the next side, `reconReport` held apart and delivered first at the station, `tripPlanTicks` recon branch, save and load; lairs on the ground on a gap axis | GameTests 10.2 items 1, 2, 3 (the blind report delivered), 8, 9, 11, 12 in `mobility_field`; the second-scout need; a watch saved and loaded midway counts a soldier seen before and after the load once (its UUID) |
| **R5** | L | The switch and every deletion: `raids()` judges only usable recons, on the plan of 5.5 from R10 with an empty sightings ledger (the count, its share, the watch's heroes): the target by its plan, inside the interval only among the struck factions' settlements, two thirds of it at the interval, the counter-attack's 3 to 2 only after a strike, on the urgent recon and its own plan (6); the waiting and launch lines of 5.4 (all but the sightings' form); `watchTarget` and `deliverRaidIntel` ruins only; `forceRaid`'s line; delete the prior, the drift, the losses, `better`, `Intel.Look`, the passing look's counts and heroes, `enemyFell`'s loss counting, the old save tags (ignored on load), the dump's and `BaseInfo`'s loss text; rewrite the old tests (`IntelTest`, `KnowledgeGameTests`, `MissingNpcGameTests` line 508, `HeroGameTests` line 263, the hero raid draft) and recalibrate every council test that launches on a count for the reserve (7); `KnowledgeIsolationTest` (the council reads only `Report.recon`). Large, and not split: a deletion and the tests it breaks must land together for both suites to pass | GameTests 10.2 items 3 (the council side), 4, 5, 6, 7, 10, 13 (with the rewritten ten-soldier test and `aCounterAttackIsNotBlockedByAWeakerBystander`), 16 (its first half: no sighting); unit 10.1 item 15 (all but the sightings' form); every sabotage of 10.3 that needs no sighting |
| **R6** (built, 5.10) | S | Operators and tools: `/fc admin dump` (recon, orders, `struckBy`), `BaseInfo` station lines, `sim.py`, `rolltrack.py` (orders, watches, holds, truth at the watch's end), `warcheck.py` (basis "recon", the recon against the truth, gaps, scouts attacked; the plan's reserve and what it rested on beside the target's soldiers outside its walls and heroes away at the launch; sightings by source) | the tools run on a short campaign's logs |
| **R7** (built, 5.10) | S | Docs: `knowledge.md` (section 9's list), `missing_npcs.md`, `MOBILITY_AND_WORK.md` 5.2, README, BALANCE.md, HANDOFF, ROADMAP (status, and the Phase 6 and Phase 3 rows of section 9). The download jar is not rebuilt in this phase | none |
| **R8** (done, 18) | L | Campaign verification (10.4) on a fresh world, the same seed and setup as the last two; report the replay's prediction (section 5.4) against what happened, the plan's terms against the truth, and the blind bands that decide R12 | the live checks of 10.4 |
| **R9** | S | `HeroRaid.homeHeroKnown` from the launching recon's heroes (instead of a hero within 64 blocks) | a hero raid GameTest with and without a hero in the recon |
| **R10** | S | Pure rules, additive: `logic/campaign/Reserve` (the plan of 5.5: the larger of the share and the seen-away, faces counted once, the heroes known, the backbone, the lair's and the counter-attack's share of 0, the line's reason text; with an empty ledger the count, its share and the watch's heroes) and the pure sightings ledger (newest per UUID, fallen, age, the cap, the attribution). Nothing reads it yet | unit 10.1 items 10 to 13 |
| **R11** | M | Sightings, after the switch (only if the owner keeps them, question 1): `FactionState.sightings`, saved; written at home (the alarm's noticed intruders; enemies in the home area a member NPC or hero within 32 sees), by scouts on any trip (carried with their news, told at the station, lost at a death) and by the recon watch (the target's soldiers outside its box, and every hero it saw); falls marked through the hooks of 5.5 (`enemyFell` at home, a scout's carried fall, and an enemy hero's fall filed from `HeroManager`'s death path for every hostile faction whose members saw it); the council's plan reads the ledger (seen-away, known heroes, the sightings' line form); `/fc admin dump` lists them; `KnowledgeIsolationTest` also allows `FactionState.sightings` | GameTests 10.2 items 14, 15, 16 (its second half), 17, 18; unit 10.1 item 14 and 15's sightings form; a save and reload of sightings; a home sighting and a fall seen at home; an enemy hero's fall seen by a third faction's member is filed for that faction; the reserve's sabotages of 10.3 |
| **R12** | M | The spyglass (5.6; built 2026-11-26 before R6, the owner's answer to section 12 question 3; as built: 5.9), first planned only if R8 found more than one recon order in five blind on every side tried: amethyst shards taken from a geode by a miner or cave miner (vanilla's loot table), the blacksmith's spyglass (two copper ingots, an amethyst shard) for a scout with none, the scout's carry rule (held in hand while it watches), `Recon.SIGHT_SPYGLASS` (96) and the band 61 to 96 when it carries one, the report's `optic` tag and `ReconOptic`'s first rows. Never behind a tech level | a column-search GameTest on a test base with a transient sight (the 96 / 72 ratio scaled to fit `mobility_field`: a hill just beyond the eyes' scaled reach is found only with a spyglass); a miner breaking amethyst clusters the test placed keeps their shards; the recipe and the carry rule |

Order: R1, R2, R3, then R4a (it can start beside R2 and R3), R4b, R10 (pure; any time before R5), R5 (after R4b and
R10), R11 (after R5; dropped if the owner says no to sightings). R6 can start after R2 for the logging and must finish
after R5 (and after R11 for its sightings columns, if R11 is built); R7 after R5 (and R11 if built); R8 after R6 and R7;
R9 any time after R5; R12 after R8, and only if R8 calls for it (the owner moved it: built after R11, before R6 and
R7, 2026-11-26).

## 12. Questions for the owner

The first version's three questions (counting only what the scout saw, a second scout, the Hollow's sense) were
answered on 2026-11-25; section 14 has the answers and what they changed. New questions, from those answers:

1. **How large a reserve, and whether what our people saw elsewhere may raise it.** Recommended: **half again the
   soldiers the scout counted**, so a council attacks with at least as many soldiers as its scout counted. About 35 to
   50% of today's launches would go: 6 of the 16 logged; the three it stops all lost every raider who set out, and both
   wins still go. A quarter again: 8 of 16. As many again: 2 of 16, and one of the two wins would not have gone. The
   design adds one thing you did not ask for: enemy soldiers and heroes our own people saw away from that base in the
   last half day (at our walls, met by a scout, seen leaving from the pillar) raise the reserve when they are more, and
   only on top of a scout's fresh count. Recommended: **keep it**, built last (R11); it changed none of the 16 logged
   launches. If you say no, R11 is dropped and the reserve is the half alone. **Answered 2026-11-26: "ok"** (as built
   in R5 and R11, 5.7 and 5.8).
2. **Lairs without a reserve, for now.** Recommended: **yes**. A lair is judged on the monsters counted. With the
   reserve a party of 3 could not raid a lair of 5, where lairs start, and all three logged lair raids were won without
   a loss. The lair-energy design changes lairs; a lair reserve can come with it if lairs turn out under-counted.
   **Answered 2026-11-26: "ok"** (as built in R5).
3. **The spyglass.** Recommended: **a vanilla item, never behind a tech level, built after the live check if trees and
   hills often leave a target unseen**. A scout carrying one watches from up to 96 blocks instead of 72: more room to
   find a clear column or a hill, not a shorter pillar. It needs amethyst, which no NPC gathers yet.
   **Answered 2026-11-26** (with 1 and 2 as recommended): "we can use the spyglass leaving potential for more
   advanced recon items made for this mod in the future that will require tech level, vanilla spyglass requires no
   tech level". Built at once as R12 (5.9), its instruments as rows of data for the tech phase's own.

## 13. Critique (2026-11-25)

An adversarial review of this design, the same day. It rebuilt the ray model and the guard model independently (from
`BaseWatch.look`, `BaseLayout`, `ProjectLayouts.house`, `LairLayout`, `GuardJob` and the 21.1.209 sources), read the
code each claim rests on, and changed the design where it was wrong. The scripts stay in the review's scratchpad; every
number they gave is in the sections above.

**Checked and kept.** The owner's rule is followed: only a focused report estimates a defence; no prior (none for
settlements, none for lairs, no default garrison), no losses, no raid party's or passing look, no hero carried over; a
blind look is no estimate and never "about 0". (The order priority reads a stale recon's count only to choose which
base to watch first, never to launch.) The ground table (0% from outside the walls, the live 23 of 26 reproduced), the
pillar tables, the lair tables and the face count were reproduced: 99.4% of a guard garrison on average at the scout's
stop height, 94.6% from the worst vantage, and a garrison of 3 never counted as 0. Vanilla's 4-block vertical target
search for non-players, the zombie's 35-block follow range and the eye height 1.62 were read in the sources.

**Changed:**

1. **The standoff, 53 to 61, for equal treatment (3.5).** At 53, 11 to 21 yard places within the guards' 48-block
   reach saw the scout at its stop height (the staging chest's post among them). It was safe only because vanilla never
   picks an NPC target 6 or more blocks above a guard, while a player on the same pillar would be attacked. From 60 out
   no yard place within 48 sees it, at any height up to 22, on any side and both layouts (every column 8 to either side,
   a 1-block grid, checked at 60, 61, 64, 68 and 72); 61 keeps a block of margin. The focused look now reaches 72
   (`RECON_SIGHT`) so the band is 12 blocks deep; the passing look keeps 64. One difference from a player remains and is
   named (3.5, 8): an enemy soldier passing below the pillar ignores an NPC scout by the same quirk; the hold rule is
   written so that an equalised search would simply bring the scout down by its hit rule.
2. **The pillar cap, 16 to 20, and the dirt, 18 to 22 (3.3, 3.5).** At 61 to 72 a gate side needs 12 to 14 on its axis
   (up to 18 off the axis of a grown base) and the other sides 17 to 21. Table 3.3 now shows the band used; its old first
   column (52) lay inside the old standoff.
3. **The threat rule was backwards (3.5).** The vantage sits on the gate axis, the enemy's road; "a soldier within 16:
   come down at once" sent the scout down into every passing party. It now holds on top and keeps watching, comes down
   only when hit or when its pillar is broken, and waits at most `RECON_HOLD_MAX` (1200) inside its plan.
4. **The trip's plan (2.5).** `RECON_VANTAGE_TICKS` 2400 to 4800: the walk round between the gate sides alone is about
   200 blocks, 2000 ticks at the plan's pace, the two climbs and descents about 1300 and the hold up to 1200; with 2400
   a live scout on its second side could be reported missing.
5. **The side rotation (3.5).** "Each attempt starts one side later" with two sides a trip gave sides 1-2, then 2-3: a
   blind side was tried again and the fourth side only on a third trip. The next attempt now starts at the first side
   not yet tried (a 4-bit mask on the report).
6. **Facts corrected.** The 36% north-west ground look was taken from inside the wall ring (3.2); "30%" is 8 of 25 points,
   32%; guards' stays last about 160 to 200 ticks, not up to 360 (the bound is drawn every tick; 3.4); `WallEntry` puts no
   hero on a wall top, it only takes a raider over the wall (1); the scout takes an order at the station or the
   storehouse, its `HOME` state (2.1); the order window is `nextRaidAt - RECON_LEAD` (2.1); a lair's roof has holes and a
   zombie's follow range can grow at a high regional difficulty, and wild monsters count at night (3.7).
7. **The urgent recon (2.1, 6).** It waits until the alarm has been quiet 600 ticks (the scout must not walk out through
   the attackers), and a strike seen while our own raid was out is acted on after the raid's end.
8. **The replay's claim (0, 5.4).** "Fewer parties wiped out" was true only in number: of the 9 launches that would still
   go, at least 7 failed in the log. The share of launches that fail is set by the hard defence, as the owner chose.
9. **Missing interactions (8).** Equal treatment, night, rain and monsters, a scout-duty hero (it runs `ScoutJob`), the
   performance of the climb and column search; and two more docs to change: `MOBILITY_AND_WORK.md` 5.2's "scouting
   ahead" (a raid's look) and `SPYMASTER`'s text (9).
10. **GameTests (10.2).** A test's area gets a barrier ceiling at its template's height unless it has `skyAccess = true`
   (read in `StructureUtils.encaseStructure`), so every climbing test needs it; the 32 x 32 `mobility_field` gives room
   for two bases and a vantage. The home base gets a station placed by the test and the target its own centre (the
   `enemyBase` helper); defenders have no AI, so no test depends on guard targeting. Two tests were added to 10.2 item
   11 and three sabotages to 10.3.
11. **The task order (11).** As written, R1 deleted the prior and losses that `FactionDirector`, `Report` and `BaseWatch`
    still used (no compile until R3), R3 switched the council before any scout could make a recon (a build with no
    wars), and the GameTests waited for R5. Now R1 to R4b only add, each task carries its own tests, the scouts make
    recons (R4b) before the council needs them, and every deletion lands in R5 with the tests it breaks.

**Left for the live check (10.4):** trees and hills at real vantages, the count at lairs, heroes missed because they were
indoors or away, recon scouts attacked at the vantage (a guard from the yard must be 0), and the war rate against the
replay's 55 to 70%.

## 14. The owner's answers (2026-11-25)

The answers to the first version's three questions (section 12 as committed in 9cb6637), verbatim:

1. On counting only the soldiers the scout saw: "they can assume that what they saw is not the enemy mainforce, also
   when the tech phase arrives, there will also be items that should facilitate like drones or binoculars".
2. On a second scout for watching: "ok".
3. On the Hollow keeping its 300-block sense: "monster lairs can automatically gather energy and spend energy. Its
   energy can be spent on extra buildings nearby, more monsters or increasing detection range" (as quoted in
   `docs/design/lair_energy.md` section 0, the design written alongside this update).

What they changed:

| answer | change | sections |
|---|---|---|
| 1 | The count stays the estimate and becomes a **floor**. The council plans against the count plus a reserve: the larger of half again the count (`RESERVE_SHARE` 0.5) and the soldiers of that faction its people saw away from that base in the last half day and did not see fall, plus the enemy heroes seen in that time that the watch missed, under the soldier backbone. The target is chosen and judged by that plan. A base seen empty gets no share, only the army seen away. The counter-attack's plan is the count and the strikers seen walking away, with no share. Lairs get no share for now. Sightings come from home, from scouts and from the watch, carried home like news, and never make an estimate (the review of section 15, item 2, marks the sightings as an addition beyond the answer, puts them to the owner in question 1 and builds them in R11 after the switch R5). The lines say what the plan rests on | 0 (items 4 and 6 to 10), 1, 2.1, 2.2, 3.4 (its last sentence only), 5.1 to 5.5, 6, 7, 8, 9, 10, 11 (R5, R6, R8, R10, R11), 12 |
| 1, tech | The spyglass is vanilla, so never behind a tech level; its effect is a deeper band (reach 96), not a shorter pillar; built after the live check if blind bands are common (R12). Binoculars, drones, scouting vehicles and the radio as rows of data (reach, vantage, coverage, share); ROADMAP Phase 6 and Phase 3 rows for them | 0 (item 9), 5.6, 9, 10.4, 11 (R7, R12), 12 |
| 2 | The second scout for watching is decided | 0 (item 10), 2.4, 9 |
| 3 | "Keeps its 300-block sense" replaced with a pointer to `lair_energy.md`; the Hollow still estimates no defence | 0 (item 10), 8 |

Corrections to the first version's replay, found while redoing it with the reserve (5.4): the first run's parties were
logged (the knowledge live check's launch table), and its 7.07 Grove launch sent 7, not 5 (no row changes); the 16
include the lost branch's one launch (4.77), which the first version said was left out; the logs hold one
counter-attack (5.59), not three (4.34 and 4.70 were launches at the interval); the first run's two lair raids had 8 and
12 monsters logged. The rate claim changes from 55 to 70% to 35 to 50% of today's launches. R7 no longer rebuilds the
download jar (the owner deferred it until heroes are playable). Section 13 is kept as written; its "55 to 70%" is the
first version's.

The new numbers come from throwaway scripts in the design session's scratchpad, not kept in the repository; every number
they gave is above: the replay with the reserve (`replay2.py`), the guard model's per-watch counts against each share
(`share.py`, 2040 watches), soldiers outside their walls in the three live timelines and the two heroes in two of them
(`away.py`, `heroes.py`),
pillar heights from 61 to 96 blocks (`far.py`) and a drone's coverage (`drone.py`), the last two on the review's ray
model of 3.1.

## 15. Critique of the update (2026-11-25)

An adversarial review of the update of section 14, the same day. It reran every script the update cites (`replay2.py`,
`share.py`, `away.py`, `heroes.py`, `far.py`, `drone.py`) and got the same numbers: 9, 8, 6, 2 and 1 launches of 16 for
shares of 0, 0.25, 0.5, 1 and 2; 1970 of 2040 guard watches counting all six and 70 counting five; soldiers outside
their walls box 2.0%, 5.2% and 1.5% of positions in the three timelines, with none out in 97.5%, 92.4% and 97.1% of
faction polls; Natsuho out in 83 of 140 polls of the first run and 78 of 264 of the verification, Hinae in 0 of 140 and
2 of 184; and the pillar and drone tables. (`replay2.py` gives the lair row a share of 4 where the design gives lairs
none; the row waits either way.) It read the code each new claim rests on and checked the logs. The decided rules stand:
the estimate is the count, the share is half again, a blind or stale report gives no plan, lairs and the counter-attack
take no share. What it changed:

1. **Inside the raid interval the target was chosen among every report (2.1, 5.4, 6, 10.1 item 5, 10.2 item 13, 10.3).**
   `FactionDirector.raids` picks one target by the least defence over every report and then tests it; with the 3 to 2
   limited to a faction that struck us, a weaker base of a bystander would be picked, fail the strike test and block a
   counter-attack the striker's base passes. Inside the interval the council now chooses only among the struck factions'
   settlements (none without a strike: the council then does nothing and writes no waiting line, so the live check's
   longest-gap figure is not blurred), with the pure filter in R1, a unit case,
   `aCounterAttackIsNotBlockedByAWeakerBystander` and two sabotages. (This gap was in 9cb6637 already.)
2. **The sightings are an addition, and the switch no longer waits on them (0, 5.5, 7, 10, 11, 12).** The owner's words
   were "they can assume that what they saw is not the enemy mainforce"; the share answers them. The seen-away term and
   the known heroes bring what members saw outside a focused report into the go or wait (only upward, only on top of a
   fresh good recon), against the owner's first rule ("Only estimate enemy defence when the scout or other related role
   makes a report of what he saw while focused on this particilar task") read strictly. They are kept, labelled as an
   addition, and put to the owner in question 1. R5 now plans with an empty ledger and R11 comes after it, carrying
   GameTests 14, 15, 17, the second half of 16 and unit 14; before, R5 depended on R11. The replay and a new check of
   the timelines (below) show the term changed none of the 16 launches.
3. **The fall hooks R11 needs did not exist as described (5.5, 8, 11).** `BaseWatch.enemyFell` returns at once for a
   `HeroEntity` and accepts only witnesses at home; `HeroManager`'s death path tells a hero's fall only to the killer's
   faction. The design said "`enemyFell`'s witness rule" for every fall, and "a witness away carries it home" while its
   own table gives sightings to scouts only. R11 now names the three hooks: `enemyFell` at home, a scout's carried fall,
   and a hero's fall filed for every hostile faction whose members saw it.
4. **Ids are UUIDs (0, 3.6, 4, 5.5, 7, 10.1, 11).** The watch accumulator is saved with the job, and
   `Report.recon.faces` and `FactionState.sightings` are saved; a runtime entity id changes when a chunk reloads, so a
   watch resumed after a save would count one soldier twice and a ledger would keep stale ids. Unit 6 adds a save and
   reload mid-watch, and the sabotage that keys the game side by the runtime id is caught by a new R4b GameTest (a watch
   saved and loaded midway counts a soldier once).
5. **The ten-soldier test could not be "rewritten on a recon of the same garrison" (7, 10.2 item 13).**
   `tenSoldiersAttackAGarrisonLikeTheirOwnWhereNineDo` asserts a party of 6; under the reserve 10 counted need 10. It
   becomes: a party of 6 launches against 6 counted (plan 9, two thirds 6) and waits against 7 (plan 11, two thirds 7),
   which also catches a reserve left out of the decision. Every council test that launches on a count is recalibrated.
6. **Facts corrected.** Section 14 called its answers verbatim, but answer 3 was a paraphrase: it now quotes the owner
   ("monster lairs can automatically gather energy and spend energy. Its energy can be spent on extra buildings nearby,
   more monsters or increasing detection range", from `lair_energy.md` 0), as does section 0. The logs hold three lair
   raids, all won without a loss, not two (5.5, 9, question 2). `FCGameTests` line 404 (`groveSaw.look`) went with the
   pacts in f0c837f; the looks left to rewrite are `MissingNpcGameTests` line 508 and the hero raid draft at
   `HeroGameTests` line 263 (7, R5). The urgent recon's walk is about 850 ticks for 170 blocks (5 ticks a block, as
   2.5's 1250 for 250), not 2000; the conclusion that survivors are home before the watch holds (5.5, 6). "Any member at
   home" files home sightings, but the alarm's `noticed` reads only NPCs and heroes, and the table's last row gives
   member players nothing yet: now "any member NPC or hero" (5.5).
7. **Name tags (0, 3.6).** "As a player tells soldiers apart by their name tags" is not what vanilla allows:
   `MobRenderer` shows a mob's custom name only when it is the crosshair's pick, a few blocks away, and NeoForge's
   `nametag_distance` caps any name tag at 64 blocks; the yard lies 39 to 94 blocks from the vantage (39 to 118 with a
   spyglass, whose band is 61 to 96). The rule (distinct soldiers over a minute) and its numbers stand; its reason is
   now a player keeping track of each soldier by where it walks and what it wears.
8. **Optics (0, 5.6, 9, 10.1, 11).** The owner named binoculars, so "the design pass gives them another job or drops
   them" became "what more they give is Phase 6's to set". The drone's 80 to 88% holds over the middle of the yard or 12
   blocks off it on an axis; over a grown base's corner quarter it is 68% until 48 up (`drone.py`). `SHARE_DRONE` and
   the other Phase 6 rows are placeholders: no task builds them, their unit case left 10.1 item 10, and they go into
   BALANCE.md only when built; `ReconOptic` is created by the first optic built. The spyglass is held in hand while
   watching, as a player must use one. On flat land the north side and the south of a grown base already need 21 at 72,
   so the deeper band helps only the gate sides and a start layout's south there. R12's "hill at 90" cannot fit a
   32-block test field: it is scaled with a transient sight, and a GameTest for the amethyst shards is added.
9. **Tasks (10.2, 11).** R5 is L, not M (the switch, every deletion, the old tests' rewrite and the council tests'
   recalibration in one task, since a deletion and the tests it breaks must land together). 10.2 now says which tests
   run a real scout and watch in `mobility_field` and which drive the council on the `platform` with a delivered recon,
   as `KnowledgeGameTests` does today, so the home area (about 6 blocks) leaves room for item 18's field.

**Checked and kept.** The replay's claim that no launcher had seen the target's soldiers away and alive: the timelines'
positions (nearness only, no line of sight, an upper bound) show, for the 6 launches that go, only three Stoneguard
soldiers at Grove's walls at day 6.77, dead by Grove's 7.07 launch and counted in its "losses" basis, so seen to fall;
of the waits, a Grove scout near Natsuho at day 4.01 before Grove's 4.08, which waits anyway. The verification's one
counter-attack and the corrected 7.07 party of 7 match the chat logs. Two thirds of C plus half of C, in whole soldiers,
is C for every C from 1 to 12; the counter-attack's 5, 6 and 8 and the 8, 9 and 12 with a share match
`Intel.threeToTwo`'s rounding. `LivingEntity.hasLineOfSight`'s 128 blocks and `BaseWatch.clear`'s (line 154) are as
cited. A floor for an empty yard was considered and left out: two thirds of a plan of 3 is 2, below every party. Equal
treatment, the player-like rules and the vanilla rule hold: no new rule is NPC-only, the spyglass stays vanilla and out
of any tech level, and nothing changes the hard defence the owner keeps. The scripts of this review (`sight_proxy.py`
and the rerun outputs) are in the design session's scratchpad, not kept in the repository; every number they gave is
above.

## 16. The owner's answers (2026-11-26)

The answers to section 12's three questions, as the round's lead relayed them:

1. On a reserve of half again the count, raised by what our people saw away: "ok".
2. On lairs without a reserve for now: "ok".
3. On the spyglass: "we can use the spyglass leaving potential for more advanced recon items made for this mod in the
   future that will require tech level, vanilla spyglass requires no tech level".

What they changed:

| answer | change | sections |
|---|---|---|
| 1 | The recommended plan stands: the share of half again (`Reserve.SHARE` 0.5) and the seen-away term with the known heroes, the designer's addition, kept and built (R11, 5.8) | 0 (item 8), 5.5, 5.7, 5.8, 9, 11 (R5, R11), 12 |
| 2 | Lairs keep no share (`Reserve.SHARE_LAIR` 0, built in R5); a lair share waits for the lair-energy design or for counts that run low live (10.4) | 5.5, 5.7, 9, 12 |
| 3 | R12 moved ahead of R6, R7 and the live check and was built at once (5.9): the instruments are rows of `ReconOptic` with a tech level each; the vanilla spyglass needs none, ever; the mod's own later instruments (binoculars, a drone, a vehicle) come as rows with their tech level (ROADMAP Phase 6, "Faction tech levels and research" and "Scouting vehicles") | 0 (item 9), 5.6, 5.9, 9, 10.4, 11 (R12), 12 |

The round that built R1 to R12 kept the owner's earlier rules as given: "Its fine to keep a hard defence" (no defence
tuning: the guards, walls and alarm are as they were) and the second scout for watching (the owner's "ok" of
2026-11-25, built in R4b).

### 16.1 The answers after the live check (2026-11-26, later the same day)

After the live check (section 18) the round's lead asked the owner four questions: (1) whether the woodcutter's
knock-back guard on its scaffold (section 17, finding 7) goes too; (2) whether a war council should assume every enemy
hero it knows of is home and defends the target, unless its people saw that hero fall; (3) whether a scout may build its
watch pillar standing in shallow water, as a player can (the live check's blind sides were mostly open water); (4)
whether a hero dying with its faction keeps its own last words (HANDOFF section 6, the faction's fall). The owner's
answers, verbatim: "1 remove / 2 yes / 3 yes / 4 yes / Also i couldnt confirm in your screenshot, but also add the
spyglass animation for npcs like the player do", and later the same day: "Also spyglass shouldnt be a passive increase
in vision, only when using it".

| item | answer | what the code does now | sections | tests |
|---|---|---|---|---|
| 1 | "remove" | No job resists a hit's knock-back (`Job.resistsKnockback` and the woodcutter's override are gone). A push that is not a knock-back (a Punch arrow's or a wind charge's `Entity.push`, an explosion's blast through NeoForge's `ExplosionKnockbackEvent`) also marks the NPC as reeling, so holding still over a column never takes its sideways speed away. A woodcutter knocked off its scaffold falls with vanilla fall damage, then takes the blocks left standing down and finishes the tree; its stray cleanup waits until it stands again, and short of blocks it first breaks the blocks it reaches from the ground, then fetches from the storehouse or digs, instead of giving them up for good | 3.8, 17 | GameTests `woodcutterKnockedOffItsScaffoldTakesItDownAndFinishesTheTree`, `aPushThatIsNotAKnockBackIsNotUndoneOnAPillar` |
| 2 | "yes" | A council assumes every enemy hero it knows of (seen with that faction in any recon or sighting, however long ago; the newest sighting decides its faction) is home and defends the target, unless its people saw it fall less than the standard revival time (`heroes.reviveSeconds`, 10 minutes) ago; the lines name it "NAME, known, assumed home". `Sightings.Known`, `Sightings.assumedHome`, `Reserve.plan(..., known, faction, revive)`; the faction's known heroes are saved (`knownHeroes`) and never aged out | 5.5, 5.8 | unit `SightingsTest` (4 new), `ReserveTest` (the fall, a watch hero seen to fall since, the newest faction, the lines); GameTests `aHeroSeenInAnEarlierReconIsAssumedHome`, `aHerosFallIsFiledByEveryFactionWhosePeopleSawIt` (rewritten: out until the revival time, in from it), `aHeroSeenAtOurWallsJoinsThePlan` (the new line), `aHeroAnOlderWatchSawIsAssumedHomeUntilSeenToFall` (task R5's `aHeroCountsOnlyInTheWatchThatSawHer`, whose rule the answer inverts), the save test; `KnowledgeIsolationTest` unchanged and passing |
| 3 | "yes" | A vantage column may stand in water up to 2 blocks deep (`ReconVantage.WADE_MAX`): the scout wades in, fills the water cells with its dirt as the pillar's first blocks (they count toward its 22 and the cap of 20) and takes every block back on the way down; deeper water stays no vantage | 3.8 | GameTests `ReconWaterGameTests` (3) |
| 4 | "yes" | No change: a hero dying with its faction keeps its own `fallen` line (its last words), as built in the faction's fall follow-up; it still mourns nobody of its faction's fall | HANDOFF 5 and 6 | `EliminationGameTests.elimAHeroDyingWithItsFactionMournsNobody` (as before) |
| 5 | the spyglass animation | The scout uses its spyglass as a player does (`startUsingItem`: vanilla's pose on every client, vanilla's sounds), raised for a second for each look of the climb and all through the watch, lowered when the watch ends, when hit and as it comes down, raised again if its use runs out; `FactionNpcRenderer` maps the use to `ArmPose.SPYGLASS` and draws the spyglass at the eye. Checked in the client: `docs/screenshots/recon/05_scout_spyglass_raised_front.png`, `06_scout_spyglass_raised_side.png`, `07_scout_and_player_spyglass.png` (beside a player holding one up), `08_scout_spyglass_over_the_yard.png` | 5.9 | GameTest `aScoutWithASpyglassWatchesFromBeyondTheEyesReach` (in use on the climb's looks and all the watch, lowered after) |
| 6 | the sight only in use | A look reaches past the eyes' 72 only through a spyglass raised to the eye at that moment (`ReconOptics.inUse`), never one carried or held lowered; planning may still choose a column out to 96 for a scout that carries one; the report's tag is the instrument in use at the samples that counted | 5.9 | GameTests `aLookReachesPastTheEyesOnlyWhileTheSpyglassIsInUse`, `aSpyglassFindsTheHillBeyondTheEyesReach` |

Every item's test failed on the code before it, and each item's rule was sabotaged in the tree and caught (the commits
list them). The items reach a live campaign in the next round's combined live check (HANDOFF section 6 says what to
look at).

## 17. The review of the build (2026-11-26): eight findings, and what the code does now

Two read-only reviews of R1 to R12 (one on the owner's rule and the knowledge rules, one on the scout in the world)
reported eight findings; two were the same fault. Each was checked against the code, given a test that failed first,
fixed, and its fix sabotaged. Where this section and the sections above differ, this section and the code are the
truth.

| # | finding | real? | what the code does now | tests |
|---|---|---|---|---|
| 1 | The council ranked its targets by the plan's heads in each target's own soldiers (`Reserve.score`), judged only the first and waited on it, while another target it could beat stood by (a recon of 2 soldiers in better gear than ours before one of 4 bare ones; heroes' fractional heads before a nearer plan that needs a soldier less). Inside the interval the same among the strikers' settlements | yes (older than R5, but every plan goes through it now) | `FactionDirector.raids` judges every candidate (`ReconRules.verdict` on each plan) and keeps the first by `Reserve.RANK`: one its party goes against now, then the fewest of our soldiers needed (`Reserve.needed`), then the weaker plan, then the nearest; the waiting line is the first's when none goes (5.4) | `ReserveTest.aTargetThePartyCanBeatComesBeforeOneItMustWaitOn`, `theTargetIsChosenByItsPlanNotByItsCount`; GameTest `theCouncilRaidsATargetItCanBeatWhileAnotherMustWait` |
| 2 | An order taken by a scout that lost its trip (its trip did not load, or a retraining away and back between two council passes rebuilt its job) never ended: the scout explored, its report never told the order, and the faction's ordinary order stayed full for good | yes | at home (the storehouse, or the station after it reports) a scout holding an order with no trip for it gives it back (`ReconOrders.release`: open again, as a retrained scout's, not a failure; an `FC_RECON order_end` line says REOPENED) and takes it again at once (`ScoutJob.nextOrder`) | GameTest `aScoutThatLostItsTripTakesItsOrderAgain` (retrained away and back, then a good recon) |
| 3 | Urgent recon orders were placed before the faction's first raid (`lastRaidAt` 0 made the window open from tick 9000), when no counter-attack can come of them: the first war's gate ends the interval too (history: the first war's gate went on 2026-12-10, `no_mercy.md` NM1) | yes | one rule for the window, `ReconRules.counterWindow` (inside the interval since our last raid, past its first quarter and past the first war's gate), read by `urgentDue` and by the council's own gate (`ReconRules.intervalOver` or the window, exactly the old pair of conditions); before the first raid the striker's base is watched by the window's ordinary order | `ReconTest.theCounterAttackWindowIsTheCouncilsGate` and the urgent test; GameTest `noUrgentReconBeforeTheFirstRaid` |
| 4, 8 | A scout given up as lost (its order ended LOST: one failure) that walked home later with a blind recon of the same trip counted a second failure, doubling the back-off for one attempt | yes (both reviews) | at the station a recon whose order has already ended (`ReconOrders.atStation` finds none: it lapsed as lost) is filed with `Report.reconAttemptCounted`; a blind one then adds the sides its trip tried and no failure (`Intel.mergeRecon(..., attemptCounted)`, `Intel.reconSides`), whenever its best look was; a good one replaces the file as ever | `ReconTest.aTripGivenUpAsLostThatComesHomeBlindCountsOnce`; GameTest `aScoutGivenUpAsLostCountsItsAttemptOnce` |
| 5 | `KnowledgeIsolationTest` let any `// truth:` line in the council through uncounted, scanned only the council methods it listed (not the helpers they call) and never scanned `EnemySightings` | yes (today's code was clean) | the council scan covers `lastAlarmAt`, `partySawRuins` (its `destroyed` guard now carries the mark), `heroNames` and `councilLine`, and counts the marked lines exactly (7: the party's roll on the spot twice, its won check, the operators' truth in `LAST_COUNCIL`, `forceRaid`'s two, `partySawRuins`' guard); a new scan of `EnemySightings` forbids the enemy truths and a record's truth and requires a seeing check (a line of sight, the alarm's noticed, a lookout at home, the roll call's witnesses) within six lines before each `file(` or `carry(` but in `load` | the test itself; sabotaged three ways (below) |
| 6 | After an errand home (food or a tool) from its pillar, or while walking round the base when done, a scout walked back out to the enemy base's corners before it reported: a round trip late, exposed, and with its expected return set again on leaving, liable to be reported missing alive | yes | `ScoutJob.beforeErrand` ends a trip that is done at the target (phase DONE, once on the ground): its corners dropped, home now (`goHome`), so after the errand it goes to the station and reports | GameTests `anErrandHomeFromThePillarEndsInTheReport`, `anErrandHomeOnTheWayRoundEndsInTheReport` |
| 7 | A recon scout on its pillar took no knock-back (`FactionNpc.knockback` returned on `onScaffold`), and holding still over its column (`Scaffold.holdStill`) undid any push: a player on the same 1 x 1 pillar is knocked off by a hit, sneaking or not | yes (an NPC-only protection, recorded as intended in 3.8) | knock-back is a job's choice (`Job.resistsKnockback`, no by default); the woodcutter on its scaffold keeps the old guard for now (an open question for the owner; removed since by the owner's answer, section 16: no job resists knock-back); while a knock-back plays out (`FactionNpc.reelingFromKnockback`: two ticks, then until it lands, at most three seconds) nothing holds the NPC still; off its column the scout's watch ends ("off its pillar") and it falls as a player would. Every ordinary hit carries vanilla's 0.4 knock-back, so a hit on a 12- to 20-block pillar now usually throws the scout off for 9 to 17 fall damage, often fatal; damage without a source (the GameTests' `generic`) has none | GameTest `aHitKnocksTheScoutOffItsPillar` (a zombie's hit: off the column, "off its pillar", fall damage, the blocks stay) |

**The GameTest world.** Running the new tests beside the old ones showed that the GameTest world (`run/world`) is kept
from one run to the next and that a run stopped in the middle of a test leaves that test's base in the campaign data:
`anOperatorsRaidSaysWhatItRestsOn` failed when `forceRaid`'s "first standing settlement" of the faction was another
run's. `GameTestBases` now removes every leftover test base (ids from 990100) before a run's first test base (twelve
were there). No campaign code changed for it.

**Sabotages.** Each broke the fixed rule in the tree, the named test failed, and the file was restored and compared
with its backup.

| # | the rule broken | caught by |
|---|---|---|
| 1 | the council ranks its targets by heads again (`Reserve.RANK` on `plan.heads()`) | GameTest `theCouncilRaidsATargetItCanBeatWhileAnotherMustWait` |
| 2 | the same, the pure rule | `ReserveTest.aTargetThePartyCanBeatComesBeforeOneItMustWaitOn` |
| 3 | a scout home with an order and no trip keeps it (`ReconOrders.release` gives nothing back) | GameTest `aScoutThatLostItsTripTakesItsOrderAgain` |
| 4 | the urgent order ignores the council's window (`now >= lastRaidAt + interval / 4`: open from tick 9000 before any raid) | GameTest `noUrgentReconBeforeTheFirstRaid` |
| 5 | the same, the pure rule | `ReconTest.anUrgentReconIsDueAfterAStrikeOnceTheFightIsOverAndOncePerQuarterInterval` |
| 6 | a late blind recon of a lost trip counts a second failure (the station never sets `reconAttemptCounted`) | GameTest `aScoutGivenUpAsLostCountsItsAttemptOnce` ("failures 2") |
| 7 | the merge ignores a counted attempt (`Intel.mergeRecon` always calls `reconFailed`) | `ReconTest.aTripGivenUpAsLostThatComesHomeBlindCountsOnce` |
| 8 | after an errand a scout done at the target keeps its corners (`homeWithTheReport` never fires) | GameTests `anErrandHomeFromThePillarEndsInTheReport` and `anErrandHomeOnTheWayRoundEndsInTheReport` ("home on its errand it is still out on its trip, bound for the target's corners: OUTBOUND DONE, 1 corners left"). Missed at first: the tests looked at the scout's state only once it had eaten, and it eats on its way, by when it could already have walked the short way to the corner (in the 32 x 32 field the corner lies near home) and turned home. They now look from the moment it is home on its errand, and both fail |
| 9 | holding still undoes a knock-back on the pillar (`Scaffold.holdStill` ignores `reelingFromKnockback`) | GameTest `aHitKnocksTheScoutOffItsPillar` ("0.00, 0.00 from the column") |
| 10 | every job on a scaffold resists knock-back again, the recon scout too (`Job.resistsKnockback` returns `onScaffold()`) | the same GameTest |
| 11 | a new engine read of the truth in the council, marked (`defencePower` of our own base, `// truth:`) | `KnowledgeIsolationTest.theWarCouncilJudgesAnEnemyOnlyByWhatItsPeopleSaw` (the exact count: 8 marked lines for 7). Its first run did not compile, which proves nothing; rerun with a line that compiles |
| 12 | a truth read moved into a helper the council calls (`defencePower` inside `councilLine`) | the same test (an enemy truth in a council helper, unmarked) |
| 13 | a sighting filed with no line of sight (`EnemySightings`' `hasLineOfSight` check dropped) | `KnowledgeIsolationTest.theSightingsLedgerHoldsOnlyWhatOurPeopleSaw` |


## 18. The live check (R8, 2026-11-26)

The campaign check of 10.4 on a dedicated server, with no operator command after the start: no recruits, no raids, no
planted spyglass. (The task named this section 16; 16 and 17 were taken by the owner's answers and the review, so it
is 18.) Where this section and the sections above differ, this section reports what the code did.

**Setup.** A new server folder (`/home/user/fcserver_recon`; the R6 headless run's folder was set aside), the mod jar
built from a clean export of commit 71c1e0c (so another workflow's uncommitted hero art stayed out of it), seed
20261107, `fc start 256`, Natsuho Komezaki given to the Ember Legion and Hinae Shirasuzu to Stoneguard, the generated
config equal to `docs/factionclash-common.toml`. `tools/days.sh` ran 8 sprints to day 8.08 (tick 193844);
`tools/rolltrack.py` polled every 8 s (163 polls) in a restart loop, beside a side tracker that read the dump file for
the copper, amethyst and spyglasses in each storehouse and every scout's hand; `tools/warcheck.py` read the record to
tick 193844. The server was stopped cleanly (`save-all flush`, `stop`). The analysis scripts (the order and trip table
from the `FC_RECON` lines, a world-copy reader for terrain and blocks) stayed in the round's scratchpad; every number
they gave is here. Screenshots were taken afterwards in a labelled continuation (`docs/screenshots/recon/`, below),
outside the measured window.

**The launches: every one rested on a focused recon.** Six launches, each on a usable recon (basis "recon"), none
without one. The plan beside the truth in the target's walls at the launch poll:

| day | launcher → target | recon (age at the plan) | plan: count + reserve, heroes | truth in the walls at the launch | party | outcome |
|---|---|---|---|---|---|---|
| 4.09 | Stoneguard → Hollow lair (272, -48) | day 4.02, ground, 40% (1081 ticks) | 6 monsters + 0 (lair) | 9 monsters on the lair's roll | 4 | won, 0 of 4 dead |
| 5.08 | Ember → Grove | day 4.56, pillar 11, 32% (11974 ticks: 26 inside the half day) | 5 + 3 (half again) | 9 soldiers: Grove hired 4 between the watch and the launch | 6 | 6 of 6 dead |
| 5.61 | Stoneguard → Ember | day 5.43, pillar 13, 32% (3431) | 3 + 2 | 3 soldiers and Natsuho | 6 | 6 of 6 dead; Natsuho fell once |
| 6.00 | Grove → Stoneguard | day 5.90, pillar 20, spyglass, 36% (2221) | 3 + 2 and Hinae | 3 soldiers and Hinae (its own raid party had died at Ember) | 8 | won, 0 dead: **Stoneguard eliminated at 6.117** |
| 6.40 | Tide → Stoneguard | day 6.28, pillar 18, 32% (2304) | an empty yard, nothing seen away | ruins | 8 | "found in ruins", 0 dead |
| 6.72 | Ember → Stoneguard | day 6.64, pillar 20, 32% (1629) | an empty yard | ruins | 8 | "found in ruins", 0 dead |

Every settlement launch's count equalled the soldiers in the box at its watch's end (the lair's 6 against 7); what
changed between the watch and the launch was the target (four recruits at Grove; Natsuho back from fishing 74 blocks
out, where she was at three of Ember's four watches: 4.21, 5.43 and 7.12). The seen-away term never raised a plan (0
launches); the sightings filed were 20 at home, 1 in the field and 4 by watches, 12 of them marked fallen. Both launches
on Stoneguard's ruins are 8's known case: the fall was unseen, so a recon of the ruins watched an empty yard and the
party found the ruins.

**The war rate.** 6 launches in 8.03 days: 2 by day 5.18 and 6 by day 7.25, against the knowledge campaigns' 6 by day
5.18 (the first) and 5 in 7.25 days (the second). The replay's 35 to 50% (5.4) did not hold as a count: 6 is 120% of the
second campaign's 5. By kind, 1 was a lair, 2 were Stoneguard's ruins and 3 struck standing settlements. Like for like
with the second campaign's 5 (1 lair and 4 settlements): 4 without the ruins (80%), or 3 settlements against 4 (75%);
either way above the predicted 35 to 50%. The first launch came at day 4.09 (the knowledge campaigns' at 3.1 and 3.9):
no faction had six soldiers at home before day 3.5, so no council placed an order before then. Of the three raids on
standing settlements one won (the emptied Stoneguard) and two lost every raider. No counter-attack: the one urgent order
(Ember on Stoneguard after Stoneguard's strike at 5.6 to 5.8) came at 6.38, when Ember had six soldiers at home again (1
to 5 from 5.73 to 6.30; a party needs six at home, most likely what held it back), and its recon (6.64) found the ruins;
Ember launched at its interval. Each faction's longest gap was its wait for its first launch: Tide 6.35 days (no party
61 polls, its plan larger than its party 29, a stale recon 22, never watched 8), Grove 5.96, Ember 5.04, Stoneguard
4.04.

**The orders and the trips.** 24 orders (1 urgent), all taken, a median 34 s from the order to a scout taking it
(longest 395 s); 18 ended DONE, 4 BLIND, 2 EMPTY_HANDED, 0 LOST, none dropped or reopened. From taking an order to its
end 0.12 to 0.30 day (one 0.87: Ember's council settled it only when it gave its lost raid up at 5.78, the launch plus
0.70 day, since no raider came home to tell the raid's end); from leaving home to the watch's end 0.08 to 0.16 day. 30
sides were tried: 18 watches, all good, all a full minute (`why` "done"), 32 to 40% of the yard (15 at 30-39%, 3 at
40%), from pillars of 11 (Grove's west side), 13 and 20 (Ember's east), 18 and 20 (Stoneguard's west) and from the
ground at a lair; 12 sides given up (6 "no good look", 6 "no vantage"). The recon against the truth in the box at the
last sample: 14 of 16 settlement recons exact, one 1 under (5 of 6), one 6 over (8 faces counted while Stoneguard's raid
party left during the watch; 2 left in the box), mean -0.31; lairs 6 of 7 monsters in the box and 0 of 0. Hinae was seen
in all seven watches of Stoneguard she was home for, Natsuho in the one of four she was home for. No scout was hurt on a
pillar (no attack by a guard of the yard, none by a passer-by), no hold, no pillar block left; no scout was lost on a
recon. Five scouts died on exploring trips (Stoneguard's Kael Grey, Grove's Ines Oakes and Elsa Pike, Ember's Tamsin
Vale and Tamsin Pike), each reported missing, then presumed dead, each truly dead; four were replaced at once
("follow-up for missing scout"; Grove, with Ulric Oakes at home, hired none for Elsa Pike), and Grove hired a second
scout for an order nobody took ("a scout to watch the Ember Legion settlement", day 4.86).

**Blind recons, and why.** 6 of 24 orders came home blind or with nothing on every side tried (25%, over 10.4's one in
five): 4 of the 6 lair orders and 2 of the 18 settlement orders (11%). The causes, from the `FC_RECON` lines and the
world copy at day 8 (the terrain then, not at the trip; trees cut since are not counted):

| order | sides | cause |
|---|---|---|
| Tide on the lair at 272, -48 (3.55) | north: no good look from the ground; west: no vantage | a hill over the sight line (ground 2 blocks above it); the west band is open water |
| Ember on the lair at 208, 240 (4.60, 7.86) | east: no good look from the ground; north, south, west: no vantage | a hill (the ground just at the line); the other bands are mostly water |
| Ember on the same lair (6.38) | none tried | the scout never got there: "cornered by a zombie" on the way, home empty-handed |
| Grove on Ember (4.58) | east and west: no good look, best 0 points **at height 0** | **no dirt**: the scout set out with none and could not climb a block (below) |
| Grove on Ember (5.37) | north and south: no good look, climbed to the cap of 20, best 6 points at 16 | north: the walls and buildings over the line to the middle (the design's "needs 21 at 72"); south: leaves 6 blocks over the line |

Every "no vantage" side in the run (Stoneguard's east band twice, the lairs' bands) was mostly water, in boxes drawn
roughly over each band on the side's axis: 300 of 300 top blocks of Stoneguard's east band, 242 to 247 of 247 in three
lair bands and 204 of 247 in the fourth (with 25 sand and 15 grass). Hills blinded only lair ground looks; trees one
side, once.

**The dirtless trip (a fault, reported, not fixed here).** Grove recruited Ulric Oakes at 4.861 as "a scout to watch the
Ember Legion settlement"; he took the order at tick 116090 and set out 19 ticks later (116109) with 4 items and no dirt.
`ScoutJob.prepareRecon` found no dirt in the storehouse (Grove's 11 were gone by 4.67), so it dug: one `DirtDig.Search`
round a point 12 blocks outside the walls toward the target (493, 151, west of Grove), which found no patch, and `dig`
ended at the first empty search and sent him out with what he had. On both sides his climb stopped at height 0
(`PillarClimb` stops with no blocks), the trip came home blind, the order counted a failure and both gate sides were
filed as tried, so the next trip (5.37) took the north and south sides, blind at the cap; Grove had no usable recon of
Ember from its first order (4.58) to 7.19. On his next trip, toward Stoneguard (north-west), he took the order at 120145
and set out 1167 ticks later (121312) with 22 items: 18 more, with the storehouse's dirt at 0, so most likely dug (no
poll caught a digging status). The most likely cause: the seed toward Ember sits in Grove's own woodland (its tree
plot's origin is 496, 64, 144; on day 8 its 64 planted saplings span x 479 to 577, z 95 to 189), where the dig rules
keep 3 blocks round every planted sapling and stump, 1 round every grove-lattice point of the belt, the road strip and 2
round any wood; the column rules alone pass 280 columns there on day 8, so the woodland's reservations did the vetoing.
Not fully confirmed (day 8's world, not 4.86's). Two things for the owner and the next task: section 3.8 says the scout
"stops after 2 searches without ground", but the code stops after the first empty one (a second search round another
point, or a seed outside the faction's own belt, may have found ground, as the north-west one did); and whether a side
the scout could not climb at all should count as tried and as a failure is a rule question, not a silent fix. No code
was changed: a GameTest for it would need a home area larger than `mobility_field` (the search reaches 24 blocks from
its seed), onto the flat world outside the template. **Fixed since** by the recon follow-up (2026-11-26, section 3.8,
"Dirt" and "A trip that cannot climb for want of dirt"): the dig's second search goes over the whole home area, and a
trip that cannot climb for want of dirt gives its order back with no side tried and no failure counted. Both are
checked by GameTests inside `mobility_field` after all (a home area of 15 round the field's middle, the first search
held off by a sapling plot; 10.2 item 19), not yet in a campaign.

**The spyglass (R12).** All four factions smelted copper ingots by day 0.74 to 0.96; only Grove found amethyst: its
first shards and its first spyglass appeared in its storehouse at the same poll, day 3.65. Its scout
carried it on every trip from 4.86: 8 sides, 4 good watches through it (sight 96), all from columns the eyes' scouts
also used (Stoneguard's west foot at 339, 63, 15; Ember's east at 429, 72, 176). It found no column or hill the 72-block
look could not: the good sides all had a column at the standoff (61), and the blind ones were water (no column within
96 either), the cap, or no dirt. Blind with it: 2 of Grove's 6 orders (both on Ember, for those two reasons); with the
eyes: 4 of 18, all lairs (a lair is watched with the eyes whatever the scout carries).

**Regressions.** Recruitment: 94 recruits (Ember 32, Grove 28, Stoneguard 17, Tide 17), losses replaced. Tick time per
day: 5.00, 5.12, 5.70, 6.69, 7.39, 7.75, 7.27, 7.69 ms (R6's headless run: 5.11 to 9.21; the knowledge campaigns 5.8 to
8.8): below R6's on each day but the last (+0.36). Stuck recoveries: 19 per NPC on average at day 8.18 (the second
knowledge campaign: 14 at 7.27); the most, 542, a Grove miner whose branch tunnel at y=15 met an underground lake (2271
water blocks and bubble columns in the box round it; "Walking to the tunnel face" from day 1.94 to 4.08, then free by
itself): a mining matter, not reconnaissance. Woodcutters worked from their scaffolds ("Felling the oak from its
scaffold"), the four felled 123 to 330 trees, none stood frozen. The server log holds no error or exception. Two of
warcheck's flags were left uninvestigated (most likely the sparse polls, about 1000 ticks apart in a sprint): 8
cave-survey lines with the explorer neither home nor bound for the station at the polls round them, and one far miner's
expected return moved by 0.003 day while it was away. Stoneguard's fall (6.117): all 27 of its roster died, three of its
NPCs lay loaded and dead until 6.35 (HANDOFF section 6, the fall's item 8), Hinae was freed.

**What the check says.** The owner's rule held in a real war: every launch rested on a scout's focused watch, the
counts matched the yard (14 of 16 exactly), and no blind or stale report let a council launch; no watcher was
attacked on its pillar. What decided the raids was what changed after the watch (recruits, a hero back home), not the
count. The war was not quieter than before: 6 launches against the second knowledge campaign's 5, though 2 of them
struck ruins. Blind orders were mostly coastal lairs (water bands, a hill at ground level); settlements were blind
twice, once through the dirt fault above. The spyglass made no difference here.

**Screenshots** (`docs/screenshots/recon/`, taken after the measured run with the Xvfb viewer, the game frozen with
`tick freeze` while Grove's scout Ulric Oakes watched Ember's yard from pillar 13 with his spyglass, at 429, 72, 176):
`01_scout_on_pillar_side.png` (the scout on his dirt pillar above the trees, Ember's walls on the left),
`02_pillar_and_ember_yard.png` (the pillar in front of Ember's walls and yard), `03_over_the_scouts_shoulder.png`
(Ember's yard over the walls from the pillar top: what the watch sees), `04_scout_with_spyglass.png` (the scout on the
pillar's top block, the spyglass in hand).
