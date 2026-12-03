package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignManager;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.combat.Reach;
import com.factionclash.event.FCEvents;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.npc.DigOut;
import com.factionclash.npc.FactionNpc;
import com.factionclash.structure.LairBuildings;
import com.factionclash.structure.LairBuildings.Placed;
import com.factionclash.work.WorkSafety;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * How a Hollow lair grows its buildings ({@code docs/design/lair_energy.md} 3.2 and 7.2, task T3): a nest grown block by
 * block in plan order and regrown in place, GameTest 9's first two cases (a foreign block is grown round, a mock player
 * or an NPC standing in a cell holds it), the support rule (nothing grows floating), and GameTest 10 (workers, fighters,
 * stuck NPCs and explosions leave the lair's plan alone, and at the fall the buildings are ruins anyone may mine). In
 * task T3 only tests place buildings: each test begins its own and calls {@link LairGrowth#step} itself. The nest tests run
 * in the 32 x 32 {@code mobility_field}, with the quadrants brought onto it ({@link BaseState#testGround}).
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairGrowthGameTests {
    /** The 32 x 24 x 32 field. */
    static final String FIELD = HeroMobilityGameTests.FIELD;
    /** The hall's centre in the field (relative): its floor on the field's floor, its roof at relative y 6. */
    static final BlockPos CENTRE = new BlockPos(16, 2, 16);
    /** The quadrants on the field: inner edge 9, ground radius 19 (the real 12 and 28 do not fit; design 7.2). */
    static final int[] GROUND = {9, 19};

    private LairGrowthGameTests() {
    }

    /**
     * {@code check} with no base in the campaign but the test's lair: another test's base may still be registered, and
     * the rules read every base's plan and land. The records are put back, in the same order, before anything else runs.
     */
    static boolean alone(GameTestBases.Handle t, BooleanSupplier check) {
        Map<Integer, BaseState> all = new LinkedHashMap<>(t.data.bases);
        t.data.bases.values().removeIf(b -> b != t.base);
        try {
            return check.getAsBoolean();
        } finally {
            t.data.bases.clear();
            t.data.bases.putAll(all);
        }
    }

    /** Whether the cell holds its planned block. */
    static boolean stands(ServerLevel level, Placed c) {
        return level.getBlockState(c.pos()).is(c.state().getBlock());
    }

    /** The index of the cell at {@code pos} in growth order, or -1. */
    static int indexOf(List<Placed> cells, BlockPos pos) {
        for (int i = 0; i < cells.size(); i++) {
            if (cells.get(i).pos().equals(pos)) {
                return i;
            }
        }
        return -1;
    }

    /** Steps the building until a step grows nothing; returns how many blocks grew. */
    static int growAll(GameTestBases.Handle t, LairBuilding b) {
        int grown = 0;
        while (grown < 200 && LairGrowth.step(t.helper.getLevel(), t.data, t.base, b) == LairGrowth.Result.GREW) {
            grown++;
        }
        return grown;
    }

    private static int sum(int[] a) {
        int n = 0;
        for (int v : a) {
            n += v;
        }
        return n;
    }

    // ------------------------------------------------------------------ a nest grown block by block

    /**
     * A nest begun on the field in the south-east quadrant, on ground one block above the field's floor but for one low
     * column (one root): its mouth faces the hall (a tie, so the side facing along x, west), and a second nest in the
     * quadrant, a nest outside its quadrant, one reaching off the lair's ground, one over the quadrants' inner edge and a
     * spire away from the heart are refused. With 200 energy it grows one block per step in plan order (the root, the walls, the roof, the cobwebs),
     * 2 energy each, and is complete only with its last block; then a step grows nothing and costs nothing. Two broken
     * blocks grow back in their own places, the earlier first; with 1 energy a broken block waits and nothing is paid.
     * The spawn cell and the mouth stay open.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_grow")
    public static void aNestGrowsBlockByBlockInPlanOrder(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = GROUND.clone();
            int size = LairRules.NEST_SIZE;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (i != size - 1 || j != size - 1) {
                        h.setBlock(new BlockPos(CENTRE.getX() + 9 + i, 2, CENTRE.getZ() + 9 + j), Blocks.SMOOTH_STONE);
                    }
                }
            }
            BlockPos origin = lair.center.offset(9, 1, 9);
            LairBuilding nest = LairBuildings.nest(level, lair, LairRules.Quadrant.SE, origin);
            t.assertTrue(sum(nest.roots) == 1 && nest.roots[size * size - 1] == 1 && nest.mouth == LairRules.Side.WEST,
                    "the nest read from the world: roots " + java.util.Arrays.toString(nest.roots) + ", mouth " + nest.mouth);
            t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun");
            LairRules.Side west = LairRules.Side.WEST;
            t.assertTrue(!LairGrowth.begin(t.data, lair, LairBuilding.nest(LairRules.Quadrant.SE, lair.center.offset(10, 1, 10), west, null)),
                    "a second nest in the south-east quadrant was begun");
            t.assertTrue(!LairGrowth.begin(t.data, lair, LairBuilding.nest(LairRules.Quadrant.NE, lair.center.offset(10, 1, -14), west, null)),
                    "a nest reaching off the lair's ground was begun");
            t.assertTrue(!LairGrowth.begin(t.data, lair, LairBuilding.nest(LairRules.Quadrant.NW, lair.center.offset(-12, 1, -12), west, null)),
                    "a nest over the quadrants' inner edge was begun");
            t.assertTrue(!LairGrowth.begin(t.data, lair, LairBuilding.nest(LairRules.Quadrant.NE, lair.center.offset(9, 1, 9), west, null)),
                    "a north-east nest in the south-east quadrant was begun");
            t.assertTrue(!LairGrowth.begin(t.data, lair, LairBuilding.spire(lair.center.offset(1, 0, 0), null)),
                    "a spire away from the heart was begun");
            t.assertTrue(lair.lairBuildings.size() == 1 && lair.structures.size() == 1
                            && LairBuildings.matches(lair.structures.get(0), nest) && lair.planIndex().size() == 54,
                    "the lair's plan: " + lair.lairBuildings + ", " + lair.structures.size() + " records, " + lair.planIndex().size() + " cells");
            List<Placed> cells = LairBuildings.cells(nest);
            LairGrowth.Survey s0 = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(cells.size() == 54 && s0.planned() == LairPlans.NEST_BLOCKS && s0.standing() == 0 && s0.missing() == 54
                    && s0.foreign() == 0 && !s0.complete() && s0.canGrow(), "before growing: " + s0);
            // one block per step, in plan order, 2 energy each
            lair.lairEnergy = 200;
            for (int k = 0; k < cells.size(); k++) {
                LairGrowth.Result r = LairGrowth.step(level, t.data, lair, nest);
                boolean next = k + 1 == cells.size() || level.getBlockState(cells.get(k + 1).pos()).isAir();
                t.assertTrue(r == LairGrowth.Result.GREW && stands(level, cells.get(k)) && next,
                        "step " + (k + 1) + ": " + r + ", cell " + k + " " + cells.get(k) + " holds " + level.getBlockState(cells.get(k).pos()));
                t.assertTrue(lair.lairEnergy == 200 - LairRules.BLOCK_COST * (k + 1), "after " + (k + 1) + " blocks the lair has " + lair.lairEnergy);
                t.assertTrue(nest.complete == (k + 1 == cells.size()), "after " + (k + 1) + " blocks complete is " + nest.complete);
            }
            t.assertTrue(cells.get(0).part() == LairPlans.Part.ROOT && level.getBlockState(cells.get(0).pos()).is(Blocks.COARSE_DIRT),
                    "the root grew first: " + cells.get(0));
            int energy = lair.lairEnergy;
            LairGrowth.Result done = LairGrowth.step(level, t.data, lair, nest);
            LairGrowth.Survey full = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(done == LairGrowth.Result.NOTHING_MISSING && lair.lairEnergy == energy && full.standing() == 53
                    && full.missing() == 0 && full.complete(), "a finished nest: " + done + ", " + full + ", energy " + lair.lairEnergy);
            // the spawn cell and the mouth stay open
            int[] spawn = LairPlans.spawnCell();
            boolean open = level.getBlockState(origin.offset(spawn[0], spawn[1], spawn[2])).isAir();
            for (int y = 0; y <= 1; y++) {
                for (int j = 1; j < size - 1; j++) {
                    open &= level.getBlockState(origin.offset(0, y, j)).isAir();
                }
            }
            t.assertTrue(open, "the nest's spawn cell or mouth is closed");
            // broken blocks grow back in place, the earlier first
            Placed a = cells.get(10), b = cells.get(40);
            level.setBlock(a.pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(b.pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            LairGrowth.Survey broken = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(broken.missing() == 2 && broken.standing() == 51 && broken.complete(), "two blocks broken: " + broken);
            LairGrowth.Result r1 = LairGrowth.step(level, t.data, lair, nest);
            t.assertTrue(r1 == LairGrowth.Result.GREW && stands(level, a) && level.getBlockState(b.pos()).isAir(),
                    "the first regrowth: " + r1 + ", cell 10 " + level.getBlockState(a.pos()) + ", cell 40 " + level.getBlockState(b.pos()));
            LairGrowth.Result r2 = LairGrowth.step(level, t.data, lair, nest);
            t.assertTrue(r2 == LairGrowth.Result.GREW && stands(level, b) && lair.lairEnergy == energy - 2 * LairRules.BLOCK_COST,
                    "the second regrowth: " + r2 + ", energy " + lair.lairEnergy);
            // too little energy: the block waits, nothing is paid
            Placed c = cells.get(20);
            level.setBlock(c.pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = LairRules.BLOCK_COST - 1;
            LairGrowth.Result poor = LairGrowth.step(level, t.data, lair, nest);
            t.assertTrue(poor == LairGrowth.Result.CANT_PAY && level.getBlockState(c.pos()).isAir() && lair.lairEnergy == LairRules.BLOCK_COST - 1,
                    "with 1 energy: " + poor + ", the cell holds " + level.getBlockState(c.pos()) + ", energy " + lair.lairEnergy);
            lair.lairEnergy = LairRules.BLOCK_COST;
            t.assertTrue(LairGrowth.step(level, t.data, lair, nest) == LairGrowth.Result.GREW && stands(level, c) && lair.lairEnergy == 0,
                    "with 2 energy the block did not grow back");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 9, its first two cases

    /**
     * lair_energy.md 7.2 test 9: dirt in a nest's first cell is someone else's block, left there and not missing, and
     * growth goes on with the next cell. A mock player standing in a wall cell holds both cells it stands in, and an NPC
     * soldier standing inside the nest holds the cobweb's cell above it (a cobweb has no collision, so its whole cell
     * counts): every other cell grows, then the step can do nothing (whatever the energy: can't act comes before can't
     * pay) and pays nothing. Once both have moved away the three cells grow in their own places and the nest is complete,
     * the dirt still there. The last case (task T4): while the mock player stands in the only missing cell of the
     * finished nest (a broken cobweb's, its head there), the lair's step still spawns (the repair cannot act, so it gives
     * way), out of the working nest. The lair has a garrison of 4 there (task T6), so the spawn is the muster's (rule 5),
     * below the repair, and not the garrison's (rule 2), which stands above it.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_foreign")
    public static void growthSkipsAForeignBlockAndNeverWallsSomeoneIn(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = GROUND.clone();
            BlockPos origin = lair.center.offset(-13, 0, -13); // relative (3, 2, 3), on the field's floor
            LairBuilding nest = LairBuildings.nest(level, lair, LairRules.Quadrant.NW, origin);
            t.assertTrue(sum(nest.roots) == 0 && nest.mouth == LairRules.Side.EAST && LairGrowth.begin(t.data, lair, nest),
                    "the north-west nest: roots " + sum(nest.roots) + ", mouth " + nest.mouth);
            List<Placed> cells = LairBuildings.cells(nest);
            // someone's dirt in the first cell
            level.setBlock(cells.get(0).pos(), Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            LairGrowth.Survey s0 = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(s0.foreign() == 1 && s0.missing() == 52 && s0.standing() == 0, "dirt in the first cell: " + s0);
            lair.lairEnergy = 200;
            LairGrowth.Result r = LairGrowth.step(level, t.data, lair, nest);
            LairGrowth.Survey s1 = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(r == LairGrowth.Result.GREW && level.getBlockState(cells.get(0).pos()).is(Blocks.DIRT) && stands(level, cells.get(1))
                            && s1.foreign() == 1 && s1.missing() == 51 && s1.standing() == 1 && lair.lairEnergy == 198,
                    "the first step: " + r + ", cell 0 holds " + level.getBlockState(cells.get(0).pos()) + ", " + s1 + ", energy " + lair.lairEnergy);
            // a mock player in a wall cell (both cells it stands in), an NPC inside under a cobweb's cell
            BlockPos wall = origin.offset(2, 0, 4), cobweb = origin.offset(1, 1, 1);
            int iWall = indexOf(cells, wall), iUpper = indexOf(cells, wall.above()), iWeb = indexOf(cells, cobweb);
            t.assertTrue(iWall > 1 && iUpper > iWall && iWeb == cells.size() - 2 && cells.get(iWeb).part() == LairPlans.Part.COBWEB,
                    "the cells: wall " + iWall + ", above it " + iUpper + ", cobweb " + iWeb);
            ServerPlayer player = HeroAbilityGameTests.player(t, 5, 7, null, 20); // relative (5, 2, 7): the wall cell
            FactionNpc npc = LairGameTests.person(t, LairGameTests.ENEMY, 4, 4); // relative (4, 2, 4): under the cobweb
            t.assertTrue(player.blockPosition().equals(wall) && npc.blockPosition().equals(cobweb.below()),
                    "the player stands at " + player.blockPosition() + " (" + wall + "), the NPC at " + npc.blockPosition());
            int grown = growAll(t, nest);
            LairGrowth.Survey held = LairGrowth.survey(level, t.data, lair, nest);
            LairGrowth.Result stuck = LairGrowth.step(level, t.data, lair, nest);
            t.assertTrue(grown == 48 && stuck == LairGrowth.Result.CANT_ACT && held.missing() == 3 && held.foreign() == 1
                            && held.standing() == 49 && !held.canGrow() && !held.complete(),
                    "with the player and the NPC standing in the nest: " + grown + " grew, then " + stuck + ", " + held);
            t.assertTrue(level.getBlockState(wall).isAir() && level.getBlockState(wall.above()).isAir()
                            && level.getBlockState(cobweb).isAir() && player.isAlive() && npc.isAlive(),
                    "a block grew where someone stands");
            int energy = lair.lairEnergy;
            t.assertTrue(energy == 198 - LairRules.BLOCK_COST * 48, "the lair paid for blocks that did not grow: " + energy);
            lair.lairEnergy = 0;
            LairGrowth.Result poorAndStuck = LairGrowth.step(level, t.data, lair, nest);
            lair.lairEnergy = energy;
            t.assertTrue(poorAndStuck == LairGrowth.Result.CANT_ACT, "with no energy and nothing to grow: " + poorAndStuck);
            // they move away: the cells grow in place, in plan order
            BlockPos away = h.absolutePos(new BlockPos(1, 2, 1));
            player.moveTo(away.getX() + 0.5, away.getY(), away.getZ() + 0.5);
            npc.moveTo(away.getX() + 0.5, away.getY(), away.getZ() + 3.5);
            LairGrowth.Result g1 = LairGrowth.step(level, t.data, lair, nest);
            boolean lowerFirst = stands(level, cells.get(iWall)) && level.getBlockState(wall.above()).isAir();
            LairGrowth.Result g2 = LairGrowth.step(level, t.data, lair, nest);
            LairGrowth.Result g3 = LairGrowth.step(level, t.data, lair, nest);
            LairGrowth.Result end = LairGrowth.step(level, t.data, lair, nest);
            LairGrowth.Survey after = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(g1 == LairGrowth.Result.GREW && lowerFirst && g2 == LairGrowth.Result.GREW && g3 == LairGrowth.Result.GREW
                            && stands(level, cells.get(iUpper)) && stands(level, cells.get(iWeb)) && end == LairGrowth.Result.NOTHING_MISSING,
                    "once they moved: " + g1 + " (lower first " + lowerFirst + "), " + g2 + ", " + g3 + ", then " + end);
            t.assertTrue(after.complete() && after.standing() == 52 && after.foreign() == 1 && after.missing() == 0
                            && level.getBlockState(cells.get(0).pos()).is(Blocks.DIRT) && lair.lairEnergy == energy - 3 * LairRules.BLOCK_COST,
                    "the finished nest: " + after + ", cell 0 holds " + level.getBlockState(cells.get(0).pos()) + ", energy " + lair.lairEnergy);
            // the last case (task T4): the cobweb broken and the player standing under it inside the nest (its head in the
            // cobweb's cell), the only missing cell of the finished nest is held; the repair gives way and the lair, under
            // its cap (9: the nest works), still spawns
            level.setBlock(cobweb, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            player.moveTo(cobweb.getX() + 0.5, cobweb.getY() - 1, cobweb.getZ() + 0.5);
            LairGrowth.Survey heldNow = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(heldNow.complete() && heldNow.missing() == 1 && !heldNow.canGrow() && heldNow.standing() == 51,
                    "the broken cobweb with the player under it: " + heldNow);
            for (LairRules.Quadrant q : LairRules.Quadrant.values()) {
                lair.barrenQuadrants.put(q, Long.MAX_VALUE); // no second nest's site in this case
            }
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            int[][] home = {{11, 11}, {13, 11}, {15, 11}, {11, 13}};
            for (int i = 0; i < home.length; i++) {
                LairGameTests.monster(t, i % 2 == 0 ? net.minecraft.world.entity.EntityType.ZOMBIE
                        : net.minecraft.world.entity.EntityType.SKELETON, home[i][0], home[i][1]);
            }
            java.util.Set<java.util.UUID> known = new java.util.HashSet<>(lair.lairMobs);
            int before = lair.lairEnergy;
            long p = LairGameTests.pulseTick(level.getGameTime());
            LairGameTests.step(t, p, LairGameTests.DAY); // with a sensed town: the lair does not seek with its spire (task T5)
            int[] cell = LairPlans.spawnCell();
            BlockPos inside = origin.offset(cell[0], cell[1], cell[2]);
            net.minecraft.world.entity.Mob spawned = null;
            for (java.util.UUID u : lair.lairMobs) {
                if (!known.contains(u) && level.getEntity(u) instanceof net.minecraft.world.entity.Mob m) {
                    spawned = m;
                }
            }
            t.assertTrue(lair.lairCap == 9 && lair.lairMobs.size() == 5 && spawned != null && spawned.blockPosition().equals(inside)
                            && lair.lairDecision.rule() == 5
                            && level.getBlockState(cobweb).isAir()
                            && lair.lairEnergy == before + LairRules.GAIN_DAY - LairRules.cost(com.factionclash.campaign.LairRuntime.kindOf(spawned)),
                    "with the player in the nest's only missing cell: cap " + lair.lairCap + ", " + lair.lairMobs.size() + " monsters at "
                            + (spawned == null ? "-" : spawned.blockPosition().toShortString()) + " (the nest's spawn cell " + inside.toShortString()
                            + "), the cobweb's cell holds " + level.getBlockState(cobweb) + ", energy " + lair.lairEnergy + " (decision "
                            + lair.lairDecision + ")");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ nothing grows floating

    /**
     * The support rule (design 3.2): a block grows only on or beside a block with a collision shape. The spire is begun
     * on a whole roof (no roots), then the roof cell under its plinth's middle is broken and a cobweb hung in it (no
     * collision shape, and not open, so the spire does not take it as a root: an open hole would be, review finding 5,
     * {@code LairReviewGameTests.theSpireRegrowsOverARoofBrokenUnderIt}): the middle, first in plan order, is passed over
     * while nothing holds it up, the next plinth cells grow on the roof, and the middle grows as soon as one of them
     * stands beside it. The cobweb is nobody's plan and stays.
     */
    @GameTest(template = "platform", timeoutTicks = 20, batch = "lair_support")
    public static void aBlockNeverGrowsFloating(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 20);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            LairBuilding spire = LairBuildings.spire(level, lair);
            t.assertTrue(sum(spire.roots) == 0 && LairGrowth.begin(t.data, lair, spire), "the spire on a whole roof: roots " + sum(spire.roots));
            BlockPos hole = lair.center.offset(0, LairPlans.ROOF_Y, 0), middle = lair.center.offset(0, LairPlans.PLINTH_Y, 0);
            level.setBlock(hole, Blocks.COBWEB.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = 100;
            List<Placed> cells = LairBuildings.cells(spire);
            t.assertTrue(cells.get(0).pos().equals(middle) && cells.get(1).pos().equals(middle.offset(-1, 0, -1))
                    && cells.get(2).pos().equals(middle.offset(-1, 0, 0)), "the plinth's order: " + cells.subList(0, 3));
            LairGrowth.Result r1 = LairGrowth.step(level, t.data, lair, spire);
            boolean first = level.getBlockState(middle).isAir() && stands(level, cells.get(1));
            LairGrowth.Result r2 = LairGrowth.step(level, t.data, lair, spire);
            boolean second = level.getBlockState(middle).isAir() && stands(level, cells.get(2));
            LairGrowth.Result r3 = LairGrowth.step(level, t.data, lair, spire);
            t.assertTrue(r1 == LairGrowth.Result.GREW && first && r2 == LairGrowth.Result.GREW && second
                            && r3 == LairGrowth.Result.GREW && stands(level, cells.get(0)) && level.getBlockState(hole).is(Blocks.COBWEB)
                            && sum(spire.roots) == 0
                            && lair.lairEnergy == 100 - 3 * LairRules.BLOCK_COST,
                    "over a hole: " + r1 + " (middle passed over " + first + "), " + r2 + " (" + second + "), " + r3 + ", the middle holds "
                            + level.getBlockState(middle) + ", the hole " + level.getBlockState(hole) + ", energy " + lair.lairEnergy);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 10

    /**
     * lair_energy.md 7.2 test 10 (and 3.2.4, 3.2.6): before the lair has a building, its hall's floor is anyone's to
     * break and a stuck NPC may dig through it. With a grown nest and the spire's plinth begun, every check leaves the
     * plan alone: the cells are planned (the woodcutters' and scouts' check), no worker digs them (not even one of the
     * lair's own, whose land is not foreign to it: only the plan refuses), no fighter breaks them, no stuck NPC digs out
     * through them, and an explosion queues them for nobody (a lair has no builders); the hall's floor is now the
     * base's ground. At the lair's fall the blocks stay as ruins and every check lets anyone mine them; nothing grows.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_plan")
    public static void workersAndFightersLeaveTheLairsPlanAlone(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = GROUND.clone();
            FactionNpc foe = LairGameTests.person(t, LairGameTests.ENEMY, 2, 2);
            BlockPos floor = lair.center.offset(2, -1, -2);
            t.assertTrue(alone(t, () -> Reach.mayBreak(level, floor, foe) && !DigOut.isProtected(level, floor)),
                    "with no building the hall's floor is not anyone's to break");
            LairBuilding nest = LairBuildings.nest(level, lair, LairRules.Quadrant.SE, lair.center.offset(9, 0, 9));
            t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun");
            lair.lairEnergy = 200;
            int grown = growAll(t, nest);
            LairBuilding spire = LairBuildings.spire(level, lair);
            t.assertTrue(grown == LairPlans.NEST_BLOCKS && nest.complete && LairGrowth.begin(t.data, lair, spire)
                    && LairGrowth.step(level, t.data, lair, spire) == LairGrowth.Result.GREW, "the nest grew " + grown + " blocks");
            BlockPos wall = nest.origin.offset(4, 0, 4), plinth = lair.center.offset(0, LairPlans.PLINTH_Y, 0);
            t.assertTrue(level.getBlockState(wall).is(Blocks.MOSSY_COBBLESTONE) && level.getBlockState(plinth).is(Blocks.COBBLED_DEEPSLATE),
                    "the grown blocks: " + level.getBlockState(wall) + ", " + level.getBlockState(plinth));
            t.assertTrue(alone(t, () -> WorkSafety.planned(t.data, wall) && WorkSafety.planned(t.data, plinth)),
                    "the lair's buildings are not planned");
            t.assertTrue(alone(t, () -> !WorkSafety.mayDig(level, wall, null, null) && !WorkSafety.mayDig(level, wall, lair, null)
                    && !WorkSafety.mayDig(level, plinth, lair, null)), "a worker may dig the lair's buildings");
            t.assertTrue(alone(t, () -> !Reach.mayBreak(level, wall, foe) && !Reach.mayBreak(level, plinth, foe)),
                    "a fighter may break the lair's buildings");
            t.assertTrue(alone(t, () -> DigOut.isProtected(level, wall) && DigOut.isProtected(level, plinth)),
                    "a stuck NPC may dig out through the lair's buildings");
            t.assertTrue(FCEvents.blastRepairBase(t.data, plinth) == null && FCEvents.blastRepairBase(t.data, wall) == null
                    && lair.pendingRepairs.isEmpty(), "a blast at the lair queues a repair");
            t.assertTrue(alone(t, () -> !Reach.mayBreak(level, floor, foe) && DigOut.isProtected(level, floor)),
                    "with a plan the hall's floor is still anyone's to break");
            // the fall: ruins
            CampaignManager.destroyBase(level, lair, LairGameTests.ENEMY, "test");
            LairGrowth.Survey ruins = LairGrowth.survey(level, t.data, lair, nest);
            t.assertTrue(lair.destroyed && ruins.standing() == LairPlans.NEST_BLOCKS && level.getBlockState(plinth).is(Blocks.COBBLED_DEEPSLATE),
                    "the buildings did not stay as ruins: " + ruins);
            t.assertTrue(alone(t, () -> !WorkSafety.planned(t.data, wall) && !WorkSafety.planned(t.data, plinth)
                    && WorkSafety.mayDig(level, wall, null, null) && WorkSafety.mayDig(level, plinth, null, null)),
                    "a worker may not dig a fallen lair's ruins");
            t.assertTrue(alone(t, () -> Reach.mayBreak(level, wall, foe) && Reach.mayBreak(level, plinth, foe)
                    && Reach.mayBreak(level, floor, foe)), "a fighter may not break a fallen lair's ruins");
            t.assertTrue(alone(t, () -> !DigOut.isProtected(level, wall) && !DigOut.isProtected(level, plinth)
                    && !DigOut.isProtected(level, floor)), "a fallen lair's ruins are protected from a stuck NPC");
            level.setBlock(wall, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = 100;
            LairGrowth.Result r = LairGrowth.step(level, t.data, lair, nest);
            t.assertTrue(r == LairGrowth.Result.OFF && level.getBlockState(wall).isAir() && lair.lairEnergy == 100,
                    "a fallen lair grew: " + r);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }
}
