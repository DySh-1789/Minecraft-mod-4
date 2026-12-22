package com.dysh.ironandwyrm.attachment;

import com.dysh.ironandwyrm.faction.FactionReputationData;
import com.dysh.ironandwyrm.network.packet.SyncProgressPacket;
import com.dysh.ironandwyrm.network.packet.SyncReputationPacket;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

@SuppressWarnings("UnstableApiUsage")
public final class AttachmentSyncHandler {
    private AttachmentSyncHandler() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            server.execute(() -> {
                ServerPlayerEntity player = handler.getPlayer();
                if (player != null && !player.isDisconnected()) {
                    syncAll(player);
                }
            })
        );

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
            syncAll(newPlayer)
        );

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
            syncAll(player)
        );
    }

    public static void syncAll(ServerPlayerEntity player) {
        syncProgress(player);
        syncReputation(player);
    }

    public static void syncProgress(ServerPlayerEntity player) {
        PlayerProgressData progress = player.getAttachedOrCreate(ModAttachments.PLAYER_PROGRESS);
        ServerPlayNetworking.send(player, new SyncProgressPacket(progress));
    }

    public static void syncReputation(ServerPlayerEntity player) {
        FactionReputationData reputation = player.getAttachedOrCreate(ModAttachments.FACTION_REPUTATION);
        ServerPlayNetworking.send(player, new SyncReputationPacket(reputation));
    }
}
