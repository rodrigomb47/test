package com.factionclash.logic.campaign;

import com.factionclash.logic.campaign.LairRules.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * The plans of the buildings a Hollow lair grows ({@code docs/design/lair_energy.md} 3.2.1 and 3.2.2): the watch spire on
 * the hall's roof and a nest in a diagonal quadrant, each as its cells in the order they grow, with each cell's part and
 * vanilla block. Pure geometry, no Minecraft classes: the game maps {@link Block} to its block states (task T3,
 * {@code structure/LairBuildings}). Every block is vanilla, broken by anyone at its own hardness with its vanilla drops.
 */
public final class LairPlans {
    private LairPlans() {
    }

    /** What a cell is part of. Roots fill what lies under a building and do not count toward its blocks. */
    public enum Part {
        ROOT, PLINTH, COLUMN, RIB, CROWN, WALL, ROOF, COBWEB
    }

    /** The vanilla block a cell grows. */
    public enum Block {
        MOSSY_COBBLESTONE, COBBLED_DEEPSLATE, BONE_BLOCK, MOSSY_COBBLESTONE_WALL, SOUL_LANTERN, COARSE_DIRT, COBWEB
    }

    /** A planned cell: where (from the building's origin), what part, which block. */
    public record Cell(int x, int y, int z, Part part, Block block) {
        /** Whether it counts toward the building's planned blocks (every part but a root). */
        public boolean counts() {
            return part != Part.ROOT;
        }
    }

    /** The spire's blocks, roots aside: the plinth 9, the column 32, the ribs 12 and the crown. */
    public static final int SPIRE_BLOCKS = 54;
    /** A nest's blocks, roots aside: walls 26, roof 25, cobwebs 2. */
    public static final int NEST_BLOCKS = 53;
    /** The spire's column: bone blocks from y = 6 to 37 above the heart. */
    public static final int COLUMN = 32;
    /** The hall's roof (y above the heart); the spire's roots fill its holes under the plinth. */
    public static final int ROOF_Y = 4;
    /** The plinth's layer, the column's first and last, and the crown's (y above the heart). */
    public static final int PLINTH_Y = 5, COLUMN_BOTTOM = 6, COLUMN_TOP = COLUMN_BOTTOM + COLUMN - 1, CROWN_Y = COLUMN_TOP + 1;
    /** The column heights after which a rib of four grows beside the column (y = 13, 21 and 29). */
    public static final int[] RIB_HEIGHTS = {8, 16, 24};

    /** The four cells beside the column, in the order they grow: east, south, west, north. */
    private static final int[][] BESIDE = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    /**
     * The spire's plan, from the heart at (0, 0, 0), in growth order: the roots (each roof cell under the plinth that is
     * a hole; {@code roofHole[x + 1][z + 1]} for x and z in -1..1), the plinth (its middle first), the column bottom-up
     * with each rib right after the column reaches its height, and the crown last.
     */
    public static List<Cell> spire(boolean[][] roofHole) {
        List<Cell> out = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (roofHole != null && roofHole[x + 1][z + 1]) {
                    out.add(new Cell(x, ROOF_Y, z, Part.ROOT, Block.MOSSY_COBBLESTONE));
                }
            }
        }
        out.add(new Cell(0, PLINTH_Y, 0, Part.PLINTH, Block.COBBLED_DEEPSLATE));
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x != 0 || z != 0) {
                    out.add(new Cell(x, PLINTH_Y, z, Part.PLINTH, Block.COBBLED_DEEPSLATE));
                }
            }
        }
        for (int y = COLUMN_BOTTOM; y <= COLUMN_TOP; y++) {
            out.add(new Cell(0, y, 0, Part.COLUMN, Block.BONE_BLOCK));
            int height = y - COLUMN_BOTTOM + 1;
            for (int rib : RIB_HEIGHTS) {
                if (height == rib) {
                    for (int[] b : BESIDE) {
                        out.add(new Cell(b[0], y, b[1], Part.RIB, Block.MOSSY_COBBLESTONE_WALL));
                    }
                }
            }
        }
        out.add(new Cell(0, CROWN_Y, 0, Part.CROWN, Block.SOUL_LANTERN));
        return out;
    }

    /** The column's height of a cell at {@code y} above the heart (1 to {@link #COLUMN}), or 0 outside the column. */
    public static int columnHeight(int y) {
        return y >= COLUMN_BOTTOM && y <= COLUMN_TOP ? y - COLUMN_BOTTOM + 1 : 0;
    }

    /** A nest's mouth: the middle 3 cells of {@code mouth}'s side, at y = 0 and 1. */
    public static boolean inMouth(int i, int j, int y, Side mouth) {
        int last = LairRules.NEST_SIZE - 1;
        if (y < 0 || y > 1) {
            return false;
        }
        return switch (mouth) {
            case WEST -> i == 0 && j >= 1 && j <= last - 1;
            case EAST -> i == last && j >= 1 && j <= last - 1;
            case NORTH -> j == 0 && i >= 1 && i <= last - 1;
            case SOUTH -> j == last && i >= 1 && i <= last - 1;
        };
    }

    /** A nest's spawn cell, from its origin: the inside's middle, on its floor. */
    public static int[] spawnCell() {
        int mid = LairRules.NEST_SIZE / 2;
        return new int[] {mid, 0, mid};
    }

    /** The footprint's ring of 16 cells, walked round from the corner (0, 0): along +x, then +z, then -x, then -z. */
    private static List<int[]> ring() {
        int last = LairRules.NEST_SIZE - 1;
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < last; i++) {
            out.add(new int[] {i, 0});
        }
        for (int j = 0; j < last; j++) {
            out.add(new int[] {last, j});
        }
        for (int i = last; i > 0; i--) {
            out.add(new int[] {i, last});
        }
        for (int j = last; j > 0; j--) {
            out.add(new int[] {0, j});
        }
        return out;
    }

    /**
     * A nest's plan, from its origin (the footprint's corner with the least x and z, at its floor, y = 0), in growth
     * order: the roots ({@code roots[i * 5 + j]} coarse dirt blocks under footprint cell (i, j), bottom-up, at most
     * {@link LairRules#SITE_SPREAD}), the walls (the ring at y = 0, then y = 1, less the 3-wide, 2-high mouth on
     * {@code mouth}'s side), the roof at y = 2 (the ring of bone blocks, then the inside's 3 x 3 of mossy cobblestone),
     * and last the cobwebs in the two inner corners away from the mouth, at y = 1.
     */
    public static List<Cell> nest(Side mouth, int[] roots) {
        int size = LairRules.NEST_SIZE, last = size - 1;
        List<Cell> out = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int depth = roots == null ? 0 : roots[i * size + j];
                for (int y = -depth; y < 0; y++) {
                    out.add(new Cell(i, y, j, Part.ROOT, Block.COARSE_DIRT));
                }
            }
        }
        for (int y = 0; y <= 1; y++) {
            for (int[] c : ring()) {
                if (!inMouth(c[0], c[1], y, mouth)) {
                    out.add(new Cell(c[0], y, c[1], Part.WALL, Block.MOSSY_COBBLESTONE));
                }
            }
        }
        for (int[] c : ring()) {
            out.add(new Cell(c[0], 2, c[1], Part.ROOF, Block.BONE_BLOCK));
        }
        for (int i = 1; i < last; i++) {
            for (int j = 1; j < last; j++) {
                out.add(new Cell(i, 2, j, Part.ROOF, Block.MOSSY_COBBLESTONE));
            }
        }
        // the inside's corners on the far side from the mouth
        int farI = mouth == Side.WEST ? last - 1 : mouth == Side.EAST ? 1 : -1;
        int farJ = mouth == Side.NORTH ? last - 1 : mouth == Side.SOUTH ? 1 : -1;
        for (int k : new int[] {1, last - 1}) {
            int i = farI >= 0 ? farI : k, j = farJ >= 0 ? farJ : k;
            out.add(new Cell(i, 1, j, Part.COBWEB, Block.COBWEB));
        }
        return out;
    }

    /** The blocks of a plan that count (its roots aside). */
    public static int blocks(List<Cell> plan) {
        int n = 0;
        for (Cell c : plan) {
            if (c.counts()) {
                n++;
            }
        }
        return n;
    }

    /** What growing a whole plan costs: {@link LairRules#BLOCK_COST} for every cell, roots included. */
    public static int cost(List<Cell> plan) {
        return LairRules.BLOCK_COST * plan.size();
    }
}
