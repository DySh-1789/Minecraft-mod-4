package com.dysh.ironandwyrm.entity.creature.dragon;

/**
 * Pure, bootstrap-free geometry and combat math for multi-part dragons.
 */
public final class DragonPartMath {
    public static final float BREATH_HEAD_BONUS = 1.25f; // 2.0 * 1.25 = 2.5x when mouth/eyes open during breath
    public static final float WING_KNOCKDOWN_THRESHOLD = 75.0f;
    public static final int WING_KNOCKDOWN_TICKS = 260; // 13 seconds grounded

    private DragonPartMath() {
    }

    /**
     * Computes world-space offset (dx, dy, dz) from dragon origin for the given part.
     * Follows Minecraft yaw convention: yaw=0 faces +Z, yaw=90 faces -X.
     */
    public static double[] computePartOffset(DragonPartType part, float bodyYawDeg, float pitchDeg, DragonState state, float flapPhase) {
        double yawRad = Math.toRadians(bodyYawDeg);
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);
        double rightX = -Math.cos(yawRad);
        double rightZ = -Math.sin(yawRad);

        double localRight = part.getLocalRight();
        double localUp = part.getLocalUp();
        double localForward = part.getLocalForward();

        if (state == DragonState.GROUND_MELEE || state == DragonState.PERCHED) {
            if (part == DragonPartType.HEAD) {
                localUp -= 0.7;
                localForward -= 0.3;
            } else if (part == DragonPartType.NECK) {
                localUp -= 0.4;
            } else if (part.isWing()) {
                // Folded closer to body on the ground
                localRight *= 0.72;
                localUp -= 0.45;
            }
        } else {
            // Subtle wing-flap oscillation in flight
            if (part.isWing()) {
                localUp += Math.sin(flapPhase) * 0.65;
            }
            if (part == DragonPartType.HEAD || part == DragonPartType.NECK || part == DragonPartType.TAIL) {
                double pitchRad = Math.toRadians(Math.max(-45.0f, Math.min(45.0f, pitchDeg)));
                double horizScale = Math.cos(pitchRad);
                localUp += -Math.sin(pitchRad) * localForward * 0.45;
                localForward *= (0.85 + 0.15 * horizScale);
            }
            if (state == DragonState.BREATH_ATTACK && part == DragonPartType.HEAD) {
                localForward += 0.45;
                localUp += 0.15;
            } else if (state == DragonState.DIVE_BOMB && part == DragonPartType.HEAD) {
                localUp -= 0.5;
                localForward += 0.35;
            }
        }

        double dx = rightX * localRight + forwardX * localForward;
        double dz = rightZ * localRight + forwardZ * localForward;
        return new double[]{dx, localUp, dz};
    }

    public static float computeEffectivePartMultiplier(DragonPartType part, boolean breathing) {
        if (part.isWeakSpot() && breathing) {
            return part.getDamageMultiplier() * BREATH_HEAD_BONUS;
        }
        return part.getDamageMultiplier();
    }

    public static boolean shouldKnockDown(float accumulatedWingDamage, float threshold) {
        return Float.isFinite(accumulatedWingDamage) && accumulatedWingDamage >= threshold;
    }
}
