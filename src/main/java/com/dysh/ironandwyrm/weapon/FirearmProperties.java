package com.dysh.ironandwyrm.weapon;

import net.minecraft.util.Identifier;

import java.util.List;

public record FirearmProperties(
    int tier,
    String modelGroup,
    float damage,
    double effectiveRange,
    double maxRange,
    float armorPenetration,
    float headshotMultiplier,
    int fireRateTicks,
    int reloadTicks,
    int magazineSize,
    int pellets,
    float hipSpreadDegrees,
    float adsSpreadDegrees,
    float recoilPitch,
    float recoilYaw,
    float adsFovMultiplier,
    boolean hasSniperScope,
    int pierceCount,
    AmmoType ammoType,
    List<FireMode> fireModes,
    BallisticsType ballisticsType,
    Identifier requiredEngram,
    int tracerColor
) {
    public FireMode defaultFireMode() {
        return fireModes.isEmpty() ? FireMode.SEMI : fireModes.get(0);
    }
}
