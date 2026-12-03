package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignManager;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.campaign.LairRuntime;
import com.factionclash.campaign.LairSites;
import com.factionclash.config.FCConfig;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairPolicy;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairRules.Quadrant;
import com.factionclash.structure.LairBuildings;
import com.factionclash.structure.LairBuildings.Placed;
import com.factionclash.util.ChunkLoading;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Nests in the campaign ({@code docs/design/lair_energy.md} 3.2.2 to 3.2.4, 3.3 and 7.2, task T4): the lair finds a
 * nest's site one quadrant per period and grows the nest itself through its choice (GameTest 5), a nest working
 * at 48 blocks and not below (GameTest 6), the sites kept out of a settlement's clearance and a barren quadrant left
 * for a day (GameTest 8), and the lair's ground forced so a monster out of a nest ticks with no player near (GameTest
 * 15). The lair's step is called by the test with the period's {@code t}, as in {@link LairGameTests}; the nest tests
 * run in the 32 x 32 {@code mobility_field} with the quadrants brought onto it ({@link BaseState#testGround}).
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairNestGameTests {
    static final String FIELD = LairGrowthGameTests.FIELD;
    static final BlockPos CENTRE = LairGrowthGameTests.CENTRE;

    private LairNestGameTests() {
    }

    /**
     * The lair's step at {@code tick} (by day) with no base in the campaign but the lair, {@code keep} and a sensed town
     * ({@link LairGameTests#step}): another test's base may still be registered, and the site rules read every base's
     * plan, land and clearance; with nothing sensed the lair would grow its spire first (task T5).
     */
    static void step(GameTestBases.Handle t, long tick, BaseState... keep) {
        LairGameTests.step(t, tick, LairGameTests.DAY, true, keep);
    }

    /** The next period after {@code from} that is no pulse (and no spawn tick). */
    static long quietAfter(long from) {
        long q = from + LairRules.PERIOD;
        return LairRules.onPulse(q) ? q + LairRules.PERIOD : q;
    }

    /** The lair's monsters not in {@code known} (now added to it). */
    static List<Mob> fresh(GameTestBases.Handle t, Set<UUID> known) {
        List<Mob> out = new ArrayList<>();
        for (UUID u : List.copyOf(t.base.lairMobs)) {
            if (known.add(u) && t.helper.getLevel().getEntity(u) instanceof Mob m) {
                out.add(m);
            }
        }
        return out;
    }

    /** How many of the building's planned blocks stand. */
    static int standing(GameTestBases.Handle t, LairBuilding b) {
        return LairGrowth.survey(t.helper.getLevel(), t.data, t.base, b).standing();
    }

    /** The nest's spawn cell in the world. */
    static BlockPos spawnCell(LairBuilding nest) {
        int[] c = LairPlans.spawnCell();
        return nest.origin.offset(c[0], c[1], c[2]);
    }

    /**
     * Five held monsters of the lair in its hall (3 zombies, 2 skeletons), clear of the hall's cobwebs, skull, heart and
     * spawn point: a full lair at the base cap.
     */
    static void fiveMonsters(GameTestBases.Handle t) {
        LairGameTests.monster(t, EntityType.ZOMBIE, 14, 14);
        LairGameTests.monster(t, EntityType.ZOMBIE, 18, 14);
        LairGameTests.monster(t, EntityType.ZOMBIE, 14, 18);
        LairGameTests.monster(t, EntityType.SKELETON, 21, 13);
        LairGameTests.monster(t, EntityType.SKELETON, 13, 21);
    }

    // ------------------------------------------------------------------ GameTest 5

    /**
     * lair_energy.md 7.2 test 5: a full lair (5 monsters, cap 5) with 200 energy and the field's quadrants. Its first step
     * searches the north-east quadrant, finds the best site there (the field is flat: the nearest origin to the centre,
     * every cell on the field's floor) and begins the nest on it; each step after grows one block (2 energy each). The cap
     * reads 5 until 48 blocks stand, then 9; under the cap the lair stops growing and waits for its spawn tick, and the
     * next spawn comes out of the nest's inside (its spawn cell).
     */
    @GameTest(template = FIELD, timeoutTicks = 60, batch = "lair_nest", skyAccess = true)
    public static void aNestGrowsInAQuadrantAndRaisesTheCap(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 60);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = LairGrowthGameTests.GROUND.clone();
            lair.lastLairRaid = Long.MAX_VALUE / 4; // no raid in this test
            fiveMonsters(t);
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            lair.lairEnergy = 200;
            // the first period: the north-east quadrant searched, its best site found, the nest begun there
            long tick = LairGameTests.quietTick(level.getGameTime());
            step(t, tick);
            t.assertTrue(lair.lairBuildings.size() == 1 && lair.nestSite == null && lair.lairDecision != null
                            && lair.lairDecision.action() == LairPolicy.Action.GROW && lair.lairDecision.rule() == 6,
                    "the first step: " + lair.lairBuildings.size() + " buildings, site " + lair.nestSite + ", decision " + lair.lairDecision);
            LairBuilding nest = lair.lairBuildings.get(0);
            BlockPos origin = nest.origin;
            LairRules.Origin rel = new LairRules.Origin(origin.getX() - lair.center.getX(), origin.getZ() - lair.center.getZ());
            t.assertTrue(nest.kind == LairBuilding.Kind.NEST && nest.quadrant == Quadrant.NE
                            && LairRules.fits(Quadrant.NE, rel, 9, 19) && origin.getY() == lair.center.getY(),
                    "the nest's site: " + nest.quadrant + " at " + rel + ", floor " + origin.getY() + " (" + lair.center.getY() + " expected)");
            // every cell on the field's floor, with no roots, and the nearest valid origin to the centre
            boolean onGround = java.util.Arrays.stream(nest.roots).sum() == 0;
            for (int i = 0; i < LairRules.NEST_SIZE; i++) {
                for (int j = 0; j < LairRules.NEST_SIZE; j++) {
                    onGround &= level.getBlockState(origin.offset(i, -1, j)).is(Blocks.SMOOTH_STONE);
                }
            }
            long best = Long.MAX_VALUE;
            BlockPos field0 = h.absolutePos(new BlockPos(0, 2, 0));
            for (LairRules.Origin o : LairRules.origins(Quadrant.NE, 9, 19)) {
                int x0 = lair.center.getX() + o.x() - field0.getX(), z0 = lair.center.getZ() + o.z() - field0.getZ();
                if (x0 >= 0 && z0 >= 0 && x0 + LairRules.NEST_SIZE <= 32 && z0 + LairRules.NEST_SIZE <= 32) {
                    best = Math.min(best, new LairRules.Site(Quadrant.NE, o, 0).distSq());
                }
            }
            t.assertTrue(onGround && new LairRules.Site(Quadrant.NE, rel, 0).distSq() == best,
                    "the site is not the best on the field's floor: roots " + java.util.Arrays.toString(nest.roots) + ", distance² "
                            + new LairRules.Site(Quadrant.NE, rel, 0).distSq() + " (" + best + " the least)");
            t.assertTrue(standing(t, nest) == 1 && lair.lairEnergy == 200 - LairRules.BLOCK_COST && lair.lairCap == 5,
                    "after the first step: " + standing(t, nest) + " standing, energy " + lair.lairEnergy + ", cap " + lair.lairCap);
            // a block per step; the cap reads 5 until 48 stand, then 9, and the lair, under its cap, waits for its spawn tick
            int steps = 1;
            while (true) {
                int before = standing(t, nest);
                tick = quietAfter(tick);
                step(t, tick);
                steps++;
                int after = standing(t, nest);
                if (before < 48) {
                    t.assertTrue(after == before + 1 && lair.lairCap == 5 && lair.lairMobs.size() == 5,
                            "step " + steps + " from " + before + " standing: " + after + " standing, cap " + lair.lairCap);
                } else {
                    t.assertTrue(after == before && lair.lairCap == 9 && lair.lairDecision.action() == LairPolicy.Action.WAIT
                                    && lair.lairDecision.rule() == 5 && lair.lairMobs.size() == 5,
                            "with " + before + " standing the cap is " + lair.lairCap + " and the decision " + lair.lairDecision
                                    + " (" + after + " standing after)");
                    break;
                }
                t.assertTrue(steps < 80, "the nest did not reach 48 blocks");
            }
            int energy = lair.lairEnergy;
            t.assertTrue(energy == 200 - LairRules.BLOCK_COST * 48, "48 blocks cost " + (200 - energy));
            // the next spawn tick: a monster out of the nest's inside
            long p = LairGameTests.pulseTick(tick);
            step(t, p);
            List<Mob> out = fresh(t, known);
            t.assertTrue(out.size() == 1 && out.get(0).blockPosition().equals(spawnCell(nest)),
                    "the spawn tick under the cap of 9: " + out.size() + " new, at "
                            + (out.isEmpty() ? "-" : out.get(0).blockPosition().toShortString()) + " (the nest's spawn cell "
                            + spawnCell(nest).toShortString() + ")");
            Mob m = out.get(0);
            t.assertTrue(lair.lairEnergy == energy + LairRules.GAIN_DAY - LairRules.cost(LairRuntime.kindOf(m)),
                    "the monster out of the nest cost " + (energy + LairRules.GAIN_DAY - lair.lairEnergy));
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 6

    /** How many nests the lair has begun. */
    static long nests(BaseState lair) {
        return lair.lairBuildings.stream().filter(b -> b.kind == LairBuilding.Kind.NEST).count();
    }

    /**
     * lair_energy.md 7.2 test 6: a finished nest (53 blocks) raises the cap to 9 and the lair keeps 9 monsters. A mock
     * player breaks 6 of its blocks and someone's dirt takes their cells (a cell held by another block is not missing, so
     * nothing is repaired): with 47 standing the nest no longer works and the cap is 5 again. The 9 monsters live on; no
     * spawn comes at 9 or at 5, and one comes (at the hall, the nest not working) once 4 are left. One dirt block taken
     * away, the lair regrows the cell first (a repair): 48 stand and the cap is 9 again. The other quadrants are barren,
     * so no second nest is begun (task T6: at its cap the lair grows its spire instead, rule 7, "watch farther"). Then a
     * second nest, begun and grown by the test in the north-west, makes the cap 12, and
     * new monsters come out of the two nests in turn (south-east, north-west, south-east); with the north-west's spawn cell
     * taken on its turn the monster comes out of the south-east, and with both taken out of the hall's spawn point.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_nest_broken")
    public static void breakingANestRemovesItsEffect(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = LairGrowthGameTests.GROUND.clone();
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            for (Quadrant q : Quadrant.values()) {
                if (q != Quadrant.SE) {
                    lair.barrenQuadrants.put(q, Long.MAX_VALUE);
                }
            }
            BlockPos origin = lair.center.offset(9, 0, 9); // relative (25, 2, 25), on the field's floor
            LairBuilding nest = LairBuildings.nest(level, lair, Quadrant.SE, origin);
            t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun");
            lair.lairEnergy = 500;
            int grown = LairGrowthGameTests.growAll(t, nest);
            t.assertTrue(grown == LairPlans.NEST_BLOCKS && standing(t, nest) == LairPlans.NEST_BLOCKS && nest.complete,
                    "the nest grew " + grown + " blocks");
            List<Mob> monsters = new ArrayList<>();
            int[][] at = {{11, 11}, {13, 11}, {15, 11}, {17, 11}, {11, 13}, {11, 15}, {11, 17}, {13, 13}, {15, 13}};
            for (int i = 0; i < at.length; i++) {
                monsters.add(LairGameTests.monster(t, i % 2 == 0 ? EntityType.ZOMBIE : EntityType.SKELETON, at[i][0], at[i][1]));
            }
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            lair.lairEnergy = 200;
            long tick = LairGameTests.quietTick(level.getGameTime());
            step(t, tick);
            t.assertTrue(lair.lairCap == 9 && lair.lairMobs.size() == 9 && nests(lair) == 1 && lair.lairDecision.rule() == 7
                            && LairGrowth.building(lair, com.factionclash.logic.campaign.LairView.SPIRE) != null,
                    "a finished nest: cap " + lair.lairCap + ", " + lair.lairMobs.size() + " monsters, " + nests(lair)
                            + " nests, decision " + lair.lairDecision);
            // a mock player breaks 6 of its blocks, and someone's dirt takes their cells: 47 stand
            ServerPlayer player = HeroAbilityGameTests.player(t, 22, 27, null, 20);
            List<Placed> cells = LairBuildings.cells(nest);
            List<BlockPos> broken = new ArrayList<>();
            for (int i = 0; broken.size() < 6 && i < cells.size(); i++) {
                if (cells.get(i).part() == LairPlans.Part.WALL) {
                    BlockPos c = cells.get(i).pos();
                    t.assertTrue(player.gameMode.destroyBlock(c) && level.getBlockState(c).isAir(), "the player could not break " + c);
                    level.setBlock(c, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
                    broken.add(c);
                }
            }
            LairGrowth.Survey s = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(s.standing() == 47 && s.missing() == 0 && s.foreign() == 6 && s.complete(),
                    "6 blocks broken and filled with dirt: " + s);
            tick = quietAfter(tick);
            step(t, tick);
            t.assertTrue(lair.lairCap == 5, "with 47 standing the cap is " + lair.lairCap + ", not 5");
            t.assertTrue(lair.lairMobs.size() == 9 && monsters.stream().allMatch(Mob::isAlive),
                    "the monsters above the cap did not live on: " + lair.lairMobs.size());
            // no spawn at 9, nor at 5; one at 4, at the hall (the nest no longer works)
            long p = LairGameTests.pulseTick(tick);
            step(t, p);
            t.assertTrue(lair.lairMobs.size() == 9 && fresh(t, known).isEmpty(), "a spawn with 9 monsters and cap 5");
            for (int i = 0; i < 4; i++) {
                LairGameTests.genericKill(monsters.get(i));
            }
            p = LairGameTests.pulseTick(p);
            step(t, p);
            t.assertTrue(lair.lairMobs.size() == 5 && fresh(t, known).isEmpty(), "with 5 monsters and cap 5: " + lair.lairMobs.size()
                    + " monsters");
            LairGameTests.genericKill(monsters.get(4));
            p = LairGameTests.pulseTick(p);
            step(t, p);
            List<Mob> out = fresh(t, known);
            t.assertTrue(lair.lairMobs.size() == 5 && out.size() == 1 && out.get(0).blockPosition().equals(lair.point(BaseState.SPAWN)),
                    "with 4 monsters and cap 5: " + lair.lairMobs.size() + " monsters, " + out.size() + " new at "
                            + (out.isEmpty() ? "-" : out.get(0).blockPosition().toShortString()) + " (the hall's spawn point "
                            + lair.point(BaseState.SPAWN).toShortString() + ")");
            // one dirt block taken away: the lair regrows the cell first (a repair), then 48 stand and the cap is 9
            level.setBlock(broken.get(0), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            tick = quietAfter(p);
            step(t, tick);
            t.assertTrue(standing(t, nest) == 48 && lair.lairDecision.rule() == 3 && lair.lairCap == 5,
                    "the repair: " + standing(t, nest) + " standing, decision " + lair.lairDecision + ", cap " + lair.lairCap);
            tick = quietAfter(tick);
            step(t, tick);
            t.assertTrue(lair.lairCap == 9 && nests(lair) == 1, "regrown to 48 the cap is " + lair.lairCap + " ("
                    + nests(lair) + " nests)");
            // two working nests: the cap is 12 and new monsters come out of them in turn; a nest whose spawn cell is taken
            // passes its turn to the other, and with both taken the hall's spawn point is used (the monster bought there
            // above moved off it first)
            net.minecraft.world.phys.Vec3 off = h.absoluteVec(new net.minecraft.world.phys.Vec3(21.5, 2, 13.5));
            out.get(0).moveTo(off.x, off.y, off.z);
            LairBuilding second = LairBuildings.nest(level, lair, Quadrant.NW, lair.center.offset(-13, 0, -13)); // relative (3, 2, 3)
            t.assertTrue(LairGrowth.begin(t.data, lair, second), "the second nest was not begun");
            lair.lairEnergy = 500;
            t.assertTrue(LairGrowthGameTests.growAll(t, second) == LairPlans.NEST_BLOCKS, "the second nest did not grow");
            lair.lairEnergy = 200;
            tick = quietAfter(tick);
            step(t, tick);
            t.assertTrue(lair.lairCap == 12 && lair.lairMobs.size() == 5, "with two working nests the cap is " + lair.lairCap);
            BlockPos se = spawnCell(nest), nw = spawnCell(second), hall = lair.point(BaseState.SPAWN);
            List<BlockPos> came = new ArrayList<>();
            int[][] aside = {{11, 11}, {13, 11}, {15, 11}, {17, 11}, {11, 13}};
            long when = tick;
            for (int i = 0; i < aside.length; i++) {
                if (i == 3) {
                    level.setBlock(nw, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL); // the north-west's turn, taken
                }
                if (i == 4) {
                    level.setBlock(se, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL); // both taken
                }
                when = LairGameTests.pulseTick(when);
                step(t, when);
                List<Mob> one = fresh(t, known);
                t.assertTrue(one.size() == 1, "spawn tick " + (i + 1) + " with two nests: " + one.size() + " new monsters");
                came.add(one.get(0).blockPosition());
                net.minecraft.world.phys.Vec3 away = h.absoluteVec(new net.minecraft.world.phys.Vec3(aside[i][0] + 0.5, 2, aside[i][1] + 0.5));
                one.get(0).moveTo(away.x, away.y, away.z); // out of the spawn cell, so the cell is free for the next
            }
            level.setBlock(nw, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(se, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            t.assertTrue(came.equals(List.of(se, nw, se, se, hall)) && lair.lairMobs.size() == 10,
                    "out of two nests in turn (" + se.toShortString() + ", " + nw.toShortString() + ", then the hall "
                            + hall.toShortString() + "): " + came.stream().map(BlockPos::toShortString).toList() + ", "
                            + lair.lairMobs.size() + " monsters");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 8

    /**
     * lair_energy.md 7.2 test 8: a settlement's record (no blocks) stands so that its clearance (72 with the default work
     * radii: every nest cell lies farther than that from a settlement's centre) covers the north-east and south-east
     * quadrants, and the north-west one is filled with stone 7 high (its ground more than 6 above the hall's). The lair
     * searches one quadrant per period: the north-east and south-east are barren for a day, the south-west holds the site
     * and the lair begins its nest there, and the north-west is barren too. While all are barren or hold a nest nothing is
     * searched; the north-west, cleared of its stone, is not tried again before its day is out (the north-east and
     * south-east, whose day ended first, are searched again and barren again), and once it is, its site is found.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_nest_sites", skyAccess = true)
    public static void nestsNeverInAnotherBasesLandOrWorkArea(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = LairGrowthGameTests.GROUND.clone();
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            int clear = LairSites.clearance();
            BaseState town = new BaseState();
            town.id = GameTestBases.testId();
            town.faction = LairGameTests.ENEMY;
            town.kind = BaseState.Kind.SETTLEMENT;
            town.center = lair.center.offset(clear + 8, 0, 0);
            town.points.put(BaseState.HEART, town.center);
            town.name = "Nest test settlement";
            t.data.bases.put(town.id, town);
            t.onCleanup(() -> t.data.bases.remove(town.id));
            // the north-west quadrant on the field filled with stone 7 high
            for (int x = 0; x <= 7; x++) {
                for (int z = 0; z <= 7; z++) {
                    for (int y = 2; y <= 8; y++) {
                        h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                    }
                }
            }
            // three periods: the north-east and south-east barren for a day, the south-west's site found
            long b = LairRules.BARREN_TICKS;
            long s1 = LairGameTests.quietTick(level.getGameTime()), s2 = s1 + LairRules.PERIOD, s3 = s2 + LairRules.PERIOD;
            step(t, s1, town);
            step(t, s2, town);
            step(t, s3, town);
            t.assertTrue(lair.barrenQuadrants.get(Quadrant.NE) == s1 + b && lair.barrenQuadrants.get(Quadrant.SE) == s2 + b
                            && lair.barrenQuadrants.size() == 2 && lair.nestSite != null && lair.nestSite.quadrant() == Quadrant.SW,
                    "after three periods: barren " + lair.barrenQuadrants + ", site " + lair.nestSite);
            LairSites.Found site = lair.nestSite;
            boolean clearOfTown = true;
            for (int i = 0; i < LairRules.NEST_SIZE; i++) {
                for (int j = 0; j < LairRules.NEST_SIZE; j++) {
                    clearOfTown &= LairRules.clearOf(site.origin().getX() + i, site.origin().getZ() + j, town.center.getX(),
                            town.center.getZ(), clear);
                }
            }
            t.assertTrue(clearOfTown && site.spread() == 0 && site.origin().getY() == lair.center.getY(),
                    "the south-west site " + site + " is in the settlement's clearance or off the field's floor");
            // the lair begins the nest there (a block on the hall's spawn point: the spawn cannot act, so it broods)
            BlockPos spawn = lair.point(BaseState.SPAWN);
            level.setBlock(spawn, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = 100;
            long s4 = s3 + LairRules.PERIOD, s5 = s4 + LairRules.PERIOD, s6 = s5 + LairRules.PERIOD;
            step(t, s4, town);
            t.assertTrue(lair.lairBuildings.size() == 1 && lair.lairBuildings.get(0).quadrant == Quadrant.SW
                            && lair.lairBuildings.get(0).origin.equals(site.origin()) && lair.nestSite == null,
                    "the nest was not begun at the south-west site: " + lair.lairBuildings);
            // the north-west, filled with stone, is barren; then nothing is left to search
            step(t, s5, town);
            t.assertTrue(lair.barrenQuadrants.get(Quadrant.NW) != null && lair.barrenQuadrants.get(Quadrant.NW) == s5 + b,
                    "the stone-filled north-west: barren " + lair.barrenQuadrants);
            Map<Quadrant, Long> before = new LinkedHashMap<>(lair.barrenQuadrants);
            step(t, s6, town);
            t.assertTrue(lair.barrenQuadrants.equals(before) && lair.nestSite == null && LairSites.next(lair, s6) == null,
                    "with every quadrant barren or nested something was searched: " + lair.barrenQuadrants + ", site " + lair.nestSite);
            // the stone gone, the north-west is not tried again before its day is out: the north-east and south-east are
            for (int x = 0; x <= 7; x++) {
                for (int z = 0; z <= 7; z++) {
                    for (int y = 2; y <= 8; y++) {
                        h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                    }
                }
            }
            long s7 = s5 + b - 3;
            step(t, s7, town);
            step(t, s7 + 1, town);
            step(t, s7 + 2, town);
            t.assertTrue(lair.barrenQuadrants.get(Quadrant.NE) == s7 + b && lair.barrenQuadrants.get(Quadrant.SE) == s7 + 1 + b
                            && lair.barrenQuadrants.get(Quadrant.NW) == s5 + b && lair.nestSite == null,
                    "just before the north-west's day is out: barren " + lair.barrenQuadrants + ", site " + lair.nestSite);
            // its day out, it is searched again and its site found
            step(t, s5 + b, town);
            t.assertTrue(lair.nestSite != null && lair.nestSite.quadrant() == Quadrant.NW && !lair.barrenQuadrants.containsKey(Quadrant.NW),
                    "a day on, the north-west: site " + lair.nestSite + ", barren " + lair.barrenQuadrants);
            level.setBlock(spawn, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 15

    /** Test 15's bound on the wait for the far forced chunks to tick entities, and the monster's time to walk. */
    private static final int WAIT_TICKING = 300, WALK_TICKS = 400;

    /**
     * lair_energy.md 7.2 test 15: under the energy rules a lair forces the chunks of its ground (the square of 28 round
     * its centre, with its hall's box) on its first step. The lair's record is moved 1000 blocks west of the test,
     * where no player is near and nothing is loaded: its first step forces the ground there and the search finds a
     * north-east site; the place starts ticking entities (within {@link #WAIT_TICKING} ticks: a busy server takes a
     * while to generate it), and a nest grown on the site spawns a monster that walks toward the lair's centre (its
     * 10-block leash) by itself. With {@code war.lairEnergy} turned off the ground's ring is released and only the box
     * is forced; turned on again, the ground is forced again; at the lair's fall nothing is forced.
     */
    @GameTest(template = "platform", timeoutTicks = 1000, batch = "lair_ground")
    public static void theLairsGroundIsForceLoaded(GameTestHelper h) {
        boolean was = FCConfig.LAIR_ENERGY.get();
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 1000);
        t.onCleanup(() -> FCConfig.LAIR_ENERGY.set(was));
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            t.assertTrue(was && ChunkLoading.enabled(), "precondition: war.lairEnergy or chunk loading is off");
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            lair.forcedGround = null; // this test asks for the forcing
            lair.testGround = null; // the real quadrants: inner edge 12, ground 28
            int fx = lair.center.getX() - 1000, fz = lair.center.getZ();
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fx, fz) - 1;
            lair.center = new BlockPos(fx, ground + 1, fz);
            BlockPos probe = lair.center.offset(14, 0, -14);
            t.assertTrue(!level.isPositionEntityTicking(probe), "precondition: the far place ticks entities already");
            Set<Long> box = ChunkLoading.boxChunks(lair);
            Set<Long> all = new LinkedHashSet<>(box);
            all.addAll(ChunkLoading.lairGround(lair.center));
            // the first step forces the ground and searches the north-east quadrant there
            long tick = LairGameTests.quietTick(level.getGameTime());
            step(t, tick);
            t.assertTrue(ChunkLoading.forcedChunks(lair).equals(all) && Boolean.TRUE.equals(lair.forcedGround),
                    "the first step forced " + ChunkLoading.forcedChunks(lair).size() + " chunks (" + all.size() + " expected: the box and the ground)");
            // the real saved tickets, held by the lair's heart point, not only this server's record of them (review finding 9)
            BlockPos owner = lair.point(BaseState.HEART);
            Set<Long> ring = new LinkedHashSet<>(all);
            ring.removeAll(box);
            t.assertTrue(LairReviewGameTests.heldCount(level, owner, all) == all.size(), "the real tickets hold "
                    + LairReviewGameTests.heldCount(level, owner, all) + " of the " + all.size() + " chunks forced");
            t.assertTrue(lair.nestSite != null && lair.nestSite.quadrant() == Quadrant.NE, "no north-east site was found far off: " + lair.nestSite);
            LairSites.Found site = lair.nestSite;
            lair.nestSite = null;
            LairBuilding nest = LairBuildings.nest(level, lair, site.quadrant(), site.origin());
            t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun at " + site);
            lair.lairEnergy = 500;
            LairGrowthGameTests.growAll(t, nest);
            t.assertTrue(nest.complete, "the far nest did not grow: " + standing(t, nest) + " standing");
            long start = h.getTick();
            Mob[] out = new Mob[1];
            double[] from = new double[1];
            boolean[] walked = new boolean[1];
            long[] spawned = {-1};
            boolean[] done = new boolean[1];
            h.onEachTick(t.guard(() -> {
                if (done[0]) {
                    return;
                }
                if (out[0] == null) {
                    // the forced place starts ticking entities once its chunks are generated (a busy server takes a
                    // while at 1000 blocks), then the spawn tick buys a monster out of the nest
                    if (!level.isPositionEntityTicking(spawnCell(nest))) {
                        t.assertTrue(h.getTick() - start < WAIT_TICKING, "the forced ground does not tick entities after "
                                + WAIT_TICKING + " ticks");
                        return;
                    }
                    FactionClash.LOGGER.info("GAMETEST theLairsGroundIsForceLoaded: the far ground ticks entities {} ticks after it was forced",
                            h.getTick() - start);
                    Set<UUID> known = new HashSet<>(lair.lairMobs);
                    step(t, LairGameTests.pulseTick(level.getGameTime()));
                    List<Mob> fresh = fresh(t, known);
                    t.assertTrue(fresh.size() == 1 && fresh.get(0).blockPosition().equals(spawnCell(nest)),
                            "the spawn tick: " + fresh.size() + " new monsters, at "
                                    + (fresh.isEmpty() ? "-" : fresh.get(0).blockPosition().toShortString()) + " (" + spawnCell(nest).toShortString() + ")");
                    out[0] = fresh.get(0);
                    from[0] = Math.sqrt(out[0].distanceToSqr(lair.center.getX() + 0.5, out[0].getY(), lair.center.getZ() + 0.5));
                    spawned[0] = h.getTick();
                    return;
                }
                // with no player near, it walks toward the lair's centre
                if (!walked[0] && out[0].isAlive()
                        && Math.sqrt(out[0].distanceToSqr(lair.center.getX() + 0.5, out[0].getY(), lair.center.getZ() + 0.5)) <= from[0] - 3) {
                    walked[0] = true;
                }
                if (h.getTick() - spawned[0] < WALK_TICKS) {
                    return;
                }
                done[0] = true;
                t.assertTrue(walked[0], "the monster out of the far nest did not walk 3 blocks toward the centre in "
                        + WALK_TICKS + " ticks (from " + from[0] + ", now at " + out[0].blockPosition().toShortString() + ")");
                // war.lairEnergy off: only the hall's box; on again: the ground again
                FCConfig.LAIR_ENERGY.set(false);
                long q = LairGameTests.quietTick(level.getGameTime());
                step(t, q);
                t.assertTrue(ChunkLoading.forcedChunks(lair).equals(box) && Boolean.FALSE.equals(lair.forcedGround),
                        "with war.lairEnergy off the lair forces " + ChunkLoading.forcedChunks(lair).size() + " chunks (" + box.size() + ", its box)");
                int ringHeld = LairReviewGameTests.heldCount(level, owner, ring), boxHeld = LairReviewGameTests.heldCount(level, owner, box);
                t.assertTrue(ringHeld == 0 && boxHeld == box.size(), "with war.lairEnergy off the real tickets hold " + ringHeld
                        + " of the ground's " + ring.size() + " chunks beyond the box (0) and " + boxHeld + " of the box's " + box.size());
                FCConfig.LAIR_ENERGY.set(true);
                step(t, quietAfter(q));
                t.assertTrue(ChunkLoading.forcedChunks(lair).equals(all) && LairReviewGameTests.heldCount(level, owner, all) == all.size(),
                        "with war.lairEnergy on again the lair forces " + ChunkLoading.forcedChunks(lair).size() + " chunks (" + all.size()
                                + "), the real tickets hold " + LairReviewGameTests.heldCount(level, owner, all));
                // at the lair's fall nothing is forced
                CampaignManager.destroyBase(level, lair, null, "test");
                t.assertTrue(lair.destroyed && ChunkLoading.forcedChunks(lair).isEmpty(),
                        "after the fall the lair forces " + ChunkLoading.forcedChunks(lair).size() + " chunks");
                int stillHeld = LairReviewGameTests.heldCount(level, owner, all);
                t.assertTrue(stillHeld == 0, "after the fall the real tickets still hold " + stillHeld + " of its " + all.size() + " chunks");
                t.succeed();
            }));
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }
}
