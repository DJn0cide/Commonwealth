package com.commonwealth.mod.village;

import com.commonwealth.core.Area;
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

/** One village: where it is and who lives there. Only {@link Villages} changes it. */
public final class Village {
    private final int id;
    private Area area;
    private int y;
    private BlockPos bell;
    private final Map<UUID, Resident> residents = new LinkedHashMap<>();

    Village(int id, Area area, int y) { this.id = id; this.area = area; this.y = y; }

    public int id() { return id; }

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
        t.putInt("radius", area.radius());
        if (bell != null) t.put("bell", NbtUtils.writeBlockPos(bell));
        ListTag list = new ListTag();
        for (Resident r : residents.values()) list.add(r.save());
        t.put("residents", list);
        return t;
    }

    /** Empty if the entry makes no sense; residents that make none are left out. */
    static Optional<Village> load(CompoundTag t) {
        int radius = t.getInt("radius");
        if (t.getInt("id") <= 0 || radius < Area.START || radius > Area.MAX) return Optional.empty();
        Village v = new Village(t.getInt("id"), new Area(t.getInt("x"), t.getInt("z"), radius), t.getInt("y"));
        v.bell = NbtUtils.readBlockPos(t, "bell").orElse(null);
        ListTag list = t.getList("residents", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) Resident.load(list.getCompound(i)).ifPresent(v::put);
        return Optional.of(v);
    }
}
