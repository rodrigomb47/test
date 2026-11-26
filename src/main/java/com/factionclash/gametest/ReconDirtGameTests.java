package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.FactionState;
import com.factionclash.campaign.ReconOrder;
import com.factionclash.campaign.Report;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.ReconRules;
import com.factionclash.logic.campaign.ReconRules.Side;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.work.ScoutJob;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The recon scout's dirt (the follow-up to the live check, {@code docs/design/recon.md} 3.8 and 18, "The dirtless trip"):
 * short of dirt at home it digs round the point toward the target first and then over its whole home area, so a tree farm
 * on the target's side does not send it out with none while open ground lies on another side; and a trip that could not
 * climb for want of dirt marks no side tried and counts no failure: its order is given back at the station and the scout
 * digs again before it sets out (the first time for an order; a later one counts as any trip). Both run in the 32 x 32
 * {@code mobility_field} with {@code skyAccess = true}.
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class ReconDirtGameTests {
    private ReconDirtGameTests() {
    }

    private static final String FIELD = HeroMobilityGameTests.FIELD;
    static final FactionType SIDE = ReconTripGameTests.SIDE, ENEMY = ReconTripGameTests.ENEMY;

    /**
     * {@code reconDirtDugRoundTheHomeArea}: our base in the middle of the field (centre (16, 2, 16), walls half 1, a home area
     * of 15), its storehouse empty, a scout with no dirt and an order to watch a settlement far to the east. The point its
     * dig is seeded at (12 blocks outside its walls toward the target, (29, 16)) lies in a sapling plot: grass with a sapling
     * every 3 blocks, so no cell of it may be dug (nothing is dug within 2 of a sapling), and the first search, which reaches
     * no cell west of x = 6, finds no patch. Open grass lies on the far side of home, north-west (x 2 to 5, z 5 to 12: off
     * the road strip that keeps the way out of the gates clear, 3 either side of the gates' line, where nothing is dug). The
     * scout must set out with dirt dug from that grass, every block it carries one cell of it, none of the plot touched.
     * Before this follow-up the first empty search ended the dig and it set out with none.
     */
    @GameTest(template = FIELD, timeoutTicks = 3000, batch = "recon_dirt_home_area", skyAccess = true)
    public static void reconDirtDugRoundTheHomeArea(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 1, 15, 3000, new BlockPos(14, 2, 16), new BlockPos(16, 2, 16));
        List<BlockPos> far = new ArrayList<>(), plot = new ArrayList<>();
        FactionNpc scout;
        try {
            ServerLevel level = h.getLevel();
            FactionState f = t.data.faction(SIDE);
            KnowledgeGameTests.keepRaidState(t, f);
            long now = level.getGameTime();
            t.data.startedAt = now; // the council's order window lies a raid interval away: it places no order of its own
            // the target: only its report and the order (its base record would hold 32 blocks round it as its land)
            BlockPos target = h.absolutePos(new BlockPos(16 + 160, 2, 16));
            KnowledgeGameTests.deliver(t, f, KnowledgeGameTests.delivered(Report.Kind.ENEMY_BASE, target, ENEMY, now, null, 0), now);
            f.reconOrders.add(new ReconOrder(target, ENEMY, Report.Kind.ENEMY_BASE, t.base.id, now, false));
            // the sapling plot toward the target, and the open grass on the far side, laid level with the field's floor
            for (int x = 20; x <= 31; x++) {
                for (int z = 4; z <= 28; z++) {
                    BlockPos floor = new BlockPos(x, 1, z);
                    grass(h, t, floor);
                    plot.add(floor);
                    if ((x - 20) % 3 == 0 && (z - 4) % 3 == 0) {
                        BlockPos sapling = floor.above();
                        h.setBlock(sapling, Blocks.OAK_SAPLING);
                    }
                }
            }
            for (int x = 2; x <= 5; x++) {
                for (int z = 5; z <= 12; z++) {
                    BlockPos floor = new BlockPos(x, 1, z);
                    grass(h, t, floor);
                    far.add(floor);
                }
            }
            t.onCleanup(() -> {
                for (int x = 18; x <= 31; x++) {
                    for (int z = 2; z <= 30; z++) {
                        for (int y = 2; y <= 16; y++) {
                            BlockPos p = new BlockPos(x, y, z);
                            if (!h.getBlockState(p).isAir()) {
                                h.setBlock(p, Blocks.AIR); // the saplings (and a tree one grew into)
                            }
                        }
                    }
                }
                AABB box = new AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(32, 24, 32);
                level.getEntitiesOfClass(ItemEntity.class, box).forEach(Entity::discard);
            });
            scout = t.npc(14, 16, NpcRole.SCOUT);
            scout.equip(new ItemStack(Items.IRON_SWORD)); // a scout's tool: without one it would go home for one now and then
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
        FactionNpc n = scout;
        boolean[] dug = {false};
        t.onEachTick(() -> {
            ScoutJob job = (ScoutJob) n.job();
            dug[0] |= job.stateName().equals("DIG");
            for (BlockPos c : plot) {
                t.assertTrue(h.getBlockState(c).is(Blocks.GRASS_BLOCK), "a cell of the sapling plot was dug: " + c);
            }
            if (!job.stateName().equals("OUTBOUND")) {
                return;
            }
            int taken = 0;
            for (BlockPos c : far) {
                if (!h.getBlockState(c).is(Blocks.GRASS_BLOCK)) {
                    taken++;
                }
            }
            int carried = ReconTripGameTests.dirtCarried(n);
            t.assertTrue(dug[0], "it set out without digging");
            t.assertTrue(taken > 0 && carried == taken, "it should set out with dirt dug on the far side of home: " + taken
                    + " cells dug there, " + carried + " carried");
            FactionClash.LOGGER.info("reconDirtDugRoundTheHomeArea: set out with {} dirt dug on the far side of home after {} ticks",
                    carried, h.getTick());
            t.succeed();
        });
    }

    /** Grass in place of the field's floor at {@code floor} (relative), stone under it; the cleanup puts the floor back. */
    private static void grass(GameTestHelper h, GameTestBases.Handle t, BlockPos floor) {
        BlockPos under = floor.below();
        BlockState was = h.getBlockState(under), top = h.getBlockState(floor);
        h.setBlock(under, Blocks.STONE); // a firm floor under the grass
        h.setBlock(floor, Blocks.GRASS_BLOCK);
        t.onCleanup(() -> {
            h.setBlock(floor, top);
            h.setBlock(under, was);
        });
    }

    /**
     * {@code reconDirtShortTripGivesItsOrderBack}: the recon field with a 14-high ring (nothing of the yard is seen from the
     * ground), no dirt in the storehouse or the scout's pack and no ground to dig in its home area of 5. Its first trip
     * cannot climb a block at the west side: it comes home, and at the station its order is given back and taken again,
     * the faction's report of the target left as it was (no recon, no failure, no side tried); it digs again before it sets
     * out. The order was given back once for want of dirt, so the second trip counts as any: both gate sides tried, no
     * good look, a blind recon and one failure.
     */
    @GameTest(template = FIELD, timeoutTicks = 6000, batch = "recon_dirt_short_trip", skyAccess = true)
    public static void reconDirtShortTripGivesItsOrderBack(GameTestHelper h) {
        ReconTripGameTests.Field fl = ReconTripGameTests.field(h, 6000, 14, true, true);
        GameTestBases.Handle t = fl.t();
        fl.scout().inventory().setItem(0, ItemStack.EMPTY); // no dirt carried, none stored
        UUID id = fl.scout().getUUID();
        long[] firstTaken = {-1};
        boolean[] out = {false}, back = {false}, dugAgain = {false};
        t.onEachTick(() -> {
            ReconOrder o = fl.order();
            String st = fl.job().stateName();
            if (firstTaken[0] < 0 && o.taken()) {
                firstTaken[0] = o.takenAt;
            }
            out[0] |= st.equals("OUTBOUND");
            Report kept = fl.kept();
            if (out[0] && !back[0] && (st.equals("HOME") || st.equals("DIG"))) {
                back[0] = true; // home from its first trip, past the station
                t.assertTrue(kept != null && kept.recon == null && kept.reconFailures == 0 && kept.reconFailedAt == 0
                                && kept.reconSidesTried == 0, "the target's report should be untouched: "
                                + (kept == null ? "none" : "recon " + kept.recon + ", failures " + kept.reconFailures + ", sides "
                                + kept.reconSidesTried));
                t.assertTrue(fl.f().reconOrders.contains(o) && id.equals(o.scout) && o.takenAt > firstTaken[0]
                        && o.reported == ReconRules.ScoutReport.NONE, "its order should be given back and taken again: " + o);
            }
            if (back[0] && st.equals("DIG")) {
                dugAgain[0] = true;
            }
            if (back[0] && kept != null && kept.reconFailures > 0) {
                t.assertTrue(dugAgain[0], "it set out again without digging");
                t.assertTrue(kept.reconFailures == 1 && kept.reconSidesTried == (Side.WEST.bit() | Side.EAST.bit()) && kept.recon == null,
                        "the second trip should count as any: failures " + kept.reconFailures + ", sides " + kept.reconSidesTried);
                t.succeed();
            }
        });
    }
}
