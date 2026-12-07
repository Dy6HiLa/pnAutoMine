package ru.privatenull.pnautomine.mine;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineRegionTest {

    @Test
    void cuboidContainsOnlyItsBlocks() {
        MineRegion region = MineRegion.cuboid(0, 60, 0, 4, 64, 4);
        assertTrue(region.contains(2, 62, 2));
        assertFalse(region.contains(5, 62, 2));
        assertFalse(region.contains(2, 65, 2));
    }

    @Test
    void irregularRegionUsesExactBlocksIncludingNegativeCoordinates() {
        List<int[]> blocks = new ArrayList<>();
        blocks.add(new int[]{-10, -60, -10});
        blocks.add(new int[]{-8, -58, -9});
        MineRegion region = MineRegion.fromBlocks(blocks);

        assertTrue(region.contains(-10, -60, -10));
        assertTrue(region.contains(-8, -58, -9));
        assertFalse(region.contains(-9, -59, -10));
    }

    @Test
    void playerStandingAboveTheMineIsNearButNotInside() {
        MineRegion region = MineRegion.cuboid(0, 60, 0, 9, 64, 9);
        assertFalse(region.contains(5, 66, 5));
        assertTrue(region.isNear(5, 66, 5, 3, 6, 1));
        assertTrue(region.isNear(-2, 62, 5, 3, 6, 1));
        assertFalse(region.isNear(5, 80, 5, 3, 6, 1));
        assertFalse(region.isNear(20, 62, 5, 3, 6, 1));
    }
}
