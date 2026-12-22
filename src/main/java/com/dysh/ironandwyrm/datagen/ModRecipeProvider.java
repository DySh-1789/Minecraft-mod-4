package com.dysh.ironandwyrm.datagen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.CookingRecipeJsonBuilder;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

import java.util.List;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricDataOutput output) {
        super(output);
    }

    private static Identifier modId(String path) {
        return new Identifier(IronAndWyrmMod.MOD_ID, path);
    }

    private static void offerModSmeltingAndBlasting(
        RecipeExporter exporter,
        List<ItemConvertible> inputs,
        ItemConvertible output,
        float xp,
        String group
    ) {
        for (ItemConvertible input : inputs) {
            String inName = getItemPath(input);
            String outName = getItemPath(output);
            CookingRecipeJsonBuilder.createSmelting(Ingredient.ofItems(input), RecipeCategory.MISC, output, xp, 200)
                .group(group)
                .criterion(hasItem(input), conditionsFromItem(input))
                .offerTo(exporter, modId(outName + "_from_smelting_" + inName));
            CookingRecipeJsonBuilder.createBlasting(Ingredient.ofItems(input), RecipeCategory.MISC, output, xp, 100)
                .group(group)
                .criterion(hasItem(input), conditionsFromItem(input))
                .offerTo(exporter, modId(outName + "_from_blasting_" + inName));
        }
    }

    private static void offerModCompacting(RecipeExporter exporter, ItemConvertible unit, ItemConvertible block) {
        String unitName = getItemPath(unit);
        String blockName = getItemPath(block);
        ShapedRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, block)
            .pattern("###")
            .pattern("###")
            .pattern("###")
            .input('#', unit)
            .criterion(hasItem(unit), conditionsFromItem(unit))
            .offerTo(exporter, modId(blockName));

        ShapelessRecipeJsonBuilder.create(RecipeCategory.MISC, unit, 9)
            .input(block)
            .criterion(hasItem(block), conditionsFromItem(block))
            .offerTo(exporter, modId(unitName + "_from_" + blockName));
    }

    @Override
    public void generate(RecipeExporter exporter) {
        List<ItemConvertible> tungstenSmeltables = List.of(
            ModItems.RAW_TUNGSTEN, ModBlocks.TUNGSTEN_ORE, ModBlocks.DEEPSLATE_TUNGSTEN_ORE
        );
        List<ItemConvertible> mythrilSmeltables = List.of(
            ModItems.RAW_MYTHRIL, ModBlocks.MYTHRIL_ORE, ModBlocks.DEEPSLATE_MYTHRIL_ORE
        );

        offerModSmeltingAndBlasting(exporter, tungstenSmeltables, ModItems.TUNGSTEN_INGOT, 1.0f, "tungsten");
        offerModSmeltingAndBlasting(exporter, mythrilSmeltables, ModItems.MYTHRIL_INGOT, 1.5f, "mythril");

        offerModCompacting(exporter, ModItems.SULFUR, ModBlocks.SULFUR_BLOCK);
        offerModCompacting(exporter, ModItems.TUNGSTEN_INGOT, ModBlocks.TUNGSTEN_BLOCK);
        offerModCompacting(exporter, ModItems.MYTHRIL_INGOT, ModBlocks.MYTHRIL_BLOCK);
        offerModCompacting(exporter, ModItems.MANA_CRYSTAL, ModBlocks.MANA_CRYSTAL_BLOCK);

        // Gunsmith Bench (Tier 1-2 crafting station)
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, ModBlocks.GUNSMITH_BENCH)
            .pattern("III")
            .pattern("PCP")
            .pattern("P P")
            .input('I', Items.IRON_INGOT)
            .input('P', ItemTags.PLANKS)
            .input('C', Items.CRAFTING_TABLE)
            .criterion(hasItem(Items.IRON_INGOT), conditionsFromItem(Items.IRON_INGOT))
            .offerTo(exporter, modId("gunsmith_bench"));

        // Fabricator (Tier 3 crafting station) - uses CRUDE_OIL instead of POLYMER to break the softlock cycle!
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, ModBlocks.FABRICATOR)
            .pattern("TTT")
            .pattern("RGR")
            .pattern("TOT")
            .input('T', ModItems.TUNGSTEN_INGOT)
            .input('R', Items.REDSTONE_BLOCK)
            .input('G', ModBlocks.GUNSMITH_BENCH)
            .input('O', ModItems.CRUDE_OIL)
            .criterion(hasItem(ModItems.TUNGSTEN_INGOT), conditionsFromItem(ModItems.TUNGSTEN_INGOT))
            .offerTo(exporter, modId("fabricator"));

        // Stage 3 wood planks recipes
        ShapelessRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SILVERWOOD_PLANKS, 4)
            .input(ModBlocks.SILVERWOOD_LOG)
            .criterion(hasItem(ModBlocks.SILVERWOOD_LOG), conditionsFromItem(ModBlocks.SILVERWOOD_LOG))
            .offerTo(exporter, modId("silverwood_planks"));

        ShapelessRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHARRED_PLANKS, 4)
            .input(ModBlocks.CHARRED_LOG)
            .criterion(hasItem(ModBlocks.CHARRED_LOG), conditionsFromItem(ModBlocks.CHARRED_LOG))
            .offerTo(exporter, modId("charred_planks"));
    }
}
