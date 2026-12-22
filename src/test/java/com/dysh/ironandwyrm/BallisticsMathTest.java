package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.weapon.ballistics.BallisticsMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BallisticsMathTest {
    @Test
    void distanceFalloffBehavesSmoothly() {
        assertEquals(1.0, BallisticsMath.computeFalloff(0.0, 30.0, 80.0), 1e-6);
        assertEquals(1.0, BallisticsMath.computeFalloff(30.0, 30.0, 80.0), 1e-6);
        assertEquals(0.35, BallisticsMath.computeFalloff(80.0, 30.0, 80.0), 1e-6);
        assertEquals(0.35, BallisticsMath.computeFalloff(150.0, 30.0, 80.0), 1e-6);

        double mid = BallisticsMath.computeFalloff(55.0, 30.0, 80.0);
        assertEquals(0.675, mid, 1e-6);
    }

    @Test
    void armorPenetrationBeatsHeavyDragonScale() {
        float lowPen = BallisticsMath.computeEffectiveDamage(20.0f, 15.0, 40.0, 90.0, 25.0, 0.0f, false, 1.8f, 1.0f);
        float mythrilPen = BallisticsMath.computeEffectiveDamage(20.0f, 15.0, 40.0, 90.0, 25.0, 0.90f, false, 1.8f, 1.25f);

        assertTrue(mythrilPen > lowPen * 2.5f,
            "Mythril AP should drastically outperform unarmored rounds vs thick dragon scale (low=" + lowPen + ", mythril=" + mythrilPen + ")");
    }

    @Test
    void weakSpotMultiplierAppliesOnHeadshotOrDragonHeadPart() {
        float body = BallisticsMath.computeEffectiveDamage(40.0f, 20.0, 80.0, 150.0, 10.0, 0.5f, false, 2.0f, 1.0f);
        float head = BallisticsMath.computeEffectiveDamage(40.0f, 20.0, 80.0, 150.0, 10.0, 0.5f, true, 2.0f, 1.0f);
        assertEquals(body * 2.0f, head, 1e-4);
    }

    @Test
    void rayAabbIntersectionHitsAndMissesAccurately() {
        // Direct hit along +Z axis onto a dragon head box at z=[10, 12]
        double hit = BallisticsMath.intersectRayAabb(0, 1, 0, 0, 0, 1, 50, -1, 0, 10, 1, 2, 12);
        assertEquals(10.0, hit, 1e-6);

        // Out of range
        double tooFar = BallisticsMath.intersectRayAabb(0, 1, 0, 0, 0, 1, 8, -1, 0, 10, 1, 2, 12);
        assertEquals(-1.0, tooFar, 1e-6);

        // Clear miss off to the side
        double miss = BallisticsMath.intersectRayAabb(3, 1, 0, 0, 0, 1, 50, -1, 0, 10, 1, 2, 12);
        assertEquals(-1.0, miss, 1e-6);

        // Ray starting inside box returns 0.0
        double inside = BallisticsMath.intersectRayAabb(0, 1, 11, 0, 0, 1, 50, -1, 0, 10, 1, 2, 12);
        assertEquals(0.0, inside, 1e-6);
    }

    @Test
    void spreadProducesNormalizedDirectionVectors() {
        double[] same = BallisticsMath.applySpread(0, 0, 1, 0.0f, 1.0, -1.0);
        assertEquals(1.0, same[2], 1e-6);

        double[] tilted = BallisticsMath.applySpread(0, 0, 1, 5.0f, 0.8, -0.5);
        double len = Math.sqrt(tilted[0] * tilted[0] + tilted[1] * tilted[1] + tilted[2] * tilted[2]);
        assertEquals(1.0, len, 1e-6);
        assertTrue(tilted[2] < 1.0 && tilted[2] > 0.98);
    }
}
