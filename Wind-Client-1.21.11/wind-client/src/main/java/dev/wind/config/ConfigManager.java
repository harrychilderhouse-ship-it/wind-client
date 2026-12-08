package dev.wind.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.wind.WindClient;
import dev.wind.module.Module;
import dev.wind.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/** Saves module state, keybinds and settings to config/wind/&lt;name&gt;.json. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("wind");
    }

    public static String clean(String name) {
        return name.replaceAll("[^A-Za-z0-9_-]", "");
    }

    public boolean save(String name) {
        String safe = clean(name);
        if (safe.isEmpty()) return false;
        JsonObject root = new JsonObject();
        for (Module m : WindClient.modules.all()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", m.isEnabled() && m.isPersistent());
            JsonObject settings = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                settings.add(s.getName(), s.serialize());
            }
            settings.add(m.getBind().getName(), m.getBind().serialize());
            entry.add("settings", settings);
            root.add(m.getName(), entry);
        }
        try {
            Files.createDirectories(dir());
            Files.writeString(dir().resolve(safe + ".json"), GSON.toJson(root));
            return true;
        } catch (IOException ex) {
            System.err.println("[Wind] Failed to save config '" + safe + "': " + ex.getMessage());
            return false;
        }
    }

    public boolean load(String name) {
        String safe = clean(name);
        Path path = dir().resolve(safe + ".json");
        if (safe.isEmpty() || !Files.exists(path)) return false;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            for (Module m : WindClient.modules.all()) {
                if (!root.has(m.getName())) continue;
                JsonObject entry = root.getAsJsonObject(m.getName());
                if (entry.has("settings")) {
                    JsonObject settings = entry.getAsJsonObject("settings");
                    for (Setting<?> s : m.getSettings()) {
                        apply(s, settings);
                    }
                    apply(m.getBind(), settings);
                }
                if (entry.has("enabled") && m.isPersistent()) {
                    m.setEnabled(entry.get("enabled").getAsBoolean());
                }
            }
            return true;
        } catch (IOException | RuntimeException ex) {
            System.err.println("[Wind] Failed to load config '" + safe + "': " + ex.getMessage());
            return false;
        }
    }

    private static void apply(Setting<?> setting, JsonObject settings) {
        JsonElement value = settings.get(setting.getName());
        if (value == null) return;
        try {
            setting.deserialize(value);
        } catch (RuntimeException ignored) {
            // A bad value in the file should not break loading the rest.
        }
    }

    public List<String> list() {
        if (!Files.isDirectory(dir())) return Collections.emptyList();
        try (Stream<Path> files = Files.list(dir())) {
            List<String> names = new ArrayList<>();
            files.forEach(p -> {
                String file = p.getFileName().toString();
                if (file.endsWith(".json")) names.add(file.substring(0, file.length() - 5));
            });
            Collections.sort(names);
            return names;
        } catch (IOException ex) {
            return Collections.emptyList();
        }
    }
}
