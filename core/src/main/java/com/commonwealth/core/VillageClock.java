package com.commonwealth.core;

/** A village's own time in ticks. It passes only while the village is awake, so nothing has to be caught up. Spec 3. */
public final class VillageClock {
    /** Crops only grow with a player this near, so nothing else happens without one either. */
    public static final int RANGE = 128;
    public static final int DAY = 24000;

    private long time;

    public VillageClock(long time) { this.time = Math.max(0, time); }

    /** Height doesn't count, as for crops. */
    public static boolean near(int x, int z, double playerX, double playerZ) {
        double dx = playerX - x, dz = playerZ - z;
        return dx * dx + dz * dz <= (double) RANGE * RANGE;
    }

    public void pass(int ticks) { time += ticks; }

    public long time() { return time; }

    /** The first day is 1. */
    public long day() { return time / DAY + 1; }
}
