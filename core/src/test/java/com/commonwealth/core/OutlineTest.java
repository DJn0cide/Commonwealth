package com.commonwealth.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The land of a generated village: its real outline plus 16. */
class OutlineTest {
    private static final Outline A = Outline.of(10, 5, 0, 0, 100, 40);

    @Test void itCoversTheBuildingsPlus16() {
        assertTrue(A.covers(-16, -16));
        assertTrue(A.covers(116, 56));
        assertFalse(A.covers(-17, 0));
        assertFalse(A.covers(0, 57));
    }

    @Test void itGrowsOverABedJustOutside() {
        assertTrue(A.reaches(132, 0));
        assertFalse(A.reaches(133, 0));
        Outline b = A.grownTo(132, 0);
        assertTrue(b.covers(148, 0));
        assertFalse(b.covers(149, 0));
        assertEquals(A, A.grownTo(116, 0), "inside: nothing changes");
    }

    @Test void growthStopsAt48() {
        Outline b = A.grownTo(132, 0).grownTo(164, 0);
        assertEquals(48, b.grown());
        assertFalse(b.reaches(165, 0));
        assertThrows(IllegalArgumentException.class, () -> b.grownTo(165, 0));
    }

    @Test void theBellBecomesTheCentreAndTheLandStays() {
        Area b = A.movedTo(90, 30, new int[][]{{-16, -16}});
        assertEquals(90, b.x());
        assertTrue(b.covers(-16, -16) && !b.covers(-17, 0));
        assertEquals(A, A.movedTo(500, 0, new int[0][]), "not a bell of ours");
    }

    @Test void theReachFromTheCentreHoldsAllLand() {
        assertEquals(106, A.span());
        assertEquals(48, Area.around(3, 3).span());
    }

    @Test void theNearestCentreWinsOverABuiltVillageToo() {
        List<Area> two = List.of(A, Area.around(150, 0));
        assertEquals(A, Area.owner(two, a -> a, 60, 0));
        assertEquals(two.get(1), Area.owner(two, a -> a, 110, 0));
    }
}
