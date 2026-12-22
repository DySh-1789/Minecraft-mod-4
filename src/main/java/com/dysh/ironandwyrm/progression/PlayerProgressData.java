package com.dysh.ironandwyrm.progression;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class PlayerProgressData {
    public static final int MAX_TECH_LEVEL = 60;
    public static final int ENGRAM_POINTS_PER_LEVEL = 4;
    public static final int STARTING_ENGRAM_POINTS = 6;

    public static final Codec<PlayerProgressData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("tech_level").forGetter(PlayerProgressData::getTechLevel),
        Codec.INT.fieldOf("tech_xp").forGetter(PlayerProgressData::getTechXp),
        Codec.INT.fieldOf("engram_points").forGetter(PlayerProgressData::getEngramPoints),
        Identifier.CODEC.listOf().fieldOf("unlocked_engrams").forGetter(data -> new ArrayList<>(data.unlockedEngrams))
    ).apply(instance, (level, xp, points, engrams) ->
        new PlayerProgressData(level, xp, points, new LinkedHashSet<>(engrams))
    ));

    private final int techLevel;
    private final int techXp;
    private final int engramPoints;
    private final Set<Identifier> unlockedEngrams;

    public PlayerProgressData(int techLevel, int techXp, int engramPoints, Set<Identifier> unlockedEngrams) {
        this.techLevel = Math.max(1, Math.min(MAX_TECH_LEVEL, techLevel));
        this.techXp = Math.max(0, techXp);
        this.engramPoints = Math.max(0, engramPoints);
        this.unlockedEngrams = new LinkedHashSet<>(unlockedEngrams);
    }

    public static PlayerProgressData createDefault() {
        return new PlayerProgressData(1, 0, STARTING_ENGRAM_POINTS, Set.of());
    }

    public static int xpRequiredForNextLevel(int currentLevel) {
        int clamped = Math.max(1, currentLevel);
        return 100 + (clamped - 1) * 75;
    }

    public int getTechLevel() {
        return techLevel;
    }

    public int getTechXp() {
        return techXp;
    }

    public int getXpForNextLevel() {
        return xpRequiredForNextLevel(techLevel);
    }

    public int getEngramPoints() {
        return engramPoints;
    }

    public Set<Identifier> getUnlockedEngrams() {
        return Collections.unmodifiableSet(unlockedEngrams);
    }

    public boolean hasEngram(Identifier engramId) {
        return unlockedEngrams.contains(engramId);
    }

    public PlayerProgressData addXp(int amount) {
        if (amount <= 0 || (this.techLevel >= MAX_TECH_LEVEL && this.techXp == 0)) {
            return this;
        }
        int level = this.techLevel;
        long xp = (long) this.techXp + amount;
        long points = this.engramPoints;

        while (level < MAX_TECH_LEVEL) {
            int needed = xpRequiredForNextLevel(level);
            if (xp >= needed) {
                xp -= needed;
                level++;
                points += ENGRAM_POINTS_PER_LEVEL;
            } else {
                break;
            }
        }
        if (level >= MAX_TECH_LEVEL) {
            xp = 0;
        }
        return new PlayerProgressData(
            level,
            (int) Math.min(Integer.MAX_VALUE, Math.max(0L, xp)),
            (int) Math.min(Integer.MAX_VALUE, Math.max(0L, points)),
            this.unlockedEngrams
        );
    }

    public PlayerProgressData addEngramPoints(int delta) {
        long safe = Math.max(0L, Math.min(Integer.MAX_VALUE, (long) this.engramPoints + delta));
        return new PlayerProgressData(this.techLevel, this.techXp, (int) safe, this.unlockedEngrams);
    }

    public PlayerProgressData withUnlockedEngram(Identifier engramId, int pointCost) {
        if (this.unlockedEngrams.contains(engramId)) {
            return this;
        }
        int safeCost = Math.max(0, pointCost);
        Set<Identifier> updated = new LinkedHashSet<>(this.unlockedEngrams);
        updated.add(engramId);
        return new PlayerProgressData(
            this.techLevel,
            this.techXp,
            Math.max(0, this.engramPoints - safeCost),
            updated
        );
    }

    public PlayerProgressData resetEngrams(int refundPoints) {
        long safe = Math.min(Integer.MAX_VALUE, (long) this.engramPoints + Math.max(0, refundPoints));
        return new PlayerProgressData(this.techLevel, this.techXp, (int) safe, Set.of());
    }
}
