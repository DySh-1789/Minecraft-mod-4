package com.dysh.ironandwyrm.entity.creature.dragon;

public enum DragonElement {
    FIRE((byte) 0, "fire", 0xFFFF6622),
    ICE((byte) 1, "ice", 0xFF66DDFF),
    STORM((byte) 2, "storm", 0xFFB066FF);

    private final byte id;
    private final String name;
    private final int color;

    DragonElement(byte id, String name, int color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public byte getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getColor() {
        return color;
    }

    public static DragonElement fromId(byte id) {
        for (DragonElement element : values()) {
            if (element.id == id) {
                return element;
            }
        }
        return FIRE;
    }
}
