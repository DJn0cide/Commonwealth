package com.commonwealth.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;

/** A pen: the floor an animal can reach from beside a gate without passing one. Spec 5. */
public final class PenShape {
    public static final int MIN = 4, MAX = 256;
    /** Animals don't step down further than this on their own. */
    private static final int DROP = 3;

    /** What is at a place, for an animal. FREE: nothing in its way. SOLID: it can stand on it. BARRIER: too high to climb, and no floor (fence, wall, gate, door). UNKNOWN: not loaded. */
    public enum Block { FREE, SOLID, BARRIER, UNKNOWN }

    public interface Ground { Block at(int x, int y, int z); }

    /** NONE: open, too big or too small. UNKNOWN: part of it isn't loaded. */
    public enum State { PEN, NONE, UNKNOWN }

    public record Result(State state, Set<Cell> floor) {}

    private PenShape() {}

    /** From a place where feet can stand. */
    public static Result fill(Cell start, Ground g) {
        Fill f = new Fill(start, g);
        while (!f.step(Integer.MAX_VALUE)) { }
        return f.result();
    }

    /** Rooms and balconies have gates as well; what sets a pen apart is that at least half its floor is earth. */
    public static boolean earthy(int earth, int floor) { return earth * 2 >= floor; }

    /** Follows the floor a few blocks at a time. */
    public static final class Fill {
        private final Ground g;
        private final Set<Cell> floor = new LinkedHashSet<>();
        private final Deque<Cell> todo = new ArrayDeque<>();
        private boolean unknown;
        private Result result;

        public Fill(Cell start, Ground g) {
            this.g = g;
            if (!stands(start, g)) { result = new Result(unknown(start, g) ? State.UNKNOWN : State.NONE, Set.of()); return; }
            floor.add(start);
            todo.add(start);
        }

        /** Null until {@link #step} said it is done. */
        public Result result() { return result; }

        /** Looks around this many blocks of floor; true when done. */
        public boolean step(int cells) {
            for (int i = 0; i < cells && result == null; i++) {
                if (todo.isEmpty()) result = unknown ? new Result(State.UNKNOWN, Set.of()) : floor.size() < MIN ? new Result(State.NONE, Set.of()) : new Result(State.PEN, floor);
                else around(todo.poll());
            }
            return result != null;
        }

        private void around(Cell c) {
            for (int side = 0; side < 4; side++) {
                Cell n = c.plus(side == 0 ? 1 : side == 1 ? -1 : 0, 0, side == 2 ? 1 : side == 3 ? -1 : 0);
                Block b = g.at(n.x(), n.y(), n.z());
                if (b == Block.UNKNOWN) { unknown = true; continue; }
                Cell to = null;
                if (b == Block.SOLID) {
                    if (g.at(c.x(), c.y() + 1, c.z()) == Block.FREE && stands(n.plus(0, 1, 0), g)) to = n.plus(0, 1, 0);
                } else if (b == Block.FREE) {
                    for (int d = 0; d <= DROP && to == null; d++) {
                        if (g.at(n.x(), n.y() - d, n.z()) != Block.FREE) break;
                        if (stands(n.plus(0, -d, 0), g)) to = n.plus(0, -d, 0);
                    }
                }
                if (to == null || !floor.add(to)) continue;
                if (floor.size() > MAX) { result = new Result(State.NONE, Set.of()); return; }
                todo.add(to);
            }
        }
    }

    private static boolean stands(Cell c, Ground g) { return g.at(c.x(), c.y(), c.z()) == Block.FREE && g.at(c.x(), c.y() - 1, c.z()) == Block.SOLID; }

    private static boolean unknown(Cell c, Ground g) { return g.at(c.x(), c.y(), c.z()) == Block.UNKNOWN; }
}
