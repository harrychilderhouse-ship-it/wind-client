package dev.wind.command;

import dev.wind.WindClient;
import dev.wind.config.ConfigManager;
import dev.wind.gui.ClickGuiScreen;
import dev.wind.gui.HudEditorScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Client-side chat commands. Anything starting with "." is handled here and never sent to the server.
 *
 *   .help
 *   .config save|load &lt;name&gt;   .config list
 *   .gui     .hud
 */
public final class CommandHandler {
    private CommandHandler() {}

    /** Returns true if the message was a client command (and should not be sent as chat). */
    public static boolean handle(String message) {
        if (!message.startsWith(".")) return false;
        String[] args = message.substring(1).trim().split("\\s+");
        if (args.length == 0 || args[0].isEmpty()) return false;

        switch (args[0].toLowerCase()) {
            case "help" -> {
                reply(".config save <name>  |  .config load <name>  |  .config list");
                reply(".gui  opens the ClickGUI  |  .hud  opens the HUD editor");
            }
            case "gui" -> WindClient.openScreenNextTick(new ClickGuiScreen());
            case "hud" -> WindClient.openScreenNextTick(new HudEditorScreen());
            case "config" -> config(args);
            default -> reply("Unknown command. Try .help", Formatting.RED);
        }
        return true;
    }

    private static void config(String[] args) {
        ConfigManager config = WindClient.config;
        if (args.length >= 2 && args[1].equalsIgnoreCase("list")) {
            List<String> names = config.list();
            reply(names.isEmpty() ? "No saved configs." : "Configs: " + String.join(", ", names));
            return;
        }
        if (args.length < 3) {
            reply("Usage: .config save|load <name>  or  .config list", Formatting.RED);
            return;
        }
        String name = ConfigManager.clean(args[2]);
        if (name.isEmpty()) {
            reply("Config names may only contain letters, numbers, - and _.", Formatting.RED);
            return;
        }
        switch (args[1].toLowerCase()) {
            case "save" -> {
                boolean ok = config.save(name);
                reply(ok ? "Saved config '" + name + "'." : "Could not save config.",
                        ok ? Formatting.GREEN : Formatting.RED);
            }
            case "load" -> {
                boolean ok = config.load(name);
                reply(ok ? "Loaded config '" + name + "'." : "No config named '" + name + "'.",
                        ok ? Formatting.GREEN : Formatting.RED);
            }
            default -> reply("Usage: .config save|load <name>  or  .config list", Formatting.RED);
        }
    }

    private static void reply(String text) {
        reply(text, Formatting.GRAY);
    }

    private static void reply(String text, Formatting color) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        mc.player.sendMessage(Text.literal("[Wind] ").formatted(Formatting.LIGHT_PURPLE)
                .append(Text.literal(text).formatted(color)), false);
    }
}
