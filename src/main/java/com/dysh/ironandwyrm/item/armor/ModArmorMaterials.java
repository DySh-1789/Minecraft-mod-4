package com.dysh.ironandwyrm.item.armor;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public enum ModArmorMaterials implements ArmorMaterial {
    TACTICAL_KEVLAR("tactical_kevlar", 28, new int[]{3, 6, 8, 3}, 12,
        SoundEvents.ITEM_ARMOR_EQUIP_IRON, 2.0f, 0.05f),
    ARCANE_EXO("arcane_exo", 42, new int[]{4, 8, 10, 4}, 18,
        SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, 4.0f, 0.15f);

    private static final int[] BASE_DURABILITY = new int[]{13, 15, 16, 11};

    private final String name;
    private final int durabilityMultiplier;
    private final int[] protectionAmounts;
    private final int enchantability;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] protectionAmounts, int enchantability,
                      SoundEvent equipSound, float toughness, float knockbackResistance) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmounts = protectionAmounts;
        this.enchantability = enchantability;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    @Override
    public int getDurability(ArmorItem.Type type) {
        return BASE_DURABILITY[type.ordinal()] * durabilityMultiplier;
    }

    @Override
    public int getProtection(ArmorItem.Type type) {
        return protectionAmounts[type.ordinal()];
    }

    @Override
    public int getEnchantability() {
        return enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this == ARCANE_EXO
            ? Ingredient.ofItems(ModItems.MYTHRIL_INGOT)
            : Ingredient.ofItems(ModItems.POLYMER);
    }

    @Override
    public String getName() {
        return IronAndWyrmMod.MOD_ID + ":" + name;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockbackResistance;
    }
}
