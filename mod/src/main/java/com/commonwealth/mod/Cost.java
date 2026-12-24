package com.commonwealth.mod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** What the mod's regular work costs per server tick. Server thread only. Block changes are not in it: timing them would cost more than they do. */
public final class Cost {
    private static long now, worst, total;
    private static int ticks, slow;

    /** @param worst nanoseconds of the most expensive tick
     *  @param slow ticks over 1 ms */
    public record Report(int ticks, long total, long worst, int slow) {
        @Override public String toString() { return "%.3f ms a tick on average over %d ticks, at most %.2f ms, %d over 1 ms".formatted(ticks == 0 ? 0 : total / 1e6 / ticks, ticks, worst / 1e6, slow); }
    }

    private Cost() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ticks++;
            total += now;
            worst = Math.max(worst, now);
            if (now > 1_000_000) slow++;
            now = 0;
        });
    }

    /** The time since start, from {@link System#nanoTime}, was ours. */
    public static void add(long start) { now += System.nanoTime() - start; }

    /** Since the last call. */
    public static Report take() {
        Report r = new Report(ticks, total, worst, slow);
        ticks = slow = 0;
        worst = total = 0;
        return r;
    }
}
