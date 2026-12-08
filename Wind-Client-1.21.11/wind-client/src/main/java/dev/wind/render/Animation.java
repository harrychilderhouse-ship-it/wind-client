package dev.wind.render;

/**
 * Frame-rate independent exponential ease-out toward a target value.
 * Each instance tracks its own clock, so it is safe to update from any render path.
 */
public final class Animation {
    private final float speed;
    private float value;
    private long last = -1L;

    public Animation(float speed) {
        this(speed, 0f);
    }

    public Animation(float speed, float initial) {
        this.speed = speed;
        this.value = initial;
    }

    public float update(float target) {
        long now = System.nanoTime();
        float dt = last < 0L ? 0f : Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;
        value += (target - value) * (1f - (float) Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.001f) value = target;
        return value;
    }

    public float get() { return value; }

    public void set(float v) { value = v; }
}
