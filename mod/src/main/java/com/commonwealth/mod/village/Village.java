package com.commonwealth.mod.village;

import com.commonwealth.core.Area;
import com.commonwealth.core.Circle;
import com.commonwealth.core.Outline;
import com.commonwealth.core.VillageClock;
import com.commonwealth.mod.land.Land;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

/** One village: where it is and who lives there. Only {@link Villages} changes it. */
public final class Village {
    private final int id;
    private Area area;
    private int y;
    private BlockPos bell;
    private ResourceLocation structure;     // null: built by somebody
    private long startChunk;
    private final LongOpenHashSet containers = new LongOpenHashSet();
    private Land land = new Land();
    private final Map<UUID, Resident> residents = new LinkedHashMap<>();
    private VillageClock clock = new VillageClock(0);
    /** The village's own time when it was first found without residents, or -1. */
    private long emptySince = -1;

    Village(int id, Area area, int y) { this.id = id; this.area = area; this.y = y; }

    static Village generated(int id, Area area, int y, ResourceLocation structure, long startChunk) {
        Village v = new Village(id, area, y);
        v.structure = structure;
        v.startChunk = startChunk;
        return v;
    }

    public int id() { return id; }

    /** What it was generated as, or null if somebody built it. */
    public ResourceLocation structure() { return structure; }

    /** Its fields, pens and vineyards. */
    public Land land() { return land; }

    public VillageClock clock() { return clock; }

    /** Built by somebody, and without a resident for a day of its own time. After a yes it asks for another day. A generated village stays: its land and containers are still its own. */
    boolean lonely() {
        if (structure != null || !residents.isEmpty()) { emptySince = -1; return false; }
        if (emptySince < 0) emptySince = clock.time();
        if (clock.time() - emptySince < VillageClock.DAY) return false;
        emptySince = clock.time();
        return true;
    }

    boolean isFrom(ResourceLocation s, long chunk) { return s.equals(structure) && startChunk == chunk; }

    /** Containers that came with the village, as packed positions. */
    public LongSet containers() { return LongSets.unmodifiable(containers); }

    public boolean cameWithIt(BlockPos container) { return containers.contains(container.asLong()); }

    boolean addContainer(BlockPos p) { return containers.add(p.asLong()); }

    boolean removeContainer(BlockPos p) { return containers.remove(p.asLong()); }

    public Area area() { return area; }

    public BlockPos centre() { return new BlockPos(area.x(), y, area.z()); }

    /** The bell that is its centre, or null. */
    public BlockPos bell() { return bell; }

    public Collection<Resident> residents() { return Collections.unmodifiableCollection(residents.values()); }

    void growTo(BlockPos p) { area = area.grownTo(p.getX(), p.getZ()); }

    /** The bell becomes the centre, unless somebody's bed or job block would then be out of reach. */
    boolean centreOn(BlockPos newBell) {
        List<int[]> places = new ArrayList<>();
        for (Resident r : residents.values()) for (BlockPos p : new BlockPos[]{r.home(), r.job()}) if (p != null && area.covers(p.getX(), p.getZ())) places.add(new int[]{p.getX(), p.getZ()});
        Area moved = area.movedTo(newBell.getX(), newBell.getZ(), places.toArray(int[][]::new));
        if (moved.x() != newBell.getX() || moved.z() != newBell.getZ()) return false;
        area = moved;
        y = newBell.getY();
        bell = newBell.immutable();
        return true;
    }

    /** True if this is news. */
    boolean put(Resident r) { return !r.equals(residents.put(r.id(), r)); }

    void remove(UUID villager) { residents.remove(villager); }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("id", id);
        t.putInt("x", area.x());
        t.putInt("y", y);
        t.putInt("z", area.z());
        switch (area) {
            case Circle c -> t.putInt("radius", c.radius());
            case Outline o -> t.putIntArray("outline", new int[]{o.minX(), o.minZ(), o.maxX(), o.maxZ(), o.grown()});
        }
        if (structure != null) {
            t.putString("structure", structure.toString());
            t.putLong("start", startChunk);
            t.putLongArray("containers", containers.toLongArray());
        }
        if (bell != null) t.put("bell", NbtUtils.writeBlockPos(bell));
        ListTag list = new ListTag();
        for (Resident r : residents.values()) list.add(r.save());
        t.put("residents", list);
        t.put("land", land.save());
        t.putLong("clock", clock.time());
        t.putLong("emptySince", emptySince);
        return t;
    }

    /** Empty if the entry makes no sense; residents that make none are left out. */
    static Optional<Village> load(CompoundTag t) {
        Area area = area(t);
        if (t.getInt("id") <= 0 || area == null) return Optional.empty();
        Village v = new Village(t.getInt("id"), area, t.getInt("y"));
        v.structure = ResourceLocation.tryParse(t.getString("structure"));
        if (t.getString("structure").isEmpty()) v.structure = null;
        v.startChunk = t.getLong("start");
        v.land = Land.load(t.getCompound("land"));
        v.clock = new VillageClock(t.getLong("clock"));
        v.emptySince = t.contains("emptySince") ? t.getLong("emptySince") : -1;
        for (long p : t.getLongArray("containers")) v.containers.add(p);
        v.bell = NbtUtils.readBlockPos(t, "bell").orElse(null);
        ListTag list = t.getList("residents", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) Resident.load(list.getCompound(i)).ifPresent(v::put);
        return Optional.of(v);
    }

    private static Area area(CompoundTag t) {
        int x = t.getInt("x"), z = t.getInt("z"), radius = t.getInt("radius");
        int[] o = t.getIntArray("outline");
        if (o.length == 5) return o[0] <= o[2] && o[1] <= o[3] && o[4] >= 0 && o[4] <= Outline.MAX_GROWTH ? new Outline(x, z, o[0], o[1], o[2], o[3], o[4]) : null;
        return radius >= Circle.START && radius <= Circle.MAX ? new Circle(x, z, radius) : null;
    }
}
