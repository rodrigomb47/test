package com.factionclash.logic.campaign;

import com.factionclash.logic.campaign.LairPolicy.Action;
import com.factionclash.logic.campaign.LairPolicy.Decision;
import com.factionclash.logic.campaign.LairRules.Kind;
import com.factionclash.logic.campaign.LairRules.Quadrant;
import com.factionclash.logic.campaign.LairView.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Hollow's choice ({@code docs/design/lair_energy.md} 4.3; 7.1, items 6 and 12): one test per rule with the inputs
 * that make it the first to apply, the reserve, the threat, and "can't act, can't pay".
 */
class LairPolicyTest {
    private static final String NE = LairView.nestName(Quadrant.NE), SE = LairView.nestName(Quadrant.SE);

    /** A lair of 3 zombies and 2 skeletons (cap 5) on a spawn tick, nothing else set: an old save's values otherwise. */
    private static LairView.Builder lair() {
        return LairView.builder().monsters(3, 2).cap(5).spawnTick(true);
    }

    private static Building spireUnfinished() {
        return new Building(LairView.SPIRE, 54, 20, 34, false, true);
    }

    private static Building spireDone() {
        return new Building(LairView.SPIRE, 54, 54, 0, true, false);
    }

    private static Building spireBroken() {
        return new Building(LairView.SPIRE, 54, 51, 3, true, true);
    }

    private static Building nestDone(String name) {
        return new Building(name, 53, 53, 0, true, false);
    }

    private static Building nestBroken(String name) {
        return new Building(name, 53, 50, 3, true, true);
    }

    private static Building nestHalf(String name) {
        return new Building(name, 53, 26, 27, false, true);
    }

    private static Building site(Quadrant q) {
        return Building.unbegun(LairView.nestName(q), 53);
    }

    private static void is(Action action, int rule, String reason, Decision d) {
        assertEquals(action, d.action(), d.toString());
        assertEquals(rule, d.rule(), d.toString());
        assertEquals(reason, d.reason(), d.toString());
    }

    // ------------------------------------------------------------------ one test per rule

    @Test
    void rule1AThreatenedLairUnderItsCapBuysADefender() {
        Decision d = LairPolicy.decide(lair().cap(9).threatened(true).energy(20).sensed(true).spire(spireDone()).nestSite(site(Quadrant.NE)).build());
        is(Action.SPAWN, 1, "defend", d);
        assertEquals(Kind.ZOMBIE, d.kind(), "3 : 2 buys a zombie");
        assertNull(d.building());
    }

    @Test
    void rule2ALairUnderFourRebuildsItsGarrisonFirst() {
        Decision d = LairPolicy.decide(lair().monsters(2, 1).energy(16).spire(spireUnfinished()).build());
        is(Action.SPAWN, 2, "rebuild the garrison", d);
        assertEquals(Kind.SKELETON, d.kind(), "2 : 1 buys a skeleton");
        // it cannot pay: it waits, and the seeking spire below it does not grow
        is(Action.WAIT, 2, "rebuild the garrison", LairPolicy.decide(lair().monsters(2, 1).energy(15).spire(spireUnfinished()).build()));
        // never past the cap: a lair whose cap is 3 does not buy a fourth
        is(Action.GROW, 4, "seek", LairPolicy.decide(lair().monsters(2, 1).cap(3).energy(16).spire(spireUnfinished()).build()));
    }

    @Test
    void rule3ACompleteBuildingThatLostBlocksIsRepairedBeforeANewNest() {
        Decision d = LairPolicy.decide(lair().sensed(true).energy(40).spire(spireDone()).nest(nestBroken(NE)).nestSite(site(Quadrant.SE)).build());
        is(Action.GROW, 3, "repair", d);
        assertEquals(NE, d.building().name());
        // and before the monsters: repair comes before muster
        is(Action.GROW, 3, "repair", LairPolicy.decide(lair().cap(9).sensed(true).energy(40).spire(spireDone()).nest(nestBroken(NE)).build()));
    }

    @Test
    void rule3RepairsTheSpireFirstWhileNothingIsSensedElseTheNests() {
        Decision blind = LairPolicy.decide(lair().energy(40).spire(spireBroken()).nest(nestBroken(NE)).build());
        is(Action.GROW, 3, "repair", blind);
        assertEquals(LairView.SPIRE, blind.building().name());
        Decision seeing = LairPolicy.decide(lair().sensed(true).energy(40).spire(spireBroken()).nest(nestBroken(NE)).build());
        is(Action.GROW, 3, "repair", seeing);
        assertEquals(NE, seeing.building().name());
    }

    @Test
    void rule4ABlindLairGrowsItsSpireBeforeAnythingElseAndSpendsToZero() {
        Decision d = LairPolicy.decide(lair().cap(9).energy(2).spire(spireUnfinished()).nestSite(site(Quadrant.NE)).build());
        is(Action.GROW, 4, "seek", d);
        assertEquals(LairView.SPIRE, d.building().name());
        is(Action.WAIT, 4, "seek", LairPolicy.decide(lair().cap(9).energy(1).spire(spireUnfinished()).build()));
        // under its cap with energy for a monster, it still seeks first
        is(Action.GROW, 4, "seek", LairPolicy.decide(lair().cap(9).energy(100).spire(spireUnfinished()).build()));
    }

    @Test
    void rule5ALairThatSensesASettlementMustersToItsCap() {
        Decision d = LairPolicy.decide(lair().cap(9).sensed(true).energy(12).spire(spireUnfinished()).nestSite(site(Quadrant.NE)).build());
        is(Action.SPAWN, 5, "muster", d);
        assertEquals(Kind.ZOMBIE, d.kind());
        // a spawn it cannot pay waits, and no nest takes the energy the monster is waiting for
        is(Action.WAIT, 5, "muster", LairPolicy.decide(lair().cap(9).sensed(true).energy(11).nestSite(site(Quadrant.NE)).build()));
        // a period that is not a spawn tick waits too, energy or not
        is(Action.WAIT, 5, "muster", LairPolicy.decide(lair().cap(9).sensed(true).energy(100).spawnTick(false).nestSite(site(Quadrant.NE)).build()));
    }

    @Test
    void rule6ALairAtItsCapGrowsANestTheBegunOneFirst() {
        Decision d = LairPolicy.decide(lair().sensed(true).energy(18).spire(spireUnfinished()).nestSite(site(Quadrant.SE)).build());
        is(Action.GROW, 6, "brood", d);
        assertEquals(SE, d.building().name(), "a new nest at the quadrant's site");
        Decision begun = LairPolicy.decide(lair().sensed(true).energy(18).nest(nestHalf(NE)).nestSite(site(Quadrant.SE)).build());
        is(Action.GROW, 6, "brood", begun);
        assertEquals(NE, begun.building().name(), "the begun nest before a new one");
        // the begun nest cannot grow this period (someone stands in its next cell): the lair grows its other nest
        Building blocked = new Building(NE, 53, 26, 27, false, false);
        Decision other = LairPolicy.decide(lair().sensed(true).energy(18).nest(blocked).nestSite(site(Quadrant.SE)).build());
        assertEquals(SE, other.building().name());
        // two nests begun: no third, whatever site there is
        is(Action.GROW, 7, "watch farther", LairPolicy.decide(lair().sensed(true).energy(18).spire(spireUnfinished())
                .nest(nestDone(NE)).nest(nestDone(SE)).nestSite(site(Quadrant.SW)).build()));
    }

    @Test
    void rule7ALairWithItsNestsGrownGrowsItsSpireHigher() {
        Decision d = LairPolicy.decide(lair().sensed(true).energy(18).spire(spireUnfinished()).nest(nestDone(NE)).nest(nestDone(SE)).build());
        is(Action.GROW, 7, "watch farther", d);
        assertEquals(LairView.SPIRE, d.building().name());
        // with no nest site anywhere, too
        is(Action.GROW, 7, "watch farther", LairPolicy.decide(lair().sensed(true).energy(18).spire(spireUnfinished()).build()));
    }

    @Test
    void rule8OtherwiseTheLairSaves() {
        Decision d = LairPolicy.decide(lair().sensed(true).energy(300).spire(spireDone()).nest(nestDone(NE)).nest(nestDone(SE)).build());
        is(Action.SAVE, 8, "save", d);
        assertNull(d.building());
        assertNull(d.kind());
        is(Action.SAVE, 8, "save", LairPolicy.decide(lair().sensed(true).energy(300).spire(spireDone()).build()));
        // a spire grown whole while still blind (every settlement beyond 256): it saves too, at its cap
        is(Action.SAVE, 8, "save", LairPolicy.decide(lair().energy(300).spire(spireDone()).nest(nestDone(NE)).nest(nestDone(SE)).build()));
    }

    // ------------------------------------------------------------------ the reserve

    @Test
    void growthKeepsSixteenInReserveOnceASettlementIsSensed() {
        // rule 3
        is(Action.WAIT, 3, "repair", LairPolicy.decide(lair().sensed(true).energy(17).spire(spireDone()).nest(nestBroken(NE)).build()));
        is(Action.GROW, 3, "repair", LairPolicy.decide(lair().sensed(true).energy(18).spire(spireDone()).nest(nestBroken(NE)).build()));
        is(Action.GROW, 3, "repair", LairPolicy.decide(lair().energy(17).spire(spireBroken()).build()));
        // rule 6
        is(Action.WAIT, 6, "brood", LairPolicy.decide(lair().sensed(true).energy(17).spire(spireDone()).nestSite(site(Quadrant.NE)).build()));
        is(Action.GROW, 6, "brood", LairPolicy.decide(lair().sensed(true).energy(18).spire(spireDone()).nestSite(site(Quadrant.NE)).build()));
        is(Action.GROW, 6, "brood", LairPolicy.decide(lair().energy(17).spire(spireDone()).nestSite(site(Quadrant.NE)).build()),
                "a spire grown whole and still nothing sensed: no reserve");
        // rule 7
        is(Action.WAIT, 7, "watch farther", LairPolicy.decide(lair().sensed(true).energy(17).spire(spireUnfinished()).build()));
        is(Action.GROW, 7, "watch farther", LairPolicy.decide(lair().sensed(true).energy(18).spire(spireUnfinished()).build()));
        // rule 4, the spire while nothing is sensed, keeps nothing back
        is(Action.GROW, 4, "seek", LairPolicy.decide(lair().energy(17).spire(spireUnfinished()).build()));
    }

    private static void is(Action action, int rule, String reason, Decision d, String why) {
        assertEquals(action, d.action(), why + ": " + d);
        assertEquals(rule, d.rule(), why + ": " + d);
        assertEquals(reason, d.reason(), why + ": " + d);
    }

    // ------------------------------------------------------------------ the threat

    @Test
    void aThreatUnderTheCapStopsAllGrowthButTheSeekingSpire() {
        // it cannot pay a skeleton yet: nothing grows, not the nest it could afford, not the repair
        LairView.Builder seeing = lair().monsters(4, 2).cap(9).threatened(true).sensed(true).energy(15).spire(spireUnfinished())
                .nest(nestBroken(NE)).nestSite(site(Quadrant.SE));
        Decision waits = LairPolicy.decide(seeing.build());
        is(Action.WAIT, 1, "defend", waits);
        assertEquals(Kind.SKELETON, waits.kind(), "4 : 2 buys a skeleton (16)");
        // blind with its spire whole, a block costs it only 2: it still grows nothing but the seeking spire
        is(Action.WAIT, 1, "defend", LairPolicy.decide(lair().cap(9).threatened(true).energy(10).spire(spireBroken()).build()),
                "10 would pay the spire's repair, not a zombie");
        is(Action.WAIT, 1, "defend", LairPolicy.decide(lair().cap(9).threatened(true).energy(10).spire(spireDone()).nestSite(site(Quadrant.NE)).build()),
                "10 would pay a nest block, not a zombie");
        is(Action.GROW, 3, "repair", LairPolicy.decide(lair().monsters(4, 2).cap(9).sensed(true).energy(18).spire(spireUnfinished())
                .nest(nestBroken(NE)).nestSite(site(Quadrant.SE)).build()), "unthreatened, the same lair repairs");
        // between spawn ticks it waits too, whatever it holds
        is(Action.WAIT, 1, "defend", LairPolicy.decide(seeing.energy(100).spawnTick(false).build()));
        // blind, it still grows its spire while it waits: a threat never blinds a lair
        Decision blind = LairPolicy.decide(lair().cap(9).threatened(true).energy(5).spire(spireUnfinished()).nestSite(site(Quadrant.NE)).build());
        is(Action.GROW, 4, "seek", blind);
        // and with too little for a block as well, it waits for the defender
        is(Action.WAIT, 1, "defend", LairPolicy.decide(lair().cap(9).threatened(true).energy(1).spire(spireUnfinished()).build()));
    }

    @Test
    void aThreatAtTheCapChangesNothing() {
        LairView.Builder full = lair().sensed(true).energy(30).spire(spireDone()).nestSite(site(Quadrant.NE));
        Decision quiet = LairPolicy.decide(full.build());
        Decision threatened = LairPolicy.decide(full.threatened(true).build());
        assertEquals(quiet, threatened);
        is(Action.GROW, 6, "brood", threatened);
    }

    // ------------------------------------------------------------------ can't act, can't pay

    @Test
    void aSpawnWithNoFreeSpawnCellOrInPeacefulGivesWay() {
        LairView.Builder base = lair().cap(9).sensed(true).energy(30).spire(spireDone()).nestSite(site(Quadrant.NE));
        is(Action.SPAWN, 5, "muster", LairPolicy.decide(base.build()));
        is(Action.GROW, 6, "brood", LairPolicy.decide(base.freeSpawnCell(false).build()), "a block on every spawn point");
        is(Action.GROW, 6, "brood", LairPolicy.decide(base.freeSpawnCell(true).peaceful(true).build()), "peaceful");
        // the same for the defenders and the garrison
        is(Action.GROW, 6, "brood", LairPolicy.decide(base.peaceful(false).freeSpawnCell(false).threatened(true).build()), "threatened, no cell");
        is(Action.GROW, 6, "brood", LairPolicy.decide(base.threatened(false).monsters(1, 1).build()), "a garrison of 2, no cell");
    }

    @Test
    void aBuildingWithNoCellItCanGrowGivesWay() {
        // the only missing cell of a finished nest has someone standing in it: the lair still spawns
        Building held = new Building(NE, 53, 52, 1, true, false);
        is(Action.SPAWN, 5, "muster", LairPolicy.decide(lair().cap(9).sensed(true).energy(30).spire(spireDone()).nest(held).build()));
        // the spire's next cells are all held while nothing is sensed: the lair musters instead of waiting on them
        Building heldSpire = new Building(LairView.SPIRE, 54, 20, 34, false, false);
        is(Action.SPAWN, 5, "muster", LairPolicy.decide(lair().cap(9).energy(30).spire(heldSpire).build()));
        // at the cap, with the spire held, it broods
        is(Action.GROW, 6, "brood", LairPolicy.decide(lair().energy(30).spire(heldSpire).nestSite(site(Quadrant.NE)).build()));
        // a new nest's site whose first cell cannot grow this period
        Building heldSite = new Building(NE, 53, 0, 53, false, false);
        is(Action.GROW, 7, "watch farther", LairPolicy.decide(lair().sensed(true).energy(30).spire(spireUnfinished()).nestSite(heldSite).build()));
    }

    @Test
    void aSpawnTheLairCannotAffordWaitsAndNothingBelowItRuns() {
        LairView.Builder poor = lair().monsters(3, 2).cap(9).sensed(true).energy(11).spire(spireUnfinished()).nestSite(site(Quadrant.NE));
        Decision d = LairPolicy.decide(poor.build());
        is(Action.WAIT, 5, "muster", d);
        assertEquals(Kind.ZOMBIE, d.kind(), "waiting for a zombie (12)");
        // 4 : 2 waits for a skeleton's 16: 15 waits, 16 buys it
        is(Action.WAIT, 5, "muster", LairPolicy.decide(poor.monsters(4, 2).energy(15).build()));
        Decision bought = LairPolicy.decide(poor.energy(16).build());
        is(Action.SPAWN, 5, "muster", bought);
        assertEquals(Kind.SKELETON, bought.kind());
    }

    @Test
    void aRepairTheLairCannotPayGivesWayToAMusterItCanPay() {
        // review finding 7: a player who breaks a spire block every period would otherwise keep the lair waiting on the
        // repair (18 with the reserve) for good, and it would never buy a monster
        LairView.Builder seeing = lair().cap(9).sensed(true).energy(17).spire(spireBroken());
        Decision d = LairPolicy.decide(seeing.build());
        is(Action.SPAWN, 5, "muster", d, "a spawn tick, a zombie (12) it can pay");
        assertEquals(Kind.ZOMBIE, d.kind());
        is(Action.SPAWN, 5, "muster", LairPolicy.decide(lair().cap(9).sensed(true).energy(17).spire(spireDone()).nest(nestBroken(NE)).build()),
                "a nest's repair the same");
        // a repair it can pay comes first, as before
        is(Action.GROW, 3, "repair", LairPolicy.decide(seeing.energy(18).build()));
        // no spawn it can pay or no spawn it can make: the repair waits, and nothing below it runs
        is(Action.WAIT, 3, "repair", LairPolicy.decide(seeing.energy(17).spawnTick(false).build()), "between spawn ticks");
        is(Action.WAIT, 3, "repair", LairPolicy.decide(seeing.spawnTick(true).energy(11).build()), "11: not even a zombie");
        is(Action.WAIT, 3, "repair", LairPolicy.decide(seeing.energy(17).freeSpawnCell(false).build()), "no free spawn cell");
        is(Action.WAIT, 3, "repair", LairPolicy.decide(seeing.freeSpawnCell(true).cap(5).build()), "at its cap");
    }

    // ------------------------------------------------------------------ 12. an old save's lair

    @Test
    void aLairWithNoneOfTheNewKeysHasNoEnergyNoBuildingsAndARangeOf96() {
        LairView v = LairView.builder().build();
        assertEquals(0, v.energy());
        assertFalse(v.spire().begun(), "no spire");
        assertEquals(0, v.spire().standing());
        assertTrue(v.nests().isEmpty(), "no nests");
        assertNull(v.nestSite());
        assertEquals(96, v.range());
        assertFalse(v.sensed());
        assertFalse(v.threatened());
        // it keeps its monsters, even above the new cap of 5, and buys none; it begins its spire as soon as it can pay a block
        LairView old = LairView.builder().monsters(5, 3).spawnTick(true).build();
        is(Action.WAIT, 4, "seek", LairPolicy.decide(old));
        is(Action.GROW, 4, "seek", LairPolicy.decide(LairView.builder().monsters(5, 3).spawnTick(true).energy(2).build()));
    }

    // ------------------------------------------------------------------ monsters away (design 3.3; task T4)

    @Test
    void monstersAwayCountTowardTheCapAndTheGarrisonButNotTheMix() {
        // 2 zombies and a skeleton in the level and 2 away (unloaded on a raid, not missed yet): the lair is full
        LairView full = lair().monsters(2, 1).away(2).sensed(true).energy(50).spire(spireDone()).nestSite(site(Quadrant.NE)).build();
        assertEquals(5, full.monsters());
        is(Action.GROW, 6, "brood", LairPolicy.decide(full));
        // with one away it musters (four is a garrison), and the kind comes from those it sees (2 : 1 asks for a skeleton)
        Decision one = LairPolicy.decide(lair().monsters(2, 1).away(1).sensed(true).energy(50).spire(spireDone()).build());
        is(Action.SPAWN, 5, "muster", one);
        assertEquals(Kind.SKELETON, one.kind());
        // a zombie in the level and two away are three: it rebuilds its garrison, with a skeleton (1 : 0)
        Decision three = LairPolicy.decide(lair().monsters(1, 0).away(2).energy(50).spire(spireUnfinished()).build());
        is(Action.SPAWN, 2, "rebuild the garrison", three);
        assertEquals(Kind.SKELETON, three.kind());
    }

    // ------------------------------------------------------------------ the operators' log line (design 4.5; task T6)

    @Test
    void theLogLineTellsTheReasonWhatItIsAboutAndTheEnergy() {
        Building half = new Building(NE, 53, 14, 39, false, true);
        Decision brood = LairPolicy.decide(lair().sensed(true).energy(42).spire(spireDone()).nest(half).build());
        is(Action.GROW, 6, "brood", brood);
        assertEquals("brood (nest NE 14/53, energy 42)", LairPolicy.describe(brood, 42));
        assertEquals("muster (a zombie, energy 30)",
                LairPolicy.describe(LairPolicy.decide(lair().cap(9).sensed(true).energy(30).spire(spireDone()).build()), 30));
        assertEquals("defend (waits for a skeleton, energy 4)", LairPolicy.describe(LairPolicy.decide(lair().monsters(4, 2).cap(9)
                .threatened(true).sensed(true).energy(4).spire(spireDone()).build()), 4));
        assertEquals("repair (waits for spire 51/54, energy 17)",
                LairPolicy.describe(LairPolicy.decide(lair().sensed(true).energy(17).spire(spireBroken()).build()), 17));
        assertEquals("seek (spire 20/54, energy 2)",
                LairPolicy.describe(LairPolicy.decide(lair().energy(2).spire(spireUnfinished()).build()), 2));
        assertEquals("save (energy 120)", LairPolicy.describe(LairPolicy.decide(lair().sensed(true).energy(120).spire(spireDone())
                .nest(nestDone(NE)).nest(nestDone(SE)).build()), 120));
        // a new nest at its site, before its first block: nothing stands yet
        assertEquals("brood (nest SE 0/53, energy 18)", LairPolicy.describe(LairPolicy.decide(lair().sensed(true).energy(18)
                .spire(spireDone()).nestSite(site(Quadrant.SE)).build()), 18));
    }

    @Test
    void theLogLineIsWrittenWhenTheReasonChangesAtMostOnceIn1200Ticks() {
        // the first choice since the server started is told
        assertTrue(LairPolicy.logDue("seek", null, 100, 0));
        // the same reason again: nothing, however long it lasts
        assertFalse(LairPolicy.logDue("seek", "seek", 50_000, 100));
        // a new reason within 1200 ticks of the last line waits; at 1200 it is told
        assertFalse(LairPolicy.logDue("muster", "seek", 1299, 100));
        assertTrue(LairPolicy.logDue("muster", "seek", 1300, 100));
        // a change that came and went inside the 1200 ticks is never told
        assertFalse(LairPolicy.logDue("seek", "seek", 1300, 100));
    }
}
