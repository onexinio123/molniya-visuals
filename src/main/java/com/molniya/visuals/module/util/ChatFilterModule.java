package com.molniya.visuals.module.util;

import com.molniya.visuals.module.Module;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.text.Text;

import java.util.Locale;

/** Блокирует отправку сообщения, если оно содержит слово из списка (локально, до отправки). */
public class ChatFilterModule extends Module {
    private static ChatFilterModule instance;

    public ChatFilterModule() {
        super("Chat Filter", Category.UTIL);
        instance = this;
        ClientSendMessageEvents.ALLOW_CHAT.register(msg -> {
            if (!isEnabled()) return true;
            String low = msg.toLowerCase(Locale.ROOT);
            for (String w : cfg.list) {
                if (!w.isBlank() && low.contains(w.toLowerCase(Locale.ROOT))) {
                    if (mc.player != null)
                        mc.player.sendMessage(Text.literal("❄ Chat Filter: сообщение заблокировано (\"" + w + "\")"), false);
                    return false;
                }
            }
            return true;
        });
    }

    @Override public void applyDefaults() {
        // Список слов редактируется в modules.json -> "Chat Filter" -> "list"
        if (cfg.list.isEmpty()) cfg.list.add("example_bad_word");
    }
}
