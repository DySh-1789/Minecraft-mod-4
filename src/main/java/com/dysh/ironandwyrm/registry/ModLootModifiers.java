package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

/**
 * Optional cross-dimension boss bonus drops for Dragon Hearts (since Stage 4 elemental dragons
 * now drop guaranteed Scales and Hearts upon defeat).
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
                    .conditionally(net.minecraft.loot.condition.KilledByPlayerLootCondition.builder())
                    .conditionally(net.minecraft.loot.condition.RandomChanceLootCondition.builder(0.5f))
                    .with(ItemEntry.builder(ModItems.STORM_DRAGON_HEART))
                    .with(ItemEntry.builder(ModItems.FIRE_DRAGON_HEART))
                    .with(ItemEntry.builder(ModItems.ICE_DRAGON_HEART)));
            } else if (WITHER_LOOT.equals(id)) {
                tableBuilder.pool(LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .conditionally(net.minecraft.loot.condition.KilledByPlayerLootCondition.builder())
                    .conditionally(net.minecraft.loot.condition.RandomChanceLootCondition.builder(0.35f))
                    .with(ItemEntry.builder(ModItems.FIRE_DRAGON_HEART)));
            }
        });
        IronAndWyrmMod.LOGGER.debug("Registered optional cross-dimension Dragon Heart drops for {}", IronAndWyrmMod.MOD_ID);
    }
}
