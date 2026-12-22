package com.dysh.ironandwyrm.faction;

/**
 * Pure diplomacy, trade discount, and kill-reputation delta rules for the 3 sentient factions.
 */
public final class FactionDiplomacy {
    private FactionDiplomacy() {
    }

    public static boolean areEnemies(FactionId a, FactionId b) {
        if (a == null || b == null || a == b) {
            return false;
        }
        return a == FactionId.ORCS || b == FactionId.ORCS;
    }

    public static boolean isHostileToRank(FactionRank rank) {
        return rank == FactionRank.HOSTILE;
    }

    public static boolean canTradeWithRank(FactionRank rank) {
        return rank != FactionRank.HOSTILE;
    }

    public static float getPriceMultiplier(FactionRank rank) {
        return switch (rank) {
            case HERO -> 0.65f;
            case ALLY -> 0.80f;
            case NEUTRAL -> 1.0f;
            case HOSTILE -> 1.5f;
        };
    }

    public static int getKillDelta(FactionId victimFaction, FactionId affectedFaction, boolean isBoss) {
        if (victimFaction == null || affectedFaction == null) {
            return 0;
        }
        if (victimFaction == FactionId.ORCS) {
            if (affectedFaction == FactionId.ORCS) {
                return isBoss ? -250 : -60;
            }
            return isBoss ? (affectedFaction == FactionId.HUMANS ? 250 : 200) : 40;
        }
        // Victim is Human or Elf
        if (affectedFaction == victimFaction) {
            return -100;
        }
        if (affectedFaction == FactionId.ORCS) {
            return 35;
        }
        return -25;
    }
}
