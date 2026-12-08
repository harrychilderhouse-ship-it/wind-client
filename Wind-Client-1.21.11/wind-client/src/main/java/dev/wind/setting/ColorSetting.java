package dev.wind.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.wind.render.ColorUtil;

/** A color stored as HSV so the picker can edit it without precision loss. */
public class ColorSetting extends Setting<Integer> {
    private float hue;
    private float sat;
    private float val;

    public ColorSetting(String name, int rgb) {
        super(name);
        setFromRgb(rgb);
    }

    @Override public Integer get() { return getRgb(); }
    public float getHue() { return hue; }
    public float getSat() { return sat; }
    public float getVal() { return val; }

    public void setHsv(float h, float s, float v) {
        hue = Math.max(0f, Math.min(1f, h));
        sat = Math.max(0f, Math.min(1f, s));
        val = Math.max(0f, Math.min(1f, v));
    }

    public void setFromRgb(int rgb) {
        float[] hsv = ColorUtil.rgbToHsv(rgb);
        setHsv(hsv[0], hsv[1], hsv[2]);
    }

    /** Opaque ARGB color. */
    public int getRgb() { return ColorUtil.hsvToRgb(hue, sat, val); }

    public int getArgb(int alpha) { return ColorUtil.withAlpha(getRgb(), alpha); }

    @Override
    public JsonElement serialize() { return new JsonPrimitive(getRgb() & 0xFFFFFF); }

    @Override
    public void deserialize(JsonElement element) { setFromRgb(element.getAsInt()); }
}
