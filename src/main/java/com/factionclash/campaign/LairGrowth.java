package com.factionclash.campaign;

import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.structure.LairBuildings;
import com.factionclash.structure.LairBuildings.Placed;
import com.factionclash.work.BlockWork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * How a Hollow lair grows its buildings ({@code docs/design/lair_energy.md} 3.2, task T3). The Hollow has no builders:
 * a lair grows its watch spire and its nests by itself, one vanilla block at a time, as sculk spreads from a catalyst,
 * each grown block shown with sculk's soul particles and its spreading sound. Anyone breaks the blocks at their own
 * hardness and gets vanilla drops.
 *
 * <p>{@link #step} grows at most one block of a building: the first cell in plan order that is <b>missing</b> (air or a
 * replaceable plant, with no fluid) and can grow now: loaded, held by nobody (the builders' {@link BlockWork#obstructed},
 * or the whole cell for a block with no collision, the cobweb, so no one is caught in one), supported (a block with a
 * collision shape below it or beside it, its own or anyone's, or a cell of the same building held by someone else's block:
 * nothing grows floating) and able to stand there (the crown's lantern needs a block's top under it). A cell held by
 * someone else's block (a player's dirt or torch, fallen gravel, water) is left alone and is not missing: the lair has no
 * hands to clear it, and growth goes on with the next cell, round it (design 3.2: the column goes on above it; review
 * finding 2). A cell above the world's build limit is no part of the building (review finding 10). A broken block is
 * missing again and grows back in its own place. Each block costs {@link LairRules#BLOCK_COST}, paid as it grows. Once
 * nothing is missing the building is {@link LairBuilding#complete}.
 * </p>
 *
 * <p>Nothing grows with {@code war.lairEnergy} false, at a fallen lair (its buildings stay as ruins) or once the Hollow
 * has fallen. In task T3 nothing in a campaign calls {@link #begin} or {@link #step}: only GameTests place buildings, and
 * the lair's choice (tasks T4 to T6) decides when a lair grows.</p>
 */
public final class LairGrowth {
    /** Soul particles shown at a grown block (vanilla's sculk shows a few per spread). */
    public static final int PARTICLES = 6;

    private LairGrowth() {
    }

    /** What a growth step did. */
    public enum Result {
        /** One block grew, and was paid for. */
        GREW,
        /** Nothing of the building is missing (it is complete). */
        NOTHING_MISSING,
        /** Cells are missing but none can grow this period (held by someone, unloaded, or with nothing to grow on). */
        CANT_ACT,
        /** A cell could grow, but the lair cannot pay for it: it waits. */
        CANT_PAY,
        /** The lair grows nothing: the energy rules are off, the lair has fallen, or the Hollow has. */
        OFF
    }

    /** What a cell of a building is now. */
    public enum CellState { STANDING, MISSING, FOREIGN, UNLOADED }

    /**
     * A building as it stands: its record's name; its planned blocks and how many stand (roots aside); the cells missing
     * (roots included; a cell held by someone else's block is not missing); whether it is complete; whether a missing cell
     * can grow now, and the first such cell in plan order ({@code next}, or null); and how many bone blocks of the spire's
     * column stand (0 for a nest).
     */
    public record Survey(String name, int planned, int standing, int missing, int foreign, boolean complete, BlockPos next,
                         int column) {
        /** Whether a missing cell can grow this period. */
        public boolean canGrow() {
            return next != null;
        }

        /** The building as the lair's choice reads it ({@link LairView.Building}). */
        public LairView.Building building() {
            return new LairView.Building(name, planned, standing, missing, complete, canGrow());
        }
    }

    /** Whether the lair grows: the energy rules on, the lair standing, the Hollow not fallen. */
    public static boolean grows(CampaignData data, BaseState lair) {
        return LairEnergy.enabled() && !lair.destroyed && data.faction(FactionType.HOLLOW).alive;
    }

    /** The building of {@code lair} with the record name {@code name}, or null. */
    public static LairBuilding building(BaseState lair, String name) {
        for (LairBuilding b : lair.lairBuildings) {
            if (b.name().equals(name)) {
                return b;
            }
        }
        return null;
    }

    /** The quadrants' inner edge for this lair: {@link LairRules#QUADRANT_MIN}, or a GameTest's own. */
    public static int quadrantMin(BaseState lair) {
        return lair.testGround != null ? lair.testGround[0] : LairRules.QUADRANT_MIN;
    }

    /** The radius of this lair's ground for its nests: {@link LairRules#GROUND}, or a GameTest's own. */
    public static int groundRadius(BaseState lair) {
        return lair.testGround != null ? lair.testGround[1] : LairRules.GROUND;
    }

    /**
     * Begins a building: records it in the lair's {@link BaseState#lairBuildings} and its plan in the lair's
     * {@link BaseState#structures} (from now on workers, fighters and stuck NPCs leave its cells alone, as every faction's
     * plan). Refused (false) for a second spire, a spire away from the heart, a third nest, a second nest in a quadrant,
     * or a nest whose footprint is not wholly in its diagonal quadrant on the lair's ground ({@link LairRules#fits}).
     */
    public static boolean begin(CampaignData data, BaseState lair, LairBuilding b) {
        if (lair.kind != BaseState.Kind.LAIR || building(lair, b.name()) != null) {
            return false;
        }
        if (b.kind == LairBuilding.Kind.SPIRE) {
            if (!b.origin.equals(lair.center)) {
                return false;
            }
        } else {
            long nests = lair.lairBuildings.stream().filter(x -> x.kind == LairBuilding.Kind.NEST).count();
            LairRules.Origin rel = new LairRules.Origin(b.origin.getX() - lair.center.getX(), b.origin.getZ() - lair.center.getZ());
            if (nests >= LairRules.NEST_MAX || b.quadrant == null || b.mouth == null
                    || !LairRules.fits(b.quadrant, rel, quadrantMin(lair), groundRadius(lair))) {
                return false;
            }
        }
        lair.lairBuildings.add(b);
        lair.structures.removeIf(r -> b.name().equals(r.name));
        lair.structures.add(LairBuildings.record(b));
        lair.invalidatePlanIndex();
        data.setDirty();
        return true;
    }

    /** What the cell is now: the planned block standing, missing (open), held by someone else's block, or unloaded. */
    public static CellState state(ServerLevel level, Placed c) {
        if (!level.isLoaded(c.pos())) {
            return CellState.UNLOADED;
        }
        BlockState s = level.getBlockState(c.pos());
        if (s.is(c.state().getBlock())) {
            return CellState.STANDING;
        }
        return LairBuildings.open(s) ? CellState.MISSING : CellState.FOREIGN;
    }

    /** Whether something living stands where the block would grow (for a block with no collision, anywhere in its cell). */
    public static boolean held(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getCollisionShape(level, pos).isEmpty()) {
            return BlockWork.obstructed(level, pos, state, null);
        }
        return !level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(pos), e -> e.isAlive() && e.blocksBuilding).isEmpty();
    }

    /** Whether a block at {@code pos} would rest on or beside a block with a collision shape (its own or anyone's). */
    public static boolean supported(ServerLevel level, BlockPos pos) {
        return supported(level, pos, java.util.Set.of());
    }

    /**
     * Whether a block at {@code pos} would rest on or beside a block with a collision shape (its own or anyone's), or on or
     * beside one of {@code held}: the cells of its own building that someone else's block holds (a torch, a sign, water).
     * Such a cell stands in for the planned block, so the building grows round it (design 3.2, review finding 2): the
     * spire's column goes on above a torch on its plinth as it does above a player's dirt.
     */
    public static boolean supported(ServerLevel level, BlockPos pos, java.util.Set<BlockPos> held) {
        for (Direction d : new Direction[]{Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            BlockPos n = pos.relative(d);
            if (held.contains(n) || level.isLoaded(n) && !level.getBlockState(n).getCollisionShape(level, n).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Whether a missing cell can grow now: held by nobody, supported, and its block can stand there. */
    public static boolean growable(ServerLevel level, Placed c) {
        return growable(level, c, java.util.Set.of());
    }

    /**
     * Whether a missing cell can grow now, {@code held} being the cells of its building held by someone else's block
     * ({@link #supported(ServerLevel, BlockPos, java.util.Set)}): held by nobody, supported, and its block able to stand
     * there (a soul lantern needs a block's top under it: on a torch it would drop at once, its energy spent for nothing).
     */
    public static boolean growable(ServerLevel level, Placed c, java.util.Set<BlockPos> held) {
        return !held(level, c.pos(), c.state()) && supported(level, c.pos(), held) && c.state().canSurvive(level, c.pos());
    }

    /**
     * The building as it stands now. A survey that finds nothing missing marks the building {@link LairBuilding#complete}
     * (for good: a complete building that loses blocks is repaired first, design 3.2.5).
     */
    public static Survey survey(ServerLevel level, CampaignData data, BaseState lair, LairBuilding b) {
        if (b.kind == LairBuilding.Kind.SPIRE && LairBuildings.rootSpire(level, b) && lair != null) {
            // the roof under the plinth broken since the spire began: its holes are roots now (review finding 5)
            lair.structures.removeIf(r -> b.name().equals(r.name));
            lair.structures.add(LairBuildings.record(b));
            lair.invalidatePlanIndex();
            if (data != null) {
                data.setDirty();
            }
        }
        Survey s = peek(level, b);
        if (s.missing() == 0 && !b.complete) {
            b.complete = true;
            if (data != null) {
                data.setDirty();
            }
        }
        return new Survey(s.name(), s.planned(), s.standing(), s.missing(), s.foreign(), b.complete, s.next(), s.column());
    }

    /**
     * The building as it stands now, changing nothing (for the dump, task T7): as {@link #survey}, but a building found
     * with nothing missing is not marked complete; {@link Survey#complete} is the record's own flag.
     */
    public static Survey peek(ServerLevel level, LairBuilding b) {
        List<Placed> cells = new java.util.ArrayList<>();
        for (Placed c : LairBuildings.cells(b)) {
            if (!level.isOutsideBuildHeight(c.pos())) { // a cell that cannot exist is no part of it (review finding 10)
                cells.add(c);
            }
        }
        CellState[] states = new CellState[cells.size()];
        java.util.Set<BlockPos> held = new java.util.HashSet<>();
        for (int i = 0; i < cells.size(); i++) {
            states[i] = state(level, cells.get(i));
            if (states[i] == CellState.FOREIGN) {
                held.add(cells.get(i).pos());
            }
        }
        int planned = 0, standing = 0, missing = 0, foreign = 0, column = 0;
        BlockPos next = null;
        for (int i = 0; i < cells.size(); i++) {
            Placed c = cells.get(i);
            if (c.counts()) {
                planned++;
            }
            CellState st = states[i];
            switch (st) {
                case STANDING -> {
                    if (c.counts()) {
                        standing++;
                    }
                    if (c.part() == com.factionclash.logic.campaign.LairPlans.Part.COLUMN) {
                        column++;
                    }
                }
                case FOREIGN -> foreign++;
                case MISSING, UNLOADED -> {
                    missing++;
                    if (next == null && st == CellState.MISSING && growable(level, c, held)) {
                        next = c.pos();
                    }
                }
            }
        }
        return new Survey(b.name(), planned, standing, missing, foreign, b.complete, next, column);
    }

    /**
     * Grows at most one block of {@code b}: the first missing cell in plan order that can grow now, paid
     * {@link LairRules#BLOCK_COST}, with the sculk's particles and sound. Can't act before can't pay: with nothing that
     * can grow this period it returns {@link Result#CANT_ACT} whatever the energy; with a cell that could grow and too
     * little energy, {@link Result#CANT_PAY}, and nothing grows or is paid. The caller keeps the cadence (one block per
     * director period, design 3.2).
     */
    public static Result step(ServerLevel level, CampaignData data, BaseState lair, LairBuilding b) {
        if (!grows(data, lair)) {
            return Result.OFF;
        }
        Survey s = survey(level, data, lair, b);
        if (s.missing() == 0) {
            return Result.NOTHING_MISSING;
        }
        if (s.next() == null) {
            return Result.CANT_ACT;
        }
        if (!LairRules.affords(lair.lairEnergy, LairRules.BLOCK_COST)) {
            return Result.CANT_PAY;
        }
        Placed cell = null;
        for (Placed c : LairBuildings.cells(b)) {
            if (c.pos().equals(s.next())) {
                cell = c;
                break;
            }
        }
        grow(level, cell);
        LairEnergy.add(data, lair, -LairRules.BLOCK_COST);
        if (s.missing() == 1 && !b.complete) {
            b.complete = true;
            data.setDirty();
        }
        return Result.GREW;
    }

    /** Places the cell's block (shaped to its neighbours, as a placed block is), with the sculk's particles and sound. */
    private static void grow(ServerLevel level, Placed c) {
        BlockPos p = c.pos();
        BlockState s = Block.updateFromNeighbourShapes(c.state(), level, p);
        level.setBlock(p, s, Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.SCULK_SOUL, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, PARTICLES, 0.3, 0.3, 0.3, 0.0);
        level.playSound(null, p, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
