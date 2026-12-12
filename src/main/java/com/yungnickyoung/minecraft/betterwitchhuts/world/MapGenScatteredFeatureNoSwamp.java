package com.yungnickyoung.minecraft.betterwitchhuts.world;

import net.minecraft.world.gen.structure.MapGenScatteredFeature;

/** Vanilla scattered features (desert and jungle temples) without the vanilla witch hut. */
public class MapGenScatteredFeatureNoSwamp extends MapGenScatteredFeature {

    @Override
    protected boolean canSpawnStructureAtCoords(int cx, int cz) {
        if (!super.canSpawnStructureAtCoords(cx, cz)) return false;
        return !MapGenWitchStructure.isSwamp(worldObj.getWorldChunkManager().getBiomeGenAt(cx * 16 + 8, cz * 16 + 8));
    }
}
