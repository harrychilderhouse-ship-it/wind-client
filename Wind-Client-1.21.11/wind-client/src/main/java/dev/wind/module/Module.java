package dev.wind.module;

import dev.wind.setting.KeybindSetting;
import dev.wind.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Base class for every feature. Override the hooks you need. */
public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private final KeybindSetting bind = new KeybindSetting("Bind", GLFW.GLFW_KEY_UNKNOWN);
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    boolean keyWasDown;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public KeybindSetting getBind() { return bind; }
    public List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }
    public boolean isEnabled() { return enabled; }

    /** Short tag shown next to the name in the ArrayList (for example the active mode). */
    public String getSuffix() { return null; }

    /** Whether the on/off state is remembered between launches. */
    public boolean isPersistent() { return true; }

    /** False for settings-only modules such as Theme. */
    public boolean isToggleable() { return true; }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    protected void onEnable() {}

    protected void onDisable() {}

    /** Every client tick while enabled and in a world. */
    public void onTick() {}

    /** Every HUD frame while enabled. */
    public void onRender2D(DrawContext context) {}
}
