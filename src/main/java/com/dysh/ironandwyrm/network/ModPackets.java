package com.dysh.ironandwyrm.network;

import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import com.dysh.ironandwyrm.client.ClientPlayerDataCache;
import com.dysh.ironandwyrm.network.packet.CraftStationRecipePacket;
import com.dysh.ironandwyrm.network.packet.SyncProgressPacket;
import com.dysh.ironandwyrm.network.packet.SyncReputationPacket;
import com.dysh.ironandwyrm.network.packet.UnlockEngramPacket;
import com.dysh.ironandwyrm.progression.ProgressManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.Vec3d;

public final class ModPackets {
    private ModPackets() {
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(UnlockEngramPacket.TYPE, (packet, player, responseSender) -> {
            player.getServer().execute(() -> ProgressManager.tryUnlock(player, packet.engramId()));
        });

        ServerPlayNetworking.registerGlobalReceiver(CraftStationRecipePacket.TYPE, (packet, player, responseSender) -> {
            player.getServer().execute(() -> {
                if (player.squaredDistanceTo(Vec3d.ofCenter(packet.stationPos())) > 64.0) {
                    return;
                }
                BlockEntity be = player.getWorld().getBlockEntity(packet.stationPos());
                if (be instanceof CraftingStationBlockEntity stationBe) {
                    stationBe.tryCraft(player, packet.recipeId());
                }
            });
        });
    }

    @Environment(EnvType.CLIENT)
    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncProgressPacket.TYPE, (packet, player, responseSender) -> {
            ClientPlayerDataCache.setProgress(packet.progress());
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncReputationPacket.TYPE, (packet, player, responseSender) -> {
            ClientPlayerDataCache.setReputation(packet.reputation());
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientPlayerDataCache.reset());
    }
}
