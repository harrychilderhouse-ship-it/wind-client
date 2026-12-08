package dev.wind.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    private final String name;
    private boolean hidden;
    private BooleanSupplier visibility = () -> true;

    protected Setting(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public abstract T get();

    public abstract JsonElement serialize();

    public abstract void deserialize(JsonElement element);

    /** Keeps the setting out of the ClickGUI (still saved to config). */
    public void hide() { hidden = true; }

    /** Only show this setting in the GUI while the supplier returns true. */
    public void showIf(BooleanSupplier supplier) { visibility = supplier; }

    public boolean isVisible() { return !hidden && visibility.getAsBoolean(); }
}
