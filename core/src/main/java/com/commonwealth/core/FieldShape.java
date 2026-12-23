package com.commonwealth.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Which plots make one field, which vines one vineyard, and which of them is still the same one after a change. Spec 5. */
public final class FieldShape {
    /** Plots of one field; more connected farmland than this makes several fields. */
    public static final int MAX = 128;
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    /** Whether two plots with one block between them belong together: water does that. */
    public interface Gap { boolean joins(Cell a, Cell between, Cell b); }

    private FieldShape() {}

    /** Plots touching along a side, up to one step higher or lower, or with one block of water between them. */
    public static List<Set<Cell>> fields(Collection<Cell> farmland, Gap gap) { return all(fieldsOf(farmland, gap)); }

    /** The same, to be worked out in slices. */
    public static Grouping fieldsOf(Collection<Cell> farmland, Gap gap) {
        return new Grouping(farmland, (c, found) -> {
            for (int[] s : SIDES) {
                for (int dy = -1; dy <= 1; dy++) found.accept(c.plus(s[0], dy, s[1]));
                Cell over = c.plus(2 * s[0], 0, 2 * s[1]);
                if (farmland.contains(over) && gap.joins(c, c.plus(s[0], 0, s[1]), over)) found.accept(over);
            }
        });
    }

    /** Vines at most one block apart, in any direction. */
    public static List<Set<Cell>> vineyards(Collection<Cell> vines) { return all(vineyardsOf(vines)); }

    public static Grouping vineyardsOf(Collection<Cell> vines) {
        return new Grouping(vines, (c, found) -> {
            for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = -2; dz <= 2; dz++) found.accept(c.plus(dx, dy, dz));
        });
    }

    private static List<Set<Cell>> all(Grouping g) {
        while (!g.step(Integer.MAX_VALUE)) { }
        return g.pieces();
    }

    /** Puts cells together a few at a time. Starts at the lowest coordinates, so the same land always gives the same pieces. */
    public static final class Grouping {
        private final BiConsumer<Cell, Consumer<Cell>> near;
        private final Set<Cell> left;
        private final Iterator<Cell> first;
        private final List<Set<Cell>> pieces = new ArrayList<>();
        private final Deque<Cell> todo = new ArrayDeque<>();
        private Set<Cell> piece = Set.of();

        private Grouping(Collection<Cell> cells, BiConsumer<Cell, Consumer<Cell>> near) {
            this.near = near;
            left = new HashSet<>(cells);
            Cell[] sorted = cells.toArray(Cell[]::new);
            Arrays.sort(sorted);
            first = List.of(sorted).iterator();
        }

        /** Looks around this many cells; true when everything is put together. */
        public boolean step(int cells) {
            for (int i = 0; i < cells; i++) {
                while (todo.isEmpty()) {
                    if (!first.hasNext()) return true;
                    Cell c = first.next();
                    if (!left.remove(c)) continue;
                    pieces.add(piece = new LinkedHashSet<>());
                    piece.add(c);
                    todo.add(c);
                }
                near.accept(todo.poll(), c -> { if (piece.size() < MAX && left.remove(c)) { piece.add(c); todo.add(c); } });
            }
            return false;
        }

        public List<Set<Cell>> pieces() { return pieces; }
    }

    /** For each new piece, which old one it continues, or -1: the pair sharing most blocks first, each old one once. */
    public static int[] match(List<Set<Cell>> old, List<Set<Cell>> now) {
        record Pair(int from, int to, int shared) {}
        List<Pair> pairs = new ArrayList<>();
        for (int i = 0; i < old.size(); i++) for (int j = 0; j < now.size(); j++) {
            Set<Cell> a = old.get(i), b = now.get(j), small = a.size() < b.size() ? a : b, big = small == a ? b : a;
            int shared = 0;
            for (Cell c : small) if (big.contains(c)) shared++;
            if (shared > 0) pairs.add(new Pair(i, j, shared));
        }
        pairs.sort((p, q) -> q.shared() - p.shared());
        int[] out = new int[now.size()];
        Arrays.fill(out, -1);
        boolean[] used = new boolean[old.size()];
        for (Pair p : pairs) if (!used[p.from()] && out[p.to()] < 0) { out[p.to()] = p.from(); used[p.from()] = true; }
        return out;
    }
}
