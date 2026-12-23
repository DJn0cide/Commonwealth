package com.commonwealth.mod.land;

import com.commonwealth.core.Cell;
import com.commonwealth.core.FieldShape;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** The land of one village: the blocks it knows about and the fields, pens and vineyards they make. {@link LandWork} keeps it up to date. */
public final class Land {
    /** A sign counts for land this close: on the outside of the fence around it. */
    private static final int SIGN_REACH = 2;

    final LongOpenHashSet farmland = new LongOpenHashSet(), vines = new LongOpenHashSet(), gates = new LongOpenHashSet(), signs = new LongOpenHashSet();
    /** Signs that came with a generated village: they keep nothing private. */
    private final LongOpenHashSet ownSigns = new LongOpenHashSet();
    /** Chunks looked through; block changes are followed only in these. */
    final LongOpenHashSet scanned = new LongOpenHashSet();
    private List<Piece> pieces = List.of();
    private int nextId = 1;
    transient boolean groupsStale = true, pensStale = true;
    /** Game time of the next daily check; 0 until the first is planned. */
    long nextCheck;

    public List<Piece> pieces() { return pieces; }

    public List<Piece> fields() { return of(Piece.Kind.FIELD); }

    public List<Piece> pens() { return of(Piece.Kind.PEN); }

    public List<Piece> vineyards() { return of(Piece.Kind.VINEYARD); }

    private List<Piece> of(Piece.Kind kind) { return pieces.stream().filter(p -> p.kind() == kind).toList(); }

    LongOpenHashSet known(LandBlocks.Sort s) {
        return switch (s) {
            case FARMLAND -> farmland;
            case VINE -> vines;
            case GATE -> gates;
            case SIGN -> signs;
            case NOTHING -> throw new IllegalArgumentException();
        };
    }

    void stale(LandBlocks.Sort s) { if (s == LandBlocks.Sort.GATE) pensStale = true; else groupsStale = true; }

    public boolean addOwnSign(BlockPos p) { groupsStale = true; return ownSigns.add(p.asLong()); }

    public boolean removeOwnSign(BlockPos p) {
        if (!ownSigns.remove(p.asLong())) return false;
        groupsStale = true;
        return true;
    }

    /** What one chunk really holds takes the place of what was known of it. True if anything was different. */
    boolean replace(long chunk, Map<LandBlocks.Sort, LongOpenHashSet> found) {
        boolean news = scanned.add(chunk);
        for (var e : found.entrySet()) {
            LongOpenHashSet known = known(e.getKey());
            LongOpenHashSet was = new LongOpenHashSet();
            for (LongIterator it = known.iterator(); it.hasNext(); ) { long p = it.nextLong(); if (LandWork.chunkOf(p) == chunk) was.add(p); }
            if (was.equals(e.getValue())) continue;
            known.removeAll(was);
            known.addAll(e.getValue());
            stale(e.getKey());
            news = true;
        }
        return news;
    }

    /** The pieces of one kind as they are now; each keeps the number of the old one it shares most with. True if anything changed. */
    boolean set(Piece.Kind kind, List<Set<Cell>> now) {
        List<Piece> old = of(kind), all = new ArrayList<>(pieces);
        all.removeIf(p -> p.kind() == kind);
        int[] from = FieldShape.match(old.stream().map(Piece::cells).toList(), now);
        for (int i = 0; i < now.size(); i++) all.add(new Piece(from[i] < 0 ? nextId++ : old.get(from[i]).id(), kind, now.get(i), from[i] >= 0 && old.get(from[i]).isPrivate()));
        return swap(all);
    }

    boolean readSigns() {
        Map<Cell, Integer> at = new HashMap<>();
        boolean[] kept = new boolean[pieces.size()];
        List<Cell> theirs = new ArrayList<>();
        for (LongIterator it = signs.iterator(); it.hasNext(); ) { long p = it.nextLong(); if (!ownSigns.contains(p)) theirs.add(Piece.cell(p)); }
        // a vineyard, field and pen can lie on top of each other, so each kind on its own
        if (!theirs.isEmpty()) for (Piece.Kind kind : Piece.Kind.values()) {
            at.clear();
            for (int i = 0; i < pieces.size(); i++) if (pieces.get(i).kind() == kind) for (Cell c : pieces.get(i).cells()) at.put(c, i);
            for (Cell s : theirs) for (int dx = -SIGN_REACH; dx <= SIGN_REACH; dx++) for (int dz = -SIGN_REACH; dz <= SIGN_REACH; dz++) for (int dy = -3; dy <= 1; dy++) {
                Integer i = at.get(s.plus(dx, dy, dz));
                if (i != null) kept[i] = true;
            }
        }
        List<Piece> all = new ArrayList<>();
        for (int i = 0; i < kept.length; i++) { Piece p = pieces.get(i); all.add(new Piece(p.id(), p.kind(), p.cells(), kept[i])); }
        return swap(all);
    }

    private boolean swap(List<Piece> all) {
        all.sort(java.util.Comparator.comparingInt(Piece::id));
        if (all.equals(pieces)) return false;
        pieces = List.copyOf(all);
        return true;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("next", nextId);
        t.putLong("check", nextCheck);
        t.putLongArray("farmland", sorted(farmland));
        t.putLongArray("vines", sorted(vines));
        t.putLongArray("gates", sorted(gates));
        t.putLongArray("signs", sorted(signs));
        t.putLongArray("ownSigns", sorted(ownSigns));
        t.putLongArray("scanned", sorted(scanned));
        ListTag list = new ListTag();
        for (Piece p : pieces) list.add(p.save());
        t.put("pieces", list);
        return t;
    }

    private static long[] sorted(LongOpenHashSet s) { long[] a = s.toLongArray(); java.util.Arrays.sort(a); return a; }

    public static Land load(CompoundTag t) {
        Land l = new Land();
        for (long p : t.getLongArray("farmland")) l.farmland.add(p);
        for (long p : t.getLongArray("vines")) l.vines.add(p);
        for (long p : t.getLongArray("gates")) l.gates.add(p);
        for (long p : t.getLongArray("signs")) l.signs.add(p);
        for (long p : t.getLongArray("ownSigns")) l.ownSigns.add(p);
        for (long p : t.getLongArray("scanned")) l.scanned.add(p);
        ListTag list = t.getList("pieces", Tag.TAG_COMPOUND);
        List<Piece> all = new ArrayList<>();
        l.nextId = Math.max(1, t.getInt("next"));
        l.nextCheck = t.getLong("check");
        for (int i = 0; i < list.size(); i++) Piece.load(list.getCompound(i)).ifPresent(all::add);
        for (Piece p : all) l.nextId = Math.max(l.nextId, p.id() + 1);
        l.pieces = List.copyOf(all);
        return l;
    }
}
