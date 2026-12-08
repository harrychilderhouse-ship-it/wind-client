package dev.wind.gui;

import dev.wind.WindClient;
import dev.wind.module.Category;
import dev.wind.module.Module;
import dev.wind.render.Animation;
import dev.wind.render.ColorUtil;
import dev.wind.render.Render2DUtil;
import dev.wind.setting.BooleanSetting;
import dev.wind.setting.ColorSetting;
import dev.wind.setting.KeybindSetting;
import dev.wind.setting.ModeSetting;
import dev.wind.setting.NumberSetting;
import dev.wind.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immediate-mode ClickGUI: every frame it draws and handles input in one pass.
 * Mouse and key state are polled from GLFW, which keeps it independent of the Screen input
 * signatures that changed in 1.21.9.
 *
 * Left click: toggle module / change setting. Right click on a module: expand its settings.
 * Mouse wheel: scroll a panel.
 */
public class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 120;
    private static final int GAP = 6;
    private static final int HEADER_H = 22;
    private static final int CARD_H = 18;
    private static final int PAD = 4;
    private static final int PICKER_H = 54;

    private final Map<Category, Float> scroll = new EnumMap<>(Category.class);
    private final Map<Category, int[]> panelBounds = new EnumMap<>(Category.class);
    private final Map<Module, Animation> expandAnims = new HashMap<>();
    private final Map<Module, Animation> enableAnims = new HashMap<>();
    private final Map<Setting<?>, Animation> switchAnims = new HashMap<>();
    private final Set<Module> expanded = new HashSet<>();
    private final Set<ColorSetting> pickersOpen = new HashSet<>();
    private final Animation openAnim = new Animation(12f);

    // Input state, refreshed at the start of every frame.
    private boolean leftWas;
    private boolean rightWas;
    private boolean leftClick;
    private boolean rightClick;
    private boolean leftDown;
    private final boolean[] keysDown = new boolean[GLFW.GLFW_KEY_LAST + 1];

    // Active interactions.
    private KeybindSetting listening;
    private NumberSetting dragNumber;
    private int dragNumberX;
    private int dragNumberW;
    private ColorSetting dragColor;
    private int dragColorMode; // 1 = saturation/value square, 2 = hue bar
    private int dragRx;
    private int dragRy;
    private int dragRw;
    private int dragRh;

    private String tooltip;

    public ClickGuiScreen() {
        super(Text.literal("Wind"));
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        leftWas = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        rightWas = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        snapshotKeys();
    }

    // ---------------------------------------------------------------- input

    private void snapshotKeys() {
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            keysDown[k] = GLFW.glfwGetKey(window, k) == GLFW.GLFW_PRESS;
        }
    }

    private void pollMouse() {
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        leftClick = l && !leftWas;
        rightClick = r && !rightWas;
        leftDown = l;
        leftWas = l;
        rightWas = r;
    }

    private void pollKeys() {
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            boolean down = GLFW.glfwGetKey(window, k) == GLFW.GLFW_PRESS;
            if (listening != null && down && !keysDown[k]) {
                if (k == GLFW.GLFW_KEY_ESCAPE) {
                    listening = null;
                } else if (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) {
                    listening.set(GLFW.GLFW_KEY_UNKNOWN);
                    listening = null;
                } else {
                    listening.set(k);
                    listening = null;
                }
            }
            keysDown[k] = down;
        }
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (Map.Entry<Category, int[]> e : panelBounds.entrySet()) {
            int[] b = e.getValue();
            if (hit((int) mouseX, (int) mouseY, b[0], b[1], b[2], b[3])) {
                scroll.merge(e.getKey(), (float) (-verticalAmount * 16.0), Float::sum);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    // ---------------------------------------------------------------- layout

    private float rowHeight(Setting<?> s) {
        if (s instanceof NumberSetting) return 20;
        if (s instanceof ColorSetting c) return pickersOpen.contains(c) ? 16 + PICKER_H : 16;
        return 16;
    }

    private float settingsHeight(Module m) {
        float h = 4;
        for (Setting<?> s : m.getSettings()) {
            if (s.isVisible()) h += rowHeight(s);
        }
        if (m.isToggleable()) h += 16;
        return h;
    }

    // ---------------------------------------------------------------- render

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        pollMouse();
        float open = openAnim.update(1f);
        tooltip = null;

        ctx.fill(0, 0, width, height, ColorUtil.withAlpha(0x000000, (int) (110 * open)));

        Category[] cats = Category.values();
        int totalW = cats.length * PANEL_W + (cats.length - 1) * GAP;
        int startX = Math.max(4, (width - totalW) / 2);
        int top = 24 + Math.round((1f - open) * -24f);
        for (int i = 0; i < cats.length; i++) {
            renderPanel(ctx, cats[i], startX + i * (PANEL_W + GAP), top, mx, my);
        }

        renderFooter(ctx, mx, my);

        if (tooltip != null) {
            int tw = Render2DUtil.textWidth(tooltip);
            int tx = Math.min(mx + 10, width - tw - 10);
            Render2DUtil.roundedRect(ctx, tx - 3, my + 8, tw + 6, 13, 3, 0xF0000000);
            Render2DUtil.text(ctx, tooltip, tx, my + 11, Theme.TEXT);
        }

        pollKeys();

        if (!leftDown) {
            dragNumber = null;
            dragColor = null;
        }
    }

    private void renderPanel(DrawContext ctx, Category cat, int x, int y, int mx, int my) {
        List<Module> mods = WindClient.modules.inCategory(cat);
        int maxViewH = Math.max(40, height - y - HEADER_H - 30);

        float content = PAD;
        for (Module m : mods) {
            content += cardHeight(m) + 3;
        }
        int viewH = Math.min(maxViewH, Math.round(content));
        int panelH = HEADER_H + viewH + 2;
        panelBounds.put(cat, new int[]{x, y, PANEL_W, panelH});

        float maxScroll = Math.max(0f, content - viewH);
        float sc = Math.max(0f, Math.min(maxScroll, scroll.getOrDefault(cat, 0f)));
        scroll.put(cat, sc);

        Render2DUtil.shadow(ctx, x, y, PANEL_W, panelH, 6, 5, 0x80000000);
        Render2DUtil.roundedRect(ctx, x, y, PANEL_W, panelH, 6, Theme.BG);
        Render2DUtil.textCentered(ctx, cat.getLabel().toUpperCase(), x + PANEL_W / 2f, y + 7, Theme.TEXT);
        Render2DUtil.gradientH(ctx, x + 8, y + HEADER_H - 2, PANEL_W - 16, 1, Theme.accent(), Theme.accent2());

        boolean mouseInView = hit(mx, my, x, y + HEADER_H, PANEL_W, viewH);
        Render2DUtil.pushScissor(ctx, x, y + HEADER_H, x + PANEL_W, y + HEADER_H + viewH);
        float cy = y + HEADER_H + PAD - sc;
        for (Module m : mods) {
            cy += renderModule(ctx, m, x + PAD, cy, PANEL_W - 2 * PAD, mx, my, mouseInView) + 3;
        }
        Render2DUtil.popScissor(ctx);
    }

    private float cardHeight(Module m) {
        Animation ex = expandAnims.get(m);
        float t = ex == null ? 0f : ex.get();
        return CARD_H + settingsHeight(m) * t;
    }

    private float renderModule(DrawContext ctx, Module m, float x, float y, float w, int mx, int my, boolean inView) {
        Animation ex = expandAnims.computeIfAbsent(m, k -> new Animation(16f));
        float t = ex.update(expanded.contains(m) ? 1f : 0f);
        float h = CARD_H + settingsHeight(m) * t;
        Animation en = enableAnims.computeIfAbsent(m, k -> new Animation(14f, m.isEnabled() ? 1f : 0f));
        float on = en.update(m.isEnabled() ? 1f : 0f);

        boolean hover = inView && hit(mx, my, x, y, w, CARD_H);
        Render2DUtil.roundedRect(ctx, x, y, w, h, 4, hover ? Theme.CARD_HOVER : Theme.CARD);

        if (m.isToggleable() && on > 0.01f) {
            Render2DUtil.roundedRect(ctx, x, y + 3, 2, CARD_H - 6, 1, ColorUtil.fade(Theme.accent() | 0xFF000000, on));
        }
        int textColor = m.isToggleable() ? ColorUtil.lerp(Theme.MUTED, Theme.TEXT, on) : Theme.TEXT;
        Render2DUtil.text(ctx, m.getName(), x + 8, y + 5, textColor);
        Render2DUtil.textRight(ctx, expanded.contains(m) ? "-" : "+", x + w - 6, y + 5, Theme.MUTED);

        if (hover) {
            tooltip = m.getDescription();
            if (leftClick) {
                if (m.isToggleable()) m.toggle(); else toggleExpanded(m);
            }
            if (rightClick) toggleExpanded(m);
        }

        if (t > 0.01f) {
            Render2DUtil.pushScissor(ctx, x, y + CARD_H, x + w, y + h);
            float cy = y + CARD_H + 2;
            boolean interact = inView && t > 0.95f;
            for (Setting<?> s : m.getSettings()) {
                if (!s.isVisible()) continue;
                cy += renderSetting(ctx, s, x + 6, cy, w - 12, mx, my, interact);
            }
            if (m.isToggleable()) {
                renderKeybind(ctx, m.getBind(), x + 6, cy, w - 12, mx, my, interact);
            }
            Render2DUtil.popScissor(ctx);
        }
        return h;
    }

    private void toggleExpanded(Module m) {
        if (!expanded.remove(m)) expanded.add(m);
    }

    // ---------------------------------------------------------------- settings

    private float renderSetting(DrawContext ctx, Setting<?> s, float x, float y, float w, int mx, int my, boolean interact) {
        if (s instanceof BooleanSetting b) return renderBoolean(ctx, b, x, y, w, mx, my, interact);
        if (s instanceof NumberSetting n) return renderNumber(ctx, n, x, y, w, mx, my, interact);
        if (s instanceof ModeSetting mode) return renderMode(ctx, mode, x, y, w, mx, my, interact);
        if (s instanceof ColorSetting c) return renderColor(ctx, c, x, y, w, mx, my, interact);
        if (s instanceof KeybindSetting k) return renderKeybind(ctx, k, x, y, w, mx, my, interact);
        return 16;
    }

    private float renderBoolean(DrawContext ctx, BooleanSetting b, float x, float y, float w, int mx, int my, boolean interact) {
        Animation a = switchAnims.computeIfAbsent(b, k -> new Animation(18f, b.isOn() ? 1f : 0f));
        float t = a.update(b.isOn() ? 1f : 0f);

        Render2DUtil.text(ctx, b.getName(), x, y + 4, Theme.TEXT);
        float sw = 18;
        float sh = 9;
        float sx = x + w - sw;
        float sy = y + 3.5f;
        Render2DUtil.roundedRect(ctx, sx, sy, sw, sh, 4, ColorUtil.lerp(Theme.TRACK, Theme.accent(), t));
        Render2DUtil.roundedRect(ctx, sx + 1 + (sw - sh) * t, sy + 1, sh - 2, sh - 2, 3, 0xFFFFFFFF);

        if (interact && leftClick && hit(mx, my, x, y, w, 16)) b.toggle();
        return 16;
    }

    private float renderNumber(DrawContext ctx, NumberSetting n, float x, float y, float w, int mx, int my, boolean interact) {
        Render2DUtil.text(ctx, n.getName(), x, y + 2, Theme.TEXT);
        Render2DUtil.textRight(ctx, n.format(), x + w, y + 2, Theme.MUTED);

        float by = y + 13;
        float fill = (float) (w * n.getFraction());
        Render2DUtil.roundedRect(ctx, x, by, w, 3, 1, Theme.TRACK);
        Render2DUtil.roundedRect(ctx, x, by, Math.max(2f, fill), 3, 1, Theme.accent());
        Render2DUtil.roundedRect(ctx, x + fill - 2, by - 1.5f, 4, 6, 2, 0xFFFFFFFF);

        if (interact && leftClick && hit(mx, my, x, y + 8, w, 12)) {
            dragNumber = n;
            dragNumberX = Math.round(x);
            dragNumberW = Math.round(w);
        }
        if (dragNumber == n && leftDown) {
            n.setFraction((mx - dragNumberX) / (double) dragNumberW);
        }
        return 20;
    }

    private float renderMode(DrawContext ctx, ModeSetting m, float x, float y, float w, int mx, int my, boolean interact) {
        Render2DUtil.text(ctx, m.getName(), x, y + 4, Theme.TEXT);
        Render2DUtil.textRight(ctx, m.get(), x + w, y + 4, Theme.accent());
        if (interact && hit(mx, my, x, y, w, 16)) {
            if (leftClick) m.cycle(1);
            if (rightClick) m.cycle(-1);
        }
        return 16;
    }

    private float renderColor(DrawContext ctx, ColorSetting c, float x, float y, float w, int mx, int my, boolean interact) {
        boolean open = pickersOpen.contains(c);
        Render2DUtil.text(ctx, c.getName(), x, y + 4, Theme.TEXT);
        Render2DUtil.roundedRectBordered(ctx, x + w - 18, y + 3, 18, 10, 3, c.getRgb(), Theme.BORDER);

        if (interact && leftClick && hit(mx, my, x, y, w, 16)) {
            if (!pickersOpen.remove(c)) pickersOpen.add(c);
        }
        if (!open) return 16;

        int px = Math.round(x);
        int py = Math.round(y) + 18;
        int pw = Math.round(w);
        int svH = 36;
        int hueY = py + svH + 4;
        int hueH = 8;

        // Saturation (x) / value (y) square for the current hue, drawn as 2px vertical gradients.
        for (int i = 0; i < pw; i += 2) {
            float sat = i / (float) pw;
            int topColor = ColorUtil.hsvToRgb(c.getHue(), sat, 1f);
            ctx.fillGradient(px + i, py, px + Math.min(i + 2, pw), py + svH, topColor, 0xFF000000);
        }
        // Hue bar.
        for (int i = 0; i < pw; i += 2) {
            ctx.fill(px + i, hueY, px + Math.min(i + 2, pw), hueY + hueH, ColorUtil.hsvToRgb(i / (float) pw, 1f, 1f));
        }
        // Markers.
        int mxPos = px + Math.round(c.getSat() * (pw - 1));
        int myPos = py + Math.round((1f - c.getVal()) * (svH - 1));
        Render2DUtil.outline(ctx, mxPos - 2, myPos - 2, 5, 5, 0xFFFFFFFF);
        int hx = px + Math.round(c.getHue() * (pw - 1));
        ctx.fill(hx, hueY - 1, hx + 2, hueY + hueH + 1, 0xFFFFFFFF);

        if (interact && leftClick) {
            if (hit(mx, my, px, py, pw, svH)) {
                dragColor = c; dragColorMode = 1; dragRx = px; dragRy = py; dragRw = pw; dragRh = svH;
            } else if (hit(mx, my, px, hueY, pw, hueH)) {
                dragColor = c; dragColorMode = 2; dragRx = px; dragRy = hueY; dragRw = pw; dragRh = hueH;
            }
        }
        if (dragColor == c && leftDown) {
            float fx = Math.max(0f, Math.min(1f, (mx - dragRx) / (float) dragRw));
            if (dragColorMode == 1) {
                float fy = Math.max(0f, Math.min(1f, (my - dragRy) / (float) dragRh));
                c.setHsv(c.getHue(), fx, 1f - fy);
            } else {
                c.setHsv(fx, c.getSat(), c.getVal());
            }
        }
        return 16 + PICKER_H;
    }

    private float renderKeybind(DrawContext ctx, KeybindSetting k, float x, float y, float w, int mx, int my, boolean interact) {
        boolean isListening = listening == k;
        Render2DUtil.text(ctx, k.getName(), x, y + 4, Theme.TEXT);
        String label = isListening ? "..." : KeyNames.name(k.getKey());
        int lw = Render2DUtil.textWidth(label) + 8;
        Render2DUtil.roundedRect(ctx, x + w - lw, y + 2, lw, 12, 3, isListening ? Theme.accent() : Theme.TRACK);
        Render2DUtil.textCentered(ctx, label, x + w - lw / 2f, y + 4, Theme.TEXT);

        if (interact && leftClick && hit(mx, my, x, y, w, 16)) {
            if (isListening) {
                listening = null;
            } else {
                listening = k;
                snapshotKeys(); // ignore keys that are already held
            }
        }
        return 16;
    }

    // ---------------------------------------------------------------- footer

    private void renderFooter(DrawContext ctx, int mx, int my) {
        int w = 90;
        int h = 16;
        int x = (width - w) / 2;
        int y = height - h - 6;
        boolean hover = hit(mx, my, x, y, w, h);
        Render2DUtil.roundedRect(ctx, x, y, w, h, 5, hover ? Theme.CARD_HOVER : Theme.CARD);
        Render2DUtil.textCentered(ctx, "HUD Editor", width / 2f, y + 4, Theme.TEXT);
        if (hover && leftClick) {
            WindClient.config.save("default");
            MinecraftClient.getInstance().setScreen(new HudEditorScreen());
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
