package com.yungnickyoung.minecraft.betterwitchhuts;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.common.config.Configuration;

/** Forge config for the 1.7.10 port (1.18 defaults where the option exists there). */
public final class BWHConfig {

    private BWHConfig() {}

    public static boolean disableVanillaWitchHuts = true;
    public static boolean generateHuts = true;
    public static boolean generateCircles = true;
    public static int hutSpacing = 30, hutSeparation = 8;
    public static int circleSpacing = 40, circleSeparation = 10;
    public static boolean useEtFuturum = true;
    public static boolean spawnWitches = true;
    public static Set<Integer> dimensions = new HashSet<>();

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();
        String g = "general";
        disableVanillaWitchHuts = c.getBoolean("disableVanillaWitchHuts", g, disableVanillaWitchHuts,
            "Stop vanilla witch huts from generating in swamps (desert and jungle temples are not affected).");
        generateHuts = c.getBoolean("generateHuts", g, generateHuts, "Generate the new witch huts.");
        generateCircles = c.getBoolean("generateCircles", g, generateCircles, "Generate witch circles.");
        hutSpacing = c.getInt("hutSpacing", g, hutSpacing, 2, 1000, "Average distance between witch huts, in chunks.");
        hutSeparation = Math.min(hutSpacing - 1,
            c.getInt("hutSeparation", g, hutSeparation, 0, 999, "Minimum distance between witch huts, in chunks."));
        circleSpacing = c.getInt("circleSpacing", g, circleSpacing, 2, 1000, "Average distance between witch circles, in chunks.");
        circleSeparation = Math.min(circleSpacing - 1,
            c.getInt("circleSeparation", g, circleSeparation, 0, 999, "Minimum distance between witch circles, in chunks."));
        spawnWitches = c.getBoolean("spawnWitches", g, spawnWitches,
            "Witches keep spawning inside huts and circles (like vanilla witch huts).");
        useEtFuturum = c.getBoolean("useEtFuturum", g, useEtFuturum,
            "Use Et Futurum Requiem blocks (colored beds, spruce trapdoors and gates, barrels...) when installed.");
        dimensions.clear();
        for (int d : c.get(g, "dimensions", new int[] { 0 }, "Dimension ids the huts and circles generate in.").getIntList()) {
            dimensions.add(d);
        }
        if (c.hasChanged()) c.save();
    }
}
