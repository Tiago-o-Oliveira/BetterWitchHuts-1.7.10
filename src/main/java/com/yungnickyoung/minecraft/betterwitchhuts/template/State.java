package com.yungnickyoung.minecraft.betterwitchhuts.template;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** A 1.16 block state as written in the templates: a name plus string properties. Immutable. */
public final class State {

    public final String name;
    public final Map<String, String> props;

    public State(String name, Map<String, String> props) {
        this.name = name.indexOf(':') < 0 ? "minecraft:" + name : name;
        this.props = Collections.unmodifiableMap(new TreeMap<>(props));
    }

    public String get(String key) {
        return props.get(key);
    }

    public String get(String key, String def) {
        String v = props.get(key);
        return v == null ? def : v;
    }

    /** Copy with one property changed. */
    public State with(String key, String value) {
        Map<String, String> p = new java.util.TreeMap<>(props);
        p.put(key, value);
        return new State(name, p);
    }

    /** Copy with another block name and the same properties. */
    public State rename(String newName) {
        return new State(newName, props);
    }

    public boolean is(String n) {
        return name.equals(n);
    }

    /** Parses "minecraft:foo[a=b,c=d]" or "foo". */
    public static State parse(String s) {
        String str = s.trim();
        int nbt = str.indexOf('{'); // block entity data ("minecraft:spawner{...}") is dropped, like 1.16 does
        if (nbt >= 0) str = str.substring(0, nbt);
        Map<String, String> p = new TreeMap<>();
        int b = str.indexOf('[');
        String n = b < 0 ? str : str.substring(0, b);
        if (b >= 0) {
            String inner = str.substring(b + 1, str.lastIndexOf(']'));
            for (String kv : inner.split(",")) {
                int eq = kv.indexOf('=');
                if (eq > 0) p.put(kv.substring(0, eq).trim(), kv.substring(eq + 1).trim());
            }
        }
        return new State(n, p);
    }

    /** Equivalent of 1.16 BlockState.rotate for every property the stronghold templates use. */
    public State rotate(Rot rot) {
        if (rot == Rot.NONE || props.isEmpty()) return this;
        Map<String, String> p = new TreeMap<>(props);
        if (p.containsKey("facing")) p.put("facing", rot.facing(p.get("facing")));
        if (p.containsKey("axis") && rot.swapsAxes()) {
            String a = p.get("axis");
            p.put("axis", "x".equals(a) ? "z" : "z".equals(a) ? "x" : a);
        }
        if (p.containsKey("rotation")) {
            p.put("rotation", Integer.toString((Integer.parseInt(p.get("rotation")) + rot.sixteenthSteps()) & 15));
        }
        if (p.containsKey("orientation")) {
            String[] parts = p.get("orientation")
                .split("_");
            p.put("orientation", rot.facing(parts[0]) + "_" + rot.facing(parts[1]));
        }
        String n = props.get("north"), e = props.get("east"), s = props.get("south"), w = props.get("west");
        if (n != null && e != null && s != null && w != null) {
            String[] vals = { n, e, s, w };
            int steps = rot == Rot.CLOCKWISE_90 ? 1 : rot == Rot.CLOCKWISE_180 ? 2 : 3;
            String[] keys = { "north", "east", "south", "west" };
            for (int i = 0; i < 4; i++) p.put(keys[(i + steps) % 4], vals[i]);
        }
        return new State(name, p);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof State && ((State) o).name.equals(name) && ((State) o).props.equals(props);
    }

    @Override
    public int hashCode() {
        return name.hashCode() * 31 + props.hashCode();
    }

    @Override
    public String toString() {
        return props.isEmpty() ? name : name + props;
    }
}
