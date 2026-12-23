package com.commonwealth.core;

/** The land of a generated village: the box around its buildings plus 16 blocks, and what it has grown since. */
public record Outline(int x, int z, int minX, int minZ, int maxX, int maxZ, int grown) implements Area {
    public static final int MAX_GROWTH = 48;

    /** From the box around the buildings. */
    public static Outline of(int x, int z, int minX, int minZ, int maxX, int maxZ) { return new Outline(x, z, minX - MARGIN, minZ - MARGIN, maxX + MARGIN, maxZ + MARGIN, 0); }

    @Override public boolean covers(int px, int pz) { return outside(px, pz) <= grown; }

    @Override public boolean reaches(int px, int pz) { return outside(px, pz) <= Math.min(MAX_GROWTH, grown + MARGIN); }

    @Override public Outline grownTo(int px, int pz) {
        if (covers(px, pz)) return this;
        if (!reaches(px, pz)) throw new IllegalArgumentException(px + " " + pz + " is out of reach of " + this);
        return new Outline(x, z, minX, minZ, maxX, maxZ, (int) Math.min(MAX_GROWTH, outside(px, pz) + MARGIN));
    }

    @Override public Outline movedTo(int nx, int nz, int[][] places) { return covers(nx, nz) ? new Outline(nx, nz, minX, minZ, maxX, maxZ, grown) : this; }

    @Override public int span() { return Math.max(Math.max(x - minX, maxX - x), Math.max(z - minZ, maxZ - z)) + grown; }

    /** Blocks between a place and the box, along the worse axis; 0 inside. */
    private long outside(int px, int pz) {
        long dx = Math.max((long) minX - px, (long) px - maxX), dz = Math.max((long) minZ - pz, (long) pz - maxZ);
        return Math.max(0, Math.max(dx, dz));
    }
}
