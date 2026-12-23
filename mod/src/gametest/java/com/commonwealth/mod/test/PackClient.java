package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Does a client with the full pack start and enter a world? {@code ./gradlew :mod:runPackClient -PwithGeoforge}, after runPackServer. Closes itself. Log lines: PACK. */
public final class PackClient implements ClientModInitializer {
    private int ticks;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("commonwealth.packClient")) return;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.player == null || ++ticks != 100) return;
            var loader = FabricLoader.getInstance();
            Commonwealth.LOG.info("PACK client ok: {} mods, commonwealth {}, in a world at {}", loader.getAllMods().size(), loader.isModLoaded(Commonwealth.MOD_ID),
                    client.player.blockPosition().toShortString());
            client.stop();
        });
    }
}
