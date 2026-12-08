package dev.wind.module;

import dev.wind.gui.HudEditorScreen;
import dev.wind.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;

/** A module that draws a movable element on the HUD. Position is edited in the HudEditor. */
public abstract class HudModule extends Module {
    private final NumberSetting posX = add(new NumberSetting("X", -1, -1, 8192, 1));
    private final NumberSetting posY = add(new NumberSetting("Y", 4, 0, 8192, 1));

    protected HudModule(String name, String description) {
        super(name, description, Category.CLIENT);
        posX.hide();
        posY.hide();
    }

    public abstract int getWidth();

    public abstract int getHeight();

    protected abstract void renderHud(DrawContext context);

    /** Default X used until the element has been dragged. */
    protected int defaultX() { return 4; }

    public int getX() {
        int x = posX.getInt();
        return x < 0 ? defaultX() : x;
    }

    public int getY() { return posY.getInt(); }

    public void setPosition(int x, int y) {
        posX.set(x);
        posY.set(y);
    }

    @Override
    public final void onRender2D(DrawContext context) {
        renderHud(context);
    }

    protected boolean inEditor() {
        return mc.currentScreen instanceof HudEditorScreen;
    }
}
