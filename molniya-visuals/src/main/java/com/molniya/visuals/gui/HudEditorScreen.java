package com.molniya.visuals.gui;

import com.molniya.visuals.config.ConfigManager;
import com.molniya.visuals.module.Module;
import com.molniya.visuals.module.ModuleManager;
import com.molniya.visuals.render.HudRenderer;
import com.molniya.visuals.render.RenderUtils;
import com.molniya.visuals.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Перетаскивание и масштабирование HUD-элементов с привязкой к сетке (Ctrl — без привязки). */
public class HudEditorScreen extends Screen {
    private static final int GRID = 8;
    private final Screen parent;
    private Module dragged;
    private int offX, offY;

    public HudEditorScreen(Screen parent) { super(Text.literal("HUD Editor")); this.parent = parent; }

    @Override public void render(DrawContext c, int mx, int my, float d) {
        for (int x = 0; x < width; x += GRID) c.fill(x, 0, x + 1, height, 0x11B3E5FC);   // сетка
        for (int y = 0; y < height; y += GRID) c.fill(0, y, width, y + 1, 0x11B3E5FC);
        for (Module m : ModuleManager.all()) {
            if (!m.isHud() || !m.isEnabled()) continue;
            HudRenderer.drawElement(c, client.getRenderTickCounter(), m);
            int w = (int) (m.width() * m.cfg.scale), h = (int) (m.height() * m.cfg.scale);
            RenderUtils.border(c, m.cfg.x - 1, m.cfg.y - 1, w + 2, h + 2,
                    m == dragged ? 0xFFFFFFFF : ThemeManager.current().accent());
        }
        c.drawCenteredTextWithShadow(textRenderer, "Drag elements | Scroll = scale | Ctrl = no snap | ESC = save",
                width / 2, 6, 0xFFFFFFFF);
    }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (Module m : ModuleManager.all()) {
            if (!m.isHud() || !m.isEnabled()) continue;
            if (hit(m, mx, my)) { dragged = m; offX = (int) mx - m.cfg.x; offY = (int) my - m.cfg.y; return true; }
        }
        return false;
    }

    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragged == null) return false;
        int nx = (int) mx - offX, ny = (int) my - offY;
        if (!hasControlDown()) { // магнит к сетке
            nx = Math.round(nx / (float) GRID) * GRID;
            ny = Math.round(ny / (float) GRID) * GRID;
        }
        dragged.cfg.x = Math.max(0, Math.min(width - 10, nx));
        dragged.cfg.y = Math.max(0, Math.min(height - 10, ny));
        return true;
    }

    @Override public boolean mouseReleased(double mx, double my, int b) { dragged = null; return true; }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        for (Module m : ModuleManager.all())
            if (m.isHud() && m.isEnabled() && hit(m, mx, my)) {
                m.cfg.scale = Math.max(0.5f, Math.min(3f, m.cfg.scale + (float) Math.signum(v) * 0.1f));
                return true;
            }
        return false;
    }

    private boolean hit(Module m, double mx, double my) {
        return mx >= m.cfg.x && mx <= m.cfg.x + m.width() * m.cfg.scale
            && my >= m.cfg.y && my <= m.cfg.y + m.height() * m.cfg.scale;
    }

    @Override public void close() { ConfigManager.saveModules(); client.setScreen(parent); }
}
