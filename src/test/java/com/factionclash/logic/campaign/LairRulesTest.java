package com.factionclash.logic.campaign;

import com.factionclash.logic.campaign.LairRules.Credit;
import com.factionclash.logic.campaign.LairRules.Kind;
import com.factionclash.logic.campaign.LairRules.Origin;
import com.factionclash.logic.campaign.LairRules.Place;
import com.factionclash.logic.campaign.LairRules.Quadrant;
import com.factionclash.logic.campaign.LairRules.Side;
import com.factionclash.logic.campaign.LairRules.Site;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Hollow's energy, pure rules ({@code docs/design/lair_energy.md} 7.1, items 1 to 5 and 7 to 11; item 6 and 12 are
 * {@link LairPolicyTest}, item 10 {@link LairPlansTest}). The numbers are the design's, written out here so a changed
 * constant fails a test.
 */
class LairRulesTest {
    // ------------------------------------------------------------------ 1. gain

    @Test
    void aLairGathersOneByDayAndThreeAtNight() {
        assertFalse(LairRules.night(12_999), "dusk is 13000");
        assertTrue(LairRules.night(13_000));
        assertTrue(LairRules.night(22_999));
        assertFalse(LairRules.night(23_000), "dawn is 23000");
        assertTrue(LairRules.night(24_000 * 5 + 14_000), "any day");
        assertEquals(1, LairRules.gain(false));
        assertEquals(3, LairRules.gain(true));
        assertEquals(11, LairRules.pulse(10, 1_000));
        assertEquals(13, LairRules.pulse(10, 14_000));
        int e = 0;
        for (int i = 0; i < 10; i++) {
            e = LairRules.pulse(e, 1_000);
        }
        assertEquals(10, e, "ten pulses by day");
        for (int i = 0; i < 10; i++) {
            e = LairRules.pulse(e, 14_000);
        }
        assertEquals(40, e, "and ten at night give 30 more");
    }

    @Test
    void aDayGathers110WhateverHourThePulsesFallOn() {
        for (long offset : new long[] {0, 100, 200, 300}) {
            int e = 0;
            for (long d = offset; d < 24_000 + offset; d += 400) {
                e = LairRules.pulse(e, d);
            }
            assertEquals(110, e, "35 day pulses and 25 night pulses, from " + offset);
        }
    }

    @Test
    void energyIsHeldBetween0And300() {
        assertEquals(300, LairRules.add(299, 3));
        assertEquals(300, LairRules.pulse(300, 14_000), "gathering beyond the cap is lost");
        assertEquals(0, LairRules.add(5, -12));
        assertEquals(300, LairRules.add(Integer.MAX_VALUE, Integer.MAX_VALUE), "no overflow");
    }

    @Test
    void killEnergyIsAddedAndClamped() {
        assertEquals(10, LairRules.KILL_ENERGY);
        assertEquals(10, LairRules.add(0, LairRules.KILL_ENERGY));
        assertEquals(300, LairRules.add(295, LairRules.KILL_ENERGY));
    }

    @Test
    void aPersonsDeathFeedsTheLairOnItsGroundOrCarriedHomeByItsKiller() {
        assertEquals(Credit.AT_ONCE, LairRules.credit(true, false, true, false), "on the ground, whoever killed it");
        assertEquals(Credit.AT_ONCE, LairRules.credit(true, false, true, true), "a kill on the ground counts once, at once");
        assertEquals(Credit.CARRIED, LairRules.credit(true, false, false, true), "away: carried by the lair's monster that killed it");
        assertEquals(Credit.NONE, LairRules.credit(true, false, false, false), "away, killed by someone else");
        assertEquals(Credit.NONE, LairRules.credit(true, true, true, false), "a generic kill is no death in the world");
        assertEquals(Credit.NONE, LairRules.credit(true, true, false, true));
        assertEquals(Credit.NONE, LairRules.credit(false, false, true, true), "an animal, a wild monster or one of its own");
    }

    @Test
    void aPulseIsOnePeriodInFour() {
        assertTrue(LairRules.onPulse(0));
        assertFalse(LairRules.onPulse(100));
        assertFalse(LairRules.onPulse(300));
        assertTrue(LairRules.onPulse(400));
        assertTrue(LairRules.onPulse(48_000));
        assertFalse(LairRules.onPulse(48_100));
    }

    // ------------------------------------------------------------------ 2. range

    @Test
    void theRangeGrowsFiveAColumnBlockFrom96To256() {
        assertEquals(96, LairRules.range(96, 256, 0));
        assertEquals(136, LairRules.range(96, 256, 8));
        assertEquals(176, LairRules.range(96, 256, 16));
        assertEquals(256, LairRules.range(96, 256, 32));
        assertEquals(256, LairRules.range(96, 256, 40), "no more than the column holds");
        assertEquals(96, LairRules.range(96, 256, -3));
        assertEquals(96, LairRules.range(LairRules.DEFAULT_DETECT_BASE, LairRules.DEFAULT_DETECT_MAX, 0), "the defaults");
        assertEquals(256, LairRules.range(LairRules.DEFAULT_DETECT_BASE, LairRules.DEFAULT_DETECT_MAX, 32));
    }

    @Test
    void theRangeIsHeldAtTheMaxAndFollowsASmallerBase() {
        assertEquals(200, LairRules.range(96, 200, 32), "the clamp at lairDetectMax");
        assertEquals(200, LairRules.range(96, 200, 21), "96 + 105 is held at 200");
        assertEquals(191, LairRules.range(96, 200, 19));
        assertEquals(104, LairRules.range(64, 256, 8), "a smaller lairDetectBase");
        assertEquals(224, LairRules.range(64, 256, 32));
        assertEquals(64, LairRules.range(96, 64, 0), "the max caps the base too");
    }

    // ------------------------------------------------------------------ 3. cap

    @Test
    void theCapIsFivePlusFourPerWorkingNestHeldAtTwelve() {
        assertEquals(5, LairRules.cap(5, 12, 0));
        assertEquals(9, LairRules.cap(5, 12, 1));
        assertEquals(12, LairRules.cap(5, 12, 2), "13 is held at 12");
        assertEquals(12, LairRules.cap(5, 12, 3), "at most two nests");
        assertEquals(13, LairRules.cap(5, 20, 2), "a larger lairMaxCap");
        assertEquals(13, LairRules.cap(5, 20, 3), "still two nests at most");
        assertEquals(5, LairRules.cap(5, 12, -1));
    }

    @Test
    void aNestWorksFrom48Of53() {
        assertFalse(LairRules.nestWorks(47));
        assertTrue(LairRules.nestWorks(48));
        assertTrue(LairRules.nestWorks(53));
        assertFalse(LairRules.nestWorks(0));
    }

    // ------------------------------------------------------------------ 4. kind

    @Test
    void fromThreeZombiesAndTwoSkeletonsTheLairFillsToTheSevenToFiveMix() {
        int z = 3, s = 2;
        StringBuilder seq = new StringBuilder();
        while (z + s < 12) {
            Kind k = LairRules.nextKind(z, s);
            seq.append(k == Kind.ZOMBIE ? 'Z' : 'S');
            if (k == Kind.ZOMBIE) {
                z++;
            } else {
                s++;
            }
        }
        assertEquals("ZSZSZSZ", seq.toString());
        assertEquals(7, z);
        assertEquals(5, s);
    }

    @Test
    void fromNoneTheFirstFiveAreThreeZombiesAndTwoSkeletonsAndTiesGoToTheZombie() {
        int z = 0, s = 0;
        StringBuilder seq = new StringBuilder();
        while (z + s < 5) {
            Kind k = LairRules.nextKind(z, s);
            seq.append(k == Kind.ZOMBIE ? 'Z' : 'S');
            if (k == Kind.ZOMBIE) {
                z++;
            } else {
                s++;
            }
        }
        assertEquals("ZSZSZ", seq.toString(), "60/40 at five, as today");
        // from 3 : 2, a zombie (4 of 6) or a skeleton (3 of 6) would each stand 1/12 above its target: a tie
        assertEquals(Kind.ZOMBIE, LairRules.nextKind(3, 2), "a tie goes to the zombie");
        assertEquals(Kind.ZOMBIE, LairRules.nextKind(0, 0), "from none, a zombie first");
        assertEquals(Kind.SKELETON, LairRules.nextKind(7, 0), "a lair of zombies buys skeletons");
        assertEquals(Kind.ZOMBIE, LairRules.nextKind(0, 7), "a lair of skeletons buys zombies");
    }

    // ------------------------------------------------------------------ 5. costs

    @Test
    void theCostsOfTheTable() {
        assertEquals(12, LairRules.cost(Kind.ZOMBIE));
        assertEquals(16, LairRules.cost(Kind.SKELETON));
        assertEquals(2, LairRules.BLOCK_COST);
        assertEquals(108, LairPlans.cost(LairPlans.spire(null)), "the whole spire");
        boolean[][] twoHoles = new boolean[3][3];
        twoHoles[0][0] = true;
        twoHoles[2][1] = true;
        assertEquals(112, LairPlans.cost(LairPlans.spire(twoHoles)), "+2 per roof hole filled under it");
        assertEquals(106, LairPlans.cost(LairPlans.nest(Side.WEST, null)), "a whole nest");
        int[] roots = new int[25];
        roots[0] = 2;
        roots[24] = 1;
        assertEquals(112, LairPlans.cost(LairPlans.nest(Side.WEST, roots)), "+2 per root block under it");
        assertTrue(LairRules.affords(12, 12));
        assertFalse(LairRules.affords(11, 12), "a spawn the lair cannot afford is no spawn");
        assertEquals(2, LairRules.growthNeed(false), "nothing sensed: no reserve");
        assertEquals(18, LairRules.growthNeed(true), "a settlement sensed: the block and a skeleton's price kept back");
    }

    // ------------------------------------------------------------------ 7. the nearest settlement sensed

    @Test
    void theSenseIsHorizontalAndIncludesItsEdge() {
        List<Place> one = List.of(new Place(1, 100, 0, false));
        assertEquals(1, LairRules.nearestSensed(0, 0, 100, one).id(), "100 away at a range of 100");
        assertNull(LairRules.nearestSensed(0, 0, 99, one));
        assertNotNull(LairRules.nearestSensed(0, 0, 100, List.of(new Place(2, 60, 80, false))), "60, 80 is 100 away");
        assertNull(LairRules.nearestSensed(0, 0, 100, List.of(new Place(2, 61, 80, false))));
        assertNotNull(LairRules.nearestSensed(500, -300, 100, List.of(new Place(3, 400, -300, false))), "from the lair's centre");
    }

    @Test
    void lair5SensesTheTideAllianceAtColumnHeight8() {
        // section 3.4: lair 5's nearest settlement, the Tide Alliance, 132 blocks away, is sensed at h = 8 (136)
        List<Place> tide = List.of(new Place(1, 272 + 132, -48, false));
        assertNull(LairRules.nearestSensed(272, -48, LairRules.range(96, 256, 7), tide), "131 < 132");
        assertNotNull(LairRules.nearestSensed(272, -48, LairRules.range(96, 256, 8), tide), "136");
    }

    @Test
    void theNearestStandingSettlementWithinRange() {
        List<Place> all = List.of(new Place(1, 150, 0, false), new Place(2, 0, 120, false), new Place(3, -90, 0, true),
                new Place(4, 0, -300, false));
        assertEquals(2, LairRules.nearestSensed(0, 0, 256, all).id(), "the nearest of several, the fallen one skipped");
        assertEquals(2, LairRules.nearestSensed(0, 0, 120, all).id());
        assertNull(LairRules.nearestSensed(0, 0, 119, all), "none beyond range; the fallen one at 90 never counts");
        assertNull(LairRules.nearestSensed(0, 0, 256, List.of()));
        assertEquals(5, LairRules.nearestSensed(0, 0, 256, List.of(new Place(5, 100, 0, false), new Place(6, 0, 100, false))).id(),
                "a tie: the first listed");
    }

    // ------------------------------------------------------------------ 8. the raid party

    @Test
    void aPartyIsHalfTheMonstersAndAtLeastTwo() {
        assertEquals(2, LairRules.partySize(4));
        assertEquals(2, LairRules.partySize(5));
        assertEquals(3, LairRules.partySize(6));
        assertEquals(3, LairRules.partySize(7));
        assertEquals(6, LairRules.partySize(12));
        assertEquals(2, LairRules.partySize(3));
        assertEquals(1, LairRules.partySize(1), "never more than there are");
        assertEquals(0, LairRules.partySize(0));
    }

    @Test
    void aPartyIsTakenInTurnByKindSoTheHomeMixHolds() {
        assertEquals(List.of(Kind.ZOMBIE, Kind.SKELETON, Kind.ZOMBIE, Kind.SKELETON, Kind.ZOMBIE, Kind.SKELETON),
                LairRules.party(7, 5), "a full lair sends 3 and 3 and keeps 4 : 3");
        assertEquals(List.of(Kind.ZOMBIE, Kind.SKELETON), LairRules.party(3, 2), "keeps 2 : 1, not 1 : 2");
        assertEquals(List.of(Kind.ZOMBIE, Kind.ZOMBIE), LairRules.party(4, 0));
        assertEquals(List.of(Kind.SKELETON, Kind.SKELETON, Kind.SKELETON), LairRules.party(0, 6));
        for (int z = 0; z <= 12; z++) {
            for (int s = 0; z + s <= 12; s++) {
                int total = z + s;
                if (total < 4) {
                    continue;
                }
                List<Kind> party = LairRules.party(z, s);
                assertEquals(Math.max(2, total / 2), party.size());
                int homeZ = z - (int) party.stream().filter(k -> k == Kind.ZOMBIE).count();
                int homeS = s - (int) party.stream().filter(k -> k == Kind.SKELETON).count();
                assertTrue(homeZ >= 0 && homeS >= 0);
                int home = homeZ + homeS;
                // the zombies left at home are within one of the launch mix's share of those left
                assertTrue(Math.abs(homeZ - (double) z * home / total) < 1.0,
                        z + " zombies and " + s + " skeletons left " + homeZ + " and " + homeS);
            }
        }
    }

    // ------------------------------------------------------------------ the threat (4.2; item 6's raider case)

    @Test
    void onlyAFightOnTheGroundWithAPersonThreatensTheLair() {
        assertTrue(LairRules.threatens(true, false, true, true));
        assertFalse(LairRules.threatens(true, true, true, true), "a raider (its raid not over) is no threat");
        assertFalse(LairRules.threatens(false, true, true, true), "a raider fighting at its target is no threat");
        assertFalse(LairRules.threatens(false, false, true, true), "a monster off the ground");
        assertFalse(LairRules.threatens(true, false, true, false), "a foe off the ground");
        assertFalse(LairRules.threatens(true, false, false, true), "a wild monster or an animal");
    }

    @Test
    void aThreatLasts600Ticks() {
        assertFalse(LairRules.threatened(5_000, 0), "an old save's 0: never");
        long at = LairRules.threatStamp(48_000);
        assertTrue(LairRules.threatened(48_000, at));
        assertTrue(LairRules.threatened(48_600, at));
        assertFalse(LairRules.threatened(48_601, at));
        assertFalse(LairRules.threatened(47_999, at), "a stamp from the future (a reset clock) is no threat");
        assertEquals(1, LairRules.threatStamp(0), "a threat on the first tick still counts");
        assertTrue(LairRules.threatened(300, LairRules.threatStamp(0)));
    }

    // ------------------------------------------------------------------ 9. quadrant geometry

    /** Every cell of every nest that may stand in {@code q} on the real ground. */
    private static Set<Long> nestCells(Quadrant q) {
        Set<Long> cells = new HashSet<>();
        for (Origin o : LairRules.origins(q, LairRules.QUADRANT_MIN, LairRules.GROUND)) {
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    cells.add(key(o.x() + i, o.z() + j));
                }
            }
        }
        return cells;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    @Test
    void thereAre34OriginsPerQuadrantEveryCellOnTheGroundAndOutsideTheAxes() {
        for (Quadrant q : Quadrant.values()) {
            List<Origin> origins = LairRules.origins(q, LairRules.QUADRANT_MIN, LairRules.GROUND);
            assertEquals(34, origins.size(), q.name());
            for (Origin o : origins) {
                for (int i = 0; i < 5; i++) {
                    for (int j = 0; j < 5; j++) {
                        int dx = o.x() + i, dz = o.z() + j;
                        assertTrue(Math.min(Math.abs(dx), Math.abs(dz)) >= 12, q + " " + o + ": " + dx + ", " + dz);
                        assertTrue(dx * dx + dz * dz <= 28 * 28, q + " " + o + ": " + dx + ", " + dz + " off the ground");
                        assertTrue(Math.abs(dx) <= 22 && Math.abs(dz) <= 22, "within 22 on either axis");
                        assertEquals(q, Quadrant.of(dx, dz), "in its own quadrant");
                    }
                }
            }
        }
        assertEquals(new Origin(12, 12), LairRules.origins(Quadrant.SE, 12, 28).get(0));
        assertTrue(LairRules.origins(Quadrant.SE, 12, 28).contains(new Origin(18, 12)), "(22, 16) is 27.2 out");
        assertFalse(LairRules.origins(Quadrant.SE, 12, 28).contains(new Origin(19, 12)), "(23, 16) is 28.0+ out");
        assertTrue(LairRules.quadrantCell(12, -12, 12, 28));
        assertFalse(LairRules.quadrantCell(11, -20, 12, 28), "inside the axis band");
        assertFalse(LairRules.quadrantCell(20, 20, 12, 28), "28.3 out: off the ground");
        assertTrue(LairRules.quadrantCell(19, 20, 12, 28), "27.6 out");
    }

    @Test
    void aGameTestsSmallerGroundHasItsOwnOrigins() {
        // the transient testGround of design 7.2 (9 and 19 in the 32 x 32 mobility_field)
        for (Quadrant q : Quadrant.values()) {
            assertEquals(1, LairRules.origins(q, 9, 19).size(), q.name());
        }
        assertEquals(new Origin(9, 9), LairRules.origins(Quadrant.SE, 9, 19).get(0));
        assertEquals(new Origin(-13, -13), LairRules.origins(Quadrant.NW, 9, 19).get(0));
    }

    /** Whether the segment from (ax, az) to (bx, bz) meets the closed square [x0, x0 + 1] x [z0, z0 + 1]. */
    private static boolean meets(double ax, double az, double bx, double bz, int x0, int z0) {
        double t0 = 0, t1 = 1;
        double[] p = {-(bx - ax), bx - ax, -(bz - az), bz - az};
        double[] q = {ax - x0, x0 + 1 - ax, az - z0, z0 + 1 - az};
        for (int k = 0; k < 4; k++) {
            if (p[k] == 0) {
                if (q[k] < 0) {
                    return false;
                }
            } else {
                double t = q[k] / p[k];
                if (p[k] < 0) {
                    t0 = Math.max(t0, t);
                } else {
                    t1 = Math.min(t1, t);
                }
                if (t0 > t1) {
                    return false;
                }
            }
        }
        return true;
    }

    @Test
    void noNestCellLiesOnASightLineAlongAGapAxis() {
        // every vantage on the four gap axes 24 to 64 out (the recon's 46 to 64 among them), every point of the
        // monsters' ground within 11 of that axis and 15 along it: no nest cell lies on the segment between their
        // blocks' middles (a cell is the unit square of its block)
        List<Set<Long>> quadrants = new ArrayList<>();
        for (Quadrant q : Quadrant.values()) {
            quadrants.add(nestCells(q));
        }
        int checked = 0;
        for (int d = 24; d <= 64; d++) {
            for (int[] v : new int[][] {{0, d}, {0, -d}, {d, 0}, {-d, 0}}) {
                boolean alongZ = v[0] == 0;
                for (int a = -11; a <= 11; a++) {
                    for (int b = -15; b <= 15; b++) {
                        int px = alongZ ? a : b, pz = alongZ ? b : a;
                        double ax = v[0] + 0.5, az = v[1] + 0.5, bx = px + 0.5, bz = pz + 0.5;
                        for (Set<Long> cells : quadrants) {
                            for (long c : cells) {
                                int cx = (int) (c >> 32), cz = (int) c;
                                checked++;
                                // a cell wholly beside the segment's box cannot meet it
                                if (cx > Math.max(ax, bx) || cx + 1 < Math.min(ax, bx) || cz > Math.max(az, bz) || cz + 1 < Math.min(az, bz)) {
                                    continue;
                                }
                                if (meets(ax, az, bx, bz, cx, cz)) {
                                    fail("vantage " + v[0] + ", " + v[1] + " to " + px + ", " + pz + " crosses nest cell " + cx + ", " + cz);
                                }
                            }
                        }
                    }
                }
            }
        }
        assertTrue(checked > 1_000_000, "checked " + checked);
    }

    @Test
    void theMouthFacesTheHall() {
        for (Quadrant q : Quadrant.values()) {
            for (Origin o : LairRules.origins(q, LairRules.QUADRANT_MIN, LairRules.GROUND)) {
                Side m = LairRules.mouth(q, o);
                // its outward direction points back toward the lair's centre
                assertTrue(m.dx * -o.midX() + m.dz * -o.midZ() > 0, q + " " + o + " opens " + m);
            }
        }
        assertEquals(Side.NORTH, LairRules.mouth(Quadrant.SE, new Origin(12, 16)), "the north side's middle (14, 16) is nearer than the west's (12, 18)");
        assertEquals(Side.WEST, LairRules.mouth(Quadrant.SE, new Origin(16, 12)));
        assertEquals(Side.WEST, LairRules.mouth(Quadrant.SE, new Origin(12, 12)), "a tie: the side facing along x");
        assertEquals(Side.EAST, LairRules.mouth(Quadrant.NW, new Origin(-16, -16)), "a tie in the north-west");
        assertEquals(Side.SOUTH, LairRules.mouth(Quadrant.NE, new Origin(12, -20)), "the south side faces the hall from the north-east");
        assertEquals(Side.WEST, LairRules.mouth(Quadrant.NE, new Origin(16, -16)));
    }

    // ------------------------------------------------------------------ 11. site score

    @Test
    void aSpreadOfTwoIsAcceptedAndThreeRefused() {
        assertTrue(LairRules.groundAccepted(new int[] {64, 65, 66, 64}, 64));
        assertFalse(LairRules.groundAccepted(new int[] {64, 65, 67, 64}, 64));
        assertEquals(2, LairRules.spread(new int[] {64, 65, 66}));
        assertEquals(3, LairRules.spread(new int[] {64, 67}));
        assertTrue(LairRules.groundAccepted(new int[] {70, 70}, 64), "6 above the hall's ground");
        assertFalse(LairRules.groundAccepted(new int[] {71, 71}, 64), "7 above");
        assertTrue(LairRules.groundAccepted(new int[] {58, 59}, 64), "6 below");
        assertFalse(LairRules.groundAccepted(new int[] {57, 58}, 64), "7 below");
        assertFalse(LairRules.groundAccepted(new int[0], 64));
    }

    @Test
    void theFloorIsOneAboveTheHighestGroundAndRootsFillUpToIt() {
        int[] grounds = {64, 65, 66};
        assertEquals(67, LairRules.nestFloor(grounds));
        assertEquals(2, LairRules.roots(64, 67));
        assertEquals(1, LairRules.roots(65, 67));
        assertEquals(0, LairRules.roots(66, 67));
    }

    @Test
    void theLeastSpreadWinsThenTheNearest() {
        Site flatFar = new Site(Quadrant.SE, new Origin(16, 16), 0);
        Site bumpyNear = new Site(Quadrant.SE, new Origin(12, 12), 1);
        Site flatNear = new Site(Quadrant.NE, new Origin(12, -16), 0);
        List<Site> sites = new ArrayList<>(List.of(bumpyNear, flatFar, flatNear));
        sites.sort(LairRules.SITE_ORDER);
        assertEquals(List.of(flatNear, flatFar, bumpyNear), sites);
    }

    @Test
    void theSettlementClearanceFollowsTheConfiguredRadii() {
        int clear = LairRules.clearance(64, 64, 64, 64);
        assertEquals(72, clear, "the defaults");
        assertFalse(LairRules.clearOf(72, 10, 0, 0, clear), "a cell 72 from a settlement's centre is refused");
        assertTrue(LairRules.clearOf(73, 10, 0, 0, clear), "73 is accepted");
        assertFalse(LairRules.clearOf(10, -72, 0, 0, clear), "Chebyshev, either axis");
        int wide = LairRules.clearance(100, 64, 64, 64);
        assertEquals(108, wide);
        assertFalse(LairRules.clearOf(300 + 108, 0, 300, 0, wide), "108 refused with mineSiteRadius 100");
        assertTrue(LairRules.clearOf(300 + 109, 0, 300, 0, wide), "109 accepted");
        assertEquals(264, LairRules.clearance(64, 64, 64, 256), "homeAreaRadius goes up to 256");
        assertEquals(136, LairRules.clearance(64, 128, 64, 64));
        assertEquals(136, LairRules.clearance(64, 64, 128, 64));
    }

    // ------------------------------------------------------------------ what a look sees (design 4.5, task T7)

    @Test
    void aLookTellsASpiresHeightToTheNearestFive() {
        assertEquals(0, LairRules.seenHeight(0), "no spire");
        assertEquals(0, LairRules.seenHeight(-3));
        assertEquals(1, LairRules.seenHeight(1), "the plinth alone, exactly");
        assertEquals(4, LairRules.seenHeight(4));
        assertEquals(5, LairRules.seenHeight(5));
        assertEquals(5, LairRules.seenHeight(7));
        assertEquals(10, LairRules.seenHeight(8), "halves up");
        assertEquals(10, LairRules.seenHeight(12));
        assertEquals(15, LairRules.seenHeight(13));
        assertEquals(20, LairRules.seenHeight(21));
        assertEquals(35, LairRules.seenHeight(34), "the whole spire, crown included");
    }

    @Test
    void aLookAddsTheBuildingsItSawToTheReport() {
        assertEquals("", LairRules.seenText(0, 0), "nothing seen: nothing added");
        assertEquals(", a spire about 20 high, 1 nest", LairRules.seenText(21, 1));
        assertEquals(", a spire about 3 high", LairRules.seenText(3, 0));
        assertEquals(", 2 nests", LairRules.seenText(0, 2));
        assertEquals(", a spire about 35 high, 2 nests", LairRules.seenText(34, 2));
    }
}
