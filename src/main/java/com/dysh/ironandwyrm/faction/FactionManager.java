package com.dysh.ironandwyrm.faction;

import com.dysh.ironandwyrm.attachment.AttachmentSyncHandler;
import com.dysh.ironandwyrm.attachment.ModAttachments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

@SuppressWarnings("UnstableApiUsage")
public final class FactionManager {
    private FactionManager() {
    }

    public static FactionReputationData getReputationData(PlayerEntity player) {
        return player.getAttachedOrCreate(ModAttachments.FACTION_REPUTATION);
    }

    public static int getReputation(PlayerEntity player, FactionId faction) {
        return getReputationData(player).getReputation(faction);
    }

    public static FactionRank getRank(PlayerEntity player, FactionId faction) {
        return getReputationData(player).getRank(faction);
    }

    public static void addReputation(ServerPlayerEntity player, FactionId faction, int delta) {
        FactionReputationData updated = getReputationData(player).withDelta(faction, delta);
        player.setAttached(ModAttachments.FACTION_REPUTATION, updated);
        AttachmentSyncHandler.syncReputation(player);
    }

    public static void setReputation(ServerPlayerEntity player, FactionId faction, int value) {
        FactionReputationData updated = getReputationData(player).withReputation(faction, value);
        player.setAttached(ModAttachments.FACTION_REPUTATION, updated);
        AttachmentSyncHandler.syncReputation(player);
    }
}
