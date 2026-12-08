package dev.wind.module.modules;

import dev.wind.mixin.MinecraftClientAccessor;
import dev.wind.module.Category;
import dev.wind.module.Module;
import dev.wind.setting.ModeSetting;
import dev.wind.setting.NumberSetting;
import net.minecraft.item.BlockItem;

/** Shortens the delay between item uses / block placements. */
public class FastPlaceModule extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", 1, 0, 4, 1));
    private final ModeSetting items = add(new ModeSetting("Items", "Blocks Only", "Blocks Only", "All Items"));

    public FastPlaceModule() {
        super("FastPlace", "Reduces the use-item cooldown.", Category.PLAYER);
    }

    @Override
    public String getSuffix() {
        return delay.getInt() + "t";
    }

    @Override
    public void onTick() {
        var player = mc.player;
        if (player == null) return;
        if (items.is("Blocks Only") && !(player.getMainHandStack().getItem() instanceof BlockItem)) return;

        MinecraftClientAccessor accessor = (MinecraftClientAccessor) mc;
        if (accessor.wind_getItemUseCooldown() > delay.getInt()) {
            accessor.wind_setItemUseCooldown(delay.getInt());
        }
    }
}
