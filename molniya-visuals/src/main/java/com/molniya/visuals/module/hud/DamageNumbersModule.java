package com.molniya.visuals.module.hud;

import com.molniya.visuals.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Всплывающие числа урона. Считаются по разнице HP между тиками — сервер числа не присылает,
 * поэтому значения приблизительные (абсорбцию и часть эффектов клиент не видит).
 */
public class DamageNumbersModule extends Module {
    private record Popup(Vec3d pos, String text, int color, long born) {}
    private final Map<Integer, Float> lastHp = new HashMap<>();
    private final List<Popup> popups = new ArrayList<>();

    public DamageNumbersModule() { super("Damage Numbers", Category.VISUAL); }

    @Override public void onTick() {
        for (var e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || le == mc.player) continue;
            if (le.squaredDistanceTo(mc.player) > 32 * 32) continue;
            float hp = le.getHealth(), prev = lastHp.getOrDefault(le.getId(), hp);
            float d = hp - prev;
            if (Math.abs(d) >= 0.5f) {
                boolean heal = d > 0;
                // зелёный — лечение, красный — крупный урон (эвристика крита), золотой — обычный
                int color = heal ? 0xFF55FF55 : (d <= -6 ? 0xFFFF5555 : 0xFFFFD700);
                popups.add(new Popup(le.getPos().add(0, le.getHeight() + 0.2, 0),
                        (heal ? "+" : "-") + String.format("%.1f", Math.abs(d)), color, System.currentTimeMillis()));
            }
            lastHp.put(le.getId(), hp);
        }
        popups.removeIf(p -> System.currentTimeMillis() - p.born > 1200);
        if (lastHp.size() > 512) lastHp.clear(); // защита от разрастания карты
    }

    @Override public void onWorldRender(WorldRenderContext ctx) {
        if (popups.isEmpty() || ctx.consumers() == null) return;
        Vec3d cam = ctx.camera().getPos();
        TextRenderer tr = mc.textRenderer;
        for (Popup p : popups) {
            float age = (System.currentTimeMillis() - p.born) / 1200f;       // 0..1
            int alpha = Math.max(4, (int) (255 * (1f - age * age)));          // плавное затухание
            MatrixStack m = ctx.matrixStack();
            m.push();
            m.translate(p.pos.x - cam.x, p.pos.y + age * 0.8 - cam.y, p.pos.z - cam.z);
            m.multiply(ctx.camera().getRotation());                            // billboard
            m.scale(-0.03f, -0.03f, 0.03f);
            int color = (alpha << 24) | (p.color & 0xFFFFFF);
            tr.draw(p.text, -tr.getWidth(p.text) / 2f, 0, color, true, m.peek().getPositionMatrix(),
                    ctx.consumers(), TextRenderer.TextLayerType.NORMAL, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            m.pop();
        }
    }
}
