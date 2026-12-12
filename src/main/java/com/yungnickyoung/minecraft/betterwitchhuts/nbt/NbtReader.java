package com.yungnickyoung.minecraft.betterwitchhuts.nbt;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Tiny reader for gzipped NBT files (the 1.16 structure template format). Produces plain Java objects: Map for
 * compounds, List for lists, boxed numbers, String and primitive arrays. Independent of 1.7.10's NBT classes, which
 * can't read int lists by index.
 */
public final class NbtReader {

    private NbtReader() {}

    @SuppressWarnings("unchecked")
    public static Map<String, Object> readCompressed(InputStream in) throws IOException {
        try (DataInputStream data = new DataInputStream(new GZIPInputStream(in))) {
            int type = data.readByte();
            if (type != 10) throw new IOException("Root tag is not a compound");
            data.readUTF();
            return (Map<String, Object>) read(data, 10);
        }
    }

    private static Object read(DataInputStream in, int type) throws IOException {
        switch (type) {
            case 1:
                return in.readByte();
            case 2:
                return in.readShort();
            case 3:
                return in.readInt();
            case 4:
                return in.readLong();
            case 5:
                return in.readFloat();
            case 6:
                return in.readDouble();
            case 7: {
                byte[] b = new byte[in.readInt()];
                in.readFully(b);
                return b;
            }
            case 8:
                return in.readUTF();
            case 9: {
                int elemType = in.readByte();
                int len = in.readInt();
                List<Object> list = new ArrayList<>(Math.max(len, 0));
                for (int i = 0; i < len; i++) list.add(read(in, elemType));
                return list;
            }
            case 10: {
                Map<String, Object> map = new LinkedHashMap<>();
                while (true) {
                    int t = in.readByte();
                    if (t == 0) return map;
                    String name = in.readUTF();
                    map.put(name, read(in, t));
                }
            }
            case 11: {
                int[] a = new int[in.readInt()];
                for (int i = 0; i < a.length; i++) a[i] = in.readInt();
                return a;
            }
            case 12: {
                long[] a = new long[in.readInt()];
                for (int i = 0; i < a.length; i++) a[i] = in.readLong();
                return a;
            }
            default:
                throw new IOException("Unknown NBT tag type " + type);
        }
    }

    // ---- small accessors ----

    @SuppressWarnings("unchecked")
    public static Map<String, Object> compound(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : new LinkedHashMap<String, Object>();
    }

    @SuppressWarnings("unchecked")
    public static List<Object> list(Object o) {
        return o instanceof List ? (List<Object>) o : new ArrayList<Object>();
    }

    public static int i(Object o) {
        return o instanceof Number ? ((Number) o).intValue() : 0;
    }

    public static double d(Object o) {
        return o instanceof Number ? ((Number) o).doubleValue() : 0;
    }

    public static String s(Object o) {
        return o == null ? "" : o.toString();
    }
}
