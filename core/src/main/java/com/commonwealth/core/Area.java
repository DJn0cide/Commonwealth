package com.commonwealth.core;

import java.util.List;
import java.util.function.Function;

/** The land of a village without a generated outline: a circle seen from above, at any height. Spec 3. */
public record Area(int x, int z, int radius) {
    public static final int START = 48, MAX = 96;
    /** A bed claimed this close to the edge still belongs, and the edge moves this far past it. */
    public static final int MARGIN = 16;

    public static Area around(int x, int z) { return new Area(x, z, START); }

    public boolean covers(int px, int pz) { return distanceSq(px, pz) <= (long) radius * radius; }

    /** Close enough to grow over. */
    public boolean reaches(int px, int pz) {
        long r = Math.min(MAX, radius + MARGIN);
        return distanceSq(px, pz) <= r * r;
    }

    public Area grownTo(int px, int pz) {
        if (covers(px, pz)) return this;
        if (!reaches(px, pz)) throw new IllegalArgumentException(px + " " + pz + " is out of reach of " + this);
        return new Area(x, z, Math.min(MAX, distance(px, pz) + MARGIN));
    }

    /** The same area around another centre, still covering these places; unchanged if one of them would be too far away. */
    public Area movedTo(int nx, int nz, int[][] places) {
        Area moved = new Area(nx, nz, radius);
        int need = radius;
        for (int[] p : places) need = Math.max(need, moved.distance(p[0], p[1]));
        return need > MAX ? this : new Area(nx, nz, need);
    }

    /** Which of these a place belongs to: the one with the nearest centre among those covering it, the first on a tie, or null. */
    public static <T> T owner(List<T> all, Function<T, Area> area, int px, int pz) {
        T best = null;
        long nearest = Long.MAX_VALUE;
        for (T t : all) {
            Area a = area.apply(t);
            long d = a.distanceSq(px, pz);
            if (d < nearest && a.covers(px, pz)) { best = t; nearest = d; }
        }
        return best;
    }

    public long distanceSq(int px, int pz) {
        long dx = (long) px - x, dz = (long) pz - z;
        return dx * dx + dz * dz;
    }

    private int distance(int px, int pz) { return (int) Math.ceil(Math.sqrt(distanceSq(px, pz))); }
}
