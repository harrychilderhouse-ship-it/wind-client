package dev.wind.gui;

import dev.wind.module.modules.ThemeModule;

/** Shared GUI colors. Accent colors come from the Theme module. */
public final class Theme {
    public static final int BG = 0xFF0E0E14;
    public static final int CARD = 0xFF181822;
    public static final int CARD_HOVER = 0xFF1F1F2C;
    public static final int TRACK = 0xFF2A2A38;
    public static final int TEXT = 0xFFE8E8F0;
    public static final int MUTED = 0xFF8A8AA0;
    public static final int BORDER = 0xFF3A3A4A;

    private Theme() {}

    public static int accent() { return ThemeModule.primary(); }

    public static int accent2() { return ThemeModule.secondary(); }
}
