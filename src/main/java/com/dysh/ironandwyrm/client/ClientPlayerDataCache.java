package com.dysh.ironandwyrm.client;

import com.dysh.ironandwyrm.faction.FactionReputationData;
import com.dysh.ironandwyrm.progression.PlayerProgressData;

public final class ClientPlayerDataCache {
    private static volatile PlayerProgressData progress = PlayerProgressData.createDefault();
    private static volatile FactionReputationData reputation = FactionReputationData.createDefault();

    private ClientPlayerDataCache() {
    }

    public static PlayerProgressData getProgress() {
        return progress;
    }

    public static void setProgress(PlayerProgressData data) {
        progress = data != null ? data : PlayerProgressData.createDefault();
    }

    public static FactionReputationData getReputation() {
        return reputation;
    }

    public static void setReputation(FactionReputationData data) {
        reputation = data != null ? data : FactionReputationData.createDefault();
    }

    public static void reset() {
        progress = PlayerProgressData.createDefault();
        reputation = FactionReputationData.createDefault();
    }
}
