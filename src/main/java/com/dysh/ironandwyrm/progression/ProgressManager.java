package com.dysh.ironandwyrm.progression;

import com.dysh.ironandwyrm.attachment.AttachmentSyncHandler;
import com.dysh.ironandwyrm.attachment.ModAttachments;
import com.dysh.ironandwyrm.config.ModConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public final class ProgressManager {
    private ProgressManager() {
    }

    public static PlayerProgressData getProgress(PlayerEntity player) {
        return player.getAttachedOrCreate(ModAttachments.PLAYER_PROGRESS);
    }

    public static void setProgress(ServerPlayerEntity player, PlayerProgressData data) {
        player.setAttached(ModAttachments.PLAYER_PROGRESS, data);
        AttachmentSyncHandler.syncProgress(player);
    }

    public static void awardXp(ServerPlayerEntity player, int baseAmount) {
        if (baseAmount <= 0) {
            return;
        }
        int scaled = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, Math.round((double) baseAmount * ModConfig.get().techXpMultiplier)));
        if (scaled <= 0) {
            return;
        }
        PlayerProgressData before = getProgress(player);
        if (before.getTechLevel() >= PlayerProgressData.MAX_TECH_LEVEL && before.getTechXp() == 0) {
            return;
        }
        PlayerProgressData after = before.addXp(scaled);
        setProgress(player, after);

        if (after.getTechLevel() > before.getTechLevel()) {
            int gainedLevels = after.getTechLevel() - before.getTechLevel();
            int gainedPoints = gainedLevels * PlayerProgressData.ENGRAM_POINTS_PER_LEVEL;
            player.sendMessage(
                Text.translatable("message.iron_and_wyrm.level_up", after.getTechLevel(), gainedPoints)
                    .formatted(Formatting.GOLD),
                false
            );
            player.getWorld().playSound(
                null,
                player.getBlockPos(),
                SoundEvents.ENTITY_PLAYER_LEVELUP,
                SoundCategory.PLAYERS,
                0.8f,
                1.15f
            );
        }
    }

    public static UnlockResult evaluateUnlock(PlayerProgressData progress, EngramDefinition def) {
        if (progress.hasEngram(def.id())) {
            return UnlockResult.ALREADY_UNLOCKED;
        }
        if (progress.getTechLevel() < def.requiredLevel()) {
            return UnlockResult.LEVEL_TOO_LOW;
        }
        if (progress.getEngramPoints() < def.pointCost()) {
            return UnlockResult.NOT_ENOUGH_POINTS;
        }
        for (Identifier prereq : def.prerequisites()) {
            if (!progress.hasEngram(prereq)) {
                return UnlockResult.MISSING_PREREQUISITE;
            }
        }
        return UnlockResult.SUCCESS;
    }

    public static UnlockResult tryUnlock(ServerPlayerEntity player, Identifier engramId) {
        Optional<EngramDefinition> optional = EngramRegistry.get(engramId);
        if (optional.isEmpty()) {
            return UnlockResult.UNKNOWN_ENGRAM;
        }
        EngramDefinition def = optional.get();
        PlayerProgressData current = getProgress(player);
        UnlockResult result = evaluateUnlock(current, def);
        if (result != UnlockResult.SUCCESS) {
            return result;
        }
        PlayerProgressData updated = current.withUnlockedEngram(def.id(), def.pointCost());
        setProgress(player, updated);
        player.getWorld().playSound(
            null,
            player.getBlockPos(),
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
            SoundCategory.PLAYERS,
            0.6f,
            1.2f
        );
        return UnlockResult.SUCCESS;
    }

    public static boolean hasRecipeAccess(PlayerProgressData progress, Identifier requiredEngram) {
        if (!ModConfig.get().enableEngramLocks || requiredEngram == null) {
            return true;
        }
        return progress.hasEngram(requiredEngram);
    }

    public static boolean hasRecipeAccess(PlayerEntity player, Identifier requiredEngram) {
        return hasRecipeAccess(getProgress(player), requiredEngram);
    }

    public static void resetEngrams(ServerPlayerEntity player) {
        PlayerProgressData current = getProgress(player);
        int refund = EngramRegistry.calculateRefundPoints(current.getUnlockedEngrams());
        setProgress(player, current.resetEngrams(refund));
    }

    public enum UnlockResult {
        SUCCESS,
        UNKNOWN_ENGRAM,
        ALREADY_UNLOCKED,
        LEVEL_TOO_LOW,
        NOT_ENOUGH_POINTS,
        MISSING_PREREQUISITE
    }
}
