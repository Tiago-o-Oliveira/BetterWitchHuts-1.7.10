package com.yungnickyoung.minecraft.betterwitchhuts.template;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** 1.16 net.minecraft.util.Rotation, same ordinal order and maths (pivot at 0,0,0, no mirroring). */
public enum Rot {

    NONE,
    CLOCKWISE_90,
    CLOCKWISE_180,
    COUNTERCLOCKWISE_90;

    public static Rot random(Random r) {
        return values()[r.nextInt(4)];
    }

    public static List<Rot> shuffled(Random r) {
        List<Rot> list = new ArrayList<>(Arrays.asList(values()));
        Collections.shuffle(list, r);
        return list;
    }

    /** Block position transform: returns {x, y, z}. */
    public int[] apply(int x, int y, int z) {
        switch (this) {
            case CLOCKWISE_90:
                return new int[] { -z, y, x };
            case COUNTERCLOCKWISE_90:
                return new int[] { z, y, -x };
            case CLOCKWISE_180:
                return new int[] { -x, y, -z };
            default:
                return new int[] { x, y, z };
        }
    }

    /** Entity (double) position transform, matching 1.16 Template.transformedVec3d with pivot 0. */
    public double[] apply(double x, double y, double z) {
        switch (this) {
            case CLOCKWISE_90:
                return new double[] { 1 - z, y, x };
            case COUNTERCLOCKWISE_90:
                return new double[] { z, y, 1 - x };
            case CLOCKWISE_180:
                return new double[] { 1 - x, y, 1 - z };
            default:
                return new double[] { x, y, z };
        }
    }

    /** Rotates a direction name (north/south/east/west; up/down unchanged). */
    public String facing(String f) {
        if (this == NONE) return f;
        int idx = horizontalOrder(f);
        if (idx < 0) return f;
        int steps = this == CLOCKWISE_90 ? 1 : this == CLOCKWISE_180 ? 2 : 3;
        return HORIZ[(idx + steps) % 4];
    }

    /** Clockwise order seen from above. */
    private static final String[] HORIZ = { "north", "east", "south", "west" };

    private static int horizontalOrder(String f) {
        for (int i = 0; i < 4; i++) if (HORIZ[i].equals(f)) return i;
        return -1;
    }

    public int sixteenthSteps() {
        return this == CLOCKWISE_90 ? 4 : this == CLOCKWISE_180 ? 8 : this == COUNTERCLOCKWISE_90 ? 12 : 0;
    }

    public boolean swapsAxes() {
        return this == CLOCKWISE_90 || this == COUNTERCLOCKWISE_90;
    }

    public float yaw(float yaw) {
        switch (this) {
            case CLOCKWISE_90:
                return yaw + 90.0F;
            case CLOCKWISE_180:
                return yaw + 180.0F;
            case COUNTERCLOCKWISE_90:
                return yaw + 270.0F;
            default:
                return yaw;
        }
    }
}
