package com.commonwealth.mod.mixin;

import com.commonwealth.mod.village.Villages;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Where the game tells its own list of beds and job blocks about a change. World generation comes by here on other threads; new chunks are looked through later instead. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void commonwealth$changed(BlockPos p, BlockState old, BlockState now, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (self.getServer().isSameThread()) Villages.of(self).landWork().changed(p, old, now);
    }
}
