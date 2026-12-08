package dev.wind.module.modules;

import dev.wind.module.Category;
import dev.wind.module.Module;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side night vision with no particles and no HUD icon. */
public class FullbrightModule extends Module {
    public FullbrightModule() {
        super("Fullbright", "Makes everything fully bright.", Category.RENDER);
    }

    @Override
    public void onTick() {
        var player = mc.player;
        if (player == null) return;
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
        // Refresh before vanilla's fade-out flicker (last 200 ticks).
        if (current == null || current.getDuration() < 240) {
            player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, 420, 0, false, false, false));
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
