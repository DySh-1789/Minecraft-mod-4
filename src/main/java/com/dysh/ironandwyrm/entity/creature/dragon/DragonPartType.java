package com.dysh.ironandwyrm.entity.creature.dragon;

/**
 * Defines the 6 articulated hitboxes of every multi-part dragon entity.
 * Dimensions and multipliers follow the Stage 4 specification:
 * - head (2.2x2.0): weak spot, 2.0x damage (2.5x while breathing), 0.5x armor
 * - neck (1.8x1.8): 1.15x damage, 0.85x armor
 * - body (3.8x2.8): 0.6x damage, 1.2x armor (scales resist standard bullets)
 * - leftWing / rightWing (3.5x1.2): 0.85x damage, 0.8x armor; wing damage knocks dragon down
 * - tail (2.0x1.6): 0.8x damage, 0.9x armor
 */
public enum DragonPartType {
    HEAD("head", 2.2f, 2.0f, 0.0, 2.2, 6.2, 2.0f, 0.5f, true, false),
    NECK("neck", 1.8f, 1.8f, 0.0, 1.9, 4.0, 1.15f, 0.85f, false, false),
    BODY("body", 3.8f, 2.8f, 0.0, 0.5, 0.0, 0.60f, 1.20f, false, false),
    LEFT_WING("leftWing", 3.5f, 1.2f, -3.7, 2.2, 0.4, 0.85f, 0.80f, false, true),
    RIGHT_WING("rightWing", 3.5f, 1.2f, 3.7, 2.2, 0.4, 0.85f, 0.80f, false, true),
    TAIL("tail", 2.0f, 1.6f, 0.0, 0.9, -4.6, 0.80f, 0.90f, false, false);

    private final String partName;
    private final float width;
    private final float height;
    private final double localRight;
    private final double localUp;
    private final double localForward;
    private final float damageMultiplier;
    private final float armorMultiplier;
    private final boolean weakSpot;
    private final boolean wing;

    DragonPartType(
        String partName,
        float width,
        float height,
        double localRight,
        double localUp,
        double localForward,
        float damageMultiplier,
        float armorMultiplier,
        boolean weakSpot,
        boolean wing
    ) {
        this.partName = partName;
        this.width = width;
        this.height = height;
        this.localRight = localRight;
        this.localUp = localUp;
        this.localForward = localForward;
        this.damageMultiplier = damageMultiplier;
        this.armorMultiplier = armorMultiplier;
        this.weakSpot = weakSpot;
        this.wing = wing;
    }

    public String getPartName() {
        return partName;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public double getLocalRight() {
        return localRight;
    }

    public double getLocalUp() {
        return localUp;
    }

    public double getLocalForward() {
        return localForward;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public float getArmorMultiplier() {
        return armorMultiplier;
    }

    public boolean isWeakSpot() {
        return weakSpot;
    }

    public boolean isWing() {
        return wing;
    }

    public static DragonPartType byName(String name) {
        for (DragonPartType type : values()) {
            if (type.partName.equals(name)) {
                return type;
            }
        }
        return BODY;
    }
}
