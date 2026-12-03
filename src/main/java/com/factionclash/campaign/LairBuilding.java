package com.factionclash.campaign;

import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairView;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.Arrays;
import java.util.List;

/**
 * A building a Hollow lair grows ({@code docs/design/lair_energy.md} 3.2.4, task T3), saved in
 * {@link BaseState#lairBuildings}: what it is (the watch spire or a nest), where (its origin, and a nest's quadrant and
 * mouth), the roots it was planned with, and whether every growable cell of it once stood ({@link #complete}). Its plan is
 * {@link LairPlans}' cells from this record ({@link #plan}); the block states and the lair's
 * {@link StructureRecord} come from {@code structure/LairBuildings}.
 */
public final class LairBuilding {
    /** What a lair grows. */
    public enum Kind { SPIRE, NEST }

    public Kind kind = Kind.SPIRE;
    /** A nest's quadrant (null for the spire). */
    public LairRules.Quadrant quadrant;
    /**
     * Where its plan starts: for the spire the heart (the lair's centre); for a nest the corner of its footprint with the
     * least x and z, at the nest's floor (its y = 0).
     */
    public BlockPos origin = BlockPos.ZERO;
    /** A nest's mouth (null for the spire). */
    public LairRules.Side mouth;
    /**
     * The roots it was planned with. The spire: 9 flags, {@code roots[(x + 1) * 3 + (z + 1)]} 1 for each roof cell under
     * the plinth that was a hole when the spire was begun. A nest: 25 depths, {@code roots[i * 5 + j]} coarse dirt blocks
     * under footprint cell (i, j). Empty: none.
     */
    public int[] roots = new int[0];
    /** Every growable cell of it once stood (design 3.2.5: a complete building that loses blocks is repaired first). */
    public boolean complete;

    /** Its record's name: {@code hollow_spire}, or {@code hollow_nest_<quadrant>}. */
    public String name() {
        return kind == Kind.SPIRE ? LairView.SPIRE : LairView.nestName(quadrant);
    }

    /** Its plan from {@link #origin}, in growth order (roots first). */
    public List<LairPlans.Cell> plan() {
        if (kind == Kind.SPIRE) {
            boolean[][] holes = new boolean[3][3];
            for (int i = 0; i < 9 && i < roots.length; i++) {
                holes[i / 3][i % 3] = roots[i] > 0;
            }
            return LairPlans.spire(holes);
        }
        int[] depths = new int[LairRules.NEST_SIZE * LairRules.NEST_SIZE];
        System.arraycopy(roots, 0, depths, 0, Math.min(roots.length, depths.length));
        return LairPlans.nest(mouth, depths);
    }

    /** The watch spire on the roof over {@code heart}, with roots in the roof holes {@code holes[x + 1][z + 1]}. */
    public static LairBuilding spire(BlockPos heart, boolean[][] holes) {
        LairBuilding b = new LairBuilding();
        b.kind = Kind.SPIRE;
        b.origin = heart.immutable();
        b.roots = new int[9];
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                b.roots[x * 3 + z] = holes != null && holes[x][z] ? 1 : 0;
            }
        }
        return b;
    }

    /** A nest in {@code quadrant} with its footprint's corner at {@code origin}, its mouth and its roots (25 depths). */
    public static LairBuilding nest(LairRules.Quadrant quadrant, BlockPos origin, LairRules.Side mouth, int[] roots) {
        LairBuilding b = new LairBuilding();
        b.kind = Kind.NEST;
        b.quadrant = quadrant;
        b.origin = origin.immutable();
        b.mouth = mouth;
        b.roots = roots == null ? new int[LairRules.NEST_SIZE * LairRules.NEST_SIZE] : roots.clone();
        return b;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("kind", kind.name());
        if (quadrant != null) {
            t.putString("quadrant", quadrant.name());
        }
        t.putLong("origin", origin.asLong());
        if (mouth != null) {
            t.putString("mouth", mouth.name());
        }
        t.putIntArray("roots", roots);
        t.putBoolean("complete", complete);
        return t;
    }

    /** A saved building, or null for one this version cannot read (an unknown kind, a nest without its quadrant or mouth). */
    public static LairBuilding load(CompoundTag t) {
        LairBuilding b = new LairBuilding();
        try {
            b.kind = Kind.valueOf(t.getString("kind"));
            b.quadrant = t.contains("quadrant") ? LairRules.Quadrant.valueOf(t.getString("quadrant")) : null;
            b.mouth = t.contains("mouth") ? LairRules.Side.valueOf(t.getString("mouth")) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (b.kind == Kind.NEST && (b.quadrant == null || b.mouth == null)) {
            return null;
        }
        b.origin = BlockPos.of(t.getLong("origin"));
        b.roots = t.getIntArray("roots");
        b.complete = t.getBoolean("complete");
        return b;
    }

    /** The same building: kind, quadrant, origin, mouth, roots and {@link #complete}. */
    public boolean same(LairBuilding o) {
        return o != null && kind == o.kind && quadrant == o.quadrant && origin.equals(o.origin) && mouth == o.mouth
                && Arrays.equals(roots, o.roots) && complete == o.complete;
    }

    @Override
    public String toString() {
        return name() + " at " + origin.toShortString() + (complete ? " (complete)" : "");
    }
}
