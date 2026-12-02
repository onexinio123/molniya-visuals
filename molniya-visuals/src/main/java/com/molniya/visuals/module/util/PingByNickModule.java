package com.molniya.visuals.module.util;

import com.molniya.visuals.module.Module;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.sound.SoundEvents;

import java.util.Locale;

/** Звуковой сигнал, когда в чате упоминают ваш ник. */
public class PingByNickModule extends Module {
    public PingByNickModule() {
        super("Ping by Nick", Category.UTIL);
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!isEnabled() || overlay || mc.player == null) return;
            String nick = mc.player.getName().getString().toLowerCase(Locale.ROOT);
            if (message.getString().toLowerCase(Locale.ROOT).contains(nick))
                mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1f, 1.5f);
        });
    }
}
