package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModBlockEntities {
    public static final BlockEntityType<CraftingStationBlockEntity> CRAFTING_STATION = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "crafting_station"),
        FabricBlockEntityTypeBuilder.create(
            CraftingStationBlockEntity::new,
            ModBlocks.GUNSMITH_BENCH,
            ModBlocks.FABRICATOR,
            ModBlocks.ARCANE_REPLICATOR
        ).build()
    );

    public static final BlockEntityType<com.dysh.ironandwyrm.block.entity.AutoTurretBlockEntity> AUTO_TURRET = Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "auto_turret"),
        FabricBlockEntityTypeBuilder.create(
            com.dysh.ironandwyrm.block.entity.AutoTurretBlockEntity::new,
            ModBlocks.AUTO_TURRET
        ).build()
    );

    private ModBlockEntities() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered block entities for {}", IronAndWyrmMod.MOD_ID);
    }
}
