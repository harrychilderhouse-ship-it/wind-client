package dev.wind.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting<Double> {
    private double value;
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        set(defaultValue);
    }

    @Override public Double get() { return value; }
    public double getValue() { return value; }
    public int getInt() { return (int) Math.round(value); }
    public float getFloat() { return (float) value; }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }

    public double getFraction() {
        return max == min ? 0 : (value - min) / (max - min);
    }

    public void set(double v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0) {
            v = Math.round((v - min) / step) * step + min;
        }
        value = Math.max(min, Math.min(max, v));
    }

    public void setFraction(double fraction) {
        set(min + Math.max(0, Math.min(1, fraction)) * (max - min));
    }

    public String format() {
        if (step >= 1) return Integer.toString(getInt());
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    @Override
    public JsonElement serialize() { return new JsonPrimitive(value); }

    @Override
    public void deserialize(JsonElement element) { set(element.getAsDouble()); }
}
