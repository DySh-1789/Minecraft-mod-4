package com.dysh.ironandwyrm.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class FactionReputationData {
    public static final int MIN_REPUTATION = -1000;
    public static final int MAX_REPUTATION = 1000;

    public static final Codec<FactionReputationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.unboundedMap(FactionId.CODEC, Codec.INT)
            .fieldOf("standings")
            .forGetter(data -> new HashMap<>(data.standings))
    ).apply(instance, FactionReputationData::fromMap));

    private final EnumMap<FactionId, Integer> standings;

    private FactionReputationData(EnumMap<FactionId, Integer> standings) {
        this.standings = standings;
    }

    public static FactionReputationData createDefault() {
        EnumMap<FactionId, Integer> map = new EnumMap<>(FactionId.class);
        for (FactionId faction : FactionId.values()) {
            map.put(faction, clamp(faction.getDefaultReputation()));
        }
        return new FactionReputationData(map);
    }

    public static FactionReputationData fromMap(Map<FactionId, Integer> raw) {
        EnumMap<FactionId, Integer> map = new EnumMap<>(FactionId.class);
        for (FactionId faction : FactionId.values()) {
            Integer val = raw != null ? raw.get(faction) : null;
            map.put(faction, clamp(val != null ? val : faction.getDefaultReputation()));
        }
        return new FactionReputationData(map);
    }

    public static int clamp(int value) {
        return Math.max(MIN_REPUTATION, Math.min(MAX_REPUTATION, value));
    }

    public int getReputation(FactionId faction) {
        if (faction == null) {
            return 0;
        }
        return standings.getOrDefault(faction, faction.getDefaultReputation());
    }

    public FactionRank getRank(FactionId faction) {
        return FactionRank.fromReputation(getReputation(faction));
    }

    public Map<FactionId, Integer> getAllStandings() {
        return Collections.unmodifiableMap(standings);
    }

    public FactionReputationData withReputation(FactionId faction, int newValue) {
        if (faction == null) {
            return this;
        }
        EnumMap<FactionId, Integer> copy = new EnumMap<>(standings);
        copy.put(faction, clamp(newValue));
        return new FactionReputationData(copy);
    }

    public FactionReputationData withDelta(FactionId faction, int delta) {
        if (faction == null) {
            return this;
        }
        long sum = (long) getReputation(faction) + (long) delta;
        int clamped = (int) Math.max(MIN_REPUTATION, Math.min(MAX_REPUTATION, sum));
        return withReputation(faction, clamped);
    }
}
