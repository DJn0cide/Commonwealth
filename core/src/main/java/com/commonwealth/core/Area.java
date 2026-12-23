package com.commonwealth.core;

import java.util.List;
import java.util.function.Function;

/** The land of a village, seen from above and at any height. Spec 3. */
public sealed interface Area permits Circle, Outline {
    /** A bed claimed this close to the edge still belongs, and the edge moves this far past it. */
    int MARGIN = 16;

    static Circle around(int x, int z) { return new Circle(x, z, Circle.START); }

    /** The centre. */
    int x();

    int z();

    boolean covers(int px, int pz);

    /** Close enough to grow over. */
    boolean reaches(int px, int pz);

    Area grownTo(int px, int pz);

    /** The same land around another centre, still covering these places; unchanged if that can't be. */
    Area movedTo(int nx, int nz, int[][] places);

    /** No land is further than this from the centre, along x or z. */
    int span();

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

    default long distanceSq(int px, int pz) {
        long dx = (long) px - x(), dz = (long) pz - z();
        return dx * dx + dz * dz;
    }
}
