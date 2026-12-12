package com.yungnickyoung.minecraft.betterwitchhuts.jigsaw;

import net.minecraft.world.gen.structure.StructureBoundingBox;

/** Inclusive integer box (like MutableBoundingBox). */
public final class Box {

    public final int minX, minY, minZ, maxX, maxY, maxZ;

    public Box(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    public Box offset(int dx, int dy, int dz) {
        return new Box(minX + dx, minY + dy, minZ + dz, maxX + dx, maxY + dy, maxZ + dz);
    }

    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    /** True if the two boxes share at least one block (touching faces don't count). */
    public boolean overlaps(Box o) {
        return maxX >= o.minX && minX <= o.maxX && maxY >= o.minY && minY <= o.maxY && maxZ >= o.minZ && minZ <= o.maxZ;
    }

    public boolean within(Box outer) {
        return minX >= outer.minX && maxX <= outer.maxX
            && minY >= outer.minY
            && maxY <= outer.maxY
            && minZ >= outer.minZ
            && maxZ <= outer.maxZ;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Box)) return false;
        Box b = (Box) o;
        return minX == b.minX && minY == b.minY && minZ == b.minZ && maxX == b.maxX && maxY == b.maxY && maxZ == b.maxZ;
    }

    @Override
    public int hashCode() {
        return ((minX * 31 + minY) * 31 + minZ) * 31 + maxX ^ (maxY * 17 + maxZ);
    }

    public StructureBoundingBox toMc() {
        return new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static Box of(StructureBoundingBox b) {
        return new Box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
    }
}
