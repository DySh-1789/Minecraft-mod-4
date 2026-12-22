package com.dysh.ironandwyrm.weapon.ballistics;

/**
 * Pure, framework-independent ballistics math used by HitscanBallistics and unit tests.
 */
public final class BallisticsMath {
    private BallisticsMath() {
    }

    /**
     * Computes effective firearm damage with distance falloff, armor penetration, and weak-spot/type bonuses.
     *
     * @param baseDamage        raw weapon damage per bullet/pellet
     * @param distance          distance from muzzle to hit point in blocks
     * @param effectiveRange    range up to which damage stays at 100%
     * @param maxRange          range beyond which damage reaches floor (35%)
     * @param targetArmor       vanilla/custom armor rating (e.g. 0..30+)
     * @param armorPenetration  fraction [0..1] of armor ignored by weapon/ammo
     * @param weakSpot          true if headshot or multi-part weak spot
     * @param weakSpotMult      multiplier when weakSpot is true (e.g. 1.75 - 2.0)
     * @param bonusMult         situational multiplier (e.g. dragon/silver bonus)
     */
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
        if (baseDamage <= 0.0f) {
            return 0.0f;
        }
        double falloff = computeFalloff(distance, effectiveRange, maxRange);
        float clampedPen = Math.max(0.0f, Math.min(1.0f, armorPenetration));
        double effectiveArmor = Math.max(0.0, targetArmor * (1.0 - clampedPen));
        // Smooth ARK-like mitigation: each effective armor point reduces damage by ~2.8%, capped at 75% reduction
        double armorFactor = 1.0 - Math.min(0.75, effectiveArmor * 0.028);

        double result = baseDamage * falloff * armorFactor * bonusMult;
        if (weakSpot) {
            result *= Math.max(1.0f, weakSpotMult);
        }
        return (float) Math.max(0.5, result);
    }

    public static double computeFalloff(double distance, double effectiveRange, double maxRange) {
        if (distance <= effectiveRange || maxRange <= effectiveRange) {
            return 1.0;
        }
        if (distance >= maxRange) {
            return 0.35;
        }
        double t = (distance - effectiveRange) / (maxRange - effectiveRange);
        return 1.0 - (0.65 * t);
    }

    /**
     * Exact ray-AABB slab intersection.
     *
     * @return distance t >= 0 along unit direction vector, or -1 if no hit within maxDist
     */
    public static double intersectRayAabb(
        double ox, double oy, double oz,
        double dx, double dy, double dz,
        double maxDist,
        double minX, double minY, double minZ,
        double maxX, double maxY, double maxZ
    ) {
        double tMin = 0.0;
        double tMax = maxDist;

        // X slab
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

        // Y slab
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

        // Z slab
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
     * Applies angular spread to a unit direction vector using normalized random offsets in [-1, 1].
     */
    public static double[] applySpread(double dx, double dy, double dz, float spreadDegrees, double randX, double randY) {
        if (spreadDegrees <= 0.0f) {
            return new double[]{dx, dy, dz};
        }
        double rad = Math.toRadians(spreadDegrees);
        // Construct orthonormal basis around dir
        double upX = 0.0, upY = 1.0, upZ = 0.0;
        if (Math.abs(dy) > 0.99) {
            upX = 1.0;
            upY = 0.0;
        }
        // right = normalize(dir x up)
        double rx = dy * upZ - dz * upY;
        double ry = dz * upX - dx * upZ;
        double rz = dx * upY - dy * upX;
        double rLen = Math.sqrt(rx * rx + ry * ry + rz * rz);
        rx /= rLen; ry /= rLen; rz /= rLen;

        // trueUp = right x dir
        double ux = ry * dz - rz * dy;
        double uy = rz * dx - rx * dz;
        double uz = rx * dy - ry * dx;

        double ox = randX * Math.tan(rad);
        double oy = randY * Math.tan(rad);

        double nx = dx + rx * ox + ux * oy;
        double ny = dy + ry * ox + uy * oy;
        double nz = dz + rz * ox + uz * oy;
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        return new double[]{nx / len, ny / len, nz / len};
    }
}
