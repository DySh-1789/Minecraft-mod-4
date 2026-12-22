package com.dysh.ironandwyrm.weapon;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.minecraft.util.Identifier;

public enum AmmoType {
    LEAD_BALL("lead_ball", 0.0f, 1.0f, 0xFFE6C580),
    BUCKSHOT("buckshot", 0.0f, 1.0f, 0xFFFFB566),
    CAL_44("ammo_44", 0.15f, 1.0f, 0xFFFFD166),
    MM_762("ammo_762", 0.25f, 1.0f, 0xFFFFD97D),
    GA_12("ammo_12ga", 0.10f, 1.0f, 0xFFFF9F43),
    MM_9("ammo_9mm", 0.10f, 1.0f, 0xFFFFE08A),
    MM_556("ammo_556", 0.30f, 1.0f, 0xFFFFEC99),
    BMG_50_MYTHRIL("ammo_50_mythril", 0.70f, 1.25f, 0xFF66F2FF),
    ROCKET("rocket_ammo", 0.85f, 1.35f, 0xFFFF6B35),
    MANA_ROD("mana_rod", 0.95f, 1.40f, 0xFF70EEFF),
    PLASMA_CELL("plasma_cell", 0.80f, 1.35f, 0xFFC070FF);

    private final String itemName;
    private final float armorPenBonus;
    private final float dragonBonus;
    private final int tracerColor;

    AmmoType(String itemName, float armorPenBonus, float dragonBonus, int tracerColor) {
        this.itemName = itemName;
        this.armorPenBonus = armorPenBonus;
        this.dragonBonus = dragonBonus;
        this.tracerColor = tracerColor;
    }

    public String getItemName() {
        return itemName;
    }

    public Identifier getItemId() {
        return new Identifier(IronAndWyrmMod.MOD_ID, itemName);
    }

    public float getArmorPenBonus() {
        return armorPenBonus;
    }

    public float getDragonBonus() {
        return dragonBonus;
    }

    public int getTracerColor() {
        return tracerColor;
    }

    public String getTranslationKey() {
        return "item.iron_and_wyrm." + itemName;
    }
}
