package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.logic.campaign.Intel;
import com.factionclash.logic.campaign.ReconRules;
import com.factionclash.logic.campaign.ReconRules.Side;
import com.factionclash.work.Inv;
import com.factionclash.work.ReconVantage;
import com.factionclash.work.ReconVantage.Vantage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * The owner's answer of 2026-11-26 to the live check's coastal blind sides (recon.md 18): a scout may build its watch
 * pillar standing in shallow water, up to {@link ReconVantage#WADE_MAX} (2) blocks deep, as a player can. The vantage search
 * takes a column whose ground lies under at most 2 blocks of water; the scout wades in and fills the water cells with its
 * carried dirt as its pillar's first blocks (they count toward its 22 and the cap of 20); the way down takes every block
 * back and the water flows back. Deeper water stays no vantage. The tests build a pond over the whole of the target's
 * north band in the trip field of {@code ReconTripGameTests} (the band 13 to 16 blocks north of the target), walled by a
 * glass rim (glass is a built block, so the rim is no column) with glass steps outside it to climb in by, and take it all
 * away again in their cleanup.
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class ReconWaterGameTests {
    private ReconWaterGameTests() {
    }

    private static final String FIELD = HeroMobilityGameTests.FIELD;
    /**
     * The pond: the north band's columns outside our own base's alarm box (x 12 to 24; the band runs from x 8, but no column
     * inside a base's alarm box is a vantage), z 4 to 9 (relative), its rim one block round it.
     */
    static final int X0 = 12, X1 = 24, Z0 = 4, Z1 = 9;

    /**
     * A pond {@code depth} blocks deep over the field's floor (water from y 2 up), a glass rim as high round it, and glass
     * steps outside its south rim up to the rim's top (a wader climbs one block at a time).
     */
    static void pond(GameTestHelper h, List<BlockPos> built, int depth) {
        BlockState glass = Blocks.GLASS.defaultBlockState(), water = Blocks.WATER.defaultBlockState();
        for (int y = 2; y < 2 + depth; y++) {
            for (int x = X0 - 1; x <= X1 + 1; x++) {
                for (int z = Z0 - 1; z <= Z1 + 1; z++) {
                    boolean rim = x == X0 - 1 || x == X1 + 1 || z == Z0 - 1 || z == Z1 + 1;
                    put(h, built, new BlockPos(x, y, z), rim ? glass : water);
                }
            }
        }
        for (int k = 0; k < depth - 1; k++) {
            for (int y = 2; y <= 2 + k; y++) {
                put(h, built, new BlockPos(X0 + k, y, Z1 + 2), glass);
            }
        }
    }

    private static void put(GameTestHelper h, List<BlockPos> built, BlockPos p, BlockState s) {
        h.setBlock(p, s);
        built.add(p);
    }

    /** Takes the pond away: its water first (no source is left to flow), then the rim and the steps. */
    static void drain(GameTestHelper h, List<BlockPos> built) {
        for (BlockPos p : built) {
            if (!h.getBlockState(p).getFluidState().isEmpty()) {
                h.setBlock(p, Blocks.AIR);
            }
        }
        for (BlockPos p : built) {
            h.setBlock(p, Blocks.AIR);
        }
        built.clear();
    }

    /**
     * {@code aVantageInShallowWaterIsFoundAndDeepWaterRefused}: with the north band under 1 and then 2 blocks of water, the
     * search finds the band's columns there, the axis at the standoff first, standing on the pond's bottom in the water; under
     * 3 blocks it finds none (the same pond, reachable by its steps).
     */
    @GameTest(template = FIELD, timeoutTicks = 60, batch = "workers_static", skyAccess = true)
    public static void aVantageInShallowWaterIsFoundAndDeepWaterRefused(GameTestHelper h) {
        ReconTripGameTests.Field fl = ReconTripGameTests.field(h, 60, 4, false);
        GameTestBases.Handle t = fl.t();
        List<BlockPos> built = new ArrayList<>();
        t.onCleanup(() -> drain(h, built));
        t.guard(() -> {
            BaseState target = fl.target();
            for (int depth = 1; depth <= 3; depth++) {
                pond(h, built, depth);
                List<Vantage> v = ReconVantage.columns(h.getLevel(), t.data, target, Side.NORTH);
                if (depth <= ReconVantage.WADE_MAX) {
                    t.assertTrue(!v.isEmpty(), depth + " deep: the north band's columns in the water should be vantages");
                    BlockPos foot = ReconTripGameTests.rel(h, v.get(0).foot());
                    t.assertTrue(foot.equals(new BlockPos(ReconTripGameTests.TX, 2, ReconTripGameTests.TZ - ReconTripGameTests.STANDOFF)),
                            depth + " deep: the axis at the standoff first, on the pond's bottom: " + foot);
                    t.assertTrue(h.getLevel().getFluidState(v.get(0).foot()).is(FluidTags.WATER), depth + " deep: its foot is in the water");
                } else {
                    t.assertTrue(v.isEmpty(), "3 deep: no vantage in the water, " + v.size() + " found");
                }
                drain(h, built);
            }
            t.succeed();
        }).run();
    }

    /**
     * {@code aScoutClimbsFromOneBlockOfWater} and {@code aScoutClimbsFromTwoBlocksOfWater}: the trip field's target, its
     * gate sides already tried (the trip goes north), the whole north band under a pond. The scout takes the order and its
     * 22 dirt, wades to the axis at the standoff, fills the water cells with dirt as it swims up, climbs on, watches and
     * counts the 3 soldiers, takes every block down again (the water back in the column, its 22 dirt back) and files a good
     * recon from "pillar N".
     */
    @GameTest(template = FIELD, timeoutTicks = 6000, batch = "recon_water_1", skyAccess = true)
    public static void aScoutClimbsFromOneBlockOfWater(GameTestHelper h) {
        wadingTrip(h, 1);
    }

    @GameTest(template = FIELD, timeoutTicks = 6000, batch = "recon_water_2", skyAccess = true)
    public static void aScoutClimbsFromTwoBlocksOfWater(GameTestHelper h) {
        wadingTrip(h, 2);
    }

    private static void wadingTrip(GameTestHelper h, int depth) {
        ReconTripGameTests.Field fl = ReconTripGameTests.field(h, 6000, 4, true);
        GameTestBases.Handle t = fl.t();
        List<BlockPos> built = new ArrayList<>();
        t.onCleanup(() -> drain(h, built));
        int tx = ReconTripGameTests.TX, tz = ReconTripGameTests.TZ;
        try {
            fl.kept().reconSidesTried = Side.WEST.bit() | Side.EAST.bit(); // the gate sides were tried: north and south now
            pond(h, built, depth);
            ReconTripGameTests.defender(t, tx, tz + 1);
            ReconTripGameTests.defender(t, tx + 2, tz + 2);
            ReconTripGameTests.defender(t, tx - 2, tz + 2);
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
        ReconTripGameTests.Trip trip = new ReconTripGameTests.Trip();
        boolean[] wasWater = {false};
        t.onEachTick(() -> {
            ReconTripGameTests.follow(fl, trip);
            if (trip.column != null && !wasWater[0]) {
                // its first block went into the water: the column is in the pond, and the cells over the first are water
                // still or filled with its dirt
                t.assertTrue(trip.column.getZ() >= Z0 && trip.column.getZ() <= Z1 && trip.column.getY() == 2,
                        "the pillar should stand in the pond, on its bottom: " + trip.column);
                wasWater[0] = true;
            }
            if (trip.filed == null) {
                return;
            }
            Intel.Recon r = trip.filed.recon;
            t.assertTrue(trip.reported == ReconRules.ScoutReport.GOOD && r != null && r.good() && r.soldiers() == 3,
                    "a good recon of the 3 soldiers from the water: " + trip.reported + ", " + r);
            t.assertTrue(wasWater[0] && r.vantage().equals("pillar " + trip.top) && trip.top > depth, "the vantage: " + r.vantage()
                    + " (top " + trip.top + ")");
            BlockPos col = trip.column;
            for (int k = 0; k < depth; k++) {
                t.assertTrue(h.getLevel().getFluidState(h.absolutePos(col.above(k))).is(FluidTags.WATER),
                        "the water should flow back into the column at " + col.above(k) + ": " + h.getBlockState(col.above(k)));
            }
            t.assertTrue(ReconTripGameTests.dirtIn(h, col) == 0, "no block of the pillar may be left in the column");
            t.assertTrue(Inv.count(fl.scout().inventory(), x -> x.is(Items.DIRT)) == ReconRules.BLOCKS,
                    "every block back in its pack: " + Inv.count(fl.scout().inventory(), x -> x.is(Items.DIRT)));
            t.succeed();
        });
    }
}
