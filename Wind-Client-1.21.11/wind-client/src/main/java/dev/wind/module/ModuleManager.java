package dev.wind.module;

import dev.wind.WindClient;
import dev.wind.event.KeyEvent;
import dev.wind.event.Render2DEvent;
import dev.wind.event.TickEvent;
import dev.wind.module.modules.ArrayListModule;
import dev.wind.module.modules.FastPlaceModule;
import dev.wind.module.modules.FullbrightModule;
import dev.wind.module.modules.SprintModule;
import dev.wind.module.modules.TargetCardModule;
import dev.wind.module.modules.ThemeModule;
import dev.wind.module.modules.WatermarkModule;
import dev.wind.module.modules.ZoomModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Register new modules here.
        modules.add(new FullbrightModule());
        modules.add(new ZoomModule());
        modules.add(new FastPlaceModule());
        modules.add(new SprintModule());
        modules.add(new WatermarkModule());
        modules.add(new ArrayListModule());
        modules.add(new TargetCardModule());
        modules.add(new ThemeModule());

        WindClient.EVENTS.subscribe(TickEvent.class, e -> tick());
        WindClient.EVENTS.subscribe(Render2DEvent.class, e -> renderHud(e.context()));
    }

    public List<Module> all() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> inCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCategory() == category) result.add(m);
        }
        return result;
    }

    public List<HudModule> hudModules() {
        List<HudModule> result = new ArrayList<>();
        for (Module m : modules) {
            if (m instanceof HudModule h) result.add(h);
        }
        return result;
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) {
            if (type.isInstance(m)) return type.cast(m);
        }
        return null;
    }

    private void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }

    private void renderHud(DrawContext context) {
        for (Module m : modules) {
            if (m.isEnabled()) m.onRender2D(context);
        }
    }

    /** Toggles modules whose keybind was just pressed (only while no screen is open). */
    public void pollKeys(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        for (Module m : modules) {
            int key = m.getBind().getKey();
            if (key == GLFW.GLFW_KEY_UNKNOWN || !m.isToggleable()) continue;
            boolean down = client.currentScreen == null
                    && GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
            if (down && !m.keyWasDown) {
                m.toggle();
                WindClient.EVENTS.post(new KeyEvent(key));
            }
            m.keyWasDown = down;
        }
    }
}
