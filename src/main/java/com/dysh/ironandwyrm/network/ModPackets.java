package com.dysh.ironandwyrm.network;

import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import com.dysh.ironandwyrm.client.ClientPlayerDataCache;
import com.dysh.ironandwyrm.client.ClientTracerManager;
import com.dysh.ironandwyrm.client.FirearmClientState;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.network.packet.CraftStationRecipePacket;
import com.dysh.ironandwyrm.network.packet.ExoDashPacket;
import com.dysh.ironandwyrm.network.packet.FireWeaponPacket;
import com.dysh.ironandwyrm.network.packet.ReloadWeaponPacket;
import com.dysh.ironandwyrm.network.packet.SyncProgressPacket;
import com.dysh.ironandwyrm.network.packet.SyncReputationPacket;
import com.dysh.ironandwyrm.network.packet.ToggleFireModePacket;
import com.dysh.ironandwyrm.network.packet.TracerEffectPacket;
import com.dysh.ironandwyrm.network.packet.UnlockEngramPacket;
import com.dysh.ironandwyrm.network.packet.WeaponFiredPacket;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

public final class ModPackets {
    private ModPackets() {
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(UnlockEngramPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> ProgressManager.tryUnlock(player, packet.engramId()))
        );

        ServerPlayNetworking.registerGlobalReceiver(CraftStationRecipePacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                if (player.squaredDistanceTo(Vec3d.ofCenter(packet.stationPos())) > 64.0) {
                    return;
                }
                BlockEntity be = player.getWorld().getBlockEntity(packet.stationPos());
                if (be instanceof CraftingStationBlockEntity stationBe) {
                    stationBe.tryCraft(player, packet.recipeId());
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(FireWeaponPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.tryFire(player, held, packet.aiming());
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(ReloadWeaponPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.startReload(player, held);
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(ToggleFireModePacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> {
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.cycleFireMode(player, held);
                }
            })
        );

        ServerPlayNetworking.registerGlobalReceiver(ExoDashPacket.TYPE, (packet, player, responseSender) ->
            player.getServer().execute(() -> ArcaneExoArmorItem.performDash(player))
        );
    }

    @Environment(EnvType.CLIENT)
    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncProgressPacket.TYPE, (packet, player, responseSender) ->
            ClientPlayerDataCache.setProgress(packet.progress())
        );

        ClientPlayNetworking.registerGlobalReceiver(SyncReputationPacket.TYPE, (packet, player, responseSender) ->
            ClientPlayerDataCache.setReputation(packet.reputation())
        );

        ClientPlayNetworking.registerGlobalReceiver(WeaponFiredPacket.TYPE, (packet, player, responseSender) ->
            FirearmClientState.onWeaponFired(packet.recoilPitch(), packet.recoilYaw(), packet.hitEntity(), packet.criticalHit())
        );

        ClientPlayNetworking.registerGlobalReceiver(TracerEffectPacket.TYPE, (packet, player, responseSender) ->
            ClientTracerManager.addTracer(
                packet.startX(), packet.startY(), packet.startZ(),
                packet.endX(), packet.endY(), packet.endZ(),
                packet.colorArgb(), packet.impactBlock()
            )
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientPlayerDataCache.reset();
            FirearmClientState.reset();
            ClientTracerManager.clear();
        });
    }
}
