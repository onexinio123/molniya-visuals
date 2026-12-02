package com.molniya.visuals.render;

import com.molniya.visuals.theme.Theme;
import net.minecraft.client.gui.DrawContext;

public class RenderUtils {
    /** Панель со скруглёнными углами (срезанные пиксели), градиентом и ледяной рамкой. */
    public static void panel(DrawContext c, int x, int y, int w, int h, Theme t) {
        int bg = t.background();
        c.fill(x + 2, y, x + w - 2, y + h, bg);
        c.fill(x, y + 2, x + w, y + h - 2, bg);
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        // едва заметный градиент «от белого к прозрачному» сверху вниз
        c.fillGradient(x + 2, y + 1, x + w - 2, y + h - 1, 0x22FFFFFF, 0x00FFFFFF);
        border(c, x, y, w, h, t.secondary());
        if (t.glow) border(c, x - 1, y - 1, w + 2, h + 2, (t.secondary() & 0x00FFFFFF) | 0x40000000);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + 1, color);
        c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 1, y + h - 2, color);
        c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }
}
