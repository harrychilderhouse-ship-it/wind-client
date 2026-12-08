package dev.wind.module.modules;

import dev.wind.WindClient;
import dev.wind.module.HudModule;
import dev.wind.module.Module;
import dev.wind.render.Animation;
import dev.wind.render.ColorUtil;
import dev.wind.render.Render2DUtil;
import dev.wind.setting.BooleanSetting;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Top-right list of active modules with slide-in / slide-out animation. */
public class ArrayListModule extends HudModule {
    private static final int ROW_H = 12;

    private final BooleanSetting tags = add(new BooleanSetting("Mode Tags", true));
    private final BooleanSetting bar = add(new BooleanSetting("Accent Bar", true));
    private final BooleanSetting background = add(new BooleanSetting("Background", true));

    private final Map<Module, Animation> animations = new HashMap<>();
    private int lastWidth = 80;
    private int lastHeight = ROW_H * 3;

    private record Row(Module module, String name, String tag, int width, float anim) {}

    public ArrayListModule() {
        super("ArrayList", "Lists active modules on screen.");
        setEnabled(true);
    }

    @Override public int getWidth() { return lastWidth; }
    @Override public int getHeight() { return lastHeight; }

    @Override
    protected int defaultX() {
        return mc.getWindow().getScaledWidth() - lastWidth - 4;
    }

    @Override
    protected void renderHud(DrawContext ctx) {
        List<Row> rows = new ArrayList<>();
        for (Module m : WindClient.modules.all()) {
            if (m == this || m instanceof HudModule || !m.isToggleable()) continue;
            Animation a = animations.computeIfAbsent(m, k -> new Animation(12f));
            float t = a.update(m.isEnabled() ? 1f : 0f);
            if (t < 0.01f) continue;
            String tag = tags.isOn() ? m.getSuffix() : null;
            int w = Render2DUtil.textWidth(m.getName()) + (tag == null ? 0 : Render2DUtil.textWidth(tag) + 4);
            rows.add(new Row(m, m.getName(), tag, w, t));
        }
        rows.sort(Comparator.comparingInt(Row::width).reversed());

        int maxW = 0;
        for (Row r : rows) maxW = Math.max(maxW, r.width());
        maxW += 8;

        int right = getX() + Math.max(maxW, lastWidth);
        float y = getY();
        int index = 0;
        for (Row r : rows) {
            float slide = (1f - r.anim()) * (r.width() + 12);
            float rx = right + slide;
            float left = rx - r.width() - 8;
            float h = ROW_H * r.anim();
            int accent = ColorUtil.lerp(ThemeModule.primary(), ThemeModule.secondary(),
                    rows.size() <= 1 ? 0f : index / (float) (rows.size() - 1));

            if (background.isOn()) {
                ctx.fill(Math.round(left), Math.round(y), Math.round(rx), Math.round(y + h), 0x90000000);
            }
            if (bar.isOn()) {
                ctx.fill(Math.round(rx) - 2, Math.round(y), Math.round(rx), Math.round(y + h), accent);
            }
            Render2DUtil.text(ctx, r.name(), left + 3, y + 2, ColorUtil.fade(accent, r.anim()));
            if (r.tag() != null) {
                Render2DUtil.text(ctx, r.tag(), left + 3 + Render2DUtil.textWidth(r.name()) + 4, y + 2,
                        ColorUtil.fade(0xFF8A8AA0, r.anim()));
            }
            y += h;
            index++;
        }

        lastWidth = Math.max(maxW, 60);
        lastHeight = Math.max(ROW_H, Math.round(y - getY()));
    }
}
