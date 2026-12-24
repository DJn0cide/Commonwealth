package com.commonwealth.mod;

import com.commonwealth.mod.command.CommonwealthCommand;
import com.commonwealth.mod.land.LandWork;
import com.commonwealth.mod.village.GeneratedVillages;
import com.commonwealth.mod.village.VillageTicker;
import com.commonwealth.mod.village.Villages;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Entry point. */
public final class Commonwealth implements ModInitializer {
    public static final String MOD_ID = "commonwealth";
    public static final Logger LOG = LoggerFactory.getLogger("Commonwealth");

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(MOD_ID, path); }

    @Override
    public void onInitialize() {
        Villages.register();
        GeneratedVillages.register();
        LandWork.register();
        VillageTicker.register();
        Cost.register();
        CommonwealthCommand.register();
        LOG.info("Commonwealth loaded");
    }
}
