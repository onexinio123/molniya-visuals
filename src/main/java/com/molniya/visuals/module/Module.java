package com.molniya.visuals.module;

import com.molniya.visuals.config.ModuleConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;

/** Базовый класс модуля: состояние, события и (опционально) HUD-отрисовка. */
public abstract class Module {
    public enum Category { HUD, VISUAL, UTIL, COSMETIC }

    protected static final MinecraftClient mc = MinecraftClient.getInstance();
    public final String name;
    public final Category category;
    public ModuleConfig cfg = new ModuleConfig();

    protected Module(String name, Category category) {
        this.name = name; this.category = category;
    }

    /** Дефолтные значения настроек; вызывается после загрузки JSON. */
    public void applyDefaults() {}

    public boolean isEnabled() { return cfg.enabled; }
    public void toggle() { cfg.enabled = !cfg.enabled; if (cfg.enabled) onEnable(); else onDisable(); }
    protected double num(String key, double def) { return cfg.numbers.getOrDefault(key, def); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onAttack(Entity target) {}
    public void onWorldRender(WorldRenderContext ctx) {}

    // --- HUD ---
    public boolean isHud() { return false; }
    public int width()  { return 0; }
    public int height() { return 0; }
    public void onHudRender(DrawContext ctx, RenderTickCounter tick, int x, int y) {}
}
