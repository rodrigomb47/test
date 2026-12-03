package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.campaign.LairRuntime;
import com.factionclash.campaign.LairSites;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairRules.Quadrant;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.structure.LairBuildings;
import com.factionclash.structure.LairBuildings.Placed;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The review of the lair's energy round ({@code docs/design/lair_energy.md} 12): a nest's site and its spawns need a way
 * out of its mouth (a monster bought into a nest it cannot leave would stay there for good), the spire grows on past a
 * block someone left in its cells (a torch, water) and regrows over a roof broken under it, a spire whose top would
 * stand above the build limit is complete without the cells that cannot exist, a repair the lair cannot pay gives way
 * to a muster it can, and an old campaign's bases give their forced chunks back. Each test builds a real lair hall
 * ({@link GameTestBases#registerLair}) and calls the lair's step, or a building's growth, itself.
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairReviewGameTests {
    static final String FIELD = LairGrowthGameTests.FIELD;
    static final BlockPos CENTRE = LairGrowthGameTests.CENTRE;

    private LairReviewGameTests() {
    }

    /** The three cells beyond a west mouth of the nest at {@code origin}, on its floor. */
    static List<BlockPos> beyondWestMouth(BlockPos origin) {
        List<BlockPos> out = new ArrayList<>();
        for (int j = 1; j <= LairRules.NEST_SIZE - 2; j++) {
            out.add(origin.offset(-1, 0, j));
        }
        return out;
    }

    /** Sets every cell of {@code cells} to {@code state}. */
    static void set(ServerLevel level, List<BlockPos> cells, BlockState state) {
        for (BlockPos p : cells) {
            level.setBlock(p, state, Block.UPDATE_ALL);
        }
    }

    // ------------------------------------------------------------------ a nest's mouth (review findings 1 and 6)

    /**
     * A nest's site needs a way out of its mouth (review finding 1; lair_energy.md 3.2.2: "a zombie or a skeleton can walk
     * out"). The south-east site on the flat field (its mouth on the west side, toward the hall) is valid. With the ground
     * one block higher beyond the whole mouth it is not: a monster in the 2-high mouth has no head room under the nest's
     * roof to jump up the step. With one mouth column level beyond, it is valid again; with that column's cell held at
     * head height (a block at the floor + 1), it is not.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_mouth_site", skyAccess = true)
    public static void aNestSiteNeedsAWayOutOfItsMouth(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = LairGrowthGameTests.GROUND.clone();
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            BlockPos origin = lair.center.offset(9, 0, 9); // relative (25, 2, 25), on the field's floor
            t.assertTrue(LairRules.mouth(Quadrant.SE, new LairRules.Origin(9, 9)) == LairRules.Side.WEST,
                    "precondition: the south-east nest's mouth is not on its west side");
            LairSites.Found site = new LairSites.Found(Quadrant.SE, origin, 0);
            List<BlockPos> beyond = beyondWestMouth(origin);
            List<BlockPos> heads = beyond.stream().map(BlockPos::above).toList();
            t.onCleanup(() -> {
                set(level, beyond, Blocks.AIR.defaultBlockState());
                set(level, heads, Blocks.AIR.defaultBlockState());
            });
            t.assertTrue(LairGrowthGameTests.alone(t, () -> LairSites.recheck(level, t.data, lair, site) != null),
                    "on the flat field the south-east site is not valid");
            // the ground one block higher beyond the whole mouth: no way out
            set(level, beyond, Blocks.SMOOTH_STONE.defaultBlockState());
            t.assertTrue(LairGrowthGameTests.alone(t, () -> LairSites.recheck(level, t.data, lair, site) == null),
                    "with the ground one block higher beyond the whole mouth the site is still valid: a monster could never leave");
            // one mouth column level beyond: a way out
            level.setBlock(beyond.get(1), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            t.assertTrue(LairGrowthGameTests.alone(t, () -> LairSites.recheck(level, t.data, lair, site) != null),
                    "with the middle mouth column level beyond the site is not valid");
            // that cell held at head height: no way out again
            level.setBlock(heads.get(1), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
            t.assertTrue(LairGrowthGameTests.alone(t, () -> LairSites.recheck(level, t.data, lair, site) == null),
                    "with the only level cell beyond the mouth held at head height the site is still valid");
            set(level, beyond, Blocks.AIR.defaultBlockState());
            set(level, heads, Blocks.AIR.defaultBlockState());
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * A monster the lair buys never comes out of a nest it cannot leave (review findings 1 and 6). A working south-east
     * nest (its mouth on the west), 5 monsters in the hall and a settlement sensed: on each spawn tick the lair musters
     * under its cap of 9. With the ground one block higher beyond the whole mouth the monster comes out at the hall's spawn
     * point; with that ground gone, out of the nest; with a player's 3 blocks across the mouth's lower row, at the hall
     * again. The nest keeps working all along (the mouth is no planned cell): the cap stays 9.
     */
    @GameTest(template = FIELD, timeoutTicks = 40, batch = "lair_mouth_spawn")
    public static void aBoughtMonsterNeverComesOutOfANestItCannotLeave(GameTestHelper h) {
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
            BlockPos origin = lair.center.offset(9, 0, 9); // relative (25, 2, 25)
            LairBuilding nest = LairBuildings.nest(level, lair, Quadrant.SE, origin);
            t.assertTrue(nest.mouth == LairRules.Side.WEST && LairGrowth.begin(t.data, lair, nest), "the nest was not begun, mouth " + nest.mouth);
            lair.lairEnergy = 500;
            t.assertTrue(LairGrowthGameTests.growAll(t, nest) == LairPlans.NEST_BLOCKS && nest.complete, "the nest did not grow");
            LairNestGameTests.fiveMonsters(t);
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            lair.lairEnergy = 200;
            BlockPos cell = LairNestGameTests.spawnCell(nest), hall = lair.point(BaseState.SPAWN);
            List<BlockPos> beyond = beyondWestMouth(origin);
            List<BlockPos> mouthRow = beyond.stream().map(p -> p.east()).toList();
            t.onCleanup(() -> {
                set(level, beyond, Blocks.AIR.defaultBlockState());
                set(level, mouthRow, Blocks.AIR.defaultBlockState());
            });
            int[] next = {0};
            int[][] aside = {{11, 11}, {13, 11}, {15, 11}, {17, 11}};
            // the ground one block higher beyond the whole mouth
            set(level, beyond, Blocks.SMOOTH_STONE.defaultBlockState());
            long p = LairGameTests.pulseTick(level.getGameTime());
            LairNestGameTests.step(t, p);
            List<BlockPos> came = settle(t, known, aside, next);
            t.assertTrue(lair.lairCap == 9 && came.size() == 1 && lair.lairDecision.rule() == 5,
                    "a rise beyond the mouth: cap " + lair.lairCap + ", " + came.size() + " new, decision " + lair.lairDecision);
            t.assertTrue(came.get(0).equals(hall),
                    "with the ground one block higher beyond the mouth the monster came out at " + came.get(0).toShortString()
                            + ", not at the hall's spawn point " + hall.toShortString() + " (the nest's spawn cell is " + cell.toShortString() + ")");
            // the rise gone: out of the nest
            set(level, beyond, Blocks.AIR.defaultBlockState());
            p = LairGameTests.pulseTick(p);
            LairNestGameTests.step(t, p);
            came = settle(t, known, aside, next);
            t.assertTrue(came.size() == 1 && came.get(0).equals(cell),
                    "with level ground beyond the mouth: " + came.size() + " new, at " + (came.isEmpty() ? "-" : came.get(0).toShortString())
                            + " (the nest's spawn cell " + cell.toShortString() + ")");
            // a player's 3 blocks across the mouth's lower row: the hall again, and the nest still works
            set(level, mouthRow, Blocks.COBBLESTONE.defaultBlockState());
            p = LairGameTests.pulseTick(p);
            LairNestGameTests.step(t, p);
            came = settle(t, known, aside, next);
            t.assertTrue(lair.lairCap == 9 && came.size() == 1 && came.get(0).equals(hall),
                    "with the mouth's lower row blocked: cap " + lair.lairCap + ", " + came.size() + " new, at "
                            + (came.isEmpty() ? "-" : came.get(0).toShortString()) + " (the hall's spawn point " + hall.toShortString() + ")");
            set(level, mouthRow, Blocks.AIR.defaultBlockState());
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * Where each of the lair's new monsters (not in {@code known}, now added) came out; each is then held still and moved
     * to the next of {@code aside} (relative), so the spawn points are free again.
     */
    static List<BlockPos> settle(GameTestBases.Handle t, Set<UUID> known, int[][] aside, int[] next) {
        List<BlockPos> came = new ArrayList<>();
        for (Mob m : LairNestGameTests.fresh(t, known)) {
            came.add(m.blockPosition());
            m.setNoAi(true);
            int[] a = aside[Math.min(next[0]++, aside.length - 1)];
            BlockPos to = t.helper.absolutePos(new BlockPos(a[0], 2, a[1]));
            m.moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0F, 0F);
        }
        return came;
    }

    // ------------------------------------------------------------------ the spire's held cells (review findings 2 and 4)

    /** The whole spire grown by the lair itself with nothing to sense (as GameTest 3), from 300 energy. */
    static LairBuilding growWholeSpire(GameTestBases.Handle t, long from) {
        for (int i = 0; i < LairPlans.SPIRE_BLOCKS + 4; i++) {
            LairSpireGameTests.stepUnsensed(t, from + i * (long) LairRules.PERIOD);
        }
        return LairGrowth.building(t.base, LairView.SPIRE);
    }

    /** Sets the spire's column, ribs and crown to air (the top first). */
    static void breakAbovePlinth(ServerLevel level, LairBuilding spire) {
        List<Placed> cells = LairBuildings.cells(spire);
        for (int i = cells.size() - 1; i >= 0; i--) {
            Placed c = cells.get(i);
            if (c.part() == LairPlans.Part.COLUMN || c.part() == LairPlans.Part.RIB || c.part() == LairPlans.Part.CROWN) {
                level.setBlock(c.pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    /** Steps the lair (nothing sensed) from {@code from} for {@code n} periods; returns the period after the last. */
    static long steps(GameTestBases.Handle t, long from, int n) {
        for (int i = 0; i < n; i++) {
            LairSpireGameTests.stepUnsensed(t, from + i * (long) LairRules.PERIOD);
        }
        return from + n * (long) LairRules.PERIOD;
    }

    /**
     * The spire grows on past a block someone left in its cells (review findings 2 and 4; lair_energy.md 3.2: a foreign
     * block in the column "is grown round (the column goes on above it)"). The lair grows its whole spire, then a player
     * breaks the column, ribs and crown and puts a torch on the plinth (in the column's first cell): the lair regrows the
     * rest round the torch, the column on above it, so 31 column blocks stand and the sense reads 251 (96 + 5 x 31), the
     * crown on top. Then the torch goes, the column is broken again and a water source fills the plinth's middle (walled in
     * by the plinth round it and the roof under it, so it flows nowhere): the column grows on above the water, all 32, and
     * the sense reads 256. Last, the crown cannot stand on a torch (a lantern needs a block's top under it): with a torch in
     * the column's top cell the crown does not grow and nothing is paid.
     */
    @GameTest(template = "platform", timeoutTicks = 200, batch = "lair_spire_held", skyAccess = true)
    public static void theSpireGrowsOnPastABlockHeldInItsCells(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 200);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos heart = lair.center;
            LairSpireGameTests.clearSky(level, heart);
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            LairSpireGameTests.garrison(t);
            lair.lairEnergy = LairRules.ENERGY_MAX;
            long q = LairGameTests.quietTick(level.getGameTime());
            LairBuilding spire = growWholeSpire(t, q);
            q += (LairPlans.SPIRE_BLOCKS + 4) * (long) LairRules.PERIOD;
            int max = LairRules.DEFAULT_DETECT_MAX, base = LairRules.DEFAULT_DETECT_BASE;
            t.assertTrue(spire != null && LairGrowth.survey(level, t.data, lair, spire).column() == LairPlans.COLUMN
                    && LairRuntime.senseRange(level, lair) == max, "precondition: the whole spire did not grow");
            BlockPos first = LairSpireGameTests.column(heart, 1), top = LairSpireGameTests.column(heart, LairPlans.COLUMN);
            BlockPos crown = heart.offset(0, LairPlans.CROWN_Y, 0), middle = heart.offset(0, LairPlans.PLINTH_Y, 0);
            t.onCleanup(() -> {
                for (BlockPos p : new BlockPos[]{first, top, middle}) {
                    if (!level.getBlockState(p).is(Blocks.COBBLED_DEEPSLATE) && !level.getBlockState(p).is(Blocks.BONE_BLOCK)) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            });
            // a torch on the plinth, in the column's first cell
            breakAbovePlinth(level, spire);
            level.setBlock(first, Blocks.TORCH.defaultBlockState(), Block.UPDATE_ALL);
            t.assertTrue(LairRuntime.senseRange(level, lair) == base, "with the column broken the sense reads " + LairRuntime.senseRange(level, lair));
            lair.lairEnergy = LairRules.ENERGY_MAX;
            q = steps(t, q, 50);
            LairGrowth.Survey s = LairGrowth.survey(level, t.data, lair, spire);
            int torch = base + LairRules.DETECT_PER_BLOCK * (LairPlans.COLUMN - 1);
            t.assertTrue(s.missing() == 0 && s.column() == LairPlans.COLUMN - 1 && s.foreign() == 1
                            && level.getBlockState(first).is(Blocks.TORCH) && level.getBlockState(crown).is(Blocks.SOUL_LANTERN)
                            && LairSpireGameTests.standing(level, spire).get(LairPlans.Part.RIB) == 12
                            && LairRuntime.senseRange(level, lair) == torch,
                    "a torch on the plinth: the spire regrew to " + s + ", crown " + level.getBlockState(crown) + ", sense "
                            + LairRuntime.senseRange(level, lair) + " (" + torch + " expected), decision " + lair.lairDecision);
            // the torch gone and the column broken again; a water source walled in in the plinth's middle
            level.setBlock(first, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            breakAbovePlinth(level, spire);
            level.setBlock(middle, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = LairRules.ENERGY_MAX;
            q = steps(t, q, 50);
            s = LairGrowth.survey(level, t.data, lair, spire);
            t.assertTrue(s.missing() == 0 && s.column() == LairPlans.COLUMN && s.foreign() == 1
                            && level.getBlockState(middle).is(Blocks.WATER) && level.getBlockState(crown).is(Blocks.SOUL_LANTERN)
                            && LairRuntime.senseRange(level, lair) == max,
                    "water in the plinth's middle: the spire regrew to " + s + ", crown " + level.getBlockState(crown) + ", sense "
                            + LairRuntime.senseRange(level, lair) + " (" + max + " expected), decision " + lair.lairDecision);
            // the plinth whole again; a torch in the column's top cell: the crown cannot stand on it, and nothing is paid
            level.setBlock(middle, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(crown, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(top, Blocks.TORCH.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = 100;
            LairGrowth.Result r = LairGrowth.step(level, t.data, lair, spire);
            t.assertTrue(r == LairGrowth.Result.CANT_ACT && lair.lairEnergy == 100 && level.getBlockState(crown).isAir(),
                    "a torch under the crown: growth " + r + ", energy " + lair.lairEnergy + ", crown " + level.getBlockState(crown));
            level.setBlock(top, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ the roof under the spire (review finding 5)

    /**
     * The spire regrows over a roof broken under it (review finding 5). The lair grows its whole spire on the test hall's
     * roof (no holes: no roots). Then the spire and the 9 roof cells under its plinth are broken: the lair takes the roof
     * cells it now stands on into its plan as roots and regrows them first (mossy cobblestone, resting on the roof round
     * them), then the plinth, the column, the ribs and the crown; the sense reads 256 again.
     */
    @GameTest(template = "platform", timeoutTicks = 200, batch = "lair_spire_roof", skyAccess = true)
    public static void theSpireRegrowsOverARoofBrokenUnderIt(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 200);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos heart = lair.center;
            LairSpireGameTests.clearSky(level, heart);
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            LairSpireGameTests.garrison(t);
            lair.lairEnergy = LairRules.ENERGY_MAX;
            long q = LairGameTests.quietTick(level.getGameTime());
            LairBuilding spire = growWholeSpire(t, q);
            q += (LairPlans.SPIRE_BLOCKS + 4) * (long) LairRules.PERIOD;
            t.assertTrue(spire != null && spire.complete && java.util.Arrays.stream(spire.roots).sum() == 0,
                    "precondition: the whole spire with no root did not grow: " + spire);
            // the spire and the roof under its plinth broken
            List<Placed> cells = LairBuildings.cells(spire);
            for (int i = cells.size() - 1; i >= 0; i--) {
                level.setBlock(cells.get(i).pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            List<BlockPos> roof = new ArrayList<>();
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    roof.add(heart.offset(x, LairPlans.ROOF_Y, z));
                }
            }
            set(level, roof, Blocks.AIR.defaultBlockState());
            t.onCleanup(() -> {
                for (BlockPos p : roof) {
                    if (level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            });
            t.assertTrue(LairRuntime.senseRange(level, lair) == LairRules.DEFAULT_DETECT_BASE, "the spire broken, the sense reads "
                    + LairRuntime.senseRange(level, lair));
            lair.lairEnergy = LairRules.ENERGY_MAX;
            steps(t, q, LairPlans.SPIRE_BLOCKS + 9 + 6);
            LairGrowth.Survey s = LairGrowth.survey(level, t.data, lair, spire);
            boolean rooted = roof.stream().allMatch(p -> level.getBlockState(p).is(Blocks.MOSSY_COBBLESTONE));
            t.assertTrue(s.missing() == 0 && s.column() == LairPlans.COLUMN && rooted
                            && LairRuntime.senseRange(level, lair) == LairRules.DEFAULT_DETECT_MAX,
                    "the roof and spire broken: regrown to " + s + ", roof cells rooted " + rooted + ", sense "
                            + LairRuntime.senseRange(level, lair) + ", decision " + lair.lairDecision);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ the build limit (review finding 10)

    /**
     * A spire whose top would stand above the build limit is complete without those cells (review finding 10). The lair's
     * centre is raised so that the column's top cell and the crown lie above the world's highest block, with a 3 x 3 roof
     * laid under the plinth: the spire grows every cell that can exist (52: the column 31 high) and is then complete, with
     * nothing missing, instead of counting the two cells that can never grow as missing for good.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "lair_spire_height", skyAccess = true)
    public static void aSpireUnderTheBuildLimitIsCompleteWithoutTheCellsAboveIt(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            int highest = level.getMaxBuildHeight() - 1;
            BlockPos heart = new BlockPos(lair.center.getX(), highest - (LairPlans.COLUMN_TOP - 1), lair.center.getZ());
            lair.center = heart;
            LairSpireGameTests.clearSky(level, heart);
            List<BlockPos> roof = new ArrayList<>();
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    roof.add(heart.offset(x, LairPlans.ROOF_Y, z));
                }
            }
            set(level, roof, Blocks.COBBLESTONE.defaultBlockState());
            t.onCleanup(() -> set(level, roof, Blocks.AIR.defaultBlockState()));
            LairBuilding spire = LairBuildings.spire(level, lair);
            t.assertTrue(LairGrowth.begin(t.data, lair, spire), "the spire was not begun at " + heart.toShortString());
            int inside = 0, column = 0;
            for (Placed c : LairBuildings.cells(spire)) {
                if (c.pos().getY() <= highest) {
                    inside++;
                    column += c.part() == LairPlans.Part.COLUMN ? 1 : 0;
                }
            }
            t.assertTrue(inside == LairPlans.SPIRE_BLOCKS - 2 && column == LairPlans.COLUMN - 1,
                    "precondition: " + inside + " cells (" + column + " of the column) under the build limit");
            lair.lairEnergy = LairRules.ENERGY_MAX;
            int grown = LairGrowthGameTests.growAll(t, spire);
            LairGrowth.Survey s = LairGrowth.survey(level, t.data, lair, spire);
            t.assertTrue(grown == inside && s.missing() == 0 && s.complete() && s.planned() == inside && s.column() == column
                            && LairGrowth.step(level, t.data, lair, spire) == LairGrowth.Result.NOTHING_MISSING,
                    "a spire under the build limit grew " + grown + " blocks (" + inside + " expected): " + s);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ a repair it cannot pay (review finding 7)

    /**
     * A repair the lair cannot pay gives way to a muster it can (review finding 7): with its spire whole, 4 monsters under
     * its cap of 5, a settlement sensed and 17 energy, a player breaks the spire's crown every period. Each repair needs 18
     * (a block and the reserve of 16), so the lair could otherwise wait on the crown for good and never buy a monster; it
     * still regrows the crown when it can pay, and on a spawn tick it cannot, it buys a zombie (12).
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "lair_repair_muster", skyAccess = true)
    public static void aRepairTheLairCannotPayGivesWayToAMuster(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 60);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos heart = lair.center;
            LairSpireGameTests.clearSky(level, heart);
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            LairSpireGameTests.garrison(t);
            LairBuilding spire = LairBuildings.spire(level, lair);
            t.assertTrue(LairGrowth.begin(t.data, lair, spire), "the spire was not begun");
            lair.lairEnergy = LairRules.ENERGY_MAX;
            t.assertTrue(LairGrowthGameTests.growAll(t, spire) == LairPlans.SPIRE_BLOCKS && spire.complete, "the spire did not grow");
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            BlockPos crown = heart.offset(0, LairPlans.CROWN_Y, 0);
            lair.lairEnergy = 17;
            long q = LairGameTests.quietTick(level.getGameTime());
            int regrown = 0;
            List<Mob> bought = new ArrayList<>();
            for (int i = 0; i < 12 && bought.isEmpty(); i++) {
                level.setBlock(crown, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); // a player breaks it
                LairGameTests.step(t, q + i * (long) LairRules.PERIOD, LairGameTests.DAY);
                regrown += level.getBlockState(crown).is(Blocks.SOUL_LANTERN) ? 1 : 0;
                bought.addAll(LairNestGameTests.fresh(t, known));
            }
            t.assertTrue(bought.size() == 1 && regrown >= 1 && lair.lairMobs.size() == 5,
                    "with the crown broken every period: " + bought.size() + " monsters bought, the crown regrown " + regrown
                            + " times, " + lair.lairMobs.size() + " monsters, energy " + lair.lairEnergy + ", decision " + lair.lairDecision);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ forced chunks (review findings 8 and 9)

    /**
     * Whether the real saved tickets (not this server's own record of them) hold chunk {@code c} for {@code owner} under the
     * mod's controller, ticking: asked by adding the ticket, which NeoForge refuses (false) when it is held already; an add
     * that went through is taken back at once.
     */
    static boolean held(ServerLevel level, BlockPos owner, long c) {
        int x = net.minecraft.world.level.ChunkPos.getX(c), z = net.minecraft.world.level.ChunkPos.getZ(c);
        if (com.factionclash.util.ChunkLoading.CONTROLLER.forceChunk(level, owner, x, z, true, true)) {
            com.factionclash.util.ChunkLoading.CONTROLLER.forceChunk(level, owner, x, z, false, true);
            return false;
        }
        return true;
    }

    /** How many of {@code chunks} the real saved tickets hold for {@code owner} ({@link #held}). */
    static int heldCount(ServerLevel level, BlockPos owner, Set<Long> chunks) {
        int n = 0;
        for (long c : chunks) {
            n += held(level, owner, c) ? 1 : 0;
        }
        return n;
    }

    /**
     * The old campaign's bases give back their forced chunks when a new one starts, and a ticket left by a base that no
     * longer stands is dropped when the world loads (review finding 8). A test lair forces its box and its ground (the real
     * tickets hold them, by its heart point); the release a new campaign runs before it forgets the old bases frees every
     * one. At the world's load, a block ticket is kept only for the heart of a standing base: not once the base is gone
     * from the campaign (as a new campaign leaves it) or fallen, nor for any other point.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "lair_tickets")
    public static void anOldCampaignsBasesGiveBackTheirForcedChunks(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos heart = lair.point(BaseState.HEART);
            t.assertTrue(com.factionclash.util.ChunkLoading.enabled() && heart != null, "precondition: chunk loading is off");
            Set<Long> all = new java.util.LinkedHashSet<>(com.factionclash.util.ChunkLoading.boxChunks(lair));
            all.addAll(com.factionclash.util.ChunkLoading.lairGround(lair.center));
            com.factionclash.util.ChunkLoading.forceBase(level, lair, true, true);
            t.assertTrue(heldCount(level, heart, all) == all.size(), "precondition: the lair's " + all.size() + " chunks are not all held: "
                    + heldCount(level, heart, all));
            com.factionclash.util.ChunkLoading.releaseAll(level, List.of(lair));
            int left = heldCount(level, heart, all);
            t.assertTrue(left == 0 && com.factionclash.util.ChunkLoading.forcedChunks(lair).isEmpty(),
                    "the release before a new campaign left " + left + " of the lair's " + all.size() + " chunks forced");
            // at the world's load: kept for a standing base's heart only
            t.assertTrue(!com.factionclash.util.ChunkLoading.staleBlockOwner(t.data, heart), "the heart of a standing lair is stale");
            t.assertTrue(com.factionclash.util.ChunkLoading.staleBlockOwner(t.data, heart.offset(3, 0, 3)), "a point that is no base's heart is kept");
            lair.destroyed = true;
            boolean fallen = com.factionclash.util.ChunkLoading.staleBlockOwner(t.data, heart);
            lair.destroyed = false;
            t.data.bases.remove(lair.id);
            boolean gone = com.factionclash.util.ChunkLoading.staleBlockOwner(t.data, heart);
            t.data.bases.put(lair.id, lair);
            t.assertTrue(fallen && gone, "the heart of a fallen lair is stale: " + fallen + "; of one gone from the campaign: " + gone);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }
}
