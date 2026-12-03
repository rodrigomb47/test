package com.factionclash.logic.campaign;

import com.factionclash.logic.campaign.LairPlans.Block;
import com.factionclash.logic.campaign.LairPlans.Cell;
import com.factionclash.logic.campaign.LairPlans.Part;
import com.factionclash.logic.campaign.LairRules.Side;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** The plans of a lair's buildings ({@code docs/design/lair_energy.md} 3.2.1, 3.2.2 and 7.1, item 10). */
class LairPlansTest {
    private static long count(List<Cell> plan, Part part) {
        return plan.stream().filter(c -> c.part() == part).count();
    }

    private static int columnSoFar(List<Cell> plan, int cells) {
        return (int) plan.subList(0, cells).stream().filter(c -> c.part() == Part.COLUMN).count();
    }

    @Test
    void theSpireHas54BlocksPlusItsRoots() {
        List<Cell> spire = LairPlans.spire(null);
        assertEquals(54, spire.size());
        assertEquals(54, LairPlans.blocks(spire));
        assertEquals(9, count(spire, Part.PLINTH));
        assertEquals(32, count(spire, Part.COLUMN));
        assertEquals(12, count(spire, Part.RIB));
        assertEquals(1, count(spire, Part.CROWN));
        assertEquals(0, count(spire, Part.ROOT));
        boolean[][] holes = new boolean[3][3];
        holes[1][1] = true;
        holes[0][2] = true;
        List<Cell> rooted = LairPlans.spire(holes);
        assertEquals(56, rooted.size());
        assertEquals(54, LairPlans.blocks(rooted), "roots do not count");
        assertEquals(new Cell(-1, 4, 1, Part.ROOT, Block.MOSSY_COBBLESTONE), rooted.get(0), "the roots grow first, in the roof's holes");
        assertEquals(new Cell(0, 4, 0, Part.ROOT, Block.MOSSY_COBBLESTONE), rooted.get(1));
        assertEquals(Part.PLINTH, rooted.get(2).part());
        assertEquals(new HashSet<>(spire).size(), spire.size(), "no cell twice");
    }

    @Test
    void theColumnGrowsBottomUpWithEachRibAfterItsHeightAndTheCrownLast() {
        List<Cell> spire = LairPlans.spire(null);
        for (int i = 0; i < 9; i++) {
            assertEquals(Part.PLINTH, spire.get(i).part(), "the plinth first");
            assertEquals(5, spire.get(i).y());
            assertEquals(Block.COBBLED_DEEPSLATE, spire.get(i).block());
        }
        assertEquals(new Cell(0, 5, 0, Part.PLINTH, Block.COBBLED_DEEPSLATE), spire.get(0), "the plinth's middle first, under the column");
        int y = 6;
        for (Cell c : spire) {
            if (c.part() == Part.COLUMN) {
                assertEquals(new Cell(0, y, 0, Part.COLUMN, Block.BONE_BLOCK), c);
                y++;
            }
        }
        assertEquals(38, y, "y = 6 to 37");
        // the design's numbers (section 7.2, GameTest 2, and its critique 13): after 5 cells 5 of the plinth; after 24 the
        // plinth, the column to 8, its four ribs and 3 more column blocks (a column of 11, a range of 151)
        assertEquals(0, columnSoFar(spire, 5));
        assertEquals(8, columnSoFar(spire, 9 + 8));
        assertEquals(8, columnSoFar(spire, 9 + 8 + 3), "the ribs at height 8 grow before the column goes on");
        assertEquals(11, columnSoFar(spire, 24));
        assertEquals(151, LairRules.range(96, 256, columnSoFar(spire, 24)));
        // the first settlements of section 3.4: the column at 8 after 17 cells (34 energy), at 16 after 29 (58 energy)
        assertEquals(8, columnSoFar(spire, 17));
        assertEquals(Part.COLUMN, spire.get(16).part());
        assertEquals(16, columnSoFar(spire, 29));
        assertEquals(Part.COLUMN, spire.get(28).part());
        for (int h : new int[] {8, 16, 24}) {
            int at = -1;
            for (int i = 0; i < spire.size(); i++) {
                if (spire.get(i).part() == Part.COLUMN && LairPlans.columnHeight(spire.get(i).y()) == h) {
                    at = i;
                }
            }
            for (int k = 1; k <= 4; k++) {
                Cell rib = spire.get(at + k);
                assertEquals(Part.RIB, rib.part(), "rib " + k + " right after column height " + h);
                assertEquals(5 + h, rib.y());
                assertEquals(1, Math.abs(rib.x()) + Math.abs(rib.z()), "beside the column");
                assertEquals(Block.MOSSY_COBBLESTONE_WALL, rib.block());
            }
        }
        Cell last = spire.get(spire.size() - 1);
        assertEquals(new Cell(0, 38, 0, Part.CROWN, Block.SOUL_LANTERN), last, "the crown last");
        assertEquals(0, LairPlans.columnHeight(5));
        assertEquals(1, LairPlans.columnHeight(6));
        assertEquals(32, LairPlans.columnHeight(37));
        assertEquals(0, LairPlans.columnHeight(38));
    }

    @Test
    void aNestHas53BlocksPlusRootsAThreeByTwoMouthAndItsSpawnCellInside() {
        for (Side mouth : Side.values()) {
            List<Cell> nest = LairPlans.nest(mouth, null);
            assertEquals(53, nest.size(), mouth.name());
            assertEquals(53, LairPlans.blocks(nest));
            assertEquals(26, count(nest, Part.WALL));
            assertEquals(25, count(nest, Part.ROOF));
            assertEquals(2, count(nest, Part.COBWEB));
            assertEquals(16, nest.stream().filter(c -> c.block() == Block.BONE_BLOCK).count(), "the roof's ring");
            assertEquals(26 + 9, nest.stream().filter(c -> c.block() == Block.MOSSY_COBBLESTONE).count());
            Set<String> cells = new HashSet<>();
            for (Cell c : nest) {
                assertTrue(cells.add(c.x() + "," + c.y() + "," + c.z()), "no cell twice");
                assertTrue(c.x() >= 0 && c.x() <= 4 && c.z() >= 0 && c.z() <= 4, "inside the footprint");
            }
            // the mouth: 3 wide, 2 high, the middle of its side; the rest of the ring stands
            int open = 0;
            for (int y = 0; y <= 1; y++) {
                for (int i = 0; i <= 4; i++) {
                    for (int j = 0; j <= 4; j++) {
                        boolean ringCell = i == 0 || i == 4 || j == 0 || j == 4;
                        if (ringCell && !cells.contains(i + "," + y + "," + j)) {
                            open++;
                            assertTrue(LairPlans.inMouth(i, j, y, mouth), mouth + ": " + i + ", " + y + ", " + j);
                            int across = mouth.dx != 0 ? i : j, along = mouth.dx != 0 ? j : i;
                            assertEquals(mouth.dx + mouth.dz < 0 ? 0 : 4, across, "on the mouth's side");
                            assertTrue(along >= 1 && along <= 3, "the side's middle three");
                        }
                    }
                }
            }
            assertEquals(6, open, "3 wide and 2 high");
            // the inside: 3 x 3, 2 high, open but for the cobwebs at y = 1 away from the mouth
            int[] spawn = LairPlans.spawnCell();
            assertArrayEquals(new int[] {2, 0, 2}, spawn);
            assertFalse(cells.contains("2,0,2"), "the spawn cell is free");
            assertFalse(cells.contains("2,1,2"), "and the cell above it");
            for (int i = 1; i <= 3; i++) {
                for (int j = 1; j <= 3; j++) {
                    assertFalse(cells.contains(i + ",0," + j), "the inside's floor level is open");
                }
            }
            for (Cell web : nest.stream().filter(c -> c.part() == Part.COBWEB).toList()) {
                assertEquals(1, web.y());
                assertTrue(web.x() != 2 && web.z() != 2, "an inner corner");
                int toMouth = mouth.dx * (web.x() - 2) + mouth.dz * (web.z() - 2);
                assertEquals(-1, toMouth, mouth + ": away from the mouth");
            }
        }
    }

    @Test
    void aNestGrowsRootsThenWallsThenRoofThenCobwebs() {
        int[] roots = new int[25];
        roots[0] = 2;
        roots[7] = 1;
        List<Cell> nest = LairPlans.nest(Side.NORTH, roots);
        assertEquals(56, nest.size());
        assertEquals(53, LairPlans.blocks(nest));
        assertEquals(new Cell(0, -2, 0, Part.ROOT, Block.COARSE_DIRT), nest.get(0), "bottom-up");
        assertEquals(new Cell(0, -1, 0, Part.ROOT, Block.COARSE_DIRT), nest.get(1));
        assertEquals(new Cell(1, -1, 2, Part.ROOT, Block.COARSE_DIRT), nest.get(2));
        List<Part> order = nest.stream().map(Cell::part).distinct().toList();
        assertEquals(List.of(Part.ROOT, Part.WALL, Part.ROOF, Part.COBWEB), order);
        int lastWallY = -1;
        for (Cell c : nest) {
            if (c.part() == Part.WALL) {
                assertTrue(c.y() >= lastWallY, "the walls' lower course first");
                lastWallY = c.y();
            }
        }
        // the roof's ring first, walked round so each cell over the mouth grows beside one already standing
        List<Cell> roof = nest.stream().filter(c -> c.part() == Part.ROOF).toList();
        for (int k = 0; k < 16; k++) {
            assertEquals(Block.BONE_BLOCK, roof.get(k).block());
            if (k > 0) {
                Cell a = roof.get(k - 1), b = roof.get(k);
                assertEquals(1, Math.abs(a.x() - b.x()) + Math.abs(a.z() - b.z()), "beside the one before");
            }
        }
        assertFalse(LairPlans.inMouth(roof.get(0).x(), roof.get(0).z(), 1, Side.NORTH), "the ring starts over a wall");
    }
}
