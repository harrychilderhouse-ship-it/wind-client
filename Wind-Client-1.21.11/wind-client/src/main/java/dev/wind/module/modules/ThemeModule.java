package dev.wind.module.modules;

import dev.wind.module.Category;
import dev.wind.module.Module;
import dev.wind.setting.ColorSetting;

/** Settings-only module holding the accent colors used by the GUI and HUD. */
public class ThemeModule extends Module {
    private static ThemeModule instance;

    private final ColorSetting primary = add(new ColorSetting("Primary", 0x6C5CE7));
    private final ColorSetting secondary = add(new ColorSetting("Secondary", 0x00CEC9));

    public ThemeModule() {
        super("Theme", "Accent colors for the GUI and HUD.", Category.CLIENT);
        instance = this;
    }

    @Override public boolean isToggleable() { return false; }

    public static int primary() {
        return instance == null ? 0xFF6C5CE7 : instance.primary.getRgb();
    }

    public static int secondary() {
        return instance == null ? 0xFF00CEC9 : instance.secondary.getRgb();
    }
}
