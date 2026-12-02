package com.molniya.visuals.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Заготовка под Custom Crosshair: добавьте
 * {@code @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)},
 * вызовите ci.cancel() и нарисуйте свой прицел через DrawContext.
 */
@Mixin(InGameHud.class)
public class InGameHudMixin {
}
