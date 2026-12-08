package dev.wind.module.modules;

import dev.wind.module.Category;
import dev.wind.module.Module;
import dev.wind.setting.BooleanSetting;

/** Holds sprint whenever you walk forward. */
public class SprintModule extends Module {
    private final BooleanSetting hungerCheck = add(new BooleanSetting("Hunger Check", true));

    public SprintModule() {
        super("Sprint", "Automatically sprints while moving forward.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        var player = mc.player;
        if (player == null) return;
        if (hungerCheck.isOn() && player.getHungerManager().getFoodLevel() <= 6) return;
        if (mc.options.forwardKey.isPressed()
                && !player.isSneaking()
                && !player.horizontalCollision) {
            player.setSprinting(true);
        }
    }
}
