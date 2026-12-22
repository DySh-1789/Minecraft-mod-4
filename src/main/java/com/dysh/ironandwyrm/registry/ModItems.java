package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.item.DynamiteItem;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.item.armor.TacticalArmorItem;
import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import com.dysh.ironandwyrm.weapon.AmmoType;
import com.dysh.ironandwyrm.weapon.BallisticsType;
import com.dysh.ironandwyrm.weapon.FireMode;
import com.dysh.ironandwyrm.weapon.FirearmProperties;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModItems {
    private static final List<Item> ALL_ITEMS = new ArrayList<>();
    private static final List<AbstractFirearmItem> ALL_FIREARMS = new ArrayList<>();

    // Raw & Refined Resources
    public static final Item SULFUR = register("sulfur", new Item(new Item.Settings()));
    public static final Item SALTPETER = register("saltpeter", new Item(new Item.Settings()));
    public static final Item SMOKELESS_POWDER = register("smokeless_powder", new Item(new Item.Settings()));
    public static final Item CRUDE_OIL = register("crude_oil", new Item(new Item.Settings()));
    public static final Item POLYMER = register("polymer", new Item(new Item.Settings()));

    public static final Item RAW_TUNGSTEN = register("raw_tungsten", new Item(new Item.Settings()));
    public static final Item TUNGSTEN_INGOT = register("tungsten_ingot", new Item(new Item.Settings()));
    public static final Item RAW_MYTHRIL = register("raw_mythril", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item MYTHRIL_INGOT = register("mythril_ingot", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item MANA_CRYSTAL = register("mana_crystal", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item MANA_CELL = register("mana_cell", new Item(new Item.Settings().rarity(Rarity.RARE)));

    // Industrial & Arcane Weapon Components
    public static final Item BRASS_CASING = register("brass_casing", new Item(new Item.Settings()));
    public static final Item STEEL_BARREL = register("steel_barrel", new Item(new Item.Settings()));
    public static final Item GUN_RECEIVER = register("gun_receiver", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item ADVANCED_OPTICS = register("advanced_optics", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item ARCANE_CORE = register("arcane_core", new Item(new Item.Settings().rarity(Rarity.RARE)));

    // Fantasy Boss Materials (Dragon Drops)
    public static final Item FIRE_DRAGON_SCALE = register("fire_dragon_scale", new Item(new Item.Settings().rarity(Rarity.RARE).fireproof()));
    public static final Item ICE_DRAGON_SCALE = register("ice_dragon_scale", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item STORM_DRAGON_SCALE = register("storm_dragon_scale", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item FIRE_DRAGON_HEART = register("fire_dragon_heart", new Item(new Item.Settings().maxCount(16).rarity(Rarity.EPIC).fireproof()));
    public static final Item ICE_DRAGON_HEART = register("ice_dragon_heart", new Item(new Item.Settings().maxCount(16).rarity(Rarity.EPIC)));
    public static final Item STORM_DRAGON_HEART = register("storm_dragon_heart", new Item(new Item.Settings().maxCount(16).rarity(Rarity.EPIC)));

    // === STAGE 2: AMMUNITION & EXPLOSIVES ===
    public static final Item LEAD_BALL = register("lead_ball", new Item(new Item.Settings()));
    public static final Item BUCKSHOT = register("buckshot", new Item(new Item.Settings()));
    public static final Item AMMO_44 = register("ammo_44", new Item(new Item.Settings()));
    public static final Item AMMO_762 = register("ammo_762", new Item(new Item.Settings()));
    public static final Item AMMO_12GA = register("ammo_12ga", new Item(new Item.Settings()));
    public static final Item AMMO_9MM = register("ammo_9mm", new Item(new Item.Settings()));
    public static final Item AMMO_556 = register("ammo_556", new Item(new Item.Settings()));
    public static final Item AMMO_50_MYTHRIL = register("ammo_50_mythril", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item ROCKET_AMMO = register("rocket_ammo", new Item(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item MANA_ROD = register("mana_rod", new Item(new Item.Settings().maxCount(32).rarity(Rarity.RARE)));
    public static final Item PLASMA_CELL = register("plasma_cell", new Item(new Item.Settings().maxCount(32).rarity(Rarity.RARE)));
    public static final Item DYNAMITE = register("dynamite", new DynamiteItem(new Item.Settings().maxCount(16)));

    // === STAGE 2: 13 FIREARMS (TIERS 1-4) ===
    // Tier 1: Blackpowder
    public static final AbstractFirearmItem FLINTLOCK_PISTOL = registerFirearm("flintlock_pistol", new FirearmProperties(
        1, "pistol", 14.0f, 18.0, 42.0, 0.05f, 1.6f, 20, 40, 1, 1, 2.2f, 0.9f, 3.2f, 0.8f, 0.88f, false, 1,
        AmmoType.LEAD_BALL, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.FLINTLOCK_WEAPONS, 0xFFE6C580
    ), Rarity.COMMON);

    public static final AbstractFirearmItem MUSKET = registerFirearm("musket", new FirearmProperties(
        1, "rifle", 24.0f, 32.0, 72.0, 0.12f, 1.75f, 28, 56, 1, 1, 1.6f, 0.45f, 4.2f, 0.9f, 0.78f, false, 1,
        AmmoType.LEAD_BALL, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.FLINTLOCK_WEAPONS, 0xFFE6C580
    ), Rarity.COMMON);

    public static final AbstractFirearmItem BLUNDERBUSS = registerFirearm("blunderbuss", new FirearmProperties(
        1, "shotgun", 4.0f, 10.0, 22.0, 0.0f, 1.35f, 26, 52, 1, 8, 7.5f, 5.5f, 5.0f, 1.4f, 0.92f, false, 1,
        AmmoType.BUCKSHOT, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.FLINTLOCK_WEAPONS, 0xFFFFB566
    ), Rarity.COMMON);

    // Tier 2: Industrial
    public static final AbstractFirearmItem REVOLVER = registerFirearm("revolver", new FirearmProperties(
        2, "pistol", 15.0f, 22.0, 52.0, 0.22f, 1.75f, 8, 36, 6, 1, 1.8f, 0.65f, 2.8f, 0.7f, 0.85f, false, 1,
        AmmoType.CAL_44, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.INDUSTRIAL_FIREARMS, 0xFFFFD166
    ), Rarity.COMMON);

    public static final AbstractFirearmItem BOLT_RIFLE = registerFirearm("bolt_rifle", new FirearmProperties(
        2, "rifle", 30.0f, 48.0, 100.0, 0.35f, 1.9f, 19, 44, 5, 1, 1.5f, 0.25f, 3.8f, 0.6f, 0.65f, false, 1,
        AmmoType.MM_762, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.INDUSTRIAL_FIREARMS, 0xFFFFD97D
    ), Rarity.UNCOMMON);

    public static final AbstractFirearmItem PUMP_SHOTGUN = registerFirearm("pump_shotgun", new FirearmProperties(
        2, "shotgun", 3.6f, 11.0, 24.0, 0.15f, 1.35f, 18, 50, 6, 10, 6.8f, 4.8f, 4.4f, 1.2f, 0.90f, false, 1,
        AmmoType.GA_12, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.INDUSTRIAL_FIREARMS, 0xFFFF9F43
    ), Rarity.UNCOMMON);

    // Tier 3: Modern Tactical Arsenal
    public static final AbstractFirearmItem TACTICAL_PISTOL = registerFirearm("tactical_pistol", new FirearmProperties(
        3, "pistol", 11.0f, 24.0, 56.0, 0.28f, 1.75f, 5, 26, 15, 1, 1.4f, 0.45f, 1.6f, 0.45f, 0.85f, false, 1,
        AmmoType.MM_9, List.of(FireMode.SEMI, FireMode.BURST), BallisticsType.HITSCAN, EngramRegistry.TACTICAL_ARSENAL, 0xFFFFE08A
    ), Rarity.UNCOMMON);

    public static final AbstractFirearmItem ASSAULT_RIFLE = registerFirearm("assault_rifle", new FirearmProperties(
        3, "rifle", 12.5f, 42.0, 96.0, 0.45f, 1.75f, 3, 38, 30, 1, 1.7f, 0.35f, 1.25f, 0.45f, 0.72f, false, 1,
        AmmoType.MM_556, List.of(FireMode.AUTO, FireMode.BURST, FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.TACTICAL_ARSENAL, 0xFFFFEC99
    ), Rarity.UNCOMMON);

    public static final AbstractFirearmItem SNIPER_RIFLE = registerFirearm("sniper_rifle", new FirearmProperties(
        3, "sniper", 52.0f, 85.0, 160.0, 0.72f, 2.0f, 26, 52, 5, 1, 3.2f, 0.08f, 4.8f, 0.5f, 0.28f, true, 2,
        AmmoType.BMG_50_MYTHRIL, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.TACTICAL_ARSENAL, 0xFF66F2FF
    ), Rarity.RARE);

    public static final AbstractFirearmItem LMG = registerFirearm("lmg", new FirearmProperties(
        3, "lmg", 8.0f, 34.0, 78.0, 0.38f, 1.5f, 3, 72, 80, 1, 3.0f, 1.0f, 1.15f, 0.75f, 0.80f, false, 1,
        AmmoType.MM_556, List.of(FireMode.AUTO), BallisticsType.HITSCAN, EngramRegistry.TACTICAL_ARSENAL, 0xFFFFD86B
    ), Rarity.RARE);

    public static final AbstractFirearmItem ROCKET_LAUNCHER = registerFirearm("rocket_launcher", new FirearmProperties(
        3, "rpg", 75.0f, 60.0, 120.0, 0.85f, 1.2f, 35, 60, 1, 1, 0.6f, 0.2f, 6.0f, 0.8f, 0.72f, false, 1,
        AmmoType.ROCKET, List.of(FireMode.SEMI), BallisticsType.ROCKET, EngramRegistry.HEAVY_ORDNANCE, 0xFFFF6B35
    ), Rarity.RARE);

    // Tier 4: Arcane-Tek Pinnacle
    public static final AbstractFirearmItem MYTHRIL_RAILGUN = registerFirearm("mythril_railgun", new FirearmProperties(
        4, "railgun", 84.0f, 95.0, 180.0, 0.95f, 2.2f, 28, 48, 4, 1, 0.8f, 0.04f, 4.0f, 0.35f, 0.35f, true, 5,
        AmmoType.MANA_ROD, List.of(FireMode.SEMI), BallisticsType.HITSCAN, EngramRegistry.ARCANE_TEK_ARSENAL, 0xFF70EEFF
    ), Rarity.EPIC);

    public static final AbstractFirearmItem WYRM_PLASMA_CANNON = registerFirearm("wyrm_plasma_cannon", new FirearmProperties(
        4, "plasma", 68.0f, 60.0, 110.0, 0.82f, 1.4f, 13, 44, 8, 1, 1.2f, 0.35f, 2.8f, 0.5f, 0.78f, false, 1,
        AmmoType.PLASMA_CELL, List.of(FireMode.SEMI, FireMode.AUTO), BallisticsType.PLASMA, EngramRegistry.ARCANE_TEK_ARSENAL, 0xFFC070FF
    ), Rarity.EPIC);

    // === STAGE 2: ARMOR SETS ===
    public static final Item TACTICAL_HELMET = register("tactical_helmet", new TacticalArmorItem(ArmorItem.Type.HELMET, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item TACTICAL_CHESTPLATE = register("tactical_chestplate", new TacticalArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item TACTICAL_LEGGINGS = register("tactical_leggings", new TacticalArmorItem(ArmorItem.Type.LEGGINGS, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item TACTICAL_BOOTS = register("tactical_boots", new TacticalArmorItem(ArmorItem.Type.BOOTS, new Item.Settings().rarity(Rarity.UNCOMMON)));

    public static final Item ARCANE_EXO_HELMET = register("arcane_exo_helmet", new ArcaneExoArmorItem(ArmorItem.Type.HELMET, new Item.Settings().rarity(Rarity.EPIC).fireproof()));
    public static final Item ARCANE_EXO_CHESTPLATE = register("arcane_exo_chestplate", new ArcaneExoArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Settings().rarity(Rarity.EPIC).fireproof()));
    public static final Item ARCANE_EXO_LEGGINGS = register("arcane_exo_leggings", new ArcaneExoArmorItem(ArmorItem.Type.LEGGINGS, new Item.Settings().rarity(Rarity.EPIC).fireproof()));
    public static final Item ARCANE_EXO_BOOTS = register("arcane_exo_boots", new ArcaneExoArmorItem(ArmorItem.Type.BOOTS, new Item.Settings().rarity(Rarity.EPIC).fireproof()));

    // === STAGE 4: BESTIARY SPAWN EGGS ===
    public static final Item FIRE_DRAGON_SPAWN_EGG = register("fire_dragon_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.FIRE_DRAGON, 0x8C2318, 0xFF8C24, new Item.Settings()));
    public static final Item ICE_DRAGON_SPAWN_EGG = register("ice_dragon_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ICE_DRAGON, 0x2F5F8F, 0xA8F0FF, new Item.Settings()));
    public static final Item STORM_DRAGON_SPAWN_EGG = register("storm_dragon_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.STORM_DRAGON, 0x3D235C, 0xC97BFF, new Item.Settings()));
    public static final Item MOUNTAIN_TROLL_SPAWN_EGG = register("mountain_troll_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.MOUNTAIN_TROLL, 0x5A6158, 0x8A9984, new Item.Settings()));
    public static final Item GRIFFIN_SPAWN_EGG = register("griffin_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.GRIFFIN, 0x9C7543, 0xEDE5D8, new Item.Settings()));
    public static final Item OGRE_BRUTE_SPAWN_EGG = register("ogre_brute_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.OGRE_BRUTE, 0x5C6B3C, 0x8A4F2B, new Item.Settings()));
    public static final Item ARCANE_GOLEM_SPAWN_EGG = register("arcane_golem_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ARCANE_GOLEM, 0x454A59, 0x9966FF, new Item.Settings()));
    public static final Item WYVERN_SPAWN_EGG = register("wyvern_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.WYVERN, 0x3C5942, 0x80E86B, new Item.Settings()));
    public static final Item DIRE_WOLF_SPAWN_EGG = register("dire_wolf_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.DIRE_WOLF, 0x4A4E54, 0xC7D2DE, new Item.Settings()));

    // === STAGE 5: FACTION NPC SPAWN EGGS ===
    public static final Item ELF_CITIZEN_SPAWN_EGG = register("elf_citizen_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ELF_CITIZEN, 0xD9F0E6, 0x49B08A, new Item.Settings()));
    public static final Item ELF_ARCHER_SPAWN_EGG = register("elf_archer_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ELF_ARCHER, 0x2F785D, 0xD4F5E6, new Item.Settings()));
    public static final Item ELF_MAGE_SPAWN_EGG = register("elf_mage_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ELF_MAGE, 0x3D62B8, 0x8EF0FF, new Item.Settings()));
    public static final Item HUMAN_CITIZEN_SPAWN_EGG = register("human_citizen_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.HUMAN_CITIZEN, 0x8A6A4E, 0x4A6FA5, new Item.Settings()));
    public static final Item HUMAN_GUARD_SPAWN_EGG = register("human_guard_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.HUMAN_GUARD, 0x3B4C66, 0xC9D1DC, new Item.Settings()));
    public static final Item HUMAN_GUNSMITH_SPAWN_EGG = register("human_gunsmith_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.HUMAN_GUNSMITH, 0x5C4030, 0xD9A243, new Item.Settings()));
    public static final Item ORC_GRUNT_SPAWN_EGG = register("orc_grunt_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ORC_GRUNT, 0x4A6633, 0x6E6E6E, new Item.Settings()));
    public static final Item ORC_BERSERKER_SPAWN_EGG = register("orc_berserker_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ORC_BERSERKER, 0x597336, 0xB83227, new Item.Settings()));
    public static final Item ORC_SHAMAN_SPAWN_EGG = register("orc_shaman_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ORC_SHAMAN, 0x40542B, 0xFF8C24, new Item.Settings()));
    public static final Item ORC_WARLORD_SPAWN_EGG = register("orc_warlord_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.ORC_WARLORD, 0x2F3B24, 0xFF4733, new Item.Settings()));

    private ModItems() {
    }

    private static Item register(String name, Item item) {
        Item registered = Registry.register(Registries.ITEM, new Identifier(IronAndWyrmMod.MOD_ID, name), item);
        ALL_ITEMS.add(registered);
        return registered;
    }

    private static AbstractFirearmItem registerFirearm(String name, FirearmProperties props, Rarity rarity) {
        AbstractFirearmItem item = new AbstractFirearmItem(props, new Item.Settings().rarity(rarity));
        AbstractFirearmItem registered = Registry.register(Registries.ITEM, new Identifier(IronAndWyrmMod.MOD_ID, name), item);
        ALL_ITEMS.add(registered);
        ALL_FIREARMS.add(registered);
        return registered;
    }

    public static List<Item> getAll() {
        return Collections.unmodifiableList(ALL_ITEMS);
    }

    public static List<AbstractFirearmItem> getAllFirearms() {
        return Collections.unmodifiableList(ALL_FIREARMS);
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered {} items ({} firearms) for {}",
            ALL_ITEMS.size(), ALL_FIREARMS.size(), IronAndWyrmMod.MOD_ID);
    }
}
