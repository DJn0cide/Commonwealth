package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Does a server with the full pack start? {@code ./gradlew :mod:runPackServer -PwithGeoforge}: a new world, 25 seconds of game time, {@link PackVillages}, then it stops. Log lines: PACK. */
public final class PackServer implements ModInitializer {
    private int wrong;

    @Override
    public void onInitialize() {
        if (!Boolean.getBoolean("commonwealth.packServer")) return;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int tick = server.getTickCount();
            if (tick != 100 && tick != 500) return;
            try { wrong += tick == 100 ? PackVillages.check(server.overworld()) : PackVillages.alive(server.overworld()); } catch (Exception e) { wrong++; Commonwealth.LOG.error("PACK villages", e); }
            if (tick == 100) { server.tickRateManager().requestGameToSprint(400); return; }
            var loader = FabricLoader.getInstance();
            Commonwealth.LOG.info("PACK server {}: {} mods, commonwealth {}, geoforge {}, world {}", wrong == 0 ? "ok" : "BAD", loader.getAllMods().size(), loader.isModLoaded(Commonwealth.MOD_ID),
                    loader.isModLoaded("geoforge"), server.overworld().getChunkSource().getGenerator().getClass().getSimpleName());
            server.halt(false);
        });
    }
}
