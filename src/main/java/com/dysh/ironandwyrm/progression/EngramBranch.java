package com.dysh.ironandwyrm.progression;

public enum EngramBranch {
    FIREARMS("firearms", 0xFFE07A38),
    AMMUNITION("ammunition", 0xFFD9B44A),
    INDUSTRY("industry", 0xFF6BA3BE),
    ARCANE_TEK("arcane_tek", 0xFF9F6BFF);

    private final String id;
    private final int accentColor;

    EngramBranch(String id, int accentColor) {
        this.id = id;
        this.accentColor = accentColor;
    }

    public String getId() {
        return id;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public String getTranslationKey() {
        return "engram_branch.iron_and_wyrm." + id;
    }

    public static EngramBranch fromId(String id) {
        for (EngramBranch value : values()) {
            if (value.id.equalsIgnoreCase(id)) {
                return value;
            }
        }
        return INDUSTRY;
    }
}
