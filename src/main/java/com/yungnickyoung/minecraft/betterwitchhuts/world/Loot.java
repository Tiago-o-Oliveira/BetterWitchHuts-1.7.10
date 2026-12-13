package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import com.yungnickyoung.minecraft.betterwitchhuts.BWHConfig;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Reg;

import cpw.mods.fml.common.Loader;

/**
 * Hut loot. Each loot pool is its own ChestGenHooks category, so other mods can change them. A chest is filled
 * through one top-level category ({@link #HUT} or {@link #RUINED}) holding a single entry that rolls every pool:
 * that way per-player loot mods (the Lootr port) that remember one category per chest re-roll all pools.
 */
public final class Loot {

    private Loot() {}

    public static final String HUT = "betterwitchhuts:hut";
    public static final String RUINED = "betterwitchhuts:ruined_hut";

    /** The original two 1.18 pools. */
    public static final String CATEGORY = "betterwitchhuts:hut_0";
    public static final String WITCHERY = "betterwitchhuts:hut_witchery";
    public static final String THAUMCRAFT = "betterwitchhuts:hut_thaumcraft";
    public static final String RUINED_JUNK = "betterwitchhuts:ruined_hut#0";
    public static final String RUINED_WITCHERY = "betterwitchhuts:ruined_hut_witchery";

    public static void fill(IInventory inv, boolean ruined, Random rand) {
        String cat = ruined ? RUINED : HUT;
        WeightedRandomChestContent.generateChestContents(rand, ChestGenHooks.getItems(cat, rand), inv,
            ChestGenHooks.getCount(cat, rand));
    }

    /** One entry that fills a whole chest from several pools. */
    private static final class AllPools extends WeightedRandomChestContent {

        private final List<String> pools = new ArrayList<>();

        AllPools() {
            super(new ItemStack(Blocks.chest), 0, 0, 1);
        }

        AllPools pool(String category) {
            pools.add(category);
            return this;
        }

        @Override
        protected ItemStack[] generateChestContent(Random random, IInventory inv) {
            // roll into a scratch inventory, so mixins that tag chests on generateChestContents don't see the
            // sub-pools, then move the items to free slots of the real inventory
            InventoryBasic scratch = new InventoryBasic("", false, 27);
            for (String p : pools) {
                int count = ChestGenHooks.getCount(p, random);
                if (count <= 0) continue;
                WeightedRandomChestContent.generateChestContents(random, ChestGenHooks.getItems(p, random), scratch, count);
            }
            List<Integer> free = new ArrayList<>();
            for (int i = 0; i < inv.getSizeInventory(); i++) if (inv.getStackInSlot(i) == null) free.add(i);
            for (int i = 0; i < scratch.getSizeInventory() && !free.isEmpty(); i++) {
                ItemStack s = scratch.getStackInSlot(i);
                if (s != null) inv.setInventorySlotContents(free.remove(random.nextInt(free.size())), s);
            }
            return new ItemStack[0];
        }
    }

    private static void add(ChestGenHooks info, Item item, int meta, int min, int max, int weight) {
        if (item != null) info.addItem(new WeightedRandomChestContent(new ItemStack(item, 1, meta), min, max, weight));
    }

    private static void add(ChestGenHooks info, String item, int meta, int min, int max, int weight) {
        add(info, Reg.item(item), meta, min, max, weight);
    }

    private static ChestGenHooks pool(String name, int min, int max) {
        ChestGenHooks h = ChestGenHooks.getInfo(name);
        h.setMin(min);
        h.setMax(max);
        return h;
    }

    public static void register() {
        ChestGenHooks a = pool(CATEGORY + "#0", 3, 5);
        add(a, Items.sugar, 0, 1, 3, 10);
        add(a, Items.gunpowder, 0, 2, 5, 10);
        add(a, Items.carrot, 0, 3, 6, 10);
        add(a, "etfuturum:rabbit_foot", 0, 1, 1, 1);
        add(a, Items.fish, 3, 1, 1, 5); // pufferfish
        add(a, "etfuturum:phantom_membrane", 0, 1, 1, 5);
        add(a, Items.redstone, 0, 4, 7, 10);
        add(a, Items.spider_eye, 0, 1, 3, 10);
        add(a, Items.slime_ball, 0, 4, 8, 10);

        ChestGenHooks b = pool(CATEGORY + "#1", 2, 4);
        add(b, Items.potionitem, 0, 1, 1, 10); // water bottle
        add(b, Items.potionitem, 8194, 1, 1, 10); // swiftness
        add(b, Items.potionitem, 8198, 1, 1, 10); // night vision
        add(b, Items.potionitem, 8206, 1, 1, 10); // invisibility
        add(b, Items.potionitem, 16392, 1, 1, 10); // splash weakness
        add(b, Items.potionitem, 16396, 1, 1, 10); // splash harming
        add(b, Items.potionitem, 16394, 1, 1, 10); // splash slowness

        // Witchery: what a working witch keeps around
        ChestGenHooks w = pool(WITCHERY, 3, 5);
        String ing = "witchery:ingredient";
        add(w, ing, 18, 2, 5, 10); // wood ash
        add(w, ing, 21, 1, 3, 8); // belladonna flower
        add(w, ing, 22, 1, 2, 8); // mandrake root
        add(w, ing, 111, 1, 2, 5); // wormwood
        add(w, ing, 156, 1, 2, 4); // wolfsbane
        add(w, ing, 24, 1, 3, 6); // bat wool
        add(w, ing, 25, 1, 2, 6); // dog tongue
        add(w, ing, 90, 1, 2, 5); // toe of frog
        add(w, ing, 89, 1, 1, 4); // owlet's wing
        add(w, ing, 27, 1, 3, 6); // clay jar
        add(w, ing, 14, 2, 4, 6); // mutandis
        add(w, ing, 34, 1, 1, 3); // whiff of magic
        add(w, ing, 28, 1, 1, 3); // foul fume
        add(w, ing, 128, 1, 2, 3); // graveyard dust
        add(w, ing, 10, 1, 1, 1); // attuned stone
        add(w, ing, 48, 1, 1, 2); // book: circle magic
        add(w, ing, 46, 1, 1, 2); // book: witches' oven
        add(w, ing, 47, 1, 1, 2); // book: distilling
        add(w, ing, 81, 1, 1, 2); // book: herbology
        add(w, "witchery:seedsbelladonna", 0, 2, 4, 6);
        add(w, "witchery:seedsmandrake", 0, 2, 4, 6);
        add(w, "witchery:seedswormwood", 0, 1, 3, 4);
        add(w, "witchery:seedswolfsbane", 0, 1, 3, 3);
        add(w, "witchery:seedsartichoke", 0, 1, 3, 4);
        add(w, "witchery:garlic", 0, 1, 3, 4);
        add(w, "witchery:chalkritual", 0, 1, 1, 4);
        add(w, "witchery:taglockkit", 0, 1, 2, 4);
        add(w, "witchery:poppet", 0, 1, 1, 2);
        add(w, "witchery:witchhat", 0, 1, 1, 1);

        // Thaumcraft: a witch dabbling in thaumaturgy
        ChestGenHooks t = pool(THAUMCRAFT, 1, 2);
        for (int shard = 0; shard < 6; shard++) add(t, "Thaumcraft:ItemShard", shard, 1, 3, 6);
        add(t, "Thaumcraft:ItemNugget", 5, 1, 3, 6); // quicksilver drop
        add(t, "Thaumcraft:ItemResource", 6, 1, 1, 4); // amber
        add(t, "Thaumcraft:ItemResource", 14, 1, 2, 4); // salis mundus
        add(t, "Thaumcraft:ItemResource", 9, 1, 2, 5); // knowledge fragment
        add(t, "Thaumcraft:ItemZombieBrain", 0, 1, 1, 3);
        add(t, "Thaumcraft:ItemLootBag", 0, 1, 1, 3); // common treasure
        add(t, "Thaumcraft:ItemLootBag", 1, 1, 1, 1); // uncommon treasure

        // abandoned huts: leftovers
        ChestGenHooks r = pool(RUINED_JUNK, 3, 6);
        add(r, Items.bone, 0, 1, 4, 10);
        add(r, Items.rotten_flesh, 0, 1, 4, 10);
        add(r, Items.string, 0, 1, 3, 8);
        add(r, Items.spider_eye, 0, 1, 2, 8);
        add(r, Items.glass_bottle, 0, 1, 3, 8);
        add(r, Items.fermented_spider_eye, 0, 1, 1, 3);
        add(r, Items.potionitem, 16392, 1, 1, 3); // splash weakness
        add(r, Item.getItemFromBlock(Blocks.web), 0, 1, 2, 4);
        ChestGenHooks rw = pool(RUINED_WITCHERY, 1, 3);
        add(rw, ing, 18, 2, 6, 10); // wood ash
        add(rw, ing, 128, 1, 3, 6); // graveyard dust
        add(rw, ing, 66, 1, 2, 3); // spectral dust
        add(rw, ing, 114, 1, 1, 2); // condensed fear
        add(rw, ing, 64, 1, 1, 1); // necromantic stone
        add(rw, "witchery:taglockkit", 0, 1, 1, 3);
        add(rw, "witchery:seedsmandrake", 0, 1, 2, 4);

        AllPools hut = new AllPools().pool(CATEGORY + "#0")
            .pool(CATEGORY + "#1");
        if (BWHConfig.witcheryLoot) hut.pool(WITCHERY);
        if (BWHConfig.thaumcraftLoot && Loader.isModLoaded("Thaumcraft")) hut.pool(THAUMCRAFT);
        ChestGenHooks h = pool(HUT, 1, 1);
        h.addItem(hut);

        AllPools ruined = new AllPools().pool(RUINED_JUNK);
        if (BWHConfig.witcheryLoot) ruined.pool(RUINED_WITCHERY);
        ChestGenHooks rh = pool(RUINED, 1, 1);
        rh.addItem(ruined);
    }
}
