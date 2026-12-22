package com.dysh.ironandwyrm.weapon.ballistics;

/**
 * Pure, framework-independent ballistics math used by HitscanBallistics and unit tests.
 */
public final class BallisticsMath {
    private BallisticsMath() {
    }

    public static float computeEffectiveDamage(
        float baseDamage,
        double distance,
        double effectiveRange,
        double maxRange,
        double targetArmor,
        float armorPenetration,
        boolean weakSpot,
        float weakSpotMult,
        float bonusMult
    ) {
        if (!Float.isFinite(baseDamage) || baseDamage <= 0.0f) {
            return 0.0f;
        }
        double safeDist = Double.isFinite(distance) ? Math.max(0.0, distance) : 0.0;
        double safeArmor = Double.isFinite(targetArmor) ? Math.max(0.0, targetArmor) : 0.0;
        float safePen = Float.isFinite(armorPenetration) ? Math.max(0.0f, Math.min(1.0f, armorPenetration)) : 0.0f;
        float safeBonus = Float.isFinite(bonusMult) ? Math.max(0.0f, bonusMult) : 1.0f;
        float safeWeakMult = Float.isFinite(weakSpotMult) ? Math.max(1.0f, weakSpotMult) : 1.0f;

        double falloff = computeFalloff(safeDist, effectiveRange, maxRange);
        double effectiveArmor = Math.max(0.0, safeArmor * (1.0 - safePen));
        double armorFactor = 1.0 - Math.min(0.75, effectiveArmor * 0.028);

        double result = baseDamage * falloff * armorFactor * safeBonus;
        if (weakSpot) {
            result *= safeWeakMult;
        }
        if (!Double.isFinite(result) || result <= 0.0) {
            return 0.0f;
        }
        return (float) Math.min(Float.MAX_VALUE, Math.max(0.5, result));
    }

    /**
     * Computes ballistic damage against a multi-part entity hitbox (e.g. dragon parts).
     * Unlike {@link #computeEffectiveDamage}, partMultiplier may be &lt; 1.0 (e.g. 0.6x armored body)
     * as well as &gt; 1.0 (e.g. 2.0x head weak-spot or 2.5x open mouth during breath attack).
     */
    public static float computePartDamage(
        float baseDamage,
        double distance,
        double effectiveRange,
        double maxRange,
        double targetArmor,
        float armorPenetration,
        float partMultiplier,
        float bonusMult
    ) {
        if (!Float.isFinite(baseDamage) || baseDamage <= 0.0f) {
            return 0.0f;
        }
        double safeDist = Double.isFinite(distance) ? Math.max(0.0, distance) : 0.0;
        double safeArmor = Double.isFinite(targetArmor) ? Math.max(0.0, targetArmor) : 0.0;
        float safePen = Float.isFinite(armorPenetration) ? Math.max(0.0f, Math.min(1.0f, armorPenetration)) : 0.0f;
        float safePart = Float.isFinite(partMultiplier) ? Math.max(0.1f, partMultiplier) : 1.0f;
        float safeBonus = Float.isFinite(bonusMult) ? Math.max(0.0f, bonusMult) : 1.0f;

        double falloff = computeFalloff(safeDist, effectiveRange, maxRange);
        double effectiveArmor = Math.max(0.0, safeArmor * (1.0 - safePen));
        double armorFactor = 1.0 - Math.min(0.75, effectiveArmor * 0.028);

        double result = baseDamage * falloff * armorFactor * safePart * safeBonus;
        if (!Double.isFinite(result) || result <= 0.0) {
            return 0.0f;
        }
        return (float) Math.min(Float.MAX_VALUE, Math.max(0.5, result));
    }

    public static double computeFalloff(double distance, double effectiveRange, double maxRange) {
        if (!Double.isFinite(distance) || !Double.isFinite(effectiveRange) || !Double.isFinite(maxRange)
            || distance <= effectiveRange || maxRange <= effectiveRange) {
            return 1.0;
        }
        if (distance >= maxRange) {
            return 0.35;
        }
        double t = (distance - effectiveRange) / (maxRange - effectiveRange);
        return 1.0 - (0.65 * t);
    }

    public static double intersectRayAabb(
        double ox, double oy, double oz,
        double dx, double dy, double dz,
        double maxDist,
        double minX, double minY, double minZ,
        double maxX, double maxY, double maxZ
    ) {
        if (!Double.isFinite(maxDist) || maxDist < 0.0) {
            return -1.0;
        }
        double tMin = 0.0;
        double tMax = maxDist;

        if (Math.abs(dx) < 1e-8) {
            if (ox < minX || ox > maxX) return -1.0;
        } else {
            double inv = 1.0 / dx;
            double t1 = (minX - ox) * inv;
            double t2 = (maxX - ox) * inv;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) return -1.0;
        }

        if (Math.abs(dy) < 1e-8) {
            if (oy < minY || oy > maxY) return -1.0;
        } else {
            double inv = 1.0 / dy;
            double t1 = (minY - oy) * inv;
            double t2 = (maxY - oy) * inv;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) return -1.0;
        }

        if (Math.abs(dz) < 1e-8) {
            if (oz < minZ || oz > maxZ) return -1.0;
        } else {
            double inv = 1.0 / dz;
            double t1 = (minZ - oz) * inv;
            double t2 = (maxZ - oz) * inv;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) return -1.0;
        }

        return (tMin >= 0.0 && tMin <= maxDist) ? tMin : -1.0;
    }

    /**
     * Applies circular cone spread using polar coordinates (radius in [0,1], angle in [0, 2*PI))
     * so corner pellets don't exceed spreadDegrees by sqrt(2).
     *
     * @param unitRandRadius random value in [0, 1] (sqrt applied for uniform disk distribution)
     * @param unitRandAngle  random value in [0, 1] mapped to [0, 2*PI)
     */
    public static double[] applySpread(double dx, double dy, double dz, float spreadDegrees, double unitRandRadius, double unitRandAngle) {
        if (!Float.isFinite(spreadDegrees) || spreadDegrees <= 0.0f) {
            return new double[]{dx, dy, dz};
        }
        double dirLen = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dirLen < 1e-8 || !Double.isFinite(dirLen)) {
            return new double[]{0.0, 0.0, 1.0};
        }
        dx /= dirLen; dy /= dirLen; dz /= dirLen;

        double rad = Math.toRadians(Math.min(85.0, spreadDegrees));
        double clampedR = Math.sqrt(Math.max(0.0, Math.min(1.0, Double.isFinite(unitRandRadius) ? unitRandRadius : 0.0)));
        double theta = (Double.isFinite(unitRandAngle) ? unitRandAngle : 0.0) * Math.PI * 2.0;

        double upX = 0.0, upY = 1.0, upZ = 0.0;
        if (Math.abs(dy) > 0.99) {
            upX = 1.0;
            upY = 0.0;
        }
        double rx = dy * upZ - dz * upY;
        double ry = dz * upX - dx * upZ;
        double rz = dx * upY - dy * upX;
        double rLen = Math.sqrt(rx * rx + ry * ry + rz * rz);
        rx /= rLen; ry /= rLen; rz /= rLen;

        double ux = ry * dz - rz * dy;
        double uy = rz * dx - rx * dz;
        double uz = rx * dy - ry * dx;

        double tangent = Math.tan(rad) * clampedR;
        double ox = Math.cos(theta) * tangent;
        double oy = Math.sin(theta) * tangent;

        double nx = dx + rx * ox + ux * oy;
        double ny = dy + ry * ox + uy * oy;
        double nz = dz + rz * ox + uz * oy;
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        return new double[]{nx / len, ny / len, nz / len};
    }
}
