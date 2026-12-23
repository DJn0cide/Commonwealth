package com.commonwealth.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Maps seen from above: F farmland, ~ water, . anything else. */
class FieldShapeTest {
    private static List<Set<Cell>> fields(String... map) {
        Set<Cell> f = new HashSet<>(), w = new HashSet<>();
        for (int z = 0; z < map.length; z++) for (int x = 0; x < map[z].length(); x++) {
            if (map[z].charAt(x) == 'F') f.add(new Cell(x, 0, z));
            if (map[z].charAt(x) == '~') w.add(new Cell(x, 0, z));
        }
        return FieldShape.fields(f, (a, gap, b) -> w.contains(gap));
    }

    private static List<Integer> sizes(List<Set<Cell>> l) { return l.stream().map(Set::size).sorted().toList(); }

    @Test void onePlotJoinsTwoFields() {
        assertEquals(List.of(4, 4), sizes(fields("FF.FF", "FF.FF")));
        assertEquals(List.of(9), sizes(fields("FF.FF", "FFFFF")));
    }

    @Test void aWaterChannelDoesNotSplitAField() {
        assertEquals(List.of(6), sizes(fields("FFF", "~~~", "FFF")));
        assertEquals(List.of(3, 3), sizes(fields("FFF", "...", "FFF")));
        assertEquals(List.of(3, 3), sizes(fields("FFF", "~~~", "~~~", "FFF")), "a pond does");
    }

    @Test void cornersDoNotTouch() { assertEquals(List.of(1, 1), sizes(fields("F.", ".F"))); }

    @Test void terracesOneStepApartAreOneField() {
        var join = (FieldShape.Gap) (a, gap, b) -> false;
        assertEquals(1, FieldShape.fields(Set.of(new Cell(0, 0, 0), new Cell(1, 1, 0)), join).size());
        assertEquals(2, FieldShape.fields(Set.of(new Cell(0, 0, 0), new Cell(1, 2, 0)), join).size());
    }

    @Test void aHugeFieldIsCutIntoFieldsOf128() {
        String row = "F".repeat(20);
        List<Set<Cell>> l = fields(java.util.Collections.nCopies(20, row).toArray(String[]::new));
        assertEquals(400, l.stream().mapToInt(Set::size).sum(), "no plot is lost or counted twice");
        assertTrue(l.stream().allMatch(s -> s.size() <= FieldShape.MAX));
        assertEquals(400, l.stream().flatMap(Set::stream).distinct().count());
    }

    @Test void theOrderPlotsAreFoundInDoesNotMatter() {
        Set<Cell> a = new HashSet<>(), b = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 300; i++) a.add(new Cell(i % 20, 0, i / 20));
        for (int i = 299; i >= 0; i--) b.add(new Cell(i % 20, 0, i / 20));
        assertEquals(FieldShape.fields(a, (x, g, y) -> false), FieldShape.fields(b, (x, g, y) -> false));
    }

    @Test void workingInSlicesGivesTheSameFields() {
        Set<Cell> f = new HashSet<>();
        for (int i = 0; i < 300; i++) if (i % 7 != 0) f.add(new Cell(i % 20, 0, i / 20));
        var slow = FieldShape.fieldsOf(f, (x, g, y) -> true);
        int slices = 0;
        while (!slow.step(5)) slices++;
        assertTrue(slices > 40, "slices " + slices);
        assertEquals(FieldShape.fields(f, (x, g, y) -> true), slow.pieces());
    }

    @Test void vinesInRowsAreOneVineyard() {
        assertEquals(1, FieldShape.vineyards(Set.of(new Cell(0, 0, 0), new Cell(0, 1, 0), new Cell(2, 0, 2))).size());
        assertEquals(2, FieldShape.vineyards(Set.of(new Cell(0, 0, 0), new Cell(3, 0, 0))).size());
    }

    @Test void piecesKeepTheirNumbers() {
        Set<Cell> big = row(0, 6), small = row(10, 3), all = row(0, 13), left = row(0, 2), right = row(3, 3);
        assertArrayEquals(new int[]{0}, FieldShape.match(List.of(big, small), List.of(all)), "joined: the bigger one's");
        assertArrayEquals(new int[]{-1, 0}, FieldShape.match(List.of(big), List.of(left, right)), "split: the bigger part keeps it");
        assertArrayEquals(new int[]{1, 0, -1}, FieldShape.match(List.of(big, small), List.of(small, big, row(50, 2))));
        assertArrayEquals(new int[]{}, FieldShape.match(List.of(big), List.of()));
    }

    private static Set<Cell> row(int from, int n) {
        Set<Cell> s = new HashSet<>();
        for (int i = 0; i < n; i++) s.add(new Cell(from + i, 0, 0));
        return s;
    }
}
