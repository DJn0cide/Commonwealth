package com.commonwealth.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class AreaTest {
    @Test void aNewAreaEndsAt48() {
        Circle a = Area.around(100, -100);
        assertTrue(a.covers(148, -100));
        assertFalse(a.covers(149, -100));
        assertFalse(a.covers(100 + 40, -100 + 40), "a circle, not a square");
    }

    @Test void aClaimJustOutsideGrowsIt() {
        Circle a = Area.around(0, 0);
        assertTrue(a.reaches(64, 0));
        assertFalse(a.reaches(65, 0), "further than 16 blocks from the edge");
        Circle b = a.grownTo(64, 0);
        assertEquals(80, b.radius());
        assertTrue(b.covers(64, 0));
    }

    @Test void aClaimInsideChangesNothing() { assertEquals(Area.around(0, 0), Area.around(0, 0).grownTo(48, 0)); }

    @Test void growthStopsAt96() {
        Circle a = Area.around(0, 0).grownTo(64, 0).grownTo(96, 0);
        assertEquals(96, a.radius());
        assertFalse(a.reaches(97, 0));
        assertThrows(IllegalArgumentException.class, () -> a.grownTo(97, 0));
    }

    @Test void sharedLandBelongsToTheNearestCentre() {
        List<Area> two = List.of(Area.around(0, 0), Area.around(80, 0));
        assertEquals(two.get(0), owner(two, 39, 0));
        assertEquals(two.get(1), owner(two, 41, 0));
        assertEquals(two.get(0), owner(two, 40, 0), "a tie goes to the older one");
        assertNull(owner(two, 200, 0));
    }

    private static Area owner(List<Area> all, int x, int z) { return Area.owner(all, a -> a, x, z); }

    @Test void theCentreMovesOnlyIfEveryPlaceStaysInReach() {
        Circle a = Area.around(0, 0);
        int[][] near = {{-40, 0}, {10, 10}}, far = {{-48, 0}};
        Circle moved = a.movedTo(30, 0, near);
        assertEquals(30, moved.x());
        assertTrue(moved.covers(-40, 0));
        assertEquals(a, a.movedTo(49, 0, far), "97 blocks from the new centre: it stays");
    }

    @Test void hugeCoordinatesDoNotOverflow() {
        assertFalse(Area.around(30_000_000, 0).covers(-30_000_000, 0));
        assertFalse(Area.around(0, 0).covers(65_536, 0));
    }
}
