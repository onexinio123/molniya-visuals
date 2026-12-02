package com.molniya.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.molniya.visuals.module.Module;
import com.molniya.visuals.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Загрузка и сохранение JSON в config/molniya-visuals/. */
public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Path DIR;

    public static void init() {
        DIR = FabricLoader.getInstance().getConfigDir().resolve("molniya-visuals");
        try {
            Files.createDirectories(DIR.resolve("themes"));
            Files.createDirectories(DIR.resolve("profiles"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void loadModules() { loadFrom(DIR.resolve("modules.json")); }
    public static void saveModules() { saveTo(DIR.resolve("modules.json")); }

    /** Профили (PvP / Build / AFK): тот же формат, отдельный файл. */
    public static void saveProfile(String name) { saveTo(DIR.resolve("profiles/" + name + ".json")); }
    public static void loadProfile(String name) { loadFrom(DIR.resolve("profiles/" + name + ".json")); }

    private static void saveTo(Path file) {
        Map<String, ModuleConfig> map = new LinkedHashMap<>();
        for (Module m : ModuleManager.all()) map.put(m.name, m.cfg);
        try { Files.writeString(file, GSON.toJson(map)); }
        catch (IOException e) { e.printStackTrace(); }
    }

    private static void loadFrom(Path file) {
        if (!Files.exists(file)) return;
        try {
            Map<String, ModuleConfig> map = GSON.fromJson(Files.readString(file),
                    new TypeToken<Map<String, ModuleConfig>>() {}.getType());
            if (map == null) return;
            for (Module m : ModuleManager.all()) {
                ModuleConfig c = map.get(m.name);
                if (c != null) { m.cfg = c; m.applyDefaults(); }
            }
        } catch (Exception e) { e.printStackTrace(); } // битый JSON не должен ронять игру
    }

    public static Gson gson() { return GSON; }
}
