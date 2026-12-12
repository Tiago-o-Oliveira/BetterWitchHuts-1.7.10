package com.yungnickyoung.minecraft.betterwitchhuts.template;

import net.minecraft.block.Block;

/** A 1.7.10 block + metadata. */
public final class Mapped {

    public final Block block;
    public final int meta;

    public Mapped(Block block, int meta) {
        this.block = block;
        this.meta = meta;
    }
}
