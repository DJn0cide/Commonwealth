package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Does a server with the full pack start? {@code ./gradlew :mod:runPackServer -PwithGeoforge}: a new world, 5 seconds, then it stops. Log lines: PACK. */
public final class PackServer implements ModInitializer {
    @Override
    public void onInitialize() {
        if (!Boolean.getBoolean("commonwealth.packServer")) return;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() != 100) return;
            var loader = FabricLoader.getInstance();
            Commonwealth.LOG.info("PACK server ok: {} mods, commonwealth {}, geoforge {}, world {}", loader.getAllMods().size(), loader.isModLoaded(Commonwealth.MOD_ID),
                    loader.isModLoaded("geoforge"), server.overworld().getChunkSource().getGenerator().getClass().getSimpleName());
            server.halt(false);
        });
    }
}
