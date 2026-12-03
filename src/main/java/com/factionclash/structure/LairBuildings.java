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
     * Takes into the spire's plan, as roots, the roof cells under its plinth that are open now and were not roots yet (review
     * finding 5): the roof is read once when the spire begins, and a roof block broken after that would leave the plinth
     * above it nothing to grow on. A root, once planned, stays planned (it is a broken roof block the lair regrows). Returns
     * whether the plan changed; the caller updates the lair's record of it.
     */
    public static boolean rootSpire(ServerLevel level, LairBuilding spire) {
        if (spire.kind != LairBuilding.Kind.SPIRE) {
            return false;
        }
        if (spire.roots.length < 9) {
            spire.roots = java.util.Arrays.copyOf(spire.roots, 9);
        }
        boolean changed = false;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                int i = (x + 1) * 3 + (z + 1);
                BlockPos p = spire.origin.offset(x, LairPlans.ROOF_Y, z);
                if (spire.roots[i] == 0 && level.isLoaded(p) && open(level.getBlockState(p))) {
                    spire.roots[i] = 1;
                    changed = true;
                }
            }
        }
        return changed;
    }

    /**
     * Whether a monster at the spawn cell of a nest with its footprint's corner at {@code origin} (its floor) and its mouth
     * on side {@code mouth} can walk out of it now (design 3.2.2: "a zombie or a skeleton can walk out"; review findings 1
     * and 6): through the nest's inside to a mouth column, each 2 cells high with nothing it collides with (a cobweb slows
     * it, no more) and no lava, and on to the cell beyond that column on the nest's floor level, open the same 2 high, with
     * ground under it at most {@link LairRules#MOUTH_DROP} below (or water to swim in). A step up out of the mouth is no
     * way out: the nest's roof lies over the mouth, and a monster's jump needs that head room. Unloaded cells are no way.
     */
    public static boolean wayOut(ServerLevel level, BlockPos origin, LairRules.Side mouth) {
        int size = LairRules.NEST_SIZE, last = size - 1;
        int[] start = LairPlans.spawnCell();
        boolean[][] seen = new boolean[size][size];
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
        if (walkable(level, origin.offset(start[0], 0, start[2]))) {
            seen[start[0]][start[2]] = true;
            queue.add(new int[]{start[0], start[2]});
        }
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            if (LairPlans.inMouth(c[0], c[1], 0, mouth)) {
                BlockPos beyond = origin.offset(c[0] + mouth.dx, 0, c[1] + mouth.dz);
                if (walkable(level, beyond) && ground(level, beyond)) {
                    return true;
                }
            }
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int i = c[0] + d[0], j = c[1] + d[1];
                if (i < 0 || j < 0 || i > last || j > last || seen[i][j]) {
                    continue;
                }
                boolean inside = i >= 1 && i <= last - 1 && j >= 1 && j <= last - 1;
                if ((inside || LairPlans.inMouth(i, j, 0, mouth)) && walkable(level, origin.offset(i, 0, j))) {
                    seen[i][j] = true;
                    queue.add(new int[]{i, j});
                }
            }
        }
        return false;
    }

    /** Whether a monster fits at {@code feet}: it and the cell above loaded, with no collision shape and no lava. */
    private static boolean walkable(ServerLevel level, BlockPos feet) {
        return passable(level, feet) && passable(level, feet.above());
    }

    private static boolean passable(ServerLevel level, BlockPos p) {
        if (!level.isLoaded(p)) {
            return false;
        }
        BlockState s = level.getBlockState(p);
        return s.getCollisionShape(level, p).isEmpty() && !s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA);
    }

    /** Whether something to stand on (or water to swim in) lies at most {@link LairRules#MOUTH_DROP} below {@code feet}. */
    private static boolean ground(ServerLevel level, BlockPos feet) {
        for (int d = 1; d <= LairRules.MOUTH_DROP + 1; d++) {
            BlockPos p = feet.below(d);
            if (!level.isLoaded(p)) {
                return false;
            }
            BlockState s = level.getBlockState(p);
            if (s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) {
                return false;
            }
            if (!s.getCollisionShape(level, p).isEmpty() || s.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    /** Whether a monster bought into the working nest {@code nest} could walk out of it now ({@link #wayOut}). */
    public static boolean wayOut(ServerLevel level, LairBuilding nest) {
        return nest.kind == LairBuilding.Kind.NEST && nest.mouth != null && wayOut(level, nest.origin, nest.mouth);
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
