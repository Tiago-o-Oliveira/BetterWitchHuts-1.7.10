package com.yungnickyoung.minecraft.betterwitchhuts.template;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;

import com.yungnickyoung.minecraft.betterwitchhuts.BWHConfig;

import cpw.mods.fml.common.registry.GameData;

/** Registry lookups by name, cached. Et Futurum lookups return null when EFR is absent, disabled, or off in config. */
public final class Reg {

    private static final Map<String, Block> BLOCKS = new HashMap<>();
    private static final Map<String, Item> ITEMS = new HashMap<>();

    private Reg() {}

    public static synchronized Block block(String name) {
        if (name.startsWith("etfuturum:") && !BWHConfig.useEtFuturum) return null;
        if (BLOCKS.containsKey(name)) return BLOCKS.get(name);
        Block b = GameData.getBlockRegistry()
            .getObject(name);
        if (b == Blocks.air && !name.equals("minecraft:air")) b = null;
        BLOCKS.put(name, b);
        return b;
    }

    public static synchronized Item item(String name) {
        if (name.startsWith("etfuturum:") && !BWHConfig.useEtFuturum) return null;
        if (ITEMS.containsKey(name)) return ITEMS.get(name);
        Item i = GameData.getItemRegistry()
            .getObject(name);
        ITEMS.put(name, i);
        return i;
    }

    public static void clear() {
        BLOCKS.clear();
        ITEMS.clear();
    }
}
