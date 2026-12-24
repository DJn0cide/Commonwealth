package com.commonwealth.mod.land;

import com.commonwealth.core.Area;
import com.commonwealth.core.Cell;
import com.commonwealth.core.FieldShape;
import com.commonwealth.core.PenShape;
import com.commonwealth.mod.Cost;
import com.commonwealth.mod.village.Village;
import com.commonwealth.mod.village.Villages;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Keeps the land of all villages of a dimension up to date. Three kinds of work, a little each tick: look through a chunk, put a village's plots and vines together, follow a gate to
 * its pen. Changes only mark a village; the work is done once a second at most. Never loads a chunk: what lies in unloaded ones stays as last known.
 */
public final class LandWork {
    /** Stop taking new work after this long in one tick. */
    private static final long BUDGET_NS = 300_000;
    /** Blocks looked at in one go, a few hundredths of a millisecond. */
    private static final int SLICE = 16;
    private static final int DAY = 24000;

    private final Villages villages;
    private final LongLinkedOpenHashSet chunks = new LongLinkedOpenHashSet();
    private final LinkedHashSet<Village> marked = new LinkedHashSet<>();
    private Job job;
    private int groupings;
    private long worstNs, totalNs, slowTicks;

    /** Work on one village that takes several slices. True when done. */
    private interface Job { boolean step(ServerLevel level); }

    public LandWork(Villages villages) { this.villages = villages; }

    public static void register() {
        LandBlocks.register();
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            long at = chunk.getPos().toLong();
            if (level.getServer().isSameThread()) Villages.of(level).landWork().chunks.add(at); else level.getServer().execute(() -> Villages.of(level).landWork().chunks.add(at));
        });
        ServerTickEvents.END_WORLD_TICK.register(level -> Villages.of(level).landWork().tick(level, level.getGameTime()));
    }

    /** How often plots were put together, for tests. */
    public int groupings() { return groupings; }

    /** Since the last call: the longest tick and all time spent, in nanoseconds, and the ticks over 1 ms. */
    public long[] cost() {
        long[] c = {worstNs, totalNs, slowTicks};
        worstNs = totalNs = slowTicks = 0;
        return c;
    }

    public boolean idle() { return chunks.isEmpty() && marked.isEmpty() && job == null && villages.all().stream().noneMatch(v -> v.land().groupsStale || v.land().pensStale); }

    static long chunkOf(long pos) { return ChunkPos.asLong(BlockPos.getX(pos) >> 4, BlockPos.getZ(pos) >> 4); }

    /** A new village, or one whose area changed: look at what it hasn't seen yet. Neighbours may have lost or won land. */
    public void areaChanged(Village v) {
        forChunks(v, c -> { if (!v.land().scanned.contains(c)) chunks.add(c); });
        for (Village o : villages.all()) if (touch(o, v)) o.land().groupsStale = o.land().pensStale = true;
    }

    /** The daily repair: look through every loaded chunk of the village again. */
    public void checkAgain(ServerLevel level, Village v) {
        forChunks(v, c -> {
            if (level.getChunkSource().getChunkNow(ChunkPos.getX(c), ChunkPos.getZ(c)) == null) return;
            v.land().scanned.remove(c);
            chunks.add(c);
        });
        v.land().groupsStale = v.land().pensStale = true;
    }

    /** Every block change in the dimension comes by here, so it must cost next to nothing. */
    public void changed(BlockPos p, BlockState old, BlockState now) {
        LandBlocks.Sort was = LandBlocks.sort(old), is = LandBlocks.sort(now);
        boolean pens = old.blocksMotion() != now.blocksMotion() || old.is(LandBlocks.PEN_GROUND) != now.is(LandBlocks.PEN_GROUND);
        if (was == is && !pens) return;
        long at = p.asLong(), chunk = chunkOf(at);
        for (Village v : villages.list()) {
            if (!near(v, p.getX(), p.getZ()) || !v.land().scanned.contains(chunk)) continue;
            Land land = v.land();
            if (was != is) {
                if (was != LandBlocks.Sort.NOTHING && land.known(was).remove(at)) { land.stale(was); villages.setDirty(); }
                if (is != LandBlocks.Sort.NOTHING && land.known(is).add(at)) { land.stale(is); villages.setDirty(); }
            }
            if (pens && !land.pensStale) for (LongIterator it = land.gates.iterator(); it.hasNext(); ) {
                long g = it.nextLong();
                if (Math.abs(BlockPos.getX(g) - p.getX()) <= 64 && Math.abs(BlockPos.getZ(g) - p.getZ()) <= 64 && Math.abs(BlockPos.getY(g) - p.getY()) <= 16) { land.pensStale = true; break; }
            }
        }
    }

    public void tick(ServerLevel level, long time) {
        long start = System.nanoTime();
        if (time % 20 == 0) for (Village v : villages.list()) {
            Land land = v.land();
            boolean due = land.nextCheck != 0 && time >= land.nextCheck && level.getChunkSource().getChunkNow(v.area().x() >> 4, v.area().z() >> 4) != null;
            if (land.nextCheck == 0 || due) { land.nextCheck = time + DAY; villages.setDirty(); }
            if (due) checkAgain(level, v);
            if (land.groupsStale || land.pensStale) marked.add(v);
        }
        do {
            if (!chunks.isEmpty()) look(level, chunks.removeFirstLong());
            else if (job != null) { if (job.step(level)) job = null; }
            else if (!marked.isEmpty()) {
                Village v = marked.removeFirst();
                if (!villages.list().contains(v)) continue;
                job = v.land().groupsStale ? new Group(v) : v.land().pensStale ? new Sweep(v) : null;
                if (v.land().groupsStale || v.land().pensStale) marked.add(v);
            } else break;
        } while (System.nanoTime() - start < BUDGET_NS);
        long took = System.nanoTime() - start;
        worstNs = Math.max(worstNs, took);
        totalNs += took;
        if (took > 1_000_000) slowTicks++;
        Cost.add(start);
    }

    private void look(ServerLevel level, long at) {
        List<Village> who = new ArrayList<>();
        for (Village v : villages.list()) if (near(v, (ChunkPos.getX(at) << 4) + 8, (ChunkPos.getZ(at) << 4) + 8) && !v.land().scanned.contains(at)) who.add(v);
        if (who.isEmpty()) return;
        LevelChunk chunk = level.getChunkSource().getChunkNow(ChunkPos.getX(at), ChunkPos.getZ(at));
        if (chunk == null) return;
        Map<LandBlocks.Sort, LongOpenHashSet> found = new EnumMap<>(LandBlocks.Sort.class);
        for (LandBlocks.Sort s : LandBlocks.Sort.values()) if (s != LandBlocks.Sort.NOTHING) found.put(s, new LongOpenHashSet());
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection s = sections[i];
            if (s.hasOnlyAir() || !s.maybeHas(b -> LandBlocks.sort(b) != LandBlocks.Sort.NOTHING)) continue;
            int x0 = chunk.getPos().getMinBlockX(), y0 = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i)), z0 = chunk.getPos().getMinBlockZ();
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                LandBlocks.Sort sort = LandBlocks.sort(s.getBlockState(x, y, z));
                if (sort != LandBlocks.Sort.NOTHING) found.get(sort).add(BlockPos.asLong(x0 + x, y0 + y, z0 + z));
            }
        }
        for (Village v : who) if (v.land().replace(at, found)) villages.setDirty();
    }

    private static Set<Cell> own(LongOpenHashSet blocks, Village v, List<Village> rivals) {
        Set<Cell> out = new HashSet<>();
        for (LongIterator it = blocks.iterator(); it.hasNext(); ) {
            Cell c = Piece.cell(it.nextLong());
            if (Area.owner(rivals, Village::area, c.x(), c.z()) == v) out.add(c);
        }
        return out;
    }

    /** The village and those whose land may overlap its own, oldest first. */
    private List<Village> rivals(Village v) { return villages.list().stream().filter(o -> touch(o, v)).toList(); }

    private static boolean touch(Village a, Village b) {
        long reach = a.area().span() + b.area().span();
        return Math.abs((long) a.area().x() - b.area().x()) <= reach && Math.abs((long) a.area().z() - b.area().z()) <= reach;
    }

    private static boolean near(Village v, int x, int z) {
        int reach = v.area().span() + 16;
        return Math.abs((long) x - v.area().x()) <= reach && Math.abs((long) z - v.area().z()) <= reach;
    }

    private static void forChunks(Village v, java.util.function.LongConsumer each) {
        int x = v.area().x(), z = v.area().z(), r = v.area().span();
        for (int cx = x - r >> 4; cx <= x + r >> 4; cx++) for (int cz = z - r >> 4; cz <= z + r >> 4; cz++) each.accept(ChunkPos.asLong(cx, cz));
    }

    /** Puts the plots and vines of one village together, then reads its signs. */
    private final class Group implements Job {
        private final Village village;
        private final List<Village> rivals;
        private final Map<Cell, Integer> before = new HashMap<>();
        private FieldShape.Grouping fields, vines;
        private boolean news;

        Group(Village v) {
            village = v;
            rivals = rivals(v);
            v.land().groupsStale = false;
            groupings++;
        }

        @Override public boolean step(ServerLevel level) {
            Land land = village.land();
            if (fields == null) {
                for (Piece p : land.fields()) for (Cell c : p.cells()) before.put(c, p.id());
                fields = FieldShape.fieldsOf(own(land.farmland, village, rivals), (a, gap, b) -> {
                    LevelChunk chunk = level.getChunkSource().getChunkNow(gap.x() >> 4, gap.z() >> 4);
                    return chunk == null ? before.containsKey(a) && before.get(a).equals(before.get(b)) : LandBlocks.isWater(chunk, new BlockPos(gap.x(), gap.y(), gap.z()));
                });
            } else if (vines == null) {
                if (!fields.step(SLICE)) return false;
                news = land.set(Piece.Kind.FIELD, fields.pieces());
                vines = FieldShape.vineyardsOf(own(land.vines, village, rivals));
            } else if (vines.step(SLICE)) {
                news |= land.set(Piece.Kind.VINEYARD, vines.pieces());
                if (land.readSigns() | news) villages.setDirty();
                return true;
            }
            return false;
        }
    }

    /** Follows the gates of one village, one at a time. */
    private final class Sweep implements Job {
        private final Village village;
        private final long[] gates;
        private final List<Village> rivals;
        private final List<Set<Cell>> pens = new ArrayList<>();
        private int next;
        /** Where to try next for the gate being followed, and the place being filled. */
        private final Deque<Cell> starts = new ArrayDeque<>();
        private PenShape.Fill fill;

        Sweep(Village v) {
            village = v;
            gates = v.land().gates.toLongArray();
            java.util.Arrays.sort(gates);
            rivals = rivals(v);
            v.land().pensStale = false;
        }

        @Override public boolean step(ServerLevel level) {
            if (fill != null) {
                if (fill.step(SLICE)) { filled(level, fill.result()); fill = null; }
            } else if (!starts.isEmpty()) {
                Cell start = starts.poll();
                if (pens.stream().anyMatch(q -> q.contains(start))) otherSide(start);
                else fill = new PenShape.Fill(start, ground(level));
                last = start;
            } else if (next < gates.length) follow(level, BlockPos.of(gates[next++]));
            else {
                boolean news = village.land().set(Piece.Kind.PEN, pens);
                if (village.land().readSigns() | news) villages.setDirty();
                return true;
            }
            return false;
        }

        private BlockPos gate;
        private Cell last;

        private PenShape.Ground ground(ServerLevel level) {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            return (x, y, z) -> {
                LevelChunk c = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
                return c == null ? PenShape.Block.UNKNOWN : LandBlocks.forAnimals(c, p.set(x, y, z));
            };
        }

        private void follow(ServerLevel level, BlockPos at) {
            if (Area.owner(rivals, Village::area, at.getX(), at.getZ()) != village) return;
            gate = at;
            LevelChunk home = level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4);
            if (home == null) { keep(at); return; }
            BlockState s = home.getBlockState(at);
            Direction d = s.hasProperty(FenceGateBlock.FACING) ? s.getValue(FenceGateBlock.FACING) : Direction.NORTH;
            for (BlockPos side : new BlockPos[]{at.relative(d), at.relative(d.getOpposite())}) for (int dy : new int[]{0, -1, 1}) starts.add(new Cell(side.getX(), side.getY() + dy, side.getZ()));
        }

        /** This side of the gate is settled: leave out the other heights to try there. */
        private void otherSide(Cell done) { starts.removeIf(c -> c.x() == done.x() && c.z() == done.z()); }

        private void filled(ServerLevel level, PenShape.Result r) {
            if (r.state() == PenShape.State.NONE) return;
            otherSide(last);
            if (r.state() == PenShape.State.UNKNOWN) { keep(gate); return; }
            int earth = 0;
            for (Cell c : r.floor()) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(c.x() >> 4, c.z() >> 4);
                if (chunk == null) { keep(gate); return; }      // gone while it was being followed
                if (chunk.getBlockState(new BlockPos(c.x(), c.y() - 1, c.z())).is(LandBlocks.PEN_GROUND)) earth++;
            }
            if (PenShape.earthy(earth, r.floor().size())) pens.add(r.floor());
        }

        /** Not all of it is loaded: what was known beside this gate still holds. */
        private void keep(BlockPos gate) {
            for (Piece old : village.land().pens()) if (!pens.contains(old.cells()) && old.cells().stream().anyMatch(c -> Math.abs(c.x() - gate.getX()) + Math.abs(c.z() - gate.getZ()) == 1 && Math.abs(c.y() - gate.getY()) <= 1)) pens.add(old.cells());
        }
    }
}
