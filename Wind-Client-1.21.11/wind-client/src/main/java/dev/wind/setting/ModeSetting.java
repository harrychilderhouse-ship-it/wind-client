package dev.wind.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting<String> {
    private final String[] modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name);
        this.modes = modes;
        set(defaultMode);
    }

    @Override public String get() { return modes[index]; }
    public String[] getModes() { return modes; }
    public boolean is(String mode) { return modes[index].equalsIgnoreCase(mode); }

    public void set(String mode) {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(mode)) {
                index = i;
                return;
            }
        }
    }

    /** Moves to the next (dir > 0) or previous (dir < 0) mode, wrapping around. */
    public void cycle(int dir) {
        index = Math.floorMod(index + (dir >= 0 ? 1 : -1), modes.length);
    }

    @Override
    public JsonElement serialize() { return new JsonPrimitive(get()); }

    @Override
    public void deserialize(JsonElement element) { set(element.getAsString()); }
}
