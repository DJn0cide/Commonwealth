package com.commonwealth.mod.test;

import com.commonwealth.mod.Commonwealth;
import com.commonwealth.mod.command.CommonwealthCommand;
import com.commonwealth.mod.village.GeneratedVillages;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.Container;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** Part of {@link PackServer}: every village type of the pack is known and gets a sensible area, and real ones are found with their containers. Log lines: PACK. */
final class PackVillages {
    private PackVillages() {}

    /** A village that is kept awake until {@link #alive}. */
    private static BlockPos watched;

    /** The number of things wrong. */
    static int check(ServerLevel l) throws java.io.IOException {
        int wrong = 0, types = 0;
        List<String> unchecked = new ArrayList<>();
        var registry = l.registryAccess().registryOrThrow(Registries.STRUCTURE);
        List<String> missing = new ArrayList<>();
        try (var in = new InputStreamReader(PackVillages.class.getResourceAsStream("/data/commonwealth/tags/worldgen/structure/village.json"))) {
            for (JsonElement e : JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("values")) {
                String id = e.isJsonObject() ? e.getAsJsonObject().get("id").getAsString() : e.getAsString();
                if (!id.startsWith("#") && !registry.containsKey(ResourceLocation.parse(id))) missing.add(id);
            }
        }
        if (!missing.isEmpty()) { wrong++; Commonwealth.LOG.error("PACK villages listed but not in the pack: {}", missing); }
        registry.keySet().stream().filter(id -> id.getPath().matches("(.*/)?village_.*") && !registry.wrapAsHolder(registry.get(id)).is(GeneratedVillages.VILLAGES)).forEach(id -> Commonwealth.LOG.warn("PACK looks like a village but isn't listed: {}", id));
        // one of each, laid out on real ground far apart, on a list of their own
        Villages own = new Villages();
        for (var holder : registry.getTagOrEmpty(GeneratedVillages.VILLAGES)) {
            ResourceLocation id = holder.unwrapKey().orElseThrow().location();
            StructureStart start = StructureStart.INVALID_START;
            for (int i = 0; i < 12 && !start.isValid(); i++) start = layout(l, holder.value(), new ChunkPos(1000 + 60 * types, 60 * i));
            if (!start.isValid()) {         // a mod with its own idea of where it may stand (witch village): try around the nearest place with its biome
                var biome = l.findClosestBiome3d(b -> holder.value().biomes().contains(b), new BlockPos(0, 64, 0), 6400, 64, 64);
                ChunkPos c = biome == null ? null : new ChunkPos(biome.getFirst());
                for (int i = 0; c != null && i < 400 && !start.isValid(); i++) start = layout(l, holder.value(), new ChunkPos(c.x + i % 20 - 10, c.z + i / 20 - 10));
            }
            types++;
            if (!start.isValid()) { unchecked.add(id.toString()); continue; }
            Village v = own.recognise(id, start);
            BoundingBox b = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox)::iterator).orElseThrow();
            boolean ok = v.area().covers(b.minX(), b.minZ()) && v.area().covers(b.maxX(), b.maxZ()) && v.area().span() >= 24 && v.area().span() <= 200 && b.isInside(v.centre().getX(), b.minY(), v.centre().getZ());
            if (!ok) wrong++;
            Commonwealth.LOG.info("PACK {} {}: {} pieces, {} x {} blocks, reaches {} from its centre", ok ? "type" : "BAD type", id, start.getPieces().size(), b.getXSpan(), b.getZSpan(), v.area().span());
        }
        // three that the world made itself, each kept awake by a player
        for (int i = 0; i < 3; i++) {
            BlockPos at = l.findNearestMapStructure(StructureTags.VILLAGE, new BlockPos(i * 6000, 64, i * 3000), 60, false);
            if (at == null) { wrong++; Commonwealth.LOG.error("PACK no village near {}", i * 6000); continue; }
            ChunkPos cp = new ChunkPos(at);
            var first = l.getChunk(cp.x, cp.z);
            StructureStart start = first.getAllStarts().entrySet().stream().filter(e -> e.getValue().isValid() && registry.wrapAsHolder(e.getKey()).is(GeneratedVillages.VILLAGES)).findFirst().orElseThrow().getValue();
            BoundingBox b = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox)::iterator).orElseThrow();
            int containers = 0, noted = 0;
            Village v = null;
            for (int x = b.minX() >> 4; x <= b.maxX() >> 4; x++) for (int z = b.minZ() >> 4; z <= b.maxZ() >> 4; z++) for (BlockEntity be : l.getChunk(x, z).getBlockEntities().values()) {
                BlockPos p = be.getBlockPos();
                if (!(be instanceof Container) || start.getPieces().stream().noneMatch(piece -> piece.getBoundingBox().isInside(p))) continue;
                containers++;
                v = Villages.of(l).at(p);
                if (v != null && v.cameWithIt(p)) noted++;
            }
            v = Villages.of(l).at(start.getPieces().getFirst().getBoundingBox().getCenter());
            boolean ok = v != null && v.structure() != null && containers == noted && containers > 0;
            if (!ok) wrong++;
            Commonwealth.LOG.info("PACK {} village: containers {}, noted {}", ok ? "real" : "BAD real", containers, noted);
            if (v == null) continue;
            BlockPos c = v.centre();
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) l.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true);
            TestPlayers.join(l, c.above(40), GameType.CREATIVE).getAbilities().flying = true;
            if (watched == null) watched = c;
        }
        Commonwealth.LOG.info("PACK villages: {} types, {} wrong, found no place to try {}, {} new chunks without their village's start", types, wrong, unchecked, GeneratedVillages.MISSED.get());
        return wrong;
    }

    /** Some time later: villagers have found their beds and the village knows them. The number of things wrong. */
    static int alive(ServerLevel l) {
        if (watched == null) return 1;
        Village v = Villages.of(l).at(watched);
        CommonwealthCommand.report(l, watched).forEach(line -> Commonwealth.LOG.info("PACK   {}", line));
        if (v != null) {        // the daily check of a whole village, as fast as the time per tick allows
            var work = Villages.of(l).landWork();
            for (int i = 0; i < 1000 && !work.idle(); i++) work.tick(l, i * 20L);
            long[] all = work.cost();
            Commonwealth.LOG.info("PACK land since the start: {} ms, at most {} ms a tick, {} ticks over 1 ms", all[1] / 10_000 / 100., all[0] / 10_000 / 100., all[2]);
            int kept = v.land().pieces().size(), ticks = 0;
            for (int round = 1; round <= 5; round++, ticks = 0) {
                work.checkAgain(l, v);
                for (; ticks < 1000 && !work.idle(); ticks++) work.tick(l, ticks * 20L);
                long[] c = work.cost();
                Commonwealth.LOG.info("PACK land: check {} of the whole village {} ms over {} ticks, at most {} ms a tick, {} over 1 ms", round, c[1] / 10_000 / 100., ticks, c[0] / 10_000 / 100., c[2]);
            }
            for (var p : v.land().pens()) Commonwealth.LOG.info("PACK pen {} of {} blocks at {}", p.id(), p.cells().size(), p.cells().iterator().next());
            if (kept != v.land().pieces().size()) { Commonwealth.LOG.error("PACK BAD land: {} pieces, after checking again {}", kept, v.land().pieces().size()); v = null; }
        }
        boolean ok = v != null && v.structure() != null && Villages.of(l).beds(l, v).total() > 0 && !v.residents().isEmpty();
        Commonwealth.LOG.info("PACK {} village", ok ? "living" : "BAD living");
        return ok ? 0 : 1;
    }

    private static StructureStart layout(ServerLevel l, Structure s, ChunkPos at) {
        var source = l.getChunkSource();
        return s.generate(l.registryAccess(), source.getGenerator(), source.getGenerator().getBiomeSource(), source.randomState(), l.getStructureManager(), l.getSeed(), at, 0, l, b -> true);
    }
}
