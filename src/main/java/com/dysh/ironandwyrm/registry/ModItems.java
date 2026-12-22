package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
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

    private ModItems() {
    }

    private static Item register(String name, Item item) {
        Item registered = Registry.register(Registries.ITEM, new Identifier(IronAndWyrmMod.MOD_ID, name), item);
        ALL_ITEMS.add(registered);
        return registered;
    }

    public static List<Item> getAll() {
        return Collections.unmodifiableList(ALL_ITEMS);
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered {} items for {}", ALL_ITEMS.size(), IronAndWyrmMod.MOD_ID);
    }
}
