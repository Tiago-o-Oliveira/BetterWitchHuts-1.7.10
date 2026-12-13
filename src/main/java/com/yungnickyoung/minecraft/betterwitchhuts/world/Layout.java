package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.yungnickyoung.minecraft.betterwitchhuts.template.Template;

/** Positions in a template's own frame that the Witchery and ruin passes need. Cached per template. */
final class Layout {

    private static final Map<String, Layout> CACHE = new HashMap<>();

    /** Centre column (the campfire of a circle, the middle of a hut). */
    final int centerX, centerZ;
    /** Circle: the campfire's y. Hut: the lowest plank layer, the floor. */
    final int floorY;
    private final Set<Long> slabs = new HashSet<>();

    private Layout(Template t) {
        int cx = t.sizeX / 2, cz = t.sizeZ / 2, floor = Integer.MAX_VALUE;
        boolean circle = false;
        for (Template.BlockInfo b : t.blocks) {
            if (b.state.is("minecraft:campfire")) {
                cx = b.x;
                cz = b.z;
                floor = b.y;
                circle = true;
            }
        }
        if (!circle) {
            // the floor is the layer with the most planks (a few planks sit lower, by the ladder)
            Map<Integer, Integer> planks = new HashMap<>();
            for (Template.BlockInfo b : t.blocks) if (b.state.is("minecraft:oak_planks")) planks.merge(b.y, 1, Integer::sum);
            int best = 0;
            for (Map.Entry<Integer, Integer> e : planks.entrySet()) {
                if (e.getValue() > best || (e.getValue() == best && e.getKey() < floor)) {
                    best = e.getValue();
                    floor = e.getKey();
                }
            }
        }
        for (Template.BlockInfo b : t.blocks) {
            if (b.state.is("minecraft:stone_brick_slab")) slabs.add(key(b.x, b.y, b.z));
        }
        centerX = cx;
        centerZ = cz;
        floorY = floor == Integer.MAX_VALUE ? 0 : floor;
    }

    static synchronized Layout of(Template t) {
        Layout l = CACHE.get(t.name);
        if (l == null) CACHE.put(t.name, l = new Layout(t));
        return l;
    }

    private static long key(int x, int y, int z) {
        return ((long) x & 0xFFFF) << 32 | ((long) y & 0xFFFF) << 16 | ((long) z & 0xFFFF);
    }

    /** The air block on top of a stone pillar's slab. */
    boolean onPillar(Template.BlockInfo b) {
        return slabs.contains(key(b.x, b.y - 1, b.z));
    }

    /** Witchery's small (16 glyph) circle around its heart glyph: BlockCircle's PATTERN ring "a". */
    static boolean isSmallCircle(int dx, int dz) {
        int ax = Math.abs(dx), az = Math.abs(dz);
        return (ax == 3 && az <= 1) || (az == 3 && ax <= 1) || (ax == 2 && az == 2);
    }
}
