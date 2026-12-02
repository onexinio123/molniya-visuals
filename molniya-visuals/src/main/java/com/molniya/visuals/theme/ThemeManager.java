package com.molniya.visuals.theme;

import com.molniya.visuals.config.ConfigManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Загружает темы из config/molniya-visuals/themes/*.json и хранит активную. */
public class ThemeManager {
    private static final Map<String, Theme> THEMES = new LinkedHashMap<>();
    private static Theme current = new Theme();

    public static void init() {
        writeBuiltin(new Theme());
        writeBuiltin(Theme.of("Midnight",   "#0B1026", "#7C83FD", "#B8B5FF", "#CC0B1026", "#E8E8FF"));
        writeBuiltin(Theme.of("Cherry",     "#4A0E1B", "#FF5C7A", "#FFC2CE", "#CC4A0E1B", "#FFF0F3"));
        writeBuiltin(Theme.of("Monochrome", "#1A1A1A", "#9E9E9E", "#E0E0E0", "#CC1A1A1A", "#FFFFFF"));
        reload();
    }

    private static void writeBuiltin(Theme t) {
        Path p = ConfigManager.DIR.resolve("themes/" + t.name + ".json");
        if (Files.exists(p)) return; // не затираем правки пользователя
        try { Files.writeString(p, ConfigManager.gson().toJson(t)); } catch (IOException ignored) {}
    }

    /** Перечитывает папку themes/: горячая подгрузка без перезапуска. */
    public static void reload() {
        THEMES.clear();
        try (var s = Files.list(ConfigManager.DIR.resolve("themes"))) {
            s.filter(f -> f.toString().endsWith(".json")).forEach(f -> {
                try {
                    Theme t = ConfigManager.gson().fromJson(Files.readString(f), Theme.class);
                    if (t != null && t.name != null) THEMES.put(t.name, t);
                } catch (Exception ignored) {} // битая тема пропускается
            });
        } catch (IOException ignored) {}
        current = THEMES.getOrDefault("Snowy Blue", new Theme());
    }

    public static Theme current() { return current; }
    public static Collection<Theme> all() { return THEMES.values(); }
    public static void apply(Theme t) { current = t; }
}
