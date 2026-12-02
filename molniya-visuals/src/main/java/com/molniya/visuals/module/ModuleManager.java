package com.molniya.visuals.module;

import com.molniya.visuals.module.hud.ArmorHudModule;
import com.molniya.visuals.module.hud.DamageNumbersModule;
import com.molniya.visuals.module.hud.TargetHudModule;
import com.molniya.visuals.module.util.ChatFilterModule;
import com.molniya.visuals.module.util.PingByNickModule;
import com.molniya.visuals.module.visual.HitParticlesModule;
import com.molniya.visuals.module.visual.ZoomModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.List;

/** Хранит модули и раздаёт им события. */
public class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        register(new TargetHudModule());
        register(new ArmorHudModule());
        register(new DamageNumbersModule());
        register(new HitParticlesModule());
        register(new ZoomModule());
        register(new ChatFilterModule());
        register(new PingByNickModule());
        // TODO: Cooldowns, Trajectory, Radar, Crosshair, Pickup Logger...
    }

    private static void register(Module m) { m.applyDefaults(); MODULES.add(m); }
    public static List<Module> all() { return MODULES; }

    public static void tick() { for (Module m : MODULES) if (m.isEnabled()) m.onTick(); }
    public static void onAttack(Entity e) { for (Module m : MODULES) if (m.isEnabled()) m.onAttack(e); }
    public static void renderWorld(WorldRenderContext ctx) {
        for (Module m : MODULES) if (m.isEnabled()) m.onWorldRender(ctx);
    }
}
