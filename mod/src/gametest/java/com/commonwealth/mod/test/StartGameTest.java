package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** The mod loads on a server without any other mod of the pack. */
public final class StartGameTest implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void startsAlone(GameTestHelper h) {
        h.assertTrue(FabricLoader.getInstance().isModLoaded(Commonwealth.MOD_ID), "Commonwealth is not loaded");
        h.assertFalse(FabricLoader.getInstance().isModLoaded("geoforge"), "this run is meant to be without the pack");
        h.succeed();
    }
}
