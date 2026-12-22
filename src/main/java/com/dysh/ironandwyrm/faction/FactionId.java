package com.dysh.ironandwyrm.faction;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum FactionId implements StringIdentifiable {
    HUMANS("humans", 100),
    ELVES("elves", 0),
    ORCS("orcs", -500);

    public static final Codec<FactionId> CODEC = StringIdentifiable.createCodec(FactionId::values);

    private final String id;
    private final int defaultReputation;

    FactionId(String id, int defaultReputation) {
        this.id = id;
        this.defaultReputation = defaultReputation;
    }

    public String getId() {
        return id;
    }

    public int getDefaultReputation() {
        return defaultReputation;
    }

    public String getTranslationKey() {
        return "faction.iron_and_wyrm." + id;
    }

    @Override
    public String asString() {
        return id;
    }

    public static FactionId fromId(String id) {
        for (FactionId value : values()) {
            if (value.id.equalsIgnoreCase(id)) {
                return value;
            }
        }
        return null;
    }
}
