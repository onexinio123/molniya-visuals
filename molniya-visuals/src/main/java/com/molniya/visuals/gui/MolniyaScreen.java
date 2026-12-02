package com.molniya.visuals.gui;

import com.molniya.visuals.config.ConfigManager;
import com.molniya.visuals.module.Module;
import com.molniya.visuals.module.ModuleManager;
import com.molniya.visuals.render.RenderUtils;
import com.molniya.visuals.theme.Theme;
import com.molniya.visuals.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/** Главный экран на ванильном Screen (LibGui не используется): вкладки Modules / HUD Editor / Themes / Configs. */
public class MolniyaScreen extends Screen {
    private enum Tab { MODULES, HUD_EDITOR, THEMES, CONFIGS }
    private Tab tab = Tab.MODULES;
    private int scroll = 0;
    private static final int W = 360, H = 220;

    public MolniyaScreen() { super(Text.literal("Molniya Visuals")); }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        Theme t = ThemeManager.current();
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        c.fill(0, 0, width, height, 0x88000000);
        RenderUtils.panel(c, x0, y0, W, H, t);
        c.drawText(textRenderer, "❄ Molniya Visuals", x0 + 8, y0 + 6, t.accent(), true);

        // Вкладки
        int tx = x0 + 120;
        for (Tab tb : Tab.values()) {
            String label = tb.name().replace('_', ' ');
            int w = textRenderer.getWidth(label) + 10;
            boolean hover = mx >= tx && mx < tx + w && my >= y0 + 3 && my < y0 + 17;
            if (tb == tab || hover) c.fill(tx, y0 + 3, tx + w, y0 + 17, (t.secondary() & 0xFFFFFF) | 0x55000000);
            c.drawText(textRenderer, label, tx + 5, y0 + 6, t.text(), true);
            tx += w + 2;
        }

        switch (tab) {
            case MODULES -> renderModules(c, t, x0, y0, mx, my);
            case THEMES  -> renderThemes(c, t, x0, y0);
            case CONFIGS -> {
                c.drawText(textRenderer, "Click: save profile \"pvp\"", x0 + 10, y0 + 30, t.text(), true);
                c.drawText(textRenderer, "Shift+Click: load profile \"pvp\"", x0 + 10, y0 + 44, t.text(), true);
            }
            case HUD_EDITOR -> c.drawText(textRenderer, "Click the tab to open the HUD editor", x0 + 10, y0 + 30, t.text(), true);
        }
    }

    private void renderModules(DrawContext c, Theme t, int x0, int y0, int mx, int my) {
        List<Module> ms = ModuleManager.all();
        for (int i = 0; i < ms.size(); i++) {
            int y = y0 + 26 + (i - scroll) * 18;
            if (y < y0 + 24 || y > y0 + H - 18) continue;
            Module m = ms.get(i);
            boolean hover = mx >= x0 + 8 && mx < x0 + W - 8 && my >= y && my < y + 16;
            c.fill(x0 + 8, y, x0 + W - 8, y + 16, hover ? 0x44B3E5FF : 0x22000000);
            c.drawText(textRenderer, m.name, x0 + 14, y + 4, t.text(), true);
            c.drawText(textRenderer, m.isEnabled() ? "ON" : "OFF", x0 + W - 40, y + 4,
                    m.isEnabled() ? t.secondary() : 0xFF888888, true);
        }
    }

    private void renderThemes(DrawContext c, Theme t, int x0, int y0) {
        int i = 0;
        for (Theme th : ThemeManager.all()) {
            int y = y0 + 26 + i++ * 20;
            c.fill(x0 + 8, y, x0 + 28, y + 16, th.primary());            // превью палитры
            c.fill(x0 + 28, y, x0 + 48, y + 16, th.secondary());
            c.drawText(textRenderer, th.name + (th == t ? "  (active)" : ""), x0 + 54, y + 4, t.text(), true);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        if (my >= y0 + 3 && my < y0 + 17) {   // клик по вкладкам
            int tx = x0 + 120;
            for (Tab tb : Tab.values()) {
                int w = textRenderer.getWidth(tb.name().replace('_', ' ')) + 10;
                if (mx >= tx && mx < tx + w) {
                    tab = tb;
                    if (tb == Tab.HUD_EDITOR) client.setScreen(new HudEditorScreen(this));
                    return true;
                }
                tx += w + 2;
            }
        }
        if (tab == Tab.MODULES) {
            int i = (int) ((my - (y0 + 26)) / 18) + scroll;
            if (my >= y0 + 26 && i >= 0 && i < ModuleManager.all().size()) { ModuleManager.all().get(i).toggle(); return true; }
        } else if (tab == Tab.THEMES) {
            int i = (int) ((my - (y0 + 26)) / 20);
            var list = List.copyOf(ThemeManager.all());
            if (my >= y0 + 26 && i >= 0 && i < list.size()) { ThemeManager.apply(list.get(i)); return true; }
        } else if (tab == Tab.CONFIGS) {
            if (hasShiftDown()) ConfigManager.loadProfile("pvp"); else ConfigManager.saveProfile("pvp");
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, Math.min(Math.max(0, ModuleManager.all().size() - 8), scroll - (int) Math.signum(v)));
        return true;
    }

    @Override public void close() { ConfigManager.saveModules(); super.close(); }
    @Override public boolean shouldPause() { return false; }
}
