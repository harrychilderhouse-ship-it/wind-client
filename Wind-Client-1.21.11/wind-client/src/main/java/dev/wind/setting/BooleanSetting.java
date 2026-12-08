package dev.wind.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BooleanSetting extends Setting<Boolean> {
    private boolean value;

    public BooleanSetting(String name, boolean defaultValue) {
        super(name);
        this.value = defaultValue;
    }

    @Override public Boolean get() { return value; }
    public boolean isOn() { return value; }
    public void set(boolean value) { this.value = value; }
    public void toggle() { value = !value; }

    @Override
    public JsonElement serialize() { return new JsonPrimitive(value); }

    @Override
    public void deserialize(JsonElement element) { value = element.getAsBoolean(); }
}
