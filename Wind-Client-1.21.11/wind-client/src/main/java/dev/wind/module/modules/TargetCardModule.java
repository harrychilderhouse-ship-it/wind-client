package dev.wind.module.modules;

import dev.wind.module.HudModule;
import dev.wind.render.Animation;
import dev.wind.render.ColorUtil;
import dev.wind.render.Render2DUtil;
import dev.wind.setting.BooleanSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

import java.util.Locale;

/** Status card for the entity under your crosshair. */
public class TargetCardModule extends HudModule {
    private static final int WIDTH = 140;

    private final BooleanSetting showArmor = add(new BooleanSetting("Armor", true));
    private final BooleanSetting showDistance = add(new BooleanSetting("Distance", true));

    private final Animation fade = new Animation(14f);
    private final Animation health = new Animation(10f);
    private final Animation absorption = new Animation(10f);
    private LivingEntity last;

    public TargetCardModule() {
        super("TargetCard", "Shows health, armor and distance of the entity you look at.");
    }

    @Override public int getWidth() { return WIDTH; }
    @Override public int getHeight() { return showArmor.isOn() ? 56 : 40; }

    @Override
    protected int defaultX() {
        return mc.getWindow().getScaledWidth() / 2 + 20;
    }

    @Override
    protected void renderHud(DrawContext ctx) {
        LivingEntity target = mc.targetedEntity instanceof LivingEntity le && le.isAlive() ? le : null;
        if (target != null) last = target;
        boolean preview = inEditor();

        float a = fade.update(target != null || preview ? 1f : 0f);
        if (a < 0.02f) return;

        LivingEntity e = last != null && last.isAlive() ? last : null;
        String name = e != null ? e.getName().getString() : "Preview";
        float hp = e != null ? e.getHealth() : 14f;
        float maxHp = e != null ? Math.max(1f, e.getMaxHealth()) : 20f;
        float abs = e != null ? e.getAbsorptionAmount() : 0f;

        float frac = Math.max(0f, Math.min(1f, health.update(hp / maxHp)));
        float absFrac = Math.max(0f, Math.min(1f, absorption.update(abs / maxHp)));

        int x = getX();
        int y = getY();
        int h = getHeight();
        int accent = ThemeModule.primary();

        Render2DUtil.shadow(ctx, x, y, WIDTH, h, 6, 4, ColorUtil.fade(0x70000000, a));
        Render2DUtil.roundedRect(ctx, x, y, WIDTH, h, 6, ColorUtil.fade(0xE60E0E14, a));

        // Icon badge with the first letter of the name.
        Render2DUtil.roundedRect(ctx, x + 6, y + 7, 26, 26, 5, ColorUtil.fade(accent, a * 0.9f));
        Render2DUtil.textCentered(ctx, name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT),
                x + 19, y + 16, ColorUtil.fade(0xFFFFFFFF, a));

        Render2DUtil.text(ctx, name, x + 38, y + 6, ColorUtil.fade(0xFFE8E8F0, a));

        // Animated health bar (green to red) with gold absorption overlay.
        int barX = x + 38;
        int barY = y + 19;
        int barW = WIDTH - 46;
        Render2DUtil.roundedRect(ctx, barX, barY, barW, 5, 2, ColorUtil.fade(0xFF2A2A38, a));
        int healthColor = ColorUtil.lerp(0xFFE74C3C, 0xFF2ECC71, frac);
        Render2DUtil.roundedRect(ctx, barX, barY, Math.max(2f, barW * frac), 5, 2, ColorUtil.fade(healthColor, a));
        if (absFrac > 0.005f) {
            Render2DUtil.roundedRect(ctx, barX, barY, Math.max(2f, barW * absFrac), 5, 2,
                    ColorUtil.fade(0xFFF1C40F, a * 0.9f));
        }

        String hpText = String.format(Locale.ROOT, "%.1f HP", hp + abs);
        Render2DUtil.text(ctx, hpText, barX, y + 27, ColorUtil.fade(0xFF8A8AA0, a));
        if (showDistance.isOn() && mc.player != null) {
            double dist = e != null ? mc.player.distanceTo(e) : 3.2;
            Render2DUtil.textRight(ctx, String.format(Locale.ROOT, "%.1fm", dist), x + WIDTH - 8, y + 27,
                    ColorUtil.fade(0xFF8A8AA0, a));
        }

        // Item icons can't be faded, so only draw them once the card is fully visible.
        if (showArmor.isOn() && e != null && a > 0.9f) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int ix = x + 6;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = e.getEquippedStack(slot);
                if (!stack.isEmpty()) ctx.drawItem(stack, ix, y + 37);
                ix += 18;
            }
        }
    }
}
