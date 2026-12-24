package com.commonwealth.mod.village;

import com.commonwealth.core.VillageClock;
import com.commonwealth.mod.Cost;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Lets time pass for the villages of a dimension: each has its turn once a second, not all in the same tick. */
public final class VillageTicker {
    public static final int TURN = 20, MAX_SPEED = 100;

    private final Villages villages;
    private long last = -1;
    private int speed = 1;

    VillageTicker(Villages villages) { this.villages = villages; }

    public static void register() { ServerTickEvents.END_WORLD_TICK.register(level -> Villages.of(level).ticker().tick(level, level.getGameTime())); }

    /** For tests and debugging, not saved: village time passes this many times faster. */
    public void speed(int times) { speed = Math.clamp(times, 1, MAX_SPEED); }

    public int speed() { return speed; }

    void tick(ServerLevel level, long time) {
        if (time == last) return;       // the game is frozen
        last = time;
        long start = System.nanoTime();
        for (int i = villages.list().size() - 1; i >= 0; i--) {      // backwards: a turn may forget the village
            Village v = villages.list().get(i);
            if ((time + v.id()) % TURN == 0 && awake(level, v)) for (int n = 0; n < speed && villages.list().contains(v); n++) turn(level, v);
        }
        Cost.add(start);
    }

    /** Its centre is loaded so that villagers there can move, and a player is near. Loaded alone is not enough: with a short simulation distance they stand still and could not eat. */
    public static boolean awake(ServerLevel level, Village v) {
        if (!level.isPositionEntityTicking(v.centre())) return false;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && VillageClock.near(v.area().x(), v.area().z(), p.getX(), p.getZ())) return true;
        return false;
    }

    /** The village lives through this many days now, wherever the players are. */
    public void advance(ServerLevel level, Village v, int days) {
        for (int i = 0; i < days * (VillageClock.DAY / TURN) && villages.list().contains(v); i++) turn(level, v);
    }

    /** One second of a village's life. Everything that takes time in a village happens in here. */
    private void turn(ServerLevel level, Village v) {
        v.clock().pass(TURN);
        villages.setDirty();
        if (v.lonely() && villages.nothingToClaim(level, v)) villages.forget(v);
    }
}
