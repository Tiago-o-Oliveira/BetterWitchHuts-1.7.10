package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraftforge.common.BiomeDictionary;

import com.yungnickyoung.minecraft.betterwitchhuts.BWHConfig;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Rot;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Template;

/**
 * Witch huts (betterwitchhuts:starts) or witch circles (betterwitchhuts:circles): one template per structure,
 * placed at the middle of its start chunk in swamp biomes, using 1.18's random_spread placement.
 */
public class MapGenWitchStructure extends MapGenStructure {

    public static final String[] HUTS = { "betterwitchhuts:witch_hut_sm", "betterwitchhuts:witch_hut_lg",
        "betterwitchhuts:witch_hut_double" };
    public static final String[] CIRCLES = { "betterwitchhuts:witch_circle" };

    private final boolean circles;
    private final int spacing, separation, salt;

    public MapGenWitchStructure(boolean circles, int spacing, int separation) {
        this.circles = circles;
        this.spacing = spacing;
        this.separation = Math.min(separation, spacing - 1);
        this.salt = circles ? 19797254 : 79297177;
    }

    /** The world must be known before spawn checks, which can come before any chunk is generated this session. */
    public void setWorld(World world) {
        this.worldObj = world;
    }

    @Override
    public String func_143025_a() {
        return circles ? "BWHCircle" : "BWHHut";
    }

    /** Structure.getChunkPosForStructure with linear separation (random_spread). */
    static int[] startChunk(long seed, int spacing, int separation, int salt, int cx, int cz) {
        int gx = Math.floorDiv(cx, spacing);
        int gz = Math.floorDiv(cz, spacing);
        Random r = new Random((long) gx * 341873128712L + (long) gz * 132897987541L + seed + (long) salt);
        return new int[] { gx * spacing + r.nextInt(spacing - separation), gz * spacing + r.nextInt(spacing - separation) };
    }

    public static boolean isSwamp(BiomeGenBase biome) {
        return biome != null && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP);
    }

    /** Biome dictionary types and name lists from the config. */
    public static boolean isAllowed(BiomeGenBase biome) {
        if (biome == null) return false;
        if (BWHConfig.excludedBiomes.contains(biome.biomeName)) return false;
        if (BWHConfig.extraBiomes.contains(biome.biomeName)) return true;
        for (BiomeDictionary.Type type : BiomeDictionary.getTypesForBiome(biome)) {
            if (BWHConfig.biomeTypes.contains(type.name())) return true;
        }
        return false;
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int cx, int cz) {
        int[] p = startChunk(worldObj.getSeed(), spacing, separation, salt, cx, cz);
        if (p[0] != cx || p[1] != cz) return false;
        return isAllowed(worldObj.getWorldChunkManager().getBiomeGenAt((cx << 4) + 8, (cz << 4) + 8));
    }

    @Override
    protected StructureStart getStructureStart(int cx, int cz) {
        return new Start(worldObj, rand, cx, cz, circles);
    }

    public static class Start extends StructureStart {

        public Start() {}

        @SuppressWarnings("unchecked")
        public Start(World world, Random rand, int cx, int cz, boolean circles) {
            super(cx, cz);
            String[] pool = circles ? CIRCLES : HUTS;
            String tpl = pool[rand.nextInt(pool.length)];
            Rot rot = Rot.random(rand);
            Template t = Template.get(tpl);
            // the template's origin goes on the chunk's middle block; the height is fixed when it's placed
            boolean ruined = rand.nextDouble() < (circles ? BWHConfig.ruinedCircleChance : BWHConfig.ruinedHutChance);
            int variant = circles && BWHConfig.witcheryCircles && rand.nextDouble() < BWHConfig.ritualCircleChance
                ? WitchHutPiece.RITUAL
                : WitchHutPiece.BREWING;
            components.add(new WitchHutPiece(tpl, (cx << 4) + 8, 64, (cz << 4) + 8, rot, circles ? -2 : 0, ruined,
                circles ? variant : WitchHutPiece.HUT));
            if (t.isEmpty()) components.clear();
            updateBoundingBox();
        }
    }
}
