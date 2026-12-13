package com.yungnickyoung.minecraft.betterwitchhuts;

import java.util.Random;
import java.util.WeakHashMap;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.yungnickyoung.minecraft.betterwitchhuts.world.Loot;
import com.yungnickyoung.minecraft.betterwitchhuts.world.MapGenScatteredFeatureNoSwamp;
import com.yungnickyoung.minecraft.betterwitchhuts.world.MapGenWitchStructure;
import com.yungnickyoung.minecraft.betterwitchhuts.world.WitchHutPiece;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * YUNG's Better Witch Huts, unofficial 1.7.10 backport of the 1.18 release: three hut designs on stilts and witch
 * circles in swamps, with the original templates and processors.
 */
@Mod(modid = BetterWitchHuts.MOD_ID, name = "YUNG's Better Witch Huts", version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*", dependencies = "required-after:witchery;after:etfuturum;after:Thaumcraft;after:Botania")
public class BetterWitchHuts {

    public static final String MOD_ID = "betterwitchhuts";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    /** One generator pair per world (dimension). */
    private static final class Gens {

        final MapGenWitchStructure huts = new MapGenWitchStructure(false, BWHConfig.hutSpacing, BWHConfig.hutSeparation);
        final MapGenWitchStructure circles = new MapGenWitchStructure(true, BWHConfig.circleSpacing,
            BWHConfig.circleSeparation);
    }

    private static final WeakHashMap<World, Gens> GENS = new WeakHashMap<>();

    private static Gens gens(World world) {
        if (world == null || world.isRemote || !BWHConfig.dimensions.contains(world.provider.dimensionId)) return null;
        Gens g = GENS.get(world);
        if (g == null) {
            g = new Gens();
            g.huts.setWorld(world);
            g.circles.setWorld(world);
            GENS.put(world, g);
        }
        return g;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        BWHConfig.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MapGenStructureIO.registerStructure(MapGenWitchStructure.Start.class, "BWHStart");
        MapGenStructureIO.func_143031_a(WitchHutPiece.class, "BWHPiece");
        MinecraftForge.TERRAIN_GEN_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        Loot.register();
    }

    /** Remove the vanilla witch hut, keeping desert and jungle temples. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onInitMapGen(InitMapGenEvent event) {
        if (event.type != InitMapGenEvent.EventType.SCATTERED_FEATURE || !BWHConfig.disableVanillaWitchHuts) return;
        if (event.newGen != null && event.newGen.getClass() == MapGenScatteredFeature.class) {
            event.newGen = new MapGenScatteredFeatureNoSwamp();
        } else {
            LOGGER.warn("Scattered features are replaced by another mod ({}); vanilla witch huts are left alone",
                event.newGen == null ? "null" : event.newGen.getClass().getName());
        }
    }

    /** Lays out the structures overlapping a chunk while its terrain is generated (like vanilla structures). */
    @SubscribeEvent
    public void onReplaceBiomeBlocks(ChunkProviderEvent.ReplaceBiomeBlocks event) {
        Gens g = gens(event.world);
        if (g == null) return;
        if (BWHConfig.generateHuts) g.huts.func_151539_a(event.chunkProvider, event.world, event.chunkX, event.chunkZ, event.blockArray);
        if (BWHConfig.generateCircles) g.circles.func_151539_a(event.chunkProvider, event.world, event.chunkX, event.chunkZ, event.blockArray);
    }

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Pre event) {
        Gens g = gens(event.world);
        if (g == null) return;
        Random rand = new Random(event.world.getSeed() ^ ((long) event.chunkX * 341873128712L + (long) event.chunkZ * 132897987541L));
        if (BWHConfig.generateHuts) g.huts.generateStructuresInChunk(event.world, rand, event.chunkX, event.chunkZ);
        if (BWHConfig.generateCircles) g.circles.generateStructuresInChunk(event.world, rand, event.chunkX, event.chunkZ);
    }

    /** Witches keep spawning inside huts and circles (1.18 spawn_overrides with bounding_box "piece"). */
    @SubscribeEvent
    public void onPotentialSpawns(WorldEvent.PotentialSpawns event) {
        if (!BWHConfig.spawnWitches || event.type != EnumCreatureType.monster) return;
        Gens g = gens(event.world);
        if (g == null) return;
        if (g.huts.func_142038_b(event.x, event.y, event.z) || g.circles.func_142038_b(event.x, event.y, event.z)) {
            event.list.clear();
            event.list.add(new BiomeGenBase.SpawnListEntry(EntityWitch.class, 1, 1, 1));
        }
    }
}
