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

    // biomes
    public static Set<String> biomeTypes = new HashSet<>();
    public static Set<String> extraBiomes = new HashSet<>();
    public static Set<String> excludedBiomes = new HashSet<>();

    // Witchery
    public static boolean witcheryKettles = true, witcheryCircles = true, witcheryCandelabras = true;
    public static boolean witcheryPlants = true, spanishMoss = true, witcheryFamiliars = true, witcheryLoot = true;
    public static double ritualCircleChance = 0.5;

    // ruins
    public static double ruinedHutChance = 0.2, ruinedCircleChance = 0.25;

    // other mods
    public static boolean thaumcraftLoot = true, botaniaFlowers = true;

    private static Set<String> set(String[] values, boolean upper) {
        Set<String> out = new HashSet<>();
        for (String v : values) {
            v = v.trim();
            if (!v.isEmpty()) out.add(upper ? v.toUpperCase(java.util.Locale.ROOT) : v);
        }
        return out;
    }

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

        String b = "biomes";
        c.setCategoryComment(b, "Where huts and circles can generate. A biome qualifies if it has one of the biome dictionary"
            + " types, or is listed in extraBiomes, and is not listed in excludedBiomes. Names are biome names as shown on F3.");
        biomeTypes = set(c.getStringList("biomeTypes", b, new String[] { "SWAMP" },
            "Forge biome dictionary types (SWAMP, FOREST, SPOOKY, ...)."), true);
        extraBiomes = set(c.getStringList("extraBiomes", b, new String[0], "Additional biome names."), false);
        excludedBiomes = set(c.getStringList("excludedBiomes", b, new String[0], "Biome names that never get huts or circles."), false);

        String w = "witchery";
        c.setCategoryComment(w, "Witchery integration (Witchery is required).");
        witcheryKettles = c.getBoolean("kettles", w, witcheryKettles,
            "Witchery kettles instead of cauldrons. Brewing circles get a kettle over an everlasting fire.");
        witcheryCircles = c.getBoolean("chalkCircles", w, witcheryCircles,
            "Ritual circles: a working Witchery heart glyph with a ring of ritual chalk (a small circle).");
        ritualCircleChance = c.get(w, "ritualCircleChance", ritualCircleChance,
            "Chance that a witch circle is a chalk ritual circle instead of a brewing circle.", 0, 1).getDouble();
        witcheryCandelabras = c.getBoolean("candelabras", w, witcheryCandelabras, "Candelabras in huts and on circle pillars.");
        witcheryPlants = c.getBoolean("plants", w, witcheryPlants,
            "Wild Witchery plants (belladonna, mandrake, wormwood, wolfsbane, garlic, water artichoke, glintweed) around huts and circles.");
        spanishMoss = c.getBoolean("spanishMoss", w, spanishMoss, "Spanish moss hanging from the huts.");
        witcheryFamiliars = c.getBoolean("familiars", w, witcheryFamiliars,
            "Owls sometimes take the place of the hut's black cat, and toads live around circles.");
        witcheryLoot = c.getBoolean("loot", w, witcheryLoot, "Witchery seeds, ingredients, chalk and books in hut chests.");

        String r = "ruins";
        ruinedHutChance = c.get(r, "ruinedHutChance", ruinedHutChance,
            "Chance that a hut is abandoned: broken roof and windows, cobwebs, no witch, poorer loot.", 0, 1).getDouble();
        ruinedCircleChance = c.get(r, "ruinedCircleChance", ruinedCircleChance,
            "Chance that a circle is abandoned: worn chalk, cold kettle, crumbling stone.", 0, 1).getDouble();

        String o = "compat";
        thaumcraftLoot = c.getBoolean("thaumcraftLoot", o, thaumcraftLoot,
            "With Thaumcraft: shards, quicksilver, amber, salis mundus and treasure bags in hut chests.");
        botaniaFlowers = c.getBoolean("botaniaFlowers", o, botaniaFlowers,
            "With Botania: mystical flowers around huts and circles, and in flower pots.");
        if (c.hasChanged()) c.save();
    }
}
