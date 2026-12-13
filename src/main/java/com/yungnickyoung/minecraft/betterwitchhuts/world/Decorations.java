package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import com.yungnickyoung.minecraft.betterwitchhuts.BWHConfig;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Mapped;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Reg;

import cpw.mods.fml.common.Loader;

/** Spanish moss on the huts, and plants and flowers on the ground and water around huts and circles. */
final class Decorations {

    private Decorations() {}

    private static final int[][] SIDES = { { 1, 0, 2 }, { -1, 0, 8 }, { 0, 1, 4 }, { 0, -1, 1 } }; // dx, dz, vine meta

    /** Moss hangs from outside walls and stilts: one to four blocks down from the block next to a log or plank. */
    static void spanishMoss(World world, StructureBoundingBox box, List<int[]> wood) {
        Block moss = Witchery.spanishMoss();
        if (moss == null) return;
        for (int[] p : wood) {
            Random r = WitchHutPiece.posRandom(p[0], p[1] + 7, p[2]);
            if (r.nextFloat() >= 0.08F) continue;
            int[] side = SIDES[r.nextInt(4)];
            int x = p[0] + side[0], y = p[1], z = p[2] + side[1];
            if (!box.isVecInside(x, y, z) || !world.isAirBlock(x, y, z) || !world.canBlockSeeTheSky(x, y, z)) continue;
            for (int i = 0, n = 1 + r.nextInt(4); i < n && y > 1 && world.isAirBlock(x, y, z); i++, y--) {
                world.setBlock(x, y, z, moss, side[2], 2);
            }
        }
    }

    /** Wild plants on the swamp around the structure. Circles keep their own stone floor clear. */
    static void surroundings(World world, StructureBoundingBox box, StructureBoundingBox piece, int margin, boolean circle,
        boolean ruined) {
        boolean plants = BWHConfig.witcheryPlants;
        Block flower = BWHConfig.botaniaFlowers && Loader.isModLoaded("Botania") ? Reg.block("Botania:flower") : null;
        if (!plants && flower == null) return;
        for (int x = Math.max(piece.minX, box.minX); x <= Math.min(piece.maxX, box.maxX); x++) {
            for (int z = Math.max(piece.minZ, box.minZ); z <= Math.min(piece.maxZ, box.maxZ); z++) {
                if (circle && x >= piece.minX + margin && x <= piece.maxX - margin && z >= piece.minZ + margin
                    && z <= piece.maxZ - margin) {
                    continue;
                }
                Random r = WitchHutPiece.posRandom(x, 0, z);
                float roll = r.nextFloat();
                if (roll >= 0.12F) continue;
                int y = WitchHutPiece.surface(world, x, z);
                if (y <= 1 || y > 254) continue;
                Block above = world.getBlock(x, y, z);
                if (!above.isAir(world, x, y, z) && !(above.getMaterial() == Material.vine
                    && above.isReplaceable(world, x, y, z))) {
                    continue;
                }
                Block ground = world.getBlock(x, y - 1, z);
                Mapped m = null;
                if (ground.getMaterial() == Material.water && world.getBlockMetadata(x, y - 1, z) == 0) {
                    if (plants && roll < 0.05F) m = Witchery.waterPlant(r);
                    else if (roll < 0.08F) m = new Mapped(Blocks.waterlily, 0);
                } else if (ground == Blocks.grass || ground == Blocks.dirt) {
                    if (plants && roll < (circle ? 0.07F : 0.04F)) m = Witchery.landPlant(r);
                    else if (flower != null && roll >= 0.06F && roll < (ruined ? 0.08F : 0.12F)) {
                        m = new Mapped(flower, r.nextInt(16));
                    }
                }
                if (m != null) world.setBlock(x, y, z, m.block, m.meta, 2);
            }
        }
    }

    /** A Botania mystical flower for a flower pot, or null. */
    static ItemStack botaniaPot(Random random) {
        if (!BWHConfig.botaniaFlowers || !Loader.isModLoaded("Botania") || random.nextFloat() >= 0.35F) return null;
        Block flower = Reg.block("Botania:flower");
        return flower == null ? null : new ItemStack(flower, 1, random.nextInt(16));
    }
}
