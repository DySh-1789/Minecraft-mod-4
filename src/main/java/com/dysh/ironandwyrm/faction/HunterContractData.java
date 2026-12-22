package com.dysh.ironandwyrm.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Persistent active bounty/hunter contract assigned by Human Gunsmiths.
 */
public record HunterContractData(
    boolean active,
    String targetId,
    int requiredCount,
    int progressCount,
    int rewardXp,
    int rewardReputation,
    int rewardEmeralds
) {
    public static final Codec<HunterContractData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.BOOL.fieldOf("active").forGetter(HunterContractData::active),
        Codec.STRING.fieldOf("target_id").forGetter(HunterContractData::targetId),
        Codec.INT.fieldOf("required_count").forGetter(HunterContractData::requiredCount),
        Codec.INT.fieldOf("progress_count").forGetter(HunterContractData::progressCount),
        Codec.INT.fieldOf("reward_xp").forGetter(HunterContractData::rewardXp),
        Codec.INT.fieldOf("reward_reputation").forGetter(HunterContractData::rewardReputation),
        Codec.INT.fieldOf("reward_emeralds").forGetter(HunterContractData::rewardEmeralds)
    ).apply(instance, HunterContractData::new));

    public static HunterContractData none() {
        return new HunterContractData(false, "", 0, 0, 0, 0, 0);
    }

    public HunterContractData withIncrementedProgress() {
        if (!active) {
            return this;
        }
        return new HunterContractData(active, targetId, requiredCount, Math.min(requiredCount, progressCount + 1),
            rewardXp, rewardReputation, rewardEmeralds);
    }

    public boolean isComplete() {
        return active && progressCount >= requiredCount;
    }
}
