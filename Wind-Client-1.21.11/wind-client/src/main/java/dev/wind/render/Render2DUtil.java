package dev.wind.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * 2D drawing helpers built on DrawContext, so they work with the 1.21.6+ render pipeline.
 * Rounded shapes are drawn as scanlines, which stays crisp at integer GUI scales.
 */
public final class Render2DUtil {
    private Render2DUtil() {}

    public static void roundedRect(DrawContext ctx, float x, float y, float w, float h, float radius, int color) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        if (iw <= 0 || ih <= 0) return;
        int r = Math.max(0, Math.min(Math.round(radius), Math.min(iw, ih) / 2));
        if (r == 0) {
            ctx.fill(ix, iy, ix + iw, iy + ih, color);
            return;
        }
        ctx.fill(ix, iy + r, ix + iw, iy + ih - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * (double) r - dy * dy));
            ctx.fill(ix + inset, iy + i, ix + iw - inset, iy + i + 1, color);
            ctx.fill(ix + inset, iy + ih - i - 1, ix + iw - inset, iy + ih - i, color);
        }
    }

    /** Opaque fill with a 1px border. For translucent fills draw the border separately. */
    public static void roundedRectBordered(DrawContext ctx, float x, float y, float w, float h, float radius,
                                           int fill, int border) {
        roundedRect(ctx, x, y, w, h, radius, border);
        roundedRect(ctx, x + 1, y + 1, w - 2, h - 2, Math.max(0, radius - 1), fill);
    }

    /** Soft drop shadow made from stacked, fading rounded rects. */
    public static void shadow(DrawContext ctx, float x, float y, float w, float h, float radius, int spread, int color) {
        int a = color >>> 24;
        float total = spread * (spread + 1) / 2f;
        for (int i = spread; i >= 1; i--) {
            int layerAlpha = Math.max(1, Math.round(a * (spread - i + 1) / total));
            roundedRect(ctx, x - i, y - i, w + 2 * i, h + 2 * i, radius + i, ColorUtil.withAlpha(color, layerAlpha));
        }
    }

    public static void gradientH(DrawContext ctx, float x, float y, float w, float h, int left, int right) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        if (iw <= 0 || ih <= 0) return;
        for (int i = 0; i < iw; i++) {
            float t = iw == 1 ? 0f : i / (float) (iw - 1);
            ctx.fill(ix + i, iy, ix + i + 1, iy + ih, ColorUtil.lerp(left, right, t));
        }
    }

    public static void gradientV(DrawContext ctx, float x, float y, float w, float h, int top, int bottom) {
        ctx.fillGradient(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), top, bottom);
    }

    public static void circle(DrawContext ctx, float cx, float cy, float radius, int color) {
        int r = Math.round(radius);
        int icx = Math.round(cx);
        int icy = Math.round(cy);
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.round(Math.sqrt(Math.max(0, r * (double) r - dy * (double) dy)));
            ctx.fill(icx - half, icy + dy, icx + half, icy + dy + 1, color);
        }
    }

    /** 1px rectangle outline. */
    public static void outline(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    // --- scissor (DrawContext keeps its own stack and intersects nested regions) ---

    public static void pushScissor(DrawContext ctx, float x1, float y1, float x2, float y2) {
        ctx.enableScissor(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2));
    }

    public static void popScissor(DrawContext ctx) {
        ctx.disableScissor();
    }

    // --- text ---

    public static void text(DrawContext ctx, String text, float x, float y, int color) {
        if ((color >>> 24) < 8) return; // vanilla treats near-zero alpha as opaque
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, Math.round(x), Math.round(y), color);
    }

    public static void textRight(DrawContext ctx, String text, float rightX, float y, int color) {
        text(ctx, text, rightX - textWidth(text), y, color);
    }

    public static void textCentered(DrawContext ctx, String text, float centerX, float y, int color) {
        text(ctx, text, centerX - textWidth(text) / 2f, y, color);
    }

    public static int textWidth(String text) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }
}
