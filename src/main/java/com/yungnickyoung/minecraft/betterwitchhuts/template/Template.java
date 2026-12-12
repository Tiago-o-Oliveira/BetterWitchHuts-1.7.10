package com.yungnickyoung.minecraft.betterwitchhuts.template;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.yungnickyoung.minecraft.betterwitchhuts.BetterWitchHuts;
import com.yungnickyoung.minecraft.betterwitchhuts.jigsaw.Box;
import com.yungnickyoung.minecraft.betterwitchhuts.nbt.NbtReader;

/** A 1.16 structure template (.nbt) loaded from the mod jar. */
public final class Template {

    public static final class BlockInfo {

        public final int x, y, z;
        public final State state;
        public final Map<String, Object> nbt; // block entity data, or null

        BlockInfo(int x, int y, int z, State state, Map<String, Object> nbt) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.state = state;
            this.nbt = nbt;
        }
    }

    public static final class EntityInfo {

        public final double x, y, z;
        public final int bx, by, bz;
        public final Map<String, Object> nbt;

        EntityInfo(double x, double y, double z, int bx, int by, int bz, Map<String, Object> nbt) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.bx = bx;
            this.by = by;
            this.bz = bz;
            this.nbt = nbt;
        }
    }

    /** A jigsaw block placed in the world: absolute position and rotated state. */
    public static final class Jigsaw {

        public final int x, y, z;
        public final State state;
        public final String pool, name, target, joint, finalState;

        Jigsaw(int x, int y, int z, State state, String pool, String name, String target, String joint,
            String finalState) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.state = state;
            this.pool = pool;
            this.name = name;
            this.target = target;
            this.joint = joint;
            this.finalState = finalState;
        }

        public String front() {
            return state.get("orientation", "north_up")
                .split("_")[0];
        }

        public String top() {
            return state.get("orientation", "north_up")
                .split("_")[1];
        }
    }

    public final String name;
    public final int sizeX, sizeY, sizeZ;
    public final List<BlockInfo> blocks;
    public final List<EntityInfo> entities;
    private final List<BlockInfo> jigsaws;
    /**
     * Blocks carrying block-entity data in the order 1.16 processes them (sorted by y, x, z). Processors that count
     * things per placement (chests, banners) depend on this order.
     */
    public final List<BlockInfo> nbtOrder;

    private Template(String name, int sx, int sy, int sz, List<BlockInfo> blocks, List<EntityInfo> entities) {
        this.name = name;
        this.sizeX = sx;
        this.sizeY = sy;
        this.sizeZ = sz;
        this.blocks = blocks;
        this.entities = entities;
        List<BlockInfo> j = new ArrayList<>();
        for (BlockInfo b : blocks) if (b.state.is("minecraft:jigsaw")) j.add(b);
        this.jigsaws = j;
        List<BlockInfo> o = new ArrayList<>();
        for (BlockInfo b : blocks) if (b.nbt != null) o.add(b);
        Collections.sort(o, new java.util.Comparator<BlockInfo>() {

            @Override
            public int compare(BlockInfo a, BlockInfo b) {
                if (a.y != b.y) return Integer.compare(a.y, b.y);
                if (a.x != b.x) return Integer.compare(a.x, b.x);
                return Integer.compare(a.z, b.z);
            }
        });
        this.nbtOrder = o;
    }

    public boolean isEmpty() {
        return blocks.isEmpty();
    }

    // ---- geometry (pivot 0,0,0 like jigsaw pieces) ----

    public Box boundingBox(int px, int py, int pz, Rot rot) {
        int[] a = rot.apply(0, 0, 0);
        int[] b = rot.apply(sizeX - 1, sizeY - 1, sizeZ - 1);
        return new Box(
            Math.min(a[0], b[0]) + px,
            Math.min(a[1], b[1]) + py,
            Math.min(a[2], b[2]) + pz,
            Math.max(a[0], b[0]) + px,
            Math.max(a[1], b[1]) + py,
            Math.max(a[2], b[2]) + pz);
    }

    /** Jigsaw blocks transformed into place, shuffled like SingleJigsawPiece.getJigsawBlocks. */
    public List<Jigsaw> jigsaws(int px, int py, int pz, Rot rot, Random random) {
        List<Jigsaw> out = new ArrayList<>(jigsaws.size());
        for (BlockInfo b : jigsaws) {
            int[] p = rot.apply(b.x, b.y, b.z);
            Map<String, Object> n = b.nbt == null ? new HashMap<String, Object>() : b.nbt;
            out.add(
                new Jigsaw(
                    p[0] + px,
                    p[1] + py,
                    p[2] + pz,
                    b.state.rotate(rot),
                    NbtReader.s(n.get("pool")),
                    NbtReader.s(n.get("name")),
                    NbtReader.s(n.get("target")),
                    NbtReader.s(n.get("joint")),
                    NbtReader.s(n.get("final_state"))));
        }
        Collections.shuffle(out, random);
        return out;
    }

    // ---- loading ----

    private static final Map<String, Template> CACHE = new HashMap<>();

    /** "betterwitchhuts:bridge/x" -> "bridge/x" */
    public static String normalize(String id) {
        return id == null ? null : id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
    }

    /** Loads betterwitchhuts:<path>, e.g. "rooms/grand_library". */
    public static synchronized Template get(String id) {
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        Template t = CACHE.get(path);
        if (t != null) return t;
        String res = "/assets/betterwitchhuts/structures/" + path + ".nbt";
        try (InputStream in = Template.class.getResourceAsStream(res)) {
            if (in == null) {
                // 1.16 substitutes an empty template, which can never connect; a couple of pool entries rely on that
                BetterWitchHuts.LOGGER.debug("Missing template {}", res);
                t = new Template(path, 0, 0, 0, new ArrayList<BlockInfo>(), new ArrayList<EntityInfo>());
            } else {
                t = parse(path, NbtReader.readCompressed(in));
            }
        } catch (Exception e) {
            BetterWitchHuts.LOGGER.error("Failed to load template {}", res, e);
            t = new Template(path, 0, 0, 0, new ArrayList<BlockInfo>(), new ArrayList<EntityInfo>());
        }
        CACHE.put(path, t);
        return t;
    }

    private static Template parse(String name, Map<String, Object> root) {
        List<Object> size = NbtReader.list(root.get("size"));
        List<Object> palette = NbtReader.list(root.get("palette"));
        List<State> states = new ArrayList<>(palette.size());
        for (Object o : palette) {
            Map<String, Object> c = NbtReader.compound(o);
            Map<String, String> props = new HashMap<>();
            for (Map.Entry<String, Object> e : NbtReader.compound(c.get("Properties"))
                .entrySet()) props.put(e.getKey(), NbtReader.s(e.getValue()));
            states.add(new State(NbtReader.s(c.get("Name")), props));
        }
        List<BlockInfo> blocks = new ArrayList<>();
        for (Object o : NbtReader.list(root.get("blocks"))) {
            Map<String, Object> c = NbtReader.compound(o);
            List<Object> pos = NbtReader.list(c.get("pos"));
            Map<String, Object> nbt = c.containsKey("nbt") ? NbtReader.compound(c.get("nbt")) : null;
            blocks.add(
                new BlockInfo(
                    NbtReader.i(pos.get(0)),
                    NbtReader.i(pos.get(1)),
                    NbtReader.i(pos.get(2)),
                    states.get(NbtReader.i(c.get("state"))),
                    nbt));
        }
        List<EntityInfo> entities = new ArrayList<>();
        for (Object o : NbtReader.list(root.get("entities"))) {
            Map<String, Object> c = NbtReader.compound(o);
            List<Object> pos = NbtReader.list(c.get("pos"));
            List<Object> bpos = NbtReader.list(c.get("blockPos"));
            entities.add(
                new EntityInfo(
                    NbtReader.d(pos.get(0)),
                    NbtReader.d(pos.get(1)),
                    NbtReader.d(pos.get(2)),
                    NbtReader.i(bpos.get(0)),
                    NbtReader.i(bpos.get(1)),
                    NbtReader.i(bpos.get(2)),
                    NbtReader.compound(c.get("nbt"))));
        }
        return new Template(
            name,
            NbtReader.i(size.get(0)),
            NbtReader.i(size.get(1)),
            NbtReader.i(size.get(2)),
            blocks,
            entities);
    }
}
