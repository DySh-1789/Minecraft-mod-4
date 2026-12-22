package com.dysh.ironandwyrm.weapon;

public enum FireMode {
    SEMI("semi"),
    BURST("burst"),
    AUTO("auto");

    private final String id;

    FireMode(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getTranslationKey() {
        return "fire_mode.iron_and_wyrm." + id;
    }

    public static FireMode fromId(String id) {
        for (FireMode mode : values()) {
            if (mode.id.equalsIgnoreCase(id)) {
                return mode;
            }
        }
        return SEMI;
    }
}
