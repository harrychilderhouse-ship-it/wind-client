package dev.wind.render;

public final class AnimationUtil {
    private AnimationUtil() {}

    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Fast start, slow finish. t in 0..1. */
    public static float easeOutExpo(float t) {
        return t >= 1f ? 1f : 1f - (float) Math.pow(2.0, -10.0 * t);
    }
}
