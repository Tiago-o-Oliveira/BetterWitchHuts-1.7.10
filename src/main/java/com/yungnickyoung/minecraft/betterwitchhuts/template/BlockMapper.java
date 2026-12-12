package com.yungnickyoung.minecraft.betterwitchhuts.template;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

/**
 * Converts the 1.16 block states used by the dungeon templates into 1.7.10 blocks. 1.8+ blocks come from Et
 * Futurum Requiem when it's installed (GTNH build registry names), otherwise a close vanilla stand-in is used.
 * Stair shapes, wall/fence/pane connections and waterlogging don't exist as metadata in 1.7.10 and are dropped
 * (connections and stair corners are computed automatically by 1.7.10).
 */
public final class BlockMapper {

    private BlockMapper() {}

    private static final Map<State, Mapped> CACHE = new HashMap<>();

    /** Returns null for "place nothing" (structure_void). */
    public static synchronized Mapped map(State s) {
        if (CACHE.containsKey(s)) return CACHE.get(s);
        Mapped m = doMap(s);
        CACHE.put(s, m);
        return m;
    }

    public static synchronized void clearCache() {
        CACHE.clear();
    }

    private static Mapped m(Block b, int meta) {
        return new Mapped(b, meta);
    }

    private static Mapped m(Block b) {
        return new Mapped(b, 0);
    }

    /** EFR block if available, else fallback. */
    private static Mapped efr(String name, int meta, Block fb, int fbMeta) {
        Block b = Reg.block("etfuturum:" + name);
        return b != null ? m(b, meta) : m(fb, fbMeta);
    }

    // ---- facing encodings ----

    /** N2 S3 W4 E5 (chests, ladders, furnaces, wall signs, banners, barrels with down0/up1). */
    static int index6(String f) {
        switch (f) {
            case "down":
                return 0;
            case "up":
                return 1;
            case "north":
                return 2;
            case "south":
                return 3;
            case "west":
                return 4;
            default:
                return 5;
        }
    }

    /** S0 W1 N2 E3 */
    static int horizontal(String f) {
        switch (f) {
            case "south":
                return 0;
            case "west":
                return 1;
            case "north":
                return 2;
            default:
                return 3;
        }
    }

    /** Torches, wall levers and wall buttons: E1 W2 S3 N4. */
    static int torch(String f) {
        switch (f) {
            case "east":
                return 1;
            case "west":
                return 2;
            case "south":
                return 3;
            case "north":
                return 4;
            default:
                return 5;
        }
    }

    static int stairs(State s) {
        int m;
        switch (s.get("facing", "north")) {
            case "east":
                m = 0;
                break;
            case "west":
                m = 1;
                break;
            case "south":
                m = 2;
                break;
            default:
                m = 3;
        }
        return m | ("top".equals(s.get("half")) ? 4 : 0);
    }

    /** Slab: returns meta for single slabs; caller handles double. */
    static int slabTop(State s) {
        return "top".equals(s.get("type")) ? 8 : 0;
    }

    static boolean doubleSlab(State s) {
        return "double".equals(s.get("type"));
    }

    static int logAxis(State s) {
        String a = s.get("axis", "y");
        return "x".equals(a) ? 4 : "z".equals(a) ? 8 : 0;
    }

    static int rotateBits(State s) {
        return Integer.parseInt(s.get("rotation", "0"));
    }

    private static Mapped doMap(State s) {
        if (!s.name.startsWith("minecraft:")) return m(Blocks.air); // other mods' blocks (Create pieces)
        String n = s.name.substring(s.name.indexOf(':') + 1);
        switch (n) {
            case "air":
            case "cave_air":
                return m(Blocks.air);
            case "structure_void":
                return null;

            // ---- plain vanilla ----
            case "stone_bricks":
                return m(Blocks.stonebrick, 0);
            case "mossy_stone_bricks":
                return m(Blocks.stonebrick, 1);
            case "cracked_stone_bricks":
                return m(Blocks.stonebrick, 2);
            case "chiseled_stone_bricks":
                return m(Blocks.stonebrick, 3);
            case "infested_stone_bricks":
                return m(Blocks.monster_egg, 2);
            case "cobblestone":
                return m(Blocks.cobblestone);
            case "bookshelf":
                return m(Blocks.bookshelf);
            case "obsidian":
                return m(Blocks.obsidian);
            case "coal_block":
                return m(Blocks.coal_block);
            case "gold_block":
                return m(Blocks.gold_block);
            case "iron_block":
                return m(Blocks.iron_block);
            case "diamond_block":
                return m(Blocks.diamond_block);
            case "quartz_block":
                return m(Blocks.quartz_block);
            case "iron_ore":
                return m(Blocks.iron_ore);
            case "coal_ore":
                return m(Blocks.coal_ore);
            case "gold_ore":
                return m(Blocks.gold_ore);
            case "lapis_ore":
                return m(Blocks.lapis_ore);
            case "redstone_ore":
                return m(Blocks.redstone_ore);
            case "emerald_ore":
                return m(Blocks.emerald_ore);
            case "diamond_ore":
                return m(Blocks.diamond_ore);
            case "sandstone":
                return m(Blocks.sandstone);
            case "cobweb":
                return m(Blocks.web);
            case "tnt":
                return m(Blocks.tnt);
            case "pumpkin":
                return m(Blocks.pumpkin);
            case "cauldron":
                return m(Blocks.cauldron);
            case "iron_bars":
                return m(Blocks.iron_bars);
            case "oak_fence":
                return m(Blocks.fence);
            case "nether_brick_fence":
                return m(Blocks.nether_brick_fence);
            case "cyan_terracotta":
                return m(Blocks.stained_hardened_clay, 9);
            case "white_stained_glass":
                return m(Blocks.stained_glass, 0);
            case "gray_stained_glass":
                return m(Blocks.stained_glass, 7);
            case "yellow_stained_glass":
                return m(Blocks.stained_glass, 4);
            case "red_stained_glass":
                return m(Blocks.stained_glass, 14);
            case "white_stained_glass_pane":
                return m(Blocks.stained_glass_pane, 0);
            case "spawner":
                return m(Blocks.mob_spawner);
            case "stone_pressure_plate":
                return m(Blocks.stone_pressure_plate);
            case "oak_pressure_plate":
                return m(Blocks.wooden_pressure_plate);
            case "redstone_wire":
                return m(Blocks.redstone_wire, 0);
            case "tripwire":
                return m(Blocks.tripwire, 4);
            case "tripwire_hook":
                return m(Blocks.tripwire_hook, horizontal(s.get("facing", "north")) | ("true".equals(s.get("attached")) ? 4 : 0));
            case "dispenser":
                return m(Blocks.dispenser, index6(s.get("facing", "up")));
            case "anvil":
                return m(Blocks.anvil, horizontal(s.get("facing", "north")));
            case "lever":
                return m(Blocks.lever, torch(s.get("facing", "north")));
            case "stone_button":
                return m(Blocks.stone_button, torch(s.get("facing", "north")));
            case "wall_torch":
                return m(Blocks.torch, torch(s.get("facing", "north")));
            case "torch":
                return m(Blocks.torch, 5);
            case "chest":
                return m(Blocks.chest, index6(s.get("facing", "north")));
            case "trapped_chest":
                return m(Blocks.trapped_chest, index6(s.get("facing", "north")));
            case "end_portal_frame":
                return m(Blocks.end_portal_frame, horizontal(s.get("facing", "north")) | ("true".equals(s.get("eye")) ? 4 : 0));
            case "water":
            case "lava": {
                int level = Integer.parseInt(s.get("level", "0"));
                boolean water = n.equals("water");
                if (level == 0) return m(water ? Blocks.water : Blocks.lava, 0);
                return m(water ? Blocks.flowing_water : Blocks.flowing_lava, level);
            }
            case "skeleton_skull":
                return m(Blocks.skull, 1); // floor skull; rotation + type go in the tile entity
            case "red_bed":
                return m(Blocks.bed, bed(s));

            // ---- stairs / slabs (vanilla) ----
            case "stone_brick_stairs":
                return m(Blocks.stone_brick_stairs, stairs(s));
            case "cobblestone_stairs":
                return m(Blocks.stone_stairs, stairs(s));
            case "nether_brick_stairs":
                return m(Blocks.nether_brick_stairs, stairs(s));
            case "oak_stairs":
                return m(Blocks.oak_stairs, stairs(s));
            case "spruce_stairs":
                return m(Blocks.spruce_stairs, stairs(s));
            case "stone_brick_slab":
                return doubleSlab(s) ? m(Blocks.double_stone_slab, 5) : m(Blocks.stone_slab, 5 | slabTop(s));
            case "smooth_stone_slab":
                return doubleSlab(s) ? m(Blocks.double_stone_slab, 0) : m(Blocks.stone_slab, slabTop(s));
            case "oak_slab":
            case "petrified_oak_slab":
                return doubleSlab(s) ? m(Blocks.double_wooden_slab, 0) : m(Blocks.wooden_slab, slabTop(s));
            case "spruce_slab":
                return doubleSlab(s) ? m(Blocks.double_wooden_slab, 1) : m(Blocks.wooden_slab, 1 | slabTop(s));
            case "spruce_planks":
                return m(Blocks.planks, 1);
            case "oak_trapdoor":
                return m(Blocks.trapdoor, trapdoor(s));

            // ---- Better Dungeons additions (vanilla) ----
            case "stone":
                return m(Blocks.stone);
            case "mossy_cobblestone":
                return m(Blocks.mossy_cobblestone);
            case "dirt":
                return m(Blocks.dirt);
            case "sand":
                return m(Blocks.sand);
            case "gravel":
                return m(Blocks.gravel);
            case "coarse_dirt":
                return m(Blocks.dirt, 1);
            case "soul_sand":
                return m(Blocks.soul_sand);
            case "crafting_table":
                return m(Blocks.crafting_table);
            case "jukebox":
                return m(Blocks.jukebox);
            case "brewing_stand":
                return m(Blocks.brewing_stand);
            case "furnace":
                return m(Blocks.furnace, index6(s.get("facing", "north")));
            case "ladder":
                return m(Blocks.ladder, index6(s.get("facing", "north")));
            case "damaged_anvil":
                return m(Blocks.anvil, horizontal(s.get("facing", "north")) | 8);
            case "oak_log":
                return m(Blocks.log, logAxis(s));
            case "infested_cobblestone":
                return m(Blocks.monster_egg, 1);
            case "infested_chiseled_stone_bricks":
                return m(Blocks.monster_egg, 5);
            case "cobblestone_slab":
                return doubleSlab(s) ? m(Blocks.double_stone_slab, 3) : m(Blocks.stone_slab, 3 | slabTop(s));
            case "skeleton_wall_skull":
            case "zombie_wall_head":
                return m(Blocks.skull, index6(s.get("facing", "north"))); // type goes in the tile entity
            case "zombie_head":
                return m(Blocks.skull, 1);
            case "flower_pot":
            case "potted_cornflower":
            case "potted_poppy":
            case "potted_dead_bush":
            case "potted_brown_mushroom":
            case "potted_red_mushroom":
                return m(Blocks.flower_pot); // the plant goes in the tile entity
            case "campfire":
                return m(Blocks.netherrack); // no campfires in 1.7.10
            case "soul_campfire":
                return m(Blocks.soul_sand);
            case "sea_pickle":
                return m(Blocks.air);
            case "jigsaw":
                return m(Blocks.air);
            // marker blocks (normally replaced by processors)
            case "black_stained_glass":
                return m(Blocks.stained_glass, 15);
            case "blue_stained_glass":
                return m(Blocks.stained_glass, 11);
            case "brown_stained_glass":
                return m(Blocks.stained_glass, 12);
            case "cyan_stained_glass":
                return m(Blocks.stained_glass, 9);
            case "magenta_stained_glass":
                return m(Blocks.stained_glass, 2);
            case "orange_stained_glass":
                return m(Blocks.stained_glass, 1);
            case "prismarine_brick_slab":
                return m(Blocks.stone_slab, 5 | slabTop(s));
            case "purpur_slab":
                return m(Blocks.stone_slab, slabTop(s));

            // ---- Better Dungeons additions (Et Futurum Requiem, vanilla fallbacks) ----
            case "smooth_stone":
                return efr("smooth_stone", 0, Blocks.double_stone_slab, 8);
            case "stone_slab":
                return doubleSlab(s) ? efr("double_stone_slab", 0, Blocks.double_stone_slab, 0)
                    : efr("stone_slab", slabTop(s), Blocks.stone_slab, slabTop(s));
            case "mossy_cobblestone_slab":
                return doubleSlab(s) ? efr("double_stone_slab", 1, Blocks.double_stone_slab, 3)
                    : efr("stone_slab", 1 | slabTop(s), Blocks.stone_slab, 3 | slabTop(s));
            case "mossy_stone_brick_slab":
                return doubleSlab(s) ? efr("double_stone_slab", 2, Blocks.double_stone_slab, 5)
                    : efr("stone_slab", 2 | slabTop(s), Blocks.stone_slab, 5 | slabTop(s));
            case "stone_stairs":
                return efr("stone_stairs", stairs(s), Blocks.stone_stairs, stairs(s));
            case "mossy_cobblestone_stairs":
                return efr("mossy_cobblestone_stairs", stairs(s), Blocks.stone_stairs, stairs(s));
            case "warped_stairs":
                return m(Blocks.stone_stairs, stairs(s));

            // ---- Better Fortresses additions (vanilla) ----
            case "nether_bricks":
                return m(Blocks.nether_brick);
            case "nether_brick_slab":
                return doubleSlab(s) ? m(Blocks.double_stone_slab, 6) : m(Blocks.stone_slab, 6 | slabTop(s));
            case "netherrack":
                return m(Blocks.netherrack);
            case "glowstone":
                return m(Blocks.glowstone);
            case "fire":
            case "soul_fire":
                return m(Blocks.fire);
            case "nether_wart":
                return m(Blocks.nether_wart, Math.min(3, Integer.parseInt(s.get("age", "0"))));
            case "orange_terracotta":
                return m(Blocks.stained_hardened_clay, 1);
            case "yellow_terracotta":
                return m(Blocks.stained_hardened_clay, 4);
            case "purple_terracotta":
                return m(Blocks.stained_hardened_clay, 10);
            case "red_terracotta":
                return m(Blocks.stained_hardened_clay, 14);
            case "orange_wool":
                return m(Blocks.wool, 1);
            case "comparator":
                return m(Blocks.unpowered_comparator, horizontal(s.get("facing", "north")) | ("subtract".equals(s.get("mode")) ? 4 : 0));
            case "repeater":
                return m(Blocks.unpowered_repeater, horizontal(s.get("facing", "north")) | ((Integer.parseInt(s.get("delay", "1")) - 1) & 3) << 2);
            case "redstone_wall_torch":
                return m("true".equals(s.get("lit", "true")) ? Blocks.redstone_torch : Blocks.unlit_redstone_torch, torch(s.get("facing", "north")));
            case "redstone_torch":
                return m("true".equals(s.get("lit", "true")) ? Blocks.redstone_torch : Blocks.unlit_redstone_torch, 5);
            case "prismarine_stairs":
            case "prismarine_brick_stairs":
                return m(Blocks.nether_brick_stairs, stairs(s)); // bridge arch markers

            // ---- Better Fortresses additions (Et Futurum Requiem, vanilla fallbacks) ----
            case "red_nether_bricks":
                return efr("red_netherbrick", 0, Blocks.nether_brick, 0);
            case "cracked_nether_bricks":
                return efr("red_netherbrick", 1, Blocks.nether_brick, 0);
            case "chiseled_nether_bricks":
                return efr("red_netherbrick", 2, Blocks.nether_brick, 0);
            case "red_nether_brick_slab":
                return doubleSlab(s) ? efr("double_red_netherbrick_slab", 0, Blocks.double_stone_slab, 6)
                    : efr("red_netherbrick_slab", slabTop(s), Blocks.stone_slab, 6 | slabTop(s));
            case "red_nether_brick_stairs":
                return efr("red_netherbrick_stairs", stairs(s), Blocks.nether_brick_stairs, stairs(s));
            case "red_nether_brick_wall":
                return efr("red_nether_brick_wall", 0, Blocks.nether_brick_fence, 0);
            case "basalt":
                return efr("basalt", logAxis(s), Blocks.nether_brick, 0);
            case "polished_basalt":
                return efr("basalt", 1 | logAxis(s), Blocks.nether_brick, 0);
            case "smooth_basalt":
                return efr("smooth_basalt", 0, Blocks.nether_brick, 0);
            case "blackstone":
                return efr("blackstone", 0, Blocks.nether_brick, 0);
            case "polished_blackstone_bricks":
                return efr("blackstone", 2, Blocks.nether_brick, 0);
            case "blackstone_stairs":
                return efr("blackstone_stairs", stairs(s), Blocks.nether_brick_stairs, stairs(s));
            case "polished_blackstone_brick_stairs":
                return efr("polished_blackstone_brick_stairs", stairs(s), Blocks.nether_brick_stairs, stairs(s));
            case "polished_blackstone_wall":
                return efr("blackstone_wall", 1, Blocks.nether_brick_fence, 0);
            case "polished_blackstone_button":
                return efr("polished_blackstone_button", torch(s.get("facing", "north")), Blocks.stone_button, torch(s.get("facing", "north")));
            case "magma_block":
                return efr("magma", 0, Blocks.netherrack, 0);
            case "soul_soil":
                return efr("soul_soil", 0, Blocks.soul_sand, 0);
            case "ancient_debris":
                return efr("ancient_debris", 0, Blocks.netherrack, 0);
            case "crimson_planks":
                return efr("wood_planks", 0, Blocks.planks, 1);
            case "warped_planks":
                return efr("wood_planks", 1, Blocks.planks, 1);
            case "crimson_slab":
                return doubleSlab(s) ? efr("double_wood_slab", 0, Blocks.double_wooden_slab, 1)
                    : efr("wood_slab", slabTop(s), Blocks.wooden_slab, 1 | slabTop(s));
            case "warped_slab":
                return doubleSlab(s) ? efr("double_wood_slab", 1, Blocks.double_wooden_slab, 1)
                    : efr("wood_slab", 1 | slabTop(s), Blocks.wooden_slab, 1 | slabTop(s));
            case "crimson_stairs":
                return efr("crimson_stairs", stairs(s), Blocks.spruce_stairs, stairs(s));
            case "crimson_door":
                return door("crimson_door", Blocks.wooden_door, s);
            case "crimson_trapdoor":
                return efr("crimson_trapdoor", trapdoor(s), Blocks.trapdoor, trapdoor(s));
            case "warped_button":
                return efr("warped_button", torch(s.get("facing", "north")), Blocks.wooden_button, torch(s.get("facing", "north")));
            case "lava_cauldron":
                return efr("lava_cauldron", 0, Blocks.cauldron, 0);
            case "diorite":
                return efr("stone", 3, Blocks.stone, 0);
            case "orange_concrete":
                return efr("concrete", 1, Blocks.stained_hardened_clay, 1);
            case "red_sandstone":
                return efr("red_sandstone", 0, Blocks.sandstone, 0);
            case "red_sandstone_stairs":
                return efr("red_sandstone_stairs", stairs(s), Blocks.sandstone_stairs, stairs(s));
            case "purpur_stairs":
                return efr("purpur_stairs", stairs(s), Blocks.quartz_stairs, stairs(s));

            // ---- Et Futurum Requiem (with vanilla fallbacks) ----
            case "andesite":
                return efr("stone", 5, Blocks.stone, 0);
            case "polished_andesite":
                return efr("stone", 6, Blocks.stone, 0);
            case "andesite_slab":
                return doubleSlab(s) ? efr("double_stone_slab_2", 4, Blocks.double_stone_slab, 0)
                    : efr("stone_slab_2", 4 | slabTop(s), Blocks.stone_slab, slabTop(s));
            case "polished_andesite_slab":
                return doubleSlab(s) ? efr("double_stone_slab_2", 5, Blocks.double_stone_slab, 0)
                    : efr("stone_slab_2", 5 | slabTop(s), Blocks.stone_slab, slabTop(s));
            case "polished_andesite_stairs":
                return efr("polished_andesite_stairs", stairs(s), Blocks.stone_brick_stairs, stairs(s));
            case "andesite_wall":
                return efr("stone_wall_2", 2, Blocks.cobblestone_wall, 0);
            case "stone_brick_wall":
                return efr("stone_wall", 0, Blocks.cobblestone_wall, 0);
            case "nether_brick_wall":
                return efr("nether_brick_wall", 0, Blocks.nether_brick_fence, 0);
            case "polished_blackstone":
                return efr("blackstone", 1, Blocks.stonebrick, 0);
            case "chiseled_polished_blackstone":
                return efr("blackstone", 4, Blocks.stonebrick, 3);
            case "polished_blackstone_slab":
                return doubleSlab(s) ? efr("double_blackstone_slab", 1, Blocks.double_stone_slab, 5)
                    : efr("blackstone_slab", 1 | slabTop(s), Blocks.stone_slab, 5 | slabTop(s));
            case "polished_blackstone_stairs":
                return efr("polished_blackstone_stairs", stairs(s), Blocks.stone_brick_stairs, stairs(s));
            case "crying_obsidian":
                return efr("crying_obsidian", 0, Blocks.obsidian, 0);
            case "lodestone":
                return m(Blocks.stonebrick, 3);
            case "cyan_concrete":
                return efr("concrete", 9, Blocks.stained_hardened_clay, 9);
            case "purpur_block":
                return efr("purpur_block", 0, Blocks.quartz_block, 0);
            case "nether_gold_ore":
                return efr("nether_gold_ore", 0, Blocks.gold_ore, 0);
            case "smithing_table":
                return efr("smithing_table", 0, Blocks.crafting_table, 0);
            case "fletching_table":
                return efr("fletching_table", 0, Blocks.crafting_table, 0);
            case "grindstone":
                return m(Blocks.anvil, horizontal(s.get("facing", "north")));
            case "lectern":
                return m(Blocks.bookshelf);
            case "scaffolding":
                return m(Blocks.fence);
            case "barrel":
                return efr("barrel", index6(s.get("facing", "up")), Blocks.chest, 2);
            case "chain": {
                String a = s.get("axis", "y");
                return efr("chain", "x".equals(a) ? 1 : "z".equals(a) ? 2 : 0, Blocks.iron_bars, 0);
            }
            case "lantern":
                return efr("lantern", "true".equals(s.get("hanging")) ? 1 : 0, Blocks.glowstone, 0);
            case "soul_lantern":
                return efr("soul_lantern", "true".equals(s.get("hanging")) ? 1 : 0, Blocks.glowstone, 0);
            case "soul_wall_torch":
                return efr("soul_torch", torch(s.get("facing", "north")), Blocks.torch, torch(s.get("facing", "north")));
            case "stripped_oak_log":
                return efr("log_stripped", logAxis(s), Blocks.log, logAxis(s));
            case "stripped_spruce_log":
                return efr("log_stripped", 1 | logAxis(s), Blocks.log, 1 | logAxis(s));
            case "stripped_oak_wood":
                return efr("wood_stripped", logAxis(s), Blocks.log, 12);
            case "spruce_door":
                return door("door_spruce", Blocks.wooden_door, s);
            case "iron_door":
                return door(null, Blocks.iron_door, s);
            case "spruce_trapdoor":
                return efr("trapdoor_spruce", trapdoor(s), Blocks.trapdoor, trapdoor(s));
            case "spruce_wall_sign":
                return efr("wall_sign_spruce", index6(s.get("facing", "north")), Blocks.wall_sign, index6(s.get("facing", "north")));
            case "birch_pressure_plate":
                return efr("pressure_plate_birch", 0, Blocks.wooden_pressure_plate, 0);
            case "crimson_button":
                return efr("crimson_button", torch(s.get("facing", "north")), Blocks.wooden_button, torch(s.get("facing", "north")));
            // ---- Better Witch Huts additions ----
            case "oak_planks":
                return m(Blocks.planks, 0);
            case "glass_pane":
                return m(Blocks.glass_pane);
            case "black_terracotta":
                return m(Blocks.stained_hardened_clay, 15);
            case "water_cauldron":
                return m(Blocks.cauldron, Math.min(3, Integer.parseInt(s.get("level", "3"))));
            case "crimson_fence":
                return m(Blocks.fence); // leg marker, normally replaced by the fence leg processor
            case "spruce_fence_gate":
                return efr("fence_gate_spruce", gate(s), Blocks.fence_gate, gate(s));
            case "mossy_stone_brick_stairs":
                return efr("mossy_stone_brick_stairs", stairs(s), Blocks.stone_brick_stairs, stairs(s));
            case "potted_cactus":
            case "potted_fern":
            case "potted_azalea_bush":
                return m(Blocks.flower_pot); // the plant goes in the tile entity
            case "green_bed":
                return efr("green_bed", bed(s), Blocks.bed, bed(s));
            case "brown_bed":
                return efr("brown_bed", bed(s), Blocks.bed, bed(s));
            case "black_bed":
                return efr("black_bed", bed(s), Blocks.bed, bed(s));
            case "blue_bed":
                return efr("blue_bed", bed(s), Blocks.bed, bed(s));
            case "gray_bed":
                return efr("gray_bed", bed(s), Blocks.bed, bed(s));
            case "lime_bed":
                return efr("lime_bed", bed(s), Blocks.bed, bed(s));
            default:
                if (n.endsWith("_wall_banner")) {
                    return efr("banner", index6(s.get("facing", "north")), Blocks.air, 0);
                }
                return m(Blocks.stonebrick, 0);
        }
    }

    /** Fence gate: S0 W1 N2 E3, +4 open. */
    private static int gate(State s) {
        return horizontal(s.get("facing", "north")) | ("true".equals(s.get("open")) ? 4 : 0);
    }

    private static int bed(State s) {
        return horizontal(s.get("facing", "north")) | ("head".equals(s.get("part")) ? 8 : 0);
    }

    /** Trapdoor: N0 S1 W2 E3, +4 open, +8 top half. */
    private static int trapdoor(State s) {
        int m;
        switch (s.get("facing", "north")) {
            case "south":
                m = 1;
                break;
            case "west":
                m = 2;
                break;
            case "east":
                m = 3;
                break;
            default:
                m = 0;
        }
        if ("true".equals(s.get("open"))) m |= 4;
        if ("top".equals(s.get("half"))) m |= 8;
        return m;
    }

    private static Mapped door(String efrName, Block fallback, State s) {
        Block b = efrName == null ? fallback : Reg.block("etfuturum:" + efrName);
        if (b == null) b = fallback;
        if ("upper".equals(s.get("half"))) {
            return m(b, 8 | ("right".equals(s.get("hinge")) ? 1 : 0));
        }
        int f;
        switch (s.get("facing", "north")) {
            case "east":
                f = 0;
                break;
            case "south":
                f = 1;
                break;
            case "west":
                f = 2;
                break;
            default:
                f = 3;
        }
        return m(b, f | ("true".equals(s.get("open")) ? 4 : 0));
    }
}
