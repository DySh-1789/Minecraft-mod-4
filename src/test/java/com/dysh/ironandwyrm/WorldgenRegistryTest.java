package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.worldgen.ModBiomes;
import com.dysh.ironandwyrm.worldgen.ModSurfaceRules;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorldgenRegistryTest {
    @Test
    void allSixBiomesAreDefinedAndHaveGeneratedJson() {
        assertEquals(6, ModBiomes.ALL_BIOMES.size());
        for (RegistryKey<Biome> key : ModBiomes.ALL_BIOMES) {
            Path biomeJson = Path.of("src/main/generated/data/iron_and_wyrm/worldgen/biome/" + key.getValue().getPath() + ".json");
            assertTrue(Files.exists(biomeJson), "Missing generated biome JSON: " + biomeJson);
        }
    }

    @Test
    void configuredAndPlacedFeaturesExistInGeneratedOutput() {
        for (String cf : List.of(
            "sulfur_ore", "saltpeter_ore", "oil_shale_ore", "tungsten_ore", "mythril_ore", "mana_crystal_ore",
            "silverwood_tree", "charred_tree", "volcanic_spire", "mana_crystal_spire", "dragon_nest_mound"
        )) {
            assertTrue(Files.exists(Path.of("src/main/generated/data/iron_and_wyrm/worldgen/configured_feature/" + cf + ".json")),
                "Missing configured_feature JSON: " + cf);
        }

        for (String pf : List.of(
            "sulfur_ore_placed", "saltpeter_ore_placed", "oil_shale_ore_placed",
            "tungsten_ore_placed", "mythril_ore_placed", "mana_crystal_ore_placed",
            "sulfur_ore_rich", "oil_shale_ore_rich", "tungsten_ore_rich", "mythril_ore_rich", "mana_crystal_ore_rich",
            "silverwood_tree_placed", "charred_tree_placed",
            "volcanic_spire_placed", "mana_crystal_spire_placed", "dragon_nest_mound_placed"
        )) {
            assertTrue(Files.exists(Path.of("src/main/generated/data/iron_and_wyrm/worldgen/placed_feature/" + pf + ".json")),
                "Missing placed_feature JSON: " + pf);
        }
    }

    @Test
    void surfaceBlockTexturesExist() {
        for (String tex : List.of(
            "silverwood_log", "silverwood_log_top", "silverwood_planks", "silverwood_leaves", "silverwood_sapling",
            "charred_log", "charred_log_top", "charred_planks", "charred_leaves", "charred_sapling",
            "elven_moss_block", "volcanic_ash_block", "scorched_earth_block", "arcane_turf_block", "frosted_slate_block"
        )) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/iron_and_wyrm/textures/block/" + tex + ".png")),
                "Missing Stage 3 block texture: " + tex);
        }
    }
}
