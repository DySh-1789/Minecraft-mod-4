package com.dysh.ironandwyrm.datagen;

import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.tag.ItemTags;

import java.util.List;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generate(RecipeExporter exporter) {
        List<ItemConvertible> tungstenSmeltables = List.of(
            ModItems.RAW_TUNGSTEN, ModBlocks.TUNGSTEN_ORE, ModBlocks.DEEPSLATE_TUNGSTEN_ORE
        );
        List<ItemConvertible> mythrilSmeltables = List.of(
            ModItems.RAW_MYTHRIL, ModBlocks.MYTHRIL_ORE, ModBlocks.DEEPSLATE_MYTHRIL_ORE
        );

        offerSmelting(exporter, tungstenSmeltables, RecipeCategory.MISC, ModItems.TUNGSTEN_INGOT, 1.0f, 200, "tungsten");
        offerBlasting(exporter, tungstenSmeltables, RecipeCategory.MISC, ModItems.TUNGSTEN_INGOT, 1.0f, 100, "tungsten");

        offerSmelting(exporter, mythrilSmeltables, RecipeCategory.MISC, ModItems.MYTHRIL_INGOT, 1.5f, 200, "mythril");
        offerBlasting(exporter, mythrilSmeltables, RecipeCategory.MISC, ModItems.MYTHRIL_INGOT, 1.5f, 100, "mythril");

        offerReversibleCompactingRecipes(exporter, RecipeCategory.MISC, ModItems.SULFUR, RecipeCategory.BUILDING_BLOCKS, ModBlocks.SULFUR_BLOCK);
        offerReversibleCompactingRecipes(exporter, RecipeCategory.MISC, ModItems.TUNGSTEN_INGOT, RecipeCategory.BUILDING_BLOCKS, ModBlocks.TUNGSTEN_BLOCK);
        offerReversibleCompactingRecipes(exporter, RecipeCategory.MISC, ModItems.MYTHRIL_INGOT, RecipeCategory.BUILDING_BLOCKS, ModBlocks.MYTHRIL_BLOCK);
        offerReversibleCompactingRecipes(exporter, RecipeCategory.MISC, ModItems.MANA_CRYSTAL, RecipeCategory.BUILDING_BLOCKS, ModBlocks.MANA_CRYSTAL_BLOCK);

        // Gunsmith Bench (Tier 1-2 crafting station)
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, ModBlocks.GUNSMITH_BENCH)
            .pattern("III")
            .pattern("PCP")
            .pattern("P P")
            .input('I', Items.IRON_INGOT)
            .input('P', ItemTags.PLANKS)
            .input('C', Items.CRAFTING_TABLE)
            .criterion(hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
            .offerTo(exporter);

        // Fabricator (Tier 3 crafting station)
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, ModBlocks.FABRICATOR)
            .pattern("TTT")
            .pattern("RGR")
            .pattern("TPT")
            .input('T', ModItems.TUNGSTEN_INGOT)
            .input('R', Items.REDSTONE_BLOCK)
            .input('G', ModBlocks.GUNSMITH_BENCH)
            .input('P', ModItems.POLYMER)
            .criterion(hasItem(ModItems.TUNGSTEN_INGOT), conditionsFromItem(ModItems.TUNGSTEN_INGOT))
            .offerTo(exporter);

        // Stage 3 wood planks recipes
        net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SILVERWOOD_PLANKS, 4)
            .input(ModBlocks.SILVERWOOD_LOG)
            .criterion(hasItem(ModBlocks.SILVERWOOD_LOG), conditionsFromItem(ModBlocks.SILVERWOOD_LOG))
            .offerTo(exporter);

        net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHARRED_PLANKS, 4)
            .input(ModBlocks.CHARRED_LOG)
            .criterion(hasItem(ModBlocks.CHARRED_LOG), conditionsFromItem(ModBlocks.CHARRED_LOG))
            .offerTo(exporter);
    }
}
