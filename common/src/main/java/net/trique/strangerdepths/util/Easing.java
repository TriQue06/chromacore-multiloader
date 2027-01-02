package net.trique.strangerdepths.util;

import net.minecraft.util.Mth;

/** Curves that turn a steady 0..1 progress into a livelier 0..1 movement. */
public final class Easing {

    private Easing() {
    }

    /** How far {@code time} is on its way between two moments, from 0 to 1. */
    public static float progress(float time, float from, float to) {
        return Mth.clamp((time - from) / (to - from), 0.0F, 1.0F);
    }

    /** Starts and ends softly. */
    public static float smoothstep(float from, float to, float time) {
        float x = progress(time, from, to);
        return x * x * (3.0F - 2.0F * x);
    }

    /** Starts fast, ends softly. */
    public static float outCubic(float x) {
        float u = 1.0F - x;
        return 1.0F - u * u * u;
    }

    /** Like {@link #outCubic}, but even faster at the start. */
    public static float outQuart(float x) {
        float u = 1.0F - x;
        return 1.0F - u * u * u * u;
    }

    /** Shoots past the target and settles back on it; a bigger {@code overshoot} shoots further. */
    public static float outBack(float x, float overshoot) {
        float u = x - 1.0F;
        return 1.0F + (overshoot + 1.0F) * u * u * u + overshoot * u * u;
    }

    /** {@link #outBack} in reverse: swings back a little before it leaves. */
    public static float inBack(float x, float overshoot) {
        return (overshoot + 1.0F) * x * x * x - overshoot * x * x;
    }
}
