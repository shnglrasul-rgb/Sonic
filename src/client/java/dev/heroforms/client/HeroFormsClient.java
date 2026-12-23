package dev.heroforms.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.heroforms.ActionPayload;
import dev.heroforms.HeroForms;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class HeroFormsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(HeroForms.id("main"));
        KeyMapping[] keys = {
                key("transform", GLFW.GLFW_KEY_R, category),
                key("dash", GLFW.GLFW_KEY_G, category),
                key("jump", GLFW.GLFW_KEY_V, category),
                key("companion", GLFW.GLFW_KEY_H, category),
                key("talk", GLFW.GLFW_KEY_T, category)
        };
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (int i = 0; i < keys.length; i++) {
                while (keys[i].consumeClick()) {
                    if (client.player != null) ClientPlayNetworking.send(new ActionPayload(i));
                }
            }
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.heroforms." + name, InputConstants.Type.KEYSYM, code, category));
    }
}
