package dev.wind.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
    @Accessor("itemUseCooldown")
    int wind_getItemUseCooldown();

    @Accessor("itemUseCooldown")
    void wind_setItemUseCooldown(int value);
}
