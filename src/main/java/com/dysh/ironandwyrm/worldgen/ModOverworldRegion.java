package com.dysh.ironandwyrm.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import terrablender.api.ParameterUtils;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.VanillaParameterOverlayBuilder;

import java.util.function.Consumer;

/**
 * TerraBlender Overworld region integrating all 6 Iron & Wyrm fantasy biomes
 * into natural, compatible climate niches without breaking vanilla or other mods.
 */
public class ModOverworldRegion extends Region {
    public ModOverworldRegion(Identifier name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> mapper) {
        VanillaParameterOverlayBuilder builder = new VanillaParameterOverlayBuilder();

        // Elven Silverwood: temperate & humid inland forests
        new ParameterUtils.ParameterPointListBuilder()
            .temperature(ParameterUtils.Temperature.COOL, ParameterUtils.Temperature.NEUTRAL)
            .humidity(ParameterUtils.Humidity.WET, ParameterUtils.Humidity.HUMID)
            .continentalness(ParameterUtils.Continentalness.INLAND)
            .erosion(ParameterUtils.Erosion.EROSION_2, ParameterUtils.Erosion.EROSION_3)
            .depth(ParameterUtils.Depth.SURFACE, ParameterUtils.Depth.FLOOR)
            .weirdness(ParameterUtils.Weirdness.MID_SLICE_NORMAL_ASCENDING, ParameterUtils.Weirdness.MID_SLICE_NORMAL_DESCENDING)
            .build()
            .forEach(point -> builder.add(point, ModBiomes.ELVEN_SILVERWOOD));

        // Orcish Ash Badlands: hot & arid/dry inland plateaus
        new ParameterUtils.ParameterPointListBuilder()
            .temperature(ParameterUtils.Temperature.WARM, ParameterUtils.Temperature.HOT)
            .humidity(ParameterUtils.Humidity.ARID, ParameterUtils.Humidity.DRY)
            .continentalness(ParameterUtils.Continentalness.INLAND)
            .erosion(ParameterUtils.Erosion.EROSION_2, ParameterUtils.Erosion.EROSION_3)
            .depth(ParameterUtils.Depth.SURFACE, ParameterUtils.Depth.FLOOR)
            .weirdness(ParameterUtils.Weirdness.LOW_SLICE_NORMAL_DESCENDING, ParameterUtils.Weirdness.LOW_SLICE_VARIANT_ASCENDING)
            .build()
            .forEach(point -> builder.add(point, ModBiomes.ORCISH_BADLANDS));

        // Dragon Peaks: hot/warm high peaks (low erosion)
        new ParameterUtils.ParameterPointListBuilder()
            .temperature(ParameterUtils.Temperature.WARM, ParameterUtils.Temperature.HOT)
            .humidity(ParameterUtils.Humidity.ARID, ParameterUtils.Humidity.DRY, ParameterUtils.Humidity.NEUTRAL)
            .continentalness(ParameterUtils.Continentalness.MID_INLAND, ParameterUtils.Continentalness.FAR_INLAND)
            .erosion(ParameterUtils.Erosion.EROSION_0, ParameterUtils.Erosion.EROSION_1)
            .depth(ParameterUtils.Depth.SURFACE, ParameterUtils.Depth.FLOOR)
            .weirdness(ParameterUtils.Weirdness.PEAK_NORMAL, ParameterUtils.Weirdness.PEAK_VARIANT, ParameterUtils.Weirdness.HIGH_SLICE_NORMAL_ASCENDING)
            .build()
            .forEach(point -> builder.add(point, ModBiomes.DRAGON_PEAKS));

        // Frostwyrm Tundra: icy/frozen continental highlands & fjords
        new ParameterUtils.ParameterPointListBuilder()
            .temperature(ParameterUtils.Temperature.ICY, ParameterUtils.Temperature.FROZEN)
            .humidity(ParameterUtils.Humidity.NEUTRAL, ParameterUtils.Humidity.WET)
            .continentalness(ParameterUtils.Continentalness.INLAND)
            .erosion(ParameterUtils.Erosion.EROSION_0, ParameterUtils.Erosion.EROSION_1, ParameterUtils.Erosion.EROSION_2)
            .depth(ParameterUtils.Depth.SURFACE, ParameterUtils.Depth.FLOOR)
            .weirdness(ParameterUtils.Weirdness.MID_SLICE_NORMAL_ASCENDING, ParameterUtils.Weirdness.HIGH_SLICE_VARIANT_ASCENDING)
            .build()
            .forEach(point -> builder.add(point, ModBiomes.FROSTWYRM_TUNDRA));

        // Arcane Highlands: cool/neutral elevated plateaus
        new ParameterUtils.ParameterPointListBuilder()
            .temperature(ParameterUtils.Temperature.COOL, ParameterUtils.Temperature.NEUTRAL)
            .humidity(ParameterUtils.Humidity.NEUTRAL, ParameterUtils.Humidity.DRY)
            .continentalness(ParameterUtils.Continentalness.MID_INLAND, ParameterUtils.Continentalness.FAR_INLAND)
            .erosion(ParameterUtils.Erosion.EROSION_1, ParameterUtils.Erosion.EROSION_2)
            .depth(ParameterUtils.Depth.SURFACE, ParameterUtils.Depth.FLOOR)
            .weirdness(ParameterUtils.Weirdness.HIGH_SLICE_NORMAL_DESCENDING, ParameterUtils.Weirdness.HIGH_SLICE_VARIANT_DESCENDING)
            .build()
            .forEach(point -> builder.add(point, ModBiomes.ARCANE_HIGHLANDS));

        // Frontier Plains: gentle flat lowlands ideal for human villages, castles, and cities (Stage 6)
        new ParameterUtils.ParameterPointListBuilder()
            .temperature(ParameterUtils.Temperature.NEUTRAL, ParameterUtils.Temperature.WARM)
            .humidity(ParameterUtils.Humidity.NEUTRAL, ParameterUtils.Humidity.DRY)
            .continentalness(ParameterUtils.Continentalness.NEAR_INLAND, ParameterUtils.Continentalness.MID_INLAND)
            .erosion(ParameterUtils.Erosion.EROSION_3, ParameterUtils.Erosion.EROSION_4)
            .depth(ParameterUtils.Depth.SURFACE, ParameterUtils.Depth.FLOOR)
            .weirdness(ParameterUtils.Weirdness.MID_SLICE_NORMAL_ASCENDING, ParameterUtils.Weirdness.MID_SLICE_VARIANT_ASCENDING)
            .build()
            .forEach(point -> builder.add(point, ModBiomes.FRONTIER_PLAINS));

        builder.build().forEach(mapper);
    }
}
