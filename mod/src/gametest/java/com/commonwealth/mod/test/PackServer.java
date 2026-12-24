package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import com.commonwealth.mod.Cost;
import com.commonwealth.mod.village.VillageTicker;
import com.commonwealth.mod.village.Villages;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Does a server with the full pack start? {@code ./gradlew :mod:runPackServer -PwithGeoforge}: a new world, {@link PackVillages} and {@link PackStep1}, 85 seconds of game time, then it stops. With {@code -Pcpus=4} it runs on 2 cores. Log lines: PACK. */
public final class PackServer implements ModInitializer {
    private int wrong;

    @Override
    public void onInitialize() {
        if (!Boolean.getBoolean("commonwealth.packServer")) return;
        if (Boolean.getBoolean("commonwealth.pin")) {       // like the final server: 2 real cores
            try { new ProcessBuilder("pwsh", "-NoProfile", "-Command", "(Get-Process -Id " + ProcessHandle.current().pid() + ").ProcessorAffinity = 0xF").inheritIO().start().waitFor(); } catch (Exception e) { throw new IllegalStateException(e); }
        }
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int tick = server.getTickCount();
            var l = server.overworld();
            try {
                switch (tick) {
                    case 100 -> { wrong += PackVillages.check(l); PackStep1.build(l); Cost.take(); }
                    case 500 -> Commonwealth.LOG.info("PACK cost while everything loads: {}", Cost.take());
                    case 1700 -> {
                        long awake = Villages.of(l).all().stream().filter(v -> VillageTicker.awake(l, v)).count();
                        Commonwealth.LOG.info("PACK cost of {} awake villages: {}; {} processors, village time {}", awake, Cost.take(), Runtime.getRuntime().availableProcessors(), Villages.of(l).all().stream().map(v -> v.clock().time()).toList());
                        if (awake < 4) { wrong++; Commonwealth.LOG.error("PACK BAD: 4 villages should be awake"); }
                        PackStep1.blockChanges(l);
                        wrong += PackStep1.counted(l) + PackVillages.alive(l);
                        PackStep1.write(l);
                    }
                    default -> { return; }
                }
            } catch (Exception e) { wrong++; Commonwealth.LOG.error("PACK villages", e); }
            if (tick == 100) server.tickRateManager().requestGameToSprint(1600);
            if (tick != 1700) return;
            var loader = FabricLoader.getInstance();
            Commonwealth.LOG.info("PACK server {}: {} mods, commonwealth {}, geoforge {}, world {}", wrong == 0 ? "ok" : "BAD", loader.getAllMods().size(), loader.isModLoaded(Commonwealth.MOD_ID),
                    loader.isModLoaded("geoforge"), server.overworld().getChunkSource().getGenerator().getClass().getSimpleName());
            server.halt(false);
        });
    }
}
