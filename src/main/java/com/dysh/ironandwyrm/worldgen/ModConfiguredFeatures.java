package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.worldgen.feature.ModFeatures;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.structure.rule.BlockMatchRuleTest;
import net.minecraft.structure.rule.RuleTest;
import net.minecraft.structure.rule.TagMatchRuleTest;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FeatureConfig;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.feature.TreeFeatureConfig;
import net.minecraft.world.gen.feature.size.TwoLayersFeatureSize;
import net.minecraft.world.gen.foliage.BlobFoliagePlacer;
import net.minecraft.world.gen.foliage.LargeOakFoliagePlacer;
import net.minecraft.world.gen.stateprovider.BlockStateProvider;
import net.minecraft.world.gen.trunk.LargeOakTrunkPlacer;
import net.minecraft.world.gen.trunk.StraightTrunkPlacer;

import java.util.List;

public final class ModConfiguredFeatures {
    // Ores
    public static final RegistryKey<ConfiguredFeature<?, ?>> SULFUR_ORE_KEY = key("sulfur_ore");
    public static final RegistryKey<ConfiguredFeature<?, ?>> SALTPETER_ORE_KEY = key("saltpeter_ore");
    public static final RegistryKey<ConfiguredFeature<?, ?>> OIL_SHALE_ORE_KEY = key("oil_shale_ore");
    public static final RegistryKey<ConfiguredFeature<?, ?>> TUNGSTEN_ORE_KEY = key("tungsten_ore");
    public static final RegistryKey<ConfiguredFeature<?, ?>> MYTHRIL_ORE_KEY = key("mythril_ore");
    public static final RegistryKey<ConfiguredFeature<?, ?>> MANA_CRYSTAL_ORE_KEY = key("mana_crystal_ore");

    // Trees
    public static final RegistryKey<ConfiguredFeature<?, ?>> SILVERWOOD_TREE_KEY = key("silverwood_tree");
    public static final RegistryKey<ConfiguredFeature<?, ?>> CHARRED_TREE_KEY = key("charred_tree");

    // Custom Landmarks
    public static final RegistryKey<ConfiguredFeature<?, ?>> VOLCANIC_SPIRE_KEY = key("volcanic_spire");
    public static final RegistryKey<ConfiguredFeature<?, ?>> MANA_CRYSTAL_SPIRE_KEY = key("mana_crystal_spire");
    public static final RegistryKey<ConfiguredFeature<?, ?>> DRAGON_NEST_MOUND_KEY = key("dragon_nest_mound");

    private ModConfiguredFeatures() {
    }

    public static RegistryKey<ConfiguredFeature<?, ?>> key(String name) {
        return RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, new Identifier(IronAndWyrmMod.MOD_ID, name));
    }

    public static void bootstrap(Registerable<ConfiguredFeature<?, ?>> ctx) {
        RuleTest stoneReplaceables = new TagMatchRuleTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchRuleTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest basaltReplaceable = new BlockMatchRuleTest(Blocks.BASALT);

        register(ctx, SULFUR_ORE_KEY, Feature.ORE, new OreFeatureConfig(List.of(
            OreFeatureConfig.createTarget(stoneReplaceables, ModBlocks.SULFUR_ORE.getDefaultState()),
            OreFeatureConfig.createTarget(deepslateReplaceables, ModBlocks.DEEPSLATE_SULFUR_ORE.getDefaultState()),
            OreFeatureConfig.createTarget(basaltReplaceable, ModBlocks.SULFUR_ORE.getDefaultState())
        ), 9));

        register(ctx, SALTPETER_ORE_KEY, Feature.ORE, new OreFeatureConfig(List.of(
            OreFeatureConfig.createTarget(stoneReplaceables, ModBlocks.SALTPETER_ORE.getDefaultState()),
            OreFeatureConfig.createTarget(deepslateReplaceables, ModBlocks.DEEPSLATE_SALTPETER_ORE.getDefaultState())
        ), 10));

        register(ctx, OIL_SHALE_ORE_KEY, Feature.ORE, new OreFeatureConfig(List.of(
            OreFeatureConfig.createTarget(stoneReplaceables, ModBlocks.OIL_SHALE_ORE.getDefaultState()),
            OreFeatureConfig.createTarget(deepslateReplaceables, ModBlocks.DEEPSLATE_OIL_SHALE_ORE.getDefaultState())
        ), 8));

        register(ctx, TUNGSTEN_ORE_KEY, Feature.ORE, new OreFeatureConfig(List.of(
            OreFeatureConfig.createTarget(stoneReplaceables, ModBlocks.TUNGSTEN_ORE.getDefaultState()),
            OreFeatureConfig.createTarget(deepslateReplaceables, ModBlocks.DEEPSLATE_TUNGSTEN_ORE.getDefaultState())
        ), 6));

        register(ctx, MYTHRIL_ORE_KEY, Feature.ORE, new OreFeatureConfig(List.of(
            OreFeatureConfig.createTarget(stoneReplaceables, ModBlocks.MYTHRIL_ORE.getDefaultState()),
            OreFeatureConfig.createTarget(deepslateReplaceables, ModBlocks.DEEPSLATE_MYTHRIL_ORE.getDefaultState())
        ), 5));

        register(ctx, MANA_CRYSTAL_ORE_KEY, Feature.ORE, new OreFeatureConfig(List.of(
            OreFeatureConfig.createTarget(stoneReplaceables, ModBlocks.MANA_CRYSTAL_CLUSTER.getDefaultState()),
            OreFeatureConfig.createTarget(deepslateReplaceables, ModBlocks.MANA_CRYSTAL_CLUSTER.getDefaultState())
        ), 5));

        // Giant Elven Silverwood tree
        register(ctx, SILVERWOOD_TREE_KEY, Feature.TREE, new TreeFeatureConfig.Builder(
            BlockStateProvider.of(ModBlocks.SILVERWOOD_LOG),
            new LargeOakTrunkPlacer(8, 6, 2),
            BlockStateProvider.of(ModBlocks.SILVERWOOD_LEAVES),
            new LargeOakFoliagePlacer(ConstantIntProvider.create(3), ConstantIntProvider.create(2), 4),
            new TwoLayersFeatureSize(1, 0, 2)
        ).ignoreVines().build());

        // Sparse Orcish Charred tree
        register(ctx, CHARRED_TREE_KEY, Feature.TREE, new TreeFeatureConfig.Builder(
            BlockStateProvider.of(ModBlocks.CHARRED_LOG),
            new StraightTrunkPlacer(5, 3, 1),
            BlockStateProvider.of(ModBlocks.CHARRED_LEAVES),
            new BlobFoliagePlacer(ConstantIntProvider.create(2), ConstantIntProvider.create(0), 2),
            new TwoLayersFeatureSize(1, 0, 1)
        ).ignoreVines().build());

        // Custom landmarks
        register(ctx, VOLCANIC_SPIRE_KEY, ModFeatures.VOLCANIC_SPIRE, DefaultFeatureConfig.INSTANCE);
        register(ctx, MANA_CRYSTAL_SPIRE_KEY, ModFeatures.MANA_CRYSTAL_SPIRE, DefaultFeatureConfig.INSTANCE);
        register(ctx, DRAGON_NEST_MOUND_KEY, ModFeatures.DRAGON_NEST_MOUND, DefaultFeatureConfig.INSTANCE);
    }

    private static <FC extends FeatureConfig, F extends Feature<FC>> void register(
        Registerable<ConfiguredFeature<?, ?>> ctx,
        RegistryKey<ConfiguredFeature<?, ?>> key,
        F feature,
        FC config
    ) {
        ctx.register(key, new ConfiguredFeature<>(feature, config));
    }
}
