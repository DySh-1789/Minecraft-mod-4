package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModBlocks;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.YOffset;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.PlacedFeatures;
import net.minecraft.world.gen.feature.VegetationPlacedFeatures;
import net.minecraft.world.gen.placementmodifier.BiomePlacementModifier;
import net.minecraft.world.gen.placementmodifier.CountPlacementModifier;
import net.minecraft.world.gen.placementmodifier.HeightRangePlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.RarityFilterPlacementModifier;
import net.minecraft.world.gen.placementmodifier.SquarePlacementModifier;

import java.util.List;

public final class ModPlacedFeatures {
    // Base Overworld ore placements
    public static final RegistryKey<PlacedFeature> SULFUR_ORE_PLACED = key("sulfur_ore_placed");
    public static final RegistryKey<PlacedFeature> SALTPETER_ORE_PLACED = key("saltpeter_ore_placed");
    public static final RegistryKey<PlacedFeature> OIL_SHALE_ORE_PLACED = key("oil_shale_ore_placed");
    public static final RegistryKey<PlacedFeature> TUNGSTEN_ORE_PLACED = key("tungsten_ore_placed");
    public static final RegistryKey<PlacedFeature> MYTHRIL_ORE_PLACED = key("mythril_ore_placed");
    public static final RegistryKey<PlacedFeature> MANA_CRYSTAL_ORE_PLACED = key("mana_crystal_ore_placed");

    // Rich biome-specific veins
    public static final RegistryKey<PlacedFeature> SULFUR_ORE_RICH = key("sulfur_ore_rich");
    public static final RegistryKey<PlacedFeature> SALTPETER_ORE_RICH = key("saltpeter_ore_rich");
    public static final RegistryKey<PlacedFeature> OIL_SHALE_ORE_RICH = key("oil_shale_ore_rich");
    public static final RegistryKey<PlacedFeature> TUNGSTEN_ORE_RICH = key("tungsten_ore_rich");
    public static final RegistryKey<PlacedFeature> MYTHRIL_ORE_RICH = key("mythril_ore_rich");
    public static final RegistryKey<PlacedFeature> MANA_CRYSTAL_ORE_RICH = key("mana_crystal_ore_rich");

    // Trees & Custom Landmarks
    public static final RegistryKey<PlacedFeature> SILVERWOOD_TREE_PLACED = key("silverwood_tree_placed");
    public static final RegistryKey<PlacedFeature> CHARRED_TREE_PLACED = key("charred_tree_placed");
    public static final RegistryKey<PlacedFeature> VOLCANIC_SPIRE_PLACED = key("volcanic_spire_placed");
    public static final RegistryKey<PlacedFeature> MANA_CRYSTAL_SPIRE_PLACED = key("mana_crystal_spire_placed");
    public static final RegistryKey<PlacedFeature> DRAGON_NEST_MOUND_PLACED = key("dragon_nest_mound_placed");

    private ModPlacedFeatures() {
    }

    public static RegistryKey<PlacedFeature> key(String name) {
        return RegistryKey.of(RegistryKeys.PLACED_FEATURE, new Identifier(IronAndWyrmMod.MOD_ID, name));
    }

    public static void bootstrap(Registerable<PlacedFeature> ctx) {
        RegistryEntryLookup<ConfiguredFeature<?, ?>> configured = ctx.getRegistryLookup(RegistryKeys.CONFIGURED_FEATURE);

        // Vanilla Overworld base ore placements
        register(ctx, SULFUR_ORE_PLACED, configured.getOrThrow(ModConfiguredFeatures.SULFUR_ORE_KEY),
            oreModifiers(8, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-48), YOffset.fixed(64))));
        register(ctx, SALTPETER_ORE_PLACED, configured.getOrThrow(ModConfiguredFeatures.SALTPETER_ORE_KEY),
            oreModifiers(9, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-24), YOffset.fixed(96))));
        register(ctx, OIL_SHALE_ORE_PLACED, configured.getOrThrow(ModConfiguredFeatures.OIL_SHALE_ORE_KEY),
            oreModifiers(5, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-60), YOffset.fixed(28))));
        register(ctx, TUNGSTEN_ORE_PLACED, configured.getOrThrow(ModConfiguredFeatures.TUNGSTEN_ORE_KEY),
            oreModifiers(4, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-64), YOffset.fixed(16))));
        register(ctx, MYTHRIL_ORE_PLACED, configured.getOrThrow(ModConfiguredFeatures.MYTHRIL_ORE_KEY),
            oreModifiers(3, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-64), YOffset.fixed(-8))));
        register(ctx, MANA_CRYSTAL_ORE_PLACED, configured.getOrThrow(ModConfiguredFeatures.MANA_CRYSTAL_ORE_KEY),
            oreModifiers(3, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-32), YOffset.fixed(48))));

        // Extra-rich biome veins
        register(ctx, SULFUR_ORE_RICH, configured.getOrThrow(ModConfiguredFeatures.SULFUR_ORE_KEY),
            oreModifiers(16, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-32), YOffset.fixed(128))));
        register(ctx, SALTPETER_ORE_RICH, configured.getOrThrow(ModConfiguredFeatures.SALTPETER_ORE_KEY),
            oreModifiers(14, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-16), YOffset.fixed(108))));
        register(ctx, OIL_SHALE_ORE_RICH, configured.getOrThrow(ModConfiguredFeatures.OIL_SHALE_ORE_KEY),
            oreModifiers(12, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-56), YOffset.fixed(56))));
        register(ctx, TUNGSTEN_ORE_RICH, configured.getOrThrow(ModConfiguredFeatures.TUNGSTEN_ORE_KEY),
            oreModifiers(10, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-48), YOffset.fixed(110))));
        register(ctx, MYTHRIL_ORE_RICH, configured.getOrThrow(ModConfiguredFeatures.MYTHRIL_ORE_KEY),
            oreModifiers(9, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-64), YOffset.fixed(32))));
        register(ctx, MANA_CRYSTAL_ORE_RICH, configured.getOrThrow(ModConfiguredFeatures.MANA_CRYSTAL_ORE_KEY),
            oreModifiers(8, HeightRangePlacementModifier.trapezoid(YOffset.fixed(-16), YOffset.fixed(96))));

        // Trees
        register(ctx, SILVERWOOD_TREE_PLACED, configured.getOrThrow(ModConfiguredFeatures.SILVERWOOD_TREE_KEY),
            VegetationPlacedFeatures.treeModifiersWithWouldSurvive(
                PlacedFeatures.createCountExtraModifier(6, 0.2f, 2),
                ModBlocks.SILVERWOOD_SAPLING
            ));

        register(ctx, CHARRED_TREE_PLACED, configured.getOrThrow(ModConfiguredFeatures.CHARRED_TREE_KEY),
            VegetationPlacedFeatures.treeModifiersWithWouldSurvive(
                PlacedFeatures.createCountExtraModifier(1, 0.25f, 1),
                ModBlocks.CHARRED_SAPLING
            ));

        // Custom Landmarks
        register(ctx, VOLCANIC_SPIRE_PLACED, configured.getOrThrow(ModConfiguredFeatures.VOLCANIC_SPIRE_KEY), List.of(
            RarityFilterPlacementModifier.of(5),
            SquarePlacementModifier.of(),
            PlacedFeatures.WORLD_SURFACE_WG_HEIGHTMAP,
            BiomePlacementModifier.of()
        ));

        register(ctx, MANA_CRYSTAL_SPIRE_PLACED, configured.getOrThrow(ModConfiguredFeatures.MANA_CRYSTAL_SPIRE_KEY), List.of(
            RarityFilterPlacementModifier.of(6),
            SquarePlacementModifier.of(),
            PlacedFeatures.WORLD_SURFACE_WG_HEIGHTMAP,
            BiomePlacementModifier.of()
        ));

        register(ctx, DRAGON_NEST_MOUND_PLACED, configured.getOrThrow(ModConfiguredFeatures.DRAGON_NEST_MOUND_KEY), List.of(
            RarityFilterPlacementModifier.of(48),
            SquarePlacementModifier.of(),
            PlacedFeatures.WORLD_SURFACE_WG_HEIGHTMAP,
            BiomePlacementModifier.of()
        ));
    }

    private static List<PlacementModifier> oreModifiers(int count, PlacementModifier heightModifier) {
        return List.of(
            CountPlacementModifier.of(count),
            SquarePlacementModifier.of(),
            heightModifier,
            BiomePlacementModifier.of()
        );
    }

    private static void register(
        Registerable<PlacedFeature> ctx,
        RegistryKey<PlacedFeature> key,
        RegistryEntry<ConfiguredFeature<?, ?>> feature,
        List<PlacementModifier> modifiers
    ) {
        ctx.register(key, new PlacedFeature(feature, List.copyOf(modifiers)));
    }
}
