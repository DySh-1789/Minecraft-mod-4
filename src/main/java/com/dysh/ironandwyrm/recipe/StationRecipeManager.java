package com.dysh.ironandwyrm.recipe;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class StationRecipeManager {
    private static final Map<Identifier, StationRecipe> RECIPES = new LinkedHashMap<>();

    static {
        registerDefaults();
    }

    private StationRecipeManager() {
    }

    private static Identifier modId(String path) {
        return new Identifier(IronAndWyrmMod.MOD_ID, path);
    }

    private static Identifier mcId(String path) {
        return new Identifier("minecraft", path);
    }

    public static void registerDefaults() {
        RECIPES.clear();

        // === GUNSMITH BENCH (Tier 1-2) ===
        add(new StationRecipe(
            modId("gunsmith_gunpowder"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.BLACKPOWDER_BASICS,
            0,
            List.of(
                new StationRecipe.IngredientEntry(modId("sulfur"), 1),
                new StationRecipe.IngredientEntry(modId("saltpeter"), 2),
                new StationRecipe.IngredientEntry(mcId("charcoal"), 1)
            ),
            mcId("gunpowder"), 4
        ));
        add(new StationRecipe(
            modId("gunsmith_brass_casing"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.BRASS_CASINGS,
            0,
            List.of(
                new StationRecipe.IngredientEntry(mcId("copper_ingot"), 2),
                new StationRecipe.IngredientEntry(mcId("gold_nugget"), 2)
            ),
            modId("brass_casing"), 8
        ));
        add(new StationRecipe(
            modId("gunsmith_smokeless_powder"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.SMOKELESS_CHEMISTRY,
            0,
            List.of(
                new StationRecipe.IngredientEntry(modId("sulfur"), 2),
                new StationRecipe.IngredientEntry(modId("saltpeter"), 3),
                new StationRecipe.IngredientEntry(mcId("gunpowder"), 2)
            ),
            modId("smokeless_powder"), 4
        ));
        add(new StationRecipe(
            modId("gunsmith_steel_barrel"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.STEEL_BARREL_FORGING,
            0,
            List.of(
                new StationRecipe.IngredientEntry(mcId("iron_ingot"), 4),
                new StationRecipe.IngredientEntry(mcId("coal"), 2)
            ),
            modId("steel_barrel"), 1
        ));

        // === FABRICATOR (Tier 3 - Oil/Coal Fuel) ===
        add(new StationRecipe(
            modId("fabricator_polymer"),
            StationType.FABRICATOR,
            EngramRegistry.POLYMER_REFINING,
            40,
            List.of(
                new StationRecipe.IngredientEntry(modId("crude_oil"), 2),
                new StationRecipe.IngredientEntry(modId("sulfur"), 1)
            ),
            modId("polymer"), 4
        ));
        add(new StationRecipe(
            modId("fabricator_gun_receiver"),
            StationType.FABRICATOR,
            EngramRegistry.MODERN_RECEIVERS,
            80,
            List.of(
                new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 3),
                new StationRecipe.IngredientEntry(modId("polymer"), 2),
                new StationRecipe.IngredientEntry(mcId("redstone"), 2)
            ),
            modId("gun_receiver"), 1
        ));
        add(new StationRecipe(
            modId("fabricator_advanced_optics"),
            StationType.FABRICATOR,
            EngramRegistry.ADVANCED_OPTICS,
            100,
            List.of(
                new StationRecipe.IngredientEntry(mcId("amethyst_shard"), 2),
                new StationRecipe.IngredientEntry(mcId("glass_pane"), 2),
                new StationRecipe.IngredientEntry(modId("polymer"), 2),
                new StationRecipe.IngredientEntry(mcId("redstone"), 4)
            ),
            modId("advanced_optics"), 1
        ));
        add(new StationRecipe(
            modId("fabricator_smokeless_bulk"),
            StationType.FABRICATOR,
            EngramRegistry.FABRICATOR_TECH,
            60,
            List.of(
                new StationRecipe.IngredientEntry(modId("sulfur"), 4),
                new StationRecipe.IngredientEntry(modId("saltpeter"), 4),
                new StationRecipe.IngredientEntry(modId("crude_oil"), 1)
            ),
            modId("smokeless_powder"), 12
        ));
        add(new StationRecipe(
            modId("fabricator_arcane_replicator"),
            StationType.FABRICATOR,
            EngramRegistry.ARCANE_REPLICATOR_TECH,
            250,
            List.of(
                new StationRecipe.IngredientEntry(modId("mythril_ingot"), 6),
                new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 4),
                new StationRecipe.IngredientEntry(modId("mana_cell"), 2),
                new StationRecipe.IngredientEntry(modId("polymer"), 4)
            ),
            modId("arcane_replicator"), 1
        ));

        // === ARCANE REPLICATOR (Tier 4 - Mana Fuel) ===
        add(new StationRecipe(
            modId("replicator_mana_cell"),
            StationType.ARCANE_REPLICATOR,
            EngramRegistry.MANA_CONTAINMENT,
            80,
            List.of(
                new StationRecipe.IngredientEntry(modId("mana_crystal"), 4),
                new StationRecipe.IngredientEntry(modId("mythril_ingot"), 2),
                new StationRecipe.IngredientEntry(modId("polymer"), 2)
            ),
            modId("mana_cell"), 2
        ));
        add(new StationRecipe(
            modId("replicator_arcane_core"),
            StationType.ARCANE_REPLICATOR,
            EngramRegistry.ARCANE_CORE_SYNTHESIS,
            200,
            List.of(
                new StationRecipe.IngredientEntry(modId("mythril_ingot"), 4),
                new StationRecipe.IngredientEntry(modId("mana_cell"), 2),
                new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 2),
                new StationRecipe.IngredientEntry(mcId("diamond"), 1)
            ),
            modId("arcane_core"), 1
        ));
    }

    private static void add(StationRecipe recipe) {
        RECIPES.put(recipe.id(), recipe);
    }

    public static void register() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return new Identifier(IronAndWyrmMod.MOD_ID, "station_recipes");
            }

            @Override
            public void reload(ResourceManager manager) {
                registerDefaults();
                Map<Identifier, Resource> resources = manager.findResources("station_recipes", path -> path.getPath().endsWith(".json"));
                for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
                    try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        StationRecipe parsed = parseJson(entry.getKey(), json);
                        RECIPES.put(parsed.id(), parsed);
                    } catch (Exception e) {
                        IronAndWyrmMod.LOGGER.error("Failed to parse station recipe {}", entry.getKey(), e);
                    }
                }
                IronAndWyrmMod.LOGGER.info("Loaded {} crafting station recipes", RECIPES.size());
            }
        });
    }

    private static StationRecipe parseJson(Identifier resourceId, JsonObject json) {
        String path = resourceId.getPath();
        String stripped = path.substring("station_recipes/".length(), path.length() - ".json".length());
        Identifier id = json.has("id")
            ? new Identifier(json.get("id").getAsString())
            : new Identifier(resourceId.getNamespace(), stripped);
        StationType station = StationType.fromId(json.get("station").getAsString());
        Identifier requiredEngram = json.has("required_engram") && !json.get("required_engram").isJsonNull()
            ? new Identifier(json.get("required_engram").getAsString())
            : null;
        int fuelCost = json.has("fuel_cost") ? json.get("fuel_cost").getAsInt() : 0;
        List<StationRecipe.IngredientEntry> ingredients = new ArrayList<>();
        JsonArray arr = json.getAsJsonArray("ingredients");
        for (JsonElement el : arr) {
            JsonObject ing = el.getAsJsonObject();
            ingredients.add(new StationRecipe.IngredientEntry(
                new Identifier(ing.get("item").getAsString()),
                ing.get("count").getAsInt()
            ));
        }
        JsonObject out = json.getAsJsonObject("output");
        Identifier outputItem = new Identifier(out.get("item").getAsString());
        int outputCount = out.has("count") ? out.get("count").getAsInt() : 1;
        return new StationRecipe(id, station, requiredEngram, fuelCost, List.copyOf(ingredients), outputItem, outputCount);
    }

    public static Optional<StationRecipe> get(Identifier id) {
        return Optional.ofNullable(RECIPES.get(id));
    }

    public static Collection<StationRecipe> getAll() {
        return Collections.unmodifiableCollection(RECIPES.values());
    }

    public static List<StationRecipe> getForStation(StationType station) {
        return RECIPES.values().stream()
            .filter(r -> r.station() == station)
            .toList();
    }
}
