package dev.wind.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import org.lwjgl.glfw.GLFW;

public class KeybindSetting extends Setting<Integer> {
    private int key;

    public KeybindSetting(String name, int defaultKey) {
        super(name);
        this.key = defaultKey;
    }

    @Override public Integer get() { return key; }
    public int getKey() { return key; }
    public void set(int key) { this.key = key; }
    public boolean isBound() { return key != GLFW.GLFW_KEY_UNKNOWN; }

    @Override
    public JsonElement serialize() { return new JsonPrimitive(key); }

    @Override
    public void deserialize(JsonElement element) { key = element.getAsInt(); }
}
