package com.commonwealth.mod.mixin;

import com.commonwealth.mod.Cost;
import com.commonwealth.mod.village.Villages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Once a second a villager tells the village where its bed and job are. By game time, not by its own ticks: ServerCore can skip those. */
@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Unique private long commonwealth$next;

    @Inject(method = "customServerAiStep", at = @At("TAIL"))
    private void commonwealth$update(CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        long now = self.level().getGameTime();
        if (now < commonwealth$next) return;
        commonwealth$next = now + 20;
        long start = System.nanoTime();
        Villages.of((ServerLevel) self.level()).update(self);
        Cost.add(start);
    }
}
