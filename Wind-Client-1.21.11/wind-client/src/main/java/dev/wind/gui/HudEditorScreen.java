package dev.wind.gui;

import dev.wind.WindClient;
import dev.wind.module.HudModule;
import dev.wind.render.Render2DUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Drag HUD elements around. Elements keep rendering underneath; this screen adds outlines and dragging. */
public class HudEditorScreen extends Screen {
    private HudModule dragging;
    private int offsetX;
    private int offsetY;
    private boolean leftWas;

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
        leftWas = isLeftDown();
    }

    private boolean isLeftDown() {
        // Screen.client is not set yet when the constructor runs, so go through the singleton.
        return GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(),
                GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        boolean down = isLeftDown();
        boolean click = down && !leftWas;
        leftWas = down;

        List<HudModule> huds = WindClient.modules.hudModules();

        if (click) {
            for (int i = huds.size() - 1; i >= 0; i--) {
                HudModule m = huds.get(i);
                if (!m.isEnabled()) continue;
                if (mx >= m.getX() && mx < m.getX() + m.getWidth() && my >= m.getY() && my < m.getY() + m.getHeight()) {
                    dragging = m;
                    offsetX = mx - m.getX();
                    offsetY = my - m.getY();
                    break;
                }
            }
        }
        if (!down) dragging = null;
        if (dragging != null) {
            int nx = Math.max(0, Math.min(width - dragging.getWidth(), mx - offsetX));
            int ny = Math.max(0, Math.min(height - dragging.getHeight(), my - offsetY));
            dragging.setPosition(nx, ny);
        }

        Render2DUtil.textCentered(ctx, "HUD Editor - drag elements, Esc to save and close",
                width / 2f, 8, Theme.TEXT);

        for (HudModule m : huds) {
            if (!m.isEnabled()) continue;
            int color = m == dragging ? Theme.accent2() : Theme.accent();
            Render2DUtil.outline(ctx, m.getX() - 2, m.getY() - 2, m.getWidth() + 4, m.getHeight() + 4, color);
            Render2DUtil.text(ctx, m.getName(), m.getX(), m.getY() - 12, Theme.MUTED);
        }
    }

    @Override
    public void close() {
        WindClient.config.save("default");
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
