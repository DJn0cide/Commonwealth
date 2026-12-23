package com.commonwealth.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Maps seen from above on flat ground: # fence, G gate, . free, 1 one block high, 2 two high, ? not loaded, w water, x a hole in the ground. The animal starts at S. */
class PenShapeTest {
    private static PenShape.Result fill(String... map) {
        Cell start = null;
        for (int z = 0; z < map.length; z++) if (map[z].indexOf('S') >= 0) start = new Cell(map[z].indexOf('S'), 1, z);
        return PenShape.fill(start, (x, y, z) -> {
            char c = z < 0 || z >= map.length || x < 0 || x >= map[z].length() ? '.' : map[z].charAt(x);
            if (c == '?') return PenShape.Block.UNKNOWN;
            if (y <= 0) return c == 'x' ? PenShape.Block.FREE : PenShape.Block.SOLID;
            return switch (c) {
                case '#', 'G' -> y == 1 ? PenShape.Block.BARRIER : PenShape.Block.FREE;
                case '1' -> y == 1 ? PenShape.Block.SOLID : PenShape.Block.FREE;
                case '2' -> y <= 2 ? PenShape.Block.SOLID : PenShape.Block.FREE;
                default -> PenShape.Block.FREE;
            };
        });
    }

    @Test void aClosedPen() {
        var r = fill("#####", "#S..#", "#...G", "#####");
        assertEquals(PenShape.State.PEN, r.state());
        assertEquals(6, r.floor().size());
    }

    @Test void aHoleInTheFenceMakesItNoPen() { assertEquals(PenShape.State.NONE, fill("##.##", "#S..#", "#...G", "#####").state()); }

    @Test void theCornersNeedNoFence() { assertEquals(PenShape.State.PEN, fill(".###.", "#S..#", "#...G", ".###.").state()); }

    @Test void over256BlocksIsNoPen() {
        assertEquals(PenShape.State.PEN, fill(box(16, 16)).state());
        assertEquals(256, fill(box(16, 16)).floor().size());
        assertEquals(PenShape.State.NONE, fill(box(17, 16)).state());
    }

    @Test void aSpaceTooSmallForAnimalsIsNoPen() { assertEquals(PenShape.State.NONE, fill("###", "#SG", "#.#", "###").state()); }

    @Test void animalsClimbOneBlockButNotTwo() {
        assertEquals(PenShape.State.NONE, fill("#####", "#S..1", "#...G", "#####").state(), "over the hay bale and out");
        assertEquals(PenShape.State.PEN, fill("#####", "#S..2", "#...G", "#####").state(), "a barn wall");
        assertEquals(6, fill("#####", "#S.1#", "#...G", "#####").floor().size(), "a bale inside is part of the floor");
    }

    @Test void aHalfLoadedPenIsUnknown() { assertEquals(PenShape.State.UNKNOWN, fill("##??", "#S.?", "#..?", "####").state()); }

    @Test void aHoleInTheGroundIsNotFloor() { assertEquals(5, fill("#####", "#S..#", "#..xG", "#####").floor().size()); }

    @Test void workingInSlicesGivesTheSamePen() {
        PenShape.Ground box = (x, y, z) -> y <= 0 ? PenShape.Block.SOLID : x < 0 || z < 0 || x > 9 || z > 9 ? PenShape.Block.BARRIER : PenShape.Block.FREE;
        var slow = new PenShape.Fill(new Cell(4, 1, 4), box);
        int slices = 0;
        while (!slow.step(3)) slices++;
        assertTrue(slices > 25, "slices " + slices);
        assertEquals(PenShape.fill(new Cell(4, 1, 4), box), slow.result());
        assertEquals(100, slow.result().floor().size());
    }

    @Test void halfTheFloorMustBeEarth() {
        assertTrue(PenShape.earthy(8, 16));
        assertFalse(PenShape.earthy(7, 16), "a room with a flower bed");
    }

    @Test void startingInsideAWallGivesNothing() {
        assertEquals(PenShape.State.NONE, PenShape.fill(new Cell(0, 1, 0), (x, y, z) -> PenShape.Block.SOLID).state());
    }

    private static String[] box(int w, int h) {
        String[] m = new String[h + 2];
        m[0] = m[h + 1] = "#".repeat(w + 2);
        for (int i = 1; i <= h; i++) m[i] = "#" + (i == 1 ? "S" + ".".repeat(w - 1) : ".".repeat(w)) + "#";
        return m;
    }
}
