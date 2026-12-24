package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Does a client with the full pack start and enter a world? {@code ./gradlew :mod:runPackClient -PwithGeoforge}, after runPackServer. Closes itself, also when it gets stuck. Log lines: PACK. */
public final class PackClient implements ClientModInitializer {
    /** A test game that waits for a click holds up every other project's games, so it never stays longer than this. */
    private static final long LIMIT_MS = 5 * 60_000;
    private final long started = System.currentTimeMillis();
    private Screen screen;
    private int ticks;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("commonwealth.packClient")) return;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.screen != screen) {
                screen = client.screen;
                if (screen != null) Commonwealth.LOG.info("PACK client screen: {} \"{}\"", screen.getClass().getName(), screen.getNarrationMessage().getString());
            }
            // the game asks this for every Geoforge world a server made; it is our own test world
            if (screen instanceof BackupConfirmScreen) for (var c : List.copyOf(screen.children())) if (c instanceof Button b && b.getMessage().equals(Component.translatable("selectWorld.backupJoinSkipButton"))) b.onPress();
            if (ticks < 100 && System.currentTimeMillis() - started > LIMIT_MS) {
                ticks = 100;
                Commonwealth.LOG.error("PACK client stuck, stopping: {}", screen == null ? "no screen" : screen.getClass().getName());
                client.stop();
                return;
            }
            if (client.level == null || client.player == null || ++ticks > 100) return;
            if (ticks == 1) PackStep1.afterRestart(client.getSingleplayerServer());
            if (ticks != 100) return;
            var loader = FabricLoader.getInstance();
            Commonwealth.LOG.info("PACK client ok: {} mods, commonwealth {}, in a world at {}", loader.getAllMods().size(), loader.isModLoaded(Commonwealth.MOD_ID),
                    client.player.blockPosition().toShortString());
            client.stop();
        });
    }
}
