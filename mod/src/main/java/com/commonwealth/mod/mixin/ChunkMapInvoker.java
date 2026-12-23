package com.commonwealth.mod.mixin;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Looks at a chunk that is already there, without asking for it to be loaded. */
@Mixin(ChunkMap.class)
public interface ChunkMapInvoker {
    @Invoker("getVisibleChunkIfPresent") ChunkHolder commonwealth$visible(long pos);
}
