package com.dysh.ironandwyrm.item.armor;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    TACTICAL_KEVLAR("tactical_kevlar", 28,
        Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
        12, () -> SoundEvents.ITEM_ARMOR_EQUIP_IRON, 2.0f, 0.05f),
    ARCANE_EXO("arcane_exo", 42,
        Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 10, ArmorItem.Type.LEGGINGS, 8, ArmorItem.Type.BOOTS, 4),
        18, () -> SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, 4.0f, 0.15f);

    private static final EnumMap<ArmorItem.Type, Integer> BASE_DURABILITY = new EnumMap<>(Map.of(
        ArmorItem.Type.HELMET, 11,
        ArmorItem.Type.CHESTPLATE, 16,
        ArmorItem.Type.LEGGINGS, 15,
        ArmorItem.Type.BOOTS, 13
    ));

    private final String name;
    private final int durabilityMultiplier;
    private final EnumMap<ArmorItem.Type, Integer> protectionAmounts;
    private final int enchantability;
    private final Supplier<SoundEvent> equipSound;
    private final float toughness;
    private final float knockbackResistance;

    ModArmorMaterials(String name, int durabilityMultiplier, Map<ArmorItem.Type, Integer> protectionAmounts,
                      int enchantability, Supplier<SoundEvent> equipSound, float toughness, float knockbackResistance) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmounts = new EnumMap<>(protectionAmounts);
        this.enchantability = enchantability;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    @Override
    public int getDurability(ArmorItem.Type type) {
        return BASE_DURABILITY.get(type) * durabilityMultiplier;
    }

    @Override
    public int getProtection(ArmorItem.Type type) {
        return protectionAmounts.get(type);
    }

    @Override
    public int getEnchantability() {
        return enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return equipSound.get();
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
