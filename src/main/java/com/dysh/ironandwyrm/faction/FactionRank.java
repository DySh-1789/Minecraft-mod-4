package com.dysh.ironandwyrm.faction;

public enum FactionRank {
    HOSTILE("hostile", 0xFFCC4444),
    NEUTRAL("neutral", 0xFFD9C27E),
    ALLY("ally", 0xFF55CC77),
    HERO("hero", 0xFF55C8FF);

    private final String id;
    private final int color;

    FactionRank(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public int getColor() {
        return color;
    }

    public String getTranslationKey() {
        return "faction_rank.iron_and_wyrm." + id;
    }

    public static FactionRank fromReputation(int reputation) {
        if (reputation < -200) {
            return HOSTILE;
        }
        if (reputation < 200) {
            return NEUTRAL;
        }
        if (reputation < 600) {
            return ALLY;
        }
        return HERO;
    }
}
