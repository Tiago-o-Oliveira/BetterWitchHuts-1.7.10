package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import com.yungnickyoung.minecraft.betterwitchhuts.BetterWitchHuts;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Mapped;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Reg;

/**
 * Witchery blocks and creatures, looked up by registry name (Witchery is closed source and not on a maven, so it is
 * not compiled against). Every lookup can return null; callers fall back to the vanilla block.
 */
public final class Witchery {

    private Witchery() {}

    public static Block block(String name) {
        return Reg.block("witchery:" + name);
    }

    public static Mapped mapped(String name, int meta) {
        Block b = block(name);
        return b == null ? null : new Mapped(b, meta);
    }

    /** Kettle facing: 2 north, 3 south, 4 west, 5 east, like Witchery's own placement. */
    public static Mapped kettle(Random random) {
        return mapped("kettle", 2 + random.nextInt(4));
    }

    /** Heart glyph (golden chalk): the centre of a ritual circle, with its tile entity. */
    public static Mapped heartGlyph() {
        return mapped("circle", 0);
    }

    /** White ritual chalk; the meta picks one of the 13 glyph drawings. */
    public static Mapped ritualGlyph(Random random) {
        return mapped("circleglyphritual", random.nextInt(13));
    }

    public static Mapped candelabra() {
        return mapped("candelabra", 0);
    }

    /** Wild land plants: crops at their last growth stage (they stay on grass and dirt), and glintweed. */
    private static final Object[][] LAND = { { "belladonna", 4, 5 }, { "mandrake", 4, 4 }, { "wormwood", 4, 3 },
        { "wolfsbane", 7, 2 }, { "garlicplant", 5, 3 }, { "glintweed", 0, 1 } };

    public static Mapped landPlant(Random random) {
        int total = 0;
        for (Object[] p : LAND) total += (Integer) p[2];
        int r = random.nextInt(total);
        for (Object[] p : LAND) {
            r -= (Integer) p[2];
            if (r < 0) return mapped((String) p[0], (Integer) p[1]);
        }
        return null;
    }

    /** Water artichoke, fully grown; it grows on water like a lily pad. */
    public static Mapped waterPlant(Random random) {
        return random.nextInt(4) == 0 ? mapped("leapinglily", 0) : mapped("artichoke", 4);
    }

    public static Block spanishMoss() {
        return block("spanishmoss");
    }

    /** Spawns a Witchery creature (witchery.owl, witchery.toad) that won't despawn. */
    public static void spawn(World world, String name, double x, double y, double z) {
        Entity e = EntityList.createEntityByName("witchery." + name, world);
        if (e == null) {
            BetterWitchHuts.LOGGER.debug("Witchery creature {} not found", name);
            return;
        }
        e.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360F, 0);
        if (e instanceof EntityLiving) ((EntityLiving) e).func_110163_bv();
        world.spawnEntityInWorld(e);
    }
}
