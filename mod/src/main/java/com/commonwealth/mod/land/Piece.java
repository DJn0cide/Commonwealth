package com.commonwealth.mod.land;

import com.commonwealth.core.Cell;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * A field, pen or vineyard. The number stays with it while it is enlarged, split or joined, so work can be tied to it.
 * @param cells the plots, the floor (where feet stand) or the vines
 * @param isPrivate a sign keeps it the player's
 */
public record Piece(int id, Kind kind, Set<Cell> cells, boolean isPrivate) {
    public enum Kind { FIELD, PEN, VINEYARD }

    static Cell cell(long packed) { return new Cell(BlockPos.getX(packed), BlockPos.getY(packed), BlockPos.getZ(packed)); }

    static long packed(Cell c) { return BlockPos.asLong(c.x(), c.y(), c.z()); }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("id", id);
        t.putString("kind", kind.name().toLowerCase(Locale.ROOT));
        t.putLongArray("cells", cells.stream().mapToLong(Piece::packed).toArray());
        t.putBoolean("private", isPrivate);
        return t;
    }

    static Optional<Piece> load(CompoundTag t) {
        Kind kind = null;
        for (Kind k : Kind.values()) if (k.name().toLowerCase(Locale.ROOT).equals(t.getString("kind"))) kind = k;
        Set<Cell> cells = new LinkedHashSet<>();
        for (long c : t.getLongArray("cells")) cells.add(cell(c));
        return kind == null || cells.isEmpty() || t.getInt("id") <= 0 ? Optional.empty() : Optional.of(new Piece(t.getInt("id"), kind, cells, t.getBoolean("private")));
    }
}
