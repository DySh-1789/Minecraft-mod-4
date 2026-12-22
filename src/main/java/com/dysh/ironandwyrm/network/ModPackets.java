package com.dysh.ironandwyrm.network;

import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.network.packet.CraftStationRecipePacket;
import com.dysh.ironandwyrm.network.packet.ExoDashPacket;
import com.dysh.ironandwyrm.network.packet.FireWeaponPacket;
import com.dysh.ironandwyrm.network.packet.ReloadWeaponPacket;
import com.dysh.ironandwyrm.network.packet.ToggleFireModePacket;
import com.dysh.ironandwyrm.network.packet.UnlockEngramPacket;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.dysh.ironandwyrm.screen.CraftingStationScreenHandler;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Common/server-only packet receiver registration.
 * ZERO client imports so dedicated servers never hit NoClassDefFoundError.
 */
public final class ModPackets {
    private ModPackets() {
    }

    private static boolean canAct(ServerPlayerEntity player) {
        return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator();
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(UnlockEngramPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (canAct(player)) {
                    ProgressManager.tryUnlock(player, packet.engramId());
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(CraftStationRecipePacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (!canAct(player)) {
                    return;
                }
                BlockPos pos = packet.stationPos();
                if (!player.getWorld().isChunkLoaded(pos) || player.squaredDistanceTo(Vec3d.ofCenter(pos)) > 64.0) {
                    return;
                }
                if (!(player.currentScreenHandler instanceof CraftingStationScreenHandler handler)
                    || !handler.getStationPos().equals(pos)
                    || !handler.canUse(player)) {
                    return;
                }
                BlockEntity be = player.getWorld().getBlockEntity(pos);
                if (be instanceof CraftingStationBlockEntity stationBe) {
                    stationBe.tryCraft(player, packet.recipeId());
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(FireWeaponPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (!canAct(player)) {
                    return;
                }
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.tryFire(player, held, packet.aiming());
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(ReloadWeaponPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (!canAct(player)) {
                    return;
                }
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.startReload(player, held);
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(ToggleFireModePacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (!canAct(player)) {
                    return;
                }
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.cycleFireMode(player, held);
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(ExoDashPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (canAct(player)) {
                    ArcaneExoArmorItem.performDash(player);
                }
            })
        );
    }
}
