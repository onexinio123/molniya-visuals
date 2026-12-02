package com.molniya.visuals.render;

import com.molniya.visuals.gui.HudEditorScreen;
import com.molniya.visuals.module.Module;
import com.molniya.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class HudRenderer {
    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        // В HUD-редакторе элементы рисует сам экран, чтобы не рисовать дважды
        if (mc.currentScreen instanceof HudEditorScreen) return;

        for (Module m : ModuleManager.all()) {
            if (!m.isHud() || !m.isEnabled()) continue;
            drawElement(ctx, tick, m);
        }
    }

    public static void drawElement(DrawContext ctx, RenderTickCounter tick, Module m) {
        var mat = ctx.getMatrices();
        mat.push();
        mat.translate(m.cfg.x, m.cfg.y, 0);
        mat.scale(m.cfg.scale, m.cfg.scale, 1f);
        m.onHudRender(ctx, tick, 0, 0);   // модуль рисует в локальных координатах (0,0)
        mat.pop();
    }
}
