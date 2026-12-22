package com.dysh.ironandwyrm.client;

import com.dysh.ironandwyrm.network.packet.FireWeaponPacket;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import com.dysh.ironandwyrm.weapon.FireMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class FirearmInputHandler {
    private static boolean wasAttackDown = false;

    private FirearmInputHandler() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            FirearmClientState.tick();
            if (client.player == null || client.currentScreen != null) {
                FirearmClientState.isAiming = false;
                wasAttackDown = false;
                return;
            }

            ItemStack main = client.player.getMainHandStack();
            if (!(main.getItem() instanceof AbstractFirearmItem firearm)) {
                FirearmClientState.isAiming = false;
                FirearmClientState.burstShotsRemaining = 0;
                wasAttackDown = client.options.attackKey.isPressed();
                return;
            }

            FirearmClientState.isAiming = client.options.useKey.isPressed();
            FireMode mode = AbstractFirearmItem.getFireMode(main, firearm.getProperties());
            boolean attackDown = client.options.attackKey.isPressed();

            // Handle ongoing burst
            if (FirearmClientState.burstShotsRemaining > 0 && FirearmClientState.burstCooldown <= 0) {
                ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                FirearmClientState.burstShotsRemaining--;
                FirearmClientState.burstCooldown = Math.max(2, firearm.getProperties().fireRateTicks());
            }

            if (attackDown) {
                if (mode == FireMode.AUTO) {
                    ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                } else if (!wasAttackDown) {
                    if (mode == FireMode.BURST) {
                        ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                        FirearmClientState.burstShotsRemaining = 2;
                        FirearmClientState.burstCooldown = Math.max(2, firearm.getProperties().fireRateTicks());
                    } else {
                        ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                    }
                }
            }
            wasAttackDown = attackDown;
        });
    }
}
