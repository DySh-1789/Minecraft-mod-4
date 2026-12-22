package com.dysh.ironandwyrm.weapon.ballistics;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;

/**
 * Interface for multi-part entity hitboxes (such as DragonPartEntity in Stage 4).
 * Decouples Stage 2 hitscan/explosive ballistics from Stage 4 boss entities.
 */
public interface DamageTargetPart {
    Entity getOwnerEntity();

    String getPartName();

    float getDamageMultiplier();

    /**
     * Effective armor multiplier for this body part (e.g., 0.5 for dragon head weak-spot, 1.2 for armored body).
     */
    float getArmorMultiplier();

    boolean isWeakSpot();

    boolean applyPartDamage(DamageSource source, float finalDamage, float armorPenetration);

    /**
     * Used by HitscanBallistics after armor, AP, part multiplier, and dragon bonus have already been computed.
     */
    default boolean applyHitscanPartDamage(DamageSource source, float precomputedDamage) {
        return applyPartDamage(source, precomputedDamage, 1.0f);
    }
}
