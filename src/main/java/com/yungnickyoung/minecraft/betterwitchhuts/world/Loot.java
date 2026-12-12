package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.Random;

import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import com.yungnickyoung.minecraft.betterwitchhuts.template.Reg;

/**
 * betterwitchhuts:chests/hut_0 as two ChestGenHooks categories (one per loot pool), so other mods can change them
 * and per-player loot mods (Lootr) see the chests.
 */
public final class Loot {

    private Loot() {}

    public static final String CATEGORY = "betterwitchhuts:hut_0";

    public static void fill(IInventory inv, String lootTable, Random rand) {
        for (int i = 0; i < 2; i++) {
            String cat = CATEGORY + "#" + i;
            WeightedRandomChestContent.generateChestContents(rand, ChestGenHooks.getItems(cat, rand), inv,
                ChestGenHooks.getCount(cat, rand));
        }
    }

    private static void add(ChestGenHooks info, Item item, int meta, int min, int max, int weight) {
        if (item != null) info.addItem(new WeightedRandomChestContent(new ItemStack(item, 1, meta), min, max, weight));
    }

    public static void register() {
        ChestGenHooks a = ChestGenHooks.getInfo(CATEGORY + "#0");
        a.setMin(3);
        a.setMax(5);
        add(a, Items.sugar, 0, 1, 3, 10);
        add(a, Items.gunpowder, 0, 2, 5, 10);
        add(a, Items.carrot, 0, 3, 6, 10);
        add(a, Reg.item("etfuturum:rabbit_foot"), 0, 1, 1, 1);
        add(a, Items.fish, 3, 1, 1, 5); // pufferfish
        add(a, Reg.item("etfuturum:phantom_membrane"), 0, 1, 1, 5);
        add(a, Items.redstone, 0, 4, 7, 10);
        add(a, Items.spider_eye, 0, 1, 3, 10);
        add(a, Items.slime_ball, 0, 4, 8, 10);

        ChestGenHooks b = ChestGenHooks.getInfo(CATEGORY + "#1");
        b.setMin(2);
        b.setMax(4);
        add(b, Items.potionitem, 0, 1, 1, 10); // water bottle
        add(b, Items.potionitem, 8194, 1, 1, 10); // swiftness
        add(b, Items.potionitem, 8198, 1, 1, 10); // night vision
        add(b, Items.potionitem, 8206, 1, 1, 10); // invisibility
        add(b, Items.potionitem, 16392, 1, 1, 10); // splash weakness
        add(b, Items.potionitem, 16396, 1, 1, 10); // splash harming
        add(b, Items.potionitem, 16394, 1, 1, 10); // splash slowness
    }
}
