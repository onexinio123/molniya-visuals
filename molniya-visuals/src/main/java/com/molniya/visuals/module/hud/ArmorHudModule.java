package com.molniya.visuals.module.hud;

import com.molniya.visuals.module.Module;
import com.molniya.visuals.render.RenderUtils;
import com.molniya.visuals.theme.Theme;
import com.molniya.visuals.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Компактный индикатор брони: иконка + процент прочности. */
public class ArmorHudModule extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    public ArmorHudModule() { super("Armor HUD", Category.HUD); }

    @Override public boolean isHud() { return true; }
    @Override public int width()  { return 52; }
    @Override public int height() { return 4 * 18 + 4; }

    @Override public void onHudRender(DrawContext c, RenderTickCounter tick, int x, int y) {
        if (mc.player == null) return;
        Theme t = ThemeManager.current();
        RenderUtils.panel(c, x, y, width(), height(), t);
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack s = mc.player.getEquippedStack(SLOTS[i]);
            int iy = y + 2 + i * 18;
            if (s.isEmpty()) continue;
            c.drawItem(s, x + 3, iy);
            if (s.isDamageable()) {
                int pct = 100 - (int) (100f * s.getDamage() / s.getMaxDamage());
                int col = pct > 50 ? t.text() : pct > 20 ? 0xFFFFD700 : 0xFFFF5555; // жёлтый/красный при износе
                c.drawText(mc.textRenderer, pct + "%", x + 23, iy + 5, col, true);
            }
        }
    }
}
