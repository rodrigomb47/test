package com.factionclash.campaign;

import com.factionclash.config.FCConfig;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairRules.Origin;
import com.factionclash.logic.campaign.LairRules.Quadrant;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.structure.LairBuildings;
import com.factionclash.work.WorkSafety;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Where a Hollow lair's next nest may go ({@code docs/design/lair_energy.md} 3.2.3, task T4): the world-reading side of
 * {@link LairRules}' site rules. A nest's origin is valid when its 5 x 5 footprint lies in one diagonal quadrant on the
 * lair's ground ({@link LairRules#origins}, 34 per quadrant), on ground whose height varies by at most
 * {@link LairRules#SITE_SPREAD} and lies within {@link LairRules#SITE_DEPTH} of the hall's ground, with every cell from
 * the ground up to the nest's roof open (air or a replaceable plant, no fluid) and no fluid in the ground under it; when
 * no cell is in any base's plan or in another base's land plus 8 ({@link BaseZones#inForeignArea}); when every footprint
 * column lies more than the settlement clearance ({@link LairRules#clearance}: the largest configured work radius plus 8)
 * from every standing settlement's centre and more than {@link LairRules#WORKPLACE_MARGIN} from every standing base's
 * workplace record; and on the map ({@link MapBounds}, margin {@link LairRules#MAP_MARGIN}). Of the valid origins the
 * best by {@link LairRules#SITE_ORDER} (the least spread, then the nearest the centre).
 *
 * <p>{@link #search} reads one quadrant per director period, in the fixed order north-east, south-east, south-west,
 * north-west, skipping a quadrant that holds a nest and one still barren. A quadrant with no valid origin is barren for
 * {@link LairRules#BARREN_TICKS} (a day, saved in {@link BaseState#barrenQuadrants}); one with a column in an unloaded
 * chunk is not searched this period (never barren for that). The site found waits in {@link BaseState#nestSite} until
 * the lair begins its nest there, when it is checked again ({@link #recheck}).</p>
 */
public final class LairSites {
    /** The margin round another base's land, as the workers keep (lair_energy.md 3.2.3 rule 4). */
    public static final int LAND_MARGIN = 8;

    private LairSites() {
    }

    /** A valid site: its quadrant, the nest's origin in the world (the footprint's corner with the least x and z, at its floor), its spread. */
    public record Found(Quadrant quadrant, BlockPos origin, int spread) {
        /** The record name of the nest it would hold. */
        public String name() {
            return LairView.nestName(quadrant);
        }
    }

    /** What a search of one quadrant did. */
    public enum Outcome {
        /** A site was found and kept in {@link BaseState#nestSite}. */
        FOUND,
        /** No origin was valid: the quadrant is barren for a day. */
        BARREN,
        /** A footprint column lay in an unloaded chunk: nothing decided this period. */
        NOT_SEARCHED,
        /** No quadrant is left to search (each holds a nest or is barren). */
        NONE
    }

    /** The settlement clearance with the configured radii (72 with the defaults). */
    public static int clearance() {
        return LairRules.clearance(FCConfig.MINE_SITE_RADIUS.get(), FCConfig.FOREST_RADIUS.get(), FCConfig.FISHING_RADIUS.get(),
                FCConfig.HOME_AREA_RADIUS.get());
    }

    /** Whether quadrant {@code q} of {@code lair} is barren at {@code now}. */
    public static boolean barren(BaseState lair, Quadrant q, long now) {
        Long until = lair.barrenQuadrants.get(q);
        return until != null && now < until;
    }

    /** The quadrant the lair searches next at {@code now}: the first in order with no nest that is not barren; null for none. */
    public static Quadrant next(BaseState lair, long now) {
        for (Quadrant q : Quadrant.values()) {
            if (LairGrowth.building(lair, LairView.nestName(q)) == null && !barren(lair, q, now)) {
                return q;
            }
        }
        return null;
    }

    /**
     * One period of the search: the next quadrant's origins are read; the best valid one becomes the lair's
     * {@link BaseState#nestSite}, or the quadrant is barren for a day.
     */
    public static Outcome search(ServerLevel level, CampaignData data, BaseState lair, long now) {
        Quadrant q = next(lair, now);
        if (q == null) {
            return Outcome.NONE;
        }
        Found best = null;
        LairRules.Site bestSite = null;
        boolean unloaded = false;
        for (Origin o : LairRules.origins(q, LairGrowth.quadrantMin(lair), LairGrowth.groundRadius(lair))) {
            Eval e = evaluate(level, data, lair, q, o);
            if (e.unloaded) {
                unloaded = true;
            } else if (e.found != null) {
                LairRules.Site s = new LairRules.Site(q, o, e.found.spread());
                if (bestSite == null || LairRules.SITE_ORDER.compare(s, bestSite) < 0) {
                    bestSite = s;
                    best = e.found;
                }
            }
        }
        if (best != null) {
            lair.nestSite = best;
            if (lair.barrenQuadrants.remove(q) != null) {
                data.setDirty();
            }
            return Outcome.FOUND;
        }
        if (unloaded) {
            return Outcome.NOT_SEARCHED;
        }
        lair.barrenQuadrants.put(q, now + LairRules.BARREN_TICKS);
        data.setDirty();
        return Outcome.BARREN;
    }

    /** The site {@code f} as it is now (its floor read again), or null when it is no longer valid. */
    public static Found recheck(ServerLevel level, CampaignData data, BaseState lair, Found f) {
        Origin o = new Origin(f.origin().getX() - lair.center.getX(), f.origin().getZ() - lair.center.getZ());
        if (!LairRules.fits(f.quadrant(), o, LairGrowth.quadrantMin(lair), LairGrowth.groundRadius(lair))) {
            return null;
        }
        return evaluate(level, data, lair, f.quadrant(), o).found;
    }

    /** An origin's evaluation: the site, or null when it is not valid; {@code unloaded} when a column could not be read. */
    record Eval(Found found, boolean unloaded) {
        static final Eval NO = new Eval(null, false);
        static final Eval UNLOADED = new Eval(null, true);
    }

    /**
     * Whether the origin {@code o} (from the lair's centre) in {@code q} makes a valid site now (lair_energy.md 3.2.3), a
     * monster able to walk out of its mouth ({@link LairBuildings#wayOut}, review finding 1).
     */
    static Eval evaluate(ServerLevel level, CampaignData data, BaseState lair, Quadrant q, Origin o) {
        int size = LairRules.NEST_SIZE;
        int x0 = lair.center.getX() + o.x(), z0 = lair.center.getZ() + o.z();
        int[] grounds = new int[size * size];
        int clearance = clearance();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = x0 + i, z = z0 + j;
                if (!level.isLoaded(new BlockPos(x, lair.center.getY(), z))) {
                    return Eval.UNLOADED;
                }
                if (!MapBounds.inside(data, x, z, LairRules.MAP_MARGIN) || !clearOfSettlementsAndWork(data, x, z, clearance)) {
                    return Eval.NO;
                }
                int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                if (!level.getBlockState(new BlockPos(x, ground, z)).getFluidState().isEmpty()) {
                    return Eval.NO; // water or lava under the footprint
                }
                grounds[i * size + j] = ground;
            }
        }
        if (!LairRules.groundAccepted(grounds, lair.center.getY() - 1)) {
            return Eval.NO;
        }
        int floor = LairRules.nestFloor(grounds);
        int roof = floor + 2;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                for (int y = grounds[i * size + j] + 1; y <= roof; y++) {
                    BlockPos p = new BlockPos(x0 + i, y, z0 + j);
                    BlockState s = level.getBlockState(p);
                    if (!LairBuildings.open(s) || WorkSafety.planned(data, p) || BaseZones.inForeignArea(data, lair.id, p, LAND_MARGIN)) {
                        return Eval.NO;
                    }
                }
            }
        }
        // a way out of its mouth (design 3.2.2, review finding 1): ground that rises toward the hall would shut it
        BlockPos origin = new BlockPos(x0, floor, z0);
        for (int[] c : new int[][]{{-1, -1}, {-1, size}, {size, -1}, {size, size}}) {
            if (!level.isLoaded(origin.offset(c[0], 0, c[1]))) {
                return Eval.UNLOADED;
            }
        }
        if (!LairBuildings.wayOut(level, origin, LairRules.mouth(q, o))) {
            return Eval.NO;
        }
        return new Eval(new Found(q, origin, LairRules.spread(grounds)), false);
    }

    /**
     * Whether a footprint column lies more than {@code clearance} (Chebyshev) from every standing settlement's centre, and
     * more than {@link LairRules#WORKPLACE_MARGIN} from every workplace record of a standing base.
     */
    static boolean clearOfSettlementsAndWork(CampaignData data, int x, int z, int clearance) {
        for (BaseState b : data.bases.values()) {
            if (b.isSettlement() && !b.destroyed && b.center != null
                    && !LairRules.clearOf(x, z, b.center.getX(), b.center.getZ(), clearance)) {
                return false;
            }
        }
        for (WorkplaceState w : data.workplaces.values()) {
            BaseState owner = data.base(w.baseId);
            if (owner != null && !owner.destroyed && w.origin != null
                    && !LairRules.clearOf(x, z, w.origin.getX(), w.origin.getZ(), LairRules.WORKPLACE_MARGIN)) {
                return false;
            }
        }
        return true;
    }
}
