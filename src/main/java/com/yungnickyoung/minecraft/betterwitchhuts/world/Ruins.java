package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.Random;

import com.yungnickyoung.minecraft.betterwitchhuts.template.Template;

/** Which blocks an abandoned hut or circle has lost. Decided per block from its position, so chunks agree. */
final class Ruins {

    private Ruins() {}

    static boolean remove(boolean circle, Template.BlockInfo b, Layout layout, Random random) {
        String n = b.state.name;
        float r = random.nextFloat();
        if (circle) {
            if (b.x == layout.centerX && b.z == layout.centerZ) return false;
            if (n.equals("minecraft:chiseled_stone_bricks")) return r < 0.3F;
            if (n.equals("minecraft:stone_brick_slab")) return r < 0.45F;
            return false;
        }
        if (n.endsWith("_bed") || n.equals("minecraft:redstone_wire")) return true; // both bed halves, always
        // keep the stilts and the floor, so the hut still stands
        if (b.y <= layout.floorY || n.equals("minecraft:oak_log")) return false;
        if (n.equals("minecraft:glass_pane")) return r < 0.6F;
        if (n.endsWith("_trapdoor") || n.endsWith("_fence_gate")) return r < 0.4F;
        if (n.equals("minecraft:oak_fence")) return r < 0.25F;
        if (n.endsWith("_slab") || n.endsWith("_stairs")) return b.y > layout.floorY + 1 && r < 0.3F;
        if (n.endsWith("_planks")) return r < 0.12F;
        return false;
    }
}
