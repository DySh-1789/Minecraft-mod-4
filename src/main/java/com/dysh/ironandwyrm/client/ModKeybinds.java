package com.dysh.ironandwyrm.client;

import com.dysh.ironandwyrm.client.gui.EngramTreeScreen;
import com.dysh.ironandwyrm.network.packet.ExoDashPacket;
import com.dysh.ironandwyrm.network.packet.ReloadWeaponPacket;
import com.dysh.ironandwyrm.network.packet.ToggleFireModePacket;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class ModKeybinds {
    public static KeyBinding OPEN_ENGRAMS;
    public static KeyBinding RELOAD_WEAPON;
    public static KeyBinding TOGGLE_FIRE_MODE;
    public static KeyBinding EXO_DASH;

    private ModKeybinds() {
    }

    public static void register() {
        OPEN_ENGRAMS = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.iron_and_wyrm.open_engrams", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.iron_and_wyrm.main"
        ));
        RELOAD_WEAPON = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.iron_and_wyrm.reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.iron_and_wyrm.main"
        ));
        TOGGLE_FIRE_MODE = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.iron_and_wyrm.fire_mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.iron_and_wyrm.main"
        ));
        EXO_DASH = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.iron_and_wyrm.exo_dash", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.iron_and_wyrm.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) {
                while (OPEN_ENGRAMS.wasPressed()) {}
                while (RELOAD_WEAPON.wasPressed()) {}
                while (TOGGLE_FIRE_MODE.wasPressed()) {}
                while (EXO_DASH.wasPressed()) {}
                return;
            }
            while (OPEN_ENGRAMS.wasPressed()) {
                client.setScreen(new EngramTreeScreen());
            }
            while (RELOAD_WEAPON.wasPressed()) {
                if (client.player.getMainHandStack().getItem() instanceof AbstractFirearmItem) {
                    ClientPlayNetworking.send(new ReloadWeaponPacket());
                }
            }
            while (TOGGLE_FIRE_MODE.wasPressed()) {
                if (client.player.getMainHandStack().getItem() instanceof AbstractFirearmItem) {
                    ClientPlayNetworking.send(new ToggleFireModePacket());
                }
            }
            while (EXO_DASH.wasPressed()) {
                ClientPlayNetworking.send(new ExoDashPacket());
            }
        });
    }
}
