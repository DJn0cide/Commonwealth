package com.commonwealth.mod.village;

import com.commonwealth.core.Area;
import com.commonwealth.core.Outline;
import com.commonwealth.mod.Commonwealth;
import com.commonwealth.mod.land.LandWork;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;

/** All villages of one dimension, saved with the world. Beds and jobs are read from what each villager remembers, so it does not matter who gave them out. */
public final class Villages extends SavedData {
    public static final String FILE = "commonwealth_villages";
    public static final SavedData.Factory<Villages> FACTORY = new SavedData.Factory<>(Villages::new, Villages::load, null);
    private static final int VERSION = 1;

    public record Beds(int total, int free) {}

    private final List<Village> villages = new ArrayList<>();
    private final Map<UUID, Village> homes = new HashMap<>();
    private final LandWork landWork = new LandWork(this);
    private final VillageTicker ticker = new VillageTicker(this);
    private int nextId = 1;

    public static Villages of(ServerLevel level) { return level.getDataStorage().computeIfAbsent(FACTORY, FILE); }

    public static void register() {
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if (!(entity instanceof Villager)) return;
            Entity.RemovalReason why = entity.getRemovalReason();
            if (why != null && (why.shouldDestroy() || why == Entity.RemovalReason.CHANGED_DIMENSION)) of(level).leave(entity.getUUID());
        });
    }

    public List<Village> all() { return List.copyOf(villages); }

    /** The same without copying, for loops that change nothing. */
    public List<Village> list() { return Collections.unmodifiableList(villages); }

    public LandWork landWork() { return landWork; }

    public VillageTicker ticker() { return ticker; }

    /** The village this place belongs to, or null. */
    public Village at(BlockPos p) { return Area.owner(villages, Village::area, p.getX(), p.getZ()); }

    /** The village this villager lives in, or null. */
    public Village of(UUID villager) { return homes.get(villager); }

    /** Brings the lists in line with what this villager remembers; about once a second for each. */
    public void update(Villager v) {
        if (!v.isAlive()) return;
        BlockPos home = remembered(v, MemoryModuleType.HOME), job = remembered(v, MemoryModuleType.JOB_SITE);
        Village now = homes.get(v.getUUID()), next;
        if (home != null) next = claim(home);
        else if (job != null) next = claim(job);
        else next = now != null && now.area().covers(v.getBlockX(), v.getBlockZ()) ? now : null;       // no bed, no job: it lives where it stands
        if (next != now) leave(v.getUUID());
        if (next == null) return;
        homes.put(v.getUUID(), next);
        if (next.put(Resident.of(v, home, job))) setDirty();
        BlockPos bell = remembered(v, MemoryModuleType.MEETING_POINT);
        if (bell != null && !bell.equals(next.bell()) && at(bell) == next && !stillThere((ServerLevel) v.level(), next.bell()) && next.centreOn(bell)) { landWork.areaChanged(next); setDirty(); }
    }

    /** The village of a generated structure, new or known already. One that villagers had started on the same land becomes part of it. */
    public Village recognise(ResourceLocation structure, StructureStart start) {
        long chunk = start.getChunkPos().toLong();
        for (Village v : villages) if (v.isFrom(structure, chunk)) return v;
        BoundingBox b = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox)::iterator).orElseThrow();
        BoundingBox first = start.getPieces().getFirst().getBoundingBox();
        BlockPos c = first.getCenter();
        Area area = Outline.of(c.getX(), c.getZ(), b.minX(), b.minZ(), b.maxX(), b.maxZ());
        for (Village v : all()) if (v.structure() == null && area.covers(v.area().x(), v.area().z())) forget(v);      // its villagers report here within a second
        Village v = Village.generated(nextId++, area, first.minY() + 1, structure, chunk);
        villages.add(v);
        landWork.areaChanged(v);
        setDirty();
        return v;
    }

    void cameWith(Village v, List<BlockPos> containers) { for (BlockPos p : containers) if (v.addContainer(p)) setDirty(); }

    void signsCameWith(Village v, List<BlockPos> signs) { for (BlockPos p : signs) if (v.land().addOwnSign(p)) setDirty(); }

    /** Somebody placed a container or sign here: whatever stood there before, this one isn't the village's. */
    public void placed(BlockPos p) { for (Village v : villages) if (v.removeContainer(p) | v.land().removeOwnSign(p)) setDirty(); }

    public void leave(UUID villager) {
        Village v = homes.remove(villager);
        if (v == null) return;
        v.remove(villager);
        setDirty();
    }

    public void forget(Village v) {
        if (!villages.remove(v)) return;
        v.residents().forEach(r -> homes.remove(r.id()));
        setDirty();
    }

    /** Counts the beds on its land. Reads the game's own list of beds, which can touch the disk: for reports, not for every tick. */
    public Beds beds(ServerLevel level, Village v) {
        int[] n = new int[2];
        level.getPoiManager().getInSquare(t -> t.is(PoiTypes.HOME), v.centre(), v.area().span(), PoiManager.Occupancy.ANY).filter(r -> at(r.getPos()) == v).forEach(r -> {
            n[0]++;
            if (r.hasSpace()) n[1]++;
        });
        return new Beds(n[0], n[1]);
    }

    /** No bed and no job block on its land. Can touch the disk, like {@link #beds}. */
    boolean nothingToClaim(ServerLevel level, Village v) {
        return level.getPoiManager().getInSquare(t -> t.is(PoiTypes.HOME) || t.is(PoiTypeTags.ACQUIRABLE_JOB_SITE), v.centre(), v.area().span(), PoiManager.Occupancy.ANY).noneMatch(r -> at(r.getPos()) == v);
    }

    private static boolean stillThere(ServerLevel level, BlockPos bell) { return bell != null && level.getPoiManager().existsAtPosition(PoiTypes.MEETING, bell); }

    private static BlockPos remembered(Villager v, MemoryModuleType<GlobalPos> what) {
        return v.getBrain().getMemory(what).filter(g -> g.dimension() == v.level().dimension()).map(GlobalPos::pos).orElse(null);
    }

    /** The village of a claimed bed or job block: the one covering it, else the nearest that can grow over it, else a new one. */
    private Village claim(BlockPos p) {
        Village v = at(p);
        if (v != null) return v;
        long nearest = Long.MAX_VALUE;
        for (Village o : villages) {
            long d = o.area().distanceSq(p.getX(), p.getZ());
            if (d < nearest && o.area().reaches(p.getX(), p.getZ())) { v = o; nearest = d; }
        }
        if (v != null) v.growTo(p);
        else villages.add(v = new Village(nextId++, Area.around(p.getX(), p.getZ()), p.getY()));
        landWork.areaChanged(v);
        setDirty();
        return v;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider registries) {
        t.putInt("version", VERSION);
        t.putInt("next", nextId);
        ListTag list = new ListTag();
        for (Village v : villages) list.add(v.save());
        t.put("villages", list);
        return t;
    }

    public static Villages load(CompoundTag t, HolderLookup.Provider registries) {
        Villages all = new Villages();
        if (t.getInt("version") > VERSION) Commonwealth.LOG.warn("Villages were saved by a newer Commonwealth (format {}); what this one doesn't know is lost", t.getInt("version"));
        ListTag list = t.getList("villages", Tag.TAG_COMPOUND);
        int broken = 0;
        all.nextId = Math.max(1, t.getInt("next"));
        for (int i = 0; i < list.size(); i++) {
            Village v = Village.load(list.getCompound(i)).orElse(null);
            if (v == null) { broken++; continue; }
            all.villages.add(v);
            all.nextId = Math.max(all.nextId, v.id() + 1);
            for (Resident r : List.copyOf(v.residents())) if (all.homes.putIfAbsent(r.id(), v) != null) v.remove(r.id());
        }
        if (broken > 0) Commonwealth.LOG.warn("Left out {} broken villages of {}", broken, list.size());
        return all;
    }
}
