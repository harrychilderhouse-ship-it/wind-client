package dev.wind.event;

import net.minecraft.client.gui.DrawContext;

/** Posted every frame while the in-game HUD is drawn. */
public record Render2DEvent(DrawContext context) {}
