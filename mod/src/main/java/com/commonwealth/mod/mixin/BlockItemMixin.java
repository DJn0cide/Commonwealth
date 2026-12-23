package com.commonwealth.mod.mixin;

import com.commonwealth.mod.village.Villages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A container somebody places is theirs, even where one of the village's stood. */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "placeBlock", at = @At("RETURN"))
    private void commonwealth$placed(BlockPlaceContext c, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && state.hasBlockEntity() && c.getLevel() instanceof ServerLevel level) Villages.of(level).placed(c.getClickedPos());
    }
}
