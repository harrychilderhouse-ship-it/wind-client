package dev.wind;

import dev.wind.command.CommandHandler;
import dev.wind.config.ConfigManager;
import dev.wind.event.EventBus;
import dev.wind.event.Render2DEvent;
import dev.wind.event.TickEvent;
import dev.wind.gui.ClickGuiScreen;
import dev.wind.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class WindClient implements ClientModInitializer {
    public static final String NAME = "Wind";
    public static final String MOD_ID = "wind";

    public static final EventBus EVENTS = new EventBus();
    public static ModuleManager modules;
    public static ConfigManager config;

    private static KeyBinding guiKey;
    private static Screen pendingScreen;

    /** Opens a screen at the start of the next tick (chat closes itself after a command runs). */
    public static void openScreenNextTick(Screen screen) {
        pendingScreen = screen;
    }

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        config = new ConfigManager();
        config.load("default");

        // Since 1.21.9 keybind categories are objects and may only be created once.
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.wind.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingScreen != null) {
                client.setScreen(pendingScreen);
                pendingScreen = null;
            }
            while (guiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            modules.pollKeys(client);
            EVENTS.post(new TickEvent());
        });

        // HudRenderCallback is deprecated; HudElementRegistry is the replacement.
        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), (context, tickCounter) -> {
            if (!MinecraftClient.getInstance().options.hudHidden) {
                EVENTS.post(new Render2DEvent(context));
            }
        });

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> !CommandHandler.handle(message));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save("default"));
    }
}
