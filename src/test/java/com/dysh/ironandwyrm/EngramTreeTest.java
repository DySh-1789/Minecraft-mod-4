package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.progression.EngramBranch;
import com.dysh.ironandwyrm.progression.EngramDefinition;
import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import com.dysh.ironandwyrm.progression.ProgressManager;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EngramTreeTest {
    @BeforeEach
    void setup() {
        EngramRegistry.registerDefaults();
        ModConfig cfg = new ModConfig();
        cfg.enableEngramLocks = true;
        ModConfig.setForTesting(cfg);
    }

    @Test
    void builtInEngramGraphIsAcyclicAndAllPrerequisitesExist() {
        Map<Identifier, EngramDefinition> graph = EngramRegistry.getAllMap();
        assertFalse(graph.isEmpty(), "Default engram registry should not be empty");
        assertTrue(EngramRegistry.isAcyclic(graph), "Default engram graph must be a valid DAG");

        for (EngramDefinition def : graph.values()) {
            assertTrue(def.tier() >= 1 && def.tier() <= 4, "Tier out of range: " + def.id());
            assertTrue(def.pointCost() > 0, "Point cost must be positive: " + def.id());
            for (Identifier prereqId : def.prerequisites()) {
                EngramDefinition prereq = graph.get(prereqId);
                assertNotNull(prereq, "Missing prerequisite " + prereqId + " for " + def.id());
                assertTrue(prereq.tier() <= def.tier(),
                    "Prerequisite tier should not exceed child tier for " + def.id());
            }
        }
    }

    @Test
    void cycleDetectionCatchesCircularDependencies() {
        Identifier a = new Identifier("iron_and_wyrm", "test_a");
        Identifier b = new Identifier("iron_and_wyrm", "test_b");
        Map<Identifier, EngramDefinition> cyclic = new LinkedHashMap<>();
        cyclic.put(a, new EngramDefinition(a, 1, EngramBranch.INDUSTRY, 1, 1, List.of(b), a));
        cyclic.put(b, new EngramDefinition(b, 1, EngramBranch.INDUSTRY, 1, 1, List.of(a), b));

        assertFalse(EngramRegistry.isAcyclic(cyclic), "Cyclic graph must be rejected");
    }

    @Test
    void xpLevelingAndEngramUnlockProgressionWorks() {
        PlayerProgressData data = PlayerProgressData.createDefault();
        assertEquals(1, data.getTechLevel());
        assertEquals(PlayerProgressData.STARTING_ENGRAM_POINTS, data.getEngramPoints());

        // Cannot unlock flintlock weapons before prerequisites
        EngramDefinition flintlock = EngramRegistry.get(EngramRegistry.FLINTLOCK_WEAPONS).orElseThrow();
        assertEquals(ProgressManager.UnlockResult.LEVEL_TOO_LOW, ProgressManager.evaluateUnlock(data, flintlock));

        // Grant XP to level up to Lv.2 (+4 EP)
        data = data.addXp(100);
        assertEquals(2, data.getTechLevel());
        assertEquals(PlayerProgressData.STARTING_ENGRAM_POINTS + PlayerProgressData.ENGRAM_POINTS_PER_LEVEL, data.getEngramPoints());
        assertEquals(ProgressManager.UnlockResult.MISSING_PREREQUISITE, ProgressManager.evaluateUnlock(data, flintlock));

        // Unlock prerequisites
        EngramDefinition bp = EngramRegistry.get(EngramRegistry.BLACKPOWDER_BASICS).orElseThrow();
        EngramDefinition bench = EngramRegistry.get(EngramRegistry.GUNSMITH_BENCH).orElseThrow();
        assertEquals(ProgressManager.UnlockResult.SUCCESS, ProgressManager.evaluateUnlock(data, bp));
        data = data.withUnlockedEngram(bp.id(), bp.pointCost());
        data = data.withUnlockedEngram(bench.id(), bench.pointCost());

        assertEquals(ProgressManager.UnlockResult.SUCCESS, ProgressManager.evaluateUnlock(data, flintlock));
        data = data.withUnlockedEngram(flintlock.id(), flintlock.pointCost());
        assertTrue(ProgressManager.hasRecipeAccess(data, flintlock.id()));

        // Reset refunds all spent points
        int refund = EngramRegistry.calculateRefundPoints(data.getUnlockedEngrams());
        assertEquals(bp.pointCost() + bench.pointCost() + flintlock.pointCost(), refund);
        PlayerProgressData reset = data.resetEngrams(refund);
        assertTrue(reset.getUnlockedEngrams().isEmpty());
        assertEquals(PlayerProgressData.STARTING_ENGRAM_POINTS + PlayerProgressData.ENGRAM_POINTS_PER_LEVEL, reset.getEngramPoints());
    }

    @Test
    void configCanDisableEngramLocks() {
        PlayerProgressData empty = PlayerProgressData.createDefault();
        assertFalse(ProgressManager.hasRecipeAccess(empty, EngramRegistry.ARCANE_TEK_ARSENAL));

        ModConfig unlockedCfg = new ModConfig();
        unlockedCfg.enableEngramLocks = false;
        ModConfig.setForTesting(unlockedCfg);

        assertTrue(ProgressManager.hasRecipeAccess(empty, EngramRegistry.ARCANE_TEK_ARSENAL));
    }
}
