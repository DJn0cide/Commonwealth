package com.commonwealth.core;

/** A block's place. */
public record Cell(int x, int y, int z) implements Comparable<Cell> {
    public Cell plus(int dx, int dy, int dz) { return new Cell(x + dx, y + dy, z + dz); }

    @Override public int compareTo(Cell o) { return x != o.x ? Integer.compare(x, o.x) : z != o.z ? Integer.compare(z, o.z) : Integer.compare(y, o.y); }
}
