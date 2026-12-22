package com.dysh.ironandwyrm.client;

import com.dysh.ironandwyrm.client.gui.EngramTreeScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class ModKeybinds {
    public static KeyBinding OPEN_ENGRAMS;

    private ModKeybinds() {
    }

    public static void register() {
        OPEN_ENGRAMS = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.iron_and_wyrm.open_engrams",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "category.iron_and_wyrm.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_ENGRAMS.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new EngramTreeScreen());
                }
            }
        });
    }
}
