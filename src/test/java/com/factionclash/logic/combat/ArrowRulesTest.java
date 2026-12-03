package com.factionclash.logic.combat;

import com.factionclash.logic.combat.ArrowRules.Category;
import com.factionclash.logic.combat.ArrowRules.Kind;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ArrowRules} ({@code docs/design/arrows.md} 9.1; task T1): the take with its reserve, the quiver targets, the
 * restock trip with the stock last seen, the arrow classes and draw order (nothing that would help its target), the
 * blacksmith's crafts, the target that cannot stall the ranged hire, the trader's budget, the hire's 49, the sweep's
 * safety, one definition of a spare sidearm, the party's shares and tiers, the shortage line and the spent raider.
 */
class ArrowRulesTest {
    private static final int QUIVER = ArrowRules.DEFAULT_QUIVER_ARROWS, RAID = ArrowRules.DEFAULT_RAID_QUIVER_ARROWS,
            RESERVE = ArrowRules.DEFAULT_ARROW_RESERVE;

    @Test
    void takeTopsUpAndKeepsTheReserve() {
        assertEquals(46, ArrowRules.take(2, QUIVER, 100, 0), "at home it tops up to its quiver");
        assertEquals(10, ArrowRules.take(2, QUIVER, 10, 0), "at home it may take the stock to 0");
        assertEquals(64, ArrowRules.take(0, RAID, 128, RESERVE), "a raider takes a full stack when the stock allows");
        assertEquals(36, ArrowRules.take(0, RAID, 100, RESERVE), "a stock short of the need gives what is above the reserve");
        assertEquals(0, ArrowRules.take(0, RAID, 64, RESERVE), "nothing at the reserve");
        assertEquals(0, ArrowRules.take(0, RAID, 40, RESERVE), "nothing under the reserve, never a negative take");
        assertEquals(0, ArrowRules.take(QUIVER, QUIVER, 500, 0), "nothing when full");
        assertEquals(0, ArrowRules.take(60, QUIVER, 500, 0), "nothing above the target (the keep rule deposits the rest)");
    }

    @Test
    void quiverTargets() {
        assertEquals(48, ArrowRules.quiverTarget(false, false, QUIVER, RAID), "at home");
        assertEquals(64, ArrowRules.quiverTarget(true, false, QUIVER, RAID), "on a raid");
        assertEquals(1, ArrowRules.quiverTarget(false, true, QUIVER, RAID), "Infinity: one plain arrow");
        assertEquals(1, ArrowRules.quiverTarget(true, true, QUIVER, RAID), "Infinity on a raid too");
    }

    @Test
    void restockNowOnlyLowAtHomeOutOfAFightWithArrowsLastSeen() {
        assertTrue(ArrowRules.restockNow(15, QUIVER, true, false, 100), "below 16 at home with no target");
        assertFalse(ArrowRules.restockNow(16, QUIVER, true, false, 100), "16 is not low");
        assertFalse(ArrowRules.restockNow(5, QUIVER, true, true, 100), "not while fighting");
        assertFalse(ArrowRules.restockNow(5, QUIVER, false, false, 100), "not away from home");
        assertFalse(ArrowRules.restockNow(5, QUIVER, true, false, 0), "not when the storehouse it last saw had none");
        assertTrue(ArrowRules.restockNow(5, QUIVER, true, false, -1), "unknown (not looked since its job started): one trip finds out");
        // a full quiver is never low, whatever its size
        assertFalse(ArrowRules.restockNow(8, 8, true, false, 100), "a full quiver of 8 (war.quiverArrows at its minimum)");
        assertTrue(ArrowRules.restockNow(7, 8, true, false, 100));
        assertFalse(ArrowRules.restockNow(1, 1, true, false, 100), "an Infinity bow's one plain arrow");
        assertTrue(ArrowRules.restockNow(0, 1, true, false, 100), "an Infinity bow with no plain arrow");
    }

    @Test
    void arrowKinds() {
        assertEquals(Kind.PLAIN, ArrowRules.kind(false, List.of()), "minecraft:arrow");
        assertEquals(Kind.PLAIN, ArrowRules.kind(false, List.of()), "a tipped arrow with no effect (water)");
        assertEquals(Kind.SPECIAL, ArrowRules.kind(true, List.of()), "spectral");
        assertEquals(Kind.SPECIAL, ArrowRules.kind(false, List.of(Category.HARMFUL)), "Slowness, Poison, Weakness, Harming");
        assertEquals(Kind.SPECIAL, ArrowRules.kind(false, List.of(Category.NEUTRAL)), "Glowing");
        assertEquals(Kind.NEVER, ArrowRules.kind(false, List.of(Category.BENEFICIAL)), "Healing");
        assertEquals(Kind.NEVER, ArrowRules.kind(false, List.of(Category.BENEFICIAL, Category.HARMFUL)), "Strength + Poison");
        assertEquals(Kind.NEVER, ArrowRules.kind(false, Set.of(Category.HARMFUL, Category.BENEFICIAL)),
                "Turtle Master: its Resistance helps the target");
        // the draw order: special before plain, never a NEVER arrow
        assertTrue(ArrowRules.drawOrder(Kind.SPECIAL, false, false, false) < ArrowRules.drawOrder(Kind.PLAIN, false, false, false));
        assertEquals(ArrowRules.NOT_SHOT, ArrowRules.drawOrder(Kind.NEVER, false, false, false));
        assertEquals(ArrowRules.NOT_SHOT, ArrowRules.drawOrder(Kind.NEVER, false, false, true));
        assertFalse(ArrowRules.usable(Kind.NEVER, false, false));
    }

    /** One arrow in a backpack, as the game would describe it: its class and whether it carries Harming or only Poison. */
    private record Arrow(String name, Kind kind, boolean harming, boolean poisonOnly) {
    }

    private static final Arrow PLAIN = new Arrow("plain", Kind.PLAIN, false, false),
            HARMING = new Arrow("harming", Kind.SPECIAL, true, false),
            POISON = new Arrow("poison", Kind.SPECIAL, false, true),
            SLOWNESS = new Arrow("slowness", Kind.SPECIAL, false, false),
            HEALING = new Arrow("healing", Kind.NEVER, false, false);

    /** The arrow an archer draws from these at a target, as {@code Quiver.draw} will: the lowest draw order, or none. */
    private static String draw(boolean undead, Arrow... backpack) {
        Arrow best = null;
        int bestOrder = Integer.MAX_VALUE;
        for (Arrow a : backpack) {
            int o = ArrowRules.drawOrder(a.kind(), a.harming(), a.poisonOnly(), undead);
            if (o != ArrowRules.NOT_SHOT && o < bestOrder) {
                best = a;
                bestOrder = o;
            }
        }
        return best == null ? "none" : best.name();
    }

    @Test
    void nothingIsShotThatWouldHelpItsTarget() {
        assertFalse(ArrowRules.usable(Kind.SPECIAL, true, true), "Harming heals the undead");
        assertTrue(ArrowRules.usable(Kind.SPECIAL, true, false), "and hurts the living");
        assertTrue(ArrowRules.usable(Kind.PLAIN, false, true));
        assertEquals("harming", draw(false, PLAIN, HARMING), "at an enemy soldier the Harming arrows go first");
        assertEquals("plain", draw(true, PLAIN, HARMING), "at a zombie the plain ones");
        assertEquals("none", draw(true, HARMING), "only Harming left at a zombie: nothing it can shoot");
        assertEquals("none", draw(false, HEALING), "a Healing arrow is never shot");
        assertEquals("none", draw(true, HEALING, HARMING));
        assertEquals("plain", draw(true, POISON, PLAIN), "the undead ignore Poison: plain first");
        assertEquals("poison", draw(true, POISON), "but a Poison arrow is still shot when it is all there is");
        assertEquals("poison", draw(false, PLAIN, POISON), "at the living Poison is special and goes first");
        assertEquals("slowness", draw(true, PLAIN, POISON, SLOWNESS), "Slowness works on the undead");
    }

    @Test
    void arrowCraftsLimitedByEachInput() {
        assertEquals(4, ArrowRules.arrowCrafts(10, 26, 99, 99, 99), "16 short: 4 crafts");
        assertEquals(2, ArrowRules.arrowCrafts(10, 15, 99, 99, 99), "5 short rounds up to 2 crafts");
        assertEquals(16, ArrowRules.arrowCrafts(0, 256, 99, 99, 99), "at most 16 crafts (64 arrows) a plan");
        assertEquals(3, ArrowRules.arrowCrafts(0, 256, 3, 99, 99), "flint");
        assertEquals(2, ArrowRules.arrowCrafts(0, 256, 99, 2, 99), "feathers");
        assertEquals(1, ArrowRules.arrowCrafts(0, 256, 99, 99, 1), "sticks");
        assertEquals(0, ArrowRules.arrowCrafts(256, 256, 99, 99, 99), "none at the target");
        assertEquals(0, ArrowRules.arrowCrafts(300, 256, 99, 99, 99), "none above it");
        assertEquals(0, ArrowRules.arrowCrafts(0, 256, 0, 99, 99), "none without flint");
    }

    @Test
    void aFlintSessionDigsTheFlintTheFeathersNeed() {
        assertEquals(4, ArrowRules.flintSession(0, 256, 6, 5, 1), "feathers 5 and flint 1: 4 flint wanted, 6 gravel");
        assertEquals(2, ArrowRules.flintSession(0, 256, 2, 5, 1), "only 2 gravel stored");
        assertEquals(16, ArrowRules.flintSession(0, 256, 64, 40, 0), "at most 16 gravel a session");
        assertEquals(0, ArrowRules.flintSession(0, 256, 64, 4, 4), "as much flint as feathers: none");
        assertEquals(0, ArrowRules.flintSession(0, 256, 64, 2, 9), "more flint than feathers: none");
        assertEquals(0, ArrowRules.flintSession(0, 256, 0, 9, 0), "no gravel: none");
        assertEquals(0, ArrowRules.flintSession(256, 256, 64, 9, 0), "none at the target");
        assertEquals(3, ArrowRules.flintSession(255, 256, 64, 3, 0), "one arrow short: still up to the feathers");
    }

    @Test
    void theTargetNeverStallsTheRangedHire() {
        assertEquals(5, ArrowRules.rangedCap(0.4, 12), "40% of a 12-soldier garrison");
        assertEquals(12, ArrowRules.rangedCap(1.0, 12));
        assertEquals(0, ArrowRules.rangedCap(0.0, 12));
        assertEquals(256, ArrowRules.effectiveTarget(256, 5, 48), "the default target is above 5 quivers of 48 (240)");
        assertEquals(321, ArrowRules.effectiveTarget(256, 5, 64), "quivers of 64: 5 x 64 + 1");
        assertEquals(241, ArrowRules.effectiveTarget(0, 5, 48), "a target of 0 still keeps a full garrison's quivers");
        // with a ranged place free and a storehouse too short for the hire, the base's arrows are always under the target
        for (int quiver = ArrowRules.MIN_QUIVER_ARROWS; quiver <= ArrowRules.MAX_QUIVER_ARROWS; quiver++) {
            for (int cap = 1; cap <= 12; cap++) {
                for (int target : new int[]{0, 100, 256, 1000, ArrowRules.MAX_ARROW_TARGET}) {
                    int quiversAtHome = (cap - 1) * quiver;
                    int storeShortOfTheHire = quiver + ArrowRules.RECRUIT_BILL - 1;
                    assertFalse(ArrowRules.rangedHireOk(storeShortOfTheHire, quiver));
                    assertTrue(quiversAtHome + storeShortOfTheHire < ArrowRules.effectiveTarget(target, cap, quiver),
                            "quiver " + quiver + ", cap " + cap + ", target " + target + ": the blacksmith fletches");
                }
            }
        }
    }

    @Test
    void tradeBudgetUpToTheTarget() {
        assertEquals(32, ArrowRules.tradeBudget(224, 256, ArrowRules.TRADE_BUY_MAX));
        assertEquals(128, ArrowRules.tradeBudget(0, 256, ArrowRules.TRADE_BUY_MAX), "capped at 128 a trip");
        assertEquals(0, ArrowRules.tradeBudget(256, 256, ArrowRules.TRADE_BUY_MAX), "none at the target");
        assertEquals(0, ArrowRules.tradeBudget(400, 256, ArrowRules.TRADE_BUY_MAX), "none above it");
    }

    @Test
    void aRangedHireNeedsAQuiverAfterItsBill() {
        assertTrue(ArrowRules.rangedHireOk(49, QUIVER), "48 + the 1 arrow it pays");
        assertFalse(ArrowRules.rangedHireOk(48, QUIVER), "the recruit would start at 47");
        assertTrue(ArrowRules.rangedHireOk(65, 64));
        assertFalse(ArrowRules.rangedHireOk(64, 64));
    }

    @Test
    void sweepSafe() {
        double none = Double.POSITIVE_INFINITY;
        // each negative flips one input from this all-safe case, so no other condition can hide a broken rule
        assertTrue(ArrowRules.sweepSafe(100, none, false, false, false), "shot 100 ticks ago, no enemy in sight, by day");
        assertFalse(ArrowRules.sweepSafe(100, 23.9, false, false, false), "an enemy in sight within 24");
        assertTrue(ArrowRules.sweepSafe(100, 24, false, false, false), "one in sight at 24 is let go (Pursuit.WATCH)");
        assertFalse(ArrowRules.sweepSafe(100, 0.5, false, false, false));
        assertFalse(ArrowRules.sweepSafe(100, none, true, false, false), "not while raiding");
        assertFalse(ArrowRules.sweepSafe(100, none, false, true, false), "not outside the walls at night");
        assertTrue(ArrowRules.sweepSafe(100, none, false, true, true), "inside them at night");
        assertTrue(ArrowRules.sweepSafe(1199, none, false, false, false), "the last tick of the window");
        assertFalse(ArrowRules.sweepSafe(1200, none, false, false, false), "past the 1200-tick window: the arrows are gone");
        assertFalse(ArrowRules.sweepSafe(-1, none, false, false, false), "a soldier that never fought does not sweep");
        assertTrue(ArrowRules.sweepSafe(0, none, false, false, false), "the shot this tick");
    }

    @Test
    void oneDefinitionOfASpareSidearm() {
        assertEquals(2, ArrowRules.spareSidearms(5, 3), "5 stored, 3 melee soldiers at home without one");
        assertEquals(0, ArrowRules.spareSidearms(2, 3), "none spare, never negative");
        assertFalse(ArrowRules.takesSidearm(3, 3));
        assertTrue(ArrowRules.takesSidearm(4, 3));
        // N archers without one and no spare: the blacksmith makes N, and the archers take all N
        for (int archers = 0; archers <= 6; archers++) {
            for (int meleeWithout = 0; meleeWithout <= 3; meleeWithout++) {
                int stored = meleeWithout; // every stored sword is owed to a melee soldier
                int made = ArrowRules.sidearmOrder(archers, ArrowRules.spareSidearms(stored, meleeWithout));
                assertEquals(archers, made, archers + " archers, " + meleeWithout + " melee without");
                stored += made;
                int taken = 0;
                while (taken < archers && ArrowRules.takesSidearm(stored, meleeWithout)) {
                    stored--;
                    taken++;
                }
                assertEquals(archers, taken, "every sidearm made for an archer is one an archer may take");
                assertEquals(0, ArrowRules.sidearmOrder(archers - taken, ArrowRules.spareSidearms(stored, meleeWithout)),
                        "and none is made again");
            }
        }
    }

    @Test
    void partySharesNeverCountTheSameArrowsTwice() {
        int stored = RESERVE + 36;
        assertArrayEquals(new int[]{36, 0}, ArrowRules.partyShares(new int[]{0, 0}, stored, RESERVE, RAID),
                "two archers and 36 above the reserve: the first gets 36, the second none");
        assertArrayEquals(new int[]{0, 24, 12}, ArrowRules.partyShares(new int[]{-1, 40, 0}, stored, RESERVE, RAID),
                "a melee pick gets none; an archer with 40 needs 24 of its 64");
        assertArrayEquals(new int[]{0, 0}, ArrowRules.partyShares(new int[]{0, 0}, 50, RESERVE, RAID), "a stock under the reserve");
        assertArrayEquals(new int[]{0, 64}, ArrowRules.partyShares(new int[]{70, 0}, 1000, RESERVE, RAID),
                "one already above a raid quiver takes nothing, never a negative share");
        int[] carried = {0, 10, -1, 63, 0, 5};
        int[] shares = ArrowRules.partyShares(carried, RESERVE + 100, RESERVE, RAID);
        int sum = 0;
        for (int i = 0; i < shares.length; i++) {
            assertTrue(shares[i] >= 0 && (carried[i] < 0 ? shares[i] == 0 : carried[i] + shares[i] <= RAID));
            sum += shares[i];
        }
        assertEquals(100, sum, "the shares add up to the stock above the reserve");
    }

    @Test
    void effectiveTierInTheParty() {
        int bow = 1, ironSword = 2, none = -1;
        assertTrue(ArrowRules.armedForParty(10, 6), "16 with its share");
        assertFalse(ArrowRules.armedForParty(10, 5));
        assertEquals(bow, ArrowRules.effectiveTier(10, 6, bow, ironSword), "armed: its bow (tier 1)");
        assertEquals(ironSword, ArrowRules.effectiveTier(10, 5, bow, ironSword), "short of 16: its sidearm");
        assertEquals(none, ArrowRules.effectiveTier(0, 0, bow, none), "neither: nothing (power counts it as fists, 0)");
        assertEquals(ironSword, ArrowRules.effectiveTier(64, 0, none, ironSword), "no bow at all: its sidearm");
    }

    @Test
    void eachPickTakesUpToItsOwnRaidQuiver() {
        int stored = RESERVE + 36;
        assertArrayEquals(ArrowRules.partyShares(new int[]{0, -1, 0}, stored, RESERVE, RAID),
                ArrowRules.partyShares(new int[]{0, -1, 0}, new int[]{RAID, 0, RAID}, stored, RESERVE),
                "with every quiver at 64 the per-pick form gives the same shares");
        assertArrayEquals(new int[]{1, 35}, ArrowRules.partyShares(new int[]{0, 0}, new int[]{1, RAID}, stored, RESERVE),
                "an Infinity bow's pick takes its 1 plain arrow, the next archer the rest");
        assertArrayEquals(new int[]{0, 36}, ArrowRules.partyShares(new int[]{5, 0}, new int[]{0, RAID}, stored, RESERVE),
                "a pick with no quiver (not ranged) gets none whatever it carries");
        assertTrue(ArrowRules.armedForParty(1, 0, 1), "an Infinity bow's single plain arrow is never short");
        assertFalse(ArrowRules.armedForParty(0, 0, 1));
        assertTrue(ArrowRules.armedForParty(10, 6, RAID) && !ArrowRules.armedForParty(10, 5, RAID), "16 with a raid quiver");
        assertEquals(1, ArrowRules.effectiveTier(1, 0, 1, 1, 2), "Infinity with its arrow: its bow");
        assertEquals(2, ArrowRules.effectiveTier(0, 0, 1, 1, 2), "Infinity without one: its sidearm");
    }

    @Test
    void shortageLineWithHysteresis() {
        assertTrue(ArrowRules.shortage(false, 127), "on below 128");
        assertFalse(ArrowRules.shortage(false, 128));
        assertTrue(ArrowRules.shortage(true, 191), "stays on until 192");
        assertFalse(ArrowRules.shortage(true, 192));
        assertFalse(ArrowRules.shortage(false, 150), "between the lines it stays as it was");
        assertTrue(ArrowRules.shortage(true, 150));
    }

    @Test
    void aRunToTheStorehouseMidFight() {
        double none = Double.POSITIVE_INFINITY;
        assertTrue(ArrowRules.resupplyRun(false, 0, 48, 20, true, 100, none), "dry, close, at home, the stock seen, no enemy near");
        assertTrue(ArrowRules.resupplyRun(false, 0, 48, 20, true, -1, none), "the stock not seen since its job started: one run finds out");
        assertTrue(ArrowRules.resupplyRun(false, 0, 48, ArrowRules.RESUPPLY_RANGE, true, 100, ArrowRules.RESUPPLY_CLEAR + 0.01),
                "the range and the clearance are both 'within'");
        assertFalse(ArrowRules.resupplyRun(true, 0, 48, 20, true, 100, none), "it can still shoot its target");
        assertFalse(ArrowRules.resupplyRun(false, 48, 48, 20, true, 100, none),
                "a full quiver of arrows it cannot shoot at this target: the storehouse would give it none it can");
        assertFalse(ArrowRules.resupplyRun(false, 0, 48, ArrowRules.RESUPPLY_RANGE + 0.01, true, 100, none), "the stand too far");
        assertFalse(ArrowRules.resupplyRun(false, 0, 48, 20, false, 100, none), "out of its home area");
        assertFalse(ArrowRules.resupplyRun(false, 0, 48, 20, true, 0, none), "the storehouse was empty when it last looked");
        assertFalse(ArrowRules.resupplyRun(false, 0, 48, 20, true, 100, ArrowRules.RESUPPLY_CLEAR),
                "an enemy within 4 blocks: it would be cut down turning its back");
        assertFalse(ArrowRules.resupplyRun(false, 0, 0, 20, true, 100, none), "no quiver (a hero's kit arrow, a melee soldier)");
    }

    @Test
    void theShortageLineSaysWhatTheBaseCanDo() {
        assertEquals(List.of(), ArrowRules.shortageClauses(false, 9, 9, 9, false, true, true), "neither member: no clause");
        assertEquals(List.of("the blacksmith fletches"), ArrowRules.shortageClauses(true, 4, 4, 0, false, false, false),
                "feathers and flint");
        assertEquals(List.of("the blacksmith fletches"), ArrowRules.shortageClauses(true, 4, 0, 4, false, false, false),
                "feathers and gravel to dig flint from");
        assertEquals(List.of("the blacksmith has no feathers and no flint or gravel to fletch with"),
                ArrowRules.shortageClauses(true, 0, 0, 0, false, false, false), "a blacksmith with nothing to fletch with");
        assertEquals(List.of("the blacksmith has no feathers to fletch with"), ArrowRules.shortageClauses(true, 0, 4, 4, false, false, false),
                "flint and gravel, no feathers");
        assertEquals(List.of("the blacksmith has no flint or gravel to fletch with"),
                ArrowRules.shortageClauses(true, 4, 0, 0, false, false, false), "feathers only");
        assertEquals(List.of("the trader knows no village to buy from"), ArrowRules.shortageClauses(false, 0, 0, 0, true, false, true),
                "no trading village known: what it has to pay with does not matter");
        assertEquals(List.of("the trader has nothing to pay with"), ArrowRules.shortageClauses(false, 0, 0, 0, true, true, false),
                "a village and nothing to pay with");
        assertEquals(List.of("the blacksmith fletches", "the trader buys"), ArrowRules.shortageClauses(true, 1, 1, 0, true, true, true),
                "both, the blacksmith first");
    }

    @Test
    void aSpentRaider() {
        assertTrue(ArrowRules.spent(true, true, false, false), "a ranged raider with no arrow and no sidearm");
        assertFalse(ArrowRules.spent(true, true, true, false), "an arrow left");
        assertFalse(ArrowRules.spent(true, true, false, true), "a sidearm");
        assertFalse(ArrowRules.spent(true, false, false, false), "at home it runs for the storehouse instead");
        assertFalse(ArrowRules.spent(false, true, false, false), "a melee raider is never spent for want of arrows");
    }

    @Test
    void theDefaultsAgreeWithTheDesign() {
        int rangedCap = ArrowRules.rangedCap(0.4, 12);
        assertEquals(2 * rangedCap * QUIVER + 32, ArrowRules.DEFAULT_STARTER_ARROWS,
                "512: two full refills of a full ranged garrison's quivers, plus 32");
        assertEquals(ArrowRules.DEFAULT_ARROW_TARGET,
                ArrowRules.effectiveTarget(ArrowRules.DEFAULT_ARROW_TARGET, rangedCap, QUIVER), "the default target stands");
        assertTrue(ArrowRules.DEFAULT_ARROW_TARGET <= ArrowRules.DEFAULT_STARTER_ARROWS / 2,
                "no arrow is crafted until half the starting stock is shot");
        assertTrue(ArrowRules.SHORTAGE_BELOW < ArrowRules.SHORTAGE_RECOVERED
                && ArrowRules.SHORTAGE_RECOVERED < ArrowRules.DEFAULT_ARROW_TARGET);
        assertEquals(8 * 16, ArrowRules.TRADE_BUY_MAX, "8 emeralds of a novice fletcher's 16 arrows");
        assertEquals(64, ArrowRules.ARROW_ORDER_MAX * ArrowRules.ARROWS_PER_CRAFT, "64 arrows a plan");
    }
}
