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

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.Enumeration;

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
    void noFeatureOrderCyclesWithVanillaBiomes() throws IOException {
        Map<String, List<List<String>>> allBiomes = new HashMap<>();

        // Load every vanilla biome JSON directly from the Minecraft jar on the test classpath
        String[] cpEntries = System.getProperty("java.class.path", "").split(java.io.File.pathSeparator);
        int vanillaCount = 0;
        for (String cp : cpEntries) {
            if (cp.endsWith(".jar") && cp.contains("minecraft")) {
                try (JarFile jf = new JarFile(cp)) {
                    Enumeration<JarEntry> entries = jf.entries();
                    while (entries.hasMoreElements()) {
                        JarEntry entry = entries.nextElement();
                        String name = entry.getName();
                        if (name.startsWith("data/minecraft/worldgen/biome/") && name.endsWith(".json")) {
                            try (var reader = new InputStreamReader(jf.getInputStream(entry), StandardCharsets.UTF_8)) {
                                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                                allBiomes.put("minecraft:" + name.substring(name.lastIndexOf('/') + 1, name.length() - 5),
                                        extractFeatures(json));
                                vanillaCount++;
                            }
                        }
                    }
                }
            }
        }
        assertTrue(vanillaCount > 40, "Expected vanilla biomes on test classpath, found " + vanillaCount);

        // Load all 6 generated Iron & Wyrm biomes
        for (RegistryKey<Biome> key : ModBiomes.ALL_BIOMES) {
            Path biomeJson = Path.of("src/main/generated/data/iron_and_wyrm/worldgen/biome/" + key.getValue().getPath() + ".json");
            JsonObject json = JsonParser.parseString(Files.readString(biomeJson, StandardCharsets.UTF_8)).getAsJsonObject();
            allBiomes.put(key.getValue().toString(), extractFeatures(json));
        }

        // Run Kahn's topological sort for every generation step (0..10)
        int maxSteps = allBiomes.values().stream().mapToInt(List::size).max().orElse(0);
        for (int step = 0; step < maxSteps; step++) {
            Map<String, Set<String>> adj = new HashMap<>();
            Map<String, Integer> indeg = new HashMap<>();
            for (List<List<String>> biomeFeatures : allBiomes.values()) {
                if (step >= biomeFeatures.size()) continue;
                List<String> stepList = biomeFeatures.get(step);
                for (String f : stepList) {
                    adj.computeIfAbsent(f, k -> new HashSet<>());
                    indeg.putIfAbsent(f, 0);
                }
                for (int i = 0; i < stepList.size(); i++) {
                    for (int j = i + 1; j < stepList.size(); j++) {
                        String a = stepList.get(i);
                        String b = stepList.get(j);
                        if (!a.equals(b) && adj.get(a).add(b)) {
                            indeg.put(b, indeg.get(b) + 1);
                        }
                    }
                }
            }

            Deque<String> queue = new ArrayDeque<>();
            for (Map.Entry<String, Integer> e : indeg.entrySet()) {
                if (e.getValue() == 0) queue.add(e.getKey());
            }
            int visited = 0;
            while (!queue.isEmpty()) {
                String u = queue.poll();
                visited++;
                for (String v : adj.get(u)) {
                    int next = indeg.get(v) - 1;
                    indeg.put(v, next);
                    if (next == 0) queue.add(v);
                }
            }
            assertEquals(indeg.size(), visited,
                    "Feature order cycle detected in generation step " + step + " across vanilla and Iron & Wyrm biomes!");
        }
    }

    private static List<List<String>> extractFeatures(JsonObject biomeJson) {
        List<List<String>> result = new ArrayList<>();
        JsonArray steps = biomeJson.getAsJsonArray("features");
        if (steps == null) return result;
        for (JsonElement stepElem : steps) {
            List<String> list = new ArrayList<>();
            for (JsonElement feat : stepElem.getAsJsonArray()) {
                list.add(feat.getAsString());
            }
            result.add(list);
        }
        return result;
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
