package dev.wind.module.modules;

import dev.wind.module.Category;
import dev.wind.module.Module;
import dev.wind.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/** Narrows your field of view for looking at distant things. Default key: C. */
public class ZoomModule extends Module {
    private final NumberSetting zoomFov = add(new NumberSetting("FOV", 30, 30, 60, 1));
    private int previousFov = 70;

    public ZoomModule() {
        super("Zoom", "Zooms in by lowering your FOV.", Category.RENDER);
        getBind().set(GLFW.GLFW_KEY_C);
    }

    @Override
    public boolean isPersistent() {
        return false; // never start the game zoomed in
    }

    @Override
    protected void onEnable() {
        previousFov = mc.options.getFov().getValue();
        mc.options.getFov().setValue(zoomFov.getInt());
    }

    @Override
    public void onTick() {
        if (mc.options.getFov().getValue() != zoomFov.getInt()) {
            mc.options.getFov().setValue(zoomFov.getInt());
        }
    }

    @Override
    protected void onDisable() {
        mc.options.getFov().setValue(previousFov);
    }
}
