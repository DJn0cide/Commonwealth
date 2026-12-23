package com.commonwealth.mod.village;

import com.commonwealth.mod.Commonwealth;
import com.commonwealth.mod.mixin.ChunkMapInvoker;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** Finds the villages the world generated, from the game's own records in each chunk. Loads no chunk. */
public final class GeneratedVillages {
    /** Structures that are villages: {@code data/commonwealth/tags/worldgen/structure/village.json}. */
    public static final TagKey<Structure> VILLAGES = TagKey.create(Registries.STRUCTURE, Commonwealth.id("village"));
    /** New chunks of a village whose first chunk was not at hand, so their containers were not noted. */
    public static final AtomicInteger MISSED = new AtomicInteger();

    private GeneratedVillages() {}

    public static void register() {
        ServerChunkEvents.CHUNK_GENERATE.register((level, chunk) -> onServer(level, () -> generated(level, chunk)));
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> { if (!chunk.getAllStarts().isEmpty()) onServer(level, () -> loaded(level, chunk)); });
    }

    private static void onServer(ServerLevel level, Runnable r) { if (level.getServer().isSameThread()) r.run(); else level.getServer().execute(r); }

    /** The chunk a village starts in: also finds villages older than this mod. */
    public static void loaded(ServerLevel level, LevelChunk chunk) {
        chunk.getAllStarts().forEach((structure, start) -> { if (start.isValid() && isVillage(level, structure)) recognise(level, structure, start); });
    }

    /** A brand-new chunk: whatever containers and signs stand in a village's buildings came with it. */
    public static void generated(ServerLevel level, LevelChunk chunk) {
        chunk.getAllReferences().forEach((structure, starts) -> {
            if (starts.isEmpty() || !isVillage(level, structure)) return;
            for (LongIterator it = starts.iterator(); it.hasNext(); ) {
                StructureStart start = start(level, chunk, structure, it.nextLong());
                if (start == null) { MISSED.incrementAndGet(); continue; }
                if (!start.isValid()) continue;
                List<BlockPos> found = new ArrayList<>(), signs = new ArrayList<>();
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos p = be.getBlockPos();
                    boolean sign = be instanceof SignBlockEntity;
                    if ((sign || be instanceof Container) && start.getPieces().stream().anyMatch(piece -> piece.getBoundingBox().isInside(p))) (sign ? signs : found).add(p);
                }
                Village v = recognise(level, structure, start);
                Villages.of(level).cameWith(v, found);
                Villages.of(level).signsCameWith(v, signs);
            }
        });
    }

    private static Village recognise(ServerLevel level, Structure structure, StructureStart start) { return Villages.of(level).recognise(registry(level).getKey(structure), start); }

    private static StructureStart start(ServerLevel level, LevelChunk chunk, Structure structure, long at) {
        if (chunk.getPos().toLong() == at) return chunk.getStartForStructure(structure);
        ChunkHolder holder = ((ChunkMapInvoker) level.getChunkSource().chunkMap).commonwealth$visible(at);
        ChunkAccess first = holder == null ? null : holder.getChunkIfPresentUnchecked(ChunkStatus.STRUCTURE_STARTS);
        return first == null ? null : first.getStartForStructure(structure);
    }

    private static boolean isVillage(ServerLevel level, Structure structure) { return registry(level).wrapAsHolder(structure).is(VILLAGES); }

    private static Registry<Structure> registry(ServerLevel level) { return level.registryAccess().registryOrThrow(Registries.STRUCTURE); }
}
