package com.dysh.ironandwyrm.weapon.ballistics;

import net.minecraft.entity.damage.DamageSource;

/**
 * Optional hook for creatures with special ballistic reactions (e.g. Arcane Golem ricocheting low-AP bullets).
 */
public interface BallisticReactive {
    float modifyBallisticDamage(DamageSource source, float incomingDamage, float armorPenetration);

    default void onBallisticImpact(DamageSource source, float appliedDamage, float armorPenetration) {
    }
}
