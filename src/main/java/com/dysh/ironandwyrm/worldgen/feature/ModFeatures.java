package com.dysh.ironandwyrm.worldgen.feature;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;

public final class ModFeatures {
    public static final Feature<DefaultFeatureConfig> VOLCANIC_SPIRE = Registry.register(
        Registries.FEATURE,
        new Identifier(IronAndWyrmMod.MOD_ID, "volcanic_spire"),
        new VolcanicSpireFeature(DefaultFeatureConfig.CODEC)
    );

    public static final Feature<DefaultFeatureConfig> MANA_CRYSTAL_SPIRE = Registry.register(
        Registries.FEATURE,
        new Identifier(IronAndWyrmMod.MOD_ID, "mana_crystal_spire"),
        new ManaCrystalSpireFeature(DefaultFeatureConfig.CODEC)
    );

    public static final Feature<DefaultFeatureConfig> DRAGON_NEST_MOUND = Registry.register(
        Registries.FEATURE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dragon_nest_mound"),
        new DragonNestMoundFeature(DefaultFeatureConfig.CODEC)
    );

    private ModFeatures() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered custom worldgen features for {}", IronAndWyrmMod.MOD_ID);
    }
}
