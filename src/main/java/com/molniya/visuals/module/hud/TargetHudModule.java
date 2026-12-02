package com.molniya.visuals.module.hud;

import com.molniya.visuals.gui.HudEditorScreen;
import com.molniya.visuals.module.Module;
import com.molniya.visuals.render.RenderUtils;
import com.molniya.visuals.theme.Theme;
import com.molniya.visuals.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class TargetHudModule extends Module {
    private LivingEntity target;
    private long lastHit;
    private float shownHp; // сглаженное значение для плавной анимации

    public TargetHudModule() { super("Target HUD", Category.HUD); }

    @Override public boolean isHud() { return true; }
    @Override public int width()  { return 120; }
    @Override public int height() { return 38; }

    @Override public void onAttack(Entity e) {
        if (e instanceof LivingEntity le) { target = le; lastHit = System.currentTimeMillis(); }
    }

    @Override public void onTick() {
        // Смотрим на живую сущность — показываем её, иначе держим последнюю цель 3 сек
        if (mc.targetedEntity instanceof LivingEntity le) { target = le; lastHit = System.currentTimeMillis(); }
        else if (System.currentTimeMillis() - lastHit > 3000) target = null;
        if (target != null && !target.isAlive()) target = null;
    }

    @Override public void onHudRender(DrawContext c, RenderTickCounter tick, int x, int y) {
        if (target == null) {
            if (mc.currentScreen instanceof HudEditorScreen) drawDummy(c);
            return;
        }
        Theme t = ThemeManager.current();
        RenderUtils.panel(c, x, y, width(), height(), t);

        float hp = target.getHealth(), max = Math.max(1f, target.getMaxHealth());
        shownHp += (hp - shownHp) * 0.15f;             // плавное затухание полоски
        int barW = width() - 8;
        c.fill(x + 4, y + 22, x + 4 + barW, y + 28, 0x66000000);
        c.fill(x + 4, y + 22, x + 4 + (int) (barW * Math.max(0f, Math.min(1f, shownHp / max))), y + 28, t.secondary());

        var tr = mc.textRenderer;
        c.drawText(tr, target.getName().getString(), x + 4, y + 4, t.text(), true);
        c.drawText(tr, String.format("%.1f/%.1f  ♥", hp, max), x + 4, y + 13, t.accent(), true);
        c.drawText(tr, "Armor " + target.getArmor() + "  " + String.format("%.1fm", mc.player.distanceTo(target)),
                x + 4, y + 29, t.text(), true);
    }

    private void drawDummy(DrawContext c) { // заглушка для HUD Editor
        RenderUtils.panel(c, 0, 0, width(), height(), ThemeManager.current());
        c.drawText(mc.textRenderer, "Target HUD", 4, 4, ThemeManager.current().text(), true);
    }
}
