package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BiomeMoodSound;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeEffects;
import net.minecraft.world.biome.BiomeParticleConfig;
import net.minecraft.world.biome.GenerationSettings;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.carver.ConfiguredCarver;
import net.minecraft.world.gen.feature.DefaultBiomeFeatures;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.VegetationPlacedFeatures;

import java.util.List;

public final class ModBiomes {
    public static final RegistryKey<Biome> ELVEN_SILVERWOOD = key("elven_silverwood");
    public static final RegistryKey<Biome> ORCISH_BADLANDS = key("orcish_badlands");
    public static final RegistryKey<Biome> DRAGON_PEAKS = key("dragon_peaks");
    public static final RegistryKey<Biome> FROSTWYRM_TUNDRA = key("frostwyrm_tundra");
    public static final RegistryKey<Biome> ARCANE_HIGHLANDS = key("arcane_highlands");
    public static final RegistryKey<Biome> FRONTIER_PLAINS = key("frontier_plains");

    public static final List<RegistryKey<Biome>> ALL_BIOMES = List.of(
        ELVEN_SILVERWOOD,
        ORCISH_BADLANDS,
        DRAGON_PEAKS,
        FROSTWYRM_TUNDRA,
        ARCANE_HIGHLANDS,
        FRONTIER_PLAINS
    );

    private ModBiomes() {
    }

    public static RegistryKey<Biome> key(String name) {
        return RegistryKey.of(RegistryKeys.BIOME, new Identifier(IronAndWyrmMod.MOD_ID, name));
    }

    public static void bootstrap(Registerable<Biome> ctx) {
        RegistryEntryLookup<PlacedFeature> placed = ctx.getRegistryLookup(RegistryKeys.PLACED_FEATURE);
        RegistryEntryLookup<ConfiguredCarver<?>> carvers = ctx.getRegistryLookup(RegistryKeys.CONFIGURED_CARVER);

        ctx.register(ELVEN_SILVERWOOD, createElvenSilverwood(placed, carvers));
        ctx.register(ORCISH_BADLANDS, createOrcishBadlands(placed, carvers));
        ctx.register(DRAGON_PEAKS, createDragonPeaks(placed, carvers));
        ctx.register(FROSTWYRM_TUNDRA, createFrostwyrmTundra(placed, carvers));
        ctx.register(ARCANE_HIGHLANDS, createArcaneHighlands(placed, carvers));
        ctx.register(FRONTIER_PLAINS, createFrontierPlains(placed, carvers));
    }

    private static GenerationSettings.LookupBackedBuilder baseGen(
        RegistryEntryLookup<PlacedFeature> placed,
        RegistryEntryLookup<ConfiguredCarver<?>> carvers
    ) {
        GenerationSettings.LookupBackedBuilder gen = new GenerationSettings.LookupBackedBuilder(placed, carvers);
        DefaultBiomeFeatures.addLandCarvers(gen);
        DefaultBiomeFeatures.addAmethystGeodes(gen);
        DefaultBiomeFeatures.addDungeons(gen);
        DefaultBiomeFeatures.addMineables(gen);
        DefaultBiomeFeatures.addSprings(gen);
        DefaultBiomeFeatures.addDefaultOres(gen);
        DefaultBiomeFeatures.addDefaultDisks(gen);
        return gen;
    }

    private static SpawnSettings.Builder baseSpawns(boolean includeFarmAnimals) {
        SpawnSettings.Builder spawns = new SpawnSettings.Builder();
        DefaultBiomeFeatures.addBatsAndMonsters(spawns);
        if (includeFarmAnimals) {
            DefaultBiomeFeatures.addFarmAnimals(spawns);
        }
        return spawns;
    }

    private static Biome createElvenSilverwood(RegistryEntryLookup<PlacedFeature> placed, RegistryEntryLookup<ConfiguredCarver<?>> carvers) {
        GenerationSettings.LookupBackedBuilder gen = baseGen(placed, carvers);
        gen.feature(GenerationStep.Feature.VEGETAL_DECORATION, ModPlacedFeatures.SILVERWOOD_TREE_PLACED);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.MYTHRIL_ORE_RICH);
        DefaultBiomeFeatures.addForestFlowers(gen);
        DefaultBiomeFeatures.addDefaultGrass(gen);
        DefaultBiomeFeatures.addDefaultMushrooms(gen);

        SpawnSettings.Builder spawns = baseSpawns(true);
        spawns.spawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.FOX, 6, 2, 4));
        spawns.spawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.WOLF, 4, 2, 4));

        return new Biome.Builder()
            .precipitation(true)
            .temperature(0.65f)
            .downfall(0.8f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x9DE2EC)
                .fogColor(0xB8F0F2)
                .waterColor(0x3DB5C9)
                .waterFogColor(0x1E6A7D)
                .grassColor(0x74CFA9)
                .foliageColor(0x88E0DA)
                .particleConfig(new BiomeParticleConfig(ParticleTypes.GLOW, 0.004f))
                .moodSound(BiomeMoodSound.CAVE)
                .build())
            .spawnSettings(spawns.build())
            .generationSettings(gen.build())
            .build();
    }

    private static Biome createOrcishBadlands(RegistryEntryLookup<PlacedFeature> placed, RegistryEntryLookup<ConfiguredCarver<?>> carvers) {
        GenerationSettings.LookupBackedBuilder gen = baseGen(placed, carvers);
        gen.feature(GenerationStep.Feature.VEGETAL_DECORATION, ModPlacedFeatures.CHARRED_TREE_PLACED);
        gen.feature(GenerationStep.Feature.SURFACE_STRUCTURES, ModPlacedFeatures.VOLCANIC_SPIRE_PLACED);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.SULFUR_ORE_RICH);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.OIL_SHALE_ORE_RICH);
        DefaultBiomeFeatures.addBadlandsGrass(gen);

        SpawnSettings.Builder spawns = baseSpawns(false);
        return new Biome.Builder()
            .precipitation(false)
            .temperature(1.65f)
            .downfall(0.05f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x9E6B58)
                .fogColor(0x7A4E42)
                .waterColor(0x614D44)
                .waterFogColor(0x382B25)
                .grassColor(0x7B623D)
                .foliageColor(0x664E35)
                .particleConfig(new BiomeParticleConfig(ParticleTypes.ASH, 0.014f))
                .moodSound(BiomeMoodSound.CAVE)
                .build())
            .spawnSettings(spawns.build())
            .generationSettings(gen.build())
            .build();
    }

    private static Biome createDragonPeaks(RegistryEntryLookup<PlacedFeature> placed, RegistryEntryLookup<ConfiguredCarver<?>> carvers) {
        GenerationSettings.LookupBackedBuilder gen = baseGen(placed, carvers);
        gen.feature(GenerationStep.Feature.SURFACE_STRUCTURES, ModPlacedFeatures.VOLCANIC_SPIRE_PLACED);
        gen.feature(GenerationStep.Feature.SURFACE_STRUCTURES, ModPlacedFeatures.DRAGON_NEST_MOUND_PLACED);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.SULFUR_ORE_RICH);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.TUNGSTEN_ORE_RICH);
        DefaultBiomeFeatures.addEmeraldOre(gen);

        SpawnSettings.Builder spawns = baseSpawns(false);
        return new Biome.Builder()
            .precipitation(false)
            .temperature(1.9f)
            .downfall(0.0f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x6E3B33)
                .fogColor(0x5A302B)
                .waterColor(0x593632)
                .waterFogColor(0x2E1A18)
                .grassColor(0x5C4842)
                .foliageColor(0x4F3A34)
                .particleConfig(new BiomeParticleConfig(ParticleTypes.WHITE_ASH, 0.018f))
                .moodSound(BiomeMoodSound.CAVE)
                .build())
            .spawnSettings(spawns.build())
            .generationSettings(gen.build())
            .build();
    }

    private static Biome createFrostwyrmTundra(RegistryEntryLookup<PlacedFeature> placed, RegistryEntryLookup<ConfiguredCarver<?>> carvers) {
        GenerationSettings.LookupBackedBuilder gen = baseGen(placed, carvers);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.SALTPETER_ORE_PLACED);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.TUNGSTEN_ORE_RICH);
        DefaultBiomeFeatures.addFrozenTopLayer(gen);
        gen.feature(GenerationStep.Feature.VEGETAL_DECORATION, VegetationPlacedFeatures.TREES_SNOWY);

        SpawnSettings.Builder spawns = baseSpawns(false);
        spawns.spawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.WOLF, 8, 3, 5));
        spawns.spawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.POLAR_BEAR, 3, 1, 2));

        return new Biome.Builder()
            .precipitation(true)
            .temperature(-0.6f)
            .downfall(0.6f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0xA8C8E8)
                .fogColor(0xCBE2F5)
                .waterColor(0x2D5B8E)
                .waterFogColor(0x163254)
                .grassColor(0x8FB4B8)
                .foliageColor(0x7FA6A8)
                .particleConfig(new BiomeParticleConfig(ParticleTypes.SNOWFLAKE, 0.009f))
                .moodSound(BiomeMoodSound.CAVE)
                .build())
            .spawnSettings(spawns.build())
            .generationSettings(gen.build())
            .build();
    }

    private static Biome createArcaneHighlands(RegistryEntryLookup<PlacedFeature> placed, RegistryEntryLookup<ConfiguredCarver<?>> carvers) {
        GenerationSettings.LookupBackedBuilder gen = baseGen(placed, carvers);
        gen.feature(GenerationStep.Feature.SURFACE_STRUCTURES, ModPlacedFeatures.MANA_CRYSTAL_SPIRE_PLACED);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.MYTHRIL_ORE_RICH);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.MANA_CRYSTAL_ORE_RICH);
        DefaultBiomeFeatures.addForestFlowers(gen);
        DefaultBiomeFeatures.addDefaultGrass(gen);

        SpawnSettings.Builder spawns = baseSpawns(true);
        return new Biome.Builder()
            .precipitation(true)
            .temperature(0.45f)
            .downfall(0.65f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x9C84E8)
                .fogColor(0xBFA8F2)
                .waterColor(0x6D52C4)
                .waterFogColor(0x3B2B78)
                .grassColor(0x8E78D4)
                .foliageColor(0xA280E8)
                .particleConfig(new BiomeParticleConfig(ParticleTypes.PORTAL, 0.008f))
                .moodSound(BiomeMoodSound.CAVE)
                .build())
            .spawnSettings(spawns.build())
            .generationSettings(gen.build())
            .build();
    }

    private static Biome createFrontierPlains(RegistryEntryLookup<PlacedFeature> placed, RegistryEntryLookup<ConfiguredCarver<?>> carvers) {
        GenerationSettings.LookupBackedBuilder gen = baseGen(placed, carvers);
        gen.feature(GenerationStep.Feature.UNDERGROUND_ORES, ModPlacedFeatures.SALTPETER_ORE_PLACED);
        DefaultBiomeFeatures.addPlainsTallGrass(gen);
        DefaultBiomeFeatures.addPlainsFeatures(gen);
        DefaultBiomeFeatures.addDefaultGrass(gen);
        DefaultBiomeFeatures.addDefaultFlowers(gen);

        SpawnSettings.Builder spawns = baseSpawns(true);
        spawns.spawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.HORSE, 6, 2, 5));
        return new Biome.Builder()
            .precipitation(true)
            .temperature(0.8f)
            .downfall(0.45f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x78A7FF)
                .fogColor(0xC0D8FF)
                .waterColor(0x3F76E4)
                .waterFogColor(0x050533)
                .grassColor(0x84BF5A)
                .foliageColor(0x6FA84B)
                .moodSound(BiomeMoodSound.CAVE)
                .build())
            .spawnSettings(spawns.build())
            .generationSettings(gen.build())
            .build();
    }
}
