package com.molniya.visuals;

import com.molniya.visuals.config.ConfigManager;
import com.molniya.visuals.gui.MolniyaScreen;
import com.molniya.visuals.module.ModuleManager;
import com.molniya.visuals.render.HudRenderer;
import com.molniya.visuals.theme.ThemeManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

/** Точка входа клиентского мода. Всё работает только на клиенте, пакеты на сервер не отправляются. */
public class MolniyaVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "molniya-visuals";
    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        ConfigManager.init();          // создаёт config/molniya-visuals/{themes,profiles}
        ThemeManager.init();           // встроенные темы + пользовательские
        ModuleManager.init();          // регистрация модулей и их событий
        ConfigManager.loadModules();   // состояние и позиции из JSON

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.molniya.gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.molniya"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.wasPressed()) mc.setScreen(new MolniyaScreen());
            if (mc.player != null && mc.world != null) ModuleManager.tick();
        });

        // HudRenderCallback актуален для 1.21.4; с 1.21.6+ замените на HudLayerRegistrationCallback
        HudRenderCallback.EVENT.register(HudRenderer::render);

        WorldRenderEvents.LAST.register(ModuleManager::renderWorld);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) ModuleManager.onAttack(entity);
            return ActionResult.PASS; // только наблюдаем, удар не меняем
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> ConfigManager.saveModules());
    }
}
