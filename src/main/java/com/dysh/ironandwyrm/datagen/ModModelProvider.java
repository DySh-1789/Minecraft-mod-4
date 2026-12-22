package com.dysh.ironandwyrm.datagen;

import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.Block;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.BlockStateVariant;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.Models;
import net.minecraft.data.client.TextureKey;
import net.minecraft.data.client.TextureMap;
import net.minecraft.data.client.VariantSettings;
import net.minecraft.data.client.VariantsBlockStateSupplier;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator gen) {
        gen.registerSimpleCubeAll(ModBlocks.SULFUR_ORE);
        gen.registerSimpleCubeAll(ModBlocks.DEEPSLATE_SULFUR_ORE);
        gen.registerSimpleCubeAll(ModBlocks.SALTPETER_ORE);
        gen.registerSimpleCubeAll(ModBlocks.DEEPSLATE_SALTPETER_ORE);
        gen.registerSimpleCubeAll(ModBlocks.OIL_SHALE_ORE);
        gen.registerSimpleCubeAll(ModBlocks.DEEPSLATE_OIL_SHALE_ORE);
        gen.registerSimpleCubeAll(ModBlocks.TUNGSTEN_ORE);
        gen.registerSimpleCubeAll(ModBlocks.DEEPSLATE_TUNGSTEN_ORE);
        gen.registerSimpleCubeAll(ModBlocks.MYTHRIL_ORE);
        gen.registerSimpleCubeAll(ModBlocks.DEEPSLATE_MYTHRIL_ORE);

        gen.registerSimpleCubeAll(ModBlocks.SULFUR_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.TUNGSTEN_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.MYTHRIL_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.MANA_CRYSTAL_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.MANA_CRYSTAL_CLUSTER);

        registerStation(gen, ModBlocks.GUNSMITH_BENCH);
        registerStation(gen, ModBlocks.FABRICATOR);
        registerStation(gen, ModBlocks.ARCANE_REPLICATOR);

        // Stage 3 flora & worldgen terrain blocks
        gen.registerLog(ModBlocks.SILVERWOOD_LOG).log(ModBlocks.SILVERWOOD_LOG);
        gen.registerSimpleCubeAll(ModBlocks.SILVERWOOD_PLANKS);
        gen.registerSimpleCubeAll(ModBlocks.SILVERWOOD_LEAVES);
        gen.registerTintableCross(ModBlocks.SILVERWOOD_SAPLING, BlockStateModelGenerator.TintType.NOT_TINTED);

        gen.registerLog(ModBlocks.CHARRED_LOG).log(ModBlocks.CHARRED_LOG);
        gen.registerSimpleCubeAll(ModBlocks.CHARRED_PLANKS);
        gen.registerSimpleCubeAll(ModBlocks.CHARRED_LEAVES);
        gen.registerTintableCross(ModBlocks.CHARRED_SAPLING, BlockStateModelGenerator.TintType.NOT_TINTED);

        gen.registerSimpleCubeAll(ModBlocks.ELVEN_MOSS_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.VOLCANIC_ASH_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.SCORCHED_EARTH_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.ARCANE_TURF_BLOCK);
        gen.registerSimpleCubeAll(ModBlocks.FROSTED_SLATE_BLOCK);
    }

    private static void registerStation(BlockStateModelGenerator gen, Block block) {
        TextureMap textures = new TextureMap()
            .put(TextureKey.TOP, TextureMap.getSubId(block, "_top"))
            .put(TextureKey.SIDE, TextureMap.getSubId(block, "_side"))
            .put(TextureKey.FRONT, TextureMap.getSubId(block, "_front"));
        Identifier modelId = Models.ORIENTABLE.upload(block, textures, gen.modelCollector);
        gen.blockStateCollector.accept(
            VariantsBlockStateSupplier.create(block, BlockStateVariant.create().put(VariantSettings.MODEL, modelId))
                .coordinate(BlockStateModelGenerator.createNorthDefaultHorizontalRotationStates())
        );
    }

    @Override
    public void generateItemModels(ItemModelGenerator gen) {
        net.minecraft.data.client.Model spawnEggModel = new net.minecraft.data.client.Model(
            java.util.Optional.of(new Identifier("minecraft", "item/template_spawn_egg")),
            java.util.Optional.empty()
        );
        for (Item item : ModItems.getAll()) {
            if (item instanceof com.dysh.ironandwyrm.weapon.AbstractFirearmItem) {
                continue; // GeckoLib 3D item models use custom builtin/entity JSONs
            }
            if (item instanceof net.minecraft.item.SpawnEggItem) {
                gen.register(item, spawnEggModel);
                continue;
            }
            gen.register(item, Models.GENERATED);
        }
    }
}
