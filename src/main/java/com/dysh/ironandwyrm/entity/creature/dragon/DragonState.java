package com.dysh.ironandwyrm.entity.creature.dragon;

public enum DragonState {
    PERCHED((byte) 0),
    SOARING((byte) 1),
    DIVE_BOMB((byte) 2),
    BREATH_ATTACK((byte) 3),
    GROUND_MELEE((byte) 4);

    private final byte id;

    DragonState(byte id) {
        this.id = id;
    }

    public byte getId() {
        return id;
    }

    public static DragonState fromId(byte id) {
        for (DragonState state : values()) {
            if (state.id == id) {
                return state;
            }
        }
        return SOARING;
    }
}
