package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.entity.creature.dragon.DragonPartMath;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonPartType;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonState;
import com.dysh.ironandwyrm.weapon.ballistics.BallisticsMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DragonPartMathTest {
    @Test
    void allSixPartsHaveExpectedMultipliers() {
        assertEquals(6, DragonPartType.values().length);
        assertTrue(DragonPartType.HEAD.isWeakSpot());
        assertEquals(2.0f, DragonPartMath.computeEffectivePartMultiplier(DragonPartType.HEAD, false), 1e-4f);
        assertEquals(2.5f, DragonPartMath.computeEffectivePartMultiplier(DragonPartType.HEAD, true), 1e-4f);
        assertTrue(DragonPartType.BODY.getDamageMultiplier() < 1.0f);
        assertTrue(DragonPartType.BODY.getArmorMultiplier() > DragonPartType.HEAD.getArmorMultiplier());
        assertTrue(DragonPartType.LEFT_WING.isWing());
        assertTrue(DragonPartType.RIGHT_WING.isWing());
        assertFalse(DragonPartType.TAIL.isWeakSpot());
    }

    @Test
    void partOffsetsRotateCorrectlyWithYawAndStaySymmetric() {
        // Yaw = 0 faces +Z, right is -X
        double[] head0 = DragonPartMath.computePartOffset(DragonPartType.HEAD, 0.0f, 0.0f, DragonState.SOARING, 0.0f);
        double[] tail0 = DragonPartMath.computePartOffset(DragonPartType.TAIL, 0.0f, 0.0f, DragonState.SOARING, 0.0f);
        assertTrue(head0[2] > 5.0, "Head must sit ahead (+Z) at yaw 0");
        assertTrue(tail0[2] < -4.0, "Tail must sit behind (-Z) at yaw 0");

        double[] left0 = DragonPartMath.computePartOffset(DragonPartType.LEFT_WING, 0.0f, 0.0f, DragonState.SOARING, 0.0f);
        double[] right0 = DragonPartMath.computePartOffset(DragonPartType.RIGHT_WING, 0.0f, 0.0f, DragonState.SOARING, 0.0f);
        assertEquals(-left0[0], right0[0], 1e-6, "Wings must mirror across X axis at yaw 0");
        assertEquals(left0[2], right0[2], 1e-6);

        // Yaw = 90 faces -X
        double[] head90 = DragonPartMath.computePartOffset(DragonPartType.HEAD, 90.0f, 0.0f, DragonState.SOARING, 0.0f);
        assertTrue(head90[0] < -5.0, "Head must sit along -X at yaw 90");
        assertEquals(0.0, head90[2], 1e-6);
    }

    @Test
    void wingKnockdownAndGroundedFoldWork() {
        assertFalse(DragonPartMath.shouldKnockDown(50.0f, DragonPartMath.WING_KNOCKDOWN_THRESHOLD));
        assertTrue(DragonPartMath.shouldKnockDown(DragonPartMath.WING_KNOCKDOWN_THRESHOLD, DragonPartMath.WING_KNOCKDOWN_THRESHOLD));
        assertFalse(DragonPartMath.shouldKnockDown(Float.NaN, DragonPartMath.WING_KNOCKDOWN_THRESHOLD));

        double[] flyingWing = DragonPartMath.computePartOffset(DragonPartType.LEFT_WING, 0.0f, 0.0f, DragonState.SOARING, 0.0f);
        double[] groundWing = DragonPartMath.computePartOffset(DragonPartType.LEFT_WING, 0.0f, 0.0f, DragonState.GROUND_MELEE, 0.0f);
        assertTrue(Math.abs(groundWing[0]) < Math.abs(flyingWing[0]), "Wings fold closer to body when grounded");
    }

    @Test
    void ballisticPartDamageRespectsArmoredBodyAndHeadWeakSpot() {
        float bodyDmg = BallisticsMath.computePartDamage(
            50.0f, 20.0, 80.0, 160.0,
            12.0 * DragonPartType.BODY.getArmorMultiplier(), 0.25f,
            DragonPartType.BODY.getDamageMultiplier(), 1.0f
        );
        float headDmg = BallisticsMath.computePartDamage(
            50.0f, 20.0, 80.0, 160.0,
            12.0 * DragonPartType.HEAD.getArmorMultiplier(), 0.25f,
            DragonPartMath.computeEffectivePartMultiplier(DragonPartType.HEAD, false), 1.0f
        );
        float breathHeadDmg = BallisticsMath.computePartDamage(
            50.0f, 20.0, 80.0, 160.0,
            12.0 * DragonPartType.HEAD.getArmorMultiplier(), 0.25f,
            DragonPartMath.computeEffectivePartMultiplier(DragonPartType.HEAD, true), 1.0f
        );
        assertTrue(bodyDmg < 30.0f, "Armored dragon body must reduce standard rifle damage below base * 0.6");
        assertTrue(headDmg > bodyDmg * 3.0f, "Head weak-spot shot must deal dramatically more damage than body");
        assertTrue(breathHeadDmg > headDmg, "Shooting open mouth during breath must deal bonus damage");
    }
}
