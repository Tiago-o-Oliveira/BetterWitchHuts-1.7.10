package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.HashMap;

import com.yungnickyoung.minecraft.betterwitchhuts.template.State;

final class States {

    private States() {}

    static final State AIR = simple("minecraft:air");

    static State simple(String name) {
        return new State(name, new HashMap<String, String>());
    }
}
