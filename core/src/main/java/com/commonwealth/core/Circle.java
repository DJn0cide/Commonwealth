package com.commonwealth.core;

/** The land of a village somebody built: a circle seen from above. */
public record Circle(int x, int z, int radius) implements Area {
    public static final int START = 48, MAX = 96;

    @Override public boolean covers(int px, int pz) { return distanceSq(px, pz) <= (long) radius * radius; }

    @Override public boolean reaches(int px, int pz) {
        long r = Math.min(MAX, radius + MARGIN);
        return distanceSq(px, pz) <= r * r;
    }

    @Override public Circle grownTo(int px, int pz) {
        if (covers(px, pz)) return this;
        if (!reaches(px, pz)) throw new IllegalArgumentException(px + " " + pz + " is out of reach of " + this);
        return new Circle(x, z, Math.min(MAX, distance(px, pz) + MARGIN));
    }

    @Override public Circle movedTo(int nx, int nz, int[][] places) {
        Circle moved = new Circle(nx, nz, radius);
        int need = radius;
        for (int[] p : places) need = Math.max(need, moved.distance(p[0], p[1]));
        return need > MAX ? this : new Circle(nx, nz, need);
    }

    @Override public int span() { return radius; }

    private int distance(int px, int pz) { return (int) Math.ceil(Math.sqrt(distanceSq(px, pz))); }
}
