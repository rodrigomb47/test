package com.factionclash.structure;

import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.StructureRecord;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The buildings a Hollow lair grows, in the world ({@code docs/design/lair_energy.md} 3.2.1, 3.2.2 and 3.2.4, task T3):
 * {@link LairPlans}' cells placed from a {@link LairBuilding}'s origin with their vanilla block states, the building's
 * {@link StructureRecord} (the lair's plan, so workers, fighters and stuck NPCs leave its cells alone as they leave every
 * faction's plan), and the two kinds read from the world when they are begun: the spire with roots in the roof's holes
 * under its plinth, a nest with its mouth towards the hall and roots under the footprint's low columns.
 */
public final class LairBuildings {
    private LairBuildings() {
    }

    /** A planned cell in the world: where, which vanilla block, and what part of its building. */
    public record Placed(BlockPos pos, BlockState state, LairPlans.Part part) {
        /** Whether it counts toward the building's planned blocks (every part but a root). */
        public boolean counts() {
            return part != LairPlans.Part.ROOT;
        }
    }

    /** The vanilla block state of a plan's block (the spire's column of bone blocks stands on its Y axis, their default). */
    public static BlockState state(LairPlans.Block block) {
        return switch (block) {
            case MOSSY_COBBLESTONE -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case COBBLED_DEEPSLATE -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            case BONE_BLOCK -> Blocks.BONE_BLOCK.defaultBlockState();
            case MOSSY_COBBLESTONE_WALL -> Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState();
            case SOUL_LANTERN -> Blocks.SOUL_LANTERN.defaultBlockState();
            case COARSE_DIRT -> Blocks.COARSE_DIRT.defaultBlockState();
            case COBWEB -> Blocks.COBWEB.defaultBlockState();
        };
    }

    /** The building's cells in the world, in growth order (roots first). */
    public static List<Placed> cells(LairBuilding b) {
        List<Placed> out = new ArrayList<>();
        for (LairPlans.Cell c : b.plan()) {
            out.add(new Placed(b.origin.offset(c.x(), c.y(), c.z()), state(c.block()), c.part()));
        }
        return out;
    }

    /** The building's plan as a structure record of the lair, its positions in growth order. */
    public static StructureRecord record(LairBuilding b) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        for (Placed p : cells(b)) {
            blocks.put(p.pos(), p.state());
        }
        return StructureRecord.of(b.name(), blocks);
    }

    /** Whether {@code r} holds exactly the building's plan: the same positions in the same order, the same blocks. */
    public static boolean matches(StructureRecord r, LairBuilding b) {
        List<Placed> cells = cells(b);
        if (r == null || !b.name().equals(r.name) || r.size() != cells.size()) {
            return false;
        }
        for (int i = 0; i < r.size(); i++) {
            if (r.positions[i] != cells.get(i).pos().asLong() || r.state(i).getBlock() != cells.get(i).state().getBlock()) {
                return false;
            }
        }
        return true;
    }

    /** Whether a record is one of a lair's buildings ({@code hollow_spire}, {@code hollow_nest_...}). */
    public static boolean lairRecord(StructureRecord r) {
        return r != null && r.name != null && r.name.startsWith("hollow_");
    }

    /**
     * Makes the lair's plan agree with its buildings (on load: the plans are regenerated from the {@link LairBuilding}s
     * only to check them): a building's record that is missing or differs is made again from the building, and a
     * {@code hollow_} record with no building is dropped. Returns whether anything changed.
     */
    public static boolean restore(BaseState lair) {
        boolean changed = false;
        List<String> names = new ArrayList<>();
        for (LairBuilding b : lair.lairBuildings) {
            names.add(b.name());
        }
        changed |= lair.structures.removeIf(r -> lairRecord(r) && !names.contains(r.name));
        for (LairBuilding b : lair.lairBuildings) {
            StructureRecord have = null;
            for (StructureRecord r : lair.structures) {
                if (b.name().equals(r.name)) {
                    have = r;
                    break;
                }
            }
            if (!matches(have, b)) {
                lair.structures.removeIf(r -> b.name().equals(r.name));
                lair.structures.add(record(b));
                changed = true;
            }
        }
        if (changed) {
            lair.invalidatePlanIndex();
        }
        return changed;
    }

    /** Whether a cell is open for a block to grow in: air or a replaceable plant or snow layer, with no fluid. */
    public static boolean open(BlockState s) {
        return (s.isAir() || s.canBeReplaced()) && s.getFluidState().isEmpty();
    }

    /**
     * The watch spire of {@code lair}, as it would be begun now: on the hall's roof over the heart, with a root in every
     * roof cell under the plinth that is open (one of the hall's random roof holes, or a roof block someone broke).
     */
    public static LairBuilding spire(ServerLevel level, BaseState lair) {
        BlockPos heart = lair.center;
        boolean[][] holes = new boolean[3][3];
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                holes[x + 1][z + 1] = open(level.getBlockState(heart.offset(x, LairPlans.ROOF_Y, z)));
            }
        }
        return LairBuilding.spire(heart, holes);
    }

    /**
     * A nest of {@code lair} in quadrant {@code q} with its footprint's corner at {@code origin} (its floor), as it would be
     * begun now: its mouth on the side towards the hall ({@link LairRules#mouth}), and under each footprint column as many
     * roots as there are open cells between the floor and the ground, at most {@link LairRules#SITE_SPREAD}.
     */
    public static LairBuilding nest(ServerLevel level, BaseState lair, LairRules.Quadrant q, BlockPos origin) {
        int size = LairRules.NEST_SIZE;
        int[] roots = new int[size * size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int depth = 0;
                while (depth < LairRules.SITE_SPREAD && open(level.getBlockState(origin.offset(i, -depth - 1, j)))) {
                    depth++;
                }
                roots[i * size + j] = depth;
            }
        }
        LairRules.Origin rel = new LairRules.Origin(origin.getX() - lair.center.getX(), origin.getZ() - lair.center.getZ());
        return LairBuilding.nest(q, origin, LairRules.mouth(q, rel), roots);
    }
}
