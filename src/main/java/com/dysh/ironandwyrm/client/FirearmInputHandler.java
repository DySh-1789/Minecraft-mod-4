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
    private static net.minecraft.item.Item lastMainItem = null;
    private static int lastSelectedSlot = -1;

    private FirearmInputHandler() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            FirearmClientState.tick();
            if (client.player == null || client.currentScreen != null) {
                FirearmClientState.isAiming = false;
                FirearmClientState.burstShotsRemaining = 0;
                FirearmClientState.burstCooldown = 0;
                wasAttackDown = false;
                if (client.player == null) {
                    lastMainItem = null;
                    lastSelectedSlot = -1;
                }
                return;
            }

            int selectedSlot = client.player.getInventory().selectedSlot;
            ItemStack main = client.player.getMainHandStack();
            if (main.getItem() != lastMainItem || selectedSlot != lastSelectedSlot) {
                FirearmClientState.burstShotsRemaining = 0;
                FirearmClientState.burstCooldown = 0;
                lastMainItem = main.getItem();
                lastSelectedSlot = selectedSlot;
            }
            if (!(main.getItem() instanceof AbstractFirearmItem firearm)) {
                FirearmClientState.isAiming = false;
                FirearmClientState.burstShotsRemaining = 0;
                wasAttackDown = client.options.attackKey.isPressed();
                return;
            }

            int reloadTicks = AbstractFirearmItem.getReloadTicks(main);
            FirearmClientState.isAiming = client.options.useKey.isPressed() && reloadTicks <= 0;
            FireMode mode = AbstractFirearmItem.getFireMode(main, firearm.getProperties());
            boolean attackDown = client.options.attackKey.isPressed();

            if (reloadTicks > 0) {
                FirearmClientState.burstShotsRemaining = 0;
                wasAttackDown = attackDown;
                return;
            }

            if (mode != FireMode.BURST) {
                FirearmClientState.burstShotsRemaining = 0;
                FirearmClientState.burstCooldown = 0;
            }

            // Continue ongoing burst without being reset by extra clicks
            if (FirearmClientState.burstShotsRemaining > 0 && FirearmClientState.burstCooldown <= 0) {
                ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                FirearmClientState.burstShotsRemaining--;
                FirearmClientState.burstCooldown = Math.max(2, firearm.getProperties().fireRateTicks());
                FirearmClientState.nextShotCooldown = Math.max(2, firearm.getProperties().fireRateTicks());
            }

            if (attackDown && FirearmClientState.nextShotCooldown <= 0) {
                int fireRate = Math.max(1, firearm.getProperties().fireRateTicks());
                if (mode == FireMode.AUTO) {
                    ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                    FirearmClientState.nextShotCooldown = fireRate;
                } else if (!wasAttackDown && FirearmClientState.burstShotsRemaining == 0) {
                    ClientPlayNetworking.send(new FireWeaponPacket(FirearmClientState.isAiming));
                    FirearmClientState.nextShotCooldown = fireRate;
                    if (mode == FireMode.BURST) {
                        FirearmClientState.burstShotsRemaining = 2;
                        FirearmClientState.burstCooldown = Math.max(2, fireRate);
                    }
                }
            }
            wasAttackDown = attackDown;
        });
    }
}
