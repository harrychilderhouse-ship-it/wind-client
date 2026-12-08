package dev.wind.module.modules;

import dev.wind.module.HudModule;
import dev.wind.render.Render2DUtil;
import dev.wind.setting.BooleanSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/** Top-left badge: client name, FPS, ping and coordinates. */
public class WatermarkModule extends HudModule {
    private static final int HEIGHT = 16;
    private static final String BRAND = "WIND";

    private final BooleanSetting showFps = add(new BooleanSetting("FPS", true));
    private final BooleanSetting showPing = add(new BooleanSetting("Ping", true));
    private final BooleanSetting showCoords = add(new BooleanSetting("Coordinates", true));

    private int lastWidth = 120;

    public WatermarkModule() {
        super("Watermark", "Shows the client name, FPS, ping and coordinates.");
        setEnabled(true);
    }

    @Override public int getWidth() { return lastWidth; }
    @Override public int getHeight() { return HEIGHT; }

    private String info() {
        StringBuilder sb = new StringBuilder();
        if (showFps.isOn()) sb.append("  ").append(mc.getCurrentFps()).append(" FPS");
        if (showPing.isOn() && mc.player != null && mc.getNetworkHandler() != null && !mc.isInSingleplayer()) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) sb.append("  ").append(entry.getLatency()).append(" ms");
        }
        if (showCoords.isOn() && mc.player != null) {
            sb.append("  ").append(mc.player.getBlockX()).append(' ')
                    .append(mc.player.getBlockY()).append(' ')
                    .append(mc.player.getBlockZ());
        }
        return sb.toString();
    }

    @Override
    protected void renderHud(DrawContext ctx) {
        String info = info();
        int w = Render2DUtil.textWidth(BRAND) + Render2DUtil.textWidth(info) + 14;
        lastWidth = w;
        int x = getX();
        int y = getY();

        Render2DUtil.shadow(ctx, x, y, w, HEIGHT, 6, 4, 0x70000000);
        Render2DUtil.roundedRect(ctx, x, y, w, HEIGHT, 6, 0xD9121218);
        Render2DUtil.gradientH(ctx, x + 6, y + HEIGHT - 1, w - 12, 1,
                ThemeModule.primary(), ThemeModule.secondary());
        Render2DUtil.text(ctx, BRAND, x + 7, y + 4, ThemeModule.primary());
        Render2DUtil.text(ctx, info, x + 7 + Render2DUtil.textWidth(BRAND), y + 4, 0xFFE8E8F0);
    }
}
