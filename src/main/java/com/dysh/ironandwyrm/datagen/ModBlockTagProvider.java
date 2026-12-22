package com.dysh.ironandwyrm.datagen;

import com.dysh.ironandwyrm.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagProvider.BlockTagProvider {
    public ModBlockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup arg) {
        getOrCreateTagBuilder(BlockTags.PICKAXE_MINEABLE)
            .add(ModBlocks.SULFUR_ORE)
            .add(ModBlocks.DEEPSLATE_SULFUR_ORE)
            .add(ModBlocks.SALTPETER_ORE)
            .add(ModBlocks.DEEPSLATE_SALTPETER_ORE)
            .add(ModBlocks.OIL_SHALE_ORE)
            .add(ModBlocks.DEEPSLATE_OIL_SHALE_ORE)
            .add(ModBlocks.TUNGSTEN_ORE)
            .add(ModBlocks.DEEPSLATE_TUNGSTEN_ORE)
            .add(ModBlocks.MYTHRIL_ORE)
            .add(ModBlocks.DEEPSLATE_MYTHRIL_ORE)
            .add(ModBlocks.SULFUR_BLOCK)
            .add(ModBlocks.TUNGSTEN_BLOCK)
            .add(ModBlocks.MYTHRIL_BLOCK)
            .add(ModBlocks.MANA_CRYSTAL_BLOCK)
            .add(ModBlocks.MANA_CRYSTAL_CLUSTER)
            .add(ModBlocks.GUNSMITH_BENCH)
            .add(ModBlocks.FABRICATOR)
            .add(ModBlocks.ARCANE_REPLICATOR)
            .add(ModBlocks.AUTO_TURRET);

        getOrCreateTagBuilder(BlockTags.NEEDS_STONE_TOOL)
            .add(ModBlocks.SULFUR_ORE)
            .add(ModBlocks.DEEPSLATE_SULFUR_ORE)
            .add(ModBlocks.SALTPETER_ORE)
            .add(ModBlocks.DEEPSLATE_SALTPETER_ORE)
            .add(ModBlocks.OIL_SHALE_ORE)
            .add(ModBlocks.DEEPSLATE_OIL_SHALE_ORE)
            .add(ModBlocks.SULFUR_BLOCK)
            .add(ModBlocks.GUNSMITH_BENCH);

        getOrCreateTagBuilder(BlockTags.NEEDS_IRON_TOOL)
            .add(ModBlocks.TUNGSTEN_ORE)
            .add(ModBlocks.DEEPSLATE_TUNGSTEN_ORE)
            .add(ModBlocks.TUNGSTEN_BLOCK)
            .add(ModBlocks.MANA_CRYSTAL_BLOCK)
            .add(ModBlocks.MANA_CRYSTAL_CLUSTER)
            .add(ModBlocks.FABRICATOR)
            .add(ModBlocks.AUTO_TURRET);

        getOrCreateTagBuilder(BlockTags.NEEDS_DIAMOND_TOOL)
            .add(ModBlocks.MYTHRIL_ORE)
            .add(ModBlocks.DEEPSLATE_MYTHRIL_ORE)
            .add(ModBlocks.MYTHRIL_BLOCK)
            .add(ModBlocks.ARCANE_REPLICATOR);

        getOrCreateTagBuilder(BlockTags.PICKAXE_MINEABLE)
            .add(ModBlocks.FROSTED_SLATE_BLOCK);

        getOrCreateTagBuilder(BlockTags.SHOVEL_MINEABLE)
            .add(ModBlocks.VOLCANIC_ASH_BLOCK)
            .add(ModBlocks.SCORCHED_EARTH_BLOCK)
            .add(ModBlocks.ARCANE_TURF_BLOCK);

        getOrCreateTagBuilder(BlockTags.AXE_MINEABLE)
            .add(ModBlocks.SILVERWOOD_LOG)
            .add(ModBlocks.SILVERWOOD_PLANKS)
            .add(ModBlocks.CHARRED_LOG)
            .add(ModBlocks.CHARRED_PLANKS);

        getOrCreateTagBuilder(BlockTags.LOGS_THAT_BURN)
            .add(ModBlocks.SILVERWOOD_LOG)
            .add(ModBlocks.CHARRED_LOG);

        getOrCreateTagBuilder(BlockTags.PLANKS)
            .add(ModBlocks.SILVERWOOD_PLANKS)
            .add(ModBlocks.CHARRED_PLANKS);

        getOrCreateTagBuilder(BlockTags.LEAVES)
            .add(ModBlocks.SILVERWOOD_LEAVES)
            .add(ModBlocks.CHARRED_LEAVES);

        getOrCreateTagBuilder(BlockTags.DIRT)
            .add(ModBlocks.ELVEN_MOSS_BLOCK)
            .add(ModBlocks.SCORCHED_EARTH_BLOCK)
            .add(ModBlocks.ARCANE_TURF_BLOCK);

        getOrCreateTagBuilder(BlockTags.SAPLINGS)
            .add(ModBlocks.SILVERWOOD_SAPLING)
            .add(ModBlocks.CHARRED_SAPLING);

        getOrCreateTagBuilder(BlockTags.HOE_MINEABLE)
            .add(ModBlocks.ELVEN_MOSS_BLOCK)
            .add(ModBlocks.SILVERWOOD_LEAVES)
            .add(ModBlocks.CHARRED_LEAVES);
    }
}
