package com.factionclash.logic.campaign;

import java.util.ArrayList;
import java.util.List;

/**
 * What a Hollow lair's choice reads ({@code docs/design/lair_energy.md} 4.2): only the lair's own. Its energy; its
 * monsters (by kind those living and loaded, and how many away it has not missed yet); its cap ({@link LairRules#cap}); its range
 * ({@link LairRules#range}) and whether it senses a settlement ({@link LairRules#nearestSensed}); whether it is
 * threatened ({@link LairRules#threatened}); its buildings; and what the world allows this period, which the
 * world-reading side fills in so the choice itself stays pure: whether this period is a spawn tick (one in four,
 * {@link LairRules#onPulse}), whether the difficulty is peaceful, and whether any spawn point has a free spawn cell (the
 * cell and the one above it hold no solid block and no fluid, and nobody stands there).
 *
 * <p>{@code spire} is never null: a spire not begun yet is a {@link Building} with nothing standing. {@code nests} are
 * the nests begun (at most {@link LairRules#NEST_MAX}). {@code nestSite} is the next nest's site when a quadrant has one
 * and no nest stands there yet, else null. A view built with nothing set is a lair with none of the energy keys saved (an
 * old save's lair, design 6.7): energy 0, no buildings, a range of 96.</p>
 */
public record LairView(int energy, int zombies, int skeletons, int away, int cap, int range, boolean sensed,
                       boolean threatened, boolean spawnTick, boolean peaceful, boolean freeSpawnCell, Building spire,
                       List<Building> nests, Building nestSite) {
    public LairView {
        nests = List.copyOf(nests);
    }

    /**
     * The lair's monsters: those in the level by kind, and {@code away}, those it still counts that are not in the level
     * (a raider away in an unloaded place, not yet missed: design 3.3), whose kind it does not see. The cap counts them
     * all; the next kind comes from the ones in the level (task T4).
     */
    public int monsters() {
        return zombies + skeletons + away;
    }

    /**
     * One building as the choice reads it: its record's {@code name} ({@code hollow_spire}, {@code hollow_nest_ne} and so
     * on); its {@code planned} blocks (roots aside) and how many of them {@code standing}; the growable cells it is
     * {@code missing} (roots included; a cell held by someone else's block is not missing: the lair has no hands to clear
     * it); whether it is {@code complete} (every growable cell once stood); and whether any missing cell {@code canGrow}
     * this period (not held by an entity or in an unloaded chunk, and supported).
     */
    public record Building(String name, int planned, int standing, int missing, boolean complete, boolean canGrow) {
        /** Whether it has been begun: something stands, or it was once whole. */
        public boolean begun() {
            return standing > 0 || complete;
        }

        /** Whether the lair can grow a block of it this period. */
        public boolean growable() {
            return missing > 0 && canGrow;
        }

        /** Whether it works as a nest ({@link LairRules#nestWorks}). */
        public boolean works() {
            return LairRules.nestWorks(standing);
        }

        /** A building not begun: nothing stands, every block missing, and growable this period. */
        public static Building unbegun(String name, int planned) {
            return new Building(name, planned, 0, planned, false, true);
        }
    }

    /** The record name of the spire. */
    public static final String SPIRE = "hollow_spire";

    /** The record name of the nest in {@code q}. */
    public static String nestName(LairRules.Quadrant q) {
        return "hollow_nest_" + q.id();
    }

    /** A builder whose every field starts at what a lair with none of the energy keys saved reads. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a view; unset fields keep an old save's lair's values (and a base cap of 5, the default {@code lairBaseCap}). */
    public static final class Builder {
        private int energy;
        private int zombies;
        private int skeletons;
        private int away;
        private int cap = 5;
        private int range = LairRules.range(LairRules.DEFAULT_DETECT_BASE, LairRules.DEFAULT_DETECT_MAX, 0);
        private boolean sensed;
        private boolean threatened;
        private boolean spawnTick;
        private boolean peaceful;
        private boolean freeSpawnCell = true;
        private Building spire = Building.unbegun(SPIRE, LairPlans.SPIRE_BLOCKS);
        private final List<Building> nests = new ArrayList<>();
        private Building nestSite;

        private Builder() {
        }

        public Builder energy(int v) {
            energy = v;
            return this;
        }

        public Builder monsters(int zombies, int skeletons) {
            this.zombies = zombies;
            this.skeletons = skeletons;
            return this;
        }

        /** Monsters the lair counts that are not in the level (their kind unseen). */
        public Builder away(int v) {
            away = v;
            return this;
        }

        public Builder cap(int v) {
            cap = v;
            return this;
        }

        public Builder range(int v) {
            range = v;
            return this;
        }

        public Builder sensed(boolean v) {
            sensed = v;
            return this;
        }

        public Builder threatened(boolean v) {
            threatened = v;
            return this;
        }

        public Builder spawnTick(boolean v) {
            spawnTick = v;
            return this;
        }

        public Builder peaceful(boolean v) {
            peaceful = v;
            return this;
        }

        public Builder freeSpawnCell(boolean v) {
            freeSpawnCell = v;
            return this;
        }

        public Builder spire(Building v) {
            spire = v;
            return this;
        }

        public Builder nest(Building v) {
            nests.add(v);
            return this;
        }

        public Builder nestSite(Building v) {
            nestSite = v;
            return this;
        }

        public LairView build() {
            return new LairView(energy, zombies, skeletons, away, cap, range, sensed, threatened, spawnTick, peaceful, freeSpawnCell,
                    spire, nests, nestSite);
        }
    }
}
