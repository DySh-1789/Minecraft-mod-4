package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

/**
 * Temporary Tier 4 boss progression bridge until Stage 4 Dragons are implemented.
 * Grants Dragon Hearts from the Ender Dragon and Wither so Mythril Railgun and
 * Wyrm Plasma Cannon are obtainable in survival without softlocking.
 */
public final class ModLootModifiers {
    private static final Identifier ENDER_DRAGON_LOOT = EntityType.ENDER_DRAGON.getLootTableId();
    private static final Identifier WITHER_LOOT = EntityType.WITHER.getLootTableId();

    private ModLootModifiers() {
    }

    public static void register() {
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            if (!source.isBuiltin()) {
                return;
            }
            if (ENDER_DRAGON_LOOT.equals(id)) {
                tableBuilder.pool(LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .with(ItemEntry.builder(ModItems.STORM_DRAGON_HEART))
                    .with(ItemEntry.builder(ModItems.FIRE_DRAGON_HEART))
                    .with(ItemEntry.builder(ModItems.ICE_DRAGON_HEART)));
            } else if (WITHER_LOOT.equals(id)) {
                tableBuilder.pool(LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .with(ItemEntry.builder(ModItems.FIRE_DRAGON_HEART)));
            }
        });
        IronAndWyrmMod.LOGGER.debug("Registered temporary Dragon Heart boss drops for {}", IronAndWyrmMod.MOD_ID);
    }
}
