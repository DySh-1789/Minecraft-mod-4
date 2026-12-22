package com.dysh.ironandwyrm.recipe;

import net.minecraft.util.StringIdentifiable;

public enum StationType implements StringIdentifiable {
    GUNSMITH_BENCH("gunsmith_bench", 1, false, 0),
    FABRICATOR("fabricator", 3, true, 1000),
    ARCANE_REPLICATOR("arcane_replicator", 4, true, 1200);

    private final String id;
    private final int maxTier;
    private final boolean usesFuel;
    private final int maxFuel;

    StationType(String id, int maxTier, boolean usesFuel, int maxFuel) {
        this.id = id;
        this.maxTier = maxTier;
        this.usesFuel = usesFuel;
        this.maxFuel = maxFuel;
    }

    public String getId() {
        return id;
    }

    public int getMaxTier() {
        return maxTier;
    }

    public boolean usesFuel() {
        return usesFuel;
    }

    public int getMaxFuel() {
        return maxFuel;
    }

    public String getTranslationKey() {
        return "container.iron_and_wyrm." + id;
    }

    @Override
    public String asString() {
        return id;
    }

    public static StationType fromId(String id) {
        for (StationType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return GUNSMITH_BENCH;
    }
}
