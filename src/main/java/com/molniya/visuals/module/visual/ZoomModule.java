package com.molniya.visuals.module.visual;

import com.molniya.visuals.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Плавный зум по удержанию клавиши (по умолчанию C). Меняет только локальное поле зрения. */
public class ZoomModule extends Module {
    private static final KeyBinding KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.molniya.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.molniya"));

    private static ZoomModule instance;
    private float prev = 1f, cur = 1f;   // множитель FOV на прошлом и текущем тике

    public ZoomModule() { super("Zoom", Category.VISUAL); instance = this; }

    @Override public void applyDefaults() { cfg.numbers.putIfAbsent("factor", 0.25); }

    @Override public void onTick() {
        prev = cur;
        float goal = KEY.isPressed() ? (float) num("factor", 0.25) : 1f;
        cur += (goal - cur) * 0.35f;      // плавное приближение
    }

    /** Множитель FOV для миксина; интерполируется между тиками. */
    public static float factor(float tickDelta) {
        if (instance == null || !instance.isEnabled()) return 1f;
        return instance.prev + (instance.cur - instance.prev) * tickDelta;
    }
}
